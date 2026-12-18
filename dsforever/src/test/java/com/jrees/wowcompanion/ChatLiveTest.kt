package com.jrees.wowcompanion

import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

/**
 * chat45 LIVE CHAT (2026-12-07; the user: "I havnt been able to send a single whisper to people i have targeted, and chosen whisper
 * from the Y menu"): ChatLive opens the game's own chat box with ONE key, types the game's prefix and the message as keys, and presses
 * the game's Enter only when the add-on reports the box on the right chat with exactly the bytes typed.
 */
class ChatLiveTest {
    private class FakeIo : ChatLive.Io {
        var t = 1_000L
        val opens = ArrayList<Int>()
        val typed = ArrayList<Pair<Int, String>>()
        var enters = 0
        var escs = 0
        var openOk = true
        override fun open(col: Int): Boolean { opens += col; return openOk }
        override fun keys(back: Int, text: String) { typed += back to text }
        override fun enter() { enters++ }
        override fun esc() { escs++ }
        override fun now(): Long = t
    }

    private lateinit var io: FakeIo
    private lateinit var live: ChatLive
    private val events = ArrayList<ChatLive.Event>()

    @Before fun setUp() {
        InputSink.pcLayout = "se"
        io = FakeIo()
        live = ChatLive(io).apply { onEvent = { events += it } }
    }
    @After fun tearDown() { InputSink.pcLayout = ""; InputSink.chatBoxAt = 0L }

    @Test fun noPadPressWhileTheGameBoxHasTheKeyboard() {
        // the user's whisper test: pad key chords were typed into the open box as letters ("GhbKm")
        live.edit("hi", ChatLive.Dest("SAY"))
        assertFalse(InputSink.chatBoxOpen(io.t))
        box(false, op = "open")
        assertTrue(InputSink.chatBoxOpen(io.t))                 // our Enter is opening it: TapBridge already holds back
        box(true)
        assertTrue(InputSink.chatBoxOpen(io.t))
        box(false)
        assertFalse(InputSink.chatBoxOpen(io.t))
        box(true)
        assertFalse(InputSink.chatBoxOpen(io.t + InputSink.CHAT_BOX_MAX_MS))   // lapses by itself (a /reload ends the reports)
    }

    private fun box(on: Boolean, ty: String = "SAY", tgt: String = "", len: Int = 0, op: String = "state", ok: Boolean = true, why: String? = null,
                    pop: Boolean = false) = live.heard(op, ok, why, on, ty, tgt, len, pop)

    @Test fun aWhisperFromTheYMenuIsOneKeyThenTheNameAndWordsThenEnter() {
        val d = ChatLive.Dest("WHISPER", "Kaagi-Bloodbeard")
        live.edit("h", d)
        assertEquals(listOf(0), io.opens)                       // one key: the game's chat box, empty
        assertTrue(io.typed.isEmpty())                          // nothing typed before the box is there
        box(true, op = "open")
        assertEquals(listOf(0 to "/w Kaagi-Bloodbeard ", 0 to "h"), io.typed)
        live.edit("hej då!", d)
        assertEquals(0 to "ej då!", io.typed.last())            // only what differs; å and ! have keys on the Swedish layout
        assertTrue(live.send("hej då!", d))
        assertEquals(0, io.enters)                              // not before the add-on shows the box right
        box(true, "WHISPER", "Kaagi-Bloodbeard", "hej då!".toByteArray().size)
        assertEquals(1, io.enters)
        box(false)
        assertEquals(listOf<ChatLive.Event>(ChatLive.Event.Sent), events)
        assertFalse(live.active)
    }

    @Test fun enterWaitsForEveryByteAndTheRightChat() {
        val d = ChatLive.Dest("PARTY")
        live.send("hello", d)
        box(true, op = "open")
        assertEquals(listOf(0 to "/p ", 0 to "hello"), io.typed)
        box(true, "SAY", len = 5)                               // the prefix not taken yet
        box(true, "PARTY", len = 3)                             // letters still on their way
        assertEquals(0, io.enters)
        box(true, "PARTY", len = 5)
        assertEquals(1, io.enters)
    }

    @Test fun deletingInTheFieldDeletesInTheGameBox() {
        val d = ChatLive.Dest("SAY")
        live.edit("hello there", d)
        box(true, op = "open")
        live.edit("hello", d)
        assertEquals(6 to "", io.typed.last())
        live.edit("help", d)
        assertEquals(2 to "p", io.typed.last())
        // what is sent is what the field shows: the box is checked against "help", never an older text
        live.send("help", d)
        box(true, "SAY", len = 11)
        assertEquals(0, io.enters)
        box(true, "SAY", len = 4)
        assertEquals(1, io.enters)
    }

    @Test fun anotherChatMidwayRetypesThePrefix() {
        live.edit("hi", ChatLive.Dest("SAY"))
        box(true, op = "open")
        live.edit("hi", ChatLive.Dest("GUILD"))
        assertEquals(2 to "/g ", io.typed[io.typed.size - 2])   // the words out, the guild prefix in, then the words again
        assertEquals(0 to "hi", io.typed.last())
    }

    @Test fun theGamesOwnEnterOpensTheBoxAfterTheWatchIsArmed() {
        live.edit("hi", ChatLive.Dest("SAY"))
        assertEquals(listOf(0), io.opens)                       // one key: the add-on's watch (it opens nothing itself)
        box(false, op = "open")
        assertEquals(1, io.enters)                              // the game's own Enter (its OPENCHAT binding)
        assertTrue(io.typed.isEmpty())
        box(false, op = "open")
        assertEquals(1, io.enters)                              // once
        box(true)
        assertEquals(listOf(0 to "/s ", 0 to "hi"), io.typed)
    }

    @Test fun neverEnterOverAGamePopup() {
        live.send("hi", ChatLive.Dest("SAY"))
        box(false, op = "open", pop = true)                     // Enter would press the popup's first button ("Disable")
        assertEquals(0, io.enters)
        assertEquals("Close the game's popup first", (events.single() as ChatLive.Event.Refused).why)
    }

    @Test fun enterThatOpensNothingFallsBack() {
        live.send("hi", ChatLive.Dest("SAY"))
        box(false, op = "open")
        io.t += ChatLive.OPEN_MS + 1
        live.tick()
        assertTrue(live.broken)
        assertTrue((events.single() as ChatLive.Event.Refused).why.startsWith("Enter did not open"))
    }

    @Test fun aNameTheKeysCannotSpellIsRefused() {
        live.edit("yo", ChatLive.Dest("WHISPER", "Ëlfie"))
        assertTrue(io.opens.isEmpty())
        assertEquals("Can't type that name yet", (events.single() as ChatLive.Event.Refused).why)
    }

    @Test fun oldTextInTheBoxIsErasedBeforeThePrefix() {
        // the user's screenshot: "tes/w Coca-Monster test/w Coca-Monster /s /g /g t" - prefixes typed after old text never parse
        live.edit("t", ChatLive.Dest("GUILD"))
        box(false, op = "open")
        box(true, "WHISPER", "Coca-Monster", 22)
        assertEquals(listOf(22 to "/g ", 0 to "t"), io.typed)
    }

    @Test fun aBurstGoesAtATypistsPaceASingleKeyAtOnce() {
        val waits = java.util.Collections.synchronizedList(ArrayList<Long>())
        val keys = java.util.Collections.synchronizedList(ArrayList<Int>())
        InputSink.pause = { waits += it }
        InputSink.sink = object : InputSink.Sink {
            override fun key(xKeycode: Int, down: Boolean) { if (down) keys += xKeycode }
            override fun tap(fx: Float, fy: Float) {}
        }
        try {
            InputSink.chatKeys(0, "/g ")
            InputSink.chatKeys(0, "h")
            val done = java.util.concurrent.CountDownLatch(1)
            InputSink.chatKeys(0, ""); Thread { while (keys.size < 5) Thread.sleep(5); done.countDown() }.start()
            assertTrue(done.await(5, java.util.concurrent.TimeUnit.SECONDS))
            Thread.sleep(200)
            // "/g " = Shift+7 (lead, hold, lead, then the gap), g, space: each followed by a 40-90 ms gap; "h" alone: the plain 12 ms
            val gaps = waits.filter { it != InputSink.SHIFT_LEAD_MS && it != InputSink.KEY_HOLD_MS }
            assertEquals(4, gaps.size)
            assertTrue(gaps.take(3).all { it in InputSink.BURST_MIN_MS..InputSink.BURST_MAX_MS })
            assertEquals(12L, gaps.last())
        } finally { InputSink.sink = null; InputSink.pause = { Thread.sleep(it) } }
    }

    @Test fun charactersWithNoKeyAreRefusedByName() {
        assertFalse(live.send("mail me@home", ChatLive.Dest("SAY")))
        assertTrue((events.single() as ChatLive.Event.Refused).why.contains("@"))
        assertTrue(io.opens.isEmpty())
    }

    @Test fun anOlderAddOnFallsBackToTheTypedRows() {
        io.openOk = false
        live.edit("x", ChatLive.Dest("SAY"))
        assertTrue(live.broken)
        live.reset()
        assertFalse(live.broken)
    }

    @Test fun aBoxThatNeverOpensFallsBack() {
        live.send("x", ChatLive.Dest("SAY"))
        io.t += ChatLive.OPEN_MS + 1
        live.tick()
        assertTrue(live.broken)
        assertEquals("The game's chat box did not open", (events.single() as ChatLive.Event.Refused).why)
    }

    @Test fun leavingTheRoomShutsAnOpenBoxOnlyWhileItHasTheKeyboard() {
        live.edit("x", ChatLive.Dest("SAY"))
        live.cancel()                                           // still opening: no Esc now (it would open the game menu) ...
        assertEquals(0, io.escs)
        box(true, op = "open")                                  // ... the box that comes after is shut as it comes
        assertEquals(1, io.escs)
        live.edit("y", ChatLive.Dest("SAY"))
        box(true, op = "open")
        box(true, len = 1)
        live.cancel()
        assertEquals(2, io.escs)
        assertEquals(1 to "", io.typed.last())                   // emptied before Esc: WoW keeps a closed box's text
    }

    @Test fun aDraftPutBackOpensNoBox() {
        live.edit("draft", ChatLive.Dest("SAY"), open = false)
        assertTrue(io.opens.isEmpty())
    }

    @Test fun theSwedishLayoutKeys() {
        assertEquals(16 to true, InputSink.chatKey('/'))        // Shift+7
        assertEquals(34 to false, InputSink.chatKey('å'))
        assertEquals(48 to true, InputSink.chatKey('Ä'))
        assertEquals(47 to false, InputSink.chatKey('ö'))
        assertEquals(61 to false, InputSink.chatKey('-'))
        assertEquals(20 to true, InputSink.chatKey('?'))
        assertEquals(60 to true, InputSink.chatKey(':'))
        assertNull(InputSink.chatKey('@'))                      // AltGr: not typed
        assertNull(InputSink.chatKey('|'))
        InputSink.pcLayout = "us"
        assertEquals(61 to false, InputSink.chatKey('/'))
        assertNull(InputSink.chatKey('å'))
        assertNull(InputSink.chatKey('|'))
    }

    @Test fun prefixes() {
        assertEquals("/ra ", ChatLive.prefixOf(ChatLive.Dest("RAID")))
        assertEquals("/r ", ChatLive.prefixOf(ChatLive.Dest("REPLY")))
        assertEquals("/2 ", ChatLive.prefixOf(ChatLive.Dest("CHANNEL:2")))
        assertTrue(ChatLive.sameName("Kaagi", "kaagi-Bloodbeard"))
        assertFalse(ChatLive.sameName("Kaagi-Other", "Kaagi-Bloodbeard"))
        // 2026-12-18: the box carries First-Last for our "First Last" (ChatNames.forCommand)
        assertTrue(ChatLive.sameName("Widie-Chilly", "Widie Chilly"))
        assertFalse(ChatLive.sameName("Widie-Chilly", "Widie Other"))
    }
}
