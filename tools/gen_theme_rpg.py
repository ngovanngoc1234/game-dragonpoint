#!/usr/bin/env python3
"""Tao bo giao dien "rpg" tu Kenney UI Pack - RPG Expansion (CC0, https://kenney.nl/assets/ui-pack-rpg-expansion).

Chay: python tools/gen_theme_rpg.py <thu muc PNG cua goi Kenney>  ->  hdclient/assets-hd/ui/rpg/

Anh Kenney co cac vet khia (notch) rai rac tren canh; keo gian 9 manh se keo dai vet khia thanh vach.
Nen moi anh duoc "lam sach": giu 4 goc goc (c x c), canh lay 1 hang/cot khong co vet khia, giua lay 1 diem.
"""
import os
import sys
from PIL import Image

OUT = os.path.join(os.path.dirname(os.path.abspath(__file__)), "..", "hdclient", "assets-hd", "ui", "rpg")


def load(src, name):
    return Image.open(os.path.join(src, name + ".png")).convert("RGBA")


def clean9(im, c, sx, sy):
    """Anh (2c+1)x(2c+1): goc c x c tu anh goc, canh = cot sx / hang sy, giua = diem (sx, sy)."""
    w, h = im.size
    n = 2 * c + 1
    o = Image.new("RGBA", (n, n))
    o.paste(im.crop((0, 0, c, c)), (0, 0))
    o.paste(im.crop((w - c, 0, w, c)), (c + 1, 0))
    o.paste(im.crop((0, h - c, c, h)), (0, c + 1))
    o.paste(im.crop((w - c, h - c, w, h)), (c + 1, c + 1))
    o.paste(im.crop((sx, 0, sx + 1, c)), (c, 0))              # canh tren
    o.paste(im.crop((sx, h - c, sx + 1, h)), (c, c + 1))      # canh duoi
    o.paste(im.crop((0, sy, c, sy + 1)), (0, c))              # canh trai
    o.paste(im.crop((w - c, sy, w, sy + 1)), (c + 1, c))      # canh phai
    o.paste(im.crop((sx, sy, sx + 1, sy + 1)), (c, c))        # giua
    return o


def recolor(im, src_rgb, dst_rgba):
    """Doi moi diem dung mau src_rgb (nen ben trong) thanh dst_rgba (co the trong suot)."""
    px = im.load()
    for y in range(im.height):
        for x in range(im.width):
            r, g, b, a = px[x, y]
            if a > 0 and (r, g, b) == src_rgb:
                px[x, y] = dst_rgba
    return im


def hbar(src, color):
    """Thanh ngang: trai 9 + giua 18 + phai 9 -> anh 36x18 (cat 9 manh voi src=9)."""
    mid = "barBlue_horizontalBlue" if color == "Blue" else "bar%s_horizontalMid" % color
    l, m, r = load(src, "bar%s_horizontalLeft" % color), load(src, mid), load(src, "bar%s_horizontalRight" % color)
    o = Image.new("RGBA", (l.width + m.width + r.width, m.height))
    o.paste(l, (0, 0))
    o.paste(m, (l.width, 0))
    o.paste(r, (l.width + m.width, 0))
    return o


BROWN_FILL = (151, 113, 74)
BEIGE_FILL = (211, 191, 143)


def main():
    if len(sys.argv) < 2:
        sys.exit("dung: python tools/gen_theme_rpg.py <thu muc PNG Kenney RPG Expansion>")
    src = sys.argv[1]
    os.makedirs(OUT, exist_ok=True)
    save = lambda im, n: im.save(os.path.join(OUT, n))

    # khung lon: vien go Kenney, ben trong trong suot de lop nen gradient (color.bg_*) hien ra
    save(recolor(clean9(load(src, "panel_brown"), 8, 40, 40), BROWN_FILL, (0, 0, 0, 0)), "frame.png")
    # khu vuc con: o lom nau, nen toi cho chu kem de doc
    save(recolor(clean9(load(src, "panelInset_brown"), 6, 40, 40), BROWN_FILL, (58, 40, 24, 235)), "section.png")
    # o do: chi vien (o mau pham chat ve ben duoi)
    save(recolor(clean9(load(src, "panelInset_brown"), 5, 40, 40), BROWN_FILL, (0, 0, 0, 0)), "slot.png")
    # nut: nut dai mau be co go noi; an xuong = ban pressed
    save(clean9(load(src, "buttonLong_beige"), 10, 60, 24), "button.png")
    save(clean9(load(src, "buttonLong_beige_pressed"), 10, 60, 22), "button_pressed.png")
    # ruy bang tieu de / tab: nut dai nau
    save(clean9(load(src, "buttonLong_brown"), 10, 60, 24), "banner.png")
    # dong dang chon: o lom be, nen be trong mo
    save(recolor(clean9(load(src, "panelInset_beige"), 6, 40, 40), BEIGE_FILL, (211, 191, 143, 70)), "select.png")
    # thanh HP / MP
    # nen thanh Kenney gan nhu trong suot (alpha 26): lam dam len de chu tren nen ban do van doc duoc
    back = hbar(src, "Back")
    back.putalpha(back.getchannel("A").point(lambda a: min(255, a * 7)))
    save(back, "bar_back.png")
    save(hbar(src, "Red"), "bar_hp.png")
    save(hbar(src, "Blue"), "bar_mp.png")
    print("da tao", OUT)


if __name__ == "__main__":
    main()
