package com.example.aziz.yordamchi;

import android.content.Context;
import android.graphics.PixelFormat;
import android.opengl.GLES20;
import android.opengl.GLSurfaceView;
import android.opengl.Matrix;

import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.FloatBuffer;

import javax.microedition.khronos.egl.EGLConfig;
import javax.microedition.khronos.opengles.GL10;

/** 3D nuqtali shar: aylanadi, ovozga qarab kattalashadi, holatga qarab rangi o'zgaradi. */
public class Shar extends GLSurfaceView implements GLSurfaceView.Renderer {
    private static final int N = 1400;
    volatile float kuch = 0;
    volatile float[] rang = {0.3f, 0.6f, 1f};
    private float silliq = 0;
    private FloatBuffer nuqta;
    private int prog;
    private final float[] p = new float[16], m = new float[16], mvp = new float[16];
    private final long boshi = System.currentTimeMillis();

    public Shar(Context c) {
        super(c);
        setEGLContextClientVersion(2);
        setEGLConfigChooser(8, 8, 8, 8, 16, 0);
        getHolder().setFormat(PixelFormat.TRANSLUCENT);
        setZOrderOnTop(false);
        setRenderer(this);
    }

    @Override
    public void onSurfaceCreated(GL10 gl, EGLConfig cfg) {
        nuqta = ByteBuffer.allocateDirect(N * 12).order(ByteOrder.nativeOrder()).asFloatBuffer();
        for (int i = 0; i < N; i++) {
            double y = 1 - 2 * (i + 0.5) / N, r = Math.sqrt(1 - y * y), a = i * 2.399963;
            nuqta.put((float) (Math.cos(a) * r)).put((float) y).put((float) (Math.sin(a) * r));
        }
        String v = "uniform mat4 u;uniform float t;uniform float k;attribute vec3 a;varying float d;"
                + "void main(){float s=1.0+0.06*sin(t*2.0+a.y*5.0)+k*0.35*sin(t*9.0+a.x*7.0+a.z*5.0);"
                + "gl_Position=u*vec4(a*s,1.0);d=clamp(1.0-(gl_Position.w-3.0)/2.0,0.0,1.0);"
                + "gl_PointSize=4.0+d*9.0+k*6.0;}";
        String f = "precision mediump float;uniform vec3 c;varying float d;"
                + "void main(){float r=length(gl_PointCoord-0.5);if(r>0.5)discard;"
                + "gl_FragColor=vec4(c+vec3(d*0.35),(1.0-r*1.6)*(0.25+0.75*d));}";
        prog = GLES20.glCreateProgram();
        GLES20.glAttachShader(prog, shader(GLES20.GL_VERTEX_SHADER, v));
        GLES20.glAttachShader(prog, shader(GLES20.GL_FRAGMENT_SHADER, f));
        GLES20.glLinkProgram(prog);
    }

    private static int shader(int tur, String kod) {
        int s = GLES20.glCreateShader(tur);
        GLES20.glShaderSource(s, kod);
        GLES20.glCompileShader(s);
        return s;
    }

    @Override
    public void onSurfaceChanged(GL10 gl, int w, int h) {
        GLES20.glViewport(0, 0, w, h);
        float n = (float) w / h;
        float q = n < 1 ? 1 / n : 1;
        Matrix.frustumM(p, 0, -n * q * 0.5f, n * q * 0.5f, -q * 0.5f, q * 0.5f, 1.4f, 10);
    }

    @Override
    public void onDrawFrame(GL10 gl) {
        float t = (System.currentTimeMillis() - boshi) / 1000f;
        silliq += (kuch - silliq) * 0.2f;
        GLES20.glClearColor(0.03f, 0.04f, 0.10f, 1);
        GLES20.glClear(GLES20.GL_COLOR_BUFFER_BIT | GLES20.GL_DEPTH_BUFFER_BIT);
        GLES20.glEnable(GLES20.GL_BLEND);
        GLES20.glBlendFunc(GLES20.GL_SRC_ALPHA, GLES20.GL_ONE);
        Matrix.setIdentityM(m, 0);
        Matrix.translateM(m, 0, 0, 0, -4);
        Matrix.rotateM(m, 0, 18, 1, 0, 0);
        Matrix.rotateM(m, 0, t * 22, 0, 1, 0);
        Matrix.multiplyMM(mvp, 0, p, 0, m, 0);
        GLES20.glUseProgram(prog);
        GLES20.glUniformMatrix4fv(GLES20.glGetUniformLocation(prog, "u"), 1, false, mvp, 0);
        GLES20.glUniform1f(GLES20.glGetUniformLocation(prog, "t"), t);
        GLES20.glUniform1f(GLES20.glGetUniformLocation(prog, "k"), silliq);
        GLES20.glUniform3fv(GLES20.glGetUniformLocation(prog, "c"), 1, rang, 0);
        int a = GLES20.glGetAttribLocation(prog, "a");
        nuqta.position(0);
        GLES20.glEnableVertexAttribArray(a);
        GLES20.glVertexAttribPointer(a, 3, GLES20.GL_FLOAT, false, 0, nuqta);
        GLES20.glDrawArrays(GLES20.GL_POINTS, 0, N);
    }
}
