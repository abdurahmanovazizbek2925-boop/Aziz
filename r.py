import bpy, math, random, sys, json, os
from mathutils import Vector

D = json.load(open('v.json')); T, KECH, SEK = D['t'], D['kech'], D['sek']
FPS = 24
bpy.ops.wm.read_factory_settings(use_empty=True)
sc = bpy.context.scene
col = sc.collection
random.seed(2)

MAT = {}
def mat(rgb, rough=.55, emit=0):
    k = (rgb, rough, emit)
    if k not in MAT:
        m = bpy.data.materials.new('m'); m.use_nodes = True
        b = m.node_tree.nodes['Principled BSDF']
        lin = tuple((c/255)**2.2 for c in rgb) + (1,)
        b.inputs['Base Color'].default_value = lin
        b.inputs['Roughness'].default_value = rough
        if emit:
            b.inputs['Emission Color'].default_value = lin
            b.inputs['Emission Strength'].default_value = emit
        MAT[k] = m
    return MAT[k]

MESH = {}
def cube(size, m, pos, parent=None, bev=.08, rot=(0, 0, 0)):
    """o'qlar: x - o'ng, y - chuqurlik, z - tepa"""
    k = (size, bev, m.name)
    if k not in MESH:
        x, y, z = (s/2 for s in size)
        v = [(i*x, j*y, l*z) for i in (-1, 1) for j in (-1, 1) for l in (-1, 1)]
        f = [(0,1,3,2), (4,6,7,5), (0,4,5,1), (2,3,7,6), (0,2,6,4), (1,5,7,3)]
        me = bpy.data.meshes.new('c'); me.from_pydata(v, [], f); me.materials.append(m)
        MESH[k] = me
    o = bpy.data.objects.new('o', MESH[k]); col.objects.link(o)
    o.location = pos; o.rotation_euler = rot; o.parent = parent
    b = min(bev, min(size)*.45)
    if b > .005:
        md = o.modifiers.new('b', 'BEVEL'); md.width = b; md.segments = 3
        for p in o.data.polygons: p.use_smooth = True
        md.harden_normals = True
    return o

def empty(pos=(0, 0, 0), parent=None):
    o = bpy.data.objects.new('e', None); col.objects.link(o); o.location = pos; o.parent = parent
    return o

TERI = (255, 204, 77)
def odam(koylak, shim, soch, koz=(25, 22, 30), sumka=False, emit_koz=0):
    r = empty()
    oq, qol = [], []
    for sx in (-.5, .5):
        hip = empty((sx, 0, 2), r); oq.append(hip)
        cube((.94, .98, 1.85), mat(shim), (0, 0, -.93), hip, .09)
        cube((1.0, 1.2, .35), mat((240, 240, 245)), (0, -.08, -1.83), hip, .12)
    cube((2.0, 1.05, 2.0), mat(koylak), (0, 0, 3.0), r, .14)
    for sx in (-1.5, 1.5):
        sh = empty((sx, 0, 3.75), r); qol.append(sh)
        cube((.92, .98, 1.5), mat(koylak), (0, 0, -.52), sh, .12)
        cube((.86, .92, .55), mat(TERI), (0, 0, -1.55), sh, .14)
    head = empty((0, 0, 4.05), r)
    cube((1.45, 1.4, 1.4), mat(TERI, .45), (0, 0, .72), head, .42)
    yuz = empty((0, -.71, .72), head)
    for sx in (-.3, .3):
        cube((.2, .06, .34), mat(koz, .2, emit_koz), (sx, 0, .12), yuz, .09)
        cube((.07, .03, .07), mat((255, 255, 255), .2, 1), (sx+.035, -.035, .2), yuz, .02)
    kulgi = [cube((.14, .05, .09), mat((110, 35, 35)), (i*.13, 0, -.3 + abs(i)**2*.035), yuz, .03) for i in range(-2, 3)]
    hay = cube((.3, .06, .32), mat((110, 35, 35)), (0, 0, -.32), yuz, .13)
    sochlar = empty((0, 0, 0), head)
    cube((1.6, 1.55, .5), mat(soch, .7), (0, .03, 1.42), sochlar, .22)
    cube((1.6, .45, 1.15), mat(soch, .7), (0, .57, .88), sochlar, .2)
    for i in range(4):
        cube((.46, .42, .34), mat(soch, .7), (-.55 + i*.37, -.62, 1.38 + random.uniform(-.05, .1)), sochlar, .14, (0, random.uniform(-.3, .3), 0))
    if sumka:
        cube((1.6, .7, 1.7), mat((210, 50, 60)), (0, .85, 3.0), r, .3)
        for sx in (-.65, .65):
            cube((.22, .12, 1.7), mat((150, 30, 40)), (sx, -.56, 3.15), r, .04)
    return {'r': r, 'oq': oq, 'qol': qol, 'head': head, 'kulgi': kulgi, 'hay': hay, 'soch': sochlar, 'yuz': yuz}

def hamma(o):
    yield o
    for c in o.children: yield from hamma(c)

def korsat(o, k):
    for c in hamma(o):
        c.hide_render = not k

def qoy(p, x, y, yaw, t=0, yur=0, otir=False, ogiz='kulgi'):
    """yaw=0 - kameraga (-y ga) qaragan"""
    p['r'].location = (x, y, -.55 if otir else 0); p['r'].rotation_euler = (0, 0, yaw)
    s = math.sin(t*8.5)*.65*yur
    for i, h in enumerate(p['oq']): h.rotation_euler = (-1.45 if otir else (s if i else -s), 0, 0)
    for i, q in enumerate(p['qol']): q.rotation_euler = (-.6 if otir else (-s if i else s), (.06 if i else -.06), 0)
    p['head'].rotation_euler = (0, 0, 0)
    korsat(p['r'], True)
    for c in p['kulgi']: c.hide_render = ogiz != 'kulgi'
    p['hay'].hide_render = ogiz == 'kulgi'

# ---------- sinf xonasi ----------
for i in range(16):
    for j in range(8):
        c = random.choice([(178, 118, 74), (164, 106, 66), (190, 130, 82)])
        cube((1.97, 5.95, .3), mat(c, .28), (-15 + i*2, -30 + j*6 + (i % 2)*3, -.15), None, .03)
devor, tagi = mat((150, 135, 215), .8), mat((95, 75, 160), .7)
# orqa devor (eshik uchun chapda ochiq joy)
cube((3.5, .6, 22), devor, (-14.25, 14, 11)); cube((23, .6, 22), devor, (4.5, 14, 11)); cube((5.5, .6, 13), devor, (-9.75, 14, 15.5))
cube((23, .75, 1.2), tagi, (4.5, 14, .6)); cube((3.5, .75, 1.2), tagi, (-14.25, 14, .6))
cube((7, .3, 9), mat((255, 236, 190), .9, 2.2), (-9.75, 15.6, 4.5))          # koridor nuri
for x in (-12.6, -6.9):
    cube((.45, .9, 9.2), mat((240, 225, 200)), (x, 13.9, 4.6))
cube((6.2, .9, .45), mat((240, 225, 200)), (-9.75, 13.9, 9.2))
eshik = empty((-12.4, 13.6, 0))
cube((5.3, .3, 8.9), mat((165, 90, 55), .35), (2.65, 0, 4.45), eshik, .1)
for z in (2.4, 6.4):
    cube((3.8, .12, 2.8), mat((135, 70, 42), .35), (2.65, -.18, z), eshik, .12)
cube((.35, .35, .35), mat((255, 205, 60), .15), (4.7, -.35, 4.3), eshik, .17)
qulf = cube((1.1, .3, 1.0), mat((255, 190, 40), .2, 3), (4.4, -.45, 3.2), eshik, .15)
qulf2 = cube((.7, .2, .7), mat((255, 190, 40), .2, 3), (4.4, -.42, 3.85), eshik, .3)
# yon devorlar va derazalar
oynalar = mat((165, 215, 255), .5, 2.5)
for sx in (-16.3, 16.3):
    cube((.6, 46, 22), devor, (sx, -9, 11))
    for y in (-10, 0, 8):
        cube((.3, 5.2, 6), oynalar, (sx*.978, y, 7), None, .05)
        for dy, h, w, z in ((0, 6.3, .25, 7), (-2.75, 6.3, .35, 7), (2.75, 6.3, .35, 7), (0, .3, 5.8, 10.1), (0, .25, 5.8, 7), (0, .5, 6.2, 3.8)):
            cube((.5, w, h), mat((245, 240, 250)), (sx*.97, y+dy, z), None, .06)
# doska
cube((14.6, .35, 6.4), mat((150, 98, 60), .4), (2.5, 13.55, 6), None, .15)
cube((13.8, .2, 5.6), mat((38, 100, 80), .65), (2.5, 13.35, 6))
for row, z in enumerate((7.7, 6.6, 5.5)):
    x = -3.6
    while x < 4.5 + row:
        w = random.uniform(.25, .9); cube((w, .05, .14), mat((225, 238, 232), .9, .35), (x + w/2, 13.22, z), None, .02); x += w + .25
# soat
def disk(r, d, m, pos):
    bpy.ops.mesh.primitive_cylinder_add(vertices=48, radius=r, depth=d, location=pos, rotation=(math.pi/2, 0, 0))
    o = bpy.context.object; o.data.materials.append(m); return o
disk(1.65, .4, mat((245, 190, 55), .2), (2.5, 13.45, 11.3)); disk(1.38, .45, mat((255, 250, 235), .5, .35), (2.5, 13.42, 11.3))
mil = []
for w, l in ((.11, 1.15), (.17, .75)):
    e = empty((2.5, 13.1, 11.3)); cube((w, .08, l), mat((30, 20, 40)), (0, 0, l/2 - .1), e, .03); mil.append(e)
def parta(x, y, pa=True):
    cube((3.6, 2.0, .25), mat((205, 140, 85), .3), (x, y, 2.35), None, .1)
    for sx in (-1.55, 1.55):
        for sy in (-.75, .75):
            cube((.2, .2, 2.3), mat((75, 70, 110), .25), (x+sx, y+sy, 1.15), None, .08)
    cube((2.0, 1.6, .22), mat((70, 110, 200), .35), (x, y+1.9, 1.25), None, .1)
    cube((2.0, .22, 1.8), mat((70, 110, 200), .35), (x, y+2.75, 2.3), None, .1)
    for sx in (-.8, .8):
        cube((.18, .18, 1.2), mat((75, 70, 110)), (x+sx, y+2.0, .6), None, .06)
    if pa:
        r = random.choice([(235, 80, 90), (80, 190, 120), (250, 190, 60)])
        cube((1.0, .7, .12), mat(r), (x+.6, y, 2.56), None, .04, (0, 0, random.uniform(-.3, .3)))
        cube((.8, .55, .05), mat((250, 250, 245)), (x-.6, y+.1, 2.5), None, .02, (0, 0, random.uniform(-.3, .3)))
JOY = [(-6, -4), (0, -4), (6, -4), (-6, 3.5), (0, 3.5), (6, 3.5)]
for x, y in JOY: parta(x, y)
cube((5.5, 2.2, 3), mat((140, 85, 55), .35), (9.5, 10.5, 1.5), None, .15)
cube((.8, .8, .8), mat((70, 200, 120)), (8, 10.3, 3.9), None, .4); cube((.6, .6, .7), mat((200, 100, 60)), (8, 10.3, 3.3))
bayroq = [(255, 90, 100), (255, 200, 60), (90, 200, 255), (130, 220, 130)]
for i in range(30):
    cube((.6, .1, .75), mat(bayroq[i % 4], .6), (-14.5 + i, 13.6, 13.1 - .35*math.sin(i/29*math.pi*3)**2), None, .05, (0, math.pi/4, 0))

# ---------- qahramonlar ----------
aziz = odam((40, 130, 240), (45, 55, 95), (55, 32, 22), sumka=True)
ustoz = odam((200, 60, 100), (55, 55, 70), (110, 110, 120))
for x in (-.3, .3):
    for dx, dz, w, h in ((0, .33, .46, .06), (0, -.09, .46, .06), (-.23, .12, .06, .46), (.23, .12, .06, .46)):
        cube((w, .05, h), mat((30, 30, 35)), (x+dx, -.05, dz), ustoz['yuz'], .015)
# kapyushonli bola - yuzi Azizbekniki
sirli = odam((75, 35, 125), (28, 24, 45), (55, 32, 22), koz=(175, 70, 255), emit_koz=6)
kap = empty((0, 0, 0), sirli['head']); km = mat((75, 35, 125), .75)
cube((1.95, 1.85, .4), km, (0, .05, 1.62), kap, .18); cube((1.95, .4, 1.7), km, (0, .82, .75), kap, .18)
for sx in (-.88, .88): cube((.28, 1.75, 1.75), km, (sx, .05, .72), kap, .13)
parda = cube((1.5, .1, 1.3), mat((8, 4, 16), 1), (0, -.76, .72), kap, .04)
porloq = [cube((.24, .05, .1), mat((190, 100, 255), .3, 12), (sx, -.84, .86), kap, .04) for sx in (-.3, .3)]
sinfdosh = []
for i, (c, s) in enumerate((((60, 180, 110), (30, 25, 25)), ((245, 150, 45), (150, 80, 30)), ((235, 90, 150), (45, 25, 20)), ((60, 190, 200), (235, 200, 90)), ((230, 70, 60), (25, 25, 30)))):
    sinfdosh.append(odam(c, (60, 65, 90), s))

# ---------- chiroqlar va kamera ----------
def chiroq(tur, pos, kuch, rang, olcham=1, rot=(0, 0, 0)):
    l = bpy.data.lights.new('l', tur); l.energy = kuch; l.color = rang
    if tur == 'AREA': l.size = olcham
    if tur == 'SUN': l.angle = .1
    o = bpy.data.objects.new('l', l); col.objects.link(o); o.location = pos; o.rotation_euler = rot
    return o
shift = [chiroq('AREA', (x, y, 13.5), 1100, (1, .95, .87), 4) for x in (-6, 6) for y in (-7, 5)]
quyosh = chiroq('SUN', (0, 0, 20), 2.2, (1, .85, .62), rot=(.75, .65, 0))
oy = chiroq('AREA', (-14, -4, 10), 1400, (.3, .35, 1), 7, (0, -math.pi/2, 0))
binaf = chiroq('AREA', (12, 4, 9), 900, (.7, .2, 1), 4, (0, math.pi/2, 0))
old = chiroq('AREA', (3, -10, 8), 500, (1, .9, .9), 5, (math.radians(70), 0, .25))
w = bpy.data.worlds.new('w'); sc.world = w; w.use_nodes = True
bg = w.node_tree.nodes['Background']
cam = bpy.data.objects.new('cam', bpy.data.cameras.new('cam')); col.objects.link(cam); sc.camera = cam

def silliq(u):
    u = max(0, min(1, u)); return u*u*(3 - 2*u)
def kamera(a, b, la, lb, u, lens=35, fokus=True):
    u = silliq(u)
    p = Vector(a).lerp(Vector(b), u); l = Vector(la).lerp(Vector(lb), u)
    cam.location = p; cam.rotation_euler = (l - p).to_track_quat('-Z', 'Y').to_euler()
    c = cam.data; c.lens = lens
    c.dof.use_dof = fokus; c.dof.focus_distance = (l - p).length; c.dof.aperture_fstop = .5

daftar = cube((1.7, .2, 1.2), mat((190, 40, 55), .4), (0, -1.15, 2.9), ustoz['r'], .06)
cube((1.4, .05, .9), mat((250, 248, 235)), (0, -.13, 0), daftar, .02)
zarra = []
for i in range(46):
    s = random.uniform(.1, .26)
    zarra.append((cube((s, s, s), mat((165, 60, 255), .3, 2.2), (0, 0, -20), None, .02), random.random(), random.uniform(-1, 1), random.uniform(-1, 1)))

def holat(a):
    tun = a >= T[8]
    for p in [aziz, ustoz, sirli] + sinfdosh: korsat(p['r'], False)
    qulf.hide_render = qulf2.hide_render = True
    for z in zarra: z[0].hide_render = True
    mil[0].rotation_euler = (0, 2.2 - max(0, a - T[8])*7, 0); mil[1].rotation_euler = (0, 1.2, 0)
    yon = 0.0 if tun else 1.0
    if T[8] <= a < T[8] + 1: yon = 1.0 if int(a*14) % 2 else 0.0
    for l in shift: l.data.energy = 1100*yon
    quyosh.data.energy = 2.2 if not tun else 0
    old.data.energy = 500 if not tun else 300
    oy.data.energy = 1500 if tun else 0; binaf.data.energy = 1100 if tun else 0
    bg.inputs['Color'].default_value = (.5, .55, .8, 1) if not tun else (.03, .015, .1, 1)
    bg.inputs['Strength'].default_value = .55
    e = oynalar.node_tree.nodes['Principled BSDF']
    e.inputs['Emission Color'].default_value = (.35, .65, 1, 1) if not tun else (.03, .02, .25, 1)
    ochiq = 0.0
    def sinf(qara=None, chayqa=False):
        for i, p in enumerate(sinfdosh):
            x, y = JOY[i]
            qoy(p, x, y + 1.7, 0, otir=True)
            if qara:
                burchak = math.atan2(qara[0] - x, -(qara[1] - y - 1.7))
                p['head'].rotation_euler = (0, 0, max(-1.4, min(1.4, burchak))*silliq((a - 0)/1.6))
            if chayqa:
                p['head'].rotation_euler = (0, 0, .55*math.sin(a*6 + i*1.3))
    if a < T[1]:                      # sinfga kirib keladi
        ochiq = silliq((a + .5)/.9)
        u = max(0, min(1, (a - .2)/3.0))
        x, y = -9.75 + u*.5, 16 - u*15
        qoy(aziz, x, y, .04, a, yur=1 if 0 < u < 1 else 0)
        sinf()
        qoy(ustoz, 10, 8, -.5)
        kamera((-12.5, -13, 9), (-11, -8, 7), (-9, 9, 3.6), (-9, 4, 3.8), a/3.5, 40, False)
    elif a < T[2]:                    # ustoz jurnal ochadi
        qoy(ustoz, -2.5, 8.5, .45)
        for q in ustoz['qol']: q.rotation_euler = (-1.0, 0, 0)
        sinf()
        korsat(sinfdosh[4]['r'], False); korsat(sinfdosh[3]['r'], False)
        kamera((10, -2, 8), (6, 2, 6.8), (-.6, 5.5, 3.8), (-2, 7.5, 4), (a - T[1])/2.8, 45)
    elif a < T[5]:                    # "men shu yerdaman"
        qoy(aziz, 0, -7.5, 0, a, ogiz='hay')
        aziz['qol'][1].rotation_euler = (-2.7, .25*math.sin(a*11), 0)
        aziz['head'].rotation_euler = (0, .08*math.sin(a*5), 0)
        kamera((0, -19.7, 6.5), (0, -16.7, 5.8), (0, -7.5, 3.9), (0, -7.5, 4.2), (a - T[4])/2.3, 46)
    elif a < T[6]:                    # "sen kimsan?"
        qoy(ustoz, -2.5, 8.5, .45, ogiz='hay')
        ustoz['qol'][1].rotation_euler = (-1.5, .1, 0)
        kamera((3, -2, 7.5), (.8, 1.5, 6.6), (-2.5, 8.5, 4.3), (-2.5, 8.5, 4.5), (a - T[5])/3.0, 52)
    elif a < T[7]:                    # hech kim tanimaydi
        sinf(chayqa=True)
        qoy(aziz, 2.8, -6.5, math.pi - .4, a, ogiz='hay')
        kamera((-4, -19, 10), (-1.5, -16, 8.5), (-.5, -.5, 3.2), (0, -.5, 3.4), (a - T[6])/2.3, 42)
    elif a < T[8]:                    # partamda kapyushonli
        qoy(sirli, 6, 5.4, -.15, otir=True)
        qoy(aziz, 1.5, -1.5, math.pi - .5, a)
        sinf()
        korsat(sinfdosh[4]['r'], False)
        kamera((-3, -12, 9), (3.2, -4, 6.5), (3, 4, 3.5), (6, 4.5, 4.2), (a - T[7])/2.9, 42)
    elif a < T[9]:                    # "endi Azizbek menman"
        qoy(sirli, -3, -.5, 0)
        sirli['head'].rotation_euler = (0, .12*silliq((a - T[8] - 1.8)/.6), 0)
        kamera((-3, -9, 5.2), (-3, -6.8, 4.9), (-3, -.5, 4.5), (-3, -.5, 4.7), (a - T[8])/3.7, 60)
    elif a < T[10]:                   # qo'llar yo'qoladi
        u = (a - T[9])/(T[10] - T[9])
        qoy(aziz, 0, -7.5, 0, a, ogiz='hay')
        for i, q in enumerate(aziz['qol']):
            q.rotation_euler = (-1.25, (.35 if i else -.35), 0)
            parts = [c for c in q.children]
            if u > .2: parts[1].hide_render = True
            if u > .62: parts[0].hide_render = True
        aziz['head'].rotation_euler = (.18, .06*math.sin(a*9), 0)
        for j, (o, f, dx, dz) in enumerate(zarra):
            k = u*2.2 - .35 - f
            if k <= 0: continue
            sx = 1.6 if j % 2 else -1.6
            o.hide_render = False
            o.location = (sx + dx*1.6*k + (.3 if sx > 0 else -.3)*k, -8.9 + dz*k, 3.2 + dz*.4 + 2.6*k)
            o.rotation_euler = (k*3, k*2, 0)
        kamera((0, -19.7, 6), (0, -17.2, 5.6), (0, -7.5, 3.6), (0, -7.5, 3.9), u, 46)
    else:                             # ikkovi
        qoy(sirli, 1.8, -.5, -1.05); qoy(aziz, -1.8, -.5, 1.05, ogiz='hay')
        for q in aziz['qol']:
            for c in q.children: c.hide_render = True
        kamera((0, -15, 6.5), (0, -11.5, 5.5), (0, -.5, 3.6), (0, -.5, 3.9), (a - T[10])/3.0, 42)
    eshik.rotation_euler = (0, 0, 1.65*ochiq)
    k = silliq((a - T[8] - .4)/1.2) if a >= T[8] else 0
    for o in hamma(kap):
        o.hide_render = sirli['r'].hide_render or k >= .97
    kap.location = (0, 1.3*k, -.5*k + 1.6*math.sin(math.pi*k)*.5); kap.rotation_euler = (-1.0*k, 0, 0)
    for o in porloq: o.hide_render = o.hide_render or k > .05
    parda.hide_render = parda.hide_render or k > .15
    for o in hamma(sirli['soch']): o.hide_render = sirli['r'].hide_render or k < .15
    if k < .15:
        for o in hamma(sirli['yuz']): o.hide_render = True

sc.render.engine = 'CYCLES'
cy = sc.cycles
cy.device = 'CPU'; cy.samples = int(os.environ.get('N', 20)); cy.use_denoising = True
cy.max_bounces = 4; cy.diffuse_bounces = 2; cy.glossy_bounces = 2; cy.use_adaptive_sampling = True; cy.adaptive_threshold = .04
sc.render.use_persistent_data = True
sc.render.resolution_x, sc.render.resolution_y = 720, 1280
sc.view_settings.view_transform = 'Standard'
sc.view_settings.look = 'None'
sc.view_settings.exposure = -.15
sc.render.image_settings.file_format = 'JPEG'; sc.render.image_settings.quality = 93

def render(i):
    t = i/FPS; a = max(0, t - KECH)
    if T[2] <= a < T[4]: return          # jurnal 2D chiziladi
    holat(a)
    sc.render.filepath = os.path.abspath('kadr/%05d.jpg' % i)
    bpy.ops.render.render(write_still=True)

if __name__ == '__main__':
    arg = sys.argv[1]
    if arg == 'sinov':
        ff = [int((float(x) + KECH)*FPS) for x in sys.argv[2:]]
    else:
        ff = range(int(arg), int(SEK*FPS), int(sys.argv[2]))
    for i in ff: render(i)
