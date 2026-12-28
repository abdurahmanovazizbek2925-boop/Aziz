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
FPS, SEK, K = 24, 34.8, .3
S = [0, 4.62, 9.65, 13.25, 17.75, 19.3, 23.95, 27.75, 30.5]
# ---------- shahar ----------
shahar = empty((300, 0, 0))
cube((100, 100, 1), mat((40, 42, 55), .35, bump=.6, scale=2), (0, 0, -.5), shahar, 0)
for j in range(-8, 16): cube((.3, 1.8, .06), mat((220, 200, 90), .6), (0, j*3.2, .03), shahar, .01)
for sx in (-1, 1): cube((4, 80, .4), mat((110, 108, 118), .8, bump=.7, scale=4), (sx*8, 20, .2), shahar, .1)
nur1 = mat((255, 200, 110), .4, emit=4); nur0 = mat((30, 38, 60), .1, coat=1)
for sx in (-1, 1):
    for j in range(6):
        y = -6 + j*9; h = random.uniform(12, 24)
        dm = mat(random.choice([(70, 68, 90), (90, 70, 80), (60, 75, 90)]), .8, bump=.6, scale=3)
        cube((7, 8, h), dm, (sx*13.8, y, h/2), shahar, .2)
        for zz in range(2, int(h)-1, 3):
            for yy in (-2.6, 0, 2.6):
                cube((.12, 1.4, 1.7), nur1 if random.random() < .12 else nur0, (sx*10.3, y+yy, zz+.4), shahar, .03)
    for y in (-2, 12, 26):
        konus(.14, .12, 7, mat((45, 45, 55), .4, 1), (sx*6.5, y, 3.5), shahar); cube((1.4, .2, .2), mat((45, 45, 55), .4, 1), (sx*5.9, y, 7), shahar)
        shar((.45, .45, .3), mat((255, 190, 100), .3, emit=12), (sx*5.3, y, 6.85), shahar)
for i in range(14):
    x = -40 + i*6; h = random.uniform(14, 34)
    cube((5, 3, h), mat((35, 36, 58), .9), (x, 52, h/2), shahar, .2)
    for _ in range(6): cube((.8, .1, 1.0), nur1, (x + random.uniform(-1.8, 1.8), 50.4, random.uniform(2, h-2)), shahar, .02)
chir = [chiroq('POINT', (300+sx*5, y, 6.4), 0, (1, .65, .3)) for sx in (-1, 1) for y in (-2, 12, 26)]
barg = [(cube((.28, .05, .18), mat(random.choice([(190, 120, 40), (150, 80, 40), (120, 130, 60)]), .7), (0, 0, -30), None, .01), random.random(), random.uniform(-7, 7), random.uniform(.2, 7)) for _ in range(70)]
oqim = [(cube((random.uniform(1.5, 3.5), .03, .035), mat((190, 215, 255), .3, emit=2.5), (0, 0, -30), None, .005), random.random(), random.uniform(-7, 7), random.uniform(.5, 8)) for _ in range(28)]
soya = sharpa()
# ---------- odamlar ----------
aka = odam((60, 130, 215), (50, 55, 80), soch=(50, 32, 24), yuz='xafa')
uka = odam((225, 80, 70), (60, 60, 90), soch=(30, 22, 20))
buvi = odam((120, 70, 130), (90, 70, 100), teri=(225, 175, 135), soch=(205, 205, 212), yuz='xafa')
shar((1.0, .95, .6), mat((200, 90, 110), .7, bump=.8, scale=16), (0, .15, 1.55), buvi['head'])
# ho'l qo'l izi (oynada)
iz = empty((103.6, 5.42, 5.5)); im_ = mat((200, 235, 255), .08, emit=2.2, coat=1)
shar((.55, .05, .62), im_, (0, 0, 0), iz)
for dx, dz, ay, l in ((-.55, .75, -.4, .42), (-.18, 1.0, -.1, .52), (.22, 1.0, .1, .5), (.58, .75, .38, .4), (.82, .05, 1.1, .36)):
    shar((.14, .05, l), im_, (dx, 0, dz), iz, (0, ay, 0), sub=3)
for dx, dz, l in ((-.25, -1.0, .35), (.2, -1.25, .5), (.45, -.8, .22)): shar((.055, .04, l), im_, (dx, 0, dz), iz, sub=2)
kozlar = [shar((.2, .05, .13), mat((235, 245, 255), .3, emit=16), (103.9 + sx*.45, 5.45, 7.0), None, sub=2) for sx in (-1, 1)]

def shamol(t, k=1.0):
    for o, f, x, z in barg:
        q = (t*.33 + f) % 1
        o.hide_render = f > k; o.location = (300 + x + math.sin(q*9 + f*20), 24 - q*34, z*(1-q*.5) + .2); o.rotation_euler = (t*5*f, t*7, f*6)
    for o, f, x, z in oqim:
        q = (t*.55 + f) % 1
        o.hide_render = f > k; o.location = (300 + x + 1.5*math.sin(q*4 + f*9), 22 - q*32, z); o.rotation_euler = (0, .12*math.sin(q*7), math.pi/2)

def holat(t):
    a = max(0, t-K); i = max(n for n, s in enumerate(S) if a >= s); u = a - S[i]; d = (S[i+1] if i+1 < len(S) else SEK-K) - S[i]
    for p in [dada, kas, ogil, anvar, aka, uka, buvi] + kishi: korsat(p['r'], False)
    for n in notalar: korsat(n, False)
    for h in (h_dada, h_ogil, h_sovga): korsat(h, False)
    for o in [iz, soya] + kozlar + [b[0] for b in barg] + [b[0] for b in oqim]: korsat(o, False)
    ichkari = i in (2, 3, 4, 5, 7)
    korsat(xona, ichkari); korsat(qishloq, False); korsat(shahar, not ichkari)
    osmon('tun'); old.data.energy = 0; orqa.data.energy = 0
    for l in chir: l.data.energy = 0 if ichkari else 700
    sham.data.energy = 600*(1 + .12*math.sin(t*13)*math.sin(t*7)) if ichkari else 0
    oyna.data.energy = 600 if ichkari else 0
    if ichkari:
        quyosh.data.energy = 0
        for o in yulduz + [oy]: o.hide_render = True
    else:
        quyosh.data.energy = 1.2; oy.hide_render = False
    aka['r'].scale = (.9,)*3; uka['r'].scale = (.65,)*3; buvi['r'].scale = (.88,)*3
    if i == 0:      # tungi shahar
        shamol(t, .15)
        kamera((300, -22, 13), (300, -15, 5), (300, 15, 6), (300, 18, 4.5), u/d, 32, 3)
    elif i == 1:    # shamol, hus hus
        shamol(t, 1.0)
        k = silliq((u-2.6)/1.8)
        korsat(soya, True); soya.location = (300, 26 - 8*k, -7.5*(1 - silliq((u-2.4)/1.2))); soya.scale = (1.2,)*3
        kamera((301.5, -12, 3), (300, -6, 3.5), (300, 14, 4), (300, 22, 5), u/d, 38, 2)
    elif i == 2:    # buvi aytardi
        qoy(buvi, 99.6, -1.5, .7, t, (0, 1.5 + .3*math.sin(t*5)) if u > 1.2 else (0, 0), bosh=.12)
        qoy(uka, 102.6, -1.9, -.9, t, bosh=-.15)
        qoy(aka, 104.2, .3, -.6, t)
        kamera((102, -13, 6.5), (101, -10.5, 5.5), (101.4, -.5, 3.2), (100.8, -.8, 3.6), u/d, 45, 1.8)
    elif i == 3:    # ukam derazani ochdi
        k = silliq(u/1.3)
        yaqin = u > 2.6
        qoy(uka, 101.0 + 3.0*k, -1.0 + 4.6*k, math.pi - .5 if k < .98 else math.pi + .1*math.sin(t*3), t, (0, 2.2*silliq((u-1.2)/.6)) if not yaqin else (.2, .2), yur=1 if k < .98 else 0)
        kamera((100, -11, 7), (102.2, -6.5, 6), (102.8, 2, 3.5), (104.2, 4, 4.4), u/d, 45, 1.8)
    elif i == 4:    # chiroqlar o'chdi
        sham.data.energy = 0; oyna.data.energy = 25 if (u*11) % 2 < 1 and u < .5 else 6
        bg.inputs['Strength'].default_value = .1
        if u > .5:
            for o in kozlar: o.hide_render = False
        kamera((103.5, -8, 6), (104, -5, 6.5), (104, 5, 6), (104, 5, 6.6), u/d, 50, 1.4)
    elif i == 5:    # ukam yo'q, qo'l izi
        yaqin = u > 1.8
        korsat(iz, True)
        qoy(aka, 100.8, 1.0, 2.3 + .5*math.sin(u*2.6), t, (.3, .3))
        if not yaqin: kamera((99, -14, 8), (100, -12, 7), (101.5, 1, 4), (102.5, 2, 4.2), u/1.8, 40, 2)
        else: kamera((102.6, -1.6, 5.8), (103.4, .6, 5.6), (103.7, 5.4, 5.6), (103.6, 5.4, 5.6), (u-1.8)/(d-1.8), 55, 1.2)
    elif i == 6:    # uzoqdan hus
        shamol(t, .8)
        k = u/d
        korsat(soya, True); soya.location = (300.8, 12 + 12*k, 0); soya.scale = (1.15,)*3
        qoy(uka, 298.6, 12 + 12*k, math.pi, t, (0, 1.3), yur=1); uka['r'].scale = (.65,)*3
        kamera((300, -8, 5), (300, -3, 4.5), (300, 16, 3.5), (300, 22, 3.5), u/d, 48, 2)
    elif i == 7:    # ukamning ovozi
        korsat(iz, True)
        qoy(aka, 101.5, -.5, -.15 + .05*math.sin(t*25), t, (.5 + .1*math.sin(t*31), .5))
        kamera((102, -10, 5.4), (101.6, -6.5, 5), (101.5, -.5, 4.0), (101.5, -.5, 4.5), u/d, 50, 1.3)
    else:           # oxiri
        shamol(t, .7)
        korsat(soya, True); soya.location = (300, 17 - 7*silliq((u-1)/3), 0); soya.scale = (1.3,)*3
        qoy(aka, 300, -1, math.pi, t, bosh=-.15)
        kamera((300, -15, 5), (300, -17, 5.5), (300, 8, 5), (300, 8, 5), u/d, 40, 2.4)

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
