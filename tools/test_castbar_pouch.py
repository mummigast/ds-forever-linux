"""THE ITEM POUCH, THE ADD-ON'S HALF (feat/pouch: ActionBar cb21, Book b103; the app's CastBarPouch; the user, 2026-12-09: "Tap to cast
bar with items on, like toys, food etc, bindable by the user"; the picks: "Start with 8, one shared pouch. Only for tap to cast bar."),
off-device: the REAL add-on files under the stubbed game, booted as tools/test_castbar_edit.py does.

    python -B tools/test_castbar_pouch.py

  A THE POUCH ON THE BAR: padtab 39, 38, 0, 15, 29 (Book b112: the pouch's op), 9, 20 + slot = CB.put(slot, "pouch") on the out-of-combat bar; the document's slot says
    k "pouch" and carries no cell; a second put moves it (one per bar); the pouch never goes inside itself (refused "kind").
  B AN ITEM INTO THE POUCH: 15, 29, 30 + pouch slot, then the item id as six hex digits alternately on columns 0-15 / 16-31 = CB.put(slot,
    "item", id, "u"); the store castBarPouch, the document's `u` (cell slot - 1 on the row "castbaru", cb25; the count), the row's cell built type item; a pouch alone
    registers the row; 15, 29, 20 + slot empties it; a stale or out-of-range digit ends it and puts nothing.
  C A FIGHT: an edit waits in the queue (dimmed), lands at the fight's end; the pouch's cell keeps working in it.
  D NO TRACE: no SetCVar / binding / macro call; Book adds no main-chunk local.
No device is read. Needs lupa. Exit code 1 on any failure."""
import json
import os
import re
import sys

HERE = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, HERE)

# the boot, the helpers and the stubs of tools/test_castbar_edit.py (everything before its parts)
_SRC = open(os.path.join(HERE, "test_castbar_edit.py"), encoding="utf-8").read()
exec(compile(_SRC.split("\ndef part_a(", 1)[0], "test_castbar_edit.py", "exec"))

U0 = -1          # cb25: pouch slot s's cell = s - 1 (0-7) on its own row "castbaru"


def store(L, field="castBar"):            # test_castbar_edit's, with the pouch kind (no id)
    t = L.eval('(WowCompanionSpellsDB.%s or {})[WHO .. "-" .. REALM]' % field)
    out = {}
    if t is None:
        return out
    for k, v in t.items():
        out[int(k)] = (v['k'], v['key'] if v['k'] == 'command' else (v['n'] if v['k'] == 'macro' else (int(v['id']) if v['id'] is not None else None)))
    return out


def item_cols(slot, item_id):
    """the app's put: 30 + the pouch slot, then six hex digits, alternately on columns 0-15 and 16-31"""
    cols = [30 + slot]
    for n in range(6):
        d = (item_id >> (4 * (5 - n))) & 15
        cols.append(d + (16 if n % 2 else 0))
    return cols


def pouch(L):
    t = L.eval('(WowCompanionSpellsDB.castBarPouch or {})[WHO .. "-" .. REALM]')
    out = {}
    if t is None:
        return out
    for k, v in t.items():
        out[int(k)] = (v['k'], int(v['id']) if v['id'] is not None else None)
    return out


def last_doc(L):
    return docs(L, 'castbar')[-1]


def cell_attr(L, col, attr):
    return L.eval('(function() local r = WowCompanion.pad.rows.castbaru; local b = r and r.cells and r.cells[%d]; '
                  'return b and b:GetAttribute("%s") end)()' % (col, attr))


def part_a(W):
    print("\n-- A the pouch on the bar")
    chk("A0. ActionBar cb21 / Book b103 and their notes (tags past them: the 1.0.49 merge's cb24 / b108)", "cb21 THE ITEM POUCH" in AB
        and int(re.search(r'local CBV = "cb(\d+)"', AB).group(1)) >= 22 and "b103 THE ITEM POUCH" in SRC["book"]
        and int(re.search(r'local BV = "b(\d+)"', SRC["book"]).group(1)) >= 103)
    padtab(W, 39, 38, 0, 15, 29, 9, 23)
    chk("A1. 15, 29, 9, 23: the pouch on bar slot 3", store(W).get(3, (None,))[0] == 'pouch', store(W))
    e = {x['s']: x for x in last_doc(W).get('e', [])}
    chk("A2. the document: slot 3 k pouch, no cell", e.get(3, {}).get('k') == 'pouch' and 'c' not in e.get(3, {}), e.get(3))
    a = docs(W, 'castbarack')[-1]
    chk("A3. answered castbarack put ok s 3", a.get('op') == 'put' and a.get('ok') is True and a.get('s') == 3, a)
    padtab(W, 39, 38, 0, 15, 29, 9, 26)
    s = store(W)
    chk("A4. a second put moves it (slot 6; slot 3 empty)", s.get(6, (None,))[0] == 'pouch' and 3 not in s, s)
    W.execute('WowCompanion.castBar.put(1, "pouch", nil, "u")')
    a = docs(W, 'castbarack')[-1]
    chk("A5. never inside itself: refused 'kind'", a.get('ok') is False and a.get('why') == 'kind' and pouch(W) == {}, a)
    padtab(W, 39, 38, 0, 15, 29, 9, 20)
    chk("A6. 9 then 20 (no slot): nothing", store(W).get(6, (None,))[0] == 'pouch', store(W))


def part_b(W):
    print("\n-- B an item into the pouch")
    chk("B0. an empty bar holds no row yet", W.eval('WowCompanion.pad.rows.castbaru') is None)
    padtab(W, 39, 38, 0, 15, 29, *item_cols(2, 118))
    chk("B1. a potion (118) onto pouch slot 2 by its six digits", pouch(W) == {2: ('item', 118)}, pouch(W))
    a = docs(W, 'castbarack')[-1]
    chk("B2. answered castbarack put ok s 2", a.get('op') == 'put' and a.get('ok') is True and a.get('s') == 2, a)
    chk("B3. the pouch alone registers its row castbaru (10 cells: 8 + the two pins)", W.eval('WowCompanion.pad.rows.castbaru ~= nil and WowCompanion.pad.rows.castbaru.n') == 10,
        W.eval('WowCompanion.pad.rows.castbaru and WowCompanion.pad.rows.castbaru.n'))
    W.execute('runTimers(NOW + 1)')
    d = last_doc(W)
    u = {x['s']: x for x in d.get('u', [])}
    chk("B4. the document: ul = 1, u slot 2 = the potion, cell 28, count 7, consumable",
        d.get('ul') == 1 and u.get(2, {}).get('id') == 118 and u.get(2, {}).get('c') == U0 + 2 and u.get(2, {}).get('ct') == 7
        and u.get(2, {}).get('cons') == 1, u)
    chk("B5. the row's cell 28: type item, item:118", cell_attr(W, U0 + 2, "type") == "item" and cell_attr(W, U0 + 2, "item") == "item:118",
        (cell_attr(W, U0 + 2, "type"), cell_attr(W, U0 + 2, "item")))
    padtab(W, 39, 38, 0, 15, 29, *item_cols(5, 6948))
    chk("B6. the Hearthstone (6948) onto pouch slot 5", pouch(W) == {2: ('item', 118), 5: ('item', 6948)}, pouch(W))
    padtab(W, 39, 38, 0, 15, 29, *item_cols(5, 118))
    chk("B7. the potion onto slot 5: moved off slot 2 (one per pouch)", pouch(W) == {5: ('item', 118)}, pouch(W))
    padtab(W, 39, 38, 0, 15, 29, 25)
    chk("B8. 15, 29, 25 (pouch slot 5 emptied)", pouch(W) == {}, pouch(W))
    cols = item_cols(1, 118)
    padtab(W, 39, 38, 0, 15, 29, *cols[:3])
    W.execute('NOW = NOW + 3')
    padtab(W, *cols[3:])
    chk("B9. a digit more than 2 s late: nothing put", pouch(W) == {}, pouch(W))
    bad = cols[:2] + [cols[2] + 16] + cols[3:]                                # digit 2 on the wrong half
    padtab(W, 39, 38, 0, 15, 29, *bad)
    chk("B10. a digit on the wrong half ends it: nothing put", pouch(W) == {}, pouch(W))
    padtab(W, 39, 38, 0, 15, 29, *item_cols(3, 777))
    a = docs(W, 'castbarack')[-1]
    chk("B11. an item the game does not know: refused 'item'", pouch(W) == {} and a.get('ok') is False and a.get('why') == 'item', a)
    for i in range(1, len(cols)):
        assert cols[i] != cols[i - 1]
    chk("B12. the app's columns never repeat back to back (TapPad's repeat guard)", all(
        item_cols(s, i)[k] != item_cols(s, i)[k - 1] for s in range(1, 9) for i in (0, 118, 6948, 0xFFFFFF, 0x111111) for k in range(1, 7)))


def part_c(W):
    print("\n-- C a fight")
    padtab(W, 39, 38, 0, 15, 29, *item_cols(1, 118))
    W.execute('COMBAT = true; fire("PLAYER_REGEN_DISABLED")')
    padtab(W, 39, 38, 0, 15, 29, *item_cols(4, 6948))
    chk("C1. in a fight the put waits (store unchanged)", pouch(W) == {1: ('item', 118)}, pouch(W))
    u = {x['s']: x for x in last_doc(W).get('u', [])}
    chk("C2. ... the document shows it dimmed, no cell", u.get(4, {}).get('q') == 1 and 'c' not in u.get(4, {}), u.get(4))
    chk("C3. pouch slot 1's cell still built (usable in the fight)", u.get(1, {}).get('c') == U0 + 1, u.get(1))
    W.execute('COMBAT = false; fire("PLAYER_REGEN_ENABLED"); runTimers(NOW + 1)')
    chk("C4. the fight's end: it lands", pouch(W) == {1: ('item', 118), 4: ('item', 6948)}, pouch(W))


def part_t(W):
    print("\n-- T toys (cb22)")
    W.execute('PlayerHasToy = function(id) return id == 54452 end; '
              'C_ToyBox = { GetToyInfo = function(id) if id == 54452 then return 54452, "Ethereal Portal", 1337 end end }')
    padtab(W, 39, 38, 0, 15, 29, *item_cols(6, 54452))
    chk("T1. a toy (not in the bags, no cached name) onto pouch slot 6: kept as a toy", pouch(W).get(6) == ('toy', 54452), pouch(W))
    W.execute('runTimers(NOW + 1)')
    u = {x['s']: x for x in last_doc(W).get('u', [])}
    chk("T2. the document: k toy, its name and icon from the toy box, cell 32, no count",
        u.get(6, {}).get('k') == 'toy' and u.get(6, {}).get('n') == 'Ethereal Portal' and u.get(6, {}).get('i') == 1337
        and u.get(6, {}).get('c') == U0 + 6 and 'ct' not in u.get(6, {}), u.get(6))
    chk("T3. the cell: type toy, toy = the id, no item", cell_attr(W, U0 + 6, "type") == "toy" and cell_attr(W, U0 + 6, "toy") == 54452
        and cell_attr(W, U0 + 6, "item") is None, (cell_attr(W, U0 + 6, "type"), cell_attr(W, U0 + 6, "toy")))
    tp = open(os.path.join(ADDONS, "WowCompanion", "TapPad.lua"), encoding="utf-8").read()
    chk("T4. the key router copies a cell's toy (pad44)", 'self:SetAttribute("*toy-wcsec", t:GetAttribute("toy"))' in tp and int(re.search(r'local PADV = "pad(\d+)"', tp).group(1)) >= 44)
    W.execute('WowCompanion.castBar.put(1, "item", 54452)')
    padtab(W, 39, 38, 0, 15, 29, 26)                                              # pouch slot 6 emptied again (C counts from here)
    chk("T5. on the bar itself an item put stays an item kind check (no toy outside the pouch)", store(W).get(1, (None,))[0] != 'toy', store(W))


def part_d(W):
    print("\n-- D no trace")
    chk("D1. no SetCVar / binding / macro call", W.eval('SPYN') == 0, W.eval('SPYN'))
    n_loc = len(re.findall(r'(?m)^local ', SRC["book"]))
    chk("D2. Book's main chunk adds no local (115: upstream 1.0.56 CAST)", n_loc == 115, n_loc)


W = boot()
part_a(W)
W2 = boot()
part_b(W2)
part_t(W2)
part_d(W2)                 # before the fight (PadMap's own fight carry sets its override bindings: not ours)
part_c(W2)
print("\n%d passed, %d failed" % (passes, len(fails)))
for f in fails:
    print("  FAILED: " + f)
sys.exit(1 if fails else 0)
