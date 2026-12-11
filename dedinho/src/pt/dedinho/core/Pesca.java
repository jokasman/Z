package pt.dedinho.core;

import pt.setorzero.core.Gfx;

/**
 * Jogo da pesca: os peixes andam à roda no lago e abrem e fecham a boca. Um toque num peixe faz descer o anzol;
 * quando o peixe abre a boca, fica preso, sobe e vai para o balde. Com o lago vazio há festa e chegam peixes novos.
 * Brincadeira livre: não há erros (o anzol espera que a boca abra).
 */
final class Pesca extends Atividade {
    static final int N = 6;
    static final int LIVRE = 0, DESCE = 1, SOBE = 2, BALDE = 3;
    static final int[] CORES = {0xFFFF7043, 0xFFFFCA28, 0xFF42A5F5, 0xFFAB47BC, 0xFF66BB6A, 0xFFEC407A};
    static final float T_SOBE = 0.8f, T_BALDE = 0.7f, T_NOVOS = 2.5f;

    final boolean[] nada = new boolean[N];
    final float[] a0 = new float[N], anel = new float[N], fase = new float[N], abana = new float[N];
    final int[] cor = new int[N];
    int estado, alvo = -1, apanhados, noBalde;
    float t, ax, ay, novos;

    Pesca(Dedinho d) { super(d); }

    @Override void entrar() {
        apanhados = 0;
        noBalde = 0;
        encher();
    }

    void encher() {
        for (int i = 0; i < N; i++) {
            nada[i] = true;
            anel[i] = i % 2 == 0 ? 0.72f : 0.4f;
            a0[i] = (float) (i / 2) * 2.094f + (i % 2) * 1.0f + d.rnd.nextFloat() * 0.4f;
            fase[i] = d.rnd.nextFloat() * 6.28f;
            cor[i] = CORES[i];
            abana[i] = 0;
        }
        estado = LIVRE;
        alvo = -1;
        novos = 0;
        ax = pontaX();
        ay = pontaY() + d.h * 0.15f;
    }

    // ---------------------------------------------------------------- medidas

    boolean deitado() { return d.w >= d.h; }

    float lagoX() { return d.w * (deitado() ? 0.42f : 0.5f); }

    float lagoY() { return d.h * (deitado() ? 0.58f : 0.55f); }

    float lagoRx() { return d.w * (deitado() ? 0.36f : 0.45f); }

    float lagoRy() { return d.h * (deitado() ? 0.32f : 0.24f); }

    float tam() { return Math.min(lagoRx(), lagoRy()) * 0.2f; }

    float pontaX() { return d.w * (deitado() ? 0.88f : 0.84f); }

    float pontaY() { return d.h * (deitado() ? 0.1f : 0.08f); }

    float baldeX() { return d.w * (deitado() ? 0.89f : 0.82f); }

    float baldeY() { return d.h * (deitado() ? 0.78f : 0.9f); }

    float angulo(int i) { return a0[i] + d.tempo * (i % 2 == 0 ? 0.3f : -0.42f); }

    float px(int i) { return lagoX() + (float) Math.cos(angulo(i)) * lagoRx() * anel[i]; }

    float py(int i) { return lagoY() + (float) Math.sin(angulo(i)) * lagoRy() * anel[i] + (float) Math.sin(d.tempo * 2 + i) * tam() * 0.08f; }

    /** O peixe vai para a direita? (depende do sentido em que anda). */
    boolean direita(int i) { return (i % 2 == 0 ? -1 : 1) * Math.sin(angulo(i)) < 0; }

    boolean bocaAberta(int i) { return Math.sin(d.tempo * 1.7f + fase[i]) > -0.1f; }

    float bocaX(int i) { return px(i) + (direita(i) ? 1 : -1) * tam() * 0.85f; }

    float bocaY(int i) { return py(i) - tam() * 0.05f; }

    // ---------------------------------------------------------------- toques

    @Override void down(int id, float x, float y) {
        int melhor = -1;
        float dm = tam() * 1.8f;
        for (int i = 0; i < N; i++) {
            if (!nada[i] || i == alvo) continue;
            float dd = Dedinho.dist(x, y, px(i), py(i));
            if (dd < dm) { dm = dd; melhor = i; }
        }
        if (melhor >= 0 && estado == LIVRE) {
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
        float ex = (x - lagoX()) / lagoRx(), ey = (y - lagoY()) / lagoRy();
        if (ex * ex + ey * ey < 1) {
            d.tocar(Som.SPLASH, 0.5f, 1.1f + d.rnd.nextFloat() * 0.3f);
            d.fx.anel(d.rnd, x, y, 6 * d.u, 0xFFFFFFFF);
            d.fx.burst(d.rnd, x, y, 0xFFB3E5FC, 6, 25 * d.u, 1.6f * d.u, Particulas.BOLA);
            return;
        }
        d.brilho(x, y);
    }

    @Override void update(float dt) {
        t += dt;
        for (int i = 0; i < N; i++) abana[i] = Math.max(0, abana[i] - dt);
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
                if (Dedinho.dist(ax, ay, bocaX(alvo), bocaY(alvo)) < tam() * 0.3f && bocaAberta(alvo)) {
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
                if (t >= T_BALDE) {
                    estado = LIVRE;
                    apanhados++;
                    noBalde++;
                    d.tocar(Som.POP, 0.7f, 1.2f);
                    d.tocarDepois(Som.NOTA + Math.min(7, noBalde), 0.6f, 1, 0.1f);
                    d.fx.burst(d.rnd, baldeX(), baldeY() - tam(), 0, 10, 35 * d.u, 2.2f * d.u, Particulas.ESTRELA);
                    d.premio(1);
                    alvo = -1;
                    boolean vazio = true;
                    for (int i = 0; i < N; i++) if (nada[i]) vazio = false;
                    if (vazio) {
                        novos = T_NOVOS;
                        d.festa();
                        d.premio(4, 2.2f);
                    }
                }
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
                for (int i = 0; i < N; i++) d.fx.anel(d.rnd, px(i), py(i), tam(), 0xFFFFFFFF);
            }
        }
    }

    // ---------------------------------------------------------------- desenho

    /** Peixe de lado: s = tamanho, dir = 1 para a direita. */
    static void peixe(Gfx g, float x, float y, float s, int cor, boolean dir, boolean boca, float tempo) {
        float k = dir ? 1 : -1;
        float cauda = (float) Math.sin(tempo * 9) * s * 0.12f;
        g.color(Arte.mix(cor, 0xFF000000, 0.15f));
        Arte.tri(g, x - k * s * 0.6f, y, x - k * s * 1.15f, y - s * 0.45f + cauda, x - k * s * 1.15f, y + s * 0.45f + cauda);
        Arte.tri(g, x - k * s * 0.1f, y - s * 0.45f, x + k * s * 0.3f, y - s * 0.45f, x - k * s * 0.05f, y - s * 0.75f);
        g.color(cor);
        g.fillOval(x, y, s * 0.85f, s * 0.55f);
        g.color(Arte.mix(cor, 0xFFFFFFFF, 0.35f));
        g.fillOval(x - k * s * 0.05f, y + s * 0.22f, s * 0.55f, s * 0.2f);
        g.color(Arte.mix(cor, 0xFF000000, 0.12f));
        g.line(x - k * s * 0.2f, y - s * 0.35f, x - k * s * 0.2f, y + s * 0.35f, s * 0.08f);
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
        // peixes
        for (int i = 0; i < N; i++) {
            if (!nada[i]) continue;
            float sh = abana[i] > 0 ? (float) Math.sin(abana[i] * 40) * abana[i] * s * 0.3f : 0;
            peixe(g, px(i) + sh, py(i), s, cor[i], direita(i), bocaAberta(i), d.tempo + i);
        }
        // balde com os peixes apanhados
        float bx = baldeX(), by = baldeY(), bs = s * 1.6f;
        for (int k = 0; k < Math.min(noBalde, 6); k++) {
            float kx = bx + ((k % 3) - 1) * bs * 0.35f, ky = by - bs * 0.62f - (k / 3) * bs * 0.18f;
            g.save();
            g.translate(kx, ky);
            g.rotate(-1.2f + (k % 3) * 0.25f);
            peixe(g, 0, 0, s * 0.55f, CORES[k % CORES.length], true, false, 0);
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
        // cana e fio
        float tx = pontaX(), ty = pontaY();
        g.color(0xFF8D6E63);
        g.line(w + u, ty + h * 0.25f, tx, ty, u * 1.4f);
        g.color(0xFFFF7043);
        g.fillCircle(w - u * 2, ty + h * 0.23f, u * 1.6f);
        g.color(0xCCFFFFFF);
        g.line(tx, ty, ax, ay, u * 0.35f);
        if (estado == SOBE || estado == BALDE) {
            g.save();
            g.translate(ax, ay + s * 0.9f);
            g.rotate(-1.57f + (float) Math.sin(d.tempo * 14) * 0.25f);
            peixe(g, 0, 0, s, cor[alvo], true, true, d.tempo);
            g.restore();
        }
        // anzol
        g.color(0xFF90A4AE);
        g.line(ax, ay - u, ax, ay + u * 1.6f, u * 0.6f);
        g.strokeCircle(ax - u * 0.8f, ay + u * 1.6f, u * 0.8f, u * 0.5f);
        g.color(0xFFFF5252);
        g.fillCircle(ax, ay - u * 2.5f, u * 1.3f);
    }

    @Override float[] dica() {
        if (estado != LIVRE || novos > 0) return null;
        int melhor = -1;
        for (int i = 0; i < N; i++) if (nada[i] && (melhor < 0 || bocaAberta(i))) { melhor = i; if (bocaAberta(i)) break; }
        return melhor < 0 ? null : new float[]{px(melhor), py(melhor)};
    }
}
