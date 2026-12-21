package pt.dedinho.core;

import pt.setorzero.core.Gfx;

/**
 * Jogo da memória: cartas viradas para baixo; virar duas iguais deixa-as abertas e o animal fala; diferentes
 * voltam a virar-se. Níveis (cada um mais difícil): 2, 3, 4, 6, 8, 10 e 12 pares de animais e, no último, 15 pares
 * com animais e objetos misturados.
 */
final class Pares extends Atividade {
    static final int[] PARES = {2, 3, 4, 6, 8, 10, 12, 15};
    static final int MAX_NIVEL = 7, MAXN = 30;
    /** A partir deste nível também há objetos (os dos autocolantes), não só animais. */
    static final int COM_OBJETOS = 7;
    static final int BAIXO = 0, CIMA = 1, FEITO = 2;

    int n, nivel, erros;
    final int[] animal = new int[MAXN], estado = new int[MAXN];
    final float[] face = new float[MAXN], salto = new float[MAXN];
    int a = -1, b = -1;
    float espera, festa;

    Pares(Dedinho d) { super(d); }

    @Override String chave() { return "pares"; }

    @Override int maxNivel() { return MAX_NIVEL; }

    @Override void entrar() {
        nivel = nivel("pares", MAX_NIVEL);
        ronda();
    }

    void ronda() {
        n = PARES[nivel] * 2;
        erros = 0;
        festa = 0;
        espera = 0;
        a = -1;
        b = -1;
        // animal[i] < 12: animal; 12-23: objeto dos autocolantes
        int[] bichos = baralhar(nivel >= COM_OBJETOS ? Arte.ANIMAIS + Objetos.COISAS : Arte.ANIMAIS);
        for (int i = 0; i < n; i++) animal[i] = bichos[i / 2];
        int[] ordem = baralhar(n);
        int[] tmp = new int[n];
        for (int i = 0; i < n; i++) tmp[i] = animal[ordem[i]];
        for (int i = 0; i < n; i++) {
            animal[i] = tmp[i];
            estado[i] = BAIXO;
            face[i] = 0;
            salto[i] = 0;
        }
    }

    int[] baralhar(int k) {
        int[] v = new int[k];
        for (int i = 0; i < k; i++) v[i] = i;
        for (int i = k - 1; i > 0; i--) {
            int j = d.rnd.nextInt(i + 1), t = v[i];
            v[i] = v[j];
            v[j] = t;
        }
        return v;
    }

    // ---------------------------------------------------------------- grelha

    /** Colunas: as que deixam as cartas maiores. */
    int cols() {
        int melhor = 1;
        float mw = 0;
        for (int c = 1; c <= n; c++) {
            float w = cw(c);
            if (w > mw + 0.5f) { mw = w; melhor = c; }
        }
        return melhor;
    }

    int rows() { return (n + cols() - 1) / cols(); }

    float areaX() { return 19 * d.u; }

    float areaW() { return d.w - areaX() - 4 * d.u; }

    float cw(int c) { return Math.min(areaW() / c * 0.86f, (d.h - 8 * d.u) / ((n + c - 1) / c) * 0.86f * 0.78f); }

    float cw() { return cw(cols()); }

    float ch() { return cw() / 0.78f; }

    float cx(int i) { return areaX() + areaW() * ((i % cols()) + 0.5f) / cols(); }

    float cy(int i) {
        float passo = ch() / 0.86f, total = passo * rows();
        return (d.h - total) / 2 + passo * ((i / cols()) + 0.5f);
    }

    int carta(float px, float py) {
        for (int i = 0; i < n; i++)
            if (Math.abs(px - cx(i)) < cw() * 0.58f && Math.abs(py - cy(i)) < ch() * 0.58f) return i;
        return -1;
    }

    // ---------------------------------------------------------------- toques

    @Override void down(int id, float px, float py) {
        int i = carta(px, py);
        if (i < 0 || festa > 0) { d.brilho(px, py); return; }
        if (estado[i] == FEITO) {
            salto[i] = 1;
            d.tocar(Premios.somDe(animal[i]), 0.8f, 1);
            return;
        }
        if (estado[i] == CIMA) { d.brilho(px, py); return; }
        if (espera > 0) fechar();
        estado[i] = CIMA;
        d.tocar(Som.VIRA, 0.7f, 1);
        if (a < 0) { a = i; return; }
        b = i;
        if (animal[a] == animal[b]) {
            estado[a] = FEITO;
            estado[b] = FEITO;
            salto[a] = 1;
            salto[b] = 1;
            d.tocarDepois(Som.CERTO, 0.8f, 1, 0.15f);
            d.tocarDepois(Premios.somDe(animal[a]), 0.8f, 1, 0.45f);
            for (int k : new int[]{a, b}) d.fx.burst(d.rnd, cx(k), cy(k), 0xFFFF6F91, 4, 30 * d.u, 2.6f * d.u, Particulas.CORACAO);
            a = -1;
            b = -1;
            boolean todas = true;
            for (int k = 0; k < n; k++) if (estado[k] != FEITO) todas = false;
            if (todas) acabar();
        } else {
            erros++;
            espera = 1.3f;
        }
    }

    /** Volta a virar para baixo as duas cartas diferentes. */
    void fechar() {
        if (a >= 0 && estado[a] == CIMA) estado[a] = BAIXO;
        if (b >= 0 && estado[b] == CIMA) estado[b] = BAIXO;
        a = -1;
        b = -1;
        espera = 0;
    }

    void acabar() {
        festa = 3f;
        // na memória errar faz parte do jogo: sem pausa nem recomeço, mas festa e presente só com até um erro
        // por carta (sobe de nível); com mais de dois por carta desce
        boolean bem = erros <= n;
        nivel = bem ? Math.min(MAX_NIVEL, nivel + 1) : erros > 2 * n ? Math.max(0, nivel - 1) : nivel;
        if (bem) {
            d.tocarDepois(Som.VIVA, 0.8f, 1, 0.9f);
            festaAtrasada = 0.9f;
            d.premio(12, 3f);
        } else d.pronto();
        guardarNivel("pares", nivel);
    }

    private float festaAtrasada;

    @Override void update(float dt) {
        for (int i = 0; i < n; i++) {
            float alvo = estado[i] == BAIXO ? 0 : 1;
            face[i] += Math.max(-dt * 5, Math.min(dt * 5, alvo - face[i]));
            salto[i] = Math.max(0, salto[i] - dt * 2.5f);
        }
        if (espera > 0) {
            espera -= dt;
            if (espera <= 0) fechar();
        }
        if (festaAtrasada > 0) {
            festaAtrasada -= dt;
            if (festaAtrasada <= 0) d.festa();
        }
        if (festa > 0) {
            festa -= dt;
            if (festa <= 0) ronda();
        }
    }

    @Override void render(Gfx g) {
        Arte.degrade(g, 0, 0, d.w, d.h, 0xFFE8F5E9, 0xFFC8E6C9);
        float w = cw(), h = ch();
        for (int i = 0; i < n; i++) {
            float x = cx(i), y = cy(i) - (float) Math.sin(salto[i] * Math.PI) * h * 0.08f;
            float f = face[i];
            float largura = Math.abs(1 - 2 * f) * w;
            g.color(0x22000000);
            g.fillRoundRect(x - largura / 2, y - h / 2 + d.u, largura, h, w * 0.12f);
            if (f < 0.5f) Arte.costas(g, x - largura / 2, y - h / 2, Math.max(1, largura), h);
            else {
                g.color(estado[i] == FEITO ? 0xFFFFF8E1 : 0xFFFFFFFF);
                g.fillRoundRect(x - largura / 2, y - h / 2, largura, h, w * 0.12f);
                if (estado[i] == FEITO) {
                    g.color(0xFFFFD23F);
                    g.strokeRoundRect(x - largura / 2, y - h / 2, largura, h, w * 0.12f, w * 0.05f);
                }
                g.save();
                g.translate(x, y);
                g.scale(Math.max(0.01f, 2 * f - 1));
                boolean fala = estado[i] == FEITO && salto[i] > 0.3f;
                if (animal[i] < Arte.ANIMAIS) Arte.animal(g, animal[i], 0, w * 0.05f, w * 0.3f, d.tempo, fala);
                else Objetos.coisa(g, animal[i] - Arte.ANIMAIS, 0, 0, w * 0.36f, d.tempo);
                g.restore();
            }
        }
    }

}
