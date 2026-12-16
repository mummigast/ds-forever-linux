# Changes in DS Forever Linux Streaming Edition

Newest first. This is the STABLE line (`main`); what the beta has on top: [CHANGES.md on the beta branch](https://github.com/mummigast/ds-forever-linux/blob/beta/CHANGES.md) (see "Stable and beta" in the README). Based on DS Forever 1.0.49 (this edition's add-on set 520). What differs from DS Forever in general: [FORK.md](FORK.md).


## 2026-12-16: on `main` (next release), DS Forever 1.0.58, add-on set 563

Upstream DS Forever 1.0.57 and 1.0.58 merged, then played on the Thor 2026-12-16.

From upstream ([1.0.57](https://github.com/Jreese702/DS-Forever/releases/tag/v1.0.57),
[1.0.58](https://github.com/Jreese702/DS-Forever/releases/tag/v1.0.58)): **More bars**, up to two extra tap-to-cast bars
(Edit Home: bar 1's menu, More bars None / 1 / 2), melee / ranged spell swap fixes, B's Back double tap, the hold ring's pace,
Smart Graphics' What's new kept shut, login line fixes.

This edition:
- **The item pouch and the buff pins kept** next to More bars: they moved to a row of their own, so bars 2 and 3 have all their slots.
- **Tooltip at the reticle:** the tooltip for what you point at sits beside the reticle, not in the screen's corner. It also moves
  the game's own tooltip of the same unit there. **Controller > Buttons > Tooltip at the reticle** is now its only switch (the Top
  screen's "Ranged tooltips" row is gone); Off puts tooltips back in the corner.
- **Vendor:** the first item's tooltip no longer shows on the top screen while you sell. The **reagent bag** is in the sell list.
- **Bank:**
  - **One big bank:** every bank tab you bought is one grid you scroll with the D-pad or a finger. No side tabs.
  - **Deposit and withdraw stack** like the game's right-click: onto a not-full stack of the same item first, the rest in a free slot.
  - **Clean Up** at the top right of the bank runs the game's own bank sort (Up from the grid's top row with the D-pad).
  - Bank tabs show all their slots (up to 98; the cap was 40).

Not yet tried in the game: cancelling a buff pin from the pause wheel, More bars 2 and 3.

## 2026-12-15: linux-v1.0.56.1, DS Forever 1.0.56, add-on set 544

Upstream DS Forever 1.0.50 through 1.0.56 merged, then the Dungeon Journal finished and played on the Thor 2026-12-15.

From upstream ([notes](https://github.com/Jreese702/DS-Forever/releases/tag/v1.0.56)): a Spellbook you can tap to cast out of combat,
a Button glyphs setting (Nintendo / Xbox / PlayStation), Social's Recent Allies and Friend Requests, trading loot-trade items and
currency purchases, and hold-to-talk chat (your draft comes back, and it follows a group change).

This edition:
- **One Dungeon Journal** for the Map room's Dungeons button and the Quests room's tab, joined with the optional
  ForeverDungeonJournal add-on: every dungeon once (no more "The Stockade" next to "Stormwind Stockade"), its bosses with their
  **portraits**, their drops with the game's **stats** when you select one, its quests with Track and Show on map. Scroll the list
  and a page with a finger.
- **Scarlet Monastery's four wings** as four dungeons: Graveyard, Library, **Armory** (Herod) and **Cathedral** (Fairbanks,
  Mograine, Whitemane), each with its own bosses and drops. The add-on lists only two wings; this edition adds the other two
  until the add-on has them itself.
- **B on a dungeon page** steps back to the list (it closed the Journal and went Home).
- **The Journal from the Map room** showed a bare list until the Quests room had been opened once; it now has everything at once.
- **Cast from the Spellbook** goes by keys, no longer a click the stream could lose.
- The Dungeon Journal add-on has its card in Settings > Add-ons.

## 2026-12-10: linux-v1.0.49.1, DS Forever 1.0.49, add-on set 520

Upstream DS Forever 1.0.49 merged (1.0.49.1-beta.1 below) and played on the Thor 2026-12-10: the Quests room, Legacy, the Controller
room's switches, the Start wheel, the pouch, the item wheel, the tap-to-cast bar and the auction house.

- **The Quests button** opened Questie, then jumped to the Map room, which closed it: the Quests room's own open of the game's map
  went by key and was taken for the player's M. It now stays in the Quests room.
- **The Spellbook after a `/reload`:** a setting the app re-sends went out as clicks in the moment the key link was being renewed,
  and hit the Spellbook row. Those presses now wait for the key link (at most 15 s).
- **Legacy challenges show what they need:** tapping a challenge (e.g. Novice Spelunker) opens it with its requirements, a tick on
  each one met; a second tap folds it.
- **Auction house, commodities:** the buy dialog's Buy Now got no controller focus, so A did nothing. While it shows, the Thor offers
  its **Buy Now** and **Cancel** (as keys, like Buy now); an item's buyout / bid / cancel confirm stays the controller's A. No text box
  keeps the keyboard focus under that dialog.

## Beta 1.0.49.1-beta.1 (rolling linux-beta, 2026-12-10): upstream DS Forever 1.0.49 merged, add-on set 516

Everything from linux-v1.0.48.4 plus upstream 1.0.49: dungeons in the Map room (maps, bosses, entrances), the Questie and Journal
tabs in the Quests room, a Bags widget for Home, the Collections and Legacy rooms, the Shop on the pause wheel, autocorrect, scrolling
long tooltips, disenchant / professions / bags / macro / tap-to-cast fixes ([upstream's notes](https://github.com/Jreese702/DS-Forever/releases/tag/v1.0.49)).
Merge notes for this edition:
- **Legacy** on the Start wheel now opens upstream's own Legacy room (replaces 1.0.48.4's game window); **Shop** opens the game's Shop.
- **Leave Battle** shares the Start wheel's "Previous step" place on page 3 (it shows there in a battleground).
- The Controller room's switches (DS toolbar, Combat controls, Start attack) and its open-by-keys moved to their own key row, so
  upstream's new codes no longer clash with them. Worth a check: toggle each switch once.
- Not yet tried on the Thor: everything above; the item pouch and the key-router fixes are carried over unchanged.

## 2026-12-10: linux-v1.0.48.4, DS Forever 1.0.48, add-on set 508

On top of linux-v1.0.48.3. Played on the Thor 2026-12-09: Legacy, Collections, the item wheel.

- **Legacy on the Start wheel:** the wheel's Legacy (greyed "coming later" before) opens the game's own Legacy window (the
  account-wide Adventure / Professions / Resourcefulness trees), as Collections opens its window. Offered once the game unlocks it.
- **Collections, the Clock and the item wheel by keys:** picking Collections on the Start wheel did nothing (its click was lost on the
  stream); the wheel's game windows, items used from the item wheel (D-pad Up) and pinning an item to a slice now go as keyboard
  shortcuts through the add-on's key router.
- **Toys:** the pouch and the item wheel would list a Toy Box's toys, but WoW Forever has no Toy Box (toy-like items stay in your bags
  and are offered as bag items).

## 2026-12-09: linux-v1.0.48.3, DS Forever 1.0.48, add-on set 503

On top of linux-v1.0.48.2. Played on the Thor 2026-12-09: the pouch, the login fix.

- **Item pouch:** one tap-to-cast bar slot can hold a pouch of 8 items (food, potions, Hearthstone, anything usable in your bags).
  Tap an empty slot's + and pick "Item pouch" (the + asks only while the pouch is not on the bar). Tap the pouch to open it; tap an
  item to use it (in fights too), + to add one from your bags, hold an item to remove it. One pouch per character, the same in every
  Home layout. The pouch's items ride the bar's own key row (no new keys, nothing of your binds or macros touched). Changes made in a
  fight wait for its end. Toys not yet (they are not in your bags).
- **The Spellbook no longer opens at login:** a setting the app re-sends at world entry went out as a click before the app had
  measured where the stream's taps land, and hit the Spellbook row. Those clicks now wait for that measurement.
- **Bag picker by touch:** Choose and Back in the "Pin an item" / "Add to pouch" picker answer a finger (they only worked with the
  controller before).

## 2026-12-09: linux-v1.0.48.2, DS Forever 1.0.48, add-on set 502

On top of linux-v1.0.48.1. Played on the Thor 2026-12-08 / 09: the rumble patterns, the Add-ons card, Spoken on the PC.

- **Rumble patterns:** Settings > Controller > Rumble. Six patterns (Tap, Double, Triple, Long, Heartbeat, Rising) and a strength
  (Low / Medium / High); each trigger is Off or one pattern, and picking one plays it so you can feel it. Triggers: low health (the
  game's own red flash at 35 % or less; Heartbeat, repeating until you are above it), attacked by a player, death (you or your pet),
  breath running out, lost control (stun, fear, silence, root), low mana (a spell on your bars runs short), pulled into combat, queue
  pops and ready checks, invites and duels, summons and resurrects, whispers. On out of the box: low health and the three pop-up
  kinds. The add-on only reads the game; nothing is pressed. Android's own "Vibration & haptics" switch must be on (off, Android drops
  every buzz).
- **Add-ons card shows your PC:** the add-ons' buttons said "Next start" although the add-on was installed on the PC (that word was
  about the Thor's own game copy, which this edition never starts). They now say "Installed on your PC", "Goes in on your PC when
  WoW is closed", or why it is not there. Needs the helper from this build.
- **Old Spoken folders tidied on the PC:** the helper moves folders an older version of an add-on brought and the new one no longer
  has (Spoken 3.4's Spoken Player, Spoken Books, Spoken Zones) to the backup folder, never deleted, only its own, with WoW closed.

## 2026-12-08: linux-v1.0.48.1, DS Forever 1.0.48, add-on set 501

On top of linux-v1.0.44.2: upstream DS Forever 1.0.45, 1.0.46, 1.0.47 and 1.0.48 merged, plus two additions of this edition.
Played on the Thor 2026-12-08: general play, the Controller room and its switches, the buffs sheet with Pin for fights, the damage
meter and its Reset, buff pop-ups, binding from the Spellbook after the 1.0.48 merge.

**New from DS Forever 1.0.45 - 1.0.48 (upstream):**
- Smoother play: the app and the add-ons do much less work per frame; no more rooms that stop updating.
- Cooldown numbers on the bars (Settings > Controller > Buttons, off by default); a buffs and debuffs sheet with every aura and its
  full tooltip.
- Home: a damage meter, a movable Buffs module, the quest card's three looks, hold any widget to edit it.
- A custom map pin (A on an empty spot of the map), the way back to your body drawn on the maps, the quest route back through Polestar.
- Tap-to-cast bar: the gold + on an empty slot adds a skill, hold a slot to move it.
- The pause wheel opens the game's Collections, Clock and Minimap settings; Mounts has its own tab in the binding chooser.
- 1.0.48: the fix for the freezes on 1.0.47 (the game's log is never emptied when that is refused), and every action bar change the
  add-ons make goes through one check that never acts in a fight.
- Fixes for quest tracking, the mailbox (Open All, letters 41-50) and the Accept at your corpse.

**New in this edition:**
- **Buff pop-ups switch:** with a controller, the game pops up a tooltip for a few seconds every time you gain or refresh a buff.
  Settings > Top screen > Tooltips > Buff pop-ups: Off (the default) hides them; On shows them in the top screen's bottom left
  corner, away from the game's own tooltip in the bottom right. Hovering or selecting a buff still shows its tooltip. The game's
  tooltip is only made see-through, never moved, and its CVar is left alone (the approach of ollidiemaus/qol's "Hide new buff
  tooltips").
- **Damage meter Reset:** Home's Damage meter module has a Reset at its head's right after a fight (tap, then "Reset?" within 3 s):
  the game's own meter reset, so the top screen's meter clears too. Refused in a fight.
- Pin for fights now sits in upstream's new buffs sheet, above Remove. Sleep is hidden while streaming (it acts on a game on the Thor).

Inside: the Controller room's open and switches use padtab page-4 codes 4-10, Leave Battle the pause row's column 12; set 501 is
above upstream's 500.

## 2026-12-07: linux-v1.0.44.2, DS Forever 1.0.44, add-on set 478

On top of linux-v1.0.44.1. Played on the Thor 2026-12-07: chat (say, whispers from the Y menu), the auction house, equipping
soulbound gear, Professions.

- **Live chat:** the Chat room types straight into the game's own chat box as real keys, the way the auction house search already
  did. One key opens the box, the chat type goes in as the game's own command ("/w Name ", "/p "), Send is the game's own Enter.
  Your typing shows on the top screen's chat strip. Whispers (also from the Y menu) work again; before, the app spelt every letter
  into the add-on one key at a time and gave up after 4 s ("No answer from the add-on"), and a leftover buffer could send text you
  had deleted. Punctuation and å / ä / ö follow the PC's keyboard layout (the helper reports it). Text the game kept in its box is
  cleared first; leaving the room empties and closes the box. Commands and voice lines are typed at a typist's pace.
- **No more "WowCompanion has been blocked" after buying on the AH or equipping soulbound gear:** the app's own press on those
  pop-ups left the game's controller code tainted, and the next window's open or close was blocked. Now your A / B go straight to
  the game's pop-up (also while a room holds the controller); the bottom screen shows the buttons with their A / B glyphs.
- **Trade from the target wheel works** (its key was missing, so the press was a click that got lost).
- **Professions:** crafted weapons and armour show their stat changes against what you wear.
- **Equip's soulbound confirm** no longer waits seconds for the app's backup press.

## 2026-12-03: linux-v1.0.44.1, DS Forever 1.0.44, add-on set 470 (tested)

On top of linux-v1.0.41.2 (the two betas 1.0.43.1-beta.1 and 1.0.44.1-beta.1 together). Played on the Thor 2026-11-30 and
2026-12-03: hold to cast over the stream, the DS toolbar switch, buying on the auction house, the tap-to-cast bar after an app
restart, a group invite with a role picked on the Thor.

- **Upstream DS Forever 1.0.44:** a breath / fatigue / feign-death bar under the cast bars (red edges under 25 %), the tap-to-cast
  bar shows cooldowns in a fight, casting, low mana and range, cooldowns on the ZL / ZR layers, a "Quest log full" screen (hold A
  1 s to abandon), a druid form's own In-combat spells on Home and the top bar, Home's small map shows every turn-in, the hold
  charge ring is back, optional Forever Loot Sparkles add-on, sturdier add-on installs with update notices.
- **Group invites with roles:** the invite on the Thor has a "Switch to <role>" button (it ticks the game's own role box), the
  role of your spec is ticked again for every new invite, and when the game offers no role at all its own invite stays visible on
  the top screen (before, Accept stayed greyed out with no way to pick a role).
- **Upstream DS Forever 1.0.42 and 1.0.43:** a rebuilt hold to cast, single screen mode, Edit Home's top-screen preview, a
  Render size setting (720p by default), a frame limit with frame generation and a 30 fps choice. Plus their bug fixes (AH buttons,
  a Druid's per-form fight sets, chat cleared on a character switch).
- **Hold to cast while streaming, upstream's new way:** tap = the normal spell (on release); hold = nothing until the ring fills,
  then the hold spell casts at once while you still hold. The ring and the hold icon growing into the big button show on the Thor.
  The fork's old Guide-button signal is gone; the Thor only shapes your own controller's state (no extra presses), and the
  self-correcting timing sends no keys while streaming.
- **Auction house:** buying a commodity works again (after Buy Now the game put its cursor in the quantity box, so the confirm was
  typed into it as text).
- **After an app restart or a reconnect,** the Thor gets the tap-to-cast bar and the hold buttons at once (the PC helper keeps the
  newest copy of every document type for a joining Thor, also over a helper restart).
- **The 15 s refresh:** the merge's staged heartbeat skipped the add-ons' own refreshes (friends / guild, quest pins, Character...);
  this edition keeps its own heartbeat (already measured at ~45-50 ms), so those keep refreshing.
- **The Controller room's open and its switches by keys** moved to other key codes (upstream needed the old ones). Same behaviour.

## 2026-11-27 (afternoon): linux-v1.0.41.2, add-on set 466 (tested)

On top of linux-v1.0.41.1. Tested on the Thor 2026-11-27: the Spellbook and Macros rooms by keys, creating and deleting macros,
binding from the Spellbook (also to Party mode).

- **The Spellbook room by keys:** its spell picks, switches and buttons now go to the game as keys instead of screen clicks that
  could miss on the stream (Settings > Help > Keyboard link no longer lists "spells").
- **The Macros room by keys:** creating and editing macros no longer loses taps on the stream.
- **Delete a macro from the list:** the Macros room's list has **Delete** (Y) beside Edit and Bind; it asks Cancel / Delete first.

### Known issues in this release

- The very first tap that opens the Spellbook room can still go as a click while another room holds its row.
- Party mode binds A, X and Y only (plain, with ZL or with ZR); B is the Bind box's cancel and ZL + ZR is not a Party mode layer.
- The rest as in linux-v1.0.41.1 below.

## 2026-11-27: linux-v1.0.41.1, DS Forever 1.0.41, add-on set 464 (tested)

On top of linux-v1.0.39.2. Tested on the Thor 2026-11-27: hold to cast over the stream, our cast bar above the HUD, pinned buffs
cancelled in a fight, Edit Home tabs, the Controller room and its switches, indoor maps, Keyboard link, bank deposit and withdraw,
Smart Y by a campfire. Built and tested off-device only: the Group Finder by keys, the rumble, the bank's ZL / ZR.

### New from DS Forever 1.0.40 and 1.0.41 (upstream)

- **Edit Home tabs:** Out of combat, In combat and Party mode each keep their own Home layout, edited on their own tab.
- **Our own cast bar in fights,** right above the HUD on the top screen (or across the bottom screen if you pick that), with the
  swing timer.
- **Performance mode:** Home's animations ease off while you move or fight (the bottom screen redraws at ~30 Hz), automatically.
- **Lighter add-ons in fights:** fewer flushes and no full 15 s snapshot mid-fight.
- **Smart Y sits you down by a campfire.**
- **The Controller room** shows just Press and Hold per button (Move / Bind hold / Bind).

### New in this edition

- **Hold to cast while streaming:** two spells on one button - tap for one, hold for the other (hold time in Settings: 0.3 / 0.4 /
  0.55 s). Upstream built it for the Thor's own game only; here the presses to the PC go through the same timing, with the
  controller's Guide button as the "this was a hold" signal. A one-time check presses Guide once to see that the game gets it; once
  it works it is not repeated. If the check fails, hold to cast simply stays off.
- **Pin buffs for fights:** in Home's buff list, **Pin for fights** (up to two per character). In a fight the pause wheel (Start,
  page 3) shows **Cancel <buff>** for each: one press cancels it (for an accidental Divine Shield or Ice Block). **Unpin** in the
  same list.
- **Settings > Help > Keyboard link:** whether your presses reach the game as keys (green), which rooms still use clicks (amber),
  or that the link is not up yet (red).
- **Rumble:** the game's controller rumble reaches the Thor, and a short buzz when a queue pops, a ready check or an invite comes.
- **The Group Finder by keys** instead of clicks.
- **Settings tabs are easier to hit** (a full 48 dp touch area; the look is the same).
- **The map says "Your position is hidden by the game in here"** in dungeons and battlegrounds instead of going blank.
- **Problem reports go to this project:** Send opens a pre-filled issue on this repository.
- PC helper: `dsf-bridge doctor` also checks the PC clock, Sunshine's encoder (hardware or software) and other streaming programs;
  the Thor warns when the two clocks differ by more than 3 s.

### Fixed

- A game rumble running when the stream ended kept buzzing; it now stops.
- With a long buff list the pin buttons could end up without a cell; they now get theirs first.
- The Controller room's open by keys and upstream's new fight cast bar used the same internal code; ours moved (they would have
  triggered each other).
- **The Controller room's switches** (DS WoW toolbar, Combat controls, Start attack on cast) went to the game as screen clicks
  that often missed while streaming, so the toolbar seemed not to switch. They now go as keys, set straight to on or off.
- **The In combat diamond** in the Controller room left a button blank when it had no In combat spell, while the right page
  showed what it does in a fight. It now shows that normal action, dimmed.
- **Background art (indoor minimaps, icons) no longer builds while you stream:** it ran for up to 20 minutes during a stream
  (fan noise). It waits for the stream to end, as the indoor maps already did.
- **Smart Y's Sit by the fire** now works at WoW Forever's campfire (its "Violet Flames" buff), not only the classic Cozy Fire.
- **Bank:** ZL / ZR now jump between the bank and your bags (L / R still work too).
- The add-on's own **DSF Soft On / DSF Soft Off** account macros (a "?" picture, nothing to cast) are deleted and no longer made.

### Known issues in this release

- **Hold to cast:** holds belong to a tab: one set on Out of combat does nothing in a fight (set it on In combat too). If the Steam
  overlay opens when the Guide check runs, turn off Steam > Settings > Controller > "Guide button focuses Steam".
- A few actions still go as clicks: picking or casting a spell from the Spellbook room, the spell radials, party frames.
- Cancelling a pinned buff takes the pause wheel (Start, page 3); a quicker way is planned.
- Chat commands typed in the app's chat (`/reload`, ...) aren't sent: use the game's own chat for those.
- No dungeon map inside the Stockades. In a battleground, X on flags / corpses and Leave Battle are not played yet.

## 2026-11-24 (afternoon): linux-v1.0.39.2, add-on set 458 (bugfix)

On top of linux-v1.0.39.1. Tested on the Thor 2026-11-24: Professions from the first viewing, entering Bags. The bank changes are built and tested off-device, not played yet.

- **Professions show on the bottom screen the first time** you open one: the room's buttons go as keys instead of clicks that
  could get lost on the stream, and the recipe list is read again while the game is still loading it.
- **Entering Bags no longer fires your D-pad spell shortcuts:** the room takes the controller at once (by keys), before the game's
  own bag window opens behind it.
- **Bank:** the pointed item's name and kind show in the footer (for example "Recipe · Tailoring"); L / R jump the cursor between
  the bank and your bags; the Bank / Account Bank tabs are a row the D-pad reaches (A picks).

### Known issues in this release
- Chat commands typed in the app's chat (`/reload`, ...) aren't sent: use the game's own chat for those.
- A few actions still go as clicks: opening your bags' game window, moving items between bags, picking a spell from the spellbook.
- *In fights: Top screen* can put the moved buttons in the wrong layout.
- Live typing works in the auction house only (letters, digits and spaces; no å, ä or ö yet).
- No dungeon map inside the Stockades (being looked at). In a battleground, X on flags / corpses and Leave Battle are not played yet.

## 2026-11-24: linux-v1.0.39.1, DS Forever 1.0.39, add-on set 456 (tested)

On top of linux-v1.0.38.4. Tested on the Thor 2026-11-24: party invites with roles, the battleground entry pop-up, no "blocked" pop-up in a battleground, the Map room from the Start wheel, general play with no Lua errors. Not tested yet in a battleground: X on flags and corpses in a fight, Leave Battle.

- **DS Forever 1.0.39** (upstream): fewer freezes, sign-in fixes, Start opens the pause wheel with the toolbar off too, the auction
  house Sell list scrolls and shows the items the game won't take (greyed, with why), crate picks list trade goods.
- **Party and group pop-ups on the bottom screen:** an invite from a group with roles (it showed only on the top screen, with Accept
  greyed), battleground "Enter Battle", PvP and dungeon role checks, dungeon finder "Enter", ready checks, premade group invites,
  wargames and pet battles. Tap the buttons or use A / B. With no role ticked, your spec's role is ticked for you.
- **Leaving a battleground:** the end-of-match results show Leave Battle / Requeue on the bottom screen, and the pause wheel (Start)
  has Leave Battle on its third page while you are in a battleground (pick it twice).
- **X takes flags and loots corpses in a fight:** with something to interact with in front of you, X interacts instead of casting
  your In-combat X spell.
- **No "WowCompanion has been blocked" on every button press in battlegrounds:** a range check the game forbids in combat is no
  longer made in a fight.
- **No "large number of errors" warning in the middle of a fight:** that warning (its first button disables all add-ons) no longer
  pops up; Lua errors are kept in the add-on's save file for bug reports instead. Several errors in dungeons and battlegrounds fixed.
- **The Map room takes the controller again** (Start wheel → Map): it asks by keys instead of a click that often got lost on the
  stream, so the map scrolls with the stick and by touch.
- Smoother play: no 45 ms hitch every 5 seconds (the settings save runs every 30 s and never in a fight).

### Known issues in this release
- Chat commands typed in the app's chat (`/reload`, ...) aren't sent: use the game's own chat for those.
- A few actions still go as clicks: opening your bags, moving items between bags, picking a spell from the spellbook.
- *In fights: Top screen* can put the moved buttons in the wrong layout.
- Live typing works in the auction house only (letters, digits and spaces; no å, ä or ö yet).
- No dungeon map inside the Stockades (being looked at).

## 2026-11-23 (late): linux-v1.0.38.4, add-on set 439 (beta 4, tested)

On top of linux-v1.0.38.3. Tested on the Thor 2026-11-23: the remote's buttons, selecting a result row, a buy and a sale through it, the keyboard.

- **The auction house remote on the bottom screen:** the game's own buttons that are shown now (Buy / Sell / Auctions, Search,
  Filter, Favorites, Back, Buy now, Buyout, Bid, OK, Cancel, Post, Cancel auction, scroll) and the visible result rows, a finger each.
  Each is one keyboard shortcut that clicks the game's own button (no D-pad hunting, no guessing what the game aims at). Quantity,
  Price, Min / Max level and the search line put the game's cursor in that box, and the keyboard comes up only then.
- **No keys or clicks into the wrong window:** the PC helper tells the Thor which window is in front; while it is not WoW (e.g.
  Battle.net, whose Play button once got our Enter and started a second WoW), the app holds its keys and clicks back and asks for
  WoW to be brought to the front.
- "Bought lately" lists a stackable buy once, with its count.

## 2026-11-23 (evening): linux-v1.0.38.3, add-on set 433 (bugfix)

- **Buying in the auction house works again:** the confirm (OK) did nothing. The add-ons no longer listen in on the game's own buy
  calls (that is what stopped them on WoW Forever); what you bought is read when the game says the purchase went through.
- Known: a listing you post shows under "Your auctions" on the bottom screen the next time you open the auction house.

## 2026-11-23 (afternoon): linux-v1.0.38.2, add-on set 431 (beta 3, tested)

On top of linux-v1.0.38.1. Tested on the Thor 2026-11-23.

- **Live typing in the auction house:** put the game's search box in focus with the controller, and the bottom screen's keyboard
  types straight into it, letter by letter, as real keys (letters, digits and spaces). **Done** is the game's own Enter, so the
  search runs by itself. The game's controller cannot reach the Filter's level range boxes, so the bottom screen shows **Min level** /
  **Max level** while the Filter is open: a finger puts the game's cursor in that box (one key), and the game's own Tab switches
  between them. Without a game text box in focus the keyboard sends nothing (the old typed rows pressed many keys per word).
- **Fewer clicks after a /reload:** the keyboard link with the add-ons is checked again by keys, not by up to four clicks, and the
  stream's tap calibration tries once (2 clicks) instead of three times.

## 2026-11-23: linux-v1.0.38.1, DS Forever 1.0.38, add-on set 426 (the beta.2 line + upstream, tested)

Tested on the Thor 2026-11-23: login and the key handshake, the top screen's restore, quests, a fight, the auction house, Edit Home,
the Controller room and the tap-to-cast bar.

- **Everything new in DS Forever 1.0.38** ([its notes](https://github.com/Jreese702/DS-Forever/releases/tag/v1.0.38)): edit Home like a
  phone's home screen, *In fights: Top screen*, the rebuilt Controller room with your own macros and tap-to-cast slots for fights and
  Party mode, Spell rank badges, voice typing language, lighter memory use and its fixes. The loading-screen wait this edition sent
  upstream (PR #567) comes back in upstream's improved form.
- **The auction house is the game's own window** on the top screen, worked with WoW Forever's own controller navigation; the app's
  auction-house screen is gone. The bottom screen is its keyboard: type the search there and press Done (the words go into the
  game's search box; press the game's Search with the controller), and see your auctions and what you bought lately (read only).
- **Far fewer automated clicks** (keyboard shortcuts instead):
  - the Controller room opens by keys (was 8 clicks); picking an item, mount, command or macro for the tap-to-cast bar is keys;
  - **pressing a tap-to-cast slot is a key** that casts the slot's spell / item / macro itself (its clicks missed now and then);
  - switching rooms closes the game's window by keys (was up to three clicks per switch);
  - typing (the auction-house search, the app's chat) is the row's keys once, then one key per letter; the Auras pick and the
    Talents rows go as keys too.
- **"Box under the dot" is now called "Ranged tooltips"** (*Settings > Top screen > Tooltips*; `/wcbox` still switches it). It takes
  over the game's leftover tooltip of another unit.
- **Less work per update inside the game:** log lines up to 3600 characters (~17 log writes per push instead of ~118), worn gear and
  the bags' part of an update collected / encoded only when they change, unit events only for the units the add-ons use.

## Known issues (main = the stable branch; bigger changes are tested on the `beta` branch first)

- A few actions still go as mouse clicks: opening the game's bags when you enter Bags (the backpack button reads the shortcut's
  Ctrl+Shift as a modifier), moving items between bags and Clean Up, picking a spell from the spellbook for a button, and two
  calibration taps at login. The aim is as few automated inputs as possible.
- *In fights: Top screen* (new in 1.0.38): the buttons that move to the top screen can get the wrong layout.
- The tap-to-cast bar by keys is tested out of combat; in a fight it is built to work the same way (as bag items do), not yet played.
- In the first seconds of a session, before the app's keyboard link with the add-ons is up, a few setting taps still go as clicks
  (the Controller room's settings wait for the link since 1.0.49.1).
- Chat (1.0.44.2): characters that need AltGr on the PC's layout (`@ { } [ ] $ € ~`) are not typed yet (Send names them); a whisper
  to a name with letters like Ë can't be started from the app's chat. The auction house search still types letters, digits and
  spaces only.
- An item's buyout / bid / cancel and soulbound equips are confirmed with the controller's own A (the app's press on those pop-ups
  got the game's "blocked" pop-up); the root cause in the app's key path is not found yet. A commodity's Buy Now is tapped on the
  Thor (1.0.49.1: the controller never reaches that dialog).
- A listing you post shows under "Your auctions" on the bottom screen the next time you open the auction house.
- The quest turn-in "?" can be missing on Home's small map while the big map shows it (seen once, not looked into yet).
- Rarely "nothing received from the game" for a moment; it recovers by itself.
- The tooltip for an enemy under the dot cannot be forced on (WoW Forever owns those settings). If the game keeps its own tooltip
  up too long, set `/console SoftTargetTooltipDurationMs 2000` and `/console SoftTargetTooltipLocked 0` (older editions raised them).
- No dungeon map inside the Stockades (seen 2026-11-24); upstream 1.0.49's dungeon maps may cover it, not checked there yet.
- In a battleground, X on flags / corpses in a fight and the pause wheel's Leave Battle are built and tested off-device, not played yet.

## 2026-11-21: linux-v1.0.37.4, add-on set 417 (the beta.1 line, tested)

- **Bag items by keyboard shortcuts in fights too** (potions from the bags): every shortcut now goes through a secure button set up
  out of combat, which picks the bag slot itself at the press, so nothing needs to be rebound while the fight's lockdown holds.
- **A bag slot picked by touch is one keyboard shortcut** (was three mouse clicks about 0.4 s apart, which also showed as clicks
  in the game): fewer automated inputs, and the cursor is there at once.
- **Less stutter.** A fight's start measured ~32 + ~20 ms (was ~70 + 65), its end ~59 ms (was 104):
  - the full document is built from its parts (the layout was encoded three times per update), and reuses the bags' own last
    document instead of reading every bag slot again (~14-24 ms per update);
  - at a fight's start PadMap's document (sent twice) and the Hub's (built twice) go once each, on later frames;
  - eleven documents are encoded once instead of twice; the group finder's catalogue is re-sent, not re-read, on the heartbeat;
  - the Hub's target frame no longer redraws for every cast of every unit; the box under the dot looks at the existing nameplates
    once per step; the resource bar's aura icons are only touched when they change; PadMap's binding check runs every 0.5 s.
- **Chat item links no longer stick on "Retrieving item information"**: a link whose item the game had not loaded yet is asked
  again (up to 8 times, a second apart) instead of keeping the placeholder.
- **Quicker answers:** the PC helper reads the game's log every 25 ms (was up to 200 ms after a quiet moment), and the keyboard
  shortcuts have shorter gaps between keys.
- **The Thor never downloads or updates WoW itself any more** (a game patch made it start updating its own folder).
- Fixed before release (beta.1 only): every keyboard shortcut raised a Lua error and the UI froze (WoW Forever's secure code has no
  `GetTime`).

## 2026-11-20 (evening): linux-v1.0.37.3, add-on set 415

- **Selling, buying and using bag items work again while streaming.** They went as mouse clicks, which land on the spot WoW parks
  its cursor at after controller play; they are keyboard shortcuts now (Sell = UP UP, Buy and the bags = DOWN DOWN + a selector;
  a bag cell is pressed through its own secure binding, out of combat only, as before). Needs this app and the add-on set 415.
- **Buttons came back slowly after a `/reload`:** the keyboard-shortcut handshake is now asked by keys when the app has a fresh
  document from the game, not by a click that was often lost.
- **Less stutter:** the add-ons' big updates no longer land in one frame. The 15 s heartbeat (the full document plus 18 add-ons
  re-sending their lists) cost a 140-200 ms frame; a fight's start one ~110 ms frame. That work is now spread over the following
  frames, one heavy job per frame. Measured in game: the heartbeat frame ~45 ms, a fight's start 2 x ~65 ms.
- **Typing in chat after a reload or reconnect:** the letters could land in another row of the tap pad (an old row map was used).
- Diagnostics: "hitch" documents for frames over 40 ms (events, documents, per-add-on times), "perf" documents at a fight's start.

## 2026-11-20 (afternoon): linux-v1.0.37.2

- **Fix: the HUD stayed WoW's own when you went straight into a fight after connecting.** Since 1.0.37.1 the keyboard-shortcut
  handshake is asked for only when you press a button, but a fight's buttons go straight to the game, not through the app, so
  nothing asked. Now any controller button you press asks (still never on a timer, at most every 2 s).

## 2026-11-20: DS Forever 1.0.37, add-on set 414

- **Releases with an APK:** each release now carries the signed APK, the Linux helper packed with its matching add-ons
  (`dsf-linux-helper-<version>.tar.gz`: unpack, `./install.sh`) and `SHA256SUMS`, beside the source. First one: `linux-v1.0.37.1`.

- **Merged DS Forever 1.0.37**: *Settings > General > Reset* (settings, layouts, skills or everything, each asks first), a
  *Support the Project* button (DS Forever's Ko-fi), auction house favourites and a sell grid with Post on Start, mailbox Open All,
  Abandon Pet and pet trainer fixes, confirm pop-ups that hold the controller, filter and Send glyphs that follow the controller
  layout, the Home info block (ammo at 0, bags used/total), and the cast bar's display text.
- This edition's own settings (box under the dot, soft target) go back to their defaults with *Reset settings*.
- **Add-ons you install on the Thor now reach the PC:** Settings > Add-ons' Polestar, Spoken, Manners (and QuestTrail) are installed
  into the PC's WoW by the Linux helper, from their own pinned downloads (checked), before WoW starts. A folder you installed yourself
  is left alone. Imported add-ons and QuestieDB updates still need DS Forever Desktop.
- **The power button in the pause menu closes WoW on the PC** (it saves first), as with DS Forever Desktop; it used to stay open until
  the 10-minute idle close.
- **Settings only show what works when streaming:** Frame limit / Frame generation and the Account group (they set up the Thor's own
  game) are hidden.
- **Buttons dead for up to a minute after login, a `/reload` or a stream reconnect:** the keyboard-shortcut handshake was asked for only
  when a button was pressed, at most every 10 s, by a click that is often lost; the presses meanwhile went as clicks and did nothing.
  A press now asks again after 2 s. Only your own presses ask: nothing is clicked on a timer any more, and after login the HUD
  restore waits for your first button press (then goes as a keyboard shortcut) instead of clicking after 15 s.
- **Box under the dot** reaches further: past the soft-target range it takes the nameplate right above the dot (friendly units too,
  while Friendly plates are on).
- Not in this edition: Desktop 0.2.45-0.2.46 (DS Forever Desktop is Windows-only; the Linux helper already never closes a WoW you
  started yourself).

## 2026-11-19 (late): add-on set 413

- **Box under the dot:** the game's tooltip for the enemy under the controller's aim dot, at any range the game draws it, with
  Questie's quest lines. A switch: *Settings > Top screen > Tooltips > Box under the dot* (on by default; `/wcbox` in the game's
  chat does the same). WoW Forever only reports enemies under the dot, so friendly units and NPCs get no box.
- **Loot window on the top screen** now stays WoW's own window in fights too (DS Forever moved fight loot to the bottom screen).
- **Friendly plates On** shows every friendly unit's plate, also in fights (it showed only the selected target's).
- The game's own tooltip for objects and corpses under the dot is on. WoW Forever refuses the other soft-target settings
  (`SoftTargetEnemy`, its range, `SoftTargetInteract`: "read only or secure", even from a macro), so they are left alone. The
  add-on writes two account macros, *DSF Soft On* / *DSF Soft Off*, with the tooltip settings the game does accept.

## 2026-11-19: DS Forever 1.0.36, add-on set 412

- **Merged DS Forever 1.0.36**: the power button in the pause menu, stream tap calibration (taps aimed at each row's measured centre),
  switches sent in one batch, no click loops, Polestar following the stream, the PC's WoW window matching the Thor.
- Not in this edition: Desktop's quiet clicks and its add-on and window management need DS Forever Desktop (the Linux helper does not
  offer them, so the app keeps keyboard shortcuts first and clicks on the stream otherwise). The browser-login helper
  (`wow-session-bridge.exe`) is left out with the local game's runtime.

## 2026-11-18: DS Forever 1.0.35, add-on set 411

- **Merged DS Forever 1.0.35.** It carries this edition's HUD memory and switch backoff (PRs #532 and #533) in upstream's own
  form, so the edition's copies are gone: the add-on keeps the HUD switches, layout and cast bar per character, and the app sends
  one "restore" tap at connect (a WoW started on the PC alone keeps its normal UI); each switch counts its own answers and a
  stuck one gets one retry every 30 s.
- **Pairing over a VPN:** the PC address button is replaced by upstream's **Other network** code. `dsf-bridge code` (and the
  helper's log) now show it under the 6-digit code; type both on the Thor.
- The helper closes WoW and Battle.net after 10 minutes with no Thor connected (swiping the app away left the game running).
  A WoW started on the PC alone is never closed. Setting: `DSF_IDLE_CLOSE_MIN` (0 = never).
- The **XP bar switch** works now (Thor, 2026-11-19).
- **Relog restores the HUD in one go while streaming:** no top-screen taps under a loading screen (they were lost), and the one
  restore tap waits for the keyboard shortcuts to be ready (Thor-tested 2026-11-19).
- Also from 1.0.35: crash fixes, stream settings on the bottom screen, settings sync safety, low-memory work; indoor maps build
  while the local game is closed (streaming: while the app is open and not streaming, as before).

## 2026-11-18: DS Forever 1.0.34, add-on set 410

- **Merged DS Forever 1.0.34**: Edit layout (move and save the top-screen pieces), the Buffs / XP bar / Damage meter / Cooldown
  Manager switches, Smart pet (replaces this edition's pet-follow memory), map and stream fixes from upstream.
- Edit layout and those switches work while streaming: their hidden row is pressed by keyboard shortcuts too.
- Shortcut columns no longer use punctuation keys, which never arrived on non-US keyboard layouts (friendly nameplates and the
  layout editor were affected).
- The pairing screen fits the Thor's top screen (Stream quality, PC address and Back beside the keypad).
- No "Save your Battle.net login" button: the PC signs in.
- **Stream settings** in the start screen's Menu too, before a stream (it opens the quality page and connects when it closes).
- A switch the game never answers retries every 30 s straight away once it is set aside (it got three quick taps first).
- Three of this edition's fixes were offered to DS Forever as pull requests (#532 HUD memory, #533 switch backoff, #534 PC address).
- Known: the XP bar switch does nothing yet; the Damage meter is untested.

## 2026-11-18: add-on set 407

**Fixed**
- **Buttons with a WoW window open** (vendor, quest giver): quests (pick, accept, reward), *Sell junk*, *Repair*, buy and sell now
  work every time. The app presses the add-ons' hidden buttons with keyboard shortcuts (Ctrl+Shift + two keys) instead of clicks,
  so WoW's controller cursor no longer sends them to the middle of the screen.
- **Top-screen switches** (player frame, target frame, nameplates, minimap, chat, tracker...) go as shortcuts too: no more stray
  clicks in the middle of the screen. Ctrl+Shift+PageDown is bound in the game, so those rows use other keys.
- The start screen keeps its Stream button, and the app never downloads a game client onto the device.

**New**
- **Instant relog:** the add-ons remember the HUD switches, the layout (minimap, chat, tracker) and the cast bar per character and
  put them back at login, instead of the app re-sending about 20 taps. The Start button's mode and B's pet follow are no longer
  re-told after every login either.
- **Normal game UI** (Settings > Top screen > Game windows): minimap, chat, tracker and cast bar back in one tap, for
  `/` commands or playing on the PC. Typing `/wcui reset` in the game's chat brings back the whole UI, including the frames.

**Known problems and untested parts:** see [FORK.md](FORK.md) (*Known problems*, *Untested*). In short: chat commands typed in
the app's chat aren't sent (use the game's chat with *Normal game UI* on), and the pet and party frame switches are untested.

Updating: rebuild the app (`./linux-build.sh`) and pull the repository on the PC; the helper installs the add-ons (set 407) when the
Thor connects, then `/reload` in game.
