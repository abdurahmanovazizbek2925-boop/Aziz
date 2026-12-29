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

/** 3D energiya shari: yorug' yadro, nuqtali qobiq va uchta halqa. Ovozga qarab jonlanadi. */
public class Shar extends GLSurfaceView implements GLSurfaceView.Renderer {
    private static final int QOBIQ = 2200, HALQA = 420, UCHQUN = 160, JAMI = QOBIQ + 3 * HALQA + UCHQUN + 1;
    volatile float kuch = 0;
    volatile float[] rang = {0.3f, 0.6f, 1f};
    private float silliq = 0;
    private final float[] hozirRang = {0.3f, 0.6f, 1f};
    private FloatBuffer nuqta;
    private int prog;
    private final float[] p = new float[16], m = new float[16], mvp = new float[16];
    private final long boshi = System.currentTimeMillis();

    public Shar(Context c) {
        super(c);
        setEGLContextClientVersion(2);
        setEGLConfigChooser(8, 8, 8, 8, 16, 0);
        getHolder().setFormat(PixelFormat.TRANSLUCENT);
        setZOrderOnTop(true);
        setRenderer(this);
    }

    @Override
    public void onSurfaceCreated(GL10 gl, EGLConfig cfg) {
        nuqta = ByteBuffer.allocateDirect(JAMI * 16).order(ByteOrder.nativeOrder()).asFloatBuffer();
        for (int i = 0; i < QOBIQ; i++) {
            double y = 1 - 2 * (i + 0.5) / QOBIQ, r = Math.sqrt(1 - y * y), a = i * 2.399963;
            nuqta(Math.cos(a) * r, y, Math.sin(a) * r, 0);
        }
        for (int k = 1; k <= 3; k++)
            for (int i = 0; i < HALQA; i++) {
                double a = i * 2 * Math.PI / HALQA;
                nuqta(Math.cos(a), 0, Math.sin(a), k);
            }
        java.util.Random t = new java.util.Random(7);
        for (int i = 0; i < UCHQUN; i++) {
            double y = 2 * t.nextDouble() - 1, a = t.nextDouble() * 6.283, r = Math.sqrt(1 - y * y);
            double q = 1.2 + t.nextDouble() * 0.45;
            nuqta(Math.cos(a) * r * q, y * q, Math.sin(a) * r * q, 4);
        }
        nuqta(0, 0, 0, 5);   // yadro nuri
        String v = "uniform mat4 u;uniform float t;uniform float k;uniform float px;attribute vec4 a;"
                + "varying float d;varying float tur;varying float y;"
                + "void main(){vec3 q=a.xyz;tur=a.w;float o=1.0;"
                + "if(tur<0.5){float w=sin(q.x*4.0+t*2.1)*sin(q.y*5.0-t*1.7)*sin(q.z*4.0+t*1.3);"
                + "o=0.86+0.02*sin(t*2.0)+w*(0.12+k*0.55)+k*0.08;}"
                + "else if(tur<3.5){float n=tur;float g=t*(0.35+n*0.17)+n*2.1;float e=n*1.05+sin(t*0.3+n)*0.3;"
                + "q=vec3(q.x*cos(g)-q.z*sin(g),0.0,q.x*sin(g)+q.z*cos(g));"
                + "q=vec3(q.x,-q.z*sin(e),q.z*cos(e));o=1.08+n*0.09+k*0.12*sin(t*8.0+n*2.0);}"
                + "else if(tur<4.5){float g=t*0.25;q=vec3(q.x*cos(g)-q.z*sin(g),q.y+sin(t+q.x*6.0)*0.04,q.x*sin(g)+q.z*cos(g));}"
                + "gl_Position=u*vec4(q*o,1.0);d=clamp((5.2-gl_Position.w)/2.4,0.0,1.0);y=q.y;"
                + "if(tur<0.5)gl_PointSize=px*(0.010+d*0.018+k*0.008);"
                + "else if(tur<3.5)gl_PointSize=px*(0.008+d*0.012);"
                + "else if(tur<4.5)gl_PointSize=px*(0.008+d*0.016)*(0.6+0.4*sin(t*3.0+a.x*20.0));"
                + "else gl_PointSize=px*(0.78+k*0.22+0.03*sin(t*2.0));}";
        String f = "precision mediump float;uniform vec3 c;varying float d;varying float tur;varying float y;"
                + "void main(){float r=length(gl_PointCoord-0.5)*2.0;if(r>1.0)discard;"
                + "vec3 b=mix(vec3(0.72,0.30,1.0),vec3(0.15,0.90,1.0),clamp(y*0.6+0.5,0.0,1.0));"
                + "vec3 col=mix(b,c,0.45);float al;"
                + "if(tur>4.5){float g=1.0-r;al=g*g*0.85;col=mix(c,vec3(1.0),g*g*g);}"
                + "else{al=(1.0-r*r)*(0.18+0.82*d);col+=vec3(d*d*0.35);"
                + "if(tur>0.5&&tur<3.5)al*=0.75;}"
                + "gl_FragColor=vec4(col,al);}";
        prog = GLES20.glCreateProgram();
        GLES20.glAttachShader(prog, shader(GLES20.GL_VERTEX_SHADER, v));
        GLES20.glAttachShader(prog, shader(GLES20.GL_FRAGMENT_SHADER, f));
        GLES20.glLinkProgram(prog);
    }

    private void nuqta(double x, double y, double z, double w) {
        nuqta.put((float) x).put((float) y).put((float) z).put((float) w);
    }

    private static int shader(int tur, String kod) {
        int s = GLES20.glCreateShader(tur);
        GLES20.glShaderSource(s, kod);
        GLES20.glCompileShader(s);
        int[] ok = new int[1];
        GLES20.glGetShaderiv(s, GLES20.GL_COMPILE_STATUS, ok, 0);
        if (ok[0] == 0) android.util.Log.e("Shar", "shader: " + GLES20.glGetShaderInfoLog(s));
        return s;
    }

    private float px = 300;

    @Override
    public void onSurfaceChanged(GL10 gl, int w, int h) {
        GLES20.glViewport(0, 0, w, h);
        px = Math.min(w, h);
        float n = (float) w / h;
        float q = n < 1 ? 1 / n : 1;
        Matrix.frustumM(p, 0, -n * q * 0.55f, n * q * 0.55f, -q * 0.55f, q * 0.55f, 1.4f, 10);
    }

    @Override
    public void onDrawFrame(GL10 gl) {
        float t = (System.currentTimeMillis() - boshi) / 1000f;
        silliq += (kuch - silliq) * 0.25f;
        float[] maqsad = rang;
        for (int i = 0; i < 3; i++) hozirRang[i] += (maqsad[i] - hozirRang[i]) * 0.08f;
        GLES20.glClearColor(0, 0, 0, 0);
        GLES20.glClear(GLES20.GL_COLOR_BUFFER_BIT | GLES20.GL_DEPTH_BUFFER_BIT);
        GLES20.glEnable(GLES20.GL_BLEND);
        GLES20.glBlendFuncSeparate(GLES20.GL_SRC_ALPHA, GLES20.GL_ONE, GLES20.GL_ONE, GLES20.GL_ONE_MINUS_SRC_ALPHA);
        Matrix.setIdentityM(m, 0);
        Matrix.translateM(m, 0, 0, 0, -4);
        Matrix.rotateM(m, 0, 18, 1, 0, 0);
        Matrix.rotateM(m, 0, t * 18, 0, 1, 0);
        Matrix.multiplyMM(mvp, 0, p, 0, m, 0);
        GLES20.glUseProgram(prog);
        GLES20.glUniformMatrix4fv(GLES20.glGetUniformLocation(prog, "u"), 1, false, mvp, 0);
        GLES20.glUniform1f(GLES20.glGetUniformLocation(prog, "t"), t);
        GLES20.glUniform1f(GLES20.glGetUniformLocation(prog, "k"), silliq);
        GLES20.glUniform1f(GLES20.glGetUniformLocation(prog, "px"), px);
        GLES20.glUniform3fv(GLES20.glGetUniformLocation(prog, "c"), 1, hozirRang, 0);
        int a = GLES20.glGetAttribLocation(prog, "a");
        nuqta.position(0);
        GLES20.glEnableVertexAttribArray(a);
        GLES20.glVertexAttribPointer(a, 4, GLES20.GL_FLOAT, false, 0, nuqta);
        GLES20.glDrawArrays(GLES20.GL_POINTS, 0, JAMI);
    }
}
