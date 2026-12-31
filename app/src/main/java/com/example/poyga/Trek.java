package com.example.poyga;

/** 4 ta karta: trassa nuqtalari va ranglari. */
class Trek {
    static final String[] NOMI = {"TOSHKENT", "CHO'L", "QOR", "TUNGI YO'L"};
    static final float YARIM = 7f;   // yo'l kengligining yarmi
    static final int N = 400;

    final int id;
    final float[] x = new float[N], z = new float[N], dx = new float[N], dz = new float[N];

    private static final float[][][] NUQTA = {
        {{0,0},{90,0},{120,30},{120,90},{70,100},{60,60},{20,60},{10,120},{-70,120},{-90,60},{-60,0}},
        {{0,0},{110,-10},{150,50},{110,100},{130,160},{50,180},{-20,120},{-100,140},{-130,70},{-80,10}},
        {{0,0},{80,0},{110,40},{70,70},{110,120},{60,160},{0,110},{-50,150},{-110,110},{-70,60},{-100,10}},
        {{0,0},{130,0},{160,40},{130,75},{50,55},{20,100},{80,140},{40,180},{-60,160},{-90,90},{-60,20}}};

    Trek(int id) {
        this.id = id;
        float[][] p = NUQTA[id];
        int n = p.length;
        for (int i = 0; i < N; i++) {
            float s = (float) i * n / N;
            int k = (int) s;
            float t = s - k;
            float[] a = p[(k + n - 1) % n], b = p[k % n], c = p[(k + 1) % n], d = p[(k + 2) % n];
            x[i] = egri(a[0], b[0], c[0], d[0], t) * 1.6f;
            z[i] = egri(a[1], b[1], c[1], d[1], t) * 1.6f;
        }
        for (int i = 0; i < N; i++) {
            float vx = x[(i + 1) % N] - x[i], vz = z[(i + 1) % N] - z[i];
            float l = (float) Math.hypot(vx, vz);
            dx[i] = vx / l;
            dz[i] = vz / l;
        }
    }

    private static float egri(float a, float b, float c, float d, float t) {
        return 0.5f * (2 * b + (c - a) * t + (2 * a - 5 * b + 4 * c - d) * t * t + (3 * b - a - 3 * c + d) * t * t * t);
    }

    /** eski indeks atrofidan eng yaqin trassa nuqtasini topadi */
    int yaqin(float px, float pz, int eski) {
        int eng = eski;
        float m = Float.MAX_VALUE;
        for (int k = -8; k <= 14; k++) {
            int i = (eski + k + N) % N;
            float d = (x[i] - px) * (x[i] - px) + (z[i] - pz) * (z[i] - pz);
            if (d < m) { m = d; eng = i; }
        }
        return eng;
    }
}
