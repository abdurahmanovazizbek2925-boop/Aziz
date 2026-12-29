package com.example.aziz.yordamchi;

import android.app.Activity;
import android.app.KeyguardManager;
import android.app.admin.DevicePolicyManager;
import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.provider.Settings;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

/** Qulf bo'limi: telefon qulfi holati, kalit so'z va yordamchi ismini o'rgatish. */
public class Qulf extends Activity {
    static String kalit(Context c) { return c.getSharedPreferences("sozlama", MODE_PRIVATE).getString("kalit_soz", ""); }
    static boolean yoqilgan(Context c) { return !kalit(c).isEmpty(); }

    private TextView holat, mashqYozuvi;
    private Eshituvchi eshit;
    private final Set<String> yangi = new HashSet<>();
    private int marta;

    private int dp(int v) { return (int) (v * getResources().getDisplayMetrics().density); }

    private TextView yozuv(LinearLayout l, String s, int olcham, int rang) {
        TextView t = new TextView(this);
        t.setText(s);
        t.setTextSize(olcham);
        t.setTextColor(rang);
        t.setPadding(0, dp(12), 0, 0);
        l.addView(t);
        return t;
    }

    private void tugma(LinearLayout l, String s, Runnable r) {
        Button b = new Button(this);
        b.setText(s);
        b.setAllCaps(false);
        b.setOnClickListener(v -> r.run());
        l.addView(b);
    }

    @Override protected void onCreate(Bundle b) {
        super.onCreate(b);
        LinearLayout l = new LinearLayout(this);
        l.setOrientation(LinearLayout.VERTICAL);
        l.setPadding(dp(20), dp(36), dp(20), dp(24));
        ScrollView s = new ScrollView(this);
        s.setBackgroundColor(0xFF0B0F2E);
        s.addView(l);

        yozuv(l, "🔒 Telefon qulfi", 22, Color.WHITE);
        holat = yozuv(l, "", 15, Color.WHITE);
        tugma(l, "Qulf yoki PIN kod qo'yish", () -> {
            try { startActivity(new Intent(DevicePolicyManager.ACTION_SET_NEW_PASSWORD)); }
            catch (Exception e) { startActivity(new Intent(Settings.ACTION_SECURITY_SETTINGS)); }
        });

        yozuv(l, "🗝 Kalit so'z", 22, Color.WHITE);
        yozuv(l, "«Telefonni och» desangiz, tasdiq so'raydi, keyin shu so'zni aytasiz. "
                + "Ikki-uch so'zli ibora yozgan yaxshi. Boshqalar eshitmasin.", 14, 0xFFB8C0E8);
        EditText kirit = new EditText(this);
        kirit.setText(kalit(this));
        kirit.setTextColor(Color.WHITE);
        kirit.setHintTextColor(0xFF8A90B5);
        kirit.setHint("masalan: oltin baliq");
        kirit.setSingleLine(true);
        l.addView(kirit);
        tugma(l, "Saqlash", () -> {
            String k = kirit.getText().toString().trim();
            if (!k.isEmpty() && Matn.toza(k).replace(" ", "").length() < 4) {
                Toast.makeText(this, "Kamida 4 ta harf yozing", Toast.LENGTH_SHORT).show();
                return;
            }
            getSharedPreferences("sozlama", MODE_PRIVATE).edit().putString("kalit_soz", k).apply();
            Quloq.yangilash();
            Toast.makeText(this, k.isEmpty() ? "Ovoz bilan ochish o'chirildi" : "Saqlandi ✅", Toast.LENGTH_SHORT).show();
        });
        yozuv(l, "Kalit so'z saqlansa, ekran o'chiq paytda ham ismingizni eshitadi (batareya ko'proq sarflanadi).", 13, 0xFF8A90B5);

        yozuv(l, "🎙 Ismni o'rgatish", 22, Color.WHITE);
        yozuv(l, "Tugmani bosing va «" + Quloq.ism(this) + "» deb 3 marta, odatdagi ovozda ayting.", 14, 0xFFB8C0E8);
        mashqYozuvi = yozuv(l, "", 16, 0xFF7FE0C0);
        tugma(l, "O'rgatishni boshlash", this::mashqBoshla);
        tugma(l, "Tayyor", this::finish);
        setContentView(s);
    }

    private void mashqBoshla() {
        if (checkSelfPermission(android.Manifest.permission.RECORD_AUDIO) != android.content.pm.PackageManager.PERMISSION_GRANTED) {
            requestPermissions(new String[]{android.Manifest.permission.RECORD_AUDIO}, 1);
            return;
        }
        toxta();
        Quloq.mashq = true;
        Quloq.yangilash();
        yangi.clear();
        marta = 0;
        mashqYozuvi.setText("Tayyorlanyapman…");
        Eshituvchi.tayyorla(this, () -> { if (!isFinishing()) bitta(); });
    }

    private void bitta() {
        mashqYozuvi.setText((marta + 1) + "-marta: ismni ayting…");
        eshit = new Eshituvchi(false, new Eshituvchi.Tinglovchi() {
            @Override public void qisman(String m) { }
            @Override public void daraja(float d) { }
            @Override public void natija(List<String> t) {
                for (int i = 0; i < t.size() && i < 3; i++) {
                    String x = Matn.toza(t.get(i));
                    if (x.length() >= 3 && x.split(" ").length <= 2) yangi.add(x);
                }
                if (++marta < 3) mashqYozuvi.postDelayed(Qulf.this::davom, 700);
                else tugat();
            }
            @Override public void xato() {
                mashqYozuvi.setText("Eshitilmadi. Qayta boshlang.");
                toxta();
            }
        });
    }

    private void davom() { if (Quloq.mashq && !isFinishing()) bitta(); }

    private void tugat() {
        getSharedPreferences("sozlama", MODE_PRIVATE).edit().putStringSet("laqab", new HashSet<>(yangi)).apply();
        mashqYozuvi.setText(yangi.isEmpty() ? "Tushunmadim. Qayta urinib ko'ring." : "O'rgandim ✅ Shunday eshitdim: " + String.join(", ", yangi));
        toxta();
    }

    private void toxta() {
        if (eshit != null) { eshit.toxta(); eshit = null; }
        Quloq.mashq = false;
        Quloq.yangilash();
    }

    @Override protected void onResume() {
        super.onResume();
        boolean bor = getSystemService(KeyguardManager.class).isDeviceSecure();
        holat.setText(bor ? "✅ Qulf / PIN kod qo'yilgan. Kalit so'z to'g'ri bo'lsa PIN oynasi chiqadi."
                : "⚠️ Qulf yoki PIN kod yo'q. Kalit so'z bilan ekran to'liq ochiladi.");
    }

    @Override protected void onPause() {
        super.onPause();
        toxta();
    }
}
