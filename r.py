import json, sys, os, math, random
exec(open('baza.py').read())
from hikoya import V
FPS = 12
VID = sys.argv[1]
NOM, QISM, USLUB, JOY_, VAQT, SATR = V[VID]
T = json.load(open('ovozlar/%s.json' % sys.argv[1])); TS, SEK, AMP = T['satr'], T['sek'], T['amp']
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


# ---------- roblox qahramonlar va buyumlar ----------
QORA, OQ, QIZIL = QORA_, OQ_, mat((255, 40, 40), .4, emit=8)
YOG, NUR = mat((140, 90, 55), .55), mat((255, 190, 90), .4, emit=6)
def chiq_qism(o): o['r'].scale = (.7,)*3; return o
def aj_yasa():
    r = empty(); t = mat((95, 135, 95), .45, coat=.5); s = mat((205, 195, 150), .5)
    cube((1.6, 1.3, 2.2), t, (0, 0, 2.6), r, .4)
    for i in range(4): cube((1.3, .12, .2), s, (0, -.68, 1.9+i*.42), r, .05)
    oq, qol = [], []
    for sx in (-.55, .55):
        h = empty((sx, 0, 1.7), r); oq.append(h); cube((.55, .7, 1.7), t, (0, 0, -.85), h, .15)
    for sx in (-1.05, 1.05):
        h = empty((sx, 0, 3.4), r); qol.append(h); cube((.4, .45, 1.6), t, (0, 0, -.65), h, .15)
    cube((.6, .6, 1.4), t, (0, .05, 4.2), r, .15)
    head = empty((0, 0, 4.9), r)
    cube((1.5, 1.4, 1.1), t, (0, -.1, .4), head, .35); cube((1.0, .9, .55), t, (0, -1.0, .15), head, .2)
    for sx in (-.4, .4):
        shar((.2, .1, .22), mat((255, 210, 40), .2, emit=4), (sx, -.82, .6), head, sub=2)
        shar((.05, .04, .15), QORA, (sx, -.93, .6), head, sub=2)
        konus(.18, 0, .9, s, (sx*1.3, .2, 1.2), head, (-.4, sx, 0), 8)
    for sx in (-1, 1):
        w = empty((sx*.6, .6, 3.4), r)
        for i in range(4): cube((2.6-i*.4, .1, .55), mat((140, 70, 120), .5), (sx*(1.3-i*.15), 0, 1.0-i*.55), w, .03, (0, -sx*(.55-i*.25), 0))
    for i in range(6): cube((.7-i*.09,)*3, t, (0, .8+i*.55, 1.8-i*.25), r, .1)
    r.scale = (.72,)*3
    return {'r': r, 'oq': oq, 'qol': qol, 'head': head}
def chumoli(rang, s=1.0, toj=False):
    r = empty(); m = mat(rang, .25, coat=.8); oqlar = []
    shar((.55, .7, .5), m, (0, .9, .75), r, sub=3); shar((.32, .42, .32), m, (0, 0, .75), r, sub=3)
    head = empty((0, -.6, 1.4), r); shar((.65, .6, .6), m, (0, 0, .2), head, sub=3)
    for sx in (-.25, .25):
        shar((.18, .1, .2), OQ, (sx, -.54, .3), head, sub=2); shar((.08, .06, .1), QORA, (sx, -.64, .3), head, sub=2)
        konus(.05, .02, .8, m, (sx*1.6, -.1, 1.0), head, (.3, sx*2, 0), 8)
    if toj:
        konus(.28, .36, .25, TILLA, (0, 0, .85), head)
        for n in range(5): konus(.08, 0, .3, TILLA, (.28*math.cos(n*1.26), .28*math.sin(n*1.26), 1.1), head, n=8)
    for y in (-.25, .05, .35):
        for sx in (-1, 1):
            p = empty((sx*.25, y, .7), r); oqlar.append(p); konus(.04, .07, .95, m, (sx*.32, 0, -.3), p, (0, -sx*.9, 0), 8)
    r.scale = (s*1.3,)*3
    return {'r': r, 'oq': oqlar, 'qol': [], 'head': head}
def maxluq():
    r = empty(); m = mat((120, 105, 135), .75, bump=.8, scale=5)
    shar((2, 1.6, 1.9), m, (0, .4, 2.4), r, sub=3)
    head = empty((0, -.8, 3.8), r); shar((1.2, 1.1, 1.1), m, (0, 0, .3), head, sub=3)
    konus(.55, .18, 2.2, m, (0, -1.4, -.2), head, (math.radians(115), 0, 0))
    for sx in (-.5, .5): shar((.28, .15, .3), OQ, (sx, -.95, .7), head, sub=2); shar((.12, .08, .14), QORA, (sx, -1.1, .7), head, sub=2)
    oq = []
    for sx in (-1, 1):
        h = empty((sx, .2, 1.4), r); oq.append(h); konus(.45, .55, 1.4, m, (0, 0, -.7), h)
    r.scale = (.85,)*3
    return {'r': r, 'oq': oq, 'qol': [], 'head': head}
def ayol(o, rang):
    konus(1.5, .95, 2.0, mat(rang, .5), (0, 0, 1.35), o['r'])
    h = mat(rang, .6)
    cube((1.75, 1.65, .5), h, (0, .05, 1.45), o['head'], .24); cube((1.75, .5, 1.8), h, (0, .65, .55), o['head'], .2)
    return o
def yasa(k):
    if k == 'd':
        o = odam((55, 95, 160), (55, 55, 70), soch=(40, 28, 22))
        for sx in (-.22, .22): cube((.42, .14, .14), QORA, (sx, -.74, .6), o['head'], .06)
        chiq_qism(o); o['r'].scale = (.78,)*3; return o
    if k == 'o': o = chiq_qism(ayol(odam((200, 80, 130), (90, 50, 90)), (150, 55, 120))); return o
    if k == 'b': o = odam((230, 120, 40), (50, 70, 130), soch=(35, 22, 18)); o['r'].scale = (.58,)*3; return o
    if k == 'q':
        o = odam((250, 200, 60), (120, 80, 150), soch=(60, 32, 20)); o['r'].scale = (.5,)*3
        for sx in (-.95, .95): shar((.42,)*3, mat((60, 32, 20), .5), (sx, 0, 1.2), o['head'], sub=2)
        return o
    if k in 'mn':
        o = odam((80, 160, 100) if k == 'm' else (130, 90, 180), (55, 55, 65), soch=(20, 18, 20) if k == 'm' else (170, 100, 40))
        o['r'].scale = (.62,)*3; return o
    if k == 'x':
        o = odam((230, 120, 40), (50, 70, 130), teri=(215, 220, 235), soch=(35, 22, 18))
        for sx in (-.2, .2): shar((.1, .05, .1), QIZIL, (sx, -.8, .86), o['head'], sub=2)
        o['r'].scale = (.58,)*3; return o
    if k == 'u': return chiq_qism(odam((110, 60, 90), (50, 40, 50), soch=(150, 150, 155)))
    if k == 'v':
        o = odam((90, 130, 120), (70, 60, 50), soch=(235, 235, 240)); o['r'].scale = (.64,)*3; return o
    if k == 'y':
        o = chiq_qism(odam((45, 30, 60), (25, 20, 35), teri=(175, 150, 190), yuz='xafa'))
        for sx in (-.55, .55): konus(.22, 0, 1.1, QORA, (sx, 0, 1.75), o['head'], (0, sx*.9, 0), 8)
        cube((2.3, .2, 3.6), mat((110, 20, 40), .7), (0, .65, 2.4), o['r'])
        return o
    if k == 'a': return aj_yasa()
    if k == 'c': return chumoli((200, 65, 40), 1.1)
    if k == 'k': return chumoli((170, 50, 140), 1.25, True)
    if k == 'z': return maxluq()

# ---------- buyumlar ----------
def buyum(n):
    r = empty()
    if n == 'tuxum':
        shar((.8, .8, 1.1), mat((250, 225, 150), .2, emit=1), (0, 0, 1.1), r, tuxum=.3)
        for a in range(6): shar((.14,)*3, mat((90, 200, 255), .2, emit=5), (.75*math.cos(a), .75*math.sin(a), 1+.3*(a % 2)), r, sub=2)
    elif n == 'kalit':
        for a in range(14): shar((.16,)*3, TILLA, (-.6+.45*math.cos(a*.449), 0, 2+.45*math.sin(a*.449)), r, sub=2)
        cube((1.5, .2, .2), TILLA, (.55, 0, 2), r)
        for x in (.9, 1.2): cube((.18, .2, .45), TILLA, (x, 0, 1.72), r)
    elif n == 'pul':
        cube((1.7, 1.4, 1.2), mat((220, 50, 70), .35), (0, 0, .6), r, .15)
        cube((.3, 1.45, 1.25), TILLA, (0, 0, .6), r); cube((1.75, .3, 1.25), TILLA, (0, 0, .6), r)
        for sx in (-.3, .3): shar((.35, .15, .22), TILLA, (sx, 0, 1.4), r, sub=2)
    elif n == 'daraxt':
        konus(.45, .35, 4.6, YOG, (0, 4.5, 2.3), r)
        for dx, dz, s in ((0, 4.4, 1.6), (-1.2, 3.5, 1.1), (1.2, 3.6, 1.1)):
            dz += 1.6; s *= 1.25
            shar((s,)*3, mat((60, 160, 80), .8), (dx, 4.5, dz), r, sub=2)
            for _ in range(14):
                a = random.uniform(math.pi, 2*math.pi)
                konus(.22, .22, .06, TILLA, (dx+s*math.cos(a)*.8, 4.5+s*math.sin(a), dz+random.uniform(-.7, .7)), r, (math.pi/2, 0, 0), 12)
    elif n in ('sabzi', 'sabzilar'):
        for i in range(1 if n == 'sabzi' else 9):
            x = 0 if n == 'sabzi' else -4 + i; y = 0 if n == 'sabzi' else (i % 2)*.6
            k = 1.4 if n == 'sabzi' else 1
            konus(.05, .4*k, 1.6*k, mat((245, 130, 30), .4), (x, y, .8*k), r)
            for d in (-.15, 0, .15): konus(.09*k, 0, .6*k, mat((60, 160, 60), .7), (x+d*k, y, 1.85*k), r, (0, d*2.5, 0), 6)
            for sx in (-.13, .13): shar((.1*k, .06, .12*k), OQ, (x+sx*k, y-.34*k, 1.25*k), r, sub=2); shar((.045*k, .03, .055*k), QORA, (x+sx*k, y-.4*k, 1.25*k), r, sub=2)
    elif n == 'paypoq':
        m = mat((60, 200, 170), .7)
        cube((.55, .4, 1.2), m, (0, 0, 1.4), r, .18); cube((1.0, .42, .5), m, (.25, 0, .7), r, .22)
        for z in (1.6, 1.85): cube((.6, .43, .12), OQ, (0, 0, z), r, .03)
    elif n == 'pult':
        cube((.8, .25, 1.8), mat((35, 35, 45), .3, coat=1), (0, 0, 1.9), r, .15)
        for i in range(9): shar((.09,)*3, QIZIL if i == 1 else OQ, (-.2+(i % 3)*.2, -.15, 2.4-(i//3)*.35), r, sub=1)
    elif n == 'mushuk':
        m = mat((240, 160, 70), .7)
        shar((.6, .5, .55), m, (0, 0, .6), r, sub=3); shar((.5, .45, .45), m, (0, -.25, 1.35), r, sub=3)
        for sx in (-.3, .3): konus(.18, 0, .35, m, (sx, -.25, 1.85), r, n=6); shar((.09, .05, .11), QORA, (sx*.6, -.69, 1.42), r, sub=2)
        konus(.12, .08, 1.1, m, (.65, .15, .9), r, (0, .7, 0), 8)
    elif n == 'maxluq' and 'z' in kim: pass
    elif n == 'soat':
        konus(.9, .9, .2, mat((250, 240, 220), .5), (0, 0, 2.3), r, (math.pi/2, 0, 0))
        for a in range(12): shar((.06,)*3, QORA, (.72*math.cos(a*.524), -.13, 2.3+.72*math.sin(a*.524)), r, sub=1)
        cube((.09, .06, .55), QORA, (0, -.15, 2.55), r, .02); cube((.4, .06, .09), QORA, (.18, -.15, 2.3), r, .02)
        cube((2.1, .12, 2.1), TILLA, (0, .12, 2.3), r, .5)
    elif n == 'somsa':
        sm = mat((225, 150, 60), .45, bump=.6, scale=9)
        for i in range(45):
            konus(.38, 0, .45, sm, (random.uniform(-4, 4), random.uniform(-3, 2), .3 + (i % 5)*.95*random.random()), r, (random.random(), random.random(), random.random()*3), 3)
    elif n == 'koz':
        for x in (-.7, .7): shar((.4, .12, .22), QIZIL, (x, 3.5, 5.6), r, sub=2)
    elif n == 'shamol':
        for i in range(70):
            a = i*.61; h = (i*.137) % 1; s = shar((random.uniform(.2, .6), .06, .05), OQ, (math.cos(a)*2.2*(.5+h), 1+math.sin(a)*2.2*(.5+h), h*7), r, (0, 0, a+math.pi/2), sub=1)
    elif n == 'zanjir':
        g = mat((150, 150, 160), .3, 1.0)
        for i in range(14): cube((.2, .2, .14), g, (.45*math.cos(i*.449), .45*math.sin(i*.449), 3.05), r, .06)
        for i in range(9): cube((.14, .14, .26), g, (.45+i*.07, -.35, 2.9-i*.33), r, .05)
    elif n == 'hushtak':
        konus(.25, .25, 1.8, YOG, (0, 0, 2.4), r, (0, math.pi/2, 0), 12)
        for x in (-.4, 0, .4): shar((.09,)*3, QORA, (x, -.22, 2.45), r, sub=1)
    elif n == 'maxluq':
        m = maxluq(); m['r'].parent = r; m['r'].location = (0, 4, 0)
    elif n == 'armiya':
        for i in range(18):
            c = chumoli(random.choice([(170, 50, 35), (140, 40, 30), (205, 85, 40)]), .45)
            c['r'].parent = r; c['r'].location = (-4.2+(i % 6)*1.65, -2.6+(i//6)*.9, 0)
    korsat(r, False)
    return r


# ================= REJISSYOR =================
QORA, OQ, QIZIL = QORA_, OQ_, mat((255, 40, 40), .4, emit=8)
YOG, NUR = mat((140, 90, 55), .55), mat((255, 190, 90), .4, emit=6)
BUY = ('chiq', 'yoq')
MARKAZ = ('tuxum', 'kalit', 'pul', 'hushtak', 'sabzi', 'paypoq', 'pult', 'mushuk', 'soat')
kim, narsa = [], []
for spk, act, _ in SATR:
    a, _, t_ = act.partition(':')
    for k in [spk] + ([] if a in BUY else t_.split(',')):
        if k and k != 'h' and k not in kim: kim.append(k)
    if a in BUY and t_ not in narsa: narsa.append(t_)
if not kim: kim = ['b']
def multik(k):
    if k == 'o': return odam2((242, 190, 150), (170, 30, 60), (60, 30, 45), .76, tur='o')
    if k == 'd': return odam2((222, 164, 120), (45, 80, 135), (35, 35, 50), .85, tur='d', soch=(30, 22, 20))
    if k == 'v': return odam2((225, 170, 130), (70, 100, 80), (60, 50, 40), .76, tur='d', soch=(225, 225, 230))
    if k == 'b': return odam2((242, 188, 145), (235, 235, 240), (35, 55, 110), .62, tur='b')
    if k == 'q': return odam2((245, 195, 158), (245, 160, 40), (120, 70, 140), .53, tur='q', soch=(70, 40, 22))
    if k in 'mn': return odam2((235, 180, 135), (50, 130, 90) if k == 'm' else (120, 80, 170), (50, 50, 60), .62, tur='b')
    if k == 'x': return odam2((185, 195, 210), (150, 155, 170), (30, 30, 45), .62, tur='x', koz=(60, 90, 160))
P = {k: (multik(k) if USLUB == 'm' and k != 'z' else yasa(k)) for k in kim}
X0, Y0 = (X, 1.9) if JOY_ == 'X' else (0.0, -9.0)
hov_h = hovli() if JOY_ == 'H' else None
if JOY_ == 'X':
    xon_h, soya, lamp = xona(); korsat(soya, False)
B = {n: buyum(n) for n in narsa}
n = len(kim)
XS = {1: [0], 2: [-1.6, 1.6], 3: [-2.5, 0, 2.5]}.get(n) or [-3.3+6.6*i/(n-1) for i in range(n)]
UY = {k: (x, (i % 2)*1.0) for i, (k, x) in enumerate(zip(kim, XS))}
def bosh_z(k):
    if k in 'mn' or k == 'x': return 2.7
    return {'b': 2.7, 'q': 2.3, 'd': 3.7, 'o': 3.2, 'v': 3.2, 'z': 3.5}[k]

# osmon: kayfiyatga qarab
w = bpy.data.worlds.new('w'); sc.world = w; w.use_nodes = True
nt = w.node_tree; bg = nt.nodes['Background']
tc = nt.nodes.new('ShaderNodeTexCoord'); sep = nt.nodes.new('ShaderNodeSeparateXYZ'); nt.links.new(tc.outputs['Generated'], sep.inputs[0])
rmp = nt.nodes.new('ShaderNodeValToRGB'); e = rmp.color_ramp.elements
RANG = dict(tong=((.62, .8, 1.0, 1), (.08, .28, .8, 1)), oqshom=((1.0, .5, .22, 1), (.07, .14, .42, 1)), tun=((.08, .12, .3, 1), (.008, .012, .06, 1)))[VAQT]
e[0].position = 0; e[0].color = RANG[0]; e[1].position = .5; e[1].color = RANG[1]
nt.links.new(sep.outputs['Z'], rmp.inputs['Fac'])
mp = nt.nodes.new('ShaderNodeMapping'); mp.inputs['Scale'].default_value = (1, 1, 3.5); nt.links.new(tc.outputs['Generated'], mp.inputs['Vector'])
no = nt.nodes.new('ShaderNodeTexNoise'); no.inputs['Scale'].default_value = 2.6; no.inputs['Detail'].default_value = 8
nt.links.new(mp.outputs['Vector'], no.inputs['Vector'])
cr = nt.nodes.new('ShaderNodeValToRGB'); cr.color_ramp.elements[0].position = .52; cr.color_ramp.elements[1].position = .7
nt.links.new(no.outputs['Fac'], cr.inputs['Fac'])
mx = nt.nodes.new('ShaderNodeMix'); mx.data_type = 'RGBA'
nt.links.new(cr.outputs['Color'], mx.inputs['Factor']); nt.links.new(rmp.outputs['Color'], mx.inputs['A'])
mx.inputs['B'].default_value = dict(tong=(1, 1, 1, 1), oqshom=(1, .72, .58, 1), tun=(.12, .15, .3, 1))[VAQT]
nt.links.new(mx.outputs['Result'], bg.inputs['Color'])
def chiroq(tur, pos, kuch, rang, size=3, rot=(0, 0, 0)):
    l = bpy.data.lights.new('l', tur); l.energy = kuch; l.color = rang
    if tur == 'AREA': l.size = size
    if tur == 'SUN': l.angle = .05
    o = bpy.data.objects.new('l', l); col.objects.link(o); o.location = pos; o.rotation_euler = rot; return o
if JOY_ == 'H':
    kuch, rang = dict(tong=(4.0, (1, .93, .8)), oqshom=(3.6, (1, .66, .38)), tun=(1.0, (.5, .65, 1)))[VAQT]
    chiroq('SUN', (0, 0, 30), kuch, rang, rot=(math.radians(52), 0, math.radians(-40)))
    chiroq('AREA', (-5, Y0-8, 7), 450 if VAQT != 'tun' else 600, (1, .82, .65), 5, (math.radians(65), 0, math.radians(-30)))
    bg.inputs['Strength'].default_value = 1.1
else:
    bg.inputs['Strength'].default_value = .05
    kun = VAQT != 'tun'
    chiroq('POINT', (X, .3, 8.6), 1500 if kun else 1000, (1, .9, .75) if kun else (1, .68, .4))
    chiroq('AREA', (X-6, -7, 6), 700 if kun else 400, (1, .9, .8), 4, (math.radians(75), 0, math.radians(-40)))
    chiroq('AREA', (X+7, 1, 6), 350, (.6, .75, 1) if kun else (.35, .5, 1), 3, (math.radians(75), 0, math.radians(100)))
uchqun = [shar((.12,)*3, mat((255, 230, 120), .2, emit=12), (0, 0, -90), sub=1) for _ in range(26)]
cam = bpy.data.objects.new('cam', bpy.data.cameras.new('cam')); col.objects.link(cam); sc.camera = cam
def sil(x): x = max(0, min(1, x)); return x*x*(3-2*x)
def lrp(a, b, k): return tuple(x + (y-x)*k for x, y in zip(a, b))
def poz(o, k, x, y, z, yaw, t, yur, qollar, bosh, yiq, gap, his):
    multi = 'koz' in o
    if multi: jonlan(o, t, gap, his, 0, bosh)
    o['r'].location = (X0+x, Y0+y, z); o['r'].rotation_euler = (-1.45*yiq, 0, yaw)
    s_ = math.sin(t*9)*.55*yur
    for i, h in enumerate(o['oq']): h.rotation_euler = (s_ if i % 2 else -s_, 0, 0)
    for i, q in enumerate(o['qol']):
        if qollar[i] or yur: q.rotation_euler = (-qollar[i] + (-s_ if i else s_), -.08 if i == 0 else .08, 0)
        elif not multi: q.rotation_euler = (0, -.08 if i == 0 else .08, 0)
    if not multi: o['head'].rotation_euler = (bosh, .04*math.sin(t*2+x), 0)

def kadr(f_):
    t = f_/FPS; random.seed(f_)
    i = max([j for j, s_ in enumerate(TS) if t >= s_['s'] - .2] or [0]); S_ = TS[i]
    u = max(0, min(1, (t - S_['s'])/(S_['d'] + .35)))
    gap = AMP[min(int(t*24), len(AMP)-1)] if S_['s'] <= t <= S_['s'] + S_['d'] else 0
    spk, act, _ = SATR[i]; a, _, tg = act.partition(':')
    tgl = [x for x in (tg.split(',') if a not in BUY else []) if x]
    yoq_, yiq_, tiz_, bor = set(), set(), set(), {}
    for j, (sp, ac, _) in enumerate(SATR[:i+1]):
        aa, _, tt_ = ac.partition(':')
        who = [x for x in tt_.split(',') if x] or [sp]
        if aa == 'chiq': bor[tt_] = j
        if j < i:
            if aa == 'yoq': bor.pop(tt_, None); yoq_.add(tt_)
            if aa == 'ket': yoq_.update(who)
            if aa == 'yiqil': yiq_.update(who)
            if aa == 'tiz' and j == i-1: tiz_.update(who)
        if sp != 'h' and j == i: yoq_.discard(sp)
        if aa == 'kir': yoq_.difference_update(who)
    for j, (sp, ac, _) in enumerate(SATR):
        aa, _, tt_ = ac.partition(':')
        if aa == 'kir' and j > i: yoq_.update([x for x in tt_.split(',') if x] or [sp])
    for q in uchqun: q.location = (0, 0, -90)
    for name, o in B.items():
        k = name in bor; korsat(o, k)
        if not k: continue
        ko = sil(u*3) if bor[name] == i else 1
        if a == 'yoq' and tg == name: ko = 1 - sil(u*1.4)
        z = .12*math.sin(t*3) if name in MARKAZ and name not in ('mushuk', 'pul') else 0
        y, m_ = -1.4, 1.0
        if name not in MARKAZ: y = 0
        if JOY_ == 'X' and name in MARKAZ: y, z, m_ = -2.5, z + 1.25, .6
        if JOY_ == 'X' and name == 'soat': y, z, m_ = 3.7, 3.6, 1.2
        o.location = (X0, Y0+y, z); o.scale = (max(.01, ko*m_),)*3
        if name == 'somsa': o.location.z = 6*(1 - ((t*.6) % 1)) if a == 'chiq' and tg == name else 0
        o.rotation_euler = (0, 0, t*3 if name == 'shamol' else 0)
    akt = tgl[0] if tgl and a in ('yiqil', 'tiz', 'sakra', 'porla', 'qorq') else (spk if spk != 'h' else (tgl[0] if tgl else None))
    nishon = tgl[0] if tgl else None
    for k, o in P.items():
        korsat(o['r'], k not in yoq_)
        x, y = UY[k]; z = 0; yaw = -x*.09; yur = 0; qol = [0, 0]; bosh = 0; yiq = 1 if k in yiq_ else 0; his = 'tinch'
        who = tgl or [spk]
        if k == spk:
            y -= .7*sil(u*3); bosh = .07*math.sin(t*7)
            if 'koz' not in o: qol = [.45+.4*math.sin(t*5), .2+.3*math.sin(t*4+1)]
        elif spk in P and spk not in yoq_: yaw = math.atan2(UY[spk][0]-x, 6)
        if k in who and not (a == 'gap' and spk == 'h'):
            if a == 'kir': x += (7 if x >= 0 else -7)*(1-sil(u*1.8)); yur = 1 if u < .55 else 0
            if a == 'ket': x += (8 if x >= 0 else -8)*sil(u*1.2-.1); yur = 1; yaw = math.pi/2 if x >= 0 else -math.pi/2
            if a == 'yiqil': yiq = sil(u*1.8)
            if a == 'sakra': z = .9*abs(math.sin(t*6)); qol = [2.6, 2.6]
            if a == 'kul': z = .22*abs(math.sin(t*10)); bosh = -.18+.12*math.sin(t*13); qol = [1.0, 1.0]
            if a == 'qorq': x += .08*math.sin(t*33); qol = [2.0, 2.0]; his = 'qorqqan'
            if a == 'porla': qol = [1.5*sil(u*2)]*2
        if (a == 'tiz' and k in (tgl or [spk])) or k in tiz_:
            z = -.6*(sil(u*2) if a == 'tiz' else 1); bosh = .35
        if yiq: z = max(z, .5*yiq)
        poz(o, k, x, y, z, yaw, t, yur, qol, bosh, yiq, gap if k == spk else 0, his)
        if (a == 'tiz' and k in (tgl or [spk])) or k in tiz_:
            for h in o['oq']: h.rotation_euler = (1.4, 0, 0)
    if a == 'porla':
        cx, cy = UY.get(nishon or spk, (0, -1))
        for m_, q in enumerate(uchqun):
            r_ = .3 + ((u*2 + m_*.077) % 1)*2.6; g = m_*2.4
            q.location = (X0+cx + r_*math.cos(g), Y0+cy - 1 + r_*math.sin(g*1.7)*.4, 2.4 + r_*math.sin(g))
    if JOY_ == 'H': hov_h(t)
    else: xon_h(t, 0)
    k_ = sil(u); side = (-1, 1)[i % 2]
    if i == 0 and JOY_ == 'H':
        p, g, lens = lrp((-3.5, -30, 10), (0, -27, 5.5), k_), lrp((1.5, 6, 4.2), (0, Y0, 2.6), k_), 30+10*k_
    elif akt not in P or a in ('kir', 'ket', 'sakra') or i == len(SATR)-1:
        p = (X0 + side*2.2*(1-k_), Y0 - 20 + 2.5*k_, 6.5 if JOY_ == 'H' else 8); g = (X0, Y0, 2.4); lens = 45
        if a == 'chiq' and tg in MARKAZ:
            if JOY_ == 'H': p, g, lens = (X0 + side*(1-k_), Y0-13+2*k_, 4.2), (X0, Y0-1, 1.7), 50
            else: p, g, lens = (X0 + side*(1-k_), Y0-12+2*k_, 5), (X0, Y0-2.3, 2.1), 58
    else:
        x, y = UY[akt]; sd = 1 if x <= 0 else -1; hz = bosh_z(akt)
        p = (X0 + x*.75 + sd*(1.5-.6*k_), Y0 + y - 11 + 1.3*k_, hz + 1.3); g = (X0+x, Y0+y-.5, hz - .55); lens = 62 if i % 2 else 52
    shake = .03 if a in ('qorq', 'yiqil') else 0
    pv = Vector(p) + Vector((random.uniform(-1, 1)*shake, 0, math.sin(t*2.1)*.02 + random.uniform(-1, 1)*shake))
    cam.location = pv; cam.rotation_euler = (Vector(g) - pv).to_track_quat('-Z', 'Y').to_euler(); cam.data.lens = lens

sc.render.engine = 'CYCLES'; cy = sc.cycles
cy.device = 'CPU'; cy.samples = 8; cy.use_denoising = True; cy.max_bounces = 4; cy.diffuse_bounces = 2; cy.glossy_bounces = 2; cy.transmission_bounces = 3
cy.use_adaptive_sampling = True; cy.adaptive_threshold = .08; sc.render.use_persistent_data = True
sc.render.resolution_x, sc.render.resolution_y = 486, 864
sc.view_settings.view_transform = 'AgX'; sc.view_settings.look = 'AgX - Medium High Contrast'; sc.view_settings.exposure = .55
sc.render.image_settings.file_format = 'JPEG'; sc.render.image_settings.quality = 93
os.makedirs('kadr', exist_ok=True)
N = int(math.ceil(SEK*FPS))
if len(sys.argv) > 2 and sys.argv[2] == 'sinov': royxat = [int((TS[int(x)]['s'] + TS[int(x)]['d']*.6)*FPS) for x in sys.argv[3:]]
else: royxat = range(int(sys.argv[2]), N, int(sys.argv[3]))
for f_ in royxat:
    kadr(f_); sc.render.filepath = os.path.abspath('kadr/%05d.jpg' % f_); bpy.ops.render.render(write_still=True)
