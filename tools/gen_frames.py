import sys, zipfile, json, io, os
from PIL import Image
jar, out = sys.argv[1], sys.argv[2]
z = zipfile.ZipFile(jar)
base = os.path.join(out, "assets/patpatpolymer")
tex = Image.open(io.BytesIO(z.read("assets/patpat/textures/default/patpat.png"))).convert("RGBA")
W,H = tex.size; frames = 5; fw = W//frames
os.makedirs(f"{base}/textures/item", exist_ok=True)
os.makedirs(f"{base}/items", exist_ok=True)
os.makedirs(f"{base}/models/item", exist_ok=True)
os.makedirs(f"{base}/sounds", exist_ok=True)
for i in range(frames):
    tex.crop((i*fw,0,(i+1)*fw,H)).save(f"{base}/textures/item/pat_{i}.png")
    json.dump({"model":{"type":"minecraft:model","model":f"patpatpolymer:item/pat_{i}"}}, open(f"{base}/items/pat_{i}.json","w"))
    json.dump({"parent":"minecraft:item/generated","textures":{"layer0":f"patpatpolymer:item/pat_{i}"}}, open(f"{base}/models/item/pat_{i}.json","w"))
snd={"pat":{"sounds":["patpatpolymer:pat", "patpatpolymer:pat1", "patpatpolymer:pat2"]}}
json.dump(snd, open(f"{base}/sounds.json","w"), indent=1)
for n in ["pat","pat1","pat2"]:
    open(f"{base}/sounds/{n}.ogg","wb").write(z.read(f"assets/patpat/sounds/{n}.ogg"))
print(f"generated {frames} frames ({fw}x{H}) + sounds -> {base}")
