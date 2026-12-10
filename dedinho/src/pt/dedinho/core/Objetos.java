package pt.dedinho.core;

import pt.setorzero.core.Gfx;

/** Desenhos das comidas (jogo Dar de comer) e dos objetos dos autocolantes. Todos centrados em (x, y), tamanho s. */
final class Objetos {
    /** Comida preferida de cada animal: o índice é o do animal (Arte.GATO ... Arte.URSO). */
    static final int PEIXE = 0, OSSO = 1, MILHO = 2, MOSCA = 3, MACA = 4, ERVA = 5,
        QUEIJO = 6, BANANA = 7, CARNE = 8, PAO = 9, CENOURA = 10, MEL = 11, COMIDAS = 12;

    /** Objetos dos autocolantes (depois dos 12 animais). */
    static final int BALAO = 0, ESTRELA = 1, SOL = 2, ARCO_IRIS = 3, FLOR = 4, CORACAO = 5,
        CARRO = 6, BARCO = 7, FOGUETAO = 8, LUA = 9, GELADO = 10, BOLO = 11, COISAS = 12;

    private static final float[] P = new float[16];

    private Objetos() { }

    static void comida(Gfx g, int tipo, float x, float y, float s, float tempo) {
        switch (tipo) {
            case PEIXE:
                g.color(0xFF29B6F6);
                Arte.tri(g, x + s * 0.5f, y, x + s * 1.0f, y - s * 0.45f, x + s * 1.0f, y + s * 0.45f);
                Arte.tri(g, x - s * 0.1f, y - s * 0.35f, x + s * 0.25f, y - s * 0.35f, x + s * 0.05f, y - s * 0.62f);
                g.color(0xFF4FC3F7);
                g.fillOval(x - s * 0.1f, y, s * 0.72f, s * 0.45f);
                g.color(0xFF81D4FA);
                g.fillOval(x - s * 0.1f, y + s * 0.15f, s * 0.5f, s * 0.2f);
                g.color(0xFFFFFFFF);
                g.fillCircle(x - s * 0.45f, y - s * 0.08f, s * 0.13f);
                g.color(0xFF263238);
                g.fillCircle(x - s * 0.47f, y - s * 0.08f, s * 0.07f);
                break;
            case OSSO:
                for (int k = 0; k < 2; k++) {
                    float o = k == 0 ? s * 0.06f : 0;
                    g.color(k == 0 ? 0xFFBCAAA4 : 0xFFFFF8E1);
                    g.fillRect(x - s * 0.6f, y - s * 0.15f - o, s * 1.2f, s * 0.3f + 2 * o);
                    for (int a = -1; a <= 1; a += 2)
                        for (int b = -1; b <= 1; b += 2) g.fillCircle(x + a * s * 0.65f, y + b * s * 0.17f, s * 0.22f + o);
                }
                break;
            case MILHO:
                g.color(0xFF66BB6A);
                Arte.tri(g, x - s * 0.1f, y + s * 0.9f, x - s * 0.55f, y - s * 0.2f, x + s * 0.05f, y + s * 0.3f);
                Arte.tri(g, x + s * 0.1f, y + s * 0.9f, x + s * 0.55f, y - s * 0.2f, x - s * 0.05f, y + s * 0.3f);
                g.color(0xFFFFCA28);
                g.fillOval(x, y - s * 0.1f, s * 0.35f, s * 0.8f);
                g.color(0xFFFFB300);
                for (int r = 0; r < 6; r++)
                    for (int c = -1; c <= 1; c++) g.fillCircle(x + c * s * 0.15f, y - s * 0.65f + r * s * 0.22f, s * 0.055f);
                break;
            case MOSCA:
                g.color(0xAAB3E5FC);
                g.fillOval(x - s * 0.38f, y - s * 0.4f, s * 0.3f, s * 0.45f);
                g.fillOval(x + s * 0.38f, y - s * 0.4f, s * 0.3f, s * 0.45f);
                g.color(0xFF455A64);
                g.fillOval(x, y + s * 0.05f, s * 0.45f, s * 0.4f);
                g.color(0xFF607D8B);
                g.fillRect(x - s * 0.4f, y + s * 0.05f, s * 0.8f, s * 0.08f);
                g.color(0xFFFFFFFF);
                g.fillCircle(x - s * 0.17f, y - s * 0.15f, s * 0.15f);
                g.fillCircle(x + s * 0.17f, y - s * 0.15f, s * 0.15f);
                g.color(0xFF263238);
                g.fillCircle(x - s * 0.15f, y - s * 0.13f, s * 0.07f);
                g.fillCircle(x + s * 0.19f, y - s * 0.13f, s * 0.07f);
                break;
            case MACA:
                g.color(0xFF795548);
                g.line(x, y - s * 0.45f, x + s * 0.1f, y - s * 0.85f, s * 0.1f);
                g.color(0xFF66BB6A);
                g.fillOval(x + s * 0.3f, y - s * 0.75f, s * 0.25f, s * 0.12f);
                g.color(0xFFE53935);
                g.fillCircle(x - s * 0.28f, y, s * 0.55f);
                g.fillCircle(x + s * 0.28f, y, s * 0.55f);
                g.fillCircle(x, y + s * 0.15f, s * 0.58f);
                g.color(0x66FFFFFF);
                g.fillOval(x - s * 0.4f, y - s * 0.2f, s * 0.12f, s * 0.22f);
                break;
            case ERVA: {
                int[] verdes = {0xFF388E3C, 0xFF66BB6A, 0xFF43A047, 0xFF81C784};
                for (int i = 0; i < 7; i++) {
                    float bx = x - s * 0.7f + i * s * 0.23f, alto = s * (0.9f + 0.4f * ((i * 37) % 5) / 5f);
                    g.color(verdes[i % 4]);
                    Arte.tri(g, bx - s * 0.16f, y + s * 0.6f, bx + s * 0.16f, y + s * 0.6f, bx + s * 0.08f * (i % 2 == 0 ? 1 : -1), y + s * 0.6f - alto);
                }
                g.color(0xFFFFFFFF);
                g.fillCircle(x + s * 0.3f, y - s * 0.15f, s * 0.12f);
                g.color(0xFFFFD23F);
                g.fillCircle(x + s * 0.3f, y - s * 0.15f, s * 0.06f);
                break;
            }
            case QUEIJO:
                P[0] = x - s * 0.85f; P[1] = y + s * 0.5f;
                P[2] = x + s * 0.85f; P[3] = y + s * 0.5f;
                P[4] = x + s * 0.85f; P[5] = y - s * 0.15f;
                P[6] = x - s * 0.85f; P[7] = y - s * 0.05f;
                g.color(0xFFFFCA28);
                g.fillPoly(P, 4);
                P[0] = x - s * 0.85f; P[1] = y - s * 0.05f;
                P[2] = x + s * 0.85f; P[3] = y - s * 0.15f;
                P[4] = x + s * 0.55f; P[5] = y - s * 0.55f;
                g.color(0xFFFFE082);
                g.fillPoly(P, 3);
                g.color(0xFFF9A825);
                g.fillCircle(x - s * 0.4f, y + s * 0.2f, s * 0.13f);
                g.fillCircle(x + s * 0.2f, y + s * 0.28f, s * 0.09f);
                g.fillCircle(x + s * 0.5f, y + s * 0.05f, s * 0.11f);
                break;
            case BANANA: {
                float px = 0, py = 0;
                for (int i = 0; i <= 12; i++) {
                    float a = 0.55f + 2.04f * i / 12;
                    float nx = x + (float) Math.cos(a) * s * 0.95f, ny = y - s * 0.65f + (float) Math.sin(a) * s * 0.95f;
                    float esp = s * (0.12f + 0.24f * (float) Math.sin(Math.PI * i / 12));
                    if (i > 0) {
                        g.color(0xFFFFD54F);
                        g.line(px, py, nx, ny, esp * 2);
                    }
                    px = nx;
                    py = ny;
                }
                g.color(0xFF6D4C41);
                g.fillCircle(x + (float) Math.cos(0.55f) * s * 0.95f, y - s * 0.65f + (float) Math.sin(0.55f) * s * 0.95f, s * 0.1f);
                g.fillCircle(x + (float) Math.cos(2.59f) * s * 0.95f, y - s * 0.65f + (float) Math.sin(2.59f) * s * 0.95f, s * 0.08f);
                break;
            }
            case CARNE:
                g.color(0xFFFFF8E1);
                g.line(x, y, x + s * 0.6f, y + s * 0.55f, s * 0.2f);
                g.fillCircle(x + s * 0.62f, y + s * 0.72f, s * 0.13f);
                g.fillCircle(x + s * 0.78f, y + s * 0.57f, s * 0.13f);
                g.save();
                g.translate(x - s * 0.15f, y - s * 0.15f);
                g.rotate(0.75f);
                g.color(0xFFA0522D);
                g.fillOval(0, 0, s * 0.62f, s * 0.45f);
                g.color(0xFFC97A45);
                g.fillOval(-s * 0.1f, -s * 0.12f, s * 0.35f, s * 0.2f);
                g.restore();
                break;
            case PAO:
                g.color(0xFFC68642);
                g.fillRoundRect(x - s * 0.85f, y - s * 0.3f, s * 1.7f, s * 0.75f, s * 0.35f);
                g.color(0xFFE0A96D);
                g.fillOval(x, y - s * 0.25f, s * 0.82f, s * 0.35f);
                g.color(0xFFA9692F);
                for (int i = -1; i <= 1; i++) g.line(x + i * s * 0.4f - s * 0.1f, y - s * 0.4f, x + i * s * 0.4f + s * 0.1f, y - s * 0.1f, s * 0.07f);
                break;
            case CENOURA:
                g.color(0xFF66BB6A);
                g.fillOval(x - s * 0.15f, y - s * 0.75f, s * 0.12f, s * 0.3f);
                g.fillOval(x + s * 0.15f, y - s * 0.75f, s * 0.12f, s * 0.3f);
                g.fillOval(x, y - s * 0.85f, s * 0.12f, s * 0.35f);
                g.color(0xFFFF8F00);
                Arte.tri(g, x - s * 0.33f, y - s * 0.45f, x + s * 0.33f, y - s * 0.45f, x, y + s * 0.95f);
                g.fillCircle(x, y - s * 0.42f, s * 0.33f);
                g.color(0xFFE65100);
                g.line(x - s * 0.18f, y - s * 0.1f, x - s * 0.02f, y - s * 0.1f, s * 0.05f);
                g.line(x + s * 0.02f, y + s * 0.25f, x + s * 0.14f, y + s * 0.25f, s * 0.05f);
                break;
            default: // mel
                g.color(0xFFD68A2E);
                g.fillOval(x, y + s * 0.18f, s * 0.68f, s * 0.6f);
                g.color(0xFFB86B1A);
                g.fillRoundRect(x - s * 0.5f, y - s * 0.55f, s * 1.0f, s * 0.25f, s * 0.08f);
                g.color(0xFFFFC107);
                g.fillOval(x, y - s * 0.3f, s * 0.45f, s * 0.12f);
                g.fillOval(x - s * 0.2f, y - s * 0.12f, s * 0.08f, s * 0.2f);
                g.fillOval(x + s * 0.15f, y - s * 0.18f, s * 0.07f, s * 0.14f);
                g.color(0xFFFFE0B2);
                g.fillOval(x, y + s * 0.25f, s * 0.35f, s * 0.22f);
                g.color(0xFFD68A2E);
                Arte.coracao(g, x, y + s * 0.22f, s * 0.12f);
        }
    }

    /** Objeto de um autocolante (balão, estrela, carro...). */
    static void coisa(Gfx g, int tipo, float x, float y, float s, float tempo) {
        switch (tipo) {
            case BALAO: Arte.balao(g, x, y - s * 0.3f, s * 0.6f, 0xFFFF5A5F, tempo, true); break;
            case ESTRELA:
                g.color(0xFFFFC107);
                Arte.estrela(g, x, y + s * 0.05f, s * 0.95f, 0);
                g.color(0xFFFFE082);
                Arte.estrela(g, x - s * 0.05f, y, s * 0.6f, 0);
                Arte.olhos(g, x, y, s * 0.2f, s * 0.08f, tempo, 2);
                Arte.sorriso(g, x, y + s * 0.18f, s * 0.15f, s * 0.05f);
                break;
            case SOL: Arte.sol(g, x, y, s * 0.55f, tempo); break;
            case ARCO_IRIS: {
                int[] cores = {0xFFFF5A5F, 0xFFFF9F1C, 0xFFFFD23F, 0xFF3BCEAC, 0xFF4D96FF, 0xFF9B5DE5};
                for (int k = 0; k < cores.length; k++) {
                    g.color(cores[k]);
                    float rr = s * (0.85f - k * 0.1f), px = x - rr, py = y + s * 0.3f;
                    for (int j = 1; j <= 14; j++) {
                        float a = (float) Math.PI * j / 14;
                        float nx = x - (float) Math.cos(a) * rr, ny = y + s * 0.3f - (float) Math.sin(a) * rr;
                        g.line(px, py, nx, ny, s * 0.11f);
                        px = nx;
                        py = ny;
                    }
                }
                Arte.nuvem(g, x - s * 0.7f, y + s * 0.35f, s * 0.25f);
                Arte.nuvem(g, x + s * 0.7f, y + s * 0.35f, s * 0.25f);
                break;
            }
            case FLOR:
                g.color(0xFF43A047);
                g.line(x, y, x, y + s * 0.95f, s * 0.1f);
                g.fillOval(x + s * 0.2f, y + s * 0.6f, s * 0.2f, s * 0.1f);
                g.color(0xFFF06292);
                for (int k = 0; k < 6; k++)
                    g.fillCircle(x + (float) Math.cos(k * 1.047f) * s * 0.38f, y - s * 0.2f + (float) Math.sin(k * 1.047f) * s * 0.38f, s * 0.26f);
                g.color(0xFFFFD23F);
                g.fillCircle(x, y - s * 0.2f, s * 0.24f);
                Arte.olhos(g, x, y - s * 0.24f, s * 0.08f, s * 0.04f, tempo, 1);
                Arte.sorriso(g, x, y - s * 0.12f, s * 0.07f, s * 0.025f);
                break;
            case CORACAO:
                g.color(0xFFFF4D6D);
                Arte.coracao(g, x, y - s * 0.05f, s * 0.85f);
                g.color(0x66FFFFFF);
                g.fillCircle(x - s * 0.45f, y - s * 0.35f, s * 0.12f);
                Arte.olhos(g, x, y - s * 0.12f, s * 0.22f, s * 0.08f, tempo, 3);
                Arte.sorriso(g, x, y + s * 0.08f, s * 0.15f, s * 0.05f);
                break;
            case CARRO:
                g.color(0xFFE53935);
                g.fillRoundRect(x - s * 0.9f, y - s * 0.15f, s * 1.8f, s * 0.5f, s * 0.2f);
                g.fillRoundRect(x - s * 0.5f, y - s * 0.55f, s * 1.0f, s * 0.5f, s * 0.2f);
                g.color(0xFFB3E5FC);
                g.fillRoundRect(x - s * 0.4f, y - s * 0.47f, s * 0.36f, s * 0.32f, s * 0.08f);
                g.fillRoundRect(x + s * 0.04f, y - s * 0.47f, s * 0.36f, s * 0.32f, s * 0.08f);
                g.color(0xFFFFEB3B);
                g.fillCircle(x + s * 0.8f, y + s * 0.02f, s * 0.08f);
                for (int k = -1; k <= 1; k += 2) {
                    g.color(0xFF263238);
                    g.fillCircle(x + k * s * 0.5f, y + s * 0.38f, s * 0.24f);
                    g.color(0xFFB0BEC5);
                    g.fillCircle(x + k * s * 0.5f, y + s * 0.38f, s * 0.1f);
                }
                break;
            case BARCO:
                g.color(0xFF795548);
                g.line(x, y + s * 0.25f, x, y - s * 0.85f, s * 0.07f);
                g.color(0xFFFFFFFF);
                Arte.tri(g, x + s * 0.06f, y - s * 0.8f, x + s * 0.06f, y + s * 0.15f, x + s * 0.7f, y + s * 0.15f);
                g.color(0xFFFFCDD2);
                Arte.tri(g, x - s * 0.06f, y - s * 0.6f, x - s * 0.06f, y + s * 0.15f, x - s * 0.5f, y + s * 0.15f);
                P[0] = x - s * 0.9f; P[1] = y + s * 0.25f;
                P[2] = x + s * 0.9f; P[3] = y + s * 0.25f;
                P[4] = x + s * 0.6f; P[5] = y + s * 0.65f;
                P[6] = x - s * 0.6f; P[7] = y + s * 0.65f;
                g.color(0xFF1E88E5);
                g.fillPoly(P, 4);
                g.color(0xFFFFFFFF);
                g.fillCircle(x - s * 0.3f, y + s * 0.43f, s * 0.07f);
                g.fillCircle(x, y + s * 0.43f, s * 0.07f);
                g.fillCircle(x + s * 0.3f, y + s * 0.43f, s * 0.07f);
                g.color(0xFF4FC3F7);
                for (int k = -1; k <= 1; k++) Arte.sorriso(g, x + k * s * 0.42f, y + s * 0.74f, s * 0.2f, s * 0.07f);
                break;
            case FOGUETAO: {
                float chama = 0.8f + 0.2f * (float) Math.sin(tempo * 20);
                g.color(0xFFFF9800);
                Arte.tri(g, x - s * 0.2f, y + s * 0.55f, x + s * 0.2f, y + s * 0.55f, x, y + s * (0.55f + 0.45f * chama));
                g.color(0xFFFFEB3B);
                Arte.tri(g, x - s * 0.1f, y + s * 0.55f, x + s * 0.1f, y + s * 0.55f, x, y + s * (0.55f + 0.25f * chama));
                g.color(0xFFE53935);
                Arte.tri(g, x - s * 0.3f, y + s * 0.15f, x - s * 0.3f, y + s * 0.6f, x - s * 0.6f, y + s * 0.6f);
                Arte.tri(g, x + s * 0.3f, y + s * 0.15f, x + s * 0.3f, y + s * 0.6f, x + s * 0.6f, y + s * 0.6f);
                g.color(0xFFF5F5F5);
                g.fillRoundRect(x - s * 0.3f, y - s * 0.45f, s * 0.6f, s * 1.05f, s * 0.2f);
                g.color(0xFFE53935);
                Arte.tri(g, x - s * 0.3f, y - s * 0.4f, x + s * 0.3f, y - s * 0.4f, x, y - s * 0.95f);
                g.color(0xFF90CAF9);
                g.fillCircle(x, y - s * 0.05f, s * 0.17f);
                g.color(0xFF1565C0);
                g.strokeCircle(x, y - s * 0.05f, s * 0.17f, s * 0.05f);
                break;
            }
            case LUA:
                g.color(0xFFFFF59D);
                g.fillCircle(x, y, s * 0.75f);
                g.color(0xFFFFE082);
                g.fillCircle(x - s * 0.3f, y + s * 0.3f, s * 0.13f);
                g.fillCircle(x + s * 0.35f, y - s * 0.35f, s * 0.1f);
                g.fillCircle(x + s * 0.4f, y + s * 0.3f, s * 0.07f);
                g.color(0xFF8D6E63);
                g.fillRoundRect(x - s * 0.33f, y - s * 0.08f, s * 0.2f, s * 0.05f, s * 0.025f);
                g.fillRoundRect(x + s * 0.13f, y - s * 0.08f, s * 0.2f, s * 0.05f, s * 0.025f);
                Arte.sorriso(g, x, y + s * 0.12f, s * 0.15f, s * 0.05f);
                g.color(0xFFFFFFFF);
                Arte.estrela(g, x + s * 0.8f, y - s * 0.7f, s * 0.15f, 0);
                break;
            case GELADO:
                g.color(0xFFD7A15E);
                Arte.tri(g, x - s * 0.38f, y, x + s * 0.38f, y, x, y + s * 0.95f);
                g.color(0xFFB07A3B);
                g.line(x - s * 0.25f, y + s * 0.1f, x + s * 0.12f, y + s * 0.6f, s * 0.04f);
                g.line(x + s * 0.25f, y + s * 0.1f, x - s * 0.12f, y + s * 0.6f, s * 0.04f);
                g.color(0xFFA5D6A7);
                g.fillCircle(x - s * 0.18f, y - s * 0.1f, s * 0.3f);
                g.color(0xFFF48FB1);
                g.fillCircle(x + s * 0.18f, y - s * 0.12f, s * 0.3f);
                g.fillCircle(x, y - s * 0.45f, s * 0.3f);
                g.color(0xFFE53935);
                g.fillCircle(x + s * 0.05f, y - s * 0.8f, s * 0.11f);
                break;
            default: { // bolo
                g.color(0xFF8D6E63);
                g.fillRoundRect(x - s * 0.75f, y - s * 0.05f, s * 1.5f, s * 0.65f, s * 0.12f);
                g.color(0xFFF8BBD0);
                g.fillRoundRect(x - s * 0.78f, y - s * 0.15f, s * 1.56f, s * 0.22f, s * 0.1f);
                for (int k = 0; k < 5; k++) g.fillCircle(x - s * 0.6f + k * s * 0.3f, y + s * 0.08f, s * 0.1f);
                g.color(0xFFFFF59D);
                g.fillRect(x - s * 0.75f, y + s * 0.28f, s * 1.5f, s * 0.08f);
                g.color(0xFF4D96FF);
                g.fillRoundRect(x - s * 0.05f, y - s * 0.55f, s * 0.1f, s * 0.4f, s * 0.03f);
                float f = 0.85f + 0.15f * (float) Math.sin(tempo * 12);
                g.color(0xFFFF9800);
                g.fillOval(x, y - s * 0.65f, s * 0.08f * f, s * 0.14f * f);
                g.color(0xFFFFEB3B);
                g.fillOval(x, y - s * 0.62f, s * 0.04f, s * 0.07f);
            }
        }
    }
}
