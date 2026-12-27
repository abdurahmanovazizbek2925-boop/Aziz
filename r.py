import bpy, bmesh, math, random, sys, os
from mathutils import Vector, noise

FPS, SEK, K = 24, 27.5, .3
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
YOG = mat((150, 92, 52), .5, bump=.5, scale=3)
TOSH = mat((135, 128, 140), .85, bump=1.0, scale=5)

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

# ---------- maydon ----------
yer = mat((120, 190, 80), .9, bump=.8, scale=1.5)
cube((120, 120, 1), yer, (0, 0, -.5), None, 0)
for i in range(-9, 10):
    for j in range(-7, 4):
        c = random.choice([(190, 165, 135), (170, 145, 120), (205, 180, 150)])
        cube((1.45, 1.45, .2), mat(c, .7, bump=.5, scale=4), (i*1.55 + (j % 2)*.7, j*1.55, .0), None, .12)
for _ in range(200):
    x, y = random.uniform(-25, 25), random.uniform(-14, 22)
    if abs(x) < 15 and y < 8: continue
    konus(.12, 0, random.uniform(.3, .8), mat((70, 150, 60), .8), (x, y, .2), n=6)
for x, y, s in ((-15, 12, 1.3), (-10, 17, 1), (12, 15, 1.4), (17, 8, 1.1), (-18, 3, 1.2), (6, 20, 1.2), (-3, 22, 1.5)):
    konus(.6*s, .5*s, 4*s, YOG, (x, y, 2*s))
    for dx, dz, r in ((0, 5.5, 2.4), (-1.4, 4.4, 1.6), (1.4, 4.6, 1.7)):
        shar((r*s, r*s, r*s*.85), mat((60, 140, 70), .75, bump=1, scale=3), (x+dx*s, y, dz*s), g=.18)
# do'kon
cube((11, 2, 2.6), YOG, (0, 4, 1.3), None, .15)
cube((11.6, 2.5, .3), mat((110, 65, 40), .3, coat=.5, bump=.3, scale=3), (0, 4, 2.75), None, .1)
for i in range(11): cube((.1, .1, 2.3), mat((100, 60, 35), .6), (-5+i, 2.97, 1.25), None, .02)
for x in (-5.6, 5.6):
    for y in (3, 8): konus(.25, .25, 9, YOG, (x, y, 4.5))
cube((11.5, .3, 8.5), mat((75, 45, 120), .8, bump=.6, scale=20), (0, 8.1, 4.25), None, .1)
for i in range(12):
    c = mat((215, 45, 70), .65, bump=.4, scale=25) if i % 2 else mat((245, 232, 205), .65, bump=.4, scale=25)
    cube((1.02, 6.4, .25), c, (-5.6+i*1.02, 5.2, 9.2), None, .08, (math.radians(12), 0, 0))
    konus(.5, .5, .25, c, (-5.6+i*1.02, 2.1, 8.45), rot=(math.pi/2, 0, 0))
ranglar = [(90, 200, 255), (255, 120, 200), (120, 255, 150), (255, 200, 80)]
for k, z in enumerate((4.6, 6.4)):
    cube((10.5, 1, .2), YOG, (0, 7.5, z), None, .05)
    for i in range(8):
        if k == 0 and 2 < i < 5: continue
        shar((.38, .38, .52), mat(ranglar[(i+k) % 4], .06, trans=.75, emit=.5, coat=1), (-4.4+i*1.26, 7.3, z+.62), tuxum=.18)
for x in (-4.8, 4.8):
    cube((.08, .08, 1), mat((40, 30, 30), .4, 1), (x, 2.4, 7.9))
    shar((.45, .45, .55), mat((255, 180, 70), .2, emit=9), (x, 2.4, 7.0))
for x, y in ((-5.5, 1.5), (5.8, 1.8)):
    for _ in range(14):
        konus(.35, .35, .1, TILLA, (x+random.uniform(-.6, .6), y+random.uniform(-.6, .6), .15+random.uniform(0, .5)), rot=(random.uniform(-.3, .3), random.uniform(-.3, .3), 0))

# ---------- qahramonlar ----------
sotuvchi = odam((30, 130, 135), (45, 40, 70), soch=None)
ok = mat((235, 232, 225), .7, bump=1, scale=12)
for dx, dz, r in ((0, .1, .42), (-.4, .3, .3), (.4, .3, .3), (0, -.3, .3)):
    shar((r, .25, r), ok, (dx, -.68, dz), sotuvchi['head'])
shar((1.0, .95, .55), mat((110, 50, 160), .5, bump=.5, scale=20), (0, 0, 1.65), sotuvchi['head'])
shar((.2, .12, .2), mat((80, 255, 200), .05, trans=.6, emit=3), (0, -.9, 1.65), sotuvchi['head'])
sardor = odam((105, 50, 180), (40, 40, 55), soch=(30, 22, 24))
for x in (-.6, .6): cube((.18, .1, 1.7), TILLA, (x, -.56, 3.1), sardor['r'], .04)
alisher = odam((45, 165, 95), (70, 90, 140), soch=(120, 70, 30))
cube((.55, .08, .5), mat((200, 150, 80), .9, bump=.8, scale=25), (-.45, -.55, 2.7), alisher['r'], .02, (0, .2, 0))
cube((.5, .08, .45), mat((190, 80, 70), .9, bump=.8, scale=25), (.55, -.55, 3.4), alisher['r'], .02, (0, -.25, 0))

# ---------- tuxumlar ----------
def tuxum(m, pos, g=0.0):
    r = empty(pos)
    konus(1.05, .8, .5, mat((70, 45, 90), .35, coat=.6), (0, 0, .25), r)
    konus(1.12, 1.12, .12, TILLA, (0, 0, .5), r)
    e = empty((0, 0, .5), r)
    shar((.9, .9, 1.2), m, (0, 0, 1.15), e, tuxum=.2, g=g)
    return r, e
def yoriqlar(e, m):
    l = []
    for n in range(5):
        a = -1.2 + n*.6; z = 1.5 + random.uniform(-.2, .3)
        for k in range(5):
            zz = z - k*.22; rr = .9*math.sqrt(max(.05, 1-((zz-1.15)/1.2)**2))*(1-.2*max(0, (zz-1.15)/1.2))
            aa = a + (.13 if k % 2 else -.13)
            o = cube((.032, .032, .29), m, (rr*math.sin(aa)*1.01, -rr*math.cos(aa)*1.01, zz), e, .01, (0, .55 if k % 2 else -.55, aa))
            l.append((k + n*.6, o))
    return [o for _, o in sorted(l, key=lambda q: q[0])]
tilla_t, tilla_e = tuxum(TILLA, (0, 0, 0))
tosh_t, tosh_e = tuxum(TOSH, (0, 0, 0), .05)
for _ in range(9):
    a, z = random.uniform(-1.5, 1.5), random.uniform(.4, 1.9)
    rr = .9*math.sqrt(max(.05, 1-((z-1.15)/1.2)**2))*(1-.2*max(0, (z-1.15)/1.2))
    shar((.09, .09, .12), mat((100, 220, 120), .3, emit=.3), (rr*math.sin(a), -rr*math.cos(a), z), tosh_e, sub=2)
yo1 = yoriqlar(tilla_e, mat((255, 245, 200), .3, emit=9))
yo2 = yoriqlar(tosh_e, mat((190, 80, 255), .3, emit=9))
kozlar = [shar((.16, .06, .1), mat((255, 230, 40), .2, emit=12), (sx, -.95, 1.35), tosh_e) for sx in (-.26, .26)]
bolak = []
for i in range(34):
    o = shar((random.uniform(.15, .4), .06, random.uniform(.15, .4)), TILLA, (0, 0, -20), sub=1, smooth=False)
    a = random.uniform(0, 6.28); bolak.append((o, math.cos(a)*random.uniform(2, 6), math.sin(a)*random.uniform(1, 4)-1, random.uniform(3, 9)))

def ajdar(teri, qorin, qanot):
    r = empty(); tm = mat(teri, .35, coat=.4, bump=.5, scale=14); qm = mat(qorin, .45, coat=.3)
    shar((.75, .7, .85), tm, (0, 0, .85), r); shar((.5, .2, .65), qm, (0, -.57, .8), r)
    h = empty((0, -.1, 2.05), r)
    shar((.78, .72, .68), tm, (0, 0, 0), h); shar((.45, .4, .3), tm, (0, -.6, -.18), h)
    for sx in (-1, 1):
        shar((.23, .12, .27), mat((250, 250, 240), .1, coat=1), (sx*.32, -.6, .15), h)
        shar((.14, .08, .19), mat((20, 15, 30), .05, coat=1), (sx*.32, -.7, .13), h)
        shar((.045, .03, .045), mat((255, 255, 255), .2, emit=3), (sx*.36, -.78, .22), h)
        shar((.05, .04, .05), mat((30, 60, 30), .5), (sx*.14, -.98, -.1), h)
        konus(.16, 0, .7, TILLA, (sx*.4, .1, .72), h, (0, sx*.45, 0))
        shar((.3, .42, .25), tm, (sx*.5, -.3, .15), r)
        shar((.18, .18, .4), tm, (sx*.68, -.4, 1.05), r, (-.7, 0, 0))
    qanotlar = []
    for sx in (-1, 1):
        e = empty((sx*.55, .35, 1.4), r); qanotlar.append(e)
        pts = [(0,0,0), (sx*.8,0,1.1), (sx*2.0,0,1.2), (sx*1.7,0,.5), (sx*1.9,0,-.1), (sx*1.1,0,0), (sx*.9,0,-.5)]
        me = bpy.data.meshes.new('q'); me.from_pydata(pts, [], [tuple(range(7))]); me.materials.append(mat(qanot, .4, coat=.5, emit=.15))
        obj(me, parent=e)
        for p in (pts[1], pts[2], pts[4], pts[6]):
            v = Vector(p); konus(.07, .03, v.length, tm, v/2, e, v.to_track_quat('Z', 'Y').to_euler())
    for i in range(7):
        shar((.3-i*.03,)*3, tm, (.45+i*.27, .4-i*.05, .35+.12*math.sin(i*.9)*i*.3), r)
    konus(.22, 0, .45, TILLA, (2.35, .1, .85), r, (0, 1.0, 0))
    return r, qanotlar, h
bola, bola_q, bola_h = ajdar((70, 200, 110), (250, 225, 140), (255, 140, 60))
malika, malika_q, malika_h = ajdar((135, 70, 215), (255, 190, 220), (255, 90, 180))
for i in range(5):
    konus(.14, 0, .5 if i % 2 else .75, TILLA, (-.4+i*.2, -.1, .75), malika_h)
konus(.5, .5, .18, TILLA, (0, -.1, .55), malika_h)

tanga = [konus(.32, .32, .1, TILLA, (0, 0, -20)) for _ in range(26)]
bolga = empty()
konus(.13, .13, 2.4, YOG, (0, 0, -1.2), bolga)
cube((1.5, .75, .75), mat((150, 155, 170), .25, 1.0, bump=.2, scale=10), (0, 0, 0), bolga, .15)
olov = []
for i in range(60):
    c = random.choice([(255, 90, 20), (255, 160, 30), (255, 220, 70), (190, 80, 255)])
    s = random.uniform(.12, .34)
    olov.append((shar((s, s, s*1.5), mat(c, .5, emit=7), (0, 0, -20), sub=2), random.random(), random.uniform(0, 6.28), random.uniform(.2, 1)))

def chiroq(tur, pos, kuch, rang, olcham=1.0):
    l = bpy.data.lights.new('l', tur); l.energy = kuch; l.color = rang
    if tur == 'AREA': l.size = olcham
    if tur == 'SUN': l.angle = .15
    o = bpy.data.objects.new('l', l); col.objects.link(o); o.location = pos
    if tur == 'AREA': o.rotation_euler = (Vector((0, 2, 2))-Vector(pos)).to_track_quat('-Z', 'Y').to_euler()
    return o
quyosh = chiroq('SUN', (0, 0, 20), 3.2, (1, .78, .5)); quyosh.rotation_euler = (math.radians(52), 0, math.radians(-38))
rim = chiroq('AREA', (10, 9, 10), 1600, (.45, .6, 1), 5)
old = chiroq('AREA', (-7, -10, 7), 800, (1, .9, .85), 6)
ich = chiroq('AREA', (0, 2, 7.8), 350, (1, .7, .45), 4)
sehr = chiroq('POINT', (0, -1.6, 2), 0, (.7, .3, 1))
w = bpy.data.worlds.new('w'); sc.world = w; w.use_nodes = True
nt = w.node_tree; bg = nt.nodes['Background']
tc = nt.nodes.new('ShaderNodeTexCoord'); sep = nt.nodes.new('ShaderNodeSeparateXYZ'); ramp = nt.nodes.new('ShaderNodeValToRGB')
nt.links.new(tc.outputs['Generated'], sep.inputs[0]); nt.links.new(sep.outputs['Z'], ramp.inputs['Fac'])
el = ramp.color_ramp.elements; el[0].position = 0; el[0].color = (1, .48, .22, 1); el[1].position = .45; el[1].color = (.08, .18, .6, 1)
e = ramp.color_ramp.elements.new(.14); e.color = (.75, .3, .45, 1)
nt.links.new(ramp.outputs['Color'], bg.inputs['Color']); bg.inputs['Strength'].default_value = .75

cam = bpy.data.objects.new('cam', bpy.data.cameras.new('cam')); col.objects.link(cam); sc.camera = cam
def silliq(u):
    u = max(0, min(1, u)); return u*u*(3-2*u)
def kamera(a, b, la, lb, u, lens=40, f=1.2, silk=0.0, t=0):
    u = silliq(u)
    p = Vector(a).lerp(Vector(b), u); l = Vector(la).lerp(Vector(lb), u)
    p.x += silk*math.sin(t*47); p.z += silk*math.cos(t*39)
    cam.location = p; cam.rotation_euler = (l-p).to_track_quat('-Z', 'Y').to_euler()
    c = cam.data; c.lens = lens; c.dof.use_dof = True; c.dof.focus_distance = (l-p).length; c.dof.aperture_fstop = f

# sahna boshlanishi (ovoz vaqti)
S = [0, 1.6, 3.55, 6.15, 11.8, 15.0, 16.55, 18.3, 20.25, 23.35]

def yor(l, k):
    for i, o in enumerate(l): o.hide_render = i >= int(k*len(l))

def holat(t):
    a = max(0, t-K)
    i = max(n for n, s in enumerate(S) if a >= s); u = a - S[i]
    for o in (tilla_t, tosh_t, bola, malika, bolga, sardor['r'], alisher['r'], sotuvchi['r']): korsat(o, False)
    for o in tanga: o.hide_render = True
    for b in bolak: b[0].hide_render = True
    for o in olov: o[0].hide_render = True
    sehr.data.energy = 0
    bola.scale = (1, 1, 1); malika.scale = (1, 1, 1)
    def sot(qollar=(0, 0), teb=0): qoy(sotuvchi, -2.9, 5.6, .25, t, qollar, teb)
    def qanot(l, tez=9):
        for n, e in enumerate(l): e.rotation_euler = (0, 0, (1 if n else -1)*(.35*math.sin(t*tez)))
    def tosh(x, y, z, silk=0, yoriq=0, koz=False, scale=1):
        korsat(tosh_t, True); tosh_t.location = (x, y, z); tosh_t.scale = (scale,)*3
        tosh_e.rotation_euler = (0, silk*math.sin(t*23), 0)
        yor(yo2, yoriq)
        for o in kozlar: o.hide_render = not koz
    if i == 0:
        qoy(sardor, 3.6, .6, -.45, t, (0, 2.6 if u > .4 else 0), 1); sot((2.5, 0), 1)
        tilla_t.location = (0, 4, 2.9); korsat(tilla_t, True); yor(yo1, 0); tilla_t.scale = (.8,)*3
        kamera((-7, -25, 11), (0, -19, 7.5), (0, 4, 4.5), (0, 4, 4.3), a/1.6, 38, 2)
    elif i == 1:
        qoy(sardor, 3.1, .4, -1.0, t, (.2, 1.5), 1); sot((0, 2.4), 1)
        tilla_t.location = (-.8, .2, 0); tilla_t.scale = (1.15,)*3; korsat(tilla_t, True)
        tilla_e.rotation_euler = (0, .1*math.sin(t*25)*silliq((u-1)/.5), 0); yor(yo1, silliq((u-1.0)/.9))
        for n, o in enumerate(tanga):
            k = (u - n*.035)/.55
            if 0 < k < 1:
                o.hide_render = False
                o.location = Vector((2.0, -.6, 3.0)).lerp(Vector((-2.6, 4.2, 3.2)), k) + Vector((0, 0, 2.2*math.sin(math.pi*k)))
                o.rotation_euler = (k*9+n, k*7, 0)
        kamera((3, -15, 5.5), (1, -12.5, 4.5), (.4, 1, 3), (0, .5, 2.4), u/1.9, 45)
    elif i == 2:
        qoy(sardor, 3.0, .6, -.7, t, (2.8, 2.8) if u > .5 else (0, 0), 1); sot((2.8, 2.8), 1)
        korsat(bola, True); s = 1.25*silliq(u/.45) + .05
        bola.scale = (s,)*3; bola.location = (-.4, -.2, .55 + 1.6*silliq((u-.6)/1.2) + .15*math.sin(t*5)*silliq((u-.6)))
        bola.rotation_euler = (0, 0, .15*math.sin(t*2)); qanot(bola_q, 14)
        tilla_t.location = (-.4, -.2, 0); tilla_t.scale = (1.15,)*3; korsat(tilla_t, True)
        korsat(tilla_e, u < .1)
        for o, vx, vy, vz in bolak:
            o.hide_render = False
            o.location = (-.4 + vx*u, -.2 + vy*u, max(.15, 2.0 + vz*u - 8*u*u)); o.rotation_euler = (u*vx*2, u*vy*2, u*3)
        sehr.data.color = (1, .8, .3); sehr.data.energy = 900*max(0, 1-u)
        kamera((-1.5, -12, 4), (1.2, -10.5, 4.8), (0, 0, 2.5), (0, 0, 3.6), u/2.6, 42, 1.0, .12 if u < .35 else 0, t)
    elif i == 3:
        xaf = u < 3.6
        qoy(alisher, 2.3, .2, -.55, t, (1.2, 0) if u < 1.8 else (0, 0))
        alisher['head'].rotation_euler = (.3 if xaf else 0, 0, 0)
        sot((0, 2.2 + .3*math.sin(t*14)) if u > 2.6 else (0, 0), 1 if u > 2.6 else 0)
        if 0 < u < 2.2:
            for n, o in enumerate(tanga[:5]):
                o.hide_render = False; o.location = (1.1 + .1*math.sin(n*2), -.7, 2.6 + n*.13); o.rotation_euler = (.1, .05*n, 0)
        if u > 3.9:
            k = silliq((u-3.9)/.9); p = Vector((-2.4, 4.2, 2.9)).lerp(Vector((-.5, -.2, 0)), k)
            tosh(p.x, p.y, p.z + 2*math.sin(math.pi*k))
        if u < 2.6: kamera((4, -12, 4.5), (2.6, -9.5, 4), (1.8, 0, 3.2), (2.0, 0, 3.6), u/2.6, 48)
        elif u < 3.9: kamera((-.5, -6, 5.5), (-1.6, -3.5, 5.2), (-2.9, 5.6, 4.9), (-2.9, 5.6, 5.0), (u-2.6)/1.3, 60)
        else: kamera((1.5, -14, 5.5), (.8, -12, 4.5), (.4, 0, 2.6), (.3, 0, 2.4), (u-3.9)/1.8, 45)
    elif i == 4:
        tosh(0, 0, 0, .14*silliq(u/.3)*(1 if u < 1.1 or u > 1.8 else .2), silliq((u-.4)/2.4), u > 1.9, 1.2)
        qoy(alisher, 2.8, 1.2, -.9, t, (2.0, 2.0) if u > 1.9 else (.8, .8)); sot()
        sehr.data.color = (.7, .3, 1); sehr.data.energy = 500*silliq(u/2.5)
        kamera((0, -10, 3.5), (0, -6.2, 2.6), (0, 0, 2.1), (0, 0, 2.3), u/3.2, 45, .8, .05 if u > 2 else 0, t)
    elif i == 5:
        tosh(-.9, .6, 0, .05, .5)
        qoy(alisher, 1.3, -1.2, -.15, t, (2.6 + .4*math.sin(t*10), 2.6 - .4*math.sin(t*10)), 1); sot((0, 0))
        kamera((.5, -14, 5), (.5, -12.5, 4.6), (.3, -.5, 3.2), (.3, -.5, 3.4), u/1.5, 45)
    elif i == 6:
        h = max(0, math.sin(u*math.pi/1.05*1.0)) if u < 1.0 else 0
        zarb = u >= .95
        tosh(0, 0, 0, .1 if zarb else 0, .65 if zarb else .5, False, 1.15)
        korsat(bolga, True)
        ang = -1.9*silliq(u/.5) if u < .7 else -1.9 + 2.75*silliq((u-.7)/.25)
        bolga.location = (2.9, -.4, 1.9); bolga.rotation_euler = (0, 0, 0)
        piv = Vector((2.9, -.4, 1.9)); d = Vector((-math.cos(ang*0), 0, 0))
        th = .9 - 1.0*silliq(u/.5) if u < .7 else -.1 + 1.45*silliq((u-.7)/.25)
        bosh = piv + Vector((-math.sin(th)*2.2, 0, math.cos(th)*2.2))
        bolga.location = bosh; bolga.rotation_euler = (0, -th, 0)
        kamera((1, -11, 4), (.6, -10, 3.7), (.6, 0, 2.8), (.5, 0, 2.6), u/1.75, 42, 1.2, .15 if .95 < u < 1.25 else 0, t)
    elif i == 7:
        tosh(0, 0, 0, .1, .85, False, 1.15)
        for o, f, ang, r in olov:
            k = (u*1.3 + f) % 1
            if u*1.3 > f*.6:
                o.hide_render = False
                rr = 1.2 + r*.7 - k*.6
                o.location = (rr*math.cos(ang + u*2), rr*math.sin(ang + u*2), .4 + k*3.8)
                o.scale = (1-k*.8,)*3
        sehr.data.color = (1, .45, .1); sehr.data.energy = 800
        kamera((-3, -10, 3.5), (0, -9, 3.8), (0, 0, 2.2), (0, 0, 2.6), u/1.95, 42)
    elif i == 8:
        tosh(0, -2.2, 0, .08, .9, True, .9)
        korsat(malika, True); malika.scale = (2.3,)*3
        k = silliq(u/1.6)
        malika.location = (0, 1.4, -5 + 6.6*k + .2*math.sin(t*3)); qanot(malika_q, 6)
        sehr.data.color = (.8, .3, 1); sehr.data.energy = 900
        kamera((0, -17, 2.0), (0, -20, 3.0), (0, 0, 3.0), (0, 0, 4.8), u/3.0, 38, 2)
    else:
        tosh(0, -.3, 0, .12, 1.0, True, 1.1)
        qoy(alisher, 2.7, .8, -.6, t, (0, 2.8), 1); qoy(sardor, -2.8, .8, .6, t, (2.6, 0), 1); sot((2.6, 2.6), 1)
        korsat(bola, True); bola.location = (-3.4, -.6, 3.8 + .25*math.sin(t*4)); bola.scale = (.75,)*3; bola.rotation_euler = (0, 0, .35); qanot(bola_q, 14)
        sehr.data.color = (.7, .3, 1); sehr.data.energy = 600
        kamera((0, -17, 6), (0, -14, 5), (0, 0, 3.2), (0, 0, 3.0), u/4, 40, 1.6)

sc.render.engine = 'CYCLES'
cy = sc.cycles
cy.device = 'CPU'; cy.samples = int(os.environ.get('N', 24)); cy.use_denoising = True
cy.max_bounces = 5; cy.diffuse_bounces = 2; cy.glossy_bounces = 3; cy.transmission_bounces = 4
cy.use_adaptive_sampling = True; cy.adaptive_threshold = .04
sc.render.use_persistent_data = True
sc.render.resolution_x, sc.render.resolution_y = 720, 1280
sc.view_settings.view_transform = 'AgX'
sc.view_settings.look = 'AgX - Medium High Contrast'
sc.view_settings.exposure = .25
sc.render.image_settings.file_format = 'JPEG'; sc.render.image_settings.quality = 93

def render(i):
    holat(i/FPS)
    sc.render.filepath = os.path.abspath('kadr/%05d.jpg' % i)
    bpy.ops.render.render(write_still=True)

arg = sys.argv[1]
if arg == 'sinov':
    sc.render.resolution_percentage = 33; cy.samples = 10
    for x in sys.argv[2:]: render(int((float(x)+K)*FPS))
else:
    for i in range(int(arg), int(SEK*FPS), int(sys.argv[2])): render(i)
