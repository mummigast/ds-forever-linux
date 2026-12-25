package com.jrees.wowcompanion

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Linux Streaming Edition, 2026-12-25 (the user: "we need to add åäö to keyboard"): a board that carries UTF-8 ([ChatKeys.accents]:
 * Chat, Interact's fields) shows the Swedish letters page; every other board keeps the plain one.
 */
class SwedishKeysTest {

    private fun keys(layout: ChatKeys.Layout, accents: Boolean) = ChatKeys(layout).apply { this.accents = accents; open() }

    @org.junit.Before fun swedishOn() { ChatKeys.nordicPref = true }

    private fun ChatKeys.letters(): List<String> = layoutRows().map { r ->
        r.cells.joinToString("") { (it.key as? ChatKeys.Key.Ch)?.c?.toString() ?: "" }
    }

    private fun ChatKeys.at(ch: Char): Pair<Int, Int> {
        for ((r, row) in layoutRows().withIndex()) for ((c, cell) in row.cells.withIndex()) if (cell.key == ChatKeys.Key.Ch(ch)) return r to c
        error("no key $ch")
    }

    @Test fun aUtf8BoardHasTheSwedishRows() {
        for (l in listOf(ChatKeys.Layout.DEFAULT, ChatKeys.Layout.NO_SWAP)) {
            val k = keys(l, true)
            val rows = k.letters()
            assertEquals("1234567890+", rows[0])
            assertEquals("qwertyuiopå", rows[1])
            assertEquals("asdfghjklöä", rows[2])
            assertEquals("zxcvbnm", rows[3])
        }
    }

    @Test fun otherBoardsStayPlain() {
        assertEquals("qwertyuiop", keys(ChatKeys.Layout.DEFAULT, false).letters()[1])
        assertEquals("qwertyuiop", keys(ChatKeys.Layout.SIGN_IN, true).letters()[1])   // a sign-in board never has them
    }

    @Test fun theyTypeAndShiftGivesCapitals() {
        val k = keys(ChatKeys.Layout.NO_SWAP, true)
        val (r, c) = k.at('å')
        assertEquals(ChatKeys.Act.Text("Bå"), k.touch(r, c, "B"))
        k.pressKey(ChatKeys.Key.Shift, "")
        val (r2, c2) = k.at('ö')
        assertEquals(ChatKeys.Act.Text("Ö"), k.touch(r2, c2, ""))
        val (r3, c3) = k.at('ä')
        assertEquals(ChatKeys.Act.Text("Öä"), k.touch(r3, c3, "Ö"))
        val (r4, c4) = k.at('+')
        assertEquals(ChatKeys.Act.Text("1+"), k.touch(r4, c4, "1"))
    }

    @Test fun thePageFitsItsWidestRow() {
        val sv = keys(ChatKeys.Layout.DEFAULT, true).layoutRows()
        assertEquals(11.5f, ChatKeyboard.unitsOf(sv), 0.001f)
        assertEquals(10f, ChatKeyboard.unitsOf(keys(ChatKeys.Layout.DEFAULT, false).layoutRows()), 0.001f)
        // each row inside the page
        for (r in sv) assertTrue(r.lead + r.cells.sumOf { it.w.toDouble() }.toFloat() <= 11.5f)
    }

    @Test fun switchingBoardsKeepsTheCursorOnAKey() {
        val k = keys(ChatKeys.Layout.DEFAULT, true)
        val (r, c) = k.at('å')
        k.touch(r, c, "")
        k.accents = false
        assertTrue(k.col < k.layoutRows()[k.row].size)
        assertFalse(k.layoutRows()[1].cells.any { it.key == ChatKeys.Key.Ch('å') })
    }

    @Test fun theToggleKeyFlipsTheLettersAndIsKept() {
        val k = keys(ChatKeys.Layout.DEFAULT, true)
        var told: Boolean? = null
        k.onNordic = { told = it }
        fun nordicAt(): Pair<Int, Int> {
            for ((r, row) in k.layoutRows().withIndex()) for ((c, cell) in row.cells.withIndex()) if (cell.key == ChatKeys.Key.Nordic) return r to c
            error("no toggle")
        }
        val (r, c) = nordicAt()
        assertEquals(ChatKeys.Act.Glow, k.touch(r, c, ""))
        assertEquals(false, told)
        assertEquals("qwertyuiop", k.letters()[1])
        // the plain page keeps the key, so it flips back
        val (r2, c2) = nordicAt()
        k.touch(r2, c2, "")
        assertEquals("qwertyuiopå", k.letters()[1])
        // one choice for every board
        ChatKeys.nordicPref = false
        assertEquals("qwertyuiop", keys(ChatKeys.Layout.NO_SWAP, true).letters()[1])
        ChatKeys.nordicPref = true
    }

    @Test fun noToggleWithoutUtf8() {
        for (k in listOf(keys(ChatKeys.Layout.DEFAULT, false), keys(ChatKeys.Layout.SIGN_IN, true)))
            assertFalse(k.layoutRows().any { r -> r.cells.any { it.key == ChatKeys.Key.Nordic } })
    }

    @Test fun everyRowFitsWithTheToggle() {
        ChatKeys.nordicPref = false
        val plain = keys(ChatKeys.Layout.DEFAULT, true).layoutRows()
        assertEquals(10f, ChatKeyboard.unitsOf(plain), 0.001f)
        ChatKeys.nordicPref = true
    }
}
