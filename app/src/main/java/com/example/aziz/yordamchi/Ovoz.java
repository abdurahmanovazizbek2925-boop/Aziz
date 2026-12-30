package com.example.aziz.yordamchi;

import android.content.Context;
import android.content.SharedPreferences;
import android.media.MediaPlayer;
import android.os.Handler;
import android.os.Looper;
import android.speech.tts.TextToSpeech;
import android.speech.tts.UtteranceProgressListener;
import android.util.Base64;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.Locale;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

/** Ovozli javob: Gemini'ning tabiiy o'zbek ovozi, bo'lmasa telefon ovozi. */
final class Ovoz {
    private final Context c;
    private final Handler h = new Handler(Looper.getMainLooper());
    private TextToSpeech tts;
    private boolean tayyor;
    private MediaPlayer pleyer;
    private Runnable keyin;
    private int navbat;
    boolean gapiryapti;

    static SharedPreferences sozlama(Context c) { return c.getSharedPreferences("sozlama", Context.MODE_PRIVATE); }

    Ovoz(Context context) {
        c = context.getApplicationContext();
        tts = new TextToSpeech(c, st -> {
            if (st != TextToSpeech.SUCCESS || tts == null) return;
            for (String til : new String[]{"uz", "tr"})
                if (tts.setLanguage(new Locale(til)) >= TextToSpeech.LANG_AVAILABLE) { tayyor = true; break; }
        });
        tts.setOnUtteranceProgressListener(new UtteranceProgressListener() {
            @Override public void onStart(String id) { }
            @Override public void onDone(String id) { h.post(() -> tugadi(id)); }
            @Override public void onError(String id) { h.post(() -> tugadi(id)); }
        });
    }

    private void tugadi(String id) { if (id.equals("o" + navbat)) bitdi(); }

    private void bitdi() {
        gapiryapti = false;
        Runnable r = keyin;
        keyin = null;
        if (r != null) r.run();
    }

    /** tabiiy: suhbat javoblari uchun (sekinroq, lekin yaxshi ovoz) */
    void gapir(String matn, boolean tabiiy, Runnable oxiri) {
        toxta();
        keyin = oxiri;
        gapiryapti = true;
        final int n = navbat;
        SharedPreferences s = sozlama(c);
        boolean gemini = s.getBoolean("tabiiy", true) && !s.getString("kalit", "").isEmpty() && (tabiiy || !tayyor);
        if (!gemini) { telefon(matn); return; }
        new Thread(() -> {
            File f = geminiOvoz(c, matn, "javob.wav", sozlama(c).getBoolean("erkak_ovoz", false));
            h.post(() -> {
                if (n != navbat) return;
                if (f == null) { telefon(matn); return; }
                try {
                    pleyer = new MediaPlayer();
                    pleyer.setDataSource(f.getAbsolutePath());
                    pleyer.setOnCompletionListener(m -> bitdi());
                    pleyer.prepare();
                    pleyer.start();
                } catch (Exception e) { telefon(matn); }
            });
        }).start();
    }

    private void telefon(String matn) {
        if (tayyor) {
            tts.setSpeechRate(sozlama(c).getInt("tezlik", 100) / 100f);
            tts.setPitch(sozlama(c).getBoolean("erkak_ovoz", false) ? 0.8f : 1.1f);
            tts.speak(matn, TextToSpeech.QUEUE_FLUSH, null, "o" + navbat);
        } else {
            final int n = navbat;
            h.postDelayed(() -> { if (n == navbat) bitdi(); }, Math.min(4000, 600 + matn.length() * 40L));
        }
    }

    void toxta() {
        navbat++;
        gapiryapti = false;
        keyin = null;
        if (tts != null) tts.stop();
        if (pleyer != null) { pleyer.release(); pleyer = null; }
    }

    void yop() {
        toxta();
        if (tts != null) { tts.shutdown(); tts = null; }
    }

    /** video uchun: matnni ovoz fayliga aylantiradi (fon oqimida chaqiriladi), bo'lmasa null */
    File faylga(String matn, int tur) {   // 0: ayol, 1: erkak, 2: telefon ovozi
        SharedPreferences s = sozlama(c);
        if (tur < 2 && !s.getString("kalit", "").isEmpty()) {
            File f = geminiOvoz(c, matn, "video_ovoz.wav", tur == 1);
            if (f != null) return f;
        }
        if (!tayyor) return null;
        tts.setPitch(tur == 1 ? 0.75f : 1.1f);
        File f = new File(c.getCacheDir(), "video_ovoz_tel.wav");
        f.delete();
        CountDownLatch kut = new CountDownLatch(1);
        boolean[] ok = {false};
        tts.setOnUtteranceProgressListener(new UtteranceProgressListener() {
            @Override public void onStart(String id) { }
            @Override public void onDone(String id) { ok[0] = true; kut.countDown(); }
            @Override public void onError(String id) { kut.countDown(); }
        });
        tts.synthesizeToFile(matn, null, f, "fayl");
        try { kut.await(60, TimeUnit.SECONDS); } catch (InterruptedException ignored) { }
        return ok[0] && f.length() > 1000 ? f : null;
    }

    private static long ovozTanaffus;

    private static File geminiOvoz(Context c, String matn, String nom, boolean erkak) {
        SharedPreferences s = sozlama(c);
        if (System.currentTimeMillis() < ovozTanaffus) return null;   // limit tugagan: telefon ovozi
        try {
            JSONObject tana = new JSONObject()
                    .put("model", "gemini-3.8-flash-lite-tts")
                    .put("input", matn)
                    .put("response_format", new JSONObject().put("type", "audio"))
                    .put("generation_config", new JSONObject().put("speech_config", new JSONArray()
                            .put(new JSONObject().put("voice", erkak ? "Puck" : "Kore"))));
            HttpURLConnection u = (HttpURLConnection) new URL("https://generativelanguage.googleapis.com/v1beta/interactions").openConnection();
            u.setRequestMethod("POST");
            u.setConnectTimeout(4000);
            u.setReadTimeout(30000);
            u.setDoOutput(true);
            u.setRequestProperty("Content-Type", "application/json");
            u.setRequestProperty("x-goog-api-key", s.getString("kalit", ""));
            u.getOutputStream().write(tana.toString().getBytes("UTF-8"));
            if (u.getResponseCode() == 429) ovozTanaffus = System.currentTimeMillis() + 3600_000;
            if (u.getResponseCode() != 200) return null;
            ByteArrayOutputStream o = new ByteArrayOutputStream();
            InputStream in = u.getInputStream();
            byte[] b = new byte[8192];
            for (int n; (n = in.read(b)) > 0; ) o.write(b, 0, n);
            String data = izla(new JSONObject(o.toString("UTF-8")));
            if (data == null) return null;
            byte[] ovoz = Base64.decode(data, Base64.DEFAULT);
            if (ovoz.length < 1000 || ovoz[0] != 'R' || ovoz[1] != 'I') return null;   // faqat WAV
            File f = new File(c.getCacheDir(), nom);
            try (FileOutputStream w = new FileOutputStream(f)) { w.write(ovoz); }
            return f;
        } catch (Exception e) {
            return null;
        }
    }

    /** javob ichidan eng uzun "data" maydonini topadi */
    private static String izla(Object x) throws Exception {
        String eng = null;
        if (x instanceof JSONObject) {
            JSONObject j = (JSONObject) x;
            for (java.util.Iterator<String> it = j.keys(); it.hasNext(); ) {
                String k = it.next();
                Object v = j.get(k);
                String t = k.equals("data") && v instanceof String ? (String) v : izla(v);
                if (t != null && (eng == null || t.length() > eng.length())) eng = t;
            }
        } else if (x instanceof JSONArray) {
            JSONArray a = (JSONArray) x;
            for (int i = 0; i < a.length(); i++) {
                String t = izla(a.get(i));
                if (t != null && (eng == null || t.length() > eng.length())) eng = t;
            }
        }
        return eng;
    }
}
