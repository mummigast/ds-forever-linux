"""bank-stack1 (Bags; the user, 2026-12-16: "when depositing, it seems to move the item, rather than normal right click in the bag, so
items that can stack, wont stack"). Under tools/wowstub.py with the real add-ons and a small container model. Proves: a deposit goes
onto a not-full stack of the same item when the whole stack fits; a stack too big fills that one and the rest goes in a free slot;
with no such stack it takes the first free slot as before; withdraw (to the bags) stacks the same way.

    python -B tools/test_bank_stack.py
Needs lupa. Exit code 1 on any failure."""
import os
import sys

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from wowstub import boot_world  # noqa: E402

fails = 0


def check(ok, name, got=''):
    global fails
    print(('PASS ' if ok else 'FAIL ') + name + ((' -> ' + str(got)) if not ok else ''))
    fails += 0 if ok else 1


L, errs = boot_world()
BAGS = open(os.path.join(os.path.dirname(os.path.dirname(os.path.abspath(__file__))), 'companion', 'app', 'src', 'main', 'assets',
                         'companion', 'addons', 'WowCompanion', 'Bags.lua'), encoding='utf-8').read()
load = L.eval('function(src) local f, e = loadstring(src, "@Bags.lua"); if not f then error(e) end; return f end')
try:
    load(BAGS)("WowCompanion")
    loaded = True
except Exception as e:  # noqa: BLE001
    loaded = False
    print(e)
check(loaded and L.eval('type(WowCompanion.bagsDeposit)') == 'function', "0: Bags.lua loads, WC.bagsDeposit is there")
L.execute('''
M = {}
INV = {}                                    -- INV[bag][slot] = { id, n }
SIZE = { [0] = 4, [1] = 0, [2] = 0, [3] = 0, [4] = 0, [6] = 4 }
MAX = { [100] = 20, [200] = 1 }
M.cur = nil                                   -- { id, n, bag, slot }
local function put(b, s, id, n) INV[b] = INV[b] or {}; INV[b][s] = id and { id = id, n = n } or nil end
function SET(b, s, id, n) put(b, s, id, n) end
function GETN(b, s) local e = INV[b] and INV[b][s]; return e and e.n or 0 end
function GETID(b, s) local e = INV[b] and INV[b][s]; return e and e.id or nil end
C_Container = {
    GetContainerNumSlots = function(b) return SIZE[b] or 0 end,
    GetContainerNumFreeSlots = function(b) local f = 0; for s = 1, SIZE[b] or 0 do if not GETID(b, s) then f = f + 1 end end; return f, 0 end,
    GetContainerItemID = function(b, s) return GETID(b, s) end,
    GetContainerItemInfo = function(b, s) local e = INV[b] and INV[b][s]; return e and { stackCount = e.n, itemID = e.id } or nil end,
    PickupContainerItem = function(b, s)
        local e = INV[b] and INV[b][s]
        if not M.cur then if e then M.cur = { id = e.id, n = e.n, bag = b, slot = s }; put(b, s, nil) end; return end
        if not e then put(b, s, M.cur.id, M.cur.n); M.cur = nil; return end
        if e.id == M.cur.id then
            local room = (MAX[e.id] or 1) - e.n
            local mv = math.min(room, M.cur.n); e.n = e.n + mv; M.cur.n = M.cur.n - mv
            if M.cur.n == 0 then M.cur = nil end
            return
        end
        local c = M.cur; M.cur = { id = e.id, n = e.n, bag = b, slot = s }; put(b, s, c.id, c.n)
    end,
}
C_Item = {}
C_Item.GetItemMaxStackSizeByID = function(id) return MAX[id] end
C_Item.GetItemFamily = function() return 0 end
GetCursorInfo = function() return M.cur and "item" or nil end
CursorHasItem = function() return M.cur ~= nil end
ClearCursor = function() if M.cur then put(M.cur.bag, M.cur.slot, M.cur.id, M.cur.n); M.cur = nil end end
C_Bank = { FetchPurchasedBankTabData = function() return { { ID = 6 } } end, CanUseBank = function() return true end }
BankFrame = { IsShown = function() return true end }
InCombatLockdown = function() return false end
NOWT = 1000; GetTime = function() NOWT = NOWT + 1; return NOWT end
''')
# 1: a deposit of 5 onto the bank's 10/20 stack
L.execute('INV = {}; SET(0, 1, 100, 5); SET(6, 1, 200, 1); SET(6, 3, 100, 10)')
L.eval('WowCompanion.bagsDeposit(0, 1, "bank")')
check(L.eval('GETN(6, 3)') == 15 and L.eval('GETID(0, 1)') is None and L.eval('GETID(6, 2)') is None,
      "1: deposit onto the not-full stack (10 + 5 = 15), no new slot", (L.eval('GETN(6, 3)'), L.eval('GETID(6, 2)')))
# 2: 15 onto 10/20: that stack fills to 20, 5 go in the first free bank slot
L.execute('INV = {}; SET(0, 1, 100, 15); SET(6, 1, 200, 1); SET(6, 3, 100, 10)')
L.eval('WowCompanion.bagsDeposit(0, 1, "bank")')
check(L.eval("GETN(6, 3)") == 20 and L.eval("GETN(6, 2)") == 5 and L.eval("GETID(0, 1)") is None and L.eval("M.cur") is None,
      "2: too big: fills the stack to 20, the rest (5) in the first free slot", (L.eval('GETN(6, 3)'), L.eval('GETN(6, 2)')))
# 3: no stack of it in the bank: the first free slot (the old move)
L.execute('INV = {}; SET(0, 2, 100, 7); SET(6, 1, 200, 1)')
L.eval('WowCompanion.bagsDeposit(0, 2, "bank")')
check(L.eval('GETN(6, 2)') == 7, "3: no stack: the first free slot", L.eval('GETN(6, 2)'))
# 4: a full stack is not a target
L.execute('INV = {}; SET(0, 1, 100, 3); SET(6, 1, 100, 20)')
L.eval('WowCompanion.bagsDeposit(0, 1, "bank")')
check(L.eval('GETN(6, 1)') == 20 and L.eval('GETN(6, 2)') == 3, "4: a full stack is skipped", (L.eval('GETN(6, 1)'), L.eval('GETN(6, 2)')))
# 5: withdraw stacks in the bags
L.execute('INV = {}; SET(6, 1, 100, 4); SET(0, 3, 100, 6)')
L.eval('WowCompanion.bagsDeposit(6, 1, "bags")')
check(L.eval('GETN(0, 3)') == 10 and L.eval('GETID(6, 1)') is None, "5: withdraw onto the bags' stack", L.eval('GETN(0, 3)'))
sys.exit(1 if fails else 0)
