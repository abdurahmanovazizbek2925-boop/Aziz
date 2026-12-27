package com.example.aziz.yordamchi;

import android.Manifest;
import android.app.Activity;
import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.content.res.AssetFileDescriptor;
import android.database.Cursor;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.media.MediaPlayer;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.provider.ContactsContract;
import android.provider.MediaStore;
import android.provider.Settings;
import android.speech.RecognitionListener;
import android.speech.RecognizerIntent;
import android.speech.SpeechRecognizer;
import android.telephony.SmsManager;
import android.view.Gravity;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class MainActivity extends Activity implements RecognitionListener {
    static MainActivity ochiq;
    private boolean panel;
    private final Runnable yopish = () -> finish();

    // ovoz fayllari (assets/sN.mp3)
    private static final int LABBAY = 0, BAJARAMAN = 1, QONGIROQ = 2, NIMA_YOZAY = 3, YUBORAYMI = 4,
            YUBORILDI = 5, BEKOR = 6, TOPILMADI = 7, QAYSI = 8, OCHYAPMAN = 9;

    private enum Holat { BUYRUQ, SMS_MATNI, SMS_TASDIQ, TANLASH }

    private static class Aloqa {
        final String nom, raqam;
        double ball;
        Aloqa(String nom, String raqam) { this.nom = nom; this.raqam = raqam; }
    }

    private Shar shar;
    private TextView holatYozuvi, javob;
    private LinearLayout tugmalar;
    private EditText kirit;
    private SpeechRecognizer tanigich;
    private MediaPlayer ovoz;
    private final Handler h = new Handler(Looper.getMainLooper());
    private Holat holat = Holat.BUYRUQ;
    private List<Aloqa> variantlar = new ArrayList<>();
    private boolean smsUchun;
    private Aloqa smsKimga;
    private String smsMatni;
    private BroadcastReceiver smsNatija;

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        ochiq = this;
        panel = this instanceof PanelActivity;
        if (panel) yasaPanel(); else yasaEkran();
        ArrayList<String> kerak = new ArrayList<>();
        for (String r : new String[]{Manifest.permission.RECORD_AUDIO, Manifest.permission.READ_CONTACTS,
                Manifest.permission.CALL_PHONE, Manifest.permission.SEND_SMS})
            if (!ruxsat(r)) kerak.add(r);
        if (!kerak.isEmpty()) requestPermissions(kerak.toArray(new String[0]), 1);

        smsNatija = new BroadcastReceiver() {
            @Override public void onReceive(Context c, Intent i) {
                if (getResultCode() == Activity.RESULT_OK) ayt("SMS yuborildi ✅", YUBORILDI, () -> tugadi(1200));
                else ayt("SMS yuborilmadi. Balans va tarmoqni tekshiring.", -1, () -> tugadi(5000));
            }
        };
        IntentFilter f = new IntentFilter("sms_ketdi");
        if (Build.VERSION.SDK_INT >= 33) registerReceiver(smsNatija, f, Context.RECEIVER_NOT_EXPORTED);
        else registerReceiver(smsNatija, f);

        if (getIntent().getBooleanExtra("tingla", false)) h.postDelayed(this::boshla, 120);
    }

    @Override
    protected void onNewIntent(Intent i) {
        super.onNewIntent(i);
        if (i.getBooleanExtra("tingla", false)) h.post(this::boshla);
    }

    private boolean ruxsat(String r) { return checkSelfPermission(r) == PackageManager.PERMISSION_GRANTED; }

    private int dp(int v) { return (int) (v * getResources().getDisplayMetrics().density); }

    private Button tugma(String matn, int rang, View.OnClickListener l) {
        Button b = new Button(this);
        b.setText(matn);
        b.setAllCaps(false);
        b.setTextColor(Color.WHITE);
        b.setTextSize(16);
        GradientDrawable g = new GradientDrawable();
        g.setColor(rang);
        g.setCornerRadius(dp(26));
        b.setBackground(g);
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-1, dp(52));
        p.topMargin = dp(8);
        b.setLayoutParams(p);
        b.setOnClickListener(l);
        return b;
    }

    private void yasaEkran() {
        LinearLayout asos = new LinearLayout(this);
        asos.setOrientation(LinearLayout.VERTICAL);
        asos.setBackgroundColor(Color.rgb(8, 10, 26));
        asos.setPadding(dp(16), dp(36), dp(16), dp(16));

        TextView sarlavha = new TextView(this);
        sarlavha.setText("AI Aziz");
        sarlavha.setTextColor(Color.WHITE);
        sarlavha.setTextSize(26);
        sarlavha.setGravity(Gravity.CENTER);
        asos.addView(sarlavha);

        shar = new Shar(this);
        shar.setOnClickListener(v -> boshla());
        asos.addView(shar, new LinearLayout.LayoutParams(-1, 0, 1.2f));

        holatYozuvi = new TextView(this);
        holatYozuvi.setTextColor(Color.rgb(140, 170, 255));
        holatYozuvi.setTextSize(15);
        holatYozuvi.setGravity(Gravity.CENTER);
        holatYozuvi.setText("Sharni bosing va gapiring");
        asos.addView(holatYozuvi);

        ScrollView s = new ScrollView(this);
        LinearLayout ich = new LinearLayout(this);
        ich.setOrientation(LinearLayout.VERTICAL);
        javob = new TextView(this);
        javob.setTextColor(Color.WHITE);
        javob.setTextSize(19);
        javob.setGravity(Gravity.CENTER);
        javob.setPadding(0, dp(10), 0, dp(6));
        javob.setText("Masalan:\n«Instagramni och»\n«Aliga telefon qil»\n«Oxiri 45 67 raqamga telefon qil»\n«Aliga sms yoz»");
        ich.addView(javob);
        tugmalar = new LinearLayout(this);
        tugmalar.setOrientation(LinearLayout.VERTICAL);
        ich.addView(tugmalar);
        s.addView(ich);
        asos.addView(s, new LinearLayout.LayoutParams(-1, 0, 1f));

        kirit = new EditText(this);
        kirit.setHint("yoki shu yerga yozing…");
        kirit.setTextColor(Color.WHITE);
        kirit.setHintTextColor(Color.GRAY);
        kirit.setSingleLine(true);
        kirit.setImeOptions(EditorInfo.IME_ACTION_SEND);
        kirit.setOnEditorActionListener((v, id, e) -> {
            String t = kirit.getText().toString().trim();
            if (!t.isEmpty()) {
                kirit.setText("");
                toxtat();
                qabul(Collections.singletonList(t));
            }
            return true;
        });
        asos.addView(kirit);
        asos.addView(tugma("Ovoz tugmalarini yoqish", Color.rgb(45, 55, 110),
                v -> startActivity(new Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))));
        setContentView(asos);
    }

    /** kichik panel: ekranning pastida, ortdagi ilova ko'rinib turadi */
    private void yasaPanel() {
        android.view.Window w = getWindow();
        w.setGravity(Gravity.BOTTOM);
        w.addFlags(android.view.WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL);

        LinearLayout asos = new LinearLayout(this);
        asos.setOrientation(LinearLayout.VERTICAL);
        asos.setPadding(dp(14), dp(10), dp(14), dp(14));
        GradientDrawable g = new GradientDrawable();
        g.setColor(Color.rgb(8, 10, 26));
        g.setCornerRadii(new float[]{dp(28), dp(28), dp(28), dp(28), 0, 0, 0, 0});
        asos.setBackground(g);

        LinearLayout qator = new LinearLayout(this);
        qator.setGravity(Gravity.CENTER_VERTICAL);
        shar = new Shar(this);
        shar.setOnClickListener(v -> qaytaTingla());
        qator.addView(shar, new LinearLayout.LayoutParams(dp(96), dp(96)));
        LinearLayout yozuv = new LinearLayout(this);
        yozuv.setOrientation(LinearLayout.VERTICAL);
        yozuv.setPadding(dp(12), 0, dp(8), 0);
        holatYozuvi = new TextView(this);
        holatYozuvi.setTextColor(Color.rgb(140, 170, 255));
        holatYozuvi.setTextSize(13);
        yozuv.addView(holatYozuvi);
        javob = new TextView(this);
        javob.setTextColor(Color.WHITE);
        javob.setTextSize(17);
        yozuv.addView(javob);
        qator.addView(yozuv, new LinearLayout.LayoutParams(0, -2, 1f));
        TextView x = new TextView(this);
        x.setText("✕");
        x.setTextColor(Color.GRAY);
        x.setTextSize(22);
        x.setPadding(dp(10), dp(10), dp(6), dp(10));
        x.setOnClickListener(v -> finish());
        qator.addView(x);
        asos.addView(qator);

        tugmalar = new LinearLayout(this);
        tugmalar.setOrientation(LinearLayout.VERTICAL);
        ScrollView s = new ScrollView(this) {
            @Override protected void onMeasure(int wm, int hm) {
                super.onMeasure(wm, View.MeasureSpec.makeMeasureSpec(dp(300), View.MeasureSpec.AT_MOST));
            }
        };
        s.addView(tugmalar);
        asos.addView(s);
        setContentView(asos, new android.view.ViewGroup.LayoutParams(-1, -2));
        w.setLayout(-1, -2);
    }

    /** panel ish bitgach o'zi yopiladi */
    private void tugadi(int ms) {
        if (!panel) return;
        h.removeCallbacks(yopish);
        h.postDelayed(yopish, ms);
    }

    private void qaytaTingla() {
        if (holat == Holat.BUYRUQ) { boshla(); return; }
        h.removeCallbacks(yopish);
        tugatOvoz();
        tingla();
    }

    /** ishni darhol bajaradi, ovoz yonma-yon eshitiladi */
    private void bajar(String matn, int raqam, Runnable ish) {
        ayt(matn, raqam, () -> tugadi(300));
        ish.run();
    }

    private void rang(float r, float g, float b) { shar.rang = new float[]{r, g, b}; }

    /** ekranga yozadi, ovoz chiqaradi, tugagach keyingi ishni qiladi */
    private void ayt(String matn, int raqam, Runnable keyin) {
        javob.setText(matn);
        tugatOvoz();
        rang(0.8f, 0.35f, 1f);
        Runnable oxiri = () -> {
            shar.kuch = 0;
            rang(0.3f, 0.6f, 1f);
            if (keyin != null) keyin.run();
        };
        if (raqam < 0) { oxiri.run(); return; }
        try (AssetFileDescriptor f = getAssets().openFd("s" + raqam + ".mp3")) {
            ovoz = new MediaPlayer();
            ovoz.setDataSource(f.getFileDescriptor(), f.getStartOffset(), f.getLength());
            ovoz.setOnCompletionListener(m -> oxiri.run());
            ovoz.prepare();
            shar.kuch = 0.45f;
            ovoz.start();
        } catch (Exception e) {
            oxiri.run();
        }
    }

    private void tugatOvoz() {
        if (ovoz != null) { ovoz.release(); ovoz = null; }
    }

    private void boshla() {
        if (isFinishing()) return;
        if (!ruxsat(Manifest.permission.RECORD_AUDIO)) {
            requestPermissions(new String[]{Manifest.permission.RECORD_AUDIO}, 1);
            return;
        }
        toxtat();
        holat = Holat.BUYRUQ;
        tugmalar.removeAllViews();
        javob.setText("Gapiring");
        android.os.Vibrator v = (android.os.Vibrator) getSystemService(VIBRATOR_SERVICE);
        if (v != null) v.vibrate(40);
        tingla();
    }

    private void toxtat() {
        h.removeCallbacksAndMessages(null);
        tugatOvoz();
        if (tanigich != null) { tanigich.destroy(); tanigich = null; }
        shar.kuch = 0;
    }

    private void tingla() {
        if (!SpeechRecognizer.isRecognitionAvailable(this)) {
            holatYozuvi.setText("Ovoz tanish yo'q. Google ilovasini o'rnating yoki yozib yuboring.");
            return;
        }
        if (tanigich != null) tanigich.destroy();
        tanigich = SpeechRecognizer.createSpeechRecognizer(this);
        tanigich.setRecognitionListener(this);
        Intent i = new Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH);
        i.putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM);
        i.putExtra(RecognizerIntent.EXTRA_LANGUAGE, "uz-UZ");
        i.putExtra(RecognizerIntent.EXTRA_LANGUAGE_PREFERENCE, "uz-UZ");
        i.putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 5);
        i.putExtra(RecognizerIntent.EXTRA_SPEECH_INPUT_COMPLETE_SILENCE_LENGTH_MILLIS, 600L);
        i.putExtra(RecognizerIntent.EXTRA_SPEECH_INPUT_POSSIBLY_COMPLETE_SILENCE_LENGTH_MILLIS, 600L);
        tanigich.startListening(i);
        holatYozuvi.setText("Tinglayapman…");
        rang(0.2f, 1f, 0.7f);
    }

    @Override public void onResults(Bundle r) {
        ArrayList<String> l = r.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION);
        shar.kuch = 0;
        holatYozuvi.setText("Sharni bosing va gapiring");
        rang(0.3f, 0.6f, 1f);
        if (l != null && !l.isEmpty()) qabul(l);
    }
    @Override public void onError(int e) {
        shar.kuch = 0;
        rang(0.3f, 0.6f, 1f);
        if (e == SpeechRecognizer.ERROR_NETWORK || e == SpeechRecognizer.ERROR_NETWORK_TIMEOUT)
            holatYozuvi.setText("Internet kerak. Ulanib, sharni bosing.");
        else holatYozuvi.setText("Eshitmadim (" + e + "). Sharni bosib qayta ayting.");
        tugadi(6000);
    }
    @Override public void onRmsChanged(float db) { shar.kuch = Math.max(0, Math.min(1, db / 10f)); }
    @Override public void onReadyForSpeech(Bundle b) { }
    @Override public void onBeginningOfSpeech() { }
    @Override public void onBufferReceived(byte[] b) { }
    @Override public void onEndOfSpeech() { holatYozuvi.setText("O'ylayapman…"); }
    @Override public void onPartialResults(Bundle b) { }
    @Override public void onEvent(int t, Bundle b) { }

    // ---------------- buyruqlar ----------------

    private void qabul(List<String> l) {
        String asl = l.get(0);
        String t = Matn.toza(asl);
        holatYozuvi.setText("Siz: " + asl);
        h.removeCallbacks(yopish);
        if (t.matches("(.* )?(bekor|bekor qil|toxta)( .*)?") && holat != Holat.SMS_MATNI) { bekor(); return; }
        switch (holat) {
            case SMS_MATNI:
                if (t.equals("bekor") || t.equals("bekor qil")) { bekor(); return; }
                smsMatni = asl;
                tasdiqSora();
                return;
            case SMS_TASDIQ:
                if (t.matches("(ha|xa|xop|mayli|albatta)( .*)?") || t.contains("yubor") && !t.contains("yuborma")) yubor();
                else if (t.matches("(yoq|yuborma|kerak emas)( .*)?") || t.contains("yuborma")) bekor();
                else ayt("«Ha» yoki «yo'q» deng.", YUBORAYMI, this::tingla);
                return;
            case TANLASH: {
                String[][] son = {{"1", "bir", "birinchi"}, {"2", "ikki", "ikkinchi"}, {"3", "uch", "uchinchi"},
                        {"4", "tort", "tortinchi"}, {"5", "besh", "beshinchi"}};
                for (int i = 0; i < variantlar.size() && i < son.length; i++)
                    for (String s : son[i])
                        if ((" " + t + " ").contains(" " + s + " ") || t.startsWith(s + "nchi") || t.startsWith(s + "inchi")) {
                            tanlandi(variantlar.get(i));
                            return;
                        }
                for (Aloqa a : variantlar)
                    if (Matn.oxshash(t, a.nom) > 0.85) { tanlandi(a); return; }
                holat = Holat.BUYRUQ;   // boshqa buyruq aytildi
                tugmalar.removeAllViews();
                break;
            }
            default:
                break;
        }
        buyruq(t, asl);
    }

    private void bekor() {
        holat = Holat.BUYRUQ;
        tugmalar.removeAllViews();
        ayt("Bekor qilindi", BEKOR, () -> tugadi(500));
    }

    private void buyruq(String t, String asl) {
        tugmalar.removeAllViews();
        boolean sms = t.matches(".*\\b(sms|esemes|smsni|xabar|xat)\\b.*");
        boolean qil = !sms && (t.matches(".*(telefon qil|telefon qiling|qongiroq|qongiroq qil|chaqir|raqamini ter|nomer ter).*"));
        if (sms || qil) {
            smsUchun = sms;
            kimga(t, asl);
            return;
        }
        if (t.matches("(telefon|telefonni) och.*|.*och (telefon|telefonni)")) {
            bajar("Telefon ochilyapti", BAJARAMAN, () -> yur(new Intent(Intent.ACTION_DIAL)));
            return;
        }
        if (t.matches(".*\\b(och|oching|ochib ber|ishga tushir|kir)\\b.*")) {
            String nom = t.replaceAll("\\b(och|oching|ochib ber|ishga tushir|kir|ilovasini|ilovani|dasturini|menga|iltimos)\\b", " ")
                    .replaceAll("\\s+", " ").trim();
            if (nom.endsWith("ni") || nom.endsWith("ga")) nom = nom.substring(0, nom.length() - 2).trim();
            ilovaOch(nom);
            return;
        }
        ayt("Tushunmadim: " + asl, TOPILMADI, () -> tugadi(5000));
    }

    private void yur(Intent i) {
        try {
            startActivity(i);
        } catch (Exception e) {
            ayt("Ocholmadim.", TOPILMADI, null);
        }
    }

    private void ilovaOch(String nom) {
        if (nom.isEmpty()) { ayt("Qaysi ilovani?", -1, this::tingla); return; }
        String izla = nom.replace("instagramm", "instagram").replace("telegramm", "telegram")
                .replace("yutub", "youtube").replace("vatsap", "whatsapp").replace("votsap", "whatsapp")
                .replace("tik tok", "tiktok").replace("kap kat", "capcut").replace("kapkat", "capcut").replace("kapkut", "capcut").replace("feysbuk", "facebook").replace("xrom", "chrome");
        Intent tayyor = null;
        if (izla.startsWith("kamera")) tayyor = new Intent(MediaStore.INTENT_ACTION_STILL_IMAGE_CAMERA);
        else if (izla.startsWith("sozlama") || izla.startsWith("nastroyka")) tayyor = new Intent(Settings.ACTION_SETTINGS);
        else if (izla.startsWith("galere")) tayyor = Intent.makeMainSelectorActivity(Intent.ACTION_MAIN, Intent.CATEGORY_APP_GALLERY);
        if (tayyor != null) {
            final Intent i = tayyor;
            bajar(nom + " ochilyapti", BAJARAMAN, () -> yur(i));
            return;
        }
        PackageManager pm = getPackageManager();
        Intent m = new Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER);
        List<ResolveInfo> hammasi = pm.queryIntentActivities(m, 0);
        SharedPreferences esda = getSharedPreferences("esda", MODE_PRIVATE);
        String paket = esda.getString(izla, null);
        if (paket != null && pm.getLaunchIntentForPackage(paket) != null) {
            paketOch(paket, nom);
            return;
        }
        final Map<ResolveInfo, Double> ball = new HashMap<>();
        for (ResolveInfo r : hammasi) {
            String l = r.loadLabel(pm).toString();
            ball.put(r, Math.max(Matn.oxshash(izla, l), Matn.oxshash(Matn.ohang(izla), Matn.ohang(l))));
        }
        Collections.sort(hammasi, (x, y) -> Double.compare(ball.get(y), ball.get(x)));
        if (!hammasi.isEmpty() && ball.get(hammasi.get(0)) >= 0.6) {
            ResolveInfo eng = hammasi.get(0);
            paketOch(eng.activityInfo.packageName, eng.loadLabel(pm).toString());
            return;
        }
        // topilmadi: foydalanuvchi tanlaydi, keyingi safar eslab qolinadi
        h.removeCallbacks(yopish);
        tanlovTugmalari(hammasi, 4, izla);
        tugmalar.addView(tugma("Hamma ilovalar", Color.rgb(60, 70, 120), v -> {
            tugmalar.removeAllViews();
            Collections.sort(hammasi, (x, y) -> x.loadLabel(pm).toString().compareToIgnoreCase(y.loadLabel(pm).toString()));
            tanlovTugmalari(hammasi, hammasi.size(), izla);
        }));
        ayt("«" + nom + "» topilmadi. Qaysi biri? Tanlasangiz, eslab qolaman.", TOPILMADI, null);
    }

    private void tanlovTugmalari(List<ResolveInfo> l, int nechta, String izla) {
        PackageManager pm = getPackageManager();
        for (int i = 0; i < l.size() && i < nechta; i++) {
            String p = l.get(i).activityInfo.packageName, l1 = l.get(i).loadLabel(pm).toString();
            tugmalar.addView(tugma(l1, Color.rgb(45, 90, 200), v -> {
                getSharedPreferences("esda", MODE_PRIVATE).edit().putString(izla, p).apply();
                tugmalar.removeAllViews();
                paketOch(p, l1);
            }));
        }
    }

    private void paketOch(String paket, String nom) {
        Intent ochish = getPackageManager().getLaunchIntentForPackage(paket);
        if (ochish == null) { ayt("Ocholmadim.", TOPILMADI, () -> tugadi(3000)); return; }
        bajar(nom + " ochilyapti", BAJARAMAN, () -> yur(ochish));
    }

    private List<Aloqa> kontaktlar() {
        List<Aloqa> l = new ArrayList<>();
        if (!ruxsat(Manifest.permission.READ_CONTACTS)) return l;
        try (Cursor c = getContentResolver().query(ContactsContract.CommonDataKinds.Phone.CONTENT_URI,
                new String[]{ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME,
                        ContactsContract.CommonDataKinds.Phone.NUMBER}, null, null, null)) {
            while (c != null && c.moveToNext()) {
                String nom = c.getString(0), raqam = c.getString(1);
                if (nom == null || raqam == null) continue;
                raqam = raqam.replaceAll("[^0-9+]", "");
                boolean bor = false;
                for (Aloqa a : l) if (a.nom.equals(nom) && a.raqam.endsWith(oxirgi(raqam, 9))) { bor = true; break; }
                if (!bor) l.add(new Aloqa(nom, raqam));
            }
        }
        return l;
    }

    private static String oxirgi(String s, int n) { return s.length() <= n ? s : s.substring(s.length() - n); }

    private void kimga(String t, String asl) {
        // "... sms yoz salom qalaysan" bo'lsa, matn shu yerning o'zida
        smsMatni = null;
        if (smsUchun) {
            Matcher m = Pattern.compile("\\b(yoz|yubor|jonat)\\b\\s+(.+)$").matcher(t);
            if (m.find()) {
                smsMatni = m.group(2);
                t = t.substring(0, m.start());
            }
        }
        String raqamlar = t.replaceAll("[^0-9]", "");
        boolean oxiri = t.matches(".*\\b(oxiri|oxirgi|oxirida|tugaydigan|tugagan)\\w*.*");
        if (oxiri && raqamlar.length() >= 2) {
            List<Aloqa> mos = new ArrayList<>();
            for (Aloqa a : kontaktlar()) if (a.raqam.endsWith(raqamlar)) mos.add(a);
            tanlovYoki(mos, "Oxiri " + raqamlar + " bo'lgan raqam topilmadi");
            return;
        }
        if (raqamlar.length() >= 7 || (raqamlar.length() >= 3 && raqamlar.length() <= 4 && t.matches("[0-9 ]+(ga|ka|qa)? .*"))) {
            String r = raqamlar;
            if (t.contains("+") || (r.length() == 12 && r.startsWith("998"))) r = "+" + r;
            tanlandi(new Aloqa(r, r));
            return;
        }
        String nom = t.replaceAll("\\b(sms|esemes|smsni|xabar|xat|yoz|yozing|yubor|jonat|telefon|qil|qiling|qongiroq|chaqir|menga|iltimos|raqamiga|raqamini|raqamni|nomeriga|ter|nomer)\\b", " ")
                .replaceAll("\\s+", " ").trim();
        if (nom.isEmpty()) { ayt("Kimga? Ismi bilan qayta ayting.", -1, this::tingla); return; }
        // "Aliga", "onamga", "Sardorning"
        String qisqa = nom.replaceAll("(ning nomeriga|ning|ga|ka|qa)$", "").trim();
        List<Aloqa> mos = new ArrayList<>();
        for (Aloqa a : kontaktlar()) {
            a.ball = Math.max(Matn.oxshash(qisqa, a.nom), Matn.oxshash(nom, a.nom));
            if (a.ball >= 0.6) mos.add(a);
        }
        Collections.sort(mos, (x, y) -> Double.compare(y.ball, x.ball));
        if (!mos.isEmpty()) {
            double eng = mos.get(0).ball;
            List<Aloqa> yaqin = new ArrayList<>();
            for (Aloqa a : mos) if (a.ball >= eng - 0.06) yaqin.add(a);
            mos = yaqin;
        }
        tanlovYoki(mos, "Kontaktlarda «" + qisqa + "» topilmadi");
    }

    private void tanlovYoki(List<Aloqa> mos, String yoq) {
        if (mos.isEmpty()) { holat = Holat.BUYRUQ; ayt(yoq, TOPILMADI, () -> tugadi(5000)); return; }
        if (mos.size() == 1) { tanlandi(mos.get(0)); return; }
        variantlar = mos.subList(0, Math.min(5, mos.size()));
        holat = Holat.TANLASH;
        tugmalar.removeAllViews();
        StringBuilder s = new StringBuilder("Qaysi biri?");
        for (int i = 0; i < variantlar.size(); i++) {
            Aloqa a = variantlar.get(i);
            tugmalar.addView(tugma((i + 1) + ". " + a.nom + "  " + a.raqam, Color.rgb(45, 90, 200), v -> {
                toxtat();
                tanlandi(a);
            }));
        }
        ayt(s.toString(), QAYSI, this::tingla);
    }

    private void tanlandi(Aloqa a) {
        tugmalar.removeAllViews();
        holat = Holat.BUYRUQ;
        if (smsUchun) {
            smsKimga = a;
            if (smsMatni != null && !smsMatni.isEmpty()) { tasdiqSora(); return; }
            holat = Holat.SMS_MATNI;
            ayt(a.nom + " ga nima deb yozay?", NIMA_YOZAY, this::tingla);
            return;
        }
        bajar(a.nom + " ga qo'ng'iroq qilyapman", QONGIROQ, () -> {
            String qayerga = "tel:" + Uri.encode(a.raqam);
            boolean mumkin = ruxsat(Manifest.permission.CALL_PHONE);
            yur(new Intent(mumkin ? Intent.ACTION_CALL : Intent.ACTION_DIAL, Uri.parse(qayerga)));
        });
    }

    private void tasdiqSora() {
        holat = Holat.SMS_TASDIQ;
        tugmalar.removeAllViews();
        tugmalar.addView(tugma("Ha, yubor", Color.rgb(30, 150, 90), v -> { toxtat(); yubor(); }));
        tugmalar.addView(tugma("Yo'q", Color.rgb(170, 50, 60), v -> { toxtat(); bekor(); }));
        ayt(smsKimga.nom + " (" + smsKimga.raqam + ")\n«" + smsMatni + "»\nYuboraymi?", YUBORAYMI, this::tingla);
    }

    private void yubor() {
        if (holat != Holat.SMS_TASDIQ) return;
        holat = Holat.BUYRUQ;
        tugmalar.removeAllViews();
        if (!ruxsat(Manifest.permission.SEND_SMS)) {
            yur(new Intent(Intent.ACTION_SENDTO, Uri.parse("smsto:" + Uri.encode(smsKimga.raqam)))
                    .putExtra("sms_body", smsMatni));
            return;
        }
        try {
            SmsManager sm = SmsManager.getDefault();
            ArrayList<String> qism = sm.divideMessage(smsMatni);
            ArrayList<PendingIntent> natija = new ArrayList<>();
            for (int i = 0; i < qism.size(); i++) natija.add(null);
            natija.set(qism.size() - 1, PendingIntent.getBroadcast(this, 0,
                    new Intent("sms_ketdi").setPackage(getPackageName()), PendingIntent.FLAG_IMMUTABLE));
            sm.sendMultipartTextMessage(smsKimga.raqam, null, qism, natija, null);
            javob.setText("Yuborilyapti…");
        } catch (Exception e) {
            ayt("SMS yuborilmadi: " + e.getMessage(), -1, null);
        }
    }

    /** ovoz pasaytirish 3 marta bosilganda */
    void ochir() {
        toxtat();
        ayt("Xo'p, o'chyapman", OCHYAPMAN, this::finishAndRemoveTask);
    }

    @Override protected void onResume() { super.onResume(); shar.onResume(); }
    @Override protected void onPause() {
        super.onPause();
        shar.onPause();
        if (tanigich != null) { tanigich.destroy(); tanigich = null; }
    }
    @Override protected void onDestroy() {
        toxtat();
        unregisterReceiver(smsNatija);
        if (ochiq == this) ochiq = null;
        super.onDestroy();
    }
}
