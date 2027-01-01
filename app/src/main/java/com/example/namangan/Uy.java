package com.example.namangan;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Random;

import static com.example.namangan.Shakl.c;
import com.example.namangan.Shakl.Tor;

/** Yaqindagi binolar: bo'rtib turgan deraza, eshik, darvoza, balkon va qiya tomlar. */
class Uy {
    private static final float OYNA = -.7f;
    private static final float[][] DEVOR = {{.84f,.72f,.54f}, {.86f,.84f,.79f}, {.70f,.47f,.34f}, {.60f,.70f,.76f}, {.86f,.64f,.48f}, {.66f,.64f,.58f}, {.90f,.80f,.58f}};
    private static final float[][] TOM = {{.55f,.16f,.12f}, {.40f,.43f,.47f}, {.15f,.40f,.28f}, {.15f,.27f,.52f}, {.46f,.30f,.22f}};
    private static final float[][] DARVOZA = {{.08f,.28f,.55f}, {.10f,.35f,.25f}, {.38f,.18f,.10f}, {.22f,.22f,.25f}};

    /** ko'cha nuqtalari to'ri: darvoza qaysi devorda bo'lishini topish uchun */
    private final HashMap<Long, ArrayList<float[]>> kocha = new HashMap<>();

    Uy(Dunyo d) {
        for (Dunyo.Yol y : d.yollar) {
            if (y.k > 1) continue;
            for (int i = 0; i + 1 < y.p.length; i += 2) {
                Long k = Dunyo.katak((int) Math.floor(y.p[i] / 50), (int) Math.floor(y.p[i + 1] / 50));
                ArrayList<float[]> l = kocha.get(k);
                if (l == null) kocha.put(k, l = new ArrayList<>());
                l.add(new float[]{y.p[i], y.p[i + 1]});
            }
        }
    }

    private float[] yaqinKocha(float x, float z) {
        int ci = (int) Math.floor(x / 50), cj = (int) Math.floor(z / 50);
        float[] eng = null;
        float m = 1e12f;
        for (int i = ci - 1; i <= ci + 1; i++)
            for (int j = cj - 1; j <= cj + 1; j++) {
                ArrayList<float[]> l = kocha.get(Dunyo.katak(i, j));
                if (l == null) continue;
                for (float[] p : l) {
                    float d = (p[0] - x) * (p[0] - x) + (p[1] - z) * (p[1] - z);
                    if (d < m) { m = d; eng = p; }
                }
            }
        return eng;
    }

    static float[] tus(float[] r, float k) { return c(r[0] * k, r[1] * k, r[2] * k); }

    /** devor tekisligidagi to'rtburchak: s - devor bo'ylab, y - balandlik, o - tashqariga chiqishi */
    private static final class Devor {
        float x0, z0, dx, dz, nx, nz, uz;
        float[] n(float s, float y, float o) { return new float[]{x0 + dx * s + nx * o, y, z0 + dz * s + nz * o}; }
        void tekis(Tor t, float s0, float s1, float y0, float y1, float o, float[] r, float yor) {
            t.tort(n(s0, y0, o), n(s1, y0, o), n(s1, y1, o), n(s0, y1, o), r, yor);
        }
        /** devordan o o'lchamda chiqib turgan quti */
        void bort(Tor t, float s0, float s1, float y0, float y1, float o, float[] r, float yor) {
            tekis(t, s0, s1, y0, y1, o, r, yor);
            t.tort(n(s0, y1, 0), n(s0, y1, o), n(s1, y1, o), n(s1, y1, 0), r, yor);
            t.tort(n(s0, y0, 0), n(s1, y0, 0), n(s1, y0, o), n(s0, y0, o), tus(r, .6f), yor);
            t.tort(n(s0, y0, 0), n(s0, y0, o), n(s0, y1, o), n(s0, y1, 0), tus(r, .8f), yor);
            t.tort(n(s1, y0, o), n(s1, y0, 0), n(s1, y1, 0), n(s1, y1, o), tus(r, .8f), yor);
        }
    }

    private static void oyna(Tor t, Devor d, float s, float y, float w, float h, float[] rom) {
        d.tekis(t, s - w / 2 - .09f, s + w / 2 + .09f, y - .09f, y + h + .09f, .035f, rom, 0);
        d.tekis(t, s - w / 2, s + w / 2, y, y + h, .055f, c(.12f,.20f,.32f), OYNA);
        d.tekis(t, s - .035f, s + .035f, y, y + h, .07f, rom, 0);
        d.bort(t, s - w / 2 - .14f, s + w / 2 + .14f, y - .17f, y - .08f, .16f, c(.82f,.80f,.76f), 0);
    }

    void qur(Tor t, Dunyo.Bino b) {
        int tanlov = Math.abs((int) (b.cx * 7 + b.cz * 13));
        Random r = new Random(tanlov);
        float[] rang = DEVOR[tanlov % DEVOR.length], tom = TOM[(tanlov / 7) % TOM.length];
        if (b.maxsus == 3 || b.maxsus == 8) rang = c(.80f,.56f,.33f);
        if (b.maxsus == 6) rang = c(.93f,.93f,.95f);
        if (b.maxsus == 1) rang = c(.84f,.66f,.43f);
        float[] rom = r.nextInt(3) == 0 ? c(.20f,.42f,.70f) : c(.95f,.95f,.93f);
        int n = b.p.length / 2;
        float yuza = 0;
        for (int i = 0; i < n; i++) {
            int j = (i + 1) % n;
            yuza += b.p[i*2] * b.p[j*2+1] - b.p[j*2] * b.p[i*2+1];
        }
        boolean hovli = b.tur == 0 && b.maxsus < 0, dom = b.tur == 1 && b.maxsus < 0;
        int qavat = Math.max(1, Math.round(b.h / 3f));
        float qb = b.h / qavat;

        int old = -1;                                    // ko'chaga qaragan devor
        float[] k = yaqinKocha(b.cx, b.cz);
        if (k != null) {
            float eng = -1e9f;
            for (int i = 0; i < n; i++) {
                int j = (i + 1) % n;
                float ex = b.p[j*2] - b.p[i*2], ez = b.p[j*2+1] - b.p[i*2+1], u = (float) Math.hypot(ex, ez);
                if (u < 3) continue;
                float nx = yuza > 0 ? ez / u : -ez / u, nz = yuza > 0 ? -ex / u : ex / u;
                float kx = k[0] - b.cx, kz = k[1] - b.cz, q = (float) Math.max(1, Math.hypot(kx, kz));
                float ball = (nx * kx + nz * kz) / q + Math.min(u, 10) * .01f;
                if (ball > eng) { eng = ball; old = i; }
            }
        }

        Devor d = new Devor();
        for (int i = 0; i < n; i++) {
            int j = (i + 1) % n;
            float x1 = b.p[j*2], z1 = b.p[j*2+1];
            d.x0 = b.p[i*2]; d.z0 = b.p[i*2+1];
            float u = (float) Math.hypot(x1 - d.x0, z1 - d.z0);
            if (u < .2f) continue;
            d.uz = u;
            d.dx = (x1 - d.x0) / u; d.dz = (z1 - d.z0) / u;
            d.nx = yuza > 0 ? d.dz : -d.dz; d.nz = yuza > 0 ? -d.dx : d.dx;
            d.tekis(t, 0, u, 0, b.h, 0, rang, 0);
            d.bort(t, 0, u, 0, .55f, .10f, tus(rang, .55f), 0);                      // poydevor
            d.bort(t, 0, u, b.h - .22f, b.h, .16f, tus(rang, 1.12f), 0);             // karniz
            if (dom) for (int q = 1; q < qavat; q++) d.bort(t, 0, u, q * qb - .07f, q * qb + .07f, .07f, tus(rang, .75f), 0);
            if (u < 2.4f) continue;
            float qadam = dom ? 2.9f : 2.7f;
            int soni = Math.max(1, (int) ((u - .6f) / qadam));
            float bosh = (u - soni * qadam) / 2 + qadam / 2;
            for (int q = 0; q < qavat; q++) {
                float y = q * qb;
                for (int m = 0; m < soni; m++) {
                    float s = bosh + m * qadam;
                    if (i == old && q == 0 && m == soni / 2) {                          // kirish
                        if (hovli) {
                            float yarim = Math.min(1.5f, u / 2 - .3f);
                            float[] dr = DARVOZA[tanlov / 3 % DARVOZA.length];
                            d.bort(t, s - yarim - .22f, s - yarim, 0, 2.8f, .25f, c(.9f,.88f,.82f), 0);
                            d.bort(t, s + yarim, s + yarim + .22f, 0, 2.8f, .25f, c(.9f,.88f,.82f), 0);
                            d.bort(t, s - yarim - .35f, s + yarim + .35f, 2.55f, 2.9f, .55f, tom, 0);
                            d.tekis(t, s - yarim, s + yarim, 0, 2.55f, .08f, dr, -1);
                            d.tekis(t, s - .03f, s + .03f, 0, 2.55f, .10f, tus(dr, .4f), 0);
                            for (int a = -1; a <= 1; a += 2) {
                                float mx = s + a * yarim / 2;
                                d.tekis(t, mx - yarim * .3f, mx + yarim * .3f, .35f, 1.15f, .10f, tus(dr, 1.35f), -1);
                                t.tort(d.n(mx, 1.45f, .11f), d.n(mx + .28f, 1.78f, .11f), d.n(mx, 2.11f, .11f), d.n(mx - .28f, 1.78f, .11f), c(.92f,.74f,.22f), -1);
                            }
                        } else {
                            d.tekis(t, s - 1, s + 1, 0, 2.4f, .06f, c(.28f,.16f,.08f), 0);
                            d.tekis(t, s - .8f, s - .08f, .9f, 2.1f, .08f, c(.12f,.2f,.3f), OYNA);
                            d.tekis(t, s + .08f, s + .8f, .9f, 2.1f, .08f, c(.12f,.2f,.3f), OYNA);
                            d.bort(t, s - 1.5f, s + 1.5f, 2.55f, 2.72f, 1.1f, c(.75f,.74f,.72f), 0);
                            d.bort(t, s - 1.3f, s + 1.3f, 0, .18f, .9f, c(.6f,.6f,.62f), 0);
                        }
                        continue;
                    }
                    if (dom && q == 0 && i == old && r.nextInt(3) == 0) {               // do'kon
                        float[] sv = TOM[r.nextInt(TOM.length)];
                        d.tekis(t, s - 1.2f, s + 1.2f, .2f, 2.3f, .06f, c(.14f,.24f,.34f), OYNA);
                        t.tort(d.n(s - 1.35f, 2.75f, .02f), d.n(s + 1.35f, 2.75f, .02f), d.n(s + 1.35f, 2.35f, 1.0f), d.n(s - 1.35f, 2.35f, 1.0f), sv, 0);
                        d.tekis(t, s - 1.35f, s + 1.35f, 2.18f, 2.36f, 1.0f, c(.96f,.95f,.9f), 0);
                        continue;
                    }
                    if (hovli && i == old && q == 0 && qavat == 1 && soni > 2 && Math.abs(m - soni / 2) == 0) continue;
                    oyna(t, d, s, y + .95f, dom ? 1.35f : 1.05f, Math.min(1.45f, qb - 1.35f), rom);
                    if (dom && q > 0 && (m + tanlov) % 3 == 0) {                        // balkon
                        float[] br = r.nextBoolean() ? c(.88f,.86f,.82f) : TOM[r.nextInt(TOM.length)];
                        d.bort(t, s - 1.2f, s + 1.2f, y + .12f, y + .24f, .95f, c(.70f,.69f,.66f), 0);
                        d.bort(t, s - 1.2f, s + 1.2f, y + .24f, y + 1.15f, .93f, br, 0);
                        d.bort(t, s - 1.25f, s + 1.25f, y + 1.15f, y + 1.22f, 1.0f, c(.25f,.26f,.3f), -1);
                    } else if (dom && q > 0 && r.nextInt(6) == 0) {
                        d.bort(t, s + .82f, s + 1.35f, y + .45f, y + .82f, .28f, c(.93f,.94f,.95f), -1);  // konditsioner
                    }
                }
            }
        }

        if (hovli) qiyaTom(t, b, tom, yuza, r);
        else {
            for (int i = 0; i < b.tri.length; i += 3) {
                int a = b.tri[i], e = b.tri[i + 1], f = b.tri[i + 2];
                t.uch(new float[]{b.p[a*2], b.h, b.p[a*2+1]}, new float[]{b.p[e*2], b.h, b.p[e*2+1]}, new float[]{b.p[f*2], b.h, b.p[f*2+1]}, c(.38f,.38f,.41f), 0);
            }
            for (int i = 0; i < n; i++) {
                int j = (i + 1) % n;
                t.tort(new float[]{b.p[i*2], b.h, b.p[i*2+1]}, new float[]{b.p[j*2], b.h, b.p[j*2+1]},
                        new float[]{b.p[j*2], b.h + .7f, b.p[j*2+1]}, new float[]{b.p[i*2], b.h + .7f, b.p[i*2+1]}, tus(tom, .9f), 0);
            }
            if (dom) for (int i = 0; i < 3; i++)
                t.quti(b.cx + (r.nextFloat() - .5f) * 5, b.h, b.cz + (r.nextFloat() - .5f) * 5, 1.2f, .9f, 1.2f, .85f, c(.62f,.62f,.66f), -1);
        }
    }

    /** chetlari chiqib turgan qiya tom va mo'ri */
    private void qiyaTom(Tor t, Dunyo.Bino b, float[] tom, float yuza, Random r) {
        int n = b.p.length / 2;
        float ux = 1, uz = 0, m = 0;
        for (int i = 0; i < n; i++) {
            int j = (i + 1) % n;
            float ex = b.p[j*2] - b.p[i*2], ez = b.p[j*2+1] - b.p[i*2+1], u = (float) Math.hypot(ex, ez);
            if (u > m) { m = u; ux = ex / u; uz = ez / u; }
        }
        float a0 = 1e9f, a1 = -1e9f, c0 = 1e9f, c1 = -1e9f;
        for (int i = 0; i < n; i++) {
            float x = b.p[i*2] - b.cx, z = b.p[i*2+1] - b.cz, a = x * ux + z * uz, q = -x * uz + z * ux;
            a0 = Math.min(a0, a); a1 = Math.max(a1, a); c0 = Math.min(c0, q); c1 = Math.max(c1, q);
        }
        float eni = c1 - c0, orta = (a0 + a1) / 2, yon = (c0 + c1) / 2;
        float yarim = Math.max(0, (a1 - a0 - eni * .6f) / 2), h = Math.max(.9f, Math.min(2.6f, eni * .24f));
        float[] r0 = {b.cx + (orta - yarim) * ux - yon * uz, b.h + h, b.cz + (orta - yarim) * uz + yon * ux};
        float[] r1 = {b.cx + (orta + yarim) * ux - yon * uz, b.h + h, b.cz + (orta + yarim) * uz + yon * ux};
        float[][] e = new float[n][], q = new float[n][];
        for (int i = 0; i < n; i++) {
            float x = b.p[i*2] - b.cx, z = b.p[i*2+1] - b.cz, u = (float) Math.max(.1, Math.hypot(x, z));
            e[i] = new float[]{b.p[i*2] + x / u * .55f, b.h - .05f, b.p[i*2+1] + z / u * .55f};
            q[i] = x * ux + z * uz < orta ? r0 : r1;
        }
        for (int i = 0; i < n; i++) {
            int j = (i + 1) % n;
            float[] rr = (i & 1) == 0 ? tom : tus(tom, .88f);
            t.uch(e[i], e[j], q[j], rr, 0);
            if (q[i] != q[j]) t.uch(e[i], q[j], q[i], rr, 0);
            t.tort(new float[]{e[i][0], e[i][1] - .14f, e[i][2]}, new float[]{e[j][0], e[j][1] - .14f, e[j][2]}, e[j], e[i], tus(tom, .6f), 0);
        }
        t.quti((r0[0] + r1[0]) / 2 + (r.nextFloat() - .5f), b.h + h * .5f, (r0[2] + r1[2]) / 2, .45f, h * .5f + .65f, .45f, 1, c(.55f,.25f,.18f), 0);
    }

    // ---------- daraxt ----------
    /** tana va shoxlar t ga, barglar barg ga: fasl bo'yicha barg rangi o'zgaradi */
    static void daraxt(Tor t, Tor barg, float x, float z, float s, Random r) {
        if (r.nextInt(3) == 0) {                                   // archa: qishda ham yashil
            Shakl.naycha(t, x, z, new float[][]{{0, .2f*s, .2f*s}, {1.2f*s, .18f*s, .18f*s}}, c(.32f,.22f,.14f), 0, 6);
            for (int i = 0; i < 4; i++) {
                float y = (.9f + i * .95f) * s, q = (1.55f - i * .3f) * s;
                Shakl.naycha(t, x, z, new float[][]{{y, q, q}, {y + 1.5f*s, q*.12f, q*.12f}}, c(.07f,.30f + i * .025f,.17f), 0, 9);
            }
            return;
        }
        Shakl.naycha(t, x, z, new float[][]{{0, .24f*s, .24f*s}, {1.1f*s, .19f*s, .19f*s}}, c(.94f,.94f,.90f), 0, 6);   // oqlangan
        Shakl.naycha(t, x, z, new float[][]{{1.1f*s, .19f*s, .19f*s}, {3.0f*s, .12f*s, .12f*s}}, c(.32f,.22f,.14f), 0, 6);
        for (int i = 0; i < 4; i++) {
            double a = i * 1.57 + r.nextFloat();
            float y0 = (2.2f + i * .25f) * s, ex = x + (float) Math.cos(a) * 1.5f * s, ez = z + (float) Math.sin(a) * 1.5f * s, y1 = y0 + (1.1f + r.nextFloat()) * s;
            float w = .07f * s;
            t.tort(new float[]{x - w, y0, z}, new float[]{x + w, y0, z}, new float[]{ex + w * .3f, y1, ez}, new float[]{ex - w * .3f, y1, ez}, c(.32f,.22f,.14f), 0);
            t.tort(new float[]{x, y0, z - w}, new float[]{x, y0, z + w}, new float[]{ex, y1, ez + w * .3f}, new float[]{ex, y1, ez - w * .3f}, c(.32f,.22f,.14f), 0);
            for (int k = -1; k <= 1; k += 2) {
                float sx = ex + (float) Math.cos(a + k) * .8f * s, sz = ez + (float) Math.sin(a + k) * .8f * s;
                t.tort(new float[]{ex - w * .3f, y1 - .4f * s, ez}, new float[]{ex + w * .3f, y1 - .4f * s, ez}, new float[]{sx + w * .1f, y1 + .5f * s, sz}, new float[]{sx - w * .1f, y1 + .5f * s, sz}, c(.32f,.22f,.14f), 0);
            }
            to_p(barg, ex, y1, ez, (.9f + r.nextFloat() * .4f) * s, .8f + r.nextFloat() * .4f);
        }
        to_p(barg, x, 4.6f * s, z, 1.35f * s, 1);
    }

    private static void to_p(Tor t, float x, float y, float z, float q, float och) {
        Shakl.naycha(t, x, z, new float[][]{{y - q*.75f, .05f, .05f}, {y - q*.25f, q, q}, {y + q*.45f, q*.8f, q*.8f}, {y + q*.85f, .05f, .05f}},
                c(och, och, och), -.15f, 6);
    }
}
