package common;
import base.Macro;
import javax.microedition.lcdui.Graphics;
import javax.microedition.lcdui.Image;
import model.Map;
public class DrawCarmck {
  public static final int TILE_WIDTH = 16;
  public static final int TILE_HEIGHT = 16;
  private static int m_bufWidth;
  private static int m_bufHeight;
  private static int m_prevX0;
  private static int m_prevY0;
  private static int m_prevX1;
  private static int m_prevY1;
  public static byte[] m_mapBuf;
  public static final int TILE_MASK = -1;
  public static Image m_tileKit1;
  private static int m_tilePerLine1;
  public static boolean m_updateBg = true;
  public static int PF_LV_WIDTH;
  public static int PF_LV_HEIGHT;
  private static int PF_WIDTH;
  private static int PF_HEIGHT;
  private static int PF_LEFT;
  private static int PF_TOP;
  static {
    PF_LV_WIDTH = Macro.SCREEN_WIDTH;
    PF_LV_HEIGHT = Macro.SCREEN_GAME_HEIGHT;
    PF_WIDTH = PF_LV_WIDTH;
    PF_HEIGHT = PF_LV_HEIGHT;
    PF_LEFT = 0;
    PF_TOP = 0;
  }
  public static void createBg() {
    // khung canh (ban HD co the phong rieng canh: nho hon man)
    PF_LV_WIDTH = base.HdWorld.view(base.HdWorld.screen(0));
    PF_LV_HEIGHT = base.HdWorld.view(base.HdWorld.screen(2));
    PF_WIDTH = PF_LV_WIDTH;
    PF_HEIGHT = PF_LV_HEIGHT;
    m_bufWidth = PF_LV_WIDTH - PF_LV_WIDTH % 16 + 32;
    m_bufHeight = PF_LV_HEIGHT - PF_LV_HEIGHT % 16 + 32;
    Map.getInstance().imgMap = Image.createImage(m_bufWidth, m_bufHeight);
    Map.getInstance().gimgMap = Map.getInstance().imgMap.getGraphics();
    m_tileKit1 = Map.getInstance().imgMaterial;
    m_mapBuf = Map.getInstance().bytsMap_Ground_Kmack;
    hdFull = true;   // ban do moi: ve lai toan bo nen HD
  }
  public static int getTile(int x, int y) {
    int id = Map.getInstance().bytColumn * y + x;
    return id;
  }

  // ================= Mo rong ban do ra ngoai mep (khung nhin x1.5 rong hon ban do cu) =================
  // Sinh dia hinh moi tu chinh cac o cua ban do (kieu "Wave Function Collapse" rut gon):
  //  - hoc cap o ke nhau (trai-phai, tren-duoi) xuat hien trong ban do goc va tan suat;
  //  - lan luot dien o ngoai mep tu gan ra xa, chi chon o "hop" voi cac o ke da co;
  //  - cang xa mep cang uu tien o nen pho bien nhat (tuyet / co / nuoc...) -> chuyen dan ve nen tron, khong lap.
  // Ket qua co dinh theo ban do (hat giong theo toa do) nen khong nhap nhay khi cuon.
  private static final int EXT_M = 40;          // so o mo rong moi phia
  private static int[] ext;                      // khoa o (tile*8 + flag) hoac -1, kich thuoc ew x eh
  private static int extW, extH, extCols, extRows;
  private static byte[] extFor;                  // ban do da sinh (so sanh tham chieu)
  private static int extFiller = -1;

  private static int keyAt(int i, int j) {
    Map m = Map.getInstance();
    int id = (m.bytColumn & 0xFF) * j + i;
    if (id < 0 || id >= m_mapBuf.length) return -1;
    int t = m_mapBuf[id];
    if (t == -1) return -1;
    int flag = 0;
    if (m.bytsMap_Ground_Transform != null && id < m.bytsMap_Ground_Transform.length) flag = m.bytsMap_Ground_Transform[id] & 7;
    return (t & 0xFF) * 8 + flag;
  }

  private static void count(java.util.Hashtable h, int a, int b) {
    if (a < 0 || b < 0) return;
    Integer ka = new Integer(a);
    java.util.Hashtable row = (java.util.Hashtable) h.get(ka);
    if (row == null) {
      row = new java.util.Hashtable();
      h.put(ka, row);
    }
    Integer kb = new Integer(b);
    int[] c = (int[]) row.get(kb);
    if (c == null) row.put(kb, new int[] { 1 }); else c[0]++;
  }

  private static int cnt(java.util.Hashtable h, int a, int b) {
    java.util.Hashtable row = (java.util.Hashtable) h.get(new Integer(a));
    if (row == null) return 0;
    int[] c = (int[]) row.get(new Integer(b));
    return c == null ? 0 : c[0];
  }

  private static int hash(int x, int y) {
    int h = x * 73856093 ^ y * 19349663 ^ 0x5bd1e995;
    h ^= h >>> 13;
    h *= 0x5bd1e995;
    return (h ^ (h >>> 15)) & 0x7FFFFFFF;
  }

  private static void buildExt() {
    Map m = Map.getInstance();
    int cols = m.bytColumn & 0xFF, rows = m.bytRow & 0xFF;
    if (m_mapBuf == null || cols <= 0 || rows <= 0) {
      ext = null;
      return;
    }
    if (ext != null && extFor == m_mapBuf && extCols == cols && extRows == rows) return;
    extFor = m_mapBuf;
    extCols = cols;
    extRows = rows;
    extW = cols + 2 * EXT_M;
    extH = rows + 2 * EXT_M;
    ext = new int[extW * extH];
    // thong ke cap ke nhau + tan suat
    java.util.Hashtable right = new java.util.Hashtable(), left = new java.util.Hashtable();
    java.util.Hashtable down = new java.util.Hashtable(), up = new java.util.Hashtable();
    java.util.Hashtable freq = new java.util.Hashtable();
    int best = -1, bestN = 0;
    for (int j = 0; j < rows; j++) {
      for (int i = 0; i < cols; i++) {
        int k = keyAt(i, j);
        if (k < 0) continue;
        Integer kk = new Integer(k);
        int[] f = (int[]) freq.get(kk);
        if (f == null) { f = new int[1]; freq.put(kk, f); }
        f[0]++;
        if (f[0] > bestN) { bestN = f[0]; best = k; }
        if (i + 1 < cols) { int r = keyAt(i + 1, j); count(right, k, r); count(left, r, k); }
        if (j + 1 < rows) { int d = keyAt(i, j + 1); count(down, k, d); count(up, d, k); }
      }
    }
    extFiller = best;
    for (int i = 0; i < ext.length; i++) ext[i] = -2;   // -2 = chua dien
    for (int j = 0; j < rows; j++) {
      for (int i = 0; i < cols; i++) ext[(j + EXT_M) * extW + i + EXT_M] = keyAt(i, j);
    }
    // dien tung vong tu trong ra ngoai
    int[] cand = new int[256];
    int[] wgt = new int[256];
    for (int ring = 1; ring <= EXT_M; ring++) {
      int x0 = EXT_M - ring, y0 = EXT_M - ring, x1 = EXT_M + cols - 1 + ring, y1 = EXT_M + rows - 1 + ring;
      for (int pass = 0; pass < 2; pass++) {
        for (int y = y0; y <= y1; y++) {
          for (int x = x0; x <= x1; x++) {
            if (x != x0 && x != x1 && y != y0 && y != y1) continue;   // chi o tren vong
            int idx = y * extW + x;
            if (ext[idx] != -2) continue;
            int L = x > 0 ? ext[idx - 1] : -2, R = x < extW - 1 ? ext[idx + 1] : -2;
            int U = y > 0 ? ext[idx - extW] : -2, D = y < extH - 1 ? ext[idx + extW] : -2;
            // lan 1: chi dien o co hang xom da biet o ca 2 truc neu co the (goc dien o lan 2)
            if (pass == 0 && ((L < 0 && R < 0) || (U < 0 && D < 0)) && !((L >= 0 || R >= 0) && (U >= 0 || D >= 0))) {
              if ((x == x0 || x == x1) && (y == y0 || y == y1)) continue;
            }
            // tap ung vien = cac o tung dung canh 1 hang xom da biet
            int nc = 0;
            java.util.Hashtable srcRow = null;
            if (L >= 0) srcRow = (java.util.Hashtable) right.get(new Integer(L));
            else if (U >= 0) srcRow = (java.util.Hashtable) down.get(new Integer(U));
            else if (R >= 0) srcRow = (java.util.Hashtable) left.get(new Integer(R));
            else if (D >= 0) srcRow = (java.util.Hashtable) up.get(new Integer(D));
            int dist = ring;
            if (srcRow != null) {
              java.util.Enumeration en = srcRow.keys();
              while (en.hasMoreElements() && nc < cand.length) {
                int t = ((Integer) en.nextElement()).intValue();
                int w = 1;
                if (L >= 0) { int c = cnt(right, L, t); if (c == 0) continue; w *= c; }
                if (U >= 0) { int c = cnt(down, U, t); if (c == 0) continue; w *= c; }
                if (R >= 0) { int c = cnt(left, R, t); if (c == 0) continue; w *= c; }
                if (D >= 0) { int c = cnt(up, D, t); if (c == 0) continue; w *= c; }
                if (w > 1000000) w = 1000000;
                if (t == extFiller) w = w * (1 + dist / 2);   // xa mep: nghieng ve nen pho bien
                cand[nc] = t;
                wgt[nc] = w;
                nc++;
              }
            }
            int pick = extFiller;
            if (nc > 0) {
              long sum = 0;
              for (int i = 0; i < nc; i++) sum += wgt[i];
              long r = hash(x, y) % sum;
              for (int i = 0; i < nc; i++) {
                r -= wgt[i];
                if (r < 0) { pick = cand[i]; break; }
              }
            }
            ext[idx] = pick;
          }
        }
      }
    }
  }

  /**
   * Khoa o nen (tile*8 + flag) tai (x, y), -1 = khong ve. Trong ban do: o goc; ngoai mep: o sinh them;
   * xa hon vung sinh them: o nen pho bien nhat.
   */
  public static int tileKey(int x, int y) {
    Map m = Map.getInstance();
    int cols = m.bytColumn & 0xFF, rows = m.bytRow & 0xFF;
    if (x >= 0 && y >= 0 && x < cols && y < rows) return keyAt(x, y);
    // ngoai mep map: khong ve gi (nen den), khong con dia hinh gia/nen tron mo rong
    return -1;
  }
  public static void mappedDraw(int tileX0, int tileY0, int tileX1, int tileY1) {
    if (m_bufWidth <= 0 || m_bufHeight <= 0 || m_tileKit1 == null) return;   // ban do dang nap, bo dem chua tao
    int posY = tileY0 * 16 % m_bufHeight;
    for (int j = tileY0; j <= tileY1; ++j) {
      int posX = tileX0 * 16 % m_bufWidth;
      for (int i = tileX0; i <= tileX1; ++i) {
        int key = tileKey(i, j);
        Map.getInstance().gimgMap.setClip(posX, posY, 16, 16);
        if (key < 0) {   // ngoai map: xoa o cu trong bo dem vong
          Map.getInstance().gimgMap.setColor(0);
          Map.getInstance().gimgMap.fillRect(posX, posY, 16, 16);
        }
        if (key >= 0) {
          int drawX = key >> 3;
          m_tilePerLine1 = m_tileKit1.getWidth() / 16;
          int perLine = m_tilePerLine1;
          int drawY = drawX / perLine * 16;
          drawX = drawX % perLine * 16;
          Map.getInstance().gimgMap.drawRegion(m_tileKit1, drawX, drawY, 16, 16, key & 7, posX, posY, 0);
        }
        posX += 16;
        if (posX >= m_bufWidth) {
          posX -= m_bufWidth;
        }
      }
      posY += 16;
      if (posY >= m_bufHeight) {
        posY -= m_bufHeight;
      }
    }
  }
  private static void copyFromBackImage(Graphics g, int modX, int modY, int w, int h, int screenX, int screenY) {
    g.setClip(screenX, screenY, w, h);
    g.drawImage(Map.getInstance().imgMap, screenX - modX, screenY - modY, 0);
  }
  // ---- bo dem nen HD: giong bo dem nen goc (cuon vong) nhung o do phan giai that ----
  private static Image hdBg;
  private static Graphics hdBgG;
  private static int hdS, hdW, hdH;
  private static Image hdKit;
  private static byte[] hdMap;
  private static boolean hdFull = true;
  private static int hdX0, hdY0, hdX1, hdY1;

  /** Ve cac o (tileX0..tileX1, tileY0..tileY1) vao bo dem nen HD (vi tri cuon vong). */
  private static void hdMappedDraw(int tileX0, int tileY0, int tileX1, int tileY1) {
    int perLine = m_tileKit1.getWidth() / 16;
    if (perLine <= 0) return;
    int t16 = base.HdWorld.r(16);
    int posY = tileY0 * 16 % m_bufHeight;
    if (posY < 0) posY += m_bufHeight;
    for (int j = tileY0; j <= tileY1; ++j) {
      int posX = tileX0 * 16 % m_bufWidth;
      if (posX < 0) posX += m_bufWidth;
      for (int i = tileX0; i <= tileX1; ++i) {
        int hx = base.HdWorld.r(posX), hy = base.HdWorld.r(posY);
        hdBgG.setClip(hx, hy, t16, t16);
        hdBgG.setColor(0);
        hdBgG.fillRect(hx, hy, t16, t16);
        int key = tileKey(i, j);
        if (key >= 0) {
          int t = key >> 3;
          base.HdWorld.drawTileTo(hdBgG, m_tileKit1, t % perLine * 16, t / perLine * 16, key & 7, posX, posY);
        }
        posX += 16;
        if (posX >= m_bufWidth) posX -= m_bufWidth;
      }
      posY += 16;
      if (posY >= m_bufHeight) posY -= m_bufHeight;
    }
  }

  private static void hdCopy(Graphics real, int modX, int modY, int w, int h, int screenX, int screenY) {
    if (w <= 0 || h <= 0) return;
    int ox = base.HdWorld.offX(), oy = base.HdWorld.offY();
    int x0 = base.HdWorld.r(screenX), y0 = base.HdWorld.r(screenY);
    real.setClip(ox + x0, oy + y0, base.HdWorld.r(screenX + w) - x0, base.HdWorld.r(screenY + h) - y0);
    // vi tri diem logic modX trong bo dem HD la r(modX) -> dat sao cho no trung voi r(screenX)
    real.drawImage(hdBg, ox + x0 - base.HdWorld.r(modX), oy + y0 - base.HdWorld.r(modY), 0);
  }

  /**
   * Che do HD: o tile ve vao bo dem nen HD (chi ve them cac o moi lo ra khi cuon), roi chep len man hinh
   * bang toi da 4 lenh - nhanh hon nhieu so voi ve lai ~900 o moi khung hinh.
   */
  private static void hdDraw(Graphics g, int camX, int camY) {
    if (m_tileKit1 == null || m_mapBuf == null || m_bufWidth <= 0 || m_bufHeight <= 0) {
      return;
    }
    int S = base.HdWorld.scaleKey();
    Graphics real = base.HdWorld.real();
    if (real == null) return;
    try {
      if (hdBg == null || hdS != S || hdW != m_bufWidth || hdH != m_bufHeight) {
        hdBg = null;
        hdBgG = null;
        hdBg = Image.createImage(base.HdWorld.r(m_bufWidth), base.HdWorld.r(m_bufHeight));
        hdBgG = hdBg.getGraphics();
        hdS = S;
        hdW = m_bufWidth;
        hdH = m_bufHeight;
        hdFull = true;
      }
    } catch (Throwable t) {
      hdBg = null;   // het bo nho: bo qua nen HD khung hinh nay
      return;
    }
    if (hdKit != m_tileKit1 || hdMap != m_mapBuf) {
      hdKit = m_tileKit1;
      hdMap = m_mapBuf;
      hdFull = true;
    }
    int ax0 = camX / 16, ax1 = ax0 + Macro.SCREEN_WIDTH / 16 + 1;
    int ay0 = camY / 16, ay1 = ay0 + Macro.SCREEN_GAME_HEIGHT / 16 + 1;
    if (hdFull) {
      hdFull = false;
      hdMappedDraw(ax0, ay0, ax1, ay1);
    } else {
      if (hdX0 != ax0) {
        if (hdX0 < ax0) hdMappedDraw(hdX1 + 1, ay0, ax1, ay1);
        else hdMappedDraw(ax0, ay0, hdX0 - 1, ay1);
      }
      if (hdY0 != ay0 || hdY1 != ay1) {
        if (hdY0 < ay0) hdMappedDraw(ax0, hdY1 + 1, ax1, ay1);
        else hdMappedDraw(ax0, ay0, ax1, hdY0 - 1);
      }
    }
    hdX0 = ax0;
    hdX1 = ax1;
    hdY0 = ay0;
    hdY1 = ay1;
    int W = Macro.SCREEN_WIDTH, H = Macro.SCREEN_GAME_HEIGHT;
    int modX0 = camX % m_bufWidth, modY0 = camY % m_bufHeight;
    int modX1 = (camX + W) % m_bufWidth, modY1 = (camY + H) % m_bufHeight;
    if (modX1 > modX0) {
      if (modY1 > modY0) {
        hdCopy(real, modX0, modY0, W, H, 0, 0);
      } else {
        hdCopy(real, modX0, modY0, W, H - modY1, 0, 0);
        hdCopy(real, modX0, 0, W, modY1, 0, H - modY1);
      }
    } else if (modY1 > modY0) {
      hdCopy(real, modX0, modY0, W - modX1, H, 0, 0);
      hdCopy(real, 0, modY0, modX1, H, W - modX1, 0);
    } else {
      hdCopy(real, modX0, modY0, W - modX1, H - modY1, 0, 0);
      hdCopy(real, modX0, 0, W - modX1, modY1, 0, H - modY1);
      hdCopy(real, 0, modY0, modX1, H - modY1, W - modX1, 0);
      hdCopy(real, 0, 0, modX1, modY1, W - modX1, H - modY1);
    }
    real.setClip(0, 0, 32767, 32767);
    m_updateBg = true;   // khi tat HD se ve lai bo dem nen thuong
    Map.getInstance().blnDrawCartoon = true;
  }

  public static void mapFastDraw(Graphics g, int camX, int camY) {
    if (base.HdWorld.active) {
      hdDraw(g, camX, camY);
      return;
    }
    if (m_bufWidth <= 0 || m_bufHeight <= 0) return;   // bo dem nen chua tao (dang vao map)
    int alignedX0 = camX / 16;
    int alignedX1 = alignedX0 + Macro.SCREEN_WIDTH / 16 + 1;
    int alignedY0 = camY / 16;
    int alignedY1 = alignedY0 + Macro.SCREEN_GAME_HEIGHT / 16 + 1;
    if (m_updateBg) {
      m_updateBg = false;
      mappedDraw(alignedX0, alignedY0, alignedX1, alignedY1);
      m_prevX0 = alignedX0;
      m_prevY0 = alignedY0;
      m_prevX1 = alignedX1;
      m_prevY1 = alignedY1;
    }
    int start;
    int end;
    if (m_prevX0 != alignedX0) {
      if (m_prevX0 < alignedX0) {
        start = m_prevX1 + 1;
        end = alignedX1;
      } else {
        start = alignedX0;
        end = m_prevX0 - 1;
      }
      mappedDraw(start, alignedY0, end, alignedY1);
      m_prevX0 = alignedX0;
      m_prevX1 = alignedX1;
    }
    if (m_prevY0 != alignedY0 || m_prevY1 != alignedY1) {
      if (m_prevY0 < alignedY0) {
        start = m_prevY1 + 1;
        end = alignedY1;
      } else {
        start = alignedY0;
        end = m_prevY0 - 1;
      }
      mappedDraw(alignedX0, start, alignedX1, end);
      m_prevY0 = alignedY0;
      m_prevY1 = alignedY1;
    }
    int modX0 = camX % m_bufWidth;
    int modY0 = camY % m_bufHeight;
    int modX1 = (camX + Macro.SCREEN_WIDTH) % m_bufWidth;
    int modY1 = (camY + Macro.SCREEN_GAME_HEIGHT) % m_bufHeight;
    if (modX1 > modX0) {
      if (modY1 > modY0) {
        copyFromBackImage(g, modX0, modY0, Macro.SCREEN_WIDTH, Macro.SCREEN_GAME_HEIGHT, 0, 0);
      } else {
        copyFromBackImage(g, modX0, modY0, Macro.SCREEN_WIDTH, Macro.SCREEN_GAME_HEIGHT - modY1, 0, 0);
        copyFromBackImage(g, modX0, 0, Macro.SCREEN_WIDTH, modY1, 0, PF_TOP + Macro.SCREEN_GAME_HEIGHT - modY1);
      }
    } else if (modY1 > modY0) {
      copyFromBackImage(g, modX0, modY0, Macro.SCREEN_WIDTH - modX1, Macro.SCREEN_GAME_HEIGHT, 0, 0);
      copyFromBackImage(g, 0, modY0, modX1, Macro.SCREEN_GAME_HEIGHT, PF_LEFT + Macro.SCREEN_WIDTH - modX1, 0);
    } else {
      copyFromBackImage(g, modX0, modY0, Macro.SCREEN_WIDTH - modX1, Macro.SCREEN_GAME_HEIGHT - modY1, 0, 0);
      copyFromBackImage(g, modX0, 0, Macro.SCREEN_WIDTH - modX1, modY1, 0, PF_TOP + Macro.SCREEN_GAME_HEIGHT - modY1);
      copyFromBackImage(g, 0, modY0, modX1, Macro.SCREEN_GAME_HEIGHT - modY1, PF_LEFT + Macro.SCREEN_WIDTH - modX1, 0);
      copyFromBackImage(g, 0, 0, modX1, modY1, PF_LEFT + Macro.SCREEN_WIDTH - modX1, PF_TOP + Macro.SCREEN_GAME_HEIGHT - modY1);
    }
    g.setClip(0, 0, Macro.SCREEN_WIDTH, Macro.SCREEN_HEIGHT);
    Map.getInstance().blnDrawCartoon = true;
  }
}