package com.example.aziz.yordamchi;

import android.app.Activity;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

/** Chat, tahlil va video oynalari uchun umumiy ko'rinish. */
public class Oyna extends Activity {
    LinearLayout asos, ich;
    ScrollView varaq;

    int dp(int v) { return (int) (v * getResources().getDisplayMetrics().density); }

    String kalit() { return getSharedPreferences("sozlama", MODE_PRIVATE).getString("kalit", ""); }

    void yasa(String sarlavha) {
        asos = new LinearLayout(this);
        asos.setOrientation(LinearLayout.VERTICAL);
        asos.setBackgroundColor(0xFF0B0F2E);
        asos.setPadding(dp(16), dp(36), dp(16), dp(12));
        TextView t = new TextView(this);
        t.setText(sarlavha);
        t.setTextSize(22);
        t.setTextColor(Color.WHITE);
        asos.addView(t);
        varaq = new ScrollView(this);
        ich = new LinearLayout(this);
        ich.setOrientation(LinearLayout.VERTICAL);
        varaq.addView(ich);
        asos.addView(varaq, new LinearLayout.LayoutParams(-1, 0, 1f));
        setContentView(asos);
    }

    TextView pufak(String s, boolean meniki) {
        TextView t = new TextView(this);
        t.setText(s);
        t.setTextSize(16);
        t.setTextColor(Color.WHITE);
        t.setTextIsSelectable(true);
        t.setPadding(dp(14), dp(10), dp(14), dp(10));
        GradientDrawable g = new GradientDrawable();
        g.setColor(meniki ? 0xFF4A3FA8 : 0xFF1C2352);
        g.setCornerRadius(dp(18));
        t.setBackground(g);
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-2, -2);
        p.topMargin = dp(8);
        p.gravity = meniki ? android.view.Gravity.END : android.view.Gravity.START;
        ich.addView(t, p);
        varaq.post(() -> varaq.fullScroll(ScrollView.FOCUS_DOWN));
        return t;
    }

    Button tugma(LinearLayout l, String s, Runnable r) {
        Button b = new Button(this);
        b.setText(s);
        b.setAllCaps(false);
        b.setOnClickListener(v -> r.run());
        l.addView(b);
        return b;
    }

    EditText maydon(LinearLayout l, String ishora) {
        EditText e = new EditText(this);
        e.setHint(ishora);
        e.setTextColor(Color.WHITE);
        e.setHintTextColor(0xFF8A90B5);
        l.addView(e);
        return e;
    }
}
