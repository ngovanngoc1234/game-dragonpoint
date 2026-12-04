package longtinh.ext;

import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.File;
import java.util.ArrayList;
import javax.imageio.ImageIO;

/**
 * Ve phan mo rong tu dia hinh goc cua tung ban do; 58 va 125 co bo cuc rieng.
 *
 * Toa do tinh bang O (16 diem). Vung goc la (0,0)-(c.w, c.h); chi nen ve o vung moi (x >= c.w hoac y >= c.h).
 *   c.stamp(sx, sy, rw, rh, dx, dy)   chep nguyen mot manh ban do goc (nen + vat trang tri) toi (dx,dy), di qua duoc
 *   c.floor(sx, sy, dx, dy, rw, rh)   lat kin vung bang DUNG MOT o lay tai (sx,sy) cua ban do goc, xoa vat trang tri
 *   c.object(x, y, imageId)           dat mot vat trang tri (anh res/tiles/map/element/<imageId>.png), chan o (x,y)
 *
 * Xem ban do de lay toa do: them dong  dump=58,125  vao conf/mapexpand.properties, khoi dong server,
 * anh o log/mapdump/<id>_goc.png va <id>_moi.png (luoi 10 o co danh so).
 */
final class MapPainters {

    private MapPainters() {}

    /** Du lieu mot ban do dang ve. Cac mang duoc sua truc tiep. */
    static final class Canvas {
        final int id, w, h, nw, nh, tileSet;
        final byte[][] grids;      // cac lop o theo thu tu MapExpander.BYTE_GRIDS (null neu ban do khong co)
        final byte[][] mark;       // vat can [y][x], 0 = di duoc
        final ArrayList<short[]> objects = new ArrayList<short[]>();   // (x, y, imageId)
        private final byte[][] source;
        private final byte[][] sourceMark;   // vat can goc [h][w]
        private final ArrayList<short[]> sourceObjects = new ArrayList<short[]>();

        Canvas(int id, int tileSet, int w, int h, int nw, int nh, byte[][] grids, byte[][] mark, byte[][] sourceMark, short[] elem) {
            this.id = id;
            this.tileSet = tileSet;
            this.w = w;
            this.h = h;
            this.nw = nw;
            this.nh = nh;
            this.grids = grids;
            this.mark = mark;
            this.sourceMark = sourceMark;
            source = new byte[grids.length][];
            for (int i = 0; i < grids.length; i++) source[i] = grids[i] == null ? null : grids[i].clone();
            if (elem != null && elem.length % 3 == 0) {
                for (int i = 0; i < elem.length; i += 3) {
                    short[] e = { elem[i], elem[i + 1], elem[i + 2] };
                    objects.add(e);
                    if (e[0] < w && e[1] < h) sourceObjects.add(e.clone());
                }
            }
        }

        private boolean inside(int x, int y) {
            return x >= 0 && y >= 0 && x < nw && y < nh;
        }

        private void clearObjects(int x, int y, int rw, int rh) {
            for (int i = objects.size() - 1; i >= 0; i--) {
                short[] e = objects.get(i);
                if (e[0] >= x && e[0] < x + rw && e[1] >= y && e[1] < y + rh) objects.remove(i);
            }
        }

        private void copyCell(int sx, int sy, int dx, int dy) {
            for (int l = 0; l < grids.length; l++) {
                if (grids[l] != null) grids[l][dy * nw + dx] = source[l][sy * nw + sx];
            }
            mark[dy][dx] = sourceMark[sy][sx];   // vach / nuoc chan nhu o goc, bac thang di duoc
        }

        void stamp(int sx, int sy, int rw, int rh, int dx, int dy) {
            clearObjects(dx, dy, rw, rh);
            for (int y = 0; y < rh; y++) {
                for (int x = 0; x < rw; x++) {
                    if (sx + x < w && sy + y < h && inside(dx + x, dy + y)) copyCell(sx + x, sy + y, dx + x, dy + y);
                }
            }
            for (short[] e : sourceObjects) {
                if (e[0] >= sx && e[0] < sx + rw && e[1] >= sy && e[1] < sy + rh && inside(dx + e[0] - sx, dy + e[1] - sy)) {
                    objects.add(new short[] { (short) (dx + e[0] - sx), (short) (dy + e[1] - sy), e[2] });
                }
            }
        }

        void floor(int sx, int sy, int dx, int dy, int rw, int rh) {
            clearObjects(dx, dy, rw, rh);
            for (int y = 0; y < rh; y++) {
                for (int x = 0; x < rw; x++) {
                    if (inside(dx + x, dy + y)) copyCell(sx, sy, dx + x, dy + y);
                }
            }
        }

        /** Lat kin vung bang loai o nen XUAT HIEN NHIEU NHAT trong ban do goc (nen tron, khong thanh hoa van lap). */
        void floorCommon(int dx, int dy, int rw, int rh) {
            int[] count = new int[256], at = new int[256];
            boolean[] solid = MapExpander.solidTiles(tileSet);
            for (int y = 0; y < h; y++) {
                for (int x = 0; x < w; x++) {
                    int t = source[0][y * nw + x] & 0xFF;
                    if (sourceMark[y][x] != 0) continue;   // chi dem o di duoc
                    if (solid != null && !solid[t]) continue;
                    if (count[t]++ == 0) at[t] = y * nw + x;
                }
            }
            int best = 0;
            for (int t = 1; t < 255; t++) if (count[t] > count[best]) best = t;
            floor(at[best] % nw, at[best] / nw, dx, dy, rw, rh);
        }

        void object(int x, int y, int imageId) {
            if (!inside(x, y)) return;
            objects.add(new short[] { (short) x, (short) y, (short) imageId });
            // chan nhu cay / vat cung loai o ban do goc (chep vat can trong be ngang cua anh)
            for (short[] e : sourceObjects) {
                if (e[2] != imageId) continue;
                int wide = 1;   // chi chan trong be ngang cua anh vat
                try {
                    BufferedImage im = ImageIO.read(new File("res/tiles/map/element/" + imageId + ".png"));
                    if (im != null) wide = (im.getWidth() + 15) / 16;
                } catch (java.io.IOException ex) {
                    wide = 1;
                }
                for (int dx = 0; dx < wide; dx++) {
                    if (e[0] + dx < w && e[1] < h && inside(x + dx, y) && sourceMark[e[1]][e[0] + dx] != 0) mark[y][x + dx] = 1;
                }
                break;
            }
        }

        /** Danh sach vat trang tri xep theo hang (client doc theo hang). */
        short[] objectArray() {
            java.util.Collections.sort(objects, new java.util.Comparator<short[]>() {
                public int compare(short[] a, short[] b) {
                    return a[1] - b[1];
                }
            });
            short[] n = new short[objects.size() * 3];
            for (int i = 0; i < objects.size(); i++) System.arraycopy(objects.get(i), 0, n, i * 3, 3);
            return n;
        }
    }

    /** Moi ban do dung painter de giu dia hinh rieng thay vi lat guong mac dinh. */
    static boolean has(int id) {
        return id == 58 || id == 125;
    }

    static void paint(Canvas c) {
        switch (c.id) {
        case 58:
            paint58(c);
            break;
        case 125:
            paint125(c);
            break;
        default:
            paintFromSource(c);
            break;
        }
        openSeam(c);
    }

    /**
     * Ve vung moi bang cac manh nen co the di va vat trang tri lay tu chinh ban do.
     * Moi map co seed rieng, giu duoc bo tile va vat can dac trung ma khong lap nguyen ban do.
     */
    private static void paintFromSource(Canvas c) {
        int extraW = c.nw - c.w, extraH = c.nh - c.h;
        if (extraW <= 0 && extraH <= 0) return;

        if (extraW > 0) c.floorCommon(c.w, 0, extraW, c.nh);
        if (extraH > 0) c.floorCommon(0, c.h, c.w, extraH);

        int patchW = Math.min(12, Math.max(6, c.w / 4));
        int patchH = Math.min(12, Math.max(6, c.h / 4));
        if (c.w < patchW || c.h < patchH) return;

        boolean[] solid = MapExpander.solidTiles(c.tileSet);
        ArrayList<int[]> sourcePatches = collectSourcePatches(c, solid, patchW, patchH);
        while (sourcePatches.isEmpty() && patchW > 4 && patchH > 4) {
            patchW = Math.max(4, patchW - 2);
            patchH = Math.max(4, patchH - 2);
            sourcePatches = collectSourcePatches(c, solid, patchW, patchH);
        }
        if (sourcePatches.isEmpty()) return;

        ArrayList<int[]> targets = new ArrayList<int[]>();
        java.util.Random random = new java.util.Random(c.id * 7919L + c.w * 31L + c.h);
        if (extraW >= patchW + 2) {
            int x = c.w + (extraW - patchW) / 2;
            int step = patchH + 2;
            for (int y = 2; y + patchH < c.nh - 1; y += step) {
                addTarget(targets, x + random.nextInt(3) - 1, y + random.nextInt(3) - 1, patchW, patchH, c);
            }
        }

        if (extraH >= patchH + 2) {
            int y = c.h + (extraH - patchH) / 2;
            int step = patchW + 2;
            for (int x = 2; x + patchW < c.nw - 1; x += step) {
                addTarget(targets, x + random.nextInt(3) - 1, y + random.nextInt(3) - 1, patchW, patchH, c);
            }
        }

        for (int[] target : targets) {
            int top = Math.max(1, sourcePatches.size() / 4);
            int[] source = sourcePatches.get(random.nextInt(top));
            c.stamp(source[0], source[1], patchW, patchH, target[0], target[1]);
        }
    }

    private static ArrayList<int[]> collectSourcePatches(Canvas c, boolean[] solid, int w, int h) {
        ArrayList<int[]> patches = new ArrayList<int[]>();
        for (int sy = 0; sy + h <= c.h; sy += 2) {
            for (int sx = 0; sx + w <= c.w; sx += 2) {
                if (!isWalkablePatch(c, solid, sx, sy, w, h)) continue;
                boolean[] tiles = new boolean[256];
                int uniqueTiles = 0;
                int objects = 0;
                for (int y = sy; y < sy + h; y++) {
                    for (int x = sx; x < sx + w; x++) {
                        int tile = c.source[0][y * c.nw + x] & 0xFF;
                        if (!tiles[tile]) {
                            tiles[tile] = true;
                            uniqueTiles++;
                        }
                    }
                }
                for (short[] object : c.sourceObjects) {
                    if (object[0] >= sx && object[0] < sx + w && object[1] >= sy && object[1] < sy + h) objects++;
                }
                int score = Math.min(objects, 12) * 100 + uniqueTiles;
                patches.add(new int[] { sx, sy, score });
            }
        }
        java.util.Collections.sort(patches, new java.util.Comparator<int[]>() {
            public int compare(int[] a, int[] b) {
                return b[2] - a[2];
            }
        });
        return patches;
    }

    private static boolean isWalkablePatch(Canvas c, boolean[] solid, int sx, int sy, int w, int h) {
        int walkable = 0;
        int[] edgeWalkable = new int[4];
        for (int y = 0; y < h; y++) {
            for (int x = 0; x < w; x++) {
                if (!sourcePassable(c, solid, sx + x, sy + y)) continue;
                walkable++;
                if (x == 0) edgeWalkable[0]++;
                if (x == w - 1) edgeWalkable[1]++;
                if (y == 0) edgeWalkable[2]++;
                if (y == h - 1) edgeWalkable[3]++;
            }
        }
        int area = w * h;
        int edgeThreshold = Math.max(1, Math.min(w, h) / 2);
        if (walkable * 5 < area * 3
                || edgeWalkable[0] < edgeThreshold
                || edgeWalkable[1] < edgeThreshold
                || edgeWalkable[2] < edgeThreshold
                || edgeWalkable[3] < edgeThreshold) return false;

        boolean[] seen = new boolean[area];
        int[] queue = new int[area];
        int head = 0, tail = 0;
        for (int x = 0; x < w; x++) {
            tail = addPatchEdge(c, solid, sx, sy, w, h, x, 0, seen, queue, tail);
            tail = addPatchEdge(c, solid, sx, sy, w, h, x, h - 1, seen, queue, tail);
        }
        for (int y = 1; y + 1 < h; y++) {
            tail = addPatchEdge(c, solid, sx, sy, w, h, 0, y, seen, queue, tail);
            tail = addPatchEdge(c, solid, sx, sy, w, h, w - 1, y, seen, queue, tail);
        }
        while (head < tail) {
            int cell = queue[head++];
            int x = cell % w, y = cell / w;
            if (x > 0) tail = addPatchEdge(c, solid, sx, sy, w, h, x - 1, y, seen, queue, tail);
            if (x + 1 < w) tail = addPatchEdge(c, solid, sx, sy, w, h, x + 1, y, seen, queue, tail);
            if (y > 0) tail = addPatchEdge(c, solid, sx, sy, w, h, x, y - 1, seen, queue, tail);
            if (y + 1 < h) tail = addPatchEdge(c, solid, sx, sy, w, h, x, y + 1, seen, queue, tail);
        }
        for (int y = 0; y < h; y++) {
            for (int x = 0; x < w; x++) {
                if (sourceWalkable(c, sx + x, sy + y) && !seen[y * w + x]) return false;
            }
        }
        return true;
    }

    private static boolean sourceWalkable(Canvas c, int x, int y) {
        return c.sourceMark[y][x] == 0;
    }

    private static boolean sourcePassable(Canvas c, boolean[] solid, int x, int y) {
        int tile = c.source[0][y * c.nw + x] & 0xFF;
        return sourceWalkable(c, x, y) && (solid == null || solid[tile]);
    }

    private static int addPatchEdge(Canvas c, boolean[] solid, int sx, int sy, int w, int h,
            int x, int y, boolean[] seen, int[] queue, int tail) {
        int cell = y * w + x;
        if (seen[cell] || !sourceWalkable(c, sx + x, sy + y)) return tail;
        seen[cell] = true;
        queue[tail++] = cell;
        return tail;
    }

    private static void addTarget(ArrayList<int[]> targets, int x, int y, int w, int h, Canvas c) {
        x = Math.max(1, Math.min(c.nw - w - 1, x));
        y = Math.max(1, Math.min(c.nh - h - 1, y));
        for (int[] target : targets) {
            boolean overlaps = x < target[0] + w && x + w > target[0]
                    && y < target[1] + h && y + h > target[1];
            if (overlaps) return;
        }
        targets.add(new int[] { x, y });
    }

    /** So o ve moi phia cua duong noi duoc don sach, va do xa toi da lap khoang troi ve phia ban do cu. */
    private static final int SEAM = 3, SEAM_REACH = 24;

    /**
     * Xoa moi thu ngan cach tai cho tiep giap ban do cu / phan ve them (mep phai va mep duoi): vach, troi, vat can
     * trong dai SEAM o hai ben duong noi duoc thay bang nen phang di duoc; khoang troi tu mep dat gan nhat cua
     * ban do cu toi duong noi cung duoc lap. Cho khac cua ban do giu nguyen.
     */
    private static void openSeam(Canvas c) {
        MapExpander.solidTiles(c.tileSet);
        boolean[] solid = MapExpander.HOLE.get(Integer.valueOf(c.tileSet));
        if (c.nw > c.w) {
            for (int y = 0; y < c.h; y++) {
                int r = c.w - 1;
                while (r >= 0 && isEmpty(c, solid, r, y)) r--;
                int from = r >= 0 && c.w - 1 - r <= SEAM_REACH ? Math.min(r + 1, c.w - SEAM) : c.w - SEAM;
                for (int x = Math.max(0, from); x < Math.min(c.nw, c.w + SEAM); x++) clear(c, solid, x, y);
            }
        }
        if (c.nh > c.h) {
            for (int x = 0; x < c.w; x++) {
                int r = c.h - 1;
                while (r >= 0 && isEmpty(c, solid, x, r)) r--;
                int from = r >= 0 && c.h - 1 - r <= SEAM_REACH ? Math.min(r + 1, c.h - SEAM) : c.h - SEAM;
                for (int y = Math.max(0, from); y < Math.min(c.nh, c.h + SEAM); y++) clear(c, solid, x, y);
            }
        }
    }

    private static boolean isEmpty(Canvas c, boolean[] solid, int x, int y) {
        return solid != null && solid[c.grids[0][y * c.nw + x] & 0xFF];   // o day la bang o TRONG
    }

    private static void clear(Canvas c, boolean[] solid, int x, int y) {
        if (c.mark[y][x] != 0 || isEmpty(c, solid, x, y)) c.floorCommon(x, y, 1, 1);
    }

    // ================================================================== 58 - Dinh Bich Ty (dong co, vach da)
    private static void paint58(Canvas c) {
        if (c.w != 50 || c.h != 50) return;   // toa do ben duoi do theo ban do goc 50x50
        // nen co cho toan bo vung moi
        c.floorCommon(c.w, 0, c.nw - c.w, c.nh);
        c.floorCommon(0, c.h, c.w, c.nh - c.h);
        // ben phai: hai cao nguyen co bac thang, duoi cung la dong co co bai dat
        c.stamp(24, 20, 16, 15, 50, 3);
        c.stamp(24, 20, 16, 15, 51, 27);
        c.stamp(1, 36, 15, 13, 51, 49);   // bo cot 0 (tuong vo hinh o mep trai ban do goc)
        // phia duoi: dong co, cao nguyen, dong co
        c.stamp(8, 36, 22, 13, 2, 52);
        c.stamp(24, 20, 16, 15, 27, 51);
        // cay: 128 la vang, 129 hoa hong, 15 la xanh
        c.object(52, 22, 129);
        c.object(60, 24, 15);
        c.object(54, 47, 128);
        c.object(59, 62, 15);
        c.object(18, 60, 129);
        c.object(2, 64, 15);
        c.object(44, 64, 128);
    }

    // ================================================================== 125 - Trieu Nhat Van Hai (thanh da)
    private static void paint125(Canvas c) {
        if (c.w != 60 || c.h != 60) return;   // toa do ben duoi do theo ban do goc 60x60
        // nen da cho toan bo vung moi
        c.floor(8, 28, c.w, 0, c.nw - c.w, c.nh);
        c.floor(8, 28, 0, c.h, c.w, c.nh - c.h);
        // loi noi san da qua khoang troi giua ban do cu va phan moi
        c.floor(8, 28, 52, 28, 9, 4);
        // ----- canh ben phai
        c.stamp(4, 4, 7, 7, 63, 4);          // vuon co vien da
        c.stamp(4, 4, 7, 7, 71, 4);
        c.stamp(13, 5, 4, 4, 68, 13);        // san hoa van
        c.stamp(43, 14, 10, 13, 65, 20);     // ho nuoc da buoc
        c.stamp(45, 28, 4, 4, 68, 36);
        c.stamp(4, 4, 7, 7, 63, 44);         // vuon co vien da
        c.stamp(4, 4, 7, 7, 71, 44);
        fence(c, 63, 17);
        fence(c, 73, 17);
        fence(c, 68, 57);
        for (int y = 14; y <= 56; y += 14) {
            c.object(61, y, 171);            // den xanh doc loi di
            c.object(78, y, 171);
        }
        c.object(62, 35, 116);               // den long do
        c.object(76, 35, 116);
        c.object(65, 54, 32);                // cay dao
        c.object(73, 54, 4);
        c.object(70, 70, 32);
        // ----- phia duoi
        c.stamp(4, 4, 7, 7, 4, 65);
        c.stamp(13, 5, 4, 4, 15, 68);
        c.stamp(43, 14, 10, 13, 24, 63);
        c.stamp(4, 4, 7, 7, 43, 66);
        c.stamp(4, 4, 7, 7, 51, 66);
        fence(c, 5, 62);
        fence(c, 36, 66);
        for (int x = 2; x <= 58; x += 14) c.object(x, 78, 171);
        c.object(13, 74, 116);
        c.object(37, 74, 116);
        c.object(21, 77, 48);                // da co cay
        c.object(56, 70, 32);
        c.object(65, 68, 49);
    }

    /** Hang rao do 4 o. */
    private static void fence(Canvas c, int x, int y) {
        c.object(x, y, 50);
        c.object(x + 1, y, 51);
        c.object(x + 2, y, 51);
        c.object(x + 3, y, 50);
        for (int i = 0; i < 4; i++) c.mark[y][x + i] = 1;   // rao chan nhu rao o ban do goc
    }

    // ------------------------------------------------------------------ xuat anh ban do de lay toa do
    static void dump(String name, int tileSet, int w, int h, byte[] bottom, byte[] trans, short[] elem, boolean clean, byte[][] mark) {
        try {
            BufferedImage tiles = ImageIO.read(new File("res/tiles/map/tile/" + tileSet + ".png"));
            if (tiles == null || bottom == null) return;
            BufferedImage out = new BufferedImage(w * 16, h * 16, BufferedImage.TYPE_INT_ARGB);
            Graphics2D g = out.createGraphics();
            g.setColor(new java.awt.Color(0x87CEEB));
            g.fillRect(0, 0, w * 16, h * 16);
            int perLine = tiles.getWidth() / 16, count = perLine * (tiles.getHeight() / 16);
            for (int y = 0; y < h; y++) {
                for (int x = 0; x < w; x++) {
                    int t = bottom[y * w + x] & 0xFF;
                    if (t >= count || t == 255) continue;
                    int[] m = MapExpander.matOf(trans != null && trans.length == w * h ? trans[y * w + x] & 7 : 0);
                    for (int py = 0; py < 16; py++) {
                        for (int px = 0; px < 16; px++) {
                            int c = tiles.getRGB(t % perLine * 16 + px, t / perLine * 16 + py);
                            if ((c >>> 24) < 128) continue;
                            int cx = 2 * px - 15, cy = 2 * py - 15;
                            int ox = (m[0] * cx + m[1] * cy + 15) / 2, oy = (m[2] * cx + m[3] * cy + 15) / 2;
                            out.setRGB(x * 16 + ox, y * 16 + oy, c);
                        }
                    }
                }
            }
            if (elem != null && elem.length % 3 == 0) {
                for (int i = 0; i < elem.length; i += 3) {
                    File f = new File("res/tiles/map/element/" + elem[i + 2] + ".png");
                    if (!f.isFile()) continue;
                    BufferedImage im = ImageIO.read(f);
                    g.drawImage(im, elem[i] * 16, (elem[i + 1] + 1) * 16 - im.getHeight(), null);
                }
            }
            if (clean) {   // anh sach de mang di ve: khong luoi, khong chu
                g.dispose();
                new File("../anh_map").mkdirs();
                ImageIO.write(out, "png", new File("../anh_map/" + name + ".png"));
                return;
            }
            if (mark != null) {   // to do o bi chan de kiem vach
                g.setColor(new java.awt.Color(255, 0, 0, 80));
                for (int y = 0; y < Math.min(h, mark.length); y++) {
                    for (int x = 0; x < Math.min(w, mark[y].length); x++) if (mark[y][x] != 0) g.fillRect(x * 16, y * 16, 16, 16);
                }
            }
            g.setColor(new java.awt.Color(0, 0, 0, 90));
            for (int x = 0; x <= w; x += 10) g.drawLine(x * 16, 0, x * 16, h * 16);
            for (int y = 0; y <= h; y += 10) g.drawLine(0, y * 16, w * 16, y * 16);
            g.setColor(java.awt.Color.BLACK);
            for (int y = 0; y < h; y += 10) {
                for (int x = 0; x < w; x += 10) g.drawString(x + "," + y, x * 16 + 2, y * 16 + 12);
            }
            g.dispose();
            new File("log/mapdump").mkdirs();
            ImageIO.write(out, "png", new File("log/mapdump/" + name + ".png"));
            StringBuilder sb = new StringBuilder();
            if (elem != null && elem.length % 3 == 0) {
                for (int i = 0; i < elem.length; i += 3) {
                    sb.append(elem[i]).append(',').append(elem[i + 1]).append(" id=").append(elem[i + 2]);
                    File f = new File("res/tiles/map/element/" + elem[i + 2] + ".png");
                    if (f.isFile()) {
                        BufferedImage im = ImageIO.read(f);
                        sb.append(' ').append(im.getWidth()).append('x').append(im.getHeight());
                    }
                    sb.append('\n');
                }
            }
            java.nio.file.Files.write(new File("log/mapdump/" + name + ".txt").toPath(), sb.toString().getBytes("UTF-8"));
        } catch (Throwable e) {
            System.out.println("[MapExpand] khong xuat duoc anh " + name + ": " + e);
        }
    }
}
