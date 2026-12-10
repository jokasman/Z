package pt.dedinho.core;

import pt.setorzero.core.Gfx;

/**
 * Dar de comer: chega um animal com fome e pensa na comida que quer (balão de pensamento). A criança arrasta essa
 * comida da mesa até à boca: o animal come (nham, nham, nham), fica contente e vai-se embora; chega outro. Comida
 * errada: o animal abana a cabeça, "oh-oh", e a comida volta para a mesa. Quatro animais por ronda; níveis com
 * 2, 3 e 4 comidas na mesa.
 */
final class Comer extends Atividade {
    static final int MAX_NIVEL = 2, MAXK = 4, ANIMAIS_RONDA = 4, DEDOS = 10;
    static final int ENTRA = 0, ESPERA = 1, COME = 2, SAI = 3;
    static final float T_ENTRA = 0.9f, T_COME = 2.2f, T_SAI = 0.8f;

    int nivel, k, erros, comidos, animal, estado;
    float t, abana, festa;
    final int[] comida = new int[MAXK], casa = new int[MAXK];
    final float[] x = new float[MAXK], y = new float[MAXK], treme = new float[MAXK];
    /** Animais da ronda (sem repetir). */
    final int[] fila = new int[ANIMAIS_RONDA];
    int comendo = -1;
    private final int[] dedo = new int[DEDOS];
    private final float[] ox = new float[DEDOS], oy = new float[DEDOS], andou = new float[DEDOS];

    Comer(Dedinho d) {
        super(d);
        for (int i = 0; i < DEDOS; i++) dedo[i] = -1;
    }

    @Override void entrar() {
        nivel = nivel("comer", MAX_NIVEL);
        ronda();
    }

    void ronda() {
        k = 2 + nivel;
        erros = 0;
        comidos = 0;
        festa = 0;
        int[] a = baralhar(Arte.ANIMAIS);
        for (int i = 0; i < ANIMAIS_RONDA; i++) fila[i] = a[i];
        chegar();
    }

    /** Chega o animal seguinte e a mesa enche-se: a comida dele e outras diferentes, por ordem ao acaso. */
    void chegar() {
        animal = fila[comidos];
        estado = ENTRA;
        t = 0;
        abana = 0;
        comendo = -1;
        for (int i = 0; i < DEDOS; i++) dedo[i] = -1;
        int[] outras = baralhar(Objetos.COMIDAS);
        int[] lugares = baralhar(k);
        comida[0] = animal;
        for (int i = 1, j = 0; i < k; j++) if (outras[j] != animal) comida[i++] = outras[j];
        for (int i = 0; i < k; i++) {
            casa[i] = lugares[i];
            treme[i] = 0;
            x[i] = casaX(i);
            y[i] = d.h + r() * 2;
        }
    }

    int[] baralhar(int n) {
        int[] a = new int[n];
        for (int i = 0; i < n; i++) a[i] = i;
        for (int i = n - 1; i > 0; i--) {
            int j = d.rnd.nextInt(i + 1), tt = a[i];
            a[i] = a[j];
            a[j] = tt;
        }
        return a;
    }

    boolean deitado() { return d.w >= d.h; }

    /** Tamanho do animal (raio da cabeça). */
    float s() { return deitado() ? Math.min(d.h * 0.17f, d.w * 0.13f) : Math.min(d.w * 0.23f, d.h * 0.12f); }

    float ax() {
        float base = deitado() ? d.w * 0.32f : d.w * 0.36f;
        if (estado == ENTRA) return base - (1 - suave(t / T_ENTRA)) * (base + s() * 2);
        if (estado == SAI) return base + suave(t / T_SAI) * (d.w - base + s() * 2);
        return base + (abana > 0 ? (float) Math.sin(abana * 35) * abana * s() * 0.25f : 0);
    }

    float ay() {
        float base = d.h * 0.42f;
        float pulo = estado == ENTRA || estado == SAI ? (float) Math.abs(Math.sin(t * 9)) * s() * 0.15f : 0;
        return base - pulo;
    }

    float bocaX() { return ax(); }

    float bocaY() { return ay() + s() * 0.45f; }

    /** Balão de pensamento: centro e raio. */
    float pensaX() { return deitado() ? d.w * 0.32f + s() * 2.2f : d.w * 0.36f + s() * 1.75f; }

    float pensaY() { return d.h * 0.42f - s() * 1.15f; }

    float pensaR() { return s() * 0.75f; }

    float r() { return Math.min(10 * d.u, d.w * 0.7f / k * 0.32f); }

    float casaX(int i) { return d.w * 0.15f + d.w * 0.7f * (casa[i] + 0.5f) / k; }

    float casaY() { return d.h * 0.83f; }

    boolean agarrada(int i) {
        for (int j = 0; j < DEDOS; j++) if (dedo[j] == i) return true;
        return false;
    }

    @Override void down(int id, float px, float py) {
        if (id < 0 || id >= DEDOS || festa > 0) { d.brilho(px, py); return; }
        if (estado == ESPERA) {
            int melhor = -1;
            float dm = Float.MAX_VALUE;
            for (int i = 0; i < k; i++) {
                if (agarrada(i)) continue;
                float dd = Dedinho.dist(px, py, x[i], y[i]);
                if (dd < r() * 1.6f && dd < dm) { dm = dd; melhor = i; }
            }
            if (melhor >= 0) {
                dedo[id] = melhor;
                ox[id] = x[melhor] - px;
                oy[id] = y[melhor] - py;
                andou[id] = 0;
                d.tocar(Som.TOQUE, 0.5f, 0.9f + melhor * 0.1f);
                return;
            }
        }
        if (estado != SAI && Dedinho.dist(px, py, ax(), ay()) < s() * 1.3f) {
            d.tocar(Arte.voz(animal), 0.7f, 1);
            d.fx.burst(d.rnd, ax(), ay() - s(), 0xFFFF6F91, 3, 25 * d.u, 2.4f * d.u, Particulas.CORACAO);
            return;
        }
        d.brilho(px, py);
    }

    @Override void move(int id, float px, float py) {
        if (id < 0 || id >= DEDOS || dedo[id] < 0) return;
        int i = dedo[id];
        float nx = px + ox[id], ny = py + oy[id];
        andou[id] += Dedinho.dist(nx, ny, x[i], y[i]);
        x[i] = nx;
        y[i] = ny;
    }

    @Override void up(int id) {
        if (id < 0 || id >= DEDOS || dedo[id] < 0) return;
        int i = dedo[id];
        dedo[id] = -1;
        if (estado != ESPERA) return;
        if (Dedinho.dist(x[i], y[i], bocaX(), bocaY()) < s() * 1.3f) {
            if (comida[i] == animal) comer(i);
            else {
                erros++;
                abana = 0.7f;
                treme[i] = 0.5f;
                d.tocar(Som.OPS, 0.7f, 1);
            }
        } else if (andou[id] < 2 * d.u) {
            treme[i] = 0.4f;
            d.tocar(Som.NOTA + (comida[i] % 8), 0.5f, 1);
        }
    }

    void comer(int i) {
        comendo = i;
        estado = COME;
        t = 0;
        for (int j = 0; j < DEDOS; j++) dedo[j] = -1;
        for (int j = 0; j < 3; j++) d.tocarDepois(Som.NHAM, 0.8f, 0.95f + 0.1f * j, 0.25f + 0.38f * j);
        d.tocarDepois(Arte.voz(animal), 0.8f, 1.1f, 1.5f);
        d.tocar(Som.CERTO, 0.6f, 1);
        d.premio(2);
    }

    @Override void update(float dt) {
        t += dt;
        abana = Math.max(0, abana - dt);
        for (int i = 0; i < k; i++) {
            treme[i] = Math.max(0, treme[i] - dt);
            if (agarrada(i) || i == comendo) continue;
            float f = Math.min(1, dt * 9);
            x[i] += (casaX(i) - x[i]) * f;
            y[i] += (casaY() - y[i]) * f;
        }
        if (comendo >= 0) {
            float f = Math.min(1, dt * 12);
            x[comendo] += (bocaX() - x[comendo]) * f;
            y[comendo] += (bocaY() - y[comendo]) * f;
        }
        switch (estado) {
            case ENTRA:
                if (t >= T_ENTRA) { estado = ESPERA; t = 0; d.tocar(Arte.voz(animal), 0.7f, 1); }
                break;
            case COME:
                if ((int) ((t - dt) / 0.38f) != (int) (t / 0.38f) && t < 1.3f)
                    d.fx.burst(d.rnd, bocaX(), bocaY(), 0xFFFF6F91, 2, 25 * d.u, 2.2f * d.u, Particulas.CORACAO);
                if (t >= T_COME) {
                    comidos++;
                    if (comidos == ANIMAIS_RONDA) acabar();
                    estado = SAI;
                    t = 0;
                    comendo = -1;
                }
                break;
            case SAI:
                if (t >= T_SAI && festa <= 0) chegar();
                break;
            default:
        }
        if (festa > 0) {
            festa -= dt;
            if (festa <= 0) ronda();
        }
    }

    void acabar() {
        festa = 2.8f;
        d.festa();
        nivel = ajustar(nivel, MAX_NIVEL, erros, ANIMAIS_RONDA);
        guardarNivel("comer", nivel);
        d.premio(8, 2.2f);
    }

    @Override void render(Gfx g) {
        float w = d.w, h = d.h, u = d.u, s = s();
        Arte.degrade(g, 0, 0, w, h, 0xFFBDE7FF, 0xFFE8F8FF);
        Arte.sol(g, w - 9 * u, 9 * u, 5 * u, d.tempo);
        g.color(0xFF9BDB7E);
        g.fillOval(w * 0.2f, h * 0.68f, w * 0.5f, h * 0.15f);
        g.fillOval(w * 0.85f, h * 0.7f, w * 0.4f, h * 0.15f);
        g.color(0xFF7CCB63);
        g.fillRect(0, h * 0.68f, w, h * 0.32f);
        // mesa com toalha aos quadrados
        float my = casaY() - r() * 1.5f, mh = h - my;
        g.color(0xFFFFFFFF);
        g.fillRoundRect(w * 0.08f, my, w * 0.84f, mh + 4 * u, 3 * u);
        g.color(0x55FF5A5F);
        float q = Math.max(2 * u, mh / 4);
        for (float qx = w * 0.08f; qx < w * 0.92f; qx += q * 2) g.fillRect(qx, my, Math.min(q, w * 0.92f - qx), mh);
        for (float qy = my; qy < h; qy += q * 2) g.fillRect(w * 0.08f, qy, w * 0.84f, Math.min(q, h - qy));
        // animal
        boolean boca = estado == COME && t < 1.2f ? ((int) (t / 0.19f)) % 2 == 0 : perto();
        float ax = ax(), ay = ay();
        g.color(0x33000000);
        g.fillOval(ax, ay + s * 1.05f, s * 0.9f, s * 0.15f);
        Arte.animal(g, animal, ax, ay, s, d.tempo, boca);
        if (estado == COME && t > 1.2f) {
            g.color(Arte.alpha(0xFFFF6F91, Math.min(1, (t - 1.2f) * 3)));
            Arte.coracao(g, ax + s * 1.05f, ay - s * 0.9f, s * 0.3f);
        }
        // balão de pensamento com a comida que o animal quer
        if (estado == ESPERA || (estado == ENTRA && t > T_ENTRA * 0.6f)) {
            float a = estado == ENTRA ? (t - T_ENTRA * 0.6f) / (T_ENTRA * 0.4f) : 1;
            float px = pensaX(), py = pensaY(), pr = pensaR() * (0.6f + 0.4f * a) * (1 + 0.04f * (float) Math.sin(d.tempo * 3));
            g.color(Arte.alpha(0xFFFFFFFF, a));
            g.fillCircle(ax + s * 0.95f, ay - s * 0.55f, s * 0.1f);
            g.fillCircle(ax + s * 1.2f, ay - s * 0.8f, s * 0.15f);
            g.color(Arte.alpha(0xFF000000, 0.13f * a));
            g.fillCircle(px, py + pr * 0.06f, pr);
            g.color(Arte.alpha(0xFFFFFFFF, a));
            g.fillCircle(px, py, pr);
            g.fillCircle(px - pr * 0.6f, py + pr * 0.5f, pr * 0.45f);
            g.fillCircle(px + pr * 0.65f, py - pr * 0.45f, pr * 0.4f);
            if (a > 0.5f) Objetos.comida(g, animal, px, py, pr * 0.55f, d.tempo);
        }
        // comidas: as agarradas por cima
        for (int pass = 0; pass < 2; pass++)
            for (int i = 0; i < k; i++) {
                boolean ag = agarrada(i);
                if ((pass == 1) != ag) continue;
                float esc = ag ? 1.15f : 1;
                if (i == comendo) {
                    esc = Math.max(0, 1 - t * 2.2f);
                    if (esc <= 0) continue;
                }
                if (y[i] > h + r() * 1.5f) continue;
                float sx = treme[i] > 0 ? (float) Math.sin(treme[i] * 40) * treme[i] * r() * 0.3f : 0;
                if (!ag && i != comendo) {
                    g.color(0x22000000);
                    g.fillOval(x[i], y[i] + r() * 0.75f, r() * 0.8f, r() * 0.15f);
                }
                Objetos.comida(g, comida[i], x[i] + sx, y[i], r() * esc, d.tempo);
            }
    }

    /** Há comida agarrada perto da boca: o animal abre a boca. */
    boolean perto() {
        if (estado != ESPERA) return false;
        for (int i = 0; i < k; i++)
            if (agarrada(i) && Dedinho.dist(x[i], y[i], bocaX(), bocaY()) < s() * 2) return true;
        return false;
    }

    int certa() {
        for (int i = 0; i < k; i++) if (comida[i] == animal) return i;
        return -1;
    }

    @Override float[] dica() {
        int i = certa();
        if (estado != ESPERA || festa > 0 || i < 0 || agarrada(i)) return null;
        float f = suave(((d.tempo * 0.45f) % 1 - 0.15f) / 0.6f);
        return new float[]{casaX(i) + (bocaX() - casaX(i)) * f, casaY() + (bocaY() - casaY()) * f, 1};
    }
}
