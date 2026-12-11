package pt.dedinho.core;

import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.File;

import javax.imageio.ImageIO;

import pt.setorzero.core.DesktopGfx;
import pt.setorzero.core.Store;

/** Capturas de ecrã PNG de cada ecrã (para ver no computador; não corre no CI). Uso: Capturas <pasta>. */
public final class Capturas {
    public static void main(String[] args) throws Exception {
        File dir = new File(args.length > 0 ? args[0] : "build/capturas-dedinho");
        dir.mkdirs();
        int[][] tamanhos = {{1280, 720}, {720, 1280}};
        for (int[] t : tamanhos) {
            String suf = t[0] > t[1] ? "" : "-alto";
            Store st = new Store.Memory();
            st.put("premio_pontos", -100000000);
            for (int i = 0; i < Premios.TOTAL; i += 3) st.put("auto_" + i, 1);
            st.put("auto_" + Arte.LEAO, 1);
            // níveis a meio, para se verem as contas nos menus
            st.put("recorde_cartas", 5);
            st.put("nivel_cartas", 3);
            st.put("recorde_pesca", 2);
            st.put("recorde_formas", 7);
            st.put("nivel_formas", 6);
            Dedinho d = new Dedinho(Som.NADA, st);
            d.resize(t[0], t[1]);
            DedinhoTest.passar(d, 1);
            gravar(d, t, new File(dir, "0-menu" + suf + ".png"));
            DedinhoTest.passar(d, Dedinho.DICA + 0.9f);
            gravar(d, t, new File(dir, "0-menu-ajuda" + suf + ".png"));
            String[] cats = {"brincar", "brinquedos", "pensar"};
            for (int c = 0; c < Dedinho.CATEGORIAS; c++) {
                float[] ic = d.icone(c);
                DedinhoTest.tocar(d, ic[0], ic[1]);
                DedinhoTest.passar(d, 1.2f);
                gravar(d, t, new File(dir, "0-categoria-" + cats[c] + suf + ".png"));
                if (c == Dedinho.PENSAR) {
                    // pais: o dedo pousado nas formas, a meio do tempo para voltar ao primeiro nível
                    float[] f = d.iconeJogo((Dedinho.FORMAS - 1) % Dedinho.POR_CATEGORIA);
                    d.pointerDown(0, f[0], f[1]);
                    DedinhoTest.passar(d, (Dedinho.SEGURA_MIN + Dedinho.APAGAR) / 2);
                    gravar(d, t, new File(dir, "0-apagar" + suf + ".png"));
                    d.pointerCancel();
                    DedinhoTest.passar(d, 0.5f);
                }
                d.back();
                DedinhoTest.passar(d, 0.5f);
            }

            DedinhoTest.entrar(d, Dedinho.BALOES);
            DedinhoTest.passar(d, 4);
            Baloes b = (Baloes) d.atividade(Dedinho.BALOES);
            if (b.n > 0) DedinhoTest.tocar(d, b.bx(0), b.y[0]);
            DedinhoTest.passar(d, 0.12f);
            gravar(d, t, new File(dir, "1-baloes" + suf + ".png"));

            d.back();
            DedinhoTest.entrar(d, Dedinho.PINTAR);
            for (int k = 0; k < 3; k++) {
                d.pointerDown(k, t[0] * (0.2f + 0.25f * k), t[1] * 0.3f);
                for (int i = 0; i < 90; i++) {
                    d.pointerMove(k, t[0] * (0.2f + 0.25f * k) + (float) Math.sin(i * 0.07) * t[0] * 0.12f,
                        t[1] * (0.3f + i * 0.005f) + (float) Math.cos(i * 0.11) * t[1] * 0.05f);
                    d.update(1 / 60f);
                }
                d.pointerUp(k, 0, 0);
            }
            gravar(d, t, new File(dir, "2-pintar" + suf + ".png"));

            d.back();
            DedinhoTest.entrar(d, Dedinho.XILOFONE);
            Xilofone x = (Xilofone) d.atividade(Dedinho.XILOFONE);
            DedinhoTest.tocar(d, x.centro(2), x.cy());
            DedinhoTest.passar(d, 0.15f);
            DedinhoTest.tocar(d, x.centro(5), x.cy());
            DedinhoTest.passar(d, 0.1f);
            gravar(d, t, new File(dir, "3-xilofone" + suf + ".png"));
            for (int k = 0; k < 6; k++) { DedinhoTest.tocar(d, x.centro(x.acesa()), x.cy()); DedinhoTest.passar(d, 0.3f); }
            DedinhoTest.passar(d, 0.5f);
            gravar(d, t, new File(dir, "3-xilofone-cancao" + suf + ".png"));

            d.back();
            DedinhoTest.entrar(d, Dedinho.ANIMAIS);
            Animais a = (Animais) d.atividade(Dedinho.ANIMAIS);
            DedinhoTest.passar(d, 0.5f);
            for (int i = 0; i < a.quantos(); i += 2) DedinhoTest.tocar(d, a.bx(i), a.by());
            DedinhoTest.passar(d, 0.5f);
            gravar(d, t, new File(dir, "4-animais" + suf + ".png"));
            DedinhoTest.passar(d, 6);
            for (int i = 1; i < a.quantos(); i += 2) DedinhoTest.tocar(d, a.bx(i), a.by());
            DedinhoTest.passar(d, 0.45f);
            gravar(d, t, new File(dir, "4-animais-b" + suf + ".png"));
            DedinhoTest.passar(d, Dedinho.DICA + 3);
            gravar(d, t, new File(dir, "4-animais-ajuda" + suf + ".png"));

            d.back();
            DedinhoTest.entrar(d, Dedinho.CADERNETA);
            Caderneta cd = (Caderneta) d.atividade(Dedinho.CADERNETA);
            DedinhoTest.tocar(d, cd.cx(Arte.LEAO), cd.cy(Arte.LEAO));
            DedinhoTest.passar(d, 0.15f);
            gravar(d, t, new File(dir, "5-caderneta" + suf + ".png"));

            DedinhoTest.entrar(d, Dedinho.BLOCOS);
            Blocos bl = (Blocos) d.atividade(Dedinho.BLOCOS);
            for (int r = 0; r < 2; r++) {
                DedinhoTest.passar(d, 1);
                for (int q = 0; q < bl.n; q++) {
                    int[] pr = bl.proximo();
                    DedinhoTest.arrastar(d, bl.x[pr[0]], bl.y[pr[0]], bl.lugarX(pr[1]), bl.lugarY(pr[1]));
                    DedinhoTest.passar(d, 0.2f);
                }
                DedinhoTest.passar(d, Blocos.VIVO + 0.2f);
            }
            DedinhoTest.passar(d, 1);
            int[] pr = bl.proximo();
            DedinhoTest.arrastar(d, bl.x[pr[0]], bl.y[pr[0]], bl.lugarX(pr[1]), bl.lugarY(pr[1]));
            DedinhoTest.passar(d, 0.5f);
            pr = bl.proximo();
            d.pointerDown(0, bl.x[pr[0]], bl.y[pr[0]]);
            d.pointerMove(0, bl.x[pr[0]] - t[0] * 0.05f, bl.y[pr[0]] - t[1] * 0.15f);
            DedinhoTest.passar(d, 0.3f);
            gravar(d, t, new File(dir, "6-blocos" + suf + ".png"));
            d.pointerUp(0, 0, 0);
            DedinhoTest.passar(d, 0.5f);
            for (int q = 0; q < 10 && !bl.pronto(); q++) {
                pr = bl.proximo();
                DedinhoTest.arrastar(d, bl.x[pr[0]], bl.y[pr[0]], bl.lugarX(pr[1]), bl.lugarY(pr[1]));
                DedinhoTest.passar(d, 0.2f);
            }
            DedinhoTest.passar(d, 0.2f);
            gravar(d, t, new File(dir, "6-blocos-vivo" + suf + ".png"));
            DedinhoTest.passar(d, 4);
            DedinhoTest.passar(d, Dedinho.DICA + 1.2f);
            gravar(d, t, new File(dir, "6-blocos-ajuda" + suf + ".png"));

            DedinhoTest.entrar(d, Dedinho.CARTAS);
            Cartas ca = (Cartas) d.atividade(Dedinho.CARTAS);
            DedinhoTest.passar(d, 1.6f);
            if (ca.servem() > 0) DedinhoTest.tocar(d, ca.mx[ca.primeiraQueServe()], ca.my[ca.primeiraQueServe()]);
            DedinhoTest.passar(d, 1.6f);
            gravar(d, t, new File(dir, "7-cartas" + suf + ".png"));
            DedinhoTest.passar(d, Dedinho.DICA + 1.2f);
            gravar(d, t, new File(dir, "7-cartas-ajuda" + suf + ".png"));

            DedinhoTest.entrar(d, Dedinho.PESCA);
            Pesca pe = (Pesca) d.atividade(Dedinho.PESCA);
            DedinhoTest.tocar(d, pe.px(0), pe.py(0));
            for (int q = 0; q < 50 && pe.nada[0]; q++) DedinhoTest.passar(d, 0.1f);
            DedinhoTest.passar(d, Pesca.T_SOBE + Pesca.T_BALDE + 0.2f);
            DedinhoTest.tocar(d, pe.px(1), pe.py(1));
            for (int q = 0; q < 50 && pe.nada[1]; q++) DedinhoTest.passar(d, 0.1f);
            DedinhoTest.passar(d, 0.4f);
            gravar(d, t, new File(dir, "8-pesca" + suf + ".png"));

            DedinhoTest.entrar(d, Dedinho.ARGOLAS);
            Argolas ar = (Argolas) d.atividade(Dedinho.ARGOLAS);
            DedinhoTest.passar(d, 1);
            for (int i = 0; i < 2; i++) DedinhoTest.arrastar(d, ar.x[i], ar.y[i], ar.pauX(), ar.pauTopo() - ar.hr());
            DedinhoTest.passar(d, 0.6f);
            gravar(d, t, new File(dir, "9-argolas" + suf + ".png"));
            for (int i = 2; i < ar.n; i++) DedinhoTest.arrastar(d, ar.x[i], ar.y[i], ar.pauX(), ar.pauTopo() - ar.hr());
            DedinhoTest.passar(d, 0.8f);
            gravar(d, t, new File(dir, "9-argolas-vivo" + suf + ".png"));

            DedinhoTest.entrar(d, Dedinho.BOLO);
            Bolo bo = (Bolo) d.atividade(Dedinho.BOLO);
            DedinhoTest.passar(d, 1);
            DedinhoTest.arrastar(d, bo.ix[0], bo.iy[0], bo.tigX(), bo.tigY());
            d.pointerDown(0, bo.ix[1], bo.iy[1]);
            d.pointerMove(0, bo.ix[1] - t[0] * 0.08f, bo.iy[1] - t[1] * 0.12f);
            DedinhoTest.passar(d, 0.3f);
            gravar(d, t, new File(dir, "10-bolo" + suf + ".png"));
            d.pointerUp(0, 0, 0);
            DedinhoTest.passar(d, 0.5f);
            for (int i = 1; i < Bolo.ING; i++) DedinhoTest.arrastar(d, bo.ix[i], bo.iy[i], bo.tigX(), bo.tigY());
            d.pointerDown(0, bo.tigX() + bo.tigR() * 0.5f, bo.tigY());
            for (int k = 1; k <= 60; k++) {
                double ang = k * 0.15;
                d.pointerMove(0, bo.tigX() + (float) Math.cos(ang) * bo.tigR() * 0.5f, bo.tigY() + (float) Math.sin(ang) * bo.tigR() * 0.2f);
                d.update(1 / 60f);
            }
            gravar(d, t, new File(dir, "10-bolo-mexer" + suf + ".png"));
            for (int k = 61; k <= 200 && bo.fase == Bolo.MEXER; k++) {
                double ang = k * 0.15;
                d.pointerMove(0, bo.tigX() + (float) Math.cos(ang) * bo.tigR() * 0.5f, bo.tigY() + (float) Math.sin(ang) * bo.tigR() * 0.2f);
                d.update(1 / 60f);
            }
            d.pointerUp(0, 0, 0);
            DedinhoTest.passar(d, 0.8f);
            gravar(d, t, new File(dir, "10-bolo-forno" + suf + ".png"));
            DedinhoTest.tocar(d, bo.fornoX(), bo.fornoY());
            DedinhoTest.passar(d, Bolo.T_COZE + 1.2f);
            for (int i = 0; i < 3; i++) DedinhoTest.arrastar(d, bo.ex[i], bo.ey[i], bo.boloX() + (i - 2) * bo.boloW() * 0.15f, bo.boloY() - bo.boloH() * 0.45f);
            DedinhoTest.passar(d, 0.5f);
            gravar(d, t, new File(dir, "10-bolo-enfeitar" + suf + ".png"));
            for (int i = 3; i < Bolo.ENFEITES; i++) DedinhoTest.arrastar(d, bo.ex[i], bo.ey[i], bo.boloX() + (i - 2) * bo.boloW() * 0.15f, bo.boloY() - bo.boloH() * 0.45f);
            DedinhoTest.passar(d, 1);
            DedinhoTest.tocar(d, bo.velaX(0), bo.velaY(0));
            DedinhoTest.passar(d, 0.3f);
            gravar(d, t, new File(dir, "10-bolo-velas" + suf + ".png"));

            d.back();
            DedinhoTest.entrar(d, Dedinho.COMER);
            Comer cm = (Comer) d.atividade(Dedinho.COMER);
            DedinhoTest.passar(d, Comer.T_ENTRA + 0.3f);
            gravar(d, t, new File(dir, "11-comer" + suf + ".png"));
            int ci = cm.certa();
            d.pointerDown(0, cm.x[ci], cm.y[ci]);
            for (int k = 1; k <= 10; k++) {
                d.pointerMove(0, cm.x[ci] + (cm.bocaX() + cm.s() * 1.2f - cm.x[ci]) * 0.1f, cm.y[ci] + (cm.bocaY() - cm.y[ci]) * 0.1f);
                d.update(1 / 60f);
            }
            gravar(d, t, new File(dir, "11-comer-perto" + suf + ".png"));
            d.pointerUp(0, 0, 0);
            DedinhoTest.arrastar(d, cm.x[ci], cm.y[ci], cm.bocaX(), cm.bocaY());
            DedinhoTest.passar(d, 0.5f);
            gravar(d, t, new File(dir, "11-comer-nham" + suf + ".png"));
            DedinhoTest.passar(d, 3);
            DedinhoTest.passar(d, Dedinho.DICA + 1.5f);
            gravar(d, t, new File(dir, "11-comer-ajuda" + suf + ".png"));

            d.back();
            DedinhoTest.entrar(d, Dedinho.FORMAS);
            Formas f = (Formas) d.atividade(Dedinho.FORMAS);
            for (int r = 0; r < 2; r++) {
                DedinhoTest.passar(d, 1);
                for (int i = 0; i < f.n; i++) DedinhoTest.arrastar(d, f.x[i], f.y[i], f.buracoX(f.buraco[i]), f.buracoY(f.buraco[i]));
                DedinhoTest.passar(d, 3);
            }
            DedinhoTest.passar(d, 1);
            DedinhoTest.arrastar(d, f.x[0], f.y[0], f.buracoX(f.buraco[0]), f.buracoY(f.buraco[0]));
            DedinhoTest.passar(d, 0.5f);
            d.pointerDown(0, f.x[1], f.y[1]);
            d.pointerMove(0, f.x[1] + t[0] * 0.05f, f.y[1] - t[1] * 0.2f);
            gravar(d, t, new File(dir, "12-formas" + suf + ".png"));
            d.pointerUp(0, 0, 0);
            DedinhoTest.passar(d, Dedinho.DICA + 1.2f);
            gravar(d, t, new File(dir, "12-formas-ajuda" + suf + ".png"));

            d.back();
            DedinhoTest.entrar(d, Dedinho.PARES);
            Pares p = (Pares) d.atividade(Dedinho.PARES);
            for (int r = 0; r < 2; r++) {
                for (int i = 0; i < p.n; i++) {
                    if (p.estado[i] == Pares.FEITO) continue;
                    int j = i + 1;
                    while (p.animal[j] != p.animal[i]) j++;
                    DedinhoTest.tocar(d, p.cx(i), p.cy(i));
                    DedinhoTest.tocar(d, p.cx(j), p.cy(j));
                }
                DedinhoTest.passar(d, 4);
            }
            int a0 = 0, a1 = 1;
            while (p.animal[a1] != p.animal[a0]) a1++;
            DedinhoTest.tocar(d, p.cx(a0), p.cy(a0));
            DedinhoTest.tocar(d, p.cx(a1), p.cy(a1));
            int c = 1;
            while (c == a1) c++;
            DedinhoTest.passar(d, 0.4f);
            DedinhoTest.tocar(d, p.cx(c), p.cy(c));
            DedinhoTest.passar(d, 0.08f);
            gravar(d, t, new File(dir, "13-pares" + suf + ".png"));

            d.back();
            DedinhoTest.entrar(d, Dedinho.SOMBRAS);
            Sombras so = (Sombras) d.atividade(Dedinho.SOMBRAS);
            for (int q = 0; q < 5; q++) {
                DedinhoTest.tocar(d, so.sx(so.certo), so.sy(so.certo));
                DedinhoTest.passar(d, Sombras.RESOLVE + 0.1f);
            }
            DedinhoTest.passar(d, 3);
            DedinhoTest.tocar(d, so.sx((so.certo + 1) % so.k), so.sy((so.certo + 1) % so.k));
            DedinhoTest.passar(d, 0.1f);
            gravar(d, t, new File(dir, "14-sombras" + suf + ".png"));
            DedinhoTest.tocar(d, so.sx(so.certo), so.sy(so.certo));
            DedinhoTest.passar(d, 0.75f);
            gravar(d, t, new File(dir, "14-sombras-certo" + suf + ".png"));

            d.back();
            DedinhoTest.entrar(d, Dedinho.PUZZLE);
            Puzzle pz = (Puzzle) d.atividade(Dedinho.PUZZLE);
            for (int r = 0; r < 3; r++) {
                DedinhoTest.passar(d, 1);
                for (int k = 0; k < 10; k++) {
                    int i = -1;
                    for (int j = pz.n - 1; j >= 0 && i < 0; j--) if (!pz.posta[pz.ordem[j]]) i = pz.ordem[j];
                    if (i < 0) break;
                    DedinhoTest.arrastar(d, pz.x[i], pz.y[i], pz.lugarX(i), pz.lugarY(i));
                }
                DedinhoTest.passar(d, 3.5f);
            }
            DedinhoTest.passar(d, 1);
            for (int k = 0; k < 2; k++) {
                int i = pz.ordem[pz.n - 1];
                DedinhoTest.arrastar(d, pz.x[i], pz.y[i], pz.lugarX(i), pz.lugarY(i));
            }
            DedinhoTest.passar(d, 1);
            gravar(d, t, new File(dir, "15-puzzle" + suf + ".png"));

            // presente: a cair, fechado à espera, aberto
            st.put("premio_pontos", 0);
            Dedinho dp = new Dedinho(Som.NADA, st);
            dp.resize(t[0], t[1]);
            DedinhoTest.entrar(dp, Dedinho.ANIMAIS);
            dp.premio(dp.premios.limiar(), 0);
            DedinhoTest.passar(dp, Premios.T_CAI * 0.6f);
            gravar(dp, t, new File(dir, "16-presente-cai" + suf + ".png"));
            DedinhoTest.passar(dp, 3.5f);
            gravar(dp, t, new File(dir, "16-presente" + suf + ".png"));
            DedinhoTest.tocar(dp, t[0] / 2f, t[1] / 2f);
            DedinhoTest.passar(dp, 0.7f);
            gravar(dp, t, new File(dir, "16-presente-aberto" + suf + ".png"));
            DedinhoTest.passar(dp, 3);
            dp.back();
            DedinhoTest.passar(dp, 1);
            gravar(dp, t, new File(dir, "0-categoria-novidade" + suf + ".png"));
            dp.back();
            DedinhoTest.passar(dp, 1);
            gravar(dp, t, new File(dir, "0-menu-novidade" + suf + ".png"));
        }
        for (int[] t : tamanhos) niveis(dir, t, t[0] > t[1] ? "" : "-alto");
        // todos os animais, a falar e calados
        Dedinho d = new Dedinho(Som.NADA, new Store.Memory());
        int largura = Arte.ANIMAIS * 200;
        BufferedImage img = new BufferedImage(largura, 900, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = img.createGraphics();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_OFF);
        DesktopGfx g = new DesktopGfx(g2);
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.color(0xFFE3F6FF);
        g.fillRect(0, 0, largura, 900);
        for (int k = 0; k < Arte.ANIMAIS; k++) {
            Arte.animal(g, k, 100 + k * 200, 110, 70, 1, false);
            Arte.animal(g, k, 100 + k * 200, 320, 70, 1, true);
            Arte.animal(new Arte.Silhueta(g, 0xFF455A64), k, 100 + k * 200, 520, 70, 1, false);
            Objetos.comida(g, k, 100 + k * 200, 700, 50, 1);
            Objetos.coisa(g, k, 100 + k * 200, 830, 50, 1);
        }
        Arte.mao(g, largura - 50, 40, 60);
        g2.dispose();
        ImageIO.write(img, "png", new File(dir, "animais.png"));
        folhaCartas(dir);
        System.out.println("Capturas em " + dir);
    }

    /** n<nível>-<jogo>.png: cada jogo com níveis no nível 4 e no último. */
    static void niveis(File dir, int[] t, String suf) throws Exception {
        int[] jogos = {Dedinho.BLOCOS, Dedinho.CARTAS, Dedinho.PESCA, Dedinho.ARGOLAS, Dedinho.COMER, Dedinho.FORMAS,
            Dedinho.PARES, Dedinho.SOMBRAS, Dedinho.PUZZLE};
        for (int nivel : new int[]{4, 7}) {
            for (int e : jogos) {
                Store st = new Store.Memory();
                st.put("premio_pontos", -100000000);
                Dedinho dd = new Dedinho(Som.NADA, st);
                dd.resize(t[0], t[1]);
                Atividade a = dd.atividade(e);
                st.put("nivel_" + a.chave(), nivel);
                DedinhoTest.entrar(dd, e);
                DedinhoTest.passar(dd, 1.6f);
                if (e == Dedinho.COMER) {
                    Comer cm = (Comer) a;
                    int i = cm.certa();
                    if (cm.nquer > 1 && i >= 0) {
                        DedinhoTest.arrastar(dd, cm.x[i], cm.y[i], cm.bocaX(), cm.bocaY());
                        DedinhoTest.passar(dd, Comer.T_PROVA + 0.3f);
                    }
                }
                if (e == Dedinho.PARES) {
                    Pares p = (Pares) a;
                    for (int i = 0; i < 4; i++) {
                        int j = i + 1;
                        while (p.animal[j] != p.animal[i]) j++;
                        if (p.estado[i] != Pares.BAIXO) continue;
                        DedinhoTest.tocar(dd, p.cx(i), p.cy(i));
                        DedinhoTest.tocar(dd, p.cx(j), p.cy(j));
                    }
                    DedinhoTest.passar(dd, 0.6f);
                }
                if (e == Dedinho.PESCA) {
                    Pesca pe = (Pesca) a;
                    for (int k = 0; k < 40; k++) {
                        boolean fundo = false;
                        for (int i = 0; i < pe.n; i++) if (pe.fundo(i)) fundo = true;
                        if (fundo || nivel < Pesca.MERGULHA) break;
                        DedinhoTest.passar(dd, 0.1f);
                    }
                }
                String nome = a.chave();
                gravar(dd, t, new File(dir, "n" + nivel + "-" + nome + suf + ".png"));
            }
        }
    }

    /** cartas.png: as cartas de 1 a 9 (com figuras e só com o algarismo), os algarismos e as 9 formas. */
    static void folhaCartas(File dir) throws Exception {
        int largura = 1500, altura = 900;
        BufferedImage img = new BufferedImage(largura, altura, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = img.createGraphics();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        DesktopGfx g = new DesktopGfx(g2);
        g.color(0xFF2E7D5B);
        g.fillRect(0, 0, largura, altura);
        for (int n = 1; n <= 9; n++) {
            int c = Cartas.carta((n - 1) % 4, (n - 1) % 4, n);
            Cartas.carta(g, c, 90 + (n - 1) * 160, 130, 130, 186, 0, false, n == 5 ? 2 : -1);
            Cartas.carta(g, c, 90 + (n - 1) * 160, 350, 130, 186, 0, true, -1);
        }
        g.color(0xFFFFFFFF);
        g.fillRoundRect(20, 480, largura - 40, 180, 20);
        for (int n = 0; n <= 9; n++) {
            g.color(Cartas.CORES[n % 4]);
            Arte.algarismo(g, n, 90 + n * 140, 570, 130);
        }
        for (int f = 0; f < Arte.TODAS_FORMAS; f++) {
            g.color(Arte.VIVAS[f % Arte.VIVAS.length]);
            Arte.forma(g, f, 90 + f * 160, 780, 60);
        }
        g2.dispose();
        ImageIO.write(img, "png", new File(dir, "cartas.png"));
    }

    static void gravar(Dedinho d, int[] t, File f) throws Exception {
        BufferedImage img = new BufferedImage(t[0], t[1], BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = img.createGraphics();
        DesktopGfx g = new DesktopGfx(g2);
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        d.render(g);
        g2.dispose();
        ImageIO.write(img, "png", f);
    }
}
