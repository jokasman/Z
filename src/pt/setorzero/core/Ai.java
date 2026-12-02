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
        guard(mine);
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
    private static int importance(Sector s) {
        int v = 1;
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
            if (w.homeLocked(s)) continue;
            if (s.owner == team || s.owner == World.NEUTRAL && guardsIn(s) > 0) list.add(s);
        }
        list.sort((a, b) -> importance(b) - importance(a));
        int budget = (int) (mine.size() * GUARD_SHARE[difficulty]);
        LinkedHashMap<Sector, Integer> want = new LinkedHashMap<>();
        int total = 0;
        for (Sector s : list) {
            int imp = importance(s);
            if (difficulty == 0 && (imp < 4 || !want.isEmpty())) continue;
            int n = Math.min(difficulty == 2 && imp > 1 ? 2 : 1, budget - total);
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
                    if (guards.containsKey(u) || u.order == Unit.BOARD || u.order == Unit.ATTACK) continue;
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
                if (u.order == Unit.ATTACK || u.order == Unit.BOARD || guards.containsKey(u)) continue;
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
                if (u.type.vehicle || !available(u) || guards.containsKey(u)) continue;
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
        for (Unit u : mine) if (available(u) && !guards.containsKey(u)) free.add(u);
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

        int owned = w.ownedSectors(team);
        boolean go = target != null && target.alive && mine.size() >= assault && (owned >= 4 || w.time > 240);
        if (go) {
            ArrayList<Unit> army = new ArrayList<>();
            for (Unit u : mine) if ((available(u) || u.order == Unit.AMOVE) && !guards.containsKey(u)) army.add(u);
            int keep = Math.min(2, army.size() / 5);
            for (int i = 0; i < keep; i++) army.remove(army.size() - 1);
            if (army.size() >= assault * 0.6f) {
                w.orderMove(army, target.x, target.y, true);
                return;
            }
        }

        // capturar bandeiras: os setores mais vantajosos e mais perto
        for (Unit u : free) {
            Sector best = null;
            float bs = Float.MAX_VALUE;
            for (Sector s : w.sectors) {
                if (w.allied(s.owner, team)) continue;
                int need = s.owner == World.NEUTRAL ? 2 : 4;
                if (hasGun(s)) need += 2;
                if (heading(mine, s) >= need) continue;
                float score = World.dist(u.x, u.y, s.fx, s.fy) / World.TILE;
                if (isEnemy(s.owner)) score += 6;
                if (hasGun(s)) score += 6;
                for (Building b : s.buildings) if (b.isFactory()) score -= 5;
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
