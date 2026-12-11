package pt.dedinho.core;

/** Sons do Dedinho (gerados por código em Sintese). */
public interface Som {
    /** Notas do xilofone: NOTA + 0..7 (escala pentatónica de dó, soa sempre bem). */
    int NOTA = 0;
    int POP = 8, BRILHO = 9, TOQUE = 10, FOLHAS = 11, VIVA = 12,
        GATO = 13, CAO = 14, PINTO = 15, SAPO = 16, PORCO = 17, VACA = 18,
        CERTO = 19, OPS = 20, VIRA = 21,
        RATO = 22, MACACO = 23, LEAO = 24, PATO = 25, COELHO = 26, URSO = 27, NHAM = 28, PRESENTE = 29,
        CLIQUE = 30, SPLASH = 31, DING = 32, SOPRO = 33, MEXE = 34;
    int COUNT = 35;

    /** Toca um som; rate entre 0,5 e 2 muda a altura (1 = normal). */
    void play(int id, float vol, float rate);

    Som NADA = new Som() {
        public void play(int id, float vol, float rate) { }
    };
}
