package common;

import base.DCanvas;
import base.Macro;
import base.Param;
import face.GameUI;
import face.MenuUI;
import java.util.Hashtable;
import java.util.Vector;
import javax.microedition.lcdui.Graphics;
import means.DebugFrame;
import means.ImageManager;
import model.PackageObject;
import model.SkillObject;

public class PackageBox {

  public int packageX;
  public int packageY;
  public int packageW;
  public int packageH;
  private int boxNum;
  private int boxColumnsNum = 8;
  private int boxColumnsNumW;
  private int boxShowLineNum;
  private int boxLineNum;
  private byte upDownScrollIndex;
  private byte boxShowLineIndex;
  private byte boxColumnsIndex;
  private boolean packageFocal;
  private Hashtable GOODS;
  private Spoolr spoolr;
  private final static String STR_PO_PRICE = "Giá: ";
  private final static String STR_PO_MAX_ATK = "STVK Lớn Nhất ";
  private final static String STR_PO_MIN_ATK = "STVK Nhỏ Nhất ";
  private final static String STR_PO_HP = "HP ";
  private final static String STR_PO_DEF = "Phòng Thủ ";
  private final static String STR_REQ_LVL = "Cấp Độ Yêu Cầu: ";
  int oldIndex;
  boolean isDouble = false;
  boolean isFrist = false;
  private Vector infoContent = new Vector(1, 1);
  String[] listStr;
  public static byte upDownScroll;

  // ---- giao dien moi (UiSkin) ----
  private int cell = 22;          // canh o
  private int pitch = 24;         // canh o + khe
  private boolean modern = false;
  /** Tui toi da 64 o (may chu da nang tu 40). */
  public static final int BAG_MAX = 64;
  private boolean gridDrag;
  private int gridDragStart;
  private int lockedRows = 0;     // so hang o khoa ve them phia sau (o chua mo)

  /** Bat giao dien moi: o canh _cell, tu dat so cot vua khung, ve them hang o khoa. */
  /** Che do moi: vua cham vao mot o khoa (o chua mo) dang hien. */
  public boolean hitLocked() {
    if (!this.modern || this.lockedRows <= 0 || this.boxColumnsNum <= 0) return false;
    int p = this.pitch;
    if (!DCanvas.getInstance().IsPointerDown(this.packageX, this.packageY, this.boxColumnsNum * p, this.boxShowLineNum * p)) return false;
    int line = (DCanvas.getInstance().CurPressedY - this.packageY) / p + this.upDownScrollIndex;
    int idx = line * this.boxColumnsNum + (DCanvas.getInstance().CurPressedX - this.packageX) / p;
    return idx >= this.boxNum && idx < BAG_MAX && line < this.boxLineNum + this.lockedRows;
  }

  public void setModern(int _cell, int _columns, int _lockedRows) {
    this.modern = true;
    this.cell = _cell;
    this.pitch = _cell + 3;
    this.lockedRows = _lockedRows;
    this.boxColumnsNum = _columns;
    int n = this.boxNum;
    this.boxNum = -1;
    this.reset(n);
  }

  public int getPitch() {
    return this.pitch;
  }

  public PackageBox(int _x, int _y, int _w, int _h, int _boxNum, boolean _packageFocal) {
    this.packageX = _x;
    this.packageY = _y;
    this.packageW = _w;
    this.packageH = _h;
    this.reset(_boxNum);
    int tempW = 24 * this.boxColumnsNum - 2;
    this.packageX += this.packageW - tempW >> 1;

    this.setFocal(_packageFocal);
    this.spoolr = new Spoolr();
  }

  public void reset(int _boxNum) {
    if (this.boxNum != _boxNum) {
      this.boxNum = _boxNum;
      if (_boxNum <= 0) {
        _boxNum = 1;
      }
      if (_boxNum < this.boxColumnsNum && !this.modern) {
        this.boxColumnsNum = _boxNum;
      }
      if (this.boxColumnsNum < 1) {
        this.boxColumnsNum = 1;
      }
      this.boxColumnsNumW = this.pitch * this.boxColumnsNum - 2;
      if (this.boxColumnsNumW > this.packageW) {
        this.boxColumnsNumW -= this.packageW;
        this.boxColumnsNum -= this.boxColumnsNumW / this.pitch;
        if (this.boxColumnsNumW % this.pitch != 0) {--this.boxColumnsNum;
        }
        if (this.boxColumnsNum < 1) {
          this.boxColumnsNum = 1;
        }
        this.boxColumnsNumW = this.pitch * this.boxColumnsNum - 2;
      }
      this.boxLineNum = _boxNum / this.boxColumnsNum;
      if (_boxNum % this.boxColumnsNum != 0) {++this.boxLineNum;
      }
      this.boxShowLineNum = this.modern ? Math.max(1, (this.packageH + 3) / this.pitch) : this.packageH / 22;
    }
  }

  private void drawModern(Hashtable _goods) {
    int p = this.pitch, s = this.cell;
    boolean skillMode = MenuUI.getInstance().getState() == -81 && MenuUI.TabState == 0;
    int rowsVisible = this.boxShowLineNum;
    // keo len/xuong trong luoi de cuon (ca hang o khoa, toi da 64 o)
    int maxLine = this.lockedRows < 0 ? this.boxLineNum
        : Math.max(this.boxLineNum, Math.min(this.boxLineNum + this.lockedRows, (BAG_MAX + this.boxColumnsNum - 1) / this.boxColumnsNum));
    int maxScroll = Math.max(0, maxLine - rowsVisible);
    // keo nhu Bang Xep Hang: giu tay trong luoi, cuon theo do dai keo (moi hang = 1 o)
    int x0 = DCanvas.dragX0(), y0 = DCanvas.dragY0();
    if (DCanvas.isDown() && x0 >= this.packageX && x0 < this.packageX + this.boxColumnsNum * p
        && y0 >= this.packageY && y0 < this.packageY + rowsVisible * p) {
      if (!this.gridDrag) { this.gridDrag = true; this.gridDragStart = this.upDownScrollIndex; }
      int dy = DCanvas.dragY() - y0;
      int sc = Math.max(0, Math.min(maxScroll, this.gridDragStart - (dy > 0 ? (dy + p / 2) / p : -((-dy + p / 2) / p))));
      if (sc != this.upDownScrollIndex) {
        if (this.getFocal()) { this.setFocal(false); Param.popupDialogInstance.setShow(false); }   // setFocal(false) dua cuon ve 0
        this.upDownScrollIndex = (byte) sc;
      }
    } else {
      this.gridDrag = false;
    }
    if (this.upDownScrollIndex > maxScroll) this.upDownScrollIndex = (byte) maxScroll;
    for (int r = 0; r < rowsVisible; ++r) {
      int line = r + this.upDownScrollIndex;
      for (int c = 0; c < this.boxColumnsNum; ++c) {
        int idx = line * this.boxColumnsNum + c;
        int x = this.packageX + c * p;
        int y = this.packageY + r * p;
        if (idx >= this.boxNum) {
          // o chua mo: chi ve them toi het hang hien tai + lockedRows hang
          if (this.lockedRows >= 0 && line < this.boxLineNum + this.lockedRows && idx < BAG_MAX) {
            UiSkin.lockedSlot(x, y, s);   // mo bang vat pham Tui Mo Rong (cham o khoa)
          }
          continue;
        }
        Object o = _goods != null ? _goods.get(new Integer(idx)) : null;
        if (o == null) {
          UiSkin.bagSlot(x, y, s, -1, false);
        } else if (skillMode) {
          UiSkin.bagSlot(x, y, s, -1, false);
          SkillObject skill = (SkillObject) o;
          ImageManager.getInstance().drawPropInSlot(DCanvas.gameG, skill.shtIcon, (short) 0, x, y, s);
        } else {
          PackageObject po = (PackageObject) o;
          int q = (po.bytQuality > 1 && po.bytQuality < Macro.INT_PROP_COLOR.length) ? Macro.INT_PROP_COLOR[po.bytQuality] : -1;
          UiSkin.bagSlot(x, y, s, q, false);
          ImageManager.getInstance().drawPropInSlot(DCanvas.gameG, po.shtIcon, po.shtPOnum, x, y, s);
        }
      }
    }
    if (this.getFocal()) {
      UiSkin.focus(this.packageX + this.boxColumnsIndex * p, this.packageY + this.boxShowLineIndex * p, s, s);
      if (_goods != null && _goods.containsKey(new Integer(this.getCellBoxIndex())) && this.listStr != null) {
        Param.popupDialogInstance.setShow(true);
      } else {
        Param.popupDialogInstance.setShow(false);
      }
    }
    if (maxLine > rowsVisible) {
      this.spoolr.setOptionSpoolr(DCanvas.gameG, this.packageX + this.boxColumnsNum * p + 4, this.packageY - 4, this.packageY + rowsVisible * p + 2, rowsVisible, maxLine, this.upDownScrollIndex, false);
    }
  }

  public void draw(Hashtable _goods) {
    this.GOODS = _goods;
    if (this.modern) {
      this.drawModern(_goods);
      return;
    }
    int tempboxIndex;
    for (int i = this.upDownScrollIndex; i < this.boxShowLineNum + this.upDownScrollIndex; ++i) {
      for (int j = 0; j < this.boxColumnsNum; ++j) {
        tempboxIndex = this.getCellBoxIndex(i, j);
        if (tempboxIndex >= this.boxNum) {
          break;
        }
        int boxW = 22;
        int boxH = 22;
        int boxX = this.packageX + j * (boxW + 2);
        int boxY = this.packageY + i * (boxH + 2) - this.upDownScrollIndex * (boxH + 2);
        DrawBase.drawBox(boxX, boxY, boxW, boxH, IDefines.GLOBAL_UI_PACKAGE_BOX_BORDER, true);
        if (_goods != null) {
          if (_goods.containsKey(new Integer(tempboxIndex))) {
            int[] boxLineColumns = this.getCellLineColumnsIndex(tempboxIndex);
            int imgW = 16;
            int imgH = 16;
            int imgX = this.packageX + boxLineColumns[1] * (boxW + 2) + (boxW - imgW >> 1);
            int imgY = this.packageY + boxLineColumns[0] * (boxH + 2) + (boxH - imgH >> 1) - this.upDownScrollIndex * (boxH + 2);
            if (MenuUI.getInstance().getState() == -81 && MenuUI.TabState == 0) {
              SkillObject skill = (SkillObject) _goods.get(new Integer(tempboxIndex));
              ImageManager.getInstance().drawPropAndNum(DCanvas.gameG, skill.shtIcon, (short) 0, imgX, imgY);
            } else {
              PackageObject po = (PackageObject) _goods.get(new Integer(tempboxIndex));
              int bgColor = po.bytQuality == 1 ? 16777215 : Macro.INT_PROP_COLOR[po.bytQuality];
              DrawBase.drawBox(boxX, boxY, boxW, boxH, new int[] {
                11370322,
                bgColor,
                bgColor
              },
              true);
              ImageManager.getInstance().drawPropAndNum(DCanvas.gameG, po.shtIcon, po.shtPOnum, imgX, imgY);
            }
          } else {
            DrawBase.drawBox(boxX, boxY, boxW, boxH, IDefines.GLOBAL_UI_PACKAGE_BOX_BORDER, true);
          }
        } else {
          DrawBase.drawBox(boxX, boxY, boxW, boxH, IDefines.GLOBAL_UI_PACKAGE_BOX_BORDER, true);
        }
      }
    }
    int boxW = 22;
    int boxH = 22;
    tempboxIndex = this.packageX + this.boxColumnsIndex * (boxW + 2);
    int boxY = this.packageY + this.boxShowLineIndex * (boxH + 2);
    if (this.getFocal()) {
      LayoutStyle.getInstance().drawChooseFrame(DCanvas.gameG, tempboxIndex, boxY, boxW, boxH);
      if (_goods != null && _goods.containsKey(new Integer(this.getCellBoxIndex()))) {
        if (this.listStr != null) {
          Param.popupDialogInstance.setShow(true);
        } else {
          Param.popupDialogInstance.setShow(false);
        }
      } else {
        Param.popupDialogInstance.setShow(false);
      }
    }
    this.spoolr.setOptionSpoolr(DCanvas.gameG, this.getShowX() + this.getColumnsNum() * (boxW + 2) + (ScrollText.arrowhead_width >> 1), this.packageY - 4, this.packageY + this.boxShowLineNum * 22 + 6, this.boxShowLineNum, this.boxLineNum, this.boxShowLineIndex + this.upDownScrollIndex, false);
  }

  public void getKeyUp() {
    if (this.getFocal()) {
      if (this.boxShowLineIndex > 0) {--this.boxShowLineIndex;
      } else if (this.upDownScrollIndex != 0) {--this.upDownScrollIndex;
      }
      this.setPopupDialog();
    }
  }

  public void getKeyDown() {
    if (this.getFocal()) {
      if (this.boxShowLineIndex < this.boxShowLineNum - 1) {
        if (this.boxShowLineIndex < this.boxLineNum - 1) {++this.boxShowLineIndex;
        }
      } else if (this.getLineIndex() < this.boxLineNum - 1) {++this.upDownScrollIndex;
      }
      this.setPopupDialog();
    }
  }

  public void getKeyLeft() {
    if (this.getFocal() && this.boxColumnsIndex > 0) {--this.boxColumnsIndex;
      this.setPopupDialog();
    }
  }

  public void getKeyRight() {
    if (this.getCellBoxIndex() < this.boxNum - 1) {
      if (this.boxColumnsIndex < this.boxColumnsNum - 1) {++this.boxColumnsIndex;
      }
      this.setPopupDialog();
    }
  }

  public boolean isDoublePoint() {
    return this.isDouble;
  }

  public void getTouch() {
    DCanvas.getInstance().blsTouchEvent = true;
    if (this.getFocal()) {
      this.oldIndex = this.getCellBoxIndex();
      this.isFrist = true;
    } else {
      this.isFrist = false;
      this.isDouble = false;
    }
    byte arrowhead_width;
    byte arrowhead_height;
    if (DCanvas.getInstance().IsPointerDown(this.packageX, this.packageY, this.getShowW(), this.getShowH())) {
      PopupDialog.dismissed = false;   // cham o tui: hien lai bang thong tin
      arrowhead_width = (byte)((DCanvas.getInstance().CurPressedY - this.packageY) / this.pitch);
      arrowhead_height = (byte)((DCanvas.getInstance().CurPressedX - this.packageX) / this.pitch);
      if (arrowhead_width < this.boxShowLineNum && arrowhead_height < this.getColumnsNum() && arrowhead_width < this.boxLineNum) {
        this.setFocal(true);
        this.boxShowLineIndex = arrowhead_width;
        this.boxColumnsIndex = arrowhead_height;
        if (this.isFrist && this.oldIndex == this.getCellBoxIndex()) {
          this.isDouble = true;
        } else {
          this.isDouble = false;
        }
        this.setPopupDialog();
        return;
      }
    } else {
      this.isFrist = false;
      this.isDouble = false;
    }
    if (this.spoolr.blnSpoolr) {
      DCanvas.getInstance().blsTouchEvent = true;
      arrowhead_width = ScrollText.arrowhead_width;
      arrowhead_height = ScrollText.arrowhead_height;
      short Topx = this.spoolr.shtSpoolrX;
      short Topy = this.spoolr.shtSpoolrSY;
      int breadHeight = this.spoolr.shtSpoolrEY - this.spoolr.shtSpoolrSY;
      int areaW = arrowhead_width * 3;
      if (DCanvas.getInstance().IsPointerDragged(Topx - arrowhead_width, Topy - arrowhead_height, areaW, (breadHeight >> 1) + arrowhead_height)) {
        this.getKeyUp();
      } else if (DCanvas.getInstance().IsPointerDragged(Topx - arrowhead_width, Topy + (breadHeight >> 1) - arrowhead_height, areaW, (breadHeight >> 1) + arrowhead_height)) {
        this.getKeyDown();
      } else if (DCanvas.getInstance().IsPointerDown(Topx - arrowhead_width, Topy - arrowhead_height, areaW, (breadHeight >> 1) + arrowhead_height)) {
        this.getKeyUp();
      } else if (DCanvas.getInstance().IsPointerDown(Topx - arrowhead_width, Topy + (breadHeight >> 1) - arrowhead_height, areaW, (breadHeight >> 1) + arrowhead_height)) {
        this.getKeyDown();
      }
    }
  }

  public byte getLineIndex() {
    return (byte)(this.boxShowLineIndex + this.upDownScrollIndex);
  }

  public byte getColumnsIndex() {
    return this.boxColumnsIndex;
  }

  public byte getCellBoxIndex() {
    return (byte) this.getCellBoxIndex(this.getLineIndex(), this.boxColumnsIndex);
  }

  private int getCellBoxIndex(int line, int columns) {
    return line * this.boxColumnsNum + columns;
  }

  private int[] getCellLineColumnsIndex(int boxIndex) {
    int[] lineColumns = new int[] {
      boxIndex / this.boxColumnsNum,
      boxIndex % this.boxColumnsNum
    };
    return lineColumns;
  }

  public byte getLineNum() {
    return (byte) this.boxLineNum;
  }

  public byte getColumnsNum() {
    return (byte) this.boxColumnsNum;
  }

  public int getShowX() {
    return this.packageX;
  }

  public int getShowY() {
    return this.packageY;
  }

  public int getShowW() {
    return this.boxColumnsNumW < this.packageW ? this.packageW: this.boxColumnsNumW;
  }

  public int getShowH() {
    return this.boxShowLineNum * this.pitch - 2;
  }

  public void setFocal(boolean focal) {
    this.packageFocal = focal;
    if (!focal) {
      this.boxColumnsIndex = 0;
      this.boxShowLineIndex = 0;
      this.upDownScrollIndex = 0;
    }
    if (focal) {
      this.setPopupDialog();
    } else {
      Param.popupDialogInstance.setShow(false);
      if (Param.changeRoleValue != null) {
        Param.changeRoleValue[0] = 0;
        Param.changeRoleValue[1] = 0;
        Param.changeRoleValue[2] = 0;
        Param.changeRoleValue[3] = 0;
        Param.changeRoleValue[4] = 0;
        Param.changeRoleValue[5] = 0;
      }
    }
  }

  public void setBoxIndex(byte index, boolean focal) {
    this.packageFocal = focal;
    this.boxColumnsIndex = (byte)(index % this.boxColumnsNum);
    this.boxShowLineIndex = (byte)(index / this.boxColumnsNum);
    if (focal) {
      this.setPopupDialog();
    }
  }

  public boolean getFocal() {
    return this.packageFocal;
  }

  public boolean getCellBoxIsBedata(Hashtable _goods) {
    boolean is = false;
    int boxId = this.getCellBoxIndex(this.getLineIndex(), this.getColumnsIndex());
    if (_goods != null && _goods.containsKey(new Integer(boxId))) {
      is = true;
    } else {
      is = false;
    }
    return is;
  }

  public void setPopupDialog() {
    this.setPopupDialog(this.GOODS);
  }

  public void setPopupDialog(Hashtable GOODS) {
    Param.popupDialogInstance.setShow(false);
    byte maxAttkChange;
    int hpChange;
    int defenesChange;
    int PROP_STRENGTH;
    int PROP_AGILITY;
    int PROP_STAMINA;
    int PROP_INTE;
    int PROP_SPIRIT;
    int PROP_LUCKY;
    if (MenuUI.getInstance().getState() == -81 && MenuUI.TabState == 0) {
      if (GOODS != null && GOODS.containsKey(new Integer(this.getCellBoxIndex()))) {
        SkillObject skill = (SkillObject) GOODS.get(new Integer(this.getCellBoxIndex()));
        this.infoContent.removeAllElements();
        this.infoContent.addElement(skill.strName);
        int boxW = 22;
        maxAttkChange = 22;
        hpChange = this.packageX + this.boxColumnsIndex * (boxW + 2);
        defenesChange = this.packageY + this.boxShowLineIndex * (maxAttkChange + 2);
        if (this.infoContent != null && this.infoContent.size() != 0) {
          this.listStr = new String[this.infoContent.size()];
          for (PROP_STRENGTH = 0; PROP_STRENGTH < this.listStr.length; ++PROP_STRENGTH) {
            this.listStr[PROP_STRENGTH] = this.infoContent.elementAt(PROP_STRENGTH).toString();
          }
          Param.popupDialogInstance.setPopupDialog(this.listStr, (short)(hpChange + boxW), (short)(defenesChange + maxAttkChange));
          Param.popupDialogInstance.setShow(true);
        }
      }
    } else if (GOODS != null && GOODS.containsKey(new Integer(this.getCellBoxIndex()))) {
      PackageObject po = (PackageObject) GOODS.get(new Integer(this.getCellBoxIndex()));
      int minAttkChange = 0;
      maxAttkChange = 0;
      hpChange = 0;
      defenesChange = 0;
      if (Param.getInstance().hPackageEquip != null && (MenuUI.getInstance().getState() == 39 || MenuUI.getInstance().getState() == 38 || MenuUI.getInstance().getState() == 37 || MenuUI.getInstance().getState() == 36 || MenuUI.getInstance().getState() == 10 || MenuUI.getInstance().getState() == -127 || MenuUI.getInstance().getState() == -81)) {
        PackageObject poEquip = (PackageObject) Param.getInstance().hPackageEquip.get(new Integer(po.byteEquipFixed));
        if (Param.getInstance().hPackageEquip.containsKey(new Integer(po.byteEquipFixed))) {
          int var10000 = GameUI.getInstance().getAttributeValue((byte) 25, po.bytsAttribute, po.shtsAttributeInfo) - GameUI.getInstance().getAttributeValue((byte) 25, poEquip.bytsAttribute, poEquip.shtsAttributeInfo);
          minAttkChange = GameUI.getInstance().getAttributeValue((byte) 26, po.bytsAttribute, po.shtsAttributeInfo) - GameUI.getInstance().getAttributeValue((byte) 26, poEquip.bytsAttribute, poEquip.shtsAttributeInfo);
          hpChange = GameUI.getInstance().getAttributeValue((byte) 13, po.bytsAttribute, po.shtsAttributeInfo) - GameUI.getInstance().getAttributeValue((byte) 13, poEquip.bytsAttribute, poEquip.shtsAttributeInfo);
          defenesChange = GameUI.getInstance().getAttributeValue((byte) 19, po.bytsAttribute, po.shtsAttributeInfo) - GameUI.getInstance().getAttributeValue((byte) 19, poEquip.bytsAttribute, poEquip.shtsAttributeInfo);
          PROP_STRENGTH = GameUI.getInstance().getAttributeValue((byte) 9, po.bytsAttribute, po.shtsAttributeInfo) - GameUI.getInstance().getAttributeValue((byte) 9, poEquip.bytsAttribute, poEquip.shtsAttributeInfo);
          PROP_AGILITY = GameUI.getInstance().getAttributeValue((byte) 11, po.bytsAttribute, po.shtsAttributeInfo) - GameUI.getInstance().getAttributeValue((byte) 11, poEquip.bytsAttribute, poEquip.shtsAttributeInfo);
          PROP_STAMINA = GameUI.getInstance().getAttributeValue((byte) 7, po.bytsAttribute, po.shtsAttributeInfo) - GameUI.getInstance().getAttributeValue((byte) 7, poEquip.bytsAttribute, poEquip.shtsAttributeInfo);
          PROP_INTE = GameUI.getInstance().getAttributeValue((byte) 8, po.bytsAttribute, po.shtsAttributeInfo) - GameUI.getInstance().getAttributeValue((byte) 8, poEquip.bytsAttribute, poEquip.shtsAttributeInfo);
          PROP_SPIRIT = GameUI.getInstance().getAttributeValue((byte) 10, po.bytsAttribute, po.shtsAttributeInfo) - GameUI.getInstance().getAttributeValue((byte) 10, poEquip.bytsAttribute, poEquip.shtsAttributeInfo);
          PROP_LUCKY = GameUI.getInstance().getAttributeValue((byte) 12, po.bytsAttribute, po.shtsAttributeInfo) - GameUI.getInstance().getAttributeValue((byte) 12, poEquip.bytsAttribute, poEquip.shtsAttributeInfo);
        } else {
          minAttkChange = GameUI.getInstance().getAttributeValue((byte) 25, po.bytsAttribute, po.shtsAttributeInfo);
          minAttkChange = GameUI.getInstance().getAttributeValue((byte) 26, po.bytsAttribute, po.shtsAttributeInfo);
          hpChange = GameUI.getInstance().getAttributeValue((byte) 13, po.bytsAttribute, po.shtsAttributeInfo);
          defenesChange = GameUI.getInstance().getAttributeValue((byte) 19, po.bytsAttribute, po.shtsAttributeInfo);
          PROP_STRENGTH = GameUI.getInstance().getAttributeValue((byte) 9, po.bytsAttribute, po.shtsAttributeInfo);
          PROP_AGILITY = GameUI.getInstance().getAttributeValue((byte) 11, po.bytsAttribute, po.shtsAttributeInfo);
          PROP_STAMINA = GameUI.getInstance().getAttributeValue((byte) 7, po.bytsAttribute, po.shtsAttributeInfo);
          PROP_INTE = GameUI.getInstance().getAttributeValue((byte) 8, po.bytsAttribute, po.shtsAttributeInfo);
          PROP_SPIRIT = GameUI.getInstance().getAttributeValue((byte) 10, po.bytsAttribute, po.shtsAttributeInfo);
          PROP_LUCKY = GameUI.getInstance().getAttributeValue((byte) 12, po.bytsAttribute, po.shtsAttributeInfo);
        }
        Param.changeRoleValue[0] = PROP_STRENGTH;
        Param.changeRoleValue[1] = PROP_AGILITY;
        Param.changeRoleValue[2] = PROP_STAMINA;
        Param.changeRoleValue[3] = PROP_INTE;
        Param.changeRoleValue[4] = PROP_SPIRIT;
        Param.changeRoleValue[5] = PROP_LUCKY;
      }
      this.infoContent.removeAllElements();
      this.infoContent.addElement(po.strName);
      if (po.bytQuality >= 0) {
        Param.popupDialogInstance.setTitleColor(true, Macro.INT_PROP_COLOR[po.bytQuality]);
      } else {
        Param.popupDialogInstance.setTitleColor(false, 0);
      }
      if (po.intPaiMaiPrice > 0) {
        this.infoContent.addElement(STR_PO_PRICE + po.intPaiMaiPrice + ".");
      }
      else if (po.intPrice > 0) {
        this.infoContent.addElement(STR_PO_PRICE + po.intPrice + ".");
      }
      if (minAttkChange != 0) {
        this.infoContent.addElement(STR_PO_MIN_ATK + (minAttkChange > 0 ? "+" + minAttkChange: "" + minAttkChange));
      }
      if (maxAttkChange != 0) {
        this.infoContent.addElement(STR_PO_MAX_ATK + (maxAttkChange > 0 ? "+" + maxAttkChange: "" + maxAttkChange));
      }
      if (hpChange != 0) {
        this.infoContent.addElement(STR_PO_HP + (hpChange > 0 ? "+" + hpChange: "" + hpChange));
      }
      if (defenesChange != 0) {
        this.infoContent.addElement(STR_PO_DEF + (defenesChange > 0 ? "+" + defenesChange: "" + defenesChange));
      }
      this.infoContent.addElement(STR_REQ_LVL + po.shtLevel + ".");
      int boxW = this.cell;
      int boxH = this.cell;
      int boxX = this.packageX + this.boxColumnsIndex * this.pitch;
      int boxY = this.packageY + this.boxShowLineIndex * this.pitch;
      if (this.infoContent != null && this.infoContent.size() != 0) {
        this.listStr = new String[this.infoContent.size()];
        for (int i = 0; i < this.listStr.length; ++i) {
          this.listStr[i] = this.infoContent.elementAt(i).toString();
        }
        Param.popupDialogInstance.setPopupDialog(this.listStr, (short)(boxX + boxW), (short)(boxY + boxH));
        // bang chi tiet kieu moi: cac dong so sanh chi so (bo ten, gia, cap yeu cau - da co san trong bang)
        java.util.Vector ex = new java.util.Vector();
        for (int i = 1; i < this.listStr.length; ++i) {
          String l = this.listStr[i];
          if (l != null && !l.startsWith(STR_PO_PRICE) && !l.startsWith(STR_REQ_LVL)) ex.addElement(l);
        }
        String[] exArr = new String[ex.size()];
        ex.copyInto(exArr);
        Param.popupDialogInstance.setRichItem(po, exArr);
        Param.popupDialogInstance.setShow(true);
      }
    } else {
      Param.changeRoleValue[0] = 0;
      Param.changeRoleValue[1] = 0;
      Param.changeRoleValue[2] = 0;
      Param.changeRoleValue[3] = 0;
      Param.changeRoleValue[4] = 0;
      Param.changeRoleValue[5] = 0;
      Param.popupDialogInstance.setShow(false);
    }
  }

  public void drawInlay(Graphics g) {
    this.GOODS = Param.getInstance().HSInlay;
    int boxW = 22;
    int boxH = 22;
    int row = 2;
    int list = 6;
    int i;
    if (this.GOODS.containsKey(new Integer(Param.getInstance().InlayIndex))) {
      PackageObject po = (PackageObject) this.GOODS.get(new Integer(Param.getInstance().InlayIndex));
      byte[] data;
      if (po.holeDate != null) {
        data = po.holeDate;
      } else {
        data = new byte[12];
      }
      for (i = 0; i < row; ++i) {
        for (int j = 0; j < list; ++j) {
          int boxX = this.packageX + j * (boxW + 2);
          int boxY = this.packageY + i * (boxH + 2) - upDownScroll * Macro.FONTHEIGHT;
          if (data[list * i + j] == 2 || data[list * i + j] == 3 || data[list * i + j] == 4) {
            MenuUI.getInstance().inlay[0].drawAnimationFrame(g, 1, 0, boxX, boxY);
          }
          if (data[list * i + j] == 4) {
            MenuUI.getInstance().inlay[1].drawAnimation(g, boxX, boxY);
          } else {
            MenuUI.getInstance().inlay[0].drawAnimationFrame(g, data[list * i + j], 0, boxX, boxY);
          }
        }
      }
    }
    int fboxX = this.packageX + this.boxColumnsIndex * (boxW + 2) - (boxW >> 1);
    int fboxY = this.packageY + this.boxShowLineIndex * (boxH + 2) - (boxH >> 1);
    i = MenuUI.getInstance().RoundHole;
    byte var10000 = MenuUI.StrengthenState;
    MenuUI.getInstance().getClass();
    if (var10000 == 1 && Param.getInstance().RightDate) {
      MenuUI.getInstance().inlay[2].drawAnimation(g, fboxX + (i >> 1), fboxY + (i >> 1));
    }
    if (this.getFocal()) {
      LayoutStyle.getInstance().drawChooseFrame(g, fboxX, fboxY, boxW, boxH);
      if (this.listStr != null) {
        Param.popupDialogInstance.setShow(true);
      } else {
        Param.popupDialogInstance.setShow(false);
      }
    }
  }

  public void setPopupShow() {
    Param.popupDialogInstance.setShow(false);
    this.GOODS = Param.getInstance().HSInlay;
    if (this.GOODS.containsKey(new Integer(Param.getInstance().InlayIndex))) {
      PackageObject po = (PackageObject) this.GOODS.get(new Integer(Param.getInstance().InlayIndex));
      byte[] data = po.holeDate;
      this.infoContent.removeAllElements();
      if (data[this.getCellBoxIndex()] == 0) {
        this.infoContent.addElement(IDefines.HOLE_STATE[0]);
      } else if (data[this.getCellBoxIndex()] == 1) {
        this.infoContent.addElement(IDefines.HOLE_STATE[1]);
      } else if (data[this.getCellBoxIndex()] == 2) {
        this.infoContent.addElement(IDefines.HOLE_STATE[2]);
      } else if (data[this.getCellBoxIndex()] == 3) {
        this.infoContent.addElement(IDefines.HOLE_STATE[3]);
      } else if (data[this.getCellBoxIndex()] == 4) {
        this.infoContent.addElement(IDefines.HOLE_STATE[4]);
      }
      int boxW = 22;
      int boxH = 22;
      int boxX = this.packageX + this.boxColumnsIndex * (boxW + 2) - (boxW >> 1);
      int boxY = this.packageY + this.boxShowLineIndex * (boxH + 2) - (boxH >> 1);
      if (this.infoContent != null && this.infoContent.size() != 0) {
        this.listStr = new String[this.infoContent.size()];
        for (int j = 0; j < this.listStr.length; ++j) {
          this.listStr[j] = this.infoContent.elementAt(j).toString();
        }
        Param.popupDialogInstance.setPopupDialog(this.listStr, (short)(boxX + boxW), (short)(boxY + boxH));
        Param.popupDialogInstance.setShow(true);
      }
    }
  }

  public void getTouchHole() {
    DCanvas.getInstance().blsTouchEvent = true;
    int holeR = MenuUI.getInstance().RoundHole;
    if (DCanvas.getInstance().IsPointerDown(this.packageX - (holeR >> 1), this.packageY - (holeR >> 1), this.packageW - 8, this.packageH - 3)) {
      PopupDialog.dismissed = false;
      int var10001 = this.packageY - (holeR >> 1);
      byte li = (byte)((DCanvas.getInstance().CurPressedY - var10001) / 26);
      var10001 = this.packageX - (holeR >> 1);
      byte ci = (byte)((DCanvas.getInstance().CurPressedX - var10001) / 25);
      if (li < this.boxShowLineNum && ci < this.getColumnsNum() && li < this.boxLineNum) {
        this.setFocal(true);
        this.boxShowLineIndex = li;
        this.boxColumnsIndex = ci;
        return;
      }
    }
    if (this.getFocal()) {
      DCanvas.getInstance().blsTouchEvent = true;
      if (DCanvas.getInstance().IsPointerDown(this.getShowX() + this.getColumnsNum() * 24 + 2, this.packageY - 2, 7, 11)) {
        this.getKeyUp();
      } else if (DCanvas.getInstance().IsPointerDown(this.getShowX() + this.getColumnsNum() * 24 + 2, this.packageY - 2 + this.packageH - 11, 7, 11)) {
        this.getKeyDown();
      }
    }
  }
}