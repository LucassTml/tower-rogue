# Twice Cursed v3: design contract

Binding of Isaac-style loop on top of the tower defense: pick a hero, **summon** a random loadout,
fight through random biomes, beat a boss that may turn into another boss, see the run graph, earn
achievements, unlock more of everything, go again.

## Flow
Main menu -> CharacterSelect -> LOADOUT (summoned cards, rerolls) -> blessing event -> acts 1..finalAct -> RunEnd (graphs) -> menu.
finalAct is 3 at first, 4 after unlock "act4", 5 after "act5" (achievement rewards).
Every act rolls a biome (`RunState.biomes`), a boss (`RunController.bossId()`) and maybe an omen.

## Rarity ladder
common, uncommon, rare, epic, legendary (weights in balance.json, shifted by luck). `boss` = boss relics only. `starter` = common for other heroes.

## Roster (ids are the contract between content, art and achievements)
**Heroes** (characters.json, sprites/heroes): warden, pyra, isolde, cog, morrow, jack, mortis, sylva, midas, nyx,
plus a twisted alternate version of each: `<id>_alt` (variantOf). Unlocked from the start: warden, pyra.
- warden Rowan (all-rounder) · pyra (fire, glass cannon) · isolde (frost/control) · cog (engineer, tech/arcane, cheap towers) · morrow (plague doctor, poison)
- jack (gambler, luck and rerolls) · mortis (necromancer, kills feed him) · sylva (huntress, ranged/crit) · midas (gold = power) · nyx (void witch, powers)

**Towers** existing: archer cannon frost brazier venom tesla mortar ballista beacon alchemist obelisk.
New: slinger, spikes, thornvine, lantern (common) · gatling, sawblade, blunderbuss, cryomortar, leech, totem (uncommon) ·
railgun, prism, stormcloud, beehive, vault (rare) · dragonhead, timespire, reaper, gravwell (epic) · sunforge, worldtree, the_eye (legendary).

**Powers**: meteor, frostnova, chainbolt, mend, manasurge, arrowrain (common) · venomcloud, overclock, goldrush, earthquake, banish (uncommon) ·
reap, hex, timestop, inferno (rare) · blackhole, aegisdome, starfall (epic) · armageddon, wish (legendary).

**Biomes** (acts.json): act 1 greenwood, hollow, cemetery · act 2 frostmarch, ruins · act 3 ashen_wastes, foundry · act 4 abyss, cathedral · act 5 heart.

**Enemies** existing: grunt runner brute shaman bat shieldbearer spiderling broodmother yeti wraith frost_drake ice_golem imp magma_brute warlock phoenix.
New: hollow: sporeling, shroomer, moth(fly), snail · cemetery: skeleton, zombie, ghoul, banshee(fly) · ruins: fishman, crab, siren, jelly(fly) ·
foundry: cogling, steam_tank, drone(fly), saboteur · abyss: void_spawn, eyeball(fly), tentacle, shade · cathedral: zealot, acolyte, gargoyle(fly), paladin ·
heart: nightmare, weeper, clot, parasite(fly).

**Bosses** (-> = may become): warlord -> warlord_wraith · mushroom_king -> rot_bloom · gravekeeper -> bone_colossus ·
frost_wyrm -> wyrm_lich · drowned_queen -> kraken · colossus -> colossus_core -> cinder_god · forge_titan -> titan_engine -> cinder_god ·
abyss_maw -> maw_unbound -> void_king · archbishop -> seraph -> void_king · heart_of_dread -> dread_twin -> dread_true -> the_author (rare).

Relics, sets, omens, events and perks: ids are chosen by the relic workstream (relics.json is the source of truth).

## Data formats
Read the record's javadoc: content/{CharacterDef,PowerDef,RelicSetDef,OmenDef,AchievementDef,ActDef,EnemyDef,TowerDef,RelicDef}.java.
Heroes, masteries, omens and sets use the relic effect vocabulary (relic/RelicEffects.java).
Boss chains: ability `{"type":"becomes","chance":0.5,"forms":[{"enemy":"x","weight":1,"hp":0.8}]}`.
`locked: true` content is unlocked by an achievement's `unlocks`, or bought with Essence when `unlockCost` > 0.

## Counters (core/Stats, used by achievements and the run report)
Keys under `max.` keep the highest value, everything else is summed.
Battle: waves.tower.<tower> (waves cleared with it standing), levels.tower.<tower>, branches.tower.<tower> (at the end), kills, kills.flying, kills.elite, kills.boss, kills.tower.<tower>, kills.power (made by a cast on the spot), kill.enemy.<enemy>,
damage.tower.<tower>, damage.type.<type>, crits, shatters, leaks, built, built.<tower>, built.tag.<tag>, sold, waves.started, waves.cleared,
waves.early, waves.flawless, battles.won, battles.won.<normal|elite|boss>, battles.lost.<kind>, battles.flawless, battles.flawless.<kind>, powers.cast,
powers.cast.<power>, boss.transformed, mana.bonus, seconds,
max.towers (standing at once), max.tag.<tag> (standing at once), max.bosskill.towers, max.bosskill.tag.<tag> (standing when a boss died),
max.cast.kills (by one cast), max.hit.
Run: gold.earned, gold.spent, max.gold, relics.gained, towers.gained, powers.gained, sets.completed, nodes.<type>, boss.act<n>,
biome.<biome> (its boss was beaten), acts.flawless (whole act without a leak), omens.curse, omens.blessing (acts beaten under one),
loadout.<rarity>, loadout.rerolls.
Lifetime only: runs, runs.<hero>, wins, wins.<hero>, wins.act<n>, defeats, streak, max.streak (wins in a row), max.floors,
max.difficulty.won, max.difficulty.won.<hero> (hardest difficulty level won, 0-3), difficulty.wins.<level>.
Other achievement scopes: `own` (state of the run now) and `meta` (profile facts), see content/AchievementDef.java.

## Sprites (src/main/resources/sprites/<folder>/<id>.png)
Horizontal strips, transparent background, 1 art px = 2 virtual px on the 1280x720 canvas (tile = 60 virtual = 30 art px). No anti-aliasing.
| folder | frame | notes |
|---|---|---|
| towers/<id> | 32x40 (frame width 32) | 2-4 idle frames; feet/base centred at the bottom. Faces the viewer, not rotated. Optional `towers/<id>_fire` 2 frames |
| enemies/<id> | 24x24 | 4 walk frames facing right (flipped for left) |
| bosses/<id> | 48x48 | 4 frames facing right (enemy id) |
| heroes/<id> | 32x32 | 4 idle frames; `heroes/<id>_portrait` 64x64, 1 frame |
| powers/<id>, relics/<id> | 24x24 | 1 frame icon |
| projectiles/<tower id> | 12x12 | 1-2 frames, pointing right |
| tiles/<biome>_ground, _path | 30x30 | strip of 4+ seamless variants |
| tiles/<biome>_props | 30x30 | strip of 6+ obstacles / decorations (transparent) |
| tiles/<biome>_edge | 30x30 | 12 transparent overlays for PATH cells where the path meets ground. Frames 0-3: side N, E, S, W (draw if that neighbour is not path; off-map counts as path). 4-7: inner corner NE, SE, SW, NW (both adjacent sides are path, the diagonal is not). 8-11: outer corner NE, SE, SW, NW (both adjacent sides are ground), drawn last |
| tiles/castle, tiles/portal, tiles/rune | 48x48, 48x48, 30x30 | animated strips |
| ui/<name> | any | icons, node icons, panel 9-slices |

Style: The Binding of Isaac mood in pixel art. Cute-gross, big heads, big dark glossy eyes, stubby bodies, slightly grim humour, chunky
readable silhouettes. Richer than Kenney's Tiny Town/Tiny Dungeon: 4-5 tone hue-shifted ramps, dark warm outline (#1b1018), light from
the top-left, rim shadow bottom-right, small texture details. Muted, earthy backgrounds so units pop. Everything uses tools/art/pixelkit.py.

## Tools
`./build.sh <outdir>` · `java -jar <outdir>/TwiceCursed.jar --verify-determinism | --check-progression | --balance-report n | --simulate-runs n <hero|all> [unlock-all] | --screenshot <screen> out.png [seconds] [act] [mx] [my]`

# v3.2 contract

## Battle rules
- At most **2 towers of the same type** standing at once (`Battle.MAX_PER_TYPE`, placement reason "Only 2 of each tower"). Selling one frees the slot. The build panel shows the count (1/2, 2/2).
- A **boss that reaches the castle ends the run** instantly. Wards, shields and "no more than N damage" effects never stop it; only effects that explicitly survive a fatal leak do, once each.
- More waves in every battle, and a harder game overall. The "Next:" wave preview is gone from the battle screen.
- New explosive damage marker: `Hit.explosive` (splash shells, blasts, corpse and relic explosions, meteors, mines).

## New enemies (sprites/enemies/<id>, 24x24, 4 frames)
Carriers release what is inside them when they die: nest_big -> nest_mid -> nest_small (nesting dolls), war_wagon (goblins), coffin (undead), bloat_toad (ruins creatures),
hive_golem (flyers), void_womb (void creatures).
Warded enemies can only be hurt one way; everything else shows "IMMUNE": rubble_knight (explosions only), wax_widow (fire only), glass_knight (frost, or any hit while frozen),
hollow_saint (arcane only), rust_idol (poison only). A battle only sends wards that the player's blueprints or powers can answer. The weakness is drawn above their health bar and stated in the tooltip.

## Tower mastery and skins
Each tower type earns XP from being used (profile-wide, never lost). Levels unlock 3 skins per tower, purely cosmetic:
`sprites/skins/<tower>_1|_2|_3.png` (32x40 frames, same strip layout as towers/<tower>) and `<tower>_1_fire.png` etc. for towers that have a fire strip. `_3` is the gold prestige skin.
`data/skins.json`: `[ { "tower": "archer", "skins": [ { "name": "..." }, { "name": "..." }, { "name": "..." } ] } ]`.

## Text
All player-facing text is English in code/data, plus one `English = Português` line in src/main/resources/lang/pt.txt (# = any number, {} = any text). Append your lines at the end with `>>`.

# v3.3 contract

## Dev mode
Settings has a "Developer" row; the password is checked against a SHA-256 hash (never store the plain text). Once unlocked it stays unlocked (settings.json `dev`). F1 or a side tab opens the dev panel anywhere: give gold, mana, HP, Essence, any tower/relic/power, unlock or lock everything, grant achievements, see every future wave of the battle, spawn any enemy, win or lose the battle, jump to any act, path or node, and an RNG lab (roll loot, loadouts, gambles and wave plans thousands of times and show the distribution against the expected odds). Dev actions never break determinism of the simulation they act on (they go through BattleCommand or RunController like player actions). Runs touched by dev mode are marked "dev" in the history.

## Tweaking
Every gameplay number lives in data files: towers.json, enemies.json, balance.json (plus new sections there for constants that were in code: per-type limit, obstacle density and clearing cost, flight path wobble, XP curve, ward and carrier odds, path unlock counts...). docs/TWEAKING.md explains where each number lives. The dev panel has "Reload data" to apply edits without restarting (validation errors are shown, the old data is kept).

## Battlefield
More obstacles than now, never blocking fair play. Obstacles can be cleared with mana (cost rises per act and per cleared rock in the battle); clearing makes the tile buildable. BattleCommand.ClearObstacle(x, y). Flying enemies fly a smooth wavering route to the castle (seeded per enemy), not a straight line.

## New towers (sprites/towers/<id> 32x40 + _fire, projectiles/<id>)
bellringer (Bell Tower: ring stuns in a radius), catapult (very long range explosive boulders, ground only), scarecrow (pulls flyers down so ground towers can hit them, slows), owl_nest (huge range sniper, prefers flyers), tar_pit (spills tar onto the road nearby; fire ignites it), mirror (Mirror Shrine: adjacent towers' shots split), mine_cart (cart rolls back along the road hitting everything, explosive), piggy_bank (stores mana, gold at the end of the battle), snowman (freezes enemies that stay in its cold too long), hydra (grows a head every wave), necro_totem (raises killed enemies as allied skeletons that walk back along the road and fight), storm_rod (lightning fence between two rods), clay_forge (sends clay golems that block the road until broken), acid_geyser (eruptions that strip armour), black_cat (luck: crits and odd effects), wishing_well (gold and a gamble each wave), bone_organ (every 4th note hits everything in range), tentacle_pit (grabs and drags enemies back), moon_altar (day/night cycle buffs), dragon_egg (hatches after some waves into a circling dragon). Several are locked behind achievements and then join the loot pool.

## World and paths (Isaac-style)
New biomes: mire (act 2), carnival (act 3), spire (act 5, heaven path), pit (act 5, hell path), margin (act 6, true path). heart stays act 5 as the lore path. New enemies and bosses for them (ids chosen by the world workstream, see enemies.json after marker `world`).
Progression ladder: win once -> act 4. Beat the act 4 boss 3 times -> at the end of act 4 a Crossroads screen offers the Ascent (spire, heaven ending) and the Descent (pit, hell ending). Reach both endings -> a third door, the Bleeding Door, leads to the heart (lore ending). After the lore ending, key halves can be found (one from the rare "Gatekeeper" elite, one from the "Locked Door" event); holding both after an act 5 boss opens the Margin (act 6) for the true ending. Each ending has its own screen, achievements and unlocks (heroes, towers, items). The run's route is part of RunState and the save.

## New heroes
bram (bell-ringer monk), vex (goblin alchemist), tilda (clockwork girl), ash (fallen angel, unlocked by an ending), each with a twisted `_alt`.

## Hidden achievements
Some achievements are hidden: shown as ??? with a hint line ("hint" field). Dev mode shows the full text and a button to grant them.

## Item gained
Relics and powers gained outside the reward screen (events, treasure, shops) play a short Isaac-style pickup moment: the hero lifts the item, its sprite, name and description.

# alpha 3.2 update 2 contract (December 2026)

Work is split by area; each area owns its files and only makes small additive edits elsewhere (re-read before editing).

## A. Profiles and progression (chat "Profiles, difficulty and unlocks")
Owns: save/*, meta/*, update/SaveBackup.java, ui/App.java, ui/Settings.java, ui/screens/{MainMenuScreen,SanctumScreen,CollectionScreen,AchievementsScreen,SettingsOverlay}.java, new screens for history and dev profiles, data/{perks,achievements,balance(ascension and difficulty sections only)}.json, docs/COMO_DESBLOQUEAR.md.
- 3 profile slots, chosen at the top of the main menu; each slot has its own profile and run; settings stay shared. Existing saves become slot 1. Import save imports into the current slot. Dev mode may create more slots and has a screen to create a customised profile (unlocks, Essence, wins, mastery) or start from zero.
- Ascension is removed. Four difficulty levels, unlocked one by one (start with the first; the area decides the unlock points). After many wins a 5x battle speed unlocks.
- Towers can no longer be bought with Essence in the Sanctum; every locked tower is unlocked by an achievement. The Sanctum gets better options and amounts.
- Collection shows how each thing was unlocked (also on twisted heroes). A match history page shows stats of past runs.
- docs/GUIA.md (pt-BR, generated by tools/docs/guia.py; replaced GAME_GUIDE.md and COMO_DESBLOQUEAR.md): how to unlock everything (items, heroes, twisted forms, areas, paths, endings), plus items, sets and synergies explained.

## B. Gambling and events (chat "Gambling and events")
Owns: run/{EventEngine,GambleRoll}.java, data/events.json, ui/screens/{EventScreen,GambleShow,GambleAct}.java and new minigame files, tools/art/gamble*.py, sprites/gamble/.
- Blackjack as a random gamble event, plus other games of chance (roulette, dice and more), animated, seeded and save-safe like the existing gambles.
- Event result texts show the relic or power obtained (name and icon).

## C. Art, music and screens (chat "Art, music and screens")
Owns: audio/*, ui/GameApp.java, ui/screens/{CharacterSelectScreen,RewardScreen,RunMapScreen,ShopScreen,RestScreen,LoadoutScreen}.java, tools/art/* except gamble*, sprites/* except gamble/, README.md, packaging/*.
- Hero select: the right-hand art becomes a variation in the same pixel-art style as the main left one. Fix the crash when clicking twisted Bram.
- More music, with different tracks for different parts of the game.
- Window and taskbar icon is the game's castle icon, as on the exe.
- Catapult sprite: face no longer cut off.
- Reward screen: other cards stay clickable; the last one clicked is the choice until confirmed.
- During a run the menu can open the map and the Collection (read only).
- README for players: features and how to get the game, no Java instructions.

## D. Battle and balance (subagent)
Owns: battle/*, relic/*, rules/*, tools/*, ui/debug/*, run/DevTools.java, ui/screens/{BattleScreen,BuildPanel,Battlefield,BattleFx,BossMoments,PowerBar}.java, data/{towers,enemies,acts,relics,powers,affixes,characters,synergies}.json, data/balance.json (except ascension/difficulty).
- A boss that reaches the castle stays there and keeps damaging it until it dies or the castle falls.
- Side alert listing enemies that got through because nothing could hurt them (e.g. explosion-only); hover shows the enemy's traits.
- Calling a wave early is removed.
- Less mana from kills late in a run, less gold overall, higher prices. Nerf Cloning Vat, Sunforge, Used Bandage. Piggy bank shows what it holds.
- A hamster boss variant.
- Dev mode: given towers usable immediately in the current battle, battle speed set in dev persists across battles, more inspect and edit tools.
