package com.example.aziz.yordamchi;

import android.content.ContentValues;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.RadialGradient;
import android.graphics.Shader;
import android.media.MediaMetadataRetriever;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.MediaStore;
import android.text.SpannableString;
import android.text.Spanned;
import android.text.style.AbsoluteSizeSpan;
import android.text.style.BackgroundColorSpan;
import android.text.style.ForegroundColorSpan;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.media3.common.Effect;
import androidx.media3.common.MediaItem;
import androidx.media3.common.audio.AudioProcessor;
import androidx.media3.common.audio.ChannelMixingAudioProcessor;
import androidx.media3.common.audio.ChannelMixingMatrix;
import androidx.media3.effect.MatrixTransformation;
import androidx.media3.effect.OverlayEffect;
import androidx.media3.effect.OverlaySettings;
import androidx.media3.effect.Presentation;
import androidx.media3.effect.TextOverlay;
import androidx.media3.transformer.Composition;
import androidx.media3.transformer.EditedMediaItem;
import androidx.media3.transformer.EditedMediaItemSequence;
import androidx.media3.transformer.Effects;
import androidx.media3.transformer.ExportException;
import androidx.media3.transformer.ExportResult;
import androidx.media3.transformer.Transformer;

import com.google.common.collect.ImmutableList;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.OutputStream;
import java.util.ArrayList;
import java.util.List;

/** Rasm, video yoki faqat matndan 9:16 video: harakatli kadr, subtitr, ovoz va musiqa. */
public class Video extends Oyna {
    private final List<Uri> kliplar = new ArrayList<>();
    private Uri musiqa, tayyor;
    private EditText yozuv;
    private int uslub;   // 0: anime chizadi, 1: internetdan foto, 2: oddiy fon
    private int soniya, ovozTuri;   // 0 soniya: avtomatik; ovozTuri 3: ovozsiz
    private TextView holat;
    private Button ulash;
    private Transformer ishchi;
    private boolean band;
    private Ovoz ovoz;
    private LinearLayout qator;
    private android.widget.HorizontalScrollView qatorOrni;
    private android.widget.VideoView korish;

    @Override protected void onCreate(Bundle b) {
        super.onCreate(b);
        yasa("🎬 Video yasash");
        ovoz = new Ovoz(this);
        holat = pufak("Rasm yoki videolarni tanlang va matn yozing. Rasm bo'lmasa ham, matndan o'zim kadr chizaman.", false);
        tugma(ich, "🖼 Rasm va videolarni tanlash", () -> tanla("*/*", 1, true));
        qatorOrni = new android.widget.HorizontalScrollView(this);
        qator = new LinearLayout(this);
        qatorOrni.addView(qator);
        qatorOrni.setVisibility(android.view.View.GONE);
        ich.addView(qatorOrni);
        tugma(ich, "🎵 Musiqa tanlash (ixtiyoriy)", () -> tanla("audio/*", 2, false));
        yozuv = maydon(ich, "Matn: har bir gap bitta kadrga yoziladi");
        yozuv.setMinLines(3);
        android.widget.Switch chiz = new android.widget.Switch(this);
        chiz.setText("🎨 O'zi anime rasm chizsin");
        chiz.setTextColor(Color.WHITE);
        chiz.setTextSize(15);
        chiz.setPadding(0, 16, 0, 16);
        ich.addView(chiz);
        LinearLayout boshqa = new LinearLayout(this);
        boshqa.setOrientation(LinearLayout.VERTICAL);
        ich.addView(boshqa);
        LinearLayout asosiy = ich;
        ich = boshqa;
        final int[] fon = {1};
        tanlov("Unda rasm qayerdan olinsin", new String[]{"Internetdan foto", "Oddiy fon"}, i -> { fon[0] = i + 1; uslub = i + 1; });
        ich = asosiy;
        chiz.setOnCheckedChangeListener((v, yoniq) -> {
            uslub = yoniq ? 0 : fon[0];
            boshqa.setVisibility(yoniq ? android.view.View.GONE : android.view.View.VISIBLE);
            Ovoz.sozlama(this).edit().putBoolean("anime", yoniq).apply();
        });
        boolean anime = Ovoz.sozlama(this).getBoolean("anime", true);
        uslub = anime ? 0 : 1;
        chiz.setChecked(anime);
        boshqa.setVisibility(anime ? android.view.View.GONE : android.view.View.VISIBLE);
        tanlov("⏱ Video uzunligi", new String[]{"Avto", "15 s", "30 s", "60 s"}, i -> soniya = new int[]{0, 15, 30, 60}[i]);
        tanlov("🗣 Ovoz", new String[]{"Ayol", "Erkak", "Telefon", "Ovozsiz"}, i -> ovozTuri = i);
        tugma(ich, "✨ Yasash", this::boshla);
        ulash = tugma(ich, "📤 Instagramga ulashish", () -> Tahlil.ulash(this, tayyor));
        ulash.setEnabled(false);
        ulash.setAlpha(0.4f);
        korish = new android.widget.VideoView(this);
        korish.setVisibility(android.view.View.GONE);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, (int) (480 * getResources().getDisplayMetrics().density));
        lp.topMargin = 24;
        ich.addView(korish, lp);
        int sinov = getIntent().getIntExtra("sinov", 0);
        if (sinov > 0) holat.postDelayed(() -> new Thread(() -> {
            soniya = sinov == 1 ? 15 : 0;
            try {
                String m = sinov == 1 ? "Bu shaharda ikki aka-uka yashardi. Bir kuni ular qizil varrak uchirishdi. Tun tushdi." : "Salom, bu sinov videosi. Ikkinchi kadr ham bor! Uchinchi gap ancha uzunroq bo'lib, qatorga sig'maydi.";
                musiqa = Uri.fromFile(wav("musiqa.wav", 44100, 2, 2));
                if (sinov == 2) {
                    kliplar.add(Uri.fromFile(new File(getCacheDir(), "tayyor.mp4")).buildUpon().build());
                    File eski = new File(getCacheDir(), "klip.mp4");
                    new File(getCacheDir(), "tayyor.mp4").renameTo(eski);
                    kliplar.set(0, Uri.fromFile(eski));
                    kliplar.add(kadr(9));
                }
                band = true;
                File ov = wav("ovoz.wav", 24000, 1, 7);
                runOnUiThread(this::korsat);
                List<Uri> mm = tayyorla(m, sinov == 1 ? 0 : 2);
                runOnUiThread(() -> { try { yasash(m, ov, mm); } catch (Exception e) { android.util.Log.e("Video", "sinov", e); } });
            } catch (Exception e) { android.util.Log.e("Video", "sinov", e); }
        }).start(), 1500);
    }

    private File wav(String nom, int hz, int kanal, int sek) throws Exception {
        int n = hz * sek * kanal * 2;
        java.nio.ByteBuffer b = java.nio.ByteBuffer.allocate(44 + n).order(java.nio.ByteOrder.LITTLE_ENDIAN);
        b.put("RIFF".getBytes()).putInt(36 + n).put("WAVEfmt ".getBytes()).putInt(16).putShort((short) 1).putShort((short) kanal)
                .putInt(hz).putInt(hz * kanal * 2).putShort((short) (kanal * 2)).putShort((short) 16).put("data".getBytes()).putInt(n);
        for (int i = 0; i < hz * sek; i++) for (int k = 0; k < kanal; k++) b.putShort((short) (3000 * Math.sin(i * 440 * 6.283 / hz)));
        File f = new File(getCacheDir(), nom);
        try (FileOutputStream o = new FileOutputStream(f)) { o.write(b.array()); }
        return f;
    }

    /** tayyor videoni tugmalar ostida ko'rsatadi */
    private void korsatVideo() {
        korish.setVisibility(android.view.View.VISIBLE);
        android.widget.MediaController m = new android.widget.MediaController(this);
        m.setAnchorView(korish);
        korish.setMediaController(m);
        korish.setVideoURI(tayyor);
        korish.setOnPreparedListener(p -> {
            korish.start();
            korish.post(() -> korish.requestRectangleOnScreen(
                    new android.graphics.Rect(0, 0, korish.getWidth(), korish.getHeight()), false));
        });
    }

    /** tanlangan fayllar tartib raqami bilan; bosilsa bir o'rin oldinga, bosib turilsa o'chadi */
    private void korsat() {
        qator.removeAllViews();
        qatorOrni.setVisibility(kliplar.isEmpty() ? android.view.View.GONE : android.view.View.VISIBLE);
        int o = (int) (84 * getResources().getDisplayMetrics().density);
        for (int i = 0; i < kliplar.size(); i++) {
            final int n = i;
            android.widget.FrameLayout f = new android.widget.FrameLayout(this);
            android.widget.ImageView r = new android.widget.ImageView(this);
            r.setScaleType(android.widget.ImageView.ScaleType.CENTER_CROP);
            r.setBackgroundColor(0x33FFFFFF);
            f.addView(r, new android.widget.FrameLayout.LayoutParams(-1, -1));
            TextView t = new TextView(this);
            t.setText(" " + (i + 1) + " ");
            t.setTextColor(Color.WHITE);
            t.setTextSize(16);
            t.setBackgroundColor(0xCC6A4BD8);
            f.addView(t, new android.widget.FrameLayout.LayoutParams(-2, -2));
            f.setOnClickListener(v -> {
                if (n > 0) { java.util.Collections.swap(kliplar, n, n - 1); korsat(); }
            });
            f.setOnLongClickListener(v -> { kliplar.remove(n); korsat(); return true; });
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(o, o);
            lp.setMargins(0, 8, 12, 8);
            qator.addView(f, lp);
            Uri u = kliplar.get(i);
            new Thread(() -> {
                Bitmap b = kichik(u);
                runOnUiThread(() -> r.setImageBitmap(b));
            }).start();
        }
        holat.setText(kliplar.size() + " ta fayl tanlandi" + (musiqa != null ? ", musiqa bor" : "")
                + (kliplar.size() > 1 ? ". Rasmni bossangiz bir o'rin oldinga o'tadi, bosib tursangiz o'chadi." : ""));
    }

    private Bitmap kichik(Uri u) {
        try {
            if (Build.VERSION.SDK_INT >= 29 && "content".equals(u.getScheme()))
                return getContentResolver().loadThumbnail(u, new android.util.Size(256, 256), null);
            android.graphics.BitmapFactory.Options o = new android.graphics.BitmapFactory.Options();
            o.inSampleSize = 8;
            try (java.io.InputStream in = getContentResolver().openInputStream(u)) {
                return android.graphics.BitmapFactory.decodeStream(in, null, o);
            }
        } catch (Exception | OutOfMemoryError e) {
            return null;
        }
    }

    private interface Tanlandi { void tanla(int i); }

    /** bir qatorda turadigan tanlov tugmalari */
    private void tanlov(String nom, String[] nomlar, Tanlandi t) {
        TextView s = new TextView(this);
        s.setText(nom);
        s.setTextColor(0xFFB8C0E8);
        ich.addView(s);
        LinearLayout q = new LinearLayout(this);
        List<Button> l = new ArrayList<>();
        for (int i = 0; i < nomlar.length; i++) {
            final int n = i;
            Button b = new Button(this);
            b.setText(nomlar[i]);
            b.setAllCaps(false);
            b.setTextSize(13);
            b.setTextColor(Color.WHITE);
            b.setPadding(0, 0, 0, 0);
            b.setMinWidth(0);
            b.setMinimumWidth(0);
            b.setOnClickListener(v -> { belgila(l, n); t.tanla(n); });
            l.add(b);
            q.addView(b, new LinearLayout.LayoutParams(0, -2, 1f));
        }
        belgila(l, 0);
        ich.addView(q);
    }

    private static void belgila(List<Button> l, int n) {
        for (int i = 0; i < l.size(); i++) {
            android.graphics.drawable.GradientDrawable g = new android.graphics.drawable.GradientDrawable();
            g.setCornerRadius(40);
            g.setColor(i == n ? 0xFF6A4BD8 : 0x22FFFFFF);
            g.setStroke(i == n ? 3 : 1, i == n ? 0xFFFFFFFF : 0x44FFFFFF);
            l.get(i).setBackground(g);
        }
    }

    private void tanla(String tur, int kod, boolean kop) {
        Intent i = new Intent(Intent.ACTION_GET_CONTENT).setType(tur).addCategory(Intent.CATEGORY_OPENABLE)
                .putExtra(Intent.EXTRA_ALLOW_MULTIPLE, kop);
        if (kod == 1) i.putExtra(Intent.EXTRA_MIME_TYPES, new String[]{"image/*", "video/*"});
        if (kod == 1 && Build.VERSION.SDK_INT >= 33) {   // tanlash tartibini saqlaydigan galereya
            Intent g = new Intent(MediaStore.ACTION_PICK_IMAGES)
                    .putExtra(MediaStore.EXTRA_PICK_IMAGES_MAX, 30)
                    .putExtra("android.provider.extra.PICK_IMAGES_IN_ORDER", true);
            try { startActivityForResult(g, kod); return; }
            catch (Exception ignored) { }
        }
        try { startActivityForResult(i, kod); }
        catch (Exception e) { Toast.makeText(this, "Fayl tanlab bo'lmadi", Toast.LENGTH_SHORT).show(); }
    }

    @Override protected void onActivityResult(int kod, int natija, Intent d) {
        if (natija != RESULT_OK || d == null) return;
        List<Uri> l = Tahlil.uriler(d);
        if (l.isEmpty()) return;
        if (kod == 1) {   // yangi tanlanganlar oxiriga qo'shiladi
            for (Uri u : l) if (!kliplar.contains(u)) kliplar.add(u);
            korsat();
        } else {
            musiqa = l.get(0);
            holat.setText(kliplar.size() + " ta fayl tanlandi, musiqa bor");
        }
    }

    private void boshla() {
        String matn = yozuv.getText().toString().trim();
        if (kliplar.isEmpty() && matn.isEmpty()) { holat.setText("Rasm tanlang yoki matn yozing."); return; }
        if (band) return;
        band = true;
        holat.setText("Tayyorlanyapti…");
        eslatma = "";
        boolean kerak = ovozTuri < 3 && !matn.isEmpty();
        final int tur = ovozTuri;
        final int rasmUslubi = uslub;
        getWindow().addFlags(android.view.WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        new Thread(() -> {
            File o = kerak ? ovoz.faylga(matn, tur) : null;
            List<Uri> manba;
            try { manba = tayyorla(matn, rasmUslubi); }
            catch (Exception | OutOfMemoryError e) {
                runOnUiThread(() -> { band = false; holat.setText("Rasmni o'qib bo'lmadi."); });
                return;
            }
            runOnUiThread(() -> {
                if (isDestroyed()) return;
                try { yasash(matn, o, manba); }
                catch (Exception e) { band = false; holat.setText("Video yasalmadi: " + e.getMessage()); }
            });
        }).start();
    }

    private static List<String> gaplar(String matn) {
        List<String> l = new ArrayList<>();
        for (String s : matn.split("(?<=[.!?…])\\s+|\\n+")) if (!s.trim().isEmpty()) l.add(s.trim());
        return l;
    }

    private static String qatorlar(String s) {
        StringBuilder o = new StringBuilder();
        int uz = 0;
        for (String w : s.split("\\s+")) {
            if (uz > 0 && uz + w.length() > 24) { o.append(" \n "); uz = 0; }
            else if (uz > 0) { o.append(' '); uz++; }
            o.append(w);
            uz += w.length();
        }
        return o.toString();
    }

    /** rasmlarga yozuv oldindan chiziladi: har bir kadrda faqat o'z gapi turadi */
    private List<Uri> tayyorla(String matn, int rasmUslubi) throws Exception {
        List<String> gap = gaplar(matn);
        List<Uri> manba = new ArrayList<>(kliplar);
        if (manba.isEmpty()) {
            int soni = Math.min(12, gap.size());
            List<String> qism = new ArrayList<>();
            for (int i = 0; i < soni; i++) qism.add(yozuvi(gap, i, soni));
            if (rasmUslubi == 0) animeChiz(qism, manba);
            else {
                List<String> soz = rasmUslubi == 1 ? kalitSozlar(qism) : null;
                for (int i = 0; i < soni; i++) {
                    Uri r = null;
                    if (soz != null) {
                        holatga("Rasm qidirilyapti " + (i + 1) + "/" + soni + "…");
                        r = internetRasm(soz.get(i), i);
                        if (r == null) r = internetRasm(MAVZU[i % MAVZU.length], i);
                        if (r == null) eslatma = "\nBa'zi rasmlar topilmadi: internetni tekshiring." + eslatma;
                    }
                    manba.add(r != null ? r : kadr(i));
                }
            }
        }
        for (int i = 0; i < manba.size(); i++)
            if (rasmmi(manba.get(i))) manba.set(i, tayyorRasm(manba.get(i), i, yozuvi(gap, i, manba.size())));
        return manba;
    }

    /** rasm qidirishdagi muammo: tayyor yozuvda ko'rsatiladi */
    private volatile String eslatma = "";

    private static final String[] MAVZU = {"sunrise", "mountain", "road", "ocean", "forest", "sky", "city", "flowers"};
    private static final String[][] LUGAT = {
            {"dushanba|hafta|kalendar| oy|yil", "calendar"}, {"orzu|yulduz|tun", "starry sky"},
            {"natija|g'alaba|galaba|cho'qqi|maqsad", "mountain summit"}, {"qadam|yo'l|yol", "path"},
            {"bugun|tong|hozir", "sunrise"}, {"boshla|yugur|sport", "running"}, {"va'da|do'st|dost", "handshake"},
            {"izoh|yoz", "notebook"}, {"kitob|o'qi|bilim", "books"}, {"pul|boylik", "money"},
            {"vaqt|soat|kutma|kechik", "clock"}, {"ish|sharoit|mehnat", "workspace"}, {"oila|ona|ota", "family"},
            {"tog'|tog ", "mountain"}, {"dengiz|suv", "ocean"}, {"mushuk", "cat"}, {"it ", "dog"}, {"gul", "flowers"}};

    /** internetsiz taxmin: o'zbekcha so'zdan inglizcha mavzu */
    private static String mavzu(String gap, int n) {
        String g = " " + gap.toLowerCase().replaceAll("[\u2018\u2019\u02bb\u02bc`]", "'") + " ";
        for (String[] l : LUGAT)
            if (java.util.regex.Pattern.compile(l[0]).matcher(g).find()) return l[1];
        return MAVZU[n % MAVZU.length];
    }

    /** har bir gap uchun inglizcha qidiruv so'zi: Gemini, bo'lmasa lug'at */
    private List<String> kalitSozlar(List<String> gap) {
        List<String> natija = new ArrayList<>();
        for (int i = 0; i < gap.size(); i++) natija.add(mavzu(gap.get(i), i));
        String kalit = Ovoz.sozlama(this).getString("kalit", "");
        if (kalit.isEmpty()) return natija;
        StringBuilder q = new StringBuilder("For each numbered sentence give a short English photo search query "
                + "(1-2 words, a concrete visible thing). Answer only as numbered lines.");
        for (int i = 0; i < gap.size(); i++) q.append('\n').append(i + 1).append(". ").append(gap.get(i));
        String javob = Suhbat.erkin(kalit, "Faqat so'ralgan qatorlarni yoz.", new org.json.JSONArray(), q.toString(), null);
        java.util.regex.Matcher m = java.util.regex.Pattern.compile("(?m)^\\W*(\\d+)[.):]\\s*(.+)$").matcher(javob);
        int topildi = 0;
        while (m.find()) {
            int i = Integer.parseInt(m.group(1)) - 1;
            String soz = m.group(2).replaceAll("[*\"]", "").trim();
            if (i >= 0 && i < natija.size() && !soz.isEmpty()) { natija.set(i, soz); topildi++; }
        }
        if (topildi == 0) eslatma = "\nGemini: " + (javob.length() > 80 ? javob.substring(0, 80) : javob);
        return natija;
    }

    private static java.net.HttpURLConnection ulan(String manzil) throws Exception {
        java.net.HttpURLConnection u = (java.net.HttpURLConnection) new java.net.URL(manzil).openConnection();
        u.setConnectTimeout(6000);
        u.setReadTimeout(15000);
        u.setRequestProperty("User-Agent", "AIAziz/1.0 (https://github.com/abdurahmanovazizbek2925-boop/Aziz)");
        return u;
    }

    private static byte[] oqi(String manzil) throws Exception {
        try (java.io.InputStream in = ulan(manzil).getInputStream()) {
            java.io.ByteArrayOutputStream o = new java.io.ByteArrayOutputStream();
            byte[] b = new byte[1 << 16];
            for (int n; (n = in.read(b)) > 0; ) {
                o.write(b, 0, n);
                if (o.size() > 12_000_000) throw new java.io.IOException("katta");
            }
            return o.toByteArray();
        }
    }

    /** ochiq litsenziyali (CC0 / jamoat mulki) rasm: avval Openverse, bo'lmasa Wikimedia; topilmasa null */
    private Uri internetRasm(String soz, int n) {
        Uri u = saqlaRasm(openverse(soz), soz, n);
        return u != null ? u : saqlaRasm(wikimedia(soz), soz, n);
    }

    private List<String> openverse(String soz) {
        List<String> l = new ArrayList<>();
        try {
            org.json.JSONArray a = new org.json.JSONObject(new String(oqi(
                    "https://api.openverse.org/v1/images/?license=cc0,pdm&mature=false&page_size=5&q="
                            + Uri.encode(soz)), "UTF-8")).getJSONArray("results");
            for (int i = 0; i < a.length(); i++) l.add(a.getJSONObject(i).getString("url"));
        } catch (Exception e) {
            android.util.Log.e("Video", "rasm openverse " + soz + " " + e);
        }
        return l;
    }

    private List<String> wikimedia(String soz) {
        List<String> l = new ArrayList<>();
        try {
            org.json.JSONObject s = new org.json.JSONObject(new String(oqi(
                    "https://commons.wikimedia.org/w/api.php?action=query&format=json&generator=search&gsrnamespace=6"
                            + "&gsrlimit=30&prop=imageinfo&iiprop=url%7Cmime%7Cextmetadata&iiurlwidth=1280&gsrsearch="
                            + Uri.encode(soz + " filetype:bitmap")), "UTF-8"))
                    .getJSONObject("query").getJSONObject("pages");
            for (java.util.Iterator<String> it = s.keys(); it.hasNext(); ) {
                org.json.JSONObject i = s.getJSONObject(it.next()).getJSONArray("imageinfo").getJSONObject(0);
                org.json.JSONObject m = i.optJSONObject("extmetadata");
                org.json.JSONObject lic = m == null ? null : m.optJSONObject("LicenseShortName");
                String t = lic == null ? "" : lic.optString("value").toLowerCase();
                if ((t.contains("cc0") || t.contains("public domain")) && "image/jpeg".equals(i.optString("mime")))
                    l.add(i.optString("thumburl", i.optString("url")));
            }
        } catch (Exception e) {
            android.util.Log.e("Video", "rasm wikimedia " + soz + " " + e);
        }
        return l;
    }

    private Uri saqlaRasm(List<String> l, String soz, int n) {
        for (int k = 0; k < l.size() && k < 6; k++) {
            try {
                byte[] b = oqi(l.get((k + n) % l.size()));
                android.graphics.BitmapFactory.Options o = new android.graphics.BitmapFactory.Options();
                o.inJustDecodeBounds = true;
                android.graphics.BitmapFactory.decodeByteArray(b, 0, b.length, o);
                if (o.outWidth < 300) continue;
                File f = new File(getCacheDir(), "net" + n + ".jpg");
                try (FileOutputStream w = new FileOutputStream(f)) { w.write(b); }
                android.util.Log.i("Video", "rasm topildi " + soz);
                return Uri.fromFile(f);
            } catch (Exception ignored) { }
        }
        return null;
    }

    private void holatga(String m) { runOnUiThread(() -> holat.setText(m)); }

    /** har bir gap uchun sahna tavsifi (inglizcha): Gemini; bo'lmasa oddiy tarjima */
    private List<String> sahnalar(List<String> gap) {
        List<String> natija = new ArrayList<>(java.util.Collections.nCopies(gap.size(), ""));
        String kalit = Ovoz.sozlama(this).getString("kalit", "");
        int topildi = 0;
        if (!kalit.isEmpty()) {
            StringBuilder q = new StringBuilder("These Uzbek sentences are one story. First write one line starting with "
                    + "CHARACTERS: describing the recurring characters' look in English (age, hair, clothes colors). "
                    + "Then for each numbered sentence write one numbered line: what is visible in that scene, in English.");
            for (int i = 0; i < gap.size(); i++) q.append('\n').append(i + 1).append(". ").append(gap.get(i));
            String javob = Suhbat.erkin(kalit, "Faqat so'ralgan qatorlarni yoz.", new org.json.JSONArray(), q.toString(), null);
            java.util.regex.Matcher k = java.util.regex.Pattern.compile("CHARACTERS\\W*:\\s*(.+)").matcher(javob);
            String odam = k.find() ? k.group(1).replace("*", "").trim() + ". " : "";
            java.util.regex.Matcher m = java.util.regex.Pattern.compile("(?m)^\\W*(\\d+)[.):]\\s*(.+)$").matcher(javob);
            while (m.find()) {
                int i = Integer.parseInt(m.group(1)) - 1;
                if (i >= 0 && i < natija.size()) { natija.set(i, odam + m.group(2).replace("*", "").trim()); topildi++; }
            }
            if (topildi == 0) eslatma += "\nGemini: " + (javob.length() > 80 ? javob.substring(0, 80) : javob);
        }
        for (int i = 0; i < gap.size(); i++) if (natija.get(i).isEmpty()) natija.set(i, tarjima(gap.get(i)));
        return natija;
    }

    private String tarjima(String gap) {
        try {
            return new org.json.JSONObject(new String(oqi("https://api.mymemory.translated.net/get?langpair=uz%7Cen&q="
                    + Uri.encode(gap)), "UTF-8")).getJSONObject("responseData").getString("translatedText");
        } catch (Exception e) {
            return gap;
        }
    }

    /** bepul rasm chizuvchi xizmat (Pollinations): so'rovlar orasida kutish kerak */
    private void animeChiz(List<String> qism, List<Uri> manba) throws Exception {
        holatga("Sahnalar o'ylanyapti…");
        List<String> sahna = sahnalar(qism);
        int urug = 1 + new java.util.Random().nextInt(100000);
        long oxirgi = 0;
        int radEtdi = 0, xato = 0;
        for (int i = 0; i < sahna.size() && !isDestroyed(); i++) {
            holatga("Anime rasm chizilyapti " + (i + 1) + "/" + sahna.size() + "… (1-3 daqiqadan)");
            String tavsif = "anime illustration, highly detailed background, bright cinematic colors. " + sahna.get(i);
            Uri r = null;
            if (radEtdi < 2) {
                String manzil = "https://image.pollinations.ai/prompt/" + Uri.encode(tavsif + ", no text")
                        + "?width=576&height=1024&nologo=true&seed=" + urug;
                long kut = 16000 - (System.currentTimeMillis() - oxirgi);
                if (kut > 0) Thread.sleep(kut);
                r = chizilgan(manzil, i);
                oxirgi = System.currentTimeMillis();
                radEtdi = r == null ? radEtdi + 1 : 0;
            }
            // birinchisi rad etsa, ko'ngillilar tarmog'i (AI Horde) chizadi
            if (r == null && xato < 2) {
                r = horde(tavsif, urug, i);
                xato = r == null ? xato + 1 : 0;
            }
            if (r == null) eslatma = "\nBa'zi rasmlar chizilmadi: rasm xizmati band, keyinroq urining." + eslatma;
            manba.add(r != null ? r : kadr(i));
        }
    }

    private org.json.JSONObject hordeSorov(String yol, org.json.JSONObject tana) throws Exception {
        java.net.HttpURLConnection u = ulan("https://aihorde.net/api/v2/generate/" + yol);
        u.setRequestProperty("apikey", "0000000000");   // hamma uchun ochiq, ro'yxatsiz kalit
        u.setRequestProperty("Client-Agent", "AIAziz:1.0:github.com/abdurahmanovazizbek2925-boop");
        if (tana != null) {
            u.setDoOutput(true);
            u.setRequestProperty("Content-Type", "application/json");
            u.getOutputStream().write(tana.toString().getBytes("UTF-8"));
        }
        if (u.getResponseCode() >= 300) throw new java.io.IOException("horde " + u.getResponseCode());
        try (java.io.InputStream in = u.getInputStream()) {
            java.io.ByteArrayOutputStream o = new java.io.ByteArrayOutputStream();
            byte[] b = new byte[4096];
            for (int n; (n = in.read(b)) > 0; ) o.write(b, 0, n);
            return new org.json.JSONObject(o.toString("UTF-8"));
        }
    }

    private Uri horde(String tavsif, int urug, int n) {
        try {
            org.json.JSONObject tana = new org.json.JSONObject()
                    .put("prompt", tavsif + " ### nsfw, text, watermark, lowres, blurry, bad anatomy")
                    .put("params", new org.json.JSONObject().put("width", 448).put("height", 704).put("steps", 25)
                            .put("cfg_scale", 7).put("sampler_name", "k_euler_a").put("seed", String.valueOf(urug)))
                    .put("models", new org.json.JSONArray().put("Anything v5").put("Anything Diffusion")
                            .put("MeinaMix").put("Deliberate"))
                    .put("nsfw", false).put("censor_nsfw", true).put("r2", true);
            String id = hordeSorov("async", tana).getString("id");
            long muddat = System.currentTimeMillis() + 180000;
            while (System.currentTimeMillis() < muddat && !isDestroyed()) {
                Thread.sleep(6000);
                org.json.JSONObject h = hordeSorov("check/" + id, null);
                if (h.optBoolean("faulted") || !h.optBoolean("is_possible", true)) break;
                if (!h.optBoolean("done")) continue;
                org.json.JSONObject g = hordeSorov("status/" + id, null).getJSONArray("generations").getJSONObject(0);
                if (g.optBoolean("censored")) break;
                byte[] b = oqi(g.getString("img"));
                if (android.graphics.BitmapFactory.decodeByteArray(b, 0, b.length) == null) break;
                File f = new File(getCacheDir(), "anime" + n + ".jpg");
                try (FileOutputStream w = new FileOutputStream(f)) { w.write(b); }
                android.util.Log.i("Video", "rasm horde " + n);
                return Uri.fromFile(f);
            }
            android.util.Log.e("Video", "rasm horde vaqt yoki rad");
        } catch (Exception e) {
            android.util.Log.e("Video", "rasm horde " + e);
        }
        return null;
    }

    private Uri chizilgan(String manzil, int n) {
        try {
            java.net.HttpURLConnection u = ulan(manzil);
            u.setReadTimeout(90000);
            int kod = u.getResponseCode();
            if (kod != 200) { android.util.Log.e("Video", "rasm chizish " + kod); return null; }
            File f = new File(getCacheDir(), "anime" + n + ".jpg");
            try (java.io.InputStream in = u.getInputStream(); FileOutputStream w = new FileOutputStream(f)) {
                byte[] b = new byte[1 << 16];
                for (int k; (k = in.read(b)) > 0; ) w.write(b, 0, k);
            }
            if (android.graphics.BitmapFactory.decodeFile(f.getAbsolutePath()) == null) return null;
            android.util.Log.i("Video", "rasm chizildi " + n);
            return Uri.fromFile(f);
        } catch (Exception e) {
            android.util.Log.e("Video", "rasm chizish " + e);
            return null;
        }
    }

    /** gaplar kadrlarga teng bo'linadi */
    private static String yozuvi(List<String> gap, int i, int soni) {
        if (gap.isEmpty()) return "";
        int bosh = i * gap.size() / soni, oxir = Math.max(bosh + 1, (i + 1) * gap.size() / soni);
        return String.join(" ", gap.subList(bosh, oxir));
    }

    private Bitmap och(Uri u) throws Exception {
        if (Build.VERSION.SDK_INT >= 28) {
            android.graphics.ImageDecoder.Source m = "file".equals(u.getScheme())
                    ? android.graphics.ImageDecoder.createSource(new File(u.getPath()))
                    : android.graphics.ImageDecoder.createSource(getContentResolver(), u);
            return android.graphics.ImageDecoder.decodeBitmap(m, (d, info, src) -> {
                d.setAllocator(android.graphics.ImageDecoder.ALLOCATOR_SOFTWARE);
                int w = info.getSize().getWidth(), h = info.getSize().getHeight();
                float k = Math.max(720f / w, 1280f / h);
                if (k < 1) d.setTargetSize(Math.round(w * k), Math.round(h * k));
            });
        }
        android.graphics.BitmapFactory.Options t = new android.graphics.BitmapFactory.Options();
        t.inSampleSize = 2;
        try (java.io.InputStream in = getContentResolver().openInputStream(u)) {
            Bitmap b = android.graphics.BitmapFactory.decodeStream(in, null, t);
            if (b == null) throw new java.io.IOException("rasm");
            return b;
        }
    }

    /** 720x1280 kadr: rasm markazdan qirqiladi, yozuv chetlardan uzoqroqqa chiziladi */
    private Uri tayyorRasm(Uri u, int n, String matn) throws Exception {
        Bitmap asl = och(u);
        Bitmap b = Bitmap.createBitmap(720, 1280, Bitmap.Config.ARGB_8888);
        Canvas c = new Canvas(b);
        float k = Math.max(720f / asl.getWidth(), 1280f / asl.getHeight());
        float w = asl.getWidth() * k, h = asl.getHeight() * k;
        c.drawBitmap(asl, null, new android.graphics.RectF((720 - w) / 2, (1280 - h) / 2,
                (720 + w) / 2, (1280 + h) / 2), new Paint(Paint.FILTER_BITMAP_FLAG));
        if (!matn.isEmpty()) {
            android.text.TextPaint p = new android.text.TextPaint(Paint.ANTI_ALIAS_FLAG);
            p.setColor(Color.WHITE);
            p.setFakeBoldText(true);
            android.text.StaticLayout l;
            float olcham = 48;
            do {
                p.setTextSize(olcham);
                l = android.text.StaticLayout.Builder.obtain(matn, 0, matn.length(), p, 520)
                        .setAlignment(android.text.Layout.Alignment.ALIGN_CENTER).build();
                olcham -= 4;
            } while (l.getHeight() > 420 && olcham > 20);
            float y = Math.min(950, 1100 - l.getHeight());
            c.save();
            c.translate(100, y);
            p.setStyle(Paint.Style.STROKE);
            p.setStrokeWidth(10);
            p.setStrokeJoin(Paint.Join.ROUND);
            p.setColor(Color.BLACK);
            l.draw(c);
            p.setStyle(Paint.Style.FILL);
            p.setColor(Color.WHITE);
            l.draw(c);
            c.restore();
        }
        File f = new File(getCacheDir(), "tayyor_kadr" + n + ".jpg");
        try (FileOutputStream o = new FileOutputStream(f)) { b.compress(Bitmap.CompressFormat.JPEG, 92, o); }
        return Uri.fromFile(f);
    }

    private long davomiylik(File f) {
        MediaMetadataRetriever r = new MediaMetadataRetriever();
        try {
            r.setDataSource(f.getAbsolutePath());
            return Long.parseLong(r.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION));
        } catch (Exception e) {
            return 0;
        } finally {
            try { r.release(); } catch (Exception ignored) { }
        }
    }

    /** matn uchun rangli fon (rasm tanlanmaganda) */
    private Uri kadr(int n) throws Exception {
        int[][] r = {{0xFF1B1464, 0xFF6A1B9A}, {0xFF004D61, 0xFF1A237E}, {0xFF4A148C, 0xFFAD1457}, {0xFF0D3B2E, 0xFF01579B}};
        Bitmap b = Bitmap.createBitmap(720, 1280, Bitmap.Config.ARGB_8888);
        Canvas c = new Canvas(b);
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        p.setShader(new LinearGradient(0, 0, 720, 1280, r[n % 4][0], r[n % 4][1], Shader.TileMode.CLAMP));
        c.drawPaint(p);
        java.util.Random t = new java.util.Random(n * 31 + 5);
        for (int i = 0; i < 14; i++) {   // hajmli sharlar
            float x = t.nextInt(720), y = t.nextInt(1280), q = 30 + t.nextInt(110);
            p.setShader(new RadialGradient(x - q / 3, y - q / 3, q * 1.4f,
                    new int[]{0x99FFFFFF, 0x3355AAFF, 0x00000000}, null, Shader.TileMode.CLAMP));
            c.drawCircle(x, y, q, p);
        }
        File f = new File(getCacheDir(), "kadr" + n + ".jpg");
        try (FileOutputStream o = new FileOutputStream(f)) { b.compress(Bitmap.CompressFormat.JPEG, 90, o); }
        return Uri.fromFile(f);
    }

    private boolean rasmmi(Uri u) {
        String t = !"file".equals(u.getScheme()) ? getContentResolver().getType(u)
                : String.valueOf(u.getPath()).endsWith(".jpg") ? "image/jpeg" : "video/mp4";
        return t != null && t.startsWith("image");
    }

    /** sekin yaqinlashib, biroz suriladigan "3D" harakat */
    private MatrixTransformation harakat(long ms, int n) {
        long[] t0 = {Long.MIN_VALUE};
        return t -> {
            if (t0[0] == Long.MIN_VALUE || t < t0[0]) t0[0] = t;
            float p = Math.min(1f, (t - t0[0]) / (ms * 1000f));
            float k = n % 2 == 0 ? 1f + 0.15f * p : 1.15f - 0.15f * p;
            Matrix m = new Matrix();
            m.setScale(k, k);
            m.postTranslate((n % 3 - 1) * 0.05f * p, 0);
            return m;
        };
    }

    private static Effects effektlar(List<Effect> video, float balandlik) {
        List<AudioProcessor> a = new ArrayList<>();
        if (balandlik < 1f) {
            ChannelMixingAudioProcessor p = new ChannelMixingAudioProcessor();
            for (int k = 1; k <= 2; k++) p.putChannelMixingMatrix(ChannelMixingMatrix.create(k, k).scaleBy(balandlik));
            a.add(p);
        }
        return new Effects(a, video);
    }

    private void yasash(String matn, File ovozFayl, List<Uri> manba) throws Exception {
        yasash(matn, ovozFayl, manba, 720);
    }

    private void yasash(String matn, File ovozFayl, List<Uri> manba, int en) throws Exception {
        List<String> gap = gaplar(matn);
        long ovozMs = ovozFayl == null ? 0 : davomiylik(ovozFayl);
        long jami = Math.max(soniya * 1000L, ovozMs > 0 ? ovozMs + 600 : 0);
        long rasmMs = jami > 0 ? Math.max(1500, jami / manba.size()) : 3500;
        List<EditedMediaItem> qator = new ArrayList<>();
        for (int i = 0; i < manba.size(); i++) {
            Uri u = manba.get(i);
            boolean rasm = rasmmi(u);
            List<Effect> e = new ArrayList<>();
            e.add(Presentation.createForWidthAndHeight(en, en * 16 / 9,
                    rasm ? Presentation.LAYOUT_SCALE_TO_FIT_WITH_CROP : Presentation.LAYOUT_SCALE_TO_FIT));
            if (rasm) e.add(harakat(rasmMs, i));
            if (!rasm && !gap.isEmpty()) {
                SpannableString s = new SpannableString(" " + qatorlar(yozuvi(gap, i, manba.size())) + " ");
                for (Object o : new Object[]{new AbsoluteSizeSpan(44), new ForegroundColorSpan(Color.WHITE), new BackgroundColorSpan(0xAA000000)})
                    s.setSpan(o, 0, s.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
                e.add(new OverlayEffect(ImmutableList.of(TextOverlay.createStaticTextOverlay(s,
                        new OverlaySettings.Builder().setBackgroundFrameAnchor(0f, -0.55f).build()))));
            }
            MediaItem.Builder m = new MediaItem.Builder().setUri(u);
            if (rasm) m.setImageDurationMs(rasmMs);
            EditedMediaItem.Builder b = new EditedMediaItem.Builder(m.build()).setEffects(effektlar(e, 1f));
            if (rasm) b.setDurationUs(rasmMs * 1000).setFrameRate(30);
            else b.setRemoveAudio(musiqa != null || ovozFayl != null);
            qator.add(b.build());
        }
        List<EditedMediaItemSequence> ketma = new ArrayList<>();
        ketma.add(new EditedMediaItemSequence(qator));
        if (ovozFayl != null) ketma.add(new EditedMediaItemSequence(ImmutableList.of(
                new EditedMediaItem.Builder(MediaItem.fromUri(Uri.fromFile(ovozFayl))).build())));
        if (musiqa != null) ketma.add(new EditedMediaItemSequence(ImmutableList.of(
                new EditedMediaItem.Builder(MediaItem.fromUri(musiqa)).setRemoveVideo(true)
                        .setEffects(effektlar(new ArrayList<>(), ovozFayl != null ? 0.25f : 1f)).build()), true));
        Composition c = new Composition.Builder(ketma).experimentalSetForceAudioTrack(true).build();
        File fayl = new File(getCacheDir(), "tayyor.mp4");
        ishchi = new Transformer.Builder(this).addListener(new Transformer.Listener() {
            @Override public void onCompleted(Composition comp, ExportResult r) { ishchi = null; band = false; saqla(fayl); }
            @Override public void onError(Composition comp, ExportResult r, ExportException e) {
                ishchi = null;
                android.util.Log.e("Video", "eksport " + en, e);
                if (en == 720) {
                    holat.setText("Qayta urinyapman…");
                    holat.postDelayed(() -> {
                        if (isDestroyed()) return;
                        try { yasash(matn, ovozFayl, manba, 540); }
                        catch (Exception x) { band = false; holat.setText("Video yasalmadi."); }
                    }, 1500);
                    return;
                }
                band = false;
                holat.setText("Video yasalmadi: " + e.getErrorCodeName());
            }
        }).build();
        holat.setText("Yasalyapti… oynani yopmang." + (ovozTuri < 3 && !matn.isEmpty() && ovozFayl == null
                ? " (Ovoz chiqmadi: kalit yoki internetni tekshiring.)" : ""));
        ishchi.start(c, fayl.getAbsolutePath());
    }

    private void saqla(File fayl) {
        if (Build.VERSION.SDK_INT < 29) { holat.setText("Galereyaga saqlash uchun Android 10+ kerak."); return; }
        try {
            ContentValues v = new ContentValues();
            v.put(MediaStore.Video.Media.DISPLAY_NAME, "Aziz_" + System.currentTimeMillis() + ".mp4");
            v.put(MediaStore.Video.Media.MIME_TYPE, "video/mp4");
            v.put(MediaStore.Video.Media.RELATIVE_PATH, "Movies/AI Aziz");
            Uri u = getContentResolver().insert(MediaStore.Video.Media.EXTERNAL_CONTENT_URI, v);
            try (OutputStream o = getContentResolver().openOutputStream(u); FileInputStream i = new FileInputStream(fayl)) {
                byte[] b = new byte[1 << 16];
                for (int n; (n = i.read(b)) > 0; ) o.write(b, 0, n);
            }
            tayyor = u;
            ulash.setEnabled(true);
            ulash.setAlpha(1f);
            holat.setText("Tayyor ✅ Galereyada: Movies / AI Aziz" + eslatma);
                korsatVideo();
            android.util.Log.i("Video", "tayyor " + fayl.length());
        } catch (Exception e) { holat.setText("Saqlab bo'lmadi."); }
    }

    @Override protected void onDestroy() {
        if (ishchi != null) ishchi.cancel();
        ovoz.yop();
        super.onDestroy();
    }
}
