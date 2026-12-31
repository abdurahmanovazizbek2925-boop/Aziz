package com.example.namangan;

import android.app.Activity;
import android.opengl.GLSurfaceView;
import android.os.Bundle;
import android.view.View;
import android.view.WindowManager;
import android.widget.FrameLayout;

public class MainActivity extends Activity {
    private Oyin oyin;
    private Ovoz ovoz;
    private GLSurfaceView gl;

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        Dunyo dunyo;
        try {
            dunyo = new Dunyo(getAssets().open("shahar.bin"));
        } catch (java.io.IOException e) {
            throw new RuntimeException(e);
        }
        oyin = new Oyin(getSharedPreferences("namangan", MODE_PRIVATE), dunyo);
        oyin.kadr(getIntent().getIntExtra("kadr", 0));
        gl = new GLSurfaceView(this);
        gl.setEGLContextClientVersion(2);
        gl.setRenderer(new Chizuvchi(oyin));
        FrameLayout f = new FrameLayout(this);
        f.addView(gl);
        f.addView(new Boshqaruv(this, oyin));
        setContentView(f);
        ovoz = new Ovoz(oyin);
        ovoz.start();
    }

    @Override
    public void onWindowFocusChanged(boolean bor) {
        super.onWindowFocusChanged(bor);
        getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
                | View.SYSTEM_UI_FLAG_FULLSCREEN | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION);
    }

    @Override
    protected void onPause() {
        super.onPause();
        oyin.yurdi = false;
        oyin.saqla();
        gl.onPause();
    }

    @Override
    protected void onResume() {
        super.onResume();
        oyin.yurdi = true;
        gl.onResume();
    }

    @Override
    protected void onDestroy() {
        ovoz.toxta();
        super.onDestroy();
    }
}
