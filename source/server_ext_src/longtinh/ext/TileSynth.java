package longtinh.ext;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;

/**
 * Sinh tiep o nen ra ngoai mep ban do tu chinh cac o cua ban do (Wave Function Collapse rut gon, xac dinh).
 * Hoc tan suat cap o ke nhau (trai-phai, tren-duoi) trong ban do goc; dien tung vong tu mep ra xa, moi o chon
 * ngau nhien co trong so trong cac o "hop" voi moi hang xom da biet. Cang xa mep cang uu tien o nen pho bien nhat
 * -> dia hinh chuyen dan ve nen tron thay vi lap lai / soi guong.
 */
final class TileSynth {

    private TileSynth() {}

    /**
     * Ghep mang (texture quilting): vung moi ben phai = chep mot dai cot cua ban do co mep trai khop nhat voi cot cuoi;
     * vung moi phia duoi = chep mot dai hang khop nhat voi hang cuoi (tinh tren luoi da noi phai). Giu nguyen hinh dang
     * dia hinh that (vach, bac thang, loi di) thay vi trai nen tron. Ban do qua hep de lay dai -> dung extend() (WFC).
     */
    static int[] quilt(int[] key, int w, int h, int nw, int nh, Set<Integer> allowed, int seed) {
        HashMap<Integer, HashMap<Integer, int[]>> right = new HashMap<>(), down = new HashMap<>();
        for (int y = 0; y < h; y++) {
            for (int x = 0; x < w; x++) {
                int k = key[y * w + x];
                if (x + 1 < w) count(right, k, key[y * w + x + 1]);
                if (y + 1 < h) count(down, k, key[(y + 1) * w + x]);
            }
        }
        int E = nw - w, F = nh - h;
        if ((E > 0 && E > w - 2) || (F > 0 && F > h - 2)) return extend(key, w, h, nw, nh, allowed, seed);
        int[] g = new int[nw * nh];
        for (int y = 0; y < h; y++) System.arraycopy(key, y * w, g, y * nw, w);
        if (E > 0) {
            // x0: cot nguon dau tien; tranh chep chinh dai sat mep (x0 = w-E lap lai mep)
            int bestX = 0;
            long bestS = -1;
            for (int x0 = 1; x0 + E <= w; x0++) {
                long s = 0;
                for (int y = 0; y < h; y++) s += cnt(right, key[y * w + w - 1], key[y * w + x0]);
                s = s * 1000 + (hash(x0, 7, seed) & 0x3FF);   // hoa: chon ngau nhien co dinh
                if (s > bestS) {
                    bestS = s;
                    bestX = x0;
                }
            }
            for (int y = 0; y < h; y++) {
                for (int x = w; x < nw; x++) g[y * nw + x] = key[y * w + bestX + (x - w)];
            }
        }
        if (F > 0) {
            int bestY = 0;
            long bestS = -1;
            for (int y0 = 1; y0 + F <= h; y0++) {
                long s = 0;
                for (int x = 0; x < w; x++) s += cnt(down, key[(h - 1) * w + x], key[y0 * w + x]);
                s = s * 1000 + (hash(11, y0, seed) & 0x3FF);
                if (s > bestS) {
                    bestS = s;
                    bestY = y0;
                }
            }
            for (int y = h; y < nh; y++) {
                System.arraycopy(g, (bestY + (y - h)) * nw, g, y * nw, nw);
            }
        }
        return g;
    }

    /** key: o goc (w x h); tra ve luoi nw x nh (o goc giu nguyen + o sinh them). allowed = khoa o duoc phep dung. */
    static int[] extend(int[] key, int w, int h, int nw, int nh, Set<Integer> allowed, int seed) {
        HashMap<Integer, HashMap<Integer, int[]>> right = new HashMap<>(), left = new HashMap<>(),
                down = new HashMap<>(), up = new HashMap<>();
        HashMap<Integer, int[]> freq = new HashMap<>();
        int filler = -1, fn = 0;
        for (int y = 0; y < h; y++) {
            for (int x = 0; x < w; x++) {
                int k = key[y * w + x];
                if (allowed.contains(k)) {
                    int[] f = freq.computeIfAbsent(k, z -> new int[1]);
                    if (++f[0] > fn) {
                        fn = f[0];
                        filler = k;
                    }
                }
                if (x + 1 < w) {
                    int r = key[y * w + x + 1];
                    count(right, k, r);
                    count(left, r, k);
                }
                if (y + 1 < h) {
                    int d = key[(y + 1) * w + x];
                    count(down, k, d);
                    count(up, d, k);
                }
            }
        }
        if (filler < 0) filler = key[0];
        int[] g = new int[nw * nh];
        for (int i = 0; i < g.length; i++) g[i] = Integer.MIN_VALUE;   // chua dien
        for (int y = 0; y < h; y++) System.arraycopy(key, y * w, g, y * nw, w);
        int maxRing = Math.max(nw - w, nh - h);
        int[] cand = new int[1024];
        long[] wgt = new long[1024];
        for (int ring = 1; ring <= maxRing; ring++) {
            // o tren vong: x = w-1+ring (0..h-1+ring) va y = h-1+ring (0..w-1+ring)
            for (int y = 0; y < nh; y++) {
                for (int x = 0; x < nw; x++) {
                    int rx = x - (w - 1), ry = y - (h - 1);
                    int r = Math.max(rx, ry);
                    if (r != ring) continue;
                    int idx = y * nw + x;
                    int L = x > 0 ? g[idx - 1] : Integer.MIN_VALUE;
                    int U = y > 0 ? g[idx - nw] : Integer.MIN_VALUE;
                    int R = x < nw - 1 ? g[idx + 1] : Integer.MIN_VALUE;
                    int D = y < nh - 1 ? g[idx + nw] : Integer.MIN_VALUE;
                    HashMap<Integer, int[]> src = null;
                    if (L != Integer.MIN_VALUE) src = right.get(L);
                    else if (U != Integer.MIN_VALUE) src = down.get(U);
                    else if (R != Integer.MIN_VALUE) src = left.get(R);
                    else if (D != Integer.MIN_VALUE) src = up.get(D);
                    int nc = 0;
                    if (src != null) {
                        for (Integer t : src.keySet()) {
                            if (!allowed.contains(t) || nc >= cand.length) continue;
                            long wt = 1;
                            if (L != Integer.MIN_VALUE) { int c = cnt(right, L, t); if (c == 0) continue; wt *= c; }
                            if (U != Integer.MIN_VALUE) { int c = cnt(down, U, t); if (c == 0) continue; wt *= c; }
                            if (R != Integer.MIN_VALUE) { int c = cnt(left, R, t); if (c == 0) continue; wt *= c; }
                            if (D != Integer.MIN_VALUE) { int c = cnt(up, D, t); if (c == 0) continue; wt *= c; }
                            if (wt > 1000000L) wt = 1000000L;
                            if (t == filler) wt = wt * (1 + ring / 2);
                            cand[nc] = t;
                            wgt[nc] = wt;
                            nc++;
                        }
                    }
                    int pick = filler;
                    if (nc > 0) {
                        long sum = 0;
                        for (int i = 0; i < nc; i++) sum += wgt[i];
                        long rr = (hash(x, y, seed) & 0x7FFFFFFFL) % sum;
                        for (int i = 0; i < nc; i++) {
                            rr -= wgt[i];
                            if (rr < 0) {
                                pick = cand[i];
                                break;
                            }
                        }
                    }
                    g[idx] = pick;
                }
            }
        }
        for (int i = 0; i < g.length; i++) if (g[i] == Integer.MIN_VALUE) g[i] = filler;
        return g;
    }

    private static void count(HashMap<Integer, HashMap<Integer, int[]>> h, int a, int b) {
        h.computeIfAbsent(a, z -> new HashMap<>()).computeIfAbsent(b, z -> new int[1])[0]++;
    }

    private static int cnt(HashMap<Integer, HashMap<Integer, int[]>> h, int a, int b) {
        Map<Integer, int[]> r = h.get(a);
        if (r == null) return 0;
        int[] c = r.get(b);
        return c == null ? 0 : c[0];
    }

    private static int hash(int x, int y, int seed) {
        int h = x * 73856093 ^ y * 19349663 ^ seed * 83492791 ^ 0x5bd1e995;
        h ^= h >>> 13;
        h *= 0x5bd1e995;
        return h ^ (h >>> 15);
    }
}
