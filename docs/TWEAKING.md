# Tweaking the numbers / Ajustando os números

Every gameplay number lives in `src/main/resources/data/*.json` (JSON with `//` comments).
Todo número de jogo fica em `src/main/resources/data/*.json` (JSON com comentários `//`).

## Where the numbers live / Onde ficam os números

| File / Arquivo | What / O quê | Common tweaks / Ajustes comuns |
|---|---|---|
| `towers.json` | cost, stats (damage, cooldown, range...), in-battle `upgrades`, the two `branches`, rarity | `"damage": 8` -> `10`; `"cost": 50` -> `45`; a branch's `mods` |
| `enemies.json` | base hp, speed, armor, resist, `leak`, abilities (`becomes` = boss forms with `chance` and form `weight`) | `"hp": 30` -> `36`; `"speed": 1.1`; a boss form's `"weight"` |
| `acts.json` | per biome: waves per encounter, threat budget (`budgetBase`, `budgetPerWave`, `budgetPerFloor`), `hpMult`, `manaMult`, `startMana`, `rocks`, enemy `pool` (cost, weight, minWave, minFloor), elites, bosses | `"weight"` of a pool entry; `"startMana"`; `"floors"` |
| `balance.json` `battle` | wave clear mana, sell refund, status stack caps, runes | `"sellRefund": 0.7` |
| `balance.json` `siege` | castle HP per second of a boss at the gate (per act, per form) | `"dps": 1.2` |
| `balance.json` `killMana` | kill mana by act and the falloff after many kills in one battle | `"freeKills": 45` |
| `balance.json` `battlefield`, `flight`, `waves`, `wards` | obstacle density and clearing cost, flyer route wobble, wave budgets and hp per wave, warded enemy odds per act | `"rockNear"`; `"chance": [0.35, ...]` |
| `balance.json` `run`, `loadout`, `rewards`, `shop`, `essence`, `ascension` | rest/act healing, omen chance, loadout cards and rarity `weights` `[common, uncommon, rare, epic, legendary]`, gold rewards, draft `rarityWeights`, pity, prices, essence per floor/elite/boss, ascension levels | `"weights": [58, 28, 11, 2.6, 0.4]`; `"omenChance": 0.6` |
| `relics.json`, `powers.json`, `sets.json`, `omens.json`, `perks.json`, `characters.json` | item effects, rarities, power cooldown/mana, hero HP/gold/luck/rerolls, Sanctum perk prices | `"manaCost"`, `"cooldown"`, `"luck"` |
| `events.json` | choices and outcomes; `gamble` has `chance` with `win` / `lose` branches | `"chance": 0.5` -> `0.45` |
| `achievements.json` | `conditions` (`scope`, `stat`, `min`/`max`), `unlocks`, `essence`, `hidden` + `hint` | `"min": 1000` -> `500` |
| paths / caminhos | path unlock counts and the route rules are in `balance.json` (see its comments) and `acts.json` | |

Example / Exemplo: make the Arrow Tower stronger / deixar a Torre de Flechas mais forte:
```
"stats": { "damage": 8, ... }   ->   "stats": { "damage": 9, ... }
```
Example / Exemplo: fewer legendaries in the loadout / menos lendários no recrutamento:
```
"loadout": { ..., "weights": [58, 28, 11, 2.6, 0.4] }  ->  [58, 28, 11, 2.6, 0.2]
```

## Check your change / Conferir a mudança

```
./build.sh                                              # compile + copy data
java -jar build/TwiceCursed.jar --check-progression     # every unlock is reachable / todo desbloqueio é alcançável
java -jar build/TwiceCursed.jar --balance-report 20     # bot battles per act / batalhas do bot por ato
java -jar build/TwiceCursed.jar --simulate-runs 50      # whole runs by the bot / runs inteiras pelo bot
java -jar build/TwiceCursed.jar --verify-determinism    # must print "deterministic" / deve imprimir "deterministic"
```
A data mistake stops the game at startup with the file and id. / Um erro nos dados para o jogo na abertura, com arquivo e id.

## Reload data without restarting / Recarregar sem reiniciar

EN: Unlock dev mode (Settings > Developer, owner's password), press F1 (or the DEV tab), tab **Data**, **Reload data**.
It reads `src/main/resources/data` when the game was started from the project folder (or the folder in
`-Dtowerrogue.data=<folder>`), otherwise the copy inside the jar. Everything is validated first: on any error
the messages are listed and the old data stays in use. New definitions apply from the next battle; a run in
progress keeps its balance numbers until the next run. The **RNG lab** tab then shows whether the odds you set
are what the game really rolls (measured vs expected, chi-square, same-seed check).

PT: Desbloqueie o modo dev (Configurações > Desenvolvedor, senha do dono), aperte F1 (ou a aba DEV), aba
**Dados**, **Recarregar dados**. Ele lê `src/main/resources/data` quando o jogo foi aberto da pasta do projeto
(ou a pasta em `-Dtowerrogue.data=<pasta>`); senão, a cópia dentro do jar. Tudo é validado antes: com qualquer
erro, as mensagens aparecem e os dados antigos continuam valendo. As novas definições valem a partir da próxima
batalha; uma run em andamento mantém os números de balanço até a próxima run. A aba **Laboratório de RNG** mostra
se as chances que você colocou são as que o jogo sorteia de verdade (medido x esperado, qui-quadrado, mesma seed).
