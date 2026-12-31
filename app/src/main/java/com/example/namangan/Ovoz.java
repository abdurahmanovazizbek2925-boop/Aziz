package com.example.namangan;

import android.media.AudioAttributes;
import android.media.AudioFormat;
import android.media.AudioTrack;
import java.util.Random;

/** Ovozlar dastur ichida hosil qilinadi: motor, sirpanish, zarba, start signali. */
class Ovoz extends Thread {
    private static final int R = 22050;
    private volatile boolean yur = true;
    private final Oyin o;

    Ovoz(Oyin o) { this.o = o; }

    void toxta() { yur = false; }

    @Override
    public void run() {
        int min = AudioTrack.getMinBufferSize(R, AudioFormat.CHANNEL_OUT_MONO, AudioFormat.ENCODING_PCM_16BIT);
        AudioTrack a = new AudioTrack.Builder()
                .setAudioAttributes(new AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_GAME).build())
                .setAudioFormat(new AudioFormat.Builder().setSampleRate(R).setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                        .setChannelMask(AudioFormat.CHANNEL_OUT_MONO).build())
                .setBufferSizeInBytes(Math.max(min, 2048)).build();
        a.play();
        short[] b = new short[512];
        Random r = new Random();
        double f1 = 0, f2 = 0, silliq = 60, sig = 0;
        float shovqin = 0, urish = 0, dingV = 0;
        int ding = 0, zarba = 0;
        while (yur) {
            if (!o.yurdi) { try { Thread.sleep(50); } catch (InterruptedException e) { break; } continue; }
            Oyin.Mashina m = o.mingan;
            float v = m == null ? 0 : Math.abs(m.v);
            double hz = 55 + (v % 13) / 13.0 * 70 + v * 1.4;
            float baland = m == null ? 0 : .16f + Math.min(.14f, v / 150);
            if (o.ding != ding) { ding = o.ding; dingV = .3f; }
            if (o.zarba != zarba) { zarba = o.zarba; urish = 1; }
            boolean bip = o.signal && m != null;
            for (int i = 0; i < b.length; i++) {
                silliq += (hz - silliq) * 0.002;
                f1 = (f1 + silliq / R) % 1;
                f2 = (f2 + silliq * 0.5 / R) % 1;
                float n = r.nextFloat() * 2 - 1;
                shovqin += (n - shovqin) * 0.2f;
                double x = ((f1 * 2 - 1) * 0.5 + (f2 < 0.5 ? 0.3 : -0.3) + shovqin * 0.25) * baland;
                if (urish > .01f) { x += shovqin * urish * 1.2; urish *= .9995f; }
                if (dingV > 0) { sig += 1320.0 / R; x += Math.sin(sig * 2 * Math.PI) * dingV; dingV -= 1f / R; }
                if (bip) { sig += 415.0 / R; x += Math.signum(Math.sin(sig * 2 * Math.PI)) * .22; }
                b[i] = (short) (Math.max(-1, Math.min(1, x)) * 30000);
            }
            a.write(b, 0, b.length);
        }
        a.release();
    }
}
