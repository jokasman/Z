package pt.setorzero.core;

import java.util.ArrayDeque;
import java.util.ArrayList;

/**
 * Ferramentas para construir os mapas. Por omissão tudo é espelhado por rotação de 180°
 * (o que se põe num lado aparece no lado oposto, com a equipa trocada), para os mapas serem justos.
 */
public final class MapData {
    final World w;
    final int W, H;
    /** Setores que já têm dono no início, além das bases: {setor, equipa}. */
    private final ArrayList<int[]> owned = new ArrayList<>();
    /** Tropas iniciais que substituem as habituais, por equipa (null = as habituais). */
    private final UnitType[][] startList = new UnitType[5][];
    private final float[] fortMult = {1, 1, 1, 1, 1};
    /** Grupos de tropas que começam fora da base: {equipa, x, y} e as unidades de cada um. */
    private final ArrayList<float[]> armyAt = new ArrayList<>();
    private final ArrayList<UnitType[]> armyUnits = new ArrayList<>();

    MapData(World w) {
        this.w = w;
        this.W = w.W;
        this.H = w.H;
        for (int y = 0; y < H; y++)
            for (int x = 0; x < W; x++)
                setRaw(x, y, (x == 0 || y == 0 || x == W - 1 || y == H - 1) ? World.ROCK : World.GRASS);
    }

    static int mirrorTeam(int team) { return team == 0 ? 0 : 3 - team; }

    boolean isBuilding(int x, int y) {
        for (Building b : w.buildings) if (x >= b.tx && x < b.tx + b.tw && y >= b.ty && y < b.ty + b.th) return true;
        return false;
    }

    private void setRaw(int x, int y, int code) {
        int i = y * W + x;
        w.terrain[i] = (byte) code;
        w.blocked[i] = isBuilding(x, y) || code == World.ROCK || code == World.WATER || code == World.TREE;
    }

    void set(int x, int y, int code, boolean onlyGround) {
        if (x <= 0 || y <= 0 || x >= W - 1 || y >= H - 1) return;
        if (onlyGround && w.tileAt(x, y) != World.GRASS) return;
        setRaw(x, y, code);
    }

    void setM(int x, int y, int code, boolean onlyGround) {
        set(x, y, code, onlyGround);
        set(W - 1 - x, H - 1 - y, code, onlyGround);
    }

    // ---------------------------------------------------------------- terreno

    MapData rect(int code, int x0, int y0, int x1, int y1) {
        for (int y = y0; y <= y1; y++) for (int x = x0; x <= x1; x++) setM(x, y, code, false);
        return this;
    }

    MapData blob(int code, float cx, float cy, float rx, float ry) { return blob(code, cx, cy, rx, ry, false); }

    MapData blob(int code, float cx, float cy, float rx, float ry, boolean onlyGround) {
        for (int y = (int) (cy - ry - 1); y <= cy + ry + 1; y++)
            for (int x = (int) (cx - rx - 1); x <= cx + rx + 1; x++) {
                float dx = (x + 0.5f - cx) / rx, dy = (y + 0.5f - cy) / ry;
                if (dx * dx + dy * dy <= 1) setM(x, y, code, onlyGround);
            }
        return this;
    }

    /** Linha grossa (rios, estradas, cordilheiras). */
    MapData line(int code, float x0, float y0, float x1, float y1, float width) {
        float d = World.dist(x0, y0, x1, y1);
        int steps = Math.max(1, (int) (d * 3));
        for (int i = 0; i <= steps; i++) {
            float f = (float) i / steps;
            blob(code, x0 + (x1 - x0) * f, y0 + (y1 - y0) * f, width / 2, width / 2);
        }
        return this;
    }

    /** Manchas espalhadas ao acaso (sempre iguais para a mesma semente). */
    MapData scatter(int code, int count, float rmin, float rmax, long seed) {
        java.util.Random r = new java.util.Random(seed);
        for (int i = 0; i < count; i++) {
            float cx = 2 + r.nextFloat() * (W - 4), cy = 2 + r.nextFloat() * (H / 2f);
            blob(code, cx, cy, rmin + r.nextFloat() * (rmax - rmin), rmin + r.nextFloat() * (rmax - rmin), code == World.DIRT);
        }
        return this;
    }

    /** Preenche com um tipo onde o ruído passa o limiar (florestas, ruínas). */
    MapData noise(int code, float threshold, int scale, int k) {
        for (int y = 1; y < H / 2 + 1; y++)
            for (int x = 1; x < W - 1; x++)
                if (TerrainArt.smooth(x * 16, y * 16, scale * 16, k) > threshold) setM(x, y, code, true);
        return this;
    }

    MapData dirtPatches(int count, long seed) { return scatter(World.DIRT, count, 0.9f, 2.4f, seed); }

    // ---------------------------------------------------------------- setores e bandeiras

    MapData sectors(int cols, int rows, String... names) {
        int sw = W / cols, sh = H / rows;
        w.sectors = new Sector[cols * rows];
        for (int r = 0; r < rows; r++)
            for (int c = 0; c < cols; c++) {
                int i = r * cols + c;
                w.sectors[i] = new Sector(i, names[i], c * sw, r * sh, c * sw + sw - 1, r * sh + sh - 1);
            }
        return this;
    }

    /** Bandeira num setor (e a espelhada no setor oposto). */
    MapData flag(int sector, int tx, int ty) {
        int n = w.sectors.length;
        Sector s = w.sectors[sector], m = w.sectors[n - 1 - sector];
        s.fx = (tx + 0.5f) * World.TILE;
        s.fy = (ty + 0.5f) * World.TILE;
        m.fx = (W - 1 - tx + 0.5f) * World.TILE;
        m.fy = (H - 1 - ty + 0.5f) * World.TILE;
        clear(tx - 1, ty - 1, tx + 1, ty + 1, World.DIRT);
        return this;
    }

    /** Bandeira no centro exato do mapa (setor do meio, em mapas de 3×3). */
    MapData centerFlag(int sector) {
        Sector s = w.sectors[sector];
        s.fx = W / 2f * World.TILE;
        s.fy = H / 2f * World.TILE;
        clear(W / 2 - 2, H / 2 - 2, W / 2 + 1, H / 2 + 1, World.DIRT);
        return this;
    }

    void clear(int x0, int y0, int x1, int y1, int code) {
        for (int y = y0; y <= y1; y++)
            for (int x = x0; x <= x1; x++) {
                if (x <= 0 || y <= 0 || x >= W - 1 || y >= H - 1) continue;
                if (isBuilding(x, y) || isBuilding(W - 1 - x, H - 1 - y)) continue;
                int c = w.tileAt(x, y);
                int to = c == World.BRIDGE ? World.BRIDGE : (c == World.DIRT || code == World.DIRT) ? World.DIRT : World.GRASS;
                setM(x, y, to, false);
            }
    }

    void clearOne(int x0, int y0, int x1, int y1, int code) {
        for (int y = y0; y <= y1; y++)
            for (int x = x0; x <= x1; x++) {
                if (x <= 0 || y <= 0 || x >= W - 1 || y >= H - 1) continue;
                if (isBuilding(x, y)) continue;
                int c = w.tileAt(x, y);
                int to = c == World.BRIDGE ? World.BRIDGE : (c == World.DIRT || code == World.DIRT) ? World.DIRT : World.GRASS;
                set(x, y, to, false);
            }
    }

    MapData bridge(int x0, int y0, int x1, int y1) {
        for (int y = y0; y <= y1; y++) for (int x = x0; x <= x1; x++) setM(x, y, World.BRIDGE, false);
        return this;
    }

    // ---------------------------------------------------------------- edifícios e veículos

    static int tw(int kind) { return kind == Building.FORT ? 3 : kind == Building.TURRET ? 2 : 3; }

    static int th(int kind) { return kind == Building.FORT ? 3 : 2; }

    /** Edifício e o seu espelho (equipa trocada). */
    MapData place(int kind, int tx, int ty, int team) {
        int tw = tw(kind), th = th(kind);
        clear(tx - 1, ty - 1, tx + tw, ty + th + (kind == Building.TURRET ? 0 : 1), World.GRASS);
        if (kind != Building.TURRET) clear(tx, ty + th, tx + tw - 1, ty + th + 1, World.DIRT);
        Building a = w.addBuilding(kind, tx, ty, team);
        Building b = w.addBuilding(kind, W - tx - tw, H - ty - th, mirrorTeam(team));
        b.doorUp = true;
        if (kind == Building.FORT) {
            a.aim = (float) (Math.PI * 0.75);
            b.aim = (float) (-Math.PI * 0.25);
        }
        return this;
    }

    /** Edifício só de um lado (para níveis desequilibrados de propósito). */
    MapData placeOne(int kind, int tx, int ty, int team) {
        int tw = tw(kind), th = th(kind);
        clearOne(tx - 1, ty - 1, tx + tw, ty + th + (kind == Building.TURRET ? 0 : 1), World.GRASS);
        if (kind != Building.TURRET) clearOne(tx, ty + th, tx + tw - 1, ty + th + 1, World.DIRT);
        Building b = w.addBuilding(kind, tx, ty, team);
        b.doorUp = ty > H / 2;
        return this;
    }

    MapData placeTeam(int kind, int tx, int ty, int team) {
        int tw = tw(kind), th = th(kind);
        clearOne(tx - 1, ty - 1, tx + tw, ty + th + (kind == Building.TURRET ? 0 : 1), World.GRASS);
        if (kind != Building.TURRET) clearOne(tx, ty + th, tx + tw - 1, ty + th + 1, World.DIRT);
        Building b = w.addBuilding(kind, tx, ty, team);
        b.doorUp = ty > H / 2;
        if (kind == Building.FORT) {
            b.aim = (float) (ty > H / 2 ? -Math.PI * 0.25 : Math.PI * 0.75);
        }
        return this;
    }

    MapData flagTeam(int sector, int tx, int ty) {
        Sector s = w.sectors[sector];
        s.fx = (tx + 0.5f) * World.TILE;
        s.fy = (ty + 0.5f) * World.TILE;
        clearOne(tx - 1, ty - 1, tx + 1, ty + 1, World.DIRT);
        return this;
    }

    void blockBuildings() {
        for (Building b : w.buildings) {
            for (int y = b.ty; y < b.ty + b.th; y++) {
                for (int x = b.tx; x < b.tx + b.tw; x++) {
                    if (x >= 0 && y >= 0 && x < W && y < H) {
                        w.blocked[y * W + x] = true;
                    }
                }
            }
        }
    }

    void finish4(UnitType[] extra1, UnitType[] extra2, UnitType[] extra3, UnitType[] extra4, int difficulty) {
        owners();
        connect();
        blockBuildings();

        UnitType[] start = {UnitType.BATEDOR, UnitType.BATEDOR, UnitType.ATIRADOR, UnitType.BAZUCA, UnitType.JIPE};
        UnitType[][] extras = {null, extra1, extra2, extra3, extra4};
        for (int team = 1; team <= 4; team++) {
            Building f = w.forts[team];
            if (f == null) continue;
            float cx = f.x + (f.x < W * World.TILE / 2 ? 6.0f : -6.0f) * World.TILE;
            float cy = f.y + (f.y < H * World.TILE / 2 ? 6.0f : -6.0f) * World.TILE;
            spawn(team, startList[team] != null ? startList[team] : start, cx, cy);
            spawn(team, extras[team], cx, cy);
            if (difficulty >= 2) spawn(team, new UnitType[]{UnitType.BATEDOR, UnitType.BATEDOR}, cx, cy);
        }
        armies();
    }

    /** Base padrão da equipa inimiga no canto superior direito (e a do jogador no canto oposto). */
    MapData homes() {
        place(Building.FORT, W - 7, 2, World.ENEMY);
        place(Building.FACT_ROBOT, W - 14, 3, World.ENEMY);
        place(Building.TURRET, W - 7, 9, World.ENEMY);
        int n = w.sectors.length;
        int cols = W / (w.sectors[0].x1 - w.sectors[0].x0 + 1);
        flag(cols - 1, W - 10, 8);
        return this;
    }

    // ---------------------------------------------------------------- níveis desequilibrados de propósito

    /**
     * Os setores dados começam já desta equipa, com os edifícios que lá estão (sem espelho), e com um batedor de
     * guarda junto à bandeira: sem um robô da cor do dono, a bandeira ficava logo neutra.
     */
    MapData own(int team, int... sectors) {
        for (int s : sectors) owned.add(new int[]{s, team});
        return this;
    }

    /** Substitui as tropas iniciais habituais de uma equipa (os extras do nível e da dificuldade somam-se). */
    MapData start(int team, UnitType... list) {
        startList[team] = list;
        return this;
    }

    /** Um grupo de tropas da equipa que começa à volta da quadrícula (tx, ty), fora da base (sem espelho). */
    MapData army(int team, int tx, int ty, UnitType... list) {
        armyAt.add(new float[]{team, (tx + 0.5f) * World.TILE, (ty + 0.5f) * World.TILE});
        armyUnits.add(list);
        return this;
    }

    /** Forte reforçado (ou enfraquecido): a vida do forte da equipa é multiplicada por mult. */
    MapData fortHp(int team, float mult) {
        fortMult[team] = mult;
        return this;
    }

    /** Pedestal com a relíquia da equipa (e o espelho, com a relíquia da outra equipa). */
    MapData relic(int team, int tx, int ty) {
        clear(tx - 1, ty - 1, tx + 1, ty + 1, World.DIRT);
        w.relics.add(new World.Relic(team, (tx + 0.5f) * World.TILE, (ty + 0.5f) * World.TILE));
        w.relics.add(new World.Relic(mirrorTeam(team), (W - 1 - tx + 0.5f) * World.TILE, (H - 1 - ty + 0.5f) * World.TILE));
        return this;
    }

    MapData vehicle(UnitType t, int tx, int ty) {
        clear(tx - 1, ty - 1, tx + 1, ty + 1, World.GRASS);
        for (int k = 0; k < 2; k++) {
            float x = ((k == 0 ? tx : W - 1 - tx) + 0.5f) * World.TILE;
            float y = ((k == 0 ? ty : H - 1 - ty) + 0.5f) * World.TILE;
            Unit u = w.addUnit(t, World.NEUTRAL, x, y);
            u.crew = null;
            u.hp = u.maxHp * 0.7f;
            u.angle = u.aim = k == 0 ? 0.6f : 0.6f + (float) Math.PI;
        }
        return this;
    }

    // ---------------------------------------------------------------- acabamento

    /** Liga setores aos edifícios, define donos iniciais, garante caminhos e coloca as tropas. */
    void finish(UnitType[] playerExtra, UnitType[] enemyExtra, int difficulty) {
        owners();
        connect();
        blockBuildings();

        UnitType[] start = {UnitType.BATEDOR, UnitType.BATEDOR, UnitType.BATEDOR, UnitType.ATIRADOR, UnitType.BAZUCA, UnitType.JIPE};
        for (int team = 1; team <= 2; team++) {
            Building f = w.forts[team];
            // concentra as tropas à frente do forte, do lado do centro do mapa
            float cx = f.x + Math.signum(W * World.TILE / 2 - f.x) * 3.5f * World.TILE;
            float cy = f.y + Math.signum(H * World.TILE / 2 - f.y) * 3.5f * World.TILE;
            spawn(team, startList[team] != null ? startList[team] : start, cx, cy);
            spawn(team, team == World.PLAYER ? playerExtra : enemyExtra, cx, cy);
            if (team == World.ENEMY && difficulty >= 2) spawn(team, new UnitType[]{UnitType.BATEDOR, UnitType.BATEDOR}, cx, cy);
        }
        armies();
    }

    private void armies() {
        for (int i = 0; i < armyAt.size(); i++) {
            float[] a = armyAt.get(i);
            spawn((int) a[0], armyUnits.get(i), a[1], a[2]);
        }
        for (int[] o : owned) {
            Sector s = w.sectors[o[0]];
            spawn(o[1], new UnitType[]{UnitType.BATEDOR}, s.fx + World.TILE, s.fy + World.TILE * 0.5f);
        }
    }

    /**
     * Liga os edifícios aos setores e define os donos iniciais: o setor de cada forte é da equipa do forte,
     * os setores de own() são da equipa indicada e os restantes são neutros. Os edifícios passam para o dono
     * do setor (exceto os fortes). Aplica também o reforço dos fortes (fortHp).
     */
    private void owners() {
        for (Building b : w.buildings) {
            b.sector = w.sectorAt(b.x, b.y);
            if (b.sector != null) b.sector.buildings.add(b);
        }
        for (Sector s : w.sectors) {
            s.owner = World.NEUTRAL;
            for (Building b : s.buildings) if (b.kind == Building.FORT) s.owner = b.team;
        }
        for (int[] o : owned) w.sectors[o[0]].owner = o[1];
        for (Building b : w.buildings) if (b.team != World.NEUTRAL && b.sector != null && b.sector.owner == World.NEUTRAL) b.team = World.NEUTRAL;
        for (Building b : w.buildings) if (b.sector != null && b.sector.owner != World.NEUTRAL && b.kind != Building.FORT) b.team = b.sector.owner;
        for (int t = 1; t < fortMult.length; t++) {
            Building f = w.forts[t];
            if (f != null && fortMult[t] != 1) { f.maxHp *= fortMult[t]; f.hp = f.maxHp; }
        }
    }

    private void spawn(int team, UnitType[] list, float cx, float cy) {
        if (list == null) return;
        for (UnitType t : list) {
            float[] p = w.freeSpot(cx, cy, t.radius);
            Unit u = w.addUnit(t, team, p[0], p[1]);
            u.angle = u.aim = (float) Math.atan2(H * World.TILE / 2 - p[1], W * World.TILE / 2 - p[0]);
        }
    }

    /** Abre caminho (terra ou ponte) até tudo o que tem de ser alcançável a partir da base do jogador. */
    void connect() {
        // Para níveis de 4 equipes, tenta conectar todos os setores e edifícios
        for (int pass = 0; pass < 100; pass++) {
            boolean[] seen = reach();
            int[] target = null;
            
            // Primeiro tenta conectar setores
            for (Sector s : w.sectors) {
                int tx = (int) (s.fx / World.TILE), ty = (int) (s.fy / World.TILE);
                if (!seen[ty * W + tx]) { 
                    target = new int[]{tx, ty}; 
                    break; 
                }
            }
            
            // Se todos os setores estão conectados, tenta conectar edifícios
            if (target == null) {
                for (Building b : w.buildings) {
                    int tx = (int) (b.isFactory() ? b.doorX() : b.x) / (int) World.TILE;
                    int ty = (int) (b.isFactory() ? b.doorY() : b.y + b.th * World.TILE / 2 + World.TILE / 2) / (int) World.TILE;
                    if (!b.isFactory()) ty = Math.min(H - 2, ty);
                    if (!w.blockedTile(tx, ty) && !seen[ty * W + tx]) { 
                        target = new int[]{tx, ty}; 
                        break; 
                    }
                }
            }
            
            // Se tudo está conectado, termina
            if (target == null) return;
            
            // Encontra o ponto alcançável mais próximo
            int best = -1;
            float bd = Float.MAX_VALUE;
            for (int i = 0; i < W * H; i++) {
                if (!seen[i]) continue;
                float d = World.dist(i % W, i / W, target[0], target[1]);
                if (d < bd) { bd = d; best = i; }
            }
            if (best < 0) return;
            carve(best % W, best / W, target[0], target[1]);
        }
    }

    private void carve(int x0, int y0, int x1, int y1) {
        float d = World.dist(x0, y0, x1, y1);
        int steps = Math.max(1, (int) (d * 2));
        for (int i = 0; i <= steps; i++) {
            float f = (float) i / steps;
            int x = Math.round(x0 + (x1 - x0) * f), y = Math.round(y0 + (y1 - y0) * f);
            for (int dy = 0; dy <= 1; dy++)
                for (int dx = 0; dx <= 1; dx++) {
                    int ax = x + dx, ay = y + dy;
                    if (ax <= 0 || ay <= 0 || ax >= W - 1 || ay >= H - 1) continue;
                    if (isBuilding(ax, ay)) continue;
                    int c = w.tileAt(ax, ay);
                    if (c == World.WATER) setRaw(ax, ay, World.BRIDGE);
                    else if (c == World.ROCK || c == World.TREE) setRaw(ax, ay, World.DIRT);
                }
        }
    }

    boolean[] reach() {
        boolean[] seen = new boolean[W * H];
        ArrayDeque<Integer> q = new ArrayDeque<>();
        
        // Adiciona todas as bases como pontos de partida
        for (int team = 1; team <= 4; team++) {
            Building f = w.forts[team];
            if (f == null) continue;
            for (int y = f.ty - 1; y <= f.ty + f.th; y++)
                for (int x = f.tx - 1; x <= f.tx + f.tw; x++)
                    if (!w.blockedTile(x, y) && !seen[y * W + x]) { seen[y * W + x] = true; q.add(y * W + x); }
        }
        
        while (!q.isEmpty()) {
            int n = q.poll();
            int nx = n % W, ny = n / W;
            int[][] d = {{1, 0}, {-1, 0}, {0, 1}, {0, -1}};
            for (int[] k : d) {
                int ax = nx + k[0], ay = ny + k[1];
                if (w.blockedTile(ax, ay)) continue;
                int m = ay * W + ax;
                if (seen[m]) continue;
                seen[m] = true;
                q.add(m);
            }
        }
        return seen;
    }
}
