"""Dat ten dich chuyen (destMapNName) trong transmit.xml theo ten ban do (.map) da Viet hoa."""
import os, sys, re, struct
srv = sys.argv[1]
mdir = os.path.join(srv, 'res', 'maps', 'model')
def mapname(mid):
    p = os.path.join(mdir, mid + '.map')
    if not os.path.exists(p): return None
    b = open(p, 'rb').read(); ln = struct.unpack('>H', b[12:14])[0]
    return b[14:14 + ln].decode('utf-16-be')
p = os.path.join(srv, 'res', 'maps', 'transmit', 'transmit.xml')
t = open(p, encoding='utf-8').read(); n = 0
def fix(blk):
    global n
    s = blk.group(0)
    for k, mid in re.findall(r'<destMap(\d+)ID>(\d+)</destMap\1ID>', s):
        nm = mapname(mid)
        if nm:
            s2 = re.sub(r'(<destMap%sName>)[^<]*(</destMap%sName>)' % (k, k), lambda m: m.group(1) + nm + m.group(2), s)
            if s2 != s: n += 1; s = s2
    return s
t = re.sub(r'<data>.*?</data>', fix, t, flags=re.S)
open(p, 'w', encoding='utf-8').write(t)
print('cap nhat', n, 'ten dich chuyen')
