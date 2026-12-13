package network;

import base.DCanvas;
import base.GameControl;
import base.Macro;
import base.Param;
import face.FormDes;
import face.GameUI;
import face.MenuUI;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.util.Enumeration;
import java.util.Hashtable;
import means.DebugFrame;
import means.Rms;
import model.MakeObject;
import model.Map;
import model.MenuObject;
import model.ORPMe;
import model.PackageObject;
import model.SkillObject;

public class NetSend {

    private static NetSend ns;
    public boolean blnStartNet = false;

    public NetSend() {
        ns = this;
    }

    public static NetSend getInstance() {
        return ns;
    }

    public void clean() {
        ns = null;
    }

    private void startNet() {
        this.blnStartNet = true;
        NetManager.getInstance();
        new NetParse();
        NetManager.getInstance().setConnectionType((byte) 1, Macro.URL_LAND);
    }

    public void sendHeart() {
        NetManager.getDOS((short) 5120);
        NetManager.getInstance().addPacket();
    }

    public void sendHttpSocket() {
        if (!this.blnStartNet) {
            this.startNet();
        }
        try {
            DataOutputStream dos = NetManager.getDOS((short) 15365);
            ++Macro.netKey;
            long nowTime = System.currentTimeMillis();
            dos.writeInt(Macro.netKey);
            dos.writeLong(nowTime);
            Macro.hNetList.put(new Integer(Macro.netKey), Macro.netKey + " .MISS……\n");
            NetManager.getInstance().addPacket();
        } catch (IOException var4) {
            var4.printStackTrace();
        }
    }

    public void sendAutoLand(String _name, String _password) {
        if (!this.blnStartNet) {
            this.startNet();
        }
        try {
            DataOutputStream dos = NetManager.getDOS((short) 616);
            dos.writeUTF(_name);
            dos.writeUTF(_password);
            dos.writeUTF(Macro.VERSION);
            dos.writeInt(1);
            dos.writeUTF(String.valueOf(Macro.CLIVER));
            dos.writeUTF(Macro.PHONE_INFO);
            NetManager.getInstance().addPacket();
        } catch (IOException var4) {
            var4.printStackTrace();
        }
    }

    public void sendUserCenterURL() {
        if (!this.blnStartNet) {
            this.startNet();
        }
        DataOutputStream dos = NetManager.getDOS((short) 661);
        NetManager.getInstance().addPacket();
    }

    public void sendUserIDToDownURL(String userid) {
        if (!this.blnStartNet) {
            this.startNet();
        }
        try {
            DebugFrame.getInstance().logIn("Vui lòng tài lại trò chơi tại địa chỉ");
            DataOutputStream dos = NetManager.getDOS((short) 663);
            dos.writeUTF(userid);
            NetManager.getInstance().addPacket();
        } catch (IOException var3) {
            var3.printStackTrace();
        }
    }

    public void sendDownJarState(String userid, String jarName) {
        if (!this.blnStartNet) {
            this.startNet();
        }
        try {
            DebugFrame.getInstance().logIn("Tải xuống thành công" + jarName);
            DataOutputStream dos = NetManager.getDOS((short) 664);
            dos.writeUTF(userid);
            dos.writeUTF(jarName);
            NetManager.getInstance().addPacket();
        } catch (IOException var4) {
            var4.printStackTrace();
        }
    }

    public void sendMobileLogin() {
        DebugFrame.getInstance().logIn("Đăng nhập bằng điện thoại để nhận mã");
        if (Param.getInstance().CHIAN_MOBILE_LOGIN_RUL != null) {
            int size = Param.getInstance().CHIAN_MOBILE_LOGIN_RUL.length;
            for (int i = 0; i < size - 1; ++i) {
                NetManager.sendLoginChinaMobileGet(Param.getInstance().CHIAN_MOBILE_LOGIN_RUL[i], false);
            }
            NetManager.sendLoginChinaMobileGet(Param.getInstance().CHIAN_MOBILE_LOGIN_RUL[size - 1], true);
        }
    }

    public void sendLand(String _name, String _password, byte _type) {
        if (!this.blnStartNet) {
            this.startNet();
        }
        try {
            DataOutputStream dos = NetManager.getDOS((short) 610);
            dos.writeUTF(_name);
            dos.writeUTF(_password);
            dos.writeUTF(Macro.VERSION);
            dos.writeInt(1);
            dos.writeByte(_type);
            NetManager.getInstance().addPacket();
        } catch (IOException var5) {
            var5.printStackTrace();
        }
    }

    public void sendLandTestVersion(String _name, String _password, String _phoneNum) {
        if (!this.blnStartNet) {
            this.startNet();
        }
        try {
            DataOutputStream dos = NetManager.getDOS((short) 613);
            dos.writeUTF(_phoneNum);
            dos.writeUTF(_name);
            dos.writeUTF(_password);
            dos.writeUTF(Macro.VERSION);
            dos.writeInt(1);
            dos.writeUTF(String.valueOf(Macro.CLIVER));
            dos.writeUTF(Macro.PHONE_INFO);
            NetManager.getInstance().addPacket();
        } catch (IOException var5) {
            var5.printStackTrace();
        }
    }

    public void sendRegister(String _name, String _password, String _phone) {
        if (!this.blnStartNet) {
            this.startNet();
        }
        try {
            DataOutputStream dos = NetManager.getDOS((short) 618);
            dos.writeUTF(_phone);
            dos.writeUTF(_name);
            dos.writeUTF(_password);
            dos.writeUTF(Macro.VERSION);
            dos.writeInt(1);
            dos.writeUTF(String.valueOf(Macro.CLIVER));
            dos.writeUTF(Macro.PHONE_INFO);
            NetManager.getInstance().addPacket();
        } catch (IOException var5) {
            var5.printStackTrace();
        }
    }

    public void sendChangeMap(short _id, short _x, short _y) {
        try {
            DataOutputStream dos = NetManager.getDOS((short) 10754);
            dos.writeShort(_id);
            dos.writeShort(_x);
            dos.writeShort(_y);
            NetManager.getInstance().addPacket();
        } catch (IOException var5) {
            var5.printStackTrace();
        }
    }

    public void sendResetPassWord(String _accound, String _oldpassword, String _newpassword) {
        if (!this.blnStartNet) {
            this.startNet();
        }
        try {
            DataOutputStream dos = NetManager.getDOS((short) 614);
            dos.writeUTF(_accound);
            dos.writeUTF(_oldpassword);
            dos.writeUTF(_newpassword);
            NetManager.getInstance().addPacket();
        } catch (IOException var5) {
            var5.printStackTrace();
        }
    }

    public void sendNewRoleDefault() {
        try {
            DataOutputStream dos = NetManager.getDOS((short) 660);
            dos.writeShort(Macro.RELOAD_Server_ID);
            NetManager.getInstance().addPacket();
        } catch (IOException var2) {
            var2.printStackTrace();
        }
    }

    public void sendNewRole(String _name, byte _country, byte _occupation, byte _isMale, byte _place) {
        try {
            DataOutputStream dos = NetManager.getDOS((short) 619);
            dos.writeByte(_place);
            dos.writeUTF(_name);
            dos.writeByte(_country + 1);
            dos.writeByte(_occupation + 1);
            dos.writeByte(_isMale + 1);
            dos.writeByte(Macro.CLIENTTYPE);
            NetManager.getInstance().addPacket();
        } catch (IOException var7) {
            var7.printStackTrace();
        }
    }

    public void sendDelRole(int _id) {
        try {
            DataOutputStream dos = NetManager.getDOS((short) 611);
            dos.writeInt(_id);
            NetManager.getInstance().addPacket();
        } catch (IOException var3) {
            var3.printStackTrace();
        }
    }

    public void sendGetMap() {
        try {
            DataOutputStream dos = NetManager.getDOS((short) 10753);
            dos.writeByte(Macro.CLIENTTYPE);
            NetManager.getInstance().addPacket();
        } catch (IOException var2) {
            var2.printStackTrace();
        }
        NetManager.getInstance().blnOnceErr = true;
    }

    public void sendBreakAwayMap() {
        try {
            DataOutputStream dos = NetManager.getDOS((short) 10777);
            dos.writeShort(Map.getInstance().shtMapId);
            NetManager.getInstance().addPacket();
        } catch (Exception var2) {
            var2.printStackTrace();
        }
    }

    public void sendRequestRes(short pngId, short anuId, String path) {
    }

    public void sendRequestRes(int resTableSize) {
    }

    public void sendSelectRole(int _id) {
        try {
            DataOutputStream dos = NetManager.getDOS((short) 620);
            dos.writeInt(_id);
            NetManager.getInstance().addPacket();
        } catch (IOException var3) {
            var3.printStackTrace();
        }
        NetManager.getInstance().blnOnceErr = true;
    }

    public void sendSelectServer(short _num) {
        try {
            DataOutputStream dos = NetManager.getDOS((short) 615);
            dos.writeShort(_num);
            dos.writeByte(2);
            NetManager.getInstance().addPacket();
        } catch (IOException var3) {
            var3.printStackTrace();
        }
    }

    public void sendClientStep(byte _type) {
        if (!this.blnStartNet) {
            this.startNet();
        }
        if (Param.BLN_CLIENT_FIRST_START) {
            try {
                DataOutputStream dos = NetManager.getDOS((short) 662);
                dos.writeUTF(Param.CLIENT_FIRST_START_NUM);
                dos.writeByte(_type);
                NetManager.getInstance().addPacket();
            } catch (IOException var3) {
                var3.printStackTrace();
            }
        }
    }

    public void sendMoveDirection(byte[] _xy, byte _x, byte _y) {
        try {
            DataOutputStream dos = NetManager.getDOS((short) 1031);
            dos.writeByte((byte) _xy.length);
            for (int i = 0; i < _xy.length; ++i) {
                dos.writeByte(_xy[i]);
            }
            dos.writeByte(_x);
            dos.writeByte(_y);
            NetManager.getInstance().addPacket();
        } catch (IOException var6) {
            var6.printStackTrace();
        }
    }

    public void sendUseSkill(int _skillid, byte _targetType, int _targetId, byte _d) {
        if (_targetId == 0) {
            _targetId = ORPMe.ME.intUserId;
            _targetType = 2;
        }
        try {
            DataOutputStream dos = NetManager.getDOS((short) 3585);
            dos.writeInt(_skillid);
            dos.writeByte(_targetType);
            dos.writeInt(_targetId);
            dos.writeByte(_d);
            NetManager.getInstance().addPacket();
        } catch (IOException var6) {
            var6.printStackTrace();
        }
    }

    public void sendAttack(byte _targetType, int _targetId) {
        try {
            DataOutputStream dos = NetManager.getDOS((short) 7169);
            dos.writeByte(_targetType);
            dos.writeInt(_targetId);
            NetManager.getInstance().addPacket();
        } catch (IOException var4) {
            var4.printStackTrace();
        }
    }

    public void sendPetAttack(int petid, byte _targetType, int _targetId) {
        try {
            DataOutputStream dos = NetManager.getDOS((short) 7170);
            dos.writeInt(petid);
            DebugFrame.getInstance().logIn("sendPetAttack PETID：" + petid);
            dos.writeByte(_targetType);
            dos.writeInt(_targetId);
            NetManager.getInstance().addPacket();
        } catch (IOException var5) {
            var5.printStackTrace();
        }
    }

    public void sendPetSkillAttack(int petid, int skillid, byte _targetType, int _targetId, byte face) {
        try {
            DataOutputStream dos = NetManager.getDOS((short) 3602);
            dos.writeInt(petid);
            dos.writeInt(skillid);
            DebugFrame.getInstance().logIn("sendPetSkillAttack PETID：" + petid);
            dos.writeByte(_targetType);
            dos.writeInt(_targetId);
            dos.writeByte(face);
            NetManager.getInstance().addPacket();
        } catch (IOException var7) {
            var7.printStackTrace();
        }
    }

    public void sendChat(String _chat, byte _type, String _nickname) {
        Param.getInstance().vOptionPlace = null;
        try {
            DataOutputStream dos = NetManager.getDOS((short) 7681);
            dos.writeByte(_type);
            if (_type == 0) {
                dos.writeUTF(_nickname);
            }
            dos.writeUTF(_chat);
            NetManager.getInstance().addPacket();
        } catch (IOException var5) {
            var5.printStackTrace();
        }
    }

    public void sendFrameLeechdom(byte _operateIndex, byte _index, int _ID) {
        try {
            DataOutputStream dos = NetManager.getDOS((short) 7427);
            dos.writeByte(_operateIndex);
            if (_operateIndex != 1) {
                dos.writeByte(_index);
                dos.writeInt(_ID);
            }
            NetManager.getInstance().addPacket();
        } catch (IOException var5) {
            var5.printStackTrace();
        }
    }

    public void sendUseGoodsKey(int _ID, byte _seltype, int _selId) {
        try {
            DataOutputStream dos = NetManager.getDOS((short) 7445);
            dos.writeInt(_ID);
            dos.writeByte(_seltype);
            dos.writeInt(_selId);
            NetManager.getInstance().addPacket();
        } catch (IOException var5) {
            var5.printStackTrace();
        }
    }

    public void sendFrameStuff(byte _operateIndex, byte _index, int _ID) {
        try {
            DataOutputStream dos = NetManager.getDOS((short) 7430);
            dos.writeByte(_operateIndex);
            if (_operateIndex != 1) {
                dos.writeByte(_index);
                dos.writeInt(_ID);
            }
            NetManager.getInstance().addPacket();
        } catch (IOException var5) {
            var5.printStackTrace();
        }
    }

    public void sendFrameTaskprop(byte _operateIndex, byte _index, int _ID) {
        try {
            DataOutputStream dos = NetManager.getDOS((short) 7429);
            dos.writeByte(_operateIndex);
            if (_operateIndex != 1) {
                dos.writeByte(_index);
                dos.writeInt(_ID);
            }
            NetManager.getInstance().addPacket();
        } catch (IOException var5) {
            var5.printStackTrace();
        }
    }

    public void sendFramePeculiar(byte _operateIndex, byte _index, int _ID, int _MID, byte _slot) {
        try {
            DataOutputStream dos = NetManager.getDOS((short) 7444);
            dos.writeByte(_operateIndex);
            if (_operateIndex == 2) {
                dos.writeByte(_index);
                dos.writeInt(_ID);
                DebugFrame.getInstance().logIn("" + _ID);
                dos.writeInt(120);
                dos.writeInt(_MID);
                DebugFrame.getInstance().logIn("" + _MID);
                if (_slot != 0) {
                    dos.writeByte(_slot);
                }
            } else if (_operateIndex != 1) {
                dos.writeByte(_index);
                dos.writeInt(_ID);
            }
            NetManager.getInstance().addPacket();
        } catch (IOException var7) {
            var7.printStackTrace();
        }
    }

    public void sendFrameEquip(byte _operateIndex, byte _index, int _ID) {
        DebugFrame.getInstance().logIn(_operateIndex == 1 ? "\"sendFrameEquip -- \" + 报文->装备界面数据请求" : "\"sendFrameEquip -- \" + 报文->装备界面操作请求， 操作选项：" + _operateIndex + "位置：" + _index + "编号：" + _ID);
        try {
            DataOutputStream dos = NetManager.getDOS((short) 7426);
            dos.writeByte(_operateIndex);
            if (_operateIndex != 1) {
                dos.writeByte(_index);
                dos.writeInt(_ID);
            }
            NetManager.getInstance().addPacket();
        } catch (IOException var5) {
            var5.printStackTrace();
        }
    }

    public void sendFrameEquipPET(byte _operateIndex, byte _index, int _ID) {
        DebugFrame.getInstance().logIn(_operateIndex == 1 ? "\"sendFrameEquip -- \" + 报文->装备界面数据请求" : "\"sendFrameEquip -- \" + 报文->装备界面操作请求， 操作选项：" + _operateIndex + "位置：" + _index + "编号：" + _ID);
        try {
            DataOutputStream dos = NetManager.getDOS((short) 14851);
            dos.writeByte(_operateIndex);
            if (_operateIndex != 1) {
                dos.writeByte(_index);
                dos.writeInt(_ID);
            }
            NetManager.getInstance().addPacket();
        } catch (IOException var5) {
            var5.printStackTrace();
        }
    }

    public void sendDelSeal(byte _index, int _ID) {
        try {
            DataOutputStream dos = NetManager.getDOS((short) 7459);
            dos.writeByte(_index);
            dos.writeInt(_ID);
            NetManager.getInstance().addPacket();
        } catch (IOException var4) {
            var4.printStackTrace();
        }
    }

    public void sendAreaMapInfo(byte operation, short _id, byte areaType, int npcId) {
        try {
            DataOutputStream dos = NetManager.getDOS((short) 10784);
            dos.writeByte(operation);
            if (operation != 1 && operation != 3 && operation != 6) {
                if (operation == 5) {
                    dos.writeByte(areaType);
                } else if (operation == 8) {
                    dos.writeShort(_id);
                    dos.writeInt(npcId);
                }
            } else {
                dos.writeShort(_id);
            }
            NetManager.getInstance().addPacket();
        } catch (IOException var6) {
            var6.printStackTrace();
        }
    }

    public void sendCityRelive() {
        NetManager.getDOS((short) 1027);
        NetManager.getInstance().addPacket();
    }

    public void sendItemRelive() {
        try {
            DataOutputStream dos = NetManager.getDOS((short) 7477);
            byte data = 50;
            dos.writeByte(data);
            NetManager.getInstance().addPacket();
        } catch (IOException var3) {
            var3.printStackTrace();
        }
    }

    public void sendSkillRelive(byte _x, byte _y, int _hp, int _mp) {
        try {
            DataOutputStream dos = NetManager.getDOS((short) 1040);
            dos.writeByte(_x);
            dos.writeByte(_y);
            dos.writeInt(_hp);
            dos.writeInt(_mp);
            NetManager.getInstance().addPacket();
        } catch (IOException var6) {
            var6.printStackTrace();
        }
    }

    public void sendShortcutKeys(byte _type, int _id, byte _key) {
        try {
            DataOutputStream dos = NetManager.getDOS((short) 1043);
            dos.writeByte(_type);
            dos.writeInt(_id);
            dos.writeByte(_key);
            NetManager.getInstance().addPacket();
        } catch (IOException var5) {
            var5.printStackTrace();
        }
    }

    public void sendRequestInlayBook(int _bookId, byte _place) {
        try {
            DataOutputStream dos = NetManager.getDOS((short) 1048);
            dos.writeInt(_bookId);
            dos.writeByte(_place);
            NetManager.getInstance().addPacket();
        } catch (IOException var4) {
            var4.printStackTrace();
        }
    }

    public void sendMoveShortcutKeys(byte[] _key) {
        try {
            DataOutputStream dos = NetManager.getDOS((short) 1044);
            for (byte i = 0; i < _key.length; ++i) {
                dos.writeByte(_key[i]);
            }
            NetManager.getInstance().addPacket();
        } catch (IOException var4) {
            var4.printStackTrace();
        }
    }

    public void sendNpcOption(int _npcId) {
        try {
            DataOutputStream dos = NetManager.getDOS((short) 11521);
            dos.writeInt(_npcId);
            dos.writeByte(0);
            NetManager.getInstance().addPacket();
        } catch (IOException var3) {
            var3.printStackTrace();
        }
    }

    public void sendNpcOptionFake(int _npcId) {
        try {
            if (Macro.BLN_ACCERATE_NPC_TASK) {
                DataInputStream dis = FakeServer.getInstance().getNpcMenuStream(_npcId, 0, (byte) 1);
                if (dis != null) {
                    DCanvas.getInstance().setNetLoad(false);
                    NetParse.getInstance().npcMenu(dis);
                } else {
                    String info = "Cảnh báo! Không có NPC này trong bảng nhiệm vụ!";
                    DebugFrame.getInstance().logIn(info);
                    this.sendNpcOption(_npcId);
                }
            }
        } catch (IOException var4) {
            var4.printStackTrace();
        }
    }

    public void sendNpcOneOptionFake(int _npcId, byte step, int _optionId) {
        GameUI.getInstance().intSendMenuId = _optionId;
        try {
            if (Macro.BLN_ACCERATE_NPC_TASK) {
                DataInputStream dis = FakeServer.getInstance().getNpcMenuStream(_npcId, _optionId, (byte) (step + 1));
                if (dis != null) {
                    DCanvas.getInstance().setNetLoad(false);
                    NetParse.getInstance().npcMenu(dis);
                } else {
                    String info = "Cảnh báo! Không có nhóm dữ liệu này, đang yêu cầu lại!";
                    DebugFrame.getInstance().logIn(info);
                    this.sendNpcOneOption(_npcId, step, _optionId);
                }
            }
        } catch (IOException var6) {
            var6.printStackTrace();
        }
    }

    public void sendNpcOneOption(int _npcId, byte step, int _optionId) {
        this.sendNpcOneOption(_npcId, step, _optionId, true);
    }

    public void sendNpcOneOption(int _npcId, byte step, int _optionId, boolean isSimulator) {
        if (isSimulator) {
            GameUI.getInstance().intSendMenuId = _optionId;
        }
        try {
            DataOutputStream dos = NetManager.getDOS((short) 11521);
            dos.writeInt(_npcId);
            dos.writeByte(step);
            dos.writeInt(_optionId);
            NetManager.getInstance().addPacket();
        } catch (IOException var6) {
            var6.printStackTrace();
        }
    }

    public void sendNpcIsOption(int _npcId, byte step, int _optionId, byte _type) {
        GameUI.getInstance().intSendMenuId = _optionId;
        try {
            DataOutputStream dos = NetManager.getDOS((short) 11521);
            dos.writeInt(_npcId);
            dos.writeByte(step);
            dos.writeInt(_optionId);
            dos.writeByte(_type);
            NetManager.getInstance().addPacket();
        } catch (IOException var6) {
            var6.printStackTrace();
        }
    }

    public void sendNpcOption(int _npcId, byte step, int _optionId, byte _type, int _id) {
        GameUI.getInstance().intSendMenuId = _optionId;
        try {
            DataOutputStream dos = NetManager.getDOS((short) 11521);
            dos.writeInt(_npcId);
            dos.writeByte(step);
            dos.writeInt(_optionId);
            dos.writeByte(_type);
            dos.writeInt(_id);
            NetManager.getInstance().addPacket();
        } catch (IOException var7) {
            var7.printStackTrace();
        }
    }

    public void sendNpcConsortiaTransfer(int _npcId, byte step, int _optionId, byte _type, int _id) {
        GameUI.getInstance().intSendMenuId = _optionId;
        try {
            DataOutputStream dos = NetManager.getDOS((short) 11521);
            dos.writeInt(_npcId);
            dos.writeByte(step);
            dos.writeInt(_optionId);
            dos.writeByte(_type);
            dos.writeInt(_id);
            NetManager.getInstance().addPacket();
        } catch (IOException var7) {
            var7.printStackTrace();
        }
    }

    public void sendNpcConsortiaPage(int _npcId, byte step, int _optionId, byte _type, byte _page) {
        GameUI.getInstance().intSendMenuId = _optionId;
        try {
            DataOutputStream dos = NetManager.getDOS((short) 11521);
            dos.writeInt(_npcId);
            dos.writeByte(step);
            dos.writeInt(_optionId);
            dos.writeByte(_type);
            dos.writeByte(_page);
            NetManager.getInstance().addPacket();
        } catch (IOException var7) {
            var7.printStackTrace();
        }
    }

    public void sendNpcPropOption(int _npcId, byte step, int _optionId, byte _type, byte _index, int _id) {
        GameUI.getInstance().intSendMenuId = _optionId;
        try {
            DataOutputStream dos = NetManager.getDOS((short) 11521);
            dos.writeInt(_npcId);
            dos.writeByte(step);
            dos.writeInt(_optionId);
            dos.writeByte(_type);
            dos.writeByte(_index);
            dos.writeInt(_id);
            NetManager.getInstance().addPacket();
        } catch (IOException var8) {
            var8.printStackTrace();
        }
    }

    public void sendNpcTaskOption(int _npcId, byte step, int _optionId, int _id) {
        GameUI.getInstance().intSendMenuId = _optionId;
        try {
            DataOutputStream dos = NetManager.getDOS((short) 11521);
            dos.writeInt(_npcId);
            dos.writeByte(step);
            dos.writeInt(_optionId);
            dos.writeInt(_id);
            NetManager.getInstance().addPacket();
        } catch (IOException var6) {
            var6.printStackTrace();
        }
    }

    public void sendNpcRecvActive(int _npcId, byte step, int _optionId, String[] content) {
        GameUI.getInstance().intSendMenuId = _optionId;
        try {
            DataOutputStream dos = NetManager.getDOS((short) 11521);
            dos.writeInt(_npcId);
            dos.writeByte(step);
            dos.writeInt(_optionId);
            if (content != null) {
                dos.writeByte(content.length);
                for (int i = 0; i < content.length; ++i) {
                    dos.writeUTF(content[i]);
                }
            }
            NetManager.getInstance().addPacket();
        } catch (IOException var7) {
            var7.printStackTrace();
        }
    }

    public void sendNpcPaiBuy(int _npcId, byte step, int _optionId, byte _type, int _id, short _page) {
        GameUI.getInstance().intSendMenuId = _optionId;
        try {
            DataOutputStream dos = NetManager.getDOS((short) 11521);
            dos.writeInt(_npcId);
            dos.writeByte(step);
            dos.writeInt(_optionId);
            dos.writeByte(_type);
            dos.writeInt(_id);
            dos.writeShort(_page);
            NetManager.getInstance().addPacket();
        } catch (IOException var8) {
            var8.printStackTrace();
        }
    }

    public void sendNpcPaiSale(int _npcId, byte step, int _optionId, byte _type, byte _index, int _id, int _objectNum, int _objectMoney) {
        GameUI.getInstance().intSendMenuId = _optionId;
        try {
            DataOutputStream dos = NetManager.getDOS((short) 11521);
            dos.writeInt(_npcId);
            dos.writeByte(step);
            dos.writeInt(_optionId);
            dos.writeByte(_type);
            dos.writeByte(_index);
            dos.writeInt(_id);
            dos.writeInt(_objectNum);
            dos.writeInt(_objectMoney);
            NetManager.getInstance().addPacket();
        } catch (IOException var10) {
            var10.printStackTrace();
        }
    }

    public void sendNpcEail(int _npcId, byte step, int _optionId, byte _type, byte _index, int _id, int _objectNum, String _name, String _title, String _content) {
        GameUI.getInstance().intSendMenuId = _optionId;
        try {
            DataOutputStream dos = NetManager.getDOS((short) 11521);
            dos.writeInt(_npcId);
            dos.writeByte(step);
            dos.writeInt(_optionId);
            dos.writeByte(_type);
            dos.writeByte(_index);
            dos.writeInt(_id);
            dos.writeInt(_objectNum);
            dos.writeUTF(_name);
            dos.writeUTF(_title);
            dos.writeUTF(_content);
            NetManager.getInstance().addPacket();
        } catch (IOException var12) {
            var12.printStackTrace();
        }
    }

    public void sendNpcEailM(int _npcId, byte step, int _optionId, byte _type, int _objectNum, String _name, String _title, String _content) {
        GameUI.getInstance().intSendMenuId = _optionId;
        try {
            DataOutputStream dos = NetManager.getDOS((short) 11521);
            dos.writeInt(_npcId);
            dos.writeByte(step);
            dos.writeInt(_optionId);
            dos.writeByte(_type);
            dos.writeInt(_objectNum);
            dos.writeUTF(_name);
            dos.writeUTF(_title);
            dos.writeUTF(_content);
            NetManager.getInstance().addPacket();
        } catch (IOException var10) {
            var10.printStackTrace();
        }
    }

    public void sendNpcEailText(int _npcId, byte step, int _optionId, byte _type, String _name, String _title, String _content) {
        GameUI.getInstance().intSendMenuId = _optionId;
        try {
            DataOutputStream dos = NetManager.getDOS((short) 11521);
            dos.writeInt(_npcId);
            dos.writeByte(step);
            dos.writeInt(_optionId);
            dos.writeByte(_type);
            dos.writeUTF(_name);
            dos.writeUTF(_title);
            dos.writeUTF(_content);
            NetManager.getInstance().addPacket();
        } catch (IOException var9) {
            var9.printStackTrace();
        }
    }

    public void sendNpcPaiM(int _npcId, byte step, int _optionId, byte _type, String _name) {
        GameUI.getInstance().intSendMenuId = _optionId;
        try {
            DataOutputStream dos = NetManager.getDOS((short) 11521);
            dos.writeInt(_npcId);
            dos.writeByte(step);
            dos.writeInt(_optionId);
            dos.writeByte(_type);
            dos.writeUTF(_name);
            NetManager.getInstance().addPacket();
        } catch (IOException var7) {
            var7.printStackTrace();
        }
    }

    public void sendNpcInputNum(int _npcId, byte step, int _optionId, byte _type, byte _index, int _id, int _num) {
        GameUI.getInstance().intSendMenuId = _optionId;
        try {
            DataOutputStream dos = NetManager.getDOS((short) 11521);
            dos.writeInt(_npcId);
            dos.writeByte(step);
            dos.writeInt(_optionId);
            dos.writeByte(_type);
            dos.writeByte(_index);
            dos.writeInt(_id);
            dos.writeInt(_num);
            NetManager.getInstance().addPacket();
        } catch (IOException var9) {
            var9.printStackTrace();
        }
    }

    public void sendNpcMoveOption(short _move, short _roll, int _num) {
        byte _tempmove = (byte) (_move + _roll);
        byte _size = (byte) Param.getInstance().vMenuMemory.size();
        byte _propindex = MenuUI.getInstance().getPropRectMove();
        MenuObject _mo = (MenuObject) Param.getInstance().vMenuMemory.elementAt(_size - 1);
        _mo.bytMove = (byte) _move;
        _mo.bytRoll = (byte) _roll;
        MenuUI.getInstance().blnIsTemp = false;
        byte _step;
        if (_mo.vNextMenu != null && _mo.vNextMenu[_tempmove] != null) {
            MenuObject[] var10001 = _mo.vNextMenu[_tempmove];
            if (Param.getInstance().bytPopRectStep < var10001.length) {
                String _tempString = _mo.vNextMenu[_tempmove][Param.getInstance().bytPopRectStep].strInfo;
                _step = _mo.vNextMenu[_tempmove][Param.getInstance().bytPopRectStep].bytType;
                Param.getInstance().intNpcNum = _num;
                MenuUI.getInstance().setTwoRect(_tempString, 0, _tempmove, _step, 0);
                ++Param.getInstance().bytPopRectStep;
                return;
            }
        }
        if (_mo.bytType > 0 && _mo.bytType < 10) {
            --Param.getInstance().bytPopRectStep;
            MenuUI.getInstance().intTempOptionId = _mo.intOptionId;
            MenuUI.getInstance().intTempInputMax = _mo.intMax;
            MenuUI.getInstance().intTempInputMin = _mo.intMin;
            MenuUI.getInstance().bytTempStep = _mo.bytStep;
            MenuUI.getInstance().blnIsTemp = true;
            MenuUI.getInstance().setTwoRect(_mo.strInfo, 0, _tempmove, _mo.bytType, 0);
            Param.getInstance().vMenuMemory.removeElementAt(_size - 1);
        } else {
            int _id = _size == 1 ? _mo.intsOptionId[MenuUI.getInstance().getOneMove()] : _mo.intOptionId;
            _step = _mo.bytStep;
            if (Param.getInstance().oSelectNpc != null) {
                int _npcId = Param.getInstance().oSelectNpc.intUserId;
                if (Param.getInstance().hPackage != null) {
                    int _goodsId = ((PackageObject) Param.getInstance().hPackage.get(new Integer(_propindex))).intId;
                    byte _index = (byte) ((PackageObject) Param.getInstance().hPackage.get(new Integer(_propindex))).intPOindex;
                    if (_mo.vNextMenu == null) {
                        this.sendNpcPropOption(_npcId, _step, _id, _tempmove, _index, _goodsId);
                    } else if (Param.getInstance().bytPopRectStep > 1) {
                        this.sendNpcPaiSale(_npcId, _step, _id, _tempmove, _index, _goodsId, Param.getInstance().intNpcNum == 0 ? 1 : Param.getInstance().intNpcNum, _num);
                        Param.getInstance().bytPopRectStep = 0;
                    } else {
                        this.sendNpcInputNum(_npcId, _step, _id, _tempmove, _index, _goodsId, _num);
                    }
                    DCanvas.getInstance().setNetLoad(true);
                    MenuUI.getInstance().clearTwoRect();
                    MenuUI.getInstance().setInfoContent(Param.getInstance().hPackage, _propindex);
                } else if (_mo.bytType == 10) {
                    Param.getInstance().blnNpcOptionWork = false;
                    Param.getInstance().intNpcOptionCounter = 4000;
                    Param.getInstance().strTempTitlestr = _mo.strOption[_tempmove];
                    DCanvas.getInstance().setNetLoad(true);
                    if (Macro.BLN_ACCERATE_NPC_TASK && FakeServer.getInstance().isOperationTask(_id)) {
                        this.sendNpcOneOptionFake(_npcId, _step, _id);
                    } else {
                        this.sendNpcOneOption(_npcId, _step, _id);
                    }
                } else if (_mo.bytType != 11 && _mo.bytType != 14) {
                    if (_mo.bytType == 31) {
                        DCanvas.getInstance().setNetLoad(true);
                        this.sendNpcIsOption(_npcId, _step, _id, _tempmove);
                    } else if (_mo.bytType == 16) {
                        DCanvas.getInstance().setNetLoad(true);
                        this.sendNpcPaiBuy(_npcId, _step, _id, _tempmove, ((PackageObject) Param.getInstance().vCommonList.elementAt(MenuUI.getInstance().getOneMove())).intId, Param.getInstance().shtNoncePage);
                    } else if (_mo.bytType != 15) {
                        if (_mo.bytType == -12) {
                            DCanvas.getInstance().setNetLoad(true);
                            this.sendNpcOption(_npcId, _step, _id, _tempmove, ((SkillObject) MenuUI.getInstance().vTempVessel.elementAt(MenuUI.getInstance().getOneMove())).intId);
                        } else if (_mo.bytType == 12) {
                            DCanvas.getInstance().setNetLoad(true);
                            this.sendNpcOption(_npcId, _step, _id, _tempmove, ((SkillObject) Param.getInstance().vCommonList.elementAt(MenuUI.getInstance().getOneMove())).intId);
                        } else if (_mo.bytType == 17) {
                            DCanvas.getInstance().setNetLoad(true);
                            this.sendNpcOption(_npcId, _step, _id, _tempmove, ((MakeObject) Param.getInstance().vCommonList.elementAt(MenuUI.getInstance().getOneMove())).intId);
                        } else if (_mo.bytType == 13) {
                            DCanvas.getInstance().setNetLoad(true);
                            switch (Macro.NPC_STEP_SELECT) {
                                case 2:
                                    int buyIndex = Param.getInstance().npcShopBarTabStyle.getTabCurrentIndex();
                                    Hashtable buyTable = (Hashtable) Param.getInstance().hNpcBarPackTable.get(new Integer(buyIndex));
                                    int boxIndex = Param.getInstance().npcShopBarPackage.getCellBoxIndex();
                                    int goodID = 0;
                                    if (buyTable != null && buyTable.containsKey(new Integer(boxIndex))) {
                                        PackageObject po = (PackageObject) buyTable.get(new Integer(boxIndex));
                                        goodID = po.intId;
                                    }
                                    if (_num > 1) {
                                        _tempmove = 1;
                                    }
                                    this.sendNpcInputNum(_npcId, Macro.NPC_STEP_SELECT, _id, _tempmove, (byte) boxIndex, goodID, _num);
                                    break;
                                case 3:
                                    String Name = Param.getInstance().npcShopOursTabArray[MenuUI.getInstance().tabStyleInstance.getTabCurrentIndex()];
                                    Hashtable sellTable = (Hashtable) Param.getInstance().hNpcOursPackTable.get(Name);
                                    int sboxIndex = Param.getInstance().personalPackage.getCellBoxIndex();
                                    int sellID = 0;
                                    if (sellTable != null && sellTable.containsKey(new Integer(sboxIndex))) {
                                        PackageObject po = (PackageObject) sellTable.get(new Integer(sboxIndex));
                                        sellID = po.intId;
                                    }
                                    if (_num > 1) {
                                        _tempmove = 1;
                                    }
                                    this.sendNpcInputNum(_npcId, Macro.NPC_STEP_SELECT, _id, _tempmove, (byte) sboxIndex, sellID, _num);
                                    break;
                                case 10:
                                    int Index = Param.getInstance().npcShopBarPackage.getCellBoxIndex();
                                    int ID = 0;
                                    if (Param.getInstance().hNpcStorage != null && Param.getInstance().hNpcStorage.containsKey(new Integer(Index))) {
                                        PackageObject po = (PackageObject) Param.getInstance().hNpcStorage.get(new Integer(Index));
                                        ID = po.intId;
                                    }
                                    if (_num > 1) {
                                        _tempmove = 1;
                                    }
                                    this.sendNpcInputNum(_npcId, Macro.NPC_STEP_SELECT, _id, _tempmove, (byte) Index, ID, _num);
                                    break;
                                case 21:
                                case 22:
                                case 23:
                                case 24:
                                case 25:
                                    String nameStorage = Param.getInstance().npcShopOursTabArray[MenuUI.getInstance().tabStyleInstance.getTabCurrentIndex()];
                                    Hashtable storageTable = (Hashtable) Param.getInstance().hNpcOursPackTable.get(nameStorage);
                                    int indexStorage = Param.getInstance().personalPackage.getCellBoxIndex();
                                    int storageID = 0;
                                    if (storageTable != null && storageTable.containsKey(new Integer(indexStorage))) {
                                        PackageObject po = (PackageObject) storageTable.get(new Integer(indexStorage));
                                        storageID = po.intId;
                                    }
                                    if (_num > 1) {
                                        _tempmove = 1;
                                    }
                                    this.sendNpcInputNum(_npcId, Macro.NPC_STEP_SELECT, _id, _tempmove, (byte) indexStorage, storageID, _num);
                            }
                            GameControl.getInstance().delUIbase(7);
                            MenuUI.getInstance().setButton(1, 4, 2);
                        }
                    }
                } else {
                    DCanvas.getInstance().setNetLoad(true);
                    this.sendNpcIsOption(_npcId, _step, _id, _tempmove);
                }
            } else {
                DCanvas.getInstance().addInformation("Mục tiêu quá xa");
                GameControl.getInstance().delUIbase(3);
            }
        }
    }

    public void sendUnlockMonsterBox(int _boxid) {
        try {
            DataOutputStream dos = NetManager.getDOS((short) 7434);
            dos.writeInt(_boxid);
            NetManager.getInstance().addPacket();
        } catch (IOException var3) {
            var3.printStackTrace();
        }
    }

    public void sendUnlockWorldBox(int _boxid) {
        try {
            DataOutputStream dos = NetManager.getDOS((short) 11524);
            dos.writeInt(_boxid);
            NetManager.getInstance().addPacket();
        } catch (IOException var3) {
            var3.printStackTrace();
        }
    }

    public void sendUnlockEvent(int _Eventid) {
        try {
            DataOutputStream dos = NetManager.getDOS((short) 11537);
            dos.writeInt(_Eventid);
            NetManager.getInstance().addPacket();
        } catch (IOException var3) {
            var3.printStackTrace();
        }
    }

    public void sendUnlockEvent2(int _Eventid) {
        try {
            DataOutputStream dos = NetManager.getDOS((short) 11525);
            dos.writeInt(_Eventid);
            NetManager.getInstance().addPacket();
        } catch (IOException var3) {
            var3.printStackTrace();
        }
    }

    public void sendExitGame() {
        NetManager.getDOS((short) 1030);
        NetManager.getInstance().addPacket();
    }

    public void sendTaskList(byte _type, int _id) {
        try {
            DataOutputStream dos = NetManager.getDOS((short) 3841);
            dos.writeByte(_type);
            dos.writeInt(_id);
            NetManager.getInstance().addPacket();
        } catch (IOException var4) {
            var4.printStackTrace();
        }
    }

    public void sendTaskSendList() {
        NetManager.getDOS((short) 3841);
        NetManager.getInstance().addPacket();
    }

    public void sendNpcSend(int _taskid, String _npcid) {
        try {
            DataOutputStream dos = NetManager.getDOS((short) 3841);
            dos.writeInt(_taskid);
            dos.writeUTF(_npcid);
            NetManager.getInstance().addPacket();
        } catch (IOException var4) {
            var4.printStackTrace();
        }
    }

    public void sendObjectSend(int _taskid, int _oid) {
        try {
            DataOutputStream dos = NetManager.getDOS((short) 3841);
            dos.writeInt(_taskid);
            dos.writeShort(_oid);
            NetManager.getInstance().addPacket();
        } catch (IOException var4) {
            var4.printStackTrace();
        }
    }

    public void sendTeam_add(String _name) {
        try {
            DataOutputStream dos = NetManager.getDOS((short) 3073);
            dos.writeByte(1);
            dos.writeUTF(_name);
            NetManager.getInstance().addPacket();
        } catch (IOException var3) {
            var3.printStackTrace();
        }
    }

    public void sendTeam_option(byte _type, int _id) {
        try {
            DataOutputStream dos = NetManager.getDOS((short) 3073);
            dos.writeByte(_type);
            dos.writeInt(_id);
            NetManager.getInstance().addPacket();
        } catch (IOException var4) {
            var4.printStackTrace();
        }
    }

    public void sendTeam_Leave() {
        try {
            DataOutputStream dos = NetManager.getDOS((short) 3073);
            dos.writeByte(8);
            NetManager.getInstance().addPacket();
        } catch (IOException var2) {
            var2.printStackTrace();
        }
    }

    public void sendTeamInvite(byte _type) {
        try {
            DataOutputStream dos = NetManager.getDOS((short) 3073);
            dos.writeByte(2);
            dos.writeByte(_type);
            dos.writeUTF(Param.getInstance().strTroopInviteName);
            NetManager.getInstance().addPacket();
        } catch (IOException var3) {
            var3.printStackTrace();
        }
    }

    public void sendRoleSee(byte type, int _userid, String usename) {
        try {
            DataOutputStream dos = NetManager.getDOS((short) 1045);
            dos.writeByte(type);
            if (type == 1) {
                dos.writeInt(_userid);
            } else {
                dos.writeUTF(usename);
            }
            NetManager.getInstance().addPacket();
        } catch (IOException var5) {
            var5.printStackTrace();
        }
        face.PowerHub.requestInfo(type, _userid, usename);
    }

    public void sendRoleOffLineSee(String usename) {
        try {
            face.PowerHub.clearInfo();
            DataOutputStream dos = NetManager.getDOS((short) 1047);
            dos.writeUTF(usename);
            NetManager.getInstance().addPacket();
        } catch (IOException var3) {
            var3.printStackTrace();
        }
    }

    public void sendTeam_Transfer(int _id, byte _teamId) {
        try {
            DataOutputStream dos = NetManager.getDOS((short) 3073);
            dos.writeByte(6);
            dos.writeInt(_id);
            dos.writeByte(_teamId);
            NetManager.getInstance().addPacket();
        } catch (IOException var4) {
            var4.printStackTrace();
        }
    }

    public void sendSecondData() {
        NetManager.getDOS((short) 1042);
        NetManager.getInstance().addPacket1();
    }

    public void sendSecondDataIn() {
        NetManager.getDOS((short) 10756);
        NetManager.getInstance().addPacket();
    }

    public void sendDeal(byte _type, int _dealID) {
        DebugFrame.getInstance().logIn("报文->交易|1.请求、5.确定、6.取消、8.正忙->" + _type + "  交易ID(1：交易对象ID)：" + _type);
        try {
            DataOutputStream dos = NetManager.getDOS((short) 23811);
            dos.writeByte(_type);
            dos.writeInt(_dealID);
            NetManager.getInstance().addPacket();
        } catch (IOException var4) {
            var4.printStackTrace();
        }
    }

    public void sendLockDeal() {
        DataOutputStream dos = NetManager.getDOS((short) 23811);
        try {
            dos.writeByte(9);
            dos.writeInt(Param.getInstance().intDealID);
            NetManager.getInstance().addPacket();
        } catch (IOException var3) {
            var3.printStackTrace();
        }
    }

    public void sendDealBegPack(int _dealID, byte _goodsType) {
        try {
            DataOutputStream dos = NetManager.getDOS((short) 23811);
            dos.writeByte(3);
            dos.writeInt(_dealID);
            dos.writeByte(_goodsType);
            NetManager.getInstance().addPacket();
        } catch (IOException var4) {
            var4.printStackTrace();
        }
    }

    public void sendDealGoods(byte _Goodstype, int _goodsID, short _index, short _num) {
        try {
            DataOutputStream dos = NetManager.getDOS((short) 23811);
            dos.writeByte(4);
            dos.writeInt(Param.getInstance().intDealID);
            dos.writeByte(_Goodstype);
            dos.writeInt(_goodsID);
            dos.writeShort(_index);
            dos.writeShort(_num);
            NetManager.getInstance().addPacket();
        } catch (IOException var6) {
            var6.printStackTrace();
        }
    }

    public void sendCancelDealGoods(int _goodsID, short _index) {
        DataOutputStream dos = NetManager.getDOS((short) 23811);
        try {
            dos.writeByte(11);
            dos.writeInt(Param.getInstance().intDealID);
            dos.writeShort(_index);
            dos.writeInt(_goodsID);
            NetManager.getInstance().addPacket();
        } catch (IOException var5) {
            var5.printStackTrace();
        }
    }

    public void sendDealGold(int _gold) {
        try {
            DataOutputStream dos = NetManager.getDOS((short) 23811);
            dos.writeByte(2);
            dos.writeInt(Param.getInstance().intDealID);
            dos.writeInt(_gold);
            NetManager.getInstance().addPacket();
        } catch (IOException var3) {
            var3.printStackTrace();
        }
    }

    public void sendNpcConsortia(int _npcId, byte step, int _optionId, String _name) {
        GameUI.getInstance().intSendMenuId = _optionId;
        try {
            DataOutputStream dos = NetManager.getDOS((short) 11521);
            dos.writeInt(_npcId);
            dos.writeByte(step);
            dos.writeInt(_optionId);
            dos.writeUTF(_name);
            NetManager.getInstance().addPacket();
        } catch (IOException var6) {
            var6.printStackTrace();
        }
    }

    public void sendConsortiaAdd(String _name) {
        try {
            DataOutputStream dos = NetManager.getDOS((short) 2561);
            dos.writeByte(2);
            dos.writeUTF(_name);
            NetManager.getInstance().addPacket();
        } catch (IOException var3) {
            var3.printStackTrace();
        }
    }

    public void sendConsortia(byte _type, byte _index, int _id) {
        try {
            DataOutputStream dos = NetManager.getDOS((short) 2561);
            dos.writeByte(_type);
            switch (_type) {
                case 1:
                    ORPMe.ME.shtCNowNum = -1;
                    dos.writeByte(_index);
                case 2:
                default:
                    break;
                case 3:
                    dos.writeInt(_id);
                    break;
                case 4:
                    dos.writeByte(_index);
                    dos.writeInt(_id);
            }
            NetManager.getInstance().addPacket();
        } catch (IOException var5) {
            var5.printStackTrace();
        }
    }

    /** Bang hoi mo rong (may chu Long Tinh): 1 danh sach/tim, 2 xin vao, 3 lap bang, 4 bang chien. */
    public void sendGuildExt(byte _op, String _text, int _id) {
        try {
            DataOutputStream dos = NetManager.getDOS((short) 32257);
            dos.writeByte(_op);
            if (_op == 1 || _op == 3) {
                dos.writeUTF(_text == null ? "" : _text);
            } else if (_op == 2) {
                dos.writeInt(_id);
            }
            NetManager.getInstance().addPacket();
        } catch (IOException var5) {
            var5.printStackTrace();
        }
    }

    /** Luc chien + thuoc tinh (may chu Long Tinh): op 40 id doi tuong (0 = minh), 41 ten, 42 user id. */
    public void sendPowerView(byte _op, int _id, String _name) {
        try {
            DataOutputStream dos = NetManager.getDOS((short) 32257);
            dos.writeByte(_op);
            if (_op == 41) {
                dos.writeUTF(_name == null ? "" : _name);
            } else {
                dos.writeInt(_id);
            }
            NetManager.getInstance().addPacket();
        } catch (IOException var5) {
            var5.printStackTrace();
        }
    }

    public void sendGuildExtText(byte _op, String _text) {
        try {
            DataOutputStream dos = NetManager.getDOS((short) 32257);
            dos.writeByte(_op);
            dos.writeUTF(_text == null ? "" : _text);
            NetManager.getInstance().addPacket();
        } catch (IOException var4) {
            var4.printStackTrace();
        }
    }

    public void sendConsortiaInvite(byte _type) {
        try {
            DataOutputStream dos = NetManager.getDOS((short) 2561);
            dos.writeByte(6);
            dos.writeByte(_type);
            dos.writeInt(Param.getInstance().intGuildRoleId);
            dos.writeInt(Param.getInstance().intConsortiaId);
            NetManager.getInstance().addPacket();
        } catch (IOException var3) {
            var3.printStackTrace();
        }
    }

    public void sendMailList() {
        NetManager.getDOS((short) 23814);
        NetManager.getInstance().addPacket();
    }

    public void sendMailNew(String _name, String _title, String _content) {
        try {
            DataOutputStream dos = NetManager.getDOS((short) 23815);
            dos.writeUTF(_name);
            dos.writeUTF(_title);
            dos.writeUTF(_content);
            NetManager.getInstance().addPacket();
        } catch (IOException var5) {
            var5.printStackTrace();
        }
    }

    public void sendMailRenovate(byte _type, int _id) {
        try {
            DataOutputStream dos = NetManager.getDOS((short) 23816);
            dos.writeByte(_type);
            dos.writeInt(_id);
            NetManager.getInstance().addPacket();
        } catch (IOException var4) {
            var4.printStackTrace();
        }
    }

    /** Kiem tra nguoi choi o ban do bat ky (server longtinh.view, 0x7f01): tra ve hinh nhan vat 0x7f02 + do 7442. */
    public void sendViewAny(int _id, String _name) {
        try {
            DataOutputStream dos = NetManager.getDOS((short) 0x7f01);
            dos.writeInt(_id);
            dos.writeUTF(_name == null ? "" : _name);
            NetManager.getInstance().addPacket();
        } catch (IOException var3) {
            var3.printStackTrace();
        }
    }

    public void sendRoleEQUIP(int _id) {
        try {
            DataOutputStream dos = NetManager.getDOS((short) 7441);
            dos.writeInt(_id);
            NetManager.getInstance().addPacket();
        } catch (IOException var3) {
            var3.printStackTrace();
        }
    }

    public void sendHailFellow(byte _option, byte _type, String _name) {
        try {
            DataOutputStream dos = NetManager.getDOS((short) 24321);
            dos.writeByte(_option);
            dos.writeByte(_type);
            if (_option != 1) {
                dos.writeUTF(_name);
            }
            NetManager.getInstance().addPacket();
        } catch (IOException var5) {
            var5.printStackTrace();
        }
    }

    public void sendOperateEpurate(byte _type, int _id) {
        try {
            DataOutputStream dos = NetManager.getDOS((short) 23555);
            dos.writeByte(_type);
            if (_type == 1 || _type == 2) {
                dos.writeInt(_id);
            }
            NetManager.getInstance().addPacket();
        } catch (IOException var4) {
            var4.printStackTrace();
        }
    }

    public void sendGetTradeList(byte _type, int _Skillid, byte _manuftype, int _equipid) {
        try {
            DataOutputStream dos = NetManager.getDOS((short) 24065);
            dos.writeByte(_type);
            if (_type == 1) {
                dos.writeByte(_Skillid);
            }
            if (_type == 2) {
                dos.writeByte(_Skillid);
            }
            if (_type == 3) {
                dos.writeInt(_equipid);
            }
            NetManager.getInstance().addPacket();
        } catch (IOException var6) {
            var6.printStackTrace();
        }
    }

    public void sendSelectGoods(short _goodsId, byte _type) {
        try {
            DataOutputStream dos = NetManager.getDOS((short) 7446);
            dos.writeShort(_goodsId);
            dos.writeByte(_type);
            NetManager.getInstance().addPacket();
        } catch (IOException var4) {
            var4.printStackTrace();
        }
    }

    public void sendPlayerPk(int _goodsId, byte _type) {
        try {
            DataOutputStream dos = NetManager.getDOS((short) 24833);
            dos.writeByte(_type);
            dos.writeInt(_goodsId);
            NetManager.getInstance().addPacket();
        } catch (IOException var4) {
            var4.printStackTrace();
        }
    }

    public void sendFBCD() {
        NetManager.getDOS((short) 10497);
        NetManager.getInstance().addPacket();
    }

    public void sendUpdatePacket(byte iperation, byte _Id) {
        try {
            DataOutputStream dos = NetManager.getDOS((short) 7447);
            dos.writeByte(iperation);
            dos.writeByte(_Id);
            NetManager.getInstance().addPacket();
        } catch (IOException var4) {
            var4.printStackTrace();
        }
    }

    public void sendTeach(byte _type) {
        try {
            DataOutputStream dos = NetManager.getDOS((short) 11777);
            dos.writeByte(_type);
            NetManager.getInstance().addPacket1();
        } catch (IOException var3) {
            var3.printStackTrace();
        }
    }

    public void sendStrengthen(byte _propID, byte operate, int jewelID, byte holeID) {
        try {
            DataOutputStream dos = NetManager.getDOS((short) 7456);
            dos.writeByte(_propID);
            dos.writeByte(operate);
            if (operate == 1) {
                dos.writeInt(jewelID);
                dos.writeByte(holeID);
            }
            if (operate == 2) {
                dos.writeByte(holeID);
            }
            if (operate == 3) {
                dos.writeInt(jewelID);
                dos.writeByte(holeID);
            }
            NetManager.getInstance().addPacket();
        } catch (IOException var6) {
            var6.printStackTrace();
        }
    }

    public void sendTimeAaking() {
        try {
            DataOutputStream dos = NetManager.getDOS((short) 7577);
            byte _time = 0;
            dos.writeByte(_time);
            NetManager.getInstance().addPacket();
        } catch (IOException var3) {
            var3.printStackTrace();
        }
    }

    public void sendClarion(String _str) {
        try {
            DataOutputStream dos = NetManager.getDOS((short) 7460);
            dos.writeByte(FormDes.getInstance().bytClarionPlace);
            dos.writeUTF(_str);
            NetManager.getInstance().addPacket();
        } catch (IOException var3) {
            var3.printStackTrace();
        }
    }

    public void sendCoordinate() {
        try {
            DataOutputStream dos = NetManager.getDOS((short) 7461);
            dos.writeByte(Param.getInstance().bytCrystalType);
            dos.writeByte(Param.getInstance().bytCrystalPlace);
            NetManager.getInstance().addPacket();
        } catch (IOException var2) {
            var2.printStackTrace();
        }
    }

    public void sendPetHandle(byte _opetation, int _petid) {
        try {
            DataOutputStream dos = NetManager.getDOS((short) 14849);
            dos.writeByte(_opetation);
            if (_opetation != 1 && _opetation != 8 && _opetation != 10 && _opetation != 11) {
                dos.writeInt(_petid);
                DebugFrame.getInstance().logIn("sendPetHandle 为空:" + _petid);
            } else {
                dos.writeInt(0);
            }
            if (_opetation == 5) {
                dos.writeByte(0);
            }
            if (_opetation == 9) {
                dos.writeShort(Macro.pet_x);
                dos.writeShort(Macro.pet_y);
                dos.writeShort(0);
                DebugFrame.getInstance().logIn("sendPetHandle pet_x:" + Macro.pet_x);
                DebugFrame.getInstance().logIn("sendPetHandle pet_y:" + Macro.pet_y);
            }
            NetManager.getInstance().addPacket();
        } catch (IOException var4) {
            var4.printStackTrace();
        }
    }

    public void sendPetRename(int _petid, String _name) {
        try {
            DataOutputStream dos = NetManager.getDOS((short) 14853);
            dos.writeInt(_petid);
            dos.writeUTF(_name);
            NetManager.getInstance().addPacket();
        } catch (IOException var4) {
            var4.printStackTrace();
        }
    }

    public void sendPetDeal(int _buyroleid, int _sellroleid, int _petid) {
        try {
            DataOutputStream dos = NetManager.getDOS((short) 14855);
            dos.writeInt(_buyroleid);
            dos.writeInt(_sellroleid);
            dos.writeInt(_petid);
            NetManager.getInstance().addPacket();
        } catch (IOException var5) {
            var5.printStackTrace();
        }
    }

    public void sendPetFeeding(int _petid, int _value) {
        try {
            DataOutputStream dos = NetManager.getDOS((short) 14859);
            dos.writeInt(_petid);
            dos.writeInt(_value);
            NetManager.getInstance().addPacket();
        } catch (IOException var4) {
            var4.printStackTrace();
        }
    }

    public void sendPetExperience(int _petid, byte _type) {
        try {
            DataOutputStream dos = NetManager.getDOS((short) 14857);
            dos.writeInt(_petid);
            dos.writeByte(_type);
            NetManager.getInstance().addPacket();
        } catch (IOException var4) {
            var4.printStackTrace();
        }
    }

    public void sendPetPoint(int _petid, byte _slot, int _points) {
        try {
            DataOutputStream dos = NetManager.getDOS((short) 14862);
            dos.writeInt(_petid);
            dos.writeByte(_slot);
            dos.writeInt(_points);
            NetManager.getInstance().addPacket();
        } catch (IOException var5) {
            var5.printStackTrace();
        }
    }

    public void sendPetHandle_Set() {
        try {
            DataOutputStream dos = NetManager.getDOS((short) 14849);
            dos.writeByte(5);
            dos.writeByte((byte) (Param.getInstance().bytPetSaleType + 1));
            NetManager.getInstance().addPacket();
        } catch (IOException var2) {
            var2.printStackTrace();
        }
    }

    public void sendPetHandle_Sale(byte _type) {
        try {
            DataOutputStream dos = NetManager.getDOS((short) 14849);
            dos.writeByte(_type);
            NetManager.getInstance().addPacket();
        } catch (IOException var3) {
            var3.printStackTrace();
        }
    }

    public void sendPetPack(byte _operation, int _petID, byte _gridIndex, int _equipID) {
        try {
            DataOutputStream dos = NetManager.getDOS((short) 7463);
            dos.writeByte(_operation);
            if (_operation == 2 || _operation == 3 || _operation == 4) {
                dos.writeInt(_petID);
                dos.writeByte(_gridIndex);
                dos.writeInt(_equipID);
            }
            if (_operation == 6) {
                dos.writeByte(_gridIndex);
                dos.writeInt(_equipID);
            }
            NetManager.getInstance().addPacket();
        } catch (IOException var6) {
            var6.printStackTrace();
        }
    }

    public void sendPetProp(int petid) {
        try {
            DataOutputStream dos = NetManager.getDOS((short) 14861);
            dos.writeInt(petid);
            NetManager.getInstance().addPacket();
        } catch (IOException var3) {
            var3.printStackTrace();
        }
    }

    public void sendPetSkill(int petid) {
        try {
            DataOutputStream dos = NetManager.getDOS((short) 14863);
            dos.writeInt(petid);
            NetManager.getInstance().addPacket();
        } catch (IOException var3) {
            var3.printStackTrace();
        }
    }

    public void sendPetUseSkill(int petid, int skillid, byte type, int hitid, byte face) {
        try {
            DataOutputStream dos = NetManager.getDOS((short) 14863);
            dos.writeInt(petid);
            dos.writeInt(skillid);
            dos.writeByte(type);
            dos.writeInt(hitid);
            dos.writeByte(face);
            NetManager.getInstance().addPacket();
        } catch (IOException var7) {
            var7.printStackTrace();
        }
    }

    public void sendShop_OpenBag(byte _type) {
        MenuUI.getInstance().lastPersonalShopPersonalPackageTabIndex = _type - 1;
        if (MenuUI.getInstance().lastPersonalShopPersonalPackageTabIndex != 0) {
            MenuUI.getInstance().personalShopPersonalPackageTabIndexLoad = false;
        } else {
            MenuUI.getInstance().personalShopPersonalPackageTabIndexLoad = true;
        }
        DebugFrame.getInstance().logIn("sendShop_OpenBag Tin nhắn -> Mở ba lô: _type = " + _type);
        try {
            DataOutputStream dos = NetManager.getDOS((short) 11265);
            dos.writeByte(2);
            dos.writeByte(_type);
            NetManager.getInstance().addPacket();
        } catch (IOException var3) {
            var3.printStackTrace();
        }
    }

    public void sendShop_DelProp(byte _place, int _id) {
        try {
            DataOutputStream dos = NetManager.getDOS((short) 11265);
            dos.writeByte(3);
            dos.writeByte(_place);
            NetManager.getInstance().addPacket();
        } catch (IOException var4) {
            var4.printStackTrace();
        }
    }

    public void sendShop_AmendMoney(byte _place, int _id, int _money) {
        try {
            DataOutputStream dos = NetManager.getDOS((short) 11265);
            dos.writeByte(4);
            dos.writeByte(_place);
            dos.writeInt(_money);
            NetManager.getInstance().addPacket();
        } catch (IOException var5) {
            var5.printStackTrace();
        }
    }

    public void sendShopHandle(byte _type) {
        try {
            DataOutputStream dos = NetManager.getDOS((short) 11265);
            dos.writeByte(_type);
            NetManager.getInstance().addPacket();
        } catch (IOException var3) {
            var3.printStackTrace();
        }
    }

    public void sendShopOpen() {
        try {
            MenuUI.getInstance().personalShopPersonalPackageTabIndexLoad = true;
            DataOutputStream dos = NetManager.getDOS((short) 11265);
            dos.writeByte(7);
            dos.writeInt(Param.getInstance().oSelectRole.intUserId);
            NetManager.getInstance().addPacket();
        } catch (IOException var2) {
            var2.printStackTrace();
        }
    }

    public void sendShopBuy(byte _place, int _id) {
        try {
            DataOutputStream dos = NetManager.getDOS((short) 11265);
            dos.writeByte(8);
            dos.writeInt(Param.getInstance().oSelectRole.intUserId);
            dos.writeByte(_place);
            dos.writeInt(_id);
            NetManager.getInstance().addPacket();
        } catch (IOException var4) {
            var4.printStackTrace();
        }
    }

    public void sendAddShopProp() {
        try {
            DataOutputStream dos = NetManager.getDOS((short) 11265);
            dos.writeByte(5);
            String _name = "";
            if (MenuUI.getInstance().strShopName.equals("")) {
                _name = ORPMe.ME.strNickName + " Cửa Hàng";
            } else {
                _name = MenuUI.getInstance().strShopName;
            }
            dos.writeUTF(_name);
            dos.writeByte(MenuUI.getInstance().bytAddShopNumber);
            Enumeration _e = Param.getInstance().hShopPackage.elements();
            while (_e.hasMoreElements()) {
                PackageObject _po = (PackageObject) _e.nextElement();
                if (_po.blnUse) {
                    dos.writeByte(_po.bytKey);
                    dos.writeByte(_po.bytBagPlace);
                    dos.writeInt(_po.intId);
                    dos.writeByte(_po.shtPOnum);
                    dos.writeByte(_po.intPOindex);
                    dos.writeInt(_po.intPaiMaiPrice);
                }
            }
            NetManager.getInstance().addPacket();
        } catch (IOException var5) {
            var5.printStackTrace();
        }
    }

    public void sendShiTu_Option(byte _type, int _id) {
        try {
            DataOutputStream dos = NetManager.getDOS((short) 11297);
            dos.writeByte(_type);
            if (_type == 4 || _type == 3) {
                dos.writeInt(_id);
            }
            NetManager.getInstance().addPacket();
        } catch (IOException var4) {
            var4.printStackTrace();
        }
    }

    public void sendShiTu(byte _type, int _id) {
        try {
            DataOutputStream dos = NetManager.getDOS((short) 11298);
            dos.writeByte(_type);
            dos.writeInt(_id);
            NetManager.getInstance().addPacket();
        } catch (IOException var4) {
            var4.printStackTrace();
        }
    }

    /** Doi nhan vat: may chu dang nhap (LoginGateway) khong co goi 630 "tai lai", nen dang nhap lai
     *  bang tai khoan da luu; khi nhan 735 se tu chon lai may chu cu -> danh sach nhan vat (750). */
    public static boolean reloadPending;

    public void sendReloadLand() {
        String user = Rms.strRmsName, pass = Rms.strRmsPassword;
        if (user != null && user.length() > 0 && pass != null) {
            reloadPending = true;
            this.sendLand(user, pass, (byte) 2);
            return;
        }
        try {
            DataOutputStream dos = NetManager.getDOS((short) 630);
            dos.writeInt(Macro.RELOAD_ROLE_ID);
            dos.writeShort(Macro.RELOAD_Server_ID);
            dos.writeUTF(Rms.strRmsName);
            dos.writeUTF(Macro.VERSION);
            NetManager.getInstance().addPacket1();
        } catch (IOException var2) {
            var2.printStackTrace();
        }
    }

    public void sendReload() {
        NetManager.getDOS((short) 1041);
        NetManager.getInstance().addPacket1();
    }

    public void sendFee_See(byte _type, String _stime, String _etime) {
    }

    public void sendMallSerial(int price, String swcode, String mobileUserid, int publisher) {
        DataOutputStream dos = NetManager.getDOS((short) 15110);
        NetManager.getInstance().addPacket();
    }

    public void sendMallOtherSerial(int price, String forName, String swcode, String mobileUserid, int publisher) {
        try {
            DataOutputStream dos = NetManager.getDOS((short) 15111);
            dos.writeUTF(forName);
            NetManager.getInstance().addPacket();
        } catch (IOException var7) {
            var7.printStackTrace();
        }
    }

    public void sendMallSee(byte type) {
        try {
            DataOutputStream dos = NetManager.getDOS((short) 15123);
            dos.writeByte(type);
            NetManager.getInstance().addPacket();
        } catch (IOException var3) {
            var3.printStackTrace();
        }
    }

    public void sendMallRecharge(byte id, String transID, String mid, int userID, int accountID, String numNO, String numPwd) {
        try {
            DataOutputStream dos = NetManager.getDOS((short) 15120);
            dos.writeByte(id);
            dos.writeUTF(transID);
            dos.writeUTF(mid);
            dos.writeInt(userID);
            dos.writeInt(accountID);
            dos.writeInt(1);
            dos.writeUTF("10.0.0.172");
            dos.writeUTF(numNO);
            dos.writeUTF(numPwd);
            NetManager.getInstance().addPacket();
        } catch (IOException var9) {
            var9.printStackTrace();
        }
    }

    public void sendShop_List(short _type) {
        try {
            DataOutputStream dos = NetManager.getDOS((short) 15109);
            dos.writeByte(1);
            dos.writeShort(_type);
            NetManager.getInstance().addPacket();
        } catch (IOException var3) {
            var3.printStackTrace();
        }
    }

    public void sendRechargeList() {
        DataOutputStream dos = NetManager.getDOS((short) 15126);
        NetManager.getInstance().addPacket();
    }

    public void sendShop_Buy(int _id, byte _num) {
        try {
            DataOutputStream dos = NetManager.getDOS((short) 15109);
            dos.writeByte(2);
            dos.writeInt(_id);
            dos.writeByte(_num);
            NetManager.getInstance().addPacket();
        } catch (IOException var4) {
            var4.printStackTrace();
        }
    }

    public void sendGM_CHAT(String _name, String _content) {
        try {
            DataOutputStream dos = NetManager.getDOS((short) 15362);
            dos.writeUTF(_name);
            dos.writeInt(Param.getInstance().intGMSessionID);
            dos.writeInt(Param.getInstance().intGMQuestionID);
            dos.writeUTF(_content);
            NetManager.getInstance().addPacket();
        } catch (IOException var4) {
            var4.printStackTrace();
        }
    }

    public void sendGM(byte _title, String _content) {
        try {
            DataOutputStream dos = NetManager.getDOS((short) 15364);
            dos.writeByte(_title);
            dos.writeUTF(_content);
            NetManager.getInstance().addPacket();
        } catch (IOException var4) {
            var4.printStackTrace();
        }
    }

    public void snedGmAppraise(byte _type) {
        try {
            DataOutputStream dos = NetManager.getDOS((short) 15363);
            dos.writeInt(Param.getInstance().intGMSessionID);
            dos.writeByte(_type);
            NetManager.getInstance().addPacket();
        } catch (IOException var3) {
            var3.printStackTrace();
        }
    }

    public void sendSeeChatProp(int _id) {
        try {
            DataOutputStream dos = NetManager.getDOS((short) 7462);
            dos.writeInt(_id);
            NetManager.getInstance().addPacket();
        } catch (IOException var3) {
            var3.printStackTrace();
        }
    }

    public void sendSearchTaskList() {
        NetManager.getDOS((short) 3843);
        NetManager.getInstance().addPacket();
    }

    public void sendTaskCarry_oknpc(byte _type, int _taskid) {
        try {
            DataOutputStream dos = NetManager.getDOS((short) 3842);
            dos.writeByte(_type);
            dos.writeInt(_taskid);
            NetManager.getInstance().addPacket();
        } catch (IOException var4) {
            var4.printStackTrace();
        }
    }

    public void sendTaskCarry_target(int _taskid, int _targetid) {
        try {
            DataOutputStream dos = NetManager.getDOS((short) 3842);
            dos.writeByte(2);
            dos.writeInt(_taskid);
            dos.writeInt(_targetid);
            NetManager.getInstance().addPacket();
        } catch (IOException var4) {
            var4.printStackTrace();
        }
    }

    public void sendOroleName(String name) {
        try {
            DataOutputStream dos = NetManager.getDOS((short) 7682);
            dos.writeUTF(name);
            NetManager.getInstance().addPacket();
        } catch (IOException var3) {
            var3.printStackTrace();
        }
    }

    public void sendMarry(int userId, int askId, byte type, byte answer) {
        try {
            DataOutputStream dos = NetManager.getDOS((short) 11526);
            dos.writeInt(userId);
            dos.writeInt(askId);
            dos.writeByte(type);
            dos.writeByte(answer);
            NetManager.getInstance().addPacket();
        } catch (IOException var6) {
            var6.printStackTrace();
        }
    }

    public void sendSkillUp(int type, int skillId) {
        try {
            DataOutputStream dos = NetManager.getDOS((short) 3603);
            dos.writeByte((byte) type);
            dos.writeInt(skillId);
            NetManager.getInstance().addPacket();
        } catch (IOException var4) {
            var4.printStackTrace();
        }
    }

    public void sendCopyModelState(short mapID, short _mapx, short _mapy, byte _copemodel) {
        try {
            DataOutputStream dos = NetManager.getDOS((short) 10498);
            dos.writeShort(mapID);
            dos.writeShort(_mapx);
            dos.writeShort(_mapy);
            dos.writeByte(_copemodel);
            NetManager.getInstance().addPacket();
        } catch (IOException var6) {
            var6.printStackTrace();
        }
    }

    public void sendDealAsk(int roleID, int playID, byte result) {
        try {
            DataOutputStream dos = NetManager.getDOS((short) 23830);
            dos.writeInt(roleID);
            dos.writeInt(playID);
            dos.writeByte(result);
            NetManager.getInstance().addPacket();
        } catch (IOException var5) {
            var5.printStackTrace();
        }
    }

    public void sendAskPartner(byte _type) {
        try {
            DataOutputStream dos = NetManager.getDOS((short) 23041);
            dos.writeByte(_type);
            NetManager.getInstance().addPacket();
        } catch (IOException var3) {
            var3.printStackTrace();
        }
    }

    public void sendDddPartner(byte _type, String _lovename) {
        try {
            DataOutputStream dos = NetManager.getDOS((short) 11528);
            dos.writeByte(_type);
            dos.writeUTF(_lovename);
            NetManager.getInstance().addPacket();
        } catch (IOException var4) {
            var4.printStackTrace();
        }
    }

    public void sendIfBuyDivorce(byte _typeBuy, byte _answer) {
        try {
            DataOutputStream dos = NetManager.getDOS((short) 11529);
            dos.writeByte(_typeBuy);
            dos.writeByte(_answer);
            NetManager.getInstance().addPacket();
        } catch (IOException var4) {
            var4.printStackTrace();
        }
    }

    public void sendPartnerAnswer(int _copyID, short _weddingID, byte _type) {
        try {
            DataOutputStream dos = NetManager.getDOS((short) 11527);
            dos.writeInt(_copyID);
            dos.writeShort(_weddingID);
            dos.writeByte(_type);
            NetManager.getInstance().addPacket();
        } catch (IOException var5) {
            var5.printStackTrace();
        }
    }

    public void sendFeeMessage() {
        try {
            DataOutputStream dos = NetManager.getDOS((short) 3846);
            dos.writeInt(Param.Fee_Serial_Id);
            NetManager.getInstance().addPacket();
        } catch (Exception var2) {
            var2.printStackTrace();
        }
    }

    public void sendAcceptFeeMessage() {
        try {
            DataOutputStream dos = NetManager.getDOS((short) 3845);
            dos.writeInt(Param.Fee_Serial_Id);
            dos.writeUTF(Macro.VERSION);
            dos.writeUTF(Param.chinaMobileUserID);
            NetManager.getInstance().addPacket();
        } catch (Exception var2) {
            var2.printStackTrace();
        }
    }

    public void sendAcceptFeeMessage_Double_Check() {
        try {
            DataOutputStream dos = NetManager.getDOS((short) 3844);
            dos.writeInt(Param.Fee_Serial_Id);
            dos.writeByte(Param.Task_Fee_Type);
            dos.writeUTF(Param.Fee_Trans_Id);
            if (Param.Task_Fee_Type == 2) {
                dos.writeUTF(Param.Fee_Proxy_pCode);
                dos.writeByte(Param.Fee_Proxy_ID);
                dos.writeUTF(Param.chinaMobileUserID);
            }
            NetManager.getInstance().addPacket();
        } catch (Exception var2) {
            var2.printStackTrace();
        }
    }

    public void sendCancelAcceptFeeMessage() {
        try {
            DataOutputStream dos = NetManager.getDOS((short) 3847);
            dos.writeInt(Param.Fee_Serial_Id);
            NetManager.getInstance().addPacket();
        } catch (Exception var2) {
            var2.printStackTrace();
        }
    }

    public void sendCancelAcceptFeeMessage_Double_Check() {
        try {
            DataOutputStream dos = NetManager.getDOS((short) 3848);
            dos.writeInt(Param.Fee_Serial_Id);
            NetManager.getInstance().addPacket();
        } catch (Exception var2) {
            var2.printStackTrace();
        }
    }

    public void sendRankList(byte _type, byte _menuLevel, byte _menuID, byte _secondMenuID, byte _thirdMenuID) {
        try {
            DataOutputStream dos = NetManager.getDOS((short) 23833);
            dos.writeByte(_type);
            if (_type == 1) {
                dos.writeByte(_menuLevel);
                dos.writeByte(_menuID);
                if (_menuLevel == 3) {
                    dos.writeByte(_secondMenuID);
                    dos.writeByte(_thirdMenuID);
                }
            }
            NetManager.getInstance().addPacket();
        } catch (Exception var7) {
            var7.printStackTrace();
        }
    }

    public void sendHokAnswer(byte _answer) {
        try {
            DataOutputStream dos = NetManager.getDOS(Param.Msg_Hok_Command_Id);
            dos.writeByte(_answer);
            NetManager.getInstance().addPacket();
        } catch (Exception var3) {
            var3.printStackTrace();
        }
    }

    public void sendBindingPhone(String _accound, String _password, String _phoneNumber) {
        try {
            DataOutputStream dos = NetManager.getDOS((short) 665);
            dos.writeUTF(_accound);
            dos.writeUTF(_password);
            dos.writeUTF(_phoneNumber);
            NetManager.getInstance().addPacket();
        } catch (Exception var5) {
            var5.printStackTrace();
        }
    }

    public void sendRetrievePassword(String _accound) {
        try {
            DataOutputStream dos = NetManager.getDOS((short) 666);
            dos.writeUTF(_accound);
            NetManager.getInstance().addPacket();
        } catch (Exception var3) {
            var3.printStackTrace();
        }
    }

    public void sendSevriseList() {
        try {
            DataOutputStream dos = NetManager.getDOS((short) 617);
            NetManager.getInstance().addPacket();
        } catch (Exception var2) {
            var2.printStackTrace();
        }
    }

    public void sendQuickRegister() {
        try {
            DataOutputStream dos = NetManager.getDOS((short) 667);
            dos.writeUTF(Macro.VERSION);
            dos.writeInt(1);
            dos.writeUTF(String.valueOf(Macro.CLIVER));
            NetManager.getInstance().addPacket();
        } catch (Exception var2) {
            var2.printStackTrace();
        }
    }

    public void sendNotice(byte _type) {
        try {
            DataOutputStream dos = NetManager.getDOS((short) 23843);
            dos.writeByte(_type);
            NetManager.getInstance().addPacket();
        } catch (Exception var3) {
            var3.printStackTrace();
        }
    }

    public void sendNoticeContent(int _id) {
        try {
            DataOutputStream dos = NetManager.getDOS((short) 23844);
            dos.writeInt(_id);
            NetManager.getInstance().addPacket();
        } catch (Exception var3) {
            var3.printStackTrace();
        }
    }

    public void sendOffLine() {
        try {
            DataOutputStream dos = NetManager.getDOS((short) 23847);
            NetManager.getInstance().addPacket();
        } catch (Exception var2) {
            var2.printStackTrace();
        }
    }

    public void sendLoadingTips() {
        try {
            DataOutputStream dos = NetManager.getDOS((short) 668);
            NetManager.getInstance().addPacket();
        } catch (Exception var2) {
            var2.printStackTrace();
        }
    }
}