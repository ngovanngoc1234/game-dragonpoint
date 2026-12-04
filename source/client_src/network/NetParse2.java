package network;

import base.DCanvas;
import base.GameControl;
import base.Macro;
import base.Param;
import common.IResConfig;
import face.DialogUI;
import face.FormDes;
import face.FullInfo;
import face.GameUI;
import face.MenuUI;
import face.Peffect;
import face.SystemMenuUI;
import java.io.ByteArrayInputStream;
import java.io.DataInputStream;
import java.util.Enumeration;
import java.util.Hashtable;
import java.util.Vector;
import javax.microedition.lcdui.Image;
import means.DebugFrame;
import means.ImageManager;
import means.Rms;
import means.RmsBase;
import model.MakeObject;
import model.Map;
import model.MenuObject;
import model.ONpc;
import model.ORMonster;
import model.ORPMe;
import model.ORPlayer;
import model.ORole;
import model.PackageObject;
import model.SkillObject;
import model.Task;

public class NetParse2 {

    public short parsePacket(byte[] _disData) {
        short _PackID = -1;
        try {
            DataInputStream dis = new DataInputStream(new ByteArrayInputStream(_disData));
            _PackID = dis.readShort();
            String _info;
            if (Macro.netRecvFollowDOS == _PackID) {
                Macro.BLN_HTTP_TIME = false;
                Macro.TIME_RESPONSE_CUT = System.currentTimeMillis();
                _info = "R:" + Macro.netSendFollowDOS + ">" + Macro.netRecvFollowDOS + "=" + "T:" + (Macro.TIME_RESPONSE_CUT - Macro.TIME_START_CUT);
                if (Macro.netUseInfoVector.size() > 5) {
                    Macro.netUseInfoVector.removeAllElements();
                }
                Macro.netUseInfoVector.addElement(_info);
            }
            int _id;
            String _name;
            byte _taskNum;
            short _anuid;
            short _imgid;
            int _petATK;
            int _persentspeed;
            int blevel;
            int j;
            short Kind;
            int ztimelast;
            byte aim;
            int slevel;
            int l;
            String listName;
            String tabName;
            byte _fp;
            String _temp = null;
            int _index;
            byte _type;
            int _roleId;
            byte k;
            byte _PicNum;
            short _num;
            short _petId;
            String _str;
            int _tempID;
            short[] _MapFloatData;
            byte _x;
            byte _y;
            short _imageID;
            byte picSize;
            short height;
            PackageObject _po;
            int _petRaise;
            int bnum;
            int bsid;
            int zlevel;
            short zicon;
            short bicon;
            byte bound;
            byte _Color;
            int newnum;
            int sid;
            byte pn;
            short Icon;
            String Name;
            ORole or;
            byte id;
            short _useTime;
            byte _isOpen;
            int _price;
            short _a_num;
            int i;
            byte listNum;
            Hashtable _h;
            int _cdTimeMax;
            short sicon;
            byte _gp;
            short goodsNum;
            short pngId;
            short n;
            PackageObject _po1;
            short _mp;
            SkillObject so;
            switch (_PackID) {
                case 755:
                    _info = dis.readUTF();
                    _str = dis.readUTF();
                    Macro.strVersionURL = dis.readUTF();
                    if (Macro.VERSION.compareTo(_str) >= 0) {
                        _name = "Có một phiên bản mới để tải xuống, số phiên bản：" + _info;
                        GameControl.getInstance().CreateState((byte) 7);
                        DialogUI.getInstance().setDialog((byte) 120, _name, (byte) 2);
                    } else {
                        _name = "Bạn có thể tiếp tục trò chơi sau khi tải phiên bản mới, số phiên bản mới nhất：" + _info;
                        GameControl.getInstance().CreateState((byte) 7);
                        DialogUI.getInstance().setDialog((byte) 110, _name, (byte) 2);
                    }
                    break;
                case 756:
                    _info = dis.readUTF();
                    _str = dis.readUTF();
                    Rms.saveUseCode(true);
                    Rms.saveID(_info, _str, Rms.blnIsSaveLandInfo);
                    break;
                case 1033:
                    _roleId = dis.readInt();
                    k = dis.readByte();
                    _id = dis.readInt();
                    i = dis.readInt();
                    if (Param.getInstance().htRolePlayer != null) {
                        ORPlayer _or = (ORPlayer) Param.getInstance().htRolePlayer.get(new Integer(_roleId));
                        if (_or != null) {
                            _or.bytOccupation = k;
                            _or.intHPMax = _id;
                            _or.intHP = _id;
                            if (_or.blnUseMp) {
                                _or.intMPMax = i;
                            }
                            _or.intMP = i;
                            _or.pushTask((byte) 3, (byte) 3);
                            if (_or.intUserId == ORPMe.ME.intUserId) {
                                DCanvas.getInstance().addInformation("Bạn đã trở thành  " + ORole.getOccName(k), 16642234);
                            }
                        }
                    }
                    break;
                case 1040:
                    _roleId = dis.readInt();
                    _id = dis.readInt();
                    _id = dis.readInt();
                    i = dis.readInt();
                    _tempID = dis.readInt();
                    _y = dis.readByte();
                    _x = dis.readByte();
                    ORPlayer _op = (ORPlayer) Param.getInstance().htRolePlayer.get(new Integer(_roleId));
                    if (_op != null) {
                        if (_op.bytState == 5) {
                            _op.intHP = _id;
                            _op.intHPMax = _id;
                            _op.intMP = i;
                            _op.intMPMax = _tempID;
                            _op.setTileXY(_y, _x);
                            if (_op.intUserId == ORPMe.ME.intUserId) {
                                Map.getInstance().setCameraTileXY(ORPMe.ME.bytTileX, ORPMe.ME.bytTileY);
                                GameUI.getInstance().strReliveName = null;
                            }
                            _op.blnRelive = true;
                        }
                        _op.intSkillDownLayerEffectID = -1;
                    }
                    break;
                case 1041:
                    GameControl.getInstance().setReLoadRole();
                    GameControl.getInstance().delUIbase(7);
                    NetSend.getInstance().sendReloadLand();
                    break;
                case 1042:
                    int[][] _tempintShortcutKeys = new int[26][5];
                    short[] _tempIcon = new short[26];
                    String[] _tempstrShortcutKeys = new String[26];
                    for (i = 0; i < 26; ++i) {
                        id = dis.readByte();
                        if (id == 1) {
                            _tempintShortcutKeys[i][4] = 1;
                            _tempintShortcutKeys[i][0] = dis.readInt();
                        } else if (id == 2) {
                            _tempintShortcutKeys[i][4] = 2;
                            _tempintShortcutKeys[i][0] = dis.readInt();
                        } else if (id == 3) {
                            _tempintShortcutKeys[i][4] = 3;
                            _tempintShortcutKeys[i][0] = dis.readInt();
                            _tempstrShortcutKeys[i] = dis.readUTF();
                            _tempIcon[i] = dis.readShort();
                            _cdTimeMax = dis.readInt();
                            if (_cdTimeMax > 0) {
                                _tempintShortcutKeys[i][2] = _cdTimeMax * 1000;
                                _tempintShortcutKeys[i][1] = dis.readInt() * 1000;
                                _tempintShortcutKeys[i][3] = dis.readShort();
                            }
                        }
                    }
                    GameUI.getInstance().initShortcutKeys(_tempintShortcutKeys, _tempIcon, _tempstrShortcutKeys);
                    break;
                case 1049:
                    slevel = dis.readInt();
                    _isOpen = dis.readByte();
                    listNum = dis.readByte();
                    boolean isSuccess = listNum == 0;
                    id = dis.readByte();
                    break;
                case 1056:
                    slevel = dis.readInt();
                    GameUI.getInstance().setNextMenu((byte) 61, "Kỹ năng chiến đấu");
                    MenuUI.getInstance().initSkillBookList();
                    MenuUI.getInstance().bytMoveType = 2;
                    break;
                case 1057:
                    Hashtable _package_book = new Hashtable();
                    _isOpen = dis.readByte();
                    if (_isOpen > 0) {
                        for (_price = 0; _price < _isOpen; ++_price) {
                            _po = new PackageObject();
                            _po.intId = dis.readInt();
                            _po.shtIcon = dis.readShort();
                            _po.shtAddition = dis.readShort();
                            _po.bytQuality = dis.readByte();
                            _po.strName = dis.readUTF();
                            _po.strInfo = dis.readUTF();
                            GameUI.getInstance().addObjectImg(_po.shtIcon, "prop");
                            _package_book.put(new Integer(_price), _po);
                        }
                    }
                    Param.getInstance().hPackage = _package_book;
                    if (DCanvas.getInstance().UMenu != null && MenuUI.getInstance().bytMenuState == 61 && MenuUI.getInstance().bytTitleMove == 2 && !Param.getInstance().hPackage.isEmpty()) {
                        MenuUI.getInstance().setPackageDataRect("Khảm Thiên Thư", (short) 0, 0);
                        MenuUI.getInstance().twodialog.setPackageSettingData(Param.getInstance().hPackage);
                    }
                    break;
                case 1059:
                    l = dis.readInt();
                    listName = dis.readUTF();
                    tabName = dis.readUTF();
                    goodsNum = dis.readShort();
                    DebugFrame.getInstance().logIn("get gift: Time:" + l);
                    Param.Gifts_Time_Cout_Down = (long) (l * 1000);
                    Param.Gifts_Icon_Cout_Down = goodsNum;
                    break;
                case 3080:
                    slevel = dis.readInt();
                    _id = dis.readInt();
                    _price = dis.readInt();
                    l = dis.readInt();
                    i = dis.readInt();
                    if (Param.getInstance().htRolePlayer != null) {
                        GameUI.getInstance().updateOtherHP(slevel, _id, _price);
                        GameUI.getInstance().updateOtherMP(slevel, l, i);
                    }
                    break;
                case 3332:
                    _type = dis.readByte();
                    DebugFrame.getInstance().logIn("修改移动速度:");
                    _id = dis.readInt();
                    DebugFrame.getInstance().logIn("_type:" + _type + " _id:" + _id);
                    or = null;
                    if (_type == 2 && Param.getInstance().htRolePlayer != null) {
                        or = (ORole) Param.getInstance().htRolePlayer.get(new Integer(_id));
                    } else if (_type == 3 && Param.getInstance().htRoleMonster != null) {
                        or = (ORole) Param.getInstance().htRoleMonster.get(new Integer(_id));
                    }
                    if (or != null) {
                        byte speed_type = dis.readByte();
                        DebugFrame.getInstance().logIn("_speed type:" + speed_type);
                        if (speed_type < 3) {
                            or.addSpecialtiesState((byte) 5);
                        } else {
                            or.delSpecialtiesState((byte) 5);
                        }
                        if (_type == 2) {
                            or.setSpeed(speed_type);
                        }
                    }
                    break;
                case 3586:
                    _a_num = dis.readShort();
                    if (_a_num != 0) {
                        Param.getInstance().vSkillList = new Vector(1, 1);
                        for (sicon = 0; sicon < _a_num; ++sicon) {
                            NetParse.getInstance().readActiveSkillData(dis);
                        }
                        MenuUI.getInstance().iniSkillOccList();
                    }
                    sicon = dis.readShort();
                    if (sicon == 0) {
                        Param.getInstance().vSkillPassivityList = null;
                    } else {
                        Param.getInstance().vSkillPassivityList = new Vector(1, 1);
                        for (pngId = 0; pngId < sicon; ++pngId) {
                            NetParse.getInstance().readPassiveSkillData(dis);
                        }
                        MenuUI.getInstance().iniSkillOccList();
                    }
                    GameUI.getInstance().updateSkillShortcutKeys();
                    Param.getInstance().vSkillBook = new Vector();
                    listNum = dis.readByte();
                    if (listNum != 0) {
                        for (i = 0; i < listNum; ++i) {
                            NetParse.getInstance().readBookData(dis);
                        }
                    }
                    break;
                case 3587:
                    _type = dis.readByte();
                    if (_type == 1) {
                        if (Param.getInstance().vSkillList == null) {
                            Param.getInstance().vSkillList = new Vector(1, 1);
                        }
                        NetParse.getInstance().readActiveSkillData(dis);
                    } else {
                        if (Param.getInstance().vSkillPassivityList == null) {
                            Param.getInstance().vSkillPassivityList = new Vector(1, 1);
                        }
                        NetParse.getInstance().readPassiveSkillData(dis);
                    }
                    MenuUI.getInstance().iniSkillOccList();
                    break;
                case 3588:
                    DebugFrame.getInstance().logIn("更新一个技能*************************");
                    _type = dis.readByte();
                    _name = dis.readUTF();
                    DebugFrame.getInstance().logIn("技能_name:" + _name);
                    if (_type == 1) {
                        if (Param.getInstance().vSkillList != null) {
                            for (l = 0; l < Param.getInstance().vSkillList.size(); ++l) {
                                so = (SkillObject) Param.getInstance().vSkillList.elementAt(l);
                                if (so.strName.equals(_name)) {
                                    so.intId = dis.readInt();
                                    so.bytLv = dis.readByte();
                                    so.bytRank = dis.readByte();
                                    so.strInfo = dis.readUTF();
                                    id = dis.readByte();
                                    if (id == 1) {
                                        so.strNextInfo = dis.readUTF();
                                    } else {
                                        so.strNextInfo = "";
                                    }
                                    so.bytNeedPoints = dis.readShort();
                                    so.intNeedMoney = dis.readInt();
                                    so.bytCorrOcc = dis.readByte();
                                    ORPMe.ME.skillPoints = dis.readShort();
                                    so.intCDTimeMax = dis.readInt() * 1000;
                                    if (so.intCDTime > so.intCDTimeMax) {
                                        so.intCDTime = so.intCDTimeMax;
                                    }
                                    so.shtUseTime = dis.readShort();
                                    SkillObject.resetMagicContinuous(so);
                                    so.bytUserType = dis.readByte();
                                    so.bytAtkDistance = dis.readByte();
                                    so.shtHP = dis.readShort();
                                    _mp = dis.readShort();
                                    _fp = dis.readByte();
                                    _gp = dis.readByte();
                                    if (_mp != 0) {
                                        so.shtMp = _mp;
                                        so.bytMpType = 0;
                                    } else if (_fp != 0) {
                                        so.shtMp = _fp;
                                        so.bytMpType = 1;
                                    } else if (_gp != 0) {
                                        so.shtMp = _gp;
                                        so.bytMpType = 2;
                                    }
                                    if (so.bytKey != -1) {
                                        Param.getInstance().intShortcutKeys[so.bytKey][0] = so.intId;
                                        Param.getInstance().intShortcutKeys[so.bytKey][1] = so.intCDTime;
                                        Param.getInstance().intShortcutKeys[so.bytKey][2] = so.intCDTimeMax;
                                    }
                                    so.bytSkillPicId = dis.readShort();
                                    so.bytSkillAnuId = dis.readShort();
                                    DebugFrame.getInstance().logIn("主动技能png id :" + so.bytSkillPicId);
                                    DebugFrame.getInstance().logIn("主动技能anu id :" + so.bytSkillAnuId);
                                    so.bytRoleAction = dis.readByte();
                                    DebugFrame.getInstance().logIn("主动技能对应人物动作 :" + so.bytRoleAction);
                                    so.byteLayer = dis.readByte();
                                    DebugFrame.getInstance().logIn("主动技能显示层级(1 上 2 下) :" + so.byteLayer);
                                    so.bytDisplayPosYOffType = dis.readByte();
                                    DebugFrame.getInstance().logIn("主动技能显示偏移类型 :" + so.bytDisplayPosYOffType);
                                    so.blnSkillMultiAnimation = dis.readByte() == 1;
                                    break;
                                }
                            }
                        }
                    } else if (Param.getInstance().vSkillPassivityList != null) {
                        for (l = 0; l < Param.getInstance().vSkillPassivityList.size(); ++l) {
                            so = (SkillObject) Param.getInstance().vSkillPassivityList.elementAt(l);
                            if (so.strName.equals(_name)) {
                                so.intId = dis.readInt();
                                so.bytLv = dis.readByte();
                                so.bytRank = dis.readByte();
                                so.strInfo = dis.readUTF();
                                id = dis.readByte();
                                if (id == 1) {
                                    so.strNextInfo = dis.readUTF();
                                } else {
                                    so.strNextInfo = "";
                                }
                                so.bytNeedPoints = dis.readShort();
                                so.intNeedMoney = dis.readInt();
                                so.bytCorrOcc = dis.readByte();
                                ORPMe.ME.skillPoints = dis.readShort();
                                break;
                            }
                        }
                    }
                    MenuUI.getInstance().iniSkillOccList();
                    break;
                case 3590:
                    slevel = dis.readInt();
                    _isOpen = dis.readByte();
                    if (_isOpen == 1) {
                        _price = dis.readInt();
                        _name = dis.readUTF();
                        id = dis.readByte();
                        _mp = dis.readShort();
                        _info = dis.readUTF();
                        int _money = dis.readInt();
                        if (Param.getInstance().vCommonList != null) {
                            for (n = 0; n < Param.getInstance().vCommonList.size(); ++n) {
                                SkillObject _so = (SkillObject) Param.getInstance().vCommonList.elementAt(n);
                                if (_so.intId == slevel) {
                                    _so.intId = _price;
                                    _so.shtIcon = _mp;
                                    _so.strName = _name;
                                    _so.strInfo = _info;
                                    _so.bytLv = id;
                                    _so.intCDTime = _money;
                                    break;
                                }
                            }
                        }
                    } else if (Param.getInstance().vCommonList != null) {
                        for (pngId = 0; pngId < Param.getInstance().vCommonList.size(); ++pngId) {
                            if (((SkillObject) Param.getInstance().vCommonList.elementAt(pngId)).intId == slevel) {
                                Param.getInstance().vCommonList.removeElementAt(pngId);
                                if (Param.getInstance().vCommonList.isEmpty()) {
                                    Param.getInstance().vCommonList = null;
                                } else {
                                    MenuUI.getInstance().setChoiceMove(Param.getInstance().vCommonList.size(), MenuUI.getInstance().getOneMove(), MenuUI.getInstance().bytWordMaxH);
                                }
                                break;
                            }
                        }
                    }
                    if (DCanvas.getInstance().UMenu != null) {
                        MenuUI.getInstance().setStudySkill();
                    }
                    break;
                case 3592:
                    _a_num = dis.readShort();
                    _name = null;
                    for (_price = 0; _price < _a_num; ++_price) {
                        l = dis.readInt();
                        _useTime = dis.readShort();
                        for (_cdTimeMax = 0; _cdTimeMax < Param.getInstance().vSkillList.size(); ++_cdTimeMax) {
                            so = (SkillObject) Param.getInstance().vSkillList.elementAt(_cdTimeMax);
                            if (so != null && l == so.intId) {
                                so.shtUseTime = _useTime;
                                break;
                            }
                        }
                    }
                    return _PackID;
                case 3593:
                    slevel = dis.readInt();
                    if (Param.getInstance().vSkillList != null) {
                        for (_price = 0; _price < Param.getInstance().vSkillList.size(); ++_price) {
                            so = (SkillObject) Param.getInstance().vSkillList.elementAt(_price);
                            if (so.intId == slevel) {
                                so.intCDTimeMax = dis.readInt() * 1000;
                                so.intCDTime = dis.readInt() * 1000;
                                so.shtUseTime = dis.readShort();
                                so.bytAtkDistance = dis.readByte();
                                so.shtHP = dis.readShort();
                                short shtmp = dis.readShort();
                                id = dis.readByte();
                                _gp = dis.readByte();
                                if (shtmp != 0) {
                                    so.shtMp = shtmp;
                                    so.bytMpType = 0;
                                } else if (id != 0) {
                                    so.shtMp = id;
                                    so.bytMpType = 1;
                                } else if (_gp != 0) {
                                    so.shtMp = _gp;
                                    so.bytMpType = 2;
                                }
                                break;
                            }
                        }
                    }
                    break;
                case 3601:
                    _info = dis.readUTF();
                    k = dis.readByte();
                    _PicNum = dis.readByte();
                    i = dis.readInt();
                    _tempID = dis.readInt();
                    i = dis.readShort();
                    if (ORPMe.ME.bytState == 5) {
                        Param.lngCountDownStartTime = System.currentTimeMillis();
                        Param.lngCountDownMaxTime = (long) (i * 1000);
                        Param.lngCountDownLeftTime = Param.lngCountDownMaxTime;
                        StringBuffer var10000 = new StringBuffer(String.valueOf(GameUI.getInstance().strReliveName));
                        GameUI.getInstance().getClass();
                        Param.strCountDownTxt = var10000.append("Muốn phục sinh bạn, đồng ý？").toString();
                        GameUI.getInstance().strReliveName = _info;
                        GameUI.getInstance().bytReliveX = k;
                        GameUI.getInstance().bytReliveY = _PicNum;
                        GameUI.getInstance().intReliveHp = i;
                        GameUI.getInstance().intReliveMp = _tempID;
                        GameUI.getInstance().setDialog((byte) 6);
                    }
                    break;
                case 3858:
                    DebugFrame.getInstance().logIn("请求计费服务器,获得计费方式");
                    Param.Task_Fee_Type = dis.readByte();
                    if (Param.Task_Fee_Type != 0) {
                        if (Param.Task_Fee_Type == 1) {
                            Param.Task_Fee_Phone_Num = dis.readUTF();
                            Param.Task_Fee_Msg_TXT_1 = dis.readUTF();
                            Param.Task_Fee_Msg_TXT_2 = dis.readUTF();
                            Param.Fee_Trans_Id = dis.readUTF();
                            Param.Fee_SMS_Count = dis.readByte();
                        } else if (Param.Task_Fee_Type == 2) {
                            Param.Fee_Proxy_pCode = dis.readUTF();
                            Param.Fee_Proxy_ID = dis.readByte();
                            Param.Fee_Trans_Id = dis.readUTF();
                        }
                    }
                    Param.Fee_Type_Received = true;
                    Param.getInstance();
                    if (Param.Fee_Dialog_Accept && Param.Fee_Type_Received) {
                        NetSend.getInstance().sendAcceptFeeMessage_Double_Check();
                        Param.getInstance();
                        Param.Fee_Dialog_Accept = false;
                        Param.Fee_Type_Received = false;
                    }
                    break;
                case 5121:
                    _info = dis.readUTF();
                    Param.getInstance().blnIsGameClose = true;
                    NetManager.getInstance().stopNetManager(NetManager.getInstance().MC);
                    if (Macro.bytGameType != 1) {
                        GameControl.getInstance().CreateState((byte) 7);
                        DialogUI.getInstance().setDialog((byte) 7, "Đã ngắt kết nối khỏi máy chủ", (byte) 2);
                    } else {
                        if (FormDes.getInstance() != null) {
                            FormDes.getInstance().clean();
                        }
                        GameControl.getInstance().CreateState((byte) 7);
                        DialogUI.getInstance().setDialog((byte) 7, _info, (byte) 2);
                    }
                    break;
                case 6659:
                    _type = dis.readByte();
                    _po = NetParse.getInstance().readMeGoodsData(dis, true);
                    if (GameUI.getInstance().checkMeMenuUi(_type) && Param.getInstance().hPackage != null) {
                        NetParse.getInstance().clearTwoRect();
                        Param.getInstance().hPackage.remove(new Integer(_po.intPOindex));
                        GameUI.getInstance().addObjectImg(_po.shtIcon, "prop");
                        Param.getInstance().hPackage.put(new Integer(_po.intPOindex), _po);
                    }
                    break;
                case 6661:
                    NetParse.getInstance().dapNpcRect();
                    break;
                case 6662:
                    _type = dis.readByte();
                    k = dis.readByte();
                    _id = dis.readInt();
                    if (Param.getInstance().intSelectId == Param.getInstance().oSelectNpc.intUserId) {
                        MenuObject _mo = (MenuObject) Param.getInstance().vMenuMemory.elementAt(Param.getInstance().vMenuMemory.size() - 1);
                        if (_mo.bytStep == _type) {
                            NetParse.getInstance().clearTwoRect();
                            switch (_mo.bytType) {
                                case -12:
                                    if (Param.getInstance().vCommonList != null) {
                                        if (k == 0) {
                                            _tempID = ((SkillObject) Param.getInstance().vCommonList.elementAt(_id)).intId;
                                            Param.getInstance().vCommonList.removeElementAt(_id);
                                            MenuUI.getInstance().ifVectorNull();
                                            for (i = 0; i < MenuUI.getInstance().vTempVessel.size(); ++i) {
                                                if (_tempID == ((SkillObject) MenuUI.getInstance().vTempVessel.elementAt(i)).intId) {
                                                    MenuUI.getInstance().vTempVessel.removeElementAt(i);
                                                    if (MenuUI.getInstance().vTempVessel.isEmpty()) {
                                                        MenuUI.getInstance().vTempVessel = null;
                                                        MenuUI.getInstance().setButton(1, 100, 2);
                                                    } else {
                                                        MenuUI.getInstance().shtMenuMoveLength = (short) MenuUI.getInstance().vTempVessel.size();
                                                        MenuUI.getInstance().setChoiceMove(MenuUI.getInstance().shtMenuMoveLength, MenuUI.getInstance().getOneMove(), MenuUI.getInstance().bytWordMaxH);
                                                    }
                                                    break;
                                                }
                                            }
                                        } else {
                                            for (i = 0; i < Param.getInstance().vCommonList.size(); ++i) {
                                                if (((SkillObject) Param.getInstance().vCommonList.elementAt(i)).intId == _id) {
                                                    Param.getInstance().vCommonList.removeElementAt(i);
                                                    if (MenuUI.getInstance().ifVectorNull()) {
                                                        MenuUI.getInstance().shtMenuMoveLength = (short) Param.getInstance().vCommonList.size();
                                                        MenuUI.getInstance().setChoiceMove(MenuUI.getInstance().shtMenuMoveLength, MenuUI.getInstance().getOneMove(), MenuUI.getInstance().bytWordMaxH);
                                                    }
                                                    break;
                                                }
                                            }
                                            for (i = 0; i < MenuUI.getInstance().vTempVessel.size(); ++i) {
                                                if (((SkillObject) MenuUI.getInstance().vTempVessel.elementAt(i)).intId == _id) {
                                                    MenuUI.getInstance().vTempVessel.removeElementAt(i);
                                                    if (MenuUI.getInstance().vTempVessel.isEmpty()) {
                                                        MenuUI.getInstance().vTempVessel = null;
                                                        MenuUI.getInstance().setButton(1, 100, 2);
                                                    } else {
                                                        MenuUI.getInstance().shtMenuMoveLength = (short) MenuUI.getInstance().vTempVessel.size();
                                                        MenuUI.getInstance().setChoiceMove(MenuUI.getInstance().shtMenuMoveLength, MenuUI.getInstance().getOneMove(), MenuUI.getInstance().bytWordMaxH);
                                                    }
                                                    break;
                                                }
                                            }
                                        }
                                    }
                                    break;
                                case 12:
                                    if (Param.getInstance().vCommonList != null) {
                                        if (k == 0) {
                                            Param.getInstance().vCommonList.removeElementAt(_id);
                                            if (MenuUI.getInstance().ifVectorNull()) {
                                                MenuUI.getInstance().shtMenuMoveLength = (short) Param.getInstance().vCommonList.size();
                                                MenuUI.getInstance().setChoiceMove(MenuUI.getInstance().shtMenuMoveLength, MenuUI.getInstance().getOneMove(), MenuUI.getInstance().bytWordMaxH);
                                            }
                                        } else {
                                            i = (short) Param.getInstance().vCommonList.size();
                                            for (i = 0; i < i; ++i) {
                                                if (((SkillObject) Param.getInstance().vCommonList.elementAt(i)).intId == _id) {
                                                    Param.getInstance().vCommonList.removeElementAt(i);
                                                    if (MenuUI.getInstance().ifVectorNull()) {
                                                        MenuUI.getInstance().shtMenuMoveLength = (short) Param.getInstance().vCommonList.size();
                                                        MenuUI.getInstance().setChoiceMove(MenuUI.getInstance().shtMenuMoveLength, MenuUI.getInstance().getOneMove(), MenuUI.getInstance().bytWordMaxH);
                                                    }
                                                    break;
                                                }
                                            }
                                        }
                                    }
                                    break;
                                case 13:
                                    if (Param.getInstance().hPackage != null && !Param.getInstance().hPackage.isEmpty() && k == 1) {
                                        Param.getInstance().hPackage.remove(new Integer(_id));
                                        if (Param.getInstance().hPackage.isEmpty()) {
                                            Param.getInstance().hPackage = null;
                                            MenuUI.getInstance().setButton(1, 100, 2);
                                        }
                                    }
                                    break;
                                case 17:
                                    if (Param.getInstance().vCommonList != null) {
                                        if (k == 0) {
                                            Param.getInstance().vCommonList.removeElementAt(_id);
                                            if (MenuUI.getInstance().ifVectorNull()) {
                                                MenuUI.getInstance().shtMenuMoveLength = (short) Param.getInstance().vCommonList.size();
                                                MenuUI.getInstance().setChoiceMove(MenuUI.getInstance().shtMenuMoveLength, MenuUI.getInstance().getOneMove(), MenuUI.getInstance().bytWordMaxH);
                                            }
                                        } else {
                                            for (i = 0; i < Param.getInstance().vCommonList.size(); ++i) {
                                                if (((MakeObject) Param.getInstance().vCommonList.elementAt(i)).intId == _id) {
                                                    Param.getInstance().vCommonList.removeElementAt(i);
                                                    MenuUI.getInstance().ifVectorNull();
                                                    break;
                                                }
                                            }
                                        }
                                    }
                                    break;
                                default:
                                    if (Param.getInstance().vCommonList != null && !Param.getInstance().vCommonList.isEmpty()) {
                                        if (k == 0) {
                                            Param.getInstance().vCommonList.removeElementAt(_id);
                                            if (MenuUI.getInstance().ifVectorNull()) {
                                                MenuUI.getInstance().shtMenuMoveLength = (short) Param.getInstance().vCommonList.size();
                                                MenuUI.getInstance().setChoiceMove(MenuUI.getInstance().shtMenuMoveLength, MenuUI.getInstance().getOneMove(), MenuUI.getInstance().bytWordMaxH);
                                            }
                                        } else {
                                            i = (short) Param.getInstance().vCommonList.size();
                                            for (i = 0; i < i; ++i) {
                                                if (((PackageObject) Param.getInstance().vCommonList.elementAt(i)).intId == _id) {
                                                    Param.getInstance().vCommonList.removeElementAt(i);
                                                    if (MenuUI.getInstance().ifVectorNull()) {
                                                        if (_mo.bytType == 16) {
                                                            MenuUI.getInstance().setParcelPostButton(MenuUI.getInstance().getOneMove());
                                                        }
                                                        MenuUI.getInstance().shtMenuMoveLength = (short) Param.getInstance().vCommonList.size();
                                                        MenuUI.getInstance().setChoiceMove(MenuUI.getInstance().shtMenuMoveLength, MenuUI.getInstance().getOneMove(), MenuUI.getInstance().bytWordMaxH);
                                                    }
                                                    break;
                                                }
                                            }
                                        }
                                    }
                            }
                        }
                    }
                    break;
                case 7446:
                    _po = new PackageObject();
                    _po.intId = dis.readShort();
                    _po.strName = dis.readUTF();
                    _po.bytQuality = dis.readByte();
                    _po.intColor = Macro.INT_PROP_COLOR[_po.bytQuality];
                    _po.shtPOnum = dis.readByte();
                    _po.shtIcon = dis.readShort();
                    _po.strInfo = dis.readUTF();
                    _po.byteEquipType = dis.readByte();
                    _po.intPrice = _po.intPOindex = dis.readInt();
                    _po.shtLevel = dis.readShort();
                    if (DCanvas.getInstance().UMenu != null) {
                        GameControl.getInstance().delUIbase(MenuUI.getInstance().bytDelState);
                    }
                    NetParse.getInstance().addEquipDialog(_po);
                    break;
                case 7449:
                    Param.getInstance().bytAccouterBag = dis.readByte();
                    Param.getInstance().bytLeechdomBag = dis.readByte();
                    Param.getInstance().bytStuffBag = dis.readByte();
                    Param.getInstance().bytEspecialBag = dis.readByte();
                    if (GameUI.getInstance().checkMeMenuUi(10)) {
                        Param.getInstance().packageBoxMaxNum = Param.getInstance().bytAccouterBag;
                        if (DCanvas.getInstance().UMenu != null && Param.getInstance().hPackage == null && Param.getInstance().packageBoxMaxNum >= 40) {
                            MenuUI.getInstance().setButton(1, 100, 2);
                        }
                    } else if (GameUI.getInstance().checkMeMenuUi(36)) {
                        Param.getInstance().packageBoxMaxNum = Param.getInstance().bytLeechdomBag;
                        if (DCanvas.getInstance().UMenu != null && Param.getInstance().hPackage == null && Param.getInstance().packageBoxMaxNum >= 40) {
                            MenuUI.getInstance().setButton(1, 100, 2);
                        }
                    } else if (GameUI.getInstance().checkMeMenuUi(37)) {
                        Param.getInstance().packageBoxMaxNum = Param.getInstance().bytStuffBag;
                        if (DCanvas.getInstance().UMenu != null && Param.getInstance().hPackage == null && Param.getInstance().packageBoxMaxNum >= 40) {
                            MenuUI.getInstance().setButton(1, 100, 2);
                        }
                    } else if (GameUI.getInstance().checkMeMenuUi(39)) {
                        Param.getInstance().packageBoxMaxNum = Param.getInstance().bytEspecialBag;
                        if (DCanvas.getInstance().UMenu != null && Param.getInstance().hPackage == null && Param.getInstance().packageBoxMaxNum >= 40) {
                            MenuUI.getInstance().setButton(1, 100, 2);
                        }
                    }
                    break;
                case 7456:
                    boolean is = false;
                    _po = (PackageObject) Param.getInstance().HSInlay.get(new Integer(Param.getInstance().InlayIndex));
                    _PicNum = dis.readByte();
                    if (_PicNum == 1) {
                        Param.getInstance().hPackage.remove(new Integer(Param.getInstance().personalPackage.getCellBoxIndex()));
                        GameUI.getInstance().checkEquipStamina();
                        if (GameUI.getInstance().checkMeMenuUi(10)) {
                            MenuUI.getInstance().setInfoContent(Param.getInstance().hPackageEquip, MenuUI.getInstance().bytRoleMove);
                        }
                    }
                    i = dis.readInt();
                    i = dis.readByte();
                    i = dis.readShort();
                    _anuid = dis.readShort();
                    _po.DescribeProperty = dis.readUTF();
                    _y = dis.readByte();
                    _po.holeNum = _y;
                    if (_y > 0) {
                        _po.holeDate = new byte[_y];
                        for (i = 0; i < _y; ++i) {
                            _po.holeDate[i] = dis.readByte();
                        }
                    }
                    is = true;
                    if (is && Param.getInstance().RightDate) {
                        if (MenuUI.getInstance().getState() == 11) {
                            MenuUI.getInstance().inlayHole.setPopupShow();
                        }
                        Param.getInstance().RightDate = false;
                    }
                    break;
                case 7457:
                    Param.getInstance().intCrystalId = dis.readInt();
                    Param.getInstance().bytCrystalPlace = dis.readByte();
                    NetParse.getInstance().clearTwoRect();
                    if (DCanvas.getInstance().UMenu == null) {
                        GameControl.getInstance().CreateState((byte) 3);
                    }
                    Param.getInstance().blnCrystal = false;
                    MenuUI.getInstance().setState((byte) -5, "Cường Hóa");
                    break;
                case 7458:
                    _roleId = dis.readInt();
                    _po = (PackageObject) Param.getInstance().hPackageEquip.get(new Integer(4));
                    if (_po.intId == _roleId) {
                        StringBuffer _pvesb = new StringBuffer();
                        int _pveid = dis.readInt();
                        _tempID = dis.readInt();
                        _pveid = dis.readByte();
                        _pvesb.append("Thũ lĩnh giết：");
                        _pvesb.append(_pveid);
                        _pvesb.append("/");
                        _pvesb.append(_tempID);
                        if (_pveid > 0) {
                            String _pveInfo = dis.readUTF();
                            _pvesb.append("\n");
                            _pvesb.append(_pveInfo);
                        }
                        _po.strPveNumber = _pvesb.toString();
                        if (_po.bytsAggrandizement[0] != _pveid) {
                            DCanvas.getInstance().addInformation("Đồ ma đẳng cấp tăng lên " + _pveid + " cấp", 16642234);
                        }
                        _po.bytsAggrandizement[0] = (byte) _pveid;
                        StringBuffer _pvpsb = new StringBuffer();
                        int _pvpPveNumber = dis.readInt();
                        int num = dis.readInt();
                        byte _pvpLevel = dis.readByte();
                        _pvpsb.append("Thị tộc giết：");
                        _pvpsb.append(_pvpPveNumber);
                        _pvpsb.append("/");
                        _pvpsb.append(num);
                        if (_pvpLevel > 0) {
                            String _pvpInfo = dis.readUTF();
                            _pvpsb.append("\n");
                            _pvpsb.append(_pvpInfo);
                        }
                        _po.strPvpNumber = _pvpsb.toString();
                        if (((PackageObject) Param.getInstance().hPackageEquip.get(new Integer(4))).bytsAggrandizement[1] != _pvpLevel) {
                            DCanvas.getInstance().addInformation("Giết chóc đẳng cấp tăng lên tới " + _pvpLevel + " cấp", 16642234);
                        }
                        _po.bytsAggrandizement[1] = _pvpLevel;
                    }
                    break;
                case 7459:
                    _type = dis.readByte();
                    _id = dis.readInt();
                    DCanvas.getInstance().addInformation("Cổ lão phong ấn dần dần tán đi");
                    if (DCanvas.getInstance().UMenu != null && Param.getInstance().hPackage != null && Param.getInstance().hPackage.containsKey(new Integer(_type)) && ((PackageObject) Param.getInstance().hPackage.get(new Integer(_type))).intId == _id) {
                        ((PackageObject) Param.getInstance().hPackage.get(new Integer(_type))).bytSeal = 0;
                        MenuUI.getInstance().setInfoContent(Param.getInstance().hPackage, MenuUI.getInstance().getPropRectMove());
                    }
                    break;
                case 7460:
                    _type = dis.readByte();
                    FormDes.getInstance().showForm((byte) 44);
                    FormDes.getInstance().bytClarionPlace = _type;
                    break;
                case 7461:
                    _type = dis.readByte();
                    k = dis.readByte();
                    Param.getInstance().bytCrystalType = _type;
                    Param.getInstance().bytCrystalPlace = k;
                    GameUI.getInstance().setDialog((byte) 16);
                    break;
                case 7462:

                    _po = new PackageObject();
                    _po.strName = dis.readUTF();
                    _isOpen = dis.readByte();
                    if (_isOpen == 1) {
                        NetParse.getInstance().get(dis, _po);
                        _po.bytIsBind = dis.readByte();
                        _po.bytSeal = dis.readByte();
                        _po.shtStamina = dis.readShort();
                        _po.intPrice = dis.readInt();
                        Param.getInstance().GoodsSee = true;
                        GameUI.getInstance().getEquioAttribute(_po);
                        Param.getInstance().GoodsSee = false;
                        new FullInfo(_po.strName, _po.intColor, (byte) 42);
                        FullInfo.getInstance().setFullRectMenu_Vector();
                    } else {
                        _po.bytQuality = dis.readByte();
                        _po.strInfo = dis.readUTF();
                        _po.intPrice = dis.readInt();
                        StringBuffer _sb = new StringBuffer();
                        _sb.append(_po.strInfo);
                        _sb.append("\n");
                        _sb.append("Giá bán：");
                        _sb.append(_po.intPrice);
                        new FullInfo(_po.strName, _po.intColor, (byte) 42);
                        FullInfo.getInstance().setFullRectMenu(_sb.toString());
                    }

                    break;
                case 7463:
                    PackageObject po = (PackageObject) Param.getInstance().hPetPackEquip.get(new Integer(4));
                    int petId = dis.readInt();
                    byte type = dis.readByte();
                    Macro.PET_TPYE_EQUIP = type;
                    short var85 = dis.readShort();
                    break;
                case 7464:
                    byte petpacklist = dis.readByte();
                    String titleName = dis.readUTF();
                    byte packcount = dis.readByte();
                    Param.getInstance().packageBoxMaxNum = packcount;
                    byte equipcount = dis.readByte();
                    Macro.PET_EQUIP_NUM = equipcount;
                    Hashtable temp = null;
                    temp = new Hashtable();
                    for (i = 0; i < equipcount; ++i) {
                        _po = new PackageObject();
                        _po.shtPOnum = 1;
                        byte goodsIndex = dis.readByte();
                        _po.intPOindex = goodsIndex;
                        bnum = dis.readInt();
                        _po.intId = bnum;
                        short goodsIcon = dis.readShort();
                        _po.shtIcon = goodsIcon;
                        String goodsName = dis.readUTF();
                        _po.strName = goodsName;
                        byte equipType = dis.readByte();
                        zlevel = dis.readInt();
                        byte[] attributeValue = new byte[zlevel];
                        for (j = 0; j < zlevel; ++j) {
                            attributeValue[j] = dis.readByte();
                        }
                        bound = dis.readByte();
                        newnum = dis.readInt();
                        GameUI.getInstance().addObjectImg(_po.shtIcon, "prop");
                        temp.put(new Integer(_po.intPOindex), _po);
                    }
                    if (GameUI.getInstance().checkMeMenuUi(58)) {
                        Param.getInstance().hPackage = temp;
                        MenuUI.getInstance().setPetPack();
                    } else {
                        Param.getInstance().hImgObject = null;
                    }
                case 7465:
                case 11778:
                default:
                    break;
                case 7475:
                    _type = dis.readByte();
                    DebugFrame.getInstance().logIn("_type::: " + _type);
                    if (_type == 1) {
                        _str = ((PackageObject) Param.getInstance().hPackage.get(new Integer(Param.getInstance().personalPackage.getCellBoxIndex()))).strName;
                        _PicNum = MenuUI.getInstance().inlayHole.getCellBoxIndex();
                        int Pic = dis.readInt();
                        if (Pic <= 0) {
                            Pic = Param.getInstance().EachInlayPrice[_PicNum];
                        }
                        GameControl.getInstance().CreateState((byte) 7);
                        DialogUI.getInstance().setDialog((byte) 101, "Xác nhận dùng " + _str + " và " + Pic + " sò để khảm đá？", (byte) 2);
                    }
                    break;
                case 7476:
                    _type = dis.readByte();
                    _str = dis.readUTF();
                    GameControl.getInstance().CreateState((byte) 7);
                    if (_type == 0) {
                        DialogUI.getInstance().setDialog((byte) 113, _str, (byte) 2);
                    } else {
                        DialogUI.getInstance().setBagUpgradeType(_type);
                        DialogUI.getInstance().setDialog((byte) 112, _str, (byte) 2);
                    }
                    break;
                case 7577:
                    Param.getInstance();
                    Param.ASKING_ONCE = false;
                    _type = dis.readByte();
                    Param.getInstance().bitHoleTime = _type;
                    Param.getInstance().EachHolePrice = new int[_type];
                    for (_id = 0; _id < _type; ++_id) {
                        Param.getInstance().EachHolePrice[_id] = dis.readInt();
                    }
                    k = dis.readByte();
                    Param.getInstance().InlayTime = k;
                    Param.getInstance().EachInlayPrice = new int[k];
                    for (_id = 0; _id < k; ++_id) {
                        Param.getInstance().EachInlayPrice[_id] = dis.readInt();
                    }
                    _PicNum = dis.readByte();
                    Param.getInstance().RemoveTime = _PicNum;
                    Param.getInstance().EachRemovePirce = new int[_PicNum];
                    for (i = 0; i < _PicNum; ++i) {
                        Param.getInstance().EachRemovePirce[i] = dis.readInt();
                    }
                    Param.getInstance();
                    Param.ASKING_ONCE = true;
                    Param.getInstance().describeText = dis.readUTF();
                    break;
                case 7682:
                    _info = dis.readUTF();
                    _str = dis.readUTF();
                    _id = dis.readInt();
                    _taskNum = dis.readByte();
                    if (_taskNum == 1) {
                        DCanvas.getInstance().addInformation(_info + _str, _id);
                    } else {
                        DCanvas.getInstance().addInformation(_info + _str + "*" + _taskNum, _id);
                    }
                    break;
                case 10497:
                    _num = dis.readShort();
                    String[][] _string = (String[][]) null;
                    if (_num > 0) {
                        _string = new String[_num][3];
                        for (i = 0; i < _num; ++i) {
                            String _uname = dis.readUTF();
                            _string[i][0] = _uname;
                            _tempID = dis.readInt();
                            String _uinfo = dis.readUTF();
                            _string[i][1] = "Số hiệu：" + _tempID + _uinfo;
                        }
                    }
                    if (GameUI.getInstance().checkMeMenuUi(-34)) {
                        if (_string == null) {
                            DCanvas.getInstance().addInformation("Hiện tại không có hồ sơ sao chép");
                        } else {
                            Param.getInstance().vInfoContent = new Vector(1, 1);
                            for (i = 0; i < _num; ++i) {
                                Param.getInstance().vInfoContent.addElement(_string[i]);
                            }
                            MenuUI.getInstance().setFBCD();
                        }
                    }
                    break;
                case 32258:
                    face.GuildHub.recv(dis);
                    break;
                case 10499:
                    _a_num = dis.readShort();
                    sicon = dis.readShort();
                    pngId = dis.readShort();
                    Macro.MAP_X = sicon;
                    Macro.MAP_Y = pngId;
                    Macro.MAP_NUMBER = _a_num;
                    GameControl.getInstance().CreateState((byte) 7);
                    if (ORPMe.ME != null && ORPMe.ME.bytTeamRank == 0) {
                        // chua co to doi: hoi xac nhan truoc khi vao pho ban mot minh
                        DialogUI.getInstance().setDialog((byte) -62, "Bạn chưa có tổ đội.\nBạn muốn vào phó bản một mình?", (byte) 2);
                    } else {
                        DialogUI.getInstance().setDialog((byte) -20, "Chọn chế độ phó bản", (byte) 2);
                    }
                    break;
                case 10765:
                    _type = dis.readByte();
                    if (_type > 0) {
                        l = GameControl.getInstance().initCreateNpc(_type);
                        for (_PicNum = 0; _PicNum < _type; ++_PicNum) {
                            _MapFloatData = new short[]{dis.readShort(), dis.readShort(), 0, dis.readByte(), dis.readShort(), dis.readByte()};
                            ImageManager.getInstance().addNpcImage(_MapFloatData);
                        }
                        _PicNum = dis.readByte();
                        for (_taskNum = 0; _taskNum < _PicNum; ++_taskNum) {
                            ONpc _orn = new ONpc();
                            _id = dis.readInt();
                            _x = dis.readByte();
                            _y = dis.readByte();
                            _orn.newPlayer(_id, _x, _y);
                            _orn.intUserId = _id;
                            _orn.strTALK = dis.readUTF();
                            _orn.setRoleFrame((short) _orn.intUserId, (short) _id, (short) _id, false);
                            _orn.blnIsTalk = true;
                            _orn.blnNpc = false;
                            _orn.strNickName = "Biển Báo";
                            Map.getInstance().bytsNpcXY[l + _taskNum][0] = _y;
                            Map.getInstance().bytsNpcXY[l + _taskNum][1] = _x;
                            GameUI.getInstance().addObject(_orn);
                        }
                    }
                    _type = dis.readByte();
                    if (_type > 0) {
                        if (Param.getInstance().htTask == null) {
                            Param.getInstance().htTask = new Hashtable();
                            Map.getInstance().bytsTaskXY = new byte[Map.getInstance().bytRow][Map.getInstance().bytColumn];
                        }
                        for (k = 0; k < _type; ++k) {
                            Task _t = new Task();
                            _t.intUserId = dis.readInt();
                            _t.bytTaskType = 2;
                            _taskNum = dis.readByte();
                            byte item = dis.readByte();
                            _t.strNickName = dis.readUTF();
                            _t.newTask(_taskNum, item);
                            _t.setTaskPic((short) 1);
                            GameUI.getInstance().addObject(_t);
                        }
                    }
                    for (k = 0; k < 2; ++k) {
                        DebugFrame.getInstance().logIn(k == 0 ? "任务机关" : "任务物品");
                        _PicNum = dis.readByte();
                        if (_PicNum > 0) {
                            for (_taskNum = 0; _taskNum < _PicNum; ++_taskNum) {
                                short[] param = new short[6];
                                short i1 = dis.readShort();
                                _anuid = dis.readShort();
                                picSize = dis.readByte();
                                height = dis.readShort();
                                byte shadow = dis.readByte();
                                param[0] = i1;
                                param[1] = i1;
                                param[2] = _anuid;
                                param[3] = picSize;
                                param[4] = height;
                                param[5] = shadow;
                                DebugFrame.getInstance().logIn("pic/anu = " + i1 + "/" + _anuid);
                                ImageManager.getInstance().addTaskImage(param);
                            }
                            _taskNum = dis.readByte();
                            for (i = 0; i < _taskNum; ++i) {
                                NetParse.getInstance().readTaskData(dis, k == 0);
                            }
                        }
                    }
                    return _PackID;
                case 10769:
                    _type = dis.readByte();
                    Map.getInstance().shtBuildingId = new short[_type];
                    Map.getInstance().imgBuilding = new Image[_type];
                    Map.getInstance().shtBuildingId = new short[_type];
                    Map.getInstance().shtsBuildingWH = new short[_type][2];
                    Map.getInstance().defaultBuilding = ImageManager.CreateImage(String.valueOf(Map.getInstance().shtDefaultBuildingId), "building");
                    Map.getInstance().defaultBuildingWidth = (short) Map.getInstance().defaultBuilding.getWidth();
                    Map.getInstance().defaultBuildingHeight = (short) Map.getInstance().defaultBuilding.getHeight();
                    l = 0;
                    for (_PicNum = 0; _PicNum < _type; ++_PicNum) {
                        Map.getInstance().shtBuildingId[_PicNum] = dis.readShort();
                        Map.getInstance().imgBuilding[_PicNum] = Map.getInstance().defaultBuilding;
                        if (Map.getInstance().imgBuilding[_PicNum] != null) {
                            Map.getInstance().shtsBuildingWH[_PicNum][0] = Map.getInstance().defaultBuildingWidth;
                            Map.getInstance().shtsBuildingWH[_PicNum][1] = Map.getInstance().defaultBuildingHeight;
                            if (Map.getInstance().shtsBuildingWH[_PicNum][1] > l) {
                                l = Map.getInstance().shtsBuildingWH[_PicNum][1];
                            }
                        }
                    }
                    Map.getInstance().bytMaxDrawRow = (byte) (l / 16 + 1);
                    i = dis.readShort();
                    _MapFloatData = new short[i * 3];
                    for (_tempID = 0; _tempID < _MapFloatData.length; ++_tempID) {
                        _MapFloatData[_tempID] = dis.readShort();
                    }
                    Map.getInstance().setMapFloat(_MapFloatData, _type, Map.getInstance().shtBuildingId);
                    i = dis.readShort();
                    byte[] _MapFloatDataTransform = new byte[i];
                    dis.readFully(_MapFloatDataTransform);
                    Map.getInstance().setMapFloatTransform(_MapFloatDataTransform);
                    break;
                case 10770:
                    _num = dis.readShort();
                    short _l = dis.readShort();
                    if (_num == Map.getInstance().shtMapId) {
                        Map.getInstance().setOutJumpPointAppear(_l);
                    }
                    break;
                case 10771:
                    _info = dis.readUTF();
                    if (DialogUI.getInstance() != null && DialogUI.getInstance().bytDialogState == 10) {
                        GameControl.getInstance().delUIbase(7);
                    }
                    if (DCanvas.getInstance().ULoading != null) {
                        GameControl.getInstance().delUIbase(6);
                    }
                    break;
                case 10772:
                    if (Rms.bytEffect == 0 && Rms.blnWeather) {
                        Param.getInstance().peffect = null;
                        _type = dis.readByte();
                        k = dis.readByte();
                        if (Rms.blnWeather) {
                            if (_type != 0) {
                                if (Param.getInstance().peffect == null) {
                                    Param.getInstance().peffect = new Peffect();
                                }
                                Param.getInstance().peffect.setPeffect(_type, k);
                            } else if (Param.getInstance().peffect != null) {
                                Param.getInstance().peffect.setIsOver();
                            }
                        }
                    }
                    break;
                case 11281:
                case 11285:
                    _type = dis.readByte();
                    DebugFrame.getInstance().logIn("个人商店的物品数量 = " + _type);
                    _name = "";
                    _h = null;
                    if (_type > 0) {
                        _name = dis.readUTF();
                        _h = new Hashtable(_type);
                        for (id = 0; id < _type; ++id) {
                            _gp = dis.readByte();
                            if (_gp == 1) {
                                _po = NetParse.getInstance().readMeEquipData(dis);
                                _po.bytKey = _gp;
                            } else {
                                _po = NetParse.getInstance().readMeGoodsData(dis, false);
                                _po.bytKey = _gp;
                            }
                            _po.intPaiMaiPrice = dis.readInt();
                            _h.put(new Integer(_po.intPOindex), _po);
                        }
                    }
                    if (_h != null) {
                        Enumeration e = _h.elements();
                        while (e.hasMoreElements()) {
                            GameUI.getInstance().addObjectImg(((PackageObject) e.nextElement()).shtIcon, "prop");
                        }
                    }
                    MenuUI.getInstance().strShopName = _name;
                    NetParse.getInstance().clearTwoRect();
                    Param.getInstance().hShopPackage = _h;
                    if (GameUI.getInstance().checkMeMenuUi(-72)) {
                        MenuUI.getInstance().setInfoContent(Param.getInstance().hShopPackage, MenuUI.getInstance().personalShopSellPackage.getCellBoxIndex());
                    }
                    if (Param.getInstance().hShopPackage == null) {
                        Param.getInstance().hImgObject = null;
                    }
                    if (_PackID == 11281 && !MenuUI.getInstance().personalShopPersonalPackageTabIndexLoad && MenuUI.getInstance().isAnotherTab) {
                        Param.getInstance().packageBoxMaxNum = Param.getInstance().bytShopBag;
                        GameUI.getInstance().setNextMenu((byte) -35, "Cửa hàng cá nhân");
                        NetSend.getInstance().sendShop_OpenBag((byte) 1);

                    }
                    break;
                case 11282:
                    _type = dis.readByte();
                    _isOpen = dis.readByte();
                    DebugFrame.getInstance().logIn("包裹格子的数量：" + _isOpen);
                    Param.getInstance().packageBoxMaxNum = _isOpen == 0 ? Param.getInstance().packageBoxMaxNum : _isOpen;
                    if (Param.getInstance().personalPackage != null) {
                        Param.getInstance().personalPackage.reset(Param.getInstance().packageBoxMaxNum);
                    }
                    listNum = dis.readByte();
                    _h = new Hashtable();
                    if (_type == 1) {
                        for (_gp = 0; _gp < listNum; ++_gp) {
                            _po = NetParse.getInstance().readMeEquipData(dis);
                            _po.bytKey = _type;
                            _h.put(new Integer(_po.intPOindex), _po);
                        }
                    } else {
                        for (_gp = 0; _gp < listNum; ++_gp) {
                            _po = NetParse.getInstance().readMeGoodsData(dis, false);
                            _po.bytKey = _type;
                            _h.put(new Integer(_po.intPOindex), _po);
                        }
                    }
                    if (DCanvas.getInstance().UMenu != null) {
                        if (_h != null) {
                            Enumeration e = _h.elements();
                            while (e.hasMoreElements()) {
                                PackageObject _po0 = (PackageObject) e.nextElement();
                                _gp = -1;
                                if (Param.getInstance().hShopPackage != null) {
                                    _index = _po0.intPOindex;
                                    Enumeration e1 = Param.getInstance().hShopPackage.elements();
                                    while (e1.hasMoreElements()) {
                                        _po1 = (PackageObject) e1.nextElement();
                                        if (_index == _po1.bytBagPlace && _po0.intId == _po1.intId) {
                                            _po0.shtPOnum -= _po1.shtPOnum;
                                            if (_po0.shtPOnum == 0) {
                                                _h.remove(new Integer(_po0.intPOindex));
                                                _gp = 0;
                                            }
                                        }
                                    }
                                }
                                if (_gp != 0) {
                                    GameUI.getInstance().addObjectImg(_po0.shtIcon, "prop");
                                }
                            }
                        }
                        if (DCanvas.getInstance().UMenu != null) {
                            NetParse.getInstance().clearTwoRect();
                            Param.getInstance().hPackage = _h;
                            if (GameUI.getInstance().checkMeMenuUi(-35)) {
                                MenuUI.getInstance().setInfoContent(Param.getInstance().hPackage, Param.getInstance().personalPackage.getCellBoxIndex());
                            }
                        } else {
                            Param.getInstance().hImgObject = null;
                        }
                    }
                    break;
                case 11283:
                    slevel = dis.readInt();
                    _name = "";
                    _isOpen = dis.readByte();
                    if (_isOpen == 1) {
                        _name = dis.readUTF();
                    }
                    if (ORPMe.ME.intUserId == slevel) {
                        if (_isOpen == 1) {
                            ORPMe.ME.setStall(_name);
                            if (GameUI.getInstance().checkMeMenuUi(-35)) {
                                GameControl.getInstance().delUIbase(3);
                            }
                        } else {
                            ORPMe.ME.delStall();
                            DCanvas.getInstance().addInformation("Cửa hàng đã đóng");
                            GameControl.getInstance().delUIbase(3);
                            GameUI.getInstance().setButton();
                        }
                    }
                    if (Param.getInstance().htRolePlayer != null) {
                        _op = (ORPlayer) Param.getInstance().htRolePlayer.get(new Integer(slevel));
                        if (_op != null) {
                            if (_isOpen == 1) {
                                _op.setStall(_name);
                            } else {
                                _op.delStall();
                                GameControl.getInstance().delUIbase(3);
                            }
                        }
                    }
                    break;
                case 11284:
                    dis.readByte();
                    _type = dis.readByte();
                    _isOpen = dis.readByte();
                    if (DCanvas.getInstance().UMenu != null && (MenuUI.getInstance().bytMenuState == -35 || MenuUI.getInstance().bytMenuState == -72)) {
                        if (_isOpen == 1) {
                            _price = dis.readInt();
                            if (Param.getInstance().hShopPackage != null) {
                                _po = (PackageObject) Param.getInstance().hShopPackage.get(new Integer(_type));
                                if (_po != null) {
                                    _po.intPaiMaiPrice = _price;
                                    MenuUI.getInstance().setInfoContent(Param.getInstance().hShopPackage, MenuUI.getInstance().personalShopSellPackage.getCellBoxIndex());
                                }
                            }
                        } else if (Param.getInstance().hShopPackage != null) {
                            Param.getInstance().hShopPackage.remove(new Integer(_type));
                            if (Param.getInstance().hShopPackage.isEmpty()) {
                                Param.getInstance().hShopPackage = null;
                            }
                            MenuUI.getInstance().setInfoContent(Param.getInstance().hShopPackage, MenuUI.getInstance().personalShopSellPackage.getCellBoxIndex());
                        }
                    }
                    break;
                case 11298:
                    _type = dis.readByte();
                    _id = dis.readInt();
                    _name = dis.readUTF();
                    Param.getInstance().blnIsBaiShi = _type == 2;
                    Param.getInstance().intShiTuID = _id;
                    Param.getInstance().strShiTuName = _name;
                    GameUI.getInstance().setDialog((byte) 18);
                    break;
                case 11552:
                    _roleId = dis.readInt();
                    String str = dis.readUTF();
                    ORMonster _om = (ORMonster) Param.getInstance().htRoleMonster.get(new Integer(_roleId));
                    if (_om != null) {
                        _om.setAIChat(str);
                    }
                    break;
                case 11557:
                    _roleId = dis.readInt();
                    k = dis.readByte();
                    _PicNum = dis.readByte();
                    _om = (ORMonster) Param.getInstance().htRoleMonster.get(new Integer(_roleId));
                    if (_om != null) {
                        _om.bytConcealX = k;
                        _om.bytConcealY = _PicNum;
                        _om.pushTask((byte) 3, (byte) 5);
                    }
                    break;
                case 11570:
                    _num = dis.readShort();
                    if (_num == Map.getInstance().shtMapId) {
                        k = dis.readByte();
                        if (k == 1) {
                            short[] _p = new short[]{dis.readShort(), dis.readShort(), 0, dis.readByte(), dis.readShort(), dis.readByte()};
                            ImageManager.getInstance().addMonsterImage(_p);
                        }
                        _id = dis.readInt();
                        int _i = dis.readInt();
                        _tempID = dis.readInt();
                        _id = dis.readInt();
                        int _mpMax = dis.readInt();
                        _imageID = dis.readShort();
                        short _anuId = dis.readShort();
                        _om = (ORMonster) Param.getInstance().htRoleMonster.get(new Integer(_id));
                        if (_om != null) {
                            _om.intHP = _i;
                            _om.intHPMax = _tempID;
                            _om.intMP = _id;
                            _om.intMPMax = _mpMax;
                            _om.shtUpDataId = _imageID;
                            _om.pushTask((byte) 3, (byte) 4);
                        }
                    }
                    break;
                case 11571:
                    _type = dis.readByte();
                    k = dis.readByte();
                    _PicNum = dis.readByte();
                    if (_PicNum == 1) {
                        _taskNum = dis.readByte();
                        _tempID = dis.readInt();
                        Map.getInstance().creatRoleSkillArea(_taskNum, _tempID, _type, k, (short) 3000);
                    } else {
                        _taskNum = dis.readByte();
                        byte _i = dis.readByte();
                        Map.getInstance().creatSkillArea(_taskNum, _i, _type, k, (short) 3000, 1144385017);
                    }
                    break;
                case 11572:
                    slevel = dis.readInt();
                    _id = dis.readInt();
                    listNum = dis.readByte();
                    _name = dis.readUTF();
                    Param.getInstance().userID = slevel;
                    Param.getInstance().askID = _id;
                    Param.getInstance().answer = listNum;
                    Param.getInstance().dialog = _name;
                    GameUI.getInstance().setHintDialog((byte) -8, Param.getInstance().dialog);
                    break;
                case 11573:
                    slevel = dis.readInt();
                    Param.getInstance().PARTNER_COPYID = slevel;
                    sicon = dis.readShort();
                    Param.getInstance().PARTNER_WEDDINGID = sicon;
                    _name = dis.readUTF();
                    GameControl.getInstance().CreateState((byte) 7);
                    DialogUI.getInstance().setDialog((byte) -10, _name, (byte) 2);
                    break;
                case 11574:
                    byte _i = dis.readByte();
                    listName = dis.readUTF();
                    Param.getInstance().PARTNER_buy_type = _i;
                    Param.getInstance().dialog = listName;
                    GameUI.getInstance().setHintDialog((byte) -9, Param.getInstance().dialog);
                case 11007:
                    DebugFrame.getInstance().logIn("获取资源配置表!!!");
                    int _res = dis.readInt();
                    if (IResConfig.RES_CONFIG.length == _res) {
                        for (i = 0; i < _res; ++i) {
                            tabName = dis.readUTF();
                            _info = dis.readUTF();
                            _temp = dis.readUTF();
                            IResConfig.RES_CONFIG[i][1] = tabName;
                            IResConfig.RES_CONFIG[i][0] = _info;
                            IResConfig.RES_CONFIG[i][2] = _temp;
                        }
                    }
                    break;
                case 14850:
                    _roleId = dis.readInt();
                    k = dis.readByte();
                    if (Param.getInstance().htRolePlayer != null) {
                        _op = (ORPlayer) Param.getInstance().htRolePlayer.get(new Integer(_roleId));
                        if (_op != null) {
                            if (k == 2) {
                                _petId = dis.readShort();
                                i = dis.readByte();
                            } else {
                                _op.delPet();
                            }
                        }
                    }
                    break;
                case 14851:
                    _type = dis.readByte();
                    Macro.PET_CARRY = _type;
                    Hashtable _tmp = null;
                    _tmp = new Hashtable();
                    for (_PicNum = 0; _PicNum < _type; ++_PicNum) {
                        _po = new PackageObject();
                        _po.intPOindex = _PicNum;
                        _tempID = dis.readInt();
                        short sht = dis.readShort();
                        _po.shtStage = sht;
                        Macro.PET_STATGE = sht;
                        _anuid = dis.readShort();
                        _imageID = dis.readShort();
                        _po.shtType = _imageID;
                        Macro.PET_TYPE = _imageID;
                        picSize = dis.readByte();
                        _po.petKey = _tempID;
                        height = dis.readShort();
                        _po.shtIcon = height;
                        GameUI.getInstance().addObjectImg(_po.shtIcon, "prop");
                        _imgid = dis.readShort();
                        _po.shtPngId = _imgid;
                        _anuid = dis.readShort();
                        _po.shtAnuId = _anuid;
                        String name = dis.readUTF();
                        _po.strName = name;
                        _petRaise = dis.readInt();
                        _po.value = _petRaise;
                        DebugFrame.getInstance().logIn("_po.value:" + _po.value);
                        _tmp.put(new Integer(_po.intPOindex), _po);
                    }
                    if (_type > 0) {
                        Param.getInstance().bytPetSaleType = (byte) (dis.readByte() - 1);
                    } else {
                        DCanvas.getInstance().addInformation("Không có sủng vật");
                    }
                    if (GameUI.getInstance().checkMeMenuUi(33)) {
                        Param.getInstance().hPackage = _tmp;
                        MenuUI.getInstance().setPetList();
                    } else {
                        Param.getInstance().hImgObject = null;
                    }
                    break;
                case 14852:
                    _roleId = dis.readInt();
                    _id = dis.readInt();
                    _PicNum = dis.readByte();
                    _petId = dis.readShort();
                    i = dis.readShort();
                    i = dis.readShort();
                    _anuid = dis.readShort();
                    _y = dis.readByte();
                    String _petName = dis.readUTF();
                    int _petValue = dis.readInt();
                    short typePETID = dis.readShort();
                    short stagePETID = dis.readShort();
                    DebugFrame.getInstance().logIn("_petStage:" + _anuid);
                    if (_anuid == 1) {
                        i = -1;
                    }
                    ORPMe.ME.setPet(_roleId, (short) i, _anuid, typePETID, _petName);
                    break;
                case 14854:
                    int _roleid = dis.readInt();
                    _petRaise = dis.readInt();
                    byte idOk = dis.readByte();
                    DebugFrame.getInstance().logIn("" + idOk);
                    break;
                case 14856:
                    int _playerid = dis.readInt();
                    int petid = dis.readInt();
                    byte _donedeal = dis.readByte();
                    String var22 = dis.readUTF();
                    break;
                case 14858:
                    DebugFrame.getInstance().logIn("-----------宠物饲养值-----------");
                    PackageObject pot = new PackageObject();
                    int playerid = dis.readInt();
                    DebugFrame.getInstance().logIn("玩家ID：" + playerid);
                    ORPlayer playerObj = null;
                    if (Param.getInstance().htRolePlayer != null) {
                        playerObj = (ORPlayer) Param.getInstance().htRolePlayer.get(new Integer(playerid));
                    }
                    int pet = dis.readInt();
                    pot.petKey = pet;
                    DebugFrame.getInstance().logIn("要喂养的宠物ID：" + pet);
                    byte _die = dis.readByte();
                    pot.petDead = _die;
                    DebugFrame.getInstance().logIn("是否死亡 (1:活着  0:死亡) 死亡后宠物不再显示：" + _die);
                    byte _faceid = dis.readByte();
                    DebugFrame.getInstance().logIn("宠物表情id：" + _faceid);
                    int _value = dis.readInt();
                    pot.value = _value;
                    DebugFrame.getInstance().logIn("饲养值：" + _value);
                    short statge = dis.readShort();
                    pot.shtStage = statge;
                    if (statge == 2) {
                        _petATK = dis.readInt();
                        Macro.PET_PHYACT_VALUE = _petATK;
                        _persentspeed = dis.readInt();
                        Macro.PET_SPEED_VALUE = _persentspeed;
                    }
                    if (playerObj != null) {
                        ORPlayer.itSelectPetId = pet;
                        playerObj.hPackagePet.put(new Integer(pot.intPOindex), pot);
                    }
                    break;
                case 14860:
                    DebugFrame.getInstance().logIn("--------宠物经验--------");
                    int plid = dis.readInt();
                    DebugFrame.getInstance().logIn("玩家ID：" + plid);
                    int ptid = dis.readInt();
                    DebugFrame.getInstance().logIn("宠物ID：" + ptid);
                    int _growpoint = dis.readInt();
                    Macro.PET_GROW_POINTS = _growpoint;
                    DebugFrame.getInstance().logIn("成长点" + _growpoint);
                    int _fightEXE = dis.readInt();
                    Macro.PET_ACT_POINTS = _fightEXE;
                    DebugFrame.getInstance().logIn("战斗经验：" + _fightEXE);
                    break;
                case 14861:
                    _petATK = dis.readInt();
                    _persentspeed = dis.readInt();
                    short _ptImgid = dis.readShort();
                    short _ptAnuid = dis.readShort();
                    byte faceid = dis.readByte();
                    int var36 = dis.readInt();
                    break;
                case 14863:
                    DebugFrame.getInstance().logIn("--------宠物点数---------");
                    int _rid = dis.readInt();
                    DebugFrame.getInstance().logIn("玩家ID：" + _rid);
                    int _pid = dis.readInt();
                    DebugFrame.getInstance().logIn("宠物ID：" + _pid);
                    byte _slot = dis.readByte();
                    DebugFrame.getInstance().logIn("能力槽编号:" + _slot);
                    int _points = dis.readInt();
                    DebugFrame.getInstance().logIn("给该能力槽分配进化点后的点数：" + _points);
                    break;
                case 14864:
                    int rid = dis.readInt();
                    int pid = dis.readInt();
                    byte slotid = dis.readByte();
                    int _presentvalue = dis.readInt();
                    int var49 = dis.readInt();
                    break;
                case 14865:
                    int _petID = dis.readInt();
                    int _nextupqradetime = dis.readInt();
                    int _petMP = dis.readInt();
                    int _petSTR = dis.readInt();
                    Macro.PET_PHY_VALUE = _petSTR;
                    int _petAGI = dis.readInt();
                    Macro.PET_QUICK_VALUE = _petAGI;
                    int _petStamina = dis.readInt();
                    Macro.PET_SPIRIT_VALUE = _petStamina;
                    int _petIntellect = dis.readInt();
                    Macro.PET_WIT_VALUE = _petIntellect;
                    int _petLUK = dis.readInt();
                    Macro.PET_GOODLUCK_VALUE = _petLUK;
                    short _ATKQAP = dis.readShort();
                    byte _ATKDIS = dis.readByte();
                    short _petType = dis.readShort();
                    Macro.PET_TYPE = _petType;
                    String _petname = dis.readUTF();
                    int _petlevel = dis.readInt();
                    Macro.PET_LEVEL = _petlevel;
                    _petRaise = dis.readInt();
                    int _petFightExp = dis.readInt();
                    Macro.PET_ACT_POINTS = _petFightExp;
                    int _petWisdom = dis.readInt();
                    Macro.PET_WISDOM_VALUE = _petWisdom;
                    int _petLoyal = dis.readInt();
                    Macro.PET_LOYAL_VALUE = _petLoyal;
                    int _petAnger = dis.readInt();
                    Macro.PET_ANGER_VALUE = _petAnger;
                    int _petPhyAct = dis.readInt();
                    Macro.PET_PHYACT_VALUE = _petPhyAct;
                    int _petMaqicAct = dis.readInt();
                    Macro.PET_MAQICACT_VALUE = _petMaqicAct;
                    int _petSpeed = dis.readInt();
                    Macro.PET_SPEED_VALUE = _petSpeed;
                    int _petHitHome = dis.readInt();
                    Macro.PET_HIT_VALUE = _petHitHome;
                    int _petPhyCrit = dis.readInt();
                    Macro.PET_CRIT_VALUE = _petPhyCrit;
                    int var81 = dis.readInt();
                    break;
                case 14866:
                    int PETID = dis.readInt();
                    int persentlevel = dis.readInt();
                    Macro.PET_LEVEL = persentlevel;
                    int petMP = dis.readInt();
                    Macro.PET_MAQIC_POINTS = petMP;
                    int petSTR = dis.readInt();
                    Macro.PET_PHY_VALUE = petSTR;
                    int petAGI = dis.readInt();
                    Macro.PET_QUICK_VALUE = petAGI;
                    int petStamina = dis.readInt();
                    Macro.PET_SPIRIT_VALUE = petStamina;
                    int petIntellect = dis.readInt();
                    Macro.PET_WIT_VALUE = petIntellect;
                    int petLUK = dis.readInt();
                    Macro.PET_GOODLUCK_VALUE = petLUK;
                    DebugFrame.getInstance().logIn("宠物幸运值" + petLUK);
                    break;
                case 14867:
                    if (Param.getInstance().htPetSkillList == null) {
                        Param.getInstance().htPetSkillList = new Hashtable();
                    }
                    Vector petSkillList = null;
                    j = dis.readInt();
                    if (Param.getInstance().htPetSkillList.contains(new Integer(j))) {
                        petSkillList = (Vector) Param.getInstance().htPetSkillList.get(new Integer(j));
                    } else {
                        petSkillList = new Vector();
                        Param.getInstance().htPetSkillList.put(new Integer(j), petSkillList);
                    }
                    newnum = dis.readInt();
                    for (i = 0; i < newnum; ++i) {
                        so = new SkillObject();
                        sid = dis.readInt();
                        so.intId = sid;
                        String sname = dis.readUTF();
                        so.strName = sname;
                        slevel = dis.readInt();
                        so.bytLv = (byte) slevel;
                        sicon = dis.readShort();
                        so.shtIcon = sicon;
                        pngId = dis.readShort();
                        so.bytSkillPicId = pngId;
                        _anuid = dis.readShort();
                        so.bytSkillAnuId = _anuid;
                        petSkillList.addElement(so);
                    }
                    return _PackID;
                case 14868:
                    DebugFrame.getInstance().logIn("-------宠物技能列表--------");
                    if (Param.getInstance().htPetSkillList == null) {
                        Param.getInstance().htPetSkillList = new Hashtable();
                    }
                    petSkillList = null;
                    int cid = dis.readInt();
                    DebugFrame.getInstance().logIn("cid" + cid);
                    petSkillList = new Vector();
                    Param.getInstance().htPetSkillList.put(new Integer(cid), petSkillList);
                    int znum = dis.readInt();
                    Macro.petskillcount = znum;
                    Macro.petskill = new int[znum];
                    DebugFrame.getInstance().logIn("zzzz主动技能数量zzzz:" + znum);
                    String bdes;
                    for (bnum = 0; bnum < znum; ++bnum) {
                        so = new SkillObject();
                        int zsid = dis.readInt();
                        so.intId = zsid;
                        String zname = dis.readUTF();
                        so.strName = zname;
                        zlevel = dis.readInt();
                        so.bytLv = (byte) zlevel;
                        zicon = dis.readShort();
                        so.shtIcon = zicon;
                        bound = dis.readByte();
                        so.blnPassivity = bound != 1;
                        bdes = dis.readUTF();
                        so.strInfo = bdes;
                        int cd = dis.readInt();
                        so.intCDTimeMax = cd;
                        ztimelast = dis.readInt();
                        so.intCDTime = ztimelast;
                        aim = dis.readByte();
                        so.bytSelect = aim;
                        pn = dis.readByte();
                        so.bytUserType = pn;
                        _type = dis.readByte();
                        so.bytAtkDistance = _type;
                        _id = dis.readInt();
                        DebugFrame.getInstance().logIn("魔法伤害生命值:" + _id);
                        _price = dis.readInt();
                        DebugFrame.getInstance().logIn("物理伤害生命值:" + _price);
                        i = dis.readByte();
                        DebugFrame.getInstance().logIn("目标范围数量:" + i);
                        int hp = dis.readInt();
                        DebugFrame.getInstance().logIn("恢复生命值:" + hp);
                        _cdTimeMax = dis.readInt();
                        DebugFrame.getInstance().logIn("恢复魔法值:" + _cdTimeMax);
                        int usemaqic = dis.readInt();
                        DebugFrame.getInstance().logIn("消耗魔法值:" + usemaqic);
                        String magic = dis.readUTF();
                        DebugFrame.getInstance().logIn("魔法伤害属性类型:" + magic);
                        n = dis.readShort();
                        so.bytSkillPicId = n;
                        short anud = dis.readShort();
                        so.bytSkillAnuId = anud;
                        petSkillList.addElement(so);
                    }
                    bnum = dis.readInt();
                    DebugFrame.getInstance().logIn("bbbbb宠物被动技能数量bbbbb:" + bnum);
                    for (i = 0; i < bnum; ++i) {
                        so = new SkillObject();
                        bsid = dis.readInt();
                        so.intId = bsid;
                        String bname = dis.readUTF();
                        so.strName = bname;
                        blevel = dis.readInt();
                        so.bytLv = (byte) blevel;
                        bicon = dis.readShort();
                        so.shtIcon = bicon;
                        bdes = dis.readUTF();
                        so.strInfo = bdes;
                        petSkillList.addElement(so);
                    }
                    return _PackID;
                case 14869:
                    DebugFrame.getInstance().logIn("---------宠物控制--------");
                    blevel = dis.readInt();
                    DebugFrame.getInstance().logIn("宠物ID :" + blevel);
                    bound = dis.readByte();
                    Macro.pet_v = bound;
                    DebugFrame.getInstance().logIn("宠物行走速度:" + bound);
                    _Color = dis.readByte();
                    DebugFrame.getInstance().logIn("行走路径length:" + _Color);
                    byte[] fway = new byte[_Color];
                    for (i = 0; i < _Color; ++i) {
                        fway[i] = dis.readByte();
                        Macro.PET_PATH = fway;
                    }
                    return _PackID;
                case 14870:
                    byte _pnum = dis.readByte();
                    byte _petnum = dis.readByte();
                    Hashtable _package = new Hashtable();
                    for (bnum = 0; bnum < _petnum; ++bnum) {
                        _po = new PackageObject();
                        _index = dis.readByte();
                        _po.intPOindex = _index;
                        bsid = dis.readInt();
                        _po.petKey = bsid;
                        short _statge = dis.readShort();
                        _po.shtStage = _statge;
                        zicon = dis.readShort();
                        bicon = dis.readShort();
                        _po.shtType = bicon;
                        _Color = dis.readByte();
                        Kind = dis.readShort();
                        _po.shtIcon = Kind;
                        String _Name = dis.readUTF();
                        _po.strName = _Name;
                        sid = dis.readInt();
                        _po.value = sid;
                        DebugFrame.getInstance().logIn("包裹里面的饲养殖:" + sid);
                        Icon = dis.readShort();
                        _po.shtPngId = Icon;
                        _a_num = dis.readShort();
                        _po.shtAnuId = _a_num;
                        GameUI.getInstance().addObjectImg(_po.shtIcon, "prop");
                        _package.put(new Integer(_po.intPOindex), _po);
                    }
                    Param.getInstance().hPackage = _package;
                    if (GameUI.getInstance().checkMeMenuUi(33)) {
                        MenuUI.getInstance().setEquipImage(Param.getInstance().hPackage);
                    }
                    break;
                case 14871:
                    DebugFrame.getInstance().logIn("-------------更新人物宠物装备------------");
                    byte propnum = dis.readByte();
                    _index = dis.readByte();
                    Param.petValue = new int[2][4];
                    Hashtable _ht = new Hashtable();
                    for (blevel = 0; blevel < _index; ++blevel) {
                        PackageObject pob = new PackageObject();
                        byte index = dis.readByte();
                        pob.intPOindex = index;
                        j = dis.readInt();
                        pob.petKey = j;
                        short Statge = dis.readShort();
                        pob.shtStage = Statge;
                        Kind = dis.readShort();
                        short Type = dis.readShort();
                        pob.shtType = Type;
                        aim = dis.readByte();
                        Icon = dis.readShort();
                        pob.shtIcon = Icon;
                        Name = dis.readUTF();
                        pob.strName = Name;
                        _id = dis.readInt();
                        pob.value = _id;
                        pngId = dis.readShort();
                        pob.shtPngId = pngId;
                        _anuid = dis.readShort();
                        pob.shtAnuId = _anuid;
                        if (index == 8) {
                            Param.petValue[0][0] = j;
                            Param.petValue[0][1] = _id;
                            Param.petValue[0][3] = Statge;
                        }
                        GameUI.getInstance().addObjectImg(pob.shtIcon, "prop");
                        _ht.put(new Integer(pob.intPOindex), pob);
                    }
                    ORPMe.ME.hPackagePet = _ht;
                    MenuUI.getInstance().updatePetList();
                    break;
                case 14872:
                    ztimelast = dis.readInt();
                    aim = dis.readByte();
                    Macro.petskillcount = aim;
                    Macro.petskill = new int[aim];
                    for (i = 0; i < aim; ++i) {
                        slevel = dis.readInt();
                        _id = dis.readInt();
                        Macro.petskill[i] = slevel;
                    }
                    pn = dis.readByte();
                    for (slevel = 0; slevel < pn; ++slevel) {
                        _id = dis.readInt();
                    }
                    return _PackID;
                case 15105:
                    long _time1 = dis.readLong();
                    long _time2 = dis.readLong();
                    long _time3 = dis.readLong();
                    GameUI.getInstance().setOnlineTime(_time1, _time2, _time3);
                    break;
                case 15106:
                    Macro.FEE_POINT = dis.readInt();
                    break;
                case 15109:
                    DebugFrame.getInstance().logIn("8026获得商城数据解析：" + System.currentTimeMillis());
                    byte flagUpdate = dis.readByte();
                    if (flagUpdate == 1) {
                        DebugFrame.getInstance().logIn("8026更新解析开始：" + System.currentTimeMillis());
                        if (Param.MALL_TAB_LIST != null) {
                            for (int i20 = 0; i20 < Param.MALL_TAB_LIST.length; ++i20) {
                                RmsBase.deletRecord(Param.MALL_TAB_LIST[i20]);
                            }
                        }
                        Param.MALL_VERSION = dis.readShort();
                        final byte size = dis.readByte();
                        Param.MALL_EXTEND_LIST = new Vector(1, 1);

                        for (int i21 = 0; i21 < size; ++i21) {

                            String wwww = dis.readUTF();
                            DebugFrame.getInstance().logIn("MALL_EXTEND_LIST: " + wwww);
                            final String[] extendList = {new StringBuffer().append(wwww).toString(), new StringBuffer().append(dis.readByte()).toString()};
                            Param.MALL_EXTEND_LIST.addElement(extendList);
                        }
                        listNum = dis.readByte();
                        Param.strNotice = dis.readUTF();
                        if (listNum > 0) {
                            _h = new Hashtable(listNum);
                            Param.MALL_TAB_LIST = new String[listNum];
                            Param.MALL_BOX_NUM = new byte[listNum];
                            for (i = 0; i < listNum; ++i) {
                                tabName = dis.readUTF();
                                Param.MALL_TAB_LIST[i] = tabName;
                                goodsNum = dis.readShort();
                                Param.getInstance().packageBoxMaxNum = (byte) ((goodsNum / 8 + 1) * 8);
                                Param.MALL_BOX_NUM[i] = Param.getInstance().packageBoxMaxNum;
                                Hashtable _tab = null;
                                _tab = new Hashtable(goodsNum);
                                if (goodsNum > 0) {
                                    for (n = 0; n < goodsNum; ++n) {
                                        _po1 = new PackageObject();
                                        _po1.intPOindex = i;
                                        _po1.intId = dis.readInt();
                                        _po1.strName = dis.readUTF();
                                        _po1.bytQuality = dis.readByte();
                                        _po1.intColor = Macro.INT_PROP_COLOR[_po1.bytQuality];
                                        _po1.shtIcon = dis.readShort();
                                        _po1.strInfo = dis.readUTF();
                                        _po1.intPaiMaiPrice = dis.readInt();
                                        _po1.shtLevel = dis.readShort();
                                        _po1.bytBagPlace = dis.readByte();
                                        _po1.shtPOnum = dis.readShort();
                                        _tab.put(new Integer(n), _po1);
                                        RmsBase.addRecord(tabName, _po1.toBytes());
                                    }
                                }
                                RmsBase.colseRecord(tabName);
                                _h.put(new Integer(i), _tab);
                            }
                            Rms.delRMS("XJMALL");
                            Rms.saveMall(Param.MALL_VERSION, Param.strNotice, Param.MALL_TAB_LIST, Param.MALL_BOX_NUM, Param.MALL_EXTEND_LIST);
                            Param.getInstance().hMallPackage = _h;
                        } else {
                            DCanvas.getInstance().addInformation("Tạm thời chưa có thương phẩm");
                        }
                        DebugFrame.getInstance().logIn("8026更新解析结束：" + System.currentTimeMillis());
                    } else {
                        DebugFrame.getInstance().logIn("8026不更新读RMS开始：" + System.currentTimeMillis());
                        if (Param.MALL_TAB_LIST != null) {
                            _id = Param.MALL_TAB_LIST.length;
                            Param.getInstance().hMallPackage = new Hashtable(_id);
                            _name = null;
                            for (l = 0; l < _id; ++l) {
                                listName = Param.MALL_TAB_LIST[l];
                                _h = RmsBase.getRecordsHT(listName);
                                Param.getInstance().hMallPackage.put(new Integer(l), _h);
                                RmsBase.colseRecord(listName);
                            }
                        }
                        DebugFrame.getInstance().logIn("8026不更新读RMS结束：" + System.currentTimeMillis());
                    }
                    DebugFrame.getInstance().logIn("8026显示商城结束：" + System.currentTimeMillis());
                    break;
                case 15110:
                    Name = dis.readUTF();
                    _id = dis.readInt();
                    _price = dis.readInt();
                    i = dis.readByte();
                    _useTime = dis.readShort();
                    tabName = ((String[]) Param.getInstance().MALL_SHOW_LIST.elementAt(MenuUI.getInstance().getOneMove()))[1];
                    String[] _tempo = new String[]{Name, "" + _id, "" + _price, "" + i, "" + _useTime, tabName};
                    Param.getInstance().MALL_SHANGCHENG_SERIAL = _tempo;
                    if (GameUI.getInstance().checkMeMenuUi(-16)) {
                        MenuUI.getInstance().setState((byte) -18, "Nạp Điểm");
                    }
                    break;
                case 15112:
                    _type = dis.readByte();
                    if (_type != 0) {
                        Param.getInstance().MALL_CHANNEL_VLIST = new Vector(2, 2);
                        String[] list;
                        for (_price = 0; _price < _type; ++_price) {
                            list = new String[6];
                            i = dis.readByte();
                            listName = dis.readUTF();
                            tabName = dis.readUTF();
                            list[2] = "" + i;
                            list[3] = listName;
                            list[5] = tabName;
                            Param.getInstance().MALL_CHANNEL_VLIST.addElement(list);
                        }
                        listNum = dis.readByte();
                        if (listNum != 0) {
                            Param.getInstance().MALL_CHANNEL_SUB_VLIST = new Vector(3, 1);
                            for (l = 0; l < listNum; ++l) {
                                list = new String[6];
                                id = dis.readByte();
                                tabName = dis.readUTF();
                                _fp = dis.readByte();
                                String _tmpo = dis.readUTF();
                                _index = dis.readInt();
                                String jfInfo = dis.readUTF();
                                list[0] = "" + id;
                                list[1] = tabName;
                                list[2] = "" + _fp;
                                list[3] = _tmpo;
                                list[4] = "" + _index;
                                list[5] = jfInfo;
                                Param.getInstance().MALL_CHANNEL_SUB_VLIST.addElement(list);
                            }
                        }
                    }
                    if (GameUI.getInstance().checkMeSystemMenuUi(-16) || GameUI.getInstance().checkMeSystemMenuUi(-30)) {
                        NetParse.getInstance().clearTwoRect();
                        SystemMenuUI.getInstance().setState((byte) -18);
                    }
                    break;
                case 15124:
                    Name = dis.readUTF();
                    Param.getInstance().MALL_STR_RECORD = Name;
                    if (Name != null) {
                        GameUI.getInstance().setNextMenu((byte) -26, "Tra Cứu Chi Tiết");
                    }
                    break;
                case 15366:
                    _roleId = dis.readInt();
                    long sendTime = dis.readLong();
                    long upTime = dis.readLong();
                    long serverSendTime = dis.readLong();
                    dis.readUTF();
                    long recvTime = System.currentTimeMillis();
                    long downTime = recvTime - serverSendTime;
                    long total = recvTime - sendTime;
                    String info = _roleId + " .U:" + upTime + "/D:" + downTime + "/T:" + total + "ms\n";
                    Macro.tatalDefyTime += total;
                    Macro.hNetList.put(new Integer(_roleId), info);
                    ++Macro.missSum;
                    MenuUI.getInstance().scrolltext.keyDown();
                    break;
                case 16657:
                    _type = dis.readByte();
                    _id = dis.readInt();
                    if (_type == 1) {
                        _name = dis.readUTF();
                        if (Param.getInstance().htRoleNPC != null) {
                            ONpc _orn = GameUI.getInstance().getNpc(_id);
                            if (_orn != null) {
                                _orn.setChat(_name);
                                _orn.bytChatTime = 1;
                                if (GameUI.getInstance().bytHaveNpcChat > 0) {
                                    GameUI.getInstance().bytHaveNpcChat = (byte) (-GameUI.getInstance().bytHaveNpcChat);
                                }
                            }
                        }
                    } else if (Param.getInstance().htRoleNPC != null) {
                        ONpc _orn = GameUI.getInstance().getNpc(_id);
                        if (_orn != null) {
                            _orn.bytChatTime = 0;
                            _orn.strChat = null;
                            if (GameUI.getInstance().bytHaveNpcChat < 0) {
                                GameUI.getInstance().bytHaveNpcChat = (byte) (-GameUI.getInstance().bytHaveNpcChat);
                            }
                        }
                    }
                    break;
                case 23042:
                    _type = dis.readByte();
                    Param.getInstance().PARTNER_relation = _type;
                    Param.getInstance().IfLoad = false;
                    if (_type > 0) {
                        Param.getInstance().partner = NetParse.getInstance().readPartnerDate(dis, _type);
                        if (Param.getInstance().partner != null) {
                            Param.getInstance().partner.pushTask((byte) 0, (byte) 2, (byte) 1);
                        }
                        if (Param.getInstance().IfLoad) {
                            GameUI.getInstance().setNextMenu((byte) -50, "");
                            Param.getInstance().IfLoad = false;
                        }
                    } else {
                        GameUI.getInstance().setNextMenu((byte) -50, "");
                        DCanvas.getInstance().addInformation("Bạn không có đối tác");
                    }
                    break;
                case 23318:
                    slevel = dis.readInt();
                    _name = dis.readUTF();
                    ORPMe.ME.spouse = _name;
                    break;
                case 23825:
                    _type = dis.readByte();
                    k = dis.readByte();
                    if (k == 0) {
                        GameUI.getInstance().delRoleStateIcon((short) 1);
                        GameUI.getInstance().blnNewMail = false;
                    } else {
                        GameUI.getInstance().pushRoleStateIcon((short) 1);
                        GameUI.getInstance().blnNewMail = true;
                    }
                    break;
                case 23826:
                    Name = dis.readUTF();
                    _name = dis.readUTF();
                    if (!GameUI.getInstance().blnFight) {
                        NetParse.getInstance().initCue(Name, _name);
                    } else {
                        Param.getInstance().strFullTitle = Name;
                        Param.getInstance().strFullCue = _name;
                    }
                    if (!Param.getInstance().blnNpcOptionWork) {
                        Param.getInstance().blnNpcOptionWork = true;
                    }
                    break;
                case 23827:
                    _type = dis.readByte();
                    _id = dis.readInt();
                    or = null;
                    int _hp = dis.readInt();
                    if (_type == 2 && Param.getInstance().htRolePlayer != null) {
                        GameUI.getInstance().updateTeamHP((ORPlayer) Param.getInstance().htRolePlayer.get(new Integer(_id)), _hp, -1);
                        or = (ORole) Param.getInstance().htRolePlayer.get(new Integer(_id));
                    } else if (_type == 3 && Param.getInstance().htRoleMonster != null) {
                        or = (ORole) Param.getInstance().htRoleMonster.get(new Integer(_id));
                    }
                    if (or != null) {
                        or.intHP = _hp;
                        or.intHPMax = dis.readInt();
                        if (or.blnUseMp) {
                            or.intMP = dis.readInt();
                            if (_type == 2 && Param.getInstance().htRolePlayer != null) {
                                GameUI.getInstance().updateTeamMP((ORPlayer) Param.getInstance().htRolePlayer.get(new Integer(_id)), or.intMP, -1);
                                or = (ORole) Param.getInstance().htRolePlayer.get(new Integer(_id));
                            }
                            or.intMPMax = dis.readInt();
                        }
                    }
                    break;
                case 23828:
                    Name = dis.readUTF();
                    GameUI.getInstance().setHintDialog((byte) 5, Name);
                    break;
                case 23829:
                    slevel = dis.readInt();
                    _id = dis.readInt();
                    _name = dis.readUTF();
                    Param.getInstance().roleID = slevel;
                    Param.getInstance().playID = _id;
                    Param.getInstance().askdialog = _name;
                    GameUI.getInstance().setDialog((byte) -21);
                    break;
                case 24082:
                    _type = dis.readByte();
                    if (_type == 0) {
                        GameUI.getInstance().bytMakeSkill = 0;
                    } else {
                        GameUI.getInstance().bytMakeSkill = _type;
                    }
                    break;
                case 24083:
                    _roleId = dis.readInt();
                    GameUI.getInstance().intNowSkilful = _roleId;
                    break;
                case 24834:
                    _type = dis.readByte();
                    if (_type == 1) {
                        _id = dis.readInt();
                        _name = dis.readUTF();
                        Param.getInstance().intPkId = _id;
                        if (GameUI.getInstance().checkDialogPRI((byte) 13, (byte) 2)) {
                            DialogUI.getInstance().setDialog((byte) 13, _name + "Đã gửi cho bạn lời khiêu chiến, chấp nhận？", (byte) 2);
                        }
                    } else if (_type == 2) {
                        _id = dis.readInt();
                        _PicNum = dis.readByte();
                        _taskNum = dis.readByte();
                        short _totaltime = dis.readShort();
                        GameUI.getInstance().StartPK(_id, _PicNum, _taskNum, _totaltime);
                    } else if (_type == 3) {
                        dis.readByte();
                        GameUI.getInstance().endPK(true);
                    }
            }
        } catch (Exception var117) {
            var117.printStackTrace();
        }
        return _PackID;
    }
}