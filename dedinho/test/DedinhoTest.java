package pt.dedinho.core;

import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.Random;

import pt.setorzero.core.DesktopGfx;
import pt.setorzero.core.Store;

/** Testes do Dedinho no computador (sem Android). Termina com "ALL PASS". */
public final class DedinhoTest {
    static int falhas, feitas;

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
        feitas++;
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
            // num jogo, um toque na casa (sem querer) não sai: só faz um som
            int n = g.ids.size();
            tocar(d, d.botaoX(), d.botaoY());
            passar(d, 0.4f);
            check(d.ecra() == e && g.ids.size() > n && !d.segurarCasa(), "num jogo, um toque na casa não sai do jogo");
            // segurar quase até ao fim e levantar, ou fugir com o dedo: também não sai
            d.pointerDown(0, d.botaoX(), d.botaoY());
            passar(d, Dedinho.SAIR * 0.8f);
            check(d.segurarCasa(), "a segurar a casa");
            render(d, 1280, 720);
            d.pointerUp(0, d.botaoX(), d.botaoY());
            passar(d, Dedinho.SAIR);
            check(d.ecra() == e, "levantar o dedo antes do tempo fica no jogo");
            d.pointerDown(0, d.botaoX(), d.botaoY());
            passar(d, Dedinho.SAIR * 0.5f);
            d.pointerMove(0, d.botaoX() + d.botaoR() * 3, d.botaoY() + d.botaoR() * 3);
            passar(d, Dedinho.SAIR);
            d.pointerUp(0, d.botaoX() + d.botaoR() * 3, d.botaoY() + d.botaoR() * 3);
            check(d.ecra() == e, "o dedo que sai de cima da casa não sai do jogo");
            // segurar SAIR s: volta à categoria do jogo (mesmo sem levantar o dedo)
            d.pointerDown(0, d.botaoX(), d.botaoY());
            passar(d, Dedinho.SAIR + 0.4f);
            check(d.ecra() == Dedinho.CASA && d.categoria() == Dedinho.categoriaDe(e), "segurar a casa volta à categoria do jogo");
            d.pointerUp(0, d.botaoX(), d.botaoY());
            passar(d, 0.1f);
            check(d.ecra() == Dedinho.CASA && d.categoria() == Dedinho.categoriaDe(e), "levantar o dedo depois de sair fica na categoria");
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
        // contas dos níveis no aro de cada jogo com níveis: dentro do ecrã e sem se tocarem; o recorde fica guardado
        int comNiveis = 0;
        for (int[] t : new int[][]{{1280, 720}, {2400, 1080}, {720, 1280}}) {
            d.resize(t[0], t[1]);
            for (int e = 1; e <= Dedinho.JOGOS; e++) {
                float[] c = d.iconeJogo((e - 1) % Dedinho.POR_CATEGORIA);
                float[][] p = d.contasNivel(e, c[0], c[1], c[2]);
                Atividade a = d.atividade(e);
                check((p != null) == (a.maxNivel() > 0), "o jogo " + e + " tem contas de nível só se tiver níveis");
                if (p == null) continue;
                if (t[0] == 1280) comNiveis++;
                check(p.length == a.maxNivel() + 1, "uma conta por nível");
                for (int k = 0; k < p.length; k++) {
                    check(dentro(p[k][0], p[k][1], p[k][2] * 1.5f, p[k][2] * 1.5f, t[0], t[1]), "conta de nível dentro do ecrã");
                    check(p[k][1] > c[1], "contas na parte de baixo do aro");
                    if (k > 0) check(Dedinho.dist(p[k][0], p[k][1], p[k - 1][0], p[k - 1][1]) > p[k][2] * 2.8f, "contas de nível separadas");
                }
            }
        }
        check(comNiveis == 9, "9 jogos com níveis (" + comNiveis + ")");
        Store sn = new Store.Memory();
        sn.put("nivel_cartas", 2);
        sn.put("recorde_cartas", 5);
        Dedinho dn = novo(new Gravador(), 1280, 720, sn);
        entrar(dn, Dedinho.CARTAS);
        dn.back();
        passar(dn, 0.5f);
        render(dn, 1280, 720);
        check(Atividade.recorde(sn, "cartas") == 5 && ((Cartas) dn.atividade(Dedinho.CARTAS)).nivel == 2, "o recorde e o nível atual ficam guardados à parte");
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
            check(!d.dicaVisivel(), "o jogo " + e + " não mostra a mão de ajuda");
            render(d, 1280, 720);
            d.back();
            passar(d, Dedinho.DICA + 1);
            check(d.dicaVisivel(), "no menu da categoria a mão de ajuda aparece");
            tocar(d, d.botaoX(), d.botaoY());
            passar(d, Dedinho.DICA + 1);
            check(d.categoria() == -1 && d.dicaVisivel(), "no ecrã principal a mão de ajuda aparece");
            render(d, 1280, 720);
        }
    }

    static boolean perto(float a, float b, float tol) { return Math.abs(a - b) < tol; }

    static void formas() {
        for (int w : new int[]{1280, 720}) {
            int h = w == 1280 ? 720 : 1280;
            Gravador g = new Gravador();
            Store st = new Store.Memory();
            Dedinho d = novo(g, w, h, st);
            entrar(d, Dedinho.FORMAS);
            Formas f = (Formas) d.atividade(Dedinho.FORMAS);
            for (int ronda = 0; ronda <= Formas.MAX_NIVEL; ronda++) {
                int nivel = f.nivel;
                String em = " (nível " + nivel + ", " + w + "x" + h + ")";
                passar(d, 1);
                check(f.n == Formas.N[nivel], "formas: " + Formas.N[nivel] + " peças" + em);
                check(f.r() > Math.min(w, h) * 0.035f, "formas: peças grandes que cheguem para um dedo" + em);
                for (int k = 0; k < f.n; k++) {
                    check(dentro(f.buracoX(k), f.buracoY(k), f.r() * 1.1f, f.r() * 1.1f, w, h)
                        && dentro(f.lugarX(k), f.casaYlugar(k), f.r() * 1.1f, f.r() * 1.1f, w, h), "formas: buracos e peças dentro do ecrã" + em);
                    check(Dedinho.dist(f.buracoX(k), f.buracoY(k), d.botaoX(), d.botaoY()) > f.r() + d.botaoR(), "formas: buraco longe do botão da casa" + em);
                    for (int j = 0; j < k; j++) {
                        check(Dedinho.dist(f.buracoX(k), f.buracoY(k), f.buracoX(j), f.buracoY(j)) > f.r() * 2.4f, "formas: buracos separados" + em);
                        check(Dedinho.dist(f.lugarX(k), f.casaYlugar(k), f.lugarX(j), f.casaYlugar(j)) > f.r() * 2.4f, "formas: peças separadas" + em);
                    }
                }
                for (int i = 0; i < f.n; i++) {
                    check(!f.porBaixo(f.buraco[i], f.casa[i]), "formas: a peça " + i + " não começa por baixo do seu buraco" + em);
                    for (int j = 0; j < i; j++) {
                        boolean par = nivel >= Formas.DOIS_TAMANHOS && i / 2 == j / 2;
                        check(f.cor[i] != f.cor[j] && (par ? f.tipo[i] == f.tipo[j] && f.pequena[i] != f.pequena[j] : f.tipo[i] != f.tipo[j]),
                            "formas: formas e cores diferentes (ou a mesma forma em dois tamanhos)" + em);
                    }
                }
                // buraco errado (com dois tamanhos, o da mesma forma no outro tamanho): oh-oh e a peça volta para baixo
                int ops = g.conta(Som.OPS), outro = f.buraco[1];
                arrastar(d, f.x[0], f.y[0], f.buracoX(outro), f.buracoY(outro));
                check(!f.posta[0] && g.conta(Som.OPS) == ops + 1, "formas: buraco errado não encaixa e diz oh-oh" + em);
                passar(d, Atividade.PAUSA + 0.1f);
                check(perto(f.x[0], f.casaX(0), 3) && perto(f.y[0], f.casaY(0), 3), "formas: a peça volta ao sítio" + em);
                // largar entre os buracos e as peças: volta sem oh-oh
                arrastar(d, f.x[0], f.y[0], w * 0.5f, (f.tabTopo() + f.tabAlt() + f.bandejaTopo()) / 2);
                check(!f.posta[0] && g.conta(Som.OPS) == ops + 1, "formas: largar fora dos buracos não conta como erro" + em);
                passar(d, 1);
                int certos = g.conta(Som.CERTO);
                for (int i = 0; i < f.n; i++) {
                    // largar perto (não exatamente em cima) também encaixa
                    arrastar(d, f.x[i], f.y[i], f.buracoX(f.buraco[i]) + f.r() * 0.8f, f.buracoY(f.buraco[i]) - f.r() * 0.6f);
                    check(f.posta[i], "formas: a peça " + i + " encaixa no seu buraco" + em);
                }
                check(g.conta(Som.CERTO) == certos + f.n && f.festa > 0, "formas: cada peça certa faz som e no fim há festa" + em);
                render(d, w, h);
                passar(d, 3);
                check(st.get("nivel_formas", 0) == Math.min(Formas.MAX_NIVEL, nivel + 1) && f.nivel == st.get("nivel_formas", 0), "formas: sobe de nível com poucos erros" + em);
                check(st.get("recorde_formas", 0) == f.nivel, "formas: o recorde acompanha o nível" + em);
            }
            // erros a mais recomeçam a ronda; duas vezes seguidas, desce um nível, mas o recorde fica
            passar(d, 1);
            for (int vez = 0; vez < 2; vez++) {
                for (int e = 0; e <= f.n; e++) {
                    arrastar(d, f.x[0], f.y[0], f.buracoX(f.buraco[1]), f.buracoY(f.buraco[1]));
                    passar(d, Atividade.PAUSA + 0.1f);
                }
                check(f.erros == 0 && f.festa == 0, "formas: com erros a mais a ronda recomeça");
                if (vez == 0) check(f.nivel == Formas.MAX_NIVEL, "formas: o primeiro recomeço fica no mesmo nível");
                passar(d, 1);
            }
            int menos = Formas.MAX_NIVEL - 1;
            check(st.get("nivel_formas", 0) == menos && f.n == Formas.N[menos], "formas: com muitos erros desce um nível");
            check(st.get("recorde_formas", 0) == Formas.MAX_NIVEL && Atividade.recorde(st, "formas") == Formas.MAX_NIVEL, "formas: o recorde fica");
            // o nível fica guardado
            Dedinho d2 = novo(new Gravador(), w, h, st);
            entrar(d2, Dedinho.FORMAS);
            check(((Formas) d2.atividade(Dedinho.FORMAS)).nivel == menos, "formas: o nível fica guardado para a próxima vez");
        }
        // guardados por versões antigas (só com o nível): o recorde é esse nível
        Store velho = new Store.Memory();
        velho.put("nivel_pares", 3);
        check(Atividade.recorde(velho, "pares") == 3 && Atividade.recorde(velho, "formas") == 0, "recorde a partir do nível antigo");
    }

    static void pares() {
        for (int w : new int[]{1280, 720}) {
            int h = w == 1280 ? 720 : 1280;
            Gravador g = new Gravador();
            Store st = new Store.Memory();
            Dedinho d = novo(g, w, h, st);
            entrar(d, Dedinho.PARES);
            Pares p = (Pares) d.atividade(Dedinho.PARES);
            for (int nivel = 0; nivel <= Pares.MAX_NIVEL; nivel++) {
                String em = " (nível " + nivel + ", " + w + "x" + h + ")";
                check(p.nivel == nivel && p.n == Pares.PARES[nivel] * 2, "pares: " + Pares.PARES[nivel] + " pares" + em);
                check(p.cw() > Math.min(w, h) * 0.07f, "pares: cartas grandes que cheguem para um dedo (" + p.cw() + ")" + em);
                boolean objetos = false;
                for (int i = 0; i < p.n; i++) {
                    int iguais = 0;
                    for (int j = 0; j < p.n; j++) if (p.animal[j] == p.animal[i]) iguais++;
                    check(iguais == 2, "pares: cada desenho aparece duas vezes" + em);
                    if (p.animal[i] >= Arte.ANIMAIS) objetos = true;
                    check(dentro(p.cx(i), p.cy(i), p.cw() / 2, p.ch() / 2, w, h), "pares: carta dentro do ecrã" + em);
                    check(Dedinho.dist(p.cx(i), p.cy(i), d.botaoX(), d.botaoY()) > d.botaoR() + p.cw() * 0.5f, "pares: carta longe do botão da casa" + em);
                    for (int j = 0; j < i; j++)
                        check(Math.abs(p.cx(i) - p.cx(j)) > p.cw() || Math.abs(p.cy(i) - p.cy(j)) > p.ch(), "pares: cartas sem se tocarem" + em);
                }
                check(objetos == (nivel >= Pares.COM_OBJETOS), "pares: no último nível também há objetos" + em);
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
                render(d, w, h);
                passar(d, 4);
                check(st.get("nivel_pares", 0) == Math.min(Pares.MAX_NIVEL, nivel + 1), "pares: sobe de nível" + em);
            }
            check(st.get("nivel_pares", 0) == Pares.MAX_NIVEL && st.get("recorde_pares", 0) == Pares.MAX_NIVEL, "pares: chega ao último nível");
        }
    }

    static void sombras() {
        for (int w : new int[]{1280, 720}) {
            int h = w == 1280 ? 720 : 1280;
            Gravador g = new Gravador();
            Store st = new Store.Memory();
            Dedinho d = novo(g, w, h, st);
            entrar(d, Dedinho.SOMBRAS);
            Sombras s = (Sombras) d.atividade(Dedinho.SOMBRAS);
            for (int nivel = 0; nivel <= Sombras.MAX_NIVEL; nivel++) {
                String em = " (nível " + nivel + ", " + w + "x" + h + ")";
                boolean parecidos = false;
                for (int q = 0; q < Sombras.PERGUNTAS; q++) {
                    check(s.k == Sombras.K[nivel], "sombras: " + Sombras.K[nivel] + " sombras" + em);
                    check(s.opcao[s.certo] == s.alvo, "sombras: a sombra certa é do animal");
                    float ss = s.sombraS();
                    check(ss > Math.min(w, h) * 0.06f, "sombras: sombras grandes" + em);
                    for (int i = 0; i < s.k; i++) {
                        for (int j = 0; j < i; j++) {
                            check(s.opcao[i] != s.opcao[j], "sombras: sombras todas diferentes" + em);
                            if (Sombras.parecidos(s.opcao[i], s.opcao[j])) parecidos = true;
                            check(Dedinho.dist(s.sx(i), s.sy(i), s.sx(j), s.sy(j)) > ss * 2.8f, "sombras: sombras bem separadas" + em);
                        }
                        check(dentro(s.sx(i), s.sy(i), ss * 1.5f, ss * 1.5f, w, h), "sombras: sombra dentro do ecrã" + em);
                        check(Dedinho.dist(s.sx(i), s.sy(i), s.animalX(), s.animalY()) > ss * 1.5f + s.animalS(), "sombras: sombra longe do animal" + em);
                    }
                    int errada = (s.certo + 1) % s.k, ops = g.conta(Som.OPS), p0 = s.pergunta;
                    if (q < 2) {
                        // um erro nas duas primeiras perguntas: ainda é uma ronda bem feita
                        tocar(d, s.sx(errada), s.sy(errada));
                        check(g.conta(Som.OPS) == ops + 1 && s.resolvido == 0, "sombras: sombra errada diz oh-oh");
                        passar(d, Atividade.PAUSA + 0.1f);
                    }
                    tocar(d, s.sx(s.certo), s.sy(s.certo));
                    check(s.resolvido > 0, "sombras: sombra certa resolve");
                    tocar(d, s.sx(s.certo), s.sy(s.certo));
                    render(d, w, h);
                    passar(d, Sombras.RESOLVE + 0.1f);
                    check(s.pergunta == p0 + 1 || s.festa > 0, "sombras: passa à pergunta seguinte");
                }
                if (nivel < Sombras.COM_PARECIDOS) check(!parecidos, "sombras: nos primeiros níveis nunca há sombras parecidas" + em);
                else check(parecidos, "sombras: nos últimos níveis há sombras parecidas" + em);
                check(s.festa > 0, "sombras: festa ao fim de 4 perguntas");
                passar(d, 3);
                check(st.get("nivel_sombras", 0) == Math.min(Sombras.MAX_NIVEL, nivel + 1), "sombras: sobe de nível" + em);
            }
        }
    }

    static void puzzle() {
        for (int w : new int[]{1280, 720}) {
            int h = w == 1280 ? 720 : 1280;
            Gravador g = new Gravador();
            Store st = new Store.Memory();
            Dedinho d = novo(g, w, h, st);
            entrar(d, Dedinho.PUZZLE);
            Puzzle p = (Puzzle) d.atividade(Dedinho.PUZZLE);
            for (int nivel = 0; nivel <= Puzzle.MAX_NIVEL; nivel++) {
                String em = " (nível " + nivel + ", " + w + "x" + h + ")";
                passar(d, 1);
                int pecas = Puzzle.GRELHA[nivel][0] * Puzzle.GRELHA[nivel][1];
                check(p.n == pecas, "puzzle: " + pecas + " peças" + em);
                check(p.bx() >= 0 && p.by() >= 0 && p.bx() + p.bw() <= w && p.by() + p.bh() <= h, "puzzle: tabuleiro dentro do ecrã" + em);
                check(p.bx() > d.botaoX() + d.botaoR() || p.by() > d.botaoY() + d.botaoR(), "puzzle: tabuleiro longe do botão da casa" + em);
                for (int i = 0; i < p.n; i++) {
                    float hw = p.pw() * p.esc[i] / 2, hh = p.ph() * p.esc[i] / 2;
                    check(dentro(p.x[i], p.y[i], hw, hh, w, h), "puzzle: peça " + i + " dentro do ecrã" + em);
                    check(p.x[i] - hw > p.bx() + p.bw() || p.y[i] - hh > p.by() + p.bh(), "puzzle: peça " + i + " começa fora do tabuleiro" + em);
                    check(Math.min(p.pw(), p.ph()) * p.esc[i] > Math.min(w, h) * 0.06f, "puzzle: peças grandes que cheguem para um dedo" + em);
                    for (int j = 0; j < i; j++)
                        check(Math.abs(p.x[i] - p.x[j]) > hw * 1.9f || Math.abs(p.y[i] - p.y[j]) > hh * 1.9f, "puzzle: peças de lado sem se taparem" + em);
                }
                // lugar errado: oh-oh e volta para o lado
                int i0 = p.ordem[p.n - 1], outro = (i0 + 1) % p.n, ops = g.conta(Som.OPS);
                float rx = p.rx[i0], ry = p.ry[i0];
                arrastar(d, p.x[i0], p.y[i0], p.lugarX(outro), p.lugarY(outro));
                check(!p.posta[i0] && g.conta(Som.OPS) == ops + 1, "puzzle: lugar errado diz oh-oh");
                passar(d, Atividade.PAUSA + 0.1f);
                check(perto(p.x[i0], rx, 3) && perto(p.y[i0], ry, 3), "puzzle: a peça volta para o lado");
                int certos = g.conta(Som.CERTO);
                for (int k = 0; k < 30; k++) {
                    int i = -1;
                    for (int j = p.n - 1; j >= 0 && i < 0; j--) if (!p.posta[p.ordem[j]]) i = p.ordem[j];
                    if (i < 0) break;
                    arrastar(d, p.x[i], p.y[i], p.lugarX(i) + p.pw() * 0.2f, p.lugarY(i) - p.ph() * 0.15f);
                    check(p.posta[i], "puzzle: a peça " + i + " encaixa no seu lugar" + em);
                }
                check(g.conta(Som.CERTO) == certos + p.n && p.festa > 0, "puzzle: todas as peças e festa");
                render(d, w, h);
                passar(d, 3.5f);
                check(st.get("nivel_puzzle", 0) == Math.min(Puzzle.MAX_NIVEL, nivel + 1), "puzzle: sobe de nível" + em);
            }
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
    }

    static int vozes(Gravador g) {
        int n = 0;
        for (int id : g.ids) if (Arte.ehVoz(id)) n++;
        return n;
    }

    static void comer() {
        for (int w : new int[]{1280, 720}) {
            int h = w == 1280 ? 720 : 1280;
            Dedinho d = null;
            Gravador g = null;
            Comer c = null;
            for (int nivel = 0; nivel <= Comer.MAX_NIVEL; nivel++) {
                String em = " (nível " + nivel + ", " + w + "x" + h + ")";
                g = new Gravador();
                Store st = new Store.Memory();
                st.put("nivel_comer", nivel);
                d = novo(g, w, h, st);
                entrar(d, Dedinho.COMER);
                c = (Comer) d.atividade(Dedinho.COMER);
                check(c.nivel == nivel && c.k == Comer.K[nivel] && c.nquer == Comer.QUER[nivel],
                    "comer: " + Comer.K[nivel] + " comidas na mesa e " + Comer.QUER[nivel] + " pedidas" + em);
                boolean comErros = nivel == 2;
                int viva0 = g.conta(Som.VIVA);
                for (int a = 0; a < Comer.ANIMAIS_RONDA; a++) {
                    passar(d, Comer.T_ENTRA + 0.1f);
                    check(c.estado == Comer.ESPERA, "comer: o animal chega e espera" + em);
                    float r = c.r();
                    check(r > Math.min(w, h) * 0.035f, "comer: comida grande que chegue para um dedo (" + r + ")" + em);
                    for (int i = 0; i < c.k; i++) {
                        for (int j = 0; j < i; j++) {
                            check(c.comida[i] != c.comida[j], "comer: comidas diferentes na mesa" + em);
                            check(Dedinho.dist(c.casaX(i), c.casaY(i), c.casaX(j), c.casaY(j)) > r * 2.2f, "comer: comidas separadas" + em);
                        }
                        check(dentro(c.casaX(i), c.casaY(i), r, r, w, h), "comer: comida dentro do ecrã" + em);
                        check(Dedinho.dist(c.casaX(i), c.casaY(i), c.bocaX(), c.bocaY()) > c.s() * 1.3f + r, "comer: a mesa fica longe da boca" + em);
                    }
                    for (int q = 0; q < c.nquer; q++) {
                        boolean naMesa = false;
                        for (int i = 0; i < c.k; i++) if (c.comida[i] == c.quer[q]) naMesa = true;
                        check(naMesa, "comer: as comidas pedidas estão na mesa" + em);
                        for (int j = 0; j < q; j++) check(c.quer[q] != c.quer[j], "comer: pede comidas diferentes" + em);
                    }
                    check(c.quer[0] == c.animal, "comer: o animal pede sempre a sua comida" + em);
                    check(c.pensaX() + c.pensaR() <= w && c.pensaY() - c.pensaR() >= 0, "comer: balão de pensamento dentro do ecrã" + em);
                    check(c.ax() - c.s() >= 0 && Dedinho.dist(c.ax(), c.ay(), d.botaoX(), d.botaoY()) > c.s() + d.botaoR(),
                        "comer: o animal não fica debaixo do botão da casa" + em);
                    int bicho = c.animal;
                    for (int k = 0; comErros && a < 3 && k < 1; k++) {
                        // comida errada: "oh-oh", o animal abana a cabeça e a comida volta para a mesa
                        int e = -1;
                        for (int i = 0; i < c.k; i++) if (!c.foi[i] && !c.falta(c.comida[i])) e = i;
                        int ops = g.conta(Som.OPS);
                        arrastar(d, c.x[e], c.y[e], c.bocaX(), c.bocaY());
                        check(g.conta(Som.OPS) == ops + 1 && c.abana > 0 && c.estado == Comer.ESPERA, "comer: comida errada faz oh-oh");
                        passar(d, Atividade.PAUSA + 0.1f);
                        check(perto(c.x[e], c.casaX(e), 2) && perto(c.y[e], c.casaY(e), 2), "comer: a comida errada volta para a mesa");
                    }
                    if (nivel >= Comer.ESCONDE && a == 0) {
                        // no último nível o balão esconde o pedido; tocar no animal mostra-o outra vez
                        passar(d, Comer.T_MOSTRA + 0.1f);
                        check(c.mostra <= 0, "comer: o pedido esconde-se" + em);
                        render(d, w, h);
                        tocar(d, c.ax(), c.ay() - c.s() * 0.5f);
                        check(c.mostra > Comer.T_DE_NOVO - 0.1f, "comer: tocar no animal mostra o pedido outra vez" + em);
                    }
                    for (int q = 0; q < c.nquer; q++) {
                        int nham = g.conta(Som.NHAM), v = vozes(g);
                        int i = c.certa();
                        check(i >= 0, "comer: falta comida que está na mesa" + em);
                        if (i < 0) break;
                        arrastar(d, c.x[i], c.y[i], c.bocaX() + c.s() * 0.5f, c.bocaY());
                        check(c.estado == Comer.COME, "comer: a comida certa na boca é comida" + em);
                        if (q < c.nquer - 1) {
                            render(d, w, h);
                            passar(d, Comer.T_PROVA + 0.1f);
                            check(c.estado == Comer.ESPERA && c.faltam() == c.nquer - 1 - q, "comer: o animal ainda quer mais" + em);
                            passar(d, 0.3f);
                            check(g.conta(Som.NHAM) == nham + 3, "comer: nham, nham, nham" + em);
                        } else {
                            passar(d, Comer.T_COME - 0.1f);
                            check(g.conta(Som.NHAM) == nham + 3 && vozes(g) == v + 1, "comer: nham, nham, nham e o animal fala" + em);
                            passar(d, 0.2f + Comer.T_SAI + 0.1f);
                        }
                    }
                    if (a < Comer.ANIMAIS_RONDA - 1) check(c.animal != bicho, "comer: chega outro animal");
                }
                check(c.festa > 0, "comer: festa no fim da ronda" + em);
                passar(d, 3);
                int esperado = comErros ? nivel : Math.min(Comer.MAX_NIVEL, nivel + 1);
                check(st.get("nivel_comer", 0) == esperado && st.get("recorde_comer", 0) == esperado,
                    "comer: o nível sobe sem erros e mantém-se com 3 erros em 4 animais" + em);
                check((g.conta(Som.VIVA) > viva0) == !comErros, "comer: festa só sem erros a mais" + em);
            }
            // tocar no animal faz falar; largar a comida longe não conta como erro
            passar(d, Comer.T_ENTRA + 0.1f);
            int v = vozes(g);
            tocar(d, c.ax(), c.ay() - c.s() * 0.5f);
            check(vozes(g) == v + 1, "comer: tocar no animal faz falar");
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
        check(perto(f.y[0], f.casaY(0), 2), "a brincadeira continua");
        arrastar(d, f.x[0], f.y[0], f.buracoX(f.buraco[0]), f.buracoY(f.buraco[0]));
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
            for (int ronda = 0; ronda <= Blocos.MAX_NIVEL + 1; ronda++) {
                passar(d, 1);
                int nivel = b.nivel;
                int menos = 99;
                for (int[][] m : Blocos.MODELOS[nivel]) menos = Math.min(menos, m.length - 1);
                if (nivel > 0) {
                    int antes = 99;
                    for (int[][] m : Blocos.MODELOS[nivel - 1]) antes = Math.min(antes, m.length - 1);
                    check(menos >= antes || nivel == Blocos.SEM_SITIOS, "blocos: cada nível tem pelo menos tantos blocos como o anterior (" + nivel + ")");
                }
                check(b.n == Blocos.MODELOS[nivel][b.modelo].length - 1 && b.n >= 2 && b.n <= Blocos.MAXB, "blocos: número de blocos do nível " + nivel);
                check(b.c() > Math.min(w, h) * 0.035f, "blocos: blocos grandes que cheguem para um dedo (nível " + nivel + ", " + w + "x" + h + ")");
                float c = b.c();
                for (int i = 0; i < b.n; i++) {
                    check(dentro(b.x[i], b.y[i], b.bw[i] * c * b.esc[i] / 2, c * b.esc[i] * 0.6f, w, h), "blocos: bloco " + i + " na mesa, dentro do ecrã " + w + "x" + h);
                    check(dentro(b.lugarX(i), b.lugarY(i), b.sw[i] * c / 2, c * 0.6f, w, h), "blocos: sítio " + i + " dentro do ecrã");
                }
                float[] k = b.cartao();
                check(k[0] >= 0 && k[1] >= 0 && k[0] + k[2] <= w && k[1] + k[3] <= h, "blocos: desenho do modelo dentro do ecrã");
                check(k[0] > d.botaoX() + d.botaoR() || k[1] > d.botaoY() + d.botaoR(), "blocos: desenho do modelo longe do botão da casa");
                float topo = h;
                for (int i = 0; i < b.n; i++) topo = Math.min(topo, b.lugarY(i) - c * 0.6f);
                check(k[1] + k[3] < topo || k[0] + k[2] < b.placaX(), "blocos: o desenho do modelo não tapa a construção (nível " + nivel + ", " + w + "x" + h + ")");
                if (ronda == 1) {
                    // bloco errado no sítio livre: "oh-oh" e volta para a mesa
                    int[] p = b.proximo();
                    int errado = -1;
                    for (int i = 0; i < b.n; i++) if (b.bw[i] != b.sw[p[1]] || b.bcor[i] != b.scor[p[1]]) errado = i;
                    if (errado >= 0) {
                        int ops = g.conta(Som.OPS);
                        arrastar(d, b.x[errado], b.y[errado], b.lugarX(p[1]), b.lugarY(p[1]));
                        check(g.conta(Som.OPS) == ops + 1 && b.posta[errado] < 0 && b.erros == 1, "blocos: bloco errado faz oh-oh");
                        passar(d, Atividade.PAUSA + 0.1f);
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
            check(b.nivel == Blocos.MAX_NIVEL && st.get("recorde_blocos", 0) == Blocos.MAX_NIVEL, "blocos: sem erros chega ao último nível");
        }
    }

    /**
     * Blocos: cada modelo de cada nível, até ao fim e com a festa desenhada (o nível muda no fim, mas o desenho é o
     * da ronda: antes, o modelo 3 do nível 3 fazia a app fechar ao passar para o nível 4, que só tem 3 modelos).
     */
    static void blocosModelos() {
        for (int w : new int[]{1280, 720}) {
            int h = w == 1280 ? 720 : 1280;
            for (int nv = 0; nv <= Blocos.MAX_NIVEL; nv++)
                for (int m = 0; m < Blocos.MODELOS[nv].length; m++) {
                    Gravador g = new Gravador();
                    Store st = new Store.Memory();
                    st.put("nivel_blocos", nv);
                    Dedinho d = novo(g, w, h, st);
                    entrar(d, Dedinho.BLOCOS);
                    Blocos b = (Blocos) d.atividade(Dedinho.BLOCOS);
                    for (int k = 0; k < 50 && b.modelo != m; k++) b.ronda();
                    String em = " (nível " + nv + ", modelo " + m + ", " + w + "x" + h + ")";
                    check(b.modelo == m && b.md == Blocos.MODELOS[nv][m], "blocos: modelo escolhido" + em);
                    passar(d, 1);
                    // largado no ar, longe dos sítios: abana e volta, sem ser erro
                    if (m == 0) {
                        int i = 0, ops = g.conta(Som.OPS), n = g.ids.size();
                        arrastar(d, b.x[i], b.y[i], w * 0.5f, h * 0.05f);
                        check(b.posta[i] < 0 && b.erros == 0 && g.conta(Som.OPS) == ops && g.ids.size() > n && b.treme[i] > 0,
                            "blocos: bloco largado longe dos sítios responde e não é erro" + em);
                        passar(d, 1);
                    }
                    for (int q = 0; q < b.n && !b.pronto(); q++) {
                        int[] p = b.proximo();
                        check(p != null, "blocos: há sempre um bloco que pode ir para um sítio livre" + em);
                        if (p == null) break;
                        arrastar(d, b.x[p[0]], b.y[p[0]], b.lugarX(p[1]), b.lugarY(p[1]));
                        passar(d, 0.2f);
                    }
                    check(b.pronto() && b.vivo > 0, "blocos: o modelo fica pronto" + em);
                    int seguinte = st.get("nivel_blocos", -1);
                    for (int f = 0; f < 8; f++) {
                        if (b.vivo > 0) check(b.nivelRonda == nv && b.md == Blocos.MODELOS[nv][m], "blocos: durante a festa o desenho é o da ronda" + em);
                        render(d, w, h);
                        passar(d, 0.45f);
                    }
                    check(b.nivel == seguinte && b.nivelRonda == seguinte && b.n == b.md.length - 1, "blocos: depois da festa, ronda do nível seguinte" + em);
                }
        }
        // largar um bloco entre um sítio onde serve e outro onde não serve: fica no que serve
        Gravador g = new Gravador();
        Store st = new Store.Memory();
        st.put("nivel_blocos", 3);
        Dedinho d = novo(g, 1280, 720, st);
        entrar(d, Dedinho.BLOCOS);
        Blocos b = (Blocos) d.atividade(Dedinho.BLOCOS);
        for (int k = 0; k < 50 && b.modelo != 1; k++) b.ronda();
        passar(d, 1);
        // modelo 1 do nível 3: base de 7 e, por cima, um amarelo de 2 (pinos 0-1) e um verde de 4 (pinos 3-6)
        int[] p = b.proximo();
        arrastar(d, b.x[p[0]], b.y[p[0]], b.lugarX(p[1]), b.lugarY(p[1]));
        passar(d, 0.3f);
        int verde = -1, sv = -1, sa = -1;
        for (int i = 0; i < b.n; i++) if (b.posta[i] < 0 && b.bw[i] == 4 && b.bcor[i] == Blocos.VERDE) verde = i;
        for (int j = 0; j < b.n; j++) if (b.sw[j] == 4 && b.scor[j] == Blocos.VERDE) sv = j;
        for (int j = 0; j < b.n; j++) if (b.sw[j] == 2 && b.scor[j] == Blocos.AMAR) sa = j;
        // mais perto do centro do sítio amarelo (a 1,6 pinos) do que do verde (a 2,4), mas ao alcance dos dois
        float x = b.lugarX(sa) + b.c() * 1.6f;
        check(Math.abs(x - b.lugarX(sa)) < Math.abs(x - b.lugarX(sv)), "blocos: o ponto fica mais perto do sítio amarelo");
        arrastar(d, b.x[verde], b.y[verde], x, b.lugarY(sa));
        check(b.posta[verde] == sv && b.erros == 0, "blocos: largado entre dois sítios, fica no sítio onde serve");
    }

    static void cartas() {
        // a carta que cai no monte conta-se com notas a subir (uma por figura) e o amigo espera; no último nível não
        for (int nivel : new int[]{3, Cartas.SO_ALGARISMO}) {
            Gravador g = new Gravador();
            Store st = new Store.Memory();
            st.put("nivel_cartas", nivel);
            Dedinho d = novo(g, 1280, 720, st);
            entrar(d, Dedinho.CARTAS);
            Cartas c = (Cartas) d.atividade(Dedinho.CARTAS);
            for (int vez = 0; vez < 3; vez++) {
                for (int k = 0; k < 40 && c.estado != Cartas.CRIANCA; k++) passar(d, 0.2f);
                passar(d, 0.5f);
                if (c.servem() == 0) tocar(d, c.baralhoX(), c.baralhoY());
                int i = c.primeiraQueServe(), num = Cartas.num(c.mao[i]);
                g.ids.clear();
                tocar(d, c.mx[i], c.my[i]);
                int conta = nivel >= Cartas.SO_ALGARISMO ? 0 : num;
                passar(d, 0.3f + Cartas.T_CONTA * conta);
                if (num > 2) check(c.estado == Cartas.AMIGO, "cartas: o amigo espera pela contagem (" + num + ")");
                passar(d, 0.2f);
                int notas = 0;
                for (int id : g.ids) if (id >= Som.NOTA && id < Som.NOTA + 8) notas++;
                check(notas == conta, "cartas: conta " + conta + " notas na carta " + num + " (" + notas + ", nível " + nivel + ")");
                if (c.estado == Cartas.FIM) break;
            }
        }
        for (int w : new int[]{1280, 720}) {
            int h = w == 1280 ? 720 : 1280;
            Gravador g = new Gravador();
            Store st = new Store.Memory();
            Dedinho d = novo(g, w, h, st);
            entrar(d, Dedinho.CARTAS);
            Cartas c = (Cartas) d.atividade(Dedinho.CARTAS);
            int viradas = 0, seguiveis = 0, umaTurnos = 0, umaSo = 0;
            for (int ronda = 0; ronda <= Cartas.MAX_NIVEL + 1; ronda++) {
                int nivel = c.nivel;
                String em = " (nível " + nivel + ", " + w + "x" + h + ")";
                passar(d, 1.5f);
                check(c.estado == Cartas.CRIANCA && c.topo() >= 0, "cartas: o amigo vira a primeira carta" + em);
                check(c.maoN == Cartas.MAO[nivel], "cartas: " + Cartas.MAO[nivel] + " cartas na mão" + em);
                for (int i = 0; i < c.maoN; i++) {
                    check(dentro(c.maoX(i), c.maoY(i), c.cw() / 2, c.ch() / 2, w, h), "cartas: carta da mão dentro do ecrã" + em);
                    check(c.maoY(i) - c.ch() / 2 > c.monteY() + c.ch() / 2, "cartas: a mão fica por baixo do monte" + em);
                    // ao alto (o ecrã é estreito) as cartas não se tapam: com muitas, a mão tem duas filas
                    for (int j = i + 1; j < c.maoN && w < h; j++)
                        check(Math.abs(c.maoX(i) - c.maoX(j)) >= c.cw() || Math.abs(c.maoY(i) - c.maoY(j)) >= c.ch(), "cartas: as cartas da mão não se tapam ao alto" + em);
                }
                check(dentro(c.monteX(), c.monteY(), c.cw() / 2, c.ch() / 2, w, h) && dentro(c.baralhoX(), c.baralhoY(), c.cw() / 2, c.ch() / 2, w, h), "cartas: monte e baralho dentro do ecrã");
                check(c.cw() > Math.min(w, h) * 0.12f, "cartas: cartas grandes" + em);
                int erros = 0;
                for (int jog = 0; jog < 300 && c.estado != Cartas.FIM; jog++) {
                    if (c.estado != Cartas.CRIANCA) { passar(d, 0.2f); continue; }
                    int tp = c.topo();
                    check(Cartas.cor(tp) < Cartas.NCORES[nivel] && Cartas.fig(tp) < Cartas.NFIG[nivel] && Cartas.num(tp) >= 1 && Cartas.num(tp) <= Cartas.NNUM[nivel], "cartas: carta do amigo do nível" + em);
                    for (int i = 0; i < c.maoN; i++) {
                        int k = c.mao[i];
                        check(Cartas.cor(k) < Cartas.NCORES[nivel] && Cartas.fig(k) < Cartas.NFIG[nivel] && Cartas.num(k) >= 1 && Cartas.num(k) <= Cartas.NNUM[nivel], "cartas: cartas da mão do nível" + em);
                        boolean cor = Cartas.cor(k) == Cartas.cor(tp), fig = Cartas.fig(k) == Cartas.fig(tp), num = Cartas.num(k) == Cartas.num(tp);
                        int r = Cartas.REGRA[nivel];
                        boolean espera = (r & Cartas.R_COR) != 0 && cor || (r & Cartas.R_FIG) != 0 && fig || (r & Cartas.R_NUM) != 0 && num;
                        check(c.serve(k) == espera, "cartas: serve com a regra do nível" + em);
                    }
                    viradas++;
                    if (c.servem() > 0) seguiveis++;
                    if (Cartas.UMA[nivel] && c.servem() > 0) { umaTurnos++; if (c.servem() == 1) umaSo++; }
                    if (ronda == 2 && erros == 0) {
                        for (int i = 0; i < c.maoN; i++)
                            if (!c.serve(c.mao[i])) {
                                int n = c.maoN, ops = g.conta(Som.OPS);
                                tocar(d, c.mx[i], c.my[i]);
                                check(g.conta(Som.OPS) == ops + 1 && c.maoN == n, "cartas: carta que não serve faz oh-oh e fica na mão");
                                erros++;
                                passar(d, Atividade.PAUSA + 0.1f);
                                break;
                            }
                    }
                    int n = c.maoN;
                    if (c.servem() > 0) {
                        // a criança que tem carta não tira do baralho
                        tocar(d, c.baralhoX(), c.baralhoY());
                        check(c.maoN == n, "cartas: com carta que serve, o baralho não dá mais (nível " + nivel + ", " + w + "x" + h + ", " + c.estado + ", " + n + " -> " + c.maoN + ")");
                        int i = c.primeiraQueServe();
                        if (jog % 2 == 0) tocar(d, c.mx[i], c.my[i]);
                        else arrastar(d, c.mx[i], c.my[i], c.monteX(), c.monteY());
                        check(c.maoN == n - 1, "cartas: a carta que serve vai para o monte");
                    } else {
                        tocar(d, c.baralhoX(), c.baralhoY());
                        check(c.maoN == n + 1 && c.serve(c.mao[c.maoN - 1]), "cartas: sem carta que sirva, o baralho dá uma que serve");
                    }
                    passar(d, 0.4f);
                    if (jog % 3 == 0) render(d, w, h);
                }
                check(c.estado == Cartas.FIM, "cartas: a mão fica vazia e há festa" + em);
                check(c.nivel == nivel && st.get("nivel_cartas", 0) == Atividade.ajustar(nivel, Cartas.MAX_NIVEL, erros, Cartas.MAO[nivel]),
                    "cartas: na festa as cartas continuam as do nível da ronda e o nível seguinte já está guardado" + em);
                passar(d, Cartas.T_FIM + 0.1f);
                check(st.get("nivel_cartas", 0) == Atividade.ajustar(nivel, Cartas.MAX_NIVEL, erros, Cartas.MAO[nivel]), "cartas: nível ajustado e guardado" + em);
                render(d, w, h);
            }
            check(c.nivel == Cartas.MAX_NIVEL && st.get("recorde_cartas", 0) == Cartas.MAX_NIVEL, "cartas: sem muitos erros chega ao último nível");
            check(seguiveis >= viradas * 0.6f, "cartas: quase sempre há uma carta que serve (" + seguiveis + "/" + viradas + ")");
            check(umaTurnos > 0 && umaSo >= umaTurnos * 0.6f, "cartas: nos níveis difíceis quase sempre só uma carta serve (" + umaSo + "/" + umaTurnos + ")");
            // tocar no amigo faz falar
            int v = vozes(g);
            tocar(d, c.amigoX(), c.amigoY());
            check(vozes(g) == v + 1, "cartas: tocar no amigo faz falar");
        }
    }

    /** Cartas: tocar duas vezes no baralho e a figura acesa só enquanto se conta. */
    static void cartasBaralho() {
        for (int w : new int[]{1280, 720}) {
            int h = w == 1280 ? 720 : 1280;
            Gravador g = new Gravador();
            Store st = new Store.Memory();
            st.put("nivel_cartas", 1);
            Dedinho d = novo(g, w, h, st);
            entrar(d, Dedinho.CARTAS);
            Cartas c = (Cartas) d.atividade(Dedinho.CARTAS);
            for (int k = 0; k < 40 && c.estado != Cartas.CRIANCA; k++) passar(d, 0.2f);
            passar(d, 0.3f);
            // nenhuma carta serve: tudo vermelho na mão e um amarelo no monte
            for (int i = 0; i < c.maoN; i++) c.mao[i] = Cartas.carta(0, 0, 1 + i);
            c.monte[(c.monteN - 1) % c.monte.length] = Cartas.carta(1, 0, 3);
            check(c.servem() == 0, "cartas: nenhuma carta serve");
            int n = c.maoN, monte = c.monteN;
            tocar(d, c.baralhoX(), c.baralhoY());
            check(c.maoN == n + 1 && c.servem() == 1, "cartas: o baralho dá uma carta que serve");
            // logo outro toque no baralho, com a carta ainda a sair dele: não a joga, só abana o baralho
            tocar(d, c.baralhoX(), c.baralhoY());
            passar(d, 0.05f);
            tocar(d, c.baralhoX(), c.baralhoY());
            check(c.maoN == n + 1 && c.monteN == monte && c.estado == Cartas.CRIANCA, "cartas: tocar outra vez no baralho não joga a carta que vem a sair");
            passar(d, 0.6f);
            int i = c.primeiraQueServe();
            check(Dedinho.dist(c.mx[i], c.my[i], c.maoX(i), c.maoY(i)) < c.cw() * 0.2f, "cartas: a carta dada chega à mão");
            tocar(d, c.mx[i], c.my[i]);
            check(c.monteN == monte + 1, "cartas: e daí vai para o monte");
            // a figura que se conta acende e, no fim da contagem, nenhuma fica acesa
            int num = Cartas.num(c.topo());
            passar(d, 0.36f);
            check(num < 1 || c.acesa() == 0, "cartas: a primeira figura acende ao contar");
            passar(d, Cartas.T_CONTA * num + 0.1f);
            check(c.acesa() == -1, "cartas: acabada a contagem nenhuma figura fica acesa");
        }
    }

    /** Pais: segurar o dedo num desenho do menu volta os seus jogos ao primeiro nível. */
    static void apagarNiveis() {
        for (int[] t : new int[][]{{1280, 720}, {720, 1280}}) {
            Gravador g = new Gravador();
            Store st = new Store.Memory();
            st.put("nivel_formas", 5);
            st.put("recorde_formas", 6);
            st.put("nivel_pares", 3);
            st.put("nivel_comer", 2);
            st.put("nivel_cartas", 4);
            st.put("recorde_cartas", 4);
            st.put("nivel_blocos", 2);
            Dedinho d = novo(g, t[0], t[1], st);
            String em = " (" + t[0] + "x" + t[1] + ")";
            float[] c = d.icone(Dedinho.PENSAR);
            tocar(d, c[0], c[1]);
            passar(d, 0.6f);
            check(d.categoria() == Dedinho.PENSAR, "apagar: a categoria abre com um toque" + em);
            int kf = (Dedinho.FORMAS - 1) % Dedinho.POR_CATEGORIA, kp = (Dedinho.PARES - 1) % Dedinho.POR_CATEGORIA;
            // segurar pouco tempo: abre o jogo, sem apagar
            c = d.iconeJogo(kf);
            d.pointerDown(0, c[0], c[1]);
            passar(d, 1.5f);
            render(d, t[0], t[1]);
            check(d.ecra() == Dedinho.CASA, "apagar: com o dedo pousado o jogo ainda não abre" + em);
            d.pointerUp(0, c[0], c[1]);
            passar(d, 0.3f);
            check(d.ecra() == Dedinho.FORMAS && st.get("nivel_formas", 0) == 5, "apagar: dedo levantado antes do tempo abre o jogo e não apaga" + em);
            d.back();
            passar(d, 0.3f);
            // segurar até ao fim: o jogo volta ao primeiro nível (e o recorde também); os outros não mudam
            c = d.iconeJogo(kf);
            d.pointerDown(0, c[0], c[1]);
            passar(d, Dedinho.APAGAR * 0.6f);
            render(d, t[0], t[1]);
            int toques = g.ids.size();
            d.pointerDown(1, d.botaoX(), d.botaoY());
            d.update(1 / 60f);
            d.pointerUp(1, d.botaoX(), d.botaoY());
            passar(d, 0.3f);
            check(g.ids.size() > toques && d.categoria() == Dedinho.PENSAR, "apagar: outro dedo enquanto se segura só faz estrelinhas" + em);
            int notas = 0;
            for (int id : g.ids) if (id >= Som.NOTA && id < Som.NOTA + 8) notas++;
            passar(d, Dedinho.APAGAR * 0.4f - 0.2f);
            check(st.get("nivel_formas", -1) == 0 && st.get("recorde_formas", -1) == 0 && Atividade.recorde(st, "formas") == 0,
                "apagar: segurar " + Dedinho.APAGAR + " s volta as formas ao primeiro nível" + em);
            check(st.get("nivel_pares", 0) == 3 && st.get("nivel_comer", 0) == 2, "apagar: os outros jogos ficam como estavam" + em);
            passar(d, 0.7f);
            int depois = 0;
            for (int id : g.ids) if (id >= Som.NOTA && id < Som.NOTA + 8) depois++;
            check(depois - notas == 8, "apagar: notas a descer quando os níveis se apagam" + em);
            d.pointerUp(0, c[0], c[1]);
            passar(d, 1);
            check(d.ecra() == Dedinho.CASA && d.categoria() == Dedinho.PENSAR, "apagar: depois de apagar, levantar o dedo não abre o jogo" + em);
            render(d, t[0], t[1]);
            // o dedo que sai de cima do desenho não apaga
            c = d.iconeJogo(kp);
            d.pointerDown(0, c[0], c[1]);
            d.pointerMove(0, c[0] + c[2] * 2, c[1]);
            passar(d, Dedinho.APAGAR + 1);
            check(st.get("nivel_pares", 0) == 3, "apagar: o dedo que sai do desenho não apaga" + em);
            d.pointerCancel();
            passar(d, 1);
            check(d.ecra() == Dedinho.CASA, "apagar: dedo cancelado não abre nada" + em);
            // no ecrã principal: segurar uma categoria apaga todos os jogos dela
            tocar(d, d.botaoX(), d.botaoY());
            passar(d, 0.5f);
            check(d.categoria() == -1, "apagar: de volta ao ecrã principal" + em);
            c = d.icone(Dedinho.BRINQUEDOS);
            d.pointerDown(1, c[0], c[1]);
            passar(d, Dedinho.APAGAR + 0.1f);
            d.pointerUp(1, c[0], c[1]);
            passar(d, 1);
            check(st.get("nivel_cartas", -1) == 0 && st.get("recorde_cartas", -1) == 0 && st.get("nivel_blocos", -1) == 0,
                "apagar: segurar a categoria dos brinquedos apaga os níveis de todos os brinquedos" + em);
            check(st.get("nivel_pares", 0) == 3 && d.categoria() == -1, "apagar: e só esses" + em);
            // a categoria brincar não tem níveis: segurar não faz nada de especial e, ao levantar, abre
            c = d.icone(Dedinho.BRINCAR);
            d.pointerDown(0, c[0], c[1]);
            passar(d, Dedinho.APAGAR + 1);
            render(d, t[0], t[1]);
            d.pointerUp(0, c[0], c[1]);
            passar(d, 0.6f);
            check(d.categoria() == Dedinho.BRINCAR, "apagar: brincar não tem níveis e abre ao levantar o dedo" + em);
            // e o jogo apagado começa no primeiro nível
            entrar(d, Dedinho.FORMAS);
            check(((Formas) d.atividade(Dedinho.FORMAS)).nivel == 0, "apagar: as formas recomeçam no primeiro nível" + em);
        }
    }

    static void pesca() {
        for (int w : new int[]{1280, 720}) {
            int h = w == 1280 ? 720 : 1280;
            Gravador g = new Gravador();
            Store st = new Store.Memory();
            Dedinho d = novo(g, w, h, st);
            entrar(d, Dedinho.PESCA);
            Pesca p = (Pesca) d.atividade(Dedinho.PESCA);
            check(dentro(p.lagoX(), p.lagoY(), p.lagoRx(), p.lagoRy(), w, h), "pesca: o lago cabe no ecrã " + w + "x" + h);
            check(dentro(p.baldeX(), p.baldeY(), p.tam() * 1.2f, p.tam() * 1.2f, w, h), "pesca: o balde cabe no ecrã");
            check(dentro(p.pedeX(), p.pedeY(), p.pedeR() * 1.3f, p.pedeR() * 1.3f, w, h), "pesca: o balão do pedido cabe no ecrã");
            float ex = (p.pedeX() - p.lagoX()) / p.lagoRx(), ey = (p.pedeY() - p.lagoY()) / p.lagoRy();
            check(ex * ex + ey * ey > 1.2f, "pesca: o balão do pedido fica fora do lago");
            for (int ronda = 0; ronda <= Pesca.MAX_NIVEL + 1; ronda++) {
                int nivel = p.nivel;
                String em = " (nível " + nivel + ", " + w + "x" + h + ")";
                check(p.n == Pesca.N[nivel], "pesca: " + Pesca.N[nivel] + " peixes" + em);
                boolean[] cores = new boolean[Pesca.CORES.length], pads = new boolean[3];
                boolean grande = false, pequeno = false;
                for (int i = 0; i < p.n; i++) {
                    cores[p.cor[i]] = true;
                    pads[p.padrao[i]] = true;
                    if (p.grande[i]) grande = true; else pequeno = true;
                }
                int nc = 0, np = 0;
                for (boolean b : cores) if (b) nc++;
                for (boolean b : pads) if (b) np++;
                check(nc == Math.min(p.n, Pesca.NCOR[nivel]) && np == Pesca.NPAD[nivel] && pequeno == Pesca.TAM[nivel] && grande,
                    "pesca: cores, desenhos e tamanhos do nível" + em);
                int pedidos = nivel == 0 ? p.n : Pesca.PEDIDOS, erros = 0;
                for (int k = 0; k < pedidos; k++) {
                    int servem = 0;
                    for (int j = 0; j < p.n; j++) if (p.nada[j] && p.serve(j)) servem++;
                    check(servem >= 1, "pesca: há sempre um peixe como o pedido" + em);
                    int i = p.bom();
                    float tt = 0;
                    while (i < 0 && tt < 10) { passar(d, 0.1f); tt += 0.1f; i = p.bom(); }
                    check(i >= 0, "pesca: há um peixe que se pode apanhar" + em);
                    if (i < 0) break;
                    if (ronda == 2 && k == 0) {
                        // peixe que não é o pedido: oh-oh e foge
                        int j = -1;
                        for (int q = 0; q < p.n; q++)
                            if (p.nada[q] && !p.serve(q) && !p.fundo(q) && Dedinho.dist(p.px(q), p.py(q), p.px(i), p.py(i)) > p.tam() * 2) j = q;
                        if (j >= 0) {
                            int ops = g.conta(Som.OPS);
                            tocar(d, p.px(j), p.py(j));
                            check(g.conta(Som.OPS) == ops + 1 && p.estado == Pesca.LIVRE && p.erros == 1 && p.abana[j] > 0, "pesca: peixe errado faz oh-oh" + em);
                            erros = 1;
                            passar(d, Atividade.PAUSA + 0.1f);
                            i = p.bom();
                            for (tt = 0; i < 0 && tt < 10; tt += 0.1f) { passar(d, 0.1f); i = p.bom(); }
                            if (i < 0) break;
                        }
                    }
                    tocar(d, p.px(i), p.py(i));
                    check(p.estado == Pesca.DESCE && p.alvo == i, "pesca: tocar no peixe pedido faz descer o anzol" + em);
                    // enquanto o anzol desce, outro peixe tocado só abana
                    int outro = -1;
                    for (int j = 0; j < p.n; j++) if (p.nada[j] && j != i && !p.fundo(j) && Dedinho.dist(p.px(j), p.py(j), p.px(i), p.py(i)) > p.tam() * 2) outro = j;
                    if (outro >= 0) {
                        int n = g.ids.size();
                        tocar(d, p.px(outro), p.py(outro));
                        check(p.alvo == i && g.ids.size() > n && p.erros == erros, "pesca: outro peixe tocado responde mas o anzol continua" + em);
                    }
                    tt = 0;
                    while (p.nada[i] && tt < 10) { passar(d, 0.1f); tt += 0.1f; }
                    check(!p.nada[i], "pesca: o peixe fica preso quando abre a boca (" + tt + " s)" + em);
                    passar(d, Pesca.T_SOBE + Pesca.T_BALDE + 0.2f);
                    check(p.estado == Pesca.LIVRE, "pesca: o peixe vai para o balde" + em);
                    if (k % 2 == 0) render(d, w, h);
                }
                check(p.novos > 0, "pesca: festa no fim da ronda" + em);
                passar(d, Pesca.T_NOVOS + 0.1f);
                int vivos = 0;
                for (int j = 0; j < p.n; j++) if (p.nada[j]) vivos++;
                check(vivos == p.n && p.noBalde == 0, "pesca: chegam peixes novos");
                check(st.get("nivel_pesca", 0) == Atividade.ajustar(nivel, Pesca.MAX_NIVEL, erros, pedidos) && p.nivel == st.get("nivel_pesca", 0),
                    "pesca: nível ajustado e guardado" + em);
            }
            check(p.nivel == Pesca.MAX_NIVEL && st.get("recorde_pesca", 0) == Pesca.MAX_NIVEL, "pesca: chega ao último nível");
            // no último nível os peixes mergulham: debaixo de água não se apanham
            boolean[] mergulhou = new boolean[p.n];
            boolean tentou = false;
            for (int k = 0; k < 120; k++) {
                passar(d, 0.1f);
                for (int j = 0; j < p.n; j++) if (p.fundo(j)) mergulhou[j] = true;
                for (int j = 0; j < p.n && !tentou && p.estado == Pesca.LIVRE; j++)
                    if (p.nada[j] && p.fundo(j)) {
                        boolean sozinho = true;
                        for (int q = 0; q < p.n; q++) if (q != j && p.nada[q] && Dedinho.dist(p.px(q), p.py(q), p.px(j), p.py(j)) < p.tam() * 2) sozinho = false;
                        if (!sozinho) continue;
                        int e = p.erros;
                        tocar(d, p.px(j), p.py(j));
                        check(p.estado == Pesca.LIVRE && p.erros == e, "pesca: peixe debaixo de água não se apanha nem é erro");
                        tentou = true;
                        render(d, w, h);
                    }
            }
            check(tentou, "pesca: tocou-se num peixe debaixo de água");
            for (int j = 0; j < p.n; j++) check(mergulhou[j], "pesca: o peixe " + j + " mergulha de vez em quando");
            // tocar no balão lembra o pedido; tocar na água faz chape
            p.pedeT = 5;
            tocar(d, p.pedeX(), p.pedeY());
            check(p.pedeT < 0.1f, "pesca: tocar no balão lembra o peixe pedido");
            int sp = g.conta(Som.SPLASH);
            float[] vazio = null;
            for (int a = 0; a < 16 && vazio == null; a++) {
                float x = p.lagoX() + (float) Math.cos(a * 0.4) * p.lagoRx() * 0.1f, y = p.lagoY() + (float) Math.sin(a * 0.4) * p.lagoRy() * 0.1f;
                boolean livre = true;
                for (int j = 0; j < p.n; j++) if (Dedinho.dist(x, y, p.px(j), p.py(j)) < p.tam() * 2) livre = false;
                if (livre) vazio = new float[]{x, y};
            }
            if (vazio != null && p.estado == Pesca.LIVRE) {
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
            for (int ronda = 0; ronda <= Argolas.MAX_NIVEL + 1; ronda++) {
                passar(d, 1);
                int nivel = a.nivel;
                String em = " (nível " + nivel + ", " + w + "x" + h + ")";
                check(a.n == Argolas.N[nivel], "argolas: " + Argolas.N[nivel] + " argolas" + em);
                float e = a.escChao();
                for (int i = 0; i < a.n; i++) {
                    check(dentro(a.chaoX(i), a.chaoY(i), a.largura(i) * e / 2, a.hr(), w, h), "argolas: argola " + i + " dentro do ecrã" + em);
                    check(Dedinho.dist(a.chaoX(i), a.chaoY(i), d.botaoX(), d.botaoY()) > a.largura(i) * e / 2 + d.botaoR(), "argolas: argola longe do botão da casa" + em);
                    if (i > 0) check(a.largura(i) < a.largura(i - 1) * 0.95f, "argolas: cada argola é mais pequena do que a anterior" + em);
                    check(a.largura(i) * e > Math.min(w, h) * 0.08f, "argolas: argolas grandes que cheguem para um dedo" + em);
                    for (int j = 0; j < i; j++) {
                        check(Math.abs(a.chaoX(i) - a.chaoX(j)) > (a.largura(i) + a.largura(j)) * e / 2 || Math.abs(a.chaoY(i) - a.chaoY(j)) > a.hr() * 1.5f,
                            "argolas: argolas no chão sem se tocarem" + em);
                        if (nivel >= Argolas.MESMA_COR) check(a.cor[i] == a.cor[j], "argolas: no último nível são todas da mesma cor" + em);
                        else check(a.cor[i] != a.cor[j], "argolas: argolas de cores diferentes" + em);
                    }
                    if (nivel < Argolas.BARALHADAS) check(a.cor[i] == Argolas.CORES[i], "argolas: nos primeiros níveis as cores seguem o arco-íris" + em);
                    check(Math.abs(a.chaoX(i) - a.pauX()) > a.largura(i) * e / 2 + a.hr() || a.chaoY(i) - a.hr() > a.baseY(), "argolas: argola no chão longe do pau" + em);
                }
                check(a.pauTopo() > 0 && a.baseY() < h, "argolas: o pau cabe no ecrã" + em);
                int erros = 0;
                if (ronda == 1) {
                    int pequena = a.n - 1, ops = g.conta(Som.OPS);
                    arrastar(d, a.x[pequena], a.y[pequena], a.pauX(), a.pauTopo() - a.hr());
                    check(g.conta(Som.OPS) == ops + 1 && a.ordem[pequena] < 0, "argolas: argola pequena primeiro faz oh-oh");
                    passar(d, Atividade.PAUSA + 0.1f);
                    check(perto(a.y[pequena], a.chaoY(pequena), 3), "argolas: a argola volta para o chão");
                    erros = 1;
                }
                for (int i = 0; i < a.n; i++) {
                    arrastar(d, a.x[i], a.y[i], a.pauX() + a.hr() * 0.5f, a.pauTopo() - a.hr());
                    check(a.ordem[i] == i, "argolas: a argola " + i + " entra no pau" + em);
                    passar(d, 0.3f);
                }
                check(a.vivo > 0 && a.postas == a.n, "argolas: torre pronta ganha cabeça");
                check(a.pilhaY(a.n - 1) - a.hr() > 0, "argolas: a torre cabe no ecrã" + em);
                passar(d, Argolas.VIVO + 0.1f);
                render(d, w, h);
                check(st.get("nivel_argolas", 0) == Atividade.ajustar(nivel, Argolas.MAX_NIVEL, erros, a.n), "argolas: nível ajustado e guardado" + em);
            }
            check(a.nivel == Argolas.MAX_NIVEL && st.get("recorde_argolas", 0) == Argolas.MAX_NIVEL, "argolas: chega ao último nível");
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

    /**
     * Erros: depois de um erro há uma pausa em que os toques não jogam; com erros a mais para festa a ronda acaba
     * sem festa nem nível acima; com mais de um erro por pergunta recomeça, e duas vezes seguidas desce um nível.
     * Nos pares errar faz parte do jogo: sem pausa, mas sem festa com muitos erros.
     */
    static void regrasErros() {
        Gravador g = new Gravador();
        Store st = new Store.Memory();
        st.put("nivel_sombras", 3);
        st.put("recorde_sombras", 3);
        Dedinho d = novo(g, 1280, 720, st);
        entrar(d, Dedinho.SOMBRAS);
        Sombras s = (Sombras) d.atividade(Dedinho.SOMBRAS);
        // pausa: logo a seguir a um erro, a sombra certa não resolve (mas o toque responde)
        int errada = (s.certo + 1) % s.k;
        tocar(d, s.sx(errada), s.sy(errada));
        check(s.erros == 1 && s.pausa > 0, "erros: depois de um erro há uma pausa");
        int n = g.ids.size();
        tocar(d, s.sx(s.certo), s.sy(s.certo));
        check(s.resolvido == 0 && g.ids.size() > n, "erros: durante a pausa o toque responde mas não joga");
        render(d, 1280, 720);
        passar(d, Atividade.PAUSA);
        check(s.pausa == 0, "erros: a pausa acaba");
        // mais dois erros (3 em 4 perguntas): a ronda acaba sem festa e o nível fica
        for (int e = 0; e < 2; e++) {
            errada = (s.certo + 1) % s.k;
            tocar(d, s.sx(errada), s.sy(errada));
            passar(d, Atividade.PAUSA + 0.1f);
        }
        int viva = g.conta(Som.VIVA), ding = g.conta(Som.DING);
        for (int q = 0; q < Sombras.PERGUNTAS; q++) {
            tocar(d, s.sx(s.certo), s.sy(s.certo));
            passar(d, Sombras.RESOLVE + 0.1f);
        }
        check(s.erros == 3 && s.festa > 0, "erros: a ronda acaba com 3 erros");
        check(g.conta(Som.VIVA) == viva && g.conta(Som.DING) == ding + 1, "erros: com erros a mais para festa, só um ding");
        passar(d, 3);
        check(st.get("nivel_sombras", 0) == 3 && s.nivel == 3, "erros: sem ronda bem feita o nível não sobe");
        // mais de um erro por pergunta: a ronda recomeça no mesmo nível, sem som de derrota
        int vira = g.conta(Som.VIRA);
        for (int e = 0; e <= Sombras.PERGUNTAS; e++) {
            errada = (s.certo + 1) % s.k;
            tocar(d, s.sx(errada), s.sy(errada));
            if (e < Sombras.PERGUNTAS) check(!s.recomecar, "erros: ainda não recomeça (" + (e + 1) + " erros)");
            else check(s.recomecar, "erros: o quinto erro recomeça a ronda");
            passar(d, Atividade.PAUSA / 2);
            render(d, 1280, 720);
            passar(d, Atividade.PAUSA / 2 + 0.1f);
        }
        passar(d, 0.5f);
        check(s.erros == 0 && s.pergunta == 0 && s.nivel == 3 && s.recomecos == 1 && g.conta(Som.VIRA) > vira,
            "erros: com erros a mais a ronda recomeça no mesmo nível");
        // segunda vez seguida: desce um nível (o recorde fica)
        for (int e = 0; e <= Sombras.PERGUNTAS; e++) {
            errada = (s.certo + 1) % s.k;
            tocar(d, s.sx(errada), s.sy(errada));
            passar(d, Atividade.PAUSA + 0.1f);
        }
        check(s.nivel == 2 && s.k == Sombras.K[2] && st.get("nivel_sombras", 0) == 2 && Atividade.recorde(st, "sombras") == 3
            && s.recomecos == 0, "erros: dois recomeços seguidos descem um nível");
        // uma ronda bem feita sobe e tem festa
        viva = g.conta(Som.VIVA);
        for (int q = 0; q < Sombras.PERGUNTAS; q++) {
            tocar(d, s.sx(s.certo), s.sy(s.certo));
            passar(d, Sombras.RESOLVE + 0.1f);
        }
        passar(d, 3);
        check(g.conta(Som.VIVA) > viva && s.nivel == 3, "erros: ronda sem erros tem festa e sobe");
        // voltar a entrar no jogo começa sem pausa
        errada = (s.certo + 1) % s.k;
        tocar(d, s.sx(errada), s.sy(errada));
        entrar(d, Dedinho.SOMBRAS);
        check(s.pausa == 0 && !s.recomecar, "erros: entrar outra vez no jogo começa sem pausa");
        // pares: errar não faz pausa, mas com muitos erros não há festa nem sobe
        Gravador g2 = new Gravador();
        Store st2 = new Store.Memory();
        Dedinho d2 = novo(g2, 1280, 720, st2);
        entrar(d2, Dedinho.PARES);
        Pares p = (Pares) d2.atividade(Dedinho.PARES);
        int a = 0, b = 1;
        while (p.animal[b] == p.animal[a]) b++;
        for (int e = 0; e <= p.n; e++) {
            tocar(d2, p.cx(a), p.cy(a));
            tocar(d2, p.cx(b), p.cy(b));
            check(p.pausa == 0 && p.estado[b] == Pares.CIMA, "pares: errar não faz pausa");
            passar(d2, 1.5f);
        }
        viva = g2.conta(Som.VIVA);
        ding = g2.conta(Som.DING);
        for (int i = 0; i < p.n; i++) {
            if (p.estado[i] == Pares.FEITO) continue;
            int j = i + 1;
            while (p.animal[j] != p.animal[i]) j++;
            tocar(d2, p.cx(i), p.cy(i));
            tocar(d2, p.cx(j), p.cy(j));
        }
        passar(d2, 4);
        check(g2.conta(Som.VIVA) == viva && g2.conta(Som.DING) == ding + 1 && st2.get("nivel_pares", 0) == 0,
            "pares: com muitos erros não há festa nem sobe");
        // cartas: carregar em todas as cartas, uma a uma, não faz subir e quase nunca dá festa
        Gravador g3 = new Gravador();
        Store st3 = new Store.Memory();
        st3.put("nivel_cartas", 6);
        Dedinho d3 = novo(g3, 1280, 720, st3);
        entrar(d3, Dedinho.CARTAS);
        Cartas c = (Cartas) d3.atividade(Dedinho.CARTAS);
        viva = g3.conta(Som.VIVA);
        int k = 0, rec = 0, maior = c.nivel;
        boolean antes = false;
        for (int t = 0; t < 5 * 60 * 5; t++) {
            if (c.estado == Cartas.CRIANCA) {
                k = (k + 1) % (c.maoN + 1);
                if (k == c.maoN) tocar(d3, c.baralhoX(), c.baralhoY());
                else tocar(d3, c.mx[k], c.my[k]);
            }
            if (c.recomecar && !antes) rec++;
            antes = c.recomecar;
            passar(d3, 0.2f);
            maior = Math.max(maior, c.nivel);
        }
        int festas = g3.conta(Som.VIVA) - viva;
        check(maior == 6 && c.nivel < 6 && rec > 2 * festas, "cartas: carregar em tudo não sobe de nível (nível " + c.nivel
            + ", " + festas + " festas, " + rec + " recomeços)");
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
        blocosModelos();
        cartas();
        cartasBaralho();
        pesca();
        argolas();
        bolo();
        presentes();
        caderneta();
        formas();
        pares();
        sombras();
        puzzle();
        regrasErros();
        dicas();
        apagarNiveis();
        caos();
        System.out.println(feitas + " verificações");
        System.out.println(falhas == 0 ? "ALL PASS" : falhas + " FALHAS");
        if (falhas > 0) System.exit(1);
    }
}
