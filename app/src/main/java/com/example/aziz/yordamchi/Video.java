package com.example.aziz.yordamchi;

import android.content.ContentValues;
import android.content.Intent;
import android.graphics.Color;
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
import android.widget.TextView;
import android.widget.Toast;

import androidx.media3.common.Effect;
import androidx.media3.common.MediaItem;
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
import java.io.OutputStream;
import java.util.ArrayList;
import java.util.List;

/** Kliplarni ulab, yozuv va musiqa qo'shib 9:16 video yasaydi. */
public class Video extends Oyna {
    private final List<Uri> kliplar = new ArrayList<>();
    private Uri musiqa, tayyor;
    private EditText yozuv;
    private TextView holat;
    private Button ulash;
    private Transformer ishchi;

    @Override protected void onCreate(Bundle b) {
        super.onCreate(b);
        yasa("🎬 Video yasash");
        holat = pufak("1) Videolarni tartib bilan tanlang. 2) Xohlasangiz yozuv va musiqa qo'shing. 3) Yasash.", false);
        tugma(ich, "Videolarni tanlash", () -> tanla("video/*", 1, true));
        tugma(ich, "Musiqa tanlash (ixtiyoriy)", () -> tanla("audio/*", 2, false));
        yozuv = maydon(ich, "Video ustidagi yozuv (ixtiyoriy)");
        tugma(ich, "✨ Yasash", this::yasash);
        ulash = tugma(ich, "Instagramga ulashish", () -> Tahlil.ulash(this, tayyor));
        ulash.setEnabled(false);
    }

    private void tanla(String tur, int kod, boolean kop) {
        Intent i = new Intent(Intent.ACTION_GET_CONTENT).setType(tur).addCategory(Intent.CATEGORY_OPENABLE)
                .putExtra(Intent.EXTRA_ALLOW_MULTIPLE, kop);
        try { startActivityForResult(i, kod); }
        catch (Exception e) { Toast.makeText(this, "Fayl tanlab bo'lmadi", Toast.LENGTH_SHORT).show(); }
    }

    @Override protected void onActivityResult(int kod, int natija, Intent d) {
        if (natija != RESULT_OK || d == null) return;
        List<Uri> l = Tahlil.uriler(d);
        if (l.isEmpty()) return;
        if (kod == 1) { kliplar.clear(); kliplar.addAll(l); } else musiqa = l.get(0);
        holat.setText(kliplar.size() + " ta video tanlandi" + (musiqa != null ? ", musiqa bor" : ""));
    }

    private void yasash() {
        if (kliplar.isEmpty()) { holat.setText("Avval video tanlang."); return; }
        if (ishchi != null) return;
        List<Effect> effekt = new ArrayList<>();
        effekt.add(Presentation.createForWidthAndHeight(720, 1280, Presentation.LAYOUT_SCALE_TO_FIT));
        String s = yozuv.getText().toString().trim();
        if (!s.isEmpty()) {
            SpannableString m = new SpannableString(" " + s + " ");
            for (Object o : new Object[]{new AbsoluteSizeSpan(56), new ForegroundColorSpan(Color.WHITE), new BackgroundColorSpan(0x99000000)})
                m.setSpan(o, 0, m.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
            effekt.add(new OverlayEffect(ImmutableList.of(TextOverlay.createStaticTextOverlay(m,
                    new OverlaySettings.Builder().setBackgroundFrameAnchor(0f, -0.65f).build()))));
        }
        List<EditedMediaItem> qator = new ArrayList<>();
        for (Uri u : kliplar)
            qator.add(new EditedMediaItem.Builder(MediaItem.fromUri(u))
                    .setRemoveAudio(musiqa != null)
                    .setEffects(new Effects(ImmutableList.of(), ImmutableList.copyOf(effekt))).build());
        List<EditedMediaItemSequence> ketma = new ArrayList<>();
        ketma.add(new EditedMediaItemSequence(qator));
        if (musiqa != null) ketma.add(new EditedMediaItemSequence(ImmutableList.of(
                new EditedMediaItem.Builder(MediaItem.fromUri(musiqa)).setRemoveVideo(true).build()), true));
        Composition c = new Composition.Builder(ketma).experimentalSetForceAudioTrack(true).build();
        File fayl = new File(getCacheDir(), "tayyor.mp4");
        ishchi = new Transformer.Builder(this).addListener(new Transformer.Listener() {
            @Override public void onCompleted(Composition comp, ExportResult r) { ishchi = null; saqla(fayl); }
            @Override public void onError(Composition comp, ExportResult r, ExportException e) {
                ishchi = null;
                holat.setText("Video yasalmadi: " + e.getErrorCodeName());
            }
        }).build();
        holat.setText("Yasalyapti… oynani yopmang.");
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
            holat.setText("Tayyor ✅ Galereyada: Movies / AI Aziz");
        } catch (Exception e) { holat.setText("Saqlab bo'lmadi."); }
    }

    @Override protected void onDestroy() {
        if (ishchi != null) ishchi.cancel();
        super.onDestroy();
    }
}
