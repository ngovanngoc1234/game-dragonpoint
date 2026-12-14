package common;

import base.DCanvas;
import base.Macro;
import base.Param;
import face.GameUI;
import face.MenuUI;
import java.util.Hashtable;
import javax.microedition.lcdui.Graphics;
import javax.microedition.lcdui.Image;
import means.DebugFrame;
import means.ImageManager;
import means.QSprite;
import model.ORPMe;
import model.ORole;
import model.PackageObject;

public class RoleViewStyle {

  private boolean viewFocuse = false;
  private short viewTopX;
  private short viewTopY;
  private byte viewCurrentIndex;
  private boolean blnShowEquip;
  private boolean blnShowPet;
  private boolean blnShowBorder;
  private boolean blnDrawPopup;
  private GridTable vGTable;
  private static final short VIEW_ROW = 4;
  private static final short VIEW_COL = 5;
  private static final short[] VIEW_ROW_PERCENT = new short[] {
    22,
    22,
    22,
    34
  };
  private static final short[] VIEW_COL_PERCENT = new short[] {
    20,
    20,
    20,
    20,
    20
  };
  private static final short ROLE_VIEW_X_OFF = 2;
  public static int ROLE_DIRECTION = 2;
  private QSprite sprAbility = null;
  private String abilityName = "bagfont";
  private static final byte ANGLE_ONE = 6;
  private static final byte ANGLE_THREE = 7;
  public static int[] roleAbility;
  private static int abilityX = 0;
  private static int abilityY = 0;
  private static int abilityLayoutCol = 1;
  private Hashtable drawPackTable;
  public static final byte ROLE_VIEW_INDEX_NONE = -1;
  public static final byte ROLE_VIEW_INDEX_LEFT_ONE = 0;
  public static final byte ROLE_VIEW_INDEX_LEFT_TWO = 1;
  public static final byte ROLE_VIEW_INDEX_LEFT_THREE = 2;
  public static final byte ROLE_VIEW_INDEX_LEFT_FOUR = 3;
  public static final byte ROLE_VIEW_INDEX_RIGHT_ONE = 4;
  public static final byte ROLE_VIEW_INDEX_RIGHT_TWO = 5;
  public static final byte ROLE_VIEW_INDEX_RIGHT_THREE = 6;
  public static final byte ROLE_VIEW_INDEX_RIGHT_FOUR = 7;
  public static final byte ROLE_VIEW_INDEX_TOP_LEFT = 8;
  public static final byte ROLE_VIEW_INDEX_TOP_RIGHT = 9;
  public static final byte ROLE_VIEW_INDEX_COUNT = 10;
  public static final int item8 = 8;
  public static final int itemphapbao = 9;

  // ---- che do giao dien moi (UiSkin): o trang bi xep vong quanh nhan vat ----
  private boolean modern = false;
  private int[] modernX = new int[10];
  private int[] modernY = new int[10];
  private int modernSlot = 20;
  private int modernRoleX;
  private int modernRoleY;
  private int modernRingH = 0;

  /**
   * Xep 8 o trang bi thanh vong elip quanh nhan vat (tam cx,cy; ban kinh rx,ry; o canh s).
   * Thu tu giu nguyen chi so cu (0-3 cot trai tu tren xuong, 4-7 cot phai) nen phim len/xuong/trai/phai van dung.
   * O 8 (thu cuoi) va 9 (phap bao) dat o hai goc duoi.
   */
  public void setModernLayout(int cx, int cy, int rx, int ry, int s) {
    this.modern = true;
    this.modernSlot = s;
    // goc do (0 = phai, 90 = tren), dung bang sin/cos nguyen x1000 de khong can Math.sin (CLDC 1.0)
    // vong 10 o cach deu 36 do: mu tren dinh, giay duoi day, ao/vu khi hai ben, thu cuoi/phap bao duoi hai ben
    //            0 mu  1 ao  2 gang 3 giay 4 vk 5 day chuyen 6 nhan 7 nhan 8 thu cuoi 9 phap bao
    int[] cos = { 0, -951, -588, 0, 951, 588, 588, -588, -951, 951 };
    int[] sin = { 1000, 309, 809, -1000, 309, 809, -809, -809, -309, -309 };
    for (int i = 0; i < 10; i++) {
      this.modernX[i] = cx + cos[i] * rx / 1000 - (s >> 1);
      this.modernY[i] = cy - sin[i] * ry / 1000 - (s >> 1);
    }
    this.modernRingH = ry * 2;
    this.modernRoleX = cx;
    this.modernRoleY = cy + (ry >> 1);
  }

  public boolean isModern() {
    return this.modern;
  }

  private int slotX(int i) {
    return this.modern ? this.modernX[i] : this.vGTable.getCell(IDefines.BOX_FIXED[i][0], IDefines.BOX_FIXED[i][1]).cell_x;
  }

  private int slotY(int i) {
    return this.modern ? this.modernY[i] : this.vGTable.getCell(IDefines.BOX_FIXED[i][0], IDefines.BOX_FIXED[i][1]).cell_y;
  }

  private int slotS() {
    return this.modern ? this.modernSlot : 20;
  }

  private void drawModernSlots(Graphics g) {
    int s = this.modernSlot;
    for (int i = 0; i < 10; ++i) {
      boolean show = (this.blnShowEquip && i <= 7) || (this.blnShowPet && (i == item8 || i == itemphapbao));
      if (!show) continue;
      PackageObject po = null;
      if (i == item8) {
        if (ORPMe.ME.hPackagePet != null) po = (PackageObject) ORPMe.ME.hPackagePet.get(new Integer(i));
      } else if (this.drawPackTable != null) {
        po = (PackageObject) this.drawPackTable.get(new Integer(i));
      }
      int q = -1;
      if (po != null && po.bytQuality > 1 && po.bytQuality < Macro.INT_PROP_COLOR.length) q = Macro.INT_PROP_COLOR[po.bytQuality];
      UiSkin.equipSlot(slotX(i), slotY(i), s, q, false);
      if (po != null) {
        Image img = i == item8 ? GameUI.getInstance().getObjectImg(po.shtIcon) : (Param.getInstance().hImgObject == null ? null : (Image) Param.getInstance().hImgObject.get(new Integer(po.shtIcon)));
        if (img != null) {
          base.HdWorld.drawIcon(g, img, slotX(i), slotY(i), s, 40);
        }
      }
    }
  }

  public RoleViewStyle(short x, short y, boolean _blnShowEquip, boolean _blnShowPet, boolean _blnShowBorder_, boolean _viewFocuse) {
    this.initViewStyle(x, y, _blnShowEquip, _blnShowPet, _blnShowBorder_, _viewFocuse);
    this.setPopupDialog();
  }

  public void initViewStyle(short x, short y, boolean _blnShowEquip, boolean _blnShowPet, boolean _blnShowBorder_, boolean _viewFocuse) {
    this.blnShowEquip = _blnShowEquip;
    this.blnShowPet = _blnShowPet;
    this.blnShowBorder = _blnShowBorder_;
    this.viewTopX = x;
    this.viewTopY = y;
    this.viewFocuse = _viewFocuse;
    this.vGTable = new GridTable(x, y, (short) 115, (short) 105, (short) 4, (short) 5, VIEW_ROW_PERCENT, VIEW_COL_PERCENT);
    if (this.sprAbility == null) {
      try {
        this.sprAbility = ImageManager.loadSpriteById(1, this.abilityName, this.abilityName, this.abilityName, "ui");
      } catch (Throwable t) {
        this.sprAbility = null;   // thieu tai nguyen (vd khi xem truoc giao dien tren may tinh)
      }
    }
    roleAbility = new int[] {
      ORPMe.ME.Strength,
      ORPMe.ME.Agility,
      ORPMe.ME.Stamina,
      ORPMe.ME.Intellect,
      ORPMe.ME.Energy,
      ORPMe.ME.Luck
    };
    if (this.blnShowEquip) {
      this.viewCurrentIndex = 0;
    } else if (this.blnShowPet) {
      this.viewCurrentIndex = 8;
    } else {
      this.viewCurrentIndex = -1;
    }
  }

  public void setAbilityFixed(int _x, int _y, int _layoutCol) {
    abilityX = _x;
    abilityY = _y;
    abilityLayoutCol = _layoutCol;
  }

  public void drawViewStyle(Graphics g, ORole _ObjectRole) {
    if (!GameUI.getInstance().checkMeMenuUi(10) && !GameUI.getInstance().checkMeMenuUi(36) && !GameUI.getInstance().checkMeMenuUi(37) && !GameUI.getInstance().checkMeMenuUi(38) && !GameUI.getInstance().checkMeMenuUi( - 70) && !GameUI.getInstance().checkMeMenuUi(39) && !GameUI.getInstance().checkMeMenuUi(33) && !GameUI.getInstance().checkMeMenuUi(21) && !GameUI.getInstance().checkMeMenuUi(22)) {
      if (GameUI.getInstance().checkMeMenuUi( - 6)) {
        this.drawPackTable = Param.getInstance().hOtherPackageEquip;
      } else if (Param.getInstance().oSelectRole != null) {
        this.drawPackTable = Param.getInstance().bytSelectType == 3 ? Param.getInstance().hPackageEquip: Param.getInstance().hOtherPackageEquip;
      }
    } else {
      this.drawPackTable = Param.getInstance().hPackageEquip;
    }
    if (this.modern) {
      // nhan vat ve truoc, o trang bi ve de len tren: vu khi dai khong che o
      if (_ObjectRole != null) {
        this.drawRoleScaled(g, _ObjectRole);
      }
      this.drawModernSlots(g);
    } else {
      this.drawSmallBackRect(g, this.viewTopX, this.viewTopY);
      if (_ObjectRole != null) {
        _ObjectRole.draw(g, this.vGTable.getCell(2, 3).cell_center_x, this.vGTable.getCell(4, 2).cell_y + (this.vGTable.getCell(4, 2).cell_h >> 1));
      }
    }
    if (this.viewFocuse && this.viewCurrentIndex >= 0) {
      if (this.modern) {
        UiSkin.focus(slotX(this.viewCurrentIndex), slotY(this.viewCurrentIndex), slotS(), slotS());
      } else {
        LayoutStyle.getInstance().drawChooseFrame(DCanvas.gameG, slotX(this.viewCurrentIndex), slotY(this.viewCurrentIndex), 20, 20);
      }
      if ((Param.getInstance().oSelectRole == null ? Param.getInstance().hPackageEquip: Param.getInstance().hOtherPackageEquip) != null && (Param.getInstance().oSelectRole == null ? Param.getInstance().hPackageEquip: Param.getInstance().hOtherPackageEquip).containsKey(new Integer(this.viewCurrentIndex)) && this.blnDrawPopup) {
        Param.popupDialogInstance.setShow(true);
      } else {
        Param.popupDialogInstance.setShow(false);
      }
    }
  }

  private static final int RS_W = 140, RS_H = 130, RS_AX = 70, RS_AY = 112, RS_KEY = 0xFF00FF;
  private javax.microedition.lcdui.Image roleBuf;
  private int[] roleSrc, roleSrc2, roleDst;

  /** Ve nhan vat phong to nguyen lan (pixel-art) cho vua o vong trang bi. */
  private void drawRoleScaled(Graphics g, ORole role) {
    int k = Math.max(1, Math.min(3, (this.modernSlot * 4) / 42));
    k = Math.min(Math.min(k, 2), Math.max(1, (this.modernRingH) / 64));   // nhan vat nho gon trong vong, khong de len o
    if (k <= 1) {
      role.draw(g, this.modernRoleX, this.modernRoleY);
      return;
    }
    try {
      if (this.roleBuf == null) {
        this.roleBuf = javax.microedition.lcdui.Image.createImage(RS_W, RS_H);
        this.roleSrc = new int[RS_W * RS_H];
      }
      Graphics ig = this.roleBuf.getGraphics();
      ig.setClip(0, 0, RS_W, RS_H);
      ig.setColor(0x000000);
      ig.fillRect(0, 0, RS_W, RS_H);
      role.draw(ig, RS_AX, RS_AY);
      this.roleBuf.getRGB(this.roleSrc, 0, RS_W, 0, 0, RS_W, RS_H);
      if (this.roleSrc2 == null) {
        this.roleSrc2 = new int[RS_W * RS_H];
      }
      ig.setColor(0xFFFFFF);
      ig.fillRect(0, 0, RS_W, RS_H);
      role.draw(ig, RS_AX, RS_AY);
      this.roleBuf.getRGB(this.roleSrc2, 0, RS_W, 0, 0, RS_W, RS_H);
      int dw = RS_W * k, dh = RS_H * k;
      if (this.roleDst == null || this.roleDst.length != dw * dh) {
        this.roleDst = new int[dw * dh];
      }
      for (int y = 0; y < RS_H; ++y) {
        int so = y * RS_W;
        for (int x = 0; x < RS_W; ++x) {
          int cb = this.roleSrc[so + x], cw = this.roleSrc2[so + x];
          int dr = ((cw >> 16) & 255) - ((cb >> 16) & 255);
          int dg = ((cw >> 8) & 255) - ((cb >> 8) & 255);
          int db = (cw & 255) - (cb & 255);
          int a = 255 - (dr + dg + db) / 3;
          int o;
          if (a <= 8) {
            o = 0;
          } else {
            int r = Math.min(255, ((cb >> 16) & 255) * 255 / a);
            int gg = Math.min(255, ((cb >> 8) & 255) * 255 / a);
            int bb = Math.min(255, (cb & 255) * 255 / a);
            o = (a << 24) | (r << 16) | (gg << 8) | bb;
          }
          for (int dy = 0; dy < k; ++dy) {
            int d = (y * k + dy) * dw + x * k;
            for (int dx = 0; dx < k; ++dx) {
              this.roleDst[d + dx] = o;
            }
          }
        }
      }
      javax.microedition.lcdui.Image big = javax.microedition.lcdui.Image.createRGBImage(this.roleDst, dw, dh, true);
      g.drawImage(big, this.modernRoleX - RS_AX * k, this.modernRoleY - RS_AY * k, 20);
    } catch (Throwable t) {
      role.draw(g, this.modernRoleX, this.modernRoleY);
    }
  }

  private void drawSmallBackRect(Graphics g, int _x, int _y) {
    DrawBase.drawBox(this.vGTable.getCell(2, 2).cell_x, this.vGTable.getCell(2, 2).cell_y, this.vGTable.getCell(2, 2).cell_w + this.vGTable.getCell(2, 3).cell_w + this.vGTable.getCell(2, 4).cell_w - 2, this.vGTable.getCell(2, 2).cell_h + this.vGTable.getCell(3, 2).cell_h + this.vGTable.getCell(4, 2).cell_h, new int[] {
      3577037,
      144472,
      1066859
    },
    true);
    this.sprAbility.drawAnimationFrame(g, 6, 0, this.vGTable.getCell(4, 2).cell_x + 1, this.vGTable.getCell(4, 2).cell_y + this.vGTable.getCell(4, 2).cell_h - 1);
    this.sprAbility.drawAnimationFrame(g, 7, 0, this.vGTable.getCell(4, 4).cell_x + this.vGTable.getCell(4, 4).cell_w - 1 - 2, this.vGTable.getCell(4, 2).cell_y + this.vGTable.getCell(4, 2).cell_h - 1);
    if (this.drawPackTable != null) {
      for (byte i = 0; i < 10; ++i) {
        if (this.blnShowEquip && i <= 7) {
          boolean blnDraw = this.drawPackTable.containsKey(new Integer(i));
          if (blnDraw) {
            PackageObject po = (PackageObject) this.drawPackTable.get(new Integer(i));
            int bgColor = po.bytQuality == 1 ? 16777215 : Macro.INT_PROP_COLOR[po.bytQuality];
            DrawBase.drawBox(this.vGTable.getCell(IDefines.BOX_FIXED[i][0], IDefines.BOX_FIXED[i][1]).cell_x, this.vGTable.getCell(IDefines.BOX_FIXED[i][0], IDefines.BOX_FIXED[i][1]).cell_y, 20, 20, new int[] {
              7218,
              11700049,
              268331,
              bgColor
            },
            true);
            Image _img = (Image) Param.getInstance().hImgObject.get(new Integer(po.shtIcon));
            if (_img != null) {
              DrawBase.drawImage(_img, this.vGTable.getCell(IDefines.BOX_FIXED[i][0], IDefines.BOX_FIXED[i][1]).cell_x + 2, this.vGTable.getCell(IDefines.BOX_FIXED[i][0], IDefines.BOX_FIXED[i][1]).cell_y + 2, 20);
            }
          } else {
            DrawBase.drawBox(this.vGTable.getCell(IDefines.BOX_FIXED[i][0], IDefines.BOX_FIXED[i][1]).cell_x, this.vGTable.getCell(IDefines.BOX_FIXED[i][0], IDefines.BOX_FIXED[i][1]).cell_y, 20, 20, IDefines.ROLE_VIEW_BOX_BORDER_COLOR, true);
          }
        } else if (this.blnShowPet && i == itemphapbao) {
          boolean blnDraw = this.drawPackTable.containsKey(new Integer(i));
          if (blnDraw) {
            PackageObject po = (PackageObject) this.drawPackTable.get(new Integer(i));
            int bgColor = po.bytQuality == 1 ? 16777215 : Macro.INT_PROP_COLOR[po.bytQuality];
            DrawBase.drawBox(this.vGTable.getCell(IDefines.BOX_FIXED[i][0], IDefines.BOX_FIXED[i][1]).cell_x, this.vGTable.getCell(IDefines.BOX_FIXED[i][0], IDefines.BOX_FIXED[i][1]).cell_y, 20, 20, new int[] {
              7218,
              11700049,
              268331,
              bgColor
            },
            true);
            Image _img = (Image) Param.getInstance().hImgObject.get(new Integer(po.shtIcon));
            if (_img != null) {
              DrawBase.drawImage(_img, this.vGTable.getCell(IDefines.BOX_FIXED[i][0], IDefines.BOX_FIXED[i][1]).cell_x + 2, this.vGTable.getCell(IDefines.BOX_FIXED[i][0], IDefines.BOX_FIXED[i][1]).cell_y + 2, 20);
            }
          } else {
            DrawBase.drawBox(this.vGTable.getCell(IDefines.BOX_FIXED[i][0], IDefines.BOX_FIXED[i][1]).cell_x, this.vGTable.getCell(IDefines.BOX_FIXED[i][0], IDefines.BOX_FIXED[i][1]).cell_y, 20, 20, IDefines.ROLE_VIEW_BOX_BORDER_COLOR, true);
          }
        } else if (this.blnShowPet && i == item8) {
          DrawBase.drawBox(this.vGTable.getCell(IDefines.BOX_FIXED[i][0], IDefines.BOX_FIXED[i][1]).cell_x, this.vGTable.getCell(IDefines.BOX_FIXED[i][0], IDefines.BOX_FIXED[i][1]).cell_y, 20, 20, IDefines.ROLE_VIEW_BOX_BORDER_COLOR, true);
          if (ORPMe.ME.hPackagePet != null && ORPMe.ME.hPackagePet.containsKey(new Integer(i))) {
            PackageObject po = (PackageObject) ORPMe.ME.hPackagePet.get(new Integer(i));
            Image _img = GameUI.getInstance().getObjectImg(po.shtIcon);
            if (_img != null) {
              DrawBase.drawImage(_img, this.vGTable.getCell(IDefines.BOX_FIXED[i][0], IDefines.BOX_FIXED[i][1]).cell_x + 2, this.vGTable.getCell(IDefines.BOX_FIXED[i][0], IDefines.BOX_FIXED[i][1]).cell_y + 2, 20);
            }
          }
        }
      }
    }
  }

  public void drawAbilityRect(Graphics g) {
    int size = this.sprAbility.getAnimationCount() - 2;
    int row = size / abilityLayoutCol;
    int col = abilityLayoutCol;
    for (int i = 0; i < col; ++i) {
      for (int j = 0; j < row; ++j) {
        int boxX = abilityX - 2 + i * 96;
        int boxY = abilityY + j * 18;
        int sprX = abilityX + i * 96;
        int sprY = abilityY + j * 18 + 9;
        int numX = abilityX + 25 + i * 96;
        int numY = abilityY + j * 18 + 4;
        int index = (col - 1) * i + j;
        DrawBase.drawBox(boxX, boxY, 56, 18, new int[] {
          637680,
          1132395
        },
        true);
        this.sprAbility.drawAnimationFrame(g, index, 0, sprX, sprY);
        GameUI.getInstance().drawMoneyNum(g, roleAbility[index], numX, numY);
        if (Param.changeRoleValue[index] != 0) {
          GameUI.getInstance().drawEquipNum(g, Param.changeRoleValue[index], boxX + 56 + 6, boxY + 5);
        }
      }
    }
  }

  public void setViewFocal(boolean _viewFocuse) {
    this.viewFocuse = _viewFocuse;
    if (_viewFocuse) {
      this.setPopupDialog();
    }
  }

  public boolean getViewFocal() {
    return this.viewFocuse;
  }

  public void cleanTabStyle() {
    this.sprAbility = null;
    Param.changeRoleValue = null;
    this.vGTable = null;
    roleAbility = null;
    this.drawPackTable = null;
  }

  public void getViewCurrentIndexByPointer() {
    for (int i = 0; i < 10; ++i) {
      if (DCanvas.getInstance().IsPointerDown(slotX(i), slotY(i), slotS(), slotS())) {
        PopupDialog.dismissed = false;   // cham o trang bi: hien lai bang thong tin
        if (MenuUI.getInstance().bytMenuState != -6) {
          MenuUI.getInstance().setFocus(0);
        }
        this.viewCurrentIndex = (byte) i;
        MenuUI.getInstance().setSelectedButton(Param.getInstance().oSelectRole == null ? Param.getInstance().hPackageEquip: Param.getInstance().hOtherPackageEquip, this.viewCurrentIndex);
        this.setPopupDialog();
      }
    }
    if (this.modern) {
      return;   // giao dien moi khong co mui ten xoay nhan vat (phim 1/3 van dung duoc)
    }
    if (DCanvas.getInstance().IsPointerDown(this.vGTable.getCell(4, 2).cell_x, this.vGTable.getCell(4, 2).cell_y + this.vGTable.getCell(4, 2).cell_h - 20, 20, 20)) {
      MenuUI.getInstance().keyNum1Event();
    } else if (DCanvas.getInstance().IsPointerDown(this.vGTable.getCell(4, 4).cell_x + this.vGTable.getCell(4, 4).cell_w - 20, this.vGTable.getCell(4, 2).cell_y + this.vGTable.getCell(4, 2).cell_h - 20, 20, 20)) {
      MenuUI.getInstance().keyNum3Event();
    }
  }

  public void getViewCurrentKeyUp() {
    if (this.viewFocuse) {
      switch (this.viewCurrentIndex) {
      case 1:
      case 2:
      case 3:
      case 5:
      case 6:
      case 7:
        --this.viewCurrentIndex;
      case 0:
      case 4:
      case 8:
      case 9:
      default:
        this.setPopupDialog();
      }
    }
  }

  public void getViewCurrentKeyDown() {
    if (this.viewFocuse) {
      switch (this.viewCurrentIndex) {
      case 0:
      case 1:
      case 2:
      case 4:
      case 5:
      case 6:
        ++this.viewCurrentIndex;
      case 3:
      case 7:
      default:
        break;
      case 8:
        if (this.blnShowEquip) {
          this.viewCurrentIndex = 0;
        }
        break;
      case 9:
        if (this.blnShowEquip) {
          this.viewCurrentIndex = 4;
        }
      }
      this.setPopupDialog();
    }
  }

  public void getViewCurrentKeyLeft() {
    if (this.viewFocuse) {
      switch (this.viewCurrentIndex) {
      case 4:
        this.viewCurrentIndex = 9;
        break;
      case 5:
      case 6:
      case 7:
        this.viewCurrentIndex = (byte)(this.viewCurrentIndex - 4);
        break;
      case 8:
        if (this.blnShowEquip) {
          this.viewCurrentIndex = 0;
        }
        break;
      case 9:
        this.viewCurrentIndex = 8;
      }
      this.setPopupDialog();
    }
  }

  public void getViewCurrentKeyRight() {
    if (this.viewFocuse) {
      switch (this.viewCurrentIndex) {
      case 0:
        this.viewCurrentIndex = 8;
        break;
      case 1:
      case 2:
      case 3:
        this.viewCurrentIndex = (byte)(this.viewCurrentIndex + 4);
      case 4:
      case 5:
      case 6:
      case 7:
      default:
        break;
      case 8:
        this.viewCurrentIndex = 9;
        break;
      case 9:
        if (this.blnShowEquip) {
          this.viewCurrentIndex = 4;
        }
      }
      this.setPopupDialog();
    }
  }

  private void setPopupDialog() {
    if (this.drawPackTable != null && this.drawPackTable.containsKey(new Integer(this.viewCurrentIndex))) {
      PackageObject po = (PackageObject) this.drawPackTable.get(new Integer(this.viewCurrentIndex));
      if (po.bytQuality >= 0) {
        Param.popupDialogInstance.setTitleColor(true, Macro.INT_PROP_COLOR[po.bytQuality]);
      } else {
        Param.popupDialogInstance.setTitleColor(false, 0);
      }
      Param.popupDialogInstance.setPopupDialog(new String[] {
        po.strName
      },
      (short)(slotX(this.viewCurrentIndex) + slotS()), (short)(slotY(this.viewCurrentIndex) + slotS()));
      Param.popupDialogInstance.setRichItem(po);
      this.blnDrawPopup = true;
    } else {
      this.blnDrawPopup = false;
    }
  }

  /** an/hien o chi tiet vat pham dang chon (man Kiem tra: cham lai cung o la an) */
  public void togglePopup() {
    this.blnDrawPopup = !this.blnDrawPopup;
    if (!this.blnDrawPopup) Param.popupDialogInstance.setShow(false);
  }

  public byte getViewCurrentIndex() {
    return this.viewCurrentIndex;
  }
}