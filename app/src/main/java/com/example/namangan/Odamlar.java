package com.example.namangan;

import static com.example.namangan.Shakl.c;
import com.example.namangan.Shakl.Tor;

/** Odam modellari: tana, bosh, qo'l (yelka+bilak) va oyoq (son+boldir). */
class Odamlar {
    static final int TUR = 8, MILITSIYA = 7;

    static class Tur {
        Tor tana, bosh, yelka, bilak, son, boldir;
        float boy = 1;
    }

    private static final float[][] USTKI = {{.14f,.30f,.62f}, {.07f,.22f,.38f}, {.85f,.12f,.35f}, {.42f,.12f,.16f}, {.20f,.55f,.38f}, {.95f,.72f,.15f}, {.20f,.20f,.22f}, {.72f,.92f,.08f}};
    private static final float[][] SHIM = {{.10f,.12f,.18f}, {.13f,.12f,.12f}, {.15f,.10f,.25f}, {.10f,.10f,.12f}, {.18f,.25f,.40f}, {.20f,.22f,.28f}, {.25f,.22f,.18f}, {.07f,.09f,.20f}};

    private static Tor tor() { return new Tor(); }

    static Tur yasa(int k) {
        Tur t = new Tur();
        float[] u = USTKI[k], sh = SHIM[k], teri = c(.86f,.63f,.47f), qora = c(.06f,.05f,.05f), oq = c(.95f,.95f,.93f), soch = k == 6 ? c(.75f,.75f,.76f) : c(.09f,.06f,.04f);
        boolean ayol = k == 2 || k == 3, chopon = k == 1 || k == 6;
        t.boy = k == 5 ? .72f : ayol ? .94f : 1;

        Tor b = tor();                                   // tana: kalta koordinata (yer = 0)
        Shakl.naycha(b, 0, 0, new float[][]{{.90f, .17f, .115f}, {1.02f, .165f, .11f}, {1.20f, .18f, .12f}, {1.36f, .215f, .13f}, {1.45f, .215f, .12f}, {1.52f, .13f, .09f}, {1.55f, .055f, .055f}}, u, 0, 14);
        if (ayol) Shakl.naycha(b, 0, 0, new float[][]{{.48f, .30f, .24f}, {.75f, .24f, .19f}, {1.02f, .165f, .11f}}, u, 0, 16);
        if (chopon) {
            Shakl.naycha(b, 0, 0, new float[][]{{.55f, .24f, .18f}, {.92f, .19f, .13f}}, u, 0, 14);
            for (int s = -1; s <= 1; s++) b.quti(s * .10f, .60f, s == 0 ? .165f : .148f, .03f, .85f, .012f, 1, s == 0 ? c(.85f,.70f,.25f) : oq, 0);
            Shakl.naycha(b, 0, 0, new float[][]{{1.00f, .19f, .135f}, {1.09f, .19f, .135f}}, c(.85f,.15f,.12f), 0, 14);   // belbog'
        } else if (k == 2) {
            for (int i = 0; i < 6; i++)                    // atlas naqsh
                b.quti(-.17f + i * .068f, .55f + (i % 2) * .12f, .20f - (i % 2) * .02f, .045f, .34f, .02f, .4f, i % 2 == 0 ? c(.98f,.85f,.15f) : c(.1f,.6f,.55f), 0);
        } else if (k == 7) {
            b.quti(0, 1.18f, .128f, .34f, .07f, .01f, 1, oq, .35f);
            b.quti(.09f, 1.34f, .132f, .07f, .08f, .01f, 1, c(.9f,.75f,.2f), -1);
            b.quti(0, .98f, 0, .36f, .07f, .24f, 1, qora, 0);
        } else if (k == 0) {
            b.quti(0, 1.22f, .122f, .09f, .28f, .012f, 1.5f, oq, 0);
            b.quti(0, 1.22f, .131f, .035f, .26f, .008f, 1, c(.6f,.08f,.1f), 0);
        } else if (!ayol) b.quti(0, .93f, 0, .35f, .06f, .235f, 1, qora, 0);
        Shakl.naycha(b, 0, 0, new float[][]{{1.52f, .055f, .055f}, {1.62f, .05f, .05f}}, teri, 0, 10);
        t.tana = b.tayyor();

        b = tor();                                       // bosh
        Shakl.naycha(b, 0, .005f, new float[][]{{1.59f, .035f, .045f}, {1.63f, .085f, .09f}, {1.70f, .11f, .115f}, {1.78f, .112f, .118f}, {1.84f, .09f, .10f}, {1.875f, .02f, .02f}}, teri, 0, 16);
        Shakl.naycha(b, 0, -.02f, new float[][]{{1.70f, .105f, .10f}, {1.78f, .122f, .125f}, {1.85f, .108f, .11f}, {1.90f, .05f, .05f}, {1.91f, .005f, .005f}}, soch, 0, 14);
        for (int s = -1; s <= 1; s += 2) {
            b.quti(s * .042f, 1.735f, .115f, .032f, .020f, .008f, 1, oq, 0);
            b.quti(s * .042f, 1.737f, .121f, .014f, .016f, .004f, 1, qora, 0);
            b.quti(s * .044f, 1.768f, .117f, .045f, .010f, .008f, 1, soch, 0);
            b.quti(s * .115f, 1.70f, 0, .02f, .05f, .035f, 1, teri, 0);
        }
        b.quti(0, 1.685f, .117f, .028f, .05f, .03f, .5f, c(.80f,.56f,.42f), 0);
        b.quti(0, 1.645f, .108f, .05f, .012f, .01f, 1, c(.60f,.25f,.22f), 0);
        if (ayol) {                                      // ro'mol
            float[] ro = k == 2 ? c(.15f,.62f,.70f) : c(.92f,.86f,.70f);
            Shakl.naycha(b, 0, -.028f, new float[][]{{1.58f, .14f, .09f}, {1.72f, .135f, .115f}, {1.82f, .13f, .14f}, {1.90f, .085f, .095f}, {1.93f, .005f, .005f}}, ro, 0, 14);
            b.quti(0, 1.83f, .085f, .17f, .035f, .04f, .8f, ro, 0);
        } else if (k == 1 || k == 6) {                   // do'ppi
            Shakl.naycha(b, 0, -.01f, new float[][]{{1.84f, .115f, .12f}, {1.89f, .10f, .105f}, {1.935f, .05f, .055f}, {1.945f, .005f, .005f}}, qora, 0, 4);
            Shakl.naycha(b, 0, -.01f, new float[][]{{1.845f, .121f, .126f}, {1.863f, .121f, .126f}}, oq, 0, 4);
        } else if (k == 7) {
            Shakl.naycha(b, 0, -.01f, new float[][]{{1.83f, .125f, .13f}, {1.88f, .15f, .155f}, {1.93f, .10f, .11f}, {1.935f, .005f, .005f}}, SHIM[7], 0, 14);
            b.quti(0, 1.825f, .13f, .17f, .018f, .08f, .7f, qora, -1);
        }
        if (k == 6) Shakl.naycha(b, 0, .05f, new float[][]{{1.52f, .01f, .01f}, {1.60f, .06f, .05f}, {1.655f, .085f, .07f}}, soch, 0, 10);   // soqol
        t.bosh = b.tayyor();

        float[] yeng = k == 7 ? u : ayol || chopon ? u : k == 5 ? u : Uy.tus(u, .92f);
        b = tor();
        Shakl.naycha(b, 0, 0, new float[][]{{-.31f, .048f, .048f}, {-.06f, .062f, .062f}, {.02f, .055f, .055f}, {.05f, .01f, .01f}}, yeng, 0, 9);
        t.yelka = b.tayyor();
        b = tor();
        Shakl.naycha(b, 0, 0, new float[][]{{-.27f, .033f, .033f}, {0, .048f, .048f}, {.03f, .01f, .01f}}, yeng, 0, 9);
        Shakl.naycha(b, 0, 0, new float[][]{{-.37f, .015f, .01f}, {-.33f, .038f, .022f}, {-.27f, .03f, .025f}}, teri, 0, 8);
        t.bilak = b.tayyor();
        b = tor();
        float[] son = ayol ? c(.75f,.55f,.45f) : sh;
        Shakl.naycha(b, 0, 0, new float[][]{{-.46f, .065f, .07f}, {0, .095f, .10f}, {.05f, .02f, .02f}}, son, 0, 10);
        t.son = b.tayyor();
        b = tor();
        Shakl.naycha(b, 0, 0, new float[][]{{-.40f, .045f, .048f}, {0, .065f, .07f}, {.03f, .02f, .02f}}, son, 0, 10);
        b.quti(0, -.48f, .05f, .12f, .09f, .25f, .82f, k == 2 ? c(.4f,.08f,.08f) : qora, -1);
        t.boldir = b.tayyor();
        return t;
    }
}
