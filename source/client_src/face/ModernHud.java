package face;

import base.DCanvas;
import base.Macro;
import base.Param;
import common.UiSkin;
import java.util.Vector;
import javax.microedition.lcdui.Graphics;
import means.ChatContent;
import model.Map;
import model.ORPMe;
import model.ORole;
import model.TaskObject;

/**
 * Man hinh chinh kieu moi (theo longtinh.net, ban gon): thanh cap/HP/MP + o VIP goc trai, tien + nut Menu/Thu/Tin/BXH + ban do nho
 * goc phai, bang nhiem vu, khung chat co tab, nut tron Tui/Bang/Ban kem phim tat.
 * Chi bat khi man hinh logic rong (UiSkin.enabled()); man hinh nho van dung giao dien cu.
 */
public final class ModernHud {

  // ma chuc nang (giong GameUI.doKey) + mo rong
  public static final int F_CHAT_INPUT = 5;
  public static final int F_CHAT_LOG = 6;
  public static final int F_MAP = 8;
  public static final int F_TASK = 14;
  public static final int F_BAG = 15;
  public static final int F_ROLE = 16;
  public static final int F_TEAM = 17;
  public static final int F_FRIEND = 18;
  public static final int F_GUILD = 19;
  public static final int F_MAIL = 22;
  public static final int F_SKILL = 100;
  public static final int F_RANK = 101;
  public static final int F_NEWS = 102;
  public static final int F_RECHARGE = 103;
  public static final int F_MENU = 104;
  public static final int F_HOTBAR0 = 200;      // 200..207 = o phim tat ky nang
  public static final int F_ATTACK = 300;       // nut danh thuong (ban dien thoai)
  /** Ban dien thoai: cum nut danh thuong + ky nang goc phai duoi (kieu game nhap vai hanh dong). Launcher APK/iOS bat. */
  public static volatile boolean actionPad = false;
  /** So o ky nang quanh nut danh (lay tu thanh phim tat Q W E R ...). */
  public static final int PAD_SKILLS = 5;
  public static final int F_TOGGLE_TOP = 301, F_TOGGLE_BOT = 302;
  public static final int F_DODGE = 303;
  public static final int F_RIDE = 304;         // Rubi: cuoi / xuong thu cuoi (canh duoi vien)        // nut ne: lui nhanh nguoc huong dang nhin
  /**
   * Neo cho nut xac nhan (v) / huy (x) tren dien thoai (toa do man hinh, cap nhat moi khung): dat 2 nut canh nhau,
   * mep phai = padRightX, mep duoi = padTopY, duong kinh goi y = padUnit. padTopY < 0: chua co cum ky nang.
   */
  public static int padTopY = -1, padRightX, padUnit;
  /** Thanh phim tat an/hien (ban dien thoai): mac dinh an cho rong man. */
  private static boolean topOpen = false, botOpen = false;
  private static int hotX, hotY, hotS = 30, hotGap = 3;

  private static final String[] CHAT_TABS = { "Tất cả", "Khu", "Thế giới", "Đội", "Bang", "Riêng", "Hệ thống" };
  private static int chatTab = 0;
  private static boolean chatOpen = true;
  private static boolean questOpen = true;
  /** Phim chu cai cho xu ly (DCanvas.keyPressed dat, GameUI.logic doc). */
  public static volatile int pendingKey = 0;

  // vung cham (tinh lai moi khung hinh)
  // x,y,w,h,function. Truoc day chi 16 cho: 17 nut dau da day mang -> o chat, Tui, Bang, Ban khong bam duoc.
  private static int[][] btn = new int[48][5];
  private static int btnCount = 0;
  private static int chatX, chatY, chatW, chatH, chatTabY, chatInputY;
  private static int[] chatTabX = new int[CHAT_TABS.length + 1];
  private static int questX, questY, questW, questHeadH, questBottom;
  private static int toggleChatX, toggleChatY;

  private ModernHud() {}

  /** HUD moi can man hinh logic >= 560x260 (vd cua so 1920x975 -> 640x325); nho hon dung HUD cu. */
  public static boolean on() {
    return Macro.SCREEN_WIDTH >= 560 && Macro.SCREEN_HEIGHT >= 260;
  }

  /** Chieu cao vach kinh nghiem mong o day man hinh. */
  private static int bottomH() {
    return Math.max(8, Macro.FONTHEIGHT - 6);
  }

  /** Ban kinh nut tron du chua chu dai nhat. */
  private static int radiusFor(String widest, int min) {
    return Math.max(min, (Macro.font.stringWidth(widest) + 4) >> 1);
  }

  private static void addBtn(int x, int y, int w, int h, int f) {
    if (btnCount < btn.length) {
      btn[btnCount][0] = x;
      btn[btnCount][1] = y;
      btn[btnCount][2] = w;
      btn[btnCount][3] = h;
      btn[btnCount][4] = f;
      btnCount++;
    }
  }

  /**
   * He so thu nho ca HUD (client HD): bo cuc tinh tren khung W/K x H/K roi ve thu K lan -> moi khoi nho gon deu nhau,
   * chu van net (phong vector). Ban J2ME khong co hop thu nho thi K = 1.
   */
  public static final double HUD_SCALE = 0.8;
  /** He so dang dung o khung hinh vua ve (de doi toa do cham). */
  private static double k = 1;

  /** Doi toa do HUD (trong hop thu nho) ra toa do man hinh. */
  private static int sc(int v) {
    return (int) (v * k + 0.5);
  }

  /** Cham trong vung (toa do HUD). */
  private static boolean hit(DCanvas c, int x, int y, int w, int h) {
    return c.IsPointerDown(sc(x), sc(y), sc(w), sc(h));
  }

  // ======================================================================== ve
  // Bo cuc gon theo mau longtinh.net: cac khoi sat mep, thanh mong, nut tron nho, khong con thanh kinh nghiem day.
  public static void draw(Graphics g, GameUI ui) {
    padTopY = -1;   // cum ky nang dat lai moi khung (drawActionPad gan lai khi co ve)
    for (int i = 0; i < slotR.length; i++) slotR[i] = 0;
    int W0 = Macro.SCREEN_WIDTH, H0 = Macro.SCREEN_HEIGHT;
    int cx0 = g.getClipX(), cy0 = g.getClipY(), cw0 = g.getClipWidth(), ch0 = g.getClipHeight();
    if (base.HdWorld.boxBegin(g, 0, 0, W0, H0, HUD_SCALE)) {
      k = HUD_SCALE;
      try {
        drawBody(g, ui, (int) (W0 / k), (int) (H0 / k));
      } finally {
        base.HdWorld.boxEnd(g);
        g.setClip(cx0, cy0, cw0, ch0);
      }
    } else {
      k = 1;
      drawBody(g, ui, W0, H0);
    }
    // drawMapBanner(g, W0, H0);   // Rubi: tat ten map khi vao map
    // vung cham hieu ung (GameUI doc) theo toa do man hinh
    Param.GAME_UI_ME_DRAWBUFFX = (short) sc(Param.GAME_UI_ME_DRAWBUFFX);
    Param.GAME_UI_ME_DRAWBUFFY = (short) sc(Param.GAME_UI_ME_DRAWBUFFY);
  }

  // ---- ten ban do hien giua tren khi vao map moi (3 giay, mo dan) ----
  private static String bannerMap = null;
  private static long bannerAt = 0;

  private static void drawMapBanner(Graphics g, int W, int H) {
    String name = Map.getInstance() != null ? Map.getInstance().strName : null;
    if (name == null || name.length() == 0) return;
    long now = System.currentTimeMillis();
    if (!name.equals(bannerMap)) {
      bannerMap = name;
      bannerAt = now;
    }
    long t = now - bannerAt;
    if (t > 4200) return;
    int a = t < 300 ? (int) (t * 255 / 300) : t > 3400 ? (int) ((4200 - t) * 255 / 800) : 255;
    if (a <= 0) return;
    double kk = 1.6;   // chu to hon chu thuong
    int cx0 = g.getClipX(), cy0 = g.getClipY(), cw0 = g.getClipWidth(), ch0 = g.getClipHeight();
    boolean boxed = base.HdWorld.boxBegin(g, 0, 0, W, H, kk);
    int w = boxed ? (int) (W / kk) : W, h = boxed ? (int) (H / kk) : H;
    try {
      int fh = Macro.FONTHEIGHT;
      int tw = Macro.font.stringWidth(name);
      int bw = tw + 120, bh = fh + 12;
      int bx = (w - bw) >> 1, by = h * 22 / 100;
      UiSkin.glass(bx + 30, by, bw - 60, bh, 0x000000, a * 150 / 255);
      UiSkin.glass(bx, by + (bh >> 1) - 1, 30, 2, 0xE0B050, a);
      UiSkin.glass(bx + bw - 30, by + (bh >> 1) - 1, 30, 2, 0xE0B050, a);
      UiSkin.glass(bx + 30, by, bw - 60, 1, 0xE0B050, a * 200 / 255);
      UiSkin.glass(bx + 30, by + bh - 1, bw - 60, 1, 0xE0B050, a * 200 / 255);
      if (a > 90) UiSkin.shadowText(name, (w - tw) >> 1, by + 6, 0xFFE08A);
    } finally {
      if (boxed) base.HdWorld.boxEnd(g);
      g.setClip(cx0, cy0, cw0, ch0);
    }
  }

  private static void drawBody(Graphics g, GameUI ui, int W, int H) {
    btnCount = 0;
    int fh = Macro.FONTHEIGHT;
    int barH = fh;

    // ---- goc trai tren: cap + exp% | HP | MP  + o VIP ----
    int sx = 2, sy = 2, sw = Math.max(110, Math.min(Math.max(130, fh * 9), W / 4));
    int expPct = 0;
    if (ORPMe.ME.ShowNextEXP > 0 && ORPMe.ME.ShowEXP >= 0 && ORPMe.ME.ShowEXP <= ORPMe.ME.ShowNextEXP) {
      expPct = (int) ((long) ORPMe.ME.ShowEXP * 1000 / ORPMe.ME.ShowNextEXP);
    } else if (ORPMe.ME.ShowEXP < 0 || ORPMe.ME.ShowNextEXP <= 0) {
      expPct = 1000;
    }
    // khung nhan vat gon (kieu game mobile): huy hieu cap tron + VIP ben trai, HP/MP/luc chien thang hang ben phai
    int D = 2 * barH + 2;                  // huy hieu cap
    int pad = 4;
    int bx0 = sx + pad + D + 6;            // cot thanh
    int bw = sw - D / 2;                   // HP/MP cung do rong
    int pH = 3 * barH + 2 * 2 + pad * 2;   // cao khung
    int pW = bx0 + bw + pad - sx;
    UiSkin.glass(sx, sy, pW, pH, 0x000000, 150);
    UiSkin.glass(sx, sy, pW, 1, 0xC9A45C, 170);
    UiSkin.glass(sx, sy + pH - 1, pW, 1, 0xC9A45C, 170);
    UiSkin.glass(sx, sy, 1, pH, 0xC9A45C, 170);
    UiSkin.glass(sx + pW - 1, sy, 1, pH, 0xC9A45C, 170);
    // huy hieu cap: vong vang, so cap, vong kinh nghiem mong ben trong
    int cx = sx + pad, cy = sy + pad;
    g.setColor(0x6E4E1E);
    g.fillArc(cx, cy, D, D, 0, 360);
    g.setColor(0xE0B050);
    g.fillArc(cx, cy, D, D, 90, -(int) (360L * expPct / 1000));   // phan kinh nghiem
    g.setColor(0x1E150C);
    g.fillArc(cx + 3, cy + 3, D - 6, D - 6, 0, 360);
    String lvs = String.valueOf(ORPMe.ME.shtLevel);
    UiSkin.shadowText(lvs, cx + ((D - Macro.font.stringWidth(lvs)) >> 1), cy + ((D - fh) >> 1), 0xFFE08A);
    // VIP: the nho duoi huy hieu
    int vh = barH - 2, vy = cy + D + 3, vw = D;
    UiSkin.glass(cx, vy, vw, vh, 0x7A1E1E, 220);
    g.setColor(0xE0B050);
    g.drawRect(cx, vy, vw - 1, vh - 1);
    String vip = "VIP 0";
    UiSkin.smallCenterText(vip, cx, vy, vw, vh, 0xFFE08A, 0.8);
    addBtn(cx, vy - 2, vw, vh + 6, F_RECHARGE);
    // HP / MP
    int ry = sy + pad;
    UiSkin.statBar(bx0, ry, bw, barH, ORPMe.ME.intHP, ORPMe.ME.intHPMax, 0x5BE38F, 0x1F9A55, "HP");
    UiSkin.statBar(bx0, ry + barH + 2, bw, barH, ORPMe.ME.intMP, ORPMe.ME.intMPMax, 0x63B5F5, 0x1F6FC0, "MP");
    // luc chien: kim cuong do + so vang; ben phai % kinh nghiem
    int py = ry + 2 * (barH + 2);
    PowerHub.tickHud();
    int dc = py + barH / 2, gx = bx0 + 6, dr = Math.max(4, barH / 3);
    g.setColor(0xE0503A);
    g.fillTriangle(gx - dr, dc, gx, dc - dr, gx + dr, dc);
    g.setColor(0xA02A1E);
    g.fillTriangle(gx - dr, dc, gx + dr, dc, gx, dc + dr);
    String pw = PowerHub.myPowerText();
    UiSkin.shadowText(pw, gx + dr + 5, py, 0xF2C463);
    if (PowerHub.hudDelta != 0 && System.currentTimeMillis() - PowerHub.hudDeltaAt < 4000) {
      String d = (PowerHub.hudDelta > 0 ? "+" : "-") + PowerHub.fmt(Math.abs((long) PowerHub.hudDelta));
      UiSkin.shadowText(d, gx + dr + 9 + Macro.font.stringWidth(pw), py, PowerHub.hudDelta > 0 ? 0x6BE38F : 0xF06A5A);
    } else {
      String ep = (expPct / 10) + "." + (expPct % 10) + "%";
      UiSkin.text(ep, bx0 + bw - Macro.font.stringWidth(ep) - 2, py, 0xB8A27A);
    }
    addBtn(sx, sy, pW, pH, F_ROLE);
    int barBottom = sy + pH;
    // hieu ung (buff/debuff) ngay duoi
    Param.GAME_UI_ME_DRAWBUFFX = (short) sx;
    Param.GAME_UI_ME_DRAWBUFFY = (short) (barBottom + 2);
    try {
      ORPMe.ME.drawEffect(g, Param.GAME_UI_ME_DRAWBUFFX, Param.GAME_UI_ME_DRAWBUFFY);
    } catch (Exception e) {
    }

    // ---- muc tieu dang chon (giua tren) ----
    drawTarget(g, W, barH);

    // ---- goc phai tren: vang + diem ----
    int pillH = fh + 2;
    String gold = shortMoney(ORPMe.Gold);
    String pts = shortMoney(Macro.FEE_POINT);
    int pw2 = Macro.font.stringWidth(pts) + pillH * 2 + 6;
    int pw1 = Macro.font.stringWidth(gold) + pillH * 2 + 6;
    int px2 = W - 2 - pw2;
    int px1 = px2 - 4 - pw1;
    UiSkin.pill(px1, 2, pw1, pillH);
    UiSkin.coin(px1 + 3, 2 + ((pillH - 10) >> 1), 10);
    UiSkin.text(gold, px1 + 16, 3, UiSkin.TEXT);
    UiSkin.plus(px1 + pw1 - pillH + 1, 3, pillH - 2);
    UiSkin.pill(px2, 2, pw2, pillH);
    UiSkin.diamond(px2 + 3, 2 + ((pillH - 10) >> 1), 10);
    UiSkin.text(pts, px2 + 16, 3, UiSkin.TEXT);
    UiSkin.plus(px2 + pw2 - pillH + 1, 3, pillH - 2);
    addBtn(px1, 0, pw1, pillH + 4, F_RECHARGE);
    addBtn(px2, 0, pw2, pillH + 4, F_RECHARGE);

    // ---- ban do nho: hop co dinh vien vang, tieu de "Ten map · K1" o dai tren ----
    int mapW = ui.hudMiniWidth();
    int mapH = ui.hudMiniHeight();
    int topY = 2 + pillH + 4;
    int boxW = Math.max(112, Math.min(150, fh * 8));
    int titleH = fh + 2;
    int areaH = boxW * 7 / 10;
    int boxH = titleH + areaH;
    int mapX = W - 3 - boxW;
    g.setColor(0x1A120C);
    g.fillRect(mapX - 2, topY - 2, boxW + 4, boxH + 4);
    g.setColor(0xC9A24A);
    g.drawRect(mapX - 2, topY - 2, boxW + 3, boxH + 3);
    g.setColor(0x6E5426);
    g.drawRect(mapX - 1, topY - 1, boxW + 1, boxH + 1);
    UiSkin.glass(mapX, topY, boxW, titleH, 0x2A1C10, 220);
    String mname = (Map.getInstance().strName != null ? Map.getInstance().strName : "") + " · K1";
    mname = clip(mname, boxW - 4);
    UiSkin.text(mname, mapX + ((boxW - Macro.font.stringWidth(mname)) >> 1), topY + 1, 0xF6E6C4);
    int ay = topY + titleH;
    g.setColor(0x0E1418);
    g.fillRect(mapX, ay, boxW, areaH);
    if (mapW > 0 && mapH > 0) {
      double k = Math.min((double) (boxW - 4) / mapW, (double) (areaH - 4) / mapH);
      if (k > 4) k = 4;
      int dw = (int) (mapW * k), dh = (int) (mapH * k);
      int dx = mapX + ((boxW - dw) >> 1), dy = ay + ((areaH - dh) >> 1);
      int cx0 = g.getClipX(), cy0 = g.getClipY(), cw0 = g.getClipWidth(), ch0 = g.getClipHeight();
      if (base.HdWorld.boxBegin(g, dx, dy, dw + 2, dh + 2, k)) {
        try {
          ui.hudDrawMiniMap(g, 0, 0);
        } finally {
          base.HdWorld.boxEnd(g);
          g.setClip(cx0, cy0, cw0, ch0);
        }
      } else {
        ui.hudDrawMiniMap(g, mapX + ((boxW - mapW) >> 1), ay + ((areaH - mapH) >> 1));
      }
    }
    UiSkin.part("minimap", mapX - 4, topY - 4, boxW + 8, boxH + 8);   // khung go cua bo theme (neu co) phu len vien vang
    addBtn(mapX - 2, topY - 2, boxW + 4, boxH + 4, F_MAP);
    int mapBottom = topY + boxH + 3;

    // ---- nut tron Menu / Thu / Tin hang ngang ben trai ban do, BXH duoi Tin ----
    int r = radiusFor("Menu", Math.max(9, fh - 3));
    int step = 2 * r + 4;
    int bx3 = mapX - 6 - r;
    int by1 = topY + r;
    if (actionPad) {
      // ban dien thoai: gom thanh an/hien - 1 nut 3 gach, cham de mo hang Menu/Thu/Tin/BXH va hang Tui/Bang/Ban ben trai
      toggleButton(g, bx3, by1, r, topOpen, true);
      addBtn(bx3 - r, by1 - r, 2 * r, 2 * r, F_TOGGLE_TOP);
      if (topOpen) {
        String[] lb = { "Menu", "Thư", "Tin", "BXH" };
        int[] fn = { F_MENU, F_MAIL, F_CHAT_LOG, F_RANK };   // "Tin" = tin nhan (server khong gui ban tin nen F_NEWS chi hien Menu Chinh)
        for (int i = 0; i < 4; i++) {
          int x = bx3 - (4 - i) * step;
          UiSkin.roundButton(x, by1, r, lb[i], null, i == 2);
          addBtn(x - r, by1 - r, 2 * r, 2 * r, fn[i]);
        }
      }
      // cung nut do mo them hang thu hai ngay duoi: Tui / Bang / Ban (truoc o goc phai duoi, vuong tay)
      int by2 = by1 + step;
      if (topOpen) {
        String[] lb = { "K.năng", "Túi", "Bang", "Bạn" };
        int[] fn = { F_SKILL, F_BAG, F_GUILD, F_FRIEND };
        for (int i = 0; i < 4; i++) {
          int x = bx3 - (4 - i) * step;
          UiSkin.roundButton(x, by2, r, lb[i], null, i == 3);
          addBtn(x - r, by2 - r, 2 * r, 2 * r, fn[i]);
        }
      }
    } else {
    UiSkin.roundButton(bx3 - 2 * step, by1, r, "Menu", null, false);
    addBtn(bx3 - 2 * step - r, by1 - r, 2 * r, 2 * r, F_MENU);
    UiSkin.roundButton(bx3 - step, by1, r, "Thư", null, false);
    addBtn(bx3 - step - r, by1 - r, 2 * r, 2 * r, F_MAIL);
    UiSkin.roundButton(bx3, by1, r, "Tin", null, true);
    addBtn(bx3 - r, by1 - r, 2 * r, 2 * r, F_CHAT_LOG);
    UiSkin.roundButton(bx3, by1 + step, r, "BXH", null, false);
    addBtn(bx3 - r, by1 + step - r, 2 * r, 2 * r, F_RANK);
    }

    // ---- bang nhiem vu (sat mep phai, duoi ban do) ----
    questW = actionPad ? Math.max(110, Math.min(fh * 8, W / 6))      // ban dien thoai: bang nho gon
        : Math.max(130, Math.min(Math.max(160, fh * 11), W / 4));
    questX = W - questW;
    questY = mapBottom + 4;
    drawQuest(g, fh);

    // ---- vach kinh nghiem mong o day man hinh ----
    drawExpBar(g, W, H, fh);

    // ---- bo cuc day: chat (trai) | phim tat ky nang (giua) | nut tron (phai) ----
    int rr = radiusFor("Bang", Math.max(10, fh - 2));
    int bot = bottomH();
    int rightW = 3 * (2 * rr + 4) + 4;
    chatW = Math.max(170, Math.min(W * 34 / 100, Math.max(240, fh * 16)));
    int midL = 2 + chatW + 6;
    int midR = W - rightW - 4;
    int gap = 3;
    int s = Math.min(Math.max(24, fh * 2), ((midR - midL) - gap * 3 + gap) / GameUI.HOTBAR_SLOTS - gap);
    if (s < 20) {
      // man hinh hep: thu nho khung chat de nhuong cho thanh ky nang
      chatW = Math.max(130, W - rightW - 4 - (GameUI.HOTBAR_SLOTS * 23 + gap * 3) - 14);
      midL = 2 + chatW + 6;
      s = Math.max(18, ((midR - midL) - gap * 3 + gap) / GameUI.HOTBAR_SLOTS - gap);
    }
    hotS = s;
    hotGap = gap;
    hotY = H - bot - 2 - s;
    int hw = ui.hotbarWidth(s, gap);
    hotX = (W - hw) >> 1;
    if (hotX < midL) hotX = midL;
    if (hotX + hw > midR) hotX = Math.max(midL, midR - hw);
    if (!actionPad) {   // dien thoai: moi o ky nang da nam o cum ben phai, bo thanh phim tat duoi
      ui.drawModernHotbar(g, hotX, hotY, s, gap);
      for (int i = 0; i < GameUI.HOTBAR_SLOTS; i++) {
        addBtn(ui.hotbarSlotX(hotX, i, s, gap), hotY, s, s, F_HOTBAR0 + i);
      }
    }

    // ---- khung chat (goc trai duoi) ----
    drawChat(g, W, H, fh);

    // ---- nut tron Tui/Bang/Ban (goc phai duoi), phim tat ngay duoi ----
    int baseY = H - bot - fh - rr;
    int x3 = W - 4 - rr;
    int x2 = x3 - 2 * rr - 4;
    int x1 = x2 - 2 * rr - 4;
    if (actionPad) {
      // ban dien thoai: Tui/Bang/Ban da gom vao nut an/hien goc phai tren; goc phai duoi danh cho cum chien dau
      drawActionPad(g, ui, W, H, H - bot - 4, fh);
    } else {
    UiSkin.roundButton(x1, baseY, rr, "Túi", "B", false);
    addBtn(x1 - rr, baseY - rr, 2 * rr, 2 * rr + fh, F_BAG);
    UiSkin.roundButton(x2, baseY, rr, "Bang", "G", false);
    addBtn(x2 - rr, baseY - rr, 2 * rr, 2 * rr + fh, F_GUILD);
    UiSkin.roundButton(x3, baseY, rr, "Bạn", "H", true);
    addBtn(x3 - rr, baseY - rr, 2 * rr, 2 * rr + fh, F_FRIEND);
    }

    // ---- giu o ky nang -> mo bang gan ky nang; bang ve tren cung ----
    checkHold();
    if (pickSlot >= 0) drawPicker(g, ui, W, H, fh);
  }

  /** Nut tron an/hien thanh phim tat: 3 gach (dong) hoac dau X (dang mo). */
  private static void toggleButton(Graphics g, int cx, int cy, int r, boolean open, boolean badge) {
    UiSkin.roundButton(cx, cy, r, "", null, badge && !open);
    g.setColor(0xFFE9A8);
    int w = r, t = Math.max(2, r / 6);
    if (!open) {
      for (int i = -1; i <= 1; i++) g.fillRect(cx - w / 2, cy + i * (t * 2 + 1) - t / 2, w, t);
    } else {
      for (int i = -t / 2; i <= t / 2; i++) {
        g.drawLine(cx - w / 2 + i, cy - w / 2, cx + w / 2 + i, cy + w / 2);
        g.drawLine(cx + w / 2 + i, cy - w / 2, cx - w / 2 + i, cy + w / 2);
      }
    }
  }

  // ---- cum nut chien dau (ban dien thoai) ----
  private static final java.util.Hashtable PAD_IMG = new java.util.Hashtable();

  /** Hinh tron trong suot: nen rgb do mo alpha, vien ring (do day t). */
  private static javax.microedition.lcdui.Image padCircle(int r, int rgb, int alpha, int ring, int ringAlpha, int t) {
    String key = r + ":" + rgb + ":" + alpha + ":" + ring + ":" + ringAlpha + ":" + t;
    javax.microedition.lcdui.Image im = (javax.microedition.lcdui.Image) PAD_IMG.get(key);
    if (im != null) return im;
    int n = r * 2;
    int[] px = new int[n * n];
    for (int y = 0; y < n; y++) {
      for (int x = 0; x < n; x++) {
        double dx = x + 0.5 - r, dy = y + 0.5 - r, d = Math.sqrt(dx * dx + dy * dy);
        double a = Math.max(0, Math.min(1, r - d));                     // khu rang cua mep ngoai
        if (a <= 0) continue;
        boolean edge = d > r - t;
        int c = edge ? ring : rgb, al = (int) ((edge ? ringAlpha : alpha) * a);
        if (!edge && d > r - t - 1.5) al = (int) (alpha * 0.6 + ringAlpha * 0.4);   // chuyen vien muot
        px[y * n + x] = (al << 24) | (c & 0xFFFFFF);
      }
    }
    im = javax.microedition.lcdui.Image.createRGBImage(px, n, n, true);
    PAD_IMG.put(key, im);
    return im;
  }

  /** Mot o ky nang tron: nen mo, icon + hoi chieu tu thanh phim tat, nhan phim nho. */
  /** Tam + ban kinh cac o cum ky nang (khung vua ve), de bang gan ky nang to sang o dang gan. */
  private static int[] slotX = new int[GameUI.HOTBAR_SLOTS], slotY = new int[GameUI.HOTBAR_SLOTS], slotR = new int[GameUI.HOTBAR_SLOTS];

  private static void padSlot(Graphics g, GameUI ui, int slot, int sx, int sy, int r, int s) {
    if (slot < slotR.length) {
      slotX[slot] = sx;
      slotY[slot] = sy;
      slotR[slot] = r;
    }
    padSlotFace(g, ui, slot, sx, sy, r);
    if (holdSlot == slot) {
      // dang giu: vong vang chay quanh o cho toi luc mo bang
      int deg = (int) Math.min(360, (System.currentTimeMillis() - holdAt) * 360 / HOLD_MS);
      g.setColor(0xFFD35A);
      for (int i = 0; i < 3; i++) g.drawArc(sx - r + i, sy - r + i, 2 * (r - i) - 1, 2 * (r - i) - 1, 90, -deg);
    }
    addBtn(sx - r, sy - r, 2 * r, 2 * r, F_HOTBAR0 + slot);
  }

  /** Mat o ky nang: nen tron mo, icon + hoi chieu; o trong co dau +. */
  private static void padSlotFace(Graphics g, GameUI ui, int slot, int sx, int sy, int r) {
    int s = r * 2 * 3 / 4;
    g.drawImage(padCircle(r, 0x1E140C, 205, 0xF2D28A, 230, 2), sx - r, sy - r, Graphics.TOP | Graphics.LEFT);
    int is = s * 3 / 4;
    ui.drawHotbarSlot(g, slot, sx - is / 2, sy - is / 2, is);
    if (ui.hotbarEmpty(slot)) {
      // o trong: dau + mo de biet cham vao la gan ky nang
      int p = Math.max(5, r / 3), t = Math.max(2, r / 9);
      g.setColor(0xB89A62);
      g.fillRect(sx - p, sy - t / 2, 2 * p, t);
      g.fillRect(sx - t / 2, sy - p, t, 2 * p);
    }
  }

  /** Nhan chu nho can giua tai (cx, y): ten (cat bot cho vua maxW) + [phim]. */
  private static void padLabel(Graphics g, String name, String key, int cx, int y, int maxW) {
    javax.microedition.lcdui.Font old = g.getFont();
    javax.microedition.lcdui.Font f = javax.microedition.lcdui.Font.getFont(old.getFace(), javax.microedition.lcdui.Font.STYLE_PLAIN, javax.microedition.lcdui.Font.SIZE_SMALL);
    g.setFont(f);
    String k = key.length() > 0 ? "[" + key + "]" : "";
    String t = name == null ? "" : name;
    while (t.length() > 1 && f.stringWidth(t + k) > maxW) t = t.substring(0, t.length() - 1);
    String all = t + k;
    if (all.length() > 0) {
      int w = f.stringWidth(all);
      int x = cx - w / 2;
      g.setColor(0x000000);
      g.drawString(all, x + 1, y + 1, Graphics.TOP | Graphics.LEFT);
      g.drawString(all, x - 1, y + 1, Graphics.TOP | Graphics.LEFT);
      g.setColor(0xFFF2D0);
      g.drawString(all, x, y, Graphics.TOP | Graphics.LEFT);
    }
    g.setFont(old);
  }

  /** Nut tron nho co chu ben trong (nut ne, icon tien ich hang tren). */
  private static void padSmall(Graphics g, int x, int y, int rr, String in, String label, int f) {
    g.drawImage(padCircle(rr, 0x1E140C, 205, 0xF2D28A, 230, 2), x - rr, y - rr, Graphics.TOP | Graphics.LEFT);
    javax.microedition.lcdui.Font old = g.getFont();
    javax.microedition.lcdui.Font b = javax.microedition.lcdui.Font.getFont(old.getFace(), javax.microedition.lcdui.Font.STYLE_BOLD, javax.microedition.lcdui.Font.SIZE_MEDIUM);
    g.setFont(b);
    UiSkin.shadowText(in, x - b.stringWidth(in) / 2, y - b.getHeight() / 2, 0xFFE9A8);
    g.setFont(old);
    addBtn(x - rr, y - rr, 2 * rr, 2 * rr, f);
  }

  /**
   * Vi tri theo anh mau (don vi = px cua anh mau cao 316, goc = tam nut Danh):
   * phim 1..5 xoan oc tu duoi-trai len tren-phai, 2 o phu ben trai ngoai cung.
   */
  private static final int[][] PAD_POS = {
    {-95, 57}, {-80, 0}, {-62, -50}, {-22, -80}, {30, -68},   // phim 1..5 (5 thap xuong cho xac nhan/huy duoi bang nhiem vu)
    {-132, 2}, {-149, 60},                                  // o phu 6, 7
  };

  private static void drawActionPad(Graphics g, GameUI ui, int W, int H, int rowTop, int fh) {
    // ti le: anh mau cao 316 px; dung ~0.68 chieu cao man cho ca cum
    int k1000 = H * 760 / 316;                            // he so x1000 (ca cum ~0.76 chieu cao man)
    int A = 40 * k1000 / 1000;                            // ban kinh nut danh
    int r = Math.max(18, 22 * k1000 / 1000);              // ban kinh o ky nang
    int s = r * 2 * 3 / 4;                                // canh icon trong o
    int lh = javax.microedition.lcdui.Font.getFont(0, 0, javax.microedition.lcdui.Font.SIZE_SMALL).getHeight();
    int safe = Math.max(14, W * 2 / 100);                 // tranh goc bo tron cua dien thoai
    int cx = W - safe - Math.max(A + 2, 30 * k1000 / 1000 + r - 8);   // Rubi bo nut Ne: phim 5 / nut Danh sat mep
    int cy = rowTop - (62 * k1000 / 1000 + r + 2);   // khong con nhan chu duoi o
    // nut danh thuong: hinh tron dac + vong. Rubi: dich cheo vao goc phai duoi them chut (cac o ky nang giu nguyen)
    cy += 11 * k1000 / 1000;
    final int sx0 = cx, sy0 = cy;                         // ca cum dich cung nut Danh
    g.drawImage(padCircle(A, 0x24160E, 215, 0xF2D28A, 235, 3), cx - A, cy - A, Graphics.TOP | Graphics.LEFT);
    g.drawImage(padCircle(A * 3 / 4, 0x7A2A1C, 235, 0xF2C463, 200, 2), cx - A * 3 / 4, cy - A * 3 / 4, Graphics.TOP | Graphics.LEFT);
    javax.microedition.lcdui.Font old = g.getFont();
    javax.microedition.lcdui.Font b = javax.microedition.lcdui.Font.getFont(old.getFace(), javax.microedition.lcdui.Font.STYLE_BOLD, old.getSize());
    g.setFont(b);
    String t = "Đánh";
    UiSkin.shadowText(t, cx - b.stringWidth(t) / 2, cy - b.getHeight() / 2, 0xFFE9A8);
    g.setFont(old);
    addBtn(cx - A, cy - A, 2 * A, 2 * A, F_ATTACK);
    // cac o ky nang
    int n = Math.min(PAD_POS.length, GameUI.HOTBAR_SLOTS);
    for (int i = 0; i < n; i++) {
      padSlot(g, ui, i, sx0 + PAD_POS[i][0] * k1000 / 1000, sy0 + PAD_POS[i][1] * k1000 / 1000, r, s);
    }
    // nut Cuoi / Xuong: tron nho sat canh duoi, ben trai o phu 7
    if (ORPMe.ME != null) {
      if (ORPMe.ME.intPetId != 0) rideId = ORPMe.ME.intPetId;
      boolean riding = ORPMe.ME.blnSelectedRide || ORPMe.ME.intPetId != 0;
      int rr = Math.max(16, r * 4 / 5);
      padSmall(g, sx0 - 205 * k1000 / 1000, sy0 + 62 * k1000 / 1000, rr, riding ? "Xuống" : "Cưỡi", null, F_RIDE);
    }
    // nhom nut nho (muc tieu / xac nhan / huy - phan ve rieng) dat o goc phai, sat mep, ngay tren cum:
    // duoi bang nhiem vu neu du cho, khong thi canh trai bang nhiem vu. Khong de gi giua man choi.
    int unit = Math.max(18, A * 2 / 3);
    int clusterTop = cy - A;
    for (int i = 0; i < n; i++) clusterTop = Math.min(clusterTop, sy0 + PAD_POS[i][1] * k1000 / 1000 - r);
    // ngay duoi bang nhiem vu, sat mep phai (Rubi: thu nho bang nhiem vu, dat xac nhan/huy ben duoi)
    // Rubi: xac nhan/huy dat len tren cum ky nang, sat mep phai
    int right = W - safe, bottom = Math.max(questBottom + 4 + unit, clusterTop - 4);
    padTopY = sc(bottom);
    padRightX = sc(right);
    padUnit = sc(unit);
  }

  // ---- bang gan ky nang vao o phim tat (giu o ky nang, hoac cham o trong) ----
  /** Thoi gian giu o ky nang de mo bang doi ky nang (ms). */
  private static final int HOLD_MS = 600;
  /** O dang mo bang chon (-1 = dong). */
  private static int pickSlot = -1;
  private static int pickPage = 0, pickPages = 1;
  /** Tab cua bang: 0 = Sơ Cấp (bytRank 1), 1 = Cao Cấp (bytRank 2) - giong man Ky nang cua game. */
  private static int pickTab = 0;
  private static final String[] PICK_TABS = { "Sơ Cấp", "Cao Cấp" };
  private static int holdSlot = -1;
  private static long holdAt;
  /** Vung cham cua bang: x, y, w, h, ma (>=0: vi tri ky nang trong vSkillList; -1 dong; -2 trang truoc; -3 trang sau; -4/-5 tab). */
  private static int[][] pickBtn = new int[40][5];
  private static int pickBtnCount = 0;
  private static int pickX, pickY, pickW, pickH;

  /** Thu cuoi gan nhat (de cuoi lai sau khi xuong). */
  private static int rideId;

  /** Tim thu cuoi trong danh sach Tran Thu (uu tien con da truong thanh - giai doan 2). */
  private static int findMount() {
    ORPMe me = ORPMe.ME;
    if (me == null) return 0;
    int any = 0;
    java.util.Hashtable[] lists = { me.hPackagePet, base.Param.getInstance().hPackage };
    for (int k = 0; k < lists.length; ++k) {
      if (lists[k] == null) continue;
      for (java.util.Enumeration e = lists[k].elements(); e.hasMoreElements();) {
        Object o = e.nextElement();
        if (!(o instanceof model.PackageObject)) continue;
        model.PackageObject p = (model.PackageObject) o;
        if (p.petKey <= 0) continue;   // ma thu cuoi that la petKey (khong phai value = diem nuoi)
        if (p.shtStage == 2) return p.petKey;
        if (any == 0) any = p.petKey;
      }
    }
    return any;
  }

  /** Cuoi / xuong thu cuoi: giong Trieu hoan / Thu hoi trong Tran Thu. */
  private static void toggleRide() {
    ORPMe me = ORPMe.ME;
    if (me == null) return;
    // ma Tran Thu tren may chu danh so theo tung nhan vat tu 1 (bang pet.pet_id); danh sach tui Tran Thu co the rong
    int id = rideId != 0 ? rideId : findMount();
    if (id == 0) id = 1;
    rideId = id;
    if (me.blnSelectedRide || me.intPetId != 0) {
      me.delPet();
      me.intPetId = 0;
      network.NetSend.getInstance().sendPetHandle((byte) 3, id);   // may chu: hidePet + xuong thu cuoi
      return;
    }
    me.intPetId = id;
    network.NetSend.getInstance().sendPetHandle((byte) 2, id);     // may chu: showPet + hieu ung cuoi
  }

  public static boolean pickerOpen() {
    return pickSlot >= 0;
  }

  public static void openPicker(int slot) {
    pickSlot = slot;
    pickPage = 0;
    // mo dung tab cua ky nang dang gan o o nay (o trong: Sơ Cấp)
    pickTab = 0;
    GameUI ui = GameUI.getInstance();
    int cur = ui != null ? ui.hotbarSkillIndex(slot) : -1;
    if (cur >= 0) pickTab = skillTab((model.SkillObject) Param.getInstance().vSkillList.elementAt(cur));
    holdSlot = -1;
    pickBtnCount = 0;
  }

  public static void closePicker() {
    pickSlot = -1;
    pickBtnCount = 0;
  }

  /** Giu yen ngon tay tren o ky nang du HOLD_MS thi mo bang; nha tay som thi thoi. */
  private static void checkHold() {
    if (holdSlot < 0) return;
    DCanvas c = DCanvas.getInstance();
    if (!c.blnPointerPressed) {
      holdSlot = -1;
    } else if (System.currentTimeMillis() - holdAt >= HOLD_MS) {
      openPicker(holdSlot);
    }
  }

  private static void addPick(int x, int y, int w, int h, int code) {
    if (pickBtnCount < pickBtn.length) {
      int[] b = pickBtn[pickBtnCount++];
      b[0] = x;
      b[1] = y;
      b[2] = w;
      b[3] = h;
      b[4] = code;
    }
  }

  /** Tab cua ky nang: Cao Cấp (bytRank 2) -> 1, con lai -> 0. */
  private static int skillTab(model.SkillObject so) {
    return so != null && so.bytRank == 2 ? 1 : 0;
  }

  /** Ky nang co the gan (chu dong, da hoc). */
  private static boolean usable(model.SkillObject so) {
    return so != null && !so.blnPassivity && so.intId > 0 && so.bytLv > 0;
  }

  /**
   * Moi ky nang chu dong cua tab (vi tri trong Param.vSkillList), ca Sơ Cấp lan Cao Cấp nhu man Ky nang;
   * ky nang da hoc xep truoc, chua hoc xep sau (ve mo, khong gan duoc).
   */
  private static java.util.Vector activeSkills(int tab) {
    java.util.Vector v = new java.util.Vector();
    java.util.Vector all = Param.getInstance().vSkillList;
    if (all == null) return v;
    for (int pass = 0; pass < 2; pass++) {
      for (int i = 0; i < all.size(); i++) {
        model.SkillObject so = (model.SkillObject) all.elementAt(i);
        if (so == null || so.blnPassivity || skillTab(so) != tab) continue;
        if ((pass == 0) == usable(so)) v.addElement(new Integer(i));
      }
    }
    return v;
  }

  /** So ky nang da hoc trong tab. */
  private static int learnedCount(int tab) {
    int n = 0;
    java.util.Vector all = Param.getInstance().vSkillList;
    if (all == null) return 0;
    for (int i = 0; i < all.size(); i++) {
      model.SkillObject so = (model.SkillObject) all.elementAt(i);
      if (usable(so) && skillTab(so) == tab) n++;
    }
    return n;
  }

  private static void drawPicker(Graphics g, GameUI ui, int W, int H, int fh) {
    pickBtnCount = 0;
    UiSkin.glass(0, 0, W, H, 0x000000, 140);
    if (pickSlot < slotR.length && slotR[pickSlot] > 0) {
      // o dang gan: ve lai sang tren lop toi + vong vang de biet dang gan cho o nao
      int sx = slotX[pickSlot], sy = slotY[pickSlot], r = slotR[pickSlot];
      padSlotFace(g, ui, pickSlot, sx, sy, r);
      g.setColor(0xFFD35A);
      for (int i = 0; i < 3; i++) g.drawArc(sx - r - 2 + i, sy - r - 2 + i, 2 * (r + 2 - i) - 1, 2 * (r + 2 - i) - 1, 0, 360);
    }
    java.util.Vector list = activeSkills(pickTab);
    int cur = ui.hotbarSkillIndex(pickSlot);
    javax.microedition.lcdui.Font old = g.getFont();
    javax.microedition.lcdui.Font small = javax.microedition.lcdui.Font.getFont(old.getFace(), javax.microedition.lcdui.Font.STYLE_PLAIN, javax.microedition.lcdui.Font.SIZE_SMALL);
    int sh = small.getHeight();
    // o: icon to de cham (>= ~11% canh ngan), ten nho ben duoi
    int cs = Math.max(40, Math.min(H * 15 / 100, 64));
    int gap = Math.max(8, cs / 5);
    int cellW = Math.max(cs + gap * 2, small.stringWidth("Thiên Long Trả") + 8), cellH = cs + sh + gap;
    int titleH = fh + 12, pad = 14, tabH = fh + 12;
    int maxW = W * 80 / 100, maxH = H * 84 / 100;
    int cols = Math.max(3, Math.min(6, (maxW - pad * 2) / cellW));
    int rows = Math.max(1, Math.min(3, (maxH - titleH - tabH - pad * 2 - fh - 10) / cellH));
    int per = cols * rows;
    pickPages = Math.max(1, (list.size() + per - 1) / per);
    if (pickPage >= pickPages) pickPage = pickPages - 1;
    int usedRows = rows;   // bang giu nguyen co khi doi tab
    pickW = cols * cellW + pad * 2;
    pickH = titleH + tabH + pad + usedRows * cellH + fh + 14;
    pickX = (W - pickW) / 2;
    pickY = (H - pickH) / 2;
    UiSkin.panel(pickX, pickY, pickW, pickH);
    int tw = Math.min(pickW - 60, Math.max(Macro.font.stringWidth("Gắn kỹ năng") + 40, pickW * 2 / 3));
    UiSkin.titlePlate(pickX + (pickW - tw) / 2, pickY + 4, tw, titleH - 6, "Gắn kỹ năng");
    int cb = Math.max(24, titleH - 8);
    UiSkin.closeButton(pickX + pickW - cb - 6, pickY + 6, cb);
    addPick(pickX + pickW - cb - 12, pickY, cb + 12, cb + 12, -1);
    // hang tab Sơ Cấp / Cao Cấp (kem so ky nang da hoc)
    int tabY = pickY + titleH + 4, tabW = Math.min((pickW - pad * 2 - 8) / 2, Math.max(140, fh * 8));
    for (int t = 0; t < 2; t++) {
      int tx = pickX + pickW / 2 + (t == 0 ? -tabW - 4 : 4);
      UiSkin.menuButton(tx, tabY, tabW, tabH - 4, PICK_TABS[t] + " (" + learnedCount(t) + ")", t == pickTab);
      addPick(tx, tabY - 4, tabW, tabH + 4, -4 - t);
    }
    int gy = tabY + tabH + pad / 2;
    if (list.size() == 0) {
      UiSkin.centerText(pickTab == 1 ? "Chưa có kỹ năng Cao Cấp" : "Chưa có kỹ năng Sơ Cấp", pickX, gy, pickW, cellH, UiSkin.TEXT);
    }
    g.setFont(small);
    int start = pickPage * per;
    for (int k = 0; k < per && start + k < list.size(); k++) {
      int vi = ((Integer) list.elementAt(start + k)).intValue();
      model.SkillObject so = (model.SkillObject) Param.getInstance().vSkillList.elementAt(vi);
      int col = k % cols, row = k / cols;
      int x = pickX + pad + col * cellW + (cellW - cs) / 2, y = gy + row * cellH;
      UiSkin.bagSlot(x, y, cs, -1, false);
      javax.microedition.lcdui.Image icon = ui.skillIcon(so);
      if (icon != null) base.HdWorld.drawIcon(g, icon, x + 2, y + 2, cs - 4, 34);
      boolean ok = usable(so);
      if (!ok) {
        // chua hoc: phu toi + chu "Chưa học", khong cham duoc
        UiSkin.glass(x, y, cs, cs, 0x000000, 150);
        String cl = "Chưa học";
        UiSkin.shadowText(cl, x + cs / 2 - small.stringWidth(cl) / 2, y + cs / 2 - sh / 2, 0xC8B89A);
      }
      if (vi == cur) UiSkin.focus(x, y, cs, cs);
      String nm = so.strName == null ? "" : so.strName;
      int lim = cellW - 4;
      if (small.stringWidth(nm) > lim) {
        while (nm.length() > 1 && small.stringWidth(nm + "..") > lim) nm = nm.substring(0, nm.length() - 1);
        nm = nm + "..";
      }
      UiSkin.shadowText(nm, x + cs / 2 - small.stringWidth(nm) / 2, y + cs + 2, vi == cur ? 0xFFD35A : ok ? 0xFFF2D0 : 0x9A8C74);
      if (ok) addPick(pickX + pad + col * cellW, y - gap / 2, cellW, cs + sh + gap, vi);
    }
    g.setFont(old);
    // dong duoi: goi y + chuyen trang
    int by = pickY + pickH - fh - 10;
    String hint = cur >= 0 ? "Chạm kỹ năng để đổi. Giữ ô kỹ năng để mở lại bảng này." : "Chạm kỹ năng để gắn vào ô. Giữ ô kỹ năng để đổi sau.";
    if (pickPages > 1) {
      int bw = Math.max(fh * 2, 40);
      UiSkin.button(pickX + pad, by, bw, fh + 6, "<", false);
      addPick(pickX + pad - 6, by - 8, bw + 12, fh + 22, -2);
      UiSkin.button(pickX + pickW - pad - bw, by, bw, fh + 6, ">", false);
      addPick(pickX + pickW - pad - bw - 6, by - 8, bw + 12, fh + 22, -3);
      hint = (pickPage + 1) + "/" + pickPages;
    }
    g.setFont(small);
    int hw = small.stringWidth(hint);
    UiSkin.shadowText(hint, pickX + (pickW - hw) / 2, by + (fh + 6 - sh) / 2, 0xD8C7A0);
    g.setFont(old);
  }

  private static void pickerTouch(GameUI ui, DCanvas c) {
    // chi xu ly lan cham moi: ngon tay con giu (tu lan cham mo bang) thi khong duoc tinh la "cham ngoai bang"
    // (getPointer bat blsTouchEvent moi khung; lan cham moi la khi co toa do nhan CurPressedX >= 0)
    if (!c.blsTouchEvent || c.CurPressedX < 0) return;
    for (int i = 0; i < pickBtnCount; i++) {
      int[] b = pickBtn[i];
      if (hit(c, b[0], b[1], b[2], b[3])) {
        if (b[4] == -1) {
          closePicker();
        } else if (b[4] == -2) {
          pickPage = (pickPage + pickPages - 1) % pickPages;
        } else if (b[4] == -3) {
          pickPage = (pickPage + 1) % pickPages;
        } else if (b[4] == -4 || b[4] == -5) {
          pickTab = -4 - b[4];
          pickPage = 0;
        } else if (b[4] >= 0) {
          ui.hotbarBindSkill(pickSlot, b[4]);
          closePicker();
        }
        return;
      }
    }
    // cham ngoai bang: dong; cham trong bang (cho trong) thi thoi
    if (pickBtnCount > 0 && !hit(c, pickX, pickY, pickW, pickH)) {
      c.blsTouchEvent = false;
      closePicker();
    }
  }

  private static java.util.Timer DODGE_TIMER;

  private static void dodge(final DCanvas c) {
    int d = model.ORPMe.ME != null ? model.ORPMe.ME.bytDirection : 2;
    final int k = d == 1 ? c.GAME_KEY_DOWN : d == 2 ? c.GAME_KEY_UP : d == 3 ? c.GAME_KEY_RIGHT : c.GAME_KEY_LEFT;
    c.keyPressed(k);
    if (DODGE_TIMER == null) DODGE_TIMER = new java.util.Timer();
    DODGE_TIMER.schedule(new java.util.TimerTask() {
      public void run() { c.keyReleased(k); }
    }, 400);
  }

  private static void drawTarget(Graphics g, int W, int barH) {
    ORole t = null;
    if (Param.getInstance().intSelectId >= 0) {
      if (Param.getInstance().oSelectRole != null) {
        t = Param.getInstance().oSelectRole;
      } else if (Param.getInstance().oSelectNpc != null) {
        t = Param.getInstance().oSelectNpc;
      }
    }
    if (t == null) return;
    String name = t.strNickName != null ? t.strNickName : "";
    int hp = t.intHP, hpMax = t.intHPMax, lv = t.shtLevel;
    int w = Math.max(140, Math.min(240, W * 22 / 100));
    int x = (W - w) >> 1;
    int y = 2;
    boolean monster = Param.getInstance().oSelectRole != null;
    UiSkin.shadowText(name, x + ((w - Macro.font.stringWidth(name)) >> 1), y, monster ? 0xFFF2D0 : 0xF2E28A);
    int by = y + Macro.FONTHEIGHT + 1;
    if (lv > 0) {
      String l = "Lv." + lv;
      UiSkin.shadowText(l, x - 4 - Macro.font.stringWidth(l), by, 0xF2C463);
    }
    if (hpMax > 0) {
      int bh = barH - 2;
      g.setColor(0x140C08);
      g.fillRect(x, by, w, bh);
      int fill = (int) ((long) Math.max(0, Math.min(hp, hpMax)) * (w - 2) / hpMax);
      for (int i = 0; i < fill; i++) {
        // do -> cam nhat theo chieu ngang giong mau
        g.setColor(UiSkin.mix(0xC8281E, 0xF4C07A, i, w - 2));
        g.drawLine(x + 1 + i, by + 1, x + 1 + i, by + bh - 2);
      }
      String num = hp + "/" + hpMax;
      UiSkin.shadowText(num, x + ((w - Macro.font.stringWidth(num)) >> 1), by + ((bh - Macro.FONTHEIGHT) >> 1), 0xFFFFFF);
    }
  }

  private static void drawQuest(Graphics g, int fh) {
    int x = questX, y = questY, w = questW;
    questHeadH = fh + 6;
    questBottom = y + questHeadH;
    // thanh tieu de: Dang lam <So> Chua nhan  [-]  (ban dien thoai: "Nhiem vu" gon, cham de mo So)
    UiSkin.glass(x, y, w - questHeadH - 2, questHeadH, 0x1A120C, 185);
    if (actionPad) {
      UiSkin.text("Nhiệm vụ", x + 4, y + 3, 0xFFE08A);
      addBtn(x, y, w - questHeadH - 2, questHeadH, F_TASK);
    } else {
    int cx = x + (w - questHeadH - 2) / 2;
    String dl = "Đang làm", cn = "Chưa nhận";
    int hw = w - questHeadH - 2, r = (questHeadH >> 1) + 2;
    int swL = Macro.font.stringWidth(dl), swR = Macro.font.stringWidth(cn);
    // khung hep (man dien thoai): chu hai ben de len o "So" giua -> thu nho chu cho vua nua khung moi ben
    int slot = Math.max(2 * r, Macro.font.stringWidth("Sổ") + 8);
    int half = (hw - slot) / 2 - 6;
    double k = Math.min(1.0, Math.min(half / (double) swL, half / (double) swR));
    if (k < 1.0) {
      k = Math.max(0.5, k);
      int lw = (int) (swL * k) + 2, rw = (int) (swR * k) + 2;
      UiSkin.smallCenterText(dl, x + 3, y, lw, questHeadH, 0xFFE08A, k);
      UiSkin.smallCenterText(cn, x + hw - 3 - rw, y, rw, questHeadH, UiSkin.TEXT, k);
    } else {
      UiSkin.text(dl, x + 4, y + 3, 0xFFE08A);
      UiSkin.text(cn, x + hw - 4 - swR, y + 3, UiSkin.TEXT);
    }
    UiSkin.diamondTab(cx, y + (questHeadH >> 1), r, "Sổ");
    addBtn(cx - questHeadH, y, questHeadH * 2, questHeadH, F_TASK);
    }
    // nut thu gon
    int tx = x + w - questHeadH;
    UiSkin.glass(tx, y, questHeadH, questHeadH, 0x1A120C, 185);
    g.setColor(UiSkin.TEXT);
    g.fillRect(tx + 4, y + (questHeadH >> 1) - 1, questHeadH - 8, 2);
    if (!questOpen) {
      g.fillRect(tx + (questHeadH >> 1) - 1, y + 4, 2, questHeadH - 8);
    }
    if (!questOpen) return;
    Vector v = Param.getInstance().vTaskList;
    int n = v == null ? 0 : Math.min(3, v.size());
    boolean two = false;
    for (int i = 0; i < n; i++) if (cond((TaskObject) v.elementAt(i)) != null) two = true;
    int lh = two ? 2 * fh + 3 : fh + 2;
    int h = Math.max(1, n) * lh + 6;
    UiSkin.glass(x, y + questHeadH + 1, w, h, 0x000000, 130);
    questBottom = y + questHeadH + 1 + h;
    if (n == 0) {
      UiSkin.shadowText(clip(actionPad ? "Chưa có nhiệm vụ" : "Chưa nhận nhiệm vụ nào", w - 10), x + 6, y + questHeadH + 4, UiSkin.TEXT_MUTED);
      return;
    }
    for (int i = 0; i < n; i++) {
      TaskObject t = (TaskObject) v.elementAt(i);
      int ly = y + questHeadH + 4 + i * lh;
      UiSkin.check(x + 5, ly + 3, fh - 6, t.bnlOverType ? 0x7CE38B : 0xF6E6C4);
      String s = (i == 0 ? "[Chính] " : "") + (t.strName != null ? t.strName : "");
      if (t.bnlOverType) s = s + " (xong)";
      s = clip(s, w - fh - 8);
      UiSkin.shadowText(s, x + fh + 2, ly, i == 0 ? 0xFFE08A : 0xF1E4C8);
      String c = cond(t);
      if (c != null) UiSkin.shadowText(clip(c, w - fh - 8), x + fh + 2, ly + fh, 0xC9D1D6);
    }
  }

  /** Dieu kien dau tien cua nhiem vu (vd "Nhat ... 0/5"), null neu chua co. */
  private static String cond(TaskObject t) {
    if (t == null || t.strCondition == null) return null;
    for (int i = 0; i < t.strCondition.length; i++) {
      String c = t.strCondition[i];
      if (c != null && c.trim().length() > 0) return c.trim();
    }
    return null;
  }

  /** Vach kinh nghiem mong sat day man hinh (so % da hien o goc trai tren). */
  private static void drawExpBar(Graphics g, int W, int H, int fh) {
    int h = bottomH();
    int y = H - h;
    g.setColor(0x0B0806);
    g.fillRect(0, y, W, h);
    long cur = ORPMe.ME.ShowEXP, max = ORPMe.ME.ShowNextEXP;
    boolean maxed = cur < 0 || max <= 0 || cur > max;
    int fill = maxed ? W : (int) (cur * W / max);
    UiSkin.vGradient(0, y + 1, fill, h - 1, 0xF2C35A, 0xB07A22);
    String t = maxed ? "MAX" : cur + " / " + max + " (" + (cur * 1000 / max) / 10 + "." + (cur * 1000 / max) % 10 + "%)";
    // chu nho (0.6) de vua vach mong
    double k = 0.72;
    int tw = (int) (Macro.font.stringWidth(t) * k) + 2;
    if (base.HdWorld.boxBegin(g, (W - tw) >> 1, y, tw + 2, h, k)) {
      try {
        UiSkin.shadowText(t, 0, (int) ((h / k - fh) / 2), 0xFFFFFF);
      } finally {
        base.HdWorld.boxEnd(g);
        g.setClip(0, 0, W, H);
      }
    }
  }

  private static void drawChat(Graphics g, int W, int H, int fh) {
    int tabH = fh + 4;
    int inputH = fh + 6;
    int lines = 4;
    chatX = 2;
    chatInputY = H - bottomH() - inputH - 2;
    chatTabY = chatInputY - tabH - 1;
    // vung tin nhan: chi hien khi co tin (gon, nhin xuyen ban do)
    Vector src = chatSource();
    int have = 0;
    if (src != null) {
      for (int i = 0; i < src.size() && have < lines; i++) {
        if (src.elementAt(i) instanceof Vector) have++;
      }
    }
    chatH = chatOpen ? lines * fh + 6 : 0;
    chatY = chatTabY - chatH;
    if (chatH > 0) {
      UiSkin.glass(chatX, chatY, chatW, chatH, 0x3C2612, 175);
      g.setColor(0x5A4026);
      g.drawRect(chatX, chatY, chatW - 1, chatH - 1);
      int y = chatTabY - 3 - fh;
      int shown = 0;
      for (int i = 0; src != null && i < src.size() && shown < lines; i++) {
        Object o = src.elementAt(i);
        if (!(o instanceof Vector)) continue;
        String[] msg = flatten((Vector) o);
        if (msg[0] == null || msg[0].length() == 0) continue;
        String s = clip(msg[0], chatW - 8);
        UiSkin.shadowText(s, chatX + 4, y, parseColor(msg[1]));
        y -= fh;
        shown++;
      }
    }
    // tab (chu nho gon, tab dang chon nen sang)
    UiSkin.glass(chatX, chatTabY, chatW, tabH, 0x120C08, 185);
    int tx = chatX + 2;
    for (int i = 0; i <= CHAT_TABS.length; i++) chatTabX[i] = 0;
    for (int i = 0; i < CHAT_TABS.length; i++) {
      int tw = Macro.font.stringWidth(CHAT_TABS[i]) + 4;
      if (tx + tw > chatX + chatW - tabH) break;
      chatTabX[i] = tx;
      if (i == chatTab) {
        g.setColor(0x5A4030);
        g.fillRect(tx, chatTabY + 1, tw, tabH - 2);
      }
      UiSkin.text(CHAT_TABS[i], tx + 2, chatTabY + 2, i == chatTab ? 0xFFE08A : UiSkin.TEXT);
      if (i > 0) {
        g.setColor(0x4A3626);
        g.drawLine(tx, chatTabY + 3, tx, chatTabY + tabH - 4);
      }
      tx += tw;
      chatTabX[i + 1] = tx;
    }
    // nut an/hien
    toggleChatX = chatX + chatW - tabH;
    toggleChatY = chatTabY;
    g.setColor(UiSkin.TEXT);
    int mx = toggleChatX + (tabH >> 1), my = chatTabY + (tabH >> 1);
    if (chatOpen) {
      g.fillTriangle(mx - 4, my + 2, mx + 4, my + 2, mx, my - 3);
    } else {
      g.fillTriangle(mx - 4, my - 2, mx + 4, my - 2, mx, my + 3);
    }
    // o nhap + nut bieu tuong cam xuc
    UiSkin.glass(chatX, chatInputY, chatW, inputH, 0x120C08, 200);
    String ch = "Thế giới";
    UiSkin.text(ch, chatX + 4, chatInputY + 3, UiSkin.TEXT);
    int ix = chatX + 8 + Macro.font.stringWidth(ch);
    int ew = inputH - 2;
    int iw = chatW - (ix - chatX) - ew - 6;
    g.setColor(0x050302);
    g.fillRect(ix, chatInputY + 2, iw, inputH - 4);
    g.setColor(0xC8923F);
    g.drawRect(ix, chatInputY + 2, iw - 1, inputH - 5);
    int ex = ix + iw + 3 + (ew >> 1), ey = chatInputY + (inputH >> 1);
    int er = (ew >> 1) - 2;
    g.setColor(0xF1E4C8);
    g.fillArc(ex - er, ey - er, er * 2, er * 2, 0, 360);
    g.setColor(0x3A2410);
    g.fillRect(ex - er / 2 - 1, ey - er / 3 - 1, 2, 2);
    g.fillRect(ex + er / 2 - 1, ey - er / 3 - 1, 2, 2);
    g.drawArc(ex - er / 2, ey - er / 3, er, er * 2 / 3 + 1, 200, 140);
    addBtn(chatX, chatInputY, chatW, inputH, F_CHAT_INPUT);
  }

  private static Vector chatSource() {
    Param p = Param.getInstance();
    switch (chatTab) {
    case 1:
      return p.vChatMapNote;
    case 2:
      return p.vChatWordNote;
    case 3:
      return p.vChatTeamNote;
    case 4:
      return p.vChatConsortianNote;
    case 5:
      return p.vChatSingleNote;
    case 6:
      return p.vChatFightNote;
    default:
      return p.vChatNote;
    }
  }

  /** Ghep mot tin nhan (nhieu ChatContent) thanh chuoi; [1] = mau chu dau tien. */
  private static String[] flatten(Vector parts) {
    StringBuffer b = new StringBuffer();
    int color = 0xF1E4C8;
    boolean first = true;
    for (int j = 0; j < parts.size(); j++) {
      Object o = parts.elementAt(j);
      if (!(o instanceof ChatContent)) continue;
      ChatContent c = (ChatContent) o;
      if (c.type == 1 && c.character != null) {
        if (first) {
          color = c.fontColor;
          first = false;
        }
        b.append(c.character);
      }
    }
    // server ghep "【Kenh】Ten：Noi dung": them khoang trang sau dau dong kenh/ten cho de doc
    String r = b.toString();
    int k = r.indexOf('】');
    if (k >= 0 && k + 1 < r.length() && r.charAt(k + 1) != ' ') r = r.substring(0, k + 1) + " " + r.substring(k + 1);
    k = r.indexOf('：');
    if (k >= 0 && k + 1 < r.length() && r.charAt(k + 1) != ' ') r = r.substring(0, k + 1) + " " + r.substring(k + 1);
    return new String[] { r, String.valueOf(color) };
  }

  private static int parseColor(String s) {
    try {
      int c = Integer.parseInt(s);
      return c == 0 ? 0xF1E4C8 : c;
    } catch (Exception e) {
      return 0xF1E4C8;
    }
  }

  private static String clip(String s, int maxW) {
    if (s == null) return "";
    if (Macro.font.stringWidth(s) <= maxW) return s;
    int n = s.length();
    while (n > 1 && Macro.font.stringWidth(s.substring(0, n) + "..") > maxW) n--;
    return s.substring(0, n) + "..";
  }

  private static String shortMoney(long v) {
    if (v >= 1000000000L) return (v / 100000000L) / 10 + "." + (v / 100000000L) % 10 + " T";
    if (v >= 1000000L) return (v / 100000L) / 10 + "." + (v / 100000L) % 10 + " Tr";
    if (v >= 10000L) return (v / 100L) / 10 + "." + (v / 100L) % 10 + " N";
    return String.valueOf(v);
  }

  // ======================================================================== cham / phim
  /** Xu ly cham tren HUD. Tra ve true neu da xu ly (khong cho nhan vat di chuyen toi do). */
  public static boolean touch(GameUI ui) {
    if (!on()) return false;
    DCanvas c = DCanvas.getInstance();
    if (pickSlot >= 0) {
      pickerTouch(ui, c);
      return true;
    }
    // tab chat
    for (int i = 0; i < CHAT_TABS.length; i++) {
      if (chatTabX[i + 1] > chatTabX[i] && hit(c, chatTabX[i], chatTabY, chatTabX[i + 1] - chatTabX[i] - 1, Macro.FONTHEIGHT + 4)) {
        chatTab = i;
        chatOpen = true;
        return true;
      }
    }
    if (hit(c, toggleChatX, toggleChatY, Macro.FONTHEIGHT + 4, Macro.FONTHEIGHT + 4)) {
      chatOpen = !chatOpen;
      return true;
    }
    if (hit(c, questX + questW - questHeadH, questY, questHeadH, questHeadH)) {
      questOpen = !questOpen;
      return true;
    }
    for (int i = 0; i < btnCount; i++) {
      if (hit(c, btn[i][0], btn[i][1], btn[i][2], btn[i][3])) {
        int f = btn[i][4];
        if (f == F_TOGGLE_TOP) {
          topOpen = !topOpen;
        } else if (f == F_TOGGLE_BOT) {
          botOpen = !botOpen;
        } else if (f == F_ATTACK) {
          // danh thuong = phim OK: chua chon muc tieu thi chon quai gan nhat, da chon thi danh
          c.keyReleased(c.GAME_KEY_OK);
        } else if (f == F_RIDE) {
          toggleRide();
        } else if (f == F_DODGE) {
          dodge(c);
        } else if (f >= F_HOTBAR0 && f < F_HOTBAR0 + GameUI.HOTBAR_SLOTS) {
          int slot = f - F_HOTBAR0;
          if (ui.hotbarEmpty(slot)) {
            openPicker(slot);                 // o trong: cham la mo bang gan ky nang
          } else {
            ui.hotbarPress(slot);
            holdSlot = slot;                  // giu yen ~0.6 giay: mo bang doi ky nang
            holdAt = System.currentTimeMillis();
          }
        } else {
          ui.doFunction(f);
          if (actionPad) topOpen = botOpen = false;   // chon xong thi thu thanh lai
        }
        return true;
      }
    }
    // cham vao vung chat / bang nhiem vu: khong di chuyen nhan vat
    if (chatOpen && chatH > 0 && hit(c, chatX, chatY, chatW, chatH)) {
      ui.doFunction(F_CHAT_LOG);
      return true;
    }
    return false;
  }

  /** Phim tat chuc nang HUD bang chu cai. */
  public static void processKey(GameUI ui) {
    int k = pendingKey;
    if (k == 0) return;
    pendingKey = 0;
    if (k >= 'A' && k <= 'Z') k += 32;
    int hk = GameUI.HOTBAR_KEYS.toLowerCase().indexOf((char) k);
    if (hk >= 0) {
      ui.hotbarPress(hk);
      return;
    }
    switch (k) {
    case 'b':
      ui.doFunction(F_BAG);
      break;
    case 'g':
      ui.doFunction(F_GUILD);
      break;
    case 'h':
      ui.doFunction(F_FRIEND);
      break;
    case 'm':
      ui.doFunction(F_MAP);
      break;
    case 'n':
      ui.doFunction(F_TASK);
      break;
    case 'c':
      ui.doFunction(F_ROLE);
      break;
    case 'k':
      ui.doFunction(F_SKILL);
      break;
    case 'p':
      ui.doFunction(F_TEAM);
      break;
    case 'o':
      ui.doFunction(F_MENU);
      break;
    case 'y':
      ui.doFunction(F_MAIL);
      break;
    default:
      break;
    }
  }
}
