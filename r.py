import json, sys, os, math, random
exec(open('baza.py').read())
from matn import S
FPS = 24
T = json.load(open('vaqt.json')); TS, SEK, AMP = T['satr'], T['sek'], T['amp']
random.seed(11)

def nur(rgb, k): return mat(rgb, .4, emit=k)
def nusxa(o, pos, rot=(0, 0, 0), s=1.0):   # bitta mesh, ko'p nusxa (tez chiziladi)
    n = o.copy(); col.objects.link(n); n.location = pos; n.rotation_euler = rot; n.scale = (s,)*3; n.parent = o.parent
    return n
def chiz(a, b, r, m, parent=None, r2=None, n=12):   # ikki nuqta orasida tayoqcha
    a, b = Vector(a), Vector(b); d = b - a
    o = konus(r, r if r2 is None else r2, d.length, m, (a+b)/2, parent, n=n)
    o.rotation_euler = d.to_track_quat('Z', 'Y').to_euler()
    for p in o.data.polygons: p.use_smooth = len(p.vertices) == 4
    return o

# ================= HOVLI =================
def hovli():
    cube((160, 160, 1), mat((95, 140, 55), .95, bump=1, scale=2), (0, 40, -.5), None, 0)
    # maysa
    maysa = [konus(.05, 0, .55, mat(c, .8), (0, -200, 0), n=4) for c in ((105, 160, 55), (140, 175, 60), (75, 125, 50))]
    for _ in range(3200):
        x, y = random.uniform(-17, 17), random.uniform(-24, 9)
        if abs(x - math.sin(y*.25)*1.2) < 1.5 or 6.3 < x < 11: continue
        nusxa(random.choice(maysa), (x, y, .2), (random.uniform(-.35, .35), random.uniform(-.35, .35), 0), random.uniform(.6, 1.5))
    # gullar
    poya = konus(.03, .03, .7, mat((80, 130, 50), .8), (0, -200, 0), n=5)
    gul = [shar((.13, .13, .11), mat(c, .5, emit=.25), (0, -200, 0), sub=2) for c in ((240, 70, 90), (255, 190, 40), (190, 100, 230), (255, 245, 240), (255, 130, 180))]
    for _ in range(420):
        x = random.choice((-1, 1))*random.uniform(1.8, 8 if random.random() < .5 else 4); y = random.uniform(-20, .5)
        if 6.3 < x < 11: continue
        h = random.uniform(.4, 1.1); k = random.choice(gul)
        nusxa(poya, (x, y, h/2), s=h/.7); 
        for j in range(3): nusxa(k, (x+random.uniform(-.12, .12), y+random.uniform(-.12, .12), h + j*.09), s=random.uniform(.6, 1.1))
    # tosh yo'lak
    toshlar = [shar((.6, .45, .12), mat(c, .8, bump=.7, scale=4), (0, -200, 0), g=.25, sub=3) for c in ((175, 160, 140), (150, 135, 120), (190, 175, 150))]
    for i in range(62):
        y = -26 + i*.48
        for dx in (-.55, .55):
            nusxa(random.choice(toshlar), (math.sin(y*.25)*1.2 + dx + random.uniform(-.2, .2), y + random.uniform(-.15, .15), .02), (0, 0, random.uniform(0, 3)), random.uniform(.75, 1.05))
    # uy: tosh devor, yog'och sinch, cherepitsa tom
    cube((9, 6, 5), mat((214, 190, 155), .95, bump=1, scale=5), (0, 6, 2.5), None, .1)
    g = [shar((.42, .2, .28), mat(c, .85, bump=.8, scale=5), (0, -200, 0), g=.2, sub=3) for c in ((165, 148, 128), (192, 176, 150), (138, 122, 108))]
    for j in range(5):
        for i in range(13):
            x = -4.3 + i*.72 + (j % 2)*.3
            if abs(x) < 1.15 or abs(abs(x)-2.8) < .9 and j > 2: continue
            nusxa(random.choice(g), (x, 2.98, .25 + j*.45), (0, random.uniform(-.2, .2), 0), random.uniform(.85, 1.05))
    yg = mat((105, 68, 42), .65, bump=.5, scale=9)
    for x in (-4.5, -1.3, 1.3, 4.5): cube((.28, .3, 5), yg, (x, 2.95, 2.5), None, .06)
    for z in (2.45, 4.85): cube((9.3, .34, .28), yg, (0, 2.92, z), None, .06)
    # pediment
    for i in range(14):
        cube((9 - i*.64, .4, .2), mat((214, 190, 155), .95, bump=1, scale=5), (0, 3.2, 5.05 + i*.2), None, .02)
    chp = [cube((.62, .72, .12), mat(c, .7, bump=.5, scale=8), (0, -200, 0), None, .05) for c in ((175, 82, 55), (200, 105, 65), (150, 68, 50), (188, 118, 72))]
    for yon in (-1, 1):
        for r_ in range(11):
            u = r_/10.5; x = yon*(5.3 - u*5.3); z = 4.85 + u*3.2
            for k in range(13):
                nusxa(random.choice(chp), (x, 2.5 + k*.58 + (r_ % 2)*.2, z + random.uniform(-.02, .02)), (0, yon*.55, random.uniform(-.04, .04)))
    cube((.4, 7.8, .3), yg, (0, 6, 8.15), None, .1)
    for yon in (-1, 1): chiz((yon*5.4, 2.4, 4.75), (0, 2.4, 8.05), .16, yg)
    # eshik va derazalar
    cube((1.9, .25, 3.3), yg, (0, 2.85, 1.65), None, .1)
    cube((1.5, .3, 2.95), mat((70, 110, 95), .55, bump=.4, scale=12), (0, 2.8, 1.5), None, .08)
    for x in (-.5, 0, .5): cube((.05, .32, 2.9), yg, (x, 2.79, 1.5), None, .01)
    shar((.09,)*3, TILLA, (.45, 2.6, 1.45), sub=2)
    for x in (-2.8, 2.8):
        cube((1.6, .2, 1.7), nur((255, 185, 85), 4.5), (x, 2.9, 3.45), None, .02)
        for dx in (-.82, 0, .82): cube((.11, .3, 1.8), yg, (x+dx, 2.85, 3.45), None, .03)
        for dz in (-.88, 0, .88): cube((1.75, .3, .11), yg, (x, 2.85, 3.45+dz), None, .03)
        for dx in (-1.25, 1.25): cube((.6, .16, 1.75), mat((70, 110, 95), .6, bump=.4, scale=12), (x+dx, 2.8, 3.45), None, .05)
        cube((1.9, .45, .35), yg, (x, 2.6, 2.4), None, .08)
        for j in range(14): nusxa(random.choice(gul), (x - .8 + j*.125, 2.55 + random.uniform(-.1, .1), 2.68 + random.uniform(-.05, .15)), s=1.3)
    # mo'ri
    for j in range(8): cube((1.0, 1.0, .34), mat((150, 110, 90), .9, bump=1, scale=6), (2.6, 6, 6.2 + j*.36), None, .07)
    # panjara
    qoziq = cube((.18, .12, 1.15), mat((245, 238, 220), .6), (0, -200, 0), None, .05)
    for x in [i*.42 for i in range(-20, 21)]:
        if abs(x) > 1.7: nusxa(qoziq, (x, -1.2, .57))
    for sx in (-1, 1):
        for z in (.4, .85): cube((6.7, .08, .12), mat((235, 228, 210), .6), (sx*5.1, -1.14, z), None, .02)
    # fonar
    chiz((-2.1, -1.5, 0), (-2.1, -1.5, 3), .09, mat((40, 40, 45), .4, 1.0))
    shar((.27, .27, .34), nur((255, 180, 70), 14), (-2.1, -1.5, 3.25)); konus(.45, .1, .25, mat((40, 40, 45), .4, 1.0), (-2.1, -1.5, 3.65))
    # archalar va daraxtlar
    ar = [konus(1, 0, 1.3, mat(c, .9, bump=1, scale=7), (0, -200, 0), n=14) for c in ((35, 85, 55), (55, 105, 60), (28, 70, 52))]
    def archa(x, y, s):
        m = random.choice(ar); chiz((x, y, 0), (x, y, 2*s), .25*s, yg)
        for i in range(6): nusxa(m, (x, y, (1.6 + i*.75)*s), (0, 0, i*.7), (2.0 - i*.27)*s)
    for _ in range(85):
        x = random.choice((-1, 1))*random.uniform(8, 34); y = random.uniform(8, 48)
        archa(x + (4 if x > 0 else 0), y, random.uniform(.9, 2.0))
    for x in (-5, -2, 3, 6): archa(x, 17 + random.uniform(-2, 3), random.uniform(1.3, 1.8))
    barg = [shar((.3, .2, .06), mat(c, .7), (0, -200, 0), sub=1) for c in ((95, 150, 55), (140, 170, 55), (70, 120, 45), (205, 160, 50))]
    for x, y, z, r in ((-8, 3, 5.4, 2.5), (-9.5, 2, 4.2, 1.6), (-6.8, 4, 4.4, 1.5), (-10, -9, 5, 2.2)):
        chiz((x, y, 0), (x, y, z), .35, yg, r2=.18)
        for _ in range(520):
            v = Vector((random.gauss(0, 1), random.gauss(0, 1), random.gauss(0, 1))).normalized()*r*random.uniform(.55, 1)
            nusxa(random.choice(barg), (x+v.x, y+v.y, z+v.z*.8), (random.uniform(-1, 1), random.uniform(-1, 1), random.uniform(0, 6)), random.uniform(.7, 1.3))
    # tog'lar, ariq va sharshara
    for x, y, h, c in ((-28, 70, 24, (95, 105, 140)), (-2, 85, 34, (120, 125, 165)), (30, 72, 27, (100, 105, 145))):
        konus(h*.85, 0, h, mat(c, .95, bump=1, scale=.3), (x, y, h/2-1), n=11); konus(h*.19, 0, h*.22, mat((240, 235, 240), .7), (x, y, h*.89-1), n=11)
    suv = mat((60, 130, 150), .04, .3, bump=.35, scale=1.6)
    cube((4.2, 40, .06), suv, (8.6, -10, .06), None, 0)
    for _ in range(90):
        x = random.choice((6.4, 10.8)) + random.uniform(-.3, .3)
        nusxa(random.choice(toshlar), (x, random.uniform(-26, 10), .1), (0, 0, random.uniform(0, 3)), random.uniform(.6, 1.6))
    for i in range(16):
        shar((random.uniform(1.6, 2.6),)*3, mat((115, 105, 98), .95, bump=1, scale=1.5), (8.6 + random.choice((-1, 1))*random.uniform(2.3, 3.5), 12 + random.uniform(-1, 1), random.uniform(0, 7)), g=.35, sub=3)
    cube((4, 1, 9), mat((105, 95, 90), .95, bump=1, scale=1.5), (8.6, 13, 4.5), None, .3)
    cube((2.6, .2, 8.6), mat((150, 195, 215), .15, emit=.35), (8.6, 12.2, 4.3), None, .05)
    kop = [shar((.09, .09, .55), nur((240, 250, 255), 1.3), (8.6, 12, 0), sub=1) for _ in range(46)]
    kopik = [shar((random.uniform(.3, .6),)*3, mat((235, 245, 250), .9), (8.6 + random.uniform(-1.5, 1.5), 11.6 + random.uniform(-.6, .3), .15), sub=2) for _ in range(16)]
    tutun = [shar((1, 1, .9), mat((205, 195, 195), 1, trans=.6), (2.6, 6, 9), g=.25, sub=3) for _ in range(6)]
    pash = [shar((.05,)*3, nur((255, 225, 110), 25), (0, 0, 0), sub=1) for _ in range(45)]
    ph = [(random.uniform(-8, 8), random.uniform(-18, 2), random.uniform(.6, 4), random.uniform(0, 6)) for _ in pash]
    def harakat(t):
        for i, o in enumerate(kop): o.location = (7.5 + (i*.37) % 2.2, 12.0, 8.5 - ((t*6 + i*.71) % 8.4))
        for i, o in enumerate(kopik): o.scale = (.8 + .35*math.sin(t*7 + i),)*3
        for i, o in enumerate(tutun):
            u = (t*.18 + i/6) % 1; o.location = (2.6 + 1.6*u + .2*math.sin(t+i), 6, 9.1 + 4*u); o.scale = (.3 + .8*u,)*3
        for o, (x, y, z, f) in zip(pash, ph): o.location = (x + .5*math.sin(t*.9+f), y + .4*math.cos(t*.7+f), z + .3*math.sin(t*1.3+f*2))
    return harakat

# ================= XONA =================
X = 200.0   # xona hovlidan uzoqda
def xona():
    r = empty((X, 0, 0))
    taxta = [cube((1.1, 24, .2), mat(c, .5, bump=.35, scale=6), (0, -200, 0), r, .03) for c in ((140, 92, 55), (158, 108, 66), (122, 80, 50))]
    for i in range(-10, 11): nusxa(taxta[i % 3], (i*1.12, -4, -.1))
    dv = mat((70, 105, 112), .95, bump=.6, scale=8)
    cube((24, .4, 14), dv, (0, 6, 7), r, 0)
    for sx in (-10, 10): cube((.4, 24, 14), dv, (sx, -6, 7), r, 0)
    yg = mat((100, 64, 40), .55, bump=.4, scale=10)
    cube((24, .5, .35), yg, (0, 5.75, 2.3), r, .05)
    # devordagi naqsh
    naq = [shar((.1, .04, .1), mat((215, 175, 110), .6), (0, -200, 0), r, sub=1)]
    for i in range(-11, 12):
        for j in range(6): nusxa(naq[0], (i*.9 + (j % 2)*.45, 5.77, 3.2 + j*1.1))
    # gilam
    cube((13, 9, .08), mat((125, 30, 35), 1, bump=1, scale=40), (0, -1, .04), r, .02)
    for k, c in ((6.1, (230, 205, 160)), (5.6, (40, 45, 80))):
        for sx in (-k, k): cube((.18, 2*(k-2), .02), mat(c, 1), (sx, -1, .09), r, 0)
        for sy in (-(k-2), k-2): cube((2*k, .18, .02), mat(c, 1), (0, -1+sy, .09), r, 0)
    romb = [cube((.42, .42, .02), mat(c, 1), (0, -200, 0), r, 0) for c in ((230, 205, 160), (30, 80, 90), (220, 130, 50))]
    for i in range(-5, 6):
        for j in range(-3, 4): nusxa(romb[(i + j) % 3], (i*.95, -1 + j*.9, .1), (0, 0, math.pi/4), 1.0 if (i+j) % 2 else .6)
    # deraza: oy va yulduzlar
    cube((3.6, .1, 4), mat((12, 20, 55), .3, emit=1.2), (-4.6, 5.75, 6), r, 0)
    shar((.55, .1, .55), nur((235, 240, 255), 5), (-5.3, 5.65, 7.1), r)
    for _ in range(25): shar((.03,)*3, nur((255, 255, 255), 8), (-4.6 + random.uniform(-1.6, 1.6), 5.67, 6 + random.uniform(-1.8, 1.8)), r, sub=1)
    for dx in (-1.85, 0, 1.85): cube((.18, .25, 4.2), yg, (-4.6+dx, 5.65, 6), r, .03)
    for dz in (-2.05, 0, 2.05): cube((3.9, .25, .18), yg, (-4.6, 5.65, 6+dz), r, .03)
    for sx in (-6.9, -2.3):
        for i in range(4): chiz((sx + i*.22, 5.5, 8.4), (sx + i*.22, 5.5, 2.6), .17, mat((150, 45, 55), .9), r)
    # tokcha va ko'zalar
    cube((4, .8, .2), yg, (4.8, 5.5, 5), r, .04)
    for i, c in enumerate(((35, 100, 150), (200, 150, 80), (40, 120, 100))):
        shar((.45, .45, .55), mat(c, .2, coat=1), (3.6 + i*1.2, 5.4, 5.65), r); konus(.15, .25, .4, mat(c, .2, coat=1), (3.6 + i*1.2, 5.4, 6.25), r)
    # ko'rpachalar
    for sx in (-5, 5): cube((2.2, 5, .45), mat((170, 50, 90), .9, bump=.7, scale=20), (sx, -.5, .3), r, .2)
    cube((6, 1.4, .45), mat((40, 100, 130), .9, bump=.7, scale=20), (0, 2.9, .3), r, .2)
    # xontaxta, choynak, 5 piyola
    konus(1.9, 1.9, .2, yg, (0, -.6, 1.15), r, n=48)
    for a in range(4): chiz((1.3*math.cos(a*1.57+.78), -.6 + 1.3*math.sin(a*1.57+.78), 0), (1.3*math.cos(a*1.57+.78), -.6 + 1.3*math.sin(a*1.57+.78), 1.1), .14, yg, r)
    konus(1.75, 1.75, .04, mat((235, 225, 200), .9), (0, -.6, 1.27), r, n=48)
    ck = mat((240, 240, 245), .12, coat=1); kk = mat((30, 70, 160), .15, coat=1)
    shar((.42, .42, .36), ck, (0, -.2, 1.65), r); chiz((.3, -.2, 1.62), (.82, -.2, 1.95), .09, ck, r, r2=.05); shar((.1,)*3, kk, (0, -.2, 2.05), r, sub=2)
    piy = []
    for i, (x, y) in enumerate(((-1.25, -.5), (-.65, -1.5), (.65, -1.5), (1.25, -.5), (0, -1.85))):
        konus(.16, .3, .3, ck, (x, y, 1.44), r); konus(.295, .31, .06, kk, (x, y, 1.57), r); konus(.27, .27, .02, mat((170, 90, 35), .1), (x, y, 1.6), r)
        piy.append((x, y))
    for dx, dy, c in ((-.5, .3, (230, 160, 50)), (-.75, .15, (240, 180, 60)), (.6, .35, (200, 50, 50)), (.85, .15, (210, 70, 55))): shar((.2,)*3, mat(c, .35), (dx, -.6+dy, 1.47), r, sub=3)
    bug = [shar((.05, .05, .13), mat((255, 255, 255), 1, emit=.5, trans=.7), (0, 0, 0), r, sub=2) for _ in range(9)]
    lamp = shar((.75, .75, .55), nur((255, 175, 80), 7), (0, .3, 9.2), r); chiz((0, .3, 9.7), (0, .3, 14), .05, QORA_, r)
    # beshinchi soya
    soya = empty((3.0, 5.7, 0), r)
    qm = mat((3, 3, 6), 1)
    shar((.95, .06, .95), qm, (0, 0, 5.9), soya); shar((1.15, .05, 2.3), qm, (0, 0, 3.1), soya)
    for sx in (-1, 1): chiz((sx*.8, 0, 4.3), (sx*2.1, -.02, 2.9), .2, qm, soya, r2=.07)
    for sx in (-.32, .32): shar((.16, .05, .09), nur((255, 30, 20), 22), (sx, -.1, 6.0), soya, sub=2)
    def harakat(t, sm):
        for n_, o in enumerate(bug):
            u = (t*.45 + n_/9) % 1; o.location = (piy[4][0] + .12*math.sin(t*3+n_*2), piy[4][1], 1.7 + 1.0*u); o.scale = (1.2 - u,)*3
    return harakat, soya, lamp

# ================= ODAMLAR =================
QORA_ = mat((22, 15, 18), .35); OQ_ = mat((250, 248, 245), .3)
TILLA = mat((255, 196, 60), .2, 1.0)
def odam2(teri=(240, 184, 140), koylak=(200, 40, 50), shim=(40, 55, 100), boy=1.0, soch=(45, 28, 20), tur='b', koz=(105, 60, 30)):
    r = empty(); r.scale = (boy,)*3
    tm, km, sm = mat(teri, .55, coat=.15), mat(koylak, .75, bump=.3, scale=35), mat(shim, .75, bump=.3, scale=35)
    oltin = mat((240, 190, 60), .35, .8)
    oq = []
    for sx in (-.33, .33):
        h = empty((sx, 0, 1.55), r); oq.append(h)
        chiz((0, 0, .1), (0, 0, -1.3), .28, sm, h, r2=.27); shar((.33, .5, .22), mat((45, 30, 28), .25, coat=.8), (0, -.14, -1.38), h)
    if tur in ('o', 'q'):
        konus(1.05, .55, 2.0, km, (0, 0, 1.75), r, n=40); konus(1.07, 1.05, .14, oltin, (0, 0, .8), r, n=40)
    chiz((0, 0, 1.5), (0, 0, 3.0), .62, km, r, r2=.55); shar((.62, .55, .4), km, (0, 0, 2.95), r); shar((.62, .55, .3), km, (0, 0, 1.55), r)
    konus(.66, .66, .14, oltin, (0, 0, 1.8), r, n=40)
    if tur in ('b', 'x', 'd'):   # nimcha
        for sx in (-.3, .3): cube((.26, .12, 1.25), mat((35, 30, 70) if tur == 'd' else (150, 25, 35), .7), (sx, -.55, 2.4), r, .06)
        cube((.16, .1, 1.3), OQ_, (0, -.57, 2.4), r, .04)
    else:
        for i in range(4): shar((.07,)*3, oltin, (0, -.6, 2.85 - i*.3), r, sub=2)
    qol = []
    for sx in (-.72, .72):
        sh = empty((sx, 0, 2.95), r); qol.append(sh)
        el = (sx*.25, 0, -.68); pan = (sx*.34, -.08, -1.3)
        shar((.24,)*3, km, (0, 0, 0), sh); chiz((0, 0, 0), el, .23, km, sh, r2=.19); shar((.19,)*3, km, el, sh); chiz(el, pan, .18, km, sh, r2=.14)
        shar((.19, .15, .21), tm, (pan[0], pan[1], pan[2]-.14), sh)
        for f in range(3): shar((.055, .055, .11), tm, (pan[0]-.1+f*.1, pan[1]-.06, pan[2]-.3), sh, sub=2)
    head = empty((0, 0, 3.3), r)
    chiz((0, 0, -.1), (0, 0, .3), .2, tm, head)
    shar((.92, .85, .9), tm, (0, 0, 1.0), head, sub=5)
    for sx in (-.9, .9): shar((.14, .1, .2), tm, (sx, 0, .95), head)
    shar((.13, .17, .12), tm, (0, -.85, .86), head)
    for sx in (-.55, .55): shar((.2, .06, .12), mat((235, 130, 120), .7), (sx, -.68, .76), head)
    kozlar, qoshlar = [], []
    for sx in (-.34, .34):
        e = empty((sx, -.74, 1.12), head); kozlar.append(e)
        shar((.23, .12, .25), OQ_, (0, 0, 0), e)
        shar((.14, .07, .15), mat(koz, .15, coat=1), (-sx*.08, -.09, -.01), e)
        shar((.075, .045, .085), QORA_, (-sx*.08, -.145, -.01), e, sub=3)
        shar((.035, .02, .035), mat((255, 255, 255), .1, emit=3), (-sx*.08+.05, -.185, .05), e, sub=2)
        b = empty((sx, -.82, 1.47), head); qoshlar.append(b)
        for i in range(-2, 3): shar((.08, .05, .045), mat(soch, .7), (i*.085, .012*i*i, -.012*i*i), b, sub=2)
    ogiz = empty((0, -.81, .55), head)
    ichi = shar((.22, .08, .11), mat((80, 20, 30), .5), (0, 0, 0), ogiz)
    lab = mat((185, 70, 75), .4)
    yuqori = empty((0, -.03, 0), ogiz); past = empty((0, -.03, 0), ogiz)
    for i in range(-3, 4):
        shar((.065, .045, .04), lab, (i*.068, -.05 + .006*i*i, .012*(4-abs(i)) - .02), yuqori, sub=2)
        shar((.065, .045, .045), lab, (i*.068, -.05 + .006*i*i, -.012*(4-abs(i)) + .02), past, sub=2)
    hm = mat(soch, .55, bump=.9, scale=16)
    if tur == 'o':   # ro'mol
        ro = mat((190, 35, 55), .7, bump=.3, scale=30)
        shar((1.03, .9, .98), ro, (0, .22, 1.12), head, sub=5)
        for i in range(-6, 7):
            a = i*.2; shar((.13, .12, .1), ro, (.9*math.sin(a), -.55 - .1*math.cos(a), 1.3 + .62*math.cos(a)), head, sub=2)
            shar((.14, .06, .06), hm, (.72*math.sin(a), -.68, 1.2 + .52*math.cos(a)), head, sub=2)
        shar((.55, .45, .9), ro, (0, .65, .2), head)
        for sx in (-.93, .93): shar((.09,)*3, oltin, (sx, -.12, .66), head, sub=2)
    else:
        shar((.97, .9, .75), hm, (0, .13, 1.38), head, g=.05, sub=5)
        for i in range(9):
            a = -1.2 + i*.3; shar((.2, .16, .15), hm, (.72*math.sin(a), -.6 - .06*math.cos(a), 1.6 + .2*math.cos(a)), head, g=.1, sub=3)
        if tur == 'q':
            for sx in (-1, 1):
                for k in range(6): shar((.2 - k*.014,)*3, hm, (sx*(.95 + .03*k), .1, .95 - k*.24), head, sub=3)
                shar((.14,)*3, mat((255, 200, 50), .3), (sx*1.12, .1, -.45), head, sub=2)
        else:   # do'ppi
            dp = mat((20, 20, 30), .6)
            konus(.7, .58, .42, dp, (0, .05, 2.04), head, n=8); konus(.71, .71, .07, OQ_, (0, .05, 1.87), head, n=8)
            for i in range(8):
                a = i*.785 + .39; shar((.07, .04, .12), OQ_, (.63*math.cos(a), .05 + .63*math.sin(a), 2.06), head, sub=2)
        if tur == 'd':
            for sx in (-1, 1): shar((.24, .09, .09), hm, (sx*.18, -.86, .68), head, sub=3)
    if tur == 'x':
        for sx in (-.34, .34): shar((.09, .04, .09), nur((255, 30, 20), 12), (sx*.92, -.93, 1.11), head, sub=2)
    return {'r': r, 'oq': oq, 'qol': qol, 'head': head, 'koz': kozlar, 'qosh': qoshlar, 'ichi': ichi, 'yu': yuqori, 'pa': past, 'f': random.uniform(0, 6)}

def jonlan(o, t, gap=0.0, his='tinch', buril=0.0, egil=0.0):
    f = o['f']
    ochiq = .12 + 1.5*gap if gap > .04 else (1.0 if his == 'qorqqan' else .1)
    o['ichi'].scale = (1.0 if ochiq > .2 else .8, 1, ochiq)
    o['yu'].location.z = .085*ochiq; o['pa'].location.z = -.1*ochiq
    yum = .08 if (t*.9 + f) % 3.4 < .12 else 1.0
    katta = 1.14 if his == 'qorqqan' else 1.0
    for e in o['koz']: e.scale = (katta, 1, yum*katta)
    for i, b in enumerate(o['qosh']):
        yon = -1 if i == 0 else 1
        b.location.z = 1.47 + (.12 if his == 'qorqqan' else 0) + .04*gap
        b.rotation_euler = (0, yon*(-.28 if his == 'qorqqan' else .25 if his == 'jahl' else .02), 0)
    o['head'].rotation_euler = (egil + .05*gap, .05*math.sin(t*1.3+f), buril + .05*math.sin(t*.8+f))
    nafas = .012*math.sin(t*2.4+f)
    o['head'].location.z = 3.3 + nafas
    titra = .07*math.sin(t*31+f) if his == 'qorqqan' else 0
    for i, q in enumerate(o['qol']):
        yon = -1 if i == 0 else 1
        if his == 'qorqqan': q.rotation_euler = (-1.7 + titra, -yon*.55, 0)
        elif gap > .04: q.rotation_euler = (-.45 - .5*abs(math.sin(t*3.1 + i*2)) if i == 1 else -.15, -yon*.12, 0)
        else: q.rotation_euler = (-.05 + nafas, -yon*.05, 0)
    return titra

hov_h = hovli()
xon_h, soya, lamp = xona()
P = dict(
    o=odam2((242, 190, 150), (170, 30, 60), (60, 30, 45), .98, tur='o'),
    d=odam2((222, 164, 120), (45, 80, 135), (35, 35, 50), 1.1, tur='d', soch=(30, 22, 20)),
    b=odam2((242, 188, 145), (235, 235, 240), (35, 55, 110), .8, tur='b'),
    q=odam2((245, 195, 158), (245, 160, 40), (120, 70, 140), .68, tur='q', soch=(70, 40, 22)),
    x=odam2((185, 195, 210), (150, 155, 170), (30, 30, 45), .8, tur='x', koz=(120, 20, 20)),
)
JOY = dict(o=(-3.1, .7, .55), d=(3.2, .9, -.55), b=(-1.55, 2.5, .2), q=(1.45, 2.4, -.25))

w = bpy.data.worlds.new('w'); sc.world = w; w.use_nodes = True
nt = w.node_tree; bg = nt.nodes['Background']
tc = nt.nodes.new('ShaderNodeTexCoord'); sep = nt.nodes.new('ShaderNodeSeparateXYZ'); nt.links.new(tc.outputs['Generated'], sep.inputs[0])
rmp = nt.nodes.new('ShaderNodeValToRGB'); e = rmp.color_ramp.elements
e[0].position = 0; e[0].color = (1.0, .5, .22, 1); e[1].position = .55; e[1].color = (.07, .14, .42, 1)
m_ = e.new(.14); m_.color = (.95, .42, .35, 1); m2 = e.new(.3); m2.color = (.32, .3, .62, 1)
nt.links.new(sep.outputs['Z'], rmp.inputs['Fac'])
mp = nt.nodes.new('ShaderNodeMapping'); mp.inputs['Scale'].default_value = (1, 1, 3.5); nt.links.new(tc.outputs['Generated'], mp.inputs['Vector'])
no = nt.nodes.new('ShaderNodeTexNoise'); no.inputs['Scale'].default_value = 2.6; no.inputs['Detail'].default_value = 9; no.inputs['Roughness'].default_value = .62
nt.links.new(mp.outputs['Vector'], no.inputs['Vector'])
cr = nt.nodes.new('ShaderNodeValToRGB'); cr.color_ramp.elements[0].position = .5; cr.color_ramp.elements[1].position = .68
nt.links.new(no.outputs['Fac'], cr.inputs['Fac'])
mx = nt.nodes.new('ShaderNodeMix'); mx.data_type = 'RGBA'
nt.links.new(cr.outputs['Color'], mx.inputs['Factor']); nt.links.new(rmp.outputs['Color'], mx.inputs['A']); mx.inputs['B'].default_value = (1.0, .72, .58, 1)
nt.links.new(mx.outputs['Result'], bg.inputs['Color'])

def chiroq(tur, pos, kuch, rang, size=3, rot=(0, 0, 0)):
    l = bpy.data.lights.new('l', tur); l.energy = kuch; l.color = rang
    if tur == 'AREA': l.size = size
    if tur == 'SUN': l.angle = .05
    o = bpy.data.objects.new('l', l); col.objects.link(o); o.location = pos; o.rotation_euler = rot; return o
quyosh = chiroq('SUN', (0, 0, 30), 3.6, (1, .66, .38), rot=(math.radians(62), 0, math.radians(-48)))
fon_l = chiroq('POINT', (-2.1, -2, 3.2), 260, (1, .65, .3))
xl = [chiroq('POINT', (X, .3, 8.6), 1100, (1, .68, .4)), chiroq('AREA', (X-6, -7, 6), 420, (1, .8, .65), 4, (math.radians(75), 0, math.radians(-40))),
      chiroq('AREA', (X+7, 1, 6), 260, (.35, .5, 1), 3, (math.radians(75), 0, math.radians(100))), chiroq('AREA', (X-4.6, 5, 6), 200, (.45, .6, 1), 3, (math.radians(-90), 0, 0))]
cam = bpy.data.objects.new('cam', bpy.data.cameras.new('cam')); col.objects.link(cam); sc.camera = cam

def sil(x): x = max(0, min(1, x)); return x*x*(3-2*x)
def lrp(a, b, k): return tuple(x + (y-x)*k for x, y in zip(a, b))
def kamera(p, g, lens, t, titr=0.0, dof=None):
    p = Vector(p) + Vector((math.sin(t*1.7)*.02 + random.uniform(-1, 1)*titr, 0, math.sin(t*2.3)*.015 + random.uniform(-1, 1)*titr))
    g = Vector(g); cam.location = p; cam.rotation_euler = (g-p).to_track_quat('-Z', 'Y').to_euler(); cam.data.lens = lens
    cam.data.dof.use_dof = dof is not None
    if dof: cam.data.dof.focus_distance = (g-p).length; cam.data.dof.aperture_fstop = dof

def yaqin(k, t, u, past=0.0, titr=0.0):   # qahramon yuzi yaqin plan
    o = P[k]; s = o['r'].scale.x; x, y, _ = o['r'].location
    z = 4.3*s; yon = -1 if x > 0 else 1
    kamera((X + 0 + (x-X)*.75 + yon*(.9 - .4*sil(u)), y - 9.2*s - 1.2 + .9*sil(u), z + .5 - past), (x, y, z - .65), 68, t, titr, .5)

def kadr(n):
    t = n/FPS; random.seed(n)
    i = max([j for j, s in enumerate(TS) if t >= s['s'] - .2] or [0])
    s = TS[i]; u = max(0, min(1, (t - s['s'])/(s['d'] + .35)))
    kim = S[i][0]; a = AMP[min(n, len(AMP)-1)]
    gap = a if s['s'] <= t <= s['s'] + s['d'] and kim != 'h' else 0
    ichki = i > 0
    quyosh.data.energy = 0 if ichki else 3.6; fon_l.data.energy = 0 if ichki else 260
    bg.inputs['Strength'].default_value = .03 if ichki else 1.0
    pir = 1.0
    if i == 4: pir = .12 if (.1 < u < .2 or .28 < u < .34) else (.55 if u > .34 else 1)
    if i >= 5: pir = .55
    xl[0].data.energy = 1100*pir*(1 if ichki else 0); xl[1].data.energy = 420*(1 if i < 4 else .5) if ichki else 0
    for l in xl[2:]: l.data.energy = (260 if i >= 4 else 140) if ichki else 0
    lamp.scale = (1, 1, 1)
    hov_h(t); xon_h(t, 0)
    qorq = i >= 5
    for k in 'odbq':
        o = P[k]; x, y, yaw = JOY[k]
        his = 'qorqqan' if qorq or (i == 3 and k == 'q') else ('jahl' if i == 1 and k == 'o' else 'tinch')
        o['r'].location = (X + x, y, 0); o['r'].rotation_euler = (0, 0, yaw*.6)
        g_ = gap if kim == k else 0
        buril = 0
        if kim in JOY and k != kim: buril = max(-.6, min(.6, math.atan2(JOY[kim][0]-x, 4)))
        if i == 4: buril, egil = 0, .12
        else: egil = 0
        if i in (5, 6, 8) and k != 'b': buril = .6 if x < 1 else .1
        jonlan(o, t, g_, his, buril - (yaw*.25 if g_ else 0), egil)
    ox = P['x']; korsat(ox['r'], i >= 6)
    if i >= 6:
        ox['r'].location = (X, 3.7 - 1.0*sil(u if i == 6 else 1), .45); ox['r'].rotation_euler = (0, 0, 0)
        jonlan(ox, t, gap if kim == 'x' else 0, 'jahl', 0, .1)
        ox['head'].rotation_euler.y = .3
    korsat(soya, i == 5 and u > .35 or i > 5)
    soya.scale = (1, 1, 1) if i != 5 else (sil((u-.35)*4),)*3
    if i == 0:
        k = sil(u); y = -25 + 16.5*k
        kamera(lrp((-3.5, -27, 9.5), (.2, -9.5, 3.4), k), lrp((1.5, 6, 4.2), (0, 3, 2.9), k), 30 + 8*k, t)
    elif i == 1: kamera(lrp((X-1.5, -15, 8.5), (X-.3, -13.5, 7), sil(u)), (X, -.2, 2.3), 42, t)
    elif i == 2: yaqin('d', t, u)
    elif i == 3:
        if u < .45: yaqin('q', t, u*2, -.2, .006)
        else: kamera(lrp((X+1.6, -6.4, 3.6), (X+.7, -5.4, 3.1), sil((u-.45)*2)), (X, -1.85, 1.9), 72, t, 0, .25)
    elif i == 4: kamera(lrp((X, -14, 9.5), (X, -10, 6), sil(u)), (X, 0, 2.6), 40, t, .012)
    elif i == 5:
        if u < .4: yaqin('b', t, u*2, .3, .012)
        else: kamera(lrp((X-1, -15, 4.5), (X+.5, -11.5, 4.3), sil((u-.4)*1.7)), (X+1.2, 3, 3.9), 40, t, .008)
    elif i == 6: kamera(lrp((X, -8.5, 2.6), (X, -5.2, 3.0), sil(u)), (X, 3, 3.4), 55, t, .01, .6)
    elif i == 7: yaqin('b', t, u, .2, .02)
    else: kamera(lrp((X, -10, 4), (X, -20, 8), sil(u)), (X, 1, 3), 40, t)

sc.render.engine = 'CYCLES'; cy = sc.cycles
cy.device = 'CPU'; cy.samples = 12; cy.use_denoising = True; cy.max_bounces = 5; cy.diffuse_bounces = 2; cy.glossy_bounces = 2; cy.transmission_bounces = 4
cy.use_adaptive_sampling = True; cy.adaptive_threshold = .05; sc.render.use_persistent_data = True
sc.render.resolution_x, sc.render.resolution_y = 540, 960
sc.view_settings.view_transform = 'AgX'; sc.view_settings.look = 'AgX - Medium High Contrast'; sc.view_settings.exposure = .45
sc.render.image_settings.file_format = 'JPEG'; sc.render.image_settings.quality = 93
os.makedirs('kadr', exist_ok=True)
N = int(math.ceil(SEK*FPS))
if sys.argv[1] == 'sinov': royxat = [int((TS[int(a.split(':')[0])]['s'] + TS[int(a.split(':')[0])]['d']*float(a.split(':')[1]))*FPS) for a in sys.argv[2:]]
else: royxat = range(int(sys.argv[1]), N, int(sys.argv[2]))
for n in royxat:
    kadr(n); sc.render.filepath = os.path.abspath('kadr/%05d.jpg' % n); bpy.ops.render.render(write_still=True)
