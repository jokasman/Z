package pt.dedinho.core;

/** Sons do Dedinho (gerados por código em Sintese). */
public interface Som {
    /** Notas do xilofone: NOTA + 0..7 (escala pentatónica de dó, soa sempre bem). */
    int NOTA = 0;
    int POP = 8, BRILHO = 9, TOQUE = 10, FOLHAS = 11, VIVA = 12,
        GATO = 13, CAO = 14, PINTO = 15, SAPO = 16, PORCO = 17, VACA = 18,
        CERTO = 19, OPS = 20, VIRA = 21;
    int COUNT = 22;

    /** Toca um som; rate entre 0,5 e 2 muda a altura (1 = normal). */
    void play(int id, float vol, float rate);

    Som NADA = new Som() {
        public void play(int id, float vol, float rate) { }
    };
}
