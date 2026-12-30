package com.example.aziz.yordamchi;

import android.accessibilityservice.AccessibilityService;
import android.accessibilityservice.GestureDescription;
import android.content.Context;
import android.content.Intent;
import android.graphics.Path;
import android.graphics.Rect;
import android.media.AudioManager;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.os.Vibrator;
import android.view.KeyEvent;
import android.view.accessibility.AccessibilityEvent;
import android.view.accessibility.AccessibilityNodeInfo;
import android.widget.Toast;

import java.util.ArrayList;
import java.util.List;

/** Ovoz tugmalari (x2 yoqadi, x3 o'chiradi) va ekrandagi ishlar. */
public class TugmaXizmati extends AccessibilityService {
    static TugmaXizmati xizmat;
    /** yordamchi chaqirilganda ochiq turgan ilova */
    static String paket = "";

    private final Handler h = new Handler(Looper.getMainLooper());
    private long oxirgiBaland, oxirgiPast;
    private int baland, past;

    private interface Urinish { boolean qil(int n); }
    private interface Shart { boolean mos(AccessibilityNodeInfo n); }

    static boolean yoqilgan(Context c) {
        String s = android.provider.Settings.Secure.getString(c.getContentResolver(),
                android.provider.Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES);
        return s != null && s.contains(c.getPackageName() + "/");
    }

    @Override protected void onServiceConnected() {
        xizmat = this;
        // ekran o'chganda ilova qulfi qo'yiladi
        registerReceiver(new android.content.BroadcastReceiver() {
            @Override public void onReceive(Context c, Intent i) {
                if (!QulfEkran.pin(c).isEmpty())
                    startActivity(new Intent(TugmaXizmati.this, QulfEkran.class).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));
            }
        }, new android.content.IntentFilter(Intent.ACTION_SCREEN_OFF));
    }
    @Override public boolean onUnbind(Intent i) { xizmat = null; return super.onUnbind(i); }
    @Override public void onInterrupt() { }

    @Override public void onAccessibilityEvent(AccessibilityEvent e) {
        if (e.getPackageName() == null) return;
        String p = e.getPackageName().toString();
        if (p.equals(getPackageName()) || p.equals("com.android.systemui") || p.contains("inputmethod")
                || p.contains("keyboard") || p.contains("honeyboard")
                || p.equals("com.google.android.googlequicksearchbox") || p.equals("com.google.android.tts")) return;
        paket = p;
    }

    @Override
    protected boolean onKeyEvent(KeyEvent e) {
        if (e.getAction() != KeyEvent.ACTION_DOWN || e.getRepeatCount() > 0) return false;
        long t = SystemClock.uptimeMillis();
        if (e.getKeyCode() == KeyEvent.KEYCODE_VOLUME_UP) {
            baland = t - oxirgiBaland < 600 ? baland + 1 : 1;
            oxirgiBaland = t;
            past = 0;
            if (baland == 2) {
                baland = 0;
                panel(new Intent().putExtra("tingla", true));
            }
        } else if (e.getKeyCode() == KeyEvent.KEYCODE_VOLUME_DOWN) {
            past = t - oxirgiPast < 600 ? past + 1 : 1;
            oxirgiPast = t;
            baland = 0;
            if (past == 3) {
                past = 0;
                if (MainActivity.ochiq != null) MainActivity.ochiq.ochir();
                else xabarBer("Yordamchi o'chdi");
                stopService(new Intent(this, Quloq.class));
            }
        }
        return false; // ovoz balandligi odatdagidek o'zgaradi
    }

    void panel(Intent i) {
        i.setClass(this, PanelActivity.class);
        i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_SINGLE_TOP);
        startActivity(i);
    }

    static boolean chatIlovasi() {
        return paket.contains("telegram") || paket.contains("instagram") || paket.contains("whatsapp")
                || paket.contains("messenger") || paket.contains("orca") || paket.contains("imo");
    }

    /** panel yopilguncha kutib, keyin bajaradi */
    void keyinroq(Runnable r) { h.postDelayed(r, 500); }

    private void xabarBer(String s) { Toast.makeText(this, s, Toast.LENGTH_LONG).show(); }

    private void urin(int n, int jami, int oraliq, Urinish u, String xato) {
        if (u.qil(n)) return;
        if (n + 1 >= jami) { xabarBer(xato); return; }
        h.postDelayed(() -> urin(n + 1, jami, oraliq, u, xato), oraliq);
    }

    // ---------------- ekranni o'qish ----------------

    private List<AccessibilityNodeInfo> qidir(Shart s) {
        List<AccessibilityNodeInfo> topildi = new ArrayList<>();
        AccessibilityNodeInfo ildiz = getRootInActiveWindow();
        if (ildiz == null || getPackageName().contentEquals(String.valueOf(ildiz.getPackageName()))) return topildi;
        ArrayList<AccessibilityNodeInfo> navbat = new ArrayList<>();
        navbat.add(ildiz);
        for (int i = 0; i < navbat.size() && i < 3000; i++) {
            AccessibilityNodeInfo n = navbat.get(i);
            if (n.isVisibleToUser() && s.mos(n)) topildi.add(n);
            for (int j = 0; j < n.getChildCount(); j++) {
                AccessibilityNodeInfo c = n.getChild(j);
                if (c != null) navbat.add(c);
            }
        }
        return topildi;
    }

    private static String yozuv(AccessibilityNodeInfo n) {
        CharSequence t = n.getText(), d = n.getContentDescription();
        return ((t == null ? "" : t.toString()) + (d == null ? "" : "\n" + d)).trim();
    }

    private static Rect joy(AccessibilityNodeInfo n) {
        Rect r = new Rect();
        n.getBoundsInScreen(r);
        return r;
    }

    private int eni() { return getResources().getDisplayMetrics().widthPixels; }
    private int boyi() { return getResources().getDisplayMetrics().heightPixels; }
    private int dp(int v) { return (int) (v * getResources().getDisplayMetrics().density); }

    private void bos(AccessibilityNodeInfo n) {
        for (AccessibilityNodeInfo x = n; x != null; x = x.getParent())
            if (x.isClickable() && x.performAction(AccessibilityNodeInfo.ACTION_CLICK)) return;
        Rect r = joy(n);
        teg(r.centerX(), r.centerY(), 0, 60);
    }

    private void teg(float x, float y, long kut, long davom) {
        Path p = new Path();
        p.moveTo(x, y);
        dispatchGesture(new GestureDescription.Builder()
                .addStroke(new GestureDescription.StrokeDescription(p, kut, davom)).build(), null, null);
    }

    private void surish(float y1, float y2) {
        Path p = new Path();
        p.moveTo(eni() / 2f, y1);
        p.lineTo(eni() / 2f, y2);
        dispatchGesture(new GestureDescription.Builder()
                .addStroke(new GestureDescription.StrokeDescription(p, 0, 250)).build(), null, null);
    }

    // ---------------- chat ----------------

    void chatOch(String ism) {
        urin(0, 9, 600, n -> {
            AccessibilityNodeInfo eng = engMos(ism, n >= 4);
            if (eng != null) { bos(eng); return true; }
            if (n == 1 && paket.contains("instagram")) {   // avval xabarlar bo'limini ochamiz
                List<AccessibilityNodeInfo> d = qidir(y -> Matn.toza(yozuv(y))
                        .matches("(direct|direct messages|messenger|messages|message|xabarlar)( .*)?"));
                if (!d.isEmpty()) bos(d.get(0));
            } else if (n == 2) {                            // pastga surmasdan qidiruvdan topamiz
                List<AccessibilityNodeInfo> q = qidir(y -> Matn.toza(yozuv(y))
                        .matches("(search|qidirish|qidiruv|izlash|poisk)( .*)?"));
                if (!q.isEmpty()) bos(q.get(0));
            } else if (n == 3) {
                AccessibilityNodeInfo joy = yozishJoyi();
                if (joy != null) {
                    Bundle b = new Bundle();
                    b.putCharSequence(AccessibilityNodeInfo.ACTION_ARGUMENT_SET_TEXT_CHARSEQUENCE, ism);
                    joy.performAction(AccessibilityNodeInfo.ACTION_FOCUS);
                    joy.performAction(AccessibilityNodeInfo.ACTION_SET_TEXT, b);
                }
            }
            return false;
        }, "«" + ism + "» topilmadi");
    }

    /** ekrandagi nomlardan eng o'xshashi; yozish maydoni hisobga olinmaydi */
    private AccessibilityNodeInfo engMos(String ism, boolean qidiruvda) {
        AccessibilityNodeInfo eng = null;
        double ball = qidiruvda ? 0.62 : 0.72;
        for (AccessibilityNodeInfo y : qidir(z -> !z.isEditable() && !yozuv(z).isEmpty())) {
            if (joy(y).height() > boyi() / 3) continue;
            for (String qator : yozuv(y).split("[\n,.:]")) {
                String q = Matn.toza(qator);
                if (q.isEmpty()) continue;
                if (q.length() > 40) q = q.substring(0, 40);
                double b = q.equals(ism) ? 1 : q.startsWith(ism) ? 0.92 : Matn.oxshash(ism, q);
                if (b > ball) { ball = b; eng = y; }
            }
        }
        return eng;
    }

    private AccessibilityNodeInfo yozishJoyi() {
        List<AccessibilityNodeInfo> l = qidir(AccessibilityNodeInfo::isEditable);
        return l.isEmpty() ? null : l.get(l.size() - 1);
    }

    void xabarYoz(String matn) {
        urin(0, 5, 700, n -> {
            AccessibilityNodeInfo joy = yozishJoyi();
            if (joy == null) return false;
            Bundle b = new Bundle();
            b.putCharSequence(AccessibilityNodeInfo.ACTION_ARGUMENT_SET_TEXT_CHARSEQUENCE, matn);
            joy.performAction(AccessibilityNodeInfo.ACTION_FOCUS);
            if (!joy.performAction(AccessibilityNodeInfo.ACTION_SET_TEXT, b)) return false;
            h.postDelayed(this::yuborTugmasi, 600);
            return true;
        }, "Yozish joyi topilmadi. Avval chatni oching.");
    }

    private void yuborTugmasi() {
        urin(0, 4, 500, n -> {
            List<AccessibilityNodeInfo> l = qidir(x -> {
                String id = String.valueOf(x.getViewIdResourceName());
                return !x.isEditable() && (Matn.toza(yozuv(x)).matches("(send|yuborish|otpravit|jonatish)( message)?")
                        || id.endsWith("/send") || id.contains("send_button") || id.contains("composer_button_send"));
            });
            if (l.isEmpty()) return false;
            bos(l.get(l.size() - 1));
            return true;
        }, "Matn yozildi, lekin yuborish tugmasi topilmadi. O'zingiz bosing.");
    }

    void ovozliXabar(int soniya) {
        urin(0, 4, 700, n -> {
            List<AccessibilityNodeInfo> l = qidir(x -> {
                String s = Matn.toza(yozuv(x));
                return s.length() < 60 && s.matches(".*(voice message|record voice|record audio|voice|ovozli xabar|golosovoe|mikrofon|microphone|audio message).*")
                        && joy(x).centerY() > boyi() / 2;
            });
            float x, y;
            if (!l.isEmpty()) {
                Rect r = joy(l.get(l.size() - 1));
                x = r.centerX(); y = r.centerY();
            } else {
                AccessibilityNodeInfo joy = yozishJoyi();
                if (joy == null || n < 3) return false;
                x = eni() - dp(28); y = joy(joy).centerY();
            }
            Vibrator v = (Vibrator) getSystemService(Context.VIBRATOR_SERVICE);
            teg(x, y, 0, soniya * 1000L + 500);       // bosib turiladi, qo'yib yuborilsa ketadi
            h.postDelayed(() -> { if (v != null) v.vibrate(150); }, 500);       // gapiring
            h.postDelayed(() -> { if (v != null) v.vibrate(300); }, soniya * 1000L + 500);  // tamom
            return true;
        }, "Mikrofon tugmasi topilmadi. Avval chatni oching.");
    }

    // ---------------- YouTube va Play Market ----------------

    private void ochUrl(String url, String ilova) {
        Intent i = new Intent(Intent.ACTION_VIEW, Uri.parse(url)).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK
                | Intent.FLAG_ACTIVITY_CLEAR_TOP);
        try {
            startActivity(new Intent(i).setPackage(ilova));
        } catch (Exception e) {
            try { startActivity(i); } catch (Exception e2) { xabarBer("Ocholmadim"); }
        }
    }

    void youtube(String nima) {
        ochUrl("https://www.youtube.com/results?search_query=" + Uri.encode(nima), "com.google.android.youtube");
        h.postDelayed(() -> urin(0, 6, 900, n -> {
            List<AccessibilityNodeInfo> l = qidir(x -> {
                String s = yozuv(x).toLowerCase();
                return joy(x).height() > dp(60) && joy(x).top > dp(70)
                        && s.matches("(?s).*(views|marta|ko.rish|просмотр| ago|oldin|назад|minut|second|soniya|daqiqa).*")
                        && !s.matches("(?s).*(sponsored|reklama|реклама|shorts).*");
            });
            if (!l.isEmpty()) { bos(l.get(0)); return true; }
            if (n == 5) { teg(eni() / 2f, boyi() * 0.3f, 0, 60); return true; }
            return false;
        }, "Video topilmadi"), 2500);
    }

    /** qidiradi, birinchi natijani ochadi va o'rnatishdan oldin so'raydi */
    void market(String nima) {
        ochUrl("market://search?c=apps&q=" + Uri.encode(nima), "com.android.vending");
        String bosh = Matn.toza(nima).split(" ")[0];
        h.postDelayed(() -> urin(0, 5, 900, n -> {
            List<AccessibilityNodeInfo> l = qidir(x -> !x.isEditable() && joy(x).top > dp(110)
                    && joy(x).height() > dp(40) && Matn.toza(yozuv(x)).contains(bosh));
            String nom = nima;
            if (!l.isEmpty()) {
                nom = yozuv(l.get(0)).split("\n")[0];
                bos(l.get(0));
            } else if (n < 4) return false;
            else teg(eni() / 2f, dp(170), 0, 60);
            String topilgan = nom.length() > 50 ? nom.substring(0, 50) : nom;
            h.postDelayed(() -> panel(new Intent().putExtra("ornat", topilgan)), 2200);
            return true;
        }, "Play Marketda topilmadi"), 3000);
    }

    void ornat() {
        urin(0, 6, 800, n -> {
            List<AccessibilityNodeInfo> l = qidir(x -> Matn.toza(yozuv(x))
                    .matches("(install|ornatish|ustanovit|yuklab olish)"));
            if (l.isEmpty()) return false;
            bos(l.get(0));
            return true;
        }, "O'rnatish tugmasi topilmadi (balki allaqachon o'rnatilgan yoki pullik)");
    }

    // ---------------- video boshqaruvi (tasdiqsiz) ----------------

    private boolean qisqaVideo() { return paket.contains("instagram") || paket.contains("musically") || paket.contains("trill") || paket.contains("tiktok"); }

    private void media(int kod) {
        AudioManager a = (AudioManager) getSystemService(Context.AUDIO_SERVICE);
        a.dispatchMediaKeyEvent(new KeyEvent(KeyEvent.ACTION_DOWN, kod));
        a.dispatchMediaKeyEvent(new KeyEvent(KeyEvent.ACTION_UP, kod));
    }

    void video(String nima) {
        switch (nima) {
            case "keyingi":
                if (paket.contains("youtube")) media(KeyEvent.KEYCODE_MEDIA_NEXT);
                else surish(boyi() * 0.78f, boyi() * 0.2f);
                break;
            case "oldingi":
                if (paket.contains("youtube")) media(KeyEvent.KEYCODE_MEDIA_PREVIOUS);
                else surish(boyi() * 0.25f, boyi() * 0.8f);
                break;
            case "pauza":
                if (qisqaVideo()) teg(eni() / 2f, boyi() / 2f, 0, 60);
                else media(KeyEvent.KEYCODE_MEDIA_PAUSE);
                break;
            case "davom":
                if (qisqaVideo()) teg(eni() / 2f, boyi() / 2f, 0, 60);
                else media(KeyEvent.KEYCODE_MEDIA_PLAY);
                break;
            case "layk":
                teg(eni() / 2f, boyi() * 0.45f, 0, 50);
                h.postDelayed(() -> teg(eni() / 2f, boyi() * 0.45f, 0, 50), 140);
                break;
            case "orqaga":
                performGlobalAction(GLOBAL_ACTION_BACK);
                break;
            case "uy":
                performGlobalAction(GLOBAL_ACTION_HOME);
                break;
        }
    }
}
