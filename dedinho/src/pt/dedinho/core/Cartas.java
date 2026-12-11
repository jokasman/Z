package pt.dedinho.core;

import pt.setorzero.core.Gfx;

/**
 * Cartas das cores: um animal amigo vira uma carta do baralho para o monte e a criança procura na sua mão uma
 * carta da mesma cor (nos níveis mais altos, também serve a mesma figura) e põe-na no monte, com um toque ou a
 * arrastar. Se não tiver nenhuma, o baralho brilha e um toque nele dá uma carta que serve. Quando a mão fica
 * vazia há festa. Ninguém perde: o amigo só vira cartas. Carta que não serve: "oh-oh" e volta para a mão.
 * Níveis: 3 cartas e 3 cores, 4 cartas e 4 cores, cor ou figura com 3 figuras, 5 cartas com 4 figuras.
 */
final class Cartas extends Atividade {
    static final int MAX_NIVEL = 3, MAXM = 9, DEDOS = 10;
    static final int AMIGO = 0, CRIANCA = 1, FIM = 2;
    static final int[] CORES = {0xFFFF5A5F, 0xFFFFC21A, 0xFF2FBF71, 0xFF3F8CFF};
    static final int[] FIGURAS = {Arte.ESTRELA, Arte.CIRCULO, Arte.CORACAO, Arte.TRIANGULO};
    static final int[] MAO = {3, 4, 4, 5}, NCORES = {3, 4, 3, 4}, NFIG = {1, 1, 3, 4};
    static final float T_AMIGO = 0.9f, T_FIM = 3.2f;

    int nivel, erros, estado, amigo, maoN, jogadas;
    float t, vira, salta;
    /** Carta = cor * 4 + figura. */
    final int[] mao = new int[MAXM];
    final float[] mx = new float[MAXM], my = new float[MAXM], treme = new float[MAXM];
    /** Monte: as últimas cartas (a de cima é a última), com rotação. */
    final int[] monte = new int[4];
    final float[] monteRot = new float[4];
    int monteN;
    float topoX, topoY;
    private final int[] dedo = new int[DEDOS];
    private final float[] ox = new float[DEDOS], oy = new float[DEDOS], andou = new float[DEDOS];

    Cartas(Dedinho d) {
        super(d);
        for (int i = 0; i < DEDOS; i++) dedo[i] = -1;
    }

    static int cor(int carta) { return carta / 4; }

    static int fig(int carta) { return carta % 4; }

    @Override void entrar() {
        nivel = nivel("cartas", MAX_NIVEL);
        ronda();
    }

    void ronda() {
        erros = 0;
        jogadas = 0;
        monteN = 0;
        salta = 0;
        amigo = d.rnd.nextInt(Arte.ANIMAIS);
        for (int i = 0; i < DEDOS; i++) dedo[i] = -1;
        maoN = 0;
        int k = MAO[nivel];
        for (int i = 0; i < k; i++) {
            int c;
            int tentativas = 0;
            do c = aoAcaso(); while (temNaMao(c) && tentativas++ < 20);
            darCarta(c, i * 0.08f);
        }
        estado = AMIGO;
        t = -0.4f;
    }

    int aoAcaso() { return d.rnd.nextInt(NCORES[nivel]) * 4 + d.rnd.nextInt(NFIG[nivel]); }

    boolean temNaMao(int c) {
        for (int i = 0; i < maoN; i++) if (mao[i] == c) return true;
        return false;
    }

    void darCarta(int c, float atraso) {
        mao[maoN] = c;
        mx[maoN] = baralhoX();
        my[maoN] = baralhoY();
        treme[maoN] = 0;
        maoN++;
        d.tocarDepois(Som.VIRA, 0.5f, 1.1f, atraso);
    }

    int topo() { return monteN == 0 ? -1 : monte[(monteN - 1) % monte.length]; }

    /** A carta serve: mesma cor, ou (com várias figuras) a mesma figura. */
    boolean serve(int c) {
        int tp = topo();
        return tp >= 0 && (cor(c) == cor(tp) || (NFIG[nivel] > 1 && fig(c) == fig(tp)));
    }

    int servem() {
        int n = 0;
        for (int i = 0; i < maoN; i++) if (serve(mao[i])) n++;
        return n;
    }

    /** O amigo vira uma carta nova: quase sempre uma que a criança consegue seguir. */
    void amigoVira() {
        int tp = topo(), c = 0;
        boolean querServir = d.rnd.nextFloat() < 0.8f || jogadas == 0;
        for (int tent = 0; tent < 40; tent++) {
            c = aoAcaso();
            if (c == tp) continue;
            boolean ok = false;
            for (int i = 0; i < maoN; i++) {
                int m = mao[i];
                if (cor(m) == cor(c) || (NFIG[nivel] > 1 && fig(m) == fig(c))) ok = true;
            }
            if (ok == querServir) break;
        }
        monte[monteN % monte.length] = c;
        monteRot[monteN % monte.length] = (d.rnd.nextFloat() - 0.5f) * 0.4f;
        monteN++;
        topoX = baralhoX();
        topoY = baralhoY();
        vira = 0;
        d.tocar(Som.VIRA, 0.8f, 1);
        d.tocarDepois(Arte.voz(amigo), 0.6f, 1.1f, 0.25f);
        salta = 1;
    }

    // ---------------------------------------------------------------- medidas

    boolean deitado() { return d.w >= d.h; }

    float ch() { return deitado() ? d.h * 0.27f : Math.min(d.h * 0.16f, d.w * 0.24f); }

    float cw() { return ch() * 0.7f; }

    float monteX() { return d.w * (deitado() ? 0.5f : 0.6f); }

    float monteY() { return d.h * (deitado() ? 0.38f : 0.44f); }

    float baralhoX() { return d.w * (deitado() ? 0.28f : 0.24f); }

    float baralhoY() { return monteY(); }

    float amigoX() { return d.w * (deitado() ? 0.78f : 0.6f); }

    float amigoY() { return d.h * (deitado() ? 0.24f : 0.18f); }

    float amigoS() { return deitado() ? d.h * 0.1f : d.w * 0.12f; }

    float maoY() { return d.h * (deitado() ? 0.8f : 0.82f); }

    /** Lugar da carta i da mão: em fila, a encavalitar quando são muitas. */
    float maoX(int i) {
        float passo = Math.min(cw() * 1.15f, d.w * 0.9f / Math.max(1, maoN));
        return d.w / 2 + (i - (maoN - 1) / 2f) * passo;
    }

    boolean agarrada(int i) {
        for (int k = 0; k < DEDOS; k++) if (dedo[k] == i) return true;
        return false;
    }

    // ---------------------------------------------------------------- toques

    @Override void down(int id, float px, float py) {
        if (id < 0 || id >= DEDOS) return;
        if (estado == CRIANCA) {
            // carta da mão (de cima para baixo: a mais à direita fica por cima)
            for (int i = maoN - 1; i >= 0; i--) {
                if (agarrada(i)) continue;
                if (Math.abs(px - mx[i]) < cw() * 0.55f && Math.abs(py - my[i]) < ch() * 0.6f) {
                    dedo[id] = i;
                    ox[id] = mx[i] - px;
                    oy[id] = my[i] - py;
                    andou[id] = 0;
                    d.tocar(Som.TOQUE, 0.5f, 1.1f);
                    return;
                }
            }
            if (Math.abs(px - baralhoX()) < cw() * 0.7f && Math.abs(py - baralhoY()) < ch() * 0.7f) {
                tirar();
                return;
            }
        }
        if (Dedinho.dist(px, py, amigoX(), amigoY()) < amigoS() * 1.3f) {
            salta = 1;
            d.tocar(Arte.voz(amigo), 0.7f, 1);
            d.fx.burst(d.rnd, amigoX(), amigoY() - amigoS(), 0xFFFF6F91, 3, 25 * d.u, 2.2f * d.u, Particulas.CORACAO);
            return;
        }
        d.brilho(px, py);
    }

    /** Tocar no baralho: se nenhuma carta serve, dá uma que serve; se alguma serve, o baralho só abana. */
    void tirar() {
        if (servem() > 0 || maoN >= MAXM) {
            d.tocar(Som.TOQUE, 0.4f, 0.7f);
            d.fx.anel(d.rnd, baralhoX(), baralhoY(), cw() * 0.6f, 0xFFFFFFFF);
            return;
        }
        int tp = topo(), c;
        if (NFIG[nivel] > 1 && d.rnd.nextBoolean()) c = d.rnd.nextInt(NCORES[nivel]) * 4 + fig(tp);
        else c = cor(tp) * 4 + d.rnd.nextInt(NFIG[nivel]);
        darCarta(c, 0);
        d.fx.burst(d.rnd, baralhoX(), baralhoY(), 0, 8, 30 * d.u, 2 * d.u, Particulas.ESTRELA);
    }

    @Override void move(int id, float px, float py) {
        if (id < 0 || id >= DEDOS || dedo[id] < 0) return;
        int i = dedo[id];
        float nx = px + ox[id], ny = py + oy[id];
        andou[id] += Dedinho.dist(nx, ny, mx[i], my[i]);
        mx[i] = nx;
        my[i] = ny;
    }

    @Override void up(int id) {
        if (id < 0 || id >= DEDOS || dedo[id] < 0) return;
        int i = dedo[id];
        dedo[id] = -1;
        if (estado != CRIANCA) return;
        boolean noMonte = Math.abs(mx[i] - monteX()) < cw() * 1.1f && Math.abs(my[i] - monteY()) < ch() * 0.9f;
        if (noMonte || andou[id] < 2 * d.u) jogar(i);
    }

    void jogar(int i) {
        int c = mao[i];
        if (!serve(c)) {
            erros++;
            treme[i] = 0.6f;
            d.tocar(Som.OPS, 0.7f, 1);
            return;
        }
        topoX = mx[i];
        topoY = my[i];
        vira = 1;
        monte[monteN % monte.length] = c;
        monteRot[monteN % monte.length] = (d.rnd.nextFloat() - 0.5f) * 0.4f;
        monteN++;
        jogadas++;
        // tirar a carta da mão (os dedos que agarravam cartas à direita passam a apontar uma antes)
        for (int k = i; k < maoN - 1; k++) {
            mao[k] = mao[k + 1];
            mx[k] = mx[k + 1];
            my[k] = my[k + 1];
            treme[k] = treme[k + 1];
        }
        maoN--;
        for (int k = 0; k < DEDOS; k++) if (dedo[k] > i) dedo[k]--;
        d.tocar(Som.CERTO, 0.7f, 1);
        d.tocarDepois(Som.VIRA, 0.6f, 0.9f, 0.1f);
        d.fx.burst(d.rnd, monteX(), monteY(), CORES[cor(c)], 10, 40 * d.u, 2.4f * d.u, Particulas.ESTRELA);
        d.premio(1);
        t = 0;
        if (maoN == 0) acabar();
        else estado = AMIGO;
    }

    void acabar() {
        estado = FIM;
        t = 0;
        for (int k = 0; k < DEDOS; k++) dedo[k] = -1;
        d.festa();
        d.tocarDepois(Arte.voz(amigo), 0.8f, 1.2f, 0.6f);
        nivel = ajustar(nivel, MAX_NIVEL, erros, MAO[nivel]);
        guardarNivel("cartas", nivel);
        d.premio(10, 2.6f);
    }

    @Override void update(float dt) {
        t += dt;
        salta = Math.max(0, salta - dt * 2);
        vira = Math.min(1, vira + dt * 3);
        float f = Math.min(1, dt * 10);
        topoX += (monteX() - topoX) * f;
        topoY += (monteY() - topoY) * f;
        for (int i = 0; i < maoN; i++) {
            treme[i] = Math.max(0, treme[i] - dt);
            if (agarrada(i)) continue;
            mx[i] += (maoX(i) - mx[i]) * f;
            my[i] += (maoY() - my[i]) * f;
        }
        if (estado == AMIGO && t >= T_AMIGO) {
            amigoVira();
            estado = CRIANCA;
            t = 0;
        } else if (estado == FIM) {
            salta = Math.max(salta, (float) Math.abs(Math.sin(t * 6)) * 0.6f);
            if (t >= T_FIM) ronda();
        }
    }

    // ---------------------------------------------------------------- desenho

    /** Carta de frente: branca, com moldura da cor e a figura grande no meio. */
    static void carta(Gfx g, int c, float cx, float cy, float w, float h, float rot) {
        int cor = CORES[cor(c)], f = FIGURAS[fig(c)];
        g.save();
        g.translate(cx, cy);
        if (rot != 0) g.rotate(rot);
        g.color(0x33000000);
        g.fillRoundRect(-w / 2 + w * 0.03f, -h / 2 + w * 0.05f, w, h, w * 0.12f);
        g.color(0xFFFFFFFF);
        g.fillRoundRect(-w / 2, -h / 2, w, h, w * 0.12f);
        g.color(cor);
        g.strokeRoundRect(-w / 2 + w * 0.08f, -h / 2 + w * 0.08f, w * 0.84f, h - w * 0.16f, w * 0.07f, w * 0.07f);
        Arte.forma(g, f, 0, 0, w * 0.27f);
        Arte.forma(g, f, -w * 0.27f, -h / 2 + w * 0.26f, w * 0.08f);
        Arte.forma(g, f, w * 0.27f, h / 2 - w * 0.26f, w * 0.08f);
        g.color(0x55FFFFFF);
        g.fillCircle(-w * 0.08f, -w * 0.08f, w * 0.06f);
        g.restore();
    }

    @Override void render(Gfx g) {
        float w = d.w, h = d.h, u = d.u, cw = cw(), ch = ch();
        Arte.degrade(g, 0, 0, w, h, 0xFF2E7D5B, 0xFF1F6B4C);
        g.color(0x14FFFFFF);
        g.fillOval(w / 2, h * 0.45f, w * 0.48f, h * 0.36f);
        // amigo com as suas cartas
        float as = amigoS(), ay = amigoY() - (float) Math.sin(salta * Math.PI) * as * 0.3f;
        for (int k = 0; k < 3; k++) {
            g.save();
            g.translate(amigoX() + as * 1.4f, amigoY() + as * 0.6f);
            g.rotate((k - 1) * 0.25f);
            Arte.costas(g, -cw * 0.22f, -ch * 0.5f, cw * 0.44f, ch * 0.44f / 0.7f);
            g.restore();
        }
        g.color(0x33000000);
        g.fillOval(amigoX(), amigoY() + as * 1.05f, as * 0.9f, as * 0.15f);
        Arte.animal(g, amigo, amigoX(), ay, as, d.tempo, estado == AMIGO && t > T_AMIGO * 0.6f || estado == FIM && t < 1);
        // baralho (brilha quando nenhuma carta da mão serve)
        float bx = baralhoX(), by = baralhoY();
        if (estado == CRIANCA && servem() == 0) {
            g.color(Arte.alpha(0xFFFFF59D, 0.45f + 0.35f * (float) Math.sin(d.tempo * 5)));
            g.fillRoundRect(bx - cw / 2 - 2 * u, by - ch / 2 - 2 * u, cw + 4 * u, ch + 4 * u, cw * 0.18f);
        }
        for (int k = 3; k >= 0; k--) Arte.costas(g, bx - cw / 2 - k * u * 0.4f, by - ch / 2 - k * u * 0.4f, cw, ch);
        // monte
        int n = Math.min(monteN, monte.length);
        for (int k = n - 1; k >= 0; k--) {
            int idx = (monteN - 1 - k) % monte.length;
            if (k == 0) {
                float sx = Math.abs(vira * 2 - 1);
                float rot = monteRot[idx];
                if (vira < 0.5f) {
                    g.save();
                    g.translate(topoX, topoY);
                    g.rotate(rot);
                    Arte.costas(g, -cw * sx / 2, -ch / 2, cw * sx, ch);
                    g.restore();
                } else carta(g, monte[idx], topoX, topoY, cw * sx, ch, rot);
            } else carta(g, monte[idx], monteX(), monteY(), cw, ch, monteRot[idx]);
        }
        // mão da criança (as agarradas por cima)
        for (int pass = 0; pass < 2; pass++)
            for (int i = 0; i < maoN; i++) {
                if (agarrada(i) != (pass == 1)) continue;
                float sx = treme[i] > 0 ? (float) Math.sin(treme[i] * 40) * treme[i] * cw * 0.2f : 0;
                float e = pass == 1 ? 1.08f : 1;
                carta(g, mao[i], mx[i] + sx, my[i], cw * e, ch * e, pass == 1 ? 0 : (i - (maoN - 1) / 2f) * 0.04f);
            }
    }

    int primeiraQueServe() {
        for (int i = 0; i < maoN; i++) if (serve(mao[i]) && !agarrada(i)) return i;
        return -1;
    }

    @Override float[] dica() {
        if (estado != CRIANCA) return null;
        int i = primeiraQueServe();
        if (i < 0) return servem() == 0 ? new float[]{baralhoX(), baralhoY()} : null;
        float f = suave(((d.tempo * 0.45f) % 1 - 0.15f) / 0.6f);
        return new float[]{maoX(i) + (monteX() - maoX(i)) * f, maoY() + (monteY() - maoY()) * f, 1};
    }
}
