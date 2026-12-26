package com.example.otishma;

import android.app.Activity;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.media.AudioFormat;
import android.media.AudioManager;
import android.media.AudioTrack;
import android.media.SoundPool;
import android.opengl.GLES20;
import android.opengl.GLSurfaceView;
import android.opengl.GLUtils;
import android.opengl.Matrix;
import android.os.Bundle;
import android.os.SystemClock;
import android.view.MotionEvent;
import android.view.View;
import android.view.WindowManager;
import android.widget.FrameLayout;

import java.io.DataInputStream;
import java.io.InputStream;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.FloatBuffer;
import java.util.Random;

import javax.microedition.khronos.egl.EGLConfig;
import javax.microedition.khronos.opengles.GL10;

public class MainActivity extends Activity {

    private Dunyo dunyo;

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        FrameLayout root = new FrameLayout(this);
        dunyo = new Dunyo(this);
        root.addView(dunyo);
        root.addView(new Panel(this, dunyo));
        setContentView(root);
    }

    @Override
    public void onWindowFocusChanged(boolean bor) {
        super.onWindowFocusChanged(bor);
        if (bor) getWindow().getDecorView().setSystemUiVisibility(
                View.SYSTEM_UI_FLAG_FULLSCREEN | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                | View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY);
    }

    @Override
    protected void onResume() {
        super.onResume();
        dunyo.onResume();
    }

    @Override
    protected void onPause() {
        dunyo.onPause();
        super.onPause();
    }

    static class Bot {
        float x, z, yaw, adashish;
        int jon;
        long otadi, tiriladi, otdi;
    }

    // 3D olam va o'yin mantig'i
    static class Dunyo extends GLSurfaceView implements GLSurfaceView.Renderer {
        static final float KOZ = 60, KATAK = 20, X0 = -5400, Z0 = -8000;
        static final int N = 600;
        private final String[] rasm = {"map_atlas.jpg", "map_road.jpg", "map_ground.jpg"};
        private final FloatBuffer[] nuqta = new FloatBuffer[3];
        private final int[] soni = new int[3];
        private final int[] tekstura = new int[4];
        private final boolean[] devor = new boolean[N * N];
        private float[] yol;
        // SketchUp modeli (askar_va_qurol.skp) o'lchamlari:
        // o'q, x, y, z, pastki a, b, tepa a, b, uzunlik, rang
        private static final String TANA = "1,0,30,0,9,6,13,7.5,22,0;1,0,36,0,11.2,7.6,13,8.3,14,1;1,0,28,0,9.5,6.5,9.5,6.5,3,4;1,0,52,0,3.5,3.5,3.5,3.5,3,2;1,0,55,0,4.5,4.5,6.5,6.5,4,2;1,0,59,0,6.5,6.5,6,6,4,2;1,0,62,0,7.6,7.6,7,7,3,1;1,0,65,0,7,7,3,3,3,1;1,-2.2,59,-6.3,.9,.6,.9,.6,1.5,4;1,2.2,59,-6.3,.9,.6,.9,.6,1.5,4;1,-14.5,32,-1,2.6,2.6,3.6,3.6,19,0;1,14.5,32,-1,2.6,2.6,3.6,3.6,19,0;1,-14.5,28,-1,2.4,2.4,2.4,2.4,4,2;1,14.5,28,-1,2.4,2.4,2.4,2.4,4,2;2,10,32,-3,2,3,1.6,2.6,22,4;2,10,33,-25,.9,.9,.8,.8,12,6";
        private static final String OYOQ = "1,0,4,0,3.8,3.8,4.8,4.8,25,3;1,0,0,-1.5,4.5,6.5,4,5.5,5,5";
        private static final String QUROL = "2,6,-7,-8,1.6,2.4,1.5,2.2,12,4;2,6,-6.4,-20,.7,.7,.6,.6,11,6;2,6,-7,-17,1.8,1.9,1.6,1.7,6,7;2,6,-8,-3,1.5,2.8,1.4,2,5,7;1,6,-13,-15,1,1.8,1.1,1.6,5,6;1,6,-4.8,-29,.3,.3,.3,.3,1.6,4;1,6,-12,-9,1.6,1.6,1.9,1.9,4,2;1,6.8,-17,-7,2.6,2.6,2.2,2.2,5,0;1,4.6,-10,-18,1.8,1.8,1.6,1.6,2.5,2";
        private static final int[] RANG = {0xFF4F6B35, 0xFF2D3A28, 0xFFE0B08A, 0xFF3C4052,
                0xFF1C1C20, 0xFF3E2D20, 0xFF646A76, 0xFF96643A};
        private Qism[] tana, oyoq, qurol;
        private SoundPool pul;
        private final int[] soz = new int[5];
        private AudioTrack paq;

        static class Qism {
            FloatBuffer b;
            int rang;
        }
        private final Random r = new Random();
        private int uM, uRang, aP, aT, aN;
        private float nisbat = 1;
        private final Bot[] botlar = new Bot[6];
        private long oldingi, keyingiOq, oqlashTugadi;

        // boshqaruv (ekrandan keladi)
        volatile float yurX, yurY, yaw, pitch;
        volatile boolean otyapti, qaytaBoshla;
        // ekranda ko'rsatiladi
        volatile int jon = 100, oq = 30, ball;
        volatile long chaqnadi, tegdi, yarador;

        private float px, pz;

        Dunyo(Context c) {
            super(c);
            setEGLContextClientVersion(2);
            setRenderer(this);
            try (DataInputStream in = new DataInputStream(c.getAssets().open("map.bin"))) {
                for (int i = 0; i < 3; i++) {
                    soni[i] = in.readInt();
                    byte[] b = new byte[soni[i] * 32];
                    in.readFully(b);
                    float[] f = new float[soni[i] * 8];
                    ByteBuffer.wrap(b).asFloatBuffer().get(f);
                    nuqta[i] = bufer(f);
                    if (i == 0) devorlar(f);
                    if (i == 1) yol = f;
                }
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
            tana = yasa(TANA);
            oyoq = yasa(OYOQ);
            qurol = yasa(QUROL);
            ovozlar(c);
            for (int i = 0; i < botlar.length; i++) botlar[i] = new Bot();
            boshla();
        }

        private static FloatBuffer bufer(float[] f) {
            FloatBuffer b = ByteBuffer.allocateDirect(f.length * 4)
                    .order(ByteOrder.nativeOrder()).asFloatBuffer();
            b.put(f).position(0);
            return b;
        }

        // binolar devorini 2D katakchalarga belgilaydi
        private void devorlar(float[] f) {
            for (int t = 0; t + 23 < f.length; t += 24) {
                float uzun = 0;
                for (int k = 0; k < 3; k++) {
                    int a = t + k * 8, b = t + (k + 1) % 3 * 8;
                    uzun = Math.max(uzun, (float) Math.hypot(
                            Math.hypot(f[a] - f[b], f[a + 1] - f[b + 1]), f[a + 2] - f[b + 2]));
                }
                int n = (int) (uzun / 12) + 1;
                for (int i = 0; i <= n; i++) {
                    for (int j = 0; j <= n - i; j++) {
                        float u = (float) i / n, v = (float) j / n, w = 1 - u - v;
                        float y = f[t + 1] * w + f[t + 9] * u + f[t + 17] * v;
                        if (y < 15 || y > 80) continue;
                        int k = katak(f[t] * w + f[t + 8] * u + f[t + 16] * v,
                                f[t + 2] * w + f[t + 10] * u + f[t + 18] * v);
                        if (k >= 0) devor[k] = true;
                    }
                }
            }
        }

        private static int katak(float x, float z) {
            int i = (int) ((x - X0) / KATAK), j = (int) ((z - Z0) / KATAK);
            return i < 0 || j < 0 || i >= N || j >= N ? -1 : j * N + i;
        }

        private boolean bosh(float x, float z) {
            if (Math.hypot(x - 600, z + 2000) > 5200) return false;
            for (int a = -1; a <= 1; a++) {
                for (int b = -1; b <= 1; b++) {
                    int k = katak(x + a * 14, z + b * 14);
                    if (k < 0 || devor[k]) return false;
                }
            }
            return true;
        }

        private boolean korinadi(float x1, float z1, float x2, float z2) {
            int n = (int) (Math.hypot(x2 - x1, z2 - z1) / 10) + 1;
            for (int i = 1; i < n; i++) {
                int k = katak(x1 + (x2 - x1) * i / n, z1 + (z2 - z1) * i / n);
                if (k >= 0 && devor[k]) return false;
            }
            return true;
        }

        // yo'l ustidan bo'sh joy tanlaydi
        private float[] joy(float uzoqX, float uzoqZ, float kamida) {
            for (int i = 0; i < 300; i++) {
                int k = r.nextInt(yol.length / 8) * 8;
                float x = yol[k], z = yol[k + 2];
                if (bosh(x, z) && Math.hypot(x - uzoqX, z - uzoqZ) > kamida) {
                    return new float[]{x, z};
                }
            }
            return new float[]{yol[0], yol[2]};
        }

        private void boshla() {
            float[] p = joy(1e6f, 1e6f, 0);
            px = p[0];
            pz = p[1];
            jon = 100;
            oq = 30;
            ball = 0;
            for (Bot b : botlar) tiril(b);
            ayt(0);
        }

        private void tiril(Bot b) {
            float[] p = joy(px, pz, 800);
            b.x = p[0] + r.nextInt(30) - 15;
            b.z = p[1] + r.nextInt(30) - 15;
            b.jon = 100;
            b.tiriladi = 0;
            b.otadi = SystemClock.uptimeMillis() + 2000;
        }

        private boolean yur(float[] p, float dx, float dz) {
            boolean yurdi = false;
            if (bosh(p[0] + dx, p[1])) {
                p[0] += dx;
                yurdi = true;
            }
            if (bosh(p[0], p[1] + dz)) {
                p[1] += dz;
                yurdi = true;
            }
            return yurdi;
        }

        private void otish(long t) {
            keyingiOq = t + 150;
            oq--;
            chaqnadi = t;
            paq.stop();
            paq.reloadStaticData();
            paq.play();
            float s = (float) Math.sin(yaw), c = (float) Math.cos(yaw);
            Bot nishon = null;
            float yaqin = 3000, balandlik = 0;
            for (Bot b : botlar) {
                if (b.jon <= 0) continue;
                float dx = b.x - px, dz = b.z - pz;
                float oldga = dx * s - dz * c, yon = dx * c + dz * s;
                float y = KOZ + oldga * (float) Math.tan(pitch);
                if (oldga > 0 && oldga < yaqin && Math.abs(yon) < 16 + oldga * 0.015f
                        && y > 0 && y < 75 && korinadi(px, pz, b.x, b.z)) {
                    nishon = b;
                    yaqin = oldga;
                    balandlik = y;
                }
            }
            if (nishon != null) {
                tegdi = t;
                nishon.jon -= balandlik > 52 ? 100 : 34;
                if (nishon.jon <= 0) {
                    ball++;
                    nishon.tiriladi = t + 3000;
                    ayt(balandlik > 52 ? 1 : 2);
                }
            }
            if (oq == 0) {
                oqlashTugadi = t + 1500;
                ayt(3);
            }
        }

        private void yangila(long t, float dt) {
            if (qaytaBoshla) {
                qaytaBoshla = false;
                if (jon <= 0) boshla();
            }
            if (jon <= 0) return;

            float s = (float) Math.sin(yaw), c = (float) Math.cos(yaw);
            float[] p = {px, pz};
            float tez = 260 * dt;
            yur(p, (s * yurY + c * yurX) * tez, (-c * yurY + s * yurX) * tez);
            px = p[0];
            pz = p[1];

            if (oq == 0 && t > oqlashTugadi) oq = 30;
            if (otyapti && oq > 0 && t > keyingiOq) otish(t);

            for (Bot b : botlar) {
                if (b.jon <= 0) {
                    if (t > b.tiriladi) tiril(b);
                    continue;
                }
                float dx = px - b.x, dz = pz - b.z;
                float d = (float) Math.hypot(dx, dz);
                boolean koradi = d < 1200 && korinadi(b.x, b.z, px, pz);
                if (!koradi || d > 350) {
                    float burchak = (float) Math.atan2(dx, -dz) + b.adashish;
                    float[] q = {b.x, b.z};
                    float qadam = 90 * dt;
                    boolean yurdi = yur(q, (float) Math.sin(burchak) * qadam,
                            -(float) Math.cos(burchak) * qadam);
                    // devorga tiqilsa boshqa tomonga buriladi
                    if (!yurdi || r.nextInt(150) == 0) b.adashish = r.nextFloat() * 4 - 2;
                    b.x = q[0];
                    b.z = q[1];
                    b.yaw = burchak;
                }
                if (koradi) {
                    b.yaw = (float) Math.atan2(dx, -dz);
                    if (t > b.otadi) {
                        b.otadi = t + 900 + r.nextInt(900);
                        b.otdi = t;
                        if (r.nextInt(100) < 45) {
                            jon = Math.max(0, jon - 8);
                            yarador = t;
                            if (jon == 0) ayt(4);
                        }
                    }
                } else {
                    b.otadi = Math.max(b.otadi, t + 600);
                }
            }
        }

        private static Qism[] yasa(String matn) {
            String[] q = matn.split(";");
            Qism[] out = new Qism[q.length];
            for (int i = 0; i < q.length; i++) {
                String[] s = q[i].split(",");
                float[] v = new float[10];
                for (int k = 0; k < 10; k++) v[k] = Float.parseFloat(s[k]);
                float[][][] r = new float[2][8][];
                for (int e = 0; e < 2; e++) {
                    for (int j = 0; j < 8; j++) {
                        double t = (j + 0.5) / 8 * 2 * Math.PI;
                        float u = (float) Math.cos(t) * v[4 + e * 2] * 1.08f;
                        float w = (float) Math.sin(t) * v[5 + e * 2] * 1.08f;
                        r[e][j] = v[0] == 1
                                ? new float[]{v[1] + u, v[2] + e * v[8], v[3] + w}
                                : new float[]{v[1] + u, v[2] + w, v[3] - e * v[8]};
                    }
                }
                float[] f = new float[(16 + 12) * 3 * 8];
                int n = 0;
                for (int j = 0; j < 8; j++) {
                    int k = (j + 1) % 8;
                    n = uchburchak(f, n, r[0][j], r[0][k], r[1][k]);
                    n = uchburchak(f, n, r[0][j], r[1][k], r[1][j]);
                }
                for (int e = 0; e < 2; e++) {
                    for (int j = 1; j < 7; j++) n = uchburchak(f, n, r[e][0], r[e][j], r[e][j + 1]);
                }
                out[i] = new Qism();
                out[i].b = bufer(f);
                out[i].rang = RANG[(int) v[9]];
            }
            return out;
        }

        private static int uchburchak(float[] f, int n, float[] a, float[] b, float[] c) {
            float ux = b[0] - a[0], uy = b[1] - a[1], uz = b[2] - a[2];
            float vx = c[0] - a[0], vy = c[1] - a[1], vz = c[2] - a[2];
            float x = uy * vz - uz * vy, y = uz * vx - ux * vz, z = ux * vy - uy * vx;
            float l = (float) Math.sqrt(x * x + y * y + z * z) + 1e-6f;
            for (float[] p : new float[][]{a, b, c}) {
                f[n] = p[0];
                f[n + 1] = p[1];
                f[n + 2] = p[2];
                f[n + 5] = x / l;
                f[n + 6] = y / l;
                f[n + 7] = z / l;
                n += 8;
            }
            return n;
        }

        private void qismlar(float[] m, Qism[] q) {
            for (Qism k : q) {
                GLES20.glUniform3f(uRang, Color.red(k.rang) / 255f,
                        Color.green(k.rang) / 255f, Color.blue(k.rang) / 255f);
                chiz(k.b, 84, m);
            }
        }

        // ElevenLabs ovozi; o'q ovozi kodda yasaladi
        private void ovozlar(Context c) {
            pul = new SoundPool.Builder().setMaxStreams(4).build();
            for (int i = 0; i < soz.length; i++) {
                try {
                    soz[i] = pul.load(c.getAssets().openFd("s" + i + ".mp3"), 1);
                } catch (Exception e) {
                    soz[i] = 0;
                }
            }
            short[] s = new short[4000];
            for (int i = 0; i < s.length; i++) {
                s[i] = (short) ((r.nextFloat() * 2 - 1) * Math.exp(-i / 700.0) * 22000);
            }
            paq = new AudioTrack(AudioManager.STREAM_MUSIC, 22050, AudioFormat.CHANNEL_OUT_MONO,
                    AudioFormat.ENCODING_PCM_16BIT, s.length * 2, AudioTrack.MODE_STATIC);
            paq.write(s, 0, s.length);
        }

        private void ayt(int i) {
            pul.play(soz[i], 1, 1, 1, 0, 1);
        }

        private static int shader(int tur, String kod) {
            int s = GLES20.glCreateShader(tur);
            GLES20.glShaderSource(s, kod);
            GLES20.glCompileShader(s);
            return s;
        }

        @Override
        public void onSurfaceCreated(GL10 gl, EGLConfig config) {
            int d = GLES20.glCreateProgram();
            GLES20.glAttachShader(d, shader(GLES20.GL_VERTEX_SHADER,
                    "uniform mat4 uM; attribute vec3 aP; attribute vec2 aT; attribute vec3 aN;"
                    + "varying vec2 vT; varying float vY;"
                    + "void main(){ gl_Position = uM * vec4(aP, 1.0); vT = aT;"
                    + "vY = 0.65 + 0.35 * abs(dot(aN, normalize(vec3(0.4,0.8,0.3)))); }"));
            GLES20.glAttachShader(d, shader(GLES20.GL_FRAGMENT_SHADER,
                    "precision mediump float; uniform sampler2D uS; uniform vec3 uRang;"
                    + "varying vec2 vT; varying float vY;"
                    + "void main(){ gl_FragColor = vec4(texture2D(uS, vT).rgb * uRang * vY, 1.0); }"));
            GLES20.glLinkProgram(d);
            GLES20.glUseProgram(d);
            uM = GLES20.glGetUniformLocation(d, "uM");
            uRang = GLES20.glGetUniformLocation(d, "uRang");
            aP = GLES20.glGetAttribLocation(d, "aP");
            aT = GLES20.glGetAttribLocation(d, "aT");
            aN = GLES20.glGetAttribLocation(d, "aN");

            GLES20.glGenTextures(4, tekstura, 0);
            for (int i = 0; i < 4; i++) {
                Bitmap b;
                if (i == 3) {                         // botlar uchun oq rasm
                    b = Bitmap.createBitmap(2, 2, Bitmap.Config.ARGB_8888);
                    b.eraseColor(Color.WHITE);
                } else {
                    try (InputStream in = getContext().getAssets().open(rasm[i])) {
                        b = BitmapFactory.decodeStream(in);
                    } catch (Exception e) {
                        throw new RuntimeException(e);
                    }
                }
                GLES20.glBindTexture(GLES20.GL_TEXTURE_2D, tekstura[i]);
                GLUtils.texImage2D(GLES20.GL_TEXTURE_2D, 0, b, 0);
                GLES20.glGenerateMipmap(GLES20.GL_TEXTURE_2D);
                b.recycle();
            }
            GLES20.glEnable(GLES20.GL_DEPTH_TEST);
        }

        @Override
        public void onSurfaceChanged(GL10 gl, int w, int h) {
            GLES20.glViewport(0, 0, w, h);
            nisbat = (float) w / Math.max(1, h);
        }

        private void chiz(FloatBuffer b, int n, float[] m) {
            GLES20.glUniformMatrix4fv(uM, 1, false, m, 0);
            int[] joyi = {aP, aT, aN}, olcham = {3, 2, 3}, boshi = {0, 3, 5};
            for (int k = 0; k < 3; k++) {
                b.position(boshi[k]);
                GLES20.glEnableVertexAttribArray(joyi[k]);
                GLES20.glVertexAttribPointer(joyi[k], olcham[k], GLES20.GL_FLOAT, false, 32, b);
            }
            GLES20.glDrawArrays(GLES20.GL_TRIANGLES, 0, n);
        }

        private void quti(float[] asos, float x, float y, float z,
                          float eni, float boyi, float qalin, int rang) {
            float[] m = asos.clone();
            Matrix.translateM(m, 0, x, y, z);
            Matrix.scaleM(m, 0, eni, boyi, qalin);
            GLES20.glUniform3f(uRang, Color.red(rang) / 255f,
                    Color.green(rang) / 255f, Color.blue(rang) / 255f);
            chiz(kub, 36, m);
        }

        @Override
        public void onDrawFrame(GL10 gl) {
            long t = SystemClock.uptimeMillis();
            float dt = Math.min(0.05f, (t - oldingi) / 1000f);
            oldingi = t;
            yangila(t, dt);

            GLES20.glClearColor(0.55f, 0.72f, 0.92f, 1);
            GLES20.glClear(GLES20.GL_COLOR_BUFFER_BIT | GLES20.GL_DEPTH_BUFFER_BIT);
            float[] m = new float[16];
            Matrix.perspectiveM(m, 0, 65, nisbat, 8, 14000);
            Matrix.rotateM(m, 0, (float) Math.toDegrees(-pitch), 1, 0, 0);
            Matrix.rotateM(m, 0, (float) Math.toDegrees(yaw), 0, 1, 0);
            Matrix.translateM(m, 0, -px, -KOZ, -pz);

            GLES20.glUniform3f(uRang, 1, 1, 1);
            for (int i = 0; i < 3; i++) {
                GLES20.glBindTexture(GLES20.GL_TEXTURE_2D, tekstura[i]);
                chiz(nuqta[i], soni[i], m);
            }

            GLES20.glBindTexture(GLES20.GL_TEXTURE_2D, tekstura[3]);
            for (Bot b : botlar) {
                float[] a = m.clone();
                Matrix.translateM(a, 0, b.x, 0, b.z);
                Matrix.rotateM(a, 0, (float) Math.toDegrees(-b.yaw), 0, 1, 0);
                if (b.jon <= 0) {                      // orqasiga yiqiladi
                    float u = Math.min(1, (t - (b.tiriladi - 3000)) / 350f);
                    Matrix.translateM(a, 0, 0, 6 * u, 0);
                    Matrix.rotateM(a, 0, 90 * u, 1, 0, 0);
                }
                qismlar(a, tana);
                float qadam = b.jon > 0 && t - b.otdi > 300 ? (float) Math.sin(t / 110.0) * 28 : 0;
                for (int i = -1; i <= 1; i += 2) {
                    float[] o = a.clone();
                    Matrix.translateM(o, 0, 5 * i, 29, 0);
                    Matrix.rotateM(o, 0, qadam * i, 1, 0, 0);
                    Matrix.translateM(o, 0, 0, -29, 0);
                    qismlar(o, oyoq);
                }
            }

            // qo'ldagi qurol
            GLES20.glClear(GLES20.GL_DEPTH_BUFFER_BIT);
            if (jon > 0) {
                float[] g = new float[16];
                Matrix.perspectiveM(g, 0, 65, nisbat, 1, 200);
                float tepki = t - chaqnadi < 90 ? 1.2f : 0;
                Matrix.translateM(g, 0, 0, tepki * 0.3f - (oq == 0 ? 4 : 0), tepki);
                qismlar(g, qurol);
            }
        }
    }

    // ekran tugmalari va yozuvlar
    static class Panel extends View {
        private final Dunyo d;
        private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        private int yurId = -1, qaraId = -1, otId = -1;
        private float bx, by, jx, jy, qx, qy, ox, oy;

        Panel(Context c, Dunyo d) {
            super(c);
            this.d = d;
        }

        @Override
        public boolean onTouchEvent(MotionEvent e) {
            int a = e.getActionMasked(), i = e.getActionIndex(), id = e.getPointerId(i);
            float w = getWidth(), h = getHeight();
            if (a == MotionEvent.ACTION_DOWN || a == MotionEvent.ACTION_POINTER_DOWN) {
                float x = e.getX(i), y = e.getY(i);
                if (d.jon <= 0) d.qaytaBoshla = true;
                if (Math.hypot(x - w * 0.86f, y - h * 0.72f) < h * 0.15f) {
                    otId = id;
                    ox = x;
                    oy = y;
                    d.otyapti = true;
                } else if (x < w * 0.45f) {
                    yurId = id;
                    bx = jx = x;
                    by = jy = y;
                } else {
                    qaraId = id;
                    qx = x;
                    qy = y;
                }
            } else if (a == MotionEvent.ACTION_MOVE) {
                for (int k = 0; k < e.getPointerCount(); k++) {
                    int pid = e.getPointerId(k);
                    float x = e.getX(k), y = e.getY(k);
                    if (pid == yurId) {
                        float max = h * 0.15f, dx = x - bx, dy = y - by;
                        float l = Math.max(max, (float) Math.hypot(dx, dy));
                        d.yurX = dx / l;
                        d.yurY = -dy / l;
                        jx = bx + dx / l * max;
                        jy = by + dy / l * max;
                    } else if (pid == qaraId) {
                        qara(x - qx, y - qy);
                        qx = x;
                        qy = y;
                    } else if (pid == otId) {       // otayotib ham qarash mumkin
                        qara(x - ox, y - oy);
                        ox = x;
                        oy = y;
                    }
                }
            } else {
                boolean hammasi = a != MotionEvent.ACTION_POINTER_UP;
                if (hammasi || id == yurId) {
                    yurId = -1;
                    d.yurX = d.yurY = 0;
                }
                if (hammasi || id == qaraId) qaraId = -1;
                if (hammasi || id == otId) {
                    otId = -1;
                    d.otyapti = false;
                }
            }
            return true;
        }

        private void qara(float dx, float dy) {
            d.yaw += dx / getHeight() * 2.6f;
            d.pitch = Math.max(-0.7f, Math.min(0.7f, d.pitch - dy / getHeight() * 1.8f));
        }

        private void doira(Canvas c, float x, float y, float r, int rang) {
            p.setColor(rang);
            c.drawCircle(x, y, r, p);
        }

        private void yoz(Canvas c, String s, float x, float y, float olcham) {
            p.setColor(Color.WHITE);
            p.setTextSize(olcham);
            p.setShadowLayer(4, 0, 0, Color.BLACK);
            c.drawText(s, x, y, p);
            p.clearShadowLayer();
        }

        @Override
        protected void onDraw(Canvas c) {
            float w = getWidth(), h = getHeight();
            long t = SystemClock.uptimeMillis();
            if (t - d.yarador < 200) c.drawColor(0x55FF0000);

            if (t - d.chaqnadi < 50) doira(c, w * 0.57f, h * 0.66f, h * 0.04f, 0xDDFFD040);

            // nishon
            p.setColor(t - d.tegdi < 150 ? Color.RED : Color.WHITE);
            p.setStrokeWidth(h * 0.006f);
            float s = h * 0.025f;
            c.drawLine(w / 2 - s * 2, h / 2, w / 2 - s / 2, h / 2, p);
            c.drawLine(w / 2 + s / 2, h / 2, w / 2 + s * 2, h / 2, p);
            c.drawLine(w / 2, h / 2 - s * 2, w / 2, h / 2 - s / 2, p);
            c.drawLine(w / 2, h / 2 + s / 2, w / 2, h / 2 + s * 2, p);

            if (yurId >= 0) {
                doira(c, bx, by, h * 0.15f, 0x44FFFFFF);
                doira(c, jx, jy, h * 0.06f, 0xAAFFFFFF);
            } else {
                doira(c, w * 0.13f, h * 0.72f, h * 0.15f, 0x33FFFFFF);
            }
            doira(c, w * 0.86f, h * 0.72f, h * 0.12f, 0x99D03030);
            p.setTextAlign(Paint.Align.CENTER);
            yoz(c, "OT", w * 0.86f, h * 0.74f, h * 0.06f);
            yoz(c, "Jon: " + d.jon + "    O'q: " + (d.oq == 0 ? "..." : d.oq)
                    + "    Ball: " + d.ball, w / 2, h * 0.09f, h * 0.055f);
            if (d.jon <= 0) {
                c.drawColor(0x99000000);
                yoz(c, "Siz yutqazdingiz. Ball: " + d.ball, w / 2, h * 0.45f, h * 0.09f);
                yoz(c, "Qayta boshlash uchun bosing", w / 2, h * 0.6f, h * 0.055f);
            }
            postInvalidateOnAnimation();
        }
    }
}
