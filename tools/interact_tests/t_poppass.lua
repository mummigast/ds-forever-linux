-- i195 A / B GO TO THE GAME'S OWN POP-UP (the user, 2026-12-07: our press on an equip's soulbound confirm / an auction buyout left the
-- game's controller code tainted; the game's own A never did): while a room holds the controller and a safe pop-up has the game's focus,
-- out of combat, A / B carry no override binding of ours and the frame passes them on; never for a pop-up whose A is harmful
local N = __N
local out = {}
local function chk(n, c, got) out[#out + 1] = (c and "PASS " or "FAIL ") .. n .. ((not c and got ~= nil) and (" -> " .. tostring(got)) or "") end
BOUND = {}
function SetOverrideBinding(owner, prio, key, action) BOUND[key] = action end
function SetOverrideBindingClick(owner, prio, key, name, mb) BOUND[key] = name and ("CLICK " .. name .. ":" .. (mb or "LeftButton")) or nil end
COMBAT = false
function InCombatLockdown() return COMBAT end
local function popup(which, focused) return { which = which, gamepadFocused = focused, IsShown = function() return true end } end

N.holding = true
N.popPass = false
N.padBind("PAD1"); N.padBind("PAD2")
chk("held: A is ours", BOUND.PAD1 == "CLICK WowCompanionInteractPad:PAD1", BOUND.PAD1)

StaticPopup1 = popup("EQUIP_BIND", false)
N.popPassSync()
chk("the game has not focused it yet: A stays ours", N.popPass == false and BOUND.PAD1 ~= nil)
StaticPopup1 = popup("EQUIP_BIND", true)
N.popPassSync()
chk("focused soulbound confirm: A / B are the game's (no binding of ours)", N.popPass == true and BOUND.PAD1 == nil and BOUND.PAD2 == nil, tostring(BOUND.PAD1))
StaticPopup1 = nil
N.popPassSync()
chk("the pop-up gone: A / B ours again", N.popPass == false and BOUND.PAD1 == "CLICK WowCompanionInteractPad:PAD1" and BOUND.PAD2 ~= nil, BOUND.PAD1)

StaticPopup1 = popup("ADDON_ACTION_FORBIDDEN", true)
N.popPassSync()
chk("our add-on's blocked pop-up (A = Disable): never passed", N.popPass == false and BOUND.PAD1 ~= nil)
StaticPopup1 = popup("QUIT", true)
N.popPassSync()
chk("the quit countdown (A = Exit Now): never passed", N.popPass == false)

StaticPopup1 = popup("BUYOUT_AUCTION", true)
COMBAT = true
N.popPassSync()
chk("in a fight nothing changes", N.popPass == false and BOUND.PAD1 ~= nil)
COMBAT = false
N.popPassSync()
chk("out of the fight: the buyout's A is the game's", N.popPass == true and BOUND.PAD1 == nil)
N.holding = false
BOUND.PAD1 = nil
N.popPassSync()
chk("nothing held: no pass, and no binding of ours made", N.popPass == false and BOUND.PAD1 == nil, BOUND.PAD1)
return table.concat(out, "\n")
