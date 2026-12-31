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
    private int prog, aP, aN, aC, uMVP, uM, uTuman, uNur, uKoz, uChaq;
    private Tor dunyo, soya, gildirak;
    private int prog2, bP, bU, bC, bM, bDumaloq;
    private final FloatBuffer zarra = ByteBuffer.allocateDirect(6000 * 36).order(ByteOrder.nativeOrder()).asFloatBuffer();
    private int zSoni;
    private final float[] birlik = new float[16];
    private final ArrayList<float[]> chiroqlar = new ArrayList<>();
    private final float[][] tutun = new float[160][5];
    private int tutunI;
    private final float[][] yogin = new float[520][3];
    private final Random tasodif = new Random();
    private float chaqmoq, vaqtY;
    private final Tor[] korpus = new Tor[Game.SONI];
    private final float[] pv = new float[16], proj = new float[16], view = new float[16], model = new float[16], mvp = new float[16];
    private long oldin;
    private float kx, kz, kb;

    //                                    osmon            yer              yorug'lik
    private static final float[][] OSMON = {{.96f,.58f,.40f}, {.80f,.86f,.93f}, {.72f,.79f,.90f}, {.20f,.16f,.24f}};
    private static final float[][] TEPA = {{.16f,.22f,.46f}, {.22f,.48f,.88f}, {.36f,.50f,.76f}, {.02f,.03f,.09f}};
    private static final float[][] YER = {{.30f,.52f,.26f}, {.87f,.70f,.42f}, {.93f,.95f,.98f}, {.07f,.09f,.14f}};
    private static final float[] NUR = {1f, 1.05f, 1f, .6f};
    static final float[][] RANG = {{.90f,.12f,.14f}, {.12f,.45f,.95f}, {1f,.78f,.08f}, {.15f,.75f,.30f}, {.65f,.25f,.90f}, {1f,.45f,.05f}};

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
        t.tort(c(-600,-.05f,-500), c(-600,-.05f,800), c(800,-.05f,800), c(800,-.05f,-500), yer, -.5f);
        float w = Trek.YARIM;
        float[] asfalt = id == 2 ? c(.42f,.46f,.54f) : id == 3 ? c(.10f,.10f,.13f) : c(.24f,.24f,.27f);
        for (int i = 0; i < Trek.N; i++) {
            int j = (i + 1) % Trek.N;
            tasma(t, k, i, j, -w, w, 0.02f, asfalt, -.5f);
            float[] chet = (i / 4) % 2 == 0 ? (id == 3 ? c(0,.9f,1) : c(.9f,.1f,.1f)) : (id == 3 ? c(1,.1f,.8f) : c(.95f,.95f,.95f));
            float yor = id == 3 ? 1 : 0;
            tasma(t, k, i, j, -w-1, -w, 0.05f, chet, yor);
            tasma(t, k, i, j, w, w+1, 0.05f, chet, yor);
            if ((i / 3) % 2 == 0) tasma(t, k, i, j, -.18f, .18f, 0.06f, c(.95f,.95f,.8f), yor * .6f);
        }
        for (int s = 0; s < 2; s++)                       // start chizig'i (shaxmat)
            for (int n = 0; n < 14; n++)
                if ((n + s) % 2 == 0) tasma(t, k, s * 1, s + 1, -w + n, -w + n + 1, .08f, c(1,1,1), .3f);
        float nx = -k.dz[0], nz = k.dx[0];
        for (int yon = -1; yon <= 1; yon += 2) t.quti(k.x[0]+nx*yon*(w+2), 0, k.z[0]+nz*yon*(w+2), 1, 9, 1, 1, c(.85f,.85f,.9f), 0);
        for (int n = -8; n <= 8; n++) t.quti(k.x[0]+nx*n, 7.6f, k.z[0]+nz*n, 1.1f, 1.4f, 1.1f, 1, n % 2 == 0 ? c(.9f,.1f,.1f) : c(1,1,1), .3f);

        Random r = new Random(7 + id);
        int qoyildi = 0;
        for (int urinish = 0; urinish < 5000 && qoyildi < 260; urinish++) {
            float x = -260 + r.nextFloat() * 560, z = -90 + r.nextFloat() * 450;
            float eng = 1e9f;
            for (int i = 0; i < Trek.N; i += 3) eng = Math.min(eng, (float) Math.hypot(k.x[i]-x, k.z[i]-z));
            if (eng < 19) continue;
            qoyildi++;
            float s = .8f + r.nextFloat() * .7f;
            if (id == 0 || id == 3) {                      // binolar va daraxtlar
                if (r.nextInt(3) == 0 && id == 0) archa(t, x, z, s, c(.15f,.45f,.2f));
                else {
                    float h = 8 + r.nextFloat() * 26, en = 6 + r.nextFloat() * 5;
                    float[] rang = id == 3 ? c(.12f,.13f,.22f) : c(.45f+r.nextFloat()*.45f, .4f+r.nextFloat()*.4f, .4f+r.nextFloat()*.4f);
                    t.quti(x, 0, z, en, h, en, 1, rang, 0);
                    float[] oyna = id == 3 ? (r.nextBoolean() ? c(1,.85f,.35f) : c(.35f,.8f,1)) : c(.25f,.35f,.5f);
                    for (float y = 2; y < h - 1.5f; y += 3) t.quti(x, y, z, en + .12f, 1.1f, en + .12f, 1, oyna, id == 3 ? 1 : 0);
                }
            } else if (id == 1) {                           // kaktus va qoyalar
                if (r.nextInt(4) == 0) t.quti(x, 0, z, 9*s, 7*s, 9*s, .45f, c(.72f,.45f,.27f), 0);
                else {
                    float[] y = c(.2f,.55f,.25f);
                    t.quti(x, 0, z, 1.1f*s, 6*s, 1.1f*s, .9f, y, 0);
                    t.quti(x+1.2f*s, 2.5f*s, z, 2*s, .8f*s, .8f*s, 1, y, 0);
                    t.quti(x+2*s, 2.5f*s, z, .8f*s, 2.6f*s, .8f*s, 1, y, 0);
                }
            } else archa(t, x, z, s, r.nextBoolean() ? c(.14f,.36f,.28f) : c(.2f,.45f,.35f));
        }
        for (int i = 0; i < 26; i++) {                      // uzoqdagi tog'lar
            double a = i * Math.PI * 2 / 26;
            float x = 20 + (float) Math.cos(a) * 430, z = 130 + (float) Math.sin(a) * 430, h = 50 + r.nextFloat() * 60;
            float[] tog = id == 1 ? c(.70f,.48f,.34f) : id == 3 ? c(.05f,.06f,.14f) : c(.42f,.50f,.66f);
            t.quti(x, 0, z, 130, h, 130, .04f, tog, 0);
            if (id == 2 || id == 0) t.quti(x, h*.72f, z, 130*.31f, h*.29f, 130*.31f, .12f, c(.97f,.98f,1), 0);
        }
        chiroqlar.clear();
        for (int i = 6; i < Trek.N; i += 14) {              // ko'cha chiroqlari
            float yon = (i / 14) % 2 == 0 ? 1 : -1;
            float x = k.x[i] - k.dz[i] * yon * (w + 5), z = k.z[i] + k.dx[i] * yon * (w + 5);
            t.quti(x, 0, z, .3f, 7, .3f, .7f, c(.25f,.27f,.32f), -1);
            t.quti(x, 7, z, 1.1f, .35f, 1.1f, .7f, c(1,.86f,.55f), 1);
            if (id == 0 || id == 3) chiroqlar.add(new float[]{x, 7.1f, z});
        }
        if (id != 3)
            for (int i = 0; i < 34; i++) {                   // yumaloq bulutlar
                float x = -320 + r.nextFloat() * 700, y = 55 + r.nextFloat() * 45, z = -200 + r.nextFloat() * 700;
                float[] oq = id == 0 ? c(1,.82f,.76f) : c(.98f,.98f,1);
                for (int j = 0; j < 5; j++)
                    shar(t, x + (j - 2) * 7, y + r.nextFloat() * 4, z + r.nextFloat() * 6, 5 + r.nextFloat() * 5 - Math.abs(j - 2), oq, .55f);
            }
        dunyo = t.tayyor();
    }

    private static void shar(Tor t, float x, float y, float z, float rad, float[] r, float yor) {
        for (int i = 0; i < 6; i++)
            for (int j = 0; j < 10; j++)
                t.tort(nuqta(x,y,z,rad,i,j), nuqta(x,y,z,rad,i,j+1), nuqta(x,y,z,rad,i+1,j+1), nuqta(x,y,z,rad,i+1,j), r, yor);
    }

    private static float[] nuqta(float x, float y, float z, float rad, int i, int j) {
        double a = Math.PI * i / 6 - Math.PI / 2, b = Math.PI * 2 * j / 10;
        return new float[]{x + (float) (Math.cos(a) * Math.cos(b)) * rad, y + (float) Math.sin(a) * rad * .7f, z + (float) (Math.cos(a) * Math.sin(b)) * rad};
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
            if (g.trek.id == 2) t.quti(x, (3f + i*1.7f)*s, z, (2f - i*.5f)*s, 1.05f*s, (2f - i*.5f)*s, .1f, c(1,1,1), 0);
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
        Tor s = new Tor();
        float[] y = YER[g.trek.id];
        s.tort(c(-1.35f,.09f,-2.3f), c(-1.35f,.09f,2.3f), c(1.35f,.09f,2.3f), c(1.35f,.09f,-2.3f), c(y[0]*.25f, y[1]*.25f, y[2]*.25f), 0);
        soya = s.tayyor();
    }

    @Override
    public void onSurfaceCreated(GL10 gl, EGLConfig cfg) {
        String vs = "uniform mat4 uMVP,uM; attribute vec3 aP,aN; attribute vec4 aC; varying vec3 vN,vW; varying vec4 vC;"
                + "void main(){ vW=(uM*vec4(aP,1.0)).xyz; vN=(uM*vec4(aN,0.0)).xyz; vC=aC; gl_Position=uMVP*vec4(aP,1.0); }";
        String fs = "precision highp float; uniform vec3 uTuman,uKoz; uniform float uNur,uChaq; varying vec3 vN,vW; varying vec4 vC;"
                + "float h(vec2 p){ return fract(sin(dot(p,vec2(12.9898,78.233)))*43758.5453); }"
                + "void main(){ vec3 n=normalize(vN); vec3 v=normalize(uKoz-vW); if(dot(n,v)<0.0) n=-n;"
                + "vec3 L=normalize(vec3(0.45,0.75,0.3)); float d=max(dot(n,L),0.0); vec3 rang=vC.rgb;"
                + "if(vC.a<-0.25 && vC.a>-0.75){ rang*=0.86+0.2*h(floor(vW.xz*3.0))+0.08*h(floor(vW.xz*0.25)); }"
                + "vec3 c=rang*(0.40+0.20*n.y+0.65*d)*uNur;"
                + "if(vC.a<-0.75){ float s=pow(max(dot(n,normalize(L+v)),0.0),40.0); float f=pow(1.0-max(dot(n,v),0.0),3.0);"
                + "c+=vec3(s*0.9)+uTuman*f*0.7; }"
                + "if(vC.a>0.0) c=mix(c,vC.rgb*1.2,vC.a);"
                + "c+=vec3(0.55,0.6,0.8)*uChaq;"
                + "c=mix(c,uTuman,clamp((distance(vW,uKoz)-60.0)/360.0,0.0,0.92));"
                + "float g=dot(c,vec3(0.3,0.59,0.11)); c=mix(vec3(g),c,1.15); c=c*1.08/(1.0+c*0.08);"
                + "gl_FragColor=vec4(c,1.0); }";
        String vs2 = "uniform mat4 uM; attribute vec3 aP; attribute vec2 aU; attribute vec4 aC; varying vec2 vU; varying vec4 vC;"
                + "void main(){ vU=aU; vC=aC; gl_Position=uM*vec4(aP,1.0); }";
        String fs2 = "precision mediump float; uniform float uD; varying vec2 vU; varying vec4 vC;"
                + "void main(){ float k=mix(1.0,clamp(1.0-length(vU),0.0,1.0),uD); gl_FragColor=vec4(vC.rgb,vC.a*k); }";
        prog2 = GLES20.glCreateProgram();
        GLES20.glAttachShader(prog2, shader(GLES20.GL_VERTEX_SHADER, vs2));
        GLES20.glAttachShader(prog2, shader(GLES20.GL_FRAGMENT_SHADER, fs2));
        GLES20.glLinkProgram(prog2);
        bP = GLES20.glGetAttribLocation(prog2, "aP");
        bU = GLES20.glGetAttribLocation(prog2, "aU");
        bC = GLES20.glGetAttribLocation(prog2, "aC");
        bM = GLES20.glGetUniformLocation(prog2, "uM");
        bDumaloq = GLES20.glGetUniformLocation(prog2, "uD");
        Matrix.setIdentityM(birlik, 0);
        for (float[] q : yogin) { q[0] = tasodif.nextFloat() * 60 - 30; q[1] = tasodif.nextFloat() * 20; q[2] = tasodif.nextFloat() * 60 - 30; }
        prog = GLES20.glCreateProgram();
        GLES20.glAttachShader(prog, shader(GLES20.GL_VERTEX_SHADER, vs));
        GLES20.glAttachShader(prog, shader(GLES20.GL_FRAGMENT_SHADER, fs));
        GLES20.glLinkProgram(prog);
        aP = GLES20.glGetAttribLocation(prog, "aP");
        aN = GLES20.glGetAttribLocation(prog, "aN");
        aC = GLES20.glGetAttribLocation(prog, "aC");
        uMVP = GLES20.glGetUniformLocation(prog, "uMVP");
        uM = GLES20.glGetUniformLocation(prog, "uM");
        uTuman = GLES20.glGetUniformLocation(prog, "uTuman");
        uNur = GLES20.glGetUniformLocation(prog, "uNur");
        uKoz = GLES20.glGetUniformLocation(prog, "uKoz");
        uChaq = GLES20.glGetUniformLocation(prog, "uChaq");
        GLES20.glEnable(GLES20.GL_DEPTH_TEST);
        dunyoYasa();
        mashinaYasa();
        oldin = System.nanoTime();
        kb = g.m[g.men].burchak;
    }

    private static int shader(int tur, String s) {
        int i = GLES20.glCreateShader(tur);
        GLES20.glShaderSource(i, s);
        GLES20.glCompileShader(i);
        return i;
    }

    @Override
    public void onSurfaceChanged(GL10 gl, int w, int h) {
        GLES20.glViewport(0, 0, w, h);
        Matrix.perspectiveM(proj, 0, 62, (float) w / h, .5f, 900);
    }

    @Override
    public void onDrawFrame(GL10 gl) {
        long t = System.nanoTime();
        float dt = Math.min(.05f, (t - oldin) / 1e9f);
        oldin = t;
        g.yangila(dt);
        Mashina men = g.m[g.men];
        kb += Game.burchakFarq(men.burchak, kb) * Math.min(1, dt * 6);
        kx = men.x - (float) Math.sin(kb) * 11;
        kz = men.z - (float) Math.cos(kb) * 11;
        float titra = g.zarba * .3f * (float) Math.sin(t / 1.5e7);
        Matrix.setLookAtM(view, 0, kx + titra, 5.2f, kz, men.x + (float) Math.sin(kb) * 4, 1.4f, men.z + (float) Math.cos(kb) * 4, 0, 1, 0);
        Matrix.multiplyMM(pv, 0, proj, 0, view, 0);
        float[] o = OSMON[g.trek.id];
        GLES20.glClearColor(o[0], o[1], o[2], 1);
        GLES20.glClear(GLES20.GL_COLOR_BUFFER_BIT | GLES20.GL_DEPTH_BUFFER_BIT);
        osmonChiz(o);
        GLES20.glUseProgram(prog);
        vaqtY += dt;
        chaqmoq = Math.max(0, chaqmoq - dt * 3);
        if (g.trek.id == 3 && tasodif.nextFloat() < dt * .18f) chaqmoq = .8f;
        GLES20.glUniform1f(uChaq, chaqmoq * (.5f + .5f * (float) Math.abs(Math.sin(vaqtY * 40))));
        GLES20.glUniform3f(uTuman, o[0], o[1], o[2]);
        GLES20.glUniform1f(uNur, NUR[g.trek.id]);
        GLES20.glUniform3f(uKoz, kx, 5, kz);
        Matrix.setIdentityM(model, 0);
        chiz(dunyo, model);
        float[] gm = new float[16];
        for (int i = 0; i < Game.SONI; i++) {
            Mashina c = g.m[i];
            Matrix.setIdentityM(model, 0);
            Matrix.translateM(model, 0, c.x, 0, c.z);
            Matrix.rotateM(model, 0, (float) Math.toDegrees(c.burchak), 0, 1, 0);
            chiz(soya, model);
            chiz(korpus[i], model);
            float ayl = (g.vaqt * c.tezlik * 110) % 360;
            for (int x = -1; x <= 1; x += 2)
                for (int z = -1; z <= 1; z += 2) {
                    System.arraycopy(model, 0, gm, 0, 16);
                    Matrix.translateM(gm, 0, x * 1.08f, .52f, z * 1.3f);
                    Matrix.rotateM(gm, 0, ayl, 1, 0, 0);
                    chiz(gildirak, gm);
                }
            // tutun
            if (Math.abs(c.tezlik) > 8 && tasodif.nextFloat() < dt * 22) {
                float[] q = tutun[tutunI = (tutunI + 1) % tutun.length];
                q[0] = c.x - (float) Math.sin(c.burchak) * 2.4f;
                q[1] = .5f;
                q[2] = c.z - (float) Math.cos(c.burchak) * 2.4f;
                q[3] = 1;
            }
        }
        effektlar(dt);
    }

    private void nuqtaQosh(float x, float y, float z, float u, float v, float[] r, float a) {
        zarra.put(x).put(y).put(z).put(u).put(v).put(r[0]).put(r[1]).put(r[2]).put(a);
        zSoni++;
    }

    private void yorugDoira(float x, float y, float z, float o, float[] r, float a) {
        if (zSoni > 5900) return;
        float rx = view[0] * o, ry = view[4] * o, rz = view[8] * o, ux = view[1] * o, uy = view[5] * o, uz = view[9] * o;
        int[][] q = {{-1,-1},{1,-1},{1,1},{-1,-1},{1,1},{-1,1}};
        for (int[] e : q) nuqtaQosh(x + rx*e[0] + ux*e[1], y + ry*e[0] + uy*e[1], z + rz*e[0] + uz*e[1], e[0], e[1], r, a);
    }

    private void jonat(int tur, float[] m, float dumaloq) {
        if (zSoni == 0) return;
        GLES20.glUseProgram(prog2);
        GLES20.glUniformMatrix4fv(bM, 1, false, m, 0);
        GLES20.glUniform1f(bDumaloq, dumaloq);
        GLES20.glDisableVertexAttribArray(aN);
        zarra.position(0);
        GLES20.glVertexAttribPointer(bP, 3, GLES20.GL_FLOAT, false, 36, zarra);
        zarra.position(3);
        GLES20.glVertexAttribPointer(bU, 2, GLES20.GL_FLOAT, false, 36, zarra);
        zarra.position(5);
        GLES20.glVertexAttribPointer(bC, 4, GLES20.GL_FLOAT, false, 36, zarra);
        GLES20.glEnableVertexAttribArray(bP);
        GLES20.glEnableVertexAttribArray(bU);
        GLES20.glEnableVertexAttribArray(bC);
        GLES20.glDrawArrays(tur, 0, zSoni);
        zarra.clear();
        zSoni = 0;
    }

    private void osmonChiz(float[] past) {
        float[] tepa = TEPA[g.trek.id];
        GLES20.glDisable(GLES20.GL_DEPTH_TEST);
        zarra.clear();
        zSoni = 0;
        float[][] q = {{-1,-.05f},{1,-.05f},{1,1},{-1,-.05f},{1,1},{-1,1}};
        for (float[] e : q) nuqtaQosh(e[0], e[1], 0, 0, 0, e[1] > 0 ? tepa : past, 1);
        jonat(GLES20.GL_TRIANGLES, birlik, 0);
        GLES20.glEnable(GLES20.GL_DEPTH_TEST);
    }

    private void effektlar(float dt) {
        int id = g.trek.id;
        zarra.clear();
        zSoni = 0;
        GLES20.glEnable(GLES20.GL_BLEND);
        GLES20.glDepthMask(false);
        // tutun va chang
        GLES20.glBlendFunc(GLES20.GL_SRC_ALPHA, GLES20.GL_ONE_MINUS_SRC_ALPHA);
        float[] tr = id == 1 ? c(.85f,.66f,.42f) : id == 2 ? c(.97f,.98f,1) : c(.62f,.62f,.68f);
        for (float[] q : tutun) {
            if (q[3] <= 0) continue;
            q[3] -= dt * 1.2f;
            q[1] += dt * .9f;
            if (q[3] > 0) yorugDoira(q[0], q[1], q[2], .5f + (1 - q[3]) * 2.2f, tr, q[3] * .55f);
        }
        jonat(GLES20.GL_TRIANGLES, pv, 1);
        // nur taratish
        GLES20.glBlendFunc(GLES20.GL_SRC_ALPHA, GLES20.GL_ONE);
        for (float[] l : chiroqlar)
            if (Math.abs(l[0] - kx) < 120 && Math.abs(l[2] - kz) < 120) yorugDoira(l[0], l[1], l[2], 3, c(1,.75f,.35f), .55f);
        for (int i = 0; i < Game.SONI; i++) {
            Mashina m = g.m[i];
            float sn = (float) Math.sin(m.burchak), cs = (float) Math.cos(m.burchak);
            for (int s = -1; s <= 1; s += 2) {
                float ox = cs * .5f * s, oz = -sn * .5f * s;
                yorugDoira(m.x - sn * 2.25f + ox, .84f, m.z - cs * 2.25f + oz, .6f, c(1,.1f,.05f), .7f);
                if (id == 0 || id == 3) yorugDoira(m.x + sn * 2.4f + ox, .72f, m.z + cs * 2.4f + oz, .9f, c(1,.93f,.7f), .8f);
            }
            if (m.tezlik > 40) yorugDoira(m.x - sn * 2.5f, .6f, m.z - cs * 2.5f, .7f + tasodif.nextFloat() * .4f, c(1,.55f,.1f), .9f);
        }
        jonat(GLES20.GL_TRIANGLES, pv, 1);
        // yomg'ir (tun) va qor
        if (id == 3 || id == 2) {
            GLES20.glBlendFunc(GLES20.GL_SRC_ALPHA, GLES20.GL_ONE_MINUS_SRC_ALPHA);
            Mashina men = g.m[g.men];
            for (float[] q : yogin) {
                q[1] -= dt * (id == 3 ? 26 : 3.5f);
                if (q[1] < 0) q[1] += 20;
                float x = men.x + q[0], z = men.z + q[2];
                if (id == 3) {
                    nuqtaQosh(x, q[1], z, 0, 0, c(.7f,.78f,1), .5f);
                    nuqtaQosh(x + .15f, q[1] + 1.1f, z, 0, 0, c(.7f,.78f,1), .05f);
                } else yorugDoira(x + (float) Math.sin(vaqtY + q[2]), q[1], z, .12f, c(1,1,1), .95f);
            }
            jonat(id == 3 ? GLES20.GL_LINES : GLES20.GL_TRIANGLES, pv, id == 3 ? 0 : 1);
        }
        GLES20.glDepthMask(true);
        GLES20.glDisable(GLES20.GL_BLEND);
    }

    private void chiz(Tor t, float[] m) {
        Matrix.multiplyMM(mvp, 0, pv, 0, m, 0);
        GLES20.glUniformMatrix4fv(uMVP, 1, false, mvp, 0);
        GLES20.glUniformMatrix4fv(uM, 1, false, m, 0);
        t.f.position(0);
        GLES20.glVertexAttribPointer(aP, 3, GLES20.GL_FLOAT, false, 40, t.f);
        t.f.position(3);
        GLES20.glVertexAttribPointer(aN, 3, GLES20.GL_FLOAT, false, 40, t.f);
        t.f.position(6);
        GLES20.glVertexAttribPointer(aC, 4, GLES20.GL_FLOAT, false, 40, t.f);
        GLES20.glDisableVertexAttribArray(bP);
        GLES20.glDisableVertexAttribArray(bU);
        GLES20.glDisableVertexAttribArray(bC);
        GLES20.glEnableVertexAttribArray(aP);
        GLES20.glEnableVertexAttribArray(aN);
        GLES20.glEnableVertexAttribArray(aC);
        GLES20.glDrawArrays(GLES20.GL_TRIANGLES, 0, t.soni);
    }
}
