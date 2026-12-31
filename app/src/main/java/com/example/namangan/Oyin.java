package com.example.namangan;

import android.content.SharedPreferences;
import java.util.ArrayList;
import java.util.Random;

/** O'yin holati: o'yinchi, mashinalar, odamlar, ishlar va pul. */
class Oyin {
    /** ko'cha bo'ylab yuruvchi */
    static class Yuruvchi {
        float x, z, a;
        int yol, nuq = 1, yon = 1;  // nuq -> keyingi nuqtaga ketyapti
        float masofa;
    }
    static class Mashina extends Yuruvchi {
        float v, tezligi = 30;
        int rang, model;
        boolean yuradi;
    }
    static class Odam extends Yuruvchi {
        float qadam;
        int rang;
    }

    final Dunyo d;
    final ArrayList<Mashina> mashinalar = new ArrayList<>();
    final ArrayList<Odam> odamlar = new ArrayList<>();
    final Odam men = new Odam();
    Mashina mingan;
    int xona = -1;                       // -1 tashqarida
    float kam = 0;                       // kamera burchagi
    int pul, quvvat = 100, kiyim, avto, olma;
    boolean kech = true, yomgir = true;
    volatile boolean nitro;
    float nitroBak = 1;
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
    float[] uy;

    private final Random r = new Random();
    private final SharedPreferences sp;

    Oyin(SharedPreferences sp, Dunyo dunyo) {
        this.sp = sp;
        d = dunyo;
        pul = sp.getInt("pul", 50000);
        kiyim = sp.getInt("kiyim", 0);
        avto = sp.getInt("avto", 0);
        uy = d.markaz[0];
        men.x = uy[0];
        men.z = uy[1];
        Mashina m = new Mashina();
        m.x = uy[0] + 4; m.z = uy[1] + 3; m.model = modelim(); m.rang = 0; m.tezligi = 30 + avto * 8;
        mashinalar.add(m);
        for (int i = 0; i < 46; i++) {
            Mashina t = new Mashina();
            t.yuradi = true;
            t.model = i % 8;
            t.rang = r.nextInt(10) < 6 ? 0 : 1 + r.nextInt(5);        // ko'pi oq
            joylashtir(t, 1, 420);
            mashinalar.add(t);
        }
        for (int i = 0; i < 60; i++) {
            Odam o = new Odam();
            o.rang = r.nextInt(6);
            joylashtir(o, 2, 110);
            odamlar.add(o);
        }
    }

    private int modelim() { return new int[]{4, 1, 0, 6}[Math.min(3, avto)]; }   // Matiz, Nexia, Cobalt, Malibu

    /** o'yinchi atrofidagi tasodifiy ko'chaga qo'yadi */
    private void joylashtir(Yuruvchi y, int turi, float radius) {
        for (int urinish = 0; urinish < 4000; urinish++) {
            if (urinish % 500 == 499) radius *= 1.6f;       // yaqinda ko'cha topilmasa kengaytiramiz
            int i = r.nextInt(d.yollar.size());
            Dunyo.Yol l = d.yollar.get(i);
            if (l.k > turi || l.p.length < 4) continue;
            int v = r.nextInt(l.p.length / 2 - 1);
            float x = l.p[v * 2], z = l.p[v * 2 + 1];
            if (Math.hypot(x - men.x, z - men.z) > radius) continue;
            y.yol = i; y.nuq = v + 1; y.yon = 1; y.x = x; y.z = z;
            return;
        }
    }

    /** ko'cha bo'ylab siljitadi; chorrahada burilishi mumkin */
    private void siljit(Yuruvchi y, float yurish, float chetga) {
        Dunyo.Yol l = d.yollar.get(y.yol);
        float tx = l.p[y.nuq * 2], tz = l.p[y.nuq * 2 + 1];
        int p = y.nuq - y.yon;
        float dx = tx - l.p[p * 2], dz = tz - l.p[p * 2 + 1], u = (float) Math.hypot(dx, dz);
        if (u > .01f) { dx /= u; dz /= u; }
        float mx = tx - dz * chetga, mz = tz + dx * chetga;       // o'ng tomon
        float ex = mx - y.x, ez = mz - y.z, e = (float) Math.hypot(ex, ez);
        if (e > yurish + .3f) {
            y.x += ex / e * yurish;
            y.z += ez / e * yurish;
            float f = (float) Math.atan2(ex, ez) - y.a;
            while (f > 3.1416f) f -= 6.2832f;
            while (f < -3.1416f) f += 6.2832f;
            y.a += f * Math.min(1, yurish * .6f);
            return;
        }
        java.util.ArrayList<int[]> q = d.tugun.get(Dunyo.kalit(tx, tz));
        if (q != null && q.size() > 1 && r.nextInt(3) != 0) {
            int[] n = q.get(r.nextInt(q.size()));
            Dunyo.Yol b = d.yollar.get(n[0]);
            int yon = r.nextBoolean() ? 1 : -1, k = n[1] + yon;
            if (k < 0 || k >= b.p.length / 2) { yon = -yon; k = n[1] + yon; }
            if (k >= 0 && k < b.p.length / 2 && b.k <= (y instanceof Mashina ? 1 : 2)) { y.yol = n[0]; y.nuq = k; y.yon = yon; return; }
        }
        int k = y.nuq + y.yon;
        if (k < 0 || k >= l.p.length / 2) { y.yon = -y.yon; k = y.nuq + y.yon; }
        y.nuq = k;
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
            float chet = d.yollar.get(o.yol).k == 0 ? 8.5f : d.yollar.get(o.yol).k == 1 ? 4.6f : .5f;
            siljit(o, 1.6f * dt, chet);
            if (xona < 0 && Math.hypot(o.x - men.x, o.z - men.z) > 150) joylashtir(o, 2, 120);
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
            d.devorToqnash(p, .5f);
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
        boolean kuch = nitro && nitroBak > 0 && m.v > 3;
        nitroBak = Math.max(0, Math.min(1, nitroBak + (kuch ? -.3f : .08f) * dt));
        m.v += gaz * (gaz * m.v < 0 ? 40 : 14) * dt + (kuch ? 22 * dt : 0);
        m.v -= m.v * (Math.abs(gaz) < .1f ? 1.0f : .25f) * dt;
        m.v = Math.max(-10, Math.min(kuch ? m.tezligi + 18 : Math.max(m.tezligi, m.v - 20 * dt), m.v));
        m.a += rul * 1.7f * dt * Math.max(-1, Math.min(1, m.v / 10));
        float[] p = {m.x, m.z};
        boolean urildi = false;
        for (int s = 0; s < 4; s++) {                                 // devordan o'tib ketmasligi uchun bo'lib yuradi
            p[0] += Math.sin(m.a) * m.v * dt / 4;
            p[1] += Math.cos(m.a) * m.v * dt / 4;
            urildi |= d.devorToqnash(p, 1.2f);
        }
        for (Mashina b : mashinalar) {
            if (b == m) continue;
            float dx = p[0] - b.x, dz = p[1] - b.z, u = (float) Math.hypot(dx, dz);
            if (u < 2.6f && u > .01f) { p[0] = b.x + dx / u * 2.6f; p[1] = b.z + dz / u * 2.6f; urildi = true; }
        }
        if (urildi) {
            if (Math.abs(m.v) > 12) zarba++;
            m.v *= .85f;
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
            float fx = (float) Math.sin(t.a), fz = (float) Math.cos(t.a);
            float ox = men.x - t.x, oz = men.z - t.z;
            float old = ox * fx + oz * fz, chet = Math.abs(ox * fz - oz * fx);
            boolean toxta = xona < 0 && old > 0 && old < 7 && chet < 2.2f;
            t.v += ((toxta ? 0 : 11) - t.v) * Math.min(1, dt * 4);
            siljit(t, t.v * dt, d.yollar.get(t.yol).k == 0 ? 3.4f : 1.7f);
            if (xona < 0 && Math.hypot(t.x - men.x, t.z - men.z) > 500) joylashtir(t, 1, 420);
        }
    }

    // ---------- tugmalar ----------
    Dunyo.Nuqta yaqinNuqta() {
        if (mingan != null) return null;
        for (Dunyo.Nuqta n : xona < 0 ? d.tashqi : d.ichNuqta[xona])
            if (Math.hypot(n.x - men.x, n.z - men.z) < (xona < 0 ? 5 : 2.6f)) return n;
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
            float[] p = {mingan.x - (float) Math.cos(mingan.a) * 1.9f, mingan.z + (float) Math.sin(mingan.a) * 1.9f};
            d.devorToqnash(p, .5f);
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
                float[] q = tasodifKocha(400);
                boshla(2, "Oshni buyurtmachiga yetkazing", q[0], q[1], 120, 40000);
                break;
            }
            case Dunyo.TOZALA: bosqich = 0; boshla(3, "Chiqindi yig'ing 1/6", 0, 0, 180, 60000); tasodifNuqta(); break;
            case Dunyo.POYGA: { bosqich = 0; float[] q = tasodifKocha(300); boshla(4, "Poyga: nuqta 1/6 (mashinada)", q[0], q[1], 200, 80000); break; }
            case Dunyo.MASHINA_OL:
                if (avto >= 3) ayt("Sizda eng zo'r mashina bor!");
                else if (sotib(150000 * (avto + 1))) {
                    avto++;
                    Mashina m = mashinalar.get(0);
                    m.tezligi = 30 + avto * 8; m.model = modelim(); saqla();
                    ayt("Yangi mashinangiz uyingiz oldida!");
                }
                break;
            case Dunyo.SAVOL: savolBer(); break;
            case Dunyo.TARIX:
                oyna(2, "Mulla Qirg'iz madrasasi — Namanganning mashhur me'moriy yodgorligi.\nPishiq g'isht va yog'och naqshlari bilan tanilgan.", "Rahmat");
                break;
            case Dunyo.CHARXPALAK: if (sotib(10000)) { uchishTur = 0; uchish = 20; ayt("Namangan charxpalakdan!"); } break;
            case Dunyo.FAVVORA: quvvat = Math.min(100, quvvat + 10); ayt("Dam oldingiz. Quvvat +10"); break;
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
        float[] q = tasodifKocha(250);
        boshla(1, "Yo'lovchini oling", q[0], q[1], 120, 0);
    }

    private void boshla(int tur, String matn, float x, float z, float vaqt, int haq) {
        ish = tur; ishMatn = matn; nishon = new float[]{x, z}; ishVaqt = vaqt; mukofot = haq;
        ayt(matn);
    }

    private float[] tasodifKocha(float radius) {
        Yuruvchi y = new Yuruvchi();
        y.x = men.x; y.z = men.z;
        joylashtir(y, 1, radius);
        return new float[]{y.x, y.z};
    }

    private void tasodifNuqta() {
        float[] q = tasodifKocha(250);
        nishon[0] = q[0];
        nishon[1] = q[1];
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
                float x = d.markaz[j][0], z = d.markaz[j][1];
                mukofot = 10000 + (int) Math.hypot(x - men.x, z - men.z) * 200;
                nishon[0] = x; nishon[1] = z; ishVaqt = 180;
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
            tasodifNuqta();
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

    /** skrinshot uchun tayyor sahnalar */
    synchronized void kadr(int n) {
        if (n == 0) return;
        xabarVaqt = 0;
        float[] j = d.markaz[n == 2 ? 1 : n == 3 ? 6 : 0];
        men.x = j[0]; men.z = j[1];
        Dunyo.Yol y = d.yollar.get((int) j[2]);
        int v = (int) j[3], k = v + 1 < y.p.length / 2 ? v + 1 : v - 1;
        float a = (float) Math.atan2(y.p[k * 2] - j[0], y.p[k * 2 + 1] - j[1]);
        kam = men.a = a;
        if (n == 1 || n == 2 || n == 3) {
            mingan = mashinalar.get(0);
            mingan.x = j[0]; mingan.z = j[1]; mingan.a = a; mingan.model = n == 1 ? 0 : n == 2 ? 6 : 2;
        }
        if (n == 4) for (int i = 0; i < 8; i++) {           // barcha mashinalar qatori
            Mashina m = mashinalar.get(i + 1);
            m.yuradi = false; m.model = i; m.rang = i % 3 == 0 ? 0 : i % 6; m.v = 0;
            float f = 9 + (i / 4) * 5.5f, o = (i % 4 - 1.5f) * 3.2f;
            m.x = j[0] + (float) (Math.sin(a) * f - Math.cos(a) * o);
            m.z = j[1] + (float) (Math.cos(a) * f + Math.sin(a) * o);
            m.a = a + 3.6f;
        }
        if (n == 2) {                                        // haydash kadri: katta ko'cha
            Dunyo.Yol eng = null;
            int ei = 0, ev = 0;
            float m = 1e12f;
            for (int i = 0; i < d.yollar.size(); i++) {
                Dunyo.Yol l = d.yollar.get(i);
                for (int q = 0; l.k == 0 && q + 3 < l.p.length; q += 2) {
                    float uz = (float) Math.hypot(l.p[q + 2] - l.p[q], l.p[q + 3] - l.p[q + 1]);
                    float s = (float) Math.hypot(l.p[q] - uy[0], l.p[q + 1] - uy[1]) - uz * 3;
                    if (s < m) { m = s; eng = l; ei = i; ev = q; }
                }
            }
            if (eng != null) {
                a = (float) Math.atan2(eng.p[ev + 2] - eng.p[ev], eng.p[ev + 3] - eng.p[ev + 1]);
                mingan.x = men.x = eng.p[ev] - (float) Math.cos(a) * 3.4f;
                mingan.z = men.z = eng.p[ev + 1] + (float) Math.sin(a) * 3.4f;
                mingan.a = men.a = kam = a;
            }
        }
        if (n == 3) { kech = false; yomgir = false; }
        if (n == 5) { xona = 2; men.x = 0; men.z = -5; kam = men.a = 0; }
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
