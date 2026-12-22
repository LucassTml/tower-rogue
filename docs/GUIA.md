# Twice Cursed: o guia completo

> Gerado por `tools/docs/guia.py` a partir dos dados do jogo (versão alpha 3.2). Não edite à mão: mude o jogo ou o script e rode de novo.
> Este arquivo junta e substitui o antigo guia em inglês e o *Como desbloquear*.

## Sumário

1. [O jogo em um minuto](#1-o-jogo-em-um-minuto)
2. [Os três ciclos e as três moedas](#2-os-três-ciclos-e-as-três-moedas)
3. [Uma partida do início ao fim](#3-uma-partida-do-início-ao-fim)
4. [Batalha](#4-batalha)
5. [Dano e efeitos](#5-dano-e-efeitos)
6. [Como um time fica forte](#6-como-um-time-fica-forte)
7. [O mapa e suas paradas](#7-o-mapa-e-suas-paradas)
8. [Inimigos, elites e chefes](#8-inimigos-elites-e-chefes)
9. [Caminhos, portas e finais](#9-caminhos-portas-e-finais)
10. [Progresso entre partidas](#10-progresso-entre-partidas)
11. [Dificuldade](#11-dificuldade)
12. [Perfis, histórico e coleção](#12-perfis-histórico-e-coleção)
13. [Dicas de estratégia](#13-dicas-de-estratégia)
14. [Controles e configurações](#14-controles-e-configurações)
15. [Áreas (mapas) uma por uma](#15-áreas-mapas-uma-por-uma)
16. [Heróis](#16-heróis)
17. [Torres](#17-torres)
18. [Poderes](#18-poderes)
19. [Relíquias](#19-relíquias)
20. [Conjuntos de relíquias](#20-conjuntos-de-relíquias)
21. [Sinergias](#21-sinergias)
22. [Presságios](#22-presságios)
23. [Eventos](#23-eventos)
24. [Lista de inimigos](#24-lista-de-inimigos)
25. [Lista de chefes](#25-lista-de-chefes)
26. [Afixos de elite](#26-afixos-de-elite)
27. [Santuário (melhorias permanentes)](#27-santuário-melhorias-permanentes)
28. [Maestria e visuais de torre](#28-maestria-e-visuais-de-torre)
29. [Conquistas](#29-conquistas)
30. [Modo desenvolvedor](#30-modo-desenvolvedor)

## 1. O jogo em um minuto

Twice Cursed é um **tower defense** jogado como **roguelike**.

- **Tower defense:** inimigos andam por uma estrada até o seu castelo. Você constrói torres do lado da estrada e elas lutam sozinhas.
- **Roguelike:** você joga uma *partida* por vez. Estradas, recompensas, lojas e chefes mudam a cada partida. Se o castelo cair, a partida acaba, mas o que você desbloqueou fica.

Você **coleciona as torres pelo caminho**, junto com relíquias que mudam as regras, então cada partida vira uma máquina diferente. As inspirações são *Slay the Spire* (mapa com bifurcações, escolher 1 de 3) e *The Binding of Isaac* (itens estranhos que se combinam, chefes que viram outros chefes, caminhos secretos e humor sombrio).

|  | Quantidade |
|---|---|
| Heróis | 28 (14 + uma forma distorcida de cada) |
| Torres | 53, cada uma com 2 formas finais |
| Poderes | 20 |
| Relíquias | 114, mais 13 bônus de conjunto |
| Sinergias | 15 |
| Áreas | 15, em até 6 atos |
| Inimigos | 80 comuns e 38 chefes (contando as formas) |
| Eventos / presságios / afixos de elite | 36 / 19 / 15 |
| Conquistas | 137 (14 secretas) |
| Dificuldades | 4 |
| Finais | 4 |

### Palavras que você precisa saber

| Palavra | Significado |
|---|---|
| **Partida** | Uma tentativa completa, de escolher o herói até vencer ou morrer |
| **Ato** | Um capítulo da partida: um mapa com paradas e um chefe no topo |
| **Projeto** (blueprint) | O direito de construir um tipo de torre. Com ele você constrói quantas puder pagar (no máximo 2 iguais ao mesmo tempo), em toda batalha |
| **Vazamento** | Um inimigo que chega ao castelo e tira vida (PV) |
| **Relíquia** | Item passivo que dura a partida inteira |
| **Poder** | Magia que você mesmo lança na batalha |
| **Presságio** | Maldição ou bênção que vale para um ato inteiro |
| **Essência** | Moeda permanente, guardada quando a partida acaba |

## 2. Os três ciclos e as três moedas

Esta é a ideia mais importante do jogo. São três ciclos, um dentro do outro, cada um com sua moeda.

| Ciclo | Pergunta que você responde | Moeda | Quando zera |
|---|---|---|---|
| **Batalha** | Onde construo e o que melhoro agora? | **Mana** | A cada batalha |
| **Partida** | Que máquina estou montando? Que riscos aceito? | **Ouro** e **PV** | Quando a partida acaba |
| **Perfil** | O que desbloqueio depois? | **Essência** | Nunca |

Duas regras ligam os ciclos:

1. **As torres somem depois de cada batalha, mas os projetos ficam.** Você reconstrói num mapa novo toda vez. O que cresce é a sua *lista de opções*, não a base.
2. **A vida (PV) não volta depois da batalha.** Uma vitória desleixada na batalha 3 pode te matar na batalha 9. Só a fogueira, o curandeiro da loja, alguns eventos e a troca de ato curam.

## 3. Uma partida do início ao fim

1. **Perfil:** o ícone no canto superior direito do menu abre os 3 espaços de perfil. Cada um tem progresso próprio.
2. **Herói e dificuldade:** na tela de heróis você escolhe o herói, a forma normal ou distorcida, a dificuldade e, se quiser, uma *semente* (qualquer texto) para repetir um mapa. À direita fica a trilha de **Maestria** do herói (5 melhorias pagas com Essência).
3. **A Invocação:** o jogo dá cartas aleatórias: **3 torres, 1 relíquia e 1 poder**. Você fica com todas. Há **2 trocas** (mais com alguns heróis e melhorias); cada troca substitui uma carta.

| Comum | Incomum | Rara | Épica | Lendária |
|---|---|---|---|---|
| 58% | 28% | 11% | 2,6% | 0,4% |

Essas são as chances base. Cada ponto de **Sorte** deixa as raridades melhores mais prováveis (+12% por raridade acima de comum, por ponto). A sorte vale também para recompensas e lojas.

4. **O Santuário do caminho (Wayshrine):** escolha um presente: 100 de ouro, +8 de PV máximo, uma melhoria de projeto ou uma relíquia comum aleatória.
5. **Viaje, lute, escolha, repita:** suba pelo mapa do ato escolhendo as paradas até o chefe.
6. **Troca de ato:** vencer o chefe leva ao próximo ato e cura **70% da vida que falta**.
7. **O fim:** vencendo ou perdendo, você vê um gráfico da partida (PV, ouro, dano, abates, vazamentos, relíquias), o time final, as conquistas novas e a Essência ganha. A partida fica salva no **Histórico de partidas**.

Uma partida tem **3 atos** no começo. Vencer abre o ato 4, e o ato 4 leva às portas dos atos 5 e 6 (veja *Caminhos, portas e finais*).

## 4. Batalha

![Uma batalha](screenshots/battle.png)

### Lendo a tela

| Onde | O quê |
|---|---|
| Topo à esquerda | PV, ouro, o ato e o ícone do presságio, se houver |
| Topo à direita | Suas relíquias (passe o mouse para ler) |
| Borda do mapa | O **portal** roxo de onde os inimigos saem |
| Castelo | O que você defende |
| Pedras azuis brilhando | **Runas**: uma torre construída nelas ganha +20% alcance, +15% dano |
| Círculo tracejado | Alcance da torre selecionada |
| Rótulos embaixo do mapa | Sinergias ativas |
| Lateral esquerda | Alerta **Passou direto**: inimigos que chegaram ao castelo porque nada que você tinha podia feri-los (passe o mouse para ver o que teria funcionado) |
| Painel direito | Mana, contador de ondas, velocidade, poderes, projetos e a torre selecionada |

### Como uma batalha corre

1. O mapa aparece e **nada se mexe até você começar a onda 1**. Planeje à vontade: vender devolve **100%** até lá.
2. Aperte **Espaço** para começar a onda.
3. Gaste a mana que ganha em torres e melhorias, mesmo com o jogo pausado.
4. A próxima onda só começa quando a atual termina. **Não dá para chamar ondas antes.**
5. Sobreviva a todas as ondas para vencer. Chegou a 0 PV, a partida acaba. Depois da onda 1, vender devolve 70%.

Batalhas comuns têm de 6 ondas para cima, elites 7 e chefes 9 no ato 1; os atos seguintes têm mais.

### Mana

| Fonte | Quanto |
|---|---|
| Começo da batalha | ato 1: 160, ato 2: 230, ato 3: 340, ato 4: 580, ato 5: 800, ato 6: 1000 |
| Abates | O valor de cada inimigo × o multiplicador do ato; elites pagam o dobro. A partir do ato 3 cada abate rende um pouco menos (98%, 96%, 94%, 92%). Com mais de 350 × multiplicador do ato de mana guardada, os abates pagam menos (até 25%); depois de 140 abates numa batalha também (até 60%) |
| Terminar a onda *n* | (26 + 6 × (n − 1)) × multiplicador do ato |
| Torres de economia | Laboratório Alquímico, Cofre Amaldiçoado e outras com renda |

### Torres: construir, melhorar, especializar

Toda torre segue o mesmo caminho dentro da batalha: **nível 1** (custo de construção) → **nível 2** → **nível 3** → **forma final A ou B**. As formas finais são permanentes para aquela torre e uma exclui a outra. Duas torres iguais podem escolher formas diferentes.

Você pode ter **no máximo 2 torres do mesmo tipo** em campo ao mesmo tempo. Vendeu uma, pode construir outra.

**Mira:** cada torre de ataque tem uma prioridade que muda com **T**: *Primeiro* (mais perto do castelo), *Último*, *Mais forte*, *Mais fraco*, *Mais perto* (da torre).

### Tipos de ataque

| Tipo | O que faz |
|---|---|
| Projétil | Dispara tiros; a maioria persegue o alvo, morteiros miram onde o inimigo *vai estar* |
| Corrente | Raio instantâneo que salta; cada salto causa 15% menos |
| Pulso | Acerta tudo no alcance de uma vez |
| Raio | Fica num alvo e fica mais forte quanto mais tempo segura |
| Cone | Acerta tudo na frente da torre |
| Linha | Atravessa tudo em linha reta |
| Campo | Afeta o tempo todo tudo no alcance |
| Armadilha | Põe espinhos na estrada; eles acumulam entre as ondas |
| Serra | Uma lâmina que vai e volta |
| Enxame | Abelhas que caçam inimigos pelo mapa |
| Nuvem | Uma tempestade que segue os inimigos |
| Vórtice | Puxa grupos para um ponto |
| Suporte | Não ataca; fortalece torres por perto |
| Gerador | Não ataca; produz mana durante as ondas |

### Estradas e obstáculos

O campo é uma grade de 15 × 10 gerada a cada batalha. Formatos de estrada: **sinuosa**, **cobra** (curvas longas), **reta** (curta e perigosa, com 2 runas extras), **espiral** (o castelo no meio), **nó** (a estrada se cruza: o cruzamento é o melhor lugar), **junção** (um segundo portal cuja estrada se junta à primeira) e **encruzilhada** (uma segunda estrada corta a primeira). Mapas com dois portais começam no ato 2.

**Pedras e obstáculos** ocupam espaço. Com nenhuma torre selecionada, passe o mouse numa pedra para ver o preço e clique para quebrá-la gastando mana. O preço sobe a cada ato e a cada pedra já quebrada na batalha.

### Voadores

Voadores **ignoram a estrada** e vão do portal ao castelo numa rota ondulada e própria (de 1,3 a 1,6 vezes o caminho reto, um pouco mais rápidos). Só torres marcadas *"Acerta inimigos voadores"* podem atingi-los. Sem defesa antiaérea você vai perder vida, por mais forte que seja o resto.

### Poderes

Poderes são magias nas teclas **Q W E R**. Normalmente você tem **2 espaços**. Não custam mana: têm recarga de 30 a 110 segundos que **só corre durante as ondas**.

> **Cuidado:** pegar um poder novo com os espaços cheios substitui o seu poder **mais antigo**.

### Vazamentos e chefes no castelo

- Um inimigo que vaza tira PV igual ao seu dano (1 a 4 para inimigos comuns, +1 se for elite) e some.
- Um **chefe** que chega ao castelo causa o dano de vazamento uma vez e **fica lá, cercando o castelo**: tira (1,2 + 0,45 por ato depois do primeiro) × (1 + 35% por forma) PV por segundo (×1,25 para chefes de elite) até morrer ou o castelo cair. As torres continuam atirando nele. Congelado, preso ou enraizado, ele para de bater. Os lacaios que ele chama aparecem 3 casas antes do portão.
- Só a relíquia de reviver salva do último golpe de um chefe; escudos e proteções não param um chefe.

## 5. Dano e efeitos

### Os cinco tipos de dano

| Tipo | Reduzido por | Bom contra |
|---|---|---|
| **Físico** | **Armadura**: um valor fixo tirado de cada acerto (pelo menos 25% sempre passa) | Acertos grandes, estilhaçar congelados |
| **Fogo** | Resistência (%) | Grupos, inimigos de gelo, mortos-vivos |
| **Gelo** | Resistência (%) | Controle |
| **Arcano** | Resistência (%) | Blindados e fantasmas |
| **Veneno** | Resistência (%) | Muita vida, armadura, regeneração |

**Por que a armadura importa:** contra 6 de armadura, uma flecha de 8 causa só 2, mas um virote de 45 ainda causa 39. Use acertos grandes, perfuração, Rasgar ou outro tipo de dano contra blindados.

### Inimigos protegidos (wards)

Alguns inimigos só podem ser feridos por **um** tipo: explosão, fogo, gelo, arcano ou veneno. Um ícone em cima deles mostra qual. A chance de aparecerem cresce por ato (35%, 55%, 65%, 70%, 70%). O jogo só manda protegidos que alguma torre ou poder seu consegue ferir, então nenhuma batalha é impossível desde o começo; mas se você não construir a resposta, eles passam (e aparecem no alerta *Passou direto*).

### Efeitos

| Efeito | O que faz | Acúmulo |
|---|---|---|
| **Lentidão** | Anda mais devagar | Vale a mais forte, no máximo 80% |
| **Congelar** (atordoar) | Não se move | Depois vem 1 s de imunidade |
| **Queimadura** | Dano de fogo ao longo do tempo | Até 5 acúmulos |
| **Veneno** | Dano ao longo do tempo, ignora armadura, impede regeneração | Até 10 acúmulos |
| **Rasgar** | Tira armadura | Até 5 acúmulos |
| **Vulnerável** | Recebe mais dano de tudo | Vale o mais forte |

**Estilhaçar:** um acerto **físico direto num inimigo congelado causa o dobro** e quebra o gelo. É o combo principal do jogo: congele com gelo e acerte com Canhão, Balista ou Railgun.

**Ordem de cada acerto:** dano da torre e crítico → bônus de relíquias e herói → ×2 se estilhaçar → armadura (se físico) → resistência → vulnerável → escudo → vida.

**Como bônus somam:** bônus percentuais **se somam** em vez de multiplicar: `final = (base + bônus fixos) × (1 + soma dos %) × multiplicadores raros`. Por isso o quinto +20% de dano vale menos que o primeiro; misturar dano com velocidade, crítico, vulnerável e estilhaçar rende mais.

## 6. Como um time fica forte

| Camada | Dura | De onde vem |
|---|---|---|
| Nível e forma final da torre | Uma batalha | Mana |
| Sinergias | Enquanto as torres estão de pé | Várias torres com a mesma etiqueta |
| Nível do projeto (Mk II, Mk III) | A partida | Recompensas, fogueira, forja da loja, eventos |
| Relíquias e conjuntos | A partida | Elites, tesouros, lojas, chefes, eventos |
| Poderes | A partida | Invocação, elites, lojas, eventos |
| Presságio | Um ato | Sorteado no começo do ato |
| Passiva e maestria do herói | Sempre | O herói e a Essência |
| Melhorias do Santuário | Sempre | Essência |

### Níveis de projeto

| Nível | Bônus extra para toda torre desse tipo |
|---|---|
| Mk I | Nenhum |
| Mk II | +25% dano, +20% força dos efeitos, +25% aura de dano, +25% renda de mana |
| Mk III | +25% dano, +20% força dos efeitos, +15% velocidade de ataque, +25% aura de dano, +25% renda de mana (soma ao Mk II) |

Quando um evento, a forja ou um tesouro melhora um projeto, aparece uma animação com a torre na bigorna e os números de antes e depois.

**Sinergias:** cada torre tem de uma a três **etiquetas** (físico, gelo, tecnologia...). Com torres suficientes da mesma etiqueta em campo, um bônus liga. Cópias da mesma torre contam. A lista completa está na seção *Sinergias*.

**Conjuntos:** ter **3 relíquias do mesmo conjunto** dá um bônus grande (veja *Conjuntos de relíquias*). O mapa mostra o progresso dos conjuntos.

### Exemplos de time

| Time | Peças | Ideia |
|---|---|---|
| Estilhaçar | Torre de Gelo, Canhão ou Balista, Nova de Gelo | Congela e acerta o dobro |
| Incêndio | Pyra, Braseiro, Cabeça de Dragão, conjunto Incendiário | Inimigos queimando explodem e acendem outros |
| Praga | Morrow, Ninho de Veneno, Colmeia, conjunto Paciente Zero | Veneno ignora armadura e se espalha |
| Parque de máquinas | Cog, Metralhadora, Espinhos, Tesla, Railgun | Torres tecnológicas baratas e rápidas |
| Poucas e fortes | Rowan distorcido, Manifesto Minimalista | Sete torres ou menos, bônus enormes |
| Feiticeiro | Nyx, Painel Lunar, conjunto Escola Noturna | Os poderes matam, as torres ajudam |
| Acumulador | Midas, Livro-Caixa que Morde, conjunto Podre de Rico | Ouro guardado vira dano |

## 7. O mapa e suas paradas

![O mapa de um ato](screenshots/map.png)

Você começa embaixo e sobe até o chefe, que fica **visível desde o começo** para você se preparar. Só dá para seguir as estradas, então escolher uma parada fecha outras.

| Parada | O que acontece |
|---|---|
| ⚔️ **Combate** | Batalha comum. 14–22 de ouro e uma escolha de projeto |
| 💀 **Elite** | Batalha mais difícil com inimigos com afixos. 28–37 de ouro, escolha de projeto e uma **relíquia** (às vezes um poder como alternativa) |
| ❓ **Desconhecido** | Um evento com escolhas (ou um jogo de azar) |
| 💰 **Mercador** | Loja |
| 🔥 **Fogueira** | Cura 30% do PV máximo **ou** melhora um projeto |
| 🧰 **Tesouro** | Ouro e uma relíquia, sem luta |
| 👑 **Chefe** | 64–82 de ouro, uma escolha melhor e 1 de 3 **relíquias de chefe** |

Regras fixas: a primeira parada é sempre combate, a última antes do chefe é sempre fogueira, elites não aparecem nos dois primeiros andares e todo mapa tem pelo menos uma loja e uma elite. Cada ato usa um de seis traçados (A Estrada Velha, O Desfiladeiro, A Encruzilhada, O Caminho dos Sussurros, A Trilha de Guerra, A Rota Comercial), que mudam a quantidade de elites, eventos e lojas.

### Recompensas

Depois de cada batalha você escolhe **1 de 3** cartas de projeto. Uma carta é uma torre nova ou, às vezes (30%), a melhoria de uma que você tem. Dá para pular. Na tela de recompensa você pode trocar de carta à vontade; vale a última clicada quando você confirma. Se uma escolha não tiver torre rara ou melhor, as chances de rara sobem na próxima.

| Batalha | Comum | Incomum | Rara | Épica | Lendária |
|---|---|---|---|---|---|
| Comum | 64% | 27% | 7,6% | 1,25% | 0,15% |
| Elite | 42% | 37% | 17% | 3,5% | 0,5% |
| Chefe | 0% | 30% | 51% | 17% | 2% |

### Mercador

Três projetos, três relíquias e um poder, cada um com preço perto destes:

|  | Comum | Incomum | Rara | Épica | Lendária |
|---|---|---|---|---|---|
| Projeto | 85 | 130 | 190 | 280 | 400 |
| Relíquia | 140 | 195 | 270 | 360 | 480 |
| Poder | 105 | 150 | 220 | 300 | 420 |

Serviços, uma vez cada por visita: **Forja** (melhora um projeto; 75 de ouro, +30 a cada uso na partida) e **Curandeiro** (60 de ouro, 30% do PV máximo).

### Fogueira, eventos e jogos de azar

Na fogueira é curar **ou** forjar, nunca os dois. Eventos oferecem trocas, apostas e piadas e **nunca matam** (a perda de vida para em 1). Os jogos de azar (**Vinte e Um** contra um esqueleto, **Roleta de Ossos**, **Abaixo ou Acima de Sete**, **Máquina Faminta** e outros) mostram as chances verdadeiras, são animados e usam a semente da partida: recarregar o jogo não muda o resultado. Cada ato tem {pct(run_b['omenChance'])} de chance de começar com um **presságio**.

## 8. Inimigos, elites e chefes

![Uma luta contra chefe](screenshots/boss.png)

Cada área tem seus inimigos com um tema. As ondas são compradas com um **orçamento de ameaça** que cresce a cada onda e andar: inimigos fortes custam mais, então vêm poucos grandes ou muitos pequenos. Os inimigos ganham vida a cada andar, onda e ato.

| Truque | Resposta |
|---|---|
| Armadura | Acertos grandes, veneno, arcano, Rasgar |
| Placas que absorvem um número de acertos | Muitos acertos pequenos e rápidos |
| Nenhum acerto acima de uma % da vida | Muitos acertos pequenos |
| Bloqueia pela frente | Torres atrás dele, na estrada que ele já passou |
| Fica mais rápido com o tempo | Qualquer lentidão ou congelamento |
| Físico quase não funciona (fantasmas) | Arcano, fogo, veneno |
| Regenera | Veneno |
| Volta da morte | Matar queimando, ou guardar dano |
| Cura ou protege aliados | Mate primeiro |
| Atordoa ou deixa torres lentas | Espalhe as torres |
| Rouba mana | Pare antes do portão |
| Carrega outros inimigos dentro (bonecas, carroça, caixão, sapo...) | Dano em área para os que saem; não deixe chegar perto do castelo |
| Protegido: só um tipo de dano fere | Tenha a torre ou o poder do tipo do ícone |

**Elites** são inimigos com um **afixo** aleatório (lista em *Afixos de elite*). Pagam o dobro de mana e causam 1 de vazamento a mais. Em dificuldades altas ganham afixos extras.

**Chefes** chegam na última onda com escolta. As marcas na barra de vida são **fases**: em cada uma ele fica invulnerável por um momento, limpa os efeitos e chama ajuda. **E vem a virada: um chefe pode virar outro chefe.** Quando morre, há uma chance de ser trocado na hora por uma nova forma com vida e habilidades próprias. As cadeias completas estão em *Lista de chefes*.

## 9. Caminhos, portas e finais

O jogo cresce como em *The Binding of Isaac*: vencer várias vezes abre atos novos, depois portas diferentes no fim do ato 4, cada uma com seu chefe e seu final, e por fim um caminho secreto com chaves.

```
Atos 1-3 ──vencer──> Ato 4 ──vencer o chefe do ato 4 três vezes──> ENCRUZILHADA
   ENCRUZILHADA ──> A Subida  (ato 5, Pináculo) ──> Final do Céu
   ENCRUZILHADA ──> A Descida (ato 5, Fosso)    ──> Final do Inferno
   (Céu + Inferno alcançados) ──> A Porta que Sangra (ato 5, Coração) ──> Final da Lore
   (Lore + as duas metades da chave) ──> A Margem (ato 6) ──> Final Verdadeiro
```

| Porta | Ato | Área | Como abrir | Final |
|---|---|---|---|---|
| A Subida | ato 5 | A Torre Celeste | Vença o chefe do ato 4 três vezes. | Acima da Torre Celeste |
| A Descida | ato 5 | O Fosso | Vença o chefe do ato 4 três vezes. | Debaixo do Fosso |
| A Porta que Sangra | ato 5 | O Coração | Chegue ao topo da Subida e ao fundo da Descida. | O Coração que Sangra |
| A Margem | ato 6 | A Margem | Escute o Coração até o fim, depois ache as duas metades da chave: uma com o Porteiro, outra atrás de uma Porta Trancada. | A Versão Final |

**As duas metades da chave:** uma é carregada pelo **Porteiro** (*Gatekeeper*), uma elite rara que pode aparecer nos atos 2, 3 (30% de chance por ato quando o caminho está aberto); a outra fica atrás de uma **Porta Trancada**, um evento dos atos 2, 3, 4 (30%). Com as duas na mão depois do chefe do ato 5, a Margem se abre.

### Os finais

- **Acima da Torre Celeste** (`heaven`): cada final tem sua tela própria e desbloqueia heróis, torres, itens e conquistas (veja *Conquistas*).
- **Debaixo do Fosso** (`hell`): cada final tem sua tela própria e desbloqueia heróis, torres, itens e conquistas (veja *Conquistas*).
- **O Coração que Sangra** (`lore`): cada final tem sua tela própria e desbloqueia heróis, torres, itens e conquistas (veja *Conquistas*).
- **A Versão Final** (`true`): cada final tem sua tela própria e desbloqueia heróis, torres, itens e conquistas (veja *Conquistas*).

## 10. Progresso entre partidas

**Essência** é ganha em toda partida, mesmo perdendo: `(2 × paradas + 5 × elites mortos + 15 × chefes mortos + 35 por vencer) × bônus da dificuldade`. Ela compra:

- **Melhorias** no Santuário (bônus permanentes pequenos, lista em *Santuário*);
- **Desbloqueios** no Santuário: algumas relíquias e poderes entram na lista de achados. **Torres não são vendidas**: todas vêm de conquistas;
- **Maestria** na tela de heróis: cinco melhorias para cada herói.

**Conquistas** são o sistema principal de desbloqueio. Além de Essência, abrem heróis, formas distorcidas, torres, relíquias, poderes, áreas, atos e portas. Algumas são **secretas**: o jogo mostra só uma dica. Uma torre desbloqueada por conquista **passa a poder aparecer** nas recompensas, lojas e na Invocação.

**Velocidade 5x:** depois de **15 vitórias** as batalhas ganham o botão 5x.

## 11. Dificuldade

A dificuldade é escolhida na tela de heróis. Só **Normal** está aberto no começo; **vencer uma partida em um nível abre o próximo**. Cada nível inclui tudo o que está escrito nele e paga mais Essência.

| Nível | Regras | Essência extra |
|---|---|---|
| Normal | O jogo como ele deve ser jogado pela primeira vez. | +0% |
| Difícil | Inimigos têm 10% a mais de vida. Inimigos de elite ganham um afixo extra. Batalhas dão 10% menos ouro. | +25% |
| Amaldiçoado | Inimigos têm 20% a mais de vida, e chefes mais 15% por cima. Inimigos de elite ganham um afixo extra. Comece com 5 PV máximos a menos. Batalhas dão 15% menos ouro e lojas custam 10% a mais. Fogueiras curam 10% menos. Inimigos andam 5% mais rápido. | +50% |
| Condenado | Inimigos têm 32% a mais de vida, e chefes mais 30% por cima. Inimigos de elite ganham um afixo extra. Comece com 8 PV máximos a menos. Batalhas dão 20% menos ouro e lojas custam 15% a mais. Fogueiras curam 15% menos. Inimigos andam 8% mais rápido. Comece cada batalha com 20 de mana a menos. Cada vazamento causa 1 de dano extra. Chefes têm mais chance de virar algo pior. Presságios são mais comuns, e todos são maldições. Escolhas de torre oferecem uma carta a menos. | +100% |

## 12. Perfis, histórico e coleção

- **Perfis:** 3 espaços. Clique no ícone no canto superior direito do menu principal para abrir a lista; dá para criar, renomear e apagar (apagar pede confirmação e faz backup). As configurações valem para todos os perfis.
- **Importar save:** em Configurações → Importar save, escolha a pasta do jogo antigo ou de um save; ele vai para o perfil atual, com backup antes.
- **Histórico de partidas:** no menu e no Santuário. Mostra herói, dificuldade, resultado, ato, tempo, abates, dano, vazamentos, relíquias, torres, poderes, final e o gráfico de cada partida.
- **Coleção:** enciclopédia de relíquias, conjuntos, torres, poderes, heróis e inimigos que você já viu. Cada coisa desbloqueada mostra **qual conquista a abriu e o que foi feito**. Também dá para abri-la (só leitura) e ver o mapa pelo menu durante a partida.
- **Atualizações:** o jogo procura versões novas sozinho, mas só instala quando você clica, e faz backup dos saves antes.

## 13. Dicas de estratégia

**Primeiras partidas**

1. Jogue com Rowan: o primeiro vazamento de cada onda não causa dano.
2. Construa nos **cantos de dentro** das curvas, onde a torre cobre a estrada duas vezes, e nas runas.
3. Tenha sempre pelo menos uma boa torre antiaérea.
4. Poucas torres melhoradas costumam vencer muitas no nível 1, mas olhe as sinergias: o próximo nível pode estar a uma torre barata de distância.
5. Leia o alerta *Passou direto* depois de cada onda e construa a resposta antes da próxima.

**Ficando melhor**

1. Lute contra elites cedo no ato, com vida cheia: relíquias cedo rendem por mais tempo.
2. Olhe o chefe no começo do ato e monte o time contra ele (voa? tem muita armadura? precisa de muitos acertos pequenos?).
3. Não gaste tudo antes do chefe morrer: guarde mana e um poder para a forma seguinte.
4. Escolha uma ou duas etiquetas até o ato 2 e pegue o que as alimenta.
5. Um chefe no portão bate todo segundo: deixe dano perto do castelo e algo que congele.
6. Pular uma carta é permitido e às vezes é o certo.

## 14. Controles e configurações

| Tecla | Ação |
|---|---|
| `1`–`9` | Escolher um projeto (`0` vira a página) |
| Clique / `Shift`+clique | Construir / continuar construindo |
| Botão direito | Cancelar |
| `Espaço` | Começar a próxima onda |
| `Q` `W` `E` `R` | Poderes |
| `U` / `S` / `T` | Melhorar / vender / mudar o alvo |
| `P` / `F` ou `Tab` | Pausar / velocidade |
| `D` | Números de dano |
| `M` / `F11` | Mudo / tela cheia |
| `H` / `Esc` | Ajuda / menu |
| `F1` | Painel de desenvolvedor (com o modo dev liberado) |

Configurações: idioma (português e inglês), volume de música e efeitos, mudo em segundo plano, tremor de tela, partículas, velocidade padrão, ondas automáticas, pausar ao perder o foco, tela cheia, atualizações e importar save.

**Salvamento:** o jogo salva entre as telas. Se você sair no meio de uma batalha, ela recomeça com o mesmo mapa e as mesmas ondas, então não dá para sortear de novo.

## 15. Áreas (mapas) uma por uma

Cada ato sorteia uma das áreas abertas para aquele número de ato. Áreas trancadas abrem por conquista; as áreas das portas só aparecem pelo caminho certo.

### O Velho Cemitério (ato 1)

*População: subindo. Literalmente.*

|  |  |
|---|---|
| Andares | 7 |
| Mana inicial | 160 |
| Ondas (comum / elite / chefe) | 6 / 7 / 9 |
| Formatos de estrada | sinuosa, nó, reta |
| Chance de dois portais | 0% |
| Como abrir | conquista *Saindo do Mato*: Vença o chefe do ato 1. |

**Inimigos:** Esqueleto, Carniçal, Banshee, Zumbi, Morcego da Caverna, Lobo Corredor, Xamã Goblin, Caixão Ambulante, Cavaleiro de Entulho, Viúva de Cera.

**Chefes:** Coveiro; pode virar Colosso de Ossos (30%).

### O Bosque Verde (ato 1)

*Goblins se agitam sob os velhos carvalhos. Os carvalhos não querem nada com isso.*

|  |  |
|---|---|
| Andares | 7 |
| Mana inicial | 160 |
| Ondas (comum / elite / chefe) | 6 / 7 / 9 |
| Formatos de estrada | sinuosa, reta |
| Chance de dois portais | 0% |
| Como abrir | Aberta desde o início |

**Inimigos:** Goblin Raso, Lobo Corredor, Morcego da Caverna, Orc Brutamontes, Xamã Goblin, Escudeiro, Mãe da Ninhada, Boneca do Meio, Cavaleiro de Entulho.

**Chefes:** Senhor da Guerra Orc; pode virar Fantasma do Senhor da Guerra (30%).

### A Cova (ato 1)

*Úmida, escura e respirando. Limpe os pés ao sair.*

|  |  |
|---|---|
| Andares | 7 |
| Mana inicial | 160 |
| Ondas (comum / elite / chefe) | 6 / 7 / 9 |
| Formatos de estrada | cobra, espiral, reta |
| Chance de dois portais | 0% |
| Como abrir | Aberta desde o início |

**Inimigos:** Esporinho, Goblin Raso, Mariposa Sombria, Cogumelo Bomba, Caracol Ressentido, Aranhinha, Mãe da Ninhada, Boneca do Meio, Viúva de Cera, Cavaleiro de Vidro.

**Chefes:** Rei Cogumelo; pode virar Flor Podre (30%).

### A Marca Gélida (ato 2)

*Vento, gelo e coisas que voam.*

|  |  |
|---|---|
| Andares | 7 |
| Mana inicial | 230 |
| Ondas (comum / elite / chefe) | 7 / 8 / 9 |
| Formatos de estrada | sinuosa, junção |
| Chance de dois portais | 45% |
| Como abrir | Aberta desde o início |

**Inimigos:** Goblin Raso, Lobo Corredor, Morcego da Caverna, Aparição, Yeti, Draco Gélido, Escudeiro, Golem de Gelo, Boneca Russa, Carroça de Guerra, Cavaleiro de Vidro, Cavaleiro de Entulho, Viúva de Cera.

**Chefes:** Serpe do Gelo; pode virar Serpe Lich (30%).

### O Brejo (ato 2)

*Cada passo afunda um pouco. O moral também.*

|  |  |
|---|---|
| Andares | 7 |
| Mana inicial | 230 |
| Ondas (comum / elite / chefe) | 7 / 8 / 9 |
| Formatos de estrada | sinuosa, cobra, reta |
| Chance de dois portais | 35% |
| Como abrir | Aberta desde o início |

**Inimigos:** Sanguessuga, Sapo do Brejo, Pernilongo, Espreitador do Brejo, Esporinho, Caracol Ressentido, Sapo Inchado, Boneca do Meio, Ídolo de Ferrugem, Viúva de Cera.

**Chefes:** Bruxa do Brejo; pode virar A Bocarra do Brejo (60%).

### As Ruínas Submersas (ato 2)

*A maré levou a cidade. A cidade está descontando em você.*

|  |  |
|---|---|
| Andares | 7 |
| Mana inicial | 230 |
| Ondas (comum / elite / chefe) | 7 / 8 / 9 |
| Formatos de estrada | encruzilhada, espiral |
| Chance de dois portais | 45% |
| Como abrir | conquista *Pés Molhados*: Vença o chefe do ato 2 quatro vezes. |

**Inimigos:** Homem-Peixe, Aranhinha, Caranguejo Cavaleiro, Água-Viva Aérea, Sereia, Morcego da Caverna, Aparição, Escudeiro, Sapo Inchado, Boneca do Meio, Ídolo de Ferrugem, Cavaleiro de Entulho, Santo Oco.

**Chefes:** Rainha Afogada; pode virar Kraken (35%).

### Os Ermos de Cinza (ato 3)

*O próprio chão queima. Os moradores chamam de primavera amena.*

|  |  |
|---|---|
| Andares | 7 |
| Mana inicial | 340 |
| Ondas (comum / elite / chefe) | 7 / 8 / 10 |
| Formatos de estrada | sinuosa, reta |
| Chance de dois portais | 60% |
| Como abrir | Aberta desde o início |

**Inimigos:** Diabrete de Fogo, Lobo Corredor, Aparição, Bruxo das Cinzas, Fênix, Brutamontes de Magma, Mãe da Ninhada, Carroça de Guerra, Caixão Ambulante, Boneca Russa, Cavaleiro de Vidro, Cavaleiro de Entulho, Santo Oco.

**Chefes:** Colosso de Cinzas; pode virar Núcleo do Colosso (55%).

### O Parque de Diversões (ato 3)

*A entrada é grátis. A saída é cobrada à parte.*

|  |  |
|---|---|
| Andares | 7 |
| Mana inicial | 340 |
| Ondas (comum / elite / chefe) | 7 / 8 / 10 |
| Formatos de estrada | nó, espiral, junção |
| Chance de dois portais | 55% |
| Como abrir | Aberta desde o início |

**Inimigos:** Palhaço, Balão, Diabrete de Fogo, Mímico, Homem Forte, Engrenado, Carroça de Guerra, Boneca Russa, Cavaleiro de Vidro, Santo Oco.

**Chefes:** Mestre de Cerimônias; pode virar A Lona (75%); Sr. Mordisco.

### A Fundição (ato 3)

*A produção nunca parou. Ninguém lembra o que ela produz.*

|  |  |
|---|---|
| Andares | 7 |
| Mana inicial | 340 |
| Ondas (comum / elite / chefe) | 7 / 8 / 10 |
| Formatos de estrada | cobra, nó, encruzilhada |
| Chance de dois portais | 60% |
| Como abrir | conquista *Sobem os Créditos*: Vença uma partida. Era o jogo inteiro, com certeza. |

**Inimigos:** Engrenado, Drone de Reparo, Sabotador, Tanque a Vapor, Diabrete de Fogo, Escudeiro, Bruxo das Cinzas, Golem Colmeia, Carroça de Guerra, Boneca Russa, Ídolo de Ferrugem, Cavaleiro de Entulho, Viúva de Cera.

**Chefes:** Titã da Forja; pode virar Motor do Titã (55%).

### O Abismo (ato 4)

*Você olhou para ele. Agora ele tem opiniões.*

|  |  |
|---|---|
| Andares | 7 |
| Mana inicial | 580 |
| Ondas (comum / elite / chefe) | 7 / 8 / 10 |
| Formatos de estrada | espiral, encruzilhada |
| Chance de dois portais | 60% |
| Como abrir | Aberta desde o início |

**Inimigos:** Cria do Vazio, Sombra, Olho Vidrado, Tentáculo, Aparição, Bruxo das Cinzas, Ventre do Vazio, Sapo Inchado, Santo Oco, Cavaleiro de Vidro, Viúva de Cera.

**Chefes:** Bocarra do Abismo; pode virar Bocarra Liberta (70%).

### A Catedral (ato 4)

*A missa é ao amanhecer. Você é a oferenda.*

|  |  |
|---|---|
| Andares | 7 |
| Mana inicial | 580 |
| Ondas (comum / elite / chefe) | 7 / 8 / 10 |
| Formatos de estrada | reta, cobra, junção |
| Chance de dois portais | 60% |
| Como abrir | conquista *Olha Quem Piscou*: Vença o chefe do ato 4. |

**Inimigos:** Fanático, Acólita, Gárgula, Paladino Caído, Esqueleto, Escudeiro, Carniçal, Caixão Ambulante, Golem Colmeia, Boneca Russa, Santo Oco, Viúva de Cera, Cavaleiro de Entulho.

**Chefes:** Arcebispo; pode virar Serafim (70%).

### O Coração (ato 5)

*Quente, úmido e pulsando. Ele sabia que você viria; deixou a luz apagada.*

|  |  |
|---|---|
| Andares | 7 |
| Mana inicial | 800 |
| Ondas (comum / elite / chefe) | 8 / 8 / 10 |
| Formatos de estrada | espiral, nó, encruzilhada |
| Chance de dois portais | 60% |
| Como abrir | Aberta desde o início |

**Inimigos:** Pesadelo, Parasita, Chorona, Coágulo, Sombra, Cria do Vazio, Olho Vidrado, Ventre do Vazio, Boneca Russa, Caixão Ambulante, Ídolo de Ferrugem, Cavaleiro de Vidro, Santo Oco, Cavaleiro de Entulho.

**Chefes:** Coração do Pavor; pode virar Gêmeo do Pavor (100%).

### O Fosso (ato 5)

*Para baixo é a única direção que sobrou. Sempre ia ser.*

|  |  |
|---|---|
| Andares | 7 |
| Mana inicial | 820 |
| Ondas (comum / elite / chefe) | 8 / 9 / 10 |
| Formatos de estrada | espiral, nó, encruzilhada |
| Chance de dois portais | 60% |
| Como abrir | Pelo caminho: A Descida |

**Inimigos:** Diabo Acorrentado, Cão Infernal, Diabrete Batedor, Morcego de Brasa, Brutamontes de Magma, Carroça de Guerra, Viúva de Cera, Cavaleiro de Entulho.

**Chefes:** O Carcereiro; pode virar Boca do Inferno (100%).

### A Torre Celeste (ato 5)

*A escada sobe para sempre. Alguém lá em cima está contando os degraus.*

|  |  |
|---|---|
| Andares | 7 |
| Mana inicial | 820 |
| Ondas (comum / elite / chefe) | 8 / 9 / 10 |
| Formatos de estrada | reta, cobra, junção |
| Chance de dois portais | 60% |
| Como abrir | Pelo caminho: A Subida |

**Inimigos:** Corista, Anjo, Querubim, Virtude, Fanático, Gárgula, Paladino Caído, Golem Colmeia, Santo Oco, Cavaleiro de Vidro.

**Chefes:** Arconte; pode virar Ofanim (100%).

### A Margem (ato 6)

*Depois da última página, onde ficam as anotações. Alguma coisa ainda está escrevendo.*

|  |  |
|---|---|
| Andares | 7 |
| Mana inicial | 1000 |
| Ondas (comum / elite / chefe) | 8 / 9 / 11 |
| Formatos de estrada | sinuosa, nó, encruzilhada, junção |
| Chance de dois portais | 70% |
| Como abrir | Pelo caminho: A Margem |

**Inimigos:** Borrão de Tinta, Riscado, Nota de Rodapé, Errata, Parágrafo, Pesadelo, Coágulo, Diabo Acorrentado, Corista, Ídolo de Ferrugem, Santo Oco, Cavaleiro de Vidro.

**Chefes:** O Primeiro Rascunho; pode virar O Autor (100%).

## 16. Heróis

![Tela de heróis](screenshots/heroes.png)

Começam abertos Rowan e Pyra. Cada herói tem PV, ouro inicial, torres iniciais, uma regra especial e 5 melhorias de Maestria. A **forma distorcida** de cada herói tem regras mais duras e estranhas e é aberta por uma vitória especial.

### Rowan, O Último Guardião

Mãos firmes, portão firme. O primeiro inimigo que passa em cada onda não causa dano, a menos que seja um chefe.

|  |  |
|---|---|
| PV máximo | 50 |
| Ouro inicial | 99 |
| Torres iniciais | Torre de Flechas, Canhão, Pináculo Gélido |
| Como desbloquear | Aberto desde o início |

**Maestria:** 1. Mala pronta: +25 de mana inicial em cada batalha. (25) · 2. Batedores: escolhas de torre mostram mais uma carta. (50) · 3. Alicerces: a primeira torre de cada batalha é grátis. (90) · 4. Impecável: enquanto nada passar na batalha, as torres causam +15% de dano. (150) · 5. Segure a linha: uma vez por batalha, um golpe fatal deixa você com 10 PV. (240)

### Pyra, A Bruxa das Brasas

Brilha muito, quebra fácil. Torres de fogo batem mais forte, queimaduras acumulam mais e inimigos em chamas explodem.

|  |  |
|---|---|
| PV máximo | 36 |
| Ouro inicial | 90 |
| Torres iniciais | Braseiro, Torre de Flechas |
| Poderes iniciais | Meteoro |
| Como desbloquear | Aberto desde o início |

**Maestria:** 1. Recepção calorosa: cada 4º inimigo já entra em chamas. (25) · 2. Fole: usar um poder faz torres de fogo atacarem 40% mais rápido por 8s. (50) · 3. Gravetos: inimigos em chamas sofrem +20% de dano de tudo. (90) · 4. Encurralada: com metade da vida ou menos, todas as torres causam +30% de dano. (150) · 5. Piromania: inimigos em chamas têm 4% de chance de chamar um Meteoro grátis ao morrer. (240)

### Isolde, A Viúva do Inverno

Ninguém se apressa perto dela. Inimigos são 8% mais lentos e os resfriados sofrem +20% de dano.

|  |  |
|---|---|
| PV máximo | 44 |
| Ouro inicial | 99 |
| Torres iniciais | Pináculo Gélido, Torre de Flechas |
| Poderes iniciais | Nova Gélida |
| Como desbloquear | conquista *Meio Caminho para Lugar Nenhum*: Vença o chefe do ato 2. |

**Maestria:** 1. Corrente de ar: cada 5º inimigo chega 40% mais lento por 6s. (25) · 2. Estilhaços: estilhaçar um inimigo corta e resfria todos em volta. (50) · 3. Companhia fria: inimigos resfriados passam o frio adiante ao morrer. (90) · 4. Inverno profundo: a cada 12s, três inimigos aleatórios congelam. (150) · 5. Quebradiço: qualquer golpe de torre em um congelado com menos de 25% de vida o despedaça (chefes não). (240)

### Cog, O Inventor

Mede duas vezes, constrói dois de tudo. Torres custam 15% menos e vender devolve até o último ponto de mana.

|  |  |
|---|---|
| PV máximo | 45 |
| Ouro inicial | 110 |
| Torres iniciais | Bobina de Tesla, Semeador de Espinhos |
| Como desbloquear | conquista *Requer Montagem*: Tenha 12 torres de pé ao mesmo tempo. |

**Maestria:** 1. Peças sobressalentes: a cada 5ª torre construída na batalha, a próxima sai de graça. (25) · 2. Amaciamento: uma torre recém-melhorada ataca 60% mais rápido por 10s. (50) · 3. Encaixe: +2% de dano para cada tipo diferente de torre em pé (máx. 16%). (90) · 4. Turno da noite: descansar também melhora um projeto aleatório. (150) · 5. Linha de montagem: a cada quarta onda vem uma torre grátis. (240)

### Morrow, O Doutor da Peste

A cura é pior. Veneno acumula 4 vezes mais e salta para os vizinhos de quem morre dele.

|  |  |
|---|---|
| PV máximo | 40 |
| Ouro inicial | 99 |
| Torres iniciais | Ninho Venenoso, Torre de Flechas, Cipó-Espinho |
| Como desbloquear | conquista *Segunda Opinião*: Cause 40.000 de dano de veneno no total. |

**Maestria:** 1. Atendimento em casa: cada 3º inimigo já chega envenenado. (25) · 2. Segunda opinião: envenenados sofrem +15% de dano de tudo. (50) · 3. Sanguessugas: cada 25 abates de envenenados curam 1 PV. (90) · 4. Rastreio de contatos: um inimigo que passa envenena todos que ainda estão na estrada. (150) · 5. Autópsia: cadáveres envenenados estouram por 12% da vida máxima. (240)

### Jack, O Trapaceiro

Nasceu com sorte, criado sem modos. Muita sorte e três trocas extras, mas cada tiro causa de 55% a 160% do dano.

|  |  |
|---|---|
| PV máximo | 40 |
| Ouro inicial | 77 |
| Torres iniciais | Estilingue, Bacamarte |
| Sorte | 3 |
| Trocas extras | 3 |
| Como desbloquear | conquista *Só Mais Uma Carta*: Troque 15 cartas da invocação no total. |

**Maestria:** 1. Dados viciados: apostas em eventos vencem 12% mais, e mais uma troca. (25) · 2. Bolada: 3% dos golpes causam cinco vezes o dano. (50) · 3. Batedor de carteira: abates às vezes soltam mana, um remendo na muralha ou um surto de velocidade. (90) · 4. Coringa: cada onda dá um novo bônus: dano, velocidade ou mana. (150) · 5. Na manga: a cada 40 abates, um poder aleatório dispara de graça. (240)

### Mortis, O Guardião das Covas

Os negócios vão bem. Cada 10 abates em uma batalha dão +1% de dano (máx. 35%), e cada 30 abates curam 1 PV.

|  |  |
|---|---|
| PV máximo | 36 |
| Ouro inicial | 80 |
| Torres iniciais | Sanguessuga, Torre de Flechas, Lanterna Fúnebre |
| Como desbloquear | conquista *Ele Estava Olhando*: Perca 5 partidas. |

**Maestria:** 1. Bens do defunto: cada 6º abate dá mana extra. (25) · 2. Almas inquietas: 8% dos mortos atingem outros dois inimigos na saída. (50) · 3. Extrema-unção: enterrar um elite bloqueia o próximo inimigo que passar e apressa as torres por 10s. (90) · 4. Ossuário: +8 PV máximos, e cada batalha vencida cura 2 PV. (150) · 5. A morte recusa: uma vez por batalha, um golpe fatal deixa você com 12 PV. (240)

### Sylva, A Caçadora

Nunca erra duas vezes. Torres de longa distância alcançam mais longe e têm 12% a mais de crítico; voadores sofrem +25% de dano.

|  |  |
|---|---|
| PV máximo | 42 |
| Ouro inicial | 90 |
| Torres iniciais | Torre de Flechas, Balista |
| Como desbloquear | conquista *Entre os Olhos*: Acerte 2.500 golpes críticos no total. |

**Maestria:** 1. Ritmo: cada 12º tiro é um crítico certeiro com +50% de dano. (25) · 2. Ponto fraco: críticos fazem o inimigo sofrer 15% mais dano por 2s. (50) · 3. Espaço para respirar: com 8 torres ou menos, elas causam +20% de dano. (90) · 4. Cadeia da caça: uma torre que mata ataca 8% mais rápido por 4s (acumula 5 vezes). (150) · 5. Primeira flecha: inimigos ilesos sofrem +50% de dano. (240)

### Midas, O Rei Dourado

Rico demais para perder. +30% de ouro, e cada 80 de ouro no bolso dá +3% de dano às torres (máx. 30%). Suas torres custam 4% mais mana.

|  |  |
|---|---|
| PV máximo | 45 |
| Ouro inicial | 220 |
| Torres iniciais | Canhão, Torre de Flechas |
| Como desbloquear | conquista *Bolsos Pesados*: Tenha 650 de ouro de uma vez. |

**Maestria:** 1. Cliente fiel: lojas 15% mais baratas. (25) · 2. Toque de ouro: elites e chefes morrem com 5 de ouro nos dentes. (50) · 3. Juros compostos: vencer uma onda paga 8% da mana não gasta (máx. 30). (90) · 4. Seleção real: recompensas de relíquia oferecem mais uma opção. (150) · 5. Dinheiro antigo: com 250 de mana ou mais guardados, torres causam +25% de dano. (240)

### Nyx, A Bruxa do Vazio

Prefere fazer ela mesma. Um terceiro espaço de poder, poderes 30% mais rápidos e fortes, e as torres mal percebem.

|  |  |
|---|---|
| PV máximo | 38 |
| Ouro inicial | 90 |
| Torres iniciais | Obelisco do Vazio, Estilingue |
| Poderes iniciais | Raio em Cadeia, Nova Gélida |
| Como desbloquear | conquista *Agitação Vigorosa de Dedos*: Use 150 poderes no total. |

**Maestria:** 1. Retorno: cada poder usado devolve um pouco de mana. (25) · 2. Fome: cada 15 abates tiram 3s de todas as recargas. (50) · 3. Quarto círculo: mais um espaço de poder. (90) · 4. Marca do vazio: inimigos perto de um poder sofrem 25% mais dano por 5s. (150) · 5. Eco: cada 4º poder recarrega todos de uma vez. (240)

### Rowan, O Perjuro (distorcido)

Ele tem poucos amigos e os alimenta bem. Torres custam 40% mais mas causam +60% de dano, e mais +15% enquanto houver 5 ou menos.

|  |  |
|---|---|
| PV máximo | 40 |
| Ouro inicial | 60 |
| Torres iniciais | Balista, Torre de Flechas |
| Como desbloquear | conquista *Problemas de Confiança*: Vença como Rowan com no máximo 7 projetos. |

**Maestria:** 1. Dívidas antigas: a primeira torre de cada batalha é grátis. (40) · 2. Sem honra: elites e chefes sofrem +25% de dano. (80) · 3. Culpa: cada inimigo que passa enfurece as torres: +25% de dano por 10s. (130) · 4. Soldo de desertor: vender uma torre devolve toda a mana. (200) · 5. Lobo solitário: com 3 torres ou menos, +40% de dano. (300)

### Pyra, Já em Chamas (distorcido)

Ela perde 1 PV no início de cada onda e fogueiras mal ajudam. Cada PV perdido dá +1% de dano (máx. 60%). Torres atacam 15% mais rápido.

|  |  |
|---|---|
| PV máximo | 64 |
| Ouro inicial | 70 |
| Torres iniciais | Braseiro, Estilingue |
| Poderes iniciais | Inferno |
| Como desbloquear | conquista *Inalação de Fumaça*: Vença com Pyra tendo 10 PV ou menos. |

**Maestria:** 1. Cauterizar: cada 40 abates curam 1 PV. (40) · 2. Febre: com metade da vida ou menos, torres atacam 20% mais rápido. (80) · 3. Labareda: cada inimigo que passa incendeia a estrada inteira. (130) · 4. Calor branco: queimaduras acumulam até 10 vezes mais. (200) · 5. Fênix: uma vez por batalha, morrer a traz de volta com 20 PV e queima tudo. (300)

### Isolde, O Degelo (distorcido)

Tudo ou nada. Inimigos resfriados sofrem +75% de dano, os quentes 20% menos, e todos correm 5% mais rápido.

|  |  |
|---|---|
| PV máximo | 32 |
| Ouro inicial | 90 |
| Torres iniciais | Pináculo Gélido, Canhão, Morteiro Criogênico |
| Poderes iniciais | Nova Gélida |
| Como desbloquear | conquista *Vidro Quebrado*: Vença com Isolde após estilhaçar 80 inimigos na partida. |

**Maestria:** 1. Frio persistente: efeitos de gelo duram 40% mais. (40) · 2. Água de degelo: abates de congelados dão mana extra. (80) · 3. Avalanche: inimigos estilhaçados lançam gelo com muito dano em volta. (130) · 4. Pés frios: elites e chefes chegam congelados por 3s. (200) · 5. Zero absoluto: inimigos no último quarto da estrada ficam 50% mais lentos. (300)

### C.O.G., Versão 9.0 (distorcido)

Torres são 30% mais baratas e 20% mais rápidas. Mas emperram: a cada 9s duas delas param por 2,5s. Ele não se cura em fogueiras, se atualiza.

|  |  |
|---|---|
| PV máximo | 32 |
| Ouro inicial | 60 |
| Torres iniciais | Metralhadora Gatling, Semeador de Espinhos, Estilingue |
| Como desbloquear | conquista *Produção em Massa*: Vença como Cog depois de construir 130 torres na jornada. |

**Maestria:** 1. Versão 9.1: +50 de mana inicial. Corrigido um bug em que sentia alegria. (40) · 2. Versão 9.2: torres novas funcionam com o dobro da velocidade nos primeiros 10s. (80) · 3. Versão 9.3: cada falha também dá choque em três inimigos aleatórios. (130) · 4. Versão 9.4: +2% de velocidade de ataque por torre de pé (máx. 25%). (200) · 5. Versão 10: cada onda começa com uma Aceleração grátis. (300)

### Morrow, Paciente Zero (distorcido)

Tudo que chega perto dele chega envenenado. E já se acostumou: inimigos têm +8% de vida.

|  |  |
|---|---|
| PV máximo | 44 |
| Ouro inicial | 80 |
| Torres iniciais | Ninho Venenoso, Bacamarte |
| Como desbloquear | conquista *Autoisolamento*: Vença com Morrow sem pisar em uma loja. |

**Maestria:** 1. Incubação: veneno acumula até 6 vezes mais. (40) · 2. Superpropagador: os mortos por veneno infectam todos em volta. (80) · 3. Anticorpos: cada batalha vencida dá +1 PV máximo, para sempre. (130) · 4. A febre cedeu: inimigos com menos de metade da vida sofrem +20% de dano. (200) · 5. Terminal: quando algo passa, todo outro inimigo com menos de 30% de vida cai morto. (300)

### Jack, Tudo ou Nada (distorcido)

Nove vidas, todas emprestadas. Sorte absurda e seis sorteios extras. Tiros causam de 35% a 250% do dano. Começa sem nada.

|  |  |
|---|---|
| PV máximo | 9 |
| Ouro inicial | 0 |
| Torres iniciais | Estilingue, Bacamarte |
| Sorte | 9 |
| Trocas extras | 6 |
| Como desbloquear | conquista *As Cartas na Mão*: Vença com Jack sem trocar nenhuma carta. |

**Maestria:** 1. Aposta inicial: o primeiro inimigo a passar em cada batalha é ignorado. (40) · 2. Baralho marcado: mais uma opção em cada escolha de torre e relíquia. (80) · 3. Aumento: a cada 3ª onda, um poder aleatório é lançado de graça. (130) · 4. Sete da sorte: cada 7º golpe causa +77% de dano e é sempre crítico. (200) · 5. Dobro ou nada: uma vez por batalha, um golpe fatal deixa você com 7 PV. (300)

### Mortis, O Desenterrado (distorcido)

Ele tem 1 PV, e a morte precisa de seis tentativas por batalha para pegar. A cada 25 abates, bloqueia um vazamento. Abates dão +1 de mana.

|  |  |
|---|---|
| PV máximo | 1 |
| Ouro inicial | 60 |
| Torres iniciais | Sanguessuga, Torre de Flechas, Lanterna Fúnebre |
| Sorte | 2 |
| Como desbloquear | conquista *Porta Giratória*: Vença com Mortis após deixar 40 inimigos passarem na partida. |

**Maestria:** 1. Cova rasa: cada batalha começa com dois bloqueios prontos. (40) · 2. Rancor: cada inimigo que passa dá a todas as torres +25% de dano por 12s. (80) · 3. Colecionador de ossos: +1% de dano a cada 8 abates em uma batalha (máx. 40%). (130) · 4. Mãos frias: quem toca o portão congela todos os outros por 1,5s. (200) · 5. Nove caixões: a morte precisa de mais três tentativas. (300)

### Sylva, A Arqueira Cega (distorcido)

Ela não os vê, mas os ouve. Golpes normais causam 18% menos dano. Críticos são 18% mais prováveis e causam +150%.

|  |  |
|---|---|
| PV máximo | 44 |
| Ouro inicial | 80 |
| Torres iniciais | Torre de Flechas, Balista, Estilingue |
| Como desbloquear | conquista *De Olhos Fechados*: Vença com Sylva após acertar 2.000 golpes críticos na partida. |

**Maestria:** 1. Escuta: torres alcançam 10% mais longe. (40) · 2. Batimento: cada 9º tiro é sempre crítico. (80) · 3. Ecolocalização: críticos deixam Vulnerável (+20%) por 3s. (130) · 4. Segundo sentido: críticos têm 10% de chance de atingir outro inimigo também. (200) · 5. Ouvido absoluto: +12% de chance crítica e +100% de dano crítico. (300)

### Midas, O Penhorado (distorcido)

Uma fortuna adiantada, e nem mais uma moeda das batalhas. Lojas 15% mais baratas. Gaste bem.

|  |  |
|---|---|
| PV máximo | 52 |
| Ouro inicial | 760 |
| Torres iniciais | Canhão, Torre de Flechas |
| Como desbloquear | conquista *Economia Patológica*: Vença com Midas sem gastar ouro em lojas. |

**Maestria:** 1. Bolso secreto: elites e chefes soltam 12 de ouro, afinal. (40) · 2. Queima total: cada torre vendida dá às outras +5% de dano na batalha (máx. 40%). (80) · 3. Credores: recompensas de relíquia oferecem mais uma opção. (130) · 4. Liquidação: vender torres devolve tudo, e as vendidas deixam uma cratera em chamas. (200) · 5. Paraquedas dourado: uma vez por batalha, um golpe fatal deixa você com 15 PV. (300)

### Nyx, O Eclipse (distorcido)

Torres são só velas: causam 40% menos dano. Quatro espaços de poder, e os poderes batem com o dobro da força e recarregam na metade do tempo.

|  |  |
|---|---|
| PV máximo | 32 |
| Ouro inicial | 70 |
| Torres iniciais | Lanterna Fúnebre, Estilingue, Obelisco do Vazio |
| Poderes iniciais | Raio em Cadeia, Meteoro, Chuva de Flechas |
| Como desbloquear | conquista *Mãos nos Bolsos*: Vença com Nyx sem usar nenhum poder. |

**Maestria:** 1. Penumbra: usar um poder bloqueia o próximo inimigo que passar. (40) · 2. Coroa solar: usar um poder faz torres atacarem 35% mais rápido por 6s. (80) · 3. Colheita sombria: cada 10 abates tiram 2s de todas as recargas. (130) · 4. Umbra: poderes congelam por 1,2s os inimigos que atingem. (200) · 5. Totalidade: cada 5º poder é seguido por um segundo, aleatório. (300)

### Bram, O Sineiro

Um monge que marca o tempo do campo de batalha inteiro. A cada 12s o sino deixa todos os inimigos 35% mais lentos por 2s. Torres de suporte ficam 25% mais fortes.

|  |  |
|---|---|
| PV máximo | 48 |
| Ouro inicial | 90 |
| Torres iniciais | Torre de Flechas, Pináculo Gélido, Estilingue |
| Como desbloquear | conquista *Olha Quem Piscou*: Vença o chefe do ato 4. |

**Maestria:** 1. Matinas: +30 de mana inicial em toda batalha. (25) · 2. Eco: a primeira onda de toda batalha começa com uma badalada grátis que congela tudo por 1s. (50) · 3. Vésperas: inimigos lentos sofrem +15% de dano. (90) · 4. Sinão: torres causam +4% de dano por tipo de torre em campo (máx. 32%). (150) · 5. Extrema-unção: uma vez por batalha um vazamento fatal deixa você com 12 PV e empurra todos os inimigos 3 casas para trás. (240)

### Vex, O Alquimista Goblin

Mistura primeiro, pergunta nunca. Veneno acumula 3 a mais, inimigos envenenados viram uma nuvem tóxica ao morrer e toda aposta de evento tem 8% mais chance de dar certo.

|  |  |
|---|---|
| PV máximo | 46 |
| Ouro inicial | 110 |
| Torres iniciais | Ninho Venenoso, Canhão, Torre de Flechas |
| Sorte | 1 |
| Como desbloquear | conquista *Companhia Variada*: Vença jornadas com três heróis diferentes. |

**Maestria:** 1. Trocado: +12 de ouro por batalha vencida. (25) · 2. Volátil: inimigos envenenados explodem com 5 de dano (mais 6% do PV deles) ao morrer. (50) · 3. Desconto no atacado: torres custam 8% menos. (90) · 4. Reagentes: torres de veneno e explosivas causam +20% de dano. (150) · 5. Bagunça filosofal: fogueiras também melhoram uma planta aleatória de graça. (240)

### Tilda, A Menina de Corda

Com a corda cada vez mais apertada. Torres atacam 5% mais rápido a cada onda da batalha (máx. 50%). Torres tecnológicas causam +15% de dano.

|  |  |
|---|---|
| PV máximo | 42 |
| Ouro inicial | 99 |
| Torres iniciais | Canhão, Bobina de Tesla, Torre de Flechas |
| Como desbloquear | conquista *Dando Corda*: Vença o chefe do ato 3 cinco vezes. |

**Maestria:** 1. Engrenagens extras: +1 nova rolagem no equipamento inicial. (25) · 2. Mola real: +8 de mana a cada onda. (50) · 3. Precisão: todo 9º acerto causa +60% de dano e é crítico. (90) · 4. Corda demais: na última onda da batalha todas as torres atacam 25% mais rápido. (150) · 5. Escape: uma vez por batalha um vazamento fatal deixa você com 9 PV. (240)

### Ash, A Anja Caída

Caiu uma vez, não quebrou nada importante. Torres de luz e de fogo causam +20% de dano, ela cura 3 PV após cada batalha e, uma vez por batalha, um vazamento fatal a deixa com 6 PV.

|  |  |
|---|---|
| PV máximo | 30 |
| Ouro inicial | 99 |
| Torres iniciais | Torre de Flechas, Braseiro, Pináculo Gélido |
| Poderes iniciais | Remendar |
| Como desbloquear | conquista *Acima da Torre Celeste*: Suba a Subida e vença o chefe dela. |

**Maestria:** 1. Auréola: +20 de mana inicial. (25) · 2. Graça: fogueiras curam 15% a mais. (50) · 3. Julgamento: +25% de dano contra elites e chefes. (90) · 4. Asas: mais um espaço de poder. (150) · 5. Segunda queda: mais uma ressurreição por batalha. (240)

### Bram, O Sino Rachado (distorcido)

O sino rachou e ninguém contou para ele. A cada 8s ele congela todos os inimigos por 1,2s, mas uma torre aleatória também para por 3s. Torres causam +10% de dano.

|  |  |
|---|---|
| PV máximo | 40 |
| Ouro inicial | 80 |
| Torres iniciais | Torre de Flechas, Canhão, Pináculo Gélido |
| Como desbloquear | conquista *Sino Rachado*: Vença uma jornada com Bram. |

**Maestria:** 1. Abafado: +40 de mana inicial. (40) · 2. Hino estilhaçante: inimigos congelados sofrem +20% de dano. (80) · 3. Por quem os sinos dobram: a cada 30 abates um vazamento é bloqueado. (130) · 4. Torre do silêncio: +1 carta na escolha de torres. (200) · 5. Marcha fúnebre: uma vez por batalha um vazamento fatal deixa você com 10 PV. (300)

### Vex, O Fumigador (distorcido)

Tudo é veneno se você se esforçar. Veneno acumula 5 a mais e torres de veneno causam +30% de dano, mas todas as outras causam 25% menos.

|  |  |
|---|---|
| PV máximo | 36 |
| Ouro inicial | 90 |
| Torres iniciais | Ninho Venenoso, Torre de Flechas |
| Sorte | 2 |
| Como desbloquear | conquista *O Coração que Sangra*: Atravesse a Porta que Sangra e escute o Coração até o fim. Agora dá para achar metades de chave. |

**Maestria:** 1. Máscara de gás: +6 de PV máximo. (40) · 2. Miasma: inimigos envenenados sofrem +15% de dano. (80) · 3. Borrifo: torres aplicam seus efeitos 15% mais vezes. (130) · 4. Precipitação: inimigos envenenados explodem ao morrer. (200) · 5. Antídoto: uma vez por batalha um vazamento fatal deixa você com 8 PV. (300)

### Tilda, Sem Corda (distorcido)

Desacelera em vez de acelerar. Torres atacam 50% mais rápido na primeira onda e 5% mais devagar a cada onda depois. A cada 20s duas torres travam por 2s.

|  |  |
|---|---|
| PV máximo | 38 |
| Ouro inicial | 99 |
| Torres iniciais | Bobina de Tesla, Metralhadora Gatling, Canhão |
| Como desbloquear | conquista *Debaixo do Fosso*: Pegue a Descida e vença o chefe dela. |

**Maestria:** 1. Rebobinar: +40 de mana inicial. (40) · 2. Mostrador: toda onda começa com +8 de mana. (80) · 3. Engrenagem: torres tecnológicas custam 15% menos. (130) · 4. Último tique: na última onda todas as torres causam +30% de dano. (200) · 5. Chave de corda: uma vez por batalha um vazamento fatal deixa você com 9 PV. (300)

### Ash, A Reerguida (distorcido)

Saiu do Fosso com as asas erradas. Torres causam +1% de dano por PV perdido (máx. 60%), a morte precisa de três tentativas por batalha e as fogueiras curam só metade dela.

|  |  |
|---|---|
| PV máximo | 20 |
| Ouro inicial | 120 |
| Torres iniciais | Braseiro, Torre de Flechas, Sanguessuga |
| Como desbloquear | conquista *A Versão Final*: Abra a Margem e termine a história. |

**Maestria:** 1. Asas de brasa: torres de fogo causam +20% de dano. (40) · 2. Preço de sangue: +2 de mana por abate. (80) · 3. Ira: +20% de dano contra chefes. (130) · 4. Auréola negra: mais um espaço de poder. (200) · 5. Sem fim: mais duas ressurreições por batalha. (300)

## 17. Torres

Todas as 53 torres, por raridade. *Projétil, Raio...* é o tipo de ataque. Os números são do nível 1; níveis 2 e 3 e as formas finais vêm embaixo. Torres marcadas 🔒 só entram na lista de achados depois da conquista indicada.

### Torres inicials

**Torre de Flechas** · Físico · Projétil · 50 de mana · etiquetas: físico, longo alcance

Tiros rápidos e baratos em um alvo. Acerta voadores. (dano 8, a cada 0,7 s, alcance 2,8, acerta voadores)

- nível 2: 45 de mana, +4 dano, +15% velocidade de ataque; nível 3: 70 de mana, +5 dano, +0,4 alcance
- Formas finais: **Arco Longo** (110): +1,5 de alcance, +40% de dano, +15% de chance crítica. · **Saraivada** (110): Atira em 3 alvos de uma vez, +20% de velocidade de ataque.

**Canhão** · Físico · Projétil · 70 de mana · etiquetas: físico, cerco

Projéteis explosivos que ferem grupos. Não acerta voadores. (dano 14, a cada 1,5 s, alcance 2,4)

- nível 2: 60 de mana, +8 dano, +0,2 área de explosão; nível 3: 85 de mana, +10 dano, +15% velocidade de ataque
- Formas finais: **Canhão de Cerco** (140): +60% de dano, perfura 6 de armadura e a destrói aos poucos. · **Bombas de Fragmentação** (140): +0,6 de raio de explosão, +25% de velocidade de ataque.

**Pináculo Gélido** · Gelo · Projétil · 60 de mana · etiquetas: gelo, controle

Raios de gelo que deixam lento. Golpes físicos em congelados ESTILHAÇAM com dano dobrado. (dano 4, a cada 1 s, alcance 2,5, acerta voadores)

- nível 2: 50 de mana, +25% força dos efeitos, +2 dano; nível 3: 75 de mana, +0,6 área de explosão, +30% duração dos efeitos
- Formas finais: **Geleira** (130): 20% de chance de congelar por 1s, +6 de dano. · **Nevasca** (130): +0,8 de área, +30% de velocidade de ataque, lentidão mais forte.

### Torres comums

**Braseiro** · Fogo · Pulso · 75 de mana · etiquetas: fogo

Pulso de fogo curto que incendeia tudo em volta. A queimadura acumula. (dano 5, a cada 1 s, alcance 1,6)

- nível 2: 60 de mana, +3 dano, +30% força dos efeitos; nível 3: 85 de mana, +0,4 alcance, +20% velocidade de ataque
- Formas finais: **Inferno** (150): +60% de dano de queimadura, que dura 50% mais. · **Altar da Fênix** (150): Acerta voadores, +60% de dano, +0,5 de alcance.

**Ninho Venenoso** · Veneno · Projétil · 65 de mana · etiquetas: veneno, natureza

Cospe veneno que acumula e ignora armadura. Ótimo contra tanques. (dano 3, a cada 0,9 s, alcance 2,6, acerta voadores)

- nível 2: 55 de mana, +30% força dos efeitos, +1 alvos extras; nível 3: 80 de mana, +40% duração dos efeitos, +20% velocidade de ataque
- Formas finais: **Praguejador** (140): O veneno respinga (+0,8 de raio), +20% de veneno. · **Corrosivo** (140): Os golpes tiram 3 de armadura e deixam Vulnerável.

**Estilingue** · Físico · Projétil · 40 de mana · etiquetas: físico, longo alcance

Baratíssimo. As pedras ricocheteiam em um segundo inimigo. (dano 7, a cada 0,95 s, alcance 2,6, acerta voadores)

- nível 2: 40 de mana, +4 dano; nível 3: 60 de mana, +1 ricochetes, +15% velocidade de ataque
- Formas finais: **Pedra Quicadora** (100): +4 ricochetes, +45% de dano. · **Mata-Gigantes** (100): As pedras causam 4% da vida máxima a mais e 15% delas atordoam por 0,6s.

**Semeador de Espinhos** · Físico · Armadilha · 45 de mana · etiquetas: físico, tecnologia

Espalha espinhos no caminho ao alcance. Eles se acumulam entre as ondas. Só terrestres. (dano 22, a cada 1,8 s, alcance 1,9)

- nível 2: 45 de mana, +12 dano, +1 cargas; nível 3: 65 de mana, +3 cargas, +25% velocidade de ataque
- Formas finais: **Armadilhas de Urso** (115): +90% de dano, as armadilhas prendem por 1s. · **Campo Minado** (115): As armadilhas viram minas: explodem, +0,5 de raio, +6 armadilhas, +30% de velocidade.

**Cipó-Espinho** · Físico · Campo · 60 de mana · etiquetas: natureza, controle

Cipós agarram todo inimigo terrestre ao alcance. Quanto mais tempo ficam, mais dói. (dano 3, a cada 0,5 s, alcance 1,7)

- nível 2: 50 de mana, +2 dano, +30% força dos efeitos; nível 3: 75 de mana, +0,4 alcance, +0,75 aquecimento máximo
- Formas finais: **Estrangulador** (135): Os cipós apertam duas vezes mais rápido, até +400% de dano. · **Canteiro de Urtigas** (135): Os cipós envenenam (2/s por acúmulo) e deixam muito mais lento.

**Lanterna Fúnebre** · Arcano · Campo · 55 de mana · etiquetas: luz, suporte

Inimigos sob sua luz sofrem mais dano, e torres próximas enxergam mais longe. (dano 2, a cada 0,5 s, alcance 2,2, acerta voadores)

- nível 2: 50 de mana, +35% força dos efeitos, +1 dano; nível 3: 70 de mana, +0,5 alcance, +0,05 support range
- Formas finais: **Farol** (130): +1,2 de raio, torres próximas ganham +10% de alcance e +8% de dano. · **Luz Abrasadora** (130): A própria luz queima: +7 de dano e metade a mais de Vulnerável.

**Espantalho** · Físico · Campo · 50 de mana · etiquetas: natureza, controle

Voadores no alcance são puxados ao chão por 1,5s, e torres que não acertam o ar passam a acertá-los. Desacelera 25% e cutuca por 2 a cada 0,5s. (dano 2, a cada 0,5 s, alcance 2, acerta voadores)

- nível 2: 40 de mana, +0,3 alcance, +25% força dos efeitos; nível 3: 60 de mana, +1 ground, +2 dano
- Formas finais: **Revoada de Corvos** (110): +6 de dano, +0,5 de alcance. · **Lua da Colheita** (110): Lentidão 40% mais forte; inimigos no alcance sofrem +15% de dano.

**Poço de Piche** · Fogo · tar · 55 de mana · etiquetas: fogo, controle

Durante as ondas, derrama piche na estrada ao alcance (até 3 poças, 12s): 40% de lentidão. Golpes de fogo ou inimigos em chamas acendem a poça: 12 de dano de fogo/s por 4s, mais queimadura. Uma em cada três poças pega fogo sozinha. (dano 8, a cada 2,5 s, alcance 2,4)

- nível 2: 45 de mana, +1 cargas, +4 dano; nível 3: 65 de mana, +0,15 área de explosão, +0,5 ignite
- Formas finais: **Piche em Chamas** (120): Toda poça pega fogo sozinha; o fogo do piche fica 2,5x mais quente. · **Mar de Betume** (120): +3 poças, +0,2 de raio, lentidão 50% mais forte.

**Cofrinho** · Arcano · Gerador · 60 de mana · etiquetas: economia, suporte

Guarda 4 de mana a cada 5s durante as ondas. Vencer a batalha paga 1 de ouro a cada 25 de mana guardada. Vender quebra o cofrinho: a mana guardada volta. (a cada 5 s, alcance 1)

- nível 2: 45 de mana, +2 renda de mana; nível 3: 65 de mana, +0,01 gold rate
- Formas finais: **Porco de Ouro** (110): Paga 1 de ouro a cada 10 de mana guardada. · **Porcelana Gorda** (110): +4 de mana guardada por ciclo, ciclos 25% mais rápidos.

**Boneco de Neve** · Gelo · Campo · 65 de mana · etiquetas: gelo, controle

Aura gelada: 2 de dano de gelo a cada 0,5s e 20% de lentidão. Quem fica 2,5s no frio congela por 1,2s. (dano 2, a cada 0,5 s, alcance 1,8)

- nível 2: 50 de mana, +0,3 alcance, +1 dano; nível 3: 70 de mana, -0,5 chill, +0,3 freeze time
- Formas finais: **Abominável** (130): Acerta voadores, +0,5 de alcance, +3 de dano. · **Congelamento Profundo** (130): Congela 0,7s mais cedo e por 0,8s a mais.

**Gato Preto** 🔒 · Físico · Projétil · 55 de mana · etiquetas: vazio, longo alcance

25% de crítico x2,5. Cada golpe tem 10% de chance de sorte estranha: congela 1,2s, +30% de dano sofrido por 4s, +3 de mana, um segundo golpe ou um empurrão de 1,5 casa. (dano 10, a cada 0,9 s, alcance 2,6, acerta voadores)

- nível 2: 45 de mana, +4 dano, +0,05 chance de crítico; nível 3: 65 de mana, +0,05 sorte, +15% velocidade de ataque
- Formas finais: **Sete Vidas** (115): +15% de chance de sorte estranha, +4 de dano. · **Gatuno da Meia-Noite** (115): +20% de chance de crítico, +1,5 de dano crítico.
- Como desbloquear: conquista *Setecentos e Setenta e Sete*: Acerte 777 golpes críticos no total.

### Torres incomums

**Bobina de Tesla** · Arcano · Corrente · 90 de mana · etiquetas: arcano, tecnologia

Raio que salta entre inimigos próximos. (dano 12, a cada 1,2 s, alcance 2,4, acerta voadores)

- nível 2: 70 de mana, +6 dano, +1 saltos; nível 3: 100 de mana, +25% velocidade de ataque, +0,4 chain range
- Formas finais: **Chama-Tempestade** (170): +3 saltos, +20% de dano. · **Sobrecarga** (170): +50% de dano, 25% de chance de atordoar por 0,6s.

**Morteiro** · Físico · Projétil · 100 de mana · etiquetas: físico, cerco

Projéteis de longo alcance mirados onde o inimigo VAI estar. Grande área, só terrestres. (dano 26, a cada 2,6 s, alcance 4,2)

- nível 2: 80 de mana, +14 dano; nível 3: 110 de mana, +0,3 área de explosão, +20% velocidade de ataque
- Formas finais: **Bombarda** (180): +70% de dano, os projéteis tiram 3 de armadura. · **Projéteis de Napalm** (180): Os projéteis incendeiam (6 de queimadura/s), +0,4 de área.

**Balista** · Físico · Projétil · 110 de mana · etiquetas: físico, longo alcance

Virotes enormes que perfuram armadura. Mira no inimigo mais forte. (dano 45, a cada 2,2 s, alcance 4,6, acerta voadores)

- nível 2: 85 de mana, +25 dano; nível 3: 115 de mana, +20% velocidade de ataque, +0,6 alcance
- Formas finais: **Olho Mortal** (190): +30% de chance crítica, +1,0 de dano crítico. · **Arpão** (190): +25% de dano; os virotes deixam 50% lento e Vulnerável.

**Metralhadora Gatling** · Físico · Projétil · 105 de mana · etiquetas: físico, longo alcance, tecnologia

Acelera enquanto atira, até o dobro. Balas pequenas: armadura é um problema. (dano 6, a cada 0,34 s, alcance 2,7, acerta voadores)

- nível 2: 80 de mana, +3 dano; nível 3: 110 de mana, +0,5 spin max, +0,3 alcance
- Formas finais: **Minigun** (185): Acelera duas vezes mais rápido, até +300% de velocidade. · **Munição de Tungstênio** (185): +35% de dano, perfura 5 de armadura, as balas a destroem aos poucos.

**Serra Circular** · Físico · Serra · 95 de mana · etiquetas: físico, tecnologia

Lança uma lâmina que corta tudo, na ida e na volta. (dano 15, a cada 1,7 s, alcance 3)

- nível 2: 75 de mana, +8 dano; nível 3: 105 de mana, +25% velocidade de ataque, +0,5 alcance
- Formas finais: **Serra Gigante** (175): Lâmina enorme: +0,35 de largura, +45% de dano, faz a armadura sangrar. · **Lâminas Gêmeas** (175): Lança 2 lâminas em alvos diferentes, +15% de chance crítica.

**Bacamarte** · Físico · Cone · 90 de mana · etiquetas: físico, cerco

Uma explosão de sucata à queima-roupa: atinge um cone e empurra os inimigos. (dano 20, a cada 1,6 s, alcance 1,9, acerta voadores)

- nível 2: 70 de mana, +10 dano, +10 largura do cone; nível 3: 100 de mana, +20% velocidade de ataque, +0,15 empurrão
- Formas finais: **Canhonada** (170): +0,6 de empurrão, +0,4 de alcance, 20% de chance de atordoar por 0,7s. · **Sopro do Dragão** (170): Sucata incendiária: queima 7/s por acúmulo, +40% de dano, cone mais largo.

**Morteiro Criogênico** 🔒 · Gelo · Projétil · 110 de mana · etiquetas: gelo, cerco, controle

Lança projéteis explosivos de gelo bem longe. Cada um deixa uma poça de gelo que deixa lento e morde. (dano 14, a cada 3 s, alcance 4)

- nível 2: 85 de mana, +8 dano, +1 duração no chão; nível 3: 110 de mana, +0,3 área de explosão, +20% velocidade de ataque
- Formas finais: **Projéteis de Permafrost** (185): As poças duram 3s a mais e deixam 35% mais lento. · **Zero Absoluto** (185): +60% de dano, 18% de chance de congelar por 1,2s.
- Como desbloquear: conquista *Recepção Fria*: Mate um chefe com 4 torres de controle de pé, 2 delas de gelo.

**Sanguessuga** · Veneno · Raio · 95 de mana · etiquetas: sangue

Gruda em um inimigo e o drena. A cada 10 abates, repara 1 PV da base. (dano 6,5, a cada 0,25 s, alcance 2,3, acerta voadores)

- nível 2: 75 de mana, +3,5 dano; nível 3: 105 de mana, +0,05 leech, +0,4 alcance
- Formas finais: **Casulo Vampiro** (175): A cada 3 abates repara 1 PV, +25% de dano. · **Sanguessuga de Três Cabeças** (175): Drena mais 2 inimigos com metade da força, +15% de dano.

**Totem do Frenesi** · Arcano · Suporte · 95 de mana · etiquetas: suporte, natureza

A cada 6 segundos ele uiva: torres próximas atacam 60% mais rápido por 3 segundos. (a cada 6 s, alcance 1,9)

- nível 2: 75 de mana, +0,2 rally speed; nível 3: 105 de mana, +1 rally time, +0,4 alcance
- Formas finais: **Sede de Sangue** (180): O uivo também dá +60% de dano. · **Tambores Sem Fim** (180): Uiva 45% mais vezes: o frenesi quase nunca para.

**Campanário** · Arcano · Pulso · 95 de mana · etiquetas: controle, luz

Toca a cada 2,2s: 14 de dano em tudo no alcance e atordoa por 0,6s (chefes: um terço). (dano 14, a cada 2,2 s, alcance 2, acerta voadores)

- nível 2: 70 de mana, +6 dano, +0,2 alcance; nível 3: 90 de mana, +0,2 atordoamento, +15% velocidade de ataque
- Formas finais: **Sino Grande** (175): +80% de dano, +0,6 de alcance, +0,3s de atordoamento. · **Carrilhão** (175): Toca 60% mais rápido; atordoamento 0,2s mais curto.

**Catapulta** · Físico · Projétil · 105 de mana · etiquetas: físico, cerco

Arremessa pedregulhos a 6 casas: 34 de dano explosivo em raio 1,0 a cada 3s. Não mira a menos de 1,8 casa nem em voadores. (dano 34, a cada 3 s, alcance 6)

- nível 2: 75 de mana, +14 dano; nível 3: 95 de mana, +0,2 área de explosão, +15% velocidade de ataque
- Formas finais: **Trabuco** (185): +2 de alcance, +60% de dano, perfura 5 de armadura. · **Piche Flamejante** (185): +0,3 de área; os pedregulhos incendeiam inimigos (6/s por 3s).

**Vagonete** · Físico · cart · 100 de mana · etiquetas: tecnologia, cerco

Manda um vagonete descendo a estrada mais próxima ao contrário: 30 de dano explosivo em cada inimigo atropelado, depois explode por 45 em raio 0,9. A cada 3s, um de cada vez. Só terrestres. (dano 30, a cada 3 s, alcance 2,4)

- nível 2: 70 de mana, +10 dano; nível 3: 90 de mana, +20% velocidade de ataque, +0,2 área de explosão
- Formas finais: **Trem Desgovernado** (180): Dois vagonetes por vez, +50% de dano, rolam 2 casas/s mais rápido. · **Vagonete de Dinamite** (180): +0,8 de raio da explosão; cada golpe empurra inimigos 0,6 casa para trás.

**Ninho de Coruja** · Físico · Projétil · 110 de mana · etiquetas: longo alcance, natureza

Atiradora com 5,5 de alcance: 38 de dano a cada 2s, o dobro contra voadores, que ela caça primeiro. (dano 38, a cada 2 s, alcance 5,5, acerta voadores)

- nível 2: 75 de mana, +14 dano; nível 3: 95 de mana, +0,8 alcance, +15% velocidade de ataque
- Formas finais: **Corujão** (190): Dano triplo contra voadores, +1 de dano crítico. · **Coruja Notívaga** (190): Atira em 2 alvos por vez, +25% de velocidade de ataque.

**Gêiser Ácido** 🔒 · Veneno · geyser · 100 de mana · etiquetas: veneno, natureza

A cada 2,8s marca o grupo mais denso no alcance; 0,6s depois entra em erupção: 22 de dano de veneno em raio 1,0, arranca 1 de armadura para sempre e corrói mais 2 por 4s. Só terrestres. (dano 22, a cada 2,8 s, alcance 2,8)

- nível 2: 70 de mana, +8 dano, +0,5 armor strip; nível 3: 90 de mana, +0,2 área de explosão, +20% velocidade de ataque
- Formas finais: **Velho Fiel** (175): +60% de dano, arranca mais 1,5 de armadura. · **Chuva Ácida** (175): Acerta voadores, +0,4 de raio, envenena (4/s por 4s).
- Como desbloquear: conquista *Abridor de Latas*: Derrote 50 Portadores de Escudo no total.

### Torres raras

**Farol de Guerra** 🔒 · Arcano · Suporte · 120 de mana · etiquetas: suporte, luz

Não ataca. Torres próximas causam mais dano e atacam mais rápido. (alcance 1,6)

- nível 2: 90 de mana, +0,1 aura de dano, +0,5 alcance; nível 3: 120 de mana, +0,15 aura de velocidade
- Formas finais: **Grito de Guerra** (200): +25% de dano na aura. · **Totem da Pressa** (200): +25% de velocidade na aura, +0,5 de alcance.
- Como desbloquear: conquista *Um Pouco Pior*: Vença uma partida no Difícil. Abre a dificuldade Amaldiçoado.

**Laboratório Alquímico** 🔒 · Arcano · Gerador · 100 de mana · etiquetas: suporte, economia

Produz mana durante as ondas. Construído cedo, se paga sozinho. (a cada 4 s, alcance 1)

- nível 2: 80 de mana, +4 renda de mana; nível 3: 110 de mana, +30% velocidade de ataque
- Formas finais: **Transmutador** (160): +8 de mana por produção. · **Catalisador** (160): Também dá +15% de dano às torres próximas.
- Como desbloquear: conquista *Exagero*: Cause 2.500 de dano em um único golpe.

**Obelisco do Vazio** 🔒 · Arcano · Pulso · 130 de mana · etiquetas: arcano, vazio

Pulso arcano que deixa Vulnerável todo inimigo em volta. (dano 14, a cada 2 s, alcance 2,2, acerta voadores)

- nível 2: 95 de mana, +8 dano, +25% força dos efeitos; nível 3: 125 de mana, +0,5 alcance, +20% velocidade de ataque
- Formas finais: **Singularidade** (210): Os pulsos também deixam 40% lento, +40% de dano. · **Entropia** (210): +75% de força em Vulnerável, que dura 50% mais.
- Como desbloquear: conquista *Vale dos Monumentos*: Construa 150 torres no total.; ou conquista *Suspeito*: Vença 5 partidas seguidas.

**Canhão Elétrico** 🔒 · Físico · Linha · 150 de mana · etiquetas: físico, longo alcance, tecnologia

Carrega devagar e então perfura TUDO em linha reta pelo mapa. Ignora quase toda armadura. (dano 66, a cada 3,2 s, alcance 5, acerta voadores)

- nível 2: 110 de mana, +36 dano; nível 3: 145 de mana, +25% velocidade de ataque, +1 alcance
- Formas finais: **Bobina de Gauss** (240): +50% de dano, os tiros deixam Vulnerável (+25%). · **Repetidor Elétrico** (240): +45% de velocidade de ataque, linha mais larga, +15% de chance crítica.
- Como desbloquear: conquista *Ação Industrial*: Mate um chefe com 6 torres tecnológicas de pé.

**Prisma** · Arcano · Raio · 140 de mana · etiquetas: arcano, luz

Um raio que fica mais forte quanto mais tempo fica no alvo. Divide-se em mais 1 com metade da força. (dano 3,4, a cada 0,2 s, alcance 2,6, acerta voadores)

- nível 2: 105 de mana, +1,8 dano; nível 3: 140 de mana, +0,3 aquecimento máximo, +0,3 alcance
- Formas finais: **Espectro Completo** (230): Divide-se em mais 2 raios. · **Lente Concentradora** (230): Um raio só: +20% de dano, e pode crescer até +220%.

**Invocador de Tempestades** · Arcano · Nuvem · 135 de mana · etiquetas: arcano, natureza

Sua nuvem de tempestade persegue inimigos dentro do alcance da torre e atinge todos embaixo. (dano 17, a cada 0,9 s, alcance 2,9, acerta voadores)

- nível 2: 100 de mana, +9 dano, +0,4 velocidade do projétil; nível 3: 135 de mana, +0,3 área de explosão, +20% velocidade de ataque
- Formas finais: **Supercélula** (225): Uma segunda nuvem caça sozinha, no mesmo alcance. · **Chuva de Granizo** (225): +45% de dano; o granizo deixa 35% lento e às vezes congela.

**Colmeia** · Veneno · Enxame · 125 de mana · etiquetas: natureza, veneno

As abelhas perseguem inimigos por todo o mapa e picam 4 vezes. As picadas envenenam. (dano 6, a cada 1 s, alcance 4, acerta voadores)

- nível 2: 95 de mana, +3 dano, +2 cargas; nível 3: 130 de mana, +35% velocidade de ataque, +25% força dos efeitos
- Formas finais: **Abelhas Assassinas** (215): +4 picadas por abelha, +40% de veneno, +4 abelhas. · **Geleia Real** (215): +60% de dano nas picadas, 25% de chance crítica, abelhas voam 50% mais rápido.

**Cofre Amaldiçoado** 🔒 · Arcano · Gerador · 110 de mana · etiquetas: suporte, economia

Paga 10% de juros sobre a mana guardada após cada onda (máx. 40). Acumular fortalece as torres próximas. (a cada 5 s, alcance 1,7)

- nível 2: 80 de mana, +25 interest cap, +2 renda de mana; nível 3: 110 de mana, +0,04 wealth, +0,4 alcance
- Formas finais: **Banco Goblin** (170): +10% de juros, o limite sobe em 90. · **Altar da Ganância** (170): +15% de dano na aura por 100 de mana guardada (até 400).
- Como desbloquear: conquista *Gosto Adquirido*: Vença uma partida no Amaldiçoado. Abre a dificuldade Condenado.; ou conquista *Tesouro de Dragão*: Tenha 600 de ouro de uma vez.

**Santuário do Espelho** 🔒 · Arcano · Suporte · 120 de mana · etiquetas: luz, suporte

Não ataca. Cada ataque de uma torre vizinha lança uma cópia refletida em outro inimigo próximo com 40% do dano. (alcance 1)

- nível 2: 80 de mana, +0,1 mirror; nível 3: 100 de mana, +0,1 mirror
- Formas finais: **Sala dos Espelhos** (180): Alcança torres a até 2 casas. · **Prata Polida** (180): As cópias causam mais 35% do dano original.
- Como desbloquear: conquista *Horizonte Lotado*: Tenha 8 torres de pé ao mesmo tempo.

**Forja de Barro** · Físico · forge · 130 de mana · etiquetas: físico, controle

Durante as ondas, a cada 5s manda um golem de barro estrada acima (2 por vez). Golens param os inimigos que encontram, socando todos por 14 a cada 0,5s, e quebram após 3s bloqueando (chefes passam por cima). (dano 14, a cada 5 s, alcance 2,6)

- nível 2: 85 de mana, +1,5 resistência, +5 dano; nível 3: 110 de mana, +1 cargas, +20% velocidade de ataque
- Formas finais: **Exército de Terracota** (200): +2 golens por vez, +1s de resistência. · **Golem de Ferro** (200): +4s de resistência, dano dobrado, perfura 6 de armadura.

**Para-raios** · Arcano · fence · 125 de mana · etiquetas: arcano, tecnologia

Eletrocuta o inimigo mais próximo por 18 a cada 0,6s, saltando para mais 1. Dois para-raios a até 5,5 casas fecham uma cerca elétrica: tudo que cruza a linha sofre 18 por descarga. Só terrestres. (dano 18, a cada 0,6 s, alcance 2,2)

- nível 2: 85 de mana, +7 dano; nível 3: 110 de mana, +1,5 fence, +15% velocidade de ataque
- Formas finais: **Portão Tesla** (210): Eletrocuta voadores também, +40% de dano. · **Fornalha de Arco** (210): Descargas 50% mais rápidas; quem leva choque fica 30% mais lento por 0,5s.

**Poço dos Desejos** · Arcano · Gerador · 115 de mana · etiquetas: economia, suporte

+3 de mana a cada 6s durante as ondas. A cada onda vencida: +1 de ouro, depois uma moeda: 50% de chance de +15 de mana, 8% de prêmio máximo de 5x o ouro. (a cada 6 s, alcance 1)

- nível 2: 75 de mana, +1 renda de mana; nível 3: 100 de mana, +0,04 sorte
- Formas finais: **Fonte da Fortuna** (180): +15% de chance de prêmio máximo. · **Poço Fundo** (180): +3 de mana por ciclo (e moedas maiores), +1 de ouro por onda.

**Poço de Tentáculos** · Arcano · grab · 135 de mana · etiquetas: vazio, controle

A cada 2,2s agarra os 2 inimigos da frente no alcance: 28 de dano, e os arrasta 1,6 casa para trás em 0,6s. Cada puxão no mesmo inimigo é mais fraco. Só terrestres. (dano 28, a cada 2,2 s, alcance 2,2)

- nível 2: 85 de mana, +12 dano, +1 alvos extras; nível 3: 110 de mana, +0,6 grab, +15% velocidade de ataque
- Formas finais: **Kraken** (210): Agarra mais 2 inimigos, +30% de dano. · **Bocarra Abissal** (210): +80% de dano, arrasta 0,5 casa a mais, engole não-chefes abaixo de 15% de vida.

### Torres épicas

**Cabeça de Dragão** · Fogo · Cone · 200 de mana · etiquetas: fogo, sangue

Cospe um jato contínuo de fogo. O que ela mata explode. (dano 7, a cada 0,25 s, alcance 2,8, acerta voadores)

- nível 2: 150 de mana, +4 dano, +30% força dos efeitos; nível 3: 195 de mana, +0,5 alcance, +0,1 explosão ao matar
- Formas finais: **Serpe Anciã** (310): Cadáveres explodem com +35% da vida máxima: ondas inteiras em cadeia. +40% de dano. · **Goela Infernal** (310): +45 graus de cone, +70% de queimadura, +50% de dano.

**Pináculo do Tempo** · Arcano · Pulso · 190 de mana · etiquetas: tempo, arcano, controle

De tempos em tempos rebobina os inimigos ao alcance pelo caminho. Torres próximas vivem em tempo acelerado. (dano 18, a cada 4,5 s, alcance 2,4, acerta voadores)

- nível 2: 140 de mana, +0,5 empurrão, +14 dano; nível 3: 185 de mana, +0,1 aura de velocidade, +0,4 alcance
- Formas finais: **Motor do Paradoxo** (300): +1,5 casa de rebobinar, e cada vez causa 10% da vida máxima. · **Acelerador** (300): +35% de velocidade na aura, +0,5 de alcance.

**Posto do Ceifador** 🔒 · Arcano · Cone · 210 de mana · etiquetas: sangue, vazio

Gira a foice e executa os fracos. Cada morte ao alcance é uma alma: +2% de dano, até 100. (dano 26, a cada 1,2 s, alcance 2,2, acerta voadores)

- nível 2: 155 de mana, +14 dano, +0,03 execução; nível 3: 200 de mana, +20% velocidade de ataque, +0,3 alcance
- Formas finais: **Colheita de Almas** (320): +1,5% de dano por alma, até 250 almas. · **Guilhotina** (320): Executa inimigos com +18% a mais de vida, 20% de chance crítica.
- Como desbloquear: conquista *Hoje Também Não*: Vença uma partida com Mortis, o Desenterrado.

**Poço Gravitacional** 🔒 · Arcano · Vórtice · 200 de mana · etiquetas: vazio, tempo, controle

Abre um vórtice no maior grupo ao alcance: tudo é arrastado para um ponto e esmagado. (dano 7, a cada 6 s, alcance 3,4, acerta voadores)

- nível 2: 145 de mana, +5 dano, +0,5 duração no chão; nível 3: 190 de mana, +0,4 área de explosão, +20% velocidade de ataque
- Formas finais: **Horizonte de Eventos** (310): O vórtice nunca fecha: dura 2s a mais, +45% de velocidade de ataque. · **Triturador** (310): +90% de dano e os esmagados ficam duas vezes mais Vulneráveis.
- Como desbloquear: conquista *Mudança de Regime*: Mate o Rei do Vazio.

**Órgão de Ossos** · Arcano · Projétil · 195 de mana · etiquetas: vazio, arcano

Toca notas em um inimigo: 16 de dano a cada 0,8s. Cada 4ª nota é um acorde que acerta tudo no alcance com dano dobrado. (dano 16, a cada 0,8 s, alcance 2,8, acerta voadores)

- nível 2: 110 de mana, +8 dano; nível 3: 140 de mana, +0,4 alcance, +20% velocidade de ataque
- Formas finais: **Réquiem** (300): Cada 3ª nota é um acorde, +40% de dano. · **Tocata** (300): Notas acertam 3 inimigos, +30% de velocidade de ataque.

**Totem Necro** 🔒 · Arcano · necro · 200 de mana · etiquetas: vazio, sangue

Dispara em um inimigo por 22 a cada 1,2s. Inimigos terrestres que morrem no alcance se levantam como esqueletos (até 4) que voltam pela estrada, param inimigos e batem em todos por 22 a cada 0,5s até quebrar (2,5s bloqueando). (dano 22, a cada 1,2 s, alcance 2,6, acerta voadores)

- nível 2: 110 de mana, +1 cargas, +6 dano; nível 3: 140 de mana, +1 resistência, +0,4 alcance
- Formas finais: **Legião de Ossos** (310): +4 esqueletos por vez, levanta e dispara 40% mais rápido. · **Cavaleiro da Morte** (310): +3s de resistência, dano dobrado, perfura 6 de armadura.
- Como desbloquear: conquista *Ladrão de Túmulos*: Vença o chefe do Velho Cemitério.

**Altar da Lua** 🔒 · Arcano · moon · 190 de mana · etiquetas: luz, arcano

Dia nas ondas ímpares: torres no alcance atacam 30% mais rápido. Noite nas ondas pares: causam 40% mais dano. O altar golpeia tudo no alcance a cada 1,6s: 30 de dano de dia, 45 à noite. (dano 30, a cada 1,6 s, alcance 2,4, acerta voadores)

- nível 2: 110 de mana, +0,1 day speed, +0,1 night damage; nível 3: 140 de mana, +0,5 alcance, +12 dano
- Formas finais: **Eclipse** (300): Noite: +40% de dano a mais para as torres, +60% de dano do altar. · **Solstício** (300): Dia: +30% de velocidade de ataque a mais; +0,6 de alcance.
- Como desbloquear: conquista *Turno da Noite*: Vença 25 batalhas sem deixar ninguém passar.

### Torres lendárias

**Forja Solar** · Fogo · Raio · 300 de mana · etiquetas: fogo, luz

Um raio de sol que alcança o mapa todo e continua crescendo sobre o alvo (até +400%). (dano 9, a cada 0,2 s, alcance 30, acerta voadores)

- nível 2: 240 de mana, +4 dano; nível 3: 320 de mana, +0,01 aquecimento, +0,07 explosão ao matar
- Formas finais: **Supernova** (480): As vítimas explodem com +25% da vida máxima, +20% de dano. · **Três Sóis** (450): 2 raios extras com metade da força, +20% de dano.

**Árvore do Mundo** 🔒 · Físico · Pulso · 270 de mana · etiquetas: natureza, luz, suporte

Fica 20% mais forte a cada onda vencida e repara 1 PV da base. As raízes golpeiam e prendem, a copa fortalece torres. (dano 32, a cada 1,8 s, alcance 2,8)

- nível 2: 200 de mana, +16 dano, +0,05 aura de dano; nível 3: 260 de mana, +0,7 alcance, +0,1 growth
- Formas finais: **Yggdrasil** (420): A copa cobre o mapa todo e repara mais 1 PV por onda. As raízes alcançam voadores. · **Ira da Floresta** (420): +120% de dano, raízes golpeiam 35% mais rápido e prendem o dobro de vezes.
- Como desbloquear: conquista *Dedo Verde*: Mate um chefe com 6 torres da natureza de pé.

**O Olho** 🔒 · Arcano · Pulso · 320 de mana · etiquetas: vazio, arcano

Ele vê o mapa inteiro. Cada olhar tira de TODOS os inimigos 2% da vida máxima e acaba com quem tem menos de 8%. (dano 7, a cada 2,4 s, alcance 30, acerta voadores)

- nível 2: 240 de mana, +6 dano, +0,01 dano por % de vida; nível 3: 310 de mana, +25% velocidade de ataque, +0,04 execução
- Formas finais: **Olhar da Perdição** (480): O olhar causa +3% da vida máxima e acaba com quem tem menos de 22%. · **Onisciente** (480): +150% de Vulnerável e 15% de chance de petrificar todos por 0,8s.
- Como desbloquear: conquista *Jogo do Sério*: Mate um chefe com 3 torres do vazio de pé.

**Hidra** 🔒 · Veneno · Projétil · 290 de mana · etiquetas: veneno, natureza

Cada cabeça cospe em um inimigo diferente: 22 de dano de veneno a cada 0,9s mais veneno (4/s por 3s). Começa com 2 cabeças e ganha uma a cada onda vencida, até 5. (dano 22, a cada 0,9 s, alcance 3, acerta voadores)

- nível 2: 160 de mana, +10 dano; nível 3: 200 de mana, +1 heads, +15% velocidade de ataque
- Formas finais: **Lerneia** (430): Até 3 cabeças a mais. · **Glândulas de Veneno** (430): +50% de dano, veneno duas vezes mais forte.
- Como desbloquear: conquista *Muitas Cabeças*: Vença o chefe do ato 4 duas vezes.

**Ovo de Dragão** 🔒 · Fogo · egg · 260 de mana · etiquetas: fogo, sangue

Não faz nada até 2 ondas serem vencidas, então choca: um dragão voa em volta cuspindo fogo, 34 de dano em raio 0,8 a cada 0,5s mais queimadura (6/s por 3s). Fica 8% mais forte a cada onda vencida. (dano 34, a cada 0,5 s, alcance 3,2, acerta voadores)

- nível 2: 150 de mana, +14 dano; nível 3: 190 de mana, -1 hatch, +0,4 alcance
- Formas finais: **Dragão Ancião** (420): +60% de dano, cresce 6% a mais por onda. · **Draco Infernal** (420): +0,6 de raio de fogo; inimigos que ele mata explodem por 15% da vida máxima.
- Como desbloquear: conquista *Debaixo do Fosso*: Pegue a Descida e vença o chefe dela.; ou conquista *Chocadeira*: Cause 250,000 de dano de fogo no total, ou desça a Descida até o fim.

## 18. Poderes

| Poder | Raridade | Recarga | Efeito | Como desbloquear |
|---|---|---|---|---|
| Meteoro | Comum | 35 s | Derruba um meteoro: muito dano de fogo e queimadura em quem sobrar. | Aberto |
| Nova Gélida | Comum | 40 s | Congela os inimigos por 1,5s e depois os deixa com metade da velocidade. Golpes físicos ESTILHAÇAM os congelados. | Aberto |
| Raio em Cadeia | Comum | 30 s | Um raio que salta por até 8 inimigos. | Aberto |
| Remendar | Comum | 90 s | Repara 2 PV da base (3 a partir do ato 2, 4 a partir do ato 4). | Aberto |
| Surto de Mana | Comum | 60 s | Dá 35 de mana na hora (+25 por ato). | Aberto |
| Chuva de Flechas | Comum | 32 s | Flechas castigam uma área por 4 segundos. Acerta voadores. | Aberto |
| Nuvem Venenosa | Incomum | 45 s | Uma nuvem tóxica fica por 6 segundos, acumulando veneno que ignora armadura. | Aberto |
| Aceleração | Incomum | 50 s | Todas as torres atacam 60% mais rápido por 8 segundos. | Aberto |
| Corrida do Ouro | Incomum | 50 s | Por 15 segundos cada abate paga 6 de mana extra (+3 por ato). | conquista *Nada a Declarar*: Termine dois atos inteiros de uma partida sem deixar ninguém passar.; ou 40 de Essência no Santuário |
| Terremoto | Incomum | 55 s | Sacode o mapa inteiro: todo inimigo terrestre sofre dano, fica atordoado e lento. | Aberto |
| Banir | Incomum | 45 s | Arremessa inimigos 5 casas para trás e os deixa Vulneráveis. Chefes mal se mexem. | Aberto |
| Ceifar | Rara | 50 s | Executa tudo com menos de 40% de vida. O resto, e os chefes, sofrem dano arcano. | conquista *Só Por Cima do Meu Cadáver*: Vença uma partida com Mortis, o Guardião das Covas. |
| Praga | Rara | 40 s | Amaldiçoa uma área por 8 segundos: +60% de dano sofrido, armadura destruída, 30% mais lento. | Aberto |
| Parar o Tempo | Rara | 65 s | Para todos os inimigos por 5 segundos, ignorando resistências (chefes 1,75s). Eles sofrem 40% mais dano e as torres atacam 60% mais rápido. | conquista *Desconto para Grupos*: Derrote 15 inimigos com um único poder.; ou 80 de Essência no Santuário |
| Inferno | Rara | 55 s | Incendeia o chão por 7 segundos. | Aberto |
| Buraco Negro | Épica | 80 s | Arrasta os inimigos para um ponto por 4 segundos e depois desaba sobre eles. | conquista *Nulo e sem Efeito*: Vença uma partida com Nyx, a Bruxa do Vazio. |
| Domo da Égide | Épica | 90 s | Protege a base: os próximos 4 inimigos que passarem não causam dano. Chefes passam direto. Repara 2 PV. | Aberto |
| Queda de Estrelas | Épica | 75 s | 16 estrelas despencam sobre inimigos aleatórios. | conquista *Tendinite*: Use 1.000 poderes no total.; ou 100 de Essência no Santuário |
| Armagedom | Lendária | 110 s | Tudo queima por 25% da vida máxima enquanto 12 meteoros arrasam o mapa. | conquista *Problema Resolvido*: Derrote 30 inimigos com um único poder. |
| Desejo | Lendária | 100 s | Algo maravilhoso acontece. Você não escolhe o quê. | conquista *Leiam e Chorem*: Vença uma partida com Jack, Tudo ou Nada. |

## 19. Relíquias

### Relíquias comums (30)

| Relíquia | Efeito | Conjunto | Como conseguir |
|---|---|---|---|
| Pedra de Amolar | Torres físicas causam +15% de dano. |  | Na lista desde o início |
| Núcleo Congelado | Os efeitos das torres de gelo são 25% mais fortes. | Bobo da Corte do Inverno | Na lista desde o início |
| Cristal de Mana | Comece cada batalha com +40 de mana. |  | Na lista desde o início |
| Jarro de Almas | Abates dão +1 de mana. |  | Na lista desde o início |
| Ídolo Dourado | +25% de ouro das batalhas. | Podre de Rico | Na lista desde o início |
| Médico de Campo | Cura 3 PV após cada batalha vencida. | Cirurgião Sem Licença | Na lista desde o início |
| Lente da Clareza | Todas as torres ganham +10% de alcance. |  | Na lista desde o início |
| Caixa de Suprimentos | Ganhe 12 de mana sempre que uma onda começar. | Senhorio Picareta | Na lista desde o início |
| Pedra do Coração | +10 PV máximos. | Cirurgião Sem Licença | Na lista desde o início |
| Dente de Leite | Cada 12º golpe de torre é um crítico com +150% de dano. | Fada do Dente Voluntária | Na lista desde o início |
| Caixa de Fósforos Molhada | Golpes de torre têm 6% de chance de acender e queimar 5 de dano/s (+3 por ato) por 3s. | Incendiário Licenciado | Na lista desde o início |
| Leite Vencido | Golpes de torre têm 8% de chance de envenenar por 4 de dano/s (+2 por ato) por 4s. | Paciente Zero | Na lista desde o início |
| Globo de Neve Trincado | Inimigos chegam 30% mais lentos por 4 segundos. | Bobo da Corte do Inverno | Na lista desde o início |
| Fiapo de Bolso da Sorte | +1 de sorte: itens mais raros em tudo. Continua sendo um fiapo. | Apresentador de Auditório | Na lista desde o início |
| Talão de Cupons Vencidos | Ganhe 25 de ouro agora. Preços das lojas 10% menores. | Podre de Rico | Na lista desde o início |
| Capacete de Escorredor | +3 PV máximos. O primeiro inimigo a chegar na base em cada batalha não causa dano (chefes não contam). |  | Na lista desde o início |
| Coroa de Papel | Todo dano +15% enquanto sua vida estiver cheia. | Manusear com Cuidado | Na lista desde o início |
| Lápis Mordido | Melhora um projeto aleatório, agora mesmo. |  | Na lista desde o início |
| Ovo em Conserva | +5 PV máximos e cura 10 PV agora. Não pergunte sobre o pote. | Cirurgião Sem Licença | Na lista desde o início |
| Campainha Mal-Educada | Começar uma onda dá +6 de mana e +20% de velocidade de ataque por 6s. | Excesso de Cafeína | Na lista desde o início |
| Boneco de Treino Chamado Gary | Todo dano +25% nas 2 primeiras ondas da batalha. |  | conquista *Primeiro Sangue*: Vença sua primeira batalha. |
| Rede de Borboletas | Inimigos voadores chegam já sem 20% da vida. |  | Na lista desde o início |
| Pedra da Preocupação | Cada inimigo que chega na base paga 15 de mana pelo incômodo. |  | conquista secreta *Portas Abertas* (dica: segredo) |
| Curativo Usado | Cura 1 PV a cada 3ª onda vencida, até 2 PV por batalha. Ele já viu coisas. | Cirurgião Sem Licença | Na lista desde o início |
| Prego Enferrujado | Golpes físicos têm 15% de chance de tirar 2 de armadura por 4s. Acumula. |  | Na lista desde o início |
| Meia Eletrizada | Cada 10º abate dá choque em 2 inimigos aleatórios: 30 de dano arcano (+30 por ato). | Para-Raios Humano | conquista *Controle de Pragas*: Derrote 6.000 inimigos no total. |
| Gnomo Julgador | Torres de veneno causam +20% de dano e seu veneno é 10% mais forte. O gnomo desaprova. | Paciente Zero | Na lista desde o início |
| Fusível Reserva | Poderes recarregam 15% mais rápido. | Mago do Curso Noturno | Na lista desde o início |
| Pote de Gorjetas | Cada onda vencida rende 2 de ouro, pagos quando você vence a batalha. | Podre de Rico | conquista *O de Sempre, Por Favor*: Comece 12 partidas. |
| Moeda Engolida | Ganhe 60 de ouro agora. Uma hora sai. | Podre de Rico | Na lista desde o início |

### Relíquias incomums (31)

| Relíquia | Efeito | Conjunto | Como conseguir |
|---|---|---|---|
| Coração de Brasa | Inimigos em chamas explodem ao morrer: 8 + 12% da vida máxima em dano de fogo em volta. | Incendiário Licenciado | Na lista desde o início |
| Frasco da Peste | Inimigos envenenados espalham 3 acúmulos de veneno ao morrer. | Paciente Zero | conquista *Turismo Local*: Vença os chefes do Bosque Verde, da Cova e do Velho Cemitério.; ou 30 de Essência no Santuário |
| Friaca | +25% de dano contra inimigos lentos ou congelados. | Bobo da Corte do Inverno | Na lista desde o início |
| Engrenagem de Relógio | Todas as torres atacam 12% mais rápido. | Excesso de Cafeína | Na lista desde o início |
| Compasso do Arquiteto | Torres custam 12% menos mana. | Senhorio Picareta | Na lista desde o início |
| Livro-Caixa do Banqueiro | Ao vencer uma onda, ganhe 10% da mana não gasta (máx. 30). | Podre de Rico | Na lista desde o início |
| Fragmento da Égide | Os 3 primeiros inimigos a chegar na base em cada batalha não causam dano. Chefes não contam, nem ligam. |  | Na lista desde o início |
| Capacitor | Torres arcanas saltam +1 vez e causam +10% de dano. | Para-Raios Humano | Na lista desde o início |
| Selo do Mercador | Preços das lojas 20% menores. | Podre de Rico | Na lista desde o início |
| Pena de Falcão | +35% de dano contra voadores. |  | Na lista desde o início |
| Dente do Siso | Golpes em inimigos com vida cheia causam +60% de dano. | Fada do Dente Voluntária | Na lista desde o início |
| Maldição Discriminada | Vender uma torre no meio da batalha explode os inimigos próximos: 80 de dano arcano (+80 por ato). Acompanha nota fiscal. | Senhorio Picareta | conquista *Curiosidade*: Entre em 25 eventos inesperados. |
| Pote de Vespas Furiosas | 12% dos abates soltam vespas: 2 inimigos aleatórios são envenenados por 8 de dano/s (+6 por ato, 3 acúmulos) por 4s. | Paciente Zero | Na lista desde o início |
| Ábaco Assombrado | Todas as torres causam +1% de dano a cada 12 de ouro que você carrega (máx. +25%). | Podre de Rico | Na lista desde o início |
| Manual de Incêndio | Quando um inimigo chega na base, todas as torres atacam 40% mais rápido por 6s. | Excesso de Cafeína | conquista *Visita Indesejada*: Vença uma batalha em que um chefe cercou seu castelo. |
| Espresso Duplo | Quando uma onda começa, todas as torres atacam 35% mais rápido por 8s. | Excesso de Cafeína | Na lista desde o início |
| Casca de Banana | Golpes de torre têm 4% de chance de fazer o inimigo escorregar 1,2 casa para trás (chefes: 0,3). |  | Na lista desde o início |
| Terra de Cemitério | Cura 1 PV a cada 15 abates em uma batalha. | Cirurgião Sem Licença | conquista secreta *Speedrun (Categoria Errada)* (dica: segredo) |
| Anel do Humor | A cada onda, um humor aleatório: +30% de dano, +25% de velocidade de ataque, 25 de mana ou 2 PV curados. | Apresentador de Auditório | Na lista desde o início |
| Adesivo de Arco-Íris | Todo dano +3% por tipo diferente de torre em campo (máx. +27%). |  | conquista *Dieta Balanceada*: Cause 4.000 de dano de cada tipo em uma partida. |
| Grimório Atrasado | Usar um poder dá 15 de mana e +20% de velocidade de ataque por 6s. A multa é eterna. | Mago do Curso Noturno | Na lista desde o início |
| Pimenta do Arrependimento | Inimigos em chamas sofrem +20% de dano de tudo. | Incendiário Licenciado | Na lista desde o início |
| Cartaz de Recompensa | Elites e chefes mortos valem 12 de ouro cada, pagos quando você vence. | Carrasco do Mês | Na lista desde o início |
| Fio de Cobre Mastigado | Críticos saltam para um inimigo aleatório: 12 de dano arcano (+12 por ato). | Para-Raios Humano | conquista *Velha Confiável*: Derrote 2.500 inimigos com Torres de Flechas no total. |
| Marmita de Outra Pessoa | +6 PV máximos e cura 1 PV após cada batalha vencida. Nome na tampa: DAVE. | Cirurgião Sem Licença | Na lista desde o início |
| Ordem de Despejo | Torres são vendidas por 90% do custo. Cada venda no meio da batalha: todo dano +5% até o fim (máx. +25%). | Senhorio Picareta | conquista *Liquida Tudo*: Venda 8 torres em uma batalha e vença mesmo assim.; ou 30 de Essência no Santuário |
| A Luva Esquerda | Torres de longa distância atacam 12% mais rápido e ganham +8% de chance crítica. | Carrasco do Mês | Na lista desde o início |
| Capacho Sarcástico | Inimigos no último quarto do caminho sofrem +35% de dano. |  | Na lista desde o início |
| Picador de Gelo Sem Sentimentos | Golpes de gelo têm 4% de chance de congelar. Estilhaçar um congelado causa 25 de dano de gelo em volta (+25 por ato) e deixa 40% lento. | Bobo da Corte do Inverno | conquista *Gelo no Trato*: Vença uma partida com Isolde, a Viúva do Inverno. |
| Composto Consciente | Construir uma torre devolve 12 de mana, até 10 vezes por batalha. Ele agradece. | Senhorio Picareta | Na lista desde o início |
| Espelho Rachado | Recompensas de elites e chefes oferecem mais 1 relíquia. -1 de sorte. | Apresentador de Auditório | conquista *Acumulador, Eu?*: Tenha 15 relíquias de uma vez. Você pode parar quando quiser.; ou 40 de Essência no Santuário |

### Relíquias raras (23)

| Relíquia | Efeito | Conjunto | Como conseguir |
|---|---|---|---|
| Machado do Carrasco | Inimigos com menos de 25% de vida sofrem +60% de dano. | Carrasco do Mês | Na lista desde o início |
| Mata-Gigantes | +30% de dano contra elites e chefes. | Carrasco do Mês | Na lista desde o início |
| Mira do Atirador | Todas as torres ganham +10% de chance crítica e +0,5 de dano crítico. | Carrasco do Mês | Na lista desde o início |
| Guilhotina | Críticos deixam Vulnerável (+25% de dano sofrido por 3s). | Carrasco do Mês | conquista *Nem um Arranhão*: Vença duas batalhas de chefe sem deixar ninguém passar na mesma partida.; ou 40 de Essência no Santuário |
| Bolsa de Projetos | Sua primeira torre em cada batalha é grátis. | Senhorio Picareta | Na lista desde o início |
| Códice do Sábio | Escolhas de torre oferecem mais 1 opção e cartas raras são 5% mais prováveis. |  | conquista *Marque Minhas Palavras*: Tenha 5 projetos no Mk III.; ou 50 de Essência no Santuário |
| Areias do Tempo | Inimigos andam 10% mais devagar. | Bobo da Corte do Inverno | Na lista desde o início |
| Núcleo do Inferno | Queimaduras acumulam até 3 vezes mais. Torres de fogo causam +20% de dano. | Incendiário Licenciado | conquista *Incêndio, Tecnicamente*: Cause 60.000 de dano de fogo em uma partida.; ou 40 de Essência no Santuário |
| Concha Emprestada | O primeiro inimigo a chegar na base em cada ONDA não causa dano. Chefes são grandes demais para isso. |  | conquista *Portão Fechado*: Vença uma partida com Rowan, o Último Guardião. |
| Dente de Ouro | +6% de chance crítica. Críticos têm 10% de chance de soltar 1 de ouro (máx. 15 por batalha), pago quando você vence. | Podre de Rico | Na lista desde o início |
| Dente de Tubarão | Cada abate dá +2% de dano à torre que matou até o fim da batalha (máx. +50%). | Fada do Dente Voluntária | conquista *Tiro no Escuro*: Vença uma partida com Sylva, a Caçadora. |
| Segunda Opinião | Golpes de torre têm 15% de chance de serem repetidos por um colega fantasma: 25 de dano (+25 por ato). | Para-Raios Humano | Na lista desde o início |
| Espinha de Vidro | Todo dano +30%. Cada inimigo que chega na base causa 2 de dano a mais. | Manusear com Cuidado | Na lista desde o início |
| Velinha de Aniversário Solitária | Cada 20º abate explode em festa: um Meteoro grátis cai no lugar. | Incendiário Licenciado | conquista *Calorosas Saudações*: Vença uma partida com Pyra, a Bruxa das Brasas. |
| Chaves para Lugar Nenhum | +1 espaço de poder. Aprenda um poder aleatório agora. | Mago do Curso Noturno | Na lista desde o início |
| Aluguel de Cripta | A cada 3 ondas vencidas, sua próxima torre é grátis. Contas inclusas. | Senhorio Picareta | conquista *Dentro da Tolerância*: Vença uma partida com Cog, o Inventor. |
| Botão de Pânico | Todas as torres atacam 45% mais rápido enquanto você tiver 40% da vida ou menos. | Excesso de Cafeína | Na lista desde o início |
| Horóscopo Errado | A cada 25s de luta, um poder comum ou incomum aleatório acerta um inimigo aleatório de graça. | Apresentador de Auditório | conquista *Tempo Ruim*: Vença 6 atos sob um presságio maldito. |
| Bateria Vazando | Cada 4º abate tira 1 segundo da recarga de todos os poderes. | Mago do Curso Noturno | Na lista desde o início |
| Dedo Congelado | Dano de gelo tem 12% de chance de congelar por 0,8s. | Bobo da Corte do Inverno | conquista *Faxina de Primavera*: Vença uma partida com Isolde, o Degelo.; ou 50 de Essência no Santuário |
| Fermento Natural | +1 PV máximo após cada batalha vencida. Alimente-o. Nunca pare de alimentá-lo. | Cirurgião Sem Licença | Na lista desde o início |
| A Teoria do Big Bum | Torres de cerco ganham +25% de raio de explosão e +20% de dano. |  | Na lista desde o início |
| Dados Viciados | Cada golpe de torre tem 5% de chance de causar 5x de dano. | Apresentador de Auditório | conquista *A Casa Sempre Perde*: Vença uma partida com Jack, o Trapaceiro. |

### Relíquias épicas (13)

| Relíquia | Efeito | Conjunto | Como conseguir |
|---|---|---|---|
| Corrente da Sorte | Todo inimigo que morre explode com 4 + 12% da vida máxima. Repasse para dez inimigos ou já sabe. |  | Na lista desde o início |
| Pão com Tudo | Golpes de torre têm 12% de chance de vir com recheio: queimadura 10/s (+6 por ato), 2 venenos de 8/s (+5), 40% de lentidão, -4 de armadura ou 25% Vulnerável. | Paciente Zero | Na lista desde o início |
| Coroa de Recibos | Todas as torres atacam 2,5% mais rápido por relíquia sua (máx. +50%). |  | Na lista desde o início |
| Seguro de Vida (Letras Miúdas) | Uma vez por batalha, um golpe fatal, mesmo um chefe no portão, deixa você com 1 PV e joga todos os inimigos 3 casas para trás. | Cirurgião Sem Licença | conquista *Valeu Cada Centavo*: Vença uma partida com Midas, o Rei Dourado. |
| O Roteiro do Substituto | Quando um chefe se transforma, todos os poderes recarregam e as torres causam +60% de dano por 15s. Todo dano em chefes +20%. | Mago do Curso Noturno | conquista *Elenco de Peso*: Vença com 6 heróis diferentes. |
| Livro-Caixa Que Morde | Todas as torres causam +1% de dano a cada 6 de ouro que você carrega (máx. +60%). Cada inimigo que chega na base come 6 de ouro. | Podre de Rico | conquista *Nome Limpo*: Vença uma partida com Midas, o Penhorado. |
| Bonequinho de Você | Todo dano +2% por PV perdido (máx. +60%). Perca 6 PV máximos. Às vezes ele pisca. | Manusear com Cuidado | conquista *Reviravolta*: Veja um chefe se recusar a continuar morto. |
| Cronômetros Brigões | A cada 10s de luta, todos os inimigos congelam por 1 segundo enquanto os relógios discutem. | Bobo da Corte do Inverno | Na lista desde o início |
| Canhão de Confete | Cada 30º golpe de torre explode com 50 de dano de fogo (+50 por ato) em um raio festivo. | Incendiário Licenciado | conquista *Não Computa*: Vença uma partida com C.O.G., Versão 9.0. |
| Rim do Mercado Negro | +1 espaço de poder e aprenda um poder raro agora. Perca 8 PV máximos. Você tinha dois mesmo. | Mago do Curso Noturno | conquista *Esmagador de Botões*: Use 20 poderes em uma batalha.; ou 80 de Essência no Santuário |
| Mofo Amigável | O veneno acumula até 5 vezes mais. Envenenados passam 4 acúmulos (6 de dano/s cada) a todos por perto ao morrer. | Paciente Zero | conquista *O Paciente Sobreviveu*: Vença uma partida com Morrow, o Doutor da Peste. |
| Painel Lunar | Poderes são 50% mais fortes. Usar um tem 30% de chance de recarregar todos na hora. | Mago do Curso Noturno | conquista *Eclipse Total*: Vença uma partida com Nyx, o Eclipse. |
| Bigode do Gêmeo Maligno | Torres que atiram acertam 1 alvo extra, torres de raio saltam mais 1 vez. Todas as torres causam 15% menos dano. |  | Na lista desde o início |

### Relíquias lendárias (7)

| Relíquia | Efeito | Conjunto | Como conseguir |
|---|---|---|---|
| A Caneta Vermelha do Autor | Melhora todos os seus projetos, agora mesmo. Todas as torres causam +10% de dano. |  | conquista *Configuração de Fábrica*: Vença uma partida sem nenhum projeto melhorado. |
| A Última Risada | Inimigos com menos de 15% de vida morrem assim que uma torre os acerta. Chefes não, eles não têm senso de humor. | Carrasco do Mês | conquista *Sorte Cega*: Vença uma partida com Sylva, a Arqueira Cega. |
| Infinito de Bolso | Cada abate soma +0,5% a todo dano até o fim da batalha. Não há limite. Nunca houve limite. |  | Na lista desde o início |
| Caixa Que Pode Conter um Gato | A cada onda, observe a caixa: dano dobrado, +75% de velocidade de ataque, 40 de mana (+20 por ato), ou +50% de dano e +40% de velocidade por 20s. | Apresentador de Auditório | conquista *Está Virando Vício*: Vença 10 partidas. |
| Dentadura Completa | Todas as torres ganham +20% de chance crítica e +1 de dano crítico. Críticos envenenam por 10 de dano/s (+8 por ato) por 3s. | Fada do Dente Voluntária | conquista *Imunidade de Rebanho*: Vença uma partida com Morrow, Paciente Zero. |
| Lanche Proibido | +10 PV máximos. Nenhum inimigo que chega na base causa mais de 2 de dano. Um chefe no portão ainda martela. Tem gosto de consequência. |  | conquista *Fim (Rascunho)*: Vença o chefe do ato 5. |
| Pequeno Sol Zangado | A cada 8s de luta ele perde a paciência: todos os inimigos sofrem 25 de dano de fogo (+35 por ato) e 2 queimaduras de 8/s (+6). | Incendiário Licenciado | conquista *Queimada Controlada*: Vença uma partida com Pyra, Já em Chamas. |

### Relíquias de chefe (10)

| Relíquia | Efeito | Conjunto | Como conseguir |
|---|---|---|---|
| Coroa Amaldiçoada | Todas as torres causam +25% de dano. Inimigos têm +15% de vida. |  | Na lista desde o início |
| Sobrecarregador | Todas as torres atacam 30% mais rápido. Perca 10 PV máximos. | Excesso de Cafeína | Na lista desde o início |
| Pedra Filosofal | Comece cada batalha com +120 de mana. Abates dão 1 de mana a menos. |  | Na lista desde o início |
| Amuleto Celeste | Todas as torres acertam voadores e ganham +10% de alcance. |  | Na lista desde o início |
| Tambor de Guerra | Todas as torres causam +20% de dano. Toda onda começa com um rufar de tambores: +12 de mana. | Excesso de Cafeína | conquista *Pacote de Rescisão*: Tenha 4 relíquias de chefe de uma vez.; ou 60 de Essência no Santuário |
| Tanque de Clonagem | Todo dano +15% e batalhas +15% de ouro. 30% dos inimigos chegam com um gêmeo idêntico, e gêmeos não dão mana. |  | Na lista desde o início |
| Trono de Vidro | Todo dano +60%. Inimigos que chegam na base causam o dobro de dano. | Manusear com Cuidado | Na lista desde o início |
| Moeda de Duas Caras | +4 de sorte e apostas em eventos são 25% mais favoráveis. Torres custam 10% mais mana. | Apresentador de Auditório | Na lista desde o início |
| Coração Seminovo | Poderes recarregam duas vezes mais rápido, são 40% mais fortes e você ganha um espaço de poder. Cada uso custa 1 PV (nunca o último). | Mago do Curso Noturno | conquista *Bonecas Russas*: Vença um chefe que muda de forma duas vezes em uma batalha. |
| Manifesto Minimalista | Com 6 torres ou menos em campo, todo dano é +75%. Com mais, as torres atacam 10% mais devagar. |  | conquista *Sem Testemunhas*: Vença uma partida com Rowan, o Perjuro. |

## 20. Conjuntos de relíquias

| Conjunto | Precisa de | Bônus | Relíquias |
|---|---|---|---|
| Bobo da Corte do Inverno | 3 | Torres de gelo causam +40% de dano, e congelados sofrem +40% de dano de tudo. | Núcleo Congelado, Friaca, Areias do Tempo, Globo de Neve Trincado, Picador de Gelo Sem Sentimentos, Dedo Congelado, Cronômetros Brigões |
| Fada do Dente Voluntária | 3 | Todas as torres ganham +15% de chance crítica. Cada 40º crítico cura 1 PV e deixa 1 de ouro sob o travesseiro. | Dente de Leite, Dente do Siso, Dente de Ouro, Dente de Tubarão, Dentadura Completa |
| Incendiário Licenciado | 3 | Queimar dói 60% mais, e todo inimigo já chega em chamas (6 de dano/s, +5 por ato, por 5s). | Coração de Brasa, Núcleo do Inferno, Caixa de Fósforos Molhada, Pimenta do Arrependimento, Velinha de Aniversário Solitária, Canhão de Confete, Pequeno Sol Zangado |
| Paciente Zero | 3 | Veneno dói 50% mais e acumula até 5 vezes mais. 10% dos abates espirram 4 acúmulos de veneno (6 de dano/s, +5 por ato) na multidão. | Frasco da Peste, Leite Vencido, Pote de Vespas Furiosas, Gnomo Julgador, Mofo Amigável, Pão com Tudo |
| Para-Raios Humano | 3 | Torres arcanas causam +25% de dano. A cada 6s de luta, 4 inimigos aleatórios são atingidos por 35 de dano arcano (+35 por ato). | Capacitor, Meia Eletrizada, Fio de Cobre Mastigado, Bateria Vazando, Fusível Reserva, Segunda Opinião |
| Carrasco do Mês | 3 | Inimigos com menos de metade da vida sofrem +35% de dano. Matar um elite ou chefe dá a todas as torres +40% de dano por 10s. | Machado do Carrasco, Guilhotina, Mira do Atirador, Mata-Gigantes, Cartaz de Recompensa, A Última Risada, A Luva Esquerda |
| Podre de Rico | 3 | +35% de ouro. Torres causam +4% de dano a cada 25 de ouro que você carrega (máx. +40%). Você cheira a moeda. | Ídolo Dourado, Ábaco Assombrado, Livro-Caixa Que Morde, Pote de Gorjetas, Moeda Engolida, Livro-Caixa do Banqueiro, Selo do Mercador, Talão de Cupons Vencidos, Dente de Ouro |
| Senhorio Picareta | 3 | Torres custam 15% menos mana. Todo dano +3% por torre em campo (máx. +30%). O conserto nunca vem. | Compasso do Arquiteto, Bolsa de Projetos, Ordem de Despejo, Composto Consciente, Aluguel de Cripta, Caixa de Suprimentos, Maldição Discriminada |
| Manusear com Cuidado | 3 | Todo dano +40% enquanto nenhum inimigo chegar na base nesta batalha. Depois disso, as torres atacam 30% mais rápido de pura birra. | Espinha de Vidro, Trono de Vidro, Coroa de Papel, Bonequinho de Você, Botão de Pânico, Espelho Rachado, Manual de Incêndio |
| Cirurgião Sem Licença | 3 | +10 PV máximos, +1 PV máximo após cada batalha vencida e 1 PV de volta por onda vencida. Assine aqui. E aqui. | Médico de Campo, Pedra do Coração, Curativo Usado, Rim do Mercado Negro, Terra de Cemitério, Ovo em Conserva, Marmita de Outra Pessoa, Fermento Natural, Seguro de Vida (Letras Miúdas) |
| Apresentador de Auditório | 3 | +2 de sorte. Cada onda abre uma porta: 40 de mana (+20 por ato), 8 de ouro, uma proteção que bloqueia 2 inimigos, uma torre grátis ou +50% de dano por 15s. | Dados Viciados, Moeda de Duas Caras, Anel do Humor, Caixa Que Pode Conter um Gato, Fiapo de Bolso da Sorte, Horóscopo Errado, Espelho Rachado |
| Mago do Curso Noturno | 3 | +1 espaço de poder e poderes 30% mais fortes. Usar um dá a todas as torres +30% de dano por 8s. Diploma a caminho. | Grimório Atrasado, Chaves para Lugar Nenhum, Painel Lunar, Fusível Reserva, O Roteiro do Substituto, Coração Seminovo, Bateria Vazando, Rim do Mercado Negro |
| Excesso de Cafeína | 3 | Todas as torres atacam 20% mais rápido. Os primeiros 10s de cada onda dão +50% de velocidade de ataque. Dá para ouvir cores. | Engrenagem de Relógio, Espresso Duplo, Campainha Mal-Educada, Manual de Incêndio, Sobrecarregador, Tambor de Guerra, Botão de Pânico |

## 21. Sinergias

| Sinergia | Etiqueta | Níveis |
|---|---|---|
| Disciplina de Ferro | físico | 3: Torres físicas +10% de dano. · 6: Torres físicas +25% de dano e perfuram +3 de armadura. |
| Atiradores | longo alcance | 2: Torres de longa distância +12% de alcance. · 4: Torres de longa distância +12% de alcance e +10% de chance crítica. |
| Artilharia | cerco | 2: Torres de cerco +20% de raio de explosão. · 4: Torres de cerco +20% de área e +25% de dano. |
| Permafrost | gelo | 2: Efeitos de gelo 20% mais fortes. · 3: Efeitos de gelo 20% mais fortes e 40% mais longos; dano de gelo +40%. |
| Fogo Selvagem | fogo | 2: Queimaduras 30% mais fortes. · 3: Queimaduras 30% mais fortes; torres de fogo atacam 25% mais rápido. |
| Pestilência | veneno | 2: Veneno 30% mais forte. · 3: Veneno 30% mais forte, dura 50% mais e respinga. |
| Condução | arcano | 2: Torres arcanas +15% de dano e +1 salto. · 4: Torres arcanas +35% de dano e +2 saltos. |
| Harmonia Elemental | várias | 1: Uma torre de cada elemento: TODAS as torres +15% de dano. |
| Máquina Bem Lubrificada | tecnologia | 2: Torres tecnológicas atacam 12% mais rápido. · 4: Torres tecnológicas atacam 28% mais rápido e perfuram mais 3 de armadura. |
| Mata Fechada | natureza | 2: Torres da natureza ficam 4% mais fortes a cada onda vencida. · 4: Torres da natureza ficam 9% mais fortes a cada onda vencida; efeitos 20% mais fortes. |
| Esplendor | luz | 2: TODAS as torres +8% de alcance. · 3: TODAS as torres +10% de alcance e +8% de chance crítica. |
| Olhar Abissal | vazio | 2: Torres do vazio executam inimigos 5% mais cedo. · 3: Torres do vazio executam 10% mais cedo e causam 2% da vida máxima a mais. |
| Pacto de Sangue | sangue | 2: Torres de sangue +15% de dano e reparam 0,05 PV da base por abate. · 3: Torres de sangue +30% de dano e reparam 0,1 PV da base por abate. |
| Cronomancia | tempo | 2: TODAS as torres atacam 10% mais rápido. |
| Confinamento | controle | 3: Torres de controle: efeitos duram 40% mais, +25% de dano. |

**Torres por etiqueta:**

- **arcano:** Bobina de Tesla, Obelisco do Vazio, Prisma, Invocador de Tempestades, Pináculo do Tempo, O Olho, Para-raios, Órgão de Ossos, Altar da Lua
- **sangue:** Sanguessuga, Cabeça de Dragão, Posto do Ceifador, Totem Necro, Ovo de Dragão
- **controle:** Pináculo Gélido, Cipó-Espinho, Morteiro Criogênico, Pináculo do Tempo, Poço Gravitacional, Espantalho, Poço de Piche, Boneco de Neve, Campanário, Forja de Barro, Poço de Tentáculos
- **economia:** Laboratório Alquímico, Cofre Amaldiçoado, Cofrinho, Poço dos Desejos
- **fogo:** Braseiro, Cabeça de Dragão, Forja Solar, Poço de Piche, Ovo de Dragão
- **gelo:** Pináculo Gélido, Morteiro Criogênico, Boneco de Neve
- **luz:** Farol de Guerra, Lanterna Fúnebre, Prisma, Forja Solar, Árvore do Mundo, Campanário, Santuário do Espelho, Altar da Lua
- **natureza:** Ninho Venenoso, Cipó-Espinho, Totem do Frenesi, Invocador de Tempestades, Colmeia, Árvore do Mundo, Espantalho, Ninho de Coruja, Gêiser Ácido, Hidra
- **físico:** Torre de Flechas, Canhão, Morteiro, Balista, Estilingue, Semeador de Espinhos, Metralhadora Gatling, Serra Circular, Bacamarte, Canhão Elétrico, Catapulta, Forja de Barro
- **veneno:** Ninho Venenoso, Colmeia, Gêiser Ácido, Hidra
- **longo alcance:** Torre de Flechas, Balista, Estilingue, Metralhadora Gatling, Canhão Elétrico, Gato Preto, Ninho de Coruja
- **cerco:** Canhão, Morteiro, Bacamarte, Morteiro Criogênico, Catapulta, Vagonete
- **suporte:** Farol de Guerra, Laboratório Alquímico, Lanterna Fúnebre, Totem do Frenesi, Cofre Amaldiçoado, Árvore do Mundo, Cofrinho, Santuário do Espelho, Poço dos Desejos
- **tecnologia:** Bobina de Tesla, Semeador de Espinhos, Metralhadora Gatling, Serra Circular, Canhão Elétrico, Vagonete, Para-raios
- **tempo:** Pináculo do Tempo, Poço Gravitacional
- **vazio:** Obelisco do Vazio, Posto do Ceifador, Poço Gravitacional, O Olho, Gato Preto, Poço de Tentáculos, Órgão de Ossos, Totem Necro

## 22. Presságios

| Presságio | Tipo | Efeito |
|---|---|---|
| Maré Veloz | Maldição | Inimigos andam 10% mais rápido. |
| Temporada de Couro Grosso | Maldição | Inimigos têm mais 2 de armadura. |
| Neblina Inconveniente | Maldição | Todas as torres perdem 10% de alcance. |
| Alvenaria Sonolenta | Maldição | A cada 12s de luta, uma torre aleatória cochila por 4s. |
| Estrada com Pedágio | Maldição | Cada inimigo que chega na base também embolsa 4 de ouro. |
| Reunião de Família | Maldição | 12% dos inimigos trazem um primo idêntico. |
| Maldição do Bis | Maldição | Chefes têm 30% mais chance de voltar como algo pior. |
| Pilhas Fracas | Maldição | Poderes recarregam 30% mais devagar. |
| A Lua dos Dentes | Maldição | Inimigos que chegam na base causam 1 de dano a mais. |
| Temporada de Titãs | Maldição | Inimigos têm 12% mais vida, elites ganham um afixo extra. |
| Tempo de Vidro | Maldição | Todo dano +20%. Inimigos que chegam na base causam 1 de dano a mais. |
| Febre do Ouro | Maldição | Batalhas dão 50% mais ouro. Inimigos têm 10% mais vida e sapatos melhores (+5% de velocidade). |
| Estrelas Bêbadas | Bênção | Cada golpe de torre causa entre 40% e 190% do dano. As estrelas sentem muito. |
| Vento a Favor Suspeito | Bênção | Todas as torres atacam 10% mais rápido. |
| Chuva de Mana | Bênção | +30 de mana inicial e +8 de mana sempre que uma onda começa. |
| Estranho Gentil | Bênção | Cura 2 PV após cada batalha vencida. Alguém anda deixando sopa. |
| Temporada de Gripe | Bênção | Inimigos chegam sem 8% da vida. |
| Queima de Estoque | Bênção | Lojas 25% mais baratas e sorte +1. |
| O Véu Fino | Bênção | Poderes recarregam 25% mais rápido e são 20% mais fortes. |

## 23. Eventos

### A Porta Trancada

*Uma porta está no meio da estrada, presa a nada. A fechadura tem formato de metade de alguma coisa. Atrás dela, bem baixinho, alguém corrige uma frase.*

- **Arrombar**: Perca 14 de PV. Pegue a meia chave pendurada lá dentro.
- **Forçar a fechadura**: 50%: pegue a meia chave. 50%: perca 6 de PV e a fechadura emperra de vez.
- **Bater educadamente**: Pague 120 de ouro. Alguém passa a meia chave pela fresta do correio.
- **Deixar trancada**: Nem era a sua porta, afinal.

### O Santuário da Estrada

*Antes de a estrada se dividir, um velho santuário pulsa com poder. Ele oferece um único presente a quem marcha contra a escuridão.*

- **Presente da Moeda**: Ganhe 100 de ouro.
- **Presente da Fortitude**: +8 PV máximos.
- **Presente do Ofício**: Melhora um projeto aleatório.
- **Presente do Desconhecido**: Receba uma relíquia comum aleatória.

### Santuário Abandonado

*Um altar rachado, ainda quente. Algo antigo está escutando.*

- **Rezar**: Perca 7 PV. Receba uma relíquia incomum.
- **Profanar**: 50%: ganhe 90 de ouro. 50%: perca 12 PV.
- **Ir embora**: Nada acontece.

### Carroça Tombada

*A carroça de um mercador está na vala. Caixas de projetos estão espalhadas na lama, e você ouve rosnados por perto.*

- **Ajudar o mercador**: Pague 25 de ouro. Receba um projeto incomum.
- **Saquear as caixas**: Ganhe 50 de ouro. 40% de chance de emboscada.
- **Ir embora**: Vá embora.

### Forja Abandonada

*A bigorna está fria, mas o fole ainda funciona. Com algum esforço, dá para melhorar seus projetos.*

- **Trabalhar no fole**: Perca 6 PV. Melhora um projeto aleatório.
- **Derreter a sucata**: Ganhe 35 de ouro.
- **Ir embora**: Siga em frente.

### O Apostador

*Uma figura sorridente embaralha dados de osso. "Dobro ou nada, comandante?"*

- **Apostar 40 de ouro**: 50%: ganhe 100 de ouro.
- **Apostar seu sangue**: 50%: receba uma relíquia rara. 50%: perca 10 PV.
- **Recusar**: Guarde sua moeda.

### Biblioteca Antiga

*Prateleiras empoeiradas guardam esquemas de torres há muito esquecidas.*

- **Estudar a noite toda**: Perca 5 PV máximos. Receba um projeto raro.
- **Descansar entre os livros**: Cura 20% dos PV máximos.
- **Ir embora**: Saia em silêncio.

### Fonte ao Luar

*Água prateada brilha sob a lua.*

- **Beber**: Cura 25% dos PV máximos.
- **Encher um frasco**: +5 PV máximos.

### Emboscada!

*Saqueadores de elite bloqueiam a estrada. Suas armaduras brilham. Eles querem briga.*

- **Lutar**: Enfrente uma batalha de ELITE (recompensas de elite).
- **Fugir**: Perca 8 PV.

### Sábio Errante

*Um velho engenheiro se oferece para revisar seus projetos, por um preço.*

- **Pagar 70 de ouro**: Melhora 2 projetos aleatórios.
- **Pedir conselhos**: Ganhe 15 de ouro.
- **Ir embora**: Recuse com educação.

### Ídolo Amaldiçoado

*Um ídolo de jade encara você do pedestal. É lindo. É errado.*

- **Pegar**: Receba uma relíquia rara. Perca 6 PV máximos.
- **Quebrar**: Ganhe 40 de ouro.
- **Ir embora**: Algumas coisas é melhor deixar quietas.

### Refugiados

*Aldeões fogem da guerra. Alguns são construtores habilidosos.*

- **Dar 30 de ouro**: +6 PV máximos.
- **Recrutar construtores**: Receba um projeto comum.
- **Ir embora**: Deseje boa sorte a eles.

### O Poço dos Elogios

*"Belas botas", diz o poço. Ninguém é tão gentil com você há semanas. Ele pede algo brilhante, só para segurar.*

- **Jogar metade do ouro**: Perca metade do ouro. Receba uma relíquia rara.
- **Entrar no poço**: 60%: ganhe 80 de ouro. 40%: perca 9 PV. O poço apoia você de qualquer jeito.
- **Elogiar de volta**: Cura 10% dos PV máximos.

### Feira de Trocas de Um Só

*Um homem está atrás de uma manta cheia de tralha. "Não vendo. Troco. Você não vai saber o quê. Nem eu. É aí que está o romance."*

- **Trocar às cegas**: Perca uma relíquia aleatória. Receba 2 relíquias aleatórias.
- **Trocar com romance**: Perca 2 relíquias aleatórias. Receba uma relíquia épica.
- **Ir embora**: Ele acena com a luva de outra pessoa.

### A Arquiteta Desonrada

*"Disseram que minhas torres eram 'estruturalmente perturbadoras'. Deixe-me retocar uma das suas. Sem desenhos. Só sentimento."*

- **Dar um projeto a ela**: Uma torre aleatória vira outra da raridade seguinte (mantém o Mk).
- **Dar dois, e 40 de ouro**: Duas torres aleatórias viram outras mais raras.
- **Recuar devagar**: Suas torres continuam chatas e de pé.

### A Moeda Que Se Multiplica

*Uma moeda em um toco de árvore se divide em duas enquanto você olha. Depois em quatro. Ela olha para a sua bolsa com o que só pode ser chamado de interesse.*

- **Pousar a bolsa**: 55%: dobre seu ouro (até +200). 45%: perca tudo.
- **Pegar quatro e correr**: Ganhe 30 de ouro.

### Banco de Sangue Comunitário

*Uma caveira alegre atrás de uma mesa dobrável. "Estamos abertos! Aceitamos depósitos! Nunca ninguém perguntou sobre saques!"*

- **Doar um pouco**: Perca 8 PV. Ganhe 75 de ouro e um adesivo.
- **Doar bastante**: Perca 10 PV máximos. Receba uma relíquia rara e um poder raro.
- **Perguntar sobre saques**: Cura 15% dos PV máximos. Ela precisa confirmar com alguém.

### O Tribunal das Mariposas

*Nove mariposas de peruquinha. Você é acusado de Estar Quentinho. O oficial de justiça dorme no seu cabelo.*

- **Declarar-se culpado**: Este ato é amaldiçoado. Ganhe 120 de ouro de assistência jurídica.
- **Defender a si mesmo**: 50%: este ato é abençoado. 50%: este ato é amaldiçoado.
- **Subornar o júri (óleo de lamparina)**: Pague 35 de ouro. Este ato é abençoado.
- **Apagar sua lanterna**: A sessão é suspensa em confusão.

### Vendedor de Clima

*"Que bela desgraça você tem aí em cima. Eu poderia tirar. Também poderia pôr uma mais bonita. Instalação não inclusa."*

- **Mandar tirar**: Pague 25 de ouro. Remove o presságio deste ato.
- **O céu de luxo**: Pague 60 de ouro. Este ato é abençoado.
- **O de mostruário**: Este ato é amaldiçoado. Receba uma relíquia incomum.
- **Só olhando**: Ele sabe. Estão sempre só olhando.

### O Mago Esquecido

*"Eu sei um feitiço! Sei um feitiço que me diz qual feitiço eu sei! Esse feitiço eu não sei. Troca?"*

- **Trocar feitiços**: Esqueça um poder aleatório. Aprenda um poder épico.
- **Tomar notas**: Aprenda um poder aleatório. (Com os espaços cheios, substitui o mais antigo.)
- **Lembrá-lo de comer**: Ganhe 25 de ouro. Ele acha que você é sobrinho dele.

### Você, Só Que Mais Bem Vestido

*Da esquina surge você. Casaco melhor. Menos cicatrizes. Os dois levam a mão à arma no mesmo instante.*

- **Lutar consigo mesmo**: Receba uma relíquia incomum e enfrente uma batalha de elite pelas recompensas.
- **Trocar de casaco**: Perca 6 PV. Uma torre aleatória vira outra mais rara. Os bolsos estão cheios de projetos.
- **Acenar e seguir andando**: Nenhum dos dois jamais vai comentar.

### Um Baú Honesto

*O baú tem dentes e uma plaquinha: SOU UM MÍMICO. ESTOU TENTANDO MUDAR. POR FAVOR, TENHA PACIÊNCIA.*

- **Pôr a mão mesmo assim**: 70%: receba uma relíquia rara. 30%: perca 14 PV e ele chora por isso.
- **Alimentá-lo com 20 de ouro**: Pague 20 de ouro. Receba uma relíquia comum. Ele trabalha no próprio ritmo.
- **Deixar um bilhete de incentivo**: Cura 8% dos PV máximos. Ser gentil faz bem.

### O Último Cobrador de Impostos

*O reino caiu há oitenta anos. Não avisaram a ele. O livro diz que você deve pela estrada, pelo ar e pela guerra.*

- **Pagar seus impostos**: Perca 30% do ouro. +8 PV máximos. Orgulho cívico alimenta.
- **Pedir deduções**: 45%: ganhe 90 de ouro. 55%: perca uma relíquia aleatória como garantia.
- **Dar a notícia com jeitinho**: Perca 4 PV. Leva a noite toda e ele chora no seu ombro.

### Fosso da Orquestra

*É um fosso. Tem uma orquestra dentro. Procuram alguém para o triângulo desde que morreram.*

- **Tocar o triângulo**: Perca 5 PV de medo do palco. Aprenda um poder incomum.
- **Reger**: 40%: todos os seus projetos são melhorados. 60%: perca 8 PV máximos e o respeito dos oboés.
- **Aplaudir e sair**: Vão falar disso por mais cem anos.

### Uma Encomenda para Você

*Tem seu nome. O remetente também é o seu nome. Algo lá dentro faz tique-taque, ou mastiga.*

- **Abrir**: Uma relíquia aleatória, um poder aleatório ou uma luta, com chances iguais.
- **Devolver ao remetente**: Ganhe 20 de ouro de postagem. Você vai recebê-la de novo um dia.

### A Bigorna Faminta

*Ela não quer ferro. Já comeu ferro. Ela se inclina para a sua bolsa e faz um pequeno tinido esperançoso.*

- **Dar uma relíquia a ela**: Perca uma relíquia aleatória. Melhora 3 projetos aleatórios.
- **Dar o dedo a ela**: Perca 4 PV máximos. Melhora um projeto aleatório.
- **Dizer que há outros por aí**: A bigorna vai ficar bem. Provavelmente.

### Vilões Anônimos

*Cadeiras dobráveis em círculo. Um necromante serve chá. "Ninguém aqui vai julgar você. Exceto o Keith. O Keith é juiz."*

- **Compartilhar algo**: Remove o presságio deste ato e cura 12% dos PV máximos.
- **Roubar os biscoitos**: +6 PV máximos. Este ato é amaldiçoado. Eram do Keith.
- **Beber o chá em silêncio**: Cura 10% dos PV máximos.

### A Mão Decepada

*Ela se senta quando você chega e ergue três dedos. Depois, pensando melhor, dois.*

- **Desejar poder**: Receba uma relíquia épica. Perca 12 PV máximos. Um dedo se fecha.
- **Desejar riqueza**: Ganhe 150 de ouro. Este ato é amaldiçoado. Um dedo se fecha.
- **Apertar a mão**: Tem um aperto firme e não quer o seu mal. +3 PV máximos.

### Piquete

*Goblins com cartazes: SALÁRIO JUSTO PARA JOGO SUJO. ADICIONAL DE RISCO JÁ. Eles olham para você com interesse profissional.*

- **Doar ao fundo de greve**: Pague 45 de ouro. Este ato é abençoado e você recebe uma relíquia comum.
- **Furar o piquete**: Ganhe 65 de ouro e enfrente os grevistas.
- **Gritar junto por um tempo**: Ganhe 10 de ouro e dor de garganta.

### A Alcova das Mercadorias

*Uma alcova de vidro brilha no escuro. Atrás dela: relíquias em pequenas espirais. Uma fenda. Um botão que diz SIM e outro que diz SIM TAMBÉM.*

- **SIM**: Pague 50 de ouro. 80%: uma relíquia incomum. 20%: fica presa.
- **SIM TAMBÉM**: Pague 110 de ouro. 75%: uma relíquia rara. 15%: uma épica. 10%: fica presa.
- **Chutar**: 35%: uma relíquia aleatória. 65%: perca 7 PV para a própria bota.
- **Passar direto**: Ela zumbe um pouco mais triste.

### O Cartógrafo Morto

*Ele desenhou o mundo inteiro e depois, para completar, a si mesmo, morto, bem aqui. A semelhança é notável.*

- **Pegar o mapa**: Receba 2 projetos aleatórios. Este ato é amaldiçoado.
- **Pegar a tinta**: Perca 7 PV (não é tinta). Receba um projeto raro.
- **Terminar o último mapa**: Você se desenha indo embora. +4 PV máximos.

### A Porta Debaixo da Escada

*Não havia escada aqui, e agora há uma porta debaixo dela. Alguém lá dentro respira no mesmo ritmo que você.*

- **Abrir**: Receba uma relíquia épica, perca 5 PV máximos e enfrente uma batalha de elite. Você vai querer a relíquia.
- **Passar uma relíquia por baixo**: Perca uma relíquia aleatória. Aprenda um poder épico. A respiração agradece.
- **Prender a respiração**: Ela também prende. Você vence. Por pouco. Perca 3 PV.

### O Crupiê de Ossos

*Um esqueleto de viseira verde embaralha cartas numa mesa que não estava ali um instante atrás. "Vinte-e-um, comandante? A casa joga limpo. A casa também está morta, então tem tempo."*

- **Play a hand (bet $stake gold)**: Peça carta ou pare contra o crupiê. Vitória: o dobro da aposta. Blackjack paga 3:2. Empate: aposta de volta.
- **High stakes (bet $stake gold)**: Metade da bolsa numa mão só. Jogando bem, vence cerca de 43% das mãos e empata 9%.
- **Apostar uma relíquia**: Vitória: ganhe uma relíquia rara (épica com blackjack). Derrota: perca uma relíquia aleatória.
- **Ir embora**: A mandíbula do crupiê estala de decepção.

### A Roleta de Ossos

*Um crupiê sem pele e de postura impecável gira uma roleta de trinta e sete casas. "Faites vos jeux. O zero é verde, como o seu herói."*

- **Bet $stake gold on red**: 18 de 37 casas (49%). Paga 1:1.
- **Bet $stake gold on even**: 18 de 37 casas (49%). Paga 1:1. Aqui o zero não é par.
- **Bet $stake gold on 13**: 1 de 37 casas (2,7%). Paga 35:1. Azar de alguém.
- **Seguir caminho**: A roleta continua girando sem você. Sempre continua.

### Abaixo ou Acima de Sete

*Três carniçais agachados numa cripta jogam dados entalhados nos nós dos dedos de alguém. "O sete é a dobradiça, carne fresca. Abaixo, acima ou na mosca?"*

- **Bet $stake gold on under 7**: De 2 a 6 com dois dados: 15 em 36 (42%). Paga 1:1.
- **Bet $stake gold on over 7**: De 8 a 12 com dois dados: 15 em 36 (42%). Paga 1:1.
- **Bet $stake gold on exactly 7**: 6 em 36 (17%). Paga 4:1.
- **Recuar devagar**: Um deles usava um nó de dedo de verdade. Ainda preso à mão.

### A Máquina Faminta

*Um caça-níquel está no meio da estrada, com uma boca no lugar da fenda das moedas. Ele sorri para a sua bolsa. Sorri mais ainda para o seu pescoço.*

- **Feed it $stake gold**: Três iguais pagam: moedas 12x o ouro, baús uma relíquia, raios um poder, caveiras uma maldição. Qualquer par: ouro de volta.
- **Alimentá-la com sangue (perde 6 de vida)**: Ela também paga em sangue. Três iguais: cura, uma relíquia, um poder ou uma maldição. Qualquer par: seus 6 de vida de volta.
- **Desligá-la da tomada**: Não há tomada. Ela fica emburrada enquanto você vai embora.

## 24. Lista de inimigos

| Inimigo | Vida | Velocidade | Armadura | Vazamento | Voa | Onde | Descrição |
|---|---|---|---|---|---|---|---|
| Goblin Raso | 30 | 1,15 | 0 | 1 |  | O Bosque Verde, A Cova, A Marca Gélida | Infantaria básica. |
| Lobo Corredor | 20 | 2,1 | 0 | 1 |  | O Bosque Verde, O Velho Cemitério, A Marca Gélida, Os Ermos de Cinza | Muito rápido. Resiste a lentidão. |
| Orc Brutamontes | 110 | 0,75 | 4 | 3 |  | O Bosque Verde | Lento e blindado. Fraco contra lentidão. |
| Xamã Goblin | 50 | 1 | 0 | 1 |  | O Bosque Verde, O Velho Cemitério | Cura inimigos próximos de tempos em tempos. |
| Morcego da Caverna | 26 | 1,4 | 0 | 1 | sim | O Bosque Verde, O Velho Cemitério, A Marca Gélida, As Ruínas Submersas | Voador: ignora o caminho. Só algumas torres o acertam. |
| Escudeiro | 60 | 0,95 | 2 | 2 |  | O Bosque Verde, O Velho Cemitério, A Marca Gélida, As Ruínas Submersas, A Fundição, A Catedral | O escudo regenerativo absorve dano. |
| Aranhinha | 10 | 1,8 | 0 | 1 |  | A Cova, As Ruínas Submersas | Minúscula e rápida. |
| Mãe da Ninhada | 130 | 0,8 | 0 | 3 |  | O Bosque Verde, A Cova, Os Ermos de Cinza | Explode em aranhinhas ao morrer. |
| Boneca Russa | 190 | 0,7 | 4 | 4 |  | A Marca Gélida, Os Ermos de Cinza, A Fundição, O Parque de Diversões, A Catedral, O Coração | Duas bonecas dentro, e mais duas em cada uma. Cada camada é menor e mais rápida. A preferida da vovó. |
| Boneca do Meio | 75 | 1,05 | 2 | 2 |  | O Bosque Verde, A Cova, As Ruínas Submersas, O Brejo | Duas bonequinhas chacoalham dentro e saem correndo quando ela racha. |
| Menor Boneca | 26 | 1,75 | 0 | 1 |  |  | Nada dentro. Ela conferiu, e está correndo desde então. |
| Carroça de Guerra | 240 | 0,75 | 6 | 5 |  | A Marca Gélida, Os Ermos de Cinza, A Fundição, O Parque de Diversões, O Fosso | Três recrutas e dois lobos dentro. Abaixo de metade da vida os cavalos disparam: 70% mais rápida. Sem cinto. |
| Caixão Ambulante | 150 | 0,65 | 5 | 4 |  | O Velho Cemitério, Os Ermos de Cinza, A Catedral, O Coração | Um zumbi e dois esqueletos saem quando ele quebra. Se morrer queimando, só sai cinza. Ninguém pagou pelas alças. |
| Sapo Inchado | 190 | 0,75 | 0 | 4 |  | As Ruínas Submersas, O Brejo, O Abismo | Estoura e cospe três homens-peixe inteiros 2,5 casas adiante. Eles estão bem. Já se acostumaram. |
| Golem Colmeia | 280 | 0,6 | 4 | 4 |  | A Fundição, A Catedral, A Torre Celeste | Duas mariposas saem a cada quarto da vida que ele perde. Traga algo que olhe para cima. |
| Ventre do Vazio | 260 | 0,75 | 0 | 4 |  | O Abismo, O Coração | Uma cria do vazio dentro, e mais uma a cada 5 segundos, até 5. Mate cedo ou conheça a família. |
| Cavaleiro de Entulho | 105 | 0,7 | 0 | 3 |  | O Bosque Verde, O Velho Cemitério, A Marca Gélida, As Ruínas Submersas, Os Ermos de Cinza, A Fundição, A Catedral, O Coração, O Fosso | Flechas, fogo e maldições ricocheteiam nas pedras. Só uma explosão o desmonta. |
| Viúva de Cera | 120 | 0,75 | 0 | 3 |  | A Cova, O Velho Cemitério, A Marca Gélida, O Brejo, A Fundição, O Abismo, A Catedral, O Fosso | Selada em cera desde o funeral. Só fogo atravessa, e ela anda evitando velas. |
| Cavaleiro de Vidro | 75 | 0,75 | 0 | 3 |  | A Cova, A Marca Gélida, Os Ermos de Cinza, O Parque de Diversões, O Abismo, O Coração, A Torre Celeste, A Margem | Só o gelo o racha. Congele-o e qualquer coisa serve, de preferência algo pesado. |
| Santo Oco | 100 | 0,7 | 0 | 3 |  | As Ruínas Submersas, Os Ermos de Cinza, O Parque de Diversões, O Abismo, A Catedral, O Coração, A Torre Celeste, A Margem | Não há ninguém ali dentro para ferir. Dano arcano fere mesmo assim. |
| Ídolo de Ferrugem | 130 | 0,6 | 0 | 3 |  | As Ruínas Submersas, O Brejo, A Fundição, O Coração, A Margem | Duas toneladas de ferro que só temem veneno. Ele come a ferrugem. Ele é quase só ferrugem. |
| Esporinho | 29 | 1,2 | 0 | 1 |  | A Cova, O Brejo | Estoura em esporos que atrasam torres próximas. Adorável até ser inalado. |
| Cogumelo Bomba | 125 | 0,75 | 0 | 3 |  | A Cova | Explode ao morrer e atordoa as torres em volta. Mate-o longe de tudo que você ama. |
| Mariposa Sombria | 24 | 1,25 | 0 | 1 | sim | A Cova | Voadora. Desvia de um terço dos golpes diretos. Prometeram a ela uma lâmpada. |
| Caracol Ressentido | 110 | 0,62 | 3 | 3 |  | A Cova, O Brejo | Sua gosma atrasa torres na beira da estrada até ele morrer. Ferido, se esconde na concha; fogo e veneno entram assim mesmo. |
| Esqueleto | 25 | 1,1 | 0 | 1 |  | O Velho Cemitério, A Catedral | Desmonta e levanta uma vez. Não se morrer em chamas. |
| Zumbi | 95 | 0,7 | 0 | 3 |  | O Velho Cemitério | Lento. Quando a carne desiste, o esqueleto segue sozinho. |
| Carniçal | 62 | 1,2 | 0 | 2 |  | O Velho Cemitério, A Catedral | Cura-se e dispara sempre que algo morre ao seu lado. O bufê é por sua conta. |
| Banshee | 34 | 1 | 0 | 1 | sim | O Velho Cemitério | Voadora. Seu lamento atrasa todas as torres em volta. Desafinada há 300 anos. |
| Yeti | 170 | 1 | 3 | 3 |  | A Marca Gélida | Resistente e regenera vida. |
| Aparição | 85 | 1,25 | 0 | 2 |  | A Marca Gélida, As Ruínas Submersas, Os Ermos de Cinza, O Abismo | Resiste a dano físico e salta para a frente. |
| Draco Gélido | 100 | 1,15 | 0 | 2 | sim | A Marca Gélida | Voador. Resiste a gelo. |
| Golem de Gelo | 260 | 0,6 | 8 | 4 |  | A Marca Gélida | Muito blindado. Fraco contra fogo, resiste a gelo. |
| Homem-Peixe | 72 | 1,3 | 0 | 1 |  | As Ruínas Submersas | Embolsa 10 de mana se chegar na base. Cheira como o resto do dia dele. |
| Caranguejo Cavaleiro | 165 | 0,85 | 4 | 3 |  | As Ruínas Submersas | Suas garras bloqueiam 65% dos golpes pela frente. Ponha torres por onde ele já passou. |
| Sereia | 125 | 0,95 | 0 | 2 |  | As Ruínas Submersas | Seu canto deixa aliados 30% mais rápidos e limpa queimaduras, lentidão e veneno. Atire primeiro na solista. |
| Água-Viva Aérea | 92 | 0,95 | 0 | 2 | sim | As Ruínas Submersas | Voadora. Torres que a acertam podem levar choque: poucos golpes fortes valem mais que muitos fracos. |
| Diabrete de Fogo | 60 | 1,9 | 0 | 1 |  | Os Ermos de Cinza, A Fundição, O Parque de Diversões | Rápido e quase imune a fogo. |
| Brutamontes de Magma | 400 | 0,62 | 12 | 4 |  | Os Ermos de Cinza, O Fosso | Armadura enorme, se regenera. Fraco contra gelo. |
| Bruxo das Cinzas | 160 | 0,95 | 0 | 2 |  | Os Ermos de Cinza, A Fundição, O Abismo | Convoca diabretes e se protege com escudo. |
| Fênix | 160 | 1 | 0 | 2 | sim | Os Ermos de Cinza | Voadora. Renasce uma vez com 50% da vida. |
| Engrenado | 62 | 1,35 | 3 | 1 |  | A Fundição, O Parque de Diversões | Dá corda em si mesmo: acelera sem parar até ser atrasado ou congelado. Sem garantia. |
| Tanque a Vapor | 330 | 0,62 | 10 | 4 |  | A Fundição | Os 14 primeiros golpes só arrancam placas, por mais fortes que sejam. Mande antes tiros fracos e rápidos. |
| Drone de Reparo | 115 | 1,1 | 2 | 2 | sim | A Fundição | Voador. Protege tudo que está abaixo. É sindicalizado, então nunca para. |
| Sabotador | 135 | 1,2 | 0 | 2 |  | A Fundição | Joga uma chave inglesa na torre mais próxima a cada poucos segundos e rouba 15 de mana se passar. |
| Cria do Vazio | 95 | 1,2 | 0 | 1 |  | O Abismo, O Coração | Divide-se em dois ao morrer, e cada metade se divide de novo. Por favor, não faça a conta. |
| Olho Vidrado | 190 | 0,95 | 0 | 2 | sim | O Abismo, O Coração | Voador. Atordoa a torre mais próxima só de olhar. Vai ganhar o jogo do sério. |
| Tentáculo | 340 | 0,8 | 0 | 4 |  | O Abismo | Mergulha no chão, onde nada o acerta. Ninguém perguntou a que ele está preso. |
| Sombra | 165 | 1,4 | 0 | 2 |  | O Abismo, O Coração | Some: dano físico mal a toca metade do tempo. A sua sombra, só que motivada. |
| Fanático | 120 | 1,3 | 0 | 1 |  | A Catedral, A Torre Celeste | Sua morte cura e apressa todos em volta. Ele estava ansioso por isso. |
| Acólita | 175 | 0,95 | 0 | 2 |  | A Catedral | Reza um escudo sobre todos por perto, nunca sobre si. Mire de acordo. |
| Gárgula | 220 | 1 | 5 | 2 | sim | A Catedral, A Torre Celeste | Voadora. Ferida, vira pedra e fica ali pairando, desafiando a física. Fogo e veneno a ignoram. |
| Paladino Caído | 400 | 0,7 | 10 | 4 |  | A Catedral, A Torre Celeste | O escudo bloqueia metade dos golpes pela frente; aliados em volta ganham 5 de armadura. Caiu, levantou, mandou a conta. |
| Pesadelo | 150 | 1,2 | 0 | 2 |  | O Coração, A Margem | Mais rápido a cada segundo até ser atrasado, e ainda pula trechos. Você já ia acordar mesmo. |
| Chorona | 260 | 0,9 | 0 | 2 |  | O Coração | Suas lágrimas curam todos e lavam lentidão, queimaduras e veneno. Não é sobre você. É um pouco sobre você. |
| Coágulo | 480 | 0,7 | 0 | 4 |  | O Coração, A Margem | Nenhum golpe tira mais de 8% da vida dele. Use muitos golpes fracos; ninguém nunca matou um coágulo com um espirro. |
| Parasita | 125 | 1,3 | 0 | 1 | sim | O Coração | Voador. Suga sua mana perto de uma torre e leva mais 15 se chegar em casa. |
| Sanguessuga | 95 | 0,9 | 0 | 2 |  | O Brejo | Torres que a acertam diretamente atacam 30% mais devagar por um tempo, e ela bebe um pouco. Dano em área e dano contínuo não levam mordida. Não é médica. |
| Sapo do Brejo | 80 | 1 | 0 | 2 |  | O Brejo | Se agacha e salta duas casas à frente. Lento ou congelado, só se esparrama. Ribbit, dentro da lei. |
| Pernilongo | 34 | 1,6 | 0 | 1 | sim | O Brejo | Voador. Um quarto dos golpes diretos erra, e ele leva 5 de mana se chegar na base. Você vai ouvi-lo dormindo. |
| Espreitador do Brejo | 230 | 0,65 | 3 | 4 |  | O Brejo | Mergulha na lama de vez em quando (lá só dano contínuo o alcança) e deixa um lodo que deixa as torres por perto mais lentas. O cheiro combina com a cara. |
| Palhaço | 140 | 1 | 0 | 2 |  | O Parque de Diversões | Faz malabares: arremessa o aliado terrestre mais próximo duas casas à frente, onde ele cai tonto. Mate o palhaço primeiro; é o que ele ia querer. |
| Balão | 120 | 0,85 | 0 | 2 | sim | O Parque de Diversões | Voador. Estoura em três balõezinhos. O aniversário de alguém foi arruinado. |
| Balãozinho | 28 | 1,35 | 0 | 1 | sim |  | Voador. O que sobrou de um balão: pequeno, rápido e cheio de ressentimento. |
| Homem Forte | 380 | 0,6 | 6 | 4 |  | O Parque de Diversões | Os 6 primeiros golpes só derrubam as medalhas dele, por maiores que sejam. Traga tiro rápido. Ele treina, mano. |
| Mímico | 150 | 1,1 | 0 | 2 |  | O Parque de Diversões | Some de tempos em tempos (golpes físicos quase atravessam; magia não) e com metade da vida vira dois mímicos. Não diz nada. Com convicção. |
| Anjo | 230 | 1 | 0 | 2 | sim | A Torre Celeste | Voador. O escudo fica virado para o castelo: golpes pela frente perdem 60%. Construa atrás dele. Auréola vendida separadamente. |
| Corista | 200 | 0,85 | 0 | 2 |  | A Torre Celeste, A Margem | Canta e cura todos ao redor, mais alto a cada corista por perto. Veneno estraga as notas agudas. |
| Querubim | 110 | 1,2 | 0 | 1 | sim | A Torre Celeste | Voador. Gorducho, rápido, e envolve aliados próximos numa luz que absorve dano. Não aperte as bochechas. |
| Virtude | 520 | 0,65 | 8 | 4 |  | A Torre Celeste | Pesada, santa e com escudo sempre que você para de bater. Levanta mais uma vez com 40% quando cai. |
| Diabrete Batedor | 140 | 1,4 | 0 | 1 |  | O Fosso | Agarra o aliado mais ferido por perto e corre com ele duas casas à frente, fora de vista por um instante. Suas torres perdem o alvo; ele fica com o troco. |
| Diabo Acorrentado | 300 | 0,8 | 5 | 3 |  | O Fosso, A Margem | Golpes diretos são divididos com todos os diabos acorrentados por perto. Dano em área acerta todos por inteiro. Vêm em kits. |
| Cão Infernal | 220 | 1,15 | 0 | 2 |  | O Fosso | Mais rápido a cada segundo até ser desacelerado, e come os caídos para se curar e disparar. Fogo é comida caseira. |
| Morcego de Brasa | 150 | 1,15 | 0 | 2 | sim | O Fosso | Voador. Explode ao morrer e atordoa as torres ao redor. Derrube-o longe de casa. |
| Borrão de Tinta | 260 | 0,9 | 0 | 2 |  | A Margem | Se divide em dois borrões menores quando morre, duas vezes, e respinga nas torres ao redor, deixando-as lentas. Borre com moderação. |
| Riscado | 340 | 0,85 | 0 | 3 |  | A Margem | Riscado, fica 2 segundos na página e volta com 60%, a menos que a última palavra tenha sido arcana ou um crítico. Editores odeiam este truque. |
| Nota de Rodapé | 120 | 1,2 | 0 | 1 |  | A Margem | Sofre 75% menos dano enquanto fica perto de algo de outro tipo. Leia depois do texto principal. Todo mundo lê. |
| Parágrafo | 600 | 0,55 | 6 | 5 |  | A Margem | Um paredão de texto. Carrega três notas de rodapé e as solta quando finalmente acaba. |
| Errata | 200 | 1,2 | 0 | 2 | sim | A Margem | Voador. Uma correção que não para quieta: pula para a frente e, de vez em quando, só um tipo de dano passa. |
| O Porteiro | 520 | 0,5 | 9 | 6 |  |  | Raro. Carrega metade de uma chave e não vai entregá-la. Blindado, com escudo, sem pressa nenhuma. |

## 25. Lista de chefes

| Chefe | Vida | Armadura | Área | Pode virar | Descrição |
|---|---|---|---|---|---|
| Senhor da Guerra Orc | 1469 | 6 | O Bosque Verde | Fantasma do Senhor da Guerra (30%) | Convoca goblins, chama brutamontes com 66% e 33% de vida e corre quando começa a perder. Nunca venceu uma discussão em silêncio. |
| Fantasma do Senhor da Guerra | 576 | 0 | forma de outro chefe |  | Com raiva demais para ficar morto. Salta para a frente, e dano físico o atravessa enquanto some. Use magia, fogo ou veneno. |
| Rei Cogumelo | 1714 | 3 | A Cova | Flor Podre (30%) | Torres perto dele engasgam com esporos. Solta cogumelos bomba com 66% e 33% de vida. Governa por decomposição. |
| Flor Podre | 576 | 0 | forma de outro chefe |  | O que brotou do rei. Mal se mexe, mas se regenera se não for envenenada, e cria mariposas. Cheira a vitória mal armazenada. |
| Coveiro | 1714 | 4 | O Velho Cemitério | Colosso de Ossos (30%) | Ergue como esqueletos tudo que você mata e joga pás nas torres. Recebe por cabeça. |
| Colosso de Ossos | 448 | 5 | forma de outro chefe |  | O cemitério inteiro em um só casaco. Os 20 primeiros golpes só arrancam placas, então bata muito. Desmonta e volta uma vez, a não ser em chamas. |
| Serpe do Gelo | 1045 | 0 | A Marca Gélida | Serpe Lich (30%) | Voadora. Congela torres com seu sopro e chama dracos com metade da vida. Mãos frias, o resto mais frio ainda. |
| Serpe Lich | 445 | 5 | forma de outro chefe |  | Sem asas, com o mesmo rancor. Agora anda, ergue os mortos e os protege. Fraca contra fogo. |
| Rainha Afogada | 1661 | 3 | As Ruínas Submersas | Kraken (35%) | Suas marés empurram os lacaios e suas guardas cantam com 66% e 33% de vida. Nunca perdoou o mar. Mudou-se para lá mesmo assim. |
| Kraken | 489 | 0 | forma de outro chefe |  | Segura duas torres por vez e mergulha sob a estrada. A rainha era só o chapéu dele. |
| Colosso de Cinzas | 4210 | 14 | Os Ermos de Cinza | Núcleo do Colosso (55%) | Silencia torres com pisadas, convoca diabretes e chama um brutamontes de magma a cada quarto da vida. Anda como quem vai cobrar aluguel. |
| Núcleo do Colosso | 1104 | 0 | forma de outro chefe | Deus das Cinzas (30%) | O coração escapou. Sem armadura, e corre cada vez mais rápido até ser atrasado ou congelado. |
| Deus das Cinzas | 987 | 0 | forma de outro chefe |  | Voador. Chama fênix e renasce uma vez. Alguém rezou para a fornalha e ela escutou. |
| Titã da Forja | 3775 | 12 | A Fundição | Motor do Titã (55%) | 40 placas para arrancar antes de qualquer coisa doer. Monta engrenados enquanto anda e tanques a vapor a cada terço da vida. |
| Motor do Titã | 947 | 4 | forma de outro chefe | Deus das Cinzas (30%) | A parte que realmente trabalhava. Superaquece torres em volta e refaz o escudo quando é deixado em paz. |
| Bocarra do Abismo | 8370 | 8 | O Abismo | Bocarra Liberta (70%) | Cria crias do vazio e as come para se curar. Mate os petiscos e ela passa fome. |
| Bocarra Liberta | 2250 | 0 | forma de outro chefe | Rei do Vazio (35%) | Virou-se do avesso. Cava, divide-se em dois com metade da vida e, de algum jeito, ainda está com fome. |
| Rei do Vazio | 2187 | 0 | forma de outro chefe |  | Acostuma-se com o que mais o fere, então varie o dano. Bebe a mana de torres próximas. Usa a coroa com ironia. |
| Arcebispo | 5400 | 6 | A Catedral | Serafim (70%) | Sofre 55% menos dano enquanto algum servo está perto. Às vezes se abençoa: por 3 segundos só um tipo de dano o fere. |
| Serafim | 1863 | 0 | forma de outro chefe | Rei do Vazio (35%) | Voador. Fica protegido sempre que você para de acertá-lo, e castiga duas torres de uma vez. Seis asas, nenhuma piedade, péssima baliza. |
| Coração do Pavor | 25090 | 6 | O Coração | Gêmeo do Pavor (100%) | Sua batida empurra tudo para a frente e seu sangue coagula. Bate por você. Contra você, na maioria das vezes. |
| Gêmeo do Pavor | 6510 | 0 | forma de outro chefe | Pavor, de Verdade (50%) | Divide-se em dois com 70% da vida. Só o mais velho conta, e nenhum dos dois vai dizer quem é. |
| Pavor, de Verdade | 6075 | 0 | forma de outro chefe | O Autor (12%) | Voador. Aprende a resistir ao que mais o fere e encara duas torres por vez. Os outros eram ensaio. |
| O Autor | 6946 | 0 | forma de outro chefe | O Leitor (100%) | Escreve novos inimigos na história, risca torres e apaga seus efeitos. Ia deixar você vencer no próximo rascunho. |
| Bruxa do Brejo | 1500 | 2 | O Brejo | A Bocarra do Brejo (60%) | Deixa um lodo que deixa as torres lentas, manda sanguessugas na frente e afunda no brejo. Com metade da vida, vêm os sapos. Ela diz que o brejo fica lindo nesta época do ano. |
| A Bocarra do Brejo | 520 | 0 | forma de outro chefe |  | O próprio brejo, com boca. Salta para a frente (deixe-o lento e ele se esparrama), engole os próprios lacaios para se curar e deixa lentas as torres que o acertam. Mate-o de fome. |
| Mestre de Cerimônias | 3800 | 4 | O Parque de Diversões | A Lona (75%) | Arremessa os artistas para a frente, não para de chamar números novos e apressa todo mundo. Senhoras, senhores, e você. |
| Sr. Mordisco | 3600 | 2 | O Parque de Diversões |  | Ninguém ganhou, ninguém quis. Corre mais rápido quanto mais tempo nada frear sua roda, enche as bochechas com a mana de cada torre por onde rola, e a bola dele se refaz se você deixar ele respirar. |
| A Lona | 1150 | 8 | forma de outro chefe | O Sorriso (40%) | A tenda levantou e saiu andando. Solta palhaços a cada quinto da vida que perde e ignora golpes pela frente. O show tem que continuar. E não vai parar. |
| O Sorriso | 1000 | 0 | forma de outro chefe |  | Voador. Um terço dos seus tiros erra, ele pula para a frente e solta uma cópia quando ferido. Ninguém lembra de tê-lo contratado. |
| Arconte | 16200 | 8 | A Torre Celeste | Ofanim (100%) | Primeiro da Hoste. O escudo fica virado para o castelo, protege a comitiva e mantém anjos de plantão. Contorne-o. |
| Ofanim | 7500 | 0 | forma de outro chefe | O Esplendor (100%) | Voador. Uma roda de asas e olhos: encara três torres de uma vez e reacende o escudo sempre que você para. Não faça contato visual. Com nenhum deles. |
| O Esplendor | 9000 | 0 | forma de outro chefe |  | Voador. A luz no topo da escada. Abençoa a si mesmo para que só um tipo de dano machuque, se esconde atrás da hoste e cega as torres ao redor. O céu existe; só não está do seu lado. |
| O Carcereiro | 13500 | 10 | O Fosso | Boca do Inferno (100%) | Guardião das correntes. Se esconde atrás dos diabos, empresta armadura a eles e acorrenta duas torres com um olhar. As chaves não estão com ele. |
| Boca do Inferno | 6800 | 6 | forma de outro chefe | O Adversário (100%) | Um portão com dentes. Cospe os condenados, engole de volta para se curar e cala as torres com um rugido. Não alimente. |
| O Adversário | 8000 | 0 | forma de outro chefe |  | Aquele que está embaixo de tudo. Aprende o que o machuca, se divide em dois com metade da vida, deixa as torres próximas lerdas e tira os feridos da sua mira. Ele estava esperando você. Ele sempre está esperando você. |
| O Primeiro Rascunho | 41400 | 6 | A Margem | O Autor (100%) | Tudo o que foi cortado. Reescreve inimigos rejeitados, deixa lentas as torres ao redor, e a cada quarto da vida acrescenta mais um parágrafo. |
| O Leitor | 15500 | 0 | forma de outro chefe |  | Virou cada página para chegar aqui. Aprende o que o machuca, encara torres, de vez em quando só deixa passar um tipo de dano e volta às suas partes favoritas. Esteve te observando o tempo todo. |

O presságio *Bis Amaldiçoado* e as dificuldades altas aumentam as chances de transformação.

## 26. Afixos de elite

| Afixo | Efeito |
|---|---|
| Blindado | +6 de armadura, +20% de vida. |
| Veloz | +35% de velocidade. |
| Regenerativo | Regenera 3% da vida por segundo. |
| Escudado | Escudo regenerativo de 50% da vida. |
| Colosso | Imune a congelamento, resiste a lentidão, +30% de vida. |
| Divisor | Explode em aranhinhas ao morrer. |
| Saltador | Teleporta para a frente a cada poucos segundos. |
| Rancoroso | Explode ao morrer, atordoando torres próximas. |
| Ladrão | Drena mana perto das torres; rouba mais 20 se passar. |
| Comandante | Aliados próximos andam 35% mais rápido. |
| Imortal | Levanta uma vez com 40% de vida, a não ser que morra em chamas. |
| Encouraçado | Os 10 primeiros golpes só arrancam placas. |
| Adaptável | Aprende a resistir ao tipo de dano que mais o fere. |
| Evanescente | Some de tempos em tempos e não pode ser alvo. |
| Volúvel | De tempos em tempos só um tipo de dano o fere, por 2,5 segundos. |

## 27. Santuário (melhorias permanentes)

| Melhoria | Grupo | Efeito | Custo por nível |
|---|---|---|---|
| Muralhas Fortificadas | Defesa | +5 de vida máxima por nível. | 20 / 40 / 70 / 110 |
| Herbalista | Defesa | Fogueiras curam +10% a mais por nível. | 20 / 45 / 80 |
| Sopa Quente | Defesa | Cura 1 PV após cada batalha vencida, por nível. | 40 / 85 / 140 |
| Baú de Guerra | Economia | +35 de ouro inicial por nível. | 15 / 35 / 60 / 95 |
| Pechincha Agressiva | Economia | Preços da loja 6% menores por nível. | 30 / 65 / 110 |
| Caçador de Recompensas | Economia | Batalhas dão 5% mais ouro por nível. | 45 / 100 |
| Poço de Mana | Batalha | +20 de mana inicial em toda batalha por nível. | 25 / 50 / 90 |
| Ginástica de Mago | Batalha | Poderes recarregam 7% mais rápido por nível. | 30 / 60 / 100 |
| Rascunhos Antigos | Batalha | Comece com 1 projeto aleatório melhorado, por nível. | 90 / 180 |
| Fortuna | Sorte | +5% de chance de torres raras nas escolhas por nível. | 30 / 60 / 100 |
| Erudito | Sorte | Escolhas de torre oferecem 1 opção extra. | 100 |
| Herança | Sorte | Comece cada partida com uma relíquia comum aleatória. | 70 |
| Pensando Bem | Sorte | +1 troca na invocação por nível. | 20 / 45 / 80 |
| Tatuagem de Trevo | Sorte | +0,5 de sorte por nível. | 40 / 80 / 140 |
| Dados Marcados | Sorte | Apostas em eventos são 5% mais favoráveis, por nível. | 35 / 75 / 120 |

## 28. Maestria e visuais de torre

Usar o mesmo tipo de torre dá **XP de maestria** para ele (por onda sobrevivida, dano causado, abates e formas finais). Os níveis pedem 260, 650, 1050, 1500, 2000, 2700, 3500, 4300, 5200 de XP. Os níveis abrem **visuais novos** para a torre: duas versões redesenhadas e uma dourada. Escolha o visual na Coleção, na página da torre.

## 29. Conquistas

As secretas aparecem com a dica primeiro; a explicação completa fica escondida (clique para abrir).

### Progresso

| Conquista | Como conseguir | Desbloqueia | Essência |
|---|---|---|---|
| Primeiro Sangue | Vença sua primeira batalha. | Boneco de Treino Chamado Gary | 5 |
| Saindo do Mato | Vença o chefe do ato 1. | O Velho Cemitério | 10 |
| Meio Caminho para Lugar Nenhum | Vença o chefe do ato 2. | Isolde | 10 |
| Pés Molhados | Vença o chefe do ato 2 quatro vezes. | As Ruínas Submersas | 15 |
| Sobem os Créditos | Vença uma partida. Era o jogo inteiro, com certeza. | A Fundição | 25 |
| O Buraco É Mais Embaixo | Vença uma jornada. O chão cede: o ato 4 está aberto. | act4 | 30 |
| Olha Quem Piscou | Vença o chefe do ato 4. | A Catedral, Bram | 30 |
| Na Encruzilhada | Vença o chefe do ato 4 três vezes. Abaixo dele, a estrada se divide. | encruzilhada | 50 |
| Acima da Torre Celeste | Suba a Subida e vença o chefe dela. | Ash | 90 |
| Debaixo do Fosso | Pegue a Descida e vença o chefe dela. | Tilda, Ovo de Dragão | 90 |
| Nos Dois Sentidos | Alcance os finais da Subida e da Descida. Uma terceira porta começa a sangrar. | bleeding_door | 60 |
| O Coração que Sangra | Atravesse a Porta que Sangra e escute o Coração até o fim. Agora dá para achar metades de chave. | key_halves, Vex | 120 |
| A Versão Final | Abra a Margem e termine a história. | Ash | 300 |
| Tinta de Completista | Alcance os quatro finais. |  | 200 |
| Dando Corda | Vença o chefe do ato 3 cinco vezes. | Tilda | 30 |
| Fim (Rascunho) | Vença o chefe do ato 5. | Lanche Proibido | 75 |
| Está Virando Vício | Vença 10 partidas. | Caixa Que Pode Conter um Gato | 60 |
| Mandem Ajuda | Vença 30 partidas. Vá tomar um ar. A gente segura o portão. |  | 150 |
| O de Sempre, Por Favor | Comece 12 partidas. | Pote de Gorjetas | 15 |
| Controle de Pragas | Derrote 6.000 inimigos no total. | Meia Eletrizada | 15 |
| Evento de Extinção | Derrote 75.000 inimigos no total. |  | 100 |
| Turismo Local | Vença os chefes do Bosque Verde, da Cova e do Velho Cemitério. | Frasco da Peste | 20 |
| Viajante Frequente | Vença o chefe de cada região que existe. |  | 120 |
| Curiosidade | Entre em 25 eventos inesperados. | Maldição Discriminada | 15 |
| Tempo Ruim | Vença 6 atos sob um presságio maldito. | Horóscopo Errado | 20 |
| Reforma da Casa | Construa 2.000 torres no total. |  | 30 |

### Chefes

| Conquista | Como conseguir | Desbloqueia | Essência |
|---|---|---|---|
| Coro Dispensado | Derrote o Arconte no topo da Torre Celeste. |  | 40 |
| Fuga da Prisão | Derrote o Carcereiro no fundo do Fosso. |  | 40 |
| Caneta Vermelha | Derrote o Primeiro Rascunho na Margem. |  | 60 |
| Brilhante Demais para Olhar | Derrote a Radiância. |  | 60 |
| O Que É do Diabo | Derrote o Adversário. |  | 60 |
| Reviravolta | Veja um chefe se recusar a continuar morto. | Bonequinho de Você | 15 |
| Bonecas Russas | Vença um chefe que muda de forma duas vezes em uma batalha. | Coração Seminovo | 40 |
| Nem um Arranhão | Vença duas batalhas de chefe sem deixar ninguém passar na mesma partida. | Guilhotina | 20 |
| Recepção Fria | Mate um chefe com 4 torres de controle de pé, 2 delas de gelo. | Morteiro Criogênico | 25 |
| Menos É Mórgue | Vença uma batalha de chefe sem nunca ter mais de 5 torres de pé. |  | 40 |
| Lula à Dorê | Mate o Kraken. |  | 20 |
| Vazio em Forma de Deus | Mate o Deus das Cinzas. |  | 40 |
| Mudança de Regime | Mate o Rei do Vazio. | Poço Gravitacional | 50 |
| Gerência Intermediária | Mate 100 chefes no total. |  | 60 |

### Heróis

| Conquista | Como conseguir | Desbloqueia | Essência |
|---|---|---|---|
| Companhia Variada | Vença jornadas com três heróis diferentes. | Vex | 30 |
| Sino Rachado | Vença uma jornada com Bram. | Bram | 40 |
| Requer Montagem | Tenha 12 torres de pé ao mesmo tempo. | Cog | 10 |
| Segunda Opinião | Cause 40.000 de dano de veneno no total. | Morrow | 10 |
| Só Mais Uma Carta | Troque 15 cartas da invocação no total. | Jack | 10 |
| Ele Estava Olhando | Perca 5 partidas. | Mortis | 10 |
| Entre os Olhos | Acerte 2.500 golpes críticos no total. | Sylva | 10 |
| Bolsos Pesados | Tenha 650 de ouro de uma vez. | Midas | 10 |
| Agitação Vigorosa de Dedos | Use 150 poderes no total. | Nyx | 10 |
| Portão Fechado | Vença uma partida com Rowan, o Último Guardião. | Concha Emprestada | 25 |
| Calorosas Saudações | Vença uma partida com Pyra, a Bruxa das Brasas. | Velinha de Aniversário Solitária | 25 |
| Gelo no Trato | Vença uma partida com Isolde, a Viúva do Inverno. | Picador de Gelo Sem Sentimentos | 25 |
| Dentro da Tolerância | Vença uma partida com Cog, o Inventor. | Aluguel de Cripta | 25 |
| O Paciente Sobreviveu | Vença uma partida com Morrow, o Doutor da Peste. | Mofo Amigável | 25 |
| A Casa Sempre Perde | Vença uma partida com Jack, o Trapaceiro. | Dados Viciados | 25 |
| Só Por Cima do Meu Cadáver | Vença uma partida com Mortis, o Guardião das Covas. | Ceifar | 25 |
| Tiro no Escuro | Vença uma partida com Sylva, a Caçadora. | Dente de Tubarão | 25 |
| Valeu Cada Centavo | Vença uma partida com Midas, o Rei Dourado. | Seguro de Vida (Letras Miúdas) | 25 |
| Nulo e sem Efeito | Vença uma partida com Nyx, a Bruxa do Vazio. | Buraco Negro | 25 |
| Problemas de Confiança | Vença como Rowan com no máximo 7 projetos. | Rowan | 30 |
| Inalação de Fumaça | Vença com Pyra tendo 10 PV ou menos. | Pyra | 30 |
| Vidro Quebrado | Vença com Isolde após estilhaçar 80 inimigos na partida. | Isolde | 30 |
| Produção em Massa | Vença como Cog depois de construir 130 torres na jornada. | C.O.G. | 30 |
| Autoisolamento | Vença com Morrow sem pisar em uma loja. | Morrow | 30 |
| As Cartas na Mão | Vença com Jack sem trocar nenhuma carta. | Jack | 30 |
| Porta Giratória | Vença com Mortis após deixar 40 inimigos passarem na partida. | Mortis | 30 |
| De Olhos Fechados | Vença com Sylva após acertar 2.000 golpes críticos na partida. | Sylva | 30 |
| Economia Patológica | Vença com Midas sem gastar ouro em lojas. | Midas | 30 |
| Mãos nos Bolsos | Vença com Nyx sem usar nenhum poder. | Nyx | 30 |
| Sem Testemunhas | Vença uma partida com Rowan, o Perjuro. | Manifesto Minimalista | 45 |
| Queimada Controlada | Vença uma partida com Pyra, Já em Chamas. | Pequeno Sol Zangado | 45 |
| Faxina de Primavera | Vença uma partida com Isolde, o Degelo. | Dedo Congelado | 60 |
| Não Computa | Vença uma partida com C.O.G., Versão 9.0. | Canhão de Confete | 45 |
| Imunidade de Rebanho | Vença uma partida com Morrow, Paciente Zero. | Dentadura Completa | 45 |
| Leiam e Chorem | Vença uma partida com Jack, Tudo ou Nada. | Desejo | 45 |
| Hoje Também Não | Vença uma partida com Mortis, o Desenterrado. | Posto do Ceifador | 45 |
| Sorte Cega | Vença uma partida com Sylva, a Arqueira Cega. | A Última Risada | 45 |
| Nome Limpo | Vença uma partida com Midas, o Penhorado. | Livro-Caixa Que Morde | 45 |
| Eclipse Total | Vença uma partida com Nyx, o Eclipse. | Painel Lunar | 45 |
| Elenco de Peso | Vença com 6 heróis diferentes. | O Roteiro do Substituto | 60 |
| Todo Mundo Vive | Vença com todos os 20 heróis. Ponha isso na sua lápide. |  | 500 |
| Queridinho do Professor | Leve um herói à maestria completa. |  | 60 |

### Torres

| Conquista | Como conseguir | Desbloqueia | Essência |
|---|---|---|---|
| Dedo Verde | Mate um chefe com 6 torres da natureza de pé. | Árvore do Mundo | 40 |
| Jogo do Sério | Mate um chefe com 3 torres do vazio de pé. | O Olho | 50 |
| Dieta Balanceada | Cause 4.000 de dano de cada tipo em uma partida. | Adesivo de Arco-Íris | 20 |
| Incêndio, Tecnicamente | Cause 60.000 de dano de fogo em uma partida. | Núcleo do Inferno | 25 |
| Ação Industrial | Mate um chefe com 6 torres tecnológicas de pé. | Canhão Elétrico | 25 |
| Liquida Tudo | Venda 8 torres em uma batalha e vença mesmo assim. | Ordem de Despejo | 20 |
| Marque Minhas Palavras | Tenha 5 projetos no Mk III. | Códice do Sábio | 25 |
| Configuração de Fábrica | Vença uma partida sem nenhum projeto melhorado. | A Caneta Vermelha do Autor | 75 |
| Idade da Pedra | Vença uma partida causando só dano físico. |  | 75 |
| Velha Confiável | Derrote 2.500 inimigos com Torres de Flechas no total. | Fio de Cobre Mastigado | 20 |
| Setecentos e Setenta e Sete | Acerte 777 golpes críticos no total. | Gato Preto | 20 |
| Abridor de Latas | Derrote 50 Portadores de Escudo no total. | Gêiser Ácido | 20 |
| Horizonte Lotado | Tenha 8 torres de pé ao mesmo tempo. | Santuário do Espelho | 20 |
| Ladrão de Túmulos | Vença o chefe do Velho Cemitério. | Totem Necro | 25 |
| Turno da Noite | Vença 25 batalhas sem deixar ninguém passar. | Altar da Lua | 30 |
| Muitas Cabeças | Vença o chefe do ato 4 duas vezes. | Hidra | 40 |
| Chocadeira | Cause 250,000 de dano de fogo no total, ou desça a Descida até o fim. | Ovo de Dragão | 40 |
| Vale dos Monumentos | Construa 150 torres no total. | Obelisco do Vazio | 20 |

### Poderes

| Conquista | Como conseguir | Desbloqueia | Essência |
|---|---|---|---|
| Desconto para Grupos | Derrote 15 inimigos com um único poder. | Parar o Tempo | 25 |
| Problema Resolvido | Derrote 30 inimigos com um único poder. | Armagedom | 50 |
| Tendinite | Use 1.000 poderes no total. | Queda de Estrelas | 40 |
| Esmagador de Botões | Use 20 poderes em uma batalha. | Rim do Mercado Negro | 20 |

### Relíquias

| Conquista | Como conseguir | Desbloqueia | Essência |
|---|---|---|---|
| Acumulador, Eu? | Tenha 15 relíquias de uma vez. Você pode parar quando quiser. | Espelho Rachado | 20 |
| Combinandinho | Complete um conjunto de relíquias. |  | 40 |
| Semana de Moda | Tenha dois conjuntos de relíquias completos ao mesmo tempo. |  | 80 |
| Reza a Lenda | Tenha 3 coisas lendárias de uma vez. |  | 100 |
| Pacote de Rescisão | Tenha 4 relíquias de chefe de uma vez. | Tambor de Guerra | 40 |
| Veio, Veio! | Receba uma carta épica ou melhor na invocação e vença com ela. |  | 40 |
| Viaje Leve | Vença uma partida com no máximo 4 relíquias. |  | 60 |

### Desafios

| Conquista | Como conseguir | Desbloqueia | Essência |
|---|---|---|---|
| Um Pouco Pior | Vença uma partida no Difícil. Abre a dificuldade Amaldiçoado. | Farol de Guerra | 30 |
| Gosto Adquirido | Vença uma partida no Amaldiçoado. Abre a dificuldade Condenado. | Cofre Amaldiçoado | 60 |
| Condenado Se Fizer | Vença uma partida no Condenado. |  | 150 |
| O Próprio Pavor | Vença 5 partidas no Condenado. Não há nada acima disso. Ainda. |  | 300 |
| Sede de Velocidade | Vença 15 partidas. As batalhas agora podem rodar a 5x de velocidade. |  | 50 |
| Tesouro de Dragão | Tenha 600 de ouro de uma vez. | Cofre Amaldiçoado | 25 |
| Nada a Declarar | Termine dois atos inteiros de uma partida sem deixar ninguém passar. | Corrida do Ouro | 30 |
| O Crime Perfeito | Vença uma partida sem deixar ninguém passar. |  | 200 |
| Visita Indesejada | Vença uma batalha em que um chefe cercou seu castelo. | Manual de Incêndio | 20 |
| Exagero | Cause 2.500 de dano em um único golpe. | Laboratório Alquímico | 25 |
| Evento Geológico | Cause 10.000 de dano em um único golpe. |  | 100 |
| Suspeito | Vença 5 partidas seguidas. | Obelisco do Vazio | 75 |

### Secretas

| Conquista | Como conseguir | Desbloqueia | Essência |
|---|---|---|---|
| Speedrun (Categoria Errada) | *Secreta.* Dica: ??? <details><summary>ver</summary>Perca uma partida antes de vencer uma única batalha.</details> | Terra de Cemitério | 10 |
| Foi Quase | *Secreta.* Dica: ??? <details><summary>ver</summary>Perca para o chefe do ato 3 ou um posterior.</details> |  | 25 |
| Portas Abertas | *Secreta.* Dica: ??? <details><summary>ver</summary>Deixe 15 inimigos passarem em uma batalha e vença mesmo assim.</details> | Pedra da Preocupação | 15 |
| Por um Fio | *Secreta.* Dica: ??? <details><summary>ver</summary>Vença uma partida com exatamente 1 PV restante.</details> |  | 77 |
| Troco Certo | *Secreta.* Dica: ??? <details><summary>ver</summary>Termine uma partida com exatamente 77 de ouro.</details> |  | 77 |
| Nada a Perder | *Secreta.* Dica: ??? <details><summary>ver</summary>Vença com Mortis, o Desenterrado, com 1 PV máximo.</details> |  | 100 |
| Nota do Autor | *Secreta.* Dica: ??? <details><summary>ver</summary>Derrote O Autor. Ele não viu isso chegando, o que é estranho.</details> |  | 250 |
| Barrado na Porta | *Secreta.* Dica: Algumas elites guardam mais que o próprio lanche. <details><summary>ver</summary>Derrote o Porteiro e pegue a metade dele da chave.</details> |  | 40 |
| Inteira de Novo | *Secreta.* Dica: Duas metades fazem um inteiro. Alguém tinha que dizer. <details><summary>ver</summary>Tenha as duas metades da chave ao mesmo tempo.</details> |  | 60 |
| Hoje Não | *Secreta.* Dica: Nem toda porta precisa ser aberta. <details><summary>ver</summary>Vá embora da Encruzilhada.</details> |  | 20 |
| Já Vi de Tudo | *Secreta.* Dica: Cada porta, pelo menos uma vez. Até a desenhada a tinta. <details><summary>ver</summary>Atravesse cada porta pelo menos uma vez.</details> |  | 80 |
| Não Escrito | *Secreta.* Dica: Algumas páginas é melhor não ler. <details><summary>ver</summary>Perca na Margem.</details> |  | 30 |
| Caiu Duas Vezes | *Secreta.* Dica: Um anjo que já caiu uma vez devia tentar de novo, direito. <details><summary>ver</summary>Chegue ao fundo do Fosso com Ash.</details> |  | 50 |
| Cuidado com o Que Deseja | *Secreta.* Dica: ??? <details><summary>ver</summary>Faça 10 desejos.</details> |  | 50 |

## 30. Modo desenvolvedor

Liberado em Configurações → Desenvolvedor com a senha do dono do jogo (o jogo guarda só um hash dela). Abre com **F1** ou com a aba DEV na borda esquerda.

- **Dar:** qualquer torre, relíquia, poder, ouro, PV, mana, Essência; torres dadas podem ser construídas na hora.
- **Batalha:** ver todas as próximas ondas, criar inimigos, mudar a velocidade (fica salva entre batalhas).
- **Inspecionar:** todos os números da torre e do inimigo selecionados e de onde vêm, editar dano/velocidade/alcance e a vida de inimigos, ligar alcances de todas as torres, tirar e repor pedras, registro de dano.
- **Partida, conquistas, laboratório de sorte (RNG lab) e dados:** pular de ato e caminho, ganhar conquistas (as secretas mostram a explicação), rolar recompensas e apostas milhares de vezes e comparar com as chances, recarregar os dados.
- **Perfis:** espaços extras e uma tela para criar um perfil personalizado ou começar do zero.
- **Aparência do painel:** no topo do painel, **Tamanho** (40% a 100%), **Opacidade** (25% a 100%) e **Jogo ativo** (o jogo continua rodando e recebendo cliques fora do painel). Arraste o painel pelo título para mudar de lugar.

