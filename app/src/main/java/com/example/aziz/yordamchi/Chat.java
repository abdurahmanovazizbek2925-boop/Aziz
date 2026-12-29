package com.example.aziz.yordamchi;

import android.os.Bundle;
import android.speech.tts.TextToSpeech;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;

import org.json.JSONArray;

import java.util.List;
import java.util.Locale;

/** Yozib yoki gapirib suhbatlashish; javobni ovoz bilan o'qiydi. */
public class Chat extends Oyna {
    private final JSONArray tarix = new JSONArray();
    private EditText kirit;
    private TextToSpeech tts;
    private boolean ovozBor, ovozli = true;
    private Eshituvchi eshit;

    @Override protected void onCreate(Bundle b) {
        super.onCreate(b);
        yasa("💬 " + Quloq.ism(this) + " bilan suhbat");
        kirit = maydon(asos, "Xabar yozing…");
        LinearLayout q = new LinearLayout(this);
        asos.addView(q);
        tugma(q, "🎙 Gapirish", this::gapir);
        tugma(q, "Yuborish", () -> {
            String s = kirit.getText().toString().trim();
            if (!s.isEmpty()) { kirit.setText(""); sora(s); }
        });
        tugma(q, "🔊 / 🔇", () -> {
            ovozli = !ovozli;
            if (!ovozli && tts != null) tts.stop();
        });
        Tanishuv.Odam o = Tanishuv.odam(this);
        tts = new TextToSpeech(this, st -> {
            if (st != TextToSpeech.SUCCESS) return;
            for (String til : new String[]{"uz", "tr"})
                if (tts.setLanguage(new Locale(til)) >= TextToSpeech.LANG_AVAILABLE) { ovozBor = true; break; }
            tts.setPitch(o.bor && o.yosh <= 14 ? 1.25f : 1.05f);
        });
        pufak("Salom" + (o.bor ? ", " + o.ism : "") + "! Nima haqida gaplashamiz?", false);
        if (kalit().isEmpty()) pufak("Suhbat uchun bosh sahifada «Gemini kaliti»ni kiriting.", false);
    }

    private void gapir() {
        if (checkSelfPermission(android.Manifest.permission.RECORD_AUDIO) != android.content.pm.PackageManager.PERMISSION_GRANTED) {
            requestPermissions(new String[]{android.Manifest.permission.RECORD_AUDIO}, 1);
            return;
        }
        if (tts != null) tts.stop();
        toxta();
        Quloq.mashq = true;
        Quloq.yangilash();
        kirit.setHint("Eshityapman…");
        Eshituvchi.tayyorla(this, () -> eshit = new Eshituvchi(false, new Eshituvchi.Tinglovchi() {
            @Override public void qisman(String m) { kirit.setHint(m); }
            @Override public void daraja(float d) { }
            @Override public void natija(List<String> l) { toxta(); sora(l.get(0)); }
            @Override public void xato() { toxta(); }
        }));
    }

    private void toxta() {
        if (eshit != null) { eshit.toxta(); eshit = null; }
        kirit.setHint("Xabar yozing…");
        Quloq.mashq = false;
        Quloq.yangilash();
    }

    private void sora(String s) {
        pufak(s, true);
        if (kalit().isEmpty()) { pufak("Gemini kaliti kiritilmagan.", false); return; }
        TextView kut = pufak("…", false);
        String k = kalit(), uslub = Tanishuv.uslub(this) + " Sen samimiy suhbatdoshsan: qiziqib savol ber, qo'llab-quvvatla, "
                + "lekin odam o'rnini bosma va haqiqiy do'stlar, oila bilan ham gaplashishga undagin. Romantik suhbat qilma. 1-4 gap.";
        new Thread(() -> {
            String j = Suhbat.erkin(k, uslub, tarix, s, null);
            runOnUiThread(() -> {
                if (isDestroyed()) return;
                kut.setText(j);
                if (ovozli && ovozBor) tts.speak(j, TextToSpeech.QUEUE_FLUSH, null, "c");
                varaq.post(() -> varaq.fullScroll(android.widget.ScrollView.FOCUS_DOWN));
            });
        }).start();
    }

    @Override protected void onPause() { super.onPause(); toxta(); if (tts != null) tts.stop(); }
    @Override protected void onDestroy() { if (tts != null) tts.shutdown(); super.onDestroy(); }
}
