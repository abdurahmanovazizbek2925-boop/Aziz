import json, gzip, time, urllib.request, urllib.parse, os
os.makedirs("data", exist_ok=True)
# Namangan markazi atrofi (janub, g'arb, shimol, sharq)
B = "40.990,71.655,41.012,71.685"
Q = f'''[out:json][timeout:180];(way["building"]({B});way["highway"]({B});way["leisure"~"park|garden|pitch|stadium"]({B});
way["natural"="water"]({B});way["waterway"]({B});nwr["name"]["amenity"]({B});nwr["name"]["tourism"]({B});nwr["name"]["historic"]({B});
nwr["name"]["shop"]({B});nwr["name"]["leisure"]({B}););out geom;'''
for url in ["https://overpass-api.de/api/interpreter", "https://overpass.kumi.systems/api/interpreter",
            "https://maps.mail.ru/osm/tools/overpass/api/interpreter"] * 3:
    try:
        req = urllib.request.Request(url, urllib.parse.urlencode({"data": Q}).encode(), {"User-Agent": "namangan-game/1.0"})
        d = json.load(urllib.request.urlopen(req, timeout=240))
        assert len(d["elements"]) > 100
        with gzip.open("data/osm.json.gz", "wt") as f:
            json.dump(d, f, ensure_ascii=False)
        print(len(d["elements"]))
        break
    except Exception as e:
        print(url, e); time.sleep(20)
else:
    raise SystemExit("OSM olinmadi")
