import bpy, bmesh, math, random, sys, os, json
from mathutils import Vector, noise

FPS = 24
bpy.ops.wm.read_factory_settings(use_empty=True)
sc = bpy.context.scene; col = sc.collection
random.seed(5)

MAT = {}
def mat(rgb, rough=.45, metal=0.0, emit=0.0, coat=0.0, trans=0.0, bump=0.0, scale=8):
    key = (rgb, rough, metal, emit, coat, trans, bump, scale)
    if key not in MAT:
        m = bpy.data.materials.new('m'); m.use_nodes = True
        nt = m.node_tree; b = nt.nodes['Principled BSDF']
        lin = tuple((c/255)**2.2 for c in rgb) + (1,)
        b.inputs['Base Color'].default_value = lin
        b.inputs['Roughness'].default_value = rough
        b.inputs['Metallic'].default_value = metal
        b.inputs['Coat Weight'].default_value = coat
        b.inputs['Transmission Weight'].default_value = trans
        if emit:
            b.inputs['Emission Color'].default_value = lin
            b.inputs['Emission Strength'].default_value = emit
        if bump:
            tc = nt.nodes.new('ShaderNodeTexCoord')
            n = nt.nodes.new('ShaderNodeTexNoise'); n.inputs['Scale'].default_value = scale; n.inputs['Detail'].default_value = 8
            bp = nt.nodes.new('ShaderNodeBump'); bp.inputs['Strength'].default_value = bump; bp.inputs['Distance'].default_value = .2
            nt.links.new(tc.outputs['Object'], n.inputs['Vector'])
            nt.links.new(n.outputs['Fac'], bp.inputs['Height'])
            nt.links.new(bp.outputs['Normal'], b.inputs['Normal'])
        MAT[key] = m
    return MAT[key]

def obj(me, pos=(0,0,0), parent=None, rot=(0,0,0)):
    o = bpy.data.objects.new('o', me); col.objects.link(o)
    o.location = pos; o.rotation_euler = rot; o.parent = parent
    return o
def empty(pos=(0,0,0), parent=None):
    o = bpy.data.objects.new('e', None); col.objects.link(o); o.location = pos; o.parent = parent
    return o
def cube(size, m, pos, parent=None, bev=.08, rot=(0,0,0)):
    x, y, z = (s/2 for s in size)
    v = [(i*x, j*y, l*z) for i in (-1,1) for j in (-1,1) for l in (-1,1)]
    f = [(0,1,3,2), (4,6,7,5), (0,4,5,1), (2,3,7,6), (0,2,6,4), (1,5,7,3)]
    me = bpy.data.meshes.new('c'); me.from_pydata(v, [], f); me.materials.append(m)
    o = obj(me, pos, parent, rot)
    b = min(bev, min(size)*.45)
    if b > .005:
        md = o.modifiers.new('b', 'BEVEL'); md.width = b; md.segments = 3
        for p in me.polygons: p.use_smooth = True
        md.harden_normals = True
    return o
def shar(s, m, pos, parent=None, rot=(0,0,0), tuxum=0.0, g=0.0, sub=4, smooth=True):
    bm = bmesh.new(); bmesh.ops.create_icosphere(bm, subdivisions=sub, radius=1)
    for v in bm.verts:
        if tuxum:
            k = 1 - tuxum*max(0, v.co.z); v.co.x *= k; v.co.y *= k
        if g: v.co *= 1 + g*noise.noise(v.co*2.2)
        v.co.x *= s[0]; v.co.y *= s[1]; v.co.z *= s[2]
    for f in bm.faces: f.smooth = smooth
    me = bpy.data.meshes.new('s'); bm.to_mesh(me); bm.free(); me.materials.append(m)
    return obj(me, pos, parent, rot)
def konus(r1, r2, h, m, pos, parent=None, rot=(0,0,0), n=32):
    bm = bmesh.new(); bmesh.ops.create_cone(bm, cap_ends=True, segments=n, radius1=r1, radius2=r2, depth=h)
    me = bpy.data.meshes.new('k'); bm.to_mesh(me); bm.free(); me.materials.append(m)
    return obj(me, pos, parent, rot)
def hamma(o):
    yield o
    for c in o.children: yield from hamma(c)
def korsat(o, k):
    for c in hamma(o): c.hide_render = not k

TILLA = mat((255, 196, 60), .18, 1.0)
def odam(koylak, shim, teri=(255, 204, 120), soch=None, yuz='kulgi'):
    r = empty(); oq, qol = [], []
    km, sm, tm = mat(koylak, .35, coat=.5), mat(shim, .6, bump=.25, scale=30), mat(teri, .4, coat=.2)
    for sx in (-.5, .5):
        hip = empty((sx, 0, 2), r); oq.append(hip)
        cube((.94, .98, 1.85), sm, (0, 0, -.93), hip, .12)
        cube((1.0, 1.25, .38), mat((60, 40, 30), .25, coat=.8), (0, -.1, -1.82), hip, .14)
    cube((2.0, 1.05, 2.0), km, (0, 0, 3.0), r, .16)
    cube((2.04, 1.09, .25), mat((70, 45, 30), .3), (0, 0, 2.12), r, .08)
    cube((.4, .12, .3), TILLA, (0, -.56, 2.12), r, .05)
    for sx in (-1.5, 1.5):
        sh = empty((sx, 0, 3.75), r); qol.append(sh)
        cube((.92, .98, 1.5), km, (0, 0, -.52), sh, .14)
        cube((.86, .92, .55), tm, (0, 0, -1.55), sh, .18)
    head = empty((0, 0, 4.05), r)
    cube((1.5, 1.42, 1.42), tm, (0, 0, .73), head, .55)
    y = -.72
    for sx in (-.3, .3):
        shar((.13, .06, .18), mat((25, 18, 30), .08, coat=1), (sx, y, .86), head)
        shar((.04, .02, .04), mat((255, 255, 255), .2, emit=2), (sx+.045, y-.06, .93), head)
    qm = mat((110, 30, 40), .4)
    if yuz == 'kulgi':
        for i in range(-3, 4): shar((.06, .04, .05), qm, (i*.085, y, .43 + i*i*.014), head)
    else:
        for i in range(-3, 4): shar((.06, .04, .05), qm, (i*.085, y, .5 - i*i*.012), head)
    if soch:
        h = mat(soch, .55, bump=.6, scale=14)
        cube((1.62, 1.55, .5), h, (0, .03, 1.45), head, .24)
        cube((1.62, .45, 1.1), h, (0, .57, .92), head, .2)
        for i in range(5):
            shar((.25, .25, .2), h, (-.6+i*.3, -.6, 1.45+random.uniform(-.04, .1)), head)
    return {'r': r, 'oq': oq, 'qol': qol, 'head': head}

def qoy(p, x, y, yaw, t, qollar=(0, 0), tebran=0):
    p['r'].location = (x, y, .06*abs(math.sin(t*4))*tebran); p['r'].rotation_euler = (0, 0, yaw)
    for i, q in enumerate(p['qol']):
        q.rotation_euler = (-qollar[i], (-.08 if i == 0 else .08), 0)
    p['head'].rotation_euler = (0, .05*math.sin(t*3)*tebran, 0)
    korsat(p['r'], True)


YOG = mat((140, 90, 55), .55, bump=.5, scale=3)
YOG2 = mat((90, 60, 45), .6, bump=.5, scale=3)
NUR = mat((255, 190, 90), .4, emit=6)

def qoy(p, x, y, yaw, t=0, qollar=(0, 0), yur=0, z=0, bosh=0):
    p['r'].location = (x, y, z); p['r'].rotation_euler = (0, 0, yaw)
    s = math.sin(t*7)*.55*yur
    for i, h in enumerate(p['oq']): h.rotation_euler = (s if i else -s, 0, 0)
    for i, q in enumerate(p['qol']): q.rotation_euler = (-qollar[i] + (-s if i else s), (-.08 if i == 0 else .08), 0)
    p['head'].rotation_euler = (bosh, 0, 0)
    korsat(p['r'], True)

# ===== qishloq =====
qishloq = empty()
cube((90, 90, 1), mat((75, 125, 65), .9, bump=.8, scale=1.5), (0, 0, -.5), qishloq, 0)
for j in range(-14, 16):
    for i in range(-2, 3):
        cube((1.2, 1.2, .14), mat(random.choice([(150, 130, 110), (125, 110, 95), (165, 145, 125)]), .75, bump=.6, scale=5),
             (i*1.3 + random.uniform(-.15, .15), j*1.3, 0), qishloq, .1)
def uy(x, y, s=1.0, yaw=0):
    r = empty((x, y, 0), qishloq); r.scale = (s,)*3; r.rotation_euler = (0, 0, yaw)
    cube((7, 5, 5), mat(random.choice([(225, 200, 165), (205, 170, 140), (185, 190, 200)]), .85, bump=.7, scale=6), (0, 0, 2.5), r, .1)
    for sx in (-1, 1):
        cube((4.6, 5.8, .35), mat((150, 60, 50), .55, bump=.9, scale=9), (sx*1.9, 0, 6.2), r, .08, (0, sx*.6, 0))
    for sx in (-2, 2):
        cube((1.3, .1, 1.5), NUR, (sx, -2.53, 3), r, .03)
        cube((.1, .14, 1.6), YOG2, (sx, -2.55, 3), r, .02); cube((1.4, .14, .1), YOG2, (sx, -2.55, 3), r, .02)
    cube((1.4, .16, 3), YOG, (0, -2.54, 1.5), r, .06)
for x, y, s, yaw in ((-10, 6, 1, .35), (10, 8, 1.05, -.35), (-11, 17, .9, .2), (11, 19, .9, -.25), (0, 27, 1, 0), (-13, -5, .9, .9), (13, -3, .9, -.9)):
    uy(x, y, s, yaw)
def daraxt(x, y, s, par):
    konus(.45*s, .35*s, 3.5*s, YOG2, (x, y, 1.75*s), par)
    for dx, dz, r in ((0, 4.8, 2.0), (-1.2, 3.8, 1.3), (1.2, 4.0, 1.4)):
        shar((r*s, r*s, r*s*.9), mat((45, 100, 60), .8, bump=1, scale=3), (x+dx*s, y, dz*s), par, g=.18, sub=3)
for x, y, s in ((-17, 2, 1.2), (18, 3, 1.3), (-6, 33, 1.5), (7, 34, 1.3), (-18, 24, 1.4), (19, 26, 1.2), (-6, 12, .8)):
    daraxt(x, y, s, qishloq)
for x, y in ((-3.6, -2), (3.6, 5), (-3.6, 13)):
    konus(.12, .12, 4.5, YOG2, (x, y, 2.25), qishloq); shar((.4, .4, .5), mat((255, 180, 70), .3, emit=10), (x, y, 4.8), qishloq)
for i in range(9):   # tog'lar
    x = -60 + i*15 + random.uniform(-4, 4); h = random.uniform(18, 32)
    konus(13, .5, h, mat((60, 70, 105), .9, bump=1, scale=.5), (x, 55 + random.uniform(-5, 8), h/2 - 1), qishloq, n=9)
kursi = cube((3, 1.6, .4), YOG, (2.2, -1, 1.55), qishloq, .1)
for sx in (-1.2, 1.2): cube((.3, 1.3, 1.4), YOG2, (2.2+sx, -1, .7), qishloq, .06)

# ===== xona =====
xona = empty((100, 0, 0))
cube((24, 20, .4), mat((130, 85, 55), .4, bump=.4, scale=2), (0, 0, -.2), xona, 0)
devor = mat((160, 130, 110), .9, bump=.8, scale=7)
cube((24, .5, 14), devor, (0, 6, 7), xona); cube((.5, 20, 14), devor, (-10, -4, 7), xona)
cube((5, .15, 4.5), mat((30, 45, 95), .1, emit=1.6), (4.5, 5.7, 6), xona)
shar((.6, .06, .6), mat((230, 235, 255), .3, emit=7), (5.6, 5.55, 7.2), xona)
for dx, dz, w_, h_ in ((0, 0, .2, 4.8), (0, 0, 5.2, .2), (0, 2.35, 5.4, .3), (0, -2.35, 5.4, .3), (-2.6, 0, .3, 5), (2.6, 0, .3, 5)):
    cube((w_, .25, h_), YOG, (4.5+dx, 5.6, 6+dz), xona, .05)
cube((9, 4, 1.0), YOG2, (-1.5, 1.5, 1.0), xona, .15)
cube((8.6, 3.8, .6), mat((225, 225, 215), .85, bump=.5, scale=8), (-1.5, 1.5, 1.8), xona, .25)
cube((5.4, 3.9, .7), mat((150, 45, 55), .8, bump=.9, scale=10), (.1, 1.45, 2.3), xona, .3)
cube((1.7, 3.0, .8), mat((245, 240, 225), .8, bump=.4, scale=8), (-4.8, 1.5, 2.4), xona, .35)
cube((.5, 4.4, 3.5), YOG, (-6.1, 1.5, 1.75), xona, .15)
cube((2, 2, 2.2), YOG, (-7.8, 1, 1.1), xona, .1)
konus(.45, .3, .8, mat((190, 150, 80), .3, 1), (-7.8, 1, 2.6), xona)
shar((.22, .22, .42), mat((255, 170, 60), .3, emit=25), (-7.8, 1, 3.4), xona)

# ===== qahramonlar =====
dada = odam((70, 85, 110), (55, 50, 45), teri=(225, 170, 120), soch=(185, 185, 190))
kas = odam((225, 225, 215), (80, 80, 90), teri=(225, 175, 135), soch=(185, 185, 190), yuz='xafa')
ogil = odam((60, 130, 215), (50, 55, 80), soch=(50, 32, 24))
anvar = odam((230, 170, 50), (80, 100, 70), soch=(70, 45, 25))
kishi = [odam(c, (60, 55, 70), soch=s, yuz='xafa') for c, s in (((165, 70, 80), (40, 30, 30)), ((90, 140, 95), (120, 120, 125)), ((140, 100, 170), (60, 35, 20)))]
for h in (dada, kas):
    om = mat((215, 215, 220), .8, bump=1, scale=14)
    for dx in (-.25, 0, .25): shar((.24, .16, .14), om, (dx, -.72, .3), h['head'], sub=3)
def hushtak(par, pos):
    r = empty(pos, par); m = mat((185, 125, 65), .4, coat=.5, bump=.4, scale=6)
    konus(.17, .17, 1.0, m, (0, 0, 0), r, (math.pi/2, 0, 0)); shar((.25, .2, .25), m, (0, -.45, 0), r, sub=3)
    konus(.19, .19, .12, mat((255, 196, 60), .2, 1), (0, .35, 0), r)
    return r
h_dada = hushtak(dada['head'], (.05, -1.1, .4))
h_ogil = hushtak(ogil['head'], (.05, -1.1, .4))
h_sovga = hushtak(None, (0, 0, -20)); h_sovga.scale = (1.4,)*3
notalar = []
for i in range(14):
    r = empty()
    m = mat(random.choice([(255, 210, 80), (255, 240, 170), (140, 220, 255)]), .4, emit=8)
    shar((.22, .12, .16), m, (0, 0, 0), r, (0, -.35, 0), sub=3); cube((.06, .06, .65), m, (.19, 0, .33), r, .01); cube((.3, .06, .1), m, (.32, 0, .62), r, .01, (0, .3, 0))
    notalar.append(r)
def kuy(t, bosh, yon, soni=14, rang=1.0):
    for i, n in enumerate(notalar[:soni]):
        k = (t*.45 + i/soni) % 1
        korsat(n, True)
        n.location = Vector(bosh) + Vector((yon*k*3.5 + .5*math.sin(k*9+i), -.3, k*3.5))
        n.scale = (rang*(.5 + .7*math.sin(math.pi*k)),)*3; n.rotation_euler = (0, .25*math.sin(t*3+i), 0)

def chiroq(tur, pos, kuch, rang, olcham=1.0, nishon=(0, 0, 2)):
    l = bpy.data.lights.new('l', tur); l.energy = kuch; l.color = rang
    if tur == 'AREA': l.size = olcham
    if tur == 'SUN': l.angle = .1
    o = bpy.data.objects.new('l', l); col.objects.link(o); o.location = pos
    if tur == 'AREA': o.rotation_euler = (Vector(nishon)-Vector(pos)).to_track_quat('-Z', 'Y').to_euler()
    return o
quyosh = chiroq('SUN', (0, 0, 20), 2.5, (1, .6, .35))
old = chiroq('AREA', (-6, -12, 8), 700, (1, .8, .65), 6)
orqa = chiroq('AREA', (9, 8, 10), 1500, (.4, .55, 1), 5)
sham = chiroq('POINT', (92.4, .2, 4), 500, (1, .55, .2))
oyna = chiroq('AREA', (107, -2, 9), 500, (.35, .5, 1), 4, (99, 1, 2))
w = bpy.data.worlds.new('w'); sc.world = w; w.use_nodes = True
nt = w.node_tree; bg = nt.nodes['Background']
tc = nt.nodes.new('ShaderNodeTexCoord'); sep = nt.nodes.new('ShaderNodeSeparateXYZ'); ramp = nt.nodes.new('ShaderNodeValToRGB')
nt.links.new(tc.outputs['Generated'], sep.inputs[0]); nt.links.new(sep.outputs['Z'], ramp.inputs['Fac'])
nt.links.new(ramp.outputs['Color'], bg.inputs['Color'])
el = ramp.color_ramp.elements; el[0].position = 0; el[1].position = .5
yulduz = []
for i in range(90):
    p = Vector((random.uniform(-90, 90), 90, random.uniform(20, 90)))
    yulduz.append(shar((.18,)*3, mat((255, 255, 255), .5, emit=4), p, sub=1))
oy = shar((3.5,)*3, mat((235, 240, 255), .6, emit=3, bump=.5, scale=2), (-17, 85, 45), sub=4)

def osmon(tur):
    past, baland, kuch = {'oqshom': ((1, .42, .18, 1), (.1, .08, .3, 1), .8), 'tun': ((.05, .09, .2, 1), (.006, .01, .05, 1), 1.0),
                          'tuman': ((.3, .35, .42, 1), (.08, .11, .18, 1), 1.0)}[tur]
    el[0].color = past; el[1].color = baland; bg.inputs['Strength'].default_value = kuch
    kun = tur == 'oqshom'
    for o in yulduz + [oy]: o.hide_render = tur != 'tun'
    quyosh.data.energy = 3.0 if kun else 1.1
    quyosh.data.color = (1, .55, .3) if kun else (.4, .55, 1)
    quyosh.rotation_euler = (math.radians(65), 0, math.radians(-50)) if kun else (math.radians(45), 0, math.radians(30))
    old.data.energy = 600 if kun else 250; orqa.data.energy = 1200 if kun else 1800

cam = bpy.data.objects.new('cam', bpy.data.cameras.new('cam')); col.objects.link(cam); sc.camera = cam
def silliq(u):
    u = max(0, min(1, u)); return u*u*(3-2*u)
def kamera(a, b, la, lb, u, lens=40, f=1.4):
    u = silliq(u)
    p = Vector(a).lerp(Vector(b), u); l = Vector(la).lerp(Vector(lb), u)
    cam.location = p; cam.rotation_euler = (l-p).to_track_quat('-Z', 'Y').to_euler()
    c = cam.data; c.lens = lens; c.dof.use_dof = True; c.dof.focus_distance = (l-p).length; c.dof.aperture_fstop = f

# ---------- soya (tog'dagi/ko'chadagi sharpa) ----------
def sharpa(yaq=True):
    r = empty(); q = mat((12, 8, 20), .9, bump=1, scale=3)
    konus(1.5, .5, 5.5, q, (0, 0, 2.75), r)
    shar((.8, .7, .95), q, (0, 0, 6.0), r, g=.15)
    for sx in (-1, 1):
        cube((.35, .35, 4.2), q, (sx*1.15, 0, 3.0), r, .16, (0, -sx*.22, 0))
        for i in range(3): konus(.11, 0, 1.0, q, (sx*1.6 + (i-1)*.18, 0, .6), r, (math.pi, 0, 0))
        shar((.17, .08, .11), mat((230, 240, 255), .3, emit=14), (sx*.3, -.68, 6.15), r, sub=2)
    return r
FPS, SEK, K = 24, 29.8, .3
S = [0, 2.45, 6.4, 8.3, 12.7, 15.0, 17.7, 20.5, 24.82]
akbar = odam((230, 170, 50), (80, 100, 70), teri=(232, 180, 140), soch=(248, 248, 252))
om = mat((245, 245, 250), .8, bump=1, scale=14)
for dx, dz in ((-.35, .28), (0, .2), (.35, .28), (-.18, .02), (.18, .02)): shar((.3, .2, .22), om, (dx, -.7, dz), akbar['head'], sub=3)
h_akbar = hushtak(akbar['qol'][0], (0, -.35, -1.75))
teri0 = mat((232, 180, 140), .4, coat=.2); oqar = mat((225, 225, 235), .45)
qov = [cube((.34, .12, .46), mat((225, 170, 120), .5), (sx, -.79, .86), kas['head'], .05) for sx in (-.3, .3)]
h_kas = hushtak(kas['head'], (.05, -1.1, .4))
qov += [cube((.34, .04, .06), mat((60, 35, 25), .6), (sx, -.87, .68), kas['head'], .01) for sx in (-.3, .3)]
zina = empty()
for i in range(16):
    cube((4.2, 1.5, .5 + i*.45), mat(random.choice([(120, 112, 118), (100, 95, 105)]), .85, bump=1, scale=3), (0, 7 + i*1.3, (.5 + i*.45)/2), zina, .15)
soya = sharpa(); soya.scale = (2.2,)*3

def yotqiz():
    korsat(kas['r'], True); kas['r'].location = (101.4, 1.5, 2.55); kas['r'].rotation_euler = (math.radians(-90), 0, math.radians(90))
    kas['head'].rotation_euler = (0, 0, 0)

def holat(t):
    a = max(0, t-K); i = max(n for n, s in enumerate(S) if a >= s); u = a - S[i]; d = (S[i+1] if i+1 < len(S) else SEK-K) - S[i]
    for p in [dada, kas, ogil, anvar, akbar] + kishi: korsat(p['r'], False)
    for n in notalar: korsat(n, False)
    for h in (h_dada, h_ogil, h_sovga, h_akbar, h_kas): korsat(h, False)
    for o in (zina, soya): korsat(o, False)
    ichkari = i in (4, 5)
    korsat(xona, ichkari); korsat(qishloq, not ichkari)
    sham.data.energy = 600*(1 + .12*math.sin(t*13)*math.sin(t*7)) if ichkari else 0
    oyna.data.energy = 600 if ichkari else 0
    osmon('tun')
    old.data.energy = 450; orqa.data.energy = 1800; quyosh.data.energy = 1.3
    if ichkari:
        quyosh.data.energy = 0; orqa.data.energy = 0; old.data.energy = 0
        for o in yulduz + [oy]: o.hide_render = True
    for o in hamma(akbar['r']):
        if o.type == 'MESH' and o.data.materials and o.data.materials[0] == oqar: o.data.materials[0] = teri0
    akbar['r'].scale = (1, 1, 1); ogil['r'].scale = (1, 1, 1)
    if i == 0:      # pastga tushdi
        korsat(zina, True)
        k = u/d; y = 17 - 9.5*k; z = max(0, .5 + (y-7)/1.3*.45)
        qoy(akbar, 0, y, 0, t, yur=1, z=z)
        kamera((3.5, -7, 3.5), (2, -4, 4), (0, 13, 5), (0, 8, 3.5), u/d, 50, 1.6)
    elif i == 1:    # sochi oppoq, hushtak
        korsat(zina, True)
        k = silliq((u-1.4)/1.0)
        qoy(akbar, 0, 1, 0, t, (1.5*k, 0))
        korsat(h_akbar, True)
        kamera((.5, -7, 6), (-1.3, -10, 4.4), (0, 1, 5.1), (-.6, .5, 3.9), silliq((u-.9)/1.6), 55, 1.4)
    elif i == 2:    # Men Anvarman
        qoy(akbar, 1.8, 0, -.75, t, (.3, .3)); qoy(ogil, -1.8, -.4, .8, t, bosh=-.08)
        kamera((0, -15, 5.5), (.4, -12, 5), (0, -.2, 3.4), (.3, -.2, 3.8), u/d, 45)
    elif i == 3:    # 30 yil eshitdim
        korsat(zina, True)
        qoy(akbar, 0, 14, math.pi - .5 + .2*math.sin(u), t, bosh=-.15, z=.5 + (14-7)/1.3*.45)
        kuy(t, (-9, 18, 2), 1, 12, 1.8)
        kamera((5, 1, 6), (3, 5, 7.5), (-1, 14, 6), (-.5, 14, 6.5), u/d, 45, 1.4)
    elif i == 4:    # dadamning yoniga
        yotqiz(); korsat(kas['r'], True)
        for q in qov: q.hide_render = False
        k = silliq(u/(d*.85))
        qoy(ogil, 106 - 7.6*k, -2.0, -.7, t, yur=1 if k < .97 else 0)
        qoy(akbar, 108.6 - 7.6*k, -3.0, -.7, t, yur=1 if k < .97 else 0)
        kamera((103, -17, 9), (100.5, -13, 7), (100, 1, 3), (99, 1, 3), u/d, 40)
    elif i == 5:    # dadam hushtak chaldi
        yotqiz()
        for q in qov: q.hide_render = u > .9
        chal = u > 1.3
        korsat(h_kas, chal)
        for n, q in enumerate(kas['qol']): q.rotation_euler = (-1.6 if chal and n == 0 else 0, 0, 0)
        qoy(akbar, 100.9, -1.6, 2.3, t, bosh=.15)
        if chal: kuy(t, (96.6, .6, 4.2), 1, 10, .8)
        for q in qov: q.hide_render = u > .9
        if u < 1.4: kamera((100.6, .2, 7.4), (99.6, .6, 6.6), (96.7, 1.5, 3.2), (96.7, 1.5, 3.2), u/1.4, 70, 1.6)
        else: kamera((101, -9, 8), (99, -7.5, 6.5), (97.8, 0, 3.4), (97.5, .5, 3.6), (u-1.4)/(d-1.4), 42, 1.2)
    elif i == 6:    # tog'dan yana hushtak
        qoy(akbar, 1.7, -1, math.pi - .15, t, bosh=-.2); qoy(ogil, -1.7, -1, math.pi + .15, t, bosh=-.2)
        kuy(t*1.3, (4, 26, 9), -1, 14, 2.6)
        kamera((0, -14, 6), (.5, -9, 6.5), (0, 8, 5), (1, 26, 10), u/d, 40, 2)
    elif i == 7:    # rangi oqardi
        korsat(soya, True); soya.location = (-6.5, 22, -13 + 13*silliq((u-1.6)/2.2))
        qoy(akbar, .3, -1, .15, t, (0, 0)); akbar['head'].rotation_euler = (0, .06*math.sin(t*30)*silliq(u), .2*math.sin(t*2))
        if u > .5:
            for o in hamma(akbar['r']):
                if o.type == 'MESH' and o.data.materials and o.data.materials[0] == teri0: o.data.materials[0] = oqar
        orqa.data.energy = 3000
        kamera((.3, -9, 5.4), (.2, -13, 4.6), (.2, -1, 5.0), (-1.2, 2, 6.0), silliq((u-1.4)/2), 48, 1.8)
    else:           # oxiri
        korsat(soya, True); soya.location = (0, 24, 0)
        qoy(akbar, 1.7, -1, math.pi - .1, t, bosh=-.2); qoy(ogil, -1.7, -1, math.pi + .1, t, bosh=-.2)
        kamera((0, -16, 5), (0, -19, 5.5), (0, 10, 7), (0, 10, 7), u/d, 36, 2.8)
    if i != 5:
        for q in qov: q.hide_render = True
    korsat(h_akbar, i in (1, 2)); korsat(h_kas, i == 5 and u > 1.3)
    korsat(h_dada, False); korsat(h_ogil, False); korsat(h_sovga, False)

def render_sozla():
    sc.render.engine = 'CYCLES'
    cy = sc.cycles
    cy.device = 'CPU'; cy.samples = int(os.environ.get('N', 12)); cy.use_denoising = True
    cy.max_bounces = 4; cy.diffuse_bounces = 2; cy.glossy_bounces = 2; cy.transmission_bounces = 2
    cy.use_adaptive_sampling = True; cy.adaptive_threshold = .05
    sc.render.use_persistent_data = True
    sc.render.resolution_x, sc.render.resolution_y = 720, 1280
    sc.render.resolution_percentage = 75
    sc.view_settings.view_transform = 'AgX'; sc.view_settings.look = 'AgX - Medium High Contrast'; sc.view_settings.exposure = .35
    sc.render.image_settings.file_format = 'JPEG'; sc.render.image_settings.quality = 93
    def render(i):
        holat(i/FPS)
        sc.render.filepath = os.path.abspath('kadr/%05d.jpg' % i)
        bpy.ops.render.render(write_still=True)
    arg = sys.argv[1]
    if arg == 'sinov':
        sc.render.resolution_percentage = 33; cy.samples = 8
        for x in sys.argv[2:]: render(int((float(x)+K)*FPS))
    else:
        for i in range(int(arg), int(SEK*FPS), int(sys.argv[2])): render(i)
render_sozla()
