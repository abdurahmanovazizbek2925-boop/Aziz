import asyncio, json, subprocess, wave, numpy as np, edge_tts
from matn import S
R, FPS = 44100, 24
# Madina - ayol ovozi, Sardor - erkak ovozi; bolalar uchun ohang ko'tariladi
OVOZ = dict(h='Sardor', o='Madina', d='Sardor', q='Madina', b='Madina', x='Madina')

async def bitta(i, kim, tez, ohang, matn):
    c = edge_tts.Communicate(matn, 'uz-UZ-%sNeural' % OVOZ[kim], rate=tez, pitch=ohang, boundary='WordBoundary')
    soz = []
    with open('g%d.mp3' % i, 'wb') as f:
        async for x in c.stream():
            if x['type'] == 'audio': f.write(x['data'])
            elif x['type'] == 'WordBoundary': soz.append((x['offset']/1e7, x['duration']/1e7, x['text']))
    return soz

async def main():
    q, T, t = [], [], 0.0
    def jim(s):
        nonlocal t
        q.append(np.zeros(int(R*s), 'float32')); t += len(q[-1])/R
    kliplar = []
    for i, (kim, tez, ohang, matn, _) in enumerate(S):
        soz = await bitta(i, kim, tez, ohang, matn)
        af = 'aecho=0.8:0.7:90|180:0.45|0.3' if kim == 'x' else 'anull'
        w = np.frombuffer(subprocess.run(['ffmpeg', '-v', 'error', '-i', 'g%d.mp3' % i, '-af', af, '-f', 'f32le', '-ac', '1', '-ar', str(R), '-'],
                                         capture_output=True, check=True).stdout, 'f4')
        kliplar.append((soz, w))
    pauza = [1.1 if i in (0, 4, 6) else .35 for i in range(len(S))]
    jami = .5 + 1.6 + sum(pauza) + sum(len(w) for _, w in kliplar)/R
    qoshimcha = max(0, 38 - jami)/len(S)   # video 35-60 soniya bo'lishi uchun
    jim(.5)
    for i, (soz, w) in enumerate(kliplar):
        T.append({'s': t, 'd': len(w)/R, 'soz': [(t+a, d, x) for a, d, x in soz]})
        q.append(w); t += len(w)/R
        jim(pauza[i] + qoshimcha)
    jim(1.6)
    v = np.concatenate(q)
    hop = R//FPS
    amp = np.array([np.sqrt(np.mean(v[i:i+hop]**2)) if len(v[i:i+hop]) else 0 for i in range(0, len(v), hop)])
    amp = np.clip(amp/(np.percentile(amp, 95)+1e-6), 0, 1)
    json.dump({'satr': T, 'sek': len(v)/R, 'amp': [round(float(a), 3) for a in amp]}, open('vaqt.json', 'w'))
    with wave.open('ovoz.wav', 'wb') as f:
        f.setnchannels(1); f.setsampwidth(2); f.setframerate(R); f.writeframes((np.clip(v, -1, 1)*32767).astype('<i2').tobytes())
    print('sek', len(v)/R)
    assert 35 <= len(v)/R <= 60, 'uzunlik 35-60 soniya emas'
asyncio.run(main())
