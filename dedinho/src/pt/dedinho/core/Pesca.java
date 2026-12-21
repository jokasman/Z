package pt.dedinho.core;

import pt.setorzero.core.Gfx;

/**
 * Jogo da pesca: os peixes andam à roda no lago e abrem e fecham a boca. Um toque num peixe faz descer o anzol;
 * quando o peixe abre a boca, fica preso, sobe e vai para o balde (o anzol espera que a boca abra).
 * Níveis (cada um mais difícil): no primeiro pesca-se qualquer peixe até o lago ficar vazio; a partir do segundo o
 * balde mostra num balão o peixe que quer ({@link #PEDIDOS} por ronda) e só esse serve: um peixe diferente faz
 * "oh-oh" e foge. Primeiro conta só a cor (2, 3 e depois 4 cores, com peixes mais rápidos), depois a cor e o
 * tamanho, a cor e o desenho (liso, riscas ou pintas), os três juntos e, no último, os peixes também mergulham e
 * não se podem apanhar enquanto estão debaixo de água.
 */
final class Pesca extends Atividade {
    static final int MAX_NIVEL = 7, MAXN = 10, PEDIDOS = 4;
    static final int LIVRE = 0, DESCE = 1, SOBE = 2, BALDE = 3;
    static final int LISO = 0, RISCAS = 1, PINTAS = 2;
    static final int[] CORES = {0xFFFF7043, 0xFFFFCA28, 0xFF42A5F5, 0xFFAB47BC, 0xFF66BB6A, 0xFFEC407A};
    /** Por nível: peixes, cores, desenhos (1 = todos lisos), se há dois tamanhos e a velocidade. */
    static final int[] N = {6, 6, 6, 8, 8, 9, 9, 10}, NCOR = {6, 2, 3, 4, 2, 3, 3, 3}, NPAD = {1, 1, 1, 1, 1, 3, 2, 3};
    static final boolean[] TAM = {false, false, false, false, true, false, true, true};
    static final float[] VEL = {1, 1, 1, 1.25f, 1.3f, 1.4f, 1.6f, 1.9f};
    static final int MERGULHA = 7;
    static final float PEQUENO = 0.65f, T_SOBE = 0.8f, T_BALDE = 0.7f, T_NOVOS = 2.5f;
    static final int AGUA_FUNDA = 0xFF0288D1;

    final boolean[] nada = new boolean[MAXN], grande = new boolean[MAXN];
    final float[] a0 = new float[MAXN], anel = new float[MAXN], fase = new float[MAXN], abana = new float[MAXN];
    /** Cor (índice em CORES) e desenho de cada peixe. */
    final int[] cor = new int[MAXN], padrao = new int[MAXN];
    /** Os últimos peixes que foram para o balde (para os desenhar lá dentro). */
    final int[] baldeCor = new int[6], baldePad = new int[6];
    int nivel, n, erros, feitos, estado, alvo = -1, apanhados, noBalde;
    /** Nível do lago seguinte (-1 = nenhum): só muda quando chegam os peixes novos (senão os que ficam saltavam). */
    int seguinte = -1;
    /** O peixe que o balde pede (níveis a partir do 1). */
    int pedeCor, pedePad;
    boolean pedeGrande;
    float t, ax, ay, novos, pedeT;

    Pesca(Dedinho d) { super(d); }

    @Override String chave() { return "pesca"; }

    @Override int maxNivel() { return MAX_NIVEL; }

    @Override void entrar() {
        nivel = nivel("pesca", MAX_NIVEL);
        seguinte = -1;
        apanhados = 0;
        noBalde = 0;
        encher();
    }

    int[] baralhar(int k) {
        int[] a = new int[k];
        for (int i = 0; i < k; i++) a[i] = i;
        for (int i = k - 1; i > 0; i--) {
            int j = d.rnd.nextInt(i + 1), tt = a[i];
            a[i] = a[j];
            a[j] = tt;
        }
        return a;
    }

    /** Lago cheio de peixes novos: as combinações de cor, tamanho e desenho do nível, baralhadas. */
    void encher() {
        if (seguinte >= 0) nivel = seguinte;
        seguinte = -1;
        n = N[nivel];
        erros = 0;
        feitos = 0;
        int cores = NCOR[nivel], tams = TAM[nivel] ? 2 : 1, pads = NPAD[nivel], combos = cores * tams * pads;
        int[] ordem = baralhar(combos), quais = baralhar(CORES.length);
        // baralha outra vez até aparecerem todas as cores, tamanhos e desenhos do nível
        for (int t = 0; t < 60 && !variado(ordem, cores, tams, pads); t++) ordem = baralhar(combos);
        int voltas = (n + 1) / 2;
        for (int i = 0; i < n; i++) {
            // todas as combinações aparecem antes de alguma se repetir
            int c = nivel == 0 ? i : ordem[i % combos];
            nada[i] = true;
            anel[i] = i % 2 == 0 ? 0.72f : 0.4f;
            a0[i] = (i / 2) * (float) (2 * Math.PI / voltas) + (i % 2) * 1.0f + d.rnd.nextFloat() * 0.3f;
            fase[i] = d.rnd.nextFloat() * 6.28f;
            cor[i] = nivel == 0 ? i % CORES.length : quais[c % cores];
            grande[i] = tams == 1 || (c / cores) % 2 == 0;
            padrao[i] = pads == 1 ? LISO : c / (cores * tams) % pads;
            abana[i] = 0;
        }
        estado = LIVRE;
        alvo = -1;
        novos = 0;
        ax = pontaX();
        ay = pontaY() + d.h * 0.15f;
        if (nivel > 0) pedir();
    }

    /** Os primeiros n peixes da ordem têm todas as cores, tamanhos e desenhos? */
    boolean variado(int[] ordem, int cores, int tams, int pads) {
        int vistos = 0;
        for (int i = 0; i < n; i++) {
            int c = ordem[i % ordem.length];
            vistos |= 1 << (c % cores);
            vistos |= 1 << (8 + (c / cores) % tams);
            vistos |= 1 << (16 + c / (cores * tams) % pads);
        }
        int todos = 0;
        for (int k = 0; k < Math.min(cores, n); k++) todos |= 1 << k;
        for (int k = 0; k < tams; k++) todos |= 1 << (8 + k);
        for (int k = 0; k < pads; k++) todos |= 1 << (16 + k);
        return (vistos & todos) == todos;
    }

    /** O balde pede o peixe de um dos que ainda nadam (há sempre pelo menos um que serve). */
    void pedir() {
        int[] o = baralhar(n);
        for (int k = 0; k < n; k++) {
            int i = o[k];
            if (!nada[i]) continue;
            pedeCor = cor[i];
            pedeGrande = grande[i];
            pedePad = padrao[i];
            pedeT = 0;
            return;
        }
    }

    /** O peixe i é o que o balde pede? (no primeiro nível todos servem). */
    boolean serve(int i) {
        if (nivel == 0) return true;
        return cor[i] == pedeCor && (!TAM[nivel] || grande[i] == pedeGrande) && padrao[i] == pedePad;
    }

    /** No último nível os peixes mergulham de vez em quando e não se podem apanhar. */
    boolean fundo(int i) { return nivel >= MERGULHA && Math.sin(d.tempo * 0.8f + fase[i] * 1.3f) < -0.35f; }

    // ---------------------------------------------------------------- medidas

    boolean deitado() { return d.w >= d.h; }

    float lagoX() { return d.w * (deitado() ? 0.42f : 0.5f); }

    float lagoY() { return d.h * (deitado() ? 0.58f : 0.55f); }

    float lagoRx() { return d.w * (deitado() ? 0.36f : 0.45f); }

    float lagoRy() { return d.h * (deitado() ? 0.32f : 0.24f); }

    float tam() { return Math.min(lagoRx(), lagoRy()) * 0.2f; }

    /** Tamanho do peixe i. */
    float tam(int i) { return tam() * (grande[i] ? 1 : PEQUENO); }

    float pontaX() { return d.w * (deitado() ? 0.88f : 0.84f); }

    float pontaY() { return d.h * (deitado() ? 0.1f : 0.08f); }

    float baldeX() { return d.w * (deitado() ? 0.89f : 0.82f); }

    float baldeY() { return d.h * (deitado() ? 0.78f : 0.9f); }

    /** Balão com o peixe que o balde pede: por cima do balde (deitado) ou à esquerda dele (ao alto). */
    float pedeX() { return deitado() ? baldeX() : baldeX() - tam() * 3.6f; }

    float pedeY() { return deitado() ? baldeY() - tam() * 3.4f : baldeY() - tam() * 0.3f; }

    float pedeR() { return tam() * 1.25f; }

    float angulo(int i) { return a0[i] + d.tempo * VEL[nivel] * (i % 2 == 0 ? 0.3f : -0.42f); }

    float px(int i) { return lagoX() + (float) Math.cos(angulo(i)) * lagoRx() * anel[i]; }

    float py(int i) { return lagoY() + (float) Math.sin(angulo(i)) * lagoRy() * anel[i] + (float) Math.sin(d.tempo * 2 + i) * tam() * 0.08f; }

    /** O peixe vai para a direita? (depende do sentido em que anda). */
    boolean direita(int i) { return (i % 2 == 0 ? -1 : 1) * Math.sin(angulo(i)) < 0; }

    boolean bocaAberta(int i) { return Math.sin(d.tempo * 1.7f + fase[i]) > -0.1f; }

    float bocaX(int i) { return px(i) + (direita(i) ? 1 : -1) * tam(i) * 0.85f; }

    float bocaY(int i) { return py(i) - tam(i) * 0.05f; }

    // ---------------------------------------------------------------- toques

    @Override void down(int id, float x, float y) {
        int melhor = -1;
        float dm = tam() * 1.8f;
        for (int i = 0; i < n; i++) {
            if (!nada[i] || i == alvo || fundo(i)) continue;
            float dd = Dedinho.dist(x, y, px(i), py(i));
            if (dd < dm) { dm = dd; melhor = i; }
        }
        if (melhor >= 0 && estado == LIVRE && novos <= 0) {
            if (!serve(melhor)) {
                // não é o peixe que o balde pede: foge
                erros++;
                abana[melhor] = 0.6f;
                pedeT = 0;
                errou(erros, PEDIDOS);
                d.fx.anel(d.rnd, px(melhor), py(melhor), tam(), 0xFFFFFFFF);
                return;
            }
            alvo = melhor;
            estado = DESCE;
            t = 0;
            d.tocar(Som.TOQUE, 0.6f, 1.3f);
            return;
        }
        if (melhor >= 0) {
            abana[melhor] = 0.5f;
            d.tocar(Som.TOQUE, 0.5f, 1.6f);
            d.fx.burst(d.rnd, px(melhor), py(melhor), 0xFFFFFFFF, 5, 20 * d.u, 1.6f * d.u, Particulas.BOLA);
            return;
        }
        if (nivel > 0 && Dedinho.dist(x, y, pedeX(), pedeY()) < pedeR() * 1.2f) {
            pedeT = 0;
            d.tocar(Som.BRILHO, 0.5f, 1.2f);
            d.fx.anel(d.rnd, pedeX(), pedeY(), pedeR(), 0xFFFFF59D);
            return;
        }
        float ex = (x - lagoX()) / lagoRx(), ey = (y - lagoY()) / lagoRy();
        if (ex * ex + ey * ey < 1) {
            d.tocar(Som.SPLASH, 0.5f, 1.1f + d.rnd.nextFloat() * 0.3f);
            d.fx.anel(d.rnd, x, y, 6 * d.u, 0xFFFFFFFF);
            d.fx.burst(d.rnd, x, y, 0xFFB3E5FC, 6, 25 * d.u, 1.6f * d.u, Particulas.BOLA);
            return;
        }
        d.brilho(x, y);
    }

    /** Erros a mais: a ronda recomeça com peças novas, no mesmo nível (ou um abaixo). */
    @Override void recomeca(boolean desce) {
        if (desce) nivel = descer("pesca", nivel);
        seguinte = -1;
        encher();
        noBalde = 0;
    }

    @Override void update(float dt) {
        t += dt;
        pedeT += dt;
        for (int i = 0; i < n; i++) abana[i] = Math.max(0, abana[i] - dt);
        switch (estado) {
            case LIVRE: {
                float f = Math.min(1, dt * 4);
                ax += (pontaX() - d.w * 0.05f - ax) * f;
                ay += (pontaY() + d.h * 0.15f - ay) * f;
                break;
            }
            case DESCE: {
                float f = Math.min(1, dt * 7);
                ax += (bocaX(alvo) - ax) * f;
                ay += (bocaY(alvo) - ay) * f;
                // perto da boca, o anzol acompanha o peixe (mesmo os rápidos)
                if (Dedinho.dist(ax, ay, bocaX(alvo), bocaY(alvo)) < tam()) { ax = bocaX(alvo); ay = bocaY(alvo); }
                if (Dedinho.dist(ax, ay, bocaX(alvo), bocaY(alvo)) < tam() * 0.3f && bocaAberta(alvo) && !fundo(alvo)) {
                    nada[alvo] = false;
                    estado = SOBE;
                    t = 0;
                    d.tocar(Som.SPLASH, 0.8f, 1);
                    d.tocarDepois(Som.CERTO, 0.6f, 1, 0.15f);
                    d.fx.burst(d.rnd, ax, ay, 0xFFB3E5FC, 12, 40 * d.u, 2 * d.u, Particulas.BOLA);
                    d.fx.anel(d.rnd, ax, ay, tam(), 0xFFFFFFFF);
                }
                break;
            }
            case SOBE: {
                float f = Math.min(1, dt * 5);
                ax += (pontaX() - ax) * f;
                ay += (pontaY() + tam() * 1.2f - ay) * f;
                if (t >= T_SOBE) { estado = BALDE; t = 0; d.tocar(Som.TOQUE, 0.5f, 0.8f); }
                break;
            }
            case BALDE: {
                float k = Math.min(1, t / T_BALDE);
                ax = pontaX() + (baldeX() - pontaX()) * k;
                ay = pontaY() + tam() * 1.2f + (baldeY() - tam() * 1.2f - pontaY()) * k - (float) Math.sin(k * Math.PI) * d.h * 0.08f;
                if (t >= T_BALDE) chegou();
                break;
            }
            default:
        }
        if (novos > 0) {
            novos -= dt;
            if (novos <= 0) {
                encher();
                noBalde = 0;
                d.tocar(Som.SPLASH, 0.8f, 0.8f);
                for (int i = 0; i < n; i++) d.fx.anel(d.rnd, px(i), py(i), tam(), 0xFFFFFFFF);
            }
        }
    }

    /** O peixe chegou ao balde. Com o lago vazio (primeiro nível) ou os pedidos todos feitos, há festa. */
    void chegou() {
        estado = LIVRE;
        apanhados++;
        baldeCor[noBalde % baldeCor.length] = cor[alvo];
        baldePad[noBalde % baldePad.length] = padrao[alvo];
        noBalde++;
        feitos++;
        d.tocar(Som.POP, 0.7f, 1.2f);
        d.tocarDepois(Som.NOTA + Math.min(7, noBalde), 0.6f, 1, 0.1f);
        d.fx.burst(d.rnd, baldeX(), baldeY() - tam(), 0, 10, 35 * d.u, 2.2f * d.u, Particulas.ESTRELA);
        d.premio(1);
        alvo = -1;
        boolean vazio = true;
        for (int i = 0; i < n; i++) if (nada[i]) vazio = false;
        if (vazio || nivel > 0 && feitos >= PEDIDOS) {
            novos = T_NOVOS;
            fimRonda(erros, nivel == 0 ? n : PEDIDOS, 4, 2.2f);
            seguinte = ajustar(nivel, MAX_NIVEL, erros, nivel == 0 ? n : PEDIDOS);
            guardarNivel("pesca", seguinte);
        } else if (nivel > 0) pedir();
    }

    // ---------------------------------------------------------------- desenho

    static void peixe(Gfx g, float x, float y, float s, int cor, boolean dir, boolean boca, float tempo) {
        peixe(g, x, y, s, cor, dir, boca, tempo, LISO);
    }

    /** Peixe de lado: s = tamanho, dir = para a direita, padrao = LISO, RISCAS ou PINTAS. */
    static void peixe(Gfx g, float x, float y, float s, int cor, boolean dir, boolean boca, float tempo, int padrao) {
        float k = dir ? 1 : -1;
        float cauda = (float) Math.sin(tempo * 9) * s * 0.12f;
        g.color(Arte.mix(cor, 0xFF000000, 0.15f));
        Arte.tri(g, x - k * s * 0.6f, y, x - k * s * 1.15f, y - s * 0.45f + cauda, x - k * s * 1.15f, y + s * 0.45f + cauda);
        Arte.tri(g, x - k * s * 0.1f, y - s * 0.45f, x + k * s * 0.3f, y - s * 0.45f, x - k * s * 0.05f, y - s * 0.75f);
        g.color(cor);
        g.fillOval(x, y, s * 0.85f, s * 0.55f);
        g.color(Arte.mix(cor, 0xFFFFFFFF, 0.35f));
        g.fillOval(x - k * s * 0.05f, y + s * 0.22f, s * 0.55f, s * 0.2f);
        if (padrao == RISCAS) {
            g.color(Arte.mix(cor, 0xFF000000, 0.45f));
            for (int r = 0; r < 3; r++) {
                float rx = x + k * s * (0.12f - 0.27f * r), ry = s * (0.48f - 0.07f * r);
                g.line(rx, y - ry, rx, y + ry, s * 0.12f);
            }
        } else if (padrao == PINTAS) {
            g.color(0xFFFFFFFF);
            g.fillCircle(x - k * s * 0.02f, y - s * 0.24f, s * 0.11f);
            g.fillCircle(x - k * s * 0.38f, y - s * 0.02f, s * 0.1f);
            g.fillCircle(x + k * s * 0.12f, y + s * 0.14f, s * 0.09f);
            g.fillCircle(x - k * s * 0.6f, y - s * 0.22f, s * 0.07f);
            g.fillCircle(x - k * s * 0.2f, y + s * 0.3f, s * 0.08f);
        } else {
            g.color(Arte.mix(cor, 0xFF000000, 0.12f));
            g.line(x - k * s * 0.2f, y - s * 0.35f, x - k * s * 0.2f, y + s * 0.35f, s * 0.08f);
        }
        g.color(0xFFFFFFFF);
        g.fillCircle(x + k * s * 0.42f, y - s * 0.12f, s * 0.17f);
        g.color(0xFF263238);
        g.fillCircle(x + k * s * 0.46f, y - s * 0.12f, s * 0.09f);
        if (boca) {
            g.color(0xFF5D1F1F);
            g.fillOval(x + k * s * 0.8f, y + s * 0.1f, s * 0.13f, s * 0.15f);
        } else {
            g.color(0xFF5D1F1F);
            g.line(x + k * s * 0.7f, y + s * 0.16f, x + k * s * 0.83f, y + s * 0.12f, s * 0.06f);
        }
    }

    @Override void render(Gfx g) {
        float w = d.w, h = d.h, u = d.u, s = tam();
        Arte.degrade(g, 0, 0, w, h, 0xFFB3E5FC, 0xFFC8E6C9);
        g.color(0xFF9CCC65);
        g.fillRect(0, lagoY() - lagoRy() * 0.6f, w, h);
        // lago
        float cx = lagoX(), cy = lagoY(), rx = lagoRx(), ry = lagoRy();
        g.color(0xFF8D6E63);
        g.fillOval(cx, cy + ry * 0.04f, rx * 1.05f, ry * 1.08f);
        g.color(0xFF29B6F6);
        g.fillOval(cx, cy, rx, ry);
        g.color(0xFF4FC3F7);
        g.fillOval(cx, cy - ry * 0.05f, rx * 0.85f, ry * 0.8f);
        g.color(0x33FFFFFF);
        for (int k = 0; k < 3; k++) {
            float r = (d.tempo * 0.25f + k / 3f) % 1;
            g.strokeOval(cx, cy, rx * (0.2f + 0.7f * r), ry * (0.2f + 0.7f * r), u * 0.6f * (1 - r));
        }
        // nenúfares
        g.color(0xFF66BB6A);
        g.fillOval(cx - rx * 0.82f, cy - ry * 0.45f, s * 0.9f, s * 0.5f);
        g.fillOval(cx + rx * 0.78f, cy + ry * 0.4f, s * 0.8f, s * 0.45f);
        g.color(0xFFF48FB1);
        g.fillCircle(cx - rx * 0.8f, cy - ry * 0.5f, s * 0.22f);
        // peixes (os que mergulharam só se adivinham, como uma sombra)
        Arte.Silhueta funda = new Arte.Silhueta(g, AGUA_FUNDA);
        for (int i = 0; i < n; i++) {
            if (!nada[i]) continue;
            float sh = abana[i] > 0 ? (float) Math.sin(abana[i] * 40) * abana[i] * s * 0.3f : 0;
            peixe(fundo(i) ? funda : g, px(i) + sh, py(i), tam(i), CORES[cor[i]], direita(i), bocaAberta(i), d.tempo + i, padrao[i]);
        }
        // balde com os peixes apanhados
        float bx = baldeX(), by = baldeY(), bs = s * 1.6f;
        for (int k = 0; k < Math.min(noBalde, 6); k++) {
            float kx = bx + ((k % 3) - 1) * bs * 0.35f, ky = by - bs * 0.62f - (k / 3) * bs * 0.18f;
            g.save();
            g.translate(kx, ky);
            g.rotate(-1.2f + (k % 3) * 0.25f);
            peixe(g, 0, 0, s * 0.55f, CORES[baldeCor[k]], true, false, 0, baldePad[k]);
            g.restore();
        }
        float[] p = {bx - bs * 0.7f, by - bs * 0.55f, bx + bs * 0.7f, by - bs * 0.55f, bx + bs * 0.5f, by + bs * 0.45f,
            bx - bs * 0.5f, by + bs * 0.45f};
        g.color(0xFF1E88E5);
        g.fillPoly(p, 4);
        g.color(0xFF64B5F6);
        g.fillOval(bx, by - bs * 0.55f, bs * 0.7f, bs * 0.14f);
        g.color(0xFF0D47A1);
        g.fillOval(bx, by - bs * 0.55f, bs * 0.6f, bs * 0.09f);
        g.color(0xFF1565C0);
        g.strokeOval(bx, by - bs * 0.75f, bs * 0.55f, bs * 0.5f, u * 0.5f);
        // balão com o peixe que o balde pede (cresce um pouco quando o pedido muda ou é lembrado)
        if (nivel > 0 && novos <= 0) {
            float pr = pedeR() * (1 + 0.25f * Math.max(0, 1 - pedeT * 2.5f)) * (1 + 0.03f * (float) Math.sin(d.tempo * 3));
            float qx = pedeX(), qy = pedeY(), ox = bx, oy = by - bs * 0.75f;
            g.color(0xFFFFFFFF);
            g.fillCircle(ox + (qx - ox) * 0.4f, oy + (qy - oy) * 0.4f, pr * 0.13f);
            g.fillCircle(ox + (qx - ox) * 0.62f, oy + (qy - oy) * 0.62f, pr * 0.19f);
            g.color(0x22000000);
            g.fillCircle(qx, qy + pr * 0.06f, pr);
            g.color(0xFFFFFFFF);
            g.fillCircle(qx, qy, pr);
            float ps = s * 0.72f * (TAM[nivel] && !pedeGrande ? PEQUENO : 1);
            peixe(g, qx + ps * 0.12f, qy + ps * 0.1f, ps, CORES[pedeCor], true, true, d.tempo, pedePad);
        }
        // cana e fio
        float tx = pontaX(), ty = pontaY();
        g.color(0xFF8D6E63);
        g.line(w + u, ty + h * 0.25f, tx, ty, u * 1.4f);
        g.color(0xFFFF7043);
        g.fillCircle(w - u * 2, ty + h * 0.23f, u * 1.6f);
        g.color(0xCCFFFFFF);
        g.line(tx, ty, ax, ay, u * 0.35f);
        if ((estado == SOBE || estado == BALDE) && alvo >= 0) {
            float sa = tam(alvo);
            g.save();
            g.translate(ax, ay + sa * 0.9f);
            g.rotate(-1.57f + (float) Math.sin(d.tempo * 14) * 0.25f);
            peixe(g, 0, 0, sa, CORES[cor[alvo]], true, true, d.tempo, padrao[alvo]);
            g.restore();
        }
        // anzol
        g.color(0xFF90A4AE);
        g.line(ax, ay - u, ax, ay + u * 1.6f, u * 0.6f);
        g.strokeCircle(ax - u * 0.8f, ay + u * 1.6f, u * 0.8f, u * 0.5f);
        g.color(0xFFFF5252);
        g.fillCircle(ax, ay - u * 2.5f, u * 1.3f);
    }

    /** Um peixe que se pode apanhar agora: o pedido, à superfície, de preferência de boca aberta (-1 se não há). */
    int bom() {
        int melhor = -1;
        for (int i = 0; i < n; i++) {
            if (!nada[i] || !serve(i) || fundo(i)) continue;
            if (melhor < 0) melhor = i;
            if (bocaAberta(i)) return i;
        }
        return melhor;
    }

}
