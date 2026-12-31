package com.example.namangan;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.view.MotionEvent;
import android.view.View;

/** Joystik, tugmalar, xarita va oynalar. */
class Boshqaruv extends View {
    private final Oyin o;
    private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
    private int joyId = -1, burId = -1;
    private float jx0, jy0, jx1, jy1, burX;
    private boolean xarita = false;

    Boshqaruv(Context c, Oyin o) {
        super(c);
        this.o = o;
    }

    private float[] amalJoy() { return new float[]{getWidth() - getHeight() * .18f, getHeight() * .80f, getHeight() * .13f}; }
    private float[] mashinaJoy() { return new float[]{getWidth() - getHeight() * .47f, getHeight() * .82f, getHeight() * .11f}; }
    private float[] ishJoy() { return new float[]{getWidth() - getHeight() * .17f, getHeight() * .53f, getHeight() * .09f}; }
    private float[] signalJoy() { return new float[]{getWidth() - getHeight() * .40f, getHeight() * .58f, getHeight() * .075f}; }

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

    /** shimol (+z) tepada; dunyo x o'qi chapga qarab o'sadi */
    private void xaritaChiz(Canvas c, float cx, float cy, float o2, boolean nom) {
        float k = o2 / 185;
        p.setStyle(Paint.Style.FILL);
        p.setColor(0xCC2E5D34);
        c.drawRect(cx - o2, cy - o2, cx + o2, cy + o2, p);
        p.setColor(0xFFB9B9C0);
        for (float q : Dunyo.KOCHA) {
            c.drawRect(cx - q * k - 7 * k, cy - o2, cx - q * k + 7 * k, cy + o2, p);
            c.drawRect(cx - o2, cy - q * k - 7 * k, cx + o2, cy - q * k + 7 * k, p);
        }
        for (int i = 0; i < Dunyo.JOY.length; i++) {
            float x = cx - Dunyo.MARKAZ[i][0] * k, y = cy - Dunyo.MARKAZ[i][1] * k;
            p.setColor(i == 0 ? 0xFF35E070 : 0xFFFFB020);
            c.drawCircle(x, y, o2 * .045f, p);
            if (nom) yoz(c, Dunyo.JOY[i], x, y + o2 * .11f, o2 * .055f, 0xFFFFFFFF, Paint.Align.CENTER);
        }
        if (o.nishon != null) {
            p.setStyle(Paint.Style.FILL);
            p.setColor(0xFFFFF000);
            c.drawCircle(cx - o.nishon[0] * k, cy - o.nishon[1] * k, o2 * .06f, p);
        }
        if (o.xona < 0) {
            p.setStyle(Paint.Style.FILL);
            p.setColor(0xFFFF2030);
            c.drawCircle(cx - o.men.x * k, cy - o.men.z * k, o2 * .055f, p);
        }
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
                yoz(c, (int) (Math.abs(o.mingan.v) * 4) + " km/soat", w / 2, h * .96f, h * .06f, 0xFFFFFFFF, Paint.Align.CENTER);
            }
            xaritaChiz(c, w - h * .23f, h * .23f, h * .19f, false);
            if (xarita) xaritaChiz(c, w / 2, h / 2, h * .47f, true);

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
