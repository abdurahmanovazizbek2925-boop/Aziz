package com.example.aziz.yordamchi;

import android.app.*;
import android.content.*;
import android.os.Build;
import android.provider.Settings;
import org.json.JSONArray;
import org.json.JSONObject;
import java.io.*;
import java.net.*;
import java.util.*;
import java.util.regex.*;

/** Hisobot, namoz vaqti, ob-havo, yangiliklar va rejalar. */
final class Hisobot {
    /** buyruq shu bo'limga tegishli bo'lsa ishni qaytaradi (fon oqimida bajariladi), aks holda null */
    static java.util.concurrent.Callable<String> buyruq(Context c, String t, String asl) {
        boolean oqi = t.matches(".*(oqi|keldi|kelgan|kim yozdi|nima yozdi|hisobot|nechta|korsat|yangi xabar).*");
        String tur = t.matches(".*(instagram|insta|inista|layk|komment|obuna).*") ? "instagram"
                : t.matches(".*(telegram|telagram).*") ? "telegram"
                : t.matches(".*(sms|esemes).*") ? "sms" : null;
        if (t.contains("hisobot") || (oqi && (tur != null || t.contains("xabar")))) return () -> xabarlar(c, tur);
        if (t.matches(".*(namoz|nomoz).*")) return () -> namoz(c);
        if (t.matches(".*(ob havo|obhavo|obi havo|ob xavo).*")) return () -> obhavo(c);
        if (t.matches(".*yangilik.*")) return Hisobot::yangilik;
        if (t.matches("(mening )?(shahrim|shaxrim) .+")) return () -> {
            String s = t.replaceFirst(".*(shahrim|shaxrim) ", "");
            Ovoz.sozlama(c).edit().putString("shahar", s).apply();
            return "Shahringiz saqlandi: " + s + ".";
        };
        if (t.matches(".*\\brejalar(im|imni)?( ayt| oqi)?")) return () -> rejalar(c);
        if (t.matches(".*\\b(reja\\w*|eslat\\w*|budilnik)\\b.*")) return () -> qosh(c, asl);
        return null;
    }

    private static String xabarlar(Context c, String tur) throws Exception {
        String r = Settings.Secure.getString(c.getContentResolver(), "enabled_notification_listeners");
        if (r == null || !r.contains(c.getPackageName())) {
            c.startActivity(new Intent("android.settings.ACTION_NOTIFICATION_LISTENER_SETTINGS").addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));
            return "Avval AI Aziz uchun bildirishnomalarni o'qishga ruxsat bering.";
        }
        JSONArray a = new JSONArray(Ovoz.sozlama(c).getString("xabarlar", "[]")), qoldi = new JSONArray();
        StringBuilder s = new StringBuilder();
        int n = 0, layk = 0, izoh = 0, obuna = 0;
        for (int i = 0; i < a.length(); i++) {
            JSONObject x = a.getJSONObject(i);
            if (tur != null && !tur.equals(x.getString("tur"))) { qoldi.put(x); continue; }
            String m = x.getString("matn"), k = m.toLowerCase();
            if (x.getString("tur").equals("instagram")) {
                if (k.contains("liked") || k.contains("yoqtir") || k.contains("нравится")) layk++;
                if (k.contains("comment") || k.contains("izoh") || k.contains("коммент")) izoh++;
                if (k.contains("follow") || k.contains("obuna") || k.contains("подпис")) obuna++;
            }
            n++;
            s.append(x.getString("tur")).append(". ").append(x.getString("kim")).append(": ").append(m.length() > 120 ? m.substring(0, 120) : m).append(".\u0001");
        }
        if (n == 0) return "Yangi xabar yo'q.";
        Ovoz.sozlama(c).edit().putString("xabarlar", qoldi.toString()).apply();
        String bosh = "Jami " + n + " ta bildirishnoma. ";
        if (layk + izoh + obuna > 0) bosh += "Instagramda layk " + layk + ", izoh " + izoh + ", obuna " + obuna + ".";
        String[] q = s.toString().split("\u0001");
        StringBuilder oxirgi = new StringBuilder();
        for (int i = q.length - 1; i >= 0 && i >= q.length - 5; i--) oxirgi.append(q[i]).append('\n');
        return bosh + "\n" + oxirgi;
    }

    private static String ol(String url) throws Exception {
        HttpURLConnection u = (HttpURLConnection) new URL(url).openConnection();
        u.setConnectTimeout(6000);
        u.setReadTimeout(10000);
        u.setRequestProperty("User-Agent", "AIAziz");
        try (InputStream i = u.getInputStream()) {
            ByteArrayOutputStream o = new ByteArrayOutputStream();
            byte[] b = new byte[8192];
            for (int n; (n = i.read(b)) > 0; ) o.write(b, 0, n);
            return o.toString("UTF-8");
        }
    }

    private static String shahar(Context c) { return Ovoz.sozlama(c).getString("shahar", "Tashkent"); }

    private static String namoz(Context c) {
        try {
            JSONObject v = new JSONObject(ol("https://api.aladhan.com/v1/timingsByCity?country=Uzbekistan&method=3&school=1&city="
                    + URLEncoder.encode(shahar(c), "UTF-8"))).getJSONObject("data").getJSONObject("timings");
            String[] k = {"Fajr", "Dhuhr", "Asr", "Maghrib", "Isha"}, nom = {"Bomdod", "Peshin", "Asr", "Shom", "Xufton"};
            StringBuilder s = new StringBuilder("Namoz vaqtlari. ");
            for (int i = 0; i < 5; i++) {
                String q = v.getString(k[i]).substring(0, 5);
                s.append(nom[i]).append(' ').append(q).append(". ");
                saqla(c, Integer.parseInt(q.substring(0, 2)), Integer.parseInt(q.substring(3)), nom[i] + " namozi vaqti bo'ldi", 100 + i);
            }
            return s.append("Vaqti kelganda eslataman.").toString();
        } catch (Exception e) { return "Namoz vaqtini olib bo'lmadi. Internetni tekshiring."; }
    }

    private static String obhavo(Context c) {
        try {
            JSONObject j = new JSONObject(ol("https://geocoding-api.open-meteo.com/v1/search?count=1&name="
                    + URLEncoder.encode(shahar(c), "UTF-8"))).getJSONArray("results").getJSONObject(0);
            JSONObject w = new JSONObject(ol("https://api.open-meteo.com/v1/forecast?latitude=" + j.getDouble("latitude")
                    + "&longitude=" + j.getDouble("longitude")
                    + "&current=temperature_2m&daily=temperature_2m_max,temperature_2m_min,precipitation_probability_max&timezone=auto&forecast_days=1"));
            JSONObject d = w.getJSONObject("daily");
            return shahar(c) + ". Hozir " + Math.round(w.getJSONObject("current").getDouble("temperature_2m")) + " daraja. Kunduzi "
                    + Math.round(d.getJSONArray("temperature_2m_max").getDouble(0)) + ", kechasi "
                    + Math.round(d.getJSONArray("temperature_2m_min").getDouble(0)) + " daraja. Yog'ingarchilik ehtimoli "
                    + d.getJSONArray("precipitation_probability_max").optInt(0) + " foiz.";
        } catch (Exception e) { return "Ob-havoni olib bo'lmadi. Internetni tekshiring."; }
    }

    private static String yangilik() {
        try {
            Matcher m = Pattern.compile("<item>.*?<title>(?:<!\\[CDATA\\[)?(.*?)(?:\\]\\]>)?</title>", Pattern.DOTALL)
                    .matcher(ol("https://kun.uz/news/rss"));
            StringBuilder s = new StringBuilder("So'nggi yangiliklar.\n");
            for (int n = 0; n < 5 && m.find(); n++) s.append(m.group(1).trim()).append(".\n");
            return s.toString();
        } catch (Exception e) { return "Yangiliklarni olib bo'lmadi."; }
    }

    private static String qosh(Context c, String asl) throws Exception {
        String t = asl.toLowerCase();
        Matcher m = Pattern.compile("(\\d{1,2})(?:[:. ](\\d{2}))?").matcher(t);
        if (!m.find()) return "Soatini ham ayting. Masalan: reja soat 15:30 da dars.";
        int s = Integer.parseInt(m.group(1)), d = m.group(2) == null ? 0 : Integer.parseInt(m.group(2));
        if (s > 23 || d > 59) return "Soatni tushunmadim.";
        String ish = (t.substring(0, m.start()) + " " + t.substring(m.end()))
                .replaceAll("\\b(reja\\w*|qo'sh\\w*|eslat\\w*|budilnik|soat|da|ga|qo'y\\w*)\\b", " ").replaceAll("\\s+", " ").trim();
        if (ish.isEmpty()) ish = "reja vaqti bo'ldi";
        int id = (int) (System.currentTimeMillis() % 1000000) + 1000;
        saqla(c, s, d, ish, id);
        return String.format("Saqladim: %02d:%02d da %s. Vaqtida aytaman.", s, d, ish);
    }

    private static synchronized void saqla(Context c, int soat, int daq, String ish, int id) throws Exception {
        Calendar k = Calendar.getInstance();
        k.set(Calendar.HOUR_OF_DAY, soat);
        k.set(Calendar.MINUTE, daq);
        k.set(Calendar.SECOND, 0);
        if (k.getTimeInMillis() <= System.currentTimeMillis()) k.add(Calendar.DATE, 1);
        JSONArray a = royxat(c), y = new JSONArray();
        for (int i = 0; i < a.length(); i++) if (a.getJSONObject(i).getInt("id") != id) y.put(a.get(i));
        y.put(new JSONObject().put("id", id).put("vaqt", k.getTimeInMillis()).put("ish", ish));
        Ovoz.sozlama(c).edit().putString("rejalar", y.toString()).apply();
        budilnik(c, id, k.getTimeInMillis(), ish);
    }

    /** o'tib ketganlarini tashlab, qolgan rejalar */
    private static JSONArray royxat(Context c) throws Exception {
        JSONArray a = new JSONArray(Ovoz.sozlama(c).getString("rejalar", "[]")), y = new JSONArray();
        for (int i = 0; i < a.length(); i++) if (a.getJSONObject(i).getLong("vaqt") > System.currentTimeMillis()) y.put(a.get(i));
        return y;
    }

    private static String rejalar(Context c) throws Exception {
        JSONArray a = royxat(c);
        if (a.length() == 0) return "Reja yo'q.";
        StringBuilder s = new StringBuilder("Rejalaringiz.\n");
        for (int i = 0; i < a.length(); i++)
            s.append(String.format("%tR, %s.\n", a.getJSONObject(i).getLong("vaqt"), a.getJSONObject(i).getString("ish")));
        return s.toString();
    }

    private static void budilnik(Context c, int id, long vaqt, String ish) {
        AlarmManager m = c.getSystemService(AlarmManager.class);
        PendingIntent p = PendingIntent.getBroadcast(c, id, new Intent(c, Eslatma.class).putExtra("ish", ish),
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
        if (Build.VERSION.SDK_INT >= 31 && !m.canScheduleExactAlarms()) m.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, vaqt, p);
        else m.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, vaqt, p);
    }

    /** telefon qayta yoqilgandan keyin ham rejalar qolishi uchun */
    static void tikla(Context c) {
        try {
            JSONArray a = royxat(c);
            for (int i = 0; i < a.length(); i++) {
                JSONObject x = a.getJSONObject(i);
                budilnik(c, x.getInt("id"), x.getLong("vaqt"), x.getString("ish"));
            }
        } catch (Exception ignored) { }
    }
}
