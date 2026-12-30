import re, sys, json, subprocess, numpy as np, scipy.io.wavfile, torch
from transformers import VitsModel, AutoTokenizer
from hikoyalar import V
def kir(s):
    s = re.sub("[‘’ʻʼ]", "'", s.lower())
    for a, b in (("o'", "ў"), ("g'", "ғ"), ("sh", "ш"), ("ch", "ч"), ("yo", "ё"), ("yu", "ю"), ("ya", "я"), ("ye", "е")): s = s.replace(a, b)
    s = re.sub(r"(?<![a-zа-яўғ])e", "э", s).replace("'", "ъ")
    s = s.translate(str.maketrans("abdefghijklmnopqrstuvxyz", "абдэфгҳижклмнопқрстувхйз"))
    return re.sub(r"(?<=[а-яўғқҳ])э", "е", s)
# ovoz balandligi: ota past, ona va bolalar baland, ajdar juda past
P = dict(h=1.0, d=.84, o=1.24, b=1.16, q=1.34, a=.72, y=.8, m=1.1, n=1.06, x=.92, u=.88, v=.9, c=1.12, k=1.28, z=.76)
m = VitsModel.from_pretrained("facebook/mms-tts-uzb-script_cyrillic").eval()
tk = AutoTokenizer.from_pretrained("facebook/mms-tts-uzb-script_cyrillic")
R = m.config.sampling_rate
INTRO = 2.0
nom, qism, joy, cta, satr = V[sys.argv[1]]
q = [np.zeros(int(R*INTRO), 'float32')]; t = 0.0; T = []
torch.manual_seed(7)
for kim, act, matn in satr:
    with torch.no_grad(): w = m(**tk(kir(matn), return_tensors='pt')).waveform[0].numpy()
    k = P[kim]
    if k != 1:
        w = np.frombuffer(subprocess.run(['ffmpeg', '-v', 'error', '-f', 'f32le', '-ar', str(R), '-ac', '1', '-i', '-',
            '-af', f'asetrate={int(R*k)},aresample={R},atempo={1/k:.4f}', '-f', 'f32le', '-'], input=w.tobytes(), capture_output=True, check=True).stdout, 'f4')
    T.append((t, len(w)/R)); gap = np.zeros(int(R*.35), 'float32'); q += [w.astype('float32'), gap]; t += (len(w)+len(gap))/R
q.append(np.zeros(int(R*1.5), 'float32'))
scipy.io.wavfile.write('ovoz.wav', R, np.concatenate(q))
json.dump({'satr': T, 'sek': INTRO + t + 1.5, 'intro': INTRO}, open('vaqt.json', 'w'))
print(sys.argv[1], INTRO + t + 1.5)
