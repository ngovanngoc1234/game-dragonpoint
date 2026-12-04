import os, re, sys, glob, collections
SRV = sys.argv[1]
H = os.path.join(SRV, 'downloads/highend')
def exists(folder, i, ext):
    return os.path.isfile(os.path.join(H, folder, f"{i}.{ext}"))
def load(path):
    raw = open(path, 'rb').read()
    try: txt = raw.decode('utf-8')
    except UnicodeDecodeError: txt = raw.decode('gbk', 'ignore')
    out = []
    for blk in re.findall(r'<data>(.*?)</data>', txt, re.S):
        d = dict((m.group(1), m.group(2).strip()) for m in re.finditer(r'<(\w+)>([^<]*)</\1>', blk))
        out.append(d)
    return out
missing = collections.defaultdict(list)
def chk(kind, d, field, folder, ext):
    v = d.get(field)
    if v in (None, '', '-1', '0'): return
    if not exists(folder, v, ext):
        missing[(kind, field, folder, ext)].append((d.get('id'), d.get('name'), v))
G = os.path.join(SRV, 'res/data/goods')
files = [f for f in glob.glob(G + '/**/*.xml', recursive=True)]
total = 0
for f in sorted(files):
    rel = os.path.relpath(f, G)
    items = load(f); total += len(items)
    for d in items:
        chk(rel, d, 'miniImageID', 'prop', 'png')
        chk(rel, d, 'iconID', 'prop', 'png')
        chk(rel, d, 'icon', 'prop', 'png')
        if rel.startswith('weapon'):
            chk(rel, d, 'equipmentImageID', 'weapon', 'png')
            chk(rel, d, 'animationID', 'weapon', 'anu')
            chk(rel, d, 'weaponLight', 'weaponattack', 'png')
            chk(rel, d, 'lightAnimation', 'weaponattack', 'anu')
        elif rel.startswith('armor'):
            chk(rel, d, 'equipmentImageID', 'equip', 'png')
            chk(rel, d, 'animationID', 'equip', 'anu')
for d in load(os.path.join(SRV, 'res/data/pet/pet.xml')):
    chk('pet', d, 'iconID', 'prop', 'png'); chk('pet', d, 'imageID', 'pet', 'png'); chk('pet', d, 'animationID', 'pet', 'anu')
print('items scanned', total)
missing_count = sum(len(v) for v in missing.values())
print('missing references', missing_count)
for k, v in missing.items():
    ids = sorted(set(x[2] for x in v))
    print(f"{k}: {len(v)} entries, {len(ids)} distinct missing ids: {ids[:25]}")
sys.exit(1 if missing_count else 0)

