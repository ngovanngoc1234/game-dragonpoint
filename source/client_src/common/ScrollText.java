package common;

import base.DCanvas;
import base.Macro;
import javax.microedition.lcdui.Graphics;
import means.QSprite;
import means.StringManager;

public class ScrollText {

  private byte lineIndex;
  private byte lineCount;
  private String[] textArr;
  private int startX;
  private int startY;
  private byte anchor;
  private int breadWidth;
  private int breadHeight;
  public static QSprite arrowhead;
  public static byte arrowhead_width = 15;
  public static byte arrowhead_height = 10;
  private boolean TextScroll;
  private int fontcolour;

  public ScrollText(String text, int x, int y, int w, int h, int colour, byte hor) {
    this.startX = x;
    this.startY = y;
    this.breadWidth = w;
    this.breadHeight = h;
    this.anchor = hor;
    this.fontcolour = colour;
    if (this.anchor == 1) {
      this.textArr = StringManager.wenZi(text, w - (Macro.FONTW << 2));
    } else {
      this.textArr = StringManager.wenZi(text, w - (Macro.FONTW << 1));
    }
    this.TextScroll = false;
  }

  public void setText(String[] text) {
    this.textArr = text;
    this.TextScroll = false;
  }

  public void drawBread(Graphics g) {
    int lineDistance = Macro.FONTHEIGHT;
    this.lineCount = (byte)(this.breadHeight / lineDistance - 1);
    int top = this.lineIndex;
    if (this.textArr != null) {
      if (top + this.lineCount > this.textArr.length) {
        top = this.textArr.length - this.lineCount;
      }
      if (top < 0) {
        top = 0;
      }
      for (int i = 0; i <= this.lineCount && top + i < this.textArr.length; ++i) {
        if (this.anchor == 1) {
          DrawBase.drawString(this.textArr[top + i], this.startX + (this.breadWidth >> 1), this.startY + i * lineDistance, this.fontcolour, 17);
        } else {
          DrawBase.drawString(this.textArr[top + i], this.startX, this.startY + i * lineDistance, this.fontcolour, 20);
        }
      }
      if (this.textArr.length > this.lineCount) {
        this.TextScroll = true;
        this.drawBar(g, this.breadWidth + this.startX - 2, this.startY, arrowhead_width - 4, this.breadHeight - lineDistance, top, this.textArr.length - top - this.lineCount, this.lineCount);
      }
    }
  }

  private void drawBar(Graphics g, int x, int y, int width, int height, int up, int down, int current) {
    if (common.UiSkin.enabled()) return;   // APK cam ung: keo de cuon, khong ve thanh cuon mui ten
    int selectsize = height * current / (up + down + current);
    arrowhead.drawAnimationFrame(g, 0, 0, x, y + (arrowhead_height >> 1));
    arrowhead.drawAnimationFrame(g, 0, 1, x, y + height);
    DrawBase.drawBox(x - (width >> 1), y + (arrowhead_height >> 1), arrowhead_width - 2, height - (arrowhead_height >> 1), new int[] {
      144472,
      1066859,
      1670071
    },
    true);
    int bh = (height - (arrowhead_height >> 1) - selectsize) * up / (up + down);
    DrawBase.drawBox(x - (width >> 1), y + bh + (arrowhead_height >> 1), arrowhead_width - 4, selectsize, new int[] {
      1066859,
      1670071,
      3577037
    },
    true);
  }

  public void keyUP() {
    if (this.lineIndex > 0) {--this.lineIndex;
    }
  }

  public void keyDown() {
    if (this.lineIndex < this.textArr.length - this.lineCount) {++this.lineIndex;
    }
  }

  public void Point() {
    if (this.TextScroll) {
      int Topx = this.breadWidth + this.startX - arrowhead_width;
      int Topy = this.startY;
      int areaW = arrowhead_width * 3;
      if (DCanvas.getInstance().IsPointerDown(Topx - arrowhead_width, Topy - arrowhead_height, areaW, (this.breadHeight >> 1) + arrowhead_height)) {
        this.keyUP();
      } else if (DCanvas.getInstance().IsPointerDown(Topx - arrowhead_width, Topy + (this.breadHeight >> 1) - arrowhead_height, areaW, (this.breadHeight >> 1) + arrowhead_height)) {
        this.keyDown();
      }
    }
  }
}