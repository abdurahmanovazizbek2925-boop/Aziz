import math, random, subprocess, sys, os, functools
from PIL import Image, ImageDraw, ImageFont, ImageFilter

W, H, FPS = 720, 1280, 30
INK = (38, 22, 48)
F = os.path.join(os.path.dirname(os.path.abspath(__file__)), 'font.ttf')
font = functools.lru_cache(None)(lambda s: ImageFont.truetype(F, s))

# (video start, duration, audio start, audio end)
SC = [(0, 2.0, None, None), (2, 4.6, 0, 4.6), (6.6, 5.1, 4.6, 9.7), (11.7, 5.3, 9.7, 15.0), (17.0, 4.5, 15.0, 19.5), (21.5, 3.0, 19.5, 22.5), (24.5, 2.9, 22.5, 25.4), (27.4, 3.25, 25.4, 28.65), (30.65, 4.15, 28.65, 32.8), (34.8, 9.2, None, None)]

CAP = [[],
 [("Bu",0),("tinch",.32),("o'rmonda",.68),("chumolilar",1.44),("o'z",2.24),("uyida",2.48),("baxtli",2.88),("yashardi.",3.32)],
 [("Lekin",4.96),("bir",5.44),("kuni",5.64),("Shuhrat",6.08),("aka",6.48),("keldi...",6.68),("va",7.48),("ularning",7.6),("uyini",8.08),("buzib",8.48),("yubordi!",8.85)],
 [("Chumoli",9.99),("sardor",10.4),("baqirdi:",10.88),("Yetar!",11.76),("Shuhrat",12.56),("akaga",12.96),("qarshi",13.24),("jang",13.68),("uyushtiramiz!",13.96)],
 [("Ammo",15.2),("biz",15.6),("juda",15.92),("kichkinamiz.",16.28),("Bizga",17.36),("sizning",17.68),("yordamingiz",18.04),("kerak!",18.8)],
 [("Bitta",19.6),("layk",20.0),("—",20.45),("bitta",20.8),("jangchi",21.28),("chumoli!",21.68)],
 [("Beshta",22.56),("komment",22.96),("—",23.55),("ulkan",23.84),("katapulta!",24.4)],
 [("Bitta",25.44),("obuna",25.84),("—",26.4),("chumolilar",26.48),("qirolichasi",27.12),("uyg'onadi!",27.84)],
 [("Qani,",28.71),("yordam",29.12),("bering!",29.52),("Ikkinchi",30.08),("qismda",30.52),("katta",31.04),("jang",31.6),("boshlanadi!",31.88)],
 []]

def ease(x):
    x = max(0, min(1, x)); return x*x*(3-2*x)
def pop(x):
    if x <= 0: return 0.0
    if x >= 1: return 1.0
    return 1 + 2.7*(x-1)**3 + 1.7*(x-1)**2

def grad(c1, c2, h=H):
    g = Image.new('RGB', (1, h))
    for y in range(h):
        k = y/(h-1); g.putpixel((0, y), tuple(int(a+(b-a)*k) for a, b in zip(c1, c2)))
    return g.resize((W, h)).convert('RGBA')

def cloud(d, x, y, s, col):
    for dx, dy, r in ((0,0,50),(55,-22,62),(115,0,48),(60,14,55)):
        d.ellipse((x+(dx-r)*s, y+(dy-r*.8)*s, x+(dx+r)*s, y+(dy+r*.8)*s), fill=col)

@functools.lru_cache(None)
def bg(kind):
    sky = {'day':((72,160,255),(205,240,255)), 'storm':((55,20,70),(235,95,70)),
           'eve':((55,40,130),(255,160,110)), 'night':((12,12,50),(70,50,130))}[kind]
    im = grad(*sky); d = ImageDraw.Draw(im); rnd = random.Random(3)
    if kind in ('night','eve'):
        for _ in range(90):
            x, y, r = rnd.randrange(W), rnd.randrange(600), rnd.choice((1,2,2,3))
            d.ellipse((x-r,y-r,x+r,y+r), fill=(255,250,210))
    cc = {'day':(255,255,255),'storm':(120,55,95),'eve':(255,185,160),'night':(60,55,120)}[kind]
    cloud(d, 40, 170, 1.2, cc); cloud(d, 470, 330, .9, cc); cloud(d, 250, 80, .6, cc)
    tone = {'day':1.0,'storm':.55,'eve':.75,'night':.45}[kind]
    c = lambda *v: tuple(int(a*tone) for a in v)
    d.ellipse((-300,640,460,1300), fill=c(120,200,120)); d.ellipse((260,600,1100,1300), fill=c(90,180,115))
    for x in range(-20, 760, 90):
        y = 700 + rnd.randrange(-30, 30)
        d.rectangle((x-7,y,x+7,y+90), fill=c(120,80,60))
        for dx, dy, r in ((0,-20,42),(-28,8,32),(28,8,32)):
            d.ellipse((x+dx-r,y+dy-r,x+dx+r,y+dy+r), fill=c(60,150,90))
    d.rectangle((0,830,W,H), fill=c(105,195,85))
    d.ellipse((-200,800,W+200,900), fill=c(105,195,85))
    for _ in range(420):
        x, y = rnd.randrange(W), rnd.randrange(830, H)
        d.line((x,y,x+rnd.randrange(-6,7),y-rnd.randrange(10,24)), fill=c(65,150,60), width=4)
    for _ in range(26):
        x, y = rnd.randrange(W), rnd.randrange(860, H); col = rnd.choice(((255,255,255),(255,150,190),(255,220,80)))
        for a in range(5):
            px, py = x+9*math.cos(a*1.256), y+9*math.sin(a*1.256)
            d.ellipse((px-6,py-6,px+6,py+6), fill=c(*col))
        d.ellipse((x-5,y-5,x+5,y+5), fill=c(255,180,40))
    return im

class Pen:
    """draws at 2x, coordinates in 1x"""
    def __init__(s, w, h):
        s.im = Image.new('RGBA', (w*2, h*2)); s.d = ImageDraw.Draw(s.im); s.w, s.h = w, h
    def el(s, x, y, rx, ry, fill, out=INK, lw=4):
        s.d.ellipse(((x-rx)*2,(y-ry)*2,(x+rx)*2,(y+ry)*2), fill=fill, outline=out, width=lw*2)
    def poly(s, pts, fill, out=INK, lw=4):
        q = [(x*2,y*2) for x,y in pts]; s.d.polygon(q, fill=fill)
        if out: s.d.line(q+q[:2], fill=out, width=lw*2, joint='curve')
    def line(s, pts, col=INK, lw=5):
        q = [(x*2,y*2) for x,y in pts]; s.d.line(q, fill=col, width=lw*2, joint='curve')
        r = lw
        for x,y in (q[0],q[-1]): s.d.ellipse((x-r,y-r,x+r,y+r), fill=col)
    def arc(s, box, a, b, col=INK, lw=5):
        s.d.arc([v*2 for v in box], a, b, fill=col, width=lw*2)
    def done(s): return s.im.resize((s.w, s.h), Image.LANCZOS)

def eye(p, x, y, rx, ry, mood, side):
    p.el(x, y, rx, ry, (255,255,255))
    iris = {'angry':(215,40,40),'sad':(60,130,220)}.get(mood, (110,60,30))
    p.el(x, y+ry*.12, rx*.72, ry*.76, iris, None, 0)
    p.el(x, y+ry*.18, rx*.38, ry*.45, (25,10,25), None, 0)
    p.el(x-rx*.25, y-ry*.25, rx*.28, ry*.22, (255,255,255), None, 0)
    p.el(x+rx*.3, y+ry*.4, rx*.14, ry*.11, (255,255,255), None, 0)
    if mood == 'angry':
        p.line([(x+side*rx*1.15, y-ry*1.35),(x-side*rx*1.15, y-ry*.6)], INK, 8)
    if mood == 'sad':
        p.line([(x-side*rx, y-ry*1.35),(x+side*rx, y-ry*.95)], INK, 6)

@functools.lru_cache(None)
def ant(mood='happy', kind='ant', step=0):
    p = Pen(300, 340)
    body = (190,70,45) if kind != 'queen' else (215,80,120)
    hi = (235,125,85) if kind != 'queen' else (250,140,175)
    for i, (x, sx) in enumerate(((120,-1),(180,1),(135,-1),(165,1))):
        o = 10 if (i + step) % 2 else -6
        p.line([(x,240),(x+sx*38,278+o/2),(x+sx*46,318+o)], INK, 11)
    p.el(150, 272, 58, 46, body); p.el(132, 258, 18, 12, hi, None, 0)
    p.el(150, 220, 38, 34, body)
    for sx in (-1, 1):
        up = mood == 'angry' and sx == 1
        p.line([(150+sx*30,215),(150+sx*75,200 if up else 240),(150+sx*92,160 if up else 258)], INK, 11)
    for sx in (-1, 1):
        p.line([(150+sx*35,70),(150+sx*60,30),(150+sx*(92 if mood!='sad' else 105),34 if mood!='sad' else 75)], INK, 7)
        p.el(150+sx*(92 if mood!='sad' else 105), 34 if mood!='sad' else 75, 13, 13, hi)
    p.el(150, 130, 92, 82, body); p.el(108, 80, 24, 14, hi, None, 0)
    eye(p, 112, 135, 27, 34, mood, -1); eye(p, 188, 135, 27, 34, mood, 1)
    for sx in (-1, 1): p.el(150+sx*68, 175, 15, 8, (255,130,120), None, 0)
    if mood == 'happy': p.d.chord((272,336,328,396), 0, 180, fill=(110,20,40), outline=INK, width=7)
    elif mood == 'angry':
        p.poly([(124,194),(136,178),(164,178),(176,194),(150,202)], (255,255,255), INK, 4); p.line([(128,190),(172,190)], INK, 2)
    else: p.arc((135,183,165,205), 200, 340)
    if mood == 'sad':
        for sx in (-1,1): p.el(150+sx*52, 178, 8, 13, (140,210,255), (60,120,200), 2)
    if kind == 'soldier':
        p.d.chord((116,80,484,300), 180, 360, fill=(140,160,190), outline=INK, width=8)
        p.el(150, 48, 14, 14, (240,70,60))
        p.line([(258,310),(250,70)], (130,85,50), 10)
        p.poly([(249,20),(232,72),(266,70)], (215,230,245))
    if kind == 'queen':
        p.poly([(95,72),(88,10),(122,42),(150,2),(178,42),(212,10),(205,72)], (255,210,50))
        for x in (120,150,180): p.el(x, 58, 9, 9, (235,50,90), None, 0)
    if kind == 'chief':
        p.poly([(62,100),(150,66),(238,100),(232,116),(150,88),(68,116)], (235,45,55))
        p.poly([(232,105),(285,88),(262,115),(288,135),(236,118)], (235,45,55))
    return p.done()

@functools.lru_cache(None)
def man(mood='grin', leg=0):
    p = Pen(520, 900)
    skin, shirt, pants = (255,205,165), (70,90,185), (50,55,80)
    lift = 90 if leg else 0
    p.poly([(175,600),(255,600),(240,825),(170,825)], pants, INK, 6)
    p.poly([(265,600),(345,600),(362,825-lift),(290,825-lift)], pants, INK, 6)
    p.el(190, 850, 72, 36, (110,65,45), INK, 6); p.el(348, 850-lift, 72, 36, (110,65,45), INK, 6)
    for sx in (-1,1):
        p.line([(260+sx*100,400),(260+sx*170,500),(260+sx*150,610)], INK, 66)
        p.line([(260+sx*100,400),(260+sx*170,500),(260+sx*150,610)], shirt, 52)
        p.el(260+sx*148, 632, 36, 36, skin, INK, 6)
    p.poly([(160,365),(360,365),(350,620),(170,620)], shirt, INK, 6)
    p.poly([(225,365),(260,430),(295,365)], (245,245,250), INK, 5)
    p.line([(172,590),(348,590)], (40,30,40), 22); p.el(260,590,18,14,(255,205,60))
    p.el(92, 232, 26, 34, skin, INK, 6); p.el(428, 232, 26, 34, skin, INK, 6)
    p.el(260, 220, 165, 160, skin, INK, 6)
    p.poly([(92,215),(70,120),(125,135),(105,45),(185,80),(200,8),(265,62),(330,5),(345,78),(430,45),(405,130),(465,125),(428,220),(395,150),(330,135),(300,165),(265,130),(215,170),(190,128),(130,158)], (35,28,45), INK, 6)
    for x, s in ((195,-1),(325,1)):
        eye(p, x, 232, 34, 27, 'angry' if mood == 'grin' else 'none', s)
    p.line([(258,255),(248,288),(266,290)], (190,130,100), 5)
    if mood == 'grin':
        p.d.chord((390,540,650,700), 0, 180, fill=(255,255,255), outline=INK, width=10)
        for x in (230,260,290): p.line([(x,312),(x,338)], (150,130,140), 2)
    else:
        p.el(260, 325, 30, 36, (110,20,40), INK, 5)
    p.poly([(215,355),(260,368),(305,355),(260,385)], (70,50,60), None)
    return p.done()

@functools.lru_cache(None)
def hill(broken):
    p = Pen(520, 420)
    if not broken:
        p.poly([(20,400),(90,260),(170,110),(230,55),(290,55),(350,110),(430,260),(500,400)], (190,130,75), INK, 6)
        p.poly([(90,260),(170,110),(230,55),(215,150),(160,260),(120,330)], (215,160,95), None)
        p.d.chord((410,560,630,1040), 180, 360, fill=(80,45,35), outline=INK, width=12)
        for x, y in ((165,215),(355,215),(260,125)):
            p.el(x,y,35,35,(255,230,130),INK,6); p.line([(x-33,y),(x+33,y)],INK,4); p.line([(x,y-33),(x,y+33)],INK,4)
        p.line([(260,55),(260,10)]); p.poly([(262,10),(320,24),(262,40)], (240,70,70))
    else:
        p.poly([(20,400),(80,300),(130,330),(170,240),(230,310),(280,260),(320,345),(400,270),(440,340),(500,400)], (165,110,65), INK, 6)
        rnd = random.Random(8)
        for _ in range(22):
            x, y, r = rnd.randrange(40,480), rnd.randrange(320,395), rnd.randrange(12,32)
            p.poly([(x-r,y),(x-r*.3,y-r),(x+r*.8,y-r*.6),(x+r,y+r*.3),(x,y+r*.6)], rnd.choice(((190,130,75),(140,90,55))), INK, 4)
        p.line([(90,390),(190,300)], (130,85,50), 8); p.poly([(190,300),(245,296),(208,336)], (240,70,70))
    return p.done()

def put(im, sp, cx, bottom, s=1.0, ang=0, flip=False, alpha=1.0):
    if s <= .01 or alpha <= 0: return
    if flip: sp = sp.transpose(Image.FLIP_LEFT_RIGHT)
    if s != 1: sp = sp.resize((max(1,int(sp.width*s)), max(1,int(sp.height*s))), Image.BILINEAR)
    h = sp.height
    if ang: sp = sp.rotate(ang, Image.BICUBIC, expand=True)
    if alpha < 1: sp = sp.copy(); sp.putalpha(sp.getchannel('A').point(lambda a: int(a*alpha)))
    im.alpha_composite(sp, (int(cx-sp.width/2), int(bottom-h/2-sp.height/2))) if True else None

def shadow(im, x, y, rx):
    if rx < 4: return
    s = Image.new('RGBA', (int(rx*2), int(rx*.5)))
    ImageDraw.Draw(s).ellipse((0,0,s.width-1,s.height-1), fill=(20,30,20,90))
    im.alpha_composite(s, (int(x-rx), int(y-s.height/2)))

def text(d, x, y, t, size, fill=(255,255,255), sw=None):
    d.text((x,y), t, font=font(size), fill=fill, anchor='mm', stroke_width=sw or max(3,size//9), stroke_fill=INK)

def fit(t, size, maxw=670):
    while font(size).getlength(t) > maxw: size -= 2
    return size

def rays(im, cx, cy, col, t, n=18):
    o = Image.new('RGBA', (W,H)); d = ImageDraw.Draw(o)
    for i in range(n):
        a = i*6.283/n + t*.5
        d.polygon([(cx,cy),(cx+1500*math.cos(a),cy+1500*math.sin(a)),(cx+1500*math.cos(a+.16),cy+1500*math.sin(a+.16))], fill=col)
    im.alpha_composite(o)

def speed(d, t, cx=W/2, cy=560):
    rnd = random.Random(int(t*15))
    for _ in range(42):
        a = rnd.random()*6.283; r = rnd.randrange(430,600); w = rnd.uniform(.004,.015)
        d.polygon([(cx+r*math.cos(a),cy+r*math.sin(a)),(cx+1200*math.cos(a-w),cy+1200*math.sin(a-w)),(cx+1200*math.cos(a+w),cy+1200*math.sin(a+w))], fill=(255,255,255))

def dust(im, x, y, k, n=22):
    if not 0 < k < 1: return
    o = Image.new('RGBA', (W,H)); d = ImageDraw.Draw(o); rnd = random.Random(5)
    for _ in range(n):
        a = math.pi + rnd.random()*math.pi; v = rnd.uniform(80,420); r = rnd.uniform(25,75)*(.4+k)
        px, py = x+math.cos(a)*v*k*1.2, y+math.sin(a)*v*k*.7
        d.ellipse((px-r,py-r,px+r,py+r), fill=(205,170,130,int(230*(1-k))))
    im.alpha_composite(o)

def heart(d, x, y, s, col=(245,50,90)):
    pts = []
    for i in range(40):
        a = i/40*6.283
        pts.append((x+s*16*math.sin(a)**3, y-s*(13*math.cos(a)-5*math.cos(2*a)-2*math.cos(3*a)-math.cos(4*a))))
    d.polygon(pts, fill=col, outline=INK, width=6)

def badge(d, x, y, k, kind):
    if k <= 0: return
    s = pop(k)
    if kind == 'like':
        heart(d, x, y, 7.5*s)
    elif kind == 'com':
        d.rounded_rectangle((x-135*s,y-100*s,x+135*s,y+70*s), int(55*s), fill=(255,255,255), outline=INK, width=8)
        d.polygon([(x-70*s,y+60*s),(x-90*s,y+130*s),(x-5*s,y+66*s)], fill=(255,255,255), outline=INK)
        for i in (-65,0,65): d.ellipse((x+(i-20)*s,y-35*s,x+(i+20)*s,y+5*s), fill=(60,140,240))
    else:
        d.rounded_rectangle((x-210*s,y-70*s,x+210*s,y+70*s), int(35*s), fill=(232,33,39), outline=INK, width=8)
        if s > .5: text(d, x, y, 'OBUNA', int(70*s))

def people(im, t, lt):
    pass

def scene(i, lt):
    """lt = seconds since scene start"""
    T = SC[i][0] + lt; dur = SC[i][1]
    bob = lambda ph=0, a=8: math.sin(T*5+ph)*a
    if i == 0:
        im = bg('night').copy(); rays(im, W//2, 560, (255,120,60,45), T)
        put(im, ant('angry','chief'), W/2, 930+bob(0,6), 1.7*pop(lt/.5))
        d = ImageDraw.Draw(im)
        text(d, W/2, 260, 'CHUMOLILAR', int(20+74*pop(lt/.4)), (255,215,60))
        text(d, W/2, 370, 'QASOSI', int(20+110*pop((lt-.25)/.4)), (255,80,70))
        text(d, W/2, 1100, '1-QISM', 56)
    elif i == 1:
        im = bg('day').copy()
        put(im, hill(False), W/2, 940, 1.1)
        for k, (x, y, s) in enumerate(((150,1040,.55),(360,1100,.62),(575,1030,.5))):
            xx = x + math.sin(T*1.3+k*2)*60
            shadow(im, xx, y-8, 80*s); put(im, ant('happy','ant',int(T*6+k)%2), xx, y-abs(bob(k,14)), s, flip=math.cos(T*1.3+k*2)<0)
        d = ImageDraw.Draw(im)
        for k in range(3):
            x = 140+k*220+math.sin(T*2+k)*40; y = 430+k*40+math.cos(T*3+k)*30; f = abs(math.sin(T*14+k))*22+6
            d.ellipse((x-f,y-16,x,y+10), fill=(255,150,200), outline=INK, width=3); d.ellipse((x,y-16,x+f,y+10), fill=(255,190,90), outline=INK, width=3)
    elif i == 2:
        hit = 3.7
        im = bg('storm').copy()
        broken = lt >= hit
        if not broken: put(im, hill(False), 470, 960, .95)
        else: put(im, hill(True), 470, 960, .95)
        x = -200 + 450*ease(lt/3.3)
        step = 1 if (lt < hit-.35 and int(lt*3.5)%2) or (hit-.35 <= lt < hit) else 0
        shadow(im, x, 1010, 170)
        put(im, man('grin', step), x, 1020-(abs(math.sin(lt*11))*14 if lt < 3.3 else 0), .9)
        if not broken:
            for k, xx in enumerate((520,640)):
                put(im, ant('sad'), xx, 1110-abs(bob(k,18)), .42)
        else:
            f = lt-hit
            for k, (vx, vy, a) in enumerate(((150,-900,1),(60,-1150,-1),(230,-700,1))):
                put(im, ant('sad'), 420+vx*f, 950+vy*f+700*f*f, .45, a*f*420)
            dust(im, 470, 940, f/1.6)
            d = ImageDraw.Draw(im)
            if f < 1.4: text(d, W/2, 190, 'GUMBUR!', int(40+80*pop(f/.25)), (255,230,60))
        if lt > hit+1.0:
            im.alpha_composite(Image.new('RGBA',(W,H),(20,0,20,int(90*ease((lt-hit-1.0)/.4)))))
    elif i == 3:
        im = bg('storm').copy()
        if lt < 2.2: put(im, hill(True), W/2, 980, 1.1)
        rays(im, W//2, 640, (255,70,30,55 if lt > 1.8 else 20), T)
        s = 1.15 + .9*ease((lt-1.6)/.35)
        shadow(im, W/2, 1070, 150*s)
        put(im, ant('angry','chief'), W/2, 1080+(s-1.15)*90+bob(0,5), s)
        if lt > 2.4:
            for k, x in enumerate((90,630,200,520)):
                put(im, ant('angry','soldier'), x, 1190-abs(bob(k*1.7,16)), .5*pop((lt-2.4-k*.2)/.35))
        d = ImageDraw.Draw(im)
        if 1.8 < lt < 3.2: speed(d, T, W/2, 700); text(d, W/2, 260, 'YETAR!', int(60+90*pop((lt-1.8)/.25)), (255,70,60))
        if lt >= 3.7: text(d, W/2, 260, 'JANG!', int(60+100*pop((lt-3.7)/.3)), (255,215,50))
    elif i == 4:
        im = bg('eve').copy()
        z = ease(lt/dur)
        put(im, man('grin'), 560, 830, .42+.1*z)
        for k, (x, y, s) in enumerate(((150,1060,.7),(360,1130,.85),(570,1070,.68))):
            shadow(im, x, y-8, 100*s); put(im, ant('sad'), x, y+bob(k,4), s*(1+.12*z))
        d = ImageDraw.Draw(im)
        if lt > 2.2: text(d, W/2, 300, 'YORDAM BERING!', int(20+48*pop((lt-2.2)/.35)), (255,225,70))
    elif i == 5:
        im = bg('day').copy(); rays(im, W//2, 420, (255,255,255,60), T)
        d = ImageDraw.Draw(im); badge(d, W/2, 390, lt/.4, 'like'); text(d, W/2, 390, '1 LAYK', int(1+66*pop(lt/.4)))
        k = (lt-1.2)/.45
        shadow(im, W/2, 1090, 170*pop(k))
        put(im, ant('angry','soldier'), W/2, 1100-abs(bob(0,20)), 1.55*pop(k))
        dust(im, W/2, 1080, (lt-1.2)/.9, 14)
        d = ImageDraw.Draw(im)
        if lt > 2.0: text(d, W/2, 640, '= 1 JANGCHI', int(20+50*pop((lt-2)/.3)), (255,215,50))
    elif i == 6:
        im = bg('eve').copy(); rays(im, W//2, 400, (255,230,150,50), T)
        d = ImageDraw.Draw(im); badge(d, W/2, 380, lt/.4, 'com');
        text(d, W/2, 520, '5 KOMMENT', int(1+68*pop(lt/.4)), (255,215,50))
        rise = 1-pop((lt-1.0)/.5)
        o = rise*600; fire = ease((lt-2.7)/.18)
        a = math.radians(200 + 75*fire)
        px, py = 360, 940+o; ex, ey = px+260*math.cos(a), py+260*math.sin(a)
        for dx in (-140,140): d.line((px,py,px+dx,1110+o), fill=INK, width=44); d.line((px,py,px+dx,1110+o), fill=(160,105,60), width=30)
        d.line((px,py,ex,ey), fill=INK, width=40); d.line((px,py,ex,ey), fill=(190,130,75), width=26)
        d.rounded_rectangle((150,1085+o,570,1135+o), 20, fill=(130,85,50), outline=INK, width=8)
        for x in (185,535): d.ellipse((x-55,1080+o,x+55,1190+o), fill=(100,70,50), outline=INK, width=10); d.ellipse((x-14,1121+o,x+14,1149+o), fill=INK)
        d.ellipse((ex-60,ey-20,ex+60,ey+50), fill=(150,100,60), outline=INK, width=8)
        f = max(0, lt-2.88)
        put(im, ant('angry','soldier'), ex+650*f, ey+40-750*f+200*f*f, .55, -f*500)
        put(im, ant('happy'), 90, 1210-abs(bob(1,22)), .55*pop((lt-1.4)/.3))
    elif i == 7:
        im = bg('night').copy()
        g = ease((lt-1.2)/1.0)
        rays(im, W//2, 780, (255,215,90,int(75*g)), T)
        d = ImageDraw.Draw(im); badge(d, W/2, 290, lt/.4, 'sub'); text(d, W/2, 420, '1 OBUNA', int(1+66*pop(lt/.4)), (255,215,50))
        put(im, ant('happy' if lt < 1.6 else 'angry','queen'), W/2, 1120+500*(1-g)+bob(0,6), 1.75)
        d = ImageDraw.Draw(im); rnd = random.Random(2)
        for k in range(30):
            x = rnd.randrange(60,660); y = 1150-((T*rnd.randrange(60,200)+rnd.randrange(700))%700); r = rnd.randrange(5,13)*g
            d.polygon([(x,y-r*2),(x+r*.5,y),(x,y+r*2),(x-r*.5,y)], fill=(255,240,150))
        if lt > 3.0: text(d, W/2, 530, "QIROLICHA UYG'ONDI!", int(20+34*pop((lt-3)/.3)))
    elif i == 8:
        im = bg('eve').copy()
        put(im, man('grin' if lt < 1.5 else 'oh'), W/2+(math.sin(T*40)*5 if lt > 1.5 else 0), 900, .72)
        rnd = random.Random(4)
        for k in range(34):
            row = k//12; x = 40+(k%12)*62+row*22; y = 990+row*105
            put(im, ant('angry','soldier', int(T*8+k)%2), x+rnd.randrange(-10,10), y+500*(1-ease((lt-k*.04)/.6))-abs(bob(k,12)), .36+row*.05)
        d = ImageDraw.Draw(im)
        if lt > 2.4: speed(d, T)
    else:
        im = bg('night').copy(); rays(im, W//2, 640, (255,80,80,45), T)
        d = ImageDraw.Draw(im)
        text(d, W/2, 170, '2-QISMDA', int(20+70*pop(lt/.35)), (255,215,50))
        text(d, W/2, 280, 'KATTA JANG!', int(20+72*pop((lt-.2)/.35)), (255,80,70))
        for k, (y, kind, label) in enumerate(((440,'like','1 LAYK = 1 JANGCHI'),(590,'com','5 KOMMENT = KATAPULTA'),(740,'sub','1 OBUNA = QIROLICHA'))):
            e = pop((lt-.7-k*.6)/.4)
            if e <= 0: continue
            x = W/2 + (1-e)*700; col = ((225,50,100),(45,120,230),(220,40,45))[k]
            pulse = 1+.03*math.sin(T*6-k)
            d.rounded_rectangle((x-320*pulse,y-58*pulse,x+320*pulse,y+58*pulse), 45, fill=col, outline=(255,255,255), width=6)
            text(d, x, y, label, fit(label, 46, 590))
        for k, (x, kind) in enumerate(((130,'soldier'),(360,'queen'),(590,'chief'))):
            put(im, ant('angry', kind), x, 1140-abs(bob(k*2,22)), .82 if k == 1 else .68)
        d = ImageDraw.Draw(im)
        if lt > 2.8: text(d, W/2, 1210, "Siz kim tomondasiz? Yozing!", int(20+18*pop((lt-2.8)/.3)))
    return im

def frame(i, lt):
    im = scene(i, lt)
    T = SC[i][0] + lt
    shake = 0
    if i == 2 and 3.7 <= lt < 4.5: shake = 30*(1-(lt-3.7)/.8)
    if i == 3 and 1.8 <= lt < 2.4: shake = 16
    if shake:
        big = im.resize((int(W*1.08), int(H*1.08)), Image.BILINEAR)
        dx = 29 + int(math.sin(T*90)*shake); dy = 51 + int(math.cos(T*77)*shake)
        im = big.crop((dx,dy,dx+W,dy+H))
    d = ImageDraw.Draw(im)
    a0 = SC[i][2]
    if a0 is not None:
        at = a0 + lt
        said = [k for k, (_, s) in enumerate(CAP[i]) if s <= at]
        if said:
            cur = said[-1]; start = cur//3*3
            grp = CAP[i][start:start+3]
            t = ' '.join(w for w, _ in grp); size = fit(t, 52)
            x = W/2 - font(size).getlength(t)/2
            for k, (w, _) in enumerate(grp):
                d.text((x, 1215), w, font=font(size), anchor='lm', fill=(255,225,50) if start+k == cur else (255,255,255), stroke_width=7, stroke_fill=INK)
                x += font(size).getlength(w+' ')
    if i in (2,3,5,9) and lt < .15:
        im.alpha_composite(Image.new('RGBA',(W,H),(255,255,255,int(230*(1-lt/.15)))))
    return im.convert('RGB')

def render(i):
    n = round(SC[i][1]*FPS)
    p = subprocess.Popen(['ffmpeg','-y','-v','error','-f','rawvideo','-pix_fmt','rgb24','-s',f'{W}x{H}','-r',str(FPS),'-i','-',
        '-c:v','libx264','-preset','veryfast','-crf','21','-pix_fmt','yuv420p',f's{i}.tmp.mp4'], stdin=subprocess.PIPE)
    for f in range(n): p.stdin.write(frame(i, f/FPS).tobytes())
    p.stdin.close()
    assert p.wait() == 0
    os.replace(f's{i}.tmp.mp4', f's{i}.mp4')

if __name__ == '__main__':
    if sys.argv[1] == 'test':
        sheet = Image.new('RGB', (360*5, 640*2))
        for k, (i, lt) in enumerate(((0,1.5),(1,2),(2,3.2),(3,2.4),(4,3),(5,2.8),(6,3),(7,3.5),(8,3),(9,4.5))):
            sheet.paste(frame(i, lt).resize((360,640)), ((k%5)*360, (k//5)*640))
        sheet.save('test.jpg', quality=88)
    else:
        from multiprocessing import Pool
        with Pool(2) as pool: pool.map(render, range(len(SC)))
