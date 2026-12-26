package com.example.baraban;

import android.app.Activity;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.media.AudioFormat;
import android.media.AudioManager;
import android.media.AudioTrack;
import android.os.Bundle;
import android.os.SystemClock;
import android.view.MotionEvent;
import android.view.View;
import android.view.WindowManager;

import java.util.Random;

public class MainActivity extends Activity {

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        setContentView(new Baraban(this));
    }

    static class Baraban extends View {
        private static final int SR = 22050;
        private final String[] nom = {"Krash", "Likopcha", "Tom", "Tom 2", "Trommel", "Bochka"};
        private final int[] rang = {0xFFE0A800, 0xFFC9B037, 0xFF2E7DD1,
                0xFF7B4FD0, 0xFFD14B4B, 0xFF2E9E6A};
        private final AudioTrack[] ovoz = new AudioTrack[6];
        private final long[] urildi = new long[6];
        private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Random r = new Random();

        private boolean oyin;
        private int nishon, ball, jon, rekord;
        private long muddat, vaqt;

        Baraban(Context c) {
            super(c);
            rekord = c.getSharedPreferences("b", 0).getInt("rekord", 0);
            // ovozlar kodning o'zida yasaladi: fayl ham, internet ham kerak emas
            ovoz[0] = yarat(0, 0, 1.0, 3);
            ovoz[1] = yarat(0, 0, 0.25, 14);
            ovoz[2] = yarat(180, 130, 0.45, 8);
            ovoz[3] = yarat(130, 90, 0.5, 7);
            ovoz[4] = yarat(200, 180, 0.25, 16);
            ovoz[5] = yarat(110, 45, 0.4, 9);
        }

        // f1 -> f2 chastota (0 bo'lsa faqat shovqin), uzunlik, so'nish tezligi
        private AudioTrack yarat(double f1, double f2, double sek, double sonish) {
            short[] s = new short[(int) (SR * sek)];
            double faza = 0, oldingi = 0;
            for (int i = 0; i < s.length; i++) {
                double t = (double) i / SR;
                double shovqin = r.nextDouble() * 2 - 1;
                double v;
                if (f1 == 0) {                       // likopchalar
                    v = (shovqin - oldingi) * 0.45;
                    oldingi = shovqin;
                } else {
                    faza += 2 * Math.PI * (f2 + (f1 - f2) * Math.exp(-t * 20)) / SR;
                    v = Math.sin(faza);
                    if (f1 == 200) v = v * 0.4 + shovqin * 0.6;   // trommel
                }
                s[i] = (short) (v * Math.exp(-t * sonish) * 30000);
            }
            AudioTrack a = new AudioTrack(AudioManager.STREAM_MUSIC, SR,
                    AudioFormat.CHANNEL_OUT_MONO, AudioFormat.ENCODING_PCM_16BIT,
                    s.length * 2, AudioTrack.MODE_STATIC);
            a.write(s, 0, s.length);
            return a;
        }

        private void chal(int i) {
            ovoz[i].stop();
            ovoz[i].reloadStaticData();
            ovoz[i].play();
            urildi[i] = SystemClock.uptimeMillis();
        }

        private float x(int i) {
            return getWidth() * (i % 2 == 0 ? 0.27f : 0.73f);
        }

        private float y(int i) {
            return getHeight() * (0.3f + (i / 2) * 0.24f);
        }

        private float radius() {
            return Math.min(getWidth() * 0.21f, getHeight() * 0.11f);
        }

        private void yangiNishon() {
            int eski = nishon;
            while (nishon == eski) nishon = r.nextInt(6);
            vaqt = Math.max(600, 1800 - ball * 30);
            muddat = SystemClock.uptimeMillis() + vaqt;
        }

        private void xato() {
            jon--;
            if (jon > 0) {
                yangiNishon();
                return;
            }
            oyin = false;
            if (ball > rekord) {
                rekord = ball;
                getContext().getSharedPreferences("b", 0).edit()
                        .putInt("rekord", rekord).apply();
            }
        }

        @Override
        public boolean onTouchEvent(MotionEvent e) {
            int a = e.getActionMasked();
            if (a != MotionEvent.ACTION_DOWN && a != MotionEvent.ACTION_POINTER_DOWN) return true;
            float tx = e.getX(e.getActionIndex()), ty = e.getY(e.getActionIndex());

            if (!oyin && ty > getHeight() * 0.9f) {          // BOSHLASH
                oyin = true;
                ball = 0;
                jon = 3;
                yangiNishon();
            }
            for (int i = 0; i < 6; i++) {
                if (Math.hypot(tx - x(i), ty - y(i)) > radius()) continue;
                chal(i);
                if (!oyin) continue;
                if (i == nishon) {
                    ball++;
                    yangiNishon();
                } else {
                    xato();
                }
            }
            invalidate();
            return true;
        }

        private void yoz(Canvas c, String s, float x, float y, float olcham) {
            p.setColor(Color.WHITE);
            p.setTextSize(olcham);
            p.setTextAlign(Paint.Align.CENTER);
            c.drawText(s, x, y, p);
        }

        @Override
        protected void onDraw(Canvas c) {
            long t = SystemClock.uptimeMillis();
            if (oyin && t > muddat) xato();
            float w = getWidth(), h = getHeight(), rad = radius();
            c.drawColor(0xFF15151F);

            for (int i = 0; i < 6; i++) {
                float k = t - urildi[i] < 120 ? 0.92f : 1;
                p.setColor(Color.LTGRAY);
                c.drawCircle(x(i), y(i), rad * k, p);
                p.setColor(rang[i]);
                c.drawCircle(x(i), y(i), rad * k * 0.88f, p);
                if (oyin && i == nishon) {                   // shuni uring
                    p.setStyle(Paint.Style.STROKE);
                    p.setStrokeWidth(rad * 0.12f);
                    p.setColor(Color.WHITE);
                    float qoldi = Math.max(0, muddat - t) / (float) vaqt;
                    c.drawCircle(x(i), y(i), rad * (1.05f + 0.35f * qoldi), p);
                    p.setStyle(Paint.Style.FILL);
                }
                yoz(c, nom[i], x(i), y(i) + rad * 0.1f, rad * 0.27f);
            }

            if (oyin) {
                yoz(c, "Ball: " + ball + "    Jon: " + jon, w / 2, h * 0.1f, w * 0.07f);
            } else {
                yoz(c, "Rekord: " + rekord + "   Oxirgi: " + ball, w / 2, h * 0.1f, w * 0.06f);
                p.setColor(0xFF2E9E6A);
                c.drawRect(w * 0.2f, h * 0.91f, w * 0.8f, h * 0.98f, p);
                yoz(c, "O'YINNI BOSHLASH", w / 2, h * 0.955f, w * 0.05f);
            }
            postInvalidateOnAnimation();
        }

        @Override
        protected void onDetachedFromWindow() {
            super.onDetachedFromWindow();
            for (AudioTrack a : ovoz) a.release();
        }
    }
}
