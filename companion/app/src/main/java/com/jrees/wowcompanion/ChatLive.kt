package com.jrees.wowcompanion

/**
 * LIVE CHAT (Linux Streaming Edition, 2026-12-07; the user: "We need a better text input then this slow, live typing as we have for
 * other things is better", and "I havnt been able to send a single whisper to people i have targeted"). [ChatStream] spelt every letter
 * (and a whisper's name) into the add-on's buffer, one pad key each at ~5 a second, and gave up after 4 s: a whisper never went, and a
 * buffer left behind by a /reload or a lost key could send text the field no longer showed.
 *
 * Here the GAME'S OWN chat box takes the message, as the auction house's live typing does:
 *  1. ONE key arms the add-on's watch (Chat.lua chat45b: chlive 0) and the game's own Enter opens the box (its OPENCHAT binding: the
 *     game's code, so nothing of ours runs inside it - opening it from the add-on got SetPreferredGamepadInteractTarget blocked as ours);
 *  2. the type goes in as the game's own prefix, typed ("/p ", "/w Name "): the game turns it into the box's header;
 *  3. every change of the field goes in as real keys (Backspaces, then the new letters) while the add-on says the box has the keyboard;
 *  4. Send = the game's own Enter, only once the add-on reports the box on the right type (and whisper name) with exactly the bytes typed;
 *     the box letting go (or emptying) = sent.
 * What the top screen shows is what goes. Esc ([cancel]) only while the box has the keyboard (anywhere else it would open the menu).
 *
 * Pure: the keys, the open press and the clock come in ([io]); the view feeds the add-on's {type "chatlive"} reports to [heard].
 */
class ChatLive(private val io: Io) {
    interface Io {
        /** press chlive [col] (0 = arm the add-on's watch: a key-only row, keys, never a click); false = no such keys (an older add-on) */
        fun open(col: Int): Boolean
        /** [back] Backspaces, then [text] as keys (InputSink.chatKeys) */
        fun keys(back: Int, text: String)
        fun enter()
        fun esc()
        fun now(): Long
    }

    sealed class Event {
        object Sent : Event()
        data class Refused(val why: String) : Event()
        /** the box went away while a message was half typed (the game's own Esc, a loading screen): the field keeps it */
        object Closed : Event()
    }
    var onEvent: (Event) -> Unit = {}

    /** where the message goes: [type] as ChatView names it (SAY .. WHISPER, CHANNEL:n), [name] the whisper's person */
    data class Dest(val type: String, val name: String = "")

    private enum class Phase { IDLE, OPENING, OPEN, SENDING }
    private var phase = Phase.IDLE
    private var phaseAt = 0L
    /** the add-on's last report */
    private var on = false
    private var ty = ""
    private var tgt = ""
    private var len = -1
    private var heardAt = 0L
    /** what our keys put into the box after its header, and for which destination */
    private var sent = ""
    private var sentDest: Dest? = null
    /** what the field holds now and where it goes (applied as soon as the box is there) */
    private var want = ""
    private var wantDest = Dest("SAY")
    private var sendWanted = false
    /** an older add-on (no chlive row) or a game that refused the box: the old typed rows instead, until the next add-on */
    var broken = false
        private set

    val active: Boolean get() = phase != Phase.IDLE
    val sending: Boolean get() = phase == Phase.SENDING || sendWanted

    /** the field changed ([text]) or its destination did; [open] = the player typed (a draft put back, a cleared bar: no box opened) */
    fun edit(text: String, dest: Dest, open: Boolean = true) {
        want = text; wantDest = dest
        when (phase) {
            Phase.IDLE -> if (open && text.isNotEmpty()) open(dest)
            Phase.OPENING, Phase.SENDING -> {}
            Phase.OPEN -> apply()
        }
    }

    /** Send pressed: [text] to [dest]. False = nothing to send / already on its way */
    fun send(text: String, dest: Dest): Boolean {
        if (text.isBlank() || sending) return false
        val bad = text.filterNot { InputSink.chatTypable(it) }
        if (bad.isNotEmpty()) { onEvent(Event.Refused("These can't be typed yet: ${bad.toSet().joinToString(" ")}")); return false }
        want = text; wantDest = dest
        sendWanted = true
        when (phase) {
            Phase.IDLE -> open(dest)
            Phase.OPEN -> { apply(); trySend() }
            else -> {}
        }
        return true
    }

    /** the field is left (the room closed, the text cleared): the box is shut by Esc if it has the keyboard; nothing is sent */
    fun cancel() {
        sendWanted = false
        if (phase == Phase.OPENING) cancelAt = io.now()             // a box that opens after this is shut as it comes
        // WoW keeps a closed box's text and shows it at the next open (the user, 2026-12-07): it is emptied first, then Esc
        if (on && phase != Phase.SENDING) { io.keys(maxOf(len, sent.length, 0), ""); io.esc() }
        if (phase != Phase.SENDING) { phase = Phase.IDLE; sent = ""; sentDest = null }
    }

    /** a new add-on (a /reload): try live chat again */
    fun reset() { if (phase != Phase.IDLE && on) return; broken = false; phase = Phase.IDLE; sent = ""; sentDest = null; sendWanted = false }

    /** the add-on's {type "chatlive"} report */
    fun heard(op: String, ok: Boolean, why: String?, on: Boolean, ty: String, tgt: String, len: Int, pop: Boolean = false) {
        this.on = on; this.ty = ty; this.tgt = tgt; this.len = len; heardAt = io.now()
        boxFlag(on)
        if (op == "open" && ok && phase == Phase.OPENING && !on) {
            // the watch is armed and no box is open: the game's own Enter opens it - never over a game popup (Enter = its first button)
            if (pop) {
                phase = Phase.IDLE
                sendWanted = false
                onEvent(Event.Refused("Close the game's popup first"))
            } else if (!enterSent) { enterSent = true; phaseAt = io.now(); boxFlag(true); io.enter() }
            return
        }
        if (op == "open" && !ok) {
            if (phase == Phase.OPENING) {
                phase = Phase.IDLE
                val had = sendWanted
                sendWanted = false
                // a whisper to the target with no target is the player's to fix; any other refusal: the game has no such box for us
                broken = true
                if (had) onEvent(Event.Refused(why ?: "The game's chat box did not open"))
            }
            return
        }
        when (phase) {
            Phase.OPENING -> if (on) {
                phase = Phase.OPEN; phaseAt = io.now()
                // the box opened (the game's Enter: the header is the game's last type, so the prefix goes first). It may still hold
                // text from before (it lost the keyboard without Esc, the user's screenshot 2026-12-07: "old whispers in the chatbox
                // that cannot be deleted"): that goes first, a Backspace per byte (more than enough for UTF-8; extra ones do nothing)
                sent = ""; sentDest = null; stale = if (len > 0) len else 0
                apply()
                trySend()
            }
            Phase.OPEN -> if (!on) {
                phase = Phase.IDLE; sent = ""; sentDest = null
                val had = sendWanted
                sendWanted = false
                if (had) onEvent(Event.Refused("The game's chat box closed")) else if (want.isNotEmpty()) onEvent(Event.Closed)
            } else trySend()
            Phase.SENDING -> if (!on || len == 0) {
                phase = Phase.IDLE; sent = ""; sentDest = null
                onEvent(Event.Sent)
            }
            Phase.IDLE -> if (on && cancelAt > 0 && io.now() - cancelAt < OPEN_MS) { cancelAt = 0; io.esc() }
        }
    }
    private var cancelAt = 0L

    /** the view's clock: a box that never opened, a send the box never took */
    fun tick() {
        val t = io.now()
        when {
            phase == Phase.OPENING && t - phaseAt > OPEN_MS -> {
                phase = Phase.IDLE
                broken = true
                if (!on) boxFlag(false)
                val why = if (enterSent) "Enter did not open the game's chat box (its key binding?)" else "The game's chat box did not open"
                if (sendWanted) { sendWanted = false; onEvent(Event.Refused(why)) } else onEvent(Event.Refused(why))
            }
            phase == Phase.OPEN && sendWanted && t - phaseAt > CHECK_MS && t - heardAt > CHECK_MS -> {
                sendWanted = false
                onEvent(Event.Refused(whyNotReady() ?: "The game's chat box did not take the text"))
            }
            phase == Phase.SENDING && t - phaseAt > SEND_MS -> {
                phase = Phase.OPEN; phaseAt = t
                onEvent(Event.Refused("No answer from the game's chat box"))
            }
        }
    }

    // ---------------------------------------------------------------- inside
    /** the box has the keyboard (or our Enter is opening it): TapBridge sends nothing meanwhile ([InputSink.chatBoxAt]) */
    private fun boxFlag(on: Boolean) { InputSink.chatBoxAt = if (on) io.now() else 0L }

    private var enterSent = false
    /** bytes the box held when it opened (not ours): erased before the prefix */
    private var stale = 0

    private fun open(dest: Dest) {
        if (broken) { sendWanted = false; return }
        if (!prefixOf(dest).all { InputSink.chatTypable(it) }) {
            sendWanted = false
            onEvent(Event.Refused("Can't type that name yet"))
            return
        }
        enterSent = false
        if (!io.open(0)) {
            broken = true
            if (sendWanted) { sendWanted = false; onEvent(Event.Refused("The game is not ready")) }
            return
        }
        phase = Phase.OPENING; phaseAt = io.now()
    }

    /** the box to [want] / [wantDest]: a new destination = everything out and its prefix typed first; else only what differs */
    private fun apply() {
        if (sentDest != wantDest) {
            val pre = prefixOf(wantDest)
            if (!pre.all { InputSink.chatTypable(it) }) {
                sendWanted = false
                onEvent(Event.Refused("Can't type that name yet"))
                return
            } else {
                io.keys(sent.length + stale, pre)
                sent = ""; sentDest = wantDest; stale = 0
            }
            phaseAt = io.now()
        }
        val box = boxText()
        var i = 0
        while (i < sent.length && i < box.length && sent[i] == box[i]) i++
        val back = sent.length - i
        val add = box.substring(i)
        if (back == 0 && add.isEmpty()) return
        io.keys(back, add)
        sent = box
    }

    /** what the box should hold: the field without the characters no key types (Send refuses those, by name) */
    private fun boxText(): String = want.filter { InputSink.chatTypable(it) }

    /** Enter, once the add-on shows the box on the right type with exactly our bytes */
    private fun trySend() {
        if (!sendWanted || phase != Phase.OPEN) return
        if (whyNotReady() != null) return
        sendWanted = false
        phase = Phase.SENDING; phaseAt = io.now()
        io.enter()
    }

    private fun whyNotReady(): String? {
        val d = sentDest ?: return "The game's chat box is not on the right chat yet"
        if (sent != boxText()) return "The game's chat box is behind"
        val wantTy = when {
            d.type == "REPLY" -> "WHISPER"
            d.type.startsWith("CHANNEL:") -> "CHANNEL"
            else -> d.type
        }
        if (ty.isNotEmpty() && ty != wantTy) return "The game's chat box is on ${ty.lowercase()}, not ${wantTy.lowercase()}"
        if (wantTy == "WHISPER" && d.type == "WHISPER" && tgt.isNotEmpty() && !sameName(tgt, d.name)) return "The game's chat box whispers $tgt"
        if (len >= 0 && len != sent.toByteArray(Charsets.UTF_8).size) return "The game's chat box is behind"
        return null
    }

    companion object {
        const val OPEN_MS = 2500L
        const val CHECK_MS = 2500L
        const val SEND_MS = 3000L

        /** the game's own chat prefix for [d], typed into the empty box (the game turns it into the header at the space) */
        fun prefixOf(d: Dest): String = when {
            d.type == "SAY" -> "/s "
            d.type == "PARTY" -> "/p "
            d.type == "RAID" -> "/ra "
            d.type == "GUILD" -> "/g "
            d.type == "YELL" -> "/y "
            d.type == "REPLY" -> "/r "
            d.type == "WHISPER" -> "/w ${ChatNames.forCommand(d.name)} "
            d.type.startsWith("CHANNEL:") -> "/${d.type.substringAfter(":")} "
            else -> "/s "
        }

        /** the box's whisper name against ours: the same person with or without the realm, any case */
        fun sameName(a0: String, b0: String): Boolean {
            // Linux edition 2026-12-18 (the Thor log: "The game's chat box whispers Widie-Chilly" for Widie Chilly): a two-word name
            // goes out as First-Last (ChatNames.forCommand), so the box's First-Last and our First Last are the same person
            val a = ChatNames.forCommand(a0); val b = ChatNames.forCommand(b0)
            if (a.equals(b, ignoreCase = true)) return true
            return a.substringBefore("-").equals(b.substringBefore("-"), ignoreCase = true) && (!a.contains('-') || !b.contains('-'))
        }
    }
}
