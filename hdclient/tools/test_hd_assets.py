import numpy as np, sys, os
sys.path.insert(0, os.path.dirname(__file__))
from hd_assets import upscale, psnr_back

def test_upscale_size():
    img = np.random.default_rng(0).integers(0, 255, (7, 10, 4), dtype=np.uint8); img[..., 3] = 255
    assert upscale(img, 3).shape == (21, 30, 4)

def test_psnr_back_high():
    img = np.zeros((32, 32, 4), np.uint8); img[:16] = (200, 40, 40, 255); img[16:] = (30, 90, 200, 255)
    assert psnr_back(img, upscale(img, 3), 3) >= 35

def test_alpha_edges_clean():
    img = np.zeros((32, 32, 4), np.uint8)
    yy, xx = np.mgrid[:32, :32]; m = (yy - 16) ** 2 + (xx - 16) ** 2 < 100
    img[m] = (220, 30, 30, 255)
    hd = upscale(img, 3)
    a = hd[..., 3]
    assert (a[a < 16] == 0).all()
    vis = a > 0
    assert (hd[..., 0][vis] >= 110).all()
