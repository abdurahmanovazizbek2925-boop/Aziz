package com.example.namangan;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.Bitmap;
import android.graphics.RectF;
import android.view.MotionEvent;
import android.view.View;

/** Joystik, tugmalar, xarita va oynalar. */
class Boshqaruv extends View {
    private final Oyin o;
    private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
    private int joyId = -1, burId = -1;
    private float jx0, jy0, jx1, jy1, burX;
    private boolean xarita = false;
    private int nitroId = -1;
    private Bitmap karta;
    private final Path aylana = new Path();

    Boshqaruv(Context c, Oyin o) {
        super(c);
        this.o = o;
    }

    private float[] amalJoy() { return new float[]{getWidth() - getHeight() * .18f, getHeight() * .80f, getHeight() * .13f}; }
    private float[] mashinaJoy() { return new float[]{getWidth() - getHeight() * .47f, getHeight() * .82f, getHeight() * .11f}; }
    private float[] ishJoy() { return new float[]{getWidth() - getHeight() * .17f, getHeight() * .53f, getHeight() * .09f}; }
    private float[] signalJoy() { return new float[]{getWidth() - getHeight() * .40f, getHeight() * .58f, getHeight() * .075f}; }

    private float[] nitroJoy() { return new float[]{getWidth() - getHeight() * .66f, getHeight() * .66f, getHeight() * .09f}; }
    private float[] obHavoJoy() { return new float[]{getHeight() * .09f, getHeight() * .30f, getHeight() * .06f}; }

    private static boolean ichida(float[] j, float x, float y) { return Math.hypot(x - j[0], y - j[1]) < j[2] * 1.15f; }

    @Override
    public boolean onTouchEvent(MotionEvent e) {
        int a = e.getActionMasked(), i = e.getActionIndex(), id = e.getPointerId(i);
        float x = e.getX(i), y = e.getY(i), w = getWidth(), h = getHeight();
        if (a == MotionEvent.ACTION_DOWN || a == MotionEvent.ACTION_POINTER_DOWN) {
            if (o.savol != null) {
                for (int k = 0; k < o.variant.length; k++)
                    if (Math.abs(y - (h * .5f + k * h * .14f)) < h * .065f && Math.abs(x - w / 2) < w * .25f) { o.tanla(k); break; }
            } else if (xarita) xarita = false;
            else if (x > w - h * .46f && y < h * .46f) xarita = true;
            else if (ichida(obHavoJoy(), x, y)) o.yomgir = !o.yomgir;
            else if (o.mingan != null && ichida(nitroJoy(), x, y)) { nitroId = id; o.nitro = true; }
            else if (ichida(amalJoy(), x, y)) o.amal();
            else if (ichida(mashinaJoy(), x, y)) o.mashinaTugma();
            else if (ichida(ishJoy(), x, y)) o.taksi();
            else if (o.mingan != null && ichida(signalJoy(), x, y)) o.signal = true;
            else if (x < w * .42f && joyId < 0) { joyId = id; jx0 = jx1 = x; jy0 = jy1 = y; }
            else if (burId < 0) { burId = id; burX = x; }
        } else if (a == MotionEvent.ACTION_MOVE) {
            for (int k = 0; k < e.getPointerCount(); k++) {
                if (e.getPointerId(k) == joyId) {
                    jx1 = e.getX(k); jy1 = e.getY(k);
                    float r = h * .14f;
                    o.jx = Math.max(-1, Math.min(1, (jx1 - jx0) / r));
                    o.jy = Math.max(-1, Math.min(1, (jy1 - jy0) / r));
                } else if (e.getPointerId(k) == burId) {
                    o.kam -= (e.getX(k) - burX) / h * 4;
                    burX = e.getX(k);
                }
            }
        } else if (a == MotionEvent.ACTION_UP || a == MotionEvent.ACTION_CANCEL || a == MotionEvent.ACTION_POINTER_UP) {
            if (id == joyId || a != MotionEvent.ACTION_POINTER_UP) { joyId = -1; o.jx = o.jy = 0; }
            if (id == burId || a != MotionEvent.ACTION_POINTER_UP) burId = -1;
            o.signal = false;
            if (id == nitroId || a != MotionEvent.ACTION_POINTER_UP) { nitroId = -1; o.nitro = false; }
        }
        return true;
    }

    private void yoz(Canvas c, String s, float x, float y, float katta, int rang, Paint.Align tomon) {
        p.setTextAlign(tomon);
        p.setFakeBoldText(true);
        p.setTextSize(katta);
        p.setStyle(Paint.Style.STROKE);
        p.setStrokeWidth(katta * .16f);
        p.setColor(0xFF140E22);
        c.drawText(s, x, y, p);
        p.setStyle(Paint.Style.FILL);
        p.setColor(rang);
        c.drawText(s, x, y, p);
    }

    private void doira(Canvas c, float[] j, int rang, String s, float katta) {
        p.setStyle(Paint.Style.FILL);
        p.setColor(rang);
        c.drawCircle(j[0], j[1], j[2], p);
        yoz(c, s, j[0], j[1] + j[2] * katta * .35f, j[2] * katta, 0xFFFFFFFF, Paint.Align.CENTER);
    }

    /** butun shahar xaritasi bir marta chiziladi; shimol tepada, sharq (-x) o'ngda */
    private Bitmap karta() {
        if (karta != null) return karta;
        karta = Bitmap.createBitmap(1400, 1400, Bitmap.Config.RGB_565);
        Canvas c = new Canvas(karta);
        c.drawColor(0xFF1B2230);
        Paint q = new Paint(Paint.ANTI_ALIAS_FLAG);
        q.setColor(0xFF4A5368);
        for (Dunyo.Bino b : o.d.binolar) c.drawCircle(px(b.cx), px(b.cz), 2.2f, q);
        q.setStyle(Paint.Style.STROKE);
        q.setStrokeCap(Paint.Cap.ROUND);
        for (Dunyo.Yol y : o.d.yollar) {
            if (y.k == 2) continue;
            q.setColor(y.k == 3 ? 0xFF2D7FB8 : y.k == 0 ? 0xFFF2C14E : 0xFFC9CDD6);
            q.setStrokeWidth(y.k == 0 ? 8 : 4);
            for (int i = 0; i + 3 < y.p.length; i += 2) c.drawLine(px(y.p[i]), px(y.p[i + 1]), px(y.p[i + 2]), px(y.p[i + 3]), q);
        }
        return karta;
    }

    private static float px(float v) { return 700 - v * .56f; }       // 1400 px = 2500 m

    private void nishonlar(Canvas c, float cx, float cz, float k, boolean nom, float katta) {
        p.setStyle(Paint.Style.FILL);
        for (int i = 0; i < Dunyo.JOY.length; i++) {
            float x = cx + px(o.d.markaz[i][0]) * k, y = cz + px(o.d.markaz[i][1]) * k;
            p.setStyle(Paint.Style.FILL);
            p.setColor(i == 0 ? 0xFF35E070 : 0xFFFF4F7A);
            c.drawCircle(x, y, katta, p);
            if (nom) yoz(c, Dunyo.JOY[i], x, y - katta * 1.4f, katta * 2.1f, 0xFFFFFFFF, Paint.Align.CENTER);
        }
        if (o.nishon != null) {
            p.setStyle(Paint.Style.FILL);
            p.setColor(0xFFFFF000);
            c.drawCircle(cx + px(o.nishon[0]) * k, cz + px(o.nishon[1]) * k, katta * 1.4f, p);
        }
    }

    /** yumaloq, o'yinchi yo'nalishiga qarab aylanadigan xarita */
    private void kichikXarita(Canvas c, float cx, float cy, float r) {
        float k = 2.3f * r / 190;
        c.save();
        aylana.reset();
        aylana.addCircle(cx, cy, r, Path.Direction.CW);
        c.clipPath(aylana);
        c.drawColor(0xFF1B2230);
        float burchak = o.mingan != null ? o.mingan.a : o.men.a;
        c.translate(cx, cy);
        c.rotate((float) -Math.toDegrees(burchak));
        float ux = px(o.men.x), uz = px(o.men.z);
        c.scale(k, k);
        c.translate(-ux, -uz);
        p.setColor(0xFFFFFFFF);
        p.setStyle(Paint.Style.FILL);
        c.drawBitmap(karta(), 0, 0, p);
        nishonlar(c, 0, 0, 1, false, 7);
        c.restore();
        p.setStyle(Paint.Style.STROKE);
        p.setStrokeWidth(r * .06f);
        p.setColor(0xCCFFFFFF);
        c.drawCircle(cx, cy, r, p);
        p.setStyle(Paint.Style.FILL);
        Path s = new Path();
        s.moveTo(cx, cy - r * .16f);
        s.lineTo(cx + r * .11f, cy + r * .12f);
        s.lineTo(cx - r * .11f, cy + r * .12f);
        s.close();
        p.setColor(0xFFFF2030);
        c.drawPath(s, p);
    }

    private void kattaXarita(Canvas c) {
        float w = getWidth(), h = getHeight(), t = h * .96f, x = (w - t) / 2, y = h * .02f, k = t / 1400;
        p.setColor(0xFFFFFFFF);
        p.setStyle(Paint.Style.FILL);
        c.drawBitmap(karta(), null, new RectF(x, y, x + t, y + t), p);
        nishonlar(c, x, y, k, true, h * .013f);
        p.setStyle(Paint.Style.FILL);
        p.setColor(0xFF35E0FF);
        c.drawCircle(x + px(o.men.x) * k, y + px(o.men.z) * k, h * .018f, p);
        yoz(c, "© OpenStreetMap", x + t - h * .02f, y + t - h * .02f, h * .03f, 0xFFFFFFFF, Paint.Align.RIGHT);
    }

    /** spidometr */
    private void spidometr(Canvas c, float cx, float cy, float r) {
        float v = Math.abs(o.mingan.v) * 3.6f;
        p.setStyle(Paint.Style.FILL);
        p.setColor(0xAA0B1020);
        c.drawCircle(cx, cy, r, p);
        RectF y = new RectF(cx - r * .84f, cy - r * .84f, cx + r * .84f, cy + r * .84f);
        p.setStyle(Paint.Style.STROKE);
        p.setStrokeWidth(r * .11f);
        p.setColor(0x44FFFFFF);
        c.drawArc(y, 135, 270, false, p);
        p.setColor(v > 100 ? 0xFFFF4F4F : 0xFF35D0FF);
        c.drawArc(y, 135, 270 * Math.min(1, v / 180), false, p);
        yoz(c, String.valueOf((int) v), cx, cy + r * .14f, r * .52f, 0xFFFFFFFF, Paint.Align.CENTER);
        yoz(c, "km/soat", cx, cy + r * .42f, r * .18f, 0xFFB8C2D8, Paint.Align.CENTER);
        for (int i = 0; i < 10; i++) {
            p.setStyle(Paint.Style.FILL);
            p.setColor(i < o.nitroBak * 10 ? 0xFF35D0FF : 0x44FFFFFF);
            float x = cx - r + i * r * .2f;
            c.drawRect(x, cy + r * 1.06f, x + r * .15f, cy + r * 1.18f, p);
        }
        yoz(c, Mashinalar.NOMI[o.mingan.model], cx, cy + r * .68f, r * .2f, 0xFFFFD428, Paint.Align.CENTER);
    }

    @Override
    protected void onDraw(Canvas c) {
        float w = getWidth(), h = getHeight();
        synchronized (o) {
            yoz(c, o.pul + " so'm", h * .04f, h * .1f, h * .075f, 0xFFFFD428, Paint.Align.LEFT);
            yoz(c, "Quvvat " + o.quvvat + "%" + (o.olma > 0 ? "   Olma: " + o.olma : ""), h * .04f, h * .17f, h * .048f, 0xFFFFFFFF, Paint.Align.LEFT);
            if (o.ish != 0) {
                yoz(c, o.ishMatn, w / 2, h * .09f, h * .05f, 0xFF7CF5FF, Paint.Align.CENTER);
                if (o.nishon != null)
                    yoz(c, (int) o.ishVaqt + " s   " + (int) Math.hypot(o.nishon[0] - o.men.x, o.nishon[1] - o.men.z) + " m", w / 2, h * .16f, h * .05f, 0xFFFFFFFF, Paint.Align.CENTER);
                if (o.ish == 5) {
                    float x0 = w * .3f, x1 = w * .7f, y = h * .25f;
                    p.setStyle(Paint.Style.FILL);
                    p.setColor(0xCC222222);
                    c.drawRect(x0, y, x1, y + h * .06f, p);
                    p.setColor(0xFF35C759);
                    c.drawRect(x0 + (x1 - x0) * .4f, y, x0 + (x1 - x0) * .66f, y + h * .06f, p);
                    p.setColor(0xFFFFFFFF);
                    float m = x0 + (x1 - x0) * o.oshChiziq;
                    c.drawRect(m - h * .008f, y - h * .02f, m + h * .008f, y + h * .08f, p);
                }
            }
            if (o.xabarVaqt > 0) yoz(c, o.xabar, w / 2, h * .38f, h * .055f, 0xFFFFFFFF, Paint.Align.CENTER);
            Dunyo.Nuqta n = o.yaqinNuqta();
            if (n != null && o.ish != 5) yoz(c, n.nomi, w / 2, h * .68f, h * .06f, 0xFFFFD428, Paint.Align.CENTER);

            float r = h * .14f;
            float bx = joyId >= 0 ? jx0 : h * .24f, by = joyId >= 0 ? jy0 : h * .74f;
            p.setStyle(Paint.Style.FILL);
            p.setColor(0x55000000);
            c.drawCircle(bx, by, r, p);
            p.setColor(0xCCFFFFFF);
            c.drawCircle(bx + o.jx * r * .6f, by + o.jy * r * .6f, r * .42f, p);

            boolean faol = n != null || o.ish == 5;
            doira(c, amalJoy(), faol ? 0xDD2E9E4F : 0x55000000, "AMAL", .5f);
            boolean mm = o.mingan != null || o.yaqinMashina() != null;
            doira(c, mashinaJoy(), mm ? 0xDD1E73D8 : 0x55000000, o.mingan != null ? "TUSH" : "MIN", .55f);
            doira(c, ishJoy(), o.ish != 0 ? 0xBBE8323C : 0xBBC98A2E, o.ish != 0 ? "✕" : "TAKSI", .5f);
            if (o.mingan != null) {
                doira(c, signalJoy(), o.signal ? 0xDDFFD428 : 0x77000000, "BIP", .6f);
                doira(c, nitroJoy(), o.nitro ? 0xDD35D0FF : 0x991E73D8, "NITRO", .42f);
                spidometr(c, w * .34f, h * .82f, h * .11f);
            }
            doira(c, obHavoJoy(), 0x77000000, o.yomgir ? "☂" : "☀", .9f);
            kichikXarita(c, w - h * .23f, h * .23f, h * .19f);
            if (xarita) kattaXarita(c);

            if (o.savol != null) {
                p.setStyle(Paint.Style.FILL);
                p.setColor(0xEE101830);
                c.drawRect(w * .1f, h * .15f, w * .9f, h * .92f, p);
                String[] q = o.savol.split("\n");
                for (int k = 0; k < q.length; k++) yoz(c, q[k], w / 2, h * .27f + k * h * .08f, h * (q.length > 1 ? .045f : .09f), 0xFFFFFFFF, Paint.Align.CENTER);
                for (int k = 0; k < o.variant.length; k++) {
                    float y = h * .5f + k * h * .14f;
                    p.setStyle(Paint.Style.FILL);
                    p.setColor(0xFF2F6FDE);
                    c.drawRoundRect(w * .25f, y - h * .06f, w * .75f, y + h * .06f, h * .05f, h * .05f, p);
                    yoz(c, o.variant[k], w / 2, y + h * .022f, h * .065f, 0xFFFFFFFF, Paint.Align.CENTER);
                }
            }
        }
        postInvalidateDelayed(33);
    }
}
