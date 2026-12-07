package com.jrees.wowcompanion

import org.json.JSONArray
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * p30 (the user, 2026-12-07: "when looking at weapons or armor in tradeskill windows, i cant compare it to what i have now, we need to be
 * able to do that"): a crafted piece of gear shows what it would change against what is worn, under its tooltip.
 */
class ProfessionsCompareTest {
    private fun stat(k: String, n: String, v: Int) = JSONObject().put("k", k).put("n", n).put("v", v)

    private fun book(equip: String?, stats: JSONArray?): ProfessionsModel.Book {
        val out = JSONObject().put("item", 123).put("name", "Golden Scale Bracers").put("q", 2)
        if (equip != null) out.put("equip", equip)
        if (stats != null) out.put("stats", stats)
        val r = JSONObject().put("id", 7).put("name", "Golden Scale Bracers").put("out", out)
        return ProfessionsModel.parseBook(JSONObject().put("id", 164).put("name", "Blacksmithing").put("r", JSONArray().put(r)))
    }

    private val words = BagsCompare.Words()

    @Test fun bracersAgainstTheWornBracers() {
        val b = book("INVTYPE_WRIST", JSONArray().put(stat("ITEM_MOD_STAMINA_SHORT", "Stamina", 5)).put(stat("ITEM_MOD_STRENGTH_SHORT", "Strength", 3)))
        val worn = JSONObject().put("slots", JSONArray().put(JSONObject().put("slot", 9).put("id", 99).put("name", "Old Bracers")
            .put("stats", JSONArray().put(stat("ITEM_MOD_STAMINA_SHORT", "Stamina", 2)))))
        val lines = ProfessionsModel.compare(b.recipes[0], worn, words).map { it.t }
        assertTrue(lines.toString(), lines.contains("Stat changes"))
        assertTrue(lines.toString(), lines.any { it.contains("3") && it.contains("Stamina") })
        assertTrue(lines.toString(), lines.any { it.contains("3") && it.contains("Strength") })
    }

    @Test fun anEmptySlotIsAllGains() {
        val b = book("INVTYPE_WRIST", JSONArray().put(stat("ITEM_MOD_STAMINA_SHORT", "Stamina", 5)))
        val lines = ProfessionsModel.compare(b.recipes[0], JSONObject().put("slots", JSONArray()), words).map { it.t }
        assertTrue(lines.toString(), lines.any { it.contains("5") && it.contains("Stamina") })
    }

    @Test fun notGearOrNothingKnownIsNoCompare() {
        assertEquals(0, ProfessionsModel.compare(book(null, null).recipes[0], JSONObject().put("slots", JSONArray()), words).size)
        assertEquals(0, ProfessionsModel.compare(book("INVTYPE_WRIST", JSONArray()).recipes[0], null, words).size)
    }
}
