import math, json, random, subprocess
from PIL import Image, ImageDraw, ImageFont, ImageFilter, ImageChops

W, H, FPS, SEK = 720, 1280, 24, None
D = json.load(open('v.json'))          # gaplar, vaqtlar
T, GAP, KECH = D['t'], D['gap'], D['kech']
SEK = D['sek']
FONT = '/usr/share/fonts/truetype/dejavu/DejaVuSans-Bold.ttf'
F = 900
L = (-.4, .8, -.45)

def quti(out, c, o, col, yaw=0, yon=0, nur=False):
    """c - markaz, o - o'lcham; nur - o'zi yonadi"""
    s, k = math.sin(yaw), math.cos(yaw)
    def P(i, j, l):
        x, y, z = i * o[0] / 2, j * o[1] / 2, l * o[2] / 2
        return (c[0] + x * k + z * s, c[1] + y, c[2] - x * s + z * k)
    for ids, n in ((((-1,-1,-1),(-1,-1,1),(-1,1,1),(-1,1,-1)), (-1,0,0)), (((1,-1,-1),(1,1,-1),(1,1,1),(1,-1,1)), (1,0,0)),
                   (((-1,1,-1),(-1,1,1),(1,1,1),(1,1,-1)), (0,1,0)), (((-1,-1,-1),(-1,1,-1),(1,1,-1),(1,-1,-1)), (0,0,-1)),
                   (((-1,-1,1),(1,-1,1),(1,1,1),(-1,1,1)), (0,0,1))):
        out.append(([P(*i) for i in ids], (n[0]*k+n[2]*s, n[1], -n[0]*s+n[2]*k), col, nur))

TERI = (255, 205, 90)
def odam(out, x, z, yaw, t, koylak, soch, kap=0.0, yur=0, ogiz='kulgi', otir=False, koz=(25,20,30)):
    """kap: 1 - kapyushon yopiq, 0 - ochiq"""
    s, c = math.sin(yaw), math.cos(yaw)
    def q(off, o, col, nur=False):
        a, b, d = off
        quti(out, (x + a*c + d*s, b - (.7 if otir else 0), z - a*s + d*c), o, col, yaw, nur=nur)
    st = math.sin(t*9)*.4*yur
    for sx, i in ((-.45, 1), (.45, -1)):
        q((sx, .9, st*i), (.85, 1.8, .9), (35, 40, 70))
        q((sx*3.1, 2.75, -st*i), (.8, 1.9, .9), koylak)
        q((sx*3.1, 1.65, -st*i*1.3), (.75, .45, .85), TERI)
    q((0, 2.75, 0), (1.9, 1.9, 1.0), koylak)
    q((0, 4.45, 0), (1.5, 1.45, 1.4), TERI)
    if kap > .02:       # kapyushon
        q((0, 5.3, -.05), (1.85, .35, 1.7), koylak)
        q((0, 4.5, -.75), (1.85, 1.7, .3), koylak)
        for sx in (-.88, .88): q((sx, 4.45, 0), (.2, 1.6, 1.7), koylak)
        q((0, 5.2 - .75*kap, .82), (1.6, .25 + 1.1*kap, .12), (12, 8, 22))
    else:
        q((0, 5.25, -.05), (1.65, .4, 1.55), soch)
        q((0, 4.7, -.72), (1.65, 1.2, .25), soch)
    if kap < .6:
        for sx in (-.34, .34):
            q((sx, 4.6, .73), (.22, .34, .06), koz)
        if ogiz == 'kulgi':
            q((0, 4.05, .73), (.6, .1, .06), (90, 30, 30))
            for sx in (-.34, .34): q((sx, 4.13, .73), (.12, .1, .06), (90, 30, 30))
        else:
            q((0, 4.05, .73), (.35, .4, .06), (90, 30, 30))
    else:               # qorong'ida yonuvchi ko'zlar
        for sx in (-.32, .32): q((sx, 4.2, .9), (.2, .1, .05), (190, 90, 255), True)

def parta(out, x, z):
    quti(out, (x, 2.0, z), (3.4, .25, 1.9), (150, 95, 60))
    for sx in (-1.5, 1.5):
        quti(out, (x+sx, 1.0, z), (.2, 2.0, 1.6), (70, 60, 90))

def xona(soat, tun):
    fon, obj = [], []
    def tekis(p, col, nur=False): fon.append((p, None, col, nur))
    tekis([(-12,0,-30),(12,0,-30),(12,0,20),(-12,0,20)], (120, 85, 75))
    for i in range(-30, 20, 3):
        tekis([(-12,.01,i),(12,.01,i),(12,.01,i+.12),(-12,.01,i+.12)], (85, 58, 55))
    tekis([(-12,0,20),(12,0,20),(12,14,20),(-12,14,20)], (150, 125, 190))
    for sx in (-12, 12):
        tekis([(sx,0,-30),(sx,0,20),(sx,14,20),(sx,14,-30)], (115, 95, 165))
        for z in (-8, 1, 10):
            tekis([(sx*.998,3.5,z),(sx*.998,3.5,z+5.5),(sx*.998,9.5,z+5.5),(sx*.998,9.5,z)],
                  (60, 45, 130) if tun else (170, 215, 255), True)
            tekis([(sx*.996,3.5,z+2.6),(sx*.996,3.5,z+2.9),(sx*.996,9.5,z+2.9),(sx*.996,9.5,z+2.6)], (70, 50, 80))
    tekis([(-7,2.6,19.9),(7,2.6,19.9),(7,8,19.9),(-7,8,19.9)], (120, 80, 55))
    tekis([(-6.6,3,19.8),(6.6,3,19.8),(6.6,7.6,19.8),(-6.6,7.6,19.8)], (35, 85, 70))
    r = random.Random(4)
    for y in (6.6, 5.7, 4.8):
        x = -5.5
        while x < 2:
            w = r.uniform(.5, 1.6)
            tekis([(x,y,19.7),(x+w,y,19.7),(x+w,y+.12,19.7),(x,y+.12,19.7)], (215, 225, 220), True)
            x += w + .35
    cy, cr = 10.8, 1.7     # soat
    for rr, col, zz in ((cr, (220, 175, 60), 19.6), (cr*.84, (245, 240, 220), 19.5)):
        tekis([(rr*math.cos(i/24*6.283), cy+rr*math.sin(i/24*6.283), zz) for i in range(24)], col, True)
    for a, ln, w in ((soat, 1.25, .09), (soat/12+1, .85, .13)):
        dx, dy = math.sin(a), math.cos(a)
        tekis([(-dy*w, cy+dx*w, 19.4), (dy*w, cy-dx*w, 19.4), (dx*ln, cy+dy*ln, 19.4)], (30, 20, 40), True)
    for z in (0, 6.5):
        for x in (-6, 0, 6):
            if not (tun and x == 0): parta(obj, x, z)
    return fon, obj

def chiz(fon, obj, cam, look, yorug, rang):
    im = Image.new('RGB', (W, H), (20, 12, 40))
    d = ImageDraw.Draw(im)
    dx, dy, dz = (look[i]-cam[i] for i in range(3))
    yaw, pit = math.atan2(dx, dz), math.atan2(dy, math.hypot(dx, dz))
    s, c, sp, cp = math.sin(yaw), math.cos(yaw), math.sin(pit), math.cos(pit)
    def kam(p):
        x, y, z = p[0]-cam[0], p[1]-cam[1], p[2]-cam[2]
        x, z = x*c - z*s, x*s + z*c
        return (x, y*cp - z*sp, y*sp + z*cp)
    def poly(pts, col):
        v = [kam(p) for p in pts]; r = []
        for i, a in enumerate(v):
            b = v[(i+1) % len(v)]
            if a[2] > .4: r.append(a)
            if (a[2] > .4) != (b[2] > .4):
                u = (.4-a[2])/(b[2]-a[2]); r.append(tuple(a[j]+(b[j]-a[j])*u for j in range(3)))
        if len(r) > 2:
            d.polygon([(W/2 + p[0]*F/p[2], H/2 - p[1]*F/p[2]) for p in r], fill=col)
    def boya(col, lam, nur):
        if nur: return col
        return tuple(min(255, int(col[i]*lam*yorug*rang[i])) for i in range(3))
    for p, _, col, nur in fon:
        poly(p, boya(col, 1, nur))
    ln = math.hypot(*L); t = []
    for p, n, col, nur in obj:
        m = [sum(q[i] for q in p)/len(p) for i in range(3)]
        if sum(n[i]*(cam[i]-m[i]) for i in range(3)) <= 0: continue
        v = kam(m)
        lam = .62 + .5*max(0, sum(n[i]*L[i] for i in range(3))/ln)
        t.append((v[0]**2+v[1]**2+v[2]**2, p, boya(col, lam, nur)))
    for _, p, col in sorted(t, key=lambda a: -a[0]):
        poly(p, col)
    return im

def ara(a, b, u):
    u = max(0, min(1, u)); u = u*u*(3-2*u)
    return tuple(a[i]+(b[i]-a[i])*u for i in range(3))

KOK, QORA_SOCH = (50, 140, 230), (50, 30, 25)
SIR = (70, 35, 110)

def yoz(d, y, s, o, col=(255,255,255)):
    d.text((W/2, y), s, font=ImageFont.truetype(FONT, o), fill=col, anchor='mm', stroke_width=max(3, o//10), stroke_fill=(15,5,30))

def jurnal(t):
    im = Image.new('RGB', (W, H), (45, 25, 80)); d = ImageDraw.Draw(im)
    d.rounded_rectangle((60, 230, 660, 960), 20, fill=(240, 232, 205))
    yoz(d, 290, '7-B SINF JURNALI', 36, (255, 215, 60))
    fk = ImageFont.truetype(FONT, 34)
    for i, n in enumerate(range(25, 30)):
        y = 380 + i*100
        d.line((90, y+40, 630, y+40), fill=(150, 140, 170), width=2)
        d.text((100, y), '%d.' % n, font=fk, fill=(70, 60, 90), anchor='lm')
        if n < 28: d.text((180, y), '____________', font=fk, fill=(70, 60, 90), anchor='lm')
    u = max(0, min(1, (t - T[2] - .7)/1.6))
    big = ImageFont.truetype(FONT, 46)
    d.text((180, 680), 'AZIZBEK', font=big, fill=(30, 40, 120), anchor='lm')
    if u > 0:
        x = 175 + 270*u
        d.rectangle((175, 650, x, 708), fill=(240, 232, 205))
        if u < 1: d.rounded_rectangle((x-20, 645, x+45, 715), 12, fill=(240, 120, 150), outline=(60, 30, 50), width=5)
    v = max(0, min(1, (t - T[3] - .2)/1.3))
    if v > 0:
        s = "29-O'QUVCHI"
        d.text((180, 780), s[:int(len(s)*v)+1], font=big, fill=(200, 25, 40), anchor='lm')
    z = 1 + .14*min(1, max(0, t - T[2])/(T[4] - T[2]))
    im = im.resize((int(W*z), int(H*z)))
    a, b = (im.width-W)//2, (im.height-H)//2
    return im.crop((a, b, a+W, b+H))

def sahna(t):
    # gaplar: 0 sinf 1 jurnal 2 sana 3 orqa parta 4 o'qituvchi 5 chiroq 6 "faqat sen" 7 yechdi 8 yuz 9 ertangi 10 chiqma 11 final
    if t < T[3]: return jurnal(t)
    tun = t >= T[5]
    soat = 2.2 if not tun else 2.2 - (t-T[5])*7
    fon, obj = xona(soat, tun)
    yorug, rang = (1.0, (1, .98, 1.05)) if not tun else (.55, (.85, .65, 1.35))
    if t >= T[7]: yorug = .85
    if T[5] <= t < T[5] + 1.0 and int(t*14) % 2: yorug = .12
    pi = math.pi
    if t < T[4]:                                   # orqa partadagi bola
        u = (t-T[3])/(T[4]-T[3])
        odam(obj, 6, 8, pi, t, SIR, QORA_SOCH, kap=1, otir=True)
        odam(obj, 0, -1, 0, t, KOK, QORA_SOCH)
        cam, look = ara((-2, 8, -13), (3, 6, -1), u), ara((1, 4, 4), (6, 4, 8), u)
    elif t < T[5]:                                 # o'qituvchi
        odam(obj, -3, 13, pi+.35, t, (180, 60, 90), (90, 90, 95), ogiz='hay')
        odam(obj, 1.5, 7, -.4, t, KOK, QORA_SOCH, ogiz='hay')
        cam, look = ara((3, 7, -6), (1.5, 6.5, -3), (t-T[4])/4), (-.8, 4, 11)
    elif t < T[6]:                                 # chiroq o'chdi
        odam(obj, 6, 8, pi, t, SIR, QORA_SOCH, kap=1, otir=True)
        cam, look = (0, 6, -14), ara((0, 5, 8), (0, 10, 18), (t-T[5])/1.5)
    elif t < T[7]:                                 # faqat sen
        odam(obj, 0, 3, pi, t, SIR, QORA_SOCH, kap=1)
        cam, look = ara((0, 5, -9), (0, 4.8, -4), (t-T[6])/2.5), (0, 3.9, 3)
    elif t < T[9]:                                 # yuzini ochadi
        k = 1 - min(1, max(0, (t-T[7]-.6)/(T[8]-T[7]-.3)))
        odam(obj, 0, 3, pi, t, SIR, QORA_SOCH, kap=k, koz=(150, 40, 220))
        cam, look = ara((0, 4.6, -4), (0, 4.5, -2), (t-T[8])/.4), (0, 4.4, 3)
    elif t < T[11]:                                # ikki Azizbek
        odam(obj, 2.3, 3, -pi/2-.55, t, SIR, QORA_SOCH, koz=(150, 40, 220), ogiz='kulgi')
        odam(obj, -2.3, 3, pi/2+.55, t, KOK, QORA_SOCH, ogiz='hay')
        cam, look = ara((0, 6, -10), (0, 5, -7.5), (t-T[9])/4), (0, 3.6, 3)
    else:                                          # eshik qulflanadi
        fon.append(([(-3,0,19.85),(3,0,19.85),(3,9,19.85),(-3,9,19.85)], None, (110, 65, 45), False))
        fon.append(([(1.6,3.8,19.3),(2.4,3.8,19.3),(2.4,4.8,19.3),(1.6,4.8,19.3)], None, (255, 200, 60), True))
        obj = []
        odam(obj, 0, 10, 0, t, KOK, QORA_SOCH, yur=1 if t < T[11]+1 else 0)
        cam, look = ara((0, 6, -3), (0, 6, 2), (t-T[11])/3), (0, 5, 16)
    im = chiz(fon, obj, cam, look, yorug, rang)
    if tun:    # yengil nur taralishi
        g = im.point(lambda v: max(0, v-120)*2).filter(ImageFilter.GaussianBlur(14))
        im = ImageChops.screen(im, g)
    return im

def kadr(i):
    t = i/FPS
    a = max(0, t - KECH)
    im = sahna(a)
    d = ImageDraw.Draw(im)
    d.rectangle((0, 40, W, 130), fill=(25, 10, 45))
    yoz(d, 85, "29-O'QUVCHI • 2-QISM", 44, (255, 215, 60))
    soz = ''
    for k, s in enumerate(GAP):
        if a >= T[k]: soz = s
    if t >= KECH and a < D['oxir']+.5:
        q, h = [], ''
        for w in soz.split():
            if h and len(h+w) > 22: q.append(h.strip()); h = ''
            h += w + ' '
        q.append(h.strip())
        for k, s in enumerate(q): yoz(d, 1040 + k*58, s, 44)
    if a > D['oxir']:
        yoz(d, 560, '«29» DEB YOZ!', 70, (255, 215, 60))
    for ch in (2, 4, 7, 8, 9, 10):
        u = 1 - abs(a-T[ch])/.18
        if u > 0: im = Image.blend(im, Image.new('RGB', im.size), u)
    return im.tobytes()

if __name__ == '__main__':
    p = subprocess.Popen(['ffmpeg','-y','-loglevel','error','-f','rawvideo','-pix_fmt','rgb24','-s','720x1280','-r',str(FPS),'-i','-',
        '-i','ovoz.mp3','-f','lavfi','-i','aevalsrc=0.05*sin(2*PI*55*t)+0.03*sin(2*PI*82.5*t)*sin(2*PI*0.25*t):s=44100',
        '-filter_complex','[1:a]adelay=%d:all=1,apad[v];[v][2:a]amix=inputs=2:duration=longest:normalize=0[a]' % (KECH*1000),
        '-map','0:v','-map','[a]','-c:v','libx264','-pix_fmt','yuv420p','-crf','21','-c:a','aac','-t',str(SEK),'29.mp4'], stdin=subprocess.PIPE)
    from multiprocessing import Pool
    with Pool() as pool:
        for b in pool.imap(kadr, range(int(SEK*FPS)), 4): p.stdin.write(b)
    p.stdin.close(); assert p.wait() == 0
