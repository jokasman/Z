package pt.dedinho.core;

import java.util.Random;

import pt.setorzero.core.Gfx;
import pt.setorzero.core.Store;

/**
 * Jogo para crianças pequenas, sem texto, sem pontos e sem perder. O ecrã principal só tem três desenhos
 * grandes, um por categoria; cada categoria abre um ecrã com os seus cinco jogos:
 * brincar (balões, pintar, xilofone, animais e a caderneta de autocolantes), brinquedos (blocos, cartas das cores,
 * pesca, torre de argolas e bolo de anos) e pensar (dar de comer, formas, pares, sombras e quebra-cabeças, que
 * ficam mais difíceis quando a criança acerta). O botão da casa sobe um nível: do jogo para a categoria e da
 * categoria para o ecrã principal. Qualquer toque tem resposta (som e estrelinhas). Brincar vai dando presentes
 * com autocolantes para a caderneta. Nos menus, quando a criança fica parada, aparece uma mão a mostrar onde tocar.
 */
public final class Dedinho {
    public static final int CASA = 0, BALOES = 1, PINTAR = 2, XILOFONE = 3, ANIMAIS = 4, CADERNETA = 5,
        BLOCOS = 6, CARTAS = 7, PESCA = 8, ARGOLAS = 9, BOLO = 10,
        COMER = 11, FORMAS = 12, PARES = 13, SOMBRAS = 14, PUZZLE = 15;
    /** Categorias do ecrã principal: cada uma tem POR_CATEGORIA jogos seguidos (BRINCAR = 1-5, ...). */
    public static final int BRINCAR = 0, BRINQUEDOS = 1, PENSAR = 2;
    static final int JOGOS = 15, CATEGORIAS = 3, POR_CATEGORIA = 5;
    /** Segundos sem tocar até aparecer a mão de ajuda (só nos menus; dentro dos jogos não há mão). */
    static final float DICA = 3.5f;
    /**
     * Para os pais: segurar o dedo num desenho do menu durante APAGAR s volta os seus jogos ao primeiro nível (um jogo,
     * ou todos os de uma categoria no ecrã principal). A partir de SEGURA_MIN s aparece um anel de contas a encher; o
     * dedo levantado antes disso abre o jogo como um toque normal.
     */
    static final float SEGURA_MIN = 0.6f, APAGAR = 4f;
    /**
     * Dentro de um jogo, a casa só sai com o dedo pousado nela SAIR s (um anel de contas enche à volta); um toque
     * rápido sem querer só faz um som. Nas categorias basta um toque (não se perde nada a meio).
     */
    static final float SAIR = 1.5f;

    final Som som;
    final Store store;
    final Random rnd = new Random(2026);
    final Particulas fx = new Particulas();
    final Premios premios;
    private final Atividade[] atividades;

    float w = 960, h = 540, u = 5.4f, tempo, parado;
    /** ecra = jogo aberto ou CASA; na CASA, categoria = -1 (ecrã principal) ou a categoria aberta. */
    private int ecra = CASA, categoria = -1, proximo = -1, proxCat = -1;
    private float espera, entrada, ultimoVoltar = -10;
    private final float[] salto = new float[POR_CATEGORIA], saltoCat = new float[CATEGORIAS];
    /** Ponteiros que começaram no botão da casa (não vão para a brincadeira). */
    private long ponteirosCasa;
    /** Dedo pousado num desenho do menu: id (-1 = nenhum), desenho (categoria ou jogo 0-4), há quanto tempo, se saiu. */
    private int seguraId = -1, seguraK;
    private float seguraT, seguraAbre;
    private boolean seguraLonge;
    /** Dedo pousado na casa dentro de um jogo (-1 = nenhum) e há quanto tempo. */
    private int casaId = -1;
    private float casaT;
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
            new Caderneta(this), new Blocos(this), new Cartas(this), new Pesca(this), new Argolas(this), new Bolo(this),
            new Comer(this), new Formas(this), new Pares(this), new Sombras(this), new Puzzle(this)};
    }

    /** Pontos para o próximo presente (ver Premios). */
    void premio(float pontos) { premio(pontos, 0.8f); }

    void premio(float pontos, float atraso) { premios.ganhar(pontos, atraso); }

    /** Há autocolantes novos que a criança ainda não viu na caderneta. */
    boolean novidade() { return premios.coletados() > store.get("auto_vistos", 0); }

    public int ecra() { return ecra; }

    /** Categoria aberta no menu (-1 = ecrã principal ou dentro de um jogo). */
    public int categoria() { return ecra == CASA ? categoria : -1; }

    static int categoriaDe(int ecra) { return (ecra - 1) / POR_CATEGORIA; }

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
        for (int i = 0; i < POR_CATEGORIA; i++) salto[i] = Math.max(0, salto[i] - dt * 2.5f);
        for (int i = 0; i < CATEGORIAS; i++) saltoCat[i] = Math.max(0, saltoCat[i] - dt * 2.5f);
        entrada = Math.max(0, entrada - dt);
        if (seguraId >= 0) {
            seguraT += dt;
            parado = 0;
            if (seguraT >= APAGAR && !seguraLonge && temNiveis()) {
                apagarNiveis();
                seguraId = -1;
            }
        }
        if (casaId >= 0) {
            casaT += dt;
            parado = 0;
            if (casaT >= SAIR && proximo < 0) {
                casaId = -1;
                tocar(Som.TOQUE, 0.6f, 1);
                fx.anel(rnd, botaoX(), botaoY(), botaoR() * 1.3f, 0xFFFFFFFF);
                depois(CASA, categoriaDe(ecra), 0.2f);
            }
        }
        if (proximo >= 0) {
            espera -= dt;
            if (espera <= 0) ir(proximo, proxCat);
        }
        boolean antes = premios.ativo();
        premios.update(dt);
        if (premios.ativo() && !antes) pointerCancel();  // o presente caiu: largar o que os dedos agarravam
        if (ecra != CASA && !premios.ativo()) {
            atividades[ecra].passo(dt);
            atividades[ecra].update(dt);
        }
        fx.update(dt, u);
    }

    /** Muda de ecrã: um jogo, ou a CASA com a categoria cat aberta (-1 = ecrã principal). */
    void ir(int novo, int cat) {
        proximo = -1;
        ponteirosCasa = 0;
        seguraId = -1;
        casaId = -1;
        ecra = novo;
        categoria = novo == CASA ? cat : -1;
        entrada = 0.3f;
        parado = 0;
        if (novo == CADERNETA) store.put("auto_vistos", premios.coletados());
        if (novo != CASA) {
            atividades[novo].limparErros();
            atividades[novo].entrar();
        }
        fx.n = 0;
    }

    /** Vai para outro ecrã daqui a pouco (para se ver o desenho tocado a saltar). */
    private void depois(int novo, int cat, float t) {
        proximo = novo;
        proxCat = cat;
        espera = t;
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
        if (ecra == CASA && seguraId >= 0) {
            // outro dedo enquanto um segura um desenho: só estrelinhas
            brilho(x, y);
            return;
        }
        if (ecra == CASA && categoria < 0) {
            for (int i = 0; i < CATEGORIAS; i++) {
                float[] c = icone(i);
                if (dist(x, y, c[0], c[1]) < c[2] * 1.1f) {
                    saltoCat[i] = 1;
                    segurar(id, i, 0.4f);
                    tocar(Som.BRILHO, 0.7f, 1);
                    fx.burst(rnd, c[0], c[1], 0, 22, 45 * u, 2.6f * u, Particulas.ESTRELA);
                    fx.anel(rnd, c[0], c[1], c[2], aroCategoria(i));
                    return;
                }
            }
            brilho(x, y);
            return;
        }
        if (naCasa(x, y)) {
            if (id >= 0 && id < 64) ponteirosCasa |= 1L << id;
            if (ecra != CASA) {
                // num jogo: é preciso segurar (o anel enche); um toque sem querer só faz um som
                if (casaId < 0) {
                    casaId = id;
                    casaT = 0;
                }
                tocar(Som.TOQUE, 0.4f, 0.8f);
                return;
            }
            tocar(Som.TOQUE, 0.6f, 1);
            fx.anel(rnd, botaoX(), botaoY(), botaoR(), 0xFFFFFFFF);
            depois(CASA, -1, 0.2f);
            return;
        }
        if (ecra == CASA) {
            for (int k = 0; k < POR_CATEGORIA; k++) {
                float[] c = iconeJogo(k);
                if (dist(x, y, c[0], c[1]) < c[2] * 1.1f) {
                    salto[k] = 1;
                    segurar(id, k, 0.45f);
                    tocar(Som.VIVA, 0.7f, 1);
                    fx.burst(rnd, c[0], c[1], 0, 22, 45 * u, 2.6f * u, Particulas.ESTRELA);
                    fx.anel(rnd, c[0], c[1], c[2], 0xFFFFFFFF);
                    return;
                }
            }
            brilho(x, y);
            return;
        }
        if (atividades[ecra].pausa > 0) {
            // depois de um erro: o dedo novo não joga, só responde baixinho
            tocar(Som.TOQUE, 0.25f, 0.6f);
            fx.anel(rnd, x, y, 4 * u, 0x88FFFFFF);
            return;
        }
        atividades[ecra].down(id, x, y);
    }

    public void pointerMove(int id, float x, float y) {
        if (id == seguraId && ecra == CASA) {
            float[] c = seguraC();
            if (dist(x, y, c[0], c[1]) > c[2] * 1.3f) seguraLonge = true;
            return;
        }
        // o dedo que sai de cima da casa já não a segura
        if (id == casaId && dist(x, y, botaoX(), botaoY()) > botaoR() * 1.6f) casaId = -1;
        if (ecra == CASA || proximo >= 0 || casaPonteiro(id) || premios.ativo()) return;
        atividades[ecra].move(id, x, y);
    }

    public void pointerUp(int id, float x, float y) {
        if (id == seguraId && ecra == CASA) {
            // levantou o dedo antes de apagar os níveis: abre o desenho, como num toque
            seguraId = -1;
            if (categoria < 0) depois(CASA, seguraK, Math.max(0.05f, seguraAbre - seguraT));
            else depois(categoria * POR_CATEGORIA + seguraK + 1, -1, Math.max(0.05f, seguraAbre - seguraT));
            return;
        }
        if (id == casaId) casaId = -1;  // levantou antes do tempo: fica no jogo
        if (casaPonteiro(id)) { ponteirosCasa &= ~(1L << id); return; }
        if (ecra != CASA) atividades[ecra].up(id);
    }

    public void pointerCancel() {
        seguraId = -1;
        casaId = -1;
        ponteirosCasa = 0;
        if (ecra != CASA) for (int i = 0; i < 10; i++) atividades[ecra].up(i);
    }

    /** Um dedo pousou no desenho k do menu: abre-o quando se levantar (ou apaga os níveis se ficar lá). */
    private void segurar(int id, int k, float abre) {
        seguraId = id;
        seguraK = k;
        seguraT = 0;
        seguraAbre = abre;
        seguraLonge = false;
    }

    /** Centro e raio do desenho que o dedo segura. */
    private float[] seguraC() { return categoria < 0 ? icone(seguraK) : iconeJogo(seguraK); }

    /** Jogos (ecrãs) do desenho que o dedo segura: os da categoria, no ecrã principal, ou só esse jogo. */
    private int[] seguraJogos() {
        if (categoria >= 0) return new int[]{categoria * POR_CATEGORIA + seguraK + 1};
        int[] r = new int[POR_CATEGORIA];
        for (int k = 0; k < POR_CATEGORIA; k++) r[k] = seguraK * POR_CATEGORIA + k + 1;
        return r;
    }

    private boolean temNiveis() {
        for (int e : seguraJogos()) if (atividades[e].chave() != null && atividades[e].maxNivel() > 0) return true;
        return false;
    }

    /** Volta os jogos do desenho seguro ao primeiro nível (e apaga o recorde): notas a descer e um anel. */
    private void apagarNiveis() {
        for (int e : seguraJogos()) {
            String c = atividades[e].chave();
            if (c == null || atividades[e].maxNivel() <= 0) continue;
            store.put("nivel_" + c, 0);
            store.put("recorde_" + c, 0);
        }
        for (int k = 0; k < 8; k++) tocarDepois(Som.NOTA + 7 - k, 0.5f, 1, k * 0.07f);
        float[] c = seguraC();
        fx.anel(rnd, c[0], c[1], c[2] * 1.2f, 0xFFFFFFFF);
        fx.burst(rnd, c[0], c[1], 0, 16, 40 * u, 2.4f * u, Particulas.ESTRELA);
        if (categoria < 0) saltoCat[seguraK] = 1;
        else salto[seguraK] = 1;
    }

    /** Anel de contas à volta do desenho seguro, a encher até se apagarem os níveis. */
    private void renderSegura(Gfx g) {
        if (seguraId < 0 || seguraLonge || seguraT < SEGURA_MIN || !temNiveis()) return;
        float[] c = seguraC();
        float f = Math.min(1, (seguraT - SEGURA_MIN) / (APAGAR - SEGURA_MIN)), rr = c[2] * 1.16f;
        int n = 24;
        for (int k = 0; k < n; k++) {
            double a = -Math.PI / 2 + 2 * Math.PI * k / n;
            float px = c[0] + (float) Math.cos(a) * rr, py = c[1] + (float) Math.sin(a) * rr;
            boolean cheia = k < f * n;
            g.color(0x55000000);
            g.fillCircle(px, py + u * 0.3f, u * 1.3f);
            g.color(cheia ? 0xFFFFFFFF : 0x66FFFFFF);
            g.fillCircle(px, py, cheia ? u * 1.3f : u * 0.9f);
        }
    }

    /** Anel de contas à volta da casa, a encher enquanto o dedo a segura dentro de um jogo. */
    private void renderSair(Gfx g) {
        if (casaId < 0) return;
        float f = Math.min(1, casaT / SAIR), rr = botaoR() * 1.35f;
        int n = 16;
        for (int k = 0; k < n; k++) {
            double a = -Math.PI / 2 + 2 * Math.PI * k / n;
            float px = botaoX() + (float) Math.cos(a) * rr, py = botaoY() + (float) Math.sin(a) * rr;
            boolean cheia = k < f * n;
            g.color(0x55000000);
            g.fillCircle(px, py + u * 0.3f, u * 1.1f);
            g.color(cheia ? 0xFFFFFFFF : 0x66FFFFFF);
            g.fillCircle(px, py, cheia ? u * 1.1f : u * 0.75f);
        }
    }

    boolean segurarCasa() { return casaId >= 0; }

    private boolean casaPonteiro(int id) { return id >= 0 && id < 64 && (ponteirosCasa & (1L << id)) != 0; }

    /**
     * Botão "voltar" do Android: fecha o presente, sai do jogo para a sua categoria, da categoria para o ecrã
     * principal; no ecrã principal só sai da app com dois toques seguidos.
     */
    public boolean back() {
        if (premios.ativo()) {
            premios.fechar();
            return true;
        }
        if (ecra != CASA) {
            ir(CASA, categoriaDe(ecra));
            return true;
        }
        if (categoria >= 0) {
            ir(CASA, -1);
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

    boolean deitado() { return w >= h * 1.25f; }

    /** Centro e raio do desenho da categoria i no ecrã principal: três em fila (deitado) ou em coluna (ao alto). */
    float[] icone(int i) {
        float bob = (float) Math.sin(tempo * 2 + i) * u;
        if (deitado()) {
            float r = Math.min(w / CATEGORIAS * 0.38f, h * 0.3f);
            return new float[]{w * (i + 0.5f) / CATEGORIAS, h * 0.53f + bob, r};
        }
        float r = Math.min(w * 0.3f, h / CATEGORIAS * 0.36f);
        return new float[]{w / 2, h * (0.2f + 0.3f * i) + bob, r};
    }

    /** Centro e raio do jogo k (0-4) dentro da categoria aberta: 3 + 2 (deitado) ou 2 + 2 + 1 (ao alto). */
    float[] iconeJogo(int k) {
        float bob = (float) Math.sin(tempo * 2 + k) * u;
        if (deitado()) {
            float r = Math.min(w / 3 * 0.34f, h * 0.185f);
            if (k < 3) return new float[]{w * (k + 0.5f) / 3, h * 0.3f + bob, r};
            return new float[]{w * (k - 2) / 3, h * 0.74f + bob, r};
        }
        float r = Math.min(w / 2 * 0.36f, h * 0.12f);
        if (k == 4) return new float[]{w / 2, h * 0.82f + bob, r};
        return new float[]{w * ((k % 2) + 0.5f) / 2, h * (0.28f + 0.27f * (k / 2)) + bob, r};
    }

    /** Cor do aro de cada categoria: branco (brincar), azul (brinquedos), dourado (pensar). */
    static int aroCategoria(int cat) { return cat == BRINCAR ? 0xFFFFFFFF : cat == BRINQUEDOS ? 0xFF81D4FA : 0xFFFFE082; }

    /** Cor do aro de cada jogo: a da sua categoria, e rosa na caderneta. */
    static int aro(int ecra) { return ecra == CADERNETA ? 0xFFFF8FB1 : aroCategoria(categoriaDe(ecra)); }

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

    /** Fim de uma ronda com erros a mais para festa: só um "ding" e umas estrelinhas, sem confetes nem presente. */
    void pronto() {
        tocar(Som.DING, 0.5f, 1);
        fx.burst(rnd, w / 2, h / 2, 0, 6, 30 * u, 2 * u, Particulas.ESTRELA);
    }

    /** A ronda recomeça (erros a mais): as cartas baralham-se outra vez, sem som de derrota. */
    void recomeco() {
        for (int k = 0; k < 4; k++) tocarDepois(Som.VIRA, 0.5f, 1.2f - k * 0.08f, k * 0.09f);
        fx.anel(rnd, w / 2, h / 2, Math.min(w, h) * 0.3f, 0xAAFFFFFF);
    }

    float botaoR() { return 7 * u; }

    float botaoX() { return botaoR() + 3 * u; }

    float botaoY() { return botaoR() + 3 * u; }

    boolean naCasa(float x, float y) { return dist(x, y, botaoX(), botaoY()) < botaoR() * 1.15f; }

    // ---------------------------------------------------------------- desenho

    public void render(Gfx g) {
        if (ecra == CASA && categoria < 0) renderPrincipal(g);
        else {
            if (ecra == CASA) renderCategoria(g);
            else {
                Atividade a = atividades[ecra];
                a.render(g);
                // pausa depois de um erro: o ecrã escurece um pouco (mais quando a ronda vai recomeçar)
                if (a.pausa > 0) {
                    float f = Math.min(1, a.pausa / 0.3f) * Math.min(1, (Atividade.PAUSA - a.pausa) / 0.15f);
                    g.color(Arte.alpha(0xFF000000, (a.recomecar ? 0.4f : 0.22f) * f));
                    g.fillRect(0, 0, w, h);
                }
            }
            float r = botaoR();
            g.color(0x33000000);
            g.fillCircle(botaoX(), botaoY() + r * 0.1f, r);
            g.color(0xEEFFFFFF);
            g.fillCircle(botaoX(), botaoY(), r);
            Arte.casa(g, botaoX(), botaoY() + r * 0.1f, r * 1.1f);
            renderSair(g);
        }
        premios.render(g);
        fx.render(g);
        if (dicaVisivel()) renderDica(g);
        if (entrada > 0) {
            g.color(Arte.alpha(0xFFFFFFFF, entrada / 0.3f));
            g.fillRect(0, 0, w, h);
        }
    }

    /** Céu, sol, nuvens e relva (fundo do ecrã principal). */
    private void ceu(Gfx g, int cima, int baixo, boolean sol) {
        Arte.degrade(g, 0, 0, w, h, cima, baixo);
        if (sol) Arte.sol(g, w - 9 * u, 9 * u, 5.5f * u, tempo);
        for (int i = 0; i < 3; i++) {
            float x = ((tempo * (6 + i * 3) * u + i * w * 0.4f) % (w + 30 * u)) - 15 * u;
            Arte.nuvem(g, x, (7 + i * 6) * u, (4 + i) * u);
        }
        g.color(0xFF8BD17C);
        g.fillOval(w * 0.25f, h * 1.05f, w * 0.55f, h * 0.3f);
        g.fillOval(w * 0.8f, h * 1.08f, w * 0.45f, h * 0.3f);
        g.color(0xFF6CC05A);
        g.fillRect(0, h * 0.93f, w, h * 0.07f);
    }

    /** Um desenho redondo do menu: sombra, aro, fundo e o desenho (cortado ao círculo). */
    private void circulo(Gfx g, float[] c, float salto, int aro, int fundo, boolean brilha, int desenho, boolean cat) {
        float s = 1 + 0.18f * (float) Math.sin(salto * Math.PI);
        if (brilha) s += 0.06f * (float) Math.abs(Math.sin(tempo * 4));
        float r = c[2] * s;
        if (brilha) {
            g.color(Arte.alpha(0xFFFFF59D, 0.5f + 0.3f * (float) Math.sin(tempo * 5)));
            g.fillCircle(c[0], c[1], r * 1.25f);
        }
        g.color(0x33000000);
        g.fillCircle(c[0], c[1] + r * 0.08f, r * 1.04f);
        g.color(aro);
        g.fillCircle(c[0], c[1], r * 1.04f);
        g.color(fundo);
        g.fillCircle(c[0], c[1], r * 0.93f);
        g.save();
        g.clip(c[0] - r, c[1] - r, r * 2, r * 2);
        if (cat) desenhoCategoria(g, desenho, c[0], c[1], r * 0.93f);
        else desenhoIcone(g, desenho, c[0], c[1], r * 0.93f);
        g.restore();
        if (!cat) niveis(g, desenho, c[0], c[1], r);
    }

    /**
     * Contas no aro de baixo do jogo: uma por nível, douradas até ao mais alto a que a criança já chegou; a do nível
     * em que vai jogar é maior e pulsa. Os jogos sem níveis não têm contas.
     */
    private void niveis(Gfx g, int ecra, float x, float y, float r) {
        float[][] p = contasNivel(ecra, x, y, r);
        if (p == null) return;
        Atividade a = atividades[ecra];
        int rec = Atividade.recorde(store, a.chave()), atual = Math.min(a.maxNivel(), store.get("nivel_" + a.chave(), 0));
        for (int k = 0; k < p.length; k++) {
            float cr = p[k][2] * (k == atual ? 1.35f + 0.12f * (float) Math.sin(tempo * 4) : 1);
            g.color(0x55000000);
            g.fillCircle(p[k][0], p[k][1] + cr * 0.2f, cr * 1.1f);
            g.color(k <= rec ? 0xFFFF8F00 : 0xFFB0BEC5);
            g.fillCircle(p[k][0], p[k][1], cr);
            g.color(k <= rec ? 0xFFFFD54F : 0xFFF5F5F5);
            g.fillCircle(p[k][0], p[k][1], cr * 0.72f);
        }
    }

    /** Centro e raio das contas de nível de um jogo (null se não tem níveis), no arco de baixo do aro. */
    float[][] contasNivel(int ecra, float x, float y, float r) {
        int m = atividades[ecra].maxNivel();
        if (atividades[ecra].chave() == null || m <= 0) return null;
        float[][] p = new float[m + 1][];
        float a0 = 2.7f, a1 = 0.44f;
        for (int k = 0; k <= m; k++) {
            float a = a0 + (a1 - a0) * k / m;
            p[k] = new float[]{x + (float) Math.cos(a) * r * 0.985f, y + (float) Math.sin(a) * r * 0.985f, r * 0.075f};
        }
        return p;
    }

    private void renderPrincipal(Gfx g) {
        ceu(g, 0xFF7EC8F7, 0xFFD6F0FF, true);
        int[] fundo = {0xFFFFE4EC, 0xFFFFF3D6, 0xFFEDE7F6};
        boolean novo = novidade();
        for (int i = 0; i < CATEGORIAS; i++)
            circulo(g, icone(i), saltoCat[i], aroCategoria(i), fundo[i], novo && i == BRINCAR, i, true);
        renderSegura(g);
    }

    private void renderCategoria(Gfx g) {
        int[][] ceus = {{0xFF7EC8F7, 0xFFD6F0FF}, {0xFFFFCC80, 0xFFFFF3E0}, {0xFFB39DDB, 0xFFEDE7F6}};
        ceu(g, ceus[categoria][0], ceus[categoria][1], categoria == BRINCAR);
        int[] fundo = {0xFFFFD6E0, 0xFFFFF1C1, 0xFFD3F4E8, 0xFFE3DAFF, 0xFFFFF8E1,
            0xFFFFE3CC, 0xFFFFFFFF, 0xFFD6EEFF, 0xFFE8F5E9, 0xFFFFF0F5,
            0xFFFFE3CC, 0xFFD6EEFF, 0xFFE8F5E9, 0xFFFCE4EC, 0xFFE1F5FE};
        boolean novo = novidade();
        for (int k = 0; k < POR_CATEGORIA; k++) {
            int jogo = categoria * POR_CATEGORIA + k + 1;
            circulo(g, iconeJogo(k), salto[k], aro(jogo), fundo[jogo - 1], novo && jogo == CADERNETA, jogo, false);
        }
        renderSegura(g);
    }

    /** Desenho de cada categoria no ecrã principal. */
    private void desenhoCategoria(Gfx g, int cat, float x, float y, float r) {
        switch (cat) {
            case BRINCAR:
                Arte.balao(g, x - r * 0.4f, y - r * 0.02f, r * 0.3f, 0xFFFF5A5F, tempo, true);
                Arte.balao(g, x + r * 0.4f, y - r * 0.1f, r * 0.3f, 0xFF4D96FF, tempo + 1, true);
                Arte.balao(g, x, y - r * 0.36f, r * 0.3f, 0xFFFFD23F, tempo + 2, true);
                g.color(0xFF9B5DE5);
                Arte.nota(g, x + r * 0.15f, y + r * 0.45f, r * 0.22f);
                g.color(0xFF3BCEAC);
                Arte.estrela(g, x - r * 0.25f, y + r * 0.55f, r * 0.12f, tempo);
                break;
            case BRINQUEDOS: {
                Cartas.carta(g, Cartas.carta(2, 2, 1), x - r * 0.42f, y - r * 0.05f, r * 0.42f, r * 0.6f, -0.3f);
                float c = r * 0.2f, base = y + r * 0.45f, sai = (float) Math.abs(Math.sin(tempo * 2)) * r * 0.06f;
                Blocos.bloco(g, x + r * 0.15f, base - c * 0.45f, 4, c, Blocos.CORES[Blocos.VERM]);
                Blocos.bloco(g, x + r * 0.15f, base - c * 1.35f, 2, c, Blocos.CORES[Blocos.AZUL]);
                Blocos.bloco(g, x + r * 0.15f, base - c * 2.25f - sai, 2, c, Blocos.CORES[Blocos.AMAR]);
                Arte.olhos(g, x + r * 0.15f, base - c * 2.3f - sai, c * 0.4f, c * 0.12f, tempo, 0);
                break;
            }
            default: {
                int[] cores = {0xFFFF5A5F, 0xFFFFD23F, 0xFF4D96FF};
                int[] formas = {Arte.CIRCULO, Arte.TRIANGULO, Arte.QUADRADO};
                for (int k = 0; k < 3; k++) {
                    float fx = x + (k - 1) * r * 0.5f, fy = y + (k == 1 ? -r * 0.15f : r * 0.12f)
                        - (float) Math.abs(Math.sin(tempo * 2 + k)) * r * 0.06f, fr = r * 0.2f;
                    g.color(cores[k]);
                    Arte.forma(g, formas[k], fx, fy, fr);
                    Arte.olhos(g, fx, fy, fr * 0.5f, fr * 0.17f, tempo, k);
                    Arte.sorriso(g, fx, fy + fr * 0.35f, fr * 0.3f, fr * 0.1f);
                }
                g.color(0xFFFFC107);
                Arte.estrela(g, x, y + r * 0.55f, r * 0.13f, tempo * 0.5f);
            }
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
            case BLOCOS: {
                float c = r * 0.26f, base = y + r * 0.35f;
                Blocos.bloco(g, x, base - c * 0.45f, 4, c, Blocos.CORES[Blocos.VERDE]);
                Blocos.bloco(g, x - c * 0.5f, base - c * 1.35f, 2, c, Blocos.CORES[Blocos.VERM]);
                float sai = (0.5f + 0.5f * (float) Math.sin(tempo * 2)) * c * 0.6f;
                Blocos.bloco(g, x + c, base - c * 2.25f - sai, 2, c, Blocos.CORES[Blocos.AMAR]);
                break;
            }
            case CARTAS:
                Cartas.carta(g, Cartas.carta(0, 0, 2), x - r * 0.25f, y + r * 0.05f, r * 0.55f, r * 0.78f, -0.2f);
                Cartas.carta(g, Cartas.carta(0, 2, 3), x + r * 0.25f, y - r * 0.02f + (float) Math.sin(tempo * 2) * r * 0.04f, r * 0.55f, r * 0.78f, 0.15f);
                break;
            case PESCA: {
                g.color(0xFF4FC3F7);
                g.fillOval(x, y + r * 0.45f, r * 0.9f, r * 0.3f);
                float sobe = (0.5f + 0.5f * (float) Math.sin(tempo * 1.5f)) * r * 0.25f;
                g.color(0xCCFFFFFF);
                g.line(x + r * 0.1f, y - r, x + r * 0.1f, y - r * 0.15f - sobe, r * 0.03f);
                g.save();
                g.translate(x + r * 0.1f, y + r * 0.2f - sobe);
                g.rotate(-1.4f);
                Pesca.peixe(g, 0, 0, r * 0.34f, 0xFFFF7043, true, true, tempo);
                g.restore();
                break;
            }
            case ARGOLAS: {
                float hr = r * 0.17f, base = y + r * 0.55f;
                g.color(0xFF8D6E63);
                g.fillRoundRect(x - r * 0.5f, base - hr * 0.4f, r, hr * 0.6f, hr * 0.3f);
                g.color(0xFFD7B98E);
                g.fillRoundRect(x - hr * 0.2f, base - hr * 5.4f, hr * 0.4f, hr * 5.2f, hr * 0.2f);
                for (int k = 0; k < 4; k++)
                    Argolas.argola(g, x, base - hr * 0.4f - (k + 0.5f) * hr, r * (0.85f - 0.16f * k), hr, Argolas.CORES[k]);
                break;
            }
            case BOLO: {
                float bw = r * 1.0f, bh = bw * 0.45f, by = y + r * 0.25f;
                g.color(0xFF8D6E63);
                g.fillRoundRect(x - bw / 2, by - bh * 0.45f, bw, bh * 0.95f, bh * 0.15f);
                g.color(0xFFF8BBD0);
                g.fillOval(x, by - bh * 0.45f, bw / 2, bh * 0.2f);
                for (int j = 0; j < 5; j++) g.fillCircle(x - bw * 0.4f + j * bw * 0.2f, by - bh * 0.32f, bh * 0.1f);
                Bolo.vela(g, x, by - bh * 0.42f, r * 0.45f, 0xFF4D96FF, true, 0, tempo);
                Bolo.cereja(g, x - bw * 0.3f, by - bh * 0.5f, r * 0.35f);
                Bolo.cereja(g, x + bw * 0.3f, by - bh * 0.5f, r * 0.35f);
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

    /** A mão de ajuda só aparece nos menus, com a criança parada há DICA s; dentro dos jogos nunca. */
    boolean dicaVisivel() { return ecra == CASA && parado > DICA && proximo < 0 && !premios.ativo() && seguraId < 0; }

    private void renderDica(Gfx g) {
        float[] p;
        if (ecra == CASA && categoria < 0) {
            int i = (int) ((parado - DICA) / 2.2f) % CATEGORIAS;
            if (novidade()) i = BRINCAR;
            float[] c = icone(i);
            p = new float[]{c[0], c[1]};
        } else {
            int k = (int) ((parado - DICA) / 2.2f) % POR_CATEGORIA;
            if (novidade() && categoria == BRINCAR) k = CADERNETA - 1;
            float[] c = iconeJogo(k);
            p = new float[]{c[0], c[1]};
        }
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
