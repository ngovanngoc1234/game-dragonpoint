package face;

import base.DCanvas;
import base.GameControl;
import base.Macro;
import base.Param;
import common.DrawBase;
import common.LayoutStyle;
import common.Pram;
import java.util.Hashtable;
import javax.microedition.lcdui.Graphics;
import means.DebugFrame;
import model.Map;
import model.ORPMe;
import network.NetParse;
import network.NetSend;
import common.IDefines;

public class SystemMenuUI implements UIbase {

  private static final byte PET_BAG_TYPE = 60;
  private short shtMainMenu_x;
  private short shtMainMenu_y;
  private short shtMainMenu_w;
  private short shtMainMenu_h;
  private short shtMainMenu_offx;
  private short shtMainMenu_offy;
  private short shtMainMenuItem_x;
  private short shtMainMenuItem_y;
  private short shtMainMenuItem_w;
  private short shtMainMenuItem_h;
  private short shtMainMenuitemHspace;
  private short shtMainMenuitemVspace;
  private byte bytHItemCol = 3;
  private byte bytVItemRow;
  private short shtMainTitle_x;
  private short shtMainTitle_y;
  private short shtMainTitle_w;
  private short shtMainTitle_h;
  private String strTitle;
  public boolean blnIsThis = false;
  public byte bytState;
  public String[] strOption;
  public byte bytOptionMove;
  private byte bytOptionRoll;
  private byte bytOldMove;
  public byte bytWordMaxH;
  public short[] shtOptionPlace;
  private short shtSystemWidth;
  private short shtSystemHeight;
  private byte[] bytButtonType;
  public static SystemMenuUI systemmenu = null;

  public static SystemMenuUI getInstance() {
    return systemmenu;
  }

  public SystemMenuUI() {
    systemmenu = this;
  }

  public void init() {
    this.bytButtonType = new byte[3];
    this.shtOptionPlace = new short[4];
    this.shtSystemWidth = Macro.SCREEN_WIDTH;
    this.shtSystemHeight = Macro.SCREEN_HEIGHT;
    this.bytWordMaxH = (byte)((this.shtSystemHeight - 55) / (Macro.FONTHEIGHT + 2) - 2);
  }

  public void isThis(boolean _type) {
    this.blnIsThis = _type;
  }

  public void clean() {
    systemmenu = null;
    GameUI.getInstance().setButton();
  }

  public void setState(byte _state) {
    DCanvas.getInstance().blnSpoolr = false;
    GameUI.getInstance().blnChatFace = false;
    this.strOption = null;
    DCanvas.getInstance().buttonLeftFlash = 0;
    DCanvas.getInstance().buttonRightFlash = 0;
    int i;
    switch (_state) {
    case -30:
      this.setTitle("Menu Tắt");
      this.setOption(Pram.STRING_MENU_LEFT_LIST);
      break;
    case -25:
      GameUI.getInstance().setNextMenu((byte) - 25, Pram.INGAME_MAINMENU_NETTEST);
      break;
    case -19:
      this.setTitle("Loại hình nạp");
      this.bytState = _state;
      int size = Param.getInstance().MALL_CHANNEL_VLIST.size();
      Pram.STRING_RECHARGE_TYPE = new String[size];
      for (i = 0; i < size; ++i) {
        Pram.STRING_RECHARGE_TYPE[i] = ((String[]) Param.getInstance().MALL_CHANNEL_VLIST.elementAt(i))[3];
      }
      this.setOption(Pram.STRING_RECHARGE_TYPE);
      break;
    case -18:
      this.setTitle(Pram.INGAME_POINT_RECHARGE);
      this.bytState = _state;
      this.setOption(Pram.STRING_RECHARGE_MENU);
      break;
    case -17:
      this.setTitle(Pram.INGAME_OTHER_SERVE);
      this.bytState = _state;
      this.setOption(Pram.STRING_SHOP_OTHER);
      break;
    case -16:
      this.setTitle(Pram.INGAME_MAINMENU_SHOP);
      this.bytState = _state;
      this.setOption(Pram.STRING_SHOP_OPTION);
      break;
    case -15:
      if (Param.getInstance().Main_List != null) {
        Param.getInstance().Main_Name = new String[Param.getInstance().Main_List.size()];
        for (i = 0; i < Param.getInstance().Main_Name.length; ++i) {
          Param.getInstance().Main_Name[i] = ((String[]) Param.getInstance().Main_List.elementAt(i))[1];
        }
        this.setOption(Param.getInstance().Main_Name);
        this.setTitle(Pram.INGAME_MAINMENU_RANGING);
      }
      break;
    case -14:
      GameControl.getInstance().delUIbase(4);
      Param.getInstance().vOptionPlace = null;
      GameUI.getInstance().openSmallMap();
      break;
    case -13:
      this.setTitle("Kỹ Năng");
      this.setOption(Pram.STRING_MENU_SKILL);
      break;
    case -12:
      this.setOption(Pram.STRING_SERVE_LIST);
      this.setTitle("Hỗ Trợ");
      break;
    case -9:
      this.setOption(Pram.STRING_MENU_EXIT);
      this.setTitle("Thoát");
      break;
    case -8:
      this.setOption(Pram.STRING_MENU_HELP);
      this.setTitle("Trợ giúp");
      break;
    case -6:
      Param.getInstance().packageBoxMaxNum = Param.getInstance().bytAccouterBag;
      GameUI.getInstance().setNextMenu((byte) 10, Pram.STRING_MENU_LIST[this.bytOptionMove]);
      DCanvas.getInstance().setNetLoad(true);
      NetSend.getInstance().sendFrameEquip((byte) 1, (byte) 0, 0);
      break;
    case -5:
      MenuUI.getInstance().cleanRankList();
      byte index = 0;
      if (GameUI.getInstance().bytMakeSkill != 0) {
        ++index;
      }
      int _oldnum = Pram.STRING_MENU_ROLE.length;
      String[] _str = new String[_oldnum + index];
      for (i = 0; i < _oldnum; ++i) {
        _str[i] = Pram.STRING_MENU_ROLE[i];
      }
      byte _num = 0;
      if (GameUI.getInstance().bytMakeSkill != 0) {
        _str[_num + _oldnum] = Pram.STRING_MENU_MAKE[GameUI.getInstance().bytMakeSkill - 1];
      }
      this.setOption(_str);
      this.setTitle(Pram.INGAME_MAINMENU_ROLE);
      break;
    case -4:
      this.setTitle("Trò Chuyện");
      this.setOption(Pram.STRING_MENU_TALK);
      break;
    case -1:
      this.setOption(Pram.STRING_MENU_GAM);
      this.setTitle(Pram.INGAME_MAINMENU_SOCIAL);
      break;
    case 0:
      this.setTitle("Menu Chính");
      this.setOption(Pram.STRING_MENU_LIST);
      break;
    case 33:
      Param.getInstance().packageBoxMaxNum = Param.getInstance().bytAccouterBag; //bytAccouterBag;
      GameUI.getInstance().setNextMenu((byte) 10, Pram.STRING_MENU_LIST[this.bytOptionMove]);
      DCanvas.getInstance().setNetLoad(true);
      NetSend.getInstance().sendFrameEquip((byte) 1, (byte) 0, 0);
      break;
    case 60:
      this.setOption(Pram.STRING_SETTING_KEY);
      this.setTitle("Cài Đặt");
    }
    this.bytOptionMove = this.bytOptionRoll = 0;
    this.bytState = _state;
  }

  private void setTitle(String str) {
    this.strTitle = str;
  }

  private void setOption(String[] _option) {
    if (_option != null) {
      this.strOption = _option;
      this.bytHItemCol = (byte)(-16 != this.bytState && this.bytState != -17 && this.bytState != -18 && this.bytState != -19 ? 3 : 1);
      this.bytVItemRow = (byte)(this.strOption.length / this.bytHItemCol + (this.strOption.length % this.bytHItemCol == 0 ? 0 : 1));
      this.shtMainMenuItem_w = (short)(Macro.font.stringWidth("5 " + _option[0]) + 5);
      this.shtMainMenuItem_h = (short)(Macro.FONTHEIGHT + 6);
      this.shtMainMenuitemHspace = 7;
      this.shtMainMenuitemVspace = 4;
      this.shtMainMenuItem_x = (short)((Macro.SCREEN_WIDTH - (this.shtMainMenuItem_w + this.shtMainMenuitemHspace) * this.bytHItemCol) / 2 + this.shtMainMenuitemHspace / 2);
      this.shtMainMenuItem_y = (short)((Macro.SCREEN_HEIGHT - (this.shtMainMenuItem_h + this.shtMainMenuitemVspace) * this.bytVItemRow) / 2);
      this.shtMainMenu_offx = 14;
      this.shtMainMenu_offy = 30;
      this.shtMainMenu_x = (short)(this.shtMainMenuItem_x - this.shtMainMenu_offx - (-16 != this.bytState && this.bytState != -17 && this.bytState != -18 && this.bytState != -19 ? 0 : (byte)(this.shtMainMenuItem_w >> 1)));
      if (this.shtMainMenu_x <= 0) {
        this.shtMainMenu_x = 0;
      }
      this.shtMainMenu_y = (short)(this.shtMainMenuItem_y - this.shtMainMenu_offy);
      this.shtMainMenu_w = (short)(this.shtSystemWidth - 2 * this.shtMainMenu_x);
      if (this.shtMainMenu_w > Macro.SCREEN_WIDTH - 10) {
        this.shtMainMenu_w = Macro.SCREEN_WIDTH;
      }
      this.shtMainMenu_h = (short)(this.shtSystemHeight - 2 * this.shtMainMenu_y);
      this.shtMainTitle_x = (short)(this.shtMainMenu_x + 50);
      this.shtMainTitle_y = (short)(this.shtMainMenu_y - 17);
      this.shtMainTitle_w = (short)(Macro.SCREEN_WIDTH - 2 * this.shtMainTitle_x);
      this.shtMainTitle_h = 27;
      if (common.UiSkin.enabled()) this.layoutModern();
      this.setButton(0, 0, 2);
    }
  }

  /**
   * Bo cuc moi: o chon rong theo chu dai nhat (khong theo be rong man hinh), toi da 3 cot, khung gon o giua.
   * Giu nguyen cac truong toa do de phan cham (setPointer) va nut Xac Nhan / Quay Lai dung vi tri.
   */
  private void layoutModern() {
    int fh = Macro.FONTHEIGHT;
    int maxW = 0;
    for (int i = 0; i < this.strOption.length; i++) {
      String n = i < Pram.strMenuNum.length ? Pram.strMenuNum[i] : "";
      maxW = Math.max(maxW, Macro.font.stringWidth(n + this.strOption[i]));
    }
    int cols = this.bytHItemCol;
    if (cols == 1 && this.strOption.length > 5) cols = 2;
    this.bytHItemCol = (byte) cols;
    this.bytVItemRow = (byte) ((this.strOption.length + cols - 1) / cols);
    int itemW = Math.max(fh * 5, Math.min(maxW + 30, Math.max(fh * 9, Macro.SCREEN_WIDTH / (cols + 1))));
    this.shtMainMenuItem_w = (short) itemW;
    this.shtMainMenuItem_h = (short) (fh + 12);
    this.shtMainMenuitemHspace = 10;
    this.shtMainMenuitemVspace = 8;
    int pad = 18;
    int titleH = fh + 16;
    int gridW = cols * (itemW + 10) - 10;
    int gridH = this.bytVItemRow * (this.shtMainMenuItem_h + 8) - 8;
    int w = Math.max(gridW, itemW * 2 + 24) + pad * 2;
    // kieu game dien thoai: cham 1 lan vao o la mo, dau X tren thanh tieu de de dong -> khong con hang nut duoi
    int h = titleH + 10 + gridH + 16;
    if (h > Macro.SCREEN_HEIGHT - 8) h = Macro.SCREEN_HEIGHT - 8;
    this.shtMainMenu_w = (short) w;
    this.shtMainMenu_h = (short) h;
    this.shtMainMenu_x = (short) ((Macro.SCREEN_WIDTH - w) / 2);
    this.shtMainMenu_y = (short) ((Macro.SCREEN_HEIGHT - h) / 2);
    this.shtMainMenuItem_x = (short) (this.shtMainMenu_x + (w - gridW) / 2);
    this.shtMainMenuItem_y = (short) (this.shtMainMenu_y + titleH + 10);
    this.shtMainTitle_x = (short) (this.shtMainMenu_x + 10);
    this.shtMainTitle_y = (short) (this.shtMainMenu_y + 6);
    this.shtMainTitle_w = (short) (w - 20);
    this.shtMainTitle_h = (short) (titleH - 4);
  }

  private void paintModern(Graphics g) {
    common.UiSkin.dim(110);
    common.UiSkin.panel(this.shtMainMenu_x, this.shtMainMenu_y, this.shtMainMenu_w, this.shtMainMenu_h);
    common.UiSkin.titlePlate(this.shtMainTitle_x, this.shtMainTitle_y, this.shtMainTitle_w, this.shtMainTitle_h, this.strTitle == null ? "" : this.strTitle);
    int iw = this.shtMainMenuItem_w, ih = this.shtMainMenuItem_h;
    for (int i = 0; i < this.bytVItemRow; ++i) {
      for (int j = 0; j < this.bytHItemCol; ++j) {
        int idx = i * this.bytHItemCol + j;
        if (idx > this.strOption.length - 1) continue;
        this.setMenuNotEnter(idx);
        boolean off = Param.is_test_color == 12632256;
        boolean sel = this.bytOptionMove == idx;
        int x = this.shtMainMenuItem_x + j * (iw + this.shtMainMenuitemHspace);
        int y = this.shtMainMenuItem_y + i * (ih + this.shtMainMenuitemVspace);
        // o chon: nen go toi, vien dong; dang chon = vien vang + nen sang
        common.UiSkin.vGradient(x, y, iw, ih, sel ? 0x6B4A22 : 0x2E2219, sel ? 0x3E2A14 : 0x1E1610);
        g.setColor(sel ? 0xF2C14E : 0x5C4129);
        g.drawRect(x, y, iw - 1, ih - 1);
        if (sel) {
          g.setColor(0xFFE29A);
          g.drawRect(x + 1, y + 1, iw - 3, ih - 3);
        }
        String num = idx < Pram.strMenuNum.length ? Pram.strMenuNum[idx] : "";
        int nx = x + 8;
        common.UiSkin.text(num.trim(), nx, y + (ih - Macro.FONTHEIGHT) / 2, sel ? 0xFFE29A : 0xB59A6E);
        int color = off ? 0x7D6F5E : (sel ? 0xFFFFFF : common.UiSkin.TEXT);
        int numW = Macro.font.stringWidth(num.trim()) + 6;
        common.UiSkin.centerText(this.strOption[idx], nx + numW, y, iw - numW - 14, ih, color);
      }
    }
    int[] c = closeRect();
    common.UiSkin.closeButton(c[0], c[1], c[2]);
  }

  /** O dau X (dong) o mep phai thanh tieu de: {x, y, canh}. */
  private int[] closeRect() {
    int cs = Math.max(14, this.shtMainTitle_h - 8);
    return new int[] { this.shtMainTitle_x + this.shtMainTitle_w - cs - 4, this.shtMainTitle_y + (this.shtMainTitle_h - cs) / 2, cs };
  }

  /** Quay lai / dong (nhu nut Quay Lai cu). */
  private void goBack() {
    DCanvas.getInstance().buttonRightFlash = 0;
    if (this.bytState == 0) {
      GameControl.getInstance().delUIbase(4);
      Param.getInstance().vOptionPlace = null;
    } else {
      this.keyMenuFee();
    }
  }

  /** Cham kieu dien thoai: dau X = dong, cham vao o = mo ngay. */
  private void setPointerModern() {
    int[] c = closeRect();
    if (DCanvas.getInstance().IsPointerDown(c[0] - 8, c[1] - 8, c[2] + 16, c[2] + 16)) {
      this.goBack();
      return;
    }
    int px = this.shtMainMenuItem_x, py = this.shtMainMenuItem_y;
    int cw = this.shtMainMenuItem_w + this.shtMainMenuitemHspace, rh = this.shtMainMenuItem_h + this.shtMainMenuitemVspace;
    if (DCanvas.getInstance().IsPointerDown(px, py, this.bytHItemCol * cw, this.bytVItemRow * rh)) {
      int col = (DCanvas.getInstance().CurPressedX - px) / cw;
      int row = (DCanvas.getInstance().CurPressedY - py) / rh;
      if (col < 0 || col >= this.bytHItemCol || row < 0) return;
      byte _move = (byte) (row * this.bytHItemCol + col);
      if (_move > this.strOption.length - 1) return;
      this.bytOptionMove = _move;
      this.keyAnswer(_move, this.bytOptionRoll, (byte) 0);
    }
  }

  private void setButton(int _type, int _leftword, int _rightword) {
    this.bytButtonType[0] = (byte) _type;
    this.bytButtonType[1] = (byte) _leftword;
    this.bytButtonType[2] = (byte) _rightword;
  }

  private void setMenuNotEnter(int num) {
    if (num < this.strOption.length) {
      Param.is_test_color = 49615;
    }
  }

  public void paint(Graphics g) {
    if (this.strOption != null && common.UiSkin.enabled()) {
      this.paintModern(g);
      return;
    }
    if (this.strOption != null) {
      DrawBase.drawBoxInMenu(this.shtMainMenu_x, this.shtMainMenu_y, this.shtMainMenu_w, this.shtMainMenu_h, new int[] {
          144473,
          3576780,
          144471,
          1132395,
          12310239,
          12310239,
          12310239,
          12310239
        },
        true, (byte) 3);
      LayoutStyle.getInstance().drawEarBox(g, "", 16762434, this.shtMainTitle_x, this.shtMainTitle_y, this.shtMainTitle_w, this.shtMainTitle_h);
      DrawBase.DrawString(this.strTitle, this.shtMainTitle_x, this.shtMainTitle_y, this.shtMainTitle_x + this.shtMainTitle_w / 2, this.shtMainTitle_y + this.shtMainTitle_h / 2 + 4, this.shtMainTitle_w, this.shtMainTitle_h, (short) 0, 16762434);
      int i;
      for (i = 0; i < 2; ++i) {
        DrawBase.drawBox(i == 0 ? this.shtMainMenu_x + 4 : this.shtMainMenu_x + this.shtMainMenu_w - this.shtMainMenuItem_w - 4, this.shtMainMenu_y + this.shtMainMenu_h - this.shtMainMenuItem_h - 4, this.shtMainMenuItem_w, this.shtMainMenuItem_h, new int[] {
            3890283,
            399655
          },
          true);
        DrawBase.drawString(i == 0 ? "Xác Nhận" : "Quay Lại", i == 0 ? this.shtMainMenu_x + 4 + this.shtMainMenuItem_w / 2 : this.shtMainMenu_x + this.shtMainMenu_w - (Macro.font.stringWidth("Về") + (this.shtMainMenuItem_w - Macro.font.stringWidth("Quay Lại")) / 2 + 3), this.shtMainMenu_y + this.shtMainMenu_h - this.shtMainMenuItem_h - 4 + (this.shtMainMenuItem_h - Macro.FONTHEIGHT) / 2, 8399402, 17);
      }
      for (i = 0; i < this.bytVItemRow; ++i) {
        for (int j = 0; j < this.bytHItemCol; ++j) {
          this.setMenuNotEnter(i * this.bytHItemCol + j);
          if (i * this.bytHItemCol + j <= this.strOption.length - 1) {
            DrawBase.drawBox(this.shtMainMenuItem_x + j * (this.shtMainMenuItem_w + this.shtMainMenuitemHspace), this.shtMainMenuItem_y + i * (this.shtMainMenuItem_h + this.shtMainMenuitemVspace), this.shtMainMenuItem_w, this.shtMainMenuItem_h, this.bytOptionMove == i * this.bytHItemCol + j ? new int[] {
                16777215,
                16618540
              } : new int[] {
                16777215,
                Param.is_test_color
              },
              true);
            String strConnect = Pram.strMenuNum[i * this.bytHItemCol + j] + this.strOption[i * this.bytHItemCol + j];
            DrawBase.DrawString(strConnect, this.shtMainMenuItem_x + j * (this.shtMainMenuItem_w + this.shtMainMenuitemHspace), this.shtMainMenuItem_y + i * (this.shtMainMenuItem_h + this.shtMainMenuitemVspace), this.shtMainMenuItem_x + j * (this.shtMainMenuItem_w + this.shtMainMenuitemHspace) + this.shtMainMenuItem_w / 2, this.shtMainMenuItem_y + i * (this.shtMainMenuItem_h + this.shtMainMenuitemVspace) + this.shtMainMenuItem_h / 2, this.shtMainMenuItem_w, this.shtMainMenuItem_h, (short) 0, this.bytOptionMove == i * this.bytHItemCol + j ? 16777215 : 7218);
          }
        }
      }
    }
  }

  public void logic(int time) {
    if (this.blnIsThis) {
      if (!DCanvas.getInstance().IsKeyRelease(65536) && !DCanvas.getInstance().IsKeyRelease(262144)) {
        if (!DCanvas.getInstance().isKeyDown(65536) && !DCanvas.getInstance().IsKeyRelease(262144)) {
          if (DCanvas.getInstance().IsKeyRelease(131072)) {
            DCanvas.getInstance().buttonRightFlash = 0;
            if (this.bytState == 0) {
              GameControl.getInstance().delUIbase(4);
              Param.getInstance().vOptionPlace = null;
            } else {
              this.keyMenuFee();
            }
          } else if (DCanvas.getInstance().isKeyDown(131072)) {
            DCanvas.getInstance().buttonRightFlash = 1;
          } else if (DCanvas.getInstance().isKeyDown(8192)) {
            this.keyDown();
          } else if (DCanvas.getInstance().isKeyDown(4096)) {
            this.keyUp();
          } else if (DCanvas.getInstance().isKeyDown(16384)) {
            this.keyLeft();
          } else if (DCanvas.getInstance().isKeyDown(32768)) {
            this.keyRight();
          } else {
            this.setCutKeys();
          }
        } else {
          DCanvas.getInstance().buttonLeftFlash = 1;
        }
      } else {
        DCanvas.getInstance().buttonLeftFlash = 0;
        this.keyAnswer(this.bytOptionMove, this.bytOptionRoll, (byte) 0);
      }
      if (DCanvas.getInstance().blnIsTouch && DCanvas.getInstance().blnPointerPressed) {
        if (DCanvas.getInstance().PointerDwonSoftKey_Left()) {
          DCanvas.getInstance().buttonLeftFlash = 0;
          this.keyAnswer(this.bytOptionMove, this.bytOptionRoll, (byte) 0);
        } else if (!DCanvas.getInstance().PointerDwonSoftKey_Right() && !DCanvas.getInstance().IsPointerDownOutSideFrame(this.shtMainMenu_x, this.shtMainMenu_y, this.shtMainMenu_w, this.shtMainMenu_h)) {
          this.setPointer();
        } else {
          DCanvas.getInstance().buttonRightFlash = 0;
          if (this.bytState == 0) {
            GameControl.getInstance().delUIbase(4);
            Param.getInstance().vOptionPlace = null;
          } else {
            this.keyMenuFee();
          }
        }
      }
    }
  }

  private void setCutKeys() {
    byte _move = DCanvas.getInstance().getFullKey();
    switch (this.bytState) {
    case -12:
      _move = this.setCutkey_menuList(_move);
    case -9:
    case -6:
    case -4:
    case -3:
    case 60:
    default:
      break;
    case -8:
      _move = this.setCutkey_menuList(_move);
      break;
    case -5:
      _move = this.setCutkey_menuList(_move);
      break;
    case -1:
      _move = this.setCutkey_menuList(_move);
      break;
    case 0:
      _move = this.setCutkey_menuList(_move);
    }
    if (_move >= 0 && _move < this.strOption.length) {
      this.bytOptionMove = _move;
      this.bytOptionRoll = 0;
      this.keyAnswer(_move, (byte) 0, (byte) 1);
    }
  }

  private byte setCutkey_menuList(byte _move) {
    switch (_move) {
    case 0:
    case 1:
    case 2:
    case 3:
    case 4:
    case 5:
    case 6:
    case 7:
    case 8:
    default:
      break;
    case 9:
      _move = 10;
      break;
    case 10:
      _move = 9;
      break;
    case 11:
      _move = 11;
    }
    return _move;
  }

  private void keyRight() {
    if (this.bytOptionMove < this.strOption.length - 1) {
      ++this.bytOptionMove;
    }
  }

  private void keyLeft() {
    if (this.bytOptionMove > 0) {
      --this.bytOptionMove;
    }
  }

  private void keyUp() {
    if (this.bytOptionMove / this.bytHItemCol > 0 && this.bytOptionMove > 0) {
      this.bytOptionMove -= this.bytHItemCol;
    }
  }

  private void keyDown() {
    if (this.bytOptionMove / this.bytHItemCol < this.bytVItemRow - 1 && this.bytOptionMove < this.strOption.length - 1) {
      this.bytOptionMove += this.bytHItemCol;
    }
  }

  public void setBackOldState() {
    if (Param.getInstance().vOptionPlace != null && !Param.getInstance().vOptionPlace.isEmpty()) {
      byte _size = (byte)(Param.getInstance().vOptionPlace.size() - 1);
      byte[] _optionplace = (byte[]) Param.getInstance().vOptionPlace.elementAt(_size);
      this.bytState = 0;
      this.setState(_optionplace[0]);
      if (_optionplace[3] == 1) {
        if (_optionplace[1] > this.bytWordMaxH - 1) {
          this.bytOptionMove = (byte)(this.bytWordMaxH - 1);
          this.bytOptionRoll = (byte)(_optionplace[1] - this.bytWordMaxH + 1);
        } else {
          this.bytOptionMove = _optionplace[1];
          this.bytOptionRoll = 0;
        }
      } else {
        this.bytOptionMove = _optionplace[1];
        this.bytOptionRoll = _optionplace[2];
      }
      Param.getInstance().vOptionPlace.removeElementAt(_size);
      if (Param.getInstance().vOptionPlace.isEmpty()) {
        Param.getInstance().vOptionPlace = null;
      }
    } else {
      GameControl.getInstance().delUIbase(4);
      Param.getInstance().vOptionPlace = null;
    }
  }

  private void keyAnswer(byte _move, byte _roll, byte _type) {
    GameUI.getInstance().setOldState(this.bytState, _move, _roll, _type);
    _move += _roll;
    switch (this.bytState) {
    case -30:
      this.keyMenuLeftList(_move);
      break;
    case -19:
      this.keyMenuShopChannelOption(_move);
      break;
    case -18:
      this.keyMenuShopRechargeOption(_move);
      break;
    case -17:
      this.keyMenuShopOtherOption(_move);
      break;
    case -16:
      this.keyMenuShopOption(_move);
      break;
    case -15:
      this.keyRankLise(_move);
      break;
    case -13:
      this.KeyMenuKill(_move);
      break;
    case -12:
      this.keyMenuServe(_move);
      break;
    case -9:
      this.keyMenuBeoff(_move);
    case -8:
    default:
      break;
    case -6:
      this.keyMenuProp(_move);
      break;
    case -5:
      this.keyMenuRole(_move);
      break;
    case -4:
      this.keyMenuTalk(_move);
      break;
    case -3:
      this.keyMenuFee();
      break;
    case -1:
      this.keyMeunGam(_move);
      break;
    case 0:
      this.keyMenuList(_move);
      break;
    case 60:
      this.keyMenuSetting(_move);
    }
  }

  private void keyMenuBeoff(byte _move) {
    if (this.strOption[_move].indexOf(Pram.STRING_MENU_EXIT[1]) != -1) {
      if (GameUI.getInstance().blnFight) {
        DCanvas.getInstance().addInformation("Trạng thái chiến đấu không thể rời khỏi trò chơi");
      } else {
        GameUI.getInstance().setDialog((byte) 14);
      }
    } else if (this.strOption[_move].indexOf(Pram.STRING_MENU_EXIT[0]) != -1) {
      if (GameUI.getInstance().blnFight) {
        DCanvas.getInstance().addInformation("Trạng thái chiến đấu không thể rời khỏi trò chơi");
      } else {
        Param.getInstance().intGMQuizTimer = 0;
        GameControl.getInstance().CreateState((byte) 7);
        DialogUI.getInstance().setDialog((byte) 10, DialogUI.LOAD_RESOURCE, (byte) 2);
        DCanvas.getInstance().setNetLoad(true);
        NetParse.getInstance().setInitLoadingPre();
        NetParse.getInstance().setInitLoading();
        NetSend.getInstance().sendReload();
      }
    }
    GameControl.getInstance().delUIbase(4);
  }

  private void keyMenuSetting(byte _move) {
    if (this.strOption[_move].indexOf(Pram.STRING_SETTING_KEY[0]) != -1) {
      GameUI.getInstance().setNextMenu((byte) - 81, this.strOption[_move]);
    } else if (this.strOption[_move].indexOf(Pram.STRING_SETTING_KEY[1]) != -1) {
      GameUI.getInstance().setNextMenu((byte) 60, this.strOption[_move]);
    }
  }

  private void keyMenuProp(byte _move) {
    Param.getInstance().bytPropBagType = 0;
    switch (_move) {
    case 0:
      Param.getInstance().packageBoxMaxNum = Param.getInstance().bytAccouterBag;
      GameUI.getInstance().setNextMenu((byte) 10, this.strOption[_move]);
      DCanvas.getInstance().setNetLoad(true);
      NetSend.getInstance().sendFrameEquip((byte) 1, (byte) 0, 0);
      break;
    case 1:
      Param.getInstance().packageBoxMaxNum = Param.getInstance().bytStuffBag;
      GameUI.getInstance().setNextMenu((byte) 37, this.strOption[_move]);
      DCanvas.getInstance().setNetLoad(true);
      NetSend.getInstance().sendFrameStuff((byte) 1, (byte) 0, 0);
      break;
    case 2:
      Param.getInstance().packageBoxMaxNum = Param.getInstance().bytLeechdomBag;
      GameUI.getInstance().setNextMenu((byte) 36, this.strOption[_move]);
      DCanvas.getInstance().setNetLoad(true);
      NetSend.getInstance().sendFrameLeechdom((byte) 1, (byte) 0, 0);
      break;
    case 3:
      Param.getInstance().packageBoxMaxNum = Param.getInstance().bytTaskBag;
      GameUI.getInstance().setNextMenu((byte) 38, this.strOption[_move]);
      DCanvas.getInstance().setNetLoad(true);
      NetSend.getInstance().sendFrameTaskprop((byte) 1, (byte) 0, 0);
      break;
    case 4:
      Param.getInstance().packageBoxMaxNum = Param.getInstance().bytEspecialBag;
      GameUI.getInstance().setNextMenu((byte) 39, this.strOption[_move]);
      DCanvas.getInstance().setNetLoad(true);
      NetSend.getInstance().sendFramePeculiar((byte) 1, (byte) 0, 0, -1, (byte) 0);
      break;
    case 5:
      Param.getInstance().packageBoxMaxNum = Param.getInstance().bytPetBag;
      GameUI.getInstance().setNextMenu((byte) 33, this.strOption[_move]);
      DCanvas.getInstance().setNetLoad(true);
      NetSend.getInstance().sendPetHandle((byte) 1, 0);
    }
  }

  private void keyMenuRole(byte _move) {
    if (_move >= Pram.STRING_MENU_ROLE.length) {
      DCanvas.getInstance().setNetLoad(true);
      NetSend.getInstance().sendAreaMapInfo(
          (byte) 3,
          GameUI.getInstance().shtMoveMapID,
          Map.getInstance().bytCurAreaMapClanType,
          0);
      GameControl.getInstance().CreateState((byte) 3);
      MenuUI.getInstance().setState((byte) -91, "Chọn NPC chế tạo");
      return;
    }
    if (this.strOption[_move].indexOf(Pram.STRING_MENU_ROLE[_move]) != -1) {
      switch (_move) {
      case 0:
        GameUI.getInstance().setNextMenu((byte) - 7, this.strOption[_move]);
        break;
      case 1:
        Param.getInstance().packageBoxMaxNum = Param.getInstance().bytAccouterBag;
        GameUI.getInstance().setNextMenu((byte) 10, Pram.STRING_MENU_ROLE[this.bytOptionMove]);
        DCanvas.getInstance().setNetLoad(true);
        NetSend.getInstance().sendFrameEquip((byte) 1, (byte) 0, 0);
        break;
      case 2:
        DCanvas.getInstance().setNetLoad(true);
        NetSend.getInstance().sendShopHandle((byte) 1);
        break;
      case 3:
        DCanvas.getInstance().setNetLoad(true);
        NetSend.getInstance().sendRankList((byte) 0, (byte) 0, (byte) 0, (byte) 0, (byte) 0);
      }
    }
  }

  private void keyMenuFee() {
    this.setBackOldState();
  }

  private void keyMenuServe(byte _move) {
    switch (_move) {
    case 0:
      GameControl.getInstance().delUIbase(4);
      GameControl.getInstance().CreateState((byte) 7);
      DialogUI.getInstance().setDialog((byte) 10, DialogUI.LOAD_RESOURCE, (byte) 2);
      DCanvas.getInstance().setNetLoad(true);
      NetParse.getInstance().setInitLoadingPre();
      NetParse.getInstance().setInitLoading();
      NetSend.getInstance().sendBreakAwayMap();
      break;
    case 1:
      this.keyMenuFee();
      int _time = (int)(System.currentTimeMillis() - (long) Param.getInstance().intGMQuizTimer);
      if (Param.getInstance().intGMQuizTimer != 0 && _time < 1800000) {
        int _temp = (1800000 - _time) / '\uea60';
        DCanvas.getInstance().addInformation(_temp + " thử lại sau vài phút");
      } else {
        FormDes.getInstance().showForm((byte) - 70);
      }
      break;
    case 2:
      GameUI.getInstance().setNextMenu((byte) - 84, this.strOption[_move]);
    }
  }

  private void keyMenuTalk(byte _move) {
    switch (_move) {
    case 0:
      GameControl.getInstance().delUIbase(4);
      FormDes.getInstance().showForm((byte) 40);
      break;
    case 1:
      GameUI.getInstance().setNextMenu((byte) 42, this.strOption[_move]);
      MenuUI.getInstance().blnSetChatNote = true;
      MenuUI.getInstance().setChatNote();
      GameUI.getInstance().blnChatFace = true;
      break;
    case 2:
      GameUI.getInstance().setNextMenu((byte) - 49, this.strOption[_move]);
    }
  }

  private void keyMeunGam(byte _move) {
    if (this.strOption[_move].indexOf(Pram.STRING_MENU_GAM[_move]) != -1) {
      switch (_move) {
      case 0:
        this.setState((byte) - 4);
        break;
      case 1:
        Param.getInstance().shtNoncePage = 1;
        GameUI.getInstance().setNextMenu((byte) - 31, this.strOption[_move]);
        break;
      case 2:
        GameUI.getInstance().setNextMenu((byte) 35, this.strOption[_move]);
        break;
      case 3:
        Param.getInstance().shtNoncePage = 1;
        GameUI.getInstance().setNextMenu((byte) - 48, this.strOption[_move]);
        break;
      case 4:
        DCanvas.getInstance().setNetLoad(true);
        NetSend.getInstance().sendMailList();
        GameUI.getInstance().setNextMenu((byte) - 36, this.strOption[_move]);
        break;
      case 5:
        GuildHub.openHub();
        break;
      case 6:
        Param.getInstance().shtNoncePage = 1;
        DCanvas.getInstance().setNetLoad(true);
        NetSend.getInstance().sendAskPartner((byte) 1);
        break;
      case 7:
        FormDes.getInstance().showForm((byte) 62);
        break;
      case 8:
      case 9:
      }
    }
  }

  private void keyMenuShopOption(byte _move) {
    if (this.strOption[_move].indexOf(Pram.STRING_SHOP_OPTION[_move]) != -1) {
      switch (_move) {
      case 0:
        DebugFrame.getInstance().logIn("8026打开商城：" + System.currentTimeMillis());
        if (Param.getInstance().hMallPackage != null) {
          DebugFrame.getInstance().logIn("packageasdsa ：" + Param.getInstance().hMallPackage);
          GameUI.getInstance().setNextMenu((byte) - 11, Pram.STRING_SHOP_OPTION[0]);
          MenuUI.getInstance().setInfoContent((Hashtable) Param.getInstance().hMallPackage.get(new Integer(0)), Param.getInstance().personalPackage.getCellBoxIndex());
          MenuUI.getInstance().setButton(1, 100, 2);
        } else {
          DCanvas.getInstance().addInformation("Không có vật phẩm bán");
        }
        break;
      case 1:
        DCanvas.getInstance().setNetLoad(true);
        NetSend.getInstance().sendRechargeList();
        break;
      case 2:
        this.setState((byte) - 17);
        break;
      case 3:
        this.keyMenuFee();
      }
    }
  }

  private void keyMenuShopOtherOption(byte _move) {
    if (this.strOption[_move].indexOf(Pram.STRING_SHOP_OTHER[_move]) != -1) {
      switch (_move) {
      case 0:
        GameUI.getInstance().setNextMenu((byte) - 15, this.strOption[_move]);
        break;
      case 1:
        Param.getInstance().shtNoncePage = 1;
        DCanvas.getInstance().setNetLoad(true);
        NetSend.getInstance().sendMailList();
        GameUI.getInstance().setNextMenu((byte) - 36, this.strOption[_move]);
        break;
      case 2:
        DCanvas.getInstance().setNetLoad(true);
        NetSend.getInstance().sendUpdatePacket((byte) 0, PET_BAG_TYPE);
        GameControl.getInstance().delUIbase(4);
        break;
      case 3:
        this.keyMenuFee();
      }
    }
  }

  private void keyMenuShopRechargeOption(byte _move) {
    if (this.strOption[_move].indexOf(Pram.STRING_RECHARGE_MENU[_move]) != -1) {
      switch (_move) {
      case 0:
        Param.getInstance().MALL_FOR_NAME = null;
        this.setState((byte) - 19);
        break;
      case 1:
        FormDes.getInstance().showForm((byte) - 23);
        break;
      case 2:
        DCanvas.getInstance().setNetLoad(true);
        NetSend.getInstance().sendMallSee((byte) 1);
        break;
      case 3:
        DCanvas.getInstance().setNetLoad(true);
        NetSend.getInstance().sendMallSee((byte) 2);
      }
    }
  }

  private void keyMenuShopChannelOption(byte _move) {
    if (this.strOption[_move].indexOf(Pram.STRING_RECHARGE_TYPE[_move]) != -1) {
      GameUI.getInstance().setNextMenu((byte) - 16, "" + _move);
    }
  }

  private void keyRankLise(byte _move) {
    if (this.strOption[_move].indexOf(Param.getInstance().Main_Name[_move]) != -1) {
      GameUI.getInstance().setNextMenu((byte) - 51, "" + _move);
    }
  }

  private void KeyMenuKill(byte _move) {
    if (this.strOption[_move].indexOf(Pram.STRING_MENU_SKILL[_move]) != -1) {
      switch (_move) {
      case 0:
        GameUI.getInstance().setNextMenu((byte) 61, "Kỹ Năng Chiến Đấu");
        break;
      case 1:
        GameUI.getInstance().setNextMenu((byte) 64, "Kỹ năng sinh tồn");
        break;
      }
    }
  }

  private void keyMenuList(byte _move) {
    switch (_move) {
    case 0:
      this.setState((byte) - 5);
      break;
    case 1:
      // Tran Thu: mo danh sach thu cung (truoc day bi tat, chuyen sang Tui do)
      GameUI.getInstance().setNextMenu((byte) 33, "Sủng vật");   // MenuUI so sanh dung chuoi nay de bat tab thu cung
      Param.getInstance().packageBoxMaxNum = Param.getInstance().bytPetBag;
      MenuUI.getInstance().setPetList();
      DCanvas.getInstance().setNetLoad(true);
      NetSend.getInstance().sendPetHandle((byte) 10, 0);
      break;
    case 2:
      this.setState((byte) - 6);
      break;
    case 3:
      this.setState((byte) - 1);
      break;
    case 4:
      this.setState((byte) - 16);
      break;
    case 5:
      this.setState((byte) - 14);
      break;
    case 6:
      GameUI.getInstance().setNextMenu((byte) 63, this.strOption[_move]);
      break;
    case 7:
      this.setState((byte) - 13);
      break;
    case 8:
      this.setState((byte) - 12);
      break;
    case 9:
      this.setState((byte) 60);
      break;
    case 10:
      this.setState((byte) - 9);
      break;
    case 11:
      EventHub.open();   // Hoat Dong: khieu chien boss, bang chien, huong dan su kien
      break;
    case 12:
    }
  }

  private void keyMenuLeftList(byte _move) {
    switch (_move) {
    case 0:
      DCanvas.getInstance().setNetLoad(true);
      NetSend.getInstance().sendRechargeList();
      break;
    case 1:
      GameUI.getInstance().setNextMenu((byte) - 15, this.strOption[_move]);
      break;
    case 2:
      GameUI.getInstance().setNextMenu((byte) 61, this.strOption[_move]);
      break;
    case 3:
      GameUI.getInstance().setNextMenu((byte) - 7, this.strOption[_move]);
      break;
    case 4:
      GameControl.getInstance().delUIbase(4);
      FormDes.getInstance().showForm((byte) 40);
      break;
    case 5:
      Param.getInstance().shtNoncePage = 1;
      GameUI.getInstance().setNextMenu((byte) - 31, this.strOption[_move]);
      break;
    case 6:
      GameUI.getInstance().setNextMenu((byte) 35, this.strOption[_move]);
      break;
    case 7:
      GuildHub.openHub();
      break;
    case 8:
      this.keyMenuFee();
      int _time = (int)(System.currentTimeMillis() - (long) Param.getInstance().intGMQuizTimer);
      if (Param.getInstance().intGMQuizTimer != 0 && _time < 1800000) {
        int _temp = (1800000 - _time) / '\uea60';
        DCanvas.getInstance().addInformation(_temp + " thử lại sau vài phút");
      } else {
        FormDes.getInstance().showForm((byte) - 70);
      }
      break;
    case 9:
      GameUI.getInstance().setNextMenu((byte) 60, this.strOption[_move]);
      break;
    case 10:
      GameControl.getInstance().delUIbase(4);
      GameControl.getInstance().CreateState((byte) 7);
      DialogUI.getInstance().setDialog((byte) 10, DialogUI.LOAD_RESOURCE, (byte) 2);
      DCanvas.getInstance().setNetLoad(true);
      NetParse.getInstance().setInitLoadingPre();
      NetParse.getInstance().setInitLoading();
      NetSend.getInstance().sendBreakAwayMap();
    }
  }

  private void setPointer() {
    if (this.strOption != null && common.UiSkin.enabled()) {
      this.setPointerModern();
      return;
    }
    if (this.strOption != null) {
      int pointer_x = this.shtMainMenuItem_x;
      int pointer_y = this.shtMainMenuItem_y;
      int pointer_w = this.bytHItemCol * (this.shtMainMenuItem_w + this.shtMainMenuitemHspace);
      int pointer_h = this.shtMainMenu_y + this.shtMainMenu_h - this.shtMainMenuItem_h - 14;
      int pointerSureX = this.shtMainMenu_x + 4;
      int pointerY = this.shtMainMenu_y + this.shtMainMenu_h - this.shtMainMenuItem_h - 4 - 5;
      int pointerW = this.shtMainMenuItem_w;
      int pointerH = this.shtMainMenuItem_h;
      int pointerBackX = this.shtMainMenu_x + this.shtMainMenu_w - this.shtMainMenuItem_w - 4;
      if (DCanvas.getInstance().CurPressedY < pointerY) {
        if (DCanvas.getInstance().IsPointerDown(pointer_x, pointer_y, pointer_w, pointer_h)) {
          byte index_col = (byte)((DCanvas.getInstance().CurPressedX - pointer_x) / (this.shtMainMenuItem_w + this.shtMainMenuitemHspace));
          byte index_row = (byte)((DCanvas.getInstance().CurPressedY - pointer_y) / (this.shtMainMenuItem_h + this.shtMainMenuitemVspace));
          byte _move = (byte)(index_row * this.bytHItemCol + index_col);
          if (_move > this.strOption.length - 1) {
            return;
          }
          if (this.bytOptionMove == _move) {
            this.keyAnswer(_move, this.bytOptionRoll, (byte) 0);
          } else {
            this.bytOptionMove = _move;
          }
        }
      } else {
        if (DCanvas.getInstance().IsPointerDown(pointerSureX, pointerY, pointerW, pointerH)) {
          DCanvas.getInstance().buttonLeftFlash = 1;
          DCanvas.getInstance().buttonLeftFlash = 0;
          this.keyAnswer(this.bytOptionMove, this.bytOptionRoll, (byte) 0);
        }
        if (DCanvas.getInstance().IsPointerDown(pointerBackX, pointerY, pointerW, pointerH)) {
          DCanvas.getInstance().buttonRightFlash = 0;
          if (this.bytState == 0) {
            GameControl.getInstance().delUIbase(4);
            Param.getInstance().vOptionPlace = null;
          } else {
            this.keyMenuFee();
          }
        }
      }
      if (DCanvas.getInstance().IsPointerDown(GameUI.getInstance().LeftDownX - 16, GameUI.getInstance().LeftDownY - 16, 32, 32) && this.bytState == 0) {
        GameControl.getInstance().delUIbase(4);
        Param.getInstance().vOptionPlace = null;
      }
    }
  }
}