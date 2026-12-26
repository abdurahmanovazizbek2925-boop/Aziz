import math, random, subprocess, sys, json
from PIL import Image, ImageDraw, ImageFont, ImageFilter

W, H, K, FPS, SEK = 720, 1280, 2, 24, 60      # K - silliqlash uchun 2 barobar chizish
F = 1020 * K
FONT = '/usr/share/fonts/truetype/dejavu/DejaVuSans-Bold.ttf'
random.seed(5)
YORUG = (-.45, .75, -.5)

def mesh(rx, ry, rz, e=1.0, n=8, m=12):
    """e=1 shar, e<1 yumaloq qirrali quti"""
    f = lambda v: math.copysign(abs(v) ** e, v)
    P = []
    for i in range(n + 1):
        a = -math.pi / 2 + math.pi * i / n
        P.append([(rx * f(math.cos(a)) * f(math.cos(b)), ry * f(math.sin(a)), rz * f(math.cos(a)) * f(math.sin(b)))
                  for b in (2 * math.pi * j / m for j in range(m))])
    out = []
    for i in range(n):
        for j in range(m):
            q = [P[i][j], P[i][(j + 1) % m], P[i + 1][(j + 1) % m], P[i + 1][j]]
            c = [sum(p[k] for p in q) / 4 for k in range(3)]
            nr = [c[0] / rx ** 2, c[1] / ry ** 2, c[2] / rz ** 2]
            L = math.hypot(*nr) or 1
            out.append((q, [v / L for v in nr]))
    return out

def qosh(out, pos, rx, ry, rz, rang, e=1.0, yaw=0, off=(0, 0, 0), n=8, m=12):
    s, c = math.sin(yaw), math.cos(yaw)
    rot = lambda a, b, d: (a * c + d * s, b, -a * s + d * c)
    o = rot(*off)
    for q, nr in mesh(rx, ry, rz, e, n, m):
        pts = [tuple(pos[k] + o[k] + v[k] for k in range(3)) for v in (rot(*p) for p in q)]
        out.append((pts, rot(*nr), rang))

TERI, SOCH = (245, 200, 160), (70, 45, 30)
def bola(out, x, z, yaw, t, kat, koylak, yur=0, hol='kulgi', qol=0, y=0):
    """kat - bo'y; qol - qo'llar ko'tarilishi 0..1"""
    s = kat
    P = lambda a, b, d: (a * s, b * s, d * s)
    def q(off, r, col, e=1.0, n=7, m=10):
        qosh(out, (x, y, z), r[0] * s, r[1] * s, r[2] * s, col, e, yaw, P(*off), n, m)
    step = math.sin(t * 9) * .35 * yur
    for i, sx in enumerate((-.38, .38)):
        d = step if i else -step
        q((sx, .75, d), (.33, .8, .36), (50, 75, 130), .6)
        q((sx, .12, d + .12), (.36, .2, .5), (60, 45, 45), .7)
    q((0, 2.15, 0), (.85, .85, .55), koylak, .55, 8, 12)
    for i, sx in enumerate((-1.1, 1.1)):
        d = -step if i else step
        q((sx, 2.25 + qol * .7, d), (.26, .7, .3), koylak, .7)
        q((sx, 1.5 + qol * 2.0, d * 1.4), (.25, .25, .25), TERI)
    q((0, 3.75, 0), (.85, .82, .78), TERI, .9, 10, 14)
    q((0, 4.32, -.1), (.92, .48, .86), SOCH, .9, 8, 14)
    q((0, 3.9, -.42), (.9, .7, .55), SOCH)
    for sx in (-.3, .3):
        q((sx, 3.82, .76), (.13, .18, .08), (30, 25, 35), 1, 6, 8)
        q((sx + .04, 3.89, .84), (.045, .055, .03), (255, 255, 255), 1, 4, 6)
        q((sx * 1.7, 3.55, .7), (.13, .08, .05), (240, 150, 140), 1, 4, 8)
    if hol == 'kulgi':
        for i in range(-2, 3):
            q((i * .11, 3.38 + i * i * .035, .77), (.07, .045, .04), (150, 50, 50), 1, 4, 6)
    elif hol == 'xafa':
        for i in range(-2, 3):
            q((i * .11, 3.42 - i * i * .035, .77), (.07, .045, .04), (150, 50, 50), 1, 4, 6)
        for sx in (-.34, .34):
            q((sx, 3.55 - (t * 1.3 % .5), .82), (.06, .1, .05), (90, 180, 255), 1, 4, 6)

def daraxt(out, x, z, s=1.0):
    qosh(out, (x, 1.8 * s, z), .45 * s, 2 * s, .45 * s, (125, 85, 55), .7, n=6, m=8)
    for dx, dy, r in ((0, 4.8, 2.1), (-1.2, 3.9, 1.5), (1.2, 4.0, 1.4)):
        qosh(out, (x + dx * s, dy * s, z), r * s, r * s, r * s, (60, 150, 75), n=7, m=11)

def uy(out, x, z, col):
    qosh(out, (x, 2.5, z), 3, 2.6, 3, col, .2, n=10, m=16)
    qosh(out, (x, 5.6, z), 3.5, 1.2, 3.5, (190, 80, 65), .5)
    qosh(out, (x, 1.3, z - 3), .7, 1.3, .15, (120, 75, 50), .3, n=6, m=10)
    for sx in (-1.7, 1.7):
        qosh(out, (x + sx, 3, z - 3), .65, .65, .12, (170, 220, 255), .3, n=6, m=10)

def varrak(out, x, y, z, t):
    b = math.sin(t * 3) * .25
    qosh(out, (x + b, y, z), .9, 1.15, .12, (230, 45, 50), 1.9)
    qosh(out, (x + b, y, z - .14), .08, 1.1, .03, (255, 220, 90), .5, n=4, m=6)
    qosh(out, (x + b, y + .1, z - .14), .85, .07, .03, (255, 220, 90), .5, n=4, m=6)
    for i in range(1, 7):
        qosh(out, (x + b + math.sin(t * 5 - i) * .3, y - 1.1 - i * .4, z), .13, .13, .1,
             (255, 200, 50) if i % 2 else (80, 170, 255), n=4, m=6)

def fon(tun):
    top, past = ((15, 22, 55), (60, 70, 120)) if tun else ((100, 170, 245), (215, 240, 255))
    im = Image.new('RGB', (1, 64))
    for i in range(64):
        a = min(1, i / 36)
        im.putpixel((0, i), tuple(int(top[k] * (1 - a) + past[k] * a) for k in range(3)))
    im = im.resize((W * K, H * K), Image.BILINEAR)
    d = ImageDraw.Draw(im)
    r = random.Random(1)
    if tun:
        for _ in range(90):
            x, y = r.uniform(0, W * K), r.uniform(0, H * K * .42)
            d.ellipse((x, y, x + 4, y + 4), fill=(255, 250, 210))
        d.ellipse((1080, 180, 1240, 340), fill=(245, 240, 200))
    else:
        d.ellipse((1100, 170, 1290, 360), fill=(255, 225, 100))
        for x, y in ((200, 330), (760, 220), (1150, 560)):
            for dx, dy, rr in ((0, 0, 75), (80, -30, 95), (170, 5, 70)):
                d.ellipse((x + dx - rr, y + dy - rr, x + dx + rr, y + dy + rr), fill=(250, 252, 255))
    return im

FON = {}
def chiz(faces, cam, look, tun, soyalar):
    if tun not in FON: FON[tun] = fon(tun)
    im = FON[tun].copy()
    d = ImageDraw.Draw(im, 'RGBA')
    dx, dy, dz = (look[i] - cam[i] for i in range(3))
    yaw, pitch = math.atan2(dx, dz), math.atan2(dy, math.hypot(dx, dz))
    s, c, sp, cp = math.sin(yaw), math.cos(yaw), math.sin(pitch), math.cos(pitch)
    def kam(p):
        x, y, z = p[0] - cam[0], p[1] - cam[1], p[2] - cam[2]
        x, z = x * c - z * s, x * s + z * c
        return (x, y * cp - z * sp, y * sp + z * cp)
    pr = lambda v: (W * K / 2 + v[0] * F / v[2], H * K / 2 - v[1] * F / v[2])
    yer = (40, 75, 70) if tun else (120, 195, 90)
    ufq = H * K / 2 + math.tan(pitch) * F
    d.rectangle((0, ufq, W * K, H * K), fill=yer)
    def doira(x, z, r, col):
        v = [kam((x + r * math.cos(i / 16 * 6.283), .02, z + r * math.sin(i / 16 * 6.283))) for i in range(16)]
        if all(a[2] > .5 for a in v): d.polygon([pr(a) for a in v], fill=col)
    r = random.Random(9)
    for _ in range(170):
        x, z = r.uniform(-30, 30), r.uniform(-10, 90)
        doira(x, z, r.uniform(.15, .4), (255, 255, 255, 20) if r.random() < .5 else (20, 90, 30, 60))
    for x, z, rr in soyalar:
        doira(x, z, rr, (0, 30, 20, 75))
    L = math.hypot(*YORUG)
    tayyor = []
    for pts, n, col in faces:
        m = [sum(p[i] for p in pts) / 4 for i in range(3)]
        if sum(n[i] * (cam[i] - m[i]) for i in range(3)) <= 0: continue
        v = [kam(p) for p in pts]
        if any(a[2] < .5 for a in v): continue
        lam = max(0, sum(n[i] * YORUG[i] for i in range(3)) / L)
        yor = .58 + .55 * lam
        col = [v_ * yor for v_ in col]
        if tun: col = [col[0] * .5, col[1] * .55, col[2] * .8]
        e = [pr(a) for a in v]
        if max(p[0] for p in e) < 0 or min(p[0] for p in e) > W * K: continue
        mc = kam(m)
        tayyor.append((mc[0] ** 2 + mc[1] ** 2 + mc[2] ** 2, e, tuple(min(255, int(a)) for a in col)))
    tayyor.sort(key=lambda a: -a[0])
    for _, e, col in tayyor:
        d.polygon(e, fill=col, outline=col)
    return im, kam, pr

def aralash(a, b, u):
    u = max(0, min(1, u)); u = u * u * (3 - 2 * u)
    return tuple(a[i] + (b[i] - a[i]) * u for i in range(len(a)))

# T - gaplar boshlanadigan vaqtlar (so'zlar vaqtidan olinadi)
data = json.load(open('vaqt.json'))
GAP, T = data['gap'], data['t']
AKA, UKA = (45, 120, 220), (245, 165, 35)

def sahna(t):
    fc, soy = [], []
    tun = False
    def kid(x, z, yaw, kat, col, **kw):
        bola(fc, x, z, yaw, t, kat, col, **kw)
        soy.append((x, z, 1.25 * kat))
    def tree(x, z, s=1.0):
        daraxt(fc, x, z, s); soy.append((x, z, 2.2 * s))
    ip = None
    bosh = lambda i: T[i]
    if t < bosh(3):                                  # tanishuv
        u = t / bosh(3)
        uy(fc, -7, 19, (250, 215, 140)); uy(fc, 7, 23, (150, 200, 240))
        tree(-7, 9); tree(8, 12)
        kid(-1.6, 6, math.pi, .9, AKA, qol=max(0, math.sin((t - bosh(1)) * 4)) * .7 if bosh(1) < t < bosh(2) else 0)
        kid(1.6, 6, math.pi, .68, UKA, y=abs(math.sin(t * 5)) * .5 if t > bosh(2) else 0)
        cam, look = aralash((5, 7, -12), (0, 4, -6), u), (0, 2.6, 6)
    elif t < bosh(5):                                # sovg'a
        u = (t - bosh(3)) / (bosh(5) - bosh(3))
        uy(fc, -8, 20, (250, 215, 140)); tree(7, 13)
        sakra = abs(math.sin(t * 6)) * 1.1 if t > bosh(4) else 0
        kid(-1.9, 6, math.pi / 2 + .7, .9, AKA, qol=.35)
        kid(1.9, 6, -math.pi / 2 - .7, .68, UKA, y=sakra, qol=1 if sakra else 0)
        varrak(fc, -.1, 2.6, 5.2, 0)
        cam, look = aralash((0, 5, -8), (0, 3.6, -5), u), (0, 2.6, 6)
    elif t < bosh(7):                                # uchirish va shamol
        uzildi = t > bosh(6) + 1.6
        tree(-9, 20); tree(10, 30, 1.2); tree(-13, 36)
        kid(-1.7, 6, 0 if not uzildi else .3, .9, AKA, qol=.45)
        kid(1.5, 6, .15, .68, UKA, qol=.8, hol='xafa' if uzildi else 'kulgi')
        k = (1.5 + math.sin(t * 1.5), 8.2, 10)
        if uzildi: k = aralash(k, (9, 12, 34), (t - bosh(6) - 1.6) / 2.5)
        varrak(fc, *k, t * (3 if t > bosh(6) else 1))
        if not uzildi: ip = ((1.5, 2.8, 6), k)
        cam, look = (2, 5.5, -9), (.5, 5.2, 9)
    elif t < bosh(9):                                # ortidan yuguradi
        u = (t - bosh(7)) / (bosh(9) - bosh(7))
        for i in range(9):
            tree((-1) ** i * (5 + i % 3 * 2), 8 + i * 6, 1 + .2 * (i % 2))
        z = 5 + u * 32
        kid(0, z, 0, .68, UKA, yur=1)
        varrak(fc, math.sin(t) * 2, 9, z + 16, t)
        cam, look = (2.5, 6, z - 13), (0, 3.5, z + 5)
    elif t < bosh(11):                               # tun, adashdi
        tun = True
        u = (t - bosh(9)) / (bosh(11) - bosh(9))
        for x, z, s in ((-5, 9, 1.4), (5.5, 11, 1.2), (-9, 17, 1.5), (9, 20, 1.6), (1, 24, 1.5)):
            tree(x, z, s)
        kid(0, 6, math.pi + math.sin(t * .8) * .25, .68, UKA, hol='xafa')
        cam, look = aralash((3, 5.5, -9), (.5, 3.5, -3.5), u), (0, 2.4, 6)
    elif t < bosh(13):                               # aka qidiradi
        tun = True
        u = (t - bosh(11)) / (bosh(13) - bosh(11))
        for i in range(9):
            tree((-1) ** i * (6 + i % 3 * 2), 6 + i * 6, 1.3)
        z = 2 + u * 22
        kid(0, z, math.pi * 0 + math.sin(t * 2) * .5, .9, AKA, yur=1, hol='xafa' if t < bosh(12) else 'oddiy', qol=.3)
        qosh(fc, (1.2, 2.1, z + .5), .3, .4, .3, (255, 230, 120))
        cam, look = (3, 5.5, z + 13), (0, 3, z)
    elif t < bosh(18):                               # topdi
        tun = t < bosh(15)
        tree(0, 12, 1.8); tree(-10, 18); tree(10, 17)
        u = (t - bosh(13)) / 2
        quchoq = t > bosh(14)
        xa = aralash((-6, 0), (-.85 if quchoq else -2, 0), u)[0]
        xafa = bosh(15) < t < bosh(17)
        kid(xa, 6, math.pi - (-.5 if quchoq else -1), .9, AKA, yur=1 if u < 1 else 0, qol=.4 if quchoq else 0)
        kid(.85, 6, math.pi - (.5 if quchoq else .6), .68, UKA, hol='xafa' if xafa or not quchoq else 'kulgi', qol=.4 if quchoq else 0)
        cam, look = aralash((0, 5, -7), (0, 4, -3.5), (t - bosh(14)) / 5), (0, 2.6, 6)
    else:                                            # xotima
        u = (t - bosh(18)) / (SEK - bosh(18))
        uy(fc, -7, 38, (250, 215, 140)); uy(fc, 7, 42, (150, 200, 240))
        for i in range(4):
            tree(-8, 10 + i * 9); tree(8, 14 + i * 9)
        z = 6 + u * 12
        kid(-1.3, z, 0, .9, AKA, yur=1)
        kid(1.3, z, 0, .68, UKA, yur=1, qol=.5)
        varrak(fc, 2.6, 7.5 + u * 2, z + 6, t)
        ip = ((1.7, 2.6, z), (2.6 + math.sin(t * 3) * .25, 7.5 + u * 2, z + 6))
        cam, look = (0, 6 + u * 4, z - 13 - u * 4), (0, 3.6, z + 5)
    return fc, cam, look, tun, soy, ip

def yoz(d, y, s, olcham, rang=(255, 255, 255)):
    d.text((W / 2, y), s, font=ImageFont.truetype(FONT, olcham), fill=rang, anchor='mm',
           stroke_width=max(3, olcham // 11), stroke_fill=(20, 20, 40))

def kadr(t):
    fc, cam, look, tun, soy, ip = sahna(t)
    im, kam, pr = chiz(fc, cam, look, tun, soy)
    if ip:
        a, b = kam(ip[0]), kam(ip[1])
        if a[2] > .5 and b[2] > .5: ImageDraw.Draw(im).line((pr(a), pr(b)), fill=(90, 70, 60), width=4)
    im = im.resize((W, H), Image.LANCZOS)
    d = ImageDraw.Draw(im)
    if t < 3:
        yoz(d, 220, 'AKA-UKA', 100, (255, 215, 60))
    soz = ''
    for i, s in enumerate(GAP):
        if t >= T[i]: soz = s
    if soz and t < data['oxir'] + .6:
        qator, h = [], ''
        for w in soz.split():
            if h and len(h + w) > 24: qator.append(h.strip()); h = ''
            h += w + ' '
        qator.append(h.strip())
        for i, q in enumerate(qator):
            yoz(d, 1080 + i * 54, q, 40)
    if t > data['oxir'] + .6:
        yoz(d, 250, 'Uka - eng katta boylik', 48, (255, 215, 60))
    for chegara in (T[3], T[5], T[7], T[9], T[11], T[13], T[18]):   # sahnalar orasida xiralashish
        a = 1 - abs(t - chegara) / .25
        if a > 0: im = Image.blend(im, Image.new('RGB', im.size, (0, 0, 0)), a)
    return im

def main():
    p = subprocess.Popen(['ffmpeg', '-y', '-loglevel', 'error', '-f', 'rawvideo', '-pix_fmt', 'rgb24', '-s', '%dx%d' % (W, H),
                          '-r', str(FPS), '-i', '-', '-i', 'ovoz.mp3', '-map', '0:v', '-map', '1:a', '-c:v', 'libx264',
                          '-pix_fmt', 'yuv420p', '-crf', '21', '-c:a', 'aac', '-af', 'adelay=%d:all=1,apad' % (data['kech'] * 1000),
                          '-t', str(SEK), 'aka_uka.mp4'], stdin=subprocess.PIPE)
    from multiprocessing import Pool
    with Pool() as pool:
        for b in pool.imap(baytlar, range(FPS * SEK), 4):
            p.stdin.write(b)
    p.stdin.close()
    assert p.wait() == 0

def baytlar(i): return kadr(i / FPS).tobytes()

if __name__ == '__main__':
    main()
