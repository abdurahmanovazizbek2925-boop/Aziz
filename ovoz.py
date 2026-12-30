import re, json, numpy as np, torch, scipy.io.wavfile
from transformers import VitsModel, AutoTokenizer
from matn import V
def kir(s):
    s = re.sub("[‘’ʻʼ]", "'", s.lower())
    for a, b in (("o'", "ў"), ("g'", "ғ"), ("sh", "ш"), ("ch", "ч"), ("yo", "ё"), ("yu", "ю"), ("ya", "я"), ("ye", "е")): s = s.replace(a, b)
    s = re.sub(r"(?<![a-zа-яўғ])e", "э", s).replace("'", "ъ")
    return s.translate(str.maketrans("abdefghijklmnopqrstuvxyz", "абдэфгҳижклмнопқрстувхйз")).replace("э", "э")
def kirill(s):   # so'z ichidagi e -> е
    return re.sub(r"(?<=[а-яўғқҳ])э", "е", kir(s))
n = "facebook/mms-tts-uzb-script_cyrillic"
m = VitsModel.from_pretrained(n).eval(); tk = AutoTokenizer.from_pretrained(n)
R = m.config.sampling_rate
T = {}
for k, (_, _, gaplar) in V.items():
    torch.manual_seed(7); q = [np.zeros(int(R*.6), 'float32')]; t = .6; T[k] = []
    for g in gaplar:
        with torch.no_grad(): w = m(**tk(kirill(g), return_tensors='pt')).waveform[0].numpy()
        T[k].append((t, len(w)/R)); gap = np.zeros(int(R*.45), 'float32'); q += [w, gap]; t += (len(w)+len(gap))/R
    q.append(np.zeros(int(R*1.2), 'float32'))
    scipy.io.wavfile.write(k + '.wav', R, np.concatenate(q))
    T[k + '_sek'] = t + 1.2
    print(k, T[k + '_sek'])
json.dump(T, open('vaqt.json', 'w'))
