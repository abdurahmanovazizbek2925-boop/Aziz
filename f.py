import math, subprocess, wave, functools
import numpy as np
from PIL import Image, ImageDraw, ImageFont

W, H, FPS, SEK, K = 720, 1280, 24, 43, .3
INK = (32, 18, 44); YEL = (255, 215, 50)
font = functools.lru_cache(None)(lambda s: ImageFont.truetype('font.ttf', s))
S = [0, 3.3, 6.2, 10.6, 15.45, 17.5, 25.8, 29.5, 31.75, 35.6, 99]
def w(s): return [(x.rsplit(':', 1)[0], float(x.rsplit(':', 1)[1])) for x in s.split()]
GAP = [w("Bu:.08 qishloqda:.24 hamma:.92 hushtak:1.2 chalishni:1.64 yomon:1.96 ko'rardi.:2.32"),
 w("Lekin:3.36 dadam:3.68 har:4.16 oqshom:4.44 hushtak:4.8 chalardilar.:5.12"),
 w("Sababini:6.24 so'rasam:6.68 hali:7.6 emas,:8.04 sen:8.48 bolasan,:8.68 der:9.36 edilar.:9.52"),
 w("Bir:10.72 oydan:10.88 keyin:11.2 dadamning:11.52 mazalari:11.96 qochib:12.44 qoldi:12.8 va:13.36 meni:13.6 yonlariga:13.92 chaqirdilar.:14.4"),
 w("O'g'lim,:15.6 o'ttiz:16.4 yil:16.84 oldin,:17.04 tumanli:17.52 kechada:18.0 ukam:18.56 Anvar:18.96 toqqa:19.36 chiqib:19.68 yo'qolib:19.96 qoldi.:20.36"),
 w("Hushtak:21.16 bizning:21.6 belgimiz:21.92 edi.:22.44"),
 w("U:23.04 eshitsa,:23.24 uyimiz:23.84 qayerdaligini:24.16 bilardi.:24.88"),
 w("Dadam:25.84 menga:26.08 yog'och:26.48 hushtakni:26.88 berdilar.:27.28"), w("Endi:28.2 sen:28.4 chalasan.:28.68"),
 w("O'sha:29.52 oqshom:29.8 men:30.24 hushtak:30.48 chaldim.:30.88"),
 w("Va:31.76 tog'dan:31.96 kimdir:32.48 aynan:32.96 shu:33.52 kuy:33.76 bilan:34.0 javob:34.36 berdi.:34.72"),
 w("Bu:35.6 kim:35.76 edi?:36.04"), w("Fikringizni:36.68 kommentga:37.28 yozing:37.64"),
 w("va:38.16 davomini:38.4 ko'rish:38.92 uchun:39.2 menga:39.52 obuna:39.84 bo'ling!:40.16")]

def pop(x):
    if x <= 0: return 0.0
    if x >= 1: return 1.0
    return 1 + 2.7*(x-1)**3 + 1.7*(x-1)**2
def text(d, y, t, size, fill=(255,255,255), k=1.0):
    while font(size).getlength(t) > 660: size -= 2
    size = int(size*k)
    if size < 8: return
    d.text((W/2, y), t, font=font(size), fill=fill, anchor='mm', stroke_width=max(4, size//8), stroke_fill=INK)

def ustki(im, t):
    a = max(0, t-K); i = max(n for n in range(10) if a >= S[n]); u = a - S[i]; k = pop(u/.3)
    if i == 5:  # tuman
        im = Image.blend(im, Image.new('RGB', im.size, (175,185,200)), .22)
    d = ImageDraw.Draw(im)
    if i == 0: text(d, 170, 'OTAMNING', 92, YEL, pop(t/.35)); text(d, 275, 'HUSHTAGI', 100, k=pop((t-.2)/.35))
    if i == 2 and u > 1.2: text(d, 190, '"HALI EMAS..."', 72, YEL, pop((u-1.2)/.3))
    if i == 3: text(d, 180, '1 OYDAN KEYIN', 78, YEL, k)
    if i == 5: text(d, 180, "30 YIL OLDIN", 84, k=k); text(d, 275, "ANVAR YO'QOLDI", 66, (255,130,100), pop((u-.6)/.3))
    if i == 6 and u > 1.0: text(d, 190, 'ENDI SEN CHALASAN', 66, YEL, pop((u-1)/.3))
    if i == 8 and u > 1.6: text(d, 190, 'KIMDIR JAVOB BERDI!', 70, (150,230,255), pop((u-1.6)/.3))
    if i == 9:
        text(d, 170, 'BU KIM EDI?', 96, YEL, k)
        for n, (lab, col) in enumerate((('FIKRINGIZ KOMMENTDA', (235,125,25)), ('OBUNA = DAVOMI', (135,70,215)))):
            e = pop((u-1.1-n*1.8)/.3)
            if e > 0:
                x = W/2 + (1-e)*700; y = 290 + n*90
                d.rounded_rectangle((x-270, y-36, x+270, y+36), 36, fill=col, outline=(255,255,255), width=5)
                d.text((x, y), lab, font=font(36), anchor='mm', fill=(255,255,255), stroke_width=3, stroke_fill=INK)
    if a >= GAP[0][0][1]:
        cur_g = [g for g in GAP if g[0][1] <= a][-1]
        cur = max(n for n, (_, s) in enumerate(cur_g) if s <= a); st = cur//3*3; grp = cur_g[st:st+3]
        line = ' '.join(x for x, _ in grp); size = 54
        while font(size).getlength(line) > 660: size -= 2
        x = W/2 - font(size).getlength(line)/2
        for n, (word, _) in enumerate(grp):
            d.text((x, 1150), word, font=font(size), anchor='lm', fill=YEL if st+n == cur else (255,255,255), stroke_width=7, stroke_fill=INK)
            x += font(size).getlength(word+' ')
    for s in (S[3], S[4], S[5], S[6], S[7]):
        if abs(a-s) < .2: im = Image.blend(im, Image.new('RGB', im.size, (0,0,0)), 1-abs(a-s)/.2)
    return im

def audio():
    R = 44100; N = int(SEK*R); mix = np.zeros(N); rng = np.random.default_rng(3)
    def add(t, x, v=1.0):
        i = int(t*R); j = min(N, i+len(x))
        if 0 <= i < N: mix[i:j] += x[:j-i]*v
    tt = lambda d: np.arange(int(d*R))/R
    # yumshoq fon: Am F C G akkordlari
    for n in range(int(SEK/2.6)+1):
        t = tt(3.0); env = np.minimum(1, t/.8)*np.minimum(1, (3.0-t)/.8)
        for f in ((220,261.6,329.6), (174.6,220,261.6), (196,261.6,329.6), (196,246.9,293.7))[n % 4]:
            add(n*2.6, np.sin(2*np.pi*f*t)*env, .028)
    def whistle(t0, v, echo=False):
        at = t0
        for f, d in ((1319,.28), (1568,.28), (1760,.55), (1568,.25), (1319,.6)):
            t = tt(d); ph = 2*np.pi*np.cumsum(f*(1+.012*np.sin(2*np.pi*5.5*t)))/R
            x = (np.sin(ph) + rng.standard_normal(len(t))*.04)*np.minimum(1, t/.04)*np.minimum(1, (d-t)/.07)
            add(at, x, v)
            if echo: add(at+.32, x, v*.45); add(at+.64, x, v*.2)
            at += d
    whistle(K+3.9, .07); whistle(K+29.9, .1); whistle(K+33.0, .09, True); whistle(K+40.8, .12, True)
    t = tt(4.0); add(K+17.5, np.convolve(rng.standard_normal(len(t)), np.ones(60)/60, 'same')*np.sin(np.pi*t/4), .5)
    for s in (10.6, 34.0, 35.6):
        t = tt(1.0); add(K+s, np.sin(2*np.pi*(70*t-18*t*t))*np.exp(-4*t), .35)
    mix *= .9
    raw = subprocess.run(['ffmpeg','-v','error','-i','ovoz.mp3','-f','f32le','-ac','1','-ar',str(R),'-'], capture_output=True, check=True).stdout
    add(K, np.frombuffer(raw, '<f4').astype(float))
    p = np.abs(mix).max()
    if p > .95: mix *= .95/p
    with wave.open('audio.wav','wb') as f:
        f.setnchannels(1); f.setsampwidth(2); f.setframerate(R); f.writeframes((np.clip(mix,-1,1)*32767).astype('<i2').tobytes())

if __name__ == '__main__':
    audio()
    p = subprocess.Popen(['ffmpeg','-y','-v','error','-f','rawvideo','-pix_fmt','rgb24','-s',f'{W}x{H}','-r',str(FPS),'-i','-','-i','audio.wav',
        '-c:v','libx264','-pix_fmt','yuv420p','-crf','20','-af','loudnorm=I=-15:TP=-1.5','-ar','44100','-c:a','aac','-b:a','160k','-shortest','-movflags','+faststart','hushtak.mp4'], stdin=subprocess.PIPE)
    for i in range(int(SEK*FPS)):
        p.stdin.write(ustki(Image.open('kadr/%05d.jpg' % i).convert('RGB'), i/FPS).tobytes())
    p.stdin.close(); assert p.wait() == 0
