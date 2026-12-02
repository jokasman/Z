package pt.setorzero.core;

/**
 * Mede o efeito bola de neve em partidas IA contra IA (as duas IAs com a mesma dificuldade): em quantas partidas
 * ganha quem tinha mais setores ao fim de 2 minutos (e de 5). Não corre no CI; serve para comparar regras.
 *
 *   java -cp build/test pt.setorzero.core.Snowball [partidas por nível e dificuldade]
 */
public final class Snowball {
    static final float[] AT = {120, 300};

    public static void main(String[] a) {
        int n = a.length > 0 ? Integer.parseInt(a[0]) : 4;
        // níveis clássicos de 2 exércitos, simétricos (1 a 11)
        report("níveis 1-11 (simétricos)", 0, 10, n);
        // níveis de 2 exércitos desequilibrados de propósito (Cerco, Linha, Bastião)
        int first = -1, last = -1;
        for (Level L : Level.ALL) if (L.idx >= 14 && L.teams == 2) { if (first < 0) first = L.idx; last = L.idx; }
        if (first >= 0) report("níveis " + (first + 1) + "-" + (last + 1) + " (desequilibrados)", first, last, n);
    }

    static void report(String title, int from, int to, int n) {
        int[] lead = new int[AT.length], leadWins = new int[AT.length], leadLoses = new int[AT.length], ties = new int[AT.length];
        int unitLead = 0, unitLeadWins = 0, unitLeadLoses = 0;
        int games = 0, draws = 0;
        float minutes = 0;
        for (int li = from; li <= to; li++) {
            Level L = Level.ALL[li];
            if (L.teams != 2) continue;
            for (int diff = 0; diff < 3; diff++) {
                for (int s = 0; s < n; s++) {
                    World w = new World(30000 + li * 101 + diff * 17 + s, diff, L);
                    w.ais.add(new Ai(w, World.PLAYER, diff));
                    w.ais.add(new Ai(w, World.ENEMY, diff));
                    int[] leader = new int[AT.length];
                    int byUnits = -1;
                    int k = 0, steps = 0;
                    while (w.winner < 0 && steps < 30 * 60 * 25) {
                        w.update(Game.STEP);
                        steps++;
                        if (byUnits < 0 && w.time >= AT[0]) {
                            int u1 = w.unitCount(World.PLAYER), u2 = w.unitCount(World.ENEMY);
                            byUnits = u1 > u2 ? World.PLAYER : u2 > u1 ? World.ENEMY : 0;
                        }
                        while (k < AT.length && w.time >= AT[k]) {
                            int s1 = w.ownedSectors(World.PLAYER), s2 = w.ownedSectors(World.ENEMY);
                            leader[k++] = s1 > s2 ? World.PLAYER : s2 > s1 ? World.ENEMY : 0;
                        }
                    }
                    // quem acabou antes de um dos instantes conta como líder nesse instante (o vencedor)
                    for (; k < AT.length; k++) leader[k] = w.winner > 0 ? w.winner : 0;
                    if (byUnits > 0) {
                        unitLead++;
                        if (w.winner == byUnits) unitLeadWins++;
                        else if (w.winner > 0) unitLeadLoses++;
                    }
                    games++;
                    minutes += w.time / 60;
                    if (w.winner <= 0) draws++;
                    for (int t = 0; t < AT.length; t++) {
                        if (leader[t] == 0) { ties[t]++; continue; }
                        lead[t]++;
                        if (w.winner == leader[t]) leadWins[t]++;
                        else if (w.winner > 0) leadLoses[t]++;
                    }
                }
            }
        }
        System.out.printf("%s: %d partidas, %d sem vencedor aos 25 min, duração média %.1f min%n", title, games, draws, minutes / games);
        for (int t = 0; t < AT.length; t++) {
            System.out.printf("  quem tinha mais setores aos %d min: ganhou %d de %d (%.0f%%), perdeu %d, sem vencedor %d; empatados em setores %d%n",
                (int) (AT[t] / 60), leadWins[t], lead[t], lead[t] == 0 ? 0 : 100f * leadWins[t] / lead[t], leadLoses[t],
                lead[t] - leadWins[t] - leadLoses[t], ties[t]);
        }
        System.out.printf("  quem tinha mais unidades aos 2 min: ganhou %d de %d (%.0f%%), perdeu %d%n",
            unitLeadWins, unitLead, unitLead == 0 ? 0 : 100f * unitLeadWins / unitLead, unitLeadLoses);
    }
}
