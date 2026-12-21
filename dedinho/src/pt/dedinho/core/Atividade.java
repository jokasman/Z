package pt.dedinho.core;

import pt.setorzero.core.Gfx;

/** Uma brincadeira (balões, pintar, xilofone, animais, formas...). Coordenadas em píxeis; d.u = 1% do lado menor. */
abstract class Atividade {
    final Dedinho d;

    Atividade(Dedinho d) { this.d = d; }

    /** Chamado sempre que se entra nesta brincadeira a partir do menu. */
    void entrar() { }

    abstract void update(float dt);

    abstract void render(Gfx g);

    void down(int id, float x, float y) { }

    void move(int id, float x, float y) { }

    void up(int id) { }

    // ---------------------------------------------------------------- níveis

    /** Nome do jogo nas chaves da Store (nivel_<jogo>, recorde_<jogo>); null = brincadeira sem níveis. */
    String chave() { return null; }

    /** Último nível (os níveis vão de 0 a maxNivel()). */
    int maxNivel() { return 0; }

    /** Nível guardado (sobrevive a fechar a app), entre 0 e max. */
    int nivel(String jogo, int max) { return Math.max(0, Math.min(max, d.store.get("nivel_" + jogo, 0))); }

    /** Guarda o nível da próxima vez e, se for o mais alto até hoje, também o recorde. */
    void guardarNivel(String jogo, int v) {
        d.store.put("nivel_" + jogo, v);
        if (v > d.store.get("recorde_" + jogo, 0)) d.store.put("recorde_" + jogo, v);
    }

    /** Nível mais alto a que a criança já chegou neste jogo (os antigos só tinham o nível atual). */
    static int recorde(pt.setorzero.core.Store st, String jogo) {
        return Math.max(st.get("recorde_" + jogo, 0), st.get("nivel_" + jogo, 0));
    }

    /**
     * Nível da ronda seguinte: sobe só se a ronda correu bem (`bem`); senão fica. Desce quando a ronda recomeça
     * duas vezes seguidas por erros a mais (`recomeca`). Assim o jogo fica "na medida certa", sem dizer que perdeu.
     */
    static int ajustar(int nivel, int max, int erros, int pecas) {
        return bem(erros, pecas) ? Math.min(max, nivel + 1) : nivel;
    }

    // ---------------------------------------------------------------- erros

    /** Segundos depois de um erro em que os toques novos não jogam (carregar em tudo deixa de compensar). */
    static final float PAUSA = 1.5f;

    /** Ronda bem feita (festa, presente e nível acima): no máximo meio erro por peça (pelo menos um). */
    static boolean bem(int erros, int pecas) { return erros <= Math.max(1, pecas / 2); }

    /** Erros a mais: com mais de um erro por peça a ronda recomeça. */
    static boolean demais(int erros, int pecas) { return erros > pecas; }

    /** Tempo que falta da pausa depois de um erro. */
    float pausa;
    /** A ronda recomeça quando a pausa acabar. */
    boolean recomecar;
    /** Rondas seguidas que recomeçaram (à segunda, o nível desce). */
    int recomecos;

    /** Ao entrar no jogo: sem pausa nem recomeços pendentes. */
    void limparErros() {
        pausa = 0;
        recomecar = false;
        recomecos = 0;
    }

    /**
     * Um erro (erros já contado): "oh-oh" e pausa sem jogar; com erros a mais, a ronda recomeça no fim da pausa.
     * pecas = peças ou perguntas da ronda.
     */
    void errou(int erros, int pecas) {
        d.tocar(Som.OPS, 0.7f, 1);
        pausa = PAUSA;
        if (demais(erros, pecas)) recomecar = true;
    }

    /** Conta a pausa e, quando acaba, recomeça a ronda se for preciso (chamado pelo Dedinho antes de update). */
    void passo(float dt) {
        pausa = Math.max(0, pausa - dt);
        if (pausa > 0 || !recomecar) return;
        recomecar = false;
        recomecos++;
        boolean desce = recomecos >= 2;
        if (desce) recomecos = 0;
        d.recomeco();
        recomeca(desce);
    }

    /** A ronda começa outra vez, com peças novas (desce = um nível abaixo, a guardar). Só nos jogos com erros. */
    void recomeca(boolean desce) { }

    /** Um nível abaixo, guardado (o recorde fica). */
    int descer(String jogo, int nivel) {
        int v = Math.max(0, nivel - 1);
        guardarNivel(jogo, v);
        return v;
    }

    /**
     * Fim de uma ronda: festa e presente (pontos, atraso) só se correu bem; senão só um "pronto" calmo.
     * Devolve se correu bem.
     */
    boolean fimRonda(int erros, int pecas, float pontos, float atraso) {
        recomecos = 0;
        if (bem(erros, pecas)) {
            d.festa();
            d.premio(pontos, atraso);
            return true;
        }
        d.pronto();
        return false;
    }

    static float suave(float t) {
        t = Math.max(0, Math.min(1, t));
        return t * t * (3 - 2 * t);
    }
}
