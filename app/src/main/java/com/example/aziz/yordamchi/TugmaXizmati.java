package com.example.aziz.yordamchi;

import android.accessibilityservice.AccessibilityService;
import android.content.Intent;
import android.os.SystemClock;
import android.view.KeyEvent;
import android.view.accessibility.AccessibilityEvent;

/** Ovoz tugmalari: balandlatish x2 - yoqadi, pasaytirish x3 - o'chiradi. */
public class TugmaXizmati extends AccessibilityService {
    private long oxirgiBaland, oxirgiPast;
    private int baland, past;

    @Override
    protected boolean onKeyEvent(KeyEvent e) {
        if (e.getAction() != KeyEvent.ACTION_DOWN || e.getRepeatCount() > 0) return false;
        long t = SystemClock.uptimeMillis();
        if (e.getKeyCode() == KeyEvent.KEYCODE_VOLUME_UP) {
            baland = t - oxirgiBaland < 600 ? baland + 1 : 1;
            oxirgiBaland = t;
            past = 0;
            if (baland == 2) {
                baland = 0;
                Intent i = new Intent(this, PanelActivity.class);
                i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_SINGLE_TOP);
                i.putExtra("tingla", true);
                startActivity(i);
            }
        } else if (e.getKeyCode() == KeyEvent.KEYCODE_VOLUME_DOWN) {
            past = t - oxirgiPast < 600 ? past + 1 : 1;
            oxirgiPast = t;
            baland = 0;
            if (past == 3) {
                past = 0;
                if (MainActivity.ochiq != null) MainActivity.ochiq.ochir();
            }
        }
        return false; // ovoz balandligi odatdagidek o'zgaradi
    }

    @Override public void onAccessibilityEvent(AccessibilityEvent event) { }
    @Override public void onInterrupt() { }
}
