package pt.dedinho.core;

import pt.setorzero.core.Gfx;

/**
 * Caderneta de autocolantes: os que a criança já ganhou aparecem a cores (tocar faz o animal falar e saltar);
 * os que faltam aparecem em sombra, para dar vontade de os ganhar. Com a caderneta cheia, as páginas ficam douradas.
 */
final class Caderneta extends Atividade {
    final float[] salto = new float[Premios.TOTAL], abana = new float[Premios.TOTAL];

    Caderneta(Dedinho d) { super(d); }

    int cols() { return d.w >= d.h ? 6 : 4; }

    int rows() { return (Premios.TOTAL + cols() - 1) / cols(); }

    /** A caderneta começa ao lado do botão da casa (deitado) ou por baixo dele (ao alto). */
    float x0() { return (d.w >= d.h ? 19 : 5) * d.u; }

    float y0() { return (d.w >= d.h ? 5 : 19) * d.u; }

    float celW() { return (d.w - x0() - 5 * d.u) / cols(); }

    float celH() { return (d.h - y0() - 5 * d.u) / rows(); }

    float r() { return Math.min(celW(), celH()) * 0.42f; }

    float cx(int i) { return x0() + celW() * ((i % cols()) + 0.5f); }

    float cy(int i) { return y0() + celH() * ((i / cols()) + 0.5f); }

    @Override void down(int id, float x, float y) {
        for (int i = 0; i < Premios.TOTAL; i++) {
            if (Dedinho.dist(x, y, cx(i), cy(i)) > r() * 1.15f) continue;
            if (d.premios.tem(i)) {
                salto[i] = 1;
                d.tocar(Premios.somDe(i), 0.8f, i < Arte.ANIMAIS ? 1 : 0.8f + 0.05f * (i - Arte.ANIMAIS));
                d.fx.burst(d.rnd, cx(i), cy(i), 0xFFFF6F91, 3, 25 * d.u, 2.2f * d.u, Particulas.CORACAO);
            } else {
                abana[i] = 0.5f;
                d.tocar(Som.TOQUE, 0.4f, 0.7f);
            }
            return;
        }
        d.brilho(x, y);
    }

    @Override void update(float dt) {
        for (int i = 0; i < Premios.TOTAL; i++) {
            salto[i] = Math.max(0, salto[i] - dt * 2.5f);
            abana[i] = Math.max(0, abana[i] - dt);
        }
    }

    @Override void render(Gfx g) {
        float w = d.w, h = d.h, u = d.u;
        boolean cheia = d.premios.coletados() == Premios.TOTAL;
        Arte.degrade(g, 0, 0, w, h, 0xFFB98B5E, 0xFF9C6B42);
        float px = x0() - 2 * u, py = y0() - 2 * u, pw = w - px - 3 * u, ph = h - py - 3 * u;
        g.color(0x33000000);
        g.fillRoundRect(px + u, py + u, pw, ph, 3 * u);
        g.color(cheia ? 0xFFFFF3C4 : 0xFFFFFBF0);
        g.fillRoundRect(px, py, pw, ph, 3 * u);
        if (d.w >= d.h) {
            g.color(0x22000000);
            g.fillRect(px + pw / 2 - u * 0.4f, py, u * 0.8f, ph);
        }
        if (cheia) {
            g.color(Arte.alpha(0xFFFFC107, 0.6f + 0.3f * (float) Math.sin(d.tempo * 3)));
            g.strokeRoundRect(px + u, py + u, pw - 2 * u, ph - 2 * u, 2.5f * u, 1.2f * u);
        }
        int ultimo = d.store.get("auto_ultimo", 0) - 1;
        float r = r();
        for (int i = 0; i < Premios.TOTAL; i++) {
            float x = cx(i) + (abana[i] > 0 ? (float) Math.sin(abana[i] * 40) * abana[i] * r * 0.2f : 0);
            float y = cy(i) - (float) Math.sin(salto[i] * Math.PI) * r * 0.3f;
            if (d.premios.tem(i)) {
                if (i == ultimo) {
                    g.color(Arte.alpha(0xFFFFF59D, 0.5f + 0.3f * (float) Math.sin(d.tempo * 5)));
                    g.fillCircle(x, y, r * 1.18f);
                }
                Premios.autocolante(g, i, x, y, r, d.tempo, salto[i] > 0.3f);
            } else Premios.vazio(g, i, x, y, r, d.tempo);
        }
    }

    @Override float[] dica() {
        int n = d.premios.coletados();
        if (n == 0) return null;
        int k = (int) (d.tempo / 2f) % n;
        for (int i = 0; i < Premios.TOTAL; i++) if (d.premios.tem(i) && k-- == 0) return new float[]{cx(i), cy(i)};
        return null;
    }
}
