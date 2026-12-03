package com.jrees.wowcompanion

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Linux Streaming Edition, the 2026-11-27 test session's fixes:
 *  - the Controller room's switches by keys (padtab's page-4 codes 16-21 since the 1.0.43 merge, Book b91; were page-3 30-35, Book b85), never the spells row's stream click;
 *  - the background art waits while a stream runs ([PlayGate.artGameBusy]), as the indoor bake does.
 */
class StreamFixes1127Test {
    private val prefix = listOf(PadMapModel.ROW_PADTAB to 39, PadMapModel.ROW_PADTAB to 38, PadMapModel.ROW_PADTAB to 0)

    @Test fun switchesGoAsPadtabPage4Codes() {
        assertEquals(prefix + (PadMapModel.ROW_PADTAB to 17), PadMapModel.switchCells("dpad", true))
        assertEquals(prefix + (PadMapModel.ROW_PADTAB to 16), PadMapModel.switchCells("dpad", false))
        assertEquals(prefix + (PadMapModel.ROW_PADTAB to 19), PadMapModel.switchCells("cc", true))
        assertEquals(prefix + (PadMapModel.ROW_PADTAB to 18), PadMapModel.switchCells("cc", false))
        assertEquals(prefix + (PadMapModel.ROW_PADTAB to 21), PadMapModel.switchCells("sa", true))
        assertEquals(prefix + (PadMapModel.ROW_PADTAB to 20), PadMapModel.switchCells("sa", false))
        assertEquals(PadMapModel.switchCells("dpad", true), PadMapModel.dpadCells(true))
        assertNull(PadMapModel.switchCells("cbshow", true))                // the app's own settings send nothing
        assertTrue("every switch cell is on padtab, a key row", PadMapModel.switchCells("cc", true)!!.all { it.first == PadMapModel.ROW_PADTAB })
    }

    @Test fun switchCodesDoNotOverlapOtherPage4Codes() {
        val ranges = PadMapModel.PAGE4_CODES.values.toList()
        for (i in ranges.indices) for (j in i + 1 until ranges.size) {
            assertTrue("${ranges[i]} and ${ranges[j]} overlap", ranges[i].last < ranges[j].first || ranges[j].last < ranges[i].first)
        }
        assertTrue("page-4 codes stay inside 0-39", ranges.all { it.first >= 0 && it.last <= 39 })
        assertEquals(15, PadMapModel.P4_CROOM)
        assertEquals(PadMapModel.page4(15), PadMapModel.croomCells())
    }

    @Test fun backgroundArtWaitsWhileStreaming() {
        assertTrue(PlayGate.artGameBusy(localGame = false, streamOnly = true, streaming = true))
        assertFalse(PlayGate.artGameBusy(localGame = false, streamOnly = true, streaming = false))
        assertTrue(PlayGate.artGameBusy(localGame = true, streamOnly = true, streaming = false))
        assertFalse("upstream's rule: a stream alone never pauses the art", PlayGate.artGameBusy(localGame = false, streamOnly = false, streaming = true))
    }
}
