package com.example.poyga;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.view.MotionEvent;
import android.view.View;

/** Ekran ustidagi tugmalar va ko'rsatkichlar. */
class Boshqaruv extends View {
    private final Game g;
    private final Runnable chiqish;
    private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);

    Boshqaruv(Context c, Game g, Runnable chiqish) {
        super(c);
        this.g = g;
        this.chiqish = chiqish;
    }

    // tugmalar: chap, o'ng, tormoz, gaz
    private float[] joy(int i) {
        float w = getWidth(), h = getHeight(), r = h * .13f;
        float[] x = {r * 1.35f, r * 3.75f, w - r * 3.75f, w - r * 1.35f};
        return new float[]{x[i], h - r * 1.3f, r};
    }

    @Override
    public boolean onTouchEvent(MotionEvent e) {
        boolean[] b = new boolean[4];
        int a = e.getActionMasked();
        for (int k = 0; k < e.getPointerCount(); k++) {
            if ((a == MotionEvent.ACTION_UP || a == MotionEvent.ACTION_CANCEL)) break;
            if (a == MotionEvent.ACTION_POINTER_UP && k == e.getActionIndex()) continue;
            for (int i = 0; i < 4; i++) {
                float[] j = joy(i);
                if (Math.hypot(e.getX(k) - j[0], e.getY(k) - j[1]) < j[2] * 1.2f) b[i] = true;
            }
        }
        g.chap = b[0];
        g.ong = b[1];
        g.tormoz = b[2];
        g.gaz = b[3];
        if (a == MotionEvent.ACTION_DOWN && e.getX() > getWidth() - getHeight() * .14f && e.getY() < getHeight() * .14f) chiqish.run();
        return true;
    }

    private void yoz(Canvas c, String s, float x, float y, float katta, int rang) {
        p.setTextAlign(Paint.Align.CENTER);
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

    @Override
    protected void onDraw(Canvas c) {
        float w = getWidth(), h = getHeight();
        String[] belgi = {"◀", "▶", "■", "▲"};
        boolean[] bos = {g.chap, g.ong, g.tormoz, g.gaz};
        for (int i = 0; i < 4; i++) {
            float[] j = joy(i);
            p.setStyle(Paint.Style.FILL);
            p.setColor(bos[i] ? 0xCCFFD428 : i == 3 ? 0x8835C759 : i == 2 ? 0x88E8323C : 0x66000000);
            c.drawCircle(j[0], j[1], j[2], p);
            yoz(c, belgi[i], j[0], j[1] + j[2] * .3f, j[2] * .85f, 0xFFFFFFFF);
        }
        Mashina m = g.m[g.men];
        yoz(c, g.orin() + "-O'RIN", h * .2f, h * .11f, h * .09f, 0xFFFFD428);
        yoz(c, "AYLANA " + Math.min(Game.AYLANA, m.aylana + 1) + "/" + Game.AYLANA, h * .24f, h * .2f, h * .065f, 0xFFFFFFFF);
        yoz(c, (int) (Math.abs(m.tezlik) * 4.2f) + " km/soat", w / 2, h - h * .05f, h * .08f, 0xFFFFFFFF);
        yoz(c, "✕", w - h * .07f, h * .1f, h * .08f, 0xFFFFFFFF);

        // kichik xarita
        Trek t = g.trek;
        float s = h * .0007f, ox = w - h * .42f, oy = h * .2f;
        Path y = new Path();
        for (int i = 0; i < Trek.N; i += 4) {
            float x = ox - t.x[i] * s, z = oy + (t.z[i] - 40) * s * .8f;
            if (i == 0) y.moveTo(x, z); else y.lineTo(x, z);
        }
        y.close();
        p.setStyle(Paint.Style.STROKE);
        p.setStrokeWidth(h * .012f);
        p.setColor(0xAAFFFFFF);
        c.drawPath(y, p);
        p.setStyle(Paint.Style.FILL);
        for (int i = 0; i < Game.SONI; i++) {
            float[] r = Chizuvchi.RANG[i];
            p.setColor(android.graphics.Color.rgb((int) (r[0] * 255), (int) (r[1] * 255), (int) (r[2] * 255)));
            c.drawCircle(ox - g.m[i].x * s, oy + (g.m[i].z - 40) * s * .8f, h * (i == g.men ? .016f : .011f), p);
        }

        if (g.net != null && !g.net.boshlandi) yoz(c, "XONA EGASI BOSHLASHINI KUTING...", w / 2, h * .4f, h * .07f, 0xFFFFFFFF);
        else if (g.sanoq > 0) yoz(c, String.valueOf((int) Math.ceil(Math.min(3, g.sanoq))), w / 2, h * .45f, h * .25f, 0xFFFFD428);
        else if (g.vaqt < 1) yoz(c, "BOSHLADIK!", w / 2, h * .42f, h * .16f, 0xFF35E070);
        if (m.vaqt >= 0) {
            yoz(c, g.orin() == 1 ? "G'ALABA!" : "MARRA! " + g.orin() + "-O'RIN", w / 2, h * .36f, h * .14f, 0xFFFFD428);
            yoz(c, String.format("%.1f soniya", m.vaqt), w / 2, h * .48f, h * .08f, 0xFFFFFFFF);
            yoz(c, "Menyu uchun ✕ ni bosing", w / 2, h * .58f, h * .06f, 0xFFFFFFFF);
        }
        postInvalidateDelayed(30);
    }
}
