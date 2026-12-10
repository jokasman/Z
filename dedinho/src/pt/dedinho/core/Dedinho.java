package pt.dedinho.core;

import java.util.Random;

import pt.setorzero.core.Gfx;
import pt.setorzero.core.Store;

/**
 * Jogo para crianças pequenas: um menu com dez desenhos grandes e brincadeiras sem texto, sem pontos e sem
 * perder. Na fila de cima, brincadeiras livres (balões, pintar, xilofone, animais) e a caderneta de autocolantes;
 * na de baixo, jogos de pensar (dar de comer, formas, pares, sombras, quebra-cabeças) que ficam mais difíceis
 * quando a criança acerta. Qualquer toque tem resposta (som e estrelinhas). Brincar vai dando presentes com
 * autocolantes para a caderneta. Quando a criança fica parada, aparece uma mão a mostrar onde tocar.
 */
public final class Dedinho {
    public static final int CASA = 0, BALOES = 1, PINTAR = 2, XILOFONE = 3, ANIMAIS = 4, CADERNETA = 5,
        COMER = 6, FORMAS = 7, PARES = 8, SOMBRAS = 9, PUZZLE = 10;
    static final int JOGOS = 10, POR_FILA = 5;
    /** Segundos sem tocar até aparecer a mão de ajuda. */
    static final float DICA = 3.5f;

    final Som som;
    final Store store;
    final Random rnd = new Random(2026);
    final Particulas fx = new Particulas();
    final Premios premios;
    private final Atividade[] atividades;

    float w = 960, h = 540, u = 5.4f, tempo, parado;
    private int ecra = CASA, proximo = -1;
    private float espera, entrada, ultimoVoltar = -10;
    private final float[] salto = new float[JOGOS];
    /** Ponteiros que começaram no botão da casa (não vão para a brincadeira). */
    private long ponteirosCasa;
    private int toques;

    // sons com atraso (ex.: o animal fala depois de o arbusto abanar)
    private final int[] filaId = new int[16];
    private final float[] filaVol = new float[16], filaRate = new float[16], filaT = new float[16];
    private int filaN;

    public Dedinho(Som som, Store store) {
        this.som = som;
        this.store = store;
        premios = new Premios(this);
        atividades = new Atividade[]{null, new Baloes(this), new Pintar(this), new Xilofone(this), new Animais(this),
            new Caderneta(this), new Comer(this), new Formas(this), new Pares(this), new Sombras(this), new Puzzle(this)};
    }

    /** Pontos para o próximo presente (ver Premios). */
    void premio(float pontos) { premio(pontos, 0.8f); }

    void premio(float pontos, float atraso) { premios.ganhar(pontos, atraso); }

    /** Há autocolantes novos que a criança ainda não viu na caderneta. */
    boolean novidade() { return premios.coletados() > store.get("auto_vistos", 0); }

    public int ecra() { return ecra; }

    public int toques() { return toques; }

    Atividade atividade(int i) { return atividades[i]; }

    public void resize(float w, float h) {
        this.w = Math.max(1, w);
        this.h = Math.max(1, h);
        u = Math.min(this.w, this.h) / 100f;
    }

    void tocar(int id, float vol, float rate) { som.play(id, vol, rate); }

    void tocarDepois(int id, float vol, float rate, float atraso) {
        if (filaN == filaId.length) return;
        filaId[filaN] = id;
        filaVol[filaN] = vol;
        filaRate[filaN] = rate;
        filaT[filaN] = atraso;
        filaN++;
    }

    public void update(float dt) {
        dt = Math.max(0, Math.min(dt, 0.05f));
        tempo += dt;
        parado += dt;
        for (int i = 0; i < filaN; i++) {
            filaT[i] -= dt;
            if (filaT[i] <= 0) {
                som.play(filaId[i], filaVol[i], filaRate[i]);
                filaN--;
                filaId[i] = filaId[filaN]; filaVol[i] = filaVol[filaN]; filaRate[i] = filaRate[filaN]; filaT[i] = filaT[filaN];
                i--;
            }
        }
        for (int i = 0; i < JOGOS; i++) salto[i] = Math.max(0, salto[i] - dt * 2.5f);
        entrada = Math.max(0, entrada - dt);
        if (proximo >= 0) {
            espera -= dt;
            if (espera <= 0) ir(proximo);
        }
        boolean antes = premios.ativo();
        premios.update(dt);
        if (premios.ativo() && !antes) pointerCancel();  // o presente caiu: largar o que os dedos agarravam
        if (ecra != CASA && !premios.ativo()) atividades[ecra].update(dt);
        fx.update(dt, u);
    }

    void ir(int novo) {
        proximo = -1;
        ponteirosCasa = 0;
        ecra = novo;
        entrada = 0.3f;
        parado = 0;
        if (novo == CADERNETA) store.put("auto_vistos", premios.coletados());
        if (novo != CASA) atividades[novo].entrar();
        fx.n = 0;
    }

    // ---------------------------------------------------------------- toques

    public void pointerDown(int id, float x, float y) {
        parado = 0;
        toques++;
        if (premios.ativo()) {
            pointerCancel();
            premios.down(x, y);
            return;
        }
        if (proximo >= 0) return;
        if (ecra == CASA) {
            for (int i = 0; i < JOGOS; i++) {
                float[] c = icone(i);
                if (dist(x, y, c[0], c[1]) < c[2] * 1.1f) {
                    salto[i] = 1;
                    proximo = i + 1;
                    espera = 0.45f;
                    tocar(Som.VIVA, 0.7f, 1);
                    fx.burst(rnd, c[0], c[1], 0, 22, 45 * u, 2.6f * u, Particulas.ESTRELA);
                    fx.anel(rnd, c[0], c[1], c[2], 0xFFFFFFFF);
                    return;
                }
            }
            brilho(x, y);
            return;
        }
        if (naCasa(x, y)) {
            if (id >= 0 && id < 64) ponteirosCasa |= 1L << id;
            tocar(Som.TOQUE, 0.6f, 1);
            fx.anel(rnd, botaoX(), botaoY(), botaoR(), 0xFFFFFFFF);
            proximo = CASA;
            espera = 0.2f;
            return;
        }
        atividades[ecra].down(id, x, y);
    }

    public void pointerMove(int id, float x, float y) {
        if (ecra == CASA || proximo >= 0 || casaPonteiro(id) || premios.ativo()) return;
        atividades[ecra].move(id, x, y);
    }

    public void pointerUp(int id, float x, float y) {
        if (casaPonteiro(id)) { ponteirosCasa &= ~(1L << id); return; }
        if (ecra != CASA) atividades[ecra].up(id);
    }

    public void pointerCancel() {
        ponteirosCasa = 0;
        if (ecra != CASA) for (int i = 0; i < 10; i++) atividades[ecra].up(i);
    }

    private boolean casaPonteiro(int id) { return id >= 0 && id < 64 && (ponteirosCasa & (1L << id)) != 0; }

    /** Botão "voltar" do Android: numa brincadeira volta ao menu; no menu só sai com dois toques seguidos. */
    public boolean back() {
        if (premios.ativo()) {
            premios.fechar();
            return true;
        }
        if (ecra != CASA) {
            ir(CASA);
            return true;
        }
        if (tempo - ultimoVoltar < 2) return false;
        ultimoVoltar = tempo;
        return true;
    }

    public void pause() { pointerCancel(); }

    /** Toque num sítio sem nada: estrelinhas e uma bolha. */
    void brilho(float x, float y) {
        tocar(Som.TOQUE, 0.4f, 0.8f + rnd.nextFloat() * 0.6f);
        fx.burst(rnd, x, y, 0, 6, 25 * u, 2 * u, Particulas.ESTRELA);
        fx.anel(rnd, x, y, 5 * u, 0xFFFFFFFF);
    }

    static float dist(float x1, float y1, float x2, float y2) {
        float dx = x1 - x2, dy = y1 - y2;
        return (float) Math.sqrt(dx * dx + dy * dy);
    }

    // ---------------------------------------------------------------- menu

    /**
     * Centro e raio do desenho i do menu: duas filas de cinco com o ecrã deitado (em cima as brincadeiras livres e
     * a caderneta, em baixo os jogos de pensar), ou cinco filas de dois com o ecrã ao alto.
     */
    float[] icone(int i) {
        float bob = (float) Math.sin(tempo * 2 + i) * u;
        if (w >= h * 1.25f) {
            float r = Math.min(w / POR_FILA * 0.37f, h * 0.17f);
            return new float[]{w * ((i % POR_FILA) + 0.5f) / POR_FILA, h * (0.33f + 0.42f * (i / POR_FILA)) + bob, r};
        }
        float r = Math.min(w / 2 * 0.36f, h * 0.075f);
        return new float[]{w * ((i % 2) + 0.5f) / 2, h * (0.17f + 0.18f * (i / 2)) + bob, r};
    }

    /** Cor do aro de cada desenho: branco nas brincadeiras livres, dourado nos jogos de pensar, rosa na caderneta. */
    static int aro(int ecra) { return ecra == CADERNETA ? 0xFFFF8FB1 : ecra >= COMER ? 0xFFFFE082 : 0xFFFFFFFF; }

    /** Festa no fim de uma ronda: confetes a cair por todo o ecrã. */
    void festa() {
        tocar(Som.VIVA, 0.8f, 1);
        tocarDepois(Som.BRILHO, 0.6f, 1, 0.35f);
        for (int i = 0; i < 70; i++)
            fx.add(rnd.nextFloat() * w, -rnd.nextFloat() * h * 0.3f, (rnd.nextFloat() - 0.5f) * 30 * u,
                10 * u + rnd.nextFloat() * 30 * u, 2.2f + rnd.nextFloat() * 0.8f, 2.4f * u,
                Arte.VIVAS[rnd.nextInt(Arte.VIVAS.length)], Particulas.CONFETE, rnd);
        fx.burst(rnd, w / 2, h / 2, 0, 20, 70 * u, 3 * u, Particulas.ESTRELA);
    }

    float botaoR() { return 7 * u; }

    float botaoX() { return botaoR() + 3 * u; }

    float botaoY() { return botaoR() + 3 * u; }

    boolean naCasa(float x, float y) { return dist(x, y, botaoX(), botaoY()) < botaoR() * 1.15f; }

    // ---------------------------------------------------------------- desenho

    public void render(Gfx g) {
        if (ecra == CASA) renderCasa(g);
        else {
            atividades[ecra].render(g);
            float r = botaoR();
            g.color(0x33000000);
            g.fillCircle(botaoX(), botaoY() + r * 0.1f, r);
            g.color(0xEEFFFFFF);
            g.fillCircle(botaoX(), botaoY(), r);
            Arte.casa(g, botaoX(), botaoY() + r * 0.1f, r * 1.1f);
        }
        premios.render(g);
        fx.render(g);
        if (parado > DICA && proximo < 0 && !premios.ativo()) renderDica(g);
        if (entrada > 0) {
            g.color(Arte.alpha(0xFFFFFFFF, entrada / 0.3f));
            g.fillRect(0, 0, w, h);
        }
    }

    private void renderCasa(Gfx g) {
        Arte.degrade(g, 0, 0, w, h, 0xFF7EC8F7, 0xFFD6F0FF);
        Arte.sol(g, w - 9 * u, 9 * u, 5.5f * u, tempo);
        for (int i = 0; i < 3; i++) {
            float x = ((tempo * (6 + i * 3) * u + i * w * 0.4f) % (w + 30 * u)) - 15 * u;
            Arte.nuvem(g, x, (7 + i * 6) * u, (4 + i) * u);
        }
        g.color(0xFF8BD17C);
        g.fillOval(w * 0.25f, h * 1.05f, w * 0.55f, h * 0.3f);
        g.fillOval(w * 0.8f, h * 1.08f, w * 0.45f, h * 0.3f);
        g.color(0xFF6CC05A);
        g.fillRect(0, h * 0.93f, w, h * 0.07f);
        int[] fundo = {0xFFFFD6E0, 0xFFFFF1C1, 0xFFD3F4E8, 0xFFE3DAFF, 0xFFFFF8E1,
            0xFFFFE3CC, 0xFFD6EEFF, 0xFFE8F5E9, 0xFFFCE4EC, 0xFFE1F5FE};
        boolean novo = novidade();
        for (int i = 0; i < JOGOS; i++) {
            float[] c = icone(i);
            float s = 1 + 0.18f * (float) Math.sin(salto[i] * Math.PI);
            if (novo && i + 1 == CADERNETA) s += 0.06f * (float) Math.abs(Math.sin(tempo * 4));
            float r = c[2] * s;
            if (novo && i + 1 == CADERNETA) {
                g.color(Arte.alpha(0xFFFFF59D, 0.5f + 0.3f * (float) Math.sin(tempo * 5)));
                g.fillCircle(c[0], c[1], r * 1.25f);
            }
            g.color(0x33000000);
            g.fillCircle(c[0], c[1] + r * 0.08f, r * 1.04f);
            g.color(aro(i + 1));
            g.fillCircle(c[0], c[1], r * 1.04f);
            g.color(fundo[i]);
            g.fillCircle(c[0], c[1], r * 0.93f);
            g.save();
            g.clip(c[0] - r, c[1] - r, r * 2, r * 2);
            desenhoIcone(g, i + 1, c[0], c[1], r * 0.93f);
            g.restore();
        }
    }

    private void desenhoIcone(Gfx g, int ecra, float x, float y, float r) {
        switch (ecra) {
            case BALOES:
                Arte.balao(g, x - r * 0.38f, y - r * 0.05f, r * 0.33f, 0xFFFF5A5F, tempo, true);
                Arte.balao(g, x + r * 0.38f, y - r * 0.12f, r * 0.33f, 0xFF4D96FF, tempo + 1, true);
                Arte.balao(g, x, y - r * 0.38f, r * 0.33f, 0xFFFFD23F, tempo + 2, true);
                break;
            case PINTAR: {
                int[] cores = {0xFFFF5A5F, 0xFFFF9F1C, 0xFFFFD23F, 0xFF3BCEAC, 0xFF4D96FF, 0xFF9B5DE5};
                for (int k = 0; k < cores.length; k++) {
                    g.color(cores[k]);
                    float rr = r * (0.72f - k * 0.09f);
                    float px = x - rr, py = y + r * 0.25f;
                    for (int j = 1; j <= 16; j++) {
                        float a = (float) Math.PI * j / 16;
                        float nx = x - (float) Math.cos(a) * rr, ny = y + r * 0.25f - (float) Math.sin(a) * rr;
                        g.line(px, py, nx, ny, r * 0.09f);
                        px = nx;
                        py = ny;
                    }
                }
                Arte.nuvem(g, x - r * 0.6f, y + r * 0.35f, r * 0.22f);
                Arte.nuvem(g, x + r * 0.6f, y + r * 0.35f, r * 0.22f);
                g.color(0xFFFFD23F);
                Arte.estrela(g, x, y - r * 0.05f, r * 0.2f, tempo);
                break;
            }
            case XILOFONE: {
                int n = 5;
                float bw = r * 0.25f;
                g.color(0xFF8D6E63);
                g.fillRoundRect(x - r * 0.75f, y - r * 0.2f, r * 1.5f, r * 0.08f, r * 0.04f);
                g.fillRoundRect(x - r * 0.75f, y + r * 0.25f, r * 1.5f, r * 0.08f, r * 0.04f);
                for (int k = 0; k < n; k++) {
                    float bh = r * (1.05f - k * 0.12f);
                    float bx = x + (k - (n - 1) / 2f) * bw * 1.15f;
                    g.color(Arte.VIVAS[k]);
                    g.fillRoundRect(bx - bw / 2, y + r * 0.05f - bh / 2, bw, bh, bw * 0.3f);
                }
                g.color(0xFF9B5DE5);
                Arte.nota(g, x + r * 0.45f, y - r * 0.55f, r * 0.28f);
                break;
            }
            case ANIMAIS: {
                float sai = 0.5f + 0.5f * (float) Math.sin(tempo * 1.5f);
                Arte.animal(g, Arte.GATO, x, y + r * 0.05f - sai * r * 0.25f, r * 0.42f, tempo, false);
                Arte.arbusto(g, x, y + r * 0.45f, r * 0.62f);
                break;
            }
            case FORMAS: {
                g.color(0xFFE0A96D);
                g.fillRoundRect(x - r * 0.8f, y - r * 0.05f, r * 1.6f, r * 0.62f, r * 0.12f);
                g.color(0xFF6D4C41);
                Arte.forma(g, Arte.CIRCULO, x - r * 0.45f, y + r * 0.26f, r * 0.17f);
                Arte.forma(g, Arte.TRIANGULO, x, y + r * 0.26f, r * 0.17f);
                Arte.forma(g, Arte.QUADRADO, x + r * 0.45f, y + r * 0.26f, r * 0.17f);
                float f = 0.5f + 0.5f * (float) Math.sin(tempo * 2);
                g.color(0xFFFF5A5F);
                Arte.forma(g, Arte.TRIANGULO, x + r * 0.1f * (1 - f), y - r * 0.45f + f * r * 0.12f, r * 0.2f);
                break;
            }
            case PARES: {
                float cw = r * 0.55f, ch = r * 0.72f;
                Arte.costas(g, x - cw * 1.55f, y - ch / 2, cw, ch);
                for (int k = 0; k < 2; k++) {
                    float cx = x - cw * 0.5f + k * cw * 1.05f;
                    g.color(0xFFFFFFFF);
                    g.fillRoundRect(cx, y - ch / 2, cw, ch, cw * 0.12f);
                    Arte.animal(g, Arte.PINTO, cx + cw / 2, y, cw * 0.3f, tempo, false);
                }
                break;
            }
            case SOMBRAS: {
                Arte.animal(g, Arte.PORCO, x - r * 0.38f, y, r * 0.3f, tempo, false);
                Arte.animal(new Arte.Silhueta(g, 0xFF455A64), Arte.PORCO, x + r * 0.42f, y, r * 0.3f, tempo, false);
                g.color(0xFFFF9F1C);
                g.line(x - r * 0.05f, y + r * 0.5f, x + r * 0.15f, y + r * 0.5f, r * 0.06f);
                Arte.tri(g, x + r * 0.22f, y + r * 0.5f, x + r * 0.12f, y + r * 0.43f, x + r * 0.12f, y + r * 0.57f);
                break;
            }
            case CADERNETA: {
                g.color(0xFFE57373);
                g.fillRoundRect(x - r * 0.72f, y - r * 0.55f, r * 1.44f, r * 1.1f, r * 0.1f);
                g.color(0xFFFFFBF0);
                g.fillRoundRect(x - r * 0.66f, y - r * 0.5f, r * 1.32f, r * 1.0f, r * 0.08f);
                g.color(0x22000000);
                g.fillRect(x - r * 0.02f, y - r * 0.5f, r * 0.04f, r * 1.0f);
                Premios.autocolante(g, Arte.COELHO, x - r * 0.33f, y - r * 0.2f, r * 0.24f, tempo, false);
                Premios.autocolante(g, Arte.ANIMAIS + Objetos.ESTRELA, x + r * 0.33f, y - r * 0.2f, r * 0.24f, tempo, false);
                Premios.autocolante(g, Arte.ANIMAIS + Objetos.CARRO, x - r * 0.33f, y + r * 0.26f, r * 0.24f, tempo, false);
                Premios.vazio(g, Arte.LEAO, x + r * 0.33f, y + r * 0.26f, r * 0.24f, tempo);
                break;
            }
            case COMER: {
                float f = 0.5f + 0.5f * (float) Math.sin(tempo * 2);
                Arte.animal(g, Arte.COELHO, x - r * 0.15f, y + r * 0.12f, r * 0.38f, tempo, f > 0.6f);
                Objetos.comida(g, Objetos.CENOURA, x + r * 0.48f - f * r * 0.2f, y + r * 0.3f - f * r * 0.05f, r * 0.24f, tempo);
                break;
            }
            default: {
                float pw = r * 1.3f, ph = r * 0.98f, x0 = x - pw / 2, y0 = y - ph / 2;
                g.save();
                g.translate(x0, y0);
                g.save();
                g.clip(0, 0, pw, ph);
                Arte.cena(g, Arte.SAPO, Arte.FUNDOS[2], pw, ph, tempo);
                g.restore();
                g.color(0xFFFFFFFF);
                g.line(pw / 2, 0, pw / 2, ph, r * 0.035f);
                g.line(0, ph / 2, pw, ph / 2, r * 0.035f);
                g.restore();
                float sai = (0.5f + 0.5f * (float) Math.sin(tempo * 1.8f)) * r * 0.12f;
                g.color(0xFFFBF6EA);
                g.fillRect(x, y, pw / 2, ph / 2);
                g.save();
                g.translate(x + sai, y + sai);
                g.color(0x33000000);
                g.fillRect(r * 0.03f, r * 0.03f, pw / 2, ph / 2);
                g.clip(0, 0, pw / 2, ph / 2);
                g.translate(-pw / 2, -ph / 2);
                Arte.cena(g, Arte.SAPO, Arte.FUNDOS[2], pw, ph, tempo);
                g.restore();
            }
        }
    }

    private void renderDica(Gfx g) {
        float[] p;
        if (ecra == CASA) {
            int i = (int) ((parado - DICA) / 2.2f) % JOGOS;
            if (novidade()) i = CADERNETA - 1;
            float[] c = icone(i);
            p = new float[]{c[0], c[1]};
        } else p = atividades[ecra].dica();
        if (p == null) return;
        float a = Math.min(1, (parado - DICA) * 2);
        float fase = (tempo * 1.2f) % 1;
        float x = p[0], y = p[1];
        boolean arrastar = p.length > 2;
        float carrega = arrastar ? 0 : (fase > 0.45f && fase < 0.65f ? 1 : 0);
        if (!arrastar && fase > 0.45f) {
            float k = Math.min(1, (fase - 0.45f) / 0.5f);
            g.color(Arte.alpha(0xFFFFFFFF, (1 - k) * 0.9f * a));
            g.strokeCircle(x, y, u * (3 + 9 * k), u * 1.2f);
        }
        if (arrastar) {
            g.color(Arte.alpha(0xFFFFFFFF, 0.6f * a));
            g.fillCircle(x, y, u * 2.2f);
        }
        float s = 15 * u;
        float oy = arrastar ? 0 : (1 - carrega) * u * 2.5f * (float) Math.abs(Math.sin(fase * Math.PI));
        if (a < 1) {
            g.save();
            g.translate(x, y);
            g.scale(0.6f + 0.4f * a);
            Arte.mao(g, 0, oy, s);
            g.restore();
        } else Arte.mao(g, x, y + oy, s);
    }
}
