-- i193 (Linux Streaming Edition, 2026-11-30, the user: "i cannot buy on AH, when i press the buy button, it chooses text input"): the
-- game's own focus in the commodity's buy quantity box is cleared (the remote's keys would be typed into it); the app's own is kept
local N, ACT = __N, __ACT
local out = {}
local function chk(n, c, got) out[#out + 1] = (c and "PASS " or "FAIL ") .. n .. ((not c and got ~= nil) and (" -> " .. tostring(got)) or "") end
local function box() local b = { cleared = 0, shown = true }; function b:ClearFocus() self.cleared = self.cleared + 1 end
    function b:SetFocus() end; function b:IsVisible() return self.shown end; return b end
local qty, search = box(), box()
AuctionHouseFrame = { CommoditiesBuyFrame = { BuyDisplay = { QuantityInput = { InputBox = qty } } }, SearchBar = { SearchBox = search } }
chk("the game's quantity focus: cleared, nothing in focus", N.ahFocusGuard(qty) == nil and qty.cleared == 1, qty.cleared)
chk("the search box's focus: kept", N.ahFocusGuard(search) == search and search.cleared == 0)
chk("no focus: nothing", N.ahFocusGuard(nil) == nil)
ACT.ahfocus("buyqty")
chk("the app's own quantity focus (ahfocus buyqty): kept", N.ahFocusGuard(qty) == qty and qty.cleared == 1, qty.cleared)
chk("... while it stays", N.ahFocusGuard(qty) == qty and qty.cleared == 1, qty.cleared)
N.ahFocusGuard(nil)
chk("it went, the game's next one: cleared", N.ahFocusGuard(qty) == nil and qty.cleared == 2, qty.cleared)
AuctionHouseFrame = nil
return table.concat(out, "\n")
