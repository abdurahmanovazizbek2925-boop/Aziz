package com.example.aziz.yordamchi;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.os.Build;
import android.os.Bundle;
import android.text.InputType;
import android.view.Gravity;
import android.view.WindowManager;
import android.widget.*;

/** Ilovaning o'z PIN qulfi. PIN yoki kalit so'z bilan ochiladi. */
public class QulfEkran extends Activity {
    private static QulfEkran ochiq;

    static String pin(Context c) { return Ovoz.sozlama(c).getString("pin", ""); }

    static boolean och() {
        if (ochiq == null) return false;
        ochiq.finish();
        ochiq = null;
        return true;
    }

    @Override protected void onCreate(Bundle b) {
        super.onCreate(b);
        boolean yangi = getIntent().getBooleanExtra("yangi", false);
        if (!yangi) {
            ochiq = this;
            if (Build.VERSION.SDK_INT >= 27) setShowWhenLocked(true);
            else getWindow().addFlags(WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED);
        }
        LinearLayout l = new LinearLayout(this);
        l.setOrientation(LinearLayout.VERTICAL);
        l.setGravity(Gravity.CENTER);
        l.setPadding(60, 60, 60, 60);
        l.setBackgroundColor(Color.rgb(12, 16, 32));
        TextView t = new TextView(this);
        t.setText(yangi ? "Yangi PIN (4–8 raqam). Bo'sh saqlasangiz qulf o'chadi." : "🔒 PIN kiriting yoki kalit so'zni ayting");
        t.setTextColor(Color.WHITE);
        t.setTextSize(18);
        t.setGravity(Gravity.CENTER);
        EditText e = new EditText(this);
        e.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_VARIATION_PASSWORD);
        e.setTextColor(Color.WHITE);
        e.setGravity(Gravity.CENTER);
        e.setTextSize(30);
        Button k = new Button(this);
        k.setText(yangi ? "Saqlash" : "Ochish");
        k.setOnClickListener(v -> {
            String s = e.getText().toString();
            if (yangi) {
                if (!s.isEmpty() && (s.length() < 4 || s.length() > 8)) { t.setText("4–8 ta raqam yozing"); return; }
                Ovoz.sozlama(this).edit().putString("pin", s).apply();
                Toast.makeText(this, s.isEmpty() ? "PIN qulf o'chirildi" : "PIN saqlandi ✅", Toast.LENGTH_SHORT).show();
                finish();
            } else if (s.equals(pin(this))) och();
            else { e.setText(""); t.setText("PIN noto'g'ri"); }
        });
        l.addView(t);
        l.addView(e, new LinearLayout.LayoutParams(-1, -2));
        l.addView(k);
        setContentView(l);
    }

    @Override public void onBackPressed() { if (getIntent().getBooleanExtra("yangi", false)) finish(); }
    @Override protected void onDestroy() { if (ochiq == this) ochiq = null; super.onDestroy(); }
}
