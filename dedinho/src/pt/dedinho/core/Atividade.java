package pt.dedinho.core;

import pt.setorzero.core.Gfx;

/** Uma brincadeira (balões, pintar, xilofone, animais). Coordenadas em píxeis do ecrã; d.u = 1% do lado menor. */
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
}
