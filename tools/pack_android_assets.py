"""Dong goi anh HD cho APK/iOS: chi bo x2; anh duc -> JPEG (LT_JPEG_Q, mac dinh 88), anh trong suot -> PNG 256 mau;
kem ui/, index.tsv, phong, manifest game.
Chay: python tools/pack_android_assets.py   -> mobile/android/assets/ (bo qua tep da co)"""
import os, sys, shutil, zipfile
from concurrent.futures import ProcessPoolExecutor
from PIL import Image

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
SRC = os.path.join(ROOT, 'hdclient', 'assets-hd')
OUT = os.path.join(ROOT, 'mobile', 'android', 'assets')

JPEG_Q = int(os.environ.get('LT_JPEG_Q', '88'))

def one(f):
    """Anh duc (khong trong suot, vd nen ban do) -> <sha>.jpg (nho hon nhieu, game tu tim .jpg);
    anh co trong suot -> PNG 256 mau nhu cu."""
    s = os.path.join(SRC, 'x2', f)
    base = os.path.join(OUT, 'assets-hd', 'x2', f[:-4])
    png, jpg = base + '.png', base + '.jpg'
    im = Image.open(s).convert('RGBA')
    opaque = im.getextrema()[3][0] == 255
    d = jpg if opaque else png
    if os.path.exists(d) and os.path.getmtime(d) >= os.path.getmtime(s): return 0
    if opaque:
        im.convert('RGB').save(jpg + '.tmp', 'JPEG', quality=JPEG_Q, optimize=True); os.replace(jpg + '.tmp', jpg)
        if os.path.exists(png): os.remove(png)
    else:
        q = im.quantize(256, method=Image.Quantize.FASTOCTREE, dither=Image.Dither.FLOYDSTEINBERG)
        q.save(png + '.tmp', 'PNG', optimize=True); os.replace(png + '.tmp', png)
        if os.path.exists(jpg): os.remove(jpg)
    return 1

if __name__ == '__main__':
    os.makedirs(os.path.join(OUT, 'assets-hd', 'x2'), exist_ok=True)
    shutil.copy2(os.path.join(SRC, 'index.tsv'), os.path.join(OUT, 'assets-hd', 'index.tsv'))
    shutil.copytree(os.path.join(SRC, 'ui'), os.path.join(OUT, 'assets-hd', 'ui'), dirs_exist_ok=True)
    shutil.copytree(os.path.join(ROOT, 'hdclient', 'runtime', 'fonts'), os.path.join(OUT, 'fonts'), dirs_exist_ok=True)
    with zipfile.ZipFile(os.path.join(ROOT, 'client', 'LongTinh_DangNhap.jar')) as z:
        open(os.path.join(OUT, 'MANIFEST.MF'), 'wb').write(z.read('META-INF/MANIFEST.MF'))
    fs = sorted(f for f in os.listdir(os.path.join(SRC, 'x2')) if f.endswith('.png'))
    n = 0
    with ProcessPoolExecutor() as ex:
        for i, r in enumerate(ex.map(one, fs, chunksize=4)):
            n += r
            if i % 100 == 0: print(i, '/', len(fs), flush=True)
    print('xong, nen moi', n, 'anh')
