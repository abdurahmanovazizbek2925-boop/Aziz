package com.example.poyga;

/** O'yin qoidalari: boshqaruv, botlar, aylanalar, to'qnashuv. */
class Game {
    static final int SONI = 6, AYLANA = 3;
    final Trek trek;
    final Mashina[] m = new Mashina[SONI];
    int men = 0;
    volatile boolean chap, ong, gaz, tormoz;
    volatile float sanoq = 3.99f;
    volatile float vaqt = 0;
    volatile float zarba = 0;
    volatile boolean yurdi = true;
    Net net;

    Game(int karta, int men, Net net) {
        trek = new Trek(karta);
        this.men = men;
        this.net = net;
        for (int i = 0; i < SONI; i++) {
            Mashina c = m[i] = new Mashina();
            int idx = (Trek.N - 4 - (i / 2) * 5) % Trek.N;
            float yon = (i % 2 == 0 ? -3f : 3f);
            c.idx = idx;
            c.otgan = idx - Trek.N;
            c.x = trek.x[idx] - trek.dz[idx] * yon;
            c.z = trek.z[idx] + trek.dx[idx] * yon;
            c.nx = c.x;
            c.nz = c.z;
            c.burchak = c.nb = (float) Math.atan2(trek.dx[idx], trek.dz[idx]);
            c.tur = i == men ? 0 : 1;
            c.kuch = 0.80f + 0.035f * i;
            c.chiziq = yon;
        }
    }

    synchronized void yangila(float dt) {
        if (net != null) net.qabul(this);
        if (sanoq > 0) {
            if (net == null || net.boshlandi) sanoq -= dt;
            if (net != null) net.yubor(this);
            return;
        }
        vaqt += dt;
        zarba = Math.max(0, zarba - dt * 3);
        boolean boshliq = net == null || net.host;
        for (int i = 0; i < SONI; i++) {
            Mashina c = m[i];
            if (c.tur == 2 || (c.tur == 1 && !boshliq)) {       // tarmoqdan keladi
                c.x += (c.nx - c.x) * Math.min(1, dt * 10);
                c.z += (c.nz - c.z) * Math.min(1, dt * 10);
                c.burchak += burchakFarq(c.nb, c.burchak) * Math.min(1, dt * 10);
            } else {
                float g, t, r;
                if (i == men && c.vaqt < 0) {
                    g = gaz ? 1 : 0;
                    t = tormoz ? 1 : 0;
                    r = (chap ? 1 : 0) - (ong ? 1 : 0);
                } else {                                        // bot
                    int oldi = (c.idx + 9) % Trek.N, uzoq = (c.idx + 24) % Trek.N;
                    float tx = trek.x[oldi] - trek.dz[oldi] * c.chiziq * 0.7f;
                    float tz = trek.z[oldi] + trek.dx[oldi] * c.chiziq * 0.7f;
                    float f = burchakFarq((float) Math.atan2(tx - c.x, tz - c.z), c.burchak);
                    r = Math.max(-1, Math.min(1, f * 3));
                    float egrilik = 1 - (trek.dx[uzoq] * trek.dx[c.idx] + trek.dz[uzoq] * trek.dz[c.idx]);
                    float chegara = (46 - Math.min(20, egrilik * 24)) * c.kuch;
                    g = c.tezlik < chegara ? 1 : 0;
                    t = c.tezlik > chegara + 6 ? 1 : 0;
                }
                hisobla(c, g, t, r, dt);
            }
            int yangi = trek.yaqin(c.x, c.z, c.idx);
            int d = yangi - c.idx;
            if (d > Trek.N / 2) d -= Trek.N;
            if (d < -Trek.N / 2) d += Trek.N;
            c.otgan += d;
            c.idx = yangi;
            c.aylana = Math.max(0, c.otgan / Trek.N);
            if (c.vaqt < 0 && c.otgan >= AYLANA * Trek.N) c.vaqt = vaqt;
        }
        toqnashuv();
        if (net != null) net.yubor(this);
    }

    private void hisobla(Mashina c, float g, float t, float r, float dt) {
        c.tezlik += (g * 22 - t * 40) * dt;
        c.tezlik -= c.tezlik * 0.35f * dt;
        if (g == 0) c.tezlik -= Math.signum(c.tezlik) * 4 * dt;
        c.tezlik = Math.max(-12, Math.min(52, c.tezlik));
        c.burchak += r * 1.9f * dt * Math.max(-1, Math.min(1, c.tezlik / 14));
        c.x += Math.sin(c.burchak) * c.tezlik * dt;
        c.z += Math.cos(c.burchak) * c.tezlik * dt;
        int i = trek.yaqin(c.x, c.z, c.idx);
        float nx = -trek.dz[i], nz = trek.dx[i];
        float yon = (c.x - trek.x[i]) * nx + (c.z - trek.z[i]) * nz;
        if (Math.abs(yon) > Trek.YARIM) c.tezlik -= c.tezlik * 1.2f * dt;     // yo'ldan chiqdi
        float chek = Trek.YARIM + 4;
        if (Math.abs(yon) > chek) {                                          // to'siqqa urildi
            float ortiq = yon - Math.signum(yon) * chek;
            c.x -= nx * ortiq;
            c.z -= nz * ortiq;
            if (c == m[men] && c.tezlik > 15) zarba = 1;
            c.tezlik *= 0.9f;
        }
    }

    private void toqnashuv() {
        for (int i = 0; i < SONI; i++)
            for (int j = i + 1; j < SONI; j++) {
                Mashina a = m[i], b = m[j];
                float dx = b.x - a.x, dz = b.z - a.z, d = (float) Math.hypot(dx, dz);
                if (d < 2.8f && d > 0.01f) {
                    float s = (2.8f - d) / 2 / d;
                    a.x -= dx * s; a.z -= dz * s;
                    b.x += dx * s; b.z += dz * s;
                    if ((i == men || j == men) && Math.abs(a.tezlik - b.tezlik) > 6) zarba = 1;
                }
            }
    }

    static float burchakFarq(float a, float b) {
        float f = a - b;
        while (f > Math.PI) f -= 2 * (float) Math.PI;
        while (f < -Math.PI) f += 2 * (float) Math.PI;
        return f;
    }

    int orin() {
        Mashina c = m[men];
        int o = 1;
        for (Mashina b : m) {
            if (b == c) continue;
            boolean oldinda = b.vaqt >= 0 ? (c.vaqt < 0 || b.vaqt < c.vaqt) : (c.vaqt < 0 && b.otgan > c.otgan);
            if (oldinda) o++;
        }
        return o;
    }
}
