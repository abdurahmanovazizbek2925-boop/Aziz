package com.example.aziz.yordamchi;

import android.os.Bundle;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;

import org.json.JSONArray;

import java.util.List;

/** Yozib yoki gapirib suhbatlashish; "Jonli suhbat"da qo'l tegizmasdan gaplashadi. */
public class Chat extends Oyna {
    private final JSONArray tarix = new JSONArray();
    private EditText kirit;
    private Ovoz ovoz;
    private Eshituvchi eshit;
    private boolean jonli, ochiq;
    private int tinglash;

    @Override protected void onCreate(Bundle b) {
        super.onCreate(b);
        yasa("💬 " + Quloq.ism(this) + " bilan suhbat");
        ovoz = new Ovoz(this);
        kalitcha(asos, "🎧 Jonli suhbat (gapirib turing)", "jonli", false, () -> {
            jonli = Ovoz.sozlama(this).getBoolean("jonli", false);
            if (jonli) gapir(); else { ovoz.toxta(); toxta(); }
        });
        jonli = Ovoz.sozlama(this).getBoolean("jonli", false);
        kirit = maydon(asos, "Xabar yozing…");
        LinearLayout q = new LinearLayout(this);
        asos.addView(q);
        tugma(q, "🎙 Gapirish", this::gapir);
        tugma(q, "➤ Yuborish", () -> {
            String s = kirit.getText().toString().trim();
            if (!s.isEmpty()) { kirit.setText(""); ovoz.toxta(); toxta(); sora(s); }
        });
        Tanishuv.Odam o = Tanishuv.odam(this);
        pufak("Salom" + (o.bor ? ", " + o.ism : "") + "! Nima haqida gaplashamiz?", false);
        if (kalit().isEmpty()) pufak("Suhbat uchun sozlamalarda Gemini kalitini kiriting.", false);
    }

    private void gapir() {
        if (checkSelfPermission(android.Manifest.permission.RECORD_AUDIO) != android.content.pm.PackageManager.PERMISSION_GRANTED) {
            requestPermissions(new String[]{android.Manifest.permission.RECORD_AUDIO}, 1);
            return;
        }
        ovoz.toxta();
        toxta();
        Quloq.mashq = true;
        Quloq.yangilash();
        kirit.setHint("Eshityapman…");
        final int n = ++tinglash;
        Eshituvchi.tayyorla(this, () -> {
            if (n != tinglash || isDestroyed()) return;
            eshit = new Eshituvchi(false, new Eshituvchi.Tinglovchi() {
                @Override public void qisman(String m) { kirit.setHint(m); }
                @Override public void daraja(float d) { }
                @Override public void natija(List<String> l) { toxta(); sora(l.get(0)); }
                @Override public void xato() { toxta(); }
            });
        });
    }

    private void toxta() {
        tinglash++;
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
                pastga();
                if (ochiq && (jonli || Ovoz.sozlama(this).getBoolean("doim_ovoz", true)))
                    ovoz.gapir(j, true, () -> { if (jonli && ochiq) gapir(); });
            });
        }).start();
    }

    @Override protected void onResume() { super.onResume(); ochiq = true; }
    @Override protected void onPause() { super.onPause(); ochiq = false; ovoz.toxta(); toxta(); }
    @Override protected void onDestroy() { ovoz.yop(); super.onDestroy(); }
}
