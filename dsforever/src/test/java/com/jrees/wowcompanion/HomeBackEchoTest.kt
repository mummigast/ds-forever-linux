package com.jrees.wowcompanion

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * fix/dj-b-echo (the user, 2026-12-15: "When I look at a dungeon, and then press B for back, it closes DJ out to homescreen"): the game's
 * copy of a B the room already took directly is not a second B.
 */
class HomeBackEchoTest {
    @Test fun theGamesCopyOfTheRoomsOwnBIsIgnored() {
        assertTrue("same room, right after", HomeBack.isDirectBEcho("QUESTS", "QUESTS", 1000L, 1330L))
        assertFalse("too late: the player's own next B", HomeBack.isDirectBEcho("QUESTS", "QUESTS", 1000L, 2000L))
        assertFalse("another room on screen", HomeBack.isDirectBEcho("QUESTS", "MAP", 1000L, 1100L))
        assertFalse("no direct B yet", HomeBack.isDirectBEcho(null, "QUESTS", 0L, 100L))
        assertFalse("a clock before the press", HomeBack.isDirectBEcho("QUESTS", "QUESTS", 1000L, 900L))
    }
}
