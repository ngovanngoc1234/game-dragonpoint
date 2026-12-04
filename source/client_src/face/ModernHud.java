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
  private static int questX, questY, questW, questHeadH;
  private static int toggleChatX, toggleChatY;

  private ModernHud() {}

  /** HUD moi can man hinh logic >= 560x260 (vd cua so 1920x975 -> 640x325); nho hon dung HUD cu. */
  public static boolean on() {
    return Macro.SCREEN_WIDTH >= 560 && Macro.SCREEN_HEIGHT >= 260;
  }

  /** Chieu cao vach kinh nghiem mong o day man hinh. */
  private static int bottomH() {
    return 3;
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

  // ======================================================================== ve
  // Bo cuc gon theo mau longtinh.net: cac khoi sat mep, thanh mong, nut tron nho, khong con thanh kinh nghiem day.
  public static void draw(Graphics g, GameUI ui) {
    btnCount = 0;
    int W = Macro.SCREEN_WIDTH;
    int H = Macro.SCREEN_HEIGHT;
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
    String lv = "Cấp " + ORPMe.ME.shtLevel + " · " + (expPct / 10) + "." + (expPct % 10) + "%";
    UiSkin.glass(sx, sy, sw, barH, 0x000000, 150);
    UiSkin.glass(sx, sy + barH - 2, sw * expPct / 1000, 2, 0xE0B050, 220);    // vach kinh nghiem mong
    UiSkin.shadowText(lv, sx + ((sw - Macro.font.stringWidth(lv)) >> 1), sy, 0xFFFFFF);
    UiSkin.statBar(sx, sy + barH + 1, sw, barH, ORPMe.ME.intHP, ORPMe.ME.intHPMax, 0x5BE38F, 0x1F9A55, "HP");
    UiSkin.statBar(sx, sy + 2 * barH + 2, sw - barH / 2, barH, ORPMe.ME.intMP, ORPMe.ME.intMPMax, 0x63B5F5, 0x1F6FC0, "MP");
    addBtn(sx, sy, sw, 3 * barH + 2, F_ROLE);
    // o VIP vuong nho ben phai thanh
    int vs = 2 * barH + 1;
    int vx = sx + sw + 3, vy = sy + barH + 1;
    UiSkin.glass(vx, vy, vs, vs, 0x2A2A2E, 190);
    g.setColor(0x8A8A90);
    g.drawRect(vx, vy, vs - 1, vs - 1);
    UiSkin.text("VIP", vx + ((vs - Macro.font.stringWidth("VIP")) >> 1), vy + vs - fh - 1, 0xF2C463);
    String vipLv = "0";
    UiSkin.shadowText(vipLv, vx + ((vs - Macro.font.stringWidth(vipLv)) >> 1), vy, 0xFFFFFF);
    addBtn(vx, vy, vs, vs, F_RECHARGE);
    // hieu ung (buff/debuff) ngay duoi
    Param.GAME_UI_ME_DRAWBUFFX = (short) sx;
    Param.GAME_UI_ME_DRAWBUFFY = (short) (sy + 3 * barH + 4);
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

    // ---- ban do nho co ten (toi da 2 dong) ----
    int mapW = ui.hudMiniWidth();
    int mapH = ui.hudMiniHeight();
    int topY = 2 + pillH + 4;
    int mapX = W - 4 - mapW;
    int mapBottom = topY;
    if (mapW > 0 && mapH > 0) {
      String full = Map.getInstance().strName != null ? Map.getInstance().strName : "";
      String l1 = full, l2 = null;
      if (Macro.font.stringWidth(full) > mapW + 2) {
        int cut = full.lastIndexOf(' ', full.length() - 1);
        int n = full.length();
        while (n > 1 && Macro.font.stringWidth(full.substring(0, n)) > mapW + 2) n--;
        cut = full.lastIndexOf(' ', n);
        if (cut <= 0) cut = n;
        l1 = full.substring(0, cut).trim();
        l2 = clip(full.substring(cut).trim(), mapW + 4);
      }
      int nameH = (l2 == null ? 1 : 2) * fh;
      int mapY = topY + nameH + 1;
      g.setColor(0x8A6A3E);
      g.fillRect(mapX - 2, topY - 1, mapW + 4, mapH + nameH + 4);
      g.setColor(0x1A120C);
      g.fillRect(mapX - 1, topY, mapW + 2, nameH);
      UiSkin.text(l1, mapX + ((mapW - Macro.font.stringWidth(l1)) >> 1), topY, 0xF6E6C4);
      if (l2 != null) UiSkin.text(l2, mapX + ((mapW - Macro.font.stringWidth(l2)) >> 1), topY + fh, 0xF6E6C4);
      ui.hudDrawMiniMap(g, mapX, mapY);
      addBtn(mapX - 2, topY - 1, mapW + 4, mapH + nameH + 4, F_MAP);
      mapBottom = mapY + mapH + 3;
    } else {
      mapX = W - 2;
    }

    // ---- nut tron Qua / Thu / Tin + BXH ben trai ban do ----
    int r = radiusFor("Menu", Math.max(9, fh - 3));
    int step = 2 * r + 3;
    int bx4 = mapX - 5 - r;                  // 4 nut xep 1 hang ngang, nut cuoi sat ban do
    int by1 = topY + r;
    UiSkin.roundButton(bx4 - 3 * step, by1, r, "Menu", null, false);
    addBtn(bx4 - 3 * step - r, by1 - r, 2 * r, 2 * r, F_MENU);
    UiSkin.roundButton(bx4 - 2 * step, by1, r, "Thư", null, false);
    addBtn(bx4 - 2 * step - r, by1 - r, 2 * r, 2 * r, F_MAIL);
    UiSkin.roundButton(bx4 - step, by1, r, "Tin", null, true);
    addBtn(bx4 - step - r, by1 - r, 2 * r, 2 * r, F_NEWS);
    UiSkin.roundButton(bx4, by1, r, "BXH", null, false);
    addBtn(bx4 - r, by1 - r, 2 * r, 2 * r, F_RANK);

    // ---- bang nhiem vu (sat mep phai, duoi ban do) ----
    questW = Math.max(130, Math.min(Math.max(160, fh * 11), W / 4));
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
    ui.drawModernHotbar(g, hotX, hotY, s, gap);
    for (int i = 0; i < GameUI.HOTBAR_SLOTS; i++) {
      addBtn(ui.hotbarSlotX(hotX, i, s, gap), hotY, s, s, F_HOTBAR0 + i);
    }

    // ---- khung chat (goc trai duoi) ----
    drawChat(g, W, H, fh);

    // ---- nut tron Tui/Bang/Ban (goc phai duoi), phim tat ngay duoi ----
    int baseY = H - bot - fh - rr;
    int x3 = W - 4 - rr;
    int x2 = x3 - 2 * rr - 4;
    int x1 = x2 - 2 * rr - 4;
    UiSkin.roundButton(x1, baseY, rr, "Túi", "B", false);
    addBtn(x1 - rr, baseY - rr, 2 * rr, 2 * rr + fh, F_BAG);
    UiSkin.roundButton(x2, baseY, rr, "Bang", "G", false);
    addBtn(x2 - rr, baseY - rr, 2 * rr, 2 * rr + fh, F_GUILD);
    UiSkin.roundButton(x3, baseY, rr, "Bạn", "H", true);
    addBtn(x3 - rr, baseY - rr, 2 * rr, 2 * rr + fh, F_FRIEND);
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
    // thanh tieu de: Dang lam <So> Chua nhan  [-]
    UiSkin.glass(x, y, w - questHeadH - 2, questHeadH, 0x1A120C, 185);
    int cx = x + (w - questHeadH - 2) / 2;
    UiSkin.text("Đang làm", x + 4, y + 3, 0xFFE08A);
    String cn = "Chưa nhận";
    UiSkin.text(cn, x + w - questHeadH - 6 - Macro.font.stringWidth(cn), y + 3, UiSkin.TEXT);
    UiSkin.diamondTab(cx, y + (questHeadH >> 1), (questHeadH >> 1) + 2, "Sổ");
    addBtn(cx - questHeadH, y, questHeadH * 2, questHeadH, F_TASK);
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
    int lh = fh + 2;
    int n = v == null ? 0 : Math.min(3, v.size());
    int h = Math.max(1, n) * lh + 6;
    UiSkin.glass(x, y + questHeadH + 1, w, h, 0x000000, 130);
    if (n == 0) {
      UiSkin.shadowText(clip("Chưa nhận nhiệm vụ nào", w - 10), x + 6, y + questHeadH + 4, UiSkin.TEXT_MUTED);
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
    }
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
    g.setColor(0xD8A845);
    g.fillRect(0, y + 1, fill, h - 1);
  }

  private static void drawChat(Graphics g, int W, int H, int fh) {
    int tabH = fh + 4;
    int inputH = fh + 6;
    int lines = 2;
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
    chatH = chatOpen && have > 0 ? have * fh + 6 : 0;
    chatY = chatTabY - chatH;
    if (chatH > 0) {
      UiSkin.glass(chatX, chatY, chatW, chatH, 0x1A120C, 135);
      int y = chatTabY - 3 - fh;
      int shown = 0;
      for (int i = 0; i < src.size() && shown < lines; i++) {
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
      UiSkin.text(CHAT_TABS[i], tx + 2, chatTabY + 2, i == chatTab ? 0xFFFFFF : UiSkin.TEXT_MUTED);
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
    return new String[] { b.toString(), String.valueOf(color) };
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
    // tab chat
    for (int i = 0; i < CHAT_TABS.length; i++) {
      if (chatTabX[i + 1] > chatTabX[i] && c.IsPointerDown(chatTabX[i], chatTabY, chatTabX[i + 1] - chatTabX[i] - 1, Macro.FONTHEIGHT + 4)) {
        chatTab = i;
        chatOpen = true;
        return true;
      }
    }
    if (c.IsPointerDown(toggleChatX, toggleChatY, Macro.FONTHEIGHT + 4, Macro.FONTHEIGHT + 4)) {
      chatOpen = !chatOpen;
      return true;
    }
    if (c.IsPointerDown(questX + questW - questHeadH, questY, questHeadH, questHeadH)) {
      questOpen = !questOpen;
      return true;
    }
    for (int i = 0; i < btnCount; i++) {
      if (c.IsPointerDown(btn[i][0], btn[i][1], btn[i][2], btn[i][3])) {
        int f = btn[i][4];
        if (f >= F_HOTBAR0 && f < F_HOTBAR0 + GameUI.HOTBAR_SLOTS) {
          ui.hotbarPress(f - F_HOTBAR0);
        } else {
          ui.doFunction(f);
        }
        return true;
      }
    }
    // cham vao vung chat / bang nhiem vu: khong di chuyen nhan vat
    if (chatOpen && chatH > 0 && c.IsPointerDown(chatX, chatY, chatW, chatH)) {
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
