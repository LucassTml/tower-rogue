#!/usr/bin/env python3
"""Gera docs/GUIA.md: o guia completo de Twice Cursed em português (regras, mapas, caminhos, finais,
heróis, torres, poderes, relíquias, conjuntos, sinergias, eventos, inimigos, chefes, conquistas e como
desbloquear tudo).

Uso (na pasta do projeto):  python3 tools/docs/guia.py
Os números e listas vêm de src/main/resources/data/*.json e os textos são traduzidos com
src/main/resources/lang/pt.txt. Rode de novo sempre que os dados mudarem.
"""
import json
import pathlib
import re

ROOT = pathlib.Path(__file__).resolve().parents[2]
DATA = ROOT / "src/main/resources/data"
LANG = ROOT / "src/main/resources/lang/pt.txt"
OUT = ROOT / "docs/GUIA.md"


def load(name):
    """JSON com comentários // e vírgulas sobrando, como nos arquivos do jogo."""
    s = (DATA / name).read_text(encoding="utf-8")
    out, i, inside = [], 0, False
    while i < len(s):
        c = s[i]
        if inside:
            out.append(c)
            if c == "\\":
                out.append(s[i + 1])
                i += 2
                continue
            if c == '"':
                inside = False
        elif c == '"':
            inside = True
            out.append(c)
        elif s.startswith("//", i):
            while i < len(s) and s[i] != "\n":
                i += 1
            continue
        else:
            out.append(c)
        i += 1
    return json.loads(re.sub(r",(\s*[\]}])", r"\1", "".join(out)))


# ------------------------------------------------------------------ tradução (mesmas regras de ui/Lang.java)
EXACT, TEMPLATES = {}, []
NUM = r"(\d+(?:[.,:]\d+)*)"
for line in LANG.read_text(encoding="utf-8").splitlines():
    if line.startswith("//") or " = " not in line:
        continue
    en, pt = line.split(" = ", 1)
    if "#" in en or "{}" in en:
        parts = re.split(r"(#|\{\})", en)
        pattern = "".join(NUM if p == "#" else "(.+?)" if p == "{}" else re.escape(p) for p in parts)
        TEMPLATES.append((re.compile("^" + pattern + "$"), pt, [p for p in parts if p in ("#", "{}")]))
    else:
        EXACT[en] = pt
TEMPLATES.sort(key=lambda t: -len(re.sub(r"\(.*?\)", "", t[0].pattern)))


def tr(s):
    if not s:
        return s
    if s in EXACT:
        return EXACT[s]
    for pattern, target, kinds in TEMPLATES:
        m = pattern.match(s)
        if not m:
            continue
        out = target
        for n in [g for g, k in zip(m.groups(), kinds) if k == "#"]:
            out = out.replace("#", n, 1)
        for t in [tr(g) for g, k in zip(m.groups(), kinds) if k == "{}"]:
            out = out.replace("{}", t, 1)
        return out
    pieces = re.split(r"(?<=[.!?])\s+", s)
    if len(pieces) > 1:
        return " ".join(tr(p) for p in pieces)
    return s


def esc(s):
    return str(s).replace("|", "\\|").replace("\n", " ")


def num(x):
    if isinstance(x, float):
        return f"{x:.2f}".rstrip("0").rstrip(".").replace(".", ",")
    return str(x)


def pct(x):
    return num(round(x * 100, 1)) + "%"


lines = []


def w(s=""):
    lines.append(s)


def table(header, rows):
    w("| " + " | ".join(header) + " |")
    w("|" + "|".join("---" for _ in header) + "|")
    for r in rows:
        w("| " + " | ".join(esc(c) for c in r) + " |")
    w()


# ------------------------------------------------------------------ dados
towers = load("towers.json")
relics = load("relics.json")
powers = load("powers.json")
heroes = load("characters.json")
acts = load("acts.json")
achievements = load("achievements.json")
paths = load("paths.json")
sets = load("sets.json")
synergies = load("synergies.json")
perks = load("perks.json")
balance = load("balance.json")
enemies = load("enemies.json")
events = load("events.json")
omens = load("omens.json")
affixes = load("affixes.json")
skins = load("skins.json")

E = {e["id"]: e for e in enemies}
T = {t["id"]: t for t in towers}
R = {r["id"]: r for r in relics}
P = {p["id"]: p for p in powers}
H = {h["id"]: h for h in heroes}
A = {a["id"]: a for a in achievements}
by_unlock = {}
for a in achievements:
    for u in a.get("unlocks", []):
        by_unlock.setdefault(u, []).append(a)

RAR = ["starter", "common", "uncommon", "rare", "epic", "legendary", "boss"]
RARITY = {"starter": "Inicial", "common": "Comum", "uncommon": "Incomum", "rare": "Rara", "epic": "Épica",
          "legendary": "Lendária", "boss": "De chefe"}
DMG = {"physical": "Físico", "fire": "Fogo", "frost": "Gelo", "arcane": "Arcano", "poison": "Veneno", "none": "—"}
KIND = {"projectile": "Projétil", "chain": "Corrente", "pulse": "Pulso", "beam": "Raio", "cone": "Cone", "line": "Linha",
        "field": "Campo", "trap": "Armadilha", "saw": "Serra", "swarm": "Enxame", "cloud": "Nuvem", "vortex": "Vórtice",
        "support": "Suporte", "generator": "Gerador"}
STAT = {"damage": "dano", "attack_speed": "velocidade de ataque", "range": "alcance", "status_power": "força dos efeitos",
        "splash": "área de explosão", "charges": "cargas", "crit_chance": "chance de crítico", "multishot": "alvos extras",
        "income": "renda de mana", "armor_pen": "perfuração de armadura", "hit_air": "acerta voadores",
        "support_damage": "aura de dano", "knockback": "empurrão", "kill_blast": "explosão ao matar", "execute": "execução",
        "toughness": "resistência", "status_duration": "duração dos efeitos", "support_speed": "aura de velocidade",
        "hp_pct": "dano por % de vida", "ramp_max": "aquecimento máximo", "linger": "duração no chão", "split": "divisões",
        "luck": "sorte", "crit_mult": "multiplicador de crítico", "bounce": "ricochetes", "ramp": "aquecimento",
        "cone": "largura do cone", "projectile_speed": "velocidade do projétil", "stun": "atordoamento", "chain": "saltos",
        "cooldown": "recarga"}


TAG = {"arcane": "arcano", "blood": "sangue", "control": "controle", "economy": "economia", "fire": "fogo", "frost": "gelo",
       "light": "luz", "nature": "natureza", "physical": "físico", "poison": "veneno", "ranged": "longo alcance",
       "siege": "cerco", "support": "suporte", "tech": "tecnologia", "time": "tempo", "void": "vazio"}
SHAPE = {"crossroads": "encruzilhada", "knot": "nó", "merge": "junção", "snake": "cobra", "spiral": "espiral",
         "straight": "reta", "winding": "sinuosa"}
CAT = {"bosses": "Chefes", "challenge": "Desafios", "heroes": "Heróis", "powers": "Poderes", "progress": "Progresso",
       "relics": "Relíquias", "secret": "Secretas", "towers": "Torres", "battle": "Batalha", "defense": "Defesa",
       "economy": "Economia", "fortune": "Sorte"}


def rarity(x):
    return RARITY.get(x.get("rarity", "common").lower(), x.get("rarity", ""))


def mod(m):
    name = STAT.get(m["stat"], m["stat"].replace("_", " "))
    if "pct" in m:
        return ("+" if m["pct"] >= 0 else "") + pct(m["pct"]) + " " + name
    if "add" in m:
        v = m["add"]
        return ("+" if v >= 0 else "") + num(v) + " " + name
    if "set" in m:
        return name + " = " + num(m["set"])
    return name


def how(id_, locked=True, cost=0):
    ways = []
    for a in by_unlock.get(id_, []):
        if a.get("hidden"):
            ways.append(f"conquista secreta *{tr(a['name'])}* (dica: {tr(a.get('hint') or 'segredo')})")
        else:
            ways.append(f"conquista *{tr(a['name'])}*: {tr(a['description'])}")
    if cost:
        ways.append(f"{cost} de Essência no Santuário")
    if not ways:
        return "Disponível desde o início" if not locked else "—"
    return "; ou ".join(ways)


def act_of(biome_id):
    for a in acts:
        if a["id"] == biome_id:
            return a["act"]
    return None


def boss_chain(eid, seen=None):
    """Formas seguintes de um chefe: lista de (chance, id)."""
    e = E.get(eid, {})
    out = []
    for ab in e.get("abilities", []):
        if ab.get("type") == "becomes":
            for f in ab.get("forms", []):
                out.append((ab.get("chance", 1), f.get("enemy")))
    return out


b = balance
bt, rw, sh, km, sg, ld, run_b, ess = (b["battle"], b["rewards"], b["shop"], b["killMana"], b["siege"], b["loadout"],
                                      b["run"], b["essence"])
diffs = b["difficulty"]
base_acts = sorted({a["act"] for a in acts})
first_biome = {n: next(a for a in acts if a["act"] == n and not a.get("locked")) if any(
    a["act"] == n and not a.get("locked") for a in acts) else next(a for a in acts if a["act"] == n) for n in base_acts}
bosses = [e for e in enemies if e.get("boss")]
normal = [e for e in enemies if not e.get("boss")]
visible = [a for a in achievements if not a.get("hidden")]

# ================================================================== texto
w("# Twice Cursed: o guia completo")
w()
w("> Gerado por `tools/docs/guia.py` a partir dos dados do jogo (versão alpha 3.2). Não edite à mão: mude o jogo ou o script e rode de novo.")
w("> Este arquivo junta e substitui o antigo guia em inglês e o *Como desbloquear*.")
w()
w("## Sumário")
w()
SECTIONS = ["O jogo em um minuto", "Os três ciclos e as três moedas", "Uma partida do início ao fim", "Batalha",
            "Dano e efeitos", "Como um time fica forte", "O mapa e suas paradas", "Inimigos, elites e chefes",
            "Caminhos, portas e finais", "Progresso entre partidas", "Dificuldade", "Perfis, histórico e coleção",
            "Dicas de estratégia", "Controles e configurações", "Áreas (mapas) uma por uma", "Heróis",
            "Torres", "Poderes", "Relíquias", "Conjuntos de relíquias", "Sinergias", "Presságios", "Eventos",
            "Lista de inimigos", "Lista de chefes", "Afixos de elite", "Santuário (melhorias permanentes)",
            "Maestria e visuais de torre", "Conquistas", "Modo desenvolvedor"]
for i, s in enumerate(SECTIONS, 1):
    anchor = re.sub(r"[^\w\- ]", "", f"{i}. {s}".lower()).replace(" ", "-")
    w(f"{i}. [{s}](#{anchor})")
w()

n = iter(range(1, 100))


def h2(title):
    w(f"## {next(n)}. {title}")
    w()


# ------------------------------------------------------------------ 1
h2("O jogo em um minuto")
w("Twice Cursed é um **tower defense** jogado como **roguelike**.")
w()
w("- **Tower defense:** inimigos andam por uma estrada até o seu castelo. Você constrói torres do lado da estrada e elas lutam sozinhas.")
w("- **Roguelike:** você joga uma *partida* por vez. Estradas, recompensas, lojas e chefes mudam a cada partida. Se o castelo cair, a partida acaba, mas o que você desbloqueou fica.")
w()
w("Você **coleciona as torres pelo caminho**, junto com relíquias que mudam as regras, então cada partida vira uma máquina diferente. As inspirações são *Slay the Spire* (mapa com bifurcações, escolher 1 de 3) e *The Binding of Isaac* (itens estranhos que se combinam, chefes que viram outros chefes, caminhos secretos e humor sombrio).")
w()
table(["", "Quantidade"], [
    ["Heróis", f"{len(heroes)} ({len([h for h in heroes if not h.get('variantOf')])} + uma forma distorcida de cada)"],
    ["Torres", f"{len(towers)}, cada uma com 2 formas finais"],
    ["Poderes", len(powers)], ["Relíquias", f"{len(relics)}, mais {len(sets)} bônus de conjunto"],
    ["Sinergias", len(synergies)], ["Áreas", f"{len(acts)}, em até {max(base_acts)} atos"],
    ["Inimigos", f"{len(normal)} comuns e {len(bosses)} chefes (contando as formas)"],
    ["Eventos / presságios / afixos de elite", f"{len(events)} / {len(omens)} / {len(affixes)}"],
    ["Conquistas", f"{len(achievements)} ({len(achievements) - len(visible)} secretas)"],
    ["Dificuldades", len(diffs)], ["Finais", len(paths.get("endings", []))],
])
w("### Palavras que você precisa saber")
w()
table(["Palavra", "Significado"], [
    ["**Partida**", "Uma tentativa completa, de escolher o herói até vencer ou morrer"],
    ["**Ato**", "Um capítulo da partida: um mapa com paradas e um chefe no topo"],
    ["**Projeto** (blueprint)", "O direito de construir um tipo de torre. Com ele você constrói quantas puder pagar (no máximo "
     + str(bt.get("maxPerType", 2)) + " iguais ao mesmo tempo), em toda batalha"],
    ["**Vazamento**", "Um inimigo que chega ao castelo e tira vida (PV)"],
    ["**Relíquia**", "Item passivo que dura a partida inteira"],
    ["**Poder**", "Magia que você mesmo lança na batalha"],
    ["**Presságio**", "Maldição ou bênção que vale para um ato inteiro"],
    ["**Essência**", "Moeda permanente, guardada quando a partida acaba"],
])

# ------------------------------------------------------------------ 2
h2("Os três ciclos e as três moedas")
w("Esta é a ideia mais importante do jogo. São três ciclos, um dentro do outro, cada um com sua moeda.")
w()
table(["Ciclo", "Pergunta que você responde", "Moeda", "Quando zera"], [
    ["**Batalha**", "Onde construo e o que melhoro agora?", "**Mana**", "A cada batalha"],
    ["**Partida**", "Que máquina estou montando? Que riscos aceito?", "**Ouro** e **PV**", "Quando a partida acaba"],
    ["**Perfil**", "O que desbloqueio depois?", "**Essência**", "Nunca"],
])
w("Duas regras ligam os ciclos:")
w()
w("1. **As torres somem depois de cada batalha, mas os projetos ficam.** Você reconstrói num mapa novo toda vez. O que cresce é a sua *lista de opções*, não a base.")
w("2. **A vida (PV) não volta depois da batalha.** Uma vitória desleixada na batalha 3 pode te matar na batalha 9. Só a fogueira, o curandeiro da loja, alguns eventos e a troca de ato curam.")
w()

# ------------------------------------------------------------------ 3
h2("Uma partida do início ao fim")
w("1. **Perfil:** o ícone no canto superior direito do menu abre os 3 espaços de perfil. Cada um tem progresso próprio.")
w("2. **Herói e dificuldade:** na tela de heróis você escolhe o herói, a forma normal ou distorcida, a dificuldade e, se quiser, uma *semente* (qualquer texto) para repetir um mapa. À direita fica a trilha de **Maestria** do herói (5 melhorias pagas com Essência).")
w(f"3. **A Invocação:** o jogo dá cartas aleatórias: **{ld['towers']} torres, {ld['relics']} relíquia e {ld['powers']} poder**. Você fica com todas. Há **{ld['rerolls']} trocas** (mais com alguns heróis e melhorias); cada troca substitui uma carta.")
w()
wt = ld["weights"]
table(["Comum", "Incomum", "Rara", "Épica", "Lendária"], [[num(x) + "%" for x in wt]])
w(f"Essas são as chances base. Cada ponto de **Sorte** deixa as raridades melhores mais prováveis (+{pct(rw['luckStep'])} por raridade acima de comum, por ponto). A sorte vale também para recompensas e lojas.")
w()
w("4. **O Santuário do caminho (Wayshrine):** escolha um presente: 100 de ouro, +8 de PV máximo, uma melhoria de projeto ou uma relíquia comum aleatória.")
w("5. **Viaje, lute, escolha, repita:** suba pelo mapa do ato escolhendo as paradas até o chefe.")
w(f"6. **Troca de ato:** vencer o chefe leva ao próximo ato e cura **{pct(run_b['actHealPct'])} da vida que falta**.")
w("7. **O fim:** vencendo ou perdendo, você vê um gráfico da partida (PV, ouro, dano, abates, vazamentos, relíquias), o time final, as conquistas novas e a Essência ganha. A partida fica salva no **Histórico de partidas**.")
w()
w("Uma partida tem **3 atos** no começo. Vencer abre o ato 4, e o ato 4 leva às portas dos atos 5 e 6 (veja *Caminhos, portas e finais*).")
w()

# ------------------------------------------------------------------ 4
h2("Batalha")
w("![Uma batalha](screenshots/battle.png)")
w()
w("### Lendo a tela")
w()
table(["Onde", "O quê"], [
    ["Topo à esquerda", "PV, ouro, o ato e o ícone do presságio, se houver"],
    ["Topo à direita", "Suas relíquias (passe o mouse para ler)"],
    ["Borda do mapa", "O **portal** roxo de onde os inimigos saem"],
    ["Castelo", "O que você defende"],
    ["Pedras azuis brilhando", "**Runas**: uma torre construída nelas ganha "
     + ", ".join(mod(m) for m in bt.get("runeTileMods", []))],
    ["Círculo tracejado", "Alcance da torre selecionada"],
    ["Rótulos embaixo do mapa", "Sinergias ativas"],
    ["Lateral esquerda", "Alerta **Passou direto**: inimigos que chegaram ao castelo porque nada que você tinha podia feri-los (passe o mouse para ver o que teria funcionado)"],
    ["Painel direito", "Mana, contador de ondas, velocidade, poderes, projetos e a torre selecionada"],
])
w("### Como uma batalha corre")
w()
w("1. O mapa aparece e **nada se mexe até você começar a onda 1**. Planeje à vontade: vender devolve **100%** até lá.")
w("2. Aperte **Espaço** para começar a onda.")
w("3. Gaste a mana que ganha em torres e melhorias, mesmo com o jogo pausado.")
w("4. A próxima onda só começa quando a atual termina. **Não dá para chamar ondas antes.**")
w(f"5. Sobreviva a todas as ondas para vencer. Chegou a 0 PV, a partida acaba. Depois da onda 1, vender devolve {pct(bt['sellRefund'])}.")
w()
wv = first_biome[1]["waves"]
w(f"Batalhas comuns têm de {wv['normal']} ondas para cima, elites {wv['elite']} e chefes {wv['boss']} no ato 1; os atos seguintes têm mais.")
w()
w("### Mana")
w()
table(["Fonte", "Quanto"], [
    ["Começo da batalha", ", ".join(f"ato {k}: {first_biome[k]['startMana']}" for k in base_acts)],
    ["Abates", f"O valor de cada inimigo × o multiplicador do ato; elites pagam o dobro. A partir do ato 3 cada abate rende um pouco menos ({', '.join(pct(x) for x in km['actMult'][2:])}). Com mais de {km['hoard']} × multiplicador do ato de mana guardada, os abates pagam menos (até {pct(km['hoardMin'])}); depois de {km['freeKills']} abates numa batalha também (até {pct(km['minMult'])})"],
    ["Terminar a onda *n*", f"({bt['waveClearMana']} + {bt['waveClearManaPerWave']} × (n − 1)) × multiplicador do ato"],
    ["Torres de economia", "Laboratório Alquímico, Cofre Amaldiçoado e outras com renda"],
])
w("### Torres: construir, melhorar, especializar")
w()
w("Toda torre segue o mesmo caminho dentro da batalha: **nível 1** (custo de construção) → **nível 2** → **nível 3** → **forma final A ou B**. As formas finais são permanentes para aquela torre e uma exclui a outra. Duas torres iguais podem escolher formas diferentes.")
w()
w(f"Você pode ter **no máximo {bt.get('maxPerType', 2)} torres do mesmo tipo** em campo ao mesmo tempo. Vendeu uma, pode construir outra.")
w()
w("**Mira:** cada torre de ataque tem uma prioridade que muda com **T**: *Primeiro* (mais perto do castelo), *Último*, *Mais forte*, *Mais fraco*, *Mais perto* (da torre).")
w()
w("### Tipos de ataque")
w()
table(["Tipo", "O que faz"], [
    ["Projétil", "Dispara tiros; a maioria persegue o alvo, morteiros miram onde o inimigo *vai estar*"],
    ["Corrente", "Raio instantâneo que salta; cada salto causa 15% menos"],
    ["Pulso", "Acerta tudo no alcance de uma vez"],
    ["Raio", "Fica num alvo e fica mais forte quanto mais tempo segura"],
    ["Cone", "Acerta tudo na frente da torre"],
    ["Linha", "Atravessa tudo em linha reta"],
    ["Campo", "Afeta o tempo todo tudo no alcance"],
    ["Armadilha", "Põe espinhos na estrada; eles acumulam entre as ondas"],
    ["Serra", "Uma lâmina que vai e volta"],
    ["Enxame", "Abelhas que caçam inimigos pelo mapa"],
    ["Nuvem", "Uma tempestade que segue os inimigos"],
    ["Vórtice", "Puxa grupos para um ponto"],
    ["Suporte", "Não ataca; fortalece torres por perto"],
    ["Gerador", "Não ataca; produz mana durante as ondas"],
])
w("### Estradas e obstáculos")
w()
w("O campo é uma grade de 15 × 10 gerada a cada batalha. Formatos de estrada: **sinuosa**, **cobra** (curvas longas), **reta** (curta e perigosa, com 2 runas extras), **espiral** (o castelo no meio), **nó** (a estrada se cruza: o cruzamento é o melhor lugar), **junção** (um segundo portal cuja estrada se junta à primeira) e **encruzilhada** (uma segunda estrada corta a primeira). Mapas com dois portais começam no ato 2.")
w()
w("**Pedras e obstáculos** ocupam espaço. Com nenhuma torre selecionada, passe o mouse numa pedra para ver o preço e clique para quebrá-la gastando mana. O preço sobe a cada ato e a cada pedra já quebrada na batalha.")
w()
w("### Voadores")
w()
fl = b["flight"]
w(f"Voadores **ignoram a estrada** e vão do portal ao castelo numa rota ondulada e própria (de {num(fl['lengthRatio'][0])} a {num(fl['lengthRatio'][1])} vezes o caminho reto, um pouco mais rápidos). Só torres marcadas *\"Acerta inimigos voadores\"* podem atingi-los. Sem defesa antiaérea você vai perder vida, por mais forte que seja o resto.")
w()
w("### Poderes")
w()
w("Poderes são magias nas teclas **Q W E R**. Normalmente você tem **2 espaços**. Não custam mana: têm recarga de 30 a 110 segundos que **só corre durante as ondas**.")
w()
w("> **Cuidado:** pegar um poder novo com os espaços cheios substitui o seu poder **mais antigo**.")
w()
w("### Vazamentos e chefes no castelo")
w()
w("- Um inimigo que vaza tira PV igual ao seu dano (1 a 4 para inimigos comuns, +1 se for elite) e some.")
w(f"- Um **chefe** que chega ao castelo causa o dano de vazamento uma vez e **fica lá, cercando o castelo**: tira ({num(sg['dps'])} + {num(sg['perAct'])} por ato depois do primeiro) × (1 + {pct(sg['perForm'])} por forma) PV por segundo (×{num(sg['elite'])} para chefes de elite) até morrer ou o castelo cair. As torres continuam atirando nele. Congelado, preso ou enraizado, ele para de bater. Os lacaios que ele chama aparecem {sg['summonGap']} casas antes do portão.")
w("- Só a relíquia de reviver salva do último golpe de um chefe; escudos e proteções não param um chefe.")
w()

# ------------------------------------------------------------------ 5
h2("Dano e efeitos")
w("### Os cinco tipos de dano")
w()
table(["Tipo", "Reduzido por", "Bom contra"], [
    ["**Físico**", "**Armadura**: um valor fixo tirado de cada acerto (pelo menos 25% sempre passa)", "Acertos grandes, estilhaçar congelados"],
    ["**Fogo**", "Resistência (%)", "Grupos, inimigos de gelo, mortos-vivos"],
    ["**Gelo**", "Resistência (%)", "Controle"],
    ["**Arcano**", "Resistência (%)", "Blindados e fantasmas"],
    ["**Veneno**", "Resistência (%)", "Muita vida, armadura, regeneração"],
])
w("**Por que a armadura importa:** contra 6 de armadura, uma flecha de 8 causa só 2, mas um virote de 45 ainda causa 39. Use acertos grandes, perfuração, Rasgar ou outro tipo de dano contra blindados.")
w()
w("### Inimigos protegidos (wards)")
w()
wd = b["wards"]
w(f"Alguns inimigos só podem ser feridos por **um** tipo: explosão, fogo, gelo, arcano ou veneno. Um ícone em cima deles mostra qual. A chance de aparecerem cresce por ato ({', '.join(pct(x) for x in wd['chance'])}). O jogo só manda protegidos que alguma torre ou poder seu consegue ferir, então nenhuma batalha é impossível desde o começo; mas se você não construir a resposta, eles passam (e aparecem no alerta *Passou direto*).")
w()
w("### Efeitos")
w()
table(["Efeito", "O que faz", "Acúmulo"], [
    ["**Lentidão**", "Anda mais devagar", "Vale a mais forte, no máximo 80%"],
    ["**Congelar** (atordoar)", "Não se move", "Depois vem 1 s de imunidade"],
    ["**Queimadura**", "Dano de fogo ao longo do tempo", f"Até {bt['burnMaxStacks']} acúmulos"],
    ["**Veneno**", "Dano ao longo do tempo, ignora armadura, impede regeneração", f"Até {bt['poisonMaxStacks']} acúmulos"],
    ["**Rasgar**", "Tira armadura", f"Até {bt['shredMaxStacks']} acúmulos"],
    ["**Vulnerável**", "Recebe mais dano de tudo", "Vale o mais forte"],
])
w("**Estilhaçar:** um acerto **físico direto num inimigo congelado causa o dobro** e quebra o gelo. É o combo principal do jogo: congele com gelo e acerte com Canhão, Balista ou Railgun.")
w()
w("**Ordem de cada acerto:** dano da torre e crítico → bônus de relíquias e herói → ×2 se estilhaçar → armadura (se físico) → resistência → vulnerável → escudo → vida.")
w()
w("**Como bônus somam:** bônus percentuais **se somam** em vez de multiplicar: `final = (base + bônus fixos) × (1 + soma dos %) × multiplicadores raros`. Por isso o quinto +20% de dano vale menos que o primeiro; misturar dano com velocidade, crítico, vulnerável e estilhaçar rende mais.")
w()

# ------------------------------------------------------------------ 6
h2("Como um time fica forte")
table(["Camada", "Dura", "De onde vem"], [
    ["Nível e forma final da torre", "Uma batalha", "Mana"],
    ["Sinergias", "Enquanto as torres estão de pé", "Várias torres com a mesma etiqueta"],
    ["Nível do projeto (Mk II, Mk III)", "A partida", "Recompensas, fogueira, forja da loja, eventos"],
    ["Relíquias e conjuntos", "A partida", "Elites, tesouros, lojas, chefes, eventos"],
    ["Poderes", "A partida", "Invocação, elites, lojas, eventos"],
    ["Presságio", "Um ato", "Sorteado no começo do ato"],
    ["Passiva e maestria do herói", "Sempre", "O herói e a Essência"],
    ["Melhorias do Santuário", "Sempre", "Essência"],
])
w("### Níveis de projeto")
w()
rows = []
for i, tier in enumerate(b["blueprintTiers"], 2):
    rows.append(["Mk " + "I" * i if i < 4 else "Mk III", ", ".join(mod(m) for m in tier)])
table(["Nível", "Bônus extra para toda torre desse tipo"], [["Mk I", "Nenhum"]] + [["Mk II", rows[0][1]], ["Mk III", rows[1][1] + " (soma ao Mk II)"]])
w("Quando um evento, a forja ou um tesouro melhora um projeto, aparece uma animação com a torre na bigorna e os números de antes e depois.")
w()
w("**Sinergias:** cada torre tem de uma a três **etiquetas** (físico, gelo, tecnologia...). Com torres suficientes da mesma etiqueta em campo, um bônus liga. Cópias da mesma torre contam. A lista completa está na seção *Sinergias*.")
w()
w("**Conjuntos:** ter **3 relíquias do mesmo conjunto** dá um bônus grande (veja *Conjuntos de relíquias*). O mapa mostra o progresso dos conjuntos.")
w()
w("### Exemplos de time")
w()
table(["Time", "Peças", "Ideia"], [
    ["Estilhaçar", "Torre de Gelo, Canhão ou Balista, Nova de Gelo", "Congela e acerta o dobro"],
    ["Incêndio", "Pyra, Braseiro, Cabeça de Dragão, conjunto Incendiário", "Inimigos queimando explodem e acendem outros"],
    ["Praga", "Morrow, Ninho de Veneno, Colmeia, conjunto Paciente Zero", "Veneno ignora armadura e se espalha"],
    ["Parque de máquinas", "Cog, Metralhadora, Espinhos, Tesla, Railgun", "Torres tecnológicas baratas e rápidas"],
    ["Poucas e fortes", "Rowan distorcido, Manifesto Minimalista", "Sete torres ou menos, bônus enormes"],
    ["Feiticeiro", "Nyx, Painel Lunar, conjunto Escola Noturna", "Os poderes matam, as torres ajudam"],
    ["Acumulador", "Midas, Livro-Caixa que Morde, conjunto Podre de Rico", "Ouro guardado vira dano"],
])

# ------------------------------------------------------------------ 7
h2("O mapa e suas paradas")
w("![O mapa de um ato](screenshots/map.png)")
w()
g = rw["gold"]
w("Você começa embaixo e sobe até o chefe, que fica **visível desde o começo** para você se preparar. Só dá para seguir as estradas, então escolher uma parada fecha outras.")
w()
table(["Parada", "O que acontece"], [
    ["⚔️ **Combate**", f"Batalha comum. {g['normal'][0]}–{g['normal'][1]} de ouro e uma escolha de projeto"],
    ["💀 **Elite**", f"Batalha mais difícil com inimigos com afixos. {g['elite'][0]}–{g['elite'][1]} de ouro, escolha de projeto e uma **relíquia** (às vezes um poder como alternativa)"],
    ["❓ **Desconhecido**", "Um evento com escolhas (ou um jogo de azar)"],
    ["💰 **Mercador**", "Loja"],
    ["🔥 **Fogueira**", f"Cura {pct(run_b['restHealPct'])} do PV máximo **ou** melhora um projeto"],
    ["🧰 **Tesouro**", "Ouro e uma relíquia, sem luta"],
    ["👑 **Chefe**", f"{g['boss'][0]}–{g['boss'][1]} de ouro, uma escolha melhor e 1 de 3 **relíquias de chefe**"],
])
w("Regras fixas: a primeira parada é sempre combate, a última antes do chefe é sempre fogueira, elites não aparecem nos dois primeiros andares e todo mapa tem pelo menos uma loja e uma elite. Cada ato usa um de seis traçados (A Estrada Velha, O Desfiladeiro, A Encruzilhada, O Caminho dos Sussurros, A Trilha de Guerra, A Rota Comercial), que mudam a quantidade de elites, eventos e lojas.")
w()
w("### Recompensas")
w()
w(f"Depois de cada batalha você escolhe **1 de {rw['draftChoices']}** cartas de projeto. Uma carta é uma torre nova ou, às vezes ({pct(rw['upgradeOfferChance'])}), a melhoria de uma que você tem. Dá para pular. Na tela de recompensa você pode trocar de carta à vontade; vale a última clicada quando você confirma. Se uma escolha não tiver torre rara ou melhor, as chances de rara sobem na próxima.")
w()
rwt = rw["rarityWeights"]
table(["Batalha", "Comum", "Incomum", "Rara", "Épica", "Lendária"],
      [[k.capitalize().replace("Normal", "Comum").replace("Boss", "Chefe")] + [num(x) + "%" for x in rwt[k]] for k in ("normal", "elite", "boss")])
w("### Mercador")
w()
w("Três projetos, três relíquias e um poder, cada um com preço perto destes:")
w()
cols = ["common", "uncommon", "rare", "epic", "legendary"]
table(["", "Comum", "Incomum", "Rara", "Épica", "Lendária"], [
    ["Projeto"] + [sh["towerPrice"][c] for c in cols],
    ["Relíquia"] + [sh["relicPrice"][c] for c in cols],
    ["Poder"] + [sh["powerPrice"][c] for c in cols],
])
w(f"Serviços, uma vez cada por visita: **Forja** (melhora um projeto; {sh['forgePriceBase']} de ouro, +{sh['forgePriceStep']} a cada uso na partida) e **Curandeiro** ({sh['healPrice']} de ouro, {pct(sh['healServicePct'])} do PV máximo).")
w()
w("### Fogueira, eventos e jogos de azar")
w()
w("Na fogueira é curar **ou** forjar, nunca os dois. Eventos oferecem trocas, apostas e piadas e **nunca matam** (a perda de vida para em 1). Os jogos de azar (**Vinte e Um** contra um esqueleto, **Roleta de Ossos**, **Abaixo ou Acima de Sete**, **Máquina Faminta** e outros) mostram as chances verdadeiras, são animados e usam a semente da partida: recarregar o jogo não muda o resultado. Cada ato tem {pct(run_b['omenChance'])} de chance de começar com um **presságio**.")
w()

# ------------------------------------------------------------------ 8
h2("Inimigos, elites e chefes")
w("![Uma luta contra chefe](screenshots/boss.png)")
w()
w("Cada área tem seus inimigos com um tema. As ondas são compradas com um **orçamento de ameaça** que cresce a cada onda e andar: inimigos fortes custam mais, então vêm poucos grandes ou muitos pequenos. Os inimigos ganham vida a cada andar, onda e ato.")
w()
table(["Truque", "Resposta"], [
    ["Armadura", "Acertos grandes, veneno, arcano, Rasgar"],
    ["Placas que absorvem um número de acertos", "Muitos acertos pequenos e rápidos"],
    ["Nenhum acerto acima de uma % da vida", "Muitos acertos pequenos"],
    ["Bloqueia pela frente", "Torres atrás dele, na estrada que ele já passou"],
    ["Fica mais rápido com o tempo", "Qualquer lentidão ou congelamento"],
    ["Físico quase não funciona (fantasmas)", "Arcano, fogo, veneno"],
    ["Regenera", "Veneno"],
    ["Volta da morte", "Matar queimando, ou guardar dano"],
    ["Cura ou protege aliados", "Mate primeiro"],
    ["Atordoa ou deixa torres lentas", "Espalhe as torres"],
    ["Rouba mana", "Pare antes do portão"],
    ["Carrega outros inimigos dentro (bonecas, carroça, caixão, sapo...)", "Dano em área para os que saem; não deixe chegar perto do castelo"],
    ["Protegido: só um tipo de dano fere", "Tenha a torre ou o poder do tipo do ícone"],
])
w("**Elites** são inimigos com um **afixo** aleatório (lista em *Afixos de elite*). Pagam o dobro de mana e causam 1 de vazamento a mais. Em dificuldades altas ganham afixos extras.")
w()
w("**Chefes** chegam na última onda com escolta. As marcas na barra de vida são **fases**: em cada uma ele fica invulnerável por um momento, limpa os efeitos e chama ajuda. **E vem a virada: um chefe pode virar outro chefe.** Quando morre, há uma chance de ser trocado na hora por uma nova forma com vida e habilidades próprias. As cadeias completas estão em *Lista de chefes*.")
w()

# ------------------------------------------------------------------ 9 caminhos
h2("Caminhos, portas e finais")
w("O jogo cresce como em *The Binding of Isaac*: vencer várias vezes abre atos novos, depois portas diferentes no fim do ato 4, cada uma com seu chefe e seu final, e por fim um caminho secreto com chaves.")
w()
w("```")
w("Atos 1-3 ──vencer──> Ato 4 ──vencer o chefe do ato 4 três vezes──> ENCRUZILHADA")
w("   ENCRUZILHADA ──> A Subida  (ato 5, Pináculo) ──> Final do Céu")
w("   ENCRUZILHADA ──> A Descida (ato 5, Fosso)    ──> Final do Inferno")
w("   (Céu + Inferno alcançados) ──> A Porta que Sangra (ato 5, Coração) ──> Final da Lore")
w("   (Lore + as duas metades da chave) ──> A Margem (ato 6) ──> Final Verdadeiro")
w("```")
w()
rows = []
for d in paths.get("doors", []):
    biome = next((a for a in acts if a["id"] == d.get("biome")), {})
    rows.append([tr(d["name"]), f"ato {d.get('act')}", tr(biome.get("name", d.get("biome", ""))), tr(d.get("locked", "")),
                 tr(next((e["title"] for e in paths.get("endings", []) if e["id"] == d.get("ending")), d.get("ending", "")))])
table(["Porta", "Ato", "Área", "Como abrir", "Final"], rows)
gk, lk = paths.get("gatekeeper", {}), paths.get("lockedDoor", {})
w(f"**As duas metades da chave:** uma é carregada pelo **Porteiro** (*Gatekeeper*), uma elite rara que pode aparecer nos atos {', '.join(map(str, gk.get('acts', [])))} ({pct(gk.get('chance', 0))} de chance por ato quando o caminho está aberto); a outra fica atrás de uma **Porta Trancada**, um evento dos atos {', '.join(map(str, lk.get('acts', [])))} ({pct(lk.get('chance', 0))}). Com as duas na mão depois do chefe do ato 5, a Margem se abre.")
w()
w("### Os finais")
w()
for e in paths.get("endings", []):
    w(f"- **{tr(e['title'])}** (`{e['id']}`): cada final tem sua tela própria e desbloqueia heróis, torres, itens e conquistas (veja *Conquistas*).")
w()

# ------------------------------------------------------------------ 10
h2("Progresso entre partidas")
w(f"**Essência** é ganha em toda partida, mesmo perdendo: `({ess['perFloor']} × paradas + {ess['perElite']} × elites mortos + {ess['perBoss']} × chefes mortos + {ess['win']} por vencer) × bônus da dificuldade`. Ela compra:")
w()
w("- **Melhorias** no Santuário (bônus permanentes pequenos, lista em *Santuário*);")
w("- **Desbloqueios** no Santuário: algumas relíquias e poderes entram na lista de achados. **Torres não são vendidas**: todas vêm de conquistas;")
w("- **Maestria** na tela de heróis: cinco melhorias para cada herói.")
w()
w("**Conquistas** são o sistema principal de desbloqueio. Além de Essência, abrem heróis, formas distorcidas, torres, relíquias, poderes, áreas, atos e portas. Algumas são **secretas**: o jogo mostra só uma dica. Uma torre desbloqueada por conquista **passa a poder aparecer** nas recompensas, lojas e na Invocação.")
w()
w(f"**Velocidade 5x:** depois de **{b.get('fastSpeedWins', 15)} vitórias** as batalhas ganham o botão 5x.")
w()

# ------------------------------------------------------------------ 11
h2("Dificuldade")
w("A dificuldade é escolhida na tela de heróis. Só **Normal** está aberto no começo; **vencer uma partida em um nível abre o próximo**. Cada nível inclui tudo o que está escrito nele e paga mais Essência.")
w()
table(["Nível", "Regras", "Essência extra"],
      [[tr(d["name"]), " ".join(tr(r) for r in d.get("rules", [])), "+" + pct(d.get("essence", 0))] for d in diffs])

# ------------------------------------------------------------------ 12
h2("Perfis, histórico e coleção")
w("- **Perfis:** 3 espaços. Clique no ícone no canto superior direito do menu principal para abrir a lista; dá para criar, renomear e apagar (apagar pede confirmação e faz backup). As configurações valem para todos os perfis.")
w("- **Importar save:** em Configurações → Importar save, escolha a pasta do jogo antigo ou de um save; ele vai para o perfil atual, com backup antes.")
w("- **Histórico de partidas:** no menu e no Santuário. Mostra herói, dificuldade, resultado, ato, tempo, abates, dano, vazamentos, relíquias, torres, poderes, final e o gráfico de cada partida.")
w("- **Coleção:** enciclopédia de relíquias, conjuntos, torres, poderes, heróis e inimigos que você já viu. Cada coisa desbloqueada mostra **qual conquista a abriu e o que foi feito**. Também dá para abri-la (só leitura) e ver o mapa pelo menu durante a partida.")
w("- **Atualizações:** o jogo procura versões novas sozinho, mas só instala quando você clica, e faz backup dos saves antes.")
w()

# ------------------------------------------------------------------ 13
h2("Dicas de estratégia")
w("**Primeiras partidas**")
w()
w("1. Jogue com Rowan: o primeiro vazamento de cada onda não causa dano.")
w("2. Construa nos **cantos de dentro** das curvas, onde a torre cobre a estrada duas vezes, e nas runas.")
w("3. Tenha sempre pelo menos uma boa torre antiaérea.")
w("4. Poucas torres melhoradas costumam vencer muitas no nível 1, mas olhe as sinergias: o próximo nível pode estar a uma torre barata de distância.")
w("5. Leia o alerta *Passou direto* depois de cada onda e construa a resposta antes da próxima.")
w()
w("**Ficando melhor**")
w()
w("1. Lute contra elites cedo no ato, com vida cheia: relíquias cedo rendem por mais tempo.")
w("2. Olhe o chefe no começo do ato e monte o time contra ele (voa? tem muita armadura? precisa de muitos acertos pequenos?).")
w("3. Não gaste tudo antes do chefe morrer: guarde mana e um poder para a forma seguinte.")
w("4. Escolha uma ou duas etiquetas até o ato 2 e pegue o que as alimenta.")
w("5. Um chefe no portão bate todo segundo: deixe dano perto do castelo e algo que congele.")
w("6. Pular uma carta é permitido e às vezes é o certo.")
w()

# ------------------------------------------------------------------ 14
h2("Controles e configurações")
table(["Tecla", "Ação"], [
    ["`1`–`9`", "Escolher um projeto (`0` vira a página)"], ["Clique / `Shift`+clique", "Construir / continuar construindo"],
    ["Botão direito", "Cancelar"], ["`Espaço`", "Começar a próxima onda"], ["`Q` `W` `E` `R`", "Poderes"],
    ["`U` / `S` / `T`", "Melhorar / vender / mudar o alvo"], ["`P` / `F` ou `Tab`", "Pausar / velocidade"],
    ["`D`", "Números de dano"], ["`M` / `F11`", "Mudo / tela cheia"], ["`H` / `Esc`", "Ajuda / menu"],
    ["`F1`", "Painel de desenvolvedor (com o modo dev liberado)"],
])
w("Configurações: idioma (português e inglês), volume de música e efeitos, mudo em segundo plano, tremor de tela, partículas, velocidade padrão, ondas automáticas, pausar ao perder o foco, tela cheia, atualizações e importar save.")
w()
w("**Salvamento:** o jogo salva entre as telas. Se você sair no meio de uma batalha, ela recomeça com o mesmo mapa e as mesmas ondas, então não dá para sortear de novo.")
w()

# ------------------------------------------------------------------ 15 áreas
h2("Áreas (mapas) uma por uma")
w("Cada ato sorteia uma das áreas abertas para aquele número de ato. Áreas trancadas abrem por conquista; as áreas das portas só aparecem pelo caminho certo.")
w()
for a in sorted(acts, key=lambda x: (x["act"], x["id"])):
    w(f"### {tr(a['name'])} (ato {a['act']})")
    w()
    w(f"*{tr(a.get('subtitle', ''))}*")
    w()
    shapes = ", ".join(SHAPE.get(k, k) for k in a.get("maps", {}))
    wv = a.get("waves", {})
    lock = "Pelo caminho: " + tr(next((d["name"] for d in paths.get("doors", []) if d.get("biome") == a["id"]), "")) if a.get("path") \
        else (how(a["id"]) if a.get("locked") else "Aberta desde o início")
    table(["", ""], [
        ["Andares", a.get("floors")], ["Mana inicial", a.get("startMana")],
        ["Ondas (comum / elite / chefe)", f"{wv.get('normal')} / {wv.get('elite')} / {wv.get('boss')}"],
        ["Formatos de estrada", shapes], ["Chance de dois portais", pct(a.get("twoLaneChance", 0))],
        ["Como abrir", lock],
    ])
    pool = [tr(E[p["enemy"]]["name"]) for p in a.get("pool", []) if p.get("enemy") in E]
    w("**Inimigos:** " + ", ".join(dict.fromkeys(pool)) + ".")
    w()
    bl = []
    for bid in a.get("bosses", []):
        bid = bid if isinstance(bid, str) else bid.get("id") or bid.get("enemy")
        if bid in E:
            chain = boss_chain(bid)
            extra = ("; pode virar " + ", ".join(f"{tr(E[f]['name'])} ({pct(c)})" for c, f in chain if f in E)) if chain else ""
            bl.append(tr(E[bid]["name"]) + extra)
    w("**Chefes:** " + "; ".join(bl) + ".")
    w()

# ------------------------------------------------------------------ 16 heróis
h2("Heróis")
w("![Tela de heróis](screenshots/heroes.png)")
w()
w("Começam abertos Rowan e Pyra. Cada herói tem PV, ouro inicial, torres iniciais, uma regra especial e 5 melhorias de Maestria. A **forma distorcida** de cada herói tem regras mais duras e estranhas e é aberta por uma vitória especial.")
w()
for hd in heroes:
    alt = hd.get("variantOf")
    w(f"### {tr(hd['name'])}, {tr(hd.get('title', ''))}" + (" (distorcido)" if alt else ""))
    w()
    w(tr(hd.get("description", "")))
    w()
    st = [tr(T[t]["name"]) for t in hd.get("starterTowers", []) if t in T]
    pw = [tr(P[p]["name"]) for p in hd.get("startPowers", []) if p in P]
    rows = [["PV máximo", hd.get("maxHp")], ["Ouro inicial", hd.get("startGold")], ["Torres iniciais", ", ".join(st)]]
    if pw:
        rows.append(["Poderes iniciais", ", ".join(pw)])
    if hd.get("luck"):
        rows.append(["Sorte", hd["luck"]])
    if hd.get("rerolls"):
        rows.append(["Trocas extras", hd["rerolls"]])
    rows.append(["Como desbloquear", how(hd["id"]) if hd.get("locked") else "Aberto desde o início"])
    table(["", ""], rows)
    w("**Maestria:** " + " · ".join(f"{i}. {tr(m['description'])} ({m['cost']})" for i, m in enumerate(hd.get("mastery", []), 1)))
    w()

# ------------------------------------------------------------------ 17 torres
h2("Torres")
w(f"Todas as {len(towers)} torres, por raridade. *Projétil, Raio...* é o tipo de ataque. Os números são do nível 1; níveis 2 e 3 e as formas finais vêm embaixo. Torres marcadas 🔒 só entram na lista de achados depois da conquista indicada.")
w()
for r in RAR:
    group = [t for t in towers if t.get("rarity", "common") == r]
    if not group:
        continue
    w(f"### Torres {RARITY[r].lower()}s" if r not in ("boss",) else "### Torres de chefe")
    w()
    for t in group:
        s = t.get("stats", {})
        bits = []
        if "damage" in s:
            bits.append(f"dano {num(s['damage'])}")
        if "cooldown" in s:
            bits.append(f"a cada {num(s['cooldown'])} s")
        if "range" in s:
            bits.append(f"alcance {num(s['range'])}")
        if s.get("hit_air"):
            bits.append("acerta voadores")
        lock = " 🔒" if t.get("locked") else ""
        w(f"**{tr(t['name'])}**{lock} · {DMG.get(t.get('damageType', 'none'), t.get('damageType'))} · {KIND.get(t.get('kind'), t.get('kind'))} · {t['cost']} de mana · etiquetas: {', '.join(TAG.get(g, g) for g in t.get('tags', []))}")
        w()
        w(f"{tr(t['description'])} ({', '.join(bits)})")
        w()
        ups = [f"nível {i}: {u['cost']} de mana, " + ", ".join(mod(m) for m in u.get("mods", [])) for i, u in enumerate(t.get("upgrades", []), 2)]
        brs = [f"**{tr(br['name'])}** ({br['cost']}): {tr(br.get('description', ''))}" for br in t.get("branches", [])]
        if ups:
            w("- " + "; ".join(ups))
        if brs:
            w("- Formas finais: " + " · ".join(brs))
        if t.get("locked"):
            w(f"- Como desbloquear: {how(t['id'])}")
        w()

# ------------------------------------------------------------------ 18 poderes
h2("Poderes")
table(["Poder", "Raridade", "Recarga", "Efeito", "Como desbloquear"],
      [[tr(p["name"]), rarity(p), f"{num(p.get('cooldown', 0))} s", tr(p["description"]),
        how(p["id"], p.get("locked"), p.get("unlockCost", 0)) if p.get("locked") else "Aberto"] for p in
       sorted(powers, key=lambda x: RAR.index(x.get("rarity", "common")))])

# ------------------------------------------------------------------ 19 relíquias
h2("Relíquias")
set_of = {rid: s for s in sets for rid in s.get("relics", [])}
for r in RAR:
    group = [x for x in relics if x.get("rarity", "common") == r]
    if not group:
        continue
    w(f"### Relíquias {RARITY[r].lower()}s ({len(group)})" if r != "boss" else f"### Relíquias de chefe ({len(group)})")
    w()
    table(["Relíquia", "Efeito", "Conjunto", "Como conseguir"],
          [[tr(x["name"]), tr(x["description"]), tr(set_of[x["id"]]["name"]) if x["id"] in set_of else "",
            how(x["id"], x.get("locked"), x.get("unlockCost", 0)) if x.get("locked") else "Na lista desde o início"] for x in group])

# ------------------------------------------------------------------ 20 conjuntos
h2("Conjuntos de relíquias")
table(["Conjunto", "Precisa de", "Bônus", "Relíquias"],
      [[tr(s["name"]), s.get("need", 3), tr(s["description"]), ", ".join(tr(R[r]["name"]) for r in s.get("relics", []) if r in R)] for s in sets])

# ------------------------------------------------------------------ 21 sinergias
h2("Sinergias")
table(["Sinergia", "Etiqueta", "Níveis"],
      [[tr(s["name"]), TAG.get(s.get("tag"), "várias"), " · ".join(f"{t.get('count')}: {tr(t.get('description', ''))}" for t in s.get("tiers", []))] for s in synergies])
tags = {}
for t in towers:
    for tg in t.get("tags", []):
        tags.setdefault(tg, []).append(tr(t["name"]))
w("**Torres por etiqueta:**")
w()
for tg in sorted(tags):
    w(f"- **{TAG.get(tg, tg)}:** {', '.join(tags[tg])}")
w()

# ------------------------------------------------------------------ 22 presságios
h2("Presságios")
table(["Presságio", "Tipo", "Efeito"], [[tr(o["name"]), "Maldição" if o.get("curse") else "Bênção", tr(o["description"])] for o in omens])

# ------------------------------------------------------------------ 23 eventos
h2("Eventos")
for ev in events:
    w(f"### {tr(ev.get('title', ev['id']))}")
    w()
    if ev.get("text"):
        w(f"*{tr(ev['text'])}*")
        w()
    for c in ev.get("choices", []):
        w(f"- **{tr(c.get('label', ''))}**: {tr(c.get('description', ''))}")
    w()

# ------------------------------------------------------------------ 24 inimigos
h2("Lista de inimigos")
area_of = {}
for a in acts:
    for p in a.get("pool", []) + a.get("elites", []) if isinstance(a.get("elites", []), list) else a.get("pool", []):
        eid = p.get("enemy") if isinstance(p, dict) else p
        area_of.setdefault(eid, []).append(tr(a["name"]))
rows = []
for e in normal:
    rows.append([tr(e["name"]), e["hp"], num(e["speed"]), e.get("armor", 0), e.get("leak", 1), "sim" if e.get("flying") else "",
                 ", ".join(dict.fromkeys(area_of.get(e["id"], []))), tr(e["description"])])
table(["Inimigo", "Vida", "Velocidade", "Armadura", "Vazamento", "Voa", "Onde", "Descrição"], rows)

# ------------------------------------------------------------------ 25 chefes
h2("Lista de chefes")
boss_area = {}
for a in acts:
    for bid in a.get("bosses", []):
        bid = bid if isinstance(bid, str) else bid.get("id") or bid.get("enemy")
        boss_area.setdefault(bid, []).append(tr(a["name"]))
rows = []
for e in bosses:
    chain = boss_chain(e["id"])
    rows.append([tr(e["name"]), e["hp"], e.get("armor", 0), ", ".join(boss_area.get(e["id"], [])) or "forma de outro chefe",
                 ", ".join(f"{tr(E[f]['name'])} ({pct(c)})" for c, f in chain if f in E), tr(e["description"])])
table(["Chefe", "Vida", "Armadura", "Área", "Pode virar", "Descrição"], rows)
w("O presságio *Bis Amaldiçoado* e as dificuldades altas aumentam as chances de transformação.")
w()

# ------------------------------------------------------------------ 26 afixos
h2("Afixos de elite")
table(["Afixo", "Efeito"], [[tr(x["name"]), tr(x["description"])] for x in affixes])

# ------------------------------------------------------------------ 27 santuário
h2("Santuário (melhorias permanentes)")
table(["Melhoria", "Grupo", "Efeito", "Custo por nível"],
      [[tr(p["name"]), CAT.get(p.get("category", ""), ""), tr(p["description"]), " / ".join(map(str, p.get("costs", [])))] for p in perks])

# ------------------------------------------------------------------ 28 maestria de torres
h2("Maestria e visuais de torre")
ms = b["mastery"]
w(f"Usar o mesmo tipo de torre dá **XP de maestria** para ele (por onda sobrevivida, dano causado, abates e formas finais). Os níveis pedem {', '.join(map(str, ms['levels'][1:]))} de XP. Os níveis abrem **visuais novos** para a torre: duas versões redesenhadas e uma dourada. Escolha o visual na Coleção, na página da torre.")
w()

# ------------------------------------------------------------------ 29 conquistas
h2("Conquistas")
w("As secretas aparecem com a dica primeiro; a explicação completa fica escondida (clique para abrir).")
w()
cats = {}
for a in achievements:
    cats.setdefault(a.get("category", "outras"), []).append(a)
for cat, lst in cats.items():
    w(f"### {CAT.get(cat, cat.capitalize())}")
    w()
    rows = []
    for a in lst:
        unl = []
        for u in a.get("unlocks", []):
            name = (T.get(u) or R.get(u) or P.get(u) or H.get(u) or next((x for x in acts if x["id"] == u), None) or {}).get("name", u)
            unl.append(tr(name))
        desc = tr(a["description"])
        if a.get("hidden"):
            desc = f"*Secreta.* Dica: {tr(a.get('hint') or '???')} <details><summary>ver</summary>{esc(desc)}</details>"
        rows.append([tr(a["name"]), desc, ", ".join(unl), a.get("essence", 0)])
    table(["Conquista", "Como conseguir", "Desbloqueia", "Essência"], rows)

# ------------------------------------------------------------------ 30 dev
h2("Modo desenvolvedor")
w("Liberado em Configurações → Desenvolvedor com a senha do dono do jogo (o jogo guarda só um hash dela). Abre com **F1** ou com a aba DEV na borda esquerda.")
w()
w("- **Dar:** qualquer torre, relíquia, poder, ouro, PV, mana, Essência; torres dadas podem ser construídas na hora.")
w("- **Batalha:** ver todas as próximas ondas, criar inimigos, mudar a velocidade (fica salva entre batalhas).")
w("- **Inspecionar:** todos os números da torre e do inimigo selecionados e de onde vêm, editar dano/velocidade/alcance e a vida de inimigos, ligar alcances de todas as torres, tirar e repor pedras, registro de dano.")
w("- **Partida, conquistas, laboratório de sorte (RNG lab) e dados:** pular de ato e caminho, ganhar conquistas (as secretas mostram a explicação), rolar recompensas e apostas milhares de vezes e comparar com as chances, recarregar os dados.")
w("- **Perfis:** espaços extras e uma tela para criar um perfil personalizado ou começar do zero.")
w("- **Aparência do painel:** no topo do painel, **Tamanho** (40% a 100%), **Opacidade** (25% a 100%) e **Jogo ativo** (o jogo continua rodando e recebendo cliques fora do painel). Arraste o painel pelo título para mudar de lugar.")
w()

OUT.write_text("\n".join(lines) + "\n", encoding="utf-8")
print(f"escrito {OUT.relative_to(ROOT)} ({len(lines)} linhas)")
