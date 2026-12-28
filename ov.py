import math, subprocess, wave, functools
import numpy as np
from PIL import Image, ImageDraw, ImageFont
W, H, FPS, K = 720, 1280, 24, .3
INK = (32, 18, 44); YEL = (255, 215, 50); WHITE = (255, 255, 255)
font = functools.lru_cache(None)(lambda s: ImageFont.truetype('font.ttf', s))
def words(s): return [(x.rsplit(':', 1)[0], float(x.rsplit(':', 1)[1])) for x in s.split()]
def pop(x):
    if x <= 0: return 0.0
    if x >= 1: return 1.0
    return 1 + 2.7*(x-1)**3 + 1.7*(x-1)**2
def text(d, y, t, size, fill=WHITE, k=1.0, x=W/2):
    while font(size).getlength(t) > 660: size -= 2
    size = int(size*k)
    if size < 8: return
    d.text((x, y), t, font=font(size), fill=fill, anchor='mm', stroke_width=max(4, size//8), stroke_fill=INK)
def card(d, y, t, col, k):
    if k <= 0: return
    x = W/2 + (1-k)*700
    d.rounded_rectangle((x-290, y-36, x+290, y+36), 36, fill=col, outline=WHITE, width=5)
    d.text((x, y), t, font=font(34), anchor='mm', fill=WHITE, stroke_width=3, stroke_fill=INK)
def caption(d, a, cap, y=1180):
    said = [n for n, (_, s) in enumerate(cap) if s <= a]
    if not said: return
    cur = said[-1]; st = cur//3*3; grp = cap[st:st+3]
    line = ' '.join(x for x, _ in grp); size = 54
    while font(size).getlength(line) > 660: size -= 2
    x = W/2 - font(size).getlength(line)/2
    for n, (word, _) in enumerate(grp):
        d.text((x, y), word, font=font(size), anchor='lm', fill=YEL if st+n == cur else WHITE, stroke_width=7, stroke_fill=INK)
        x += font(size).getlength(word+' ')
def audio(SEK, booms=(), dings=(), dark=()):
    R = 44100; N = int(SEK*R); mix = np.zeros(N); rng = np.random.default_rng(3)
    def add(t, x, v=1.0):
        i = int(t*R); j = min(N, i+len(x))
        if 0 <= i < N: mix[i:j] += x[:j-i]*v
    tt = lambda d: np.arange(int(d*R))/R
    def tone(f, d, dec=6): t = tt(d); return (np.sin(2*np.pi*f*t)+.3*np.sin(4*np.pi*f*t))*np.exp(-dec*t)*np.minimum(1, t*200)
    t = tt(1.0); boom = np.sin(2*np.pi*(80*t-25*t*t))*np.exp(-4*t)+rng.standard_normal(len(t))*np.exp(-12*t)*.4
    ding = np.concatenate([tone(1047, .08, 4), tone(1568, .5, 8)])
    n = 0; t = 0.0
    while t < SEK-.4:
        sir = any(a <= t-K < b for a, b in dark)
        base = [220, 220, 175, 196][(n//8) % 4]
        if sir:
            if n % 4 == 0: add(t, tone(base/2*[1, 1.06][(n//4) % 2], 1.4, 2), .2)
        else:
            add(t, tone(base*[1, 1.5, 2, 2.5, 2, 1.5, 2, 3][n % 8], .3, 10), .09)
            if n % 4 == 0: add(t, tone(base/2, 1.6, 1.5), .13)
            if n % 2 == 0: add(t, np.sin(2*np.pi*60*tt(.2))*np.exp(-16*tt(.2)), .2)
        t += .25; n += 1
    for s in booms: add(K+s, boom, .55)
    for s in dings: add(K+s, ding, .2)
    mix = np.tanh(mix*1.1)*.32
    raw = subprocess.run(['ffmpeg','-v','error','-i','ovoz.mp3','-f','f32le','-ac','1','-ar',str(R),'-'], capture_output=True, check=True).stdout
    add(K, np.frombuffer(raw, '<f4').astype(float))
    p = np.abs(mix).max()
    if p > .95: mix *= .95/p
    with wave.open('audio.wav', 'wb') as f:
        f.setnchannels(1); f.setsampwidth(2); f.setframerate(R); f.writeframes((np.clip(mix, -1, 1)*32767).astype('<i2').tobytes())
def mux(SEK, ustki, name):
    p = subprocess.Popen(['ffmpeg','-y','-v','error','-f','rawvideo','-pix_fmt','rgb24','-s',f'{W}x{H}','-r',str(FPS),'-i','-','-i','audio.wav',
        '-c:v','libx264','-pix_fmt','yuv420p','-crf','20','-af','loudnorm=I=-15:TP=-1.5','-ar','44100','-c:a','aac','-b:a','160k','-shortest','-movflags','+faststart',name], stdin=subprocess.PIPE)
    for i in range(int(SEK*FPS)):
        p.stdin.write(ustki(Image.open('kadr/%05d.jpg' % i).convert('RGB'), i/FPS).tobytes())
    p.stdin.close(); assert p.wait() == 0
