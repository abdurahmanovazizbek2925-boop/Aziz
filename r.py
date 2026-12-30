import json, sys, os, math, random
exec(open('baza.py').read())
from hikoyalar import V
RFPS = 12
VID = sys.argv[1]
nom, qism, JOY, cta, SATR = V[VID]
T = json.load(open('vaqt.json'))
TS, SEK, INTRO = T['satr'], T['sek'], T['intro']
TUN = JOY in ('tun', 'gor', 'qasr')

QORA = mat((25, 18, 30), .4); OQ = mat((235, 240, 255), .4, emit=2); QIZIL = mat((255, 40, 40), .4, emit=8)
TILLA = mat((255, 196, 60), .18, 1.0); YOG = mat((140, 90, 55), .55); NUR = mat((255, 190, 90), .4, emit=6)

# ---------- joylar ----------
def pol(rang): cube((90, 90, 1), mat(rang, .85, bump=.4, scale=2), (0, 0, -.5), None, 0)
def daraxtlar():
    for x, y in ((-10, 9), (10, 11), (-7, 20), (8, 22), (0, 27)):
        konus(.45, .35, 3.5, YOG, (x, y, 1.75))
        shar((2.2, 2.2, 2), mat((55, 130, 70), .8), (x, y, 4.8), sub=2)
def uy(x, y, rang):
    cube((6, 5, 5), mat(rang, .8), (x, y, 2.5))
    for sx in (-1, 1): cube((4, 5.6, .35), mat((165, 65, 55), .6), (x+sx*1.65, y, 6), None, .08, (0, sx*.6, 0))
    cube((1.3, .1, 2.6), YOG, (x, y-2.55, 1.3))
    for sx in (-2, 2): cube((1.2, .1, 1.3), NUR, (x+sx, y-2.55, 3))
if JOY in ('hovli', 'tun'):
    pol((85, 145, 75) if JOY == 'hovli' else (60, 100, 70))
    uy(-7, 12, (230, 200, 160)); uy(1, 16, (190, 200, 215)); uy(8, 12, (215, 175, 150)); daraxtlar()
elif JOY == 'dala':
    pol((125, 165, 70)); daraxtlar()
    for _ in range(120):
        konus(.15, 0, random.uniform(.5, 1.6), mat((80, 150, 60), .8), (random.uniform(-14, 14), random.uniform(3, 30), .4), n=6)
    for x in (-18, 0, 17): konus(11, .5, 15, mat((100, 120, 155), .9), (x, 48, 6), n=9)
elif JOY == 'bozor':
    pol((180, 160, 130))
    for x, c in ((-6.5, (210, 70, 60)), (0, (60, 130, 200)), (6.5, (230, 160, 50))):
        cube((4.6, 1.8, 1.8), YOG, (x, 7, .9)); cube((5.2, 2.6, .3), mat(c, .5), (x, 6.6, 5), None, .08, (.25, 0, 0))
        for sx in (-2.2, 2.2): cube((.2, .2, 5), YOG, (x+sx, 7.6, 2.5))
        for i in range(10): shar((.35,)*3, mat(random.choice([(230, 60, 40), (250, 180, 30), (90, 170, 60)]), .35), (x-1.8+i*.4, 6.6+random.random()*.5, 2.1), sub=2)
    uy(-8, 16, (220, 195, 165)); uy(7, 17, (195, 205, 190))
elif JOY in ('xona', 'maktab'):
    pol((150, 105, 70))
    devor = mat((215, 190, 160) if JOY == 'xona' else (165, 190, 175), .9)
    cube((28, .5, 18), devor, (0, 7, 9)); cube((.5, 30, 18), devor, (-9, -6, 9)); cube((.5, 30, 18), devor, (9, -6, 9))
    if JOY == 'xona':
        cube((4, .2, 3.6), mat((140, 200, 255), .3, emit=1.5), (-3.5, 6.7, 6))
        cube((.2, .25, 3.6), YOG, (-3.5, 6.65, 6)); cube((4, .25, .2), YOG, (-3.5, 6.65, 6))
        cube((6, 2, 1.4), mat((120, 70, 140), .8), (3.5, 5.5, .7)); cube((6, .6, 2.4), mat((135, 80, 155), .8), (3.5, 6.4, 1.6))
        cube((2.2, .15, 1.6), mat((250, 210, 90), .5), (3, 6.7, 6.5))
        cube((9, 7, .06), mat((170, 55, 55), .9), (0, 0, .03))
    else:
        cube((11, .2, 4.6), mat((35, 85, 60), .7), (0, 6.7, 5.5))
        for x in (-5.5, 0, 5.5):
            cube((2.8, 1.4, .2), YOG, (x, 3.6, 2)); cube((2.4, .15, 1.9), QORA, (x, 3.6, .95))
else:  # qasr, gor
    pol((75, 70, 85))
    tosh = mat((110, 105, 130) if JOY == 'qasr' else (85, 72, 66), .9, bump=1, scale=1.2)
    if JOY == 'qasr':
        cube((30, .6, 20), tosh, (0, 10, 10))
        for x in (-7, -3.5, 3.5, 7):
            konus(.8, .8, 12, tosh, (x, 8, 6)); shar((.3, .3, .55), mat((255, 150, 40), .3, emit=15), (x, 6.9, 5.5), sub=2)
    else:
        for i in range(70):
            a = random.uniform(0, math.pi); y = random.uniform(5, 13); r = random.uniform(8, 12)
            shar((random.uniform(1.5, 3),)*3, tosh, (r*math.cos(a), y, r*math.sin(a)*.9), g=.3, sub=2)
        cube((30, .5, 20), mat((15, 12, 20), 1), (0, 14, 10))
        for _ in range(14):
            konus(.5, 0, random.uniform(1, 3), mat((90, 210, 255), .2, emit=3), (random.uniform(-9, 9), random.uniform(5, 11), .5), n=6)

# ---------- qahramonlar ----------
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

# ---------- sahna ----------
BUY = ('chiq', 'yoq')
MARKAZ = ('tuxum', 'kalit', 'pul', 'hushtak', 'sabzi', 'paypoq', 'pult', 'mushuk')
kim, narsa = [], []
for spk, act, _ in SATR:
    a, _, t = act.partition(':')
    for k in [spk] + ([] if a in BUY else t.split(',')):
        if k and k != 'h' and k not in kim: kim.append(k)
    if a in BUY and t not in narsa: narsa.append(t)
if not kim: kim = ['b']
P = {k: yasa(k) for k in kim}
B = {n: buyum(n) for n in narsa}
n = len(kim)
XS = {1: [0], 2: [-1.7, 1.7], 3: [-2.8, 0, 2.8]}.get(n) or [-3.6+7.2*i/(n-1) for i in range(n)]
UY = {k: (x, .5 + (i % 2)*1.1) for i, (k, x) in enumerate(zip(kim, XS))}
def bosh_z(k): return {'a': 3.9, 'b': 2.75, 'x': 2.75, 'q': 2.4, 'c': 2.2, 'k': 2.5, 'z': 3.5, 'd': 3.6, 'm': 2.9, 'n': 2.9, 'v': 3.0}.get(k, 3.3)

w = bpy.data.worlds.new('w'); sc.world = w; w.use_nodes = True
bg = w.node_tree.nodes['Background']
bg.inputs['Color'].default_value = (.015, .02, .08, 1) if TUN else (.3, .55, .9, 1)
bg.inputs['Strength'].default_value = 1 if TUN else .9
def chiroq(tur, pos, kuch, rang, size=3):
    l = bpy.data.lights.new('l', tur); l.energy = kuch; l.color = rang
    if tur == 'AREA': l.size = size
    o = bpy.data.objects.new('l', l); col.objects.link(o); o.location = pos; return o
sun = chiroq('SUN', (0, 0, 20), 1.2 if TUN else 2.6, (.6, .7, 1) if TUN else (1, .95, .85)); sun.rotation_euler = (math.radians(45), math.radians(25), 0)
fill = chiroq('AREA', (-4, -9, 8), 700 if TUN else 350, (1, .85, .65), 5); fill.rotation_euler = (math.radians(55), 0, math.radians(-25))
uchqun = [shar((.12,)*3, mat((255, 230, 120), .2, emit=12), (0, 0, -9), sub=1) for _ in range(30)]
cam = bpy.data.objects.new('cam', bpy.data.cameras.new('cam')); col.objects.link(cam); sc.camera = cam

def sil(x): x = max(0, min(1, x)); return x*x*(3-2*x)
def poz(o, x, y, z, yaw, t, yur=0, qollar=(0, 0), bosh=0, yiq=0):
    o['r'].location = (x, y, z); o['r'].rotation_euler = (-1.45*yiq, 0, yaw)
    s = math.sin(t*9)*.55*yur
    for i, h in enumerate(o['oq']): h.rotation_euler = (s if i % 2 else -s, 0, 0)
    for i, q in enumerate(o['qol']): q.rotation_euler = (-qollar[i] + (-s if i else s), -.08 if i == 0 else .08, 0)
    o['head'].rotation_euler = (bosh, 0, 0)

def kadr(t):
    random.seed(int(t*RFPS))
    tt = max(0, t - INTRO)
    i = max([j for j, (s, _) in enumerate(TS) if tt >= s] or [0]); s, d = TS[i]
    u = max(0, min(1, (tt-s)/d))
    spk, act, _ = SATR[i]; a, _, tg = act.partition(':')
    tgl = [x for x in (tg.split(',') if a not in BUY else []) if x]
    # oldingi satrlardan qolgan holat
    yoq_, yiq_, tiz_, bor = set(), set(), set(), {}
    for j, (sp, ac, _) in enumerate(SATR[:i+1]):
        aa, _, tt_ = ac.partition(':')
        who = [x for x in tt_.split(',') if x] or [sp]
        if aa == 'chiq': bor[tt_] = j
        if j < i:
            if aa == 'yoq': bor.pop(tt_, None)
            if aa == 'ket': yoq_.update(who)
            if aa == 'yiqil': yiq_.update(who)
            if aa == 'tiz': tiz_.update(who)
        if sp != 'h': yoq_.discard(sp)
        if aa == 'kir': yoq_.difference_update(who)
    # kirishi kerak bo'lganlar oldin ko'rinmaydi
    for j, (sp, ac, _) in enumerate(SATR):
        aa, _, tt_ = ac.partition(':')
        if aa == 'kir' and j > i: yoq_.update([x for x in tt_.split(',') if x] or [sp])
    for u_ in uchqun: u_.location = (0, 0, -9)
    for name, o in B.items():
        k = name in bor
        korsat(o, k)
        if not k: continue
        yangi = bor[name] == i
        ko = sil(u*3) if yangi else 1
        if a == 'yoq' and tg == name: ko = 1 - sil(u*1.4)
        o.scale = (max(.01, ko),)*3
        o.location = (0, -1.3 if name in MARKAZ else 0, .12*math.sin(t*3) if name in ('kalit', 'hushtak', 'tuxum', 'sabzi', 'paypoq', 'pult') else 0)
        o.rotation_euler = (0, 0, t*3 if name == 'shamol' else 0)
        if name == 'zanjir' and 'a' in UY: o.location = (UY['a'][0], UY['a'][1], 0)
    akt = tgl[0] if tgl and a in ('yiqil', 'tiz', 'sakra', 'porla', 'qurol') else (spk if spk != 'h' else (tgl[0] if tgl else None))
    nishon = tgl[0] if tgl else None
    for k, o in P.items():
        korsat(o['r'], k not in yoq_)
        x, y = UY[k]; z = 0; yaw = -x*.07; yur = 0; qol = [0, 0]; bosh = 0; yiq = 1 if k in yiq_ else 0
        who = tgl or [spk]
        if k == spk and a not in ('jang', 'qurol'):
            y -= .9*sil(u*3); bosh = .09*math.sin(t*8)
            qol = [.5+.4*math.sin(t*5), .25+.3*math.sin(t*4+1)]
        elif spk in P and spk not in yoq_ and k != spk:
            yaw = math.atan2(UY[spk][0]-x, 6)
        if k in who:
            if a == 'kir': x = x + (7 if x >= 0 else -7)*(1-sil(u*1.7)); yur = 1 if u < .58 else 0
            if a == 'ket': x = x + (8 if x >= 0 else -8)*sil(u*1.2 - .15); yur = 1; yaw = math.pi/2 if x >= 0 else -math.pi/2
            if a == 'yiqil': yiq = sil(u*1.8)
            if a == 'sakra': z = 1.1*abs(math.sin(t*6)); qol = [2.7, 2.7]
            if a == 'kul': z = .3*abs(math.sin(t*11)); bosh = -.25+.15*math.sin(t*14); qol = [1.1, 1.1]
            if a == 'qorq': x += .12*math.sin(t*35); qol = [2.5, 2.5]; bosh = -.15
            if a == 'porla': qol = [1.6*sil(u*2)]*2
        if a == 'tiz' and k in tgl or k in tiz_:
            z = -.65*(sil(u*2) if k in tgl and a == 'tiz' else 1); bosh = .4; qol = [1.2, 1.2]
            for h in o['oq']: pass
        if a == 'och' and k == spk: qol = [1.6, 1.6]
        if a == 'jang' and nishon and k in (spk, nishon):
            boshqa = nishon if k == spk else spk
            yon = 1 if UY[boshqa][0] > UY[k][0] else -1
            p = abs(math.sin(u*math.pi*3))
            x = x + yon*abs(UY[boshqa][0]-UY[k][0])*.38*p; yaw = yon*1.1; qol = [2.2*p, 1.6*p]; z = .5*p; yur = 1
        if a == 'qurol' and k in tgl: qol = [2.6*(1-u), 0]; x += .5*sil(u*2)
        if yiq: z = max(z, .5*yiq)
        poz(o, x, y, z, yaw, t, yur, qol, bosh, yiq)
        if a == 'tiz' and k in tgl or k in tiz_:
            for h in o['oq']: h.rotation_euler = (1.4, 0, 0)
    # uchqunlar
    if a in ('jang', 'porla', 'och', 'qurol'):
        c = P.get(nishon or spk)
        if a == 'jang' and nishon and spk in P: cx, cy = (UY[spk][0]+UY[nishon][0])/2, 0
        else: cx, cy = UY.get(nishon or spk, (0, -1))
        kuch = abs(math.sin(u*math.pi*3)) if a == 'jang' else 1
        for m_, q in enumerate(uchqun):
            r = (.3 + ((u*2 + m_*.077) % 1)*2.6)*max(.2, kuch); g = m_*2.4
            q.location = (cx + r*math.cos(g), cy - 1 + r*math.sin(g*1.7)*.4, 2.4 + r*math.sin(g))
    # kamera
    wide = ((0, -23, 7), (0, 0, 2.7), 42)
    if spk == 'h' or i == 0 or a in ('jang', 'kir', 'ket', 'sakra') or akt not in P:
        p0, g0, lens = wide
        k = sil(u); side = (-1, 1)[i % 2]
        p = (side*2.5*(1-k), p0[1] + 3*k*(a != 'jang'), p0[2]); g = g0
        if a == 'chiq' and tg in MARKAZ:
            p = (side*(1-k), -13+2*k, 4.5); g = (0, -.8, 1.8); lens = 45
    else:
        x, y = UY[akt]; side = 1 if x <= 0 else -1; k = sil(u)
        hz = bosh_z(akt)
        p = (x*.7 + side*(1.6-.5*k), y - 12.5 + 1.2*k, hz + 1.4); g = (x, y-.6, hz - .7); lens = 50 if i % 3 else 44
    cam.location = p; cam.rotation_euler = (Vector(g) - Vector(p)).to_track_quat('-Z', 'Y').to_euler(); cam.data.lens = lens

sc.render.engine = 'CYCLES'; cy = sc.cycles
cy.device = 'CPU'; cy.samples = 8; cy.use_denoising = True; cy.max_bounces = 4; cy.diffuse_bounces = 2; cy.glossy_bounces = 2
cy.use_adaptive_sampling = True; cy.adaptive_threshold = .08; sc.render.use_persistent_data = True
sc.render.resolution_x, sc.render.resolution_y = 432, 768
sc.view_settings.view_transform = 'AgX'; sc.view_settings.exposure = .45
sc.render.image_settings.file_format = 'JPEG'; sc.render.image_settings.quality = 92
os.makedirs('kadr', exist_ok=True)
a0, qadam = int(INTRO*RFPS), 1
royxat = range(a0, int(math.ceil(SEK*RFPS)))
if len(sys.argv) > 2: royxat = [int((INTRO + TS[int(x)][0] + TS[int(x)][1]*.6)*RFPS) for x in sys.argv[2:]]
for f_ in royxat:
    kadr(f_/RFPS); sc.render.filepath = os.path.abspath('kadr/%05d.jpg' % f_); bpy.ops.render.render(write_still=True)
