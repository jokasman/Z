# Setor Zero

Jogo de estratégia em tempo real para Android, em português. Não há recursos para recolher: o mapa está dividido em setores, e quem toca na bandeira de um setor fica com ele, com as fábricas e os canhões que lá estão. Quantos mais setores tiveres, mais depressa as fábricas produzem. Ganha quem destruir o forte inimigo.

Requer Android 8.0 ou superior. Joga-se com o telemóvel deitado e não tem anúncios nem ligação à internet.

Neste repositório há também um segundo jogo, independente: o [**Dedinho**](#dedinho-jogo-para-crianças-pequenas), para crianças pequenas.

## Como se joga

- **Objetivo**: destruir o forte ciano, no canto superior direito, antes que o inimigo destrua o teu, no canto inferior esquerdo.
- **Bandeiras**: uma bandeira neutra é de quem lhe tocar primeiro com um robô (a pé ou a conduzir um veículo), mesmo que haja tropas de outras cores no setor. O setor só continua teu enquanto lá tiveres pelo menos um robô: quando o último sai ou morre, a bandeira fica logo neutra. Por isso, para tomar um setor inimigo, primeiro tens de eliminar ou expulsar os robôs dele. Veículos vazios e canhões não contam. A base é de quem tem o forte enquanto o forte estiver de pé. Quando há inimigos num setor teu, a bandeira (e o seu ponto no minimapa) pisca.
- **Fábricas**: produzem sem parar o tipo de unidade escolhido, mas param quando a bandeira do setor fica neutra. A produção a meio fica guardada: se a mesma cor recapturar o setor, continua; se for outra cor, recomeça do zero. A velocidade depende do número de setores (×0,8 com 1 setor, ×1,0 com 3, ×1,5 com 8). Fábricas de robôs: Batedor, Atirador e Bazuca. Fábricas de veículos: Jipe e Tanque.
- **Veículos abandonados**: estão espalhados pelo mapa. Um robô que entre num fica a conduzi-lo. Quando um veículo é destruído, o condutor pode sair com vida.
- **Canhões**: pertencem a quem tem o setor e disparam sozinhos; com a bandeira neutra param. Podem ser destruídos.

### Controlos

| Gesto | Ação |
|---|---|
| Arrastar um dedo | Caixa de seleção |
| Tocar numa unidade tua | Selecioná-la (dois toques: todas do mesmo tipo no ecrã) |
| Tocar no chão | Mover as unidades selecionadas |
| Tocar num inimigo, no forte ou num canhão | Atacar |
| Tocar num veículo abandonado | O robô selecionado mais próximo entra nele |
| Tocar numa fábrica tua | Escolher o que fabrica |
| Tocar numa fábrica que não é tua | Mandar as unidades capturar a bandeira desse setor |
| Dois dedos | Mover a câmara e aproximar ou afastar |
| Minimapa | Saltar para esse ponto do mapa |
| Botão "MAPA" | Mostrar ou ocultar o minimapa |
| Botão "voltar" | Pausa |

### Unidades

| Unidade | Papel |
|---|---|
| Batedor | Rápido e barato, bom em grupo |
| Atirador | Alcance longo, muito eficaz contra robôs |
| Bazuca | Rockets contra veículos e edifícios |
| Jipe | O mais rápido, ideal para capturar bandeiras longe |
| Tanque | Lento, muito resistente, canhão com dano em área |

### Campanha

São 23 níveis, todos disponíveis desde o início, com três dificuldades. Cada nível vencido ganha uma estrela por dificuldade. Depois de começares um nível, só o podes voltar a começar passados 10 minutos (mesmo que feches o jogo): nada de recomeçar ao primeiro aperto. Enquanto esperas, o nível mostra o tempo que falta.

| # | Nível | Cenário | Particularidade |
|---|---|---|---|
| 1 | Vale das Bandeiras | Prados | Mapa de introdução |
| 2 | Dunas de Ferro | Deserto | Mapa aberto, tanques abandonados |
| 3 | Rio Partido | Prados | Rio com três pontes |
| 4 | Passo Gelado | Neve | Montanhas com poucas passagens |
| 5 | Arquipélago | Prados | Ilhas ligadas por pontes estreitas |
| 6 | Cratera | Vulcão | Rios de lava e uma cratera central |
| 7 | Cidade Fantasma | Cidade | Ruas entre ruínas e um canal |
| 8 | Floresta Negra | Prados | Floresta cerrada com trilhos |
| 9 | Mar de Areia | Deserto | Mapa grande, inimigo com fábrica extra |
| 10 | Fortaleza Gelada | Neve | Base inimiga cheia de canhões |
| 11 | Coração do Vulcão | Vulcão | Batalha final, inimigo reforçado |
| 12 | Labirinto Subterrâneo | Neve | 4 exércitos; túneis e uma câmara central murada com 4 portões |
| 13 | Fortaleza Aérea | Cidade | 4 exércitos; plataformas separadas por canais, uma ponte por base para a praça |
| 14 | Labirinto de Espelhos | Deserto | 4 exércitos; paredes em diagonal e um losango central |
| 15 | Cerco à Cidadela | Prados | Começas com pouco contra uma cidadela de canhões e forte reforçado: flanqueia pelas brechas |
| 16 | Linha de Abastecimento | Deserto | Comboios trazem reforços ciano à estação ao lado da tua base, em ondas cada vez maiores, até a tomares |
| 17 | Último Bastião | Neve | O cercado és tu: um planalto com duas pontes contra um inimigo com 13 setores, 6 fábricas e sitiantes à porta |
| 18 | Três Contra Um | Vulcão | Ciano, verde e roxo aliados contra ti; para vencer, os três fortes têm de cair |
| 19 | Coroa de Ferro | Cidade | Rei da colina: ganha quem segurar a praça central 4 minutos (o tempo para com inimigos lá dentro) |
| 20 | Noite Sem Lua | Prados | Nevoeiro de guerra: só vês perto das tuas tropas e edifícios |
| 21 | Roubo da Relíquia | Deserto | Captura a bandeira: leva a relíquia ciano ao teu pedestal três vezes (só pontuas com a tua em casa) |
| 22 | Sinal Fantasma | Neve | Quem dominar a antena central converte, a cada 20 s, o robô inimigo mais perto dela |
| 23 | Anel de Fogo | Vulcão | A lava avança das bordas, as bases ardem e a batalha acaba no centro |

O adversário controlado pelo computador escolhe o que produz conforme o teu exército, deixa guardas nos setores (poucos no fácil, dois nos setores importantes no difícil), defende as fábricas, ocupa veículos abandonados, disputa as bandeiras e ataca o forte quando junta tropas suficientes.

### 2 jogadores

Todos os níveis podem ser jogados por duas pessoas, cada uma no seu telemóvel, na mesma rede Wi-Fi ou com um telemóvel ligado ao ponto de acesso (hotspot) do outro. Não é preciso internet.

1. No primeiro telemóvel: **2 JOGADORES › CRIAR JOGO** e escolher o mapa. O ecrã mostra o endereço do telemóvel.
2. No segundo: **2 JOGADORES › ENTRAR NUM JOGO**. O jogo aparece na lista ao fim de um ou dois segundos. Se não aparecer, toca em **ESCREVER ENDEREÇO** e escreve o endereço mostrado no primeiro telemóvel.

Quem cria o jogo joga com o laranja (em baixo à esquerda) e quem entra joga com o ciano (em cima à direita). Não há reforços nem bónus de nenhum dos lados. Alguns mapas (Mar de Areia, Fortaleza Gelada e Coração do Vulcão) têm edifícios a mais do lado ciano, e no Cerco à Cidadela, na Linha de Abastecimento e no Último Bastião o ciano começa com vantagem de propósito. Os níveis de 4 exércitos, a Coroa de Ferro e o Roubo da Relíquia só se jogam a solo (aparecem bloqueados na lista). O telemóvel que criou o jogo faz a simulação e envia o estado ao outro cerca de 15 vezes por segundo. Se esse telemóvel for para segundo plano, o jogo para nos dois. Se a ligação cair, os dois veem "LIGAÇÃO PERDIDA".

### Aspeto e som

O jogo tem o aspeto dos jogos de estratégia dos anos 90: é desenhado em baixa resolução (cerca de 270 píxeis de altura) e ampliado sem suavizar. Tem letra pixelizada, painéis metálicos em relevo, sprites em 16 direções e um efeito opcional de monitor CRT. Os sons são de 8 bits e há duas músicas chiptune, uma para os menus e outra para a batalha. Som, música e efeito CRT ligam-se e desligam-se no ecrã inicial.

Os gráficos, os sons e a música são todos gerados por código, sem ficheiros de imagem nem de áudio.

## Obter o APK

**Descarregar:** https://github.com/jokasman/Z/releases/latest/download/SetorZero.apk

Cada envio (push) para o GitHub corre o workflow **Compilar APK** (`.github/workflows/build.yml`). O workflow testa a lógica do jogo, compila o APK e, no ramo `main`, publica-o na Release da versão atual (`versionName` do `AndroidManifest.xml`). O link acima aponta sempre para a Release mais recente e funciona sem conta no GitHub. O APK também fica como artefacto `SetorZero-apk` na página da execução, em **Actions**, mas aí só se descarrega com sessão iniciada no GitHub.

Assinatura:

- O Setor Zero e o Dedinho são assinados sempre com a mesma chave fixa, que está no repositório em `assinatura/` (`assinatura.jks`, PKCS12, alias `setorzero`, e `palavra-passe.txt`). Assim, cada versão nova instala-se por cima da anterior, sem desinstalar.
- A chave está publicada de propósito, por decisão do dono: quem a copiar consegue assinar um APK que o Android aceita como atualização destes jogos. Por isso, instala só os APKs das Releases deste repositório.
- Se a pasta `assinatura/` não existir, os workflows usam os Repository secrets `KEYSTORE_BASE64` e `KS_PASS`, se existirem, ou então uma chave temporária, diferente em cada compilação. Com a chave temporária é preciso desinstalar a versão anterior antes de instalar a nova.

Para compilar localmente, com o Android SDK em `ANDROID_HOME`:

```bash
KEYSTORE=assinatura/assinatura.jks KS_PASS=$(cat assinatura/palavra-passe.txt) bash build.sh   # build/SetorZero.apk
```

## Estrutura

Guia detalhado para quem altera o código (pessoas ou agentes de IA): [`CLAUDE.md`](CLAUDE.md).

```
src/pt/setorzero/core/      lógica e desenho, sem dependências do Android
  World.java                simulação: movimento, combate, captura, produção
  Level.java                os 23 níveis da campanha
  MapData.java              ferramentas para construir mapas simétricos
  TerrainArt.java           terreno em pixel art, com 5 cenários
  PixelFont.java            letra pixelizada com acentos
  PathFinder.java           A* com alisamento do caminho
  Ai.java                   adversário controlado pelo computador
  Draw.java                 arte (terreno, edifícios, unidades, efeitos)
  Game.java                 ecrãs, câmara, toque e interface
  SoundSynth.java           síntese dos efeitos sonoros e da música (WAV)
  Net.java                  ligação na rede local (procura por UDP, jogo por TCP)
  Versus.java               jogo a dois: imagens de estado e ordens
src/pt/setorzero/android/   atividade, superfície de desenho, Canvas e SoundPool
test/SimTest.java           testes da lógica, incluindo partidas computador contra computador
test/NetTest.java           dois jogos ligados pela rede no mesmo computador
test/Shots.java             capturas de ecrã no computador (Java2D)
```

Testes (só precisam de Java):

```bash
mkdir -p build/test
javac -encoding UTF-8 -d build/test src/pt/setorzero/core/*.java test/*.java
java -cp build/test pt.setorzero.core.SimTest
java -Djava.awt.headless=true -cp build/test pt.setorzero.core.NetTest
java -Djava.awt.headless=true -cp build/test pt.setorzero.core.Shots build/shots
```

## Dedinho (jogo para crianças pequenas)

Segunda app deste repositório, pensada para uma criança de 3 anos que nunca mexeu num telemóvel. Instala-se ao lado do Setor Zero, com outro nome e outro ícone (`pt.dedinho`). Não tem texto, pontos, tempo nem forma de perder. Qualquer toque, em qualquer sítio, faz um som e estrelinhas. Não tem anúncios, não usa a internet e não pede nenhuma autorização. Só guarda, no próprio telemóvel, o nível de cada jogo e os autocolantes ganhos.

**Descarregar:** https://github.com/jokasman/Z/releases/download/dedinho-v0.6.0/Dedinho.apk

O ecrã principal só tem três desenhos grandes, um por categoria. Um toque abre a categoria, com os seus cinco jogos:

| Categoria | Desenho | Jogos |
|---|---|---|
| Brincar (aro branco) | Balões | Brincadeiras livres e a caderneta de autocolantes |
| Brinquedos (aro azul) | Carta e blocos | Imitações de brincadeiras reais: blocos de encaixar, cartas, pesca, torre de argolas e fazer um bolo |
| Pensar (aro dourado) | Formas com cara | Jogos de pensar |

Nove jogos têm 8 níveis, cada um mais difícil do que o anterior, e os últimos são mesmo difíceis. Sobe-se um nível quando a ronda corre bem (no máximo meio erro por peça, e pelo menos um erro é sempre permitido). Com mais de um erro por peça a ronda recomeça com peças novas, e se recomeçar duas vezes seguidas desce-se um nível. Cada jogo guarda o nível em que vai e o nível mais alto a que a criança já chegou. No menu de cada categoria, o aro desses jogos tem 8 contas, uma por nível: as douradas são os níveis já alcançados e a maior é o nível em que vai jogar.

**Sair de um jogo:** dentro de um jogo, um toque no botão da casa (no canto) não sai, para a criança não sair sem querer: só faz um som. Para sair é preciso segurar o dedo na casa 1,5 segundos, enquanto um anel de contas enche à volta dela. Levantar o dedo antes, ou tirá-lo de cima da casa, fica no jogo. No menu das categorias basta um toque.

**Voltar ao primeiro nível (para os pais):** no menu de uma categoria, segurar o dedo no desenho de um jogo, sem o levantar. Ao fim de meio segundo aparece à volta do desenho um anel de contas que vai enchendo. Quando enche (4 segundos), ouvem-se notas a descer e o jogo volta ao primeiro nível; o nível mais alto alcançado também se apaga. No ecrã principal, segurar o desenho de uma categoria faz o mesmo a todos os jogos dela. Levantar o dedo antes do fim (ou tirá-lo de cima do desenho) não apaga nada e abre o jogo como um toque normal.

Os balões, o arco-íris, o xilofone, o esconde-esconde, a caderneta e o bolo são brincadeiras livres, sem níveis.

**Brincar**

| Desenho | Brincadeira |
|---|---|
| Balões | Balões coloridos sobem devagar e um toque rebenta-os em confetes. De vez em quando sobe um balão dourado, que faz festa |
| Arco-íris | Pintar com o dedo em arco-íris, com vários dedos ao mesmo tempo. O traço faz música e cada toque deixa uma estrela ou um coração. O desenho desaparece sozinho ao fim de uns 20 segundos, por isso não há botão de apagar |
| Xilofone | 8 lâminas com cara, cada uma com a sua nota. As notas são da escala pentatónica, por isso tudo soa bem. Arrastar o dedo faz escalas. Uma lâmina acende-se com uma estrela: tocar sempre na lâmina acesa toca uma canção infantil (há quatro); no fim há festa e começa outra |
| Arbusto | Esconde-esconde: cada arbusto guarda um animal (há 12: gato, cão, pintainho, sapo, porco, vaca, rato, macaco, leão, pato, coelho e urso). Um toque fá-lo espreitar e fazer o seu som |
| Caderneta (aro rosa) | Caderneta de autocolantes: 12 animais e 12 objetos (balão, estrela, sol, arco-íris, flor, coração, carro, barco, foguetão, lua, gelado, bolo). Os que faltam aparecem em sombra. Tocar num autocolante faz o animal falar e saltar |

**Brinquedos** (versões próprias de brincadeiras de todos os dias, sem marcas)

| Desenho | Brincadeira | Níveis |
|---|---|---|
| Blocos | Blocos de encaixar: um cartão mostra o que construir (um carro, um foguetão, uma torre, um boneco, uma casa, um comboio, um castelo...). Arrastar cada bloco da mesa para o sítio com a mesma cor e o mesmo tamanho; os blocos de cima só encaixam depois dos de baixo. No fim a construção ganha cara e anda, voa ou salta | 2, 3, 4, 5-6, 6-7 e 7-8 blocos (nos níveis 1-2 os sítios têm a cor do bloco, depois são cinzentos); nos dois últimos (6-7 e 8-9 blocos) não há sítios marcados: só o cartão diz onde vai cada bloco |
| Cartas | Jogo de cartas com um amigo (um animal), sem ganhar nem perder. Cada carta tem uma cor, uma figura e um número: o algarismo nos cantos e, no meio, tantas figuras como o número. O amigo vira uma carta e a criança joga uma da mão que sirva. A carta que cai no monte conta-se: cada figura acende com uma nota a subir. Quando nenhuma serve, tira uma do baralho, que brilha. Quando a mão fica vazia há festa | Serve a mesma cor (3 cartas e 3 cores; 4 cartas e 4 cores); a mesma cor ou a mesma figura (4 e 5 cartas); a mesma cor ou o mesmo número; só o mesmo número, de 1 a 5; só o número, de 1 a 6, com 6 cartas e quase sempre só uma certa; e, no último, números de 1 a 9 só com o algarismo (sem figuras para contar nem notas), 7 cartas |
| Pesca | Pesca de peixes num lago: tocar num peixe faz descer o anzol, que o apanha quando o peixe abre a boca. O peixe vai para o balde | No primeiro, pesca-se qualquer peixe até o lago ficar vazio. Depois, o balde mostra num balão o peixe que quer (4 por ronda) e um peixe diferente faz "oh-oh" e foge: conta a cor (2, 3 e 4 cores, com mais peixes e mais rápidos), a cor e o tamanho, a cor e o desenho (liso, riscas ou pintas), os três juntos e, no último, os peixes também mergulham e não se apanham debaixo de água |
| Torre de argolas | Pôr as argolas no pau, da maior para a mais pequena (uma argola mais pequena do que a que falta faz "oh-oh" e volta). No fim cai uma cabeça com cara no topo e a torre abana | 3 a 8 argolas com as cores do arco-íris, por ordem; 8 com as cores baralhadas; e 9 todas da mesma cor (só o tamanho ajuda) |
| Bolo | Fazer um bolo de anos com o animal amigo: arrastar o ovo, a farinha e o leite para a tigela, mexer com o dedo às voltas, tocar no forno, enfeitar o bolo com velas e cerejas e, depois da cantiga, soprar as velas (um toque em cada chama) | — |

**Pensar**

Também não há forma de perder: uma escolha errada faz um "oh-oh" brincalhão e a peça volta ao sítio. Mas carregar em tudo à sorte não compensa. Depois de cada erro o ecrã escurece um pouco e, durante 1,5 segundos, os toques não jogam. A festa com confetes e o presente só aparecem quando a ronda corre bem (senão há só um "ding"). Com erros a mais, a ronda recomeça, sem som de derrota. Nos pares (memória), errar faz parte do jogo: não há pausa nem recomeço, mas a festa só aparece com até um erro por carta.

| Desenho | Jogo | Níveis |
|---|---|---|
| Coelho e cenoura | Dar de comer: chega um animal com fome e pensa (num balão) na comida que quer. Arrastar essa comida da mesa até à boca: o animal come, "nham, nham", fica contente e chega outro. São 4 animais por ronda | 2, 3, 4, 5 e 6 comidas na mesa; depois o animal quer 2 comidas (6 e 8 na mesa) e, no último, 3 comidas entre 8, e o balão só as mostra no princípio (tocar no animal mostra-as outra vez) |
| Caixa de formas | Encaixar: arrastar cada peça para o buraco com a mesma forma. Os buracos são todos da mesma cor, por isso só a forma ajuda | 2, 3, 4 e 5 formas (círculo, quadrado, triângulo, estrela, coração); 6 com o losango; 8 com o hexágono, o pentágono e a lua; 6 e 8 formas em dois tamanhos (a pequena não serve no buraco grande); no último, formas parecidas (círculo, hexágono, pentágono, quadrado, losango, triângulo) em dois tamanhos |
| Cartas viradas | Jogo da memória: virar duas cartas; se forem iguais ficam abertas e o animal fala, se forem diferentes voltam a virar-se | 2, 3, 4, 6, 8, 10, 12 e 15 pares (no último também com objetos) |
| Porco e sombra | Sombras: descobrir qual das sombras é a do animal. São 4 perguntas por ronda | 2, 3 e 4 sombras; 4, 5 e 6 sombras inclinadas; nos dois últimos aparecem juntos animais com sombras parecidas e, no último, muito inclinadas |
| Quebra-cabeças | Montar a imagem de um animal arrastando as peças para o tabuleiro, que mostra a sombra do animal e as linhas das peças | 2, 3, 4, 6, 8 e 9 peças; 12 peças sem a sombra; e 16 peças sem a sombra nem as linhas |

- **Presentes**: brincar vai enchendo uma reserva invisível (balões rebentados, animais encontrados, desenhos, canções, rondas dos jogos de pensar). Quando enche, cai um presente no ecrã; um toque abre-o e sai um autocolante novo para a caderneta. O primeiro chega depressa e os seguintes vão demorando um pouco mais. Com a caderneta cheia continuam a sair autocolantes. Quando há autocolantes novos, o desenho da categoria Brincar e o da caderneta brilham.
- **Mão de ajuda**: só nos menus. Quando a criança fica 3,5 segundos sem tocar, aparece uma mão a mostrar onde tocar. Dentro dos jogos não há mão de ajuda: a criança descobre sozinha.
- **Voltar**: o botão da casinha, no canto de cima, e o botão "voltar" do Android sobem um passo: do jogo para a sua categoria e da categoria para o ecrã principal.
- **Sair**: no ecrã principal, o "voltar" só fecha a app com dois toques seguidos (dentro de 2 segundos). Para a criança não sair para o resto do telemóvel, liga a opção **Afixar app** do Android (Definições › Segurança › Afixar app; o nome muda de marca para marca) antes de lhe dar o telemóvel.

**Atualizar sem desinstalar:** o Android só instala uma versão nova por cima da antiga se as duas forem assinadas com a mesma chave. Os dois workflows assinam sempre com a chave fixa de `assinatura/` (ver "Obter o APK"), por isso as versões seguintes instalam-se por cima, sem perder os níveis nem os autocolantes. As versões até à 0.5.0 foram assinadas com chaves temporárias: ao passar para a chave fixa, desinstala-se uma última vez.

Os desenhos e os sons, incluindo as vozes dos animais, são gerados por código, como no Setor Zero. O código está em `dedinho/`. Só partilha com o Setor Zero as interfaces de desenho e de preferências (`Gfx` e `Store`) e a chave de assinatura. Tem o seu próprio workflow (**Dedinho APK**, `.github/workflows/dedinho.yml`), que publica a Release `dedinho-v<versão>` sem mexer no link "latest" do Setor Zero.

```bash
mkdir -p build/dedinho
javac -encoding UTF-8 -d build/dedinho src/pt/setorzero/core/Gfx.java src/pt/setorzero/core/Store.java test/DesktopGfx.java dedinho/src/pt/dedinho/core/*.java dedinho/test/*.java
java -Djava.awt.headless=true -cp build/dedinho pt.dedinho.core.DedinhoTest                    # "ALL PASS"
java -Djava.awt.headless=true -cp build/dedinho pt.dedinho.core.Capturas build/capturas-dedinho  # capturas PNG
KEYSTORE=assinatura/assinatura.jks KS_PASS=$(cat assinatura/palavra-passe.txt) bash dedinho/build.sh   # build/Dedinho.apk (precisa do Android SDK)
```
