import java.awt.*; import java.awt.image.*; import javax.imageio.ImageIO; import java.io.File; import java.lang.reflect.*; import java.util.zip.*;
import javax.microedition.lcdui.Image;
/**
 * Xem truoc giao dien client Long Tinh tren may tinh (khong can emulator, khong can server).
 * Chay code giao dien THAT (ModernHud, MenuUI, TwoDialogUI, PopupDialog...) tren thu vien MIDP gia lap bang AWT
 * (lib/midp-awt-preview.jar) va xuat anh PNG.
 *   java -cp <lop client da bien dich cho preview>;lib/midp-awt-preview.jar UiPreview <canh> <thu muc ra> <LongTinh.jar> [anh nen]
 * canh: hud | setkey | bag | tip | npc | shop | task | full | login | all
 * Co chu gia lap: -Dfs=11 -Dfm=13 -Dfl=16 (px cho SIZE_SMALL / MEDIUM / LARGE).
 */
public class UiPreview {
  static sun.misc.Unsafe U; static ZipFile JAR;
  static Object alloc(Class<?> c) throws Exception { return U.allocateInstance(c); }
  static void set(Object o, String f, Object v) throws Exception { Class<?> c = o instanceof Class ? (Class<?>)o : o.getClass(); Object tgt = o instanceof Class ? null : o; while (c != null) { try { Field x = c.getDeclaredField(f); x.setAccessible(true); x.set(tgt, v); return; } catch (NoSuchFieldException e) { c = c.getSuperclass(); } } throw new RuntimeException(f); }
  static Image icon(int n) throws Exception { ZipEntry e = JAR.getEntry("prop/" + n + ".png"); if (e == null) { int[] px = new int[256]; java.util.Arrays.fill(px, 0xFF8A5A1C); return Image.createRGBImage(px, 16, 16, true); } byte[] b = JAR.getInputStream(e).readAllBytes(); return Image.createImage(b, 0, b.length); }
  public static void main(String[] a) throws Exception {
    Field uf = sun.misc.Unsafe.class.getDeclaredField("theUnsafe"); uf.setAccessible(true); U = (sun.misc.Unsafe) uf.get(null);
    if (a.length < 3) { System.out.println("UiPreview <hud|setkey|bag|tip|npc|shop|task|full|login|all> <thu muc ra> <LongTinh.jar> [anh nen]"); return; }
    if (a[0].equals("all")) { for (String sc : new String[] { "hud", "setkey", "bag", "tip", "npc", "shop", "task", "full", "login" }) { String[] b = a.clone(); b[0] = sc; run(b); } return; }
    run(a);
  }

  static void run(String[] a) throws Exception {
    JAR = new ZipFile(a[2]);
    base.Param.popupDialogInstance = new common.PopupDialog();
    int W = Integer.getInteger("w", 798), H = Integer.getInteger("h", 503);
    base.Macro.SCREEN_WIDTH = (short) W; base.Macro.SCREEN_HEIGHT = (short) H; base.Macro.SCREEN_GAME_HEIGHT = (short) H;
    base.Macro.applyFont(W, H);
    base.Macro.bytMaxFullRow = (byte) Math.max(1, Math.min(127, (H - 38 - 31 - 12) / Math.max(1, base.Macro.FONTHEIGHT)));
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
    set(means.ImageManager.class,"im",alloc(means.ImageManager.class));
    try { common.ScrollText.arrowhead = means.ImageManager.loadSpriteById(0, means.ImageManager.EncodespriteId("up", "up"), "up", "up", "ui"); } catch (Throwable t) { System.out.println("arrowhead: " + t); }
    try { p.moneyQs = means.ImageManager.loadSpriteById(1, "money", "money", "money", "ui"); } catch (Throwable t) { System.out.println("money: " + t); }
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
    } else if (scene.equals("shop")) {
      set(means.ImageManager.class,"im",alloc(means.ImageManager.class));
      face.MenuUI mu=(face.MenuUI)alloc(face.MenuUI.class); set(face.MenuUI.class,"menu",mu);
      set(mu,"tabStyleInstance",new common.TabStyle()); set(mu,"MENU_HEIGHT",(short)(H-18)); set(mu,"bytButtonType",new byte[3]);
      p.packageBoxMaxNum=16; p.hPackage=new java.util.Hashtable(); p.hPackageEquip=new java.util.Hashtable();
      p.npcShopBarTabArray=new String[]{"Vũ khí","Phòng cụ","Trang sức"};
      java.util.Hashtable bar=new java.util.Hashtable();
      for(int i=0;i<10;i++){ model.PackageObject po=new model.PackageObject(); po.shtIcon=(short)ic[i%ic.length]; po.bytQuality=(byte)(2+i%4); po.strName="Hàng "+i; po.intPrice=1000+i*250; bar.put(Integer.valueOf(i),po);}
      p.hNpcBarPackTable=new java.util.Hashtable(); p.hNpcBarPackTable.put(Integer.valueOf(0),bar);
      p.npcShopOursTabArray=new String[]{"Túi đồ"}; p.npcShopOursNumPack=new byte[]{24};
      java.util.Hashtable ours=new java.util.Hashtable();
      for(int i=0;i<5;i++){ model.PackageObject po=new model.PackageObject(); po.shtIcon=(short)ic[(i+4)%ic.length]; po.bytQuality=(byte)(2+i%4); po.shtPOnum=(short)(i==1?20:1); ours.put(Integer.valueOf(i),po);}
      p.hNpcOursPackTable=new java.util.Hashtable(); p.hNpcOursPackTable.put("Túi đồ",ours);
      Method si=face.MenuUI.class.getDeclaredMethod("setStateInner",byte.class,String.class); si.setAccessible(true); si.invoke(mu,(byte)-39,"Bích Tỷ Vệ Sĩ");
      mu.drawNpcShop(g);
      ((base.DCanvas) dc).drawSoftkey(g, (byte) 1, (byte) 0, (byte) 2, true);
    } else if (scene.equals("task")) {
      face.MenuUI mu=(face.MenuUI)alloc(face.MenuUI.class); set(face.MenuUI.class,"menu",mu);
      set(mu,"MENU_HEIGHT",(short)(H-18)); set(mu,"bytButtonType",new byte[3]); set(mu,"strSelect","Có thể chọn: "); set(mu,"bytWordMaxH",base.Macro.bytMaxFullRow);
      model.TaskObject to=new model.TaskObject(); to.strName="Săn Giết Thanh Nha Ma Vương"; to.shtLevel=95; to.intEXP=12000; to.intMoney=500;
      to.strInfo="Thanh Nha Ma Vương đang quấy phá Nguyệt Quế Thảo Nguyên. Hãy đến phía đông bản đồ, tiêu diệt Thanh Nha rồi quay lại gặp ta để nhận thưởng.";
      to.strCondition=new String[]{"Tiêu diệt Thanh Nha 12/30","Nhặt Lông Quạ Đen 5/5"}; to.bytConditionType=new byte[]{0,1}; to.bytIsCarry=new byte[]{0,0};
      to.vSelectObject=new java.util.Hashtable(); to.vNSelectObject=new java.util.Hashtable();
      for(int i=0;i<3;i++){ model.PackageObject po=new model.PackageObject(); po.shtIcon=(short)ic[i]; po.bytQuality=(byte)(3+i%3); po.shtPOnum=(short)1; to.vSelectObject.put(Integer.valueOf(i),po);}
      for(int i=0;i<2;i++){ model.PackageObject po=new model.PackageObject(); po.shtIcon=(short)ic[i+5]; po.bytQuality=(byte)(2+i); po.shtPOnum=(short)1; to.vNSelectObject.put(Integer.valueOf(i),po);}
      p.vCommonList=new java.util.Vector(); p.vCommonList.addElement(to);
      mu.setTaskInfo((short)0); set(mu,"strOneTitlestr",to.strName);
      Method dm=face.MenuUI.class.getDeclaredMethod("drawTaskMessage", javax.microedition.lcdui.Graphics.class); dm.setAccessible(true); dm.invoke(mu,g);
      g.setClip(0,0,W,H);
      ((base.DCanvas) dc).drawSoftkey(g, (byte) 1, (byte) 20, (byte) 2, true);
    } else if (scene.equals("full")) {
      face.FullInfo fi=new face.FullInfo("Triêu Nguyên Hạng Liên+12", 0xC86BFF, (byte)8);
      fi.setFullRectMenu("Cấp yêu cầu: 80 · Bộ phận: Hạng liên · Đã khóa. Công +210, Thủ +350, Sinh lực +110, Pháp lực +88. Khảm 9/12 lỗ. Độ bền 210/210. Giá bán 23411 bạc. Vật phẩm được rèn từ tinh hoa Nguyệt Quế, đeo vào tăng 251% hiệu quả hồi phục.");
      fi.paint(g);
    } else if (scene.equals("login")) {
      Class<?> lc=Class.forName("face.LoginSkin"); Constructor<?> k=lc.getDeclaredConstructor(); k.setAccessible(true); Object ls=k.newInstance();
      Method d=lc.getDeclaredMethod("draw",int.class,int.class,String.class,String.class,boolean.class,String[].class); d.setAccessible(true);
      d.invoke(ls,4,3,"rubi","123456",true,null);
      Method sk=lc.getDeclaredMethod("drawKeyRow",byte[].class,int.class,int.class); sk.setAccessible(true);
      Field cy=lc.getDeclaredField("cardY"), ch=lc.getDeclaredField("cardH"); cy.setAccessible(true); ch.setAccessible(true);
      sk.invoke(ls,new byte[]{0,-1,1},W/2,cy.getInt(ls)+ch.getInt(ls)-12-(Math.max(24,base.Macro.FONTHEIGHT+8)));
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
