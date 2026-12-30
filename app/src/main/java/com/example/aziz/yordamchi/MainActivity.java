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
import android.speech.tts.TextToSpeech;
import android.speech.tts.UtteranceProgressListener;
import android.app.AlertDialog;
import org.json.JSONObject;
import java.util.Locale;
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

    /** qulf oynasi ustida ko'rsatish uchun: yordamchi faol bo'lsa uning yozuvi, aks holda null */
    static String holatMatni() {
        if (ochiq == null || !korinadi() || ochiq.javob == null) return null;
        return ochiq.javob.getText().toString();
    }
    static MainActivity korinayotgan;
    private final Handler kuzat = new Handler(Looper.getMainLooper());
    private boolean googleEshityapti, oylayapti;
    private int bosh;
    private long labbayGacha;
    /** ilova ko'rinib turganda: bo'sh turgan bo'lsa, mikrofon ism eshitishga beriladi */
    private final Runnable kuzatuv = new Runnable() {
        @Override public void run() {
            boolean band = eshit != null || googleEshityapti || oylayapti || ovozchi != null && ovozchi.gapiryapti
                    || ovoz != null && ovoz.isPlaying() || System.currentTimeMillis() < labbayGacha;
            bosh = band ? 0 : bosh + 1;
            boolean kerak = bosh < 2;
            if (kerak != Quloq.bandmi()) Quloq.band(kerak);
            kuzat.postDelayed(this, 800);
        }
    };
    private final Runnable boshlash = this::boshla;

    void chaqir(Intent i) { kirishIshi(i); }
    private boolean panel;
    private final Runnable yopish = () -> finish();

    // ovoz fayllari (assets/sN.mp3)
    private static final int LABBAY = 0, BAJARAMAN = 1, QONGIROQ = 2, NIMA_YOZAY = 3, YUBORAYMI = 4,
            YUBORILDI = 5, BEKOR = 6, TOPILMADI = 7, QAYSI = 8, OCHYAPMAN = 9;

    private enum Holat { BUYRUQ, SMS_MATNI, SMS_TASDIQ, TANLASH, TASDIQ, XABAR_MATNI, KALIT }
    private int kalitXato;
    private long kalitTaqiq;
    private TextView ogohlik;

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
    private Runnable tasdiqIshi;
    private boolean geminidan;
    private Ovoz ovozchi;
    private Runnable ttsKeyin;
    private List<String> taxminlar = new ArrayList<>();
    private static int ochiqlar;

    private static final String HA = "(ha|xa|xop|mayli|albatta|ok|boladi|qil|bajar|tasdiqlayman|tasdiqlayapman|tasdiqlash|tasdiqla|tasdiq)( .*)?";
    private static final String YOQ = "(yoq|emas|kerak emas|tasdiqlamayman|tasdiqlamiman|toxta|bekor)( .*)?";

    /** 1 = ha, -1 = yo'q, 0 = tushunilmadi (hamma taxminlar tekshiriladi) */
    private int javobTuri(String t) {
        ArrayList<String> l = new ArrayList<>();
        l.add(t);
        for (String x : taxminlar) l.add(Matn.toza(x));
        for (String x : l) {
            if (x.matches(YOQ) || x.contains("yuborma") || x.contains("qilma")) return -1;
            if (x.matches(HA) || x.contains("yubor")) return 1;
        }
        return 0;
    }

    private Tanishuv.Odam kim() { return Tanishuv.odam(this); }

    @Override protected void onStart() {
        super.onStart();
        ochiqlar++;
        korinayotgan = this;
        Quloq.band(true);
        bosh = 0;
        kuzat.removeCallbacksAndMessages(null);
        kuzat.postDelayed(kuzatuv, 1500);
    }

    @Override protected void onStop() {
        super.onStop();
        kuzat.removeCallbacksAndMessages(null);
        if (korinayotgan == this) korinayotgan = null;
        if (--ochiqlar <= 0) { ochiqlar = 0; Quloq.band(false); }
    }

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        ochiq = this;
        Suhbat.ilova = getApplicationContext();
        Hisobot.tikla(this);
        panel = this instanceof PanelActivity;
        if (panel) yasaPanel(); else yasaEkran();
        ArrayList<String> kerak = new ArrayList<>();
        for (String r : new String[]{Manifest.permission.RECORD_AUDIO, Manifest.permission.READ_CONTACTS,
                Manifest.permission.CALL_PHONE, Manifest.permission.SEND_SMS})
            if (!ruxsat(r)) kerak.add(r);
        if (Build.VERSION.SDK_INT >= 33 && !ruxsat("android.permission.POST_NOTIFICATIONS")) kerak.add("android.permission.POST_NOTIFICATIONS");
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

        ovozchi = new Ovoz(this);
        kirishIshi(getIntent());
        if (!panel && !toliq()) startActivity(new Intent(this, Tanishuv.class));
    }

    @Override
    protected void onNewIntent(Intent i) {
        super.onNewIntent(i);
        kirishIshi(i);
    }

    private void kirishIshi(Intent i) {
        String ilova = i.getStringExtra("ornat");
        if (ilova != null) {
            i.removeExtra("ornat");
            h.postDelayed(() -> {
                toxtat();
                sora("«" + ilova + "» ni o'rnataymi?", () -> ekranda(x -> x.ornat()));
            }, 250);
        } else if (i.hasExtra("chaqirildi")) {
            int kutish = i.getIntExtra("chaqirildi", 100);
            i.removeExtra("chaqirildi");
            qulfUstida();
            javob.setText("Labbay!");
            toxtat();
            getWindow().addFlags(android.view.WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
            labbayGacha = System.currentTimeMillis() + kutish + 500;
            h.postDelayed(boshlash, kutish);   // "Labbay"ni xizmat aytadi
        } else if (i.getBooleanExtra("tingla", false)) h.postDelayed(this::boshla, 120);
    }

    @Override
    public void onRequestPermissionsResult(int kod, String[] r, int[] n) {
        Quloq.boshla(this);
    }

    /** uzoqdan ham eshitilishi uchun media ovozi kamida 80% */
    private void ovozniKotar() {
        try {
            android.media.AudioManager a = (android.media.AudioManager) getSystemService(AUDIO_SERVICE);
            int eng = a.getStreamMaxVolume(android.media.AudioManager.STREAM_MUSIC);
            if (a.getStreamVolume(android.media.AudioManager.STREAM_MUSIC) < eng * 8 / 10)
                a.setStreamVolume(android.media.AudioManager.STREAM_MUSIC, eng * 8 / 10, 0);
        } catch (Exception ignored) { }
    }

    /** qulflangan ekran ustida chiqadi va ekranni yoqadi */
    private void qulfUstida() {
        if (Build.VERSION.SDK_INT >= 27) {
            setShowWhenLocked(true);
            setTurnScreenOn(true);
        } else getWindow().addFlags(android.view.WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED
                | android.view.WindowManager.LayoutParams.FLAG_TURN_SCREEN_ON);
    }

    private boolean qulflangan() {
        if (QulfEkran.yopiq()) return true;
        return getSystemService(android.app.KeyguardManager.class).isKeyguardLocked();
    }

    private static final String OCHISH = "(men |jarvis )?((telefon|telifon|parol|qulf|ekran|pinkod|pin kod)(ni|imni|i)? (och|oching|ochib ber|yech)|och (telefon|telifon|parol|qulf|ekran)(ni|i)?)";

    private void qulfOchishSora() {
        if (!Qulf.yoqilgan(this)) {
            gapir("Avval «Qulf va ovoz» bo'limida kalit so'z yozing.", () -> tugadi(2500));
            return;
        }
        holat = Holat.KALIT;
        gapir("Parol?", this::tingla);
    }

    private void kalitTekshir() {
        String kalit = Matn.toza(Qulf.kalit(this)).replace(" ", "");
        boolean mos = false;
        for (String x : taxminlar)
            if (Matn.nisbat(kalit, Matn.toza(x).replace(" ", "")) >= 0.8) mos = true;
        javob.setText("");
        holatYozuvi.setText("Kalit so'z tekshirildi");
        if (System.currentTimeMillis() < kalitTaqiq) {
            holat = Holat.BUYRUQ;
            gapir("Ko'p marta xato bo'ldi. Bir daqiqa kuting.", () -> tugadi(2000));
        } else if (mos) {
            kalitXato = 0;
            holat = Holat.BUYRUQ;
            gapir("Tasdiqlandi.", this::qulfOch);
        } else if (++kalitXato >= 3) {
            kalitXato = 0;
            kalitTaqiq = System.currentTimeMillis() + 60000;
            holat = Holat.BUYRUQ;
            gapir("Kalit so'z xato. Bir daqiqadan keyin urining.", () -> tugadi(2000));
        } else gapir("Xato. Parolni qayta ayting.", this::tingla);
    }

    private void qulfOch() {
        if (QulfEkran.och()) { javob.setText("Tasdiqlandi ✅"); tugadi(600); return; }
        android.app.KeyguardManager k = getSystemService(android.app.KeyguardManager.class);
        qulfUstida();
        javob.setText(k.isDeviceSecure() ? "Tasdiqlandi ✅ PIN oynasi chiqyapti." : "Tasdiqlandi ✅");
        if (Build.VERSION.SDK_INT >= 26) k.requestDismissKeyguard(this, new android.app.KeyguardManager.KeyguardDismissCallback() {
            @Override public void onDismissSucceeded() { tugadi(600); }
        });
        else getWindow().addFlags(android.view.WindowManager.LayoutParams.FLAG_DISMISS_KEYGUARD);
    }

    private void qulfHolati() {
        if (ogohlik != null) {
            boolean xizmat = TugmaXizmati.yoqilgan(this);
            boolean qulf = getSystemService(android.app.KeyguardManager.class).isDeviceSecure();
            ogohlik.setText(!xizmat ? "⚠️ Ovoz tugmalari o'chiq: ism bilan ochilmaydi. Yoqish uchun bosing."
                    : "⚠️ Telefonda qulf yoki PIN kod yo'q. Qo'yish uchun bosing.");
            ogohlik.setOnClickListener(v -> startActivity(!xizmat ? new Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)
                    : new Intent(this, Qulf.class)));
            ogohlik.setVisibility(xizmat && qulf ? View.GONE : View.VISIBLE);
        }
        SharedPreferences s = getSharedPreferences("sozlama", MODE_PRIVATE);
        if (!panel && toliq() && !s.getBoolean("qulf_korildi", false)) {
            s.edit().putBoolean("qulf_korildi", true).apply();
            startActivity(new Intent(this, Qulf.class));
        }
    }

    private void gapTugadi() {
        Runnable r = ttsKeyin;
        ttsKeyin = null;
        shar.kuch = 0;
        if (r != null) r.run();
    }

    /** telefon ovozi bilan o'qiydi (bo'lmasa jim), tugagach keyingi ish */
    private boolean doimOvoz() { return Ovoz.sozlama(this).getBoolean("doim_ovoz", true); }

    private void gapir(String matn, Runnable keyin) { gapir(matn, false, keyin); }

    private void gapir(String matn, boolean tabiiy, Runnable keyin) {
        javob.setText(matn);
        tugatOvoz();
        ttsKeyin = keyin;
        if (doimOvoz()) {
            shar.kuch = 0.45f;
            ovozchi.gapir(matn, tabiiy, this::gapTugadi);
        } else h.postDelayed(this::gapTugadi, 700);
    }

    /** har bir ishdan oldin tasdiqlash (video boshqaruvidan tashqari) */
    private void sora(String savol, Runnable ish) {
        h.removeCallbacks(yopish);
        holat = Holat.TASDIQ;
        tasdiqIshi = ish;
        tugmalar.removeAllViews();
        tugmalar.addView(tugma("Tasdiqlash", Color.rgb(30, 150, 90), v -> { toxtat(); tasdiqlandi(); }));
        tugmalar.addView(tugma("Bekor qilish", Color.rgb(170, 50, 60), v -> { toxtat(); bekor(); }));
        gapir(savol + " Tasdiqlaysizmi yoki bekor qilaymi?", this::tingla);
    }

    private void tasdiqlandi() {
        Runnable r = tasdiqIshi;
        tasdiqIshi = null;
        holat = Holat.BUYRUQ;
        tugmalar.removeAllViews();
        if (r != null) r.run();
    }

    private interface Ekranda { void qil(TugmaXizmati x); }

    /** yordamchini yopib, ortdagi ilovada ishni bajaradi */
    private void ekranda(Ekranda e) {
        TugmaXizmati x = TugmaXizmati.xizmat;
        if (x == null) {
            ayt("Avval ilovani ochib «Ovoz tugmalarini yoqish» orqali xizmatni yoqing.", -1, () -> tugadi(6000));
            return;
        }
        toxtat();
        if (panel) finish(); else moveTaskToBack(true);
        x.keyinroq(() -> e.qil(x));
    }

    private boolean ruxsat(String r) { return checkSelfPermission(r) == PackageManager.PERMISSION_GRANTED; }

    private int dp(int v) { return (int) (v * getResources().getDisplayMetrics().density); }

    private Button tugma(String matn, int rang, View.OnClickListener l) {
        Button b = new Button(this);
        b.setText(matn);
        b.setAllCaps(false);
        b.setTextColor(Color.WHITE);
        b.setTextSize(15);
        b.setStateListAnimator(null);
        int och = Color.rgb(Math.min(255, Color.red(rang) + 45), Math.min(255, Color.green(rang) + 30), Math.min(255, Color.blue(rang) + 55));
        GradientDrawable g = new GradientDrawable(GradientDrawable.Orientation.LEFT_RIGHT, new int[]{rang, och});
        g.setCornerRadius(dp(26));
        g.setStroke(dp(1), 0x33FFFFFF);
        b.setBackground(new android.graphics.drawable.RippleDrawable(
                android.content.res.ColorStateList.valueOf(0x55FFFFFF), g, null));
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-1, dp(52));
        p.topMargin = dp(8);
        b.setLayoutParams(p);
        b.setOnClickListener(l);
        return b;
    }

    /** yarim shaffof "shisha" fon */
    private GradientDrawable shisha(int radius) {
        GradientDrawable g = new GradientDrawable();
        g.setColor(0x16FFFFFF);
        g.setCornerRadius(dp(radius));
        g.setStroke(dp(1), 0x2E9FB4FF);
        return g;
    }

    private TextView chip(String belgi, String buyruqMatni) {
        TextView c = new TextView(this);
        c.setText(belgi + "  " + buyruqMatni);
        c.setTextColor(0xFFE6E9FF);
        c.setTextSize(13);
        c.setSingleLine(true);
        c.setPadding(dp(14), dp(10), dp(14), dp(10));
        c.setBackground(shisha(22));
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-2, -2);
        p.rightMargin = dp(8);
        c.setLayoutParams(p);
        c.setOnClickListener(v -> {
            kirit.setText(buyruqMatni);
            kirit.requestFocus();
            kirit.setSelection(kirit.length());
        });
        return c;
    }

    private String onlaynYozuvi() {
        return onlayn() ? "Eshitish: Google (internet bilan)" : "Eshitish: internetsiz ✓";
    }

    private void yasaEkran() {
        getWindow().setStatusBarColor(0xFF0B0F2E);
        getWindow().setNavigationBarColor(0xFF05060F);
        LinearLayout asos = new LinearLayout(this);
        asos.setOrientation(LinearLayout.VERTICAL);
        asos.setBackground(new GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM,
                new int[]{0xFF0B0F2E, 0xFF1A0F3D, 0xFF05060F}));
        asos.setPadding(dp(18), dp(36), dp(18), dp(14));

        TextView sarlavha = new TextView(this);
        sarlavha.setText(Quloq.ism(this));
        sarlavha.setTextSize(32);
        sarlavha.setTypeface(android.graphics.Typeface.create("sans-serif-medium", android.graphics.Typeface.BOLD));
        sarlavha.setLetterSpacing(0.08f);
        sarlavha.setGravity(Gravity.CENTER);
        sarlavha.setTextColor(Color.WHITE);
        sarlavha.setShadowLayer(dp(12), 0, 0, 0xFF6F7BFF);
        asos.addView(sarlavha, new LinearLayout.LayoutParams(-1, -2));

        holatYozuvi = new TextView(this);
        holatYozuvi.setTextColor(0xFF8FB8FF);
        holatYozuvi.setTextSize(14);
        holatYozuvi.setGravity(Gravity.CENTER);
        holatYozuvi.setText("Sharni bosing yoki ismimni ayting");
        asos.addView(holatYozuvi);

        ogohlik = new TextView(this);
        ogohlik.setText("⚠️ Telefonda qulf yoki PIN kod yo'q. Qo'yish uchun bosing.");
        ogohlik.setTextColor(0xFFFFC766);
        ogohlik.setTextSize(13);
        ogohlik.setGravity(Gravity.CENTER);
        ogohlik.setOnClickListener(v -> startActivity(new Intent(this, Qulf.class)));
        asos.addView(ogohlik);

        shar = new Shar(this);
        shar.setOnClickListener(v -> boshla());
        asos.addView(shar, new LinearLayout.LayoutParams(-1, 0, 1.5f));

        ScrollView s = new ScrollView(this);
        LinearLayout ich = new LinearLayout(this);
        ich.setOrientation(LinearLayout.VERTICAL);
        javob = new TextView(this);
        javob.setTextColor(Color.WHITE);
        javob.setTextSize(18);
        javob.setGravity(Gravity.CENTER);
        javob.setPadding(dp(14), dp(12), dp(14), dp(12));
        javob.setBackground(shisha(20));
        javob.setText(kim().bor ? "Salom, " + kim().ism + "! Nima qilay?" : "Salom! Nima qilay?");
        ich.addView(javob);
        tugmalar = new LinearLayout(this);
        tugmalar.setOrientation(LinearLayout.VERTICAL);
        ich.addView(tugmalar);
        s.addView(ich);
        asos.addView(s, new LinearLayout.LayoutParams(-1, 0, 1f));

        kirit = new EditText(this);
        kirit.setHint("yoki shu yerga yozing…");
        kirit.setTextColor(Color.WHITE);
        kirit.setHintTextColor(0xFF8A90B5);
        kirit.setSingleLine(true);
        kirit.setImeOptions(EditorInfo.IME_ACTION_SEND);
        kirit.setBackground(shisha(28));
        kirit.setPadding(dp(20), dp(14), dp(20), dp(14));
        kirit.setOnEditorActionListener((v, id, e) -> {
            String t = kirit.getText().toString().trim();
            if (!t.isEmpty()) {
                kirit.setText("");
                toxtat();
                qabul(Collections.singletonList(t));
            }
            return true;
        });
        LinearLayout.LayoutParams kp = new LinearLayout.LayoutParams(-1, -2);
        kp.topMargin = dp(10);
        asos.addView(kirit, kp);
        LinearLayout ish = new LinearLayout(this);
        Object[][] bolim = {{"💬 Chat", Chat.class}, {"📊 Insta", Tahlil.class}, {"🎬 Video", Video.class}, {"⚙️", null}};
        for (Object[] x : bolim) {
            Button bt = tugma((String) x[0], Color.rgb(45, 60, 125), v -> {
                if (x[1] == null) sozlamalar();
                else startActivity(new Intent(this, (Class<?>) x[1]));
            });
            bt.setPadding(0, 0, 0, 0);
            bt.setMinWidth(0);
            bt.setMinimumWidth(0);
            bt.setSingleLine(true);
            LinearLayout.LayoutParams pp = new LinearLayout.LayoutParams(0, dp(50), x[1] == null ? 0.55f : 1f);
            pp.topMargin = dp(10);
            if (ish.getChildCount() > 0) pp.leftMargin = dp(8);
            ish.addView(bt, pp);
        }
        asos.addView(ish);
        setContentView(asos);
    }

    private void sozlamalar() { startActivity(new Intent(this, Sozlama.class)); }

    private boolean toliq() {
        return kim().bor && !kim().google.isEmpty() && !Ovoz.sozlama(this).getString("kalit", "").isEmpty();
    }

    static boolean korinadi() { return ochiqlar > 0; }

    private void kalitSora() {
        EditText e = new EditText(this);
        e.setHint("API kalit (faqat shu telefonda saqlanadi)");
        e.setSingleLine(true);
        e.setInputType(android.text.InputType.TYPE_CLASS_TEXT | android.text.InputType.TYPE_TEXT_VARIATION_PASSWORD);
        new AlertDialog.Builder(this).setTitle("Gemini kaliti").setView(e)
                .setPositiveButton("Saqlash", (d, w) -> getSharedPreferences("sozlama", MODE_PRIVATE)
                        .edit().putString("kalit", e.getText().toString().trim()).apply())
                .setNegativeButton("Bekor", null).show();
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
        g.setOrientation(GradientDrawable.Orientation.TL_BR);
        g.setColors(new int[]{0xF20B0F2E, 0xF21E1145, 0xF2080A18});
        g.setStroke(dp(1), 0x669F8CFF);
        g.setCornerRadii(new float[]{dp(28), dp(28), dp(28), dp(28), 0, 0, 0, 0});
        asos.setBackground(g);

        LinearLayout qator = new LinearLayout(this);
        qator.setGravity(Gravity.CENTER_VERTICAL);
        shar = new Shar(this);
        shar.setOnClickListener(v -> qaytaTingla());
        qator.addView(shar, new LinearLayout.LayoutParams(dp(112), dp(112)));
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
        if (raqam < 0) {
            if (doimOvoz()) ovozchi.gapir(matn, false, oxiri);
            else oxiri.run();
            return;
        }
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
        if (ovozchi != null) ovozchi.toxta();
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
        javob.setText(kim().bor ? "Eshitaman, " + kim().ism : "Gapiring");
        android.os.Vibrator v = (android.os.Vibrator) getSystemService(VIBRATOR_SERVICE);
        if (v != null) v.vibrate(40);
        tingla();
    }

    private void toxtat() {
        tinglashRaqami++;
        h.removeCallbacksAndMessages(null);
        tugatOvoz();
        ttsKeyin = null;
        if (ovozchi != null) ovozchi.toxta();
        tinglashniToxtat();
        shar.kuch = 0;
    }

    private Eshituvchi eshit;

    private void tinglashniToxtat() {
        googleEshityapti = false;
        if (tanigich != null) { tanigich.destroy(); tanigich = null; }
        if (eshit != null) { eshit.toxta(); eshit = null; }
    }

    private boolean tarmoqBor() {
        android.net.ConnectivityManager c = getSystemService(android.net.ConnectivityManager.class);
        android.net.NetworkCapabilities n = c.getNetworkCapabilities(c.getActiveNetwork());
        return n != null && n.hasCapability(android.net.NetworkCapabilities.NET_CAPABILITY_INTERNET);
    }

    private boolean onlayn() { return getSharedPreferences("sozlama", MODE_PRIVATE).getBoolean("onlayn", false); }

    /** asosan internetsiz; foydalanuvchi yoqsa va tarmoq bo'lsa Google */
    private void tingla() {
        tinglashniToxtat();
        if (onlayn() && tarmoqBor() && SpeechRecognizer.isRecognitionAvailable(this)) googleTingla();
        else oflaynTingla();
    }

    private void oflaynTingla() {
        if (!Eshituvchi.tayyormi()) holatYozuvi.setText("Tayyorlanyapman…");
        final int navbat = ++tinglashRaqami;
        Eshituvchi.tayyorla(this, () -> {
            if (navbat != tinglashRaqami || isFinishing() || isDestroyed()) return;
            tinglashniToxtat();
            holatYozuvi.setText("Tinglayapman…");
            rang(0.2f, 1f, 0.7f);
            eshit = new Eshituvchi(false, new Eshituvchi.Tinglovchi() {
                @Override public void qisman(String q) {
                    holatYozuvi.setText(q);
                    if ((holat == Holat.TASDIQ || holat == Holat.SMS_TASDIQ) && Matn.toza(q).matches("ha|xa|yoq")) {
                        tinglashniToxtat();
                        tinglandi(Collections.singletonList(q));
                    }
                }
                @Override public void natija(List<String> l) { eshit = null; tinglandi(l); }
                @Override public void daraja(float d) { shar.kuch = d; }
                @Override public void xato() {
                    eshit = null;
                    shar.kuch = 0;
                    rang(0.3f, 0.6f, 1f);
                    holatYozuvi.setText("Eshitmadim. Sharni bosib qayta ayting.");
                    tugadi(6000);
                }
            });
        });
    }

    private int tinglashRaqami;

    private void tinglandi(List<String> l) {
        shar.kuch = 0;
        holatYozuvi.setText("Sharni bosing va gapiring");
        rang(0.3f, 0.6f, 1f);
        qabul(l);
    }

    private void googleTingla() {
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
        i.putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 8);
        i.putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true);
        i.putExtra(RecognizerIntent.EXTRA_SPEECH_INPUT_COMPLETE_SILENCE_LENGTH_MILLIS, sukut());
        i.putExtra(RecognizerIntent.EXTRA_SPEECH_INPUT_POSSIBLY_COMPLETE_SILENCE_LENGTH_MILLIS, sukut());
        tanigich.startListening(i);
        googleEshityapti = true;
        holatYozuvi.setText("Tinglayapman…");
        rang(0.2f, 1f, 0.7f);
    }

    private long sukut() { return holat == Holat.SMS_MATNI || holat == Holat.XABAR_MATNI ? 1400L : 600L; }

    @Override public void onResults(Bundle r) {
        googleEshityapti = false;
        ArrayList<String> l = r.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION);
        shar.kuch = 0;
        holatYozuvi.setText("Sharni bosing va gapiring");
        rang(0.3f, 0.6f, 1f);
        if (l != null && !l.isEmpty()) qabul(l);
    }
    @Override public void onError(int e) {
        googleEshityapti = false;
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
    @Override public void onPartialResults(Bundle b) {
        if (holat != Holat.TASDIQ && holat != Holat.SMS_TASDIQ) return;
        ArrayList<String> l = b.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION);
        if (l == null || l.isEmpty() || !Matn.toza(l.get(0)).matches("ha|xa|yoq")) return;
        tinglashniToxtat();
        shar.kuch = 0;
        qabul(l);
    }
    @Override public void onEvent(int t, Bundle b) { }

    // ---------------- buyruqlar ----------------

    private void qabul(List<String> l) {
        String asl = l.get(0);
        taxminlar = l;
        String t = Matn.toza(asl);
        holatYozuvi.setText(holat == Holat.KALIT ? "…" : "Siz: " + asl);
        h.removeCallbacks(yopish);
        boolean matnKutish = holat == Holat.SMS_MATNI || holat == Holat.XABAR_MATNI;
        if (t.matches("(.* )?(bekor|bekor qil)( .*)?") && !matnKutish) { bekor(); return; }
        geminidan = false;
        if (holat == Holat.KALIT) { kalitTekshir(); return; }
        // qulflangan telefonda faqat ochish so'raladi, boshqa buyruq bajarilmaydi
        if (qulflangan() && holat != Holat.TASDIQ && !t.matches(OCHISH)) {
            holat = Holat.BUYRUQ;
            gapir("Avval telefonni oching. «Telefonni och» deng.", this::tingla);
            return;
        }
        switch (holat) {
            case TASDIQ:
                if (javobTuri(t) > 0) { tasdiqlandi(); return; }
                if (javobTuri(t) < 0) { bekor(); return; }
                if (t.split(" ").length < 2) { gapir("«Tasdiqlayman» yoki «bekor» deng.", this::tingla); return; }
                holat = Holat.BUYRUQ;   // boshqa buyruq aytildi
                tugmalar.removeAllViews();
                break;
            case XABAR_MATNI:
                if (t.equals("bekor") || t.equals("bekor qil")) { bekor(); return; }
                xabarTasdiq(asl);
                return;
            case SMS_MATNI:
                if (t.equals("bekor") || t.equals("bekor qil")) { bekor(); return; }
                smsMatni = asl;
                tasdiqSora();
                return;
            case SMS_TASDIQ:
                if (javobTuri(t) > 0) yubor();
                else if (javobTuri(t) < 0) bekor();
                else gapir("«Tasdiqlayman» yoki «bekor» deng.", this::tingla);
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
        t = togirla(t);
        java.util.concurrent.Callable<String> ish = Hisobot.buyruq(getApplicationContext(), t, asl);
        if (ish != null) {
            holat = Holat.BUYRUQ;
            new Thread(() -> {
                String n;
                try { n = ish.call(); } catch (Exception e) { n = "Bajarib bo'lmadi."; }
                final String natija = n;
                h.post(() -> {
                    if (isFinishing() || isDestroyed()) return;
                    gapir(natija, () -> tugadi(4000));
                    if (!doimOvoz()) ovozchi.gapir(natija, false, null);   // so'ralgan ma'lumot doim ovozda
                });
            }).start();
            return;
        }
        if (videoBuyrugi(t)) return;
        if (ekranBuyrugi(t)) return;
        boolean sms = t.matches(".*\\b(sms|esemes|smsni|xabar|xat)\\b.*");
        boolean qil = !sms && (t.matches(".*(telefon qil|telefon qiling|qongiroq|qongiroq qil|chaqir|raqamini ter|nomer ter).*"));
        if (sms || qil) {
            smsUchun = sms;
            kimga(t, asl);
            return;
        }
        if (t.matches(OCHISH)) { qulfOchishSora(); return; }
        Class<?> oyna = t.matches("(suhbat|chat)(ni)? (och|boshla)|(kel )?(gaplashamiz|suhbatlashamiz|gaplashaylik)") ? Chat.class
                : t.matches(".*instagram\\w* (tahlil|statistika|tekshir).*") ? Tahlil.class
                : t.matches("(video|vidyo) (yasa|yasash|ishla|montaj)( qil)?|montaj( qil)?") ? Video.class : null;
        if (oyna != null) {
            startActivity(new Intent(this, oyna));
            tugadi(300);
            return;
        }
        if (t.matches(".*\\b(och|oching|ochib ber|ishga tushir|kir|kirgin)\\b.*")) {
            boolean kir = t.matches(".*\\b(kir|kirgin)\\b.*");
            boolean chat = t.matches(".*\\b(ekrandagi|chat\\w*|yozishma\\w*)\\b.*");
            String nom = t.replaceAll("\\b(ekrandagi|chat\\w*|yozishma\\w*|kirgin|och|oching|ochib ber|ishga tushir|kir|ilovasini|ilovani|dasturini|menga|iltimos)\\b", " ")
                    .replaceAll("\\s+", " ").trim();
            if (nom.endsWith("ni") || nom.endsWith("ga")) nom = nom.substring(0, nom.length() - 2).trim();
            if (chat || (kir && TugmaXizmati.chatIlovasi() && !ilovami(nom))) {
                String ism = nom.replaceAll("(ning|ni|ga)$", "").trim();
                if (!ism.isEmpty()) {
                    ayt(ism + " chatini ochyapman", -1, () -> ekranda(x -> x.chatOch(ism)));
                    return;
                }
            }
            ilovaOch(nom);
            return;
        }
        notanish(asl);
    }

    /** nutq tanishdagi tez-tez xatolarni to'g'rilaydi */
    private String togirla(String t) {
        return t.replaceAll("\\b(istagiram|istagram|instagramm)(\\w*)", "instagram$2")
                .replaceAll("\\b(yutub|yutib|yutup|you tube|yu tub)(\\w*)", "youtube$2")
                .replaceAll("\\b(pley market|plemarket|playmarket|ple market|play markit|plei market)(\\w*)", "play market$2")
                .replaceAll("\\bpavuza\\b", "pauza")
                .replaceAll("\\b(simaylik|smaylig|simayl|smayl)(\\w*)", "smaylik$2")
                .replaceAll("\\bhabar", "xabar");
    }

    private boolean videoBuyrugi(String t) {
        String v = t.replaceAll("\\b(video|vidyo|videoni|vidyoni|videoga|vidyoga|reels|rilsni|iltimos|qil|qiling|yubor|ber|bos|bosib|et|unga|shu|buni)\\b", " ")
                .replaceAll("\\s+", " ").trim();
        String nima = null;
        if (v.matches("keyingi(si|siga|sini)?|otkaz|otkazib|otkazvor|otkazvoring|keyingisiga ot")) nima = "keyingi";
        else if (v.matches("oldingi(si|siga|sini)?|avvalgi(si|siga|sini)?")) nima = "oldingi";
        else if (v.matches("pauza|toxta|toxtat|toxtatib tur|stop")) nima = "pauza";
        else if (v.matches("davom|davom ettir|play|yurgiz") || (t.matches(".*(video|vidyo).*") && v.equals("qoy"))) nima = "davom";
        else if (v.matches("layk|like|yurakcha")) nima = "layk";
        else if (v.matches("orqaga|orqaga qayt|ortga")) nima = "orqaga";
        else if (v.matches("bosh ekran|bosh ekranga|uy ekrani|asosiy ekran")) nima = "uy";
        if (nima == null) return false;
        final String n = nima;
        ekranda(x -> x.video(n));
        return true;
    }

    private boolean ekranBuyrugi(String t) {
        boolean chat = TugmaXizmati.chatIlovasi();
        if (t.matches(".*\\bovozli (xabar|sms|xat)\\b.*")) {
            Matcher m = Pattern.compile("(\\d+) ?(soniya|sekund)").matcher(t);
            int s = m.find() ? Math.max(2, Math.min(30, Integer.parseInt(m.group(1)))) : 7;
            sora("Ovozli xabar yuboraymi? «Ha» desangiz, titraganda gapiring (" + s + " soniya).",
                    () -> ekranda(x -> x.ovozliXabar(s)));
            return true;
        }
        if (t.matches(".*(smaylik|emoji|stiker).*")) {
            String e = t.matches(".*(kulib|jilmay).*") ? "\uD83D\uDE0A" : t.matches(".*(kul|xaxa).*") ? "\uD83D\uDE02"
                    : t.matches(".*(yurak|sevgi).*") ? "\u2764\uFE0F" : t.matches(".*(xafa|yigla).*") ? "\uD83D\uDE22"
                    : t.matches(".*(layk|barmoq).*") ? "\uD83D\uDC4D" : "\uD83D\uDE0A";
            xabarTasdiq(e);
            return true;
        }
        boolean market = t.contains("play market") || t.matches(".*\\b(yukla|yuklab|skachat|ornatib|ornat)\\b.*")
                || TugmaXizmati.paket.equals("com.android.vending") && t.matches(".*\\b(torti|tort)\\b.*");
        if (market && !(t.matches(".*\\bmarket\\w* (och|kir)\\b.*"))) {
            String n = t.replaceAll("\\b(play|market\\w*|yuklab|yukla|skachat|qil|ornatib|ornat|torti|tort|ber|menga|iltimos|olib|ilovasini|ilovani|oyinini|degan)\\b", " ")
                    .replaceAll("\\s+", " ").trim().replaceAll("ni$", "");
            if (n.isEmpty()) return false;
            ayt("Play Marketdan " + n + " ni qidiryapman", -1, () -> ekranda(x -> x.market(n)));
            return true;
        }
        if (t.matches(".*\\b(qoy|qoyib|qoyvor|qoying)\\b.*") || t.contains("youtube") && t.matches(".*\\b(top|qidir)\\b.*")) {
            String n = t.replaceAll("\\b(youtube\\w*|qoyib|qoy|qoyvor|qoying|ber|menga|iltimos|top|qidir|videoni|vidyoni|video|vidyo)\\b", " ")
                    .replaceAll("\\s+", " ").trim().replaceAll("(ni|ga)$", "").trim();
            if (n.isEmpty()) return false;
            ayt("YouTube'da " + n + " ni ochyapman", -1, () -> ekranda(x -> x.youtube(n)));
            return true;
        }
        boolean yozsin = chat && !t.matches(".*\\b(sms|esemes|smsni)\\b.*")
                && (t.matches("(xabar|xat) (yoz|yubor|tashla|jonat)\\b.*") || t.matches("(yoz|yozgin)\\b.*") || t.matches(".*\\bdeb (yoz|yubor|tashla|jonat)\\b.*")
                || t.matches(".*\\b(xabar|xat) (yoz|yubor|tashla)$"));
        if (yozsin) {
            String n = t.matches(".*\\bdeb (yoz|yubor|tashla|jonat).*") ? t.replaceAll("\\bdeb (yoz|yubor|tashla|jonat).*", "")
                    : t.replaceAll("^(xabar |xat )?(yoz|yozgin|yubor|tashla|jonat)\\b", "").replaceAll("\\b(xabar|xat) (yoz|yubor|tashla)$", "");
            n = n.replaceAll("^(xabar|xat) ", "").trim();
            if (n.isEmpty()) {
                holat = Holat.XABAR_MATNI;
                gapir("Nima deb yozay?", this::tingla);
            } else xabarTasdiq(n);
            return true;
        }
        return false;
    }

    private void xabarTasdiq(String matn) {
        sora("Shu chatga «" + matn + "» yuboraymi?", () -> ekranda(x -> x.xabarYoz(matn)));
    }

    private boolean ilovami(String nom) {
        PackageManager pm = getPackageManager();
        for (ResolveInfo r : pm.queryIntentActivities(new Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER), 0))
            if (Matn.oxshash(nom, r.loadLabel(pm).toString()) >= 0.85) return true;
        return false;
    }

    /** buyruq tanilmadi: Gemini to'g'rilaydi yoki suhbatlashadi */
    private void notanish(String asl) {
        String kalit = getSharedPreferences("sozlama", MODE_PRIVATE).getString("kalit", "");
        if (kalit.isEmpty() || geminidan || !tarmoqBor()) {
            ayt("Tushunmadim: " + asl + (kalit.isEmpty() ? "\n(Suhbat uchun ilovada Gemini kalitini kiriting)" : ""),
                    TOPILMADI, this::tingla);
            return;
        }
        holatYozuvi.setText("O'ylayapman…");
        final String uslub = Tanishuv.uslub(this);
        oylayapti = true;
        new Thread(() -> {
            JSONObject j = Suhbat.sora(kalit, asl, uslub);
            h.post(() -> {
                oylayapti = false;
                if (isFinishing() || isDestroyed()) return;
                String b = j.optString("buyruq"), javobi = j.optString("javob");
                if (!b.isEmpty()) {
                    geminidan = true;
                    holatYozuvi.setText("Tushundim: " + b);
                    buyruq(Matn.toza(b), b);
                } else if (!javobi.isEmpty()) {
                    holat = Holat.BUYRUQ;
                    boolean erkin = Ovoz.sozlama(this).getBoolean("erkin", true);
                    gapir(javobi, true, erkin ? this::tingla : (Runnable) () -> tugadi(2500));
                } else ayt(j.optString("xato", "Tushunmadim") + " Qayta ayting.", TOPILMADI, this::tingla);
            });
        }).start();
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
            bajar(nom + " ochilyapti", OCHYAPMAN, () -> yur(i));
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
                toxtat();
                Intent o = pm.getLaunchIntentForPackage(p);
                if (o != null) bajar(l1 + " ochilyapti", BAJARAMAN, () -> yur(o));
            }));
        }
    }

    private void paketOch(String paket, String nom) {
        Intent ochish = getPackageManager().getLaunchIntentForPackage(paket);
        if (ochish == null) { ayt("Ocholmadim.", TOPILMADI, () -> tugadi(3000)); return; }
        bajar(nom + " ochilyapti", OCHYAPMAN, () -> yur(ochish));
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
        if (t.matches(".*(raqam|nomer|oxiri|oxirgi|tugaydigan).*") || Matn.sonSozlari(t) >= 4) t = Matn.raqamla(t);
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
        String nom = ismAjrat(t);
        if (nom.isEmpty()) { ayt("Kimga? Ismi bilan qayta ayting.", -1, this::tingla); return; }
        // "Aliga", "onamga", "Sardorning"
        String qisqa = kelishiksiz(nom);
        ArrayList<String> ismlar = new ArrayList<>();
        ismlar.add(qisqa);
        ismlar.add(nom);
        for (String x : taxminlar) {
            String y = Matn.toza(x);
            if (smsUchun) y = y.replaceAll("\\b(yoz|yubor|jonat)\\b.*$", "");
            String n = kelishiksiz(ismAjrat(y));
            if (!n.isEmpty()) ismlar.add(n);
        }
        List<Aloqa> mos = new ArrayList<>();
        for (Aloqa a : kontaktlar()) {
            a.ball = 0;
            for (int i = 0; i < ismlar.size(); i++)
                a.ball = Math.max(a.ball, Matn.oxshash(ismlar.get(i), a.nom) - (i > 1 ? 0.02 : 0));
            if (a.ball >= 0.58) mos.add(a);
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

    private static String ismAjrat(String t) {
        return t.replaceAll("\\b(sms|esemes|smsni|xabar|xat|yoz|yozing|yubor|jonat|telefon|qil|qiling|qongiroq|chaqir|menga|iltimos|raqamiga|raqamini|raqamni|nomeriga|ter|nomer)\\b", " ")
                .replaceAll("\\s+", " ").trim();
    }

    private static String kelishiksiz(String n) { return n.replaceAll("(ning nomeriga|ning|ga|ka|qa|ni)$", "").trim(); }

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
        sora(a.nom + " (" + a.raqam + ") ga qo'ng'iroq qilaymi?", () -> bajar(a.nom + " ga qo'ng'iroq qilyapman", QONGIROQ, () -> {
            String qayerga = "tel:" + Uri.encode(a.raqam);
            boolean mumkin = ruxsat(Manifest.permission.CALL_PHONE);
            yur(new Intent(mumkin ? Intent.ACTION_CALL : Intent.ACTION_DIAL, Uri.parse(qayerga)));
        }));
    }

    private void tasdiqSora() {
        holat = Holat.SMS_TASDIQ;
        tugmalar.removeAllViews();
        tugmalar.addView(tugma("Tasdiqlash", Color.rgb(30, 150, 90), v -> { toxtat(); yubor(); }));
        tugmalar.addView(tugma("Bekor qilish", Color.rgb(170, 50, 60), v -> { toxtat(); bekor(); }));
        ayt(smsKimga.nom + " (" + smsKimga.raqam + ")\n«" + smsMatni + "»\nTasdiqlaysizmi yoki bekor qilaymi?", YUBORAYMI, this::tingla);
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

    @Override protected void onResume() {
        super.onResume();
        qulfHolati();
        shar.onResume();
        Quloq.boshla(this);
    }
    @Override protected void onPause() {
        super.onPause();
        shar.onPause();
        tinglashniToxtat();
    }
    @Override protected void onDestroy() {
        toxtat();
        if (ovozchi != null) ovozchi.yop();
        unregisterReceiver(smsNatija);
        if (ochiq == this) ochiq = null;
        super.onDestroy();
    }
}
