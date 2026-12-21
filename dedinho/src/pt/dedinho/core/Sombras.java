package pt.dedinho.core;

import pt.setorzero.core.Gfx;

/**
 * Sombras: um animal à esquerda e várias sombras à direita; tocar na sombra certa faz o animal saltar para lá e a
 * sombra ganhar cor. Uma ronda tem 4 perguntas. Níveis (cada um mais difícil): 2, 3 e 4 sombras; 4 inclinadas;
 * 5; 6 mais inclinadas; 6 com animais de sombras parecidas juntos; e, no último, 6 parecidas e muito rodadas.
 */
final class Sombras extends Atividade {
    static final int PERGUNTAS = 4, MAX_NIVEL = 7, MAXK = 6;
    static final int[] K = {2, 3, 4, 4, 5, 6, 6, 6};
    /** Inclinação das sombras por nível: mínima e máxima (radianos, para um lado ou para o outro). */
    static final float[] INC_MIN = {0, 0, 0, 0.25f, 0.2f, 0.3f, 0.3f, 0.7f}, INC_MAX = {0, 0, 0, 0.45f, 0.4f, 0.6f, 0.6f, 1.5f};
    /** A partir deste nível as sombras parecidas (PARECIDOS) aparecem juntas de propósito. */
    static final int COM_PARECIDOS = 6;

    int nivel, erros, pergunta, k, certo, alvo, ultimo = -1;
    final int[] opcao = new int[MAXK];
    final float[] abana = new float[MAXK], inclina = new float[MAXK];
    float resolvido, festa, salto;
    static final float RESOLVE = 1.6f;

    Sombras(Dedinho d) { super(d); }

    @Override String chave() { return "sombras"; }

    @Override int maxNivel() { return MAX_NIVEL; }

    @Override void entrar() {
        nivel = nivel("sombras", MAX_NIVEL);
        ronda();
    }

    void ronda() {
        erros = 0;
        pergunta = 0;
        festa = 0;
        nova();
    }

    void nova() {
        k = K[nivel];
        resolvido = 0;
        int[] bichos = new int[Arte.ANIMAIS];
        for (int i = 0; i < bichos.length; i++) bichos[i] = i;
        for (int i = bichos.length - 1; i > 0; i--) {
            int j = d.rnd.nextInt(i + 1), t = bichos[i];
            bichos[i] = bichos[j];
            bichos[j] = t;
        }
        // não repetir o animal da pergunta anterior
        if (bichos[0] == ultimo) { bichos[0] = bichos[1]; bichos[1] = ultimo; }
        alvo = bichos[0];
        ultimo = alvo;
        certo = d.rnd.nextInt(k);
        // as outras sombras: sem repetir e sem animais com sombras quase iguais (ver PARECIDOS); nos níveis mais
        // difíceis, ao contrário, primeiro as parecidas com a certa
        int[] outros = new int[MAXK];
        int m = 0;
        if (nivel >= COM_PARECIDOS)
            for (int j = 1; j < bichos.length && m < k - 1; j++)
                if (bichos[j] != alvo && parecidos(bichos[j], alvo)) outros[m++] = bichos[j];
        for (int j = 1; j < bichos.length && m < k - 1; j++) {
            boolean ok = bichos[j] != alvo;
            for (int q = 0; q < m; q++) if (outros[q] == bichos[j]) ok = false;
            if (nivel < COM_PARECIDOS) {
                if (parecidos(bichos[j], alvo)) ok = false;
                for (int q = 0; q < m; q++) if (parecidos(bichos[j], outros[q])) ok = false;
            }
            if (ok) outros[m++] = bichos[j];
        }
        for (int i = 0, o = 0; i < k; i++) {
            opcao[i] = i == certo ? alvo : outros[o++];
            abana[i] = 0;
            float a = INC_MIN[nivel] + d.rnd.nextFloat() * (INC_MAX[nivel] - INC_MIN[nivel]);
            inclina[i] = a == 0 ? 0 : (d.rnd.nextBoolean() ? 1 : -1) * a;
        }
    }

    /**
     * Animais cujas sombras se confundem: gato e porco (orelhas em bico), urso, sapo e rato (cabeça redonda com
     * dois altos em cima), pinto, pato e macaco (cabeça redonda com um tufo).
     */
    static final int[][] PARECIDOS = {{Arte.GATO, Arte.PORCO}, {Arte.URSO, Arte.SAPO}, {Arte.URSO, Arte.RATO},
        {Arte.RATO, Arte.SAPO}, {Arte.PINTO, Arte.PATO}, {Arte.PINTO, Arte.MACACO}, {Arte.PATO, Arte.MACACO}};

    static boolean parecidos(int a, int b) {
        if (a == b) return true;
        for (int[] p : PARECIDOS) if ((p[0] == a && p[1] == b) || (p[0] == b && p[1] == a)) return true;
        return false;
    }

    float animalX() { return d.w * (d.w >= d.h ? 0.27f : 0.5f); }

    float animalY() { return d.h * (d.w >= d.h ? 0.55f : 0.27f); }

    float animalS() { return Math.min(d.h * 0.2f, d.w * 0.14f); }

    float sombraS() {
        float s = Math.min(d.h * 0.12f, d.w * 0.085f) * (k <= 2 ? 1.15f : 1f);
        if (k <= 4) return s;
        boolean deitado = d.w >= d.h;
        float cw = deitado ? d.w * 0.46f / 2 : d.w * 0.84f / 3, ch = deitado ? d.h * 0.84f / 3 : d.h * 0.45f / 2;
        return Math.min(s, Math.min(cw, ch) / 2 / 1.55f);
    }

    /** Com 5 ou 6 sombras: grelha de 2 colunas × 3 filas (deitado) ou 3 × 2 (ao alto), a última fila ao centro. */
    float sx(int i) {
        boolean deitado = d.w >= d.h;
        if (k > 4) {
            int c = deitado ? 2 : 3, nesta = Math.min(c, k - (i / c) * c);
            float x0 = deitado ? 0.5f : 0.08f, lw = deitado ? 0.46f : 0.84f;
            return d.w * (x0 + lw * ((i % c) + 0.5f + (c - nesta) / 2f) / c);
        }
        float x0 = deitado ? 0.52f : 0.1f, lw = deitado ? 0.44f : 0.8f;
        if (k == 2) return d.w * (deitado ? x0 + lw * 0.5f : x0 + lw * (0.25f + 0.5f * i));
        if (k == 3) return d.w * (i < 2 ? x0 + lw * (0.25f + 0.5f * i) : x0 + lw * 0.5f);
        return d.w * (x0 + lw * (0.25f + 0.5f * (i % 2)));
    }

    float sy(int i) {
        boolean deitado = d.w >= d.h;
        if (k > 4) {
            int c = deitado ? 2 : 3, r = (k + c - 1) / c;
            float y0 = deitado ? 0.1f : 0.51f, lh = deitado ? 0.84f : 0.45f;
            return d.h * (y0 + lh * ((i / c) + 0.5f) / r);
        }
        float y0 = deitado ? 0.12f : 0.52f, lh = deitado ? 0.82f : 0.44f;
        if (k == 2) return d.h * (deitado ? y0 + lh * (0.22f + 0.56f * i) : y0 + lh * 0.5f);
        return d.h * (y0 + lh * (0.27f + 0.5f * (i / 2)));
    }

    @Override void down(int id, float px, float py) {
        if (festa > 0 || resolvido > 0) { d.brilho(px, py); return; }
        if (Dedinho.dist(px, py, animalX(), animalY()) < animalS() * 1.3f) {
            salto = 1;
            d.tocar(Arte.voz(alvo), 0.8f, 1);
            return;
        }
        for (int i = 0; i < k; i++) {
            if (Dedinho.dist(px, py, sx(i), sy(i)) < sombraS() * 1.6f) {
                escolher(i);
                return;
            }
        }
        d.brilho(px, py);
    }

    void escolher(int i) {
        if (i == certo) {
            resolvido = RESOLVE;
            d.tocar(Som.CERTO, 0.8f, 1);
            d.tocarDepois(Arte.voz(alvo), 0.8f, 1, 0.4f);
            d.fx.burst(d.rnd, sx(i), sy(i), 0xFFFF6F91, 6, 35 * d.u, 2.6f * d.u, Particulas.CORACAO);
            d.fx.burst(d.rnd, sx(i), sy(i), 0, 8, 45 * d.u, 2.2f * d.u, Particulas.ESTRELA);
        } else {
            erros++;
            abana[i] = 0.6f;
            errou(erros, PERGUNTAS);
        }
    }

    void acabar() {
        festa = 2.6f;
        fimRonda(erros, PERGUNTAS, 12, 2.2f);
        nivel = ajustar(nivel, MAX_NIVEL, erros, PERGUNTAS);
        guardarNivel("sombras", nivel);
    }

    /** Erros a mais: a ronda recomeça com peças novas, no mesmo nível (ou um abaixo). */
    @Override void recomeca(boolean desce) {
        if (desce) nivel = descer("sombras", nivel);
        ronda();
    }

    @Override void update(float dt) {
        for (int i = 0; i < k; i++) abana[i] = Math.max(0, abana[i] - dt);
        salto = Math.max(0, salto - dt * 2.5f);
        if (resolvido > 0) {
            resolvido -= dt;
            if (resolvido <= 0) {
                resolvido = 0;
                pergunta++;
                if (pergunta >= PERGUNTAS) acabar();
                else nova();
            }
        }
        if (festa > 0) {
            festa -= dt;
            if (festa <= 0) ronda();
        }
    }

    @Override void render(Gfx g) {
        float w = d.w, h = d.h, u = d.u;
        Arte.degrade(g, 0, 0, w, h, 0xFFFFF8E1, 0xFFFFECB3);
        Arte.Silhueta sombra = new Arte.Silhueta(g, 0xFF455A64);
        float so = sombraS();
        for (int i = 0; i < k; i++) {
            float x = sx(i) + (abana[i] > 0 ? (float) Math.sin(abana[i] * 40) * abana[i] * so * 0.3f : 0), y = sy(i);
            g.color(0x55FFFFFF);
            g.fillCircle(x, y, so * 1.55f);
            g.save();
            g.translate(x, y);
            g.rotate(inclina[i]);
            if (resolvido > 0 && i == certo && resolvido < RESOLVE * 0.55f)
                Arte.animal(g, opcao[i], 0, 0, so, d.tempo, resolvido > RESOLVE * 0.2f);
            else Arte.animal(sombra, opcao[i], 0, 0, so, d.tempo, false);
            g.restore();
        }
        // o animal: quando acerta, voa até à sombra e encolhe
        float ax = animalX(), ay = animalY(), as = animalS();
        if (resolvido > 0) {
            float f = suave((RESOLVE - resolvido) / (RESOLVE * 0.45f));
            ax += (sx(certo) - ax) * f;
            ay += (sy(certo) - ay) * f - (float) Math.sin(f * Math.PI) * h * 0.15f;
            as += (so - as) * f;
            if (f >= 1) as = 0;
        }
        if (as > 0) {
            ay -= (float) Math.sin(salto * Math.PI) * as * 0.3f;
            g.color(0x22000000);
            g.fillOval(ax, animalY() + animalS() * 1.15f, as * 0.9f, as * 0.18f);
            Arte.animal(g, alvo, ax, ay, as, d.tempo, salto > 0.4f);
        }
        // pontinhos com as perguntas da ronda
        for (int i = 0; i < PERGUNTAS; i++) {
            g.color(i < pergunta ? 0xFFFFC107 : 0x44000000);
            Arte.estrela(g, animalX() + (i - 1.5f) * 6 * u, h - 6 * u, 2.4f * u, 0);
        }
    }

}
