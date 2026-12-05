package pt.setorzero.core;

import static pt.setorzero.core.Building.FORT;
import static pt.setorzero.core.Building.FACT_ROBOT;
import static pt.setorzero.core.Building.FACT_VEH;
import static pt.setorzero.core.Building.TURRET;
import static pt.setorzero.core.World.DIRT;
import static pt.setorzero.core.World.NEUTRAL;
import static pt.setorzero.core.World.ROCK;
import static pt.setorzero.core.World.TREE;
import static pt.setorzero.core.World.WATER;
import static pt.setorzero.core.World.BRIDGE;
import static pt.setorzero.core.World.ENEMY;
import static pt.setorzero.core.UnitType.BATEDOR;
import static pt.setorzero.core.UnitType.ATIRADOR;
import static pt.setorzero.core.UnitType.BAZUCA;
import static pt.setorzero.core.UnitType.JIPE;
import static pt.setorzero.core.UnitType.TANQUE;

/** Os níveis da campanha. */
public final class Level {
    interface Builder { void build(MapData m); }

    public final int idx;
    public final String name, brief;
    public final int theme, W, H, teams;
    public final float enemyProd;
    final UnitType[] playerExtra, enemyExtra, extra3, extra4;
    final Builder builder;
    /** Dica mostrada no início da partida, depois da apresentação (ou null). */
    public String tip;
    /** Coligação: as equipas do computador (2, 3 e 4) são aliadas e só têm um inimigo, o jogador. */
    public boolean coalition;
    /** Reforços por comboio: ondas de waveUnits chegam à bandeira de waveSector enquanto for do ciano. */
    int waveSector = -1;
    float waveEvery;
    UnitType[] waveUnits;
    /** Setor-chave em que a IA se concentra (Coroa de Ferro: a praça; Sinal Fantasma: a antena); -1 = nenhum. */
    public int keySector = -1;
    /** Coroa: segundos (somados) com o setor-chave para ganhar; 0 = sem esta vitória. */
    public float holdToWin;
    /** Noite: cada um só vê perto das suas unidades e edifícios. */
    public boolean night;
    /** Relíquias: capturas para ganhar; 0 = sem relíquias. */
    public int relicsToWin;
    /** Sinal: de quantos em quantos segundos a antena converte um robô inimigo; 0 = sem antena. */
    public float antennaEvery;
    /** Anel de fogo: primeiro pulso, intervalo entre pulsos e número de pulsos; 0 pulsos = sem fogo. */
    public float fireStart, fireEvery;
    public int firePulses;

    Level(int idx, String name, int theme, int W, int H, float enemyProd, String brief,
                  UnitType[] playerExtra, UnitType[] enemyExtra, Builder builder) {
        this(idx, name, theme, W, H, 2, enemyProd, brief, playerExtra, enemyExtra, null, null, builder);
    }

    Level(int idx, String name, int theme, int W, int H, int teams, float enemyProd, String brief,
                  UnitType[] playerExtra, UnitType[] enemyExtra, UnitType[] extra3, UnitType[] extra4, Builder builder) {
        this.idx = idx; this.name = name; this.theme = theme; this.W = W; this.H = H; this.teams = teams;
        this.enemyProd = enemyProd; this.brief = brief; this.playerExtra = playerExtra; this.enemyExtra = enemyExtra;
        this.extra3 = extra3; this.extra4 = extra4; this.builder = builder;
    }

    private static UnitType[] u(UnitType... t) { return t; }

    /** Define a dica do nível (usado na lista ALL: new Level(...).tip("...")). */
    Level tip(String t) {
        tip = t;
        return this;
    }

    /** Coroa: quem tiver o setor durante seconds segundos (somados) ganha. */
    Level crown(int sector, float seconds) {
        keySector = sector;
        holdToWin = seconds;
        return this;
    }

    /** Noite: nevoeiro de guerra (só se vê perto das próprias unidades e edifícios). */
    Level night() {
        night = true;
        return this;
    }

    /** Relíquias: cada base tem uma (MapData.relic); quem levar a do inimigo ao seu pedestal toWin vezes ganha. */
    Level relics(int toWin) {
        relicsToWin = toWin;
        return this;
    }

    /** Antena no setor: de every em every segundos, o dono do setor converte o robô inimigo mais perto dela. */
    Level antenna(int sector, float every) {
        keySector = sector;
        antennaEvery = every;
        return this;
    }

    /** Anel de fogo: a partir de start segundos, de every em every, a lava avança das bordas (pulses vezes). */
    Level fire(float start, float every, int pulses) {
        fireStart = start;
        fireEvery = every;
        firePulses = pulses;
        return this;
    }

    /** Joga-se a dois em rede? O convidado não simula: não lhe chegam a posse da coroa nem as relíquias. */
    public boolean versusOk() {
        return teams == 2 && holdToWin <= 0 && relicsToWin <= 0;
    }

    /** As equipas do computador lutam juntas contra o jogador. */
    Level coalition() {
        coalition = true;
        return this;
    }

    /**
     * Reforços por comboio: de every em every segundos em que o ciano tiver o setor, chega uma onda com as
     * unidades dadas à bandeira desse setor. Cada duas ondas trazem mais uma unidade (até 10); no fácil vêm
     * menos duas e no difícil mais duas.
     */
    Level waves(int sector, float every, UnitType... units) {
        waveSector = sector;
        waveEvery = every;
        waveUnits = units;
        return this;
    }

    public static final Level[] ALL = {
        new Level(0, "Vale das Bandeiras", TerrainArt.TEMPERATE, 48, 36, 1f,
            "Um vale tranquilo. Capturem as bandeiras e a fábrica de veículos do Vale Oeste.", null, null, m -> {
            m.sectors(3, 3, "Pedreira Norte", "Planalto Norte", "Base Ciano", "Vale Oeste", "Lago Central", "Vale Este",
                "Base Laranja", "Planalto Sul", "Pedreira Sul");
            m.dirtPatches(16, 7);
            m.rect(ROCK, 15, 1, 16, 5).rect(ROCK, 31, 6, 32, 10).rect(ROCK, 1, 11, 7, 12).rect(ROCK, 35, 11, 40, 12);
            m.blob(ROCK, 44.5f, 8.5f, 1.5f, 1.2f).blob(ROCK, 24.5f, 12.5f, 2f, 0.9f);
            m.blob(WATER, 22f, 2.5f, 3f, 1.4f).blob(WATER, 20.5f, 18.5f, 1.6f, 2.4f);
            m.blob(TREE, 12.5f, 9.5f, 1.3f, 1.1f).blob(TREE, 2.5f, 7.5f, 1.2f, 1.6f).blob(TREE, 28f, 2f, 1.2f, 1f)
                .blob(TREE, 2f, 20f, 1f, 1.5f).blob(TREE, 13f, 15.5f, 1.2f, 1.2f);
            m.flag(0, 8, 8).flag(1, 20, 7).flag(3, 9, 19).centerFlag(4);
            m.homes();
            m.place(FACT_ROBOT, 4, 3, NEUTRAL).place(TURRET, 25, 4, NEUTRAL).place(FACT_VEH, 4, 15, NEUTRAL).place(TURRET, 18, 13, NEUTRAL);
            m.vehicle(JIPE, 12, 4).vehicle(TANQUE, 28, 8).vehicle(JIPE, 17, 20);
        }).tip("Mais setores, fábricas mais rápidas. Um setor só é teu enquanto lá tiveres um robô!"),

        new Level(1, "Dunas de Ferro", TerrainArt.DESERT, 48, 36, 1f,
            "Deserto aberto: os jipes são rápidos aqui. Há tanques abandonados nas mesas.", null, null, m -> {
            m.sectors(3, 3, "Mesa Alta", "Duna Norte", "Base Ciano", "Poço Seco", "Oásis", "Garganta",
                "Base Laranja", "Duna Sul", "Mesa Baixa");
            m.dirtPatches(10, 21);
            m.blob(ROCK, 10, 6, 3, 2).blob(ROCK, 24, 9.5f, 2.2f, 1.4f).blob(ROCK, 6, 17, 1.5f, 3).blob(ROCK, 17, 14, 2, 1.2f);
            m.rect(ROCK, 30, 3, 31, 8);
            m.blob(WATER, 20, 15.5f, 1.6f, 1.2f).blob(WATER, 3.5f, 9.5f, 1.4f, 1f);
            m.blob(TREE, 22, 16.5f, 0.9f, 0.9f).blob(TREE, 5, 10, 0.8f, 0.8f).blob(TREE, 27, 4, 0.8f, 0.8f);
            m.flag(0, 7, 10).flag(1, 22, 6).flag(3, 11, 19).centerFlag(4);
            m.homes();
            m.place(FACT_VEH, 3, 2, NEUTRAL).place(FACT_ROBOT, 19, 2, NEUTRAL).place(TURRET, 12, 15, NEUTRAL);
            m.vehicle(TANQUE, 13, 9).vehicle(JIPE, 27, 13).vehicle(TANQUE, 4, 21);
        }),

        new Level(2, "Rio Partido", TerrainArt.TEMPERATE, 64, 36, 1f,
            "Um rio corta o mapa ao meio. Só há três pontes: controlem-nas.", null, null, m -> {
            m.sectors(4, 3, "Moinho", "Ponte Norte", "Margem Norte", "Base Ciano", "Bosque Oeste", "Vau",
                "Vau Este", "Bosque Este", "Base Laranja", "Margem Sul", "Ponte Sul", "Moinho Este");
            m.dirtPatches(14, 33);
            m.rect(WATER, 31, 1, 32, 34);
            m.blob(WATER, 30.5f, 10, 1.6f, 2.5f).blob(WATER, 33, 14, 1.4f, 2);
            m.bridge(29, 6, 34, 7).bridge(28, 17, 35, 18);
            m.noise(TREE, 0.72f, 3, 5);
            m.blob(ROCK, 12, 12, 3, 0.9f).blob(ROCK, 44, 6, 1.2f, 2.2f);
            m.flag(0, 8, 7).flag(1, 22, 8).flag(2, 40, 5).flag(4, 7, 19).flag(5, 23, 17);
            m.homes();
            m.place(FACT_ROBOT, 3, 2, NEUTRAL).place(FACT_VEH, 18, 2, NEUTRAL).place(TURRET, 26, 5, NEUTRAL)
                .place(TURRET, 25, 20, NEUTRAL).place(FACT_VEH, 3, 15, NEUTRAL);
            m.vehicle(TANQUE, 13, 4).vehicle(JIPE, 20, 21).vehicle(JIPE, 44, 9);
        }),

        new Level(3, "Passo Gelado", TerrainArt.SNOW, 48, 36, 1.05f,
            "Montanhas geladas com poucas passagens. Os canhões guardam o passo central.", null, null, m -> {
            m.sectors(3, 3, "Glaciar", "Cume Norte", "Base Ciano", "Lago Gelado", "Passo", "Vertente Este",
                "Base Laranja", "Cume Sul", "Gruta");
            m.dirtPatches(8, 41);
            m.line(ROCK, 2, 13, 14, 13, 2.4f).line(ROCK, 18, 4, 18, 11, 2.2f).line(ROCK, 26, 13, 30, 9, 2.4f)
                .line(ROCK, 33, 13, 38, 13, 2.2f);
            m.blob(ROCK, 9, 5, 2, 1.4f).blob(ROCK, 24, 14.5f, 1.4f, 1);
            m.blob(WATER, 7, 19, 2.6f, 1.8f).blob(WATER, 26, 3, 2.2f, 1.2f);
            m.noise(TREE, 0.74f, 2, 9);
            m.flag(0, 6, 9).flag(1, 23, 7).flag(3, 12, 18).centerFlag(4);
            m.homes();
            m.place(FACT_ROBOT, 3, 2, NEUTRAL).place(TURRET, 20, 15, NEUTRAL).place(FACT_VEH, 2, 22, NEUTRAL)
                .place(TURRET, 27, 4, NEUTRAL);
            m.vehicle(JIPE, 12, 3).vehicle(TANQUE, 13, 21);
        }),

        new Level(4, "Arquipélago", TerrainArt.TEMPERATE, 48, 36, 1.05f,
            "Ilhas ligadas por pontes estreitas. Quem controla as pontes controla o mapa.", null, null, m -> {
            m.sectors(3, 3, "Ilha do Farol", "Ilha Norte", "Base Ciano", "Ilha Oeste", "Ilha Central", "Ilha Este",
                "Base Laranja", "Ilha Sul", "Ilha do Cabo");
            m.dirtPatches(10, 51);
            m.rect(WATER, 14, 1, 17, 34).rect(WATER, 30, 1, 33, 17).rect(WATER, 1, 10, 13, 13).rect(WATER, 18, 10, 29, 13);
            m.blob(WATER, 9, 6, 1.5f, 1.2f).blob(WATER, 24, 19, 1.2f, 1);
            m.bridge(14, 5, 17, 6).bridge(14, 17, 17, 18).bridge(6, 10, 7, 13).bridge(23, 10, 24, 13).bridge(30, 6, 33, 7);
            m.blob(TREE, 4, 4, 1.4f, 1).blob(TREE, 25, 6, 1.2f, 1.2f).blob(TREE, 11, 20, 1.2f, 1.2f);
            m.flag(0, 6, 7).flag(1, 22, 6).flag(3, 9, 17).centerFlag(4);
            m.homes();
            m.place(FACT_VEH, 2, 2, NEUTRAL).place(TURRET, 18, 2, NEUTRAL).place(FACT_ROBOT, 2, 15, NEUTRAL)
                .place(TURRET, 19, 15, NEUTRAL);
            m.vehicle(JIPE, 11, 3).vehicle(TANQUE, 26, 3);
        }),

        new Level(5, "Cratera", TerrainArt.VOLCANO, 48, 36, 1.1f,
            "Rios de lava e uma cratera no centro. A entrada da cratera é apertada.", null, u(BATEDOR), m -> {
            m.sectors(3, 3, "Escória", "Fumarola", "Base Ciano", "Lava Oeste", "Cratera", "Lava Este",
                "Base Laranja", "Cinzas", "Basalto");
            m.dirtPatches(12, 61);
            for (int y = 1; y < 35; y++)
                for (int x = 1; x < 47; x++) {
                    float dx = x + 0.5f - 24, dy = (y + 0.5f - 18) * 1.2f;
                    float d = (float) Math.sqrt(dx * dx + dy * dy);
                    double a = Math.atan2(dy, dx);
                    boolean gap = Math.abs(Math.sin(a - Math.PI / 4)) < 0.3;
                    if (d > 5.5f && d < 7.3f && !gap) m.set(x, y, ROCK, false);
                }
            m.line(WATER, 2, 16, 12, 22, 1.6f).line(WATER, 20, 1, 26, 8, 1.4f);
            m.bridge(6, 17, 7, 20).bridge(22, 3, 24, 4);
            m.blob(ROCK, 8, 5, 2, 1.4f).blob(ROCK, 14, 27, 1.4f, 1.2f).blob(TREE, 3, 3, 1, 1).blob(TREE, 27, 13, 1, 1);
            m.flag(0, 6, 9).flag(1, 22, 9).flag(3, 3, 13).centerFlag(4);
            m.homes();
            m.place(FACT_ROBOT, 9, 1, NEUTRAL).place(FACT_VEH, 2, 19, NEUTRAL).place(TURRET, 22, 15, NEUTRAL);
            m.vehicle(TANQUE, 28, 4).vehicle(JIPE, 13, 15);
        }),

        new Level(6, "Cidade Fantasma", TerrainArt.CITY, 64, 36, 1.1f,
            "Ruas estreitas entre prédios em ruínas, e um canal que só se atravessa pelas pontes.", null, u(BATEDOR, BAZUCA), m -> {
            m.sectors(4, 3, "Estação", "Mercado", "Teatro", "Base Ciano", "Docas Oeste", "Praça",
                "Câmara", "Docas Este", "Base Laranja", "Teatro Sul", "Mercado Sul", "Estação Sul");
            java.util.Random r = new java.util.Random(71);
            for (int by = 2; by < 17; by += 5)
                for (int bx = 2; bx < 62; bx += 6)
                    if (r.nextFloat() < 0.62f) m.rect(ROCK, bx, by, bx + 3 - r.nextInt(2), by + 2);
            m.rect(WATER, 1, 17, 62, 18);
            m.bridge(8, 16, 9, 19).bridge(24, 16, 25, 19).bridge(38, 16, 39, 19);
            m.scatter(DIRT, 18, 0.6f, 1.3f, 72);
            m.flag(0, 10, 7).flag(1, 21, 10).flag(2, 37, 7).flag(4, 5, 14).flag(5, 21, 14);
            m.homes();
            m.place(FACT_VEH, 2, 11, NEUTRAL).place(FACT_ROBOT, 26, 2, NEUTRAL).place(TURRET, 28, 12, NEUTRAL)
                .place(TURRET, 42, 11, NEUTRAL);
            m.vehicle(TANQUE, 15, 5).vehicle(JIPE, 31, 9);
        }),

        new Level(7, "Floresta Negra", TerrainArt.TEMPERATE, 64, 36, 1.1f,
            "Floresta cerrada com trilhos estreitos. Os atiradores são preciosos aqui.", u(ATIRADOR), u(ATIRADOR, BATEDOR), m -> {
            m.sectors(4, 3, "Clareira", "Trilho Norte", "Serração", "Base Ciano", "Pântano", "Carvalhos",
                "Fetos", "Pântano Este", "Base Laranja", "Serração Sul", "Trilho Sul", "Clareira Este");
            m.noise(TREE, 0.5f, 2, 81);
            m.line(DIRT, 8, 8, 30, 8, 2).line(DIRT, 30, 8, 52, 6, 2).line(DIRT, 8, 8, 6, 17, 2).line(DIRT, 22, 8, 22, 17, 2)
                .line(DIRT, 38, 6, 40, 17, 2).line(DIRT, 6, 17, 32, 18, 2);
            m.blob(WATER, 12, 14, 2.4f, 1.4f).blob(WATER, 46, 13, 1.6f, 1.2f);
            m.flag(0, 8, 8).flag(1, 22, 8).flag(2, 40, 6).flag(4, 6, 17).flag(5, 22, 17);
            m.homes();
            m.place(FACT_ROBOT, 3, 2, NEUTRAL).place(FACT_VEH, 34, 9, NEUTRAL).place(TURRET, 26, 12, NEUTRAL)
                .place(FACT_ROBOT, 15, 2, NEUTRAL);
            m.vehicle(JIPE, 27, 4);
        }),

        new Level(8, "Mar de Areia", TerrainArt.DESERT, 64, 48, 1.15f,
            "O maior deserto. O inimigo começa com uma fábrica de veículos a mais.", null, u(TANQUE), m -> {
            m.sectors(4, 4, "Ruínas", "Duna Alta", "Poço", "Base Ciano", "Mesa Oeste", "Canyon", "Miragem", "Mesa Este",
                "Mesa Oeste Sul", "Miragem Sul", "Canyon Sul", "Mesa Este Sul", "Base Laranja", "Poço Sul", "Duna Baixa", "Ruínas Sul");
            m.dirtPatches(14, 91);
            m.scatter(ROCK, 10, 1, 2.4f, 92);
            m.line(ROCK, 20, 16, 30, 22, 2.2f).line(ROCK, 40, 14, 44, 20, 2);
            m.blob(WATER, 34, 8, 2, 1.3f).blob(WATER, 10, 20, 1.6f, 1.2f).blob(TREE, 36.5f, 9.5f, 0.8f, 0.8f);
            m.flag(0, 7, 7).flag(1, 22, 6).flag(2, 38, 5).flag(4, 8, 18).flag(5, 22, 19).flag(6, 37, 17).flag(7, 54, 20);
            m.homes();
            m.place(FACT_ROBOT, 3, 2, NEUTRAL).place(FACT_VEH, 26, 2, NEUTRAL).place(TURRET, 16, 13, NEUTRAL)
                .place(FACT_VEH, 2, 14, NEUTRAL).place(TURRET, 33, 20, NEUTRAL).place(FACT_ROBOT, 49, 14, NEUTRAL);
            m.placeOne(FACT_VEH, 60, 6, ENEMY);
            m.vehicle(TANQUE, 13, 9).vehicle(JIPE, 44, 10).vehicle(TANQUE, 28, 15);
        }),

        new Level(9, "Fortaleza Gelada", TerrainArt.SNOW, 48, 36, 1.15f,
            "A base ciana está muito bem defendida. Começam com dois tanques.", u(TANQUE, TANQUE), null, m -> {
            m.sectors(3, 3, "Fiorde", "Muralha", "Base Ciano", "Pinhal", "Lago Central", "Bastião",
                "Base Laranja", "Muralha Sul", "Fiorde Sul");
            m.dirtPatches(8, 101);
            m.rect(ROCK, 30, 1, 31, 7).rect(ROCK, 33, 12, 44, 13).rect(ROCK, 1, 12, 9, 13);
            m.blob(WATER, 24, 18, 2.4f, 1.6f).blob(WATER, 8, 6, 1.6f, 1.2f);
            m.noise(TREE, 0.7f, 2, 102);
            m.flag(0, 5, 8).flag(1, 22, 7).flag(3, 12, 18).flag(4, 24, 14);
            m.homes();
            m.place(FACT_VEH, 11, 2, NEUTRAL).place(TURRET, 18, 3, NEUTRAL).place(FACT_ROBOT, 2, 20, NEUTRAL)
                .place(TURRET, 15, 15, NEUTRAL);
            m.placeOne(TURRET, 34, 8, ENEMY).placeOne(TURRET, 44, 9, ENEMY).placeOne(TURRET, 37, 1, ENEMY);
            m.vehicle(JIPE, 3, 3);
        }),

        new Level(10, "Coração do Vulcão", TerrainArt.VOLCANO, 64, 48, 1.25f,
            "A batalha final. Rios de lava, pontes e um inimigo com mais tropas. Boa sorte, comandante.", u(TANQUE), u(TANQUE, BAZUCA, BATEDOR), m -> {
            m.sectors(4, 4, "Escória", "Fenda", "Obsidiana", "Base Ciano", "Rio de Fogo", "Caldeira", "Fumarolas", "Basalto",
                "Basalto Sul", "Fumarolas Sul", "Caldeira Sul", "Rio de Fogo Sul", "Base Laranja", "Obsidiana Sul", "Fenda Sul", "Escória Sul");
            m.dirtPatches(12, 111);
            m.line(WATER, 1, 22, 20, 20, 1.6f).line(WATER, 20, 20, 30, 12, 1.6f).line(WATER, 30, 12, 40, 1, 1.6f);
            m.bridge(9, 20, 10, 23).bridge(24, 15, 26, 17).bridge(35, 5, 37, 7);
            m.scatter(ROCK, 12, 1, 2, 112);
            m.blob(TREE, 14, 9, 1.2f, 1).blob(TREE, 44, 18, 1, 1.4f);
            m.flag(0, 7, 7).flag(1, 20, 7).flag(2, 42, 5).flag(4, 7, 17).flag(5, 22, 13).flag(6, 37, 18).flag(7, 54, 19);
            m.homes();
            m.place(FACT_ROBOT, 3, 2, NEUTRAL).place(FACT_VEH, 24, 2, NEUTRAL).place(TURRET, 15, 15, NEUTRAL)
                .place(FACT_VEH, 2, 13, NEUTRAL).place(TURRET, 41, 20, NEUTRAL).place(FACT_ROBOT, 49, 14, NEUTRAL);
            m.placeOne(TURRET, 50, 9, ENEMY);
            m.vehicle(TANQUE, 31, 8).vehicle(JIPE, 12, 11).vehicle(TANQUE, 44, 12);
        }),

        // Nível 12 (index 11): Labirinto Subterrâneo — túneis e uma câmara central fechada com 4 portões
        new Level(11, "Labirinto Subterrâneo", TerrainArt.SNOW, 64, 48, 4, 1.1f,
            "Túneis de rocha. A câmara central tem duas fábricas e só se entra pelos portões.",
            null, null, null, null, m -> {
            m.sectors(4, 4,
                "Base Verde (N-O)", "Túnel Norte", "Caverna Nordeste", "Base Ciano (N-E)",
                "Corredor Oeste", "Câmara Oeste", "Câmara Norte", "Túnel Leste",
                "Galeria Sul", "Câmara Sul", "Câmara Este", "Galeria Leste",
                "Base Laranja (S-O)", "Túnel Sul", "Caverna Sudoeste", "Base Roxo (S-E)");
            m.dirtPatches(10, 121);
            // paredes por baixo/cima das bases: só se sai para o lado do centro
            rect4(m, ROCK, 2, 14, 12, 15);
            // paredes entre as bases e os túneis do norte/sul
            rect4(m, ROCK, 18, 1, 19, 8);
            // pilares de rocha nos túneis
            blob4(m, ROCK, 15.5f, 21.5f, 1.4f, 1.6f);
            blob4(m, ROCK, 26f, 9f, 1.6f, 1.2f);
            // câmara central: muralha com um portão de cada lado, em cata-vento
            m.rect(ROCK, 22, 16, 25, 17).rect(ROCK, 28, 16, 41, 17);
            m.rect(ROCK, 22, 18, 23, 25).rect(ROCK, 22, 28, 23, 29);
            corners(m, FACT_ROBOT);
            pairFlags(m, new int[][]{{1, 24, 6}, {2, 39, 6}, {4, 8, 19}, {7, 55, 19}, {5, 29, 19}, {6, 38, 23}});
            m.place(FACT_VEH, 25, 20, NEUTRAL).place(FACT_ROBOT, 35, 19, NEUTRAL).place(TURRET, 30, 22, NEUTRAL);
            m.vehicle(TANQUE, 31, 10).vehicle(JIPE, 9, 23);
        }),

        // Nível 13 (index 12): Fortaleza Aérea — quatro plataformas e uma praça central, separadas por canais
        new Level(12, "Fortaleza Aérea", TerrainArt.CITY, 64, 48, 4, 1.15f,
            "Canais separam as plataformas. Cada base tem uma só ponte para a praça central.",
            u(JIPE, ATIRADOR), u(JIPE, ATIRADOR), u(JIPE, ATIRADOR), u(JIPE, ATIRADOR), m -> {
            m.sectors(4, 4,
                "Base Verde (N-O)", "Plataforma Norte", "Torre Nordeste", "Base Ciano (N-E)",
                "Ponte Oeste", "Praça Oeste", "Praça Norte", "Ponte Leste",
                "Elevador Sul", "Praça Sul", "Praça Este", "Passadiço Leste",
                "Base Laranja (S-O)", "Torre Sudoeste", "Plataforma Sul", "Base Roxo (S-E)");
            m.dirtPatches(10, 131);
            // canais em cruz que separam as quatro plataformas
            m.rect(WATER, 1, 22, 23, 25).rect(WATER, 30, 1, 33, 15);
            // canal à volta da praça central
            m.rect(WATER, 24, 16, 39, 17).rect(WATER, 24, 18, 25, 29);
            // pontes entre plataformas (uma em cada braço da cruz)
            m.bridge(8, 22, 9, 25).bridge(30, 8, 33, 9);
            // uma ponte para a praça por plataforma (cata-vento)
            m.bridge(35, 16, 36, 17).bridge(24, 19, 25, 20);
            // prédios em ruínas
            blob4(m, ROCK, 20f, 6f, 1.6f, 1.2f);
            blob4(m, ROCK, 14f, 18f, 1.2f, 1.2f);
            corners(m, FACT_VEH);
            pairFlags(m, new int[][]{{1, 22, 10}, {2, 40, 5}, {4, 7, 17}, {7, 55, 16}, {5, 30, 23}, {6, 36, 23}});
            m.place(FACT_ROBOT, 27, 20, NEUTRAL).place(FACT_ROBOT, 33, 19, NEUTRAL);
            m.place(TURRET, 11, 19, NEUTRAL).place(TURRET, 26, 9, NEUTRAL);
            m.vehicle(JIPE, 20, 13).vehicle(TANQUE, 44, 12);
        }),

        // Nível 14 (index 13): Labirinto de Espelhos — losango central com 4 entradas e funis diagonais
        new Level(13, "Labirinto de Espelhos", TerrainArt.DESERT, 64, 48, 4, 1.25f,
            "Paredes em diagonal desviam os ataques. O losango central abre ao meio de cada lado.",
            u(BATEDOR, BAZUCA), u(BATEDOR, BAZUCA), u(BATEDOR, BAZUCA), u(BATEDOR, BAZUCA), m -> {
            m.sectors(4, 4,
                "Base Verde (N-O)", "Espelho Norte", "Reflexo Nordeste", "Base Ciano (N-E)",
                "Câmara Oeste", "Sala dos Espelhos", "Câmara Central", "Câmara Leste",
                "Reflexo Sul", "Labirinto Oeste", "Centro Ilusório", "Labirinto Leste",
                "Base Laranja (S-O)", "Espelho Sul", "Reflexo Sudoeste", "Base Roxo (S-E)");
            m.dirtPatches(14, 141);
            // losango central: paredes em diagonal com uma abertura no meio de cada lado
            m.line(ROCK, 20, 24, 24.2f, 21.2f, 1.8f).line(ROCK, 27.8f, 18.8f, 32, 16, 1.8f);
            m.line(ROCK, 32, 16, 36.2f, 18.8f, 1.8f).line(ROCK, 39.8f, 21.2f, 44, 24, 1.8f);
            // funis diagonais à saída das bases
            line4(m, ROCK, 18, 3, 24, 12, 1.8f);
            line4(m, ROCK, 4, 27, 12, 31, 1.6f);
            // espelhos soltos
            blob4(m, ROCK, 14f, 20f, 1f, 1.5f);
            blob4(m, ROCK, 31.5f, 7f, 1.2f, 1f);
            corners(m, FACT_ROBOT);
            pairFlags(m, new int[][]{{1, 25, 5}, {2, 39, 5}, {4, 9, 17}, {7, 54, 17}, {5, 27, 23}, {6, 35, 21}});
            m.place(FACT_VEH, 29, 21, NEUTRAL).place(FACT_ROBOT, 6, 20, NEUTRAL);
            m.vehicle(JIPE, 31, 11).vehicle(TANQUE, 4, 24);
        }),

        // Nível 15 (index 14): Cerco à Cidadela — começas com pouco contra uma cidadela entrincheirada atrás de uma
        // muralha. O portão é uma ponte batida por 4 canhões; as brechas nas pontas da muralha não têm canhões.
        new Level(14, "Cerco à Cidadela", TerrainArt.TEMPERATE, 64, 48, 1f,
            "A cidadela guarda o portão com canhões. Contorna a muralha pelas brechas dos flancos.", null, null, m -> {
            m.sectors(4, 4, "Celeiro", "Moinho Norte", "Torre de Vigia", "Cidadela",
                "Brecha Oeste", "Portão Oeste", "Portão Este", "Muralha Este",
                "Vale Oeste", "Trincheira Oeste", "Trincheira Este", "Brecha Este",
                "Acampamento", "Moinho Sul", "Campos do Sul", "Quinta Este");
            m.dirtPatches(12, 151);
            // muralha em escada do canto N-O ao canto S-E; as brechas nas pontas (x1-4 e x59-62) são os flancos
            m.rect(ROCK, 5, 14, 21, 15).rect(ROCK, 20, 16, 21, 24).rect(ROCK, 22, 23, 41, 24);
            // fosso dos dois lados do troço central, atravessado pelo portão (uma ponte)
            m.rect(WATER, 22, 21, 41, 22);
            m.bridge(30, 21, 33, 26);
            // bosques e rochedos
            m.blob(TREE, 12, 25, 2.2f, 1.4f).blob(TREE, 30, 42, 2f, 1.2f).blob(TREE, 3, 30, 1.2f, 1.6f);
            m.blob(ROCK, 45, 39, 1.4f, 1f);
            m.flag(0, 12, 7).flag(1, 23, 6).flag(2, 39, 6).flag(4, 8, 19).flag(5, 25, 13).flag(6, 39, 13)
                .flag(7, 55, 18);
            m.homes();
            // fábrica de veículos neutra, só do lado laranja, perto da brecha este
            m.placeOne(FACT_VEH, 55, 43, NEUTRAL);
            // canhões só do lado ciano: bateria do portão e guarda da cidadela
            m.placeOne(TURRET, 26, 17, ENEMY).placeOne(TURRET, 29, 15, ENEMY).placeOne(TURRET, 33, 15, ENEMY)
                .placeOne(TURRET, 36, 17, ENEMY).placeOne(TURRET, 53, 2, ENEMY).placeOne(TURRET, 61, 7, ENEMY);
            // jipes abandonados nos caminhos dos flancos
            m.vehicle(JIPE, 3, 26).vehicle(JIPE, 46, 44);
            // o ciano começa com a cidadela, os setores da bateria do portão e o forte reforçado, mas só com uma
            // guarnição; o laranja só com o acampamento, uma fábrica e poucas tropas
            m.own(ENEMY, 5, 6);
            m.start(World.PLAYER, BATEDOR, ATIRADOR, BAZUCA, JIPE);
            m.start(ENEMY, BATEDOR, ATIRADOR, BAZUCA);
            m.fortHp(ENEMY, 1.5f);
        }).tip("Quem toca na bandeira fica com os canhões do setor. Ataca a bateria do portão por trás!"),

        // Nível 16 (index 15): Linha de Abastecimento — um comboio traz reforços ciano à estação, mesmo ao lado da tua
        // base, enquanto o ciano a tiver. As ondas crescem: corta a linha cedo.
        new Level(15, "Linha de Abastecimento", TerrainArt.DESERT, 64, 48, 1.3f,
            "Comboios trazem reforços ciano à estação. Corta a linha antes que as ondas cresçam.",
            null, u(TANQUE), m -> {
            m.sectors(4, 4, "Estação", "Carris Norte", "Oásis Norte", "Base Ciano",
                "Desfiladeiro", "Dunas Altas", "Mesa", "Poço",
                "Poço Sul", "Mesa Sul", "Dunas Baixas", "Desfiladeiro Sul",
                "Base Laranja", "Oásis Sul", "Carris Sul", "Estação Velha");
            m.dirtPatches(14, 171);
            // a via férrea que chega à estação (e à velha, no canto oposto)
            m.bridge(1, 5, 10, 5);
            // desfiladeiro entre a estação e a tua base: uma só passagem
            m.rect(ROCK, 1, 18, 9, 19).rect(ROCK, 12, 18, 17, 19);
            m.blob(ROCK, 28, 22, 3, 2).blob(ROCK, 44, 12, 2, 1.4f);
            m.scatter(ROCK, 7, 1, 1.8f, 172);
            m.blob(WATER, 40, 5, 1.6f, 1.1f).blob(TREE, 42.5f, 6.5f, 0.8f, 0.8f);
            m.flag(0, 11, 7).flag(1, 24, 5).flag(2, 36, 7).flag(4, 6, 14).flag(5, 22, 15).flag(6, 39, 17)
                .flag(7, 55, 18);
            m.homes();
            m.place(FACT_VEH, 24, 9, NEUTRAL).place(FACT_ROBOT, 9, 29, NEUTRAL);
            // canhões ciano na estação e na passagem do desfiladeiro
            m.placeOne(TURRET, 5, 9, ENEMY).placeOne(TURRET, 13, 2, ENEMY).placeOne(TURRET, 14, 8, ENEMY);
            m.placeOne(TURRET, 13, 15, ENEMY);
            m.vehicle(JIPE, 20, 30).vehicle(TANQUE, 30, 13);
            m.own(ENEMY, 0, 4);
        }).waves(0, 40, BATEDOR, BAZUCA, ATIRADOR, TANQUE, BATEDOR)
            .tip("Toca na bandeira da estação: os canhões dela passam para ti e os comboios param."),

        // Nível 17 (index 16): Último Bastião — o cercado és tu. Planalto rodeado por um rio gelado com duas pontes,
        // e o ciano começa com o resto do mapa e fábricas encostadas às tuas pontes.
        new Level(16, "Último Bastião", TerrainArt.SNOW, 64, 48, 0.7f,
            "Estás cercado no planalto. Aguenta nas pontes e rompe o cerco antes que te esmaguem.",
            null, u(TANQUE, TANQUE), m -> {
            m.sectors(4, 4, "Glaciar Norte", "Pinhal Alto", "Planalto Ciano", "Base Ciano",
                "Margem Norte", "Acampamento Oeste", "Ponte Ciano", "Muralha de Gelo",
                "Planalto Norte", "Vau", "Acampamento Este", "Margem Este",
                "Base Laranja", "Planalto Sul", "Pinhal Baixo", "Glaciar Sul");
            m.dirtPatches(10, 161);
            // rio gelado em L que fecha o planalto laranja (e o ciano, no canto oposto)
            m.rect(WATER, 1, 26, 27, 27).rect(WATER, 26, 28, 27, 46);
            // as duas únicas pontes de cada planalto
            m.bridge(7, 26, 10, 27).bridge(26, 37, 27, 40);
            // bosques e rochedos soltos, longe dos caminhos para as pontes
            m.blob(TREE, 4, 4, 2, 1.4f).blob(TREE, 20, 2.5f, 2.4f, 1.2f).blob(TREE, 46, 15, 1.6f, 1.6f)
                .blob(TREE, 14, 33, 1.4f, 1.2f).blob(TREE, 3, 44, 1.2f, 1.6f);
            m.blob(ROCK, 14, 9, 2, 1.2f).blob(ROCK, 30, 12, 1.4f, 2f);
            m.flag(0, 8, 6).flag(1, 24, 6).flag(4, 8, 19).flag(5, 22, 18).flag(6, 33, 16).flag(7, 55, 16)
                .flag(2, 41, 3);
            m.homes();
            // fábrica de veículos dentro de cada planalto
            m.place(FACT_VEH, 17, 44, NEUTRAL);
            // fábricas à saída das pontes: do ciano no início, o prémio de quem romper o cerco
            m.place(FACT_ROBOT, 33, 30, NEUTRAL).place(FACT_VEH, 6, 21, NEUTRAL);
            // dois canhões a guardar cada ponte do planalto laranja (o ciano não precisa: tem o mapa todo)
            m.placeOne(TURRET, 5, 30, World.PLAYER).placeOne(TURRET, 11, 30, World.PLAYER)
                .placeOne(TURRET, 21, 35, World.PLAYER).placeOne(TURRET, 23, 42, World.PLAYER);
            m.vehicle(TANQUE, 30, 44).vehicle(JIPE, 3, 23);
            // os sitiantes: dois acampamentos ciano à saída das pontes
            m.army(ENEMY, 9, 21, TANQUE, BAZUCA, ATIRADOR, BATEDOR, BATEDOR);
            m.army(ENEMY, 31, 35, TANQUE, BAZUCA, ATIRADOR, BATEDOR, BATEDOR);
            // o laranja só tem o planalto; o ciano tem tudo o resto
            m.own(World.PLAYER, 8, 13);
            m.own(ENEMY, 0, 1, 2, 4, 5, 6, 7, 9, 10, 11, 14, 15);
        }).tip("As fábricas à saída das pontes são do ciano. Toma-as e a produção dele cai a pique."),

        // Nível 18 (index 17): Três Contra Um — os outros três exércitos são aliados e só têm um alvo: tu.
        new Level(17, "Três Contra Um", TerrainArt.VOLCANO, 64, 48, 4, 0.6f,
            "Ciano, verde e roxo aliaram-se contra ti. Para vencer, os três fortes têm de cair.",
            u(TANQUE, BAZUCA, ATIRADOR), null, null, null, m -> {
            m.sectors(4, 4,
                "Base Verde (N-O)", "Escória Norte", "Fenda Norte", "Base Ciano (N-E)",
                "Rio de Fogo Oeste", "Caldeira Oeste", "Caldeira Norte", "Rio de Fogo Este",
                "Basalto Oeste", "Caldeira Sul", "Caldeira Este", "Basalto Este",
                "Base Laranja (S-O)", "Fenda Sul", "Escória Sul", "Base Roxo (S-E)");
            m.dirtPatches(12, 181);
            // cada base fica numa caldeira fechada por lava, com uma ponte para o lado e outra para o centro
            rect4(m, WATER, 1, 14, 18, 15);
            rect4(m, WATER, 18, 1, 19, 13);
            rect4(m, BRIDGE, 8, 14, 9, 15);
            rect4(m, BRIDGE, 18, 6, 19, 7);
            // lago de lava no centro e rochas
            m.blob(WATER, 32, 24, 3.2f, 2.4f);
            blob4(m, ROCK, 26f, 19f, 1.4f, 1.2f);
            blob4(m, ROCK, 10f, 21f, 1.2f, 1.6f);
            corners(m, FACT_ROBOT);
            pairFlags(m, new int[][]{{1, 25, 6}, {2, 38, 6}, {4, 6, 20}, {7, 57, 20}, {5, 23, 15}, {6, 40, 15}});
            m.place(FACT_VEH, 24, 22, NEUTRAL).place(FACT_ROBOT, 36, 18, NEUTRAL);
            m.vehicle(TANQUE, 31, 18).vehicle(JIPE, 14, 24);
            // dois canhões a mais na caldeira laranja, à saída das pontes
            m.placeOne(TURRET, 14, 35, World.PLAYER).placeOne(TURRET, 14, 40, World.PLAYER);
        }).coalition().tip("Os três atacam ao mesmo tempo. Defende as pontes da tua caldeira e derruba-os um a um."),

        // Nível 19 (index 18): Coroa de Ferro — ganha quem segurar a praça central 4 minutos (somados, e só sem
        // inimigos lá dentro), não quem destruir o forte. A praça é aberta, com um pilar em cada canto.
        new Level(18, "Coroa de Ferro", TerrainArt.CITY, 48, 36, 1f,
            "Ganha quem segurar a Praça da Coroa 4 minutos, somados. Com inimigos lá, o tempo para.", null, null, m -> {
            m.sectors(3, 3, "Bairro Norte", "Avenida Norte", "Base Ciano", "Mercado Oeste", "Praça da Coroa",
                "Mercado Este", "Base Laranja", "Avenida Sul", "Bairro Sul");
            m.scatter(DIRT, 10, 0.8f, 1.8f, 191);
            // praça aberta, só com um pilar em cada canto: entra-se por todos os lados
            rect4(m, ROCK, 16, 11, 18, 13);
            rect4(m, ROCK, 19, 15, 19, 15);
            // quarteirões em ruínas
            rect4(m, ROCK, 3, 2, 5, 4);
            rect4(m, ROCK, 10, 13, 11, 14);
            m.blob(ROCK, 20, 6, 1.4f, 1).blob(ROCK, 9, 22, 1.2f, 1.4f);
            m.flag(0, 7, 8).flag(1, 24, 4).flag(3, 5, 18).centerFlag(4);
            m.homes();
            m.place(FACT_VEH, 2, 14, NEUTRAL).place(FACT_ROBOT, 12, 2, NEUTRAL);
            m.vehicle(JIPE, 13, 8).vehicle(TANQUE, 20, 30);
        }).crown(4, 240).tip("Basta ter um robô na praça para o tempo contar. Para o travar, elimina os do inimigo."),

        // Nível 20 (index 19): Noite Sem Lua — nevoeiro de guerra: só se vê perto das próprias tropas e edifícios.
        new Level(19, "Noite Sem Lua", TerrainArt.TEMPERATE, 64, 48, 1.05f,
            "Noite cerrada: só vês perto das tuas tropas e edifícios. Os disparos denunciam o inimigo.", null, null, m -> {
            m.sectors(4, 4, "Clareira Norte", "Charneca", "Pinhal Escuro", "Base Ciano",
                "Lagoa Oeste", "Mata Velha", "Encruzilhada", "Ribeiro Este",
                "Ribeiro Oeste", "Encruzilhada Sul", "Mata Nova", "Lagoa Este",
                "Base Laranja", "Pinhal Baixo", "Charneca Sul", "Clareira Sul");
            m.dirtPatches(14, 201);
            // matas que dividem o mapa em trilhos
            m.blob(TREE, 14, 12, 3, 2).blob(TREE, 26, 7, 2.4f, 1.6f).blob(TREE, 40, 15, 3, 2)
                .blob(TREE, 22, 20, 2.2f, 2.6f).blob(TREE, 8, 26, 2, 1.4f).blob(TREE, 33, 4, 1.6f, 1.2f);
            m.blob(WATER, 6, 18, 1.8f, 1.4f).blob(WATER, 30, 15, 1.4f, 1.2f);
            m.flag(0, 8, 6).flag(1, 22, 5).flag(2, 38, 8).flag(4, 7, 15).flag(5, 25, 15).flag(6, 39, 20)
                .flag(7, 55, 18);
            m.homes();
            m.place(FACT_VEH, 17, 15, NEUTRAL).place(FACT_ROBOT, 44, 9, NEUTRAL);
            m.vehicle(JIPE, 11, 9).vehicle(TANQUE, 30, 21);
        }).night().tip("Espalha batedores como sentinelas: o que eles veem, tu vês."),

        // Nível 21 (index 20): Roubo da Relíquia — captura a bandeira: leva a relíquia ciano ao teu pedestal.
        new Level(20, "Roubo da Relíquia", TerrainArt.DESERT, 64, 36, 1f,
            "Rouba a relíquia ciano e leva-a ao teu pedestal. Três entregas ganham.", null, null, m -> {
            m.sectors(4, 3, "Templo Norte", "Dunas Norte", "Oásis", "Base Ciano",
                "Ravina Oeste", "Cruzamento", "Cruzamento Este", "Ravina Este",
                "Base Laranja", "Oásis Sul", "Dunas Sul", "Templo Sul");
            m.dirtPatches(12, 211);
            // duas cristas dividem o mapa em três corredores
            m.rect(ROCK, 14, 11, 30, 12).rect(ROCK, 38, 6, 40, 10);
            m.blob(ROCK, 31.5f, 17.5f, 2, 1.4f).blob(ROCK, 8, 5, 1.6f, 1.2f);
            m.blob(WATER, 44, 4, 1.6f, 1).blob(TREE, 46, 5.5f, 0.8f, 0.8f);
            m.flag(0, 7, 8).flag(1, 22, 5).flag(2, 36, 4).flag(4, 8, 16).flag(5, 24, 15);
            m.homes();
            // os pedestais ficam dentro da base, mas fora do alcance do forte e do canhão
            m.relic(ENEMY, 50, 9);
            m.place(FACT_VEH, 19, 2, NEUTRAL).place(FACT_ROBOT, 3, 13, NEUTRAL);
            m.vehicle(JIPE, 26, 8).vehicle(JIPE, 12, 14);
        }).relics(3).tip("Só pontuas com a tua relíquia em casa. Quem a leva anda devagar: escolta-o."),

        // Nível 22 (index 21): Sinal Fantasma — a antena no centro converte robôs inimigos para quem a dominar.
        new Level(21, "Sinal Fantasma", TerrainArt.SNOW, 48, 36, 1f,
            "Quem dominar a antena converte, a cada 20 s, o robô inimigo mais perto dela.", null, null, m -> {
            m.sectors(3, 3, "Pico Norte", "Colo Norte", "Base Ciano", "Vertente Oeste", "Antena",
                "Vertente Este", "Base Laranja", "Colo Sul", "Pico Sul");
            m.dirtPatches(8, 221);
            // serra à volta da antena, com dois colos
            m.line(ROCK, 15, 10, 21, 10, 1.8f).line(ROCK, 27, 10, 33, 13, 1.8f).line(ROCK, 14, 13, 14, 18, 1.8f);
            m.blob(ROCK, 6, 10, 2, 1.2f).blob(ROCK, 30, 4, 1.6f, 1.2f);
            m.blob(WATER, 9, 20, 1.6f, 1.2f);
            m.blob(TREE, 29, 2, 1.6f, 1).blob(TREE, 4, 28, 1.2f, 1.4f).blob(TREE, 36, 21, 1.2f, 1);
            m.flag(0, 7, 6).flag(1, 24, 5).flag(3, 6, 15).centerFlag(4);
            m.homes();
            m.place(FACT_VEH, 2, 22, NEUTRAL).place(TURRET, 19, 3, NEUTRAL);
            m.vehicle(JIPE, 12, 5).vehicle(TANQUE, 24, 28);
        }).antenna(4, 20).tip("Ataca a antena com tudo de uma vez: às pinguinhas, as tuas tropas mudam de lado."),

        // Nível 23 (index 22): Anel de Fogo — a lava avança das bordas, as bases ardem e a batalha acaba no centro.
        new Level(22, "Anel de Fogo", TerrainArt.VOLCANO, 64, 48, 1f,
            "A lava avança das bordas e as bases vão arder. Leva o exército para o centro.", null, null, m -> {
            m.sectors(4, 4, "Escória Norte", "Fumarola", "Cinzas", "Base Ciano",
                "Basalto Oeste", "Coração Oeste", "Coração Norte", "Basalto Este",
                "Basalto Sul", "Coração Sul", "Coração Este", "Basalto Leste",
                "Base Laranja", "Cinzas Sul", "Fumarola Sul", "Escória Sul");
            m.dirtPatches(12, 231);
            m.blob(ROCK, 14, 10, 2, 1.4f).blob(ROCK, 26, 6, 1.4f, 2).blob(ROCK, 44, 14, 2, 1.2f)
                .blob(ROCK, 31.5f, 23.5f, 1.4f, 1);
            m.line(WATER, 8, 18, 14, 22, 1.4f).line(WATER, 36, 4, 40, 8, 1.4f);
            m.flag(0, 7, 6).flag(1, 21, 6).flag(2, 39, 4).flag(4, 7, 17).flag(5, 28, 20).flag(6, 35, 21)
                .flag(7, 55, 17);
            m.homes();
            // fábricas no coração do mapa: as últimas a arder
            m.place(FACT_VEH, 26, 17, NEUTRAL).place(FACT_ROBOT, 36, 17, NEUTRAL).place(FACT_ROBOT, 12, 3, NEUTRAL);
            m.vehicle(TANQUE, 24, 12).vehicle(JIPE, 9, 13);
        }).fire(240, 60, 18).tip("O retângulo seguro pisca antes de cada avanço. As fábricas do centro ardem por último."),
    };

    // ---------------------------------------------------------------- ajudantes dos níveis de 4 equipas

    /**
     * Bases dos níveis de 4 equipas (64×48, setores 4×4 de 16×12 quadrículas): forte, fábrica baseFact e canhão
     * em cada canto, simétricos em X e em Y, e a bandeira de cada base.
     * Equipas: 1 laranja S-O (setor 12), 2 ciano N-E (setor 3), 3 verde N-O (setor 0), 4 roxo S-E (setor 15).
     */
    static void corners(MapData m, int baseFact) {
        int[][] corners = {{1, 0, 1}, {2, 1, 0}, {3, 0, 0}, {4, 1, 1}}; // equipa, direita?, em baixo?
        for (int[] c : corners) {
            boolean right = c[1] == 1, bottom = c[2] == 1;
            placeCorner(m, FORT, 6, 5, right, bottom, c[0]);
            placeCorner(m, baseFact, 10, 8, right, bottom, c[0]);
            placeCorner(m, TURRET, 4, 10, right, bottom, c[0]);
        }
        pairFlags(m, new int[][]{{0, 12, 4}, {3, 51, 4}});
    }

    /** Edifício de canto: (tx, ty) é a posição no canto superior esquerdo; os outros cantos são espelhos. */
    private static void placeCorner(MapData m, int kind, int tx, int ty, boolean right, boolean bottom, int team) {
        int x = right ? m.W - tx - MapData.tw(kind) : tx;
        int y = bottom ? m.H - ty - MapData.th(kind) : ty;
        m.placeTeam(kind, x, y, team);
    }

    /** Bandeiras {setor, x, y}; cada uma é espelhada (rotação de 180°) no setor oposto. */
    static void pairFlags(MapData m, int[][] flags) {
        int n = m.w.sectors.length;
        for (int[] f : flags) {
            m.flagTeam(f[0], f[1], f[2]);
            m.flagTeam(n - 1 - f[0], m.W - 1 - f[1], m.H - 1 - f[2]);
        }
    }

    /** Retângulo com simetria em X e em Y (o espelho horizontal, mais a rotação de 180° de MapData). */
    static void rect4(MapData m, int code, int x0, int y0, int x1, int y1) {
        m.rect(code, x0, y0, x1, y1).rect(code, m.W - 1 - x1, y0, m.W - 1 - x0, y1);
    }

    static void blob4(MapData m, int code, float cx, float cy, float rx, float ry) {
        m.blob(code, cx, cy, rx, ry).blob(code, m.W - cx, cy, rx, ry);
    }

    static void line4(MapData m, int code, float x0, float y0, float x1, float y1, float width) {
        m.line(code, x0, y0, x1, y1, width).line(code, m.W - x0, y0, m.W - x1, y1, width);
    }

    World build(World w, int difficulty, boolean versus) {
        MapData m = new MapData(w);
        builder.build(m);
        if (teams == 4) {
            m.finish4(playerExtra, enemyExtra, extra3, extra4, difficulty);
        } else if (versus) {
            m.finish(null, null, 1);
        } else {
            m.finish(playerExtra, enemyExtra, difficulty);
        }
        return w;
    }
}
