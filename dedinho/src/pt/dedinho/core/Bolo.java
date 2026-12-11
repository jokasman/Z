package pt.dedinho.core;

import pt.setorzero.core.Gfx;

/**
 * Fazer um bolo de anos para um animal (com chapéu de festa): juntar o ovo, a farinha e o leite na tigela,
 * mexer com o dedo às voltas, pôr no forno (um toque) e esperar pelo "ding", enfeitar o bolo com velas e cerejas,
 * e soprar as velas (um toque em cada chama). No fim há festa e começa outro bolo. Brincadeira de faz de conta:
 * não há erros.
 */
final class Bolo extends Atividade {
    static final int JUNTAR = 0, MEXER = 1, FORNO = 2, ENFEITAR = 3, SOPRAR = 4, FESTA = 5;
    static final int OVO = 0, FARINHA = 1, LEITE = 2, ING = 3, VELAS = 3, ENFEITES = 5, DEDOS = 10;
    static final float VOLTAS = 3, T_COZE = 2f, T_FESTA = 3.5f;
    static final int[] CORES_VELA = {0xFF4D96FF, 0xFFFF5A5F, 0xFF3BCEAC};
    /** Cantiga das velas (notas do xilofone). */
    static final int[] CANTIGA = {2, 2, 3, 2, 5, 4, 2, 2, 3, 2, 6, 5};

    int fase, animal, dentro, mexeDedo = -1, coze, apagadas;
    float t, voltas, angMexe, ultimoAng, angSom, forno, bolo;
    final boolean[] posto = new boolean[ING];
    final float[] ix = new float[ING], iy = new float[ING], itreme = new float[ING];
    /** Enfeites: 0-2 velas, 3-4 cerejas. ex/ey = posição; no bolo guardam o desvio ao centro do bolo. */
    final boolean[] noBolo = new boolean[ENFEITES], acesa = new boolean[VELAS];
    final float[] ex = new float[ENFEITES], ey = new float[ENFEITES], fumo = new float[VELAS];
    private final int[] dedo = new int[DEDOS];
    private final float[] ox = new float[DEDOS], oy = new float[DEDOS];

    Bolo(Dedinho d) {
        super(d);
        for (int i = 0; i < DEDOS; i++) dedo[i] = -1;
    }

    @Override void entrar() { novo(); }

    void novo() {
        fase = JUNTAR;
        t = 0;
        animal = d.rnd.nextInt(Arte.ANIMAIS);
        dentro = 0;
        voltas = 0;
        coze = 0;
        forno = 0;
        bolo = 0;
        apagadas = 0;
        mexeDedo = -1;
        for (int i = 0; i < DEDOS; i++) dedo[i] = -1;
        for (int i = 0; i < ING; i++) {
            posto[i] = false;
            ix[i] = ingX(i);
            iy[i] = d.h + tam() * 2;
            itreme[i] = 0;
        }
        for (int i = 0; i < ENFEITES; i++) {
            noBolo[i] = false;
            ex[i] = enfX(i);
            ey[i] = d.h + tam() * 2;
        }
        for (int i = 0; i < VELAS; i++) { acesa[i] = false; fumo[i] = 0; }
    }

    // ---------------------------------------------------------------- medidas

    boolean deitado() { return d.w >= d.h; }

    float tam() { return deitado() ? d.h * 0.12f : d.w * 0.14f; }

    float mesaY() { return d.h * (deitado() ? 0.7f : 0.66f); }

    float animalX() { return d.w * (deitado() ? 0.13f : 0.78f); }

    float animalY() { return d.h * (deitado() ? 0.5f : 0.2f); }

    float animalS() { return deitado() ? d.h * 0.09f : d.w * 0.1f; }

    float tigX() { return d.w * (deitado() ? 0.45f : 0.5f); }

    float tigY() { return mesaY() - tigR() * 0.35f; }

    float tigR() { return deitado() ? d.h * 0.17f : d.w * 0.24f; }

    float ingX(int i) { return deitado() ? d.w * (0.72f + 0.11f * i) : d.w * (0.2f + 0.3f * i); }

    float ingY() { return deitado() ? mesaY() - tam() * 0.7f : d.h * 0.84f; }

    float fornoX() { return d.w * (deitado() ? 0.82f : 0.5f); }

    float fornoY() { return deitado() ? mesaY() - d.h * 0.17f : d.h * 0.83f; }

    float fornoS() { return deitado() ? d.h * 0.18f : d.w * 0.22f; }

    float boloX() { return tigX(); }

    float boloY() { return mesaY() - boloH() * 0.55f; }

    float boloW() { return deitado() ? Math.min(d.w * 0.26f, d.h * 0.5f) : d.w * 0.6f; }

    float boloH() { return boloW() * 0.42f; }

    float enfX(int i) { return deitado() ? d.w * (0.74f + 0.1f * (i % 3)) : d.w * (0.2f + 0.3f * (i % 3)); }

    float enfY(int i) { return deitado() ? mesaY() - tam() * (i < 3 ? 2.2f : 0.6f) : d.h * (i < 3 ? 0.8f : 0.9f); }

    /** Sítio de uma vela no bolo (para as chamas). */
    float velaX(int i) { return boloX() + ex[i]; }

    float velaY(int i) { return boloY() + ey[i] - tam() * 0.9f; }

    boolean agarrado(int i) {
        for (int k = 0; k < DEDOS; k++) if (dedo[k] == i) return true;
        return false;
    }

    // ---------------------------------------------------------------- toques

    @Override void down(int id, float px, float py) {
        if (id < 0 || id >= DEDOS) return;
        if (Dedinho.dist(px, py, animalX(), animalY()) < animalS() * 1.3f) {
            d.tocar(Arte.voz(animal), 0.7f, 1);
            d.fx.burst(d.rnd, animalX(), animalY() - animalS(), 0xFFFF6F91, 3, 25 * d.u, 2.2f * d.u, Particulas.CORACAO);
            return;
        }
        float s = tam();
        switch (fase) {
            case JUNTAR:
                for (int i = 0; i < ING; i++)
                    if (!posto[i] && !agarrado(i) && Math.abs(px - ix[i]) < s * 0.9f && Math.abs(py - iy[i]) < s * 1.1f) {
                        agarrar(id, i, ix[i], iy[i], px, py);
                        return;
                    }
                break;
            case MEXER:
                if (Dedinho.dist(px, py, tigX(), tigY()) < tigR() * 1.6f) {
                    mexeDedo = id;
                    ultimoAng = (float) Math.atan2(py - tigY(), px - tigX());
                    return;
                }
                break;
            case FORNO:
                if (coze == 0 && Math.abs(px - fornoX()) < fornoS() * 0.8f && Math.abs(py - fornoY()) < fornoS() * 0.8f) {
                    coze = 1;
                    t = 0;
                    d.tocar(Som.TOQUE, 0.7f, 0.7f);
                    d.tocarDepois(Som.CLIQUE, 0.7f, 0.8f, 0.3f);
                    return;
                }
                break;
            case ENFEITAR:
                for (int i = 0; i < ENFEITES; i++)
                    if (!noBolo[i] && !agarrado(i) && Math.abs(px - ex[i]) < s * 0.8f && Math.abs(py - ey[i]) < s * 1.1f) {
                        agarrar(id, i, ex[i], ey[i], px, py);
                        return;
                    }
                break;
            case SOPRAR:
                for (int i = 0; i < VELAS; i++)
                    if (acesa[i] && Dedinho.dist(px, py, velaX(i), velaY(i)) < s * 1.1f) {
                        apagar(i);
                        return;
                    }
                break;
            default:
        }
        d.brilho(px, py);
    }

    void agarrar(int id, int i, float x, float y, float px, float py) {
        dedo[id] = i;
        ox[id] = x - px;
        oy[id] = y - py;
        d.tocar(Som.TOQUE, 0.5f, 1 + i * 0.1f);
    }

    @Override void move(int id, float px, float py) {
        if (id < 0 || id >= DEDOS) return;
        if (fase == MEXER && id == mexeDedo) {
            float a = (float) Math.atan2(py - tigY(), px - tigX()), da = a - ultimoAng;
            if (da > Math.PI) da -= 2 * Math.PI;
            if (da < -Math.PI) da += 2 * Math.PI;
            ultimoAng = a;
            if (Dedinho.dist(px, py, tigX(), tigY()) < tigR() * 1.8f) mexer(Math.abs(da), a);
            return;
        }
        if (dedo[id] < 0) return;
        int i = dedo[id];
        if (fase == JUNTAR) { ix[i] = px + ox[id]; iy[i] = py + oy[id]; }
        else if (fase == ENFEITAR) { ex[i] = px + ox[id]; ey[i] = py + oy[id]; }
    }

    void mexer(float da, float a) {
        voltas += da / (2 * (float) Math.PI);
        angMexe = a;
        angSom += da;
        if (angSom > Math.PI / 2) {
            angSom = 0;
            d.tocar(Som.MEXE, 0.6f, 0.9f + d.rnd.nextFloat() * 0.3f);
            d.fx.add(tigX() + (float) Math.cos(a) * tigR() * 0.5f, tigY() + (float) Math.sin(a) * tigR() * 0.15f,
                0, -12 * d.u, 0.6f, 1.6f * d.u, 0xFFFFF59D, Particulas.BOLA, d.rnd);
        }
        if (voltas >= VOLTAS) {
            fase = FORNO;
            t = 0;
            mexeDedo = -1;
            d.tocar(Som.CERTO, 0.7f, 1);
            d.premio(2);
        }
    }

    @Override void up(int id) {
        if (id == mexeDedo) mexeDedo = -1;
        if (id < 0 || id >= DEDOS || dedo[id] < 0) return;
        int i = dedo[id];
        dedo[id] = -1;
        if (fase == JUNTAR) {
            if (Dedinho.dist(ix[i], iy[i], tigX(), tigY()) < tigR() * 1.4f) juntar(i);
            else itreme[i] = 0.4f;
        } else if (fase == ENFEITAR) {
            float dx = ex[i] - boloX(), topo = boloY() - boloH() * 0.45f;
            if (Math.abs(dx) < boloW() * 0.6f && Math.abs(ey[i] - topo) < boloH() * 0.9f) enfeitar(i, dx);
        }
    }

    void juntar(int i) {
        posto[i] = true;
        dentro++;
        d.tocar(i == OVO ? Som.POP : i == FARINHA ? Som.SOPRO : Som.SPLASH, 0.7f, 1);
        int cor = i == OVO ? 0xFFFFD54F : 0xFFFFFFFF;
        d.fx.burst(d.rnd, tigX(), tigY() - tigR() * 0.2f, cor, 14, 35 * d.u, 2.2f * d.u, Particulas.BOLA);
        d.premio(1);
        if (dentro == ING) {
            fase = MEXER;
            t = 0;
            d.tocarDepois(Som.CERTO, 0.6f, 1, 0.3f);
        }
    }

    void enfeitar(int i, float dx) {
        noBolo[i] = true;
        float lim = boloW() * 0.38f;
        dx = Math.max(-lim, Math.min(lim, dx));
        // não deixar duas coisas no mesmo sítio
        for (int k = 0; k < ENFEITES; k++)
            if (k != i && noBolo[k] && Math.abs(ex[k] - dx) < tam() * 0.45f) dx = dx > ex[k] ? Math.min(lim, ex[k] + tam() * 0.5f) : Math.max(-lim, ex[k] - tam() * 0.5f);
        ex[i] = dx;
        ey[i] = -boloH() * 0.45f + (i < VELAS ? 0 : tam() * 0.15f);
        d.tocar(Som.CLIQUE, 0.8f, 1.1f);
        d.fx.burst(d.rnd, boloX() + dx, boloY() + ey[i], 0, 8, 30 * d.u, 2 * d.u, Particulas.ESTRELA);
        boolean todos = true;
        for (int k = 0; k < ENFEITES; k++) if (!noBolo[k]) todos = false;
        if (todos) {
            fase = SOPRAR;
            t = 0;
            for (int k = 0; k < VELAS; k++) acesa[k] = true;
            d.tocar(Som.BRILHO, 0.7f, 1);
            for (int k = 0; k < CANTIGA.length; k++) d.tocarDepois(Som.NOTA + CANTIGA[k], 0.55f, 1, 0.5f + 0.28f * k);
        }
    }

    void apagar(int i) {
        acesa[i] = false;
        fumo[i] = 1;
        apagadas++;
        d.tocar(Som.SOPRO, 0.8f, 1 + i * 0.1f);
        if (apagadas == VELAS) {
            fase = FESTA;
            t = 0;
            d.festa();
            d.tocarDepois(Arte.voz(animal), 0.8f, 1.1f, 0.5f);
            d.premio(8, 2.4f);
        }
    }

    @Override void update(float dt) {
        t += dt;
        float f = Math.min(1, dt * 9);
        for (int i = 0; i < ING; i++) {
            itreme[i] = Math.max(0, itreme[i] - dt);
            if (posto[i] || agarrado(i)) continue;
            ix[i] += (ingX(i) - ix[i]) * f;
            iy[i] += (ingY() - iy[i]) * f;
        }
        for (int i = 0; i < VELAS; i++) fumo[i] = Math.max(0, fumo[i] - dt * 0.8f);
        // o forno aparece para cozer e vai-se embora quando o bolo sai
        if (fase == FORNO) forno = Math.min(1, forno + dt * 2.5f);
        if (fase == FORNO && coze == 1 && t >= T_COZE) {
            coze = 2;
            fase = ENFEITAR;
            t = 0;
            d.tocar(Som.DING, 0.8f, 1);
            d.fx.burst(d.rnd, fornoX(), fornoY(), 0xFFFFE082, 14, 40 * d.u, 2.4f * d.u, Particulas.ESTRELA);
        }
        if (fase >= ENFEITAR) {
            bolo = Math.min(1, bolo + dt * 2);
            for (int i = 0; i < ENFEITES; i++) {
                if (noBolo[i] || agarrado(i)) continue;
                ex[i] += (enfX(i) - ex[i]) * f;
                ey[i] += (enfY(i) - ey[i]) * f;
            }
            if (bolo >= 1) forno = Math.max(0, forno - dt * 2.5f);
        }
        if (fase == FESTA && t >= T_FESTA) novo();
    }

    // ---------------------------------------------------------------- desenho

    static void ingrediente(Gfx g, int tipo, float x, float y, float s) {
        switch (tipo) {
            case OVO:
                g.color(0xFFFFF8E1);
                g.fillOval(x, y + s * 0.1f, s * 0.45f, s * 0.58f);
                g.color(0xFFFFFFFF);
                g.fillOval(x - s * 0.12f, y - s * 0.1f, s * 0.12f, s * 0.18f);
                break;
            case FARINHA: {
                g.color(0xFFE6D3B3);
                g.fillRoundRect(x - s * 0.45f, y - s * 0.55f, s * 0.9f, s * 1.2f, s * 0.12f);
                g.color(0xFFD7C09A);
                g.fillRect(x - s * 0.45f, y - s * 0.55f, s * 0.9f, s * 0.18f);
                g.color(0xFFFFB300);
                for (int k = 0; k < 4; k++) g.fillOval(x + (k % 2 == 0 ? -1 : 1) * s * 0.09f, y - s * 0.15f + k * s * 0.13f, s * 0.08f, s * 0.05f);
                g.color(0xFF8D6E63);
                g.line(x, y - s * 0.25f, x, y + s * 0.4f, s * 0.04f);
                break;
            }
            default: {
                g.color(0xFFFFFFFF);
                g.fillRect(x - s * 0.38f, y - s * 0.4f, s * 0.76f, s * 1.0f);
                g.color(0xFFE3F2FD);
                Arte.tri(g, x - s * 0.38f, y - s * 0.4f, x + s * 0.38f, y - s * 0.4f, x, y - s * 0.75f);
                g.color(0xFF42A5F5);
                g.fillRect(x - s * 0.38f, y + s * 0.1f, s * 0.76f, s * 0.3f);
                g.color(0xFF37474F);
                g.fillCircle(x - s * 0.12f, y - s * 0.15f, s * 0.09f);
                g.fillCircle(x + s * 0.14f, y - s * 0.05f, s * 0.06f);
                g.color(0xFFFFFFFF);
                g.fillRect(x - s * 0.05f, y - s * 0.82f, s * 0.1f, s * 0.1f);
            }
        }
    }

    static void vela(Gfx g, float x, float y, float s, int cor, boolean chama, float fumo, float tempo) {
        g.color(cor);
        g.fillRoundRect(x - s * 0.1f, y - s * 0.75f, s * 0.2f, s * 0.75f, s * 0.05f);
        g.color(0x88FFFFFF);
        for (int k = 0; k < 3; k++) g.line(x - s * 0.1f, y - s * (0.2f + 0.2f * k), x + s * 0.1f, y - s * (0.28f + 0.2f * k), s * 0.05f);
        g.color(0xFF5D4037);
        g.line(x, y - s * 0.75f, x, y - s * 0.86f, s * 0.04f);
        if (chama) {
            float bal = (float) Math.sin(tempo * 13 + x) * s * 0.04f;
            g.color(0x55FFEB3B);
            g.fillCircle(x, y - s * 1.0f, s * 0.24f);
            g.color(0xFFFF9800);
            g.fillOval(x + bal, y - s * 1.0f, s * 0.1f, s * 0.16f);
            g.color(0xFFFFEB3B);
            g.fillOval(x + bal, y - s * 0.97f, s * 0.055f, s * 0.09f);
        }
        if (fumo > 0) {
            g.color(Arte.alpha(0xFF9E9E9E, fumo * 0.6f));
            float sobe = (1 - fumo) * s * 0.8f;
            g.fillCircle(x + (float) Math.sin(tempo * 4) * s * 0.06f, y - s * 1.0f - sobe, s * (0.08f + 0.1f * (1 - fumo)));
        }
    }

    static void cereja(Gfx g, float x, float y, float s) {
        g.color(0xFF558B2F);
        g.line(x, y - s * 0.1f, x + s * 0.12f, y - s * 0.4f, s * 0.04f);
        g.color(0xFFD32F2F);
        g.fillCircle(x, y, s * 0.16f);
        g.color(0x88FFFFFF);
        g.fillCircle(x - s * 0.05f, y - s * 0.05f, s * 0.05f);
    }

    private void enfeite(Gfx g, int i, float x, float y, float s) {
        if (i < VELAS) vela(g, x, y + s * 0.38f, s, CORES_VELA[i], fase >= SOPRAR && acesa[i], fumo[i], d.tempo);
        else cereja(g, x, y, s * 1.3f);
    }

    @Override void render(Gfx g) {
        float w = d.w, h = d.h, u = d.u, s = tam(), my = mesaY();
        Arte.degrade(g, 0, 0, w, h, 0xFFFFF3E0, 0xFFFFE0F0);
        // bandeirinhas de festa
        for (int k = 0; k < 9; k++) {
            float fx = w * (0.1f + 0.1f * k), fy = h * 0.04f + (float) Math.sin(k * 0.7f) * u;
            g.color(Arte.VIVAS[k % Arte.VIVAS.length]);
            Arte.tri(g, fx - 2.5f * u, fy, fx + 2.5f * u, fy, fx, fy + 5 * u);
        }
        g.color(0x55FFFFFF);
        g.line(0, h * 0.04f, w, h * 0.04f, u * 0.4f);
        // mesa
        g.color(0xFFBCAAA4);
        g.fillRect(0, my, w, h - my);
        g.color(0xFFD7CCC8);
        g.fillRect(0, my, w, u * 1.5f);
        // animal com chapéu de festa
        float as = animalS(), axx = animalX(), ayy = animalY();
        g.color(0x22000000);
        g.fillOval(axx, ayy + as * 1.05f, as * 0.9f, as * 0.15f);
        Arte.animal(g, animal, axx, ayy, as, d.tempo, fase == SOPRAR && t < 3.8f || fase == FESTA);
        g.color(0xFFF15BB5);
        Arte.tri(g, axx - as * 0.35f, ayy - as * 0.95f, axx + as * 0.35f, ayy - as * 0.95f, axx + as * 0.05f, ayy - as * 1.75f);
        g.color(0xFFFFD23F);
        g.fillCircle(axx + as * 0.05f, ayy - as * 1.75f, as * 0.12f);
        for (int k = 0; k < 3; k++) g.fillCircle(axx - as * 0.18f + k * as * 0.12f, ayy - as * (1.1f + 0.2f * k), as * 0.05f);
        // forno
        if (forno > 0) {
            float fs = fornoS() * Atividade.suave(forno), fx = fornoX(), fy = fornoY();
            g.color(0xFF90A4AE);
            g.fillRoundRect(fx - fs, fy - fs * 0.8f, fs * 2, fs * 1.6f, fs * 0.15f);
            float quente = coze == 1 ? 0.5f + 0.5f * (float) Math.sin(d.tempo * 8) : 0;
            g.color(coze == 1 ? Arte.mix(0xFF37474F, 0xFFFF7043, quente) : 0xFF37474F);
            g.fillRoundRect(fx - fs * 0.75f, fy - fs * 0.45f, fs * 1.5f, fs * 1.05f, fs * 0.1f);
            g.color(0x33FFFFFF);
            g.fillRoundRect(fx - fs * 0.65f, fy - fs * 0.38f, fs * 0.4f, fs * 0.12f, fs * 0.05f);
            g.color(0xFFECEFF1);
            g.fillRoundRect(fx - fs * 0.5f, fy - fs * 0.65f, fs, fs * 0.08f, fs * 0.04f);
            for (int k = 0; k < 3; k++) {
                g.color(0xFF546E7A);
                g.fillCircle(fx + fs * (0.4f + 0.18f * k) - fs * 0.15f, fy - fs * 0.62f, fs * 0.06f);
            }
            if (fase == FORNO && coze == 0) {
                g.color(Arte.alpha(0xFFFFF59D, 0.4f + 0.3f * (float) Math.sin(d.tempo * 5)));
                g.strokeRoundRect(fx - fs * 1.08f, fy - fs * 0.88f, fs * 2.16f, fs * 1.76f, fs * 0.2f, u * 1.2f);
            }
        }
        // tigela (até ir para o forno)
        if (fase <= FORNO && coze == 0) {
            float r = tigR(), tx = tigX(), ty = tigY();
            g.color(0x22000000);
            g.fillOval(tx, my + u, r * 0.9f, r * 0.12f);
            g.save();
            g.clip(tx - r * 1.1f, ty, r * 2.2f, r * 1.2f);
            g.color(0xFF64B5F6);
            g.fillOval(tx, ty, r, r * 0.85f);
            g.color(0x33FFFFFF);
            g.fillOval(tx - r * 0.45f, ty + r * 0.3f, r * 0.15f, r * 0.3f);
            g.restore();
            g.color(0xFF90CAF9);
            g.fillOval(tx, ty, r, r * 0.25f);
            g.color(0xFF1E88E5);
            g.fillOval(tx, ty, r * 0.9f, r * 0.2f);
            if (dentro > 0) {
                float mexido = Math.min(1, voltas / VOLTAS);
                int cor = Arte.mix(0xFFFFF3C4, 0xFFFFE082, mexido);
                g.color(cor);
                g.fillOval(tx, ty + r * 0.02f, r * 0.86f * (0.6f + 0.13f * dentro), r * 0.17f * (0.6f + 0.13f * dentro));
                if (posto[OVO] && mexido < 1) {
                    g.color(Arte.alpha(0xFFFFB300, 1 - mexido));
                    g.fillOval(tx + r * 0.2f, ty + r * 0.02f, r * 0.12f, r * 0.05f);
                }
                if (fase == MEXER) {
                    g.color(Arte.alpha(0xFFFFFFFF, 0.5f));
                    for (int k = 0; k < 3; k++) {
                        float a = angMexe + k * 2.094f;
                        g.fillOval(tx + (float) Math.cos(a) * r * 0.45f, ty + r * 0.02f + (float) Math.sin(a) * r * 0.09f, r * 0.12f, r * 0.035f);
                    }
                }
            }
            if (fase == MEXER || (fase == FORNO && t < 0.5f)) {
                float a = angMexe, cx = tx + (float) Math.cos(a) * r * 0.4f, cy = ty + (float) Math.sin(a) * r * 0.08f;
                g.color(0xFFD7B98E);
                g.line(cx, cy, cx + r * 0.35f, cy - r * 0.9f, r * 0.08f);
                g.fillOval(cx, cy, r * 0.12f, r * 0.07f);
            }
        }
        // bolo
        if (fase >= ENFEITAR) {
            float k = Atividade.suave(bolo), bx = fornoX() + (boloX() - fornoX()) * k, by = fornoY() + (boloY() - fornoY()) * k;
            float bw = boloW() * (0.5f + 0.5f * k), bh = boloH() * (0.5f + 0.5f * k);
            g.color(0xFFFFFFFF);
            g.fillOval(bx, by + bh * 0.5f, bw * 0.62f, bh * 0.2f);
            g.color(0xFFE0E0E0);
            g.fillOval(bx, by + bh * 0.56f, bw * 0.6f, bh * 0.12f);
            g.color(0xFF8D6E63);
            g.fillRoundRect(bx - bw / 2, by - bh * 0.45f, bw, bh * 0.95f, bh * 0.15f);
            g.color(0xFFFFF59D);
            g.fillRect(bx - bw / 2, by, bw, bh * 0.12f);
            g.color(0xFFF8BBD0);
            g.fillOval(bx, by - bh * 0.45f, bw / 2, bh * 0.2f);
            for (int j = 0; j < 7; j++) g.fillCircle(bx - bw * 0.42f + j * bw * 0.14f, by - bh * 0.33f + (j % 2) * bh * 0.08f, bh * 0.1f);
            g.color(0xFFF06292);
            for (int j = 0; j < 9; j++) {
                g.color(Arte.VIVAS[j % Arte.VIVAS.length]);
                g.fillCircle(bx - bw * 0.35f + j * bw * 0.09f, by - bh * 0.48f + (j % 3) * bh * 0.05f, bh * 0.025f);
            }
            if (k >= 1) for (int i = 0; i < ENFEITES; i++) if (noBolo[i]) enfeite(g, i, bx + ex[i], by + ey[i], s);
        }
        // ingredientes e enfeites por pôr (os agarrados por cima)
        for (int pass = 0; pass < 2; pass++) {
            if (fase == JUNTAR)
                for (int i = 0; i < ING; i++) {
                    if (posto[i] || agarrado(i) != (pass == 1)) continue;
                    float sx = itreme[i] > 0 ? (float) Math.sin(itreme[i] * 40) * itreme[i] * s * 0.3f : 0;
                    ingrediente(g, i, ix[i] + sx, iy[i], s * (pass == 1 ? 1.1f : 1));
                }
            if (fase == ENFEITAR)
                for (int i = 0; i < ENFEITES; i++) {
                    if (noBolo[i] || agarrado(i) != (pass == 1)) continue;
                    enfeite(g, i, ex[i], ey[i], s * (pass == 1 ? 1.1f : 1));
                }
        }
    }

    @Override float[] dica() {
        float f = suave(((d.tempo * 0.45f) % 1 - 0.15f) / 0.6f);
        switch (fase) {
            case JUNTAR:
                for (int i = 0; i < ING; i++)
                    if (!posto[i] && !agarrado(i))
                        return new float[]{ingX(i) + (tigX() - ingX(i)) * f, ingY() + (tigY() - ingY()) * f, 1};
                return null;
            case MEXER: {
                float a = d.tempo * 3;
                return new float[]{tigX() + (float) Math.cos(a) * tigR() * 0.5f, tigY() + (float) Math.sin(a) * tigR() * 0.12f, 1};
            }
            case FORNO:
                return coze == 0 && forno >= 1 ? new float[]{fornoX(), fornoY()} : null;
            case ENFEITAR:
                for (int i = 0; i < ENFEITES; i++)
                    if (!noBolo[i] && !agarrado(i)) {
                        float tx = boloX() + (i - 2) * boloW() * 0.15f, ty = boloY() - boloH() * 0.45f;
                        return new float[]{enfX(i) + (tx - enfX(i)) * f, enfY(i) + (ty - enfY(i)) * f, 1};
                    }
                return null;
            case SOPRAR:
                for (int i = 0; i < VELAS; i++) if (acesa[i]) return new float[]{velaX(i), velaY(i)};
                return null;
            default:
                return null;
        }
    }
}
