import sys, os, json, math, wave, subprocess, functools, numpy as np
from PIL import Image, ImageDraw, ImageFont
from hikoyalar import V
W, H, FPS, RFPS = 720, 1280, 24, 12
VID = sys.argv[1]
nom, qism, joy, cta, satr = V[VID]
T = json.load(open('vaqt.json')); TS, SEK, INTRO = T['satr'], T['sek'], T['intro']
YEL, WHITE, INK = (255, 215, 50), (255, 255, 255), (32, 18, 44)
ISM = dict(d=('DADA', (110, 190, 255)), o=('ONA', (255, 140, 200)), b=('AZIZ', (255, 170, 70)), q=('MALIKA', (255, 230, 90)),
    a=('AJDAR', (130, 255, 150)), y=('YORDAMCHI', (200, 140, 255)), m=('BOLA', (150, 230, 160)), n=('BOLA', (190, 160, 250)),
    x=('"AZIZ"', (200, 220, 255)), u=('USTOZ', (240, 160, 190)), v=('ANVAR', (170, 220, 210)), c=('SARDOR', (255, 120, 90)),
    k=('QIROLICHA', (240, 130, 230)), z=('MAXLUQ', (200, 190, 220)))
font = functools.lru_cache(None)(lambda s: ImageFont.truetype('font.ttf', s))
def text(d, y, t, size, fill=WHITE, k=1.0):
    while font(size).getlength(t) > 660: size -= 2
    size = int(size*k)
    if size < 8: return
    d.text((W/2, y), t, font=font(size), fill=fill, anchor='mm', stroke_width=max(4, size//8), stroke_fill=INK)
def pop(x):
    if x <= 0: return 0.0
    if x >= 1: return 1.0
    return 1 + 2.7*(x-1)**3 + 1.7*(x-1)**2
def qatorlar(s, size):
    out = ['']
    for w in s.split():
        x = (out[-1] + ' ' + w).strip()
        if font(size).getlength(x) > 640 and out[-1]: out.append(w)
        else: out[-1] = x
    return out
CAP = []
for (s, d), (kim, act, matn) in zip(TS, satr):
    if act == 'cta': continue
    so = matn.split(); jami = sum(len(x)+1 for x in so); t = INTRO + s
    for n in range(0, len(so), 3):
        u = d*sum(len(x)+1 for x in so[n:n+3])/jami; CAP.append((t, t+u, kim, ' '.join(so[n:n+3]))); t += u
rasm = None
if os.path.exists('intro.jpg'):
    im = Image.open('intro.jpg').convert('RGB'); k = max(W/im.width, H/im.height)
    rasm = im.resize((int(im.width*k)+1, int(im.height*k)+1), Image.LANCZOS)
def kadr_och(i):
    n = max(int(INTRO*RFPS), min(int(math.ceil(SEK*RFPS))-1, i*RFPS//FPS))
    return Image.open('kadr/%05d.jpg' % n).convert('RGB').resize((W, H), Image.LANCZOS)
cta_i = len(satr)-1; cta_t = INTRO + TS[cta_i][0]
p = subprocess.Popen(['ffmpeg', '-y', '-v', 'error', '-f', 'rawvideo', '-pix_fmt', 'rgb24', '-s', f'{W}x{H}', '-r', str(FPS), '-i', '-', '-i', 'mix.wav',
    '-c:v', 'libx264', '-pix_fmt', 'yuv420p', '-crf', '22', '-af', 'loudnorm=I=-15:TP=-1.5', '-ar', '44100', '-c:a', 'aac', '-b:a', '128k',
    '-shortest', '-movflags', '+faststart', VID+'.mp4'], stdin=subprocess.PIPE) if __name__ == '__main__' else None
def audio():
    R = 44100; N = int(SEK*R); mix = np.zeros(N); rng = np.random.default_rng(3)
    def add(t, x, v=1.0):
        i = int(t*R); j = min(N, i+len(x))
        if 0 <= i < N: mix[i:j] += x[:j-i]*v
    tt = lambda d: np.arange(int(d*R))/R
    def tone(f, d, dec): t = tt(d); return (np.sin(2*np.pi*f*t)+.3*np.sin(4*np.pi*f*t))*np.exp(-dec*t)*np.minimum(1, t*200)
    sir = joy in ('tun', 'gor', 'qasr'); n = 0; t = 0.0
    while t < SEK-.4:
        base = [220, 220, 175, 196][(n//8) % 4]
        if sir:
            if n % 4 == 0: add(t, tone(base/2*[1, 1.06][(n//4) % 2], 1.4, 2), .12)
        else: add(t, tone(base*[1, 1.5, 2, 2.5, 2, 1.5, 2, 3][n % 8], .3, 10), .05)
        t += .25; n += 1
    t = tt(.8); boom = np.sin(2*np.pi*(80*t-25*t*t))*np.exp(-4*t) + rng.standard_normal(len(t))*np.exp(-12*t)*.3
    ding = np.concatenate([tone(1047, .08, 4), tone(1568, .5, 8)])
    add(0, ding, .3); add(INTRO-.1, boom, .4); add(cta_t, ding, .2)
    for (s, d), (_, act, _) in zip(TS, satr):
        a = act.split(':')[0]
        if a in ('jang', 'yiqil', 'qurol'): add(INTRO+s+d*.4, boom, .4)
        if a in ('chiq', 'porla', 'och'): add(INTRO+s, ding, .2)
    raw = subprocess.run(['ffmpeg', '-v', 'error', '-i', 'ovoz.wav', '-f', 'f32le', '-ac', '1', '-ar', str(R), '-'], capture_output=True, check=True).stdout
    add(0, np.frombuffer(raw, '<f4').astype(float), 1.3)
    mix = np.tanh(mix)*.85
    with wave.open('mix.wav', 'wb') as f:
        f.setnchannels(1); f.setsampwidth(2); f.setframerate(R); f.writeframes((np.clip(mix, -1, 1)*32767).astype('<i2').tobytes())
def ustki(i):
    t = i/FPS
    if t < INTRO:
        if rasm:
            z = 1 + .12*t/INTRO; cw, ch = W/z, H/z; x, y = (rasm.width-cw)/2, (rasm.height-ch)/2
            im = rasm.crop((int(x), int(y), int(x+cw), int(y+ch))).resize((W, H), Image.LANCZOS)
        else: im = kadr_och(int(INTRO*FPS))
        d = ImageDraw.Draw(im); text(d, 170, nom, 76, YEL, pop(t/.4)); text(d, 290, qism, 96, WHITE, pop((t-.3)/.4))
    else:
        im = kadr_och(i); d = ImageDraw.Draw(im)
        if t < INTRO+2: text(d, 90, nom, 46, YEL); text(d, 160, qism, 50)
        for a, b, kim, q in CAP:
            if a <= t < b + .12:
                if kim in ISM: text(d, 950, ISM[kim][0], 40, ISM[kim][1])
                for n, line in enumerate(qatorlar(q, 52)): text(d, 1030 + n*68, line, 52)
                break
        if t >= cta_t:
            u = t - cta_t
            if qism in ('4-QISM', 'OXIRGI QISM'): text(d, 180, 'TAMOM!', 100, YEL, pop(u/.3))
            else: text(d, 180, 'DAVOMI BOR...', 86, YEL, pop(u/.3))
            tugma = ['OBUNA BO\'LING'] if cta == 'obuna' else ['LAYK BOSING', 'IZOH YOZING', 'REPOST QILING', "OBUNA BO'LING", "DO'STGA JO'NATING"]
            rang = [(230, 55, 100), (235, 125, 25), (40, 160, 110), (90, 90, 220), (170, 60, 200)]
            for n, s in enumerate(tugma):
                k = pop((u - .2 - n*.25)/.3)
                if k <= 0: continue
                y = 800 + n*88; x = W/2 + (1-k)*700
                d.rounded_rectangle((x-270, y-37, x+270, y+37), 37, fill=rang[n], outline=WHITE, width=5)
                d.text((x, y), s, font=font(36), anchor='mm', fill=WHITE, stroke_width=3, stroke_fill=INK)
        if 0 <= t-INTRO < .25: im = Image.blend(im, Image.new('RGB', im.size, WHITE), .7*(1-(t-INTRO)/.25))
    return im
if __name__ == '__main__':
    audio()
    for i in range(int(SEK*FPS)): p.stdin.write(ustki(i).tobytes())
    p.stdin.close(); assert p.wait() == 0
