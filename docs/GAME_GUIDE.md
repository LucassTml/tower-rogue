# Twice Cursed: the complete game guide

Everything the game contains and how it all works, from the one-minute idea to the full item lists. It describes **version 3**, and section 29 adds **alpha 3.2**, checked against the code and data files on 16 December 2026. Screenshots come from the game itself; many use a fully unlocked demo profile, so your own screens will show less.

![Title screen](guide/menu.png)

> **Update (alpha 3.2, December 2026):** Ascension was replaced by four difficulty levels (Normal, Hard, Cursed, Damned), unlocked by winning on the level before. A boss that reaches the castle now lays siege to it instead of ending the run. Towers are unlocked only by achievements. See `docs/COMO_DESBLOQUEAR.md` for the current unlock list.

## Contents

**Understand the game**
1. [The game in one minute](#1-the-game-in-one-minute)
2. [The core mechanic: three loops, three currencies](#2-the-core-mechanic-three-loops-three-currencies)
3. [A run from start to finish](#3-a-run-from-start-to-finish)
4. [Battle](#4-battle)
5. [Damage and status effects](#5-damage-and-status-effects)
6. [How a build gets strong](#6-how-a-build-gets-strong)
7. [The map and its stops](#7-the-map-and-its-stops)
8. [Enemies, elites and bosses](#8-enemies-elites-and-bosses)
9. [Progress between runs](#9-progress-between-runs)
10. [Strategy tips](#10-strategy-tips)
11. [Controls and settings](#11-controls-and-settings)

**Look things up**

12. [Heroes](#12-heroes) · 13. [Towers](#13-towers) · 14. [Powers](#14-powers) · 15. [Relics](#15-relics) · 16. [Relic sets](#16-relic-sets) · 17. [Synergies](#17-synergies) · 18. [Omens](#18-omens) · 19. [Events](#19-events) · 20. [Areas](#20-areas) · 21. [Enemy list](#21-enemy-list) · 22. [Boss list](#22-boss-list) · 23. [Elite affixes](#23-elite-affixes) · 24. [Ascension levels](#24-ascension-levels) · 25. [Perks](#25-perks) · 26. [Achievements](#26-achievements)

**The project**

27. [How it is built](#27-how-it-is-built) · 28. [Name ideas](#28-name-ideas) · 29. [New in alpha 3.2](#29-new-in-alpha-32)

---

## 1. The game in one minute

Twice Cursed is a **tower defense** played as a **roguelike**.

- **Tower defense:** enemies walk a road to your castle. You build towers beside the road, and the towers fight on their own.
- **Roguelike:** you play one *run* at a time. Roads, rewards, shops and bosses are different each run. If your castle falls, the run is over.

In a normal tower defense you always have the same towers. Here you **collect your towers as you go**, along with relics that change the rules, so every run becomes a different machine. The inspirations are *Slay the Spire* (branching map, pick one of three rewards) and *The Binding of Isaac* (strange items that combine, bosses with surprises, dark humour).

| | |
|---|---|
| Heroes | 20 (10, plus a twisted version of each) |
| Towers | 33, each with 2 final forms |
| Active powers | 20 |
| Relics | 114, in addition to 13 set bonuses |
| Tower synergies | 15 |
| Areas | 10, across up to 5 acts |
| Enemies | 44 normal enemies and 24 bosses |
| Events / omens / elite affixes | 31 / 19 / 14 |
| Achievements | 110 |
| Ascension (difficulty) levels | 15 |

### Words you need

| Word | Meaning |
|---|---|
| **Run** | One full attempt, from choosing a hero to winning or dying |
| **Act** | A chapter of a run: 7 stops on a map, then a boss |
| **Blueprint** | The right to build a type of tower. Owning it lets you build as many as you can pay for, in every battle |
| **Leak** | An enemy reaching your castle |
| **Relic** | A passive item that lasts for the whole run |
| **Power** | A spell you cast yourself in battle |
| **Omen** | A curse or blessing that covers a whole act |
| **Essence** | Permanent currency, kept when a run ends |

---

## 2. The core mechanic: three loops, three currencies

This is the most important idea in the game. There are three loops, one inside the other, and each has its own currency.

```mermaid
flowchart TD
    subgraph META["FOREVER: your profile · currency: Essence"]
        subgraph RUN["ONE RUN: about 24 stops · currencies: gold and HP"]
            subgraph BATTLE["ONE BATTLE: 4 to 7 waves · currency: mana"]
                A[Build and upgrade towers] --> B[Kill enemies] --> C[Earn mana] --> A
            end
            BATTLE --> D[Choose blueprints, relics, powers]
            D --> E[Choose the next stop] --> BATTLE
        end
        RUN --> F[Earn Essence and achievements]
        F --> G[Unlock heroes, towers, relics, acts] --> RUN
    end
```

| Loop | Question you answer | Currency | When it resets |
|---|---|---|---|
| **Battle** | Where do I build, and what do I upgrade now? | **Mana** | Every battle |
| **Run** | What kind of machine am I assembling? Which risks do I take? | **Gold** and **HP** | When the run ends |
| **Profile** | What do I unlock next? | **Essence** | Never |

Two rules connect the loops and create the tension:

1. **Towers disappear after every battle, but blueprints stay.** You rebuild on a new map each time. What grows is your *list of options*, not your base.
2. **HP does not come back after a battle.** A sloppy win in battle 3 can kill you in battle 9. Every leak is a permanent cost, so "winning" is not enough; you want to win cleanly.

---

## 3. A run from start to finish

### Step 1: choose a hero

![Hero selection](guide/heroes.png)

Your hero sets your max HP, starting gold, starting blueprints and a special rule. The hero does not walk around in battle. On the right is the **Mastery** track, five permanent upgrades bought with Essence. At the bottom you choose the **Ascension** (difficulty) and can type a **seed**; any text works.

Every hero has a **twisted version** with harsher, stranger rules:

![Twisted Rowan](guide/twisted.png)

### Step 2: the Summoning

![The Summoning](guide/loadout.png)

The game deals you five random cards: **3 towers, 1 relic and 1 power**. You keep all five. You start with **2 rerolls** (more from some heroes and perks), and each one replaces a single card.

| Common | Uncommon | Rare | Epic | Legendary |
|---|---|---|---|---|
| 58% | 28% | 11% | 2.6% | 0.4% |

These are the base odds. **Luck** improves them: each point makes uncommon 12% likelier, rare 24%, epic 36% and legendary 48%, relative to the other weights. Luck also applies to drafts, relics and shops.

### Step 3: the Wayshrine

![The Wayshrine](guide/event.png)

Choose one gift: 100 gold, +8 max HP, one blueprint upgrade, or a random common relic.

### Step 4: travel, fight, choose, repeat

```mermaid
flowchart LR
    H[Hero] --> S[Summoning] --> W[Wayshrine] --> M[Act map]
    M --> N{Choose a stop}
    N -->|Combat or Elite| B[Battle] --> R[Rewards] --> M
    N -->|Unknown| E[Event] --> M
    N -->|Merchant| SH[Shop] --> M
    N -->|Campfire| C[Heal or forge] --> M
    N -->|Treasure| T[Gold and relic] --> M
    N -->|Top of the map| BO[Boss]
    BO -->|won, more acts| M
    BO -->|won, last act| V[Victory]
    B -->|HP reaches 0| D[Defeat]
    BO -->|HP reaches 0| D
```

A run has **3 acts** at first, which is 24 stops. Act 4 opens after 2 wins. Act 5 opens after 7 wins plus beating the act 4 boss twice. Moving to a new act heals **half of your missing HP**.

### Step 5: the end

![Run summary](guide/victory.png)

Win or lose, you get a graph of HP, gold, damage and kills across the run, your final build, new achievements, and Essence. *(The numbers in this picture are sample data.)*

---

## 4. Battle

### Reading the screen

![A battle with a tower selected](guide/select.png)

| Where | What |
|---|---|
| Top left | HP (heart), gold, the act, and the omen icon if there is one |
| Top right | Your relics; hover to read them |
| Left edge of the map | The purple **portal** where enemies appear |
| Castle | What you are defending |
| Blue glowing tiles | **Runes**: a tower built there gets +20% range and +15% damage |
| Dashed circle | Range of the selected tower |
| Labels under the map | Active **synergies** |
| "Next:" row | Exactly what the next wave contains |
| Right panel | Mana, wave counter, speed, powers, blueprints, selected tower |

### Flow of a battle

1. The map appears and **nothing moves until you start wave 1**. Plan freely. Selling refunds **100%** until then.
2. Press **Space** to start a wave.
3. Spend the mana you earn on more towers and upgrades, even while paused.
4. The next wave starts only once the current one is beaten (waves cannot be called early).
5. Survive every wave to win. Reach 0 HP and the run ends.

Normal fights have 4 to 6 waves, elites 5 or 6, bosses 6 or 7, depending on the act.

### Mana

| Source | Amount |
|---|---|
| Start of battle | 160 in act 1, 230, 340, 580, then 800 in act 5 |
| Kills | Each enemy's own value × the act's multiplier (×0.98 in act 3, ×0.96 in act 4, ×0.94 in act 5); elites pay double. While you hold more than 350 × the act's multiplier in mana, kills pay less (down to 25%), and after 140 kills in one battle too (down to 60%) |
| Clearing wave *n* | (26 + 6 × (n − 1)) × the act's multiplier |
| Economy towers | Alchemist Lab and Cursed Vault |

Act multipliers are ×1, ×1.6, ×2.2, ×2.8 and ×3.4. Selling after wave 1 starts returns **70%** of everything invested in that tower.

### Towers: build, upgrade, specialise

Every tower follows the same path inside a battle:

```mermaid
flowchart LR
    A["Level 1<br/>build cost"] --> B["Level 2<br/>more stats"] --> C["Level 3<br/>more stats"]
    C --> D["Final form A"]
    C --> E["Final form B"]
```

The final forms are permanent for that tower and exclude each other. An Arrow Tower becomes either a **Longbow** (long range, big crits) or a **Volley** (three targets at once). Two Arrow Towers can choose differently.

### Aiming

Each attacking tower has a target priority you can change with **T**: *First* (nearest the castle), *Last*, *Strongest*, *Weakest*, *Closest* (to the tower).

### Ways towers attack

| Type | What it does |
|---|---|
| **Projectile** | Fires shots. Most follow the target; mortars aim where the enemy *will be* |
| **Chain** | Instant lightning; each jump deals 15% less |
| **Pulse** | Hits everything in range at once |
| **Beam** | Stays on one target and grows stronger the longer it holds |
| **Cone** | Hits everything in front of the tower |
| **Line** | Pierces everything in a straight line |
| **Field** | Constantly affects everything in range |
| **Trap** | Places spikes on the road; they stock up between waves |
| **Saw** | A blade that flies out and comes back |
| **Swarm** | Bees that chase enemies across the map |
| **Cloud** | A storm that drifts after enemies |
| **Vortex** | Drags groups into one spot |
| **Support** | Does not attack; strengthens towers nearby |
| **Generator** | Does not attack; makes mana during waves |

### Roads

![Four of the areas](guide/biomes.png)

The battlefield is a 15 × 10 grid, generated for each battle. There are seven road shapes:

| Shape | Character |
|---|---|
| Winding | A normal, twisting road |
| Snake | Long sweeps: lots of time, little space |
| Straight | Short and dangerous, with 2 extra runes |
| Spiral | Curls inward; the castle sits in the middle |
| Knot | Crosses itself; the crossing is the best spot |
| Merge | A second portal whose road joins the first |
| Crossroads | A second road that cuts across the first before joining |

Two-portal maps start in act 2 (45% of battles there, 60% from act 3). Enemy HP is adjusted slightly (−14% to +8%) so short roads are not unfair.

![A busy act 4 battle with two portals](guide/battle4.png)

### Flying enemies

Flyers **ignore the road** and go straight from the portal to the castle. Only towers marked *"Can hit flying enemies"* can touch them. A build without anti-air will lose HP no matter how strong it is.

### Powers

Powers are spells on **Q W E R**. You normally have **2 slots**. They cost no mana; they have cooldowns of 30 to 110 seconds that **only recharge while a wave is running**, so waiting between waves gains nothing.

> **Careful:** taking a new power when your slots are full silently replaces your **oldest** one.

### Leaks and losing

- A leaking enemy costs HP equal to its damage (1 to 4 for normal enemies, +1 if elite) and disappears.
- A **boss** that leaks deals 10 to 16 damage and then **walks the road again** with the HP it has left. Bosses wear you down rather than ending the run in one mistake.

---

## 5. Damage and status effects

### The five damage types

| Type | Reduced by | Good for |
|---|---|---|
| **Physical** | **Armor**: a flat amount taken off every hit | Big single hits, shattering frozen enemies |
| **Fire** | Resistance (%) | Groups, ice enemies, the undead |
| **Frost** | Resistance (%) | Control |
| **Arcane** | Resistance (%) | Armored and ghostly enemies |
| **Poison** | Resistance (%) | High-HP, armored, regenerating enemies |

**Why armor matters.** Armor is a fixed number. Against 6 armor, a 45-damage Ballista bolt still does 39, but an 8-damage arrow does only 2. At least 25% of a physical hit always gets through. So use *large hits, armor pierce, Shred or another damage type* against armored enemies.

### Status effects

| Status | Effect | Stacking |
|---|---|---|
| **Slow** | Moves slower | Strongest counts, 80% maximum |
| **Freeze** (stun) | Cannot move | Followed by 1 second of immunity, so nothing can be frozen forever |
| **Burn** | Fire damage over time | Up to 5 stacks |
| **Poison** | Poison damage over time, ignores armor, stops regeneration | Up to 10 stacks |
| **Shred** | Removes armor | Up to 5 stacks |
| **Vulnerable** | Takes more damage from everything | Strongest counts |

### Shatter

A direct **physical hit on a frozen enemy deals double damage** and breaks the ice. It is the main combo in the game: freeze with frost, then hit with a Cannon, Ballista or Railgun.

### What happens on each hit

```mermaid
flowchart LR
    A[Tower damage<br/>and crit] --> B[Relic and hero<br/>bonuses] --> C{Frozen and<br/>physical?}
    C -->|yes| D[×2 Shatter]
    C -->|no| E[Armor, if physical]
    D --> E --> F[Resistance] --> G[Vulnerable] --> H[Shield] --> I[HP]
```

### How bonuses add up

Percent bonuses to a tower's stats **add together** instead of multiplying:

`final = (base + flat bonuses) × (1 + sum of all %) × rare multipliers`

Example: an Arrow Tower at level 2 has 8 + 4 damage. With a Mk II blueprint (+25%), Whetstone (+15%) and Iron Discipline (+10%) it deals 12 × 1.5 = **18**.

The practical lesson is that the fifth +20% damage is worth less than the first. Mixing damage with attack speed, crit, Vulnerable and Shatter multiplies better, because those are separate steps.

---

## 6. How a build gets strong

| Layer | Lasts | Where it comes from |
|---|---|---|
| Tower level and final form | One battle | Mana |
| Synergies | While the towers stand | Building several towers with the same tag |
| Blueprint tier (Mk II, Mk III) | The run | Drafts, campfires, shop forge, events |
| Relics and sets | The run | Elites, treasure, shops, bosses, events |
| Powers | The run | Summoning, elites, shops, events |
| Omen | One act | Random at the start of the act |
| Hero passive and mastery | Always | The hero, Essence |

### Blueprint tiers

| Tier | Total bonus to every tower of that type |
|---|---|
| Mk I | None |
| Mk II | +25% damage, +20% effect power, +25% support aura, +25% mana income |
| Mk III | +50% damage, +40% effect power, +15% attack speed, +50% support aura, +50% mana income |

### Synergies

Each tower has one to three **tags** such as *physical*, *frost* or *tech*. Having enough towers with the same tag on the field turns on a bonus, like an auto-battler. Copies of the same tower count. **Elemental Harmony** is the exception: it wants one fire, one frost, one poison and one arcane tower, and gives *all* towers +15% damage.

### Relics and sets

Relics range from simple (*Whetstone*: physical +15%) to run-defining (*Pocket Infinity*: every kill gives +0.5% damage until the battle ends, with no limit). **Boss relics** are powerful and several have a price: *Glass Throne* gives +60% damage, but leaks hurt twice as much.

Owning **3 relics of the same set** gives a large extra bonus. The map screen shows your set progress.

### Example builds

| Build | Pieces | Idea |
|---|---|---|
| **Shatter** | Frost Spire (Glacier), Cannon or Ballista, Frost Nova | Freeze, then hit for double |
| **Wildfire** | Pyra, Flame Brazier, Dragon Head, Licensed Arsonist set | Burning enemies explode and ignite others |
| **Plague** | Morrow, Venom Nest, Beehive, Patient Zero set | Poison ignores armor and spreads on death |
| **Machine park** | Cog, Gatling, Spikes, Tesla, Railgun | Cheap tech towers and fast attacks |
| **Few but mighty** | Rowan the Oathbreaker, Minimalist Manifesto | Seven towers or fewer, huge bonuses |
| **Spellcaster** | Nyx, Moon Panel, Night School Wizard set | Powers do the killing, towers only help |
| **Hoarder** | Midas, Ledger That Bites, Filthy Rich set | Unspent gold becomes damage |

---

## 7. The map and its stops

![Run map](guide/map.png)

You start at the bottom and climb to the boss, which is **visible from the start** so you can prepare. You can only follow the roads, so choosing one stop closes others.

| Stop | What happens |
|---|---|
| ⚔️ **Combat** | Normal battle. 18–28 gold and a blueprint draft |
| 💀 **Elite** | Harder battle with affixed enemies. 35–45 gold, a draft, plus a **relic**; 35% chance that a power is offered as an alternative |
| ❓ **Unknown** | A story event with choices |
| 💰 **Merchant** | Shop |
| 🔥 **Campfire** | Heal 30% of max HP **or** upgrade a blueprint |
| 🧰 **Treasure** | 20–35 gold and a relic, no fight |
| 👑 **Boss** | 80–100 gold, a better draft, and 1 of 3 **boss relics** |

Fixed rules: the first stop is always combat, the last before the boss is always a campfire, elites never appear on the first two floors, and each map has at least one shop and one elite.

Each act uses one of six **map layouts**, named at the top left:

| Layout | Character |
|---|---|
| The Old Road | Balanced, with a treasure floor in the middle (most common) |
| The Narrow Pass | Few paths, more elites; some chests are replaced by elites |
| The Crossroads | Wide, with many branches |
| The Whispering Way | Full of events |
| The Warpath | Many elites, few events |
| The Trade Route | More shops |

### Rewards

![Rewards after an elite battle](guide/reward.png)

After each battle you pick **1 of 3** blueprint cards. A card is either a new tower or, sometimes, an upgrade of one you own. You can skip. If a draft has no rare or better tower, rare odds go up for the next one until you see one.

| Battle | Common | Uncommon | Rare | Epic | Legendary |
|---|---|---|---|---|---|
| Normal | 64% | 27% | 7.6% | 1.25% | 0.15% |
| Elite | 42% | 37% | 17% | 3.5% | 0.5% |
| Boss | 0% | 30% | 51% | 17% | 2% |

![Boss relics](guide/bossreward.png)

### Merchant

![Shop](guide/shop.png)

Three blueprints, three relics and one power, each within ±10% of these prices:

| | Common | Uncommon | Rare | Epic | Legendary |
|---|---|---|---|---|---|
| Blueprint | 70 | 110 | 160 | 240 | 340 |
| Relic | 120 | 165 | 230 | 310 | 420 |
| Power | 90 | 130 | 190 | 260 | 360 |

Two services, once each per visit: **Forge** (upgrade a blueprint; 60 gold, +25 each time you use it in the run) and **Healer** (50 gold, 30% of max HP).

### Campfire

![Campfire](guide/rest.png)

Heal or forge, never both. This is one of the main tests of judgement: healing keeps you alive now, forging makes every later battle easier.

### Events and omens

Events offer trades, gambles and jokes. They **never kill you**; HP loss stops at 1. Each act also has a 60% chance to start under an **omen**, a curse or blessing that lasts the whole act.

---

## 8. Enemies, elites and bosses

![All normal enemies](guide/sheet-enemies.png)

Each area has its own set of enemies built around a theme. The Foundry brings armor and shields, the Cathedral heals and protects its allies, the Abyss splits and hides.

Waves are bought with a **threat budget** that grows with each wave and floor. Strong enemies cost more, so you get a few big ones or many small ones. Enemies also gain HP with each floor, wave and act.

### Enemy tricks and answers

| Trick | Examples | Answer |
|---|---|---|
| Armor | Orc Brute, Ice Golem, Magma Brute | Big hits, poison, arcane, Shred |
| Plates that absorb a number of hits | Steam Tank, Forge Titan | Many fast small hits |
| No hit above 8% of its HP | Clot | Many fast small hits |
| Blocks from the front | Knight Crab, Fallen Paladin | Towers placed behind it, along road it has already passed |
| Gets faster over time | Cogling, Nightmare | Any slow or freeze; it loses the extra speed while affected |
| Physical barely works | Wraith, Shade | Arcane, fire, poison |
| Regenerates | Yeti, Magma Brute | Poison |
| Returns from death | Skeleton, Phoenix | Skeletons: kill while burning. Phoenix: save some damage |
| Heals or shields allies | Goblin Shaman, Acolyte, Repair Drone | Kill it first |
| Stuns or slows towers | Shroomer, Staring Eye, Saboteur, Banshee | Spread towers out |
| Steals mana | Fishman, Saboteur, Parasite | Stop it before the gate |

### Elites

Elites are normal enemies with a random **affix** such as *Plated*, *Undying* or *Thieving*. They pay double mana and deal 1 extra leak damage. From Ascension 3 they have two affixes.

### Bosses

![A boss fight](guide/boss3.png)

The boss arrives in the last wave with escorts. The marks on its health bar are **phases**: at each one it stops taking damage briefly, clears its status effects and calls help. You cannot skip a phase with one giant hit.

**Then comes the twist: a boss may turn into another boss.** When it dies there is a chance it is replaced on the spot by a new form with its own health and abilities.

```mermaid
flowchart LR
    W[Orc Warlord] -->|30%| WG[Warlord's Ghost]
    MK[Mushroom King] -->|30%| RB[Rot Bloom]
    GK[Gravekeeper] -->|30%| BC[Bone Colossus]
    FW[Frost Wyrm] -->|30%| WL[Wyrm Lich]
    DQ[Drowned Queen] -->|35%| KR[Kraken]
    AC[Ashen Colossus] -->|55%| CC[Colossus Core] -->|30%| CG[Cinder God]
    FT[Forge Titan] -->|55%| TE[Titan Engine] -->|30%| CG
    AM[Abyss Maw] -->|70%| MU[Maw Unbound] -->|35%| VK[Void King]
    AB[Archbishop] -->|70%| SE[Seraph] -->|35%| VK
    HD[Heart of Dread] -->|100%| DT[Dread Twin] -->|50%| DA["Dread, Actually"] -->|12%| TA[The Author]
```

The omen *Curse of the Encore* adds 30 points to every one of these chances; Ascension 11 and 15 add 25 each. **The Author** is the rarest secret boss: it writes enemies from every area into the fight and crosses out your towers.

![All bosses](guide/sheet-bosses.png)

---

## 9. Progress between runs

### Essence

`(2 × stops cleared + 5 × elite enemies killed + 15 × bosses killed + 35 for winning) × (1 + 10% per Ascension level)`

Losing still pays. A 3-act win with 4 elite enemies killed is worth 148 Essence at Ascension 0. Spend it in three places:

![The Sanctum](guide/sanctum.png)

- **Perks** in the Sanctum: small permanent bonuses.
- **Unlocks** in the Sanctum: adds some towers, relics and powers to the pool you can find.
- **Mastery** on the hero screen: five upgrades for each hero.

### Achievements

![Achievements](guide/achievements.png)

Achievements are the main unlock system. Besides Essence they open heroes, towers, relics, powers, areas and acts 4 and 5. You begin with **Rowan and Pyra**, and each hero's screen tells you how to unlock them. Twisted heroes each need a special win, such as winning as Nyx without casting a power.

### Ascension

Winning at your highest Ascension opens the next, up to 15. Levels are **cumulative**: level 5 includes everything from 1 to 4.

### Collection

![Collection](guide/collection.png)

An encyclopedia of the relics, sets, towers, powers, heroes and enemies you have met.

---

## 10. Strategy tips

**First runs**
1. Play Rowan. He ignores the first leak of every wave.
2. Build on **inside corners**, where a tower covers the road twice, and on runes.
3. Always own at least one good anti-air tower.
4. A few upgraded towers usually beat a crowd of level 1 towers, but check the synergy labels: the next tier may be one cheap tower away.
5. Read "Next:" before spending. It shows exactly what is coming.

**Getting better**
1. Fight elites early in an act while healthy. Relics gained early pay off the longest.
2. Look at the boss when the act starts and draft against it. Frost Wyrm flies, Forge Titan needs many small hits, Ashen Colossus has 14 armor.
3. Do not spend everything before a boss dies. Keep some mana and a power ready in case it changes form.
4. Commit to one or two tags by act 2, then take what feeds them.
5. A boss that reaches the castle stays there and hammers it every second: keep damage near the gate and something to freeze it.
6. Skipping a card is allowed, and sometimes correct for small builds.

**How hard is each hero?** The project has a bot that plays complete runs. These are its results over 20 five-act runs per hero, with everything unlocked, no mastery and Ascension 0. The sample is small and a bot is not a person, so read them as a rough guide only.

| Hero | Bot wins | Twisted version | Bot wins |
|---|---|---|---|
| Rowan | 45% | The Oathbreaker | 35% |
| Pyra | 60% | Already on Fire | **85%** |
| Isolde | 60% | The Thaw | **10%** |
| Cog | 40% | Version 9.0 | 60% |
| Morrow | 55% | Patient Zero | 20% |
| Jack | 55% | All In | 25% |
| Mortis | 65% | The Unburied | 30% |
| Sylva | 55% | The Blind Archer | 45% |
| Midas | 45% | The Repossessed | 45% |
| Nyx | 40% | The Eclipse | 70% |

The spread between *Already on Fire* and *The Thaw* suggests those two need balancing. Full bot runs lasted about 28 to 51 minutes of battle time on average, depending on the hero.

---

## 11. Controls and settings

![Help screen](guide/help.png)

| Key | Action |
|---|---|
| `1`–`9` | Choose a blueprint (`0` turns the page if you own many) |
| Click / `Shift`+click | Build / keep building |
| Right-click | Cancel |
| `Space` | Start the next wave |
| `Q` `W` `E` `R` | Powers |
| `U` / `S` / `T` | Upgrade / sell / change target |
| `P` / `F` or `Tab` | Pause / speed 1×, 2×, 3× |
| `D` | Damage numbers |
| `M` / `F11` | Mute / full screen |
| `H` / `Esc` | Help / menu |

Settings include language (English and Portuguese), music and sound volume, screen shake, particles, default speed, automatic waves and pausing when the window loses focus.

**Saving:** the game saves between screens. If you quit during a battle, that battle restarts with the same map and waves, so it cannot be rerolled.

---

# Reference

## 12. Heroes

![All heroes](guide/sheet-heroes.png)

Mastery upgrades are listed in order with their Essence cost, and all of them add up.

### Rowan, The Last Warden

Steady hands, sturdy gate. The first enemy to slip through in every wave does no damage.

- **HP** 50 · **Gold** 99
- **Towers:** Arrow Tower, Cannon, Frost Spire
- **Unlock:** available from the start
- **Mastery:**
  1. Packed early: +25 starting mana in every battle. *(25)*
  2. Scouts: tower drafts show one more card. *(50)*
  3. Foundations: the first tower of every battle is free. *(90)*
  4. Spotless: while nothing has leaked this battle, towers deal +15% damage. *(150)*
  5. Hold the line: once per battle a fatal leak leaves you at 10 HP instead. *(240)*

### Rowan, The Oathbreaker (twisted)

He keeps few friends and feeds them well. Towers cost 50% more but deal +60% damage, and another +15% while 5 or fewer stand.

- **HP** 40 · **Gold** 60
- **Towers:** Ballista, Arrow Tower
- **Unlock:** Win as Rowan with no more than 6 blueprints.
- **Mastery:**
  1. Old debts: the first tower of every battle is free. *(40)*
  2. No honour: elites and bosses take +25% damage. *(80)*
  3. Guilt: every leak enrages the towers: +25% damage for 10s. *(130)*
  4. Desertion pay: selling a tower returns all its mana. *(200)*
  5. Lone wolf: with 3 towers or fewer, +40% damage. *(300)*

### Pyra, The Ember Witch

Burns bright, breaks easily. Fire towers hit harder, burns stack higher and burning enemies blow up.

- **HP** 36 · **Gold** 90
- **Towers:** Flame Brazier, Arrow Tower
- **Powers:** Meteor
- **Unlock:** available from the start
- **Mastery:**
  1. Hot welcome: every 4th enemy walks in already burning. *(25)*
  2. Bellows: casting a power makes fire towers attack 40% faster for 8s. *(50)*
  3. Kindling: burning enemies take +20% damage from everything. *(90)*
  4. Cornered: at half HP or less, all towers deal +30% damage. *(150)*
  5. Pyromania: burning enemies have a 4% chance to call a free Meteor when they die. *(240)*

### Pyra, Already on Fire (twisted)

She loses 1 HP at the start of every wave and campfires barely help. Every missing HP gives +1% damage (max 60%). Towers attack 15% faster.

- **HP** 64 · **Gold** 70
- **Towers:** Flame Brazier, Pebble Slinger
- **Powers:** Inferno
- **Unlock:** Win as Pyra with 10 HP or less.
- **Mastery:**
  1. Cauterize: every 40 kills mend 1 HP. *(40)*
  2. Fever: at half HP or less, towers attack 20% faster. *(80)*
  3. Backdraft: every leak sets the whole road on fire. *(130)*
  4. White heat: burns stack up to 10 more times. *(200)*
  5. Phoenix: once per battle, dying brings her back at 20 HP and scorches everything. *(300)*

### Isolde, The Winter Widow

Nobody hurries near her. Enemies are 8% slower and chilled ones take +20% damage.

- **HP** 44 · **Gold** 99
- **Towers:** Frost Spire, Arrow Tower
- **Powers:** Frost Nova
- **Unlock:** Beat the boss of act 2.
- **Mastery:**
  1. Draught: every 5th enemy arrives slowed by 40% for 6s. *(25)*
  2. Shards: shattering an enemy cuts and chills everyone around it. *(50)*
  3. Cold company: chilled enemies pass the chill on when they die. *(90)*
  4. Deep winter: every 12s, three random enemies freeze solid. *(150)*
  5. Brittle: any tower hit on a frozen enemy below 25% HP breaks it to pieces (not bosses). *(240)*

### Isolde, The Thaw (twisted)

All or nothing. Chilled enemies take +75% damage, warm ones 25% less, and everyone runs 10% faster.

- **HP** 32 · **Gold** 90
- **Towers:** Frost Spire, Cannon, Cryo Mortar
- **Powers:** Frost Nova
- **Unlock:** Win as Isolde after shattering 80 enemies in the run.
- **Mastery:**
  1. Lingering cold: frost effects last 40% longer. *(40)*
  2. Meltwater: frozen kills give extra mana. *(80)*
  3. Avalanche: shattered enemies throw ice for heavy damage around them. *(130)*
  4. Cold feet: elites and bosses arrive frozen for 3s. *(200)*
  5. Absolute zero: enemies in their last quarter of road are slowed by 50%. *(300)*

### Cog, The Tinkerer

Measures twice, builds five. Towers cost 12% less and selling refunds every last mana.

- **HP** 45 · **Gold** 110
- **Towers:** Tesla Coil, Spike Layer
- **Unlock:** Have 15 towers standing at the same time.
- **Mastery:**
  1. Spare parts: every 5th tower built in a battle pays for the next one. *(25)*
  2. Break-in period: a freshly upgraded tower attacks 60% faster for 10s. *(50)*
  3. Interlocking: +3% damage for every different kind of tower standing (max 30%). *(90)*
  4. Night shift: resting also upgrades a random blueprint. *(150)*
  5. Assembly line: every second wave brings a free tower. *(240)*

### C.O.G., Version 9.0 (twisted)

Towers are 30% cheaper and 20% faster. They also jam: every 9s two of them stop for 2.5s. It does not heal at campfires, it upgrades.

- **HP** 32 · **Gold** 60
- **Towers:** Gatling Gun, Spike Layer, Pebble Slinger
- **Unlock:** Win as Cog after building 200 towers in the run.
- **Mastery:**
  1. Version 9.1: +50 starting mana. Fixed a bug where it felt joy. *(40)*
  2. Version 9.2: new towers run at double speed for their first 10s. *(80)*
  3. Version 9.3: every jam also shocks three random enemies. *(130)*
  4. Version 9.4: +1% attack speed per tower standing (max 25%). *(200)*
  5. Version 10: every wave starts with a free Overclock. *(300)*

### Morrow, The Plague Doctor

The cure is worse. Poison stacks 4 higher and jumps to the neighbours of whoever dies of it.

- **HP** 40 · **Gold** 99
- **Towers:** Venom Nest, Arrow Tower, Thornvine
- **Unlock:** Deal 40,000 poison damage in total.
- **Mastery:**
  1. House call: every 3rd enemy arrives already poisoned. *(25)*
  2. Second opinion: poisoned enemies take +15% damage from everything. *(50)*
  3. Leeches: every 25 poisoned kills heal 1 HP. *(90)*
  4. Contact tracing: a leak poisons everything still on the road. *(150)*
  5. Post mortem: poisoned corpses burst for 12% of their max HP. *(240)*

### Morrow, Patient Zero (twisted)

Everything that comes near him arrives poisoned. It has also grown used to it: enemies have +18% HP.

- **HP** 28 · **Gold** 80
- **Towers:** Venom Nest, Blunderbuss
- **Unlock:** Win as Morrow without setting foot in a shop.
- **Mastery:**
  1. Incubation: poison stacks up to 6 more times. *(40)*
  2. Super spreader: the poisoned dead infect everyone around them. *(80)*
  3. Antibodies: every battle won gives +1 max HP, for good. *(130)*
  4. Fever break: enemies below half HP take +20% damage. *(200)*
  5. Terminal: when something leaks, every other enemy below 30% HP drops dead. *(300)*

### Jack, The Card Sharp

Born lucky, raised badly. Great luck and three extra rerolls, but every shot deals anything from 55% to 160% damage.

- **HP** 40 · **Gold** 77 · **Luck** +3 · **Extra rerolls** 3
- **Towers:** Pebble Slinger, Blunderbuss
- **Unlock:** Reroll 15 loadout cards in total.
- **Mastery:**
  1. Loaded dice: gambles in events win 12% more often, and one more reroll. *(25)*
  2. Jackpot: 3% of hits deal five times the damage. *(50)*
  3. Pickpocket: kills sometimes drop mana, a patched wall or a burst of speed. *(90)*
  4. Wild card: every wave deals a new bonus: damage, speed or mana. *(150)*
  5. Up the sleeve: every 40 kills, a random power goes off for free. *(240)*

### Jack, All In (twisted)

Nine lives, all of them borrowed. Absurd luck and six extra rerolls. Shots deal 20% to 250% damage. He starts with nothing.

- **HP** 9 · **Gold** 0 · **Luck** +9 · **Extra rerolls** 6
- **Towers:** Pebble Slinger, Blunderbuss
- **Unlock:** Win as Jack without rerolling a single card.
- **Mastery:**
  1. Ante: the first leak of every battle is ignored. *(40)*
  2. Stacked deck: one more choice in every draft and relic reward. *(80)*
  3. Raise: every 3rd wave starts with a random power thrown for free. *(130)*
  4. Lucky seven: every 7th hit deals +77% damage and always crits. *(200)*
  5. Double or nothing: once per battle, a fatal leak leaves you at 7 HP. *(300)*

### Mortis, The Grave Keeper

Business is booming. Every 10 kills in a battle give +1% damage (max 35%), and every 30 kills mend 1 HP.

- **HP** 36 · **Gold** 80
- **Towers:** Leech Pod, Arrow Tower, Grave Lantern
- **Unlock:** Lose 5 runs. He was watching.
- **Mastery:**
  1. Grave goods: every 6th kill gives extra mana. *(25)*
  2. Restless souls: 8% of the dead strike two other enemies on their way out. *(50)*
  3. Last rites: burying an elite blocks the next leak and hurries every tower for 10s. *(90)*
  4. Ossuary: +8 max HP, and every won battle mends 2 HP. *(150)*
  5. Death declines: once per battle a fatal leak leaves you at 12 HP instead. *(240)*

### Mortis, The Unburied (twisted)

He has 1 HP, and death needs four tries per battle to make it stick. Every 25 kills block a leak. Kills give +1 mana.

- **HP** 1 · **Gold** 60 · **Luck** +2
- **Towers:** Leech Pod, Arrow Tower, Grave Lantern
- **Unlock:** Win as Mortis after letting 40 enemies through in the run.
- **Mastery:**
  1. Shallow grave: every battle starts with two leaks already blocked. *(40)*
  2. Grudge: every leak gives all towers +25% damage for 12s. *(80)*
  3. Bone collector: +1% damage per 8 kills in a battle (max 40%). *(130)*
  4. Cold hands: whatever touches the gate freezes everyone else for 1.5s. *(200)*
  5. Nine coffins: death needs three more tries. *(300)*

### Sylva, The Huntress

Never misses twice. Ranged towers reach further and crit 12% more often; flyers take +25% damage.

- **HP** 42 · **Gold** 90
- **Towers:** Arrow Tower, Ballista
- **Unlock:** Land 2,500 critical hits in total.
- **Mastery:**
  1. Rhythm: every 12th shot is a sure critical with +50% damage. *(25)*
  2. Weak spot: critical hits make enemies take 15% more damage for 2s. *(50)*
  3. Elbow room: with 8 towers or fewer, they deal +20% damage. *(90)*
  4. Chain of the hunt: a tower that kills attacks 8% faster for 4s (stacks 5 times). *(150)*
  5. First arrow: unhurt enemies take +50% damage. *(240)*

### Sylva, The Blind Archer (twisted)

She cannot see them, but she hears them. Normal hits deal 35% less damage. Crits are 18% likelier and hit for +150%.

- **HP** 34 · **Gold** 80
- **Towers:** Arrow Tower, Ballista, Pebble Slinger
- **Unlock:** Win as Sylva after landing 2,000 critical hits in the run.
- **Mastery:**
  1. Listening: towers reach 10% further. *(40)*
  2. Heartbeat: every 9th shot always crits. *(80)*
  3. Echo location: crits make enemies Vulnerable (+20%) for 3s. *(130)*
  4. Second sense: crits have a 10% chance to strike another enemy as well. *(200)*
  5. Perfect pitch: +12% crit chance and +100% crit damage. *(300)*

### Midas, The Gilded King

Too rich to lose. +25% gold, and every 100 gold in his pocket gives towers +3% damage (max 30%). His towers cost 8% more mana.

- **HP** 45 · **Gold** 220
- **Towers:** Cannon, Arrow Tower
- **Unlock:** Hold 650 gold at once.
- **Mastery:**
  1. Regular customer: shops are 15% cheaper. *(25)*
  2. Golden touch: elites and bosses die with 5 gold in their teeth. *(50)*
  3. Compound interest: clearing a wave pays 8% of your unspent mana (max 30). *(90)*
  4. Royal selection: relic rewards offer one more choice. *(150)*
  5. Old money: while you sit on 250 mana or more, towers deal +25% damage. *(240)*

### Midas, The Repossessed (twisted)

A fortune up front, and not a coin from battles ever again. Shops are 15% cheaper. Spend it well.

- **HP** 42 · **Gold** 650
- **Towers:** Cannon, Arrow Tower
- **Unlock:** Win as Midas without spending any gold in shops.
- **Mastery:**
  1. Hidden pocket: elites and bosses drop 12 gold after all. *(40)*
  2. Everything must go: each tower sold gives the others +5% damage for the battle (max 40%). *(80)*
  3. Creditors: relic rewards offer one more choice. *(130)*
  4. Liquidation: selling towers refunds everything, and sold towers leave a fiery crater. *(200)*
  5. Golden parachute: once per battle a fatal leak leaves you at 15 HP. *(300)*

### Nyx, The Void Witch

Prefers to do it herself. A third power slot, 25% faster and stronger powers, but towers deal 10% less damage.

- **HP** 38 · **Gold** 90
- **Towers:** Void Obelisk, Pebble Slinger
- **Powers:** Chain Bolt, Frost Nova
- **Unlock:** Cast 150 powers in total.
- **Mastery:**
  1. Feedback: every cast returns some mana. *(25)*
  2. Hunger: every 15 kills take 3s off every recharge. *(50)*
  3. Fourth circle: one more power slot. *(90)*
  4. Void mark: enemies near a cast take 25% more damage for 5s. *(150)*
  5. Echo: every 4th cast recharges all powers at once. *(240)*

### Nyx, The Eclipse (twisted)

Towers are just candles: they deal 40% less damage. Four power slots, and powers hit twice as hard and recharge in half the time.

- **HP** 32 · **Gold** 70
- **Towers:** Grave Lantern, Pebble Slinger, Void Obelisk
- **Powers:** Chain Bolt, Meteor, Arrow Rain
- **Unlock:** Win as Nyx without casting a single power.
- **Mastery:**
  1. Penumbra: casting blocks the next leak. *(40)*
  2. Corona: casting makes towers attack 35% faster for 6s. *(80)*
  3. Dark harvest: every 10 kills take 2s off every recharge. *(130)*
  4. Umbra: casts freeze the enemies they land on for 1.2s. *(200)*
  5. Totality: every 5th cast is followed by a second, random power. *(300)*

## 13. Towers

![All towers](guide/sheet-towers.png)

**DPS is not listed** because most towers hit several enemies or add effects. *Every* is seconds between attacks and *range* is in tiles. "L2 / L3" are the upgrade costs in mana, and each final form has its own cost.

### Common towers

| Tower | What it does | Attack | Hits air | Tags | L2 / L3 | Final forms (cost) | Unlock |
|---|---|---|---|---|---|---|---|
| **Arrow Tower**<br>50 mana | Fast, cheap single-target shots. Hits flying enemies. | Projectile<br>8 physical, every 0.7s, range 2.8 | Yes | physical, ranged | 45 / 70 | **Longbow** (110): +1.5 range, +40% damage, +15% crit chance.<br>**Volley** (110): Shoots 3 targets at once, +20% attack speed. | Start |
| **Cannon**<br>70 mana | Explosive shells that damage groups. Cannot hit flying enemies. | Projectile<br>14 physical, every 1.5s, range 2.4 | **No** | physical, siege | 60 / 85 | **Siege Cannon** (140): +60% damage, pierces 6 armor and shreds armor.<br>**Cluster Bombs** (140): +0.6 splash radius, +25% attack speed. | Start |
| **Frost Spire**<br>60 mana | Icy bolts that slow enemies. Physical hits on frozen enemies SHATTER for double damage. | Projectile<br>4 frost, every 1s, range 2.5 | Yes | frost, control | 50 / 75 | **Glacier** (130): 20% chance to freeze for 1s, +6 damage.<br>**Blizzard** (130): +0.8 splash, +30% attack speed, stronger slow. | Start |
| **Flame Brazier**<br>75 mana | Short-range fire pulse that ignites everything around it. Burn stacks. | Pulse<br>5 fire, every 1s, range 1.6 | **No** | fire | 60 / 85 | **Inferno** (150): +60% burn damage, burns last 50% longer.<br>**Phoenix Altar** (150): Hits flying enemies, +60% damage, +0.5 range. | Start |
| **Venom Nest**<br>65 mana | Spits poison that stacks and ignores armor. Great against tanks. | Projectile<br>3 poison, every 0.9s, range 2.6 | Yes | poison, nature | 55 / 80 | **Plague Bearer** (140): Poison splashes (+0.8 radius), +20% poison.<br>**Corrosive** (140): Hits shred 3 armor and make enemies Vulnerable. | Start |
| **Pebble Slinger**<br>40 mana | Dirt cheap. Stones ricochet to a second enemy. | Projectile<br>7 physical, every 0.95s, range 2.6 | Yes | physical, ranged | 40 / 60 | **Stone Skipper** (100): +4 bounces, +45% damage.<br>**Giant Slayer** (100): Stones deal 4% of max HP extra and 15% of them stun for 0.6s. | Start |
| **Spike Layer**<br>45 mana | Scatters spikes on the path in range. They stock up between waves. Ground only. | Trap<br>22 physical, every 1.8s, range 1.9 | **No** | physical, tech | 45 / 65 | **Bear Traps** (115): +90% damage, traps hold enemies for 1s.<br>**Minefield** (115): +6 traps, +0.5 blast radius, +30% laying speed. | Start |
| **Thornvine**<br>60 mana | Vines grip every ground enemy in range. The longer they stay, the more it hurts. | Field<br>3 physical, every 0.5s, range 1.7 | **No** | nature, control | 50 / 75 | **Strangler** (135): Vines tighten twice as fast, up to +400% damage.<br>**Nettle Patch** (135): Vines poison (2/s per stack) and slow much more. | Start |
| **Grave Lantern**<br>55 mana | Enemies in its light take more damage, and nearby towers see further. | Field<br>2 arcane, every 0.5s, range 2.2 | Yes | light, support | 50 / 70 | **Lighthouse** (130): +1.2 radius, nearby towers get +10% more range and +8% damage.<br>**Searing Light** (130): The light itself burns: +7 damage, half again more Vulnerable. | Start |

### Uncommon towers

| Tower | What it does | Attack | Hits air | Tags | L2 / L3 | Final forms (cost) | Unlock |
|---|---|---|---|---|---|---|---|
| **Tesla Coil**<br>90 mana | Lightning that chains between nearby enemies. | Chain<br>12 arcane, every 1.2s, range 2.4 | Yes | arcane, tech | 70 / 100 | **Stormcaller** (170): +3 chain jumps, +20% damage.<br>**Overload** (170): +50% damage, 25% chance to stun for 0.6s. | Start |
| **Mortar**<br>100 mana | Long-range shells aimed at where enemies WILL be. Big splash, ground only. | Projectile<br>26 physical, every 2.6s, range 4.2 | **No** | physical, siege | 80 / 110 | **Bombard** (180): +70% damage, shells shred 3 armor.<br>**Napalm Shells** (180): Shells ignite (6 burn/s), +0.4 splash. | Start |
| **Ballista**<br>110 mana | Huge single bolts with armor pierce. Targets the strongest enemy. | Projectile<br>45 physical, every 2.2s, range 4.6 | Yes | physical, ranged | 85 / 115 | **Deadeye** (190): +30% crit chance, +1.0 crit damage.<br>**Harpoon** (190): +25% damage; bolts slow 50% and apply Vulnerable. | Start |
| **Gatling Gun**<br>105 mana | Spins up while firing, to double speed. Small bullets: armor is a problem. | Projectile<br>6 physical, every 0.34s, range 2.7 | Yes | physical, ranged, tech | 80 / 110 | **Minigun** (185): Spins up twice as fast, to +300% speed.<br>**Tungsten Rounds** (185): +35% damage, pierces 5 armor, bullets shred armor. | Start |
| **Sawblade**<br>95 mana | Throws a blade that cuts through everything, there and back again. | Saw<br>15 physical, every 1.7s, range 3 | **No** | physical, tech | 75 / 105 | **Buzzsaw** (175): Huge blade: +0.35 width, +45% damage, makes enemies bleed armor.<br>**Twin Blades** (175): Throws 2 blades at different targets, +15% crit chance. | Start |
| **Blunderbuss**<br>90 mana | A cone of scrap at point-blank range that knocks enemies back. | Cone<br>20 physical, every 1.6s, range 1.9 | Yes | physical, siege | 70 / 100 | **Cannonade** (170): +0.6 knockback, +0.4 range, 20% chance to stun for 0.7s.<br>**Dragon's Breath** (170): Incendiary scrap: burns 7/s per stack, +40% damage, wider cone. | Start |
| **Cryo Mortar**<br>110 mana | Lobs frost shells far away. Each leaves an ice patch that slows and bites. | Projectile<br>14 frost, every 3s, range 4 | **No** | frost, siege, control | 85 / 110 | **Permafrost Shells** (185): Patches last 3s longer and slow 35% harder.<br>**Absolute Zero** (185): +60% damage, 18% chance to freeze for 1.2s. | 40 Essence or *Cold Reception* |
| **Leech Pod**<br>95 mana | Latches onto one enemy and drains it. Every 10 kills repair the base by 1 HP. | Beam<br>6.5 poison, every 0.25s, range 2.3 | Yes | blood | 75 / 105 | **Vampire Pod** (175): Every 3 kills repair 1 HP, +25% damage.<br>**Three-Headed Leech** (175): Drains 2 more enemies at half strength, +15% damage. | Start |
| **Frenzy Totem**<br>95 mana | Every 6 seconds it howls: nearby towers attack 60% faster for 3 seconds. | Support<br>range 1.9 | – | support, nature | 75 / 105 | **Bloodlust** (180): The howl also grants +60% damage.<br>**Endless Drums** (180): Howls 45% more often: the frenzy almost never stops. | Start |

### Rare towers

| Tower | What it does | Attack | Hits air | Tags | L2 / L3 | Final forms (cost) | Unlock |
|---|---|---|---|---|---|---|---|
| **War Beacon**<br>120 mana | Does not attack. Nearby towers deal more damage and attack faster. | Support<br>range 1.6 | – | support, light | 90 / 120 | **War Cry** (200): +25% aura damage.<br>**Haste Totem** (200): +25% aura attack speed, +0.5 range. | 60 Essence or *Considerably Worse* |
| **Alchemist Lab**<br>100 mana | Brews mana while a wave is running. Pays for itself if built early. | Generator<br>6 mana every 4s, range 1 | – | support, economy | 80 / 110 | **Transmuter** (160): +8 mana per brew.<br>**Catalyst** (160): Also grants +15% damage to nearby towers. | 70 Essence or *Overkill* |
| **Void Obelisk**<br>130 mana | Arcane pulse that makes every enemy around it Vulnerable. | Pulse<br>14 arcane, every 2s, range 2.2 | Yes | arcane, void | 95 / 125 | **Singularity** (210): Pulses also slow 40%, +40% damage.<br>**Entropy** (210): +75% Vulnerable power, lasts 50% longer. | 80 Essence or *Suspicious* |
| **Railgun**<br>150 mana | Charges slowly, then pierces EVERYTHING on a line across the map. Ignores most armor. | Line<br>66 physical, every 3.2s, range 5 | Yes | physical, ranged, tech | 110 / 145 | **Gauss Coil** (240): +50% damage, hits make enemies Vulnerable (+25%).<br>**Rail Repeater** (240): +45% attack speed, wider line, +15% crit chance. | 90 Essence or *Industrial Action* |
| **Prism**<br>140 mana | A beam that grows stronger on one target and splits to 2 more at half power. | Beam<br>6 arcane, every 0.2s, range 2.8 | Yes | arcane, light | 105 / 140 | **Full Spectrum** (230): Splits into 4 more beams.<br>**Focusing Lens** (230): One beam only: +40% damage, ramps twice as fast, up to +450%. | Start |
| **Storm Caller**<br>135 mana | Its thundercloud drifts after enemies, far beyond the tower, and strikes all below. | Cloud<br>17 arcane, every 0.9s, range 4.5 | Yes | arcane, nature | 100 / 135 | **Supercell** (225): A second cloud hunts on its own.<br>**Hailstorm** (225): +45% damage; hail slows 35% and sometimes freezes. | Start |
| **Beehive**<br>125 mana | Bees chase enemies anywhere on the map and sting 4 times. Stings poison. | Swarm<br>6 poison, every 1s, range 4 | Yes | nature, poison | 95 / 130 | **Killer Bees** (215): +4 stings per bee, +40% poison, +4 bees.<br>**Royal Jelly** (215): +60% sting damage, 25% crit chance, bees fly 50% faster. | Start |
| **Cursed Vault**<br>110 mana | Pays 10% interest on stored mana after each wave (max 40). Hoarding empowers nearby towers. | Generator<br>4 mana every 5s, range 1.7 | – | support, economy | 80 / 110 | **Goblin Bank** (170): +10% interest, the cap rises by 90.<br>**Altar of Greed** (170): +15% more aura damage per 100 stored mana (up to 400). | 60 Essence or *Acquired Taste* |

### Epic towers

| Tower | What it does | Attack | Hits air | Tags | L2 / L3 | Final forms (cost) | Unlock |
|---|---|---|---|---|---|---|---|
| **Dragon Head**<br>200 mana | Breathes a constant stream of fire. Whatever it kills explodes. | Cone<br>7 fire, every 0.25s, range 2.8 | Yes | fire, blood | 150 / 195 | **Elder Wyrm** (310): Corpses explode for +35% of max HP: whole waves go up in chains. +40% damage.<br>**Hellmaw** (310): +45 degree cone, +70% burn, +50% damage. | Start |
| **Time Spire**<br>190 mana | Every few seconds it rewinds enemies in range along the path. Nearby towers live in fast time. | Pulse<br>18 arcane, every 4.5s, range 2.4 | Yes | time, arcane, control | 140 / 185 | **Paradox Engine** (300): +1.5 tiles of rewind and every rewind deals 10% of max HP.<br>**Accelerator** (300): +35% aura attack speed, +0.5 range. | Start |
| **Reaper's Post**<br>210 mana | Sweeps a scythe and executes the weak. Every death in range is a soul: +2% damage, up to 100. | Cone<br>26 arcane, every 1.2s, range 2.2 | Yes | blood, void | 155 / 200 | **Soul Harvest** (320): +1.5% damage per soul, up to 250 souls.<br>**Guillotine** (320): Executes enemies below +18% more HP, 20% crit chance. | *Not Today, Either* |
| **Gravity Well**<br>200 mana | Opens a vortex on the biggest group in range: everything is dragged into one spot and crushed. | Vortex<br>7 arcane, every 6s, range 3.4 | Yes | void, time, control | 145 / 190 | **Event Horizon** (310): The vortex is always open: lasts 2s longer, +45% attack speed.<br>**Crusher** (310): +90% damage and the crushed become twice as Vulnerable. | 120 Essence or *Regime Change* |

### Legendary towers

| Tower | What it does | Attack | Hits air | Tags | L2 / L3 | Final forms (cost) | Unlock |
|---|---|---|---|---|---|---|---|
| **Sunforge**<br>300 mana | A sunbeam that reaches the whole map and never stops growing on its target (up to +600%). | Beam<br>10 fire, every 0.2s, whole map | Yes | fire, light | 225 / 290 | **Supernova** (450): Victims explode for +50% of their max HP, +30% damage.<br>**Three Suns** (450): 2 extra beams at half power, +20% damage. | Start |
| **World Tree**<br>270 mana | Grows 20% stronger with every wave cleared and repairs 1 base HP. Its roots strike and hold enemies, its canopy empowers towers. | Pulse<br>32 physical, every 1.8s, range 2.8 | **No** | nature, light, support | 200 / 260 | **Yggdrasil** (420): The canopy covers the whole map and repairs 1 more HP per wave. Roots reach flyers.<br>**Wrath of the Wood** (420): +120% damage, roots strike 35% faster and hold twice as often. | *Green Thumb* |
| **The Eye**<br>320 mana | It sees the whole map. Each gaze hurts EVERY enemy for 2% of its max HP and ends those below 8%. | Pulse<br>7 arcane, every 2.4s, whole map | Yes | void, arcane | 240 / 310 | **Doomgaze** (480): Gazes deal +3% of max HP and end enemies below 22%.<br>**All-Seeing** (480): +150% Vulnerable and 15% chance to petrify every enemy for 0.8s. | *Staring Contest* |

## 14. Powers

![All powers](guide/sheet-powers.png)

Damage powers grow stronger each act.

| Power | Rarity | Cooldown | Aimed | Effect | Unlock |
|---|---|---|---|---|---|
| **Meteor** | Common | 35s | Yes | Drops a meteor: heavy fire damage and burning survivors. | Start |
| **Frost Nova** | Common | 40s | Yes | Freezes enemies for 1.5s, then slows them by half. Physical hits SHATTER the frozen. | Start |
| **Chain Bolt** | Common | 30s | Yes | Lightning that jumps through up to 8 enemies. | Start |
| **Mend** | Common | 90s | No | Repairs the base for 2 HP (3 from act 2, 4 from act 4). | Start |
| **Mana Surge** | Common | 60s | No | Instantly gives 35 mana (+25 per act). | Start |
| **Arrow Rain** | Common | 32s | Yes | Arrows hammer an area for 4 seconds. Hits flying enemies. | Start |
| **Venom Cloud** | Uncommon | 45s | Yes | A toxic cloud lingers for 6 seconds, stacking poison that ignores armor. | Start |
| **Overclock** | Uncommon | 50s | No | Every tower attacks 60% faster for 8 seconds. | Start |
| **Gold Rush** | Uncommon | 50s | No | For 15 seconds every kill pays 6 extra mana (+3 per act). | 40 Essence or *Nothing to Report* |
| **Earthquake** | Uncommon | 55s | No | Shakes the whole map: every ground enemy is damaged, stunned and slowed. | Start |
| **Banish** | Uncommon | 45s | Yes | Hurls enemies 5 tiles back along the path and leaves them Vulnerable. Bosses barely move. | Start |
| **Reap** | Rare | 50s | Yes | Executes everything below 40% HP. The rest, and bosses, take arcane damage. | *Dead Last* |
| **Hex** | Rare | 40s | Yes | Curses an area for 8 seconds: +60% damage taken, armor shredded, 30% slower. | Start |
| **Time Stop** | Rare | 65s | No | Stops every enemy for 5 seconds, ignoring resistances (bosses 1.75s). They take 40% more damage and towers attack 60% faster. | 80 Essence or *Group Discount* |
| **Inferno** | Rare | 55s | Yes | Sets the ground ablaze for 7 seconds. | Start |
| **Black Hole** | Epic | 80s | Yes | Drags enemies into one point for 4 seconds, then collapses on them. | *Void Where Prohibited* |
| **Aegis Dome** | Epic | 90s | No | Shields the base: the next 4 leaks deal no damage (bosses: halved). Repairs 2 HP. | Start |
| **Starfall** | Epic | 75s | No | 16 stars crash down on random enemies. | 100 Essence or *Carpal Tunnel* |
| **Armageddon** | Legendary | 110s | No | Everything burns for 25% of its max HP while 12 meteors level the map. | *Problem Solved* |
| **Wish** | Legendary | 100s | No | Something wonderful happens. You do not get to choose what. | *Read Them and Weep* |

## 15. Relics

### Common relics (30)

| Relic | Effect | Set | Unlock |
|---|---|---|---|
| **Whetstone** | Physical towers deal +15% damage. | – | Start |
| **Frozen Core** | Frost towers' effects are 25% stronger. | Winter Court Jester | Start |
| **Mana Crystal** | Start every battle with +40 mana. | – | Start |
| **Soul Jar** | Kills grant +1 mana. | – | Start |
| **Golden Idol** | +25% gold from battles. | Filthy Rich | Start |
| **Field Medic** | Heal 3 HP after every won battle. | Unlicensed Surgeon | Start |
| **Lens of Clarity** | All towers gain +10% range. | – | Start |
| **Supply Cache** | Gain 12 mana whenever a wave starts. | Slumlord | Start |
| **Heartstone** | +10 max HP. | Unlicensed Surgeon | Start |
| **Milk Tooth** | Every 12th tower hit is a crit that deals +150% damage. | Unpaid Tooth Fairy | Start |
| **Soggy Matchbox** | Tower hits have a 6% chance to light up and burn for 5 damage/s (+3 per act) for 3s. | Licensed Arsonist | Start |
| **Expired Milk** | Tower hits have an 8% chance to poison for 4 damage/s (+2 per act) for 4s. | Patient Zero | Start |
| **Cracked Snow Globe** | Enemies arrive slowed by 30% for 4 seconds. | Winter Court Jester | Start |
| **Lucky Pocket Lint** | +1 luck: rarer loot everywhere. It is still lint. | Game Show Host | Start |
| **Expired Coupon Book** | Gain 25 gold now. Shop prices are 10% lower. | Filthy Rich | Start |
| **Colander Helmet** | +3 max HP. The first enemy to reach your base each battle deals no damage. | – | Start |
| **Paper Crown** | All damage +15% while you are at full HP. | Handle With Care | Start |
| **Chewed Pencil** | Upgrade a random blueprint, right now. | – | Start |
| **Pickled Egg** | +5 max HP, and heal 10 HP now. Do not ask about the jar. | Unlicensed Surgeon | Start |
| **Rude Doorbell** | Starting a wave grants +6 mana and +20% attack speed for 6s. | Over-Caffeinated | Start |
| **Training Dummy Named Gary** | All damage +25% during the first 2 waves of a battle. | – | *First Blood* |
| **Butterfly Net** | Flying enemies arrive with 20% of their HP already missing. | – | Start |
| **Worry Stone** | Every enemy that reaches your base pays you 15 mana for the trouble. | – | *Open House* |
| **Used Bandage** | Heal 1 HP whenever a wave is cleared. | Unlicensed Surgeon | Start |
| **Rusty Nail** | Physical tower hits have a 15% chance to shred 2 armor for 4s. Stacks. | – | Start |
| **Static Sock** | Every 10th kill zaps 2 random enemies for 30 arcane damage (+30 per act). | Human Lightning Rod | *Pest Control* |
| **Judgmental Gnome** | Poison towers deal +20% damage and their poison is 10% stronger. The gnome disapproves. | Patient Zero | Start |
| **Spare Fuse** | Powers recharge 15% faster. | Human Lightning Rod, Night School Wizard | Start |
| **Tip Jar** | Every cleared wave earns 2 gold, paid when you win the battle. | Filthy Rich | *The Usual, Please* |
| **Swallowed Coin** | Gain 60 gold now. Eventually. | Filthy Rich | Start |

### Uncommon relics (31)

| Relic | Effect | Set | Unlock |
|---|---|---|---|
| **Ember Heart** | Burning enemies explode on death, dealing 8 + 12% of their max HP as fire damage nearby. | Licensed Arsonist | Start |
| **Plague Flask** | Poisoned enemies spread 3 poison stacks to nearby enemies on death. | Patient Zero | 30 Essence or *Local Tourism* |
| **Cold Snap** | +25% damage against slowed or frozen enemies. | Winter Court Jester | Start |
| **Clockwork Gear** | All towers attack 12% faster. | Over-Caffeinated | Start |
| **Architect's Compass** | Towers cost 12% less mana. | Slumlord | Start |
| **Banker's Ledger** | When a wave is cleared, gain 10% of your unspent mana (max 30). | Filthy Rich | Start |
| **Aegis Shard** | The first 3 enemies to reach your base each battle deal no damage. | – | Start |
| **Capacitor** | Arcane towers chain +1 time and deal +10% damage. | Human Lightning Rod | Start |
| **Merchant's Seal** | Shop prices are 20% lower. | Filthy Rich | Start |
| **Hawk Feather** | +35% damage against flying enemies. | – | Start |
| **Wisdom Tooth** | Hits on enemies at full HP deal +60% damage. | Unpaid Tooth Fairy | Start |
| **Itemised Curse** | Selling a tower mid-battle blasts nearby enemies for 80 arcane damage (+80 per act). Receipt included. | Slumlord | *Curiosity* |
| **Jar of Angry Wasps** | 12% of kills release wasps: 2 random enemies are poisoned for 8 damage/s (+6 per act, 3 stacks) for 4s. | Patient Zero | Start |
| **Haunted Abacus** | All towers deal +1% damage per 12 gold you carry (max +25%). | Filthy Rich | Start |
| **Fire Drill Manual** | When an enemy reaches your base, all towers attack 40% faster for 6s. | Handle With Care, Over-Caffeinated | *Impatient* |
| **Double Espresso** | When a wave starts, all towers attack 35% faster for 8s. | Over-Caffeinated | Start |
| **Banana Peel** | Tower hits have a 4% chance to send the enemy sliding 1.2 tiles back (bosses: 0.3). | – | Start |
| **Grave Dirt** | Heal 1 HP for every 15 kills in a battle. | Unlicensed Surgeon | *Speedrun (Wrong Category)* |
| **Mood Ring** | Each wave, a random mood: +30% damage, +25% attack speed, 25 mana, or 2 HP healed. | Game Show Host | Start |
| **Rainbow Sticker** | All damage +4% per different tower type on the field (max +28%). | – | *Balanced Diet* |
| **Overdue Grimoire** | Using a power grants 15 mana and +20% attack speed for 6s. The late fee is eternal. | Night School Wizard | Start |
| **Regrettable Hot Sauce** | Burning enemies take +20% damage from everything. | Licensed Arsonist | Start |
| **Bounty Poster** | Elites and bosses you kill are worth 12 gold each, paid when you win. | Headsman of the Month | Start |
| **Chewed Copper Wire** | Critical hits arc to a random enemy for 12 arcane damage (+12 per act). | Human Lightning Rod | *Old Reliable* |
| **Someone Else's Lunchbox** | +6 max HP and heal 1 HP after every won battle. Name on the lid: DAVE. | Unlicensed Surgeon | Start |
| **Eviction Notice** | Towers sell for 90% of their cost. Each sale mid-battle: all damage +5% until it ends (max +25%). | Slumlord | 30 Essence or *Everything Must Go* |
| **The Left Glove** | Ranged towers attack 12% faster and gain +8% crit chance. | Headsman of the Month | Start |
| **Sarcastic Doormat** | Enemies on the last quarter of the path take +35% damage. | – | Start |
| **Unsentimental Ice Pick** | Frost hits have a 4% chance to freeze. Shattering a frozen enemy bursts for 25 frost damage (+25 per act) and slows 40% nearby. | Winter Court Jester | *Cold Shoulder* |
| **Sentient Compost** | Building a tower returns 12 mana, up to 10 times per battle. It says thank you. | Slumlord | Start |
| **Cracked Mirror** | Elite and boss rewards offer 1 more relic to choose from. -1 luck. | Handle With Care, Game Show Host | 40 Essence or *Not a Hoarder* |

### Rare relics (23)

| Relic | Effect | Set | Unlock |
|---|---|---|---|
| **Executioner's Axe** | Enemies below 25% HP take +60% damage. | Headsman of the Month | Start |
| **Giant Slayer** | +30% damage against elites and bosses. | Headsman of the Month | Start |
| **Sharpshooter's Scope** | All towers gain +10% crit chance and +0.5 crit damage. | Headsman of the Month | Start |
| **Guillotine** | Critical hits make enemies Vulnerable (+25% damage taken for 3s). | Headsman of the Month | 40 Essence or *Not a Scratch* |
| **Blueprint Satchel** | Your first tower each battle is free. | Slumlord | Start |
| **Sage's Codex** | Tower drafts offer 1 more choice and rare cards are 5% more likely. | – | 50 Essence or *Mark My Words* |
| **Sands of Time** | Enemies move 10% slower. | Winter Court Jester | Start |
| **Inferno Core** | Burn stacks up to 3 more times. Fire towers deal +20% damage. | Licensed Arsonist | 40 Essence or *Arson, Technically* |
| **Borrowed Shell** | The first enemy to reach your base each WAVE deals no damage. | – | *Gate Closed* |
| **Gold Tooth** | +6% crit chance. Crits have a 10% chance to knock loose 1 gold (max 15 per battle), paid when you win. | Unpaid Tooth Fairy, Filthy Rich | Start |
| **Shark Tooth** | Every kill makes the killing tower deal +2% damage for the rest of the battle (max +50%). | Unpaid Tooth Fairy | *Shot in the Dark* |
| **Second Opinion** | Tower hits have a 15% chance to be repeated by a ghostly colleague for 25 damage (+25 per act). | Human Lightning Rod | Start |
| **Glass Spine** | All damage +30%. Every enemy that reaches your base deals 2 extra damage. | Handle With Care | Start |
| **Single Birthday Candle** | Every 20th kill blows up like a party: a free Meteor lands on the spot. | Licensed Arsonist | *Warm Regards* |
| **Keys to Nowhere** | +1 power slot. Learn a random power now. | Night School Wizard | Start |
| **Crypt Lease** | Every 3rd cleared wave, your next tower is free. Utilities included. | Slumlord | *Within Tolerances* |
| **Panic Button** | All towers attack 45% faster while you are at 40% HP or less. | Handle With Care, Over-Caffeinated | Start |
| **Misprinted Horoscope** | Every 25s of fighting, a random common or uncommon power hits a random enemy for free. | Game Show Host | *Bad Weather* |
| **Leaky Battery** | Every 4th kill takes 1 second off all power recharges. | Human Lightning Rod, Night School Wizard | Start |
| **Frostbitten Finger** | Frost damage has a 12% chance to freeze enemies for 0.8s. | Winter Court Jester | 50 Essence or *Spring Cleaning* |
| **Sourdough Starter** | +1 max HP after every won battle. Feed it. Never stop feeding it. | Unlicensed Surgeon | Start |
| **The Big Boom Theory** | Siege towers gain +25% splash radius and +20% damage. | – | Start |
| **Loaded Dice** | Every tower hit has a 5% chance to deal 5x damage. | Game Show Host | *House Always Loses* |

### Epic relics (13)

| Relic | Effect | Set | Unlock |
|---|---|---|---|
| **Chain Letter** | Every enemy that dies explodes for 4 + 12% of its max HP. Forward this to ten enemies or else. | – | Start |
| **Everything Bagel** | Tower hits have a 12% chance to add a topping: burn 10/s (+6 per act), 2 poison of 8/s (+5), 40% slow, shred 4 or 25% Vulnerable. | Patient Zero | Start |
| **Crown of Receipts** | All towers attack 2.5% faster per relic you own (max +50%). | – | Start |
| **Life Insurance (Fine Print)** | Once per battle, a killing blow leaves you at 1 HP instead and throws every enemy 3 tiles back. | Unlicensed Surgeon | *Worth Every Penny* |
| **The Understudy's Script** | When a boss transforms, all powers recharge and towers deal +60% damage for 15s. All damage to bosses +20%. | Night School Wizard | *Ensemble Cast* |
| **Ledger That Bites** | All towers deal +1% damage per 6 gold you carry (max +60%). Each enemy that reaches your base eats 6 gold. | Filthy Rich | *Debt Free* |
| **Small Doll of You** | All damage +2% per missing HP (max +60%). Lose 6 max HP. It blinks sometimes. | Handle With Care | *Plot Twist* |
| **Arguing Stopwatches** | Every 10s of fighting, all enemies freeze for 1 second while the clocks disagree. | Winter Court Jester | Start |
| **Confetti Cannon** | Every 30th tower hit explodes for 50 fire damage (+50 per act) in a festive radius. | Licensed Arsonist | *Does Not Compute* |
| **Black Market Kidney** | +1 power slot and learn a rare power now. Lose 8 max HP. You had two anyway. | Unlicensed Surgeon, Night School Wizard | 80 Essence or *Button Masher* |
| **Friendly Mold** | Poison stacks up to 5 more times. Poisoned enemies pass 4 stacks (6 damage/s each) to all nearby when they die. | Patient Zero | *The Patient Lived* |
| **Moon Panel** | Powers are 50% stronger. Using one has a 30% chance to instantly recharge all of them. | Night School Wizard | *Total Eclipse* |
| **Evil Twin's Moustache** | Towers that shoot hit 1 extra target, chain towers jump 1 more time. All towers deal 15% less damage. | – | Start |

### Legendary relics (7)

| Relic | Effect | Set | Unlock |
|---|---|---|---|
| **The Author's Red Pen** | Upgrade every blueprint you own, right now. All towers deal +10% damage. | – | *Stock Settings* |
| **The Last Laugh** | Enemies under 15% HP die the moment a tower hits them. Not bosses, they have no sense of humour. | Headsman of the Month | *Blind Luck* |
| **Pocket Infinity** | Every kill adds +0.5% to all damage until the battle ends. There is no limit. There was never a limit. | – | Start |
| **Box That May Contain a Cat** | Each wave, observe the box: double damage, +75% attack speed, 40 mana (+20 per act), or +50% damage and +40% speed for 20s. | Game Show Host | *Habit Forming* |
| **Full Set of Dentures** | All towers gain +20% crit chance and +1 crit damage. Crits poison for 10 damage/s (+8 per act) for 3s. | Unpaid Tooth Fairy | *Herd Immunity* |
| **Forbidden Snack** | +10 max HP. Nothing that reaches your base can ever deal more than 2 damage. Tastes like consequences. | – | *The End (Draft)* |
| **Small Angry Sun** | Every 8s of fighting, it loses its temper: all enemies take 25 fire damage (+35 per act) and 2 burn stacks of 8/s (+6). | Licensed Arsonist | *Controlled Burn* |

### Boss relics (10)

| Relic | Effect | Set | Unlock |
|---|---|---|---|
| **Cursed Crown** | All towers deal +25% damage. Enemies have +15% HP. | – | Start |
| **Overcharger** | All towers attack 30% faster. Lose 10 max HP. | Over-Caffeinated | Start |
| **Philosopher's Stone** | Start every battle with +120 mana. Kills grant 1 less mana. | – | Start |
| **Skyward Charm** | All towers can hit flying enemies and gain +10% range. | – | Start |
| **War Drum** | All towers deal +20% damage. Calling a wave early grants +25 extra mana. | Over-Caffeinated | 60 Essence or *Severance Package* |
| **Cloning Vat** | All damage +30%, kills grant +2 mana and battles +40% gold. 20% of enemies arrive with an identical twin. | – | Start |
| **Glass Throne** | All damage +60%. Enemies that reach your base deal double damage. | Handle With Care | Start |
| **Two-Headed Coin** | +4 luck and event gambles are 25% likelier to pay off. Towers cost 10% more mana. | Game Show Host | Start |
| **Heart, Slightly Used** | Powers recharge twice as fast, are 40% stronger, and you gain a power slot. Each use costs 1 HP (never your last). | Night School Wizard | *Nesting Dolls* |
| **Minimalist Manifesto** | With 7 towers or fewer on the field all damage is +75%. With more, towers attack 10% slower. | – | *No Witnesses* |

## 16. Relic sets

Own the number shown to activate the bonus.

| Set | Need | Bonus | Relics |
|---|---|---|---|
| **Winter Court Jester** | 3 of 7 | Frost towers deal +40% damage, and frozen enemies take +40% damage from everything. | Frozen Core, Cold Snap, Sands of Time, Cracked Snow Globe, Unsentimental Ice Pick, Frostbitten Finger, Arguing Stopwatches |
| **Unpaid Tooth Fairy** | 3 of 5 | All towers gain +15% crit chance. Every 40th crit heals 1 HP and leaves 1 gold under a pillow. | Milk Tooth, Wisdom Tooth, Gold Tooth, Shark Tooth, Full Set of Dentures |
| **Licensed Arsonist** | 3 of 7 | Burning hurts 60% more, and every enemy arrives already on fire (6 damage/s, +5 per act, for 5s). | Ember Heart, Inferno Core, Soggy Matchbox, Regrettable Hot Sauce, Single Birthday Candle, Confetti Cannon, Small Angry Sun |
| **Patient Zero** | 3 of 6 | Poison hurts 50% more and stacks up to 5 more times. 10% of kills sneeze 4 poison stacks (6 damage/s, +5 per act) on a crowd. | Plague Flask, Expired Milk, Jar of Angry Wasps, Judgmental Gnome, Friendly Mold, Everything Bagel |
| **Human Lightning Rod** | 3 of 6 | Arcane towers deal +25% damage. Every 6s of fighting, 4 random enemies are struck for 35 arcane damage (+35 per act). | Capacitor, Static Sock, Chewed Copper Wire, Leaky Battery, Spare Fuse, Second Opinion |
| **Headsman of the Month** | 3 of 7 | Enemies below half HP take +35% damage. Killing an elite or boss gives all towers +40% damage for 10s. | Executioner's Axe, Guillotine, Sharpshooter's Scope, Giant Slayer, Bounty Poster, The Last Laugh, The Left Glove |
| **Filthy Rich** | 3 of 9 | +35% gold. Towers deal +4% damage per 25 gold you carry (max +40%). You smell of coins. | Golden Idol, Haunted Abacus, Ledger That Bites, Tip Jar, Swallowed Coin, Banker's Ledger, Merchant's Seal, Expired Coupon Book, Gold Tooth |
| **Slumlord** | 3 of 7 | Towers cost 15% less mana. All damage +2% per tower on the field (max +30%). Repairs are never coming. | Architect's Compass, Blueprint Satchel, Eviction Notice, Sentient Compost, Crypt Lease, Supply Cache, Itemised Curse |
| **Handle With Care** | 3 of 7 | All damage +40% while no enemy has reached your base this battle. After that, towers attack 30% faster out of spite. | Glass Spine, Glass Throne, Paper Crown, Small Doll of You, Panic Button, Cracked Mirror, Fire Drill Manual |
| **Unlicensed Surgeon** | 3 of 9 | +10 max HP, +1 max HP after every won battle, and 1 HP back per cleared wave. Please sign here. And here. | Field Medic, Heartstone, Used Bandage, Black Market Kidney, Grave Dirt, Pickled Egg, Someone Else's Lunchbox, Sourdough Starter, Life Insurance (Fine Print) |
| **Game Show Host** | 3 of 7 | +2 luck. Every wave opens a door: 40 mana (+20 per act), 8 gold, a ward that blocks 2 leaks, a free tower, or +50% damage for 15s. | Loaded Dice, Two-Headed Coin, Mood Ring, Box That May Contain a Cat, Lucky Pocket Lint, Misprinted Horoscope, Cracked Mirror |
| **Night School Wizard** | 3 of 8 | +1 power slot and powers are 30% stronger. Using one gives all towers +30% damage for 8s. Diploma pending. | Overdue Grimoire, Keys to Nowhere, Moon Panel, Spare Fuse, The Understudy's Script, Heart, Slightly Used, Leaky Battery, Black Market Kidney |
| **Over-Caffeinated** | 3 of 7 | All towers attack 20% faster. Calling a wave early adds +50% attack speed for 10s. You can hear colours. | Clockwork Gear, Double Espresso, Rude Doorbell, Fire Drill Manual, Overcharger, War Drum, Panic Button |

## 17. Synergies

Only the highest tier you reach counts; tiers do not add up.

| Synergy | Tag | Bonus | Towers with the tag |
|---|---|---|---|
| **Iron Discipline** | physical | **3:** Physical towers +10% damage.<br>**6:** Physical towers +25% damage and +3 armor pierce. | Arrow Tower, Cannon, Mortar, Ballista, Pebble Slinger, Spike Layer, Gatling Gun, Sawblade, Blunderbuss, Railgun |
| **Marksmen** | ranged | **2:** Ranged towers +12% range.<br>**4:** Ranged towers +12% range and +10% crit chance. | Arrow Tower, Ballista, Pebble Slinger, Gatling Gun, Railgun |
| **Artillery** | siege | **2:** Siege towers +20% splash radius.<br>**4:** Siege towers +20% splash and +25% damage. | Cannon, Mortar, Blunderbuss, Cryo Mortar |
| **Permafrost** | frost | **2:** Frost effects +20% stronger.<br>**4:** Frost effects +20% stronger, last 40% longer; frost damage +40%. | Frost Spire, Cryo Mortar |
| **Wildfire** | fire | **2:** Burns +30% stronger.<br>**3:** Burns +30% stronger; fire towers attack 25% faster. | Flame Brazier, Dragon Head, Sunforge |
| **Blight** | poison | **2:** Poison +30% stronger.<br>**4:** Poison +30% stronger, lasts 50% longer and splashes. | Venom Nest, Beehive |
| **Conduction** | arcane | **2:** Arcane towers +15% damage and +1 chain.<br>**4:** Arcane towers +35% damage and +2 chains. | Tesla Coil, Void Obelisk, Prism, Storm Caller, Time Spire, The Eye |
| **Elemental Harmony** | fire + frost + poison + arcane | **1 of each:** One tower of each element: ALL towers +15% damage. | One tower of each tag; a tower with two of the tags counts for both |
| **Well-Oiled Machine** | tech | **2:** Tech towers attack 12% faster.<br>**4:** Tech towers attack 28% faster and pierce 3 more armor. | Tesla Coil, Spike Layer, Gatling Gun, Sawblade, Railgun |
| **Overgrowth** | nature | **2:** Nature towers grow 4% stronger with every wave cleared.<br>**4:** Nature towers grow 9% stronger with every wave cleared; effects +20% stronger. | Venom Nest, Thornvine, Frenzy Totem, Storm Caller, Beehive, World Tree |
| **Radiance** | light | **2:** ALL towers +8% range.<br>**3:** ALL towers +10% range and +8% crit chance. | War Beacon, Grave Lantern, Prism, Sunforge, World Tree |
| **Abyssal Gaze** | void | **2:** Void towers execute enemies 5% earlier.<br>**3:** Void towers execute enemies 10% earlier and hit for 2% of max HP more. | Void Obelisk, Reaper's Post, Gravity Well, The Eye |
| **Blood Pact** | blood | **2:** Blood towers +15% damage and repair 0.05 base HP per kill.<br>**3:** Blood towers +30% damage and repair 0.1 base HP per kill. | Leech Pod, Dragon Head, Reaper's Post |
| **Chronomancy** | time | **2:** ALL towers attack 10% faster. | Time Spire, Gravity Well |
| **Lockdown** | control | **3:** Control towers: effects last 40% longer, +25% damage. | Frost Spire, Thornvine, Cryo Mortar, Time Spire, Gravity Well |

## 18. Omens

### Curses

| Omen | Effect | From act |
|---|---|---|
| **Swift Tide** | Enemies move 10% faster. | 1 |
| **Season of Thick Skins** | Enemies have 2 more armor. | 1 |
| **Fog of Bother** | All towers lose 10% range. | 1 |
| **Sleepy Masonry** | Every 12s of fighting, a random tower dozes off for 4s. | 1 |
| **Toll Road** | Every enemy that reaches your base also pockets 4 gold. | 1 |
| **Family Reunion** | 12% of enemies bring an identical cousin. | 2 |
| **Curse of the Encore** | Bosses are 30% likelier to come back as something worse. | 2 |
| **Bad Batteries** | Powers recharge 30% slower. | 1 |
| **The Teething Moon** | Enemies that reach your base deal 1 extra damage. | 3 |
| **Titan Season** | Enemies have 12% more HP, elites gain an extra affix. | 3 |
| **Glass Weather** | All damage +20%. Enemies that reach your base deal 1 extra damage. | 1 |
| **Gold Fever** | Battles grant 50% more gold. Enemies have 10% more HP and better shoes (+5% speed). | 1 |

### Blessings

| Omen | Effect | From act |
|---|---|---|
| **Drunken Stars** | Every tower hit deals between 40% and 190% damage. The stars are very sorry. | 1 |
| **A Suspicious Tailwind** | All towers attack 10% faster. | 1 |
| **Mana Rain** | +30 starting mana and +8 mana whenever a wave starts. | 1 |
| **Kind Stranger** | Heal 2 HP after every won battle. Somebody has been leaving soup. | 1 |
| **Flu Season** | Enemies arrive with 8% of their HP missing. | 1 |
| **Clearance Sale** | Shops are 25% cheaper and luck is +1. | 1 |
| **The Thin Veil** | Powers recharge 25% faster and are 20% stronger. | 1 |

## 19. Events

| Event | Acts | Choices |
|---|---|---|
| **The Wayshrine** | Run start | **Gift of Coin:** Gain 100 gold.<br>**Gift of Fortitude:** +8 max HP.<br>**Gift of Craft:** Upgrade a random blueprint.<br>**Gift of the Unknown:** Obtain a random common relic. |
| **Forsaken Shrine** | Any | **Pray:** Lose 7 HP. Obtain an uncommon relic.<br>**Desecrate:** 50%: gain 90 gold. 50%: lose 12 HP.<br>**Leave:** Nothing happens. |
| **Overturned Cart** | 1, 2 | **Help the merchant:** Pay 25 gold. Obtain an uncommon blueprint.<br>**Loot the crates:** Gain 50 gold. 40% chance of an ambush.<br>**Leave:** Walk away. |
| **Abandoned Forge** | 1, 2, 3 | **Work the bellows:** Lose 6 HP. Upgrade a random blueprint.<br>**Melt the scrap:** Gain 35 gold.<br>**Leave:** Move on. |
| **The Gambler** | 1, 2, 3 | **Bet 40 gold:** 50%: win 100 gold.<br>**Bet your blood:** 50%: obtain a rare relic. 50%: lose 10 HP.<br>**Decline:** Keep your coin. |
| **Ancient Library** | 2, 3 | **Study all night:** Lose 5 max HP. Obtain a rare blueprint.<br>**Rest among the books:** Heal 20% of max HP.<br>**Leave:** Leave quietly. |
| **Moonlit Fountain** | 1, 2, 3 | **Drink:** Heal 25% of max HP.<br>**Fill a flask:** +5 max HP. |
| **Ambush!** | 1, 2, 3 | **Fight:** Fight an ELITE battle (elite rewards).<br>**Flee:** Lose 8 HP. |
| **Wandering Sage** | 2, 3 | **Pay 70 gold:** Upgrade 2 random blueprints.<br>**Ask for advice:** Gain 15 gold.<br>**Leave:** Politely decline. |
| **Cursed Idol** | 1, 2, 3 | **Take it:** Obtain a rare relic. Lose 6 max HP.<br>**Smash it:** Gain 40 gold.<br>**Leave:** Some things are better left alone. |
| **Refugees** | 1, 2, 3 | **Give 30 gold:** +6 max HP.<br>**Recruit builders:** Obtain a common blueprint.<br>**Leave:** Wish them luck. |
| **The Well of Compliments** | Any | **Throw in half your gold:** Lose half your gold. Obtain a rare relic.<br>**Climb in:** 60%: gain 80 gold. 40%: lose 9 HP. The well stays supportive either way.<br>**Compliment it back:** Heal 10% of max HP. |
| **Swap Meet for One** | Any | **Swap blindly:** Lose a random relic. Obtain 2 random relics.<br>**Swap romantically:** Lose 2 random relics. Obtain an epic relic.<br>**Leave:** He waves with someone else's glove. |
| **The Disgraced Architect** | Any | **Give her a blueprint:** A random tower becomes a random one of the next rarity (keeps its Mk).<br>**Give her two, and 40 gold:** Two random towers become rarer ones.<br>**Back away slowly:** Your towers stay boring and upright. |
| **The Coin That Multiplies** | Any | **Put your purse down:** 55%: double your gold (up to +200). 45%: lose all of it.<br>**Take four and run:** Gain 30 gold. |
| **Community Blood Bank** | Any | **Donate a little:** Lose 8 HP. Gain 75 gold and a sticker.<br>**Donate a lot:** Lose 10 max HP. Obtain a rare relic and a rare power.<br>**Ask about withdrawals:** Heal 15% of max HP. She has to check with someone. |
| **The Moth Court** | Any | **Plead guilty:** This act is cursed. Gain 120 gold in legal aid.<br>**Represent yourself:** 50%: this act is blessed. 50%: this act is cursed.<br>**Bribe the jury (lamp oil):** Pay 35 gold. This act is blessed.<br>**Turn off your lantern:** The court adjourns in confusion. |
| **Weather Salesman** | Any | **Take it down:** Pay 25 gold. Remove this act's omen.<br>**The deluxe sky:** Pay 60 gold. This act is blessed.<br>**The display model:** This act is cursed. Obtain an uncommon relic.<br>**Just browsing:** He knows. They are always just browsing. |
| **The Forgetful Wizard** | Any | **Trade spells:** Forget a random power. Learn an epic power.<br>**Take notes:** Learn a random power. (With full slots, it replaces your oldest.)<br>**Remind him to eat:** Gain 25 gold. He thinks you are his nephew. |
| **You, But Better Dressed** | Any | **Fight yourself:** Obtain an uncommon relic, then fight an elite battle for its rewards.<br>**Swap coats:** Lose 6 HP. A random tower becomes a rarer one. The pockets are full of blueprints.<br>**Nod and keep walking:** Neither of you will ever mention it. |
| **An Honest Chest** | Any | **Reach in anyway:** 70%: obtain a rare relic. 30%: lose 14 HP and it cries about it.<br>**Feed it 20 gold:** Pay 20 gold. Obtain a common relic. It works at its own pace.<br>**Leave an encouraging note:** Heal 8% of max HP. It feels good to be kind. |
| **The Last Tax Collector** | Any | **Pay your taxes:** Lose 30% of your gold. +8 max HP. Civic pride is nourishing.<br>**Claim deductions:** 45%: gain 90 gold. 55%: lose a random relic as collateral.<br>**Break the news gently:** Lose 4 HP. It takes all night and he cries on you. |
| **Orchestra Pit** | Any | **Play the triangle:** Lose 5 HP to stage fright. Learn an uncommon power.<br>**Conduct:** 40%: all your blueprints are upgraded. 60%: lose 8 max HP and the respect of the oboes.<br>**Applaud and leave:** They will talk about this for another hundred years. |
| **A Parcel for You** | Any | **Open it:** A random relic, a random power or a fight, with equal chances.<br>**Return to sender:** Gain 20 gold in postage. You will receive it again someday. |
| **The Hungry Anvil** | Any | **Feed it a relic:** Lose a random relic. Upgrade 3 random blueprints.<br>**Feed it your finger:** Lose 4 max HP. Upgrade a random blueprint.<br>**Tell it there are others out there:** The anvil will be fine. Probably. |
| **Villains Anonymous** | Any | **Share something:** Remove this act's omen and heal 12% of max HP.<br>**Steal the biscuits:** +6 max HP. This act is cursed. They were Keith's.<br>**Drink your tea in silence:** Heal 10% of max HP. |
| **The Severed Hand** | Any | **Wish for power:** Obtain an epic relic. Lose 12 max HP. A finger curls.<br>**Wish for wealth:** Gain 150 gold. This act is cursed. A finger curls.<br>**Shake it:** It has a firm grip and means you no harm. +3 max HP. |
| **Picket Line** | 1, 2, 3 | **Donate to the strike fund:** Pay 45 gold. This act is blessed and you obtain a common relic.<br>**Cross the line:** Gain 65 gold, then fight the strikers.<br>**Chant along for a while:** Gain 10 gold and a sore throat. |
| **The Alcove of Goods** | 2, 3, 4, 5 | **YES:** Pay 50 gold. 80%: an uncommon relic. 20%: it gets stuck.<br>**ALSO YES:** Pay 110 gold. 75%: a rare relic. 15%: an epic one. 10%: it gets stuck.<br>**Kick it:** 35%: a random relic. 65%: lose 7 HP to your own boot.<br>**Walk past:** It hums a little sadder. |
| **The Dead Cartographer** | 2, 3, 4, 5 | **Take the map:** Obtain 2 random blueprints. This act is cursed.<br>**Take the ink:** Lose 7 HP (it is not ink). Obtain a rare blueprint.<br>**Finish his last map:** You draw yourself leaving. +4 max HP. |
| **The Door Under the Stairs** | 3, 4, 5 | **Open it:** Obtain an epic relic, lose 5 max HP, then fight an elite battle. You will want the relic.<br>**Slide a relic under it:** Lose a random relic. Learn an epic power. The breathing says thank you.<br>**Hold your breath:** So does it. You win. Barely. Lose 3 HP. |

## 20. Areas

Each act picks one of its unlocked areas. Enemy HP is relative to act 1.

| Act | Area | Description | Enemy HP | Start mana | Enemies | Boss | Unlock |
|---|---|---|---|---|---|---|---|
| 1 | **The Greenwood** | Goblins stir beneath the old oaks. The oaks want no part of it. | ×1 | 160 | Goblin Grunt, Wolf Runner, Cave Bat, Orc Brute, Goblin Shaman, Shield Bearer, Brood Mother | Orc Warlord | Start |
| 1 | **The Hollow** | Damp, dark and breathing. Wipe your feet on the way out. | ×1 | 160 | Sporeling, Goblin Grunt, Gloom Moth, Shroomer, Grudge Snail, Spiderling, Brood Mother | Mushroom King | Start |
| 1 | **The Old Cemetery** | Population: rising. | ×1 | 160 | Skeleton, Ghoul, Banshee, Zombie, Cave Bat, Wolf Runner, Goblin Shaman | Gravekeeper | *Out of the Woods* |
| 2 | **The Frostmarch** | Wind, ice, and things that fly. | ×1.4 | 230 | Goblin Grunt, Wolf Runner, Cave Bat, Wraith, Yeti, Frost Drake, Shield Bearer, Ice Golem | Frost Wyrm | Start |
| 2 | **The Sunken Ruins** | The tide took the city. The city is taking it out on you. | ×1.62 | 230 | Fishman, Spiderling, Knight Crab, Sky Jelly, Siren, Cave Bat, Wraith, Shield Bearer | Drowned Queen | *Wet Feet* |
| 3 | **The Ashen Wastes** | The ground itself burns. The locals call it a mild spring. | ×2.2 | 340 | Fire Imp, Wolf Runner, Wraith, Ash Warlock, Phoenix, Magma Brute, Brood Mother | Ashen Colossus | Start |
| 3 | **The Foundry** | Production never stopped. Nobody remembers what it produces. | ×2.45 | 340 | Cogling, Repair Drone, Saboteur, Steam Tank, Fire Imp, Shield Bearer, Ash Warlock | Forge Titan | *Roll Credits* |
| 4 | **The Abyss** | You looked into it. Now it has opinions. | ×4.9 | 580 | Void Spawn, Shade, Staring Eye, Tentacle, Wraith, Ash Warlock | Abyss Maw | Act 4 |
| 4 | **The Cathedral** | Service is at dawn. You are the offering. | ×4.7 | 580 | Zealot, Acolyte, Gargoyle, Fallen Paladin, Skeleton, Shield Bearer, Ghoul | Archbishop | *Look Who Blinked* |
| 5 | **The Heart** | Warm, wet and beating. It knew you would come; it left the light off. | ×6.4 | 800 | Nightmare, Parasite, Weeper, Clot, Shade, Void Spawn, Staring Eye | Heart of Dread | Act 5 |

## 21. Enemy list

HP is the base value before act, floor and wave scaling. Speed is in tiles per second. In the last column, a negative number is a weakness.

🪽 = flying.

| Enemy | Behaviour | HP | Speed | Armor | Leak damage | Mana | Resists |
|---|---|---|---|---|---|---|---|
| **Goblin Grunt** | Basic infantry. | 30 | 1.15 | 0 | 1 | 3 | – |
| **Wolf Runner** | Very fast. Resists slows. | 20 | 2.1 | 0 | 1 | 2 | – |
| **Orc Brute** | Slow and armored. Weak to slows. | 110 | 0.75 | 4 | 3 | 7 | – |
| **Goblin Shaman** | Periodically heals nearby enemies. | 50 | 1 | 0 | 1 | 6 | – |
| **Cave Bat** 🪽 | Flying: ignores the path. Only some towers can hit it. | 26 | 1.4 | 0 | 1 | 3 | – |
| **Shield Bearer** | Regenerating shield absorbs damage. | 60 | 0.95 | 2 | 2 | 6 | – |
| **Spiderling** | Tiny and quick. | 10 | 1.8 | 0 | 1 | 1 | – |
| **Brood Mother** | Bursts into spiderlings when killed. | 130 | 0.8 | 0 | 3 | 10 | – |
| **Sporeling** | Pops into spores that slow nearby towers. Adorable until inhaled. | 29 | 1.2 | 0 | 1 | 3 | – |
| **Shroomer** | Explodes when killed and stuns the towers around it. Kill it far from anything you love. | 125 | 0.75 | 0 | 3 | 7 | poison +40%, fire -20% |
| **Gloom Moth** 🪽 | Flying. Dodges a third of all direct hits. Was promised a lamp. | 24 | 1.25 | 0 | 1 | 3 | fire -30% |
| **Grudge Snail** | Its slime slows towers by the road until it dies. Hides in its shell when hurt; burns and poison get in anyway. | 110 | 0.62 | 3 | 3 | 8 | – |
| **Skeleton** | Falls apart, then gets back up once. Not if it dies while burning. | 25 | 1.1 | 0 | 1 | 3 | poison +50% |
| **Zombie** | Slow. When the meat gives up, the skeleton carries on alone. | 95 | 0.7 | 0 | 3 | 6 | poison +40%, fire -25% |
| **Ghoul** | Heals and sprints whenever something dies next to it. Catering is provided by you. | 62 | 1.2 | 0 | 2 | 5 | – |
| **Banshee** 🪽 | Flying. Her wailing slows every tower around her. Still off key after 300 years. | 34 | 1 | 0 | 1 | 5 | physical +15% |
| **Yeti** | Tough and regenerates health. | 170 | 1 | 3 | 3 | 9 | frost +30% |
| **Wraith** | Resists physical damage and blinks forward. | 85 | 1.25 | 0 | 2 | 6 | physical +40%, arcane -30% |
| **Frost Drake** 🪽 | Flying. Resists frost. | 100 | 1.15 | 0 | 2 | 7 | frost +60% |
| **Ice Golem** | Heavily armored. Weak to fire, resists frost. | 260 | 0.6 | 8 | 4 | 12 | frost +50%, fire -30% |
| **Fishman** | Pockets 10 mana if he reaches your base. Smells like the rest of his day. | 72 | 1.3 | 0 | 1 | 4 | frost +20% |
| **Knight Crab** | Its claws block 65% of hits from the front. Put towers where it has already been. | 165 | 0.85 | 4 | 3 | 9 | – |
| **Siren** | Sings allies 30% faster and washes their burns, slows and poison off. Shoot the soloist first. | 125 | 0.95 | 0 | 2 | 9 | arcane +20% |
| **Sky Jelly** 🪽 | Flying. Towers that hit it may get zapped, so a few big hits beat many small ones. | 92 | 0.95 | 0 | 2 | 7 | – |
| **Fire Imp** | Fast and immune-ish to fire. | 60 | 1.9 | 0 | 1 | 3 | fire +70% |
| **Magma Brute** | Massive armor, regenerates. Weak to frost. | 400 | 0.62 | 12 | 4 | 14 | fire +50%, frost -30% |
| **Ash Warlock** | Summons imps and shields itself. | 160 | 0.95 | 0 | 2 | 10 | arcane +30% |
| **Phoenix** 🪽 | Flying. Is reborn once at 50% health. | 160 | 1 | 0 | 2 | 10 | fire +90% |
| **Cogling** | Winds itself up: keeps getting faster until slowed or frozen. Warranty void. | 62 | 1.35 | 3 | 1 | 3 | poison +30% |
| **Steam Tank** | Its first 14 hits only knock plates off, however big. Send fast, small shots first. | 330 | 0.62 | 10 | 4 | 14 | poison +40%, arcane -15% |
| **Repair Drone** 🪽 | Flying. Shields everything below it. Unionized, so it never stops. | 115 | 1.1 | 2 | 2 | 9 | poison +30% |
| **Saboteur** | Throws a wrench into the nearest tower every few seconds and steals 15 mana if it gets through. | 135 | 1.2 | 0 | 2 | 9 | – |
| **Void Spawn** | Splits in two when killed, and each half splits once more. Please do not do the maths. | 95 | 1.2 | 0 | 1 | 2 | arcane +30% |
| **Staring Eye** 🪽 | Flying. Stuns the nearest tower by looking at it. Will win the staring contest. | 190 | 0.95 | 0 | 2 | 11 | – |
| **Tentacle** | Dives underground where nothing can hit it. Nobody has asked what it is attached to. | 340 | 0.8 | 0 | 4 | 13 | – |
| **Shade** | Fades out: physical damage barely touches it half of the time. Your shadow, but motivated. | 165 | 1.4 | 0 | 2 | 8 | arcane -20% |
| **Zealot** | His death heals and hurries everyone around him. He has been looking forward to it. | 120 | 1.3 | 0 | 1 | 4 | – |
| **Acolyte** | Prays a shield onto everyone nearby, never onto herself. Aim accordingly. | 175 | 0.95 | 0 | 2 | 10 | arcane +30% |
| **Gargoyle** 🪽 | Flying. Turns to stone when hurt and hangs there, rudely defying physics. Burns and poison ignore it. | 220 | 1 | 5 | 2 | 12 | – |
| **Fallen Paladin** | Shield blocks half of the hits from the front; allies around him borrow 5 armor. Fell, got up, sent an invoice. | 400 | 0.7 | 10 | 4 | 16 | frost +10%, arcane -15% |
| **Nightmare** | Faster every second until slowed, and it skips ahead. You were about to wake up anyway. | 150 | 1.2 | 0 | 2 | 5 | – |
| **Weeper** | Her tears heal everyone and wash off slows, burns and poison. It is not about you. It is a bit about you. | 260 | 0.9 | 0 | 2 | 11 | frost +30% |
| **Clot** | No single hit takes more than 8% of its HP. Many small hits; nobody ever sneezed a clot to death. | 480 | 0.7 | 0 | 4 | 15 | poison +20% |
| **Parasite** 🪽 | Flying. Sips your mana while it is near a tower and takes 15 more if it gets home. | 125 | 1.3 | 0 | 1 | 7 | – |

## 22. Boss list

"HP in battle" is the approximate HP at the end of its act at Ascension 0, before the small road-length adjustment.

🪽 = flying.

| Boss | Act | Form | Behaviour | HP in battle | Armor | Leak damage | Resists |
|---|---|---|---|---|---|---|---|
| **Orc Warlord** | 1 | First form | Summons grunts, calls brutes at 66% and 33% HP and runs when he starts losing. Has never won an argument quietly. | 4,500 | 6 | 12 | – |
| **Warlord's Ghost** | 1 | Later form | Too angry to stay dead. Blinks ahead, and physical damage goes through him while he fades. Use magic, fire or poison. | 1,300 | 0 | 10 | physical +15%, arcane -20% |
| **Mushroom King** | 1 | First form | Towers near him choke on spores. Drops shroomers at 66% and 33% HP. Rules by decomposition. | 5,200 | 3 | 12 | poison +50%, fire -15% |
| **Rot Bloom** | 1 | Later form | What grew out of the king. Barely moves, but regrows unless poisoned and breeds moths. Smells like victory, badly stored. | 1,300 | 0 | 10 | poison +20%, fire -30% |
| **Gravekeeper** | 1 | First form | Raises whatever you kill as skeletons and throws shovels at towers. Paid per head. | 5,200 | 4 | 12 | – |
| **Bone Colossus** | 1 | Later form | The whole graveyard in one coat. Its first 20 hits only break plates off, so hit often. Falls apart once unless burning. | 1,000 | 5 | 11 | poison +50%, fire -20% |
| **Frost Wyrm** 🪽 | 2 | First form | Flying. Freezes towers with its breath and calls drakes at half HP. Cold hands, colder everything else. | 4,100 | 0 | 14 | frost +60% |
| **Wyrm Lich** | 2 | Later form | Wings gone, grudge intact. Walks now, raises the dead and shields them. Weak to fire. | 1,700 | 5 | 12 | frost +60%, fire -20% |
| **Drowned Queen** | 2 | First form | Her tides wash minions forward and her guards sing at 66% and 33% HP. Never forgave the sea. Moved in anyway. | 7,500 | 3 | 14 | frost +30% |
| **Kraken** | 2 | Later form | Holds two towers at a time and dives under the road. The queen was only its hat. | 2,100 | 0 | 12 | frost +30%, fire -10% |
| **Ashen Colossus** | 3 | First form | Stomps towers silent, summons imps and calls a magma brute every quarter of its HP. Walks like rent is due. | 19,000 | 14 | 16 | fire +40% |
| **Colossus Core** | 3 | Later form | The heart got out. No armor, and it runs faster and faster until something slows or freezes it. | 4,600 | 0 | 12 | fire +50%, frost -25% |
| **Cinder God** 🪽 | 3 | Later form | Flying. Calls phoenixes and is reborn once. Somebody prayed to the furnace and it listened. | 4,100 | 0 | 14 | fire +60%, frost -15% |
| **Forge Titan** | 3 | First form | 40 plates to knock off before anything hurts. Assembles coglings as it walks and steam tanks every third of its HP. | 19,000 | 12 | 16 | fire +30%, poison +20% |
| **Titan Engine** | 3 | Later form | The part that was actually doing the work. Overheats towers around it and rebuilds its shield when left alone. | 4,400 | 4 | 12 | fire +40%, frost -20% |
| **Abyss Maw** | 4 | First form | Breeds void spawn and eats them to heal. Kill its snacks and it starves. | 54,300 | 8 | 16 | arcane +25% |
| **Maw Unbound** | 4 | Later form | Turned itself inside out. Burrows, splits in two at half HP and is somehow still hungry. | 11,900 | 0 | 13 | arcane +20%, fire -15% |
| **Void King** | 4 | Later form | Gets used to whatever hurts it most, so mix your damage. Drinks mana from nearby towers. Wears the crown ironically. | 11,500 | 0 | 15 | – |
| **Archbishop** | 4 | First form | Takes 55% less damage while any minion stands close. Silence the choir first, then him. | 32,500 | 6 | 16 | arcane +20% |
| **Seraph** 🪽 | 4 | Later form | Flying. Shielded whenever you stop hitting it, and it smites two towers at once. Six wings, no mercy, poor parking. | 9,400 | 0 | 13 | arcane +20%, poison -15% |
| **Heart of Dread** | 5 | First form | Its beat drives everything forward and its blood clots. Beats for you. Against you, mostly. | 67,400 | 6 | 16 | poison +20% |
| **Dread Twin** | 5 | Later form | Splits in two at 70% HP. Only the older one counts, and neither will tell you who that is. | 13,000 | 0 | 12 | – |
| **Dread, Actually** 🪽 | 5 | Later form | Flying. Learns to resist what hurts it most and stares down two towers at a time. The other ones were rehearsals. | 12,100 | 0 | 14 | – |
| **The Author** | 5 | Later form | Writes new enemies into the story, crosses out towers and edits away your effects. Was going to let you win in the next draft. | 13,800 | 0 | 15 | – |

## 23. Elite affixes

| Affix | Effect |
|---|---|
| **Armored** | +6 armor, +20% HP. |
| **Swift** | +35% speed. |
| **Regenerating** | Regenerates 3% HP per second. |
| **Shielded** | Regenerating shield worth 50% HP. |
| **Juggernaut** | Immune to freeze, resists slows, +30% HP. |
| **Splitting** | Bursts into spiderlings on death. |
| **Blinking** | Teleports forward every few seconds. |
| **Spiteful** | Explodes on death, stunning nearby towers. |
| **Thieving** | Drains mana near towers; steals 20 more if it leaks. |
| **Commanding** | Nearby allies move 35% faster. |
| **Undying** | Gets back up once with 40% HP, unless it dies burning. |
| **Plated** | The first 10 hits only break plates off. |
| **Adaptive** | Learns to resist the damage type that hurts it most. |
| **Vanishing** | Regularly disappears for a moment and cannot be targeted. |

## 24. Ascension levels

| Level | Adds |
|---|---|
| 1 | Enemies have 8% more HP. |
| 2 | Start with 5 less max HP. |
| 3 | Elite enemies gain an extra affix. |
| 4 | Battles grant 15% less gold. |
| 5 | Campfires heal 10% less. |
| 6 | Enemies move 6% faster. |
| 7 | Shop prices are 15% higher. |
| 8 | Start each battle with 20 less mana. |
| 9 | Bosses have 20% more HP. |
| 10 | Every leak deals 1 extra damage. |
| 11 | Bosses are 25% more likely to turn into something worse. |
| 12 | Tower drafts offer one card less. |
| 13 | Omens are more common, and every one of them is a curse. |
| 14 | Everything in battle costs 8% more mana. One loadout reroll less. |
| 15 | Dread: enemies have 12% more HP, bosses 15% more, and they rarely stay dead. |

## 25. Perks

Bought with Essence in the Sanctum.

| Perk | Effect | Levels | Essence per level |
|---|---|---|---|
| **Fortified Walls** | +4 max HP per level. | 3 | 20 / 40 / 70 |
| **War Chest** | +30 starting gold per level. | 3 | 15 / 35 / 60 |
| **Mana Well** | +15 starting mana in every battle per level. | 3 | 25 / 50 / 90 |
| **Fortune** | +4% chance of rare tower drafts per level. | 2 | 30 / 60 |
| **Herbalist** | Campfires heal +8% more per level. | 2 | 20 / 45 |
| **Scholar** | Tower drafts offer 1 extra choice. | 1 | 120 |
| **Heirloom** | Start every run with a random common relic. | 1 | 80 |
| **Second Thoughts** | +1 loadout reroll per level. | 3 | 25 / 55 / 100 |
| **Four-Leaf Tattoo** | +0.5 luck per level. | 3 | 40 / 80 / 140 |
| **Warm Soup** | Heal 1 HP after every won battle, per level. | 2 | 45 / 95 |
| **Wizard Calisthenics** | Powers recharge 6% faster per level. | 3 | 30 / 60 / 100 |
| **Aggressive Haggling** | Shop prices are 5% lower per level. | 2 | 30 / 65 |
| **Old Sketches** | Start with 1 random blueprint upgraded. | 1 | 110 |
| **Rigged Dice** | Event gambles are 5% likelier to pay, per level. | 2 | 35 / 75 |

## 26. Achievements

Hidden achievements are marked 🔒 **(spoilers)**.

### Progress

| Achievement | How | Unlocks | Essence |
|---|---|---|---|
| **First Blood** | Win your first battle. | Training Dummy Named Gary (relic) | 5 |
| **Out of the Woods** | Beat the boss of act 1. | The Old Cemetery (area) | 10 |
| **Halfway to Nowhere** | Beat the boss of act 2. | Isolde, The Winter Widow (hero) | 10 |
| **Wet Feet** | Beat the boss of act 2 four times. | The Sunken Ruins (area) | 15 |
| **Roll Credits** | Win a run. That was the whole game, surely. | The Foundry (area) | 25 |
| **It Goes Deeper** | Win two runs. The floor gives way: act 4 is open. | **Act 4** | 30 |
| **Look Who Blinked** | Beat the boss of act 4. | The Cathedral (area) | 30 |
| **Heart to Heart** | Win seven runs and beat the act 4 boss twice. Act 5 is open. | **Act 5** | 50 |
| **The End (Draft)** | Beat the boss of act 5. | Forbidden Snack (relic) | 75 |
| **Habit Forming** | Win 10 runs. | Box That May Contain a Cat (relic) | 60 |
| **Send Help** | Win 30 runs. Go outside. We will hold the gate. | – | 150 |
| **The Usual, Please** | Set out on 12 runs. | Tip Jar (relic) | 15 |
| **Pest Control** | Defeat 6,000 enemies in total. | Static Sock (relic) | 15 |
| **Extinction Event** | Defeat 75,000 enemies in total. | – | 100 |
| **Local Tourism** | Beat the bosses of the Greenwood, the Hollow and the Old Cemetery. | Plague Flask (relic) | 20 |
| **Frequent Traveller** | Beat the boss of every biome there is. | – | 120 |
| **Curiosity** | Walk into 25 unexpected events. | Itemised Curse (relic) | 15 |
| **Bad Weather** | Beat 6 acts under a cursed omen. | Misprinted Horoscope (relic) | 20 |
| **Home Improvement** | Build 3,000 towers in total. | – | 30 |

### Heroes

| Achievement | How | Unlocks | Essence |
|---|---|---|---|
| **Some Assembly Required** | Have 15 towers standing at the same time. | Cog, The Tinkerer (hero) | 10 |
| **Second Opinion** | Deal 40,000 poison damage in total. | Morrow, The Plague Doctor (hero) | 10 |
| **One More Card** | Reroll 15 loadout cards in total. | Jack, The Card Sharp (hero) | 10 |
| **He Was Watching** | Lose 5 runs. | Mortis, The Grave Keeper (hero) | 10 |
| **Between the Eyes** | Land 2,500 critical hits in total. | Sylva, The Huntress (hero) | 10 |
| **Heavy Pockets** | Hold 650 gold at once. | Midas, The Gilded King (hero) | 10 |
| **Vigorous Finger Wiggling** | Cast 150 powers in total. | Nyx, The Void Witch (hero) | 10 |
| **Gate Closed** | Win a run as Rowan, the Last Warden. | Borrowed Shell (relic) | 25 |
| **Warm Regards** | Win a run as Pyra, the Ember Witch. | Single Birthday Candle (relic) | 25 |
| **Cold Shoulder** | Win a run as Isolde, the Winter Widow. | Unsentimental Ice Pick (relic) | 25 |
| **Within Tolerances** | Win a run as Cog, the Tinkerer. | Crypt Lease (relic) | 25 |
| **The Patient Lived** | Win a run as Morrow, the Plague Doctor. | Friendly Mold (relic) | 25 |
| **House Always Loses** | Win a run as Jack, the Card Sharp. | Loaded Dice (relic) | 25 |
| **Dead Last** | Win a run as Mortis, the Grave Keeper. | Reap (power) | 25 |
| **Shot in the Dark** | Win a run as Sylva, the Huntress. | Shark Tooth (relic) | 25 |
| **Worth Every Penny** | Win a run as Midas, the Gilded King. | Life Insurance (Fine Print) (relic) | 25 |
| **Void Where Prohibited** | Win a run as Nyx, the Void Witch. | Black Hole (power) | 25 |
| **Trust Issues** | Win as Rowan with no more than 6 blueprints. | Rowan, The Oathbreaker (hero) | 30 |
| **Smoke Inhalation** | Win as Pyra with 10 HP or less. | Pyra, Already on Fire (hero) | 30 |
| **Broken Glass** | Win as Isolde after shattering 80 enemies in the run. | Isolde, The Thaw (hero) | 30 |
| **Mass Production** | Win as Cog after building 200 towers in the run. | C.O.G., Version 9.0 (hero) | 30 |
| **Self-Isolation** | Win as Morrow without setting foot in a shop. | Morrow, Patient Zero (hero) | 30 |
| **The Cards You Hold** | Win as Jack without rerolling a single card. | Jack, All In (hero) | 30 |
| **Revolving Door** | Win as Mortis after letting 40 enemies through in the run. | Mortis, The Unburied (hero) | 30 |
| **Eyes Closed** | Win as Sylva after landing 2,000 critical hits in the run. | Sylva, The Blind Archer (hero) | 30 |
| **Pathological Thrift** | Win as Midas without spending any gold in shops. | Midas, The Repossessed (hero) | 30 |
| **Hands in Pockets** | Win as Nyx without casting a single power. | Nyx, The Eclipse (hero) | 30 |
| **No Witnesses** | Win a run as Rowan, the Oathbreaker. | Minimalist Manifesto (relic) | 45 |
| **Controlled Burn** | Win a run as Pyra, Already on Fire. | Small Angry Sun (relic) | 45 |
| **Spring Cleaning** | Win a run as Isolde, the Thaw. | Frostbitten Finger (relic) | 60 |
| **Does Not Compute** | Win a run as C.O.G., Version 9.0. | Confetti Cannon (relic) | 45 |
| **Herd Immunity** | Win a run as Morrow, Patient Zero. | Full Set of Dentures (relic) | 45 |
| **Read Them and Weep** | Win a run as Jack, All In. | Wish (power) | 45 |
| **Not Today, Either** | Win a run as Mortis, the Unburied. | Reaper's Post (tower) | 45 |
| **Blind Luck** | Win a run as Sylva, the Blind Archer. | The Last Laugh (relic) | 45 |
| **Debt Free** | Win a run as Midas, the Repossessed. | Ledger That Bites (relic) | 45 |
| **Total Eclipse** | Win a run as Nyx, the Eclipse. | Moon Panel (relic) | 45 |
| **Ensemble Cast** | Win with 6 different heroes. | The Understudy's Script (relic) | 60 |
| **Everybody Lives** | Win with all 20 heroes. Put this one on your gravestone. | – | 500 |
| **Teacher's Pet** | Raise a hero to full mastery. | – | 60 |

### Bosses

| Achievement | How | Unlocks | Essence |
|---|---|---|---|
| **Plot Twist** | See a boss refuse to stay dead. | Small Doll of You (relic) | 15 |
| **Nesting Dolls** | Beat a boss that changes shape twice in one battle. | Heart, Slightly Used (relic) | 40 |
| **Not a Scratch** | Beat two boss battles without a leak in the same run. | Guillotine (relic) | 20 |
| **Cold Reception** | Kill a boss with 6 frost towers standing. | Cryo Mortar (tower) | 25 |
| **Less Is Morgue** | Win a boss battle without ever having more than 6 towers standing. | – | 40 |
| **Calamari** | Kill the Kraken. | – | 20 |
| **God-Shaped Hole** | Kill the Cinder God. | – | 40 |
| **Regime Change** | Kill the Void King. | Gravity Well (tower) | 50 |
| **Middle Management** | Kill 100 bosses in total. | – | 60 |

### Towers

| Achievement | How | Unlocks | Essence |
|---|---|---|---|
| **Green Thumb** | Kill a boss with 8 nature towers standing. | World Tree (tower) | 40 |
| **Staring Contest** | Kill a boss with 5 void towers standing. | The Eye (tower) | 50 |
| **Balanced Diet** | Deal 4,000 damage of every type in one run. | Rainbow Sticker (relic) | 20 |
| **Arson, Technically** | Deal 60,000 fire damage in one run. | Inferno Core (relic) | 25 |
| **Industrial Action** | Kill a boss with 12 tech towers standing. | Railgun (tower) | 25 |
| **Everything Must Go** | Sell 10 towers in one battle and still win it. | Eviction Notice (relic) | 20 |
| **Mark My Words** | Own 5 blueprints at Mk III. | Sage's Codex (relic) | 25 |
| **Stock Settings** | Win a run without a single upgraded blueprint. | The Author's Red Pen (relic) | 75 |
| **Stone Age** | Win a run dealing nothing but physical damage. | – | 75 |
| **Old Reliable** | Defeat 4,000 enemies with Arrow Towers in total. | Chewed Copper Wire (relic) | 20 |

### Powers

| Achievement | How | Unlocks | Essence |
|---|---|---|---|
| **Group Discount** | Defeat 15 enemies with a single cast. | Time Stop (power) | 25 |
| **Problem Solved** | Defeat 30 enemies with a single cast. | Armageddon (power) | 50 |
| **Carpal Tunnel** | Cast 1,000 powers in total. | Starfall (power) | 40 |
| **Button Masher** | Cast 20 powers in one battle. | Black Market Kidney (relic) | 20 |

### Relics

| Achievement | How | Unlocks | Essence |
|---|---|---|---|
| **Not a Hoarder** | Own 15 relics at once. You can stop whenever you want. | Cracked Mirror (relic) | 20 |
| **Matching Set** | Complete a relic set. | – | 40 |
| **Fashion Week** | Have two relic sets completed at once. | – | 80 |
| **Legend Has It** | Own 3 legendary things at once. | – | 100 |
| **Severance Package** | Own 4 boss relics at once. | War Drum (relic) | 40 |
| **Pulled It!** | Get an epic or better card in your loadout and win with it. | – | 40 |
| **Travel Light** | Win a run owning no more than 4 relics. | – | 60 |

### Challenge

| Achievement | How | Unlocks | Essence |
|---|---|---|---|
| **Slightly Worse** | Win at Ascension 1. | – | 15 |
| **Considerably Worse** | Win at Ascension 3. | War Beacon (tower) | 30 |
| **Acquired Taste** | Win at Ascension 5. | Cursed Vault (tower) | 50 |
| **Why Are You Like This** | Win at Ascension 8. | – | 80 |
| **Double Digits** | Win at Ascension 10. | – | 120 |
| **Cursed, Obviously** | Win at Ascension 13. | – | 180 |
| **Dread Itself** | Win at Ascension 15. There is nothing above this. Yet. | – | 300 |
| **Nothing to Report** | Finish two whole acts of one run without a single leak. | Gold Rush (power) | 30 |
| **The Perfect Crime** | Win a run without a single leak. | – | 200 |
| **Impatient** | Call 4 waves early in one battle and win it. | Fire Drill Manual (relic) | 20 |
| **Overkill** | Deal 2,500 damage in a single hit. | Alchemist Lab (tower) | 25 |
| **Geological Event** | Deal 10,000 damage in a single hit. | – | 100 |
| **Suspicious** | Win 5 runs in a row. | Void Obelisk (tower) | 75 |

### Secret

| Achievement | How | Unlocks | Essence |
|---|---|---|---|
| **Speedrun (Wrong Category)** 🔒 | Lose a run before winning a single battle. | Grave Dirt (relic) | 10 |
| **So Close** 🔒 | Lose to an act 3 boss, or a later one. | – | 25 |
| **Open House** 🔒 | Let 15 enemies through in one battle and win it anyway. | Worry Stone (relic) | 15 |
| **Photo Finish** 🔒 | Win a run with exactly 1 HP left. | – | 77 |
| **Exact Change** 🔒 | Finish a run with exactly 77 gold. | – | 77 |
| **Nothing Left to Lose** 🔒 | Win as Mortis, the Unburied, with 1 max HP. | – | 100 |
| **Author's Note** 🔒 | Defeat The Author. He did not see it coming, which is odd. | – | 250 |
| **Careful What You Wish For** 🔒 | Make 10 wishes. | – | 50 |

---

# The project

## 27. How it is built

- **Plain Java 21, no libraries.** The window, the interface, the sound and even the JSON reader are custom code.
- **All content is data.** Towers, enemies, relics and events live in JSON files in [`src/main/resources/data`](../src/main/resources/data). A new tower using existing attack types needs no programming, only an entry there, a sprite and a translation.
- **Rules are separate from graphics.** The battle runs without a window, which is how the bot can play hundreds of battles in seconds.
- **Fully repeatable.** The same seed and the same actions always give the same result.
- **Generated art and sound.** Sprites come from Python scripts in `tools/art`, and the music and effects are synthesised by the game.

| Command | Purpose |
|---|---|
| `./build.sh` | Build the game |
| `java -jar build/TwiceCursed.jar` | Play |
| `... --verify-determinism` | Check that replays match |
| `... --check-progression` | Check that everything can be unlocked |
| `... --balance-report 30` | Let the bot test battle difficulty |
| `... --simulate-runs 20 all unlock-all` | Let the bot play full runs |

Note: [DOCUMENTACAO.md](../DOCUMENTACAO.md) and the lower half of the README still describe version 2 (11 towers, 3 bosses). The short content contract for version 3 is [DESIGN.md](DESIGN.md).

## 28. Name ideas

**Decided: the game is now called Twice Cursed.** The notes below were written before that, when it was still Tower Rogue.

**The old name had a problem.** [*Rogue Tower*](https://store.steampowered.com/app/1843760/Rogue_Tower) is an established roguelike tower defense on Steam. *Tower Rogue* is the same two words reversed, so players searching for your game will find that one.

What makes this game different is its personality: grim jokes, towers with faces, twisted heroes, and bosses that come back as something worse. The name should sell that.

| Name | Why it fits | Watch out for |
|---|---|---|
| ⭐ **Dreadgate** | Short and easy to remember. You defend a gate, and Dread is the final boss | Several Steam games start with "Dread" |
| ⭐ **It Gets Worse** | The joke *is* the mechanic: bosses transform, heroes twist, Ascension punishes | A common phrase, so hard to search for; needs a subtitle |
| ⭐ **Towers & Teeth** | Matches the art, where many towers have faces and mouths | Sounds lighter than the late game |
| **Wardens of Dread** | Clear fantasy, includes the heroes | More generic |
| **Last Gate Standing** | A pun that explains the goal | *Holdline: Last Gate* is a similar upcoming title |
| **Gloomgate** | Good mood, one word | Close to *Gloomgrave*, a roguelike dungeon crawler on Steam |
| **Dread, Actually** | Already the name of your secret final form, and funny | A parody title; spoils the boss |
| **The Understudy** | Bosses replaced by other bosses; fits The Author | Does not say "tower defense" |
| **Nobody Gets Through** | Says exactly what you do | Long |
| **Hold the Rotten Gate** | Strong image, very searchable | Long |

**Recommendation: _Dreadgate_**, with the subtitle *"a roguelike tower defense where it gets worse"*. It is short, has a link to the story, and the subtitle keeps the joke.

I ran a quick web search for the first six names and found no game with exactly those titles. The last four were not searched. None of this is a trademark check, so search Steam, itch.io and a trademark database before committing.

## 29. New in alpha 3.2

This part covers everything added after the sections above were written. The data files are the source of truth; numbers can change with balancing.

### Paths and endings

1. **Act 4** opens after your first win.
2. **The Crossroads** appears at the end of act 4 once its boss has been beaten 3 times: the **Ascent** to the Spire (heaven ending) or the **Descent** to the Pit (hell ending). You can also walk away and take the normal win.
3. **The Bleeding Door** joins the Crossroads after both of those endings and leads to the Heart (lore ending).
4. **The keys:** after the lore ending, the rare **Gatekeeper** elite (acts 2-3) and the **Locked Door** event (acts 2-4) each give a key half. Holding both after an act 5 boss opens **the Margin** (act 6) and the **true ending**.

### Battle changes

- At most 2 towers of each type standing at once.
- A boss that reaches the castle deals its leak damage once, then stays at the gate and hammers the castle every second (more in later acts and for later forms) until it dies or the castle falls. Freezing or holding it pauses the blows; towers keep shooting it there.
- More waves per battle; obstacles can be cleared with mana (cost rises per act and per rock cleared).
- Flyers follow their own wavering route.
- Warded enemies only take one kind of damage; carriers release enemies when they die. Battles only send wards your towers or powers can answer.

### Other systems

- **Tower mastery:** XP per tower type, skins at levels 3, 6 and 10.
- **Developer mode:** Settings → Developer (password). F1 opens the dev panel. Runs touched by it are marked dev.
- **Import save:** Settings → Import save, then pick the old game folder or a save folder.
- **Hidden achievements** show a hint instead of their goal.
- **Tweaking:** see [TWEAKING.md](TWEAKING.md).

### New towers

| Tower | Rarity | Locked | What it does |
|---|---|---|---|
| Scarecrow | common |  | Flyers in range are pulled down for 1.5s, so towers that cannot hit air can hit them. Slows 25% and pokes for 2 every 0.5s. |
| Tar Pit | common |  | During waves spills tar on the road in range (up to 3 puddles, 12s): 40% slow. Fire hits or burning enemies ignite a puddle: 12 fire damage/s for 4s plus burn. Every third puddle lights itself. |
| Piggy Bank | common |  | Saves 4 mana every 5s during waves. A won battle pays 1 gold per 25 mana saved. Selling it smashes it: the saved mana comes back. |
| Snowman | common |  | Cold aura: 2 frost damage every 0.5s and a 20% slow. An enemy that stays in the cold for 2.5s freezes for 1.2s. |
| Black Cat | common | yes | 25% crit for x2.5. Each hit has a 10% chance of odd luck: freeze 1.2s, +30% damage taken for 4s, +3 mana, a second hit, or a 1.5-tile push back. |
| Bell Tower | uncommon |  | Rings every 2.2s: 14 damage to everything in range and a 0.6s stun (bosses: a third). |
| Catapult | uncommon |  | Lobs boulders 6 tiles: 34 explosive damage in a 1.0 radius every 3s. Cannot aim closer than 1.8 tiles or at flying enemies. |
| Mine Cart | uncommon |  | Sends a cart rolling back up the nearest road: 30 explosive damage to every enemy it runs over, then blows up for 45 in a 0.9 radius. Every 3s, one cart at a time. Ground only. |
| Owl Nest | uncommon |  | Sniper with 5.5 range: 38 damage every 2s, double against flyers, which it hunts first. |
| Acid Geyser | uncommon | yes | Every 2.8s marks the densest group in range; 0.6s later it erupts: 22 poison damage in a 1.0 radius, strips 1 armor for good and shreds 2 more for 4s. Ground only. |
| Mirror Shrine | rare | yes | No attack. Every attack of an adjacent tower throws a reflected copy at another enemy nearby for 40% of its damage. |
| Clay Forge | rare |  | During waves, every 5s sends a clay golem up the nearest road (2 at a time). Golems stop the enemies they meet, punching all of them for 14 every 0.5s, and break after 3s of blocking (bosses smash through). |
| Storm Rod | rare |  | Zaps the nearest enemy for 18 every 0.6s, jumping to 1 more. Two rods up to 5.5 tiles apart close a lightning fence: everything crossing the line takes 18 per zap. Ground only. |
| Wishing Well | rare |  | +3 mana every 6s during waves. Every wave cleared: +1 gold, then a coin: 50% chance of +15 mana, 8% jackpot of 5x the gold instead. |
| Tentacle Pit | rare |  | Every 2.2s grabs the 2 leading enemies in range: 28 damage, then drags them 1.6 tiles back over 0.6s. Each drag on the same enemy is weaker. Ground only. |
| Bone Organ | epic |  | Plays notes at one enemy: 16 damage every 0.8s. Every 4th note is a chord that hits everything in range for double damage. |
| Necro Totem | epic | yes | Bolts one enemy for 22 every 1.2s. Ground enemies dying in range rise as skeletons (up to 4) that walk back up the road, stop enemies and hit all of them for 22 every 0.5s until they break (2.5s of blocking). |
| Moon Altar | epic | yes | Day on odd waves: towers in range attack 30% faster. Night on even waves: they deal 40% more damage. The altar strikes everything in range every 1.6s: 30 damage by day, 45 by night. |
| Hydra | legendary | yes | Each head spits at a different enemy: 22 poison damage every 0.9s plus poison (4/s for 3s). Starts with 2 heads and grows one for every wave cleared, up to 5. |
| Dragon Egg | legendary | yes | Does nothing until 2 waves are cleared, then hatches: a dragon circles it breathing fire, 34 damage in a 0.8 radius every 0.5s plus burn (6/s for 3s). Grows 8% stronger every wave cleared. |

### New heroes

| Hero | Title | Playstyle |
|---|---|---|
| Bram | The Bell-Ringer | A monk who keeps time for the whole battlefield. Every 12s the bell slows every enemy by 35% for 2s. Support towers are 25% stronger. |
| Vex | The Goblin Alchemist | Mixes first, asks never. Poison stacks 3 higher, poisoned enemies burst into a toxic cloud when they die, and every event gamble is 8% likelier to go well. |
| Tilda | The Clockwork Girl | Wound tight and getting tighter. Towers attack 4% faster each wave of a battle (max 40%). Tech towers deal +15% damage. |
| Ash | The Fallen Angel | Fell once, broke nothing important. Light and fire towers deal +20% damage, she heals 3 HP after every battle, and once per battle a fatal leak leaves her at 6 HP. |
| Bram | The Cracked Bell | The bell cracked and nobody told him. Every 8s it freezes every enemy for 1.2s, but a random tower stops for 3s too. Towers deal +10% damage. |
| Vex | The Fumigator | Everything is poison if you try hard enough. Poison stacks 5 higher and poison towers deal +30% damage, but every other tower deals 25% less. |
| Tilda | Unwound | Runs down instead of up. Towers attack 50% faster in the first wave and 5% slower with each wave after it. Every 20s two towers seize up for 2s. |
| Ash | The Risen | Rose from the Pit with the wrong wings. Towers deal +1% damage per missing HP (max 60%), death needs three tries per battle, and campfires heal her only half as much. |

### New areas

| Area | Act | Path |
|---|---|---|
| The Mire | 2 | any |
| The Carnival | 3 | any |
| The Spire | 5 | heaven |
| The Pit | 5 | hell |
| The Margin | 6 | true |

### New enemies and bosses

| Name | Boss | Flying | Notes |
|---|---|---|---|
| Nesting Doll |  |  | Two dolls inside, and two more in each of those. Every layer is smaller and faster. Grandmother's favourite. |
| Middle Doll |  |  | Two small dolls rattle inside and leave at a run when it cracks. |
| Smallest Doll |  |  | Nothing inside. It checked, and has been running ever since. |
| War Wagon |  |  | Three grunts and two wolf runners inside. Below half HP the horses bolt and it goes 70% faster. No seat belts. |
| Walking Coffin |  |  | A zombie and two skeletons climb out when it breaks. Let it die burning and only ash does. Nobody paid for the handles. |
| Bloat Toad |  |  | Bursts and spits three whole fishmen 2.5 tiles down the road. They are fine. They are used to it. |
| Hive Golem |  |  | Two moths fly out for every quarter of its HP it loses. Bring something that can look up. |
| Void Womb |  |  | One void spawn inside, and another every 5 seconds, up to 5. Kill it early or meet the family. |
| Rubble Knight |  |  | Arrows, fire and curses bounce off the rocks. Only an explosion takes him apart. |
| Wax Widow |  |  | Sealed in wax since the funeral. Only fire gets through, and she has been avoiding candles. |
| Glass Knight |  |  | Only frost can crack him. Freeze him and anything will do, preferably something heavy. |
| Hollow Saint |  |  | There is nobody in there to hurt. Arcane damage hurts him anyway. |
| Rust Idol |  |  | Two tons of iron that fears nothing but poison. It eats the rust. It is mostly rust. |
| Sporeling |  |  | Pops into spores that slow nearby towers. Adorable until inhaled. |
| Grudge Snail |  |  | Its slime slows towers by the road until it dies. Hides in its shell when hurt; burns and poison get in anyway. |
| Fire Imp |  |  | Fast and immune-ish to fire. |
| Magma Brute |  |  | Massive armor, regenerates. Weak to frost. |
| Cogling |  |  | Winds itself up: keeps getting faster until slowed or frozen. Warranty void. |
| Zealot |  |  | His death heals and hurries everyone around him. He has been looking forward to it. |
| Gargoyle |  | yes | Flying. Turns to stone when hurt and hangs there, rudely defying physics. Burns and poison ignore it. |
| Fallen Paladin |  |  | Shield blocks half of the hits from the front; allies around him borrow 5 armor. Fell, got up, sent an invoice. |
| Nightmare |  |  | Faster every second until slowed, and it skips ahead. You were about to wake up anyway. |
| Clot |  |  | No single hit takes more than 8% of its HP. Many small hits; nobody ever sneezed a clot to death. |
| Leech |  |  | Towers that hit it directly attack 30% slower for a while, and it drinks a little. Splash and damage over time do not get bitten. Not a doctor. |
| Bog Frog |  |  | Crouches, then leaps two tiles ahead. Slowed or frozen, it just flops. Ribbit, legally. |
| Mosquito |  | yes | Flying. A quarter of direct hits miss it, and it takes 5 mana if it gets home. You will hear it in your sleep. |
| Bog Lurker |  |  | Dives into the mud now and then (only damage over time reaches it there) and leaves sludge that slows towers nearby. Smells like it looks. |
| Bog Hag | yes |  | Leaves sludge that slows towers, sends leeches ahead and ducks into the bog. At half health her frogs come. She says the mire is lovely this time of year. |
| The Bog Maw | yes |  | The bog itself, with a mouth. Leaps ahead (slow it and it flops), swallows its own minions to heal and slows towers that hit it. Starve it. |
| Clown |  |  | Juggles: throws the closest ally on the ground two tiles ahead, where it lands dizzy. Kill the clown first; it is what he would want. |
| Balloon |  | yes | Flying. Pops into three little balloons. Somebody's birthday is ruined. |
| Strongman |  |  | The first 6 hits only knock his medals off, however big they are. Bring rapid fire. He lifts, bro. |
| Mime |  |  | Fades out every few seconds (physical hits mostly pass through; magic does not) and at half health becomes two mimes. Says nothing. Means it. |
| Ringmaster | yes |  | Throws his performers ahead, keeps new acts coming and makes everyone hurry. Ladies, gentlemen, and you. |
| The Big Top | yes |  | The tent got up and walked. Lets clowns out for every fifth of its health it loses and shrugs off hits from the front. The show must go on. It will not stop. |
| The Grin | yes | yes | Flying. A third of your shots miss, it skips ahead and splits off a copy when hurt. Nobody remembers hiring it. |
| Angel |  | yes | Flying. Its shield faces the castle: hits from ahead lose 60%. Build behind it. Halo sold separately. |
| Chorister |  |  | Sings everyone around back to health, louder with every chorister nearby. Poison ruins the high notes. |
| Cherub |  | yes | Flying. Chubby, quick, and wraps allies nearby in light that soaks damage. Do not pinch its cheeks. |
| Virtue |  |  | Heavy, holy and shielded whenever you stop hitting it. Rises once more at 40% when it falls. |
| Archon | yes |  | First of the Host. Its shield faces the castle, it shields its retinue and keeps angels on call. Go around it. |
| Ophan | yes | yes | Flying. A wheel of wings and eyes: stares down three towers at a time and relights its shield whenever you pause. Do not make eye contact. Any of them. |
| The Radiance | yes | yes | Flying. The light at the top of the stairs. Blesses itself so only one kind of damage hurts, hides behind its host and blinds the towers around it. Heaven is real; it is just not on your side. |
| Snatcher Imp |  |  | Grabs the most wounded ally near it and runs it two tiles ahead, out of sight for a moment. Your towers lose their target; it keeps the change. |
| Chain Devil |  |  | Direct hits are shared with every chain devil close by. Splash hits all of them in full. They come in sets. |
| Hellhound |  |  | Faster every second until slowed, and eats the fallen to heal and sprint. Fire is home cooking. |
| Cinder Bat |  | yes | Flying. Bursts on death and stuns the towers around. Shoot it down far from home. |
| The Jailer | yes |  | Keeper of the chains. Hides behind his devils, lends them armor and shackles two towers with a look. The keys are not on him. |
| Hellmouth | yes |  | A gate with teeth. Spits out the damned, swallows them back to heal and roars towers silent. Do not feed it. |
| The Adversary | yes |  | The one under everything. Learns what hurts it, splits in two at half health, makes towers nearby sluggish and drags its wounded out of your sights. It was expecting you. It is always expecting you. |
| Ink Blot |  |  | Splits into two smaller blots when it dies, twice, and splatters the towers around, slowing them. Blot responsibly. |
| Crossed Out |  |  | Struck out, it lies on the page for 2 seconds and comes back at 60%, unless the last word was arcane or a critical hit. Editors hate this one trick. |
| Footnote |  |  | Takes 75% less damage while it stays close to something of another kind. Read it after the main text. Everyone does. |
| Paragraph |  |  | A wall of text. Carries three footnotes and lets them out when it finally ends. |
| Erratum |  | yes | Flying. A correction that keeps moving: it skips ahead and, now and then, only one kind of damage gets through. |
| The First Draft | yes |  | Everything that was cut. Writes rejected enemies back in, slows the towers around it, and every quarter of its health adds another paragraph. |
| The Reader | yes |  | It turned every page to get here. Learns what hurts it, stares down towers, lets only one kind of damage through now and then and flips back to its favourite parts. It has been watching you the whole time. |
| The Gatekeeper |  |  | Rare. Carries half of a key and will not hand it over. Armoured, shielded, in no hurry. |
