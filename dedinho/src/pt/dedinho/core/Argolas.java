package pt.dedinho.core;

import pt.setorzero.core.Gfx;

/**
 * Torre de argolas: as argolas estão espalhadas no chão e a criança enfia-as no pau, da maior para a mais
 * pequena. Argola fora de ordem: "oh-oh" e volta para o chão. Com todas no pau, a torre ganha uma cabeça com cara,
 * abana e canta. Níveis (cada um mais difícil): 3, 4, 5, 6, 7 e 8 argolas com as cores do arco-íris por ordem; 8 com
 * as cores baralhadas (a cor já não diz o tamanho); e 9 todas da mesma cor.
 */
final class Argolas extends Atividade {
    static final int MAX_NIVEL = 7, MAXA = 9, DEDOS = 10;
    static final int[] N = {3, 4, 5, 6, 7, 8, 8, 9};
    static final int BARALHADAS = 6, MESMA_COR = 7;
    static final int[] CORES = {0xFFFF5A5F, 0xFFFF9F1C, 0xFFFFD23F, 0xFF7CB342, 0xFF3BCEAC, 0xFF00BBF9, 0xFF4D96FF,
        0xFF9B5DE5, 0xFFF15BB5};
    static final float VIVO = 3f;

    int nivel, n, erros, postas;
    float vivo, cai;
    /** Argola i: i = 0 é a maior. lugar = sítio no chão; ordem = posição no pau (-1 = no chão). */
    final int[] lugar = new int[MAXA], ordem = new int[MAXA], cor = new int[MAXA];
    final float[] x = new float[MAXA], y = new float[MAXA], treme = new float[MAXA], esc = new float[MAXA];
    private final int[] dedo = new int[DEDOS];
    private final float[] ox = new float[DEDOS], oy = new float[DEDOS], andou = new float[DEDOS];

    Argolas(Dedinho d) {
        super(d);
        for (int i = 0; i < DEDOS; i++) dedo[i] = -1;
    }

    @Override String chave() { return "argolas"; }

    @Override int maxNivel() { return MAX_NIVEL; }

    @Override void entrar() {
        nivel = nivel("argolas", MAX_NIVEL);
        ronda();
    }

    void ronda() {
        n = N[nivel];
        erros = 0;
        postas = 0;
        vivo = 0;
        cai = 0;
        for (int i = 0; i < DEDOS; i++) dedo[i] = -1;
        int sitios = chaoCols() * chaoRows();
        int[] l = baralhar(sitios), c = baralhar(n);
        int mesma = CORES[d.rnd.nextInt(CORES.length)];
        for (int i = 0; i < n; i++) {
            lugar[i] = l[i];
            ordem[i] = -1;
            treme[i] = 0;
            cor[i] = nivel >= MESMA_COR ? mesma : nivel >= BARALHADAS ? CORES[c[i]] : CORES[i];
            x[i] = chaoX(i);
            y[i] = -largura(i);
            esc[i] = escChao();
        }
    }

    int[] baralhar(int k) {
        int[] a = new int[k];
        for (int i = 0; i < k; i++) a[i] = i;
        for (int i = k - 1; i > 0; i--) {
            int j = d.rnd.nextInt(i + 1), t = a[i];
            a[i] = a[j];
            a[j] = t;
        }
        return a;
    }

    // ---------------------------------------------------------------- medidas

    boolean deitado() { return d.w >= d.h; }

    /** Altura de uma argola (encolhe para a torre de 9 caber). */
    float hr() {
        float b = d.h * (deitado() ? 0.88f : 0.56f), topo = d.h * (deitado() ? 0.1f : 0.12f);
        return Math.min(deitado() ? d.h * 0.075f : d.h * 0.048f, (b - topo) / (Math.max(n, 6) + 1.6f));
    }

    float maior() { return deitado() ? Math.min(d.w * 0.22f, d.h * 0.42f) : d.w * 0.4f; }

    /** Largura da argola i (a maior é a 0; a mais pequena é sempre bem maior do que o pau). */
    float largura(int i) { return maior() * (n == 1 ? 1 : 1 - 0.55f * i / (n - 1)); }

    float pauX() { return d.w * (deitado() ? 0.28f : 0.5f); }

    float baseY() { return d.h * (deitado() ? 0.88f : 0.56f); }

    float pauTopo() { return baseY() - hr() * (Math.max(n, 6) + 0.9f) - hr() * 0.4f; }

    float pilhaY(int k) { return baseY() - hr() * 0.4f - (k + 0.5f) * hr(); }

    /** Sítios no chão: 2 colunas até 6 argolas, 3 colunas com mais; 3 filas. */
    int chaoCols() { return n <= 6 ? 2 : 3; }

    int chaoRows() { return 3; }

    float chaoX(int i) {
        int c = lugar[i] % chaoCols();
        if (chaoCols() == 2) return deitado() ? d.w * (c == 0 ? 0.62f : 0.86f) : d.w * (c == 0 ? 0.27f : 0.73f);
        return deitado() ? d.w * (0.55f + 0.17f * c) : d.w * (0.18f + 0.32f * c);
    }

    /** Escala das argolas no chão, para as maiores não se tocarem (as do pau e a agarrada ficam inteiras). */
    float escChao() {
        float passo = chaoCols() == 2 ? d.w * (deitado() ? 0.24f : 0.46f) : d.w * (deitado() ? 0.17f : 0.32f);
        return Math.min(1, passo * 0.92f / maior());
    }

    float chaoY(int i) {
        int l = lugar[i] / chaoCols();
        return deitado() ? d.h * (0.32f + 0.25f * l) : d.h * (0.67f + 0.12f * l);
    }

    float alvoX(int i) { return ordem[i] >= 0 ? pauX() : chaoX(i); }

    float alvoY(int i) { return ordem[i] >= 0 ? pilhaY(ordem[i]) : chaoY(i); }

    boolean agarrada(int i) {
        for (int k = 0; k < DEDOS; k++) if (dedo[k] == i) return true;
        return false;
    }

    /** A próxima argola a pôr: a maior que ainda está no chão. */
    int proxima() {
        for (int i = 0; i < n; i++) if (ordem[i] < 0) return i;
        return -1;
    }

    // ---------------------------------------------------------------- toques

    @Override void down(int id, float px, float py) {
        if (vivo > 0 || id < 0 || id >= DEDOS) { d.brilho(px, py); return; }
        int melhor = -1;
        float dm = Float.MAX_VALUE;
        for (int i = 0; i < n; i++) {
            if (ordem[i] >= 0 || agarrada(i)) continue;
            float dx = Math.abs(px - x[i]), dy = Math.abs(py - y[i]);
            if (dx < largura(i) * esc[i] / 2 + hr() * 0.3f && dy < hr() * 1.1f && dx + dy < dm) { dm = dx + dy; melhor = i; }
        }
        if (melhor < 0) { d.brilho(px, py); return; }
        dedo[id] = melhor;
        ox[id] = x[melhor] - px;
        oy[id] = y[melhor] - py;
        andou[id] = 0;
        d.tocar(Som.TOQUE, 0.5f, 0.8f + melhor * 0.12f);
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
        boolean noPau = Math.abs(x[i] - pauX()) < Math.max(largura(i) * 0.45f, hr() * 1.5f)
            && y[i] > pauTopo() - hr() * 2.5f && y[i] < baseY();
        if (noPau && i == proxima()) {
            ordem[i] = postas++;
            d.tocar(Som.CLIQUE, 0.8f, 0.9f);
            d.tocarDepois(Som.NOTA + Math.min(7, ordem[i] + 1), 0.7f, 1, 0.08f);
            d.fx.burst(d.rnd, pauX(), pilhaY(ordem[i]), cor[i], 10, 40 * d.u, 2.2f * d.u, Particulas.ESTRELA);
            if (postas == n) acabar();
        } else if (noPau) {
            erros++;
            treme[i] = 0.6f;
            d.tocar(Som.OPS, 0.7f, 1);
        } else if (andou[id] < 2 * d.u) {
            treme[i] = 0.4f;
            d.tocar(Som.NOTA + Math.min(7, i + 1), 0.5f, 1);
        }
    }

    void acabar() {
        vivo = VIVO;
        cai = 0;
        d.festa();
        for (int k = 0; k < n; k++) d.tocarDepois(Som.NOTA + Math.min(7, k + 1), 0.6f, 1, 0.5f + 0.15f * k);
        nivel = ajustar(nivel, MAX_NIVEL, erros, n);
        guardarNivel("argolas", nivel);
        d.premio(12, VIVO - 0.3f);
    }

    @Override void update(float dt) {
        float ec = escChao();
        for (int i = 0; i < n; i++) {
            treme[i] = Math.max(0, treme[i] - dt);
            esc[i] += ((agarrada(i) || ordem[i] >= 0 ? 1 : ec) - esc[i]) * Math.min(1, dt * 10);
            if (agarrada(i)) continue;
            float f = Math.min(1, dt * (ordem[i] >= 0 ? 12 : 8));
            x[i] += (alvoX(i) - x[i]) * f;
            y[i] += (alvoY(i) - y[i]) * f;
        }
        if (vivo > 0) {
            cai = Math.min(1, cai + dt * 3);
            vivo -= dt;
            if (vivo <= 0) ronda();
        }
    }

    // ---------------------------------------------------------------- desenho

    static void argola(Gfx g, float cx, float cy, float w, float h, int cor) {
        g.color(0x22000000);
        g.fillRoundRect(cx - w / 2, cy - h / 2 + h * 0.12f, w, h, h / 2);
        g.color(Arte.mix(cor, 0xFF000000, 0.15f));
        g.fillRoundRect(cx - w / 2, cy - h / 2, w, h, h / 2);
        g.color(cor);
        g.fillRoundRect(cx - w / 2, cy - h / 2, w, h * 0.8f, h * 0.4f);
        g.color(Arte.mix(cor, 0xFFFFFFFF, 0.4f));
        g.fillRoundRect(cx - w * 0.35f, cy - h * 0.32f, w * 0.3f, h * 0.16f, h * 0.08f);
    }

    @Override void render(Gfx g) {
        float w = d.w, h = d.h, u = d.u, hr = hr();
        Arte.degrade(g, 0, 0, w, h, 0xFFFFF8E1, 0xFFFFE0B2);
        g.color(0xFFC5E1A5);
        g.fillRect(0, deitado() ? h * 0.2f : h * 0.6f, w, h);
        g.color(0x22FFFFFF);
        for (int k = 0; k < 4; k++) g.fillCircle(w * (0.15f + 0.25f * k), h * 0.1f, 4 * u + k * u);
        // abanar a torre pronta
        float giro = vivo > 0 ? (float) Math.sin(vivo * 9) * 0.06f * Math.min(1, vivo) : 0;
        float px = pauX(), by = baseY();
        g.save();
        g.translate(px, by);
        g.rotate(giro);
        g.translate(-px, -by);
        // base e pau
        g.color(0xFF8D6E63);
        g.fillRoundRect(px - maior() * 0.62f, by - hr * 0.4f, maior() * 1.24f, hr * 0.7f, hr * 0.3f);
        g.color(0xFFA1887F);
        g.fillRoundRect(px - maior() * 0.62f, by - hr * 0.4f, maior() * 1.24f, hr * 0.35f, hr * 0.3f);
        float pt = pauTopo();
        g.color(0xFFD7B98E);
        g.fillRoundRect(px - hr * 0.22f, pt, hr * 0.44f, by - pt, hr * 0.22f);
        g.color(0xFFE8D2AE);
        g.fillRoundRect(px - hr * 0.12f, pt + hr * 0.2f, hr * 0.1f, by - pt - hr * 0.4f, hr * 0.05f);
        // argolas no pau
        for (int k = 0; k < n; k++)
            for (int i = 0; i < n; i++)
                if (ordem[i] == k) argola(g, x[i], y[i], largura(i), hr, cor[i]);
        // cabeça da torre pronta
        if (vivo > 0) {
            float topo = pilhaY(n - 1) - hr * 0.5f, r = hr * 1.1f;
            float cy = topo - r * 0.85f - (1 - cai) * h * 0.3f;
            g.color(0xFFFFCC80);
            g.fillCircle(px, cy, r);
            g.color(0xFFFFB74D);
            g.fillCircle(px, cy - r * 0.9f, r * 0.25f);
            Arte.olhos(g, px, cy - r * 0.1f, r * 0.7f, r * 0.17f, d.tempo, 0);
            g.color(0xFF5D4037);
            g.fillOval(px, cy + r * 0.42f, r * 0.2f, r * 0.16f + r * 0.08f * (float) Math.abs(Math.sin(d.tempo * 8)));
            g.color(0x55FF8A80);
            g.fillCircle(px - r * 0.6f, cy + r * 0.3f, r * 0.18f);
            g.fillCircle(px + r * 0.6f, cy + r * 0.3f, r * 0.18f);
        }
        g.restore();
        // argolas no chão (as agarradas por cima)
        for (int pass = 0; pass < 2; pass++)
            for (int i = 0; i < n; i++) {
                if (ordem[i] >= 0 || agarrada(i) != (pass == 1)) continue;
                float sx = treme[i] > 0 ? (float) Math.sin(treme[i] * 40) * treme[i] * hr * 0.4f : 0;
                float e = esc[i] * (pass == 1 ? 1.06f : 1);
                argola(g, x[i] + sx, y[i], largura(i) * e, hr * e, cor[i]);
            }
    }

    @Override float[] dica() {
        int i = proxima();
        if (vivo > 0 || i < 0 || agarrada(i)) return null;
        float f = suave(((d.tempo * 0.45f) % 1 - 0.15f) / 0.6f);
        float tx = pauX(), ty = pauTopo() - hr();
        return new float[]{chaoX(i) + (tx - chaoX(i)) * f, chaoY(i) + (ty - chaoY(i)) * f, 1};
    }
}
