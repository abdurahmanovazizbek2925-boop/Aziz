package com.example.namangan;

import static com.example.namangan.Shakl.c;
import com.example.namangan.Shakl.Tor;

/** Mashhur joylar: har biri alohida model. Mahalliy koordinata: old tomoni +z. */
class Obida {
    /** to'qnashuv uchun yarim eni va yarim chuqurligi */
    static final float[][] OLCHAM = {{7,6}, {15,11}, {11,7}, {15,8}, {12,8}, {17,7}, {15,8}, {2.5f,2.5f}, {9,9}, {14,9}};

    private static final float[] GISHT = {.80f,.56f,.32f}, OQ = {.93f,.92f,.88f}, FIROZA = {.03f,.55f,.64f}, KOK = {.07f,.22f,.55f},
            YOGOCH = {.36f,.18f,.08f}, YASHIL = {.12f,.38f,.18f}, TILLA = {.95f,.74f,.20f}, TOSH = {.62f,.60f,.58f};

    private static float[] v(float x, float y, float z) { return new float[]{x, y, z}; }

    private static void quti(Tor t, float x, float y, float z, float w, float h, float d, float[] r) { t.quti(x, y, z, w, h, d, 1, r, 0); }

    private static void gumbaz(Tor t, float x, float y, float z, float r, float[] rang) {
        Shakl.naycha(t, x, z, new float[][]{{y, r*.9f, r*.9f}, {y+r*.55f, r*.9f, r*.9f}}, c(.86f,.76f,.56f), 0, 18);
        Shakl.naycha(t, x, z, new float[][]{{y+r*.4f, r*.93f, r*.93f}, {y+r*.52f, r*.93f, r*.93f}}, KOK, -1, 18);
        Shakl.naycha(t, x, z, new float[][]{{y+r*.55f, r*.95f, r*.95f}, {y+r, r*1.03f, r*1.03f}, {y+r*1.45f, r*.86f, r*.86f}, {y+r*1.8f, r*.5f, r*.5f}, {y+r*2.05f, r*.12f, r*.12f}}, rang, -1, 18);
        quti(t, x, y + r * 2.0f, z, .12f, r * .45f, .12f, TILLA);
        t.quti(x, y + r * 2.45f, z, .34f, .34f, .34f, .3f, TILLA, -1);
    }

    private static void minora(Tor t, float x, float z, float h) {
        Shakl.naycha(t, x, z, new float[][]{{0, 1.4f, 1.4f}, {h, 1.0f, 1.0f}}, GISHT, 0, 16);
        for (float y = 2; y < h - 1; y += 2.4f) Shakl.naycha(t, x, z, new float[][]{{y, 1.42f - y/h*.4f, 1.42f - y/h*.4f}, {y+.35f, 1.41f - y/h*.4f, 1.41f - y/h*.4f}}, FIROZA, -1, 16);
        Shakl.naycha(t, x, z, new float[][]{{h, 1.0f, 1.0f}, {h+.5f, 1.5f, 1.5f}, {h+.8f, 1.5f, 1.5f}}, OQ, 0, 16);
        Shakl.naycha(t, x, z, new float[][]{{h+.8f, .8f, .8f}, {h+2.4f, .8f, .8f}}, c(1,.80f,.45f), .6f, 8);
        gumbaz(t, x, h + 2.1f, z, 1.1f, FIROZA);
    }

    /** uchli ravoqli peshtoq; z - old yuzasi */
    private static void ravoq(Tor t, float x, float z, float w, float h, float[] devor, float[] ichi) {
        float a = w * .30f, b = h * .55f, tepa = h * .84f;
        for (int s = -1; s <= 1; s += 2) quti(t, x + s * (a + w / 2) / 2, 0, z - .6f, w / 2 - a, h, 1.2f, devor);
        quti(t, x, tepa, z - .6f, a * 2, h - tepa, 1.2f, devor);
        int n = 8;
        for (int i = 0; i < n; i++) {
            float q0 = (float) i / n, q1 = (float) (i + 1) / n;
            float y0 = b + (tepa - b) * (float) Math.sin(q0 * 1.5708f), y1 = b + (tepa - b) * (float) Math.sin(q1 * 1.5708f);
            float x0 = a * (1 - q0), x1 = a * (1 - q1);
            for (int s = -1; s <= 1; s += 2) {
                t.tort(v(x + s * a, y0, z), v(x + s * x0, y0, z), v(x + s * x1, y1, z), v(x + s * a, y1, z), devor, 0);
                t.tort(v(x + s * x0, y0, z + .02f), v(x + s * x0 * .9f, y0 - .12f, z + .02f), v(x + s * x1 * .9f, y1 - .12f, z + .02f), v(x + s * x1, y1, z + .02f), OQ, 0);
            }
        }
        t.tort(v(x - a, 0, z - 1.0f), v(x + a, 0, z - 1.0f), v(x + a, tepa, z - 1.0f), v(x - a, tepa, z - 1.0f), ichi, 0);
        quti(t, x, 0, z - .92f, a * 1.1f, b * .8f, .1f, YOGOCH);
        t.quti(x, b + .3f, z - .9f, a * .9f, (tepa - b) * .35f, .08f, .5f, c(1,.78f,.40f), .7f);
        quti(t, x, h, z - .6f, w + .5f, .4f, 1.6f, KOK);
        for (int i = 0; i < 11; i++) t.quti(x - w / 2 + i * w / 10, h + .4f, z - .6f, w / 22, .6f, .8f, .1f, FIROZA, -1);
        for (int s = -1; s <= 1; s += 2)
            for (float y = 1.2f; y < h - 1.4f; y += 1.5f) {
                float mx = x + s * (w / 2 - .55f);
                quti(t, mx, y, z + .03f, .75f, 1.1f, .06f, KOK);
                t.tort(v(mx, y + .2f, z + .08f), v(mx + .26f, y + .55f, z + .08f), v(mx, y + .9f, z + .08f), v(mx - .26f, y + .55f, z + .08f), FIROZA, -1);
            }
        quti(t, x, tepa + (h - tepa) * .28f, z + .03f, w * .62f, (h - tepa) * .45f, .06f, KOK);
    }

    private static void ustunlar(Tor t, float w, float z, float h, int soni) {
        for (int i = 0; i < soni; i++) {
            float x = -w / 2 + i * w / (soni - 1);
            Shakl.naycha(t, x, z, new float[][]{{.6f, .55f, .55f}, {1f, .42f, .42f}, {h - .5f, .36f, .36f}, {h, .55f, .55f}}, OQ, 0, 12);
        }
        quti(t, 0, h, z - .5f, w + 2, .9f, 2, OQ);
        for (int i = 0; i < 4; i++) quti(t, 0, i * .15f, z + 1.6f - i * .45f, w + 3 - i * .4f, .15f, .5f, TOSH);
        quti(t, 0, 0, z - .5f, w + 2, .6f, 2.4f, TOSH);
    }

    private static void bayroq(Tor t, float x, float y, float z) {
        quti(t, x, y, z, .14f, 5, .14f, c(.8f,.8f,.82f));
        float[][] r = {c(.04f,.62f,.86f), c(.80f,.10f,.10f), c(.97f,.97f,.97f), c(.80f,.10f,.10f), c(.10f,.66f,.26f)};
        float[] b = {.6f, .07f, .55f, .07f, .6f};
        float q = y + 5;
        for (int i = 0; i < 5; i++) { q -= b[i]; quti(t, x + 1.6f, q, z, 3, b[i], .06f, r[i]); }
    }

    private static void gul(Tor t, float x, float z, float r) {
        Shakl.naycha(t, x, z, new float[][]{{0, r, r}, {.35f, r, r}, {.36f, r * .9f, r * .9f}}, TOSH, 0, 14);
        float[][] rang = {c(.90f,.10f,.25f), c(.98f,.82f,.15f), c(.95f,.95f,.95f)};
        for (int i = 0; i < 18; i++) {
            double a = i * 2.4;
            float q = r * .85f * (float) Math.sqrt((i + .5) / 18);
            t.quti(x + (float) Math.cos(a) * q, .36f, z + (float) Math.sin(a) * q, .3f, .3f, .3f, .4f, rang[i % 3], 0);
        }
    }

    static Tor yasa(int i) {
        Tor t = new Tor();
        if (i == 0) {                                          // uyingiz: hovli, darvoza, ayvon
            quti(t, 0, 0, -3.5f, 14, 4.2f, 4, OQ);
            t.quti(0, 4.2f, -3.5f, 15, 2, 5, .35f, c(.55f,.16f,.12f), 0);
            for (int s = -2; s <= 2; s++) if (s != 0) { quti(t, s * 2.6f, 1.1f, -1.46f, 1.4f, 1.7f, .08f, KOK); quti(t, s * 2.6f, 1.2f, -1.42f, .08f, 1.5f, .06f, OQ); }
            quti(t, 0, 0, -1.45f, 1.5f, 2.7f, .12f, YOGOCH);
            for (int s = -1; s <= 1; s += 2) quti(t, s * 5, 0, 5.6f, 4, 2.6f, .4f, c(.86f,.74f,.52f));
            for (int s = -1; s <= 1; s += 2) quti(t, s * 2.8f, 0, 5.6f, .5f, 3.6f, .7f, OQ);
            quti(t, 0, 3.2f, 5.6f, 6.6f, .45f, 1.2f, c(.55f,.16f,.12f));
            quti(t, 1.35f, 0, 5.6f, 2.4f, 3.1f, .15f, KOK);
            quti(t, -1.9f, 0, 4.4f, .15f, 3.1f, 2.4f, KOK);          // ochiq tavaqa
            t.tort(v(1.35f, 1.5f, 5.7f), v(1.75f, 2.0f, 5.7f), v(1.35f, 2.5f, 5.7f), v(.95f, 2.0f, 5.7f), TILLA, -1);
        } else if (i == 1) {                                   // Chorsu bozori
            Shakl.naycha(t, 0, -3, new float[][]{{0, 8, 8}, {4, 8, 8}}, OQ, 0, 16);
            Shakl.naycha(t, 0, -3, new float[][]{{4, 8.6f, 8.6f}, {4.8f, 8.6f, 8.6f}}, KOK, -1, 16);
            Shakl.naycha(t, 0, -3, new float[][]{{4.8f, 8.3f, 8.3f}, {7.4f, 7.4f, 7.4f}, {9.4f, 5.4f, 5.4f}, {10.8f, 2.8f, 2.8f}, {11.4f, .4f, .4f}}, FIROZA, -1, 16);
            for (int k = 0; k < 16; k++) {
                double a = k * Math.PI / 8;
                quti(t, (float) Math.cos(a) * 8.05f, 0, -3 + (float) Math.sin(a) * 8.05f, 1.1f, 3, 1.1f, KOK);
            }
            float[][] mato = {c(.85f,.12f,.12f), c(.10f,.45f,.75f), c(.95f,.70f,.10f), c(.15f,.55f,.25f)};
            float[][] meva = {c(.85f,.08f,.08f), c(.95f,.55f,.05f), c(.40f,.70f,.12f), c(.95f,.82f,.15f)};
            for (int k = 0; k < 8; k++) {
                float x = -13 + k * 3.7f, z = k == 3 || k == 4 ? 10 : 7.5f;
                quti(t, x, 0, z, 2.6f, 1, 1.4f, YOGOCH);
                for (int j = 0; j < 10; j++) t.quti(x - 1 + (j % 5) * .5f, 1, z - .3f + (j / 5) * .55f, .42f, .36f, .42f, .4f, meva[(k + j / 5) % 4], 0);
                for (int s = -1; s <= 1; s += 2) quti(t, x + s * 1.35f, 0, z, .1f, 2.6f, .1f, TOSH);
                t.tort(v(x - 1.6f, 2.5f, z + 1.2f), v(x + 1.6f, 2.5f, z + 1.2f), v(x + 1.6f, 3.1f, z - .9f), v(x - 1.6f, 3.1f, z - .9f), mato[k % 4], 0);
            }
        } else if (i == 2) {                                   // choyxona: ayvon, so'ri
            quti(t, 0, 0, -4.5f, 22, 5, 5, c(.88f,.74f,.52f));
            for (int k = -3; k <= 3; k++) quti(t, k * 3f, 1.2f, -1.96f, 1.6f, 2.2f, .08f, KOK);
            for (int k = -4; k <= 4; k++) Shakl.naycha(t, k * 2.6f, 2.4f, new float[][]{{0, .35f, .35f}, {.6f, .18f, .18f}, {3.6f, .14f, .14f}, {4.1f, .45f, .45f}}, YOGOCH, 0, 8);
            quti(t, 0, 4.1f, .1f, 23, .35f, 5.4f, YOGOCH);
            t.quti(0, 4.45f, -2, 24, 2, 10, .6f, c(.15f,.40f,.28f), 0);
            for (int k = -1; k <= 1; k++) {
                quti(t, k * 6.5f, 0, 5, 3.6f, .8f, 2.8f, YOGOCH);
                quti(t, k * 6.5f, .8f, 5, 3.4f, .12f, 2.6f, c(.65f,.08f,.15f));
                quti(t, k * 6.5f, .92f, 5, 1.2f, .25f, 1, c(.9f,.86f,.7f));
                Shakl.naycha(t, k * 6.5f, 5, new float[][]{{1.17f, .2f, .2f}, {1.4f, .3f, .3f}, {1.62f, .08f, .08f}}, KOK, -1, 10);
            }
        } else if (i == 3) {                                   // Mulla Qirg'iz madrasasi
            quti(t, 0, 0, -4, 26, 6.5f, 8, GISHT);
            ravoq(t, 0, 2.5f, 10, 13, GISHT, c(.30f,.20f,.14f));
            for (int s = -1; s <= 1; s += 2) {
                for (int k = 0; k < 2; k++) ravoq(t, s * (7 + k * 4.2f), .6f, 4.1f, 6.2f, GISHT, c(.34f,.24f,.16f));
                minora(t, s * 14.5f, .5f, 13);
                gumbaz(t, s * 7.5f, 6.5f, -4.5f, 2.8f, FIROZA);
            }
        } else if (i == 4) {                                   // avtosalon: shisha vitrina
            quti(t, 0, 0, -3, 22, .3f, 11, TOSH);
            quti(t, 0, 0, -8, 22, 6, .5f, OQ);
            for (int k = 0; k <= 6; k++) quti(t, -11 + k * 3.66f, 0, 2.4f, .16f, 5, .16f, c(.2f,.22f,.25f));
            quti(t, 0, 5, -3, 23.5f, 1.3f, 12.5f, c(.75f,.06f,.08f));
            t.quti(0, 5.3f, 3.35f, 12, .7f, .08f, 1, OQ, .8f);
            for (int k = -1; k <= 1; k++) quti(t, k * 7, .3f, -2.5f, 4.6f, .35f, 4.6f, c(.15f,.16f,.2f));
        } else if (i == 5) {                                   // universitet
            quti(t, 0, 0, -3.5f, 34, 10, 6, c(.86f,.72f,.50f));
            for (int q = 0; q < 3; q++)
                for (int k = -8; k <= 8; k++) if (Math.abs(k) > 3) quti(t, k * 2f, 1.2f + q * 3, -.46f, 1.1f, 1.9f, .1f, KOK);
            ustunlar(t, 13, 2.5f, 8.4f, 6);
            t.uch(v(-8, 9.3f, 2.6f), v(8, 9.3f, 2.6f), v(0, 12.8f, 2.6f), OQ, 0);
            quti(t, 0, 0, -.4f, 2.6f, 3.8f, .15f, YOGOCH);
            bayroq(t, 0, 12.4f, 1);
        } else if (i == 6) {                                   // hokimiyat va favvorali stela
            quti(t, 0, 0, -5, 28, 11, 6, OQ);
            for (int q = 0; q < 3; q++)
                for (int k = -9; k <= 9; k++) quti(t, k * 1.4f, 1.4f + q * 3.1f, -1.96f, .8f, 2, .1f, KOK);
            ustunlar(t, 24, .2f, 10, 10);
            gumbaz(t, 0, 11, -5, 3.2f, FIROZA);
            bayroq(t, 8, 11, -4);
            Shakl.naycha(t, 0, 6, new float[][]{{0, 3.6f, 3.6f}, {.6f, 3.6f, 3.6f}, {.62f, 3.2f, 3.2f}}, TOSH, 0, 18);
            Shakl.naycha(t, 0, 6, new float[][]{{.63f, 3.2f, 3.2f}, {.64f, .1f, .1f}}, c(.15f,.55f,.8f), -.8f, 18);
            for (int s = 0; s < 4; s++) {
                float x = s < 2 ? (s == 0 ? -1 : 1) : 0, z = s < 2 ? 0 : (s == 2 ? -1 : 1);
                t.tort(v(x*2.6f - z*.25f, .6f, 6 + z*2.6f + x*.25f), v(x*2.6f + z*.25f, .6f, 6 + z*2.6f - x*.25f), v(x*.4f + z*.15f, 15, 6 + z*.4f - x*.15f), v(x*.4f - z*.15f, 15, 6 + z*.4f + x*.15f), c(.2f,.75f,.95f), .6f);
            }
            for (float y = 4; y < 15; y += 3.6f) Shakl.naycha(t, 0, 6, new float[][]{{y, 2.2f - y * .1f, 2.2f - y * .1f}, {y + .4f, 2.2f - y * .1f, 2.2f - y * .1f}}, TILLA, .4f, 12);
            gumbaz(t, 0, 14.4f, 6, 1.1f, FIROZA);
        } else if (i == 7) {                                   // Bobur bog'i: Bobur haykali va gulzorlar
            quti(t, 0, 0, 0, 5, .5f, 5, TOSH);
            quti(t, 0, .5f, 0, 2.6f, 2.6f, 2.6f, c(.45f,.18f,.16f));
            float[] bronza = c(.35f,.28f,.16f);
            Shakl.naycha(t, 0, 0, new float[][]{{3.1f, 1.0f, .75f}, {4.4f, .62f, .46f}, {5.4f, .72f, .45f}, {5.9f, .25f, .22f}}, bronza, -1, 14);
            Shakl.naycha(t, 0, 0, new float[][]{{5.9f, .18f, .18f}, {6.1f, .3f, .3f}, {6.45f, .28f, .28f}}, bronza, -1, 12);
            Shakl.naycha(t, 0, 0, new float[][]{{6.35f, .36f, .36f}, {6.65f, .4f, .4f}, {6.95f, .15f, .15f}}, OQ, 0, 12);   // salla
            quti(t, .75f, 4.2f, .35f, .18f, 1.3f, .18f, bronza);
            for (int k = 0; k < 8; k++) {
                double a = k * Math.PI / 4;
                gul(t, (float) Math.cos(a) * 8, (float) Math.sin(a) * 8, 1.4f);
            }
            for (int s = -1; s <= 1; s += 2) quti(t, s * 5, 0, 13, 1.2f, 6, 1.2f, OQ);
            quti(t, 0, 6, 13, 12.4f, 1.4f, 1.4f, YASHIL);
            t.quti(0, 6.4f, 13.75f, 8, .5f, .06f, 1, TILLA, .6f);
        } else if (i == 8) {                                   // Xo'ja Amin maqbarasi
            quti(t, 0, 0, -1.5f, 15, 8, 13, GISHT);
            ravoq(t, 0, 6.4f, 9, 11, GISHT, c(.28f,.18f,.12f));
            Shakl.naycha(t, 0, -2, new float[][]{{8, 5.6f, 5.6f}, {9.2f, 5.6f, 5.6f}}, KOK, -1, 8);
            gumbaz(t, 0, 9, -2, 5, FIROZA);
            for (int s = -1; s <= 1; s += 2)
                for (int q = -1; q <= 1; q += 2) { Shakl.naycha(t, s * 7.5f, -1.5f + q * 6.5f, new float[][]{{0, .7f, .7f}, {9.5f, .55f, .55f}}, GISHT, 0, 10); gumbaz(t, s * 7.5f, 8.9f, -1.5f + q * 6.5f, .75f, FIROZA); }
        } else {                                               // Navoiy teatri
            quti(t, 0, 0, -4, 28, 10, 9, c(.90f,.72f,.55f));
            quti(t, 0, 10, -5, 14, 3, 6, c(.86f,.66f,.50f));
            ustunlar(t, 20, 2.5f, 8.6f, 8);
            t.uch(v(-11.5f, 9.5f, 2.6f), v(11.5f, 9.5f, 2.6f), v(0, 13.5f, 2.6f), OQ, 0);
            t.uch(v(-7, 10, 2.65f), v(7, 10, 2.65f), v(0, 12.6f, 2.65f), c(.55f,.12f,.14f), 0);
            for (int k = -2; k <= 2; k++) { quti(t, k * 3.4f, .6f, .6f, 2, 4, .15f, YOGOCH); t.quti(k * 3.4f, 4.8f, .62f, 2, 1.2f, .12f, .4f, c(1,.80f,.45f), .6f); }
            for (int s = -1; s <= 1; s += 2) gul(t, s * 13, 7, 2);
        }
        return t.tayyor();
    }
}
