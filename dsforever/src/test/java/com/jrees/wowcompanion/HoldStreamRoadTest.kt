package com.jrees.wowcompanion

import org.json.JSONObject
import org.junit.After
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Linux Streaming Edition (2026-11-30, the user on the 1.0.43 merge: over the stream the hold only cast on the release): THE STREAM'S
 * ROAD - while a stream runs, StreamTop's controller state goes through upstream's fire (HoldCast.streamPad) as WinHandler's does: a
 * press the add-on KEPT is let go for the PC at its fire point while still held; everything else passes as it is. Off = unchanged.
 */
class HoldStreamRoadTest {
    private val gates0 = HoldCast.gates
    private val schedule0 = HoldCast.schedule
    private val later0 = HoldCast.later
    @After fun clean() {
        HoldCast.streamEnd()
        PlayModes.current = PlayMode.LOCAL
        HoldCast.gates = gates0; HoldCast.schedule = schedule0; HoldCast.later = later0
        HoldCast.padReset(true); HoldCast.release.cn = null; HoldCast.release.ft = null; HoldCast.mapWhy = ""
        HoldCast.watch.reset(); HoldCast.watch.map = emptySet(); HoldCast.takeover.clear(); HoldCast.setResend(null); HoldCast.log = { }
        HoldCast.clock = { android.os.SystemClock.uptimeMillis() }; HoldCast.bandClock = { android.os.SystemClock.elapsedRealtime() }
    }

    private val mX = 0x4000; private val mA = 0x1000; private val mY = 0x8000; private val mB = 0x2000
    private fun holdmap(b: String) = JSONObject().put("type", "holdmap").put("on", true).put("b", b).put("why", "on").put("cn", 3).put("ft", 17)

    @Test fun theMasksMapToMoonlightsFlags() {
        assertEquals(mA, HoldCast.moonOf(1))
        assertEquals(mX, HoldCast.moonOf(1 shl 2))
        assertEquals(mY, HoldCast.moonOf(1 shl 3))
        assertEquals(0x0001 or 0x0008 or 0x0002 or 0x0004, HoldCast.moonOf(0xF0))   // up, right, down, left
        assertEquals("B is never in a mask", 0, HoldCast.moonOf(1 shl 1) and mB)
    }

    @Test fun aFreeTriggerCarriesTheCodeAPulledOneIsAsItIs() {
        assertEquals(6, HoldCast.trigByte(0, 6))
        assertEquals(0, HoldCast.trigByte(0, 0))
        assertEquals(200, HoldCast.trigByte(200, 6))
        assertEquals(255, HoldCast.trigByte(255, 3))
    }

    @Test fun theRoadOffChangesNothing() {
        PlayModes.current = PlayMode.STREAM
        assertFalse(HoldCast.streamRoad)
        assertArrayEquals(intArrayOf(mX or 0x0001, 0, 17), HoldCast.streamPad(mX or 0x0001, 0, 17, 1_000L))
        // upstream's rule stays while the road is off: a PC game's presses are not this pad's
        HoldCast.onMap(holdmap("bare:5"))
        assertTrue(HoldCast.watch.map.isEmpty())
        assertFalse(HoldCast.gates())
        assertEquals(0, HoldCast.markCode())
    }

    @Test fun theRoadOnLetsAKeptPressGoForThePcAtItsFirePoint() {
        PlayModes.current = PlayMode.STREAM
        var now = 10_000L
        HoldCast.clock = { now }; HoldCast.bandClock = { now }
        HoldCast.later = { _, _ -> }
        var scheduled = HoldRelease.NEVER
        HoldCast.schedule = { scheduled = it }
        HoldCast.onMap(holdmap("bare:5"))                                        // came before the stream: kept for the road
        var resent = 0
        HoldCast.streamStart(Runnable { resent++ })
        assertTrue(HoldCast.streamRoad)
        assertEquals("the map shows with the road on", setOf(HoldCast.key(0, 5)), HoldCast.watch.map)
        HoldCast.gates = { HoldCast.streamRoad }                                 // the real gate's other parts ask SetupBridge (no app here)
        // X down: it goes to the PC at once, as made
        val down = HoldCast.streamPad(mX, 0, 0, now)
        assertTrue("X goes down for the PC", down[0] and mX != 0)
        now += 150
        HoldCast.onFacecast(JSONObject().put("type", "facecast").put("pos", 5).put("hk", "keep").put("kind", "holdkeep").put("lay", "bare")
            .put("key", "PAD3").put("need", 3))
        assertTrue("the keep word schedules the fire", scheduled in 10_150L..10_700L)
        now = 10_678L; HoldCast.fireNow(now)
        assertTrue("fired: the stream's state sent again", resent >= 1)
        val held = HoldCast.streamPad(mX or 0x0100, 0, 0, now)                    // X still held (and LB)
        assertEquals("X is up for the PC at its fire point, still held", 0, held[0] and mX)
        assertTrue("every other bit as it is", held[0] and 0x0100 != 0)
        // let go afterwards: nothing new for the PC
        val up = HoldCast.streamPad(0, 0, 0, now + 200)
        assertEquals(0, up[0] and mX)
        assertEquals(0, HoldCast.forcedMask())
        // the stream ends: the road off, nothing pending, the map the PC's again
        HoldCast.streamEnd()
        assertFalse(HoldCast.streamRoad)
        assertTrue(HoldCast.watch.map.isEmpty())
    }

    @Test fun aReplayedMapBeforeTheStreamIsUsedOnceItStarts() {
        PlayModes.current = PlayMode.LOCAL                                       // the app just started: not streaming yet
        HoldCast.onMapReplay(holdmap("lt:6"))
        assertTrue("not the local game's", HoldCast.watch.map.isEmpty())
        PlayModes.current = PlayMode.STREAM
        HoldCast.streamStart(Runnable { })
        assertEquals(setOf(HoldCast.key(1, 6)), HoldCast.watch.map)
        assertEquals(3, HoldCast.release.cn)
        HoldCast.onMapReplay(holdmap("bare:5"))                                  // a later replay with the road on: at once
        assertEquals(setOf(HoldCast.key(0, 5)), HoldCast.watch.map)
    }

    @Test fun streamTopFeedsTheRoad() {
        val root = generateSequence(java.io.File("").absoluteFile) { it.parentFile }.first { java.io.File(it, "dsforever").isDirectory }
        val t = java.io.File(root, "dsforever/src/main/java/com/jrees/wowcompanion/stream/StreamTop.kt").readText()
        assertTrue(t.contains("com.jrees.wowcompanion.HoldCast.streamPad(s.buttons, s.lt, s.rt,"))
        assertTrue(t.contains("com.jrees.wowcompanion.HoldCast.streamStart("))
        assertTrue(t.contains("com.jrees.wowcompanion.HoldCast.streamEnd()"))
    }
}
