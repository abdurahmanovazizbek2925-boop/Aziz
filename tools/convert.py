import json, gzip, struct, math
d = json.load(gzip.open('data/osm.json.gz', 'rt'))['elements']
LAT, LON = 41.001, 71.670
def P(p): return (-(p['lon'] - LON) * 84000, (p['lat'] - LAT) * 111000)   # o'yinda -x = sharq

def soddalash(pts, e):
    if len(pts) < 3: return pts
    a, b = pts[0], pts[-1]
    dx, dz = b[0]-a[0], b[1]-a[1]; L = math.hypot(dx, dz) or 1e-9
    m, k = 0, 0
    for i in range(1, len(pts)-1):
        q = abs(dx*(pts[i][1]-a[1]) - dz*(pts[i][0]-a[0]))/L if L > 1e-6 else math.hypot(pts[i][0]-a[0], pts[i][1]-a[1])
        if q > m: m, k = q, i
    if m > e: return soddalash(pts[:k+1], e)[:-1] + soddalash(pts[k:], e)
    return [a, b]

def yuza(p): return sum(p[i-1][0]*p[i][1] - p[i][0]*p[i-1][1] for i in range(len(p)))/2

def uchburchak(p):
    idx = list(range(len(p))); ishora = 1 if yuza(p) > 0 else -1; out = []
    def chap(a, b, c): return ((b[0]-a[0])*(c[1]-a[1]) - (b[1]-a[1])*(c[0]-a[0]))*ishora
    tur = 0
    while len(idx) > 2 and tur < 200:
        tur += 1
        for k in range(len(idx)):
            i, j, l = idx[k-1], idx[k], idx[(k+1) % len(idx)]
            if chap(p[i], p[j], p[l]) <= 0: continue
            if any(chap(p[i], p[j], p[m]) >= 0 and chap(p[j], p[l], p[m]) >= 0 and chap(p[l], p[i], p[m]) >= 0 for m in idx if m not in (i, j, l)): continue
            out.append((i, j, l)); idx.pop(k); break
    return out

yollar, binolar, yerlar, joylar = [], [], [], []
for e in d:
    t = e.get('tags', {}); g = e.get('geometry')
    nom = t.get('name:uz') or t.get('name')
    if g: pts = [P(q) for q in g]
    elif 'lat' in e: pts = [P(e)]
    else: continue
    c = (sum(q[0] for q in pts)/len(pts), sum(q[1] for q in pts)/len(pts))
    if 'highway' in t and g:
        h = t['highway']
        k = 0 if h.split('_')[0] in ('trunk', 'primary', 'secondary', 'tertiary') else 2 if h in ('footway', 'path', 'steps', 'pedestrian', 'cycleway', 'track', 'corridor') else 1
        yollar.append((k, soddalash(pts, .8)))
    elif 'building' in t and g and len(pts) > 3:
        p = pts[:-1]
        e_ = .6
        q = soddalash(p + [p[0]], e_)[:-1]
        while len(q) > 24: e_ *= 1.6; q = soddalash(p + [p[0]], e_)[:-1]
        if len(q) < 3: continue
        a = abs(yuza(q))
        uz = max(math.hypot(q[i][0]-q[i-1][0], q[i][1]-q[i-1][1]) for i in range(len(q)))
        ommaviy = t['building'] in ('public', 'commercial', 'retail', 'school', 'university', 'government', 'hotel', 'office') or nom
        dom = t['building'] in ('apartments', 'residential', 'dormitory') and a > 250 or (a > 450 and a < 2200 and uz > 35)
        tur = 1 if dom else 2 if (ommaviy and a > 200) or a > 900 else 0
        try: h = float(t['building:levels'])*3.2
        except Exception: h = (16 if dom else 9 if tur == 2 else 3.6 + (e['id'] % 3)*.5)
        tri = uchburchak(q)
        if tri: binolar.append((tur, h, q, tri))
    elif g and len(pts) > 3 and (t.get('natural') == 'water' or 'leisure' in t):
        q = soddalash(pts[:-1] + [pts[0]], 1.5)[:-1]
        if len(q) >= 3 and len(q) < 200:
            tri = uchburchak(q)
            if tri: yerlar.append((1 if t.get('natural') == 'water' else 0, q, tri))
    if 'waterway' in t and g: yollar.append((3, soddalash(pts, 1)))
    if nom and 'highway' not in t:
        joylar.append((nom[:28], c[0], c[1]))

def s(x): return struct.pack('>h', x)
def xz(p): return b''.join(struct.pack('>ff', *q) for q in p)
o = bytearray()
o += struct.pack('>i', len(yollar))
for k, p in yollar: o += bytes([k]) + s(len(p)) + xz(p)
o += struct.pack('>i', len(binolar))
for tur, h, q, tri in binolar:
    o += bytes([tur]) + struct.pack('>f', h) + bytes([len(q)]) + xz(q) + bytes([len(tri)]) + bytes(i for t in tri for i in t)
o += struct.pack('>i', len(yerlar))
for k, q, tri in yerlar: o += bytes([k]) + s(len(q)) + xz(q) + s(len(tri)) + b''.join(s(i) for t in tri for i in t)
o += struct.pack('>i', len(joylar))
for n, x, z in joylar:
    b = n.encode()
    o += s(len(b)) + b + struct.pack('>ff', x, z)
open('app/src/main/assets/shahar.bin', 'wb').write(o)
print(len(yollar), len(binolar), len(yerlar), len(joylar), len(o))
import collections; print(collections.Counter(b[0] for b in binolar))
for n, x, z in joylar:
    if any(w in n for w in ('Chorsu', 'Madras', 'Bobur', 'Universitet', 'hokim', 'Amin', 'teatri', 'Choyxona', 'Korzinka')): print(n, round(x), round(z))
