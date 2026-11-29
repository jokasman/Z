package pt.setorzero.core;

import java.util.ArrayDeque;

public class AccessibilityTest {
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

    public static void main(String[] args) {
        // Testa os níveis problemáticos individualmente
        Level L = Level.ALL[11]; // Nível 12 (Labirinto Subterrâneo)
        System.out.println("Testando nível: " + L.name);
        
        World w = new World(1, 1, L);
        
        // Verifica a acessibilidade para cada equipe
        for (int team = 1; team <= 4; team++) {
            Unit start = null;
            for (Unit u : w.units) if (u.team == team) { start = u; break; }
            if (start != null) {
                System.out.println("Verificando acessibilidade para equipe " + team);
                boolean[] seen = reach(w, start.x, start.y);
                
                // Verifica bandeiras
                for (Sector s : w.sectors) {
                    if (!at(w, seen, s.fx, s.fy)) {
                        System.out.println("  Bandeira inacessível: " + s.name);
                    }
                }
                
                // Verifica fábricas
                for (Building b : w.buildings) {
                    if (b.isFactory()) {
                        if (!at(w, seen, b.doorX(), b.doorY())) {
                            System.out.println("  Porta da fábrica inacessível: " + b.title() + " em " + b.sector.name);
                        }
                    }
                }
            }
        }
    }
}