"""bp1 THE NEW-BUFF POP-UP (Linux Streaming Edition, 2026-12-08; the user: "disable buff tooltips when we get new buffs, or have a toggle
... moved to bottom right corner", then "change to bottom left"), off-device: Trail.lua's tips section (WC.tips) AND its buff pop-up
section (WC.buffPop) in test_bufftips.py's model of the client (the game's buffs SHOWN, the case WC.tips' tt5 left alone):

    ~/.cache/dsf-venv/bin/python -B tools/test_buffpop.py

Checks, in every engine mode and with the tooltip type's table hookable or sealed:
- default (Off): a buff gained never draws BuffFrameTooltip, and no tooltip of ours shows;
- On: the game's BuffFrameTooltip still never draws, OUR WCBuffPopTip shows the same aura in the bottom LEFT corner (UIParent's
  BOTTOMLEFT), is gone when the game hides its pop-up (or after SECS), and the hover on a shown buff still draws GameTooltip;
- Off again: the copy goes at once and stays away;
- the game's frames: only reads, SetAlpha, HookScript (the hooks are hooksecurefunc's); no CVar written (GamepadShowAutoAuraTooltip stays
  the game's: ollidiemaus/qol's note on CVarCallbackRegistry). Exit 1 on a failure."""
import os
import re
import sys

import lupa

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from test_bufftips import MODEL, TRAIL   # noqa: E402

# our tooltip made from GameTooltipTemplate: the template's data accessor too, and where it was put
EXTRA = r'''
local createFrame = CreateFrame
function CreateFrame(kind, name, parent, template)
    local o = createFrame(kind, name, parent)
    if kind == "GameTooltip" then
        o.shown = false
        o.SetUnitAuraByAuraInstanceID = function(self, unit, id)
            self.aura = { unit, id }; self:ClearLines(); self:AddLine("Power Word: Fortitude"); self:Show()
        end
        local setPoint = o.SetPoint
        o.SetPoint = function(self, p, rel, rp, x, y) self.point = { p, rel, rp, x, y }; return setPoint(self, p, rel, rp, x, y) end
    end
    return o
end
OURS = 0
function RUNP(secs)
    for _ = 1, math.floor(secs / DT + 0.5) do
        FRAME()
        local t = WCBuffPopTip
        if t and VIS(t) and EFFALPHA(t) > 0 then OURS = OURS + 1 end
    end
end
'''


def sections(path):
    src = open(path, encoding="utf-8").read()
    out = "local WC = WowCompanion\n"
    for head in ("-- ================================================================== HIDE THE GAME'S TOOLTIPS",
                 "-- ================================================================== THE NEW-BUFF POP-UP"):
        a = src.index(head)
        b = src.index("-- ==================================================================", a + 10)
        out += src[a:b]
    return out


def scenario(code, mode, sealed, fails):
    L = lupa.LuaRuntime()
    L.execute(MODEL)
    L.execute(EXTRA)
    G = L.globals()
    if sealed:
        L.execute("SEAL()")
    L.execute("BUILD()")
    G.MODE = mode
    L.execute(code)
    tag = "[%s, shared table %s]" % (mode, "sealed" if sealed else "hookable")
    late = mode == "late"

    def chk(name, ok):
        line = ("PASS " if ok else "FAIL ") + "buffpop " + tag + " " + name
        print(line)
        if not ok:
            fails.append(line)

    def drawn(n):
        return G.DRAWN[n] or 0

    def fills(n):
        return G.FILLS[n] or 0

    def at(x, y):
        G.CURSOR[1], G.CURSOR[2] = x, y

    B = G.WowCompanion.buffPop
    L.execute('EVENT("PLAYER_LOGIN"); EVENT("PLAYER_ENTERING_WORLD")')
    L.execute("BuffFrame.alpha = 1")                 # the game's buffs shown: tt5 alone would let the pop-up draw
    at(-100, -100)

    # --- default: Off
    chk("default is off", B.wanted() is False)
    L.execute("RESET(); OURS = 0; GAIN()"); G.RUNP(5)
    n, k = drawn("BuffFrameTooltip"), fills("BuffFrameTooltip")
    chk("off: a buff gained - BuffFrameTooltip held at 0 (%d frames drawn, %d fills)" % (n, k), n <= (k if late else 0))
    chk("off: no copy of ours (%d frames)" % G.OURS, G.OURS == 0)

    # --- On: the copy in the bottom left corner
    chk("on: the switch answers on", B.set(True) is True)
    L.execute("RESET(); OURS = 0; GAIN()"); G.RUNP(1)
    n, k = drawn("BuffFrameTooltip"), fills("BuffFrameTooltip")
    chk("on: the game's BuffFrameTooltip still held at 0 (%d frames drawn, %d fills)" % (n, k), n <= (k if late else 0))
    chk("on: our copy draws (%d frames)" % G.OURS, G.OURS >= 25)
    t = G.WCBuffPopTip
    pt = t and t.point
    chk("on: anchored BOTTOMLEFT to UIParent's BOTTOMLEFT", pt is not None and pt[1] == "BOTTOMLEFT" and pt[3] == "BOTTOMLEFT"
        and G.rawequal(pt[2], G.UIParent) and pt[4] > 0 and pt[5] > 0)
    chk("on: the same aura (unit, instance)", t is not None and t.aura is not None and t.aura[1] == "player" and t.aura[2] == 9)
    G.RUNP(4)
    chk("on: gone with the game's pop-up (shown %s)" % (t.shown if t else None), t is not None and not t.shown)
    # a shown buff's hover is the game's GameTooltip, untouched
    at(970, 535); L.execute("RESET()"); G.RUNP(1)
    chk("on: hovering a shown buff still draws GameTooltip (%d frames)" % drawn("GameTooltip"), drawn("GameTooltip") >= 25)
    at(-100, -100); G.RUNP(0.2)

    # --- Off again mid pop-up: the copy goes at once
    L.execute("RESET(); OURS = 0; GAIN()"); G.RUNP(1)
    B.set(False)
    L.execute("OURS = 0"); G.RUNP(4)
    chk("off again: the copy went at once (%d frames after)" % G.OURS, G.OURS == 0)
    L.execute("RESET(); OURS = 0; GAIN()"); G.RUNP(5)
    n, k = drawn("BuffFrameTooltip"), fills("BuffFrameTooltip")
    chk("off again: neither draws (game %d, ours %d)" % (n, G.OURS), n <= (k if late else 0) and G.OURS == 0)

    errs = [G.ERRS[i] for i in range(1, len(G.ERRS) + 1)]
    chk("no forbidden access or error (%s)" % errs, not errs)
    calls = dict(G.ADDON_CALLS.items())
    allowed = {"GetObjectType", "IsForbidden", "GetName", "GetParent", "IsShown", "IsVisible", "GetAlpha", "SetAlpha", "HookScript",
               "GetOwner", "GetRect", "GetEffectiveScale", "GetFrameStrata", "GetFrameLevel", "IsOwned", "GetScript"}
    bad = sorted(k for k in calls if k not in allowed)
    chk("on the game's frames only reads, SetAlpha and HookScript (%s)" % (bad or sorted(calls)), not bad)
    chk("no CVar written", G.CVAR_WRITES == 0)


def main():
    code = sections(TRAIL)
    v = re.search(r'WC\.buffPop = \{ V = "([^"]+)"', code)
    print("Trail.lua: buffPop %s" % (v.group(1) if v else "?"))
    fails = []
    for mode in ("none", "deferred", "late"):
        for sealed in (False, True):
            scenario(code, mode, sealed, fails)
    print("failed: %d" % len(fails))
    sys.exit(1 if fails else 0)


if __name__ == "__main__":
    main()
