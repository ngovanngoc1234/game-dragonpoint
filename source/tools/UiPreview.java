import java.awt.*; import java.awt.image.*; import javax.imageio.ImageIO; import java.io.File; import java.lang.reflect.*; import java.util.zip.*;
import javax.microedition.lcdui.Image;
/**
 * Xem truoc giao dien client Long Tinh tren may tinh (khong can emulator, khong can server).
 * Chay code giao dien THAT (ModernHud, MenuUI, TwoDialogUI, PopupDialog...) tren thu vien MIDP gia lap bang AWT
 * (lib/midp-awt-preview.jar) va xuat anh PNG.
 *   java -cp <lop client da bien dich cho preview>;lib/midp-awt-preview.jar UiPreview <canh> <thu muc ra> <LongTinh.jar> [anh nen]
 * canh: hud | setkey | bag | tip | npc | all
 * Co chu gia lap: -Dfs=11 -Dfm=13 -Dfl=16 (px cho SIZE_SMALL / MEDIUM / LARGE).
 */
public class UiPreview {
  static sun.misc.Unsafe U; static ZipFile JAR;
  static Object alloc(Class<?> c) throws Exception { return U.allocateInstance(c); }
  static void set(Object o, String f, Object v) throws Exception { Class<?> c = o instanceof Class ? (Class<?>)o : o.getClass(); Object tgt = o instanceof Class ? null : o; while (c != null) { try { Field x = c.getDeclaredField(f); x.setAccessible(true); x.set(tgt, v); return; } catch (NoSuchFieldException e) { c = c.getSuperclass(); } } throw new RuntimeException(f); }
  static Image icon(int n) throws Exception { ZipEntry e = JAR.getEntry("prop/" + n + ".png"); if (e == null) { int[] px = new int[256]; java.util.Arrays.fill(px, 0xFF8A5A1C); return Image.createRGBImage(px, 16, 16, true); } byte[] b = JAR.getInputStream(e).readAllBytes(); return Image.createImage(b, 0, b.length); }
  public static void main(String[] a) throws Exception {
    Field uf = sun.misc.Unsafe.class.getDeclaredField("theUnsafe"); uf.setAccessible(true); U = (sun.misc.Unsafe) uf.get(null);
    if (a.length < 3) { System.out.println("UiPreview <hud|setkey|bag|tip|npc|all> <thu muc ra> <LongTinh.jar> [anh nen]"); return; }
    if (a[0].equals("all")) { for (String sc : new String[] { "hud", "setkey", "bag", "tip", "npc" }) { String[] b = a.clone(); b[0] = sc; run(b); } return; }
    run(a);
  }

  static void run(String[] a) throws Exception {
    JAR = new ZipFile(a[2]);
    base.Param.popupDialogInstance = new common.PopupDialog();
    int W = Integer.getInteger("w", 798), H = Integer.getInteger("h", 503);
    base.Macro.SCREEN_WIDTH = (short) W; base.Macro.SCREEN_HEIGHT = (short) H; base.Macro.SCREEN_GAME_HEIGHT = (short) H;
    base.Macro.applyFont(W, H);
    new base.Param();
    Object dc = alloc(base.DCanvas.class); set(base.DCanvas.class, "dcanvas", dc);
    set(dc, "bytDrawKeyIndex", new byte[] { 0, 1, 2, 3, 4, 5, 6, 7, 8 });
    model.ORPMe me = (model.ORPMe) alloc(model.ORPMe.class); model.ORPMe.ME = me;
    me.shtLevel = 100; me.strNickName = "RubiLucSi"; me.intHP = 56810; me.intMP = 12384; me.AttackMin = 4271; me.AttackMax = 4656; me.Recovery = 61190; me.MagicAttrack = 144;
    me.ShowEXP = 889; me.ShowNextEXP = 1000; me.intHPMax = 56810; me.intMPMax = 12384;
    base.Param p = base.Param.getInstance();
    p.hImgObject = new java.util.Hashtable();
    int[] ic = { 1, 5, 9, 12, 20, 33, 44, 60, 64, 70, 81, 90 };
    for (int i : ic) p.hImgObject.put(Integer.valueOf(i), icon(i));
    p.intShortcutKeys = new int[26][6]; p.imgShortcutKeys = new Image[26]; p.shtShortcutKeysId = new short[26];
    int[][] sc = { { 0, 3, 5 }, { 1, 3, 9 }, { 2, 3, 12 }, { 5, 3, 20 }, { 6, 3, 33 } };
    for (int[] r : sc) { p.intShortcutKeys[r[0]][4] = r[1]; p.intShortcutKeys[r[0]][0] = 7; p.intShortcutKeys[r[0]][5] = 20 + r[0]; p.imgShortcutKeys[r[0]] = icon(r[2]); }
    face.GameUI ui = new face.GameUI() { public int hudMiniWidth(){return 96;} public int hudMiniHeight(){return 60;} public void hudDrawMiniMap(javax.microedition.lcdui.Graphics g,int x,int y){ g.setColor(0x3E6E8C); g.fillRect(x,y,96,60);} };
    new model.Map(); model.Map.getInstance().strName = "Nguyệt Quế Thảo Nguyên · K1";
    String scene = a[0];
    BufferedImage img = new BufferedImage(W, H, BufferedImage.TYPE_INT_RGB); Graphics2D G = img.createGraphics();
    if (a.length > 3 && new File(a[3]).exists()) {
      BufferedImage bg = ImageIO.read(new File(a[3]));
      G.drawImage(bg, 0, 0, W, H, null);
    } else {
      G.setColor(new Color(0x6FA04A)); G.fillRect(0, 0, W, H);
      G.setColor(new Color(0xC9A46A)); G.fillOval(W / 3, H / 3, W / 3, H / 3);
    }
    javax.microedition.lcdui.Graphics g = new javax.microedition.lcdui.Graphics(G); g.setClip(0, 0, W, H); g.setFont(base.Macro.font);
    base.DCanvas.gameG = g;
    if (scene.equals("setkey")) {
      face.ModernHud.draw(g, ui);
      face.TwoDialogUI t = (face.TwoDialogUI) alloc(face.TwoDialogUI.class);
      set(t, "ShortcutKeysBox_count", 8); set(t, "strContent", new String[] { "Phượng Hoàng" }); set(t, "shtIcon", (short) 44); set(t, "intColor", 0x3D8BE0); set(t, "bytMove", (short) 3);
      Method m = face.TwoDialogUI.class.getDeclaredMethod("drawSetKey", javax.microedition.lcdui.Graphics.class); m.setAccessible(true); m.invoke(t, g);
      ((base.DCanvas) dc).drawSoftkey(g, (byte) 0, (byte) 0, (byte) 2, true);
    } else if (scene.equals("hud")) {
      model.ORMonster m=(model.ORMonster)alloc(model.ORMonster.class); m.strNickName="Xú Dửu"; m.intHP=300; m.intHPMax=300; m.shtLevel=10; p.intSelectId=1; p.oSelectRole=m;
      face.ModernHud.draw(g, ui);
    } else if (scene.equals("bag")) {
      set(means.ImageManager.class,"im",alloc(means.ImageManager.class));
      face.MenuUI mu=(face.MenuUI)alloc(face.MenuUI.class); set(face.MenuUI.class,"menu",mu);
      set(mu,"tabStyleInstance",new common.TabStyle()); set(mu,"strTabTitlestr",new String[]{"Trang bị","Thuốc","Nguyên liệu","Nhiệm vụ","Bảo vật"});
      set(mu,"bytMenuState",(byte)10);
      p.packageBoxMaxNum=16; p.hPackage=new java.util.Hashtable(); p.hPackageEquip=new java.util.Hashtable();
      int[] eq={64,60,1,5,9,12,20,33};
      for(int i=0;i<8;i++){ model.PackageObject po=new model.PackageObject(); po.shtIcon=(short)eq[i]; po.bytQuality=(byte)(i%2==0?5:4); p.hPackageEquip.put(Integer.valueOf(i),po);}
      for(int i=0;i<5;i++){ model.PackageObject po=new model.PackageObject(); po.shtIcon=(short)ic[i+3]; po.bytQuality=(byte)(2+i%4); po.shtPOnum=(short)(i==1?20:1); p.hPackage.put(Integer.valueOf(i),po);}
      Method lm=face.MenuUI.class.getDeclaredMethod("layoutPackModern"); lm.setAccessible(true); lm.invoke(mu);
      Method dm=face.MenuUI.class.getDeclaredMethod("drawPackModern", javax.microedition.lcdui.Graphics.class); dm.setAccessible(true); dm.invoke(mu,g);
      ((base.DCanvas) dc).drawSoftkey(g, (byte) 0, (byte) 0, (byte) 2, true);
    } else if (scene.equals("npc")) {
      common.LayoutStyle.getInstance().drawFullBackGround(0);
      common.LayoutStyle.getInstance().drawEarBox(g, "Bích Tỷ Vệ Sĩ", 0, 160, 0, W - 320, 30);
      common.LayoutStyle.getInstance().drawBeforeBackGround(0, 38, W, H - 38 - 31, new int[] { 0, 0, 0 });
      G.setColor(new Color(0x3A2A1C)); G.fillRect(30, 50, 40, 79);
      base.Macro.npcRectX = 96; base.Macro.npcRectY = 52; base.Macro.npcRectW = (short)(W - 96 - 18); base.Macro.npcRectH = (short)(base.Macro.FONTHEIGHT * 4 + 16);
      String[] talk = means.StringManager.wenZi("Phòng cụ là một trong những thứ không thể thiếu giúp bảo vệ ngươi khi du ngoạn giang hồ! Hãy chọn món đồ phù hợp với môn phái của ngươi.", base.Macro.npcRectW - 22);
      common.PopupDialog.drawPopupRect(g, talk, 0, base.Macro.npcRectX, base.Macro.npcRectY, base.Macro.npcRectW, base.Macro.npcRectH, true);
      int y0 = 52 + base.Macro.npcRectH + 24; int lw = W - 40;
      common.UiSkin.contentFrame(8, y0 - 6, lw + 8, H - y0 - 37 + 10, false);
      String[] opts = { "[Tuần Hoàn · EXP] Săn Giết Thanh Nha Ma Vương", "Mua phòng cụ", "Sửa chữa trang bị", "Rời đi" };
      for (int i = 0; i < opts.length; i++) { int yy = y0 + i * base.Macro.FONTHEIGHT; if (i == 0) common.LayoutStyle.getInstance().drawSelectBox(12, yy, lw, base.Macro.FONTHEIGHT); common.UiSkin.text(opts[i], W / 4, yy, i == 0 ? 0xFFFFFF : common.UiSkin.TEXT); }
      ((base.DCanvas) dc).drawSoftkey(g, (byte) 0, (byte) 0, (byte) 2, true);
    } else if (scene.equals("tip")) {
      common.UiSkin.dim(150);
      common.UiSkin.panel(20, 20, W - 40, H - 60);
      model.PackageObject po = new model.PackageObject();
      po.strName = "Triêu Nguyên Hạng Liên+12 (Phát sáng 12)"; po.bytQuality = 5; po.shtIcon = 60; po.byteEquipPart = 5; po.byteEquipType = 0; po.byteEquipFixed = 5;
      po.holeNum = 12; po.holeDate = new byte[] { 1,1,1,1,1,1,1,1,1,0,0,0 }; po.shtStamina = 210; po.shtStaminaMax = 210; po.shtLevel = 80; po.bytIsBind = 1; po.intPrice = 23411;
      po.bytsAttribute = new byte[] { 25, 26, 7, 8, 10, 16 }; po.shtsAttributeInfo = new short[] { 210, 350, 110, 88, 201, 42 };
      me.bytOccupation = 1;
      base.Param.popupDialogInstance = new common.PopupDialog();
      base.Param.popupDialogInstance.setRichItem(po, new String[] { "Hiệu quả+251%" });
      base.Param.popupDialogInstance.setShow(true);
      common.PopupDialog.popupPositionX = (short) 420; common.PopupDialog.popupPositionY = (short) 110;
      base.Param.popupDialogInstance.drawPopupDialog(g);
    }
    BufferedImage big = new BufferedImage(W * 3 / 2, H * 3 / 2, BufferedImage.TYPE_INT_RGB); Graphics2D B = big.createGraphics(); B.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR); B.drawImage(img, 0, 0, big.getWidth(), big.getHeight(), null);
    new File(a[1]).mkdirs(); ImageIO.write(big, "png", new File(a[1], scene + ".png")); System.out.println("Da ghi " + new File(a[1], scene + ".png"));
  }
}
