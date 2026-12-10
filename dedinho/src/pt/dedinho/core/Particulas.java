package pt.dedinho.core;

import java.util.Random;

import pt.setorzero.core.Gfx;

/** Estrelinhas, confetes, corações, notas e anéis que saltam a cada toque. Número máximo fixo. */
final class Particulas {
    static final int MAX = 600;
    static final int BOLA = 0, ESTRELA = 1, CORACAO = 2, NOTA = 3, CONFETE = 4, ANEL = 5;

    final float[] x = new float[MAX], y = new float[MAX], vx = new float[MAX], vy = new float[MAX];
    final float[] vida = new float[MAX], max = new float[MAX], tam = new float[MAX], rot = new float[MAX], vr = new float[MAX];
    final int[] cor = new int[MAX], tipo = new int[MAX];
    int n;
    private int proxima;

    void add(float px, float py, float pvx, float pvy, float v, float t, int c, int k, Random r) {
        int i;
        if (n < MAX) i = n++;
        else { i = proxima; proxima = (proxima + 1) % MAX; }
        x[i] = px; y[i] = py; vx[i] = pvx; vy[i] = pvy;
        vida[i] = v; max[i] = v; tam[i] = t; cor[i] = c; tipo[i] = k;
        rot[i] = r.nextFloat() * 6.28f;
        vr[i] = (r.nextFloat() - 0.5f) * 8;
    }

    /** Explosão em todas as direções. vel e t em píxeis. */
    void burst(Random r, float px, float py, int c, int quantos, float vel, float t, int k) {
        for (int j = 0; j < quantos; j++) {
            float a = r.nextFloat() * 6.283f, s = vel * (0.4f + r.nextFloat() * 0.8f);
            int cc = c == 0 ? Arte.VIVAS[r.nextInt(Arte.VIVAS.length)] : c;
            add(px, py, (float) Math.cos(a) * s, (float) Math.sin(a) * s - vel * 0.3f,
                0.7f + r.nextFloat() * 0.6f, t * (0.7f + r.nextFloat() * 0.6f), cc, k, r);
        }
    }

    void anel(Random r, float px, float py, float raio, int c) { add(px, py, 0, 0, 0.45f, raio, c, ANEL, r); }

    void update(float dt, float u) {
        for (int i = 0; i < n; i++) {
            vida[i] -= dt;
            if (vida[i] <= 0) {
                n--;
                copiar(n, i);
                i--;
                continue;
            }
            x[i] += vx[i] * dt;
            y[i] += vy[i] * dt;
            rot[i] += vr[i] * dt;
            switch (tipo[i]) {
                case CONFETE: case BOLA:
                    vy[i] += 60 * u * dt;
                    vx[i] *= 1 - 1.5f * dt;
                    break;
                case NOTA: case CORACAO:
                    vy[i] -= 10 * u * dt;
                    vx[i] *= 1 - 2 * dt;
                    break;
                default:
                    vx[i] *= 1 - 2.5f * dt;
                    vy[i] *= 1 - 2.5f * dt;
            }
        }
        if (proxima >= n) proxima = 0;
    }

    private void copiar(int de, int para) {
        x[para] = x[de]; y[para] = y[de]; vx[para] = vx[de]; vy[para] = vy[de];
        vida[para] = vida[de]; max[para] = max[de]; tam[para] = tam[de]; rot[para] = rot[de]; vr[para] = vr[de];
        cor[para] = cor[de]; tipo[para] = tipo[de];
    }

    void render(Gfx g) {
        for (int i = 0; i < n; i++) {
            float f = vida[i] / max[i];
            int a = (int) (255 * Math.min(1, f * 2.5f));
            int c = (a << 24) | (cor[i] & 0xFFFFFF);
            switch (tipo[i]) {
                case ESTRELA: g.color(c); Arte.estrela(g, x[i], y[i], tam[i], rot[i]); break;
                case CORACAO: g.color(c); Arte.coracao(g, x[i], y[i], tam[i]); break;
                case NOTA: g.color(c); Arte.nota(g, x[i], y[i], tam[i]); break;
                case CONFETE:
                    g.color(c);
                    g.save();
                    g.translate(x[i], y[i]);
                    g.rotate(rot[i]);
                    g.fillRect(-tam[i] * 0.5f, -tam[i] * 0.25f, tam[i], tam[i] * 0.5f);
                    g.restore();
                    break;
                case ANEL:
                    g.color(((int) (200 * f) << 24) | (cor[i] & 0xFFFFFF));
                    g.strokeCircle(x[i], y[i], tam[i] * (1.6f - f), tam[i] * 0.18f * f + 1);
                    break;
                default: g.color(c); g.fillCircle(x[i], y[i], tam[i] * (0.5f + f * 0.5f));
            }
        }
    }
}
