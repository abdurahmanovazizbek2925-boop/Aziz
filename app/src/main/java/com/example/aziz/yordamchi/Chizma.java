package com.example.aziz.yordamchi;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.view.MotionEvent;
import android.view.View;
import java.util.function.Consumer;

/** 3x3 nuqtali chizma qulfi: barmoq ko'tarilganda o'tilgan nuqtalar ketma-ketligini beradi. */
final class Chizma extends View {
    private final Consumer<String> tayyor;
    private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final StringBuilder yol = new StringBuilder();
    private float x, y;
    private boolean chizyapti;

    Chizma(Context c, Consumer<String> tayyor) { super(c); this.tayyor = tayyor; }

    private float o(int i) { return getWidth() * (i + 0.5f) / 3; }

    @Override protected void onDraw(Canvas c) {
        float d = getResources().getDisplayMetrics().density;
        p.setColor(Color.rgb(127, 224, 192));
        p.setStrokeWidth(6 * d);
        for (int i = 1; i < yol.length(); i++) {
            int a = yol.charAt(i - 1) - '1', b = yol.charAt(i) - '1';
            c.drawLine(o(a % 3), o(a / 3), o(b % 3), o(b / 3), p);
        }
        if (chizyapti && yol.length() > 0) {
            int a = yol.charAt(yol.length() - 1) - '1';
            c.drawLine(o(a % 3), o(a / 3), x, y, p);
        }
        for (int i = 0; i < 9; i++) {
            boolean bor = yol.indexOf(String.valueOf(i + 1)) >= 0;
            p.setColor(bor ? Color.rgb(127, 224, 192) : Color.WHITE);
            c.drawCircle(o(i % 3), o(i / 3), (bor ? 16 : 10) * d, p);
        }
    }

    @Override public boolean onTouchEvent(MotionEvent e) {
        x = e.getX();
        y = e.getY();
        if (e.getAction() == MotionEvent.ACTION_DOWN) { yol.setLength(0); chizyapti = true; }
        for (int i = 0; i < 9; i++)
            if (Math.hypot(x - o(i % 3), y - o(i / 3)) < getWidth() / 8.0 && yol.indexOf(String.valueOf(i + 1)) < 0)
                yol.append(i + 1);
        if (e.getAction() == MotionEvent.ACTION_UP) {
            chizyapti = false;
            String s = yol.toString();
            yol.setLength(0);
            if (!s.isEmpty()) tayyor.accept(s);
        }
        invalidate();
        return true;
    }
}
