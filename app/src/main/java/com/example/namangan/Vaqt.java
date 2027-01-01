package com.example.namangan;

import java.util.Calendar;
import java.util.GregorianCalendar;
import java.util.Random;
import java.util.TimeZone;

/** O'yin taqvimi: soat, hafta kuni, sana, yil, fasl, ob-havo va osmon ranglari. */
class Vaqt {
    static final String[] OY = {"yanvar","fevral","mart","aprel","may","iyun","iyul","avgust","sentabr","oktabr","noyabr","dekabr"};
    static final String[] KUN = {"Yakshanba","Dushanba","Seshanba","Chorshanba","Payshanba","Juma","Shanba"};
    static final String[] FASL = {"Qish","Bahor","Yoz","Kuz"};
    static final String[] TEZLIK_NOMI = {"Haqiqiy vaqt", "1 kun = 24 daqiqa", "1 kun = 2 daqiqa"};
    static final int[] TEZLIK = {1, 60, 720};
    static final String[] HAVO_NOMI = {"Avto", "Ochiq", "Yog'in"};

    long ms;
    int rejim = 1, havo;                       // tezlik va ob-havo rejimi
    int soat, daqiqa, kun, oy, yil, haftaKuni, fasl, yilKuni;
    float soatF;
    private final Calendar c = new GregorianCalendar(TimeZone.getTimeZone("Asia/Tashkent"));

    // hisoblangan holat
    float kech;                                // 0 kunduz .. 1 tun
    final float[] quyosh = new float[3], quyoshRang = new float[3], osmonPast = new float[3], osmonTepa = new float[3], muhit = new float[3];
    boolean yogin, bulut;

    Vaqt(long boshlanish) { ms = boshlanish; yangila(0); }

    void yangila(float dt) {
        ms += (long) (dt * 1000 * TEZLIK[rejim]);
        c.setTimeInMillis(ms);
        soat = c.get(Calendar.HOUR_OF_DAY);
        daqiqa = c.get(Calendar.MINUTE);
        kun = c.get(Calendar.DAY_OF_MONTH);
        oy = c.get(Calendar.MONTH);
        yil = c.get(Calendar.YEAR);
        yilKuni = c.get(Calendar.DAY_OF_YEAR);
        haftaKuni = c.get(Calendar.DAY_OF_WEEK) - 1;
        fasl = ((oy + 1) % 12) / 3;
        soatF = soat + daqiqa / 60f + c.get(Calendar.SECOND) / 3600f;
        osmon();
    }

    void keyingiFasl() {
        c.setTimeInMillis(ms);
        do c.add(Calendar.DAY_OF_MONTH, 1); while (((c.get(Calendar.MONTH) + 1) % 12) / 3 == fasl);
        c.add(Calendar.DAY_OF_MONTH, 14);
        ms = c.getTimeInMillis();
        yangila(0);
    }

    String matn() { return String.format(java.util.Locale.US, "%02d:%02d  %s, %d-%s %d", soat, daqiqa, KUN[haftaKuni], kun, OY[oy], yil); }

    /** Yangi yil bayrami kunlari */
    boolean bayram() { return oy == 11 && kun >= 20 || oy == 0 && kun <= 10; }

    private static float sirpan(float a, float b, float x) {
        float t = Math.max(0, Math.min(1, (x - a) / (b - a)));
        return t * t * (3 - 2 * t);
    }

    private static void aralash(float[] n, float[] a, float[] b, float k) {
        for (int i = 0; i < 3; i++) n[i] = a[i] + (b[i] - a[i]) * k;
    }

    private void osmon() {
        float uzunlik = 12 + 3f * (float) Math.cos(2 * Math.PI * (yilKuni - 172) / 365);   // Namangan: 9..15 soat
        float chiqish = 12.2f - uzunlik / 2, botish = 12.2f + uzunlik / 2;
        float kunduz = sirpan(chiqish - .7f, chiqish + .8f, soatF) * (1 - sirpan(botish - .8f, botish + .7f, soatF));
        float shafaq = Math.max(0, 1 - Math.abs(soatF - chiqish) / 1.4f) + Math.max(0, 1 - Math.abs(soatF - botish) / 1.4f);
        shafaq = Math.min(1, shafaq);
        kech = 1 - kunduz;

        Random r = new Random(yil * 1000L + yilKuni);
        float ehtimol = fasl == 0 ? .55f : fasl == 1 ? .3f : fasl == 2 ? .04f : .3f;
        boolean tabiiy = r.nextFloat() < ehtimol || oy == 0 && kun == 1;
        yogin = havo == 2 || havo == 0 && tabiiy;
        bulut = yogin;

        float a = (soatF - chiqish) / uzunlik * (float) Math.PI;
        if (kunduz > .05f) {
            float balandlik = Math.max(.12f, (float) Math.sin(Math.max(0, Math.min(Math.PI, a))) * (fasl == 0 ? .55f : .9f));
            birlik((float) Math.cos(a), balandlik, .45f);
        } else birlik(.3f, .7f, -.5f);          // oy nuri

        aralash(osmonTepa, new float[]{.015f, .025f, .075f}, new float[]{.20f, .48f, .90f}, kunduz);
        aralash(osmonPast, new float[]{.07f, .09f, .17f}, new float[]{.72f, .84f, .97f}, kunduz);
        aralash(osmonPast, osmonPast, new float[]{.98f, .55f, .32f}, shafaq * .8f);
        aralash(osmonTepa, osmonTepa, new float[]{.30f, .22f, .48f}, shafaq * .5f);
        aralash(quyoshRang, new float[]{.16f, .22f, .38f}, new float[]{.72f, .65f, .54f}, kunduz);
        aralash(quyoshRang, quyoshRang, new float[]{.95f, .50f, .22f}, shafaq * .7f);
        aralash(muhit, new float[]{.22f, .25f, .36f}, new float[]{.50f, .52f, .56f}, kunduz);
        if (bulut) {
            float y = .10f + .55f * kunduz;
            aralash(osmonPast, osmonPast, new float[]{y * 1.08f, y * 1.13f, y * 1.22f}, .85f);
            aralash(osmonTepa, osmonTepa, new float[]{y * .72f, y * .78f, y * .90f}, .85f);
            for (int i = 0; i < 3; i++) { quyoshRang[i] *= .35f; muhit[i] *= 1.08f; }
        }
    }

    private void birlik(float x, float y, float z) {
        float l = (float) Math.sqrt(x * x + y * y + z * z);
        quyosh[0] = x / l; quyosh[1] = y / l; quyosh[2] = z / l;
    }
}
