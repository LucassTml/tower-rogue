#!/usr/bin/env python3
"""Gera docs/COMO_DESBLOQUEAR.md (pt-BR) a partir dos arquivos de dados do jogo.

Uso (na pasta do projeto):  python3 tools/docs/como_desbloquear.py
Os nomes e textos vêm de src/main/resources/data/*.json e são traduzidos com
src/main/resources/lang/pt.txt, então a lista fica certa sempre que os dados mudam.
"""
import json
import pathlib
import re

ROOT = pathlib.Path(__file__).resolve().parents[2]
DATA = ROOT / "src/main/resources/data"
LANG = ROOT / "src/main/resources/lang/pt.txt"
OUT = ROOT / "docs/COMO_DESBLOQUEAR.md"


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


# Como em ui/Lang.java: o modelo com mais texto fixo vence.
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
        nums = [g for g, k in zip(m.groups(), kinds) if k == "#"]
        texts = [tr(g) for g, k in zip(m.groups(), kinds) if k == "{}"]
        for n in nums:
            out = out.replace("#", n, 1)
        for t in texts:
            out = out.replace("{}", t, 1)
        return out
    # Frases longas sem tradução inteira: tenta frase por frase.
    pieces = re.split(r"(?<=[.!?])\s+", s)
    if len(pieces) > 1:
        return " ".join(tr(p) for p in pieces)
    return s


def esc(s):
    return s.replace("|", "\\|")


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

by_unlock = {}
for a in achievements:
    for u in a.get("unlocks", []):
        by_unlock.setdefault(u, []).append(a)

RARITY = {"common": "Comum", "uncommon": "Incomum", "rare": "Rara", "epic": "Épica", "legendary": "Lendária", "boss": "De chefe"}


def rarity(x):
    return RARITY.get(x.get("rarity", "common").lower(), x.get("rarity", ""))


def how(id_, cost=0):
    """Texto de como desbloquear: conquistas (e preço no Santuário, se houver)."""
    ways = []
    for a in by_unlock.get(id_, []):
        extra = " (conquista secreta)" if a.get("hidden") else ""
        ways.append(f"**{esc(tr(a['name']))}**{extra}: {esc(tr(a['description']))}")
    if cost:
        ways.append(f"Ou compre no Santuário por **{cost} Essência**")
    return "<br>".join(ways) if ways else "Disponível desde o início."


def table(header, rows):
    out = ["| " + " | ".join(header) + " |", "|" + "---|" * len(header)]
    out += ["| " + " | ".join(r) + " |" for r in rows]
    return "\n".join(out)


md = []
w = md.append
w("# Como desbloquear tudo em Twice Cursed")
w("")
w("> Arquivo gerado por `tools/docs/como_desbloquear.py` a partir dos dados do jogo. Não edite à mão: rode o script de novo.")
w("")
w("## Como o progresso funciona")
w("")
w("- **Conquistas** são o caminho principal: cada uma pede algo (vencer, derrotar um chefe, montar uma combinação...) e muitas "
  "desbloqueiam conteúdo novo e dão **Essência**. O conteúdo desbloqueado passa a aparecer nas partidas seguintes.")
w("- **Essência** é ganha em toda partida, mesmo perdendo. Ela compra **melhorias permanentes** e algumas **relíquias e poderes** no "
  "**Santuário**, e as **maestrias** dos heróis na tela de heróis. **Torres nunca são vendidas**: cada torre bloqueada vem de uma conquista.")
w("- Cada **perfil** (são 3 espaços no topo do menu principal) tem o próprio progresso. As configurações valem para todos.")
w("- A **Coleção** mostra, em cada item desbloqueado, qual conquista o abriu e o que foi feito. O **Histórico de partidas** guarda as últimas partidas com gráfico.")
w("")

# ---------------- dificuldades
w("## Níveis de dificuldade")
w("")
w("A dificuldade é escolhida na tela de heróis. Só **Normal** está aberto no começo; **vencer uma partida em um nível abre o próximo**. "
  "Cada nível lista todos os seus efeitos (eles não se somam aos níveis de baixo) e dá mais Essência.")
w("")
rows = []
levels = balance["difficulty"]
for i, d in enumerate(levels):
    unlock = "Aberto desde o início." if i == 0 else f"Vença uma partida no {tr(levels[i - 1]['name'])}."
    bonus = f"+{round(d.get('essence', 0) * 100)}%" if d.get("essence") else "—"
    rows.append([f"**{tr(d['name'])}**", "<br>".join(esc(tr(r)) for r in d["rules"]), unlock, bonus])
w(table(["Nível", "O que muda", "Como abrir", "Essência"], rows))
w("")
w(f"**Velocidade 5x:** depois de **{balance.get('fastSpeedWins', 15)} vitórias** (em qualquer dificuldade) as batalhas ganham o botão 5x "
  "(e a tecla F passa por ele). A conquista *" + tr("Need for Speed") + "* marca esse momento.")
w("")

# ---------------- torres, relíquias, poderes
for title, items, kind in (("Torres", towers, "tower"), ("Relíquias", relics, "relic"), ("Poderes", powers, "power")):
    locked = [x for x in items if x.get("locked")]
    w(f"## {title} bloqueadas" if kind != "power" else "## Poderes bloqueados")
    w("")
    w(f"{len(items)} no total, {len(items) - len(locked)} disponíveis desde o início e {len(locked)} para desbloquear.")
    w("")
    rows = []
    for x in locked:
        cost = 0 if kind == "tower" else x.get("unlockCost", 0)
        rows.append([f"**{esc(tr(x['name']))}**", rarity(x), how(x["id"], cost)])
    w(table(["Nome", "Raridade", "Como desbloquear"], rows))
    w("")

# ---------------- heróis e formas distorcidas
base = [h for h in heroes if not h.get("variantOf")]
twisted = [h for h in heroes if h.get("variantOf")]
names = {h["id"]: tr(h["name"]) for h in heroes}
w("## Heróis")
w("")
w(table(["Herói", "Título", "Como desbloquear"],
        [[f"**{esc(tr(h['name']))}**", esc(tr(h.get("title", ""))), how(h["id"]) if h.get("locked") else "Disponível desde o início."] for h in base]))
w("")
w("## Formas distorcidas")
w("")
w("Cada herói tem uma versão distorcida, com outra regra especial. Ela aparece ao lado do herói na tela de heróis.")
w("")
w(table(["Forma", "De", "Como desbloquear"],
        [[f"**{esc(tr(h['name']))}**, {esc(tr(h.get('title', '')))}", esc(names.get(h["variantOf"], h["variantOf"])), how(h["id"])] for h in twisted]))
w("")

# ---------------- áreas, atos, caminhos, finais
w("## Áreas (biomas) e atos")
w("")
w("Cada ato sorteia uma das áreas abertas daquele ato. As áreas dos atos 5 e 6 só são alcançadas pelas portas da Encruzilhada.")
w("")
rows = []
for a in acts:
    if a["act"] >= 5:
        continue
    rows.append([f"**{esc(tr(a['name']))}**", str(a["act"]), how(a["id"]) if a.get("locked") else "Disponível desde o início."])
w(table(["Área", "Ato", "Como desbloquear"], rows))
w("")
w(f"- **Ato 4:** {how('act4')}")
w(f"- **A Encruzilhada** (depois do chefe do ato 4, a estrada se divide): {how('crossroads')}")
w("")
w("## Caminhos e finais")
w("")
endings = {e["id"]: e for e in paths["endings"]}
rows = []
for d in paths["doors"]:
    area = next((a for a in acts if a["id"] == d.get("biome")), None)
    end = endings.get(d.get("ending"), {})
    rows.append([f"**{esc(tr(d['name']))}**", esc(tr(area["name"])) if area else "", str(d.get("act", "")),
                 esc(tr(d.get("locked", ""))), f"*{esc(tr(end.get('title', '')))}*"])
w(table(["Porta", "Área", "Ato", "Como abrir", "Final"], rows))
w("")
w(f"- **{tr(next(d['name'] for d in paths['doors'] if d['id'] == 'bleeding'))}:** {how('bleeding_door')}")
w(f"- **Metades da chave** (para a última porta): {how('key_halves')} Uma metade fica com o Porteiro "
  f"(aparece nos atos {', '.join(map(str, paths['gatekeeper']['acts']))}), a outra atrás de uma Porta Trancada "
  f"(atos {', '.join(map(str, paths['lockedDoor']['acts']))}).")
w("")
rows = []
for e in paths["endings"]:
    found = [f"**{esc(tr(a['name']))}**: {esc(tr(a['description']))}" for a in achievements
             if any(c.get("stat") == "ending." + e["id"] for c in a.get("conditions", []))]
    rows.append([f"*{esc(tr(e['title']))}*", "<br>".join(found) or "—"])
w(table(["Final", "Conquista ao alcançar"], rows))
w("")

# ---------------- Santuário
w("## Santuário: melhorias permanentes")
w("")
w("Compradas com Essência e aplicadas no começo de toda partida. Relíquias e poderes com preço também ficam à venda lá.")
w("")
GROUP = {"defense": "Defesa", "economy": "Economia", "battle": "Batalha", "fortune": "Sorte"}
w(table(["Melhoria", "Grupo", "Efeito por nível", "Preços (Essência)"],
        [[f"**{esc(tr(p['name']))}**", GROUP.get(p.get("category", ""), ""), esc(tr(p["description"])), " / ".join(map(str, p["costs"]))]
         for p in perks]))
w("")

# ---------------- explicações
w("## Itens, conjuntos e sinergias")
w("")
w("### Os três tipos de item")
w("")
w("- **Torres** são construídas no campo de batalha com **mana**. Cada torre tem etiquetas (fogo, gelo, natureza...), "
  "pode ser melhorada durante a batalha e tem ramos de melhoria. Fora da batalha você junta **projetos** (blueprints) "
  "das torres e os melhora em forjas e lojas.")
w("- **Relíquias** são passivas: ficam com você a partida toda e mudam regras (mais ouro, dano extra, efeitos ao matar...). "
  "Algumas formam **conjuntos**.")
w("- **Poderes** são feitiços ativos usados na batalha; cada um tem tempo de recarga.")
w("- **Raridade** (Comum, Incomum, Rara, Épica, Lendária, De chefe) indica a força e o quão difícil é encontrar o item. "
  "Relíquias de chefe só aparecem como recompensa de chefe.")
w("")
w("### Conjuntos de relíquias")
w("")
w("Juntar o número pedido de relíquias de um conjunto na mesma partida transforma o herói e ativa um bônus extra.")
w("")
relic_names = {r["id"]: tr(r["name"]) for r in relics}
w(table(["Conjunto", "Precisa", "Bônus", "Relíquias"],
        [[f"**{esc(tr(s['name']))}**", f"{s.get('need', 3)} de {len(s['relics'])}", esc(tr(s["description"])),
          ", ".join(esc(relic_names.get(r, r)) for r in s["relics"])] for s in sets]))
w("")
w("### Sinergias de torres")
w("")
w("Sinergias ativam sozinhas durante a batalha, contando as torres de pé no campo com a mesma etiqueta. "
  "Cada nível pede mais torres e dá um bônus maior.")
w("")
rows = []
for s in synergies:
    need = ("todas as etiquetas: " + ", ".join(s["requiresAll"])) if s.get("requiresAll") else f"etiqueta *{s.get('tag', '')}*"
    tiers = "<br>".join(f"{t['count']}: {esc(tr(t['description']))}" for t in s["tiers"])
    rows.append([f"**{esc(tr(s['name']))}**", need, tiers])
w(table(["Sinergia", "Conta", "Níveis (torres: bônus)"], rows))
w("")
w("### Maestria de torres")
w("")
w("Toda torre ganha experiência quando é usada. Os níveis de maestria liberam **visuais** (skins) para aquela torre, "
  "escolhidos na Coleção.")
w("")

OUT.write_text("\n".join(md) + "\n", encoding="utf-8")
print(f"escrito {OUT.relative_to(ROOT)} ({len(md)} linhas)")
