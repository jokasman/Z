package pt.dedinho.core;

import pt.setorzero.core.Gfx;

/**
 * Encaixar formas: arrastar cada peça para o buraco com a mesma forma. As peças têm cores diferentes mas os
 * buracos são todos da mesma cor, por isso só a forma ajuda. Buraco errado: "oh-oh" e a peça volta ao sítio.
 * Níveis: 2, 3, 4 e 5 formas.
 */
final class Formas extends Atividade {
    static final int MAXN = 5, MAX_NIVEL = 3, DEDOS = 10;
    static final int[] CORES = {0xFFFF5A5F, 0xFF4D96FF, 0xFFFFD23F, 0xFF3BCEAC, 0xFF9B5DE5};

    int n, nivel, erros;
    /** Forma de cada peça; buraco = posição (da esquerda) do buraco da peça; casa = posição da peça em baixo. */
    final int[] tipo = new int[MAXN], buraco = new int[MAXN], casa = new int[MAXN], cor = new int[MAXN];
    final float[] x = new float[MAXN], y = new float[MAXN], abana = new float[MAXN];
    final boolean[] posta = new boolean[MAXN];
    private final int[] dedo = new int[DEDOS];
    private final float[] ox = new float[DEDOS], oy = new float[DEDOS], andou = new float[DEDOS];
    float festa;

    Formas(Dedinho d) {
        super(d);
        for (int i = 0; i < DEDOS; i++) dedo[i] = -1;
    }

    @Override void entrar() {
        nivel = nivel("formas", MAX_NIVEL);
        ronda();
    }

    void ronda() {
        n = 2 + nivel;
        erros = 0;
        festa = 0;
        for (int i = 0; i < DEDOS; i++) dedo[i] = -1;
        int[] formas = baralhar(Arte.FORMAS);
        int[] cores = baralhar(CORES.length);
        int[] b = baralhar(n), c = baralhar(n);
        // as peças nunca ficam por baixo do seu buraco (senão bastava empurrar para cima)
        for (int t = 0; t < 20 && n > 1; t++) {
            boolean igual = false;
            for (int i = 0; i < n; i++) if (b[i] == c[i]) igual = true;
            if (!igual) break;
            c = baralhar(n);
        }
        for (int i = 0; i < n; i++) {
            tipo[i] = formas[i];
            cor[i] = CORES[cores[i]];
            buraco[i] = b[i];
            casa[i] = c[i];
            posta[i] = false;
            abana[i] = 0;
            x[i] = casaX(i);
            y[i] = d.h + r() * 2;
        }
    }

    int[] baralhar(int k) {
        int[] a = new int[k];
        for (int i = 0; i < k; i++) a[i] = i;
        for (int i = k - 1; i > 0; i--) {
            int j = d.rnd.nextInt(i + 1), t = a[i];
            a[i] = a[j];
            a[j] = t;
        }
        return a;
    }

    float x0() { return d.w * 0.15f; }

    float largura() { return d.w * 0.7f; }

    float r() { return Math.min(9.5f * d.u, largura() / n * 0.3f); }

    float buracoX(int k) { return x0() + largura() * (k + 0.5f) / n; }

    float buracoY() { return d.h * 0.36f; }

    float casaX(int i) { return x0() + largura() * (casa[i] + 0.5f) / n; }

    float casaY() { return d.h * 0.8f; }

    float alvoX(int i) { return posta[i] ? buracoX(buraco[i]) : casaX(i); }

    float alvoY(int i) { return posta[i] ? buracoY() : casaY(); }

    boolean agarrada(int i) {
        for (int k = 0; k < DEDOS; k++) if (dedo[k] == i) return true;
        return false;
    }

    @Override void down(int id, float px, float py) {
        if (festa > 0 || id < 0 || id >= DEDOS) { d.brilho(px, py); return; }
        int melhor = -1;
        float dm = Float.MAX_VALUE;
        for (int i = 0; i < n; i++) {
            if (posta[i] || agarrada(i)) continue;
            float dd = Dedinho.dist(px, py, x[i], y[i]);
            if (dd < r() * 1.5f && dd < dm) { dm = dd; melhor = i; }
        }
        if (melhor < 0) { d.brilho(px, py); return; }
        dedo[id] = melhor;
        ox[id] = x[melhor] - px;
        oy[id] = y[melhor] - py;
        andou[id] = 0;
        d.tocar(Som.TOQUE, 0.5f, 0.9f + melhor * 0.1f);
    }

    @Override void move(int id, float px, float py) {
        if (id < 0 || id >= DEDOS || dedo[id] < 0) return;
        int i = dedo[id];
        float nx = px + ox[id], ny = py + oy[id];
        andou[id] += Dedinho.dist(nx, ny, x[i], y[i]);
        x[i] = nx;
        y[i] = ny;
    }

    @Override void up(int id) {
        if (id < 0 || id >= DEDOS || dedo[id] < 0) return;
        int i = dedo[id];
        dedo[id] = -1;
        int k = -1;
        float dm = r() * 1.7f;
        for (int b = 0; b < n; b++) {
            float dd = Dedinho.dist(x[i], y[i], buracoX(b), buracoY());
            if (dd < dm) { dm = dd; k = b; }
        }
        if (k == buraco[i]) {
            posta[i] = true;
            d.tocar(Som.CERTO, 0.8f, 1);
            d.fx.burst(d.rnd, buracoX(k), buracoY(), 0, 10, 40 * d.u, 2.4f * d.u, Particulas.ESTRELA);
            d.fx.anel(d.rnd, buracoX(k), buracoY(), r() * 1.3f, cor[i]);
            boolean todas = true;
            for (int j = 0; j < n; j++) if (!posta[j]) todas = false;
            if (todas) acabar();
        } else if (k >= 0) {
            erros++;
            abana[i] = 0.6f;
            d.tocar(Som.OPS, 0.7f, 1);
        } else if (andou[id] < 2 * d.u) {
            abana[i] = 0.4f;
            d.tocar(Som.NOTA + tipo[i] + 2, 0.5f, 1);
        }
    }

    void acabar() {
        festa = 2.6f;
        d.festa();
        nivel = ajustar(nivel, MAX_NIVEL, erros, n);
        guardarNivel("formas", nivel);
        d.premio(12, 2.2f);
    }

    @Override void update(float dt) {
        for (int i = 0; i < n; i++) {
            abana[i] = Math.max(0, abana[i] - dt);
            if (agarrada(i)) continue;
            float k = Math.min(1, dt * 9);
            x[i] += (alvoX(i) - x[i]) * k;
            y[i] += (alvoY(i) - y[i]) * k;
        }
        if (festa > 0) {
            festa -= dt;
            if (festa <= 0) ronda();
        }
    }

    @Override void render(Gfx g) {
        float w = d.w, h = d.h, u = d.u, r = r();
        Arte.degrade(g, 0, 0, w, h, 0xFFFFF3E0, 0xFFFFE0B2);
        g.color(0xFFD7A86E);
        g.fillRoundRect(x0() - 3 * u, buracoY() - r * 2.1f + u, largura() + 6 * u, r * 4.2f, 4 * u);
        g.color(0xFFF2C38A);
        g.fillRoundRect(x0() - 3 * u, buracoY() - r * 2.1f, largura() + 6 * u, r * 4.2f, 4 * u);
        g.color(0x22FFFFFF);
        g.fillRoundRect(x0() - u, buracoY() - r * 1.9f, largura() + 2 * u, r * 1.1f, 3 * u);
        // buracos: todos da mesma cor
        for (int i = 0; i < n; i++) {
            g.color(0xFF7B5236);
            Arte.forma(g, tipo[i], buracoX(buraco[i]), buracoY(), r * 1.1f);
            g.color(0xFF5D3A22);
            Arte.forma(g, tipo[i], buracoX(buraco[i]), buracoY() + r * 0.08f, r * 1.0f);
        }
        g.color(0x33FFFFFF);
        g.fillRoundRect(x0(), casaY() - r * 1.6f, largura(), r * 3.2f, 3 * u);
        // peças: as postas primeiro, as agarradas por cima
        for (int pass = 0; pass < 3; pass++) {
            for (int i = 0; i < n; i++) {
                boolean ag = agarrada(i);
                if ((pass == 0) != posta[i] || (pass == 2) != ag) continue;
                peca(g, i, x[i], y[i], ag ? 1.12f : 1f, 1f);
            }
        }
        if (festa <= 0 && d.parado > Dedinho.DICA) {
            float[] p = dica();
            if (p != null) peca(g, primeira(), p[0], p[1], 1f, 0.45f);
        }
    }

    private void peca(Gfx g, int i, float px, float py, float esc, float alfa) {
        float r = r() * esc;
        float sx = abana[i] > 0 ? (float) Math.sin(abana[i] * 40) * abana[i] * r * 0.25f : 0;
        if (alfa >= 1) {
            g.color(0x33000000);
            Arte.forma(g, tipo[i], px + sx, py + r * 0.12f, r);
        }
        g.color(Arte.alpha(cor[i], alfa));
        Arte.forma(g, tipo[i], px + sx, py, r);
        g.color(Arte.alpha(0xFFFFFFFF, 0.35f * alfa));
        g.fillCircle(px + sx - r * 0.3f, py - r * 0.3f, r * 0.15f);
        if (alfa >= 1) {
            Arte.olhos(g, px + sx, py, r * 0.25f, r * 0.09f, d.tempo, i * 0.9f);
            Arte.sorriso(g, px + sx, py + r * 0.2f, r * 0.18f, r * 0.06f);
        }
    }

    int primeira() {
        for (int i = 0; i < n; i++) if (!posta[i] && !agarrada(i)) return i;
        return -1;
    }

    @Override float[] dica() {
        int i = primeira();
        if (festa > 0 || i < 0) return null;
        float f = suave(((d.tempo * 0.45f) % 1 - 0.15f) / 0.6f);
        return new float[]{casaX(i) + (buracoX(buraco[i]) - casaX(i)) * f, casaY() + (buracoY() - casaY()) * f, 1};
    }
}
