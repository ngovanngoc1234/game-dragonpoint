package common;

import base.DCanvas;
import base.Macro;
import base.Param;
import javax.microedition.lcdui.Graphics;
import means.DebugFrame;
import means.ImageManager;
import means.QSprite;

public class TabStyle {

  public GridTable tabLayoutGlobl;
  public int characterX;
  public int characterY;
  public int characterCenterX;
  public int characterCenterY;
  public int characterWidth;
  public int characterHeight;
  public int GettabBottomY;
  public QSprite[] sprPaging = null;
  private short tabTopX;
  private short tabTopY;
  private short tabTopWidth;
  private short tabTopHeight;
  private String[] strtabname;
  private byte tabCurrentIndex;
  private boolean tabCurrentIndexChanged = false;
  private short tabrow;
  private short tablist;
  private int tabBorderColour = 5317379;
  private int tabBackgroundColour = 16626757;
  private int tabchoosefontColour = 16777215;
  private int tabchoosefontdefoutColour = 9263661;
  private int[] fontwidtharray;
  private int[] cellwidtharray;
  private int getStringArrayLength;
  private int fontoff = 8;
  private int tabspace = 6;
  private int spaceWidth = 5;
  private int TriangleWidth = 9;
  private int TriangleTopHeight = 7;
  private int ChooseFrameChange = 3;
  private String tabname = "tab";
  private short default_row_count;
  private int tabindex;
  private int replaceindex;
  private boolean ShowTriangle;
  private int index;
  private short[] screenPercentList;
  public boolean TabFocuse = false;
  public short[] tabBindingFrameRect = new short[4];
  public short[] tabRect = new short[4];

  public void initTabStyle(short x, short y, short width, short height, String[] tabString, byte currentindex) {
    this.initTabStyle(x, y, width, height, tabString, currentindex, 0, 0);
  }

  public void initTabStyle(short x, short y, short width, short height, String[] tabString, byte currentindex, int frameW, int frameH) {
    this.TabFocuse = false;
    this.getStringArrayLength = tabString.length;
    this.tabTopX = x;
    this.tabTopY = y;
    this.tabTopWidth = width;
    this.tabTopHeight = height;
    this.strtabname = tabString;
    if (UiSkin.enabled()) {
      // kieu moi: tab sat nhau hon de hien du tab khi chu to
      this.fontoff = 6;
      this.tabspace = 2;
    }
    this.fontwidtharray = new int[this.getStringArrayLength];
    int tempMaxWidth;
    for (tempMaxWidth = 0; tempMaxWidth < this.getStringArrayLength; ++tempMaxWidth) {
      this.fontwidtharray[tempMaxWidth] = Macro.font.stringWidth(this.strtabname[tempMaxWidth]);
    }
    tempMaxWidth = Common.Max(this.fontwidtharray) + this.fontoff + this.tabspace;
    // moi lan init tinh lai le tu dau (truoc cong don phan du moi lan mo menu -> tab troi dan sang phai)
    this.TriangleWidth = 9;
    if (UiSkin.enabled()) {
      // du cho thi tab rong them: chu khong cham mep, goc trang tri cua tab dang chon khong de len tab ben
      int roomy = Common.Max(this.fontwidtharray) + 24 + this.spaceWidth;
      if ((this.tabTopWidth - (this.TriangleWidth << 1)) / roomy >= this.getStringArrayLength) {
        tempMaxWidth = roomy;
      }
    }
    this.default_row_count = (short)((this.tabTopWidth - (this.TriangleWidth << 1)) / tempMaxWidth);
    int tempRealWidth = (short)((this.tabTopWidth - (this.TriangleWidth << 1)) / this.default_row_count);
    int tempLeftVal = (short)((this.tabTopWidth - (this.TriangleWidth << 1)) % this.default_row_count);
    if (tempLeftVal != 0) {
      this.TriangleWidth += tempLeftVal >> 1;
    }
    this.cellwidtharray = new int[this.default_row_count];
    this.screenPercentList = new short[this.default_row_count];
    int i;
    for (i = 0; i < this.default_row_count; ++i) {
      this.cellwidtharray[i] = tempRealWidth;
    }
    this.tabCurrentIndex = currentindex;
    for (i = 0; i < this.default_row_count; ++i) {
      this.screenPercentList[i] = (short)(this.cellwidtharray[i] * 100 / (this.tabTopWidth - (this.TriangleWidth << 1)));
    }
    this.tabrow = 1;
    this.tablist = this.default_row_count;
    this.tabLayoutGlobl = new GridTable((short)(this.tabTopX + this.TriangleWidth), this.tabTopY, (short)(this.tabTopWidth - (this.TriangleWidth << 1)), this.tabTopHeight, this.tabrow, this.tablist, new short[] {
      100
    },
    this.screenPercentList);
    this.characterX = this.tabLayoutGlobl.getCell(1, 2).getCellX() - this.tabLayoutGlobl.getCell(1, 1).getCellX();
    this.characterY = this.tabLayoutGlobl.getCell(1, 1).getCellY();
    this.characterCenterX = this.tabLayoutGlobl.getCell(1, 2).getCenterX() - this.tabLayoutGlobl.getCell(1, 1).getCenterX();
    this.characterCenterY = this.tabLayoutGlobl.getCell(1, 1).getCenterY();
    this.characterWidth = this.tabLayoutGlobl.getCell(1, 1).getCellW();
    this.characterHeight = this.tabLayoutGlobl.getCell(1, 1).getCellH();
    this.GettabBottomY = this.characterY + this.characterHeight;
    if (this.sprPaging == null) {
      this.sprPaging = new QSprite[7];
      for (i = 0; i < this.sprPaging.length; ++i) {
        this.sprPaging[i] = ImageManager.loadSpriteById(1, ImageManager.EncodespriteId(this.tabname, String.valueOf(i)), this.tabname, this.tabname, "ui");
      }
      if (this.sprPaging == null) {
        DebugFrame.getInstance().logIn("Error!! 页签载入资源错误，可能是页签图片不匹配！");
      }
    }
    this.tabBindingFrameRect[0] = (short)(this.tabTopX + 0);
    this.tabBindingFrameRect[1] = (short)(this.GettabBottomY + 0);
    this.tabBindingFrameRect[2] = (short)(this.tabTopWidth - 0);
    this.tabBindingFrameRect[3] = (short)(frameH - 0);
    this.tabRect[0] = (short)(this.tabTopX + 0);
    this.tabRect[1] = (short)(y + 0);
    this.tabRect[2] = (short)(this.tabTopWidth - 0);
    this.tabRect[3] = (short)(height - 0);
  }

  public void resetTabStyle(byte currentindex) {
    this.tabCurrentIndex = currentindex;
  }

  /** Khung hinh cuoi cung bang tab nay duoc ve (de biet man dang mo co tab that khong). */
  public long lastDrawFrame = -10;

  public void drawTabStyle(Graphics g) {
    this.lastDrawFrame = DCanvas.frameCount;
    if (UiSkin.enabled() && this.strtabname != null) {
      this.drawScrollTabs(g);
      return;
    }
    if (drawThemedTabs(g)) return;
    DrawBase.drawBox(this.tabTopX, this.tabTopY, this.tabTopWidth, this.tabTopHeight, new int[] {
      this.tabBorderColour,
      this.tabBackgroundColour
    },
    true);
    this.replaceindex = this.tabCurrentIndex - this.tabindex;
    int i;
    for (i = 0; i < Math.min(this.default_row_count, this.getStringArrayLength); ++i) {
      if (this.replaceindex == i) {
        if (this.sprPaging != null) {
          if (this.sprPaging[0] != null) {
            this.sprPaging[0].drawAnimationFrame(g, 0, 0, this.tabLayoutGlobl.getCell(this.tabrow, 1).getCenterX() - (this.cellwidtharray[i] - this.spaceWidth >> 1) + this.characterX * this.replaceindex, this.tabTopY + 1);
          }
          this.sprPaging[1].drawAnimationFrame(g, 1, 0, this.tabLayoutGlobl.getCell(this.tabrow, 1).getCenterX() - (this.cellwidtharray[i] - this.spaceWidth >> 1) + (this.cellwidtharray[i] - this.spaceWidth) + this.characterX * this.replaceindex, this.tabTopY + 1);
          DrawBase.setClip(this.tabLayoutGlobl.getCell(this.tabrow, 1).getCenterX() - (this.cellwidtharray[i] - this.spaceWidth >> 1) + this.characterX * this.replaceindex, this.tabTopY - this.TriangleTopHeight, this.cellwidtharray[i] - this.spaceWidth, this.TriangleTopHeight);
          this.sprPaging[2].drawAnimationFrame(g, 2, 0, this.tabLayoutGlobl.getCell(this.tabrow, 1).getCenterX() - (this.cellwidtharray[i] - this.spaceWidth >> 1) + this.characterX * this.replaceindex, this.tabTopY + 1);
        }
        DCanvas.getInstance().clearScreen();
      }
      DrawBase.drawBox(this.tabLayoutGlobl.getCell(this.tabrow, i + 1).getCenterX() - (this.cellwidtharray[i] - this.spaceWidth >> 1), this.tabLayoutGlobl.getCell(this.tabrow, i + 1).getCenterY() - (Macro.FONTHEIGHT + this.fontoff >> 1) + 1 - (i == this.replaceindex ? this.ChooseFrameChange: 0), this.cellwidtharray[i] - this.spaceWidth, Macro.FONTHEIGHT + this.fontoff, new int[] {
        15629861,
        16575163
      },
      true);
      DrawBase.drawBox(this.tabLayoutGlobl.getCell(this.tabrow, i + 1).getCenterX() - (this.cellwidtharray[i] - this.spaceWidth >> 1), this.tabLayoutGlobl.getCell(this.tabrow, i + 1).getCenterY() - (Macro.FONTHEIGHT + this.fontoff >> 1) - (i == this.replaceindex ? this.ChooseFrameChange: 0), this.cellwidtharray[i] - this.spaceWidth, Macro.FONTHEIGHT + this.fontoff, new int[] {
        i == this.replaceindex ? 12401677 : 15629861,
        i == this.replaceindex ? 16618540 : 16575163
      },
      true);
      if (this.replaceindex == i && this.TabFocuse) {
        LayoutStyle.getInstance().drawChooseFrame(g, this.tabLayoutGlobl.getCell(this.tabrow, 1).getCenterX() - (this.cellwidtharray[i] - this.spaceWidth >> 1) + this.characterX * this.replaceindex, this.tabLayoutGlobl.getCell(this.tabrow, 1).getCenterY() - (Macro.FONTHEIGHT + this.fontoff >> 1) - this.ChooseFrameChange, this.cellwidtharray[i] - this.spaceWidth, Macro.FONTHEIGHT + this.fontoff);
      }
    }
    for (i = 0; i < this.getStringArrayLength; ++i) {
      DrawBase.setClip(this.tabTopX + this.TriangleWidth, this.tabTopY, this.characterWidth * this.default_row_count, this.tabTopHeight);
      DrawBase.DrawString(this.strtabname[i], this.tabLayoutGlobl.getCell(this.tabrow, 1).getCellX() + this.characterX * i - this.characterX * this.index + 1, this.tabLayoutGlobl.getCell(this.tabrow, 1).getCellY() - (i == this.tabCurrentIndex ? this.ChooseFrameChange: 0), this.tabLayoutGlobl.getCell(this.tabrow, 1).getCenterX() + this.characterCenterX * i - this.characterX * this.index + 1, this.tabLayoutGlobl.getCell(this.tabrow, 1).getCenterY() - (i == this.tabCurrentIndex ? this.ChooseFrameChange: 0), this.tabLayoutGlobl.getCell(this.tabrow, 1).getCellW(), this.tabLayoutGlobl.getCell(this.tabrow, 1).getCellH(), (short) 0, i == this.tabCurrentIndex ? this.tabchoosefontColour: this.tabchoosefontdefoutColour);
      DCanvas.getInstance().clearScreen();
    }
    this.ShowTriangle = this.getStringArrayLength > this.default_row_count;
    if (this.ShowTriangle) {
      if (this.tabCurrentIndex > 0) {
        DCanvas.getInstance().drawSpriteFram(g, this.sprPaging[4], -1, 4, this.tabLayoutGlobl.getCell(this.tabrow, 1).getCenterX() - (this.cellwidtharray[0] - this.spaceWidth >> 1) - this.TriangleTopHeight, this.tabLayoutGlobl.getCell(this.tabrow, 1).getCenterY());
      }
      if (this.tabCurrentIndex < this.getStringArrayLength - 1) {
        DCanvas.getInstance().drawSpriteFram(g, this.sprPaging[6], -1, 6, this.tabLayoutGlobl.getCell(this.tabrow, 1).getCellX() + (this.tabTopWidth - (this.TriangleWidth << 1)), this.tabLayoutGlobl.getCell(this.tabrow, 1).getCenterY());
      }
    }
  }

  /** Bo theme co anh tab (tab_bar, tab, tab_on): ve tab bang anh; false = ve kieu cu. */
  private boolean drawThemedTabs(Graphics g) {
    if (!UiSkin.part("tab_bar", this.tabTopX, this.tabTopY, this.tabTopWidth, this.tabTopHeight)) return false;
    this.replaceindex = this.tabCurrentIndex - this.tabindex;
    int on = UiSkin.themeColor("tab_text_on", 0x3A2410), off = UiSkin.themeColor("tab_text", 0xF1E4C8);
    for (int i = 0; i < Math.min(this.default_row_count, this.getStringArrayLength); ++i) {
      boolean sel = this.replaceindex == i;
      int bw = this.cellwidtharray[i] - this.spaceWidth, bh = Macro.FONTHEIGHT + this.fontoff;
      int bx = this.tabLayoutGlobl.getCell(this.tabrow, i + 1).getCenterX() - (bw >> 1);
      int by = this.tabLayoutGlobl.getCell(this.tabrow, i + 1).getCenterY() - (bh >> 1) + 1 - (sel ? this.ChooseFrameChange : 0);
      UiSkin.part(sel ? "tab_on" : "tab", bx, by, bw, bh);
      int k = this.tabindex + i;
      if (k < this.strtabname.length) {
        String t = this.strtabname[k];
        g.setColor(sel ? on : off);
        g.drawString(t, bx + ((bw - Macro.font.stringWidth(t)) >> 1), by + ((bh - Macro.FONTHEIGHT) >> 1), 0);
      }
      if (sel && this.TabFocuse) {
        LayoutStyle.getInstance().drawChooseFrame(g, bx, by, bw, bh);
      }
    }
    this.ShowTriangle = this.getStringArrayLength > this.default_row_count;
    if (this.ShowTriangle && this.sprPaging != null) {
      if (this.tabCurrentIndex > 0) {
        DCanvas.getInstance().drawSpriteFram(g, this.sprPaging[4], -1, 4, this.tabLayoutGlobl.getCell(this.tabrow, 1).getCenterX() - (this.cellwidtharray[0] - this.spaceWidth >> 1) - this.TriangleTopHeight, this.tabLayoutGlobl.getCell(this.tabrow, 1).getCenterY());
      }
      if (this.tabCurrentIndex < this.getStringArrayLength - 1) {
        DCanvas.getInstance().drawSpriteFram(g, this.sprPaging[6], -1, 6, this.tabLayoutGlobl.getCell(this.tabrow, 1).getCellX() + (this.tabTopWidth - (this.TriangleWidth << 1)), this.tabLayoutGlobl.getCell(this.tabrow, 1).getCenterY());
      }
    }
    return true;
  }

  // ---- APK: thanh tab keo ngang theo ngon tay (co quan tinh), khong mui ten ----
  private int scrollPx, scrollStart, lastDX;
  private float vel;
  private boolean tabDrag, tabDragUsed;
  private int lastShownTab = -1;
  private long tabDragEnd = -100;

  /** Dang keo hoac vua keo xong thanh tab (vai khung hinh): cham/vuot luc nay khong tinh. */
  private boolean draggedBar() {
    return this.tabDragUsed || DCanvas.frameCount - this.tabDragEnd < 8;
  }

  /** Do rong moi o tab kieu cuon: vua chu; du cho thi chia deu ca thanh. */
  private int scrollCellW() {
    int n = Math.max(1, this.getStringArrayLength);
    int cw = Common.Max(this.fontwidtharray) + 28 + this.spaceWidth;
    if (n * cw < this.tabTopWidth) cw = this.tabTopWidth / n;
    return cw;
  }

  private int maxScroll() {
    return Math.max(0, this.getStringArrayLength * this.scrollCellW() - this.tabTopWidth);
  }

  private void ensureVisible(int k) {
    int cw = this.scrollCellW();
    if (k * cw < this.scrollPx) this.scrollPx = k * cw;
    else if ((k + 1) * cw > this.scrollPx + this.tabTopWidth) this.scrollPx = (k + 1) * cw - this.tabTopWidth;
  }

  private void updateScroll() {
    int x0 = DCanvas.dragX0(), y0 = DCanvas.dragY0();
    boolean inBar = x0 >= this.tabTopX && x0 <= this.tabTopX + this.tabTopWidth && y0 >= this.tabTopY - 6 && y0 <= this.tabTopY + this.tabTopHeight + 6;
    if (DCanvas.isDown() && inBar && this.maxScroll() > 0) {
      int dx = DCanvas.dragX() - x0;
      if (!this.tabDrag) {
        this.tabDrag = true;
        this.scrollStart = this.scrollPx;
        this.lastDX = dx;
        this.vel = 0;
      }
      if (DCanvas.isDragging()) this.tabDragUsed = true;
      this.vel = this.vel * 0.5f + (this.lastDX - dx) * 0.5f;
      this.lastDX = dx;
      this.scrollPx = this.scrollStart - dx;
    } else {
      if (this.tabDrag) {
        this.tabDrag = false;
        if (this.tabDragUsed) this.tabDragEnd = DCanvas.frameCount;
        this.tabDragUsed = false;
      }
      if (Math.abs(this.vel) > 0.5f) {   // quan tinh sau khi nhac tay
        this.scrollPx += (int) this.vel;
        this.vel *= 0.9f;
      } else {
        this.vel = 0;
      }
      if (this.tabCurrentIndex != this.lastShownTab && !DCanvas.isDown()) {
        this.ensureVisible(this.tabCurrentIndex);   // doi tab bang phim/vuot: cuon toi tab do
        this.vel = 0;
      }
    }
    this.lastShownTab = this.tabCurrentIndex;
    int mx = this.maxScroll();
    if (this.scrollPx < 0) { this.scrollPx = 0; this.vel = 0; }
    if (this.scrollPx > mx) { this.scrollPx = mx; this.vel = 0; }
  }

  private void drawScrollTabs(Graphics g) {
    this.updateScroll();
    if (!UiSkin.part("tab_bar", this.tabTopX, this.tabTopY, this.tabTopWidth, this.tabTopHeight)) {
      DrawBase.drawBox(this.tabTopX, this.tabTopY, this.tabTopWidth, this.tabTopHeight, new int[] { this.tabBorderColour, this.tabBackgroundColour }, true);
    }
    int cx = g.getClipX(), cy = g.getClipY(), cwc = g.getClipWidth(), chc = g.getClipHeight();
    g.setClip(this.tabTopX + 2, this.tabTopY - this.ChooseFrameChange - 2, this.tabTopWidth - 4, this.tabTopHeight + this.ChooseFrameChange + 4);
    int cw = this.scrollCellW();
    boolean themed = UiSkin.part("tab", -9999, -9999, 1, 1);
    int on = themed ? UiSkin.themeColor("tab_text_on", 0x3A2410) : this.tabchoosefontColour;
    int off = themed ? UiSkin.themeColor("tab_text", 0xF1E4C8) : this.tabchoosefontdefoutColour;
    int bh = Macro.FONTHEIGHT + this.fontoff;
    int cyMid = this.tabTopY + (this.tabTopHeight >> 1);
    for (int k = 0; k < this.getStringArrayLength; ++k) {
      int bx = this.tabTopX + k * cw - this.scrollPx + (this.spaceWidth >> 1);
      int bw = cw - this.spaceWidth;
      if (bx + bw < this.tabTopX || bx > this.tabTopX + this.tabTopWidth) continue;
      boolean sel = k == this.tabCurrentIndex;
      int by = cyMid - (bh >> 1) + 1 - (sel ? this.ChooseFrameChange : 0);
      if (!UiSkin.part(sel ? "tab_on" : "tab", bx, by, bw, bh)) {
        DrawBase.drawBox(bx, by, bw, bh, new int[] { sel ? 12401677 : 15629861, sel ? 16618540 : 16575163 }, true);
      }
      String t = this.strtabname[k];
      g.setColor(sel ? on : off);
      g.drawString(t, bx + ((bw - Macro.font.stringWidth(t)) >> 1), by + ((bh - Macro.FONTHEIGHT) >> 1), 0);
    }
    g.setClip(cx, cy, cwc, chc);
    // mep mo bao con tab an hai ben (thay cho mui ten)
    int mx = this.maxScroll();
    if (this.scrollPx > 0) UiSkin.glass(this.tabTopX + 2, this.tabTopY + 2, 10, this.tabTopHeight - 4, 0x000000, 90);
    if (this.scrollPx < mx) UiSkin.glass(this.tabTopX + this.tabTopWidth - 12, this.tabTopY + 2, 10, this.tabTopHeight - 4, 0x000000, 90);
  }

  /** Cham chon tab kieu cuon; true = da xu ly. */
  private boolean pickScrollTab() {
    if (this.draggedBar()) {   // vua keo thanh tab: khong tinh la cham
      DCanvas.getInstance().blsTouchEvent = false;
      return true;
    }
    int cw = this.scrollCellW();
    for (int k = 0; k < this.getStringArrayLength; ++k) {
      int bx = this.tabTopX + k * cw - this.scrollPx;
      int l = Math.max(bx, this.tabTopX), r = Math.min(bx + cw, this.tabTopX + this.tabTopWidth);
      if (r <= l) continue;
      if (DCanvas.getInstance().IsPointerDown(l, this.tabTopY, r - l, this.tabTopHeight)) {
        this.TabFocuse = true;
        if (Param.getInstance().personalPackage != null) {
          Param.getInstance().personalPackage.setFocal(false);
        }
        this.tabCurrentIndex = (byte) k;
        this.lastShownTab = k;
        this.tabCurrentIndexChanged = true;
        return true;
      }
    }
    return true;
  }

  public void cleanTabStyle() {
    this.scrollPx = 0;
    this.vel = 0;
    this.tabDrag = this.tabDragUsed = false;
    this.tabLayoutGlobl = null;
    this.sprPaging = null;
    this.tabindex = 0;
    this.tabCurrentIndex = 0;
    this.index = 0;
    this.strtabname = null;
    this.fontwidtharray = null;
    this.cellwidtharray = null;
    this.screenPercentList = null;
    this.characterX = 0;
    this.characterY = 0;
    this.characterCenterX = 0;
    this.characterCenterY = 0;
    this.characterWidth = 0;
    this.characterHeight = 0;
    this.GettabBottomY = 0;
  }

  public void getTabCurrentIndexByPointer() {
    DCanvas.getInstance().blsTouchEvent = true;
    if (UiSkin.enabled() && this.strtabname != null && this.pickScrollTab()) return;
    for (byte i = 0; i < Math.min(this.default_row_count, this.getStringArrayLength); ++i) {
      if (DCanvas.getInstance().IsPointerDown(this.tabLayoutGlobl.getCell(1, i + 1).getCellX(), this.tabLayoutGlobl.getCell(1, i + 1).getCellY(), this.tabLayoutGlobl.getCell(1, i + 1).getCellW(), this.tabLayoutGlobl.getCell(1, i + 1).getCellH())) {
        this.TabFocuse = true;
        if (Param.getInstance().personalPackage != null) {
          Param.getInstance().personalPackage.setFocal(false);
        }
        this.tabCurrentIndex = (byte)(this.tabindex + i);
        this.tabCurrentIndexChanged = true;
        break;
      }
    }
    if (this.ShowTriangle) {
      if (DCanvas.getInstance().IsPointerDown(this.tabTopX - 6, this.tabTopY, this.tabTopX + this.TriangleWidth + 6, this.tabTopHeight)) {
        this.TabFocuse = true;
        this.getTabCurrentKeyLeft();
      } else if (DCanvas.getInstance().IsPointerDown(this.tabLayoutGlobl.getCell(this.tabrow, 1).getCellX() + (this.tabTopWidth - this.TriangleWidth * 2), this.tabTopY, this.TriangleWidth * 2, this.tabTopHeight)) {
        this.TabFocuse = true;
        this.getTabCurrentKeyRight();
      }
    }
  }

  public void getTabCurrentKeyLeft() {
    if (this.TabFocuse) {--this.tabCurrentIndex;
      if (this.tabCurrentIndex < 0) {
        this.tabCurrentIndex = 0;
      }
      if (this.tabCurrentIndex < this.index) {--this.index;
        if (this.index < 0) {
          this.index = 0;
        }
      }
      if (this.tabCurrentIndex < this.tabindex) {--this.tabindex;
        if (this.tabindex < 0) {
          this.tabindex = 0;
        }
      }
    }
  }

  public void getTabCurrentKeyRight() {
    if (this.TabFocuse) {++this.tabCurrentIndex;
      if (this.tabCurrentIndex > this.strtabname.length - 1) {
        this.tabCurrentIndex = (byte)(this.strtabname.length - 1);
      }
      if (this.default_row_count <= this.tabCurrentIndex + 1) {++this.index;
        if (this.index > this.tabCurrentIndex - this.default_row_count + 1) {
          this.index = this.tabCurrentIndex - this.default_row_count + 1;
        }
      }
      if (this.tabCurrentIndex - this.tabindex + 1 > this.default_row_count) {++this.tabindex;
      }
    }
  }

  /** Vuot ngang: toa do giua o tab ke ben (dir = 1 sau, -1 truoc), cuon thanh tab neu o do dang an; null = het tab. */
  public int[] neighborTabPoint(int dir) {
    if (this.tabLayoutGlobl == null || this.strtabname == null || DCanvas.frameCount - this.lastDrawFrame > 3) return null;
    int t = this.tabCurrentIndex + dir;
    if (t < 0 || t >= this.getStringArrayLength) return null;
    if (UiSkin.enabled()) {
      if (this.draggedBar()) {   // vuot tren chinh thanh tab = cuon thanh, khong doi tab
        return null;
      }
      this.ensureVisible(t);
      int cw = this.scrollCellW();
      int x = this.tabTopX + t * cw - this.scrollPx + (cw >> 1);
      return new int[] { x, this.tabTopY + (this.tabTopHeight >> 1) };
    }
    int rows = Math.min(this.default_row_count, this.getStringArrayLength);
    if (t < this.tabindex) {
      this.tabindex = t;
      if (this.index > 0) --this.index;
    } else if (t - this.tabindex + 1 > rows) {
      ++this.tabindex;
      ++this.index;
    }
    int i = t - this.tabindex;
    if (i < 0 || i >= rows) return null;
    return new int[] { this.tabLayoutGlobl.getCell(1, i + 1).getCenterX(), this.tabLayoutGlobl.getCell(1, i + 1).getCenterY() };
  }

  public byte getTabCurrentIndex() {
    return this.tabCurrentIndex;
  }

  public boolean getTabCurrentIndexChanged() {
    return this.tabCurrentIndexChanged;
  }

  public void resetTabCurentIndexChanged() {
    this.tabCurrentIndexChanged = false;
  }

  public short[] getTabFrameRect() {
    return this.tabBindingFrameRect;
  }

  public short[] getTabRect() {
    return this.tabRect;
  }
}