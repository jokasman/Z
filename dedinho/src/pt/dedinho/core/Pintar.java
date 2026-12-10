package pt.dedinho.core;

import pt.setorzero.core.Gfx;

/**
 * Pintar com o dedo em arco-íris. Cada toque deixa um carimbo (estrela ou coração); o traço faz música
 * enquanto se arrasta. Os desenhos desaparecem sozinhos ao fim de uns segundos: não há botão de apagar.
 */
final class Pintar extends Atividade {
    static final int MAX = 5000, CMAX = 80, DEDOS = 10;
    /** Segundos que um traço fica inteiro e segundos a desaparecer. */
    static final float VIVE = 18, SOME = 6;

    final float[] x1 = new float[MAX], y1 = new float[MAX], x2 = new float[MAX], y2 = new float[MAX], nasc = new float[MAX];
    final int[] cor = new int[MAX];
    int ini, n;

    final float[] cx = new float[CMAX], cy = new float[CMAX], cnasc = new float[CMAX], crot = new float[CMAX];
    final int[] ccor = new int[CMAX], ctipo = new int[CMAX];
    int cini, cn;

    private final float[] px = new float[DEDOS], py = new float[DEDOS], andado = new float[DEDOS];
    private final boolean[] ativo = new boolean[DEDOS];
    int notas;

    Pintar(Dedinho d) { super(d); }

    @Override void entrar() {
        n = 0; ini = 0; cn = 0; cini = 0;
        for (int i = 0; i < DEDOS; i++) ativo[i] = false;
    }

    int corDedo(int id) { return Arte.arcoIris(d.tempo * 0.35f + id * 0.27f); }

    @Override void down(int id, float x, float y) {
        if (id < 0 || id >= DEDOS) return;
        ativo[id] = true;
        px[id] = x;
        py[id] = y;
        andado[id] = 0;
        int c = corDedo(id);
        int k = (cini + cn) % CMAX;
        if (cn == CMAX) cini = (cini + 1) % CMAX; else cn++;
        cx[k] = x; cy[k] = y; cnasc[k] = d.tempo; crot[k] = d.rnd.nextFloat() * 1.2f; ccor[k] = c; ctipo[k] = d.rnd.nextInt(2);
        nota(y, 0.5f);
        d.fx.burst(d.rnd, x, y, c, 6, 30 * d.u, 1.8f * d.u, Particulas.ESTRELA);
    }

    private void nota(float y, float vol) {
        int i = 7 - (int) (y / d.h * 8);
        d.tocar(Som.NOTA + Math.max(0, Math.min(7, i)), vol, 2);
        notas++;
        d.premio(0.12f);
    }

    @Override void move(int id, float x, float y) {
        if (id < 0 || id >= DEDOS || !ativo[id]) return;
        float dd = Dedinho.dist(x, y, px[id], py[id]);
        if (dd < 1.2f * d.u) return;
        int k = (ini + n) % MAX;
        if (n == MAX) ini = (ini + 1) % MAX; else n++;
        x1[k] = px[id]; y1[k] = py[id]; x2[k] = x; y2[k] = y; nasc[k] = d.tempo; cor[k] = corDedo(id);
        px[id] = x;
        py[id] = y;
        andado[id] += dd;
        if (andado[id] > 10 * d.u) {
            andado[id] = 0;
            nota(y, 0.22f);
            d.fx.add(x, y, (d.rnd.nextFloat() - 0.5f) * 20 * d.u, (d.rnd.nextFloat() - 0.5f) * 20 * d.u,
                0.6f, 1.6f * d.u, 0xFFFFFFFF, Particulas.ESTRELA, d.rnd);
        }
    }

    @Override void up(int id) { if (id >= 0 && id < DEDOS) ativo[id] = false; }

    @Override void update(float dt) {
        while (n > 0 && d.tempo - nasc[ini] > VIVE + SOME) { ini = (ini + 1) % MAX; n--; }
        while (cn > 0 && d.tempo - cnasc[cini] > VIVE + SOME) { cini = (cini + 1) % CMAX; cn--; }
    }

    private float opaco(float nasceu) {
        float idade = d.tempo - nasceu;
        return idade < VIVE ? 1 : Math.max(0, 1 - (idade - VIVE) / SOME);
    }

    @Override void render(Gfx g) {
        float w = d.w, h = d.h, u = d.u;
        g.color(0xFFFBF6EA);
        g.fillRect(0, 0, w, h);
        g.color(0xFFF1E8D2);
        float passo = 10 * u;
        for (float yy = passo / 2; yy < h; yy += passo)
            for (float xx = passo / 2; xx < w; xx += passo) g.fillCircle(xx, yy, u * 0.5f);
        for (int j = 0; j < cn; j++) {
            int k = (cini + j) % CMAX;
            float a = opaco(cnasc[k]);
            float cresce = Math.min(1, (d.tempo - cnasc[k]) * 6);
            g.color(Arte.alpha(ccor[k], a));
            if (ctipo[k] == 0) Arte.estrela(g, cx[k], cy[k], 6 * u * (0.5f + 0.5f * cresce), crot[k]);
            else Arte.coracao(g, cx[k], cy[k], 5 * u * (0.5f + 0.5f * cresce));
        }
        float larg = 4.5f * u;
        for (int j = 0; j < n; j++) {
            int k = (ini + j) % MAX;
            g.color(Arte.alpha(cor[k], opaco(nasc[k])));
            g.line(x1[k], y1[k], x2[k], y2[k], larg);
        }
    }

    @Override float[] dica() {
        float f = (d.tempo * 0.3f) % 1;
        return new float[]{d.w * (0.25f + 0.5f * f), d.h * 0.55f + (float) Math.sin(f * 6.283f) * d.h * 0.15f, 1};
    }
}
