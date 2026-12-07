"""chat45 LIVE CHAT (Linux Streaming Edition, 2026-12-07; the user: "We need a better text input then this slow, live typing as we
have for other things is better"): the REAL Chat.lua (with Safety.lua and TapPad.lua) under tools/wowstub.py, through the real pad cells:
- chlive 0 opens the game's chat box empty (ChatFrame_OpenChat(""), or ChatFrameUtil.OpenChat on a client that moved it), chlive 1 as a
  whisper to the targeted player (ChatFrame_SendTell with GetUnitName("target", true)); no player targeted = refused, nothing opened;
- the answer {type "chatlive", op "open"} and then one "state" report at every change of the box (on, chatType, tellTarget, byte length),
  never its text; the watch stops a second after the box let go;
- nothing is sent from here (C_ChatInfo.SendChatMessage stays unused: the game's own Enter sends).
"""
import os
import sys

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from wowstub import ADDONS, boot, docs      # noqa: E402

CHAT = open(os.path.join(ADDONS, "WowCompanion", "Chat.lua"), encoding="utf-8").read()

PRE = r'''
WowCompanion.capture.take = function() return false, "busy" end
WowCompanion.capture.release = function() return true end
SENTCHAT = {}
C_ChatInfo = { SendChatMessage = function(text) SENTCHAT[#SENTCHAT + 1] = text end }
function IsInGuild() return false end
function IsInGroup() return false end
function IsInRaid() return false end
-- the game's chat box: a frame whose attributes the game's chat code sets; FOCUS = what has the keyboard
FOCUS = nil
local function box()
    local b = { attrs = {}, text = "" }
    function b:GetAttribute(k) return self.attrs[k] end
    function b:SetAttribute(k, v) self.attrs[k] = v end
    function b:GetText() return self.text end
    function b:SetAlpha() end
    function b:GetAlpha() return 1 end
    function b:IsShown() return true end
    function b:GetEffectiveAlpha() return 1 end
    return b
end
ChatFrame1 = { SetAlpha = function() end, IsProtected = function() return false end }
ChatFrame1EditBox = box()
NUM_CHAT_WINDOWS = 1
function GetCurrentKeyBoardFocus() return FOCUS end
OPENED, TELLS = {}, {}
function ChatFrame_OpenChat(text) OPENED[#OPENED + 1] = text; FOCUS = ChatFrame1EditBox; ChatFrame1EditBox.text = text
    ChatFrame1EditBox.attrs.chatType = "SAY" end
function ChatFrame_SendTell(name) TELLS[#TELLS + 1] = name; FOCUS = ChatFrame1EditBox
    ChatFrame1EditBox.attrs.chatType = "WHISPER"; ChatFrame1EditBox.attrs.tellTarget = name end
TARGET = nil
function UnitIsPlayer(u) return u == "target" and TARGET ~= nil end
function GetUnitName(u, realm) if u == "target" then return TARGET end end
'''


def world(pre_extra=""):
    L = boot(["safety", "tappad"], pre=PRE + "\n" + pre_extra + "\n")
    load = L.eval('function(src, name) local f, e = loadstring(src, name); if not f then error(e) end; return f end')
    load(CHAT, "@Chat.lua")("WowCompanion")
    L.execute('HOLDER = "pad:chat"')
    L.execute('fire("PLAYER_LOGIN"); runTimers(NOW + 3)')
    return L


def tap(L, row, col):
    assert L.eval('type(WowCompanion.pad.rows["%s"].cells[%d])' % (row, col)) == "table", "no cell %s %d" % (row, col)
    L.execute('local c = WowCompanion.pad.rows["%s"].cells[%d]; doClick(c, "LeftButton", true); doClick(c, "LeftButton", false); '
              'NOW = NOW + 0.3' % (row, col))


def opener(L, col):
    # the key-only row's column key, as TapPad's dispatcher calls it
    L.execute('WowCompanion.pad.keyOnly.chlive.handler(%d); NOW = NOW + 0.3' % col)


passed = 0


def ok(cond, what):
    global passed
    assert cond, what
    passed += 1


# ---------------------------------------------------------------- 1. chlive 0: the watch armed, the box reported; the game's Enter opens it
L = world()
ok(L.eval('WowCompanion.pad.keyOnly.chlive ~= nil and WowCompanion.pad.keyOnly.chlive.n') == 1 and L.eval('WowCompanion.pad.rows.chlive') is None,
   "live chat's opener is a key-only row (no cell: never a click)")
n0 = len(docs(L))
opener(L, 0)
d = docs(L, n0, "chatlive")
ok(d and d[0].get("op") == "open" and d[0].get("ok") is True and d[0].get("on") is False and "pop" not in d[0], "answered: armed, no box, no popup: %r" % d)
ok(L.eval('#OPENED') == 0 and L.eval('#TELLS') == 0, "chat45b: the add-on opens nothing itself (its gamepad code got blocked as ours)")
# the app presses the game's own Enter: the game opens its box
n1 = len(docs(L))
L.execute('ChatFrame_OpenChat("")')
L.execute('tick(0.1)')
s1 = docs(L, n1, "chatlive")
ok(s1 and s1[-1]["on"] is True and s1[-1]["ty"] == "SAY" and s1[-1]["len"] == 0 and "tgt" not in s1[-1], "the box on, SAY, empty: %r" % s1)
# the app types "/w Kaagi-Bloodbeard hej" -> the game turns it into a whisper with "hej" left
n1 = len(docs(L))
L.execute('ChatFrame1EditBox.attrs.chatType = "WHISPER"; ChatFrame1EditBox.attrs.tellTarget = "Kaagi-Bloodbeard"; '
          'ChatFrame1EditBox.text = "hej"; tick(0.1)')
s1 = docs(L, n1, "chatlive")
ok(len(s1) == 1 and s1[0]["op"] == "state" and s1[0]["ty"] == "WHISPER" and s1[0]["tgt"] == "Kaagi-Bloodbeard" and s1[0]["len"] == 3,
   "one state report with the whisper and the length: %r" % s1)
L.execute('tick(0.1); tick(0.1)')
ok(len(docs(L, n1, "chatlive")) == 1, "no report while nothing changed")
n2 = len(docs(L))
L.execute('FOCUS = nil; tick(0.1)')
s1 = docs(L, n2, "chatlive")
ok(len(s1) == 1 and s1[0]["on"] is False, "the box let go: on false: %r" % s1)
L.execute('NOW = NOW + 1.5; tick(0.1)')
ok(L.eval('WowCompanion.chatLive.ticker') is None, "the watch stopped a second after the box let go")
ok(L.eval('#SENTCHAT') == 0, "nothing sent by the add-on (the game's own Enter sends)")

# ---------------------------------------------------------------- 2. a game popup up: said, so the app presses no Enter
L = world('StaticPopup2 = { IsShown = function() return true end }')
opener(L, 0)
d = docs(L, 0, "chatlive")
ok(d[-1].get("pop") is True, "a popup is up: pop (Enter would press its first button)")

# ---------------------------------------------------------------- 4. the top strip mirrors the box (the user: "Typing should be visible on
# the top chat window that pops up when typing"); the game's own windows stay hidden meanwhile
L = world()
tap(L, "chs", 39)                                            # the app shows the top strip (its keyboard is up)
opener(L, 0)
L.execute('ChatFrame_OpenChat("")')
L.execute('ChatFrame1EditBox.attrs.chatType = "WHISPER"; ChatFrame1EditBox.attrs.tellTarget = "Kaagi"; '
          'ChatFrame1EditBox.text = "hej |då"; tick(0.1)')
line = L.eval('WowCompanion.chatLive.line')
ok(line is not None and "To Kaagi: hej ||då" in line and line.startswith("|cffff80ff"), "the strip's typing line, whisper pink, | escaped: %r" % line)
ok(L.eval('WowCompanion.chatMirror') is True, "mirrored: the game's own windows and box stay hidden")
d = docs(L, 0, "chatlive")
ok(all("hej" not in str(x) for x in d), "the text itself never goes into a report")
L.execute('FOCUS = nil; tick(0.1)')
ok(L.eval('WowCompanion.chatLive.line') is None and L.eval('WowCompanion.chatMirror') is False, "the box let go: no typing line")

print("test_chat_live: %d checks passed" % passed)
