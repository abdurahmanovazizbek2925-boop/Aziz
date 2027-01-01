package com.example.namangan;

import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.opengl.GLES20;
import android.opengl.GLSurfaceView;
import android.opengl.GLUtils;
import android.opengl.Matrix;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.FloatBuffer;
import java.util.ArrayList;
import java.util.Random;
import javax.microedition.khronos.egl.EGLConfig;
import javax.microedition.khronos.opengles.GL10;

import static com.example.namangan.Shakl.c;
import com.example.namangan.Shakl.Tor;

/** Shaharni 3D chizish: aks, neon, yomg'ir, nur, kino filtri. */
class Chizuvchi implements GLSurfaceView.Renderer {
    private static final float KATAK = 80;
    private static final float[][] KIYIM = {{.15f,.35f,.8f}, {.8f,.15f,.15f}, {.1f,.55f,.3f}, {.12f,.12f,.14f}, {.92f,.92f,.9f}, {.55f,.2f,.7f}};
    private static final int[][] Q = {{-1,-1},{1,-1},{1,1},{-1,-1},{1,1},{-1,1}};

    /** bitta mahalla geometriyasi */
    private static class Bolak {
        float x, z;
        Tor uy = new Tor(), yon = new Tor(), asfalt = new Tor(), chiziq = new Tor(), narsa = new Tor(), suv = new Tor();
        final ArrayList<float[]> daraxtlar = new ArrayList<>();   // {x,z,o'lcham}
        Tor boyBarg;
        volatile Tor tayyorBarg;
        final ArrayList<Dunyo.Bino> binolar = new ArrayList<>();
        Tor boy;                                  // yaqin kelganda quriladigan batafsil binolar
        volatile Tor tayyorBoy;
        volatile boolean quryapti;
        int kerak;
    }
    private static class Yozuv { float x, z; int rasm; float eni; }

    private final Oyin o;
    private final ArrayList<Bolak> bolaklar = new ArrayList<>();
    private final ArrayList<Yozuv> yozuvlar = new ArrayList<>();
    private final ArrayList<float[]> chiroqlar = new ArrayList<>();
    private int prog, aP, aN, aC, uMVP, uM, uTuman, uKoz, uChaq, uNam, uAks, uOsmon, uQ, uQR, uMuhit, uBarg, uKech, uQor, uIch;
    private int prog2, bP, bU, bC, bM, bD;
    private int neon, nP, nU, nM, nT, nK;
    private int osm, oP, oOng, oTepaV, oOld, oUf, oTep, oQuyosh, oVaqt, oQ, oKech, oBulut;
    private int kino, kP, kT, kTez, kPx;
    private Tor zamin, gildirak, nur, charx, kabina, archa, qorTop;
    private final Odamlar.Tur[] turlar = new Odamlar.Tur[Odamlar.TUR];
    private Uy uyUsta;
    private final Tor[] obida = new Tor[Dunyo.JOY.length];
    private java.util.concurrent.ExecutorService usta;
    private final Random daraxtR = new Random(11);
    private int kadrSoni;
    private final Tor[] xonalar = new Tor[7];
    private final Tor[][] korpus = new Tor[8][6];
    private final float[] pv = new float[16], proj = new float[16], view = new float[16], model = new float[16], mvp = new float[16], gm = new float[16], birlik = new float[16];
    private final FloatBuffer ekran = buf(48), zarra = buf(9 * 4 * 12000), belgi = buf(5 * 4 * 6);
    private final float[][] yogin = new float[900][3];
    private final Random tasodif = new Random(4);
    private int zSoni, eni, boyi, feni, fboyi, fbo, rasm;
    private long oldin;
    private float vaqt;

    Chizuvchi(Oyin o) { this.o = o; }

    private static FloatBuffer buf(int bayt) { return ByteBuffer.allocateDirect(bayt).order(ByteOrder.nativeOrder()).asFloatBuffer(); }

    private static float[] p3(float x, float y, float z) { return new float[]{x, y, z}; }

    // ---------- shahar ----------
    private void shaharYasa() {
        Dunyo d = o.d;
        java.util.HashMap<Long, Bolak> m = new java.util.HashMap<>();
        for (Dunyo.Bino b : d.binolar) { Bolak q = bolak(m, b.cx, b.cz); q.binolar.add(b); bino(q.uy, b); }
        for (Dunyo.Yol y : d.yollar)
            for (int i = 0; i + 3 < y.p.length; i += 2) {
                float x0 = y.p[i], z0 = y.p[i + 1], x1 = y.p[i + 2], z1 = y.p[i + 3];
                Bolak b = bolak(m, (x0 + x1) / 2, (z0 + z1) / 2);
                if (y.k == 3) {
                    kesma(b.suv, x0, z0, x1, z1, 3, 0, c(.08f,.26f,.38f), -.8f);
                    anhorQirgogi(b.narsa, x0, z0, x1, z1);
                    continue;
                }
                float en = y.k == 0 ? 14 : y.k == 1 ? 7 : 2.4f;
                if (y.k == 2) { kesma(b.yon, x0, z0, x1, z1, en, 0, c(.55f,.50f,.45f), -.3f); continue; }
                kesma(b.yon, x0, z0, x1, z1, en + 5, 0, c(.48f,.47f,.46f), -.3f);
                kesma(b.asfalt, x0, z0, x1, z1, en, 0, c(.24f,.24f,.28f), -.5f);
                float u = (float) Math.hypot(x1 - x0, z1 - z0), dx = (x1 - x0) / u, dz = (z1 - z0) / u;
                if (y.k == 0)
                    for (float s = 2; s + 3 < u; s += 8) kesma(b.chiziq, x0 + dx * s, z0 + dz * s, x0 + dx * (s + 3), z0 + dz * (s + 3), .28f, 0, c(.85f,.84f,.72f), 0);
                for (float s = 8; s < u; s += y.k == 0 ? 30 : 55) {   // ko'cha chiroqlari
                    float x = x0 + dx * s - dz * (en / 2 + 1.6f), z = z0 + dz * s + dx * (en / 2 + 1.6f);
                    b.narsa.quti(x, 0, z, .18f, 6.5f, .18f, .7f, c(.25f,.27f,.30f), -1);
                    b.narsa.quti(x, 6.5f, z, .7f, .22f, .7f, .7f, c(1,.84f,.52f), 1);
                    chiroqlar.add(new float[]{x, 6.5f, z});
                }
                for (float s = 5; s < u; s += y.k == 0 ? 17 : 23)              // yo'l bo'yi daraxtlari
                    for (int taraf = -1; taraf <= 1; taraf += 2) {
                        if (y.k == 1 && daraxtR.nextInt(3) != 0) continue;
                        float[] q = {x0 + dx * s - dz * taraf * (en / 2 + 3.4f), z0 + dz * s + dx * taraf * (en / 2 + 3.4f)};
                        if (d.devorToqnash(new float[]{q[0], q[1]}, 2.2f)) continue;
                        bolak(m, q[0], q[1]).daraxtlar.add(new float[]{q[0], q[1], .75f + daraxtR.nextFloat() * .35f});
                    }
            }
        for (Dunyo.Yer y : d.yerlar) {
            Bolak b = bolak(m, y.p[0], y.p[1]);
            float[] rang = y.tur == 1 ? c(.12f,.30f,.42f) : c(.20f,.42f,.18f);
            for (int i = 0; i < y.tri.length; i += 3) {
                int a = y.tri[i], e = y.tri[i + 1], f = y.tri[i + 2];
                b.yon.uch(p3(y.p[a*2], 0, y.p[a*2+1]), p3(y.p[e*2], 0, y.p[e*2+1]), p3(y.p[f*2], 0, y.p[f*2+1]), rang, -.3f);
            }
            if (y.tur == 0) daraxtlar(y);
        }
        for (Bolak b : m.values()) { b.uy.tayyor(); b.yon.tayyor(); b.asfalt.tayyor(); b.chiziq.tayyor(); b.narsa.tayyor(); yukla(b.uy); yukla(b.yon); yukla(b.asfalt); yukla(b.chiziq); yukla(b.narsa); b.suv.tayyor(); yukla(b.suv); }
        for (int i = 0; i < obida.length; i++) obida[i] = Obida.yasa(i);
        Tor z = new Tor();
        z.tort(p3(-1900, -.1f, -1900), p3(-1900, -.1f, 1900), p3(1900, -.1f, 1900), p3(1900, -.1f, -1900), c(.30f,.29f,.25f), -.3f);
        zamin = z.tayyor();
    }

    private Bolak bolak(java.util.HashMap<Long, Bolak> m, float x, float z) {
        int i = (int) Math.floor(x / KATAK), j = (int) Math.floor(z / KATAK);
        Long k = Dunyo.katak(i, j);
        Bolak b = m.get(k);
        if (b == null) {
            b = new Bolak();
            b.x = (i + .5f) * KATAK;
            b.z = (j + .5f) * KATAK;
            m.put(k, b);
            bolaklar.add(b);
        }
        return b;
    }

    private Bolak yaqinBolak(float x, float z) {
        Bolak eng = bolaklar.get(0);
        float m = 1e12f;
        for (Bolak b : bolaklar) {
            float d = (b.x - x) * (b.x - x) + (b.z - z) * (b.z - z);
            if (d < m) { m = d; eng = b; }
        }
        return eng;
    }

    private static void kesma(Tor t, float x0, float z0, float x1, float z1, float en, float y, float[] r, float yor) {
        float u = (float) Math.hypot(x1 - x0, z1 - z0);
        if (u < .1f) return;
        float dx = (x1 - x0) / u, dz = (z1 - z0) / u, nx = -dz * en / 2, nz = dx * en / 2;
        if (en > 2) { x0 -= dx * en * .25f; z0 -= dz * en * .25f; x1 += dx * en * .25f; z1 += dz * en * .25f; }
        t.tort(p3(x0 + nx, y, z0 + nz), p3(x1 + nx, y, z1 + nz), p3(x1 - nx, y, z1 - nz), p3(x0 - nx, y, z0 - nz), r, yor);
    }

    private static final float[][] DEVOR = {{.80f,.70f,.55f}, {.82f,.80f,.76f}, {.66f,.46f,.34f}, {.58f,.66f,.72f}, {.80f,.62f,.48f}, {.62f,.60f,.56f}};
    private static final float[][] TOM = {{.45f,.14f,.11f}, {.33f,.35f,.38f}, {.14f,.32f,.24f}, {.14f,.24f,.42f}, {.50f,.48f,.44f}};

    private void bino(Tor t, Dunyo.Bino b) {
        int tanlov = Math.abs((int) (b.cx * 7 + b.cz * 13));
        float[] r = DEVOR[tanlov % DEVOR.length], tom = TOM[(tanlov / 7) % TOM.length];
        if (b.maxsus == 3 || b.maxsus == 8) r = c(.78f,.55f,.33f);
        if (b.maxsus == 6) r = c(.92f,.92f,.94f);
        if (b.maxsus == 1) r = c(.82f,.64f,.42f);
        int n = b.p.length / 2;
        for (int i = 0; i < n; i++) {
            int j = (i + 1) % n;
            float x0 = b.p[i*2], z0 = b.p[i*2+1], x1 = b.p[j*2], z1 = b.p[j*2+1];
            t.tort(p3(x0, 0, z0), p3(x1, 0, z1), p3(x1, b.h, z1), p3(x0, b.h, z0), r, -.6f);   // derazalar shaderda
        }
        boolean qiya = b.tur == 0 && b.maxsus < 0;
        if (qiya) {
            float[] uch = p3(b.cx, b.h + 1.4f, b.cz);
            for (int i = 0; i < n; i++) {
                int j = (i + 1) % n;
                t.uch(p3(b.p[i*2], b.h, b.p[i*2+1]), p3(b.p[j*2], b.h, b.p[j*2+1]), uch, tom, 0);
            }
        } else {
            for (int i = 0; i < b.tri.length; i += 3) {
                int a = b.tri[i], e = b.tri[i + 1], f = b.tri[i + 2];
                t.uch(p3(b.p[a*2], b.h, b.p[a*2+1]), p3(b.p[e*2], b.h, b.p[e*2+1]), p3(b.p[f*2], b.h, b.p[f*2+1]), c(.36f,.36f,.39f), 0);
            }
            if (b.tur == 1) for (int i = 0; i < n; i++) {
                int j = (i + 1) % n;
                t.tort(p3(b.p[i*2], b.h, b.p[i*2+1]), p3(b.p[j*2], b.h, b.p[j*2+1]), p3(b.p[j*2], b.h + .7f, b.p[j*2+1]), p3(b.p[i*2], b.h + .7f, b.p[i*2+1]), tom, 0);
            }
        }
    }

    private void daraxtlar(Dunyo.Yer y) {
        float x0 = 1e9f, x1 = -1e9f, z0 = 1e9f, z1 = -1e9f;
        for (int i = 0; i < y.p.length; i += 2) {
            x0 = Math.min(x0, y.p[i]); x1 = Math.max(x1, y.p[i]); z0 = Math.min(z0, y.p[i+1]); z1 = Math.max(z1, y.p[i+1]);
        }
        int soni = (int) Math.min(160, (x1 - x0) * (z1 - z0) / 160);
        for (int k = 0; k < soni; k++) {
            float x = x0 + tasodif.nextFloat() * (x1 - x0), z = z0 + tasodif.nextFloat() * (z1 - z0);
            boolean ich = false;
            for (int i = 0, j = y.p.length - 2; i < y.p.length; j = i, i += 2)
                if ((y.p[i+1] > z) != (y.p[j+1] > z) && x < (y.p[j] - y.p[i]) * (z - y.p[i+1]) / (y.p[j+1] - y.p[i+1]) + y.p[i]) ich = !ich;
            if (ich) daraxt(x, z, .7f + tasodif.nextFloat() * .5f);
        }
    }

    private void daraxt(float x, float z, float s) {
        yaqinBolak(x, z).daraxtlar.add(new float[]{x, z, s});
    }

    private void gumbaz(Tor t, float x, float y, float z, float r) {
        Shakl.naycha(t, x, z, new float[][]{{y, r*.9f, r*.9f}, {y+r*.6f, r*.9f, r*.9f}}, c(.85f,.75f,.55f), 0, 16);
        Shakl.naycha(t, x, z, new float[][]{{y+r*.6f, r, r}, {y+r*1.1f, r*.98f, r*.98f}, {y+r*1.6f, r*.7f, r*.7f}, {y+r*1.95f, r*.25f, r*.25f}, {y+r*2.3f, .05f, .05f}},
                c(.06f,.55f,.62f), -1, 16);
    }

    /** suv chetidagi beton qirg'oq (ko'prik joyida yo'q) */
    private void anhorQirgogi(Tor t, float x0, float z0, float x1, float z1) {
        float u = (float) Math.hypot(x1 - x0, z1 - z0);
        if (u < 1) return;
        float dx = (x1 - x0) / u, dz = (z1 - z0) / u;
        for (float s = 0; s < u; s += 2)
            for (int q = -1; q <= 1; q += 2) {
                float e = Math.min(u, s + 2);
                float ax = x0 + dx * s - dz * q * 1.65f, az = z0 + dz * s + dx * q * 1.65f, bx = x0 + dx * e - dz * q * 1.65f, bz = z0 + dz * e + dx * q * 1.65f;
                if (!o.d.suvda((x0 + dx * (s + 1)), (z0 + dz * (s + 1)))) continue;
                float ix = dz * q * .25f, iz = -dx * q * .25f;
                t.tort(p3(ax, .3f, az), p3(bx, .3f, bz), p3(bx + ix, .3f, bz + iz), p3(ax + ix, .3f, az + iz), c(.66f,.65f,.62f), 0);
                t.tort(p3(ax + ix, 0, az + iz), p3(bx + ix, 0, bz + iz), p3(bx + ix, .3f, bz + iz), p3(ax + ix, .3f, az + iz), c(.45f,.44f,.42f), 0);
                t.tort(p3(ax, 0, az), p3(bx, 0, bz), p3(bx, .3f, bz), p3(ax, .3f, az), c(.52f,.51f,.49f), 0);
            }
    }

    // ---------- yozuvlar ----------
    private int rasmYoz(String s, int rang, int[] kenglik) {
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        p.setTextSize(44);
        p.setFakeBoldText(true);
        int w = 512;
        while (p.measureText(s) > w - 24) p.setTextSize(p.getTextSize() - 2);
        kenglik[0] = (int) p.measureText(s) + 24;
        Bitmap b = Bitmap.createBitmap(w, 64, Bitmap.Config.ARGB_8888);
        Canvas cv = new Canvas(b);
        p.setColor(0xD0080A14);
        cv.drawRect(0, 0, kenglik[0], 64, p);
        p.setStyle(Paint.Style.STROKE);
        p.setStrokeWidth(4);
        p.setColor(rang);
        cv.drawRect(3, 3, kenglik[0] - 3, 61, p);
        p.setStyle(Paint.Style.FILL);
        p.setShadowLayer(9, 0, 0, rang);
        cv.drawText(s, 12, 47, p);
        int[] id = new int[1];
        GLES20.glGenTextures(1, id, 0);
        GLES20.glBindTexture(GLES20.GL_TEXTURE_2D, id[0]);
        parametr();
        GLUtils.texImage2D(GLES20.GL_TEXTURE_2D, 0, b, 0);
        b.recycle();
        return id[0];
    }

    private static void parametr() {
        GLES20.glTexParameteri(GLES20.GL_TEXTURE_2D, GLES20.GL_TEXTURE_MIN_FILTER, GLES20.GL_LINEAR);
        GLES20.glTexParameteri(GLES20.GL_TEXTURE_2D, GLES20.GL_TEXTURE_MAG_FILTER, GLES20.GL_LINEAR);
        GLES20.glTexParameteri(GLES20.GL_TEXTURE_2D, GLES20.GL_TEXTURE_WRAP_S, GLES20.GL_CLAMP_TO_EDGE);
        GLES20.glTexParameteri(GLES20.GL_TEXTURE_2D, GLES20.GL_TEXTURE_WRAP_T, GLES20.GL_CLAMP_TO_EDGE);
    }

    private void yozuvYasa() {
        int[] ranglar = {0xFFFF3B6B, 0xFF33E6FF, 0xFFFFD23B, 0xFF5BFF7A, 0xFFC27BFF, 0xFFFF8A2A};
        yozuvlar.clear();
        ArrayList<String> nom = new ArrayList<>();
        ArrayList<float[]> joy = new ArrayList<>();
        for (int i = 0; i < Dunyo.JOY.length; i++) { nom.add(Dunyo.JOY[i].toUpperCase()); joy.add(o.d.markaz[i]); }
        for (Dunyo.Joy j : o.d.joylar) {
            float[] k = o.d.yolNuqtasi(j.x, j.z);
            float dx = j.x - k[0], dz = j.z - k[1], u = (float) Math.max(1, Math.hypot(dx, dz));
            float q = Math.min(u, 8);
            nom.add(j.nomi);
            joy.add(new float[]{k[0] + dx / u * q, k[1] + dz / u * q});
        }
        int[] w = new int[1];
        for (int i = 0; i < nom.size(); i++) {
            Yozuv y = new Yozuv();
            y.rasm = rasmYoz(nom.get(i), ranglar[i % ranglar.length], w);
            y.eni = w[0] / 512f;
            y.x = joy.get(i)[0];
            y.z = joy.get(i)[1];
            yozuvlar.add(y);
        }
    }

    private void yozuvChiz(boolean aks, float kx, float kz) {
        GLES20.glUseProgram(neon);
        GLES20.glUniformMatrix4fv(nM, 1, false, pv, 0);
        GLES20.glUniform1f(nK, aks ? .5f : 1);
        GLES20.glUniform1i(nT, 0);
        GLES20.glActiveTexture(GLES20.GL_TEXTURE0);
        massiv(nP, nU);
        float rx = view[0], rz = view[8];
        for (Yozuv y : yozuvlar) {
            float d = (float) Math.hypot(y.x - kx, y.z - kz);
            if (d > 110 || d < 4) continue;
            GLES20.glBindTexture(GLES20.GL_TEXTURE_2D, y.rasm);
            float yarim = 4 * y.eni, past = 4.6f, tepa = 5.6f;
            belgi.clear();
            for (int[] e : Q) {
                float h = e[1] < 0 ? past : tepa;
                belgi.put(y.x + rx * yarim * e[0]).put(aks ? -h : h).put(y.z + rz * yarim * e[0])
                     .put(e[0] < 0 ? 0 : y.eni).put(e[1] < 0 ? 1 : 0);
            }
            belgi.position(0);
            GLES20.glVertexAttribPointer(nP, 3, GLES20.GL_FLOAT, false, 20, belgi);
            belgi.position(3);
            GLES20.glVertexAttribPointer(nU, 2, GLES20.GL_FLOAT, false, 20, belgi);
            GLES20.glDrawArrays(GLES20.GL_TRIANGLES, 0, 6);
        }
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
        for (Dunyo.Nuqta n : o.d.ichNuqta[i])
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
                    for (int k = 0; k < 3; k++) Shakl.naycha(t, s * 8 - 3.2f + j * 1.05f, 6.2f + k * .8f,
                            new float[][]{{1.4f, .2f, .2f}, {1.65f, .38f, .38f}, {1.95f, .15f, .15f}}, m[(j / 2) % 4], 0, 8);
            }
        } else if (i == 2) {
            t.quti(-8, 0, 8, 5, 1.6f, 3, 1, c(.6f,.3f,.2f), 0); gumbaz(t, -8, .6f, 8, 1);
            t.quti(-8, .2f, 6.4f, 2, .8f, .3f, .4f, c(1,.5f,.05f), 1);
            for (int s = 0; s <= 1; s++) { t.quti(3 + s * 6, 0, 9, 4.4f, .8f, 3.6f, 1, yog, 0); t.quti(3 + s * 6, .8f, 9, 1.4f, .3f, 1.4f, 1.3f, c(.95f,.9f,.6f), 0); }
        } else if (i == 3) {
            for (int s = -1; s <= 1; s += 2)
                for (int j = -1; j <= 1; j++) Shakl.naycha(t, s * 9, j * 6, new float[][]{{0, .6f, .6f}, {.5f, .35f, .35f}, {5.5f, .3f, .3f}, {6.2f, 1, 1}}, yog, 0, 10);
            t.quti(0, 0, 9, 3, 1, 3, .9f, c(.2f,.6f,.85f), -1); tekis(t, -4, -6, 4, 7, .02f, c(.6f,.1f,.1f), 0);
        } else if (i == 4) {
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

    private static void tekis(Tor t, float x0, float z0, float x1, float z1, float y, float[] r, float yor) {
        t.tort(p3(x0,y,z0), p3(x0,y,z1), p3(x1,y,z1), p3(x1,y,z0), r, yor);
    }

    // ---------- odamlar va mashinalar ----------
    private void jismlarYasa() {
        for (int m = 0; m < 8; m++) for (int r = 0; r < 6; r++) korpus[m][r] = Mashinalar.yasa(m, r);
        gildirak = Mashinalar.gildirak();
        for (int i = 0; i < Odamlar.TUR; i++) turlar[i] = Odamlar.yasa(i);
        Tor t;
        t = new Tor();
        Shakl.naycha(t, 0, 0, new float[][]{{0, 1.1f, 1.1f}, {24, .3f, .3f}}, c(1,.85f,.1f), 1, 8);
        nur = t.tayyor();
        t = new Tor();                                       // charxpalak
        for (int i = 0; i < 24; i++) {
            double a = i * Math.PI / 12, b = (i + 1) * Math.PI / 12;
            float x1 = (float) Math.cos(a) * 14, y1 = (float) Math.sin(a) * 14, x2 = (float) Math.cos(b) * 14, y2 = (float) Math.sin(b) * 14;
            t.tort(c(x1,y1,0), c(x2,y2,0), c(x2*.95f,y2*.95f,0), c(x1*.95f,y1*.95f,0), c(.95f,.3f,.5f), .7f);
            if (i % 3 == 0) t.tort(c(-y1*.012f,x1*.012f,0), c(y1*.012f,-x1*.012f,0), c(x1+y1*.012f,y1-x1*.012f,0), c(x1-y1*.012f,y1+x1*.012f,0), c(.9f,.9f,.95f), -1);
        }
        charx = t.tayyor();
        kabina = new Tor();
        kabina.quti(0, -1.6f, 0, 2.2f, 1.8f, 2.2f, .7f, c(.2f,.7f,.95f), .5f);
        kabina.tayyor();
        t = new Tor();                                       // Yangi yil archasi
        Shakl.naycha(t, 0, 0, new float[][]{{0, .5f, .5f}, {2, .45f, .45f}}, c(.35f,.22f,.12f), 0, 10);
        for (int i = 0; i < 6; i++) {
            float y = 1.4f + i * 1.7f, q = 5.2f - i * .75f;
            Shakl.naycha(t, 0, 0, new float[][]{{y, q, q}, {y + 2.4f, q * .25f, q * .25f}}, c(.06f,.34f,.16f), 0, 12);
            float[][] shar = {c(1,.15f,.15f), c(1,.85f,.15f), c(.2f,.6f,1), c(1,.4f,.9f)};
            for (int j = 0; j < 12 - i; j++) {
                double a = j * Math.PI * 2 / (12 - i) + i;
                t.quti((float) Math.cos(a) * q * .9f, y + .25f, (float) Math.sin(a) * q * .9f, .32f, .32f, .32f, .7f, shar[(i + j) % 4], .8f);
            }
        }
        t.quti(0, 12.2f, 0, .9f, .9f, .25f, .2f, c(1,.9f,.2f), 1);
        archa = t.tayyor();
        t = new Tor();
        Shakl.naycha(t, 0, 0, new float[][]{{-.09f, .02f, .02f}, {-.05f, .085f, .085f}, {.05f, .085f, .085f}, {.09f, .02f, .02f}}, c(.95f,.97f,1), 0, 8);
        qorTop = t.tayyor();
    }

    // ---------- tayyorlash ----------
    @Override
    public void onSurfaceCreated(GL10 gl, EGLConfig cfg) {
        prog = Shakl.dastur(Shakl.VS, Shakl.FS);
        aP = GLES20.glGetAttribLocation(prog, "aP"); aN = GLES20.glGetAttribLocation(prog, "aN"); aC = GLES20.glGetAttribLocation(prog, "aC");
        uMVP = u(prog, "uMVP"); uM = u(prog, "uM"); uTuman = u(prog, "uTuman"); uKoz = u(prog, "uKoz");
        uQ = u(prog, "uQ"); uQR = u(prog, "uQR"); uMuhit = u(prog, "uMuhit"); uBarg = u(prog, "uBarg"); uKech = u(prog, "uKech"); uQor = u(prog, "uQor"); uIch = u(prog, "uIch");
        uChaq = u(prog, "uChaq"); uNam = u(prog, "uNam"); uAks = u(prog, "uAks"); uOsmon = u(prog, "uOsmon");
        prog2 = Shakl.dastur(Shakl.VS2, Shakl.FS2);
        bP = GLES20.glGetAttribLocation(prog2, "aP"); bU = GLES20.glGetAttribLocation(prog2, "aU"); bC = GLES20.glGetAttribLocation(prog2, "aC");
        bM = u(prog2, "uM"); bD = u(prog2, "uD");
        neon = Shakl.dastur(Shakl.VSN, Shakl.FSN);
        nP = GLES20.glGetAttribLocation(neon, "aP"); nU = GLES20.glGetAttribLocation(neon, "aU");
        nM = u(neon, "uM"); nT = u(neon, "uT"); nK = u(neon, "uK");
        osm = Shakl.dastur(Shakl.VSO, Shakl.FSO);
        oP = GLES20.glGetAttribLocation(osm, "aP");
        oOng = u(osm, "uOng"); oTepaV = u(osm, "uTepaV"); oOld = u(osm, "uOld"); oUf = u(osm, "uUfq"); oTep = u(osm, "uTepa");
        oQuyosh = u(osm, "uQuyosh"); oVaqt = u(osm, "uVaqt");
        oQ = u(osm, "uQ"); oKech = u(osm, "uKech"); oBulut = u(osm, "uBulut");
        kino = Shakl.dastur(Shakl.VSK, Shakl.FSK);
        kP = GLES20.glGetAttribLocation(kino, "aP");
        kT = u(kino, "uT"); kTez = u(kino, "uTez"); kPx = u(kino, "uPx");
        ekran.clear();
        ekran.put(new float[]{-1,-1, 1,-1, 1,1, -1,-1, 1,1, -1,1});
        fbo = 0;
        Matrix.setIdentityM(birlik, 0);
        for (float[] q : yogin) { q[0] = tasodif.nextFloat() * 50 - 25; q[1] = tasodif.nextFloat() * 18; q[2] = tasodif.nextFloat() * 50 - 25; }
        bolaklar.clear();
        chiroqlar.clear();
        uyUsta = new Uy(o.d);
        if (usta == null) usta = java.util.concurrent.Executors.newSingleThreadExecutor();
        shaharYasa();
        for (int i = 0; i < 7; i++) xonalar[i] = xonaYasa(i);
        jismlarYasa();
        yozuvYasa();
        oldin = System.nanoTime();
    }

    private static int u(int p, String n) { return GLES20.glGetUniformLocation(p, n); }

    @Override
    public void onSurfaceChanged(GL10 gl, int w, int h) {
        eni = w;
        boyi = h;
        Matrix.perspectiveM(proj, 0, 62, (float) w / h, .8f, 900);
        float k = Math.min(1f, 760f / h);
        feni = (int) (w * k);
        fboyi = (int) (h * k);
        int[] id = new int[1];
        GLES20.glGenTextures(1, id, 0);
        rasm = id[0];
        GLES20.glBindTexture(GLES20.GL_TEXTURE_2D, rasm);
        GLES20.glTexImage2D(GLES20.GL_TEXTURE_2D, 0, GLES20.GL_RGB, feni, fboyi, 0, GLES20.GL_RGB, GLES20.GL_UNSIGNED_BYTE, null);
        parametr();
        GLES20.glGenRenderbuffers(1, id, 0);
        int chuqur = id[0];
        GLES20.glBindRenderbuffer(GLES20.GL_RENDERBUFFER, chuqur);
        String ext = GLES20.glGetString(GLES20.GL_EXTENSIONS);
        GLES20.glRenderbufferStorage(GLES20.GL_RENDERBUFFER, ext != null && ext.contains("GL_OES_depth24") ? 0x81A6 : GLES20.GL_DEPTH_COMPONENT16, feni, fboyi);
        GLES20.glGenFramebuffers(1, id, 0);
        fbo = id[0];
        GLES20.glBindFramebuffer(GLES20.GL_FRAMEBUFFER, fbo);
        GLES20.glFramebufferTexture2D(GLES20.GL_FRAMEBUFFER, GLES20.GL_COLOR_ATTACHMENT0, GLES20.GL_TEXTURE_2D, rasm, 0);
        GLES20.glFramebufferRenderbuffer(GLES20.GL_FRAMEBUFFER, GLES20.GL_DEPTH_ATTACHMENT, GLES20.GL_RENDERBUFFER, chuqur);
        if (GLES20.glCheckFramebufferStatus(GLES20.GL_FRAMEBUFFER) != GLES20.GL_FRAMEBUFFER_COMPLETE) fbo = 0;
        GLES20.glBindFramebuffer(GLES20.GL_FRAMEBUFFER, 0);
    }

    private static void massiv(int... yoq) {
        for (int i = 0; i < 8; i++) GLES20.glDisableVertexAttribArray(i);
        for (int i : yoq) GLES20.glEnableVertexAttribArray(i);
    }

    // ---------- kadr ----------
    @Override
    public void onDrawFrame(GL10 gl) {
        long t = System.nanoTime();
        float dt = Math.min(.05f, (t - oldin) / 1e9f);
        oldin = t;
        vaqt += dt;
        if (o.yurdi) o.yangila(dt);
        synchronized (o) { kadr(dt); }
    }

    private void kadr(float dt) {
        boolean ich = o.xona >= 0;
        float s = (float) Math.sin(o.kam), cs = (float) Math.cos(o.kam);
        float px = o.men.x, pz = o.men.z;
        float uzoqlik = ich ? 1 : o.kamera == 1 ? 1.9f : 1;
        float masofa = (o.mingan != null ? 8.5f : ich ? 8 : 5.5f) * uzoqlik;
        float kx = px - s * masofa, kz = pz - cs * masofa, ky = (o.mingan != null ? 3.8f : ich ? 5.5f : 3.2f) * (o.kamera == 1 && !ich ? 2.6f : 1);
        float qx = px + s * 4, qy = 1.3f, qz = pz + cs * 4;
        if (ich) { kx = Math.max(-11.5f, Math.min(11.5f, kx)); kz = Math.max(-11.5f, Math.min(11.5f, kz)); }
        else if (o.uchish <= 0) {                        // kamera bino ichiga kirmasin
            float bor = 1;                               // devor bo'lsa kamera yaqinlashadi va ko'tariladi
            for (float q = .08f; q <= 1.001f; q += .08f) {
                float[] p = {px - s * masofa * q, pz - cs * masofa * q};
                if (o.d.devorToqnash(p, .8f)) { bor = Math.max(.08f, q - .12f); break; }
            }
            kx = px - s * masofa * bor;
            kz = pz - cs * masofa * bor;
            ky += (1 - bor) * 3.5f;
            if (o.kamera == 2) {                          // ko'z balandligidan / mashina ichidan
                float oldin2 = o.mingan != null ? .5f : .25f;
                kx = px + s * oldin2; kz = pz + cs * oldin2;
                ky = o.mingan != null ? 1.75f : 1.75f;
                qx = px + s * 20; qy = 1.4f; qz = pz + cs * 20;
            }
        }
        float[] park = o.d.sayt[7];
        float charxX = park[0] + 16 * (float) Math.cos(park[2]), charxZ = park[1] - 16 * (float) Math.sin(park[2]);
        if (o.uchish > 0) {
            float a = (20 - o.uchish) / 20 * 6.283f - 1.5708f;
            kx = charxX + (float) Math.cos(a) * 14; ky = 17 + (float) Math.sin(a) * 14; kz = charxZ - 2;
            qx = charxX - 120; qy = 3; qz = charxZ + 80;
        }
        Matrix.setLookAtM(view, 0, kx, ky, kz, qx, qy, qz, 0, 1, 0);
        Matrix.multiplyMM(pv, 0, proj, 0, view, 0);
        Vaqt q = o.vaqt;
        boolean kech = q.kech > .45f, yogin2 = q.yogin && !ich, qish = q.fasl == 0, yomgir = yogin2 && !qish;
        float[] past = q.osmonPast, tepa = q.osmonTepa;
        float nam = ich || qish ? 0 : yomgir ? 1 : .08f;
        kadrSoni++;

        GLES20.glBindFramebuffer(GLES20.GL_FRAMEBUFFER, fbo);
        GLES20.glViewport(0, 0, fbo == 0 ? eni : feni, fbo == 0 ? boyi : fboyi);
        GLES20.glDepthMask(true);
        GLES20.glClear(GLES20.GL_COLOR_BUFFER_BIT | GLES20.GL_DEPTH_BUFFER_BIT);

        GLES20.glDisable(GLES20.GL_DEPTH_TEST);
        GLES20.glUseProgram(osm);
        float ty = 1 / proj[5], tx = 1 / proj[0];
        GLES20.glUniform3f(oOng, view[0] * tx, view[4] * tx, view[8] * tx);
        GLES20.glUniform3f(oTepaV, view[1] * ty, view[5] * ty, view[9] * ty);
        GLES20.glUniform3f(oOld, -view[2], -view[6], -view[10]);
        GLES20.glUniform3f(oUf, past[0], past[1], past[2]);
        GLES20.glUniform3f(oTep, tepa[0], tepa[1], tepa[2]);
        GLES20.glUniform1f(oQuyosh, q.bulut ? 0 : 1);
        GLES20.glUniform3f(oQ, q.quyosh[0], q.quyosh[1], q.quyosh[2]);
        GLES20.glUniform1f(oKech, q.kech);
        GLES20.glUniform1f(oBulut, q.bulut ? 1 : 0);
        GLES20.glUniform1f(oVaqt, vaqt);
        massiv(oP);
        ekran.position(0);
        GLES20.glVertexAttribPointer(oP, 2, GLES20.GL_FLOAT, false, 8, ekran);
        GLES20.glDrawArrays(GLES20.GL_TRIANGLES, 0, 6);

        GLES20.glEnable(GLES20.GL_DEPTH_TEST);
        GLES20.glUseProgram(prog);
        GLES20.glUniform3f(uTuman, past[0], past[1], past[2]);
        GLES20.glUniform3f(uOsmon, tepa[0], tepa[1], tepa[2]);
        float[][] bargRang = {null, {.36f,.68f,.22f}, {.14f,.45f,.14f}, {.85f,.50f,.08f}};
        float[] br = bargRang[q.fasl];
        if (q.fasl == 1 && q.oy == 2) br = new float[]{.98f,.74f,.82f};       // mart: o'rik guli
        if (br != null) GLES20.glUniform3f(uBarg, br[0], br[1], br[2]);
        GLES20.glUniform3f(uQ, q.quyosh[0], q.quyosh[1], q.quyosh[2]);
        GLES20.glUniform3f(uQR, q.quyoshRang[0], q.quyoshRang[1], q.quyoshRang[2]);
        GLES20.glUniform3f(uMuhit, q.muhit[0], q.muhit[1], q.muhit[2]);
        GLES20.glUniform1f(uKech, q.kech);
        GLES20.glUniform1f(uQor, qish && !ich ? (q.bulut ? 1 : .8f) : 0);
        GLES20.glUniform1f(uIch, ich ? 1 : 0);
        GLES20.glUniform1f(uNam, nam);
        GLES20.glUniform1f(uChaq, 0);
        GLES20.glUniform3f(uKoz, kx, ky, kz);
        if (!ich) batafsil(px, pz);

        if (ich) {
            GLES20.glUniform1f(uAks, 0);
            Matrix.setIdentityM(model, 0);
            chiz(xonalar[o.xona], model);
            odam(px, pz, o.men.a, o.men.qadam, o.kiyim, false);
            if (o.xona == 4) { joyla(-7, 0, 7, vaqt * .4f); chiz(korpus[6][3], model); gildiraklar(6, 0); }
        } else {
            if (nam > .5f) {                               // 1) ho'l yo'ldagi aks
                GLES20.glUniform1f(uAks, 1);
                sahna(true, kx, kz, 130, 70);
                yozuvAralash(true, kx, kz);
                GLES20.glUseProgram(prog);
            }
            GLES20.glUniform1f(uAks, 0);
            GLES20.glEnable(GLES20.GL_BLEND);               // 2) yer qatlamlari
            GLES20.glBlendFunc(GLES20.GL_SRC_ALPHA, GLES20.GL_ONE_MINUS_SRC_ALPHA);
            GLES20.glDepthMask(false);
            Matrix.setIdentityM(model, 0);
            chiz(zamin, model);
            for (Bolak b : bolaklar) if (yaqin(b, kx, kz, 250)) chiz(b.suv, model);
            for (Bolak b : bolaklar) if (yaqin(b, kx, kz, 330)) chiz(b.yon, model);
            for (Bolak b : bolaklar) if (yaqin(b, kx, kz, 330)) chiz(b.asfalt, model);
            for (Bolak b : bolaklar) if (yaqin(b, kx, kz, 250)) chiz(b.chiziq, model);
            zarra.clear();
            zSoni = 0;
            for (Oyin.Odam m : o.odamlar)
                if (Math.hypot(m.x - px, m.z - pz) < 35) soya(m.x, m.z, 0, .45f, .45f, .5f);
            if (o.mingan == null) soya(px, pz, 0, .5f, .5f, .55f);
            for (Oyin.Mashina m : o.mashinalar)
                if (Math.hypot(m.x - px, m.z - pz) < 60) soya(m.x, m.z, m.a, Mashinalar.eni(m.model) * .72f, Mashinalar.uzun(m.model) * .62f, .75f);
            tashla(GLES20.GL_TRIANGLES, 1);
            GLES20.glDisable(GLES20.GL_BLEND);
            GLES20.glDepthMask(true);
            GLES20.glUseProgram(prog);                      // 3) haqiqiy dunyo
            sahna(false, kx, kz, 360, 140);
            joyla(charxX, 17, charxZ, 0);
            Matrix.rotateM(model, 0, vaqt * 18, 0, 0, 1);
            chiz(charx, model);
            for (int i = 0; i < 8; i++) {
                double a = vaqt * .314 + i * Math.PI / 4;
                joyla(charxX + (float) Math.cos(a) * 14, 17 + (float) Math.sin(a) * 14, charxZ, 0);
                chiz(kabina, model);
            }
            for (int i = 0; i < obida.length; i++) {
                float[] j = o.d.sayt[i];
                if (Math.hypot(j[0] - px, j[1] - pz) > 450) continue;
                joyla(j[0], 0, j[1], j[2]);
                chiz(obida[i], model);
            }
            if (o.d.sayt[4] != null && Math.hypot(o.d.sayt[4][0] - px, o.d.sayt[4][1] - pz) < 90) {   // salondagi mashinalar
                float[] j = o.d.sayt[4];
                for (int k = -1; k <= 1; k++) {
                    joyla(j[0], 0, j[1], j[2]);
                    Matrix.translateM(model, 0, k * 7, .6f, -2.5f);
                    Matrix.rotateM(model, 0, vaqt * 20 + k * 60, 0, 1, 0);
                    chiz(korpus[k == 0 ? 6 : k < 0 ? 0 : 7][k == 0 ? 1 : k < 0 ? 0 : 3], model);
                    gildiraklar(k == 0 ? 6 : k < 0 ? 0 : 7, 0);
                }
            }
            if (q.bayram()) for (int i : new int[]{7, 6}) {
                float[] j = o.d.markaz[i];
                joyla(j[0] + 7, 0, j[1] + 7, 0);
                chiz(archa, model);
            }
            for (float[] t2 : o.toplar) { joyla(t2[0], t2[1], t2[2], 0); chiz(qorTop, model); }
            if (o.inspektor != null) odam(o.inspektor[0], o.inspektor[1], o.inspektor[2], 0, Odamlar.MILITSIYA, false);
            if (o.nishon != null) { joyla(o.nishon[0], 0, o.nishon[1], vaqt); chiz(nur, model); }
            for (Dunyo.Nuqta n : o.d.tashqi) if (o.mingan == null) {
                joyla(n.x, 3.2f + (float) Math.sin(vaqt * 2) * .2f, n.z, vaqt * 2);
                Matrix.scaleM(model, 0, .3f, .035f, .3f);
                chiz(nur, model);
            }
            yozuvAralash(false, kx, kz);
            effektlar(dt, kx, kz, yogin2, kech, q);
        }

        if (fbo != 0) {
            GLES20.glBindFramebuffer(GLES20.GL_FRAMEBUFFER, 0);
            GLES20.glViewport(0, 0, eni, boyi);
            GLES20.glDisable(GLES20.GL_DEPTH_TEST);
            GLES20.glUseProgram(kino);
            GLES20.glActiveTexture(GLES20.GL_TEXTURE0);
            GLES20.glBindTexture(GLES20.GL_TEXTURE_2D, rasm);
            GLES20.glUniform1i(kT, 0);
            float tez = o.mingan == null ? 0 : Math.min(1, Math.abs(o.mingan.v) / 40);
            GLES20.glUniform1f(kTez, tez * tez);
            GLES20.glUniform2f(kPx, 1f / feni, 1f / fboyi);
            massiv(kP);
            ekran.position(0);
            GLES20.glVertexAttribPointer(kP, 2, GLES20.GL_FLOAT, false, 8, ekran);
            GLES20.glDrawArrays(GLES20.GL_TRIANGLES, 0, 6);
        }
    }

    private static boolean yaqin(Bolak b, float x, float z, float r) {
        float dx = b.x - x, dz = b.z - z;
        return dx * dx + dz * dz < (r + 90) * (r + 90);
    }

    /** orqada qolgan narsani chizmaydi */
    private boolean korinadi(float x, float z, float kx, float kz, float zapas) {
        return (x - kx) * -view[2] + (z - kz) * -view[10] > -zapas;
    }

    private void sahna(boolean aks, float kx, float kz, float uzoq, float jism) {
        Matrix.setIdentityM(model, 0);
        if (aks) Matrix.scaleM(model, 0, 1, -1, 1);
        for (Bolak b : bolaklar) {
            if (!yaqin(b, kx, kz, uzoq) || !korinadi(b.x, b.z, kx, kz, 75)) continue;
            chiz(!aks && b.boy != null ? b.boy : b.uy, model);
            if (yaqin(b, kx, kz, aks ? 40 : 150)) chiz(b.narsa, model);
            if (!aks && o.vaqt.fasl != 0 && b.boyBarg != null) chiz(b.boyBarg, model);
        }
        for (Oyin.Mashina m : o.mashinalar) {
            if (!m.faol || Math.hypot(m.x - kx, m.z - kz) > jism || !korinadi(m.x, m.z, kx, kz, 6)) continue;
            joyla(m.x, 0, m.z, m.a);
            if (aks) aksla();
            chiz(korpus[m.model][m.rang], model);
            gildiraklar(m.model, m.v);
        }
        float od = Math.min(jism, 80);
        for (Oyin.Odam p : o.odamlar) if (p.faol && Math.hypot(p.x - kx, p.z - kz) < od && korinadi(p.x, p.z, kx, kz, 3)) odam(p.x, p.z, p.a, p.qadam, p.rang, aks);
        if (o.mingan == null && o.uchish <= 0 && (o.kamera != 2 || aks)) odam(o.men.x, o.men.z, o.men.a, o.men.qadam, o.kiyim, aks);
    }

    private void aksla() {
        Matrix.setIdentityM(gm, 0);
        Matrix.scaleM(gm, 0, 1, -1, 1);
        float[] t = model.clone();
        Matrix.multiplyMM(model, 0, gm, 0, t, 0);
    }

    private void gildiraklar(int m, float v) {
        float r = Mashinalar.radius(m), w = Mashinalar.eni(m) / 2 - .06f, z0 = Mashinalar.uzun(m) * .31f;
        float ayl = (vaqt * v / r * 57.3f) % 360;
        float[] w2 = new float[16];
        for (int x = -1; x <= 1; x += 2)
            for (int z = -1; z <= 1; z += 2) {
                System.arraycopy(model, 0, w2, 0, 16);
                Matrix.translateM(w2, 0, x * w, r, z * z0);
                Matrix.rotateM(w2, 0, ayl, 1, 0, 0);
                Matrix.scaleM(w2, 0, r * .75f, r, r);
                chiz(gildirak, w2);
            }
    }

    private final float[] asos = new float[16], boHin = new float[16];

    private void odam(float x, float z, float a, float qadam, int rang, boolean aks) {
        Odamlar.Tur t = turlar[rang % Odamlar.TUR];
        joyla(x, 0, z, a);
        Matrix.scaleM(model, 0, t.boy, t.boy, t.boy);
        if (qadam != 0) Matrix.translateM(model, 0, 0, Math.abs((float) Math.cos(qadam)) * .035f, 0);
        if (aks) aksla();
        System.arraycopy(model, 0, asos, 0, 16);
        chiz(t.tana, asos);
        chiz(t.bosh, asos);
        float fz = qadam == 0 ? 0 : (float) Math.sin(qadam);
        for (int s = -1; s <= 1; s += 2) {
            float ang = fz * 30 * s, tizza = qadam == 0 ? 0 : Math.max(0, (float) Math.cos(qadam) * -s) * 48;
            System.arraycopy(asos, 0, boHin, 0, 16);                        // son
            Matrix.translateM(boHin, 0, s * .10f, .94f, 0);
            Matrix.rotateM(boHin, 0, ang, 1, 0, 0);
            chiz(t.son, boHin);
            Matrix.translateM(boHin, 0, 0, -.45f, 0);                       // boldir tizzadan bukiladi
            Matrix.rotateM(boHin, 0, tizza, 1, 0, 0);
            chiz(t.boldir, boHin);
            System.arraycopy(asos, 0, boHin, 0, 16);                        // yelka
            Matrix.translateM(boHin, 0, s * .255f, 1.43f, 0);
            Matrix.rotateM(boHin, 0, s * 6, 0, 0, 1);
            Matrix.rotateM(boHin, 0, -ang * .8f, 1, 0, 0);
            chiz(t.yelka, boHin);
            Matrix.translateM(boHin, 0, 0, -.30f, 0);
            Matrix.rotateM(boHin, 0, -14 - (qadam == 0 ? 0 : Math.max(0, fz * s) * 25), 1, 0, 0);
            chiz(t.bilak, boHin);
        }
    }

    /** yaqin bo'laklarda batafsil binolarni fonda quradi, uzoqdagilarni o'chiradi */
    private void batafsil(float px, float pz) {
        for (Bolak b : bolaklar) {
            float d2 = (b.x - px) * (b.x - px) + (b.z - pz) * (b.z - pz);
            if (b.tayyorBoy != null) { b.boy = b.tayyorBoy; b.boyBarg = b.tayyorBarg; b.tayyorBoy = null; yukla(b.boy); yukla(b.boyBarg); b.quryapti = false; }
            if (d2 < 120 * 120) {
                b.kerak = kadrSoni;
                if (b.boy == null && !b.quryapti && !(b.binolar.isEmpty() && b.daraxtlar.isEmpty())) {
                    b.quryapti = true;
                    final Bolak q = b;
                    final Uy u = uyUsta;
                    usta.execute(() -> {
                        Tor t = new Tor();
                        Tor barg = new Tor();
                        for (Dunyo.Bino bn : q.binolar) u.qur(t, bn);
                        Random r = new Random(q.daraxtlar.size());
                        for (float[] dr : q.daraxtlar) Uy.daraxt(t, barg, dr[0], dr[1], dr[2], r);
                        q.tayyorBarg = barg.tayyor();
                        q.tayyorBoy = t.tayyor();
                    });
                }
            } else if (b.boy != null && d2 > 180 * 180) {
                GLES20.glDeleteBuffers(2, new int[]{b.boy.vbo, b.boyBarg.vbo}, 0);
                b.boyBarg = null;
                b.boy = null;
            }
        }
    }

    private void joyla(float x, float y, float z, float burchak) {
        Matrix.setIdentityM(model, 0);
        Matrix.translateM(model, 0, x, y, z);
        Matrix.rotateM(model, 0, burchak * 57.2958f, 0, 1, 0);
    }

    /** geometriyani videoxotiraga ko'chirib, Java xotirasini bo'shatadi */
    private static void yukla(Tor t) {
        if (t.vbo != 0) return;
        int[] id = new int[1];
        GLES20.glGenBuffers(1, id, 0);
        t.vbo = id[0];
        GLES20.glBindBuffer(GLES20.GL_ARRAY_BUFFER, t.vbo);
        t.f.position(0);
        GLES20.glBufferData(GLES20.GL_ARRAY_BUFFER, t.soni * 40, t.f, GLES20.GL_STATIC_DRAW);
        t.f = null;
        GLES20.glBindBuffer(GLES20.GL_ARRAY_BUFFER, 0);
    }

    private void chiz(Tor t, float[] m) {
        if (t.soni == 0) return;
        Matrix.multiplyMM(mvp, 0, pv, 0, m, 0);
        GLES20.glUniformMatrix4fv(uMVP, 1, false, mvp, 0);
        GLES20.glUniformMatrix4fv(uM, 1, false, m, 0);
        massiv(aP, aN, aC);
        yukla(t);
        GLES20.glBindBuffer(GLES20.GL_ARRAY_BUFFER, t.vbo);
        GLES20.glVertexAttribPointer(aP, 3, GLES20.GL_FLOAT, false, 40, 0);
        GLES20.glVertexAttribPointer(aN, 3, GLES20.GL_FLOAT, false, 40, 12);
        GLES20.glVertexAttribPointer(aC, 4, GLES20.GL_FLOAT, false, 40, 24);
        GLES20.glDrawArrays(GLES20.GL_TRIANGLES, 0, t.soni);
        GLES20.glBindBuffer(GLES20.GL_ARRAY_BUFFER, 0);
    }

    private void yozuvAralash(boolean aks, float kx, float kz) {
        GLES20.glEnable(GLES20.GL_BLEND);
        GLES20.glBlendFunc(GLES20.GL_SRC_ALPHA, GLES20.GL_ONE_MINUS_SRC_ALPHA);
        yozuvChiz(aks, kx, kz);
        GLES20.glDisable(GLES20.GL_BLEND);
    }

    // ---------- zarralar ----------
    private void nuqta(float x, float y, float z, float u, float v, float[] r, float a) {
        if (zSoni >= 12000) return;
        zarra.put(x).put(y).put(z).put(u).put(v).put(r[0]).put(r[1]).put(r[2]).put(a);
        zSoni++;
    }

    private void doira(float x, float y, float z, float o2, float[] r, float a) {
        float rx = view[0] * o2, ry = view[4] * o2, rz = view[8] * o2, ux = view[1] * o2, uy = view[5] * o2, uz = view[9] * o2;
        for (int[] e : Q) nuqta(x + rx*e[0] + ux*e[1], y + ry*e[0] + uy*e[1], z + rz*e[0] + uz*e[1], e[0], e[1], r, a);
    }

    private void soya(float x, float z, float a, float w, float l, float kuch) {
        float sn = (float) Math.sin(a), cs = (float) Math.cos(a);
        for (int[] e : Q) nuqta(x + cs*w*e[0] + sn*l*e[1], .02f, z - sn*w*e[0] + cs*l*e[1], e[0], e[1], c(0,0,.02f), kuch);
    }

    private void tashla(int tur, float dumaloq) {
        if (zSoni > 0) {
            GLES20.glUseProgram(prog2);
            GLES20.glUniformMatrix4fv(bM, 1, false, pv, 0);
            GLES20.glUniform1f(bD, dumaloq);
            massiv(bP, bU, bC);
            zarra.position(0);
            GLES20.glVertexAttribPointer(bP, 3, GLES20.GL_FLOAT, false, 36, zarra);
            zarra.position(3);
            GLES20.glVertexAttribPointer(bU, 2, GLES20.GL_FLOAT, false, 36, zarra);
            zarra.position(5);
            GLES20.glVertexAttribPointer(bC, 4, GLES20.GL_FLOAT, false, 36, zarra);
            GLES20.glDrawArrays(tur, 0, zSoni);
        }
        zarra.clear();
        zSoni = 0;
    }

    private final float[][] mushak = new float[5][7];   // x,y,z,yosh,r,g,b

    private void salyut(float dt) {
        float[] j = o.d.markaz[7];
        for (float[] m : mushak) {
            m[3] += dt;
            if (m[3] > 2.2f) {
                m[0] = j[0] + tasodif.nextFloat() * 120 - 60; m[1] = 35 + tasodif.nextFloat() * 25; m[2] = j[1] + tasodif.nextFloat() * 120 - 60;
                m[3] = -tasodif.nextFloat() * 1.5f;
                m[4] = .3f + tasodif.nextFloat() * .7f; m[5] = .3f + tasodif.nextFloat() * .7f; m[6] = .3f + tasodif.nextFloat() * .7f;
            }
            if (m[3] < 0) continue;
            float r = 14 * (float) Math.sqrt(m[3]), a = Math.max(0, 1 - m[3] / 2.2f);
            for (int i = 0; i < 90; i++) {
                double u = i * 2.399, v = Math.acos(1 - 2 * (i + .5) / 90);
                doira(m[0] + r * (float) (Math.sin(v) * Math.cos(u)), m[1] + r * (float) Math.cos(v) - m[3] * m[3] * 2,
                        m[2] + r * (float) (Math.sin(v) * Math.sin(u)), .55f, c(m[4], m[5], m[6]), a);
            }
        }
        tashla(GLES20.GL_TRIANGLES, 1);
    }

    private void effektlar(float dt, float kx, float kz, boolean yogin2, boolean kech, Vaqt q) {
        boolean yomgir = yogin2 && q.fasl != 0;
        zarra.clear();
        zSoni = 0;
        GLES20.glEnable(GLES20.GL_BLEND);
        GLES20.glDepthMask(false);
        GLES20.glBlendFunc(GLES20.GL_SRC_ALPHA, GLES20.GL_ONE);
        float[] fara = c(1,.92f,.70f), chiroq = c(1,.72f,.36f);
        if (kech) {
            for (Oyin.Mashina m : o.mashinalar) {          // hajmli fara nuri
                if (!m.faol || Math.hypot(m.x - kx, m.z - kz) > 70) continue;
                float sn = (float) Math.sin(m.a), cs = (float) Math.cos(m.a), l = Mashinalar.uzun(m.model) / 2;
                for (int s = -1; s <= 1; s += 2) {
                    float x = m.x + sn * l + cs * .5f * s, z = m.z + cs * l - sn * .5f * s;
                    float ux = m.x + sn * 13 + cs * .7f * s, uz = m.z + cs * 13 - sn * .7f * s;
                    nuqta(x, .66f, z, 0, 0, fara, .20f);
                    nuqta(ux - cs * 1.6f, .05f, uz + sn * 1.6f, 0, 0, fara, 0);
                    nuqta(ux + cs * 1.6f, .05f, uz - sn * 1.6f, 0, 0, fara, 0);
                }
            }
            for (float[] l : chiroqlar) {
                if (Math.abs(l[0] - kx) > 60 || Math.abs(l[2] - kz) > 60) continue;
                for (int e = 0; e < 2; e++) {
                    float ax = e == 0 ? 2.8f : 0, az = e == 0 ? 0 : 2.8f;
                    nuqta(l[0], l[1], l[2], 0, 0, chiroq, .11f);
                    nuqta(l[0] - ax, 0, l[2] - az, 0, 0, chiroq, 0);
                    nuqta(l[0] + ax, 0, l[2] + az, 0, 0, chiroq, 0);
                }
            }
            tashla(GLES20.GL_TRIANGLES, 0);
            for (float[] l : chiroqlar) if (Math.abs(l[0] - kx) < 110 && Math.abs(l[2] - kz) < 110) doira(l[0], l[1], l[2], 1.8f, chiroq, .6f);
        }
        for (Oyin.Mashina m : o.mashinalar) {
            if (!m.faol || Math.hypot(m.x - kx, m.z - kz) > 90 || o.kamera == 2 && m == o.mingan) continue;
            float sn = (float) Math.sin(m.a), cs = (float) Math.cos(m.a), l = Mashinalar.uzun(m.model) / 2;
            for (int s = -1; s <= 1; s += 2) {
                float ox = cs * .55f * s, oz = -sn * .55f * s;
                doira(m.x - sn * (l + .1f) + ox, .82f, m.z - cs * (l + .1f) + oz, .4f, c(1,.08f,.05f), .65f);
                if (kech) doira(m.x + sn * (l + .1f) + ox, .68f, m.z + cs * (l + .1f) + oz, .6f, fara, .7f);
            }
            if (m == o.mingan && o.nitro && o.nitroBak > 0 && m.v > 3) doira(m.x - sn * (l + .5f), .4f, m.z - cs * (l + .5f), .7f + tasodif.nextFloat() * .3f, c(.2f,.7f,1), .95f);
        }
        tashla(GLES20.GL_TRIANGLES, 1);
        if (q.bayram() && q.kech > .7f) salyut(dt);
        GLES20.glBlendFunc(GLES20.GL_SRC_ALPHA, GLES20.GL_ONE_MINUS_SRC_ALPHA);
        if (yomgir) {
            for (float[] p : yogin) {
                p[1] -= dt * 24;
                if (p[1] < 0) p[1] += 18;
                float x = o.men.x + p[0], z = o.men.z + p[2];
                nuqta(x, p[1], z, 0, 0, c(.72f,.80f,1), .45f);
                nuqta(x + .1f, p[1] + .9f, z, 0, 0, c(.72f,.80f,1), .03f);
            }
            tashla(GLES20.GL_LINES, 0);
        } else {
            boolean qor = yogin2 && q.fasl == 0, barg = q.fasl == 3, gul = q.fasl == 1 && q.oy == 2;
            if (qor || barg || gul) {
                int soni = qor ? 900 : 130;
                for (int i = 0; i < soni; i++) {
                    float[] p = yogin[i];
                    p[1] -= dt * (qor ? 2.2f : 1.1f);
                    if (p[1] < 0) p[1] += 14;
                    float x = o.men.x + p[0] + (float) Math.sin(vaqt * 1.3f + i) * .6f, z = o.men.z + p[2] + (float) Math.cos(vaqt + i) * .4f;
                    float[] r = qor ? c(.97f,.98f,1) : gul ? c(1,.8f,.86f) : i % 2 == 0 ? c(.9f,.55f,.08f) : c(.75f,.25f,.06f);
                    doira(x, p[1], z, qor ? .06f : .11f, r, .95f);
                }
                tashla(GLES20.GL_TRIANGLES, 1);
            }
        }
        GLES20.glDepthMask(true);
        GLES20.glDisable(GLES20.GL_BLEND);
    }
}
