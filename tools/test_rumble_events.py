"""rb1 RUMBLE EVENTS (Linux Streaming Edition, 2026-12-08): Trail.lua's WC.hap section run alone with a small model of the game:

    ~/.cache/dsf-venv/bin/python -B tools/test_rumble_events.py

Checks: the low-health flash (LowHealthFrame shown, its pulse at 1.0) sends lowhp on / off once per change, its fullscreen state (0.75)
is no low health; a fight's start, your death, a loss of control and a whisper each send their event; the pet alive -> dead sends
petdeath once (a missing pet sends nothing); a hit while a hostile player targets you sends pvp (at most once per 1.5 s), a heal or a hit
with no hostile player on you does not, a SECRET read counts as no; PLAYER_ENTERING_WORLD sends the state again; nothing calls a
Blizzard function that acts, writes a CVar or hooks a game frame. Exit 1 on a failure."""
import os
import re
import sys

import lupa

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
TRAIL = os.path.join(ROOT, "companion", "app", "src", "main", "assets", "companion", "addons", "WowCompanion", "Trail.lua")

MODEL = r'''
NOW = 100
function GetTime() return NOW end
SENT = {}
WowCompanion = { send = function(s) SENT[#SENT + 1] = s end, encode = function(t) return t end }
SECRET = {}
function issecretvalue(v) return v == SECRET end
FRAMES = {}
function CreateFrame()
    local f = { ev = {}, scripts = {} }
    function f:RegisterEvent(e) self.ev[e] = true end
    function f:RegisterUnitEvent(e) self.ev[e] = true end
    function f:SetScript(k, fn) self.scripts[k] = fn end
    FRAMES[#FRAMES + 1] = f
    return f
end
function EVENT(e, ...) for _, f in ipairs(FRAMES) do if f.ev[e] and f.scripts.OnEvent then f.scripts.OnEvent(f, e, ...) end end end
function RUN(secs) for _ = 1, math.floor(secs * 30) do NOW = NOW + 1 / 30; for _, f in ipairs(FRAMES) do if f.scripts.OnUpdate then f.scripts.OnUpdate(f, 1 / 30) end end end end
-- the game: the low-health frame, units, nameplates
LOWSHOWN, LOWALPHA = false, 1.0
LowHealthFrame = { IsShown = function() return LOWSHOWN end, pulseAnim = { AlphaAnim = { GetToAlpha = function() return LOWALPHA end } } }
UNITS = {}            -- token -> { exists, player, hostile, dead, targetIsMe }
function U(t) return UNITS[t] end
function UnitExists(t) local u = U(t); return u ~= nil end
function UnitIsPlayer(t) local u = U(t); return u ~= nil and u.player == true end
function UnitCanAttack(a, t) local u = U(t); if u and u.secret then return SECRET end; return u ~= nil and u.hostile == true end
function UnitIsDead(t) local u = U(t); return u ~= nil and u.dead == true end
function UnitIsUnit(a, b)
    local base = a:match("^(.-)target$")
    local u = base and U(base)
    return b == "player" and u ~= nil and u.targetIsMe == true
end
PLATES = {}
C_NamePlate = { GetNamePlates = function() local out = {}; for _, t in ipairs(PLATES) do out[#out + 1] = { namePlateUnitToken = t } end; return out end }
CVAR = 0
function SetCVar() CVAR = CVAR + 1 end
C_CVar = { SetCVar = SetCVar }
HOOKS = 0
function hooksecurefunc() HOOKS = HOOKS + 1 end
'''


def section(path):
    src = open(path, encoding="utf-8").read()
    a = src.index("-- ================================================================== RUMBLE EVENTS")
    b = src.index("-- ==================================================================", a + 10)
    return "local WC = WowCompanion\n" + src[a:b]


def main():
    fails = []

    def chk(name, ok):
        print(("PASS " if ok else "FAIL ") + name)
        if not ok:
            fails.append(name)

    L = lupa.LuaRuntime()
    L.execute(MODEL)
    code = section(TRAIL)
    v = re.search(r'WC\.hap = \{ V = "([^"]+)"', code)
    print("Trail.lua: hap %s" % (v.group(1) if v else "?"))
    L.execute(code)
    G = L.globals()

    def sent(ev=None):
        out = []
        for i in range(1, len(G.SENT) + 1):
            t = G.SENT[i]
            if t["type"] == "hap" and (ev is None or t["ev"] == ev):
                out.append(t)
        return out

    def clear():
        L.execute("SENT = {}")

    L.execute('EVENT("PLAYER_ENTERING_WORLD")')
    chk("a load says the state (lowhp off)", [t["on"] for t in sent("lowhp")] == [False])
    clear()
    L.execute("LOWSHOWN = true"); G.RUN(1)
    chk("the low-health flash: lowhp on, once", [t["on"] for t in sent("lowhp")] == [True])
    G.RUN(2)
    chk("held: no repeat from the add-on (the app repeats)", len(sent("lowhp")) == 1)
    L.execute("LOWSHOWN = false"); G.RUN(1)
    chk("the flash gone: lowhp off", [t["on"] for t in sent("lowhp")] == [True, False])
    clear()
    L.execute("LOWSHOWN = true; LOWALPHA = 0.75"); G.RUN(1)
    chk("the fullscreen state (a fight with a full-screen window) is no low health", len(sent("lowhp")) == 0)
    L.execute("LOWSHOWN = false; LOWALPHA = 1.0"); G.RUN(0.5)

    for e, ev in (("PLAYER_REGEN_DISABLED", "combat"), ("PLAYER_DEAD", "death"), ("LOSS_OF_CONTROL_ADDED", "loc"),
                  ("CHAT_MSG_WHISPER", "whisper"), ("CHAT_MSG_BN_WHISPER", "whisper")):
        clear(); L.execute('EVENT("%s", "secret text")' % e)
        chk("%s sends %s" % (e, ev), len(sent(ev)) == 1)

    clear()
    L.execute('UNITS.pet = { dead = false }'); G.RUN(0.5)
    L.execute('UNITS.pet.dead = true'); G.RUN(1)
    chk("the pet alive -> dead: petdeath once", len(sent("petdeath")) == 1)
    L.execute('UNITS.pet = nil'); G.RUN(0.5)
    L.execute('UNITS.pet = { dead = true }'); G.RUN(0.5)
    chk("a pet already dead when it shows / a missing pet: nothing more", len(sent("petdeath")) == 1)

    clear()
    L.execute('UNITS.nameplate1 = { player = true, hostile = true, targetIsMe = true }; PLATES = { "nameplate1" }')
    L.execute('EVENT("UNIT_COMBAT", "player", "WOUND", "", 120, 1)')
    chk("a hit while a hostile player targets you: pvp", len(sent("pvp")) == 1)
    L.execute('EVENT("UNIT_COMBAT", "player", "WOUND", "", 120, 1)')
    chk("again within 1.5 s: no second pvp", len(sent("pvp")) == 1)
    G.RUN(2)
    L.execute('EVENT("UNIT_COMBAT", "player", "HEAL", "", 120, 1)')
    chk("a heal is no attack", len(sent("pvp")) == 1)
    L.execute('UNITS.nameplate1.targetIsMe = false')
    L.execute('EVENT("UNIT_COMBAT", "player", "WOUND", "", 120, 1)')
    chk("a hostile player NOT on you: no pvp", len(sent("pvp")) == 1)
    L.execute('UNITS.nameplate1 = { player = false, hostile = true, targetIsMe = true }')
    L.execute('EVENT("UNIT_COMBAT", "player", "WOUND", "", 120, 1)')
    chk("a hostile NPC on you: no pvp", len(sent("pvp")) == 1)
    L.execute('UNITS.nameplate1 = { player = true, secret = true, targetIsMe = true }')
    L.execute('EVENT("UNIT_COMBAT", "player", "WOUND", "", 120, 1)')
    chk("a secret read counts as no", len(sent("pvp")) == 1 and G.WowCompanion.hap.st.sec >= 1)
    L.execute('PLATES = {}; UNITS.target = { player = true, hostile = true, targetIsMe = true }')
    L.execute('EVENT("UNIT_COMBAT", "player", "WOUND", "", 120, 1)')
    chk("your hostile player target on you: pvp", len(sent("pvp")) == 2)

    chk("every message is a hap with the version", all(t["v"] == "rb1" for t in sent()))
    chk("no CVar written, no hook", G.CVAR == 0 and G.HOOKS == 0)
    print("failed: %d" % len(fails))
    sys.exit(1 if fails else 0)


if __name__ == "__main__":
    main()
