package com.example.aziz.yordamchi;

import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.os.Bundle;
import android.util.Base64;
import android.widget.TextView;
import android.widget.Toast;

import org.json.JSONArray;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;

/** Instagram statistikasi skrinshotlarini tahlil qiladi va video joylashga yordam beradi. */
public class Tahlil extends Oyna {
    @Override protected void onCreate(Bundle b) {
        super.onCreate(b);
        yasa("📊 Instagram");
        pufak("Reels statistikasining skrinshotlarini tanlang (6 tagacha). Qaysi video zo'r ketganini va keyin nima qilishni aytaman. "
                + "Skrinshotlar Google Gemini'ga yuboriladi.", false);
        tugma(asos, "Skrinshot tanlash", () -> tanla("image/*", 1, true));
        tugma(asos, "Videoni Instagramga joylash", () -> tanla("video/*", 2, false));
    }

    private void tanla(String tur, int kod, boolean kop) {
        Intent i = new Intent(Intent.ACTION_GET_CONTENT).setType(tur).addCategory(Intent.CATEGORY_OPENABLE)
                .putExtra(Intent.EXTRA_ALLOW_MULTIPLE, kop);
        try { startActivityForResult(i, kod); }
        catch (Exception e) { Toast.makeText(this, "Fayl tanlab bo'lmadi", Toast.LENGTH_SHORT).show(); }
    }

    static List<Uri> uriler(Intent d) {
        List<Uri> l = new ArrayList<>();
        if (d.getClipData() != null)
            for (int i = 0; i < d.getClipData().getItemCount(); i++) l.add(d.getClipData().getItemAt(i).getUri());
        else if (d.getData() != null) l.add(d.getData());
        return l;
    }

    static void ulash(android.app.Activity a, Uri u) {
        Intent i = new Intent(Intent.ACTION_SEND).setType("video/*").putExtra(Intent.EXTRA_STREAM, u)
                .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
        try { a.startActivity(new Intent(i).setPackage("com.instagram.android")); }
        catch (Exception e) { a.startActivity(Intent.createChooser(i, "Ulashish")); }
    }

    @Override protected void onActivityResult(int kod, int natija, Intent d) {
        if (natija != RESULT_OK || d == null) return;
        List<Uri> l = uriler(d);
        if (l.isEmpty()) return;
        if (kod == 2) { ulash(this, l.get(0)); return; }
        if (kalit().isEmpty()) { pufak("Bosh sahifada «Gemini kaliti»ni kiriting.", false); return; }
        TextView kut = pufak("Tahlil qilyapman…", false);
        String k = kalit();
        new Thread(() -> {
            String j;
            try {
                List<String> rasmlar = new ArrayList<>();
                for (int i = 0; i < l.size() && i < 6; i++) rasmlar.add(rasm(l.get(i)));
                j = Suhbat.erkin(k, "Sen Instagram Reels bo'yicha maslahatchisan. O'zbekcha, qisqa yoz. Faqat rasmda ko'ringan raqamlarga tayan, "
                        + "ko'rinmaganini to'qima.", new JSONArray(),
                        "Shu statistikani tahlil qil: qaysi video yaxshi ketgan va nega, zaif joyi qayer, keyingi video uchun 3 ta aniq maslahat va 1 ta g'oya.", rasmlar);
            } catch (Exception e) { j = "Rasmni o'qib bo'lmadi."; }
            String javob = j;
            runOnUiThread(() -> kut.setText(javob));
        }).start();
    }

    private String rasm(Uri u) throws Exception {
        BitmapFactory.Options o = new BitmapFactory.Options();
        o.inJustDecodeBounds = true;
        try (InputStream in = getContentResolver().openInputStream(u)) { BitmapFactory.decodeStream(in, null, o); }
        o.inSampleSize = 1;
        while (Math.max(o.outWidth, o.outHeight) / o.inSampleSize > 1600) o.inSampleSize *= 2;
        o.inJustDecodeBounds = false;
        Bitmap b;
        try (InputStream in = getContentResolver().openInputStream(u)) { b = BitmapFactory.decodeStream(in, null, o); }
        ByteArrayOutputStream c = new ByteArrayOutputStream();
        b.compress(Bitmap.CompressFormat.JPEG, 80, c);
        return Base64.encodeToString(c.toByteArray(), Base64.NO_WRAP);
    }
}
