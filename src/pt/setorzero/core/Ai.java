package pt.setorzero.core;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Map;

/** Comandante controlado pelo computador: escolhe a produção, defende, captura bandeiras e ataca o forte. */
public final class Ai {
    private final World w;
    public final int team;
    private final float think;
    private final int assault;
    private final int difficulty;
    private float t;
    /** Parte do exército que pode ficar de guarda aos setores (fácil, normal, difícil). */
    private static final float[] GUARD_SHARE = {0.15f, 0.3f, 0.45f};
    /** Guardas: unidade → setor que guarda. Ordem de inserção para as partidas serem reproduzíveis. */
    private final LinkedHashMap<Unit, Sector> guards = new LinkedHashMap<>();
    /** Unidades com tarefa especial neste pensamento (relíquias, fugir do fogo): ficam fora do resto. */
    private final java.util.HashSet<Unit> busy = new java.util.HashSet<>();
    /** Relíquias: o grupo que vai buscar a relíquia inimiga. */
    private final ArrayList<Unit> raiders = new ArrayList<>();
    private static final float T = World.TILE;

    /** difficulty: 0 fácil, 1 normal, 2 difícil. */
    public Ai(World w, int team, int difficulty) {
        this.w = w;
        this.team = team;
        this.think = difficulty == 0 ? 3f : difficulty == 1 ? 1.6f : 1f;
        this.assault = difficulty == 0 ? 14 : difficulty == 1 ? 11 : 9;
        this.difficulty = difficulty;
        w.prodMult[team] = (difficulty == 0 ? 0.75f : difficulty == 1 ? 1f : 1.25f) * (team != World.PLAYER ? w.level.enemyProd : 1f);
        t = think * 0.5f;
    }

    void update(float dt) {
        t -= dt;
        if (t > 0) return;
        t = think;
        production();
        ArrayList<Unit> mine = new ArrayList<>();
        for (Unit u : w.units) if (u.alive && u.team == team) mine.add(u);
        if (mine.isEmpty()) return;
        busy.clear();
        guard(mine);
        escapeFire(mine);
        relicPlay(mine);
        defend(mine);
        board(mine);
        attackOrCapture(mine);
    }

    // ---------------------------------------------------------------- guardas

    /** Quantos guardas tem este setor. */
    public int guardsIn(Sector s) {
        int n = 0;
        for (Sector g : guards.values()) if (g == s) n++;
        return n;
    }

    public boolean isGuard(Unit u) { return guards.containsKey(u); }

    /** Valor de um setor para guardar: fábricas e canhões vivos pesam mais. */
    private int importance(Sector s) {
        int v = s.idx == w.level.keySector ? 8 : 1;
        World.Relic r = w.relicOf(team);
        if (r != null && s.contains(r.hx, r.hy)) v += 5;
        for (Building b : s.buildings) {
            if (!b.alive) continue;
            if (b.isFactory()) v += 3;
            else if (b.kind == Building.TURRET) v += 2;
        }
        return v;
    }

    /**
     * Um setor só é nosso enquanto lá estiver um robô nosso, por isso a IA deixa guardas. Quantos depende da
     * dificuldade: no fácil só guarda o setor de fábrica mais valioso, com um robô e só se tiver tropas de sobra;
     * no normal deixa um robô em cada setor, os mais valiosos primeiro, até 30% do exército; no difícil deixa dois
     * nos setores com fábricas ou canhões e um nos restantes, até 45% do exército.
     */
    private void guard(ArrayList<Unit> mine) {
        guards.entrySet().removeIf(e -> !e.getKey().alive || e.getKey().team != team
            || e.getValue().owner != team && e.getValue().owner != World.NEUTRAL);
        ArrayList<Sector> list = new ArrayList<>();
        for (Sector s : w.sectors) {
            World.Relic relic = w.relicOf(team);
            boolean relicHere = relic != null && s.contains(relic.hx, relic.hy);
            if (w.homeLocked(s) && !relicHere || doomed(s.fx, s.fy)) continue;
            if (s.owner == team || s.owner == World.NEUTRAL && guardsIn(s) > 0) list.add(s);
        }
        list.sort((a, b) -> importance(b) - importance(a));
        int budget = (int) (mine.size() * GUARD_SHARE[difficulty]);
        LinkedHashMap<Sector, Integer> want = new LinkedHashMap<>();
        int total = 0;
        for (Sector s : list) {
            int imp = importance(s);
            boolean key = s.idx == w.level.keySector;
            if (difficulty == 0 && !key && (imp < 4 || !want.isEmpty())) continue;
            int n = Math.min(key ? 1 + difficulty : difficulty == 2 && imp > 1 ? 2 : 1, Math.max(budget - total, key ? 1 : 0));
            if (n <= 0) break;
            want.put(s, n);
            total += n;
        }
        // larga os guardas de setores que já não se guardam, ou a mais
        LinkedHashMap<Sector, Integer> have = new LinkedHashMap<>();
        for (Iterator<Map.Entry<Unit, Sector>> it = guards.entrySet().iterator(); it.hasNext(); ) {
            Map.Entry<Unit, Sector> e = it.next();
            Integer max = want.get(e.getValue());
            int n = have.containsKey(e.getValue()) ? have.get(e.getValue()) : 0;
            if (max == null || n >= max) it.remove();
            else have.put(e.getValue(), n + 1);
        }
        // completa com os robôs livres mais perto (de preferência a pé)
        for (Map.Entry<Sector, Integer> e : want.entrySet()) {
            Sector s = e.getKey();
            int n = have.containsKey(s) ? have.get(s) : 0;
            while (n < e.getValue()) {
                Unit best = null;
                float bd = Float.MAX_VALUE;
                for (Unit u : mine) {
                    if (guards.containsKey(u) || busy.contains(u) || u.order == Unit.BOARD || u.order == Unit.ATTACK) continue;
                    float d = World.dist(u.x, u.y, s.fx, s.fy) * (u.type.vehicle ? 1.5f : 1f);
                    if (s.contains(u.x, u.y)) d *= 0.3f;
                    if (d < bd) { bd = d; best = u; }
                }
                if (best == null) break;
                guards.put(best, s);
                n++;
            }
        }
        // cada guarda fica no seu setor; se a bandeira ficou neutra, vai tocar-lhe
        for (Map.Entry<Unit, Sector> e : guards.entrySet()) {
            Unit u = e.getKey();
            Sector s = e.getValue();
            boolean inside = s.contains(u.x, u.y);
            ArrayList<Unit> one = new ArrayList<>();
            one.add(u);
            if (s.owner == World.NEUTRAL) {
                if (World.dist(u.ox, u.oy, s.fx, s.fy) > World.TILE || u.order == Unit.IDLE) w.orderMove(one, s.fx, s.fy, true);
            } else if (!inside && (u.order == Unit.IDLE || World.dist(u.ox, u.oy, s.fx, s.fy) > 2 * World.TILE)) {
                w.orderMove(one, s.fx, s.fy + World.TILE, true);
            }
        }
    }

    private boolean isEnemy(int t) { return t != World.NEUTRAL && !w.allied(t, team); }

    private Building nearestEnemyFort() {
        Building home = w.forts[team];
        Building target = null;
        float bd = Float.MAX_VALUE;
        for (int t = 1; t <= w.level.teams; t++) {
            if (w.allied(t, team)) continue;
            Building f = w.forts[t];
            if (f != null && f.alive) {
                float d = World.dist(home != null ? home.x : 0, home != null ? home.y : 0, f.x, f.y);
                if (d < bd) { bd = d; target = f; }
            }
        }
        return target;
    }

    private void production() {
        int enemyVeh = 0, enemyAll = 0;
        for (Unit u : w.units) {
            if (!u.alive || !isEnemy(u.team)) continue;
            enemyAll++;
            if (u.type.vehicle) enemyVeh++;
        }
        float v = enemyAll == 0 ? 0.2f : (float) enemyVeh / enemyAll;
        for (Building b : w.buildings) {
            if (!b.isFactory() || b.team != team) continue;
            if (b.making != null && !b.justMade) continue;
            b.justMade = false;
            if (b.kind == Building.FACT_VEH) {
                b.making = w.rnd.nextFloat() < 0.4f ? UnitType.JIPE : UnitType.TANQUE;
            } else {
                float wb = 0.4f * (1 - v) + 0.15f, wa = 0.25f * (1 - v) + 0.05f, wz = 0.2f + 0.6f * v;
                float r = w.rnd.nextFloat() * (wb + wa + wz);
                b.making = r < wb ? UnitType.BATEDOR : r < wb + wa ? UnitType.ATIRADOR : UnitType.BAZUCA;
            }
        }
    }

    private boolean available(Unit u) {
        return u.order == Unit.IDLE && u.auto == null;
    }

    /** Responde a inimigos perto do forte e das fábricas. */
    private void defend(ArrayList<Unit> mine) {
        for (Building b : w.buildings) {
            if (b.team != team || !b.alive || !(b.kind == Building.FORT || b.isFactory())) continue;
            Unit threat = null;
            float td = 7 * World.TILE;
            for (Unit e : w.units) {
                if (!e.alive || !isEnemy(e.team)) continue;
                float d = World.dist(b.x, b.y, e.x, e.y);
                if (d < td) { td = d; threat = e; }
            }
            if (threat == null) continue;
            ArrayList<Unit> send = new ArrayList<>();
            for (Unit u : mine) {
                if (u.order == Unit.ATTACK || u.order == Unit.BOARD || guards.containsKey(u) || busy.contains(u)) continue;
                if (World.dist(u.x, u.y, threat.x, threat.y) < 14 * World.TILE) send.add(u);
                if (send.size() >= 6) break;
            }
            if (!send.isEmpty()) w.orderMove(send, threat.x, threat.y, true);
        }
    }

    /** Infantaria parada perto de um veículo abandonado vai ocupá-lo. */
    private void board(ArrayList<Unit> mine) {
        for (Unit v : w.units) {
            if (!v.alive || v.team != World.NEUTRAL) continue;
            boolean claimed = false;
            for (Unit u : mine) if (u.order == Unit.BOARD && u.target == v) { claimed = true; break; }
            if (claimed) continue;
            Unit best = null;
            float bd = 16 * World.TILE;
            for (Unit u : mine) {
                if (u.type.vehicle || !available(u) || guards.containsKey(u) || busy.contains(u)) continue;
                float d = World.dist(u.x, u.y, v.x, v.y);
                if (d < bd) { bd = d; best = u; }
            }
            if (best != null) w.orderBoard(best, v);
        }
    }

    private void attackOrCapture(ArrayList<Unit> mine) {
        Building target = nearestEnemyFort();
        Building home = w.forts[team];
        // guarnição: os dois mais próximos do forte ficam
        ArrayList<Unit> free = new ArrayList<>();
        for (Unit u : mine) if (available(u) && !guards.containsKey(u) && !busy.contains(u)) free.add(u);
        if (target != null && doomed(target.x, target.y)) target = null;
        Sector key = w.level.keySector >= 0 ? w.sectors[w.level.keySector] : null;
        if (mine.size() > 6 && home != null) {
            for (int k = 0; k < 2 && !free.isEmpty(); k++) {
                Unit best = null;
                float bd = Float.MAX_VALUE;
                for (Unit u : free) {
                    float d = World.dist(u.x, u.y, home.x, home.y);
                    if (d < bd) { bd = d; best = u; }
                }
                if (bd < 8 * World.TILE) free.remove(best);
            }
        }
        if (free.isEmpty()) return;

        // Coroa: com a praça do inimigo, um robô rápido infiltra-se num canto do setor para parar o relógio
        if (key != null && w.level.holdToWin > 0 && key.owner != World.NEUTRAL && key.owner != team && !free.isEmpty()) {
            Unit spy = null;
            float bd = Float.MAX_VALUE;
            for (Unit u : free) {
                float d = World.dist(u.x, u.y, key.fx, key.fy) / u.type.speed;
                if (d < bd) { bd = d; spy = u; }
            }
            float cx = tilePx(spy.x < key.fx ? key.x0 + 1.5f : key.x1 - 0.5f), cy = tilePx(spy.y < key.fy ? key.y0 + 1.5f : key.y1 - 0.5f);
            free.remove(spy);
            busy.add(spy);
            if (World.dist(spy.ox, spy.oy, cx, cy) > T || spy.order == Unit.IDLE) w.orderMove(one(spy), cx, cy, false);
        }
        int owned = w.ownedSectors(team);
        boolean go = target != null && target.alive && mine.size() >= assault && (owned >= 4 || w.time > 240);
        // Coroa (sempre) e Sinal (enquanto não for nosso): o exército vai para o setor-chave e não para o forte
        boolean toKey = key != null && (w.level.holdToWin > 0 || key.owner != team);
        if (toKey) go = mine.size() >= assault * 0.6f || key.owner != World.NEUTRAL && key.owner != team;
        if (w.level.relicsToWin > 0) go = false;
        if (go) {
            ArrayList<Unit> army = new ArrayList<>();
            for (Unit u : mine) if ((available(u) || u.order == Unit.AMOVE) && !guards.containsKey(u) && !busy.contains(u)) army.add(u);
            int keep = Math.min(2, army.size() / 5);
            for (int i = 0; i < keep; i++) army.remove(army.size() - 1);
            if (army.size() >= assault * 0.6f || toKey && army.size() >= 3) {
                if (toKey) w.orderMove(army, key.fx, key.fy, true);
                else w.orderMove(army, target.x, target.y, true);
                return;
            }
        }

        // capturar bandeiras: os setores mais vantajosos e mais perto
        for (Unit u : free) {
            Sector best = null;
            float bs = Float.MAX_VALUE;
            for (Sector s : w.sectors) {
                if (w.allied(s.owner, team) || doomed(s.fx, s.fy)) continue;
                int need = s.owner == World.NEUTRAL ? 2 : 4;
                if (hasGun(s)) need += 2;
                if (s == key) need += 4;
                if (heading(mine, s) >= need) continue;
                float score = World.dist(u.x, u.y, s.fx, s.fy) / World.TILE;
                if (isEnemy(s.owner)) score += 6;
                if (hasGun(s)) score += 6;
                for (Building b : s.buildings) if (b.isFactory()) score -= 5;
                if (s == key) score -= 25;
                if (score < bs) { bs = score; best = s; }
            }
            if (best == null) {
                // tudo atribuído: junta-se ao setor inimigo mais próximo, ou ao forte
                if (target != null && target.alive && mine.size() >= assault / 2) {
                    ArrayList<Unit> one = new ArrayList<>();
                    one.add(u);
                    w.orderMove(one, target.x, target.y, true);
                }
                continue;
            }
            ArrayList<Unit> one = new ArrayList<>();
            one.add(u);
            float ox = (w.rnd.nextFloat() - 0.5f) * 0.6f * World.TILE, oy = (w.rnd.nextFloat() - 0.5f) * 0.6f * World.TILE;
            w.orderMove(one, best.fx + ox, best.fy + oy, true);
        }
    }

    // ---------------------------------------------------------------- fogo e relíquias

    /** Este ponto vai estar debaixo de lava daqui a pouco? */
    private boolean doomed(float x, float y) {
        if (w.level.firePulses <= 0) return false;
        float next = w.nextFire();
        float r = w.fireSafe(next >= 0 && next < 25 ? w.time + next + 0.01f : w.time);
        return w.outsideSafe(x, y, r, T);
    }

    private static ArrayList<Unit> one(Unit u) {
        ArrayList<Unit> l = new ArrayList<>();
        l.add(u);
        return l;
    }

    /** Anel de fogo: perto de cada avanço, quem vai ficar na lava recua para dentro do próximo retângulo seguro. */
    private void escapeFire(ArrayList<Unit> mine) {
        if (w.level.firePulses <= 0) return;
        float next = w.nextFire();
        if (next < 0 || next > 18) return;
        float r = w.fireSafe(w.time + next + 0.01f);
        float cx = w.W * T / 2, cy = w.H * T / 2, hw = r * w.W * T / 2 - 2 * T, hh = r * w.H * T / 2 - 2 * T;
        for (Unit u : mine) {
            if (!w.outsideSafe(u.x, u.y, r, T)) continue;
            busy.add(u);
            float tx = Math.max(cx - hw, Math.min(cx + hw, u.x)), ty = Math.max(cy - hh, Math.min(cy + hh, u.y));
            if (u.order != Unit.MOVE || World.dist(u.ox, u.oy, tx, ty) > 2 * T) w.orderMove(one(u), tx, ty, false);
        }
    }

    /**
     * Relíquias: quem leva a relíquia inimiga volta ao pedestal sem parar para lutar; se a nossa for roubada,
     * metade do exército caça o portador; se estiver caída, o mais perto vai tocar-lhe; um grupo de assalto
     * (2, 3 ou 4 conforme a dificuldade, os mais rápidos primeiro) vai buscar a relíquia inimiga.
     */
    private void relicPlay(ArrayList<Unit> mine) {
        if (w.level.relicsToWin <= 0) return;
        World.Relic own = w.relicOf(team), theirs = null;
        for (World.Relic r : w.relics) if (r.team != team) { theirs = r; break; }
        if (own == null || theirs == null) return;
        Unit carrier = theirs.carrier != null && theirs.carrier.team == team ? theirs.carrier : null;
        if (carrier != null) {
            busy.add(carrier);
            if (carrier.order != Unit.MOVE || World.dist(carrier.ox, carrier.oy, own.hx, own.hy) > T)
                w.orderMove(one(carrier), own.hx, own.hy, false);
        }
        if (own.carrier != null) {
            int hunters = Math.max(3, mine.size() / 2), n = 0;
            ArrayList<Unit> list = new ArrayList<>(mine);
            final Unit thief = own.carrier;
            list.sort((a, b) -> Float.compare(World.dist(a.x, a.y, thief.x, thief.y), World.dist(b.x, b.y, thief.x, thief.y)));
            for (Unit u : list) {
                if (n >= hunters) break;
                if (busy.contains(u) || guards.containsKey(u)) continue;
                busy.add(u);
                n++;
                if (u.target != thief) w.orderAttack(one(u), thief);
            }
        } else if (!own.home()) {
            Unit best = null;
            float bd = Float.MAX_VALUE;
            for (Unit u : mine) {
                if (busy.contains(u) || guards.containsKey(u)) continue;
                float d = World.dist(u.x, u.y, own.x, own.y);
                if (d < bd) { bd = d; best = u; }
            }
            if (best != null) {
                busy.add(best);
                if (World.dist(best.ox, best.oy, own.x, own.y) > T || best.order == Unit.IDLE) w.orderMove(one(best), own.x, own.y, true);
            }
        }
        raiders.removeIf(u -> !u.alive || u.team != team || u == carrier);
        if (theirs.carrier == null) {
            int want = Math.min(2 + difficulty, Math.max(1, mine.size() / 3));
            while (raiders.size() < want) {
                Unit best = null;
                float bd = Float.MAX_VALUE;
                for (Unit u : mine) {
                    if (busy.contains(u) || guards.containsKey(u) || raiders.contains(u) || u.order == Unit.BOARD) continue;
                    float d = World.dist(u.x, u.y, theirs.x, theirs.y) / u.type.speed;
                    if (d < bd) { bd = d; best = u; }
                }
                if (best == null) break;
                raiders.add(best);
            }
            for (Unit u : raiders) {
                busy.add(u);
                if (World.dist(u.ox, u.oy, theirs.x, theirs.y) > T || u.order == Unit.IDLE) w.orderMove(one(u), theirs.x, theirs.y, true);
            }
        } else if (carrier != null) {
            // escolta: o grupo acompanha o portador
            for (Unit u : raiders) {
                busy.add(u);
                if (World.dist(u.x, u.y, carrier.x, carrier.y) > 3 * T) w.orderMove(one(u), carrier.x, carrier.y, true);
            }
        } else raiders.clear();
    }

    /** Coordenada em quadrículas → píxeis do mundo. */
    private static float tilePx(float tile) { return tile * T; }

    private boolean hasGun(Sector s) {
        for (Building b : s.buildings) if (b.kind == Building.TURRET && b.alive && isEnemy(b.team)) return true;
        return false;
    }

    private int heading(ArrayList<Unit> mine, Sector s) {
        int n = 0;
        for (Unit u : mine)
            if (u.order == Unit.AMOVE && World.dist(u.ox, u.oy, s.fx, s.fy) < 2 * World.TILE) n++;
        return n;
    }
}
