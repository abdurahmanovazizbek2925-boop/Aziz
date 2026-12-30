package com.example.aziz.yordamchi;

import android.app.Activity;
import android.content.Context;
import android.graphics.Color;
import android.graphics.PixelFormat;
import android.media.AudioManager;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.InputType;
import android.view.Gravity;
import android.view.View;
import android.view.WindowManager;
import android.widget.*;

/** Ilovaning PIN qulfi: butun ekranni yopadigan, surib bo'lmaydigan qatlam. Activity qismi PIN qo'yish uchun. */
public class QulfEkran extends Activity {
    private static View qatlam;

    static String pin(Context c) { return Ovoz.sozlama(c).getString("pin", ""); }

    static String chizma(Context c) { return Ovoz.sozlama(c).getString("chizma", ""); }

    static boolean bor(Context c) { return !pin(c).isEmpty() || !chizma(c).isEmpty(); }

    static boolean yopiq() { return qatlam != null; }

    static boolean och() {
        if (qatlam == null) return false;
        View v = qatlam;
        qatlam = null;
        try { v.getContext().getSystemService(WindowManager.class).removeView(v); } catch (Exception ignored) { }
        return true;
    }

    static void yop(Context c) {
        if (qatlam != null) return;
        float d = c.getResources().getDisplayMetrics().density;
        LinearLayout l = new LinearLayout(c);
        l.setOrientation(LinearLayout.VERTICAL);
        l.setGravity(Gravity.CENTER);
        l.setBackgroundColor(Color.rgb(12, 16, 32));
        TextView t = new TextView(c);
        t.setText("🔒 PIN kiriting yoki kalit so'zni ayting");
        t.setTextColor(Color.WHITE);
        t.setTextSize(18);
        t.setGravity(Gravity.CENTER);
        TextView nuqta = new TextView(c);
        nuqta.setTextColor(Color.WHITE);
        nuqta.setTextSize(32);
        nuqta.setGravity(Gravity.CENTER);
        l.addView(t);
        l.addView(nuqta, new LinearLayout.LayoutParams(-1, (int) (70 * d)));
        LinearLayout raqamlar = new LinearLayout(c);
        raqamlar.setOrientation(LinearLayout.VERTICAL);
        if (!chizma(c).isEmpty()) {
            t.setText("🔒 Chizmani chizing yoki kalit so'zni ayting");
            Chizma ch = new Chizma(c, s -> {
                if (s.equals(chizma(c))) och();
                else t.setText("Chizma noto'g'ri");
            });
            l.addView(ch, new LinearLayout.LayoutParams((int) (300 * d), (int) (300 * d)));
            if (!pin(c).isEmpty()) {
                raqamlar.setVisibility(View.GONE);
                Button almash = new Button(c);
                almash.setText("PIN bilan ochish");
                almash.setOnClickListener(v -> {
                    ch.setVisibility(View.GONE);
                    almash.setVisibility(View.GONE);
                    raqamlar.setVisibility(View.VISIBLE);
                    t.setText("🔒 PIN kiriting");
                });
                l.addView(almash, new LinearLayout.LayoutParams(-2, -2));
            } else raqamlar.setVisibility(View.GONE);
        }
        l.addView(raqamlar);
        StringBuilder kiritildi = new StringBuilder();
        String[] tugmalar = {"1", "2", "3", "4", "5", "6", "7", "8", "9", "⌫", "0", "✓"};
        LinearLayout qator = null;
        for (int i = 0; i < 12; i++) {
            if (i % 3 == 0) {
                qator = new LinearLayout(c);
                qator.setGravity(Gravity.CENTER);
                raqamlar.addView(qator);
            }
            String s = tugmalar[i];
            Button b = new Button(c);
            b.setText(s);
            b.setTextSize(26);
            b.setOnClickListener(v -> {
                if (s.equals("⌫")) { if (kiritildi.length() > 0) kiritildi.setLength(kiritildi.length() - 1); }
                else if (s.equals("✓")) {
                    if (kiritildi.toString().equals(pin(c))) { och(); return; }
                    kiritildi.setLength(0);
                    t.setText("PIN noto'g'ri");
                } else if (kiritildi.length() < 8) {
                    kiritildi.append(s);
                    if (kiritildi.toString().equals(pin(c))) { och(); return; }
                }
                nuqta.setText(new String(new char[kiritildi.length()]).replace("\0", "●"));
            });
            qator.addView(b, new LinearLayout.LayoutParams((int) (90 * d), (int) (76 * d)));
        }
        TextView belgi = new TextView(c);
        belgi.setTextColor(Color.WHITE);
        belgi.setTextSize(17);
        belgi.setGravity(Gravity.CENTER);
        belgi.setMaxLines(3);
        belgi.setPadding((int) (20 * d), (int) (12 * d), (int) (20 * d), (int) (12 * d));
        android.graphics.drawable.GradientDrawable fon = new android.graphics.drawable.GradientDrawable();
        fon.setColor(Color.rgb(59, 74, 170));
        fon.setCornerRadius(40 * d);
        belgi.setBackground(fon);
        belgi.setVisibility(View.INVISIBLE);
        LinearLayout.LayoutParams bp = new LinearLayout.LayoutParams(-2, -2);
        bp.topMargin = (int) (16 * d);
        l.addView(belgi, bp);
        android.util.DisplayMetrics m = new android.util.DisplayMetrics();
        WindowManager w = c.getSystemService(WindowManager.class);
        w.getDefaultDisplay().getRealMetrics(m);
        WindowManager.LayoutParams p = new WindowManager.LayoutParams(m.widthPixels, m.heightPixels,
                WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY,
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE | WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN
                        | WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS, PixelFormat.OPAQUE);
        p.gravity = Gravity.TOP | Gravity.START;
        if (Build.VERSION.SDK_INT >= 28) p.layoutInDisplayCutoutMode = WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES;
        try { w.addView(l, p); } catch (Exception e) { return; }
        qatlam = l;
        // qo'ng'iroq paytida yashirinadi, javob berish mumkin bo'lishi uchun
        Handler h = new Handler(Looper.getMainLooper());
        h.post(new Runnable() {
            @Override public void run() {
                if (qatlam != l) return;
                boolean qongiroq = c.getSystemService(AudioManager.class).getMode() != AudioManager.MODE_NORMAL;
                l.setVisibility(qongiroq ? View.GONE : View.VISIBLE);
                String s = MainActivity.holatMatni();
                belgi.setVisibility(s == null ? View.INVISIBLE : View.VISIBLE);
                if (s != null) belgi.setText("🎙 " + (s.isEmpty() ? "Eshityapman…" : s));
                h.postDelayed(this, 300);
            }
        });
    }

    @Override protected void onCreate(Bundle b) {
        super.onCreate(b);
        LinearLayout l = new LinearLayout(this);
        l.setOrientation(LinearLayout.VERTICAL);
        l.setGravity(Gravity.CENTER);
        l.setPadding(60, 60, 60, 60);
        l.setBackgroundColor(Color.rgb(12, 16, 32));
        TextView t = new TextView(this);
        t.setText("Yangi PIN (4–8 raqam). Bo'sh saqlasangiz qulf o'chadi.");
        t.setTextColor(Color.WHITE);
        t.setTextSize(18);
        EditText e = new EditText(this);
        e.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_VARIATION_PASSWORD);
        e.setTextColor(Color.WHITE);
        e.setGravity(Gravity.CENTER);
        e.setTextSize(30);
        Button k = new Button(this);
        k.setText("Saqlash");
        k.setOnClickListener(v -> {
            String s = e.getText().toString();
            if (!s.isEmpty() && (s.length() < 4 || s.length() > 8)) { t.setText("4–8 ta raqam yozing"); return; }
            if (!s.isEmpty() && !TugmaXizmati.yoqilgan(this)) {
                t.setText("Avval Sozlamalarda «Ovoz tugmalarini yoqish»ni bosib, AI Aziz xizmatini yoqing.");
                return;
            }
            Ovoz.sozlama(this).edit().putString("pin", s).apply();
            Toast.makeText(this, s.isEmpty() ? "PIN qulf o'chirildi" : "PIN saqlandi ✅", Toast.LENGTH_SHORT).show();
            finish();
        });
        l.addView(t);
        l.addView(e, new LinearLayout.LayoutParams(-1, -2));
        l.addView(k);
        TextView cy = new TextView(this);
        cy.setText("Yoki chizma: kamida 4 ta nuqtani birlashtiring, keyin yana bir marta takrorlang.");
        cy.setTextColor(Color.WHITE);
        cy.setTextSize(16);
        cy.setPadding(0, 40, 0, 20);
        String[] birinchi = {""};
        Chizma ch = new Chizma(this, s -> {
            if (s.length() < 4) cy.setText("Kamida 4 ta nuqta");
            else if (birinchi[0].isEmpty()) { birinchi[0] = s; cy.setText("Yana bir marta chizing"); }
            else if (!birinchi[0].equals(s)) { birinchi[0] = ""; cy.setText("Mos kelmadi, boshidan chizing"); }
            else if (!TugmaXizmati.yoqilgan(this)) cy.setText("Avval Sozlamalarda «Ovoz tugmalarini yoqish» orqali xizmatni yoqing.");
            else {
                Ovoz.sozlama(this).edit().putString("chizma", s).apply();
                Toast.makeText(this, "Chizma saqlandi ✅", Toast.LENGTH_SHORT).show();
                finish();
            }
        });
        Button ochir = new Button(this);
        ochir.setText("Chizmani o'chirish");
        ochir.setOnClickListener(v -> {
            Ovoz.sozlama(this).edit().remove("chizma").apply();
            Toast.makeText(this, "Chizma o'chirildi", Toast.LENGTH_SHORT).show();
        });
        l.addView(cy);
        l.addView(ch, new LinearLayout.LayoutParams((int) (260 * getResources().getDisplayMetrics().density),
                (int) (260 * getResources().getDisplayMetrics().density)));
        l.addView(ochir);
        ScrollView aylanma = new ScrollView(this);
        aylanma.setBackgroundColor(Color.rgb(12, 16, 32));
        aylanma.addView(l);
        setContentView(aylanma);
    }
}
