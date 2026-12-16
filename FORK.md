# DS Forever Linux Streaming Edition

**Based on [DS Forever](https://github.com/Jreese702/DS-Forever) by Jreese702.** Almost everything here is their work
(and, before them, the WoW Forever for Android, GameNative, Pluvia and Winlator contributors).

**For streaming from a Linux PC only.** This edition streams WoW Forever from a **Linux PC** (Steam/Proton + Sunshine)
to an AYN Thor, at home or over a VPN such as WireGuard, with the Linux helper in `linux-helper/` in place of DS Forever
Desktop. It is not meant for playing WoW installed on the Thor itself: **for that, and for streaming from Windows, use
the official [DS Forever](https://github.com/Jreese702/DS-Forever)** - it does those better.

**A personal project.** Made to work on one setup. Anyone is free to try it, build it and change it under the GPL-3.0.
Issues and pull requests about this edition are welcome on [its own repository](https://github.com/mummigast/ds-forever-linux/issues)
and answered when there is time; there are no promises and no warranty (GPL-3.0 sections 15-16). Please don't report problems with
this fork to DS Forever's author; a fix that belongs in DS Forever itself is best offered upstream.

Unofficial: not affiliated with or endorsed by DS Forever's author, Blizzard Entertainment, WoW Forever or GameNative.
World of Warcraft and Battle.net are trademarks of Blizzard Entertainment; you need your own game and account.

## Licence

- The whole app stays **GPL-3.0** (LICENSE), the same as DS Forever. The Linux helper in `linux-helper/` is GPL-3.0 too.
- All original copyright, licence and credit notices are kept unchanged: LICENSE, THIRD_PARTY_NOTICES,
  RELEASE_NOTICES.md, SOURCE_PROVENANCE.md, licenses/, and every notice inside the source files.
- Each changed upstream file carries a `Linux Edition` or `Linux Streaming Edition` comment with its date (GPL-3.0 section 5a); the
  table below lists them, and the git history shows every change against upstream.
- Dependencies keep their own terms (CascLib MIT, Recast zlib, Moonlight GPL-3.0, OpenSSL Apache-2.0, Opus BSD,
  and the rest in RELEASE_NOTICES.md).

## What is different from DS Forever

**Biggest changes in linux-v1.0.37.4 (2026-11-21), compared with DS Forever 1.0.37:**
- **Everything the app presses in the game goes as keyboard shortcuts, not mouse clicks**, wherever it can: every shortcut goes
  through a secure button of the add-on's own (the *secure key router*), so bag items work in fights too, and a bag slot picked by
  touch is one shortcut instead of three clicks. Fewer automated inputs, and none of them depend on where WoW parks its cursor.
- **Less stutter while streaming**: the add-ons' big updates are built once and spread over frames (a fight's start ~32 + 20 ms
  instead of one ~110 ms frame upstream).
- **Chat item links** that the game had not loaded yet are asked again instead of sticking on "Retrieving item information"
  (a plain fix that would suit DS Forever too).

| Change | Where |
|---|---|
| Own app ID `app.dsforever.companion.linux` and name "DS Forever Linux Streaming": installs beside the official app | `app/build.gradle.kts`, `res/values*/strings.xml` |
| **Streaming only**: the start screen has one Stream card (no Local card, so no Battle.net sign-in and no local game launch); the start list drops the Battle.net and Thor add-on rows | `companion/.../ChooserPanel.kt` (`STREAM_ONLY`), `SetupFlow.kt`, `ModeBridge.kt` |
| **The local game runtime is not packaged** (see *What is left out*): 270 MB -> about 130 MB | `app/build.gradle.kts` (`-PlocalRuntime=true` restores) |
| Indoor maps build while the app is open and not streaming, pause during a stream; the start list shows their progress ("120 / 340 (35%)") | `companion/.../PlayGate.kt` (`streamOnlyBake`), `IndoorSchedulerStep.kt` |
| Texts name the Linux helper instead of DS Forever Desktop; a stuck streaming service says "restart Sunshine" | `dsforever/.../stream/*` |
| The video decoder is not forced to its top clock (heat); low latency and realtime priority stay | `dsforever/.../stream/StreamMedia.kt` |
| Clicks land in the game world when streaming from Linux (not yet while a WoW window is open, see *Known problems*): a 4 px relative nudge (out, pause, back) before each click so WoW sees real mouse motion and hands its controller cursor to the mouse; a +1/-1 nudge sums to zero within one frame and does nothing | `dsforever/.../stream/StreamKeys.kt` |
| Quiet-pad wait +90 ms while streaming (controller and mouse travel separately) | `companion/.../TapQuiet.kt`, `TapSink.kt` |
| Update check and problem reports point at this fork, not upstream | `app/build.gradle.kts`, `companion/.../ProblemReport.kt` |
| Reload UI works while streaming: F12 (the add-on's ReloadUI key) is let through; other F-keys stay blocked | `dsforever/.../stream/StreamKeys.kt` |
| `DSFTAP` log line per tap with its caller (diagnostics) | `TapBridge.kt`, `StreamKeys.kt` |
| Click positions +1 screen px: on Linux the pointer landed ~1 px up-left (measured in WoW), on the edge of the tap pad's ~2 px rows, so the row above took the press | `dsforever/.../stream/StreamKeys.kt` |
| The character is taken from a replayed document until a live one comes (a Thor joining a running game never learned it, so no per-character switch was sent) | `companion/.../CompanionHost.kt`, `GameUi.kt` |
| The Linux PC helper (replaces DS Forever Desktop); it installs the add-ons from this repository, so they match the app built from the same checkout | `linux-helper/` |
| The helper shows DS Forever's **Other network** code (the PC's address) under the pairing code, for a Thor on a VPN | `linux-helper/paircode.py`, `dsf_bridge.py` |
| The helper closes WoW and Battle.net after 10 min with no Thor connected (only a WoW a Thor used; `DSF_IDLE_CLOSE_MIN`, 0 = never) | `linux-helper/dsf_bridge.py`, `wow_linux.py` |
| **Keyboard shortcuts instead of clicks** (the key channel, off upstream, is on): CTRL-SHIFT + row key + column key presses the add-ons' hidden buttons without WoW's cursor, so quests, vendor (Sell junk, Repair), and the top-screen switches work with a WoW window open | `TapBridge.kt` (`KEYS_ON`), `TapKeys.kt`, `WowCompanion/TapPad.lua` |
| Live-game key fixes: CTRL-SHIFT-PAGEDOWN is bound in WoW, so the HUD switch row takes the test row's RIGHT; with no row key left, a row key pressed **twice** picks a second row (RIGHT RIGHT + column = the layout row: minimap, chat, tracker) | `TapPad.lua` (`KEY_HOT`, `KEY_PAGE2`), `TapKeys.kt` |
| **Fewer taps after login**: the Start button's mode and B's pet follow are derived or kept by the add-ons instead of told by the app | `WowCompanionQuests/Quests.lua`, `WowCompanionSpells` |
| **Normal game UI** switch (Settings > Top screen > Game windows): minimap, chat, tracker and cast bar back in one tap; `/wcui reset` typed in the game's chat brings back the whole UI | `GameUi.kt`, `GameUiSection.kt`, `Hub.lua` |
| No top-screen taps under a loading screen (`LoadGate`, from the add-on's loading-screen reports); while streaming the login's one restore tap waits for the key handshake (at most 15 s) | `companion/.../LoadGate.kt`, `GameUi.kt`, `TapBridge.kt` |
| The app never downloads a game client onto the device (no automatic update for the local game) | `StartMode.kt` (`STREAM_ONLY`), `WoWForeverScreen.kt` |
| **Ranged tooltips** (2026-11-19, called "Box under the dot" until 2026-11-21): the game's tooltip for the unit under the reticle (`mouseover` > `softenemy` > `softfriend`), never over a tooltip someone else shows; a switch in the Tooltips tile's band (`dotbox on/off` cells on `iact`), `/wcbox` | `WowCompanionHub/Hub.lua` (hub72-73), `WowCompanionInteract/Interact.lua` (i167), `HomeSettings.kt` (`DotBoxSwitch`), `GameUiSection.kt`, `GameUiTiles.kt`, `CompanionHost.kt`, `SettingsPad.kt` |
| Loot window "top screen" holds in fights too (upstream's i144 sends fight loot to the bottom screen) | `WowCompanionInteract/Interact.lua` (i166, `LOOT.top`) |
| Friendly plates On = every friendly plate, through fights (upstream: only the target's, alpha 0 for the rest) | `WowCompanion/Trail.lua` (ag15) |
| Soft-target object tooltip on (the one setting WoW Forever accepts from an add-on); `/wcsoft`. (1.0.41.1) The old account macros *DSF Soft On/Off* are deleted and no longer made | `WowCompanionHub/Hub.lua` (hub71, hub80) |
| While the key handshake is missing (after login, a `/reload` or a stream reconnect), a press asks for it again after 2 s, not 10 s (only the player's own presses ask: no clicks on a timer) | `companion/.../TapBridge.kt` |
| Stream-only hides what only the Thor's own game uses: Performance's Frame limit and Frame generation, General's Account group (saved login, game account, Windows ID, Browser login) | `PerformanceTiles.kt`, `SettingsTabs.kt` (`shown`), `GeneralTiles.kt` |
| **The Thor's add-ons on the PC**: the helper answers `addons_want` like DS Forever Desktop for the managed packages (Polestar, Spoken, Manners, QuestTrail): each only from its own pinned source, size + sha256 checked, staged, never over a folder of yours, old copies to `AddOns-backup-dsforever`, never while WoW runs (before the next start / when it closes), on/off into AddOns.txt for its own folders. Not done: QuestieDB updates, imported add-ons | `linux-helper/pc_addons.py`, `dsf_bridge.py` |
| The pause menu's power button / Exit game (`end_session`) closes WoW on the PC: its own exit waited for, then its window asked to close (`taskkill` without /F inside the prefix, so it saves), ended only if it stays; then the waiting add-ons go in | `linux-helper/dsf_bridge.py` |
| Upstream's Reset knows this edition's saved switches (`dotBoxOff`, `softTgtOff` = settings; `softTgt`, `dotBox` = never) | `companion/.../ResetPlan.kt` |
| **Secure key router** (1.0.37.4): every shortcut key is bound to a SecureActionButton proxy of ours, which clicks the plain dispatcher for ordinary rows and, for a secure bag row picked by "DOWN DOWN + selector", does that bag cell's action itself at the press (its restricted snippet copies the cell's type / item); works in combat, nothing rebound in a fight | `WowCompanion/TapPad.lua` (pad28-29) |
| **Far rows** (DOWN DOWN + selector + column) for rows that had no key: vendor Buy and quantity, the bag rows, worn gear, the bags' pick rows | `TapPad.lua` (`KEY_FAR`), `TapKeys.kt` |
| **Key-only rows** (no place on the tap pad, no click possible): Bags' `bcur0..5` move the bag cursor to a slot in one step (was `bmvq 36` + the bag's name + `bmv`: three clicks); the app uses them only while keys are live | `TapPad.lua` (pad30 `pad.keyRow`), `WowCompanion/Bags.lua` (bags-keycur1), `BagsView.kt`, `TapBridge.kt` (`keysNow`) |
| Perf: the full document spliced from its parts (the HUD encoded once, not three times) and reusing the bags' last collect; fight-start documents spread over later frames; 11 documents encoded once; hitch / perf diagnostics documents | `WowCompanion/Core.lua`, `Sink.lua`, `Hub.lua`, `PadMap.lua`, `Trail.lua` |
| Chat link tooltips still loading ("Retrieving item information") are asked again, up to 8 times | `WowCompanion/Chat.lua` (chat43) |
| The PC helper polls the game's log every 25 ms | `linux-helper/dsf_bridge.py` |
| The Thor never checks for or downloads WoW updates itself (a WoW Forever patch made the launcher update the Thor's folder) | `WoWForeverScreen.kt` |
| (beta 1.0.37.5) A secure row's "click" cells by keys where the target ignores modifiers (the dialogs, the per-window leave on a room switch): the cell's target is mirrored onto the key's proxy out of combat, which clicks it; columns 36-39 through the navigation keys' snippet; `keys.sfx` names the rows | `TapPad.lua` (pad31), `TapKeys.kt` |
| (beta 1.0.37.5) Log lines up to 3600 chars (measured limit ~4000): ~6x fewer log writes per push | `WowCompanion/Sink.lua` (sink2) |
| (beta 1.0.37.5) Worn equipment and the bags' JSON reused between full documents; unit events registered per unit | `Core.lua` (eq1), `Bags.lua` (bj1), `PadMap.lua`, `Hub.lua`, `Character.lua` (ue1) |
| (beta 1.0.37.5-beta.2) **The auction house is the game's own window** (Interact `WINDOWS.auction = false`: not hidden, the controller not taken, no mirror document); the bottom screen types its search box through Chat's lent field (Done = SetText only, the search is the player's press) and shows your auctions / recent purchases read only (`doc.ahinfo`). The app's own auction-house screen is no longer used | `WowCompanionInteract/Interact.lua` (i180-i181), `AhPanel.kt`, `CompanionHost.kt` |
| (beta 1.0.37.5-beta.2) **Sticky typing rows**: chq / chr / chs stay picked after a column (2 s), so a word is the row's keys once, then one key per letter; key presses skip the click double-tap guard | `TapPad.lua` (pad34), `TapKeys.kt` |
| (beta 1.0.37.5-beta.2) More rows by keys: the Auras pick, the Talents rows, the chat rows | `TapPad.lua` (pad32-33) |
| (beta 1.0.37.5-beta.2) Ranged tooltips take over the game's leftover world tooltip of another unit; blocks traced | `WowCompanionHub/Hub.lua` (hub75) |
| (1.0.38.1) The Controller room's open (padtab page-3 code 24) and its Extra / chooser row by keys; the tap-to-cast bar a secure far row (a slot press = a key that casts the cell's spell / item / macro) | `WowCompanionSpells/Book.lua` (P3[24]), `WowCompanion/TapPad.lua` (KEY_FAR extra, castbar), `ControllerView.kt`, `PadMapModel.kt` |
| (1.0.41.1) **Hold to cast while streaming**: the presses to the PC go through upstream's hold timer, the controller's Guide button is the "held" marker (one Guide check per stream until it has worked once) | `HoldCast.kt`, `stream/StreamTop.kt`, `PadMap.lua` |
| (1.0.41.1) **Pin buffs for fights** (two per character): the pause wheel's page 3 cancels them in a fight (a `/cancelaura` cell armed out of combat) | `HomeView.kt`, `HomePauseView.kt`, `Auras.lua`, `ActionBar.lua` (cb17) |
| (1.0.41.1) Controller rumble and a short buzz on queue pops / ready checks / invites; Settings > Help > Keyboard link (keys vs clicks, last 5 min); problem reports open an issue on this repository | `stream/ThorRumble.kt`, `KeyHealth.kt`, `ProblemReport.kt` |
| (1.0.41.1) The Controller room's switches (toolbar, Combat controls, Start attack) by keys: padtab page-3 codes 30-35, set straight to on / off (since 1.0.49.1 their own key-only row `dsfsw`) | `PadMapModel.kt`, `ControllerView.kt`, `Book.lua` (b85) |
| (1.0.41.1) The background art (indoor minimaps, icons) waits while a stream runs, as the indoor maps do | `PlayGate.kt` (`artGameBusyNow`), `ArtHarvest.kt` |
| (1.0.41.1) The In combat diamond shows a button's normal action dimmed when it has no In combat entry; bank ZL / ZR jump bank / bags; Smart Y's fire row also on WoW Forever's "Violet Flames" campfire | `PadTabPage.kt`, `Interact.lua` (i191), `PadMap.lua` (m198) |
| (1.0.41.2) **Second far bank** (DOWN DOWN DOWN + selector + column): the Spellbook row and the Macros room's row by keys; handler cells at columns 36-39 too | `TapPad.lua` (pad39-40, `KEY_FAR2`), `TapKeys.kt` |
| (1.0.41.2) Delete a macro from the Macros list (Y), with the editor's Cancel / Delete ask | `Spells.lua` (s19), `MacrosView.kt` |
| (1.0.44.2) **Live chat**: the Chat room types into the game's own chat box as real keys (one key-only row "chlive" arms the add-on's watch, the game's own Enter opens and sends; the chat type as the game's prefix; the PC's keyboard layout from the helper's welcome `kb`); typing mirrored on the top chat strip; no pad presses while the box is open | `ChatLive.kt`, `InputSink.kt`, `Chat.lua` (chat45), `TapPad.lua` (pad41), `dsf_bridge.py` |
| (1.0.44.2) **A / B to the game's own pop-up** (soulbound / auction confirms) while a room holds the controller, out of combat; the app never presses those (1.0.49.1: a commodity's own buy dialog is not a pop-up and gets no controller focus: its Buy Now / Cancel are the AH remote's, by key) | `Interact.lua` (i195), `DialogPad.kt`, `DialogView.kt`, `AhPanel.kt` |
| (1.0.44.2) The unit menu's row (Trade's /trade, Inspect, Focus, pet cells) by keys; crafted gear's stat changes in Professions | `TapPad.lua` (pad41), `Professions.lua` (p30), `ProfessionsModel.kt` |
| (1.0.48.1) **Buff pop-ups switch**: the game's new-buff pop-up (BuffFrameTooltip) always held at alpha 0; On = the add-on's own tooltip copies the aura in the top screen's bottom left corner. No CVar, nothing of the game's moved | `Trail.lua` (bp1), `Interact.lua` (i197), `HomeSettings.kt` (BuffPopSwitch), `GameUiSection.kt` |
| (1.0.48.1) **Damage meter Reset**: the game's own C_DamageMeter.ResetAllCombatSessions by a key-only row, out of combat; a two-tap Reset on Home's meter | `Auras.lua` (d6), `TapPad.lua` (pad43), `DamageMeterView.kt` |
| (1.0.48.1) Pin for fights inside upstream's buffs sheet (above Remove); the Controller room's codes moved to page 4 (4-10) and Leave Battle to column 12 around upstream's new cells (1.0.49.1: moved again, see below) | `HomeView.kt`, `PadMapModel.kt`, `Book.lua`, `HomePauseModel.kt` |
| (1.0.48.2) The Add-ons card shows the PC's state per package (the helper's items name id / key / tag); the helper moves a package's former folders of its own to the backup | `PcAddonsWant.kt`, `ThirdPartyAddons.kt`, `AddonTiles.kt`, `linux-helper/pc_addons.py` |
| (1.0.48.2) **Rumble patterns**: six patterns x strength, one per trigger (low health from the game's LowHealthFrame, a player's hit, death, breath, loss of control, low mana from "nomana", combat, pop-ups by kind, whispers); the add-on only reads ({type "hap"}) | `Rumble.kt`, `RumblePictures.kt`, `ControllerTiles.kt` (Rumble group), `DialogView.kt`, `Trail.lua` (rb1) |
| (1.0.48.3) **Item pouch** on the tap-to-cast bar: one slot holds 8 chosen items, used by the bar's own key row; the Spellbook no longer opens at login (settings clicks wait for the stream's tap calibration) | `ActionBar.lua` (cb22), `TapPad.lua` (pad44), `CastBarPouch.kt`, `CompanionHost.kt` (`page3Busy`), `TapCal.kt` |
| (1.0.48.4) Collections, the Clock and the item wheel (use + pins) by keys (second far bank selectors 5-6) | `TapPad.lua` (pad45-46), `Radial.lua` |
| (1.0.49.1) **Upstream 1.0.49 merged**: the Controller room's switches and open on their own key-only row `dsfsw` (selector 7); Legacy on the Start wheel = upstream's Legacy room (the 1.0.48.4 game window dropped); Leave Battle at pause column 20, sharing page 3's Previous step place | `TapPad.lua` (pad47), `Book.lua` (b108), `PadMapModel.kt`, `HomePauseModel.kt` |
| (1.0.49.1) The Quests room's own map open by key is no longer taken for M; page-3 settings wait for the key handshake after a `/reload`; Legacy challenges show their requirements; the commodity buy dialog's Buy Now / Cancel on the AH remote | `Map.lua` (mr8), `CompanionHost.kt`, `TapBridge.kt`, `Talents.lua`, `LegacyView.kt`, `Interact.lua` (i199), `AhPanel.kt` |
| (1.0.58) **Upstream 1.0.58 merged**: More bars take all 40 castbar cells, so the item pouch and the buff pins moved to their own secure row `castbaru` (far bank selector 9); the pouch's page-4 edits go through operand 29 | `ActionBar.lua` (cb25), `TapPad.lua` (pad49), `Book.lua` (b112), `CastBarArrange.kt`, `CastStripModel.kt` |
| (1.0.58) **Tooltip at the reticle**: the dot box sits beside the reticle (the corner with the reticle off), takes over the game's own box of the same unit, and puts the tooltip's spot back when it goes; Controller > Buttons > Tooltip at the reticle switches it (the Top screen's Ranged tooltips row removed) | `Hub.lua` (hub104), `ControllerTiles.kt`, `HomeSettings.kt` (`DotBoxSwitch.sync`), `GameUiSection.kt` |
| (1.0.58) Vendor: the hidden window's item tooltip stays dark on every show; the reagent bag sells | `Interact.lua` (i202, i207) |
| (1.0.58) **Bank**: every bought tab one scrolling grid (no pages), deposit / withdraw onto a not-full stack first, Clean Up = the game's bank sort (its pad cell kept for the session) | `Interact.lua` (i203-i206), `Bags.lua` (`WC.bagsDeposit`), `InteractView.kt` |
| Own front page; DS Forever's README follows unchanged in a fold | `README.md` |
| One-command Linux build | `linux-build.sh` |

Changed upstream files carry a `Linux Edition` / `Linux Streaming Edition` comment (GPL-3.0 section 5a). No upstream code is deleted:
the edition's behaviour sits behind switches, and the runtime is left out at packaging time, so upstream merges stay small.

## What is left out

- (beta 1.0.37.5-beta.2) **The app's own auction-house screen** (upstream's mirrored auction house on the bottom screen): the game's own
  window on the top screen replaces it. Its code is still in the source, unused.

The Streaming Edition's APK does not package what only the local game (WoW running on the Thor) uses. The code that would
use it stays, unused:

- the runtime components: the Proton/Wine build, DXVK, both Turnip drivers (`bundled_components`), box64, PulseAudio,
  `redirect.tzst`, `libredirect-bionic-wx*.so` (proprietary per THIRD_PARTY_NOTICES), the Windows components, LSFG;
- the container's prebuilt libraries: `libkgslshim`, `libpulse*`, `libsndfile`, `libltdl`, `liblsfg-vk-layer`,
  `libgnoverlay`, the DNS shim, `libevshim`, `libhook_impl`, `libmain_hook`, `libpatchelf`, `libvortekrenderer`,
  `libvirglrenderer`, `libpulseaudio`.

The Samsung perfsdk jar RELEASE_NOTICES.md mentions is not in this source snapshot at all.

## Known problems

- **Chat commands typed in the app's chat** (`/reload`, `/wcui ...`): since 1.0.44.2 the app types into the game's own chat box, so
  they go in as typed and the game's Enter runs them; not fully tested yet.
- **The app's own press on some game pop-ups taints the game's controller code** (the next window's open or close then gets
  "WowCompanion has been blocked"). AH purchases and soulbound equips are therefore the controller's own A; the cause in the key
  path is not found yet. (A commodity's Buy Now is not such a pop-up: the Thor taps it, by key.)
- **"Normal game UI" doesn't bring back a hidden player, target or party frame**; `/wcui reset` in the game's chat does.
- Right after connecting, the camera may turn by itself until the right stick is moved (cause not settled; not being worked on).
- **Soft targeting is the controller's only** in WoW Forever (`SoftTargetEnemy`, its range and `SoftTargetInteract` are secure, even
  from a macro): ranged tooltips get enemies through `softenemy`, friendly units and NPCs only through their nameplates (Friendly plates On).

## Untested

Built and passing the off-device tests, but **not yet tried in the game**. Reports welcome.
- (1.0.58) Cancelling a buff pin from the pause wheel (its own row now); More bars 2 and 3 with this edition's pouch beside them.
- The pet frame and party frame switches; 1.0.34's Damage meter switch.
- The short buzz on queue pops, ready checks and invites (1.0.41.1). The game's rumble itself reached the Thor on 2026-12-08
  (with Android's Vibration & haptics on; off, Android drops every buzz).
- The friendly-nameplate and other switches whose column keys are punctuation (`-`, `=`, `[`, `]`): they may not arrive on non-US
  keyboard layouts.
- Layout row by keys (RIGHT RIGHT + column): minimap, chat and tracker toggles (added 2026-11-18).
- B's pet follow kept per character (Hunter / Warlock).
- Spells' secure rows, bag moves and Clean Up still go as clicks (no keys yet); opening the game's bags on entering Bags and closing a
  game window on a room switch too (the next beta moves those to keys).

Tested on the Thor (2026-11-21, 1.0.37.4): every shortcut through the secure router, a bag item by keys out of combat and in a
fight, the one-step bag slot pick, vendor buy / sell, quests, HUD switches, chat item links, fights (stutter).

Tested on the Thor (2026-11-19): DS Forever 1.0.36 (relog HUD, keys, power button), loot window on top in fights, every friendly
plate, the box under the dot (now Ranged tooltips) with quest lines (its Settings switch: not yet).

Tested on the Thor (2026-11-17/18): quests (pick, accept, reward), Sell junk, Repair, buy and sell, player and target frames,
nameplates, Reload UI, 1.0.34's Edit layout (move + Save), Buffs and Cooldown Manager switches, an instant relog with the layout kept, per-character settings, Normal game UI on/off.

## Thor setup

- Window focus: **Top screen**. With auto-lock, touching the bottom screen moves focus there and controller presses
  (L/R in the bottom menus, game buttons) stop arriving.
- Pairing over a VPN: tap **Other network** on the pairing screen and type the second code `dsf-bridge code` shows.

## Build

```
./linux-build.sh --test       # debug APK + tests (development)
./linux-build.sh --release    # signed release APK + helper tarball (needs your WC_KEY* signing values; see Releases)
```
Builds the two native libraries (CascLib, Recast) and fetches the Moonlight prebuilts if missing, then the APK. Without the
native libraries the app says "this build has no file reader". `DSF_LOCAL_RUNTIME=1` also fetches (checksum-verified) and
packages the local game runtime, as upstream's full app.

## Following upstream

```
git fetch upstream
git merge upstream/main          # conflicts are usually only in the files in the table above
./linux-build.sh --test
```
Upstream's version number is kept (the fork tracks its releases); the app's update check is pointed at this repo.

## Releases

GitHub releases tagged `linux-v<DS Forever version>.<n>` (e.g. `linux-v1.0.37.1`): the signed APK
(`DS-Forever-Linux-Streaming-<version>.apk`), the helper with the add-on set of the same commit (`dsf-linux-helper-<version>.tar.gz`:
`linux-helper/` + `addon-set/`, which the helper uses when it is not inside the repository), `SHA256SUMS` for both, GitHub's
source archive of exactly that commit, and the CHANGES.md part as notes. `DSF_RELEASE=<version>` names the files. Built with `./linux-build.sh --release` (minified, signed with this edition's own key, kept off git; SHA-256
`40:FF:67:81:20:22:18:E3:36:96:AB:FB:13:44:D2:27:1B:C4:33:1A:BC:E8:4F:27:69:64:E5:83:D4:3D:C7:69`). The tag never looks like a DS
Forever version and the file is not named `DS-Forever-<version>.apk`, so the app's update check stays quiet instead of fetching it.

## Sharing

- **Source:** free to share, fork and change under GPL-3.0. Keep the notices, mark your own changes.
- **APKs:** each release carries one (2026-11-20, the user's pick after looking at how DS Forever, WoW Forever for Android, GameNative
  and Artemis publish theirs). Leaving out the local runtime removes every part DS Forever's RELEASE_NOTICES.md lists as not cleared
  for redistribution (Proton/Wine build, Turnip, `redirect`, `libkgslshim`, PulseAudio/box64 builds, the lsfg layer). Still inherited
  as upstream ships them: a few GameNative/Winlator prebuilt libraries (`libahbimage`, `libasurface_renderer`, `libwinlator*`) and
  the fonts' and some artwork's exact provenance (RELEASE_NOTICES.md, "Actual Launcher Inputs"). Every release offers its complete
  corresponding source (GPL-3.0 section 6): GitHub's archive of the tagged commit.