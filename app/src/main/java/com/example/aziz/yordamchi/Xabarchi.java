package com.example.aziz.yordamchi;

import android.app.Notification;
import android.os.Bundle;
import android.service.notification.NotificationListenerService;
import android.service.notification.StatusBarNotification;
import org.json.JSONArray;
import org.json.JSONObject;

/** Instagram, Telegram va SMS bildirishnomalarini hisobot uchun telefonda saqlaydi. */
public class Xabarchi extends NotificationListenerService {
    private final java.util.ArrayDeque<String> navbat = new java.util.ArrayDeque<>();
    private Ovoz ovoz;
    private boolean band;

    private void aytish() {
        if (band || navbat.isEmpty()) return;
        if (getSystemService(android.media.AudioManager.class).getMode() != android.media.AudioManager.MODE_NORMAL) {
            navbat.clear();   // qo'ng'iroq paytida gapirmaydi
            return;
        }
        band = true;
        if (ovoz == null) ovoz = new Ovoz(this);
        ovoz.gapir(navbat.poll(), false, () -> { band = false; aytish(); });
    }

    @Override public void onDestroy() { if (ovoz != null) ovoz.yop(); super.onDestroy(); }

    static String tur(String p) {
        if (p.equals("com.instagram.android")) return "instagram";
        if (p.contains("telegram") || p.equals("org.thunderdog.challegram")) return "telegram";
        if (p.endsWith(".messaging") || p.endsWith(".mms")) return "sms";
        return null;
    }

    @Override public void onNotificationPosted(StatusBarNotification s) {
        try {
            String t = tur(s.getPackageName());
            if (t == null || (s.getNotification().flags & Notification.FLAG_GROUP_SUMMARY) != 0) return;
            Bundle e = s.getNotification().extras;
            CharSequence kim = e.getCharSequence(Notification.EXTRA_TITLE), matn = e.getCharSequence(Notification.EXTRA_TEXT);
            if (matn == null) return;
            JSONArray eski = new JSONArray(Ovoz.sozlama(this).getString("xabarlar", "[]")), yangi = new JSONArray();
            JSONObject x = new JSONObject().put("tur", t).put("kim", String.valueOf(kim)).put("matn", matn.toString());
            boolean bor = false;
            for (int i = Math.max(0, eski.length() - 79); i < eski.length(); i++)
                if (!eski.get(i).toString().equals(x.toString())) yangi.put(eski.get(i));
                else bor = true;
            if (!bor && Ovoz.sozlama(this).getBoolean("xabar_ayt", false)) {
                String nom = t.equals("sms") ? "SMS" : t.equals("telegram") ? "Telegram" : "Instagram";
                navbat.add(nom + ". " + kim + ". " + matn + ".");
                aytish();
            }
            yangi.put(x);
            Ovoz.sozlama(this).edit().putString("xabarlar", yangi.toString()).apply();
        } catch (Exception ignored) { }
    }
}
