import torch, scipy.io.wavfile
from transformers import VitsModel, AutoTokenizer
n = "facebook/mms-tts-uzb-script_cyrillic"
m = VitsModel.from_pretrained(n); t = AutoTokenizer.from_pretrained(n)
m.speaking_rate = 1.15
gaplar = ["Бугун сени тўхтатаман, чол!", "Қани, уриниб кўр, қизалоқ!", "Музинг менга пашша ҳам эмас!",
 "Жуда шошяпсан!", "Қишлоғимни музлатган сенсан!", "Тўхта! Уни мен музлатмаганман!", "Унда ким қилди? Гапир!",
 "Орқангга қара! У уйғонди!", "Қоч! Мен уни ушлаб тураман!", "Йўқ! Бирга тугатамиз!", "Мана сенга, махлуқ!",
 "Ёмон урмадинг, қизалоқ.", "Раҳмат, чол."]
torch.manual_seed(1)
for i, g in enumerate(gaplar):
    with torch.no_grad():
        scipy.io.wavfile.write(f"out/l{i}.wav", m.config.sampling_rate, m(**t(g, return_tensors="pt")).waveform[0].numpy())
