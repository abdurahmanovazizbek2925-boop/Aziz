import sys, json, subprocess, wave, functools, numpy as np
from PIL import Image, ImageDraw, ImageFont, ImageFilter, ImageEnhance, ImageChops
from hikoya import V
VID = sys.argv[1]
NOM, QISM, _, _, _, SATR = V[VID]
W, H, FPS = 720, 1280, 24
T = json.load(open('ovozlar/%s.json' % VID)); TS, SEK = T['satr'], T['sek']
font = functools.lru_cache(None)(lambda s: ImageFont.truetype('font.ttf', s))
YEL, WHITE, INK = (255, 212, 40), (255, 255, 255), (25, 14, 34)
def yoz(d, x, y, t, s, rang=WHITE):
    d.text((x, y), t, font=font(s), fill=rang, anchor='lm', stroke_width=max(4, s//7), stroke_fill=INK)
def markaz(d, y, t, s, rang=WHITE):
    while font(s).getlength(t) > W-60: s -= 2
    yoz(d, (W - font(s).getlength(t))/2, y, t, s, rang)
def toza(w): return w.lower().strip(".,!?…:-\"")
# 2-3 so'zdan bo'laklar, aytilayotgan so'z sariq
CAP = []
for seg in TS:
    so = seg['soz']; sariq = [max((x[2] for x in so), key=len, default='')]
    for i in range(0, len(so), 3):
        g = so[i:i+3]
        oxir = so[i+3][0] if i+3 < len(so) else seg['s'] + seg['d'] + .25
        CAP.append((g[0][0], oxir, g, {toza(x) for x in sariq}))
def subtitr(d, t):
    for a, b, g, sariq in CAP:
        if not a <= t < b: continue
        s = 60
        while font(s).getlength(' '.join(x[2] for x in g).upper()) > W-60: s -= 2
        x = (W - font(s).getlength(' '.join(x[2] for x in g).upper()))/2
        for st, du, w in g:
            aytildi = st <= t < st + du + .08
            yoz(d, x, 250, w.upper(), s, YEL if aytildi or toza(w) in sariq else WHITE)
            x += font(s).getlength(w.upper() + ' ')
        return
def bezak(im):   # yorqinlik, nur yoyilishi
    im = ImageEnhance.Color(im).enhance(1.12)
    kichik = im.resize((W//6, H//6)).point(lambda v: max(0, v-190)*2).filter(ImageFilter.GaussianBlur(5)).resize((W, H))
    return ImageChops.screen(im, kichik)
def audio():
    R = 44100; N = int(SEK*R); rng = np.random.default_rng(5)
    with wave.open('ovozlar/%s.wav' % VID) as f: v = np.frombuffer(f.readframes(f.getnframes()), '<i2').astype(float)/32767
    mix = np.zeros(N); mix[:min(N, len(v))] += v[:N]*1.1
    t = np.arange(N)/R
    mix += (np.sin(2*np.pi*55*t) + .5*np.sin(2*np.pi*82.5*t))*(.025 + .015*np.sin(2*np.pi*.15*t))*np.minimum(1, t)
    def qosh(s, x, k):
        i = int(s*R); j = min(N, i+len(x))
        if 0 <= i < N: mix[i:j] += x[:j-i]*k
    tt = np.arange(int(.9*R))/R
    boom = np.sin(2*np.pi*(70*tt - 22*tt*tt))*np.exp(-4*tt) + rng.standard_normal(len(tt))*np.exp(-14*tt)*.25
    u = np.arange(int(.35*R))/R
    vush = np.convolve(rng.standard_normal(len(u)), np.ones(40)/40, 'same')*np.sin(np.pi*u/.35)**2
    for i, s in enumerate(TS[1:], 1):
        qosh(s['s'] - .2, vush, .5)
        act = SATR[i][1].split(':')[0]
        if act in ('qorq', 'yiqil'): qosh(s['s'], boom, .35)
        if act in ('chiq', 'porla'): qosh(s['s'], np.sin(2*np.pi*1400*u)*np.exp(-9*u), .15)
    mix = np.tanh(mix)*.9
    with wave.open('mix.wav', 'wb') as f:
        f.setnchannels(1); f.setsampwidth(2); f.setframerate(R); f.writeframes((np.clip(mix, -1, 1)*32767).astype('<i2').tobytes())
audio()
p = subprocess.Popen(['ffmpeg', '-y', '-v', 'error', '-f', 'rawvideo', '-pix_fmt', 'rgb24', '-s', f'{W}x{H}', '-r', str(FPS), '-i', '-', '-i', 'mix.wav',
    '-c:v', 'libx264', '-pix_fmt', 'yuv420p', '-crf', '20', '-af', 'loudnorm=I=-14:TP=-1.5', '-ar', '44100', '-c:a', 'aac', '-b:a', '160k',
    '-shortest', '-movflags', '+faststart', VID+'.mp4'], stdin=subprocess.PIPE)
oxirgi, rasm = None, None
for n in range(int(np.ceil(SEK*FPS))):
    k = n//2; t = n/FPS
    if k != oxirgi: rasm = bezak(Image.open('kadr/%05d.jpg' % k).convert('RGB').resize((W, H), Image.LANCZOS)); oxirgi = k
    im = rasm.copy(); d = ImageDraw.Draw(im)
    if t < 3:
        d.rounded_rectangle((180, 62, 540, 128), 33, fill=(120, 15, 40), outline=WHITE, width=4)
        markaz(d, 95, QISM, 36); markaz(d, 175, NOM, 58, YEL)
    subtitr(d, t)
    if t >= TS[-1]['s']:
        d.rounded_rectangle((170, 1080, 550, 1160), 40, fill=(225, 35, 70), outline=WHITE, width=5)
        markaz(d, 1120, 'IZOHGA YOZING' if '?' in SATR[-1][2] else "OBUNA BO'LING", 38)
    p.stdin.write(im.tobytes())
p.stdin.close(); assert p.wait() == 0
