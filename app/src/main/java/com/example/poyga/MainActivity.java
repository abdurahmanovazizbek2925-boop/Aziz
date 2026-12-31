package com.example.poyga;

import android.app.Activity;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.opengl.GLSurfaceView;
import android.os.Bundle;
import android.os.Handler;
import android.view.Gravity;
import android.view.View;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

public class MainActivity extends Activity {
    private int karta = 0;
    private Game game;
    private Ovoz ovoz;
    private GLSurfaceView gl;
    private Net net;
    private final Handler h = new Handler();

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        menyu();
    }

    private LinearLayout ustun() {
        LinearLayout l = new LinearLayout(this);
        l.setOrientation(LinearLayout.VERTICAL);
        l.setGravity(Gravity.CENTER);
        l.setBackground(new GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM, new int[]{0xFF2B3F73, 0xFF0D1326}));
        return l;
    }

    private TextView matn(String s, int katta) {
        TextView t = new TextView(this);
        t.setText(s);
        t.setTextSize(katta);
        t.setTextColor(Color.WHITE);
        t.setGravity(Gravity.CENTER);
        t.setPadding(10, 10, 10, 10);
        return t;
    }

    private Button tugma(String s, int rang, View.OnClickListener bos) {
        Button x = new Button(this);
        x.setText(s);
        x.setTextSize(17);
        x.setTextColor(Color.WHITE);
        GradientDrawable d = new GradientDrawable();
        d.setColor(rang);
        d.setCornerRadius(40);
        x.setBackground(d);
        x.setPadding(40, 10, 40, 10);
        x.setOnClickListener(bos);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-2, -2);
        lp.setMargins(12, 10, 12, 10);
        x.setLayoutParams(lp);
        return x;
    }

    private void menyu() {
        yopish();
        LinearLayout l = ustun();
        l.addView(matn("🏁 POYGA 3D", 36));
        LinearLayout k = new LinearLayout(this);
        k.setGravity(Gravity.CENTER);
        int[] rang = {0xFF3D7A4A, 0xFFC98A2E, 0xFF5B8FD1, 0xFF6B3FA8};
        Button[] t = new Button[4];
        for (int i = 0; i < 4; i++) {
            final int n = i;
            t[i] = tugma(Trek.NOMI[i], rang[i], v -> {
                karta = n;
                for (int j = 0; j < 4; j++) t[j].setAlpha(j == n ? 1f : .4f);
            });
            t[i].setAlpha(i == karta ? 1f : .4f);
            k.addView(t[i]);
        }
        l.addView(k);
        l.addView(tugma("BOTLAR BILAN", 0xFFE8323C, v -> oyna(karta, 0, null)));
        LinearLayout d = new LinearLayout(this);
        d.setGravity(Gravity.CENTER);
        d.addView(tugma("XONA OCHISH", 0xFF1E88E5, v -> xona(true)));
        d.addView(tugma("DO'STGA ULANISH", 0xFF00897B, v -> xona(false)));
        l.addView(d);
        l.addView(matn("Do'stlar bilan: hammangiz bitta Wi-Fi yoki hotspotda bo'ling", 13));
        setContentView(l);
    }

    private void xona(boolean host) {
        try {
            net = new Net(host, karta);
        } catch (Exception e) {
            Toast.makeText(this, "Tarmoq ochilmadi", Toast.LENGTH_LONG).show();
            return;
        }
        final Net n = net;
        LinearLayout l = ustun();
        TextView holat = matn(host ? "Xona ochildi. O'yinchilar: 1" : "Xona qidirilyapti...", 24);
        l.addView(holat);
        if (host) l.addView(tugma("BOSHLASH", 0xFF35A853, v -> {
            n.boshlandi = true;
            oyna(n.karta, 0, n);
        }));
        l.addView(tugma("ORQAGA", 0xFF555B6E, v -> menyu()));
        setContentView(l);
        h.post(new Runnable() {
            @Override
            public void run() {
                if (net != n || game != null) return;
                if (host) holat.setText("Xona ochildi (" + Trek.NOMI[n.karta] + "). O'yinchilar: " + n.odam);
                else if (n.men > 0) {
                    holat.setText("Ulandi! Xona egasi boshlashini kuting...");
                    if (n.boshlandi) { oyna(n.karta, n.men, n); return; }
                }
                // mehmon start xabarini kutadi
                h.postDelayed(this, 200);
            }
        });
    }

    private void oyna(int k, int men, Net n) {
        game = new Game(k, men, n);
        gl = new GLSurfaceView(this);
        gl.setEGLContextClientVersion(2);
        gl.setRenderer(new Chizuvchi(game));
        FrameLayout f = new FrameLayout(this);
        f.addView(gl);
        f.addView(new Boshqaruv(this, game, this::menyu));
        setContentView(f);
        getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
                | View.SYSTEM_UI_FLAG_FULLSCREEN | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION);
        ovoz = new Ovoz(game);
        ovoz.start();
    }

    private void yopish() {
        if (ovoz != null) ovoz.toxta();
        if (net != null) net.yop();
        ovoz = null;
        net = null;
        game = null;
        gl = null;
    }

    @Override
    protected void onPause() {
        super.onPause();
        if (game != null) game.yurdi = false;
        if (gl != null) gl.onPause();
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (game != null) game.yurdi = true;
        if (gl != null) gl.onResume();
    }

    @Override
    public void onBackPressed() {
        if (game != null || net != null) menyu();
        else super.onBackPressed();
    }

    @Override
    protected void onDestroy() {
        yopish();
        super.onDestroy();
    }
}
