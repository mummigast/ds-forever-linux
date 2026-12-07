package com.jrees.wowcompanion

/**
 * POP-UPS AND LOOT ROLLS WITH THE PAD IN A FIGHT (combat_nav; the user's decision 1, 2026-11-11: "those scenarios should be built on the
 * bottom screen"). Every key is carried at the pull now (PadMap m134), so the game's own A / B on a pop-up or its roll frame never sees
 * the press while the app has the pad (PadOwnerSync's room mode). DialogView answers the mirror itself, one tap on the button's own cell:
 *  - a pop-up: A = its first button (never a delayed one, never the QUIT dialog's "Exit now": the user's standing ruling), B = its second
 *    (Dialogs d16's A / B rule for a pop-up the game did not focus);
 *  - a loot roll: A Need, X Greed (or Transmogrification when Greed is not allowed), B Pass (the game's own roll frame keys), the D-pad's
 *    Left / Right between the rolls. Pure (DialogPadTest).
 */
object DialogPad {
    class B(val k: Int, val on: Boolean, val cell: Int)

    /** the button number [key] answers on a dialog, or null */
    fun dialogButton(key: String, buttons: List<B>, delayed: Boolean, quit: Boolean, safe: Int = 0, never: Int = 0): Int? {
        // d33: a pop-up with a safe answer: A and B are that answer, the never-button is no answer at all
        val k = if (safe > 0 && (key == "PAD1" || key == "PAD2")) safe else when (key) { "PAD1" -> 1; "PAD2" -> 2; else -> return null }
        if (k == never) return null
        if (k == 1 && (delayed || quit)) return null
        val b = buttons.firstOrNull { it.k == k } ?: return null
        return if (b.on && b.cell >= 0) k else null
    }

    /**
     * camp-exit (build 1462, the user: "when exiting the game and the timer pops up it doesnt have the 'exit now' option that it normally
     * should"): the QUIT countdown's "Exit Now" (its button 1, the game's ForceQuit) is the player's alone. [finger] = a finger on its
     * drawn button (Dialogs d32 mirrors it with its cell, as the game shows it): yes. Any press the APP makes by itself (the controller's
     * fallback tap, a pad answer in a fight, the safe close): never - the user's standing ruling "never press Exit Now" for the player.
     */
    fun mayPress(which: String?, k: Int, finger: Boolean, never: Int = 0): Boolean = k != never && (finger || !(which == "QUIT" && k == 1))

    /**
     * Issue #278 (the user's pick "Yes, protect", 2026-11-13): the game's "<a DS Forever add-on> has been blocked from an action" pop-up
     * (ADDON_ACTION_FORBIDDEN / ADDON_ACTION_BLOCKED) has Disable as button 1 - the game's own C_AddOns.DisableAddOn + ReloadUI - and A
     * on it switched a player's Spells off for good. Dialogs d33 sends such a pop-up for OUR add-ons with [safe] (2: Ignore) and [never]
     * (1: Disable): A and B press the safe button, and DS Forever never presses Disable (its copy refuses a finger on it too; the game's
     * AddOns list stays the player's way to turn an add-on off). The words a finger on Disable gets.
     */
    const val NEVER_NOTE = "Turn add-ons off in AddOns at character select."

    /**
     * THE CONTROLLER ONLY (the user, 2026-12-07, after three tests: the app's confirm on an auction-house purchase, then the window's
     * close, got the game's "WowCompanion has been blocked" every time; the game's own A on the same pop-up never did): these pop-ups
     * are answered by the player's own A / B in the game. The app draws them with their buttons greyed and the hint, and never taps
     * them - no finger, no controller fallback, no fight press ("disable the button in the app so we cant press it by accident").
     */
    val PAD_ONLY = setOf("BUYOUT_AUCTION", "BID_AUCTION", "CANCEL_AUCTION",
        // Interact i195: the same pop-ups whose A / B the add-on hands to the game while a room holds (N.POP_PASS): equip's soulbound
        "EQUIP_BIND", "AUTOEQUIP_BIND", "EQUIP_BIND_TRADEABLE", "USE_BIND")
    fun padOnly(which: String?) = which != null && which in PAD_ONLY
    const val PAD_ONLY_NOTE = "Press A to confirm, B to cancel"


    /** the roll kind [key] answers on a roll that allows [need] / [greed] / [transmog], or null */
    fun rollKind(key: String, need: Boolean, greed: Boolean, transmog: Boolean): String? = when (key) {
        "PAD1" -> if (need) "need" else null
        "PAD3" -> if (greed) "greed" else if (transmog) "transmog" else null
        "PAD2" -> "pass"
        else -> null
    }

    /** Left / Right: the roll id to show next among [ids] from [cur] (no wrap), or null when [key] is no move */
    fun rollMove(key: String, ids: List<Int>, cur: Int): Int? {
        val d = when (key) { "PADDLEFT" -> -1; "PADDRIGHT" -> 1; else -> return null }
        if (ids.isEmpty()) return null
        val i = ids.indexOf(cur).coerceAtLeast(0)
        return ids[(i + d).coerceIn(0, ids.size - 1)]
    }
}
