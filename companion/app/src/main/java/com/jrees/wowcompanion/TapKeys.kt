package com.jrees.wowcompanion

import org.json.JSONObject

/**
 * L1, THE KEY CHANNEL (the user's pick 2026-10-09, "L1 key channel"; the add-on half is TapPad.lua pad10c, both Quests'). A pad
 * action goes out at the controller PRESS as keys instead of a click that waits for the face button's release ([TapQuiet]:
 * press -> tap p50 196 ms / p90 358 ms in Home's lat.log, nearly all of it that wait). A key binding never meets the game's
 * parked cursor, so keys need no quiet pad.
 *
 * pad10 CLOSED THE GAME (2026-10-09 13:50 / 14:03 / 14:04): Ctrl+Alt+Shift+F4 contains ALT+F4, Wine's window close. So pad10c:
 * CTRL-SHIFT only, and no Alt, F-key or system key EVER -- checked here again against [systemChord] (an independent copy of the
 * add-on's rule, and InputSink refuses them a third time).
 *
 * The add-on publishes in describe(): keys = { mods = "CTRL-SHIFT", ttl, rows = { <row name> = <row key> }, cols = [ 40 column keys,
 * "" where a key of the player's is taken ], s = this game session's token }. One cell = TWO keys, the row key (a no-action pick)
 * then the column key. A KEY IS NEVER SENT UNBOUND: WoW falls back to a key's PLAIN binding when a modified chord has none (Shift+1
 * fires action button 1), so a stale document -- the app replays the last one at its start -- or a rolled-back add-on could turn
 * CTRL-SHIFT-1 into the player's "1". So [script] needs the LIVE token from this session's handshake (TapBridge.onKeyTest) and the
 * document's token to match. [script] returns ONE `wckeys CTRL-SHIFT ...` line for InputSink, or null: then the whole batch stays
 * clicks (all or nothing, as [TapBridge.taps]). Only names from the add-on's alphabets are passed on.
 */
object TapKeys {
    const val MODS = "CTRL-SHIFT"
    val ROW_KEYS = setOf("INSERT", "HOME", "END", "PAGEUP", "PAGEDOWN", "UP", "DOWN", "LEFT", "RIGHT")
    val COL_KEYS: Set<String> = (('A'..'Z').map { it.toString() } + ('0'..'9').map { it.toString() } +
        listOf("MINUS", "EQUALS", "[", "]") +
        listOf("INSERT", "HOME", "END", "PAGEUP")).toSet()   // Linux Streaming Edition 11-18: columns 36-39 as layout-safe keys (TapPad KEY_COLX)
    /** the columns 36-39 that are navigation keys (TapPad KEY_COLX): never a far row's selector or cell */
    private val COLX = setOf("INSERT", "HOME", "END", "PAGEUP")
    /** TapPad's SECURE far rows (pad.secureRow): their columns 36-39 cannot go by keys */
    private val SECURE_FAR = setOf("bag0", "bag1", "bag2", "bag3", "bag4", "bag5", "binv", "idlg")
    /** what Windows / Wine / the launcher treat as system keys (with any Alt or Meta, every F-key, the numpad, the controller) */
    private val SYSTEM = setOf("ESCAPE", "ESC", "TAB", "ENTER", "RETURN", "SPACE", "BACKSPACE", "DELETE", "PRINTSCREEN", "SCROLLLOCK",
        "PAUSE", "NUMLOCK", "CAPSLOCK", "LWIN", "RWIN", "APPS", "MENU", "ALT", "LALT", "RALT")
    private val F_KEY = Regex("^F[0-9]+$")

    fun systemChord(mods: String, key: String): Boolean {
        val m = mods.uppercase().split('-').toSet()
        val k = key.uppercase()
        return "ALT" in m || "META" in m || k.isEmpty() || k in SYSTEM || F_KEY.matches(k) || k.startsWith("NUMPAD") || k.startsWith("PAD")
    }

    /** the document's session token, or null */
    fun session(pad: JSONObject?): String? = pad?.optJSONObject("keys")?.optString("s", "")?.takeIf { it.isNotEmpty() }

    private fun usable(pad: JSONObject?, liveSession: String?): JSONObject? {
        val keys = pad?.optJSONObject("keys") ?: return null
        if (keys.optString("mods") != MODS) return null
        if (liveSession == null || session(pad) != liveSession) return null
        return keys
    }

    /** the keys of one cell (row key, column key), or null when it has none */
    fun cellKeys(pad: JSONObject?, op: String, col: Int, liveSession: String?): Pair<String, String>? {
        val keys = usable(pad, liveSession) ?: return null
        val rk = keys.optJSONObject("rows")?.optString(op, "") ?: return null
        val cols = keys.optJSONArray("cols") ?: return null
        if (col < 0 || col >= cols.length()) return null
        val ck = cols.optString(col)
        // Linux Streaming Edition 11-18: a "page 2" row publishes its row key twice ("RIGHT RIGHT"), both sent before the column key
        val rks = rk.split(' ')
        // Linux Streaming Edition 2026-11-20 (TapPad pad27, THE FAR ROWS: vendor Buy, the bags, keytest): "DOWN DOWN <selector>", the row
        // key twice then a column key naming the far row. Columns 36-39 of a far row stay clicks (the add-on cannot rebind those keys)
        // Linux Streaming Edition 2026-11-27 (TapPad pad39, THE SECOND FAR BANK: the Spellbook row): "DOWN DOWN DOWN <selector>", the
        // row key three times then the selector; the same rules as a far row below
        if (rks.size == 4) {
            val sel = rks[3]
            if (rks[0] != rks[1] || rks[1] != rks[2] || rks[0] !in ROW_KEYS || systemChord(MODS, rks[0])) return null
            if (sel !in COL_KEYS || sel in COLX || systemChord(MODS, sel)) return null
            val sfx = keys.optJSONObject("sfx")?.optBoolean(op, false) == true
            if (ck !in COL_KEYS || (ck in COLX && !sfx) || systemChord(MODS, ck)) return null
            return rk to ck
        }
        if (rks.size == 3) {
            val sel = rks[2]
            if (rks[0] != rks[1] || rks[0] !in ROW_KEYS || systemChord(MODS, rks[0])) return null
            if (sel !in COL_KEYS || sel in COLX || systemChord(MODS, sel)) return null
            // 2026-11-21 (the user: a bag slot pick "an awful lot of clicks"; bmvq:36 had no keys, so the whole pick went as 3 clicks):
            // only the SECURE far rows (the bags' use rows, worn gear) keep 36-39 as clicks; a plain far row's dispatcher reads them
            // pad31 (keys.sfx = { row = true }): the secure far rows whose 36-39 "click" cells the add-on's router does itself (idlg)
            val sfx = keys.optJSONObject("sfx")?.optBoolean(op, false) == true
            if (ck !in COL_KEYS || (ck in COLX && op in SECURE_FAR && !sfx) || systemChord(MODS, ck)) return null
            return rk to ck
        }
        if (rks.size !in 1..2 || rks.toSet().size != 1) return null
        if (rks.any { it !in ROW_KEYS || systemChord(MODS, it) } || ck !in COL_KEYS || systemChord(MODS, ck)) return null
        return rk to ck
    }

    private fun gapLine(gapMs: Long) = "\nsleep ${"%.3f".format(java.util.Locale.ROOT, gapMs / 1000.0)}\n"

    /**
     * The batch as keys, or null (clicks). [gapMs] > 0 (a sequence that may press the SAME cell twice: its 0.25 s repeat guard):
     * one `wckeys` line per cell with the sleep between, as the clicks are spaced; else all the cells in one line.
     */
    fun script(pad: JSONObject?, cells: List<Pair<String, Int>>, gapMs: Long, liveSession: String?): String? {
        if (cells.isEmpty()) return null
        val pairs = cells.map { (op, col) -> cellKeys(pad, op, col, liveSession) ?: return null }
        // TapPad pad34 (the user, 2026-11-21: as few automated inputs as possible): a TYPING row (keys.sticky) stays picked in the
        // add-on after a column, so the next letter on the same row is its column key alone. Only while this app knows the row is
        // still picked: the last keys it sent ended on that row, less than STICKY_MS ago (the add-on keeps it KEY_STICKY_TTL, 2 s),
        // and the column is a plain one (36-39's navigation keys are always row keys in that mode). Anything else sent forgets it.
        val sticky = usable(pad, liveSession)?.optJSONObject("sticky")
        fun isSticky(op: String) = sticky?.optBoolean(op, false) == true
        val now = System.nanoTime() / 1_000_000L
        var row: String? = synchronized(this) { if (now - stickyAt <= STICKY_MS) stickyRow else null }
        val parts = cells.mapIndexed { i, (op, _) ->
            val (rk, ck) = pairs[i]
            val cont = row == op && isSticky(op) && ck !in COLX
            row = if (isSticky(op)) op else null
            if (cont) ck else "$rk $ck"
        }
        // Linux Streaming Edition, 2026-12-25 (the user: "after loot rolls, character and clicks dont react for maybe 2 seconds"): the
        // keys are spaced as the clicks are (TapSpacing.offsets: [gapMs], and a spaced row's REPEATED cell its MIN_MS), so a batch that
        // only needs its repeat spaced (the tooltip's stick hold: padtab 39 38 0 39 1) asks a short gap and no longer holds the one
        // worker - and every tap behind it, a roll's - for 4 x 400 ms
        val at = TapSpacing.offsets(cells, gapMs.coerceAtLeast(0L))
        synchronized(this) { stickyRow = row; stickyAt = now + (at.lastOrNull() ?: 0L) }
        if ((at.lastOrNull() ?: 0L) <= 0L) return "wckeys $MODS " + parts.joinToString(" ")
        val sb = StringBuilder("wckeys $MODS ").append(parts[0])
        for (i in 1 until parts.size) {
            val d = at[i] - at[i - 1]
            sb.append(if (d > 0L) gapLine(d) else "\n").append("wckeys $MODS ").append(parts[i])
        }
        return sb.toString()
    }

    private const val STICKY_MS = 1200L
    private var stickyRow: String? = null
    private var stickyAt = 0L
    /** the row is no longer known to be picked (keys refused, a sweep, a handshake by other means) */
    fun forgetSticky() = synchronized(this) { stickyRow = null }

    /**
     * THE SWEEP (before keys go live, on the user's word): every row key ALONE (a pick that just expires), then the add-on's own
     * "keytest" row key with each column key (keytest's cells do nothing in the game), [gapMs] apart. Each key is traced by the
     * add-on ("padkeytest") while its trace is on (the handshake's click starts it). Null without a live handshake or a keytest key.
     */
    fun sweep(pad: JSONObject?, gapMs: Long, liveSession: String?): String? {
        forgetSticky()
        val keys = usable(pad, liveSession) ?: return null
        val rowsObj = keys.optJSONObject("rows") ?: return null
        val kt = rowsObj.optString("keytest", "")
        if (kt !in ROW_KEYS) return null
        val rows = ArrayList<String>()
        for (name in rowsObj.keys()) {
            val k = rowsObj.optString(name, "")
            if (k in ROW_KEYS && !systemChord(MODS, k) && k !in rows) rows.add(k)
        }
        rows.sort()
        val cols = keys.optJSONArray("cols") ?: return null
        val lines = rows.map { "wckeys $MODS $it" }.toMutableList()
        for (i in 0 until cols.length()) {
            val c = cols.optString(i)
            if (c in COL_KEYS && !systemChord(MODS, c)) lines.add("wckeys $MODS $kt $c")
        }
        return lines.joinToString(gapLine(gapMs.coerceIn(100L, 1000L)))
    }
}
