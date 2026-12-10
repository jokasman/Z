package pt.dedinho.core;

import pt.setorzero.core.Gfx;

/** Esconde-esconde: cada arbusto guarda um animal; um toque fá-lo espreitar e fazer o seu som. */
final class Animais extends Atividade {
    static final int MAX = 4;
    final int[] tipo = new int[MAX];
    final float[] p = new float[MAX], v = new float[MAX], alvo = new float[MAX];
    final float[] visivel = new float[MAX], abana = new float[MAX], fala = new float[MAX], salto = new float[MAX];
    int falas;

    Animais(Dedinho d) { super(d); }

    int quantos() { return d.w >= d.h * 1.25f ? 4 : 3; }

    @Override void entrar() {
        for (int i = 0; i < MAX; i++) {
            p[i] = 0; v[i] = 0; alvo[i] = 0; visivel[i] = 0; abana[i] = 0; fala[i] = 0; salto[i] = 0;
            tipo[i] = -1;
        }
        for (int i = 0; i < MAX; i++) tipo[i] = escolher(-1);
    }

    /** Um animal que não esteja já noutro arbusto (nem o que acabou de sair deste). */
    int escolher(int antes) {
        for (int t = 0; t < 20; t++) {
            int k = d.rnd.nextInt(Arte.ANIMAIS);
            boolean usado = k == antes;
            for (int i = 0; i < MAX; i++) if (tipo[i] == k) usado = true;
            if (!usado) return k;
        }
        return (Math.max(antes, 0) + 1) % Arte.ANIMAIS;
    }

    float bx(int i) { return d.w * (i + 0.5f) / quantos(); }

    float by() { return d.h * 0.74f; }

    float tam() { return Math.min(d.w / quantos() * 0.4f, d.h * 0.2f); }

    float cabeca() { return tam() * 0.62f; }

    float ay(int i) {
        float s = tam(), escondido = by() + s * 0.3f, fora = by() - s * 0.85f - cabeca() * 0.8f;
        return escondido + (fora - escondido) * p[i] - (float) Math.sin(salto[i] * Math.PI) * s * 0.35f;
    }

    @Override void down(int id, float x, float y) {
        float s = tam();
        for (int i = 0; i < quantos(); i++) {
            boolean noArbusto = Math.abs(x - bx(i)) < s * 1.25f && y > by() - s * 1.1f && y < by() + s * 1.0f;
            boolean noAnimal = p[i] > 0.3f && Dedinho.dist(x, y, bx(i), ay(i)) < cabeca() * 1.4f;
            if (noArbusto || noAnimal) {
                chamar(i);
                return;
            }
        }
        d.brilho(x, y);
    }

    void chamar(int i) {
        float atraso;
        if (alvo[i] == 0) {
            alvo[i] = 1;
            abana[i] = 0.45f;
            d.tocar(Som.FOLHAS, 0.6f, 1);
            atraso = 0.25f;
            d.fx.burst(d.rnd, bx(i), by() - tam() * 0.5f, 0xFF66BB6A, 8, 35 * d.u, 2 * d.u, Particulas.CONFETE);
            d.premio(1.5f);
        } else {
            salto[i] = 1;
            atraso = 0;
        }
        visivel[i] = 3.2f;
        fala[i] = atraso + 0.75f;
        falas++;
        d.tocarDepois(Arte.voz(tipo[i]), 0.9f, 1, atraso);
        d.fx.burst(d.rnd, bx(i) + tam() * 0.9f, by() - tam() * 1.6f, 0xFFFF6F91, 3, 15 * d.u, 2.6f * d.u, Particulas.CORACAO);
        d.fx.burst(d.rnd, bx(i) - tam() * 0.9f, by() - tam() * 1.6f, 0xFFFF6F91, 3, 15 * d.u, 2.6f * d.u, Particulas.CORACAO);
    }

    @Override void update(float dt) {
        for (int i = 0; i < MAX; i++) {
            v[i] += ((alvo[i] - p[i]) * 120 - v[i] * 11) * dt;
            p[i] += v[i] * dt;
            if (alvo[i] == 0 && p[i] < 0) { p[i] = 0; v[i] = 0; }
            abana[i] = Math.max(0, abana[i] - dt);
            fala[i] = Math.max(0, fala[i] - dt);
            salto[i] = Math.max(0, salto[i] - dt * 2.5f);
            if (visivel[i] > 0) {
                visivel[i] -= dt;
                if (visivel[i] <= 0) alvo[i] = 0;
            } else if (alvo[i] == 0 && p[i] < 0.02f && Math.abs(v[i]) < 0.05f && fala[i] == 0) {
                int antes = tipo[i];
                if (antes >= 0 && d.rnd.nextInt(4) == 0) {
                    tipo[i] = -1;
                    tipo[i] = escolher(antes);
                }
            }
        }
    }

    @Override void render(Gfx g) {
        float w = d.w, h = d.h, u = d.u, s = tam(), chao = by() - s * 0.2f;
        Arte.degrade(g, 0, 0, w, chao, 0xFF8ED1FC, 0xFFE3F6FF);
        Arte.sol(g, w - 12 * u, 13 * u, 7 * u, d.tempo);
        for (int i = 0; i < 2; i++) {
            float x = ((d.tempo * (3 + i * 2) * u + i * w * 0.5f) % (w + 30 * u)) - 15 * u;
            Arte.nuvem(g, x, (14 + i * 10) * u, (6 + i) * u);
        }
        g.color(0xFFA5D6A7);
        g.fillOval(w * 0.2f, chao + 2 * u, w * 0.4f, h * 0.18f);
        g.fillOval(w * 0.75f, chao + 2 * u, w * 0.45f, h * 0.15f);
        Arte.degrade(g, 0, chao, w, h - chao, 0xFF7CC96B, 0xFF5DAE4F);
        int[] flor = {0xFFFFFFFF, 0xFFFFD23F, 0xFFF15BB5};
        for (int i = 0; i < 9; i++) {
            float fx = w * ((i * 0.37f + 0.05f) % 1), fy = chao + (h - chao) * (0.55f + 0.35f * ((i * 0.61f) % 1));
            g.color(flor[i % 3]);
            for (int k = 0; k < 5; k++) g.fillCircle(fx + (float) Math.cos(k * 1.2566f) * u, fy + (float) Math.sin(k * 1.2566f) * u, u * 0.8f);
            g.color(0xFFFFB300);
            g.fillCircle(fx, fy, u * 0.6f);
        }
        for (int i = 0; i < quantos(); i++) {
            float x = bx(i);
            if (p[i] > 0.01f && tipo[i] >= 0) {
                g.save();
                g.clip(x - s * 2, 0, s * 4, by() + s * 0.5f);
                boolean boca = fala[i] > 0 && fala[i] < 0.7f;
                Arte.animal(g, tipo[i], x, ay(i), cabeca(), d.tempo, boca);
                g.restore();
            }
            float mexe = abana[i] > 0 ? (float) Math.sin(abana[i] * 50) * abana[i] * s * 0.15f : 0;
            Arte.arbusto(g, x + mexe, by(), s);
        }
    }

    @Override float[] dica() {
        int n = quantos(), k = (int) (d.tempo / 2.4f) % n;
        for (int j = 0; j < n; j++) {
            int i = (k + j) % n;
            if (alvo[i] == 0) return new float[]{bx(i), by() - tam() * 0.1f};
        }
        return new float[]{bx(k), ay(k)};
    }
}
