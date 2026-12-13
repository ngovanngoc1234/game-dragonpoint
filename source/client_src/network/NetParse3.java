package network;

import base.DCanvas;
import base.GameControl;
import base.Macro;
import base.Param;
import common.DrawBase;
import common.IDefines;
import common.RoleViewStyle;
import face.DialogUI;
import face.FormDes;
import face.FullInfo;
import face.GameUI;
import face.LandUI;
import face.LoadingUI;
import face.MenuUI;
import face.SystemMenuUI;
import java.io.ByteArrayInputStream;
import java.io.DataInputStream;
import java.util.Enumeration;
import java.util.Hashtable;
import java.util.Vector;
import javax.microedition.lcdui.Image;
import means.ChatContent;
import means.DebugFrame;
import means.ImageManager;
import means.QSprite;
import means.Rms;
import means.StringManager;
import model.AnimalObject;
import model.Box;
import model.MailObject;
import model.Map;
import model.ODecorative;
import model.ONpc;
import model.ORMonster;
import model.ORPMe;
import model.ORPlayer;
import model.ORole;
import model.PackageObject;
import model.PetObject;
import model.ResPoolFactory;
import model.ResPoolLevelFunction;
import model.SkillObject;
import model.Task;
import model.TaskObject;
import model.TeamObject;

public class NetParse3 {

    public short parsePacket(byte[] _disData) {
        short _PackID = -1;
        try {
            DataInputStream dis = new DataInputStream(new ByteArrayInputStream(_disData));
            _PackID = dis.readShort();
            String strPath;
            if (Macro.netRecvFollowDOS == _PackID) {
                Macro.BLN_HTTP_TIME = false;
                Macro.TIME_RESPONSE_CUT = System.currentTimeMillis();
                strPath = "R:" + Macro.netSendFollowDOS + ">" + Macro.netRecvFollowDOS + "=" + "T:" + (Macro.TIME_RESPONSE_CUT - Macro.TIME_START_CUT);
                if (Macro.netUseInfoVector.size() > 5) {
                    Macro.netUseInfoVector.removeAllElements();
                }
                Macro.netUseInfoVector.addElement(strPath);
            }
            byte _state;
            TeamObject _to = null;
            byte _NSelectNum;
            short _CNowNum;
            short _anuId;
            short _index;
            int _total;
            byte _d;
            byte i;
            int _i;
            byte var10002;
            byte _attackerType;
            boolean _stape;
            short _lv;
            String _str;
            byte _type;
            Vector _temp;
            byte _subtype;
            int _userID;
            int _playerId;
            short _map_id;
            int _changeHp;
            int _newplayerId;
            String jarURL;
            short level;
            byte[] _step;
            PackageObject _po;
            int _cd;
            int _hp;
            int _exp;
            short stamina;
            int _ConsortiaId;
            int POindex;
            int _maxcd;
            short _cdtype;
            int petKey;
            byte _isMale;
            Enumeration e;
            String strFileName;
            short _inlayanuId;
            String _name;
            short _imgId;
            ONpc npc;
            ORMonster om;
            String _info;
            short _inlayimgId;
            ONpc _On;
            byte[] _place;
            byte buffFace;
            short _icon;
            short _y;
            Enumeration e1;
            short petBuffPng;
            byte _occu;
            short petBuffAnu;
            short _bornx;
            Hashtable _h;
            boolean isUseLevelFunction;
            String[] loginArray;
            int _id;
            boolean _this;
            ORPlayer atc;
            ORole or;
            ORPlayer op;
            TaskObject toTask;
            LandUI var148;
            switch (_PackID) {
                case 735:
                    NetManager.getInstance().blnSendHeart = true;
                    NetHandler.sessionId = NetParse.getInstance().intPSessionId;
                    LandUI.getInstance().blnIsSaveLandInfo = true;
                    Macro.RELOAD_ROLE_ID = dis.readInt();
                    strPath = dis.readUTF();
                    if (GameControl.getInstance().isPhone && Param.MOBILE_USER_RUL != null) {
                        _str = Param.MOBILE_USER_RUL + Macro.RELOAD_ROLE_ID + strPath;
                        NetManager.sendHttpGet(_str);
                    }
                    _type = dis.readByte();
                    Macro.strsServerList = new String[_type];
                    Macro.shtsServerList = new short[_type];
                    Macro.blnServerList = new boolean[_type];
                    Macro.ServerState = new byte[_type];
                    short[] temp = new short[_type];
                    _subtype = 0;
                    for (i = 0; i < _type; ++i) {
                        _NSelectNum = dis.readByte();
                        if (Rms.ServiceID >= 0 && Rms.ServiceID < _type) {
                            temp[_NSelectNum - 1] = dis.readShort();
                            if (temp[_NSelectNum - 1] == Rms.ServiceID) {
                                Macro.shtsServerList[0] = Rms.ServiceID;
                                Macro.strsServerList[0] = dis.readUTF();
                                Macro.blnServerList[0] = dis.readByte() == 1;
                                Macro.ServerState[0] = dis.readByte();
                            } else {
                                ++_subtype;
                                Macro.shtsServerList[_subtype] = temp[_NSelectNum - 1];
                                Macro.strsServerList[_subtype] = dis.readUTF();
                                Macro.blnServerList[_subtype] = dis.readByte() == 1;
                                Macro.ServerState[_subtype] = dis.readByte();
                            }
                        } else {
                            Macro.shtsServerList[_NSelectNum - 1] = dis.readShort();
                            Macro.strsServerList[_NSelectNum - 1] = dis.readUTF();
                            Macro.blnServerList[_NSelectNum - 1] = dis.readByte() == 1;
                            Macro.ServerState[_NSelectNum - 1] = dis.readByte();
                        }
                    }
                    LandUI.getInstance().chooseServise = true;
                    if (!LandUI.getInstance().strLandAccounts.equals("")) {
                        Rms.saveUseCode(LandUI.getInstance().AutoLogin);
                        Rms.saveID(LandUI.getInstance().strLandAccounts, LandUI.getInstance().strLandPassword, LandUI.getInstance().blnIsSaveLandInfo);
                    } else {
                        Rms.saveID(Rms.strRmsName, Rms.strRmsPassword, Rms.blnIsSaveLandInfo);
                        Rms.saveUseCode(Rms.blnIsSava);
                    }
                    if (NetSend.reloadPending) {
                        // Doi nhan vat: vua dang nhap lai -> bo qua man chon may chu, chon lai may chu cu de nhan
                        // danh sach nhan vat (750). Phai tat chooseServise: LandUI xet co nay truoc chooseRole.
                        NetSend.reloadPending = false;
                        LandUI.getInstance().chooseServise = false;
                        if (Macro.RELOAD_Server_ID <= 0 && Macro.shtsServerList != null && Macro.shtsServerList.length > 0) {
                            Macro.RELOAD_Server_ID = Macro.shtsServerList[0];
                        }
                        NetSend.getInstance().sendSelectServer(Macro.RELOAD_Server_ID);
                    } else if (Param.getInstance().Tip_Content == null) {
                        NetSend.getInstance().sendLoadingTips();
                    }
                    break;
                case 736:
                    strPath = dis.readUTF();
                    if (strPath.indexOf("昵称") != -1) {
                        var148 = LandUI.getInstance();
                        LandUI.getInstance().getClass();
                        LandUI.getInstance().getClass();
                        var148.setTwoDialog(strPath, (byte) 0, (byte) -1);
                    } else {
                        LandUI.getInstance().twodialog = null;
                        DCanvas.getInstance().addInformation(strPath);
                        var148 = LandUI.getInstance();
                        LandUI.getInstance().getClass();
                        LandUI.getInstance().getClass();
                        LandUI.getInstance().getClass();
                        var148.setButton((byte) 0, (byte) -1, (byte) 1);
                    }
                    break;
                case 738:
                    DCanvas.getInstance().initRoleDefaultPart();
                    DCanvas.getInstance().readRoleDefaultPart(dis);
                    DCanvas.getInstance().initRoleFoundationPart();
                    DCanvas.getInstance().readRoleFoundationPart(dis);
                    LandUI.getInstance().chooseRole = true;
                    LandUI.getInstance().addFream();
                    if (LoadingUI.getInstance() != null) {
                        LoadingUI.getInstance().setSpeed(100);
                    }
                    break;
                case 750:
                    NetHandler.sessionId = NetParse.getInstance().intPSessionId;
                    dis.readShort();
                    _attackerType = dis.readByte();
                    DebugFrame.getInstance().logIn("玩家数量：" + _attackerType);
                    LandUI.getInstance().initRoleList();
                    if (_attackerType > 0) {
                        _place = new byte[_attackerType];
                        for (_state = 0; _state < _attackerType; ++_state) {
                            _place[_state] = dis.readByte();
                        }
                        for (_state = 0; _state < _attackerType; ++_state) {
                            _changeHp = dis.readInt();
                            _info = dis.readUTF();
                            DebugFrame.getInstance().logIn("_name:" + _info);
                            _NSelectNum = dis.readByte();
                            DebugFrame.getInstance().logIn("_vocationDesc:" + _NSelectNum);
                            i = dis.readByte();
                            _isMale = dis.readByte();
                            _inlayanuId = dis.readShort();
                            ORPlayer orplayer = new ORPlayer();
                            LandUI.getInstance().newRoleList(orplayer, _changeHp, _info, _NSelectNum, _inlayanuId, _isMale, _place[_state], i);
                            orplayer.addRoleAllRes(dis);
                            short[] DefaultesId;
                            if (QSprite.getPng(5, "/equip/" + orplayer.shtEquipId + ".png") == null || QSprite.getData(5, "/equip/" + orplayer.shtEquipAnuId + ".anu") == null) {
                                DefaultesId = ResPoolLevelFunction.getInstance()._getDefault_LF_Equip(orplayer.bytOccupation);
                                orplayer.addRoleRes(2, DefaultesId[0], DefaultesId[1]);
                            }
                            if (QSprite.getPng(6, "/weapon/" + orplayer.shtWeaponId + ".png") == null || QSprite.getData(6, "/weapon/" + orplayer.shtWeaponAnuId + ".anu") == null) {
                                DefaultesId = ResPoolLevelFunction.getInstance()._getDefault_LF_Weapon(orplayer.bytWeaponPart);
                                orplayer.addRoleRes(4, DefaultesId[0], DefaultesId[1]);
                            }
                            orplayer.pushTask((byte) 0, (byte) 2, (byte) 1);
                            orplayer.roleTaskAction(0);
                            LandUI.getInstance().hPlayerList.put(new Integer(_place[_state]), orplayer);
                        }
                    }
                    DCanvas.getInstance().setNetLoad(true);
                    var148 = LandUI.getInstance();
                    LandUI.getInstance().getClass();
                    LandUI.getInstance().getClass();
                    var148.setTwoDialog(LandUI.STRING_NEW_ROLE_DEFAULT, (byte) -1, (byte) -1);
                    NetSend.getInstance().sendNewRoleDefault();
                    break;
                case 751:
                    _userID = dis.readInt();
                    NetHandler.sessionId = _userID;
                    _str = dis.readUTF();
                    _name = dis.readUTF();
                    _info = dis.readUTF();
                    DebugFrame.getInstance().logIn("_httpURLAddr:" + _str);
                    DebugFrame.getInstance().logIn("_httpURLContext:" + _name);
                    DebugFrame.getInstance().logIn("_socketUrl:" + _info);
                    DebugFrame.getInstance().logIn("Rms.blnSelectHttp:" + Rms.blnSelectHttp);
                    Param.str_http_url = _str;
                    Param.str_http_context = _name;
                    Param.bln_socket_url = _info;
                    NetManager.getInstance().stopNetManager(NetManager.getInstance().MC);
                    if (Rms.blnSelectHttp) {
                        Param.bln_http_recont = true;
                        NetManager.getInstance().setConnectionType((byte) 1, _str + _name);
                    } else {
                        Param.bln_socket_recont = true;
                        NetManager.getInstance().setConnectionType((byte) 2, _info);
                    }
                    NetSend.getInstance().sendGetMap();
                    break;
                case 752:
                    _userID = dis.readInt();
                    for (_type = 0; _type < 3; ++_type) {
                        if (LandUI.getInstance().hPlayerList.containsKey(new Integer(_type)) && ((ORPlayer) LandUI.getInstance().hPlayerList.get(new Integer(_type))).intUserId == _userID) {
                            LandUI.getInstance().hPlayerList.remove(new Integer(_type));
                            break;
                        }
                    }
                    LandUI.getInstance().twodialog = null;
                    LandUI.getInstance().setAcrossInfo(LandUI.getInstance().bytDialogData[0]);
                    break;
                case 753:
                    _attackerType = dis.readByte();
                    _id = dis.readInt();
                    _name = dis.readUTF();
                    _subtype = dis.readByte();
                    i = dis.readByte();
                    _NSelectNum = dis.readByte();
                    _anuId = dis.readShort();
                    ORPlayer orplayer = new ORPlayer();
                    LandUI.getInstance().newRoleList(orplayer, _id, _name, _subtype, _anuId, _NSelectNum, _attackerType, i);
                    orplayer.addRoleAllRes(dis);
                    LandUI.getInstance().chooseRole = true;
                    LandUI.getInstance().setAcrossInfo(LandUI.getInstance().bytDialogData[0]);
                    LandUI.getInstance().twodialog = null;
                    orplayer.pushTask((byte) 0, (byte) 2, (byte) 1);
                    orplayer.roleTaskAction(0);
                    LandUI.getInstance().hPlayerList.put(new Integer(_attackerType), orplayer);
                    break;
                case 780:
                    Macro.TIME_RESPONSE_CUT = (long) ((int) (System.currentTimeMillis() - Macro.TIME_START_CUT));
                    Param.MOBILE_USER_RUL = dis.readUTF();
                    if (GameControl.getInstance().isPhone) {
                        strPath = "&s=" + (int) System.currentTimeMillis();
                        NetManager.sendHttpGet(Param.MOBILE_USER_RUL + strPath);
                        if (NetManager.message != null && !NetManager.message.equals("") && NetManager.message.indexOf("text/vnd.wap.wml") != -1) {
                            NetManager.sendHttpGet(Param.MOBILE_USER_RUL + strPath);
                        }
                    }
                    _attackerType = dis.readByte();
                    if (_attackerType > 0) {
                        loginArray = new String[_attackerType];
                        for (i = 0; i < _attackerType; ++i) {
                            loginArray[i] = dis.readUTF();
                        }
                        Param.getInstance().CHIAN_MOBILE_LOGIN_RUL = loginArray;
                        NetSend.getInstance().sendMobileLogin();
                    }
                case 781:
                default:
                    break;
                case 782:
                    _attackerType = dis.readByte();
                    DebugFrame.getInstance().logIn("获取 游戏包下载地址" + _attackerType);
                    switch (_attackerType) {
                        case 0:
                        case 2:
                        default:
                            return _PackID;
                        case 1:
                            _type = dis.readByte();
                            if (_type > 0) {
                                _name = dis.readUTF();
                                _changeHp = dis.readInt();
                                for (_playerId = 0; _playerId < _type; ++_playerId) {
                                    _str = dis.readUTF();
                                    jarURL = dis.readUTF();
                                    new MockDownConnector(_str, jarURL, _name, _changeHp);
                                }
                            }
                            return _PackID;
                    }
                case 783:
                    strPath = dis.readUTF();
                    _str = dis.readUTF();
                    Param.getInstance().accound = strPath;
                    Param.getInstance().password = _str;
                    _name = dis.readUTF();
                    Rms.saveUseCode(true);
                    Rms.saveID(strPath, _str, true);
                    LandUI.getInstance().twodialog = null;
                    GameControl.getInstance().CreateState((byte) 7);
                    DialogUI.getInstance().setDialog((byte) 22, _name, (byte) 2);
                    break;
                case 784:
                    _type = dis.readByte();
                    _index = dis.readShort();
                    if (_index != 0) {
                        Param.getInstance().Tip_time = _type;
                        Param.getInstance().Tip_Num = _index;
                        Param.getInstance().Tip_Content = new String[_index];
                        for (_changeHp = 0; _changeHp < _index; ++_changeHp) {
                            Param.getInstance().Tip_Content[_changeHp] = dis.readUTF();
                        }
                    }
                    break;
                case 1025:
                    if (ORPMe.ME != null) {
                        ORPMe.ME.shtHaoQuangPNG = dis.readShort();
                        ORPMe.ME.shtHaoQuangANU = dis.readShort();
                        ORPMe.ME.addRoleRes(15, ORPMe.ME.shtHaoQuangPNG, ORPMe.ME.shtHaoQuangANU);
                        ORPMe.ME.EXP = dis.readInt();
                        ORPMe.ME.NextEXP = dis.readInt();
                        ORPMe.ME.ShowEXP = dis.readInt();
                        ORPMe.ME.ShowNextEXP = dis.readInt();
                        ORPMe.ME.intHP = dis.readInt();
                        ORPMe.ME.intHPMax = dis.readInt();
                        if (ORPMe.ME.intHP > ORPMe.ME.intHPMax) {
                            ORPMe.ME.intHP = ORPMe.ME.intHPMax;
                        }
                        ORPMe.ME.intMP = dis.readInt();
                        ORPMe.ME.intMPMax = dis.readInt();
                        ORPMe.ME.Strength = dis.readShort();
                        ORPMe.ME.Agility = dis.readShort();
                        ORPMe.ME.Stamina = dis.readShort();
                        ORPMe.ME.Intellect = dis.readShort();
                        ORPMe.ME.Energy = dis.readShort();
                        ORPMe.ME.Luck = dis.readShort();
                        ORPMe.ME.AttackMax = dis.readInt();
                        ORPMe.ME.AttackMin = dis.readInt();
                        ORPMe.ME.MagicAttrack = dis.readInt();
                        ORPMe.ME.SKILLENEMY = dis.readInt();
                        ORPMe.ME.SKILLNUM = dis.readInt();
                        ORPMe.ME.PKWIN = dis.readInt();
                        ORPMe.ME.PKNUM = dis.readInt();
                        ORPMe.ME.ShadowDamage = dis.readInt();
                        ORPMe.ME.HolinessDamage = dis.readInt();
                        ORPMe.ME.FireDamage = dis.readInt();
                        ORPMe.ME.WaterDamage = dis.readInt();
                        ORPMe.ME.EarthDamage = dis.readInt();
                        ORPMe.ME.ArmLuckOdds = dis.readUTF();
                        ORPMe.ME.MagicLuckOdds = dis.readUTF();
                        ORPMe.ME.ArmTargetOdds = dis.readUTF();
                        ORPMe.ME.MagicTargetOdds = dis.readUTF();
                        ORPMe.ME.Recovery = dis.readInt();
                        ORPMe.ME.ShadowRecovery = dis.readInt();
                        ORPMe.ME.HolinessRecovery = dis.readInt();
                        ORPMe.ME.FireRecovery = dis.readInt();
                        ORPMe.ME.WaterRecovery = dis.readInt();
                        ORPMe.ME.EarthRecovery = dis.readInt();
                        ORPMe.ME.JookOdds = dis.readUTF();
                        ORPMe.ME.shtImmobilityTimeMax = dis.readShort();
                        ORPMe.ME.strAttrick = dis.readUTF();
                        ORPMe.ME.bytAtkDistance = dis.readByte();
                        ORPMe.ME.strConsortia = dis.readUTF();
                        ORPMe.ME.societyName = dis.readUTF();
                        ORPMe.ME.MasterName = dis.readUTF();
                        ORPMe.ME.appreticeName = dis.readUTF();
                        ORPMe.ME.skillPoints = dis.readShort();
                        if (DCanvas.getInstance().UMenu != null && MenuUI.getInstance().getState() == -7) {
                            MenuUI.getInstance().refreshRoleInfo();
                        }
                        if (MenuUI.getInstance().rView != null) {
                            MenuUI.getInstance().getClass();
                            RoleViewStyle.roleAbility = new int[]{ORPMe.ME.Strength, ORPMe.ME.Agility, ORPMe.ME.Stamina, ORPMe.ME.Intellect, ORPMe.ME.Stamina, ORPMe.ME.Energy, ORPMe.ME.Luck};
                        }
                    }
                    break;
                case 1026:
                    _userID = dis.readInt();
                    _lv = dis.readShort();
                    _hp = dis.readInt();
                    _changeHp = dis.readInt();
                    level = dis.readShort();
                    if (Param.getInstance().htRolePlayer != null) {
                        op = (ORPlayer) Param.getInstance().htRolePlayer.get(new Integer(_userID));
                        if (op != null) {
                            op.pushTask((byte) 3, (byte) 3);
                            op.shtLevel = _lv;
                            op.intHPMax = _hp;
                            op.intHP = _hp;
                            op.bytDrawNameType = -1;
                            if (op.blnUseMp) {
                                op.intMPMax = _changeHp;
                            }
                            op.intMP = _changeHp;
                            if (op.intUserId == ORPMe.ME.intUserId) {
                                ORPMe.ME.skillPoints = level;
                                GameUI.getInstance().bytMeLevel = GameUI.getInstance().getBytes(op.shtLevel);
                                DCanvas.getInstance().addInformation("Bạn thăng tới " + _lv + " cấp", 16642234);
                                GameUI.getInstance().pushFightInfo("Bạn thăng tới " + _lv + " cấp", (byte) 4);
                                if (DCanvas.getInstance().UMenu != null && MenuUI.getInstance().getState() == -7) {
                                    MenuUI.getInstance().refreshRoleInfo();
                                }
                            } else {
                                GameUI.getInstance().bytMeSelLevel = GameUI.getInstance().getBytes(op.shtLevel);
                            }
                        }
                    }
                    break;
                case 1027:
                    _attackerType = dis.readByte();
                    _id = dis.readInt();
                    if (_attackerType == 1) {
                        GameUI.getInstance().addGetExpGold(_id, 1);
                    } else if (_attackerType == 2) {
                        if (_id > 0) {
                            DCanvas.getInstance().addInformation("Nhận " + _id + " sò", 16642234);
                        } else {
                            DCanvas.getInstance().addInformation("Tiêu " + -_id + " sò", 16642234);
                        }
                    }
                    ORPMe.Gold += _id;
                    if (ORPMe.Gold < 0) {
                        ORPMe.Gold = 0;
                    }
                    break;
                case 1028:
                    _attackerType = dis.readByte();
                    _id = dis.readInt();
                    _exp = dis.readInt();
                    if (_attackerType == 1) {
                        GameUI.getInstance().addGetExpGold(_id, 0);
                    } else if (_attackerType == 2) {
                        DCanvas.getInstance().addInformation("Nhận được EXP: " + _id, 16642234);
                    }
                    GameUI.getInstance().pushFightInfo("Nhận được EXP: " + _id, (byte) 0);
                    ORPMe.ME.EXP = _exp;
                    ORPMe.ME.ShowEXP = dis.readInt();
                    if (DCanvas.getInstance().UMenu != null && MenuUI.getInstance().getState() == -7) {
                        MenuUI.getInstance().refreshRoleInfo();
                    }
                    break;
                case 1029:
                    NetParse.getInstance().readMeData(dis);
                    LoadingUI.getInstance().setSpeed(90);
                    Map.getInstance().setCameraTileXY(ORPMe.ME.bytTileX, ORPMe.ME.bytTileY);
                    LoadingUI.getInstance().setSpeed(100);
                    Macro.bytGameType = 1;
                    NetManager.getInstance().shtHeartTimeMax = 1000;
                    NetSend.getInstance().sendTimeAaking();
                    NetSend.getInstance().sendNotice((byte) 0);
                    break;
                case 1030:
                    if (Macro.bytGameType == 1) {
                        if (FormDes.getInstance() != null) {
                            FormDes.getInstance().clean();
                        }
                        GameControl.getInstance().CreateState((byte) 7);
                        DialogUI.getInstance().setDialog((byte) 7, "Ngắt kết nối máy chủ (1007)", (byte) 2);
                    } else {
                        GameControl.getInstance().CreateState((byte) 7);
                        DialogUI.getInstance().setDialog((byte) 7, "Ngắt kết nối máy chủ (1008)", (byte) 2);
                    }
                    NetManager.getInstance().stopNetManager(NetManager.getInstance().MC);
                    NetParse.getInstance().stopParse();
                    break;
                case 1032:
                    _userID = dis.readInt();
                    dis.readByte();
                    _type = dis.readByte();
                    _step = new byte[_type];
                    dis.readFully(_step);
                    _subtype = dis.readByte();
                    i = dis.readByte();
                    if (Param.getInstance().htRolePlayer != null) {
                        op = (ORPlayer) Param.getInstance().htRolePlayer.get(new Integer(_userID));
                        if (op != null) {
                            for (_cd = 0; _cd < _step.length; ++_cd) {
                                op.pushTask((byte) 1, _step[_cd]);
                            }
                            op.pushTask((byte) 7, _subtype, i);
                        }
                    }
                    break;
                case 1043:
                    strPath = dis.readUTF();
                    if (FullInfo.getInstance() != null) {
                        FullInfo.getInstance().setFullRectMenu(face.PowerHub.onInfoBase(strPath));
                    }
                    break;
                case 1058:
                    _attackerType = dis.readByte();
                    DebugFrame.getInstance().logIn("数量：" + _attackerType);
                    for (_id = 0; _id < _attackerType; ++_id) {
                        _state = dis.readByte();
                        DebugFrame.getInstance().logIn("更新快捷键页数：" + _state);
                        _subtype = dis.readByte();
                        DebugFrame.getInstance().logIn("更新快捷键位置 1-8：" + _subtype);
                        _playerId = dis.readInt();
                        DebugFrame.getInstance().logIn("更新快捷键 消耗品ID：" + _playerId);
                        _imgId = dis.readShort();
                        DebugFrame.getInstance().logIn("更新快捷键消耗品数量：" + _imgId);
                        if (Param.getInstance().intShortcutKeys[_subtype + (_state - 1) * 8][0] == _playerId) {
                            Param.getInstance().intShortcutKeys[_subtype + (_state - 1) * 8][5] = _imgId;
                        }
                    }
                    return _PackID;
                case 2562:
                    _attackerType = dis.readByte();
                    ORPMe.ME.bytOfficialRank = _attackerType;
                    break;
                case 2563:
                    DCanvas.getInstance().addInformation("Giải tán bang");
                    ORPMe.ME.bytOfficialRank = 0;
                    ORPMe.ME.strConsortia = "";
                    ORPMe.ME.bytDrawNameType = -1;
                    if (GameUI.getInstance().checkMeMenuUi(34)) {
                        GameControl.getInstance().delUIbase(MenuUI.getInstance().bytDelState);
                    }
                    break;
                case 2564:
                    _stape = false;
                    _type = dis.readByte();
                    ORPMe.ME.UpgradeConsortia = new int[_type];
                    for (i = 0; i < _type; ++i) {
                        ORPMe.ME.UpgradeConsortia[i] = dis.readInt();
                    }
                    _state = dis.readByte();
                    ORPMe.ME.UpgradeMember = new short[_state];
                    for (_changeHp = 0; _changeHp < _state; ++_changeHp) {
                        ORPMe.ME.UpgradeMember[_changeHp] = dis.readShort();
                    }
                    ORPMe.ME.ConsortiaLevel = dis.readByte();
                    ORPMe.ME.bytOfficialRank = dis.readByte();
                    _CNowNum = dis.readShort();
                    ORPMe.ME.shtCNowNum = _CNowNum;
                    level = dis.readShort();
                    _NSelectNum = dis.readByte();
                    i = dis.readByte();
                    ORPMe.ME.shtCAllNum = level;
                    strFileName = null;
                    _d = dis.readByte();
                    _temp = new Vector(1, 1);
                    for (i = 0; i < _d; ++i) {
                        _to = new TeamObject();
                        _to.intId = dis.readInt();
                        _to.strName = dis.readUTF();
                        _to.bytTroopRank = dis.readByte();
                        _to.blnIsOnLine = dis.readByte() == 1;
                        if (_to.blnIsOnLine) {
                            _occu = dis.readByte();
                            _to.setOcc(_occu);
                            _to.bytType = 1;
                            _to.shtLevel = dis.readShort();
                            _to.blnIsMale = dis.readByte() == 1;
                        }
                        NetParse.getInstance().addElement(_temp, _to);
                    }
                    _stape = true;
                    if (_stape) {
                        GameUI.getInstance().setNextMenu((byte) 34, ORPMe.ME.strConsortia);
                        NetParse.getInstance().clearTwoRect();
                        Param.getInstance().shtNoncePage = _NSelectNum;
                        Param.getInstance().shtAllPage = i;
                        MenuUI.getInstance().setRoleList((byte) 34, _temp);
                        Param.getInstance().vCommonList = _temp;
                        _stape = false;
                    } else {
                        DCanvas.getInstance().addInformation("Vui lòng thử lại");
                    }
                    break;
                case 2565:
                    _userID = dis.readInt();
                    _str = dis.readUTF();
                    _ConsortiaId = dis.readInt();
                    _info = dis.readUTF();
                    if (GameUI.getInstance().checkDialogPRI((byte) 12, (byte) 2)) {
                        NetParse.getInstance().clearTwoRect();
                        Param.getInstance().intConsortiaId = _ConsortiaId;
                        Param.getInstance().intGuildRoleId = _userID;
                        StringBuffer _sb = new StringBuffer();
                        _sb.append(_str);
                        _sb.append("Mới bạn tham gia");
                        _sb.append(_info);
                        _sb.append("bang hội");
                        DialogUI.getInstance().setDialog((byte) 12, _sb.toString(), (byte) 2);
                    }
                    break;
                case 2566:
                    _userID = dis.readInt();
                    _type = dis.readByte();
                    _name = "";
                    if (_type == 1) {
                        _name = dis.readUTF();
                    }
                    if (Param.getInstance().htRolePlayer != null) {
                        e = Param.getInstance().htRolePlayer.elements();
                        while (e.hasMoreElements()) {
                            ORole _or = (ORole) e.nextElement();
                            if (_or.intUserId == _userID) {
                                _or.strConsortia = _name;
                                _or.bytDrawNameType = -1;
                                if (_type == 1 && _userID == ORPMe.ME.intUserId) {
                                    ORPMe.ME.bytOfficialRank = 1;
                                    DCanvas.getInstance().addInformation("Đã tham gia bang hội " + _name, 12368827);
                                } else if (_userID == ORPMe.ME.intUserId) {
                                    ORPMe.ME.bytOfficialRank = 0;
                                    ORPMe.ME.strConsortia = "";
                                    ORPMe.ME.bytDrawNameType = -1;
                                    if (GameUI.getInstance().checkMeMenuUi(34)) {
                                        GameControl.getInstance().delUIbase(MenuUI.getInstance().bytDelState);
                                    }
                                    return _PackID;
                                }
                                return _PackID;
                            }
                        }
                    }
                    break;
                case 2567:
                    if (GameUI.getInstance().checkMeMenuUi(34)) {
                        NetSend.getInstance().sendConsortia((byte) 1, (byte) Param.getInstance().shtNoncePage, 1);
                    }
                    break;
                case 2568:
                    ORPMe.ME.ConsortiaName = dis.readUTF();
                    ORPMe.ME.MasterName = dis.readUTF();
                    ORPMe.ME.ConsortiaLevel = dis.readByte();
                    ORPMe.ME.shtCNowNum = dis.readShort();
                    new FullInfo(MenuUI.STRING_OPTION_INFROMATION, 0, (byte) 34);
                    FullInfo.getInstance().setFullRectMenu("Tên bang hội：" + ORPMe.ME.ConsortiaName + "\nBang chủ：" + ORPMe.ME.MasterName + "\nĐẳng cấp bang hội：" + ORPMe.ME.ConsortiaLevel + "\nThành viên bang hội: " + ORPMe.ME.shtCNowNum + " người");
                    break;
                case 2569:
                    ORPMe.ME.ConsortiaLevel = dis.readByte();
                    ORPMe.ME.shtCNowNum = dis.readShort();
                    break;
                case 3074:
                    strPath = dis.readUTF();
                    Param.getInstance().strTroopInviteName = strPath;
                    if (!Rms.blnTeam) {
                        NetSend.getInstance().sendTeamInvite((byte) 0);
                        return 3074;
                    }
                    if (GameUI.getInstance().checkDialogPRI((byte) 11, (byte) 2)) {
                        DialogUI.getInstance().setDialog((byte) 11, strPath + " mời bạn gia nhập đội ngũ, đồng ý không?", (byte) 2);
                    }
                    break;
                case 3075:
                    _attackerType = dis.readByte();
                    _temp = new Vector(_attackerType, 1);
                    for (_state = 0; _state < _attackerType; ++_state) {
                        _to = new TeamObject();
                        _to.bytTeamId = dis.readByte();
                        _to.intId = dis.readInt();
                        _to.strName = dis.readUTF();
                        i = dis.readByte();
                        _to.setOcc(i);
                        _to.blnIsMale = dis.readByte() == 1;
                        _to.shtLevel = dis.readShort();
                        _to.bytTroopRank = dis.readByte();
                        _to.blnIsOnLine = dis.readByte() == 1;
                        _temp.addElement(_to);
                        if (_to.strName.equals(ORPMe.ME.strNickName)) {
                            ORPMe.ME.bytMeTeamID = _to.bytTeamId;
                            ORPMe.ME.bytTeamRank = _to.bytTroopRank;
                        }
                        GameUI.getInstance().setTeamNameColor(_to.strName, true);
                        if (ORPMe.ME.bytCountry == 1) {
                            if (_to.blnIsMale) {
                                _to.bytHead = 0;
                            } else {
                                _to.bytHead = 1;
                            }
                        } else if (_to.blnIsMale) {
                            _to.bytHead = 2;
                        } else {
                            _to.bytHead = 3;
                        }
                    }
                    Param.getInstance().vTeam = _temp;
                    NetParse.getInstance().TeamPlayerChange();
                    GameUI.getInstance().addTeamer();
                    DCanvas.getInstance().addInformation("Tham gia nhóm");
                    NetParse.getInstance().optionTroop();
                    break;
                case 3076:
                    _to = new TeamObject();
                    _to.bytTeamId = dis.readByte();
                    _to.intId = dis.readInt();
                    _to.strName = dis.readUTF();
                    _to.setOcc(dis.readByte());
                    _to.blnIsMale = dis.readByte() == 1;
                    _to.shtLevel = dis.readShort();
                    _to.bytTroopRank = dis.readByte();
                    _to.blnIsOnLine = true;
                    if (ORPMe.ME.bytCountry == 1) {
                        if (_to.blnIsMale) {
                            _to.bytHead = 0;
                        } else {
                            _to.bytHead = 1;
                        }
                    } else if (_to.blnIsMale) {
                        _to.bytHead = 2;
                    } else {
                        _to.bytHead = 3;
                    }
                    NetParse.getInstance().clearTwoRect();
                    DCanvas.getInstance().addInformation(_to.strName + " đã tham gia nhóm", 16777215);
                    GameUI.getInstance().pushTeam(_to);
                    GameUI.getInstance().setTeamNameColor(_to.strName, true);
                    NetParse.getInstance().TeamPlayerChange();
                    GameUI.getInstance().addTeamer();
                    NetParse.getInstance().optionTroop();
                    break;
                case 3077:
                    _userID = dis.readInt();
                    for (_type = 0; _type < Param.getInstance().vTeam.size(); ++_type) {
                        if (((TeamObject) Param.getInstance().vTeam.elementAt(_type)).intId == _userID) {
                            GameUI.getInstance().setTeamNameColor(((TeamObject) Param.getInstance().vTeam.elementAt(_type)).strName, false);
                            Param.getInstance().vTeam.removeElementAt(_type);
                            GameUI.getInstance().addTeamer();
                            NetParse.getInstance().TeamPlayerChange();
                            NetParse.getInstance().optionTroop();
                            return _PackID;
                        }
                    }
                    return _PackID;
                case 3078:
                    _attackerType = dis.readByte();
                    _id = dis.readInt();
                    _index = dis.readShort();
                    if (Param.getInstance().vTeam != null) {
                        _to = null;
                        for (i = 0; i < Param.getInstance().vTeam.size(); ++i) {
                            if (((TeamObject) Param.getInstance().vTeam.elementAt(i)).intId == _id) {
                                _to = (TeamObject) Param.getInstance().vTeam.elementAt(i);
                                break;
                            }
                        }
                        NetParse.getInstance().RankTeam();
                        switch (_attackerType) {
                            case 1:
                                if (_to != null) {
                                    _to.bytTeamId = (byte) _index;
                                    if (_to.strName.equals(ORPMe.ME.strNickName)) {
                                        ORPMe.ME.bytMeTeamID = _to.bytTeamId;
                                        DCanvas.getInstance().addInformation("Bạn được điều đến tiểu đội " + _to.bytTeamId, 16642234);
                                    }
                                    NetParse.getInstance().TeamPlayerChange();
                                }
                                GameUI.getInstance().addTeamer();
                                break;
                            case 2:
                                if (_to.strName.equals(ORPMe.ME.strNickName)) {
                                    _info = "";
                                    if (_to.bytTroopRank < _index) {
                                        if (_index == 2) {
                                            _info = "Bạn đã trở thành trợ thủ đội ngũ";
                                        } else if (_index == 3) {
                                            _info = "Bạn đã trở thành thủ lĩnh đội ngũ";
                                        }
                                    } else if (_index == 1 && _to.bytTroopRank == 2) {
                                        _info = "Bạn không còn là trợ thủ đội ngũ";
                                    } else {
                                        _info = "Bạn không còn là đội trưởng";
                                    }
                                    ORPMe.ME.bytTeamRank = (byte) _index;
                                    DCanvas.getInstance().addInformation(_info);
                                } else if (_index == 1 && _to.bytTroopRank == 2) {
                                    DCanvas.getInstance().addInformation(_to.strName + " không còn là trợ thủ", 16777215);
                                } else if (_index == 2) {
                                    DCanvas.getInstance().addInformation(_to.strName + " trợ thành trợ lý nhóm", 16777215);
                                } else if (_index == 3) {
                                    DCanvas.getInstance().addInformation(_to.strName + " trở thánh đội trưởng", 16777215);
                                }
                                _to.bytTroopRank = (byte) _index;
                                break;
                            case 3:
                                _to.blnIsOnLine = _index == 1;
                                DCanvas.getInstance().addInformation(_to.strName + (_to.blnIsOnLine ? "Online" : "Offline"));
                                break;
                            case 4:
                                _to.shtLevel = _index;
                                break;
                            case 5:
                                _to.setOcc((byte) _index);
                        }
                        NetParse.getInstance().optionTroop();
                    }
                    break;
                case 3079:
                    strPath = dis.readUTF();
                    DCanvas.getInstance().addInformation(strPath);
                    ORPMe.ME.bytTeamRank = 0;
                    ORPMe.ME.bytMeTeamID = 0;
                    if (Param.getInstance().vTeam != null) {
                        for (_type = 0; _type < Param.getInstance().vTeam.size(); ++_type) {
                            GameUI.getInstance().setTeamNameColor(((TeamObject) Param.getInstance().vTeam.elementAt(_type)).strName, false);
                        }
                        NetParse.getInstance().TeamPlayerChange();
                    }
                    Param.getInstance().vTeam = null;
                    Param.getInstance().bytsMyTeam = null;
                    NetParse.getInstance().optionTroop();
                    break;
                case 3081:
                    _attackerType = dis.readByte();
                    _str = dis.readUTF();
                    if (DCanvas.getInstance().UMenu != null && MenuUI.getInstance().getState() == _attackerType && FullInfo.getInstance() != null) {
                        FullInfo.getInstance().setFullRectMenu(_str);
                    }
                    break;
                case 3329:
                    DebugFrame.getInstance().logIn("收到一个新的BUFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFF");
                    _attackerType = dis.readByte();
                    _id = dis.readInt();
                    or = null;
                    if (_attackerType == 2 && Param.getInstance().htRolePlayer != null) {
                        or = (ORole) Param.getInstance().htRolePlayer.get(new Integer(_id));
                    } else if (_attackerType == 3 && Param.getInstance().htRoleMonster != null) {
                        or = (ORole) Param.getInstance().htRoleMonster.get(new Integer(_id));
                    }
                    if (or != null) {
                        _changeHp = dis.readInt();
                        DebugFrame.getInstance().logIn("_buffID=" + _changeHp);
                        _playerId = dis.readInt();
                        DebugFrame.getInstance().logIn("_playerId=" + _playerId);
                        _NSelectNum = dis.readByte();
                        DebugFrame.getInstance().logIn("_buffType=" + _NSelectNum);
                        dis.readByte();
                        _cd = dis.readShort() * 1000;
                        if (_cd < 0) {
                            _cd = 0;
                        }
                        _inlayimgId = dis.readShort();
                        DebugFrame.getInstance().logIn("_buff icon=" + _inlayimgId);
                        _name = dis.readUTF();
                        DebugFrame.getInstance().logIn("_name=" + _name);
                        _info = dis.readUTF();
                        buffFace = dis.readByte();
                        petBuffPng = dis.readShort();
                        petBuffAnu = dis.readShort();
                        if (buffFace == 1 && _attackerType == 2) {
                            QSprite petSprite = ((ORPlayer) or).addRoleRes(5, petBuffPng, petBuffAnu);
                            if (petSprite != null) {
                                ((ORPlayer) or).blnSelectedRide = true;
                                ((ORPlayer) or).blnNeedConcealRidePet = false;
                                IDefines.MENU_UI_PET_ATTRI_TITLE_VAL[0] = "--";
                                IDefines.MENU_UI_PET_ATTRI_TITLE_VAL[1] = "--";
                                IDefines.MENU_UI_PET_ATTRI_TITLE_VAL[2] = String.valueOf(ORPMe.ME.bytSpeed);
                            } else {
                                ((ORPlayer) or).blnSelectedRide = false;
                                ((ORPlayer) or).blnNeedConcealRidePet = false;
                            }
                            if ((GameUI.getInstance().checkMeMenuUi(10) || GameUI.getInstance().checkMeMenuUi(36) || GameUI.getInstance().checkMeMenuUi(37) || GameUI.getInstance().checkMeMenuUi(38) || GameUI.getInstance().checkMeMenuUi(-70) || GameUI.getInstance().checkMeMenuUi(39) || GameUI.getInstance().checkMeMenuUi(33) || GameUI.getInstance().checkMeMenuUi(21) || GameUI.getInstance().checkMeMenuUi(22)) && Param.getInstance().playerColne != null && Param.getInstance().playerColne.strNickName.equals(ORPMe.ME.strNickName)) {
                                Param.getInstance().playerColne = ORPMe.ME.colnePlayerBaseData();
                                var10002 = (byte) RoleViewStyle.ROLE_DIRECTION;
                                Param.getInstance().playerColne.pushTask((byte) 0, var10002, (byte) 1);
                            }
                            ((ORPlayer) or).pushTask(((ORPlayer) or).bytState, ((ORPlayer) or).bytDirection, (byte) 1);
                        }
                        if (Param.getInstance().intsBuffColor == null) {
                            Param.getInstance().intsBuffColor = DrawBase.getRGB(8, 8, -1721473948);
                        }
                        if (_NSelectNum == 1) {
                            DebugFrame.getInstance().logIn("增加一个BUFF");
                            or.addBuff(_changeHp, _cd, _inlayimgId, _name, _info, _playerId, 1);
                            GameUI.getInstance().setRoleEffect(or, _inlayimgId, (short) _cd);
                        } else if (_NSelectNum == 2) {
                            DebugFrame.getInstance().logIn("增加一个DEBUFF");
                            or.addDeBuff(_changeHp, _cd, _inlayimgId, _name, _info, _playerId, 1);
                        }
                    }
                    break;
                case 3330:
                    DebugFrame.getInstance().logIn("删除一个BUFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFF");
                    _attackerType = dis.readByte();
                    DebugFrame.getInstance().logIn("_type=" + _attackerType);
                    _id = dis.readInt();
                    DebugFrame.getInstance().logIn("player _id=" + _id);
                    or = null;
                    if (_attackerType == 2 && Param.getInstance().htRolePlayer != null) {
                        or = (ORole) Param.getInstance().htRolePlayer.get(new Integer(_id));
                    } else if (_attackerType == 3 && Param.getInstance().htRoleMonster != null) {
                        or = (ORole) Param.getInstance().htRoleMonster.get(new Integer(_id));
                    }
                    if (or != null) {
                        _changeHp = dis.readInt();
                        DebugFrame.getInstance().logIn("_playerId=" + _changeHp);
                        _playerId = dis.readInt();
                        DebugFrame.getInstance().logIn("_buffID=" + _playerId);
                        _NSelectNum = dis.readByte();
                        DebugFrame.getInstance().logIn("_buffType=" + _NSelectNum);
                        _anuId = dis.readShort();
                        DebugFrame.getInstance().logIn("_buff icon=" + _anuId);
                        _isMale = dis.readByte();
                        _inlayanuId = dis.readShort();
                        _icon = dis.readShort();
                        if (_isMale == 1 && _attackerType == 2) {
                            QSprite petSprite = ((ORPlayer) or).addRoleRes(5, _inlayanuId, _icon);
                            ((ORPlayer) or).pushTask(((ORPlayer) or).bytState, ((ORPlayer) or).bytDirection, (byte) 1);
                            if (petSprite == null) {
                                ((ORPlayer) or).blnSelectedRide = false;
                                ((ORPlayer) or).blnNeedConcealRidePet = false;
                                IDefines.MENU_UI_PET_ATTRI_TITLE_VAL[0] = "--";
                                IDefines.MENU_UI_PET_ATTRI_TITLE_VAL[1] = "--";
                                IDefines.MENU_UI_PET_ATTRI_TITLE_VAL[2] = String.valueOf(ORPMe.ME.bytSpeed);
                            }
                            if (GameUI.getInstance().checkMeMenuUi(-6)) {
                                if (Param.getInstance().playerColne != null) {
                                    if (Param.getInstance().oSelectRole != null) {
                                        Param.getInstance().playerColne = ((ORPlayer) Param.getInstance().oSelectRole).colnePlayerBaseData();
                                    } else {
                                        Param.getInstance().playerColne = ORPMe.ME.colnePlayerBaseData();
                                    }
                                    var10002 = (byte) RoleViewStyle.ROLE_DIRECTION;
                                    Param.getInstance().playerColne.pushTask((byte) 0, var10002, (byte) 1);
                                }
                            } else if (Param.getInstance().oSelectRole == null) {
                                Param.getInstance().playerColne = ORPMe.ME.colnePlayerBaseData();
                                var10002 = (byte) RoleViewStyle.ROLE_DIRECTION;
                                Param.getInstance().playerColne.pushTask((byte) 0, var10002, (byte) 1);
                            }
                            ((ORPlayer) or).pushTask(((ORPlayer) or).bytState, ((ORPlayer) or).bytDirection, (byte) 1);
                        }
                        if (_NSelectNum == 1) {
                            DebugFrame.getInstance().logIn("删除一个BUFF:" + _playerId + " " + _anuId);
                            or.delBuff(_playerId, _changeHp);
                            GameUI.getInstance().delRoleEffect(or, _anuId);
                        } else if (_NSelectNum == 2) {
                            DebugFrame.getInstance().logIn("删除一个DEBUFF:" + _playerId);
                            or.delDeBuff(_playerId, _changeHp);
                        }
                    }
                    break;
                case 3331:
                    DebugFrame.getInstance().logIn("更新一个BUFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFF");
                    _attackerType = dis.readByte();
                    _id = dis.readInt();
                    DebugFrame.getInstance().logIn("player _id=" + _id);

                    or = null;
                    if (_attackerType == 2 && Param.getInstance().htRolePlayer != null) {
                        or = (ORole) Param.getInstance().htRolePlayer.get(new Integer(_id));
                    } else if (_attackerType == 3 && Param.getInstance().htRoleMonster != null) {
                        or = (ORole) Param.getInstance().htRoleMonster.get(new Integer(_id));
                    }
                    if (or != null) {
                        _changeHp = dis.readInt();
                        _playerId = dis.readInt();
                        _newplayerId = dis.readInt();
                        i = dis.readByte();
                        _inlayimgId = dis.readShort();
                        dis.readByte();
                        int _cdtime = dis.readShort() * 1000;
                        _icon = dis.readShort();
                        DebugFrame.getInstance().logIn("_buff icon=" + _icon);
                        _name = dis.readUTF();
                        _occu = dis.readByte();
                        petBuffAnu = dis.readShort();
                        _bornx = dis.readShort();
                        if (_occu == 1 && _attackerType == 2) {
                            QSprite petSprite = ((ORPlayer) or).addRoleRes(5, petBuffAnu, _bornx);
                            if (petSprite != null) {
                                ((ORPlayer) or).blnSelectedRide = true;
                                ((ORPlayer) or).blnNeedConcealRidePet = false;
                                IDefines.MENU_UI_PET_ATTRI_TITLE_VAL[0] = "--";
                                IDefines.MENU_UI_PET_ATTRI_TITLE_VAL[1] = "--";
                                IDefines.MENU_UI_PET_ATTRI_TITLE_VAL[2] = String.valueOf(ORPMe.ME.bytSpeed);
                            } else {
                                ((ORPlayer) or).blnSelectedRide = false;
                                ((ORPlayer) or).blnNeedConcealRidePet = false;
                            }
                            if (Param.getInstance().playerColne != null) {
                                Param.getInstance().playerColne = ORPMe.ME.colnePlayerBaseData();
                                Param.getInstance().playerColne.pushTask((byte) 0, Param.getInstance().playerColne.bytDirection, (byte) 1);
                            }
                            ((ORPlayer) or).pushTask(((ORPlayer) or).bytState, ((ORPlayer) or).bytDirection, (byte) 1);
                        }
                        if (_cdtime < 0) {
                            _cdtime = 0;
                        }
                        if (i == 1) {
                            DebugFrame.getInstance().logIn("更新buffer");
                            or.updateBuff(_changeHp, _playerId, _newplayerId, _cdtime, _inlayimgId, _icon, _name);
                        } else if (i == 2) {
                            DebugFrame.getInstance().logIn("更新debuffer");
                            or.updateDebuff(_changeHp, _playerId, _newplayerId, _cdtime, _inlayimgId, _icon, _name);
                        }
                    }
                    break;
                case 3589:
                    _userID = dis.readInt();
                    GameUI.getInstance().DelSkillCD(_userID);
                    break;
                case 3591:
                    _userID = dis.readInt();
                    int[] _uid = new int[_userID];
                    int[] _time = new int[_userID];
                    for (_changeHp = 0; _changeHp < _userID; ++_changeHp) {
                        _uid[_changeHp] = dis.readInt();
                        _time[_changeHp] = dis.readInt();
                    }
                    NetParse.getInstance().updateSkillCD(_uid, _time);
                    break;
                case 3600:
                    NetParse.getInstance().skillEffect(dis);
                    break;
                case 3843:
                    _attackerType = dis.readByte();
                    _temp = null;
                    if (_attackerType > 0) {
                        _temp = new Vector(1, 1);
                        for (_state = 0; _state < _attackerType; ++_state) {
                            toTask = new TaskObject();
                            toTask.intId = dis.readInt();
                            toTask.strName = dis.readUTF();
                            toTask.strInfo = dis.readUTF();
                            _temp.addElement(toTask);
                        }
                    }
                    if (GameUI.getInstance().checkMeMenuUi(63)) {
                        MenuUI.getInstance().vTempVessel = _temp;
                        NetParse.getInstance().clearTwoRect();
                        MenuUI.getInstance().setTaskType();
                    }
                    if (GameUI.getInstance().checkMeMenuUi(64)) {
                        MenuUI.getInstance().vTempVessel = _temp;
                        NetParse.getInstance().clearTwoRect();
                        MenuUI.getInstance().setLifeSkillType();
                    }
                    break;
                case 3846:
                    _userID = dis.readInt();
                    _type = dis.readByte();
                    npc = GameUI.getInstance().getNpc(_userID);
                    DebugFrame.getInstance().logIn("更新NPC任务标记: _npcId = " + _userID + "_task = " + _type);
                    if (npc != null) {
                        npc.setNpcTaskSign(_type);
                        npc.bytIsTask = _type;
                        if (Macro.BLN_ACCERATE_NPC_TASK) {
                            DebugFrame.getInstance().logIn("获取任务图标: 模拟与" + _userID + "的交互");
                            NetSend.getInstance().sendNpcOption(npc.intUserId);
                        }
                    }
                    break;
                case 3847:
                    final byte _taskNum = dis.readByte();
                    Vector _tempp = null;
                    if (_taskNum > 0) {
                        _tempp = new Vector(_taskNum);
                        for (_state = 0; _state < _taskNum; ++_state) {
                            final TaskObject _to2 = new TaskObject();
                            _to2.intId = dis.readInt();
                            _to2.shtLevel = dis.readShort();
                            final String _taskName = dis.readUTF();
                            _to2.strName = _taskName;
                            final byte _ok = dis.readByte();
                            _to2.bnlOverType = _ok == 1;
                            _to2.bytIsProp = dis.readByte();
                            _tempp.addElement(_to2);
                        }
                    }
                    Param.getInstance().vTaskList = _tempp;
                    break;
                case 3848:
                    final int _taskID = dis.readInt();
                    final int _Id = dis.readInt();
                    final byte _isCompleted = dis.readByte();
                    final String _info3 = dis.readUTF();
                    DCanvas.getInstance().addInformation(_info3);
                    Label_14207:
                    {
                        if (GameUI.getInstance().checkMeMenuUi(-127) && Param.getInstance().vCommonList != null) {
                            for (int i5 = 0; i5 < Param.getInstance().vCommonList.size(); ++i5) {
                                final TaskObject _to5 = (TaskObject) Param.getInstance().vCommonList.elementAt(i5);
                                if (_to5.intId == _taskID) {
                                    for (int l3 = 0; l3 < _to5.strCondition.length; ++l3) {
                                        if (_to5.intConditionId[l3] == _Id) {
                                            _to5.strCondition[l3] = _info3;
                                            _to5.bytConditionType[l3] = _isCompleted;

                                            MenuUI.getInstance().setTaskInfo((short) 0);
                                            break Label_14207;
                                        }
                                    }
                                }
                            }
                        }
                    }
                    final byte _isOk = dis.readByte();
                    if (_isOk == 1 && Param.getInstance().vTaskList != null) {
                        for (byte i7 = 0; i7 < Param.getInstance().vTaskList.size(); ++i7) {
                            if (((TaskObject) Param.getInstance().vTaskList.elementAt(i7)).intId == _taskID) {
                                DCanvas.getInstance().addInformation("'" + ((TaskObject) Param.getInstance().vTaskList.elementAt(i7)).strName + "' hoàn thành");
                                ((TaskObject) Param.getInstance().vTaskList.elementAt(i7)).bnlOverType = true;
                                return _PackID;
                            }
                        }
                        break;
                    }
                    break;
                case 3849:
                    _attackerType = dis.readByte();
                    DebugFrame.getInstance().logIn("NPC接收任务小图标:" + _attackerType);
                    for (_type = 0; _type < _attackerType; ++_type) {
                        _id = dis.readInt();
                        _subtype = dis.readByte();
                        ONpc _on = GameUI.getInstance().getNpc(_id);
                        DebugFrame.getInstance().logIn("各自NPC _npcId" + _id + "_type = " + _subtype);
                        if (_on != null) {
                            _on.setNpcTaskSign(_subtype);
                            if (Macro.BLN_ACCERATE_NPC_TASK) {
                                NetSend.getInstance().sendNpcOption(_on.intUserId);
                            }
                        }
                    }
                    return _PackID;
                case 3856:
                    final byte _types = dis.readByte();
                    final int _id2 = dis.readInt();
                    final TaskObject _to2 = new TaskObject();
                    if (Param.getInstance().vTaskList != null) {
                        for (byte i6 = 0; i6 < Param.getInstance().vTaskList.size(); ++i6) {
                            final TaskObject _to3 = (TaskObject) Param.getInstance().vTaskList.elementAt(i6);
                            if (_to3.intId == _id2) {
                                _to2.strName = _to3.strName;
                                _to2.shtLevel = _to3.shtLevel;
                                break;
                            }
                        }
                    }
                    _to2.intId = _id2;
                    if (_to2 == null) {
                        break;
                    }
                    if (_types == 1) {
                        _to2.strInfo = dis.readUTF();
                        _to2.intMoney = dis.readInt();
                        _to2.intEXP = dis.readInt();
                        final byte _ConditionNum = dis.readByte();
                        if (_ConditionNum > 0) {
                            _to2.intConditionId = new int[_ConditionNum];
                            _to2.strCondition = new String[_ConditionNum];
                            _to2.bytConditionType = new byte[_ConditionNum];
                            _to2.bytIsCarry = new byte[_ConditionNum];
                            for (byte j = 0; j < _ConditionNum; ++j) {
                                _to2.intConditionId[j] = dis.readInt();
                                _to2.bytConditionType[j] = dis.readByte();
                                _to2.strCondition[j] = dis.readUTF();
                                _to2.bytIsCarry[j] = dis.readByte();
                            }
                        }
                        _to2.bytType = 0;
                        (Param.getInstance().vCommonList = new Vector(1, 1)).addElement(_to2);
                        break;
                    }
                    TaskObject toTaskw = null;
                    if (Param.getInstance().vCommonList != null) {
                        toTaskw = (TaskObject) Param.getInstance().vCommonList.elementAt(0);
                    }
                    final byte _SelectNum = dis.readByte();
                    if (_SelectNum > 0) {
                        toTaskw.vSelectObject = new Hashtable(_SelectNum);
                        for (byte i7 = 0; i7 < _SelectNum; ++i7) {
                            final PackageObject _po3 = new PackageObject();
                            _po3.intId = dis.readInt();
                            _po3.strName = dis.readUTF();
                            _po3.bytQuality = dis.readByte();
                            _po3.intColor = Macro.INT_PROP_COLOR[_po3.bytQuality];
                            _po3.shtIcon = dis.readShort();
                            _po3.strInfo = dis.readUTF();
                            _po3.shtPOnum = dis.readByte();
                            toTaskw.vSelectObject.put(new Integer(i7), _po3);
                        }
                    }
                    final byte _NSelectNumw = dis.readByte();
                    if (_NSelectNumw > 0) {
                        toTaskw.vNSelectObject = new Hashtable(_NSelectNumw);
                        for (byte i8 = 0; i8 < _NSelectNumw; ++i8) {
                            final PackageObject _po4 = new PackageObject();
                            _po4.strName = dis.readUTF();
                            _po4.bytQuality = dis.readByte();
                            _po4.intColor = Macro.INT_PROP_COLOR[_po4.bytQuality];
                            _po4.shtIcon = dis.readShort();
                            _po4.strInfo = dis.readUTF();
                            _po4.shtPOnum = dis.readByte();
                            toTaskw.vNSelectObject.put(new Integer(i8), _po4);
                        }
                    }
                    final int _oSelectId = dis.readInt();
                    if (_oSelectId > 0) {
                        toTaskw.vOtherObject = new Hashtable(1);
                        final PackageObject _po4 = new PackageObject();
                        _po4.strName = dis.readUTF();
                        _po4.shtIcon = dis.readShort();
                        _po4.strInfo = dis.readUTF();
                        toTaskw.vOtherObject.put(new Integer(1), _po4);
                    }
                    (Param.getInstance().vCommonList = new Vector(1, 1)).addElement(toTaskw);
                    MenuUI.getInstance().addTaskImage((short) 0, true);
                    MenuUI.getInstance().setTaskPrizeInfo1(_to2.strInfo);
                    break;
                case 3857:
                    _attackerType = dis.readByte();
                    _id = dis.readInt();
                    _name = dis.readUTF();
                    if (_attackerType == 1) {
                        DCanvas.getInstance().addInformation("Nhận nhiệm vụ '" + _name + "'");
                        _lv = dis.readShort();
                        isUseLevelFunction = dis.readByte() == 1;
                        _NSelectNum = dis.readByte();
                        toTask = new TaskObject();
                        toTask.intId = _id;
                        toTask.strName = _name;
                        toTask.shtLevel = _lv;
                        toTask.bnlOverType = isUseLevelFunction;
                        toTask.bytIsProp = _NSelectNum;
                        if (Param.getInstance().vTaskList == null) {
                            Param.getInstance().vTaskList = new Vector(1, 1);
                        }
                        Param.getInstance().vTaskList.addElement(toTask);
                        if (GameUI.getInstance().checkMeMenuUi(63)) {
                            NetParse.getInstance().clearTwoRect();
                            MenuUI.getInstance().setTaskType();
                        }
                    } else {
                        if (_attackerType == 3) {
                            DCanvas.getInstance().addInformation("Hủy nhiệm vụ '" + _name + "'");
                        } else {
                            DCanvas.getInstance().addInformation("Hoàn thành nhiệm vụ '" + _name + "'");
                        }
                        if (Param.getInstance().vTaskList != null) {
                            for (_changeHp = 0; _changeHp < Param.getInstance().vTaskList.size(); ++_changeHp) {
                                if (((TaskObject) Param.getInstance().vTaskList.elementAt(_changeHp)).intId == _id) {
                                    Param.getInstance().vTaskList.removeElementAt(_changeHp);
                                    if (Param.getInstance().vTaskList.isEmpty()) {
                                        Param.getInstance().vTaskList = null;
                                    }
                                    if (GameUI.getInstance().checkMeMenuUi(63)) {
                                        NetParse.getInstance().clearTwoRect();
                                        MenuUI.getInstance().setTaskType();
                                    }
                                    return _PackID;
                                }
                            }
                        }
                    }
                    break;
                case 3859:
                    _id = dis.readInt();
                    _total = dis.readInt();
                    Param.getInstance().Recv_Task = _id;
                    Param.getInstance().Recv_Total_Task = _total;
                    break;
                case 6657:
                    NetParse.getInstance().updatePackageEquip(dis);
                    break;
                case 6658:
                    NetParse.getInstance().updatePackageGoods(dis);
                    break;
                case 6660:
                    Param.getInstance().vMenuMemory = null;
                    if (DCanvas.getInstance().UMenu != null) {
                        GameControl.getInstance().delUIbase(MenuUI.getInstance().bytDelState);
                    }
                    break;
                case 7185:
                    _attackerType = dis.readByte();
                    _id = dis.readInt();
                    _state = dis.readByte();
                    if (_attackerType == 2 && Param.getInstance().htRolePlayer != null) {
                        atc = (ORPlayer) Param.getInstance().htRolePlayer.get(new Integer(_id));
                        if (atc != null) {
                            if (_state == 1) {
                                GameUI.getInstance().delRoleEffect_Conceal(atc);
                            } else if (_state == 2) {
                                GameUI.getInstance().setRoleEffect_Conceal(atc);
                            } else if (_state == 3) {
                                atc.intSkillDownLayerEffectID = -1;
                                atc.blnRelive = true;
                                if (atc.intUserId == ORPMe.ME.intUserId) {
                                    GameUI.getInstance().strReliveName = null;
                                }
                            } else if (_state == 4) {
                                if (atc.bytState != 5 && !atc.checkTask((byte) 5)) {
                                    atc.pushTask((byte) 5, atc.bytDirection);
                                    GameUI.getInstance().updateTeamHP(atc, 0, atc.intHPMax);
                                    GameUI.getInstance().updateTeamMP(atc, 0, atc.intMPMax);
                                    if (_id == ORPMe.ME.intUserId) {
                                        GameUI.getInstance().pushFightInfo("Bạn đã tử vong", (byte) 1);
                                    }
                                }
                            } else if (_state >= 5 && _state <= 9) {
                                atc.addSpecialtiesState((byte) (_state - 4));
                                if (atc.intUserId == ORPMe.ME.intUserId) {
                                    NetParse.getInstance().checkMeSpecialtiesState();
                                }
                            } else if (_state >= 10 && _state <= 14) {
                                atc.delSpecialtiesState((byte) (_state - 9));
                                if (atc.intUserId == ORPMe.ME.intUserId) {
                                    NetParse.getInstance().checkMeSpecialtiesState();
                                }
                            }
                        }
                    } else if (_attackerType == 3 && Param.getInstance().htRoleMonster != null) {
                        om = (ORMonster) Param.getInstance().htRoleMonster.get(new Integer(_id));
                        if (om != null) {
                            if (_state == 2) {
                                om.pushTask((byte) 3, (byte) 4);
                            } else if (_state == 4) {
                                DebugFrame.getInstance().logIn("怪物死亡咯：_id" + _id + "Name" + om.strNickName);
                                om.pushTask((byte) 5, om.bytDirection);
                            } else if (_state >= 5 && _state <= 9) {
                                om.addSpecialtiesState((byte) (_state - 4));
                            } else if (_state >= 10 && _state <= 14) {
                                om.delSpecialtiesState((byte) (_state - 9));
                            }
                        }
                    }
                    break;
                case 7186:
                    _attackerType = dis.readByte();
                    _id = dis.readInt();
                    _hp = dis.readInt();
                    _changeHp = dis.readInt();
                    i = dis.readByte();
                    _NSelectNum = dis.readByte();
                    or = null;
                    if (_attackerType == 2 && Param.getInstance().htRolePlayer != null) {
                        GameUI.getInstance().updateTeamHP((ORPlayer) Param.getInstance().htRolePlayer.get(new Integer(_id)), _hp, -1);
                        or = (ORole) Param.getInstance().htRolePlayer.get(new Integer(_id));
                    } else if (_attackerType == 3 && Param.getInstance().htRoleMonster != null) {
                        or = (ORole) Param.getInstance().htRoleMonster.get(new Integer(_id));
                    }
                    if (or != null) {
                        int hp_current = or.intHP + _changeHp;
                        if (hp_current <= 0) {
                            or.intHP = 0;
                        } else {
                            or.intHP = hp_current;
                        }
                        if (or.intHP > or.intHPMax) {
                            or.intHP = or.intHPMax;
                        }
                        if (i == 1) {
                            if (_changeHp > 0) {
                                or.addCureData(_changeHp);
                                if (_id == ORPMe.ME.intUserId) {
                                    GameUI.getInstance().pushFightInfo("Đã khôi phục: " + Math.abs(_changeHp) + "hp", (byte) 3);
                                } else {
                                    GameUI.getInstance().pushFightInfo("Đã khôi phục" + or.strNickName + " " + Math.abs(_changeHp) + "hp", (byte) 4);
                                }
                            } else if (_NSelectNum == 1) {
                                or.addDamageData(-_changeHp, (byte) 2);
                                if (_id == ORPMe.ME.intUserId) {
                                    GameUI.getInstance().pushFightInfo("Bạn chịu " + Math.abs(_changeHp) + " điểm sát thương (bạo kích)", (byte) 2);
                                } else {
                                    GameUI.getInstance().pushFightInfo("Bạn gây ra cho " + or.strNickName + " " + Math.abs(_changeHp) + " điểm sát thương (Bạo kích)", (byte) 1);
                                }
                            } else {
                                or.addDamageData(-_changeHp, (byte) 1);
                                if (_id == ORPMe.ME.intUserId) {
                                    GameUI.getInstance().pushFightInfo("Bạn chịu " + Math.abs(_changeHp) + "điểm sát thương", (byte) 2);
                                } else {
                                    GameUI.getInstance().pushFightInfo("Bạn gây ra cho " + or.strNickName + " " + Math.abs(_changeHp) + " điểm sát thương", (byte) 1);
                                }
                            }
                        }
                    }
                    if (DCanvas.getInstance().UMenu != null && MenuUI.getInstance().getState() == -7) {
                        MenuUI.getInstance().refreshRoleInfo();
                    }
                    break;
                case 7187:
                    _attackerType = dis.readByte();
                    _id = dis.readInt();
                    or = null;
                    if (_attackerType == 2 && Param.getInstance().htRolePlayer != null) {
                        or = (ORole) Param.getInstance().htRolePlayer.get(new Integer(_id));
                        if (or.strNickName.equals(ORPMe.ME.strNickName)) {
                            GameUI.getInstance().pushFightInfo("Bạn đã thoát chiến đấu", (byte) 2);
                        } else {
                            GameUI.getInstance().pushFightInfo("Bạn không đánh được " + or.strNickName, (byte) 1);
                        }
                    } else if (_attackerType == 3 && Param.getInstance().htRoleMonster != null) {
                        or = (ORole) Param.getInstance().htRoleMonster.get(new Integer(_id));
                        GameUI.getInstance().pushFightInfo("Bạn không đánh được " + or.strNickName, (byte) 1);
                    }
                    if (or != null) {
                        or.addDamageData(0, (byte) 3);
                    }
                    break;
                case 7189:
                    _stape = false;
                    _type = dis.readByte();
                    _id = dis.readInt();
                    _changeHp = dis.readInt();
                    i = dis.readByte();
                    or = null;
                    if (_type == 2 && Param.getInstance().htRolePlayer != null) {
                        GameUI.getInstance().updateTeamMP((ORPlayer) Param.getInstance().htRolePlayer.get(new Integer(_id)), _changeHp, -1);
                        or = (ORole) Param.getInstance().htRolePlayer.get(new Integer(_id));
                    } else if (_type == 3 && Param.getInstance().htRoleMonster != null) {
                        or = (ORole) Param.getInstance().htRoleMonster.get(new Integer(_id));
                    }
                    if (or != null) {
                        if (_changeHp > or.intMP) {
                            _userID = _changeHp - or.intMP;
                            if (_userID > 0 && i == 1) {
                                or.addMpData(_userID);
                            }
                        }
                        or.intMP = _changeHp;
                        if (or.intMP > or.intMPMax) {
                            or.intMP = or.intMPMax;
                        }
                    }
                    if (DCanvas.getInstance().UMenu != null && MenuUI.getInstance().getState() == -7) {
                        MenuUI.getInstance().refreshRoleInfo();
                    }
                    break;
                case 7190:
                    _attackerType = dis.readByte();
                    _id = dis.readInt();
                    _state = dis.readByte();
                    _changeHp = dis.readInt();
                    level = dis.readShort();
                    _imgId = dis.readShort();
                    or = null;
                    if (_attackerType == 2 && Param.getInstance().htRolePlayer != null) {
                        or = (ORPlayer) Param.getInstance().htRolePlayer.get(new Integer(_id));
                    } else if (_attackerType == 3 && Param.getInstance().htRoleMonster != null) {
                        or = (ORMonster) Param.getInstance().htRoleMonster.get(new Integer(_id));
                    } else if (_attackerType == 4 && Param.getInstance().htRolePet != null) {
                        or = (PetObject) Param.getInstance().htRolePet.get(new Integer(_id));
                    }
                    if (or != null) {
                        ORole rcv = null;
                        if (_state == 2 && Param.getInstance().htRolePlayer != null) {
                            rcv = (ORPlayer) Param.getInstance().htRolePlayer.get(new Integer(_changeHp));
                            if (_changeHp == ORPMe.ME.intUserId && Param.getInstance().intSelectId == -1) {
                                ORPMe.ME.setSelectRole((ORole) or);
                            }
                        } else if (_state == 3 && Param.getInstance().htRoleMonster != null) {
                            rcv = (ORMonster) Param.getInstance().htRoleMonster.get(new Integer(_changeHp));
                        }
                        if (rcv != null && _attackerType == 2 && (_state == 3 || _state == 2)) {
                            SkillObject endSkillObj = new SkillObject(level, _imgId, (byte) 1);
                            endSkillObj.byteLayer = 1;
                            endSkillObj.bytDisplayPosYOffType = 2;
                            endSkillObj.byteActive = 1;
                            endSkillObj.byteSkillType = 1;
                            endSkillObj.blnSkillMultiAnimation = false;
                            if (_state == 3) {
                                if (Macro.BLN_LEVEL_FUNCTION_SKILL) {
                                    ResPoolLevelFunction.getInstance().bindSkill((ORole) rcv, (ORole) null, endSkillObj);
                                } else {
                                    ((ORMonster) rcv).setSkill(endSkillObj);
                                }
                            } else if (_state == 2) {
                                if (Macro.BLN_LEVEL_FUNCTION_SKILL) {
                                    ResPoolLevelFunction.getInstance().bindSkill((ORole) rcv, (ORole) null, endSkillObj);
                                } else {
                                    ((ORPlayer) rcv).setSkill(endSkillObj);
                                }
                            }
                        }
                        if (_id != ORPMe.ME.intUserId) {
                            if (rcv != null) {
                                _d = GameUI.getInstance().getDirection(((ORole) or).bytTileX, ((ORole) or).bytTileY, ((ORole) or).bytPicSize, ((ORole) rcv).bytTileX, ((ORole) rcv).bytTileY, ((ORole) rcv).bytPicSize);
                                ((ORole) or).pushTask((byte) 2, _d);
                            } else {
                                ((ORole) or).pushTask((byte) 2, ((ORole) or).bytDirection);
                            }
                        }
                    }
                    break;
                case 7200:
                    _attackerType = dis.readByte();
                    GameUI.getInstance().blnFight = _attackerType == 1;
                    if (GameUI.getInstance().blnFight) {
                        GameUI.getInstance().pushRoleStateIcon((short) 5);
                    } else {
                        GameUI.getInstance().delRoleStateIcon((short) 5);
                    }
                    if (!GameUI.getInstance().blnFight && Param.getInstance().strFullTitle != null) {
                        NetParse.getInstance().initCue(Param.getInstance().strFullTitle, Param.getInstance().strFullCue);
                        Param.getInstance().strFullTitle = null;
                        Param.getInstance().strFullCue = null;
                    }
                    break;
                case 7425:
                    _attackerType = dis.readByte();
                    _str = dis.readUTF();
                    Param.getInstance().bytNpcPropType = _attackerType;
                    _state = dis.readByte();
                    _h = NetParse.getInstance().readPackageData(dis, _attackerType, false);
                    if (_h != null) {
                        NetParse.getInstance().clearTwoRect();
                        Param.getInstance().hPackageEquip = _h;
                        GameUI.getInstance().checkEquipStamina();
                    }
                    break;
                case 7426:
                    DebugFrame.getInstance().logIn("接收包裹里的装备数据---");
                    _attackerType = dis.readByte();
                    _str = dis.readUTF();
                    DebugFrame.getInstance().logIn("读取类型 1背包装备,2系统装备,3背包道具,4系统道具:" + _attackerType);
                    _state = dis.readByte();
                    DebugFrame.getInstance().logIn("包裹格子的数量：" + _state);
                    Param.getInstance().packageBoxMaxNum = _state;
                    _h = NetParse.getInstance().readPackageData(dis, _attackerType, true);
                    if (GameUI.getInstance().checkMeMenuUi(10)) {
                        Param.getInstance().packageBoxMaxNum = _state;
                        if (_h != null) {
                            for (e = _h.elements(); e.hasMoreElements(); GameUI.getInstance().addObjectImg(_po.shtIcon, "prop")) {
                                _po = (PackageObject) e.nextElement();
                                if (Param.getInstance().hShopPackage != null) {
                                    POindex = _po.intPOindex;
                                    e1 = Param.getInstance().hShopPackage.elements();
                                    while (e1.hasMoreElements()) {
                                        _po = (PackageObject) e1.nextElement();
                                        if (POindex == _po.bytBagPlace) {
                                            _po.shtPOnum -= _po.shtPOnum;
                                        }
                                    }
                                }
                            }
                        }
                        if (!GameUI.getInstance().checkMeMenuUi(10) && !GameUI.getInstance().checkMeMenuUi(33)) {
                            Param.getInstance().hImgObject = null;
                        } else {
                            NetParse.getInstance().clearTwoRect();
                            Param.getInstance().hPackage = _h;
                            MenuUI.getInstance().setEquip();
                        }
                    }
                    break;
                case 7427:
                case 7429:
                case 7430:
                case 7444:
                    _attackerType = dis.readByte();
                    _str = dis.readUTF();
                    Param.getInstance().bytNpcPropType = _attackerType;
                    _state = dis.readByte();
                    _this = false;
                    if (_PackID == 7427) {
                        _this = GameUI.getInstance().checkMeMenuUi(36);
                        if (MenuUI.getInstance().getState() == -81 && MenuUI.TabState == 1) {
                            _this = true;
                        }
                    } else if (_PackID == 7430) {
                        _this = GameUI.getInstance().checkMeMenuUi(37);
                    } else if (_PackID == 7429) {
                        _this = GameUI.getInstance().checkMeMenuUi(38);
                    } else if (_PackID == 7444) {
                        _this = GameUI.getInstance().checkMeMenuUi(39);
                        if (MenuUI.getInstance().getState() == -81 && MenuUI.TabState == 4) {
                            _this = true;
                        }
                    }
                    if (_this) {
                        NetParse.getInstance().clearTwoRect();
                        _h = NetParse.getInstance().readPackageData(dis, _attackerType, true);
                        Param.getInstance().packageBoxMaxNum = _state;
                        if (MenuUI.getInstance().getState() != -81) {
                            Param.getInstance().personalPackage.reset(_state);
                        }
                        if (_h != null) {
                            for (e = _h.elements(); e.hasMoreElements(); GameUI.getInstance().addObjectImg(_po.shtIcon, "prop")) {
                                _po = (PackageObject) e.nextElement();
                                if (Param.getInstance().hShopPackage != null) {
                                    POindex = _po.intPOindex;
                                    e1 = Param.getInstance().hShopPackage.elements();
                                    while (e1.hasMoreElements()) {
                                        PackageObject _po1 = (PackageObject) e1.nextElement();
                                        if (POindex == _po1.shtPOnum) {
                                            _po.shtPOnum -= _po1.shtPOnum;
                                        }
                                    }
                                }
                            }
                        }
                        if (_PackID == 7427) {
                            _this = GameUI.getInstance().checkMeMenuUi(36);
                            if (MenuUI.getInstance().getState() == -81 && MenuUI.TabState == 1) {
                                _this = true;
                            }
                        } else if (_PackID == 7430) {
                            _this = GameUI.getInstance().checkMeMenuUi(37);
                        } else if (_PackID == 7429) {
                            _this = GameUI.getInstance().checkMeMenuUi(38);
                        } else if (_PackID == 7444) {
                            _this = GameUI.getInstance().checkMeMenuUi(39);
                            if (MenuUI.getInstance().getState() == -81 && MenuUI.TabState == 4) {
                                _this = true;
                            }
                        }
                        if (_this) {
                            Param.getInstance().hPackage = _h;
                            MenuUI.getInstance().setInfoContent(Param.getInstance().hPackage, MenuUI.getInstance().getPropRectMove());
                        } else {
                            Param.getInstance().hImgObject = null;
                        }
                    }
                    break;
                case 7431:
                    _attackerType = dis.readByte();
                    for (_type = 0; _type < _attackerType; ++_type) {
                        _state = dis.readByte();
                        stamina = dis.readShort();
                        _po = (PackageObject) Param.getInstance().hPackageEquip.get(new Integer(_state));
                        if (_po != null) {
                            _po.shtStamina = stamina;
                            if (_po.shtStamina == 0) {
                                _po.intColor = Macro.INT_PROP_COLOR[0];
                            } else {
                                _po.intColor = Macro.INT_PROP_COLOR[_po.bytQuality];
                            }
                        }
                    }
                    GameUI.getInstance().checkEquipStamina();
                    break;
                case 7435:
                    NetParse.getInstance().readMosterBox(dis);
                    break;
                case 7436:
                    _userID = dis.readInt();
                    _type = dis.readByte();
                    GameUI.getInstance().delVObject(_userID, _type, (byte) 1);
                    break;
                case 7437:
                    _userID = dis.readInt();
                    GameUI.getInstance().DelGoodsCD(_userID);
                    break;
                case 7440:
                    DebugFrame.getInstance().logIn("替换人物图片和衣服");
                    _userID = dis.readInt();
                    _type = dis.readByte();

                    _state = dis.readByte();

                    DebugFrame.getInstance().logIn("UserID:" + _userID + " 1衣服2武器:" + _type + " _statue: " + _state);
                    if (_state == 0) {
                        if (Param.getInstance().htRolePlayer != null) {
                            atc = (ORPlayer) Param.getInstance().htRolePlayer.get(new Integer(_userID));
                            if (atc != null) {
                                if (_type == 4) {
                                    level = dis.readShort();
                                    _imgId = dis.readShort();
                                    atc.addRoleRes(8, level, _imgId);
                                    _anuId = dis.readShort();
                                    atc.bytWeaponPart = ORole.transWeaponType(_anuId);
                                    DebugFrame.getInstance().logIn("武器_weaponType:" + _anuId);
                                } else {
                                    i = dis.readByte();
                                    DebugFrame.getInstance().logIn("zhongzu:" + i);
                                }
                                level = dis.readShort();
                                _imgId = dis.readShort();
                                _anuId = dis.readShort();
                                _inlayimgId = dis.readShort();
                                _inlayanuId = dis.readShort();
                                isUseLevelFunction = false;


                                if (_type == 0) {
                                    // atc.shtEquipRealLevel = level;
                                    atc.addRoleRes(1, _imgId, _anuId);
                                } else if (_type == 1) {
                                    atc.shtEquipRealLevel = level;
                                    if (Macro.BLN_LEVEL_FUNCTION_EQUIP) {
                                        ResPoolLevelFunction.getInstance().bindEquip(atc, _imgId, _anuId);
                                        ResPoolLevelFunction.getInstance().LevelFunction_update((byte) 1);
                                    } else {
                                        atc.addRoleRes(2, _imgId, _anuId);
                                    }
                                    atc.addRoleRes(7, _inlayimgId, _inlayanuId);
                                    isUseLevelFunction = true;
                                } else if (_type == 4) {
                                    atc.shtWeaponRealLevel = level;
                                    if (Macro.BLN_LEVEL_FUNCTION_WEAPON) {
                                        ResPoolLevelFunction.getInstance().bindWeapon(atc, _imgId, _anuId);
                                        ResPoolLevelFunction.getInstance().LevelFunction_update((byte) 2);
                                    } else {
                                        atc.addRoleRes(4, _imgId, _anuId);
                                    }
                                    atc.addRoleRes(9, _inlayimgId, _inlayanuId);
                                    isUseLevelFunction = true;
                                }
                                atc.pushTask((byte) 0, atc.bytDirection, (byte) 1);
                            }
                        }
                    } else if (Param.getInstance().htRolePlayer != null) {
                        atc = (ORPlayer) Param.getInstance().htRolePlayer.get(new Integer(_userID));
                        if (atc != null) {
                            isUseLevelFunction = false;
                            if (_type == 0) {
                                dis.readShort();
                                _imgId = dis.readShort();
                                _anuId = dis.readShort();
                                atc.addRoleRes(1, _imgId, _anuId);
                            } else if (_type == 1) {
                                _imgId = dis.readShort();
                                atc.shtEquipRealLevel = _imgId;
                                _anuId = dis.readShort();
                                _inlayimgId = dis.readShort();
                                if (Macro.BLN_LEVEL_FUNCTION_EQUIP) {
                                    ResPoolLevelFunction.getInstance().bindEquip(atc, _anuId, _inlayimgId);
                                    ResPoolLevelFunction.getInstance().LevelFunction_update((byte) 1);
                                } else {
                                    atc.addRoleRes(2, _anuId, _inlayimgId);
                                }
                                atc.addRoleRes(7, (short) -1, (short) -1);
                                isUseLevelFunction = true;
                            } else if (_type == 4) {
                                atc.shtWeaponRealLevel = 0;
                                if (Macro.BLN_LEVEL_FUNCTION_WEAPON) {
                                    ResPoolLevelFunction.getInstance().bindWeapon(atc, (short) -1, (short) -1);
                                    ResPoolLevelFunction.getInstance().LevelFunction_update((byte) 2);
                                } else {
                                    atc.addRoleRes(4, (short) -1, (short) -1);
                                }
                                atc.addRoleRes(8, (short) -1, (short) -1);
                                atc.addRoleRes(9, (short) -1, (short) -1);
                                atc.bytWeaponPart = -1;
                                isUseLevelFunction = true;
                            }
                            atc.pushTask((byte) 0, atc.bytDirection, (byte) 1);
                        }
                    }
                    if (!GameUI.getInstance().checkMeMenuUi(10) && !GameUI.getInstance().checkMeMenuUi(36) && !GameUI.getInstance().checkMeMenuUi(37) && !GameUI.getInstance().checkMeMenuUi(38) && !GameUI.getInstance().checkMeMenuUi(-70) && !GameUI.getInstance().checkMeMenuUi(39) && !GameUI.getInstance().checkMeMenuUi(10) && !GameUI.getInstance().checkMeMenuUi(33) && !GameUI.getInstance().checkMeMenuUi(21) && !GameUI.getInstance().checkMeMenuUi(22)) {
                        if (GameUI.getInstance().checkMeMenuUi(-7)) {
                            if (Param.getInstance().playerColne != null) {
                                if (Param.getInstance().oSelectRole != null) {
                                    Param.getInstance().playerColne = ((ORPlayer) Param.getInstance().oSelectRole).colnePlayerBaseData();
                                } else {
                                    Param.getInstance().playerColne = ORPMe.ME.colnePlayerBaseData();
                                }
                                var10002 = (byte) RoleViewStyle.ROLE_DIRECTION;
                                Param.getInstance().playerColne.pushTask((byte) 0, var10002, (byte) 1);
                            }
                        } else if (Param.getInstance().playerColne != null) {
                            if (Param.getInstance().oSelectRole != null) {
                                Param.getInstance().playerColne = ((ORPlayer) Param.getInstance().oSelectRole).colnePlayerBaseData();
                            } else {
                                Param.getInstance().playerColne = ORPMe.ME.colnePlayerBaseData();
                            }
                            var10002 = (byte) RoleViewStyle.ROLE_DIRECTION;
                            Param.getInstance().playerColne.pushTask((byte) 0, var10002, (byte) 1);
                        }
                    } else if (_userID == ORPMe.ME.intUserId && Param.getInstance().playerColne != null) {
                        if (Param.getInstance().oSelectRole != null) {
                            Param.getInstance().playerColne = ((ORPlayer) Param.getInstance().oSelectRole).colnePlayerBaseData();
                        } else {
                            Param.getInstance().playerColne = ORPMe.ME.colnePlayerBaseData();
                        }
                        var10002 = (byte) RoleViewStyle.ROLE_DIRECTION;
                        Param.getInstance().playerColne.pushTask((byte) 0, var10002, (byte) 1);
                    }
                    break;
                case 0x7f02: {
                    // hinh nhan vat cua nguoi o ban do khac (Kiem tra): doc nhu tin 10755 nhung khong dat len ban do
                    int _keepPet = model.ORPlayer.itSelectPetId;
                    int _keepPsc = Macro.petskillcount;
                    int[] _keepPs = Macro.petskill;
                    ORPlayer _look;
                    NetParse.lookOnly = true;
                    try {
                        _look = NetParse.getInstance().readPlayerData(dis, false);
                    } finally {
                        NetParse.lookOnly = false;
                        model.ORPlayer.itSelectPetId = _keepPet;
                        Macro.petskillcount = _keepPsc;
                        Macro.petskill = _keepPs;
                    }
                    face.HandleUI.onLook(_look);
                    break;
                }
                case 7442:
                    DebugFrame.getInstance().logIn("获取其他人装备数据---");
                    _attackerType = dis.readByte();
                    _str = dis.readUTF();
                    Param.getInstance().bytNpcPropType = _attackerType;
                    _state = dis.readByte();
                    DebugFrame.getInstance().logIn("包裹格子的数量：" + _state);
                    _this = GameUI.getInstance().checkMeMenuUi(-6);
                    if (_this) {
                        _h = NetParse.getInstance().readPackageData(dis, _attackerType, true);
                        if (_h != null) {
                            MenuUI.getInstance().setEquipImage(_h);
                            Param.getInstance().hOtherPackageEquip = _h;
                        }
                    }
                    break;
                case 7445:
                    _attackerType = dis.readByte();
                    _id = dis.readInt() * 1000;
                    _maxcd = dis.readInt() * 1000;
                    _cdtype = dis.readShort();
                    GameUI.getInstance().updateGoodsShortcutKeys(_attackerType, _id, _maxcd, _cdtype);
                    break;
                case 7447:
                    _userID = dis.readInt();
                    _type = dis.readByte();
                    if (Param.getInstance().htBox != null && !Param.getInstance().htBox.isEmpty()) {
                        e = Param.getInstance().htBox.elements();
                        while (e.hasMoreElements()) {
                            Box _b = (Box) e.nextElement();
                            if (_b.bytTileY == _type && 1 == _b.bytBoxType && _userID == _b.intUserId) {
                                _b.setBoxState(false);
                                if (_b.blnShine) {
                                    --Map.getInstance().bytsBoxXY[_b.bytTileY][_b.bytTileX];
                                }
                                if (Param.getInstance().bytSelectType == 4 && Param.getInstance().intSelectId == _userID) {
                                    ORPMe.ME.delSelsectRole();
                                }
                                break;
                            }
                        }
                    }
                    break;
                case 7448:
                    _attackerType = dis.readByte();
                    for (_type = 0; _type < _attackerType; ++_type) {
                        NetParse.getInstance().readMosterBox(dis);
                    }
                    return _PackID;
                case 7681:
                    _attackerType = dis.readByte();
                    _id = Macro.INT_CHAT_COLOR[_attackerType];
                    _name = dis.readUTF();
                    _info = _name;

                    if (_name.indexOf("GM") != -1 || _name.indexOf("gm") != -1) {
                        _info = "#F26 " + _name;
                    }
                    if (_attackerType == 0) {
                        _info = dis.readUTF();
                        if (_info.indexOf("GM") != -1 || _info.indexOf("gm") != -1) {
                            _info = "#F26 " + _info;
                        }
                    }
                    _str = dis.readUTF();
                    StringBuffer sb = new StringBuffer();
                    DebugFrame.getInstance().logIn("_attackerType" + _attackerType);
                    DebugFrame.getInstance().logIn("_str" + _info);
                    switch (_attackerType) {
                        case 0:
                            sb.append("【");
                            sb.append(Macro.STRINT_CHAT_CHANNE[_attackerType]);
                            sb.append("】");
                            if (_name.equals(ORPMe.ME.strNickName)) {
                                sb.append("Bạn nói với ");
                                sb.append(_info);
                                sb.append("：");
                                sb.append(_str);
                            } else {
                                sb.append(_info);
                                sb.append(" nói với bạn：");
                                sb.append(_str);
                            }
                            GameUI.getInstance().showChat();
                            break;
                        case 1:
                            if (!Rms.blnChatWChannel) {
                                return 7681;
                            }
                        case 2:
                        case 3:
                        case 4:
                        case 10:
                            sb.append("【");
                            sb.append(Macro.STRINT_CHAT_CHANNE[_attackerType]);
                            sb.append("】");

                            sb.append(_info);
                            sb.append("：");

                            sb.append(_str);
                            GameUI.getInstance().showChat();
                            break;
                        case 5:
                            sb.append(_str);
                            DCanvas.getInstance().setSystemChat(sb.toString());
                            DCanvas.getInstance().addSystemChatNote(_str);
                            return 7681;
                        case 6:
                        case 7:
                        case 8:
                        case 9:
                        case 11:
                        default:
                            sb.append("【");
                            sb.append(Macro.STRINT_CHAT_CHANNE[_attackerType]);
                            sb.append("】");
                            sb.append(_info);
                            sb.append("：");
                            sb.append(_str);
                            GameUI.getInstance().showChat();

                            DCanvas.getInstance().addSystemChatNote(sb.toString());
                            break;
                        case 12:
                            sb.append(_str);
                            DCanvas.getInstance().setSystemChat(sb.toString());
                            DCanvas.getInstance().addSystemChatNote(_str);
                            return 7681;
                    }
                    GameUI.getInstance().setChat(sb.toString(), _id, _attackerType, _name, 0);
                    break;
                case 10753:
                    NetHandler.sessionId = NetParse.getInstance().intPSessionId;
                    if (DCanvas.getInstance().ULoading == null) {
                        GameControl.getInstance().delUIbase(1);
                        GameControl.getInstance().CreateState((byte) 6);
                    }
                    GameControl.getInstance().CreateState((byte) 2);
                    GameControl.getInstance().inGame();
                    NetManager.getInstance().blnOnceErr = false;
                    NetManager.getInstance().blnSendHeart = true;
                    DCanvas.getInstance().setNetLoad(true);
                    DebugFrame.getInstance().logIn("8026开始获取RMS数据：" + System.currentTimeMillis());
                    Rms.getMall();
                    DebugFrame.getInstance().logIn("8026开始请求商城数据：" + System.currentTimeMillis());
                    NetSend.getInstance().sendShop_List(Param.MALL_VERSION);
                    break;
                case 10754:
                    Macro.shtGameDataReceived = (short) (Macro.shtGameDataReceived | 1);
                    if (Macro.bytGameType == 1) {
                        ResPoolFactory.getInstance().ClearPool(3);
                        ResPoolFactory.getInstance().ClearPool(4);
                        ResPoolFactory.getInstance().ClearPool(7);
                        ResPoolFactory.getInstance().ClearPool(5);
                        ResPoolFactory.getInstance().ClearPool(6);
                        ResPoolLevelFunction.getInstance().cleanAllLevelFunctionData();

                    }
                    Param.getInstance().vOptionPlace = null;
                    if (Macro.bytGameType == 1) {
                        GameUI.getInstance().setLoading();
                    }

                    LoadingUI.getInstance().setSpeed(80);
                    NetParse.getInstance().readMapData(dis);
                    NetParse.getInstance().sendSecondData();
                    GameUI.getInstance().setButton(0, 100, 3);
                    if (!Rms.blnShowRole) {
                        GameUI.getInstance().pushRoleStateIcon((short) 3);
                    }
                    break;
                case 10755:

                    ORPlayer player = NetParse.getInstance().readPlayerData(dis, false);
                    if (Macro.BLN_LEVEL_FUNCTION_EQUIP) {
                        ResPoolLevelFunction.getInstance().LevelFunction_update((byte) 1);
                    }
                    if (Macro.BLN_LEVEL_FUNCTION_WEAPON) {
                        ResPoolLevelFunction.getInstance().LevelFunction_update((byte) 2);
                    }
                    break;
                case 10758:
                    _attackerType = dis.readByte();
                    _id = dis.readInt();
                    _hp = dis.readInt();
                    _changeHp = dis.readInt();
                    _playerId = dis.readInt();
                    _newplayerId = dis.readInt();
                    if (_attackerType == 2) {
                        if (Param.getInstance().htRolePlayer != null) {
                            GameUI.getInstance().updateTeamHP((ORPlayer) Param.getInstance().htRolePlayer.get(new Integer(_id)), _hp, _changeHp);
                            GameUI.getInstance().updateTeamMP((ORPlayer) Param.getInstance().htRolePlayer.get(new Integer(_id)), _playerId, _newplayerId);
                            GameUI.getInstance().delVObject((ORPlayer) Param.getInstance().htRolePlayer.get(new Integer(_id)));
                        }
                    } else if (_attackerType == 3) {
                        if (Param.getInstance().htRoleMonster != null) {
                            GameUI.getInstance().delObject((ORMonster) Param.getInstance().htRoleMonster.get(new Integer(_id)));
                        }
                    } else if (_attackerType == 1 && Param.getInstance().htRoleNPC != null) {
                        ONpc on = (ONpc) Param.getInstance().htRoleNPC.get(new Integer(_id));
                        if (on != null) {
                            GameUI.getInstance().delObject(on);
                        }
                    }
                    break;
                case 10763:
                    Macro.shtGameDataReceived = (short) (Macro.shtGameDataReceived | 2);
                    NetParse.getInstance().readOtherData(dis);
                    ORPMe.ME.setStandPlayer();
                    break;
                case 10764:
                    _attackerType = dis.readByte();
                    Param.getInstance().animalNum = _attackerType;
                    loginArray = new String[_attackerType];
                    if (Param.getInstance().htAnimal == null) {
                        Param.getInstance().htAnimal = new Hashtable();
                    }
                    for (_state = 0; _state < _attackerType; ++_state) {
                        _changeHp = dis.readInt();
                        i = dis.readByte();
                        _NSelectNum = dis.readByte();
                        _anuId = dis.readShort();
                        _inlayimgId = dis.readShort();
                        boolean isExist = false;
                        if (Param.getInstance().htAnimal != null) {
                            e1 = Param.getInstance().htAnimal.elements();
                            AnimalObject po;
                            while (e1.hasMoreElements()) {
                                po = (AnimalObject) e1.nextElement();
                                if (po.intUserId == _changeHp) {
                                    po.bytTileX = i;
                                    po.bytTileY = _NSelectNum;
                                    isExist = true;
                                }
                            }
                            if (!isExist) {
                                po = new AnimalObject();
                                po.newAnimal(i, _NSelectNum);
                                po.setAnimalPic(_changeHp, _inlayimgId, _anuId);
                                GameUI.getInstance().addVObject(po);
                            }
                        }
                    }
                    return _PackID;
                case 10766:
                    _attackerType = dis.readByte();
                    for (_type = 0; _type < _attackerType; ++_type) {
                        NetParse.getInstance().readWorldBox(dis);
                    }
                    return _PackID;
                case 10773:
                    _stape = true;
                    _lv = dis.readShort();
                    _state = dis.readByte();
                    Param.getInstance().DecorativeNum = _state;
                    if (Param.getInstance().htDecorative == null) {
                        Param.getInstance().htDecorative = new Hashtable();
                    }
                    for (_changeHp = 0; _changeHp < _state; ++_changeHp) {
                        level = dis.readShort();
                        _imgId = dis.readShort();
                        i = dis.readByte();
                        _isMale = dis.readByte();
                        _d = dis.readByte();
                        i = dis.readByte();
                        ODecorative mp = new ODecorative();
                        mp.newDecorative(i, _isMale, _d);
                        mp.setDecorativePic(_changeHp, level, _imgId, i);
                        GameUI.getInstance().addObject(mp);
                    }
                    return _PackID;
                case 10774:
                    _userID = dis.readInt();
                    ORPlayer playerObj = null;
                    if (Param.getInstance().htRolePlayer != null) {
                        playerObj = (ORPlayer) Param.getInstance().htRolePlayer.get(new Integer(_userID));
                    }
                    _state = dis.readByte();
                    _to = null;
                    _h = new Hashtable();
                    for (i = 0; i < _state; ++i) {
                        _po = new PackageObject();
                        i = dis.readByte();
                        _po.petShow = i;
                        petKey = dis.readInt();
                        _po.petKey = petKey;
                        ORPlayer.itSelectPetId = petKey;
                        _inlayanuId = dis.readShort();
                        _po.shortIcon = _inlayanuId;
                        _icon = dis.readShort();
                        _po.shtPngId = _icon;
                        _y = dis.readShort();
                        _po.shtAnuId = _y;
                        petBuffPng = dis.readShort();
                        _po.shtType = petBuffPng;
                        petBuffAnu = dis.readShort();
                        _h.put(new Integer(_po.intPOindex), _po);
                    }
                    if (playerObj != null) {
                        playerObj.hPackagePet = _h;
                    }
                    break;
                case 10775:
                    _attackerType = dis.readByte();
                    if (_attackerType == 0) {
                        _str = dis.readUTF();
                        DCanvas.getInstance().addInformation(_str);
                    } else if (_attackerType == 1) {
                        _str = dis.readUTF();
                        _state = dis.readByte();
                        _index = dis.readShort();
                        level = dis.readShort();
                        _imgId = dis.readShort();
                        _anuId = dis.readShort();
                        Map.getInstance().shtSmallMapMaxWidth = _imgId;
                        Map.getInstance().shtSmallMapMaxHeight = _anuId;
                        Map.getInstance().imgAreaMapPngId = _index;
                        Map.getInstance().imgAreaMapAnuId = level;
                        Map.getInstance().bytCurAreaMapClanType = _state;
                        _isMale = dis.readByte();
                        Map.getInstance().shtsAreaMapPlaceXY = new short[_isMale][2];
                        Map.getInstance().shtsAreaMapPlaceBornXY = new short[_isMale][2];
                        Map.getInstance().shtsAreaMapflag = new short[_isMale];
                        Map.getInstance().strsAreaMapPlaceName = new String[_isMale];
                        Map.getInstance().strAreaMapName = _str;
                        for (_d = 0; _d < _isMale; ++_d) {
                            _icon = dis.readShort();
                            _y = dis.readShort();
                            petBuffPng = dis.readShort();
                            _name = dis.readUTF();
                            _bornx = dis.readShort();
                            short _borny = dis.readShort();
                            Map.getInstance().shtsAreaMapPlaceXY[_d][0] = _icon;
                            Map.getInstance().shtsAreaMapPlaceXY[_d][1] = _y;
                            Map.getInstance().shtsAreaMapflag[_d] = petBuffPng;
                            Map.getInstance().strsAreaMapPlaceName[_d] = _name;
                            Map.getInstance().shtsAreaMapPlaceBornXY[_d][0] = _bornx;
                            Map.getInstance().shtsAreaMapPlaceBornXY[_d][1] = _borny;
                        }
                        Map.getInstance().blnAreaMapExist = true;
                    }
                    if (GameUI.getInstance().bytMapState == 1 && DialogUI.getInstance() != null && DialogUI.getInstance().bytDialogState == 4) {
                        GameControl.getInstance().delUIbase(7);
                        if (_attackerType == 1) {
                            GameUI.getInstance().initMapinfo();
                        }
                    }
                    if (_attackerType != 1) {
                        GameUI.getInstance().cleanSmallMap();
                    }
                    break;
                case 10776:
                    _map_id = dis.readShort();
                    _str = dis.readUTF();
                    if (_map_id == GameUI.getInstance().shtMoveMapID) {
                        Macro.strAreaMapInfo = _str;
                    }
                    if (GameUI.getInstance().bytMapState == 1 && FullInfo.getInstance() != null && FullInfo.getInstance().bytState == -90) {
                        FullInfo.getInstance().setFullRectMenu(Macro.strAreaMapInfo);
                    }
                    break;
                case 10777:
                    _map_id = dis.readShort();
                    Param.getInstance().htAreaMapNpcList = new Vector(1);
                    Param.getInstance().htAreaMapNpcIDList = new Vector(1);
                    if (_map_id == GameUI.getInstance().shtMoveMapID) {
                        _lv = dis.readShort();
                        if (_lv > 0) {
                            for (_state = 0; _state < _lv; ++_state) {
                                _changeHp = dis.readInt();
                                _info = dis.readUTF();
                                _str = dis.readUTF();
                                i = dis.readByte();
                                _inlayimgId = dis.readShort();
                                _inlayanuId = dis.readShort();
                                _info = _str + "【" + _info + "】" + "(" + _inlayimgId + "," + _inlayanuId + ")";
                                Param.getInstance().htAreaMapNpcList.addElement(_info);
                                Param.getInstance().htAreaMapNpcIDList.addElement(new Integer(_changeHp));
                            }
                        }
                    }
                    if (GameUI.getInstance().bytMapState == 1 && DCanvas.getInstance().UMenu != null && MenuUI.getInstance().getState() == -91) {
                        MenuUI.getInstance().initOptionList(Param.getInstance().htAreaMapNpcList, 0, 38);
                        if (Param.getInstance().htAreaMapNpcList.size() > 0) {
                            MenuUI.getInstance().setButton(1, 26, 2);
                        }
                    }
                    break;
                case 10784:
                    _attackerType = dis.readByte();
                    _str = dis.readUTF();
                    _index = dis.readShort();
                    _anuId = dis.readShort();
                    level = dis.readShort();
                    _imgId = dis.readShort();
                    Map.getInstance().shtWorldMapMaxWidth = level;
                    Map.getInstance().shtWorldMapMaxHeight = _imgId;
                    Map.getInstance().imgWorldMapPngId = _index;
                    Map.getInstance().imgWorldMapAnuId = _anuId;
                    i = dis.readByte();
                    Map.getInstance().shtsWorldMapPlaceXY = new short[i][2];
                    Map.getInstance().shtsWorldMapflag = new short[i];
                    Map.getInstance().strsWorldMapPlaceName = new String[i];
                    Map.getInstance().strWorldMapName = _str;
                    for (_isMale = 0; _isMale < i; ++_isMale) {
                        _d = (byte) (_isMale + 1);
                        dis.readByte();
                        _info = dis.readUTF();
                        _y = dis.readShort();
                        petBuffPng = dis.readShort();
                        Map.getInstance().shtsWorldMapPlaceXY[_isMale][0] = _y;
                        Map.getInstance().shtsWorldMapPlaceXY[_isMale][1] = petBuffPng;
                        Map.getInstance().shtsWorldMapflag[_isMale] = _d;
                        Map.getInstance().strsWorldMapPlaceName[_isMale] = _info;
                    }
                    Map.getInstance().blnWorldMapExist = true;
                    if (GameUI.getInstance().bytMapState == 2 && DialogUI.getInstance() != null && DialogUI.getInstance().bytDialogState == 4) {
                        GameControl.getInstance().delUIbase(7);
                        GameUI.getInstance().initMapinfo();
                    }
                    break;
                case 11299:
                    _attackerType = dis.readByte();
                    _temp = null;
                    if (_attackerType <= 0) {
                        DCanvas.getInstance().addInformation("Bạn không có mối quan hệ sư phụ - đệ tử");
                    } else {
                        _userID = dis.readInt();
                        ORPMe.ME.uesID = _userID;
                        ORPMe.ME.bytApprentice = dis.readByte();
                        _temp = new Vector(1, 1);
                        for (i = 0; i < _attackerType; ++i) {
                            _to = new TeamObject();
                            _to.intId = dis.readInt();
                            _to.strName = dis.readUTF();
                            _to.blnIsOnLine = dis.readByte() == 1;
                            if (_to.blnIsOnLine) {
                                _NSelectNum = dis.readByte();
                                _to.setOcc(_NSelectNum);
                                _to.shtLevel = dis.readShort();
                                _to.blnIsMale = dis.readByte() == 1;
                            }
                            _to.bytRelation = dis.readByte();
                            _temp.addElement(_to);
                        }
                        NetParse.getInstance().MasterPlayerList(_temp);
                    }
                    if (Param.bytChatSubMasterNumCount[MenuUI.getInstance().intRelation] == 0) {
                        DCanvas.getInstance().addInformation("Bạn chưa có sư phụ");
                    }
                    if (GameUI.getInstance().checkMeMenuUi(-48)) {
                        MenuUI.getInstance().getPeople(_temp, false);
                    }
                    break;
                case 11522:
                    if (Macro.BLN_ACCERATE_NPC_TASK) {
                        _userID = dis.available();
                        _place = new byte[_userID];
                        dis.read(_place);
                        DataInputStream disTmp = new DataInputStream(new ByteArrayInputStream(_place));
                        dis = new DataInputStream(new ByteArrayInputStream(_place));
                        _changeHp = disTmp.readInt();
                        _playerId = disTmp.readInt();
                        _NSelectNum = disTmp.readByte();
                        i = disTmp.readByte();
                        if (i != 1 && i != 12) {
                            NetParse.getInstance().npcMenu(dis);
                        } else {
                            FakeServer.getInstance().npcMenu(dis);
                        }
                    } else {
                        NetParse.getInstance().npcMenu(dis);
                    }
                    break;
                case 11523:
                    _userID = dis.readInt();
                    _type = dis.readByte();
                    npc = GameUI.getInstance().getNpc(_userID);
                    if (npc != null) {
                        if (Param.getInstance().oSelectNpc != null && _userID == Param.getInstance().oSelectNpc.intUserId) {
                            GameUI.getInstance().setButton(0, 100, 2);
                        }
                        npc.blnIsTalk = _type == 1;
                    }
                    break;
                case 11538:
                case 11541:
                    _userID = dis.readInt();
                    _type = dis.readByte();
                    boolean _shine = dis.readByte() == 1;
                    if (Param.getInstance().htTask != null && !Param.getInstance().htTask.isEmpty()) {
                        e = Param.getInstance().htTask.elements();
                        while (e.hasMoreElements()) {
                            Task _t = (Task) e.nextElement();
                            if (_t.bytTileY == _type && _t.intUserId == _userID) {
                                _t.setTaskState(_shine);
                                if (!_shine && Param.getInstance().bytSelectType == 5 && Param.getInstance().intSelectId == _userID) {
                                    if (DCanvas.getInstance().UMenu != null && MenuUI.getInstance().getState() == 1) {
                                        GameControl.getInstance().delUIbase(MenuUI.getInstance().bytDelState);
                                    }
                                    ORPMe.ME.delSelsectRole();
                                }
                                break;
                            }
                        }
                    }
                    break;
                case 11539:
                    NetParse.getInstance().readWorldBox(dis);
                    break;
                case 11540:
                    _userID = dis.readInt();
                    _type = dis.readByte();
                    GameUI.getInstance().delVObject(_userID, _type, (byte) 2);
                    break;
                case 11542:
                    _userID = dis.readInt();
                    _type = dis.readByte();
                    GameUI.getInstance().delTaskObject(_userID, _type);
                    break;
                case 11543:
                    if (Param.getInstance().htTask == null) {
                        Param.getInstance().htTask = new Hashtable();
                        Map.getInstance().bytsTaskXY = new byte[Map.getInstance().bytRow][Map.getInstance().bytColumn];
                    }
                    Task _t = new Task();
                    _t.intUserId = dis.readInt();
                    _t.strNickName = dis.readUTF();
                    _t.bytTaskType = 1;
                    _type = dis.readByte();
                    _state = dis.readByte();
                    _t.newTask(_type, _state);
                    _inlayimgId = dis.readShort();
                    _t.setTaskPic(_inlayimgId);
                    i = dis.readByte();
                    GameUI.getInstance().addObject(_t);
                    _t.setTaskState(i == 1);
                    break;
                case 11544:
                    _userID = dis.readInt();
                    _type = dis.readByte();
                    _step = new byte[_type];
                    dis.readFully(_step);
                    _On = GameUI.getInstance().getNpc(_userID);
                    if (_On != null) {
                        if (!_On.blnIsActivation) {
                            _On.NpcActivation();
                            ++Map.getInstance().bytNpcConvoyNum;
                            GameUI.getInstance().delTempVObject(_On);
                        }
                        for (_playerId = 0; _playerId < _type; ++_playerId) {
                            if (_step[_playerId] != 0) {
                                _On.pushTask((byte) 1, _step[_playerId]);
                            }
                        }
                    }
                    break;
                case 11545:
                    _userID = dis.readInt();
                    _type = dis.readByte();
                    _state = dis.readByte();
                    _step = new byte[_state];
                    dis.readFully(_step);
                    if (Param.getInstance().htRoleMonster != null) {
                        om = (ORMonster) Param.getInstance().htRoleMonster.get(new Integer(_userID));
                        if (om != null) {
                            om.setSpeed(_type);
                            for (_newplayerId = 0; _newplayerId < _state; ++_newplayerId) {
                                if (_step[_newplayerId] != 0) {
                                    om.pushTask((byte) 1, _step[_newplayerId]);
                                }
                            }
                        }
                    }
                    break;
                case 11553:
                    _userID = dis.readInt();
                    _type = dis.readByte();
                    _state = dis.readByte();
                    _On = GameUI.getInstance().getNpc(_userID);
                    if (_On != null) {
                        _On.setTileXY(_type, _state);
                    }
                    break;
                case 11554:
                    _map_id = dis.readShort();
                    if (_map_id == Map.getInstance().shtMapId) {
                        _lv = GameControl.getInstance().initCreateNpc((short) 1);
                        npc = NetParse.getInstance().readNpcData(dis, _lv);
                        if (npc != null && Macro.BLN_ACCERATE_NPC_TASK && npc != null) {
                            NetSend.getInstance().sendNpcOption(npc.intUserId);
                        }
                    }
                    break;
                case 11555:
                    _map_id = dis.readShort();
                    if (_map_id == Map.getInstance().shtMapId) {
                        if (Param.getInstance().htRoleMonster == null) {
                            Param.getInstance().htRoleMonster = new Hashtable(1);
                        }
                        NetParse.getInstance().readMonsterData(dis, false);
                    }
                    break;
                case 11556:
                    _userID = dis.readInt();
                    _type = dis.readByte();
                    _state = dis.readByte();
                    if (Param.getInstance().htRoleMonster != null) {
                        om = (ORMonster) Param.getInstance().htRoleMonster.get(new Integer(_userID));
                        if (om != null) {
                            om.bytChaseX = _type;
                            om.bytChaseY = _state;
                            om.pushTask((byte) 3, (byte) 1);
                        }
                    }
                    break;
                case 11569:
                    _userID = dis.readInt();
                    _lv = dis.readShort();
                    _state = dis.readByte();
                    _step = new byte[_state];
                    dis.readFully(_step);
                    if (Param.getInstance().htAnimal != null && !Param.getInstance().htAnimal.isEmpty()) {
                        synchronized (Param.getInstance().htAnimal) {
                            e = Param.getInstance().htAnimal.elements();
                            while (e.hasMoreElements()) {
                                AnimalObject pobt = (AnimalObject) e.nextElement();
                                if (pobt.intUserId == _userID) {
                                    for (_index = 0; _index < _step.length; ++_index) {
                                        if (_step[_index] != 0) {
                                            pobt.pushTask((byte) 1, _step[_index]);
                                        }
                                    }
                                    return _PackID;
                                }
                            }
                        }
                    }
                    break;
                case 15361:
                    _attackerType = dis.readByte();
                    DebugFrame.getInstance().logIn("0移除 1添加：" + _attackerType);
                    if (_attackerType == 0) {
                        Param.getInstance().intGMQuizTimer = 0;
                        GameUI.getInstance().delRoleStateIcon((short) 4);
                    } else {
                        Param.getInstance().intGMQuizTimer = (int) System.currentTimeMillis();
                        GameUI.getInstance().pushRoleStateIcon((short) 4);
                    }
                    break;
                case 15362:
                    strPath = dis.readUTF();
                    _str = strPath;
                    if (strPath.indexOf("GM") != -1 || strPath.indexOf("gm") != -1) {
                        _str = "#F26 " + strPath;
                    }
                    Param.getInstance().intGMSessionID = dis.readInt();
                    Param.getInstance().intGMQuestionID = dis.readInt();
                    _name = dis.readUTF();
                    GameUI.getInstance().showChat();
                    GameUI.getInstance().setChat(_str + ":" + _name, Macro.INT_CHAT_COLOR[11], (byte) 11, strPath, 0);
                    break;
                case 15363:
                    Param.getInstance().intGMSessionID = dis.readInt();
                    if (DCanvas.getInstance().UMenu != null) {
                        GameControl.getInstance().delUIbase(3);
                        GameControl.getInstance().delUIbase(9);
                    }
                    GameControl.getInstance().CreateState((byte) 9);
                    MenuUI.getInstance().setGmAppraise();
                    break;
                case 23809:
                    _attackerType = dis.readByte();
                    _str = dis.readUTF();
                    _state = dis.readByte();
                    if (_attackerType == 0) {
                        if (_state == 1) {
                            GameControl.getInstance().createFullInfoMenu("Thông Báo", _str, (byte) 102, (byte) -1, new byte[]{1, 100, 2});
                        } else {
                            DCanvas.getInstance().addInformation(_str);
                        }
                    } else if (_attackerType == 1) {
                        if (_state == 1) {
                            GameControl.getInstance().createFullInfoMenu("Nhắc nhở", _str, (byte) 102, (byte) -1, new byte[]{1, 100, 2});
                        } else {
                            GameControl.getInstance().CreateState((byte) 7);
                            DialogUI.getInstance().setDialog((byte) 102, _str, (byte) 2);
                        }
                    } else if (_attackerType == 2) {
                        _subtype = dis.readByte();
                        if (_state == 1) {
                            GameControl.getInstance().createFullInfoMenu("Nhắc nhở", _str, (byte) 102, _subtype, new byte[]{1, 0, 2});
                        } else {
                            GameControl.getInstance().CreateState((byte) 7);
                            DialogUI.getInstance().setDialog((byte) 102, _subtype, _str, (byte) 2);
                        }
                    } else if (_attackerType == 3) {
                        _subtype = dis.readByte();
                        Param.Fee_Serial_Id = dis.readInt();
                        level = dis.readShort();
                        if (level > 0) {
                            Param.lngCountDownStartTime = System.currentTimeMillis();
                            Param.lngCountDownMaxTime = (long) (level * 1000);
                            Param.lngCountDownLeftTime = Param.lngCountDownMaxTime;
                            Param.strCountDownTxt = _str;
                        }
                        if (_state == 1) {
                            GameControl.getInstance().createFullInfoMenu("Nhắc nhở", _str, (byte) 102, _subtype, new byte[]{1, 0, 2});
                        } else {
                            GameControl.getInstance().CreateState((byte) 7);
                            DialogUI.getInstance().setDialog((byte) 102, _subtype, _str, (byte) 2);
                        }
                    } else if (_attackerType == 4) {
                        _subtype = dis.readByte();
                        Param.Msg_Hok_Command_Id = dis.readShort();
                        if (_state == 1) {
                            GameControl.getInstance().createFullInfoMenu("Nhắc nhở", _str, (byte) 102, _subtype, new byte[]{1, 0, 2});
                        } else {
                            GameControl.getInstance().CreateState((byte) 7);
                            DialogUI.getInstance().setDialog((byte) 102, _subtype, _str, (byte) 2);
                        }
                    }
                    if (DCanvas.getInstance().UMenu != null && !Param.getInstance().blnNpcOptionWork) {
                        Param.getInstance().blnNpcOptionWork = true;
                    }
                    break;
                case 23812:
                    _attackerType = dis.readByte();
                    switch (_attackerType) {
                        case 1:
                            _str = dis.readUTF();
                            _id = dis.readInt();
                            if (!Rms.blnBusiness) {
                                NetSend.getInstance().sendDeal((byte) 6, _id);
                                return 23812;
                            }
                            Param.getInstance().strDealName = _str;
                            Param.getInstance().intDealID = _id;
                            if (Param.getInstance().htRolePlayer.containsKey(new Integer(Param.getInstance().intDealID))) {
                                ORPMe.ME.setSelectRole((ORole) Param.getInstance().htRolePlayer.get(new Integer(Param.getInstance().intDealID)));
                            }
                            Param.getInstance().bytDealGoods = 0;
                            NetSend.getInstance().sendDealBegPack(Param.getInstance().intDealID, Param.getInstance().bytDealGoods);
                            break;
                        case 2:
                            _changeHp = dis.readInt();
                            Param.getInstance().intDealGold = _changeHp;
                        case 3:
                        case 10:
                        default:
                            break;
                        case 4:
                            i = dis.readByte();
                            _po = new PackageObject();
                            _po.byteEquipType = -1;
                            if (i == 0) {
                                _po.strName = dis.readUTF();
                                _po.shtIcon = dis.readShort();
                                _po.shtPOnum = dis.readShort();
                                _po.bytQuality = dis.readByte();
                                _po.intColor = Macro.INT_PROP_COLOR[_po.bytQuality];
                                _po.strInfo = dis.readUTF();
                            } else {
                                _po.shtIcon = dis.readShort();
                                _po.strName = dis.readUTF();
                                _po.shtPOnum = dis.readShort();
                                i = dis.readByte();
                                NetParse.getInstance().readPropAttribute(dis, _po, i);
                            }
                            if (DCanvas.getInstance().UDialog != null && DialogUI.getInstance().bytDialogState == 9) {
                                if (Param.getInstance().vDealDuiProp == null) {
                                    Param.getInstance().vDealDuiProp = new Hashtable();
                                }
                                if (Param.getInstance().vDealDuiProp.size() < 6) {
                                    DialogUI.getInstance().addDealProp(Param.getInstance().vDealDuiProp, _po, _po.shtPOnum);
                                }
                            }
                            break;
                        case 5:
                            DCanvas.getInstance().addInformation(Param.getInstance().strDealName + " xác nhận giao dịch", 16777215);
                            break;
                        case 6:
                            DCanvas.getInstance().addInformation("Giao dịch hủy bỏ");
                            if (DCanvas.getInstance().UDialog != null && DialogUI.getInstance().bytDialogState == 9) {
                                GameControl.getInstance().delUIbase(7);
                                if (DCanvas.getInstance().UMenu != null) {
                                    GameControl.getInstance().delUIbase(MenuUI.getInstance().bytDelState);
                                }
                                NetParse.getInstance().clearDeal();
                            }
                            break;
                        case 7:
                            DCanvas.getInstance().addInformation("Giao dịch hoàn thành");
                            if (DCanvas.getInstance().UDialog != null && DialogUI.getInstance().bytDialogState == 9) {
                                GameControl.getInstance().delUIbase(7);
                                NetParse.getInstance().clearDeal();
                            }
                            break;
                        case 8:
                            DCanvas.getInstance().addInformation("Đối phương đang bận");
                            if (DCanvas.getInstance().UDialog != null && DialogUI.getInstance().bytDialogState == 9) {
                                GameControl.getInstance().delUIbase(7);
                                NetParse.getInstance().clearDeal();
                            }
                            break;
                        case 9:
                            DialogUI.getInstance().dealIsPeerLock = true;
                            break;
                        case 11:
                            _anuId = dis.readShort();
                            if (Param.getInstance().vDealDuiProp != null && Param.getInstance().vDealDuiProp.containsKey(new Integer(_anuId))) {
                                Param.getInstance().vDealDuiProp.remove(new Integer(_anuId));
                            }
                    }
                    NetParse.getInstance().clearTwoRect();
                    break;
                case 23813:
                    _attackerType = dis.readByte();
                    DebugFrame.getInstance().logIn("_readType :" + _attackerType);
                    _type = dis.readByte();
                    DebugFrame.getInstance().logIn("包裹格子的数量：" + _type);
                    _h = NetParse.getInstance().readPackageData(dis, (byte) (_attackerType == 0 ? 6 : 7), true);
                    Param.getInstance().bytDealGoods = _attackerType;
                    Param.getInstance().packageBoxMaxNum = _type;
                    if (_h != null) {
                        e = _h.elements();
                        while (e.hasMoreElements()) {
                            GameUI.getInstance().addObjectImg(((PackageObject) e.nextElement()).shtIcon, "prop");
                        }
                    }
                    Param.getInstance().hPackage = _h;
                    if (DialogUI.du == null) {
                        GameUI.getInstance().setDialog((byte) 9);
                    }
                    break;
                case 23817:
                    _attackerType = dis.readByte();
                    _temp = null;
                    if (_attackerType > 0) {
                        _temp = new Vector(1, 1);
                        for (_state = 0; _state < _attackerType; ++_state) {
                            _subtype = dis.readByte();
                            _playerId = dis.readInt();
                            _str = dis.readUTF();
                            jarURL = dis.readUTF();
                            strFileName = dis.readUTF();
                            _name = dis.readUTF();
                            i = dis.readByte();
                            buffFace = dis.readByte();
                            MailObject _mailo = new MailObject();
                            _mailo.bytType = _subtype;
                            _mailo.intId = _playerId;
                            _mailo.strName = jarURL;
                            _mailo.strTitle = _str;
                            _mailo.strContent = strFileName;
                            _mailo.strTime = _name;
                            _mailo.blnIsRead = i == 1;
                            _mailo.bytResidualD = buffFace;
                            _temp.addElement(_mailo);
                        }
                    } else {
                        DCanvas.getInstance().addInformation("Không có thư tín");
                    }
                    if (GameUI.getInstance().checkMeMenuUi(-36)) {
                        NetParse.getInstance().clearTwoRect();
                        Param.getInstance().vCommonList = _temp;
                        MenuUI.getInstance().setMailList((short) 0);
                    }
                    break;
                case 23831:
                    strPath = dis.readUTF();
                    _str = ImageManager.parseResDirName(strPath);
                    _index = dis.readShort();
                    _step = new byte[_index];
                    dis.readFully(_step);
                    ImageManager.saveResRecordStore(strPath, _step);
                    ImageManager.removeRequestRes(strPath);
                    int[] resType = ImageManager.getPoolAndResType(strPath);
                    if (resType != null && resType[0] >= 0 && resType[1] >= 0) {
                        if (resType[1] == 2) {
                            ImageManager.loadSpriteDataById(resType[0], strPath);
                        } else if (resType[1] == 1) {
                            ImageManager.loadSpritePngById(resType[0], strPath);
                        }
                    }
                    if (_str.equals("prop") || _str.equals("sys")) {
                        _newplayerId = strPath.lastIndexOf(47);
                        _cd = strPath.indexOf(46);
                        strFileName = strPath.substring(_newplayerId + 1, _cd);
                        try {
                            _inlayanuId = (short) Integer.parseInt(strFileName);
                            Image img = ImageManager.CreateImage(String.valueOf(_inlayanuId), _str);
                            if (img != null && Param.getInstance().hImgObject != null) {
                                Param.getInstance().hImgObject.put(new Integer(_inlayanuId), img);
                            }
                        } catch (Exception var28) {
                            var28.printStackTrace();
                        }
                    }
                    if (_str.equals("states")) {
                        _newplayerId = strPath.lastIndexOf(47);
                        _cd = strPath.indexOf(46);
                        strFileName = strPath.substring(_newplayerId + 1, _cd);
                        try {
                            _inlayanuId = (short) Integer.parseInt(strFileName);
                            if (GameUI.getInstance() != null) {
                                GameUI.getInstance().addStateIcon(_inlayanuId);
                            }
                        } catch (Exception var27) {
                            var27.printStackTrace();
                        }
                    }
                    ImageManager.sendUpdateMsg(strPath, resType);
                    break;
                case 23840:
                    _stape = false;
                    _type = dis.readByte();
                    Param.getInstance().Tab_Name = new String[_type];
                    for (i = 0; i < _type; ++i) {
                        Param.getInstance().Tab_Name[i] = dis.readUTF();
                    }
                    _state = dis.readByte();
                    Param.getInstance().Member_List = new Vector(1, 1);
                    for (_changeHp = 0; _changeHp < _state; ++_changeHp) {
                        _to = new TeamObject();
                        _to.ranking = dis.readByte();
                        _to.strName = dis.readUTF();
                        _to.occupation = dis.readUTF();
                        _to.rankValue = dis.readInt();
                        _to.intId = dis.readInt();
                        _to.blnIsOnLine = dis.readByte() == 1;
                        Param.getInstance().Member_List.addElement(_to);
                    }
                    _stape = true;
                    if (_stape && Param.getInstance().Member_List != null && Param.getInstance().Tab_Name != null) {
                        MenuUI.getInstance().RecvRankValue();
                    }
                    break;
                case 23841:
                    _stape = false;
                    _type = dis.readByte();
                    Param.getInstance().Main_List = new Vector(1, 1);
                    _h = new Hashtable();
                    for (_playerId = 0; _playerId < _type; ++_playerId) {
                        String[] str = new String[4];
                        _NSelectNum = dis.readByte();
                        jarURL = dis.readUTF();
                        _isMale = dis.readByte();
                        _d = dis.readByte();
                        str[0] = "" + _NSelectNum;
                        str[1] = jarURL;
                        str[2] = "" + _isMale;
                        str[3] = "" + _d;
                        Param.getInstance().Main_List.addElement(str);
                        if (_d == 1) {
                            i = dis.readByte();
                            Param.getInstance().Second_List = new Vector(1, 1);
                            Hashtable _hash = new Hashtable();
                            int n = 0;
                            while (true) {
                                if (n >= i) {
                                    Param.getInstance().Occupation_List = _hash;
                                    break;
                                }
                                String[] two = new String[4];
                                byte _TmainID = dis.readByte();
                                String _TmainName = dis.readUTF();
                                byte _TmainLevel = dis.readByte();
                                byte hasChild = dis.readByte();
                                two[0] = "" + _TmainID;
                                two[1] = _TmainName;
                                two[2] = "" + _TmainLevel;
                                two[3] = "" + hasChild;
                                Param.getInstance().Second_List.addElement(two);
                                if (hasChild > 0) {
                                    byte childMenuNum = dis.readByte();
                                    Param.getInstance().Submenu_List = new Vector(1, 1);
                                    for (int j = 0; j < childMenuNum; ++j) {
                                        String[] three = new String[3];
                                        byte _CmainID = dis.readByte();
                                        String _CTmainName = dis.readUTF();
                                        byte _CTmainLevel = dis.readByte();
                                        three[0] = "" + _CmainID;
                                        three[1] = _CTmainName;
                                        three[2] = "" + _CTmainLevel;
                                        Param.getInstance().Submenu_List.addElement(three);
                                    }
                                    _hash.put(new Integer(_TmainID), Param.getInstance().Submenu_List);
                                }
                                ++n;
                            }
                        }
                        _h.put(new Integer(_NSelectNum), Param.getInstance().Second_List);
                        Param.getInstance().MainOccupation_List = _h;
                    }
                    _stape = true;
                    if (_stape && Param.getInstance().Submenu_List != null && Param.getInstance().Second_List != null && Param.getInstance().Main_List != null) {
                        NetParse.getInstance().clearTwoRect();
                        SystemMenuUI.getInstance().setState((byte) -15);
                    } else {
                        DCanvas.getInstance().addInformation("Mời thử lại ");
                    }
                    break;
                case 23845:
                    boolean _is = false;
                    _i = dis.readInt();
                    if (_i > 0) {
                        Param.getInstance().Notice = new Vector();
                        for (_changeHp = 0; _changeHp < _i; ++_changeHp) {
                            ChatContent _member = new ChatContent();
                            _newplayerId = dis.readInt();
                            jarURL = dis.readUTF();
                            _id = dis.readInt();
                            _member.imageID = _newplayerId;
                            _member.strsContent = jarURL;
                            _member.fontColor = _id;
                            Param.getInstance().Notice.addElement(_member);
                        }
                        _is = true;
                        if (Param.getInstance().Notice != null && _is) {
                            GameControl.getInstance().delUIbase(4);
                            GameControl.getInstance().CreateState((byte) 7);
                            DialogUI.getInstance().setDialog((byte) -53, "Hoạt động", Param.getInstance().Notice, (byte) 3);
                        }
                    } else {
                        NetSend.getInstance().sendOffLine();
                    }
                    break;
                case 23846:
                    _str = dis.readUTF();
                    FullInfo.getInstance().setColourContent(_str);
                    FullInfo.getInstance().setButton(1, 100, 2);
                    break;
                case 24322:
                    DebugFrame.getInstance().logIn("获取好友列表");
                    _attackerType = dis.readByte();
                    _lv = dis.readShort();
                    DebugFrame.getInstance().logIn("列表数量：" + _lv);
                    _temp = null;
                    if (_lv > 0) {
                        _temp = new Vector(1, 1);
                        for (i = 0; i < _lv; ++i) {
                            _to = new TeamObject();
                            _to.intId = dis.readInt();
                            _to.strName = dis.readUTF();
                            _to.blnIsOnLine = dis.readByte() == 1;
                            if (_to.blnIsOnLine) {
                                _to.setOcc(dis.readByte());
                                _to.shtLevel = dis.readShort();
                                _to.blnIsMale = dis.readByte() == 1;
                            } else {
                                _NSelectNum = dis.readByte();
                                _anuId = dis.readShort();
                            }
                            NetParse.getInstance().insertTeamPlayer(_temp, _to);
                        }
                    }
                    _subtype = 0;
                    if (_attackerType == 1) {
                        if (GameUI.getInstance().checkMeMenuUi(-31)) {
                            MenuUI.getInstance().getPeople(_temp, true);
                        }
                        if (_lv == 0) {
                            return 24322;
                        }
                    } else if (_attackerType == 2) {
                        _subtype = -32;
                    } else if (_attackerType == 3) {
                        _subtype = -33;
                    }
                    if (GameUI.getInstance().checkMeMenuUi(_subtype)) {
                        MenuUI.getInstance().getPeople(_temp, true);
                    }
                    break;
                case 24323:
                    _attackerType = dis.readByte();
                    _to = new TeamObject();
                    _to.intId = dis.readInt();
                    _to.strName = dis.readUTF();
                    _to.blnIsOnLine = true;
                    _to.setOcc(dis.readByte());
                    _to.shtLevel = dis.readShort();
                    _to.blnIsMale = dis.readByte() == 1;
                    _state = 0;
                    if (_attackerType == 1) {
                        _state = -31;
                        DCanvas.getInstance().addInformation("Đã thêm " + _to.strName + " làm bạn", 16642234);
                    } else if (_attackerType == 2) {
                        _state = -32;
                        DCanvas.getInstance().addInformation("Đã thêm " + _to.strName + " vào sổ đen", 16642234);
                    } else if (_attackerType == 3) {
                        _state = -33;
                        DCanvas.getInstance().addInformation("Đã thêm " + _to.strName + " vào danh sách truy nã", 16642234);
                    }
                    if (GameUI.getInstance().checkMeMenuUi(_state)) {
                        if (Param.getInstance().vCommonList == null) {
                            Param.getInstance().vCommonList = new Vector(1, 1);
                        }
                        Param.getInstance().shtAllPage = (short) ((Param.getInstance().vCommonList.size() - 1) / 20 + 1);
                        if (Param.getInstance().IntRgbColor == null) {
                            Param.getInstance().IntRgbColor = DrawBase.getRGB(StringManager.getNewLineW(), (short) Macro.FONTHEIGHT, 1144385017);
                        }
                        Param.getInstance().vCommonList.addElement(_to);
                        if (_to.blnIsOnLine) {
                            _to = (TeamObject) Param.getInstance().vCommonList.elementAt(Param.getInstance().vCommonList.size() - 1);
                            Param.getInstance().vCommonList.removeElementAt(Param.getInstance().vCommonList.size() - 1);
                            Param.getInstance().vCommonList.insertElementAt(_to, 0);
                        }
                        Param.getInstance().shtAllPage = (short) ((Param.getInstance().vCommonList.size() - 1) / 20 + 1);
                        MenuUI.getInstance().shtMenuMoveLength = (short) (Param.getInstance().vCommonList.size() > 20 ? 20 : Param.getInstance().vCommonList.size());
                    }
            }
        } catch (Exception var30) {
            var30.printStackTrace();
        }
        return _PackID;
    }
}