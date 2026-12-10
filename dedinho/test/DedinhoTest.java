package pt.dedinho.core;

import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.Random;

import pt.setorzero.core.DesktopGfx;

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

    static Dedinho novo(Gravador g, int w, int h) {
        Dedinho d = new Dedinho(g);
        d.resize(w, h);
        return d;
    }

    static void entrar(Dedinho d, int ecra) {
        float[] c = d.icone(ecra - 1);
        tocar(d, c[0], c[1]);
        passar(d, 0.6f);
        check(d.ecra() == ecra, "o desenho " + ecra + " do menu abre a brincadeira " + ecra + " (está em " + d.ecra() + ")");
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
        for (int e = Dedinho.BALOES; e <= Dedinho.ANIMAIS; e++) {
            entrar(d, e);
            tocar(d, d.botaoX(), d.botaoY());
            passar(d, 0.4f);
            check(d.ecra() == Dedinho.CASA, "o botão da casa volta ao menu");
        }
        check(g.conta(Som.VIVA) >= 4, "entrar numa brincadeira faz festa");
        // ao alto: os desenhos ficam 2×2 e continuam dentro do ecrã
        d.resize(720, 1280);
        for (int i = 0; i < 4; i++) {
            float[] c = d.icone(i);
            check(c[0] - c[2] >= 0 && c[0] + c[2] <= 720 && c[1] - c[2] >= 0 && c[1] + c[2] <= 1280, "desenho " + i + " dentro do ecrã ao alto");
        }
        // um toque fora dos desenhos não muda de ecrã, mas tem resposta
        int antes = g.ids.size();
        d.resize(1280, 720);
        tocar(d, 640, 40);
        passar(d, 1);
        check(d.ecra() == Dedinho.CASA && g.ids.size() > antes, "toque no vazio dá som e fica no menu");
    }

    static void voltar() {
        Dedinho d = novo(new Gravador(), 1280, 720);
        entrar(d, Dedinho.PINTAR);
        check(d.back() && d.ecra() == Dedinho.CASA, "voltar numa brincadeira leva ao menu");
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
            for (int id : g.ids) if (id >= Som.GATO && id <= Som.VACA) vozes++;
            check(vozes == n, "cada arbusto tocado faz falar um animal (" + vozes + "/" + n + ", " + w + "x" + h + ")");
            for (int i = 0; i < n; i++) check(a.p[i] > 0.8f, "o animal " + i + " espreita");
            // tocar no animal à vista faz falar outra vez
            tocar(d, a.bx(0), a.ay(0));
            passar(d, 0.1f);
            int depois = 0;
            for (int id : g.ids) if (id >= Som.GATO && id <= Som.VACA) depois++;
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
        for (int e = Dedinho.BALOES; e <= Dedinho.ANIMAIS; e++) {
            Dedinho d = novo(new Gravador(), 1280, 720);
            entrar(d, e);
            passar(d, Dedinho.DICA + 1);
            float[] p = d.atividade(e).dica();
            if (e != Dedinho.BALOES) check(p != null, "a brincadeira " + e + " mostra a mão de ajuda");
            if (p != null) check(p[0] >= 0 && p[0] <= 1280 && p[1] >= 0 && p[1] <= 720, "a mão de ajuda fica dentro do ecrã");
            render(d, 1280, 720);
        }
    }

    /** Uma criança a carregar em tudo, com vários dedos e a palma da mão, em vários tamanhos de ecrã. */
    static void caos() {
        Random r = new Random(1);
        int[][] tamanhos = {{1280, 720}, {720, 1280}, {2400, 1080}, {320, 240}, {1, 1}};
        Dedinho d = novo(new Gravador(), 1280, 720);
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
    }

    public static void main(String[] args) {
        sons();
        menu();
        voltar();
        baloes();
        pintar();
        xilofone();
        animais();
        dicas();
        caos();
        System.out.println(falhas == 0 ? "ALL PASS" : falhas + " FALHAS");
        if (falhas > 0) System.exit(1);
    }
}
