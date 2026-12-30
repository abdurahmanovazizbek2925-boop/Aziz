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
