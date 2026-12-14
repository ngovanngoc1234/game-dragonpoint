package face;

import base.DCanvas;
import base.GameControl;
import base.Macro;
import base.Param;
import common.DrawBase;
import common.IDefines;
import common.Pram;

import java.util.Hashtable;
import java.util.Vector;
import javax.microedition.lcdui.Graphics;
import means.ChatContent;
import means.DebugFrame;
import means.StringManager;
import model.MailObject;
import model.MakeObject;
import model.Map;
import model.ORPMe;
import model.ORPlayer;
import model.ORole;
import model.PackageObject;
import model.SkillObject;
import model.TaskObject;
import model.TeamObject;
import network.NetParse;
import network.NetSend;

public class HandleUI implements UIbase {

  public boolean blnIsThis = false;
  private final String STRING_CUE_SPACE = "Cự Ly Quá Xa!";
  private final String STRING_CUE_EMIT = "Yêu cầu";
  private final String STRING_CUE_EXCHANGE = "Giao Dịch";
  private final String STRING_CUE_MATCH = "Quyết Đấu";
  private final String STRING_CUE_INVITE = "đã được gửi đi!";
  private final String STRING_CUE_ABANDON = "Bạn có chắc muốn từ bỏ nhiệm vụ";
  private final String STRING_CUE_NO_ARM = "Không thể trang bị ";
  private final String STRING_CUE_NO_LV = "Cấp độ không đủ!";
  private final String STRING_CUE_NO_MAGIC = "Không thể sử dụng kỹ năng!";
  private final String STRING_CUE_BAG_FILL = "Hành trang đã đầy!";
  private final String STRING_CUE_UP_BAG0 = "Nâng cấp sẽ sử dụng ";
  private final String STRING_CUE_UP_BAG1 = " Xu, số ô túi trong ba lô sẽ tăng thêm 8 ô. Bạn có muốn nâng cấp không?";
  private final String STRING_CUE_MATERIAL_LACK = "Vật liệu không đủ!";
  private final String STRING_OPTION_EXCHANGE = "Giao Dịch";
  private final String STRING_CONFIRM_DIVE_EQUIP = "Bạn có chắc chắn muốn vứt bỏ";
  private final String STRING_MY_EMAIL = "Thư Của Tôi";
  public byte bytState;
  public short shtMove;
  public byte bytHandleMove;
  private byte bytHandleRoll;
  private byte bytHandleMaxH;
  public short[] shtOptionPlace;
  public short[] shtFramePlace;
  public String[] strHandleOption;
  private byte[] bytButtonType;
  private byte bytTemp;
  private final byte space = 5;
  public static HandleUI handle = null;
  public final int color_OdrawBox = 4631237;
  public final int color_OfillBox = 16777215;
  int _num1 = 0;
  int _num2 = 0;

  public static HandleUI getInstance() {
    if (handle == null) {
      new HandleUI();
    }
    return handle;
  }

  public HandleUI() {
    handle = this;
    this.bytHandleMaxH = Macro.bytMaxFullRow;
  }

  public void init() {
    this.bytHandleMove = 0;
    this.bytHandleRoll = 0;
    this.bytButtonType = new byte[3];
    this.shtOptionPlace = new short[3];
    this.shtFramePlace = new short[4];
  }

  public void clean() {
    handle = null;
    this.bytButtonType = null;
    this.shtOptionPlace = null;
    this.strHandleOption = null;
  }

  private void setButton(int _type, int _leftword, int _rightword) {
    this.bytButtonType[0] = (byte) _type;
    this.bytButtonType[1] = (byte) _leftword;
    this.bytButtonType[2] = (byte) _rightword;
  }

  public void setHandleOption(byte UIstate, byte _state, String[] _option) {
    this.bytTemp = UIstate;
    this.bytHandleMaxH = Macro.bytMaxFullRow;
    this.setTwoMenu(_option);
    this.bytState = _state;
    this.tableMode = _state == GuildHub.STATE_LIST;
    if (this.tableMode) this.layoutTable();
    if (_state != -3 && _state != -4) {
      if (_state == -1) {
        this.setButton(1, 100, 100);
      } else {
        this.setButton(1, 0, 2);
      }
    } else {
      this.setButton(0, 0, 2);
    }
  }

  private int laidSW, laidSH;

  public void paint(Graphics g) {
    // kich thuoc khung ve co the doi sau khi dat bo cuc (vd vua dong menu khung giua) -> dat lai cho giua man
    if (this.strHandleOption != null && (this.laidSW != Macro.SCREEN_WIDTH || this.laidSH != Macro.SCREEN_HEIGHT)) {
      if (this.tableMode) {
        this.layoutTable();
      } else {
        byte mh = this.bytHandleMaxH;
        this.setTwoMenu(this.strHandleOption);
        this.bytHandleMaxH = mh;
      }
    }
    this.drawTwoMenuRect(g);
    this.drawDetails(g);
    if (GameUI.getInstance() != null && GameUI.getInstance().bytDrawType == 1) {
      // menu Thao Tac tren ban do: giu 2 nut o hai goc man nhu khi xem ban do (khong nhay vao giua)
    } else if (this.tableMode) {
      DCanvas.anchorSoftkeys(this.tblX + this.tblW / 2, this.tblY + this.tblH - 14 - (Macro.FONTHEIGHT + 10));
    } else if (this.shtOptionPlace != null && this.shtOptionPlace.length >= 4) {
      short[] f = this.getFrameRect();
      if (common.UiSkin.enabled()) {
        // ban cam ung: cham thang vao dong la chon; bo 2 nut Xac Nhan / Tro Ve, chi them dau X nho o goc khung
        int cs = Macro.FONTHEIGHT + 2;
        int cx = f[0] + f[2] - cs / 2 - 2, cy = f[1] - cs / 2 + 2;
        common.UiSkin.softClose = true;
        common.UiSkin.closeButton(cx, cy, cs);
        common.UiSkin.softClose = false;
        DCanvas.softRect(true, 0, 0, 0, 0);
        DCanvas.softRect(false, cx - 8, cy - 8, cs + 16, cs + 16);
        return;
      }
      DCanvas.anchorSoftkeys(f[0] + f[2] / 2, f[1] + f[3] + 8);
    }
    DCanvas.getInstance().drawSoftkey(g, this.bytButtonType[0], this.bytButtonType[1], this.bytButtonType[2], this.blnIsThis);
  }

  public void isThis(boolean _type) {
    this.blnIsThis = _type;
  }

  public void sendPetPacket() {
    if (Param.petValue != null) {
      int[] var10000;
      if (Param.petValue[0][0] != 0 && Param.petValue[0][3] != 0) {++this._num1;
        if (this._num1 > 600) {
          var10000 = Param.petValue[0];
          var10000[1] -= 2;
          NetSend.getInstance().sendPetFeeding(Param.petValue[0][0], Param.petValue[0][1]);
          this._num1 = 0;
        }
      }
      if (Param.petValue[1][0] != 0 && Param.petValue[1][3] != 0) {++this._num2;
        if (this._num2 > 600) {
          var10000 = Param.petValue[1];
          var10000[1] -= 2;
          NetSend.getInstance().sendPetFeeding(Param.petValue[1][0], Param.petValue[1][1]);
          this._num2 = 0;
        }
      }
    }
  }

  public void logic(int time) {
    if (!DCanvas.getInstance().IsKeyRelease(65536) && !DCanvas.getInstance().IsKeyRelease(262144)) {
      if (!DCanvas.getInstance().isKeyDown(65536) && !DCanvas.getInstance().isKeyDown(262144)) {
        if (DCanvas.getInstance().IsKeyRelease(131072)) {
          DCanvas.getInstance().buttonRightFlash = 0;
          GameControl.getInstance().delUIbase(this.bytTemp);
        } else if (DCanvas.getInstance().isKeyDown(131072)) {
          DCanvas.getInstance().buttonRightFlash = 1;
        } else {
          byte _move;
          byte _length;
          if (DCanvas.getInstance().isKeyDown(8192)) {
            _move = (byte)(this.strHandleOption.length + 1);
            _length = (byte) this.strHandleOption.length;
            if (this.bytHandleMove < (_move < _length ? _move - 1 : _length - 1)) {++this.bytHandleMove;
            } else {
              this.bytHandleMove = (byte)(_move - 1); ++this.bytHandleRoll;
              if (this.bytHandleRoll >= _length - _move + 1) {
                this.bytHandleRoll = 0;
                this.bytHandleMove = 0;
              }
            }
          } else if (DCanvas.getInstance().isKeyDown(4096)) {
            _move = (byte)(this.strHandleOption.length + 1);
            _length = (byte) this.strHandleOption.length;
            if (this.bytHandleMove <= 0) {
              this.bytHandleMove = 0; --this.bytHandleRoll;
              if (this.bytHandleRoll < 0) {
                this.bytHandleRoll = (byte)(_move < _length ? _length - _move: 0);
                this.bytHandleMove = (byte)(_move < _length ? _move - 1 : _length - 1);
              }
            } else {--this.bytHandleMove;
            }
          } else {
            _move = DCanvas.getInstance().getShortcut(false);
            if (_move >= 0 && _move < this.strHandleOption.length) {
              DCanvas.getInstance().buttonLeftFlash = 0;
              if (_move > this.bytHandleMaxH) {
                this.bytHandleMove = (byte)(this.bytHandleMaxH - 1);
                this.bytHandleRoll = (byte)(_move - this.bytHandleMaxH);
              } else {
                this.bytHandleMove = _move;
                this.bytHandleRoll = 0;
              }
              this.keyAnswer(_move);
            }
          }
        }
      } else {
        DCanvas.getInstance().buttonLeftFlash = 1;
      }
    } else {
      DCanvas.getInstance().buttonLeftFlash = 0;
      this.keyAnswer((byte)(this.bytHandleMove + this.bytHandleRoll));
    }
    if (DCanvas.getInstance().blnIsTouch && DCanvas.getInstance().blnPointerPressed) {
      if (this.bytState == -1) {
        if (DCanvas.getInstance().IsPointerDown(0, Macro.SCREEN_HEIGHT - Macro.expRow_h - 27 - 26, 54, 24)) {
          DCanvas.getInstance().buttonLeftFlash = 0;
          this.keyAnswer((byte)(this.bytHandleMove + this.bytHandleRoll));
        } else if (DCanvas.getInstance().IsPointerDown(Macro.SCREEN_WIDTH - 54, Macro.SCREEN_HEIGHT - Macro.expRow_h - 27 - 26, 54, 24)) {
          DCanvas.getInstance().buttonRightFlash = 0;
          GameControl.getInstance().delUIbase(this.bytTemp);
        }
      }
      if (DCanvas.getInstance().PointerDwonSoftKey_Left()) {
        DCanvas.getInstance().buttonLeftFlash = 0;
        this.keyAnswer((byte)(this.bytHandleMove + this.bytHandleRoll));
      } else if (!DCanvas.getInstance().PointerDwonSoftKey_Right() && !DCanvas.getInstance().IsPointerDownOutSideFrame(this.shtFramePlace[0], this.shtFramePlace[1], this.shtFramePlace[2], this.shtFramePlace[3])) {
        this.setPointer();
      } else {
        DCanvas.getInstance().buttonRightFlash = 0;
        GameControl.getInstance().delUIbase(this.bytTemp);
      }
    }
  }

  private void keyAnswer(byte _move) {
    boolean isDelCurState = true;
    String _option = this.strHandleOption[_move];
    Param.getInstance().bytHandleMove = _move;
    StringBuffer sb;
    PackageObject po;
    int _index2;
    StringBuffer _sb;
    String _name;
    String _content;
    byte bytqlv;
    byte var10000;
    boolean canEquip;
    String _info;
    int _id;
    boolean ifLine;
    TeamObject _troopto;
    byte _move00;
    int i;
    byte index;
    short _statge;
    PackageObject lookPo;
    String _mname;
    Hashtable buyTable;
    String _title;
    int _color = 0;
    String _date;
    PackageObject _po;
    int _presentHole;
    boolean isDeal;
    String name;
    int _bitHolePrice;
    byte _menuLevel;
    FormDes var82;
    NetSend var83;
    DebugFrame.getInstance().logIn("this.bytState: " + this.bytState);
    switch (this.bytState) {
    case - 121 : case - 120 : GuildHub.onOption(this.bytState, _option, _move);
      break;
    case - 124 : case - 123 : case - 122 : EventHub.onOption(this.bytState, _option, _move);
      break;
    case - 127 : MenuUI.getInstance().getClass();
      if (_option.indexOf(MenuUI.STRING_OPTION_ACCEPT_TASK) != -1) {
        MenuUI.getInstance().sendTaskHandle((byte) 0, (byte) 0);
        GameControl.getInstance().delUIbase(3);
      }
      break;
    case - 113 : NetSend.getInstance().sendNpcMoveOption(this.bytHandleMove, this.bytHandleRoll, 0);
      break;
    case - 82 : if (_option.indexOf("Đổi Phím") != -1) {
        MenuUI.getInstance().setTwoRect("Đổi Phím", 16711680, (short) 1, (byte) 30, -1);
      } else if (_option.indexOf("Khôi Phục Mặc Định") != -1) {
        MenuUI.getInstance().setTwoRect("Khôi phục phím về mặc định của hệ thống?", 16711680, (short) 1, (byte) 1, -1);
      }
      break;
    case - 72 : case - 35 : MenuUI.getInstance().getClass();
      if (_option.indexOf(MenuUI.SHOP_MENU_BUY) != -1) {
        MenuUI.getInstance().buyShop();
      }
      _info = null;
      MenuUI.getInstance().getClass();
      if (_option.indexOf(MenuUI.SHOP_MENU_OPEN_SHOP) != -1) {
        if (Param.getInstance().hShopPackage != null && !Param.getInstance().hShopPackage.isEmpty()) {
          if (ORPMe.ME.blnStall) {
            _info = "Cửa hàng của bạn đã mở";
          } else {
            DCanvas.getInstance().setNetLoad(true);
            NetSend.getInstance().sendAddShopProp();
          }
        } else {
          _info = "Quầy hàng không có thương phẩm";
        }
      } else {
        MenuUI.getInstance().getClass();
        if (_option.indexOf(MenuUI.MENU_CLOSE_SHOP) != -1) {
          if (ORPMe.ME.blnStall) {
            GameUI.getInstance().setDialog((byte) 17);
          } else {
            _info = "Bạn chưa mở cửa hàng";
          }
        } else {
          MenuUI.getInstance().getClass();
          if (_option.indexOf(MenuUI.SHOP_MENU_UPDATE_SHOP_NAME) != -1) {
            FormDes.getInstance().showForm((byte) - 101);
          } else {
            MenuUI.getInstance().getClass();
            if (_option.indexOf(MenuUI.STRING_OPTION_SEE_KIND) != -1) {
              var10000 = MenuUI.getInstance().personalShopState;
              MenuUI.getInstance().getClass();
              int color;
              if (var10000 == 0) {
                _info = ((PackageObject) Param.getInstance().hShopPackage.get(new Integer(MenuUI.getInstance().personalShopSellPackage.getCellBoxIndex()))).strInfo;
                name = ((PackageObject) Param.getInstance().hShopPackage.get(new Integer(MenuUI.getInstance().personalShopSellPackage.getCellBoxIndex()))).strName;
                color = ((PackageObject) Param.getInstance().hShopPackage.get(new Integer(MenuUI.getInstance().personalShopSellPackage.getCellBoxIndex()))).intColor;
                if (_info.equals("")) {
                  GameUI.getInstance().getEquioAttribute(Param.getInstance().hShopPackage, MenuUI.getInstance().personalShopSellPackage.getCellBoxIndex());
                  new FullInfo(name, color, this.bytState);
                  FullInfo.getInstance().setFullRectMenu_Vector();
                } else {
                  new FullInfo(name, color, this.bytState);
                  FullInfo.getInstance().setFullRectMenu(_info);
                }
              } else {
                var10000 = MenuUI.getInstance().personalShopState;
                MenuUI.getInstance().getClass();
                if (var10000 == 2) {
                  _info = ((PackageObject) Param.getInstance().hPackage.get(new Integer(Param.getInstance().personalPackage.getCellBoxIndex()))).strInfo;
                  name = ((PackageObject) Param.getInstance().hPackage.get(new Integer(Param.getInstance().personalPackage.getCellBoxIndex()))).strName;
                  color = ((PackageObject) Param.getInstance().hPackage.get(new Integer(Param.getInstance().personalPackage.getCellBoxIndex()))).intColor;
                  if (_info.equals("")) {
                    GameUI.getInstance().getEquioAttribute(Param.getInstance().hPackage, Param.getInstance().personalPackage.getCellBoxIndex());
                    new FullInfo(name, color, this.bytState);
                    FullInfo.getInstance().setFullRectMenu_Vector();
                  } else {
                    new FullInfo(name, color, this.bytState);
                    FullInfo.getInstance().setFullRectMenu(_info);
                  }
                }
              }
            } else {
              MenuUI.getInstance().getClass();
              if (_option.indexOf(MenuUI.SHOP_MENU_UPDATE_PRICE) != -1) {
                _info = ((PackageObject) Param.getInstance().hShopPackage.get(new Integer(MenuUI.getInstance().personalShopSellPackage.getCellBoxIndex()))).strName;
                _sb = new StringBuffer();
                _sb.append(FormDes.STRING_INFO_INPUTFRONT);
                _sb.append(_info);
                _sb.append("Đổi giá: ");
                Param.getInstance().bytPopRectStep = 3;
                MenuUI.getInstance().setTwoNumber(_sb.toString(), 999999999, -1, _move);
              } else {
                MenuUI.getInstance().getClass();
                if (_option.indexOf(MenuUI.SHOP_MENU_REPEAL_GOODS) != -1) {
                  _po = (PackageObject) Param.getInstance().hShopPackage.get(new Integer(MenuUI.getInstance().personalShopSellPackage.getCellBoxIndex()));
                  if (_po.blnUse) {
                    Param.getInstance().hShopPackage.remove(new Integer(MenuUI.getInstance().personalShopSellPackage.getCellBoxIndex())); --MenuUI.getInstance().bytAddShopNumber;
                    if (Param.getInstance().hShopPackage.isEmpty()) {
                      Param.getInstance().hShopPackage = null;
                    }
                    MenuUI.getInstance().setInfoContent(Param.getInstance().hShopPackage, MenuUI.getInstance().personalShopSellPackage.getCellBoxIndex());
                  } else {
                    DCanvas.getInstance().setNetLoad(true);
                    NetSend.getInstance().sendShop_DelProp(MenuUI.getInstance().personalShopSellPackage.getCellBoxIndex(), _po.intId);
                  }
                  MenuUI.getInstance().personalShopPersonalPackageTabIndex = -1;
                  MenuUI.getInstance().setPersonalShopPackageMessage();
                } else {
                  MenuUI.getInstance().getClass();
                  if (_option.indexOf(MenuUI.SHOP_MENU_GOODS_SHELVE) != -1) {
                    if (MenuUI.getInstance().bytAddShopNumber >= Param.getInstance().bytShopBag) {
                      DCanvas.getInstance().addInformation("Không thể thêm nữa");
                    } else {
                      _po = (PackageObject) Param.getInstance().hPackage.get(new Integer(Param.getInstance().personalPackage.getCellBoxIndex()));
                      if (_po.bytIsBind == 0) {
                        short _num = _po.shtPOnum;
                        if (_num > 1) {
                          Param.getInstance().bytPopRectStep = 0;
                          MenuUI.getInstance().setTwoNumber("Nhập số lượng：", _num, -1, (byte) 0);
                        } else {
                          Param.getInstance().bytPopRectStep = 2;
                          MenuUI.getInstance().setTwoNumber("Nhập tổng giá：", 999999999, -1, (byte) - 1);
                        }
                      } else {
                        DCanvas.getInstance().addInformation(MenuUI.STRING_CUE_NODEAL);
                      }
                    }
                  }
                }
              }
            }
          }
        }
      }
      if (_info != null) {
        DCanvas.getInstance().addInformation(_info);
      }
      break;
    case - 51 : if (Param.getInstance().Member_List != null && Param.getInstance().Second_List != null) {
        byte _menuID;
        if (MenuUI.getInstance().Difference_Level) {
          _menuLevel = Byte.parseByte(((String[]) Param.getInstance().Second_List.elementAt(_move))[2]);
          _menuID = Byte.parseByte(((String[]) Param.getInstance().Second_List.elementAt(_move))[0]);
          MenuUI.getInstance().secondID = _menuID;
          _move00 = Byte.parseByte(((String[]) Param.getInstance().Second_List.elementAt(_move))[3]);
          if (_move00 == 0 && _menuID == 1) {
            _troopto = (TeamObject) Param.getInstance().Member_List.elementAt(MenuUI.getInstance().getOneMove());
            NetSend.getInstance().sendHailFellow((byte) 2, (byte) 1, _troopto.strName);
          } else if (_move00 == 0 && _menuID != 1) {
            DCanvas.getInstance().setNetLoad(true);
            NetSend.getInstance().sendRankList((byte) 1, _menuLevel, MenuUI.getInstance().menuID, _menuID, (byte) 0);
          } else if (_move00 == 1) {
            MenuUI.getInstance().Difference_Level = false;
            String[] _strprop = (String[]) null;
            if (Param.getInstance().Submenu_List != null) {
              Vector _vec = (Vector) Param.getInstance().Occupation_List.get(new Integer(_menuID));
              _strprop = new String[Param.getInstance().Submenu_List.size()];
              for (i = 0; i < _strprop.length; ++i) {
                _strprop[i] = ((String[]) _vec.elementAt(i))[1];
              }
              isDelCurState = false;
              this.init();
              this.setHandleOption((byte) 5, this.bytState, _strprop);
            }
          }
        } else {
          MenuUI.getInstance().Difference_Level = true;
          _menuLevel = Byte.parseByte(((String[]) Param.getInstance().Submenu_List.elementAt(_move))[2]);
          _menuID = Byte.parseByte(((String[]) Param.getInstance().Submenu_List.elementAt(_move))[0]);
          DCanvas.getInstance().setNetLoad(true);
          NetSend.getInstance().sendRankList((byte) 1, _menuLevel, MenuUI.getInstance().menuID, MenuUI.getInstance().secondID, _menuID);
        }
      }
      break;
    case - 50 : MenuUI.getInstance().getClass();
      if (_option.indexOf(MenuUI.STRING_OPTION_LOVER) != -1) {
        var82 = FormDes.getInstance();
        MenuUI.getInstance().getClass();
        var82.strTitle = MenuUI.STRING_OPTION_ADD;
        FormDes.getInstance().showForm((byte) 20);
      } else {
        MenuUI.getInstance().getClass();
        if (_option.indexOf(MenuUI.STRING_OPTION_LOVEREXPLAIN) != -1) {
          new FullInfo("Quan hệ hôn nhân", 0, this.bytState);
          FullInfo.getInstance().setFullRectMenu("Nhắc nhở: sau khi giá trị tình yêu đạt 3000, bạn có thể mang nhẫn cưới cùng người yêu đi đăng ký kết hôn");
        } else {
          MenuUI.getInstance().getClass();
          if (_option.indexOf(MenuUI.STRING_OPTION_SINGLE) != -1) {
            FormDes.getInstance().setSingleChat(Param.getInstance().partner.strNickName);
          } else {
            MenuUI.getInstance().getClass();
            if (_option.indexOf(MenuUI.STRING_OPTION_GIVEUPHAND) != -1) {
              GameControl.getInstance().CreateState((byte) 7);
              DialogUI.getInstance().setDialog(this.bytState, "Bạn có chắc cùng " + Param.getInstance().partner.strNickName + " chia tay？", (byte) 2);
            } else {
              MenuUI.getInstance().getClass();
              if (_option.indexOf(MenuUI.STRING_OPTION_TROOP_INVITE) != -1) {
                NetSend.getInstance().sendTeam_add(Param.getInstance().partner.strNickName);
              } else {
                MenuUI.getInstance().getClass();
                if (_option.indexOf(MenuUI.STRING_OPTION_TRANSMIT) != -1) {
                  DCanvas.getInstance().setNetLoad(true);
                  NetSend.getInstance().sendAskPartner((byte) 4);
                } else {
                  MenuUI.getInstance().getClass();
                  if (_option.indexOf(MenuUI.STRING_OPTINE_GIVEDIVORCE) != -1) {
                    DCanvas.getInstance().setNetLoad(true);
                    NetSend.getInstance().sendAskPartner((byte) 3);
                  }
                }
              }
            }
          }
        }
      }
      break;
    case - 48 : po = null;
      if (MenuUI.getInstance().vTempVessel != null) {
        TeamObject _tempTeam = (TeamObject) MenuUI.getInstance().vTempVessel.elementAt(MenuUI.getInstance().getMasterPlayerMove((byte) MenuUI.getInstance().intRelation));
        MenuUI.getInstance().getClass();
        if (_option.indexOf(MenuUI.STRING_OPTION_SEE) != -1) {
          MenuUI.getInstance().getClass();
          if (!seeRoleFull(_tempTeam.intId, _tempTeam.strName)) new FullInfo(MenuUI.STRING_SEE_ROLE_BASIC, 0, this.bytState);
          DCanvas.getInstance().setNetLoad(true);
          if (_tempTeam.blnIsOnLine) {
            NetSend.getInstance().sendRoleSee((byte) 1, _tempTeam.intId, "");
          } else {
            NetSend.getInstance().sendRoleOffLineSee(_tempTeam.strName);
          }
        } else {
          MenuUI.getInstance().getClass();
          if (_option.indexOf(MenuUI.STRING_OPTION_SINGLE) != -1) {
            FormDes.getInstance().setSingleChat(_tempTeam.strName);
          } else {
            MenuUI.getInstance().getClass();
            if (_option.indexOf(MenuUI.STRING_OPTION_TROOP_INVITE) != -1) {
              NetSend.getInstance().sendTeam_add(_tempTeam.strName);
            } else {
              MenuUI.getInstance().getClass();
              if (_option.indexOf(MenuUI.STRING_OPTION_GIVEUP) != -1) {
                GameControl.getInstance().CreateState((byte) 7);
                DialogUI.getInstance().setDialog(this.bytState, "Bạn có muốn cùng " + _tempTeam.strName + " cắt đứt quan hệ sư đồ?", (byte) 2);
              } else {
                MenuUI.getInstance().getClass();
                if (_option.indexOf(MenuUI.STRING_OPTION_LIVE) != -1) {
                  new StringBuffer();
                  GameControl.getInstance().CreateState((byte) 7);
                  DialogUI.getInstance().setDialog(this.bytState, "Bạn có muốn cùng " + _tempTeam.strName + " cắt đứt quan hệ sư đồ?", (byte) 2);
                }
              }
            }
          }
        }
      }
      break;
    case - 47 : _mname = ((PackageObject) Param.getInstance().vCommonList.elementAt(MenuUI.getInstance().getOneMove())).strName;
      i = ((PackageObject) Param.getInstance().vCommonList.elementAt(MenuUI.getInstance().getOneMove())).intColor;
      _name = ((PackageObject) Param.getInstance().vCommonList.elementAt(MenuUI.getInstance().getOneMove())).strInfo;
      _title = ((PackageObject) Param.getInstance().vCommonList.elementAt(MenuUI.getInstance().getOneMove())).strTitle;
      _content = ((PackageObject) Param.getInstance().vCommonList.elementAt(MenuUI.getInstance().getOneMove())).strContent;
      _date = ((PackageObject) Param.getInstance().vCommonList.elementAt(MenuUI.getInstance().getOneMove())).strDate;
      short _shticon = ((PackageObject) Param.getInstance().vCommonList.elementAt(MenuUI.getInstance().getOneMove())).shtIcon;
      short _shtNum = ((PackageObject) Param.getInstance().vCommonList.elementAt(MenuUI.getInstance().getOneMove())).shtPOnum;
      MenuUI.getInstance().getClass();
      if (_option.indexOf(MenuUI.STRING_OPTION_SEE) != -1) {
        bytqlv = ((PackageObject) Param.getInstance().vCommonList.elementAt(MenuUI.getInstance().getOneMove())).bytAggrandizementLv;
        if (_name.equals("")) {
          GameUI.getInstance().getEquioAttribute((PackageObject) Param.getInstance().vCommonList.elementAt(MenuUI.getInstance().getOneMove()));
          new FullInfo(_mname + (bytqlv > 0 ? " +" + bytqlv: ""), i, this.bytState);
          FullInfo.getInstance().setFullRectMenu_Vector();
        } else {
          new FullInfo("Hộp Thư", i, this.bytState);
          FullInfo.getInstance().setMailFullRectMenu(_mname, _name, _title, _content, _shticon, _shtNum, _date);
          var83 = NetSend.getInstance();
          MenuUI.getInstance().getClass();
          var83.sendNpcMoveOption((short) 4, (short) 0, 0);
        }
      } else {
        MenuUI.getInstance().getClass();
        if (_option.indexOf(MenuUI.STRING_OPTION_PUP) != -1) {
          var83 = NetSend.getInstance();
          MenuUI.getInstance().getClass();
          var83.sendNpcMoveOption((short) 1, this.bytHandleRoll, 0);
        } else {
          MenuUI.getInstance().getClass();
          if (_option.indexOf(MenuUI.STRING_OPTION_PDOWN) != -1) {
            var83 = NetSend.getInstance();
            MenuUI.getInstance().getClass();
            var83.sendNpcMoveOption((short) 2, this.bytHandleRoll, 0);
          } else {
            MenuUI.getInstance().getClass();
            if (_option.indexOf(MenuUI.STRING_OPTION_DEL) != -1) {
              if (_shticon == -1) {
                var83 = NetSend.getInstance();
                MenuUI.getInstance().getClass();
                var83.sendNpcMoveOption((short) 3, this.bytHandleRoll, 0);
                Param.getInstance().vCommonList.removeElementAt(MenuUI.getInstance().getOneMove());
                MenuUI.getInstance().shtOneMenuMove = 0;
                NetSend.getInstance().sendNpcOneOption(Param.getInstance().oSelectNpc.intUserId, (byte) 1, 800000);
              } else {
                GameControl.getInstance().CreateState((byte) 7);
                DialogUI.getInstance().setDialog((byte) - 47, "Thư có thể chứa đạo cụ, bạn có chắc chắn xóa nó không?", (byte) 2);
              }
            } else {
              MenuUI.getInstance().getClass();
              if (_option.indexOf(MenuUI.STRING_OPTION_ANSWER) != -1) {
                FormDes.getInstance().setMailRecvAnswer(_name, _title);
              } else {
                MenuUI.getInstance().getClass();
                if (_option.indexOf(MenuUI.STRING_OPTION_GET) != -1) {
                  if (_shticon != -1 && _shticon != 0) {
                    var83 = NetSend.getInstance();
                    MenuUI.getInstance().getClass();
                    var83.sendNpcMoveOption((short) 0, this.bytHandleRoll, 0);
                    ((PackageObject) Param.getInstance().vCommonList.elementAt(MenuUI.getInstance().getOneMove())).strName = null;
                    ((PackageObject) Param.getInstance().vCommonList.elementAt(MenuUI.getInstance().getOneMove())).shtIcon = 0;
                    ((PackageObject) Param.getInstance().vCommonList.elementAt(MenuUI.getInstance().getOneMove())).shtPOnum = 0;
                    new FullInfo("Hộp Thư", i, this.bytState);
                    FullInfo.getInstance().setMailFullRectMenu(_mname, _name, _title, _content, _shticon, _shtNum, _date);
                  } else {
                    DCanvas.getInstance().addInformation("Đính kèm đã trích xuất!");
                  }
                }
              }
            }
          }
        }
      }
      break;
    case - 46 : MenuUI.getInstance().getClass();
      if (_option.indexOf(MenuUI.STRING_OPTION_SEE) != -1) {
        _mname = "";
        String _strinfo = "";
        if (((SkillObject) Param.getInstance().vCommonList.elementAt(MenuUI.getInstance().getOneMove())).strPropName == null) {
          _mname = ((SkillObject) Param.getInstance().vCommonList.elementAt(MenuUI.getInstance().getOneMove())).strName;
          _strinfo = ((SkillObject) Param.getInstance().vCommonList.elementAt(MenuUI.getInstance().getOneMove())).strInfo;
        } else {
          _mname = ((SkillObject) Param.getInstance().vCommonList.elementAt(MenuUI.getInstance().getOneMove())).strPropName;
          _strinfo = ((SkillObject) Param.getInstance().vCommonList.elementAt(MenuUI.getInstance().getOneMove())).strInfo;
          _color = ((SkillObject) Param.getInstance().vCommonList.elementAt(MenuUI.getInstance().getOneMove())).intCDTime;
        }
        new FullInfo(_mname, _color, this.bytState);
        FullInfo.getInstance().setFullRectMenu(_strinfo);
      } else {
        NetSend.getInstance().sendNpcMoveOption(this.bytHandleMove, this.bytHandleRoll, 0);
      }
      break;
    case - 45 : NetSend.getInstance().sendUnlockEvent(Param.getInstance().bSelectBox.intUserId);
      break;
    case - 44 : MenuUI.getInstance().getClass();
      if (_option.indexOf(MenuUI.STRING_OPTION_SEE) != -1) {
        _name = ((MakeObject) Param.getInstance().vCommonList.elementAt(MenuUI.getInstance().getOneMove())).strName;
        _presentHole = ((MakeObject) Param.getInstance().vCommonList.elementAt(MenuUI.getInstance().getOneMove())).intColor;
        _info = ((MakeObject) Param.getInstance().vCommonList.elementAt(MenuUI.getInstance().getOneMove())).strInfo;
        new FullInfo(_name, _presentHole, this.bytState);
        FullInfo.getInstance().setFullRectMenu(_info);
      } else if (_option.indexOf(STRING_OPTION_EXCHANGE) != -1) {
        short _number = ((MakeObject) Param.getInstance().vCommonList.elementAt(MenuUI.getInstance().getOneMove())).shtNum;
        if (_number <= 0) {
          DCanvas.getInstance().addInformation(STRING_CUE_MATERIAL_LACK);
        } else {
          NetSend.getInstance().sendNpcMoveOption(this.bytHandleMove, this.bytHandleRoll, 0);
        }
      } else {
        NetSend.getInstance().sendNpcMoveOption(this.bytHandleMove, this.bytHandleRoll, 0);
      }
      break;
    case - 43 : buyTable = null;
      lookPo = null;
      index = 0;
      switch (Macro.NPC_STEP_SELECT) {
      case 10:
        buyTable = Param.getInstance().hNpcStorage;
        index = Param.getInstance().npcShopBarPackage.getCellBoxIndex();
        if (buyTable != null && buyTable.containsKey(new Integer(index))) {
          lookPo = (PackageObject) buyTable.get(new Integer(index));
        }
        break;
      case 21:
      case 22:
      case 23:
      case 24:
      case 25:
        _title = Param.getInstance().npcShopOursTabArray[MenuUI.getInstance().tabStyleInstance.getTabCurrentIndex()];
        buyTable = (Hashtable) Param.getInstance().hNpcOursPackTable.get(_title);
        index = Param.getInstance().personalPackage.getCellBoxIndex();
        if (buyTable != null && buyTable.containsKey(new Integer(index))) {
          lookPo = (PackageObject) buyTable.get(new Integer(index));
        }
      }
      MenuUI.getInstance().getClass();
      if (_option.indexOf(MenuUI.STRING_OPTION_SEE_KIND) != -1) {
        if (lookPo != null) {
          _title = lookPo.strName;
          if (lookPo.shtStamina == 0) {
            _color = 6579300;
          } else {
            _color = lookPo.intColor;
          }
          _date = lookPo.strInfo;
          bytqlv = lookPo.bytAggrandizementLv;
          if (_date.equals("")) {
            GameUI.getInstance().getEquioAttribute(buyTable, index);
            new FullInfo(_title + (bytqlv > 0 ? " +" + bytqlv: ""), _color, this.bytState);
            FullInfo.getInstance().setFullRectMenu_Vector();
          } else {
            new FullInfo(_title, _color, this.bytState);
            FullInfo.getInstance().setFullRectMenu(_date);
          }
        }
      } else {
        MenuUI.getInstance().getClass();
        if (_option.indexOf(MenuUI.STRING_OPTION_STORAGE_OUT) != -1) {
          if (lookPo.shtPOnum > 1) {
            MenuUI.getInstance().setTwoNumber("Nhập số lượng", MenuUI.getInstance().intMaxNum, 0, (byte) 0);
          } else {
            NetSend.getInstance().sendNpcMoveOption(_move, (short) 0, 1);
          }
        } else {
          MenuUI.getInstance().getClass();
          if (_option.indexOf(MenuUI.STRING_OPTION_STORAGE_INPUT) != -1) {
            if (lookPo.shtPOnum > 1) {
              MenuUI.getInstance().setTwoNumber("Nhập số lượng", MenuUI.getInstance().intMaxNum, 0, (byte) 0);
            } else {
              NetSend.getInstance().sendNpcMoveOption(_move, (short) 0, 1);
            }
          }
        }
      }
      break;
    case - 39 : MenuUI.getInstance().getClass();
      DebugFrame.getInstance().logIn("========_option: " + _option);
      if (_option.indexOf(MenuUI.STRING_OPTION_SEE_KIND) != -1) {
        buyTable = null;
        lookPo = null;
        index = 0;
        switch (Macro.NPC_STEP_SELECT) {
        case 2:
          int buyIndex = Param.getInstance().npcShopBarTabStyle.getTabCurrentIndex();
          buyTable = (Hashtable) Param.getInstance().hNpcBarPackTable.get(new Integer(buyIndex));
          index = Param.getInstance().npcShopBarPackage.getCellBoxIndex();
          if (buyTable != null && buyTable.containsKey(new Integer(index))) {
            lookPo = (PackageObject) buyTable.get(new Integer(index));
          }
          break;
        case 3:
          _content = Param.getInstance().npcShopOursTabArray[MenuUI.getInstance().tabStyleInstance.getTabCurrentIndex()];
          buyTable = (Hashtable) Param.getInstance().hNpcOursPackTable.get(_content);
          index = Param.getInstance().personalPackage.getCellBoxIndex();
          if (buyTable != null && buyTable.containsKey(new Integer(index))) {
            lookPo = (PackageObject) buyTable.get(new Integer(index));
          }
        }
        if (lookPo != null) {
          _title = lookPo.strName;
          if (lookPo.shtStamina == 0) {
            _color = 6579300;
          } else {
            _color = lookPo.intColor;
          }
          _date = lookPo.strInfo;
          bytqlv = lookPo.bytAggrandizementLv;
          if (_date.equals("")) {
            GameUI.getInstance().getEquioAttribute(buyTable, index);
            new FullInfo(_title + (bytqlv > 0 ? " +" + bytqlv: ""), _color, this.bytState);
            FullInfo.getInstance().setFullRectMenu_Vector();
          } else {
            new FullInfo(_title, _color, this.bytState);
            FullInfo.getInstance().setFullRectMenu(_date);
          }
        }
      } else {
        MenuUI.getInstance().getClass();
        if (_option.indexOf(MenuUI.STRING_OPTION_SELL_ONE) != -1 && _option.indexOf(MenuUI.STRING_OPTION_SELL_MORE) == -1) {
          MenuUI.getInstance().shopNPC();
        } else {
          MenuUI.getInstance().getClass();
          if (_option.indexOf(MenuUI.STRING_OPTION_SELL_MORE) != -1) {
            MenuUI.getInstance().setTwoNumber("Nhập số lượng", MenuUI.getInstance().intMaxNum, 0, (byte) 0);
          } else {
            MenuUI.getInstance().getClass();
            if (_option.indexOf(MenuUI.STRING_OPTION_BUY_MORE) != -1) {
              MenuUI.getInstance().setTwoNumber("Nhập số lượng", MenuUI.getInstance().intMaxNum, 0, (byte) 0);

            } else {
              MenuUI.getInstance().getClass();
              if (_option.indexOf(MenuUI.STRING_OPTION_BUY_ONE) != -1) {
                MenuUI.getInstance().shopNPC();
              }
            }
          }
        }
      }
      Param.popupDialogInstance.setShow(false);
      break;
    case - 38 : _mname = ((TeamObject) Param.getInstance().vCommonList.elementAt(MenuUI.getInstance().getOneMove())).strName;
      MenuUI.getInstance().getClass();
      if (_option.indexOf(MenuUI.STRING_OPTION_SEE) != -1) {
        sb = new StringBuffer();
        MenuUI.getInstance().getClass();
        sb.append(FormDes.STRING_INPUT_NAME);
        sb.append(_mname);
        sb.append("\n");
        MenuUI.getInstance().getClass();
        sb.append(MenuUI.STRING_SAY_JOB);
        sb.append(ORole.getVocName(((TeamObject) Param.getInstance().vCommonList.elementAt(MenuUI.getInstance().getOneMove())).bytOcc));
        sb.append("\n");
        MenuUI.getInstance().getClass();
        sb.append(MenuUI.STRING_SAY_LV);
        sb.append(((TeamObject) Param.getInstance().vCommonList.elementAt(MenuUI.getInstance().getOneMove())).shtLevel);
        new FullInfo(_mname, 0, this.bytState);
        FullInfo.getInstance().setFullRectMenu(sb.toString());
      } else {
        GameUI.getInstance().getClass();
        if (_option.indexOf(MenuUI.STRING_OPTION_FRIEND) != -1) {
          NetSend.getInstance().sendHailFellow((byte) 2, (byte) 1, _mname);
        } else {
          MenuUI.getInstance().getClass();
          if (_option.indexOf(MenuUI.STRING_OPTION_TROOP_INVITE) != -1) {
            NetSend.getInstance().sendTeam_add(_mname);
          } else {
            MenuUI.getInstance().getClass();
            if (_option.indexOf(MenuUI.STRING_OPTION_GONGHUI) != -1) {
              NetSend.getInstance().sendConsortiaAdd(_mname);
            }
          }
        }
      }
      break;
    case - 36 : MenuUI.getInstance().getClass();
      if (_option.indexOf(MenuUI.STRING_OPTION_SEE) != -1) {
        MenuUI.getInstance().setMailContent(MenuUI.getInstance().getOneMove());
        GameUI.getInstance().blnNewMail = false;
      } else {
        MenuUI.getInstance().getClass();
        if (_option.indexOf(MenuUI.STRING_OPTION_WRITE) != -1) {
          FormDes.getInstance().setMail("", "");
        } else {
          MenuUI.getInstance().getClass();
          if (_option.indexOf(MenuUI.STRING_OPTION_DEL) != -1) {
            GameControl.getInstance().CreateState((byte) 7);
            DialogUI.getInstance().setDialog(this.bytState, "Bạn có chắc chắn xóa thư này không？", (byte) 2);
          } else {
            MenuUI.getInstance().getClass();
            if (_option.indexOf(MenuUI.STRING_OPTION_ANSWER) != -1) {
              _mname = ((MailObject) Param.getInstance().vCommonList.elementAt(MenuUI.getInstance().getOneMove())).strName;
              sb = new StringBuffer();
              sb.append(ORPMe.ME.strNickName);
              MenuUI.getInstance().getClass();
              sb.append(MenuUI.STRING_OPTION_ANSWER.substring(0, 1));
              MenuUI.getInstance().getClass();
              sb.append(MenuUI.STRING_OPTION_ANSWER.substring(3));
              FormDes.getInstance().setMail(_mname, sb.toString());
            }
          }
        }
      }
      break;
    case - 33 : case - 32 : case - 31 : _move00 = (byte)((Param.getInstance().shtNoncePage - 1) * 20 + MenuUI.getInstance().getOneMove());
      MenuUI.getInstance().getClass();
      if (_option.indexOf(MenuUI.STRING_OPTION_SEE) != -1) {
        MenuUI.getInstance().getClass();
        if (!seeRoleFull(((TeamObject) Param.getInstance().vCommonList.elementAt(_move00)).intId, ((TeamObject) Param.getInstance().vCommonList.elementAt(_move00)).strName)) new FullInfo(MenuUI.STRING_SEE_ROLE_BASIC, 0, this.bytState);
        DCanvas.getInstance().setNetLoad(true);
        ifLine = ((TeamObject) Param.getInstance().vCommonList.elementAt(_move00)).blnIsOnLine;
        if (ifLine) {
          NetSend.getInstance().sendRoleSee((byte) 1, ((TeamObject) Param.getInstance().vCommonList.elementAt(_move00)).intId, "");
        } else {
          NetSend.getInstance().sendRoleOffLineSee(((TeamObject) Param.getInstance().vCommonList.elementAt(_move00)).strName);
        }
      } else {
        MenuUI.getInstance().getClass();
        if (_option.indexOf(MenuUI.STRING_OPTION_SINGLE) != -1) {
          FormDes.getInstance().setSingleChat(((TeamObject) Param.getInstance().vCommonList.elementAt(_move00)).strName);
        } else {
          MenuUI.getInstance().getClass();
          if (_option.indexOf(MenuUI.STRING_OPTION_SEND_EMALL) != -1) {
            _name = ((TeamObject) Param.getInstance().vCommonList.elementAt(_move00)).strName;
            FormDes.getInstance().setMail(_name, "");
          } else {
            MenuUI.getInstance().getClass();
            if (_option.indexOf(MenuUI.STRING_OPTION_ADD_FRIENDS) == -1) {
              MenuUI.getInstance().getClass();
              if (_option.indexOf(MenuUI.STRING_OPTION_ADD_ENEMY) == -1) {
                MenuUI.getInstance().getClass();
                if (_option.indexOf(MenuUI.STRING_OPTION_ADD_SHIELD) == -1) {
                  MenuUI.getInstance().getClass();
                  if (_option.indexOf(MenuUI.STRING_OPTION_DEL) != -1) {
                    _name = ((TeamObject) Param.getInstance().vCommonList.elementAt(_move00)).strName;
                    _sb = new StringBuffer();
                    _sb.append("Bạn có chắc xóa " + _name + " không？");
                    GameControl.getInstance().CreateState((byte) 7);
                    DialogUI.getInstance().setDialog(this.bytState, _sb.toString(), (byte) 2);
                  } else {
                    MenuUI.getInstance().getClass();
                    if (_option.indexOf(MenuUI.STRING_OPTION_TROOP_INVITE) != -1) {
                      NetSend.getInstance().sendTeam_add(((TeamObject) Param.getInstance().vCommonList.elementAt(_move00)).strName);
                    } else {
                      MenuUI.getInstance().getClass();
                      if (_option.indexOf(MenuUI.STRING_OPTION_PUP) != -1) {--Param.getInstance().shtNoncePage;
                        MenuUI.getInstance().shtMenuMoveLength = 20;
                        MenuUI.getInstance().clearMove();
                      } else {
                        MenuUI.getInstance().getClass();
                        if (_option.indexOf(MenuUI.STRING_OPTION_PDOWN) != -1) {++Param.getInstance().shtNoncePage;
                          if (Param.getInstance().shtNoncePage >= Param.getInstance().shtAllPage) {
                            byte _lenght = (byte)(Param.getInstance().vCommonList.size() - (Param.getInstance().shtNoncePage - 1) * 20);
                            MenuUI.getInstance().shtMenuMoveLength = (short)(_lenght > 20 ? 20 : _lenght);
                          }
                          MenuUI.getInstance().clearMove();
                        } else if (_option.indexOf("Thêm Biệt Danh") != -1) {
                          _name = ((TeamObject) Param.getInstance().vCommonList.elementAt(_move00)).strName;
                          if (Param.getInstance().vMenuMemory != null) {
                            FormDes.getInstance().setAddFriendName(_name);
                            MenuUI.getInstance().setBackOff();
                          } else {
                            FormDes.getInstance().setMail(_name, "");
                          }
                        }
                      }
                    }
                  }
                  break;
                }
              }
            }
            var82 = FormDes.getInstance();
            MenuUI.getInstance().getClass();
            var82.strTitle = MenuUI.STRING_OPTION_ADD;
            FormDes.getInstance().showForm((byte) 20);
          }
        }
      }
      break;
    case - 11 : Hashtable poHash = (Hashtable) Param.getInstance().hMallPackage.get(new Integer(MenuUI.getInstance().tabStyleInstance.getTabCurrentIndex()));
      if (_option.indexOf(MenuUI.STRING_OPTION_BUY) != -1) {
        Param.getInstance().intMallNum = 1;
        int _pai = ((PackageObject) poHash.get(new Integer(Param.getInstance().personalPackage.getCellBoxIndex()))).intPaiMaiPrice;
        if (Macro.FEE_POINT >= _pai) {
          MenuUI.getInstance().mallShop();
        } else {
          DCanvas.getInstance().addInformation("Không đủ điểm");
        }
      } else if (_option.indexOf(MenuUI.STRING_OPTION_BUY_MORE) != -1) {
        _menuLevel = ((PackageObject) poHash.get(new Integer(Param.getInstance().personalPackage.getCellBoxIndex()))).bytBagPlace;
        // may chu gui so luong toi da dang byte (co the am khi > 127); goi mua gui so luong dang byte -> toi da 127
        int _mallMax = _menuLevel == 0 ? 99 : Math.min(127, _menuLevel & 0xFF);
        MenuUI.getInstance().setTwoNumber("Nhập số lượng", Math.max(1, _mallMax), 0, _move);
      }
      break;
    case - 6 : MenuUI.getInstance().getClass();
      if (_option.indexOf(MenuUI.STRING_OPTION_SEE_KIND) != -1) {
        _po = (PackageObject) Param.getInstance().hOtherPackageEquip.get(new Integer(MenuUI.getInstance().rView.getViewCurrentIndex()));
        if (_po.strInfo.equals("")) {
          GameUI.getInstance().getEquioAttribute(Param.getInstance().hOtherPackageEquip, MenuUI.getInstance().rView.getViewCurrentIndex());
          new FullInfo(_po.strName + (_po.bytAggrandizementLv > 0 ? " +" + _po.bytAggrandizementLv: ""), _po.intColor, this.bytState);
          FullInfo.getInstance().setFullRectMenu_Vector();
        } else {
          new FullInfo(_po.strName, _po.intColor, this.bytState);
          FullInfo.getInstance().setFullRectMenu(_po.strInfo);
        }
      }
      break;
    case - 4 : if (_option.indexOf(IDefines.GAME_UI_AREA_MAP_SEE) != -1) {
        DCanvas.getInstance().setNetLoad(true);
        NetSend.getInstance().sendAreaMapInfo((byte) 1, GameUI.getInstance().shtMoveMapID, Map.getInstance().bytCurAreaMapClanType, 0);
        GameControl.getInstance().CreateState((byte) 3);
        MenuUI.getInstance().setState((byte) - 90, IDefines.GAME_UI_AREA_MAP_SEE_TITLE);
      } else if (_option.indexOf(IDefines.GAME_UI_AREA_MAP_ENTER) != -1) {
        if (GameUI.getInstance().shtMoveMapID != Map.getInstance().shtMapId) {
          DCanvas.getInstance().setNetLoad(true);
          NetSend.getInstance().sendAreaMapInfo((byte) 2, GameUI.getInstance().shtMoveMapID, Map.getInstance().bytCurAreaMapClanType, 0);
        } else {
          DCanvas.getInstance().addInformation("Đã ở map này!");
        }
      } else if (_option.indexOf(IDefines.GAME_UI_AREA_MAP_NPC) != -1) {
        DCanvas.getInstance().setNetLoad(true);
        NetSend.getInstance().sendAreaMapInfo((byte) 3, GameUI.getInstance().shtMoveMapID, Map.getInstance().bytCurAreaMapClanType, 0);
        GameControl.getInstance().CreateState((byte) 3);
        MenuUI.getInstance().setState((byte) - 91, IDefines.GAME_UI_AREA_MAP_SEE_TITLE);
      } else if (_option.indexOf(IDefines.GAME_UI_AREA_MAP_BACK) != -1) {
        GameControl.getInstance().delUIbase(5);
      } else if (_option.indexOf(IDefines.GAME_UI_AREA_MAP_WORLD_MAP) != -1) {
        GameUI.getInstance().bytMapState = 2;
        if (!GameUI.getInstance().isMapExist((byte) 2, Map.getInstance().bytCurAreaMapClanType)) {
          DCanvas.getInstance().setNetLoad(true);
          NetSend.getInstance().sendAreaMapInfo((byte) 4, GameUI.getInstance().shtMoveMapID, Map.getInstance().bytCurAreaMapClanType, 0);
          GameUI.getInstance().setDialog((byte) 4);
        } else {
          GameUI.getInstance().initMapinfo();
        }
      }
      break;
    case - 3 : byte _type = 0;
      if (_option.indexOf(DialogUI.getInstance().STRING_OPTION_ALLOT[0]) != -1) {
        _type = 1;
        DCanvas.getInstance().setNetLoad(true);
      } else if (_option.indexOf(DialogUI.getInstance().STRING_OPTION_ALLOT[1]) != -1) {
        _type = 0;
      }
      NetSend.getInstance().sendSelectGoods((short)((PackageObject) Param.getInstance().vEquipDialog.elementAt(DialogUI.getInstance().getMove())).intId, _type);
      DialogUI.getInstance().delEquipDialog(DialogUI.getInstance().getMove());
      break;
    case - 1 : if (_option.indexOf("Mở cửa hàng") != -1) {
        GameControl.getInstance().CreateState((byte) 3);
        MenuUI.getInstance().setState((byte) - 72, ((ORPlayer) Param.getInstance().oSelectRole).strStallInfo);
        DCanvas.getInstance().setNetLoad(true);
        NetSend.getInstance().sendShop_OpenBag((byte) 1);
        NetSend.getInstance().sendShopOpen();

      } else {
        GameUI.getInstance().getClass();
        if (_option.indexOf(MenuUI.STRING_OPTION_SEE) != -1) {
          PowerHub.requestView(Param.getInstance().oSelectRole.intUserId);   // luc chien + thuoc tinh (truoc setState de khong hien so cua nguoi xem lan truoc)
          GameControl.getInstance().CreateState((byte) 3);
          MenuUI.getInstance().setState((byte) - 6, Param.getInstance().oSelectRole.strNickName);
          DCanvas.getInstance().setNetLoad(true);
          NetSend.getInstance().sendRoleEQUIP(Param.getInstance().oSelectRole.intUserId);
        } else {
          GameUI.getInstance().getClass();
          if (_option.indexOf(MenuUI.STRING_OPTION_SINGLE) != -1) {
            FormDes.getInstance().setSingleChat(Param.getInstance().oSelectRole.strNickName);
          } else {
            GameUI.getInstance().getClass();
            if (_option.indexOf(GameUI.STRING_OPTION_DEAL) != -1) {
              if (ORPMe.ME.checkArea(Param.getInstance().oSelectRole.bytTileX, Param.getInstance().oSelectRole.bytTileY, (byte) 6, Param.getInstance().oSelectRole.bytPicSize)) {
                sb = new StringBuffer();
                sb.append(STRING_CUE_EMIT);
                GameUI.getInstance().getClass();
                sb.append(GameUI.STRING_OPTION_DEAL.substring(0, 1));
                GameUI.getInstance().getClass();
                sb.append(GameUI.STRING_OPTION_DEAL.substring(3));
                sb.append(STRING_CUE_INVITE);
                DCanvas.getInstance().addInformation(sb.toString());
                DCanvas.getInstance().setNetLoad(true);
                NetSend.getInstance().sendDeal((byte) 1, Param.getInstance().oSelectRole.intUserId);
              } else {
                DCanvas.getInstance().addInformation(STRING_CUE_SPACE);
              }
            } else {
              GameUI.getInstance().getClass();
              if (_option.indexOf(GameUI.STRING_OPTION_DUEL) != -1) {
                if (Map.getInstance().bytPk != 1 && Map.getInstance().bytPk != 3) {
                  DCanvas.getInstance().addInformation("Bản đồ này không thể khiêu chiến!");
                } else if (ORPMe.ME.checkArea(Param.getInstance().oSelectRole.bytTileX, Param.getInstance().oSelectRole.bytTileY, (byte) 6, Param.getInstance().oSelectRole.bytPicSize)) {
                  sb = new StringBuffer();
                  sb.append(STRING_CUE_EMIT);
                  GameUI.getInstance().getClass();
                  sb.append(GameUI.STRING_OPTION_DUEL.substring(0, 1));
                  GameUI.getInstance().getClass();
                  sb.append(GameUI.STRING_OPTION_DUEL.substring(3));
                  sb.append(STRING_CUE_INVITE);
                  DCanvas.getInstance().addInformation(sb.toString());
                  NetSend.getInstance().sendPlayerPk(Param.getInstance().oSelectRole.intUserId, (byte) 1);
                } else {
                  DCanvas.getInstance().addInformation(STRING_CUE_SPACE);
                }
              } else {
                GameUI.getInstance().getClass();
                if (_option.indexOf(MenuUI.STRING_OPTION_FRIEND) != -1) {
                  NetSend.getInstance().sendHailFellow((byte) 2, (byte) 1, Param.getInstance().oSelectRole.strNickName);
                } else {
                  GameUI.getInstance().getClass();
                  if (_option.indexOf(GameUI.STRING_OPTION_TROOP_INVITE) != -1) {
                    NetSend.getInstance().sendTeam_add(Param.getInstance().oSelectRole.strNickName);
                  } else if (_option.indexOf("Bái sư") != -1) {
                    DCanvas.getInstance().addInformation("Người chơi " + Param.getInstance().oSelectRole.strNickName + " muốn bái bạn làm thầy", 16642234);
                    NetSend.getInstance().sendShiTu((byte) 2, Param.getInstance().oSelectRole.intUserId);
                  } else if (_option.indexOf("Nhận đệ tử") != -1) {
                    DCanvas.getInstance().addInformation("Người chơi " + Param.getInstance().oSelectRole.strNickName + " muốn nhận bạn làm đệ tử", 16642234);
                    NetSend.getInstance().sendShiTu((byte) 1, Param.getInstance().oSelectRole.intUserId);
                  } else {
                    MenuUI.getInstance().getClass();
                    if (_option.indexOf(MenuUI.STRING_OPTION_INVITE) != -1) {
                      NetSend.getInstance().sendConsortiaAdd(Param.getInstance().oSelectRole.strNickName);
                    }
                  }
                }
              }
            }
          }
        }
      }
    case 1:
    case 43:
    case 60:
    default:
      break;
    case 9:
      DialogUI.getInstance().getClass();
      if (_option.indexOf(MenuUI.STRING_OPTION_SEE_KIND) != -1) {
        var10000 = DialogUI.getInstance().dealState;
        DialogUI.getInstance().getClass();
        if (var10000 == 0) {
          _info = ((PackageObject) Param.getInstance().vDealMyProp.get(new Integer(DialogUI.getInstance().dealMyBox.getCellBoxIndex()))).strInfo;
          _info = ((PackageObject) Param.getInstance().vDealMyProp.get(new Integer(DialogUI.getInstance().dealMyBox.getCellBoxIndex()))).strName;
          _bitHolePrice = ((PackageObject) Param.getInstance().vDealMyProp.get(new Integer(DialogUI.getInstance().dealMyBox.getCellBoxIndex()))).intColor;
          if (_info.equals("")) {
            GameUI.getInstance().getEquioAttribute(Param.getInstance().vDealMyProp, DialogUI.getInstance().dealMyBox.getCellBoxIndex());
            new FullInfo(_info, _bitHolePrice, this.bytState);
            FullInfo.getInstance().setFullRectMenu_Vector();
          } else {
            new FullInfo(_info, _bitHolePrice, this.bytState);
            FullInfo.getInstance().setFullRectMenu(_info);
          }
        } else {
          var10000 = DialogUI.getInstance().dealState;
          DialogUI.getInstance().getClass();
          if (var10000 == 1) {
            _info = ((PackageObject) Param.getInstance().vDealDuiProp.get(new Integer(DialogUI.getInstance().dealPeerBox.getCellBoxIndex()))).strInfo;
            _info = ((PackageObject) Param.getInstance().vDealDuiProp.get(new Integer(DialogUI.getInstance().dealPeerBox.getCellBoxIndex()))).strName;
            _bitHolePrice = ((PackageObject) Param.getInstance().vDealDuiProp.get(new Integer(DialogUI.getInstance().dealPeerBox.getCellBoxIndex()))).intColor;
            if (_info.equals("")) {
              GameUI.getInstance().getEquioAttribute(Param.getInstance().vDealDuiProp, DialogUI.getInstance().dealPeerBox.getCellBoxIndex());
              new FullInfo(_info, _bitHolePrice, this.bytState);
              FullInfo.getInstance().setFullRectMenu_Vector();
            } else {
              new FullInfo(_info, _bitHolePrice, this.bytState);
              FullInfo.getInstance().setFullRectMenu(_info);
            }
          } else {
            var10000 = DialogUI.getInstance().dealState;
            DialogUI.getInstance().getClass();
            if (var10000 == 4) {
              _info = ((PackageObject) Param.getInstance().hPackage.get(new Integer(Param.getInstance().personalPackage.getCellBoxIndex()))).strInfo;
              _info = ((PackageObject) Param.getInstance().hPackage.get(new Integer(Param.getInstance().personalPackage.getCellBoxIndex()))).strName;
              _bitHolePrice = ((PackageObject) Param.getInstance().hPackage.get(new Integer(Param.getInstance().personalPackage.getCellBoxIndex()))).intColor;
              if (_info.equals("")) {
                GameUI.getInstance().getEquioAttribute(Param.getInstance().hPackage, Param.getInstance().personalPackage.getCellBoxIndex());
                new FullInfo(_info, _bitHolePrice, this.bytState);
                FullInfo.getInstance().setFullRectMenu_Vector();
              } else {
                new FullInfo(_info, _bitHolePrice, this.bytState);
                FullInfo.getInstance().setFullRectMenu(_info);
              }
            }
          }
        }
      } else {
        DialogUI.getInstance().getClass();
        DialogUI var84;
        if (_option.indexOf(MenuUI.SRTING_OPTION_ADD_GOODS) != -1) {
          _po = (PackageObject) Param.getInstance().hPackage.get(new Integer(Param.getInstance().personalPackage.getCellBoxIndex()));
          isDeal = true;
          if (Param.getInstance().bytDealGoods == 0) {
            if (_po.bytIsBind != 0) {
              isDeal = false;
            }
          } else if (_po.bytOperation != 1) {
            isDeal = false;
          }
          if (isDeal) {
            if (_po.shtPOnum > 1) {
              var84 = DialogUI.getInstance();
              MenuUI.getInstance().getClass();
              var84.setTwoNumber(MenuUI.STRING_CUE_INPUT_MONEY, _po.shtPOnum, 1, (byte) 0);
            } else {
              if (Param.getInstance().vDealMyProp == null) {
                Param.getInstance().vDealMyProp = new Hashtable();
              }
              if (Param.getInstance().vDealMyProp.size() < 6) {
                var83 = NetSend.getInstance();
                short var10003 = (short) _po.intPOindex;
                var83.sendDealGoods(Param.getInstance().bytDealGoods, _po.intId, var10003, (short) 1);
                DialogUI.getInstance().addDealProp(Param.getInstance().vDealMyProp, _po, (short) 1);
                DialogUI.getInstance().dealPackageTabIndex = -1;
                DialogUI.getInstance().setDealPackageMessage();
              } else {
                DCanvas.getInstance().addInformation("Không thể thêm nữa");
              }
            }
          } else {
            DCanvas var85 = DCanvas.getInstance();
            MenuUI.getInstance().getClass();
            var85.addInformation(MenuUI.STRING_CUE_NODEAL);
          }
        } else {
          DialogUI.getInstance().getClass();
          if (_option.indexOf(DialogUI.DEAL_REPEAL_GOODS) != -1) {
            if (Param.getInstance().vDealMyProp != null && Param.getInstance().vDealMyProp.containsKey(new Integer(DialogUI.getInstance().dealMyBox.getCellBoxIndex()))) {
              _po = (PackageObject) Param.getInstance().vDealMyProp.get(new Integer(DialogUI.getInstance().dealMyBox.getCellBoxIndex()));
              NetSend.getInstance().sendCancelDealGoods(_po.intId, DialogUI.getInstance().dealMyBox.getCellBoxIndex());
              Param.getInstance().vDealMyProp.remove(new Integer(DialogUI.getInstance().dealMyBox.getCellBoxIndex()));
              if (Param.getInstance().vDealMyProp.isEmpty()) {
                Param.getInstance().vDealMyProp = null;
              }
              DialogUI.getInstance().dealPackageTabIndex = -1;
              DialogUI.getInstance().setDealPackageMessage();
            }
          } else {
            DialogUI.getInstance().getClass();
            if (_option.indexOf(DialogUI.STRING_INPUT_GOLE) != -1) {
              if (ORPMe.Gold == 0) {
                DCanvas.getInstance().addInformation("Sò phải lớn hơn 0");
              } else {
                var84 = DialogUI.getInstance();
                DialogUI.getInstance().getClass();
                var84.setTwoNumber("Nhập sò", ORPMe.Gold, 1, (byte) 0);
              }
            } else {
              DialogUI.getInstance().getClass();
              if (_option.indexOf(DialogUI.DEAL_LOCK) != -1) {
                DialogUI.getInstance().dealIsMyLock = true;
                NetSend.getInstance().sendLockDeal();
              } else {
                DialogUI.getInstance().getClass();
                if (_option.indexOf(DialogUI.DEAL_OK) != -1) {
                  if (!DialogUI.getInstance().dealIsMyLock) {
                    DCanvas.getInstance().addInformation("Vui lòng khóa giao dịch trước");
                  } else if (!DialogUI.getInstance().dealIsPeerLock) {
                    DCanvas.getInstance().addInformation("Bên kia chưa khóa giao dịch, vui lòng đợi");
                  } else {
                    NetSend.getInstance().sendDeal((byte) 5, Param.getInstance().intDealID);
                  }
                }
              }
            }
          }
        }
      }
      break;
    case 10:
      if (MenuUI.getInstance().bytMoveType == 1) {
        MenuUI.getInstance().getClass();
        if (_option.indexOf(MenuUI.STRING_OPTION_SEE_KIND) == -1) {
          MenuUI.getInstance().getClass();
          if (_option.indexOf(MenuUI.STRING_OPTION_SEE_DETAILS) == -1) {
            MenuUI.getInstance().getClass();
            if (_option.indexOf(MenuUI.STRING_OPTION_ARM) != -1) {
              _po = (PackageObject) Param.getInstance().hPackage.get(new Integer(Param.getInstance().personalPackage.getCellBoxIndex()));
              if (_po.bytSeal == 1) {
                DCanvas.getInstance().addInformation("Không thể trang bị vật phẩm bị phong ấn");
              } else {
                DebugFrame.getInstance().logIn("byteEquipType:" + _po.byteEquipType);
                canEquip = false;
                if (_po.byteEquipPart > 0) {
                  canEquip = ORole.canEquipEquipment(ORPMe.ME.bytOccupation, _po.byteEquipPart);
                }
                if (_po.byteEquipType >= 10) {
                  canEquip = ORole.canEquipWeapon(ORPMe.ME.bytOccupation, _po.byteEquipType);
                }
                if (canEquip) {
                  if (_po.shtLevel > ORPMe.ME.shtLevel) {
                    DCanvas.getInstance().addInformation(STRING_CUE_NO_LV);
                  } else if (_po.bytOperation == 2 && _po.bytIsBind == 0) {
                    GameControl.getInstance().CreateState((byte) 7);
                    DialogUI.getInstance().setDialog((byte) 127, "Sau khi trang bị sẽ khóa vật phẩm, bạn có chắc muốn trang bị?", (byte) 2);
                  } else {
                    DCanvas.getInstance().setNetLoad(true);
                    NetSend.getInstance().sendFrameEquip((byte) 4, Param.getInstance().personalPackage.getCellBoxIndex(), _po.intId);
                  }
                } else {
                  sb = new StringBuffer();
                  sb.append(STRING_CUE_NO_ARM);
                  if (_po.byteEquipPart == 1) {
                    MenuUI.getInstance().getClass();
                    sb.append(MenuUI.STRING_OPTION_CLOTH);
                  } else if (_po.byteEquipPart == 2) {
                    MenuUI.getInstance().getClass();
                    sb.append(MenuUI.STRING_OPTION_SPAR);
                  } else if (_po.byteEquipPart == 3) {
                    MenuUI.getInstance().getClass();
                    sb.append(MenuUI.STRING_OPTION_WEIGHTY);
                  } else if (_po.byteEquipType == 1) {
                    MenuUI.getInstance().getClass();
                    sb.append(MenuUI.STRING_OPTION_BISHOU);
                  } else if (_po.byteEquipType == 2) {
                    MenuUI.getInstance().getClass();
                    sb.append(MenuUI.STRING_OPTION_CHUIZI);
                  } else if (_po.byteEquipType == 3) {
                    MenuUI.getInstance().getClass();
                    sb.append(MenuUI.STRING_OPTION_FAZHANG);
                  } else if (_po.byteEquipType == 4) {
                    MenuUI.getInstance().getClass();
                    sb.append(MenuUI.STRING_OPTION_GONGJIAN);
                  } else if (_po.byteEquipType == 5) {
                    MenuUI.getInstance().getClass();
                    sb.append(MenuUI.STRING_OPTION_JIAN);
                  }
                  DCanvas.getInstance().addInformation(sb.toString());
                }
              }
            } else {
              MenuUI.getInstance().getClass();
              if (_option.indexOf(MenuUI.STRING_OPTION_DICE) != -1) {
                _sb = new StringBuffer();
                MenuUI.getInstance().getClass();
                _sb.append(MenuUI.STRING_OPTION_DICE.substring(0, 1));
                MenuUI.getInstance().getClass();
                _sb.append(MenuUI.STRING_OPTION_DICE.substring(3));
                GameUI.getInstance().getClass();
                _sb.append(" ");
                _sb.append(((PackageObject) Param.getInstance().hPackage.get(new Integer(Param.getInstance().personalPackage.getCellBoxIndex()))).strName);
                GameUI.getInstance().getClass();
                _sb.append(" ");
                GameUI.getInstance().getClass();
                _sb.append("？");
                GameControl.getInstance().CreateState((byte) 7);
                DialogUI.getInstance().setDialog((byte) 122, _sb.toString(), (byte) 2);
              } else {
                MenuUI.getInstance().getClass();
                if (_option.indexOf(MenuUI.STRING_OPTION_SORT) != -1) {
                  DCanvas.getInstance().setNetLoad(true);
                  NetSend.getInstance().sendFrameEquip((byte) 5, Param.getInstance().personalPackage.getCellBoxIndex(), 0);
                } else {
                  MenuUI.getInstance().getClass();
                  if (_option.indexOf(MenuUI.STRING_OPTION_UP_BAG) != -1) {
                    _sb = new StringBuffer();
                    _sb.append(STRING_CUE_UP_BAG0);
                    _presentHole = ((Param.getInstance().packageBoxMaxNum - 16) / 8 + 1) * ((Param.getInstance().packageBoxMaxNum - 16) / 8 + 1) * 200;
                    _sb.append(_presentHole);
                    _sb.append(STRING_CUE_UP_BAG1);
                    MenuUI.getInstance().setTwoRect(_sb.toString(), 0, _move, (byte) 1, 1);
                  } else {
                    MenuUI.getInstance().getClass();
                    if (_option.indexOf(MenuUI.STRING_OPTION_ADD) == -1) {
                      MenuUI.getInstance().getClass();
                      if (_option.indexOf(MenuUI.SRTING_OPTION_ADD_GOODS) == -1) {
                        MenuUI.getInstance().getClass();
                        if (_option.indexOf(MenuUI.STRING_OPTION_STILETTO) != -1) {
                          if (Param.ASKING_ONCE) {
                            byte[] date = ((PackageObject) Param.getInstance().hPackage.get(new Integer(Param.getInstance().personalPackage.getCellBoxIndex()))).holeDate;
                            _presentHole = 0;
                            for (i = 0; i < date.length; ++i) {
                              if (date[i] != 0) {++_presentHole;
                              }
                            }
                            int _totleHole = Param.getInstance().bitHoleTime;
                            _bitHolePrice = Param.getInstance().EachHolePrice[_presentHole];
                            GameControl.getInstance().CreateState((byte) 7);
                            if (_presentHole + 1 < 10) {
                              DialogUI.getInstance().setDialog((byte) 103, "Bạn muốn đục lỗ thứ " + (_presentHole + 1) + ", tiêu hao [Đá Đục Lỗ] và " + _bitHolePrice + " sò, tỉ lệ thành công 100%, xác nhận đục？", (byte) 2);
                            } else {
                              DialogUI.getInstance().setDialog((byte) 103, "Bạn muốn đục lỗ thứ " + (_presentHole + 1) + ", tiêu hao [Đá Đục Lỗ] và " + _bitHolePrice + " sò, nếu thất bại sẽ mất vật phẩm, xác nhận đục？", (byte) 2);
                            }
                          } else {
                            DCanvas.getInstance().setNetLoad(true);
                            NetSend.getInstance().sendTimeAaking();
                          }
                        } else {
                          MenuUI.getInstance().getClass();
                          if (_option.indexOf(MenuUI.STRING_OPTION_INLAY) != -1) {
                            Param.getInstance().EquipIndex = Param.getInstance().personalPackage.getCellBoxIndex();
                            MenuUI.getInstance().getClass();
                            MenuUI.StrengthenState = 1;
                            MenuUI.getInstance().setState((byte) 11, "Khảm đá");
                          } else {
                            MenuUI.getInstance().getClass();
                            if (_option.indexOf(MenuUI.STRING_OPTION_EXTRACT) != -1) {
                              Param.getInstance().EquipIndex = Param.getInstance().personalPackage.getCellBoxIndex();
                              MenuUI.getInstance();
                              MenuUI.getInstance().getClass();
                              MenuUI.StrengthenState = 2;
                              MenuUI.getInstance().setState((byte) 11, "Khảm đá");
                            } else {
                              MenuUI.getInstance().getClass();
                              if (_option.indexOf(MenuUI.STRING_OPTION_MOVE) != -1) {
                                DCanvas.getInstance().addInformation("Tạm chưa mở");
                              }
                            }
                          }
                        }
                        break;
                      }
                    }
                    FormDes.getInstance().setChatAddProp_Equip(MenuUI.getInstance().bytMoveType, Param.getInstance().personalPackage.getCellBoxIndex());
                  }
                }
              }
            }
            break;
          }
        }
        _name = ((PackageObject) Param.getInstance().hPackage.get(new Integer(Param.getInstance().personalPackage.getCellBoxIndex()))).strName;
        canEquip = false;
        if (((PackageObject) Param.getInstance().hPackage.get(new Integer(Param.getInstance().personalPackage.getCellBoxIndex()))).shtStamina == 0) {
          _presentHole = 6579300;
        } else {
          _presentHole = ((PackageObject) Param.getInstance().hPackage.get(new Integer(Param.getInstance().personalPackage.getCellBoxIndex()))).intColor;
        }
        _info = ((PackageObject) Param.getInstance().hPackage.get(new Integer(Param.getInstance().personalPackage.getCellBoxIndex()))).strInfo;
        bytqlv = ((PackageObject) Param.getInstance().hPackage.get(new Integer(Param.getInstance().personalPackage.getCellBoxIndex()))).bytAggrandizementLv;
        if (_info.equals("")) {
          GameUI.getInstance().getEquioAttribute(Param.getInstance().hPackage, Param.getInstance().personalPackage.getCellBoxIndex());
          new FullInfo(_name + (bytqlv > 0 ? " +" + bytqlv: ""), _presentHole, this.bytState);
          FullInfo.getInstance().setFullRectMenu_Vector();
        } else {
          new FullInfo(_name, _presentHole, this.bytState);
          FullInfo.getInstance().setFullRectMenu(_info);
        }
      } else {
        _po = (PackageObject) Param.getInstance().hPackageEquip.get(new Integer(MenuUI.getInstance().rView.getViewCurrentIndex()));
        MenuUI.getInstance().getClass();
        if (_option.indexOf(MenuUI.STRING_OPTION_SEE_KIND) != -1) {
          if (_po.strInfo.equals("")) {
            GameUI.getInstance().getEquioAttribute(Param.getInstance().hPackageEquip, MenuUI.getInstance().rView.getViewCurrentIndex());
            new FullInfo(_po.strName + (_po.bytAggrandizementLv > 0 ? " +" + _po.bytAggrandizementLv: ""), _po.intColor, this.bytState);
            FullInfo.getInstance().setFullRectMenu_Vector();
          } else {
            new FullInfo(_po.strName, _po.intColor, this.bytState);
            FullInfo.getInstance().setFullRectMenu(_po.strInfo);
          }
        } else {
          MenuUI.getInstance().getClass();
          if (_option.indexOf(MenuUI.STRING_OPTION_UNLOAD) != -1) {
            if (Param.getInstance().hPackage != null && !Param.getInstance().hPackage.isEmpty() && Param.getInstance().hPackage.size() >= Param.getInstance().packageBoxMaxNum) {
              DCanvas.getInstance().addInformation(STRING_CUE_BAG_FILL);
            } else {
              DCanvas.getInstance().setNetLoad(true);
              NetSend.getInstance().sendFrameEquip((byte) 2, MenuUI.getInstance().rView.getViewCurrentIndex(), _po.intId);
            }
          } else {
            MenuUI.getInstance().getClass();
            if (_option.indexOf(MenuUI.STRING_OPTION_ADD) == -1) {
              MenuUI.getInstance().getClass();
              if (_option.indexOf(MenuUI.SRTING_OPTION_ADD_GOODS) == -1) {
                break;
              }
            }
            FormDes.getInstance().setChatAddProp_Equip(MenuUI.getInstance().bytMoveType, MenuUI.getInstance().rView.getViewCurrentIndex());
          }
        }
      }
      break;
    case 31:
      MenuUI.getInstance().getClass();
      if (_option.indexOf(MenuUI.STR_OPTION_MIAL_SEND) != -1) {
        var83 = NetSend.getInstance();
        MenuUI.getInstance().getClass();
        var83.sendNpcMoveOption((short) 3, (short) 0, 0);
      } else {
        Param.getInstance().bytPopRectStep = 0;
        NetSend.getInstance().sendNpcMoveOption(_move, (short) 0, 0);
      }
      break;
    case 33:
      if (Param.getInstance().hPackage == null) {
        return;
      }
      ifLine = false;
      short _imgid;
      if (MenuUI.getInstance().bytMoveType == 1) {
        _id = ((PackageObject) Param.getInstance().hPackage.get(new Integer(MenuUI.getInstance().getPropRectMove()))).petKey;
        _imgid = ((PackageObject) Param.getInstance().hPackage.get(new Integer(MenuUI.getInstance().getPropRectMove()))).shtPngId;
        _statge = ((PackageObject) Param.getInstance().hPackage.get(new Integer(MenuUI.getInstance().getPropRectMove()))).shtStage;
        _type = (byte)((PackageObject) Param.getInstance().hPackage.get(new Integer(MenuUI.getInstance().getPropRectMove()))).shtType;
        i = ((PackageObject) Param.getInstance().hPackage.get(new Integer(MenuUI.getInstance().getPropRectMove()))).value;
      } else {
        _id = ((PackageObject) ORPMe.ME.hPackagePet.get(new Integer(MenuUI.getInstance().bytRoleMove - 8))).petKey;
        _imgid = ((PackageObject) ORPMe.ME.hPackagePet.get(new Integer(MenuUI.getInstance().bytRoleMove - 8))).shtPngId;
        _statge = ((PackageObject) ORPMe.ME.hPackagePet.get(new Integer(MenuUI.getInstance().bytRoleMove - 8))).shtStage;
        _type = (byte)((PackageObject) ORPMe.ME.hPackagePet.get(new Integer(MenuUI.getInstance().bytRoleMove - 8))).shtType;
        i = ((PackageObject) ORPMe.ME.hPackagePet.get(new Integer(MenuUI.getInstance().bytRoleMove - 8))).value;
      }
      ORPlayer.itSelectPetId = _id;
      if (_option.indexOf("Thuộc Tính Trân Thú") != -1) {
        Macro.PET_PROP_CHANGE = -1;
        MenuUI.getInstance().setState((byte) - 1, "Sủng vật");
        DCanvas.getInstance().setNetLoad(true);
        NetSend.getInstance().sendPetProp(_id);
      } else if (_option.indexOf("Vật Phẩm Trân Thú") != -1) {
        Macro.PET_PROP_CHANGE = 2;
        MenuUI.getInstance().setState((byte) 58, " ");
        DCanvas.getInstance().setNetLoad(true);
        NetSend.getInstance().sendPetPack((byte) 1, _id, (byte) 1, 1956);
      } else if (_option.indexOf("Kỹ Năng Trân Thú") != -1) {
        DCanvas.getInstance().setNetLoad(true);
        NetSend.getInstance().sendPetSkill(_id);
      } else if (_option.indexOf("Triệu hoán sủng vật") != -1) {
        ORPMe.ME.intPetId = _id;
        MenuUI.getInstance().setPetList();
        NetSend.getInstance().sendPetHandle((byte) 2, _id);
        if (_statge != 0 && _type == 2) {
          Macro.OPEN_AI = false;
        }
      } else if (_option.indexOf("Thu hồi sủng vật") != -1) {
        ORPMe.ME.delPet();
        ORPMe.ME.intPetId = 0;
        MenuUI.getInstance().setPetList();
        NetSend.getInstance().sendPetHandle((byte) 3, _id);
        if (_statge != 0 && _type == 2) {
          Macro.OPEN_AI = false;
        }
      } else if (_option.indexOf("Đổi Tên") != -1) {
        FormDes.getInstance().showForm((byte) - 66);
      } else if (_option.indexOf("Phóng Sinh Trân Thú") != -1) {
        _name = ((PackageObject) Param.getInstance().hPackage.get(new Integer(MenuUI.getInstance().getPropRectMove()))).strName;
        sb = new StringBuffer();
        sb.append("Xác nhận phóng sinh ");
        sb.append(_name);
        sb.append(" ");
        GameUI.getInstance().getClass();
        sb.append("？");
        DCanvas.getInstance().setNetLoad(true);
        NetSend.getInstance().sendPetHandle((byte) 4, _id);
        MenuUI.getInstance().setTwoRect(sb.toString(), -1, _move, (byte) 1, -1);
      } else if (_option.indexOf("Bán Vật Phẩm") != -1) {
        DCanvas.getInstance().setNetLoad(true);
        NetSend.getInstance().sendPetHandle_Sale((byte) 6);
        ORPMe.ME.playerFollowPet.pushTask((byte) 3, (byte) 3);
      } else if (_option.indexOf("Cài Đặt Bán") != -1) {
        MenuUI.getInstance().bytTaskTempMove = (byte) MenuUI.getInstance().shtOneMenuMove;
        MenuUI.getInstance().bytTaskTempRoll = (byte) MenuUI.getInstance().shtOneMenuRoll;
        MenuUI.getInstance().setState((byte) - 37, "Cài Đặt Bán");
      } else if (_option.indexOf("Điểm Tiến Hóa") != -1) {
        DCanvas.getInstance().setNetLoad(true);
        NetSend.getInstance().sendPetPoint(_id, (byte) 3, 2);
      } else if (_option.indexOf("进		  化") != -1) {
        DCanvas.getInstance().setNetLoad(true);
        NetSend.getInstance().sendPetExperience(_id, (byte) 2);
      } else if (_option.indexOf("Sủng vật thu hồi") != -1) {
        ORPMe.ME.delPet();
        ORPMe.ME.intPetId = 0;
        MenuUI.getInstance().setPetList();
        NetSend.getInstance().sendPetHandle((byte) 3, _id);
      } else if (_option.indexOf("Sủng vật chiến đấu") != -1) {
        if (_statge != 0 && _type == 2) {
          NetSend.getInstance().sendPetHandle((byte) 9, _id);
          Macro.OPEN_AI = true;
        }
        Macro.is_fight_id = _id;
      }
      break;
    case 34:
      sb = null;
      if (Param.getInstance().vCommonList != null) {
        TeamObject _to = (TeamObject) Param.getInstance().vCommonList.elementAt(MenuUI.getInstance().getOneMove());
        MenuUI.getInstance().getClass();
        if (_option.indexOf(MenuUI.STRING_OPTION_SEE) != -1) {
          MenuUI.getInstance().getClass();
          if (!seeRoleFull(_to.intId, _to.strName)) new FullInfo(MenuUI.STRING_SEE_ROLE_BASIC, 0, this.bytState);
          ifLine = _to.blnIsOnLine;
          if (ifLine) {
            NetSend.getInstance().sendRoleSee((byte) 1, _to.intId, "");
          } else {
            NetSend.getInstance().sendRoleOffLineSee(_to.strName);
          }
        } else {
          MenuUI.getInstance().getClass();
          if (_option.indexOf(MenuUI.STRING_OPTION_GONGHUI) != -1) {
            var82 = FormDes.getInstance();
            MenuUI.getInstance().getClass();
            var82.strTitle = MenuUI.STRING_OPTION_GONGHUI;
            FormDes.getInstance().showForm((byte) 20);
          } else {
            MenuUI.getInstance().getClass();
            if (_option.indexOf(MenuUI.STRING_OPTION_SINGLE) != -1) {
              FormDes.getInstance().setSingleChat(_to.strName);
            } else {
              MenuUI.getInstance().getClass();
              if (_option.indexOf(MenuUI.STRING_OPTION_TROOP_INVITE) != -1) {
                NetSend.getInstance().sendTeam_add(_to.strName);
              } else {
                MenuUI.getInstance().getClass();
                if (_option.indexOf(MenuUI.STRING_OPTION_FRIEND) != -1) {
                  NetSend.getInstance().sendHailFellow((byte) 2, (byte) 1, _to.strName);
                } else {
                  MenuUI.getInstance().getClass();
                  if (_option.indexOf(MenuUI.STRING_OPTION_ADD_HEIMING) != -1) {
                    NetSend.getInstance().sendHailFellow((byte) 2, (byte) 2, _to.strName);
                  } else {
                    MenuUI.getInstance().getClass();
                    if (_option.indexOf(MenuUI.STRING_OPTION_MANAGE) != -1) {
                      if (ORPMe.ME.bytOfficialRank == 1) {
                        DCanvas.getInstance().addInformation("Bạn không có thẩm quyền");
                      } else {
                        String[] _strprop = (String[]) null;
                        Vector _v = new Vector();
                        if (ORPMe.ME.bytOfficialRank == 3) {
                          if (!_to.strName.equals(ORPMe.ME.strNickName)) {
                            if (_to.bytTroopRank == 1) {
                              MenuUI.getInstance().getClass();
                              _v.addElement(MenuUI.STRING_OPINT_PROMOTE);
                            }
                            if (_to.bytTroopRank == 2) {
                              MenuUI.getInstance().getClass();
                              _v.addElement(MenuUI.STRING_OPINT_REDUCE);
                            }
                            MenuUI.getInstance().getClass();
                            _v.addElement(MenuUI.STRING_OPINT_REJECT);
                          }
                          MenuUI.getInstance().getClass();
                          _v.addElement(MenuUI.STRING_OPINT_UPGRADE);
                        } else if (ORPMe.ME.bytOfficialRank == 2) {
                          MenuUI.getInstance().getClass();
                          _v.addElement(MenuUI.STRING_OPINT_REJECT);
                        }
                        _strprop = new String[_v.size()];
                        for (_statge = 0; _statge < _v.size(); ++_statge) {
                          _strprop[_statge] = (String) _v.elementAt(_statge);
                        }
                        isDelCurState = false;
                        this.init();
                        this.setHandleOption((byte) 5, this.bytState, _strprop);
                      }
                    } else {
                      MenuUI.getInstance().getClass();
                      if (_option.indexOf(MenuUI.STRING_OPTION_INFROMATION) != -1) {
                        DCanvas.getInstance().setNetLoad(true);
                        NetSend.getInstance().sendConsortia((byte) 8, (byte) 0, 0);
                      } else {
                        MenuUI.getInstance().getClass();
                        if (_option.indexOf(MenuUI.STRING_OPINT_EXIT) != -1) {
                          GameControl.getInstance().CreateState((byte) 7);
                          DialogUI.getInstance().setDialog(this.bytState, "Bạn có muốn thoát khỏi " + ORPMe.ME.strConsortia + " không？", (byte) 2);
                          Param.getInstance().bytConsortiaType = 0;
                        } else {
                          MenuUI.getInstance().getClass();
                          if (_option.indexOf(MenuUI.STRING_OPINT_PROMOTE) != -1) {
                            GameControl.getInstance().CreateState((byte) 7);
                            DialogUI.getInstance().setDialog(this.bytState, "Bạn có muốn phong " + _to.strName + " làm đội phó？", (byte) 2);
                            Param.getInstance().bytConsortiaType = 1;
                          } else {
                            MenuUI.getInstance().getClass();
                            if (_option.indexOf(MenuUI.STRING_OPINT_REDUCE) != -1) {
                              GameControl.getInstance().CreateState((byte) 7);
                              DialogUI.getInstance().setDialog(this.bytState, "Bạn có muốn phong " + _to.strName + "làm người hộ trợ？", (byte) 2);
                              Param.getInstance().bytConsortiaType = 2;
                            } else {
                              MenuUI.getInstance().getClass();
                              if (_option.indexOf(MenuUI.STRING_OPINT_REJECT) != -1) {
                                GameControl.getInstance().CreateState((byte) 7);
                                DialogUI.getInstance().setDialog(this.bytState, "Bạn có muốn đuổi " + _to.strName + " ra khỏi bang không？", (byte) 2);
                                Param.getInstance().bytConsortiaType = 3;
                              } else {
                                MenuUI.getInstance().getClass();
                                if (_option.indexOf(MenuUI.STRING_OPINT_UPGRADE) != -1) {
                                  if (ORPMe.ME.ConsortiaLevel >= 3) {
                                    DCanvas.getInstance().addInformation("Đã đạt cấp độ cao nhất");
                                  } else {
                                    GameControl.getInstance().CreateState((byte) 7);
                                    DialogUI.getInstance().setDialog(this.bytState, "Bạn muốn nâng Bang bên cấp: " + (ORPMe.ME.ConsortiaLevel + 1) + "（" + ORPMe.ME.UpgradeMember[ORPMe.ME.ConsortiaLevel - 1] + " người）" + "Tiêu hao" + ORPMe.ME.UpgradeConsortia[ORPMe.ME.ConsortiaLevel - 1] + " sò？", (byte) 2);
                                    Param.getInstance().bytConsortiaType = 4;
                                  }
                                }
                              }
                            }
                          }
                        }
                      }
                    }
                  }
                }
              }
            }
          }
        }
      }
      break;
    case 35:
      _troopto = null;
      if (Param.getInstance().vTeam != null) {
        _troopto = (TeamObject) Param.getInstance().vTeam.elementAt(MenuUI.getInstance().getTeamPlayerMove(MenuUI.getInstance().bytChatTeam));
      }
      MenuUI.getInstance().getClass();
      if (_option.indexOf(MenuUI.STRING_OPTION_SEE) != -1) {
        MenuUI.getInstance().getClass();
        if (!seeRoleFull(_troopto.intId, _troopto.strName)) new FullInfo(MenuUI.STRING_SEE_ROLE_BASIC, 0, this.bytState);
        DCanvas.getInstance().setNetLoad(true);
        NetSend.getInstance().sendRoleSee((byte) 1, _troopto.intId, "");
      } else {
        MenuUI.getInstance().getClass();
        if (_option.indexOf(MenuUI.STRING_OPTION_TROOP_INVITE) != -1) {
          var82 = FormDes.getInstance();
          MenuUI.getInstance().getClass();
          var82.strTitle = MenuUI.STRING_OPTION_TROOP_INVITE;
          FormDes.getInstance().showForm((byte) 20);
        } else {
          MenuUI.getInstance().getClass();
          if (_option.indexOf(MenuUI.STRING_OPTION_CESSION_CAPTAIN) != -1) {
            DCanvas.getInstance().setNetLoad(true);
            NetSend.getInstance().sendTeam_option((byte) 5, _troopto.intId);
          } else {
            MenuUI.getInstance().getClass();
            if (_option.indexOf(MenuUI.STRING_OPTION_DEL_MEMBER) != -1) {
              DCanvas.getInstance().setNetLoad(true);
              NetSend.getInstance().sendTeam_option((byte) 7, _troopto.intId);
            } else {
              MenuUI.getInstance().getClass();
              if (_option.indexOf(MenuUI.STRING_OPTION_SEVER_TROOP) != -1) {
                DCanvas.getInstance().setNetLoad(true);
                NetSend.getInstance().sendTeam_Leave();
              } else {
                MenuUI.getInstance().getClass();
                if (_option.indexOf("Bổ nhiệm trợ thủ") != -1) {
                  DCanvas.getInstance().setNetLoad(true);
                  NetSend.getInstance().sendTeam_option((byte) 3, _troopto.intId);
                } else {
                  MenuUI.getInstance().getClass();
                  if (_option.indexOf(MenuUI.STRING_OPTION_CANCEL_AIDE) != -1) {
                    DCanvas.getInstance().setNetLoad(true);
                    NetSend.getInstance().sendTeam_option((byte) 4, _troopto.intId);
                  } else {
                    MenuUI.getInstance().getClass();
                    if (_option.indexOf(MenuUI.STRING_OPTION_TROOP_PLACE) != -1) {
                      _sb = new StringBuffer();
                      _sb.append("Thay đổi đội hình người chơi hiện tại？");
                      GameControl.getInstance().CreateState((byte) 7);
                      DialogUI.getInstance().setDialog(this.bytState, _sb.toString(), (byte) 2);
                    } else {
                      MenuUI.getInstance().getClass();
                      if (_option.indexOf(MenuUI.STRING_OPTION_FRIEND) != -1) {
                        NetSend.getInstance().sendHailFellow((byte) 2, (byte) 1, _troopto.strName);
                      } else {
                        MenuUI.getInstance().getClass();
                        if (_option.indexOf(MenuUI.STRING_OPTION_SINGLE) != -1) {
                          FormDes.getInstance().setSingleChat(_troopto.strName);
                        }
                      }
                    }
                  }
                }
              }
            }
          }
        }
      }
      break;
    case 36:
      MenuUI.getInstance().getClass();
      if (_option.indexOf(MenuUI.STRING_OPTION_SEE_KIND) == -1) {
        MenuUI.getInstance().getClass();
        if (_option.indexOf(MenuUI.STRING_OPTION_SEE_DETAILS) == -1) {
          MenuUI.getInstance().getClass();
          if (_option.indexOf(MenuUI.STRING_OPTION_SORT) != -1) {
            DCanvas.getInstance().setNetLoad(true);
            NetSend.getInstance().sendFrameLeechdom((byte) 5, Param.getInstance().personalPackage.getCellBoxIndex(), 0);
          } else {
            MenuUI.getInstance().getClass();
            if (_option.indexOf(MenuUI.STRING_OPTION_USE) != -1) {
              DCanvas.getInstance().setNetLoad(true);
              NetSend.getInstance().sendFrameLeechdom((byte) 2, Param.getInstance().personalPackage.getCellBoxIndex(), ((PackageObject) Param.getInstance().hPackage.get(new Integer(Param.getInstance().personalPackage.getCellBoxIndex()))).intId);
            } else {
              MenuUI.getInstance().getClass();
              if (_option.indexOf(MenuUI.STRING_OPTION_KEY) != -1) {
                MenuUI.getInstance().setTwoKeyRect(((PackageObject) Param.getInstance().hPackage.get(new Integer(Param.getInstance().personalPackage.getCellBoxIndex()))).strName, ((PackageObject) Param.getInstance().hPackage.get(new Integer(Param.getInstance().personalPackage.getCellBoxIndex()))).shtIcon, ((PackageObject) Param.getInstance().hPackage.get(new Integer(Param.getInstance().personalPackage.getCellBoxIndex()))).intColor);
              } else {
                MenuUI.getInstance().getClass();
                if (_option.indexOf(MenuUI.STRING_OPTION_DICE) != -1) {
                  _sb = new StringBuffer();
                  MenuUI.getInstance().getClass();
                  _sb.append(MenuUI.STRING_OPTION_DICE.substring(0, 1));
                  MenuUI.getInstance().getClass();
                  _sb.append(MenuUI.STRING_OPTION_DICE.substring(3));
                  GameUI.getInstance().getClass();
                  _sb.append(" ");
                  _sb.append(((PackageObject) Param.getInstance().hPackage.get(new Integer(Param.getInstance().personalPackage.getCellBoxIndex()))).strName);
                  GameUI.getInstance().getClass();
                  _sb.append(" ");
                  GameUI.getInstance().getClass();
                  _sb.append("？");
                  GameControl.getInstance().CreateState((byte) 7);
                  DialogUI.getInstance().setDialog((byte) 123, _sb.toString(), (byte) 2);
                } else {
                  MenuUI.getInstance().getClass();
                  if (_option.indexOf(MenuUI.STRING_OPTION_UP_BAG) != -1) {
                    _sb = new StringBuffer();
                    _sb.append(STRING_CUE_UP_BAG0);
                    _presentHole = ((Param.getInstance().packageBoxMaxNum - 16) / 8 + 1) * ((Param.getInstance().packageBoxMaxNum - 16) / 8 + 1) * 200;
                    _sb.append(_presentHole);
                    _sb.append(STRING_CUE_UP_BAG1);
                    MenuUI.getInstance().setTwoRect(_sb.toString(), 0, _move, (byte) 1, 1);
                  } else {
                    MenuUI.getInstance().getClass();
                    if (_option.indexOf(MenuUI.SRTING_OPTION_ADD_GOODS) != -1) {
                      FormDes.getInstance().setChatAddProp(this.bytState, Param.getInstance().personalPackage.getCellBoxIndex());
                    }
                  }
                }
              }
            }
          }
          break;
        }
      }
      _name = ((PackageObject) Param.getInstance().hPackage.get(new Integer(Param.getInstance().personalPackage.getCellBoxIndex()))).strName;
      canEquip = false;
      if (((PackageObject) Param.getInstance().hPackage.get(new Integer(Param.getInstance().personalPackage.getCellBoxIndex()))).shtStamina == 0) {
        _presentHole = 6579300;
      } else {
        _presentHole = ((PackageObject) Param.getInstance().hPackage.get(new Integer(Param.getInstance().personalPackage.getCellBoxIndex()))).intColor;
      }
      _info = ((PackageObject) Param.getInstance().hPackage.get(new Integer(Param.getInstance().personalPackage.getCellBoxIndex()))).strInfo;
      bytqlv = ((PackageObject) Param.getInstance().hPackage.get(new Integer(Param.getInstance().personalPackage.getCellBoxIndex()))).bytAggrandizementLv;
      if (_info.equals("")) {
        GameUI.getInstance().getEquioAttribute(Param.getInstance().hPackage, Param.getInstance().personalPackage.getCellBoxIndex());
        new FullInfo(_name + (bytqlv > 0 ? " +" + bytqlv: ""), _presentHole, this.bytState);
        FullInfo.getInstance().setFullRectMenu_Vector();
      } else {
        new FullInfo(_name, _presentHole, this.bytState);
        FullInfo.getInstance().setFullRectMenu(_info);
      }
      break;
    case 37:
      MenuUI.getInstance().getClass();
      if (_option.indexOf(MenuUI.STRING_OPTION_SEE_KIND) == -1) {
        MenuUI.getInstance().getClass();
        if (_option.indexOf(MenuUI.STRING_OPTION_SEE_DETAILS) == -1) {
          MenuUI.getInstance().getClass();
          if (_option.indexOf(MenuUI.STRING_OPTION_SORT) != -1) {
            DCanvas.getInstance().setNetLoad(true);
            NetSend.getInstance().sendFrameStuff((byte) 3, Param.getInstance().personalPackage.getCellBoxIndex(), 0);
          } else {
            MenuUI.getInstance().getClass();
            if (_option.indexOf(MenuUI.STRING_OPTION_DICE) != -1) {
              _sb = new StringBuffer();
              MenuUI.getInstance().getClass();
              _sb.append(MenuUI.STRING_OPTION_DICE.substring(0, 1));
              MenuUI.getInstance().getClass();
              _sb.append(MenuUI.STRING_OPTION_DICE.substring(3));
              GameUI.getInstance().getClass();
              _sb.append(" ");
              _sb.append(((PackageObject) Param.getInstance().hPackage.get(new Integer(Param.getInstance().personalPackage.getCellBoxIndex()))).strName);
              GameUI.getInstance().getClass();
              _sb.append(" ");
              GameUI.getInstance().getClass();
              _sb.append("？");
              GameControl.getInstance().CreateState((byte) 7);
              DialogUI.getInstance().setDialog((byte) 124, _sb.toString(), (byte) 2);
            } else {
              MenuUI.getInstance().getClass();
              if (_option.indexOf(MenuUI.STRING_OPTION_UP_BAG) != -1) {
                _sb = new StringBuffer();
                _sb.append(STRING_CUE_UP_BAG0);
                _presentHole = ((Param.getInstance().packageBoxMaxNum - 16) / 8 + 1) * ((Param.getInstance().packageBoxMaxNum - 16) / 8 + 1) * 200;
                _sb.append(_presentHole);
                _sb.append(STRING_CUE_UP_BAG1);
                MenuUI.getInstance().setTwoRect(_sb.toString(), 0, _move, (byte) 1, 1);
              } else {
                MenuUI.getInstance().getClass();
                if (_option.indexOf(MenuUI.SRTING_OPTION_ADD_GOODS) != -1) {
                  FormDes.getInstance().setChatAddProp(this.bytState, Param.getInstance().personalPackage.getCellBoxIndex());
                }
              }
            }
          }
          break;
        }
      }
      _name = ((PackageObject) Param.getInstance().hPackage.get(new Integer(Param.getInstance().personalPackage.getCellBoxIndex()))).strName;
      canEquip = false;
      if (((PackageObject) Param.getInstance().hPackage.get(new Integer(Param.getInstance().personalPackage.getCellBoxIndex()))).shtStamina == 0) {
        _presentHole = 6579300;
      } else {
        _presentHole = ((PackageObject) Param.getInstance().hPackage.get(new Integer(Param.getInstance().personalPackage.getCellBoxIndex()))).intColor;
      }
      _info = ((PackageObject) Param.getInstance().hPackage.get(new Integer(Param.getInstance().personalPackage.getCellBoxIndex()))).strInfo;
      bytqlv = ((PackageObject) Param.getInstance().hPackage.get(new Integer(Param.getInstance().personalPackage.getCellBoxIndex()))).bytAggrandizementLv;
      if (_info.equals("")) {
        GameUI.getInstance().getEquioAttribute(Param.getInstance().hPackage, Param.getInstance().personalPackage.getCellBoxIndex());
        new FullInfo(_name + (bytqlv > 0 ? " +" + bytqlv: ""), _presentHole, this.bytState);
        FullInfo.getInstance().setFullRectMenu_Vector();
      } else {
        new FullInfo(_name, _presentHole, this.bytState);
        FullInfo.getInstance().setFullRectMenu(_info);
      }
      break;
    case 38:
      _po = (PackageObject) Param.getInstance().hPackage.get(new Integer(Param.getInstance().personalPackage.getCellBoxIndex()));
      MenuUI.getInstance().getClass();
      if (_option.indexOf(MenuUI.STRING_OPTION_SEE_KIND) == -1) {
        MenuUI.getInstance().getClass();
        if (_option.indexOf(MenuUI.STRING_OPTION_SEE_DETAILS) == -1) {
          MenuUI.getInstance().getClass();
          if (_option.indexOf(MenuUI.STRING_OPTION_SORT) != -1) {
            DCanvas.getInstance().setNetLoad(true);
            NetSend.getInstance().sendFrameTaskprop((byte) 5, Param.getInstance().personalPackage.getCellBoxIndex(), 0);
          } else {
            MenuUI.getInstance().getClass();
            if (_option.indexOf(MenuUI.STRING_OPTION_USE) != -1) {
              DCanvas.getInstance().setNetLoad(true);
              NetSend.getInstance().sendFrameTaskprop((byte) 2, Param.getInstance().personalPackage.getCellBoxIndex(), _po.intId);
            } else {
              MenuUI.getInstance().getClass();
              if (_option.indexOf(MenuUI.STRING_OPTION_KEY) != -1) {
                MenuUI.getInstance().setTwoKeyRect(_po.strName, _po.shtIcon, _po.intColor);
              } else {
                MenuUI.getInstance().getClass();
                if (_option.indexOf(MenuUI.STRING_OPTION_DICE) != -1) {
                  sb = new StringBuffer();
                  MenuUI.getInstance().getClass();
                  sb.append(MenuUI.STRING_OPTION_DICE.substring(0, 1));
                  MenuUI.getInstance().getClass();
                  sb.append(MenuUI.STRING_OPTION_DICE.substring(3));
                  GameUI.getInstance().getClass();
                  sb.append(" ");
                  sb.append(_po.strName);
                  GameUI.getInstance().getClass();
                  sb.append(" ");
                  GameUI.getInstance().getClass();
                  sb.append("？");
                  GameControl.getInstance().CreateState((byte) 7);
                  DialogUI.getInstance().setDialog((byte) 125, sb.toString(), (byte) 2);
                } else {
                  MenuUI.getInstance().getClass();
                  if (_option.indexOf(MenuUI.SRTING_OPTION_ADD_GOODS) != -1) {
                    FormDes.getInstance().setChatAddProp(this.bytState, Param.getInstance().personalPackage.getCellBoxIndex());
                  }
                }
              }
            }
          }
          break;
        }
      }
      _info = ((PackageObject) Param.getInstance().hPackage.get(new Integer(Param.getInstance().personalPackage.getCellBoxIndex()))).strName;
      isDeal = false;
      if (((PackageObject) Param.getInstance().hPackage.get(new Integer(Param.getInstance().personalPackage.getCellBoxIndex()))).shtStamina == 0) {
        i = 6579300;
      } else {
        i = ((PackageObject) Param.getInstance().hPackage.get(new Integer(Param.getInstance().personalPackage.getCellBoxIndex()))).intColor;
      }
      name = ((PackageObject) Param.getInstance().hPackage.get(new Integer(Param.getInstance().personalPackage.getCellBoxIndex()))).strInfo;
      bytqlv = ((PackageObject) Param.getInstance().hPackage.get(new Integer(Param.getInstance().personalPackage.getCellBoxIndex()))).bytAggrandizementLv;
      if (name.equals("")) {
        GameUI.getInstance().getEquioAttribute(Param.getInstance().hPackage, Param.getInstance().personalPackage.getCellBoxIndex());
        new FullInfo(_info + (bytqlv > 0 ? " +" + bytqlv: ""), i, this.bytState);
        FullInfo.getInstance().setFullRectMenu_Vector();
      } else {
        new FullInfo(_info, i, this.bytState);
        FullInfo.getInstance().setFullRectMenu(name);
      }
      break;
    case 39:
      MenuUI.getInstance().getClass();
      if (_option.indexOf(MenuUI.STRING_OPTION_SEE_KIND) == -1) {
        MenuUI.getInstance().getClass();
        if (_option.indexOf(MenuUI.STRING_OPTION_SEE_DETAILS) == -1) {
          MenuUI.getInstance().getClass();
          if (_option.indexOf(MenuUI.STRING_OPTION_SORT) != -1) {
            DCanvas.getInstance().setNetLoad(true);
            NetSend.getInstance().sendFramePeculiar((byte) 5, Param.getInstance().personalPackage.getCellBoxIndex(), 0, -1, (byte) 0);
          } else {
            MenuUI.getInstance().getClass();
            if (_option.indexOf(MenuUI.STRING_OPTION_USE) != -1) {
              DCanvas.getInstance().setNetLoad(true);
              NetSend.getInstance().sendFramePeculiar((byte) 2, Param.getInstance().personalPackage.getCellBoxIndex(), ((PackageObject) Param.getInstance().hPackage.get(new Integer(Param.getInstance().personalPackage.getCellBoxIndex()))).intId, ORPlayer.itSelectPetId, (byte) 3);
            } else {
              MenuUI.getInstance().getClass();
              if (_option.indexOf(MenuUI.STRING_OPTION_KEY) != -1) {
                MenuUI.getInstance().setTwoKeyRect(((PackageObject) Param.getInstance().hPackage.get(new Integer(Param.getInstance().personalPackage.getCellBoxIndex()))).strName, ((PackageObject) Param.getInstance().hPackage.get(new Integer(Param.getInstance().personalPackage.getCellBoxIndex()))).shtIcon, ((PackageObject) Param.getInstance().hPackage.get(new Integer(Param.getInstance().personalPackage.getCellBoxIndex()))).intColor);
              } else {
                MenuUI.getInstance().getClass();
                if (_option.indexOf(MenuUI.STRING_OPTION_DICE) != -1) {
                  _sb = new StringBuffer();
                  MenuUI.getInstance().getClass();
                  _sb.append(MenuUI.STRING_OPTION_DICE.substring(0, 1));
                  MenuUI.getInstance().getClass();
                  _sb.append(MenuUI.STRING_OPTION_DICE.substring(3));
                  GameUI.getInstance().getClass();
                  _sb.append(" ");
                  _sb.append(((PackageObject) Param.getInstance().hPackage.get(new Integer(Param.getInstance().personalPackage.getCellBoxIndex()))).strName);
                  GameUI.getInstance().getClass();
                  _sb.append(" ");
                  GameUI.getInstance().getClass();
                  _sb.append("？");
                  GameControl.getInstance().CreateState((byte) 7);
                  DialogUI.getInstance().setDialog((byte) 126, _sb.toString(), (byte) 2);
                } else {
                  MenuUI.getInstance().getClass();
                  if (_option.indexOf(MenuUI.STRING_OPTION_UP_BAG) != -1) {
                    _sb = new StringBuffer();
                    _sb.append(STRING_CUE_UP_BAG0);
                    _presentHole = ((Param.getInstance().packageBoxMaxNum - 16) / 8 + 1) * ((Param.getInstance().packageBoxMaxNum - 16) / 8 + 1) * 200;
                    _sb.append(_presentHole);
                    _sb.append(STRING_CUE_UP_BAG1);
                    MenuUI.getInstance().setTwoRect(_sb.toString(), 0, _move, (byte) 1, 1);
                  } else {
                    MenuUI.getInstance().getClass();
                    if (_option.indexOf(MenuUI.SRTING_OPTION_ADD_GOODS) != -1) {
                      FormDes.getInstance().setChatAddProp(this.bytState, Param.getInstance().personalPackage.getCellBoxIndex());
                    }
                  }
                }
              }
            }
          }
          break;
        }
      }
      _name = ((PackageObject) Param.getInstance().hPackage.get(new Integer(Param.getInstance().personalPackage.getCellBoxIndex()))).strName;
      canEquip = false;
      if (((PackageObject) Param.getInstance().hPackage.get(new Integer(Param.getInstance().personalPackage.getCellBoxIndex()))).shtStamina == 0) {
        _presentHole = 6579300;
      } else {
        _presentHole = ((PackageObject) Param.getInstance().hPackage.get(new Integer(Param.getInstance().personalPackage.getCellBoxIndex()))).intColor;
      }
      _info = ((PackageObject) Param.getInstance().hPackage.get(new Integer(Param.getInstance().personalPackage.getCellBoxIndex()))).strInfo;
      bytqlv = ((PackageObject) Param.getInstance().hPackage.get(new Integer(Param.getInstance().personalPackage.getCellBoxIndex()))).bytAggrandizementLv;
      if (_info.equals("")) {
        GameUI.getInstance().getEquioAttribute(Param.getInstance().hPackage, Param.getInstance().personalPackage.getCellBoxIndex());
        new FullInfo(_name + (bytqlv > 0 ? " +" + bytqlv: ""), _presentHole, this.bytState);
        FullInfo.getInstance().setFullRectMenu_Vector();
      } else {
        new FullInfo(_name, _presentHole, this.bytState);
        FullInfo.getInstance().setFullRectMenu(_info);
      }
      break;
    case 42:
      MenuUI.getInstance().getClass();
      if (_option.indexOf(MenuUI.STRING_OPTION_TALK) != -1) {
        FormDes.getInstance().showForm((byte) 40);
      } else {
        MenuUI.getInstance().getClass();
        String _tempname;
        if (_option.indexOf(MenuUI.STRING_OPTION_SINGLE) != -1) {
          _tempname = "";
          var10000 = Param.getInstance().bytChatNoteType;
          Param.getInstance().getClass();
          if (var10000 == 0) {
            _tempname = ((ChatContent)((Vector) Param.getInstance().vChatNote.elementAt(MenuUI.getInstance().getOneMove())).elementAt(0)).name;
          } else {
            var10000 = Param.getInstance().bytChatNoteType;
            Param.getInstance().getClass();
            if (var10000 == 2) {
              _tempname = ((ChatContent)((Vector) Param.getInstance().vChatRaceNote.elementAt(MenuUI.getInstance().getOneMove())).elementAt(0)).name;
            } else {
              var10000 = Param.getInstance().bytChatNoteType;
              Param.getInstance().getClass();
              if (var10000 == 6) {
                _tempname = ((ChatContent)((Vector) Param.getInstance().vChatSingleNote.elementAt(MenuUI.getInstance().getOneMove())).elementAt(0)).name;
              } else {
                var10000 = Param.getInstance().bytChatNoteType;
                Param.getInstance().getClass();
                if (var10000 == 4) {
                  _tempname = ((ChatContent)((Vector) Param.getInstance().vChatConsortianNote.elementAt(MenuUI.getInstance().getOneMove())).elementAt(0)).name;
                } else {
                  var10000 = Param.getInstance().bytChatNoteType;
                  Param.getInstance().getClass();
                  if (var10000 == 5) {
                    _tempname = ((ChatContent)((Vector) Param.getInstance().vChatTeamNote.elementAt(MenuUI.getInstance().getOneMove())).elementAt(0)).name;
                  } else {
                    var10000 = Param.getInstance().bytChatNoteType;
                    Param.getInstance().getClass();
                    if (var10000 == 3) {
                      _tempname = ((ChatContent)((Vector) Param.getInstance().vChatMapNote.elementAt(MenuUI.getInstance().getOneMove())).elementAt(0)).name;
                    } else {
                      var10000 = Param.getInstance().bytChatNoteType;
                      Param.getInstance().getClass();
                      if (var10000 == 1) {
                        _tempname = ((ChatContent)((Vector) Param.getInstance().vChatWordNote.elementAt(MenuUI.getInstance().getOneMove())).elementAt(0)).name;
                      }
                    }
                  }
                }
              }
            }
          }
          FormDes.getInstance().setSingleChat(_tempname);
        } else {
          MenuUI.getInstance().getClass();
          if (_option.indexOf(MenuUI.STRING_OPTION_CHANNEL) != -1) {
            byte _channaltype = 0;
            var10000 = Param.getInstance().bytChatNoteType;
            Param.getInstance().getClass();
            if (var10000 == 6) {
              _channaltype = 0;
            } else {
              var10000 = Param.getInstance().bytChatNoteType;
              Param.getInstance().getClass();
              if (var10000 == 4) {
                _channaltype = 4;
              } else {
                var10000 = Param.getInstance().bytChatNoteType;
                Param.getInstance().getClass();
                if (var10000 == 2) {
                  _channaltype = 10;
                } else {
                  var10000 = Param.getInstance().bytChatNoteType;
                  Param.getInstance().getClass();
                  if (var10000 == 5) {
                    _channaltype = 3;
                  } else {
                    var10000 = Param.getInstance().bytChatNoteType;
                    Param.getInstance().getClass();
                    if (var10000 == 3) {
                      _channaltype = 2;
                    } else {
                      var10000 = Param.getInstance().bytChatNoteType;
                      Param.getInstance().getClass();
                      if (var10000 == 1) {
                        _channaltype = 1;
                      }
                    }
                  }
                }
              }
            }
            Param.getInstance().bytOldChatChannel = _channaltype;
            FormDes.getInstance().showForm((byte) 40);
          } else {
            GameUI.getInstance().getClass();
            if (_option.indexOf(MenuUI.STRING_OPTION_FRIEND) != -1) {
              _tempname = "";
              var10000 = Param.getInstance().bytChatNoteType;
              Param.getInstance().getClass();
              if (var10000 == 0) {
                _tempname = ((ChatContent)((Vector) Param.getInstance().vChatNote.elementAt(MenuUI.getInstance().getOneMove())).elementAt(0)).name;
              } else {
                var10000 = Param.getInstance().bytChatNoteType;
                Param.getInstance().getClass();
                if (var10000 == 2) {
                  _tempname = ((ChatContent)((Vector) Param.getInstance().vChatRaceNote.elementAt(MenuUI.getInstance().getOneMove())).elementAt(0)).name;
                } else {
                  var10000 = Param.getInstance().bytChatNoteType;
                  Param.getInstance().getClass();
                  if (var10000 == 6) {
                    _tempname = ((ChatContent)((Vector) Param.getInstance().vChatSingleNote.elementAt(MenuUI.getInstance().getOneMove())).elementAt(0)).name;
                  } else {
                    var10000 = Param.getInstance().bytChatNoteType;
                    Param.getInstance().getClass();
                    if (var10000 == 4) {
                      _tempname = ((ChatContent)((Vector) Param.getInstance().vChatConsortianNote.elementAt(MenuUI.getInstance().getOneMove())).elementAt(0)).name;
                    } else {
                      var10000 = Param.getInstance().bytChatNoteType;
                      Param.getInstance().getClass();
                      if (var10000 == 5) {
                        _tempname = ((ChatContent)((Vector) Param.getInstance().vChatTeamNote.elementAt(MenuUI.getInstance().getOneMove())).elementAt(0)).name;
                      } else {
                        var10000 = Param.getInstance().bytChatNoteType;
                        Param.getInstance().getClass();
                        if (var10000 == 3) {
                          _tempname = ((ChatContent)((Vector) Param.getInstance().vChatMapNote.elementAt(MenuUI.getInstance().getOneMove())).elementAt(0)).name;
                        } else {
                          var10000 = Param.getInstance().bytChatNoteType;
                          Param.getInstance().getClass();
                          if (var10000 == 1) {
                            _tempname = ((ChatContent)((Vector) Param.getInstance().vChatWordNote.elementAt(MenuUI.getInstance().getOneMove())).elementAt(0)).name;
                          }
                        }
                      }
                    }
                  }
                }
              }
              NetSend.getInstance().sendHailFellow((byte) 2, (byte) 1, _tempname);
            } else {
              MenuUI.getInstance().getClass();
              if (_option.indexOf(MenuUI.STRING_OPTION_ADD_HEIMING) != -1) {
                _tempname = "";
                var10000 = Param.getInstance().bytChatNoteType;
                Param.getInstance().getClass();
                if (var10000 == 0) {
                  _tempname = ((ChatContent)((Vector) Param.getInstance().vChatNote.elementAt(MenuUI.getInstance().getOneMove())).elementAt(0)).name;
                } else {
                  var10000 = Param.getInstance().bytChatNoteType;
                  Param.getInstance().getClass();
                  if (var10000 == 2) {
                    _tempname = ((ChatContent)((Vector) Param.getInstance().vChatRaceNote.elementAt(MenuUI.getInstance().getOneMove())).elementAt(0)).name;
                  } else {
                    var10000 = Param.getInstance().bytChatNoteType;
                    Param.getInstance().getClass();
                    if (var10000 == 6) {
                      _tempname = ((ChatContent)((Vector) Param.getInstance().vChatSingleNote.elementAt(MenuUI.getInstance().getOneMove())).elementAt(0)).name;
                    } else {
                      var10000 = Param.getInstance().bytChatNoteType;
                      Param.getInstance().getClass();
                      if (var10000 == 4) {
                        _tempname = ((ChatContent)((Vector) Param.getInstance().vChatConsortianNote.elementAt(MenuUI.getInstance().getOneMove())).elementAt(0)).name;
                      } else {
                        var10000 = Param.getInstance().bytChatNoteType;
                        Param.getInstance().getClass();
                        if (var10000 == 5) {
                          _tempname = ((ChatContent)((Vector) Param.getInstance().vChatTeamNote.elementAt(MenuUI.getInstance().getOneMove())).elementAt(0)).name;
                        } else {
                          var10000 = Param.getInstance().bytChatNoteType;
                          Param.getInstance().getClass();
                          if (var10000 == 3) {
                            _tempname = ((ChatContent)((Vector) Param.getInstance().vChatMapNote.elementAt(MenuUI.getInstance().getOneMove())).elementAt(0)).name;
                          } else {
                            var10000 = Param.getInstance().bytChatNoteType;
                            Param.getInstance().getClass();
                            if (var10000 == 1) {
                              _tempname = ((ChatContent)((Vector) Param.getInstance().vChatWordNote.elementAt(MenuUI.getInstance().getOneMove())).elementAt(0)).name;
                            }
                          }
                        }
                      }
                    }
                  }
                }
                NetSend.getInstance().sendHailFellow((byte) 2, (byte) 2, _tempname);
              } else {
                MenuUI.getInstance().getClass();
                if (_option.indexOf(MenuUI.STRING_OPTIOM_ADD_CHOUREN) != -1) {
                  _tempname = "";
                  var10000 = Param.getInstance().bytChatNoteType;
                  Param.getInstance().getClass();
                  if (var10000 == 0) {
                    _tempname = ((ChatContent)((Vector) Param.getInstance().vChatNote.elementAt(MenuUI.getInstance().getOneMove())).elementAt(0)).name;
                  } else {
                    var10000 = Param.getInstance().bytChatNoteType;
                    Param.getInstance().getClass();
                    if (var10000 == 2) {
                      _tempname = ((ChatContent)((Vector) Param.getInstance().vChatRaceNote.elementAt(MenuUI.getInstance().getOneMove())).elementAt(0)).name;
                    } else {
                      var10000 = Param.getInstance().bytChatNoteType;
                      Param.getInstance().getClass();
                      if (var10000 == 6) {
                        _tempname = ((ChatContent)((Vector) Param.getInstance().vChatSingleNote.elementAt(MenuUI.getInstance().getOneMove())).elementAt(0)).name;
                      } else {
                        var10000 = Param.getInstance().bytChatNoteType;
                        Param.getInstance().getClass();
                        if (var10000 == 4) {
                          _tempname = ((ChatContent)((Vector) Param.getInstance().vChatConsortianNote.elementAt(MenuUI.getInstance().getOneMove())).elementAt(0)).name;
                        } else {
                          var10000 = Param.getInstance().bytChatNoteType;
                          Param.getInstance().getClass();
                          if (var10000 == 5) {
                            _tempname = ((ChatContent)((Vector) Param.getInstance().vChatTeamNote.elementAt(MenuUI.getInstance().getOneMove())).elementAt(0)).name;
                          } else {
                            var10000 = Param.getInstance().bytChatNoteType;
                            Param.getInstance().getClass();
                            if (var10000 == 3) {
                              _tempname = ((ChatContent)((Vector) Param.getInstance().vChatMapNote.elementAt(MenuUI.getInstance().getOneMove())).elementAt(0)).name;
                            } else {
                              var10000 = Param.getInstance().bytChatNoteType;
                              Param.getInstance().getClass();
                              if (var10000 == 1) {
                                _tempname = ((ChatContent)((Vector) Param.getInstance().vChatWordNote.elementAt(MenuUI.getInstance().getOneMove())).elementAt(0)).name;
                              }
                            }
                          }
                        }
                      }
                    }
                  }
                  NetSend.getInstance().sendHailFellow((byte) 2, (byte) 3, _tempname);
                } else {
                  MenuUI.getInstance().getClass();
                  if (_option.indexOf(MenuUI.STRING_OPTION_TROOP_INVITE) != -1) {
                    _tempname = "";
                    var10000 = Param.getInstance().bytChatNoteType;
                    Param.getInstance().getClass();
                    if (var10000 == 0) {
                      _tempname = ((ChatContent)((Vector) Param.getInstance().vChatNote.elementAt(MenuUI.getInstance().getOneMove())).elementAt(0)).name;
                    } else {
                      var10000 = Param.getInstance().bytChatNoteType;
                      Param.getInstance().getClass();
                      if (var10000 == 2) {
                        _tempname = ((ChatContent)((Vector) Param.getInstance().vChatRaceNote.elementAt(MenuUI.getInstance().getOneMove())).elementAt(0)).name;
                      } else {
                        var10000 = Param.getInstance().bytChatNoteType;
                        Param.getInstance().getClass();
                        if (var10000 == 6) {
                          _tempname = ((ChatContent)((Vector) Param.getInstance().vChatSingleNote.elementAt(MenuUI.getInstance().getOneMove())).elementAt(0)).name;
                        } else {
                          var10000 = Param.getInstance().bytChatNoteType;
                          Param.getInstance().getClass();
                          if (var10000 == 4) {
                            _tempname = ((ChatContent)((Vector) Param.getInstance().vChatConsortianNote.elementAt(MenuUI.getInstance().getOneMove())).elementAt(0)).name;
                          } else {
                            var10000 = Param.getInstance().bytChatNoteType;
                            Param.getInstance().getClass();
                            if (var10000 == 3) {
                              _tempname = ((ChatContent)((Vector) Param.getInstance().vChatMapNote.elementAt(MenuUI.getInstance().getOneMove())).elementAt(0)).name;
                            } else {
                              var10000 = Param.getInstance().bytChatNoteType;
                              Param.getInstance().getClass();
                              if (var10000 == 1) {
                                _tempname = ((ChatContent)((Vector) Param.getInstance().vChatWordNote.elementAt(MenuUI.getInstance().getOneMove())).elementAt(0)).name;
                              }
                            }
                          }
                        }
                      }
                    }
                    NetSend.getInstance().sendTeam_add(_tempname);
                  } else {
                    MenuUI.getInstance().getClass();
                    if (_option.indexOf(MenuUI.STRING_OPTION_GONGHUI) != -1) {
                      _tempname = "";
                      var10000 = Param.getInstance().bytChatNoteType;
                      Param.getInstance().getClass();
                      if (var10000 == 0) {
                        _tempname = ((ChatContent)((Vector) Param.getInstance().vChatNote.elementAt(MenuUI.getInstance().getOneMove())).elementAt(0)).name;
                      } else {
                        var10000 = Param.getInstance().bytChatNoteType;
                        Param.getInstance().getClass();
                        if (var10000 == 2) {
                          _tempname = ((ChatContent)((Vector) Param.getInstance().vChatRaceNote.elementAt(MenuUI.getInstance().getOneMove())).elementAt(0)).name;
                        } else {
                          var10000 = Param.getInstance().bytChatNoteType;
                          Param.getInstance().getClass();
                          if (var10000 == 6) {
                            _tempname = ((ChatContent)((Vector) Param.getInstance().vChatSingleNote.elementAt(MenuUI.getInstance().getOneMove())).elementAt(0)).name;
                          } else {
                            var10000 = Param.getInstance().bytChatNoteType;
                            Param.getInstance().getClass();
                            if (var10000 == 4) {
                              _tempname = ((ChatContent)((Vector) Param.getInstance().vChatConsortianNote.elementAt(MenuUI.getInstance().getOneMove())).elementAt(0)).name;
                            } else {
                              var10000 = Param.getInstance().bytChatNoteType;
                              Param.getInstance().getClass();
                              if (var10000 == 5) {
                                _tempname = ((ChatContent)((Vector) Param.getInstance().vChatTeamNote.elementAt(MenuUI.getInstance().getOneMove())).elementAt(0)).name;
                              } else {
                                var10000 = Param.getInstance().bytChatNoteType;
                                Param.getInstance().getClass();
                                if (var10000 == 3) {
                                  _tempname = ((ChatContent)((Vector) Param.getInstance().vChatMapNote.elementAt(MenuUI.getInstance().getOneMove())).elementAt(0)).name;
                                } else {
                                  var10000 = Param.getInstance().bytChatNoteType;
                                  Param.getInstance().getClass();
                                  if (var10000 == 1) {
                                    _tempname = ((ChatContent)((Vector) Param.getInstance().vChatWordNote.elementAt(MenuUI.getInstance().getOneMove())).elementAt(0)).name;
                                  }
                                }
                              }
                            }
                          }
                        }
                      }
                      NetSend.getInstance().sendConsortiaAdd(_tempname);
                    } else {
                      MenuUI.getInstance().getClass();
                      if (_option.indexOf(MenuUI.STRING_OPTION_GOODS_SEE) != -1) {
                        _tempname = "";
                        var10000 = Param.getInstance().bytChatNoteType;
                        Param.getInstance().getClass();
                        if (var10000 == 0) {
                          _tempname = ((ChatContent)((Vector) Param.getInstance().vChatNote.elementAt(MenuUI.getInstance().getOneMove())).elementAt(0)).strsContent;
                        } else {
                          var10000 = Param.getInstance().bytChatNoteType;
                          Param.getInstance().getClass();
                          if (var10000 == 2) {
                            _tempname = ((ChatContent)((Vector) Param.getInstance().vChatRaceNote.elementAt(MenuUI.getInstance().getOneMove())).elementAt(0)).strsContent;
                          } else {
                            var10000 = Param.getInstance().bytChatNoteType;
                            Param.getInstance().getClass();
                            if (var10000 == 6) {
                              _tempname = ((ChatContent)((Vector) Param.getInstance().vChatSingleNote.elementAt(MenuUI.getInstance().getOneMove())).elementAt(0)).strsContent;
                            } else {
                              var10000 = Param.getInstance().bytChatNoteType;
                              Param.getInstance().getClass();
                              if (var10000 == 4) {
                                _tempname = ((ChatContent)((Vector) Param.getInstance().vChatConsortianNote.elementAt(MenuUI.getInstance().getOneMove())).elementAt(0)).strsContent;
                              } else {
                                var10000 = Param.getInstance().bytChatNoteType;
                                Param.getInstance().getClass();
                                if (var10000 == 5) {
                                  _tempname = ((ChatContent)((Vector) Param.getInstance().vChatTeamNote.elementAt(MenuUI.getInstance().getOneMove())).elementAt(0)).strsContent;
                                } else {
                                  var10000 = Param.getInstance().bytChatNoteType;
                                  Param.getInstance().getClass();
                                  if (var10000 == 3) {
                                    _tempname = ((ChatContent)((Vector) Param.getInstance().vChatMapNote.elementAt(MenuUI.getInstance().getOneMove())).elementAt(0)).strsContent;
                                  } else {
                                    var10000 = Param.getInstance().bytChatNoteType;
                                    Param.getInstance().getClass();
                                    if (var10000 == 1) {
                                      _tempname = ((ChatContent)((Vector) Param.getInstance().vChatWordNote.elementAt(MenuUI.getInstance().getOneMove())).elementAt(0)).strsContent;
                                    }
                                  }
                                }
                              }
                            }
                          }
                        }
                        if (Integer.parseInt(_tempname.substring(0, 1)) <= 1) {
                          DCanvas.getInstance().setNetLoad(true);
                          _id = _tempname.indexOf("F");
                          _index2 = _tempname.indexOf("[");
                          _id = Integer.parseInt(_tempname.substring(_id + 1, _index2));
                          NetSend.getInstance().sendSeeChatProp(_id);
                        } else {
                          MenuUI.getInstance().setDialogOption(_tempname);
                        }
                      } else {
                        MenuUI.getInstance().getClass();
                        if (_option.indexOf(MenuUI.STRING_OPTION_SEND_EMALL) != -1) {
                          _tempname = "";
                          var10000 = Param.getInstance().bytChatNoteType;
                          Param.getInstance().getClass();
                          if (var10000 == 0) {
                            _tempname = ((ChatContent)((Vector) Param.getInstance().vChatNote.elementAt(MenuUI.getInstance().getOneMove())).elementAt(0)).name;
                          } else {
                            var10000 = Param.getInstance().bytChatNoteType;
                            Param.getInstance().getClass();
                            if (var10000 == 2) {
                              _tempname = ((ChatContent)((Vector) Param.getInstance().vChatRaceNote.elementAt(MenuUI.getInstance().getOneMove())).elementAt(0)).name;
                            } else {
                              var10000 = Param.getInstance().bytChatNoteType;
                              Param.getInstance().getClass();
                              if (var10000 == 6) {
                                _tempname = ((ChatContent)((Vector) Param.getInstance().vChatSingleNote.elementAt(MenuUI.getInstance().getOneMove())).elementAt(0)).name;
                              } else {
                                var10000 = Param.getInstance().bytChatNoteType;
                                Param.getInstance().getClass();
                                if (var10000 == 4) {
                                  _tempname = ((ChatContent)((Vector) Param.getInstance().vChatConsortianNote.elementAt(MenuUI.getInstance().getOneMove())).elementAt(0)).name;
                                } else {
                                  var10000 = Param.getInstance().bytChatNoteType;
                                  Param.getInstance().getClass();
                                  if (var10000 == 5) {
                                    _tempname = ((ChatContent)((Vector) Param.getInstance().vChatTeamNote.elementAt(MenuUI.getInstance().getOneMove())).elementAt(0)).name;
                                  } else {
                                    var10000 = Param.getInstance().bytChatNoteType;
                                    Param.getInstance().getClass();
                                    if (var10000 == 3) {
                                      _tempname = ((ChatContent)((Vector) Param.getInstance().vChatMapNote.elementAt(MenuUI.getInstance().getOneMove())).elementAt(0)).name;
                                    } else {
                                      var10000 = Param.getInstance().bytChatNoteType;
                                      Param.getInstance().getClass();
                                      if (var10000 == 1) {
                                        _tempname = ((ChatContent)((Vector) Param.getInstance().vChatWordNote.elementAt(MenuUI.getInstance().getOneMove())).elementAt(0)).name;
                                      }
                                    }
                                  }
                                }
                              }
                            }
                          }
                          FormDes.getInstance().setMail(_tempname, "");
                        } else {
                          MenuUI.getInstance().getClass();
                          if (_option.indexOf(MenuUI.STRING_OPTION_REPLY) != -1) {
                            _tempname = "";
                            if (Param.getInstance().bytChatNoteType == 0) {
                              _tempname = ((ChatContent)((Vector) Param.getInstance().vChatNote.elementAt(MenuUI.getInstance().getOneMove())).elementAt(0)).name;
                            } else {
                              _tempname = ((ChatContent)((Vector) Param.getInstance().vChatSingleNote.elementAt(MenuUI.getInstance().getOneMove())).elementAt(0)).name;
                            }
                            FormDes.getInstance().setGmAppraise(_tempname);
                          } else {
                            MenuUI.getInstance().getClass();
                            if (_option.indexOf(MenuUI.STRING_OPTION_SEE) != -1) {
                              _tempname = "";
                              var10000 = Param.getInstance().bytChatNoteType;
                              Param.getInstance().getClass();
                              if (var10000 == 0) {
                                _tempname = ((ChatContent)((Vector) Param.getInstance().vChatNote.elementAt(MenuUI.getInstance().getOneMove())).elementAt(0)).name;
                              } else {
                                var10000 = Param.getInstance().bytChatNoteType;
                                Param.getInstance().getClass();
                                if (var10000 == 2) {
                                  _tempname = ((ChatContent)((Vector) Param.getInstance().vChatRaceNote.elementAt(MenuUI.getInstance().getOneMove())).elementAt(0)).name;
                                } else {
                                  var10000 = Param.getInstance().bytChatNoteType;
                                  Param.getInstance().getClass();
                                  if (var10000 == 6) {
                                    _tempname = ((ChatContent)((Vector) Param.getInstance().vChatSingleNote.elementAt(MenuUI.getInstance().getOneMove())).elementAt(0)).name;
                                  } else {
                                    var10000 = Param.getInstance().bytChatNoteType;
                                    Param.getInstance().getClass();
                                    if (var10000 == 4) {
                                      _tempname = ((ChatContent)((Vector) Param.getInstance().vChatConsortianNote.elementAt(MenuUI.getInstance().getOneMove())).elementAt(0)).name;
                                    } else {
                                      var10000 = Param.getInstance().bytChatNoteType;
                                      Param.getInstance().getClass();
                                      if (var10000 == 5) {
                                        _tempname = ((ChatContent)((Vector) Param.getInstance().vChatTeamNote.elementAt(MenuUI.getInstance().getOneMove())).elementAt(0)).name;
                                      } else {
                                        var10000 = Param.getInstance().bytChatNoteType;
                                        Param.getInstance().getClass();
                                        if (var10000 == 3) {
                                          _tempname = ((ChatContent)((Vector) Param.getInstance().vChatMapNote.elementAt(MenuUI.getInstance().getOneMove())).elementAt(0)).name;
                                        } else {
                                          var10000 = Param.getInstance().bytChatNoteType;
                                          Param.getInstance().getClass();
                                          if (var10000 == 1) {
                                            _tempname = ((ChatContent)((Vector) Param.getInstance().vChatWordNote.elementAt(MenuUI.getInstance().getOneMove())).elementAt(0)).name;
                                          }
                                        }
                                      }
                                    }
                                  }
                                }
                              }
                              MenuUI.getInstance().getClass();
                              if (!seeRoleFull(0, _tempname)) new FullInfo(MenuUI.STRING_SEE_ROLE_BASIC, 0, this.bytState);
                              DCanvas.getInstance().setNetLoad(true);
                              NetSend.getInstance().sendRoleSee((byte) 2, 0, _tempname);
                            } else {
                              MenuUI.getInstance().getClass();
                              if (_option.indexOf(MenuUI.STRING_OPTION_SENDSMS) != -1) {
                                FormDes.getInstance().showForm((byte) 40);
                              } else {
                                MenuUI.getInstance().getClass();
                                if (_option.indexOf(MenuUI.STRING_OPTION_CLEARSMS) != -1) {
                                  var10000 = Param.getInstance().bytChatNoteType;
                                  Param.getInstance().getClass();
                                  if (var10000 == 0) {
                                    if (Param.getInstance().vChatNote != null) {
                                      Param.getInstance().vChatNote = null;
                                    }
                                  } else {
                                    var10000 = Param.getInstance().bytChatNoteType;
                                    Param.getInstance().getClass();
                                    if (var10000 == 2) {
                                      if (Param.getInstance().vChatRaceNote != null) {
                                        Param.getInstance().vChatRaceNote = null;
                                      }
                                    } else {
                                      var10000 = Param.getInstance().bytChatNoteType;
                                      Param.getInstance().getClass();
                                      if (var10000 == 6) {
                                        if (Param.getInstance().vChatSingleNote != null) {
                                          Param.getInstance().vChatSingleNote = null;
                                        }
                                      } else {
                                        var10000 = Param.getInstance().bytChatNoteType;
                                        Param.getInstance().getClass();
                                        if (var10000 == 5) {
                                          if (Param.getInstance().vChatTeamNote != null) {
                                            Param.getInstance().vChatTeamNote = null;
                                          }
                                        } else {
                                          var10000 = Param.getInstance().bytChatNoteType;
                                          Param.getInstance().getClass();
                                          if (var10000 == 4) {
                                            if (Param.getInstance().vChatConsortianNote != null) {
                                              Param.getInstance().vChatConsortianNote = null;
                                            }
                                          } else {
                                            var10000 = Param.getInstance().bytChatNoteType;
                                            Param.getInstance().getClass();
                                            if (var10000 == 1) {
                                              if (Param.getInstance().vChatWordNote != null) {
                                                Param.getInstance().vChatWordNote = null;
                                              }
                                            } else {
                                              var10000 = Param.getInstance().bytChatNoteType;
                                              Param.getInstance().getClass();
                                              if (var10000 == 3) {
                                                if (Param.getInstance().vChatMapNote != null) {
                                                  Param.getInstance().vChatMapNote = null;
                                                }
                                              } else {
                                                var10000 = Param.getInstance().bytChatNoteType;
                                                Param.getInstance().getClass();
                                                if (var10000 == 8) {
                                                  if (Param.getInstance().vChatFightNote != null) {
                                                    Param.getInstance().vChatFightNote = null;
                                                  }
                                                } else {
                                                  var10000 = Param.getInstance().bytChatNoteType;
                                                  Param.getInstance().getClass();
                                                  if (var10000 == 7 && Param.getInstance().vSystemNote != null) {
                                                    Param.getInstance().vSystemNote = null;
                                                  }
                                                }
                                              }
                                            }
                                          }
                                        }
                                      }
                                    }
                                  }
                                }
                              }
                            }
                          }
                        }
                      }
                    }
                  }
                }
              }
            }
          }
        }
      }
      break;
    case 58:
      po = (PackageObject) Param.getInstance().hPetPackEquip.get(new Integer(MenuUI.getInstance().bytPetMove));
      if (_option.indexOf("Sử dụng") != -1) {
        _id = ((PackageObject) Param.getInstance().hPackage.get(new Integer(MenuUI.getInstance().getPropRectMove()))).intId;
        _index2 = ((PackageObject) Param.getInstance().hPackage.get(new Integer(MenuUI.getInstance().getPropRectMove()))).intPOindex;
        DCanvas.getInstance().setNetLoad(true);
        NetSend.getInstance().sendPetPack((byte) 4, ORPlayer.itSelectPetId, (byte) _index2, _id);
        MenuUI.getInstance().setState((byte) 58, " ");
      } else if (_option.indexOf("Gỡ xuống") != -1) {
        DCanvas.getInstance().setNetLoad(true);
        NetSend.getInstance().sendPetPack((byte) 2, ORPlayer.itSelectPetId, MenuUI.getInstance().bytPetMove, po.intId);
        MenuUI.getInstance().setState((byte) 58, " ");
      } else if (_option.indexOf("Vứt bỏ") != -1) {
        _id = ((PackageObject) Param.getInstance().hPackage.get(new Integer(MenuUI.getInstance().getPropRectMove()))).intId;
        _index2 = ((PackageObject) Param.getInstance().hPackage.get(new Integer(MenuUI.getInstance().getPropRectMove()))).intPOindex;
        DCanvas.getInstance().setNetLoad(true);
        NetSend.getInstance().sendPetPack((byte) 6, ORPlayer.itSelectPetId, (byte) _index2, _id);
      }
      break;
    case 61:
      if (MenuUI.getInstance().isCheckSkillinfo) {
        MenuUI.getInstance().isCheckSkillinfo = false;
        FullInfo.getInstance().clear();
      }
      MenuUI.getInstance().getClass();
      if (_option.indexOf(MenuUI.STRING_OPTION_SEE) != -1) {
        if (MenuUI.getInstance().bytTitleMove == 0) {
          new FullInfo(((SkillObject) Param.getInstance().vSkillOccupationBefore.elementAt(MenuUI.getInstance().getOneMove())).strName, 0, this.bytState);
          FullInfo.getInstance().setFullRectMenu(((SkillObject) Param.getInstance().vSkillOccupationBefore.elementAt(MenuUI.getInstance().getOneMove())).strInfo);
          FullInfo.getInstance().setButton(1, 4, 2);
          MenuUI.getInstance().isCheckSkillinfo = true;
        } else if (MenuUI.getInstance().bytTitleMove == 1) {
          new FullInfo(((SkillObject) Param.getInstance().vSkillOccupationLater.elementAt(MenuUI.getInstance().getOneMove())).strName, 0, this.bytState);
          FullInfo.getInstance().setFullRectMenu(((SkillObject) Param.getInstance().vSkillOccupationLater.elementAt(MenuUI.getInstance().getOneMove())).strInfo);
          FullInfo.getInstance().setButton(1, 4, 2);
          MenuUI.getInstance().isCheckSkillinfo = true;
        } else if (MenuUI.getInstance().bytTitleMove == 2) {
          new FullInfo("Thiên Thư nói rõ", 0, this.bytState);
          FullInfo.getInstance().setButton(1, 100, 2);
          int place = MenuUI.getInstance().getOneMove();
          if (Param.getInstance().vSkillBook != null && Param.getInstance().vSkillBook.size() > place) {
            po = (PackageObject) Param.getInstance().vSkillBook.elementAt(place);
            FullInfo.getInstance().setFullRectMenu(po.strInfo);
          }
        }
      } else {
        MenuUI.getInstance().getClass();
        if (_option.indexOf(MenuUI.STRING_OPTION_KEY) != -1) {
          if (MenuUI.getInstance().bytTitleMove == 0) {
            MenuUI.getInstance().setTwoKeyRect(((SkillObject) Param.getInstance().vSkillOccupationBefore.elementAt(MenuUI.getInstance().getOneMove())).strName, ((SkillObject) Param.getInstance().vSkillOccupationBefore.elementAt(MenuUI.getInstance().getOneMove())).shtIcon, 0);
          } else {
            MenuUI.getInstance().setTwoKeyRect(((SkillObject) Param.getInstance().vSkillOccupationLater.elementAt(MenuUI.getInstance().getOneMove())).strName, ((SkillObject) Param.getInstance().vSkillOccupationLater.elementAt(MenuUI.getInstance().getOneMove())).shtIcon, 0);
          }
        } else {
          MenuUI.getInstance().getClass();
          if (_option.indexOf(MenuUI.STRING_OPTION_USE) != -1) {
            if (!ORPMe.ME.blnStall) {
              if (ORPMe.ME.useSkill(MenuUI.getInstance().getOneMove())) {
                GameControl.getInstance().delUIbase(MenuUI.getInstance().bytDelState);
              }
            } else {
              DCanvas.getInstance().addInformation(STRING_CUE_NO_MAGIC);
            }
          } else {
            MenuUI.getInstance().getClass();
            if (_option.indexOf(MenuUI.STRING_OPTION_SKILL_UP) != -1) {
              MenuUI.getInstance().isDrawSkillinfo = true;
              StringManager.resetWordMoveTimer();
              MenuUI.getInstance().setButton(1, 0, 2);
            } else {
              MenuUI.getInstance().getClass();
              if (_option.indexOf(MenuUI.STRING_OPTION_SKILL_FRESH) != -1) {
                GameControl.getInstance().CreateState((byte) 7);
                DialogUI.getInstance().setDialog(this.bytState, "Bạn có chắc chắn muốn sử dụng？", (byte) 2);
              } else {
                MenuUI.getInstance().getClass();
                if (_option.indexOf(MenuUI.STRING_OPTION_INLAY_BOOK) != -1) {
                  DCanvas.getInstance().setNetLoad(true);
                  NetSend.getInstance().sendRequestInlayBook(0, (byte) MenuUI.getInstance().getOneMove());
                }
              }
            }
          }
        }
      }
      break;
    case 63:
      MenuUI.getInstance().getClass();
      if (_option.indexOf(MenuUI.STRING_OPTION_SEE) != -1) {
        Param.getInstance().vInfoContent = null;
        MenuUI.getInstance().bytTaskTempMove = (byte) MenuUI.getInstance().shtOneMenuMove;
        MenuUI.getInstance().bytTaskTempRoll = (byte) MenuUI.getInstance().shtOneMenuRoll;
        Param.getInstance().blnTaskType = true;
        DCanvas.getInstance().setNetLoad(true);
        NetSend.getInstance().sendTaskList((byte) 1, ((TaskObject) Param.getInstance().vTaskList.elementAt(MenuUI.getInstance().getOneMove())).intId);
        NetSend.getInstance().sendTaskList((byte) 2, ((TaskObject) Param.getInstance().vTaskList.elementAt(MenuUI.getInstance().getOneMove())).intId);
        MenuUI.getInstance().setState((byte) - 127, ((TaskObject) Param.getInstance().vTaskList.elementAt(MenuUI.getInstance().getOneMove())).strName);
      } else {
        MenuUI.getInstance().getClass();
        if (_option.indexOf(MenuUI.STRING_OPTION_ABNEGATE) != -1) {
          sb = new StringBuffer();
          sb.append(STRING_CUE_ABANDON);
          GameUI.getInstance().getClass();
          sb.append(" ");
          sb.append(((TaskObject) Param.getInstance().vTaskList.elementAt(MenuUI.getInstance().getOneMove())).strName);
          GameUI.getInstance().getClass();
          sb.append(" ");
          GameUI.getInstance().getClass();
          sb.append("？");
          MenuUI.getInstance().setTwoRect(sb.toString(), MenuUI.getInstance().getTaskColor(((TaskObject) Param.getInstance().vTaskList.elementAt(MenuUI.getInstance().getOneMove())).shtLevel), _move, (byte) 1, -1);
        } else if (_option.indexOf(MenuUI.STRING_OPTION_TRANSMIT) != -1) {
          if (GameUI.getInstance().blnFight) {
            DCanvas.getInstance().addInformation("Không thể dịch chuyển trong chiến đầu");
          } else {
            DCanvas.getInstance().setNetLoad(true);
            NetParse.getInstance().setInitLoadingPre();
            NetSend.getInstance().sendTaskCarry_oknpc((byte) 1, ((TaskObject) Param.getInstance().vTaskList.elementAt(MenuUI.getInstance().getOneMove())).intId);
            NetParse.getInstance().setInitLoading();
          }
        }
      }
      break;
    case 64:
      MenuUI.getInstance().getClass();
      if (_option.indexOf(MenuUI.STRING_OPTION_USE) != -1) {
        new FullInfo("Kỹ năng sinh hoạt", 0, this.bytState);
        FullInfo.getInstance().setFullRectMenu("Sử dụng");
      } else {
        MenuUI.getInstance().getClass();
        if (_option.indexOf(MenuUI.STRING_SEE_PROPERTY) != -1) {
          new FullInfo("Kỹ năng sinh hoạt", 0, this.bytState);
          FullInfo.getInstance().setFullRectMenu("Điểm tỉnh yêu tăng lên chóng mặt");
        } else {
          MenuUI.getInstance().getClass();
          _option.indexOf(MenuUI.STRING_BACK);
        }
      }
    }
    if (isDelCurState) {
      GameControl.getInstance().delUIbase(this.bytTemp);
    }
  }

  // ---- bo cuc popup chon (vd "1.Mua 1 cai / 2.Mua nhieu"): khung bao vua khit cac dong ----
  private static final int OPT_PAD = 8;    // le trong khung
  private static final int OPT_GAP = 4;    // khoang cach giua cac dong

  private static int optRowH() {
    return Macro.FONTHEIGHT + 8;
  }

  private int optVisible() {
    if (this.strHandleOption == null) return 0;
    int n = this.strHandleOption.length;
    return n > this.bytHandleMaxH && this.bytHandleMaxH > 0 ? this.bytHandleMaxH : n;
  }

  /** Toa do y dong thu i (trong so dong dang hien). */
  private int optRowY(int i) {
    return this.shtOptionPlace[2] + i * (optRowH() + OPT_GAP);
  }

  /** Tach "Ten · Cap 1 · 11/20" thanh cac cot (khong co String.split tren CLDC). */
  private static String[] optParts(String s) {
    java.util.Vector v = new java.util.Vector();
    int from = 0;
    while (true) {
      int k = s.indexOf(" · ", from);
      if (k < 0) { v.addElement(s.substring(from).trim()); break; }
      v.addElement(s.substring(from, k).trim());
      from = k + 3;
    }
    String[] r = new String[v.size()];
    v.copyInto(r);
    return r;
  }

  private static final int OPT_COL_GAP = 18;
  /** do rong toi da tung cot phu (cot 1..n) de cac dong thang hang */
  private int[] optColW;
  private int optNameW;

  public void setTwoMenu(String[] _str) {
    this.strHandleOption = new String[_str.length];
    int cols = 0;
    for (int i = 0; i < _str.length; ++i) cols = Math.max(cols, optParts(_str[i]).length - 1);
    this.optColW = new int[cols];
    this.optNameW = 0;
    for (byte i = 0; i < this.strHandleOption.length; ++i) {
      this.strHandleOption[i] = _str[i];
      String[] p = optParts(_str[i]);
      this.optNameW = Math.max(this.optNameW, Macro.font.stringWidth(p[0]));
      for (int j = 1; j < p.length; ++j) this.optColW[j - 1] = Math.max(this.optColW[j - 1], Macro.font.stringWidth(p[j]));
    }
    int extra = 0;
    for (int j = 0; j < cols; ++j) extra += OPT_COL_GAP + this.optColW[j];
    int badge = optRowH() - 8;
    int vis = optVisible();
    int rowW = Math.max(10 + badge + 10 + this.optNameW + extra + 12 + 14, 300);
    rowW = Math.min(rowW, Macro.SCREEN_WIDTH - 2 * OPT_PAD - 40);
    int frameW = rowW + 2 * OPT_PAD;
    int frameH = vis * optRowH() + Math.max(0, vis - 1) * OPT_GAP + 2 * OPT_PAD;
    int frameX = (Macro.SCREEN_WIDTH - frameW) / 2;
    int frameY = (Macro.SCREEN_HEIGHT - frameH) / 2;
    // [0] cao khung, [1] rong dong, [2] y dong dau, [3] x dong
    this.shtOptionPlace = new short[] { (short) frameH, (short) rowW, (short)(frameY + OPT_PAD), (short)(frameX + OPT_PAD) };
    this.shtFramePlace = this.getFrameRect();
    this.laidSW = Macro.SCREEN_WIDTH;
    this.laidSH = Macro.SCREEN_HEIGHT;
  }

  // ---- Bang xep hang bang: bang rieng co tieu de, cot, huy hieu top 3 ----
  private boolean tableMode;
  private int tblX, tblY, tblW, tblH, tblHeadY;
  private static final String[] TBL_HEAD = { "Hạng", "Tên bang", "Bang chủ", "Cấp", "Thành viên", "Online" };

  private void layoutTable() {
    this.tblW = Math.min(780, Macro.SCREEN_WIDTH - 40);
    this.tblH = Math.min(500, Macro.SCREEN_HEIGHT - 60);
    this.tblX = (Macro.SCREEN_WIDTH - this.tblW) / 2;
    this.tblY = (Macro.SCREEN_HEIGHT - this.tblH) / 2;
    int titleH = Macro.FONTHEIGHT + 12;
    this.tblHeadY = this.tblY + 14 + titleH + 10;
    int rowsTop = this.tblHeadY + Macro.FONTHEIGHT + 12;
    int rowsBottom = this.tblY + this.tblH - 14 - (Macro.FONTHEIGHT + 10) - 12;
    int step = optRowH() + OPT_GAP;
    int vis = Math.max(1, (rowsBottom - rowsTop + OPT_GAP) / step);
    this.bytHandleMaxH = (byte) Math.min(vis, 100);
    int rowX = this.tblX + 18, rowW = this.tblW - 36;
    this.shtOptionPlace = new short[] { (short) this.tblH, (short) rowW, (short) rowsTop, (short) rowX };
    this.shtFramePlace = new short[] { (short) this.tblX, (short) this.tblY, (short) this.tblW, (short) this.tblH };
    this.laidSW = Macro.SCREEN_WIDTH;
    this.laidSH = Macro.SCREEN_HEIGHT;
  }

  /** x bat dau va do rong cua cot c (theo dong rong w). */
  private static int colX(int c, int w) {
    switch (c) {
      case 0: return 0;
      case 1: return 70;
      case 2: return w * 44 / 100;
      case 3: return w * 64 / 100;
      case 4: return w * 74 / 100;
      default: return w * 88 / 100;
    }
  }

  private static int colW(int c, int w) {
    return (c == 5 ? w : colX(c + 1, w)) - colX(c, w);
  }

  private static String fit(String s, int w) {
    if (s == null) return "";
    if (Macro.font.stringWidth(s) <= w) return s;
    while (s.length() > 1 && Macro.font.stringWidth(s + "..") > w) s = s.substring(0, s.length() - 1);
    return s + "..";
  }

  private void drawTableFrame() {
    common.UiSkin.panel(this.tblX, this.tblY, this.tblW, this.tblH);
    int titleH = Macro.FONTHEIGHT + 12;
    common.UiSkin.titlePlate(this.tblX + 40, this.tblY + 12, this.tblW - 80, titleH, "Bảng xếp hạng bang");
    int x = this.shtOptionPlace[3], w = this.shtOptionPlace[1];
    for (int c = 0; c < TBL_HEAD.length; ++c) {
      int cx = x + colX(c, w), cw = colW(c, w);
      if (c == 1 || c == 2) common.UiSkin.text(TBL_HEAD[c], cx + 4, this.tblHeadY, common.UiSkin.TEXT_GOLD);
      else common.UiSkin.centerText(TBL_HEAD[c], cx, this.tblHeadY, cw, Macro.FONTHEIGHT, common.UiSkin.TEXT_GOLD);
    }
    common.UiSkin.divider(x, this.tblHeadY + Macro.FONTHEIGHT + 4, w);
  }

  private void drawTableRows(Graphics g) {
    String[] nm = GuildHub.names;
    if (nm == null) return;
    int vis = optVisible(), rh = optRowH();
    int x = this.shtOptionPlace[3], w = this.shtOptionPlace[1];
    int roll = this.strHandleOption.length > vis ? this.bytHandleRoll : 0;
    for (int i = 0; i < vis; ++i) {
      int idx = i + roll;
      if (idx >= nm.length) break;
      int y = optRowY(i);
      boolean sel = i == this.bytHandleMove;
      if (sel) {
        common.UiSkin.button(x, y, w, rh, null, false);
      } else {
        g.setColor(common.UiSkin.SLOT_BAG_EDGE);
        g.fillRoundRect(x, y, w, rh, 8, 8);
        g.setColor((idx & 1) == 0 ? common.UiSkin.SLOT_BAG : 0x33261B);
        g.fillRoundRect(x + 1, y + 1, w - 2, rh - 2, 7, 7);
      }
      int main = sel ? common.UiSkin.BTN_TEXT : common.UiSkin.TEXT;
      int sub = sel ? 0x5A3A18 : common.UiSkin.TEXT_MUTED;
      int ty = y + ((rh - Macro.FONTHEIGHT) >> 1);
      // hang: top 3 huy hieu vang/bac/dong
      int d = rh - 6, bx = x + colX(0, w) + (colW(0, w) - d) / 2, by = y + 3;
      if (idx < 3) {
        int[] medal = { 0xE8B53A, 0xC9CED4, 0xC27A3C };
        g.setColor(0x3A2410);
        g.fillArc(bx, by, d, d, 0, 360);
        g.setColor(medal[idx]);
        g.fillArc(bx + 2, by + 2, d - 4, d - 4, 0, 360);
        common.UiSkin.smallCenterText(String.valueOf(idx + 1), bx, by, d, d, 0x3A2410, 0.85);
      } else {
        common.UiSkin.centerText(String.valueOf(idx + 1), x + colX(0, w), ty, colW(0, w), Macro.FONTHEIGHT, main);
      }
      common.UiSkin.text(fit(nm[idx], colW(1, w) - 8), x + colX(1, w) + 4, ty, main);
      common.UiSkin.text(fit(GuildHub.presidents[idx], colW(2, w) - 8), x + colX(2, w) + 4, ty, sub);
      common.UiSkin.centerText(String.valueOf(GuildHub.levels[idx]), x + colX(3, w), ty, colW(3, w), Macro.FONTHEIGHT, main);
      common.UiSkin.centerText(GuildHub.members[idx] + "/" + GuildHub.maxes[idx], x + colX(4, w), ty, colW(4, w), Macro.FONTHEIGHT, main);
      common.UiSkin.centerText(String.valueOf(GuildHub.onlines[idx]), x + colX(5, w), ty, colW(5, w), Macro.FONTHEIGHT, sub);
    }
    if (nm.length > vis) {
      String pg = (roll + 1) + "-" + Math.min(nm.length, roll + vis) + " / " + nm.length;
      common.UiSkin.textRight(pg, x + w, this.tblY + this.tblH - 14 - Macro.FONTHEIGHT - 4, common.UiSkin.TEXT_MUTED);
    }
  }

  public void drawTwoMenuRect(Graphics g) {
    if (this.tableMode) {
      this.drawTableFrame();
      return;
    }
    short[] f = this.getFrameRect();
    common.UiSkin.panel(f[0], f[1], f[2], f[3]);
  }

  public short[] getFrameRect() {
    short _Lw = (short)(this.shtOptionPlace[1] + 2 * OPT_PAD);
    short _Lh = this.shtOptionPlace[0];
    short _x = (short)(this.shtOptionPlace[3] - OPT_PAD);
    short _y = (short)(this.shtOptionPlace[2] - OPT_PAD);
    return new short[] {
      _x,
      _y,
      _Lw,
      _Lh
    };
  }

  public void drawDetails(Graphics g) {
    DCanvas.getInstance().clearScreen();
    if (this.tableMode && this.strHandleOption != null) {
      this.drawTableRows(g);
    } else if (this.strHandleOption != null) {
      int vis = optVisible();
      int rh = optRowH();
      int x = this.shtOptionPlace[3];
      int w = this.shtOptionPlace[1];
      for (int i = 0; i < vis; ++i) {
        int idx = i + (this.strHandleOption.length > vis ? this.bytHandleRoll : 0);
        if (idx >= this.strHandleOption.length) break;
        int y = optRowY(i);
        boolean sel = i == this.bytHandleMove;
        if (sel) {
          common.UiSkin.button(x, y, w, rh, null, false);
        } else {
          g.setColor(common.UiSkin.SLOT_BAG_EDGE);
          g.fillRoundRect(x, y, w, rh, 8, 8);
          g.setColor(common.UiSkin.SLOT_BAG);
          g.fillRoundRect(x + 1, y + 1, w - 2, rh - 2, 7, 7);
        }
        String[] p = optParts(this.strHandleOption[idx]);
        int ty = y + ((rh - Macro.FONTHEIGHT) >> 1);
        // huy hieu so thu tu
        int d = rh - 8, bx = x + 8, by = y + 4;
        g.setColor(sel ? 0x7A5222 : 0x8A6A3E);
        g.fillArc(bx, by, d, d, 0, 360);
        g.setColor(sel ? 0xFFF0C8 : 0x3A2B1E);
        g.fillArc(bx + 2, by + 2, d - 4, d - 4, 0, 360);
        common.UiSkin.smallCenterText(String.valueOf(idx + 1), bx, by, d, d, sel ? common.UiSkin.BTN_TEXT : common.UiSkin.TEXT_GOLD, 0.8);
        int main = sel ? common.UiSkin.BTN_TEXT : common.UiSkin.TEXT;
        int sub = sel ? 0x5A3A18 : common.UiSkin.TEXT_MUTED;
        common.UiSkin.text(p[0], bx + d + 10, ty, main);
        // cot phu canh phai, thang hang giua cac dong
        int right = x + w - 12 - (sel ? 14 : 0);
        int cols = this.optColW == null ? 0 : this.optColW.length;
        for (int j = cols - 1; j >= 0; --j) {
          if (j + 1 < p.length) common.UiSkin.textRight(p[j + 1], right, ty, sub);
          right -= this.optColW[j] + OPT_COL_GAP;
        }
        if (sel) {
          int ax = x + w - 14, ay = y + rh / 2;
          g.setColor(common.UiSkin.BTN_TEXT);
          g.fillTriangle(ax, ay - 5, ax, ay + 5, ax + 6, ay);
        }
      }
    }
    DCanvas.getInstance().clearScreen();
  }

  /**
   * Kiem tra tu chat / ban be / doi ngu: neu nguoi do dang o cung ban do thi mo man xem day du
   * (hinh nhan vat + do dang mac + luc chien) giong nhu cham vao nguoi do tren ban do.
   * Khong o cung ban do: tra false, giu man thong tin chu nhu cu.
   */
  static boolean seeRoleFull(int id, String name) {
    Hashtable ht = Param.getInstance().htRolePlayer;
    if (ht == null) return false;
    ORPlayer hit = null;
    for (java.util.Enumeration e = ht.elements(); e.hasMoreElements();) {
      Object o = e.nextElement();
      if (!(o instanceof ORPlayer) || o == ORPMe.ME) continue;
      ORPlayer p = (ORPlayer) o;
      if ((id != 0 && p.intUserId == id) || (name != null && name.length() > 0 && name.equals(p.strNickName))) {
        hit = p;
        break;
      }
    }
    if (hit == null) {
      // khong cung ban do: hoi server (longtinh.view); man chu hien truoc, co hinh + do thi thay bang man day du
      lookWantId = id;
      lookWantName = name;
      lookWantAt = System.currentTimeMillis();
      NetSend.getInstance().sendViewAny(id, name);
      return false;
    }
    openFullSee(hit);
    return true;
  }

  static int lookWantId;
  static String lookWantName;
  static long lookWantAt;
  /** nguoi choi "ao" chi de xem (khong o tren ban do): dong man xem thi bo chon */
  public static ORPlayer lookGhost;

  /** tin 0x7f02: hinh nhan vat cua nguoi minh vua Kiem tra (o ban do khac) */
  public static void onLook(ORPlayer p) {
    if (p == null || System.currentTimeMillis() - lookWantAt > 15000L) return;
    if (!((lookWantId != 0 && p.intUserId == lookWantId) || (lookWantName != null && lookWantName.equals(p.strNickName)))) return;
    lookWantAt = 0;
    if (FullInfo.getInstance() != null && MenuUI.STRING_SEE_ROLE_BASIC.equals(FullInfo.getInstance().getTitleName())) {
      FullInfo.getInstance().clear();
    }
    p.newPlayer(ORPMe.ME.bytTileX, ORPMe.ME.bytTileY);
    lookGhost = p;
    openFullSee(p);
  }

  private static void openFullSee(ORPlayer hit) {
    Param.getInstance().oSelectRole = hit;
    if (hit == lookGhost) {
      // nguoi o ban do khac: hoi luc chien theo user id (tin 42), ket qua do vao man Kiem tra
      PowerHub.viewId = -2;
      PowerHub.viewPower = -1;
      PowerHub.viewStats = null;
      PowerHub.viewWaiting = true;
      PowerHub.requestInfo((byte) 1, hit.intUserId, null);
    } else {
      PowerHub.requestView(hit.intUserId);
    }
    GameControl.getInstance().CreateState((byte) 3);
    MenuUI.getInstance().setState((byte) - 6, hit.strNickName);
    DCanvas.getInstance().setNetLoad(true);
    if (hit != lookGhost) NetSend.getInstance().sendRoleEQUIP(hit.intUserId);   // nguoi o xa: server da gui do kem hinh
  }

  public void setPointer() {
    if (this.strHandleOption != null) {
      int vis = optVisible();
      int rh = optRowH();
      for (int i = 0; i < vis; ++i) {
        // vung bam = dung o dong (cong nua khoang cach) -> khong chong len nhau, khong lot ra ngoai khung
        if (DCanvas.getInstance().IsPointerDown(this.shtOptionPlace[3], optRowY(i) - (OPT_GAP >> 1), this.shtOptionPlace[1], rh + OPT_GAP - 1)) {
          this.bytHandleMove = (byte) i;
          int idx = i + (this.strHandleOption.length > vis ? this.bytHandleRoll : 0);
          this.keyAnswer((byte) idx);   // cham 1 lan la chon luon
          return;
        }
      }
    }
  }
}