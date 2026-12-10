package pt.dedinho.core;

import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.File;

import javax.imageio.ImageIO;

import pt.setorzero.core.DesktopGfx;

/** Capturas de ecrã PNG de cada ecrã (para ver no computador; não corre no CI). Uso: Capturas <pasta>. */
public final class Capturas {
    public static void main(String[] args) throws Exception {
        File dir = new File(args.length > 0 ? args[0] : "build/capturas-dedinho");
        dir.mkdirs();
        int[][] tamanhos = {{1280, 720}, {720, 1280}};
        for (int[] t : tamanhos) {
            String suf = t[0] > t[1] ? "" : "-alto";
            Dedinho d = new Dedinho(Som.NADA);
            d.resize(t[0], t[1]);
            DedinhoTest.passar(d, 1);
            gravar(d, t, new File(dir, "0-menu" + suf + ".png"));
            DedinhoTest.passar(d, Dedinho.DICA + 0.9f);
            gravar(d, t, new File(dir, "0-menu-ajuda" + suf + ".png"));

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
        }
        // todos os animais, a falar e calados
        Dedinho d = new Dedinho(Som.NADA);
        BufferedImage img = new BufferedImage(1200, 440, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = img.createGraphics();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_OFF);
        DesktopGfx g = new DesktopGfx(g2);
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.color(0xFFE3F6FF);
        g.fillRect(0, 0, 1200, 440);
        for (int k = 0; k < Arte.ANIMAIS; k++) {
            Arte.animal(g, k, 100 + k * 200, 110, 70, 1, false);
            Arte.animal(g, k, 100 + k * 200, 320, 70, 1, true);
        }
        Arte.mao(g, 1150, 40, 60);
        g2.dispose();
        ImageIO.write(img, "png", new File(dir, "5-animais.png"));
        System.out.println("Capturas em " + dir);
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
