package com.example.namangan;

import android.opengl.GLES20;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.FloatBuffer;

/** 3D shakllar va shaderlar. */
class Shakl {
    /** uchburchaklar to'plami: x,y,z, normal, rang */
    static class Tor {
        float[] v = new float[640];
        int n;
        FloatBuffer f;
        int soni, vbo;

        void uch(float[] a, float[] b, float[] c, float[] r, float yor) {
            float ux = b[0]-a[0], uy = b[1]-a[1], uz = b[2]-a[2], wx = c[0]-a[0], wy = c[1]-a[1], wz = c[2]-a[2];
            float nx = uy*wz-uz*wy, ny = uz*wx-ux*wz, nz = ux*wy-uy*wx;
            float l = (float) Math.sqrt(nx*nx+ny*ny+nz*nz);
            if (l < 1e-6f) return;
            if (n + 30 > v.length) v = java.util.Arrays.copyOf(v, v.length * 2);
            nuqta(a, nx/l, ny/l, nz/l, r, yor);
            nuqta(b, nx/l, ny/l, nz/l, r, yor);
            nuqta(c, nx/l, ny/l, nz/l, r, yor);
        }

        private void nuqta(float[] p, float x, float y, float z, float[] r, float yor) {
            v[n++] = p[0]; v[n++] = p[1]; v[n++] = p[2]; v[n++] = x; v[n++] = y; v[n++] = z;
            v[n++] = r[0]; v[n++] = r[1]; v[n++] = r[2]; v[n++] = yor;
        }

        void tort(float[] a, float[] b, float[] c, float[] d, float[] r, float yor) { uch(a, b, c, r, yor); uch(a, c, d, r, yor); }

        /** pastki va ustki kengligi har xil quti (old tomoni +z) */
        void quti(float x, float y, float z, float w, float h, float d, float ust, float[] r, float yor) {
            float a = w/2, b = d/2, ua = a*ust, ub = b*ust, t = y+h;
            float[] p0={x-a,y,z-b}, p1={x+a,y,z-b}, p2={x+a,y,z+b}, p3={x-a,y,z+b};
            float[] q0={x-ua,t,z-ub}, q1={x+ua,t,z-ub}, q2={x+ua,t,z+ub}, q3={x-ua,t,z+ub};
            tort(q0,q3,q2,q1,r,yor);
            tort(p3,p2,q2,q3,r,yor);
            tort(p1,p0,q0,q1,r,yor);
            tort(p2,p1,q1,q2,r,yor);
            tort(p0,p3,q3,q0,r,yor);
        }

        Tor tayyor() {
            soni = n / 10;
            f = ByteBuffer.allocateDirect(Math.max(4, n * 4)).order(ByteOrder.nativeOrder()).asFloatBuffer();
            f.put(v, 0, n);
            v = null;
            return this;
        }
    }

    static float[] c(float r, float g, float b) { return new float[]{r, g, b}; }

    /** yumaloq kesimli silliq kuzov: har bo'lim {z, yarim eni, pasti, tepasi} */
    static void kuzov(Tor t, float[][] b, float[] r, float yor) {
        int n = 20;
        for (int i = 0; i + 1 < b.length; i++)
            for (int j = 0; j < n; j++) {
                float[] p0 = halqa(b[i], j, n), p1 = halqa(b[i], j+1, n), p2 = halqa(b[i+1], j+1, n), p3 = halqa(b[i+1], j, n);
                t.tort(p0, p1, p2, p3, r, yor);
            }
        for (int e = 0; e < b.length; e += b.length - 1) {
            float[] m = {0, (b[e][2] + b[e][3]) / 2, b[e][0]};
            for (int j = 0; j < n; j++) t.uch(m, halqa(b[e], j, n), halqa(b[e], j+1, n), r, yor);
        }
    }

    static float[] halqa(float[] b, int j, int n) {
        double a = Math.PI * 2 * j / n;
        double co = Math.cos(a), si = Math.sin(a);
        float x = (float) (Math.signum(co) * Math.pow(Math.abs(co), .55)) * b[1];
        float y = (b[2] + b[3]) / 2 + (float) (Math.signum(si) * Math.pow(Math.abs(si), .6)) * (b[3] - b[2]) / 2;
        return new float[]{x, y, b[0]};
    }

    private static final String SHOVQIN =
            "float h(vec2 p){ return fract(sin(dot(p,vec2(12.9898,78.233)))*43758.5453); }"
          + "float sh(vec2 p){ vec2 i=floor(p), f=fract(p); f=f*f*(3.0-2.0*f);"
          + "return mix(mix(h(i),h(i+vec2(1.0,0.0)),f.x), mix(h(i+vec2(0.0,1.0)),h(i+vec2(1.0,1.0)),f.x), f.y); }";

    static final String VS = "uniform mat4 uMVP,uM; attribute vec3 aP,aN; attribute vec4 aC; varying vec3 vN,vW; varying vec4 vC;"
          + "void main(){ vW=(uM*vec4(aP,1.0)).xyz; vN=(uM*vec4(aN,0.0)).xyz; vC=aC; gl_Position=uMVP*vec4(aP,1.0); }";

    static final String FS = "precision highp float; uniform vec3 uTuman,uKoz,uOsmon,uQ,uQR,uMuhit,uBarg; uniform float uChaq,uNam,uAks,uKech,uQor,uIch;"
          + "varying vec3 vN,vW; varying vec4 vC;" + SHOVQIN
          + "void main(){ vec3 n=normalize(vN); vec3 v=normalize(uKoz-vW); vec3 rang=vC.rgb; float alfa=1.0; float nam=0.0;"
          + "bool yol = vC.a<-0.45 && vC.a>-0.55; bool yer = vC.a<-0.25 && vC.a>-0.35;"
          + "bool oynak = vC.a<-0.68 && vC.a>-0.72; bool barg = vC.a<-0.12 && vC.a>-0.18;"
          + "if(barg){ rang=uBarg*vC.r*(0.75+0.5*sh(vW.xz*3.0+vW.y*2.0)); }"
          + "if(yol){"                                             // shovqinli asfalt, yoriq, chok, ho'l joy
          + " vec2 p=vW.xz; float don=sh(p*7.0); rang*=0.78+0.3*don+0.2*sh(p*0.6);"
          + " float yoriq=1.0-smoothstep(0.0,0.035,abs(sh(p*0.55)+0.3*sh(p*2.3)-0.65)); yoriq*=step(0.55,sh(p*0.09));"
          + " rang*=1.0-0.18*yoriq;"
          + " nam=smoothstep(0.38,0.62,sh(p*0.11)*0.7+sh(p*0.37)*0.3)*uNam;"
          + " vec2 g=vec2(sh(p*3.0+vec2(5.2,0.0))-0.5, sh(p*3.0+vec2(0.0,9.1))-0.5);"
          + " n=normalize(vec3(g.x*(0.5-0.45*nam), 1.0, g.y*(0.5-0.45*nam))); rang*=1.0-0.35*nam; }"
          + "else { if(dot(n,v)<0.0) n=-n; if(yer) rang*=0.9+0.12*sh(vW.xz*2.0)+0.1*sh(vW.xz*0.13);"
          + " else if(vC.a>-0.05 && vC.a<0.05) rang*=0.94+0.12*sh(vec2(vW.x+vW.z,vW.y)*5.0); }"
          + "float yonuq=0.0;"
          + "if(oynak){ float t=h(floor(vec2(vW.x+vW.z, vW.y)/2.7)); if(t<uKech*0.55){ rang=mix(vec3(1.0,0.74,0.36),vec3(0.75,0.9,1.0),step(0.45,t)); yonuq=0.9; } }"
          + "if(vC.a<-0.55 && vC.a>-0.65 && abs(n.y)<0.5){"
          + " float u=dot(vW.xz,vec2(-n.z,n.x)); vec2 g=vec2(u/2.6, (vW.y-0.2)/3.1); vec2 f=fract(g);"
          + " if(f.x>0.24 && f.x<0.76 && f.y>0.30 && f.y<0.78){ float t=h(floor(g)+floor(vW.xz*0.07));"
          + "  rang=vec3(0.10,0.15,0.24); if(t<uKech*0.4){ rang=vec3(1.0,0.72,0.34); yonuq=0.85; } } }"
          + "if(uQor>0.0 && vC.a<0.05 && vC.a>-0.65 && n.y>0.35 && vW.y>-0.5){"          // qor qoplami
          + " float q=sh(vW.xz*0.35)*0.6+sh(vW.xz*1.7)*0.4;"
          + " float k = yol ? smoothstep(0.66,0.92,q)*0.35 : smoothstep(0.12,0.42,q+0.18)*(barg?0.6:1.0);"
          + " rang=mix(rang,vec3(0.90,0.93,0.99),k*uQor); nam*=1.0-k; }"
          + "vec3 L=uQ; float d=max(dot(n,L),0.0);"
          + "float ao = (yol||yer) ? 1.0 : mix(0.62,1.0,clamp(abs(vW.y)/2.2,0.0,1.0));"
          + "vec3 yorug=uMuhit*(0.85+0.3*n.y)+uQR*d+uOsmon*0.12;"
          + "if(uIch>0.5) yorug=vec3(0.72)+vec3(0.35)*max(n.y,0.0)+vec3(0.15)*abs(n.x);"
          + "vec3 c=rang*yorug*ao;"
          + "float fr=pow(1.0-max(dot(n,v),0.0),3.0); float s=max(dot(n,normalize(L+v)),0.0);"
          + "if(vC.a<-0.65){ vec3 q=reflect(-v,n); vec3 aks=mix(uTuman,uOsmon,clamp(q.y*1.5,0.0,1.0));"
          + " if(q.y<0.0) aks=rang*0.3; c+=aks*(0.12+0.7*fr)+uQR*pow(s,60.0); }"
          + "if(yol){ c+=uQR*pow(s,mix(12.0,180.0,nam))*(0.1+0.9*nam);"
          + " c=mix(c,uTuman,nam*fr*0.55); alfa=1.0-nam*clamp(0.22+fr*0.6,0.0,0.62); }"
          + "if(vC.a>0.0) c=mix(c,vC.rgb*1.25,vC.a*(0.35+0.65*max(uKech,uIch))); if(yonuq>0.0) c=mix(c,rang*1.12,yonuq);"
          + "c+=vec3(0.55,0.6,0.8)*uChaq;"
          + "c*=1.0-0.35*uAks;"
          + "float tm=clamp((distance(vW,uKoz)-60.0)/330.0,0.0,0.92)*(1.0-uIch);"
          + "c=mix(c,uTuman,tm); gl_FragColor=vec4(c,mix(alfa,1.0,tm)); }";

    static final String VS2 = "uniform mat4 uM; attribute vec3 aP; attribute vec2 aU; attribute vec4 aC; varying vec2 vU; varying vec4 vC;"
          + "void main(){ vU=aU; vC=aC; gl_Position=uM*vec4(aP,1.0); }";
    static final String FS2 = "precision mediump float; uniform float uD; varying vec2 vU; varying vec4 vC;"
          + "void main(){ float k=mix(1.0,smoothstep(0.0,0.85,1.0-length(vU)),uD); gl_FragColor=vec4(vC.rgb,vC.a*k); }";

    // osmon: gradient, quyosh va bulutlar
    static final String VSO = "attribute vec2 aP; varying vec2 vP; void main(){ vP=aP; gl_Position=vec4(aP,0.0,1.0); }";
    static final String FSO = "precision mediump float; uniform vec3 uOng,uTepaV,uOld,uUfq,uTepa,uQ; uniform float uQuyosh,uVaqt,uKech,uBulut;"
          + "varying vec2 vP;" + SHOVQIN
          + "void main(){ vec3 d=normalize(uOld+uOng*vP.x+uTepaV*vP.y); float y=clamp(d.y,0.0,1.0);"
          + "vec3 c=mix(uUfq,uTepa,pow(y,0.55));"
          + "float q=max(dot(d,uQ),0.0);"
          + "c+=mix(vec3(1.0,0.72,0.40)*(pow(q,600.0)*1.5+pow(q,8.0)*0.25), vec3(0.85,0.9,1.0)*(smoothstep(0.9993,0.9996,q)+pow(q,60.0)*0.15), step(0.6,uKech))*uQuyosh;"
          + "vec3 yul=floor(d*160.0); c+=vec3(step(0.9975,fract(sin(dot(yul,vec3(12.9,78.2,37.7)))*4375.85)))*uKech*(1.0-uBulut)*smoothstep(0.05,0.3,y);"
          + "vec2 p=d.xz/(y+0.12)*1.4+vec2(uVaqt*0.01,0.0);"
          + "float b=sh(p)*0.55+sh(p*2.3)*0.3+sh(p*5.1)*0.15;"
          + "b=smoothstep(0.48-0.25*uBulut,0.78,b)*smoothstep(0.02,0.18,y);"
          + "c=mix(c,mix(uUfq,vec3(1.0,0.95,0.92),0.45*(1.0-uKech)*(1.0-uBulut)),b*0.75);"
          + "gl_FragColor=vec4(c,1.0); }";

    // kino filtri: harakat xiraligi, nur taralishi, rang tuzatish
    static final String VSK = "attribute vec2 aP; varying vec2 vT; void main(){ vT=aP*0.5+0.5; gl_Position=vec4(aP,0.0,1.0); }";
    static final String FSK = "precision mediump float; uniform sampler2D uT; uniform float uTez; uniform vec2 uPx; varying vec2 vT;"
          + "vec3 nur(vec2 o){ return max(texture2D(uT,vT+o*uPx).rgb-0.72,0.0); }"
          + "void main(){ vec2 d=vT-vec2(0.5,0.5); float m=uTez*0.07*smoothstep(0.18,0.65,length(d));"
          + "vec3 c=vec3(0.0); for(int i=0;i<6;i++) c+=texture2D(uT,vT-d*m*float(i)/5.0).rgb; c/=6.0;"
          + "vec3 b=nur(vec2(5.0,0.0))+nur(vec2(-5.0,0.0))+nur(vec2(0.0,5.0))+nur(vec2(0.0,-5.0))"
          + "+nur(vec2(9.0,9.0))+nur(vec2(-9.0,9.0))+nur(vec2(9.0,-9.0))+nur(vec2(-9.0,-9.0));"
          + "c+=b*0.28;"
          + "float g=dot(c,vec3(0.3,0.59,0.11)); c=mix(vec3(g),c,1.12);"
          + "c*=mix(vec3(0.90,0.96,1.12),vec3(1.10,1.01,0.90),smoothstep(0.15,0.85,g));"
          + "c=clamp((c-0.5)*1.10+0.5,0.0,1.0);"
          + "c*=1.0-0.55*dot(d,d);"
          + "gl_FragColor=vec4(c,1.0); }";

    static int dastur(String v, String f) {
        int p = GLES20.glCreateProgram();
        GLES20.glAttachShader(p, shader(GLES20.GL_VERTEX_SHADER, v));
        GLES20.glAttachShader(p, shader(GLES20.GL_FRAGMENT_SHADER, f));
        GLES20.glLinkProgram(p);
        int[] ok = new int[1];
        GLES20.glGetProgramiv(p, GLES20.GL_LINK_STATUS, ok, 0);
        if (ok[0] == 0) android.util.Log.e("Poyga", GLES20.glGetProgramInfoLog(p));
        return p;
    }

    static int shader(int tur, String s) {
        int i = GLES20.glCreateShader(tur);
        GLES20.glShaderSource(i, s);
        GLES20.glCompileShader(i);
        return i;
    }

    static int u(int p, String n) { return GLES20.glGetUniformLocation(p, n); }


    static final String VSN = "uniform mat4 uM; attribute vec3 aP; attribute vec2 aU; varying vec2 vU; void main(){ vU=aU; gl_Position=uM*vec4(aP,1.0); }";
    static final String FSN = "precision mediump float; uniform sampler2D uT; uniform float uK; varying vec2 vU; void main(){ vec4 c=texture2D(uT,vU); gl_FragColor=vec4(c.rgb*uK*1.15,c.a); }";

    /** vertikal o'q atrofida silliq shakl: {y, rx, rz} */
    static void naycha(Tor t, float x, float z, float[][] b, float[] r, float yor, int n) {
        for (int i = 0; i + 1 < b.length; i++)
            for (int j = 0; j < n; j++) {
                double p = Math.PI * 2 * j / n, q = Math.PI * 2 * (j + 1) / n;
                float[] a = {x + (float) Math.cos(p) * b[i][1], b[i][0], z + (float) Math.sin(p) * b[i][2]};
                float[] c = {x + (float) Math.cos(q) * b[i][1], b[i][0], z + (float) Math.sin(q) * b[i][2]};
                float[] d = {x + (float) Math.cos(q) * b[i+1][1], b[i+1][0], z + (float) Math.sin(q) * b[i+1][2]};
                float[] e = {x + (float) Math.cos(p) * b[i+1][1], b[i+1][0], z + (float) Math.sin(p) * b[i+1][2]};
                t.tort(a, c, d, e, r, yor);
            }
    }
}
