package com.example.aziz.yordamchi;

import android.accounts.AccountManager;
import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.os.Bundle;
import android.text.InputType;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

/** Birinchi kirishdagi savollar. Javoblar faqat shu telefonda saqlanadi. */
public class Tanishuv extends Activity {
    static class Odam {
        boolean bor, qiz;
        String ism, familya, google;
        int yosh;
    }

    static Odam odam(Context c) {
        SharedPreferences s = c.getSharedPreferences("odam", MODE_PRIVATE);
        Odam o = new Odam();
        o.ism = s.getString("ism", "");
        o.familya = s.getString("familya", "");
        o.google = s.getString("google", "");
        o.yosh = s.getInt("yosh", 0);
        o.qiz = s.getBoolean("qiz", false);
        o.bor = !o.ism.isEmpty() && o.yosh > 0;
        return o;
    }

    /** suhbat uslubi: faqat yosh toifasi va jins yuboriladi, ism yuborilmaydi */
    static String uslub(Context c) {
        Odam o = odam(c);
        String u = "Sening isming " + Quloq.ism(c) + ". ";
        if (!o.bor) return u;
        u += o.qiz ? "Suhbatdoshing qiz bola yoki ayol. " : "Suhbatdoshing o'g'il bola yoki erkak. ";
        if (o.yosh <= 14) return u + "U bola: juda sodda, mehribon, qiziqarli gapir, bolalarga mos bo'lmagan mavzulardan saqlan.";
        if (o.yosh <= 18) return u + "U o'smir: do'stona, yoshlarcha, erkin gapir ('zo'r', 'gap yo'q'), lekin so'kinma va haqorat qilma.";
        return u + "U katta yoshli: 'siz'lab, aniq va hurmat bilan gapir.";
    }

    private EditText ism, familya, yosh, yordamchi, gemini;
    private RadioGroup jins;
    private Button google;
    private String hisob = "";

    private int dp(int v) { return (int) (v * getResources().getDisplayMetrics().density); }

    private TextView yozuv(LinearLayout l, String s, int olcham) {
        TextView t = new TextView(this);
        t.setText(s);
        t.setTextSize(olcham);
        t.setTextColor(Color.WHITE);
        t.setPadding(0, dp(14), 0, 0);
        l.addView(t);
        return t;
    }

    private EditText maydon(LinearLayout l, String nom, String qiymat, int tur) {
        yozuv(l, nom, 15);
        EditText e = new EditText(this);
        e.setText(qiymat);
        e.setTextColor(Color.WHITE);
        e.setSingleLine(true);
        e.setInputType(tur);
        l.addView(e);
        return e;
    }

    @Override protected void onCreate(Bundle b) {
        super.onCreate(b);
        Odam o = odam(this);
        hisob = o.google;
        ScrollView s = new ScrollView(this);
        s.setBackgroundColor(Color.rgb(8, 10, 26));
        LinearLayout l = new LinearLayout(this);
        l.setOrientation(LinearLayout.VERTICAL);
        l.setPadding(dp(20), dp(40), dp(20), dp(24));
        s.addView(l);
        yozuv(l, "Keling, tanishamiz 👋", 24);
        int matn = InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_CAP_WORDS;
        ism = maydon(l, "Ismingiz", o.ism, matn);
        familya = maydon(l, "Familyangiz", o.familya, matn);
        yosh = maydon(l, "Yoshingiz", o.yosh > 0 ? String.valueOf(o.yosh) : "", InputType.TYPE_CLASS_NUMBER);
        yozuv(l, "Jinsingiz", 15);
        jins = new RadioGroup(this);
        jins.setOrientation(RadioGroup.HORIZONTAL);
        for (String n : new String[]{"O'g'il", "Qiz"}) {
            RadioButton r = new RadioButton(this);
            r.setText(n);
            r.setTextColor(Color.WHITE);
            r.setId(n.equals("Qiz") ? 2 : 1);
            jins.addView(r);
        }
        if (o.bor) jins.check(o.qiz ? 2 : 1);
        l.addView(jins);
        yozuv(l, "Google akkaunt (majburiy)", 15);
        google = new Button(this);
        google.setAllCaps(false);
        google.setText(hisob.isEmpty() ? "Akkaunt tanlash" : hisob);
        google.setOnClickListener(v -> {
            try {
                startActivityForResult(AccountManager.newChooseAccountIntent(null, null,
                        new String[]{"com.google"}, null, null, null, null), 5);
            } catch (Exception e) {
                Toast.makeText(this, "Akkaunt tanlab bo'lmadi", Toast.LENGTH_SHORT).show();
            }
        });
        l.addView(google);
        yozuv(l, "Gemini kaliti (majburiy) — shu Google akkauntingizdan oling. Limit sizniki bo'ladi.", 15);
        Button ol = new Button(this);
        ol.setAllCaps(false);
        ol.setText("Kalit olish (Google AI Studio)");
        ol.setOnClickListener(v -> startActivity(new Intent(Intent.ACTION_VIEW,
                android.net.Uri.parse("https://aistudio.google.com/apikey"))));
        l.addView(ol);
        gemini = maydon(l, Ovoz.sozlama(this).getString("kalit", "").isEmpty() ? "Kalitni shu yerga qo'ying"
                : "Kalit saqlangan (almashtirish uchun yozing)", "", InputType.TYPE_CLASS_TEXT);
        yordamchi = maydon(l, "Yordamchining ismi (masalan: Jarvis yoki Alisa)", Quloq.ism(this), matn);
        Button saqla = new Button(this);
        saqla.setText("Saqlash");
        saqla.setOnClickListener(v -> saqlash());
        l.addView(saqla);
        setContentView(s);
    }

    @Override protected void onActivityResult(int kod, int natija, Intent d) {
        if (kod == 5 && natija == RESULT_OK && d != null) {
            hisob = d.getStringExtra(AccountManager.KEY_ACCOUNT_NAME);
            google.setText(hisob);
        }
    }

    @SuppressWarnings("deprecation")
    @Override public void onBackPressed() {
        if (odam(this).google.isEmpty() || Ovoz.sozlama(this).getString("kalit", "").isEmpty()) moveTaskToBack(true);
        else super.onBackPressed();
    }

    private void saqlash() {
        String i = ism.getText().toString().trim(), y = yordamchi.getText().toString().trim();
        int n = 0;
        try { n = Integer.parseInt(yosh.getText().toString().trim()); } catch (Exception ignored) { }
        if (i.isEmpty() || n < 1 || n > 120 || jins.getCheckedRadioButtonId() == -1 || y.length() < 3) {
            Toast.makeText(this, "Ism, yosh, jins va yordamchi ismini (kamida 3 harf) to'ldiring", Toast.LENGTH_LONG).show();
            return;
        }
        String k = gemini.getText().toString().trim();
        if (k.isEmpty()) k = Ovoz.sozlama(this).getString("kalit", "");
        if (hisob.isEmpty() || k.length() < 20) {
            Toast.makeText(this, "Google akkaunt va Gemini kaliti majburiy", Toast.LENGTH_LONG).show();
            return;
        }
        Ovoz.sozlama(this).edit().putString("kalit", k).apply();
        getSharedPreferences("odam", MODE_PRIVATE).edit()
                .putString("ism", i).putString("familya", familya.getText().toString().trim())
                .putString("google", hisob).putInt("yosh", n)
                .putBoolean("qiz", jins.getCheckedRadioButtonId() == 2)
                .putString("yordamchi", y).apply();
        Quloq.boshla(this);
        Toast.makeText(this, "Saqlandi! Endi ilovani yopib, «" + y + "» deb chaqiring.", Toast.LENGTH_LONG).show();
        finish();
    }
}
