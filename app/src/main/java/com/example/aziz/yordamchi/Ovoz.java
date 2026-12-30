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
        new Thread(() -> Mms.tayyorla(c)).start();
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
        // yangi ovoz faqat chatda (va videoda): qolgani telefon ovozida darhol o'qiladi
        if (!s.getBoolean("tabiiy", true) || !tabiiy && tayyor) { telefon(matn); return; }
        java.util.concurrent.BlockingQueue<Object> q = new java.util.concurrent.LinkedBlockingQueue<>();
        new Thread(() -> {
            int i = 0;
            for (String gap : matn.split("(?<=[.!?\\n])")) {
                if (n != navbat) return;
                if (gap.trim().isEmpty()) continue;
                File f = Mms.yarat(c, gap, "javob" + n + "_" + i++ + ".wav");
                if (f != null) q.add(f);
                else if (Mms.xato != null) break;
            }
            q.add("tamom");
        }).start();
        navbatdagi(q, n, matn, false);
    }

    private void navbatdagi(java.util.concurrent.BlockingQueue<Object> q, int n, String matn, boolean aytildi) {
        if (n != navbat) return;
        Object x = q.poll();
        if (x == null) { h.postDelayed(() -> navbatdagi(q, n, matn, aytildi), 100); return; }
        if (!(x instanceof File)) {
            if (aytildi) { bitdi(); return; }
            if (Mms.xato != null) android.widget.Toast.makeText(c, "Yangi ovoz ishlamadi: " + Mms.xato, android.widget.Toast.LENGTH_LONG).show();
            telefon(matn);
            return;
        }
        File f = (File) x;
        try {
            if (pleyer != null) pleyer.release();
            pleyer = new MediaPlayer();
            pleyer.setDataSource(f.getAbsolutePath());
            pleyer.setOnCompletionListener(m -> { f.delete(); navbatdagi(q, n, matn, true); });
            pleyer.prepare();
            pleyer.start();
        } catch (Exception e) { telefon(matn); }
    }

    private void telefon(String matn) {
        if (tayyor) {
            tts.setSpeechRate(sozlama(c).getInt("tezlik", 100) / 100f);
            tts.setPitch(1f);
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
        if (tur < 2) {
            File f = Mms.yarat(c, matn, "video_ovoz.wav");
            if (f != null) return f;
        }
        if (!tayyor) return null;
        tts.setPitch(1f);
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
