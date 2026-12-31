package com.example.poyga;

import android.opengl.GLES20;
import android.opengl.GLSurfaceView;
import android.opengl.Matrix;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.FloatBuffer;
import java.util.ArrayList;
import java.util.Random;
import javax.microedition.khronos.egl.EGLConfig;
import javax.microedition.khronos.opengles.GL10;

/** 3D chizish: yorug'lik, tuman, yo'l, manzara va mashinalar. */
class Chizuvchi implements GLSurfaceView.Renderer {
    private final Game g;
    private int prog, aP, aN, aC, uMVP, uM, uTuman, uNur, uKoz, uChaq, uNam, uAks, uOsmon;
    private int prog2, bP, bU, bC, bM, bDumaloq;
    private int osm, oP, oOng, oTepaV, oOld, oUf, oTep, oQuyosh, oVaqt;
    private int kino, kP, kT, kTez, kPx, kRasm;
    private Tor dunyo, zamin, gildirak;
    private final Tor[] korpus = new Tor[Game.SONI];
    private final float[] pv = new float[16], proj = new float[16], view = new float[16], model = new float[16], mvp = new float[16];
    private final float[] birlik = new float[16], gm = new float[16], am = new float[16];
    private long oldin;
    private float kx, kz, kb;
    private final FloatBuffer zarra = bufer(9000), soyalar = bufer(12000);
    private int zSoni, sSoni;
    private final FloatBuffer ekran = bufer(12);
    private final ArrayList<float[]> chiroqlar = new ArrayList<>();
    private final float[][] tutun = new float[160][5];
    private int tutunI;
    private final float[][] yogin = new float[700][3];
    private final Random tasodif = new Random();
    private float chaqmoq, vaqtY;
    private int eni, boyi, feni, fboyi, fbo, rasm, chuqur;

    //                      TOSHKENT (qishki oqshom)  CHO'L             QOR               TUN
    private static final float[][] OSMON = {{.90f,.66f,.55f}, {.80f,.86f,.93f}, {.72f,.79f,.90f}, {.20f,.16f,.24f}};
    private static final float[][] TEPA = {{.24f,.27f,.45f}, {.22f,.48f,.88f}, {.36f,.50f,.76f}, {.02f,.03f,.09f}};
    private static final float[][] YER = {{.80f,.81f,.86f}, {.87f,.70f,.42f}, {.93f,.95f,.98f}, {.07f,.09f,.14f}};
    private static final float[] NUR = {.82f, 1.05f, 1f, .6f};
    private static final float[] NAM = {1f, 0f, .35f, .9f};   // yo'l qanchalik ho'l
    static final float[][] RANG = {{.62f,.04f,.08f}, {.05f,.25f,.70f}, {.95f,.68f,.04f}, {.06f,.50f,.24f}, {.10f,.10f,.13f}, {.85f,.86f,.90f}};

    private static FloatBuffer bufer(int nuqta) {
        return ByteBuffer.allocateDirect(nuqta * 36).order(ByteOrder.nativeOrder()).asFloatBuffer();
    }

    Chizuvchi(Game g) { this.g = g; }

    /** uchburchaklar to'plami: x,y,z, normal, rang */
    private static class Tor {
        final ArrayList<float[]> v = new ArrayList<>();
        FloatBuffer f;
        int soni;

        void uch(float[] a, float[] b, float[] c, float[] r, float yor) {
            float ux = b[0]-a[0], uy = b[1]-a[1], uz = b[2]-a[2], wx = c[0]-a[0], wy = c[1]-a[1], wz = c[2]-a[2];
            float nx = uy*wz-uz*wy, ny = uz*wx-ux*wz, nz = ux*wy-uy*wx;
            float l = (float) Math.sqrt(nx*nx+ny*ny+nz*nz);
            if (l < 1e-6f) return;
            for (float[] p : new float[][]{a, b, c}) v.add(new float[]{p[0], p[1], p[2], nx/l, ny/l, nz/l, r[0], r[1], r[2], yor});
        }

        void tort(float[] a, float[] b, float[] c, float[] d, float[] r, float yor) { uch(a, b, c, r, yor); uch(a, c, d, r, yor); }

        /** pastki va ustki kengligi har xil quti (old tomoni +z) */
        void quti(float x, float y, float z, float w, float h, float d, float ust, float[] r, float yor) {
            float a = w/2, b = d/2, ua = a*ust, ub = b*ust, t = y+h;
            float[] p0={x-a,y,z-b}, p1={x+a,y,z-b}, p2={x+a,y,z+b}, p3={x-a,y,z+b};
            float[] q0={x-ua,t,z-ub}, q1={x+ua,t,z-ub}, q2={x+ua,t,z+ub}, q3={x-ua,t,z+ub};
            tort(q0,q3,q2,q1,r,yor);
            tort(p3,p2,q2,q3,r,yor);
            tort(p1,p0,q0,q1,r,yor);
            tort(p2,p1,q1,q2,r,yor);
            tort(p0,p3,q3,q0,r,yor);
        }

        Tor tayyor() {
            soni = v.size();
            f = ByteBuffer.allocateDirect(soni * 40).order(ByteOrder.nativeOrder()).asFloatBuffer();
            for (float[] p : v) f.put(p);
            v.clear();
            return this;
        }
    }

    private static float[] c(float r, float g, float b) { return new float[]{r, g, b}; }

    private void dunyoYasa() {
        Tor t = new Tor();
        Trek k = g.trek;
        int id = k.id;
        float[] yer = YER[id];
        Tor zt = new Tor();
        zt.tort(c(-600,-.05f,-500), c(-600,-.05f,800), c(800,-.05f,800), c(800,-.05f,-500), yer, -.3f);
        float w = Trek.YARIM;
        float[] asfalt = id == 2 ? c(.30f,.33f,.40f) : id == 1 ? c(.27f,.25f,.25f) : id == 3 ? c(.09f,.09f,.12f) : c(.15f,.15f,.18f);
        for (int i = 0; i < Trek.N; i++) tasma(zt, k, i, (i + 1) % Trek.N, -w, w, 0, asfalt, -.5f);
        for (int i = 0; i < Trek.N; i++) {
            int j = (i + 1) % Trek.N;
            float[] chet = (i / 4) % 2 == 0 ? (id == 3 ? c(0,.9f,1) : c(.62f,.08f,.08f)) : (id == 3 ? c(1,.1f,.8f) : c(.78f,.78f,.80f));
            float yor = id == 3 ? 1 : 0;
            tasma(zt, k, i, j, -w-1, -w, 0, chet, yor);
            tasma(zt, k, i, j, w, w+1, 0, chet, yor);
            if ((i / 3) % 2 == 0) tasma(zt, k, i, j, -.18f, .18f, 0, c(.82f,.80f,.66f), yor * .6f);
        }
        for (int s = 0; s < 2; s++)                       // start chizig'i (shaxmat)
            for (int n = 0; n < 14; n++)
                if ((n + s) % 2 == 0) tasma(zt, k, s, s + 1, -w + n, -w + n + 1, 0, c(1,1,1), .3f);
        float nx = -k.dz[0], nz = k.dx[0];
        for (int yon = -1; yon <= 1; yon += 2) t.quti(k.x[0]+nx*yon*(w+2), 0, k.z[0]+nz*yon*(w+2), 1, 9, 1, 1, c(.85f,.85f,.9f), 0);
        for (int n = -8; n <= 8; n++) t.quti(k.x[0]+nx*n, 7.6f, k.z[0]+nz*n, 1.1f, 1.4f, 1.1f, 1, n % 2 == 0 ? c(.9f,.1f,.1f) : c(1,1,1), .3f);

        Random r = new Random(7 + id);
        int qoyildi = 0;
        sSoni = 0;
        soyalar.clear();
        for (int urinish = 0; urinish < 5000 && qoyildi < 230; urinish++) {
            float x = -260 + r.nextFloat() * 560, z = -90 + r.nextFloat() * 450;
            float eng = 1e9f;
            for (int i = 0; i < Trek.N; i += 3) eng = Math.min(eng, (float) Math.hypot(k.x[i]-x, k.z[i]-z));
            if (eng < 19) continue;
            qoyildi++;
            float s = .8f + r.nextFloat() * .7f;
            if (id == 0 || id == 3) {                      // minoralar va archalar
                if (r.nextInt(3) == 0 && id == 0) { archa(t, x, z, s, c(.13f,.27f,.23f)); soyaQosh(x, .02f, z, 3.4f*s, 3.4f*s, .5f); }
                else {
                    float h = 10 + r.nextFloat() * 30, en = 6 + r.nextFloat() * 5;
                    float[] rang = id == 3 ? c(.12f,.13f,.22f) : c(.30f+r.nextFloat()*.35f, .27f+r.nextFloat()*.28f, .28f+r.nextFloat()*.28f);
                    t.quti(x, 0, z, en, h, en, 1, rang, 0);
                    t.quti(x, h, z, en*.6f, 1.2f, en*.6f, 1, rang, 0);
                    soyaQosh(x, .02f, z, en, en, .7f);
                    if (eng < 70) oynalar(t, x, z, en, h, id, r);
                    else for (float y = 2; y < h - 1.5f; y += 4) t.quti(x, y, z, en + .12f, 1, en + .12f, 1, c(.75f,.58f,.34f), .6f);
                }
            } else if (id == 1) {                           // kaktus va qoyalar
                if (r.nextInt(4) == 0) t.quti(x, 0, z, 9*s, 7*s, 9*s, .45f, c(.72f,.45f,.27f), 0);
                else {
                    float[] y = c(.2f,.55f,.25f);
                    t.quti(x, 0, z, 1.1f*s, 6*s, 1.1f*s, .9f, y, 0);
                    t.quti(x+1.2f*s, 2.5f*s, z, 2*s, .8f*s, .8f*s, 1, y, 0);
                    t.quti(x+2*s, 2.5f*s, z, .8f*s, 2.6f*s, .8f*s, 1, y, 0);
                }
            } else { archa(t, x, z, s, r.nextBoolean() ? c(.14f,.36f,.28f) : c(.2f,.45f,.35f)); soyaQosh(x, .02f, z, 3.4f*s, 3.4f*s, .45f); }
        }
        for (int i = 0; i < 26; i++) {                      // uzoqdagi tog'lar
            double a = i * Math.PI * 2 / 26;
            float x = 20 + (float) Math.cos(a) * 430, z = 130 + (float) Math.sin(a) * 430, h = 50 + r.nextFloat() * 60;
            float[] tog = id == 1 ? c(.70f,.48f,.34f) : id == 3 ? c(.05f,.06f,.14f) : c(.42f,.50f,.66f);
            t.quti(x, 0, z, 130, h, 130, .04f, tog, 0);
            if (id == 2) t.quti(x, h*.72f, z, 130*.31f, h*.29f, 130*.31f, .12f, c(.97f,.98f,1), 0);
        }
        chiroqlar.clear();
        for (int i = 6; i < Trek.N; i += 14) {              // ko'cha chiroqlari
            float yon = (i / 14) % 2 == 0 ? 1 : -1;
            float x = k.x[i] - k.dz[i] * yon * (w + 5), z = k.z[i] + k.dx[i] * yon * (w + 5);
            t.quti(x, 0, z, .3f, 7, .3f, .7f, c(.25f,.27f,.32f), -1);
            t.quti(x, 7, z, 1.1f, .35f, 1.1f, .7f, c(1,.86f,.55f), 1);
            if (id != 1) chiroqlar.add(new float[]{x, 7.1f, z});
        }
        dunyo = t.tayyor();
        zamin = zt.tayyor();
    }

    /** har bir deraza alohida, ba'zilari yonib turadi */
    private static void oynalar(Tor t, float x, float z, float en, float h, int id, Random r) {
        float a = en / 2 + .06f;
        for (float y = 1.6f; y < h - 1.8f; y += 2.8f)
            for (float u = -en / 2 + .6f; u < en / 2 - 1.2f; u += 1.9f) {
                for (int yuz = 0; yuz < 4; yuz++) {
                    boolean yoniq = r.nextInt(10) < (id == 3 ? 5 : 4);
                    float[] rang = !yoniq ? c(.10f,.13f,.21f) : id == 3 && r.nextInt(3) == 0 ? c(.35f,.8f,1) : c(1,.76f,.38f);
                    float[] p0 = devor(x, z, a, u, y, yuz), p1 = devor(x, z, a, u + 1.2f, y, yuz);
                    float[] p2 = devor(x, z, a, u + 1.2f, y + 1.7f, yuz), p3 = devor(x, z, a, u, y + 1.7f, yuz);
                    t.tort(p0, p1, p2, p3, rang, yoniq ? .92f : -1);
                }
            }
    }

    private static float[] devor(float x, float z, float a, float u, float y, int yuz) {
        if (yuz == 0) return new float[]{x + u, y, z + a};
        if (yuz == 1) return new float[]{x + u, y, z - a};
        if (yuz == 2) return new float[]{x + a, y, z + u};
        return new float[]{x - a, y, z + u};
    }

    private void soyaQosh(float x, float y, float z, float a, float b, float kuch) {
        if (sSoni > 11900) return;
        int[][] q = {{-1,-1},{1,-1},{1,1},{-1,-1},{1,1},{-1,1}};
        for (int[] e : q) {
            soyalar.put(x + a*e[0]).put(y).put(z + b*e[1]).put(e[0]).put(e[1]).put(.02f).put(.02f).put(.05f).put(kuch);
            sSoni++;
        }
    }

    /** yumaloq kesimli silliq kuzov: har bo'lim {z, yarim eni, pasti, tepasi} */
    private static void kuzov(Tor t, float[][] b, float[] r, float yor) {
        int n = 20;
        for (int i = 0; i + 1 < b.length; i++)
            for (int j = 0; j < n; j++) {
                float[] p0 = halqa(b[i], j, n), p1 = halqa(b[i], j+1, n), p2 = halqa(b[i+1], j+1, n), p3 = halqa(b[i+1], j, n);
                t.tort(p0, p1, p2, p3, r, yor);
            }
        for (int e = 0; e < b.length; e += b.length - 1) {
            float[] m = {0, (b[e][2] + b[e][3]) / 2, b[e][0]};
            for (int j = 0; j < n; j++) t.uch(m, halqa(b[e], j, n), halqa(b[e], j+1, n), r, yor);
        }
    }

    private static float[] halqa(float[] b, int j, int n) {
        double a = Math.PI * 2 * j / n;
        double co = Math.cos(a), si = Math.sin(a);
        float x = (float) (Math.signum(co) * Math.pow(Math.abs(co), .55)) * b[1];
        float y = (b[2] + b[3]) / 2 + (float) (Math.signum(si) * Math.pow(Math.abs(si), .6)) * (b[3] - b[2]) / 2;
        return new float[]{x, y, b[0]};
    }

    private void archa(Tor t, float x, float z, float s, float[] rang) {
        t.quti(x, 0, z, .8f*s, 2*s, .8f*s, 1, c(.4f,.26f,.15f), 0);
        for (int i = 0; i < 3; i++) {
            t.quti(x, (1.6f + i*1.7f)*s, z, (4.6f - i*1.2f)*s, 2.4f*s, (4.6f - i*1.2f)*s, .1f, rang, 0);
            if (g.trek.id == 2 || g.trek.id == 0) t.quti(x, (3f + i*1.7f)*s, z, (2f - i*.5f)*s, 1.05f*s, (2f - i*.5f)*s, .1f, c(1,1,1), 0);
        }
    }

    private static void tasma(Tor t, Trek k, int i, int j, float a, float b, float y, float[] r, float yor) {
        float[] p0 = {k.x[i]-k.dz[i]*a, y, k.z[i]+k.dx[i]*a}, p1 = {k.x[i]-k.dz[i]*b, y, k.z[i]+k.dx[i]*b};
        float[] p2 = {k.x[j]-k.dz[j]*b, y, k.z[j]+k.dx[j]*b}, p3 = {k.x[j]-k.dz[j]*a, y, k.z[j]+k.dx[j]*a};
        t.tort(p0, p1, p2, p3, r, yor);
    }

    private void mashinaYasa() {
        for (int i = 0; i < Game.SONI; i++) {
            Tor t = new Tor();
            float[] r = RANG[i];
            kuzov(t, new float[][]{{-2.1f,.80f,.55f,1.05f}, {-1.8f,1.05f,.42f,1.18f}, {-.8f,1.08f,.40f,1.16f}, {.6f,1.06f,.40f,1.12f},
                    {1.5f,1.02f,.42f,.98f}, {2.0f,.85f,.46f,.82f}, {2.25f,.55f,.52f,.70f}}, r, -1);
            kuzov(t, new float[][]{{-1.55f,.60f,1.02f,1.20f}, {-1.0f,.80f,1.02f,1.74f}, {-.2f,.82f,1.02f,1.82f}, {.4f,.76f,1.02f,1.62f}, {1.05f,.62f,1.0f,1.12f}},
                    c(.10f,.16f,.26f), -1);
            kuzov(t, new float[][]{{-.95f,.55f,1.70f,1.80f}, {-.2f,.62f,1.76f,1.88f}, {.25f,.52f,1.66f,1.76f}}, r, -1);
            t.quti(0, 1.13f, 1.0f, .3f, .04f, 1.0f, 1, c(1,1,1), -1);
            t.quti(0, 1.45f, -1.9f, 2.2f, .12f, .5f, 1, r, -1);
            for (int s = -1; s <= 1; s += 2) {
                t.quti(s*.8f, 1.1f, -1.9f, .12f, .38f, .2f, 1, c(.1f,.1f,.1f), 0);
                t.quti(s*.55f, .66f, 2.17f, .34f, .16f, .06f, 1, c(1,.97f,.7f), 1);
                t.quti(s*.5f, .78f, -2.12f, .42f, .16f, .06f, 1, c(1,.1f,.05f), 1);
            }
            t.quti(0, .80f, -2.13f, 1.5f, .07f, .06f, 1, c(1,.08f,.06f), 1);
            t.quti(0, .56f, -2.14f, .78f, .18f, .04f, 1, c(.93f,.94f,.96f), .7f);
            t.quti(0, .60f, -2.165f, .5f, .09f, .02f, 1, c(.08f,.09f,.12f), 0);
            t.quti(0, .28f, -1.95f, 1.8f, .2f, .3f, 1, c(.05f,.05f,.06f), 0);
            korpus[i] = t.tayyor();
        }
        Tor w = new Tor();                                  // g'ildirak: 12 qirrali silindr, o'qi x
        float[] qora = c(.07f,.07f,.08f), disk = c(.75f,.77f,.8f);
        for (int i = 0; i < 12; i++) {
            double a = i * Math.PI / 6, b = (i + 1) * Math.PI / 6;
            float y1 = (float) Math.cos(a)*.52f, z1 = (float) Math.sin(a)*.52f, y2 = (float) Math.cos(b)*.52f, z2 = (float) Math.sin(b)*.52f;
            float[] l1={-.25f,y1,z1}, l2={-.25f,y2,z2}, o1={.25f,y1,z1}, o2={.25f,y2,z2};
            w.tort(l1, o1, o2, l2, qora, 0);
            float[] rang = i % 4 == 0 ? qora : disk;
            w.uch(c(.26f,0,0), c(.26f,y1*.65f,z1*.65f), c(.26f,y2*.65f,z2*.65f), rang, 0);
            w.uch(c(-.26f,0,0), c(-.26f,y2*.65f,z2*.65f), c(-.26f,y1*.65f,z1*.65f), rang, 0);
            w.uch(c(.25f,0,0), o1, o2, qora, 0);
            w.uch(c(-.25f,0,0), l2, l1, qora, 0);
        }
        gildirak = w.tayyor();
    }

    private static final String SHOVQIN =
            "float h(vec2 p){ return fract(sin(dot(p,vec2(12.9898,78.233)))*43758.5453); }"
          + "float sh(vec2 p){ vec2 i=floor(p), f=fract(p); f=f*f*(3.0-2.0*f);"
          + "return mix(mix(h(i),h(i+vec2(1.0,0.0)),f.x), mix(h(i+vec2(0.0,1.0)),h(i+vec2(1.0,1.0)),f.x), f.y); }";

    static final String VS = "uniform mat4 uMVP,uM; attribute vec3 aP,aN; attribute vec4 aC; varying vec3 vN,vW; varying vec4 vC;"
          + "void main(){ vW=(uM*vec4(aP,1.0)).xyz; vN=(uM*vec4(aN,0.0)).xyz; vC=aC; gl_Position=uMVP*vec4(aP,1.0); }";

    static final String FS = "precision highp float; uniform vec3 uTuman,uKoz,uOsmon; uniform float uNur,uChaq,uNam,uAks;"
          + "varying vec3 vN,vW; varying vec4 vC;" + SHOVQIN
          + "void main(){ vec3 n=normalize(vN); vec3 v=normalize(uKoz-vW); vec3 rang=vC.rgb; float alfa=1.0; float nam=0.0;"
          + "bool yol = vC.a<-0.45 && vC.a>-0.55; bool yer = vC.a<-0.25 && vC.a>-0.35;"
          + "if(yol){"                                             // shovqinli asfalt, yoriq, chok, ho'l joy
          + " vec2 p=vW.xz; float don=sh(p*7.0); rang*=0.78+0.3*don+0.2*sh(p*0.6);"
          + " float yoriq=1.0-smoothstep(0.0,0.035,abs(sh(p*0.55)+0.3*sh(p*2.3)-0.65)); yoriq*=step(0.55,sh(p*0.09));"
          + " float chok=1.0-smoothstep(0.0,0.06,abs(fract((p.x+p.y)*0.055)-0.5)*3.0);"
          + " rang*=1.0-0.55*yoriq-0.25*chok;"
          + " nam=smoothstep(0.38,0.62,sh(p*0.11)*0.7+sh(p*0.37)*0.3)*uNam;"
          + " vec2 g=vec2(sh(p*3.0+vec2(5.2,0.0))-0.5, sh(p*3.0+vec2(0.0,9.1))-0.5);"
          + " n=normalize(vec3(g.x*(0.5-0.45*nam), 1.0, g.y*(0.5-0.45*nam))); rang*=1.0-0.35*nam; }"
          + "else { if(dot(n,v)<0.0) n=-n; if(yer) rang*=0.9+0.12*sh(vW.xz*2.0)+0.1*sh(vW.xz*0.13); }"
          + "vec3 L=normalize(vec3(0.45,0.55,0.3)); float d=max(dot(n,L),0.0);"
          + "float ao = (yol||yer) ? 1.0 : mix(0.55,1.0,clamp(abs(vW.y)/2.2,0.0,1.0));"   // pastki qismlar to'qroq
          + "vec3 yorug=uOsmon*(0.22+0.22*n.y)+vec3(0.30)+vec3(1.0,0.82,0.66)*d*0.6;"
          + "vec3 c=rang*yorug*uNur*ao;"
          + "float fr=pow(1.0-max(dot(n,v),0.0),3.0); float s=max(dot(n,normalize(L+v)),0.0);"
          + "if(vC.a<-0.75){ vec3 q=reflect(-v,n); vec3 aks=mix(uTuman,uOsmon,clamp(q.y*1.5,0.0,1.0));"
          + " if(q.y<0.0) aks=rang*0.3; c+=aks*(0.12+0.75*fr)+vec3(pow(s,60.0)); }"
          + "if(yol){ c+=vec3(1.0,0.8,0.6)*pow(s,mix(12.0,180.0,nam))*(0.1+0.9*nam);"
          + " c=mix(c,uTuman,nam*fr*0.55); alfa=1.0-nam*clamp(0.22+fr*0.6,0.0,0.62); }"
          + "if(vC.a>0.0) c=mix(c,vC.rgb*1.25,vC.a);"
          + "c+=vec3(0.55,0.6,0.8)*uChaq;"
          + "c*=1.0-0.35*uAks;"
          + "float tm=clamp((distance(vW,uKoz)-60.0)/330.0,0.0,0.92);"
          + "c=mix(c,uTuman,tm); gl_FragColor=vec4(c,mix(alfa,1.0,tm)); }";

    static final String VS2 = "uniform mat4 uM; attribute vec3 aP; attribute vec2 aU; attribute vec4 aC; varying vec2 vU; varying vec4 vC;"
          + "void main(){ vU=aU; vC=aC; gl_Position=uM*vec4(aP,1.0); }";
    static final String FS2 = "precision mediump float; uniform float uD; varying vec2 vU; varying vec4 vC;"
          + "void main(){ float k=mix(1.0,smoothstep(0.0,0.85,1.0-length(vU)),uD); gl_FragColor=vec4(vC.rgb,vC.a*k); }";

    // osmon: gradient, quyosh va bulutlar
    static final String VSO = "attribute vec2 aP; varying vec2 vP; void main(){ vP=aP; gl_Position=vec4(aP,0.0,1.0); }";
    static final String FSO = "precision mediump float; uniform vec3 uOng,uTepaV,uOld,uUfq,uTepa; uniform float uQuyosh,uVaqt;"
          + "varying vec2 vP;" + SHOVQIN
          + "void main(){ vec3 d=normalize(uOld+uOng*vP.x+uTepaV*vP.y); float y=clamp(d.y,0.0,1.0);"
          + "vec3 c=mix(uUfq,uTepa,pow(y,0.55));"
          + "float q=max(dot(d,normalize(vec3(0.3,0.12,1.0))),0.0);"
          + "c+=vec3(1.0,0.62,0.32)*(pow(q,300.0)*1.2+pow(q,8.0)*0.4)*uQuyosh;"
          + "vec2 p=d.xz/(y+0.12)*1.4+vec2(uVaqt*0.01,0.0);"
          + "float b=sh(p)*0.55+sh(p*2.3)*0.3+sh(p*5.1)*0.15;"
          + "b=smoothstep(0.48,0.78,b)*smoothstep(0.02,0.18,y);"
          + "c=mix(c,mix(uUfq,vec3(1.0,0.9,0.85),0.45*uQuyosh),b*0.75);"
          + "gl_FragColor=vec4(c,1.0); }";

    // kino filtri: harakat xiraligi, nur taralishi, rang tuzatish
    static final String VSK = "attribute vec2 aP; varying vec2 vT; void main(){ vT=aP*0.5+0.5; gl_Position=vec4(aP,0.0,1.0); }";
    static final String FSK = "precision mediump float; uniform sampler2D uT; uniform float uTez; uniform vec2 uPx; varying vec2 vT;"
          + "vec3 nur(vec2 o){ return max(texture2D(uT,vT+o*uPx).rgb-0.72,0.0); }"
          + "void main(){ vec2 d=vT-vec2(0.5,0.5); float m=uTez*0.07*smoothstep(0.18,0.65,length(d));"
          + "vec3 c=vec3(0.0); for(int i=0;i<6;i++) c+=texture2D(uT,vT-d*m*float(i)/5.0).rgb; c/=6.0;"
          + "vec3 b=nur(vec2(5.0,0.0))+nur(vec2(-5.0,0.0))+nur(vec2(0.0,5.0))+nur(vec2(0.0,-5.0))"
          + "+nur(vec2(9.0,9.0))+nur(vec2(-9.0,9.0))+nur(vec2(9.0,-9.0))+nur(vec2(-9.0,-9.0));"
          + "c+=b*0.28;"
          + "float g=dot(c,vec3(0.3,0.59,0.11)); c=mix(vec3(g),c,1.12);"
          + "c*=mix(vec3(0.90,0.96,1.12),vec3(1.10,1.01,0.90),smoothstep(0.15,0.85,g));"
          + "c=clamp((c-0.5)*1.10+0.5,0.0,1.0);"
          + "c*=1.0-0.55*dot(d,d);"
          + "gl_FragColor=vec4(c,1.0); }";

    private static int dastur(String v, String f) {
        int p = GLES20.glCreateProgram();
        GLES20.glAttachShader(p, shader(GLES20.GL_VERTEX_SHADER, v));
        GLES20.glAttachShader(p, shader(GLES20.GL_FRAGMENT_SHADER, f));
        GLES20.glLinkProgram(p);
        int[] ok = new int[1];
        GLES20.glGetProgramiv(p, GLES20.GL_LINK_STATUS, ok, 0);
        if (ok[0] == 0) android.util.Log.e("Poyga", GLES20.glGetProgramInfoLog(p));
        return p;
    }

    private static int shader(int tur, String s) {
        int i = GLES20.glCreateShader(tur);
        GLES20.glShaderSource(i, s);
        GLES20.glCompileShader(i);
        return i;
    }

    private static int u(int p, String n) { return GLES20.glGetUniformLocation(p, n); }

    @Override
    public void onSurfaceCreated(GL10 gl, EGLConfig cfg) {
        prog = dastur(VS, FS);
        aP = GLES20.glGetAttribLocation(prog, "aP");
        aN = GLES20.glGetAttribLocation(prog, "aN");
        aC = GLES20.glGetAttribLocation(prog, "aC");
        uMVP = u(prog, "uMVP"); uM = u(prog, "uM"); uTuman = u(prog, "uTuman"); uNur = u(prog, "uNur"); uKoz = u(prog, "uKoz");
        uChaq = u(prog, "uChaq"); uNam = u(prog, "uNam"); uAks = u(prog, "uAks"); uOsmon = u(prog, "uOsmon");
        prog2 = dastur(VS2, FS2);
        bP = GLES20.glGetAttribLocation(prog2, "aP");
        bU = GLES20.glGetAttribLocation(prog2, "aU");
        bC = GLES20.glGetAttribLocation(prog2, "aC");
        bM = u(prog2, "uM"); bDumaloq = u(prog2, "uD");
        osm = dastur(VSO, FSO);
        oP = GLES20.glGetAttribLocation(osm, "aP");
        oOng = u(osm, "uOng"); oTepaV = u(osm, "uTepaV"); oOld = u(osm, "uOld"); oUf = u(osm, "uUfq"); oTep = u(osm, "uTepa");
        oQuyosh = u(osm, "uQuyosh"); oVaqt = u(osm, "uVaqt");
        kino = dastur(VSK, FSK);
        kP = GLES20.glGetAttribLocation(kino, "aP");
        kRasm = u(kino, "uT"); kTez = u(kino, "uTez"); kPx = u(kino, "uPx");
        ekran.clear();
        ekran.put(new float[]{-1,-1, 1,-1, 1,1, -1,-1, 1,1, -1,1});
        fbo = 0;
        Matrix.setIdentityM(birlik, 0);
        for (float[] q : yogin) { q[0] = tasodif.nextFloat() * 60 - 30; q[1] = tasodif.nextFloat() * 20; q[2] = tasodif.nextFloat() * 60 - 30; }
        dunyoYasa();
        mashinaYasa();
        oldin = System.nanoTime();
        kb = g.m[g.men].burchak;
    }

    @Override
    public void onSurfaceChanged(GL10 gl, int w, int h) {
        eni = w;
        boyi = h;
        Matrix.perspectiveM(proj, 0, 62, (float) w / h, 1f, 900);
        // sahna avval rasmga chiziladi, keyin kino filtri qo'llanadi
        float k = Math.min(1f, 800f / h);
        feni = (int) (w * k);
        fboyi = (int) (h * k);
        int[] id = new int[1];
        GLES20.glGenTextures(1, id, 0);
        rasm = id[0];
        GLES20.glBindTexture(GLES20.GL_TEXTURE_2D, rasm);
        GLES20.glTexImage2D(GLES20.GL_TEXTURE_2D, 0, GLES20.GL_RGB, feni, fboyi, 0, GLES20.GL_RGB, GLES20.GL_UNSIGNED_BYTE, null);
        GLES20.glTexParameteri(GLES20.GL_TEXTURE_2D, GLES20.GL_TEXTURE_MIN_FILTER, GLES20.GL_LINEAR);
        GLES20.glTexParameteri(GLES20.GL_TEXTURE_2D, GLES20.GL_TEXTURE_MAG_FILTER, GLES20.GL_LINEAR);
        GLES20.glTexParameteri(GLES20.GL_TEXTURE_2D, GLES20.GL_TEXTURE_WRAP_S, GLES20.GL_CLAMP_TO_EDGE);
        GLES20.glTexParameteri(GLES20.GL_TEXTURE_2D, GLES20.GL_TEXTURE_WRAP_T, GLES20.GL_CLAMP_TO_EDGE);
        GLES20.glGenRenderbuffers(1, id, 0);
        chuqur = id[0];
        GLES20.glBindRenderbuffer(GLES20.GL_RENDERBUFFER, chuqur);
        String ext = GLES20.glGetString(GLES20.GL_EXTENSIONS);
        int format = ext != null && ext.contains("GL_OES_depth24") ? 0x81A6 : GLES20.GL_DEPTH_COMPONENT16;
        GLES20.glRenderbufferStorage(GLES20.GL_RENDERBUFFER, format, feni, fboyi);
        GLES20.glGenFramebuffers(1, id, 0);
        fbo = id[0];
        GLES20.glBindFramebuffer(GLES20.GL_FRAMEBUFFER, fbo);
        GLES20.glFramebufferTexture2D(GLES20.GL_FRAMEBUFFER, GLES20.GL_COLOR_ATTACHMENT0, GLES20.GL_TEXTURE_2D, rasm, 0);
        GLES20.glFramebufferRenderbuffer(GLES20.GL_FRAMEBUFFER, GLES20.GL_DEPTH_ATTACHMENT, GLES20.GL_RENDERBUFFER, chuqur);
        if (GLES20.glCheckFramebufferStatus(GLES20.GL_FRAMEBUFFER) != GLES20.GL_FRAMEBUFFER_COMPLETE) fbo = 0;
        GLES20.glBindFramebuffer(GLES20.GL_FRAMEBUFFER, 0);
    }

    private static void massiv(int... yoq) {
        for (int i = 0; i < 8; i++) GLES20.glDisableVertexAttribArray(i);
        for (int i : yoq) GLES20.glEnableVertexAttribArray(i);
    }

    @Override
    public void onDrawFrame(GL10 gl) {
        long t = System.nanoTime();
        float dt = Math.min(.05f, (t - oldin) / 1e9f);
        oldin = t;
        g.yangila(dt);
        int id = g.trek.id;
        Mashina men = g.m[g.men];
        kb += Game.burchakFarq(men.burchak, kb) * Math.min(1, dt * 6);
        kx = men.x - (float) Math.sin(kb) * 10;
        kz = men.z - (float) Math.cos(kb) * 10;
        float titra = g.zarba * .3f * (float) Math.sin(t / 1.5e7);
        Matrix.setLookAtM(view, 0, kx + titra, 4.3f, kz, men.x + (float) Math.sin(kb) * 4, 1.4f, men.z + (float) Math.cos(kb) * 4, 0, 1, 0);
        Matrix.multiplyMM(pv, 0, proj, 0, view, 0);
        vaqtY += dt;
        chaqmoq = Math.max(0, chaqmoq - dt * 3);
        if (id == 3 && tasodif.nextFloat() < dt * .18f) chaqmoq = .8f;
        holatYangila(dt);

        GLES20.glBindFramebuffer(GLES20.GL_FRAMEBUFFER, fbo);
        GLES20.glViewport(0, 0, fbo == 0 ? eni : feni, fbo == 0 ? boyi : fboyi);
        GLES20.glDepthMask(true);
        GLES20.glClear(GLES20.GL_COLOR_BUFFER_BIT | GLES20.GL_DEPTH_BUFFER_BIT);
        osmonChiz();

        float[] o = OSMON[id], tp = TEPA[id];
        GLES20.glEnable(GLES20.GL_DEPTH_TEST);
        GLES20.glUseProgram(prog);
        GLES20.glUniform3f(uTuman, o[0], o[1], o[2]);
        GLES20.glUniform3f(uOsmon, tp[0], tp[1], tp[2]);
        GLES20.glUniform1f(uNur, NUR[id]);
        GLES20.glUniform1f(uNam, NAM[id]);
        GLES20.glUniform1f(uChaq, chaqmoq * (.5f + .5f * (float) Math.abs(Math.sin(vaqtY * 40))));
        GLES20.glUniform3f(uKoz, kx, 4.3f, kz);

        // 1) aks: dunyoni teskari chizamiz
        if (NAM[id] > 0) {
            GLES20.glUniform1f(uAks, 1);
            dunyoChiz(true);
        }
        GLES20.glUniform1f(uAks, 0);
        // 2) yer va ho'l yo'l (yarim shaffof, aks ko'rinadi)
        GLES20.glEnable(GLES20.GL_BLEND);
        GLES20.glBlendFunc(GLES20.GL_SRC_ALPHA, GLES20.GL_ONE_MINUS_SRC_ALPHA);
        GLES20.glDepthMask(false);
        Matrix.setIdentityM(model, 0);
        chiz(zamin, model);
        // 3) yumshoq soyalar
        yubor(soyalar, sSoni, GLES20.GL_TRIANGLES, pv, 1);
        zarra.clear();
        zSoni = 0;
        for (int i = 0; i < Game.SONI; i++) {
            Mashina c = g.m[i];
            soyaDoira(c, 2.2f, 3.3f, .55f);
            soyaDoira(c, 1.45f, 2.5f, .75f);
        }
        tashla(GLES20.GL_TRIANGLES, 1);
        GLES20.glDisable(GLES20.GL_BLEND);
        GLES20.glDepthMask(true);
        // 4) haqiqiy dunyo
        GLES20.glUseProgram(prog);
        dunyoChiz(false);
        effektlar(dt);

        // 5) kino filtri
        if (fbo != 0) {
            GLES20.glBindFramebuffer(GLES20.GL_FRAMEBUFFER, 0);
            GLES20.glViewport(0, 0, eni, boyi);
            GLES20.glDisable(GLES20.GL_DEPTH_TEST);
            GLES20.glUseProgram(kino);
            GLES20.glActiveTexture(GLES20.GL_TEXTURE0);
            GLES20.glBindTexture(GLES20.GL_TEXTURE_2D, rasm);
            GLES20.glUniform1i(kRasm, 0);
            GLES20.glUniform1f(kTez, Math.min(1, Math.abs(men.tezlik) / 45));
            GLES20.glUniform2f(kPx, 1f / feni, 1f / fboyi);
            massiv(kP);
            ekran.position(0);
            GLES20.glVertexAttribPointer(kP, 2, GLES20.GL_FLOAT, false, 8, ekran);
            GLES20.glDrawArrays(GLES20.GL_TRIANGLES, 0, 6);
        }
    }

    private void holatYangila(float dt) {
        for (int i = 0; i < Game.SONI; i++) {
            Mashina c = g.m[i];
            if (Math.abs(c.tezlik) > 8 && tasodif.nextFloat() < dt * 24) {
                float[] q = tutun[tutunI = (tutunI + 1) % tutun.length];
                q[0] = c.x - (float) Math.sin(c.burchak) * 2.4f;
                q[1] = .4f;
                q[2] = c.z - (float) Math.cos(c.burchak) * 2.4f;
                q[3] = 1;
            }
        }
    }

    private void dunyoChiz(boolean aks) {
        Matrix.setIdentityM(model, 0);
        if (aks) Matrix.scaleM(model, 0, 1, -1, 1);
        chiz(dunyo, model);
        for (int i = 0; i < Game.SONI; i++) {
            Mashina c = g.m[i];
            Matrix.setIdentityM(model, 0);
            if (aks) Matrix.scaleM(model, 0, 1, -1, 1);
            Matrix.translateM(model, 0, c.x, 0, c.z);
            Matrix.rotateM(model, 0, (float) Math.toDegrees(c.burchak), 0, 1, 0);
            chiz(korpus[i], model);
            float ayl = (g.vaqt * c.tezlik * 110) % 360;
            for (int x = -1; x <= 1; x += 2)
                for (int z = -1; z <= 1; z += 2) {
                    System.arraycopy(model, 0, gm, 0, 16);
                    Matrix.translateM(gm, 0, x * 1.08f, .52f, z * 1.3f);
                    Matrix.rotateM(gm, 0, ayl, 1, 0, 0);
                    chiz(gildirak, gm);
                }
        }
    }

    private void chiz(Tor t, float[] m) {
        Matrix.multiplyMM(mvp, 0, pv, 0, m, 0);
        GLES20.glUniformMatrix4fv(uMVP, 1, false, mvp, 0);
        GLES20.glUniformMatrix4fv(uM, 1, false, m, 0);
        massiv(aP, aN, aC);
        t.f.position(0);
        GLES20.glVertexAttribPointer(aP, 3, GLES20.GL_FLOAT, false, 40, t.f);
        t.f.position(3);
        GLES20.glVertexAttribPointer(aN, 3, GLES20.GL_FLOAT, false, 40, t.f);
        t.f.position(6);
        GLES20.glVertexAttribPointer(aC, 4, GLES20.GL_FLOAT, false, 40, t.f);
        GLES20.glDrawArrays(GLES20.GL_TRIANGLES, 0, t.soni);
    }

    private void nuqtaQosh(float x, float y, float z, float u, float v, float[] r, float a) {
        if (zSoni >= 9000) return;
        zarra.put(x).put(y).put(z).put(u).put(v).put(r[0]).put(r[1]).put(r[2]).put(a);
        zSoni++;
    }

    private void yorugDoira(float x, float y, float z, float o, float[] r, float a) {
        float rx = view[0] * o, ry = view[4] * o, rz = view[8] * o, ux = view[1] * o, uy = view[5] * o, uz = view[9] * o;
        int[][] q = {{-1,-1},{1,-1},{1,1},{-1,-1},{1,1},{-1,1}};
        for (int[] e : q) nuqtaQosh(x + rx*e[0] + ux*e[1], y + ry*e[0] + uy*e[1], z + rz*e[0] + uz*e[1], e[0], e[1], r, a);
    }

    private void soyaDoira(Mashina m, float a, float b, float kuch) {
        float sn = (float) Math.sin(m.burchak), cs = (float) Math.cos(m.burchak);
        int[][] q = {{-1,-1},{1,-1},{1,1},{-1,-1},{1,1},{-1,1}};
        for (int[] e : q)
            nuqtaQosh(m.x + cs*a*e[0] + sn*b*e[1], .03f, m.z - sn*a*e[0] + cs*b*e[1], e[0], e[1], c(0,0,.02f), kuch);
    }

    private void yubor(FloatBuffer f, int soni, int tur, float[] m, float dumaloq) {
        if (soni == 0) return;
        GLES20.glUseProgram(prog2);
        GLES20.glUniformMatrix4fv(bM, 1, false, m, 0);
        GLES20.glUniform1f(bDumaloq, dumaloq);
        massiv(bP, bU, bC);
        f.position(0);
        GLES20.glVertexAttribPointer(bP, 3, GLES20.GL_FLOAT, false, 36, f);
        f.position(3);
        GLES20.glVertexAttribPointer(bU, 2, GLES20.GL_FLOAT, false, 36, f);
        f.position(5);
        GLES20.glVertexAttribPointer(bC, 4, GLES20.GL_FLOAT, false, 36, f);
        GLES20.glDrawArrays(tur, 0, soni);
    }

    private void tashla(int tur, float dumaloq) {
        yubor(zarra, zSoni, tur, pv, dumaloq);
        zarra.clear();
        zSoni = 0;
    }

    private void osmonChiz() {
        int id = g.trek.id;
        GLES20.glDisable(GLES20.GL_DEPTH_TEST);
        GLES20.glUseProgram(osm);
        float ty = 1 / proj[5], tx = 1 / proj[0];
        GLES20.glUniform3f(oOng, view[0] * tx, view[4] * tx, view[8] * tx);
        GLES20.glUniform3f(oTepaV, view[1] * ty, view[5] * ty, view[9] * ty);
        GLES20.glUniform3f(oOld, -view[2], -view[6], -view[10]);
        GLES20.glUniform3f(oUf, OSMON[id][0], OSMON[id][1], OSMON[id][2]);
        GLES20.glUniform3f(oTep, TEPA[id][0], TEPA[id][1], TEPA[id][2]);
        GLES20.glUniform1f(oQuyosh, id == 0 ? 1 : id == 1 ? .7f : id == 2 ? .35f : 0);
        GLES20.glUniform1f(oVaqt, vaqtY);
        massiv(oP);
        ekran.position(0);
        GLES20.glVertexAttribPointer(oP, 2, GLES20.GL_FLOAT, false, 8, ekran);
        GLES20.glDrawArrays(GLES20.GL_TRIANGLES, 0, 6);
    }

    private void effektlar(float dt) {
        int id = g.trek.id;
        zarra.clear();
        zSoni = 0;
        GLES20.glEnable(GLES20.GL_BLEND);
        GLES20.glDepthMask(false);
        // tutun, suv changi
        GLES20.glBlendFunc(GLES20.GL_SRC_ALPHA, GLES20.GL_ONE_MINUS_SRC_ALPHA);
        float[] tr = id == 1 ? c(.85f,.66f,.42f) : id == 2 ? c(.97f,.98f,1) : c(.70f,.68f,.72f);
        for (float[] q : tutun) {
            if (q[3] <= 0) continue;
            q[3] -= dt * 1.3f;
            q[1] += dt * .8f;
            if (q[3] > 0) yorugDoira(q[0], q[1], q[2], .5f + (1 - q[3]) * 2.0f, tr, q[3] * .42f);
        }
        tashla(GLES20.GL_TRIANGLES, 1);
        // hajmli nur: faralar va ko'cha chiroqlari konusi
        GLES20.glBlendFunc(GLES20.GL_SRC_ALPHA, GLES20.GL_ONE);
        float[] fara = c(1,.90f,.66f), chiroq = c(1,.72f,.36f);
        if (id != 1) {
            for (int i = 0; i < Game.SONI; i++) {
                Mashina m = g.m[i];
                float sn = (float) Math.sin(m.burchak), cs = (float) Math.cos(m.burchak);
                for (int s = -1; s <= 1; s += 2) {
                    float x = m.x + sn * 2.3f + cs * .55f * s, z = m.z + cs * 2.3f - sn * .55f * s;
                    float ux = m.x + sn * 15 + cs * .8f * s, uz = m.z + cs * 15 - sn * .8f * s;
                    nuqtaQosh(x, .7f, z, 0, 0, fara, .30f);
                    nuqtaQosh(ux - cs * 2, .05f, uz + sn * 2, 0, 0, fara, 0);
                    nuqtaQosh(ux + cs * 2, .05f, uz - sn * 2, 0, 0, fara, 0);
                }
            }
            for (float[] l : chiroqlar) {
                if (Math.abs(l[0] - kx) > 90 || Math.abs(l[2] - kz) > 90) continue;
                for (int e = 0; e < 2; e++) {
                    float ax = e == 0 ? 3.2f : 0, az = e == 0 ? 0 : 3.2f;
                    nuqtaQosh(l[0], l[1], l[2], 0, 0, chiroq, .16f);
                    nuqtaQosh(l[0] - ax, 0, l[2] - az, 0, 0, chiroq, 0);
                    nuqtaQosh(l[0] + ax, 0, l[2] + az, 0, 0, chiroq, 0);
                }
            }
            tashla(GLES20.GL_TRIANGLES, 0);
        }
        // nur taralishi
        for (float[] l : chiroqlar)
            if (Math.abs(l[0] - kx) < 130 && Math.abs(l[2] - kz) < 130) yorugDoira(l[0], l[1], l[2], 2.6f, chiroq, .6f);
        for (int i = 0; i < Game.SONI; i++) {
            Mashina m = g.m[i];
            float sn = (float) Math.sin(m.burchak), cs = (float) Math.cos(m.burchak);
            boolean toxtayapti = i == g.men && g.tormoz;
            for (int s = -1; s <= 1; s += 2) {
                float ox = cs * .5f * s, oz = -sn * .5f * s;
                yorugDoira(m.x - sn * 2.25f + ox, .84f, m.z - cs * 2.25f + oz, toxtayapti ? 1.0f : .6f, c(1,.08f,.05f), .7f);
                if (id != 1) yorugDoira(m.x + sn * 2.4f + ox, .72f, m.z + cs * 2.4f + oz, .9f, fara, .8f);
            }
            if (m.tezlik > 40) yorugDoira(m.x - sn * 2.5f, .5f, m.z - cs * 2.5f, .6f + tasodif.nextFloat() * .4f, c(1,.55f,.1f), .9f);
        }
        tashla(GLES20.GL_TRIANGLES, 1);
        // yomg'ir va qor zarralari
        if (id != 1) {
            GLES20.glBlendFunc(GLES20.GL_SRC_ALPHA, GLES20.GL_ONE_MINUS_SRC_ALPHA);
            Mashina men = g.m[g.men];
            for (float[] q : yogin) {
                q[1] -= dt * (id == 3 ? 26 : 3.2f);
                if (q[1] < 0) q[1] += 20;
                float x = men.x + q[0], z = men.z + q[2];
                if (id == 3) {
                    nuqtaQosh(x, q[1], z, 0, 0, c(.7f,.78f,1), .5f);
                    nuqtaQosh(x + .15f, q[1] + 1.1f, z, 0, 0, c(.7f,.78f,1), .05f);
                } else yorugDoira(x + (float) Math.sin(vaqtY + q[2]), q[1], z, .11f, c(1,1,1), .95f);
            }
            tashla(id == 3 ? GLES20.GL_LINES : GLES20.GL_TRIANGLES, id == 3 ? 0 : 1);
        }
        GLES20.glDepthMask(true);
        GLES20.glDisable(GLES20.GL_BLEND);
    }
}
