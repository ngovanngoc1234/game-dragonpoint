package means;

import base.DCanvas;
import base.Macro;
import java.util.Vector;
import javax.microedition.lcdui.Font;
import javax.microedition.lcdui.Graphics;

public class DebugFrame {

  private static final boolean s_bln_open = false;
  private static DebugFrame s_instance = null;
  public static boolean s_blnFocused = false;
  private static boolean s_blnShowSeriaNum = true;
  private static boolean s_blnMsgLoopMode = true;
  private static boolean s_blnStopLog = false;
  private static short s_clipHeight;
  private static short s_clipWidth;
  private static short s_clipStartIndex;
  private static final int K_LOG_NUM_MAX = 500;
  private DebugFrame.MSG[] s_logTable = new DebugFrame.MSG[500];
  private static short s_msgTableSize = 0;
  private static short s_curTableIndex;
  private static boolean s_blnWrapped = false;
  private static int s_msgTotalNum = 0;
  public static final Font font = Font.getFont(0, 0, 8);
  public static final byte FONT_HEIGHT;
  public static final byte FONT_WIDTH;
  private static final int FONT_COLOR_DEFAULT = 16777215;
  private static final int FONT_COLOR_EXCEPTION = 16711680;
  public static final int FONT_COLOR_MSG_SEND = 16711680;
  public static final int FONT_COLOR_MSG_RECV = 65280;
  public static final int FONT_COLOR_MSG_NET_STATUS = 16777215;
  public static final int FONT_COLOR_MSG_SEPARATE = 65280;
  public static final int BG_STOP_LOG = 0;
  public static final int FONT_STOP_LOG = 16777215;
  public static final String TXT_STOP_LOG = "Đã dừng ghi Log, bấm phím 0 để bật/tắt";
  public static final String KEY_OPEN_CLOSE_LOG = "#**#";
  public static final String KEY_OPEN_CLOSE_LOG_RESET = "#*#*";
  public static String key_open_close_acc;
  public static final byte KEY_EMU_STAR = 0;
  public static final byte KEY_EMU_POUND = 1;
  public static final byte KEY_EMU_RESET = 2;
  public static final short KEY_EMU_AREA_SIZE = 50;
  public static final int[][] KEY_EMU_STAR_POUND;
  public static String DEBUG_LOG_EXCEPTION;

  static {
    FONT_HEIGHT = (byte) font.getHeight();
    FONT_WIDTH = (byte) font.stringWidth("聊");
    key_open_close_acc = "";
    KEY_EMU_STAR_POUND = new int[][] {
      {
        0,
        0,
        50,
        50
      },
      {
        Macro.SCREEN_WIDTH - 50,
        0,
        50,
        50
      },
      { (Macro.SCREEN_WIDTH - 50) / 2,
        0,
        50,
        50
      }
    };
    DEBUG_LOG_EXCEPTION = "";
  }

  private DebugFrame() {
    s_msgTableSize = 0;
    s_curTableIndex = 0;
    s_clipHeight = Macro.SCREEN_HEIGHT;
    s_clipWidth = Macro.SCREEN_WIDTH;
    s_clipStartIndex = 0;
    this.logIn("******Debug Log Start*****");
  }

  public static synchronized DebugFrame getInstance() {
    if (s_instance == null) {
      s_instance = new DebugFrame();
    }
    return s_instance;
  }

  private boolean isEmpty() {
    return ! s_blnWrapped && s_curTableIndex == 0;
  }

  public void logic() {
    int keyCode = DCanvas.getInstance().getKeyDown();
    if (DCanvas.getInstance().IsPointerDown(KEY_EMU_STAR_POUND[0][0], KEY_EMU_STAR_POUND[0][1], KEY_EMU_STAR_POUND[0][2], KEY_EMU_STAR_POUND[0][3])) {
      keyCode = 2048;
    } else if (DCanvas.getInstance().IsPointerDown(KEY_EMU_STAR_POUND[1][0], KEY_EMU_STAR_POUND[1][1], KEY_EMU_STAR_POUND[1][2], KEY_EMU_STAR_POUND[1][3])) {
      keyCode = 1024;
    } else if (DCanvas.getInstance().IsPointerDown(KEY_EMU_STAR_POUND[2][0], KEY_EMU_STAR_POUND[2][1], KEY_EMU_STAR_POUND[2][2], KEY_EMU_STAR_POUND[2][3])) {
      keyCode = 524288;
    }
    if (keyCode == 2048) {
      key_open_close_acc = key_open_close_acc + "*";
    } else if (keyCode == 1024) {
      key_open_close_acc = key_open_close_acc + "#";
    } else if (keyCode == 524288) {
      key_open_close_acc = "";
    }
    if (key_open_close_acc.equals("#**#")) {
      s_blnFocused = !s_blnFocused;
      key_open_close_acc = "";
    }
    if (s_blnFocused) {
      if (this.isEmpty()) {
        return;
      }
      if (!DCanvas.getInstance().isKeyDown(256) && !DCanvas.getInstance().isKeyDown(8192)) {
        if (!DCanvas.getInstance().isKeyDown(4) && !DCanvas.getInstance().isKeyDown(4096)) {
          if (!DCanvas.getInstance().isKeyDown(64) && !DCanvas.getInstance().isKeyDown(32768)) {
            if (!DCanvas.getInstance().isKeyDown(16) && !DCanvas.getInstance().isKeyDown(16384)) {
              if (DCanvas.getInstance().isKeyDown(32)) {
                this.clearAllMsg();
              } else if (DCanvas.getInstance().isKeyDown(1)) {
                s_blnStopLog = !s_blnStopLog;
              }
            } else {
              s_clipStartIndex = 0;
            }
          } else {
            s_clipStartIndex = (short)(s_curTableIndex - 1);
          }
        } else {--s_clipStartIndex;
          if (s_clipStartIndex < 0) {
            s_clipStartIndex = (short)(s_msgTableSize - 1);
          }
        }
      } else {++s_clipStartIndex;
        if (s_clipStartIndex >= s_msgTableSize) {
          s_clipStartIndex = 0;
        }
      }
    }
  }

  private void clearAllMsg() {
    for (int i = 1; i < 500; ++i) {
      if (this.s_logTable[i] != null) {
        this.s_logTable[i] = null;
      }
    }
    s_clipStartIndex = 0;
    s_msgTableSize = 1;
    s_msgTotalNum = 1;
    s_curTableIndex = 1;
    s_blnWrapped = false;
  }

  public void logIn(String s) {
    //System.out.print(s);
    // System.out.print("\n");
    //this.logIn(s, 16777215);
  }

  public void logInException(String s) {
    DEBUG_LOG_EXCEPTION = s;
    this.logIn(s, 16711680);
  }

  public void logIn(String s, int color) {}

  public void logOut(Graphics g) {
    if (s_blnFocused) {
      this.logOutBG(g);
      int lineHeightAdded = 0;
      byte lineNumAdded = 0;
      byte lineHeight = FONT_HEIGHT;
      byte lineInterval = 3;
      int posX = 0;
      for (short tmpLineIndex = s_clipStartIndex; tmpLineIndex < s_msgTableSize && lineHeightAdded < s_clipHeight; ++tmpLineIndex) {
        String[] tmp = wrapString(this.s_logTable[tmpLineIndex].getMsgInfo(), s_clipWidth);
        int color = this.s_logTable[tmpLineIndex].getMsgColor();
        if (color > 0 && color <= 16777215) {
          g.setColor(color);
        } else {
          g.setColor(16777215);
        }
        int posY = lineNumAdded * (lineHeight + lineInterval);
        for (int i = 0; i < tmp.length; ++i) {
          g.drawString(tmp[i], posX, posY, 20);
          posY += lineHeight + lineInterval;
        }
        lineNumAdded = (byte)(lineNumAdded + tmp.length);
        lineHeightAdded += tmp.length * (lineHeight + lineInterval);
      }
      if (s_blnStopLog) {
        g.setClip(0, Macro.SCREEN_HEIGHT - 20, Macro.SCREEN_WIDTH, 20);
        g.setColor(0);
        g.fillRect(0, Macro.SCREEN_HEIGHT - 20, Macro.SCREEN_WIDTH, 20);
        g.setColor(16777215);
        g.drawString("Đã dừng ghi Log, bấm phím 0 để bật/tắt", 0, Macro.SCREEN_HEIGHT - 20, 0);
      }
    }
  }

  public void logOutBG(Graphics g) {
    if (s_blnFocused) {
      g.setClip(0, 0, s_clipWidth, s_clipHeight);
      g.setColor(255);
      g.fillRect(0, 0, s_clipWidth, s_clipHeight);
    }
  }

  public static String[] wrapString(String _str, int _maxWidth) {
    if (_str == null) {
      return null;
    } else {
      short _index = (short) _str.indexOf("\n");
      if (_index == -1 && font.stringWidth(_str) <= _maxWidth) {
        return new String[] {
          _str
        };
      } else {
        String ss = _str;
        Vector _vector = new Vector();
        for (int j1 = 1; j1 <= ss.length(); ++j1) {
          _index = (short) ss.indexOf("\n");
          String s3;
          if (_index != -1 && font.stringWidth(ss.substring(0, _index)) <= _maxWidth) {
            s3 = ss.substring(0, _index);
            _vector.addElement(s3);
            ss = ss.substring(_index + 1);
            j1 = 0;
          } else if (font.stringWidth(ss.substring(0, j1)) > _maxWidth) {
            s3 = ss.substring(0, j1 - 1);
            _vector.addElement(s3);
            ss = ss.substring(j1 - 1);
            j1 = 0;
          }
        }
        if (ss.length() > 0) {
          _vector.addElement(ss);
        }
        String[] drawString = new String[_vector.size()];
        for (int ii = 0; ii < _vector.size(); ++ii) {
          drawString[ii] = (String) _vector.elementAt(ii);
        }
        return drawString;
      }
    }
  }

  class MSG {

    private String msgInfo;
    private int color;

    public MSG(String info, int c) {
      this.msgInfo = info;
      this.color = c;
    }

    public void setMsgInfo(String info) {
      this.msgInfo = info;
    }

    public void setMsgColor(int c) {
      this.color = c;
    }

    public String getMsgInfo() {
      return this.msgInfo;
    }

    public int getMsgColor() {
      return this.color;
    }
  }
}