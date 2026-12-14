"""Ve lai icon vat pham (prop, prop_v5) cho kho HD: thay ban ESRGAN bi nhoe bang ban net kieu pixel art.

Cach ve (moi icon, moi he so 2/3/4):
  1. Lam ro mau: tang tuong phan + do bao hoa nhe tren anh goc (chi diem dac).
  2. Phong to bang Scale2x/Scale3x (EPX): giu mep sac, bo goc bac thang, khong be mau nhu AI.
  3. Vien toi quanh hinh (neu anh co nen trong suot): de tach khoi o do ben trong tui.
Anh goc trong jar/highend KHONG doi (kho HD tra theo sha1 anh goc), chi ghi de x2/x3/x4/<sha>.png.

  python redraw_items.py --out ../assets-hd [--only prop_v5/1.png,prop/12.png] [--preview dir]
"""
import argparse, os, sys
import numpy as np
import cv2

sys.path.insert(0, os.path.dirname(__file__))
from hd_assets import _scale2x, _scale3x  # noqa: E402

SRC = 'D:/game-dragonpoint/server/downloads/highend'


def enhance(rgba):
    """Tang tuong phan/bao hoa nhe cho diem dac, giu nguyen alpha."""
    a = rgba[..., 3]
    rgb = rgba[..., :3].astype(np.float32)
    hsv = cv2.cvtColor(rgba[..., :3], cv2.COLOR_RGB2HSV).astype(np.float32)
    hsv[..., 1] = np.clip(hsv[..., 1] * 1.15, 0, 255)
    rgb = cv2.cvtColor(hsv.astype(np.uint8), cv2.COLOR_HSV2RGB).astype(np.float32)
    m = a > 0
    if m.any():
        mean = rgb[m].mean(0)
        rgb = (rgb - mean) * 1.10 + mean
    out = rgba.copy()
    out[..., :3] = np.clip(rgb + 0.5, 0, 255).astype(np.uint8)
    out[~m, :3] = rgba[~m, :3]
    return out


def binarize(rgba):
    out = rgba.copy()
    out[..., 3] = np.where(rgba[..., 3] >= 128, 255, 0)
    return out


def epx(rgba, f):
    if f == 2:
        return _scale2x(rgba)
    if f == 3:
        return _scale3x(rgba)
    if f == 4:
        return _scale2x(_scale2x(rgba))
    raise ValueError(f)


def outline(hd, f):
    """Vien toi day ~f/2 diem quanh hinh, mau = mau ke ben lam toi 70%."""
    a = hd[..., 3] > 0
    if a.all() or not a.any():
        return hd
    t = max(1, f // 2)
    k = cv2.getStructuringElement(cv2.MORPH_ELLIPSE, (2 * t + 1, 2 * t + 1))
    ring = (cv2.dilate(a.astype(np.uint8), k) > 0) & ~a
    # mau ke ben: lam mo mau diem dac roi chia cho mat do
    col = hd[..., :3].astype(np.float32) * a[..., None]
    ks = 2 * t + 3
    s = cv2.blur(col, (ks, ks)); d = cv2.blur(a.astype(np.float32), (ks, ks))
    near = s / np.maximum(d, 1e-3)[..., None]
    dark = np.clip(near * 0.28 + 6, 0, 255).astype(np.uint8)
    out = hd.copy()
    out[ring, :3] = dark[ring]
    out[ring, 3] = 235
    return out


def redraw(rgba, f):
    a = rgba[..., 3]
    if a.min() == 255:
        return epx(enhance(rgba), f)
    if np.isin(a, [0, 255]).mean() > 0.98:   # mep nhi phan (sprite J2ME) -> mep sac + vien
        return outline(epx(binarize(enhance(rgba)), f), f)
    return epx(enhance(rgba), f)              # co bong mo -> giu alpha goc, khong vien


def read(p):
    im = cv2.imread(p, cv2.IMREAD_UNCHANGED)
    if im is None:
        return None
    if im.ndim == 2:
        im = cv2.cvtColor(im, cv2.COLOR_GRAY2BGRA)
    elif im.shape[2] == 3:
        im = cv2.cvtColor(im, cv2.COLOR_BGR2BGRA)
    return cv2.cvtColor(im, cv2.COLOR_BGRA2RGBA)


def write(p, rgba):
    cv2.imwrite(p, cv2.cvtColor(rgba, cv2.COLOR_RGBA2BGRA))


def main():
    ap = argparse.ArgumentParser()
    ap.add_argument('--out', required=True, help='thu muc kho HD (co index.tsv, x2, x3, x4)')
    ap.add_argument('--only', default='')
    ap.add_argument('--factors', default='2,3,4')
    a = ap.parse_args()
    only = set(x for x in a.only.split(',') if x)
    fs = [int(x) for x in a.factors.split(',')]
    n = 0
    for line in open(os.path.join(a.out, 'index.tsv'), encoding='utf-8'):
        r = line.rstrip('\n').split('\t')
        if len(r) < 2 or not (r[1].startswith('prop/') or r[1].startswith('prop_v5/')):
            continue
        if only and r[1] not in only:
            continue
        im = read(os.path.join(SRC, r[1]))
        if im is None:
            print('thieu', r[1]); continue
        for f in fs:
            d = os.path.join(a.out, 'x%d' % f)
            os.makedirs(d, exist_ok=True)
            write(os.path.join(d, r[0] + '.png'), redraw(im, f))
        n += 1
    print('xong', n, 'icon')


if __name__ == '__main__':
    main()
