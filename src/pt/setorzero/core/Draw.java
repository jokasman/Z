package pt.setorzero.core;

/** Toda a arte do jogo é desenhada por código: terreno, edifícios, unidades e efeitos. */
public final class Draw {
    public static final int C_PLAYER = 0xFFF28C28, C_ENEMY = 0xFF2EC4D6, C_TEAM3 = 0xFF5CE646, C_TEAM4 = 0xFFB446E6, C_NEUTRAL = 0xFF9A9A92;
    static final float T = World.TILE;
    private static final float[] POLY = new float[64];

    private Draw() { }

    /** Equipa de quem está a ver (para o alerta nas bandeiras dos seus setores); NEUTRAL = ninguém (demonstração). */
    public static int viewer = World.NEUTRAL;
    static final int ALERT = 0xFFFF5A3C;

    /** Alerta ligeiro: um setor de quem está a ver tem robôs inimigos lá dentro. */
    static boolean alert(World w, Sector s) {
        return viewer != World.NEUTRAL && s.owner == viewer && w.intruded(s);
    }

    /** O alerta pisca 3 vezes por segundo. */
    static boolean blink(float time) { return ((int) (time * 6) & 1) == 0; }

    public static int teamColor(int team) {
        if (team == World.PLAYER) return C_PLAYER;
        if (team == 2) return C_ENEMY;
        if (team == 3) return C_TEAM3;
        if (team == 4) return C_TEAM4;
        return C_NEUTRAL;
    }

    public static int shade(int c, float f) {
        int a = c >>> 24, r = (c >> 16) & 255, g = (c >> 8) & 255, b = c & 255;
        if (f < 1) { r = (int) (r * f); g = (int) (g * f); b = (int) (b * f); }
        else { float k = f - 1; r = (int) (r + (255 - r) * k); g = (int) (g + (255 - g) * k); b = (int) (b + (255 - b) * k); }
        return (a << 24) | (clamp(r) << 16) | (clamp(g) << 8) | clamp(b);
    }

    public static int alpha(int c, float a) {
        return ((int) (Math.max(0, Math.min(1, a)) * 255) << 24) | (c & 0xFFFFFF);
    }

    private static int clamp(int v) { return v < 0 ? 0 : v > 255 ? 255 : v; }

    private static int hash(int x, int y, int k) {
        int h = x * 374761393 + y * 668265263 + k * 1274126177;
        h = (h ^ (h >>> 13)) * 1274126177;
        return h ^ (h >>> 16);
    }

    private static float rnd01(int x, int y, int k) { return (hash(x, y, k) & 0xFFFF) / 65535f; }

    // ---------------------------------------------------------------- terreno

    // ---------------------------------------------------------------- mundo

    /** Desenha o mundo visto pela câmara (o chamador aplica a transformação). */
    public static void world(Gfx g, World w, float vx0, float vy0, float vx1, float vy1, float time) {
        g.image("terrain-" + w.level.idx, w.W * TerrainArt.TX, w.H * TerrainArt.TX, new Gfx.PixelSource() {
            public int[] pixels() { return w.art(); }
        }, 0, 0, w.W * T, w.H * T);

        for (Sector s : w.sectors) {
            if (s.owner == World.NEUTRAL) continue;
            int c = teamColor(s.owner);
            float x = s.x0 * T, y = s.y0 * T, ww = (s.x1 - s.x0 + 1) * T, hh = (s.y1 - s.y0 + 1) * T;
            g.color(alpha(c, 0.07f + Math.max(0, s.flashT) * 0.15f));
            g.fillRect(x, y, ww, hh);
            g.color(alpha(c, 0.35f));
            g.strokeRect(x + 3, y + 3, ww - 6, hh - 6, 2);
        }

        fire(g, w, time);
        if (w.level.holdToWin > 0) {
            // a praça da coroa: contorno dourado a pulsar
            Sector k = w.sectors[w.level.keySector];
            g.color(alpha(0xFFFFD040, 0.45f + 0.25f * (float) Math.sin(time * 3)));
            g.strokeRect(k.x0 * T + 6, k.y0 * T + 6, (k.x1 - k.x0 + 1) * T - 12, (k.y1 - k.y0 + 1) * T - 12, 3);
        }

        for (Fx f : w.fx) if (f.kind == Fx.SCORCH && visible(f.x, f.y, f.size, vx0, vy0, vx1, vy1)) {
            float p = f.t / f.life;
            g.color(alpha(0xFF1A1410, 0.45f * (1 - p * p * p)));
            g.fillOval(f.x, f.y, f.size, f.size * 0.8f);
        }

        for (Building b : w.buildings) {
            if (!visible(b.x, b.y, 3 * T, vx0, vy0, vx1, vy1)) continue;
            building(g, b, time);
        }
        for (Sector s : w.sectors) if (visible(s.fx, s.fy, T, vx0, vy0, vx1, vy1)) flag(g, s, time, alert(w, s));
        if (w.level.holdToWin > 0) crown(g, w.sectors[w.level.keySector], time);
        if (w.level.antennaEvery > 0) antenna(g, w, w.sectors[w.level.keySector], time);
        for (World.Relic r : w.relics) pedestal(g, r);

        for (int pass = 0; pass < 2; pass++) {
            for (Unit u : w.units) {
                if (!u.alive || u.type.vehicle != (pass == 1)) continue;
                if (!visible(u.x, u.y, u.radius * 2, vx0, vy0, vx1, vy1) || hidden(w, u)) continue;
                if (u.selected) {
                    g.color(0xFF7CFC6A);
                    g.strokeOval(u.x, u.y + 1, u.radius + 4, (u.radius + 4) * 0.85f, 1.6f);
                }
                g.save();
                g.translate(u.x, u.y);
                unitShape(g, u.type, u.team, u.angle, u.aim, u.anim, u.flash > 0);
                g.restore();
            }
        }

        for (Projectile p : w.shots) {
            if (!visible(p.x, p.y, 8, vx0, vy0, vx1, vy1)) continue;
            if (p.weapon.weapon == UnitType.W_ROCKET) {
                float a = (float) Math.atan2(p.vy, p.vx);
                g.save();
                g.translate(p.x, p.y);
                g.rotate(a);
                g.color(0xFFFFB347);
                g.fillCircle(-5, 0, 2.6f);
                g.color(0xFF505A48);
                g.fillRoundRect(-4, -1.6f, 9, 3.2f, 1.5f);
                g.restore();
            } else {
                g.color(0x66FFD27A);
                g.fillCircle(p.x, p.y, 4.5f);
                g.color(0xFF2A2A2A);
                g.fillCircle(p.x, p.y, 2.4f);
            }
        }

        for (Fx f : w.fx) {
            if (f.kind == Fx.SCORCH) continue;
            float reach = f.kind == Fx.TRACER ? 400 : f.size * 3;
            if (!visible(f.x, f.y, reach, vx0, vy0, vx1, vy1)) continue;
            effect(g, f);
        }

        for (World.Relic r : w.relics) {
            if (r.carrier != null && hidden(w, r.carrier)) continue;
            float bob = (float) Math.sin(time * 4 + r.team) * 2;
            gem(g, r.x, r.carrier != null ? r.y - r.carrier.radius - 12 + bob : r.y - 6 + bob, r.team, time);
        }
        if (w.level.night && viewer != World.NEUTRAL) darkness(g, w, vx0, vy0, vx1, vy1);

        for (Unit u : w.units) {
            if (!u.alive || u.team == World.NEUTRAL || hidden(w, u)) continue;
            if (!(u.selected || u.hp < u.maxHp)) continue;
            if (!visible(u.x, u.y, u.radius * 2, vx0, vy0, vx1, vy1)) continue;
            hpBar(g, u.x, u.y - u.radius - 7, Math.max(18, u.radius * 2), u.hp / u.maxHp);
        }
        for (Building b : w.buildings) {
            if (!b.alive || b.isFactory() || b.team == World.NEUTRAL) continue;
            if (b.kind == Building.TURRET && b.hp >= b.maxHp) continue;
            if (!visible(b.x, b.y, 3 * T, vx0, vy0, vx1, vy1)) continue;
            hpBar(g, b.x, b.ty * T - 6, b.tw * T * 0.8f, b.hp / b.maxHp);
        }
    }

    // ---------------------------------------------------------------- dinâmicas especiais

    /** Noite: unidade inimiga fora da vista de quem está a ver. */
    static boolean hidden(World w, Unit u) {
        return w.level.night && viewer != World.NEUTRAL && u.team != World.NEUTRAL && !w.allied(u.team, viewer)
            && !w.seen(viewer, u.x, u.y);
    }

    /** Noite: escurece as quadrículas que quem está a ver não vê (mais leve junto às que vê). */
    static void darkness(Gfx g, World w, float vx0, float vy0, float vx1, float vy1) {
        boolean[] v = w.vision(viewer);
        int x0 = Math.max(0, (int) (vx0 / T)), x1 = Math.min(w.W - 1, (int) (vx1 / T));
        int y0 = Math.max(0, (int) (vy0 / T)), y1 = Math.min(w.H - 1, (int) (vy1 / T));
        for (int y = y0; y <= y1; y++)
            for (int x = x0; x <= x1; x++) {
                if (v[y * w.W + x]) continue;
                boolean edge = x > 0 && v[y * w.W + x - 1] || x < w.W - 1 && v[y * w.W + x + 1]
                    || y > 0 && v[(y - 1) * w.W + x] || y < w.H - 1 && v[(y + 1) * w.W + x];
                g.color(edge ? 0x9A05070E : 0xC805070E);
                g.fillRect(x * T, y * T, T, T);
            }
    }

    static final int LAVA = 0xFFE0480C, LAVA_L = 0xFFFFB030;

    /** Anel de fogo: lava fora do retângulo seguro; nos 10 s antes de avançar, a próxima faixa pisca. */
    static void fire(Gfx g, World w, float time) {
        if (w.level.firePulses <= 0) return;
        float r = w.fireSafe(w.time), mw = w.W * T, mh = w.H * T;
        float hw = r * mw / 2, hh = r * mh / 2, x0 = mw / 2 - hw, x1 = mw / 2 + hw, y0 = mh / 2 - hh, y1 = mh / 2 + hh;
        if (r < 1) {
            g.color(alpha(LAVA, 0.82f + 0.08f * (float) Math.sin(time * 2)));
            g.fillRect(0, 0, mw, y0);
            g.fillRect(0, y1, mw, mh - y1);
            g.fillRect(0, y0, x0, y1 - y0);
            g.fillRect(x1, y0, mw - x1, y1 - y0);
            g.color(alpha(LAVA_L, 0.7f + 0.3f * (float) Math.sin(time * 5)));
            g.strokeRect(x0, y0, x1 - x0, y1 - y0, 3);
        }
        float next = w.nextFire();
        if (next >= 0 && next <= 10 && blink(time)) {
            float rn = w.fireSafe(w.time + next + 0.01f), nw = rn * mw / 2, nh = rn * mh / 2;
            g.color(alpha(LAVA_L, 0.8f));
            g.strokeRect(mw / 2 - nw, mh / 2 - nh, 2 * nw, 2 * nh, 2);
        }
    }

    /** Coroa por cima da bandeira da praça, da cor de quem a tem. */
    static void crown(Gfx g, Sector s, float time) {
        float x = s.fx, y = s.fy - 44 + (float) Math.sin(time * 3) * 1.5f;
        int c = s.owner == World.NEUTRAL ? 0xFFFFD040 : teamColor(s.owner);
        g.color(0x66000000);
        g.fillOval(x, s.fy + 3, 8, 3);
        g.color(0xFF3A2A08);
        POLY[0] = x - 9; POLY[1] = y + 6; POLY[2] = x - 9; POLY[3] = y - 4; POLY[4] = x - 4; POLY[5] = y + 1;
        POLY[6] = x; POLY[7] = y - 7; POLY[8] = x + 4; POLY[9] = y + 1; POLY[10] = x + 9; POLY[11] = y - 4;
        POLY[12] = x + 9; POLY[13] = y + 6;
        g.fillPoly(POLY, 7);
        for (int i = 0; i < 14; i += 2) POLY[i + 1] -= 1;
        for (int i = 0; i < 14; i += 2) POLY[i] += POLY[i] < x ? 1 : POLY[i] > x ? -1 : 0;
        g.color(0xFFFFD040);
        g.fillPoly(POLY, 7);
        g.color(c);
        g.fillCircle(x, y + 2, 2);
    }

    /** Antena do Sinal: mastro com luz da cor do dono e anéis a mostrar o alcance da conversão. */
    static void antenna(Gfx g, World w, Sector s, float time) {
        float x = s.fx + 1.3f * T, y = s.fy;
        int c = s.owner == World.NEUTRAL ? 0xFFDDDDDD : teamColor(s.owner);
        if (s.owner != World.NEUTRAL) {
            float p = (time * 0.6f) % 1f;
            g.color(alpha(c, 0.35f * (1 - p)));
            g.strokeCircle(s.fx, s.fy, World.ANTENNA_RANGE * p, 2);
            g.color(alpha(c, 0.18f));
            g.strokeCircle(s.fx, s.fy, World.ANTENNA_RANGE, 1.2f);
        }
        g.color(0x55000000);
        g.fillOval(x + 4, y + 3, 10, 4);
        g.color(0xFF4A4D52);
        g.line(x - 6, y + 2, x, y - 34, 2);
        g.line(x + 6, y + 2, x, y - 34, 2);
        g.line(x - 4, y - 8, x + 4, y - 8, 1.5f);
        g.line(x - 2, y - 20, x + 2, y - 20, 1.5f);
        g.color(0xFF2C2E32);
        g.fillCircle(x, y - 34, 3.2f);
        g.color(blink(time) ? c : shade(c, 0.6f));
        g.fillCircle(x, y - 34, 2.2f);
    }

    static void pedestal(Gfx g, World.Relic r) {
        g.color(0x55000000);
        g.fillOval(r.hx + 2, r.hy + 4, 11, 5);
        g.color(0xFF6E6A66);
        g.fillRect(r.hx - 9, r.hy - 2, 18, 8);
        g.color(0xFF9A948C);
        g.fillRect(r.hx - 9, r.hy - 4, 18, 3);
        g.color(teamColor(r.team));
        g.fillRect(r.hx - 7, r.hy + 1, 14, 2);
    }

    /** Relíquia: gema da cor da equipa dona, com brilho. */
    static void gem(Gfx g, float x, float y, int team, float time) {
        int c = teamColor(team);
        g.color(alpha(c, 0.3f + 0.15f * (float) Math.sin(time * 6)));
        g.fillCircle(x, y, 9);
        POLY[0] = x; POLY[1] = y - 8; POLY[2] = x + 6; POLY[3] = y;
        POLY[4] = x; POLY[5] = y + 8; POLY[6] = x - 6; POLY[7] = y;
        g.color(shade(c, 0.55f));
        g.fillPoly(POLY, 4);
        POLY[0] = x; POLY[1] = y - 6; POLY[2] = x + 4; POLY[3] = y;
        POLY[4] = x; POLY[5] = y + 6; POLY[6] = x - 4; POLY[7] = y;
        g.color(shade(c, 1.3f));
        g.fillPoly(POLY, 4);
        g.color(0xFFFFFFFF);
        g.fillRect(x - 1.5f, y - 3, 1.5f, 2);
    }

    static boolean visible(float x, float y, float r, float vx0, float vy0, float vx1, float vy1) {
        return x + r >= vx0 && x - r <= vx1 && y + r >= vy0 && y - r <= vy1;
    }

    static void hpBar(Gfx g, float cx, float y, float w, float f) {
        g.color(0xAA000000);
        g.fillRect(cx - w / 2 - 1, y - 1, w + 2, 5);
        g.color(f > 0.6f ? 0xFF6BE05A : f > 0.3f ? 0xFFF0D040 : 0xFFF04A3A);
        g.fillRect(cx - w / 2, y, w * Math.max(0, f), 3);
    }

    static void effect(Gfx g, Fx f) {
        float p = f.t / f.life;
        switch (f.kind) {
            case Fx.TRACER:
                g.color(alpha(f.color, 1 - p));
                g.line(f.x, f.y, f.x2, f.y2, 1.6f);
                break;
            case Fx.FLASH:
                g.color(alpha(0xFFFFE9A0, 1 - p));
                g.fillCircle(f.x, f.y, f.size * (1.2f - p * 0.5f));
                break;
            case Fx.BOOM: {
                float r = f.size * (0.35f + 0.75f * p);
                g.color(alpha(0xFFFF7A1A, 0.9f * (1 - p)));
                g.fillCircle(f.x, f.y, r);
                g.color(alpha(0xFFFFE070, 1 - p * 1.6f));
                g.fillCircle(f.x, f.y, r * 0.55f * (1 - p));
                g.color(alpha(0xFF3A2A20, 0.5f * (1 - p)));
                g.strokeCircle(f.x, f.y, r * 1.1f, 2 + f.size * 0.1f);
                break;
            }
            case Fx.SMOKE:
                g.color(alpha(0xFF6E6A66, 0.45f * (1 - p)));
                g.fillCircle(f.x, f.y, f.size * (0.6f + p));
                break;
            case Fx.RING:
                g.color(alpha(f.color, 1 - p));
                g.strokeCircle(f.x, f.y, f.size * p, 3);
                break;
            case Fx.DEBRIS:
                g.color(alpha(0xFF2A2622, 1 - p));
                g.fillRect(f.x - f.size / 2, f.y - f.size / 2, f.size, f.size);
                break;
        }
    }

    // ---------------------------------------------------------------- bandeira

    static void flag(Gfx g, Sector s, float time, boolean alert) {
        float x = s.fx, y = s.fy;
        int c = teamColor(s.owner);
        if (s.owner == World.NEUTRAL) c = 0xFFE6E6DE;
        if (alert) {
            // inimigos no setor: anel ténue à volta do mastro e o pano a piscar
            g.color(alpha(ALERT, 0.35f + 0.25f * (float) Math.sin(time * 9)));
            g.strokeCircle(x, y, 10, 1.6f);
            if (blink(time)) c = ALERT;
        }
        g.color(0x55000000);
        g.fillOval(x + 3, y + 2, 9, 5);
        g.color(0xFF7A7468);
        g.fillCircle(x, y, 6);
        g.color(0xFF4A453E);
        g.fillCircle(x, y, 3);
        float top = y - 28;
        g.color(0xFF2C2A26);
        g.line(x, y, x, top, 2.4f);
        int n = 6;
        int k = 0;
        for (int i = 0; i <= n; i++) {
            float f = (float) i / n;
            float wave = (float) Math.sin(time * 6 + f * 4 + s.idx) * 2.2f * f;
            POLY[k++] = x + f * 20;
            POLY[k++] = top + f * 4 + wave;
        }
        for (int i = n; i >= 0; i--) {
            float f = (float) i / n;
            float wave = (float) Math.sin(time * 6 + f * 4 + s.idx) * 2.2f * f;
            POLY[k++] = x + f * 20;
            POLY[k++] = top + 13 - f * 4 + wave;
        }
        g.color(shade(c, 0.6f));
        for (int i = 0; i < k; i += 2) POLY[i + 1] += 1.2f;
        g.fillPoly(POLY, k / 2);
        for (int i = 0; i < k; i += 2) POLY[i + 1] -= 1.2f;
        g.color(c);
        g.fillPoly(POLY, k / 2);
        g.color(0xFFF2E6C8);
        g.fillCircle(x, top - 1, 2.2f);
    }

    // ---------------------------------------------------------------- edifícios

    static void building(Gfx g, Building b, float time) {
        float x = b.tx * T, y = b.ty * T, w = b.tw * T, h = b.th * T;
        int c = teamColor(b.team);
        if (b.kind == Building.TURRET) { turret(g, b, c); return; }
        if (b.kind == Building.FORT) { fort(g, b, c, time); return; }
        // fábrica
        g.color(0x55000000);
        g.fillRect(x + 5, y + 6, w, h);
        g.color(0xFF3E4248);
        g.fillRoundRect(x + 1, y + 1, w - 2, h - 2, 4);
        g.color(0xFF7D838C);
        g.fillRoundRect(x + 3, y + 3, w - 6, h - 6, 3);
        g.color(0xFF62686F);
        g.fillRect(x + 6, y + h * 0.28f, w - 12, h * 0.52f);
        g.color(0x33FFFFFF);
        for (float lx = x + 10; lx < x + w - 8; lx += 9) g.line(lx, y + h * 0.3f, lx, y + h * 0.78f, 1.2f);
        // faixa da equipa
        g.color(c);
        g.fillRect(x + 3, b.doorUp ? y + h - 3 - h * 0.17f : y + 3, w - 6, h * 0.17f);
        // porta
        float dw = w * 0.32f, dh = h * 0.2f;
        float dx = x + (w - dw) / 2, dy = b.doorUp ? y + 1 : y + h - dh - 1;
        g.color(0xFF24272B);
        g.fillRect(dx, dy, dw, dh);
        g.color(shade(c, 0.8f));
        g.strokeRect(dx, dy, dw, dh, 1.5f);
        g.color(0x55FFD860);
        for (float lx = dx + 3; lx < dx + dw - 2; lx += 6) g.line(lx, dy + 2, lx + 3, dy + dh - 2, 1.2f);
        // chaminé
        float chx = x + w * 0.82f, chy = y + h * 0.4f;
        g.color(0xFF2E3135);
        g.fillCircle(chx, chy, 6);
        g.color(0xFF555A60);
        g.fillCircle(chx, chy, 3.5f);
        // ícone no telhado
        float ix = x + w * 0.38f, iy = y + h * 0.52f;
        g.color(0xFF2E3135);
        g.fillCircle(ix, iy, 9);
        g.color(b.team == World.NEUTRAL ? 0xFFBFC2C6 : c);
        if (b.kind == Building.FACT_ROBOT) {
            g.fillRoundRect(ix - 5, iy - 5, 10, 9, 2.5f);
            g.color(0xFF2E3135);
            g.fillRect(ix - 3.5f, iy - 2.5f, 7, 2.2f);
            g.color(b.team == World.NEUTRAL ? 0xFFBFC2C6 : c);
            g.line(ix, iy - 5, ix, iy - 7.5f, 1.4f);
        } else {
            g.strokeCircle(ix, iy, 5.5f, 2.2f);
            g.fillCircle(ix, iy, 2);
            for (int i = 0; i < 6; i++) {
                float a = i * 1.0472f + time * 0.5f;
                g.line(ix + (float) Math.cos(a) * 5.5f, iy + (float) Math.sin(a) * 5.5f,
                       ix + (float) Math.cos(a) * 8, iy + (float) Math.sin(a) * 8, 2.2f);
            }
        }
        if (b.team != World.NEUTRAL) {
            float by = b.doorUp ? y + h + 4 : y - 7;
            g.color(0xAA000000);
            g.fillRect(x + 4, by, w - 8, 4);
            g.color(c);
            g.fillRect(x + 5, by + 1, (w - 10) * Math.min(1, b.progress), 2);
        }
    }

    private static void turret(Gfx g, Building b, int c) {
        float cx = b.x, cy = b.y, r = b.tw * T * 0.46f;
        g.color(0x55000000);
        g.fillCircle(cx + 4, cy + 5, r);
        if (!b.alive) {
            g.color(0xFF3B3835);
            octagon(g, cx, cy, r * 0.9f);
            g.color(0xFF55504A);
            g.fillCircle(cx - 6, cy - 4, 5);
            g.fillCircle(cx + 7, cy + 3, 6);
            g.color(0xFF2A2725);
            g.line(cx - 10, cy + 8, cx + 4, cy - 9, 2.5f);
            return;
        }
        g.color(0xFF4A4D52);
        octagon(g, cx, cy, r);
        g.color(0xFF6E737A);
        octagon(g, cx, cy, r * 0.82f);
        g.color(b.team == World.NEUTRAL ? 0xFF8A8A84 : c);
        g.strokeCircle(cx, cy, r * 0.62f, 3);
        g.save();
        g.translate(cx, cy);
        g.rotate(q(b.aim));
        g.color(0xFF2E3135);
        g.fillRect(4, -5.5f, r * 1.15f, 3.6f);
        g.fillRect(4, 2, r * 1.15f, 3.6f);
        g.color(b.flash > 0 ? 0xFFFFFFFF : 0xFF5A5F66);
        g.fillCircle(0, 0, r * 0.48f);
        g.color(b.team == World.NEUTRAL ? 0xFF8A8A84 : shade(c, 0.85f));
        g.fillRoundRect(-r * 0.25f, -r * 0.2f, r * 0.45f, r * 0.4f, 2);
        g.restore();
    }

    private static void octagon(Gfx g, float cx, float cy, float r) {
        for (int i = 0; i < 8; i++) {
            double a = Math.PI / 8 + i * Math.PI / 4;
            POLY[i * 2] = cx + (float) Math.cos(a) * r;
            POLY[i * 2 + 1] = cy + (float) Math.sin(a) * r;
        }
        g.fillPoly(POLY, 8);
    }

    private static void fort(Gfx g, Building b, int c, float time) {
        float x = b.tx * T, y = b.ty * T, w = b.tw * T, h = b.th * T;
        g.color(0x66000000);
        g.fillRect(x + 6, y + 7, w, h);
        if (!b.alive) {
            g.color(0xFF35322F);
            g.fillRoundRect(x + 4, y + 4, w - 8, h - 8, 6);
            g.color(0xFF4E4A45);
            for (int i = 0; i < 7; i++) g.fillCircle(x + 12 + (i * 37 % 70), y + 14 + (i * 23 % 64), 6 + i % 3 * 2);
            return;
        }
        g.color(0xFF3A3D42);
        g.fillRoundRect(x, y, w, h, 6);
        g.color(0xFF767C84);
        g.fillRoundRect(x + 4, y + 4, w - 8, h - 8, 5);
        g.color(0xFF5B6168);
        g.fillRoundRect(x + 14, y + 14, w - 28, h - 28, 4);
        // torres
        float[][] corners = {{x + 9, y + 9}, {x + w - 9, y + 9}, {x + 9, y + h - 9}, {x + w - 9, y + h - 9}};
        for (float[] p : corners) {
            g.color(0xFF3A3D42);
            g.fillCircle(p[0], p[1], 11);
            g.color(0xFF8A9098);
            g.fillCircle(p[0], p[1], 8.5f);
            g.color(c);
            g.strokeCircle(p[0], p[1], 6, 2.2f);
        }
        // cúpula e arma
        float cx = b.x, cy = b.y;
        g.save();
        g.translate(cx, cy);
        g.rotate(q(b.aim));
        g.color(0xFF2E3135);
        g.fillRect(6, -2.5f, 24, 5);
        g.restore();
        g.color(b.flash > 0 ? 0xFFFFFFFF : shade(c, 0.75f));
        g.fillCircle(cx, cy, 14);
        g.color(c);
        g.fillCircle(cx, cy, 10.5f);
        g.color(0x55FFFFFF);
        g.fillCircle(cx - 3.5f, cy - 4, 4);
        float pulse = 0.5f + 0.5f * (float) Math.sin(time * 3);
        g.color(alpha(0xFFFFFFFF, 0.3f + 0.4f * pulse));
        g.fillCircle(cx, cy, 2.5f);
    }

    // ---------------------------------------------------------------- unidades

    /** Desenha uma unidade centrada em (0, 0). Usado no mapa e nos ícones do painel. */
    /** Ângulos em 16 direções, como os sprites antigos. */
    static float q(float a) { return (float) (Math.round(a / (Math.PI / 8)) * (Math.PI / 8)); }

    public static void unitShape(Gfx g, UnitType t, int team, float angle, float aim, float anim, boolean hit) {
        angle = q(angle);
        aim = q(aim);
        int c = teamColor(team);
        int dk = shade(c, 0.5f);
        float r = t.radius;
        g.color(0x40000000);
        g.fillOval(3, 4, r * 1.05f, r * 0.95f);
        if (!t.vehicle) {
            g.save();
            g.rotate(aim);
            float step = (float) Math.sin(anim * 0.35f) * r * 0.45f;
            g.color(0xFF2B2D30);
            g.fillOval(step, -r * 0.5f, r * 0.36f, r * 0.24f);
            g.fillOval(-step, r * 0.5f, r * 0.36f, r * 0.24f);
            // arma
            if (t == UnitType.ATIRADOR) {
                g.color(0xFF1E2022);
                g.line(-r * 0.2f, r * 0.45f, r * 1.9f, r * 0.45f, 2.4f);
                g.color(0xFF46494D);
                g.fillRect(r * 0.4f, r * 0.3f, r * 0.5f, r * 0.3f);
            } else if (t == UnitType.BAZUCA) {
                g.color(0xFF4F5A3A);
                g.fillRoundRect(-r * 0.8f, -r * 0.78f, r * 2.0f, r * 0.42f, r * 0.2f);
                g.color(0xFF2A2E22);
                g.fillRect(r * 1.05f, -r * 0.8f, r * 0.15f, r * 0.46f);
            } else {
                g.color(0xFF1E2022);
                g.line(r * 0.2f, r * 0.45f, r * 1.25f, r * 0.45f, 2.6f);
            }
            // corpo
            g.color(hit ? 0xFFFFFFFF : dk);
            g.fillOval(0, 0, r * 0.82f, r * 1.02f);
            g.color(hit ? 0xFFFFFFFF : c);
            g.fillOval(-r * 0.05f, 0, r * 0.68f, r * 0.88f);
            if (t == UnitType.BAZUCA) {
                g.color(dk);
                g.fillCircle(0, -r * 0.62f, r * 0.26f);
                g.fillCircle(0, r * 0.62f, r * 0.26f);
            }
            // cabeça e visor
            g.color(t == UnitType.ATIRADOR ? 0xFF6D7176 : 0xFFC9CDD2);
            g.fillCircle(r * 0.08f, 0, r * 0.44f);
            g.color(t == UnitType.ATIRADOR ? 0xFFFF5A4A : shade(c, 1.45f));
            g.fillRoundRect(r * 0.24f, -r * 0.3f, r * 0.2f, r * 0.6f, r * 0.08f);
            g.restore();
            return;
        }
        boolean neutral = team == World.NEUTRAL;
        int body = neutral ? 0xFF8A8A80 : c;
        int bodyDk = shade(body, 0.55f);
        g.save();
        g.rotate(angle);
        if (t == UnitType.JIPE) {
            g.color(0xFF1C1D1F);
            g.fillRoundRect(r * 0.3f, -r * 0.82f, r * 0.46f, r * 0.26f, 2);
            g.fillRoundRect(r * 0.3f, r * 0.56f, r * 0.46f, r * 0.26f, 2);
            g.fillRoundRect(-r * 0.78f, -r * 0.82f, r * 0.46f, r * 0.26f, 2);
            g.fillRoundRect(-r * 0.78f, r * 0.56f, r * 0.46f, r * 0.26f, 2);
            g.color(hit ? 0xFFFFFFFF : bodyDk);
            g.fillRoundRect(-r * 0.92f, -r * 0.6f, r * 1.84f, r * 1.2f, r * 0.3f);
            g.color(hit ? 0xFFFFFFFF : body);
            g.fillRoundRect(-r * 0.84f, -r * 0.52f, r * 1.68f, r * 1.04f, r * 0.26f);
            g.color(0xFF2A3A44);
            g.fillRoundRect(r * 0.18f, -r * 0.44f, r * 0.2f, r * 0.88f, 2);
            g.color(bodyDk);
            g.fillRect(r * 0.5f, -r * 0.08f, r * 0.3f, r * 0.16f);
            g.restore();
            g.save();
            g.rotate(aim);
            g.color(0xFF1E2022);
            g.line(-r * 0.2f, 0, r * 0.95f, 0, 2.6f);
            g.color(0xFF46494D);
            g.fillCircle(-r * 0.25f, 0, r * 0.22f);
            g.restore();
            return;
        }
        // tanque
        g.color(0xFF1C1D1F);
        g.fillRoundRect(-r * 0.95f, -r * 0.88f, r * 1.9f, r * 0.38f, 3);
        g.fillRoundRect(-r * 0.95f, r * 0.5f, r * 1.9f, r * 0.38f, 3);
        g.color(0xFF3D3F42);
        float off = (anim * 0.5f) % 6f;
        for (float lx = -r * 0.9f + off; lx < r * 0.9f; lx += 6) {
            g.line(lx, -r * 0.86f, lx, -r * 0.52f, 1.4f);
            g.line(lx, r * 0.52f, lx, r * 0.86f, 1.4f);
        }
        g.color(hit ? 0xFFFFFFFF : bodyDk);
        g.fillRoundRect(-r * 0.86f, -r * 0.58f, r * 1.72f, r * 1.16f, 4);
        g.color(hit ? 0xFFFFFFFF : body);
        g.fillRoundRect(-r * 0.78f, -r * 0.5f, r * 1.56f, r * 1.0f, 3.5f);
        g.color(0x30000000);
        g.fillRect(-r * 0.78f, r * 0.2f, r * 1.56f, r * 0.3f);
        g.restore();
        g.save();
        g.rotate(aim);
        g.color(0xFF1E2022);
        g.fillRoundRect(0, -r * 0.12f, r * 1.35f, r * 0.24f, 2);
        g.fillRect(r * 1.2f, -r * 0.17f, r * 0.2f, r * 0.34f);
        g.color(hit ? 0xFFFFFFFF : bodyDk);
        g.fillCircle(0, 0, r * 0.47f);
        g.color(hit ? 0xFFFFFFFF : shade(body, 0.85f));
        g.fillCircle(0, 0, r * 0.4f);
        g.color(bodyDk);
        g.fillCircle(-r * 0.12f, -r * 0.12f, r * 0.13f);
        g.restore();
    }

    // ---------------------------------------------------------------- minimapa e comandante

    public static void minimap(Gfx g, World w, float x, float y, float mw, float mh,
                               float camX, float camY, float viewW, float viewH) {
        g.color(0xCC101214);
        g.fillRoundRect(x - 4, y - 4, mw + 8, mh + 8, 6);
        g.image("mini-" + w.level.idx, w.W * 4, w.H * 4, new Gfx.PixelSource() {
            public int[] pixels() { return TerrainArt.mini(w.art(), w); }
        }, x, y, mw, mh);
        float sx = mw / (w.W * T), sy = mh / (w.H * T);
        for (Sector s : w.sectors) {
            if (s.owner == World.NEUTRAL) continue;
            g.color(alpha(teamColor(s.owner), 0.28f));
            g.fillRect(x + s.x0 * T * sx, y + s.y0 * T * sy, (s.x1 - s.x0 + 1) * T * sx, (s.y1 - s.y0 + 1) * T * sy);
        }
        if (w.level.firePulses > 0 && w.fireSafe(w.time) < 1) {
            float r = w.fireSafe(w.time), hw = r * mw / 2, hh = r * mh / 2;
            g.color(alpha(LAVA, 0.75f));
            g.fillRect(x, y, mw, mh / 2 - hh);
            g.fillRect(x, y + mh / 2 + hh, mw, mh / 2 - hh);
            g.fillRect(x, y + mh / 2 - hh, mw / 2 - hw, 2 * hh);
            g.fillRect(x + mw / 2 + hw, y + mh / 2 - hh, mw / 2 - hw, 2 * hh);
        }
        for (Building b : w.buildings) {
            if (!b.alive) continue;
            g.color(b.team == World.NEUTRAL ? 0xFFDDDDDD : teamColor(b.team));
            g.fillRect(x + b.tx * T * sx, y + b.ty * T * sy, b.tw * T * sx, b.th * T * sy);
        }
        for (Sector s : w.sectors) {
            g.color(0xFF000000);
            g.fillCircle(x + s.fx * sx, y + s.fy * sy, 3.2f);
            boolean on = alert(w, s) && blink(w.time);
            g.color(on ? ALERT : s.owner == World.NEUTRAL ? 0xFFFFFFFF : teamColor(s.owner));
            g.fillCircle(x + s.fx * sx, y + s.fy * sy, on ? 2.8f : 2.2f);
        }
        for (World.Relic r : w.relics) {
            if (r.carrier != null && hidden(w, r.carrier)) continue;
            g.color(0xFFFFFFFF);
            g.fillRect(x + r.x * sx - 2.5f, y + r.y * sy - 2.5f, 5, 5);
            g.color(r.carrier != null && blink(w.time) ? 0xFFFFFFFF : teamColor(r.team));
            g.fillRect(x + r.x * sx - 1.5f, y + r.y * sy - 1.5f, 3, 3);
        }
        for (Unit u : w.units) {
            if (!u.alive || hidden(w, u)) continue;
            g.color(u.team == World.NEUTRAL ? 0xFFCCCCCC : u.selected ? 0xFF7CFC6A : shade(teamColor(u.team), 1.25f));
            float d = u.type.vehicle ? 2.4f : 1.8f;
            g.fillRect(x + u.x * sx - d / 2, y + u.y * sy - d / 2, d, d);
        }
        g.color(0xDDFFFFFF);
        g.strokeRect(x + camX * sx, y + camY * sy, viewW * sx, viewH * sy, 1.4f);
    }

    /** Retrato do Comandante Brix (robô veterano do lado laranja). */
    public static void brix(Gfx g, float cx, float cy, float s, float time) {
        g.color(0xFF2C2E31);
        g.line(cx + s * 0.18f, cy - s * 0.42f, cx + s * 0.28f, cy - s * 0.72f, s * 0.05f);
        boolean blink = (time % 1.6f) < 0.8f;
        g.color(blink ? 0xFFFF5A3A : 0xFF7A2A1A);
        g.fillCircle(cx + s * 0.28f, cy - s * 0.74f, s * 0.07f);
        g.color(0xFF2C2E31);
        g.fillRoundRect(cx - s * 0.52f, cy - s * 0.47f, s * 1.04f, s * 0.98f, s * 0.2f);
        g.color(0xFF9AA3AD);
        g.fillRoundRect(cx - s * 0.47f, cy - s * 0.42f, s * 0.94f, s * 0.88f, s * 0.17f);
        g.color(C_PLAYER);
        g.fillRect(cx - s * 0.47f, cy - s * 0.42f, s * 0.94f, s * 0.12f);
        g.color(0xFF6F7780);
        g.fillCircle(cx - s * 0.52f, cy, s * 0.1f);
        g.fillCircle(cx + s * 0.52f, cy, s * 0.1f);
        g.color(0xFF1B1D20);
        g.fillRoundRect(cx - s * 0.36f, cy - s * 0.2f, s * 0.72f, s * 0.22f, s * 0.1f);
        float look = (float) Math.sin(time * 0.9f) * s * 0.12f;
        g.color(0xFFFFB347);
        g.fillRoundRect(cx - s * 0.13f + look, cy - s * 0.16f, s * 0.26f, s * 0.14f, s * 0.06f);
        g.color(0xFF4E555C);
        g.fillRoundRect(cx - s * 0.28f, cy + s * 0.14f, s * 0.56f, s * 0.2f, s * 0.05f);
        g.color(0xFF2C2E31);
        for (int i = 0; i < 4; i++) {
            float lx = cx - s * 0.2f + i * s * 0.133f;
            g.line(lx, cy + s * 0.16f, lx, cy + s * 0.32f, s * 0.03f);
        }
        g.color(0xFF5A626B);
        g.line(cx - s * 0.36f, cy - s * 0.3f, cx - s * 0.16f, cy - s * 0.27f, s * 0.04f);
    }
}
