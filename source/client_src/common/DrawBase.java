package common;

import base.DCanvas;
import base.Macro;
import javax.microedition.lcdui.Font;
import javax.microedition.lcdui.Graphics;
import javax.microedition.lcdui.Image;
import means.QSprite;

public class DrawBase {

  public static QSprite Transparency;
  private static int element = 16;
  public static int GetBottomBoxY;

  //DRAWLUYENNGUYEN
  /** Giao dien moi nen toi: chu mau toi (den / nau dam cua giao dien cu) doi sang mau kem de doc duoc. */
  private static int skinText(int c) {
    int r = (c >> 16) & 255, gg = (c >> 8) & 255, b = c & 255;
    return (r * 3 + gg * 6 + b) / 10 < 0x50 ? IDefines.UI_THEME_TEXT : c;
  }

  public static void drawString(String strCont, int x, int y, int color, int anchor) {
    if (strCont != null) {
      if (!strCont.equals("")) {
        int oldColor = getColor();
        if (UiSkin.enabled()) color = skinText(color);
        setColor(color);
        DCanvas.gameG.drawString(strCont, x, y, anchor);
        //ADD

        setColor(oldColor);
      }
    }
  }

  public static void drawShadowString(String strCont, int x, int y, int frontColor, int bgColor, int anchor) {
    if (bgColor >= 0) {
      drawString(strCont, x + 1, y + 1, bgColor, anchor);
    }
    drawString(strCont, x, y, frontColor, anchor);
  }

  public static void drawLineFeedString(String[] strCont, int x, int y, int frontColor, int bgColor, int anchor) {
    for (int i = 0; i < strCont.length; ++i) {
      if (bgColor >= 0) {
        drawShadowString(strCont[i], x, y + i * IDefines.DRAW_BASE_LINE_FEED_STRING_ROW_SPACE, frontColor, bgColor, anchor);
      } else {
        drawString(strCont[i], x, y + i * IDefines.DRAW_BASE_LINE_FEED_STRING_ROW_SPACE, frontColor, anchor);
      }
    }
  }

  public static void drawArc(int x, int y, int width, int height, int startAngle, int arcAngle) {
    DCanvas.gameG.drawArc(x, y, width, height, startAngle, arcAngle);
  }

  public static void drawImage(Image img, int x, int y, int anchor) {
    if (img != null) {
      base.HdWorld.drawImage(DCanvas.gameG, img, x, y, anchor);
    }
  }

  public static void DrawString(String strCont, int x, int y, int centerX, int centerY, int w, int h, short Distribution, int color) {
    Font oldFont = getFont();
    setFont(Macro.font);
    switch (Distribution) {
    case - 1 : drawString(strCont, x, y, color, 20);
      break;
    case 0:
      drawString(strCont, centerX - (getFont().stringWidth(strCont) >> 1), centerY - (getFont().getHeight() >> 1), color, 20);
      break;
    case 1:
      drawString(strCont, centerX - (getFont().stringWidth(strCont) >> 1), y, color, 20);
      break;
    case 2:
      drawString(strCont, centerX - (getFont().stringWidth(strCont) >> 1), y + h - getFont().getHeight(), color, 20);
      break;
    case 3:
      drawString(strCont, x + 3, centerY - (getFont().getHeight() >> 1), color, 20);
      break;
    case 4:
      drawString(strCont, x + w - getFont().stringWidth(strCont), centerY - (getFont().getHeight() >> 1), color, 20);
      break;
    default:
      drawString(strCont, x, y, color, 20);
    }
    setFont(oldFont);
  }

  public static void DrawString(String strCont, int framex, int framey, int framew, int frameh, short Distribution, int color) {
    int posX = 0;
    int posY = 0;
    if ((Distribution & 16) != 0) {
      posY = framey;
    } else if ((Distribution & 32) != 0) {
      posY = framey + frameh - getFont().getHeight();
    } else if ((Distribution & 2) != 0) {
      posY = framey + (frameh >> 1) - (getFont().getHeight() >> 1);
    }
    if ((Distribution & 4) != 0) {
      posX = framex;
    } else if ((Distribution & 8) != 0) {
      posX = framex + framew - getFont().stringWidth(strCont);
    } else if ((Distribution & 1) != 0) {
      posX = framex + (framew >> 1) - (getFont().stringWidth(strCont) >> 1);
    }
    drawString(strCont, posX, posY, color, 20);
  }

  public static void DrawImage(Image img, int framex, int framey, int framew, int frameh, short Distribution) {
    int posX = 0;
    int posY = 0;
    if ((Distribution & 16) != 0) {
      posY = framey;
    } else if ((Distribution & 32) != 0) {
      posY = framey + frameh - img.getHeight();
    } else if ((Distribution & 2) != 0) {
      posY = framey + (frameh >> 1) - (img.getHeight() >> 1);
    }
    if ((Distribution & 4) != 0) {
      posX = framex;
    } else if ((Distribution & 8) != 0) {
      posX = framex + framew - img.getWidth();
    } else if ((Distribution & 1) != 0) {
      posX = framex + (framew >> 1) - (img.getWidth() >> 1);
    }
    drawImage(img, posX, posY, 20);
  }

  public static void drawLine(int x1, int y1, int x2, int y2, int color) {
    int oldColor = getColor();
    setColor(color);
    DCanvas.gameG.drawLine(x1, y1, x2, y2);
    setColor(oldColor);
  }

  public static void drawRect(int x, int y, int width, int height, int color) {
    int oldColor = getColor();
    setColor(color);
    DCanvas.gameG.drawRect(x, y, width, height);
    setColor(oldColor);
  }

  public static void drawRoundRect(int x, int y, int width, int height, int startAngle, int arcAngle, int color) {
    int oldColor = getColor();
    setColor(color);
    DCanvas.gameG.drawRoundRect(x, y, width, height, startAngle, arcAngle);
    setColor(oldColor);
  }

  public static void drawRegion(Image img, int x, int y, int imgX, int imgY, int imgWidth, int imgHeight, int transform, int anchor) {
    if (img != null && imgX + imgWidth <= img.getWidth() && imgY + imgHeight <= img.getHeight()) {
      base.HdWorld.drawRegion(DCanvas.gameG, img, imgX, imgY, imgWidth, imgHeight, transform, x, y, anchor);
    }
  }

  public static void fillRect(int x, int y, int width, int height, int color) {
    int oldColor = getColor();
    setColor(color);
    DCanvas.gameG.fillRect(x, y, width, height);
    setColor(oldColor);
  }

  public static void fillRoundRect(int x, int y, int width, int height, int arcWidth, int arcHeight, int color) {
    int oldColor = getColor();
    setColor(color);
    DCanvas.gameG.fillRoundRect(x, y, width, height, arcWidth, arcHeight);
    setColor(oldColor);
  }

  public static void fillTriangle(int x1, int y1, int x2, int y2, int x3, int y3, int color) {
    int oldColor = getColor();
    setColor(color);
    DCanvas.gameG.fillTriangle(x1, y1, x2, y2, x3, y3);
    setColor(oldColor);
  }

  public static void setColor(int RGB) {
    DCanvas.gameG.setColor(RGB);
  }

  public static void setColor(int red, int green, int blue) {
    DCanvas.gameG.setColor(red, green, blue);
  }

  public static int getColor() {
    return DCanvas.gameG.getColor();
  }

  public static void setClip(int x, int y, int width, int height) {
    int oldColor = DCanvas.gameG.getColor();
    DCanvas.gameG.setClip(x, y, width, height);
  }

  public static void setFont(Font font) {
    if (font != null) {
      DCanvas.gameG.setFont(font);
    }
  }

  public static Font getFont() {
    return DCanvas.gameG.getFont();
  }

  public static void drawRGB(Graphics g, byte picID, int framex, int framey, int framewidth, int frameheight) {
    int posY = framey;
    int rowNum = framewidth / element + 1;
    int colNum = frameheight / element + 1;
    setClip(framex, framey, framewidth, frameheight);
    for (int row = 0; row < colNum; ++row) {
      int posX = framex;
      for (int col = 0; col < rowNum; ++col) {
        if (Transparency != null) {
          Transparency.drawAnimationFrame(g, 0, picID, posX, posY);
        }
        posX += element;
      }
      posY += element;
    }
    setClip(0, 0, Macro.SCREEN_WIDTH, Macro.SCREEN_HEIGHT);
  }

  public static int[] getRGB(int _w, int _h, int _color) {
    int[] rgb = (int[]) null;
    rgb = new int[_w * _h];
    for (int i = 0; i < _w * _h; ++i) {
      rgb[i] = _color;
    }
    return rgb;
  }

  public static int[] getElementRGB(int _w, int _h, int _color, int alpha) {
    int[] rgb = (int[]) null;
    rgb = new int[_w * _h];
    int backColor = (alpha & 127) << 24 | _color & 16777215;
    backColor &= -1;
    for (int i = 0; i < _w * _h; ++i) {
      rgb[i] = backColor;
    }
    return rgb;
  }

  public static void drawBox(int x, int y, int w, int h, int[] border, boolean isfill) {
    if (isfill && border != null && border.length == 3 && border[1] == IDefines.UI_THEME_GOLD && w >= 40 && h >= 24 && UiSkin.enabled()) {
      // khung bang kieu cu (vien vang, nen nau sang) -> khung toi thong nhat nhu tui do / cua hang
      UiSkin.contentFrame(x, y, w, h, false);
      return;
    }
    for (int i = border.length - 1; i >= 0; --i) {
      drawRoundRect(x + i, y + i, w - i * 2 - 1, h - i * 2 - 1, 2, 2, border[i]);
      drawLine(x + i + 1, y + i + 1, x + i + 1, y + i + 1, border[i]);
      drawLine(x - i + w - 2, y + i + 1, x - i + w - 2, y + i + 1, border[i]);
      drawLine(x + i + 1, y - i + h - 2, x + i + 1, y - i + h - 2, border[i]);
      drawLine(x - i + w - 2, y - i + h - 2, x - i + w - 2, y - i + h - 2, border[i]);
    }
    if (isfill) {
      fillRect(x + border.length, y + border.length, w - border.length * 2, h - border.length * 2, border[border.length - 1]);
    }
  }

  public static void drawBoxInMenu(int x, int y, int w, int h, int[] border, boolean isfill, byte picID) {
    GetBottomBoxY = y + h;
    for (int i = border.length - 1; i >= 0; --i) {
      drawRoundRect(x + i, y + i, w - i * 2 - 1, h - i * 2 - 1, 2, 2, border[i]);
      drawLine(x + i + 1, y + i + 1, x + i + 1, y + i + 1, border[i]);
      drawLine(x - i + w - 2, y + i + 1, x - i + w - 2, y + i + 1, border[i]);
      drawLine(x + i + 1, y - i + h - 2, x + i + 1, y - i + h - 2, border[i]);
      drawLine(x - i + w - 2, y - i + h - 2, x - i + w - 2, y - i + h - 2, border[i]);
    }
    if (isfill) {
      drawRGB(DCanvas.gameG, picID, x + border.length, y + border.length, w - border.length * 2, h - border.length * 2);
    }
  }
}