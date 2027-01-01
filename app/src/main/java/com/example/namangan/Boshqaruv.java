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

    private boolean panel = false, menyu = false;
    private float[] joylarJoy() { return j(.09f, .49f, .058f); }
    /** menyu katagi: 0..9 joylar, 10 model, 11 rang, 12 yopish */
    private float[] menyuJoy(int i) {
        float w = getWidth(), h = getHeight();
        float x = w / 2 + (i % 2 == 0 ? -h * .82f : h * .02f), y = h * (.13f + (i / 2) * .121f);
        if (i == 12) x = w / 2 - h * .40f;
        return new float[]{x, y, x + h * .80f, y + h * .10f};
    }
    private int rulId = -1, gazId = -1, tormozId = -1;
    private float rulBoshi, rulB;

    private float[] j(float x, float y, float r) {
        float w = getWidth(), h = getHeight();
        return new float[]{x < 0 ? w + x * h : x * h, y * h, r * h};
    }
    private float[] amalJoy() { return o.mingan != null ? j(-.60f, .58f, .085f) : j(-.20f, .78f, .13f); }
    private float[] mashinaJoy() { return o.mingan != null ? j(-.13f, .54f, .085f) : j(-.50f, .84f, .10f); }
    private float[] ishJoy() { return o.mingan != null ? j(-.37f, .54f, .08f) : j(-.17f, .53f, .08f); }
    private float[] qorJoy() { return j(-.43f, .61f, .08f); }
    private float[] signalJoy() { return j(.62f, .86f, .075f); }
    private float[] nitroJoy() { return j(-.58f, .84f, .09f); }
    private float[] kameraJoy() { return j(.09f, .33f, .058f); }
    private float[] gazJoy() { return j(-.14f, .80f, .15f); }
    private float[] tormozJoy() { return j(-.37f, .83f, .12f); }
    private float[] rulJoy() { return j(.27f, .73f, .21f); }

    private static boolean ichida(float[] j, float x, float y) { return Math.hypot(x - j[0], y - j[1]) < j[2] * 1.12f; }

    /** vaqt paneli tugmasi: {x0,y0,x1,y1} */
    private float[] panelJoy(int i) {
        float w = getWidth(), h = getHeight(), y = h * (.22f + i * .15f);
        return new float[]{w / 2 - h * .5f, y, w / 2 + h * .5f, y + h * .12f};
    }

    private boolean soatBosildi(float x, float y) { return y < getHeight() * .14f && Math.abs(x - getWidth() / 2f) < getHeight() * .52f; }

    @Override
    public boolean onTouchEvent(MotionEvent e) {
        int a = e.getActionMasked(), i = e.getActionIndex(), id = e.getPointerId(i);
        float x = e.getX(i), y = e.getY(i), w = getWidth(), h = getHeight();
        if (a == MotionEvent.ACTION_DOWN || a == MotionEvent.ACTION_POINTER_DOWN) {
            if (o.savol != null) {
                for (int k = 0; k < o.variant.length; k++)
                    if (Math.abs(y - (h * .5f + k * h * .14f)) < h * .065f && Math.abs(x - w / 2) < w * .3f) { o.tanla(k); break; }
            } else if (menyu) {
                for (int k = 0; k < 13; k++) {
                    float[] q = menyuJoy(k);
                    if (x < q[0] || x > q[2] || y < q[1] || y > q[3]) continue;
                    if (k < 10) { o.bor(k); menyu = false; bosh(); }
                    else if (k < 12) o.garaj(k == 11);
                    else menyu = false;
                    break;
                }
            } else if (panel) {
                int k = 0;
                for (; k < 4; k++) { float[] q = panelJoy(k); if (x > q[0] && x < q[2] && y > q[1] && y < q[3]) break; }
                synchronized (o) {
                    Vaqt v = o.vaqt;
                    if (k == 0) { v.rejim = (v.rejim + 1) % 3; if (v.rejim == 0) v.ms = System.currentTimeMillis(); }
                    else if (k == 1) v.ms += 3 * 3600000L;
                    else if (k == 2) v.keyingiFasl();
                    else if (k == 3) v.havo = (v.havo + 1) % 3;
                    else panel = false;
                    v.yangila(0);
                }
            } else if (xarita) xarita = false;
            else if (x > w - h * .46f && y < h * .46f) xarita = true;
            else if (soatBosildi(x, y)) panel = true;
            else if (ichida(joylarJoy(), x, y)) { menyu = true; bosh(); }
            else if (ichida(kameraJoy(), x, y)) o.kamera = (o.kamera + 1) % 3;
            else if (ichida(amalJoy(), x, y)) o.amal();
            else if (ichida(mashinaJoy(), x, y)) { o.mashinaTugma(); bosh(); }
            else if (ichida(ishJoy(), x, y)) o.taksi();
            else if (o.mingan != null && ichida(nitroJoy(), x, y)) { nitroId = id; o.nitro = true; }
            else if (o.mingan != null && ichida(signalJoy(), x, y)) o.signal = true;
            else if (o.mingan != null && ichida(gazJoy(), x, y)) { gazId = id; o.jy = -1; }
            else if (o.mingan != null && ichida(tormozJoy(), x, y)) { tormozId = id; o.jy = 1; }
            else if (o.mingan != null && ichida(rulJoy(), x, y)) { rulId = id; rulBoshi = x; }
            else if (o.mingan == null && o.vaqt.fasl == 0 && o.xona < 0 && ichida(qorJoy(), x, y)) o.qorOtish();
            else if (o.mingan == null && x < w * .42f && joyId < 0) { joyId = id; jx0 = jx1 = x; jy0 = jy1 = y; }
            else if (burId < 0) { burId = id; burX = x; }
        } else if (a == MotionEvent.ACTION_MOVE) {
            for (int k = 0; k < e.getPointerCount(); k++) {
                int p2 = e.getPointerId(k);
                if (p2 == joyId) {
                    jx1 = e.getX(k); jy1 = e.getY(k);
                    float r = h * .14f;
                    o.jx = Math.max(-1, Math.min(1, (jx1 - jx0) / r));
                    o.jy = Math.max(-1, Math.min(1, (jy1 - jy0) / r));
                } else if (p2 == rulId) {
                    rulB = Math.max(-1, Math.min(1, (e.getX(k) - rulBoshi) / (h * .18f)));
                    o.jx = rulB;
                } else if (p2 == burId) {
                    o.kam -= (e.getX(k) - burX) / h * 4;
                    burX = e.getX(k);
                }
            }
        } else if (a == MotionEvent.ACTION_UP || a == MotionEvent.ACTION_CANCEL || a == MotionEvent.ACTION_POINTER_UP) {
            boolean hammasi = a != MotionEvent.ACTION_POINTER_UP;
            if (hammasi) bosh();
            if (id == joyId) { joyId = -1; o.jx = o.jy = 0; }
            if (id == rulId) { rulId = -1; rulB = 0; o.jx = 0; }
            if (id == gazId) { gazId = -1; o.jy = tormozId >= 0 ? 1 : 0; }
            if (id == tormozId) { tormozId = -1; o.jy = gazId >= 0 ? -1 : 0; }
            if (id == burId) burId = -1;
            if (id == nitroId) { nitroId = -1; o.nitro = false; }
            o.signal = false;
        }
        return true;
    }

    private void bosh() {
        joyId = rulId = gazId = tormozId = nitroId = burId = -1;
        rulB = 0;
        o.jx = o.jy = 0;
        o.nitro = false;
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

    private static final int QOL = 0, MASHINA = 1, ESHIK = 2, TAKSI = 3, BEKOR = 4, BIP = 5, NITRO = 6, KAMERA = 7, QOR = 8, JOY_BELGI = 9;

    /** shisha uslubidagi yumaloq tugma: belgi va yozuv */
    private void tugma(Canvas c, float[] j, int rang, int belgi, String s, boolean faol) {
        float x = j[0], y = j[1], r = j[2];
        p.setStyle(Paint.Style.FILL);
        p.setColor(0x33000000);
        c.drawCircle(x, y + r * .10f, r * 1.04f, p);
        p.setColor(faol ? rang : 0x66182030);
        c.drawCircle(x, y, r, p);
        p.setStyle(Paint.Style.STROKE);
        p.setStrokeWidth(r * .07f);
        p.setColor(faol ? 0xEEFFFFFF : 0x55FFFFFF);
        c.drawCircle(x, y, r * .96f, p);
        float k = s == null ? r * .55f : r * .40f, by = s == null ? y : y - r * .17f;
        belgiChiz(c, belgi, x, by, k, faol ? 0xFFFFFFFF : 0x99FFFFFF);
        if (s != null) yoz(c, s, x, y + r * .63f, r * .27f, faol ? 0xFFFFFFFF : 0x99FFFFFF, Paint.Align.CENTER);
    }

    private final Path yol = new Path();
    private final RectF quti = new RectF();

    private void belgiChiz(Canvas c, int t, float x, float y, float k, int rang) {
        p.setColor(rang);
        p.setStyle(Paint.Style.FILL);
        p.setStrokeCap(Paint.Cap.ROUND);
        p.setStrokeJoin(Paint.Join.ROUND);
        yol.reset();
        if (t == QOL) {
            p.setStyle(Paint.Style.STROKE);
            p.setStrokeWidth(k * .28f);
            for (int i = 0; i < 4; i++) c.drawLine(x - k * .45f + i * k * .30f, y + k * .1f, x - k * .45f + i * k * .30f, y - k * (i == 0 || i == 3 ? .55f : .85f), p);
            c.drawLine(x - k * .5f, y + k * .35f, x - k * .9f, y - k * .05f, p);
            p.setStyle(Paint.Style.FILL);
            quti.set(x - k * .6f, y - k * .05f, x + k * .6f, y + k * .85f);
            c.drawRoundRect(quti, k * .4f, k * .4f, p);
        } else if (t == MASHINA || t == TAKSI) {
            yol.moveTo(x - k, y + k * .45f);
            yol.lineTo(x - k, y); yol.lineTo(x - k * .65f, y - k * .1f); yol.lineTo(x - k * .35f, y - k * .6f);
            yol.lineTo(x + k * .4f, y - k * .6f); yol.lineTo(x + k * .72f, y - k * .1f); yol.lineTo(x + k, y);
            yol.lineTo(x + k, y + k * .45f);
            yol.close();
            c.drawPath(yol, p);
            for (int i = -1; i <= 1; i += 2) { c.drawCircle(x + i * k * .55f, y + k * .5f, k * .27f, p); }
            if (t == TAKSI) c.drawRect(x - k * .25f, y - k * .95f, x + k * .25f, y - k * .68f, p);
        } else if (t == ESHIK) {
            p.setStyle(Paint.Style.STROKE);
            p.setStrokeWidth(k * .2f);
            c.drawRect(x - k * .8f, y - k * .85f, x + k * .1f, y + k * .85f, p);
            c.drawLine(x - k * .2f, y, x + k * .9f, y, p);
            c.drawLine(x + k * .55f, y - k * .35f, x + k * .9f, y, p);
            c.drawLine(x + k * .55f, y + k * .35f, x + k * .9f, y, p);
        } else if (t == BEKOR) {
            p.setStyle(Paint.Style.STROKE);
            p.setStrokeWidth(k * .3f);
            c.drawLine(x - k * .6f, y - k * .6f, x + k * .6f, y + k * .6f, p);
            c.drawLine(x + k * .6f, y - k * .6f, x - k * .6f, y + k * .6f, p);
        } else if (t == BIP) {
            yol.moveTo(x - k * .8f, y - k * .3f); yol.lineTo(x - k * .35f, y - k * .3f); yol.lineTo(x + k * .25f, y - k * .8f);
            yol.lineTo(x + k * .25f, y + k * .8f); yol.lineTo(x - k * .35f, y + k * .3f); yol.lineTo(x - k * .8f, y + k * .3f);
            yol.close();
            c.drawPath(yol, p);
            p.setStyle(Paint.Style.STROKE);
            p.setStrokeWidth(k * .14f);
            quti.set(x - k * .1f, y - k * .6f, x + k, y + k * .6f);
            c.drawArc(quti, -45, 90, false, p);
        } else if (t == NITRO) {
            yol.moveTo(x + k * .25f, y - k); yol.lineTo(x - k * .55f, y + k * .15f); yol.lineTo(x - k * .05f, y + k * .15f);
            yol.lineTo(x - k * .25f, y + k); yol.lineTo(x + k * .55f, y - k * .15f); yol.lineTo(x + k * .05f, y - k * .15f);
            yol.close();
            c.drawPath(yol, p);
        } else if (t == JOY_BELGI) {
            c.drawCircle(x, y - k * .3f, k * .62f, p);
            yol.moveTo(x - k * .55f, y - k * .05f); yol.lineTo(x, y + k * .95f); yol.lineTo(x + k * .55f, y - k * .05f);
            yol.close();
            c.drawPath(yol, p);
            p.setColor(0xFF6A2050);
            c.drawCircle(x, y - k * .3f, k * .24f, p);
        } else if (t == KAMERA) {
            quti.set(x - k, y - k * .55f, x + k, y + k * .7f);
            c.drawRoundRect(quti, k * .25f, k * .25f, p);
            c.drawRect(x - k * .35f, y - k * .85f, x + k * .35f, y - k * .5f, p);
            p.setColor(0xFF1A2236);
            c.drawCircle(x, y + k * .08f, k * .42f, p);
            p.setColor(rang);
            c.drawCircle(x, y + k * .08f, k * .22f, p);
        } else {
            p.setStyle(Paint.Style.STROKE);
            p.setStrokeWidth(k * .14f);
            for (int i = 0; i < 3; i++) {
                float dx = (float) Math.cos(i * Math.PI / 3) * k * .9f, dy = (float) Math.sin(i * Math.PI / 3) * k * .9f;
                c.drawLine(x - dx, y - dy, x + dx, y + dy, p);
            }
        }
        p.setStyle(Paint.Style.FILL);
    }

    private void pedal(Canvas c, float[] j, boolean bosilgan, int rang, String s) {
        float x = j[0], y = j[1], r = j[2];
        quti.set(x - r * .68f, y - r, x + r * .68f, y + r);
        p.setStyle(Paint.Style.FILL);
        p.setColor(bosilgan ? rang : 0x88202838);
        c.drawRoundRect(quti, r * .3f, r * .3f, p);
        p.setStyle(Paint.Style.STROKE);
        p.setStrokeWidth(r * .07f);
        p.setColor(0xDDFFFFFF);
        c.drawRoundRect(quti, r * .3f, r * .3f, p);
        for (int i = -2; i <= 2; i++) c.drawLine(x - r * .4f, y + i * r * .24f - r * .1f, x + r * .4f, y + i * r * .24f - r * .1f, p);
        yoz(c, s, x, y + r * .82f, r * .24f, 0xFFFFFFFF, Paint.Align.CENTER);
    }

    private void rul(Canvas c) {
        float[] j = rulJoy();
        float r = j[2] * .88f;
        c.save();
        c.rotate(rulB * 110, j[0], j[1]);
        p.setStyle(Paint.Style.FILL);
        p.setColor(0x44101828);
        c.drawCircle(j[0], j[1], r, p);
        p.setStyle(Paint.Style.STROKE);
        p.setStrokeWidth(r * .17f);
        p.setColor(0xDD20242C);
        c.drawCircle(j[0], j[1], r * .9f, p);
        p.setStrokeWidth(r * .05f);
        p.setColor(0xFFFFC94D);
        c.drawCircle(j[0], j[1], r, p);
        p.setStrokeWidth(r * .14f);
        p.setColor(0xDDFFFFFF);
        c.drawLine(j[0] - r * .82f, j[1], j[0] + r * .82f, j[1], p);
        c.drawLine(j[0], j[1], j[0], j[1] + r * .82f, p);
        p.setStyle(Paint.Style.FILL);
        c.drawCircle(j[0], j[1], r * .24f, p);
        c.restore();
    }

    private void pill(Canvas c, float x0, float y0, float x1, float y1) {
        quti.set(x0, y0, x1, y1);
        p.setStyle(Paint.Style.FILL);
        p.setColor(0x99101828);
        c.drawRoundRect(quti, (y1 - y0) / 2, (y1 - y0) / 2, p);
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
            pill(c, h * .03f, h * .03f, h * .58f, h * .21f);
            yoz(c, o.pul + " so'm", h * .08f, h * .11f, h * .062f, 0xFFFFD428, Paint.Align.LEFT);
            p.setColor(0x44FFFFFF);
            c.drawRect(h * .08f, h * .145f, h * .42f, h * .17f, p);
            p.setColor(o.quvvat > 30 ? 0xFF35E070 : 0xFFFF5040);
            c.drawRect(h * .08f, h * .145f, h * .08f + h * .34f * o.quvvat / 100f, h * .17f, p);
            if (o.olma > 0) yoz(c, "Olma " + o.olma, h * .44f, h * .175f, h * .035f, 0xFFFFFFFF, Paint.Align.LEFT);
            Vaqt v = o.vaqt;
            pill(c, w / 2 - h * .52f, h * .025f, w / 2 + h * .52f, h * .135f);
            yoz(c, v.matn(), w / 2, h * .08f, h * .044f, 0xFFFFFFFF, Paint.Align.CENTER);
            yoz(c, Vaqt.FASL[v.fasl] + " · " + (v.yogin ? v.fasl == 0 ? "qor" : "yomg'ir" : v.kech > .5f ? "ochiq tun" : "ochiq havo"), w / 2, h * .122f, h * .032f, 0xFF9FD8FF, Paint.Align.CENTER);
            c.save();
            c.translate(0, h * .12f);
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
            c.restore();
            if (o.xabarVaqt > 0) yoz(c, o.xabar, w / 2, h * .38f, h * .055f, 0xFFFFFFFF, Paint.Align.CENTER);
            Dunyo.Nuqta n = o.yaqinNuqta();
            if (n != null && o.ish != 5) yoz(c, n.nomi, w / 2, h * .66f, h * .055f, 0xFFFFD428, Paint.Align.CENTER);

            boolean faol = n != null || o.ish == 5;
            boolean mm = o.mingan != null || o.yaqinMashina() != null;
            if (o.mingan == null) {
                float r = h * .14f;
                float bx = joyId >= 0 ? jx0 : h * .26f, by = joyId >= 0 ? jy0 : h * .74f;
                p.setStyle(Paint.Style.FILL);
                p.setColor(0x44101828);
                c.drawCircle(bx, by, r, p);
                p.setStyle(Paint.Style.STROKE);
                p.setStrokeWidth(h * .006f);
                p.setColor(0x99FFFFFF);
                c.drawCircle(bx, by, r, p);
                p.setStyle(Paint.Style.FILL);
                p.setColor(0xEEFFFFFF);
                c.drawCircle(bx + o.jx * r * .6f, by + o.jy * r * .6f, r * .40f, p);
                tugma(c, amalJoy(), 0xDD2E9E4F, QOL, "AMAL", faol);
                tugma(c, mashinaJoy(), 0xDD1E73D8, MASHINA, "MINISH", mm);
                tugma(c, ishJoy(), o.ish != 0 ? 0xDDE8323C : 0xDDC98A2E, o.ish != 0 ? BEKOR : TAKSI, o.ish != 0 ? "BEKOR" : "TAKSI", true);
                if (v.fasl == 0 && o.xona < 0) tugma(c, qorJoy(), 0xDD4AA8E0, QOR, "QOR", true);
            } else {
                rul(c);
                pedal(c, gazJoy(), gazId >= 0, 0xEE2E9E4F, "GAZ");
                pedal(c, tormozJoy(), tormozId >= 0, 0xEEE8323C, "TORMOZ");
                tugma(c, nitroJoy(), 0xDD1E73D8, NITRO, "NITRO", true);
                tugma(c, signalJoy(), o.signal ? 0xEEFFB000 : 0xAA303850, BIP, null, true);
                tugma(c, mashinaJoy(), 0xDD1E73D8, ESHIK, "TUSHISH", true);
                tugma(c, ishJoy(), o.ish != 0 ? 0xDDE8323C : 0xDDC98A2E, o.ish != 0 ? BEKOR : TAKSI, o.ish != 0 ? "BEKOR" : "TAKSI", true);
                if (faol) tugma(c, amalJoy(), 0xDD2E9E4F, QOL, "AMAL", true);
                spidometr(c, w * .5f, h * .83f, h * .11f);
            }
            tugma(c, kameraJoy(), 0xAA303850, KAMERA, null, true);
            tugma(c, joylarJoy(), 0xCC8A2E6A, JOY_BELGI, null, true);
            kichikXarita(c, w - h * .23f, h * .23f, h * .19f);
            if (xarita) kattaXarita(c);

            if (menyu) {
                p.setStyle(Paint.Style.FILL);
                p.setColor(0xDD0C1224);
                c.drawRect(0, 0, w, h, p);
                yoz(c, "Mashhur joylar va garaj", w / 2, h * .09f, h * .055f, 0xFFFFD428, Paint.Align.CENTER);
                Oyin.Mashina m = o.mingan != null ? o.mingan : o.mashinalar.get(0);
                for (int k = 0; k < 13; k++) {
                    float[] t = menyuJoy(k);
                    quti.set(t[0], t[1], t[2], t[3]);
                    p.setStyle(Paint.Style.FILL);
                    p.setColor(k < 10 ? 0xFF27457E : k < 12 ? 0xFF2E6F48 : 0xFF5A3048);
                    c.drawRoundRect(quti, h * .04f, h * .04f, p);
                    String s = k < 10 ? Dunyo.JOY[k] : k == 10 ? "Mashina: " + Mashinalar.NOMI[m.model] : k == 11 ? "Rangi: " + Mashinalar.RANG_NOMI[m.rang] : "Yopish";
                    yoz(c, s, (t[0] + t[2]) / 2, t[1] + h * .065f, h * .04f, 0xFFFFFFFF, Paint.Align.CENTER);
                }
            }
            if (panel) {
                p.setStyle(Paint.Style.FILL);
                p.setColor(0xDD0C1224);
                c.drawRect(0, 0, w, h, p);
                yoz(c, v.matn(), w / 2, h * .13f, h * .06f, 0xFFFFD428, Paint.Align.CENTER);
                String[] q = {"Tezlik: " + Vaqt.TEZLIK_NOMI[v.rejim], "Soatni +3 ga surish", "Keyingi faslga o'tish", "Ob-havo: " + Vaqt.HAVO_NOMI[v.havo], "Yopish"};
                for (int k = 0; k < 5; k++) {
                    float[] t = panelJoy(k);
                    quti.set(t[0], t[1], t[2], t[3]);
                    p.setStyle(Paint.Style.FILL);
                    p.setColor(k == 4 ? 0xFF5A3048 : 0xFF27457E);
                    c.drawRoundRect(quti, h * .05f, h * .05f, p);
                    yoz(c, q[k], w / 2, t[1] + h * .08f, h * .05f, 0xFFFFFFFF, Paint.Align.CENTER);
                }
            }
            if (o.savol != null) {
                p.setStyle(Paint.Style.FILL);
                p.setColor(0xEE101830);
                quti.set(w * .14f, h * .15f, w * .86f, h * .93f);
                c.drawRoundRect(quti, h * .05f, h * .05f, p);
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
