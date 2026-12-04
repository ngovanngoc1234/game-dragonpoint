package network;
import base.Param;
import face.GameUI;
import java.io.ByteArrayInputStream;
import java.io.DataInputStream;
import java.io.IOException;
import java.util.Hashtable;
import means.DebugFrame;
import model.MenuObject;
public class FakeServer {
  private static FakeServer fakeServerInstance;
  static Hashtable htNpcData = new Hashtable(1);
  private FakeServer() {}
  public static FakeServer getInstance() {
    if (fakeServerInstance == null) {
      fakeServerInstance = new FakeServer();
    }
    return fakeServerInstance;
  }
  public void npcMenu(DataInputStream dis) throws IOException {
    try {
      int npcDataNum = dis.available();
      byte[] npcdata = new byte[npcDataNum];
      dis.read(npcdata);
      DataInputStream disTmp = new DataInputStream(new ByteArrayInputStream(npcdata));
      int _npcId = disTmp.readInt();
      int _menuID = disTmp.readInt();
      byte _step = disTmp.readByte();
      byte _type = disTmp.readByte();
      DebugFrame.getInstance().logIn("模拟与NPC:" + _npcId + "发生交互,弹出框类型:" + _type + "  层次：" + _step + "  编号：" + _menuID);
      this.pushNpcData(_npcId, _menuID, _step, _type, npcdata);
      if (_type == 1) {
        byte _num = disTmp.readByte();
        if (_num != 0) {
          String[] _str = new String[_num];
          int[] _int = new int[_num];
          short[] _icon = new short[_num];
          for (byte i = 0; i < _num; ++i) {
            _int[i] = disTmp.readInt();
            _icon[i] = disTmp.readShort();
            _str[i] = disTmp.readUTF();
            byte _nextMenuNum = disTmp.readByte();
            if (_nextMenuNum > 0) {
              for (byte l = 0; l < _nextMenuNum; ++l) {
                byte _nextMenutype = disTmp.readByte();
                NetParse.getInstance().readMenuListData(disTmp, _nextMenutype, (MenuObject) null, true);
              }
            }
            if (getInstance().isOperationTask(_int[i])) {
              NetSend.getInstance().sendNpcOneOption(_npcId, _step, _int[i], false);
            }
          }
        }
        if (Param.getInstance().oSelectNpc != null && GameUI.getInstance().checkNpcMenuUi(_npcId, _menuID)) {
          NetSend.getInstance().sendNpcOptionFake(_npcId);
        }
      } else if (_type == 12 && Param.getInstance().oSelectNpc != null && GameUI.getInstance().checkNpcMenuUi(_npcId, _menuID)) {
        NetSend.getInstance().sendNpcOneOptionFake(_npcId, _step, _menuID);
      }
    } catch(Exception var18) {
      var18.printStackTrace();
    }
  }
  private void pushNpcData(int _npcId, int _menuID, byte _step, byte _type, byte[] data) {
    Integer npcIdKey = new Integer(_npcId);
    String encode = this.getNpcDataEncode(_npcId, _menuID, _step);
    Hashtable subNpcData = null;
    if (htNpcData.containsKey(npcIdKey)) {
      subNpcData = (Hashtable) htNpcData.get(npcIdKey);
    } else {
      subNpcData = new Hashtable(1);
      htNpcData.put(npcIdKey, subNpcData);
    }
    subNpcData.put(encode, data);
  }
  private String getNpcDataEncode(int _npcId, int _menuID, byte _step) {
    return new String(_npcId + "/" + _step + "/" + _menuID);
  }
  public DataInputStream getNpcMenuStream(int _npcId, int _menuID, byte _step) {
    Integer npcIdKey = new Integer(_npcId);
    String encode = this.getNpcDataEncode(_npcId, _menuID, _step);
    Hashtable subNpcData = null;
    DataInputStream dis = null;
    if (htNpcData.containsKey(npcIdKey)) {
      subNpcData = (Hashtable) htNpcData.get(npcIdKey);
      byte[] npcData = (byte[]) null;
      if (subNpcData.containsKey(encode)) {
        npcData = (byte[]) subNpcData.get(encode);
        dis = new DataInputStream(new ByteArrayInputStream(npcData));
      } else {
        String info = "Lỗi! Không có dữ liệu nhóm này trong bảng nhiệm vụ NPC!";
        DebugFrame.getInstance().logIn(info);
      }
    } else {
      String info = "Error!!! htNpcData中不存在该NPC数据!　NPC ID = " + _npcId;
      DebugFrame.getInstance().logIn(info);
    }
    return dis;
  }
  public void removeNpcMenuData(int npcId) {
    Integer npcIdKey = new Integer(npcId);
    String info = "与NPC交互完成，移除NPC数据!　NPC ID = " + npcId;
    DebugFrame.getInstance().logIn(info);
    if (htNpcData.containsKey(npcIdKey)) {
      htNpcData.remove(npcIdKey);
    }
  }
  public boolean isOperationTask(int menuId) {
    return menuId / 100000 == 1;
  }
  public void clean() {
    htNpcData.clear();
  }
}