"""Viet hoa chuoi hang (CONSTANT_String) trong cac file .class cua mot jar.
Chay:  python -I jar_viet_hoa.py <vao.jar> <ra.jar> <bang_dich.json> [lop_bo_qua.txt]
- Chi thay chuoi duoc tham chieu boi CONSTANT_String (khong dung ten lop/truong/phuong thuc).
- Lop trong danh sach bo qua (tien to, vd hero/skill/detail/) giu nguyen: do la enum/tu khoa
  duoc so khop voi du lieu XML/DB, dich se lam hong logic."""
import sys, struct, zipfile, json, shutil

def mutf8_dec(b):
    out = []; i = 0
    while i < len(b):
        c = b[i]
        if c < 0x80: out.append(c); i += 1
        elif c >> 5 == 6: out.append(((c & 0x1f) << 6) | (b[i+1] & 0x3f)); i += 2
        else: out.append(((c & 0x0f) << 12) | ((b[i+1] & 0x3f) << 6) | (b[i+2] & 0x3f)); i += 3
    return ''.join(map(chr, out)).encode('utf-16', 'surrogatepass').decode('utf-16')

def mutf8_enc(s):
    out = bytearray()
    for u in struct.unpack('>%dH' % (len(s.encode('utf-16-be')) // 2), s.encode('utf-16-be')):
        if 0 < u < 0x80: out.append(u)
        elif u < 0x800: out += bytes([0xc0 | (u >> 6), 0x80 | (u & 0x3f)])
        else: out += bytes([0xe0 | (u >> 12), 0x80 | ((u >> 6) & 0x3f), 0x80 | (u & 0x3f)])
    return bytes(out)

def patch_class(data, tr):
    n = struct.unpack('>H', data[8:10])[0]
    pos = 10; i = 1; entries = []; strs = set()
    while i < n:
        tag = data[pos]; start = pos
        if tag == 1:
            ln = struct.unpack('>H', data[pos+1:pos+3])[0]; pos += 3 + ln
        elif tag in (3, 4): pos += 5
        elif tag in (5, 6): pos += 9
        elif tag in (7, 16, 19, 20): pos += 3
        elif tag == 8: strs.add(struct.unpack('>H', data[pos+1:pos+3])[0]); pos += 3
        elif tag in (9, 10, 11, 12, 17, 18): pos += 5
        elif tag == 15: pos += 4
        else: raise ValueError('tag %d' % tag)
        entries.append((i, tag, start, pos))
        i += 2 if tag in (5, 6) else 1
    out = bytearray(data[:10]); changed = 0
    for idx, tag, s, e in entries:
        if tag == 1 and idx in strs:
            txt = mutf8_dec(data[s+3:e])
            if txt in tr:
                nb = mutf8_enc(tr[txt])
                out += bytes([1]) + struct.pack('>H', len(nb)) + nb; changed += 1; continue
        out += data[s:e]
    out += data[pos:]
    return bytes(out), changed

def main():
    src, dst, tfile = sys.argv[1:4]
    skip = []
    if len(sys.argv) > 4:
        skip = [l.strip() for l in open(sys.argv[4], encoding='utf-8') if l.strip() and not l.startswith('#')]
    tr = json.load(open(tfile, encoding='utf-8'))
    zin = zipfile.ZipFile(src)
    tmp = dst + '.tmp'
    zout = zipfile.ZipFile(tmp, 'w', zipfile.ZIP_DEFLATED)
    total = 0; classes = 0
    for info in zin.infolist():
        data = zin.read(info.filename)
        if info.filename.endswith('.class') and not any(info.filename.startswith(p) for p in skip):
            data, c = patch_class(data, tr)
            if c: total += c; classes += 1
        zi = zipfile.ZipInfo(info.filename, info.date_time); zi.compress_type = zipfile.ZIP_DEFLATED
        zi.external_attr = info.external_attr
        zout.writestr(zi, data)
    zout.close(); zin.close()
    shutil.move(tmp, dst)
    print('da thay', total, 'chuoi trong', classes, 'lop')

if __name__ == '__main__':
    main()
