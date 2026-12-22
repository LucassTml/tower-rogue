# Twice Cursed: development

Everything about building, checking and changing the game lives here; the [README](../README.md) is for players.
Twice Cursed is plain **Java 21** with Swing and **no dependencies**. The Java package (`io.github.lucasstml.towerrogue`)
and the save folder (`~/.towerrogue`) keep the project's old name.

## Build and run (English)


Requires **JDK 21+**.

```bash
./build.sh          # or .\build.ps1 on Windows
java -jar build/TwiceCursed.jar                                   # if `jar` was available
java -cp build/classes io.github.lucasstml.towerrogue.Main       # otherwise
java -cp build/classes io.github.lucasstml.towerrogue.Main --verify-determinism
java -cp build/classes io.github.lucasstml.towerrogue.Main --balance-report 30
```

Controls: `1-9` blueprint · click build (`Shift` keeps building) · right-click cancel · `Space` start/call wave · `P` pause · `F` speed · `U`/`S`/`T` upgrade/sell/target · `H` help · `F11` fullscreen · `Esc` menu.

Useful flags: `-Dtowerrogue.home=<folder>` uses another save folder; `--screenshot <screen> <out.png> [seconds] [act]`
renders a screen to PNG without a window (see `ui/Screenshots.java` for the `shot.*` properties); `--check-progression`
checks that everything can be unlocked.

## Art and music

- **Pixel art** is generated, never drawn by hand: the Python scripts in `tools/art` (Pillow; `pixelkit.py` and `forms.py`
  are the shared kit) write PNG strips into `src/main/resources/sprites`. Examples: `python3 heroes.py`,
  `python3 world3_heroes.py`, `python3 busts.py` (hero-select close-ups, run after the hero scripts), `python3 towers3.py catapult`,
  `python3 towers3.py sheet out.png` (review sheet).
- **Music and sound** are synthesised at run time (`audio/`): `Song` writes down harmony, groove and instruments,
  `Composer` improvises the melody, `Sfx` holds the effects. Each screen, act, biome, ending and boss form has its own song
  (`ui/screens/MusicPicker.java`). When adding a song, render it and compare its RMS level with the others of its group
  (calm tracks about -14.5 dB, biome battles about -13 dB, bosses about -9.3 dB) and set its `gain` to match.
- **Window icon**: `packaging/icon.png` (the exe icon) is also shipped as `sprites/icon/icon_<size>.png` for the window and taskbar.

## Release

See [packaging/RELEASE.md](../packaging/RELEASE.md) and `.github/workflows/release.yml`.

## Architecture (English)


The simulation package (`battle`) knows nothing about the UI: it consumes commands, advances in fixed steps and emits cosmetic `Fx` events that the renderer turns into particles. That separation is what makes headless bot balancing, replay verification and UI changes possible without touching game rules. Relics plug in through an event bus and an aggregated `Modifiers` object instead of `if` statements in the core loop; enemies are composed from data-driven abilities rather than subclasses.

The full technical write-up (Portuguese) is in **[DOCUMENTACAO.md](../DOCUMENTACAO.md)**.

---

## Desenvolvimento (Português)

**Engenharia**
- **Simulação determinística** com timestep fixo de 60 Hz: mesma seed + mesmos comandos = partida idêntica, verificado por hash de estado.
- **Command pattern + replay**: toda ação do jogador vira um `BattleCommand` registrado com o tick em que foi executado.
- **Conteúdo 100% data-driven**: torres, inimigos, relíquias, eventos, atos, sinergias e balanceamento em JSON, validados na inicialização.
- **Parser JSON próprio** (recursive descent) — o jogo não tem nenhuma dependência.
- **Save/load** com escrita atômica, versionamento e quarentena de arquivos corrompidos; o estado de todos os geradores aleatórios é salvo.
- **Engine Swing própria**: loop dedicado com *active rendering* (`BufferStrategy`), resolução virtual 1280×720 com letterbox, UI *immediate mode*, partículas e **arte 100% procedural** (nenhuma imagem no projeto).
- **Ferramentas headless**: verificação de determinismo e **relatório de balanceamento** em que um bot joga centenas de batalhas em segundos.

### Como executar

Pré-requisito: **JDK 21 ou mais recente** (não há outras dependências).

```bash
# Windows (PowerShell)
.\build.ps1

# Linux / macOS
./build.sh
```

Os scripts compilam com `javac` e, se a ferramenta `jar` estiver no PATH, geram `build/TwiceCursed.jar`:

```bash
java -jar build/TwiceCursed.jar
```

Sem o `jar`, rode direto das classes compiladas:

```bash
java -cp build/classes io.github.lucasstml.towerrogue.Main
```

O progresso fica em `~/.towerrogue/` (`profile.json` e `run.json`). Para usar outra pasta: `-Dtowerrogue.home=caminho`.

### Ferramentas headless

```bash
java -cp build/classes io.github.lucasstml.towerrogue.Main --verify-determinism
```
Joga batalhas de todos os atos com um bot, reproduz o log de comandos numa batalha nova e compara os hashes de estado:
```
  act 1 BOSS    ticks=9360   commands=19  kills=135  WON   hash 6089183ff4b0844e vs 6089183ff4b0844e  OK
  act 3 BOSS    ticks=15057  commands=56  kills=221  WON   hash 55d8d12e2dff955b vs 55d8d12e2dff955b  OK
RESULT: deterministic
```

```bash
java -cp build/classes io.github.lucasstml.towerrogue.Main --balance-report 30
```
O bot joga 30 batalhas por linha (270 no total, em cerca de 2,5 segundos). Foi assim que os números dos JSON foram calibrados:

| Ato | Normal | Elite | Chefe |
|---|---|---|---|
| 1 | 100% | 100% | 100% |
| 2 | 97% | 100% | 83% |
| 3 | 97% | 100% | 70% |

### Arquitetura em um minuto

```mermaid
flowchart LR
    ui[ui<br/>Swing, telas, arte] --> run[run<br/>mapa, draft, loja, eventos]
    ui --> battle
    ui --> meta[meta<br/>perfil, essência]
    run --> battle[battle<br/>simulação determinística]
    run --> relic[relic<br/>efeitos de relíquias]
    relic --> battle
    meta --> run
    save[save<br/>JSON atômico] --> run
    save --> meta
    battle --> rules[rules<br/>Modifiers]
    battle --> content[content<br/>defs + loader]
    content --> json[json<br/>parser próprio]
    battle --> core[core<br/>RNG, EventBus]
```

A regra central é que **a simulação (`battle`) não conhece a interface**. Ela só recebe comandos, avança em passos fixos e emite eventos visuais (`Fx`), que a UI transforma em partículas. É isso que permite rodar milhares de batalhas sem janela, provar o determinismo e trocar a apresentação sem tocar nas regras.

A explicação completa de cada sistema, das escolhas de design e dos trade-offs está em **[DOCUMENTACAO.md](../DOCUMENTACAO.md)**.

### Estrutura

```
src/main/java/io/github/lucasstml/towerrogue/
├── Main.java              ponto de entrada (jogo + ferramentas headless)
├── core/                  Rng (SplitMix64), SeedCodec, EventBus, MathUtil
├── json/                  parser/writer JSON próprio
├── content/               definições imutáveis (records) + carregamento e validação
├── rules/                 Modifiers: regras agregadas de relíquias, perks e Ascensão
├── battle/                simulação: mapa, lanes, ondas, torres, inimigos, dano, comandos
│   └── ability/           habilidades de inimigos por composição
├── relic/                 efeitos de relíquias (estáticos e reativos)
├── run/                   estado da run, mapa ramificado, recompensas, loja, eventos
├── meta/                  perfil persistente e meta-progressão
├── save/                  persistência JSON
├── tools/                 bot (AutoPlayer) e ferramentas headless
└── ui/                    loop, input, UI immediate mode, arte procedural, partículas
    └── screens/           telas (menu, mapa, batalha, recompensas, loja, ...)
src/main/resources/data/   todo o conteúdo do jogo em JSON
docs/screenshots/          imagens do README
```

### Adicionando conteúdo sem escrever Java

Uma torre nova é só uma entrada em `towers.json`:

```json
{
  "id": "storm_spire", "name": "Storm Spire", "rarity": "rare", "cost": 140,
  "description": "Chains lightning and slows.",
  "tags": ["arcane", "frost"], "kind": "chain", "damageType": "arcane",
  "stats": { "damage": 10, "cooldown": 1.0, "range": 2.6, "chain": 4, "hit_air": 1 },
  "onHit": [ { "status": "slow", "magnitude": 0.25, "duration": 1.5 } ],
  "upgrades": [ { "cost": 90, "mods": [ { "stat": "chain", "add": 1 } ] } ]
}
```

Ela já entra no draft, na loja, nas sinergias de `arcane` e `frost` e nas relíquias que afetam essas tags. Erros de digitação (stat inexistente, inimigo referenciado que não existe...) são apontados na inicialização com arquivo e id.

### Roadmap

- Testes automatizados (JUnit) e CI — a simulação já é testável sem janela.
- Replay de batalhas a partir de arquivo e modo "seed do dia".
- Mais atos, chefes e eventos (só JSON).
