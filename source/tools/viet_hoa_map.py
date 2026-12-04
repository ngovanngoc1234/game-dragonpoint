"""Viet hoa ten ban do trong server/res/maps/model/*.map.
Uu tien ten tieng Viet da co trong res/maps/world/*.xml (theo mapID), con lai dung map_names_vi.json.
Chay: python -I viet_hoa_map.py <thu_muc_server>"""
import os, sys, re, json, struct
srv = sys.argv[1]
here = os.path.dirname(os.path.abspath(__file__))
dic = json.load(open(os.path.join(here, 'map_names_vi.json'), encoding='utf-8'))
HAN = re.compile(r'[一-鿿]')
known = {}
for dp, dn, fn in os.walk(os.path.join(srv, 'res', 'maps', 'world')):
    for f in fn:
        if f.endswith('.xml'):
            t = open(os.path.join(dp, f), encoding='utf-8').read()
            for blk in re.findall(r'<data>(.*?)</data>', t, re.S):
                mid = re.search(r'<mapID>(\d+)</mapID>', blk); nm = re.search(r'<name>([^<]+)</name>', blk)
                if mid and nm and not HAN.search(nm.group(1)): known[mid.group(1)] = nm.group(1).strip()
mdir = os.path.join(srv, 'res', 'maps', 'model')
done = left = 0
for f in os.listdir(mdir):
    if not f.endswith('.map'): continue
    p = os.path.join(mdir, f); mid = f[:-4]
    b = open(p, 'rb').read()
    ln = struct.unpack('>H', b[12:14])[0]
    old = b[14:14 + ln].decode('utf-16-be')
    if not HAN.search(old): continue
    new = known.get(mid) or dic.get(old)
    if not new: left += 1; print('chua dich:', mid, old); continue
    nb = new.encode('utf-16-be')
    if not os.path.exists(p + '.bak'): open(p + '.bak', 'wb').write(b)
    open(p, 'wb').write(b[:12] + struct.pack('>H', len(nb)) + nb + b[14 + ln:])
    done += 1
print('da dich', done, 'ban do, con', left)
