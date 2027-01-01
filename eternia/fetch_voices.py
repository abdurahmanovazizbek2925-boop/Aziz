import json,pathlib,urllib.request
root=pathlib.Path(__file__).parent
for k,u in json.loads((root/'voices.json').read_text()).items():
    f=root/'voices'/f'{k}.mp3'
    if f.exists(): continue
    try: f.write_bytes(urllib.request.urlopen(u,timeout=60).read()); print('yuklandi',k)
    except Exception as e: print('::warning::ovoz yuklanmadi',k,e)
