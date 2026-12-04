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
  private int intWidht = 0;
  private int intChatX = 0;
  private boolean blnNewLine;
  private byte bytLineNum;
  public short shtLenght;

  public AnalysisWordContent() {}

  public void analysisChatContent(String _info, final int _color, final int _w) {
    this.shtLenght = 0;
    this.blnNewLine = false;
    this.bytLineNum = 0;
    this.intChatX = this.intWidht = 0;
    int _contentIndex = -1;
    this._vector = new Vector(1, 1);
    for (int i = 0; i < _info.length(); ++i) {
      int _indexs = _info.indexOf("#S");
      if (_indexs != -1) {
        if (_indexs != 0) {
          String _temp0 = _info.substring(0, _indexs);
          int _index = _temp0.indexOf("\n");
          if (_index == -1) {
            this.intWidht = Macro.font.stringWidth(_temp0);
            this.addWordSection(this.intWidht, _w, _color, _temp0, false);
          } else {
            String _tempT = _temp0.substring(0, _index);
            intWidht += Macro.font.stringWidth(_tempT);
            this.addWordSection(this.intWidht, _w, _color, _tempT, true);
            this.blnNewLine = true;
            this.intWidht = 0;
            _info = _info.substring(_index + 1);
            i = -1;
            continue;
          }

        }++_contentIndex;
        String _aa = _info.substring(_indexs + 2, _indexs + 3);
        int _bb = 1;
        try {
          _bb = Integer.parseInt(_aa);
        } catch(Exception e) {
          _bb = 1;
        }
        if ((_bb < 0) || (_bb > (this.INTSCOLOR.length + 1))) {
          _bb = 1;
        }
        final int _tempcolor = this.INTSCOLOR[_bb - 1];
        _info = _info.substring(_indexs + 3);
        int _indexe0 = _info.indexOf("#E");
        int _nextindex = _info.indexOf("#S");
        boolean isEnd = false;
        if (_indexe0 == -1) {
          if (_nextindex != -1) {
            _indexe0 = _nextindex;
          } else {
            _indexe0 = _info.length();
            isEnd = true;
          }
        } else if ((_indexe0 != -1) && (_nextindex != -1) && (_indexe0 > _nextindex)) {
          _indexe0 = _nextindex;
        }
        String _temp2 = _info.substring(0, _indexe0);
        this.intWidht += Macro.font.stringWidth(" " + _temp2 + " ");
        this.addWordSection(this.intWidht, _w, _tempcolor, " " + _temp2 + " ", false);
        if (isEnd) {
          _info = _info.substring(_indexe0);
        } else {
          _info = _info.substring(_indexe0 + 2);
        }
        i = -1;
      } else {
        int _index2 = _info.indexOf("\n");
        if (_index2 == -1) {
          int test = Macro.font.stringWidth(_info);
          this.intWidht += test;
          this.addWordSection(this.intWidht, _w, _color, _info, false);
          _info = "";
        } else {
          String _tempT2 = _info.substring(0, _index2);
          this.intWidht += Macro.font.stringWidth(_tempT2);
          this.addWordSection(this.intWidht, _w, _color, _tempT2, true);
          this.blnNewLine = true;
          this.intWidht = 0;
          _info = _info.substring(_index2 + 1);
          i = -1;
        }
      }
    }
    //this.a();
  }

  private void addWordSection(final int _w, final int _mw, final int _color, String _s, final boolean _bln) {
    ChatContent _cc = null;
    final int _lenght = _w - Macro.font.stringWidth(_s);
    if (_w > _mw) {
      int _tempw = _mw - _lenght;
      int _index = 0;
      int _index2 = 0;
      if (_tempw != 0 || (_w / _mw) >= 1) {
        for (int j1 = 1; j1 <= _s.length(); ++j1) {
          _index2 = 0;
          final int _temp = Macro.font.stringWidth(_s.substring(0, j1));
          if (_temp > _tempw) {
            final String s3 = _s.substring(0, j1 - 1);
            _cc = new ChatContent();
            _cc.type = 1;
            _cc.character = s3;
            _cc.fontColor = _color;
            if (this.blnNewLine) {
              _cc.mY = 1;
              this.blnNewLine = false;
            } else {
              _cc.mY = (_bln ? 1 : ((_index == 0) ? 0 : 1));
            }
            if (_cc.mY == 1) {} else {
              _cc.mX = this.intChatX;
              this.intChatX += Macro.font.stringWidth(s3);
            }
            if (_cc.mY == 1) {++this.bytLineNum;
            }
            this._vector.addElement(_cc);
            _s = _s.substring(j1 - 1);
            _tempw = _mw;
            j1 = 0; ++_index;
            _index2 = -1;
          }
        }
        if (_index2 == 0) {
          _cc = new ChatContent();
          _cc.type = 1;
          _cc.character = _s;
          _cc.fontColor = _color;
          if (this.blnNewLine) {
            _cc.mY = 1;
            this.blnNewLine = false;
          } else {
            _cc.mY = (_bln ? 1 : ((_index == 0) ? 0 : 1));
          }
          if (_cc.mY == 1) {
            _cc.mX = 0; ++this.shtLenght;
            final int stringWidth2 = Macro.font.stringWidth(_s);
            this.intWidht = stringWidth2;
            this.intChatX = stringWidth2;
          } else {
            _cc.mX = 0;
            this.intChatX += Macro.font.stringWidth(_s);
          }
          if (_cc.mY == 1) {++this.bytLineNum;
          }
          this._vector.addElement(_cc);
        }
      } else {
        _cc = new ChatContent();
        _cc.type = 1;
        _cc.character = _s;
        _cc.fontColor = _color;
        _cc.mY = 1;
        if (_cc.mY == 1) {
          _cc.mX = 0; ++this.shtLenght;
          final int stringWidth3 = Macro.font.stringWidth(_s);
          this.intWidht = stringWidth3;
          this.intChatX = stringWidth3;
        } else {
          _cc.mX = this.intChatX;
          this.intChatX += Macro.font.stringWidth(_s);
        }
        if (_cc.mY == 1) {++this.bytLineNum;
        }
        this._vector.addElement(_cc);
      }
    } else {
      _cc = new ChatContent();
      _cc.type = 1;
      _cc.character = _s;
      _cc.fontColor = _color;
      if (this.blnNewLine) {
        _cc.mY = 1;
        this.blnNewLine = false;
      } else {
        _cc.mY = (_bln ? 1 : 0);
      }
      if (_cc.mY == 1) {
        _cc.mX = 0; ++this.shtLenght;
        final int stringWidth4 = Macro.font.stringWidth(_s);
        this.intWidht = stringWidth4;
        this.intChatX = stringWidth4;
      } else {
        _cc.mX = this.intChatX;
        this.intChatX += Macro.font.stringWidth(_s);
      }

      if (_cc.mY == 1) {
        this.bytLineNum = (byte)(this.bytLineNum + 1);
      }
      this._vector.addElement(_cc);
    }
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

  ////////////////////////
  public void analysisChatContent1(String _info, final int _color, final int _w) {

    shtLenght = 0;
    blnNewLine = false;
    bytLineNum = 0;
    intChatX = intWidht = 0;
    int _contentIndex = -1;
    _vector = new Vector(1, 1);

    for (int i = 0; i < _info.length(); ++i) {
      int _indexs = _info.indexOf("#S");
      int FirstWidth = 0;
      if (_indexs != -1) {

        if (_indexs != 0) {
          String _temp0 = _info.substring(0, _indexs);
          int _index = _temp0.indexOf("\n");
          if (_index == -1) {
            FirstWidth += Macro.font.stringWidth(_temp0);
            this.intWidht = Macro.font.stringWidth(_temp0);
            this.addWordSection1(this.intWidht, _w, _color, _temp0, false);
          } else {
            String _tempT = _temp0.substring(0, _index);
            intWidht += Macro.font.stringWidth(_tempT);
            this.addWordSection1(this.intWidht, _w, _color, _tempT, true);
            this.blnNewLine = true;
            this.intWidht = 0;
            _info = _info.substring(_index + 1);
            i = -1;
            continue;
          }

        }++_contentIndex;
        String _aa = _info.substring(_indexs + 2, _indexs + 3);
        int _bb = 1;
        try {
          _bb = Integer.parseInt(_aa);
        } catch(Exception e) {
          _bb = 1;
        }
        if ((_bb < 0) || (_bb > (this.INTSCOLOR.length + 1))) {
          _bb = 1;
        }
        final int _tempcolor = this.INTSCOLOR[_bb - 1];
        _info = _info.substring(_indexs + 3);
        int _indexe0 = _info.indexOf("#E");
        int _nextindex = _info.indexOf("#S");
        boolean isEnd = false;
        if (_indexe0 == -1) {
          if (_nextindex != -1) {
            _indexe0 = _nextindex;
          } else {
            _indexe0 = _info.length();
            isEnd = true;
          }
        } else if ((_indexe0 != -1) && (_nextindex != -1) && (_indexe0 > _nextindex)) {
          _indexe0 = _nextindex;
        }
        String _temp2 = _info.substring(0, _indexe0);
        this.intWidht += Macro.font.stringWidth(" " + _temp2 + " ");
        //Check Here
        FirstWidth += Macro.font.stringWidth(" " + _temp2 + " ");
        this.addWordSection1(this.intWidht, _w, _tempcolor, " " + _temp2 + " ", true);
        //End
        if (isEnd) {
          _info = _info.substring(_indexe0);
        } else {
          _info = _info.substring(_indexe0 + 2);
        }
        i = -1;
      } else {
        int _index2 = _info.indexOf("\n");
        if (_index2 == -1) {
          int test = Macro.font.stringWidth(_info);
          this.intWidht += test;
          this.addWordSection1(this.intWidht, _w, _color, _info, false);
          _info = "";
        } else {
          String _tempT2 = _info.substring(0, _index2);
          this.intWidht += Macro.font.stringWidth(_tempT2);
          this.addWordSection1(this.intWidht, _w, _color, _tempT2, true);
          this.blnNewLine = true;
          this.intWidht = 0;
          _info = _info.substring(_index2 + 1);
          i = -1;
        }
      }
    }
    //this.a();
  }

  private void addWordSection1(final int _w, final int _mw, final int _color, String _s, final boolean _bln) {

    ChatContent _cc = null;
    final int _lenght = _w - Macro.font.stringWidth(_s);
    if (_w > _mw) {
      int _tempw = _mw - _lenght;
      int _index = 0;
      int _index2 = 0;
      if (_tempw != 0 || (_w / _mw) >= 1) {
        for (int j1 = 1; j1 <= _s.length(); ++j1) {
          _index2 = 0;
          final int _temp = Macro.font.stringWidth(_s.substring(0, j1));
          if (_temp > _tempw) {
            final String s3 = _s.substring(0, j1 - 1);
            _cc = new ChatContent();
            _cc.type = 1;
            _cc.character = s3;
            _cc.fontColor = _color;
            if (this.blnNewLine) {
              _cc.mY = 1;
              this.blnNewLine = false;
            } else {
              _cc.mY = (_bln ? 1 : ((_index == 0) ? 0 : 1));
            }
            if (_cc.mY == 1) {
              _cc.mX = 0; ++this.shtLenght;
              final int stringWidth2 = Macro.font.stringWidth(_s);
              this.intWidht = stringWidth2;
              this.intChatX = stringWidth2;
            } else {
              _cc.mX = this.intChatX;
              this.intChatX += Macro.font.stringWidth(s3);
            }
            if (_cc.mY == 1) {++this.bytLineNum;
            }
            this._vector.addElement(_cc);
            _s = _s.substring(j1 - 1);
            _tempw = _mw;
            j1 = 0; ++_index;
            _index2 = -1;
          }
        }
        if (_index2 == 0) {
          _cc = new ChatContent();
          _cc.type = 1;
          _cc.character = _s;
          _cc.fontColor = _color;
          if (this.blnNewLine) {
            _cc.mY = 1;
            this.blnNewLine = false;
          } else {
            _cc.mY = (_bln ? 1 : ((_index == 0) ? 0 : 1));
          }
          if (_cc.mY == 1) {
            _cc.mX = 0; ++this.shtLenght;
            final int stringWidth2 = Macro.font.stringWidth(_s);
            this.intWidht = stringWidth2;
            this.intChatX = stringWidth2;
          } else {
            _cc.mX = 0;
            this.intChatX += Macro.font.stringWidth(_s);
          }
          if (_cc.mY == 1) {++this.bytLineNum;
          }
          this._vector.addElement(_cc);
        }
      } else {
        _cc = new ChatContent();
        _cc.type = 1;
        _cc.character = _s;
        _cc.fontColor = _color;
        _cc.mY = 1;
        if (_cc.mY == 1) {
          _cc.mX = 0; ++this.shtLenght;
          final int stringWidth3 = Macro.font.stringWidth(_s);
          this.intWidht = stringWidth3;
          this.intChatX = stringWidth3;
        } else {
          _cc.mX = this.intChatX;
          this.intChatX += Macro.font.stringWidth(_s);
        }
        if (_cc.mY == 1) {++this.bytLineNum;
        }
        this._vector.addElement(_cc);
      }
    } else {
      _cc = new ChatContent();
      _cc.type = 1;
      _cc.character = _s;
      _cc.fontColor = _color;
      if (this.blnNewLine) {
        _cc.mY = 1;
        this.blnNewLine = false;
      } else {
        _cc.mY = (_bln ? 1 : 0);
      }
      if (_cc.mY == 1) {
        _cc.mX = 0; ++this.shtLenght;
        final int stringWidth4 = Macro.font.stringWidth(_s);
        this.intWidht = stringWidth4;
        this.intChatX = stringWidth4;
      } else {
        _cc.mX = this.intChatX;
        this.intChatX += Macro.font.stringWidth(_s);
      }

      if (_cc.mY == 1) {
        this.bytLineNum = (byte)(this.bytLineNum + 1);
      }
      this._vector.addElement(_cc);
    }
  }
}