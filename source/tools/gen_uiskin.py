"""Sinh bo skin anh 9 manh cho UiSkin (source/client_res/uiskin/*.png).
Moi anh: 4 goc giu nguyen, 4 canh + giua lap lai (MIDP khong co phong to anh), nen phan giua la van go
deu mau (khong do mau doc) de lap khong lo vet. Nut / tab van ve bang code (do mau doc khong lap duoc).
Chay: python tools/gen_uiskin.py   (can Pillow)
Muon thay bang anh ve tay: giu dung ten file va do day vien ghi trong UiSkin.NINE."""
import os, random
from PIL import Image, ImageDraw

OUT = os.path.join(os.path.dirname(__file__), '..', 'client_res', 'uiskin')
random.seed(7)

def mix(a, b, t):
    return tuple(int(a[i] + (b[i] - a[i]) * t) for i in range(3))

def hexc(v):
    return ((v >> 16) & 255, (v >> 8) & 255, v & 255)

def rounded_mask(w, h, r):
    m = Image.new('L', (w * 4, h * 4), 0)
    ImageDraw.Draw(m).rounded_rectangle((0, 0, w * 4 - 1, h * 4 - 1), r * 4, fill=255)
    return m.resize((w, h), Image.LANCZOS)

def wood(w, h, top, bot, grain=10):
    im = Image.new('RGB', (w, h))
    px = im.load()
    rows = [random.randint(-grain, grain) for _ in range(h)]
    for y in range(h):
        base = mix(top, bot, y / max(1, h - 1))
        for x in range(w):
            n = rows[y] // 2 + random.randint(-3, 3)
            px[x, y] = tuple(max(0, min(255, c + n)) for c in base)
    return im

def rim(im, layers, r):
    """layers: list of colors from outside in, 1px each, on rounded shape"""
    w, h = im.size
    out = Image.new('RGBA', (w, h), (0, 0, 0, 0))
    for i, c in enumerate(layers):
        m = rounded_mask(w - 2 * i, h - 2 * i, max(1, r - i))
        layer = Image.new('RGBA', (w - 2 * i, h - 2 * i), c + (255,))
        out.paste(layer, (i, i), m)
    k = len(layers)
    m = rounded_mask(w - 2 * k, h - 2 * k, max(1, r - k))
    out.paste(im.crop((k, k, w - k, h - k)).convert('RGBA'), (k, k), m)
    return out

def ornament(d, x, y, sx, sy, gold=(242, 196, 99), dark=(122, 82, 34)):
    # goc hoa van: tam giac vang + hat kim cuong
    for i in range(7):
        d.line((x, y + sy * i, x + sx * (6 - i), y + sy * i), fill=dark)
    for i in range(5):
        d.line((x + sx, y + sy * (i + 1), x + sx * (5 - i), y + sy * (i + 1)), fill=(200, 146, 63))
    cx, cy = x + sx * 3, y + sy * 3
    d.polygon([(cx, cy - 2), (cx + 2, cy), (cx, cy + 2), (cx - 2, cy)], fill=gold)

def save(im, name):
    # alpha chi 0 hoac 255: client HD xoa lop giao dien bang mau khoa, diem ban trong suot se tron
    # voi mau khoa thanh vien tim -> bo ban trong suot o mep bo goc
    a = im.getchannel('A').point(lambda v: 255 if v >= 128 else 0)
    im.putalpha(a)
    im.save(os.path.join(OUT, name + '.png'))

def panel():
    w = h = 112   # vien 16, giua 80x80: it lenh ve khi lap
    im = rim(wood(w, h, hexc(0x2A1F16), hexc(0x2A1F16), 12), [(10, 6, 4), (200, 146, 63), (122, 82, 34), (59, 44, 31)], 12)
    d = ImageDraw.Draw(im)
    ornament(d, 3, 3, 1, 1); ornament(d, w - 4, 3, -1, 1); ornament(d, 3, h - 4, 1, -1); ornament(d, w - 4, h - 4, -1, -1)
    # vach sang tren
    d.line((14, 2, w - 15, 2), fill=(255, 226, 150))
    save(im, 'panel')

def frame():
    w = h = 72    # vien 10
    im = rim(wood(w, h, hexc(0x221810), hexc(0x221810), 6), [(10, 6, 4), (106, 74, 46), (52, 38, 26)], 8)
    save(im, 'frame')

def button(name, top, bot):
    w, h = 32, 24
    g = Image.new('RGB', (w, h))
    d0 = ImageDraw.Draw(g)
    for y in range(h):
        c = mix(hexc(top), hexc(bot), y / (h - 1))
        if y < h // 2:
            c = mix(c, (255, 255, 255), 0.18 * (1 - y / (h / 2)))
        d0.line((0, y, w, y), fill=c)
    im = rim(g, [(74, 46, 20), (122, 82, 34)], 7)
    d = ImageDraw.Draw(im)
    d.line((6, 2, w - 7, 2), fill=(255, 244, 210))
    d.line((6, h - 3, w - 7, h - 3), fill=mix(hexc(bot), (60, 30, 10), 0.4))
    im.save(os.path.join(OUT, name + '.png'))

def tab(name, sel):
    w, h = 24, 20
    if sel:
        g = wood(w, h, hexc(0x9A3022), hexc(0x4E120C), 4)
        im = rim(g, [(10, 6, 4), (200, 146, 63)], 6)
        ImageDraw.Draw(im).line((5, 2, w - 6, 2), fill=(242, 196, 99))
    else:
        g = wood(w, h, hexc(0x3A2B1E), hexc(0x241A12), 4)
        im = rim(g, [(10, 6, 4), (92, 65, 41)], 6)
    im.save(os.path.join(OUT, name + '.png'))

def slot():
    w = h = 24    # vien 5
    g = wood(w, h, hexc(0x3A2B1E), hexc(0x3A2B1E), 3)
    d0 = ImageDraw.Draw(g)
    d0.line((2, 2, w - 3, 2), fill=(22, 15, 10)); d0.line((2, 2, 2, h - 3), fill=(22, 15, 10))   # bong trong = o lom
    d0.line((2, h - 3, w - 3, h - 3), fill=(78, 60, 42)); d0.line((w - 3, 2, w - 3, h - 3), fill=(78, 60, 42))
    im = rim(g, [(12, 8, 6), (90, 68, 48)], 3)
    save(im, 'slot')

if __name__ == '__main__':
    os.makedirs(OUT, exist_ok=True)
    for f in os.listdir(OUT):
        os.remove(os.path.join(OUT, f))
    panel(); frame(); slot()
    print('Da ghi', sorted(os.listdir(OUT)))
