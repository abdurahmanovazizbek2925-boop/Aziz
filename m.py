import math, random, subprocess, sys, os, functools, wave
import numpy as np
import v
from PIL import Image, ImageDraw, ImageOps
from v import W,H,FPS,INK,font,bg,ant,man,hill,put,shadow,text,fit,rays,speed,dust,heart,badge,ease,pop

def words(s):   # "so'z:boshlanish ..."
    return [(w.rsplit(':',1)[0], float(w.rsplit(':',1)[1])) for w in s.split()]
CAP = [
 words("To'rtta:.14 layk,:.48 46:1.0 komment!:1.76 Chumolilarga:2.6 to'rtta:3.4 jangchi:3.92 va:4.36 to'qqizta:4.52 katapulta:5.12 keldi.:5.64"),
 words("Qani,:.08 hujumga!:.64 deb:1.8 baqirdi:2.0 chumoli:2.4 sardor.:2.8 Katapultalar:3.68 tosh:4.4 otdi,:4.76 jangchilar:5.36 Shuhrat:5.92 akaga:6.32 tashlandi!:6.6"),
 words("Ammo:.16 Shuhrat:.64 aka:1.16 bir:1.36 puflagan:1.6 edi,:2.24 hammasi:2.8 uchib:3.36 ketdi.:3.6 Chumolilar:4.44 yutqazdi.:5.08 Qirolicha:6.2 esa:6.88 hali:7.28 ham:7.6 uyg'onmadi.:7.76"),
 words("Bizga:.08 yana:.4 yordam:.68 bering!:1.12 Bitta:1.84 layk,:2.28 bitta:2.75 jangchi:3.08 chumoli!:3.36 Beshta:4.24 komment,:4.56 ulkan:5.24 katapulta!:5.56 Bitta:6.6 obuna,:6.96 chumolilar:7.48 qirolichasi:8.08 uyg'onadi!:8.72 Qani,:9.64 yordam:10.04 bering!:10.4 Uchinchi:11.0 qismda:11.36 katta:11.88 jang:12.32 boshlanadi!:12.6"),
]
VOICE = [6.24, 7.52, 8.56, 13.36]
DUR = [round((d+.7 + (1.3 if i == 3 else 0))*FPS)/FPS for i, d in enumerate(VOICE)]
START = [sum(DUR[:i]) for i in range(4)]

def catapult(d, x, y, s, a):
    px, py = x, y-55*s; ex, ey = px+95*s*math.cos(a), py+95*s*math.sin(a)
    d.line((px,py,x-45*s,y), fill=(130,85,50), width=int(13*s)); d.line((px,py,x+45*s,y), fill=(130,85,50), width=int(13*s))
    d.line((px,py,ex,ey), fill=INK, width=int(17*s)); d.line((px,py,ex,ey), fill=(190,130,75), width=int(10*s))
    for dx in (-42,42): d.ellipse((x+(dx-22)*s,y-22*s,x+(dx+22)*s,y+22*s), fill=(100,70,50), outline=INK, width=5)
    d.ellipse((ex-18*s,ey-18*s,ex+18*s,ey+18*s), fill=(150,150,160), outline=INK, width=4)

@functools.lru_cache(None)
def robot():
    a = ant('angry','soldier'); g = ImageOps.colorize(a.convert('L'), (30,35,55), (200,225,245)).convert('RGBA')
    g.putalpha(a.getchannel('A')); d = ImageDraw.Draw(g)
    for x in (112,188): d.ellipse((x-14,123,x+14,151), fill=(255,50,50), outline=INK, width=4)
    d.ellipse((132,205,168,241), fill=(80,230,255), outline=INK, width=4)
    return g

_text = v.text
def text13(d, x, y, t, size, *a, **k):   # 1-qism yakuni, raqami almashtirilgan
    if t.startswith('Siz kim'): return
    _text(d, x, y, t.replace('2-QISMDA', '3-QISMDA'), size, *a, **k)
v.text = text13

def scene(i, lt):
    T = START[i]+lt
    bob = lambda ph=0, a=8: math.sin(T*5+ph)*a
    if i == 0:
        im = bg('day').copy(); rays(im, W//2, 420, (255,255,255,55), T)
        d = ImageDraw.Draw(im); text(d, W/2, 90, '2-QISM', int(20+60*pop(lt/.4)), (255,215,60))
        if lt < 2.7:
            badge(d, 200, 420, lt/.4, 'like'); text(d, 200, 420, '4', int(1+90*pop(lt/.4)))
            badge(d, 520, 420, (lt-.9)/.4, 'com')
            if lt > 1.1: text(d, 520, 330, '46', int(1+80*pop((lt-1.1)/.3)), (255,215,50))
        if lt > 3.3:
            for k in range(4):
                e = pop((lt-3.4-k*.15)/.3)
                put(im, ant('angry','soldier'), 110+k*165, 640-abs(bob(k,14)), .55*e)
            d = ImageDraw.Draw(im)
            for k in range(9):
                e = pop((lt-4.5-k*.09)/.3)
                if e > .05: catapult(d, 150+(k%3)*210, 830+(k//3)*140, e, math.radians(215))
            if lt > 3.6: text(d, W/2, 300, '4 JANGCHI', 62, (255,215,50))
            if lt > 4.9: text(d, W/2, 390, '9 KATAPULTA', 62, (255,120,80))
    elif i == 1:
        im = bg('storm').copy(); rays(im, W//2, 600, (255,80,30,35), T)
        if lt < 3.6:
            put(im, ant('angry','chief'), W/2, 1020+bob(0,6), 1.8)
            d = ImageDraw.Draw(im)
            if lt > .6: text(d, W/2, 260, 'HUJUMGA!', int(40+80*pop((lt-.6)/.3)), (255,215,50))
        else:
            f = lt-3.6
            put(im, man('grin'), 540, 900, .66)
            d = ImageDraw.Draw(im)
            for k in range(3): catapult(d, 90+k*110, 1050+(k%2)*60, 1.1, math.radians(200+80*ease((f-k*.15)/.15)))
            for k in range(9):
                p = (f-.15-k*.14)/1.1
                if 0 < p < 1:
                    x = 120+420*p+(k%3)*20; y = 960-480*math.sin(p*math.pi*.8)
                    d.ellipse((x-22,y-22,x+22,y+22), fill=(150,150,160), outline=INK, width=5)
            for k in range(4):
                p = ease((f-1.4-k*.2)/1.4)
                put(im, ant('angry','soldier', int(T*10+k)%2), -80+(470+k*45)*p, 1180-k*25-abs(bob(k,30)), .48)
            d = ImageDraw.Draw(im); speed(d, T, 540, 560)
    elif i == 2:
        im = bg('eve').copy()
        if lt < 4.3:
            put(im, man('oh'), 520, 920, .72+.05*ease((lt-.6)/.6))
            d = ImageDraw.Draw(im)
            f = max(0, lt-1.5)
            rnd = random.Random(9)
            for k in range(26):
                if f <= 0: break
                x = 520-((f*rnd.randrange(350,800)+rnd.randrange(500))%800); y = rnd.randrange(400,800)
                d.line((x,y,x+rnd.randrange(60,150),y), fill=(255,255,255), width=8)
            for k in range(4):
                g = max(0, f-k*.1)
                put(im, ant('sad'), 260-k*40-g*420, 1100-k*90-g*(260+k*60), .5, g*400)
            d = ImageDraw.Draw(im)
            if 1.6 < lt < 3.4: text(d, W/2, 200, 'PUFFF!', int(40+90*pop((lt-1.6)/.3)), (170,230,255))
        else:
            put(im, hill(True), W/2, 950, 1.0)
            for k, (x, y, s) in enumerate(((150,1080,.62),(370,1150,.72),(580,1090,.6))):
                shadow(im, x, y-8, 90*s); put(im, ant('sad'), x, y+bob(k,3), s)
            rnd = random.Random(int(T*12))
            d = ImageDraw.Draw(im)
            for _ in range(70):
                x, y = rnd.randrange(W), rnd.randrange(H); d.line((x,y,x-8,y+34), fill=(170,200,255), width=3)
            if lt < 6.2: text(d, W/2, 260, 'YUTQAZDIK...', int(20+55*pop((lt-4.6)/.4)), (150,200,255))
            else: text(d, W/2, 260, 'Qirolicha uxlayapti: Zzz', 42, (255,200,230))
    else:                      # 1-qismdagidek: layk, komment, obuna
        at = lt-.2
        if at < 1.84:
            im = bg('night').copy()
            for k, x in enumerate((140,360,580)): put(im, ant('sad'), x, 1080+bob(k,5), .7)
            d = ImageDraw.Draw(im); text(d, W/2, 300, 'YORDAM BERING!', int(20+45*pop(lt/.35)), (255,225,70))
        elif at < 4.24: im = v.scene(5, at-1.84)
        elif at < 6.6: im = v.scene(6, (at-4.24)*1.4)
        elif at < 9.6: im = v.scene(7, (at-6.6)*1.15)
        else: im = v.scene(9, at-9.6)
    return im

def frame(i, lt):
    im = scene(i, lt); d = ImageDraw.Draw(im)
    at = lt-.2
    said = [k for k, (_, s) in enumerate(CAP[i]) if s <= at]
    if said:
        cur = said[-1]; start = cur//3*3; grp = CAP[i][start:start+3]
        t = ' '.join(w for w,_ in grp); size = fit(t, 52); x = W/2-font(size).getlength(t)/2
        for k, (w,_) in enumerate(grp):
            d.text((x,1215), w, font=font(size), anchor='lm', fill=(255,225,50) if start+k == cur else (255,255,255), stroke_width=7, stroke_fill=INK)
            x += font(size).getlength(w+' ')
    if i and lt < .15: im.alpha_composite(Image.new('RGBA',(W,H),(255,255,255,int(220*(1-lt/.15)))))
    return im.convert('RGB')

def render(i):
    p = subprocess.Popen(['ffmpeg','-y','-v','error','-f','rawvideo','-pix_fmt','rgb24','-s',f'{W}x{H}','-r',str(FPS),'-i','-',
        '-c:v','libx264','-preset','veryfast','-crf','21','-pix_fmt','yuv420p',f's{i}.mp4'], stdin=subprocess.PIPE)
    for f in range(round(DUR[i]*FPS)): p.stdin.write(frame(i, f/FPS).tobytes())
    p.stdin.close(); assert p.wait() == 0

def audio():
    R = 44100; N = int(sum(DUR)*R); mix = np.zeros(N); rng = np.random.default_rng(1)
    def add(t,x,v=1.0):
        i=int(t*R); j=min(N,i+len(x))
        if 0<=i<N: mix[i:j]+=x[:j-i]*v
    tt = lambda d: np.arange(int(d*R))/R
    def tone(f,d,dec=6): t=tt(d); return (np.sin(2*np.pi*f*t)+.3*np.sin(4*np.pi*f*t))*np.exp(-dec*t)*np.minimum(1,t*200)
    t = tt(1.2); boom = np.sin(2*np.pi*(70*t-18*t*t))*np.exp(-3.5*t)+rng.standard_normal(len(t))*np.exp(-9*t)*.35
    t = tt(1.6); wind = np.convolve(rng.standard_normal(len(t)),np.ones(20)/20,'same')*np.sin(np.pi*t/1.6)
    k = 0; t = 0.0
    while t < sum(DUR)-.6:
        sad = START[2]+4.3 < t < START[3]+1.8
        war = START[1] < t < START[2]
        bass = [110,110,87,98][(k//4)%4]
        if sad: add(t, tone(bass*2*[1,1.19,1.5,1.19][k%4],1.0,3), .09)
        else:
            add(t, tone(bass*2*[1,1.5,2,2.4,2,1.5,2,3][k%8],.35,9), .09); add(t+.25, tone(bass*2*[2,1.5][k%2],.3,10), .05)
        if war: add(t, np.sin(2*np.pi*55*tt(.25))*np.exp(-14*tt(.25)), .35); add(t+.25, rng.standard_normal(int(.06*R))*np.exp(-60*tt(.06)), .07)
        t += .5; k += 1
    for s in (START[1]+3.8, START[1]+4.4, START[1]+5.0): add(s, boom, .6)
    add(START[2]+1.7, wind, 2.0)
    for s in (.1, 1.0, START[3]+2.0, START[3]+4.4, START[3]+6.8, START[3]+10.5, START[3]+11.1, START[3]+11.7): add(s, np.concatenate([tone(1047,.09,4),tone(1568,.5,8)]), .22)
    mix = np.tanh(mix*1.1)*.3
    for i in range(4):
        raw = subprocess.run(['ffmpeg','-v','error','-i',f'a{i}.mp3','-f','f32le','-ac','1','-ar',str(R),'-'],capture_output=True,check=True).stdout
        add(START[i]+.2, np.frombuffer(raw,'<f4').astype(float))
    p = np.abs(mix).max()
    if p > .95: mix *= .95/p
    with wave.open('audio.wav','wb') as w:
        w.setnchannels(1); w.setsampwidth(2); w.setframerate(R); w.writeframes((np.clip(mix,-1,1)*32767).astype('<i2').tobytes())

if __name__ == '__main__':
    if sys.argv[1:] == ['test']:
        sheet = Image.new('RGB', (360*5, 640*2))
        for k, (i, lt) in enumerate(((0,2),(0,6),(1,5.6),(2,2.6),(2,5.5),(3,1),(3,4.2),(3,6.4),(3,9.6),(3,13.5))):
            sheet.paste(frame(i, lt).resize((360,640)), ((k%5)*360, (k//5)*640))
        sheet.save('test.jpg', quality=85)
    else:
        from multiprocessing import Pool
        with Pool(4) as pool: pool.map(render, range(4))
        audio()
        open('list.txt','w').write(''.join(f"file 's{i}.mp4'\n" for i in range(4)))
        subprocess.run('ffmpeg -y -v error -f concat -safe 0 -i list.txt -i audio.wav -map 0:v -map 1:a -c:v copy -af loudnorm=I=-15:TP=-1.5 -ar 44100 -c:a aac -b:a 160k -shortest -movflags +faststart chumoli-2qism.mp4', shell=True, check=True)
