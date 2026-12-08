#!/usr/bin/env python3
"""Tao bo giao dien "modern" (son mai den + vien vang, kieu MMO hien dai) cho APK/iOS/HD.

Ve bang PIL o do phan giai cao (sieu lay mau 4x roi thu nho) nen goc bo tron muot,
anh net tren man dien thoai (mat do 3 diem anh / don vi logic).
Chay: python tools/gen_theme_modern.py  ->  hdclient/assets-hd/ui/modern/
"""
import os
from PIL import Image, ImageDraw, ImageFilter

OUT = os.path.join(os.path.dirname(os.path.abspath(__file__)), "..", "hdclient", "assets-hd", "ui", "modern")
SS = 4  # sieu lay mau


def lerp(a, b, t):
    return tuple(int(round(a[i] + (b[i] - a[i]) * t)) for i in range(len(a)))


def hexc(s, a=255):
    s = s.lstrip("#")
    return (int(s[0:2], 16), int(s[2:4], 16), int(s[4:6], 16), a)


def vgrad(size, stops):
    """Anh gradient doc; stops = [(t, rgba), ...]"""
    w, h = size
    im = Image.new("RGBA", size)
    px = im.load()
    for y in range(h):
        t = y / max(1, h - 1)
        for i in range(len(stops) - 1):
            t0, c0 = stops[i]
            t1, c1 = stops[i + 1]
            if t0 <= t <= t1:
                c = lerp(c0, c1, (t - t0) / max(1e-6, t1 - t0))
                break
        else:
            c = stops[-1][1]
        for x in range(w):
            px[x, y] = c
    return im


def rmask(size, box, r):
    m = Image.new("L", size, 0)
    ImageDraw.Draw(m).rounded_rectangle(box, r, fill=255)
    return m


def layer(base, fill_img, mask):
    base.alpha_composite(Image.composite(fill_img, Image.new("RGBA", base.size, (0, 0, 0, 0)), mask))


def over(im):
    """lop ve chong (ImageDraw ghi de diem anh, nen ve len lop rieng roi tron alpha)"""
    o = Image.new("RGBA", im.size, (0, 0, 0, 0))
    return o, ImageDraw.Draw(o)


def finish(im, n):
    return im.resize((n, n), Image.LANCZOS)


GOLD = [(0, hexc("FFE9A8")), (0.45, hexc("E8B85A")), (0.55, hexc("C98F34")), (1, hexc("8A5A1C"))]


def gold_ring(size, outer, width, r):
    """vien vang co do sang (bevel) quanh hop outer"""
    s = Image.new("RGBA", size, (0, 0, 0, 0))
    m = rmask(size, outer, r)
    x0, y0, x1, y1 = outer
    inner = (x0 + width, y0 + width, x1 - width, y1 - width)
    ImageDraw.Draw(m).rounded_rectangle(inner, max(1, r - width), fill=0)
    layer(s, vgrad(size, GOLD), m)
    return s


def frame(n=120, corner_px=36):
    """Khung popup/menu: nen son mai toi chuyen mau, vien vang 2 lop, hoa van goc."""
    S = n * SS
    im = Image.new("RGBA", (S, S), (0, 0, 0, 0))
    r = 10 * SS
    # vien den ngoai
    layer(im, Image.new("RGBA", (S, S), hexc("0B0705")), rmask((S, S), (0, 0, S - 1, S - 1), r + SS))
    # vien vang
    im.alpha_composite(gold_ring((S, S), (SS * 1, SS * 1, S - 1 - SS, S - 1 - SS), 4 * SS, r))
    # nen trong
    inner = (5 * SS, 5 * SS, S - 1 - 5 * SS, S - 1 - 5 * SS)
    layer(im, vgrad((S, S), [(0, hexc("3A2618")), (0.5, hexc("24170F")), (1, hexc("150D08"))]), rmask((S, S), inner, r - 4 * SS))
    # chi vang mong ben trong
    o, d = over(im)
    k = 9 * SS
    d.rounded_rectangle((k, k, S - 1 - k, S - 1 - k), r - 6 * SS, outline=hexc("B8863A", 150), width=SS)
    # hoa van goc: hinh thoi vang
    for cx, cy in ((k, k), (S - 1 - k, k), (k, S - 1 - k), (S - 1 - k, S - 1 - k)):
        q = 4 * SS
        d.polygon([(cx - q, cy), (cx, cy - q), (cx + q, cy), (cx, cy + q)], fill=hexc("F6D27A"), outline=hexc("6A4214"))
    im.alpha_composite(o)
    # bong sang mep tren
    hl = Image.new("RGBA", (S, S), (0, 0, 0, 0))
    ImageDraw.Draw(hl).rectangle((6 * SS, 6 * SS, S - 6 * SS, 6 * SS + 18 * SS), fill=(255, 230, 170, 26))
    im.alpha_composite(Image.composite(hl, Image.new("RGBA", (S, S)), rmask((S, S), inner, r - 4 * SS)))
    return finish(im, n)


def section(n=72):
    """Khung con: lom vao, toi hon, vien vang mo."""
    S = n * SS
    im = Image.new("RGBA", (S, S), (0, 0, 0, 0))
    r = 7 * SS
    layer(im, Image.new("RGBA", (S, S), hexc("6E4A22")), rmask((S, S), (0, 0, S - 1, S - 1), r))
    layer(im, vgrad((S, S), [(0, hexc("0E0906", 235)), (0.25, hexc("1A110B", 225)), (1, hexc("23170E", 220))]),
          rmask((S, S), (SS, SS, S - 1 - SS, S - 1 - SS), r - SS))
    # bong trong o tren (lom)
    sh = Image.new("RGBA", (S, S), (0, 0, 0, 0))
    ImageDraw.Draw(sh).rectangle((0, 0, S, 5 * SS), fill=(0, 0, 0, 90))
    sh = sh.filter(ImageFilter.GaussianBlur(3 * SS))
    im.alpha_composite(Image.composite(sh, Image.new("RGBA", (S, S)), rmask((S, S), (SS, SS, S - 1 - SS, S - 1 - SS), r - SS)))
    return finish(im, n)


def button(n=72, pressed=False):
    """Nut vang bong: vien nau dam, mat cong, vach sang tren."""
    S = n * SS
    im = Image.new("RGBA", (S, S), (0, 0, 0, 0))
    r = 9 * SS
    layer(im, Image.new("RGBA", (S, S), hexc("3C2208")), rmask((S, S), (0, 0, S - 1, S - 1), r))
    if pressed:
        stops = [(0, hexc("B47A28")), (0.5, hexc("D29A40")), (1, hexc("E8BC62"))]
    else:
        stops = [(0, hexc("FFF0B8")), (0.42, hexc("F4C863")), (0.58, hexc("E0A640")), (1, hexc("B7792A"))]
    layer(im, vgrad((S, S), stops), rmask((S, S), (2 * SS, 2 * SS, S - 1 - 2 * SS, S - 1 - 2 * SS), r - 2 * SS))
    o, d = over(im)
    if not pressed:
        d.rounded_rectangle((4 * SS, 3 * SS, S - 1 - 4 * SS, S // 2), r - 3 * SS, fill=(255, 255, 255, 46))
    d.rounded_rectangle((2 * SS, 2 * SS, S - 1 - 2 * SS, S - 1 - 2 * SS), r - 2 * SS, outline=(255, 246, 210, 120), width=SS)
    im.alpha_composite(o)
    return finish(im, n)


def banner(n=96):
    """Bang ten tieu de: son do, vien vang, hai dau vat."""
    S = n * SS
    im = Image.new("RGBA", (S, S), (0, 0, 0, 0))
    d = ImageDraw.Draw(im)
    m = 6 * SS
    # hai dau vat (duoi nhon)
    for side in (0, 1):
        x0 = 0 if side == 0 else S - 1
        sx = 1 if side == 0 else -1
        poly = [(x0, S * 0.22), (x0 + sx * 16 * SS, S * 0.22), (x0 + sx * 16 * SS, S * 0.78), (x0, S * 0.78), (x0 + sx * 7 * SS, S * 0.5)]
        d.polygon(poly, fill=hexc("5E120C"), outline=hexc("C98F34"))
    body = (m + 6 * SS, 0, S - 1 - m - 6 * SS, S - 1)
    layer(im, Image.new("RGBA", (S, S), hexc("0B0705")), rmask((S, S), body, 8 * SS))
    b1 = (body[0] + SS, SS, body[2] - SS, S - 1 - SS)
    im.alpha_composite(gold_ring((S, S), b1, 3 * SS, 7 * SS))
    b2 = (b1[0] + 3 * SS, b1[1] + 3 * SS, b1[2] - 3 * SS, b1[3] - 3 * SS)
    layer(im, vgrad((S, S), [(0, hexc("B5352A")), (0.5, hexc("8A1E16")), (1, hexc("54100B"))]), rmask((S, S), b2, 5 * SS))
    o, d2 = over(im)
    d2.line((b2[0] + 6 * SS, b2[1] + 2 * SS, b2[2] - 6 * SS, b2[1] + 2 * SS), fill=(255, 200, 160, 110), width=SS)
    im.alpha_composite(o)
    return finish(im, n)


def select(n=48):
    """Dong dang chon: dai vang trong suot, vien vang sang, vach trai."""
    S = n * SS
    im = Image.new("RGBA", (S, S), (0, 0, 0, 0))
    r = 6 * SS
    layer(im, vgrad((S, S), [(0, hexc("F6D27A", 120)), (0.5, hexc("D9A441", 90)), (1, hexc("A8731F", 120))]),
          rmask((S, S), (0, 0, S - 1, S - 1), r))
    o, d = over(im)
    d.rounded_rectangle((0, 0, S - 1, S - 1), r, outline=hexc("FFE29A"), width=int(1.5 * SS))
    d.rounded_rectangle((3 * SS, 4 * SS, 6 * SS, S - 1 - 4 * SS), 2 * SS, fill=hexc("FFF4CC"))
    im.alpha_composite(o)
    return finish(im, n)


def slot(n=60):
    """O do: lom toi, vien vang mo."""
    S = n * SS
    im = Image.new("RGBA", (S, S), (0, 0, 0, 0))
    r = 6 * SS
    layer(im, vgrad((S, S), GOLD), rmask((S, S), (0, 0, S - 1, S - 1), r))
    inner = (2 * SS, 2 * SS, S - 1 - 2 * SS, S - 1 - 2 * SS)
    m = rmask((S, S), (0, 0, S - 1, S - 1), r)
    ImageDraw.Draw(m).rounded_rectangle(inner, r - 2 * SS, fill=0)
    out = Image.new("RGBA", (S, S), (0, 0, 0, 0))
    layer(out, vgrad((S, S), GOLD), m)
    return finish(out, n)


THEME = """# Bo giao dien "modern": son mai den + vien vang, goc bo tron, anh net (mat do 3x).
# Tao bang tools/gen_theme_modern.py (ve bang code, khong lay anh ben ngoai). Bo mac dinh cua APK/iOS.
# Huong dan cac khoa: xem ../README.txt
frame.img=frame.png
frame.src=36
frame.corner=14
frame.fill=true
panel.img=frame.png
panel.src=36
panel.corner=12
panel.fill=true
section.img=section.png
section.src=24
section.corner=8
section.fill=true
slot.img=slot.png
slot.src=18
slot.corner=5
slot.corner_pct=25
banner.img=banner.png
banner.src=40
banner.corner=14
banner.fill=true
banner.pad=12
button.img=button.png
button.src=27
button.corner=9
button.fill=true
button_pressed.img=button_pressed.png
button_pressed.src=27
button_pressed.corner=9
button_pressed.fill=true
select.img=select.png
select.src=18
select.corner=6
select.fill=true
color.bg_top=2E1E13
color.bg_bottom=150D08
color.button_text=3A2208
"""


def main():
    os.makedirs(OUT, exist_ok=True)
    frame().save(os.path.join(OUT, "frame.png"))
    section().save(os.path.join(OUT, "section.png"))
    button().save(os.path.join(OUT, "button.png"))
    button(pressed=True).save(os.path.join(OUT, "button_pressed.png"))
    banner().save(os.path.join(OUT, "banner.png"))
    select().save(os.path.join(OUT, "select.png"))
    slot().save(os.path.join(OUT, "slot.png"))
    with open(os.path.join(OUT, "theme.properties"), "w", encoding="utf-8") as f:
        f.write(THEME)
    print("Da tao", os.path.normpath(OUT))


if __name__ == "__main__":
    main()
