# Setor Zero — guia para agentes de IA

Lê este ficheiro antes de mexer no código: diz onde está cada coisa, como se testa e o que não se pode partir.
Assim não precisas de ler o repositório todo. Mantém-no atualizado quando mudares a estrutura ou as regras.

## Resumo

- Jogo de estratégia em tempo real para Android (minSdk 26, landscape), em **português de Portugal**.
- **Java puro**, sem Gradle e sem bibliotecas. O código em `src/pt/setorzero/core/` **não pode depender do Android**
  (corre também no computador, nos testes, com Java2D). Só `src/pt/setorzero/android/` usa a API do Android.
- Compila com `--release 8`: **não uses** `var`, `List.of`, records, switch com `->`, text blocks, etc. (Lambdas sim.)
- Gráficos, sons e música são **gerados por código** (sem ficheiros de imagem ou áudio).
- Resolução virtual baixa (~270 px de altura) ampliada sem suavizar; letra própria em `PixelFont`.
- Versão: `android:versionName`/`versionCode` em `AndroidManifest.xml` **e** `Game.VERSION` (têm de coincidir; a
  versão é comparada no jogo em rede). Atual: 0.9.0 / versionCode 9.

## Segundo jogo: Dedinho (`dedinho/`)

Jogo para crianças pequenas (3 anos), **independente do Setor Zero**: outra app (`pt.dedinho`, nome "Dedinho"), outro
APK (`build/Dedinho.apk`), outro workflow (`.github/workflows/dedinho.yml`) e Release própria `dedinho-v<versionName>`
criada com `--latest=false`, para o link `releases/latest/download/SetorZero.apk` continuar a ser o do Setor Zero.
O `build.yml` do Setor Zero ignora pushes que só mexem em `dedinho/`.

- Partilha só as interfaces `src/pt/setorzero/core/Gfx.java` e `Store.java` (compiladas também no APK do Dedinho)
  e, nos testes, `test/DesktopGfx.java`. **Mudar a `Gfx` ou a `Store` afeta os dois jogos.** A mesma chave de
  assinatura, em `assinatura/` (alias `setorzero`).
- Mesmas regras de código: Java puro com `--release 8`, sem Gradle nem bibliotecas; `dedinho/src/pt/dedinho/core/`
  sem Android; `dedinho/src/pt/dedinho/android/` com a API do Android. Desenho **com** suavização e à resolução real
  do ecrã (nada de píxeis grandes); medidas em `d.u` = 1% do lado menor do ecrã.
- Ficheiros: `Dedinho.java` (menus e navegação: o ecrã principal só tem as 3 categorias (`icone(c)`; `BRINCAR`,
  `BRINQUEDOS`, `PENSAR`; aro em `aroCategoria()`: branco, azul, dourado); um toque abre a categoria (`categoria`,
  -1 no principal) com os seus `POR_CATEGORIA` = 5 jogos (`iconeJogo(k)`: 3+2 deitado, 2-2-1 ao alto). Os ecrãs
  `1..JOGOS` (15) estão por ordem de categoria: `categoriaDe(ecra) = (ecra - 1) / 5`; jogo novo = nova constante,
  entrada em `atividades`, desenho em `desenhoIcone` e acerto de `POR_CATEGORIA`/testes. Aro do jogo em `aro()`
  (rosa na caderneta). O botão da casa e o `back()` sobem um passo (presente aberto → fecha-o; jogo → categoria;
  categoria → principal; no principal só sai com dois toques em 2 s); **dentro de um jogo a casa só sai com o
  dedo pousado `SAIR` s** (`casaId`/`casaT`, anel em `renderSair()`; levantar antes ou fugir com o dedo fica no
  jogo; um toque só faz som), a pedido do dono, porque a criança carregava sem querer; nas categorias basta um toque; mão de ajuda ao fim de `DICA` s parado, **só nos menus** (`dicaVisivel()`; dentro
  dos jogos não há mão, a pedido do dono);
  sons com atraso `tocarDepois`; `festa()` no fim de uma ronda; `premio(pontos[, atraso])`; `novidade()`: há
  autocolantes por ver e brilham a categoria Brincar e a caderneta; `niveis()`/`contasNivel()`: no aro de cada jogo
  com níveis, uma conta por nível, douradas até ao recorde e a do nível atual maior; os desenhos do menu abrem
  quando o dedo se levanta (`segurar`); para os pais, segurar o dedo `APAGAR` = 4 s num jogo (ou numa categoria,
  no principal) põe `nivel_`/`recorde_` a 0 (`apagarNiveis`), com um anel de contas a encher a partir de
  `SEGURA_MIN` (`renderSegura`); o dedo que sai do desenho não apaga), `Atividade.java` (base:
  `entrar/update/render/down/move/up`; jogo com níveis = `chave()` (nome do jogo) + `maxNivel()` (7: 8 níveis,
  cada um mais difícil; os últimos bem difíceis); `nivel(jogo, max)` lê `nivel_<jogo>` da `Store`; `guardarNivel`
  grava-o e, se for o mais alto, também `recorde_<jogo>` (`recorde()` usa o maior dos dois, para os dados antigos);
  `ajustar`: sobe só se `bem()` (até meio erro por peça, pelo menos 1), senão fica; os erros vão por
  `errou(erros, pecas)` (oh-oh e `pausa` de `PAUSA` s, em que o `Dedinho` não passa toques novos ao jogo e escurece o
  ecrã; com `demais()` (mais de um erro por peça) a ronda recomeça no fim da pausa: `passo()` → `Dedinho.recomeco()`
  + `recomeca(desce)` do jogo; à segunda vez seguida `desce` e `descer()` grava um nível abaixo); o fim da ronda é
  `fimRonda(erros, pecas, pontos, atraso)`: festa e presente só se `bem`, senão `Dedinho.pronto()` (um ding);
  `limparErros()` ao entrar num jogo; os Pares não usam `errou` (errar faz parte da memória) e têm regra própria
  (festa e sobe com até um erro por carta, desce com mais de dois); **o nível novo grava-se logo no fim da ronda, mas o
  desenho da festa tem de continuar a ser o da ronda**: Blocos guarda `nivelRonda`/`md`, Cartas e Pesca guardam
  `seguinte` e só mudam `nivel` na ronda nova (antes, o modelo 3 do nível 3 dos blocos fechava a app)), `Premios.java` (pontos guardados em `premio_pontos` ×10;
  limiar `8 + 2 × autocolantes`, até 30; presente: `ESPERA` (atraso) → `CAI` → `FECHADO` (espera um toque) →
  `ABERTO` → `VOA`; enquanto `ativo()` a brincadeira para e os toques vão para o presente; autocolantes `auto_<id>`
  (0-11 animais, 12-23 `Objetos.coisa`), sai sempre um que falta; `autocolante()`/`vazio()` desenham-nos).
  Brincar: `Baloes.java`, `Pintar.java` (traços em anel circular, limite `MAX`, desaparecem ao fim de
  `VIVE + SOME` s), `Xilofone.java` (com `CANCOES`: a lâmina `acesa()` mostra a nota seguinte; outras lâminas
  tocam sem avançar; pausa `PAUSA` entre canções), `Animais.java` (esconde-esconde com os 12 animais),
  `Caderneta.java` (grelha 6×4 deitado, 4×6 ao alto; os que faltam em sombra).
  Brinquedos (imitações genéricas de brincadeiras reais, **sem nomes nem aspeto de marcas**): `Blocos.java` (blocos
  de encaixar: `MODELOS[nivel]` = {animação `SALTA/ANDA/VOA`} + blocos {x, camada, largura, cor}, 2/3/4/5-6/6-7/
  7-8/6-7/8-9 blocos (até `MAXB` = 9, largura `PLACA` = 8, 6 camadas); cartão com o modelo; um bloco só encaixa num
  sítio `livre()` (os de baixo já postos) com a mesma largura e cor; sítios coloridos nos níveis 0-1, cinzentos nos
  2-5 e invisíveis a partir de `SEM_SITIOS` = 6; largado ao alcance de um sítio livre onde serve, fica lá (mesmo que
  outro esteja mais perto); largado longe de todos, abana sem ser erro; a mesa tem 2 filas quando os blocos não
  cabem (`filas()`); pronta,
  a construção ganha cara e anda/voa/salta durante `VIVO` s), `Cartas.java` (cartas com um animal amigo, sem perder:
  carta = cor×100 + figura×10 + número (1-9; `cor()/fig()/num()`, `carta(cor, fig, num)`); algarismo nos cantos
  (`Arte.algarismo`) e figuras no meio (`PINTAS`); por nível `MAO`/`NCORES`/`NFIG`/`NNUM` e `REGRA` (`R_COR`,
  `R_FIG`, `R_NUM` somados); `UMA`: o amigo procura cartas que só deixam uma certa; `SO_ALGARISMO` (último): sem
  figuras nem contagem; a carta que cai no monte conta-se com notas (`T_CONTA`; `acesa()` só durante a contagem) e o
  amigo espera pela contagem; o amigo vira uma carta que a criança pode seguir 80% das vezes; o baralho só dá carta
  quando nenhuma serve e o toque nele vem antes das cartas da mão (a que acabou de dar ainda sai de lá); ao alto,
  a mão tem 2 filas quando as cartas se tapariam (`filas()`, `maoY(i)`)),
  `Pesca.java` (peixes em 2 anéis num lago; o anzol desce, acompanha a boca e apanha o peixe quando a abre; estados
  `LIVRE/DESCE/SOBE/BALDE`; nível 0: qualquer peixe até o lago ficar vazio; depois o balde pede (`pedir()`, balão
  `pedeX/Y/R`) `PEDIDOS` = 4 peixes por ronda e um peixe que não `serve()` faz "oh-oh" (erro); por nível `N`
  peixes, `NCOR` cores, `TAM` (dois tamanhos), `NPAD` desenhos (`LISO/RISCAS/PINTAS`) e `VEL`; no último
  (`MERGULHA`) os peixes mergulham (`fundo(i)`: desenhados com `Silhueta`, não se tocam nem se apanham)),
  `Argolas.java` (torre de 3-9 argolas (`N`): só entra a maior que falta; cores do arco-íris por ordem, baralhadas a
  partir de `BARALHADAS` e todas iguais em `MESMA_COR`; no chão em 2 ou 3 colunas, encolhidas por `escChao()`; no
  fim uma cabeça com cara e a torre abana), `Bolo.java` (fases `JUNTAR` → `MEXER` (`VOLTAS` voltas com o
  dedo) → `FORNO` (tocar; coze `T_COZE` s; o forno desaparece depois) → `ENFEITAR` (3 velas + 2 cerejas, afastadas
  entre si) → `SOPRAR` (cantiga original `CANTIGA`; um toque por chama) → `FESTA`; sem níveis).
  Pensar: `Comer.java` (dar de comer: 4 animais por ronda; `K` comidas na mesa (2-8, em filas: `porFila()`,
  `filaY()`); o animal quer `QUER` comidas (`quer[]`, a primeira é a sua, comida `i` = animal `i`; `falta()`,
  `certa()`); depois de cada uma volta a `ESPERA` ao fim de `T_PROVA`; em `ESCONDE` o balão só mostra o pedido
  durante `T_MOSTRA` s e tocar no animal mostra-o outra vez; estados `ENTRA/ESPERA/COME/SAI`), `Formas.java`
  (encaixar `N` = 2-8 formas em grelha (`cols()`/`rows()`, `buracoY(k)`, `casaY(i)`); buracos todos da mesma cor;
  a peça nunca começa por baixo do seu buraco (`porBaixo`); formas: as 5 básicas, + losango, depois as 9
  (`Arte.TODAS_FORMAS`: + hexágono, pentágono, lua) e no último as `PARECIDAS`; a partir de `DOIS_TAMANHOS` cada
  forma em dois tamanhos (`pequena[]`, `PEQUENA`)), `Pares.java` (memória, 2/3/4/6/8/10/12/15 pares, colunas que dão
  as cartas maiores (`cols()`); em `COM_OBJETOS` também objetos), `Sombras.java` (4 perguntas por ronda, `K` = 2-6
  sombras (5-6 em grelha), inclinadas entre `INC_MIN` e `INC_MAX`; `PARECIDOS`: animais com sombras quase iguais só
  aparecem juntos a partir de `COM_PARECIDOS`), `Puzzle.java` (`GRELHA` de 2×1 a 4×4 peças; sem a sombra a partir de
  `SEM_SOMBRA` e sem as linhas em `SEM_LINHAS`; as peças esperam em `areaRepouso()` (à direita deitado, por baixo ao
  alto), à escala `escRepouso()`; a peça largada fora do tabuleiro fica onde a criança a deixou).
  Comuns: `Arte.java` (todos os desenhos: 12 animais (`voz(animal)` dá o som de cada um; `ehVoz`), balões, mão,
  sol, formas (`CIRCULO` a `CORACAO` = `FORMAS` básicas, mais `LOSANGO`, `HEXAGONO`, `PENTAGONO`, `LUA`:
  `TODAS_FORMAS`), algarismos 0-9 desenhados com traços (`algarismo(g, n, x, y, h)`, sem letra), costas das cartas, `cena` do puzzle e `Silhueta`, um `Gfx` que pinta tudo de uma cor, para as
  sombras), `Objetos.java` (12 comidas e 12 objetos dos autocolantes), `Particulas.java` (estrelas, confetes,
  corações, notas; limite fixo), `Som.java` (ids; os dos brinquedos: `CLIQUE`, `SPLASH`, `DING`, `SOPRO`, `MEXE`) e
  `Sintese.java` (sons e vozes dos animais em WAV; picos abaixo de ~0,7).
  Android: `MainActivity` (`Store` sobre `SharedPreferences` "dedinho"), `Ecra` (SurfaceView com thread),
  `AndroidGfx`, `AndroidSom` (SoundPool; ficheiros `dedinho-<id>-v1.wav` na cache: ao mudar um som existente,
  subir o `v1`).
- Regras de desenho do jogo (não partir): sem texto no ecrã, sem pontos, sem tempo e sem perder (um erro faz
  "oh-oh" (`Som.OPS`) e a peça volta); mas, a pedido do dono, carregar em tudo à sorte não pode compensar: pausa
  depois de cada erro, festa e presente só com a ronda bem feita e recomeço com erros a mais, sem ecrã nem som de
  derrota (ver `errou`/`fimRonda` em `Atividade`); jogo novo com escolhas certas e erradas usa estas regras;
  **todo o toque tem resposta** (som + partículas, `Dedinho.brilho`); alvos grandes e tolerantes (dedos de
  criança); as regras de cada jogo têm de se perceber sem palavras; sons suaves (entrada/saída em rampa, sem
  saturar); sem internet nem autorizações no manifesto; sem `Math.random()` (usar `d.rnd`).
- Pontos para os presentes (`d.premio`): balão 0,7 (dourado 3,7), cada nota a pintar 0,12, nota certa da canção
  0,15 e canção inteira 10, animal encontrado 1,5, animal alimentado 2, ronda de dar de comer 8, ronda dos outros
  jogos de pensar 12; construção dos blocos 12, torre de argolas 12; cada carta 1 e mão vazia 10; cada peixe 1 e
  lago vazio 4; bolo: ingrediente 1, mexer 2, velas sopradas 8. Ao mudar, ver o teste "rebentar balões dá um
  presente".
- Testes: `dedinho/test/DedinhoTest.java` (sons, menu (categorias, os 15 jogos, casa a subir um passo, desenhos
  dentro do ecrã, grandes e sem se tocarem em 3 tamanhos), voltar, cada brincadeira, canções do xilofone, cada
  brinquedo (blocos, cartas, pesca, argolas, bolo do princípio ao fim, deitado e ao alto), cada jogo de
  pensar com acertos, erros, subida e descida de nível e nível guardado; os jogos com níveis percorrem os 8 níveis
  deitados e ao alto (tamanhos, tudo dentro do ecrã e sem se tocar, regras de cada nível, recorde); contas de nível
  no menu; cada modelo dos blocos até ao fim com a festa desenhada (`blocosModelos`); o baralho das cartas
  (`cartasBaralho`); voltar ao primeiro nível no menu (`apagarNiveis`); regras dos erros (`regrasErros`: pausa, ronda sem festa, recomeço e descida,
  pares, carregar em todas as cartas); casa a segurar num jogo, presentes e caderneta, mão de ajuda só nos menus e uma
  "criança a carregar em tudo" com vários dedos em 5 tamanhos de ecrã; tem de terminar com "ALL PASS"; `novo()`
  desliga os presentes com `premio_pontos` muito negativo, para não taparem as brincadeiras) e
  `dedinho/test/Capturas.java` (PNG de cada ecrã (principal, categorias e jogos), deitado e ao alto, e
  `animais.png` com os animais, as sombras, as comidas e os objetos, `cartas.png` com as cartas de 1 a 9, os
  algarismos e as 9 formas, `0-apagar.png` com o anel de voltar ao primeiro nível, e `n4-<jogo>.png`/`n7-<jogo>.png`
  com cada jogo nos níveis 4 e 7). Comandos no `README.md` (secção Dedinho).
- Versão: `android:versionName`/`versionCode` em `dedinho/AndroidManifest.xml` (atual 0.6.0 / 8). Subir a cada
  alteração da app. Os dois jogos são assinados com a chave fixa de `assinatura/` (ver "Testes e compilação"). Link do APK: `https://github.com/jokasman/Z/releases/download/dedinho-v<versionName>/Dedinho.apk`.

## Mapa dos ficheiros (Setor Zero)

| Ficheiro | Linhas | O que faz |
|---|---|---|
| `core/World.java` | ~1190 | Estado e simulação da partida: terreno, setores, edifícios, unidades, tiros, efeitos. `update(dt)` = passo fixo. Movimento, combate, bandeiras (`captureCheck`, `present`, `intruded`, `neutralize`, `capture`; ver "Regras das bandeiras"), produção, vitória, reforços por comboio (`reinforce`, `nextWave`, evento `EV_WAVE`), dinâmicas especiais (`crown`/`hold`, `vision`/`seen`, `fire`/`fireSafe`/`burning`/`nextFire`, `antenna`/`nextSignal`, `relics`/`Relic`/`relicScore`; eventos `EV_FIRE`, `EV_SIGNAL`, `EV_RELIC`). **Quem é inimigo de quem decide-se só em `allied(a, b)`** (usado também pela `Ai` e pelo `Game`). Constantes `TILE=32`, terrenos, equipas, `UNIT_CAP=32`. |
| `core/Level.java` | ~680 | Os 23 níveis (`Level.ALL`). Cada nível tem um `Builder` (lambda sobre `MapData`) e pode ter uma dica (`.tip(...)`, mostrada no início), uma coligação (`.coalition()`: as equipas 2, 3 e 4 são aliadas contra o jogador) comboios de reforços (`.waves(setor, segundos, unidades...)`) e as dinâmicas dos níveis 19-23: `.crown(setor, s)`, `.night()`, `.relics(n)`, `.antenna(setor, s)`, `.fire(início, intervalo, pulsos)`; `versusOk()` diz se o nível se joga a dois. Ajudantes dos níveis de 4 equipas: `corners()` (bases nos cantos), `pairFlags()`, `rect4/blob4/line4` (simetria em X e Y). |
| `core/MapData.java` | ~450 | Ferramentas para construir mapas. **Por omissão tudo é espelhado por rotação de 180°** (`setM`, `place`, `flag`, `vehicle`). `finish()` (2 equipas) / `finish4()` (4 equipas) ligam edifícios a setores (`owners()`), abrem caminhos (`connect`/`carve`) e põem as tropas iniciais. Para níveis desequilibrados: `placeOne` (sem espelho), `own` (setores com dono no início, cada um com um batedor de guarda), `start` (tropas iniciais), `army` (grupo de tropas fora da base, ex.: sitiantes), `fortHp` (forte reforçado), `relic` (pedestal com relíquia e o espelho). |
| `core/Game.java` | ~1440 | Ecrãs (estados `TITLE`, `PLAY`, `PAUSE`, `END`, `LEVELS`, `NETMENU`, ...), câmara, toque, HUD, painéis, mensagens, botões (`B_*`), progresso (estrelas), contadores das dinâmicas na barra de cima (COMBOIO/FOGO/SINAL/COROA/RELÍQUIAS), níveis "SÓ A SOLO" na escolha do jogo a dois, espera de 10 minutos para recomeçar um nível (`lockedFor`, `tryStart`, `levelBtn`, `wallClock`). Implementa `World.Listener`. |
| `core/Ai.java` | ~430 | Adversário: produção conforme o exército inimigo, guardas nos setores (`guard`, `guardsIn`, `isGuard`), setor-chave (`keySector`: o exército vai para lá; na Coroa infiltra um robô para parar o relógio), relíquias (`relicPlay`: assalto, portador, caça ao ladrão), fuga ao fogo (`escapeFire`, `doomed`), defesa, ocupar veículos, capturar bandeiras, ataque ao forte. Dificuldade muda `think`, `assault`, `prodMult` e os guardas (`GUARD_SHARE`). Os guardas não entram na defesa, nas capturas nem no assalto. |
| `core/Draw.java` | ~720 | Arte: terreno, bandeiras, edifícios, unidades (16 direções), efeitos, minimapa. Cores das equipas em `C_PLAYER/C_ENEMY/C_TEAM3/C_TEAM4`. `Draw.viewer` (posto pelo `Game`) = equipa de quem vê; as bandeiras dos setores dela com inimigos lá dentro piscam (`alert`, `blink`), também no minimapa. Dinâmicas: `darkness`/`hidden` (noite), `fire` (lava e aviso), `crown`, `antenna`, `pedestal`/`gem` (relíquias). |
| `core/TerrainArt.java` | ~260 | Pixel art do terreno (16 px/quadrícula) e paletas dos 5 temas (`TEMPERATE, DESERT, SNOW, VOLCANO, CITY`). |
| `core/PathFinder.java` | ~175 | A* em quadrículas com alisamento do caminho; `nearestFree`. |
| `core/UnitType.java` | 50 | Tipos de unidade e armas (vida, velocidade, alcance, dano, multiplicadores contra INF/VEH/BLD). Valores em quadrículas, guardados em píxeis. |
| `core/Unit.java`, `Building.java`, `Entity.java`, `Sector.java`, `Projectile.java`, `Fx.java` | pequenos | Dados das entidades. `Building`: FORT 3×3, fábricas 3×2, TURRET 2×2; `savedTeam` = cor a quem pertence a produção a meio. |
| `core/Versus.java` | ~345 | Jogo a dois: o anfitrião (laranja, equipa 1) simula e envia imagens de estado ~15/s; o convidado (ciano, equipa 2) só anima e envia ordens (`C_MOVE`, `C_ATTACK`, `C_BOARD`, `C_PRODUCE`). |
| `core/Net.java` | ~240 | Rede local: descoberta por UDP (porta 47322), jogo por TCP (porta 47321). Threads próprias; `send`/`poll`. |
| `core/SoundSynth.java` | ~265 | Síntese dos efeitos (`Sfx.*`) e das duas músicas em WAV. |
| `core/PixelFont.java` | ~190 | Letra pixelizada com acentos. Carateres novos têm de ser desenhados aqui. |
| `core/Gfx.java`, `Sfx.java`, `Store.java` | pequenos | Interfaces da plataforma (desenho, som, preferências). |
| `android/MainActivity.java` | 90 | Atividade, ecrã inteiro, `Store` sobre `SharedPreferences`, multicast Wi-Fi. |
| `android/GameView.java` | 170 | `SurfaceView` com thread própria; desenha num bitmap pequeno e amplia; fila de eventos de toque → `Game`. |
| `android/AndroidGfx.java`, `AndroidSfx.java` | ~100 cada | `Gfx` sobre `Canvas`; `Sfx` sobre `SoundPool`/`MediaPlayer`. |
| `test/SimTest.java` | ~860 | **Teste principal** (corre no CI). Ver "Testes". |
| `test/Snowball.java` | ~80 | Mede o efeito bola de neve em partidas IA contra IA (quem tem mais setores/unidades aos 2 e 5 min ganha?). Não corre no CI. |
| `test/NetTest.java` | ~80 | Dois jogos ligados pela rede local no mesmo computador, num nível em cada cinco e no último que se joga a dois (`versusOk`) (corre no CI). |
| `test/DesktopGfx.java` | 75 | `Gfx` em Java2D (usado pelos testes e pelas capturas). |
| `test/Shots.java` | 115 | Capturas de ecrã PNG de todos os ecrãs e níveis (não corre no CI). |
| `test/AccessibilityTest.java`, `DebugTest.java`, `PositionTest.java` | pequenos | Utilitários de depuração dos níveis 12–14 (imprimem informação; não são verificações). |

## Regras do jogo no código (para não quebrar)

- **Equipas**: `NEUTRAL=0`, `PLAYER=1` (laranja, canto inferior esquerdo), `ENEMY=2` (ciano, canto superior direito);
  nos níveis de 4 equipas há ainda 3 (verde, N-O) e 4 (roxo, S-E). Arrays por equipa têm tamanho 5.
- **Setores**: grelha `cols×rows` (`MapData.sectors`). Cada setor tem bandeira (`fx, fy` em píxeis) e dono.
  **Regras das bandeiras** (versão 0.7.0, `World.captureCheck`), pensadas contra o efeito bola de neve:
  1. presença: só contam robôs, a pé ou a conduzir (unidades com equipa); veículos vazios (NEUTRAL) e canhões não;
  2. bandeira neutra: é de quem lhe tocar primeiro com um robô **dentro do setor**, haja ou não outras cores no setor
     (no mesmo passo ganha a unidade mais perto); quem captura fica com os edifícios do setor (exceto o forte);
  3. manter: o setor só é de uma cor enquanto lá houver pelo menos um robô dessa cor (`present`); quando o último
     sai ou morre, fica logo neutro (`neutralize`, evento `EV_NEUTRAL`) e os edifícios dele ficam neutros;
  4. por isso uma bandeira com dono nunca troca de cor diretamente: primeiro tem de ficar neutra;
  5. com 4 exércitos é igual (o dono é uma cor, os aliados não o guardam);
  6. fábricas: com a bandeira neutra param; `Building.savedTeam` guarda a cor da produção a meio: a mesma cor
     continua, outra recomeça do zero (`capture`);
  - exceção: a base com o forte de pé é sempre do dono do forte (`homeLocked`), mesmo sem robôs lá dentro.
  Num setor com dono e inimigos dentro (`intruded`), a bandeira pisca para o dono.
- **Produção**: fábricas produzem sem parar; tempo = `buildTime / (territoryFactor * prodMult)`,
  `territoryFactor = 0.7 + 0.1 × setores`. Limite de 32 unidades por equipa.
- **Veículos abandonados**: equipa NEUTRAL; um robô entra (`orderBoard`) e passa a conduzi-lo; ao ser destruído,
  50% de hipótese de o condutor sair com meia vida.
- **Dinâmicas especiais (níveis 19-23, versão 0.9.0)**:
  - Coroa (`crown`): `hold[equipa]` soma os segundos com o setor-chave, mas só sem inimigos lá dentro (`intruded`);
    quem chegar a `holdToWin` ganha (o forte continua a poder ser destruído).
  - Noite (`night`): `vision(equipa)` = quadrículas a (alcance + 2) das unidades e a 5-7 dos edifícios (e aliados).
    Só afeta o desenho e o toque: as unidades inimigas fora de vista não se desenham nem se podem escolher; os
    disparos e as explosões continuam visíveis. A IA vê tudo.
  - Relíquias (`relics`): um robô que toque na relíquia inimiga leva-a (anda a `CARRY_SPEED`); entrega-a ao tocar no
    próprio pedestal, e só se a própria relíquia estiver em casa. Se o portador morrer, cai; o dono que lhe toque
    devolve-a; ao fim de `RELIC_BACK` s volta sozinha. `relicsToWin` entregas ganham.
  - Antena (`antenna`): enquanto o setor-chave tiver dono, de `antennaEvery` em `antennaEvery` s o robô inimigo mais
    perto da bandeira (até `ANTENNA_RANGE`) passa para o dono.
  - Fogo (`fire`): o retângulo seguro (`fireSafe(t)`, de 1 até `FIRE_MIN` do mapa) só depende do tempo, por isso o
    convidado em rede calcula-o igual. A cada pulso as quadrículas de fora ficam bloqueadas, os edifícios lá
    morrem e as bandeiras ficam neutras; as unidades na lava perdem `FIRE_DPS` de vida por segundo.
- **Espera para recomeçar** (campanha, não no jogo a dois): um nível só pode voltar a ser começado 10 minutos
  (`Game.RESTART_LOCK`) depois de ter sido começado, seja pela lista de níveis, por RECOMEÇAR/REPETIR ou por
  SEGUINTE. A hora de início fica no `Store` (`inicio<nível>`, segundos do relógio de parede), por isso fechar a app
  não a apaga; se o relógio recuar, a espera recomeça em 10 minutos. Os botões bloqueados aparecem escurecidos com
  o tempo que falta. `Game.start()` não verifica a espera (os testes e as capturas usam-no); as ações do jogador
  passam por `tryStart()`.
- **Vitória** (`World.checkWin`): uma equipa está viva enquanto tiver forte, unidades ou fábricas.
- **Passo fixo**: `Game.STEP = 1/30 s`. A simulação usa `world.rnd` (semente) — não uses `Math.random()` na lógica,
  senão as partidas deixam de ser reproduzíveis.
- **Coordenadas**: quadrículas (`tx, ty`) vs píxeis do mundo (`x = (tx + 0.5) * TILE`). `blocked[]` marca rocha,
  água, árvores e edifícios. Pontes (`BRIDGE`) e terra (`DIRT`) são transitáveis.

## Como fazer alterações comuns

### Adicionar ou mudar um nível (`Level.java`)
1. Acrescenta `new Level(idx, nome, tema, W, H, enemyProd, brief, extrasJogador, extrasInimigo, m -> { ... })` ao
   fim de `Level.ALL` (`idx` = posição no array). Para 4 equipas usa o construtor com `teams = 4`.
2. No builder (2 equipas), a ordem habitual é: `m.sectors(...)` → terreno (`rect`, `blob`, `line`, `noise`,
   `scatter`, `dirtPatches`, `bridge`) → `m.flag(...)` / `m.centerFlag(...)` → `m.homes()` →
   `m.place(...)` → `m.vehicle(...)`. Tudo isto é espelhado: só descreves metade do mapa.
   `placeOne` põe um edifício só de um lado (níveis desequilibrados de propósito).
3. Para 4 equipas: `m.sectors(4, 4, ...)` → terreno (`rect4`/`blob4`/`line4` para simetria nos 4 cantos, ou
   `m.rect`/`m.line` para cata-ventos só com rotação) → `Level.corners(m, fabricaBase)` → `Level.pairFlags(m, ...)`
   para os setores 1, 2, 4, 5, 6 e 7 (os opostos são espelhados) → `m.place(...)` neutros (pelo menos 4 fábricas
   nos setores do meio; o teste exige) → `m.vehicle(...)`. Os edifícios das bases ocupam x≤12, y≤11 em cada canto.
   Mantém bandeiras a ≥2 quadrículas de água/rocha: `flagTeam` limpa 3×3 à volta e apagaria canais ou paredes.
4. Mapas de 4×4 setores devem ter 64×48 (setores de 16×12) e os de 3×3 48×36 — `homes()` e os testes assumem
   setores de 16 de largura.
5. O `brief` (e a dica, `.tip(...)`) tem de caber no ecrã (`PixelFont.width(...) < 470`) e usar só carateres da
   `PixelFont`.
6. Níveis desequilibrados de propósito (como o Cerco): `placeOne` para edifícios só de um lado,
   `own(equipa, setores...)` para setores que começam com dono (os edifícios lá dentro passam a ser dessa equipa;
   é assim que os canhões `placeOne(..., ENEMY)` fora da base ficam ativos; cada setor recebe um batedor de guarda,
   senão ficava neutro no primeiro passo), `start(equipa, unidades...)` para mudar
   as tropas iniciais, `army(equipa, x, y, unidades...)` para tropas que começam fora da base e `fortHp(equipa, mult)`
   para reforçar um forte. Nível com `.waves(...)`: os canhões e a estação têm de estar no setor certo (o setor de um
   edifício é o do seu centro) e o setor tem de ser do ciano (`own`). Cuidado com árvores ao acaso (`noise`) nos
   caminhos principais: corredores de 1 quadrícula encravam exércitos inteiros. Os edifícios a mais contam na simetria
   (< 3%): no 64×48 cabem ~20 canhões. Para calibrar a dificuldade: partidas IA contra IA com a IA laranja a
   produzir ×1, ×1,5, ×2 e ×3 (`w.prodMult[PLAYER]`; um jogador melhor equivale a mais produção) e comparar com os
   níveis existentes (ver "Estado atual"). A IA laranja joga bem pior do que um humano.
7. Atualiza a tabela da campanha no `README.md`.
8. Corre o `SimTest`: verifica acessibilidade de bandeiras/portas/canhões, edifícios sobrepostos ou fora do setor,
   unidades presas, bases nos cantos certos, número de fortes e simetria (< 3% de quadrículas diferentes).

### Mudar equilíbrio das unidades
Só em `UnitType.java` (e, se preciso, `Ai.production`). Os testes de combate (`tanque vence 3 batedores`,
`3 bazucas destroem um tanque`) e as partidas IA×IA ajudam a detetar desequilíbrios.

### Novo som
Acrescenta a constante em `Sfx` (e aumenta `Sfx.COUNT`), gera-o em `SoundSynth.samples(id)` e chama
`world.sound(...)`/`play(...)`. O `AndroidSfx` carrega todos os ids de 0 a `COUNT-1`.

### Novo botão ou ecrã
Em `Game`: nova constante `B_*` (não colidir com os intervalos `B_DIFF+i`, `B_LEVEL+i`, `B_FOUND+i`, `B_KEY+i`,
`B_MAKE+i`), criar com `btn(...)` no `render*` do ecrã e tratar em `button(int id)`. Os botões são recriados a
cada frame (`btns`). Estados novos: constante em `Game` + `render` + `back()`.

### Jogo em rede
Qualquer mudança no formato das mensagens de `Versus` **ou nos mapas** (níveis novos ou alterados) exige subir
`Game.VERSION` e o `AndroidManifest.xml`: os dois telemóveis constroem o mapa cada um do seu lado e só comparam a versão. O convidado nunca simula: tudo o que ele vê vem da imagem de estado.

## Testes e compilação

```bash
mkdir -p build/test
javac -encoding UTF-8 -d build/test src/pt/setorzero/core/*.java test/*.java
java -Dfile.encoding=UTF-8 -cp build/test pt.setorzero.core.SimTest        # tem de terminar com "ALL PASS"
java -Dfile.encoding=UTF-8 -Djava.awt.headless=true -cp build/test pt.setorzero.core.NetTest   # "ALL PASS"
java -Djava.awt.headless=true -cp build/test pt.setorzero.core.Shots build/shots   # capturas PNG para ver
```

- O `SimTest` demora ~10 s (21 partidas IA contra IA). Inclui `captureRules()` (uma verificação por regra das
  bandeiras: presença, primeiro toque, manter, sem troca direta, 4 exércitos, fábricas, guardas da IA por
  dificuldade, alerta na bandeira), `restartLock()` (espera de 10 minutos para recomeçar), `specialLevels()` (uma verificação por dinâmica dos níveis
  19-23 e quais se jogam a dois), testes do minimapa/botão
  MAPA através do `Game`, do
  Cerco (`siege()`: regras do nível, canhões ao alcance do caminho direto vs. flancos, bateria que muda de dono) e dos
  níveis 16-18 (`hardLevels()`: comboios que param quando se toma a estação, planalto só com saída pelas pontes e
  sitiantes à porta, aliados que não se atacam e vitória só com os três caídos).
- Bola de neve: `java -cp build/test pt.setorzero.core.Snowball 6` (~1 min, 198 partidas nos níveis 1-11 + 54 nos
  desequilibrados). Para comparar com outra versão, compila o `core` dessa versão (ex.: `git worktree`) com o mesmo
  `test/Snowball.java`.
- APK: `bash build.sh` precisa do Android SDK (`ANDROID_HOME`, aapt2, d8, zipalign, apksigner) e de `KS_PASS`
  (`KEYSTORE=assinatura/assinatura.jks KS_PASS=$(cat assinatura/palavra-passe.txt) bash build.sh`).
  Gera `build/SetorZero.apk`. **Não substituas o `build.sh` por uma versão "só javac"**: o workflow precisa do APK.
  Sem SDK, valida só com os testes acima.
- CI (`.github/workflows/build.yml`): em cada push compila e corre `SimTest` + `NetTest`, compila o APK e, no ramo
  `main`, publica-o na Release `v<versionName>` (link fixo `releases/latest/download/SetorZero.apk`).
- **Chave de assinatura** (dos dois jogos): `assinatura/assinatura.jks` (PKCS12, alias `setorzero`, a mesma
  palavra-passe para o ficheiro e para a chave) e `assinatura/palavra-passe.txt`, publicadas **de propósito** no
  repositório público, por decisão do dono (só instala os APKs das Releases daqui). Os workflows usam-na primeiro
  (depois os secrets `KEYSTORE_BASE64`/`KS_PASS`, depois uma chave temporária). **Nunca a trocar nem apagar**: com
  outra chave o Android deixa de instalar por cima e é preciso desinstalar (os níveis e autocolantes perdem-se).
  Não publicar outros `*.jks`/`*.keystore` (estão no `.gitignore`, com exceção desta).

## Convenções

- Comentários, textos do jogo, mensagens de commit e documentação em português de Portugal (ecrã, telemóvel,
  equipa, ficheiro...). Textos do jogo em maiúsculas nos botões.
- Estilo: 4 espaços, chavetas na mesma linha, linhas até ~120 colunas, classes `final`, sem getters/setters
  desnecessários (campos públicos ou de pacote).
- Depois de alterar ficheiros e os testes passarem, fazer commit com mensagem descritiva (pedido em `GEMINI.md`).
- **Publicar sempre** (pedido do dono do projeto): depois de cada alteração com os testes a passar, fazer push para o
  ramo de trabalho **e para o `main`** (avanço rápido), esperar pelo workflow e dar o link direto do APK:
  `https://github.com/jokasman/Z/releases/download/v<versionName>/SetorZero.apk`. Se o push não disparar o
  workflow, lançá-lo à mão: `gh api -X POST repos/jokasman/Z/actions/workflows/build.yml/dispatches -f ref=main`.

## Estado atual e problemas conhecidos (verificado em 2026-12-05)

- Todos os testes passam (`SimTest` e `NetTest`: ALL PASS).
- Níveis 19-23 (dinâmicas especiais). IA contra IA, 12 partidas por nível (3 dificuldades): Coroa de Ferro 6-6
  (~6 min; entre IAs ganha quase sempre quem chega primeiro à praça), Noite Sem Lua 7-4 (~11 min), Roubo da
  Relíquia 2-10 (~5,5 min; em 60 partidas 23-37, no limite do ruído), Sinal Fantasma 3-6 com 3 empates (~18 min),
  Anel de Fogo 6-6 (~6 min; entre IAs acaba quase sempre quando a lava come os fortes, por volta dos 7 min).
  Mapas: Coroa 48×36 com praça aberta e pilares; Noite 64×48 com matas; Relíquia 64×36 com três corredores e os
  pedestais dentro das bases, fora do alcance do forte e do canhão; Sinal 48×36 com serra à volta da antena;
  Fogo 64×48 com as fábricas no centro (`fire(240, 60, 18)`: os fortes ardem por volta dos 7 min).
- **Bola de neve (`Snowball 6`, níveis 1-11, IA contra IA)**. Regras antigas (0.6.0): quem tinha mais setores aos
  2 min ganhou 144 de 183 (79%), perdeu 21, 18 sem vencedor. Regras novas (0.7.0): ganhou 134 de 176 (76%), perdeu
  15, 27 sem vencedor; partidas mais longas (10,8 → 13,9 min). Ou seja, **as regras das bandeiras quase não mudaram
  quem ganha** entre IAs iguais: a descida vem de haver mais empates. Experiências (não guardadas): sem guardas da IA
  117/15, com o dobro dos guardas 116/7, e até sem bónus de território (`territoryFactor = 1`) 114/13. Quem tem mais
  unidades aos 2 min ganha ~75% nos dois casos. A bola de neve entre IAs vem do combate (quem ganha as primeiras
  escaramuças, e a IA atrasada não se reagrupa), não da captura. Próximos passos possíveis: IA que se reagrupa e
  defende quando fica para trás, ou vantagem de defesa perto da própria base; medir também com pessoas.
- Níveis 16-18 ("realmente difíceis"). Vitórias da IA laranja em 8 partidas no Normal com produção ×1 / ×1,5 / ×2 / ×3,
  com as regras 0.7.0: Coração do Vulcão 0/7/8/8, Cerco 0/4/5/5, Linha de Abastecimento 0/0/0/3,
  Último Bastião 0/0/0/6, Três Contra Um 0/1/2/3 (antes, com as regras 0.6.0: CdV 2/7/–/–, Cerco 1/3/6/–,
  Linha 0/1/2/7, Bastião 0/0/0/5, Três 0/0/1/5). Com as regras novas a Linha ficou mais difícil do que o Bastião.
  16 Linha de Abastecimento: comboios de reforços ciano (ondas a cada 40 s, crescem; ±2 unidades no fácil/difícil) na
  Estação (setor 0, ao lado da base laranja, 3 canhões e um canhão no desfiladeiro); tomá-la corta-os. O HUD mostra
  "COMBOIO NS". 17 Último Bastião: o laranja num planalto fechado por um rio com duas pontes (4 quadrículas, 2
  canhões cada), o ciano com 13 setores, 6 fábricas (2 à saída das pontes) e dois acampamentos de sitiantes
  (`army`). 18 Três Contra Um: coligação (ciano, verde e roxo aliados), cada base numa caldeira de lava com duas
  pontes; o laranja tem 2 canhões e 3 unidades a mais.
- Nível 15 Cerco à Cidadela (64×48, 2 equipas): muralha em escada do canto N-O ao S-E, portão a meio (ponte entre
  dois fossos) batido por 4 canhões ciano, brechas sem canhões nas duas pontas (x1-4 e x59-62). O ciano começa
  com a cidadela e os dois setores do portão (`own`, com um batedor de guarda cada), 3 unidades, 7 canhões e forte com 12000 de vida; o laranja
  com 1 setor, 1 fábrica e 4 unidades (`start`). A Quinta Este (fábrica de veículos neutra, só do lado laranja)
  é de quem lá chegar primeiro. Em partidas IA×IA com o laranja a produzir como um humano, a dificuldade fica
  entre a Fortaleza Gelada e o Coração do Vulcão.
- Níveis 12–14 (4 equipas) partilham só as bases (`Level.corners`); o terreno é próprio:
  12 Labirinto Subterrâneo = túneis e câmara central murada com 4 portões em cata-vento (2 fábricas e um canhão
  dentro); 13 Fortaleza Aérea = canais em cruz, 4 plataformas ligadas por pontes e praça central com uma ponte
  por base; 14 Labirinto de Espelhos = losango central de paredes diagonais aberto a meio de cada lado e funis
  diagonais à saída das bases.
- Níveis de 4 equipas no modo **2 jogadores**: `Level.build` ignora `versus` quando `teams == 4`, e no jogo em rede
  não há IA para as equipas 3 e 4 (ficam paradas). `Game.them()` assume 2 equipas. Por isso estes níveis, a Coroa
  e a Relíquia (o convidado não recebe a posse nem as relíquias) não se escolhem no jogo a dois (`versusOk`). No
  jogo em rede o convidado não vê os contadores do comboio e do sinal (não simula); o do fogo vê (depende do tempo).
- Nas partidas IA×IA do `SimTest` só as equipas 1 e 2 têm IA, mesmo nos níveis de 4 equipas.
- Algumas partidas IA×IA terminam "sem vencedor" aos 25 min (aceite pelo teste: basta metade terminar).
