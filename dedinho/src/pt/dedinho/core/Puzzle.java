package pt.dedinho.core;

import pt.setorzero.core.Gfx;

/**
 * Quebra-cabeças: uma imagem com um animal cortada em peças retangulares. O tabuleiro mostra a sombra do animal e
 * as linhas das peças; arrastar cada peça para o seu lugar. Peça largada no lugar errado do tabuleiro: "oh-oh" e
 * volta para o lado; largada fora do tabuleiro, fica onde a criança a deixou. Níveis (cada um mais difícil): 2, 3, 4,
 * 6, 8 e 9 peças; 12 peças sem a sombra do animal; e 16 peças sem a sombra nem as linhas das peças.
 */
final class Puzzle extends Atividade {
    static final int[][] GRELHA = {{2, 1}, {3, 1}, {2, 2}, {3, 2}, {4, 2}, {3, 3}, {4, 3}, {4, 4}};
    static final int MAX_NIVEL = 7, MAXN = 16, DEDOS = 10, SEM_SOMBRA = 6, SEM_LINHAS = 7;

    int nivel, erros, cols, rows, n, animal, fundo, ultimo = -1;
    /** Centro atual da peça, centro onde descansa fora do tabuleiro, escala atual. */
    final float[] x = new float[MAXN], y = new float[MAXN], rx = new float[MAXN], ry = new float[MAXN], esc = new float[MAXN];
    final float[] abana = new float[MAXN];
    final boolean[] posta = new boolean[MAXN];
    /** Ordem de desenho (a última fica por cima). */
    final int[] ordem = new int[MAXN];
    private final int[] dedo = new int[DEDOS];
    private final float[] ox = new float[DEDOS], oy = new float[DEDOS], andou = new float[DEDOS];
    float festa;

    Puzzle(Dedinho d) {
        super(d);
        for (int i = 0; i < DEDOS; i++) dedo[i] = -1;
    }

    @Override String chave() { return "puzzle"; }

    @Override int maxNivel() { return MAX_NIVEL; }

    @Override void entrar() {
        nivel = nivel("puzzle", MAX_NIVEL);
        ronda();
    }

    void ronda() {
        cols = GRELHA[nivel][0];
        rows = GRELHA[nivel][1];
        n = cols * rows;
        erros = 0;
        festa = 0;
        for (int i = 0; i < DEDOS; i++) dedo[i] = -1;
        do animal = d.rnd.nextInt(Arte.ANIMAIS); while (animal == ultimo);
        ultimo = animal;
        fundo = Arte.FUNDOS[d.rnd.nextInt(Arte.FUNDOS.length)];
        // lugares de descanso: uma grelha ao lado do tabuleiro (deitado) ou por baixo (ao alto), por ordem baralhada
        int tc = colsRepouso(), tr = (n + tc - 1) / tc;
        int[] lugar = new int[n];
        for (int i = 0; i < n; i++) lugar[i] = i;
        for (int i = n - 1; i > 0; i--) {
            int j = d.rnd.nextInt(i + 1), t = lugar[i];
            lugar[i] = lugar[j];
            lugar[j] = t;
        }
        float[] a = areaRepouso();
        for (int i = 0; i < n; i++) {
            int l = lugar[i];
            rx[i] = a[0] + a[2] * ((l % tc) + 0.5f) / tc + (d.rnd.nextFloat() - 0.5f) * 2 * d.u;
            ry[i] = a[1] + a[3] * ((l / tc) + 0.5f) / tr + (d.rnd.nextFloat() - 0.5f) * 2 * d.u;
            x[i] = rx[i];
            y[i] = d.h + ph();
            esc[i] = escRepouso();
            posta[i] = false;
            abana[i] = 0;
            ordem[i] = i;
        }
    }

    // ---------------------------------------------------------------- geometria

    float bw() {
        boolean deitado = d.w >= d.h;
        return deitado ? Math.min(d.w * 0.52f, d.h * 0.74f / 0.75f) : Math.min(d.w * 0.84f, d.h * 0.45f / 0.75f);
    }

    float bh() { return bw() * 0.75f; }

    float bx() { return d.w >= d.h ? Math.max(d.w * 0.05f, 20 * d.u) : (d.w - bw()) / 2; }

    float by() { return d.w >= d.h ? (d.h - bh()) / 2 : 20 * d.u; }

    float pw() { return bw() / cols; }

    float ph() { return bh() / rows; }

    float lugarX(int i) { return bx() + pw() * ((i % cols) + 0.5f); }

    float lugarY(int i) { return by() + ph() * ((i / cols) + 0.5f); }

    /** Zona onde as peças esperam: x, y, largura, altura (à direita do tabuleiro deitado, por baixo ao alto). */
    float[] areaRepouso() {
        if (d.w >= d.h) {
            float x0 = bx() + bw() + 3 * d.u;
            return new float[]{x0, d.h * 0.05f, d.w - x0 - 2 * d.u, d.h * 0.9f};
        }
        float y0 = by() + bh() + 4 * d.u;
        return new float[]{3 * d.u, y0, d.w - 6 * d.u, d.h - y0 - 3 * d.u};
    }

    float escCols(int tc) {
        float[] a = areaRepouso();
        int tr = (n + tc - 1) / tc;
        return Math.min(a[2] / tc / pw(), a[3] / tr / ph()) * 0.92f;
    }

    /** Colunas da zona de espera: as que deixam as peças maiores. */
    int colsRepouso() {
        int melhor = 1;
        for (int tc = 2; tc <= n; tc++) if (escCols(tc) > escCols(melhor) + 0.01f) melhor = tc;
        return melhor;
    }

    /** Escala das peças fora do tabuleiro, para caberem todas. */
    float escRepouso() { return Math.max(0.3f, Math.min(0.85f, escCols(colsRepouso()))); }

    boolean agarrada(int i) {
        for (int k = 0; k < DEDOS; k++) if (dedo[k] == i) return true;
        return false;
    }

    boolean noTabuleiro(float px, float py) {
        return px > bx() && px < bx() + bw() && py > by() && py < by() + bh();
    }

    // ---------------------------------------------------------------- toques

    @Override void down(int id, float px, float py) {
        if (festa > 0 || id < 0 || id >= DEDOS) { d.brilho(px, py); return; }
        int melhor = -1;
        for (int k = n - 1; k >= 0 && melhor < 0; k--) {
            int i = ordem[k];
            if (posta[i] || agarrada(i)) continue;
            float hw = pw() * esc[i] / 2 + 2 * d.u, hh = ph() * esc[i] / 2 + 2 * d.u;
            if (Math.abs(px - x[i]) < hw && Math.abs(py - y[i]) < hh) melhor = i;
        }
        if (melhor < 0) { d.brilho(px, py); return; }
        dedo[id] = melhor;
        ox[id] = x[melhor] - px;
        oy[id] = y[melhor] - py;
        andou[id] = 0;
        paraCima(melhor);
        d.tocar(Som.TOQUE, 0.5f, 1);
    }

    void paraCima(int i) {
        int k = 0;
        while (ordem[k] != i) k++;
        for (; k < n - 1; k++) ordem[k] = ordem[k + 1];
        ordem[n - 1] = i;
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
        if (Dedinho.dist(x[i], y[i], lugarX(i), lugarY(i)) < Math.min(pw(), ph()) * 0.42f) {
            posta[i] = true;
            d.tocar(Som.CERTO, 0.8f, 1);
            d.fx.burst(d.rnd, lugarX(i), lugarY(i), 0, 10, 40 * d.u, 2.4f * d.u, Particulas.ESTRELA);
            boolean todas = true;
            for (int j = 0; j < n; j++) if (!posta[j]) todas = false;
            if (todas) acabar();
        } else if (noTabuleiro(x[i], y[i])) {
            erros++;
            abana[i] = 0.6f;
            d.tocar(Som.OPS, 0.7f, 1);
        } else if (andou[id] < 2 * d.u) {
            abana[i] = 0.4f;
            d.tocar(Som.NOTA + 2 + i % 5, 0.5f, 1);
        } else {
            // fica onde a criança a largou (dentro do ecrã)
            rx[i] = Math.max(pw() * 0.3f, Math.min(d.w - pw() * 0.3f, x[i]));
            ry[i] = Math.max(ph() * 0.3f, Math.min(d.h - ph() * 0.3f, y[i]));
        }
    }

    void acabar() {
        festa = 3f;
        d.festa();
        d.tocarDepois(Arte.voz(animal), 0.8f, 1, 0.6f);
        nivel = ajustar(nivel, MAX_NIVEL, erros, n);
        d.premio(12, 2.4f);
        guardarNivel("puzzle", nivel);
    }

    @Override void update(float dt) {
        float k = Math.min(1, dt * 9), er = escRepouso();
        for (int i = 0; i < n; i++) {
            abana[i] = Math.max(0, abana[i] - dt);
            boolean ag = agarrada(i);
            float e = posta[i] || ag ? 1 : er;
            esc[i] += (e - esc[i]) * k;
            if (ag) continue;
            float tx = posta[i] ? lugarX(i) : rx[i], ty = posta[i] ? lugarY(i) : ry[i];
            x[i] += (tx - x[i]) * k;
            y[i] += (ty - y[i]) * k;
        }
        if (festa > 0) {
            festa -= dt;
            if (festa <= 0) ronda();
        }
    }

    // ---------------------------------------------------------------- desenho

    @Override void render(Gfx g) {
        float w = d.w, h = d.h, u = d.u, bx = bx(), by = by(), bw = bw(), bh = bh();
        Arte.degrade(g, 0, 0, w, h, 0xFFEDE7F6, 0xFFD1C4E9);
        g.color(0x33000000);
        g.fillRoundRect(bx - 1.5f * u, by - 1.5f * u + u, bw + 3 * u, bh + 3 * u, 2 * u);
        g.color(0xFFFFFFFF);
        g.fillRoundRect(bx - 1.5f * u, by - 1.5f * u, bw + 3 * u, bh + 3 * u, 2 * u);
        g.color(0xFFF3EFFA);
        g.fillRect(bx, by, bw, bh);
        // sombra do animal no tabuleiro e linhas das peças, para ajudar (os níveis mais difíceis não as têm)
        if (nivel < SEM_SOMBRA) {
            g.save();
            g.translate(bx, by);
            g.clip(0, 0, bw, bh);
            Arte.animal(new Arte.Silhueta(g, 0x24311B92), animal, bw * 0.5f, bh * 0.5f, bh * 0.27f, d.tempo, false);
            g.restore();
        }
        if (nivel < SEM_LINHAS) {
            g.color(0xFFD1C4E9);
            for (int c = 1; c < cols; c++) g.line(bx + c * pw(), by, bx + c * pw(), by + bh, 0.6f * u);
            for (int r = 1; r < rows; r++) g.line(bx, by + r * ph(), bx + bw, by + r * ph(), 0.6f * u);
        }
        for (int i = 0; i < n; i++) if (posta[i]) peca(g, i, x[i], y[i], esc[i], false);
        for (int k = 0; k < n; k++) {
            int i = ordem[k];
            if (!posta[i]) peca(g, i, x[i], y[i], esc[i], agarrada(i));
        }
        if (festa > 0 && festa < 2.5f) {
            float f = Math.min(1, (2.5f - festa) * 3);
            g.color(Arte.alpha(0xFFFFD23F, f));
            g.strokeRoundRect(bx - u, by - u, bw + 2 * u, bh + 2 * u, 1.5f * u, 1.2f * u);
        }
        if (festa <= 0 && d.parado > Dedinho.DICA) {
            int i = primeira();
            if (i >= 0) {
                g.color(Arte.alpha(0xFFFFC107, 0.5f + 0.4f * (float) Math.sin(d.tempo * 6)));
                g.strokeRect(lugarX(i) - pw() / 2, lugarY(i) - ph() / 2, pw(), ph(), 0.8f * u);
            }
        }
    }

    private void peca(Gfx g, int i, float cx, float cy, float s, boolean ag) {
        float pw = pw(), ph = ph(), u = d.u;
        if (abana[i] > 0) cx += (float) Math.sin(abana[i] * 40) * abana[i] * pw * 0.08f;
        g.save();
        g.translate(cx, cy);
        g.scale(s * (ag ? 1.04f : 1f));
        g.translate(-pw / 2, -ph / 2);
        if (!posta[i]) {
            g.color(ag ? 0x44000000 : 0x2A000000);
            g.fillRoundRect(u * 0.6f, u * (ag ? 1.6f : 1f), pw, ph, u);
        }
        g.save();
        g.clip(0, 0, pw, ph);
        g.translate(-(i % cols) * pw, -(i / cols) * ph);
        Arte.cena(g, animal, fundo, bw(), bh(), d.tempo);
        g.restore();
        if (!posta[i]) {
            g.color(0xFFFFFFFF);
            g.strokeRect(0, 0, pw, ph, 0.7f * u / Math.max(0.3f, s));
        }
        g.restore();
    }

    int primeira() {
        for (int i = 0; i < n; i++) if (!posta[i] && !agarrada(i)) return i;
        return -1;
    }

    @Override float[] dica() {
        int i = primeira();
        if (festa > 0 || i < 0) return null;
        float f = suave(((d.tempo * 0.45f) % 1 - 0.15f) / 0.6f);
        return new float[]{rx[i] + (lugarX(i) - rx[i]) * f, ry[i] + (lugarY(i) - ry[i]) * f, 1};
    }
}
