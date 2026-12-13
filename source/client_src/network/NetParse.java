package network;

import base.DCanvas;
import base.GameControl;
import base.Macro;
import base.Param;
import face.CueUI;
import face.DialogUI;
import face.GameUI;
import face.LoadingUI;
import face.MenuUI;
import face.Peffect;
import java.io.ByteArrayInputStream;
import java.io.DataInputStream;
import java.io.IOException;
import java.util.Enumeration;
import java.util.Hashtable;
import java.util.Vector;
import javax.microedition.lcdui.Image;
import means.DebugFrame;
import means.ImageManager;
import means.QSprite;
import means.Rms;
import model.Box;
import model.MakeObject;
import model.Map;
import model.MenuObject;
import model.ONpc;
import model.ORMonster;
import model.ORPMe;
import model.ORPlayer;
import model.ORole;
import model.PackageObject;
import model.PetObject;
import model.ResPoolLevelFunction;
import model.SkillObject;
import model.Task;
import model.TaskObject;
import model.TeamObject;

public class NetParse implements Runnable {

  private static NetParse np;
  private static NetParse2 np2;
  private static NetParse3 np3;
  private Vector packetNet;
  private boolean isParse;
  private boolean isRun;
  public int intPSessionId;
  int _MaxTemp = 511;

  public NetParse() {
    np = this;
    np2 = new NetParse2();
    np3 = new NetParse3();
    this.packetNet = new Vector(2, 1);
    this.isParse = false;
    this.isRun = true;
    (new Thread(this)).start();
  }

  public static NetParse getInstance() {
    return np;
  }

  public void addNetPacket(byte[] _data) {
    this.packetNet.addElement(_data);
  }

  public void clean() {
    this.stopParse();
    np = null;
    np2 = null;
    np3 = null;
  }

  public void reload() {
    this.packetNet = new Vector(2, 1);
    this.isParse = false;
  }

  private void parse() {
    this.isParse = true;
    byte[] _data = (byte[]) this.packetNet.elementAt(0);
    this.packetNet.removeElementAt(0);
    ByteArrayInputStream bais = new ByteArrayInputStream(_data);
    DataInputStream dis = new DataInputStream(bais);
    long var4 = 0L;
    try {
      dis.readByte();
      this.intPSessionId = dis.readInt();
      byte _num = dis.readByte();
      for (byte i = 0; i < _num; ++i) {
        try {
          int length = 0;
          try {
            length = dis.readShort() & '\uffff';
          } catch(Exception var10) {
            var10.printStackTrace();
          }
          byte[] data = new byte[length];
          dis.readFully(data);
          this.parsePacket(data);
        } catch(Exception var11) {
          var11.printStackTrace();
        }
      }
    } catch(Exception var12) {
      var12.printStackTrace();
    }
    this.isParse = false;
  }

  public void run() {
    while (this.isRun) {
      try {
        if (!this.isParse && !this.packetNet.isEmpty()) {
          this.parse();
        }
        Thread.sleep(100L);
      } catch(InterruptedException var2) {
        var2.printStackTrace();
      }
    }
  }

  public void stopParse() {
    this.isRun = false;
    this.isParse = false;
    this.packetNet.removeAllElements();
  }

  private void parsePacket(byte[] _disData) {
    short _PackID = -1;
    try {
      _PackID = np2.parsePacket(_disData);
      _PackID = np3.parsePacket(_disData);
    } catch(Exception var7) {
      var7.printStackTrace();
    } finally {
      if (_PackID != 11545 && _PackID != 11544 && _PackID != 1032 && _PackID != 2048 && _PackID != 11569 && _PackID != 7681 && _PackID != 7186 && _PackID != 7189 && _PackID != 751) {
        DCanvas.getInstance().setNetLoad(false);
      }
    }
  }

  public void insertTeamPlayer(Vector tempV, TeamObject _to) {
    if (_to.blnIsOnLine) {
      tempV.insertElementAt(_to, 0);
    } else {
      tempV.addElement(_to);
    }
  }

  public void TeamPlayerChange() {
    Enumeration enumPlayer = Param.getInstance().vTeam.elements();
    Param.bytChatSubTeamNumCount = null;
    Param.bytChatSubTeamNumCount = new byte[2];
    while (enumPlayer.hasMoreElements()) {
      TeamObject tmpObj = (TeamObject) enumPlayer.nextElement();
      if (tmpObj.bytTeamId == 1) {++Param.bytChatSubTeamNumCount[0];
      }
      if (tmpObj.bytTeamId == 2) {++Param.bytChatSubTeamNumCount[1];
      }
    }
  }

  public void RankTeam() {
    for (int i = 0; i < Param.getInstance().vTeam.size(); ++i) {
      TeamObject tmpObj = (TeamObject) Param.getInstance().vTeam.elementAt(i);
      if (tmpObj.bytTroopRank == 3) {
        Param.getInstance().vTeam.removeElementAt(i);
        Param.getInstance().vTeam.insertElementAt(tmpObj, 0);
      }
    }
    GameUI.getInstance().addTeamer();
  }

  public void MasterPlayerList(Vector _tempV) {
    Enumeration enumPlayer = _tempV.elements();
    Param.bytChatSubMasterNumCount = null;
    Param.bytChatSubMasterNumCount = new byte[2];
    while (enumPlayer.hasMoreElements()) {
      TeamObject tmpObj = (TeamObject) enumPlayer.nextElement();
      if (tmpObj.bytRelation == 1) {++Param.bytChatSubMasterNumCount[0];
      }
      if (tmpObj.bytRelation == 2) {++Param.bytChatSubMasterNumCount[1];
      }
    }
  }

  public void addElement(Vector vecTarget, TeamObject _team) {
    _team.priority = this.getPriority(_team.blnIsOnLine ? 1 : 0, _team.bytTroopRank, _team.shtLevel);
    int vecSize = vecTarget.size();
    int index;
    TeamObject Obj;
    for (index = 0; index < vecSize; ++index) {
      Obj = (TeamObject) vecTarget.elementAt(index);
      if (_team.intId == Obj.intId) {
        vecTarget.removeElementAt(index);
        break;
      }
    }
    if (vecSize == 0) {
      vecTarget.addElement(_team);
    } else {
      for (index = 0; index < vecSize; ++index) {
        Obj = (TeamObject) vecTarget.elementAt(index);
        if (_team.priority > Obj.priority) {
          vecTarget.insertElementAt(_team, index);
          break;
        }
        if (index == vecSize - 1) {
          vecTarget.addElement(_team);
          break;
        }
      }
    }
  }

  private int getPriority(int online, int occ, int level) {
    return (online << 8 & this._MaxTemp) + (occ << 6 & this._MaxTemp) + (level & this._MaxTemp);
  }

  public void readMapData(DataInputStream dis) throws IOException {
    Map.getInstance().initMap();
    Map.getInstance().shtMapId = dis.readShort();
    Map.getInstance().bytMapClanType = dis.readByte();
    DebugFrame.getInstance().logIn("地图的编号:" + Map.getInstance().shtMapId);
    Map.getInstance().shtSmallMapId = dis.readShort();
    Map var10000 = Map.getInstance();
    var10000.shtSmallMapId = (short)(var10000.shtSmallMapId + 1000);
    DebugFrame.getInstance().logIn("对应小地图的编号:" + Map.getInstance().shtSmallMapId);
    short _MaterialImageId = dis.readShort();
    DebugFrame.getInstance().logIn("Tile id:" + _MaterialImageId);
    if (_MaterialImageId > 0) {
      Image _img = ImageManager.CreateImage(String.valueOf(_MaterialImageId), "tile");
      Map.getInstance().creatMaterialImg(_img);
    } else {
      Map.getInstance().creatMaterialImg((Image) null);
    }
    byte _weatherid = dis.readByte();
    Param.getInstance().peffect = null;
    byte _weatherdirection = dis.readByte();
    if (Rms.bytEffect == 0 && _weatherid != 0 && Rms.blnWeather) {
      if (Param.getInstance().peffect == null) {
        Param.getInstance().peffect = new Peffect();
      }
      Param.getInstance().peffect.setPeffect(_weatherid, _weatherdirection);
    }
    String _Name = dis.readUTF();
    byte _Column = dis.readByte();
    byte _Row = dis.readByte();
    byte _IsPk = dis.readByte();
    dis.readByte();
    byte _BornX = dis.readByte();
    byte _BornY = dis.readByte();
    DebugFrame.getInstance().logIn("地图出生点：" + _BornX + "  " + _BornY);
    Map.getInstance().setMapInfo(_Column, _Row);
    Map.getInstance().strName = _Name;
    Map.getInstance().bytPk = _IsPk;
    Map.getInstance().bytBornX = _BornX;
    Map.getInstance().bytBornY = _BornY;
    DebugFrame.getInstance().logIn("地图PK：" + _IsPk);
    short _MapGroundLength = dis.readShort();
    int lenth = _MapGroundLength;
    byte[] _MapGroundData = new byte[_MapGroundLength];
    byte[] _OutDirection = new byte[_MapGroundLength];
    for (int i = 0; i < lenth; ++i) {
      _MapGroundData[i] = dis.readByte();
      _OutDirection[i] = dis.readByte();
    }
    Map.getInstance().setMapGround(_MapGroundData);
    Map.getInstance().setMapGroundTransform(_OutDirection);
    byte _OutNum = dis.readByte();
    byte i;
    byte _x;
    if (_OutNum > 0) {
      short[][] _OutData = new short[_OutNum][3];
      String[] _OutName = new String[_OutNum];
      _OutDirection = new byte[_OutNum];
      byte[] _conceal = new byte[_OutNum];
      for (i = 0; i < _OutNum; ++i) {
        _OutData[i][0] = dis.readByte();
        _OutData[i][1] = dis.readByte();
        _x = dis.readByte();
        _OutDirection[i] = _x;
        short _OutMapId = dis.readShort();
        _OutData[i][2] = _OutMapId;
        _OutName[i] = dis.readUTF();
        _conceal[i] = dis.readByte();
      }
      Map.getInstance().setOutJumpPoint(_OutData, _OutName, _OutDirection, _conceal);
    }
    byte _InNum = dis.readByte();
    byte _MapCartoonNum;
    if (_InNum > 0) {
      byte[][] _InData = new byte[_InNum][4];
      for (_MapCartoonNum = 0; _MapCartoonNum < _InNum; ++_MapCartoonNum) {
        _InData[_MapCartoonNum][0] = dis.readByte();
        _InData[_MapCartoonNum][1] = dis.readByte();
        _InData[_MapCartoonNum][2] = dis.readByte();
        _InData[_MapCartoonNum][3] = dis.readByte();
      }
      Map.getInstance().setInJumpPoint(_InData);
    }
    byte _MsgLength = dis.readByte();
    for (_MapCartoonNum = 0; _MapCartoonNum < _MsgLength; ++_MapCartoonNum) {
      dis.readByte();
      dis.readByte();
      dis.readUTF();
    }
    _MapCartoonNum = dis.readByte();
    if (_MapCartoonNum > 0) {
      byte[][] _MapCartoonData = new byte[_MapCartoonNum][2];
      for (i = 0; i < _MapCartoonNum; ++i) {
        _MapCartoonData[i][0] = dis.readByte();
        _MapCartoonData[i][1] = (byte)(dis.readByte() + 1);
      }
      Map.getInstance().setMapCartoon(_MapCartoonData);
    }
    short _unpassLenght = dis.readShort();
    short m;
    if (_unpassLenght > 0) {
      for (m = 0; m < _unpassLenght; ++m) {
        _x = dis.readByte();
        byte _y = dis.readByte();
        Map.getInstance().setMapEvent(_y, _x, (short) - 1);
      }
    }
    m = dis.readShort();
    String _strAreaMapName = dis.readUTF();
    Map.getInstance().setAreaMap(m, _strAreaMapName);
    Map.getInstance().bytIsCity = dis.readByte();
  }

  public void sendSecondData() {
    Macro.shtGameDataReceived = 0;
    if (Macro.bytGameType == 1) {
      LoadingUI.getInstance().setSpeed(90);
      ORPMe.ME.setTile(Map.getInstance().bytBornX, Map.getInstance().bytBornY);
      ORPMe.ME.s_htRoleParts.clear();
      ORPMe.ME.addAllRolePartData(ORPMe.ME);

      if (Macro.BLN_LEVEL_FUNCTION_EQUIP) {
        ResPoolLevelFunction.getInstance().bindEquip(ORPMe.ME, ORPMe.ME.shtEquipId, ORPMe.ME.shtEquipAnuId);
      }
      if (Macro.BLN_LEVEL_FUNCTION_WEAPON) {
        ResPoolLevelFunction.getInstance().bindWeapon(ORPMe.ME, ORPMe.ME.shtWeaponId, ORPMe.ME.shtWeaponAnuId);
      }
      GameUI.getInstance().addObject((ORPlayer) ORPMe.ME);

      Map.getInstance().setCameraTileXY(ORPMe.ME.bytTileX, ORPMe.ME.bytTileY);
      LoadingUI.getInstance().setSpeed(100);
      NetSend.getInstance().sendSecondDataIn();
    } else {
      LoadingUI.getInstance().setSpeed(50);
      NetSend.getInstance().sendSecondData();
    }
  }

  public void readMeData(DataInputStream dis) throws IOException {
    int check = dis.readInt();
    String _checkversion = dis.readUTF();
    if (Macro.RECV_PET_EQUIP != check) {
      GameControl.getInstance().CreateState((byte) 7);
      DialogUI.getInstance().setDialog((byte) 7, _checkversion, (byte) 2);
      return;
    }

    ORPMe _orm = new ORPMe();
    _orm.shtHaoQuangPNG = dis.readShort();
    _orm.shtHaoQuangANU = dis.readShort();
    _orm.addRoleRes(15, _orm.shtHaoQuangPNG, _orm.shtHaoQuangANU);
    _orm.newPlayer(Map.getInstance().bytBornX, Map.getInstance().bytBornY);
    _orm.intUserId = dis.readInt();
    String _PNickName = dis.readUTF();
    _orm.strNickName = _PNickName;
    String _PDanhHieu = dis.readUTF();
    _orm.strDanhHieu = _PDanhHieu;
    short _PLevel = dis.readShort();
    _orm.shtLevel = _PLevel;
    GameUI.getInstance().bytMeLevel = GameUI.getInstance().getBytes(_orm.shtLevel);
    int _gold = dis.readInt();
    ORPMe.Gold = _gold;
    byte _PIsMale = dis.readByte();
    _orm.bytIsMale = _PIsMale;
    byte _PCountry = dis.readByte();
    _orm.bytCountry = _PCountry;
    _orm.blnCountry = true;
    String _PConsortiaName = dis.readUTF();
    _orm.strConsortia = _PConsortiaName;
    _orm.societyName = dis.readUTF();
    byte _relation = dis.readByte();
    byte _num;
    if (_relation == 1) {
      _orm.MasterName = dis.readUTF();
      _num = dis.readByte();
      String[] discipleName = new String[_num];
      for (byte i = 0; i < _num; ++i) {
        discipleName[i] = dis.readUTF();
        _orm.appreticeName = _orm.appreticeName + discipleName[i] + "  ";
      }
    }
    _num = dis.readByte();
    _orm.bytOccupation = _num;
    int _PHP = dis.readInt();
    _orm.intHP = _PHP;
    int _PHPMax = dis.readInt();

    _orm.intHPMax = _PHPMax;
    byte _MPtype = dis.readByte();
    DebugFrame.getInstance().logIn("ME:_MPtype->" + _MPtype);
    _orm.blnUseMp = true;
    int _PMP = dis.readInt();
    _orm.intMP = _PMP;
    int _PMPMax = dis.readInt();
    _orm.intMPMax = _PMPMax;
    int _PEXP = dis.readInt();
    _orm.EXP = _PEXP;
    int _PNEXTEXP = dis.readInt();
    _orm.NextEXP = _PNEXTEXP;
    ORPMe.ME.ShowEXP = dis.readInt();
    ORPMe.ME.ShowNextEXP = dis.readInt();
    _orm.shtImmobilityTimeMax = dis.readShort();
    _orm.bytAtkDistance = dis.readByte();
    DCanvas.getInstance().setCreateRole(_orm);
    _orm.setRolePortrait(_orm.getPortraitID(_PCountry, _PIsMale));
    _orm.shtEquipRealLevel = 0;
    short _PClothesId = dis.readShort();
    short _PClothesAnuId = dis.readShort();
    byte _zhongzu = dis.readByte();
    short _equipimgId = dis.readShort();
    short _equipanuId = dis.readShort();
    if (Macro.BLN_LEVEL_FUNCTION_EQUIP) {
      ResPoolLevelFunction.getInstance().bindEquip(_orm, _PClothesId, _PClothesAnuId);
    } else {
      _orm.addRoleRes(2, _PClothesId, _PClothesAnuId);
    }
    _orm.addRoleRes(7, _equipimgId, _equipanuId);
    short _headWreaId = dis.readShort();
    short _headWreaAnuId = dis.readShort();
    byte _headzhuongzu = dis.readByte();
    _orm.addRoleRes( - 1, _headWreaId, _headWreaAnuId);
    _orm.addRoleRes(1, _headWreaId, _headWreaAnuId);
    _orm.shtWeaponRealLevel = 0;
    short equipFlag = dis.readByte();
    if (equipFlag > 0) {
      short _PEquipment = dis.readShort();
      short _PEquipmentAnu = dis.readShort();
      short _inlayimgId = dis.readShort();
      short _inlayanuId = dis.readShort();
      short _effectAttack = dis.readShort();
      short _effectAttackAnu = dis.readShort();
      _orm.addRoleRes(8, _effectAttack, _effectAttackAnu);
      short _weaponType = dis.readShort();
      _orm.bytWeaponPart = ORole.transWeaponType(_weaponType);
      if (Macro.BLN_LEVEL_FUNCTION_WEAPON) {
        ResPoolLevelFunction.getInstance().bindWeapon(_orm, _PEquipment, _PEquipmentAnu);
      } else {
        _orm.addRoleRes(4, _PEquipment, _PEquipmentAnu);
      }
      _orm.addRoleRes(9, _inlayimgId, _inlayanuId);
    } else if (Macro.BLN_LEVEL_FUNCTION_WEAPON) {
      ResPoolLevelFunction.getInstance().bindWeapon(_orm, (short) - 1, (short) - 1);
    } else {
      _orm.addRoleRes(4, (short) - 1, (short) - 1);
    }
    byte _teach = dis.readByte();
    if (_teach != 1) {
      _num = dis.readByte();
      Hashtable _temp = null;
      _temp = new Hashtable();
      if (_num > 0) {
        for (int i = 0; i < _num; ++i) {
          PackageObject _po = new PackageObject();
          _po.intPOindex = i + 8;
          String _petName = dis.readUTF();
          byte show = dis.readByte();
          _po.petShow = show;
          int _petid = dis.readInt();
          _po.petKey = _petid;
          ORPlayer.itSelectPetId = _petid;
          short _imgId = dis.readShort();
          short _anuId = dis.readShort();
          short ptype = dis.readShort();
          _po.shtType = ptype;
          short
          function = dis.readShort();
          if (ptype != 1) {
            _orm.setPet(_petid, _imgId, _anuId, ptype, _petName);
          }
          byte sn = dis.readByte();
          Macro.petskillcount = sn;
          Macro.petskill = new int[sn];
          int j;
          int skillcd;
          for (j = 0; j < sn; ++j) {
            j = dis.readInt();
            skillcd = dis.readInt();
            Macro.petskill[j] = j;
          }
          byte pn = dis.readByte();
          for (j = 0; j < pn; ++j) {
            skillcd = dis.readInt();
          }
          _temp.put(new Integer(_po.intPOindex), _po);
        }
        _orm.hPackagePet = _temp;
      }
    }
    _orm.bytDirection = 2;
    _orm.pushTask((byte) 0, _orm.bytDirection);
    _orm.roleTaskAction(0);
    GameUI.getInstance().addObject((ORPlayer) _orm);
    _num = dis.readByte();
    if (_num == 1) {
      String _str = dis.readUTF();
      _orm.setStall(_str);
    }
    _orm.spouse = dis.readUTF();
    _orm.skillPoints = dis.readShort();
  }

  /** true: readPlayerData chi doc du lieu, khong them nguoi choi vao ban do */
  public static boolean lookOnly = false;

  public ORPlayer readPlayerData(DataInputStream dis, boolean _type) throws IOException {
    ORPlayer _orp = new ORPlayer();
    _orp.shtHaoQuangPNG = dis.readShort();
    _orp.shtHaoQuangANU = dis.readShort();
    _orp.addRoleRes(15, _orp.shtHaoQuangPNG, _orp.shtHaoQuangANU);
    _orp.intUserId = dis.readInt();
    _orp.strNickName = dis.readUTF();
    _orp.strDanhHieu = dis.readUTF();
    _orp.shtLevel = dis.readShort();
    _orp.bytIsMale = dis.readByte();
    _orp.bytCountry = dis.readByte();
    _orp.blnCountry = _orp.bytCountry == ORPMe.ME.bytCountry;
    _orp.spouse = dis.readUTF();
    _orp.strConsortia = dis.readUTF();
    _orp.societyName = dis.readUTF();
    byte _relation = dis.readByte();
    byte _num;
    byte i;
    if (_relation == 1) {
      _orp.MasterName = dis.readUTF();
      _num = dis.readByte();
      String[] discipleName = new String[_num];
      for (i = 0; i < _num; ++i) {
        discipleName[i] = dis.readUTF();
        _orp.appreticeName = _orp.appreticeName + discipleName[i] + "	";
      }
    }
    _orp.bytOccupation = dis.readByte();
    _orp.intHP = dis.readInt();
    _orp.intHPMax = dis.readInt();
    _num = dis.readByte();

    _orp.blnUseMp = true;
    _orp.intMP = dis.readInt();
    _orp.intMPMax = dis.readInt();
    i = dis.readByte();
    byte _celly = dis.readByte();
    _orp.newPlayer(i, _celly);
    byte _direction = dis.readByte();
    DCanvas.getInstance().setCreateRole(_orp);
    _orp.setRolePortrait(_orp.getPortraitID(_orp.bytCountry, _orp.bytIsMale));
    short _clothsLevel = dis.readShort();
    _orp.shtEquipRealLevel = _clothsLevel;
    short _clothesId = dis.readShort();
    short _clothesanuId = dis.readShort();
    byte _clothes = dis.readByte();
    if (Macro.BLN_LEVEL_FUNCTION_EQUIP) {
      ResPoolLevelFunction.getInstance().bindEquip(_orp, _clothesId, _clothesanuId);
    } else {
      _orp.addRoleRes(2, _clothesId, _clothesanuId);
    }
    short _equipimgId = dis.readShort();
    short _equipanuId = dis.readShort();
    _orp.addRoleRes(7, _equipimgId, _equipanuId);
    short _headWreaId = dis.readShort();
    short _headWreAnuId = dis.readShort();
    byte _headzhuongzu = dis.readByte();
    _orp.addRoleRes( - 1, _headWreaId, _headWreAnuId);
    if (_headWreaId != -1 && _headWreaId != 7001) {
      _orp.addRoleRes(1, _headWreaId, _headWreAnuId);
    }
    byte equipFlag = dis.readByte();
    short _imgId;
    if (equipFlag > 0) {
      short _weaponLevel = dis.readShort();
      _orp.shtWeaponRealLevel = _weaponLevel;
      short _equipment = dis.readShort();
      short _equipmentAnu = dis.readShort();
      short _effectAttack = dis.readShort();
      short _effectAttackAnu = dis.readShort();
      _orp.addRoleRes(8, _effectAttack, _effectAttackAnu);
      short _weaponType = dis.readShort();
      _orp.bytWeaponPart = ORole.transWeaponType(_weaponType);
      short _inlayimgId = dis.readShort();
      _imgId = dis.readShort();
      _orp.addRoleRes(9, _inlayimgId, _imgId);
      if (Macro.BLN_LEVEL_FUNCTION_WEAPON) {
        ResPoolLevelFunction.getInstance().bindWeapon(_orp, _equipment, _equipmentAnu);
      } else {
        _orp.addRoleRes(4, _equipment, _equipmentAnu);
      }
    } else if (Macro.BLN_LEVEL_FUNCTION_WEAPON) {
      ResPoolLevelFunction.getInstance().bindWeapon(_orp, (short) - 1, (short) - 1);
    } else {
      _orp.addRoleRes(4, (short) - 1, (short) - 1);
    }
    boolean _att = Map.getInstance().checkAttack(_orp.bytCountry);
    _orp.blnIsAttack = _att;
    if (_type) {
      _num = dis.readByte();
      byte isSee = dis.readByte();
      if (_num == 0) {
        _orp.pushTask((byte) 5, _direction);
      } else {
        if (isSee == 0) {
          GameUI.getInstance().setRoleEffect_Conceal(_orp);
        }
        _orp.pushTask((byte) - 1, _direction);
      }
    } else {
      _num = dis.readByte();
      if (_num == 0) {
        GameUI.getInstance().setRoleEffect_Conceal(_orp);
      }
      _orp.pushTask((byte) - 1, _direction);
    }
    _num = dis.readByte();
    Hashtable _temp = null;
    _temp = new Hashtable();

    boolean isMyPET = false;
    for (i = 0; i < _num; ++i) {
      PackageObject _po = new PackageObject();
      String _petName = dis.readUTF();
      byte show = dis.readByte();
      _po.petShow = show;
      int _petid = dis.readInt();
      //
      //
      _po.petKey = _petid;
      ORPlayer.itSelectPetId = _petid;
      _imgId = dis.readShort();
      short _imgAnuId = dis.readShort();
      short ptype = dis.readShort();
      _po.shtType = ptype;
      short
      function = dis.readShort();
      if (ptype != 1) {
        if (ORPMe.ME.intUserId != _orp.intUserId) {
          _orp.setPet(_petid, _imgId, _imgAnuId, ptype, _petName);
        } else {
          ORPMe.ME.setPet(_petid, _imgId, _imgId, ptype, _petName);
        }

      }
      byte sn = dis.readByte();
      Macro.petskillcount = sn;
      Macro.petskill = new int[sn];
      int j;
      int skillcd;
      for (j = 0; j < sn; ++j) {
        j = dis.readInt();
        skillcd = dis.readInt();
        Macro.petskill[j] = j;
      }
      byte pn = dis.readByte();
      for (j = 0; j < pn; ++j) {
        skillcd = dis.readInt();
      }
      _temp.put(new Integer(_po.intPOindex), _po);
      isMyPET = false;

    }
    _orp.hPackagePet = _temp;
    byte _Stall = dis.readByte();
    DebugFrame.getInstance().logIn("玩家摆摊:" + _Stall);
    if (_Stall == 1) {
      String _str = dis.readUTF();
      DebugFrame.getInstance().logIn("玩家店名 = " + _str);
      _orp.setStall(_str);
    }
    if (lookOnly) {
      // chi de xem (Kiem tra nguoi o ban do khac): khong dat len ban do
    } else if (!_orp.strNickName.equals(ORPMe.ME.strNickName)) {
      GameUI.getInstance().addObject(_orp);
      if (Param.getInstance().vTeam != null) {
        GameUI.getInstance().updateTeamHP(_orp, _orp.intHP, _orp.intHPMax);
        GameUI.getInstance().updateTeamMP(_orp, _orp.intMP, _orp.intMPMax);
      }
      _orp.setStandPlayerNotMe();
    } else {}
    return _orp;
  }

  public ORPlayer readPartnerDate(DataInputStream dis, byte _relation) throws IOException {
    ORPlayer _orp = new ORPlayer();
    _orp.shtHaoQuangPNG = dis.readShort();
    _orp.shtHaoQuangANU = dis.readShort();
    _orp.addRoleRes(15, _orp.shtHaoQuangPNG, _orp.shtHaoQuangANU);
    _orp.PARTNER_relation = _relation;
    _orp.strNickName = dis.readUTF();
    _orp.strDanhHieu = dis.readUTF();
    _orp.shtLevel = dis.readShort();
    _orp.bytIsMale = dis.readByte();
    _orp.bytCountry = dis.readByte();
    _orp.bytOccupation = dis.readByte();
    _orp.strConsortia = dis.readUTF();
    _orp.PARTNER_loves_value = dis.readInt();
    _orp.PARTNER_loves_days = dis.readInt();
    _orp.PARTNER_loves_ranking = dis.readInt();
    _orp.PARTNER_loves_Lv = dis.readUTF();
    _orp.newPlayer((byte) 10, (byte) 10);
    DCanvas.getInstance().setCreateRole(_orp);
    short _clothsLevel = dis.readShort();
    _orp.shtEquipRealLevel = _clothsLevel;
    short _clothesId = dis.readShort();
    short _clothesanuId = dis.readShort();
    byte _clothes = dis.readByte();
    _orp.addRoleRes(2, _clothesId, _clothesanuId);
    short _headWreaId = dis.readShort();
    short _headWreAnuId = dis.readShort();
    byte _head = dis.readByte();
    _orp.addRoleRes( - 1, _headWreaId, _headWreAnuId);
    byte equipFlag = dis.readByte();
    if (equipFlag == 1) {
      short _weaponLevel = dis.readShort();
      _orp.shtWeaponRealLevel = _weaponLevel;
      short _equipment = dis.readShort();
      short _equipmentAnu = dis.readShort();
      byte _ef = dis.readByte();
      _orp.addRoleRes(4, _equipment, _equipmentAnu);
      short _effectAttack = dis.readShort();
      short _effectAttackAnu = dis.readShort();
      _orp.addRoleRes(8, _effectAttack, _effectAttackAnu);
      short _weaponType = dis.readShort();
      _orp.bytWeaponPart = ORole.transWeaponType(_weaponType);
    } else {
      _orp.addRoleRes(4, (short) - 1, (short) - 1);
    }
    Param.getInstance().IfLoad = true;
    return _orp;
  }

  public ONpc readNpcData(DataInputStream dis, short l) throws IOException {
    ONpc _orn = new ONpc();
    _orn.intUserId = dis.readInt();
    DebugFrame.getInstance().logIn("ID:" + _orn.intUserId);
    _orn.strOccupation = dis.readUTF();
    _orn.strNickName = dis.readUTF();
    DebugFrame.getInstance().logIn("昵称:" + _orn.strNickName);
    byte _bc = dis.readByte();
    if (_bc != 0 && _bc != ORPMe.ME.bytCountry) {
      _orn.blnCountry = false;
    } else {
      _orn.blnCountry = true;
    }
    _orn.strTALK = dis.readUTF();
    byte _chat = dis.readByte();
    if (_chat == 1) {
      String _str = dis.readUTF();
      if (Rms.bytEffect == 0) {++GameUI.getInstance().bytHaveNpcChat;
        _orn.setChat(_str);
      }
    }
    _orn.blnIsTalk = dis.readByte() == 1;
    byte _cellx = dis.readByte();
    byte _celly = dis.readByte();
    _orn.newPlayer(_orn.intUserId, _cellx, _celly);
    byte _getPic = dis.readByte();
    if (_getPic == 1) {
      short[] _p = new short[9];
      _p[0] = dis.readShort();
      _p[1] = dis.readShort();
      _p[2] = 0;
      _p[3] = dis.readByte();
      _p[4] = dis.readShort();
      _p[5] = dis.readByte();
      ImageManager.getInstance().addNpcImage(_p);
    }
    byte _picType = dis.readByte();
    DebugFrame.getInstance().logIn("NPC 动画类型  1- 静态图  2单心跳  3 多方向:" + _picType);
    short _picId = dis.readShort();
    short _anuid = dis.readShort();
    DebugFrame.getInstance().logIn("NPC _picId:" + _picId + "_anuid:" + _anuid);
    _orn.setRoleFrame(_orn.intUserId, _picId, _anuid, _picType == 3);
    Map.getInstance().bytsNpcXY[l][0] = _celly;
    Map.getInstance().bytsNpcXY[l][1] = _cellx;
    GameUI.getInstance().addObject(_orn);
    return _orn;
  }

  public void readMonsterData(DataInputStream dis, boolean _type) throws IOException {
    ORMonster _ors = new ORMonster();
    _ors.intUserId = dis.readInt();
    _ors.strNickName = dis.readUTF();
    DebugFrame.getInstance().logIn("加载怪物id = " + _ors.strNickName);
    _ors.shtLevel = dis.readShort();
    _ors.bytCountry = dis.readByte();
    _ors.blnCountry = _ors.bytCountry == ORPMe.ME.bytCountry;
    _ors.blnInitiative = dis.readByte() == 0;
    _ors.bytOccupation = dis.readByte();
    _ors.blnIsBoss = dis.readByte() == 2;
    _ors.bytPhyleType = dis.readByte();
    _ors.blnIsabsorb = dis.readByte() == 1;
    _ors.intHP = dis.readInt();
    _ors.intHPMax = dis.readInt();
    _ors.intMP = dis.readInt();
    _ors.intMPMax = dis.readInt();
    byte _cellx = dis.readByte();
    byte _celly = dis.readByte();
    _ors.newPlayer(_cellx, _celly);
    byte _direction = dis.readByte();
    _ors.bytDirection = _direction;
    byte _isExist = dis.readByte();
    if (_isExist == 1) {
      short[] _p = new short[11];
      _p[0] = dis.readShort();
      _p[1] = dis.readShort();
      _p[2] = 0;
      _p[3] = dis.readByte();
      _p[4] = dis.readShort();
      _p[5] = dis.readByte();
      ImageManager.getInstance().addMonsterImage(_p);
      this.readSprite(dis, 3, _ors.intUserId, _p[0], _p[1], "orge");
    }
    short _picID = dis.readShort();
    short _anuID = dis.readShort();
    DebugFrame.getInstance().logIn("_picID:" + _picID);
    DebugFrame.getInstance().logIn("_anuID:" + _anuID);
    _ors.setRoleFrame(_ors.intUserId, _picID, _anuID);
    GameUI.getInstance().addObject(_ors);
    _ors.blnIsAttack = _ors.bytCountry != ORPMe.ME.bytCountry;
    String _str = null;
    if (_str != null) {
      _ors.setChat((String) _str);
      GameUI.getInstance().blnHaveMonsterChat = true;
    }
    _ors.pushTask((byte) 0, _direction);
    if (_type) {
      byte isSee = dis.readByte();
      if (isSee == 0) {
        _ors.pushTask((byte) 3, (byte) 4);
      }
    }
  }

  public void readOtherData(DataInputStream dis) throws IOException {
    short _otherPlayerNum = dis.readShort();

    if (_otherPlayerNum > 0) {
      for (short i = 0; i < _otherPlayerNum; ++i) {
        this.readPlayerData(dis, true);
      }
    }
    if (Macro.BLN_LEVEL_FUNCTION_EQUIP) {
      ResPoolLevelFunction.getInstance().LevelFunction_update((byte) 1);
    }
    if (Macro.BLN_LEVEL_FUNCTION_WEAPON) {
      ResPoolLevelFunction.getInstance().LevelFunction_update((byte) 2);
    }
    byte _PicNum = dis.readByte();
    if (_PicNum > 0) {
      for (byte l = 0; l < _PicNum; ++l) {
        short[] _p = new short[] {
          dis.readShort(),
          dis.readShort(),
          0,
          dis.readByte(),
          dis.readShort(),
          dis.readByte()
        };
        ImageManager.getInstance().addNpcImage(_p);
      }
    }
    short _NpcNum = dis.readShort();
    short _monsterNum;
    if (_NpcNum > 0) {
      GameControl.getInstance().initCreateNpc(_NpcNum);
      for (_monsterNum = 0; _monsterNum < _NpcNum; ++_monsterNum) {
        this.readNpcData(dis, _monsterNum);
      }
      if (Macro.BLN_ACCERATE_NPC_TASK && Param.getInstance().htRoleNPC != null && !Param.getInstance().htRoleNPC.isEmpty()) {
        Enumeration e = Param.getInstance().htRoleNPC.elements();
        while (e.hasMoreElements()) {
          ONpc on = (ONpc) e.nextElement();
          if (Macro.BLN_ACCERATE_NPC_TASK && on != null) {
            NetSend.getInstance().sendNpcOption(on.intUserId);
          }
        }
      }
    }
    _PicNum = dis.readByte();
    if (_PicNum > 0) {
      for (byte l = 0; l < _PicNum; ++l) {
        short[] _p = new short[] {
          dis.readShort(),
          dis.readShort(),
          0,
          dis.readByte(),
          dis.readShort(),
          dis.readByte()
        };
        ImageManager.getInstance().addMonsterImage(_p);
      }
    }
    _monsterNum = dis.readShort();
    if (_monsterNum > 0) {
      Param.getInstance().htRoleMonster = new Hashtable(_monsterNum);
      for (short n = 0; n < _monsterNum; ++n) {
        this.readMonsterData(dis, true);
      }
    }
  }

  public void readDefaultPlayerEquip(DataInputStream dis) throws IOException {
    int weapon;
    for (weapon = 0; weapon < 4; ++weapon) {
      byte occIndex = dis.readByte();
      Macro.GAME_UI_LEVEL_DEFAULT_EQUIP[occIndex - 1][0] = dis.readShort();
      Macro.GAME_UI_LEVEL_DEFAULT_EQUIP[occIndex - 1][0] = dis.readShort();
    }
    for (weapon = 0; weapon < 5; ++weapon) {
      short WeaponType = (short)(dis.readShort() - 601);
      Macro.GAME_UI_LEVEL_DEFAULT_WEAPON_RES[WeaponType][0] = dis.readShort();
      Macro.GAME_UI_LEVEL_DEFAULT_WEAPON_RES[WeaponType][0] = dis.readShort();
    }
  }

  public PackageObject readBookData(DataInputStream dis) throws IOException {
    PackageObject po = new PackageObject();
    po.intId = dis.readInt();
    if (po.intId > 0) {
      po.shtIcon = dis.readShort();
      po.bytQuality = dis.readByte();
      po.shtAddition = dis.readShort();
      po.strName = dis.readUTF();
      po.strInfo = dis.readUTF();
      GameUI.getInstance().addObjectImg(po.shtIcon, "prop");
    }
    Param.getInstance().vSkillBook.addElement(po);
    return po;
  }

  public SkillObject readActiveSkillData(DataInputStream dis) throws IOException {
    SkillObject so = new SkillObject();
    so.blnPassivity = false;
    so.intId = dis.readInt();
    so.strName = dis.readUTF();
    so.bytLv = dis.readByte();
    so.bytRank = dis.readByte();
    so.shtIcon = dis.readShort();
    so.strInfo = dis.readUTF();
    byte isNextSkill = dis.readByte();
    if (isNextSkill == 1) {
      so.strNextInfo = dis.readUTF();
    } else {
      so.strNextInfo = "";
    }
    so.bytNeedPoints = dis.readShort();
    so.intNeedMoney = dis.readInt();
    so.bytCorrOcc = dis.readByte();
    ORPMe.ME.setOccupation(so.bytCorrOcc);
    so.bytSkillType = dis.readByte();
    so.shtCDType = dis.readShort();
    so.intCDTimeMax = dis.readInt() * 1000;
    so.intCDTime = dis.readInt() * 1000;
    so.shtUseTime = dis.readShort();
    SkillObject.resetMagicContinuous(so);
    byte len = dis.readByte();
    so.shtWeapon = new short[len];
    for (int i = 0; i < len; ++i) {
      so.shtWeapon[i] = ORole.transWeaponType(dis.readShort());
    }
    so.bytSelect = dis.readByte();
    so.bytUserType = dis.readByte();
    so.bytAtkDistance = dis.readByte();
    so.shtHP = dis.readShort();
    so.byteActive = 0;
    short _mp = dis.readShort();
    byte _fp = dis.readByte();
    byte _gp = dis.readByte();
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
    so.bytSkillPicId = dis.readShort();
    so.bytSkillAnuId = dis.readShort();
    so.bytRoleAction = dis.readByte();
    so.byteLayer = dis.readByte();
    so.bytDisplayPosYOffType = dis.readByte();
    so.blnSkillMultiAnimation = dis.readByte() == 1;
    Param.getInstance().vSkillList.addElement(so);
    return so;
  }

  public void readPassiveSkillData(DataInputStream dis) throws IOException {
    SkillObject so = new SkillObject();
    so.blnPassivity = true;
    so.intId = dis.readInt();
    so.strName = dis.readUTF();
    so.bytLv = dis.readByte();
    so.bytRank = dis.readByte();
    so.shtIcon = dis.readShort();
    so.strInfo = dis.readUTF();
    byte isNextSkill = dis.readByte();
    if (isNextSkill == 1) {
      so.strNextInfo = dis.readUTF();
    } else {
      so.strNextInfo = "";
    }
    so.bytNeedPoints = dis.readShort();
    so.intNeedMoney = dis.readInt();
    so.bytCorrOcc = dis.readByte();
    ORPMe.ME.setOccupation(so.bytCorrOcc);
    Param.getInstance().vSkillPassivityList.addElement(so);
  }

  public MenuObject readMenuListData(DataInputStream dis, byte _typeNum, MenuObject _mo, boolean isSimulater) throws IOException {
    Param.getInstance().intNpcNum = 0;
    if (_mo == null) {
      _mo = new MenuObject();
    }
    if (_typeNum == 3) {
      _mo.bytType = 1;
      _mo.strInfo = dis.readUTF();
    } else if (_typeNum == 4) {
      _mo.bytType = 5;
      _mo.strInfo = dis.readUTF();
      if (!isSimulater) {
        Param.getInstance().strNpcInputTitle = _mo.strInfo;
      }
      _mo.intMin = dis.readByte();
      if (!isSimulater) {
        Param.getInstance().bytNpcInputMin = (byte) _mo.intMin;
      }
      _mo.intMax = dis.readByte();
      if (!isSimulater) {
        Param.getInstance().bytNpcInputMax = (byte) _mo.intMax;
      }
    } else if (_typeNum == 5) {
      _mo.bytType = 4;
      byte _type = dis.readByte();
      _mo.strInfo = dis.readUTF();
      if (_type == 1) {
        _mo.intMin = dis.readInt();
        _mo.intMax = dis.readInt();
      } else {
        _mo.intMin = -1;
        _mo.intMax = -1;
      }
    }
    return _mo;
  }

    /** Chu Trung (client khong co font) -> coi nhu ten rong. */
  private static boolean hasCjk(String s) {
    for (int k = 0; k < s.length(); ++k) if (s.charAt(k) >= 0x2E80) return true;
    return false;
  }

  public Hashtable readPackageData(DataInputStream dis, byte _readType, boolean _bln) throws IOException {
    DebugFrame.getInstance().logIn("readPackageData：" + _readType);
    byte _objectNum = dis.readByte();
    if (_objectNum == 0) {
      return null;
    } else {
      Hashtable _package = new Hashtable(_objectNum);
      PackageObject po;
      byte i;
      if (_readType == 1) {
        for (i = 0; i < _objectNum; ++i) {
          po = this.readMeEquipData(dis);
          _package.put(new Integer(po.intPOindex), po);
        }
      } else if (_readType == 2) {
        for (i = 0; i < _objectNum; ++i) {
          po = this.readNpcEquipData(dis);
          _package.put(new Integer(po.intPOindex), po);
        }
      } else if (_readType == 3) {
        for (i = 0; i < _objectNum; ++i) {
          po = this.readMeGoodsData(dis, true);
          _package.put(new Integer(po.intPOindex), po);
        }
      } else if (_readType == 4) {
        for (i = 0; i < _objectNum; ++i) {
          po = this.readNpcGoodsData(dis);
          _package.put(new Integer(po.intPOindex), po);
        }
      } else if (_readType == 5) {
        for (i = 0; i < _objectNum; ++i) {
          po = this.readNpcDepotData(dis);
          _package.put(new Integer(po.intPOindex), po);
        }
      } else if (_readType == 6) {
        for (i = 0; i < _objectNum; ++i) {
          po = this.readDealGoodsData(dis, true);
          _package.put(new Integer(po.intPOindex), po);
        }
      } else if (_readType == 7) {
        for (i = 0; i < _objectNum; ++i) {
          po = this.readDealGoodsData(dis, false);
          _package.put(new Integer(po.intPOindex), po);
        }
      }
      return _package;
    }
  }

  public PackageObject readMeEquipData(DataInputStream dis) throws IOException {
    PackageObject po = new PackageObject();
    po.intPOindex = dis.readByte();
    po.intId = dis.readInt();
    po.shtIcon = dis.readShort();
    po.strName = dis.readUTF();
    DebugFrame.getInstance().logIn("名称：" + po.strName + " === " + po.shtIcon + "   ==== " + po.intPOindex);
    byte _partType = dis.readByte();
    this.readPropAttribute(dis, po, _partType);
    return po;
  }

  public PackageObject readMeGoodsData(DataInputStream dis, boolean _bln) throws IOException {
    try {
      PackageObject po = new PackageObject();
      po.intPOindex = dis.readByte();
      po.intId = dis.readInt();
      po.byteEquipType = -1;
      po.shtIcon = dis.readShort();
      po.strName = dis.readUTF();
      po.bytQuality = dis.readByte();
      po.intColor = Macro.INT_PROP_COLOR[po.bytQuality];
      po.shtPOnum = dis.readShort();
      po.bytPOnumMax = dis.readByte();
      po.intPrice = dis.readInt();
      po.shtLevel = dis.readShort();
      po.strInfo = dis.readUTF();
      po.bytOperation = dis.readByte();
      if (_bln) {
        po.blnUse = dis.readByte() == 1;
        po.bytKey = dis.readByte();
      }
      return po;
    } catch(Exception var4) {
      var4.printStackTrace();
      return null;
    }
  }

  public MakeObject readMakeObject(DataInputStream dis) throws IOException {
    MakeObject _mo = new MakeObject();
    _mo.intId = dis.readInt();
    _mo.shtIcon = dis.readShort();
    _mo.strName = dis.readUTF();
    byte _bytQuality = dis.readByte();
    _mo.intColor = Macro.INT_PROP_COLOR[_bytQuality];
    _mo.bytType = dis.readByte();
    return _mo;
  }

  public PackageObject readNpcEquipData(DataInputStream dis) throws IOException {
    PackageObject po = new PackageObject();
    po.intPOindex = dis.readByte();
    po.intId = dis.readInt();
    po.shtIcon = dis.readShort();
    po.strName = dis.readUTF();
    this.get(dis, po);
    po.bytIsBind = dis.readByte();
    po.bytSeal = dis.readByte();
    po.shtStamina = dis.readShort();
    po.shtPOnum = dis.readShort();
    po.bytPOnumMax = dis.readByte();
    po.intPrice = dis.readInt();
    po.intPaiMaiPrice = po.intPrice;
    return po;
  }

  public MakeObject readMakeDatum(DataInputStream dis) throws IOException {
    MakeObject _mo = new MakeObject();
    short _materialNum = dis.readByte();
    _mo.shtMaterialNameIcon = new short[_materialNum];
    _mo.strMaterialName = new String[_materialNum];
    _mo.shtMaterialNum = new short[_materialNum];
    _mo.intMaterialColor = new int[_materialNum];
    _mo.shtNowNum = new short[_materialNum];
    for (int k = 0; k < _materialNum; ++k) {
      _mo.shtMaterialNameIcon[k] = dis.readShort();
      GameUI.getInstance().addObjectImg(_mo.shtMaterialNameIcon[k], "prop");
      _mo.strMaterialName[k] = dis.readUTF();
      _mo.shtMaterialNum[k] = dis.readShort();
      byte _bytQuality = dis.readByte();
      _mo.intMaterialColor[k] = Macro.INT_PROP_COLOR[_bytQuality];
      _mo.shtNowNum[k] = dis.readShort();
    }
    return _mo;
  }

  public PackageObject readNpcGoodsData(DataInputStream dis) throws IOException {
    PackageObject po = new PackageObject();
    po.intPOindex = dis.readByte();
    po.intId = dis.readInt();
    po.shtIcon = dis.readShort();
    po.strName = dis.readUTF();
    po.bytQuality = dis.readByte();
    po.intColor = Macro.INT_PROP_COLOR[po.bytQuality];
    po.shtPOnum = dis.readShort();
    po.intPrice = dis.readInt();
    po.shtLevel = dis.readShort();
    po.bytPOnumMax = dis.readByte();
    po.bytBagPlace = po.bytPOnumMax;
    po.strInfo = dis.readUTF();
    return po;
  }

  public PackageObject readNpcDepotData(DataInputStream dis) throws IOException {
    PackageObject po = new PackageObject();
    po.intPOindex = dis.readByte();
    po.intId = dis.readInt();
    po.shtIcon = dis.readShort();
    po.shtLevel = dis.readShort();
    po.strName = dis.readUTF();
    byte _type = dis.readByte();
    if (_type == 2) {
      this.get(dis, po);
      po.bytIsBind = dis.readByte();
      po.bytSeal = dis.readByte();
      po.shtStamina = dis.readShort();
    } else {
      po.bytQuality = dis.readByte();
      po.intColor = Macro.INT_PROP_COLOR[po.bytQuality];
      po.strInfo = dis.readUTF();
    }
    po.shtPOnum = dis.readShort();
    po.bytOperation = 1;
    return po;
  }

  public PackageObject readDealGoodsData(DataInputStream dis, boolean _bln) throws IOException {
    PackageObject po = new PackageObject();
    po.intPOindex = dis.readByte();
    po.intId = dis.readInt();
    po.shtIcon = dis.readShort();
    DebugFrame.getInstance().logIn("_PicId=" + po.intId);
    po.strName = dis.readUTF();
    if (_bln) {
      byte _partType = dis.readByte();
      this.readPropAttribute(dis, po, _partType);
    } else {
      po.bytQuality = dis.readByte();
      po.intColor = Macro.INT_PROP_COLOR[po.bytQuality];
      po.shtPOnum = dis.readShort();
      po.strInfo = dis.readUTF();
      po.bytOperation = dis.readByte();
      po.byteEquipType = -1;
    }
    return po;
  }

  public void readMenuOptionData(DataInputStream dis, MenuObject mo) throws IOException {
    byte _menuNum = dis.readByte();
    String[] _menuName = new String[_menuNum];
    MenuObject[][] _nextMenu = new MenuObject[_menuNum][];
    for (byte i = 0; i < _menuNum; ++i) {
      _menuName[i] = dis.readUTF();
      byte _nextMenuNum = dis.readByte();
      if (_nextMenuNum > 0) {
        _nextMenu[i] = new MenuObject[_nextMenuNum];
        for (byte l = 0; l < _nextMenuNum; ++l) {
          byte _nextMenutype = dis.readByte();
          MenuObject _tmo = this.readMenuListData(dis, _nextMenutype, (MenuObject) null, false);
          if (_tmo != null) {
            _nextMenu[i][l] = _tmo;
          }
        }
      }
    }
    mo.strOption = _menuName;
    mo.vNextMenu = _nextMenu;
  }

  public void readTaskData(DataInputStream dis, boolean _type) throws IOException {
    Task _t = new Task();
    _t.intUserId = dis.readInt();
    _t.strNickName = dis.readUTF();
    DebugFrame.getInstance().logIn("Name:" + _t.strNickName);
    if (_type) {
      _t.strInfo = dis.readUTF();
      _t.bytTaskType = 0;
      _t.strOption = dis.readUTF();
    } else {
      _t.strInfo = null;
      _t.bytTaskType = 1;
    }
    byte _x = dis.readByte();
    byte _y = dis.readByte();
    _t.newTask(_x, _y);
    short _picId = dis.readShort();
    DebugFrame.getInstance().logIn("_picId" + _picId);
    _t.setTaskPic(_picId);
    GameUI.getInstance().addObject(_t);
  }

  public void readMosterBox(DataInputStream dis) throws IOException {
    int _id = dis.readInt();
    int _monsterid = dis.readInt();
    byte _pick = dis.readByte();
    byte _tileX = dis.readByte();
    byte _tileY = dis.readByte();
    Box box = new Box();
    box.newBox(_id, _tileX, _tileY, (byte) 1);
    box.intMonsterId = _monsterid;
    if (_monsterid != 0 && Param.getInstance().htRoleMonster != null && Param.getInstance().htRoleMonster.containsKey(new Integer(_monsterid))) { ((ORMonster) Param.getInstance().htRoleMonster.get(new Integer(_monsterid))).blnHaveBox = true;
    }
    box.setBoxState(_pick == 1);
    GameUI.getInstance().addVObject(box);
  }

  public void readWorldBox(DataInputStream dis) throws IOException {
    Box box = new Box();
    int id = dis.readInt();
    byte _tileX = dis.readByte();
    byte _tileY = dis.readByte();
    box.newBox(id, _tileX, _tileY, (byte) 2);
    box.setBoxState(true);
    box.bytBoxType = 2;
    GameUI.getInstance().addVObject(box);
  }

  public QSprite readSprite(DataInputStream dis, int poolType, int userId, short _pngid, short _anuid, String _path) throws IOException {
    return ImageManager.loadSpriteById(poolType, ImageManager.EncodespriteId(String.valueOf(userId), String.valueOf(_pngid)), String.valueOf(_anuid), String.valueOf(_pngid), _path);
  }

  public void updatePackageGoods(DataInputStream dis) throws IOException {
    byte _packageType = dis.readByte();
    byte _index = dis.readByte();
    short _num = dis.readShort();
    boolean _this = false;
    boolean _bln = false;
    if (_packageType == 36) {
      _this = GameUI.getInstance().checkMeMenuUi(36);
    } else if (_packageType == 37) {
      _this = GameUI.getInstance().checkMeMenuUi(37);
    } else if (_packageType == 38) {
      _this = GameUI.getInstance().checkMeMenuUi(38);
    } else if (_packageType == 39) {
      _this = GameUI.getInstance().checkMeMenuUi(39);
      _bln = Param.getInstance().hPackage != null;
    }
    if ((_this || _bln) && Param.getInstance().hPackage != null) {
      if (_num == 0) {
        this.clearTwoRect();
        Param.getInstance().hPackage.remove(new Integer(_index));
        if (Param.getInstance().hPackage.isEmpty()) {
          Param.getInstance().hPackage = null;
        }
      } else if (Param.getInstance().hPackage.containsKey(new Integer(_index))) { ((PackageObject) Param.getInstance().hPackage.get(new Integer(_index))).shtPOnum = _num;
      }
      if (_this) {
        MenuUI.getInstance().setInfoContent(Param.getInstance().hPackage, MenuUI.getInstance().getPropRectMove());
      }
    }
  }

  public void npcMenu(DataInputStream dis) throws IOException {
    try {
      int _npcId = dis.readInt();
      int _menuID = dis.readInt();
      byte _step = dis.readByte();
      byte _type = dis.readByte();
      DebugFrame.getInstance().logIn("与NPC:" + _npcId + "发生交互,弹出框类型:" + _type + "  层次：" + _step + "  编号：" + _menuID);
      MenuObject mo = new MenuObject();
      mo.intOptionId = _menuID;
      mo.bytStep = _step;
      boolean _this = true;
      byte _num;
      byte l;
      byte _nextMenutype;
      String[] _str;
      byte _occu;
      if (_type == 1) {
        _num = dis.readByte();
        if (_num != 0) {
          _str = new String[_num];
          int[] _int = new int[_num];
          short[] _icon = new short[_num];
          MenuObject[][] _nextMenu = new MenuObject[_num][];
          l = 0;
          while (true) {
            if (l >= _num) {
              if (Param.getInstance().oSelectNpc != null) {
                _this = GameUI.getInstance().checkNpcMenuUi(_npcId, mo.intOptionId);
                if (_this) {
                  mo.bytType = 10;
                  mo.strOption = _str;
                  mo.intsOptionId = _int;
                  mo.shtIcon = _icon;
                  mo.vNextMenu = _nextMenu;
                }
              }
              break;
            }
            _int[l] = dis.readInt();
            _icon[l] = dis.readShort();
            _str[l] = dis.readUTF();
            _nextMenutype = dis.readByte();

            if (_nextMenutype > 0) {
              _nextMenu[l] = new MenuObject[_nextMenutype];
              int start = 0;
              for (start = 0; start < _nextMenutype; ++start) {
                _occu = dis.readByte();
                MenuObject _tmo = this.readMenuListData(dis, _occu, (MenuObject) null, false);
                if (_tmo != null) {
                  _nextMenu[l][start] = _tmo;
                }
              }
            }++l;
          }
        }
      } else {
        MenuObject _tmo;
        MenuObject[][] _nextMenu;
        int i;
        if (_type == 2) {
          mo.strInfo = dis.readUTF();
          _num = dis.readByte();
          _str = new String[_num];
          _nextMenu = new MenuObject[_num][];
          i = 0;
          while (true) {
            if (i >= _num) {
              _this = GameUI.getInstance().checkNpcMenuUi(_npcId, mo.intOptionId);
              if (_this) {
                mo.bytType = 11;
                mo.strOption = _str;
                mo.vNextMenu = _nextMenu;
              }
              break;
            }
            _str[i] = dis.readUTF();
            i = dis.readByte();
            if (i > 0) {
              _nextMenu[i] = new MenuObject[i];
              for (l = 0; l < i; ++l) {
                _nextMenutype = dis.readByte();
                _tmo = this.readMenuListData(dis, _nextMenutype, (MenuObject) null, false);
                if (_tmo != null) {
                  _nextMenu[i][l] = _tmo;
                }
              }
            }++i;
          }
        } else if (_type == 3) {
          this.readMenuListData(dis, _type, mo, false);
        } else if (_type == 4) {
          this.readMenuListData(dis, _type, mo, false);
        } else if (_type == 5) {
          this.readMenuListData(dis, _type, mo, false);
        } else {
          byte _page;
          byte _SelectNum;
          if (_type == 6) {
            Hashtable hNpcBarList;
            if (mo.bytStep == 10) {
              if (Param.getInstance().hNpcOursPackTable == null) {
                Param.getInstance().hNpcOursPackTable = new Hashtable();
                Param.getInstance().npcShopOursTabArray = new String[1];
                Param.getInstance().npcShopOursNumPack = new byte[1];
              }
              _num = dis.readByte();
              _SelectNum = dis.readByte();
              hNpcBarList = this.readPackageData(dis, _num, true);
              this.readMenuOptionData(dis, mo);
              _this = GameUI.getInstance().checkNpcMenuUi(_npcId, mo.intOptionId);
              if (_this) {
                Param.getInstance().hNpcStorageBoxMaxNum = _SelectNum;
                if (hNpcBarList != null) {
                  Enumeration e = hNpcBarList.elements();
                  while (e.hasMoreElements()) {
                    GameUI.getInstance().addObjectImg(((PackageObject) e.nextElement()).shtIcon, "prop");
                  }
                }
                this.clearTwoRect();
                Param.getInstance().hNpcStorage = hNpcBarList;
                mo.bytType = 13;
              }
            } else {
              Enumeration e;
              Hashtable _h;
              String[] _temp;
              if (mo.bytStep == 2) {
                Param.getInstance().hNpcOursPackTable = new Hashtable();
                Param.getInstance().npcShopOursTabArray = new String[1];
                Param.getInstance().npcShopOursNumPack = new byte[1];
                _num = dis.readByte();
                _SelectNum = dis.readByte();
                hNpcBarList = null;
                i = dis.readByte();
                if (i > 0) {
                  hNpcBarList = new Hashtable(i);
                  _temp = new String[i];
                  for (int ti = 0; ti < i; ++ti) {
                    String tabName = dis.readUTF();
                    Hashtable hPackage = this.readPackageData(dis, _num, true);
                    if (tabName == null || tabName.trim().length() == 0 || hasCjk(tabName)) {
                      // server gui ten tab rong: dat theo loai mon dau tien, khong co thi "Trang N"
                      tabName = null;
                      if (hPackage != null && !hPackage.isEmpty()) {
                        Object f = hPackage.get(new Integer(0));
                        if (f == null) f = hPackage.elements().nextElement();
                        if (f instanceof PackageObject) tabName = common.PopupDialog.partName((PackageObject) f);
                      }
                      if (tabName == null) tabName = "Trang " + (ti + 1);
                    }
                    _temp[ti] = tabName;
                    hNpcBarList.put(new Integer(ti), hPackage);
                  }
                  Param.getInstance().npcShopBarTabArray = _temp;
                }
                this.readMenuOptionData(dis, mo);
                _this = GameUI.getInstance().checkNpcMenuUi(_npcId, mo.intOptionId);
                if (_this) {
                  model.ONpc _shopNpc = GameUI.getInstance().getNpc(_npcId);
                  Param.getInstance().shopNpcName = _shopNpc != null ? _shopNpc.getNpcName() : null;
                  Param.getInstance().packageBoxMaxNum = _SelectNum;
                  if (hNpcBarList != null) {
                    i = 0;   // bien dem dang giu so tab -> truoc day vong tai icon khong chay, hang hien dau "?"
                    while (true) {
                      if (i >= hNpcBarList.size()) {
                        this.clearTwoRect();
                        Param.getInstance().hNpcBarPackTable = hNpcBarList;
                        break;
                      }
                      _h = (Hashtable) hNpcBarList.get(new Integer(i));
                      if (_h != null) {
                        e = _h.elements();
                        while (e.hasMoreElements()) {
                          GameUI.getInstance().addObjectImg(((PackageObject) e.nextElement()).shtIcon, "prop");
                        }
                      }++i;
                    }
                  }
                }
              } else if (mo.bytStep == 3 || mo.bytStep == 21 || mo.bytStep == 22 || mo.bytStep == 23 || mo.bytStep == 24 || mo.bytStep == 25) {
                _num = dis.readByte();
                String tabName = dis.readUTF();
                _page = dis.readByte();
                i = 0;
                if (Param.getInstance().npcShopOursTabArray != null) {
                  if (Param.getInstance().npcShopOursTabArray[0] == null) {
                    Param.getInstance().npcShopOursTabArray[0] = tabName;
                  } else {
                    _temp = Param.getInstance().npcShopOursTabArray;
                    i = this.hasData(_temp, tabName);
                    if (i == -1) {
                      String[] _tempAarry = new String[_temp.length + 1];
                      System.arraycopy(_temp, 0, _tempAarry, 0, _temp.length);
                      _tempAarry[_temp.length] = tabName;
                      Param.getInstance().npcShopOursTabArray = _tempAarry;
                    } else {
                      Param.getInstance().npcBarSelectIndex = i;
                    }
                  }
                }
                if (Param.getInstance().npcShopOursNumPack != null) {
                  if (Param.getInstance().npcShopOursNumPack[0] == 0) {
                    Param.getInstance().npcShopOursNumPack[0] = _page;
                  } else {
                    byte[] _tempByte = Param.getInstance().npcShopOursNumPack;
                    if (i == -1) {
                      Param.getInstance().npcShopOursNumPack = new byte[_tempByte.length + 1];
                      System.arraycopy(_tempByte, 0, Param.getInstance().npcShopOursNumPack, 0, _tempByte.length);
                      Param.getInstance().npcShopOursNumPack[_tempByte.length] = _page;
                    }
                  }
                }
                _h = new Hashtable(1);
                _h = this.readPackageData(dis, _num, true);
                if (_h != null) {
                  _h = _h;
                }
                this.readMenuOptionData(dis, mo);
                _this = GameUI.getInstance().checkNpcMenuUi(_npcId, mo.intOptionId);
                if (_this) {
                  Param.getInstance().packageBoxMaxNum = _page;
                  if (_h != null) {
                    e = _h.elements();
                    while (e.hasMoreElements()) {
                      GameUI.getInstance().addObjectImg(((PackageObject) e.nextElement()).shtIcon, "prop");
                    }
                  }
                  this.clearTwoRect();
                  // tab tui khong co do: _h = null -> Hashtable.put(null) nem NPE, bo do phan con lai cua goi tin
                  Param.getInstance().hNpcOursPackTable.put(tabName, _h != null ? _h : new Hashtable(1));
                  mo.bytType = 13;
                }
              }
            }
          } else {
            Vector _temp;
            if (_type == 8) {
              _num = dis.readByte();
              _temp = null;
              if (_num > 0) {
                _temp = new Vector(_num);
                for (_page = 0; _page < _num; ++_page) {
                  SkillObject _so = new SkillObject();
                  _so.intId = dis.readInt();
                  _so.strName = dis.readUTF();
                  _so.bytLv = dis.readByte();
                  _so.shtIcon = dis.readShort();
                  _so.strInfo = dis.readUTF();
                  _so.intCDTime = dis.readInt();
                  _temp.addElement(_so);
                }
              } else {
                DCanvas.getInstance().addInformation("Không có kỹ năng để học");
              }
              this.readMenuOptionData(dis, mo);
              _this = GameUI.getInstance().checkNpcMenuUi(_npcId, mo.intOptionId);
              if (_this) {
                if (_temp != null) {
                  for (_page = 0; _page < _temp.size(); ++_page) {
                    GameUI.getInstance().addObjectImg(((SkillObject) _temp.elementAt(_page)).shtIcon, "prop");
                  }
                }
                this.clearTwoRect();
                Param.getInstance().vCommonList = _temp;
                mo.bytType = 12;
              }
            } else if (_type == 9) {
              _num = dis.readByte();
              int _id = dis.readInt();
              _page = dis.readByte();
              if (Param.getInstance().hPackage != null) {
                if (_id == ((PackageObject) Param.getInstance().hPackage.get(new Integer(_num))).intId) {
                  if (_page == 0) {
                    this.clearTwoRect();
                    Param.getInstance().hPackage.remove(new Integer(_num));
                  } else { ((PackageObject) Param.getInstance().hPackage.get(new Integer(_num))).shtPOnum = _page;
                  }
                }
                if (DCanvas.getInstance().UMenu != null) {
                  MenuUI.getInstance().setInfoContent(Param.getInstance().hPackage, MenuUI.getInstance().getPropRectMove());
                }
              }
              _this = false;
            } else {
              short _nowNum;
              PackageObject _po;
              if (_type == 10) {
                _nowNum = dis.readShort();
                Param.getInstance().shtNoncePage = _nowNum;
                _SelectNum = dis.readByte();
                _temp = null;
                if (_SelectNum > 0) {
                  _temp = new Vector(_SelectNum);
                  for (i = 0; i < _SelectNum; ++i) {
                    _po = new PackageObject();
                    _po.intId = dis.readInt();
                    _po.shtIcon = dis.readShort();
                    _po.strName = dis.readUTF();
                    _po.shtPOnum = dis.readShort();
                    _po.intPaiMaiPrice = dis.readInt();
                    l = dis.readByte();
                    if (l == 3) {
                      _po.strInfo = dis.readUTF();
                      _po.bytQuality = dis.readByte();
                      _po.intColor = Macro.INT_PROP_COLOR[_po.bytQuality];
                      _po.shtLevel = dis.readShort();
                    } else {
                      this.readPropAttribute(dis, _po, l);
                    }
                    _temp.addElement(_po);
                  }
                } else {
                  DCanvas.getInstance().addInformation("Không tìm thấy mục tiêu");
                }
                this.readMenuOptionData(dis, mo);
                _this = GameUI.getInstance().checkNpcMenuUi(_npcId, mo.intOptionId);
                if (_this) {
                  if (_temp != null) {
                    for (i = 0; i < _temp.size(); ++i) {
                      GameUI.getInstance().addObjectImg(((PackageObject) _temp.elementAt(i)).shtIcon, "prop");
                    }
                  }
                  this.clearTwoRect();
                  Param.getInstance().vCommonList = _temp;
                }
              } else if (_type == 11) {
                _nowNum = dis.readShort();
                Param.getInstance().shtNoncePage = _nowNum;
                _SelectNum = dis.readByte();
                _temp = null;
                GameUI.getInstance().blnNewMail = false;
                if (_SelectNum > 0) {
                  _temp = new Vector(_SelectNum);
                  for (i = 0; i < _SelectNum; ++i) {
                    _po = new PackageObject();
                    _po.intId = dis.readInt();
                    _po.strInfo = dis.readUTF();
                    _po.strTitle = dis.readUTF();
                    _po.strContent = dis.readUTF();
                    _po.bytType = dis.readByte();
                    _po.strDate = dis.readUTF();
                    _po.bytSign = dis.readByte();
                    if (_po.bytSign == 0) {
                      GameUI.getInstance().blnNewMail = true;
                    }
                    _po.shtIcon = dis.readShort();
                    if (_po.shtIcon != -1) {
                      GameUI.getInstance().addObjectImg(_po.shtIcon, "prop");
                    }
                    _po.strName = dis.readUTF();
                    _po.bytQuality = dis.readByte();
                    _po.intColor = Macro.INT_MAIL_COLOR[_po.bytSign];
                    _po.shtPOnum = dis.readShort();
                    _temp.addElement(_po);
                  }
                  this.readMenuOptionData(dis, mo);
                } else {
                  DCanvas.getInstance().addInformation("Hộp thư trống");
                }
                if (GameUI.getInstance().checkNpcMenuUi(_npcId, mo.intOptionId)) {
                  this.clearTwoRect();
                  Param.getInstance().bytNpcDataType = 6;
                  Param.getInstance().vCommonList = _temp;
                  mo.bytType = 16;
                }
              } else {
                if (_type == 12) {
                  MenuUI.getInstance().bytTaskTempMove = (byte) MenuUI.getInstance().shtOneMenuMove;
                  MenuUI.getInstance().bytTaskTempRoll = (byte) MenuUI.getInstance().shtOneMenuRoll;
                  TaskObject _toO = new TaskObject();
                  _toO.bytType = dis.readByte();
                  _toO.shtLevel = dis.readShort();
                  _toO.strName = dis.readUTF();
                  _toO.strInfo = dis.readUTF();
                  _toO.intMoney = dis.readInt();
                  _toO.intEXP = dis.readInt();
                  final byte _SelectNumw = dis.readByte();
                  if (_SelectNumw > 0) {
                    _toO.vSelectObject = new Hashtable(_SelectNumw);
                    for (byte i2 = 0; i2 < _SelectNumw; ++i2) {
                      final PackageObject _po2 = new PackageObject();
                      final int type = dis.readByte();
                      if (type == 0) {
                        _po2.intId = dis.readInt();
                        _po2.shtIcon = dis.readShort();
                        _po2.strName = dis.readUTF();
                        this.get(dis, _po2);
                        dis.readByte();
                        dis.readByte();
                        _po2.shtStaminaMax = dis.readShort();
                        _po2.shtPOnum = dis.readByte();
                        _po2.intPrice = dis.readInt();
                        _po2.shtLevel = dis.readShort();
                      } else if (type == 1) {
                        _po2.intId = dis.readInt();
                        _po2.strName = dis.readUTF();
                        _po2.bytQuality = dis.readByte();
                        _po2.shtIcon = dis.readShort();
                        _po2.strInfo = dis.readUTF();
                        _po2.shtPOnum = dis.readByte();
                        _po2.intPrice = dis.readInt();
                        _po2.shtLevel = dis.readShort();
                      }
                      _toO.vSelectObject.put(new Integer(i2), _po2);
                    }
                  }
                  final byte _NSelectNum = dis.readByte();
                  if (_NSelectNum > 0) {
                    _toO.vNSelectObject = new Hashtable(_NSelectNum);
                    for (i = 0; i < _NSelectNum; ++i) {
                      final PackageObject _pow = new PackageObject();
                      final int type2 = dis.readByte();
                      if (type2 == 0) {
                        _pow.shtIcon = dis.readShort();
                        _pow.strName = dis.readUTF();
                        this.get(dis, _pow);
                        dis.readByte();
                        dis.readByte();
                        _pow.shtStaminaMax = dis.readShort();
                        _pow.shtPOnum = dis.readByte();
                        _pow.intPrice = dis.readInt();
                        _pow.shtLevel = dis.readShort();
                      } else if (type2 == 1) {
                        _pow.strName = dis.readUTF();
                        _pow.bytQuality = dis.readByte();
                        _pow.shtIcon = dis.readShort();
                        _pow.strInfo = dis.readUTF();
                        _pow.shtPOnum = dis.readByte();
                        _pow.intPrice = dis.readInt();
                        _pow.shtLevel = dis.readShort();
                      }
                      _toO.vNSelectObject.put(new Integer(i), _pow);
                    }
                  }
                  final int _oSelectId = dis.readInt();
                  if (_oSelectId > 0) {
                    _toO.vOtherObject = new Hashtable(1);
                    final PackageObject _pwo = new PackageObject();
                    _pwo.strName = dis.readUTF();
                    _pwo.shtIcon = dis.readShort();
                    _pwo.strInfo = dis.readUTF();
                    _toO.vOtherObject.put(new Integer(1), _pwo);
                  }
                  _this = GameUI.getInstance().checkNpcMenuUi(_npcId, mo.intOptionId);
                  if (_this) {
                    this.clearTwoRect();
                    Param.getInstance().vCommonList = new Vector(1);
                    Param.getInstance().vCommonList.addElement(_toO);
                    MenuUI.getInstance().bytTaskTempMove = 0;
                    MenuUI.getInstance().strOneTitlestr = ((TaskObject) Param.getInstance().vCommonList.elementAt(0)).strName;
                    mo.bytType = 15;
                  }
                } else if (_type == 14) {
                  final byte _itemLength = dis.readByte();
                  _temp = null;
                  if (_itemLength > 0) {
                    _temp = new Vector(_itemLength);
                    for (l = 0; l < _itemLength; ++l) {
                      MakeObject _mo = new MakeObject();
                      _mo.intId = dis.readInt();
                      _mo.shtIcon = dis.readShort();
                      _mo.strName = dis.readUTF();
                      final byte _bytQuality = dis.readByte();
                      _mo.intColor = Macro.INT_PROP_COLOR[_bytQuality];
                      _mo.shtNum = dis.readShort();
                      _mo.strInfo = dis.readUTF();
                      _temp.addElement(_mo);
                    }
                  } else {
                    DCanvas.getInstance().addInformation("Không có vật phẩm trao đổi");
                  }
                  this.readMenuOptionData(dis, mo);
                  _this = GameUI.getInstance().checkNpcMenuUi(_npcId, mo.intOptionId);
                  if (_this) {
                    this.clearTwoRect();
                    if (_temp != null) {
                      for (_page = 0; _page < _temp.size(); ++_page) {
                        GameUI.getInstance().addObjectImg(((MakeObject) _temp.elementAt(_page)).shtIcon, "prop");
                      }
                    }
                    Param.getInstance().vCommonList = _temp;
                    mo.bytType = 17;
                  }
                } else if (_type == 15) {
                  final int _propID = dis.readInt();
                  final MakeObject _mo = this.readMakeDatum(dis);
                  _this = GameUI.getInstance().checkNpcMenuUi(_npcId, mo.intOptionId);
                  if (_this && ((MenuObject) Param.getInstance().vMenuMemory.elementAt(Param.getInstance().vMenuMemory.size() - 1)).bytType == 17) {
                    this.clearTwoRect();
                    MakeObject _moo = null;
                    for (i = 0; i < Param.getInstance().vCommonList.size(); ++i) {
                      if (_propID == ((MakeObject) Param.getInstance().vCommonList.elementAt(i)).intId) {
                        _moo = (MakeObject) Param.getInstance().vCommonList.elementAt(i);
                        break;
                      }
                    }
                    _moo.shtMaterialNameIcon = _mo.shtMaterialNameIcon;
                    _moo.strMaterialName = _mo.strMaterialName;
                    _moo.shtMaterialNum = _mo.shtMaterialNum;
                    _moo.intMaterialColor = _mo.intMaterialColor;
                    _moo.shtNowNum = _mo.shtNowNum;
                    MenuUI.getInstance().setExchangeSee(MenuUI.getInstance().getOneMove());
                  }
                  _this = false;
                } else {
                  byte _nextMenuNum;
                  if (_type == 16) {
                    final byte _numw = dis.readByte();
                    Vector _temp3 = null;
                    if (_numw > 0) {
                      _temp3 = new Vector(1, 1);
                      for (_page = 0; _page < _numw; ++_page) {
                        _po = new PackageObject();
                        _po.bytKey = dis.readByte();
                        _po.strName = dis.readUTF();
                        _po.shtIcon = dis.readShort();
                        _po.strPropName = dis.readUTF();
                        _nextMenuNum = 1;
                        this.readPropAttribute(dis, _po, _nextMenuNum);
                        _temp3.addElement(_po);
                      }
                    }
                    _this = GameUI.getInstance().checkNpcMenuUi(_npcId, mo.intOptionId);
                    if (_this) {
                      this.clearTwoRect();
                      Param.getInstance().vCommonList = _temp3;
                      mo.bytType = 18;
                    }
                  } else if (_type == 17) {
                    final short _nowNumw = dis.readShort();
                    ORPMe.ME.shtCNowNum = _nowNumw;
                    final short _allNum = dis.readShort();
                    byte _page2 = dis.readByte();
                    final byte _Allpage = dis.readByte();
                    ORPMe.ME.shtCAllNum = _allNum;
                    Vector _temp5 = null;
                    final byte _num4 = dis.readByte();
                    _temp5 = new Vector(1, 1);
                    for (_nextMenutype = 0; _nextMenutype < _num4; ++_nextMenutype) {
                      TeamObject _to = new TeamObject();
                      _to.intId = dis.readInt();
                      _to.strName = dis.readUTF();
                      _to.bytTroopRank = dis.readByte();
                      _to.blnIsOnLine = dis.readByte() == 1;
                      if (_to.blnIsOnLine) {
                        final byte _occus = dis.readByte();
                        _to.setOcc(_occus);
                        _to.shtLevel = dis.readShort();
                        _to.bytType = 1;
                        _to.blnIsMale = dis.readByte() == 1;
                      }
                      _temp5.addElement(_to);
                    }
                    this.readMenuOptionData(dis, mo);
                    _this = GameUI.getInstance().checkNpcMenuUi(_npcId, mo.intOptionId);
                    if (_this) {
                      this.clearTwoRect();
                      if (_page2 > _Allpage) {
                        _page2 = (byte) _Allpage;
                      }
                      Param.getInstance().shtNoncePage = _page2;
                      Param.getInstance().shtAllPage = (short) _Allpage;
                      Param.getInstance().vCommonList = _temp5;
                    }
                  } else if (_type == 18) {
                    final byte _n = dis.readByte();
                    final String[] _strs = new String[_n];
                    for (_page = 0; _page < _n; ++_page) {
                      _strs[_page] = dis.readUTF();
                    }
                    short num = dis.readShort();
                    Vector _temp6 = null;
                    if (num > 0) {
                      _temp6 = new Vector(1, 1);
                      for (i = 0; i < num; ++i) {
                        SkillObject _so = new SkillObject();
                        _so.intId = dis.readInt();
                        dis.readShort();
                        _so.strName = dis.readUTF();
                        _so.strPropName = dis.readUTF();
                        _so.shtIcon = dis.readShort();
                        _nextMenutype = dis.readByte();
                        _so.intCDTimeMax = Macro.INT_PROP_COLOR[_nextMenutype];
                        _so.bytType = dis.readByte();
                        int _price = dis.readInt();
                        _so.intCDTime = _price;
                        _so.bytKey = -1;
                        _temp6.addElement(_so);
                      }
                    }
                    this.readMenuOptionData(dis, mo);
                    _this = GameUI.getInstance().checkNpcMenuUi(_npcId, mo.intOptionId);
                    if (_this) {
                      this.clearTwoRect();
                      MenuUI.getInstance().setTitle(_strs);
                      Param.getInstance().vCommonList = _temp6;
                      mo.bytType = -12;
                    }
                  } else {
                    String[] _inputStr;
                    if (_type == 19) {
                      mo.strInfo = dis.readUTF();
                      final byte _numw = dis.readByte();
                      final String[] _stwr = new String[_numw];
                      final String[] _strmoney = new String[_numw];
                      final MenuObject[][] _nextMenu3 = new MenuObject[_numw][];
                      i = 0;
                      while (true) {
                        if (i >= _numw) {
                          _this = GameUI.getInstance().checkNpcMenuUi(_npcId, mo.intOptionId);
                          if (_this) {
                            mo.bytType = 11;
                            mo.strOption = _stwr;
                            mo.strOptionMoney = _strmoney;
                            mo.vNextMenu = _nextMenu3;
                          }
                          break;
                        }
                        _stwr[i] = dis.readUTF();
                        _strmoney[i] = dis.readUTF();
                        l = dis.readByte();
                        if (l > 0) {
                          _nextMenu3[i] = new MenuObject[l];
                          for (_nextMenutype = 0; _nextMenutype < l; ++_nextMenutype) {
                            _nextMenutype = dis.readByte();
                            _tmo = this.readMenuListData(dis, _nextMenutype, (MenuObject) null, false);
                            if (_tmo != null) {
                              _nextMenu3[i][_nextMenutype] = _tmo;
                            }
                          }
                        }++i;
                      }
                    } else if (_type == 20) {
                      if (mo.bytStep != 2) {
                        DebugFrame.getInstance().logIn("NPCMENU: 类型错误!!");
                      } else {
                        mo.strBakInfo = dis.readUTF();
                        mo.strInfo = dis.readUTF();
                        final byte _numw = dis.readByte();
                        final String[] _strw = new String[_numw];
                        final MenuObject[][] _nextMenu2 = new MenuObject[_numw][];
                        i = 0;
                        while (true) {
                          if (i >= _numw) {
                            _this = GameUI.getInstance().checkNpcMenuUi(_npcId, mo.intOptionId);
                            if (_this) {
                              mo.bytType = 14;
                              mo.strOption = _strw;
                              mo.vNextMenu = _nextMenu2;
                            }
                            break;
                          }
                          _strw[i] = dis.readUTF();
                          _nextMenuNum = 0;
                          if (_nextMenuNum > 0) {
                            _nextMenu2[i] = new MenuObject[_nextMenuNum];
                            for (l = 0; l < _nextMenuNum; ++l) {
                              _nextMenutype = dis.readByte();
                              _tmo = this.readMenuListData(dis, _nextMenutype, (MenuObject) null, false);
                              if (_tmo != null) {
                                _nextMenu2[i][l] = _tmo;
                              }
                            }
                          }++i;
                        }
                      }
                    } else if (_type == 22) {
                      if (mo.bytStep == 3) {
                        mo.strBakInfo = dis.readUTF();
                        mo.strInfo = dis.readUTF();
                        _num = 1;
                        _str = new String[_num];
                        _nextMenu = new MenuObject[_num][];
                        i = 0;
                        while (true) {
                          if (i >= _num) {
                            _this = GameUI.getInstance().checkNpcMenuUi(_npcId, mo.intOptionId);
                            if (_this) {
                              mo.bytType = 22;
                              mo.strOption = _str[0].equals("") ? null: _str;
                              mo.vNextMenu = _nextMenu;
                            }
                            break;
                          }
                          _str[i] = dis.readUTF();
                          _nextMenuNum = 0;
                          if (_nextMenuNum > 0) {
                            _nextMenu[i] = new MenuObject[_nextMenuNum];
                            for (l = 0; l < _nextMenuNum; ++l) {
                              _nextMenutype = dis.readByte();
                              _tmo = this.readMenuListData(dis, _nextMenutype, (MenuObject) null, false);
                              if (_tmo != null) {
                                _nextMenu[i][l] = _tmo;
                              }
                            }
                          }++i;
                        }
                      }
                    } else if (_type == 21) {
                      mo.strInfo = dis.readUTF();
                      _num = dis.readByte();
                      byte[] _inputLength = new byte[_num];
                      _inputStr = new String[_num];
                      for (i = 0; i < _num; ++i) {
                        _inputLength[i] = dis.readByte();
                        _inputStr[i] = dis.readUTF();
                      }
                      _this = GameUI.getInstance().checkNpcMenuUi(_npcId, mo.intOptionId);
                      if (_this) {
                        mo.bytType = 23;
                        mo.strInfoArray = _inputStr;
                        mo.intMaxArray = _inputLength;
                      }
                    }
                  }
                }
              }
            }
          }
        }
      }
      if (Param.getInstance().oSelectNpc != null && _this && GameUI.getInstance().checkNpcMenuUi(_npcId, mo.intOptionId)) {
        this.clearTwoRect();
        GameUI.getInstance().pushNpcMenu(mo);
      }
      Param.getInstance().blnNpcOptionWork = true;
    } catch(Exception var18) {
      var18.printStackTrace();
    }
  }

  public void updatePackageEquip(DataInputStream dis) throws IOException {

    byte _packageType = dis.readByte();
    byte _operateType = dis.readByte();
    DebugFrame.getInstance().logIn("updatePackageEquip：_operateType: " + _operateType + " _packageType:" + _packageType);
    if (_operateType == 0) {

      byte _ObjectIndex = dis.readByte();
      if (_packageType == 10) {
        this.clearTwoRect();
        Param.getInstance().hPackageEquip.remove(new Integer(_ObjectIndex));
        GameUI.getInstance().checkEquipStamina();
        if (GameUI.getInstance().checkMeMenuUi(10)) {
          MenuUI.getInstance().setInfoContent(Param.getInstance().hPackageEquip, MenuUI.getInstance().bytRoleMove);
        }
      } else if (_packageType == 58) {
        this.clearTwoRect();
        Param.getInstance().hPetPackEquip.remove(new Integer(_ObjectIndex));
        GameUI.getInstance().checkEquipStamina();
        if (GameUI.getInstance().checkMeMenuUi(58)) {
          MenuUI.getInstance().setInfoContent(Param.getInstance().hPetPackEquip, MenuUI.getInstance().bytPetMove);
        }
      } else if (_packageType == 56) {
        this.clearTwoRect();
        if (GameUI.getInstance().checkMeMenuUi(10)) {
          if (Param.getInstance().hPackage != null) {
            Param.getInstance().hPackage.remove(new Integer(_ObjectIndex));
          }
          MenuUI.getInstance().setInfoContent(Param.getInstance().hPackage, MenuUI.getInstance().getPropRectMove());
        }
      } else if (_packageType == 57) {
        this.clearTwoRect();
        if (GameUI.getInstance().checkMeMenuUi(58)) {
          if (Param.getInstance().hPackage != null) {
            Param.getInstance().hPackage.remove(new Integer(_ObjectIndex));
          }
          MenuUI.getInstance().setInfoContent(Param.getInstance().hPackage, MenuUI.getInstance().getPropRectMove());
        }
      }
    } else {
      PackageObject po;
      if (_packageType != 10 && _packageType != 58) {
        if (_packageType == 56 || _packageType == 57) {
          po = this.readMeEquipData(dis);
          if (GameUI.getInstance().checkMeMenuUi(10) && MenuUI.getInstance().tabStyleInstance.getTabCurrentIndex() == 0) {
            if (Param.getInstance().hPackage == null) {
              Param.getInstance().hPackage = new Hashtable();
            }
            this.clearTwoRect();
            Param.getInstance().hPackage.remove(new Integer(po.intPOindex));
            GameUI.getInstance().addObjectImg(po.shtIcon, "prop");
            Param.getInstance().hPackage.put(new Integer(po.intPOindex), po);
            MenuUI.getInstance().setInfoContent(Param.getInstance().hPackage, MenuUI.getInstance().getPropRectMove());
          }
        }
      } else {
        po = this.readMeEquipData(dis);
        this.clearTwoRect();
        Param.getInstance().hPackageEquip.remove(new Integer(po.intPOindex));
        Param.getInstance().hPetPackEquip.remove(new Integer(po.intPOindex));
        if (GameUI.getInstance().checkMeMenuUi(10)) {
          GameUI.getInstance().addObjectImg(po.shtIcon, "prop");
        }
        if (GameUI.getInstance().checkMeMenuUi(58)) {
          GameUI.getInstance().addObjectImg(po.shtIcon, "prop");
        }
        Param.getInstance().hPackageEquip.put(new Integer(po.intPOindex), po);
        Param.getInstance().hPetPackEquip.put(new Integer(po.intPOindex), po);
        GameUI.getInstance().checkEquipStamina();
        if (GameUI.getInstance().checkMeMenuUi(10) && MenuUI.getInstance().bytMoveType == 0) {
          MenuUI.getInstance().setInfoContent(Param.getInstance().hPackageEquip, MenuUI.getInstance().bytRoleMove);
        }
        if (GameUI.getInstance().checkMeMenuUi(58) && MenuUI.getInstance().bytMoveType == 0) {
          MenuUI.getInstance().setInfoContent(Param.getInstance().hPetPackEquip, MenuUI.getInstance().bytPetMove);
        }
      }
    }
    Param.getInstance().personalPackage.setPopupDialog();
  }

  public void skillEffect(DataInputStream dis) throws IOException {
    short _startPicId = dis.readShort();
    short _startAnuId = dis.readShort();
    byte bytRoleAction = dis.readByte();
    byte byteLayer = dis.readByte();
    byte shtDisplayPosOff = dis.readByte();
    byte _startType = dis.readByte();
    int _startId = dis.readInt();
    byte _direction = dis.readByte();
    dis.readByte();
    boolean isSkillMultiDir = true;
    byte _endNum = dis.readByte();
    boolean _blnMe = false;
    int[][] _end = (int[][]) null;
    short _endid;
    if (_endNum > 0) {
      short _endPicId = dis.readShort();
      _endid = dis.readShort();
      byte _endLayer = 1;
      byte _endDisplayPosOff = dis.readByte();
      _end = new int[_endNum][6];
      for (byte i = 0; i < _endNum; ++i) {
        _end[i][0] = dis.readByte();
        _end[i][1] = dis.readInt();
        if (Param.getInstance().intSelectId != -1 && _end[i][1] == ORPMe.ME.intUserId) {
          _blnMe = true;
        }
        _end[i][2] = _endPicId;
        _end[i][3] = _endid;
        _end[i][4] = _endLayer;
        _end[i][5] = _endDisplayPosOff;
      }
    }
    ORole atc = null;
    if (_startType == 2 && Param.getInstance().htRolePlayer != null) {
      atc = (ORole) Param.getInstance().htRolePlayer.get(new Integer(_startId));
    } else if (_startType == 3 && Param.getInstance().htRoleMonster != null) {
      atc = (ORole) Param.getInstance().htRoleMonster.get(new Integer(_startId));
    } else if (_startType == 4 && Param.getInstance().htRolePet != null) {
      atc = (ORole) Param.getInstance().htRolePet.get(new Integer(_startId));
    }
    if (_end != null && _end[0] != null && _end[0].length > 2) {
      _endid = (short) _end[0][1];
      byte var24 = (byte) _end[0][0];
    }
    QSprite createSkillRes = null;
    if (atc != null) {
      if (Param.getInstance().intSelectId == -1 && _blnMe) {
        ORPMe.ME.setSelectRole(atc);
      }
      SkillObject skillObj;
      if (_startType == 2) {
        skillObj = new SkillObject(_startPicId, _startAnuId, (byte) 0);
        skillObj.byteActive = 0;
        skillObj.byteSkillType = 0;
        skillObj.byteLayer = byteLayer;
        skillObj.bytDisplayPosYOffType = shtDisplayPosOff;
        skillObj.bytRoleAction = bytRoleAction;
        skillObj.blnSkillMultiAnimation = isSkillMultiDir;
        if (_startId != ORPMe.ME.intUserId && ((ORPlayer) atc).curSkillObj != null) {
          if (Macro.BLN_LEVEL_FUNCTION_SKILL) {
            createSkillRes = ResPoolLevelFunction.getInstance().bindSkill(atc, (ORole) null, skillObj);
          } else {
            createSkillRes = ((ORPlayer) atc).setSkill(skillObj);
          }
          if (createSkillRes != null) { ((ORPlayer) atc).curSkillObj = skillObj;
            ((ORPlayer) atc).pushTask((byte) 4, _direction == 0 ? ((ORPlayer) atc).bytDirection: _direction);
          }
        }
      } else if (_startType == 3) {
        skillObj = new SkillObject(_startPicId, _startAnuId, (byte) 0);
        skillObj.byteActive = 0;
        skillObj.byteSkillType = 0;
        skillObj.byteLayer = byteLayer;
        skillObj.bytDisplayPosYOffType = shtDisplayPosOff;
        skillObj.bytRoleAction = bytRoleAction;
        skillObj.blnSkillMultiAnimation = isSkillMultiDir;
        if (Macro.BLN_LEVEL_FUNCTION_SKILL) {
          createSkillRes = ResPoolLevelFunction.getInstance().bindSkill(atc, (ORole) null, skillObj);
        } else {
          createSkillRes = ((ORMonster) atc).setSkill(skillObj);
        }
        if (createSkillRes != null) { ((ORMonster) atc).curSkillObj = skillObj;
          ((ORMonster) atc).pushTask((byte) 4, _direction == 0 ? ((ORPlayer) atc).bytDirection: _direction);
        }
      } else if (_startType == 4) {
        skillObj = new SkillObject(_startPicId, _startAnuId, (byte) 0);
        skillObj.byteActive = 0;
        skillObj.byteSkillType = 0;
        skillObj.byteLayer = byteLayer;
        skillObj.bytDisplayPosYOffType = shtDisplayPosOff;
        skillObj.bytRoleAction = bytRoleAction;
        skillObj.blnSkillMultiAnimation = isSkillMultiDir;
        if (Macro.BLN_LEVEL_FUNCTION_SKILL) {
          createSkillRes = ResPoolLevelFunction.getInstance().bindSkill(atc, (ORole) null, skillObj);
        } else {
          createSkillRes = ((PetObject) atc).setSkill(skillObj);
        }
        if (createSkillRes != null) { ((PetObject) atc).curSkillObj = skillObj;
          ((PetObject) atc).pushTask((byte) 4, _direction == 0 ? ((ORPlayer) atc).bytDirection: _direction);
        }
      }
    }
    if (_end != null) {
      for (int i = 0; i < _end.length; ++i) {
        ORole atc_end = null;
        createSkillRes = null;
        SkillObject endSkillObj;
        if (_end[i][0] == 2 && Param.getInstance().htRolePlayer != null) {
          atc_end = (ORole) Param.getInstance().htRolePlayer.get(new Integer(_end[i][1]));
          if (atc_end != null) {
            endSkillObj = new SkillObject((short) _end[i][2], (short) _end[i][3], (byte) 1);
            endSkillObj.byteLayer = (byte) _end[i][4];
            endSkillObj.bytDisplayPosYOffType = (byte) _end[i][5];
            endSkillObj.byteActive = 1;
            endSkillObj.byteSkillType = 1;
            endSkillObj.blnSkillMultiAnimation = false;
            if (Macro.BLN_LEVEL_FUNCTION_SKILL) {
              createSkillRes = ResPoolLevelFunction.getInstance().bindSkill(atc_end, atc, endSkillObj);
            } else {
              createSkillRes = ((ORPlayer) atc_end).setSkill(endSkillObj);
            }
            if (createSkillRes != null) {
              atc_end.setSkillFrame(endSkillObj, 1);
            }
          }
        } else if (_end[i][0] == 3 && Param.getInstance().htRoleMonster != null) {
          atc_end = (ORole) Param.getInstance().htRoleMonster.get(new Integer(_end[i][1]));
          if (atc_end != null) {
            endSkillObj = new SkillObject((short) _end[i][2], (short) _end[i][3], (byte) 1);
            endSkillObj.byteLayer = (byte) _end[i][4];
            endSkillObj.bytDisplayPosYOffType = (byte) _end[i][5];
            endSkillObj.byteActive = 1;
            endSkillObj.byteSkillType = 1;
            endSkillObj.blnSkillMultiAnimation = false;
            if (Macro.BLN_LEVEL_FUNCTION_SKILL) {
              createSkillRes = ResPoolLevelFunction.getInstance().bindSkill(atc_end, atc, endSkillObj);
            } else {
              createSkillRes = ((ORMonster) atc_end).setSkill(endSkillObj);
            }
            if (createSkillRes != null) {
              atc_end.setSkillFrame(endSkillObj, 1);
            }
          }
        }
      }
    }
  }

  private int hasData(String[] _data, String str) {
    for (int i = 0; i < _data.length; ++i) {
      if (_data[i].equals(str)) {
        return i;
      }
    }
    return - 1;
  }

  public void optionTroop() {
    if (DCanvas.getInstance().UMenu != null && MenuUI.getInstance().getState() == 35) {
      if (DCanvas.getInstance().UHandle != null) {
        GameControl.getInstance().delUIbase(5);
      }
      MenuUI.getInstance().setRoleList((byte) 35, Param.getInstance().vTeam);
    }
  }

  public void clearTwoRect() {
    if (DCanvas.getInstance().UHandle != null) {
      GameControl.getInstance().delUIbase(5);
      GameControl.getInstance().delUIbase(8);
      GameControl.getInstance().delUIbase(10);
    }
  }

  public void dapNpcRect() {
    if (DCanvas.getInstance().UMenu != null && Param.getInstance().bytSelectType == 1) {
      this.clearTwoRect();
      GameControl.getInstance().delUIbase(MenuUI.getInstance().bytDelState);
      Param.getInstance().vMenuMemory = null;
      Param.getInstance().hImgObject = null;
    }
  }

  public void clearDeal() {
    Param.getInstance().vDealDuiProp = null;
    Param.getInstance().vDealMyProp = null;
    Param.getInstance().intsDealRgbColor = null;
  }

  public void checkMeSpecialtiesState() {
    ORPMe.ME.blnCanFight = true;
    ORPMe.ME.blnCanMove = true;
    ORPMe.ME.blnCanSkill = true;
    ORPMe.ME.blnCanSlow = false;
    if (ORPMe.ME.bytSpecialtiesState != null) {
      for (byte i = 0; i < ORPMe.ME.bytSpecialtiesState.length; ++i) {
        switch (ORPMe.ME.bytSpecialtiesState[i]) {
        case 1:
          ORPMe.ME.blnCanSkill = false;
          break;
        case 2:
        case 3:
          ORPMe.ME.blnCanFight = false;
          ORPMe.ME.blnCanMove = false;
          ORPMe.ME.blnCanSkill = false;
          break;
        case 4:
          ORPMe.ME.blnCanMove = false;
          break;
        case 5:
          ORPMe.ME.blnCanSlow = true;
        }
      }
    }
  }

  public void updateSkillCD(int[] _id, int[] _time) {
    for (int i = 0; i < _id.length; ++i) {
      for (int l = 0; l < Param.getInstance().vSkillList.size(); ++l) {
        SkillObject so = (SkillObject) Param.getInstance().vSkillList.elementAt(l);
        if (_id[i] == so.intId) {
          so.intCDTimeMax = _time[i];
          if (so.intCDTime > so.intCDTimeMax) {
            so.intCDTime = so.intCDTimeMax;
          }
          break;
        }
      }
    }
  }

  public void addEquipDialog(PackageObject _po) {
    if (Param.getInstance().vEquipDialog == null) {
      Param.getInstance().vEquipDialog = new Vector(1, 1);
    }
    GameUI.getInstance().addObjectImg(_po.shtIcon, "prop");
    Param.getInstance().vEquipDialog.addElement(_po);
    GameUI.getInstance().setDialog((byte) 8);
  }

  public void readPropAttribute(DataInputStream dis, PackageObject po, byte _partType) throws IOException {
    this.get(dis, po);
    po.bytIsBind = dis.readByte();
    po.bytSeal = dis.readByte();
    po.shtStamina = dis.readShort();
    po.intPrice = dis.readInt();
    String describe = dis.readUTF();
    po.DescribeProperty = describe;
    short picID = dis.readShort();
    short sprieID = dis.readShort();
    byte _hitNum = dis.readByte();
    po.holeNum = _hitNum;
    if (_hitNum > 0) {
      po.holeDate = new byte[12];
      for (int i = 0; i < 12; ++i) {
        po.holeDate[i] = dis.readByte();
      }
    }
  }

  public void get(DataInputStream dis, PackageObject po) throws IOException {
    byte _index = dis.readByte();
    byte[] _byttemp = (byte[]) null;
    short[] _shttemp = (short[]) null;
    if (_index != -1) {
      _byttemp = new byte[40];
      _shttemp = new short[40];
    }
    byte _temp;
    int n = 0;
    //
    while (_index != -1) {
      if (_index < 80) {
        short _date = dis.readShort();
        switch (_index) {
        case 1:
          po.byteEquipType = (byte)(_date - 601 + 10);
          break;
        case 2:
          po.byteEquipPart = (byte) _date;
          break;
        case 3:
          po.byteEquipFixed = (byte) _date;
          break;
        case 4:
          po.shtLevel = _date;
          break;
        case 5:
          po.bytQuality = (byte) _date;
          po.intColor = Macro.INT_PROP_COLOR[po.bytQuality];
          break;
        case 6:
          po.bytOperation = (byte) _date;
          break;
        case 38:
          po.shtStaminaMax = _date;
          break;
        default:
          _shttemp[n] = _date;
          _byttemp[n] = _index; ++n;
        }
      } else {
        String _tempstr = dis.readUTF();
        switch (_index) {
        case 81:
          po.strSuitName = _tempstr;
          break;
        case 82:
          po.strSuitInfo = _tempstr;
        }
      }
      _index = dis.readByte();
    }

    if (n != 0) {
      po.bytsAttribute = new byte[n];
      po.shtsAttributeInfo = new short[n];
      for (byte i = 0; i < n; ++i) {
        po.bytsAttribute[i] = _byttemp[i];
        po.shtsAttributeInfo[i] = _shttemp[i];
      }
    }
    po.strExplain = dis.readUTF();
  }

  public void initCue(String _title, String _info) {
    GameControl.getInstance().CreateState((byte) 11);
    if (_title == null) {
      CueUI.getInstance().setComCue(_info);
    } else {
      CueUI.getInstance().setFullCue(_title, _info);
    }
  }

  public void setInitLoadingPre() {
    if (Macro.bytGameType == 1) {
      GameControl.getInstance().CreateState((byte) 6);
    } else {
      GameControl.getInstance().CreateState((byte) 6);
    }
    LoadingUI.getInstance().setSpeed(80);
  }

  public void setInitLoading() {
    if (Macro.bytGameType == 1) {
      GameControl.getInstance().delUIbase(7);
      if (DCanvas.getInstance().UMenu != null) {
        GameControl.getInstance().delUIbase(MenuUI.getInstance().bytDelState);
      }
      GameControl.getInstance().delUIbase(4);
    } else {
      GameControl.getInstance().delUIbase(1);
    }
  }
}