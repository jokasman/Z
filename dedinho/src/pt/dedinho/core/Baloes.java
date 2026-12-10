package pt.dedinho.core;

import pt.setorzero.core.Gfx;

/** Balões que sobem devagar; um toque rebenta-os em confetes. De vez em quando sobe um balão dourado. */
final class Baloes extends Atividade {
    static final int MAX = 12;
    final float[] x = new float[MAX], y = new float[MAX], r = new float[MAX], vy = new float[MAX], fase = new float[MAX];
    final int[] cor = new int[MAX];
    final boolean[] ouro = new boolean[MAX], rosto = new boolean[MAX];
    int n, rebentados, nascidos;
    private float proximo;

    Baloes(Dedinho d) { super(d); }

    @Override void entrar() {
        n = 0;
        proximo = 0;
        // começa já com alguns balões no ecrã, para haver logo onde tocar
        for (int i = 0; i < 3; i++) nascer(d.h * (0.35f + 0.22f * i));
    }

    int quantos() { return Math.max(4, Math.min(MAX, (int) (d.w / (22 * d.u)))); }

    void nascer(float py) {
        if (n == MAX) return;
        float rr = d.u * (11 + d.rnd.nextFloat() * 3);
        float px = rr + d.rnd.nextFloat() * Math.max(1, d.w - 2 * rr);
        for (int t = 0; t < 6; t++) {
            boolean perto = false;
            for (int i = 0; i < n; i++) if (Math.abs(x[i] - px) < rr * 1.8f && Math.abs(y[i] - py) < rr * 3) perto = true;
            if (!perto) break;
            px = rr + d.rnd.nextFloat() * Math.max(1, d.w - 2 * rr);
        }
        nascidos++;
        x[n] = px;
        y[n] = py;
        boolean dourado = nascidos % 9 == 0;
        r[n] = dourado ? rr * 1.15f : rr;
        vy[n] = d.h / (8f + d.rnd.nextFloat() * 3f);
        fase[n] = d.rnd.nextFloat() * 6.28f;
        cor[n] = dourado ? 0xFFFFC107 : Arte.VIVAS[d.rnd.nextInt(Arte.VIVAS.length)];
        ouro[n] = dourado;
        rosto[n] = d.rnd.nextInt(3) == 0;
        n++;
    }

    private void remover(int i) {
        n--;
        x[i] = x[n]; y[i] = y[n]; r[i] = r[n]; vy[i] = vy[n]; fase[i] = fase[n];
        cor[i] = cor[n]; ouro[i] = ouro[n]; rosto[i] = rosto[n];
    }

    float bx(int i) { return x[i] + (float) Math.sin(d.tempo * 1.3f + fase[i]) * 3 * d.u; }

    @Override void update(float dt) {
        for (int i = 0; i < n; i++) {
            y[i] -= vy[i] * dt;
            if (y[i] < -r[i] * 1.3f) { remover(i); i--; }
        }
        proximo -= dt;
        if (proximo <= 0 && n < quantos()) {
            nascer(d.h + 15 * d.u);
            proximo = 0.6f + d.rnd.nextFloat() * 0.6f;
        }
    }

    @Override void down(int id, float px, float py) {
        int melhor = -1;
        float dm = Float.MAX_VALUE;
        for (int i = 0; i < n; i++) {
            float dd = Dedinho.dist(px, py, bx(i), y[i] + r[i] * 0.1f);
            if (dd < r[i] * 1.3f && dd < dm) { dm = dd; melhor = i; }
        }
        if (melhor < 0) { d.brilho(px, py); return; }
        rebentar(melhor);
    }

    void rebentar(int i) {
        float px = bx(i), py = y[i];
        rebentados++;
        d.premio(ouro[i] ? 3.7f : 0.7f);
        d.tocar(Som.POP, 0.8f, 0.85f + d.rnd.nextFloat() * 0.3f);
        d.tocarDepois(Som.NOTA + d.rnd.nextInt(8), 0.45f, 2, 0.05f);
        d.fx.burst(d.rnd, px, py, cor[i], 16, 55 * d.u, 2.4f * d.u, Particulas.CONFETE);
        d.fx.burst(d.rnd, px, py, 0, ouro[i] ? 24 : 7, 40 * d.u, 2.6f * d.u, Particulas.ESTRELA);
        d.fx.anel(d.rnd, px, py, r[i], cor[i]);
        if (ouro[i]) {
            d.tocarDepois(Som.VIVA, 0.7f, 1, 0.15f);
            d.fx.burst(d.rnd, px, py, 0xFFFF6F91, 8, 30 * d.u, 3 * d.u, Particulas.CORACAO);
        }
        remover(i);
    }

    @Override void render(Gfx g) {
        float w = d.w, h = d.h, u = d.u;
        Arte.degrade(g, 0, 0, w, h, 0xFF5BB8F5, 0xFFC9EBFF);
        for (int i = 0; i < 4; i++) {
            float cx = ((d.tempo * (4 + i * 2) * u + i * w * 0.3f) % (w + 30 * u)) - 15 * u;
            Arte.nuvem(g, cx, (12 + i * 14) * u, (5 + (i % 2) * 2) * u);
        }
        g.color(0xFF7ED36B);
        g.fillOval(w * 0.2f, h * 1.02f, w * 0.5f, h * 0.12f);
        g.fillOval(w * 0.78f, h * 1.03f, w * 0.45f, h * 0.12f);
        for (int i = 0; i < n; i++) {
            float px = bx(i);
            if (ouro[i]) {
                g.color(Arte.alpha(0xFFFFF59D, 0.45f + 0.25f * (float) Math.sin(d.tempo * 6)));
                g.fillCircle(px, y[i], r[i] * 1.25f);
            }
            Arte.balao(g, px, y[i], r[i], cor[i], d.tempo + fase[i], rosto[i] || ouro[i]);
            if (ouro[i]) {
                g.color(0xFFFFFFFF);
                Arte.estrela(g, px + r[i] * 0.35f, y[i] - r[i] * 0.45f, r[i] * 0.16f, d.tempo * 2);
            }
        }
    }

    @Override float[] dica() {
        int melhor = -1;
        for (int i = 0; i < n; i++) {
            if (y[i] < d.h * 0.25f || y[i] > d.h * 0.8f || Dedinho.dist(bx(i), y[i], d.botaoX(), d.botaoY()) < r[i] + d.botaoR() * 2) continue;
            if (melhor < 0 || y[i] > y[melhor]) melhor = i;
        }
        return melhor < 0 ? null : new float[]{bx(melhor), y[melhor]};
    }
}
