package com.jrees.wowcompanion

import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * cb21 THE ITEM POUCH (Linux Streaming Edition, 2026-12-09; the user: "Tap to cast bar with items on, like toys, food etc, bindable by
 * the user"; the picks: "Start with 8, one shared pouch. Only for tap to cast bar."), the app's logic: the document's pouch slot and
 * `u` / `ul` ([CastStripModel.parse]), the pouch slot's tap ([CastBarArrange.tap] -> [CastBarArrange.Act.Pouch], in a fight too), a pouch
 * item's cell ([CastStripModel.pouchCell]) and the edits' columns (Book b103: [CastBarArrange.pouchOnBar] / [pouchClear] / [pouchPut]).
 * tools/test_castbar_pouch.py proves the add-on half with the same columns.
 */
class CastBarPouchTest {
    private fun bar(json: String) = CastStripModel.parse(JSONObject(json))!!
    private val A = CastBarArrange
    private val P = CastStripModel.PADTAB

    /** slot 3 = the pouch; the pouch: 1 a potion (cell 0 of "castbaru" since cb25, 7 left), 4 the Hearthstone waiting (a fight's edit), the rest empty */
    private val doc = """{"type":"castbar","v":"cb21","n":8,"any":1,"mac":1,"pick":8,"pp":[39,19],"fl":1,"pl":1,"ul":1,"e":[
        {"s":1,"id":403,"i":136048,"c":0},{"s":3,"k":"pouch"}],
        "u":[{"s":1,"k":"item","id":118,"i":134829,"ct":7,"cons":1,"c":0},{"s":4,"k":"item","id":6948,"i":134414,"q":1},
             {"s":2,"k":"item","id":5,"c":9}]}"""

    @Test fun theDocument() {
        val b = bar(doc)
        assertTrue(b.pouchLayer)
        assertEquals("the pouch's slot on the bar", 2, b.pouchSlot)
        val s = b.slots[2]
        assertEquals(CastStripModel.Kind.POUCH, s.kind)
        assertTrue("the pouch counts as set (no + there)", s.filled)
        assertNull("... with no cell", s.cell)
        assertEquals(118, b.pouch[0].id)
        assertEquals(0, b.pouch[0].cell)
        assertEquals("cb25: the pouch's own row", "castbaru", b.pouchRow)
        assertEquals(7, b.pouch[0].countShown)
        assertTrue("a waiting pouch item: dimmed, no cell", b.pouch[3].queued && b.pouch[3].cell == null)
        assertNull("a cell outside 0-7 is not taken", b.pouch[1].cell)
        val old = bar("""{"type":"castbar","v":"cb20","n":8,"any":1,"pick":8,"pp":[39,19],"e":[]}""")
        assertFalse("an add-on before cb21: no pouch", old.pouchLayer)
        assertEquals(-1, old.pouchSlot)
    }

    @Test fun theTaps() {
        val b = bar(doc)
        assertEquals("the pouch's slot opens the pouch", CastBarArrange.Act.Pouch(2), A.tap(b, 2, fight = false, party = false, locked = false))
        assertEquals("... in a fight too", CastBarArrange.Act.Pouch(2), A.tap(b, 2, fight = true, party = false, locked = true))
        assertFalse("the pouch's slot is no +", A.plus(b, 2))
        assertTrue("it can be lifted and moved as any slot", A.liftable(b, 2))
        assertEquals(CastStripModel.POUCH_ROW to 0, CastStripModel.pouchCell(b, 0))
        assertNull("a waiting item has no tap", CastStripModel.pouchCell(b, 3))
        assertNull("an empty pouch slot has no tap", CastStripModel.pouchCell(b, 5))
    }

    @Test fun theEditsColumns() {
        val p4 = PadMapModel.page4(A.P4_EDIT)
        assertEquals("the pouch onto bar slot 3: 15, 29, 9, 23 (Book b112: the pouch's op 29 first)", p4 + listOf(P to 29, P to 9, P to 23), A.pouchOnBar(2))
        assertEquals("pouch slot 5 emptied: 15, 29, 25", p4 + listOf(P to 29, P to 25), A.pouchClear(4))
        // 118 = 0x000076: 0, 0, 0, 0, 7, 6 -> 0, 16, 0, 16, 7, 22
        assertEquals(p4 + listOf(P to 29, P to 32, P to 0, P to 16, P to 0, P to 16, P to 7, P to 22), A.pouchPut(1, 118))
        // 6948 = 0x001B24: 0, 0, 1, 11, 2, 4 -> 0, 16, 1, 27, 2, 20
        assertEquals(p4 + listOf(P to 29, P to 35, P to 0, P to 16, P to 1, P to 27, P to 2, P to 20), A.pouchPut(4, 6948))
        assertNull(A.pouchPut(8, 118)); assertNull(A.pouchPut(0, 0)); assertNull(A.pouchClear(-1)); assertNull(A.pouchOnBar(8))
        for (slot in 0 until 8) for (id in listOf(1, 118, 6948, 0x111111, 0xFFFFFF)) {
            val c = A.pouchPut(slot, id)!!.map { it.second }
            assertTrue("never the same column twice in a row (TapPad's repeat guard): $c", c.zipWithNext().none { (a, b) -> a == b })
        }
        for (slot in 0 until 8) {
            val c = (A.pouchClear(slot)!! + A.pouchOnBar(slot)!!).map { it.second }
            assertTrue(c.zipWithNext().none { (a, b) -> a == b })
        }
    }

    /** cb22: a toy in the pouch reads as an item with no count; the radial's document lists the toys for the picker */
    @Test fun toys() {
        val b = bar("""{"type":"castbar","v":"cb22","n":8,"any":1,"pick":8,"pp":[39,19],"ul":1,"e":[],
            "u":[{"s":6,"k":"toy","id":54452,"n":"Ethereal Portal","i":1337,"c":5}]}""")
        val t = b.pouch[5]
        assertEquals(CastStripModel.Kind.ITEM, t.kind)
        assertEquals(54452, t.id)
        assertNull("no count on a toy", t.countShown)
        assertEquals(CastStripModel.POUCH_ROW to 5, CastStripModel.pouchCell(b, 5))
        val r = RadialModel.parse(JSONObject("""{"type":"radial","v":"r40","r":{"items":[],"row":"radial","cells":8,
            "cand":[{"id":118,"src":"bag","n":"Potion","i":1},{"id":54452,"src":"toy","n":"Ethereal Portal","i":1337}]}}"""))!!
        assertEquals(listOf(RadialModel.Toy(54452, "Ethereal Portal", 1337)), r.toys)
    }
}
