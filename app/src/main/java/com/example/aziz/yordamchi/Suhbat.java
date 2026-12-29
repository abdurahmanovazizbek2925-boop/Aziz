package com.example.aziz.yordamchi;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;

/** Gemini: faqat aytilgan gap yuboriladi (kontakt va ekran yuborilmaydi). */
final class Suhbat {
    private static final JSONArray tarix = new JSONArray();

    private static final String QOIDA = "Sen o'zbekcha ovozli yordamchisan. Gap ovozdan tanilgan va xato bo'lishi mumkin. "
            + "Faqat JSON qaytar. Agar bu telefonga buyruq bo'lsa, xatosini to'g'rilab shu shakllardan biriga keltir: "
            + "{\"buyruq\":\"...\"}. Shakllar: 'X och', 'X ga telefon qil', 'X ga sms yoz MATN', 'X ga kir', 'xabar yoz MATN', "
            + "'ovozli xabar yubor', 'kulib turgan smaylik yubor', 'youtubedan X qoyib ber', 'play marketdan X yukla', "
            + "'keyingi video', 'oldingi video', 'pauza', 'davom et', 'layk bos', 'orqaga', 'bosh ekran'. "
            + "Aks holda oddiy suhbat: {\"javob\":\"...\"} - o'zbekcha, qisqa, 1-3 gap.";

    /** natija: {"buyruq":..} yoki {"javob":..}; xato bo'lsa {"xato":..} */
    static JSONObject sora(String kalit, String gap, String uslub) {
        try {
            JSONObject men = xabar("user", gap);
            JSONArray c = new JSONArray();
            synchronized (tarix) { for (int i = 0; i < tarix.length(); i++) c.put(tarix.get(i)); }
            c.put(men);
            JSONObject tana = new JSONObject()
                    .put("system_instruction", new JSONObject().put("parts", new JSONArray().put(new JSONObject().put("text", QOIDA + " " + uslub))))
                    .put("contents", c)
                    .put("generationConfig", new JSONObject().put("responseMimeType", "application/json"));
            HttpURLConnection u = (HttpURLConnection) new URL(
                    "https://generativelanguage.googleapis.com/v1beta/models/gemini-flash-latest:generateContent").openConnection();
            u.setRequestMethod("POST");
            u.setConnectTimeout(4000);
            u.setReadTimeout(7000);
            u.setDoOutput(true);
            u.setRequestProperty("Content-Type", "application/json");
            u.setRequestProperty("x-goog-api-key", kalit);
            u.getOutputStream().write(tana.toString().getBytes("UTF-8"));
            int kod = u.getResponseCode();
            if (kod != 200) return new JSONObject().put("xato", kod == 429 ? "Gemini limiti tugadi, birozdan keyin ayting."
                    : kod == 400 || kod == 403 ? "Gemini kaliti noto'g'ri." : "Gemini xatosi: " + kod);
            InputStream in = u.getInputStream();
            ByteArrayOutputStream o = new ByteArrayOutputStream();
            byte[] b = new byte[4096];
            for (int n; (n = in.read(b)) > 0; ) o.write(b, 0, n);
            String matn = new JSONObject(o.toString("UTF-8")).getJSONArray("candidates").getJSONObject(0)
                    .getJSONObject("content").getJSONArray("parts").getJSONObject(0).getString("text");
            JSONObject natija = new JSONObject(matn);
            synchronized (tarix) {
                tarix.put(men);
                tarix.put(xabar("model", matn));
                while (tarix.length() > 8) tarix.remove(0);
            }
            return natija;
        } catch (Exception e) {
            try { return new JSONObject().put("xato", "Internet bilan muammo."); } catch (Exception x) { return new JSONObject(); }
        }
    }

    /** oddiy matnli suhbat yoki rasm tahlili; javob yoki xato matni qaytadi */
    static String erkin(String kalit, String qoida, JSONArray tarix, String gap, java.util.List<String> rasmlar) {
        try {
            JSONArray qism = new JSONArray().put(new JSONObject().put("text", gap));
            if (rasmlar != null) for (String r : rasmlar)
                qism.put(new JSONObject().put("inline_data", new JSONObject().put("mime_type", "image/jpeg").put("data", r)));
            JSONArray c = new JSONArray();
            synchronized (tarix) { for (int i = 0; i < tarix.length(); i++) c.put(tarix.get(i)); }
            c.put(new JSONObject().put("role", "user").put("parts", qism));
            JSONObject tana = new JSONObject()
                    .put("system_instruction", new JSONObject().put("parts", new JSONArray().put(new JSONObject().put("text", "O'zbekcha javob ber. " + qoida))))
                    .put("contents", c);
            HttpURLConnection u = (HttpURLConnection) new URL(
                    "https://generativelanguage.googleapis.com/v1beta/models/gemini-flash-latest:generateContent").openConnection();
            u.setRequestMethod("POST");
            u.setConnectTimeout(8000);
            u.setReadTimeout(rasmlar == null ? 20000 : 60000);
            u.setDoOutput(true);
            u.setRequestProperty("Content-Type", "application/json");
            u.setRequestProperty("x-goog-api-key", kalit);
            u.getOutputStream().write(tana.toString().getBytes("UTF-8"));
            int kod = u.getResponseCode();
            if (kod != 200) return kod == 429 ? "Gemini limiti tugadi, birozdan keyin urining."
                    : kod == 400 || kod == 403 ? "Gemini kaliti noto'g'ri." : "Gemini xatosi: " + kod;
            ByteArrayOutputStream o = new ByteArrayOutputStream();
            InputStream in = u.getInputStream();
            byte[] b = new byte[4096];
            for (int n; (n = in.read(b)) > 0; ) o.write(b, 0, n);
            String matn = new JSONObject(o.toString("UTF-8")).getJSONArray("candidates").getJSONObject(0)
                    .getJSONObject("content").getJSONArray("parts").getJSONObject(0).getString("text").trim();
            synchronized (tarix) {
                tarix.put(xabar("user", gap));
                tarix.put(xabar("model", matn));
                while (tarix.length() > 12) tarix.remove(0);
            }
            return matn;
        } catch (Exception e) {
            return "Internet bilan muammo.";
        }
    }

    private static JSONObject xabar(String kim, String matn) throws Exception {
        return new JSONObject().put("role", kim).put("parts", new JSONArray().put(new JSONObject().put("text", matn)));
    }
}
