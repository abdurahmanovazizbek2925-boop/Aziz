import json, sys, os
exec(open('baza.py').read())
FPS = 20
T = json.load(open('vaqt.json'))
K_ = sys.argv[1]
SEK = T[K_ + '_sek']
def yoz(s, m, pos, size=1.0, rot=(math.pi/2, 0, 0), parent=None):
    c = bpy.data.curves.new('t', 'FONT'); c.body = s; c.size = size; c.align_x = 'CENTER'; c.extrude = .03
    c.font = bpy.data.fonts.load(os.path.abspath('font.ttf'), check_existing=True); c.materials.append(m)
    o = obj(c, pos, parent, rot); return o
def sil(x): x = max(0, min(1, x)); return x*x*(3-2*x)
def aralash(a, b, k): return tuple(x + (y-x)*k for x, y in zip(a, b))
cam = bpy.data.objects.new('cam', bpy.data.cameras.new('cam')); col.objects.link(cam); sc.camera = cam
def kamera(a, b, ta, tb, k, lens=40, silk=.0):
    k = sil(k); p = Vector(aralash(a, b, k)); g = Vector(aralash(ta, tb, k))
    if silk: p += Vector((random.uniform(-1, 1), 0, random.uniform(-1, 1)))*silk
    cam.location = p; cam.rotation_euler = (g - p).to_track_quat('-Z', 'Y').to_euler(); cam.data.lens = lens
def chiroq(tur, pos, kuch, rang, size=3):
    l = bpy.data.lights.new('l', tur); l.energy = kuch; l.color = rang
    if tur == 'AREA': l.size = size
    o = bpy.data.objects.new('l', l); col.objects.link(o); o.location = pos; return o
w = bpy.data.worlds.new('w'); sc.world = w; w.use_nodes = True
bg = w.node_tree.nodes['Background']; bg.inputs['Color'].default_value = (.012, .018, .06, 1)
oy = chiroq('SUN', (0, 0, 20), 1.3, (.55, .65, 1)); oy.rotation_euler = (math.radians(40), math.radians(25), 0)
QORA = mat((25, 18, 30), .4); OQ = mat((235, 240, 255), .4, emit=3); QIZIL = mat((255, 40, 40), .4, emit=8)

# ---------- huss ----------
if K_ == 'huss':
    aka = odam((60, 110, 190), (50, 55, 90), soch=(40, 25, 20), yuz='xafa')
    uka = odam((220, 90, 60), (60, 60, 70), soch=(60, 35, 20), yuz='xafa'); uka['r'].scale = (.62,)*3
    fonar = shar((.3, .3, .3), mat((255, 200, 90), .3, emit=15), (.55, -.45, -1.6), aka['qol'][1])
    fl = chiroq('POINT', (0, 0, 0), 500, (1, .7, .35))
    shamol = [shar((random.uniform(.2, .7), .05, .04), OQ, (0, 0, 0), sub=1) for _ in range(90)]
    gor = empty((0, 40, 0))
    for i in range(13):
        a = math.pi*i/12
        shar((2.2, 2.2, 2.2), mat((75, 70, 85), .9, bump=1, scale=1), (6*math.cos(a), 0, 6*math.sin(a)), gor, g=.3, sub=3)
    shar((5, .3, 5.5), mat((2, 2, 4), 1), (0, .8, 0), gor, sub=3)
    kozlar = [shar((.35, .15, .25), QIZIL, (sx, 0, 3.2), gor, sub=2) for sx in (-.8, .8)]
    def aylana(cx, cy, cz, t, r, k):
        for n, o in enumerate(shamol):
            korsat(o, k); a = t*4 + n*.61; h = (n*.137 + t*.35) % 1
            o.location = (cx + math.cos(a)*r*(.5+h), cy + math.sin(a)*r*(.5+h), cz + h*9); o.rotation_euler = (0, 0, a + math.pi/2)
    def holat(i, u, t):
        for o in kozlar: korsat(o, False)
        gor.location = (0, 40 if i < 4 else 14, 0)
        ukk = (2.5, 6, 0)
        if i == 0:
            qoy(aka, -1.5, 0, math.pi, t); qoy(uka, 0, 300, 0); aylana(0, 8, 0, t, 3+2*u, True)
            kamera((0, -30, 12), (0, -16, 6), (0, 8, 4), (0, 6, 4), u, 35)
        elif i == 1:
            y = -8 + 9*u; qoy(aka, -.5, y, math.pi, t, yur=1, qollar=(0, 1.2)); qoy(uka, 2.5, 10, 0, t); aylana(2.5, 10, 0, t, 2, True)
            kamera((-4, y-11, 6), (-2, y-10, 5.5), (0, y+2, 3.5), (1, y+4, 3.5), u, 40, .04)
        elif i == 2:
            z = 7*sil(u); qoy(uka, 1.5, 5, t*5, t, qollar=(2.6, 2.6), z=z); aylana(1.5, 5, 0, t*1.6, 2.2, True)
            qoy(aka, -2, -1, math.pi - .5, t, qollar=(1.5, 1.5), bosh=-.3)
            kamera((-6, -12, 4), (-5, -11, 3), (0, 3, 3), (1, 5, 8), u, 32, .05)
        elif i == 3:
            qoy(uka, 0, 3, .4*math.sin(t*3), t, qollar=(2.2+.4*math.sin(t*9), 1.4), z=7+.4*math.sin(t*4)); aylana(0, 3, 4, t*1.5, 2, True); qoy(aka, 0, -8, math.pi, t)
            kamera((2, -5, 9), (.8, -2.5, 9.2), (0, 3, 9), (0, 3, 9.2), u, 55, .03)
        elif i == 4:
            y = -2 + 17*sil(u); qoy(uka, 0, y, t*6, t, z=7-5*sil(u), qollar=(2.5, 2.5)); aylana(0, y, 0, t*1.6, 1.8, True); qoy(aka, -3, -5, math.pi, t, yur=1)
            kamera((-7, -16, 8), (-4, -10, 6), (0, 5, 4), (0, 14, 3), u, 40)
        else:
            qoy(uka, 0, 300, 0); aylana(0, 11, 0, t, 2.5, i == 5)
            y = -2 + 6*sil(u) if i == 5 else 4
            qoy(aka, -2.6, y, math.pi - .3, t, yur=1 if i == 5 else 0, qollar=(0, 1.2))
            for o in kozlar: korsat(o, u > .35 or i > 5)
            kamera((3, -13, 6), (1.2, -4, 4.8), (0, 14, 3.4), (.3, 14, 3.4), u if i == 5 else 1, 45 if i == 5 else 45 + 25*u)
        a = aka['r'].location; fl.location = (a.x + .6, a.y + 1, 3)

# ---------- chumolilar ----------
if K_ == 'chimoli':
    korsat(qishloq, False)
    def chumoli(rang, s=1.0, ko=(25, 18, 30)):
        r = empty(); r.scale = (s,)*3; m = mat(rang, .25, coat=.8); oqlar = []
        shar((.55, .7, .5), m, (0, .9, .75), r); shar((.32, .42, .32), m, (0, 0, .75), r); shar((.48, .45, .45), m, (0, -.7, 1.1), r)
        for sx in (-.2, .2):
            shar((.14, .09, .16), OQ, (sx, -1.09, 1.18), r, sub=2); shar((.07, .05, .08), QORA, (sx, -1.17, 1.18), r, sub=2)
            konus(.04, .02, .7, m, (sx*1.6, -.85, 1.7), r, (.4, sx*2, 0), 8)
        for j, y in enumerate((-.25, .05, .35)):
            for sx in (-1, 1):
                p = empty((sx*.25, y, .7), r); oqlar.append(p)
                konus(.04, .07, .95, m, (sx*.32, 0, -.3), p, (0, -sx*.9, 0), 8)
        return r, oqlar
    def qoyc(c, x, y, z=0, yaw=0, t=0, yur=0):
        r, o = c; r.location = (x, y, z); r.rotation_euler = (0, 0, yaw); korsat(r, True)
        for n, p in enumerate(o): p.rotation_euler = (math.sin(t*14 + n*2.1)*.5*yur, 0, 0)
    cube((200, 200, 1), mat((110, 80, 50), .9, bump=1, scale=1), (0, 0, -.5), None, 0)
    for _ in range(160):
        x, y = random.uniform(-25, 25), random.uniform(-15, 35)
        konus(.12, 0, random.uniform(.8, 3), mat((70, 135, 60), .8), (x, y, .6), None, (random.uniform(-.3, .3), random.uniform(-.3, .3), 0), 6)
    uylar = []
    for x, y in ((-6, 9), (0, 12), (6, 9), (-10, 3), (10, 4)):
        e = empty((x, y, 0)); shar((2, 2, 2.2), mat((150, 105, 60), .9, bump=1, scale=3), (0, 0, 0), e, sub=3, g=.12)
        shar((.6, .2, .8), mat((255, 190, 90), .4, emit=5), (0, -1.9, .5), e, sub=2); uylar.append(e)
    xor = empty(); xm = mat((95, 90, 100), .7, bump=1, scale=6)
    shar((3, 5, 3), xm, (0, 3, 5.5), xor); shar((1.8, 2, 1.7), xm, (0, -2, 6.5), xor); konus(.35, 1.2, 4, xm, (0, -4.8, 5.5), xor, (math.radians(105), 0, 0))
    for sx in (-.9, .9):
        shar((.45, .2, .45), QIZIL, (sx, -3.6, 7.2), xor, sub=2)
        for y in (0, 5): konus(.6, .8, 5, xm, (sx*2, y, 2.5), xor)
    shar((1.6, 4, 2), QORA, (0, 9, 7), xor)
    til = konus(.22, .1, 1, mat((220, 80, 110), .3, coat=1), (0, 0, 0))
    sardor = chumoli((190, 60, 40), 1.4); ogil = chumoli((230, 130, 60), .8)
    malika = chumoli((150, 40, 110), 2.0)
    toj = empty((0, -.7, 1.7), malika[0]); konus(.28, .36, .25, TILLA, (0, 0, 0), toj)
    for n in range(5): konus(.08, 0, .3, TILLA, (.28*math.cos(n*1.26), .28*math.sin(n*1.26), .25), toj, n=8)
    nayza = empty((.7, -.9, 1.2), malika[0]); konus(.05, .05, 3, TILLA, (0, 0, .5), nayza); konus(.18, 0, .6, TILLA, (0, 0, 2.3), nayza)
    armiya = [chumoli(random.choice([(170, 50, 35), (140, 40, 30), (200, 80, 40)]), .8) for _ in range(48)]
    chiroq('AREA', (-6, -6, 12), 1500, (1, .8, .6), 6)
    def tilga(a, b):
        a, b = Vector(a), Vector(b); d = b - a; korsat(til, True)
        til.location = (a+b)/2; til.scale = (1, 1, d.length); til.rotation_euler = d.to_track_quat('Z', 'Y').to_euler()
    def holat(i, u, t):
        korsat(til, False); korsat(ogil[0], False); korsat(malika[0], False); korsat(nayza, False)
        for c in armiya: korsat(c[0], False)
        for e in uylar: e.rotation_euler = (0, 0, 0)
        xor.location = (0, 22, 0); korsat(xor, True)
        if i == 0:
            xor.location = (0, 40 - 18*sil(u), .3*abs(math.sin(t*5))); qoyc(sardor, -2, 0, 0, math.pi, t)
            kamera((3, -14, 3), (2, -11, 2.5), (0, 20, 5), (0, 18, 5.5), u, 35)
        elif i == 1:
            xor.location = (0, 18, 0); j = min(2, int(u*3)); v = (u*3) % 1; e = uylar[j]
            tilga((0, 12, 5), aralash((0, 12, 5), (e.location.x, e.location.y, 2), sil(v*2) if v < .5 else sil((1-v)*2)))
            for q in range(j+1): uylar[q].rotation_euler = (0, .9*(1 if q < j else sil((v-.4)*3)), 0)
            qoyc(sardor, -3, -3, 0, math.pi, t)
            kamera((-9, -13, 8), (9, -13, 8), (0, 10, 3), (0, 10, 3), u, 35, .08)
        elif i == 2:
            qoyc(sardor, 0, 0, .25*abs(math.sin(t*9)), .2*math.sin(t*6), t)
            for n, c in enumerate(armiya[:30]):
                qoyc(c, -9 + (n % 10)*2 + math.sin(n), 14 - ((t*4 + n*1.7) % 12), 0, 0, t + n, 1)
            kamera((1, -6, 2.6), (.4, -4.5, 2.2), (0, 0, 1.6), (0, 0, 1.7), u, 50, .02)
        elif i == 3:
            qoyc(malika, 0, 0, 0, 0, t); korsat(nayza, True); nayza.location.z = 1.2 + 1.3*sil(u*1.6); xor.location = (0, 45, 0)
            kamera((4, -10, 1.2), (1.5, -8, 1.5), (0, -1, 3), (0, -1, 4.5), u, 40)
        elif i == 4:
            for n, c in enumerate(armiya):
                k = sil(u*1.5 - (n % 12)*.03)
                qoyc(c, aralash((-14 + n*.6,), (-7 + (n % 12)*1.25,), k)[0], 6 - 10*(1-k), (n//12)*1.3*k, 0, t+n, 1-k)
            qoyc(sardor, 0, 1, 0, 0, t)
            kamera((-12, -15, 9), (0, -18, 6), (0, 6, 3), (0, 8, 4), u, 38)
        elif i == 5:
            xor.location = (0, 10 + 14*sil(u*2 - .8), .3*abs(math.sin(t*6)))
            qoyc(sardor, -3, -4, 0, math.pi, t)
            c = aralash((1, 0, 0), (0, xor.location.y - 6, 5), sil(u*2))
            tilga((0, xor.location.y - 6, 5), (c[0], c[1], c[2] + .8)); qoyc(ogil, c[0], c[1], c[2], math.sin(t*9), t, 1)
            kamera((-6, -14, 7), (-4, -16, 6), (0, 2, 3), (0, 12, 4), u, 36, .05)
        else:
            xor.location = (0, 25 + 25*u, 0); qoyc(sardor, 0, 0, 0, math.pi, t); qoyc(malika, 3.5, 1, 0, math.pi, t); korsat(nayza, True)
            kamera((-1, -12, 5), (-1, -16, 8), (1, 10, 3), (1, 12, 3), u, 40)

# ---------- maktab ----------
if K_ == 'maktab':
    korsat(qishloq, False); oy.data.energy = .3; bg.inputs['Color'].default_value = (.02, .02, .03, 1)
    devor = mat((150, 170, 150), .9, bump=.5, scale=7)
    cube((26, 34, .4), mat((135, 95, 60), .35, bump=.4, scale=2), (0, -6, -.2), None, 0)
    cube((26, .5, 14), devor, (0, 9, 7)); cube((.5, 34, 14), devor, (-12, -6, 7)); cube((.5, 34, 14), devor, (12, -6, 7))
    cube((14, .2, 5.5), mat((35, 75, 55), .7), (-3, 8.7, 5.5)); cube((14.6, .15, 6.1), YOG, (-3, 8.85, 5.5))
    yozuv = yoz("30-O'QUVCHI", mat((200, 255, 220), .4, emit=7), (-3, 8.5, 5.6), 2.0)
    cube((3.6, .1, 7.4), mat((1, 1, 2), 1), (8, 8.7, 3.7))
    eshik = empty((6.2, 8.6, 0)); cube((3.6, .2, 7.4), YOG2, (1.8, 0, 3.7), eshik, .08)
    for x in (-6, -1.5, 3):
        for y in (-6, -1):
            cube((2.8, 1.5, .2), YOG, (x, y, 2.3))
            for sx in (-1.2, 1.2): cube((.15, 1.2, 2.3), QORA, (x+sx, y, 1.15))
    az = odam((60, 110, 200), (45, 50, 80), soch=(35, 22, 18), yuz='xafa')
    nusxa = odam((60, 110, 200), (45, 50, 80), teri=(215, 220, 235), soch=(35, 22, 18))
    ustoz = odam((110, 60, 90), (50, 40, 50), soch=(120, 120, 125), yuz='xafa'); ustoz['r'].scale = (1.12,)*3
    bolalar = [odam(c, (50, 55, 70), soch=h) for c, h in (((200, 80, 70), (60, 35, 20)), ((90, 160, 90), (25, 20, 20)), ((220, 170, 60), (90, 50, 25)), ((150, 100, 190), (30, 20, 15)))]
    for sx in (-.2, .2): shar((.1, .05, .1), QIZIL, (sx, -.8, .86), nusxa['head'], sub=2)
    jurnal = empty((0, 3, 2.6)); cube((2.4, 1.7, .2), mat((120, 30, 40), .5), (0, 0, 0), jurnal, .05)
    muqova = empty((-1.2, 0, .15), jurnal); cube((2.4, 1.7, .08), mat((235, 230, 215), .8), (1.2, 0, 0), muqova, .02)
    cube((3.4, 2, 2.4), YOG2, (0, 3, 1.2))
    for x in (-6, 3): chiroq('AREA', (x, -3, 11), 650, (1, .93, .82), 4)
    esh_l = chiroq('AREA', (8, 7.8, 5), 0, (.7, .8, 1), 3)
    def holat(i, u, t):
        korsat(nusxa['r'], False); korsat(jurnal, True); korsat(yozuv, True)
        for n, b in enumerate(bolalar):
            qoy(b, (-6, -1.5, 3, -6)[n], (-4.6, -4.6, -4.6, .4)[n], math.pi, t)
        qoy(ustoz, -3, 3.6, 0, t); qoy(az, 1.5, .8, math.pi, t)
        och = 0 if i < 2 else sil(u*1.2) if i == 2 else 1
        eshik.rotation_euler = (0, 0, -1.9*och); esh_l.data.energy = 500*och; muqova.rotation_euler = (0, 0, 0)
        if i == 0:
            kamera((0, -17, 7), (-3, -4, 6), (-2, 6, 4.5), (-3, 8, 5.5), u, 40)
        elif i == 1:
            muqova.rotation_euler = (0, -2.6*abs(math.sin(u*9)), 0); qoy(ustoz, -2.9, 3.6, .7, t, qollar=(1.1, 1.1), bosh=.3); korsat(az['r'], False)
            kamera((1.5, -4, 8.5), (.8, -2, 7.5), (-.6, 3, 2.8), (-.4, 3, 2.7), u, 50, .02)
        elif i == 2:
            qoy(az, 1.5, .8, math.pi - .9*sil(u*2), t)
            kamera((-4, -10, 6), (1, -5, 5), (7, 8, 4), (8, 9, 4), u, 45)
        elif i == 3:
            qoy(nusxa, 8, 8 - 3*sil(u), 0, t, yur=1 if u < 1 else 0)
            kamera((7, -6, 4.5), (7.8, -1, 4.8), (8, 7, 3.8), (8, 5, 4.3), u, 55)
        elif i == 4:
            qoy(nusxa, 8, 4.5, -.15, t, bosh=.18*sil(u*2))
            kamera((7.9, -.8, 5.2), (7.9, 1.3, 5.1), (8, 4.5, 4.7), (8, 4.5, 4.9), u, 60)
        elif i == 5:
            qoy(nusxa, 2.5, -2, 0, t, qollar=(0, 2.5)); qoy(az, 8, 3, .8, t, qollar=(1.2, 1.2))
            for n, b in enumerate(bolalar):
                x, y = (-1, .8, 4.4, 5.8)[n], (-3, -4.5, -4, -1.5)[n]
                qoy(b, x, y, math.atan2(2.5-x, -(-2-y)), t, qollar=(0, 2.4 if u > .4 else 0))
            kamera((-4, -15, 10), (1, -14, 8), (3, -1, 3), (3, -1, 3), u, 38)
        else:
            qoy(az, -2, -2, -.15, t); qoy(nusxa, 2, -2, .15, t); korsat(jurnal, False)
            kamera((0, -17, 5.5), (0, -13, 5.2), (0, -2, 3.8), (0, -2, 4), u, 45)

def kadr(t):
    random.seed(int(t*FPS)); V_ = T[K_]
    i = max([n for n, (s, _) in enumerate(V_) if t >= s] or [0]); s, d = V_[i]
    holat(i, max(0, min(1, (t-s)/d)), t)
sc.render.engine = 'CYCLES'; cy = sc.cycles
cy.device = 'CPU'; cy.samples = 10; cy.use_denoising = True; cy.max_bounces = 4; cy.diffuse_bounces = 2; cy.glossy_bounces = 2
cy.use_adaptive_sampling = True; cy.adaptive_threshold = .06; sc.render.use_persistent_data = True
sc.render.resolution_x, sc.render.resolution_y = 540, 960
sc.view_settings.view_transform = 'AgX'; sc.view_settings.exposure = .4
sc.render.image_settings.file_format = 'JPEG'; sc.render.image_settings.quality = 92
for i in range(int(sys.argv[2]), int(SEK*FPS), int(sys.argv[3])):
    kadr(i/FPS); sc.render.filepath = os.path.abspath('kadr/%05d.jpg' % i); bpy.ops.render.render(write_still=True)
