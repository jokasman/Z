package pt.dedinho.core;

import pt.setorzero.core.Gfx;

/**
 * Encaixar formas: arrastar cada peça para o buraco com a mesma forma. As peças têm cores diferentes mas os
 * buracos são todos da mesma cor, por isso só a forma ajuda. Buraco errado: "oh-oh" e a peça volta ao sítio.
 * Níveis (cada um mais difícil): 2, 3, 4 e 5 formas; 6 com o losango; 8 com as formas parecidas (hexágono,
 * pentágono, lua...); e, nos dois últimos, a mesma forma em dois tamanhos (3 formas × 2 e 4 formas parecidas × 2),
 * em que a peça pequena só entra no buraco pequeno.
 */
final class Formas extends Atividade {
    static final int MAXN = 8, MAX_NIVEL = 7, DEDOS = 10;
    static final int[] N = {2, 3, 4, 5, 6, 8, 6, 8};
    static final int DOIS_TAMANHOS = 6;
    static final float PEQUENA = 0.6f;
    static final int[] CORES = {0xFFFF5A5F, 0xFF4D96FF, 0xFFFFD23F, 0xFF3BCEAC, 0xFF9B5DE5, 0xFFFF9F1C, 0xFFF15BB5, 0xFF00BBF9};
    /** Formas que se confundem (para o último nível). */
    static final int[] PARECIDAS = {Arte.CIRCULO, Arte.HEXAGONO, Arte.PENTAGONO, Arte.QUADRADO, Arte.LOSANGO, Arte.TRIANGULO};

    int n, nivel, erros;
    /** Forma de cada peça; buraco = lugar do buraco da peça; casa = lugar da peça em baixo. */
    final int[] tipo = new int[MAXN], buraco = new int[MAXN], casa = new int[MAXN], cor = new int[MAXN];
    final float[] x = new float[MAXN], y = new float[MAXN], abana = new float[MAXN];
    final boolean[] posta = new boolean[MAXN], pequena = new boolean[MAXN];
    private final int[] dedo = new int[DEDOS];
    private final float[] ox = new float[DEDOS], oy = new float[DEDOS], andou = new float[DEDOS];
    float festa;

    Formas(Dedinho d) {
        super(d);
        for (int i = 0; i < DEDOS; i++) dedo[i] = -1;
    }

    @Override String chave() { return "formas"; }

    @Override int maxNivel() { return MAX_NIVEL; }

    @Override void entrar() {
        nivel = nivel("formas", MAX_NIVEL);
        ronda();
    }

    void ronda() {
        n = N[nivel];
        erros = 0;
        festa = 0;
        for (int i = 0; i < DEDOS; i++) dedo[i] = -1;
        // formas: as 5 básicas, mais o losango, depois todas; no último, só as que se confundem
        int[] formas;
        if (nivel <= 3) formas = baralhar(Arte.FORMAS);
        else if (nivel == 4) formas = baralhar(Arte.FORMAS + 1);
        else if (nivel < MAX_NIVEL) formas = baralhar(Arte.TODAS_FORMAS);
        else {
            int[] p = baralhar(PARECIDAS.length);
            formas = new int[p.length];
            for (int i = 0; i < p.length; i++) formas[i] = PARECIDAS[p[i]];
        }
        int[] cores = baralhar(CORES.length);
        int[] b = baralhar(n), c = baralhar(n);
        // as peças nunca ficam por baixo do seu buraco (senão bastava empurrar para cima): troca-se uma peça mal
        // posta com outra ao acaso, se a troca deixar as duas bem
        for (int t = 0; t < 400 && n > 1; t++) {
            int mau = -1;
            for (int i = 0; i < n && mau < 0; i++) if (porBaixo(b[i], c[i])) mau = i;
            if (mau < 0) break;
            int j = d.rnd.nextInt(n);
            if (!porBaixo(b[mau], c[j]) && !porBaixo(b[j], c[mau])) {
                int tt = c[mau];
                c[mau] = c[j];
                c[j] = tt;
            }
        }
        boolean dois = nivel >= DOIS_TAMANHOS;
        for (int i = 0; i < n; i++) {
            tipo[i] = formas[dois ? i / 2 : i];
            pequena[i] = dois && i % 2 == 1;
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

    boolean deitado() { return d.w >= d.h; }

    float x0() { return d.w * (deitado() ? 0.15f : 0.08f); }

    float largura() { return d.w * (deitado() ? 0.7f : 0.84f); }

    /** Lugares por fila (deitado até 5, ao alto até 3) e número de filas (as mesmas para buracos e peças). */
    int cols() {
        int m = deitado() ? 5 : 3, f = (n + m - 1) / m;
        return (n + f - 1) / f;
    }

    int rows() { return (n + cols() - 1) / cols(); }

    /** Zonas dos buracos (em cima) e das peças (em baixo): topo e altura. */
    float tabTopo() { return d.h * (deitado() ? 0.1f : 0.12f); }

    float tabAlt() { return d.h * (deitado() ? 0.46f : 0.43f); }

    float bandejaTopo() { return d.h * (deitado() ? 0.62f : 0.6f); }

    float bandejaAlt() { return d.h * (deitado() ? 0.36f : 0.37f); }

    float r() { return Math.min(Math.min(9.5f * d.u, largura() / cols() * 0.3f), Math.min(tabAlt(), bandejaAlt()) / rows() * 0.36f); }

    /** Raio da peça i (as pequenas são mais pequenas). */
    float rp(int i) { return r() * (pequena[i] ? PEQUENA : 1); }

    /** x de um lugar (as filas incompletas ficam ao centro). */
    float lugarX(int k) {
        int c = cols(), fila = k / c, nesta = Math.min(c, n - fila * c);
        return x0() + largura() * ((k % c) + 0.5f + (c - nesta) / 2f) / c;
    }

    float buracoX(int k) { return lugarX(k); }

    /** A peça no lugar c fica por baixo do buraco no lugar b (na mesma coluna)? */
    boolean porBaixo(int b, int c) { return Math.abs(lugarX(b) - lugarX(c)) < largura() / cols() * 0.5f; }

    float buracoY(int k) { return tabTopo() + tabAlt() * ((k / cols()) + 0.5f) / rows(); }

    float casaX(int i) { return lugarX(casa[i]); }

    float casaY(int i) { return bandejaTopo() + bandejaAlt() * ((casa[i] / cols()) + 0.5f) / rows(); }

    float alvoX(int i) { return posta[i] ? buracoX(buraco[i]) : casaX(i); }

    float alvoY(int i) { return posta[i] ? buracoY(buraco[i]) : casaY(i); }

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
            if (dd < Math.max(rp(i), r() * 0.8f) * 1.5f && dd < dm) { dm = dd; melhor = i; }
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
            float dd = Dedinho.dist(x[i], y[i], buracoX(b), buracoY(b));
            if (dd < dm) { dm = dd; k = b; }
        }
        if (k == buraco[i]) {
            posta[i] = true;
            d.tocar(Som.CERTO, 0.8f, 1);
            d.fx.burst(d.rnd, buracoX(k), buracoY(k), 0, 10, 40 * d.u, 2.4f * d.u, Particulas.ESTRELA);
            d.fx.anel(d.rnd, buracoX(k), buracoY(k), rp(i) * 1.3f, cor[i]);
            boolean todas = true;
            for (int j = 0; j < n; j++) if (!posta[j]) todas = false;
            if (todas) acabar();
        } else if (k >= 0) {
            erros++;
            abana[i] = 0.6f;
            d.tocar(Som.OPS, 0.7f, 1);
        } else if (andou[id] < 2 * d.u) {
            abana[i] = 0.4f;
            d.tocar(Som.NOTA + Math.min(7, tipo[i] % 6 + 2), 0.5f, 1);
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
        float t0 = buracoY(0) - r * 2.1f, t1 = buracoY(n - 1) + r * 2.1f;
        g.color(0xFFD7A86E);
        g.fillRoundRect(x0() - 3 * u, t0 + u, largura() + 6 * u, t1 - t0, 4 * u);
        g.color(0xFFF2C38A);
        g.fillRoundRect(x0() - 3 * u, t0, largura() + 6 * u, t1 - t0, 4 * u);
        g.color(0x22FFFFFF);
        g.fillRoundRect(x0() - u, t0 + r * 0.2f, largura() + 2 * u, r * 1.1f, 3 * u);
        // buracos: todos da mesma cor
        for (int i = 0; i < n; i++) {
            float rb = rp(i), bx = buracoX(buraco[i]), by = buracoY(buraco[i]);
            g.color(0xFF7B5236);
            Arte.forma(g, tipo[i], bx, by, rb * 1.1f);
            g.color(0xFF5D3A22);
            Arte.forma(g, tipo[i], bx, by + rb * 0.08f, rb * 1.0f);
        }
        g.color(0x33FFFFFF);
        float p0 = casaYlugar(0) - r * 1.6f, p1 = casaYlugar(n - 1) + r * 1.6f;
        g.fillRoundRect(x0(), p0, largura(), p1 - p0, 3 * u);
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

    float casaYlugar(int k) { return bandejaTopo() + bandejaAlt() * ((k / cols()) + 0.5f) / rows(); }

    private void peca(Gfx g, int i, float px, float py, float esc, float alfa) {
        float r = rp(i) * esc;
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
        return new float[]{casaX(i) + (buracoX(buraco[i]) - casaX(i)) * f, casaY(i) + (buracoY(buraco[i]) - casaY(i)) * f, 1};
    }
}
