package com.jrees.wowcompanion

import android.content.Context
import android.content.SharedPreferences
import android.media.AudioAttributes
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import android.os.VibrationAttributes
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.util.Log
import com.jrees.wowcompanion.stream.ThorRumble

/**
 * RUMBLE PATTERNS AND TRIGGERS (Linux Streaming Edition rb1; the user, 2026-12-08: "Should also have some rumble settings, like 4-5
 * 'patterns', bzz-bzz, bzzzz, bz-bz-bz ... That i can toggle for low hp, low mana, attacked in pvp, or any other stuff you can think of").
 *
 * The Thor has ONE motor (the handheld's; its built-in pad has none) with amplitude control, so a pattern is a rhythm AND a strength
 * curve ([Pattern.timings] / [Pattern.amps], scaled by [strength]). Each [Trigger] is Off or one pattern (Settings > Controller >
 * Rumble; picking a pattern there plays it once: the try). The game's events come from the add-on ({type "hap"}: WowCompanion
 * Haptics.lua) and from the pop-ups the bottom screen already reads (DialogView: invites, queue pops, summons).
 *
 * Rules: one buzz at a time - a running pattern of a HIGHER priority is never cut by a lower one; each trigger has its own cooldown
 * (no spam); a held state (low health, breath) repeats every [Trigger.repeatMs] until the add-on says it is over; nothing plays while
 * the game's own rumble runs (ThorRumble). Vibrations carry the MEDIA usage, so Android's touch-feedback switch does not silence them
 * (Android's main "Vibration & haptics" switch still does: then every buzz is dropped, 12-08's finding).
 */
object Rumble {
    private const val TAG = "DSFRUMBLE"

    /** a pattern: [timings] ms (off, on, off, on ...: Android's waveform form) and each step's amplitude 0..255 at full strength */
    enum class Pattern(val label: String, val timings: LongArray, val amps: IntArray) {
        TAP("Tap", longArrayOf(0, 70), intArrayOf(0, 255)),
        DOUBLE("Double", longArrayOf(0, 70, 110, 70), intArrayOf(0, 255, 0, 255)),
        TRIPLE("Triple", longArrayOf(0, 55, 85, 55, 85, 55), intArrayOf(0, 255, 0, 255, 0, 255)),
        LONG("Long", longArrayOf(0, 650), intArrayOf(0, 255)),
        HEARTBEAT("Heartbeat", longArrayOf(0, 70, 110, 150), intArrayOf(0, 140, 0, 255)),
        RISING("Rising", LongArray(11) { if (it == 0) 0L else 60L }, IntArray(11) { if (it == 0) 0 else 40 + (it - 1) * 215 / 9 });

        /** how long it plays */
        val ms: Long get() = timings.sum()
    }

    enum class Strength(val label: String, val scale: Float) { LOW("Low", 0.45f), MEDIUM("Medium", 0.72f), HIGH("High", 1f) }

    /**
     * the triggers, in the settings' order: [id] the tile's id, [def] the default pattern (null = Off: low health and the pop-ups are
     * on out of the box, the rest opt-in), [prio] who wins when two meet, [cooldownMs] the least time between two of its buzzes,
     * [repeatMs] > 0 = a held state that repeats while it lasts
     */
    enum class Trigger(val id: String, val label: String, val def: Pattern?, val prio: Int, val cooldownMs: Long, val repeatMs: Long = 0L) {
        LOW_HP("rb_lowhp", "Low health", Pattern.HEARTBEAT, 100, 0L, 3_500L),
        PVP("rb_pvp", "Attacked by a player", null, 90, 8_000L),
        DEATH("rb_death", "Death", null, 95, 3_000L),
        BREATH("rb_breath", "Breath running out", null, 85, 0L, 4_000L),
        LOSS_OF_CONTROL("rb_loc", "Lost control", null, 80, 3_000L),
        LOW_MANA("rb_lowmana", "Low mana", null, 60, 20_000L),
        COMBAT("rb_combat", "Pulled into combat", null, 50, 6_000L),
        QUEUE("rb_queue", "Queue pops and ready checks", Pattern.TRIPLE, 75, 2_000L),
        INVITE("rb_invite", "Invites and duels", Pattern.DOUBLE, 70, 2_000L),
        SUMMON("rb_summon", "Summons and resurrects", Pattern.DOUBLE, 70, 2_000L),
        WHISPER("rb_whisper", "Whispers", null, 40, 3_000L);

        companion object {
            fun of(id: String?): Trigger? = values().firstOrNull { it.id == id }
            /** the add-on's event names ({type "hap", ev ...}) */
            fun ofEvent(ev: String?): Trigger? = when (ev) {
                "lowhp" -> LOW_HP; "pvp" -> PVP; "death", "petdeath" -> DEATH; "breath" -> BREATH; "loc" -> LOSS_OF_CONTROL
                "lowmana", "nomana" -> LOW_MANA; "combat" -> COMBAT; "whisper" -> WHISPER
                else -> null
            }
        }
    }

    /** the pop-ups (DialogView's `which`) and the trigger each one is */
    val POPUPS: Map<String, Trigger> = mapOf(
        "PARTY_INVITE" to Trigger.INVITE, "LFG_INVITE" to Trigger.INVITE, "LFGLIST_INVITE" to Trigger.INVITE, "DUEL_REQUESTED" to Trigger.INVITE,
        "PVP_READY" to Trigger.QUEUE, "LFG_READY" to Trigger.QUEUE, "READY_CHECK" to Trigger.QUEUE, "LFG_READYCHECK" to Trigger.QUEUE,
        "LFD_ROLECHECK" to Trigger.QUEUE, "PVP_ROLECHECK" to Trigger.QUEUE,
        "RESURRECT" to Trigger.SUMMON, "RESURRECT_NO_SICKNESS" to Trigger.SUMMON, "RESURRECT_NO_TIMER" to Trigger.SUMMON,
        "CONFIRM_SUMMON" to Trigger.SUMMON)

    // ---------------------------------------------------------------- the settings (app-wide, prefs "rumble")

    @Volatile private var prefs: SharedPreferences? = null
    private val listeners = java.util.concurrent.CopyOnWriteArrayList<() -> Unit>()

    fun init(c: Context) {
        if (prefs == null) prefs = c.applicationContext.getSharedPreferences("rumble", Context.MODE_PRIVATE)
        if (app == null) {
            app = c.applicationContext
            // breath / fatigue under 25 % (the add-on's "mirror" document, MirrorTimers: the red edges' own test), re-checked each second
            // while a timer runs (its value moves on between documents)
            MirrorTimers.Live.watch { breathCheck() }
            // low mana: a spell on the bars newly unaffordable (the add-on's "nomana": the game's own IsSpellUsable), mana classes only
            NoMana.onChange { manaCheck() }
        }
    }

    private var breathTicking = false
    private fun breathCheck() {
        val ctx = app ?: return
        val now = SystemClock.uptimeMillis()
        val s = MirrorTimers.Live.state
        val shown = MirrorTimers.shown(s, now).isNotEmpty()
        state(ctx, Trigger.BREATH, shown && MirrorTimers.anyLow(s, now))
        if (shown && !breathTicking) { breathTicking = true; main.postDelayed({ breathTicking = false; breathCheck() }, 1_000L) }
    }

    private var manaIds: Set<Int> = emptySet()
    /** classes whose spells run on rage / energy / runic power: their "not enough" is never mana */
    private val NO_MANA_CLASSES = setOf("WARRIOR", "ROGUE", "DEATHKNIGHT")
    private fun manaCheck() {
        val ctx = app ?: return
        val now = NoMana.ids
        val fresh = now - manaIds
        manaIds = now
        if (fresh.isEmpty() || GameUi.playerClass?.uppercase() in NO_MANA_CLASSES) return
        fire(ctx, Trigger.LOW_MANA)
    }

    fun onChange(l: () -> Unit): () -> Unit { if (l !in listeners) listeners.add(l); return { listeners.remove(l) } }   // its removal: HostEnds
    private fun changed() { for (l in listeners.toTypedArray()) l() }

    /** the master switch (on by default: only low health and the pop-ups are on inside it) */
    var on: Boolean
        get() = prefs?.getBoolean(KEY_ON, true) ?: true
        set(v) { prefs?.edit()?.putBoolean(KEY_ON, v)?.apply(); if (!v) stopAll(); changed() }

    var strength: Strength
        get() = prefs?.getString(KEY_STRENGTH, null)?.let { n -> Strength.values().firstOrNull { it.name == n } } ?: Strength.HIGH
        set(v) { prefs?.edit()?.putString(KEY_STRENGTH, v.name)?.apply(); changed() }

    /** [t]'s pattern, null = Off */
    fun pattern(t: Trigger): Pattern? {
        val s = prefs?.getString(KEY_PATTERN + t.id, null) ?: return t.def
        return if (s == OFF) null else Pattern.values().firstOrNull { it.name == s } ?: t.def
    }

    fun setPattern(t: Trigger, p: Pattern?) {
        prefs?.edit()?.putString(KEY_PATTERN + t.id, p?.name ?: OFF)?.apply()
        if (p == null) held.remove(t)
        changed()
    }

    /** Settings > Reset settings: every rumble choice back to its default */
    fun reset() { prefs?.edit()?.clear()?.apply(); stopAll(); changed() }

    private const val KEY_ON = "on"
    private const val KEY_STRENGTH = "strength"
    private const val KEY_PATTERN = "p_"
    private const val OFF = "OFF"

    // ---------------------------------------------------------------- the engine

    @Volatile private var app: Context? = null
    @Volatile private var vib: Vibrator? = null
    private val main by lazy { Handler(Looper.getMainLooper()) }
    private val lastAt = HashMap<Trigger, Long>()
    private val held = HashSet<Trigger>()
    private var playingUntil = 0L
    private var playingPrio = 0
    /** the add-on's last word per held trigger (a repeated "on" while already held is no new buzz) */
    private val heldSince = HashMap<Trigger, Long>()

    private fun vibrator(ctx: Context): Vibrator? {
        vib?.let { return it }
        val v = if (Build.VERSION.SDK_INT >= 31) ctx.getSystemService(VibratorManager::class.java)?.defaultVibrator
                else @Suppress("DEPRECATION") ctx.getSystemService(Vibrator::class.java)
        return v?.takeIf { it.hasVibrator() }?.also { vib = it }
    }

    /** the effect for [p] at [s] (pure but for Android's class: amplitudes scaled, a step that would round to 0 kept at 1) */
    fun amps(p: Pattern, s: Strength): IntArray = IntArray(p.amps.size) { i ->
        val a = p.amps[i]
        if (a == 0) 0 else (a * s.scale).toInt().coerceIn(1, 255)
    }

    private fun play(ctx: Context, p: Pattern, prio: Int): Boolean {
        val v = vibrator(ctx) ?: return false
        val now = SystemClock.uptimeMillis()
        if (now < playingUntil && prio < playingPrio) return false
        val amps = amps(p, strength)
        val effect = runCatching {
            if (v.hasAmplitudeControl()) VibrationEffect.createWaveform(p.timings, amps, -1)
            else VibrationEffect.createWaveform(p.timings, -1)
        }.getOrNull() ?: return false
        val ok = runCatching {
            if (Build.VERSION.SDK_INT >= 33) v.vibrate(effect, VibrationAttributes.createForUsage(VibrationAttributes.USAGE_MEDIA))
            else @Suppress("DEPRECATION") v.vibrate(effect, AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_GAME).build())
        }.isSuccess
        if (ok) { playingUntil = now + p.ms; playingPrio = prio }
        return ok
    }

    /** Settings: a pattern was picked (or its tile pressed): play it once, whatever the switches */
    fun tryOut(ctx: Context, p: Pattern) { init(ctx); playingUntil = 0L; play(ctx, p, Int.MAX_VALUE) }

    /** a one-shot event of [t] happened in the game */
    fun fire(ctx: Context, t: Trigger): Boolean {
        init(ctx)
        if (!on) return false
        val p = pattern(t) ?: return false
        if (ThorRumble.busy()) return false                                  // the game's own rumble runs
        val now = SystemClock.uptimeMillis()
        val last = lastAt[t]
        if (last != null && now - last < t.cooldownMs) return false
        if (!play(ctx, p, t.prio)) return false
        lastAt[t] = now
        Log.i(TAG, "rumble ${t.id}: ${p.name}")
        return true
    }

    /** a held state of [t] began ([active]) or ended: it buzzes at once and then every [Trigger.repeatMs] while it lasts */
    fun state(ctx: Context, t: Trigger, active: Boolean) {
        init(ctx)
        if (!active) { held.remove(t); heldSince.remove(t); return }
        if (t in held) return
        held += t
        val token = SystemClock.uptimeMillis()
        heldSince[t] = token
        tick(t, token)
    }

    /** one beat of a held state; [token] = the hold it belongs to (a hold ended and begun again starts its own beat) */
    private fun tick(t: Trigger, token: Long) {
        if (t !in held || heldSince[t] != token) return
        val ctx = app ?: return
        if (on && pattern(t) != null) { lastAt.remove(t); fire(ctx, t) }
        if (t.repeatMs > 0) main.postDelayed({ tick(t, token) }, t.repeatMs)
    }

    /** an add-on message {type "hap", ev, on?}: a held state when it carries `on`, else a one-shot */
    fun note(ctx: Context, ev: String?, active: Boolean?) {
        val t = Trigger.ofEvent(ev) ?: return
        if (t.repeatMs > 0 && active != null) state(ctx, t, active) else if (active != false) fire(ctx, t)
    }

    /** the stream ended / the game left: every held state is over */
    fun stopAll() { held.clear(); heldSince.clear(); breathTicking = false; main.removeCallbacksAndMessages(null) }
}
