package com.example.aziz.yordamchi;

import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.provider.Settings;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.SeekBar;
import android.widget.TextView;
import android.widget.Toast;

/** Barcha sozlamalar bitta oynada. */
public class Sozlama extends Oyna {
    private Ovoz ovoz;

    @Override protected void onCreate(Bundle b) {
        super.onCreate(b);
        yasa("⚙️ Sozlamalar");
        ovoz = new Ovoz(this);
        kalitcha(ich, "🔊 Doim ovozli javob bersin", "doim_ovoz", true, null);
        kalitcha(ich, "💬 Erkin suhbat (javobdan keyin yana eshitsin)", "erkin", true, null);
        kalitcha(ich, "✨ Tabiiy ovoz (Gemini, internet bilan)", "tabiiy", true, null);
        kalitcha(ich, "👨 Erkak ovozi", "erkak_ovoz", false, null);
        kalitcha(ich, "🎙 Ismini aytganda uyg'onsin", "chaqiruv", true, () -> {
            if (Ovoz.sozlama(this).getBoolean("chaqiruv", true)) Quloq.boshla(this);
            else stopService(new Intent(this, Quloq.class));
        });
        kalitcha(ich, "🌐 Buyruqlarni Google orqali eshitsin", "onlayn", false, null);

        TextView t = new TextView(this);
        t.setTextColor(Color.WHITE);
        t.setPadding(0, dp(12), 0, 0);
        ich.addView(t);
        SeekBar tez = new SeekBar(this);
        tez.setMax(100);
        int hozir = Ovoz.sozlama(this).getInt("tezlik", 100);
        tez.setProgress(hozir - 50);
        t.setText("Telefon ovozi tezligi: " + hozir + "%");
        tez.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override public void onProgressChanged(SeekBar s, int p, boolean u) {
                t.setText("Telefon ovozi tezligi: " + (p + 50) + "%");
                Ovoz.sozlama(Sozlama.this).edit().putInt("tezlik", p + 50).apply();
            }
            @Override public void onStartTrackingTouch(SeekBar s) { }
            @Override public void onStopTrackingTouch(SeekBar s) { }
        });
        ich.addView(tez);

        tugma(ich, "▶️ Ovozni sinash", () -> ovoz.gapir("Salom! Men sizning yordamchingizman.", true, null));
        tugma(ich, "📩 Xabarlarni o'qishga ruxsat (Instagram, Telegram, SMS)", () -> startActivity(new Intent("android.settings.ACTION_NOTIFICATION_LISTENER_SETTINGS")));
        kalitcha(ich, "🔔 Xabar kelsa o'qib bersin", "xabar_ayt", false, null);
        EditText sh = maydon(ich, "Shahringiz (hozir: " + Ovoz.sozlama(this).getString("shahar", "Tashkent") + ")");
        sh.setSingleLine(true);
        tugma(ich, "Shaharni saqlash", () -> {
            String x = sh.getText().toString().trim();
            if (x.isEmpty()) return;
            Ovoz.sozlama(this).edit().putString("shahar", x).apply();
            sh.setText("");
            sh.setHint("Shahringiz (hozir: " + x + ")");
            Toast.makeText(this, "Saqlandi ✅", Toast.LENGTH_SHORT).show();
        });
        tugma(ich, "Ovoz tugmalarini yoqish", () -> startActivity(new Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)));
        tugma(ich, "🔒 Qulf, kalit so'z, ismni o'rgatish", () -> startActivity(new Intent(this, Qulf.class)));
        tugma(ich, "👤 Ma'lumotlarim va Google akkaunt", () -> startActivity(new Intent(this, Tanishuv.class)));
        EditText k = maydon(ich, kalit().isEmpty() ? "Gemini kaliti" : "Gemini kaliti saqlangan (almashtirish uchun yozing)");
        k.setSingleLine(true);
        tugma(ich, "Kalitni saqlash", () -> {
            String s = k.getText().toString().trim();
            if (s.isEmpty()) return;
            Ovoz.sozlama(this).edit().putString("kalit", s).apply();
            k.setText("");
            Toast.makeText(this, "Saqlandi ✅", Toast.LENGTH_SHORT).show();
        });
    }

    @Override protected void onPause() { super.onPause(); ovoz.toxta(); }
    @Override protected void onDestroy() { ovoz.yop(); super.onDestroy(); }
}
