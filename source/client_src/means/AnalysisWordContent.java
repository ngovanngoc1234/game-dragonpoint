package means;

import javax.microedition.lcdui.Graphics;
import base.Macro;
import java.util.Vector;

public class AnalysisWordContent {

  private final int[] INTSCOLOR = {
    97530,
    969327,
    15737441,
    14257966
  };
  private Vector _vector = null;
  private byte bytLineNum;
  public short shtLenght;

  public AnalysisWordContent() {}

  public void analysisChatContent(String _info, final int _color, final int _w) {
    this.layout(_info, _color, _w, false);
  }

  /** Mo ta nhiem vu: doan chu mau (#Sn...#E) chay lien trong cau, khong ep xuong dong. */
  public void analysisChatContent1(String _info, final int _color, final int _w) {
    this.layout(_info, _color, _w, false);
  }

  // ---- chia dong: doan mau -> tu -> dong; ngat o khoang trang, tu dai hon dong moi cat theo ky tu ----
  private int lineX;            // vi tri x hien tai tren dong
  private int lineIndex;        // so thu tu dong hien tai
  private boolean lineHasItem;  // dong hien tai da co doan nao
  private StringBuffer run = new StringBuffer();
  private int runX;
  private int runColor;
  private int maxW;

  private void layout(String info, int color, int w, boolean colorOnNewLine) {
    this._vector = new Vector(1, 1);
    this.bytLineNum = 0;
    this.lineX = 0;
    this.lineIndex = 0;
    this.lineHasItem = false;
    this.run.setLength(0);
    this.maxW = w < 8 ? 8 : w;
    if (info == null) info = "";
    int n = info.length();
    int i = 0;
    while (i < n) {
      int s = info.indexOf("#S", i);
      this.flow(info.substring(i, s < 0 ? n : s), color);
      if (s < 0) break;
      int ci = s + 2;
      int c = 1;
      if (ci < n && info.charAt(ci) >= '0' && info.charAt(ci) <= '9') {
        c = info.charAt(ci) - '0';
        ++ci;
      }
      if (c < 1 || c > this.INTSCOLOR.length) c = 1;
      int e = info.indexOf("#E", ci);
      int ns = info.indexOf("#S", ci);
      int stop;
      int next;
      if (e < 0 || (ns >= 0 && ns < e)) {
        stop = ns < 0 ? n : ns;
        next = stop;
      } else {
        stop = e;
        next = e + 2;
      }
      if (colorOnNewLine && this.lineX > 0) this.newLine();
      // chi them khoang trang hai ben khi chu ke ben chua co (tranh 2 dau cach)
      String pre = s > 0 && info.charAt(s - 1) > ' ' ? " " : "";
      String post = next < n && info.charAt(next) > ' ' && ",.!?:;)".indexOf(info.charAt(next)) < 0 ? " " : "";
      this.flow(pre + info.substring(ci, stop).trim() + post, this.INTSCOLOR[c - 1]);
      i = next;
    }
    this.flush();
    this.shtLenght = (short)(this.bytLineNum + 1);
  }

  /** Dat chu cung mau vao dong; ky tu xuong dong thi xuong dong. */
  private void flow(String t, int color) {
    if (t.length() == 0) return;
    if (color != this.runColor) this.flush();
    this.runColor = color;
    int n = t.length();
    int i = 0;
    while (i < n) {
      char ch = t.charAt(i);
      if (ch == '\n') {
        this.newLine();
        this.runColor = color;
        ++i;
        continue;
      }
      // mot "tu": cac ky tu khong phai khoang trang, kem khoang trang theo sau
      int we = i;
      while (we < n && t.charAt(we) != ' ' && t.charAt(we) != '\n') ++we;
      int te = we;
      while (te < n && t.charAt(te) == ' ') ++te;
      String word = t.substring(i, we);
      String tail = t.substring(we, te);
      int ww = Macro.font.stringWidth(word);
      if (this.lineX > 0 && this.lineX + ww > this.maxW) {
        this.newLine();
        this.runColor = color;
      }
      if (ww > this.maxW) {
        // tu dai hon ca dong: cat theo ky tu
        for (int k = 0; k < word.length(); ++k) {
          int cw = Macro.font.charWidth(word.charAt(k));
          if (this.lineX > 0 && this.lineX + cw > this.maxW) {
            this.newLine();
            this.runColor = color;
          }
          this.put(String.valueOf(word.charAt(k)), cw);
        }
      } else {
        this.put(word, ww);
      }
      // khoang trang o dau dong thi bo (khong thut le)
      if (tail.length() > 0 && (this.lineX > 0 || word.length() > 0)) this.put(tail, Macro.font.stringWidth(tail));
      i = te;
    }
  }

  private void put(String s, int w) {
    if (this.run.length() == 0) this.runX = this.lineX;
    this.run.append(s);
    this.lineX += w;
  }

  /** Ghi doan dang gom thanh mot ChatContent. */
  private void flush() {
    if (this.run.length() == 0) return;
    this.emit(this.run.toString());
    this.run.setLength(0);
  }

  private void emit(String s) {
    ChatContent cc = new ChatContent();
    cc.type = 1;
    cc.character = s;
    cc.fontColor = this.runColor;
    if (!this.lineHasItem && this.lineIndex > 0) {
      cc.mY = 1;
      cc.mX = 0;
      ++this.bytLineNum;
    } else {
      cc.mY = 0;
      cc.mX = this.runX;
    }
    this.lineHasItem = true;
    this._vector.addElement(cc);
  }

  private void newLine() {
    this.flush();
    if (!this.lineHasItem) {
      this.runX = 0;
      this.emit("");   // dong trong van chiem mot dong
    }
    ++this.lineIndex;
    this.lineX = 0;
    this.lineHasItem = false;
  }

  public String[] wenZi() {
    if (this.bytLineNum != 0) {
      final String[] returnStr = new String[this.bytLineNum + 1];
      returnStr[0] = "";
      final int size = this._vector.size();
      int j = 0;
      for (byte i = 0; i < size; ++i) {
        final ChatContent _cc = (ChatContent) this._vector.elementAt(i);
        if (_cc.mY == 1) {++j;
          if (_cc.character != null) {
            returnStr[j] = _cc.character;
          }
        } else if (_cc.character != null) {
          returnStr[j] = String.valueOf(returnStr[j]) + _cc.character;
        }
      }
      return returnStr;
    }
    final String[] returnStr = {
      ""
    };
    final int size = this._vector.size();
    final String[] oneLineStr = new String[size];
    for (byte i = 0; i < size; ++i) {
      final ChatContent _cc = (ChatContent) this._vector.elementAt(i);
      oneLineStr[i] = _cc.character;
      if (oneLineStr[i] != null) {
        final String[] array = returnStr;
        final int n = 0;
        array[n] = String.valueOf(array[n]) + oneLineStr[i];
      }
    }
    return returnStr;
  }

  public void drawString(final Graphics g, final int _x, int _y) {
    for (byte i = 0; i < this._vector.size(); ++i) {
      final ChatContent _cc = (ChatContent) this._vector.elementAt(i);
      if (_cc.fontColor == -1) {
        _cc.fontColor = 16708840;
      }
      g.setColor(_cc.fontColor);
      if (i != 0 && _cc.mY == 1) {
        _y += Macro.FONTHEIGHT;
      }
      g.drawString(_cc.character, _x + _cc.mX, _y, 20);
    }
  }

  public void drawContent(final Graphics g, final int _x, int _y, final short _move, final byte _maxh) {
    if (this._vector.size() > _maxh) {
      for (int i = 0; i < _maxh; ++i) {
        final ChatContent _cc = (ChatContent) this._vector.elementAt(i + _move);
        if (_cc.fontColor == -1) {
          _cc.fontColor = 16642234;
        }
        g.setColor(_cc.fontColor);
        if (i != 0 && _cc.mY == 1) {
          _y += Macro.FONTHEIGHT;
        }
        g.drawString(_cc.character, _x + _cc.mX, _y, 20);
      }
    } else {
      for (byte j = 0; j < this._vector.size(); ++j) {
        final ChatContent _cc = (ChatContent) this._vector.elementAt(j);
        if (_cc.fontColor == -1) {
          _cc.fontColor = 16642234;
        }
        g.setColor(_cc.fontColor);
        if (j != 0 && _cc.mY == 1) {
          _y += Macro.FONTHEIGHT;
        }
        g.drawString(_cc.character, _x + _cc.mX, _y, 20);
      }
    }
  }

  public void drawWord(final Graphics g, final int _x, final int _y, final int maxH) {

    StringManager.drawColorWordPage(g, this._vector, _x, _y, maxH, this.bytLineNum, 20);
  }
}
