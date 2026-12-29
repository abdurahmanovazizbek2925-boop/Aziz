package com.example.aziz.yordamchi;

import android.app.Activity;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.Switch;
import android.widget.TextView;

/** Chat, tahlil, video va sozlama oynalari uchun umumiy ko'rinish. */
public class Oyna extends Activity {
    LinearLayout asos, ich;
    ScrollView varaq;

    int dp(int v) { return (int) (v * getResources().getDisplayMetrics().density); }

    String kalit() { return getSharedPreferences("sozlama", MODE_PRIVATE).getString("kalit", ""); }

    GradientDrawable fon(int radius, int... ranglar) {
        GradientDrawable g = new GradientDrawable(GradientDrawable.Orientation.TL_BR,
                ranglar.length > 1 ? ranglar : new int[]{ranglar[0], ranglar[0]});
        g.setCornerRadius(dp(radius));
        g.setStroke(dp(1), 0x33A8B8FF);
        return g;
    }

    void yasa(String sarlavha) {
        getWindow().setStatusBarColor(0xFF0B0F2E);
        getWindow().setNavigationBarColor(0xFF05060F);
        asos = new LinearLayout(this);
        asos.setOrientation(LinearLayout.VERTICAL);
        asos.setBackground(new GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM,
                new int[]{0xFF0B0F2E, 0xFF1A0F3D, 0xFF05060F}));
        asos.setPadding(dp(16), dp(36), dp(16), dp(12));
        TextView t = new TextView(this);
        t.setText(sarlavha);
        t.setTextSize(24);
        t.setTextColor(Color.WHITE);
        t.setTypeface(android.graphics.Typeface.DEFAULT_BOLD);
        t.setShadowLayer(dp(10), 0, 0, 0xFF6F7BFF);
        t.setPadding(0, 0, 0, dp(8));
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
        t.setPadding(dp(16), dp(11), dp(16), dp(11));
        t.setBackground(meniki ? fon(20, 0xFF5B4BD6, 0xFF2F6FE0) : fon(20, 0xFF1C2352, 0xFF231A55));
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-2, -2);
        p.topMargin = dp(8);
        p.gravity = meniki ? android.view.Gravity.END : android.view.Gravity.START;
        if (meniki) p.leftMargin = dp(40); else p.rightMargin = dp(40);
        ich.addView(t, p);
        pastga();
        return t;
    }

    void pastga() { varaq.post(() -> varaq.fullScroll(ScrollView.FOCUS_DOWN)); }

    Button tugma(LinearLayout l, String s, Runnable r) {
        Button b = new Button(this);
        b.setText(s);
        b.setAllCaps(false);
        b.setTextColor(Color.WHITE);
        b.setTextSize(15);
        b.setStateListAnimator(null);
        b.setMinWidth(0);
        b.setMinimumWidth(0);
        b.setPadding(dp(10), 0, dp(10), 0);
        b.setBackground(new RippleDrawable(ColorStateList.valueOf(0x55FFFFFF), fon(24, 0xFF35409A, 0xFF5A35A8), null));
        boolean yonma = l.getOrientation() == LinearLayout.HORIZONTAL;
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(yonma ? 0 : -1, dp(50), yonma ? 1f : 0f);
        p.topMargin = dp(8);
        if (yonma && l.getChildCount() > 0) p.leftMargin = dp(8);
        b.setOnClickListener(v -> r.run());
        l.addView(b, p);
        return b;
    }

    EditText maydon(LinearLayout l, String ishora) {
        EditText e = new EditText(this);
        e.setHint(ishora);
        e.setTextColor(Color.WHITE);
        e.setHintTextColor(0xFF8A90B5);
        e.setBackground(fon(22, 0x22FFFFFF));
        e.setPadding(dp(18), dp(12), dp(18), dp(12));
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-1, -2);
        p.topMargin = dp(8);
        l.addView(e, p);
        return e;
    }

    Switch kalitcha(LinearLayout l, String nom, String kalitNomi, boolean odatda, Runnable keyin) {
        Switch s = new Switch(this);
        s.setText(nom);
        s.setTextColor(Color.WHITE);
        s.setTextSize(16);
        s.setPadding(dp(16), dp(14), dp(16), dp(14));
        s.setBackground(fon(18, 0x18FFFFFF));
        s.setChecked(Ovoz.sozlama(this).getBoolean(kalitNomi, odatda));
        s.setOnCheckedChangeListener((v, on) -> {
            Ovoz.sozlama(this).edit().putBoolean(kalitNomi, on).apply();
            if (keyin != null) keyin.run();
        });
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-1, -2);
        p.topMargin = dp(8);
        l.addView(s, p);
        return s;
    }
}
