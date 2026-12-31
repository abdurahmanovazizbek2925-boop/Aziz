package com.example.namangan;

import android.opengl.GLES20;
import android.opengl.GLSurfaceView;
import android.opengl.Matrix;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.FloatBuffer;
import java.util.Random;
import javax.microedition.khronos.egl.EGLConfig;
import javax.microedition.khronos.opengles.GL10;

import static com.example.namangan.Shakl.c;
import com.example.namangan.Shakl.Tor;

/** Shaharni 3D chizish. */
class Chizuvchi implements GLSurfaceView.Renderer {
    static final float[][] MRANG = {{.80f,.06f,.08f}, {.90f,.91f,.94f}, {.07f,.28f,.75f}, {.95f,.70f,.05f}, {.10f,.10f,.13f}, {.08f,.55f,.28f}};
    private static final float[][] KIYIM = {{.15f,.35f,.8f}, {.8f,.15f,.15f}, {.1f,.55f,.3f}, {.12f,.12f,.14f}, {.92f,.92f,.9f}, {.55f,.2f,.7f}};

    private final Oyin o;
    private int prog, aP, aN, aC, uMVP, uM, uTuman, uNur, uKoz, uChaq, uNam, uAks, uOsmon;
    private int prog2, bP, bU, bC, bM, bD;
    private int osm, oP, oOng, oTepaV, oOld, oUf, oTep, oQuyosh, oVaqt;
    private Tor shahar, gildirak, nur, charx, kabina, samolyot;
    private final Tor[] xonalar = new Tor[7];
    private final Tor[] korpus = new Tor[6];
    private final Tor[] tana = new Tor[6];
    private Tor oyoq, qol, bosh;
    private final float[] pv = new float[16], proj = new float[16], view = new float[16], model = new float[16], mvp = new float[16], gm = new float[16], birlik = new float[16];
    private final FloatBuffer ekran = buf(48), zarra = buf(9 * 36 * 300);
    private int zSoni;
    private long oldin;
    private float vaqt;

    Chizuvchi(Oyin o) { this.o = o; }

    private static FloatBuffer buf(int bayt) { return ByteBuffer.allocateDirect(bayt).order(ByteOrder.nativeOrder()).asFloatBuffer(); }

    // ---------- shahar ----------
    private void shaharYasa() {
        Tor t = new Tor();
        Dunyo d = o.d;
        t.tort(c(-420,-.1f,-420), c(-420,-.1f,420), c(420,-.1f,420), c(420,-.1f,-420), c(.42f,.55f,.30f), -.3f);
        for (float k : Dunyo.KOCHA) {
            tekis(t, k - 11, -175, k + 11, 175, -.02f, c(.62f,.60f,.57f), -.3f);
            tekis(t, -175, k - 11, 175, k + 11, -.015f, c(.62f,.60f,.57f), -.3f);
        }
        for (float k : Dunyo.KOCHA) {
            tekis(t, k - 7, -175, k + 7, 175, 0, c(.17f,.17f,.19f), -.5f);
            tekis(t, -175, k - 7, 175, k + 7, .005f, c(.17f,.17f,.19f), -.5f);
        }
        for (float k : Dunyo.KOCHA)
            for (float s = -170; s < 170; s += 8) {
                boolean chorraha = false;
                for (float q : Dunyo.KOCHA) if (Math.abs(s + 2 - q) < 10) chorraha = true;
                if (chorraha) continue;
                tekis(t, k - .2f, s, k + .2f, s + 4, .03f, c(.9f,.88f,.7f), 0);
                tekis(t, s, k - .2f, s + 4, k + .2f, .03f, c(.9f,.88f,.7f), 0);
            }
        Random r = new Random(3);
        float[][] devorRang = {c(.90f,.82f,.66f), c(.93f,.90f,.84f), c(.80f,.62f,.46f), c(.70f,.80f,.86f), c(.90f,.72f,.55f)};
        for (float[] u : d.uylar) {
            float x = u[0], z = u[1], e = u[2], b = u[3], h = u[4];
            float[] rang = devorRang[(int) u[6]];
            t.quti(x, 0, z, e, h, b, 1, rang, 0);
            if (u[5] == 0) {                                  // hovli uy: qiya tom, eshik, deraza
                t.quti(x, h, z, e + 1, 2.6f, b + 1, .25f, c(.62f,.20f,.15f), 0);
                t.quti(x, 0, z - b / 2, 2, 3, .3f, 1, c(.40f,.22f,.10f), 0);
                for (int s = -1; s <= 1; s += 2) t.quti(x + s * e * .3f, 1.4f, z - b / 2, 2, 1.8f, .2f, 1, c(1,.82f,.45f), .55f);
            } else {
                t.quti(x, h, z, e * .7f, 1, b * .7f, 1, c(.45f,.45f,.48f), 0);
                derazalar(t, x, z, e, h, b, r);
            }
        }
        for (float[] a : d.daraxt) {
            float x = a[0], z = a[1], s = a[2];
            t.quti(x, 0, z, .7f*s, 3*s, .7f*s, .8f, c(.38f,.25f,.14f), 0);
            float[] y = c(.16f + r.nextFloat()*.1f, .45f + r.nextFloat()*.15f, .18f);
            t.quti(x, 2.6f*s, z, 3.6f*s, 1.6f*s, 3.6f*s, 1.25f, y, 0);
            t.quti(x, 4.2f*s, z, 4.5f*s, 2.2f*s, 4.5f*s, .35f, y, 0);
        }
        uy(t, -120, -120);
        bozor(t, -40, 40);
        choyxona(t, 40, -40);
        madrasa(t, -40, -40);
        salon(t, 120, -120);
        universitet(t, -120, 40);
        hokimiyat(t, 40, 40);
        bog(t, -40, 120, r);
        vodiy(t, 120, 120);
        aeroport(t, 120, -40);
        for (int i = 0; i < 28; i++) {                          // uzoqdagi tog'lar
            double q = i * Math.PI * 2 / 28;
            float x = (float) Math.cos(q) * 380, z = (float) Math.sin(q) * 380, h = 35 + r.nextFloat() * 50;
            t.quti(x, 0, z, 120, h, 120, .03f, c(.40f,.47f,.62f), 0);
            t.quti(x, h * .7f, z, 37, h * .31f, 37, .09f, c(.95f,.96f,1), 0);
        }
        shahar = t.tayyor();
    }

    private static void tekis(Tor t, float x0, float z0, float x1, float z1, float y, float[] r, float yor) {
        t.tort(c(x0,y,z0), c(x0,y,z1), c(x1,y,z1), c(x1,y,z0), r, yor);
    }

    private static void derazalar(Tor t, float x, float z, float e, float h, float b, Random r) {
        for (float y = 1.5f; y < h - 2; y += 3) {
            for (float u = -e / 2 + 1; u < e / 2 - 1.5f; u += 3)
                for (int s = -1; s <= 1; s += 2) {
                    boolean y1 = r.nextInt(3) == 0;
                    t.quti(x + u + .7f, y, z + s * b / 2, 1.5f, 1.7f, .14f, 1, y1 ? c(1,.8f,.42f) : c(.16f,.24f,.36f), y1 ? .85f : -1);
                }
            for (float u = -b / 2 + 1; u < b / 2 - 1.5f; u += 3)
                for (int s = -1; s <= 1; s += 2) {
                    boolean y1 = r.nextInt(3) == 0;
                    t.quti(x + s * e / 2, y, z + u + .7f, .14f, 1.7f, 1.5f, 1, y1 ? c(1,.8f,.42f) : c(.16f,.24f,.36f), y1 ? .85f : -1);
                }
        }
    }

    /** ravoqli eshik */
    private static void eshik(Tor t, float x, float z, float eni, float h) {
        t.quti(x, 0, z, eni + 1, h + .6f, .3f, 1, c(.93f,.88f,.75f), 0);
        t.quti(x, 0, z - .2f, eni, h * .75f, .25f, 1, c(.36f,.20f,.09f), 0);
        t.quti(x, h * .75f, z - .2f, eni, h * .25f, .25f, .3f, c(.36f,.20f,.09f), 0);
    }

    private static void gumbaz(Tor t, float x, float y, float z, float d) {
        float[] k = c(.08f,.56f,.62f);
        t.quti(x, y, z, d, d * .35f, d, 1.02f, c(.93f,.88f,.75f), 0);
        t.quti(x, y + d * .35f, z, d * 1.05f, d * .35f, d * 1.05f, .85f, k, -1);
        t.quti(x, y + d * .7f, z, d * .89f, d * .25f, d * .89f, .55f, k, -1);
        t.quti(x, y + d * .95f, z, d * .49f, d * .18f, d * .49f, .15f, k, -1);
        t.quti(x, y + d * 1.1f, z, .25f, d * .25f, .25f, .3f, c(1,.8f,.2f), .5f);
    }

    private void uy(Tor t, float x, float z) {
        t.quti(x, 0, z, 16, 6, 14, 1, c(.96f,.90f,.76f), 0);
        t.quti(x, 6, z, 17.5f, 3.5f, 15.5f, .2f, c(.15f,.42f,.55f), 0);
        eshik(t, x, z - 7, 2.4f, 4);
        for (int s = -1; s <= 1; s += 2) t.quti(x + s * 5, 2, z - 7, 2.8f, 2.2f, .2f, 1, c(1,.85f,.5f), .6f);
    }

    private void bozor(Tor t, float x, float z) {
        t.quti(x, 0, z, 40, 7, 24, 1, c(.86f,.70f,.48f), 0);
        gumbaz(t, x, 7, z, 14);
        for (int s = -1; s <= 1; s += 2) gumbaz(t, x + s * 14, 7, z, 7);
        eshik(t, x, z - 12, 5, 6);
        float[][] meva = {c(.85f,.1f,.1f), c(.95f,.75f,.1f), c(.3f,.65f,.15f), c(.55f,.15f,.45f)};
        for (int i = 0; i < 8; i++) {                           // rastalar va soyabonlar
            float px = x - 26 + i * 7.4f;
            if (Math.abs(px - x) < 5) continue;
            t.quti(px, 0, z - 20, 5, 1.2f, 2.6f, 1, c(.5f,.32f,.16f), 0);
            for (int j = 0; j < 4; j++) t.quti(px - 1.6f + j * 1.1f, 1.2f, z - 20, .9f, .6f, 1.8f, .6f, meva[(i + j) % 4], 0);
            t.quti(px, 3.4f, z - 20, 6, .8f, 4, .4f, i % 2 == 0 ? c(.8f,.15f,.15f) : c(.1f,.45f,.75f), 0);
            t.quti(px - 2.4f, 0, z - 20, .15f, 3.4f, .15f, 1, c(.3f,.3f,.3f), 0);
        }
    }

    private void choyxona(Tor t, float x, float z) {
        t.quti(x, 0, z, 30, 5.5f, 24, 1, c(.90f,.78f,.58f), 0);
        t.quti(x, 5.5f, z, 34, 2.6f, 28, .6f, c(.12f,.45f,.32f), 0);
        eshik(t, x, z - 12, 3.4f, 4.4f);
        for (int s = -1; s <= 1; s += 2) {
            t.quti(x + s * 9, .6f, z - 17, 6, .5f, 4, 1, c(.45f,.27f,.12f), 0);     // so'ri
            t.quti(x + s * 9, 1.1f, z - 17, 5, .1f, 3, 1, c(.7f,.1f,.12f), 0);
            t.quti(x + s * 9, 1.2f, z - 17, 1, .5f, 1, .7f, c(.95f,.95f,.98f), -1);
        }
    }

    private void madrasa(Tor t, float x, float z) {
        float[] g = c(.82f,.62f,.40f);
        t.quti(x, 0, z, 30, 7, 24, 1, g, 0);
        t.quti(x, 0, z - 12, 12, 13, 2, 1, g, 0);
        t.quti(x, 12.6f, z - 12.2f, 13, 1, 2.4f, 1, c(.08f,.56f,.62f), -1);
        eshik(t, x, z - 13.2f, 5, 9);
        for (int s = -1; s <= 1; s += 2) {
            t.quti(x + s * 14.5f, 0, z - 11.5f, 3.4f, 14, 3.4f, .65f, g, 0);
            gumbaz(t, x + s * 14.5f, 14, z - 11.5f, 2.8f);
            for (int i = 0; i < 2; i++) t.quti(x + s * (8 + i * 4), 1, z - 12, 2.6f, 4, .25f, .7f, c(.35f,.22f,.14f), 0);
        }
        gumbaz(t, x, 7, z + 2, 12);
    }

    private void salon(Tor t, float x, float z) {
        t.quti(x, 0, z, 30, 7, 24, 1, c(.88f,.90f,.94f), 0);
        t.quti(x, 7, z, 31, 1.4f, 25, 1, c(.80f,.08f,.10f), 0);
        for (int i = -5; i <= 5; i++) if (i != 0) t.quti(x + i * 2.6f, .6f, z - 12, 2.3f, 5, .2f, 1, c(.30f,.55f,.75f), -1);
        eshik(t, x, z - 12.1f, 3, 4.6f);
    }

    private void universitet(Tor t, float x, float z) {
        t.quti(x, 0, z, 30, 13, 24, 1, c(.93f,.90f,.82f), 0);
        derazalar(t, x, z, 30, 13, 24, new Random(9));
        t.quti(x, 0, z - 14, 16, .6f, 4, 1, c(.7f,.7f,.7f), 0);
        for (int i = -3; i <= 3; i++) if (i != 0) t.quti(x + i * 2.4f, .6f, z - 14.5f, .9f, 9, .9f, .9f, c(.98f,.97f,.94f), 0);
        t.quti(x, 9.6f, z - 14, 17, 3, 4, .6f, c(.93f,.90f,.82f), 0);
        eshik(t, x, z - 12.1f, 3.4f, 5);
    }

    private void hokimiyat(Tor t, float x, float z) {
        t.quti(x, 0, z, 30, 11, 24, 1, c(.95f,.95f,.97f), 0);
        derazalar(t, x, z, 30, 11, 24, new Random(11));
        t.quti(x, 11, z, 14, 3, 12, .9f, c(.95f,.95f,.97f), 0);
        gumbaz(t, x, 14, z, 7);
        eshik(t, x, z - 12.1f, 3.4f, 5);
        t.quti(x + 18, 0, z - 17, .3f, 14, .3f, 1, c(.75f,.75f,.78f), -1);    // bayroq
        t.quti(x + 20, 12.8f, z - 17, 4, 1.1f, .1f, 1, c(.05f,.6f,.85f), .3f);
        t.quti(x + 20, 11.7f, z - 17, 4, 1.1f, .1f, 1, c(.97f,.97f,.97f), .3f);
        t.quti(x + 20, 10.6f, z - 17, 4, 1.1f, .1f, 1, c(.1f,.65f,.25f), .3f);
    }

    private void bog(Tor t, float x, float z, Random r) {
        tekis(t, x - 33, z - 33, x + 33, z + 33, -.01f, c(.30f,.58f,.24f), -.3f);
        tekis(t, x - 3, z - 33, x + 3, z + 33, .01f, c(.75f,.70f,.62f), -.3f);
        t.quti(x, 0, z, 12, .9f, 12, .95f, c(.85f,.83f,.80f), 0);
        t.quti(x, .9f, z, 10.5f, .1f, 10.5f, 1, c(.2f,.6f,.85f), -1);
        t.quti(x, 1, z, 1.2f, 3, 1.2f, .5f, c(.9f,.9f,.95f), -1);
        float[][] gul = {c(.95f,.15f,.25f), c(1,.8f,.1f), c(.95f,.4f,.75f), c(.6f,.25f,.9f), c(1,1,1)};
        for (int i = 0; i < 420; i++) {                        // gullar shahri
            float px = x - 30 + r.nextFloat() * 60, pz = z - 30 + r.nextFloat() * 60;
            if (Math.abs(px - x) < 8 || (Math.abs(px - x) < 8 && Math.abs(pz - z) < 8)) continue;
            t.quti(px, 0, pz, .12f, .5f, .12f, 1, c(.2f,.45f,.15f), 0);
            t.quti(px, .5f, pz, .55f, .3f, .55f, 1.4f, gul[((int) ((pz - z + 30) / 8)) % 5], .25f);
        }
        for (int i = -1; i <= 1; i += 2)
            for (int j = -2; j <= 2; j += 2) {
                t.quti(x + i * 27, 0, z + j * 12, .8f, 4, .8f, .8f, c(.4f,.26f,.15f), 0);
                t.quti(x + i * 27, 3.4f, z + j * 12, 6, 4, 6, .3f, c(.15f,.45f,.2f), 0);
            }
    }

    private void vodiy(Tor t, float x, float z) {
        tekis(t, x - 33, z - 33, x + 33, z + 33, -.01f, c(.70f,.62f,.75f), -.3f);
        for (int s = -1; s <= 1; s += 2) {                     // darvoza va minoralar
            t.quti(x + s * 9, 0, z - 30, 3, 11, 3, .85f, c(.55f,.2f,.7f), 0);
            t.quti(x + s * 9, 11, z - 30, 4, 4, 4, .1f, c(1,.75f,.15f), .3f);
            t.quti(x + s * 3.4f, 0, z + 6, 1, 17, 1, .8f, c(.85f,.85f,.9f), -1);    // charxpalak ustuni
        }
        t.quti(x, 9.5f, z - 30, 17, 2, 1.4f, 1, c(1,.3f,.45f), .5f);
        float[][] q = {c(.95f,.2f,.2f), c(.2f,.6f,.95f), c(1,.8f,.1f), c(.2f,.8f,.4f)};
        for (int i = 0; i < 5; i++) {
            float px = x - 24 + i * 12, pz = z + 24;
            t.quti(px, 0, pz, 7, 4, 6, 1, q[i % 4], 0);
            t.quti(px, 4, pz, 9, 3.5f, 8, .08f, c(.97f,.97f,.97f), 0);
        }
    }

    private void aeroport(Tor t, float x, float z) {
        tekis(t, x - 33, z - 33, x + 33, z + 33, -.01f, c(.45f,.46f,.48f), -.3f);
        t.quti(x, 0, z + 10, 40, 6, 8, 1, c(.85f,.88f,.92f), 0);
        for (int i = -8; i <= 8; i++) t.quti(x + i * 2.3f, 1.5f, z + 5.9f, 1.8f, 3, .2f, 1, c(.3f,.6f,.85f), -1);
        t.quti(x + 26, 0, z + 14, 3, 18, 3, .7f, c(.85f,.85f,.88f), 0);
        t.quti(x + 26, 18, z + 14, 5, 2.6f, 5, 1.2f, c(.2f,.5f,.7f), -1);
    }

    // ---------- ichki xonalar ----------
    private Tor xonaYasa(int i) {
        Tor t = new Tor();
        float[][] pol = {c(.55f,.35f,.18f), c(.62f,.55f,.45f), c(.50f,.28f,.14f), c(.72f,.55f,.36f), c(.82f,.84f,.88f), c(.45f,.40f,.36f), c(.72f,.70f,.68f)};
        float[][] dv = {c(.95f,.90f,.78f), c(.88f,.74f,.52f), c(.85f,.72f,.50f), c(.82f,.62f,.40f), c(.92f,.93f,.96f), c(.78f,.86f,.82f), c(.93f,.93f,.95f)};
        tekis(t, -12, -12, 12, 12, 0, pol[i], 0);
        for (float x = -12; x < 12; x += 3)
            for (float z = -12; z < 12; z += 3)
                if (((int) (x + z + 48) / 3) % 2 == 0) tekis(t, x, z, x + 3, z + 3, .01f, c(pol[i][0]*.85f, pol[i][1]*.85f, pol[i][2]*.85f), 0);
        t.quti(0, 0, 12.3f, 25, 7, .6f, 1, dv[i], 0);
        t.quti(-12.3f, 0, 0, .6f, 7, 25, 1, dv[i], 0);
        t.quti(12.3f, 0, 0, .6f, 7, 25, 1, dv[i], 0);
        t.quti(-7.5f, 0, -12.3f, 10, 7, .6f, 1, dv[i], 0);
        t.quti(7.5f, 0, -12.3f, 10, 7, .6f, 1, dv[i], 0);
        for (int s = -1; s <= 1; s += 2) t.quti(s * 6, 2.6f, 11.9f, 4, 2.6f, .1f, 1, c(.6f,.85f,1), .8f);
        for (Dunyo.Nuqta n : o.d.ichNuqta[i])                  // ish joylari gilamchasi
            tekis(t, n.x - 1.4f, n.z - 1.4f, n.x + 1.4f, n.z + 1.4f, .03f, n.amal == Dunyo.CHIQ ? c(.2f,.8f,.3f) : c(1,.8f,.15f), .6f);
        float[] yog = c(.45f,.27f,.12f);
        if (i == 0) {
            t.quti(-8, 0, 7, 5, 1, 7, 1, yog, 0); t.quti(-8, 1, 7, 4.6f, .5f, 6.6f, 1, c(.2f,.45f,.8f), 0);
            t.quti(-8, 1.5f, 9.4f, 3, .5f, 1.4f, .8f, c(.97f,.97f,.97f), 0);
            t.quti(10, 0, 8, 2.4f, 5, 5, 1, yog, 0); tekis(t, -5, -4, 5, 4, .02f, c(.65f,.08f,.12f), 0);
        } else if (i == 1) {
            float[][] m = {c(.85f,.1f,.1f), c(.95f,.75f,.1f), c(.3f,.65f,.15f), c(.95f,.45f,.05f)};
            for (int s = -1; s <= 1; s += 2) {
                t.quti(s * 8, 0, 7, 8, 1.4f, 3, 1, yog, 0);
                for (int j = 0; j < 7; j++)
                    for (int k = 0; k < 3; k++) t.quti(s * 8 - 3.2f + j * 1.05f, 1.4f, 6.2f + k * .8f, .7f, .6f, .7f, .5f, m[(j / 2) % 4], 0);
            }
        } else if (i == 2) {
            t.quti(-8, 0, 8, 5, 1.6f, 3, 1, c(.6f,.3f,.2f), 0); t.quti(-8, 1.6f, 8, 3, 1.2f, 3, 1.3f, c(.1f,.1f,.11f), -1);
            t.quti(-8, .2f, 6.4f, 2, .8f, .3f, .4f, c(1,.5f,.05f), 1);
            for (int s = 0; s <= 1; s++) { t.quti(3 + s * 6, 0, 9, 4.4f, .8f, 3.6f, 1, yog, 0); t.quti(3 + s * 6, .8f, 9, 1.4f, .3f, 1.4f, 1.3f, c(.95f,.9f,.6f), 0); }
        } else if (i == 3) {
            for (int s = -1; s <= 1; s += 2)
                for (int j = -1; j <= 1; j++) { t.quti(s * 9, 0, j * 6, 1, 5.5f, 1, .75f, yog, 0); t.quti(s * 9, 5.5f, j * 6, 2, .6f, 2, 1.3f, c(.08f,.56f,.62f), 0); }
            t.quti(0, 0, 9, 3, 1, 3, .9f, c(.2f,.6f,.85f), -1); tekis(t, -4, -6, 4, 7, .02f, c(.6f,.1f,.1f), 0);
        } else if (i == 4) {
            t.quti(-7, .2f, 7, 3, 1, 5, .9f, c(.95f,.7f,.05f), -1); t.quti(-7, 1.2f, 6.6f, 2.4f, .9f, 2.4f, .6f, c(.1f,.16f,.26f), -1);
            t.quti(7, 0, 8, 6, 1.3f, 2, 1, c(.8f,.1f,.1f), 0);
        } else if (i == 5) {
            t.quti(0, 1.6f, 11.8f, 10, 3, .2f, 1, c(.08f,.3f,.2f), 0);
            for (int a = -1; a <= 1; a += 2)
                for (int b = 0; b < 3; b++) { t.quti(a * 7, 0, -3 + b * 4, 4, 1.3f, 1.4f, 1, yog, 0); t.quti(a * 7, 0, -4.4f + b * 4, 1.2f, .9f, 1.2f, 1, c(.3f,.3f,.35f), 0); }
        } else {
            t.quti(0, 0, 8, 6, 1.5f, 2, 1, yog, 0); t.quti(0, 1.5f, 8, 1.6f, 1, .3f, 1, c(.1f,.1f,.12f), -1);
            t.quti(-10, 0, 8, 1.2f, 3, 1.2f, .7f, c(.15f,.5f,.2f), 0); t.quti(10, 0, 8, 1.2f, 3, 1.2f, .7f, c(.15f,.5f,.2f), 0);
        }
        return t.tayyor();
    }

    private void jismlarYasa() {
        for (int i = 0; i < 6; i++) {
            float[] r = MRANG[i];
            Tor t = new Tor();
            Shakl.kuzov(t, new float[][]{{-2.1f,.80f,.55f,1.05f}, {-1.8f,1.05f,.42f,1.18f}, {-.8f,1.08f,.40f,1.16f}, {.6f,1.06f,.40f,1.12f},
                    {1.5f,1.02f,.42f,.98f}, {2.0f,.85f,.46f,.82f}, {2.25f,.55f,.52f,.70f}}, r, -1);
            Shakl.kuzov(t, new float[][]{{-1.55f,.60f,1.02f,1.20f}, {-1.0f,.80f,1.02f,1.74f}, {-.2f,.82f,1.02f,1.82f}, {.4f,.76f,1.02f,1.62f}, {1.05f,.62f,1.0f,1.12f}},
                    c(.10f,.16f,.26f), -1);
            Shakl.kuzov(t, new float[][]{{-.95f,.55f,1.70f,1.80f}, {-.2f,.62f,1.76f,1.88f}, {.25f,.52f,1.66f,1.76f}}, r, -1);
            for (int s = -1; s <= 1; s += 2) {
                t.quti(s*.55f, .66f, 2.17f, .34f, .16f, .06f, 1, c(1,.97f,.7f), 1);
                t.quti(s*.5f, .78f, -2.12f, .42f, .16f, .06f, 1, c(1,.1f,.05f), .8f);
            }
            t.quti(0, .56f, -2.14f, .78f, .18f, .04f, 1, c(.93f,.94f,.96f), .7f);
            korpus[i] = t.tayyor();

            Tor b = new Tor();
            b.quti(0, 1.0f, 0, .85f, 1.0f, .48f, 1.08f, KIYIM[i], 0);
            tana[i] = b.tayyor();
        }
        Tor w = new Tor();
        float[] qora = c(.07f,.07f,.08f), disk = c(.75f,.77f,.8f);
        for (int i = 0; i < 12; i++) {
            double a = i * Math.PI / 6, b = (i + 1) * Math.PI / 6;
            float y1 = (float) Math.cos(a)*.52f, z1 = (float) Math.sin(a)*.52f, y2 = (float) Math.cos(b)*.52f, z2 = (float) Math.sin(b)*.52f;
            w.tort(c(-.25f,y1,z1), c(.25f,y1,z1), c(.25f,y2,z2), c(-.25f,y2,z2), qora, 0);
            for (int s = -1; s <= 1; s += 2) {
                w.uch(c(s*.26f,0,0), c(s*.26f,y1*.65f,z1*.65f), c(s*.26f,y2*.65f,z2*.65f), i % 4 == 0 ? qora : disk, 0);
                w.uch(c(s*.25f,0,0), c(s*.25f,y1,z1), c(s*.25f,y2,z2), qora, 0);
            }
        }
        gildirak = w.tayyor();
        Tor t = new Tor();                                   // oyoq va qo'l yelka/sondan osilgan
        t.quti(0, -1.0f, 0, .32f, 1.0f, .34f, 1, c(.13f,.15f,.22f), 0);
        t.quti(0, -1.0f, .08f, .34f, .18f, .5f, 1, c(.05f,.04f,.04f), 0);
        oyoq = t.tayyor();
        t = new Tor();
        t.quti(0, -.85f, 0, .22f, .85f, .26f, 1, c(.85f,.62f,.46f), 0);
        qol = t.tayyor();
        t = new Tor();
        t.quti(0, 2.02f, 0, .55f, .55f, .52f, .92f, c(.87f,.64f,.47f), 0);
        t.quti(0, 2.5f, 0, .62f, .26f, .60f, .75f, c(.07f,.07f,.09f), 0);      // do'ppi
        t.quti(0, 2.52f, 0, .635f, .07f, .615f, 1, c(.95f,.95f,.95f), .2f);
        for (int s = -1; s <= 1; s += 2) t.quti(s * .13f, 2.3f, .265f, .08f, .06f, .02f, 1, c(.08f,.05f,.03f), 0);
        bosh = t.tayyor();
        t = new Tor();                                       // maqsad nuri
        t.quti(0, 0, 0, 2.4f, 26, 2.4f, .3f, c(1,.85f,.1f), 1);
        nur = t.tayyor();
        t = new Tor();                                       // charxpalak g'ildiragi (o'qi z)
        kabina = new Tor();
        for (int i = 0; i < 24; i++) {
            double a = i * Math.PI / 12, b = (i + 1) * Math.PI / 12;
            float x1 = (float) Math.cos(a) * 14, y1 = (float) Math.sin(a) * 14, x2 = (float) Math.cos(b) * 14, y2 = (float) Math.sin(b) * 14;
            t.tort(c(x1,y1,0), c(x2,y2,0), c(x2*.95f,y2*.95f,0), c(x1*.95f,y1*.95f,0), c(.95f,.3f,.5f), .6f);
            if (i % 3 == 0) t.tort(c(-y1*.012f,x1*.012f,0), c(y1*.012f,-x1*.012f,0), c(x1+y1*.012f,y1-x1*.012f,0), c(x1-y1*.012f,y1+x1*.012f,0), c(.9f,.9f,.95f), -1);
        }
        charx = t.tayyor();
        kabina.quti(0, -1.6f, 0, 2.2f, 1.8f, 2.2f, .7f, c(.2f,.7f,.95f), .3f);
        kabina.tayyor();
        Tor s = new Tor();
        float[] oq = c(.94f,.95f,.98f);
        Shakl.kuzov(s, new float[][]{{-9,.3f,.6f,1.4f}, {-6,1.2f,-.2f,2.0f}, {5,1.5f,-.4f,2.4f}, {8,1.0f,0,1.9f}, {9.5f,.2f,.7f,1.1f}}, oq, -1);
        s.quti(0, .6f, .5f, 20, .25f, 3, 1, oq, -1);
        s.quti(0, 1.2f, -7.8f, 7, .2f, 1.6f, 1, oq, -1);
        s.quti(0, 1.5f, -8, .25f, 3.4f, 2, .6f, c(.05f,.55f,.8f), 0);
        samolyot = s.tayyor();
    }

    // ---------- kadr ----------
    @Override
    public void onSurfaceCreated(GL10 gl, EGLConfig cfg) {
        prog = Shakl.dastur(Shakl.VS, Shakl.FS);
        aP = GLES20.glGetAttribLocation(prog, "aP"); aN = GLES20.glGetAttribLocation(prog, "aN"); aC = GLES20.glGetAttribLocation(prog, "aC");
        uMVP = u(prog, "uMVP"); uM = u(prog, "uM"); uTuman = u(prog, "uTuman"); uNur = u(prog, "uNur"); uKoz = u(prog, "uKoz");
        uChaq = u(prog, "uChaq"); uNam = u(prog, "uNam"); uAks = u(prog, "uAks"); uOsmon = u(prog, "uOsmon");
        prog2 = Shakl.dastur(Shakl.VS2, Shakl.FS2);
        bP = GLES20.glGetAttribLocation(prog2, "aP"); bU = GLES20.glGetAttribLocation(prog2, "aU"); bC = GLES20.glGetAttribLocation(prog2, "aC");
        bM = u(prog2, "uM"); bD = u(prog2, "uD");
        osm = Shakl.dastur(Shakl.VSO, Shakl.FSO);
        oP = GLES20.glGetAttribLocation(osm, "aP");
        oOng = u(osm, "uOng"); oTepaV = u(osm, "uTepaV"); oOld = u(osm, "uOld"); oUf = u(osm, "uUfq"); oTep = u(osm, "uTepa");
        oQuyosh = u(osm, "uQuyosh"); oVaqt = u(osm, "uVaqt");
        ekran.clear();
        ekran.put(new float[]{-1,-1, 1,-1, 1,1, -1,-1, 1,1, -1,1});
        Matrix.setIdentityM(birlik, 0);
        shaharYasa();
        for (int i = 0; i < 7; i++) xonalar[i] = xonaYasa(i);
        jismlarYasa();
        oldin = System.nanoTime();
    }

    private static int u(int p, String n) { return GLES20.glGetUniformLocation(p, n); }

    @Override
    public void onSurfaceChanged(GL10 gl, int w, int h) {
        GLES20.glViewport(0, 0, w, h);
        Matrix.perspectiveM(proj, 0, 62, (float) w / h, 1f, 900);
    }

    private static void massiv(int... yoq) {
        for (int i = 0; i < 8; i++) GLES20.glDisableVertexAttribArray(i);
        for (int i : yoq) GLES20.glEnableVertexAttribArray(i);
    }

    @Override
    public void onDrawFrame(GL10 gl) {
        long t = System.nanoTime();
        float dt = Math.min(.05f, (t - oldin) / 1e9f);
        oldin = t;
        vaqt += dt;
        if (o.yurdi) o.yangila(dt);
        synchronized (o) { chiz3d(); }
    }

    private void chiz3d() {
        boolean ich = o.xona >= 0;
        float s = (float) Math.sin(o.kam), cs = (float) Math.cos(o.kam);
        float px = o.men.x, pz = o.men.z, kx, ky, kz, qx, qy, qz;
        float masofa = o.mingan != null ? 11 : ich ? 9 : 8;
        kx = px - s * masofa; kz = pz - cs * masofa; ky = o.mingan != null ? 5 : ich ? 6.5f : 4.6f;
        qx = px + s * 3; qy = 1.8f; qz = pz + cs * 3;
        if (ich) { kx = Math.max(-11.5f, Math.min(11.5f, kx)); kz = Math.max(-11.5f, Math.min(11.5f, kz)); }
        float charxB = vaqt * .32f;
        if (o.uchish > 0 && o.uchishTur == 0) {                 // charxpalakdan ko'rinish
            float a = (20 - o.uchish) / 20 * 6.283f - 1.5708f;
            kx = 120 + (float) Math.cos(a) * 14; ky = 17 + (float) Math.sin(a) * 14; kz = 124;
            qx = 30; qy = 3; qz = 20;
        }
        float sx = 0, sy = 0, sz = 0, sb = 0;
        if (o.uchish > 0 && o.uchishTur == 1) {                 // samolyot sayri
            float a = (30 - o.uchish) / 30 * 6.283f;
            float balan = 45 * (float) Math.min(1, Math.min(o.uchish, 30 - o.uchish) / 6.0) + 3;
            sx = (float) Math.cos(a) * 140; sz = (float) Math.sin(a) * 140; sy = balan; sb = -a;
            float fx = (float) Math.sin(sb), fz = (float) Math.cos(sb);
            kx = sx - fx * 26; ky = sy + 9; kz = sz - fz * 26; qx = sx + fx * 6; qy = sy - 3; qz = sz + fz * 6;
        }
        Matrix.setLookAtM(view, 0, kx, ky, kz, qx, qy, qz, 0, 1, 0);
        Matrix.multiplyMM(pv, 0, proj, 0, view, 0);
        boolean kech = o.kech;
        float[] past = kech ? c(.90f,.62f,.50f) : c(.75f,.87f,.98f), tepa = kech ? c(.20f,.22f,.44f) : c(.22f,.50f,.92f);
        GLES20.glClear(GLES20.GL_COLOR_BUFFER_BIT | GLES20.GL_DEPTH_BUFFER_BIT);

        // osmon
        GLES20.glDisable(GLES20.GL_DEPTH_TEST);
        GLES20.glUseProgram(osm);
        float ty = 1 / proj[5], tx = 1 / proj[0];
        GLES20.glUniform3f(oOng, view[0] * tx, view[4] * tx, view[8] * tx);
        GLES20.glUniform3f(oTepaV, view[1] * ty, view[5] * ty, view[9] * ty);
        GLES20.glUniform3f(oOld, -view[2], -view[6], -view[10]);
        GLES20.glUniform3f(oUf, past[0], past[1], past[2]);
        GLES20.glUniform3f(oTep, tepa[0], tepa[1], tepa[2]);
        GLES20.glUniform1f(oQuyosh, kech ? 1 : .4f);
        GLES20.glUniform1f(oVaqt, vaqt);
        massiv(oP);
        ekran.position(0);
        GLES20.glVertexAttribPointer(oP, 2, GLES20.GL_FLOAT, false, 8, ekran);
        GLES20.glDrawArrays(GLES20.GL_TRIANGLES, 0, 6);

        GLES20.glEnable(GLES20.GL_DEPTH_TEST);
        GLES20.glUseProgram(prog);
        GLES20.glUniform3f(uTuman, past[0], past[1], past[2]);
        GLES20.glUniform3f(uOsmon, tepa[0], tepa[1], tepa[2]);
        GLES20.glUniform1f(uNur, ich ? 1.05f : kech ? .85f : 1.05f);
        GLES20.glUniform1f(uNam, 0);
        GLES20.glUniform1f(uAks, 0);
        GLES20.glUniform1f(uChaq, 0);
        GLES20.glUniform3f(uKoz, kx, ky, kz);

        Matrix.setIdentityM(model, 0);
        chiz(ich ? xonalar[o.xona] : shahar, model);
        if (ich) {
            odam(px, pz, o.men.a, o.men.qadam, o.kiyim);
        } else {
            for (Oyin.Mashina m : o.mashinalar) if (Math.hypot(m.x - kx, m.z - kz) < 200) mashina(m);
            for (Oyin.Odam p : o.odamlar) if (Math.hypot(p.x - kx, p.z - kz) < 100) odam(p.x, p.z, p.a, p.qadam, p.rang);
            if (o.mingan == null && o.uchish <= 0) odam(px, pz, o.men.a, o.men.qadam, o.kiyim);
            joyla(120, 17, 126, 0);                             // charxpalak
            Matrix.rotateM(model, 0, charxB * 57.3f, 0, 0, 1);
            chiz(charx, model);
            for (int i = 0; i < 8; i++) {
                double a = charxB + i * Math.PI / 4;
                joyla(120 + (float) Math.cos(a) * 14, 17 + (float) Math.sin(a) * 14, 126, 0);
                chiz(kabina, model);
            }
            if (o.uchish > 0 && o.uchishTur == 1) joyla(sx, sy, sz, sb); else joyla(120, 1, -58, 1.5708f);
            chiz(samolyot, model);
            if (o.nishon != null) { joyla(o.nishon[0], 3 + (float) Math.sin(vaqt * 3), o.nishon[1], vaqt); chiz(nur, model); }
            belgilar();
        }
    }

    /** eshiklar ustidagi aylanuvchi belgilar */
    private void belgilar() {
        for (Dunyo.Nuqta n : o.d.tashqi) {
            joyla(n.x, 4.4f + (float) Math.sin(vaqt * 2) * .3f, n.z, vaqt * 2);
            Matrix.scaleM(model, 0, .35f, .045f, .35f);
            chiz(nur, model);
        }
    }

    private void joyla(float x, float y, float z, float burchak) {
        Matrix.setIdentityM(model, 0);
        Matrix.translateM(model, 0, x, y, z);
        Matrix.rotateM(model, 0, burchak * 57.2958f, 0, 1, 0);
    }

    private void mashina(Oyin.Mashina m) {
        joyla(m.x, 0, m.z, m.a);
        chiz(korpus[m.rang], model);
        float ayl = (vaqt * m.v * 110) % 360;
        for (int x = -1; x <= 1; x += 2)
            for (int z = -1; z <= 1; z += 2) {
                System.arraycopy(model, 0, gm, 0, 16);
                Matrix.translateM(gm, 0, x * 1.08f, .52f, z * 1.3f);
                Matrix.rotateM(gm, 0, ayl, 1, 0, 0);
                chiz(gildirak, gm);
            }
    }

    private void odam(float x, float z, float a, float qadam, int rang) {
        joyla(x, 0, z, a);
        chiz(tana[rang % 6], model);
        chiz(bosh, model);
        float ang = (float) Math.sin(qadam) * 35;
        for (int s = -1; s <= 1; s += 2) {
            System.arraycopy(model, 0, gm, 0, 16);
            Matrix.translateM(gm, 0, s * .22f, 1.02f, 0);
            Matrix.rotateM(gm, 0, ang * s, 1, 0, 0);
            chiz(oyoq, gm);
            System.arraycopy(model, 0, gm, 0, 16);
            Matrix.translateM(gm, 0, s * .58f, 1.95f, 0);
            Matrix.rotateM(gm, 0, -ang * s, 1, 0, 0);
            chiz(qol, gm);
        }
    }

    private void chiz(Tor t, float[] m) {
        Matrix.multiplyMM(mvp, 0, pv, 0, m, 0);
        GLES20.glUniformMatrix4fv(uMVP, 1, false, mvp, 0);
        GLES20.glUniformMatrix4fv(uM, 1, false, m, 0);
        massiv(aP, aN, aC);
        t.f.position(0);
        GLES20.glVertexAttribPointer(aP, 3, GLES20.GL_FLOAT, false, 40, t.f);
        t.f.position(3);
        GLES20.glVertexAttribPointer(aN, 3, GLES20.GL_FLOAT, false, 40, t.f);
        t.f.position(6);
        GLES20.glVertexAttribPointer(aC, 4, GLES20.GL_FLOAT, false, 40, t.f);
        GLES20.glDrawArrays(GLES20.GL_TRIANGLES, 0, t.soni);
    }
}
