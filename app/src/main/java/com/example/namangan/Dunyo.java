package com.example.namangan;

import java.io.DataInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.HashMap;

/** Namangan markazi: OpenStreetMap ko'chalari, binolari va joylari. (c) OpenStreetMap contributors */
class Dunyo {
    static class Yol { int k; float[] p; }                       // k: 0 katta, 1 ko'cha, 2 yo'lak, 3 anhor
    static class Bino { int tur, maxsus = -1; float h, cx, cz; float[] p; int[] tri; }
    static class Yer { int tur; float[] p; int[] tri; }
    static class Joy { String nomi; float x, z; }
    static class Nuqta {
        final float x, z;
        final String nomi;
        final int amal;
        Nuqta(float x, float z, String nomi, int amal) { this.x = x; this.z = z; this.nomi = nomi; this.amal = amal; }
    }

    static final float CHEGARA = 1220;
    static final int CHIQ = 10, UXLA = 11, KIYIM = 12, OLMA_OL = 13, OSH = 14, OVQAT = 15, YETKAZ = 16, OLMA_SOT = 17,
            TARIX = 18, MASHINA_OL = 19, POYGA = 20, SAVOL = 21, TOZALA = 22, NON = 23, CHARXPALAK = 24, FAVVORA = 25;
    static final String[] XONA = {"UYINGIZ", "CHORSU BOZORI", "CHOYXONA", "MULLA QIRG'IZ MADRASASI", "AVTOSALON", "UNIVERSITET", "HOKIMIYAT"};
    static final String[] JOY = {"Uyingiz", "Chorsu bozori", "Choyxona", "Mulla Qirg'iz madrasasi", "Avtosalon", "Universitet",
            "Hokimiyat", "Bobur bog'i", "Xo'ja Amin maqbarasi", "Navoiy teatri"};
    private static final float[][] TAXMIN = {{0, 0}, {-847, 24}, {-120, 40}, {-930, 172}, {-300, 250}, {-55, 366}, {-268, -36},
            {-155, -473}, {-1208, -207}, {-536, -34}};
    final float[][] markaz = new float[JOY.length][];             // ko'chadagi eshik nuqtalari

    final ArrayList<Yol> yollar = new ArrayList<>();
    final ArrayList<Bino> binolar = new ArrayList<>();
    final ArrayList<Yer> yerlar = new ArrayList<>();
    final ArrayList<Joy> joylar = new ArrayList<>();
    final HashMap<Long, ArrayList<int[]>> tugun = new HashMap<>();   // chorraha -> {yo'l, nuqta}
    private final HashMap<Long, ArrayList<float[]>> devorlar = new HashMap<>();
    final ArrayList<Nuqta> tashqi = new ArrayList<>();
    final ArrayList<float[]>[] ichki = new ArrayList[7];
    final ArrayList<Nuqta>[] ichNuqta = new ArrayList[7];

    static long kalit(float x, float z) { return ((long) Math.round(x * 2) << 32) ^ (Math.round(z * 2) & 0xffffffffL); }
    static long katak(int i, int j) { return ((long) i << 32) ^ (j & 0xffffffffL); }

    private static float[] oqi(DataInputStream in, int n) throws IOException {
        float[] p = new float[n * 2];
        for (int i = 0; i < p.length; i++) p[i] = in.readFloat();
        return p;
    }

    Dunyo(InputStream is) throws IOException {
        DataInputStream in = new DataInputStream(new java.io.BufferedInputStream(is));
        for (int n = in.readInt(); n > 0; n--) {
            Yol y = new Yol();
            y.k = in.readByte();
            y.p = oqi(in, in.readShort());
            yollar.add(y);
        }
        for (int n = in.readInt(); n > 0; n--) {
            Bino b = new Bino();
            b.tur = in.readByte();
            b.h = in.readFloat();
            b.p = oqi(in, in.readByte());
            b.tri = new int[in.readByte() * 3];
            for (int i = 0; i < b.tri.length; i++) b.tri[i] = in.readByte();
            for (int i = 0; i < b.p.length; i += 2) { b.cx += b.p[i]; b.cz += b.p[i + 1]; }
            b.cx /= b.p.length / 2;
            b.cz /= b.p.length / 2;
            binolar.add(b);
        }
        for (int n = in.readInt(); n > 0; n--) {
            Yer y = new Yer();
            y.tur = in.readByte();
            y.p = oqi(in, in.readShort());
            y.tri = new int[in.readShort() * 3];
            for (int i = 0; i < y.tri.length; i++) y.tri[i] = in.readShort();
            yerlar.add(y);
        }
        for (int n = in.readInt(); n > 0; n--) {
            byte[] b = new byte[in.readShort()];
            in.readFully(b);
            Joy j = new Joy();
            j.nomi = new String(b, "UTF-8");
            j.x = in.readFloat();
            j.z = in.readFloat();
            joylar.add(j);
        }
        for (int i = 0; i < yollar.size(); i++) {
            Yol y = yollar.get(i);
            if (y.k > 2) continue;
            for (int v = 0; v < y.p.length / 2; v++) {
                Long k = kalit(y.p[v * 2], y.p[v * 2 + 1]);
                if (!tugun.containsKey(k)) tugun.put(k, new ArrayList<>());
                tugun.get(k).add(new int[]{i, v});
            }
        }
        for (Bino b : binolar)
            for (int i = 0, n = b.p.length; i < n; i += 2) {
                float[] s = {b.p[i], b.p[i + 1], b.p[(i + 2) % n], b.p[(i + 3) % n]};
                for (int x = (int) Math.floor(Math.min(s[0], s[2]) / 20); x <= (int) Math.floor(Math.max(s[0], s[2]) / 20); x++)
                    for (int z = (int) Math.floor(Math.min(s[1], s[3]) / 20); z <= (int) Math.floor(Math.max(s[1], s[3]) / 20); z++) {
                        Long k = katak(x, z);
                        if (!devorlar.containsKey(k)) devorlar.put(k, new ArrayList<>());
                        devorlar.get(k).add(s);
                    }
            }
        for (int i = 0; i < JOY.length; i++) {
            markaz[i] = yolNuqtasi(TAXMIN[i][0], TAXMIN[i][1]);
            Bino eng = null;
            float m = 3600;
            for (Bino b : binolar) {
                float d = (b.cx - TAXMIN[i][0]) * (b.cx - TAXMIN[i][0]) + (b.cz - TAXMIN[i][1]) * (b.cz - TAXMIN[i][1]);
                if (d < m && b.maxsus < 0) { m = d; eng = b; }
            }
            if (eng != null) { eng.maxsus = i; eng.h = Math.max(eng.h, 9); }
        }
        ichkariYasa();
    }

    /** eng yaqin ko'cha nuqtasi {x,z,yo'l,nuqta} */
    float[] yolNuqtasi(float x, float z) {
        float[] r = {x, z, 0, 0};
        float m = Float.MAX_VALUE;
        for (int i = 0; i < yollar.size(); i++) {
            Yol y = yollar.get(i);
            if (y.k > 1) continue;
            for (int v = 0; v < y.p.length / 2; v++) {
                float d = (y.p[v * 2] - x) * (y.p[v * 2] - x) + (y.p[v * 2 + 1] - z) * (y.p[v * 2 + 1] - z);
                if (d < m) { m = d; r = new float[]{y.p[v * 2], y.p[v * 2 + 1], i, v}; }
            }
        }
        return r;
    }

    private void ichkariYasa() {
        for (int i = 0; i < 7; i++) {
            tashqi.add(new Nuqta(markaz[i][0], markaz[i][1], JOY[i], i));
            ichki[i] = new ArrayList<>();
            ichNuqta[i] = new ArrayList<>();
            ichNuqta[i].add(new Nuqta(0, -10, "Tashqariga", CHIQ));
        }
        nuqta(0, -8, 5, "Uxlash", UXLA);
        nuqta(0, 8, 5, "Kiyim almashtirish", KIYIM);
        quti(ichki[0], -8, 7, 5, 7);
        nuqta(1, -8, 4, "Olma olish", OLMA_OL);
        nuqta(1, 8, 4, "Non yeyish", NON);
        quti(ichki[1], -8, 7, 8, 3);
        quti(ichki[1], 8, 7, 8, 3);
        nuqta(2, -8, 5, "Osh pishirish (ish)", OSH);
        nuqta(2, 8, 5, "Osh yeyish", OVQAT);
        nuqta(2, 8, -3, "Yetkazib berish (ish)", YETKAZ);
        nuqta(2, -8, -3, "Olma sotish", OLMA_SOT);
        quti(ichki[2], -8, 8, 5, 3);
        nuqta(3, 0, 4, "Tarixini eshitish", TARIX);
        nuqta(4, -7, 3, "Mashina sotib olish", MASHINA_OL);
        nuqta(4, 8, 3, "Poyga (ish)", POYGA);
        quti(ichki[4], -7, 7, 3, 5);
        nuqta(5, 0, 5, "Savol-javob (ish)", SAVOL);
        nuqta(6, 0, 5, "Shahar tozalash (ish)", TOZALA);
        quti(ichki[6], 0, 8, 6, 2);
        tashqi.add(new Nuqta(markaz[7][0], markaz[7][1], "Bobur bog'i: charxpalak", CHARXPALAK));
        tashqi.add(new Nuqta(markaz[9][0], markaz[9][1], "Teatr oldida dam olish", FAVVORA));
    }

    private void nuqta(int xona, float x, float z, String nomi, int amal) { ichNuqta[xona].add(new Nuqta(x, z, nomi, amal)); }

    static void quti(ArrayList<float[]> l, float x, float z, float eni, float boy) {
        l.add(new float[]{x - eni / 2, z - boy / 2, x + eni / 2, z + boy / 2});
    }

    /** xona ichidagi mebellar */
    static void toqnash(ArrayList<float[]> l, float[] p, float r) {
        for (float[] d : l) {
            float x0 = d[0] - r, z0 = d[1] - r, x1 = d[2] + r, z1 = d[3] + r;
            if (p[0] <= x0 || p[0] >= x1 || p[1] <= z0 || p[1] >= z1) continue;
            float a = p[0] - x0, b = x1 - p[0], c = p[1] - z0, e = z1 - p[1];
            float m = Math.min(Math.min(a, b), Math.min(c, e));
            if (m == a) p[0] = x0; else if (m == b) p[0] = x1; else if (m == c) p[1] = z0; else p[1] = z1;
        }
    }

    /** ko'chadagi jismni bino devorlaridan itaradi */
    boolean devorToqnash(float[] p, float r) {
        boolean urildi = false;
        int ci = (int) Math.floor(p[0] / 20), cj = (int) Math.floor(p[1] / 20);
        for (int i = ci - 1; i <= ci + 1; i++)
            for (int j = cj - 1; j <= cj + 1; j++) {
                ArrayList<float[]> l = devorlar.get(katak(i, j));
                if (l == null) continue;
                for (float[] s : l) {
                    float ax = s[2] - s[0], az = s[3] - s[1], u = ax * ax + az * az;
                    float t = u < 1e-4f ? 0 : Math.max(0, Math.min(1, ((p[0] - s[0]) * ax + (p[1] - s[1]) * az) / u));
                    float dx = p[0] - s[0] - ax * t, dz = p[1] - s[1] - az * t, d = (float) Math.hypot(dx, dz);
                    if (d < r && d > 1e-3f) {
                        p[0] += dx / d * (r - d);
                        p[1] += dz / d * (r - d);
                        urildi = true;
                    }
                }
            }
        return urildi;
    }
}
