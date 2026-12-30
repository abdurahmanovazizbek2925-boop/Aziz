import torch, numpy, scipy.io.wavfile
from transformers import VitsModel, AutoTokenizer
n = "facebook/mms-tts-uzb-script_cyrillic"
m = VitsModel.from_pretrained(n); t = AutoTokenizer.from_pretrained(n)
gaplar = ["Лаббай, эшитаман.", "Тасдиқланди.",
          "Мен сизнинг шахсий ёрдамчингизман. Бугун сизга қандай ёрдам бера оламан?",
          "Қор ёғаётган кўчада кичкина бола уйига шошиб кетаётган эди."]
torch.manual_seed(1)
q = []
for g in gaplar:
    with torch.no_grad():
        q += [m(**t(g, return_tensors="pt")).waveform[0].numpy(), numpy.zeros(int(m.config.sampling_rate * 0.6), "float32")]
scipy.io.wavfile.write("n.wav", m.config.sampling_rate, numpy.concatenate(q))
