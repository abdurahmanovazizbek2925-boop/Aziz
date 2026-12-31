package com.example.namangan;

import java.util.ArrayList;
import java.util.Random;

/** Shahar xaritasi: ko'chalar, mashhur joylar, uylar va ichki xonalar. */
class Dunyo {
    static final float CHEGARA = 196;
    static final float[] KOCHA = {-160, -80, 0, 80, 160};

    /** eshik yoki ish joyi */
    static class Nuqta {
        final float x, z;
        final String nomi;
        final int amal;
        Nuqta(float x, float z, String nomi, int amal) { this.x = x; this.z = z; this.nomi = nomi; this.amal = amal; }
    }

    // amal kodlari: 0..6 binoga kirish, keyingilari ichkarida yoki tashqarida
    static final int CHIQ = 10, UXLA = 11, KIYIM = 12, OLMA_OL = 13, OSH = 14, OVQAT = 15, YETKAZ = 16, OLMA_SOT = 17,
            TARIX = 18, MASHINA_OL = 19, POYGA = 20, SAVOL = 21, TOZALA = 22, NON = 23, CHARXPALAK = 24, FAVVORA = 25, SAMOLYOT = 26;
    static final String[] XONA = {"UYINGIZ", "CHORSU BOZORI", "CHOYXONA", "MULLA QIRG'IZ MADRASASI", "AVTOSALON", "UNIVERSITET", "HOKIMIYAT"};

    // mashhur joylar: nomi, blok markazi
    static final String[] JOY = {"Uyingiz", "Chorsu bozori", "Choyxona", "Mulla Qirg'iz madrasasi", "Avtosalon", "Universitet", "Hokimiyat",
            "Bobur bog'i", "Afsonalar vodiysi", "Aeroport"};
    static final float[][] MARKAZ = {{-120, -120}, {-40, 40}, {40, -40}, {-40, -40}, {120, -120}, {-120, 40}, {40, 40},
            {-40, 120}, {120, 120}, {120, -40}};

    final ArrayList<float[]> devor = new ArrayList<>();          // {x0,z0,x1,z1} shahar
    final ArrayList<float[]>[] ichki = new ArrayList[7];
    final ArrayList<Nuqta> tashqi = new ArrayList<>();
    final ArrayList<Nuqta>[] ichNuqta = new ArrayList[7];
    final ArrayList<float[]> uylar = new ArrayList<>();          // {x,z,eni,bo'yi,balandlik,tur,rang}
    final ArrayList<float[]> daraxt = new ArrayList<>();         // {x,z,kattalik,tur}

    Dunyo() {
        Random r = new Random(5);
        for (int i = 0; i < 7; i++) {
            float cx = MARKAZ[i][0], cz = MARKAZ[i][1];
            float eni = i == 1 ? 40 : i == 0 ? 16 : 30, boy = i == 0 ? 14 : 24;
            quti(devor, cx, cz, eni, boy);
            tashqi.add(new Nuqta(cx, cz - boy / 2 - 2, JOY[i], i));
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

        tashqi.add(new Nuqta(120, 104, "Charxpalakda uchish", CHARXPALAK));
        tashqi.add(new Nuqta(-40, 112, "Favvora", FAVVORA));
        tashqi.add(new Nuqta(120, -52, "Samolyotda sayr", SAMOLYOT));
        quti(devor, -40, 120, 12, 12);
        quti(devor, 120, -30, 40, 8);

        // qolgan bloklar: mahalla va ko'p qavatli uylar
        for (int i = 0; i < 4; i++)
            for (int j = 0; j < 4; j++) {
                float cx = -120 + i * 80, cz = -120 + j * 80;
                boolean band = false;
                for (float[] m : MARKAZ) if (m[0] == cx && m[1] == cz) band = true;
                for (float x = -26; x <= 26; x += 13) {
                    daraxt.add(new float[]{cx + x, cz - 31, .7f, 0});
                    daraxt.add(new float[]{cx + x, cz + 31, .7f, 0});
                }
                if (band) continue;
                boolean baland = (i + j) % 3 == 0;
                for (int a = -1; a <= 1; a += 2)
                    for (int b = -1; b <= 1; b += 2) {
                        float x = cx + a * 16, z = cz + b * 16;
                        float e = baland ? 18 : 14 + r.nextInt(4), bo = baland ? 10 : 12 + r.nextInt(4);
                        uylar.add(new float[]{x, z, e, bo, baland ? 14 + r.nextInt(14) : 4.5f, baland ? 1 : 0, r.nextInt(5)});
                        quti(devor, x, z, e, bo);
                    }
                daraxt.add(new float[]{cx, cz, 1.3f, 1});
            }
    }

    private void nuqta(int xona, float x, float z, String nomi, int amal) { ichNuqta[xona].add(new Nuqta(x, z, nomi, amal)); }

    static void quti(ArrayList<float[]> l, float x, float z, float eni, float boy) {
        l.add(new float[]{x - eni / 2, z - boy / 2, x + eni / 2, z + boy / 2});
    }

    /** radiusli jismni devorlardan chiqaradi; urilgan bo'lsa true */
    static boolean toqnash(ArrayList<float[]> l, float[] p, float r) {
        boolean urildi = false;
        for (float[] d : l) {
            float x0 = d[0] - r, z0 = d[1] - r, x1 = d[2] + r, z1 = d[3] + r;
            if (p[0] <= x0 || p[0] >= x1 || p[1] <= z0 || p[1] >= z1) continue;
            float a = p[0] - x0, b = x1 - p[0], c = p[1] - z0, e = z1 - p[1];
            float m = Math.min(Math.min(a, b), Math.min(c, e));
            if (m == a) p[0] = x0; else if (m == b) p[0] = x1; else if (m == c) p[1] = z0; else p[1] = z1;
            urildi = true;
        }
        return urildi;
    }
}
