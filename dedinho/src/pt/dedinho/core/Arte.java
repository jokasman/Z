package pt.dedinho.core;

import pt.setorzero.core.Gfx;

/** Desenhos feitos com formas simples: estrelas, balões, arbustos, animais, a mão que ensina. */
final class Arte {
    static final int[] VIVAS = {0xFFFF5A5F, 0xFFFF9F1C, 0xFFFFD23F, 0xFF3BCEAC, 0xFF4D96FF, 0xFF9B5DE5, 0xFFF15BB5, 0xFF00BBF9};
    static final int GATO = 0, CAO = 1, PINTO = 2, SAPO = 3, PORCO = 4, VACA = 5,
        RATO = 6, MACACO = 7, LEAO = 8, PATO = 9, COELHO = 10, URSO = 11, ANIMAIS = 12;

    /** Som da voz de cada animal. */
    static int voz(int animal) { return animal < 6 ? Som.GATO + animal : Som.RATO + animal - 6; }

    static boolean ehVoz(int som) { return (som >= Som.GATO && som <= Som.VACA) || (som >= Som.RATO && som <= Som.URSO); }

    private static final float[] PTS = new float[64];

    private Arte() { }

    static int mix(int a, int b, float f) {
        f = Math.max(0, Math.min(1, f));
        int r = (int) (((a >> 16) & 255) * (1 - f) + ((b >> 16) & 255) * f);
        int gg = (int) (((a >> 8) & 255) * (1 - f) + ((b >> 8) & 255) * f);
        int bb = (int) ((a & 255) * (1 - f) + (b & 255) * f);
        return 0xFF000000 | (r << 16) | (gg << 8) | bb;
    }

    static int alpha(int c, float a) { return ((int) (255 * Math.max(0, Math.min(1, a))) << 24) | (c & 0xFFFFFF); }

    /** Cor do arco-íris (h entre 0 e 1), viva e clara. */
    static int arcoIris(float h) {
        h = h - (float) Math.floor(h);
        float x = h * 6;
        int i = (int) x;
        float f = x - i, s = 0.75f, v = 1f;
        float p = v * (1 - s), q = v * (1 - s * f), t = v * (1 - s * (1 - f));
        float r, gg, b;
        switch (i % 6) {
            case 0: r = v; gg = t; b = p; break;
            case 1: r = q; gg = v; b = p; break;
            case 2: r = p; gg = v; b = t; break;
            case 3: r = p; gg = q; b = v; break;
            case 4: r = t; gg = p; b = v; break;
            default: r = v; gg = p; b = q;
        }
        return 0xFF000000 | ((int) (r * 255) << 16) | ((int) (gg * 255) << 8) | (int) (b * 255);
    }

    /** Céu em degradê (faixas horizontais). */
    static void degrade(Gfx g, float x, float y, float w, float h, int cima, int baixo) {
        int n = 24;
        for (int i = 0; i < n; i++) {
            g.color(mix(cima, baixo, i / (float) (n - 1)));
            g.fillRect(x, y + h * i / n, w, h / n + 1);
        }
    }

    static void estrela(Gfx g, float x, float y, float r, float rot) {
        for (int i = 0; i < 10; i++) {
            float a = rot + i * 0.6283f - 1.5708f, rr = (i & 1) == 0 ? r : r * 0.45f;
            PTS[i * 2] = x + (float) Math.cos(a) * rr;
            PTS[i * 2 + 1] = y + (float) Math.sin(a) * rr;
        }
        g.fillPoly(PTS, 10);
    }

    static void coracao(Gfx g, float x, float y, float s) {
        g.fillCircle(x - s * 0.45f, y - s * 0.2f, s * 0.5f);
        g.fillCircle(x + s * 0.45f, y - s * 0.2f, s * 0.5f);
        PTS[0] = x - s * 0.93f; PTS[1] = y - s * 0.05f;
        PTS[2] = x + s * 0.93f; PTS[3] = y - s * 0.05f;
        PTS[4] = x; PTS[5] = y + s;
        g.fillPoly(PTS, 3);
    }

    static void nota(Gfx g, float x, float y, float s) {
        g.fillOval(x - s * 0.25f, y + s * 0.5f, s * 0.38f, s * 0.28f);
        g.line(x + s * 0.1f, y + s * 0.5f, x + s * 0.1f, y - s * 0.6f, s * 0.14f);
        PTS[0] = x + s * 0.05f; PTS[1] = y - s * 0.65f;
        PTS[2] = x + s * 0.6f; PTS[3] = y - s * 0.25f;
        PTS[4] = x + s * 0.55f; PTS[5] = y - s * 0.05f;
        PTS[6] = x + s * 0.05f; PTS[7] = y - s * 0.35f;
        g.fillPoly(PTS, 4);
    }

    static void tri(Gfx g, float x1, float y1, float x2, float y2, float x3, float y3) {
        PTS[0] = x1; PTS[1] = y1; PTS[2] = x2; PTS[3] = y2; PTS[4] = x3; PTS[5] = y3;
        g.fillPoly(PTS, 3);
    }

    /** Mão a apontar, com a ponta do dedo em (x, y). */
    static void mao(Gfx g, float x, float y, float s) {
        g.save();
        g.translate(x, y);
        g.rotate(-0.35f);
        for (int k = 0; k < 2; k++) {
            float o = k == 0 ? s * 0.07f : 0;
            g.color(k == 0 ? 0xFF6D4C41 : 0xFFFFE0BD);
            g.fillRoundRect(-s * 0.17f - o, -o, s * 0.34f + 2 * o, s * 0.95f + 2 * o, s * 0.17f + o);
            g.fillRoundRect(-s * 0.4f - o, s * 0.6f - o, s * 0.95f + 2 * o, s * 0.85f + 2 * o, s * 0.32f + o);
            g.fillOval(-s * 0.42f, s * 0.95f, s * 0.2f + o, s * 0.3f + o);
        }
        g.color(0x55D7A77F);
        g.fillRoundRect(s * 0.17f, s * 0.68f, s * 0.12f, s * 0.35f, s * 0.06f);
        g.fillRoundRect(s * 0.33f, s * 0.7f, s * 0.12f, s * 0.33f, s * 0.06f);
        g.color(0x88FFFFFF);
        g.fillOval(-s * 0.05f, s * 0.12f, s * 0.05f, s * 0.12f);
        g.restore();
    }

    static void balao(Gfx g, float x, float y, float r, int cor, float tempo, boolean rosto) {
        float rx = r * 0.86f;
        g.color(0xAA8D8D8D);
        float px = x, py = y + r * 1.05f;
        for (int i = 1; i <= 8; i++) {
            float ny = y + r * 1.05f + i * r * 0.22f;
            float nx = x + (float) Math.sin(tempo * 3 + i * 0.9f) * r * 0.08f * i / 8f;
            g.line(px, py, nx, ny, Math.max(1, r * 0.04f));
            px = nx;
            py = ny;
        }
        g.color(mix(cor, 0xFF000000, 0.2f));
        tri(g, x, y + r * 0.9f, x - r * 0.13f, y + r * 1.1f, x + r * 0.13f, y + r * 1.1f);
        g.fillOval(x, y + r * 0.04f, rx, r);
        g.color(cor);
        g.fillOval(x - r * 0.04f, y, rx * 0.97f, r * 0.97f);
        g.color(0x99FFFFFF);
        g.fillOval(x - r * 0.38f, y - r * 0.4f, r * 0.16f, r * 0.3f);
        g.fillCircle(x - r * 0.3f, y - r * 0.02f, r * 0.06f);
        if (rosto) {
            g.color(0xCC3E2723);
            g.fillCircle(x - r * 0.28f, y - r * 0.1f, r * 0.08f);
            g.fillCircle(x + r * 0.24f, y - r * 0.1f, r * 0.08f);
            sorriso(g, x - r * 0.02f, y + r * 0.12f, r * 0.24f, r * 0.06f);
            g.color(0x55FFFFFF);
            g.fillCircle(x - r * 0.48f, y + r * 0.12f, r * 0.1f);
            g.fillCircle(x + r * 0.44f, y + r * 0.12f, r * 0.1f);
        }
    }

    /** Arco virado para cima (sorriso), com a cor já escolhida. */
    static void sorriso(Gfx g, float x, float y, float raio, float esp) {
        float px = x - raio, py = y;
        for (int i = 1; i <= 8; i++) {
            float a = (float) Math.PI * i / 8;
            float nx = x - (float) Math.cos(a) * raio, ny = y + (float) Math.sin(a) * raio * 0.7f;
            g.line(px, py, nx, ny, esp);
            px = nx;
            py = ny;
        }
    }

    static void nuvem(Gfx g, float x, float y, float s) {
        g.color(0xFFFFFFFF);
        g.fillCircle(x - s * 0.6f, y + s * 0.1f, s * 0.45f);
        g.fillCircle(x, y - s * 0.15f, s * 0.6f);
        g.fillCircle(x + s * 0.6f, y + s * 0.1f, s * 0.45f);
        g.fillRoundRect(x - s * 1.05f, y + s * 0.05f, s * 2.1f, s * 0.5f, s * 0.25f);
    }

    static void sol(Gfx g, float x, float y, float r, float tempo) {
        g.color(0x66FFE066);
        for (int i = 0; i < 10; i++) {
            float a = tempo * 0.3f + i * 0.6283f;
            float c = (float) Math.cos(a), s = (float) Math.sin(a);
            g.line(x + c * r * 1.25f, y + s * r * 1.25f, x + c * r * 1.65f, y + s * r * 1.65f, r * 0.18f);
        }
        g.color(0xFFFFD93D);
        g.fillCircle(x, y, r);
        g.color(0xFFFFE885);
        g.fillCircle(x - r * 0.2f, y - r * 0.25f, r * 0.55f);
        g.color(0xFF8D6E63);
        olhos(g, x, y - r * 0.12f, r * 0.32f, r * 0.1f, tempo, 1.7f);
        sorriso(g, x, y + r * 0.18f, r * 0.3f, r * 0.08f);
        g.color(0x66FF8A65);
        g.fillCircle(x - r * 0.55f, y + r * 0.2f, r * 0.14f);
        g.fillCircle(x + r * 0.55f, y + r * 0.2f, r * 0.14f);
    }

    /** Arbusto: centro em (x, y), largura ~2s. */
    static void arbusto(Gfx g, float x, float y, float s) {
        int esc = 0xFF2E7D32, med = 0xFF43A047, cla = 0xFF66BB6A;
        g.color(esc);
        g.fillOval(x, y + s * 0.35f, s * 1.15f, s * 0.45f);
        g.color(med);
        g.fillCircle(x - s * 0.62f, y + s * 0.1f, s * 0.52f);
        g.fillCircle(x + s * 0.62f, y + s * 0.1f, s * 0.52f);
        g.fillCircle(x - s * 0.25f, y - s * 0.3f, s * 0.55f);
        g.fillCircle(x + s * 0.3f, y - s * 0.25f, s * 0.55f);
        g.fillRoundRect(x - s * 1.1f, y + s * 0.05f, s * 2.2f, s * 0.55f, s * 0.27f);
        g.color(cla);
        g.fillCircle(x - s * 0.35f, y - s * 0.42f, s * 0.25f);
        g.fillCircle(x + s * 0.4f, y - s * 0.35f, s * 0.2f);
        g.fillCircle(x - s * 0.8f, y, s * 0.18f);
        g.color(0xFFFF8A80);
        g.fillCircle(x + s * 0.75f, y + s * 0.05f, s * 0.08f);
        g.fillCircle(x - s * 0.1f, y + s * 0.25f, s * 0.08f);
        g.fillCircle(x + s * 0.15f, y - s * 0.55f, s * 0.08f);
    }

    static void casa(Gfx g, float x, float y, float s) {
        g.color(0xFFFF7043);
        tri(g, x - s * 0.62f, y - s * 0.02f, x + s * 0.62f, y - s * 0.02f, x, y - s * 0.6f);
        g.color(0xFFFFF3E0);
        g.fillRect(x - s * 0.42f, y - s * 0.05f, s * 0.84f, s * 0.6f);
        g.color(0xFF8D6E63);
        g.fillRoundRect(x - s * 0.13f, y + s * 0.15f, s * 0.26f, s * 0.4f, s * 0.08f);
    }

    /** Dois olhos pretos com brilho; pestanejam de vez em quando. */
    static void olhos(Gfx g, float x, float y, float sep, float r, float tempo, float fase) {
        boolean fechado = ((tempo + fase) % 3.3f) < 0.14f;
        g.color(0xFF2B2118);
        for (int k = -1; k <= 1; k += 2) {
            if (fechado) g.fillRoundRect(x + k * sep - r, y - r * 0.2f, r * 2, r * 0.45f, r * 0.2f);
            else g.fillOval(x + k * sep, y, r, r * 1.15f);
        }
        if (!fechado) {
            g.color(0xFFFFFFFF);
            for (int k = -1; k <= 1; k += 2) g.fillCircle(x + k * sep - r * 0.3f, y - r * 0.4f, r * 0.35f);
            g.color(0xFF2B2118);
        }
    }

    private static void bochechas(Gfx g, float x, float y, float sep, float r) {
        g.color(0x66FF6F91);
        g.fillCircle(x - sep, y, r);
        g.fillCircle(x + sep, y, r);
    }

    /** Animal com a cabeça centrada em (x, y) e raio s. boca = está a fazer o som. */
    static void animal(Gfx g, int tipo, float x, float y, float s, float tempo, boolean boca) {
        float fase = tipo * 0.7f;
        switch (tipo) {
            case GATO: {
                int pelo = 0xFFFFA94D, escuro = 0xFFE8873A;
                g.color(escuro);
                tri(g, x - s * 0.9f, y - s * 0.2f, x - s * 0.72f, y - s * 1.25f, x - s * 0.05f, y - s * 0.8f);
                tri(g, x + s * 0.9f, y - s * 0.2f, x + s * 0.72f, y - s * 1.25f, x + s * 0.05f, y - s * 0.8f);
                g.color(0xFFFFB3C6);
                tri(g, x - s * 0.72f, y - s * 0.4f, x - s * 0.66f, y - s * 1.0f, x - s * 0.28f, y - s * 0.75f);
                tri(g, x + s * 0.72f, y - s * 0.4f, x + s * 0.66f, y - s * 1.0f, x + s * 0.28f, y - s * 0.75f);
                g.color(pelo);
                g.fillOval(x, y, s * 1.05f, s * 0.95f);
                g.color(escuro);
                g.fillRoundRect(x - s * 0.08f, y - s * 0.95f, s * 0.16f, s * 0.3f, s * 0.08f);
                g.fillRoundRect(x - s * 0.32f, y - s * 0.9f, s * 0.14f, s * 0.24f, s * 0.07f);
                g.fillRoundRect(x + s * 0.18f, y - s * 0.9f, s * 0.14f, s * 0.24f, s * 0.07f);
                g.color(0xFFFFE0C2);
                g.fillOval(x, y + s * 0.38f, s * 0.48f, s * 0.36f);
                olhos(g, x, y - s * 0.1f, s * 0.38f, s * 0.13f, tempo, fase);
                bochechas(g, x, y + s * 0.25f, s * 0.6f, s * 0.14f);
                g.color(0xFFFF6F91);
                tri(g, x - s * 0.1f, y + s * 0.15f, x + s * 0.1f, y + s * 0.15f, x, y + s * 0.27f);
                g.color(0xFF5D4037);
                if (boca) g.fillOval(x, y + s * 0.48f, s * 0.14f, s * 0.15f);
                else {
                    sorriso(g, x - s * 0.11f, y + s * 0.3f, s * 0.11f, s * 0.05f);
                    sorriso(g, x + s * 0.11f, y + s * 0.3f, s * 0.11f, s * 0.05f);
                }
                for (int k = -1; k <= 1; k += 2) {
                    g.line(x + k * s * 0.3f, y + s * 0.3f, x + k * s * 1.05f, y + s * 0.2f, s * 0.03f);
                    g.line(x + k * s * 0.3f, y + s * 0.38f, x + k * s * 1.02f, y + s * 0.45f, s * 0.03f);
                }
                break;
            }
            case CAO: {
                int pelo = 0xFFC68B59, orelha = 0xFF7B4B2A;
                g.color(orelha);
                g.save(); g.translate(x - s * 0.85f, y - s * 0.05f); g.rotate(0.35f);
                g.fillOval(0, s * 0.2f, s * 0.3f, s * 0.62f);
                g.restore();
                g.save(); g.translate(x + s * 0.85f, y - s * 0.05f); g.rotate(-0.35f);
                g.fillOval(0, s * 0.2f, s * 0.3f, s * 0.62f);
                g.restore();
                g.color(pelo);
                g.fillCircle(x, y, s);
                g.color(0xFFA0683D);
                g.fillOval(x + s * 0.38f, y - s * 0.2f, s * 0.3f, s * 0.28f);
                g.color(0xFFF2D3B3);
                g.fillOval(x, y + s * 0.38f, s * 0.55f, s * 0.4f);
                olhos(g, x, y - s * 0.18f, s * 0.36f, s * 0.13f, tempo, fase);
                g.fillOval(x, y + s * 0.2f, s * 0.2f, s * 0.14f);
                g.color(0x99FFFFFF);
                g.fillCircle(x - s * 0.06f, y + s * 0.16f, s * 0.05f);
                g.color(0xFF5D4037);
                g.line(x, y + s * 0.3f, x, y + s * 0.45f, s * 0.05f);
                if (boca) {
                    g.fillOval(x, y + s * 0.58f, s * 0.22f, s * 0.16f);
                    g.color(0xFFFF6F91);
                    g.fillOval(x, y + s * 0.68f, s * 0.13f, s * 0.12f);
                } else {
                    g.line(x, y + s * 0.45f, x - s * 0.18f, y + s * 0.52f, s * 0.05f);
                    g.line(x, y + s * 0.45f, x + s * 0.18f, y + s * 0.52f, s * 0.05f);
                }
                break;
            }
            case PINTO: {
                int pena = 0xFFFFD93D;
                g.color(0xFFF5B700);
                g.fillOval(x - s * 0.15f, y - s * 0.95f, s * 0.12f, s * 0.25f);
                g.fillOval(x + s * 0.08f, y - s * 0.98f, s * 0.12f, s * 0.28f);
                g.fillOval(x - s * 0.9f, y + s * 0.25f, s * 0.25f, s * 0.38f);
                g.fillOval(x + s * 0.9f, y + s * 0.25f, s * 0.25f, s * 0.38f);
                g.color(pena);
                g.fillCircle(x, y, s * 0.95f);
                g.color(0xFFFFE885);
                g.fillCircle(x - s * 0.25f, y - s * 0.3f, s * 0.4f);
                olhos(g, x, y - s * 0.15f, s * 0.32f, s * 0.12f, tempo, fase);
                bochechas(g, x, y + s * 0.15f, s * 0.55f, s * 0.13f);
                g.color(0xFFFF8F00);
                if (boca) {
                    tri(g, x - s * 0.2f, y + s * 0.12f, x + s * 0.2f, y + s * 0.12f, x, y - s * 0.02f);
                    tri(g, x - s * 0.17f, y + s * 0.22f, x + s * 0.17f, y + s * 0.22f, x, y + s * 0.42f);
                } else {
                    tri(g, x - s * 0.18f, y + s * 0.1f, x + s * 0.18f, y + s * 0.1f, x, y + s * 0.34f);
                }
                break;
            }
            case SAPO: {
                int verde = 0xFF6BCB77, escuro = 0xFF4D9F59;
                g.color(verde);
                g.fillCircle(x - s * 0.5f, y - s * 0.62f, s * 0.36f);
                g.fillCircle(x + s * 0.5f, y - s * 0.62f, s * 0.36f);
                g.fillOval(x, y, s * 1.15f, s * 0.85f);
                g.color(escuro);
                g.fillCircle(x - s * 0.55f, y + s * 0.1f, s * 0.08f);
                g.fillCircle(x + s * 0.6f, y - s * 0.05f, s * 0.06f);
                g.color(0xFFFFFFFF);
                g.fillCircle(x - s * 0.5f, y - s * 0.65f, s * 0.25f);
                g.fillCircle(x + s * 0.5f, y - s * 0.65f, s * 0.25f);
                olhos(g, x, y - s * 0.62f, s * 0.5f, s * 0.12f, tempo, fase);
                bochechas(g, x, y + s * 0.12f, s * 0.75f, s * 0.15f);
                g.color(0xFF2E5E35);
                if (boca) {
                    g.fillOval(x, y + s * 0.3f, s * 0.5f, s * 0.25f);
                    g.color(0xFFFF6F91);
                    g.fillOval(x, y + s * 0.4f, s * 0.25f, s * 0.12f);
                } else sorriso(g, x, y + s * 0.15f, s * 0.6f, s * 0.07f);
                break;
            }
            case PORCO: {
                int rosa = 0xFFFFB3C6, escuro = 0xFFF48FB1;
                g.color(escuro);
                tri(g, x - s * 0.85f, y - s * 0.35f, x - s * 0.75f, y - s * 1.15f, x - s * 0.2f, y - s * 0.85f);
                tri(g, x + s * 0.85f, y - s * 0.35f, x + s * 0.75f, y - s * 1.15f, x + s * 0.2f, y - s * 0.85f);
                g.color(rosa);
                g.fillCircle(x, y, s);
                olhos(g, x, y - s * 0.25f, s * 0.38f, s * 0.12f, tempo, fase);
                bochechas(g, x, y + s * 0.2f, s * 0.68f, s * 0.15f);
                g.color(escuro);
                g.fillOval(x, y + s * 0.22f, s * 0.42f, s * 0.3f);
                g.color(0xFFC2185B);
                g.fillOval(x - s * 0.15f, y + s * 0.22f, s * 0.07f, s * 0.11f);
                g.fillOval(x + s * 0.15f, y + s * 0.22f, s * 0.07f, s * 0.11f);
                if (boca) {
                    g.color(0xFF8D3B57);
                    g.fillOval(x, y + s * 0.68f, s * 0.18f, s * 0.12f);
                }
                break;
            }
            case VACA: {
                g.color(0xFFFFF3C4);
                tri(g, x - s * 0.55f, y - s * 0.7f, x - s * 0.25f, y - s * 0.85f, x - s * 0.62f, y - s * 1.25f);
                tri(g, x + s * 0.55f, y - s * 0.7f, x + s * 0.25f, y - s * 0.85f, x + s * 0.62f, y - s * 1.25f);
                g.color(0xFF9E9E9E);
                g.fillOval(x - s * 1.0f, y - s * 0.35f, s * 0.35f, s * 0.18f);
                g.fillOval(x + s * 1.0f, y - s * 0.35f, s * 0.35f, s * 0.18f);
                g.color(0xFFFAFAFA);
                g.fillOval(x, y, s * 0.9f, s * 1.0f);
                g.color(0xFF3E3E3E);
                g.fillCircle(x - s * 0.45f, y - s * 0.5f, s * 0.28f);
                g.fillCircle(x + s * 0.6f, y + s * 0.15f, s * 0.15f);
                olhos(g, x, y - s * 0.2f, s * 0.34f, s * 0.12f, tempo, fase);
                g.color(0xFFFFB3C6);
                g.fillOval(x, y + s * 0.5f, s * 0.68f, s * 0.42f);
                g.color(0xFFC2185B);
                g.fillOval(x - s * 0.25f, y + s * 0.42f, s * 0.08f, s * 0.12f);
                g.fillOval(x + s * 0.25f, y + s * 0.42f, s * 0.08f, s * 0.12f);
                if (boca) {
                    g.color(0xFF8D3B57);
                    g.fillOval(x, y + s * 0.7f, s * 0.25f, s * 0.12f);
                } else {
                    g.color(0xFFC2185B);
                    sorriso(g, x, y + s * 0.66f, s * 0.2f, s * 0.04f);
                }
                break;
            }
            case RATO: {
                g.color(0xFF90A4AE);
                g.fillCircle(x - s * 0.78f, y - s * 0.6f, s * 0.5f);
                g.fillCircle(x + s * 0.78f, y - s * 0.6f, s * 0.5f);
                g.color(0xFFFFB3C6);
                g.fillCircle(x - s * 0.78f, y - s * 0.6f, s * 0.32f);
                g.fillCircle(x + s * 0.78f, y - s * 0.6f, s * 0.32f);
                g.color(0xFFB0BEC5);
                g.fillOval(x, y + s * 0.05f, s * 0.9f, s * 0.85f);
                g.color(0xFFCFD8DC);
                g.fillOval(x, y + s * 0.38f, s * 0.45f, s * 0.3f);
                olhos(g, x, y - s * 0.12f, s * 0.32f, s * 0.12f, tempo, fase);
                bochechas(g, x, y + s * 0.2f, s * 0.55f, s * 0.13f);
                g.color(0xFFFF6F91);
                g.fillCircle(x, y + s * 0.22f, s * 0.11f);
                g.color(0xFF78909C);
                for (int k = -1; k <= 1; k += 2) {
                    g.line(x + k * s * 0.2f, y + s * 0.3f, x + k * s * 0.95f, y + s * 0.18f, s * 0.03f);
                    g.line(x + k * s * 0.2f, y + s * 0.36f, x + k * s * 0.92f, y + s * 0.45f, s * 0.03f);
                }
                g.color(0xFF5D4037);
                if (boca) {
                    g.fillOval(x, y + s * 0.5f, s * 0.15f, s * 0.13f);
                    g.color(0xFFFFFFFF);
                    g.fillRect(x - s * 0.08f, y + s * 0.38f, s * 0.16f, s * 0.1f);
                } else {
                    sorriso(g, x - s * 0.08f, y + s * 0.34f, s * 0.08f, s * 0.04f);
                    sorriso(g, x + s * 0.08f, y + s * 0.34f, s * 0.08f, s * 0.04f);
                }
                break;
            }
            case MACACO: {
                int pelo = 0xFF8D6E63, cara = 0xFFFFE0B2;
                g.color(pelo);
                g.fillCircle(x - s * 0.95f, y, s * 0.32f);
                g.fillCircle(x + s * 0.95f, y, s * 0.32f);
                g.color(cara);
                g.fillCircle(x - s * 0.95f, y, s * 0.18f);
                g.fillCircle(x + s * 0.95f, y, s * 0.18f);
                g.color(pelo);
                g.fillCircle(x, y, s);
                g.fillOval(x - s * 0.1f, y - s * 0.95f, s * 0.12f, s * 0.2f);
                g.fillOval(x + s * 0.1f, y - s * 0.97f, s * 0.12f, s * 0.22f);
                g.color(cara);
                g.fillCircle(x - s * 0.3f, y - s * 0.15f, s * 0.36f);
                g.fillCircle(x + s * 0.3f, y - s * 0.15f, s * 0.36f);
                g.fillOval(x, y + s * 0.35f, s * 0.62f, s * 0.42f);
                olhos(g, x, y - s * 0.15f, s * 0.3f, s * 0.12f, tempo, fase);
                g.fillCircle(x - s * 0.08f, y + s * 0.2f, s * 0.04f);
                g.fillCircle(x + s * 0.08f, y + s * 0.2f, s * 0.04f);
                g.color(0xFF5D4037);
                if (boca) {
                    g.fillOval(x, y + s * 0.5f, s * 0.3f, s * 0.17f);
                    g.color(0xFFFF6F91);
                    g.fillOval(x, y + s * 0.58f, s * 0.16f, s * 0.07f);
                } else sorriso(g, x, y + s * 0.38f, s * 0.3f, s * 0.05f);
                break;
            }
            case LEAO: {
                g.color(0xFFC1662B);
                for (int k = 0; k < 14; k++) {
                    float a = k * 6.2832f / 14;
                    g.fillCircle(x + (float) Math.cos(a) * s * 0.95f, y + (float) Math.sin(a) * s * 0.95f, s * 0.36f);
                }
                g.color(0xFFE08A3C);
                g.fillCircle(x, y, s);
                g.color(0xFFFFB74D);
                g.fillCircle(x - s * 0.6f, y - s * 0.62f, s * 0.2f);
                g.fillCircle(x + s * 0.6f, y - s * 0.62f, s * 0.2f);
                g.fillCircle(x, y + s * 0.05f, s * 0.78f);
                g.color(0xFFFFE0B2);
                g.fillOval(x, y + s * 0.36f, s * 0.42f, s * 0.3f);
                olhos(g, x, y - s * 0.15f, s * 0.3f, s * 0.12f, tempo, fase);
                bochechas(g, x, y + s * 0.15f, s * 0.52f, s * 0.12f);
                g.color(0xFF6D4C41);
                tri(g, x - s * 0.13f, y + s * 0.17f, x + s * 0.13f, y + s * 0.17f, x, y + s * 0.3f);
                g.fillCircle(x - s * 0.22f, y + s * 0.38f, s * 0.03f);
                g.fillCircle(x - s * 0.3f, y + s * 0.32f, s * 0.03f);
                g.fillCircle(x + s * 0.22f, y + s * 0.38f, s * 0.03f);
                g.fillCircle(x + s * 0.3f, y + s * 0.32f, s * 0.03f);
                if (boca) {
                    g.fillOval(x, y + s * 0.5f, s * 0.22f, s * 0.18f);
                    g.color(0xFFFF6F91);
                    g.fillOval(x, y + s * 0.58f, s * 0.12f, s * 0.08f);
                } else {
                    g.line(x, y + s * 0.3f, x, y + s * 0.4f, s * 0.04f);
                    sorriso(g, x - s * 0.09f, y + s * 0.4f, s * 0.09f, s * 0.04f);
                    sorriso(g, x + s * 0.09f, y + s * 0.4f, s * 0.09f, s * 0.04f);
                }
                break;
            }
            case PATO: {
                g.color(0xFFFFFFFF);
                g.fillCircle(x, y, s * 0.95f);
                g.fillOval(x + s * 0.12f, y - s * 0.98f, s * 0.12f, s * 0.24f);
                g.fillOval(x - s * 0.05f, y - s * 1.0f, s * 0.1f, s * 0.2f);
                g.color(0xFFECEFF1);
                g.fillCircle(x + s * 0.35f, y + s * 0.4f, s * 0.4f);
                olhos(g, x, y - s * 0.25f, s * 0.32f, s * 0.12f, tempo, fase);
                bochechas(g, x, y + s * 0.02f, s * 0.62f, s * 0.13f);
                g.color(0xFFFF9800);
                if (boca) {
                    g.fillOval(x, y + s * 0.2f, s * 0.68f, s * 0.15f);
                    g.color(0xFF8D3B57);
                    g.fillOval(x, y + s * 0.36f, s * 0.42f, s * 0.08f);
                    g.color(0xFFF57C00);
                    g.fillOval(x, y + s * 0.5f, s * 0.6f, s * 0.13f);
                } else {
                    g.fillOval(x, y + s * 0.3f, s * 0.7f, s * 0.2f);
                    g.color(0xFFF57C00);
                    g.fillOval(x, y + s * 0.4f, s * 0.6f, s * 0.1f);
                    g.color(0xFFBF5B00);
                    g.fillCircle(x - s * 0.12f, y + s * 0.24f, s * 0.035f);
                    g.fillCircle(x + s * 0.12f, y + s * 0.24f, s * 0.035f);
                }
                break;
            }
            case COELHO: {
                int pelo = 0xFFF2F2F2, rosa = 0xFFFFB3C6;
                g.color(pelo);
                g.fillOval(x - s * 0.36f, y - s * 1.2f, s * 0.24f, s * 0.66f);
                g.fillOval(x + s * 0.36f, y - s * 1.2f, s * 0.24f, s * 0.66f);
                g.color(rosa);
                g.fillOval(x - s * 0.36f, y - s * 1.16f, s * 0.12f, s * 0.5f);
                g.fillOval(x + s * 0.36f, y - s * 1.16f, s * 0.12f, s * 0.5f);
                g.color(pelo);
                g.fillCircle(x, y, s * 0.92f);
                olhos(g, x, y - s * 0.1f, s * 0.32f, s * 0.12f, tempo, fase);
                bochechas(g, x, y + s * 0.2f, s * 0.55f, s * 0.14f);
                g.color(0xFFFF6F91);
                tri(g, x - s * 0.1f, y + s * 0.16f, x + s * 0.1f, y + s * 0.16f, x, y + s * 0.27f);
                g.color(0xFFBDBDBD);
                for (int k = -1; k <= 1; k += 2) {
                    g.line(x + k * s * 0.2f, y + s * 0.26f, x + k * s * 0.85f, y + s * 0.16f, s * 0.03f);
                    g.line(x + k * s * 0.2f, y + s * 0.32f, x + k * s * 0.82f, y + s * 0.4f, s * 0.03f);
                }
                if (boca) {
                    g.color(0xFF8D3B57);
                    g.fillOval(x, y + s * 0.5f, s * 0.15f, s * 0.13f);
                }
                g.color(0xFFBDBDBD);
                g.fillRoundRect(x - s * 0.12f, y + s * 0.32f, s * 0.24f, s * 0.2f, s * 0.04f);
                g.color(0xFFFFFFFF);
                g.fillRoundRect(x - s * 0.1f, y + s * 0.33f, s * 0.2f, s * 0.17f, s * 0.03f);
                g.color(0xFFBDBDBD);
                g.line(x, y + s * 0.34f, x, y + s * 0.49f, s * 0.02f);
                break;
            }
            case URSO: {
                int pelo = 0xFF8D5A3B, claro = 0xFFD7B899;
                g.color(pelo);
                g.fillCircle(x - s * 0.72f, y - s * 0.72f, s * 0.3f);
                g.fillCircle(x + s * 0.72f, y - s * 0.72f, s * 0.3f);
                g.color(claro);
                g.fillCircle(x - s * 0.72f, y - s * 0.72f, s * 0.17f);
                g.fillCircle(x + s * 0.72f, y - s * 0.72f, s * 0.17f);
                g.color(pelo);
                g.fillCircle(x, y, s);
                g.color(claro);
                g.fillOval(x, y + s * 0.35f, s * 0.47f, s * 0.36f);
                olhos(g, x, y - s * 0.2f, s * 0.36f, s * 0.12f, tempo, fase);
                bochechas(g, x, y + s * 0.15f, s * 0.62f, s * 0.14f);
                g.color(0xFF3E2723);
                g.fillOval(x, y + s * 0.2f, s * 0.17f, s * 0.11f);
                g.color(0x99FFFFFF);
                g.fillCircle(x - s * 0.05f, y + s * 0.17f, s * 0.04f);
                g.color(0xFF3E2723);
                g.line(x, y + s * 0.3f, x, y + s * 0.42f, s * 0.04f);
                if (boca) g.fillOval(x, y + s * 0.54f, s * 0.2f, s * 0.14f);
                else {
                    sorriso(g, x - s * 0.1f, y + s * 0.42f, s * 0.1f, s * 0.04f);
                    sorriso(g, x + s * 0.1f, y + s * 0.42f, s * 0.1f, s * 0.04f);
                }
                break;
            }
            default:
        }
    }

    // ---------------------------------------------------------------- jogos de pensar

    /** As 5 formas básicas (0-4) e as mais difíceis (5-8), só nos níveis altos do encaixar. */
    static final int CIRCULO = 0, QUADRADO = 1, TRIANGULO = 2, ESTRELA = 3, CORACAO = 4, FORMAS = 5;
    static final int LOSANGO = 5, HEXAGONO = 6, PENTAGONO = 7, LUA = 8, TODAS_FORMAS = 9;

    /** Forma geométrica cheia (cor já escolhida), centrada em (x, y), com "raio" r. */
    static void forma(Gfx g, int tipo, float x, float y, float r) {
        switch (tipo) {
            case CIRCULO: g.fillCircle(x, y, r); break;
            case QUADRADO: g.fillRoundRect(x - r * 0.88f, y - r * 0.88f, r * 1.76f, r * 1.76f, r * 0.18f); break;
            case TRIANGULO: tri(g, x, y - r * 1.05f, x + r * 1.05f, y + r * 0.8f, x - r * 1.05f, y + r * 0.8f); break;
            case ESTRELA: estrela(g, x, y + r * 0.08f, r * 1.12f, 0); break;
            case LOSANGO: g.fillPoly(new float[]{x, y - r * 1.12f, x + r * 0.85f, y, x, y + r * 1.12f, x - r * 0.85f, y}, 4); break;
            case HEXAGONO: poligono(g, x, y, r * 1.02f, 6, 0); break;
            case PENTAGONO: poligono(g, x, y + r * 0.06f, r * 1.05f, 5, -(float) Math.PI / 2); break;
            case LUA: lua(g, x, y, r * 1.05f); break;
            default: coracao(g, x, y + r * 0.05f, r * 1.02f);
        }
    }

    /** Polígono regular cheio com k lados (a0 = ângulo do primeiro vértice). */
    static void poligono(Gfx g, float x, float y, float r, int k, float a0) {
        float[] p = new float[k * 2];
        for (int i = 0; i < k; i++) {
            double a = a0 + i * 2 * Math.PI / k;
            p[i * 2] = x + (float) Math.cos(a) * r;
            p[i * 2 + 1] = y + (float) Math.sin(a) * r;
        }
        g.fillPoly(p, k);
    }

    /** Lua em quarto crescente (aberta para a direita): círculo menos outro círculo deslocado para a direita. */
    static void lua(Gfx g, float x, float y, float r) {
        int k = 20;
        double dd = 0.55, r2 = 0.82, cx = (dd * dd + 1 - r2 * r2) / (2 * dd), cy = Math.sqrt(1 - cx * cx);
        double ao = Math.atan2(cy, cx), ai = Math.atan2(cy, cx - dd);
        float[] p = new float[k * 4];
        for (int i = 0; i < k; i++) {
            double a = ao + (2 * Math.PI - 2 * ao) * i / (k - 1);
            p[i * 2] = x + (float) Math.cos(a) * r;
            p[i * 2 + 1] = y + (float) Math.sin(a) * r;
        }
        for (int i = 0; i < k; i++) {
            double a = (2 * Math.PI - ai) - (2 * Math.PI - 2 * ai) * i / (k - 1);
            p[(k + i) * 2] = x + (float) (dd + Math.cos(a) * r2) * r;
            p[(k + i) * 2 + 1] = y + (float) Math.sin(a) * (float) r2 * r;
        }
        g.fillPoly(p, k * 2);
    }

    // ---------------------------------------------------------------- algarismos (desenhados com traços)

    /** Traços de cada algarismo numa caixa 0,6 × 1 (x, y, x, y, ...; y para baixo). */
    static final float[][][] TRACOS = new float[10][][];

    static {
        TRACOS[0] = new float[][]{arco(0.3f, 0.5f, 0.26f, 0.46f, 0, 360, 28)};
        TRACOS[1] = new float[][]{{0.1f, 0.22f, 0.33f, 0.03f, 0.33f, 0.97f}, {0.1f, 0.97f, 0.56f, 0.97f}};
        TRACOS[2] = new float[][]{junta(arco(0.3f, 0.29f, 0.25f, 0.25f, -165, 25, 14), new float[]{0.04f, 0.97f, 0.58f, 0.97f})};
        TRACOS[3] = new float[][]{junta(arco(0.28f, 0.27f, 0.24f, 0.23f, -160, 90, 14), arco(0.28f, 0.73f, 0.27f, 0.25f, -90, 160, 14))};
        TRACOS[4] = new float[][]{{0.45f, 0.97f, 0.45f, 0.03f, 0.03f, 0.68f, 0.6f, 0.68f}};
        TRACOS[5] = new float[][]{junta(new float[]{0.55f, 0.03f, 0.13f, 0.03f, 0.09f, 0.47f}, arco(0.3f, 0.7f, 0.27f, 0.27f, -125, 150, 16))};
        TRACOS[6] = new float[][]{junta(bez(0.52f, 0.04f, 0.05f, 0.2f, 0.04f, 0.72f, 12), arco(0.3f, 0.72f, 0.26f, 0.25f, 180, 540, 24))};
        TRACOS[7] = new float[][]{{0.03f, 0.03f, 0.58f, 0.03f, 0.2f, 0.97f}};
        TRACOS[8] = new float[][]{arco(0.3f, 0.27f, 0.21f, 0.22f, 90, 450, 24), arco(0.3f, 0.73f, 0.27f, 0.24f, -90, 270, 24)};
        TRACOS[9] = new float[][]{junta(arco(0.3f, 0.29f, 0.26f, 0.25f, 0, 360, 24), bez(0.56f, 0.29f, 0.58f, 0.8f, 0.12f, 0.96f, 12))};
    }

    static float[] arco(float cx, float cy, float rx, float ry, float g0, float g1, int k) {
        float[] p = new float[(k + 1) * 2];
        for (int i = 0; i <= k; i++) {
            double a = Math.toRadians(g0 + (g1 - g0) * i / k);
            p[i * 2] = cx + (float) Math.cos(a) * rx;
            p[i * 2 + 1] = cy + (float) Math.sin(a) * ry;
        }
        return p;
    }

    static float[] bez(float x0, float y0, float x1, float y1, float x2, float y2, int k) {
        float[] p = new float[(k + 1) * 2];
        for (int i = 0; i <= k; i++) {
            float t = i / (float) k, a = (1 - t) * (1 - t), b = 2 * t * (1 - t), c = t * t;
            p[i * 2] = a * x0 + b * x1 + c * x2;
            p[i * 2 + 1] = a * y0 + b * y1 + c * y2;
        }
        return p;
    }

    static float[] junta(float[] a, float[] b) {
        float[] p = new float[a.length + b.length];
        System.arraycopy(a, 0, p, 0, a.length);
        System.arraycopy(b, 0, p, a.length, b.length);
        return p;
    }

    /** Algarismo n (0-9) com a cor já escolhida, centrado em (x, y), com altura h. */
    static void algarismo(Gfx g, int n, float x, float y, float h) {
        float lw = h * 0.15f;
        for (float[] p : TRACOS[n])
            for (int i = 0; i + 3 < p.length; i += 2)
                g.line(x + (p[i] - 0.3f) * h, y + (p[i + 1] - 0.5f) * h, x + (p[i + 2] - 0.3f) * h, y + (p[i + 3] - 0.5f) * h, lw);
    }

    /** Costas de uma carta (azul, com estrela), retângulo x, y, w, h. */
    static void costas(Gfx g, float x, float y, float w, float h) {
        g.color(0xFF2F6FD6);
        g.fillRoundRect(x, y, w, h, w * 0.12f);
        g.color(0xFF4D96FF);
        g.fillRoundRect(x + w * 0.07f, y + w * 0.07f, w * 0.86f, h - w * 0.14f, w * 0.08f);
        g.color(0x33FFFFFF);
        for (int i = 0; i < 3; i++)
            for (int j = 0; j < 4; j++) g.fillCircle(x + w * (0.25f + 0.25f * i), y + h * (0.16f + 0.23f * j), w * 0.05f);
        g.color(0xFFFFD23F);
        estrela(g, x + w / 2, y + h / 2, Math.min(w, h) * 0.24f, 0);
    }

    static final int[] FUNDOS = {0xFFFFE0E9, 0xFFFFF4C2, 0xFFD7F5E6, 0xFFE4DCFF, 0xFFD6EEFF, 0xFFFFE3CC};

    /** Imagem do quebra-cabeças em (0, 0, w, h): céu, sol, relva e o animal grande ao meio. */
    static void cena(Gfx g, int animal, int fundo, float w, float h, float tempo) {
        degrade(g, 0, 0, w, h * 0.72f, 0xFFBFE6FF, fundo);
        g.color(0xFF8BD17C);
        g.fillRect(0, h * 0.72f, w, h * 0.28f);
        g.color(0xFF6CC05A);
        g.fillOval(w * 0.2f, h * 0.75f, w * 0.35f, h * 0.06f);
        sol(g, w * 0.86f, h * 0.17f, h * 0.09f, tempo);
        nuvem(g, w * 0.16f, h * 0.16f, h * 0.08f);
        int[] flor = {0xFFFF5A5F, 0xFFFFD23F, 0xFFF15BB5, 0xFFFFFFFF};
        for (int i = 0; i < 6; i++) {
            float fx = w * (0.08f + i * 0.17f), fy = h * (0.84f + 0.07f * (i % 2));
            g.color(flor[i % 4]);
            for (int k = 0; k < 5; k++) g.fillCircle(fx + (float) Math.cos(k * 1.2566f) * h * 0.018f, fy + (float) Math.sin(k * 1.2566f) * h * 0.018f, h * 0.016f);
            g.color(0xFFFFB300);
            g.fillCircle(fx, fy, h * 0.012f);
        }
        animal(g, animal, w * 0.5f, h * 0.5f, h * 0.27f, tempo, false);
    }

    /** Gfx que pinta tudo de uma só cor (sombras e contornos): ignora as cores e só guarda a transparência. */
    static final class Silhueta implements Gfx {
        Gfx g;
        int cor;

        Silhueta(Gfx g, int cor) { this.g = g; this.cor = cor; }

        public void color(int argb) {
            float a = ((argb >>> 24) / 255f) * ((cor >>> 24) / 255f);
            g.color(alpha(cor, a));
        }
        public void fillRect(float x, float y, float w, float h) { g.fillRect(x, y, w, h); }
        public void fillRoundRect(float x, float y, float w, float h, float r) { g.fillRoundRect(x, y, w, h, r); }
        public void strokeRect(float x, float y, float w, float h, float width) { g.strokeRect(x, y, w, h, width); }
        public void strokeRoundRect(float x, float y, float w, float h, float r, float width) { g.strokeRoundRect(x, y, w, h, r, width); }
        public void fillCircle(float cx, float cy, float r) { g.fillCircle(cx, cy, r); }
        public void strokeCircle(float cx, float cy, float r, float width) { g.strokeCircle(cx, cy, r, width); }
        public void fillOval(float cx, float cy, float rx, float ry) { g.fillOval(cx, cy, rx, ry); }
        public void strokeOval(float cx, float cy, float rx, float ry, float width) { g.strokeOval(cx, cy, rx, ry, width); }
        public void line(float x1, float y1, float x2, float y2, float width) { g.line(x1, y1, x2, y2, width); }
        public void fillPoly(float[] pts, int n) { g.fillPoly(pts, n); }
        public void save() { g.save(); }
        public void restore() { g.restore(); }
        public void translate(float x, float y) { g.translate(x, y); }
        public void rotate(float rad) { g.rotate(rad); }
        public void scale(float s) { g.scale(s); }
        public void clip(float x, float y, float w, float h) { g.clip(x, y, w, h); }
        public void image(String key, int w, int h, PixelSource src, float dx, float dy, float dw, float dh) { }
    }
}
