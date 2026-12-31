package com.example.namangan;

import android.content.SharedPreferences;
import java.util.ArrayList;
import java.util.Random;

/** O'yin holati: o'yinchi, mashinalar, odamlar, ishlar va pul. */
class Oyin {
    static class Mashina {
        float x, z, a, v, tezligi = 30;
        int rang;
        boolean yuradi;         // o'zi yuradigan trafik
        int yon;                // harakat yo'nalishi 0..3
    }
    static class Odam {
        float x, z, a, qadam;
        int rang;
    }

    private static final int[][] YON = {{0, 1}, {1, 0}, {0, -1}, {-1, 0}};

    final Dunyo d = new Dunyo();
    final ArrayList<Mashina> mashinalar = new ArrayList<>();
    final ArrayList<Odam> odamlar = new ArrayList<>();
    final Odam men = new Odam();
    Mashina mingan;
    int xona = -1;                       // -1 tashqarida
    float kam = 0;                       // kamera burchagi
    int pul, quvvat = 100, kiyim, avto, olma;
    boolean kech = true;
    volatile float jx, jy;               // joystik
    volatile boolean signal;
    volatile boolean yurdi = true;
    volatile int ding, zarba;

    String xabar = "Namanganga xush kelibsiz!";
    float xabarVaqt = 4;
    String savol;
    String[] variant;
    private int oynaTur, togri;

    // ish holati
    int ish;                             // 0 yo'q, 1 taksi, 2 yetkazish, 3 tozalash, 4 poyga, 5 osh
    String ishMatn = "";
    float[] nishon;                      // {x,z}
    float ishVaqt;
    private int bosqich, mukofot;
    float oshChiziq = 0;                 // osh pishirish ko'rsatkichi 0..1
    private int oshSon, oshYutuq;
    float uchish = 0;                    // charxpalak yoki samolyot sayri
    int uchishTur;
    private final float[] savdoNuqta = new float[2];

    private final Random r = new Random();
    private final SharedPreferences sp;

    Oyin(SharedPreferences sp) {
        this.sp = sp;
        pul = sp.getInt("pul", 50000);
        kiyim = sp.getInt("kiyim", 0);
        avto = sp.getInt("avto", 0);
        men.x = -120;
        men.z = -134;
        Mashina m = new Mashina();
        m.x = -108; m.z = -134; m.rang = 0; m.tezligi = 30 + avto * 8;
        mashinalar.add(m);
        for (int i = 0; i < 14; i++) {
            Mashina t = new Mashina();
            t.yuradi = true;
            t.rang = 1 + i % 5;
            t.yon = i % 4;
            float kocha = Dunyo.KOCHA[1 + i % 3], joy = -150 + r.nextFloat() * 300;
            boolean boylab = YON[t.yon][0] == 0;
            float siljish = 3.5f * (boylab ? -YON[t.yon][1] : YON[t.yon][0]);
            t.x = boylab ? kocha + siljish : joy;
            t.z = boylab ? joy : kocha + siljish;
            t.a = (float) Math.atan2(YON[t.yon][0], YON[t.yon][1]);
            mashinalar.add(t);
        }
        for (int i = 0; i < 26; i++) {
            Odam o = new Odam();
            boolean boylab = r.nextBoolean();
            float kocha = Dunyo.KOCHA[r.nextInt(5)] + (r.nextBoolean() ? 9.5f : -9.5f), joy = -150 + r.nextFloat() * 300;
            o.x = boylab ? kocha : joy;
            o.z = boylab ? joy : kocha;
            o.a = boylab ? (r.nextBoolean() ? 0 : 3.1416f) : (r.nextBoolean() ? 1.5708f : -1.5708f);
            o.rang = r.nextInt(6);
            odamlar.add(o);
        }
    }

    void saqla() { sp.edit().putInt("pul", pul).putInt("kiyim", kiyim).putInt("avto", avto).apply(); }

    void ayt(String s) { xabar = s; xabarVaqt = 4; }

    private void pulQosh(int n, String s) {
        pul += n;
        ding++;
        ayt(s + "  +" + n + " so'm");
        saqla();
    }

    synchronized void yangila(float dt) {
        xabarVaqt -= dt;
        if (savol != null) { jx = jy = 0; }
        trafik(dt);
        for (Odam o : odamlar) {
            o.qadam += dt * 6;
            o.x += Math.sin(o.a) * 2.2f * dt;
            o.z += Math.cos(o.a) * 2.2f * dt;
            if (Math.abs(o.x) > 170 || Math.abs(o.z) > 170) o.a += 3.1416f;
        }
        if (uchish > 0) {
            uchish -= dt;
            if (uchish <= 0) ayt("Sayr tugadi");
            return;
        }
        if (mingan != null) hayda(dt); else yur(dt);
        ishYangila(dt);
    }

    private void yur(float dt) {
        float k = Math.min(1, (float) Math.hypot(jx, jy));
        if (k < .1f) { men.qadam = 0; return; }
        float s = (float) Math.sin(kam), c = (float) Math.cos(kam);
        float dx = s * -jy - c * jx, dz = c * -jy + s * jx;
        men.a = (float) Math.atan2(dx, dz);
        float v = (quvvat > 10 ? 9 : 4) * k;
        men.qadam += dt * (4 + v);
        float[] p = {men.x + (float) Math.sin(men.a) * v * dt, men.z + (float) Math.cos(men.a) * v * dt};
        if (xona < 0) {
            Dunyo.toqnash(d.devor, p, .6f);
            p[0] = Math.max(-Dunyo.CHEGARA, Math.min(Dunyo.CHEGARA, p[0]));
            p[1] = Math.max(-Dunyo.CHEGARA, Math.min(Dunyo.CHEGARA, p[1]));
        } else {
            Dunyo.toqnash(d.ichki[xona], p, .6f);
            p[0] = Math.max(-11.3f, Math.min(11.3f, p[0]));
            p[1] = Math.max(-11.3f, Math.min(11.3f, p[1]));
        }
        men.x = p[0];
        men.z = p[1];
    }

    private void hayda(float dt) {
        Mashina m = mingan;
        float gaz = -jy, rul = -jx;
        m.v += gaz * (gaz * m.v < 0 ? 40 : 18) * dt;
        m.v -= m.v * (Math.abs(gaz) < .1f ? 1.2f : .35f) * dt;
        m.v = Math.max(-10, Math.min(m.tezligi, m.v));
        m.a += rul * 1.8f * dt * Math.max(-1, Math.min(1, m.v / 10));
        float[] p = {m.x + (float) Math.sin(m.a) * m.v * dt, m.z + (float) Math.cos(m.a) * m.v * dt};
        boolean urildi = Dunyo.toqnash(d.devor, p, 1.6f);
        for (Mashina b : mashinalar) {
            if (b == m) continue;
            float dx = p[0] - b.x, dz = p[1] - b.z, u = (float) Math.hypot(dx, dz);
            if (u < 3.2f && u > .01f) { p[0] = b.x + dx / u * 3.2f; p[1] = b.z + dz / u * 3.2f; urildi = true; }
        }
        if (urildi) {
            if (Math.abs(m.v) > 12) zarba++;
            m.v *= .6f;
        }
        m.x = Math.max(-Dunyo.CHEGARA, Math.min(Dunyo.CHEGARA, p[0]));
        m.z = Math.max(-Dunyo.CHEGARA, Math.min(Dunyo.CHEGARA, p[1]));
        men.x = m.x;
        men.z = m.z;
        float f = m.a - kam;
        while (f > 3.1416f) f -= 6.2832f;
        while (f < -3.1416f) f += 6.2832f;
        kam += f * Math.min(1, dt * 3);
    }

    private void trafik(float dt) {
        for (Mashina t : mashinalar) {
            if (!t.yuradi) continue;
            float fx = YON[t.yon][0], fz = YON[t.yon][1];
            float oldinX = men.x - t.x, oldinZ = men.z - t.z;
            float old = oldinX * fx + oldinZ * fz, chet = Math.abs(oldinX * fz - oldinZ * fx);
            boolean toxta = xona < 0 && old > 0 && old < 8 && chet < 2.6f;
            for (Mashina b : mashinalar) {
                if (b == t || !b.yuradi || b.yon != t.yon) continue;
                float o = (b.x - t.x) * fx + (b.z - t.z) * fz;
                if (o > 0 && o < 7 && Math.abs((b.x - t.x) * fz - (b.z - t.z) * fx) < 2) toxta = true;
            }
            t.v += ((toxta ? 0 : 12) - t.v) * Math.min(1, dt * 4);
            t.x += fx * t.v * dt;
            t.z += fz * t.v * dt;
            if (t.x > 172) t.x = -172;
            if (t.x < -172) t.x = 172;
            if (t.z > 172) t.z = -172;
            if (t.z < -172) t.z = 172;
        }
    }

    // ---------- tugmalar ----------
    Dunyo.Nuqta yaqinNuqta() {
        if (mingan != null) return null;
        for (Dunyo.Nuqta n : xona < 0 ? d.tashqi : d.ichNuqta[xona])
            if (Math.hypot(n.x - men.x, n.z - men.z) < (xona < 0 ? 4 : 2.6f)) return n;
        return null;
    }

    Mashina yaqinMashina() {
        if (xona >= 0 || mingan != null) return null;
        for (Mashina m : mashinalar) if (Math.hypot(m.x - men.x, m.z - men.z) < 4.2f) return m;
        return null;
    }

    synchronized void mashinaTugma() {
        if (uchish > 0 || savol != null) return;
        if (mingan != null) {
            mingan.v = 0;
            float[] p = {mingan.x - (float) Math.cos(mingan.a) * 2.8f, mingan.z + (float) Math.sin(mingan.a) * 2.8f};
            Dunyo.toqnash(d.devor, p, .6f);
            men.x = p[0];
            men.z = p[1];
            mingan = null;
        } else {
            Mashina m = yaqinMashina();
            if (m != null) {
                mingan = m;
                m.yuradi = false;
                if (m.tezligi < 30 + avto * 8) m.tezligi = 30 + avto * 8;
                kam = m.a;
                ayt("Mashinaga mindingiz");
            }
        }
    }

    synchronized void amal() {
        if (uchish > 0 || savol != null) return;
        if (ish == 5) { oshBos(); return; }
        Dunyo.Nuqta n = yaqinNuqta();
        if (n == null) return;
        if (n.amal < 7) {
            savdoNuqta[0] = men.x; savdoNuqta[1] = men.z;
            xona = n.amal;
            men.x = 0; men.z = -7; men.a = 0; kam = 0;
            ayt(Dunyo.XONA[xona]);
            return;
        }
        switch (n.amal) {
            case Dunyo.CHIQ:
                xona = -1;
                men.x = savdoNuqta[0]; men.z = savdoNuqta[1]; kam = 3.1416f; men.a = 3.1416f;
                break;
            case Dunyo.UXLA: kech = !kech; quvvat = 100; ayt(kech ? "Kech bo'ldi" : "Tong otdi! Kuchga to'ldingiz"); break;
            case Dunyo.KIYIM: kiyim = (kiyim + 1) % 6; saqla(); ayt("Yangi kiyim"); break;
            case Dunyo.OLMA_OL:
                if (sotib(30000)) { olma += 1; ayt("Namangan olmasi olindi. Choyxonada soting (45 000)"); }
                break;
            case Dunyo.OLMA_SOT:
                if (olma > 0) { pulQosh(45000 * olma, "Olmalar sotildi"); olma = 0; } else ayt("Avval Chorsudan olma oling");
                break;
            case Dunyo.NON: if (sotib(5000)) { quvvat = Math.min(100, quvvat + 30); ayt("Issiq non! Quvvat +30"); } break;
            case Dunyo.OVQAT: if (sotib(20000)) { quvvat = 100; ayt("Osh juda mazali! Quvvat to'ldi"); } break;
            case Dunyo.OSH:
                ish = 5; oshSon = 0; oshYutuq = 0; oshChiziq = 0;
                ishMatn = "Chiziq YASHIL joyga kelganda AMAL ni bosing";
                break;
            case Dunyo.YETKAZ: {
                float[] u = d.uylar.get(r.nextInt(d.uylar.size()));
                boshla(2, "Oshni buyurtmachiga yetkazing", u[0], u[1] - u[3] / 2 - 3, 90, 40000);
                break;
            }
            case Dunyo.TOZALA: bosqich = 0; boshla(3, "Chiqindi yig'ing 1/6", 0, 0, 180, 60000); tasodifNuqta(); break;
            case Dunyo.POYGA: bosqich = 0; boshla(4, "Poyga: nuqta 1/6 (mashinada)", -80, -80, 100, 80000); break;
            case Dunyo.MASHINA_OL:
                if (avto >= 3) ayt("Sizda eng zo'r mashina bor!");
                else if (sotib(150000 * (avto + 1))) {
                    avto++;
                    Mashina m = mashinalar.get(0);
                    m.tezligi = 30 + avto * 8; m.rang = avto; saqla();
                    ayt("Yangi mashina uyingiz oldidagi mashinangiz o'rniga keldi");
                }
                break;
            case Dunyo.SAVOL: savolBer(); break;
            case Dunyo.TARIX:
                oyna(2, "Mulla Qirg'iz madrasasi — Namanganning mashhur me'moriy yodgorligi.\nPishiq g'isht va yog'och naqshlari bilan tanilgan.", "Rahmat");
                break;
            case Dunyo.CHARXPALAK: if (sotib(10000)) { uchishTur = 0; uchish = 20; ayt("Afsonalar vodiysi ustida!"); } break;
            case Dunyo.SAMOLYOT: if (sotib(30000)) { uchishTur = 1; uchish = 30; ayt("Namangan osmondan!"); } break;
            case Dunyo.FAVVORA: quvvat = Math.min(100, quvvat + 10); ayt("Salqin suv. Quvvat +10"); break;
            default: break;
        }
    }

    private boolean sotib(int narx) {
        if (pul < narx) { ayt("Pul yetmaydi: " + narx + " so'm kerak. Ish qiling!"); return false; }
        pul -= narx;
        saqla();
        return true;
    }

    /** ISH tugmasi: taksi */
    synchronized void taksi() {
        if (ish != 0) { ish = 0; nishon = null; ayt("Ish bekor qilindi"); return; }
        if (mingan == null) { ayt("Taksi uchun avval mashinaga o'tiring"); return; }
        bosqich = 0;
        boshla(1, "Yo'lovchini oling", Dunyo.KOCHA[1 + r.nextInt(3)] + 5, -140 + r.nextInt(280), 90, 0);
    }

    private void boshla(int tur, String matn, float x, float z, float vaqt, int haq) {
        ish = tur; ishMatn = matn; nishon = new float[]{x, z}; ishVaqt = vaqt; mukofot = haq;
        ayt(matn);
    }

    private void tasodifNuqta() {
        nishon[0] = Dunyo.KOCHA[r.nextInt(5)] + 8;
        nishon[1] = -150 + r.nextInt(300);
    }

    private void ishYangila(float dt) {
        if (ish == 5) { oshChiziq = (oshChiziq + dt * (.7f + oshSon * .12f)) % 1; return; }
        if (ish == 0) return;
        ishVaqt -= dt;
        if (ishVaqt <= 0) { ish = 0; nishon = null; ayt("Vaqt tugadi!"); return; }
        if (xona >= 0 || Math.hypot(nishon[0] - men.x, nishon[1] - men.z) > (mingan != null ? 7 : 3.5f)) return;
        if (ish == 1) {
            if (mingan == null) return;
            if (bosqich == 0) {
                bosqich = 1;
                int j = r.nextInt(Dunyo.JOY.length);
                float x = Dunyo.MARKAZ[j][0], z = Dunyo.MARKAZ[j][1] - 40;
                mukofot = 10000 + (int) Math.hypot(x - men.x, z - men.z) * 200;
                nishon[0] = x; nishon[1] = z; ishVaqt = 100;
                ishMatn = "Yo'lovchi: " + Dunyo.JOY[j] + "ga olib boring";
                ding++;
                ayt(ishMatn);
            } else { ish = 0; nishon = null; pulQosh(mukofot, "Yetib keldik!"); }
        } else if (ish == 2) {
            ish = 0; nishon = null; pulQosh(mukofot, "Osh yetkazildi");
        } else if (ish == 3) {
            ding++;
            if (++bosqich == 6) { ish = 0; nishon = null; pulQosh(mukofot, "Shahar toza!"); return; }
            ishMatn = "Chiqindi yig'ing " + (bosqich + 1) + "/6";
            tasodifNuqta();
        } else if (ish == 4) {
            if (mingan == null) return;
            ding++;
            if (++bosqich == 6) { ish = 0; nishon = null; pulQosh(mukofot, "Poyga yutildi!"); return; }
            float[][] p = {{-80, 80}, {80, 80}, {80, -80}, {0, -80}, {0, 80}};
            nishon[0] = p[bosqich - 1][0]; nishon[1] = p[bosqich - 1][1];
            ishMatn = "Poyga: nuqta " + (bosqich + 1) + "/6";
        }
    }

    private void oshBos() {
        if (oshChiziq > .4f && oshChiziq < .66f) { oshYutuq++; ding++; ayt("Zo'r!"); } else ayt("Kuydi...");
        oshChiziq = 0;
        if (++oshSon == 5) {
            ish = 0;
            quvvat = Math.max(0, quvvat - 15);
            if (oshYutuq > 0) pulQosh(oshYutuq * 12000, "Osh tayyor (" + oshYutuq + "/5)"); else ayt("Osh bo'lmadi, qayta urining");
        }
    }

    // ---------- oynalar ----------
    private void oyna(int tur, String s, String... v) { oynaTur = tur; savol = s; variant = v; }

    private void savolBer() {
        int a = 3 + r.nextInt(12), b = 3 + r.nextInt(12);
        int j = a * b;
        togri = r.nextInt(3);
        String[] v = new String[3];
        for (int i = 0; i < 3; i++) v[i] = String.valueOf(j + (i - togri) * (2 + a % 4));
        oyna(1, a + " × " + b + " = ?", v);
    }

    synchronized void tanla(int i) {
        savol = null;
        if (oynaTur == 1) {
            if (i == togri) pulQosh(8000, "To'g'ri!"); else ayt("Noto'g'ri. Yana urining");
        }
    }
}
