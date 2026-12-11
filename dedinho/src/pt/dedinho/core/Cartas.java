package pt.dedinho.core;

import pt.setorzero.core.Gfx;

/**
 * Cartas das cores e dos números: um animal amigo vira uma carta do baralho para o monte e a criança procura na sua
 * mão uma carta que sirva e põe-na no monte, com um toque ou a arrastar. Cada carta tem uma cor, uma figura e um
 * número (o algarismo nos cantos e, no meio, tantas figuras como o número, para contar; a carta que cai no monte
 * conta-se em voz de notas). Se nenhuma servir, o baralho brilha e um toque nele dá uma carta que serve. Quando a
 * mão fica vazia há festa. Ninguém perde: o amigo só vira cartas. Carta que não serve: "oh-oh" e volta para a mão.
 * Níveis (cada um mais difícil): serve a mesma cor (3 e depois 4 cores); a mesma cor ou a mesma figura; a mesma
 * cor ou o mesmo número; só o mesmo número (1 a 5); só o número (1 a 6) com mais cartas e quase sempre só uma
 * certa; e, no último, números de 1 a 9 só com o algarismo (sem figuras para contar).
 */
final class Cartas extends Atividade {
    static final int MAX_NIVEL = 7, MAXM = 10, DEDOS = 10;
    static final int AMIGO = 0, CRIANCA = 1, FIM = 2;
    /** O que serve, por nível: a mesma cor, a mesma figura, o mesmo número (somados). */
    static final int R_COR = 1, R_FIG = 2, R_NUM = 4;
    static final int[] CORES = {0xFFFF5A5F, 0xFFFFC21A, 0xFF2FBF71, 0xFF3F8CFF};
    static final int[] FIGURAS = {Arte.ESTRELA, Arte.CIRCULO, Arte.CORACAO, Arte.TRIANGULO};
    static final int[] MAO = {3, 4, 4, 5, 5, 5, 6, 7}, NCORES = {3, 4, 3, 4, 3, 4, 4, 4}, NFIG = {1, 1, 3, 4, 1, 2, 4, 4};
    static final int[] NNUM = {3, 3, 3, 4, 3, 5, 6, 9};
    static final int[] REGRA = {R_COR, R_COR, R_COR | R_FIG, R_COR | R_FIG, R_COR | R_NUM, R_NUM, R_NUM, R_NUM};
    /** Níveis em que o amigo procura cartas que só deixam uma certa na mão; e o último, só com o algarismo. */
    static final boolean[] UMA = {false, false, false, false, false, false, true, true};
    static final int SO_ALGARISMO = 7;
    static final float T_AMIGO = 0.9f, T_FIM = 3.2f, T_CONTA = 0.3f;

    int nivel, erros, estado, amigo, maoN, jogadas, contaK;
    /** Nível da ronda seguinte (-1 = nenhum): só muda quando a festa acaba, para as cartas não mudarem no fim. */
    int seguinte = -1;
    float t, vira, salta, contaT;
    /** Carta = cor * 100 + figura * 10 + número (1 a 9). */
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

    static int cor(int carta) { return carta / 100; }

    static int fig(int carta) { return carta / 10 % 10; }

    static int num(int carta) { return carta % 10; }

    static int carta(int cor, int fig, int num) { return cor * 100 + fig * 10 + num; }

    @Override String chave() { return "cartas"; }

    @Override int maxNivel() { return MAX_NIVEL; }

    @Override void entrar() {
        nivel = nivel("cartas", MAX_NIVEL);
        seguinte = -1;
        ronda();
    }

    void ronda() {
        if (seguinte >= 0) nivel = seguinte;
        seguinte = -1;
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
            // sem cartas repetidas e, quando só conta o número, de preferência sem números repetidos
            do c = aoAcaso(); while ((temNaMao(c) || (REGRA[nivel] == R_NUM && temNumero(num(c)))) && tentativas++ < 40);
            darCarta(c, i * 0.08f);
        }
        estado = AMIGO;
        t = -0.4f;
    }

    int aoAcaso() { return carta(d.rnd.nextInt(NCORES[nivel]), d.rnd.nextInt(NFIG[nivel]), 1 + d.rnd.nextInt(NNUM[nivel])); }

    boolean temNaMao(int c) {
        for (int i = 0; i < maoN; i++) if (mao[i] == c) return true;
        return false;
    }

    boolean temNumero(int n) {
        for (int i = 0; i < maoN; i++) if (num(mao[i]) == n) return true;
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

    /** A carta c pode ir para cima da carta tp, com as regras do nível. */
    boolean serveEm(int c, int tp) {
        int r = REGRA[nivel];
        return tp >= 0 && (((r & R_COR) != 0 && cor(c) == cor(tp)) || ((r & R_FIG) != 0 && fig(c) == fig(tp))
            || ((r & R_NUM) != 0 && num(c) == num(tp)));
    }

    boolean serve(int c) { return serveEm(c, topo()); }

    int servem() {
        int n = 0;
        for (int i = 0; i < maoN; i++) if (serve(mao[i])) n++;
        return n;
    }

    /**
     * O amigo vira uma carta nova: quase sempre uma que a criança consegue seguir (nos níveis difíceis, uma que só
     * deixa uma carta certa na mão).
     */
    void amigoVira() {
        int tp = topo(), c = 0;
        boolean querServir = d.rnd.nextFloat() < 0.8f || jogadas == 0;
        for (int tent = 0; tent < 80; tent++) {
            c = aoAcaso();
            if (c == tp) continue;
            int ok = 0;
            for (int i = 0; i < maoN; i++) if (serveEm(mao[i], c)) ok++;
            if (querServir ? ok >= 1 && (!UMA[nivel] || ok == 1 || tent > 60) : ok == 0) break;
        }
        monte[monteN % monte.length] = c;
        monteRot[monteN % monte.length] = (d.rnd.nextFloat() - 0.5f) * 0.4f;
        monteN++;
        contar();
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

    /** Ao alto, quando as cartas não cabem lado a lado sem se taparem, a mão tem duas filas. */
    int filas() { return !deitado() && maoN * cw() * 1.05f > d.w * 0.9f ? 2 : 1; }

    /** Cartas na fila de cima (a de baixo fica com as outras). */
    int deCima() { return filas() == 2 ? (maoN + 1) / 2 : maoN; }

    float maoY(int i) {
        if (filas() == 1) return d.h * (deitado() ? 0.8f : 0.82f);
        return i < deCima() ? d.h * 0.86f - ch() * 1.22f : d.h * 0.86f;
    }

    /** Lugar da carta i na sua fila: k = posição na fila e m = cartas na fila. */
    private float[] naFila(int i) {
        int cima = deCima();
        return i < cima ? new float[]{i, cima} : new float[]{i - cima, maoN - cima};
    }

    /** Lugar da carta i da mão: em fila, a encavalitar quando são muitas (deitado). */
    float maoX(int i) {
        float[] f = naFila(i);
        float passo = Math.min(cw() * 1.15f, d.w * 0.9f / Math.max(1, f[1]));
        return d.w / 2 + (f[0] - (f[1] - 1) / 2f) * passo;
    }

    /** Rotação da carta i da mão (em leque). */
    float maoRot(int i) {
        float[] f = naFila(i);
        return (f[0] - (f[1] - 1) / 2f) * 0.04f;
    }

    boolean agarrada(int i) {
        for (int k = 0; k < DEDOS; k++) if (dedo[k] == i) return true;
        return false;
    }

    // ---------------------------------------------------------------- toques

    @Override void down(int id, float px, float py) {
        if (id < 0 || id >= DEDOS) return;
        if (estado == CRIANCA) {
            // o baralho primeiro: a carta que acabou de dar ainda vem a sair dele e não vai logo para o monte
            if (Math.abs(px - baralhoX()) < cw() * 0.7f && Math.abs(py - baralhoY()) < ch() * 0.7f) {
                tirar();
                return;
            }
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
        int tp = topo(), c = -1;
        for (int tent = 0; tent < 60 && c < 0; tent++) {
            int k = aoAcaso();
            if (serve(k) && (!temNaMao(k) || tent > 40)) c = k;
        }
        if (c < 0) c = (REGRA[nivel] & R_COR) != 0 ? carta(cor(tp), d.rnd.nextInt(NFIG[nivel]), 1 + d.rnd.nextInt(NNUM[nivel]))
            : carta(d.rnd.nextInt(NCORES[nivel]), d.rnd.nextInt(NFIG[nivel]), num(tp));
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
        contar();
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
        seguinte = ajustar(nivel, MAX_NIVEL, erros, MAO[nivel]);
        guardarNivel("cartas", seguinte);
        d.premio(10, 2.6f);
    }

    /** Quantas notas se contam na carta de cima (no último nível não se conta: só há o algarismo). */
    int contas() { return topo() < 0 || nivel >= SO_ALGARISMO ? 0 : num(topo()); }

    /** A carta de cima do monte conta-se: cada figura acende com uma nota, a subir. */
    void contar() {
        contaK = 0;
        contaT = 0;
    }

    /** Figura da carta de cima que está acesa (a que se acabou de contar); -1 = nenhuma (a contagem acabou). */
    int acesa() { return contaK > 0 && contaT < 0.35f + contaK * T_CONTA ? contaK - 1 : -1; }

    @Override void update(float dt) {
        t += dt;
        contaT += dt;
        int tp = topo(), conta = contas();
        if (contaK < conta && contaT >= 0.35f + contaK * T_CONTA) {
            d.tocar(Som.NOTA + Math.min(7, contaK), 0.4f, 1);
            contaK++;
        }
        salta = Math.max(0, salta - dt * 2);
        vira = Math.min(1, vira + dt * 3);
        float f = Math.min(1, dt * 10);
        topoX += (monteX() - topoX) * f;
        topoY += (monteY() - topoY) * f;
        for (int i = 0; i < maoN; i++) {
            treme[i] = Math.max(0, treme[i] - dt);
            if (agarrada(i)) continue;
            mx[i] += (maoX(i) - mx[i]) * f;
            my[i] += (maoY(i) - my[i]) * f;
        }
        // o amigo espera que a carta da criança acabe de ser contada
        if (estado == AMIGO && t >= T_AMIGO && contaT >= 0.35f + conta * T_CONTA) {
            amigoVira();
            estado = CRIANCA;
            t = 0;
        } else if (estado == FIM) {
            salta = Math.max(salta, (float) Math.abs(Math.sin(t * 6)) * 0.6f);
            if (t >= T_FIM) ronda();
        }
    }

    // ---------------------------------------------------------------- desenho

    /** Sítio das figuras do meio para cada número: x e y em -1..1 (pela ordem em que se contam). */
    static final float[][] PINTAS = {
        {},
        {0, 0},
        {0, -1, 0, 1},
        {0, -1, 0, 0, 0, 1},
        {-1, -1, 1, -1, -1, 1, 1, 1},
        {-1, -1, 1, -1, 0, 0, -1, 1, 1, 1},
        {-1, -1, 1, -1, -1, 0, 1, 0, -1, 1, 1, 1},
        {-1, -1, 1, -1, 0, -0.5f, -1, 0, 1, 0, -1, 1, 1, 1},
        {-1, -1, 1, -1, 0, -0.5f, -1, 0, 1, 0, 0, 0.5f, -1, 1, 1, 1},
        {-1, -1, 1, -1, -1, -0.33f, 1, -0.33f, 0, 0, -1, 0.33f, 1, 0.33f, -1, 1, 1, 1},
    };

    static void carta(Gfx g, int c, float cx, float cy, float w, float h, float rot) { carta(g, c, cx, cy, w, h, rot, false, -1); }

    /**
     * Carta de frente: branca, moldura da cor, o algarismo nos cantos e, no meio, tantas figuras como o número
     * (soAlgarismo: só um algarismo grande no meio). aceso = figura que se está a contar (as anteriores já
     * contadas), -1 = nenhuma.
     */
    static void carta(Gfx g, int c, float cx, float cy, float w, float h, float rot, boolean soAlgarismo, int aceso) {
        int cor = CORES[cor(c)], f = FIGURAS[fig(c)], n = num(c);
        g.save();
        g.translate(cx, cy);
        if (rot != 0) g.rotate(rot);
        g.color(0x33000000);
        g.fillRoundRect(-w / 2 + w * 0.03f, -h / 2 + w * 0.05f, w, h, w * 0.12f);
        g.color(0xFFFFFFFF);
        g.fillRoundRect(-w / 2, -h / 2, w, h, w * 0.12f);
        g.color(cor);
        g.strokeRoundRect(-w / 2 + w * 0.08f, -h / 2 + w * 0.08f, w * 0.84f, h - w * 0.16f, w * 0.07f, w * 0.07f);
        if (soAlgarismo) {
            Arte.algarismo(g, n, 0, 0, w * 0.62f);
            Arte.forma(g, f, -w * 0.27f, -h / 2 + w * 0.26f, w * 0.08f);
            Arte.forma(g, f, w * 0.27f, h / 2 - w * 0.26f, w * 0.08f);
        } else {
            Arte.algarismo(g, n, -w * 0.26f, -h / 2 + w * 0.25f, w * 0.17f);
            Arte.algarismo(g, n, w * 0.26f, h / 2 - w * 0.25f, w * 0.17f);
            float[] p = PINTAS[n];
            float r = n == 1 ? w * 0.25f : n <= 3 ? w * 0.13f : w * 0.1f, sy = n <= 3 ? w * 0.3f : w * 0.29f;
            for (int k = 0; k < n; k++) {
                float px = p[k * 2] * w * 0.22f, py = p[k * 2 + 1] * sy;
                if (k == aceso) {
                    g.color(Arte.alpha(cor, 0.25f));
                    g.fillCircle(px, py, r * 1.6f);
                    g.color(cor);
                }
                Arte.forma(g, f, px, py, k == aceso ? r * 1.3f : r);
            }
        }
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
        boolean so = nivel >= SO_ALGARISMO;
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
                } else carta(g, monte[idx], topoX, topoY, cw * sx, ch, rot, so, acesa());
            } else carta(g, monte[idx], monteX(), monteY(), cw, ch, monteRot[idx], so, -1);
        }
        // mão da criança (as agarradas por cima)
        for (int pass = 0; pass < 2; pass++)
            for (int i = 0; i < maoN; i++) {
                if (agarrada(i) != (pass == 1)) continue;
                float sx = treme[i] > 0 ? (float) Math.sin(treme[i] * 40) * treme[i] * cw * 0.2f : 0;
                float e = pass == 1 ? 1.08f : 1;
                carta(g, mao[i], mx[i] + sx, my[i], cw * e, ch * e, pass == 1 ? 0 : maoRot(i), so, -1);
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
        return new float[]{maoX(i) + (monteX() - maoX(i)) * f, maoY(i) + (monteY() - maoY(i)) * f, 1};
    }
}
