package com.example.aziz.yordamchi;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.Service;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.pm.PackageManager;
import android.content.pm.ServiceInfo;
import android.os.Build;
import android.os.Handler;
import android.os.IBinder;
import android.os.Looper;
import android.os.PowerManager;
import android.os.Vibrator;

import org.json.JSONObject;
import org.vosk.Model;
import org.vosk.Recognizer;
import org.vosk.android.RecognitionListener;
import org.vosk.android.SpeechService;
import org.vosk.android.StorageService;

/** Ilova yopiq turganda ismini eshitadi (oflayn, ovoz hech qayerga yuborilmaydi). */
public class Quloq extends Service implements RecognitionListener {
    private static Quloq bor;
    private static boolean band;

    private final Handler h = new Handler(Looper.getMainLooper());
    private Model model;
    private SpeechService eshit;
    private BroadcastReceiver ekran;
    private long oxirgi;

    static String ism(Context c) { return c.getSharedPreferences("odam", MODE_PRIVATE).getString("yordamchi", "Jarvis"); }

    static void boshla(Context c) {
        if (c.checkSelfPermission(android.Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED) return;
        try {
            Intent i = new Intent(c, Quloq.class);
            if (Build.VERSION.SDK_INT >= 26) c.startForegroundService(i);
            else c.startService(i);
        } catch (Exception ignored) { }
    }

    /** true: mikrofon yordamchi oynasiga kerak */
    static void band(boolean b) {
        band = b;
        Quloq q = bor;
        if (q == null) return;
        q.h.removeCallbacksAndMessages(null);
        if (b) q.yangila(); else q.h.postDelayed(q::yangila, 700);
    }

    @Override public void onCreate() {
        super.onCreate();
        bor = this;
        ekran = new BroadcastReceiver() {
            @Override public void onReceive(Context c, Intent i) { h.post(() -> yangila()); }
        };
        IntentFilter f = new IntentFilter(Intent.ACTION_SCREEN_ON);
        f.addAction(Intent.ACTION_SCREEN_OFF);
        registerReceiver(ekran, f);
    }

    @Override public int onStartCommand(Intent i, int flags, int id) {
        NotificationManager nm = getSystemService(NotificationManager.class);
        Notification.Builder b;
        if (Build.VERSION.SDK_INT >= 26) {
            nm.createNotificationChannel(new NotificationChannel("quloq", "Yordamchi", NotificationManager.IMPORTANCE_LOW));
            b = new Notification.Builder(this, "quloq");
        } else b = new Notification.Builder(this);
        Notification n = b.setSmallIcon(android.R.drawable.ic_btn_speak_now)
                .setContentTitle(ism(this) + " eshitib turibdi")
                .setContentText("Ismimni ayting. Ovoz pasaytirish 3 marta: o'chadi")
                .setContentIntent(PendingIntent.getActivity(this, 0, new Intent(this, MainActivity.class), PendingIntent.FLAG_IMMUTABLE))
                .build();
        try {
            if (Build.VERSION.SDK_INT >= 30) startForeground(7, n, ServiceInfo.FOREGROUND_SERVICE_TYPE_MICROPHONE);
            else startForeground(7, n);
        } catch (Exception e) {
            stopSelf();
            return START_NOT_STICKY;
        }
        if (model == null)
            StorageService.unpack(this, "model-uz", "model",
                    m -> { model = m; yangila(); },
                    e -> android.widget.Toast.makeText(this, "Ism eshitish ishga tushmadi", android.widget.Toast.LENGTH_LONG).show());
        else yangila();
        return START_STICKY;
    }

    private void yangila() {
        if (bor != this) return;
        PowerManager p = getSystemService(PowerManager.class);
        boolean kerak = model != null && !band && p.isInteractive();
        try {
            if (kerak && eshit == null) {
                eshit = new SpeechService(new Recognizer(model, 16000f), 16000f);
                eshit.startListening(this);
            } else if (!kerak && eshit != null) {
                eshit.stop();
                eshit.shutdown();
                eshit = null;
            }
        } catch (Exception e) {
            eshit = null;
            h.postDelayed(this::yangila, 3000);   // mikrofon band bo'lishi mumkin
        }
    }

    private void tekshir(String json, String kalit) {
        String matn;
        try { matn = new JSONObject(json).optString(kalit); } catch (Exception e) { return; }
        String nom = Matn.toza(ism(this)).replace(" ", "");
        if (nom.isEmpty() || matn.isEmpty() || System.currentTimeMillis() - oxirgi < 3000) return;
        String[] s = Matn.toza(matn).split(" ");
        double chegara = nom.length() <= 4 ? 0.74 : 0.66;
        for (int i = 0; i < s.length; i++) {
            double ball = Matn.nisbat(nom, s[i]);
            if (i + 1 < s.length) ball = Math.max(ball, Matn.nisbat(nom, s[i] + s[i + 1]));
            if (ball >= chegara) { chaqirildi(); return; }
        }
    }

    private void chaqirildi() {
        oxirgi = System.currentTimeMillis();
        band = true;
        yangila();
        Vibrator v = (Vibrator) getSystemService(VIBRATOR_SERVICE);
        if (v != null) v.vibrate(60);
        Intent i = new Intent().putExtra("tingla", true);
        if (TugmaXizmati.xizmat != null) TugmaXizmati.xizmat.panel(i);
        else android.widget.Toast.makeText(this, "Avval ilovada «Ovoz tugmalarini yoqish»ni bosing", android.widget.Toast.LENGTH_LONG).show();
        h.postDelayed(() -> { if (MainActivity.ochiq == null) band(false); }, 2500);
    }

    @Override public void onPartialResult(String s) { tekshir(s, "partial"); }
    @Override public void onResult(String s) { tekshir(s, "text"); }
    @Override public void onFinalResult(String s) { }
    @Override public void onError(Exception e) { band(false); }
    @Override public void onTimeout() { }

    @Override public void onDestroy() {
        h.removeCallbacksAndMessages(null);
        bor = null;
        if (eshit != null) { eshit.stop(); eshit.shutdown(); eshit = null; }
        unregisterReceiver(ekran);
        super.onDestroy();
    }

    @Override public IBinder onBind(Intent i) { return null; }
}
