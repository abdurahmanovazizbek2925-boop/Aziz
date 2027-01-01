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
        for (int i = 0; i < JOY.length; i++) joylashJoy(i);
        ichkariYasa();
    }

    final float[][] sayt = new float[JOY.length][];       // mashhur joy markazi va burchagi {x,z,a}

    /** mashhur joyga ko'cha yonidan bo'sh maydon topadi, u yerdagi oddiy uylarni olib tashlaydi */
    private void joylashJoy(int i) {
        float tx = TAXMIN[i][0], tz = TAXMIN[i][1];
        float eng = 1e12f;
        float[] kirish = null, joy = null;
        for (int y = 0; y < yollar.size(); y++) {
            Yol l = yollar.get(y);
            if (l.k > 1) continue;
            for (int v = 0; v + 1 < l.p.length / 2; v++) {
                float x0 = l.p[v*2], z0 = l.p[v*2+1], x1 = l.p[v*2+2], z1 = l.p[v*2+3];
                if (Math.abs(x0 - tx) > 220 || Math.abs(z0 - tz) > 220) continue;
                float u = (float) Math.hypot(x1 - x0, z1 - z0);
                if (u < 1) continue;
                float mx = (x0 + x1) / 2, mz = (z0 + z1) / 2, uzoq = l.k == 0 ? 30 : 25;
                for (int s = -1; s <= 1; s += 2) {
                    float cx = mx - (z1 - z0) / u * uzoq * s, cz = mz + (x1 - x0) / u * uzoq * s;
                    float ball = (float) Math.hypot(cx - tx, cz - tz) + yolSoni(cx, cz, 18) * 400 + (l.k == 0 ? 0 : 40);
                    for (int q = 0; q < i; q++) if (Math.hypot(cx - sayt[q][0], cz - sayt[q][1]) < 60) ball += 1e6f;
                    if (ball < eng) {
                        eng = ball;
                        joy = new float[]{cx, cz, (float) Math.atan2(mx - cx, mz - cz)};
                        float[] a = yolNuqtasi(mx, mz);
                        kirish = a;
                    }
                }
            }
        }
        if (joy == null) { kirish = yolNuqtasi(tx, tz); joy = new float[]{tx + 25, tz, -1.57f}; }
        sayt[i] = joy;
        markaz[i] = kirish;
        for (int b = binolar.size() - 1; b >= 0; b--)
            if (Math.hypot(binolar.get(b).cx - joy[0], binolar.get(b).cz - joy[1]) < 30) devorOl(binolar.remove(b));
        float hx = Obida.OLCHAM[i][0], hz = Obida.OLCHAM[i][1], sn = (float) Math.sin(joy[2]), cs = (float) Math.cos(joy[2]);
        int[][] e = {{-1,-1},{1,-1},{1,1},{-1,1}};
        for (int k = 0; k < 4; k++) {
            float ax = e[k][0] * hx, az = e[k][1] * hz, bx = e[(k+1)%4][0] * hx, bz = e[(k+1)%4][1] * hz;
            devorQosh(new float[]{joy[0] + ax*cs + az*sn, joy[1] - ax*sn + az*cs, joy[0] + bx*cs + bz*sn, joy[1] - bx*sn + bz*cs});
        }
    }

    private int yolSoni(float x, float z, float r) {
        int n = 0;
        for (Yol y : yollar) {
            if (y.k > 1) continue;
            for (int i = 0; i + 3 < y.p.length; i += 2)
                if (kesmaga(x, z, y.p[i], y.p[i+1], y.p[i+2], y.p[i+3]) < r) n++;
        }
        return n;
    }

    static float kesmaga(float x, float z, float x0, float z0, float x1, float z1) {
        float ax = x1 - x0, az = z1 - z0, u = ax*ax + az*az;
        float t = u < 1e-4f ? 0 : Math.max(0, Math.min(1, ((x - x0)*ax + (z - z0)*az) / u));
        return (float) Math.hypot(x - x0 - ax*t, z - z0 - az*t);
    }

    private void devorQosh(float[] s) {
        for (int x = (int) Math.floor(Math.min(s[0], s[2]) / 20); x <= (int) Math.floor(Math.max(s[0], s[2]) / 20); x++)
            for (int z = (int) Math.floor(Math.min(s[1], s[3]) / 20); z <= (int) Math.floor(Math.max(s[1], s[3]) / 20); z++) {
                Long k = katak(x, z);
                if (!devorlar.containsKey(k)) devorlar.put(k, new ArrayList<>());
                devorlar.get(k).add(s);
            }
    }

    private void devorOl(Bino b) {
        for (int i = 0, n = b.p.length; i < n; i += 2) {
            float x0 = b.p[i], z0 = b.p[i+1];
            for (ArrayList<float[]> l : devorlar.values())
                for (int j = l.size() - 1; j >= 0; j--) if (l.get(j)[0] == x0 && l.get(j)[1] == z0) l.remove(j);
        }
    }

    // ---------- anhor ----------
    private java.util.HashMap<Long, ArrayList<float[]>> suvTor, kopriTor;   // {x0,z0,x1,z1,yarim eni}

    private static void torga(java.util.HashMap<Long, ArrayList<float[]>> m, float[] s) {
        for (int x = (int) Math.floor((Math.min(s[0], s[2]) - 10) / 40); x <= (int) Math.floor((Math.max(s[0], s[2]) + 10) / 40); x++)
            for (int z = (int) Math.floor((Math.min(s[1], s[3]) - 10) / 40); z <= (int) Math.floor((Math.max(s[1], s[3]) + 10) / 40); z++) {
                Long k = katak(x, z);
                ArrayList<float[]> l = m.get(k);
                if (l == null) m.put(k, l = new ArrayList<>());
                l.add(s);
            }
    }

    private static boolean ustida(java.util.HashMap<Long, ArrayList<float[]>> m, float x, float z) {
        ArrayList<float[]> l = m.get(katak((int) Math.floor(x / 40), (int) Math.floor(z / 40)));
        if (l == null) return false;
        for (float[] s : l) if (kesmaga(x, z, s[0], s[1], s[2], s[3]) < s[4]) return true;
        return false;
    }

    /** shu nuqta anhorning ichidami (ko'prik yoki yo'l bo'lmasa) */
    boolean suvda(float x, float z) {
        if (suvTor == null) {
            suvTor = new java.util.HashMap<>();
            kopriTor = new java.util.HashMap<>();
            for (Yol y : yollar)
                for (int i = 0; i + 3 < y.p.length; i += 2) {
                    float[] s = {y.p[i], y.p[i+1], y.p[i+2], y.p[i+3], y.k == 3 ? 1.5f : y.k == 0 ? 9.5f : y.k == 1 ? 6 : 1.4f};
                    torga(y.k == 3 ? suvTor : kopriTor, s);
                }
        }
        return ustida(suvTor, x, z) && !ustida(kopriTor, x, z);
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
