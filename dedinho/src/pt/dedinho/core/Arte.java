package pt.dedinho.core;

import pt.setorzero.core.Gfx;

/** Desenhos feitos com formas simples: estrelas, balões, arbustos, animais, a mão que ensina. */
final class Arte {
    static final int[] VIVAS = {0xFFFF5A5F, 0xFFFF9F1C, 0xFFFFD23F, 0xFF3BCEAC, 0xFF4D96FF, 0xFF9B5DE5, 0xFFF15BB5, 0xFF00BBF9};
    static final int GATO = 0, CAO = 1, PINTO = 2, SAPO = 3, PORCO = 4, VACA = 5, ANIMAIS = 6;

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
            default: { // vaca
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
            }
        }
    }
}
