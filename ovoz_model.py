# facebook/mms-tts-uzb modelini ONNX ga o'giradi
import os, json, shutil, torch, numpy as np, onnxruntime
from huggingface_hub import hf_hub_download
from transformers import VitsModel

n = "facebook/mms-tts-uzb-script_cyrillic"
out = "app/src/main/assets/mms"
os.makedirs(out, exist_ok=True)
m = VitsModel.from_pretrained(n).eval()

class O(torch.nn.Module):
    def __init__(s): super().__init__(); s.m = m
    def forward(s, input_ids, attention_mask): return s.m(input_ids=input_ids, attention_mask=attention_mask).waveform

x = torch.tensor([[0, 5] * 20 + [0]])
torch.onnx.export(O(), (x, torch.ones_like(x)), out + "/model.onnx", opset_version=17,
                  input_names=["input_ids", "attention_mask"], output_names=["waveform"],
                  dynamic_axes={"input_ids": {0: "b", 1: "t"}, "attention_mask": {0: "b", 1: "t"}, "waveform": {0: "b", 1: "s"}})
shutil.copy(hf_hub_download(n, "vocab.json"), out + "/vocab.json")

s = onnxruntime.InferenceSession(out + "/model.onnx")
uzunlik = []
for k in (7, 90):
    y = np.tile(np.array([0, 5], np.int64), k)[None, :]
    uzunlik.append(s.run(None, {"input_ids": y, "attention_mask": np.ones_like(y)})[0].shape[1])
print("TEKSHIRUV", uzunlik, os.path.getsize(out + "/model.onnx"))
assert uzunlik[1] > uzunlik[0] * 3
