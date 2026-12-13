package common;

import base.Macro;
import javax.microedition.lcdui.Graphics;
import javax.microedition.lcdui.Image;
import means.ImageManager;
import means.QSprite;
import means.StringManager;

public class LayoutStyle {

  public static LayoutStyle layoutStyle = null;
  private Image imgEar;
  private int earwidth;
  public int earheight;
  private int earoff = 2;
  private int beforeoff = 2;
  private int SelectBoxOutColour = IDefines.UI_THEME_GOLD;
  private int SelectBoxFillColour = IDefines.UI_THEME_PANEL;
  private QSprite sprFrame = null;
  private byte bytChooseFreamIndex;
  public String[] TitleFont;
  public String[] ExplainFont;
  private int[] FontTitleWidth;
  private int[] FontExplainWidth;
  private int GetTitleArrayLength;
  private int GetExplainArrayLength;
  private short[] screenPercentRow;
  private short[] screenPercentList;
  private int MaxHeight;
  private int TitleMaxWidth;
  private int ExplainMaxWidth;
  private GridTable FontFrameGlobl;
  private int fontx;
  private int fonty;
  public int FontFrameBottom;
  public int FontFramWidth;
  public int FontFramHeight;
  private int fontcolour = IDefines.UI_THEME_TEXT;
  private int showFrameMinWidth;
  private int explainFramWidth;
  private short shtMainMenuTitle_offx = 14;
  private short shtMainMenuOutsideBox_offx = 9;
  private short shtMainMenuOutsideBox_offy = 15;
  private short shtMainMenuOutsideBox_margin = 1;
  private short shtMainMenuInsideBox_offx = 3;
  private short shtMainMenuInsideBox_offy = 3;
  private short shtMainTitle_h = 34;
  private int[] outSideColor = new int[] {
    IDefines.UI_THEME_PANEL_DARK,
    IDefines.UI_THEME_WINE,
    IDefines.UI_THEME_GOLD,
    IDefines.UI_THEME_PANEL_LIGHT,
    IDefines.UI_THEME_PANEL
  };
  private int[] insideColor = new int[] {
    IDefines.UI_THEME_PANEL_DARK,
    IDefines.UI_THEME_PANEL
  };
  private int[] fontwidtharray;
  private int frameW;
  private int frameH;
  private String[] str;
  private short MaxShowWidth;

  public LayoutStyle() {
    layoutStyle = this;
  }

  public static LayoutStyle getInstance() {
    if (layoutStyle == null) {
      new LayoutStyle();
    }
    return layoutStyle;
  }

  public void drawEarBox(Graphics g, String titlename, int titlenameColour, int x, int y, int w, int h) {
    if (w == IDefines.GLOBAL_UI_MAIN_TITLEBOX_WIDTH && x == IDefines.GLOBAL_UI_MAIN_TITLEBOX_X) {
      // hang so tinh 1 lan theo man hinh luc khoi dong: tinh lai theo be rong hien tai (khung menu giua)
      w = Macro.SCREEN_WIDTH - 24;
      x = (Macro.SCREEN_WIDTH >> 1) - (w >> 1);
    }
    if (UiSkin.enabled()) {
      // bang ten kieu moi: rong theo chu, cao theo co chu
      int ph = Math.max(h - 4, Macro.FONTHEIGHT + 10);
      int pw = Math.max(w, Macro.font.stringWidth(titlename != null ? titlename : "") + 60);
      int px = x + (w >> 1) - (pw >> 1);
      UiSkin.titlePlate(px, y + 3, pw, ph, titlename);
      return;
    }
    if (this.imgEar == null) {
      this.imgEar = ImageManager.CreateImage("ear", "ui");
    }
    this.earwidth = this.imgEar.getWidth();
    this.earheight = this.imgEar.getHeight();
    DrawBase.drawBox(x, y + this.earoff, w, this.earheight, new int[] {
      IDefines.UI_THEME_BACKGROUND,
      IDefines.UI_THEME_PANEL_DARK,
      IDefines.UI_THEME_WINE,
      IDefines.UI_THEME_GOLD,
      IDefines.UI_THEME_PANEL_LIGHT
    },
    true);
    DrawBase.drawRegion(this.imgEar, x - this.earwidth + 7, y, 0, 0, this.earwidth, this.earheight, 0, 0);
    DrawBase.drawRegion(this.imgEar, x + w - 7, y, 0, 0, this.earwidth, this.earheight, this.earoff, 0);
    DrawBase.drawString(titlename, x + (w >> 1), (y + this.earoff + this.earheight) / (this.earoff << 1), titlenameColour, 17);
  }

  public void cleanimgEar() {
    this.imgEar = null;
  }

  public void drawBeforeBackGround(int x, int y, int w, int h, int[] colour) {
    this.drawBeforeBackGround(x, y, w, h, colour, false);
  }

  public void drawBeforeBackGround(int x, int y, int w, int h, int[] colour, boolean withTitleBg) {
    if (UiSkin.enabled()) {
      UiSkin.contentFrame(x + 6, y, w - 12, h, withTitleBg);
      return;
    }
    DrawBase.drawBox(x + 6, y, w - 12, h, new int[] {
      colour[0]
    },
    false);
    DrawBase.drawBox(x + 6 + this.beforeoff, y + this.beforeoff, w - 12 - (this.beforeoff << 1), h - (this.beforeoff << 1), new int[] {
      colour[1]
    },
    true);
    DrawBase.drawBox(x + 12, y + 6, w - 24, h - 12, new int[] {
      colour[2]
    },
    true);
    if (withTitleBg) {
      DrawBase.drawBox(x + 12, y + 6, w - 24, 18, new int[] {
        IDefines.UI_THEME_WINE
      },
      true);
    }
  }

  public void drawFullBackGround(int backcolor) {
    if (UiSkin.enabled()) {
      UiSkin.screenBackground(0, 0, Macro.SCREEN_WIDTH, Macro.SCREEN_HEIGHT);
      return;
    }
    DrawBase.drawBox(0, 0, Macro.SCREEN_WIDTH, Macro.SCREEN_HEIGHT, new int[] {
      IDefines.UI_THEME_BACKGROUND,
      IDefines.UI_THEME_BACKGROUND,
      IDefines.UI_THEME_PANEL_DARK,
      IDefines.UI_THEME_PANEL_LIGHT,
      backcolor
    },
    true);
  }

  public void drawSelectBox(int x, int y, int w, int h, int[] selBoxColor, boolean isfill) {
    DrawBase.drawBox(x, y, w, h, selBoxColor, isfill);
  }

  public void drawSelectBox(int x, int y, int w, int h) {
    if (UiSkin.enabled()) {
      UiSkin.selectRow(x, y, w, h);
      return;
    }
    this.drawSelectBox(x, y, w, h, new int[] {
      IDefines.UI_THEME_GOLD,
      this.SelectBoxOutColour,
      this.SelectBoxFillColour
    },
    true);
  }

  public void drawChooseFrame(Graphics g, int LeftTopx, int LeftTopy, int BoxWidth, int BoxHeight) {
    if (this.sprFrame == null) {
      this.sprFrame = ImageManager.loadSpriteById(1, "ChooseFrame", "frame", "frame", "ui");
    }++this.bytChooseFreamIndex;
    if (this.bytChooseFreamIndex > 4) {
      this.bytChooseFreamIndex = 0;
    }
    byte _bytindex = 0;
    if (this.bytChooseFreamIndex > 2) {
      _bytindex = 1;
    }
    this.sprFrame.drawAnimationFrame(g, 0, 0, LeftTopx - _bytindex - 1, LeftTopy - _bytindex - 1);
    this.sprFrame.drawAnimationFrame(g, 1, 0, LeftTopx - _bytindex - 1, LeftTopy + BoxHeight + _bytindex + 1);
    this.sprFrame.drawAnimationFrame(g, 2, 0, LeftTopx + BoxWidth + _bytindex + 1, LeftTopy - _bytindex - 1);
    this.sprFrame.drawAnimationFrame(g, 3, 0, LeftTopx + BoxWidth + _bytindex + 1, LeftTopy + BoxHeight + _bytindex + 1);
  }

  public void setFont(String[] titlefont, String[] explain, int x, int y) {
    this.GetTitleArrayLength = titlefont.length;
    this.GetExplainArrayLength = explain.length;
    this.TitleFont = titlefont;
    this.ExplainFont = explain;
    this.fontx = x;
    this.fonty = y;
    this.FontTitleWidth = new int[this.GetTitleArrayLength];
    this.FontExplainWidth = new int[this.GetExplainArrayLength];
    int i;
    for (i = 0; i < this.GetTitleArrayLength; ++i) {
      this.FontTitleWidth[i] = Macro.font.stringWidth(titlefont[i]);
    }
    for (i = 0; i < this.GetExplainArrayLength; ++i) {
      this.FontExplainWidth[i] = Macro.font.stringWidth(explain[i]);
    }
    this.TitleMaxWidth = Common.Max(this.FontTitleWidth) + (common.UiSkin.enabled() ? 12 : 0);   // chu nhan khong dinh mep khung
    this.ExplainMaxWidth = Common.Max(this.FontExplainWidth) + Macro.FONTW;
    this.screenPercentRow = new short[this.GetTitleArrayLength];
    this.screenPercentList = new short[2];
    this.MaxHeight = Macro.FONTHEIGHT + 2;
    for (i = 0; i < this.GetTitleArrayLength; ++i) {
      this.screenPercentRow[i] = (short)(this.MaxHeight * 100 / (this.MaxHeight * this.GetTitleArrayLength));
    }
    this.showFrameMinWidth = Macro.SCREEN_WIDTH - (this.fontx + this.TitleMaxWidth);
    this.explainFramWidth = Math.min(this.showFrameMinWidth - 12, this.ExplainMaxWidth - 4);
    this.screenPercentList[0] = (short)(this.TitleMaxWidth * 100 / (this.TitleMaxWidth + this.explainFramWidth));
    this.screenPercentList[1] = (short)(this.explainFramWidth * 100 / (this.TitleMaxWidth + this.explainFramWidth));
    this.FontFrameGlobl = new GridTable((short)(this.fontx + 2), (short) this.fonty, (short)(this.TitleMaxWidth + this.explainFramWidth), (short)(this.MaxHeight * this.GetTitleArrayLength), (short) this.GetTitleArrayLength, (short) 2, this.screenPercentRow, this.screenPercentList);
    this.FontFrameBottom = this.fonty + this.MaxHeight * this.GetTitleArrayLength;
    this.FontFramWidth = this.TitleMaxWidth + this.explainFramWidth;
    this.FontFramHeight = this.MaxHeight * this.GetTitleArrayLength + 2;
    this.highlightRow = -1;
  }

  /** Dong (tu 0) cua bang nhan/gia tri ve noi bat (nen do son, chu vang); -1 = khong. Dat sau setFont. */
  public int highlightRow = -1;

  public void drawFontFrame(Graphics g) {
    DrawBase.drawBox(this.fontx, this.fonty - 1, this.TitleMaxWidth + this.explainFramWidth, this.MaxHeight * this.GetTitleArrayLength + 2, new int[] {
      IDefines.UI_THEME_GOLD,
      IDefines.UI_THEME_PANEL_DARK
    },
    true);
    int i;
    for (i = 1; i < this.GetTitleArrayLength + 1; ++i) {
      DrawBase.DrawString(this.TitleFont[i - 1], this.FontFrameGlobl.getCell(i, 1).getCellX(), this.FontFrameGlobl.getCell(i, 1).getCellY(), this.FontFrameGlobl.getCell(i, 1).getCenterX(), this.FontFrameGlobl.getCell(i, 1).getCenterY(), this.FontFrameGlobl.getCell(i, 1).getCellW(), this.FontFrameGlobl.getCell(i, 1).getCellH(), (short) 0, this.fontcolour);
      DrawBase.drawBox(this.FontFrameGlobl.getCell(i, 2).getCellX(), this.FontFrameGlobl.getCell(i, 2).getCellY() + 1, this.FontFrameGlobl.getCell(i, 2).getCellW() - 2, this.FontFrameGlobl.getCell(i, 2).getCellH() - 2, new int[] {
        i - 1 == this.highlightRow ? IDefines.UI_THEME_GOLD : IDefines.UI_THEME_PANEL_LIGHT,
        i - 1 == this.highlightRow ? IDefines.UI_THEME_WINE : IDefines.UI_THEME_PANEL
      },
      true);
    }
    for (i = 1; i < this.GetExplainArrayLength + 1; ++i) {
      StringManager.drawWordRightToLeft(this.ExplainFont[i - 1], this.FontFrameGlobl.getCell(i, 2).getCellX(), this.FontFrameGlobl.getCell(i, 2).getCellY() + 1, this.FontFrameGlobl.getCell(i, 2).getCellW() - 3, i - 1 == this.highlightRow ? IDefines.UI_THEME_GOLD : this.fontcolour, 0, true);
    }
  }

  public void drawMultiBox(Graphics g, int boxX, int boxY, int boxW, int boxH) {
    this.drawMultiBox(g, boxX, boxY, boxW, boxH, this.shtMainMenuOutsideBox_offx, this.shtMainMenuOutsideBox_offy, this.outSideColor, this.insideColor);
  }

  public void drawMultiBox(Graphics g, int boxX, int boxY, int boxW, int boxH, int xOff, int yOff, int[] outColor, int[] inColor) {
    short shtMainMenu_x = (short) boxX;
    short shtMainMenu_y = (short) boxY;
    short shtMainMenu_w = (short) boxW;
    short shtMainMenu_h = (short) boxH;
    DrawBase.fillRect(shtMainMenu_x - xOff - this.shtMainMenuOutsideBox_margin, shtMainMenu_y - yOff - this.shtMainMenuOutsideBox_margin, shtMainMenu_w + (xOff + this.shtMainMenuOutsideBox_margin) * 2, shtMainMenu_h + (yOff + this.shtMainMenuOutsideBox_margin) * 2, IDefines.UI_THEME_BACKGROUND);
    DrawBase.drawBox(shtMainMenu_x - xOff, shtMainMenu_y - yOff, shtMainMenu_w + xOff * 2, shtMainMenu_h + yOff * 2, outColor, true);
    DrawBase.drawBox(shtMainMenu_x - this.shtMainMenuInsideBox_offx, shtMainMenu_y - this.shtMainMenuInsideBox_offy, shtMainMenu_w + this.shtMainMenuInsideBox_offx * 2, shtMainMenu_h + this.shtMainMenuInsideBox_offy * 2, inColor, true);
  }

  public void drawMultiBoxWithTitle(Graphics g, int boxX, int boxY, int boxW, int boxH, String title) {
    this.drawMultiBoxWithTitle(g, boxX, boxY, boxW, boxH, this.shtMainMenuOutsideBox_offx, this.shtMainMenuOutsideBox_offy, this.outSideColor, this.insideColor, title);
  }

  public void drawMultiBoxWithTitle(Graphics g, int boxX, int boxY, int boxW, int boxH, int xOff, int yOff, String title) {
    this.drawMultiBoxWithTitle(g, boxX, boxY, boxW, boxH, xOff, yOff, this.outSideColor, this.insideColor, title);
  }

  public void drawMultiBoxWithTitle(Graphics g, int boxX, int boxY, int boxW, int boxH, int xOff, int yOff, int[] outColor, int[] inColor, String title) {
    this.drawMultiBox(g, boxX, boxY, boxW, boxH, xOff, yOff, outColor, inColor);
    short shtMainTitle_x = (short)(boxX - this.shtMainMenuTitle_offx);
    short shtMainTitle_y = (short)(boxY - this.shtMainTitle_h - this.shtMainMenuOutsideBox_offy / 2);
    short shtMainTitle_w = (short)(Macro.SCREEN_WIDTH - 2 * shtMainTitle_x);
    getInstance().drawEarBox(g, "", 16762434, shtMainTitle_x, shtMainTitle_y, shtMainTitle_w, this.shtMainTitle_h);
    DrawBase.DrawString(title, shtMainTitle_x, shtMainTitle_y, shtMainTitle_w, this.shtMainTitle_h, (short) 3, 0);
  }

  public void drawChat(Graphics g, int _drawx, int _drawy, String _chat, byte picID) {
    this.str = StringManager.wenZi(_chat, Macro.FONTW * _chat.length() + Macro.FONTW);
    this.drawChat(g, _drawx, _drawy, this.str, picID);
  }

  public void drawChat(Graphics g, int _drawx, int _drawy, String[] _chat, byte picID) {
    this.fontwidtharray = new int[_chat.length];
    for (int i = 0; i < _chat.length; ++i) {
      this.fontwidtharray[i] = Macro.font.stringWidth(_chat[i]);
    }
    this.MaxShowWidth = (short)(Macro.SCREEN_WIDTH - 24 - (Macro.FONTW << 1));
    if (Common.Max(this.fontwidtharray) <= this.MaxShowWidth) {
      this.frameW = Common.Max(this.fontwidtharray);
    } else {
      this.frameW = (byte)(Macro.SCREEN_WIDTH - this.MaxShowWidth >> 1);
    }
    this.frameH = (short)(_chat.length * Macro.FONTHEIGHT);
    DrawBase.drawBoxInMenu(_drawx - (Macro.FONTW >> 1), _drawy - 4, this.frameW + Macro.FONTW, this.frameH + 8, new int[] {
      IDefines.UI_THEME_PANEL_DARK,
      IDefines.UI_THEME_PANEL_LIGHT,
      IDefines.UI_THEME_WINE,
      IDefines.UI_THEME_PANEL
    },
    true, picID);
    for (byte j = 0; j < _chat.length; ++j) {
      DrawBase.drawString(_chat[j], _drawx, _drawy + j * Macro.FONTHEIGHT - 1, 16762434, 20);
    }
  }
}