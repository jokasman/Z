package pt.dedinho.core;

import java.util.Random;

/** Gera os sons como ficheiros WAV (16 bits, mono, 22 050 Hz). Sons suaves, sem estalidos. */
public final class Sintese {
    public static final int RATE = 22050;
    static final float TAU = 6.2831855f;
    /** Pentatónica de dó: dó, ré, mi, sol, lá, dó, ré, mi. */
    static final float[] NOTAS = {261.63f, 293.66f, 329.63f, 392.00f, 440.00f, 523.25f, 587.33f, 659.26f};

    private Sintese() { }

    public static byte[] wav(int id) { return wav(amostras(id)); }

    static float[] amostras(int id) {
        Random r = new Random(500 + id);
        float[] s;
        if (id >= Som.NOTA && id < Som.NOTA + 8) s = marimba(NOTAS[id - Som.NOTA], 1.1f);
        else switch (id) {
            case Som.POP: s = pop(r); break;
            case Som.BRILHO: s = sinos(new float[]{1568, 2093, 2637}, 0.07f, 0.35f); break;
            case Som.TOQUE: s = bolha(0.12f); break;
            case Som.FOLHAS: s = folhas(r); break;
            case Som.VIVA: s = sinos(new float[]{523, 659, 784, 1047}, 0.11f, 0.5f); break;
            case Som.GATO: s = gato(); break;
            case Som.CAO: s = cao(r); break;
            case Som.PINTO: s = pinto(); break;
            case Som.SAPO: s = sapo(); break;
            case Som.PORCO: s = porco(r); break;
            case Som.VACA: s = vaca(); break;
            case Som.CERTO: s = sinos(new float[]{784, 1175}, 0.09f, 0.5f); break;
            case Som.OPS: s = ops(); break;
            case Som.VIRA: s = vira(r); break;
            case Som.RATO: s = rato(); break;
            case Som.MACACO: s = macaco(); break;
            case Som.LEAO: s = leao(r); break;
            case Som.PATO: s = pato(); break;
            case Som.COELHO: s = coelho(); break;
            case Som.URSO: s = urso(r); break;
            case Som.NHAM: s = nham(r); break;
            case Som.PRESENTE: s = sinos(new float[]{784, 988, 1175, 1568, 1976}, 0.07f, 0.4f); break;
            case Som.CLIQUE: s = clique(r); break;
            case Som.SPLASH: s = splash(r); break;
            case Som.DING: s = ding(); break;
            case Som.SOPRO: s = sopro(r); break;
            case Som.MEXE: s = mexe(r); break;
            default: s = new float[200];
        }
        suavizar(s);
        return s;
    }

    /** Entrada e saída em rampa (evita estalidos) e limite de volume. */
    static void suavizar(float[] s) {
        int n = s.length, a = Math.min(n / 4, 60), b = Math.min(n / 4, 400);
        for (int i = 0; i < a; i++) s[i] *= i / (float) a;
        for (int i = 0; i < b; i++) s[n - 1 - i] *= i / (float) b;
        for (int i = 0; i < n; i++) s[i] = Math.max(-0.95f, Math.min(0.95f, s[i]));
    }

    static byte[] wav(float[] s) {
        int n = s.length;
        byte[] out = new byte[44 + n * 2];
        put(out, 0, "RIFF");
        le32(out, 4, 36 + n * 2);
        put(out, 8, "WAVEfmt ");
        le32(out, 16, 16);
        le16(out, 20, 1);
        le16(out, 22, 1);
        le32(out, 24, RATE);
        le32(out, 28, RATE * 2);
        le16(out, 32, 2);
        le16(out, 34, 16);
        put(out, 36, "data");
        le32(out, 40, n * 2);
        for (int i = 0; i < n; i++) {
            int v = (int) (s[i] * 32000);
            out[44 + i * 2] = (byte) v;
            out[45 + i * 2] = (byte) (v >> 8);
        }
        return out;
    }

    private static void put(byte[] b, int o, String s) { for (int i = 0; i < s.length(); i++) b[o + i] = (byte) s.charAt(i); }

    private static void le32(byte[] b, int o, int v) { for (int i = 0; i < 4; i++) b[o + i] = (byte) (v >> (8 * i)); }

    private static void le16(byte[] b, int o, int v) { b[o] = (byte) v; b[o + 1] = (byte) (v >> 8); }

    private static float[] novo(float dur) { return new float[(int) (dur * RATE)]; }

    /** Lâmina de madeira: fundamental + harmónicos agudos que morrem depressa. */
    static float[] marimba(float f, float dur) {
        float[] s = novo(dur);
        for (int i = 0; i < s.length; i++) {
            float t = (float) i / RATE;
            float v = (float) (Math.sin(TAU * f * t) * Math.exp(-t / 0.35)
                + 0.35 * Math.sin(TAU * f * 4 * t) * Math.exp(-t / 0.06)
                + 0.12 * Math.sin(TAU * f * 9.8 * t) * Math.exp(-t / 0.02));
            s[i] = v * 0.55f;
        }
        return s;
    }

    /** Bloco a encaixar: dois estalos de plástico curtos. */
    static float[] clique(Random r) {
        float[] s = novo(0.12f);
        for (int k = 0; k < 2; k++) {
            int o = (int) (k * 0.035f * RATE);
            float lp = 0;
            for (int i = o; i < s.length; i++) {
                float t = (float) (i - o) / RATE;
                lp += 0.5f * ((r.nextFloat() * 2 - 1) - lp);
                s[i] += (float) ((Math.sin(TAU * (1800 - k * 500) * t) * 0.5 + lp * 0.5) * Math.exp(-t / 0.008)) * (k == 0 ? 0.6f : 0.8f);
            }
        }
        return s;
    }

    /** Água: um "chap" de ruído e bolhinhas a subir. */
    static float[] splash(Random r) {
        float[] s = novo(0.5f);
        float lp = 0;
        for (int i = 0; i < s.length; i++) {
            float t = (float) i / RATE;
            lp += 0.25f * ((r.nextFloat() * 2 - 1) - lp);
            s[i] = (float) (lp * Math.exp(-t / 0.09) * 1.3);
        }
        for (int k = 0; k < 4; k++) {
            int o = (int) ((0.08f + k * 0.07f) * RATE);
            float ph = 0, f0 = 500 + r.nextFloat() * 400;
            for (int i = o; i < s.length && i < o + 0.06f * RATE; i++) {
                float t = (float) (i - o) / RATE;
                ph += TAU * (f0 + 6000 * t) / RATE;
                s[i] += (float) (Math.sin(ph) * Math.sin(Math.PI * t / 0.06) * 0.25);
            }
        }
        return s;
    }

    /** Campainha do forno. */
    static float[] ding() {
        float[] s = novo(1.2f);
        for (int i = 0; i < s.length; i++) {
            float t = (float) i / RATE;
            s[i] = (float) ((Math.sin(TAU * 1318 * t) + 0.4 * Math.sin(TAU * 3290 * t) * Math.exp(-t / 0.1))
                * Math.exp(-t / 0.4)) * 0.45f;
        }
        return s;
    }

    /** Soprar velas: sopro de ar que cresce e acaba. */
    static float[] sopro(Random r) {
        float[] s = novo(0.6f);
        float lp = 0, lp2 = 0;
        for (int i = 0; i < s.length; i++) {
            float t = (float) i / RATE;
            lp += 0.3f * ((r.nextFloat() * 2 - 1) - lp);
            lp2 += 0.3f * (lp - lp2);
            s[i] = (float) (lp2 * Math.sin(Math.PI * Math.min(1, t / 0.6)) * 1.1);
        }
        return s;
    }

    /** Colher a mexer na massa: chape mole que vai e vem. */
    static float[] mexe(Random r) {
        float[] s = novo(0.45f);
        float lp = 0;
        for (int i = 0; i < s.length; i++) {
            float t = (float) i / RATE;
            lp += (0.08f + 0.1f * (float) Math.abs(Math.sin(TAU * 4 * t))) * ((r.nextFloat() * 2 - 1) - lp);
            s[i] = (float) (lp * Math.sin(Math.PI * t / 0.45) * 0.9);
        }
        return s;
    }

    /** Sequência de notas de sino (brilho, festa). */
    static float[] sinos(float[] fs, float passo, float vol) {
        float dur = passo * fs.length + 0.45f;
        float[] s = novo(dur);
        for (int k = 0; k < fs.length; k++) {
            int o = (int) (k * passo * RATE);
            for (int i = o; i < s.length; i++) {
                float t = (float) (i - o) / RATE;
                s[i] += (float) ((Math.sin(TAU * fs[k] * t) + 0.25 * Math.sin(TAU * fs[k] * 2.01 * t))
                    * Math.exp(-t / 0.15)) * vol;
            }
        }
        return s;
    }

    /** Balão a rebentar: estalo curto e um "pop" que desce. */
    static float[] pop(Random r) {
        float[] s = novo(0.25f);
        float ph = 0, lp = 0;
        for (int i = 0; i < s.length; i++) {
            float t = (float) i / RATE;
            float f = 900 * (float) Math.exp(-t / 0.05) + 180;
            ph += TAU * f / RATE;
            lp += 0.35f * ((r.nextFloat() * 2 - 1) - lp);
            s[i] = (float) (Math.sin(ph) * Math.exp(-t / 0.06) * 0.7 + lp * Math.exp(-t / 0.015) * 0.6);
        }
        return s;
    }

    /** Bolha: um "blup" que sobe. */
    static float[] bolha(float dur) {
        float[] s = novo(dur);
        float ph = 0;
        for (int i = 0; i < s.length; i++) {
            float t = (float) i / RATE;
            ph += TAU * (380 + 900 * t / dur) / RATE;
            s[i] = (float) (Math.sin(ph) * Math.sin(Math.PI * t / dur)) * 0.45f;
        }
        return s;
    }

    /** "Oh-oh" brincalhão: duas notas a descer, suaves (nunca soa a castigo). */
    static float[] ops() {
        float[] s = novo(0.5f);
        float[] fs = {440, 349};
        for (int k = 0; k < 2; k++) {
            int o = (int) (k * 0.18f * RATE);
            float ph = 0;
            for (int i = o; i < s.length; i++) {
                float t = (float) (i - o) / RATE;
                ph += TAU * fs[k] * (1 - 0.06f * Math.min(1, t / 0.2f)) / RATE;
                s[i] += (float) ((Math.sin(ph) + 0.2 * Math.sin(ph * 2)) * Math.min(1, t / 0.01) * Math.exp(-t / 0.12)) * 0.4f;
            }
        }
        return s;
    }

    /** Carta a virar: um "fff" curto. */
    static float[] vira(Random r) {
        float[] s = novo(0.14f);
        float lp = 0;
        for (int i = 0; i < s.length; i++) {
            float t = (float) i / RATE;
            lp += 0.25f * ((r.nextFloat() * 2 - 1) - lp);
            s[i] = lp * (float) Math.sin(Math.PI * t / 0.14f) * 0.9f;
        }
        return s;
    }

    /** Arbusto a abanar: ruído filtrado em pequenas rajadas. */
    static float[] folhas(Random r) {
        float[] s = novo(0.35f);
        float lp = 0, hp = 0;
        for (int i = 0; i < s.length; i++) {
            float t = (float) i / RATE;
            float n = r.nextFloat() * 2 - 1;
            lp += 0.5f * (n - lp);
            hp = lp - hp * 0.2f;
            float env = (float) (Math.abs(Math.sin(t * 40)) * Math.sin(Math.PI * t / 0.35));
            s[i] = hp * env * 0.35f;
        }
        return s;
    }

    /** Onda dente de serra suavizada (vozes dos animais). */
    private static float voz(float ph, int harm) {
        float v = 0;
        for (int k = 1; k <= harm; k++) v += Math.sin(ph * k) / k;
        return v * 0.6f;
    }

    /** "Miau": sobe e desce, com a boca a abrir (mais harmónicos a meio). */
    static float[] gato() {
        float dur = 0.7f;
        float[] s = novo(dur);
        float ph = 0;
        for (int i = 0; i < s.length; i++) {
            float t = (float) i / RATE, x = t / dur;
            float f = 520 + 380 * (float) Math.sin(Math.PI * Math.min(1, x * 1.3)) - 120 * x;
            f *= 1 + 0.015f * (float) Math.sin(TAU * 6 * t);
            ph += TAU * f / RATE;
            int harm = 2 + (int) (4 * Math.sin(Math.PI * x));
            s[i] = voz(ph, harm) * (float) Math.sin(Math.PI * x) * 0.6f;
        }
        return s;
    }

    /** "Ão ão": dois latidos curtos. */
    static float[] cao(Random r) {
        float[] s = novo(0.6f);
        for (int b = 0; b < 2; b++) {
            int o = (int) (b * 0.3f * RATE);
            float ph = 0, d = 0.17f;
            for (int i = 0; i < (int) (d * RATE) && o + i < s.length; i++) {
                float t = (float) i / RATE;
                float f = 420 - 260 * t / d;
                ph += TAU * f / RATE;
                float env = (float) (Math.min(1, t / 0.01) * Math.exp(-t / 0.07));
                s[o + i] += (voz(ph, 6) + (r.nextFloat() * 2 - 1) * 0.25f) * env * 0.7f;
            }
        }
        return s;
    }

    /** "Piu piu piu": três piados agudos. */
    static float[] pinto() {
        float[] s = novo(0.55f);
        for (int b = 0; b < 3; b++) {
            int o = (int) (b * 0.17f * RATE);
            float ph = 0, d = 0.1f;
            for (int i = 0; i < (int) (d * RATE) && o + i < s.length; i++) {
                float t = (float) i / RATE;
                ph += TAU * (2600 + 1400 * t / d - 2200 * (t / d) * (t / d)) / RATE;
                s[o + i] += (float) (Math.sin(ph) * Math.sin(Math.PI * t / d)) * 0.4f;
            }
        }
        return s;
    }

    /** "Croac": dois coaxos graves com pulsos rápidos. */
    static float[] sapo() {
        float[] s = novo(0.65f);
        for (int b = 0; b < 2; b++) {
            int o = (int) (b * 0.32f * RATE);
            float ph = 0, d = 0.24f;
            for (int i = 0; i < (int) (d * RATE) && o + i < s.length; i++) {
                float t = (float) i / RATE;
                ph += TAU * (170 + 40 * t / d) / RATE;
                float pulso = (float) (0.5 + 0.5 * Math.sin(TAU * 28 * t));
                s[o + i] += voz(ph, 7) * pulso * (float) Math.sin(Math.PI * t / d) * 0.75f;
            }
        }
        return s;
    }

    /** "Oinc oinc": grunhidos anasalados. */
    static float[] porco(Random r) {
        float[] s = novo(0.55f);
        for (int b = 0; b < 2; b++) {
            int o = (int) (b * 0.27f * RATE);
            float ph = 0, d = 0.2f, lp = 0;
            for (int i = 0; i < (int) (d * RATE) && o + i < s.length; i++) {
                float t = (float) i / RATE;
                ph += TAU * (230 + 120 * t / d) / RATE;
                lp += 0.3f * ((r.nextFloat() * 2 - 1) - lp);
                float pulso = (float) (0.6 + 0.4 * Math.sin(TAU * 45 * t));
                s[o + i] += (voz(ph, 8) * 0.8f + lp * 0.5f) * pulso * (float) Math.sin(Math.PI * t / d) * 0.65f;
            }
        }
        return s;
    }

    /** "Iii iii": dois guinchos agudos com vibrato. */
    static float[] rato() {
        float[] s = novo(0.45f);
        for (int b = 0; b < 2; b++) {
            int o = (int) (b * 0.2f * RATE);
            float ph = 0, d = 0.13f;
            for (int i = 0; i < (int) (d * RATE) && o + i < s.length; i++) {
                float t = (float) i / RATE;
                ph += TAU * (1900 + 500 * t / d + 120 * (float) Math.sin(TAU * 35 * t)) / RATE;
                s[o + i] += (float) ((Math.sin(ph) + 0.3 * Math.sin(ph * 2)) * Math.sin(Math.PI * t / d)) * 0.35f;
            }
        }
        return s;
    }

    /** "Uu uu aa aa": quatro gritinhos a subir, a boca a abrir. */
    static float[] macaco() {
        float[] s = novo(0.75f);
        for (int b = 0; b < 4; b++) {
            int o = (int) (b * 0.17f * RATE);
            float ph = 0, d = 0.14f;
            for (int i = 0; i < (int) (d * RATE) && o + i < s.length; i++) {
                float t = (float) i / RATE;
                ph += TAU * (420 + b * 90 + 250 * t / d) / RATE;
                s[o + i] += voz(ph, 2 + b * 2) * (float) Math.sin(Math.PI * t / d) * 0.6f;
            }
        }
        return s;
    }

    /** Rugido amigável: grave, com ronco, a crescer e a morrer. */
    static float[] leao(Random r) {
        float dur = 1.0f;
        float[] s = novo(dur);
        float ph = 0, lp = 0;
        for (int i = 0; i < s.length; i++) {
            float t = (float) i / RATE, x = t / dur;
            ph += TAU * (110 + 40 * (float) Math.sin(Math.PI * x)) / RATE;
            lp += 0.15f * ((r.nextFloat() * 2 - 1) - lp);
            float ronco = (float) (0.65 + 0.35 * Math.sin(TAU * 22 * t));
            float env = (float) (Math.min(1, x * 5) * Math.min(1, (1 - x) * 2.5));
            s[i] = (voz(ph, 9) * 0.7f + lp * 1.2f) * ronco * env * 0.75f;
        }
        return s;
    }

    /** "Quá quá": dois grasnidos anasalados. */
    static float[] pato() {
        float[] s = novo(0.5f);
        for (int b = 0; b < 2; b++) {
            int o = (int) (b * 0.24f * RATE);
            float ph = 0, d = 0.17f;
            for (int i = 0; i < (int) (d * RATE) && o + i < s.length; i++) {
                float t = (float) i / RATE;
                ph += TAU * (330 - 60 * t / d) / RATE;
                float v = 0;
                for (int k = 3; k <= 9; k++) v += Math.sin(ph * k) / (1 + Math.abs(k - 6));
                s[o + i] += v * (float) (Math.min(1, t / 0.01) * Math.exp(-t / 0.09)) * 0.32f;
            }
        }
        return s;
    }

    /** Coelho: dois saltinhos ("boing" pequeno). */
    static float[] coelho() {
        float[] s = novo(0.5f);
        for (int b = 0; b < 2; b++) {
            int o = (int) (b * 0.22f * RATE);
            float ph = 0, d = 0.18f;
            for (int i = 0; i < (int) (d * RATE) && o + i < s.length; i++) {
                float t = (float) i / RATE;
                ph += TAU * (500 + 700 * t / d) * (1 + 0.06f * (float) Math.sin(TAU * 30 * t)) / RATE;
                s[o + i] += (float) (Math.sin(ph) * Math.sin(Math.PI * t / d)) * 0.45f;
            }
        }
        return s;
    }

    /** Urso: "grrr-oh" grave e simpático. */
    static float[] urso(Random r) {
        float dur = 0.8f;
        float[] s = novo(dur);
        float ph = 0, lp = 0;
        for (int i = 0; i < s.length; i++) {
            float t = (float) i / RATE, x = t / dur;
            ph += TAU * (95 + 35 * x) / RATE;
            lp += 0.1f * ((r.nextFloat() * 2 - 1) - lp);
            float ronco = (float) (0.6 + 0.4 * Math.sin(TAU * 28 * t));
            int harm = 3 + (int) (5 * x);
            s[i] = (voz(ph, harm) + lp * 0.8f) * ronco * (float) Math.sin(Math.PI * x) * 0.8f;
        }
        return s;
    }

    /** "Nham": dentada estaladiça. */
    static float[] nham(Random r) {
        float[] s = novo(0.2f);
        float lp = 0, ph = 0;
        for (int i = 0; i < s.length; i++) {
            float t = (float) i / RATE;
            lp += 0.6f * ((r.nextFloat() * 2 - 1) - lp);
            ph += TAU * (220 - 300 * t) / RATE;
            float grao = (float) Math.abs(Math.sin(TAU * 45 * t));
            s[i] = (float) ((lp * grao * 0.7 + Math.sin(ph) * 0.4) * Math.exp(-t / 0.07)) * 0.8f;
        }
        return s;
    }

    /** "Muuu": nota grave e comprida, a boca abre devagar. */
    static float[] vaca() {
        float dur = 1.0f;
        float[] s = novo(dur);
        float ph = 0;
        for (int i = 0; i < s.length; i++) {
            float t = (float) i / RATE, x = t / dur;
            float f = 150 - 25 * x + 8 * (float) Math.sin(TAU * 3 * t);
            ph += TAU * f / RATE;
            int harm = 2 + (int) (6 * Math.min(1, x * 2));
            float env = (float) (Math.min(1, x * 6) * Math.min(1, (1 - x) * 5));
            s[i] = voz(ph, harm) * env * 0.75f;
        }
        return s;
    }
}
