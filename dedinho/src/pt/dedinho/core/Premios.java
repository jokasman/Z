package pt.dedinho.core;

import pt.setorzero.core.Gfx;

/**
 * Presentes e autocolantes. Cada brincadeira vai somando pontos (um balão, um animal encontrado, uma ronda de um
 * jogo de pensar...); quando chegam ao limiar cai um presente no ecrã. A criança toca nele, ele abre-se e sai um
 * autocolante novo, que fica guardado na caderneta. O limiar sobe devagar (8 pontos no primeiro, até 30), para os
 * primeiros presentes chegarem depressa. Com a caderneta cheia continuam a sair autocolantes (repetidos).
 */
final class Premios {
    static final int TOTAL = Arte.ANIMAIS + Objetos.COISAS;
    static final int NADA = 0, ESPERA = 1, CAI = 2, FECHADO = 3, ABERTO = 4, VOA = 5;
    static final float T_CAI = 0.8f, T_ABERTO = 2.6f, T_VOA = 0.7f;
    static final int[] FUNDOS = {0xFFFFE0E9, 0xFFFFF4C2, 0xFFD7F5E6, 0xFFE4DCFF, 0xFFD6EEFF, 0xFFFFE3CC};

    final Dedinho d;
    float pontos, t, atraso;
    int fase, atual, cor, dados;

    Premios(Dedinho d) {
        this.d = d;
        pontos = d.store.get("premio_pontos", 0) / 10f;
    }

    boolean tem(int id) { return d.store.get("auto_" + id, 0) > 0; }

    int coletados() {
        int n = 0;
        for (int i = 0; i < TOTAL; i++) if (tem(i)) n++;
        return n;
    }

    float limiar() { return Math.min(30, 8 + 2 * coletados()); }

    boolean ativo() { return fase >= CAI; }

    /** Pontos ganhos a brincar; ao chegar ao limiar aparece um presente, depois do atraso (para a festa acabar). */
    void ganhar(float p, float atraso) {
        pontos += p;
        if (fase == NADA && pontos >= limiar()) {
            pontos -= limiar();
            fase = ESPERA;
            this.atraso = atraso;
            escolher();
        }
        d.store.put("premio_pontos", Math.round(pontos * 10));
    }

    /** Um autocolante que ainda falta (ao acaso); com a caderneta cheia, qualquer um. */
    void escolher() {
        int faltam = TOTAL - coletados();
        if (faltam > 0) {
            int k = d.rnd.nextInt(faltam);
            for (int i = 0; i < TOTAL; i++) if (!tem(i) && k-- == 0) { atual = i; break; }
        } else atual = d.rnd.nextInt(TOTAL);
        cor = Arte.VIVAS[d.rnd.nextInt(Arte.VIVAS.length)];
    }

    void update(float dt) {
        t += dt;
        switch (fase) {
            case ESPERA:
                atraso -= dt;
                if (atraso <= 0) {
                    fase = CAI;
                    t = 0;
                    d.tocar(Som.PRESENTE, 0.7f, 1);
                }
                break;
            case CAI:
                if (t >= T_CAI) { fase = FECHADO; t = 0; d.tocar(Som.TOQUE, 0.6f, 0.7f); }
                break;
            case ABERTO:
                if (t >= T_ABERTO) { fase = VOA; t = 0; }
                break;
            case VOA:
                if (t >= T_VOA) { fase = NADA; t = 0; }
                break;
            default:
        }
    }

    void down(float x, float y) {
        if (fase == CAI || fase == FECHADO) abrir();
        else if (fase == ABERTO && t > 0.8f) { fase = VOA; t = 0; }
    }

    void abrir() {
        fase = ABERTO;
        t = 0;
        boolean novo = !tem(atual);
        d.store.put("auto_" + atual, 1);
        d.store.put("auto_ultimo", atual + 1);
        d.tocar(Som.POP, 0.8f, 1);
        d.tocarDepois(novo ? Som.VIVA : Som.BRILHO, 0.8f, 1, 0.1f);
        d.tocarDepois(somDe(atual), 0.9f, 1, 0.6f);
        float cx = d.w / 2, cy = d.h / 2;
        d.fx.burst(d.rnd, cx, cy, 0, 30, 70 * d.u, 2.6f * d.u, Particulas.CONFETE);
        d.fx.burst(d.rnd, cx, cy, 0xFFFFD23F, 14, 55 * d.u, 3 * d.u, Particulas.ESTRELA);
    }

    /** O botão "voltar" fecha o presente; se ainda não foi aberto, volta a aparecer daqui a pouco. */
    void fechar() {
        if (fase == CAI || fase == FECHADO) { fase = ESPERA; atraso = 1.5f; }
        else if (fase >= ABERTO) fase = NADA;
    }

    static int somDe(int id) { return id < Arte.ANIMAIS ? Arte.voz(id) : Som.BRILHO; }

    /** Autocolante redondo com borda branca. */
    static void autocolante(Gfx g, int id, float x, float y, float r, float tempo, boolean fala) {
        g.color(0x33000000);
        g.fillCircle(x, y + r * 0.07f, r);
        g.color(0xFFFFFFFF);
        g.fillCircle(x, y, r);
        g.color(FUNDOS[(id + id / 6) % FUNDOS.length]);
        g.fillCircle(x, y, r * 0.88f);
        desenho(g, id, x, y, r, tempo, fala);
        g.color(0x55FFFFFF);
        g.fillOval(x - r * 0.45f, y - r * 0.55f, r * 0.22f, r * 0.12f);
    }

    /** Lugar vazio na caderneta: a sombra do autocolante que falta. */
    static void vazio(Gfx g, int id, float x, float y, float r, float tempo) {
        g.color(0x14000000);
        g.fillCircle(x, y, r);
        g.color(0x22FFFFFF);
        g.strokeCircle(x, y, r * 0.95f, r * 0.06f);
        desenho(new Arte.Silhueta(g, 0x26000000), id, x, y, r, tempo, false);
    }

    private static void desenho(Gfx g, int id, float x, float y, float r, float tempo, boolean fala) {
        if (id < Arte.ANIMAIS) Arte.animal(g, id, x, y + r * 0.1f, r * 0.45f, tempo, fala);
        else Objetos.coisa(g, id - Arte.ANIMAIS, x, y, r * 0.55f, tempo);
    }

    static void caixa(Gfx g, float x, float y, float s, int cor) {
        g.color(0x33000000);
        g.fillOval(x, y + s * 0.95f, s * 0.95f, s * 0.15f);
        g.color(Arte.mix(cor, 0xFF000000, 0.15f));
        g.fillRoundRect(x - s * 0.75f, y - s * 0.3f, s * 1.5f, s * 1.2f, s * 0.1f);
        g.color(cor);
        g.fillRoundRect(x - s * 0.85f, y - s * 0.55f, s * 1.7f, s * 0.38f, s * 0.1f);
        g.color(0xFFFFF59D);
        g.fillRect(x - s * 0.13f, y - s * 0.55f, s * 0.26f, s * 1.45f);
        g.fillRect(x - s * 0.75f, y + s * 0.15f, s * 1.5f, s * 0.2f);
        g.fillOval(x - s * 0.35f, y - s * 0.72f, s * 0.35f, s * 0.2f);
        g.fillOval(x + s * 0.35f, y - s * 0.72f, s * 0.35f, s * 0.2f);
        g.color(0xFFFFD54F);
        g.fillCircle(x, y - s * 0.6f, s * 0.15f);
    }

    void render(Gfx g) {
        if (fase < CAI) return;
        float w = d.w, h = d.h, u = d.u, cx = w / 2, cy = h / 2, s = Math.min(w, h) * 0.16f;
        float escuro = fase == VOA ? 0.35f * (1 - t / T_VOA) : 0.35f;
        g.color(Arte.alpha(0xFF000000, escuro));
        g.fillRect(0, 0, w, h);
        if (fase == CAI || fase == FECHADO) {
            float y;
            if (fase == CAI) {
                float f = Math.min(1, t / T_CAI);
                y = -s * 2 + (cy + s * 2) * f * f + (f > 0.85f ? -(float) Math.sin((f - 0.85f) / 0.15f * Math.PI) * s * 0.2f : 0);
            } else y = cy;
            g.save();
            g.translate(cx, y);
            if (fase == FECHADO) g.rotate((float) Math.sin(t * 9) * 0.08f * (1 + (float) Math.sin(t * 1.3f)));
            caixa(g, 0, 0, s, cor);
            g.restore();
            if (fase == FECHADO) {
                for (int i = 0; i < 6; i++) {
                    float a = t * 1.5f + i * 1.047f, rr = s * (1.5f + 0.15f * (float) Math.sin(t * 4 + i));
                    g.color(Arte.alpha(0xFFFFF59D, 0.6f + 0.4f * (float) Math.sin(t * 5 + i)));
                    Arte.estrela(g, cx + (float) Math.cos(a) * rr, cy + (float) Math.sin(a) * rr, u * 2.2f, t);
                }
                if (t > 2.5f) {
                    float fase2 = (t * 1.2f) % 1, oy = (float) Math.abs(Math.sin(fase2 * Math.PI)) * u * 2.5f;
                    Arte.mao(g, cx + s * 0.2f, cy + s * 0.1f + oy, 15 * u);
                }
            }
        } else if (fase == ABERTO) {
            float cresce = Math.min(1, t * 3.5f);
            float esc = cresce < 1 ? cresce * 1.15f : 1 + 0.03f * (float) Math.sin(t * 6);
            g.save();
            g.translate(cx, cy);
            g.rotate(t * 0.5f);
            g.color(0x55FFF59D);
            for (int i = 0; i < 12; i++) {
                float a = i * 0.5236f;
                Arte.tri(g, 0, 0, (float) Math.cos(a - 0.12f) * s * 3.2f, (float) Math.sin(a - 0.12f) * s * 3.2f,
                    (float) Math.cos(a + 0.12f) * s * 3.2f, (float) Math.sin(a + 0.12f) * s * 3.2f);
            }
            g.restore();
            autocolante(g, atual, cx, cy, s * 1.5f * esc, d.tempo, t > 0.6f && t < 1.4f);
        } else {
            float f = Atividade.suave(t / T_VOA), tx = w - 8 * u, ty = 8 * u;
            autocolante(g, atual, cx + (tx - cx) * f, cy + (ty - cy) * f, s * 1.5f * (1 - 0.8f * f), d.tempo, false);
        }
    }
}
