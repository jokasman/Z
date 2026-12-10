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

    // ---------------------------------------------------------------- níveis dos jogos de pensar

    /** Nível guardado (sobrevive a fechar a app), entre 0 e max. */
    int nivel(String jogo, int max) { return Math.max(0, Math.min(max, d.store.get("nivel_" + jogo, 0))); }

    void guardarNivel(String jogo, int v) { d.store.put("nivel_" + jogo, v); }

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
