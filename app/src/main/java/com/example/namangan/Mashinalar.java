package com.example.namangan;

import static com.example.namangan.Shakl.c;
import com.example.namangan.Shakl.Tor;

/** O'zbekistonda ko'p uchraydigan mashinalar: har birining yon ko'rinishi alohida. */
class Mashinalar {
    static final String[] NOMI = {"Cobalt", "Nexia 3", "Gentra", "Spark", "Matiz", "Damas", "Malibu 2", "Tracker"};
    static final float[][] RANG = {{.90f,.91f,.93f}, {.05f,.05f,.07f}, {.52f,.55f,.60f}, {.60f,.03f,.05f}, {.05f,.18f,.52f}, {.72f,.60f,.38f}};
    static final String[] RANG_NOMI = {"Oq", "Qora", "Kumush", "Qizil", "Ko'k", "Tilla"};
    // uzunlik, eni
    private static final float[][] O = {{4.48f,1.74f}, {4.35f,1.69f}, {4.52f,1.74f}, {3.64f,1.60f}, {3.50f,1.52f}, {3.40f,1.46f}, {4.92f,1.86f}, {4.28f,1.80f}};
    // kuzov tepa chizig'i: {z/uzunlik, balandlik}, orqadan oldga
    private static final float[][][] PAST = {
            {{-.5f,.86f}, {-.47f,1.05f}, {-.30f,1.08f}, {.22f,.99f}, {.40f,.88f}, {.47f,.80f}, {.5f,.64f}},
            {{-.5f,.82f}, {-.46f,1.00f}, {-.30f,1.03f}, {.23f,.94f}, {.42f,.82f}, {.5f,.62f}},
            {{-.5f,.84f}, {-.45f,1.00f}, {-.28f,1.01f}, {.22f,.92f}, {.40f,.80f}, {.48f,.70f}, {.5f,.56f}},
            {{-.5f,.80f}, {-.47f,1.06f}, {.24f,1.00f}, {.40f,.90f}, {.48f,.76f}, {.5f,.58f}},
            {{-.5f,.74f}, {-.46f,1.00f}, {.26f,.96f}, {.40f,.86f}, {.48f,.70f}, {.5f,.54f}},
            {{-.5f,1.06f}, {.40f,1.04f}, {.46f,.98f}, {.5f,.80f}},
            {{-.5f,.84f}, {-.47f,1.00f}, {-.34f,1.05f}, {.22f,.96f}, {.42f,.84f}, {.48f,.74f}, {.5f,.58f}},
            {{-.5f,1.04f}, {-.46f,1.16f}, {.22f,1.10f}, {.40f,1.00f}, {.48f,.86f}, {.5f,.70f}}};
    // salon: orqa tub, orqa tom, old tom, old tub (z/uzunlik) va tom balandligi
    private static final float[][] SALON = {
            {-.34f,-.20f,.07f,.24f,1.54f}, {-.33f,-.19f,.06f,.24f,1.48f}, {-.34f,-.18f,.05f,.24f,1.45f}, {-.485f,-.40f,.06f,.26f,1.54f},
            {-.49f,-.40f,.07f,.29f,1.52f}, {-.495f,-.48f,.34f,.45f,1.92f}, {-.38f,-.17f,.07f,.27f,1.48f}, {-.48f,-.38f,.06f,.25f,1.68f}};

    static float radius(int m) { return m == 5 ? .27f : m == 4 || m == 3 ? .30f : m == 7 ? .37f : .34f; }
    static float uzun(int m) { return O[m][0]; }
    static float eni(int m) { return O[m][1]; }

    private static float tepa(int m, float z) {
        float[][] p = PAST[m];
        for (int i = 0; i + 1 < p.length; i++)
            if (z <= p[i + 1][0]) return p[i][1] + (p[i + 1][1] - p[i][1]) * Math.max(0, z - p[i][0]) / (p[i + 1][0] - p[i][0]);
        return p[p.length - 1][1];
    }

    /** pastki chiziq: g'ildirak ustida yoy */
    private static float tub(int m, float z) {
        float L = O[m][0], r = radius(m) * 1.22f, y = .24f;
        for (int s = -1; s <= 1; s += 2) {
            float d = z * L - s * .31f * L;
            if (Math.abs(d) < r) y = Math.max(y, radius(m) + (float) Math.sqrt(r * r - d * d));
        }
        return y;
    }

    private static float[] v(float x, float y, float z) { return new float[]{x, y, z}; }

    static Tor yasa(int m, int rang) {
        float L = O[m][0], w = O[m][1] / 2;
        float[] r = RANG[rang], oyna = c(.07f,.12f,.20f), qora = c(.035f,.035f,.04f), xrom = c(.80f,.82f,.86f);
        Tor t = new Tor();
        int n = 44;
        float[][] eski = null;
        for (int i = 0; i <= n; i++) {                       // kuzov kesimlari
            float z = -.5f + (float) i / n, uch = Math.max(0, Math.abs(z) - .38f) / .12f;
            float k = w * (1 - .16f * uch * uch), yt = tepa(m, z), yb = Math.min(tub(m, z), yt - .12f), zz = z * L;
            float[][] q = {v(k * .93f, yb, zz), v(k, yb + .09f, zz), v(k * 1.005f, yt - .16f, zz), v(k * .93f, yt - .02f, zz), v(k * .55f, yt + .025f, zz)};
            if (eski != null) {
                for (int j = 0; j < 4; j++) {
                    float[] rg = j == 0 && m == 7 ? qora : r;
                    t.tort(eski[j], eski[j + 1], q[j + 1], q[j], rg, -1);
                    t.tort(v(-q[j][0], q[j][1], q[j][2]), v(-q[j + 1][0], q[j + 1][1], q[j + 1][2]), v(-eski[j + 1][0], eski[j + 1][1], eski[j + 1][2]), v(-eski[j][0], eski[j][1], eski[j][2]), rg, -1);
                }
                t.tort(eski[4], v(-eski[4][0], eski[4][1], eski[4][2]), v(-q[4][0], q[4][1], q[4][2]), q[4], r, -1);
                t.tort(v(eski[0][0], eski[0][1], eski[0][2]), q[0], v(-q[0][0], q[0][1], q[0][2]), v(-eski[0][0], eski[0][1], eski[0][2]), qora, 0);
            }
            if (i == 0 || i == n) {                          // old va orqa devor
                for (int j = 0; j < 4; j++) t.tort(q[j], q[j + 1], v(-q[j + 1][0], q[j + 1][1], q[j + 1][2]), v(-q[j][0], q[j][1], q[j][2]), r, -1);
            }
            eski = q;
        }
        float[] s = SALON[m];
        float h = s[4], z0 = s[0] * L, z1 = s[1] * L, z2 = s[2] * L, z3 = s[3] * L;
        float y0 = tepa(m, s[0]) - .02f, y3 = tepa(m, s[3]) - .02f;
        float a = w * .90f, b = w * .74f;
        t.tort(v(-a, y0, z0), v(a, y0, z0), v(b, h, z1), v(-b, h, z1), oyna, -1);                 // orqa oyna
        t.tort(v(a, y3, z3), v(-a, y3, z3), v(-b, h, z2), v(b, h, z2), oyna, -1);                  // old oyna
        t.tort(v(-b, h, z1), v(b, h, z1), v(b, h + .035f, (z1 + z2) / 2), v(-b, h + .035f, (z1 + z2) / 2), r, -1);
        t.tort(v(-b, h + .035f, (z1 + z2) / 2), v(b, h + .035f, (z1 + z2) / 2), v(b, h, z2), v(-b, h, z2), r, -1);
        for (int y = -1; y <= 1; y += 2) {
            t.tort(v(y * a, y0, z0), v(y * a, y3, z3), v(y * b, h, z2), v(y * b, h, z1), oyna, -1);
            ustun(t, y * a, y0, z0, y * b, h, z1, m == 5 ? .16f : .20f, r);                       // orqa ustun
            ustun(t, y * a, y3, z3, y * b, h, z2, .07f, r);
            float orta = (z1 + z2) / 2 - .05f;
            ustun(t, y * a, tepa(m, orta / L) - .02f, orta, y * b, h, orta, .09f, qora);
            ustun(t, y * b, h, z1, y * b, h + .001f, z2, .06f, r);
            if (m == 5) ustun(t, y * a, y0, z0 * .45f, y * b, h, z0 * .45f, .09f, r);
            t.quti(y * (w + .06f), y3 - .02f, z3 - .12f, .20f, .13f, .16f, .75f, r, -1);          // ko'zgu
            t.quti(y * w * .88f, y3 - .04f, z3 - .13f, .22f, .05f, .07f, 1, qora, 0);
            t.quti(y * w * 1.0f, tepa(m, orta / L) - .20f, orta - .18f, .03f, .04f, .18f, 1, xrom, -1);
            t.quti(y * w * 1.002f, .42f, 0, .02f, .06f, L * .34f, 1, qora, 0);                    // yon molding
            float fy = tepa(m, .49f) - .13f;
            t.quti(y * w * .56f, fy, L * .493f, m == 4 ? .22f : .40f, m == 4 ? .20f : .12f, .07f, .85f, c(1,.97f,.85f), 1);
            t.quti(y * w * .62f, tepa(m, -.49f) - .17f, -L * .498f, m == 5 || m == 3 || m == 7 ? .16f : .40f, m == 5 || m == 3 || m == 7 ? .36f : .14f, .06f, 1, c(1,.06f,.04f), .85f);
            if (m == 7 || m == 5) t.quti(y * b * .92f, h + .03f, (z1 + z2) / 2, .06f, .07f, Math.abs(z2 - z1) * .9f, 1, qora, 0);
        }
        float yf = tepa(m, .5f);
        t.quti(0, yf - .14f, L * .498f, w * .72f, .16f, .04f, .9f, qora, -1);                     // panjara
        t.quti(0, yf - .09f, L * .504f, w * .68f, .02f, .02f, 1, xrom, -1);
        t.quti(0, yf - .01f, L * .497f, .13f, .055f, .03f, 1, c(.96f,.74f,.12f), .4f);            // belgi
        t.quti(0, .27f, L * .49f, w * 1.55f, .16f, .10f, .95f, m == 7 ? qora : r, -1);
        t.quti(0, .27f, -L * .49f, w * 1.6f, .18f, .10f, .95f, qora, 0);
        for (int e = -1; e <= 1; e += 2) {                                                        // davlat raqami
            float zz = e * (.507f * L + .05f);
            t.quti(0, .44f, zz, .52f, .12f, .015f, 1, c(.96f,.97f,.98f), .5f);
            t.quti(-e * .04f, .475f, zz + e * .009f, .30f, .05f, .004f, 1, qora, 0);
            t.quti(e * .19f, .465f, zz + e * .009f, .08f, .075f, .004f, 1, qora, 0);
        }
        return t.tayyor();
    }

    /** ikki uchi orasidagi yo'g'on chiziq (oyna ustunlari) */
    private static void ustun(Tor t, float x0, float y0, float z0, float x1, float y1, float z1, float en, float[] r) {
        float x2 = x0 * 1.012f, x3 = x1 * 1.012f;
        float dz = Math.abs(z1 - z0) > Math.abs(y1 - y0) ? 0 : en / 2, dy = dz == 0 ? en / 2 : 0;
        t.tort(v(x2, y0 - dy, z0 - dz), v(x2, y0 + dy, z0 + dz), v(x3, y1 + dy, z1 + dz), v(x3, y1 - dy, z1 - dz), r, -1);
    }

    /** g'ildirak (o'qi x), radiusi 1 */
    static Tor gildirak() {
        Tor w = new Tor();
        float[] qora = c(.035f,.035f,.04f), disk = c(.80f,.82f,.86f), ich = c(.25f,.26f,.29f);
        int n = 24;
        for (int i = 0; i < n; i++) {
            double a = i * Math.PI * 2 / n, b = (i + 1) * Math.PI * 2 / n;
            float y1 = (float) Math.cos(a), z1 = (float) Math.sin(a), y2 = (float) Math.cos(b), z2 = (float) Math.sin(b);
            w.tort(c(-.3f,y1,z1), c(.3f,y1,z1), c(.3f,y2,z2), c(-.3f,y2,z2), qora, 0);
            for (int s = -1; s <= 1; s += 2) {
                w.tort(c(s*.3f,y1,z1), c(s*.3f,y2,z2), c(s*.34f,y2*.68f,z2*.68f), c(s*.34f,y1*.68f,z1*.68f), qora, 0);
                w.tort(c(s*.34f,y1*.68f,z1*.68f), c(s*.34f,y2*.68f,z2*.68f), c(s*.35f,y2*.56f,z2*.56f), c(s*.35f,y1*.56f,z1*.56f), disk, -1);
                w.tort(c(s*.35f,y1*.56f,z1*.56f), c(s*.35f,y2*.56f,z2*.56f), c(s*.35f,y2*.18f,z2*.18f), c(s*.35f,y1*.18f,z1*.18f), i % 5 < 2 ? ich : disk, -1);
                w.uch(c(s*.39f,0,0), c(s*.35f,y1*.18f,z1*.18f), c(s*.35f,y2*.18f,z2*.18f), disk, -1);
            }
        }
        return w.tayyor();
    }
}
