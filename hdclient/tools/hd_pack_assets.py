"""Chep kho anh HD sang thu muc goi; anh lon khong co diem trong suot luu JPEG de goi nhe hon.

python hd_pack_assets.py SRC DST [--jpeg 92] [--min-side 256] [--only N]
- SRC: assets-hd (index.tsv, x2/, x3/, x4/)
- DST: thu muc dich (vd dist/LongTinhHD/assets-hd)
- --jpeg Q: chat luong JPEG (0 = giu nguyen PNG het)
Client (lt.hd.Hd) doc <sha>.png, khong co thi doc <sha>.jpg.
"""
import argparse
import os
import shutil
import sys

from PIL import Image


def opaque(im):
    if im.mode in ("RGB", "L"):
        return True
    if im.mode == "P":
        if "transparency" in im.info:
            return False
        return True
    if im.mode in ("RGBA", "LA"):
        return im.getchannel("A").getextrema()[0] == 255
    return False


def want_jpeg(path, min_side):
    with Image.open(path) as im:
        if min(im.size) < min_side:
            return None
        if not opaque(im):
            return None
        return im.convert("RGB")


def main(argv=None):
    ap = argparse.ArgumentParser()
    ap.add_argument("src")
    ap.add_argument("dst")
    ap.add_argument("--jpeg", type=int, default=92)
    ap.add_argument("--min-side", type=int, default=256)
    ap.add_argument("--only", type=int, default=0, help="chi xu ly N anh dau moi thu muc (thu nghiem)")
    a = ap.parse_args(argv)
    os.makedirs(a.dst, exist_ok=True)
    shutil.copy2(os.path.join(a.src, "index.tsv"), os.path.join(a.dst, "index.tsv"))
    tot_in = tot_out = n_jpg = n_png = 0
    for sub in ("x2", "x3", "x4"):
        sd = os.path.join(a.src, sub)
        if not os.path.isdir(sd):
            continue
        dd = os.path.join(a.dst, sub)
        os.makedirs(dd, exist_ok=True)
        names = sorted(n for n in os.listdir(sd) if n.endswith(".png"))
        if a.only:
            names = names[: a.only]
        for n in names:
            sp = os.path.join(sd, n)
            size = os.path.getsize(sp)
            tot_in += size
            rgb = want_jpeg(sp, a.min_side) if a.jpeg > 0 else None
            if rgb is not None:
                op = os.path.join(dd, n[:-4] + ".jpg")
                rgb.save(op, "JPEG", quality=a.jpeg, subsampling=0 if a.jpeg >= 90 else 2, optimize=True)
                if os.path.getsize(op) < size:
                    n_jpg += 1
                    tot_out += os.path.getsize(op)
                    continue
                os.remove(op)   # JPEG khong nho hon: giu PNG
            shutil.copy2(sp, os.path.join(dd, n))
            n_png += 1
            tot_out += size
    print(f"png {n_png}, jpg {n_jpg}, {tot_in / 2**20:.0f} MB -> {tot_out / 2**20:.0f} MB")


if __name__ == "__main__":
    sys.exit(main())
