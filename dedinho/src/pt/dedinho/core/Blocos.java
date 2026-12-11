package pt.dedinho.core;

import pt.setorzero.core.Gfx;

/**
 * Blocos de construir: ao lado está o desenho do que se vai construir (uma torre, um carro, um foguetão, um
 * robô...). A criança arrasta os blocos da mesa para a base, de baixo para cima; o sítio de cada bloco aparece
 * desenhado. Bloco no sítio errado (outra cor ou outro tamanho): "oh-oh" e volta para a mesa. Quando a construção
 * fica pronta ganha olhos e mexe-se: salta, anda ou voa. Níveis (cada um mais difícil): 2, 3, 4, 5-6, 6-7 e 7-8
 * blocos; nos dois primeiros o sítio de cada bloco já tem a cor certa, depois aparece a cinzento e é preciso olhar
 * para o desenho; nos dois últimos (6-7 e 8-9 blocos) a base não mostra os sítios: só o cartão guia.
 */
final class Blocos extends Atividade {
    static final int MAX_NIVEL = 7, MAXB = 9, DEDOS = 10, PLACA = 8, SEM_SITIOS = 6;
    static final int SALTA = 0, ANDA = 1, VOA = 2;
    static final int VERM = 0, AMAR = 1, AZUL = 2, VERDE = 3, LARANJA = 4, ROXO = 5;
    static final int[] CORES = {0xFFFF5A5F, 0xFFFFD23F, 0xFF4D96FF, 0xFF3BCEAC, 0xFFFF9F1C, 0xFF9B5DE5};
    static final float VIVO = 3.2f;
    /**
     * Modelos por nível. Cada modelo: {animação} e depois os blocos {x, camada, largura, cor}, de baixo para
     * cima (x e largura em pinos; cada bloco tem de assentar nos de baixo).
     */
    static final int[][][][] MODELOS = {
        {
            {{SALTA}, {0, 0, 2, VERM}, {0, 1, 2, AMAR}},
            {{ANDA}, {0, 0, 4, AZUL}, {1, 1, 2, VERM}},
            {{VOA}, {0, 0, 2, VERDE}, {0, 1, 2, AZUL}},
        },
        {
            {{SALTA}, {0, 0, 2, AZUL}, {0, 1, 2, AMAR}, {0, 2, 2, VERM}},
            {{ANDA}, {0, 0, 6, AMAR}, {0, 1, 2, VERM}, {3, 1, 3, AZUL}},
            {{VOA}, {0, 0, 4, VERM}, {1, 1, 2, AZUL}, {1, 2, 2, AMAR}},
            {{SALTA}, {0, 0, 4, AMAR}, {0, 1, 4, VERDE}, {1, 2, 2, VERM}},
        },
        {
            {{SALTA}, {0, 0, 1, AZUL}, {2, 0, 1, AZUL}, {0, 1, 3, VERM}, {1, 2, 1, AMAR}},
            {{ANDA}, {0, 0, 6, VERDE}, {0, 1, 2, VERM}, {3, 1, 3, AZUL}, {4, 2, 1, AMAR}},
            {{VOA}, {0, 0, 4, VERM}, {1, 1, 2, AZUL}, {1, 2, 2, AMAR}, {1, 3, 2, VERM}},
            {{SALTA}, {1, 0, 2, LARANJA}, {1, 1, 2, LARANJA}, {0, 2, 4, VERDE}, {1, 3, 2, VERDE}},
        },
        {
            {{SALTA}, {0, 0, 2, VERM}, {4, 0, 2, VERM}, {0, 1, 6, AMAR}, {0, 2, 2, AZUL}, {4, 2, 2, AZUL}},
            {{ANDA}, {0, 0, 7, AZUL}, {0, 1, 2, AMAR}, {0, 2, 2, VERM}, {3, 1, 4, VERDE}, {5, 2, 1, ROXO}},
            {{VOA}, {0, 0, 1, VERM}, {3, 0, 1, VERM}, {0, 1, 4, AZUL}, {1, 2, 2, AMAR}, {1, 3, 2, AZUL}, {1, 4, 2, VERM}},
            {{SALTA}, {0, 0, 1, AZUL}, {2, 0, 1, AZUL}, {0, 1, 3, VERM}, {0, 2, 3, VERM}, {1, 3, 1, AMAR}},
        },
        {
            {{SALTA}, {0, 0, 2, AMAR}, {4, 0, 2, AMAR}, {0, 1, 6, VERM}, {1, 2, 4, AZUL}, {2, 3, 2, VERDE}, {2, 4, 2, LARANJA}},
            {{ANDA}, {0, 0, 8, AZUL}, {0, 1, 3, VERM}, {4, 1, 2, AMAR}, {6, 1, 2, AMAR}, {0, 2, 2, VERM}, {1, 3, 1, ROXO}},
            {{VOA}, {0, 0, 1, VERM}, {3, 0, 1, VERM}, {0, 1, 4, AZUL}, {1, 2, 2, AMAR}, {1, 3, 2, AZUL}, {1, 4, 2, VERM}, {1, 5, 2, AMAR}},
        },
        {
            {{SALTA}, {0, 0, 2, AZUL}, {3, 0, 2, AZUL}, {6, 0, 2, AZUL}, {0, 1, 8, VERDE}, {0, 2, 2, VERM}, {3, 2, 2, AMAR},
                {6, 2, 2, VERM}, {3, 3, 2, ROXO}},
            {{ANDA}, {0, 0, 8, AMAR}, {0, 1, 2, AZUL}, {3, 1, 2, AZUL}, {6, 1, 2, AZUL}, {0, 2, 8, VERM}, {2, 3, 4, LARANJA},
                {3, 4, 1, ROXO}},
            {{VOA}, {0, 0, 1, ROXO}, {2, 0, 2, VERM}, {0, 1, 6, AZUL}, {2, 2, 2, AMAR}, {1, 3, 4, VERDE}, {2, 4, 2, LARANJA},
                {2, 5, 2, VERM}},
        },
        {
            {{SALTA}, {0, 0, 2, AZUL}, {3, 0, 2, AZUL}, {0, 1, 5, VERM}, {1, 2, 3, AMAR}, {0, 3, 5, VERDE}, {1, 4, 3, LARANJA},
                {2, 5, 1, ROXO}},
            {{ANDA}, {0, 0, 7, VERDE}, {0, 1, 3, AMAR}, {4, 1, 3, AZUL}, {0, 2, 2, VERM}, {5, 2, 2, AZUL}, {0, 3, 1, LARANJA}},
            {{VOA}, {1, 0, 1, VERM}, {3, 0, 1, VERM}, {0, 1, 5, AZUL}, {1, 2, 3, AMAR}, {2, 3, 1, VERDE}, {1, 4, 3, ROXO}},
        },
        {
            {{SALTA}, {0, 0, 2, VERM}, {3, 0, 2, AMAR}, {6, 0, 2, VERM}, {0, 1, 8, AZUL}, {1, 2, 3, VERDE}, {4, 2, 3, VERDE},
                {1, 3, 6, LARANJA}, {2, 4, 4, VERM}, {3, 5, 2, ROXO}},
            {{ANDA}, {0, 0, 8, VERM}, {0, 1, 2, AZUL}, {2, 1, 2, AMAR}, {4, 1, 4, VERDE}, {0, 2, 2, AZUL}, {4, 2, 4, VERDE},
                {5, 3, 2, LARANJA}, {0, 3, 1, ROXO}},
            {{VOA}, {0, 0, 1, VERM}, {2, 0, 1, ROXO}, {4, 0, 1, VERM}, {0, 1, 5, AZUL}, {1, 2, 3, AMAR}, {1, 3, 3, VERDE},
                {1, 4, 3, AMAR}, {2, 5, 1, VERM}},
        },
    };

    int nivel, erros, n, anima, modelo = -1, largura, camadas;
    /** Nível e modelo desta ronda (o nível muda no fim da construção, mas o desenho fica o mesmo até à seguinte). */
    int nivelRonda;
    int[][] md;
    float vivo;
    /** Lugares (do modelo): x, camada, largura, cor e se já têm bloco. */
    final int[] sx = new int[MAXB], sy = new int[MAXB], sw = new int[MAXB], scor = new int[MAXB];
    final boolean[] cheio = new boolean[MAXB];
    /** Blocos: largura, cor, lugar onde estão (-1 = na mesa), posição na mesa, centro e escala. */
    final int[] bw = new int[MAXB], bcor = new int[MAXB], posta = new int[MAXB], casa = new int[MAXB];
    final float[] x = new float[MAXB], y = new float[MAXB], esc = new float[MAXB], treme = new float[MAXB];
    private final int[] dedo = new int[DEDOS];
    private final float[] ox = new float[DEDOS], oy = new float[DEDOS], andou = new float[DEDOS];

    Blocos(Dedinho d) {
        super(d);
        for (int i = 0; i < DEDOS; i++) dedo[i] = -1;
    }

    @Override String chave() { return "blocos"; }

    @Override int maxNivel() { return MAX_NIVEL; }

    @Override void entrar() {
        nivel = nivel("blocos", MAX_NIVEL);
        ronda();
    }

    void ronda() {
        int[][][] lista = MODELOS[nivel];
        int m = d.rnd.nextInt(lista.length);
        if (lista.length > 1 && m == modelo) m = (m + 1 + d.rnd.nextInt(lista.length - 1)) % lista.length;
        modelo = m;
        nivelRonda = nivel;
        md = lista[m];
        anima = md[0][0];
        n = md.length - 1;
        erros = 0;
        vivo = 0;
        largura = 0;
        camadas = 0;
        for (int i = 0; i < DEDOS; i++) dedo[i] = -1;
        for (int j = 0; j < n; j++) {
            int[] b = md[j + 1];
            sx[j] = b[0];
            sy[j] = b[1];
            sw[j] = b[2];
            scor[j] = b[3];
            cheio[j] = false;
            largura = Math.max(largura, b[0] + b[2]);
            camadas = Math.max(camadas, b[1] + 1);
        }
        int[] ordem = baralhar(n);
        for (int i = 0; i < n; i++) {
            bw[i] = sw[i];
            bcor[i] = scor[i];
            posta[i] = -1;
            casa[i] = ordem[i];
            treme[i] = 0;
        }
        for (int i = 0; i < n; i++) {
            x[i] = mesaX(i);
            y[i] = d.h + c() * 2;
            esc[i] = escMesa();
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

    /** Tamanho de um pino (largura de um bloco de 1). */
    float c() { return deitado() ? Math.min(d.w * 0.46f / PLACA, d.h * 0.5f / 6) : Math.min(d.w * 0.8f / PLACA, d.h * 0.36f / 6); }

    float altura() { return c() * 0.9f; }

    float baseY() { return d.h * (deitado() ? 0.68f : 0.62f); }

    float placaX() { return (deitado() ? d.w * 0.6f : d.w * 0.5f) - PLACA * c() / 2; }

    /** Pino onde começa o modelo (fica ao centro da base). */
    int desvio() { return (PLACA - largura) / 2; }

    float lugarX(int j) { return placaX() + (desvio() + sx[j] + sw[j] / 2f) * c(); }

    float lugarY(int j) { return baseY() - (sy[j] + 0.5f) * altura(); }

    /** Ao alto, quando os blocos não cabem numa fila, a mesa tem duas (para não ficarem pequenos). */
    int filas() {
        float soma = 0;
        for (int i = 0; i < n; i++) soma += bw[i];
        float precisa = (soma + (n + 1) * 0.6f) * c();
        return precisa > d.w * 0.84f * (deitado() ? 1.25f : 1) ? 2 : 1;
    }

    int fila(int i) { return filas() == 1 || casa[i] < (n + 1) / 2 ? 0 : 1; }

    float mesaY(int i) {
        if (deitado()) return filas() == 1 ? d.h * 0.87f : d.h * (fila(i) == 0 ? 0.81f : 0.935f);
        return filas() == 1 ? d.h * 0.84f : d.h * (fila(i) == 0 ? 0.77f : 0.9f);
    }

    float escMesa() {
        float e = 1;
        for (int r = 0; r < filas(); r++) {
            float soma = 0;
            int m = 0;
            for (int i = 0; i < n; i++)
                if (fila(i) == r) {
                    soma += bw[i];
                    m++;
                }
            if (m > 0) e = Math.min(e, d.w * 0.84f / ((soma + (m + 1) * 0.6f) * c()));
        }
        return e;
    }

    float mesaX(int i) {
        float e = escMesa(), soma = 0, antes = 0;
        int r = fila(i), m = 0, pos = 0;
        for (int k = 0; k < n; k++) {
            if (fila(k) != r) continue;
            soma += bw[k];
            m++;
            if (casa[k] < casa[i]) {
                antes += bw[k];
                pos++;
            }
        }
        float total = (soma + (m - 1) * 0.6f) * c() * e;
        return d.w / 2 - total / 2 + (antes + pos * 0.6f + bw[i] / 2f) * c() * e;
    }

    /** Cartão com o desenho do modelo: x, y, largura, altura. */
    float[] cartao() {
        if (deitado()) return new float[]{d.w * 0.04f, d.h * 0.22f, d.w * 0.25f, d.h * 0.46f};
        return new float[]{d.w * 0.3f, d.h * 0.03f, d.w * 0.62f, d.h * 0.25f};
    }

    /** Um lugar está livre quando ainda não tem bloco e todos os de baixo (que se tocam) já têm. */
    boolean livre(int j) {
        if (cheio[j]) return false;
        for (int k = 0; k < n; k++)
            if (sy[k] < sy[j] && !cheio[k] && sx[k] < sx[j] + sw[j] && sx[j] < sx[k] + sw[k]) return false;
        return true;
    }

    boolean agarrado(int i) {
        for (int k = 0; k < DEDOS; k++) if (dedo[k] == i) return true;
        return false;
    }

    boolean pronto() {
        for (int j = 0; j < n; j++) if (!cheio[j]) return false;
        return true;
    }

    // ---------------------------------------------------------------- toques

    @Override void down(int id, float px, float py) {
        if (vivo > 0 || id < 0 || id >= DEDOS) { d.brilho(px, py); return; }
        int melhor = -1;
        float dm = Float.MAX_VALUE;
        for (int i = 0; i < n; i++) {
            if (posta[i] >= 0 || agarrado(i)) continue;
            float hw = bw[i] * c() * esc[i] / 2 + c() * 0.4f, hh = altura() * esc[i] / 2 + c() * 0.5f;
            float dx = Math.abs(px - x[i]), dy = Math.abs(py - y[i]);
            if (dx < hw && dy < hh && dx + dy < dm) { dm = dx + dy; melhor = i; }
        }
        if (melhor < 0) { d.brilho(px, py); return; }
        dedo[id] = melhor;
        ox[id] = x[melhor] - px;
        oy[id] = y[melhor] - py;
        andou[id] = 0;
        d.tocar(Som.TOQUE, 0.5f, 0.8f + bw[melhor] * 0.1f);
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
        // o lugar livre mais perto (só contam os que já se podem encher); se ao pé houver um onde o bloco serve,
        // fica nesse (alvos tolerantes: largar entre dois sítios não é um erro)
        int k = -1, certo = -1;
        float dm = Float.MAX_VALUE, dc = Float.MAX_VALUE;
        for (int j = 0; j < n; j++) {
            if (!livre(j)) continue;
            float dx = Math.abs(x[i] - lugarX(j)), dy = Math.abs(y[i] - lugarY(j));
            if (dx >= Math.max(sw[j], bw[i]) * c() * 0.5f + c() || dy >= altura() * 1.3f) continue;
            if (dx + dy < dm) { dm = dx + dy; k = j; }
            if (sw[j] == bw[i] && scor[j] == bcor[i] && dx + dy < dc) { dc = dx + dy; certo = j; }
        }
        if (certo >= 0) por(i, certo);
        else if (k >= 0) {
            erros++;
            treme[i] = 0.6f;
            d.tocar(Som.OPS, 0.7f, 1);
        } else if (andou[id] < 2 * d.u) {
            treme[i] = 0.4f;
            d.tocar(Som.NOTA + Math.min(7, bw[i] + 1), 0.5f, 1);
        } else {
            // largado onde não há sítio (no ar ou longe): abana e volta para a mesa, sem contar como erro
            treme[i] = 0.3f;
            d.tocar(Som.TOQUE, 0.4f, 0.7f);
        }
    }

    void por(int i, int j) {
        posta[i] = j;
        cheio[j] = true;
        int feitos = 0;
        for (int k = 0; k < n; k++) if (cheio[k]) feitos++;
        d.tocar(Som.CLIQUE, 0.9f, 1);
        d.tocarDepois(Som.NOTA + Math.min(7, feitos), 0.6f, 1, 0.08f);
        d.fx.burst(d.rnd, lugarX(j), lugarY(j) - altura() / 2, 0, 8, 35 * d.u, 2.2f * d.u, Particulas.ESTRELA);
        if (pronto()) acabar();
    }

    void acabar() {
        vivo = VIVO;
        d.festa();
        d.tocarDepois(anima == VOA ? Som.SOPRO : Som.VIVA, 0.7f, 1, 0.5f);
        nivel = ajustar(nivel, MAX_NIVEL, erros, n);
        guardarNivel("blocos", nivel);
        d.premio(12, VIVO - 0.3f);
    }

    @Override void update(float dt) {
        for (int i = 0; i < n; i++) {
            treme[i] = Math.max(0, treme[i] - dt);
            boolean ag = agarrado(i);
            float alvo = ag || posta[i] >= 0 ? 1 : escMesa();
            esc[i] += (alvo - esc[i]) * Math.min(1, dt * 10);
            if (ag) continue;
            float tx = posta[i] >= 0 ? lugarX(posta[i]) : mesaX(i), ty = posta[i] >= 0 ? lugarY(posta[i]) : mesaY(i);
            float f = Math.min(1, dt * (posta[i] >= 0 ? 16 : 9));
            x[i] += (tx - x[i]) * f;
            y[i] += (ty - y[i]) * f;
        }
        if (vivo > 0) {
            vivo -= dt;
            if (vivo <= 0) ronda();
        }
    }

    // ---------------------------------------------------------------- desenho

    /** Bloco com pinos em cima: (cx, cy) = centro, w pinos de largura, tamanho de pino c. */
    static void bloco(Gfx g, float cx, float cy, int w, float c, int cor) {
        float bw = w * c, bh = c * 0.9f, x0 = cx - bw / 2, y0 = cy - bh / 2;
        int escuro = Arte.mix(cor, 0xFF000000, 0.18f), claro = Arte.mix(cor, 0xFFFFFFFF, 0.3f);
        for (int k = 0; k < w; k++) {
            float px = x0 + (k + 0.5f) * c;
            g.color(escuro);
            g.fillRoundRect(px - c * 0.29f, y0 - c * 0.2f, c * 0.58f, c * 0.3f, c * 0.08f);
            g.color(cor);
            g.fillRoundRect(px - c * 0.29f, y0 - c * 0.22f, c * 0.58f, c * 0.26f, c * 0.08f);
            g.color(claro);
            g.fillRoundRect(px - c * 0.2f, y0 - c * 0.18f, c * 0.12f, c * 0.14f, c * 0.05f);
        }
        g.color(escuro);
        g.fillRoundRect(x0, y0, bw, bh, c * 0.12f);
        g.color(cor);
        g.fillRoundRect(x0, y0, bw, bh * 0.86f, c * 0.12f);
        g.color(claro);
        g.fillRoundRect(x0 + c * 0.12f, y0 + c * 0.1f, bw - c * 0.24f, c * 0.1f, c * 0.05f);
    }

    /** Bloco de baixo mais largo e bloco de cima (onde fica a cara) do modelo md. */
    static int[] fundoTopo(int[][] md) {
        int fundo = 1, topo = 1;
        for (int j = 2; j < md.length; j++) {
            if (md[j][1] > md[topo][1] || (md[j][1] == md[topo][1] && md[j][2] > md[topo][2])) topo = j;
            if (md[j][1] == 0 && md[j][2] > md[fundo][2]) fundo = j;
        }
        return new int[]{fundo, topo};
    }

    /** Rodas (ANDA) ou chama (VOA) da construção; px0 = x do pino 0, base = y do chão, c = pino. */
    static void enfeites(Gfx g, int[][] md, float px0, float base, float c, float tempo) {
        int[] b = md[fundoTopo(md)[0]];
        float fx0 = px0 + b[0] * c, fx1 = fx0 + b[2] * c;
        if (md[0][0] == ANDA) {
            float r = c * 0.42f, giro = tempo * 8, ry = base + r * 0.15f;
            for (int k = 0; k < 2; k++) {
                float rx = k == 0 ? fx0 + Math.min(c * 0.9f, b[2] * c * 0.25f) : fx1 - Math.min(c * 0.9f, b[2] * c * 0.25f);
                g.color(0xFF37474F);
                g.fillCircle(rx, ry, r);
                g.color(0xFFB0BEC5);
                g.fillCircle(rx, ry, r * 0.45f);
                g.color(0xFF78909C);
                float cx = (float) Math.cos(giro) * r * 0.4f, cy = (float) Math.sin(giro) * r * 0.4f;
                g.line(rx + cx, ry + cy, rx - cx, ry - cy, r * 0.12f);
            }
        } else if (md[0][0] == VOA) {
            float cx = (fx0 + fx1) / 2, chama = 0.8f + 0.25f * (float) Math.sin(tempo * 25);
            float lw = Math.min(b[2], 2) * c * 0.35f;
            g.color(0xFFFF9800);
            Arte.tri(g, cx - lw, base, cx + lw, base, cx, base + c * 1.3f * chama);
            g.color(0xFFFFEB3B);
            Arte.tri(g, cx - lw * 0.5f, base, cx + lw * 0.5f, base, cx, base + c * 0.8f * chama);
        }
    }

    /** Olhos e boca no bloco de cima. */
    static void cara(Gfx g, int[][] md, float px0, float base, float c, boolean feliz, float tempo) {
        int[] t = md[fundoTopo(md)[1]];
        float h = c * 0.9f;
        float tx = px0 + (t[0] + t[2] / 2f) * c, ty = base - (t[1] + 0.5f) * h;
        float sep = Math.min(t[2] * c * 0.45f, c * 0.5f);
        Arte.olhos(g, tx, ty - h * 0.08f, sep, c * 0.13f, tempo, 0);
        if (feliz) {
            g.color(0xFF5D4037);
            g.fillOval(tx, ty + h * 0.22f, c * 0.14f, c * 0.11f);
        } else Arte.sorriso(g, tx, ty + h * 0.12f, c * 0.16f, c * 0.05f);
    }

    /** Deslocamento da construção pronta (anda para o lado ou voa e volta). */
    float[] desloca() {
        float t = VIVO - vivo, dx = 0, dy = 0;
        if (vivo <= 0) return new float[]{0, 0};
        float fora = Math.max(d.w, d.h) * 1.2f;
        if (anima == ANDA) {
            if (t < 1.3f) dx = suave(t / 1.3f) * fora;
            else if (t < 2.7f) dx = -fora * (1 - suave((t - 1.3f) / 1.4f));
        } else if (anima == VOA) {
            if (t < 1.3f) dy = -suave(t / 1.3f) * fora;
            else if (t < 2.7f) dy = fora * (1 - suave((t - 1.3f) / 1.4f));
        } else {
            float k = (t * 2.2f) % 1;
            if (t < 2.7f) dy = -(float) Math.sin(k * Math.PI) * altura() * 1.2f;
        }
        return new float[]{dx, dy};
    }

    @Override void render(Gfx g) {
        float w = d.w, h = d.h, u = d.u, c = c(), hb = altura();
        Arte.degrade(g, 0, 0, w, h, 0xFFE8F4FF, 0xFFFFF4E0);
        // chão e mesa
        g.color(0xFFF2D3A7);
        g.fillRect(0, baseY() + c * 0.35f, w, h);
        g.color(0xFFE6BF8A);
        g.fillRect(0, baseY() + c * 0.35f, w, u * 0.8f);
        // cartão com o desenho do modelo
        float[] k = cartao();
        g.color(0x22000000);
        g.fillRoundRect(k[0] + u * 0.6f, k[1] + u * 0.8f, k[2], k[3], 3 * u);
        g.color(0xFFFFFFFF);
        g.fillRoundRect(k[0], k[1], k[2], k[3], 3 * u);
        g.color(0xFFBBDEFB);
        g.strokeRoundRect(k[0] + u, k[1] + u, k[2] - 2 * u, k[3] - 2 * u, 2.2f * u, u * 0.5f);
        float mc = Math.min(k[2] * 0.62f / largura, k[3] * 0.62f / (camadas * 0.9f + (md[0][0] == VOA ? 1.6f : 0.9f)));
        float mbase = k[1] + k[3] * 0.5f + camadas * mc * 0.9f / 2 - (md[0][0] == VOA ? 0 : mc * 0.2f);
        float mx0 = k[0] + k[2] / 2 - largura * mc / 2;
        for (int j = 1; j < md.length; j++) {
            int[] b = md[j];
            bloco(g, mx0 + (b[0] + b[2] / 2f) * mc, mbase - (b[1] + 0.5f) * mc * 0.9f, b[2], mc, CORES[b[3]]);
        }
        enfeites(g, md, mx0, mbase, mc, d.tempo);
        cara(g, md, mx0, mbase, mc, false, d.tempo);
        // base com pinos
        float px = placaX(), by = baseY();
        g.color(0xFF2E9E5B);
        g.fillRoundRect(px - c * 0.2f, by, PLACA * c + c * 0.4f, c * 0.35f, c * 0.1f);
        for (int s = 0; s < PLACA; s++) {
            g.color(0xFF2E9E5B);
            g.fillRoundRect(px + (s + 0.5f) * c - c * 0.29f, by - c * 0.2f, c * 0.58f, c * 0.3f, c * 0.08f);
            g.color(0xFF4CC27E);
            g.fillRoundRect(px + (s + 0.5f) * c - c * 0.29f, by - c * 0.22f, c * 0.58f, c * 0.24f, c * 0.08f);
        }
        g.color(0xFF4CC27E);
        g.fillRoundRect(px - c * 0.2f, by, PLACA * c + c * 0.4f, c * 0.22f, c * 0.1f);
        // sítios por encher: os que já se podem encher pulsam; os outros só se adivinham
        float pulsa = 0.5f + 0.5f * (float) Math.sin(d.tempo * 4);
        for (int j = 0; j < n && nivelRonda < SEM_SITIOS; j++) {
            if (cheio[j]) continue;
            float lx = lugarX(j) - sw[j] * c / 2, ly = lugarY(j) - hb / 2;
            boolean pode = livre(j);
            int cor = nivelRonda < 2 ? CORES[scor[j]] : 0xFF90A4AE;
            g.color(Arte.alpha(cor, pode ? 0.18f + 0.14f * pulsa : 0.07f));
            g.fillRoundRect(lx, ly, sw[j] * c, hb, c * 0.12f);
            g.color(Arte.alpha(cor, pode ? 0.6f + 0.3f * pulsa : 0.2f));
            g.strokeRoundRect(lx, ly, sw[j] * c, hb, c * 0.12f, c * 0.06f);
        }
        // construção (blocos postos), com o enfeite e a cara quando está pronta
        float[] dsl = desloca();
        float bx0 = placaX() + desvio() * c + dsl[0], by0 = by + dsl[1];
        for (int i = 0; i < n; i++) {
            if (posta[i] < 0) continue;
            bloco(g, x[i] + dsl[0], y[i] + dsl[1], bw[i], c, CORES[bcor[i]]);
        }
        if (pronto()) {
            enfeites(g, md, bx0, by0, c, d.tempo);
            cara(g, md, bx0, by0, c, vivo > VIVO - 1.2f, d.tempo);
        }
        // blocos na mesa e agarrados (estes por cima)
        for (int pass = 0; pass < 2; pass++)
            for (int i = 0; i < n; i++) {
                if (posta[i] >= 0 || agarrado(i) != (pass == 1)) continue;
                float sh = treme[i] > 0 ? (float) Math.sin(treme[i] * 40) * treme[i] * c * 0.3f : 0;
                float e = esc[i] * (pass == 1 ? 1.06f : 1);
                if (pass == 0) {
                    g.color(0x22000000);
                    g.fillOval(x[i], y[i] + hb * e * 0.6f, bw[i] * c * e * 0.48f, c * e * 0.12f);
                }
                bloco(g, x[i] + sh, y[i], bw[i], c * e, CORES[bcor[i]]);
            }
    }

    /** Primeiro bloco da mesa que já tem sítio livre, e esse sítio. */
    int[] proximo() {
        for (int j = 0; j < n; j++) {
            if (!livre(j)) continue;
            for (int i = 0; i < n; i++)
                if (posta[i] < 0 && !agarrado(i) && bw[i] == sw[j] && bcor[i] == scor[j]) return new int[]{i, j};
        }
        return null;
    }

    @Override float[] dica() {
        int[] p = proximo();
        if (vivo > 0 || p == null) return null;
        int i = p[0], j = p[1];
        float f = suave(((d.tempo * 0.45f) % 1 - 0.15f) / 0.6f);
        return new float[]{mesaX(i) + (lugarX(j) - mesaX(i)) * f, mesaY(i) + (lugarY(j) - mesaY(i)) * f, 1};
    }
}
