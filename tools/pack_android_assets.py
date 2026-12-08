"""Dong goi anh HD cho APK: chi bo x2, nen PNG 256 mau (giam ~7 lan), kem ui/, index.tsv, phong, manifest game.
Chay: python tools/pack_android_assets.py   -> mobile/android/assets/ (bo qua tep da co)"""
import os, sys, shutil, zipfile
from concurrent.futures import ProcessPoolExecutor
from PIL import Image

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
SRC = os.path.join(ROOT, 'hdclient', 'assets-hd')
OUT = os.path.join(ROOT, 'mobile', 'android', 'assets')

def one(f):
    s = os.path.join(SRC, 'x2', f); d = os.path.join(OUT, 'assets-hd', 'x2', f)
    if os.path.exists(d) and os.path.getmtime(d) >= os.path.getmtime(s): return 0
    im = Image.open(s).convert('RGBA')
    q = im.quantize(256, method=Image.Quantize.FASTOCTREE, dither=Image.Dither.FLOYDSTEINBERG)
    q.save(d + '.tmp', 'PNG', optimize=True); os.replace(d + '.tmp', d)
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
