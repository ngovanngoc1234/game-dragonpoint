package longtinh.ext;

import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.File;
import java.util.ArrayList;
import javax.imageio.ImageIO;

/** Tien ich xuat anh dump map de kiem tra toa do va dia hinh. */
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

    static void paint(Canvas c) {
        paintFromSource(c);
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
