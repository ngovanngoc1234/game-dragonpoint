package longtinh.ext;

import hero.map.Map;

import java.util.Arrays;

/**
 * Tim duong A* 4 huong tren luoi o cam (Map.unpassMarkArray[y][x] != 0 = khong di duoc).
 * Gioi han so o duyet de khong bao gio lam treo vong lap bot.
 */
final class BotPath {

    private BotPath() {}

    static final int MAX_NODES = 6000;

    static boolean blocked(Map m, int x, int y) {
        if (x < 0 || y < 0 || x >= m.getWidth() || y >= m.getHeight()) return true;
        byte[][] mk = m.unpassMarkArray;
        if (mk == null || y >= mk.length || mk[y] == null || x >= mk[y].length) return false;
        return mk[y][x] != 0;
    }

    /** O di duoc gan (x,y) nhat trong ban kinh r (tim xoan oc), hoac null. */
    static int[] nearestFree(Map m, int x, int y, int r) {
        if (!blocked(m, x, y)) return new int[] {x, y};
        for (int d = 1; d <= r; d++) {
            for (int dx = -d; dx <= d; dx++) {
                int dy = d - Math.abs(dx);
                if (!blocked(m, x + dx, y + dy)) return new int[] {x + dx, y + dy};
                if (dy != 0 && !blocked(m, x + dx, y - dy)) return new int[] {x + dx, y - dy};
            }
        }
        return null;
    }

    /**
     * Duong di tu (sx,sy) toi trong pham vi stop o (Manhattan) cua (tx,ty).
     * Tra ve mang toa do [x0,y0,x1,y1,...] khong gom o xuat phat; mang rong = da toi; null = khong co duong.
     */
    static int[] find(Map m, int sx, int sy, int tx, int ty, int stop) {
        int[] r = find(m, sx, sy, tx, ty, stop, 12, MAX_NODES);
        if (r == null) r = find(m, sx, sy, tx, ty, stop, 1000, MAX_NODES * 3);   // vong xa qua vat can lon
        return r;
    }

    private static int[] find(Map m, int sx, int sy, int tx, int ty, int stop, int pad, int maxNodes) {
        int w = m.getWidth(), h = m.getHeight();
        if (w <= 0 || h <= 0) return null;
        if (Math.abs(tx - sx) + Math.abs(ty - sy) <= stop) return new int[0];
        int n = w * h;
        // vung tim gioi han quanh 2 diem de tiet kiem bo nho/thoi gian
        int minX = Math.max(0, Math.min(sx, tx) - pad), maxX = Math.min(w - 1, Math.max(sx, tx) + pad);
        int minY = Math.max(0, Math.min(sy, ty) - pad), maxY = Math.min(h - 1, Math.max(sy, ty) + pad);
        int bw = maxX - minX + 1, bh = maxY - minY + 1;
        int bn = bw * bh;
        if (bn <= 0 || n <= 0) return null;
        int[] g = new int[bn];
        int[] parent = new int[bn];
        Arrays.fill(g, Integer.MAX_VALUE);
        Arrays.fill(parent, -1);
        boolean[] closed = new boolean[bn];
        // hang doi uu tien don gian (heap nhi phan) tren chi so o
        int[] heap = new int[bn + 4];
        int[] f = new int[bn];
        int size = 0;
        int start = (sy - minY) * bw + (sx - minX);
        if (start < 0 || start >= bn) return null;
        g[start] = 0;
        f[start] = Math.abs(tx - sx) + Math.abs(ty - sy);
        heap[size++] = start;
        int visited = 0, goal = -1;
        int[] DX = {1, -1, 0, 0}, DY = {0, 0, 1, -1};
        while (size > 0) {
            int cur = heap[0];
            heap[0] = heap[--size];
            siftDown(heap, size, 0, f);
            if (closed[cur]) continue;
            closed[cur] = true;
            int cx = cur % bw + minX, cy = cur / bw + minY;
            if (Math.abs(tx - cx) + Math.abs(ty - cy) <= stop) { goal = cur; break; }
            if (++visited > maxNodes) break;
            for (int k = 0; k < 4; k++) {
                int nx = cx + DX[k], ny = cy + DY[k];
                if (nx < minX || ny < minY || nx > maxX || ny > maxY) continue;
                if (blocked(m, nx, ny)) continue;
                int ni = (ny - minY) * bw + (nx - minX);
                if (closed[ni]) continue;
                int ng = g[cur] + 1;
                if (ng < g[ni]) {
                    g[ni] = ng;
                    parent[ni] = cur;
                    f[ni] = ng + Math.abs(tx - nx) + Math.abs(ty - ny);
                    if (size >= heap.length) heap = Arrays.copyOf(heap, heap.length * 2);
                    heap[size] = ni;
                    siftUp(heap, size++, f);
                }
            }
        }
        if (goal < 0) return null;
        int len = 0;
        for (int c = goal; c != start; c = parent[c]) { if (c < 0) return null; len++; }
        int[] out = new int[len * 2];
        int i = len - 1;
        for (int c = goal; c != start; c = parent[c]) {
            out[i * 2] = c % bw + minX;
            out[i * 2 + 1] = c / bw + minY;
            i--;
        }
        return out;
    }

    private static void siftUp(int[] h, int i, int[] f) {
        while (i > 0) {
            int p = (i - 1) >> 1;
            if (f[h[p]] <= f[h[i]]) break;
            int t = h[p]; h[p] = h[i]; h[i] = t; i = p;
        }
    }

    private static void siftDown(int[] h, int size, int i, int[] f) {
        while (true) {
            int l = i * 2 + 1, r = l + 1, s = i;
            if (l < size && f[h[l]] < f[h[s]]) s = l;
            if (r < size && f[h[r]] < f[h[s]]) s = r;
            if (s == i) return;
            int t = h[s]; h[s] = h[i]; h[i] = t; i = s;
        }
    }
}
