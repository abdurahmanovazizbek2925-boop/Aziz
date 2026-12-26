import math, random, subprocess
from PIL import Image, ImageDraw, ImageFont

W, H, FPS, SEK, F = 720, 1280, 24, 30, 700
random.seed(3)
FONT = '/usr/share/fonts/truetype/dejavu/DejaVuSans-Bold.ttf'
def font(s): return ImageFont.truetype(FONT, s)

def box(out, x, y, z, w, h, d, c, yaw=0, off=(0, 0, 0), windows=False, face=False):
    """(x,y,z) - model markazi, off - qism siljishi, y - pastki balandlik"""
    s, k = math.sin(yaw), math.cos(yaw)
    def P(a, b, e):
        a += off[0]; b += off[1]; e += off[2]
        return (x + a * k + e * s, y + b, z - a * s + e * k)
    a, e = w / 2, d / 2
    v = [P(i, j, l) for i in (-a, a) for j in (0, h) for l in (-e, e)]
    for ids, n, sh in (((0, 1, 3, 2), (-1, 0, 0), .72), ((4, 6, 7, 5), (1, 0, 0), .86),
                       ((2, 3, 7, 6), (0, 1, 0), 1.12), ((0, 2, 6, 4), (0, 0, -1), .80),
                       ((1, 5, 7, 3), (0, 0, 1), .98)):
        nx, ny, nz = n[0] * k + n[2] * s, n[1], -n[0] * s + n[2] * k
        q = [v[i] for i in ids]
        col = tuple(min(255, int(t * sh)) for t in c)
        dec = []
        if n[1] == 0 and (windows or (face and n == (0, 0, 1))):
            def at(u, t, q=q, n=n):
                lo = [p for p in q if p[1] == min(r[1] for r in q)]
                p0, p1 = lo[0], lo[1]
                return (p0[0] + (p1[0] - p0[0]) * u, p0[1] + h * t, p0[2] + (p1[2] - p0[2]) * u)
            def quad(u0, u1, t0, t1, cl):
                dec.append(([at(u0, t0), at(u1, t0), at(u1, t1), at(u0, t1)], cl))
            if windows:
                quad(.12, .42, .3, .75, (150, 215, 255)); quad(.58, .88, .3, .75, (150, 215, 255))
            else:
                quad(.2, .34, .55, .75, (25, 25, 30)); quad(.66, .8, .55, .75, (25, 25, 30))
                quad(.25, .75, .22, .32, (25, 25, 30))
        out.append((q, (nx, ny, nz), col, dec))

def odam(out, x, z, yaw, t, rang, yiqildi=0):
    if yiqildi > 0:
        for i in range(10):
            r = random.Random(i + int(x * 7))
            u = min(yiqildi, 1.2)
            box(out, x + r.uniform(-2, 2) * u, max(0, 3 + r.uniform(1, 5) * u - 5 * u * u),
                z + r.uniform(-2, 2) * u, .7, .7, .7, rang if i % 2 else (255, 205, 60), i)
        return
    q = math.sin(t * 8) * .35
    for i, sx in enumerate((-.5, .5)):
        box(out, x, 0, z, .9, 1.9, .9, (45, 55, 80), yaw, (sx, 0, q if i else -q))
    box(out, x, 1.9, z, 2, 1.9, 1, rang, yaw)
    for i, sx in enumerate((-1.45, 1.45)):
        box(out, x, 1.9, z, .8, 1.9, .9, (255, 205, 60), yaw, (sx, 0, -q if i else q))
    box(out, x, 3.85, z, 1.3, 1.2, 1.2, (255, 205, 60), yaw, face=True)
    box(out, x, 2.4, z, .35, .45, 2.2, (30, 30, 34), yaw, (1.45, 0, 1.2))

shahar = []
for side in (-1, 1):
    for i in range(10):
        z = i * 16 - 8
        col = random.choice([(230, 90, 80), (80, 150, 235), (240, 180, 60), (120, 200, 120), (170, 120, 220)])
        for fl in range(random.randint(2, 4)):
            for dz in (0, 4, 8):
                box(shahar, side * 15, fl * 4, z + dz, 7, 4, 4, col, windows=True)
    for i in range(12):
        z = i * 13 + 3
        box(shahar, side * 9, 0, z, .8, 2.5, .8, (130, 85, 45))
        box(shahar, side * 9, 2.5, z, 3, 2.5, 3, (50, 165, 70))
for x, z in ((-5, 34), (6, 58), (-3, 82)):
    box(shahar, x, 0, z, 2.6, 2.6, 2.6, (185, 135, 75))

def chiz(img, faces, cam, yaw, pitch):
    d = ImageDraw.Draw(img)
    s, c, sp, cp = math.sin(yaw), math.cos(yaw), math.sin(pitch), math.cos(pitch)
    def kam(p):
        x, y, z = p[0] - cam[0], p[1] - cam[1], p[2] - cam[2]
        x, z = x * c - z * s, x * s + z * c
        y, z = y * cp - z * sp, y * sp + z * cp
        return (x, y, z)
    def ekran(pts):
        v = [kam(p) for p in pts]
        res = []
        for i, a in enumerate(v):
            b = v[(i + 1) % len(v)]
            if a[2] > .3: res.append(a)
            if (a[2] > .3) != (b[2] > .3):
                t = (.3 - a[2]) / (b[2] - a[2])
                res.append(tuple(a[j] + (b[j] - a[j]) * t for j in range(3)))
        return [(W / 2 - p[0] * F / p[2] * -1, H / 2 - p[1] * F / p[2]) for p in res]
    def poly(pts, col):
        e = ekran(pts)
        if len(e) > 2: d.polygon(e, fill=col)
    for i in range(-3, 16):          # yer va yo'l
        z = i * 10
        poly([(-60, 0, z), (60, 0, z), (60, 0, z + 10), (-60, 0, z + 10)], (95, 190, 80) if i % 2 else (88, 180, 74))
        poly([(-7, 0, z), (7, 0, z), (7, 0, z + 10), (-7, 0, z + 10)], (95, 98, 108))
        poly([(-.25, 0, z + 2), (.25, 0, z + 2), (.25, 0, z + 7), (-.25, 0, z + 7)], (250, 240, 150))
    tartib = []
    for q, n, col, dec in faces:
        m = [sum(p[j] for p in q) / 4 for j in range(3)]
        if sum(n[j] * (cam[j] - m[j]) for j in range(3)) <= 0: continue
        v = kam(m)
        if v[2] < -12: continue
        tartib.append((v[0] ** 2 + v[1] ** 2 + v[2] ** 2, q, col, dec))
    tartib.sort(key=lambda a: -a[0])
    for _, q, col, dec in tartib:
        poly(q, col)
        for dq, dc in dec: poly(dq, dc)

def matn(d, y, s, olcham, rang=(255, 255, 255)):
    d.text((W / 2, y), s, font=font(olcham), fill=rang, anchor='mm', stroke_width=max(3, olcham // 12), stroke_fill=(15, 15, 30))

# ovozdagi so'zlar vaqti (ovoz 1-soniyadan boshlanadi)
SUB = [(0, 'Tayyormisiz?'), (1.04, 'Sizni kvadrat olam kutyapti!'), (3.28, 'Shaharda dushman botlar yuribdi,'),
       (5.16, 'ular sizni qidiryapti.'), (6.68, "Yo'lga chiqing,"), (7.56, 'binolar ortiga yashiring'),
       (8.96, 'va nishonni aniq oling.'), (10.6, "Boshga tegsa, bir o'qda yiqiladi!"), (12.88, "Ehtiyot bo'ling,"),
       (13.72, 'joningiz tugab qolmasin.'), (15.4, "O'q tugadimi?"), (16.4, "Qurol o'zi qayta o'qlanadi."),
       (18.28, 'Qancha dushmanni yenga olasiz?'), (20.04, "Do'stlaringizdan ko'proq ball to'plang."),
       (22.36, "Otishma o'yini."), (23.4, "Hoziroq o'ynab ko'ring!"), (25.0, '')]
BOTLAR = [(-3, 62, (220, 60, 60), 11.3), (4, 70, (150, 70, 200), 13.0), (-2, 78, (240, 130, 30), 14.9),
          (3, 88, (220, 60, 60), 18.0), (-4, 96, (30, 170, 180), 20.0)]

def kadr(t):
    img = Image.new('RGB', (W, H), (135, 200, 250))
    faces = list(shahar)
    if t < 7:                        # shahar ustidan uchish
        cam, yaw, pitch = (8 * math.sin(t * .35), 20 - t * 1.6, t * 5), .15 * math.sin(t * .5), -.32 + t * .03
        for i, (x, z, r, _) in enumerate(BOTLAR):
            odam(faces, x, 28 + i * 9 - t * .8, math.pi, t + i, r)
    elif t < 22:                     # birinchi shaxs, otishma
        u = t - 7
        pz = 32 + u * 3.4
        cam = (0, 4.2 + .12 * math.sin(u * 8), pz)
        nishon = [b for b in BOTLAR if t < b[3]]
        yaw = pitch = 0
        for x, z, r, o in BOTLAR:
            zz = max(z - max(0, min(t, o) - 7) * 1.2, pz + 7)
            odam(faces, x, zz, math.atan2(-x, pz - zz), t + x, r, t - o if t >= o else 0)
        if nishon:
            x, z, r, o = nishon[0]
            zz = max(z - (t - 7) * 1.2, pz + 7)
            k = max(0, min(1, 1 - (o - t - .3) / 1.0))
            yaw = math.atan2(x, zz - pz) * k
            pitch = math.atan2(.3, zz - pz) * k
    else:                            # g'alaba
        u = t - 22
        a = u * .45 - .5
        cam, yaw, pitch = (6.5 * math.sin(a), 5.5, 110 - 6.5 * math.cos(a) - 3), -a, -.14
        odam(faces, 0, 110, math.pi, t * .2, (40, 120, 230))
    chiz(img, faces, cam, yaw, pitch)
    d = ImageDraw.Draw(img)
    if 7 <= t < 22:
        otdi = any(0 <= o - t < .12 or 0 <= o - .35 - t < .12 for *_, o in BOTLAR)
        sil = 25 if otdi else 0
        d.polygon([(420, 1280), (400, 900 + sil), (480, 880 + sil), (640, 1280)], fill=(55, 58, 68))
        d.polygon([(390, 900 + sil), (380, 780 + sil), (455, 765 + sil), (485, 885 + sil)], fill=(35, 37, 45))
        d.polygon([(500, 1280), (470, 1070), (610, 1020), (720, 1200), (720, 1280)], fill=(255, 205, 60))
        if otdi:
            d.regular_polygon((410, 745, 60), 8, rotation=int(t * 900) % 45, fill=(255, 215, 60))
        for a, b, c2, e in ((-45, 0, -14, 0), (14, 0, 45, 0), (0, -45, 0, -14), (0, 14, 0, 45)):
            d.line((W / 2 + a, H / 2 + b, W / 2 + c2, H / 2 + e), fill='white', width=6)
        ball = sum(t >= o for *_, o in BOTLAR)
        oq = 30 - ball * 3 if not 15.4 <= t - 1 < 16.6 else '...'
        matn(d, 70, "Ball: %d    O'q: %s" % (ball, oq), 40)
        for *_, o in BOTLAR:
            if 0 <= t - o < .9: matn(d, 440 - (t - o) * 60, 'BOSHGA! +1', 60, (255, 220, 40))
    if t >= 24:
        matn(d, 250, 'OTISHMA', 110, (255, 215, 50))
        matn(d, 370, "Hoziroq o'ynab ko'ring!", 44)
    soz = ''
    for bosh, s in SUB:
        if t - 1 >= bosh: soz = s
    if soz and t < 24.5:
        qator, hozir = [], ''
        for w in soz.split():
            if len(hozir + w) > 22: qator.append(hozir); hozir = ''
            hozir += w + ' '
        qator.append(hozir)
        for i, q in enumerate(qator):
            matn(d, 1010 + i * 56, q.strip(), 44)
    return img

if __name__ == '__main__':
    p = subprocess.Popen(['ffmpeg', '-y', '-loglevel', 'error', '-f', 'rawvideo', '-pix_fmt', 'rgb24', '-s', '%dx%d' % (W, H),
                          '-r', str(FPS), '-i', '-', '-itsoffset', '1', '-i', 'ovoz.mp3', '-map', '0:v', '-map', '1:a',
                          '-c:v', 'libx264', '-pix_fmt', 'yuv420p', '-crf', '21', '-c:a', 'aac', '-af', 'apad',
                          '-t', str(SEK), 'otishma.mp4'], stdin=subprocess.PIPE)
    for i in range(FPS * SEK):
        p.stdin.write(kadr(i / FPS).tobytes())
    p.stdin.close()
    assert p.wait() == 0
