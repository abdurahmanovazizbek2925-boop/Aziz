import sys, json, subprocess, functools, numpy as np
from PIL import Image, ImageDraw, ImageFont
from matn import V
FPS, W, H = 20, 540, 960
T = json.load(open('vaqt.json')); K = sys.argv[1]; SEK = T[K + '_sek']; nom, qism, gaplar = V[K]
font = functools.lru_cache(None)(lambda s: ImageFont.truetype('font.ttf', s))
def yoz(d, y, t, s, rang):
    while font(s).getlength(t) > W-40: s -= 2
    d.text((W/2, y), t, font=font(s), fill=rang, anchor='mm', stroke_width=max(4, s//8), stroke_fill=(32, 18, 44))
CAP = []
for g, (s, d) in zip(gaplar, T[K]):
    so = g.split(); jami = sum(len(x)+1 for x in so); t = s
    for n in range(0, len(so), 3):
        q = ' '.join(so[n:n+3]); u = d*sum(len(x)+1 for x in so[n:n+3])/jami; CAP.append((t, t+u, q)); t += u
p = subprocess.Popen(['ffmpeg', '-y', '-v', 'error', '-f', 'rawvideo', '-pix_fmt', 'rgb24', '-s', f'{W}x{H}', '-r', str(FPS), '-i', '-', '-i', K+'.wav',
    '-f', 'lavfi', '-i', f'anoisesrc=color=brown:d={SEK}:a=0.5', '-f', 'lavfi', '-i', f'sine=f=55:d={SEK}',
    '-filter_complex', f'[2:a]tremolo=f=0.2:d=0.8,volume={0.35 if K == "huss" else 0.1}[w];[3:a]tremolo=f=1.5:d=0.9,volume=0.25[s];[1:a]volume=1.6,aresample=44100[v];[v][w][s]amix=inputs=3:duration=longest:normalize=0,loudnorm=I=-15:TP=-1.5[a]',
    '-map', '0:v', '-map', '[a]', '-c:v', 'libx264', '-pix_fmt', 'yuv420p', '-crf', '27', '-ar', '44100', '-c:a', 'aac', '-b:a', '96k', '-shortest', '-movflags', '+faststart', K+'.mp4'], stdin=subprocess.PIPE)
for i in range(int(SEK*FPS)):
    t = i/FPS; im = Image.open('kadr/%05d.jpg' % i).convert('RGB'); d = ImageDraw.Draw(im)
    if t < 2.5: yoz(d, 90, nom, 58, (255, 215, 50)); yoz(d, 165, qism, 66, 'white')
    for a, b, q in CAP:
        if a <= t < b + .15: yoz(d, 870, q, 42, (255, 240, 120)); break
    if t > SEK - 1.3: yoz(d, 200, 'DAVOMI BOR...', 62, (255, 215, 50))
    p.stdin.write(im.tobytes())
p.stdin.close(); assert p.wait() == 0
