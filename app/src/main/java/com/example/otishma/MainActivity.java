package com.example.otishma;

import android.app.Activity;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.media.AudioManager;
import android.media.ToneGenerator;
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
        private FloatBuffer kub;
        private final Random r = new Random();
        private final ToneGenerator ovoz = new ToneGenerator(AudioManager.STREAM_MUSIC, 60);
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
            kubYasa();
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
            ovoz.startTone(ToneGenerator.TONE_PROP_BEEP, 40);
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
                }
            }
            if (oq == 0) oqlashTugadi = t + 1500;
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
                        }
                    }
                } else {
                    b.otadi = Math.max(b.otadi, t + 600);
                }
            }
        }

        private void kubYasa() {
            float[] f = new float[36 * 8];
            int n = 0;
            int[][] uchlar = {{0, 0}, {1, 0}, {1, 1}, {0, 0}, {1, 1}, {0, 1}};
            for (int oqi = 0; oqi < 3; oqi++) {
                for (int tomon = -1; tomon <= 1; tomon += 2) {
                    for (int[] u : uchlar) {
                        float[] v = new float[3];
                        v[oqi] = tomon * 0.5f;
                        v[(oqi + 1) % 3] = u[0] - 0.5f;
                        v[(oqi + 2) % 3] = u[1] - 0.5f;
                        f[n] = v[0];
                        f[n + 1] = v[1];
                        f[n + 2] = v[2];
                        f[n + 5 + oqi] = tomon;
                        n += 8;
                    }
                }
            }
            kub = bufer(f);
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
                if (b.jon <= 0) {                      // yiqilgan
                    quti(a, 0, 4, 0, 24, 8, 62, 0xFF5A1E1E);
                    continue;
                }
                // -Z tomoni botning oldi
                quti(a, -6, 13, 0, 9, 26, 10, 0xFF2B2F3A);
                quti(a, 6, 13, 0, 9, 26, 10, 0xFF2B2F3A);
                quti(a, 0, 39, 0, 24, 26, 13, 0xFF4F6B35);
                quti(a, 0, 59, 0, 13, 13, 13, 0xFFE0B08A);
                quti(a, 0, 66, 0, 15, 5, 15, 0xFF33421F);
                quti(a, -15, 40, -2, 6, 24, 8, 0xFF4F6B35);
                quti(a, 15, 40, -2, 6, 24, 8, 0xFF4F6B35);
                quti(a, 9, 42, -18, 5, 7, 34, 0xFF151515);
                if (t - b.otdi < 100) quti(a, 9, 43, -38, 8, 8, 8, 0xFFFFDD33);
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

            // qurol
            float sil = t - d.chaqnadi < 80 ? h * 0.02f : 0;
            if (t - d.chaqnadi < 50) doira(c, w * 0.585f, h * 0.73f + sil, h * 0.05f, 0xFFFFD040);
            p.setColor(0xFF222428);
            c.save();
            c.translate(w * 0.64f, h * 0.84f + sil);
            c.rotate(32);
            c.drawRect(-h * 0.2f, -h * 0.035f, h * 0.22f, h * 0.045f, p);
            c.drawRect(0, 0, h * 0.07f, h * 0.22f, p);
            p.setColor(0xFFC99470);
            c.drawRect(h * 0.1f, 0, h * 0.2f, h * 0.3f, p);
            c.restore();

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
