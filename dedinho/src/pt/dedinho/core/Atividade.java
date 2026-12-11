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

    /** Para onde aponta a mão de ajuda: {x, y} (tocar) ou {x, y, 1} (arrastar); null = nada. */
    float[] dica() { return null; }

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
     * Nível da ronda seguinte: sobe se a criança errou pouco (até um erro por peça), desce se errou muito (mais de
     * dois por peça). Assim o jogo fica sempre "na medida certa", sem nunca dizer que perdeu.
     */
    static int ajustar(int nivel, int max, int erros, int pecas) {
        if (erros <= pecas) return Math.min(max, nivel + 1);
        if (erros > 2 * pecas) return Math.max(0, nivel - 1);
        return nivel;
    }

    static float suave(float t) {
        t = Math.max(0, Math.min(1, t));
        return t * t * (3 - 2 * t);
    }
}
