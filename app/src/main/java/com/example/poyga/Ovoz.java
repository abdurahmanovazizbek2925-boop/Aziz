package com.example.poyga;

import android.media.AudioAttributes;
import android.media.AudioFormat;
import android.media.AudioTrack;
import java.util.Random;

/** Ovozlar dastur ichida hosil qilinadi: motor, sirpanish, zarba, start signali. */
class Ovoz extends Thread {
    private static final int R = 22050;
    private volatile boolean yur = true;
    private final Game g;

    Ovoz(Game g) { this.g = g; }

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
        double f1 = 0, f2 = 0, silliq = 0, signal = 0;
        float shovqin = 0, zarba = 0;
        int oxirgi = 4;
        float signalVaqt = 0, signalHz = 0;
        while (yur) {
            if (!g.yurdi) { try { Thread.sleep(50); } catch (InterruptedException e) { break; } continue; }
            Mashina c = g.m[g.men];
            float v = Math.abs(c.tezlik);
            double uzatma = v < 1 ? 0 : (v % 13) / 13.0;               // uzatmalar qutisi
            double hz = g.sanoq > 0 ? (g.gaz ? 110 : 55) : 55 + uzatma * 75 + v * 1.4;
            int son = (int) Math.ceil(g.sanoq);
            if (son != oxirgi && son <= 3 && son >= 0) { oxirgi = son; signalHz = son == 0 ? 880 : 440; signalVaqt = son == 0 ? 0.5f : 0.18f; }
            boolean sirpan = (g.chap || g.ong) && v > 30;
            if (g.zarba > 0.9f) zarba = 1;
            float baland = g.gaz ? 0.34f : 0.2f;
            for (int i = 0; i < b.length; i++) {
                silliq += (hz - silliq) * 0.002;
                f1 = (f1 + silliq / R) % 1;
                f2 = (f2 + silliq * 0.5 / R) % 1;
                float n = r.nextFloat() * 2 - 1;
                shovqin += (n - shovqin) * 0.2f;
                double x = ((f1 * 2 - 1) * 0.5 + (f2 < 0.5 ? 0.35 : -0.35) + shovqin * 0.25) * baland;
                if (sirpan) x += (n - shovqin) * 0.09;
                if (zarba > 0.01f) { x += shovqin * zarba * 1.2; zarba *= 0.9995f; }
                if (signalVaqt > 0) { signal += signalHz / R; x += Math.sin(signal * 2 * Math.PI) * 0.3; signalVaqt -= 1f / R; }
                b[i] = (short) (Math.max(-1, Math.min(1, x)) * 30000);
            }
            a.write(b, 0, b.length);
        }
        a.release();
    }
}
