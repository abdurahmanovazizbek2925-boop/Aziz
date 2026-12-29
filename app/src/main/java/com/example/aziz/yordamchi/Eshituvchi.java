package com.example.aziz.yordamchi;

import android.annotation.SuppressLint;
import android.content.Context;
import android.media.AudioFormat;
import android.media.AudioRecord;
import android.media.MediaRecorder;
import android.media.audiofx.AutomaticGainControl;
import android.os.Handler;
import android.os.Looper;

import org.json.JSONArray;
import org.json.JSONObject;
import org.vosk.Model;
import org.vosk.Recognizer;
import org.vosk.android.StorageService;

import java.util.ArrayList;
import java.util.List;

/** Internetsiz eshitish. Uzoqdan kelgan past ovoz dasturda kuchaytiriladi. */
final class Eshituvchi {
    interface Tinglovchi {
        void qisman(String matn);
        void natija(List<String> taxminlar);
        void daraja(float d);
        void xato();
    }

    private static Model model;
    private static boolean ochilyapti;
    private static final List<Runnable> kutayotgan = new ArrayList<>();
    private static final Handler h = new Handler(Looper.getMainLooper());

    /** modelni bir marta yuklaydi, tayyor bo'lgach ishni qiladi (asosiy oqimda) */
    static void tayyorla(Context c, Runnable tayyor) {
        if (model != null) { tayyor.run(); return; }
        kutayotgan.add(tayyor);
        if (ochilyapti) return;
        ochilyapti = true;
        StorageService.unpack(c.getApplicationContext(), "model-uz", "model",
                m -> {
                    model = m;
                    ochilyapti = false;
                    for (Runnable r : kutayotgan) r.run();
                    kutayotgan.clear();
                },
                e -> { ochilyapti = false; kutayotgan.clear(); });
    }

    static boolean tayyormi() { return model != null; }

    private volatile boolean ishla = true;

    /** doimiy: to'xtatilguncha eshitadi (ism kutish); aks holda bitta gap */
    Eshituvchi(boolean doimiy, Tinglovchi t) {
        new Thread(() -> yur(doimiy, t)).start();
    }

    void toxta() { ishla = false; }

    private void yubor(Runnable r) { h.post(() -> { if (ishla) r.run(); }); }

    @SuppressLint("MissingPermission")
    private void yur(boolean doimiy, Tinglovchi t) {
        AudioRecord mik = null;
        Recognizer tanish = null;
        AutomaticGainControl agc = null;
        try {
            int min = AudioRecord.getMinBufferSize(16000, AudioFormat.CHANNEL_IN_MONO, AudioFormat.ENCODING_PCM_16BIT);
            mik = new AudioRecord(MediaRecorder.AudioSource.VOICE_RECOGNITION, 16000,
                    AudioFormat.CHANNEL_IN_MONO, AudioFormat.ENCODING_PCM_16BIT, Math.max(min, 16000));
            if (mik.getState() != AudioRecord.STATE_INITIALIZED) throw new IllegalStateException();
            if (AutomaticGainControl.isAvailable()) {
                agc = AutomaticGainControl.create(mik.getAudioSessionId());
                if (agc != null) agc.setEnabled(true);
            }
            tanish = new Recognizer(model, 16000f);
            if (!doimiy) tanish.setMaxAlternatives(6);
            mik.startRecording();
            short[] b = new short[1600];
            float kuchaytir = 3f;
            long boshi = System.currentTimeMillis(), oxirgiSoz = boshi;
            boolean gapirdi = false;
            String oldingi = "";
            while (ishla) {
                int n = mik.read(b, 0, b.length);
                if (n <= 0) throw new IllegalStateException();
                double kv = 0;
                for (int i = 0; i < n; i++) kv += (double) b[i] * b[i];
                float rms = (float) Math.sqrt(kv / n);
                // past ovozni kuchaytiramiz, balandni kesib yubormaymiz
                float kerak = Math.max(1f, Math.min(14f, 4500f / Math.max(rms, 1f)));
                kuchaytir += (kerak - kuchaytir) * (kerak < kuchaytir ? 0.6f : 0.08f);
                for (int i = 0; i < n; i++)
                    b[i] = (short) Math.max(-32768, Math.min(32767, (int) (b[i] * kuchaytir)));
                float d = Math.min(1f, rms * kuchaytir / 8000f);
                yubor(() -> t.daraja(d));
                long hozir = System.currentTimeMillis();
                if (tanish.acceptWaveForm(b, n)) {
                    List<String> l = matnlar(tanish.getResult());
                    if (!l.isEmpty()) {
                        yubor(() -> t.natija(l));
                        if (!doimiy) break;
                    }
                } else {
                    String q = new JSONObject(tanish.getPartialResult()).optString("partial");
                    if (!q.isEmpty()) {
                        gapirdi = true;
                        if (!q.equals(oldingi)) { oldingi = q; oxirgiSoz = hozir; }
                        yubor(() -> t.qisman(q));
                    }
                }
                if (!doimiy && (!gapirdi && hozir - boshi > 10000 || gapirdi && hozir - oxirgiSoz > 1400 || hozir - boshi > 18000)) {
                    List<String> l = matnlar(tanish.getFinalResult());
                    yubor(l.isEmpty() ? t::xato : () -> t.natija(l));
                    break;
                }
            }
        } catch (Exception e) {
            yubor(t::xato);
        } finally {
            if (agc != null) agc.release();
            if (mik != null) mik.release();
            if (tanish != null) tanish.close();
        }
    }

    private static List<String> matnlar(String json) throws Exception {
        List<String> l = new ArrayList<>();
        JSONObject j = new JSONObject(json);
        JSONArray a = j.optJSONArray("alternatives");
        if (a == null) {
            String s = j.optString("text").trim();
            if (!s.isEmpty()) l.add(s);
        } else for (int i = 0; i < a.length(); i++) {
            String s = a.getJSONObject(i).optString("text").trim();
            if (!s.isEmpty() && !l.contains(s)) l.add(s);
        }
        return l;
    }
}
