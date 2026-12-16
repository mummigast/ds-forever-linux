"""i202 THE HIDDEN VENDOR'S ITEM TOOLTIP STAYS DARK (the user, 2026-12-16: "when im selling, it seems to have the first item in the
shop hovered on, shows the tooltip ... on the top screen"). Under tools/wowstub.py with the real add-ons. Proves: while Interact keeps
GameTooltip dimmed (a hidden window), a game Show() of it is put back to alpha 0 at once; once released, a Show() is left alone.

    python -B tools/test_vendor_tip_dark.py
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


TIP = '''GameTooltip = { _a = 1, SetAlpha = function(self, a) self._a = a end, GetAlpha = function(self) return self._a end,
    Show = function() end, Hide = function() end, IsShown = function() return true end, HookScript = function() end,
    GetOwner = function() return nil end, SetOwner = function() end }'''
L, errs = boot_world(pre=TIP)
check(not [e for e in errs if 'Interact' in e], "0: the world loads (Interact)", errs)
check(L.eval('type(__IN.N.tipStayDark)') == 'function', "1: N.tipStayDark is there")
L.execute('GameTooltip:SetAlpha(1); __IN.N.hide({ merchant = true })')
check(L.eval('GameTooltip:GetAlpha()') == 0, "2: a hidden vendor dims the tooltip", L.eval('GameTooltip:GetAlpha()'))
L.execute('GameTooltip:SetAlpha(1); GameTooltip:Show()')        # the game's redraw of the focused item: its fade puts 1, then Show
check(L.eval('GameTooltip:GetAlpha()') == 0, "3: the game's Show() while dimmed: dark again at once", L.eval('GameTooltip:GetAlpha()'))
L.execute('__IN.N.unhide(); GameTooltip:SetAlpha(1); GameTooltip:Show()')
check(L.eval('GameTooltip:GetAlpha()') == 1, "4: released: a Show() is left alone", L.eval('GameTooltip:GetAlpha()'))
sys.exit(1 if fails else 0)
