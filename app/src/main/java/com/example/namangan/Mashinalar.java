package com.example.namangan;

import static com.example.namangan.Shakl.c;
import com.example.namangan.Shakl.Tor;

/** O'zbekistonda ko'p uchraydigan mashinalar shakli. */
class Mashinalar {
    static final String[] NOMI = {"Cobalt", "Nexia 3", "Gentra", "Spark", "Matiz", "Damas", "Malibu 2", "Tracker"};
    static final float[][] RANG = {{.90f,.91f,.93f}, {.07f,.07f,.09f}, {.55f,.57f,.60f}, {.55f,.04f,.06f}, {.06f,.18f,.45f}, {.70f,.60f,.42f}};
    // uzunlik, eni, kapot, belbog', tom, salon orqasi, tom orqasi, tom oldi, salon oldi (z, uzunlikka nisbatan)
    private static final float[][] O = {
            {4.48f, 1.74f, .86f, 1.02f, 1.51f, -.34f, -.20f, .06f, .24f},
            {4.35f, 1.69f, .84f, 1.00f, 1.47f, -.33f, -.19f, .06f, .24f},
            {4.52f, 1.74f, .82f, .98f, 1.45f, -.33f, -.19f, .05f, .24f},
            {3.64f, 1.60f, .88f, 1.04f, 1.52f, -.48f, -.40f, .06f, .28f},
            {3.50f, 1.50f, .86f, 1.00f, 1.50f, -.48f, -.40f, .08f, .30f},
            {3.30f, 1.42f, 1.00f, 1.10f, 1.92f, -.49f, -.47f, .30f, .44f},
            {4.92f, 1.86f, .86f, 1.02f, 1.46f, -.36f, -.19f, .06f, .26f},
            {4.28f, 1.80f, .98f, 1.14f, 1.63f, -.47f, -.38f, .07f, .27f}};

    static float radius(int m) { return m == 5 ? .28f : m == 4 || m == 3 ? .30f : .35f; }
    static float uzun(int m) { return O[m][0]; }
    static float eni(int m) { return O[m][1]; }

    static Tor yasa(int m, int rang) {
        float[] s = O[m], r = RANG[rang], oyna = c(.09f,.14f,.22f), qora = c(.04f,.04f,.05f), xrom = c(.75f,.77f,.8f);
        float L = s[0], w = s[1] / 2, kapot = s[2], bel = s[3], tom = s[4];
        Tor t = new Tor();
        Shakl.kuzov(t, new float[][]{{-.50f*L, w*.78f, .38f, bel*.92f}, {-.46f*L, w*.97f, .28f, bel}, {-.30f*L, w, .24f, bel+.03f},
                {0, w*.99f, .24f, bel}, {.26f*L, w*.99f, .24f, bel-.04f}, {.40f*L, w*.95f, .26f, kapot}, {.47f*L, w*.86f, .30f, kapot-.10f},
                {.50f*L, w*.62f, .38f, kapot-.22f}}, r, -1);
        Shakl.kuzov(t, new float[][]{{s[5]*L, w*.80f, bel-.08f, bel+.05f}, {s[6]*L, w*.84f, bel-.08f, tom-.06f}, {(s[6]+s[7])/2*L, w*.84f, bel-.08f, tom},
                {s[7]*L, w*.82f, bel-.08f, tom-.07f}, {s[8]*L, w*.76f, bel-.10f, bel+.02f}}, oyna, -1);
        Shakl.kuzov(t, new float[][]{{(s[6]-.01f)*L, w*.70f, tom-.11f, tom-.02f}, {(s[6]+s[7])/2*L, w*.76f, tom-.07f, tom+.045f}, {(s[7]+.01f)*L, w*.68f, tom-.13f, tom-.04f}}, r, -1);
        float orta = (s[6] + s[7]) / 2 * L;
        for (int y = -1; y <= 1; y += 2) {
            t.quti(y*w*.83f, bel-.02f, orta, .07f, tom-bel-.05f, .11f, 1, r, -1);                 // o'rta ustun
            t.quti(y*(w+.09f), bel-.02f, s[8]*L-.12f, .22f, .14f, .18f, .8f, r, -1);             // ko'zgu
            t.quti(y*w*.985f, bel-.20f, orta-.22f, .03f, .045f, .2f, 1, xrom, -1);                // tutqich
            t.quti(y*w*.62f, kapot-.27f, .495f*L, .34f, .13f, .06f, 1, c(1,.97f,.86f), 1);        // fara
            t.quti(y*w*.66f, bel-.24f, -.497f*L, .34f, .15f, .06f, 1, c(1,.08f,.05f), .8f);       // stop
            for (int z = -1; z <= 1; z += 2) t.quti(y*(w-.07f), .22f, z*.31f*L, .18f, radius(m)*1.75f, radius(m)*2.5f, .7f, qora, 0);
        }
        t.quti(0, kapot-.30f, .497f*L, w*.75f, .15f, .05f, 1, qora, -1);                          // panjara
        t.quti(0, kapot-.235f, .502f*L, .14f, .05f, .04f, 1, c(.95f,.75f,.15f), .4f);             // belgi
        t.quti(0, .30f, .485f*L, w*1.6f, .14f, .12f, 1, qora, 0);
        t.quti(0, .30f, -.487f*L, w*1.7f, .16f, .12f, 1, qora, 0);
        for (int z = -1; z <= 1; z += 2) {                                                        // davlat raqami
            float zz = z * (.51f * L);
            t.quti(0, .46f, zz, .52f, .13f, .02f, 1, c(.96f,.97f,.98f), .7f);
            t.quti(z * .19f, .475f, zz + z*.012f, .08f, .09f, .01f, 1, qora, 0);
            t.quti(-z * .05f, .49f, zz + z*.012f, .28f, .06f, .01f, 1, qora, 0);
        }
        return t.tayyor();
    }

    /** g'ildirak (o'qi x), radiusi 1 */
    static Tor gildirak() {
        Tor w = new Tor();
        float[] qora = c(.05f,.05f,.06f), disk = c(.78f,.8f,.83f);
        int n = 20;
        for (int i = 0; i < n; i++) {
            double a = i * Math.PI * 2 / n, b = (i + 1) * Math.PI * 2 / n;
            float y1 = (float) Math.cos(a), z1 = (float) Math.sin(a), y2 = (float) Math.cos(b), z2 = (float) Math.sin(b);
            w.tort(c(-.32f,y1,z1), c(.32f,y1,z1), c(.32f,y2,z2), c(-.32f,y2,z2), qora, 0);
            for (int s = -1; s <= 1; s += 2) {
                w.tort(c(s*.32f,y1,z1), c(s*.32f,y2,z2), c(s*.34f,y2*.66f,z2*.66f), c(s*.34f,y1*.66f,z1*.66f), qora, 0);
                w.uch(c(s*.38f,0,0), c(s*.34f,y1*.66f,z1*.66f), c(s*.34f,y2*.66f,z2*.66f), i % 4 == 0 ? qora : disk, -1);
            }
        }
        return w.tayyor();
    }
}
