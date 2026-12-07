package com.jrees.wowcompanion

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** the AH purchase confirms are the controller's only (the user, 2026-12-07: our press on them got "WowCompanion has been blocked") */
class DialogPadOnlyTest {
    @Test fun theAuctionConfirmsAreTheControllersOnly() {
        for (w in listOf("BUYOUT_AUCTION", "BID_AUCTION", "CANCEL_AUCTION", "EQUIP_BIND", "AUTOEQUIP_BIND", "USE_BIND")) assertTrue(w, DialogPad.padOnly(w))
        for (w in listOf("PARTY_INVITE", "DEATH", "CONFIRM_LOOT_ROLL", null)) assertFalse("$w", DialogPad.padOnly(w))
    }
}
