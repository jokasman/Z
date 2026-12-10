package pt.dedinho.core;

import pt.setorzero.core.Gfx;

/**
 * Xilofone de 8 lâminas coloridas (pentatónica: qualquer sequência soa bem). Arrastar o dedo faz escalas.
 * Modo canção: uma lâmina acende-se a mostrar a nota seguinte de uma canção infantil; quem lhe tocar faz a canção
 * andar (as outras lâminas continuam a tocar, sem "errado"). No fim da canção há festa e, pouco depois, outra.
 */
final class Xilofone extends Atividade {
    static final int N = 8, DEDOS = 10;
    /** Canções (índices das lâminas: 0=dó 1=ré 2=mi 3=sol 4=lá 5=dó 6=ré 7=mi). */
    static final int[][] CANCOES = {
        {2, 1, 0, 1, 2, 2, 2, 1, 1, 1, 2, 3, 3, 2, 1, 0, 1, 2, 2, 2, 2, 1, 1, 2, 1, 0},
        {2, 1, 0, 2, 1, 0, 0, 0, 0, 0, 1, 1, 1, 1, 2, 1, 0},
        {3, 2, 3, 3, 2, 3, 3, 2, 4, 3, 3, 2},
        {3, 5, 5, 5, 6, 7, 7, 7, 6, 5, 6, 7, 5},
    };
    static final float PAUSA = 3f;
    int cancao, nota;
    float pausa, brilha;
    static final int[] CORES = {0xFFFF5A5F, 0xFFFF9F1C, 0xFFFFD23F, 0xFF3BCEAC, 0xFF00BBF9, 0xFF4D96FF, 0xFF9B5DE5, 0xFFF15BB5};
    final float[] bate = new float[N];
    private final int[] barra = new int[DEDOS];
    final int[] tocadas = new int[N];

    Xilofone(Dedinho d) {
        super(d);
        for (int i = 0; i < DEDOS; i++) barra[i] = -1;
    }

    @Override void entrar() {
        for (int i = 0; i < DEDOS; i++) barra[i] = -1;
        for (int i = 0; i < N; i++) bate[i] = 0;
        nota = 0;
        pausa = 0;
    }

    /** Lâmina que está acesa (a nota seguinte da canção); -1 entre canções. */
    int acesa() { return pausa > 0 ? -1 : CANCOES[cancao][nota]; }

    float x0() { return d.w * 0.1f; }

    float passo() { return d.w * 0.8f / N; }

    float cy() { return d.h * 0.58f; }

    float altura(int i) { return d.h * (0.72f - 0.04f * i); }

    float centro(int i) { return x0() + passo() * (i + 0.5f); }

    /** Lâmina debaixo do dedo (toda a coluna conta, para ser fácil); -1 = nenhuma. */
    int lamina(float x, float y) {
        if (y < d.h * 0.12f || x < x0() - passo() * 0.3f || x > x0() + passo() * (N + 0.3f)) return -1;
        return Math.max(0, Math.min(N - 1, (int) ((x - x0()) / passo())));
    }

    void tocar(int i) {
        bate[i] = 1;
        tocadas[i]++;
        d.tocar(Som.NOTA + i, 0.9f, 1);
        float topo = cy() - altura(i) / 2;
        if (i == acesa()) {
            brilha = 1;
            d.premio(0.15f);
            if (++nota == CANCOES[cancao].length) {
                nota = 0;
                cancao = (cancao + 1) % CANCOES.length;
                pausa = PAUSA;
                d.festa();
                d.premio(10, 2.2f);
            }
        }
        d.fx.add(centro(i), topo, (d.rnd.nextFloat() - 0.5f) * 30 * d.u, -25 * d.u, 1.3f, 4 * d.u, CORES[i], Particulas.NOTA, d.rnd);
        d.fx.burst(d.rnd, centro(i), topo, 0xFFFFFFFF, 3, 25 * d.u, 1.5f * d.u, Particulas.ESTRELA);
    }

    @Override void down(int id, float x, float y) {
        int i = lamina(x, y);
        if (id >= 0 && id < DEDOS) barra[id] = i;
        if (i < 0) d.brilho(x, y);
        else tocar(i);
    }

    @Override void move(int id, float x, float y) {
        if (id < 0 || id >= DEDOS) return;
        int i = lamina(x, y);
        if (i != barra[id]) {
            barra[id] = i;
            if (i >= 0) tocar(i);
        }
    }

    @Override void up(int id) { if (id >= 0 && id < DEDOS) barra[id] = -1; }

    @Override void update(float dt) {
        for (int i = 0; i < N; i++) bate[i] = Math.max(0, bate[i] - dt * 3);
        brilha = Math.max(0, brilha - dt * 4);
        if (pausa > 0) pausa -= dt;
    }

    @Override void render(Gfx g) {
        float w = d.w, h = d.h, u = d.u;
        Arte.degrade(g, 0, 0, w, h, 0xFFFFE9C7, 0xFFFFD1DC);
        g.color(0x22FFFFFF);
        for (int i = 0; i < 6; i++) g.fillCircle(w * (0.1f + 0.17f * i), h * (0.18f + 0.08f * (i % 2)), 6 * u + i * u);
        float p = passo(), bw = p * 0.78f, cy = cy();
        float trilho = d.h * 0.1f;
        g.color(0xFF8D6E63);
        g.fillRoundRect(x0() - u, cy - trilho - u * 1.5f, p * N + 2 * u, u * 3, u * 1.5f);
        g.fillRoundRect(x0() - u, cy + trilho - u * 1.5f, p * N + 2 * u, u * 3, u * 1.5f);
        for (int i = 0; i < N; i++) {
            float bh = altura(i), x = centro(i);
            float salto = (float) Math.sin(bate[i] * Math.PI) * 2 * u;
            if (i == acesa()) salto -= (float) Math.abs(Math.sin(d.tempo * 4)) * 1.5f * u;
            float top = cy - bh / 2 + salto;
            g.color(0x33000000);
            g.fillRoundRect(x - bw / 2, top + u, bw, bh, bw * 0.3f);
            if (i == acesa()) {
                float pulsa = 0.5f + 0.5f * (float) Math.sin(d.tempo * 6);
                g.color(Arte.alpha(0xFFFFF59D, 0.55f + 0.35f * pulsa));
                g.fillRoundRect(x - bw / 2 - 3 * u, top - 3 * u, bw + 6 * u, bh + 6 * u, bw * 0.45f);
                g.color(0xFFFFD23F);
                Arte.estrela(g, x, top - 6 * u - pulsa * u, 3.2f * u, d.tempo);
            }
            if (bate[i] > 0) {
                g.color(Arte.alpha(CORES[i], 0.35f * bate[i]));
                g.fillRoundRect(x - bw / 2 - 2 * u, top - 2 * u, bw + 4 * u, bh + 4 * u, bw * 0.4f);
            }
            g.color(Arte.mix(CORES[i], 0xFFFFFFFF, bate[i] * 0.45f));
            g.fillRoundRect(x - bw / 2, top, bw, bh, bw * 0.3f);
            g.color(0x55FFFFFF);
            g.fillRoundRect(x - bw * 0.32f, top + bw * 0.15f, bw * 0.16f, bh - bw * 0.3f, bw * 0.08f);
            g.color(0xFFBCAAA4);
            g.fillCircle(x, cy - trilho + salto, bw * 0.06f);
            g.fillCircle(x, cy + trilho + salto, bw * 0.06f);
            float fy = top + bw * 0.42f;
            Arte.olhos(g, x, fy, bw * 0.17f, bw * 0.06f, d.tempo, i * 0.4f);
            if (bate[i] > 0.3f) g.fillOval(x, fy + bw * 0.22f, bw * 0.1f, bw * 0.1f);
            else Arte.sorriso(g, x, fy + bw * 0.15f, bw * 0.12f, bw * 0.04f);
        }
    }

    @Override float[] dica() {
        int i = acesa();
        if (i < 0) i = (int) (d.tempo / 1.6f) % N;
        return new float[]{centro(i), cy()};
    }
}
