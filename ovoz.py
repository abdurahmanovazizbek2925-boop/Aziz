import asyncio, json, subprocess, wave, numpy as np, edge_tts
import sys, os, time
from hikoya import V
R, FPS = 44100, 24
# Madina - ayol ovozi, Sardor - erkak ovozi; bolalar uchun ohang ko'tariladi
# kim: (ovoz, tezlik, ohang)
OVOZ = dict(h=('Sardor', '-4%', '-4Hz'), o=('Madina', '+2%', '+0Hz'), d=('Sardor', '+0%', '-12Hz'), v=('Sardor', '-10%', '-26Hz'),
    b=('Madina', '+6%', '+18Hz'), q=('Madina', '+6%', '+32Hz'), x=('Madina', '-12%', '-18Hz'), m=('Sardor', '+8%', '+22Hz'),
    n=('Sardor', '+6%', '+38Hz'), z=('Sardor', '-10%', '-38Hz'))

async def bitta(fayl, kim, matn):
    ovoz, tez, ohang = OVOZ[kim]
    for urinish in range(5):
        try:
            c = edge_tts.Communicate(matn, 'uz-UZ-%sNeural' % ovoz, rate=tez, pitch=ohang, boundary='WordBoundary')
            soz = []
            with open(fayl, 'wb') as f:
                async for x in c.stream():
                    if x['type'] == 'audio': f.write(x['data'])
                    elif x['type'] == 'WordBoundary': soz.append((x['offset']/1e7, x['duration']/1e7, x['text']))
            return soz
        except Exception as e:
            print(e); time.sleep(5 + urinish*10)
    raise SystemExit('ovoz olinmadi')

async def bir(vid):
    satr = V[vid][5]; kl = []
    for kim, act, matn in satr:
        soz = await bitta('g.mp3', kim, matn)
        af = 'aecho=0.8:0.7:90|180:0.45|0.3' if kim == 'x' else 'anull'
        w = np.frombuffer(subprocess.run(['ffmpeg', '-v', 'error', '-i', 'g.mp3', '-af', af, '-f', 'f32le', '-ac', '1', '-ar', str(R), '-'], capture_output=True, check=True).stdout, 'f4')
        kl.append((soz, w))
    jami = .5 + 1.6 + .35*len(kl) + sum(len(w) for _, w in kl)/R
    pauza = .35 + max(0, 37 - jami)/len(kl)
    q, T, t = [np.zeros(int(R*.5), 'float32')], [], .5
    for soz, w in kl:
        T.append({'s': t, 'd': len(w)/R, 'soz': [(t+a, d, x) for a, d, x in soz]})
        gap = np.zeros(int(R*pauza), 'float32'); q += [w, gap]; t += (len(w)+len(gap))/R
    q.append(np.zeros(int(R*1.6), 'float32')); v = np.concatenate(q)
    if len(v)/R > 60:   # 60 soniyadan oshsa biroz tezlashtiriladi
        k = len(v)/R/59
        v = np.frombuffer(subprocess.run(['ffmpeg', '-v', 'error', '-f', 'f32le', '-ar', str(R), '-ac', '1', '-i', '-', '-af', 'atempo=%.4f' % k, '-f', 'f32le', '-'], input=v.tobytes(), capture_output=True, check=True).stdout, 'f4')
        for s_ in T: s_['s'] /= k; s_['d'] /= k; s_['soz'] = [(a/k, d/k, x) for a, d, x in s_['soz']]
    hop = R//24
    amp = np.array([np.sqrt(np.mean(v[i:i+hop]**2)) for i in range(0, len(v), hop)])
    amp = np.clip(amp/(np.percentile(amp, 95)+1e-6), 0, 1)
    json.dump({'satr': T, 'sek': len(v)/R, 'amp': [round(float(a), 3) for a in amp]}, open('ovozlar/%s.json' % vid, 'w'))
    with wave.open('ovozlar/%s.wav' % vid, 'wb') as f:
        f.setnchannels(1); f.setsampwidth(2); f.setframerate(R); f.writeframes((np.clip(v, -1, 1)*32767).astype('<i2').tobytes())
    print(vid, len(v)/R)

async def main():
    os.makedirs('ovozlar', exist_ok=True)
    for vid in (sys.argv[1:] or V): await bir(vid)
asyncio.run(main())
