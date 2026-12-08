package com.jrees.wowcompanion

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** rb1 (the user, 2026-12-08: "rumble settings ... patterns ... toggle for low hp, low mana, attacked in pvp"): the pure parts */
class RumbleTest {
    @Test fun sixPatternsEachAWaveform() {
        assertEquals(listOf("Tap", "Double", "Triple", "Long", "Heartbeat", "Rising"), Rumble.Pattern.values().map { it.label })
        for (p in Rumble.Pattern.values()) {
            assertEquals(p.label, p.timings.size, p.amps.size)
            assertEquals("${p.label} starts at once", 0L, p.timings[0])
            assertTrue("${p.label} buzzes", p.amps.any { it > 0 })
            assertTrue("${p.label} is short (< 1 s)", p.ms in 50L..1000L)
        }
        // the rhythm's count of buzzes: bz / bz-bz / bz-bz-bz / bzzzz
        fun buzzes(p: Rumble.Pattern) = p.amps.count { it > 0 }
        assertEquals(1, buzzes(Rumble.Pattern.TAP)); assertEquals(2, buzzes(Rumble.Pattern.DOUBLE))
        assertEquals(3, buzzes(Rumble.Pattern.TRIPLE)); assertEquals(1, buzzes(Rumble.Pattern.LONG))
        assertTrue(Rumble.Pattern.LONG.ms > 3 * Rumble.Pattern.TAP.ms)
        // Rising climbs
        val r = Rumble.Pattern.RISING.amps.drop(1)
        assertEquals(r.sorted(), r)
    }

    @Test fun strengthScalesButNeverSilencesAStep() {
        for (p in Rumble.Pattern.values()) for (s in Rumble.Strength.values()) {
            val a = Rumble.amps(p, s)
            for (i in a.indices) {
                if (p.amps[i] == 0) assertEquals(0, a[i]) else assertTrue(a[i] in 1..255)
                assertTrue(a[i] <= p.amps[i])
            }
        }
        assertEquals(255, Rumble.amps(Rumble.Pattern.TAP, Rumble.Strength.HIGH)[1])
        assertTrue(Rumble.amps(Rumble.Pattern.TAP, Rumble.Strength.LOW)[1] < Rumble.amps(Rumble.Pattern.TAP, Rumble.Strength.MEDIUM)[1])
    }

    @Test fun triggersDefaultsAndEvents() {
        // on out of the box: low health and the three pop-up kinds; the rest opt-in
        assertEquals(setOf(Rumble.Trigger.LOW_HP, Rumble.Trigger.QUEUE, Rumble.Trigger.INVITE, Rumble.Trigger.SUMMON),
            Rumble.Trigger.values().filter { it.def != null }.toSet())
        assertEquals(Rumble.Pattern.HEARTBEAT, Rumble.Trigger.LOW_HP.def)
        // held states repeat; the rest are one-shots
        assertEquals(setOf(Rumble.Trigger.LOW_HP, Rumble.Trigger.BREATH), Rumble.Trigger.values().filter { it.repeatMs > 0 }.toSet())
        // the add-on's event names (Trail.lua's WC.hap)
        for ((ev, t) in listOf("lowhp" to Rumble.Trigger.LOW_HP, "pvp" to Rumble.Trigger.PVP, "death" to Rumble.Trigger.DEATH,
                "petdeath" to Rumble.Trigger.DEATH, "loc" to Rumble.Trigger.LOSS_OF_CONTROL, "combat" to Rumble.Trigger.COMBAT,
                "whisper" to Rumble.Trigger.WHISPER)) assertEquals(ev, t, Rumble.Trigger.ofEvent(ev))
        assertNull(Rumble.Trigger.ofEvent("nope"))
        // ids are unique, each the settings tile's (ControllerTiles / RumblePictures key on them; those hold Android paints, so no
        // off-device load here) and of the Rumble tiles' family
        assertEquals(Rumble.Trigger.values().size, Rumble.Trigger.values().map { it.id }.toSet().size)
        for (t in Rumble.Trigger.values()) { assertTrue(t.id, t.id.startsWith("rb_")); assertEquals(t.id, t, Rumble.Trigger.of(t.id)) }
    }

    @Test fun everyOldCuePopUpKeepsABuzz() {
        // Q10's one-buzz list (DialogView, before rb1): each one now has its trigger
        val q10 = setOf("PARTY_INVITE", "LFG_INVITE", "PVP_READY", "LFG_READY", "READY_CHECK", "LFG_READYCHECK", "LFD_ROLECHECK",
            "PVP_ROLECHECK", "LFGLIST_INVITE", "RESURRECT", "RESURRECT_NO_SICKNESS", "RESURRECT_NO_TIMER", "CONFIRM_SUMMON", "DUEL_REQUESTED")
        assertEquals(q10, Rumble.POPUPS.keys)
        assertEquals(Rumble.Trigger.QUEUE, Rumble.POPUPS["READY_CHECK"]); assertEquals(Rumble.Trigger.INVITE, Rumble.POPUPS["DUEL_REQUESTED"])
        assertEquals(Rumble.Trigger.SUMMON, Rumble.POPUPS["CONFIRM_SUMMON"])
    }
}
