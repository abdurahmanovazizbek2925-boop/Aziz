import math, subprocess, wave, functools
import numpy as np
from PIL import Image, ImageDraw, ImageFont

W, H, FPS, SEK, K = 720, 1280, 24, 27.5, .3
INK = (32, 18, 44); YEL = (255, 215, 50)
font = functools.lru_cache(None)(lambda s: ImageFont.truetype('font.ttf', s))
S = [0, 1.6, 3.55, 6.15, 11.8, 15.0, 16.55, 18.3, 20.25, 23.35, 99]
def w(s): return [(x.rsplit(':', 1)[0], float(x.rsplit(':', 1)[1])) for x in s.split()]
GAP = [w("Sehrli:.22 tuxum:.64 do'koni!:.96"), w("Sardor:1.68 ming:2.32 tanga:2.56 to'ladi.:2.84"),
 w("Tuxum:3.57 yorildi,:3.84 ichidan:4.48 ajdarcho:4.92 chiqdi!:5.4"),
 w("Alisherda:6.2 esa:6.92 atigi:7.2 besh:7.68 tanga:7.88 bor:8.24 edi.:8.44"), w("Sotuvchi:9.0 kuldi:9.52 va:10.0 unga:10.28 tosh:10.56 tuxum:10.76 berdi.:11.04"),
 w("Birdan:11.88 tosh:12.2 tuxum:12.44 qimirlab:12.68 ketdi.:13.24"), w("Ichida:13.84 kimdir:14.16 bor!:14.48"),
 w("Uni:15.04 ochishga:15.2 yordam:15.48 bering!:15.92"), w("Bitta:16.59 layk,:16.92 bitta:17.39 bolg'a!:17.72"),
 w("Beshta:18.32 komment,:18.64 sehrli:19.28 olov!:19.76"), w("Bitta:20.28 obuna,:20.64 ajdarlar:21.32 qirolichasi:21.84 uyg'onadi!:22.59"),
 w("Ikkinchi:23.4 qismda:23.8 tuxum:24.37 yoriladi!:24.72")]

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
    d = ImageDraw.Draw(im); a = max(0, t-K)
    i = max(n for n in range(10) if a >= S[n]); u = a - S[i]; k = pop(u/.3)
    if i == 0: text(d, 190, 'SEHRLI TUXUM', 82, YEL, pop(t/.35)); text(d, 290, "DO'KONI", 100, (255,255,255), pop((t-.2)/.35))
    if i == 1: text(d, 170, 'SARDOR', 62, k=k); text(d, 260, '-1000 TANGA', 76, YEL, k)
    if i == 2 and u > 1.0: text(d, 210, 'AJDARCHO!', 96, (120,255,140), pop((u-1)/.3))
    if i == 3:
        if u < 2.6: text(d, 170, 'ALISHER', 62, k=k); text(d, 260, 'BOR: 5 TANGA', 74, (255,130,100), k)
        elif u < 4.0: text(d, 220, 'XA-XA-XA!', 88, YEL, pop((u-2.6)/.25))
        else: text(d, 220, 'TOSH TUXUM...', 76, (200,200,210), pop((u-4)/.3))
    if i == 4 and u > 1.9: text(d, 220, 'ICHIDA KIM?!', 84, (210,140,255), pop((u-1.9)/.3))
    if i == 5: text(d, 220, 'YORDAM BERING!', 78, YEL, k)
    for n, (nom, gift, col) in ((6, ('1 LAYK', "= 1 BOLG'A ZARBASI", (255,80,110))), (7, ('5 KOMMENT', '= SEHRLI OLOV', (255,150,40))),
                                (8, ('1 OBUNA', "= AJDARLAR QIROLICHASI", (200,110,255)))):
        if i == n: text(d, 185, nom, 108, (255,255,255), k); text(d, 295, gift, 60, col, pop((u-.45)/.3))
    if i == 9:
        text(d, 150, '2-QISMDA', 84, YEL, k); text(d, 245, 'TUXUM YORILADI!', 72, k=pop((u-.2)/.3))
        for n, (lab, col) in enumerate((('1 LAYK = ZARBA', (230,55,100)), ('5 KOMMENT = OLOV', (235,125,25)), ('1 OBUNA = QIROLICHA', (135,70,215)))):
            e = pop((u-.8-n*.35)/.3)
            if e > 0:
                x = W/2 + (1-e)*700; y = 930 + n*84
                d.rounded_rectangle((x-270, y-34, x+270, y+34), 34, fill=col, outline=(255,255,255), width=5)
                d.text((x, y), lab, font=font(34), anchor='mm', fill=(255,255,255), stroke_width=3, stroke_fill=INK)
    for g in GAP:
        if g[0][1] <= a:
            cur_g = g
    if a >= GAP[0][0][1]:
        cur = max(n for n, (_, s) in enumerate(cur_g) if s <= a); st = cur//3*3; grp = cur_g[st:st+3]
        line = ' '.join(x for x, _ in grp); size = 54
        while font(size).getlength(line) > 660: size -= 2
        x = W/2 - font(size).getlength(line)/2
        for n, (word, _) in enumerate(grp):
            d.text((x, 1190), word, font=font(size), anchor='lm', fill=YEL if st+n == cur else (255,255,255), stroke_width=7, stroke_fill=INK)
            x += font(size).getlength(word+' ')
    for s in S[1:10]:
        if 0 <= a-s < .12: im = Image.blend(im, Image.new('RGB', im.size, (255,255,255)), .7*(1-(a-s)/.12))
    return im

def audio():
    R = 44100; N = int(SEK*R); mix = np.zeros(N); rng = np.random.default_rng(3)
    def add(t, x, v=1.0):
        i = int(t*R); j = min(N, i+len(x))
        if 0 <= i < N: mix[i:j] += x[:j-i]*v
    tt = lambda d: np.arange(int(d*R))/R
    def tone(f, d, dec=6): t = tt(d); return (np.sin(2*np.pi*f*t)+.3*np.sin(4*np.pi*f*t))*np.exp(-dec*t)*np.minimum(1, t*200)
    t = tt(1.0); boom = np.sin(2*np.pi*(80*t-25*t*t))*np.exp(-4*t)+rng.standard_normal(len(t))*np.exp(-12*t)*.4
    crack = rng.standard_normal(int(.08*R))*np.exp(-50*tt(.08))
    ding = np.concatenate([tone(1047,.08,4), tone(1568,.5,8)])
    n = 0; t = 0.0
    while t < SEK-.4:
        sir = K+11.8 < t < K+16.5
        base = [220, 220, 175, 196][(n//4) % 4]
        add(t, tone(base*[1,1.5,2,2.5,2,1.5,2,3][n % 8], .3, 10), .05 if sir else .09)
        if n % 4 == 0: add(t, tone(base/2, 1.6, 1.5), .14)
        if not sir and n % 2 == 0: add(t, np.sin(2*np.pi*60*tt(.2))*np.exp(-16*tt(.2)), .22)
        t += .25; n += 1
    for s in (3.55, 17.5, 20.25): add(K+s, boom, .65)
    for s in [2.6, 2.75, 2.9, 3.0]+[12.3+i*.33 for i in range(10)]: add(K+s, crack, .3)
    for i in range(12): add(K+1.6+i*.07, tone(1800+i*60, .12, 25), .08)
    for s in (.0, 16.6, 18.35, 20.3, 23.4): add(K+s, ding, .2)
    t = tt(1.9); add(K+18.3, np.convolve(rng.standard_normal(len(t)), np.ones(30)/30, 'same')*np.sin(np.pi*t/1.9), 1.6)
    mix = np.tanh(mix*1.1)*.32
    raw = subprocess.run(['ffmpeg','-v','error','-i','ovoz.mp3','-f','f32le','-ac','1','-ar',str(R),'-'], capture_output=True, check=True).stdout
    add(K, np.frombuffer(raw, '<f4').astype(float))
    p = np.abs(mix).max()
    if p > .95: mix *= .95/p
    with wave.open('audio.wav','wb') as f:
        f.setnchannels(1); f.setsampwidth(2); f.setframerate(R); f.writeframes((np.clip(mix,-1,1)*32767).astype('<i2').tobytes())

if __name__ == '__main__':
    audio()
    p = subprocess.Popen(['ffmpeg','-y','-v','error','-f','rawvideo','-pix_fmt','rgb24','-s',f'{W}x{H}','-r',str(FPS),'-i','-','-i','audio.wav',
        '-c:v','libx264','-pix_fmt','yuv420p','-crf','20','-af','loudnorm=I=-15:TP=-1.5','-ar','44100','-c:a','aac','-b:a','160k','-shortest','-movflags','+faststart','tuxum.mp4'], stdin=subprocess.PIPE)
    for i in range(int(SEK*FPS)):
        p.stdin.write(ustki(Image.open('kadr/%05d.jpg' % i).convert('RGB'), i/FPS).tobytes())
    p.stdin.close(); assert p.wait() == 0
