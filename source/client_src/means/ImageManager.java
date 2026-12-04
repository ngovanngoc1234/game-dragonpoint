package means;

import base.Macro;
import base.Param;
import common.Common;
import face.GameUI;
import java.io.ByteArrayOutputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.Enumeration;
import java.util.Hashtable;
import javax.microedition.lcdui.Graphics;
import javax.microedition.lcdui.Image;
import javax.microedition.rms.RecordStore;
import model.ONpc;
import model.ORMonster;
import model.ORPlayer;
import model.ResPoolFactory;
import network.NetManager;

public class ImageManager {

  private static ImageManager im;
  public static Hashtable htDownloadList;
  private static final String[] RES_NAME_ALL = new String[] {
    "naked",
    "hair",
    "headwear",
    "pet",
    "equipeffect",
    "equipeffect",
    "weaponattack",
    "weaponeffect",
    "equip",
    "weapon",
    "skill",
    "npc",
    "decorate",
    "orge",
    "task",
    "building",
    "prop",
    "prop_v5",
    "sys",
    "sys_v5",
    "states",
    "ingame",
    "ui",
    "ui_v5",
    "loading",
    "logo",
    "haoquang"
  };
  public static Hashtable htRsAllImg = new Hashtable();
  private static int coutNumError = 0;
  static StringBuffer _buff = new StringBuffer();
  public static final int POOL_GLOBAL = 0;
  public static final int POOL_MENU = 1;
  public static final int POOL_LOADING = 2;
  public static final int POOL_INGAME_TEMP = 3;
  public static final int POOL_ROLE = 4;
  public static final int POOL_EQUIP = 5;
  public static final int POOL_WEAPON = 6;
  public static final int POOL_SKILL = 7;
  public static final int POOL_COUNT = 8;

  private ImageManager() {
    if (htDownloadList == null) {
      htDownloadList = new Hashtable(50);
    }
    for (int index = 0; index < RES_NAME_ALL.length; ++index) {
      String rmsName = RES_NAME_ALL[index];
      Hashtable htRes = null;
      if (!htRsAllImg.containsKey(rmsName)) {
        htRes = new Hashtable();
        htRsAllImg.put(rmsName, htRes);
      } else {
        htRes = (Hashtable) htRsAllImg.get(rmsName);
      }
      initRMList(rmsName);
    }
  }

  public static ImageManager getInstance() {
    if (im == null) {
      im = new ImageManager();
    }
    return im;
  }

  public static void addRequestRes(String strPath) {
    if (strPath != null) {
      if (htDownloadList == null) {
        htDownloadList = new Hashtable(50);
      }
      if (!htDownloadList.containsKey(strPath)) {
        if (Macro.bytGameTypeReal != 1) {
          return;
        }
        DebugFrame.getInstance().logIn("[Send]download start：" + strPath);
        sendResquetResMsg(strPath);
        htDownloadList.put(strPath, strPath);
      }
    }
  }

  private static void sendResquetResMsg(String strPath) {
    try {
      DataOutputStream dos = NetManager.getDOS((short) 23832);
      dos.writeUTF(strPath);
      dos.writeByte(Macro.CLIENTTYPE);
      NetManager.getInstance().addPacket();
    } catch(IOException var2) {
      var2.printStackTrace();
    }
  }

  public static void removeRequestRes(String strPath) {
    if (strPath != null) {
      if (htDownloadList.containsKey(strPath)) {
        htDownloadList.remove(strPath);
      }
      DebugFrame.getInstance().logIn("[Recv]download end:" + strPath);
    }
  }

  public static Hashtable getRmList(String strPath) {
    Hashtable rmList = null;
    if (htRsAllImg.containsKey(strPath)) {
      rmList = (Hashtable) htRsAllImg.get(strPath);
    }
    return rmList;
  }

  public static synchronized boolean saveResRecordStore(String strPath, byte[] buffer) {
    String rmDirName = parseResDirName(strPath);
    Hashtable htDirList = getRmList(rmDirName);
    if (rmDirName != null && htDirList != null) {
      RecordStore recordstore = null;
      try {
        recordstore = RecordStore.openRecordStore(rmDirName, true);
        if (recordstore.getSizeAvailable() > Macro.RMS_MIN_FREE_MEMORY_SIZE) {
          int curRecordId = -1;
          try {
            if (recordstore.getNumRecords() == 0) {
              curRecordId = recordstore.getNextRecordID() + 1;
            } else {
              curRecordId = recordstore.getNextRecordID();
            }
            recordstore.addRecord(buffer, 0, buffer.length);
          } catch(Exception var9) {
            String info = "Exception: saveResRecordStore: lỗi thêm tài nguyên, strRsPath" + strPath + "curRecordId:" + curRecordId;
            DebugFrame.getInstance().logIn(info);
            var9.printStackTrace();
            if (recordstore != null) {
              recordstore.closeRecordStore();
            }
            return false;
          }
          if (recordstore != null) {
            recordstore.closeRecordStore();
          }
          boolean isSuccess = saveResRecordListStore(strPath, (byte) 1, curRecordId);
          if (!isSuccess) {
            cleanRMSRecord(rmDirName, curRecordId);
          }
          return isSuccess;
        }
      } catch(Exception var10) {
        String info = "Exception: lỗi mở RMS: strRsPath" + strPath;
        DebugFrame.getInstance().logIn(info);
        var10.printStackTrace();
        try {
          if (recordstore != null) {
            recordstore.closeRecordStore();
          }
        } catch(Exception var8) {
          info = "Exception: lỗi mở/đóng RMS: strRsPath" + rmDirName;
          DebugFrame.getInstance().logIn(info);
          var8.printStackTrace();
        }
      }
      return false;
    } else {
      return false;
    }
  }

  public static String parseResDirName(String strPath) {
    String rmDirName = "";
    int rmDirIndex = strPath.indexOf("/", 1);
    if (rmDirIndex != -1) {
      rmDirName = strPath.substring(1, rmDirIndex);
    } else {
      String info = "Lỗi! Phân tích đường dẫn tài nguyên thất bại!" + strPath;
      DebugFrame.getInstance().logIn(info);
    }
    return rmDirName;
  }

  private static final Hashtable jarHasCache = new Hashtable();

  /** Chi anh giao dien dang nhap / chung (thu muc loading, logo): nhan vat, ban do giu nguyen cach nap cu. */
  private static boolean isUiPath(String p) {
    return p != null && (p.startsWith("/loading/") || p.startsWith("/logo/"));
  }

  private static boolean jarHas(String path) {
    Boolean b = (Boolean) jarHasCache.get(path);
    if (b == null) {
      boolean ok = false;
      try {
        java.io.InputStream in = ImageManager.class.getResourceAsStream(path);
        if (in != null) {
          ok = true;
          in.close();
        }
      } catch (Throwable t) {
      }
      b = ok ? Boolean.TRUE : Boolean.FALSE;
      jarHasCache.put(path, b);
    }
    return b.booleanValue();
  }

  public boolean isResNeedReLoad(String strResPath) {
    boolean isResNeedReLoad = true;
    String rmDirName = parseResDirName(strResPath);
    Hashtable htDirList = getRmList(rmDirName);
    if (htDirList != null && htDirList.containsKey(strResPath)) {
      int[] resStatusArray = (int[]) htDirList.get(strResPath);
      int resStatus = resStatusArray[0];
      int resRecordId = resStatusArray[1];
      if (resStatus == 1) {
        isResNeedReLoad = true;
      } else if (resStatus == 2) {
        isResNeedReLoad = jarHas(strResPath);   // RMS ghi "cho may chu" nhung jar co san: van nap tu jar
      }
    } else {
      isResNeedReLoad = true;
    }
    return isResNeedReLoad;
  }

  public static boolean saveResRecordListStore(String strPath, byte rmsType, int curRecordId) {
    String rmDirName = parseResDirName(strPath);
    Hashtable htDirList = getRmList(rmDirName);
    if (rmDirName != null && htDirList != null) {
      RecordStore recordstore = null;
      String info;
      try {
        recordstore = RecordStore.openRecordStore(rmDirName, true);
        try {
          if (recordstore.getSizeAvailable() > Macro.RMS_MIN_FREE_MEMORY_SIZE) {
            htDirList.put(strPath, new int[] {
              rmsType,
              curRecordId
            });
            byte[] buf = new byte[0];
            byte[] recs;
            for (Enumeration htRmListKey = htDirList.keys(); htRmListKey.hasMoreElements(); buf = recs) {
              String str = (String) htRmListKey.nextElement();
              int[] resVal = (int[]) htDirList.get(str);
              byte[] resRecordId = Common.getByteArrayFromInt(resVal[1]);
              byte[] record = str.getBytes();
              recs = new byte[buf.length + record.length + 1 + 1 + 4];
              System.arraycopy(buf, 0, recs, 0, buf.length);
              System.arraycopy(record, 0, recs, buf.length, record.length);
              recs[recs.length - 6] = 10;
              recs[recs.length - 5] = (byte) resVal[0];
              recs[recs.length - 4] = resRecordId[0];
              recs[recs.length - 3] = resRecordId[1];
              recs[recs.length - 2] = resRecordId[2];
              recs[recs.length - 1] = resRecordId[3];
            }
            if (recordstore.getNumRecords() == 0) {
              recordstore.addRecord(buf, 0, buf.length);
            } else {
              recordstore.setRecord(1, buf, 0, buf.length);
            }
            if (recordstore != null) {
              recordstore.closeRecordStore();
            }
          }
          return true;
        } catch(Exception var14) {
          htDirList.remove(strPath);
          info = "Exception: saveResRecordStore: lỗi thêm chỉ mục, strRsPath" + strPath + "curRecordId:" + curRecordId;
          DebugFrame.getInstance().logIn(info);
          if (recordstore != null) {
            recordstore.closeRecordStore();
          }
          return false;
        }
      } catch(Exception var15) {
        info = "Exception: lỗi mở RMS: rmDirName:" + rmDirName + "/strPath:" + strPath;
        DebugFrame.getInstance().logIn(info);
        var15.printStackTrace();
        try {
          if (recordstore != null) {
            recordstore.closeRecordStore();
          }
        } catch(Exception var13) {
          info = "Exception: lỗi mở/đóng RMS: rmDirName:" + rmDirName + "/strPath:" + strPath;
          DebugFrame.getInstance().logIn(info);
          var13.printStackTrace();
        }
        return false;
      }
    } else {
      return true;
    }
  }

  public static byte[] getResRecordStore(int IDRecord, String strRsPath, Hashtable vctRmList) {
    String rmDirName = parseResDirName(strRsPath);
    RecordStore recordstore = null;
    byte[] btData = (byte[]) null;
    String info;
    try {
      recordstore = RecordStore.openRecordStore(rmDirName, true);
      try {
        btData = recordstore.getRecord(IDRecord);
      } catch(Exception var10) {
        if (recordstore != null) {
          recordstore.closeRecordStore();
        }
        info = "Exception: lỗi đọc RMS, nạp lại chỉ mục vào bộ nhớ" + rmDirName;
        DebugFrame.getInstance().logIn(info);
        initRMList(rmDirName);
        return null;
      }
      recordstore.closeRecordStore();
      return btData;
    } catch(Exception var11) {
      info = "Exception: lỗi mở RMS hoặc dữ liệu hỏng: strRsPath" + rmDirName;
      DebugFrame.getInstance().logIn(info);
      var11.printStackTrace();
      try {
        if (recordstore != null) {
          recordstore.closeRecordStore();
        }
      } catch(Exception var9) {
        info = "Exception: lỗi mở/đóng RMS: strRsPath" + rmDirName;
        DebugFrame.getInstance().logIn(info);
        var9.printStackTrace();
      }
      return null;
    }
  }

  private static int getRecordStoreNumByType(Hashtable vctRmList, byte type) {
    int typeSize = 0;
    if (vctRmList != null && !vctRmList.isEmpty()) {
      Enumeration htRmListKey = vctRmList.elements();
      while (htRmListKey.hasMoreElements()) {
        int[] resVal = (int[]) htRmListKey.nextElement();
        if (resVal[0] == type) {++typeSize;
        }
      }
    }
    return typeSize;
  }

  public static boolean cleanRMSRecord(String rmDirName, int recordId) {
    RecordStore recordstore = null;
    try {
      recordstore = RecordStore.openRecordStore(rmDirName, true);
      recordstore.deleteRecord(recordId);
      recordstore.closeRecordStore();
      return true;
    } catch(Exception var7) {
      String info = "Exception: cleanRMSRecord lỗi mở RMS: rmDirName:" + rmDirName + "/recordId:" + recordId;
      DebugFrame.getInstance().logIn(info);
      var7.printStackTrace();
      try {
        if (recordstore != null) {
          recordstore.closeRecordStore();
        }
      } catch(Exception var6) {
        info = "Exception: cleanRMSRecord lỗi mở/đóng RMS: rmDirName:" + rmDirName + "/recordId:" + recordId;
        DebugFrame.getInstance().logIn(info);
        var6.printStackTrace();
      }
      return false;
    }
  }

  public static void cleanAllRMS() {
    try {
      htRsAllImg.clear();
      String[] RmNameList = RecordStore.listRecordStores();
      if (RmNameList != null) {
        for (int i = 0; i < RmNameList.length; ++i) {
          for (int j = 0; j < RmNameList.length; ++j) {
            if (!RmNameList[i].equals(RES_NAME_ALL[j])) {
              RecordStore.deleteRecordStore(RmNameList[i]);
            }
          }
        }
      }
    } catch(Exception var3) {}
  }

  public static void initRMList(String rmDirName) {
    Hashtable htDirList = getRmList(rmDirName);
    htDirList.clear();
    RecordStore recordstore = null;
    String info;
    try {
      recordstore = RecordStore.openRecordStore(rmDirName, true);
      if (recordstore.getNumRecords() > 0) {
        byte[] bufRecs = recordstore.getRecord(1);
        if (bufRecs == null) {
          info = "Cảnh báo: chỉ mục tài nguyên rỗng, rmDirName: " + rmDirName;
          DebugFrame.getInstance().logIn(info);
          recordstore.closeRecordStore();
          return;
        }
        int iLineStart = 0;
        for (int idx = 0; idx < bufRecs.length; ++idx) {
          if (bufRecs[idx] == 10) {
            if (idx > iLineStart) {
              byte[] buf = new byte[idx - iLineStart];
              System.arraycopy(bufRecs, iLineStart, buf, 0, buf.length);
              String s1 = new String(buf, 0, buf.length); ++idx;
              byte recordStatus = bufRecs[idx]; ++idx;
              int recordId = Common.readIntFromByte(bufRecs, idx);
              idx += 3;
              htDirList.put(s1, new int[] {
                recordStatus,
                recordId
              });
            }
            iLineStart = idx + 1;
          }
        }
      }
      recordstore.closeRecordStore();
    } catch(Exception var11) {
      info = "Exception: initRMList: lỗi lấy chỉ mục, rmDirName" + rmDirName + "vctRm.size():" + htDirList.size();
      DebugFrame.getInstance().logIn(info);
      var11.printStackTrace();
      try {
        if (recordstore != null) {
          recordstore.closeRecordStore();
        }
      } catch(Exception var10) {
        info = "Exception: lỗi mở/đọc/đóng RMS: rmDirName" + rmDirName;
        DebugFrame.getInstance().logIn(info);
        var10.printStackTrace();
      }
    }
  }

  public static byte[] getResDataByteArray(String strPath) {
    String rmDirName = parseResDirName(strPath);
    Hashtable htDirList = getRmList(rmDirName);
    byte[] data = (byte[]) null;
    String info;
    if (htDirList != null && htDirList.containsKey(strPath)) {
      info = strPath + "RMS có bản ghi, vị trí: ";
      int[] resStatusArray = (int[]) htDirList.get(strPath);
      int resStatus = resStatusArray[0];
      int resRecordId = resStatusArray[1];
      if (resStatus == 1) {
        info = info + "RMS，";
        data = getResRecordStore(resRecordId, strPath, htDirList);
      }
      if (data == null) {
        // RMS ghi "lay tu may chu" (vd lan truoc doc jar loi khi jar dang bi chep de): thu lai doc tu jar
        data = readFile(strPath);
      }
    } else {
      info = strPath + "RMS không có bản ghi, vị trí: ";
      data = readFile(strPath);
      if (data == null) {
        info = info + "máy chủ, ";
        if (rmDirName != null && htDirList != null) {
          saveResRecordListStore(strPath, (byte) 2, 0);
          info = info + ", lưu vào RMS, ";
        } else {
          info = info + "Đọc cục bộ thất bại, không lưu RMS, ";
        }
      }
    }
    if (data == null && rmDirName != null && htDirList != null) {
      info = "";
      addRequestRes(strPath);
    }
    if (Macro.BLN_RES_CLASSIFY_SAVE_FUNCTION_DEBUG_INFO) {
      DebugFrame.getInstance().logIn(info);
    }
    return data;
  }

  public static byte[] readFile(String strFileName) {
    byte[] buf = new byte[128];
    byte[] bufTemp = (byte[]) null;
    try {
      InputStream is = (new String()).getClass().getResourceAsStream(strFileName);
      ByteArrayOutputStream os = new ByteArrayOutputStream();
      boolean var5 = false;
      int iLen;
      while ((iLen = is.read(buf)) != -1) {
        os.write(buf, 0, iLen);
      }
      bufTemp = os.toByteArray();
      return bufTemp;
    } catch(Exception var6) {
      return null;
    }
  }

  public boolean checkClothing() {
    int _num = 0;
    boolean _type0 = false;
    boolean _type1 = false;
    for (byte i = 0; i < Param.getInstance().shtsClothingId.length; ++i) {
      if (Param.getInstance().shtsClothingId[i][0] < 0) {++_num;
      } else if (Param.getInstance().shtsClothingId[i][0] == 525) {
        _type0 = true;
      } else if (Param.getInstance().shtsClothingId[i][0] == 526) {
        _type1 = true;
      }
    }
    if (_num > 2) {
      return true;
    } else if (_num == 2 && (_type0 || _type1)) {
      return true;
    } else {
      return _num == 1 && _type0 && _type1;
    }
  }

  public byte addImage(short[][] _shtImgId, Image[] _imgIndex, short _id, String _paht) {
    byte _find = this.getImgId(_shtImgId, _id);
    if (_find == -1) {
      for (byte i = 0; i < _shtImgId.length; ++i) {
        if (_shtImgId[i][0] <= 0) {
          _shtImgId[i][0] = _id;
          _shtImgId[i][1] = 1;
          _imgIndex[i] = CreateImage(String.valueOf(_id), _paht);
          return i;
        }
      }
    } else if (_shtImgId[_find][1] > 0) {++_shtImgId[_find][1];
    }
    return _find;
  }

  public byte addImage(short[][] _shtImgId, Image[] _imgIndex, short _id, Image _img) {
    byte _find = this.getImgId(_shtImgId, _id);
    if (_find == -1) {
      for (byte i = 0; i < _shtImgId.length; ++i) {
        if (_shtImgId[i][0] < 0) {
          _shtImgId[i][0] = _id;
          _shtImgId[i][1] = 1;
          _imgIndex[i] = _img;
          return i;
        }
      }
    } else if (_shtImgId[_find][1] > 0) {++_shtImgId[_find][1];
    }
    return _find;
  }

  public void delImage(short[][] _shtImgId, Image[] _imgIndex, short _id) {
    if (_shtImgId[_id][0] > 0) {--_shtImgId[_id][1];
      if (_shtImgId[_id][1] == 0) {
        _shtImgId[_id][0] = -1;
        _imgIndex[_id] = null;
      }
    }
  }

  public byte getImgId(short[][] _shtImgId, short _id) {
    for (byte i = 0; i < _shtImgId.length; ++i) {
      if (_shtImgId[i][0] == _id) {
        return i;
      }
    }
    return - 1;
  }

  public byte addImageNum(short[][] _shtImgId, short _id) {
    byte _find = this.getImgId(_shtImgId, _id);
    if (_find != -1 && _shtImgId[_find][1] != -1) {++_shtImgId[_find][1];
    }
    return _find;
  }

  public void drawPropAndNum(Graphics g, short _imgid, short _num, int _x, int _y) {
    Image _img = GameUI.getInstance().getObjectImg(_imgid);
    if (_img != null) {
      base.HdWorld.drawImage(g, _img, _x, _y, 20);   // icon vat pham: tu thay ban HD
      if (_num > 1 || Param.getInstance().bytSelectType == 1 && _num > 0) {
        GameUI.getInstance().drawWhiteNum(g, _num, _x, _y + 11);
      }
    }
  }

  /**
   * Ve icon vat pham vua o vuong canh s (o to >= 40 -> icon phong x2 cho ro), so luong chu to goc duoi phai.
   * Dung cho tui do / o trang bi kieu moi.
   */
  public void drawPropInSlot(Graphics g, short _imgid, short _num, int x, int y, int s) {
    Image img = GameUI.getInstance().getObjectImg(_imgid);
    if (img == null) return;
    boolean big = s >= 40 && img.getWidth() <= 20;
    if (big) {
      Image d = GameUI.getInstance().hudScaled(img);
      base.HdWorld.drawImageScaled(g, img, d, x + ((s - d.getWidth()) >> 1), y + ((s - d.getHeight()) >> 1), 2);
    } else {
      base.HdWorld.drawImage(g, img, x + ((s - img.getWidth()) >> 1), y + ((s - img.getHeight()) >> 1), 20);
    }
    if (_num > 1 || Param.getInstance().bytSelectType == 1 && _num > 0) {
      String n = String.valueOf(_num);
      common.UiSkin.shadowText(n, x + s - 3 - base.Macro.font.stringWidth(n), y + s - base.Macro.FONTHEIGHT - 1, 0xFFFFFF);
    }
  }

  public void addDeadImg() {++Param.getInstance().bytDeadImgNum;
    if (Param.getInstance().imgDead == null) {
      Param.getInstance().imgDead = CreateImage("die", "ingame");
    }
  }

  public void delDeadImg() {--Param.getInstance().bytDeadImgNum;
    if (Param.getInstance().bytDeadImgNum <= 0) {
      Param.getInstance().bytDeadImgNum = 0;
      Param.getInstance().imgDead = null;
    }
  }

  public void addNpcImage(short[] _parameter) {
    if (Param.getInstance().shtsNewNPCId == null) {
      Param.getInstance().shtsNewNPCId = new Hashtable();
    }
    if (Param.getInstance().shtsNewNPCId.get(new Short(_parameter[0])) == null) {
      Param.getInstance().shtsNewNPCId.put(new Short(_parameter[0]), _parameter);
    }
  }

  public static short addNpcImage(short id, int index) {
    return ((short[]) Param.getInstance().shtsNewNPCId.get(new Short(id)))[index];
  }

  public void addMonsterImage(short[] _parameter) {
    if (Param.getInstance().shtsNewMonsterId == null) {
      Param.getInstance().shtsNewMonsterId = new Hashtable();
    }
    if (Param.getInstance().shtsNewMonsterId.get(new Short(_parameter[0])) == null) {
      Param.getInstance().shtsNewMonsterId.put(new Short(_parameter[0]), _parameter);
    }
  }

  public static short addMonsterImage(short id, int index) {
    return ((short[]) Param.getInstance().shtsNewMonsterId.get(new Short(id)))[index];
  }

  public void addTaskImage(short[] _id) {
    if (Param.getInstance().shtsNewTaskId == null) {
      Param.getInstance().shtsNewTaskId = new Hashtable();
    }
    if (Param.getInstance().shtsNewTaskId.get(new Short(_id[0])) == null) {
      Param.getInstance().shtsNewTaskId.put(new Short(_id[0]), _id);
    }
  }

  public static short addTaskImage(short id, int index) {
    return ((short[]) Param.getInstance().shtsNewTaskId.get(new Short(id)))[index];
  }

  public void delPetImage(byte _index) {
    int a = Integer.parseInt(Param.getInstance().shtsPetId[_index][1]);
    int b = a - 1;
    Param.getInstance().shtsPetId[_index][1] = String.valueOf(b);
    if (Param.getInstance().shtsPetId[_index][1] == "0") {
      if (Param.getInstance().imgPetIndex.length == 1) {
        Param.getInstance().imgPetIndex = null;
        Param.getInstance().shtsPetId = null;
      } else {
        Param.getInstance().imgPetIndex[_index] = null;
        Param.getInstance().shtsPetId[_index][0] = "0";
      }
    }
  }

  public static Image CreateImage(String _name, String _path) {
    Image _img = null;
    StringBuffer sbuff = new StringBuffer();
    try {
      if (_path != null) {
        sbuff.append("/");
        sbuff.append(_path);
      }
      sbuff.append("/");
      sbuff.append(_name);
      sbuff.append(".png");
      int[] resType = getPoolAndResType(sbuff.toString());
      if (resType != null && resType[0] >= 0 && resType[1] >= 0) {
        if (resType[1] == 1) {
          _img = getPng(resType[0], sbuff.toString());
        }
      } else {
        byte[] data = getResDataByteArray(sbuff.toString());
        if (data != null) {
          _img = Image.createImage(data, 0, data.length);
        }
      }
      base.HdWorld.register(_img, sbuff.toString());
    } catch(Exception var6) {}
    return _img;
  }

  public static String EncodespriteId(String userId, String resId) {
    return userId + "/" + resId;
  }

  public static int[] DecodespriteId(String spriteId) {
    int[] resData = new int[2];
    int userId = 0;
    int resId = 0;
    resData[0] = userId;
    resData[1] = resId;
    return resData;
  }

  public static QSprite loadSpriteById(int poolType, String _spriteId, String _spriteDataId, String _spritePngId, String path) {
    return loadSpriteById(poolType, _spriteId, _spriteDataId, _spritePngId, path, true, true);
  }

  public static QSprite loadSpriteById(int poolType, String _spriteId, String _spriteDataId, String _spritePngId, String path, boolean isLoadSpriteData, boolean isLoadPngData) {
    if (!_spriteId.equals("-1") && !_spritePngId.equals("-1")) {
      try {
        QSprite _sprite = null;
        String spriteDataPath = "/" + path + "/" + _spriteDataId + ".anu";
        DebugFrame.getInstance().logIn(spriteDataPath);
        if (isLoadSpriteData) {
          loadSpriteDataById(poolType, spriteDataPath);
        }
        String spritePngPath = "/" + path + "/" + _spritePngId + ".png";
        DebugFrame.getInstance().logIn(spritePngPath);
        if (isLoadPngData) {
          loadSpritePngById(poolType, spritePngPath);
        }
        _sprite = new QSprite(_spriteId, spriteDataPath, spritePngPath, path, poolType);
        return _sprite;
      } catch(Exception var10) {
        var10.printStackTrace();
        return null;
      }
    } else {
      DebugFrame.getInstance().logIn("loadSpriteById Argument error! spriteid/pngid/anuid/path" + _spriteId + "/" + _spritePngId + "/" + _spriteDataId + "/" + path);
      return null;
    }
  }

  public static boolean loadSpriteDataById(int poolType, String spriteDataPath) {
    return loadSpriteDataById(poolType, spriteDataPath, 0);
  }

  public static boolean loadSpriteDataById(int poolType, String spriteDataPath, int priority) {
    boolean isSuccess = false;
    if (spriteDataPath.equals("")) {
      DebugFrame.getInstance().logIn("loadSpriteAnu Argument error!");
      return isSuccess;
    } else {
      if (!ResPoolFactory.getInstance().isResExist(poolType, spriteDataPath)) {
        isSuccess = ResPoolFactory.getInstance().pool_insert(poolType, spriteDataPath, priority, (byte) 2);
      } else {
        isSuccess = true;
      }
      return isSuccess;
    }
  }

  public static boolean loadSpritePngById(int poolType, String spritePngPath) {
    return loadSpritePngById(poolType, spritePngPath, 0);
  }

  public static boolean loadSpritePngById(int poolType, String spritePngPath, int priority) {
    boolean isSuccess = false;
    if (spritePngPath.equals("")) {
      DebugFrame.getInstance().logIn("loadSpritePng Argument error!");
      return isSuccess;
    } else {
      if (!ResPoolFactory.getInstance().isResExist(poolType, spritePngPath)) {
        isSuccess = ResPoolFactory.getInstance().pool_insert(poolType, spritePngPath, priority, (byte) 1);
      } else {
        isSuccess = true;
      }
      return isSuccess;
    }
  }

  public static QSpriteData CreatSpriteData(int poolType, String _spriteDataFile) {
    try {
      QSpriteData _spriteData = QSpriteData.load(poolType, _spriteDataFile);
      return _spriteData;
    } catch(Exception var3) {
      return null;
    }
  }

  public static QSpritePng CreatSpritePng(int poolType, String spritePngFile) {
    try {
      QSpritePng _spritePng = QSpritePng.load(poolType, spritePngFile);
      return _spritePng;
    } catch(Exception var3) {
      var3.printStackTrace();
      return null;
    }
  }

  public static QSpriteData getData(int poolType, String spriteDataPath) {
    QSpriteData data = (QSpriteData) ResPoolFactory.getInstance().getRes(poolType, spriteDataPath);
    if (data == null && getInstance().isResNeedReLoad(spriteDataPath)) {
      loadSpriteDataById(poolType, spriteDataPath);
      data = (QSpriteData) ResPoolFactory.getInstance().getRes(poolType, spriteDataPath);
    }
    return data;
  }

  public static Image getPng(int poolType, String spritePngPath) {
    Image img = null;
    QSpritePng spritePng = (QSpritePng) ResPoolFactory.getInstance().getRes(poolType, spritePngPath);
    if (spritePng == null && getInstance().isResNeedReLoad(spritePngPath)) {
      loadSpritePngById(poolType, spritePngPath);
      spritePng = (QSpritePng) ResPoolFactory.getInstance().getRes(poolType, spritePngPath);
    }
    if (spritePng != null) {
      img = spritePng.getImage();
    }
    return img;
  }

  public static void SendServerGetRes(byte resType, String resId, String path) {}

  public static int[] getPoolAndResType(String resPath) {
    int poolType = -1;
    byte resType = -1;
    int resId = -1;
    if (resPath != null && !resPath.equals("")) {
      int pathSize = resPath.length();
      String resExtendType = resPath.substring(pathSize - 4, pathSize);
      if (resExtendType.equals(".png")) {
        resType = 1;
      } else if (resExtendType.equals(".anu")) {
        resType = 2;
      }
      int resDirIndex = resPath.indexOf("/", 1);
      String resDirPath = resPath.substring(1, resDirIndex);
      if (resType >= 1) {
        if (!resDirPath.equals("hair") && !resDirPath.equals("headwear") && !resDirPath.equals("naked") && !resDirPath.equals("pet") && !resDirPath.equals("equipeffect") && !resDirPath.equals("equipeffect") && !resDirPath.equals("weaponattack") && !resDirPath.equals("weaponeffect")) {
          if (resDirPath.equals("equip")) {
            poolType = 5;
          } else if (resDirPath.equals("weapon")) {
            poolType = 6;
          } else if (resDirPath.equals("skill")) {
            poolType = 7;
          } else if (!resDirPath.equals("npc") && !resDirPath.equals("decorate") && !resDirPath.equals("orge") && !resDirPath.equals("npc") && !resDirPath.equals("task") && !resDirPath.equals("building") && !resDirPath.equals("prop") && !resDirPath.equals("prop_v5") && !resDirPath.equals("sys") && !resDirPath.equals("sys_v5") && !resDirPath.equals("states") && !resDirPath.equals("ingame") && !resDirPath.equals("ui") && !resDirPath.equals("ui_v5")) {
            if (resDirPath.equals("loading") || resDirPath.equals("logo")) {
              poolType = 1;
            }
          } else {
            poolType = 3;
          }
        } else {
          poolType = 4;
        }
        resDirIndex = resPath.lastIndexOf(47);
        String strResId = resPath.substring(resDirIndex + 1, resPath.length() - 4);
        try {
          resId = Integer.parseInt(strResId);
        } catch(Exception var10) {
          resId = -1;
        }
      }
    }
    return new int[] {
      poolType,
      resType,
      resId
    };
  }

  public static boolean sendUpdateMsg(String resPath, int[] resType) {
    String resDir = parseResDirName(resPath);
    Enumeration e;
    if (resType != null && resType.length == 3 && resType[0] > 0 && resType[1] > 0 && resType[2] > 0 && resDir.equals("npc")) {
      try {
        if (Param.getInstance().htRoleNPC != null && !Param.getInstance().htRoleNPC.isEmpty()) {
          e = Param.getInstance().htRoleNPC.elements();
          label109: while (true) {
            ONpc _n;
            do {
              do {
                do {
                  if (!e.hasMoreElements()) {
                    break label109;
                  }
                  _n = (ONpc) e.nextElement();
                } while ( _n == null );
              } while (! _n . blnUseDefault );
            } while (( resType [ 1 ] != 1 || _n.shtPicId != resType[2]) && (resType[1] != 2 || _n.shtAnuId != resType[2]));
            _n.blnNeedUpdate = true;
            _n.recvUpdateResMsg();
          }
        }
      } catch(Exception var7) {
        var7.printStackTrace();
      }
    }
    if (resDir.equals("orge")) {
      try {
        if (Param.getInstance().htRoleMonster != null) {
          e = Param.getInstance().htRoleMonster.elements();
          label83: while (true) {
            ORMonster mon;
            do {
              do {
                do {
                  if (!e.hasMoreElements()) {
                    break label83;
                  }
                  mon = (ORMonster) e.nextElement();
                } while ( mon == null );
              } while (! mon . blnUseDefault );
            } while (( resType [ 1 ] != 1 || mon.shtPicId != resType[2]) && (resType[1] != 2 || mon.shtAnuId != resType[2]));
            mon.blnNeedUpdate = true;
            mon.recvUpdateResMsg();
          }
        }
      } catch(Exception var6) {
        var6.printStackTrace();
      }
    }
    byte rolePart = ORPlayer.getResPartByResPath(resDir);
    if (rolePart >= 0 && Param.getInstance().htRolePlayer != null) {
      e = Param.getInstance().htRolePlayer.elements();
      while (e.hasMoreElements()) {
        ORPlayer role = (ORPlayer) e.nextElement();
        if (role != null) {
          role.recvSyncRole(resPath, resType);
        }
      }
    }
    if (Param.getInstance().playerColne != null) {
      Param.getInstance().playerColne.recvSyncRole(resPath, resType);
    }
    if (Param.getInstance().partner != null) {
      Param.getInstance().partner.recvSyncRole(resPath, resType);
    }
    return true;
  }
}