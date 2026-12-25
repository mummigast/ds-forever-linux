#!/usr/bin/env python3
"""pad51 (Linux Streaming Edition, 2026-12-19): Disenchant by keys did nothing.

The key router (TapPad COL_SNIP) copied a far cell's type / spell / item / macrotext onto its proxy, never
target-bag / target-slot: Bags' binv target cells ("c" = spell + target, "t" = target only) then cast with no
target or did nothing, and the cell's PreClick guard (item moved) never ran. Text checks of the fix."""
import pathlib
import re
import sys

ROOT = pathlib.Path(__file__).resolve().parent.parent
TP = (ROOT / "companion/app/src/main/assets/companion/addons/WowCompanion/TapPad.lua").read_text()
BAGS = (ROOT / "companion/app/src/main/assets/companion/addons/WowCompanion/Bags.lua").read_text()
fails = 0


def chk(name, ok):
    global fails
    print(("PASS " if ok else "FAIL ") + name)
    fails += 0 if ok else 1


snip = TP[TP.index("local COL_SNIP = [["):TP.index("]]", TP.index("local COL_SNIP = [["))]
chk("1. router copies target-bag", 'self:SetAttribute("*target-bag-wcsec", t:GetAttribute("target-bag"))' in snip)
chk("2. router copies target-slot", 'self:SetAttribute("*target-slot-wcsec", tsl)' in snip)
chk("3. a type-less cell with a target is not a handler cell",
    'local tsl = t:GetAttribute("target-slot")' in snip and "if not ty and not tsl then" in snip)
chk("4. no stray format slot added (COL_SNIP:format takes 4)", snip.count("%d") == 4)
chk("5. KEY_PRE lists binv", re.search(r"local KEY_PRE = \{ binv = true \}", TP) is not None)
chk("6. proxy PreClick runs the cell's own PreClick", 'p:HookScript("PreClick"' in TP and 't:GetScript("PreClick")' in TP)
chk("7. binv target cells keep their PreClick guard", 'pcall(btn.HookScript, btn, "PreClick", function()' in BAGS
    and 'why = "moved"' in BAGS)
chk("8. PADV >= pad51", int(re.search(r'local PADV = "pad(\d+)"', TP).group(1)) >= 51)
PM = (ROOT / "companion/app/src/main/assets/companion/addons/WowCompanionSpells/PadMap.lua").read_text()
far2 = re.search(r"local KEY_FAR2 = \{([^}]*)\}", TP).group(1)
chk("9. pad52: party is a second-bank far row", '"party"' in far2)
chk("10. router runs a cell's wc-keysnip before reading its type",
    snip.index('control:RunFor(t, ks)') < snip.index('local ty = t:GetAttribute("type")'))
chk("11. party pick cells hand their PARTYPICK as wc-keysnip", 'btn:SetAttribute("wc-keysnip", PM.PARTYPICK)' in PM)
chk("12. party handler cells by keys (KEY_HND)", re.search(r"local KEY_HND = \{[^}]*party = true", TP) is not None)
chk("13. party click cells mirrored for columns 0-35 only", "(KEY_CLK[name] and c < 36)" in TP)
chk("14. party PostClick proof runs after a key press", "KEY_POST[rn]" in TP and 't:GetScript("PostClick")' in TP)
chk("15. PARTYPICK reads no modifier (keys hold CTRL-SHIFT)", "[mod" not in PM[PM.index("PM.PARTYPICK = [=["):PM.index("]=]", PM.index("PM.PARTYPICK = [=["))])
chk("16. PADV >= pad52", int(re.search(r'local PADV = "pad(\d+)"', TP).group(1)) >= 52)
n = 16
print(f"{n - fails} passed, {fails} failed")
sys.exit(1 if fails else 0)
