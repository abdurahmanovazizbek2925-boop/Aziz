import math, random, subprocess, wave, functools
import numpy as np
from PIL import Image, ImageDraw
import v
from v import W,H,FPS,INK,bg,ant,man,hill,put,shadow,text,fit,rays,speed,dust,badge,ease,pop,Pen
from m import catapult, words

CAP = words("Ellik:0 ikkita:.4 layk,:.72 ellik:1.36 ikkita:1.76 jangchi!:2.08 Yetmish:2.88 besh:3.2 komment,:3.44 o'n:4.12 beshta:4.4 katapulta!:4.8 "
 "To'qqizta:5.72 obuna,:6.24 qirolicha:6.84 uyg'ondi!:7.52 Hujum:8.36 boshlandi!:8.96 Toshlar:10.0 yog'ildi.:10.48 Shuhrat:11.36 aka:11.68 puflamoqchi:11.92 bo'ldi,:12.48 "
 "lekin:12.83 qirolicha:13.2 uning:13.96 burnini:14.16 tishlab:14.48 oldi.:14.92 Shuhrat:15.48 aka:15.88 qochib:16.04 ketdi!:16.44 Chumolilar:17.08 g'alaba:17.84 qildi!:18.2 "
 "Lekin:18.96 kechasi:19.52 ularga:19.92 ulkan:20.52 soya:20.8 yaqinlashdi.:21.16 Bu:22.16 chumolixo'r:22.32 edi!:23.2 Yordam:23.64 bering!:24.08 "
 "Bitta:24.91 layk,:25.24 bitta:25.76 jangchi.:26.08 Beshta:26.88 komment,:27.2 katapulta.:27.84 Bitta:28.76 obuna,:29.12 qirolicha!:29.84")
S = [0, 5.72, 8.36, 11.36, 17.08, 18.96, 23.64, 24.9, 26.88, 28.76, 31.2, 34.2]
K = .2; SEK = S[-1]+K
v_text = v.text
def text_fix(d, x, y, t, size, *a, **k):
    if t.startswith('Siz kim') or t.startswith('= '): pass
    v_text(d, x, y, t.replace('2-QISMDA', '4-QISMDA').replace('KATTA JANG!', 'CHUMOLIXO\'R!'), size, *a, **k)
v.text = text_fix

@functools.lru_cache(None)
def eater():
    p = Pen(700, 520); body, dark = (105,90,105), (55,45,60)
    p.poly([(520,250),(690,120),(660,250),(700,370),(520,330)], dark, INK, 6)
    for x in (250,330,430,500): p.poly([(x-28,330),(x+28,330),(x+22,480),(x-30,480)], dark, INK, 6)
    p.el(390,290,185,115,body,INK,6); p.poly([(260,200),(330,195),(500,360),(430,390)], (235,230,225), INK, 4)
    p.el(205,240,90,80,body,INK,6); p.poly([(150,230),(20,390),(45,415),(200,300)], body, INK, 6)
    p.el(30,402,22,20,dark,INK,4); p.line([(34,415),(15,455),(40,485),(20,510)], (240,90,130), 9)
    p.el(230,170,24,34,dark,INK,5)
    p.el(175,225,22,22,(255,230,60),INK,5); p.el(172,228,8,12,(30,10,10),None,0); p.line([(150,192),(200,212)], INK, 9)
    return p.done()

def rocks(d, f, x0, x1, n=15):
    for k in range(n):
        p = (f - k*.12)/.9
        if 0 < p < 1:
            x = x0+(x1-x0)*p+(k%3)*25; y = 950-520*math.sin(p*math.pi*.75)
            d.ellipse((x-24,y-24,x+24,y+24), fill=(150,150,160), outline=INK, width=5)

def scene(i, lt, T):
    bob = lambda ph=0, a=8: math.sin(T*5+ph)*a
    if i == 0:
        im = bg('day').copy(); rays(im, W//2, 420, (255,255,255,55), T)
        d = ImageDraw.Draw(im); text(d, W/2, 90, '3-QISM', int(20+60*pop(lt/.4)), (255,215,60))
        if lt < 2.85:
            badge(d, W/2, 420, lt/.35, 'like'); text(d, W/2, 420, '52', int(1+100*pop(lt/.35)))
            for k in range(5): put(im, ant('angry','soldier'), 90+k*135, 1000-abs(bob(k,16)), .5*pop((lt-1.3-k*.1)/.3))
            d = ImageDraw.Draw(im)
            if lt > 1.3: text(d, W/2, 640, '52 JANGCHI', 66, (255,215,50))
        else:
            f = lt-2.85
            badge(d, W/2, 340, f/.35, 'com'); text(d, W/2, 300, '75', int(1+80*pop(f/.35)), (255,215,50))
            for k in range(15):
                e = pop((f-.9-k*.07)/.3)
                if e > .05: catapult(d, 110+(k%5)*125, 760+(k//5)*150, e*.95, math.radians(215))
            if f > 1.2: text(d, W/2, 520, '15 KATAPULTA', 66, (255,120,80))
    elif i == 1:
        im = bg('night').copy(); rays(im, W//2, 750, (255,215,90,70), T)
        for k, x in enumerate((110,610,220,500)): put(im, ant('happy','queen'), x, 1150-abs(bob(k,18)), .55*pop((lt-.8-k*.15)/.3))
        put(im, ant('angry','queen'), W/2, 1000+500*(1-ease(lt/.9))+bob(0,6), 1.9)
        d = ImageDraw.Draw(im); text(d, W/2, 250, '9 OBUNA', int(20+80*pop(lt/.35)), (255,215,50))
        if lt > 1.1: text(d, W/2, 370, "QIROLICHA UYG'ONDI!", int(20+34*pop((lt-1.1)/.3)))
    elif i == 2:
        im = bg('storm').copy(); rays(im, W//2, 600, (255,80,30,35), T)
        put(im, man('oh' if lt > 1.6 else 'grin'), 560+(math.sin(T*45)*8 if lt > 1.6 else 0), 920, .7)
        d = ImageDraw.Draw(im)
        for k in range(5): catapult(d, 70+k*85, 1060+(k%2)*70, 1.0, math.radians(200+80*ease((lt-k*.1)/.15)))
        rocks(d, lt-.1, 110, 570)
        for k in range(10):
            put(im, ant('angry','soldier',int(T*10+k)%2), -60+(120+k*48)*ease((lt-.3-k*.05)/1.6), 1200-(k%2)*50-abs(bob(k,26)), .36)
        d = ImageDraw.Draw(im); speed(d, T, 540, 560)
        if lt < 1.5: text(d, W/2, 230, 'HUJUM!', int(40+90*pop(lt/.3)), (255,215,50))
    elif i == 3:
        im = bg('eve').copy()
        bite = lt >= 1.85; run = max(0, lt-4.1)
        mx = 430 + run*260; my = 1040 - (abs(math.sin(T*14))*40 if run else 0)
        if bite and not run: mx += math.sin(T*40)*10
        put(im, man('oh' if bite else 'grin', int(T*9)%2 if run else 0), mx, my, 1.05)
        d = ImageDraw.Draw(im)
        if .5 < lt < 1.85:
            rnd = random.Random(9)
            for k in range(22):
                x = 380-((lt*rnd.randrange(350,800)+rnd.randrange(500))%520); y = rnd.randrange(560,900)
                d.line((x-90,y,x,y), fill=(255,255,255), width=8)
            text(d, W/2, 200, 'PUFFF!', int(40+80*pop((lt-.5)/.3)), (170,230,255))
        nx, ny = mx, my - 1.05*900*.66
        p = ease((lt-1.2)/.65)
        qx = 80+(nx-80)*p; qy = 900+(ny+90-900)*p - math.sin(math.pi*p)*220
        if run > 0: qx, qy = mx-300-run*60, 1000-abs(bob(0,30))
        put(im, ant('angry','queen'), qx+(math.sin(T*50)*6 if bite and not run else 0), qy, .55)
        d = ImageDraw.Draw(im)
        if 2.3 < lt < 3.9: text(d, W/2, 200, 'VOY BURNIM!', int(40+56*pop((lt-2.3)/.3)), (255,80,70))
        if run > .2: speed(d, T, W/2, 640); text(d, W/2, 200, 'QOCHDI!', 90, (255,215,50))
    elif i == 4:
        im = bg('day').copy(); rays(im, W//2, 500, (255,240,150,90), T)
        rnd = random.Random(4)
        for k in range(21):
            row = k//7; x = 60+(k%7)*100+row*18; y = 960+row*110
            put(im, ant('happy','soldier'), x, y-abs(math.sin(T*9+k))*70, .42+row*.06)
        put(im, ant('happy','queen'), W/2, 760-abs(bob(0,30)), 1.15)
        d = ImageDraw.Draw(im); text(d, W/2, 210, "G'ALABA!", int(40+90*pop(lt/.3)), (255,215,50))
        for _ in range(90):
            x = rnd.randrange(W); y = (rnd.randrange(H)+T*rnd.randrange(150,400))%H
            d.rectangle((x,y,x+12,y+20), fill=rnd.choice(((255,80,110),(255,215,50),(90,200,255),(140,230,120))))
    elif i == 5:
        im = bg('night').copy()
        g = ease((lt-.5)/2.6)
        ex = 900-540*g
        if lt < 3.2:
            sh = eater().copy(); blk = Image.new('RGBA', sh.size, (8,4,16,255)); blk.putalpha(sh.getchannel('A'))
            put(im, blk, ex, 820, .5+.75*g, alpha=.92)
        else:
            im.alpha_composite(Image.new('RGBA',(W,H),(90,0,10,70)))
            put(im, eater(), W/2+20+math.sin(T*3)*8, 850, 1.05+.12*ease((lt-3.2)/.3))
        for k, x in enumerate((90,200,310)):
            put(im, ant('sad'), x, 1140+math.sin(T*35+k)*4, .42)
        d = ImageDraw.Draw(im)
        if 1.2 < lt < 3.2: text(d, W/2, 260, 'Bu kimning soyasi?', 54, (255,200,230))
        if lt >= 3.3: text(d, W/2, 260, "CHUMOLIXO'R!", int(40+56*pop((lt-3.3)/.3)), (255,80,70))
    elif i == 6:
        im = bg('night').copy(); put(im, eater(), 500, 620, .6+.05*lt)
        for k, x in enumerate((140,360,580)): put(im, ant('sad'), x, 1080+bob(k,5), .7)
        d = ImageDraw.Draw(im); text(d, W/2, 190, 'YORDAM BERING!', int(20+48*pop(lt/.3)), (255,225,70))
    elif i == 7: im = v.scene(5, lt*1.3)
    elif i == 8: im = v.scene(6, lt*2.0)
    elif i == 9: im = v.scene(7, lt*1.3)
    else: im = v.scene(9, lt)
    return im

def frame(n):
    T = n/FPS; a = max(0, T-K); i = max(k for k in range(11) if a >= S[k]); lt = a-S[i]
    im = scene(i, lt, T); d = ImageDraw.Draw(im)
    said = [k for k, (_, s) in enumerate(CAP) if s <= a]
    if said and i < 10:
        cur = said[-1]; st = cur//3*3; grp = CAP[st:st+3]
        t = ' '.join(w for w,_ in grp); size = fit(t, 52); x = W/2-v.font(size).getlength(t)/2
        for k, (w,_) in enumerate(grp):
            d.text((x,1215), w, font=v.font(size), anchor='lm', fill=(255,225,50) if st+k == cur else (255,255,255), stroke_width=7, stroke_fill=INK)
            x += v.font(size).getlength(w+' ')
    if i in (1,2,3,4,5) and lt < .15: im.alpha_composite(Image.new('RGBA',(W,H),(255,255,255,int(220*(1-lt/.15)))))
    return im.convert('RGB').tobytes()

def audio():
    R = 44100; N = int(SEK*R); mix = np.zeros(N); rng = np.random.default_rng(1)
    def add(t,x,vol=1.0):
        i=int(t*R); j=min(N,i+len(x))
        if 0<=i<N: mix[i:j]+=x[:j-i]*vol
    tt = lambda d: np.arange(int(d*R))/R
    def tone(f,d,dec=6): t=tt(d); return (np.sin(2*np.pi*f*t)+.3*np.sin(4*np.pi*f*t))*np.exp(-dec*t)*np.minimum(1,t*200)
    t = tt(1.2); boom = np.sin(2*np.pi*(70*t-18*t*t))*np.exp(-3.5*t)+rng.standard_normal(len(t))*np.exp(-9*t)*.35
    t = tt(1.4); wind = np.convolve(rng.standard_normal(len(t)),np.ones(20)/20,'same')*np.sin(np.pi*t/1.4)
    k = 0; t = 0.0
    while t < SEK-.6:
        war = 8.4 < t < 17.2; dark = 19 < t < 24.8
        bass = [110,110,87,98][(k//4)%4]
        if dark: add(t, tone(bass*[1,1.06][k%2],.9,3), .16)
        else: add(t, tone(bass*2*[1,1.5,2,2.4,2,1.5,2,3][k%8],.35,9), .09); add(t+.25, tone(bass*2*[2,1.5][k%2],.3,10), .05)
        if war: add(t, np.sin(2*np.pi*55*tt(.25))*np.exp(-14*tt(.25)), .35); add(t+.25, rng.standard_normal(int(.06*R))*np.exp(-60*tt(.06)), .07)
        t += .5; k += 1
    for s in (9.0, 9.6, 10.2, 10.8, 13.4, 22.5): add(K+s, boom, .55)
    add(K+11.8, wind, 2.0)
    for s in (.1, 2.9, 5.8, 17.1, 25.0, 27.0, 28.9, 31.3, 31.9, 32.5): add(K+s, np.concatenate([tone(1047,.09,4),tone(1568,.5,8)]), .2)
    mix = np.tanh(mix*1.1)*.3
    raw = subprocess.run(['ffmpeg','-v','error','-i','ovoz.mp3','-f','f32le','-ac','1','-ar',str(R),'-'],capture_output=True,check=True).stdout
    add(K, np.frombuffer(raw,'<f4').astype(float))
    p = np.abs(mix).max()
    if p > .95: mix *= .95/p
    with wave.open('audio.wav','wb') as w:
        w.setnchannels(1); w.setsampwidth(2); w.setframerate(R); w.writeframes((np.clip(mix,-1,1)*32767).astype('<i2').tobytes())

if __name__ == '__main__':
    from multiprocessing import Pool
    audio()
    p = subprocess.Popen(['ffmpeg','-y','-v','error','-f','rawvideo','-pix_fmt','rgb24','-s',f'{W}x{H}','-r',str(FPS),'-i','-','-i','audio.wav',
        '-c:v','libx264','-preset','veryfast','-crf','21','-pix_fmt','yuv420p','-af','loudnorm=I=-15:TP=-1.5','-ar','44100','-c:a','aac','-b:a','160k','-shortest','-movflags','+faststart','chumoli-3qism.mp4'], stdin=subprocess.PIPE)
    with Pool(4) as pool:
        for b in pool.imap(frame, range(int(SEK*FPS)), chunksize=4): p.stdin.write(b)
    p.stdin.close(); assert p.wait() == 0
