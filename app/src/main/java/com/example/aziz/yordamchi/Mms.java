package com.example.aziz.yordamchi;

import ai.onnxruntime.*;
import android.content.Context;
import org.json.JSONObject;
import java.io.*;
import java.nio.*;
import java.util.*;

/** Telefon ichidagi o'zbekcha ovoz (facebook/mms-tts-uzb, CC-BY-NC): kalitsiz, limitsiz, internetsiz. */
final class Mms {
    private static OrtSession sessiya;
    private static JSONObject lugat;

    static volatile String xato;

    private static OrtSession.SessionOptions tezkor() throws OrtException {
        OrtSession.SessionOptions o = new OrtSession.SessionOptions();
        o.setIntraOpNumThreads(Math.max(2, Math.min(4, Runtime.getRuntime().availableProcessors())));
        return o;
    }

    static void tayyorla(Context c) { yarat(c, "a", "tayyorlov.wav"); }

    static synchronized File yarat(Context c, String matn, String nom) {
        try {
            xato = null;
            OrtEnvironment env = OrtEnvironment.getEnvironment();
            if (sessiya == null) {
                File m = new File(c.getFilesDir(), "mms1.onnx");
                if (!m.exists()) {
                    File v = new File(c.getFilesDir(), "mms1.tmp");
                    try (InputStream i = c.getAssets().open("mms/model.onnx"); OutputStream o = new FileOutputStream(v)) { kochir(i, o); }
                    v.renameTo(m);
                }
                ByteArrayOutputStream b = new ByteArrayOutputStream();
                try (InputStream i = c.getAssets().open("mms/vocab.json")) { kochir(i, b); }
                lugat = new JSONObject(b.toString("UTF-8"));
                sessiya = env.createSession(m.getPath(), tezkor());
            }
            ByteArrayOutputStream pcm = new ByteArrayOutputStream();
            // uzun matn gaplarga bo'linadi
            for (String gap : matn.split("(?<=[.!?\\n])")) {
                List<Long> ids = new ArrayList<>();
                ids.add(0L);
                for (char h : Kirill.ogir(gap).toCharArray()) {
                    if (!lugat.has(String.valueOf(h))) continue;
                    ids.add((long) lugat.getInt(String.valueOf(h)));
                    ids.add(0L);
                }
                if (ids.size() < 5) continue;
                long[][] kirish = new long[1][ids.size()], niqob = new long[1][ids.size()];
                for (int i = 0; i < ids.size(); i++) { kirish[0][i] = ids.get(i); niqob[0][i] = 1; }
                try (OnnxTensor a = OnnxTensor.createTensor(env, kirish); OnnxTensor n = OnnxTensor.createTensor(env, niqob);
                     OrtSession.Result r = sessiya.run(Map.of("input_ids", a, "attention_mask", n))) {
                    for (float x : ((float[][]) r.get(0).getValue())[0]) {
                        int s = (int) (Math.max(-1f, Math.min(1f, x * 2f)) * 32767);
                        pcm.write(s); pcm.write(s >> 8);
                    }
                }
                pcm.write(new byte[9600]);
            }
            if (pcm.size() == 0) return null;
            ByteBuffer h = ByteBuffer.allocate(44).order(ByteOrder.LITTLE_ENDIAN);
            h.put("RIFF".getBytes()).putInt(36 + pcm.size()).put("WAVEfmt ".getBytes()).putInt(16).putShort((short) 1)
                    .putShort((short) 1).putInt(16000).putInt(32000).putShort((short) 2).putShort((short) 16)
                    .put("data".getBytes()).putInt(pcm.size());
            File f = new File(c.getCacheDir(), nom);
            try (OutputStream o = new FileOutputStream(f)) { o.write(h.array()); pcm.writeTo(o); }
            return f;
        } catch (Throwable e) {
            android.util.Log.e("Mms", "ovoz", e);
            xato = String.valueOf(e);
            return null;
        }
    }

    private static void kochir(InputStream i, OutputStream o) throws IOException {
        byte[] b = new byte[1 << 16];
        for (int n; (n = i.read(b)) > 0; ) o.write(b, 0, n);
    }
}
