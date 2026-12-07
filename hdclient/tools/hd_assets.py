"""Kho anh HD cho client Long Tinh: anh x1 trong jar -> ban x2/x3 (Real-ESRGAN anime, kiem tra PSNR, du phong Scale2x/3x)."""
import argparse, hashlib, io, os, sys, zipfile
import numpy as np
import cv2

MODEL = os.environ.get('LT_ESRGAN', r'C:/Users/Admin/Documents/map_expand/models/RealESRGAN_x4plus_anime_6B.pth')
_net = None

def _model():
    global _net
    if _net is not None:
        return _net
    import torch, torch.nn as nn, torch.nn.functional as F

    class RDB(nn.Module):
        def __init__(s, nf=64, gc=32):
            super().__init__()
            s.conv1 = nn.Conv2d(nf, gc, 3, 1, 1); s.conv2 = nn.Conv2d(nf + gc, gc, 3, 1, 1)
            s.conv3 = nn.Conv2d(nf + 2 * gc, gc, 3, 1, 1); s.conv4 = nn.Conv2d(nf + 3 * gc, gc, 3, 1, 1)
            s.conv5 = nn.Conv2d(nf + 4 * gc, nf, 3, 1, 1); s.l = nn.LeakyReLU(0.2, True)
        def forward(s, x):
            x1 = s.l(s.conv1(x)); x2 = s.l(s.conv2(torch.cat((x, x1), 1)))
            x3 = s.l(s.conv3(torch.cat((x, x1, x2), 1))); x4 = s.l(s.conv4(torch.cat((x, x1, x2, x3), 1)))
            return s.conv5(torch.cat((x, x1, x2, x3, x4), 1)) * 0.2 + x

    class RRDB(nn.Module):
        def __init__(s):
            super().__init__(); s.rdb1 = RDB(); s.rdb2 = RDB(); s.rdb3 = RDB()
        def forward(s, x):
            return s.rdb3(s.rdb2(s.rdb1(x))) * 0.2 + x

    class Net(nn.Module):
        def __init__(s, nb=6):
            super().__init__()
            s.conv_first = nn.Conv2d(3, 64, 3, 1, 1); s.body = nn.Sequential(*[RRDB() for _ in range(nb)])
            s.conv_body = nn.Conv2d(64, 64, 3, 1, 1); s.conv_up1 = nn.Conv2d(64, 64, 3, 1, 1)
            s.conv_up2 = nn.Conv2d(64, 64, 3, 1, 1); s.conv_hr = nn.Conv2d(64, 64, 3, 1, 1)
            s.conv_last = nn.Conv2d(64, 3, 3, 1, 1); s.l = nn.LeakyReLU(0.2, True)
        def forward(s, x):
            f = s.conv_first(x); f = f + s.conv_body(s.body(f))
            f = s.l(s.conv_up1(F.interpolate(f, scale_factor=2, mode='nearest')))
            f = s.l(s.conv_up2(F.interpolate(f, scale_factor=2, mode='nearest')))
            return s.conv_last(s.l(s.conv_hr(f)))

    sd = torch.load(MODEL, map_location='cpu')
    sd = sd.get('params_ema', sd.get('params', sd))
    net = Net(); net.load_state_dict(sd, strict=True); net.eval()
    dev = 'cuda' if torch.cuda.is_available() else 'cpu'
    net = net.to(dev).half() if dev == 'cuda' else net
    _net = (net, dev)
    return _net

def _esrgan4(rgb):
    """rgb uint8 HxWx3 -> 4x uint8, cat manh 256 chong lan 16."""
    import torch
    net, dev = _model()
    h, w = rgb.shape[:2]
    out = np.zeros((h * 4, w * 4, 3), np.float32)
    T, P = 256, 16
    for y0 in range(0, h, T):
        for x0 in range(0, w, T):
            ya, xa = max(0, y0 - P), max(0, x0 - P)
            yb, xb = min(h, y0 + T + P), min(w, x0 + T + P)
            t = torch.from_numpy(rgb[ya:yb, xa:xb].astype(np.float32) / 255).permute(2, 0, 1)[None].to(dev)
            if dev == 'cuda':
                t = t.half()
            with torch.no_grad():
                r = net(t).float().clamp(0, 1)[0].permute(1, 2, 0).cpu().numpy()
            cy, cx = (y0 - ya) * 4, (x0 - xa) * 4
            hh, ww = (min(h, y0 + T) - y0) * 4, (min(w, x0 + T) - x0) * 4
            out[y0 * 4:y0 * 4 + hh, x0 * 4:x0 * 4 + ww] = r[cy:cy + hh, cx:cx + ww]
    return (out * 255 + 0.5).astype(np.uint8)

def _fill_transparent(rgba):
    """To mau diem trong suot bang mau diem dac gan nhat (tranh lem mau nen den khi phong to)."""
    a = rgba[..., 3]
    if a.min() == 255 or a.max() == 0:
        return rgba[..., :3].copy()
    solid = (a > 0).astype(np.uint8)
    _, lab = cv2.distanceTransformWithLabels(1 - solid, cv2.DIST_L2, 3, labelType=cv2.DIST_LABEL_PIXEL)
    ys, xs = np.nonzero(solid)
    idx = np.zeros(lab.max() + 1, np.int64)
    # nhan cua moi diem dac = chinh no
    idx[lab[ys, xs]] = ys * rgba.shape[1] + xs
    flat = rgba[..., :3].reshape(-1, 3)
    return flat[idx[lab]].reshape(rgba.shape[0], rgba.shape[1], 3)

def upscale(rgba, factor, use_ai=True):
    """rgba uint8 HxWx4 -> (H*f)x(W*f)x4."""
    h, w = rgba.shape[:2]
    rgb = _fill_transparent(rgba)
    if use_ai and min(h, w) >= 4:
        P = 8   # dem phan chieu: tranh vien toi o mep anh do conv dem 0
        big = _esrgan4(cv2.copyMakeBorder(rgb, P, P, P, P, cv2.BORDER_REFLECT_101))[P * 4:(P + h) * 4, P * 4:(P + w) * 4]
        rgb_hd = cv2.resize(big, (w * factor, h * factor), interpolation=cv2.INTER_AREA).astype(np.float32)
        # chieu nguoc 2 lan: thu nho ban HD phai trung anh goc (giu dung mau, khong troi sac)
        for _ in range(2):
            back = cv2.resize(rgb_hd, (w, h), interpolation=cv2.INTER_AREA)
            rgb_hd += cv2.resize(rgb.astype(np.float32) - back, (w * factor, h * factor), interpolation=cv2.INTER_CUBIC)
        rgb_hd = np.clip(rgb_hd + 0.5, 0, 255).astype(np.uint8)
    else:
        rgb_hd = cv2.resize(rgb, (w * factor, h * factor), interpolation=cv2.INTER_NEAREST)
    a = rgba[..., 3]
    if a.min() == 255:
        a_hd = np.full((h * factor, w * factor), 255, np.uint8)
    else:
        a_hd = cv2.resize(a, (w * factor, h * factor), interpolation=cv2.INTER_CUBIC)
        a_hd[a_hd < 16] = 0
        # anh goc gan nhu nhi phan (sprite J2ME) -> giu mep sac
        if np.isin(a, [0, 255]).mean() > 0.98:
            a_hd = np.where(a_hd >= 128, 255, 0).astype(np.uint8)
    return np.dstack([rgb_hd, a_hd])

def psnr_back(orig, hd, factor):
    h, w = orig.shape[:2]
    back = cv2.resize(hd, (w, h), interpolation=cv2.INTER_AREA).astype(np.float32)
    o = orig.astype(np.float32)
    m = o[..., 3] > 0 if orig.shape[2] == 4 else np.ones((h, w), bool)
    if not m.any():
        return 99.0
    mse = ((back[..., :3] - o[..., :3]) ** 2)[m].mean()
    return 99.0 if mse == 0 else float(10 * np.log10(255 ** 2 / mse))

def scale_nx(rgba, factor):
    """Du phong thuat toan: Scale2x/Scale3x (EPX)."""
    img = rgba
    if factor == 2:
        return _scale2x(img)
    if factor == 3:
        return _scale3x(img)
    raise ValueError(factor)

def _pad(img):
    return np.pad(img, ((1, 1), (1, 1), (0, 0)), mode='edge')

def _eq(a, b):
    return (a == b).all(-1)

def _scale2x(img):
    p = _pad(img); h, w = img.shape[:2]
    B, D, E, F_, H = p[:-2, 1:-1], p[1:-1, :-2], p[1:-1, 1:-1], p[1:-1, 2:], p[2:, 1:-1]
    c = ~_eq(B, H) & ~_eq(D, F_)
    e0 = np.where((c & _eq(D, B))[..., None], D, E); e1 = np.where((c & _eq(B, F_))[..., None], F_, E)
    e2 = np.where((c & _eq(D, H))[..., None], D, E); e3 = np.where((c & _eq(H, F_))[..., None], F_, E)
    out = np.zeros((h * 2, w * 2, img.shape[2]), img.dtype)
    out[0::2, 0::2], out[0::2, 1::2], out[1::2, 0::2], out[1::2, 1::2] = e0, e1, e2, e3
    return out

def _scale3x(img):
    p = _pad(img); h, w = img.shape[:2]
    A, B, C = p[:-2, :-2], p[:-2, 1:-1], p[:-2, 2:]
    D, E, F_ = p[1:-1, :-2], p[1:-1, 1:-1], p[1:-1, 2:]
    G, H, I = p[2:, :-2], p[2:, 1:-1], p[2:, 2:]
    c = ~_eq(B, H) & ~_eq(D, F_)
    s = lambda cond, X: np.where((c & cond)[..., None], X, E)
    e = [s(_eq(D, B), D), s((_eq(D, B) & ~_eq(E, C)) | (_eq(B, F_) & ~_eq(E, A)), B), s(_eq(B, F_), F_),
         s((_eq(D, B) & ~_eq(E, G)) | (_eq(D, H) & ~_eq(E, A)), D), E,
         s((_eq(B, F_) & ~_eq(E, I)) | (_eq(H, F_) & ~_eq(E, C)), F_),
         s(_eq(D, H), D), s((_eq(D, H) & ~_eq(E, I)) | (_eq(H, F_) & ~_eq(E, G)), H), s(_eq(H, F_), F_)]
    out = np.zeros((h * 3, w * 3, img.shape[2]), img.dtype)
    for k in range(9):
        out[k // 3::3, k % 3::3] = e[k]
    return out

def _read_png(data):
    a = cv2.imdecode(np.frombuffer(data, np.uint8), cv2.IMREAD_UNCHANGED)
    if a is None:
        return None
    if a.ndim == 2:
        a = cv2.cvtColor(a, cv2.COLOR_GRAY2BGRA)
    elif a.shape[2] == 3:
        a = cv2.cvtColor(a, cv2.COLOR_BGR2BGRA)
    return cv2.cvtColor(a, cv2.COLOR_BGRA2RGBA)

def _write_png(path, rgba):
    ok, buf = cv2.imencode('.png', cv2.cvtColor(rgba, cv2.COLOR_RGBA2BGRA))
    buf.tofile(path)

def main():
    ap = argparse.ArgumentParser()
    ap.add_argument('--jar', default=''); ap.add_argument('--out', required=True)
    ap.add_argument('--dir', default='', help='thu muc goc anh (vd server/downloads/highend), dung cung --sub')
    ap.add_argument('--sub', default='prop,prop_v5', help='cac thu muc con trong --dir')
    ap.add_argument('--factors', default='2,3', help='he so can sinh, vd 2,3,4 cho icon vat pham')
    ap.add_argument('--no-hdset', action='store_true', help='khong dung bo client_hd co san (luon nang bang AI)')
    ap.add_argument('--append', action='store_true', help='giu cac dong index.tsv cu, chi them/ghi de')
    ap.add_argument('--hd', default='D:/game-dragonpoint/client_hd'); ap.add_argument('--hd2', default='D:/game-dragonpoint/client_hd2')
    ap.add_argument('--only', default=''); ap.add_argument('--limit', type=int, default=0)
    a = ap.parse_args()
    facs = [int(x) for x in a.factors.split(',')]
    for f in facs:
        os.makedirs(os.path.join(a.out, 'x%d' % f), exist_ok=True)
    if a.dir:
        names = []
        for sub in a.sub.split(','):
            d = os.path.join(a.dir, sub)
            if os.path.isdir(d):
                names += [sub + '/' + n for n in sorted(os.listdir(d)) if n.lower().endswith('.png')]
        read = lambda n: open(os.path.join(a.dir, n), 'rb').read()
    else:
        z = zipfile.ZipFile(a.jar)
        names = [n for n in z.namelist() if n.lower().endswith('.png') and not n.startswith(('hd/', 'hd2/', 'hd15/'))]
        read = z.read
    if a.only:
        names = [n for n in names if n.startswith(tuple(a.only.split(',')))]
    if a.limit:
        names = names[:a.limit]
    idx_rows, rep = [], []
    seen = {}
    for i, n in enumerate(names):
        data = read(n)
        sha = hashlib.sha1(data).hexdigest()
        img = _read_png(data)
        if img is None:
            rep.append((n, 'loi_doc', 0)); continue
        h, w = img.shape[:2]
        if sha in seen:
            idx_rows.append((sha, n, w, h, seen[sha])); continue
        p2, p3 = os.path.join(a.out, 'x2', sha + '.png'), os.path.join(a.out, 'x3', sha + '.png')
        src = 'esrgan'
        if all(os.path.exists(os.path.join(a.out, 'x%d' % f, sha + '.png')) for f in facs):
            src = 'cache'
        elif facs != [2, 3] or a.no_hdset:
            ups = {}
            try:
                ups = {f: upscale(img, f) for f in facs}
                q = min(psnr_back(img, u, f) for f, u in ups.items())
            except Exception:
                q = -1
            if q < 28:
                ups = {f: (scale_nx(img, f) if f in (2, 3) else _scale2x(_scale2x(img)) if f == 4 else cv2.resize(scale_nx(img, 2), (w * f, h * f), interpolation=cv2.INTER_NEAREST)) for f in facs}
                src = 'algo'
            for f, u in ups.items():
                _write_png(os.path.join(a.out, 'x%d' % f, sha + '.png'), u)
        else:
            hd3 = os.path.join(a.hd, n.replace('/', os.sep)); hd2 = os.path.join(a.hd2, n.replace('/', os.sep))
            if os.path.exists(hd3):
                b3 = _read_png(np.fromfile(hd3, np.uint8).tobytes())
                if b3 is not None and b3.shape[:2] == (h * 3, w * 3):
                    b2 = _read_png(np.fromfile(hd2, np.uint8).tobytes()) if os.path.exists(hd2) else None
                    if b2 is None or b2.shape[:2] != (h * 2, w * 2):
                        b2 = cv2.resize(b3, (w * 2, h * 2), interpolation=cv2.INTER_AREA)
                    _write_png(p3, b3); _write_png(p2, b2); src = 'client_hd'
            if src == 'esrgan':
                try:
                    u3 = upscale(img, 3); u2 = upscale(img, 2)
                    q = min(psnr_back(img, u3, 3), psnr_back(img, u2, 2))
                except Exception as e:
                    q = -1
                if q < 28:
                    u3, u2 = scale_nx(img, 3), scale_nx(img, 2); src = 'algo'
                _write_png(p3, u3); _write_png(p2, u2)
        seen[sha] = src
        idx_rows.append((sha, n, w, h, src))
        if i % 100 == 0:
            print(i, len(names), n, src, flush=True)
    if a.append and os.path.exists(os.path.join(a.out, 'index.tsv')):
        mine = {r[0] for r in idx_rows}
        with open(os.path.join(a.out, 'index.tsv'), encoding='utf-8') as f:
            old = [tuple(l.rstrip('\n').split('\t')) for l in f if l.strip()]
        idx_rows = [r for r in old if r[0] not in mine] + idx_rows
    with open(os.path.join(a.out, 'index.tsv'), 'w', encoding='utf-8') as f:
        for r in idx_rows:
            f.write('\t'.join(map(str, r)) + '\n')
    from collections import Counter
    c = Counter(r[4] for r in idx_rows)
    with open(os.path.join(a.out, 'report.tsv'), 'w', encoding='utf-8') as f:
        for k, v in c.items():
            f.write(f'{k}\t{v}\n')
        for r in rep:
            f.write('\t'.join(map(str, r)) + '\n')
    print('xong', dict(c), 'loi', len(rep))

if __name__ == '__main__':
    main()
