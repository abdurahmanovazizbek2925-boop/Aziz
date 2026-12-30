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

import java.util.ArrayList;


/** Ilova yopiq turganda ismini eshitadi (oflayn, ovoz hech qayerga yuborilmaydi). */
public class Quloq extends Service {
    private static Quloq bor;
    private static boolean band;
    /** sozlama oynasida ism o'rgatilayotganda true */
    static boolean mashq;
    private PowerManager.WakeLock uygoq;
    private android.media.MediaPlayer labbay;

    private final Handler h = new Handler(Looper.getMainLooper());
    private Eshituvchi eshit;
    private BroadcastReceiver ekran;
    private long oxirgi;

    static String ism(Context c) { return c.getSharedPreferences("odam", MODE_PRIVATE).getString("yordamchi", "Jarvis"); }

    static void boshla(Context c) {
        if (!Ovoz.sozlama(c).getBoolean("chaqiruv", true)) return;
        if (c.checkSelfPermission(android.Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED) return;
        try {
            Intent i = new Intent(c, Quloq.class);
            if (Build.VERSION.SDK_INT >= 26) c.startForegroundService(i);
            else c.startService(i);
        } catch (Exception ignored) { }
    }

    static boolean bandmi() { return band; }

    static void yangilash() {
        Quloq q = bor;
        if (q != null) q.h.post(q::yangila);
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
        Eshituvchi.tayyorla(this, this::yangila);
        return START_STICKY;
    }

    private void yangila() {
        if (bor != this) return;
        PowerManager p = getSystemService(PowerManager.class);
        boolean ekransiz = true;   // ekran o'chiq bo'lsa ham chaqiruvni eshitadi
        if (ekransiz && uygoq == null) {
            uygoq = p.newWakeLock(PowerManager.PARTIAL_WAKE_LOCK, "aziz:quloq");
            uygoq.acquire();
        } else if (!ekransiz && uygoq != null) {
            uygoq.release();
            uygoq = null;
        }
        boolean kerak = Eshituvchi.tayyormi() && !band && !mashq;
        if (kerak && eshit == null) {
            eshit = new Eshituvchi(true, new Eshituvchi.Tinglovchi() {
                @Override public void qisman(String s) { tekshir(s); }
                @Override public void natija(java.util.List<String> l) { for (String s : l) tekshir(s); }
                @Override public void daraja(float d) { }
                @Override public void xato() {
                    eshit = null;
                    h.postDelayed(Quloq.this::yangila, 3000);   // mikrofon band bo'lishi mumkin
                }
            });
        } else if (!kerak && eshit != null) {
            eshit.toxta();
            eshit = null;
        }
    }

    private void tekshir(String matn) {
        if (band || System.currentTimeMillis() - oxirgi < 2500) return;
        ArrayList<String> nomlar = new ArrayList<>();
        nomlar.add(ism(this));
        nomlar.addAll(getSharedPreferences("sozlama", MODE_PRIVATE).getStringSet("laqab", new java.util.HashSet<>()));
        String[] s = Matn.toza(matn).split(" ");
        for (String n : nomlar) {
            String nom = Matn.toza(n).replace(" ", "");
            if (nom.length() < 2) continue;
            double chegara = nom.length() <= 3 ? 0.66 : nom.length() == 4 ? 0.6 : 0.55;
            for (int i = 0; i < s.length; i++) {
                double ball = Matn.nisbat(nom, s[i]);
                if (i + 1 < s.length) ball = Math.max(ball, Matn.nisbat(nom, s[i] + s[i + 1]));
                if (ball >= chegara) { chaqirildi(); return; }
            }
        }
    }

    /** darhol "Labbay" deydi, keyin oynani ochadi */
    private void chaqirildi() {
        oxirgi = System.currentTimeMillis();
        band = true;
        yangila();
        Vibrator v = (Vibrator) getSystemService(VIBRATOR_SERVICE);
        if (v != null) v.vibrate(60);
        try {   // ekranni yoqadi
            getSystemService(PowerManager.class).newWakeLock(PowerManager.SCREEN_BRIGHT_WAKE_LOCK
                    | PowerManager.ACQUIRE_CAUSES_WAKEUP, "aziz:ekran").acquire(8000);
        } catch (Exception ignored) { }
        try {
            android.media.AudioManager a = (android.media.AudioManager) getSystemService(AUDIO_SERVICE);
            int kerak = a.getStreamMaxVolume(android.media.AudioManager.STREAM_MUSIC) * 8 / 10;
            if (a.getStreamVolume(android.media.AudioManager.STREAM_MUSIC) < kerak)
                a.setStreamVolume(android.media.AudioManager.STREAM_MUSIC, kerak, 0);
        } catch (Exception ignored) { }
        try (android.content.res.AssetFileDescriptor f = getAssets().openFd("s0.mp3")) {
            if (labbay != null) labbay.release();
            labbay = new android.media.MediaPlayer();
            labbay.setDataSource(f.getFileDescriptor(), f.getStartOffset(), f.getLength());
            labbay.prepare();
            labbay.start();
        } catch (Exception ignored) { }
        Intent i = new Intent().putExtra("chaqirildi", labbay == null ? 100 : Math.max(100, labbay.getDuration()));
        MainActivity oyna = MainActivity.korinayotgan;
        if (oyna != null && !oyna.isFinishing()) oyna.chaqir(i);   // ilova ochiq turibdi
        else if (TugmaXizmati.xizmat != null) TugmaXizmati.xizmat.panel(i);
        else android.widget.Toast.makeText(this, "Avval ilovada «Ovoz tugmalarini yoqish»ni bosing", android.widget.Toast.LENGTH_LONG).show();
        h.postDelayed(() -> { if (!MainActivity.korinadi()) band(false); }, 2500);
    }

    @Override public void onDestroy() {
        h.removeCallbacksAndMessages(null);
        bor = null;
        if (eshit != null) { eshit.toxta(); eshit = null; }
        unregisterReceiver(ekran);
        if (uygoq != null) { uygoq.release(); uygoq = null; }
        if (labbay != null) labbay.release();
        super.onDestroy();
    }

    @Override public IBinder onBind(Intent i) { return null; }
}
