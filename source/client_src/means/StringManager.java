package means;

import base.DCanvas;
import base.Macro;
import common.DrawBase;
import common.LayoutStyle;
import face.GameUI;
import java.util.Vector;
import javax.microedition.lcdui.Font;
import javax.microedition.lcdui.Graphics;
import model.ORPMe;
import model.ORole;

public class StringManager {

  static String strBase;
  static short[] shtLine;
  private static String[] str;
  public static int totalPage = 1;
  public static int cutPage = 0;
  public static int onePageRow;
  public static QSprite[] sprArraw = null;
  public static boolean blnPageSeleted = true;
  private static int getWrodWidth;

  public static short getNewLineW() {
    return (short)(Macro.SCREEN_WIDTH - 24);
  }

  /**
   * Ngat dong theo do rong, uu tien ngat o khoang trang (khong cat giua tu tieng Viet).
   * Giu nguyen noi dung: noi cac dong lai (them lai '\n') duoc dung chuoi goc.
   */
  public static String[] wenZi(String _str, int _maxWidth) {
    if (_str == null) return null;
    java.util.Vector out = new java.util.Vector();
    int n = _str.length();
    int start = 0;
    if (_maxWidth < 8) _maxWidth = 8;
    while (start < n) {
      int nl = _str.indexOf('\n', start);
      int pend = nl < 0 ? n : nl;
      if (pend == start) {
        out.addElement("");
      }
      int ls = start;
      while (ls < pend) {
        int e = ls;
        int w = 0;
        int lastBreak = -1;
        while (e < pend) {
          int cw = Macro.font.charWidth(_str.charAt(e));
          if (w + cw > _maxWidth && e > ls) break;
          w += cw;
          if (_str.charAt(e) == ' ') lastBreak = e + 1;
          e++;
        }
        if (e >= pend) {
          out.addElement(_str.substring(ls, pend));
          break;
        }
        int cut = lastBreak > ls ? lastBreak : e;
        out.addElement(_str.substring(ls, cut));
        ls = cut;
      }
      if (nl < 0) break;
      start = nl + 1;
    }
    String[] r = new String[out.size()];
    out.copyInto(r);
    return r;
  }

  public static String[] wenZiOld(String _str, int _maxWidth) {
    if (_str == null) {
      return null;
    } else {
      strBase = _str;
      short _strLength = (short) strBase.length();
      short _start = 0;
      byte _chatNum = (byte)(_maxWidth / Macro.FONTW + 1);
      shtLine = new short[_strLength / _chatNum + 1];
      short _end = (short)(_start + _chatNum);
      byte _step = 0;
      while (true) {
        while (_end >= _strLength || _end < 0) {
          short _s = _strLength;
          if (Macro.font.stringWidth(strBase.substring(_start, _strLength)) > _maxWidth) {
            for (_s = _strLength; _s >= _start; --_s) {
              if (Macro.font.stringWidth(strBase.substring(_start, _s)) <= _maxWidth) {
                _s = _s;
                break;
              }
            }
          }
          _s = addPoint(_s);
          if (_s == _strLength) {
            for (int k = 0; k < shtLine.length; ++k) {
              if (shtLine[k] == 0) {
                short[] _temp = shtLine;
                shtLine = new short[k];
                System.arraycopy(_temp, 0, shtLine, 0, k);
                break;
              }
            }
            String[] returnStr = new String[shtLine.length];
            _s = 0;
            for (int k = 0; k < shtLine.length; ++k) {
              returnStr[k] = strBase.substring(_s, shtLine[k]);
              if (returnStr[k].endsWith("\n")) {
                returnStr[k] = returnStr[k].substring(0, returnStr[k].length() - 1);
              }
              _s = shtLine[k];
            }
            strBase = null;
            shtLine = null;
            return returnStr;
          }
          _start = _s;
        }
        if (Macro.font.stringWidth(strBase.substring(_start, _end)) <= _maxWidth) {
          if (_step == 2) {
            _step = 0;
            _start = addPoint(_end);
            _end = (short)(_start + _chatNum);
            if (_end >= _strLength) {
              _end = (short)(_strLength - 1);
            }
          } else {
            if (_step == 0) {
              _step = 1;
            }++_end;
          }
        } else if (_step == 1) {--_end;
          _step = 0;
          _start = addPoint(_end);
          _end = (short)(_start + _chatNum);
          if (_end >= _strLength) {
            _end = (short)(_strLength - 1);
          }
        } else {
          if (_step == 0) {
            _step = 2;
          }--_end;
        }
      }
    }
  }

  private static short addPoint(short _p) {
    int i;
    for (i = shtLine.length - 1; i >= 0 && shtLine[i] == 0; --i) {}
    short _start = 0;
    if (i != -1) {
      _start = shtLine[i];
    }
    short l = (short) strBase.substring(_start, _p).indexOf("\n");
    if (l != -1) {
      if (l == 0) {
        if (i != -1) {
          if (shtLine[i] != 0) {
            if (strBase.substring(shtLine[i] - 1, shtLine[i]).equals("\n")) {
              pushLinePoint((short)(_start + l + 1));
              return (short)(_start + l + 1);
            }++shtLine[i];
          }
        } else {++shtLine[0];
        }
      } else {
        pushLinePoint((short)(_start + l + 1));
      }
      return (short)(_start + l + 1);
    } else {
      pushLinePoint(_p);
      return _p;
    }
  }

  private static void pushLinePoint(short _p) {
    for (int i = 0; i < shtLine.length; ++i) {
      if (shtLine[i] == 0) {
        shtLine[i] = _p;
        return;
      }
    }
    short[] _temp = shtLine;
    shtLine = new short[_temp.length + 1];
    System.arraycopy(_temp, 0, shtLine, 0, _temp.length);
    shtLine[shtLine.length - 1] = _p;
  }

  public static void drawWordMove(Graphics g, String _str, int _x, int _y, int _showmaxW, int _showmaxH, int textcolour, int _modi) {
    if (_str != null) {
      str = wenZi(_str, _showmaxW);
      drawWordMove(g, str, _x, _y, _showmaxH, textcolour, _modi);
    }
  }

  public static void drawWordMove(Graphics g, String[] _str, int _textx, int _texty, int _showmaxH, int textcolour, int _modi) {
    if (_str != null) {
      int posX = _textx;
      int posY = _texty;
      if (_str.length * Macro.FONTHEIGHT > _showmaxH) {
        posY = _texty + _showmaxH - (int)(DCanvas.frameCountMove % (long)(_str.length * Macro.FONTHEIGHT + _showmaxH));
      }
      DrawBase.setClip(_textx, _texty, Macro.SCREEN_WIDTH, _showmaxH + 4);
      for (byte i = 0; i < _str.length; ++i) {
        DrawBase.drawString(_str[i], posX, posY + i * Macro.FONTHEIGHT, textcolour, _modi);
      }
      DrawBase.setClip(0, 0, Macro.SCREEN_WIDTH, Macro.SCREEN_HEIGHT);
    }
  }

  public static void draWordMove(Graphics g, String[] _str, int _textx, int _texty, int _showmaxH, int textcolour, int _modi) {
    if (_str != null) {
      int posX = _textx;
      int posY = _texty;
      if (_str.length * Macro.FONTHEIGHT > _showmaxH && DCanvas.frameCountMove % (long)(_str.length * Macro.FONTHEIGHT) >= (long)(_str.length * Macro.FONTHEIGHT >> 4)) {
        posY = _texty - (int)(DCanvas.frameCountMove % (long)(_str.length * Macro.FONTHEIGHT));
        if (posY < -(_str.length * Macro.FONTHEIGHT)) {
          posY = _showmaxH;
        }
      }
      DrawBase.setClip(_textx, _texty, Macro.SCREEN_WIDTH, _showmaxH + 4);
      for (byte i = 0; i < _str.length; ++i) {
        DrawBase.drawString(_str[i], posX, posY + i * Macro.FONTHEIGHT, textcolour, _modi);
      }
      DrawBase.setClip(0, 0, Macro.SCREEN_WIDTH, Macro.SCREEN_HEIGHT);
    }
  }

  public static void drawColorWordMove(Graphics g, Vector vContent, int _textx, int _texty, int _showmaxH, byte row, int _modi) {
    if (vContent != null) {
      int posX = _textx;
      int posY = _texty;
      if (row * Macro.FONTHEIGHT > _showmaxH) {
        posY = _texty + _showmaxH - (int)(DCanvas.frameCountMove % (long)(row * Macro.FONTHEIGHT + _showmaxH));
      }
      DrawBase.setClip(_textx, _texty, Macro.SCREEN_WIDTH, _showmaxH + 4);
      int _y = 0;
      for (byte i = 0; i < vContent.size(); ++i) {
        ChatContent _cc = (ChatContent) vContent.elementAt(i);
        g.setColor(_cc.fontColor);
        if (i != 0 && _cc.mY == 1) {
          _y += Macro.FONTHEIGHT;
        }
        DrawBase.drawString(_cc.character, posX + _cc.mX, posY + _y, _cc.fontColor, _modi);
      }
      DrawBase.setClip(0, 0, Macro.SCREEN_WIDTH, Macro.SCREEN_HEIGHT);
    }
  }

  public static void drawColorWordPage(Graphics g, Vector vContent, int _textx, int _texty, int _showmaxH, byte row, int _modi) {
    if (vContent != null) {
      int posX = _textx;
      int posY = _texty;
      int maxH = _showmaxH;
      int arrawH = Macro.FONTHEIGHT;
      int i;
      if (row * Macro.FONTHEIGHT > _showmaxH) {
        posY -= cutPage * onePageRow * Macro.FONTHEIGHT;
        maxH -= arrawH;
        onePageRow = maxH / Macro.FONTHEIGHT;
        if (row % onePageRow == 0) {
          totalPage = row / onePageRow - 1;
        } else {
          totalPage = row / onePageRow;
        }
        if (sprArraw == null) {
          sprArraw = new QSprite[2];
          for (i = 0; i < sprArraw.length; ++i) {
            sprArraw[i] = ImageManager.loadSpriteById(1, ImageManager.EncodespriteId("tab", String.valueOf(i)), "tab", "tab", "ui");
          }
        }
        if (blnPageSeleted) {
          LayoutStyle.getInstance().drawChooseFrame(DCanvas.gameG, (Macro.SCREEN_WIDTH >> 1) - 15, _texty + _showmaxH - 10, Macro.FONTHEIGHT + 12, Macro.FONTHEIGHT - 5);
        }
        GameUI.getInstance().drawMoneyNum(g, cutPage + 1, (Macro.SCREEN_WIDTH >> 1) - 2, _texty + _showmaxH - 8);
        DCanvas.getInstance().drawSpriteFram(g, sprArraw[0], 0, 4, (Macro.SCREEN_WIDTH >> 1) - 20, _texty + _showmaxH - 4);
        DCanvas.getInstance().drawSpriteFram(g, sprArraw[1], -1, 6, (Macro.SCREEN_WIDTH >> 1) + 20, _texty + _showmaxH - 4);
      }
      DrawBase.setClip(_textx, _texty, Macro.SCREEN_WIDTH, maxH);
      i = 0;
      int nc = 0;
      for (i = 0; i < vContent.size(); ++i) {
        ChatContent _cc = (ChatContent) vContent.elementAt(i);
        g.setColor(_cc.fontColor);
        if (i != 0 && _cc.mY == 1) {
          nc += Macro.FONTHEIGHT;
        }
        DrawBase.drawString(_cc.character, posX + _cc.mX, posY + nc, _cc.fontColor, _modi);
      }
      DrawBase.setClip(0, 0, Macro.SCREEN_WIDTH, Macro.SCREEN_HEIGHT);
    }
  }

  public static void resetWordMoveTimer() {
    DCanvas.frameCountMove = 0L;
  }

  public static void drawWordRightToLeft(String str, int _textx, int _texty, int LineW, int _textcolour, int anchor, boolean _move) {
    if (str != null) {
      _textcolour = common.UiSkin.ink(_textcolour);
      getWrodWidth = Macro.font.stringWidth(str);
      int posX = _textx;
      if (getWrodWidth > LineW && _move) {
        posX = _textx + LineW - (int)(DCanvas.frameCountMove % (long)(getWrodWidth + LineW));
      }
      DrawBase.setClip(_textx, _texty, LineW, Macro.FONTHEIGHT);
      if (anchor == 0) {
        DrawBase.drawString(str, posX + (LineW >> 1), _texty, _textcolour, 17);
      } else if (anchor == 1) {
        DrawBase.drawString(str, posX, _texty, _textcolour, 20);
      } else if (anchor == 2) {
        DrawBase.setClip(0, 0, Macro.SCREEN_WIDTH, Macro.SCREEN_HEIGHT);
        DrawBase.setClip(_textx - LineW, _texty, LineW, Macro.FONTHEIGHT);
        DrawBase.drawString(str, posX, _texty, _textcolour, 24);
      }
      DrawBase.setClip(0, 0, Macro.SCREEN_WIDTH, Macro.SCREEN_HEIGHT);
    }
  }

  public static void drawShadowWord(Graphics g, String _str, int _x, int _y, int _frc, int _bgc, int _mode) {
    Font oldFont = g.getFont();
    int oldgrayscale = g.getGrayScale();
    g.setFont(Macro.font);
    g.setColor(_bgc);
    g.drawString(_str, _x, _y, _mode);
    g.setColor(_bgc);
    g.drawString(_str, _x + 1, _y, _mode);
    g.setColor(_frc);
    g.drawString(_str, _x - 1, _y - 1, _mode);
    g.setFont(oldFont);
    g.setGrayScale(oldgrayscale);
  }

  public static void drawMarginateString(Graphics paramGraphics, int paramInt1, String paramString, int paramInt2, int paramInt3, int _mode) {
    int i1 = paramGraphics.getColor();
    paramGraphics.setColor(paramInt1);
    paramGraphics.drawString(paramString, paramInt2, paramInt3 - 1, _mode);
    paramGraphics.drawString(paramString, paramInt2, paramInt3 + 1, _mode);
    paramGraphics.drawString(paramString, paramInt2 - 1, paramInt3, _mode);
    paramGraphics.drawString(paramString, paramInt2 - 1, paramInt3 - 1, _mode);
    paramGraphics.drawString(paramString, paramInt2 - 1, paramInt3 + 1, _mode);
    paramGraphics.drawString(paramString, paramInt2 + 1, paramInt3, _mode);
    paramGraphics.drawString(paramString, paramInt2 + 1, paramInt3 - 1, _mode);
    paramGraphics.drawString(paramString, paramInt2 + 1, paramInt3 + 1, _mode);
    paramGraphics.setColor(i1);
    paramGraphics.drawString(paramString, paramInt2, paramInt3, _mode);
  }

  public static void drawMarginateString2(final Graphics graphics, final int color, final int color2, final String s, final int n, final int n2, final int n3) {
    graphics.setColor(color);
    graphics.drawString(s, n, n2 - 1, n3);
    graphics.drawString(s, n, n2 + 1, n3);
    graphics.drawString(s, n - 1, n2, n3);
    graphics.drawString(s, n - 1, n2 - 1, n3);
    graphics.drawString(s, n - 1, n2 + 1, n3);
    graphics.drawString(s, n + 1, n2, n3);
    graphics.drawString(s, n + 1, n2 - 1, n3);
    graphics.drawString(s, n + 1, n2 + 1, n3);
    graphics.setColor(color2);
    graphics.drawString(s, n, n2, n3);
  }

  public static String displaceNpcTalk(String _str) {
    String _tempstr = _str;
    if (_str == null) {
      return "";
    } else {
      String _endstr = "";
      Vector _vector = new Vector();
      for (int i = 1; i <= _tempstr.length(); ++i) {
        short _place = (short) _tempstr.indexOf("#");
        if (_place != -1) {
          String _str0 = _tempstr.substring(0, _place);
          _vector.addElement(_str0);
          if (_place + 3 > _tempstr.length()) {
            // ma ngan o cuoi chuoi (vd "#E"): giu phan con lai tu dau "#", khong them lai doan truoc no
            // (truoc day ca doan truoc "#" bi noi 2 lan -> mo ta nhiem vu lap chu)
            _tempstr = _tempstr.substring(_place);
            break;
          }
          String _str1 = _tempstr.substring(_place, _place + 3);
          if (_str1.equals("#NC")) {
            _str1 = ORPMe.ME.strNickName;
          } else if (_str1.equals("#ZY")) {
            _str1 = ORole.getOccName(ORPMe.ME.bytOccupation);
          } else if (_str1.equals("#ZZ")) {
            _str1 = ORPMe.ME.bytCountry == 1 ? "Truyền Nhân Rồng": "Ác Ma";
          } else if (_str1.equals("#HH")) {
            _str1 = "\n";
          }
          _vector.addElement(_str1);
          _tempstr = _tempstr.substring(_place + 3);
          i = 0;
        }
      }
      if (_tempstr.length() > 0) {
        _vector.addElement(_tempstr);
      }
      if (_vector.size() > 0) {
        for (byte i = 0; i < _vector.size(); ++i) {
          _endstr = _endstr + (String) _vector.elementAt(i);
        }
      }
      return _endstr;
    }
  }

  public static void drawPropName(Graphics g, String[] _str, int _xx, int _yy, int _color) {
    try {
      String _tempStr = "";
      byte _byteindex = 0;
      for (byte i = 0; i < _str.length; ++i) {
        String _temp = _str[i];
        int _x = _xx;
        int _y = _yy + i * Macro.FONTHEIGHT;
        for (byte j = 0; j < _temp.length(); ++j) {
          int _x0 = _temp.indexOf("$");
          if (_x0 != -1) {
            if (_byteindex == 0) {++_byteindex;
              _tempStr = _temp.substring(0, _x0);
              g.setColor(0);
              g.drawString(_tempStr, _x, _y, 20);
              _temp = _temp.substring(_x0 + 1);
              _x += Macro.font.stringWidth(_tempStr);
              if (!_temp.equals("")) {--i;
              }--j;
            } else {
              g.setColor(_color);
              _tempStr = _temp.substring(0, _x0);
              g.drawString(_tempStr, _x, _y, 20);
              _x += Macro.font.stringWidth(_tempStr);
              g.setColor(0);
              _tempStr = _temp.substring(_x0 + 1);
              g.drawString(_tempStr, _x, _y, 20);
              _x += Macro.font.stringWidth(_tempStr); ++i;
              j = (byte)(j + 100);
            }
          } else {
            g.setColor(0);
            g.drawString(_temp, _x, _y, 20);
            _x += Macro.font.stringWidth(_temp);
            j = (byte)(j + 100);
          }
        }
      }
    } catch(Exception var13) {
      var13.printStackTrace();
    }
  }

  public static int getStringWidth(Graphics g, String message) {
    if (message == null) {
      return 0;
    } else {
      int result = 0;
      for (int i = 0; i < message.length(); ++i) {
        int fontW = g.getFont().charWidth(message.charAt(i));
        result += fontW;
      }
      return result;
    }
  }

  public static Vector spit(String src, String sp) {
    Vector v = new Vector();
    String s = src;
    for (String s2 = ""; s.indexOf(sp) != -1; s2 = "") {
      s2 = s.substring(0, s.indexOf(sp));
      s = s.substring(s.indexOf(sp) + sp.length());
      v.addElement(s2);
    }
    v.addElement(s);
    return v;
  }
}