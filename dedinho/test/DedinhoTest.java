package pt.dedinho.core;

import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.Random;

import pt.setorzero.core.DesktopGfx;
import pt.setorzero.core.Store;

/** Testes do Dedinho no computador (sem Android). Termina com "ALL PASS". */
public final class DedinhoTest {
    static int falhas;

    /** Som que só regista o que foi tocado. */
    static final class Gravador implements Som {
        final ArrayList<Integer> ids = new ArrayList<>();
        public void play(int id, float vol, float rate) {
            check(id >= 0 && id < COUNT, "id de som válido " + id);
            check(vol > 0 && vol <= 1, "volume entre 0 e 1");
            check(rate >= 0.5f && rate <= 2, "rate entre 0,5 e 2");
            ids.add(id);
        }
        int conta(int id) { int n = 0; for (int i : ids) if (i == id) n++; return n; }
    }

    static void check(boolean ok, String msg) {
        if (!ok) {
            falhas++;
            System.out.println("FALHOU: " + msg);
        }
    }

    static void passar(Dedinho d, float s) { for (float t = 0; t < s; t += 1 / 60f) d.update(1 / 60f); }

    static void tocar(Dedinho d, float x, float y) {
        d.pointerDown(0, x, y);
        d.update(1 / 60f);
        d.pointerUp(0, x, y);
    }

    static Dedinho novo(Gravador g, int w, int h) { return novo(g, w, h, new Store.Memory()); }

    /** Nos testes de cada brincadeira não caem presentes (tapariam o ecrã): os pontos começam muito negativos. */
    static Dedinho novo(Gravador g, int w, int h, Store st) {
        if (st.get("premio_pontos", 0) == 0) st.put("premio_pontos", -100000000);
        Dedinho d = new Dedinho(g, st);
        d.resize(w, h);
        return d;
    }

    static void arrastar(Dedinho d, float x1, float y1, float x2, float y2) {
        d.pointerDown(0, x1, y1);
        for (int k = 1; k <= 10; k++) {
            d.pointerMove(0, x1 + (x2 - x1) * k / 10, y1 + (y2 - y1) * k / 10);
            d.update(1 / 60f);
        }
        d.pointerUp(0, x2, y2);
        d.update(1 / 60f);
    }

    /** Do menu (ecrã principal ou outra categoria) até ao jogo: toca na categoria e depois no jogo. */
    static void entrar(Dedinho d, int ecra) {
        int cat = Dedinho.categoriaDe(ecra);
        if (d.ecra() != Dedinho.CASA) { d.back(); passar(d, 0.1f); }
        if (d.categoria() >= 0 && d.categoria() != cat) { tocar(d, d.botaoX(), d.botaoY()); passar(d, 0.4f); }
        if (d.categoria() < 0) {
            float[] c = d.icone(cat);
            tocar(d, c[0], c[1]);
            passar(d, 0.6f);
        }
        check(d.categoria() == cat, "a categoria " + cat + " abre (está em " + d.categoria() + ")");
        float[] c = d.iconeJogo((ecra - 1) % Dedinho.POR_CATEGORIA);
        tocar(d, c[0], c[1]);
        passar(d, 0.6f);
        check(d.ecra() == ecra, "o desenho do jogo " + ecra + " abre o jogo " + ecra + " (está em " + d.ecra() + ")");
    }

    static void render(Dedinho d, int w, int h) {
        BufferedImage img = new BufferedImage(Math.max(1, w), Math.max(1, h), BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = img.createGraphics();
        d.render(new DesktopGfx(g2));
        g2.dispose();
    }

    static void sons() {
        for (int id = 0; id < Som.COUNT; id++) {
            float[] s = Sintese.amostras(id);
            float pico = 0;
            boolean finito = true;
            for (float v : s) {
                if (Float.isNaN(v) || Float.isInfinite(v)) finito = false;
                pico = Math.max(pico, Math.abs(v));
            }
            check(finito, "som " + id + " sem NaN");
            check(s.length > 1000 && s.length < Sintese.RATE * 2, "som " + id + " com duração razoável");
            check(pico > 0.1f && pico <= 0.95f, "som " + id + " audível e sem saturar (pico " + pico + ")");
            check(Math.abs(s[0]) < 0.01f && Math.abs(s[s.length - 1]) < 0.01f, "som " + id + " começa e acaba em silêncio");
            byte[] wav = Sintese.wav(id);
            check(wav.length == 44 + s.length * 2 && wav[0] == 'R' && wav[8] == 'W', "som " + id + " em WAV");
        }
    }

    static void menu() {
        Gravador g = new Gravador();
        Dedinho d = novo(g, 1280, 720);
        for (int e = 1; e <= Dedinho.JOGOS; e++) {
            entrar(d, e);
            tocar(d, d.botaoX(), d.botaoY());
            passar(d, 0.4f);
            check(d.ecra() == Dedinho.CASA && d.categoria() == Dedinho.categoriaDe(e), "o botão da casa volta à categoria do jogo");
            if (e % Dedinho.POR_CATEGORIA == 0) {
                tocar(d, d.botaoX(), d.botaoY());
                passar(d, 0.4f);
                check(d.categoria() == -1, "na categoria, o botão da casa volta ao ecrã principal");
            }
        }
        check(g.conta(Som.VIVA) >= Dedinho.JOGOS, "entrar numa brincadeira faz festa");
        // os 3 desenhos do ecrã principal e os 5 de cada categoria cabem no ecrã, deitado e ao alto, sem se tocarem
        for (int[] t : new int[][]{{1280, 720}, {2400, 1080}, {720, 1280}}) {
            d.resize(t[0], t[1]);
            for (int m = 0; m < 2; m++) {
                int n = m == 0 ? Dedinho.CATEGORIAS : Dedinho.POR_CATEGORIA;
                String nome = m == 0 ? "categoria " : "jogo ";
                for (int i = 0; i < n; i++) {
                    float[] c = m == 0 ? d.icone(i) : d.iconeJogo(i);
                    check(c[0] - c[2] >= 0 && c[0] + c[2] <= t[0] && c[1] - c[2] >= 0 && c[1] + c[2] <= t[1], nome + i + " dentro do ecrã " + t[0] + "x" + t[1]);
                    check(c[2] > Math.min(t[0], t[1]) * 0.12f, nome + i + " grande para um dedo pequeno");
                    if (m == 1) check(Dedinho.dist(c[0], c[1], d.botaoX(), d.botaoY()) > c[2] + d.botaoR(), nome + i + " longe do botão da casa");
                    for (int j = 0; j < i; j++) {
                        float[] o = m == 0 ? d.icone(j) : d.iconeJogo(j);
                        check(Dedinho.dist(c[0], c[1], o[0], o[1]) > (c[2] + o[2]) * 1.1f, nome + j + " e " + i + " separados");
                    }
                }
            }
        }
        // um toque fora dos desenhos não muda de ecrã, mas tem resposta
        int antes = g.ids.size();
        d.resize(1280, 720);
        tocar(d, 640, 40);
        passar(d, 1);
        check(d.ecra() == Dedinho.CASA && d.categoria() == -1 && g.ids.size() > antes, "toque no vazio dá som e fica no menu");
    }

    static void voltar() {
        Dedinho d = novo(new Gravador(), 1280, 720);
        entrar(d, Dedinho.PINTAR);
        check(d.back() && d.ecra() == Dedinho.CASA && d.categoria() == Dedinho.BRINCAR, "voltar num jogo leva à sua categoria");
        check(d.back() && d.categoria() == -1, "voltar na categoria leva ao ecrã principal");
        passar(d, 3);
        check(d.back(), "primeiro voltar no menu não sai");
        passar(d, 0.5f);
        check(!d.back(), "segundo voltar seguido sai");
        passar(d, 3);
        check(d.back(), "voltar muito depois não sai");
    }

    static void baloes() {
        Gravador g = new Gravador();
        Dedinho d = novo(g, 1280, 720);
        entrar(d, Dedinho.BALOES);
        Baloes b = (Baloes) d.atividade(Dedinho.BALOES);
        check(b.n >= 3, "começa logo com balões no ecrã");
        passar(d, 4);
        check(b.n >= 4, "vão nascendo balões (" + b.n + ")");
        int alvo = 0;
        for (int k = 0; k < 30; k++) {
            int melhor = -1;
            for (int i = 0; i < b.n; i++) if (b.y[i] > 0 && b.y[i] < 720 && (melhor < 0 || b.y[i] > b.y[melhor])) melhor = i;
            if (melhor < 0) { passar(d, 0.5f); continue; }
            // toque um pouco ao lado do centro: deve rebentar na mesma (dedos de criança)
            tocar(d, b.bx(melhor) + b.r[melhor] * 0.9f, b.y[melhor]);
            alvo++;
            passar(d, 0.2f);
        }
        check(b.rebentados == alvo, "cada toque num balão rebenta-o (" + b.rebentados + "/" + alvo + ")");
        check(g.conta(Som.POP) == alvo, "cada balão faz pop");
        check(b.nascidos >= 9, "aparecem balões dourados de vez em quando");
        passar(d, 60);
        check(b.n <= b.quantos() && b.n > 0, "número de balões limitado");
    }

    static void pintar() {
        Gravador g = new Gravador();
        Dedinho d = novo(g, 1280, 720);
        entrar(d, Dedinho.PINTAR);
        Pintar p = (Pintar) d.atividade(Dedinho.PINTAR);
        d.pointerDown(0, 200, 300);
        d.pointerDown(1, 300, 500);
        for (int i = 0; i < 200; i++) {
            d.pointerMove(0, 200 + i * 4, 300 + (float) Math.sin(i * 0.1) * 100);
            d.pointerMove(1, 300 + i * 3, 500);
            d.update(1 / 60f);
        }
        d.pointerUp(0, 0, 0);
        d.pointerUp(1, 0, 0);
        check(p.n > 100, "arrastar deixa traço (" + p.n + ")");
        check(p.cn == 2, "cada dedo deixa um carimbo");
        check(p.notas > 10, "o traço faz música (" + p.notas + ")");
        int n = p.n;
        d.pointerMove(0, 900, 100);
        check(p.n == n, "dedo levantado não pinta");
        passar(d, Pintar.VIVE + Pintar.SOME + 1);
        check(p.n == 0 && p.cn == 0, "o desenho desaparece sozinho");
        // muitos traços: o limite não rebenta
        d.pointerDown(2, 0, 0);
        for (int i = 0; i < Pintar.MAX + 500; i++) d.pointerMove(2, (i % 2) * 400, (i % 3) * 200);
        check(p.n == Pintar.MAX, "traços limitados a " + Pintar.MAX);
    }

    static void xilofone() {
        Gravador g = new Gravador();
        Dedinho d = novo(g, 1280, 720);
        entrar(d, Dedinho.XILOFONE);
        Xilofone x = (Xilofone) d.atividade(Dedinho.XILOFONE);
        g.ids.clear();
        float y = x.cy();
        d.pointerDown(0, x.x0() + 2, y);
        for (float px = x.x0(); px < 1280; px += 5) d.pointerMove(0, px, y);
        d.pointerUp(0, 0, 0);
        boolean ordem = true;
        int k = 0;
        for (int id : g.ids) if (id >= Som.NOTA && id < Som.NOTA + 8) { if (id != Som.NOTA + k) ordem = false; k++; }
        check(k == 8 && ordem, "arrastar da esquerda para a direita toca a escala (" + g.ids + ")");
        for (int i = 0; i < 8; i++) check(x.tocadas[i] == 1, "lâmina " + i + " tocou uma vez");
        // cada lâmina por toque, mesmo na ponta de cima e de baixo
        for (int i = 0; i < 8; i++) {
            tocar(d, x.centro(i), y - x.altura(i) / 2 + 3);
            tocar(d, x.centro(i), y + x.altura(i) / 2 - 3);
        }
        for (int i = 0; i < 8; i++) check(x.tocadas[i] == 3, "lâmina " + i + " responde em toda a altura");
    }

    static void animais() {
        for (int w : new int[]{1280, 720}) {
            int h = w == 1280 ? 720 : 1280;
            Gravador g = new Gravador();
            Dedinho d = novo(g, w, h);
            entrar(d, Dedinho.ANIMAIS);
            Animais a = (Animais) d.atividade(Dedinho.ANIMAIS);
            int n = a.quantos();
            for (int i = 0; i < n; i++)
                for (int j = i + 1; j < n; j++) check(a.tipo[i] != a.tipo[j], "animais diferentes em cada arbusto");
            g.ids.clear();
            for (int i = 0; i < n; i++) tocar(d, a.bx(i), a.by());
            passar(d, 0.6f);
            int vozes = 0;
            for (int id : g.ids) if (Arte.ehVoz(id)) vozes++;
            check(vozes == n, "cada arbusto tocado faz falar um animal (" + vozes + "/" + n + ", " + w + "x" + h + ")");
            for (int i = 0; i < n; i++) check(a.p[i] > 0.8f, "o animal " + i + " espreita");
            // tocar no animal à vista faz falar outra vez
            tocar(d, a.bx(0), a.ay(0));
            passar(d, 0.1f);
            int depois = 0;
            for (int id : g.ids) if (Arte.ehVoz(id)) depois++;
            check(depois == n + 1, "tocar no animal à vista repete o som");
            passar(d, 6);
            for (int i = 0; i < n; i++) check(a.p[i] < 0.05f, "o animal " + i + " volta a esconder-se");
            // todos os animais aparecem ao fim de muitas voltas
            boolean[] visto = new boolean[Arte.ANIMAIS];
            for (int r = 0; r < 40; r++) {
                for (int i = 0; i < n; i++) { visto[a.tipo[i]] = true; tocar(d, a.bx(i), a.by()); }
                passar(d, 6);
            }
            for (int k = 0; k < Arte.ANIMAIS; k++) check(visto[k], "o animal " + k + " aparece");
        }
    }

    static void dicas() {
        for (int e = 1; e <= Dedinho.JOGOS; e++) {
            Dedinho d = novo(new Gravador(), 1280, 720);
            entrar(d, e);
            passar(d, Dedinho.DICA + 1);
            float[] p = d.atividade(e).dica();
            if (e != Dedinho.BALOES && e != Dedinho.CADERNETA) check(p != null, "o jogo " + e + " mostra a mão de ajuda");
            if (p != null) check(p[0] >= 0 && p[0] <= 1280 && p[1] >= 0 && p[1] <= 720, "a mão de ajuda fica dentro do ecrã");
            render(d, 1280, 720);
        }
    }

    static boolean perto(float a, float b, float tol) { return Math.abs(a - b) < tol; }

    static void formas() {
        Gravador g = new Gravador();
        Store st = new Store.Memory();
        Dedinho d = novo(g, 1280, 720, st);
        entrar(d, Dedinho.FORMAS);
        Formas f = (Formas) d.atividade(Dedinho.FORMAS);
        for (int nivel = 0; nivel <= 3; nivel++) {
            passar(d, 1);
            check(f.n == 2 + Math.min(nivel, 3), "formas: " + (2 + nivel) + " peças no nível " + nivel + " (" + f.n + ")");
            for (int i = 0; i < f.n; i++) {
                check(f.casa[i] != f.buraco[i] || f.n == 1, "formas: a peça " + i + " não começa por baixo do seu buraco");
                for (int j = 0; j < i; j++) check(f.tipo[i] != f.tipo[j] && f.cor[i] != f.cor[j], "formas diferentes e cores diferentes");
            }
            // buraco errado: oh-oh e a peça volta para baixo
            int ops = g.conta(Som.OPS), outro = (f.buraco[0] + 1) % f.n;
            arrastar(d, f.x[0], f.y[0], f.buracoX(outro), f.buracoY());
            check(!f.posta[0] && g.conta(Som.OPS) == ops + 1, "formas: buraco errado não encaixa e diz oh-oh");
            passar(d, 1);
            check(perto(f.x[0], f.casaX(0), 3) && perto(f.y[0], f.casaY(), 3), "formas: a peça volta ao sítio");
            // largar no meio do nada: volta sem oh-oh
            arrastar(d, f.x[0], f.y[0], 640, 600);
            check(!f.posta[0] && g.conta(Som.OPS) == ops + 1, "formas: largar fora dos buracos não conta como erro");
            passar(d, 1);
            int certos = g.conta(Som.CERTO);
            for (int i = 0; i < f.n; i++) {
                // largar perto (não exatamente em cima) também encaixa
                arrastar(d, f.x[i], f.y[i], f.buracoX(f.buraco[i]) + f.r() * 0.8f, f.buracoY() - f.r() * 0.6f);
                check(f.posta[i], "formas: a peça " + i + " encaixa no seu buraco");
            }
            check(g.conta(Som.CERTO) == certos + f.n && f.festa > 0, "formas: cada peça certa faz som e no fim há festa");
            passar(d, 3);
            check(st.get("nivel_formas", 0) == Math.min(3, nivel + 1), "formas: sobe de nível com poucos erros");
        }
        // muitos erros fazem descer um nível
        passar(d, 1);
        for (int e = 0; e < 2 * f.n + 1; e++) {
            int outro = (f.buraco[0] + 1) % f.n;
            arrastar(d, f.x[0], f.y[0], f.buracoX(outro), f.buracoY());
            passar(d, 1);
        }
        for (int i = 0; i < f.n; i++) arrastar(d, f.x[i], f.y[i], f.buracoX(f.buraco[i]), f.buracoY());
        passar(d, 3);
        check(st.get("nivel_formas", 0) == 2 && f.n == 4, "formas: com muitos erros desce um nível");
        // o nível fica guardado
        Dedinho d2 = novo(new Gravador(), 1280, 720, st);
        entrar(d2, Dedinho.FORMAS);
        check(((Formas) d2.atividade(Dedinho.FORMAS)).n == 4, "formas: o nível fica guardado para a próxima vez");
    }

    static void pares() {
        Gravador g = new Gravador();
        Store st = new Store.Memory();
        Dedinho d = novo(g, 1280, 720, st);
        entrar(d, Dedinho.PARES);
        Pares p = (Pares) d.atividade(Dedinho.PARES);
        for (int nivel = 0; nivel <= 3; nivel++) {
            check(p.n == Pares.PARES[nivel] * 2, "pares: " + Pares.PARES[nivel] + " pares no nível " + nivel);
            for (int i = 0; i < p.n; i++) {
                int iguais = 0;
                for (int j = 0; j < p.n; j++) if (p.animal[j] == p.animal[i]) iguais++;
                check(iguais == 2, "pares: cada animal aparece duas vezes");
                check(p.cx(i) - p.cw() / 2 >= 0 && p.cx(i) + p.cw() / 2 <= 1280 && p.cy(i) - p.ch() / 2 >= 0 && p.cy(i) + p.ch() / 2 <= 720, "pares: carta dentro do ecrã");
                check(Dedinho.dist(p.cx(i), p.cy(i), d.botaoX(), d.botaoY()) > d.botaoR() + p.cw() * 0.5f, "pares: carta longe do botão da casa");
            }
            // duas diferentes: viram-se e voltam para baixo
            int a = 0, b = 1;
            while (p.animal[b] == p.animal[a]) b++;
            tocar(d, p.cx(a), p.cy(a));
            tocar(d, p.cx(b), p.cy(b));
            check(p.estado[a] == Pares.CIMA && p.estado[b] == Pares.CIMA, "pares: duas cartas viradas");
            passar(d, 1.5f);
            check(p.estado[a] == Pares.BAIXO && p.estado[b] == Pares.BAIXO, "pares: diferentes voltam a virar-se");
            // uma terceira carta enquanto se espera: fecha as duas e abre a nova
            tocar(d, p.cx(a), p.cy(a));
            tocar(d, p.cx(b), p.cy(b));
            int c = 0;
            while (c == a || c == b) c++;
            tocar(d, p.cx(c), p.cy(c));
            check(p.estado[c] == Pares.CIMA && p.estado[a] == Pares.BAIXO && p.estado[b] == Pares.BAIXO, "pares: tocar noutra carta não espera");
            passar(d, 0.5f);
            if (p.estado[c] == Pares.CIMA) tocar(d, p.cx(c), p.cy(c));
            p.fechar();
            int certos = g.conta(Som.CERTO);
            for (int i = 0; i < p.n; i++) {
                if (p.estado[i] == Pares.FEITO) continue;
                int j = i + 1;
                while (p.animal[j] != p.animal[i]) j++;
                tocar(d, p.cx(i), p.cy(i));
                tocar(d, p.cx(j), p.cy(j));
                check(p.estado[i] == Pares.FEITO && p.estado[j] == Pares.FEITO, "pares: duas iguais ficam abertas");
            }
            passar(d, 0.6f);
            check(g.conta(Som.CERTO) == certos + p.n / 2, "pares: cada par faz som");
            passar(d, 4);
        }
        check(st.get("nivel_pares", 0) == 3, "pares: chega ao último nível");
    }

    static void sombras() {
        Gravador g = new Gravador();
        Store st = new Store.Memory();
        Dedinho d = novo(g, 1280, 720, st);
        entrar(d, Dedinho.SOMBRAS);
        Sombras s = (Sombras) d.atividade(Dedinho.SOMBRAS);
        for (int nivel = 0; nivel <= 3; nivel++) {
            for (int q = 0; q < Sombras.PERGUNTAS; q++) {
                check(s.k == Math.min(4, 2 + nivel), "sombras: " + s.k + " sombras no nível " + nivel);
                check(s.opcao[s.certo] == s.alvo, "sombras: a sombra certa é do animal");
                for (int i = 0; i < s.k; i++) {
                    for (int j = 0; j < i; j++) check(!Sombras.parecidos(s.opcao[i], s.opcao[j]), "sombras: sombras todas diferentes (e nunca gato com porco)");
                    for (int j = 0; j < i; j++) check(Dedinho.dist(s.sx(i), s.sy(i), s.sx(j), s.sy(j)) > s.sombraS() * 3, "sombras: sombras bem separadas");
                    check(s.sx(i) + s.sombraS() * 1.5f <= 1280 && s.sy(i) + s.sombraS() * 1.5f <= 720 && s.sy(i) - s.sombraS() * 1.5f >= 0, "sombras: sombra dentro do ecrã");
                }
                int errada = (s.certo + 1) % s.k, ops = g.conta(Som.OPS), p0 = s.pergunta;
                tocar(d, s.sx(errada), s.sy(errada));
                check(g.conta(Som.OPS) == ops + 1 && s.resolvido == 0, "sombras: sombra errada diz oh-oh");
                passar(d, 0.7f);
                tocar(d, s.sx(s.certo), s.sy(s.certo));
                check(s.resolvido > 0, "sombras: sombra certa resolve");
                tocar(d, s.sx(s.certo), s.sy(s.certo));
                passar(d, Sombras.RESOLVE + 0.1f);
                check(s.pergunta == p0 + 1 || s.festa > 0, "sombras: passa à pergunta seguinte");
            }
            check(s.festa > 0, "sombras: festa ao fim de 4 perguntas");
            passar(d, 3);
            check(st.get("nivel_sombras", 0) == Math.min(3, nivel + 1), "sombras: sobe de nível");
        }
    }

    static void puzzle() {
        Gravador g = new Gravador();
        Store st = new Store.Memory();
        Dedinho d = novo(g, 1280, 720, st);
        entrar(d, Dedinho.PUZZLE);
        Puzzle p = (Puzzle) d.atividade(Dedinho.PUZZLE);
        int[] pecas = {2, 3, 4, 6};
        for (int nivel = 0; nivel <= 3; nivel++) {
            passar(d, 1);
            check(p.n == pecas[nivel], "puzzle: " + pecas[nivel] + " peças no nível " + nivel + " (" + p.n + ")");
            check(p.bx() > d.botaoX() + d.botaoR(), "puzzle: tabuleiro longe do botão da casa");
            for (int i = 0; i < p.n; i++) {
                float hw = p.pw() * p.esc[i] / 2, hh = p.ph() * p.esc[i] / 2;
                check(p.x[i] - hw >= 0 && p.x[i] + hw <= 1280 && p.y[i] - hh >= 0 && p.y[i] + hh <= 720, "puzzle: peça " + i + " dentro do ecrã");
                check(p.x[i] - hw > p.bx() + p.bw(), "puzzle: peça " + i + " começa fora do tabuleiro");
            }
            // lugar errado: oh-oh e volta para o lado
            int i0 = p.ordem[p.n - 1], outro = (i0 + 1) % p.n, ops = g.conta(Som.OPS);
            float rx = p.rx[i0];
            arrastar(d, p.x[i0], p.y[i0], p.lugarX(outro), p.lugarY(outro));
            check(!p.posta[i0] && g.conta(Som.OPS) == ops + 1, "puzzle: lugar errado diz oh-oh");
            passar(d, 1);
            check(perto(p.x[i0], rx, 3), "puzzle: a peça volta para o lado");
            int certos = g.conta(Som.CERTO);
            for (int k = 0; k < 20; k++) {
                int i = -1;
                for (int j = p.n - 1; j >= 0 && i < 0; j--) if (!p.posta[p.ordem[j]]) i = p.ordem[j];
                if (i < 0) break;
                arrastar(d, p.x[i], p.y[i], p.lugarX(i) + p.pw() * 0.2f, p.lugarY(i) - p.ph() * 0.15f);
                check(p.posta[i], "puzzle: a peça " + i + " encaixa no seu lugar");
            }
            check(g.conta(Som.CERTO) == certos + p.n && p.festa > 0, "puzzle: todas as peças e festa");
            passar(d, 3.5f);
            check(st.get("nivel_puzzle", 0) == Math.min(3, nivel + 1), "puzzle: sobe de nível");
        }
    }

    /** Modo canção do xilofone: a lâmina acesa mostra a nota seguinte; no fim há festa e depois outra canção. */
    static void cancoes() {
        Gravador g = new Gravador();
        Dedinho d = novo(g, 1280, 720);
        entrar(d, Dedinho.XILOFONE);
        Xilofone x = (Xilofone) d.atividade(Dedinho.XILOFONE);
        for (int[] c : Xilofone.CANCOES) for (int n : c) check(n >= 0 && n < Xilofone.N, "nota da canção numa lâmina");
        int c0 = x.cancao;
        check(x.acesa() == Xilofone.CANCOES[c0][0], "a primeira nota da canção está acesa");
        // tocar noutra lâmina soa, mas não faz andar a canção (nada está "errado")
        int outra = (x.acesa() + 3) % Xilofone.N;
        tocar(d, x.centro(outra), x.cy());
        check(x.nota == 0 && x.tocadas[outra] == 1, "outra lâmina toca sem avançar a canção");
        int viva = g.conta(Som.VIVA);
        for (int k = 0; k < Xilofone.CANCOES[c0].length; k++) {
            int i = x.acesa();
            check(i >= 0, "há sempre uma lâmina acesa durante a canção");
            if (i < 0) break;
            tocar(d, x.centro(i), x.cy());
            passar(d, 0.2f);
        }
        check(g.conta(Som.VIVA) == viva + 1 && x.acesa() < 0, "a canção acaba com festa e uma pausa");
        passar(d, Xilofone.PAUSA + 0.1f);
        check(x.cancao == (c0 + 1) % Xilofone.CANCOES.length && x.acesa() == Xilofone.CANCOES[x.cancao][0], "depois vem outra canção");
        passar(d, Dedinho.DICA + 1);
        float[] p = x.dica();
        check(p != null && p[0] == x.centro(x.acesa()), "a mão de ajuda aponta para a lâmina acesa");
    }

    static void comer() {
        for (int w : new int[]{1280, 720}) {
            int h = w == 1280 ? 720 : 1280;
            Gravador g = new Gravador();
            Store st = new Store.Memory();
            Dedinho d = novo(g, w, h, st);
            entrar(d, Dedinho.COMER);
            Comer c = (Comer) d.atividade(Dedinho.COMER);
            for (int ronda = 0; ronda < 3; ronda++) {
                int nivel = c.nivel;
                check(c.k == 2 + nivel, "comer: " + (2 + nivel) + " comidas na mesa no nível " + nivel);
                for (int a = 0; a < Comer.ANIMAIS_RONDA; a++) {
                    passar(d, Comer.T_ENTRA + 0.1f);
                    check(c.estado == Comer.ESPERA, "comer: o animal chega e espera");
                    check(c.certa() >= 0, "comer: a comida do animal está na mesa");
                    for (int i = 0; i < c.k; i++) {
                        for (int j = 0; j < i; j++) check(c.comida[i] != c.comida[j], "comer: comidas diferentes na mesa");
                        float r = c.r();
                        check(c.x[i] - r >= 0 && c.x[i] + r <= w && c.y[i] + r <= h, "comer: comida dentro do ecrã " + w + "x" + h);
                    }
                    check(c.pensaX() + c.pensaR() <= w && c.pensaY() - c.pensaR() >= 0, "comer: balão de pensamento dentro do ecrã");
                    check(c.ax() - c.s() >= 0 && Dedinho.dist(c.ax(), c.ay(), d.botaoX(), d.botaoY()) > c.s() + d.botaoR(),
                        "comer: o animal não fica debaixo do botão da casa");
                    int bicho = c.animal;
                    for (int k = 1; ronda == 1 && k <= 2; k++) {
                        // comida errada: "oh-oh", o animal abana a cabeça e a comida volta para a mesa
                        int e = (c.certa() + k) % c.k;
                        int ops = g.conta(Som.OPS);
                        arrastar(d, c.x[e], c.y[e], c.bocaX(), c.bocaY());
                        check(g.conta(Som.OPS) == ops + 1 && c.abana > 0 && c.estado == Comer.ESPERA, "comer: comida errada faz oh-oh");
                        passar(d, 1);
                        check(perto(c.x[e], c.casaX(e), 2) && perto(c.y[e], c.casaY(), 2), "comer: a comida errada volta para a mesa");
                    }
                    int nham = g.conta(Som.NHAM), vozes = 0;
                    for (int id : g.ids) if (Arte.ehVoz(id)) vozes++;
                    int i = c.certa();
                    arrastar(d, c.x[i], c.y[i], c.bocaX() + c.s() * 0.5f, c.bocaY());
                    check(c.estado == Comer.COME, "comer: a comida certa na boca é comida");
                    passar(d, Comer.T_COME - 0.1f);
                    int vozes2 = 0;
                    for (int id : g.ids) if (Arte.ehVoz(id)) vozes2++;
                    check(g.conta(Som.NHAM) == nham + 3 && vozes2 == vozes + 1, "comer: nham, nham, nham e o animal fala");
                    passar(d, 0.2f + Comer.T_SAI + 0.1f);
                    if (a < Comer.ANIMAIS_RONDA - 1) check(c.animal != bicho, "comer: chega outro animal");
                }
                check(c.festa > 0, "comer: festa no fim da ronda");
                passar(d, 3);
                check(st.get("nivel_comer", 0) == (ronda == 1 ? nivel : Math.min(Comer.MAX_NIVEL, nivel + 1)),
                    "comer: o nível sobe sem erros e mantém-se com dois erros por animal (ronda " + ronda + ")");
            }
            // tocar no animal faz falar; largar a comida longe não conta como erro
            passar(d, Comer.T_ENTRA + 0.1f);
            int vozes = 0;
            for (int id : g.ids) if (Arte.ehVoz(id)) vozes++;
            tocar(d, c.ax(), c.ay() - c.s() * 0.5f);
            int depois = 0;
            for (int id : g.ids) if (Arte.ehVoz(id)) depois++;
            check(depois == vozes + 1, "comer: tocar no animal faz falar");
            int erros = c.erros;
            arrastar(d, c.x[0], c.y[0], w * 0.9f, h * 0.1f);
            check(c.erros == erros && c.estado == Comer.ESPERA, "comer: largar a comida longe não é erro");
        }
    }

    /** Presentes: os pontos de brincar dão um presente que se abre com um toque e deixa um autocolante novo. */
    static void presentes() {
        Gravador g = new Gravador();
        Store st = new Store.Memory();
        Dedinho d = new Dedinho(g, st);
        d.resize(1280, 720);
        entrar(d, Dedinho.FORMAS);
        Formas f = (Formas) d.atividade(Dedinho.FORMAS);
        check(d.premios.limiar() == 8, "o primeiro presente chega depressa");
        d.premio(5);
        passar(d, 2);
        check(!d.premios.ativo(), "ainda não há presente com poucos pontos");
        d.premio(4, 1);
        check(!d.premios.ativo(), "o presente espera pelo fim da festa");
        passar(d, 1.1f);
        check(d.premios.ativo() && g.conta(Som.PRESENTE) == 1, "o presente cai com um som");
        // enquanto o presente está no ecrã, a brincadeira fica parada e os toques vão para ele
        f.y[0] = 100;
        passar(d, Premios.T_CAI + 3);
        check(f.y[0] == 100, "a brincadeira fica parada por baixo do presente");
        check(d.premios.fase == Premios.FECHADO, "o presente fica à espera de um toque");
        int novo = d.premios.atual;
        tocar(d, 50, 600);
        check(d.premios.fase == Premios.ABERTO && d.premios.tem(novo) && d.premios.coletados() == 1, "um toque em qualquer sítio abre o presente");
        check(Math.abs(d.premios.pontos - 1) < 0.01f, "os pontos a mais ficam para o próximo");
        check(d.novidade(), "há um autocolante novo para ver");
        passar(d, Premios.T_ABERTO + Premios.T_VOA + 0.1f);
        check(!d.premios.ativo(), "o autocolante voa para a caderneta");
        passar(d, 0.5f);
        check(perto(f.y[0], f.casaY(), 2), "a brincadeira continua");
        arrastar(d, f.x[0], f.y[0], f.buracoX(f.buraco[0]), f.buracoY());
        check(f.posta[0], "depois do presente, os toques voltam para a brincadeira");
        // os pontos ficam guardados
        Dedinho d2 = new Dedinho(new Gravador(), st);
        check(Math.abs(d2.premios.pontos - 1) < 0.01f && d2.premios.coletados() == 1, "pontos e autocolantes ficam guardados");
        // voltar com o presente fechado: o presente desaparece e volta daqui a pouco (fica na brincadeira)
        d.premio(d.premios.limiar(), 0);
        passar(d, 0.1f);
        check(d.premios.ativo(), "outro presente");
        check(d.back() && d.ecra() == Dedinho.FORMAS && !d.premios.ativo(), "voltar fecha o presente sem sair da brincadeira");
        passar(d, 2);
        check(d.premios.ativo(), "o presente fechado volta a aparecer");
        // colecionar tudo: os presentes dão sempre um autocolante que ainda falta
        for (int n = 0; n < Premios.TOTAL + 3; n++) {
            passar(d, Premios.T_CAI + 0.1f);
            check(d.premios.ativo(), "presente " + n);
            int antes = d.premios.coletados();
            tocar(d, 640, 360);
            int depois = d.premios.coletados();
            check(depois == Math.min(Premios.TOTAL, antes + 1), "cada presente traz um autocolante que falta (" + antes + " -> " + depois + ")");
            passar(d, Premios.T_ABERTO + Premios.T_VOA + 0.1f);
            check(d.premios.limiar() <= 30, "o limiar nunca passa de 30");
            d.premio(d.premios.limiar(), 0);
        }
        check(d.premios.coletados() == Premios.TOTAL, "caderneta cheia");
        render(d, 1280, 720);
        // ganhar pontos a brincar a sério: balões dão presentes
        Gravador g2 = new Gravador();
        Dedinho d3 = new Dedinho(g2, new Store.Memory());
        d3.resize(1280, 720);
        entrar(d3, Dedinho.BALOES);
        Baloes b = (Baloes) d3.atividade(Dedinho.BALOES);
        for (int k = 0; k < 600 && !d3.premios.ativo(); k++) {
            passar(d3, 0.1f);
            for (int i = 0; i < b.n; i++) if (b.y[i] > 0 && b.y[i] < 720) { tocar(d3, b.bx(i), b.y[i]); break; }
        }
        check(d3.premios.ativo() && b.rebentados <= 12, "rebentar balões dá um presente (" + b.rebentados + " balões)");
    }

    static void caderneta() {
        for (int[] t : new int[][]{{1280, 720}, {720, 1280}, {2400, 1080}}) {
            Gravador g = new Gravador();
            Store st = new Store.Memory();
            st.put("auto_" + Arte.GATO, 1);
            st.put("auto_" + (Arte.ANIMAIS + Objetos.FOGUETAO), 1);
            Dedinho d = novo(g, t[0], t[1], st);
            check(d.novidade(), "autocolantes por ver");
            entrar(d, Dedinho.CADERNETA);
            check(!d.novidade(), "ao abrir a caderneta, os autocolantes ficam vistos");
            Caderneta c = (Caderneta) d.atividade(Dedinho.CADERNETA);
            float r = c.r();
            check(r > Math.min(t[0], t[1]) * 0.05f, "autocolantes grandes que cheguem para um dedo");
            for (int i = 0; i < Premios.TOTAL; i++) {
                check(c.cx(i) - r >= 0 && c.cx(i) + r <= t[0] && c.cy(i) - r >= 0 && c.cy(i) + r <= t[1], "autocolante " + i + " dentro do ecrã");
                check(Dedinho.dist(c.cx(i), c.cy(i), d.botaoX(), d.botaoY()) > r + d.botaoR(), "autocolante " + i + " longe do botão da casa");
                for (int j = 0; j < i; j++) check(Dedinho.dist(c.cx(i), c.cy(i), c.cx(j), c.cy(j)) > 2 * r, "autocolantes " + j + " e " + i + " separados");
            }
            g.ids.clear();
            tocar(d, c.cx(Arte.GATO), c.cy(Arte.GATO));
            check(g.conta(Som.GATO) == 1 && c.salto[Arte.GATO] > 0, "tocar no gato da caderneta faz miau");
            tocar(d, c.cx(Arte.CAO), c.cy(Arte.CAO));
            check(g.conta(Som.CAO) == 0 && c.abana[Arte.CAO] > 0 && g.ids.size() == 2, "o cão que falta só abana");
            int f = Arte.ANIMAIS + Objetos.FOGUETAO;
            tocar(d, c.cx(f), c.cy(f));
            check(g.conta(Som.BRILHO) == 1, "um objeto da caderneta brilha");
            passar(d, Dedinho.DICA + 1);
            float[] p = c.dica();
            check(p != null, "a mão de ajuda mostra um autocolante");
            render(d, t[0], t[1]);
        }
    }

    static boolean dentro(float x, float y, float rx, float ry, int w, int h) {
        return x - rx >= 0 && x + rx <= w && y - ry >= 0 && y + ry <= h;
    }

    static void blocos() {
        for (int w : new int[]{1280, 720}) {
            int h = w == 1280 ? 720 : 1280;
            Gravador g = new Gravador();
            Store st = new Store.Memory();
            Dedinho d = novo(g, w, h, st);
            entrar(d, Dedinho.BLOCOS);
            Blocos b = (Blocos) d.atividade(Dedinho.BLOCOS);
            for (int[][][] nivel : Blocos.MODELOS)
                for (int[][] m : nivel) {
                    int larg = 0;
                    for (int j = 1; j < m.length; j++) {
                        larg = Math.max(larg, m[j][0] + m[j][2]);
                        boolean assenta = m[j][1] == 0;
                        for (int k = 1; k < m.length; k++)
                            if (m[k][1] == m[j][1] - 1 && m[k][0] < m[j][0] + m[j][2] && m[j][0] < m[k][0] + m[k][2]) assenta = true;
                        check(assenta, "blocos: cada bloco do modelo assenta noutro");
                    }
                    check(larg <= Blocos.PLACA && m.length - 1 <= Blocos.MAXB, "blocos: o modelo cabe na base");
                }
            for (int ronda = 0; ronda < 5; ronda++) {
                passar(d, 1);
                int nivel = b.nivel;
                check(b.n == Blocos.MODELOS[nivel][b.modelo].length - 1 && b.n >= 2 + Math.min(nivel, 2), "blocos: número de blocos do nível " + nivel);
                float c = b.c();
                for (int i = 0; i < b.n; i++) {
                    check(dentro(b.x[i], b.y[i], b.bw[i] * c * b.esc[i] / 2, c * b.esc[i] * 0.6f, w, h), "blocos: bloco " + i + " na mesa, dentro do ecrã " + w + "x" + h);
                    check(dentro(b.lugarX(i), b.lugarY(i), b.sw[i] * c / 2, c * 0.6f, w, h), "blocos: sítio " + i + " dentro do ecrã");
                }
                float[] k = b.cartao();
                check(k[0] >= 0 && k[1] >= 0 && k[0] + k[2] <= w && k[1] + k[3] <= h, "blocos: desenho do modelo dentro do ecrã");
                check(k[0] > d.botaoX() + d.botaoR() || k[1] > d.botaoY() + d.botaoR(), "blocos: desenho do modelo longe do botão da casa");
                if (ronda == 1) {
                    // bloco errado no sítio livre: "oh-oh" e volta para a mesa
                    int[] p = b.proximo();
                    int errado = -1;
                    for (int i = 0; i < b.n; i++) if (b.bw[i] != b.sw[p[1]] || b.bcor[i] != b.scor[p[1]]) errado = i;
                    if (errado >= 0) {
                        int ops = g.conta(Som.OPS);
                        arrastar(d, b.x[errado], b.y[errado], b.lugarX(p[1]), b.lugarY(p[1]));
                        check(g.conta(Som.OPS) == ops + 1 && b.posta[errado] < 0 && b.erros == 1, "blocos: bloco errado faz oh-oh");
                        passar(d, 1);
                        check(perto(b.y[errado], b.mesaY(errado), 3), "blocos: o bloco errado volta para a mesa");
                    }
                }
                int erros = b.erros, cliques = g.conta(Som.CLIQUE);
                for (int q = 0; q < b.n; q++) {
                    int[] p = b.proximo();
                    check(p != null, "blocos: há sempre um bloco que pode ir para um sítio livre");
                    if (p == null) break;
                    arrastar(d, b.x[p[0]], b.y[p[0]], b.lugarX(p[1]) + c * 0.3f, b.lugarY(p[1]) - c * 0.2f);
                    check(b.posta[p[0]] == p[1], "blocos: o bloco certo encaixa");
                    passar(d, 0.2f);
                }
                check(g.conta(Som.CLIQUE) == cliques + b.n && b.pronto() && b.vivo > 0, "blocos: construção pronta ganha vida");
                for (int f = 0; f < 6; f++) { passar(d, 0.45f); render(d, w, h); }
                check(st.get("nivel_blocos", 0) == Atividade.ajustar(nivel, Blocos.MAX_NIVEL, erros, b.n), "blocos: nível ajustado e guardado");
            }
            check(b.nivel == Blocos.MAX_NIVEL, "blocos: sem erros chega ao último nível");
        }
    }

    static void cartas() {
        for (int w : new int[]{1280, 720}) {
            int h = w == 1280 ? 720 : 1280;
            Gravador g = new Gravador();
            Store st = new Store.Memory();
            Dedinho d = novo(g, w, h, st);
            entrar(d, Dedinho.CARTAS);
            Cartas c = (Cartas) d.atividade(Dedinho.CARTAS);
            int viradas = 0, seguiveis = 0;
            for (int ronda = 0; ronda < 5; ronda++) {
                int nivel = c.nivel;
                passar(d, 1.5f);
                check(c.estado == Cartas.CRIANCA && c.topo() >= 0, "cartas: o amigo vira a primeira carta");
                check(c.maoN == Cartas.MAO[nivel], "cartas: " + Cartas.MAO[nivel] + " cartas na mão no nível " + nivel);
                for (int i = 0; i < c.maoN; i++)
                    check(dentro(c.maoX(i), c.maoY(), c.cw() / 2, c.ch() / 2, w, h), "cartas: carta da mão dentro do ecrã " + w + "x" + h);
                check(dentro(c.monteX(), c.monteY(), c.cw() / 2, c.ch() / 2, w, h) && dentro(c.baralhoX(), c.baralhoY(), c.cw() / 2, c.ch() / 2, w, h), "cartas: monte e baralho dentro do ecrã");
                int erros = 0;
                for (int jog = 0; jog < 40 && c.estado != Cartas.FIM; jog++) {
                    if (c.estado != Cartas.CRIANCA) { passar(d, 0.2f); continue; }
                    viradas++;
                    if (c.servem() > 0) seguiveis++;
                    if (ronda == 2 && erros == 0) {
                        for (int i = 0; i < c.maoN; i++)
                            if (!c.serve(c.mao[i])) {
                                int n = c.maoN, ops = g.conta(Som.OPS);
                                tocar(d, c.mx[i], c.my[i]);
                                check(g.conta(Som.OPS) == ops + 1 && c.maoN == n, "cartas: carta que não serve faz oh-oh e fica na mão");
                                erros++;
                                passar(d, 0.7f);
                                break;
                            }
                    }
                    int n = c.maoN;
                    if (c.servem() > 0) {
                        // a criança que tem carta não tira do baralho
                        tocar(d, c.baralhoX(), c.baralhoY());
                        check(c.maoN == n, "cartas: com carta que serve, o baralho não dá mais");
                        int i = c.primeiraQueServe();
                        if (jog % 2 == 0) tocar(d, c.mx[i], c.my[i]);
                        else arrastar(d, c.mx[i], c.my[i], c.monteX(), c.monteY());
                        check(c.maoN == n - 1, "cartas: a carta que serve vai para o monte");
                    } else {
                        tocar(d, c.baralhoX(), c.baralhoY());
                        check(c.maoN == n + 1 && c.serve(c.mao[c.maoN - 1]), "cartas: sem carta que sirva, o baralho dá uma que serve");
                    }
                    passar(d, 0.4f);
                }
                check(c.estado == Cartas.FIM, "cartas: a mão fica vazia e há festa");
                passar(d, Cartas.T_FIM + 0.1f);
                check(st.get("nivel_cartas", 0) == Atividade.ajustar(nivel, Cartas.MAX_NIVEL, erros, Cartas.MAO[nivel]), "cartas: nível ajustado e guardado");
                render(d, w, h);
            }
            check(seguiveis >= viradas * 0.6f, "cartas: quase sempre há uma carta que serve (" + seguiveis + "/" + viradas + ")");
            // tocar no amigo faz falar
            int vozes = 0;
            for (int id : g.ids) if (Arte.ehVoz(id)) vozes++;
            tocar(d, c.amigoX(), c.amigoY());
            int depois = 0;
            for (int id : g.ids) if (Arte.ehVoz(id)) depois++;
            check(depois == vozes + 1, "cartas: tocar no amigo faz falar");
        }
    }

    static void pesca() {
        for (int w : new int[]{1280, 720}) {
            int h = w == 1280 ? 720 : 1280;
            Gravador g = new Gravador();
            Dedinho d = novo(g, w, h);
            entrar(d, Dedinho.PESCA);
            Pesca p = (Pesca) d.atividade(Dedinho.PESCA);
            check(dentro(p.lagoX(), p.lagoY(), p.lagoRx(), p.lagoRy(), w, h), "pesca: o lago cabe no ecrã " + w + "x" + h);
            check(dentro(p.baldeX(), p.baldeY(), p.tam() * 1.2f, p.tam() * 1.2f, w, h), "pesca: o balde cabe no ecrã");
            for (int volta = 0; volta < 2; volta++) {
                for (int k = 0; k < Pesca.N; k++) {
                    int i = -1;
                    for (int j = 0; j < Pesca.N; j++) if (p.nada[j]) { i = j; break; }
                    check(i >= 0, "pesca: ainda há peixes");
                    if (i < 0) break;
                    tocar(d, p.px(i), p.py(i));
                    check(p.estado == Pesca.DESCE && p.alvo == i, "pesca: tocar num peixe faz descer o anzol");
                    // enquanto o anzol desce, outro peixe tocado só abana
                    int outro = -1;
                    for (int j = 0; j < Pesca.N; j++) if (p.nada[j] && j != i) outro = j;
                    if (outro >= 0) {
                        int n = g.ids.size();
                        tocar(d, p.px(outro), p.py(outro));
                        check(p.alvo == i && g.ids.size() > n, "pesca: outro peixe tocado responde mas o anzol continua");
                    }
                    float tt = 0;
                    while (p.nada[i] && tt < 5) { passar(d, 0.1f); tt += 0.1f; }
                    check(!p.nada[i], "pesca: o peixe fica preso quando abre a boca (" + tt + " s)");
                    passar(d, Pesca.T_SOBE + Pesca.T_BALDE + 0.2f);
                    check(p.estado == Pesca.LIVRE, "pesca: o peixe vai para o balde");
                    render(d, w, h);
                }
                check(p.apanhados == Pesca.N * (volta + 1) && p.novos > 0, "pesca: lago vazio faz festa");
                passar(d, Pesca.T_NOVOS + 0.1f);
                int vivos = 0;
                for (int j = 0; j < Pesca.N; j++) if (p.nada[j]) vivos++;
                check(vivos == Pesca.N && p.noBalde == 0, "pesca: chegam peixes novos");
            }
            int sp = g.conta(Som.SPLASH);
            float[] vazio = null;
            for (int a = 0; a < 16 && vazio == null; a++) {
                float x = p.lagoX() + (float) Math.cos(a * 0.4) * p.lagoRx() * 0.1f, y = p.lagoY() + (float) Math.sin(a * 0.4) * p.lagoRy() * 0.1f;
                boolean livre = true;
                for (int j = 0; j < Pesca.N; j++) if (Dedinho.dist(x, y, p.px(j), p.py(j)) < p.tam() * 2) livre = false;
                if (livre) vazio = new float[]{x, y};
            }
            if (vazio != null) {
                tocar(d, vazio[0], vazio[1]);
                check(g.conta(Som.SPLASH) == sp + 1, "pesca: tocar na água faz chape");
            }
        }
    }

    static void argolas() {
        for (int w : new int[]{1280, 720}) {
            int h = w == 1280 ? 720 : 1280;
            Gravador g = new Gravador();
            Store st = new Store.Memory();
            Dedinho d = novo(g, w, h, st);
            entrar(d, Dedinho.ARGOLAS);
            Argolas a = (Argolas) d.atividade(Dedinho.ARGOLAS);
            for (int ronda = 0; ronda < 5; ronda++) {
                passar(d, 1);
                int nivel = a.nivel;
                check(a.n == 3 + nivel, "argolas: " + (3 + nivel) + " argolas no nível " + nivel);
                for (int i = 0; i < a.n; i++) {
                    check(dentro(a.chaoX(i), a.chaoY(i), a.largura(i) / 2, a.hr(), w, h), "argolas: argola " + i + " dentro do ecrã " + w + "x" + h);
                    if (i > 0) check(a.largura(i) < a.largura(i - 1) * 0.95f, "argolas: cada argola é mais pequena do que a anterior");
                    for (int j = 0; j < i; j++)
                        check(Math.abs(a.chaoX(i) - a.chaoX(j)) > (a.largura(i) + a.largura(j)) / 2 || Math.abs(a.chaoY(i) - a.chaoY(j)) > a.hr() * 1.5f, "argolas: argolas no chão sem se tocarem");
                }
                check(a.pauTopo() > 0 && a.baseY() < h, "argolas: o pau cabe no ecrã");
                int erros = 0;
                if (ronda == 1) {
                    int pequena = a.n - 1, ops = g.conta(Som.OPS);
                    arrastar(d, a.x[pequena], a.y[pequena], a.pauX(), a.pauTopo() - a.hr());
                    check(g.conta(Som.OPS) == ops + 1 && a.ordem[pequena] < 0, "argolas: argola pequena primeiro faz oh-oh");
                    passar(d, 1);
                    check(perto(a.y[pequena], a.chaoY(pequena), 3), "argolas: a argola volta para o chão");
                    erros = 1;
                }
                for (int i = 0; i < a.n; i++) {
                    arrastar(d, a.x[i], a.y[i], a.pauX() + a.hr() * 0.5f, a.pauTopo() - a.hr());
                    check(a.ordem[i] == i, "argolas: a argola " + i + " entra no pau");
                    passar(d, 0.3f);
                }
                check(a.vivo > 0 && a.postas == a.n, "argolas: torre pronta ganha cabeça");
                passar(d, Argolas.VIVO + 0.1f);
                render(d, w, h);
                check(st.get("nivel_argolas", 0) == Atividade.ajustar(nivel, Argolas.MAX_NIVEL, erros, a.n), "argolas: nível ajustado e guardado");
            }
        }
    }

    static void bolo() {
        for (int w : new int[]{1280, 720}) {
            int h = w == 1280 ? 720 : 1280;
            Gravador g = new Gravador();
            Dedinho d = novo(g, w, h);
            entrar(d, Dedinho.BOLO);
            Bolo b = (Bolo) d.atividade(Dedinho.BOLO);
            for (int volta = 0; volta < 2; volta++) {
                passar(d, 1);
                check(b.fase == Bolo.JUNTAR, "bolo: começa por juntar os ingredientes");
                for (int i = 0; i < Bolo.ING; i++)
                    check(dentro(b.ingX(i), b.ingY(), b.tam() * 0.5f, b.tam() * 0.8f, w, h), "bolo: ingrediente dentro do ecrã " + w + "x" + h);
                check(dentro(b.tigX(), b.tigY(), b.tigR(), b.tigR() * 0.3f, w, h), "bolo: tigela dentro do ecrã");
                // largar longe: volta para a mesa
                arrastar(d, b.ix[0], b.iy[0], w * 0.5f, h * 0.05f);
                check(!b.posto[0], "bolo: ingrediente largado longe não entra");
                passar(d, 1);
                for (int i = 0; i < Bolo.ING; i++) {
                    arrastar(d, b.ix[i], b.iy[i], b.tigX(), b.tigY());
                    check(b.posto[i], "bolo: o ingrediente " + i + " entra na tigela");
                }
                check(b.fase == Bolo.MEXER, "bolo: com tudo na tigela, é mexer");
                int mexe = g.conta(Som.MEXE);
                d.pointerDown(0, b.tigX() + b.tigR() * 0.5f, b.tigY());
                for (int k = 1; k <= 200 && b.fase == Bolo.MEXER; k++) {
                    double a = k * 0.15;
                    d.pointerMove(0, b.tigX() + (float) Math.cos(a) * b.tigR() * 0.5f, b.tigY() + (float) Math.sin(a) * b.tigR() * 0.2f);
                    d.update(1 / 60f);
                }
                d.pointerUp(0, 0, 0);
                check(b.fase == Bolo.FORNO && g.conta(Som.MEXE) >= mexe + 8, "bolo: três voltas a mexer e vai ao forno");
                passar(d, 0.6f);
                check(dentro(b.fornoX(), b.fornoY(), b.fornoS(), b.fornoS() * 0.8f, w, h), "bolo: forno dentro do ecrã");
                render(d, w, h);
                tocar(d, b.fornoX(), b.fornoY());
                int ding = g.conta(Som.DING);
                passar(d, Bolo.T_COZE + 0.1f);
                check(b.fase == Bolo.ENFEITAR && g.conta(Som.DING) == ding + 1, "bolo: ding! o bolo sai do forno");
                passar(d, 1);
                check(dentro(b.boloX(), b.boloY(), b.boloW() / 2, b.boloH() / 2, w, h), "bolo: bolo dentro do ecrã");
                for (int i = 0; i < Bolo.ENFEITES; i++) {
                    check(dentro(b.enfX(i), b.enfY(i), b.tam() * 0.3f, b.tam() * 0.5f, w, h), "bolo: enfeite dentro do ecrã");
                    arrastar(d, b.ex[i], b.ey[i], b.boloX() + (i - 2) * b.boloW() * 0.15f, b.boloY() - b.boloH() * 0.45f);
                    check(b.noBolo[i], "bolo: o enfeite " + i + " fica no bolo");
                }
                check(b.fase == Bolo.SOPRAR, "bolo: velas acesas");
                passar(d, 1);
                render(d, w, h);
                for (int i = 0; i < Bolo.VELAS; i++) {
                    tocar(d, b.velaX(i), b.velaY(i));
                    check(!b.acesa[i], "bolo: tocar na chama apaga a vela " + i);
                }
                check(b.fase == Bolo.FESTA, "bolo: velas apagadas, festa");
                passar(d, Bolo.T_FESTA + 0.1f);
            }
            int vozes = 0;
            for (int id : g.ids) if (Arte.ehVoz(id)) vozes++;
            tocar(d, b.animalX(), b.animalY());
            int depois = 0;
            for (int id : g.ids) if (Arte.ehVoz(id)) depois++;
            check(depois == vozes + 1, "bolo: tocar no animal faz falar");
        }
    }

    /** Uma criança a carregar em tudo, com vários dedos e a palma da mão, em vários tamanhos de ecrã. */
    static void caos() {
        Random r = new Random(1);
        int[][] tamanhos = {{1280, 720}, {720, 1280}, {2400, 1080}, {320, 240}, {1, 1}};
        Dedinho d = new Dedinho(new Gravador(), new Store.Memory());
        d.resize(1280, 720);
        boolean[] em = new boolean[10];
        for (int[] t : tamanhos) {
            d.resize(t[0], t[1]);
            for (int i = 0; i < 20000; i++) {
                int id = r.nextInt(10);
                float x = r.nextFloat() * t[0] * 1.1f - t[0] * 0.05f, y = r.nextFloat() * t[1] * 1.1f - t[1] * 0.05f;
                int a = r.nextInt(10);
                if (a < 3) { d.pointerDown(id, x, y); em[id] = true; }
                else if (a < 8) d.pointerMove(id, x, y);
                else if (a < 9) { d.pointerUp(id, x, y); em[id] = false; }
                else if (r.nextInt(50) == 0) d.back();
                else if (r.nextInt(80) == 0) d.pointerCancel();
                d.update(r.nextFloat() * 0.03f);
                if (i % 400 == 0) render(d, Math.min(t[0], 640), Math.min(t[1], 640));
                check(d.fx.n <= Particulas.MAX, "partículas limitadas");
            }
        }
        check(d.toques() > 10000, "toques contados");
        check(d.premios.coletados() > 0, "a carregar em tudo também se ganham autocolantes");
    }

    public static void main(String[] args) {
        sons();
        menu();
        voltar();
        baloes();
        pintar();
        xilofone();
        cancoes();
        animais();
        comer();
        blocos();
        cartas();
        pesca();
        argolas();
        bolo();
        presentes();
        caderneta();
        formas();
        pares();
        sombras();
        puzzle();
        dicas();
        caos();
        System.out.println(falhas == 0 ? "ALL PASS" : falhas + " FALHAS");
        if (falhas > 0) System.exit(1);
    }
}
