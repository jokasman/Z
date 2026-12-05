package pt.setorzero.core;

import java.util.ArrayDeque;
import java.util.ArrayList;

/** Testes da lógica: mapa ligado, captura, produção, ocupação de veículos e partidas IA contra IA. */
public final class SimTest {
    static int fails = 0;

    static void check(boolean ok, String what) {
        if (!ok) { fails++; System.out.println("FALHOU: " + what); }
        else System.out.println("ok: " + what);
    }

    public static void main(String[] a) {
        connectivity();
        symmetry();
        capture();
        production();
        captureRules();
        boarding();
        combat();
        buildingCollision();
        sounds();
        fonts();
        minimap();
        restartLock();
        siege();
        hardLevels();
        specialLevels();
        matches();
        System.out.println(fails == 0 ? "ALL PASS" : fails + " FALHAS");
        if (fails > 0) System.exit(1);
    }

    static boolean[] reach(World w, float x, float y) {
        boolean[] seen = new boolean[w.W * w.H];
        int s = ((int) (y / World.TILE)) * w.W + (int) (x / World.TILE);
        ArrayDeque<Integer> q = new ArrayDeque<>();
        seen[s] = true;
        q.add(s);
        while (!q.isEmpty()) {
            int n = q.poll();
            int nx = n % w.W, ny = n / w.W;
            int[][] d = {{1, 0}, {-1, 0}, {0, 1}, {0, -1}};
            for (int[] k : d) {
                int ax = nx + k[0], ay = ny + k[1];
                if (w.blockedTile(ax, ay)) continue;
                int m = ay * w.W + ax;
                if (seen[m]) continue;
                seen[m] = true;
                q.add(m);
            }
        }
        return seen;
    }

    static boolean at(World w, boolean[] seen, float x, float y) {
        return seen[((int) (y / World.TILE)) * w.W + (int) (x / World.TILE)];
    }

    static void connectivity() {
        for (Level L : Level.ALL) {
            World w = new World(1, 1, L);
            String n = "nível " + (L.idx + 1) + " (" + L.name + ")";
            
            // Para níveis de 4 equipes, verifica a acessibilidade para todas as equipes
            int bad = 0;
            if (L.teams == 4) {
                // Verifica a acessibilidade para cada equipe
                boolean[] allSeen = new boolean[w.W * w.H];
                for (int team = 1; team <= 4; team++) {
                    Unit start = null;
                    for (Unit u : w.units) if (u.team == team) { start = u; break; }
                    if (start != null) {
                        boolean[] seen = reach(w, start.x, start.y);
                        for (int i = 0; i < seen.length; i++) allSeen[i] |= seen[i];
                    }
                }
                
                // Verifica bandeiras
                for (Sector s : w.sectors)
                    if (!(at(w, allSeen, s.fx, s.fy) && !w.blockedTile((int) (s.fx / 32), (int) (s.fy / 32)))) { 
                        bad++; System.out.println("  bandeira inacessível: " + s.name); 
                    }
                    
                // Verifica edifícios
                for (Building b : w.buildings) {
                    if (b.isFactory()) {
                        if (!at(w, allSeen, b.doorX(), b.doorY())) { 
                            bad++; System.out.println("  porta inacessível: " + b.title() + " em " + b.sector.name); 
                        }
                    } else {
                        boolean any = false;
                        for (int y = b.ty - 1; y <= b.ty + b.th; y++)
                            for (int x = b.tx - 1; x <= b.tx + b.tw; x++)
                                if (!w.blockedTile(x, y) && allSeen[y * w.W + x]) any = true;
                        if (!any) { 
                            bad++; System.out.println("  inacessível: " + b.title() + " em " + b.sector.name); 
                        }
                    }
                }
            } else {
                // Comportamento original para níveis de 2 equipes
                Unit start = null;
                for (Unit u : w.units) if (u.team == World.PLAYER) { start = u; break; }
                boolean[] seen = reach(w, start.x, start.y);
                
                for (Sector s : w.sectors)
                    if (!(at(w, seen, s.fx, s.fy) && !w.blockedTile((int) (s.fx / 32), (int) (s.fy / 32)))) { 
                        bad++; System.out.println("  bandeira inacessível: " + s.name); 
                    }
                    
                for (Building b : w.buildings) {
                    if (b.isFactory()) {
                        if (!at(w, seen, b.doorX(), b.doorY())) { 
                            bad++; System.out.println("  porta inacessível: " + b.title() + " em " + b.sector.name); 
                        }
                    } else {
                        boolean any = false;
                        for (int y = b.ty - 1; y <= b.ty + b.th; y++)
                            for (int x = b.tx - 1; x <= b.tx + b.tw; x++)
                                if (!w.blockedTile(x, y) && seen[y * w.W + x]) any = true;
                        if (!any) { 
                            bad++; System.out.println("  inacessível: " + b.title() + " em " + b.sector.name); 
                        }
                    }
                }
                
                // Verifica unidades iniciais
                for (Unit u : w.units) {
                    if (!(at(w, seen, u.x, u.y) && w.freeCircle(u.x, u.y, u.radius * 0.9f))) { 
                        bad++; System.out.println("  unidade inicial presa: " + u.type.name); 
                    }
                }
            }
            
            // Verifica sobreposição de edifícios e posição no setor
            for (Building b : w.buildings) {
                for (Building o : w.buildings)
                    if (o != b && b.tx < o.tx + o.tw && o.tx < b.tx + b.tw && b.ty < o.ty + o.th && o.ty < b.ty + b.th) { 
                        bad++; System.out.println("  edifícios sobrepostos em " + b.sector.name); 
                    }
                if (b.sector == null || !b.sector.contains(b.x, b.y)) { 
                    bad++; System.out.println("  edifício fora do setor"); 
                }
            }
            
            // Verifica unidades em cima de edifícios
            for (Unit u : w.units) {
                for (Building b : w.buildings) {
                    if (u.x >= b.tx * World.TILE && u.x <= (b.tx + b.tw) * World.TILE &&
                        u.y >= b.ty * World.TILE && u.y <= (b.ty + b.th) * World.TILE) {
                        bad++; System.out.println("  unidade em cima do edifício " + b.title() + " em " + b.sector.name);
                    }
                }
            }
            
            check(w.sectors[w.sectors.length - (w.W / 16)].owner == World.PLAYER && w.sectors[w.W / 16 - 1].owner == World.ENEMY, n + ": bases nos cantos");
            int forts = 0;
            for (Building b : w.buildings) if (b.kind == Building.FORT) forts++;
            int expectedForts = L.teams == 4 ? 4 : 2;
            check(forts == expectedForts, n + ": " + (expectedForts == 4 ? "quatro fortes" : "dois fortes"));
            if (L.teams == 4) {
                int neutralFacts = 0;
                for (Building b : w.buildings)
                    if (b.isFactory() && b.sector != null && b.sector.owner == World.NEUTRAL) neutralFacts++;
                check(neutralFacts >= 4, n + ": fábricas nos setores intermédios (" + neutralFacts + " fábricas)");
            }
            check(bad == 0, n + ": tudo acessível e sem sobreposições");
            int mism = 0;
            for (int y = 0; y < w.H; y++)
                for (int x = 0; x < w.W; x++)
                    if (w.blockedTile(x, y) != w.blockedTile(w.W - 1 - x, w.H - 1 - y)) mism++;
            check(mism < w.W * w.H * 0.03f, n + ": terreno quase simétrico (" + mism + " diferenças)");
        }
    }

    static void symmetry() { }

    static void capture() {
        World w = new World(2, 1);
        Sector s = w.sectors[3]; // Vale Oeste, fábrica de veículos
        Building f = s.buildings.get(0);
        check(f.team == World.NEUTRAL && f.kind == Building.FACT_VEH, "fábrica do Vale Oeste começa neutra");
        Unit u = w.addUnit(UnitType.BATEDOR, World.PLAYER, s.fx, s.fy);
        w.update(Game.STEP);
        check(s.owner == World.PLAYER, "tocar na bandeira captura o setor");
        check(f.team == World.PLAYER, "a fábrica do setor passa para quem captura");
        int before = w.unitCount(World.PLAYER);
        for (int i = 0; i < 30 * 40; i++) w.update(Game.STEP);
        check(w.unitCount(World.PLAYER) > before, "a fábrica capturada produz unidades");
    }

    /** Mundo do Vale das Bandeiras sem unidades; regista os acontecimentos em ev. */
    static World empty(long seed, Level L, final ArrayList<String> ev) {
        World w = new World(seed, 1, L);
        w.units.clear();
        w.listener = new World.Listener() {
            public void onEvent(int kind, int team, int other, String a, String b) { ev.add(kind + ":" + team); }
            public void onSound(int id, float x, float y, int team) { }
        };
        return w;
    }

    static void steps(World w, int n) { for (int i = 0; i < n; i++) w.update(Game.STEP); }

    static Building first(Sector s, int kind) {
        for (Building b : s.buildings) if (b.kind == kind || kind < 0 && b.isFactory()) return b;
        return null;
    }

    /** As regras das bandeiras, uma a uma. */
    static void captureRules() {
        float T = World.TILE;
        ArrayList<String> ev = new ArrayList<>();
        Level vale = Level.ALL[0];

        // 1. presença: só contam robôs (a pé ou a conduzir); veículos vazios e canhões não
        World w = empty(11, vale, ev);
        Sector s = w.sectors[0];
        Unit empty = w.addUnit(UnitType.JIPE, World.NEUTRAL, s.fx, s.fy);
        steps(w, 30);
        check(s.owner == World.NEUTRAL, "regra 1: um veículo vazio na bandeira não a captura");
        empty.alive = false;
        w.addUnit(UnitType.JIPE, World.PLAYER, s.fx, s.fy);
        steps(w, 30);
        check(s.owner == World.PLAYER, "regra 1: um robô a conduzir um veículo captura e guarda o setor");
        Sector s1 = w.sectors[1];
        Building gun = first(s1, Building.TURRET);
        Unit g1 = w.addUnit(UnitType.BATEDOR, World.PLAYER, s1.fx, s1.fy);
        steps(w, 1);
        boolean had = s1.owner == World.PLAYER && gun.team == World.PLAYER;
        g1.alive = false;
        steps(w, 1);
        check(had && s1.owner == World.NEUTRAL && gun.team == World.NEUTRAL, "regra 1: um canhão não guarda o setor");

        // 2. bandeira neutra: de quem lhe tocar primeiro, mesmo com outras cores no setor
        w = empty(12, vale, ev);
        s = w.sectors[0];
        w.addUnit(UnitType.BATEDOR, World.ENEMY, s.fx + 3 * T, s.fy);
        w.addUnit(UnitType.BATEDOR, World.PLAYER, s.fx, s.fy);
        steps(w, 1);
        check(s.owner == World.PLAYER, "regra 2: tocar numa bandeira neutra captura-a, mesmo com inimigos no setor");
        w = empty(13, vale, ev);
        s = w.sectors[0];
        w.addUnit(UnitType.BATEDOR, World.PLAYER, s.fx - 6, s.fy);
        w.addUnit(UnitType.BATEDOR, World.ENEMY, s.fx + 3, s.fy);
        steps(w, 1);
        check(s.owner == World.ENEMY, "regra 2: duas cores a tocar ao mesmo tempo: fica a unidade mais perto");

        // 3. manter: só enquanto houver um robô da cor do dono no setor; sem nenhum, neutra logo
        w = empty(14, vale, ev);
        s = w.sectors[0];
        Unit a = w.addUnit(UnitType.BATEDOR, World.PLAYER, s.fx, s.fy);
        Unit b = w.addUnit(UnitType.BATEDOR, World.PLAYER, s.fx + 3 * T, s.fy);
        steps(w, 1);
        a.x = 20 * T;
        a.y = 20 * T;
        steps(w, 1);
        boolean kept = s.owner == World.PLAYER;
        ev.clear();
        b.alive = false;
        steps(w, 1);
        check(kept && s.owner == World.NEUTRAL && ev.contains(World.EV_NEUTRAL + ":" + World.PLAYER),
            "regra 3: o setor fica do dono enquanto lá houver um robô dele e fica neutro logo que não haja");

        // 4. uma bandeira com dono não se toma: primeiro eliminar os robôs do dono, a bandeira fica neutra
        w = empty(15, vale, ev);
        s = w.sectors[0];
        Unit p = w.addUnit(UnitType.BATEDOR, World.PLAYER, s.fx, s.fy);
        steps(w, 1);
        p.x = s.fx + 3 * T;
        w.addUnit(UnitType.BATEDOR, World.ENEMY, s.fx, s.fy);
        steps(w, 10);
        boolean held = s.owner == World.PLAYER;
        ev.clear();
        p.alive = false;
        steps(w, 1);
        int iN = ev.indexOf(World.EV_NEUTRAL + ":" + World.PLAYER), iC = ev.indexOf(World.EV_CAPTURE + ":" + World.ENEMY);
        check(held && s.owner == World.ENEMY && iN >= 0 && iC > iN,
            "regra 4: tocar numa bandeira com dono não a troca; sem robôs do dono fica neutra e só depois é tomada");

        // 5. 4 exércitos: o dono só perde a bandeira quando não tiver robôs no setor, haja quantas cores houver
        Level four = null;
        for (Level L : Level.ALL) if (L.teams == 4 && !L.coalition) { four = L; break; }
        w = empty(16, four, ev);
        s = w.sectors[5];
        Unit green = w.addUnit(UnitType.BATEDOR, 3, s.fx, s.fy);
        steps(w, 1);
        green.x = s.fx - 3 * T;
        w.addUnit(UnitType.BATEDOR, World.PLAYER, s.fx + 4, s.fy);
        w.addUnit(UnitType.BATEDOR, World.ENEMY, s.fx - 4, s.fy);
        w.addUnit(UnitType.BATEDOR, 4, s.fx, s.fy + 5);
        steps(w, 10);
        boolean stays = s.owner == 3;
        green.alive = false;
        steps(w, 1);
        check(stays && s.owner != 3 && s.owner != World.NEUTRAL,
            "regra 5: com 4 exércitos o dono mantém a bandeira até não ter robôs no setor (depois fica " + s.owner + ")");

        // 6. fábricas: param com a bandeira neutra; a produção a meio só continua para a cor anterior
        w = empty(17, vale, ev);
        s = w.sectors[0];
        Building f = first(s, -1);
        Unit q = w.addUnit(UnitType.BATEDOR, World.PLAYER, s.fx, s.fy);
        steps(w, 30 * 8);
        float p1 = f.progress;
        q.alive = false;
        steps(w, 1);
        float p2 = f.progress;
        steps(w, 30 * 5);
        boolean stopped = f.team == World.NEUTRAL && p1 > 0.05f && f.progress == p2;
        w.addUnit(UnitType.BATEDOR, World.PLAYER, s.fx, s.fy);
        steps(w, 1);
        check(stopped && f.team == World.PLAYER && f.progress >= p2,
            "regra 6: a fábrica para com a bandeira neutra e a mesma cor continua de onde estava ("
                + (int) (p2 * 100) + "%)");
        for (Unit u : w.units) if (u.team == World.PLAYER) u.alive = false;
        steps(w, 1);
        w.addUnit(UnitType.BATEDOR, World.ENEMY, s.fx, s.fy);
        steps(w, 1);
        check(f.team == World.ENEMY && f.progress < 0.01f, "regra 6: se outra cor capturar, a produção recomeça do zero");

        // 7. a IA deixa guardas, mais ou menos conforme a dificuldade
        int[] guarded = new int[3], guards = new int[3];
        boolean factoriesHard = true;
        for (int d = 0; d < 3; d++) {
            World g = new World(18, d, vale);
            Ai ai = new Ai(g, World.ENEMY, d);
            g.ais.add(ai);
            run(g, 240);
            for (Sector x : g.sectors) {
                int n = ai.guardsIn(x);
                guards[d] += n;
                if (n > 0) guarded[d]++;
                if (d == 2 && x.owner == World.ENEMY && first(x, -1) != null && !g.homeLocked(x) && n < 2) factoriesHard = false;
            }
        }
        check(guarded[0] <= 1 && guards[0] < guards[1] && guards[1] < guards[2] && factoriesHard,
            "regra 7: guardas da IA no fácil/normal/difícil: " + guards[0] + "/" + guards[1] + "/" + guards[2]
                + " (setores guardados " + guarded[0] + "/" + guarded[1] + "/" + guarded[2] + "), no difícil 2 por fábrica");

        // 8. alerta: um setor meu com inimigos lá dentro faz piscar a bandeira
        w = empty(19, vale, ev);
        s = w.sectors[0];
        w.addUnit(UnitType.BATEDOR, World.PLAYER, s.fx, s.fy);
        steps(w, 1);
        boolean quiet = !w.intruded(s);
        Unit intruder = w.addUnit(UnitType.BATEDOR, World.ENEMY, s.x0 * T + T * 1.5f, s.y0 * T + T * 1.5f);
        boolean alarm = w.intruded(s);
        intruder.x = 30 * T;
        intruder.y = 30 * T;
        check(quiet && alarm && !w.intruded(s), "regra 8: o setor sabe quando tem inimigos lá dentro");
        java.awt.image.BufferedImage i1 = new java.awt.image.BufferedImage(64, 64, 1), i2 = new java.awt.image.BufferedImage(64, 64, 1);
        Gfx gfxA = new DesktopGfx(i1.createGraphics()), gfxB = new DesktopGfx(i2.createGraphics());
        gfxA.translate(32 - s.fx, 48 - s.fy);
        gfxB.translate(32 - s.fx, 48 - s.fy);
        Draw.flag(gfxA, s, 0.01f, false);
        Draw.flag(gfxB, s, 0.01f, true);
        int diff = 0;
        for (int y = 0; y < 64; y++) for (int x = 0; x < 64; x++) if (i1.getRGB(x, y) != i2.getRGB(x, y)) diff++;
        check(diff > 40, "regra 8: com inimigos no setor a bandeira muda de cor (" + diff + " píxeis)");
    }

    static void production() {
        World w = new World(4, 1);
        float t1 = w.buildSeconds(UnitType.TANQUE, World.PLAYER);
        w.capture(w.sectors[3], World.PLAYER);
        w.capture(w.sectors[7], World.PLAYER);
        w.capture(w.sectors[0], World.PLAYER);
        float t2 = w.buildSeconds(UnitType.TANQUE, World.PLAYER);
        check(t2 < t1 * 0.75f, "mais setores, produção mais rápida (" + (int) t1 + " s → " + (int) t2 + " s)");
    }

    static void boarding() {
        World w = new World(5, 1);
        Unit jeep = null;
        for (Unit u : w.units) if (u.team == World.NEUTRAL && u.type == UnitType.JIPE) { jeep = u; break; }
        Unit u = w.addUnit(UnitType.BATEDOR, World.PLAYER, jeep.x - 70, jeep.y);
        w.orderBoard(u, jeep);
        for (int i = 0; i < 30 * 10 && jeep.team == World.NEUTRAL; i++) w.update(Game.STEP);
        check(jeep.team == World.PLAYER && !u.alive && u.boardedInto == jeep, "infantaria ocupa veículo abandonado");
    }

    static void combat() {
        World w = new World(6, 1);
        w.units.clear();
        float x = 24 * 32, y = 18 * 32;
        Unit tank = w.addUnit(UnitType.TANQUE, World.PLAYER, x - 100, y);
        ArrayList<Unit> enemies = new ArrayList<>();
        for (int i = 0; i < 3; i++) enemies.add(w.addUnit(UnitType.BATEDOR, World.ENEMY, x + 80, y - 40 + i * 30));
        for (int i = 0; i < 30 * 60; i++) w.update(Game.STEP);
        int alive = 0;
        for (Unit e : enemies) if (e.alive) alive++;
        check(tank.alive && alive == 0, "tanque vence 3 batedores (vida do tanque: " + (int) tank.hp + ")");
        World w2 = new World(7, 1);
        w2.units.clear();
        Unit t2 = w2.addUnit(UnitType.TANQUE, World.PLAYER, x - 100, y);
        for (int i = 0; i < 3; i++) w2.addUnit(UnitType.BAZUCA, World.ENEMY, x + 60, y - 40 + i * 30);
        for (int i = 0; i < 30 * 60; i++) w2.update(Game.STEP);
        check(!t2.alive, "3 bazucas destroem um tanque");
    }

    static void buildingCollision() {
        World w = new World(1, 1, Level.ALL[11]);
        Building fort = w.forts[World.PLAYER];
        Unit u = null;
        for (Unit o : w.units) if (o.team == World.PLAYER && o.alive) { u = o; break; }
        ArrayList<Unit> list = new ArrayList<>();
        list.add(u);
        w.orderMove(list, fort.x, fort.y, false);
        boolean entered = false;
        for (int i = 0; i < 30 * 15; i++) {
            w.update(Game.STEP);
            int utx = (int) (u.x / World.TILE);
            int uty = (int) (u.y / World.TILE);
            if (utx >= fort.tx && utx < fort.tx + fort.tw && uty >= fort.ty && uty < fort.ty + fort.th) {
                entered = true;
                break;
            }
        }
        check(!entered, "nível 12: unidade nunca entra nos tiles do forte");
    }

    static void sounds() {
        boolean ok = true;
        for (int i = 0; i < Sfx.COUNT; i++) {
            byte[] b = SoundSynth.wav(i);
            if (b.length < 200 || b[0] != 'R' || b[8] != 'W') ok = false;
        }
        check(ok, "sons gerados em WAV");
    }

    static void matches() {
        int[] wins = new int[3];
        int games = 0;
        long t0 = System.currentTimeMillis();
        for (int seed = 0; seed < Level.ALL.length + 3; seed++) {
            int diff = seed % 3;
            Level L = Level.ALL[seed % Level.ALL.length];
            World w = new World(1000 + seed, diff, L);
            w.ais.add(new Ai(w, World.PLAYER, diff));
            w.ais.add(new Ai(w, World.ENEMY, diff));
            int steps = 0;
            int maxUnits = 0;
            boolean stuck = false;
            while (w.winner < 0 && steps < 30 * 60 * 25) {
                w.update(Game.STEP);
                steps++;
                maxUnits = Math.max(maxUnits, w.units.size());
                if (steps % 300 == 0) {
                    // quem está na lava do Anel de Fogo não conta como preso (está a fugir ou a arder)
                    for (Unit u : w.units) if (!w.freeCircle(u.x, u.y, u.radius * 0.5f) && !w.burning(u.x, u.y)) stuck = true;
                }
            }
            games++;
            String res = w.winner < 0 ? "sem vencedor" : (w.winner == 1 ? "laranja" : "ciano");
            if (w.winner >= 0) wins[w.winner]++;
            System.out.printf("partida %d (%s, dif %d): %s em %.1f min · fabricadas %d/%d · capturas %d/%d · máx. unidades %d%n",
                seed, L.name, diff, res, w.time / 60, w.produced[1], w.produced[2], w.captures[1], w.captures[2], maxUnits);
            // nos níveis feitos para serem muito difíceis o laranja pode cair antes de disputar bandeiras
            check(w.captures[1] + w.captures[2] >= 4 || w.winner == World.ENEMY,
                "partida " + seed + ": houve disputa de bandeiras (ou o ciano venceu)");
            check(!stuck, "partida " + seed + ": nenhuma unidade presa dentro de rocha/água");
        }
        check(wins[1] + wins[2] >= games * 0.5f, "pelo menos metade das partidas IA contra IA termina (" + (wins[1] + wins[2]) + "/" + games + ")");
        System.out.println("tempo das partidas: " + (System.currentTimeMillis() - t0) + " ms");
    }

    /** Canhões inimigos que alcançam algum ponto do caminho (de (sx, sy) pelos pontos de path). */
    static int exposure(World w, float sx, float sy, float[] path) {
        int n = 0;
        for (Building b : w.buildings) {
            if (b.kind != Building.TURRET || b.team != World.ENEMY || !b.alive) continue;
            float reach = b.weapon().range + 0.35f * World.TILE;
            boolean hit = false;
            float px = sx, py = sy;
            for (int i = 0; i + 1 < path.length && !hit; i += 2) {
                float d = World.dist(px, py, path[i], path[i + 1]);
                int steps = Math.max(1, (int) (d / 8));
                for (int k = 0; k <= steps && !hit; k++) {
                    float f = (float) k / steps;
                    if (World.dist(px + (path[i] - px) * f, py + (path[i + 1] - py) * f, b.x, b.y) - b.radius < reach) hit = true;
                }
                px = path[i]; py = path[i + 1];
            }
            if (hit) n++;
        }
        return n;
    }

    /** Nível "Cerco à Cidadela": começa-se fraco contra um inimigo entrincheirado, e o caminho é pelos flancos. */
    static void siege() {
        Level L = null;
        for (Level l : Level.ALL) if (l.name.startsWith("Cerco")) L = l;
        check(L != null, "existe o nível do cerco");
        if (L == null) return;
        String n = "cerco: ";
        World w = new World(1, 1, L);
        int pFact = 0, eFact = 0, pTur = 0, eTur = 0;
        for (Building b : w.buildings) {
            if (b.isFactory() && b.team == World.PLAYER) pFact++;
            if (b.isFactory() && b.team == World.ENEMY) eFact++;
            if (b.kind == Building.TURRET && b.team == World.PLAYER) pTur++;
            if (b.kind == Building.TURRET && b.team == World.ENEMY) eTur++;
        }
        check(w.ownedSectors(World.PLAYER) == 1 && pFact == 1, n + "começas com um só setor e uma só fábrica");
        check(w.unitCount(World.PLAYER) <= 4, n + "começas com poucas tropas (" + w.unitCount(World.PLAYER) + ")");
        check(eTur >= pTur + 6, n + "o inimigo tem muitos canhões (" + eTur + " contra " + pTur + ")");
        check(w.forts[World.ENEMY].maxHp >= 1.5f * w.forts[World.PLAYER].maxHp, n + "o forte inimigo é reforçado ("
            + (int) w.forts[World.ENEMY].maxHp + " de vida)");
        check(eFact == pFact, n + "o inimigo não tem mais fábricas do que tu no início");

        // caminhos: direto ao forte inimigo (pelo portão) e pelas brechas dos flancos até à retaguarda
        Building pf = w.forts[World.PLAYER], ef = w.forts[World.ENEMY];
        float sx = pf.x + 3 * World.TILE, sy = pf.y - 3 * World.TILE;
        float[] direct = w.pf.find(sx, sy, ef.x, ef.y, 10);
        Sector rearW = w.sectors[0], gateW = w.sectors[5], rearE = w.sectors[11], quinta = w.sectors[15];
        float[] west = w.pf.find(sx, sy, rearW.fx, rearW.fy, 10);
        float[] east = w.pf.find(quinta.fx, quinta.fy, rearE.fx, rearE.fy, 10);
        check(direct != null && west != null && east != null, n + "há caminho direto e pelos dois flancos");
        if (direct == null || west == null || east == null) return;
        int ed = exposure(w, sx, sy, direct), ew = exposure(w, sx, sy, west), ee = exposure(w, quinta.fx, quinta.fy, east);
        check(ed >= 5, n + "o caminho direto passa ao alcance de " + ed + " canhões inimigos");
        check(ew == 0 && ee == 0, n + "os flancos não têm canhões até à retaguarda (oeste " + ew + ", este " + ee + ")");

        // a bateria do portão vira-se contra o dono quando se captura a bandeira por trás
        w.units.clear();
        w.addUnit(UnitType.JIPE, World.PLAYER, gateW.fx, gateW.fy);
        w.update(Game.STEP);
        int flipped = 0;
        for (Building b : gateW.buildings) if (b.kind == Building.TURRET && b.team == World.PLAYER) flipped++;
        check(gateW.owner == World.PLAYER && flipped >= 2, n + "tomar a bandeira do " + gateW.name + " dá-te " + flipped + " canhões do portão");
    }

    static Level byName(String prefix) {
        for (Level l : Level.ALL) if (l.name.startsWith(prefix)) return l;
        throw new IllegalStateException("não há nível " + prefix);
    }

    static void run(World w, float seconds) {
        for (int i = 0; i < (int) (seconds * 30); i++) w.update(Game.STEP);
    }

    /** Níveis 16-18: comboios de reforços, sitiantes à porta e três aliados contra um. */
    static void hardLevels() {
        // Linha de Abastecimento: ondas na estação enquanto for ciana; capturá-la corta a linha
        Level linha = byName("Linha");
        World w = new World(1, 1, linha);
        Sector st = w.sectors[linha.waveSector];
        check(st.owner == World.ENEMY && w.nextWave() > 0, "linha: a estação começa ciana e o comboio vem a caminho");
        int before = 0, got = 0;
        for (Unit u : w.units) if (u.team == World.ENEMY && World.dist(u.x, u.y, st.fx, st.fy) < 6 * World.TILE) before++;
        run(w, linha.waveEvery + 1);
        for (Unit u : w.units) if (u.team == World.ENEMY && World.dist(u.x, u.y, st.fx, st.fy) < 6 * World.TILE) got++;
        got -= before;
        check(w.waves == 1 && got == linha.waveUnits.length, "linha: chegou um comboio com " + got + " unidades à estação");
        // os soldados do comboio são derrotados e o laranja toma a bandeira
        for (Unit u : w.units) if (u.team == World.ENEMY && World.dist(u.x, u.y, st.fx, st.fy) < 8 * World.TILE) u.alive = false;
        w.capture(st, World.PLAYER);
        int guns = 0;
        for (Building b : st.buildings) if (b.kind == Building.TURRET && b.team == World.PLAYER) guns++;
        run(w, 2 * linha.waveEvery + 1);
        check(w.waves == 1 && w.nextWave() < 0 && guns >= 3,
            "linha: tomar a estação corta os comboios e dá-te " + guns + " canhões");

        // Último Bastião: só se sai do planalto pelas pontes, e os sitiantes estão à porta
        Level bast = byName("Último");
        w = new World(1, 1, bast);
        check(w.ownedSectors(World.PLAYER) == 3 && w.ownedSectors(World.ENEMY) >= 12,
            "bastião: começas com 3 setores e o ciano com " + w.ownedSectors(World.ENEMY));
        Building pf = w.forts[World.PLAYER], ef = w.forts[World.ENEMY];
        boolean[] seen = new boolean[w.W * w.H];
        ArrayDeque<Integer> q = new ArrayDeque<>();
        int s0 = (pf.ty - 1) * w.W + pf.tx;
        seen[s0] = true;
        q.add(s0);
        while (!q.isEmpty()) {
            int n = q.poll(), nx = n % w.W, ny = n / w.W;
            int[][] d = {{1, 0}, {-1, 0}, {0, 1}, {0, -1}};
            for (int[] k : d) {
                int ax = nx + k[0], ay = ny + k[1];
                if (w.blockedTile(ax, ay) || w.tileAt(ax, ay) == World.BRIDGE || seen[ay * w.W + ax]) continue;
                seen[ay * w.W + ax] = true;
                q.add(ay * w.W + ax);
            }
        }
        check(!seen[(ef.ty + ef.th) * w.W + ef.tx + 1], "bastião: sem as pontes não se sai do planalto");
        int camp = 0;
        for (Unit u : w.units) if (u.team == World.ENEMY && World.dist(u.x, u.y, pf.x, pf.y) < 30 * World.TILE) camp++;
        check(camp >= 8, "bastião: há " + camp + " sitiantes acampados à porta do planalto");

        // Três Contra Um: os aliados não se atacam, atacam-te a ti, e só ganhas quando os três caírem
        Level tres = byName("Três");
        w = new World(1, 1, tres);
        check(w.allied(2, 3) && w.allied(3, 4) && w.allied(2, 4) && !w.allied(1, 2) && !w.allied(1, 4),
            "três: ciano, verde e roxo são aliados e tu não");
        w.units.clear();
        float[] p = w.freeSpot(31 * World.TILE, 14 * World.TILE, 12);
        Unit cyan = w.addUnit(UnitType.BATEDOR, World.ENEMY, p[0], p[1]);
        Unit green = w.addUnit(UnitType.TANQUE, 3, p[0] + 40, p[1]);
        run(w, 4);
        check(cyan.alive && cyan.hp == cyan.maxHp && green.hp == green.maxHp, "três: os aliados não disparam uns contra os outros");
        Unit mine = w.addUnit(UnitType.BATEDOR, World.PLAYER, p[0] + 40, p[1] + 50);
        run(w, 4);
        check(mine.hp < mine.maxHp, "três: os aliados disparam contra ti");
        for (int t = 2; t <= 3; t++) {
            w.forts[t].alive = false;
            for (Unit u : w.units) if (u.team == t) u.alive = false;
            for (Building b : w.buildings) if (b.team == t && b.isFactory()) b.team = World.NEUTRAL;
        }
        w.update(Game.STEP);
        boolean notYet = w.winner < 0;
        w.forts[4].alive = false;
        for (Unit u : w.units) if (u.team == 4) u.alive = false;
        for (Building b : w.buildings) if (b.team == 4 && b.isFactory()) b.team = World.NEUTRAL;
        w.update(Game.STEP);
        check(notYet && w.winner == World.PLAYER, "três: só ganhas quando os três caírem");
    }

    /** Níveis 19-23: coroa, noite, relíquias, antena e anel de fogo. */
    static void specialLevels() {
        float T = World.TILE;
        ArrayList<String> ev = new ArrayList<>();

        // Coroa de Ferro: o tempo na praça soma-se, para com inimigos lá dentro, e quem chegar à meta ganha
        Level coroa = byName("Coroa");
        World w = empty(1, coroa, ev);
        Sector k = w.sectors[coroa.keySector];
        w.addUnit(UnitType.BATEDOR, World.PLAYER, k.fx, k.fy);
        steps(w, 30 * 10);
        float h1 = w.hold[World.PLAYER];
        Unit spy = w.addUnit(UnitType.BATEDOR, World.ENEMY, (k.x0 + 1.5f) * T, (k.y0 + 1.5f) * T);
        steps(w, 30 * 5);
        float h2 = w.hold[World.PLAYER];
        spy.alive = false;
        w.hold[World.PLAYER] = coroa.holdToWin - 1;
        steps(w, 30 * 2);
        check(h1 > 9.5f && h1 < 10.5f && Math.abs(h2 - h1) < 0.1f && w.winner == World.PLAYER,
            "coroa: o tempo na praça soma-se (" + (int) h1 + " s), para com um inimigo lá dentro e dá a vitória");

        // Noite Sem Lua: só se vê perto das próprias unidades; os inimigos fora de vista ficam escondidos
        Level noite = byName("Noite");
        w = empty(2, noite, ev);
        Unit eye = w.addUnit(UnitType.BATEDOR, World.PLAYER, 30 * T, 24 * T);
        Unit near = w.addUnit(UnitType.BATEDOR, World.ENEMY, 34 * T, 24 * T);
        Unit far = w.addUnit(UnitType.BATEDOR, World.ENEMY, 30 * T, 4 * T);
        steps(w, 1);
        Draw.viewer = World.PLAYER;
        boolean nightOk = w.seen(World.PLAYER, eye.x, eye.y) && !w.seen(World.PLAYER, far.x, far.y)
            && !Draw.hidden(w, near) && Draw.hidden(w, far) && !Draw.hidden(w, eye);
        Draw.viewer = World.NEUTRAL;
        World day = empty(2, Level.ALL[0], ev);
        check(nightOk && day.seen(World.PLAYER, 40 * T, 30 * T),
            "noite: vês perto das tuas tropas, o inimigo longe fica escondido (de dia vê-se tudo)");

        // Roubo da Relíquia: apanhar, andar devagar, entregar só com a própria em casa, cair e voltar
        Level rel = byName("Roubo");
        w = empty(3, rel, ev);
        World.Relic theirs = w.relicOf(World.ENEMY), mine = w.relicOf(World.PLAYER);
        Unit thief = w.addUnit(UnitType.JIPE, World.PLAYER, theirs.hx, theirs.hy);
        steps(w, 1);
        boolean took = theirs.carrier == thief && thief.carrying;
        ArrayList<Unit> list = new ArrayList<>();
        list.add(thief);
        w.orderMove(list, theirs.hx - 12 * T, theirs.hy, false);
        float x0 = thief.x;
        steps(w, 30);
        float speed = Math.abs(thief.x - x0) / T;
        check(took && speed < World.CARRY_SPEED / T * 1.1f,
            "relíquia: tocar na relíquia inimiga apanha-a, e o portador anda devagar (" + String.format("%.1f", speed) + " q/s)");
        Unit robber = w.addUnit(UnitType.BATEDOR, World.ENEMY, mine.hx, mine.hy);
        steps(w, 1);
        thief.x = mine.hx;
        thief.y = mine.hy - 20;
        steps(w, 2);
        boolean blocked = w.relicScore[World.PLAYER] == 0 && mine.carrier == robber;
        robber.x += 3 * T;
        steps(w, 1);
        robber.alive = false;
        steps(w, 2);
        boolean dropped = mine.carrier == null && !mine.home();
        w.addUnit(UnitType.BATEDOR, World.PLAYER, mine.x, mine.y);
        steps(w, 2);
        boolean back = mine.home();
        thief.x = mine.hx + 6;
        thief.y = mine.hy;
        steps(w, 2);
        check(blocked && dropped && back && w.relicScore[World.PLAYER] == 1 && theirs.home(),
            "relíquia: sem a tua em casa não pontuas; a caída volta quando lhe tocas; depois a entrega conta");
        theirs.carrier = thief;
        w.relicScore[World.PLAYER] = rel.relicsToWin - 1;
        steps(w, 2);
        check(w.winner == World.PLAYER, "relíquia: " + rel.relicsToWin + " entregas dão a vitória");
        w = empty(4, rel, ev);
        theirs = w.relicOf(World.ENEMY);
        Unit lost = w.addUnit(UnitType.BATEDOR, World.PLAYER, theirs.hx, theirs.hy);
        steps(w, 1);
        lost.x -= 3 * T;
        steps(w, 1);
        lost.alive = false;
        run(w, World.RELIC_BACK + 1);
        check(theirs.home(), "relíquia: uma relíquia caída volta sozinha ao pedestal ao fim de " + (int) World.RELIC_BACK + " s");

        // Sinal Fantasma: quem tem a antena converte o robô inimigo mais perto, dentro do alcance
        Level sinal = byName("Sinal");
        w = empty(5, sinal, ev);
        k = w.sectors[sinal.keySector];
        w.addUnit(UnitType.BATEDOR, World.PLAYER, k.fx, k.fy);
        // longe uns dos outros, para não se verem nem dispararem
        Unit victim = w.addUnit(UnitType.BATEDOR, World.ENEMY, k.fx + 8 * T, k.fy);
        Unit safe = w.addUnit(UnitType.BATEDOR, World.ENEMY, k.fx - 11 * T, k.fy);
        run(w, sinal.antennaEvery + 0.5f);
        World w2 = empty(5, sinal, ev);
        Sector k2 = w2.sectors[sinal.keySector];
        Unit alone = w2.addUnit(UnitType.BATEDOR, World.ENEMY, k2.fx + 8 * T, k2.fy);
        run(w2, sinal.antennaEvery + 1);
        check(victim.team == World.PLAYER && safe.team == World.ENEMY && alone.team == World.ENEMY,
            "sinal: a antena converte o inimigo mais perto (a 8 q), não o que está longe, e sem dono não faz nada");

        // Anel de Fogo: a lava avança das bordas, bloqueia, queima unidades e edifícios, e o centro fica sempre
        Level anel = byName("Anel");
        w = empty(6, anel, ev);
        boolean before = !w.burning(T, T) && w.nextFire() > 0;
        Unit victimF = w.addUnit(UnitType.TANQUE, World.PLAYER, 1.5f * T, 24 * T);
        run(w, anel.fireStart + anel.fireEvery + 1);
        boolean edge = w.burning(1.5f * T, 24 * T) && w.blockedTile(1, 24) && !w.burning(w.W * T / 2, w.H * T / 2);
        boolean hurt = victimF.hp < victimF.maxHp;
        run(w, anel.fireEvery * 4);
        check(before && edge && hurt && !w.forts[World.PLAYER].alive && !w.forts[World.ENEMY].alive,
            "fogo: a lava chega às bordas, bloqueia-as, queima quem lá está e acaba por destruir os fortes");
        check(Math.abs(w.fireSafe(1e6f) - World.FIRE_MIN) < 1e-4f && !w.outsideSafe(w.W * T / 2, w.H * T / 2, World.FIRE_MIN, T),
            "fogo: no fim fica um retângulo seguro no centro (" + (int) (World.FIRE_MIN * 100) + "% do mapa)");

        // jogo a dois: só os níveis cujo estado o convidado recebe
        check(!coroa.versusOk() && !rel.versusOk() && noite.versusOk() && sinal.versusOk() && anel.versusOk(),
            "a coroa e as relíquias só se jogam a solo; a noite, o sinal e o fogo também a dois");
    }

    static void fonts() {
        boolean ok = true;
        String all = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789áàâãéêíóôõúçÁÀÂÃÉÊÍÓÔÕÚÇ.,:;!?'\"-+×·()/%";
        for (char c : all.toCharArray()) if (PixelFont.width(String.valueOf(c)) <= 0) ok = false;
        check(ok, "letra pixelizada tem todos os carateres usados");
        for (Level L : Level.ALL) {
            check(PixelFont.width(L.brief) < 470, "nível " + (L.idx + 1) + ": texto de apresentação cabe no ecrã");
            if (L.tip != null) check(PixelFont.width(L.tip) < 470, "nível " + (L.idx + 1) + ": dica cabe no ecrã");
        }
    }

    /** Um nível só pode voltar a ser começado 10 minutos depois de ter sido começado. */
    static void restartLock() {
        final long[] t = {1_800_000_000_000L};
        Store store = new Store.Memory();
        Game g = new Game(Sfx.NONE, store);
        g.wallClock = () -> t[0];
        g.resize(480, 270, 1);
        g.state = Game.LEVELS;
        g.button(Game.B_LEVEL + 2);
        World first = g.world;
        check(g.state == Game.PLAY && first != null && g.lockedFor(2) == Game.RESTART_LOCK,
            "espera: começar o nível 3 bloqueia-o durante 10 minutos");
        t[0] += 5 * 60 * 1000;
        g.state = Game.PAUSE;
        g.button(Game.B_RESTART);
        check(g.world == first && g.lockedFor(2) == 5 * 60, "espera: aos 5 minutos RECOMEÇAR não faz nada (faltam 5:00)");
        g.state = Game.LEVELS;
        g.button(Game.B_LEVEL + 2);
        check(g.world == first && g.state == Game.LEVELS, "espera: escolher o mesmo nível na lista também não");
        check(g.lockedFor(3) == 0, "espera: os outros níveis não ficam bloqueados");
        java.awt.image.BufferedImage img = new java.awt.image.BufferedImage(480, 270, 1);
        g.render(new DesktopGfx(img.createGraphics()));
        boolean off = false;
        for (Game.Btn b : g.btns) if (b.id == Game.B_LEVEL + 2 && b.off) off = true;
        check(off, "espera: na lista de níveis o nível aparece bloqueado com o tempo que falta");
        g.state = Game.PAUSE;
        g.render(new DesktopGfx(img.createGraphics()));
        String label = "";
        for (Game.Btn b : g.btns) if (b.id == Game.B_RESTART) label = b.label;
        check(label.endsWith("5:00"), "espera: o botão do menu de pausa mostra o tempo (" + label + ")");
        Game again = new Game(Sfx.NONE, store);
        again.wallClock = () -> t[0];
        check(again.lockedFor(2) == 5 * 60, "espera: fechar e abrir o jogo não apaga a espera");
        t[0] += 5 * 60 * 1000;
        g.button(Game.B_RESTART);
        check(g.world != first && g.state == Game.PLAY && g.lockedFor(2) == Game.RESTART_LOCK,
            "espera: aos 10 minutos já se pode recomeçar (e a espera começa de novo)");
        t[0] -= 3600 * 1000;
        check(g.lockedFor(2) == Game.RESTART_LOCK, "espera: se o relógio do telemóvel recuar, a espera não fica eterna");
    }

    static void minimap() {
        Game g = new Game(Sfx.NONE);
        g.resize(480, 270, 1);
        g.start(0);
        check(g.showMinimap(), "minimapa começa visível");

        java.awt.image.BufferedImage img = new java.awt.image.BufferedImage(480, 270, 1);
        DesktopGfx gfx = new DesktopGfx(img.createGraphics());
        g.render(gfx);

        boolean foundMapBtn = false;
        float mbx = 0, mby = 0;
        for (int i = 0; i < g.btns.size(); i++) {
            Game.Btn b = g.btns.get(i);
            if (b.id == Game.B_MAP) {
                foundMapBtn = true;
                mbx = b.x + b.w / 2f;
                mby = b.y + b.h / 2f;
                break;
            }
        }
        check(foundMapBtn, "botão MAPA presente na barra HUD");

        // Toca no botão MAPA para ocultar o minimapa
        g.pointerDown(0, mbx, mby);
        g.pointerUp(0, mbx, mby);
        check(!g.showMinimap(), "tocar no botão MAPA oculta o minimapa");

        float initCamX = g.camX, initCamY = g.camY;

        // Com o minimapa oculto: toque no canto inferior direito NÃO salta a câmara
        g.pointerDown(0, 460, 250);
        g.pointerUp(0, 460, 250);
        check(g.camX == initCamX && g.camY == initCamY, "com minimapa oculto, toque no canto não salta câmara");

        // Toca no botão MAPA para mostrar novamente
        g.render(gfx);
        for (int i = 0; i < g.btns.size(); i++) {
            Game.Btn b = g.btns.get(i);
            if (b.id == Game.B_MAP) { mbx = b.x + b.w / 2f; mby = b.y + b.h / 2f; break; }
        }
        g.pointerDown(0, mbx, mby);
        g.pointerUp(0, mbx, mby);
        check(g.showMinimap(), "tocar no botão MAPA volta a mostrar o minimapa");

        // Com o minimapa visível: toque no minimapa salta a câmara
        g.pointerDown(0, 460, 250);
        g.pointerUp(0, 460, 250);
        check(g.camX != initCamX || g.camY != initCamY, "com minimapa visível, toque salta a câmara");

        // Teste de ataque a edifício inimigo por baixo do minimapa:
        g.showMinimap(false);
        Unit myUnit = null;
        for (Unit u : g.world.units) if (u.team == World.PLAYER && u.alive) { myUnit = u; break; }
        check(myUnit != null, "encontra unidade amiga");
        g.sel.clear();
        g.sel.add(myUnit);

        Building enemyBuilding = null;
        for (Building b : g.world.buildings) if (b.team == World.ENEMY && b.attackable()) { enemyBuilding = b; break; }
        check(enemyBuilding != null, "encontra edifício inimigo atacável");

        // Ajusta a câmara para que o edifício inimigo fique nas coordenadas de ecrã (440, 230)
        g.camX = enemyBuilding.x - 440 / g.zoom;
        g.camY = enemyBuilding.y - 230 / g.zoom;

        // Com o mapa oculto, tocar no ecrã em (440, 230) ataca o edifício inimigo
        g.pointerDown(0, 440, 230);
        g.pointerUp(0, 440, 230);
        check(myUnit.target == enemyBuilding && myUnit.order == Unit.ATTACK, "com mapa oculto, consegue selecionar edifício inimigo no canto para atacar");
    }
}
