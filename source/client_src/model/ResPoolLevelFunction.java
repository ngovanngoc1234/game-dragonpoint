package model;

import base.Macro;
import base.Param;
import java.util.Vector;
import means.DebugFrame;
import means.QSprite;

public class ResPoolLevelFunction {

  private static ResPoolLevelFunction resPoolLFInstance = null;
  private static Vector lfPoolSkill;
  private static Vector lfPoolEquip;
  private static Vector lfPoolWeapon;
  public static final byte LEVEL_FUNCTION_SKILL = 0;
  public static final byte LEVEL_FUNCTION_EQUIP = 1;
  public static final byte LEVEL_FUNCTION_WEAPON = 2;
  public static final byte LEVEL_FUNCTION_STATUS_UNBANDED = 0;
  public static final byte LEVEL_FUNCTION_STATUS_BANDED = 1;

  private ResPoolLevelFunction() {
    this._init();
  }

  public static synchronized ResPoolLevelFunction getInstance() {
    if (resPoolLFInstance == null) {
      resPoolLFInstance = new ResPoolLevelFunction();
    }
    return resPoolLFInstance;
  }

  private void _init() {
    lfPoolSkill = new Vector(1);
    lfPoolEquip = new Vector(1);
    lfPoolWeapon = new Vector(1);
  }

  public synchronized boolean LevelFunction_append(byte type, ORole sendRole, short[] res, int priority) {
    boolean isSuccess = false;
    Vector vecBand = null;
    if (type == 1) {
      vecBand = lfPoolEquip;
    } else if (type == 2) {
      vecBand = lfPoolWeapon;
    } else if (type == 0) {
      vecBand = lfPoolSkill;
    }
    if (vecBand != null) {
      int index;
      if (type != 0) {
        index = this._LevelFunction_pop(type, sendRole, (short[]) null);
        if (index != -1) {
          this.LevelFunction_sort(vecBand);
        }
      }
      if (vecBand.isEmpty()) {
        ResPoolLevelFunction.LFObject lfObj = new ResPoolLevelFunction.LFObject(res);
        lfObj.LF_append(sendRole.intUserId, sendRole.bytType, priority);
        vecBand.addElement(lfObj);
        isSuccess = true;
      } else {
        for (index = 0; index < vecBand.size(); ++index) {
          ResPoolLevelFunction.LFObject lfObj = (ResPoolLevelFunction.LFObject) vecBand.elementAt(index);
          String resKey = lfObj.getKeyEncode(res);
          if (lfObj.LF_KEY.equals(resKey)) {
            lfObj.LF_append(sendRole.intUserId, sendRole.bytType, priority);
            this.LevelFunction_sort(vecBand);
            isSuccess = true;
            break;
          }
          if (index == vecBand.size() - 1) {
            if (type == 0 && vecBand.size() <= Macro.LEVEL_FUNCTION_POOL_SIZE[type]) {
              lfObj = new ResPoolLevelFunction.LFObject(res);
              lfObj.LF_append(sendRole.intUserId, sendRole.bytType, priority);
              vecBand.addElement(lfObj);
              this.LevelFunction_sort(vecBand);
              isSuccess = true;
              break;
            }
            lfObj = new ResPoolLevelFunction.LFObject(res);
            lfObj.LF_append(sendRole.intUserId, sendRole.bytType, priority);
            vecBand.addElement(lfObj);
            this.LevelFunction_sort(vecBand);
            isSuccess = true;
            break;
          }
        }
      }
      this._printLevelFunction_Info(type);
    }
    return isSuccess;
  }

  private void LevelFunction_sort(Vector vecBand) {
    if (!vecBand.isEmpty() && vecBand.size() != 1) {
      ResPoolLevelFunction.LFObject lfObjTmp = null;
      ResPoolLevelFunction.LFObject lfObjTmp2 = null;
      for (int index = 1; index < vecBand.size(); ++index) {
        lfObjTmp = (ResPoolLevelFunction.LFObject) vecBand.elementAt(index);
        for (int subIndex = index - 1; subIndex >= 0; --subIndex) {
          lfObjTmp2 = (ResPoolLevelFunction.LFObject) vecBand.elementAt(subIndex);
          if (lfObjTmp.LF_BandParam <= lfObjTmp2.LF_BandParam) {
            if (index != subIndex + 1) {
              vecBand.removeElementAt(index);
              vecBand.insertElementAt(lfObjTmp, subIndex + 1);
            }
            break;
          }
          if (subIndex == 0) {
            if (lfObjTmp.LF_BandParam > lfObjTmp2.LF_BandParam) {
              vecBand.removeElementAt(index);
              vecBand.insertElementAt(lfObjTmp, subIndex);
            }
            break;
          }
        }
      }
    }
  }

  public synchronized int LevelFunction_pop(byte type, ORole sendRole, short[] key) {
    Vector vecBand = null;
    if (type == 1) {
      vecBand = lfPoolEquip;
    } else if (type == 2) {
      vecBand = lfPoolWeapon;
    } else if (type == 0) {
      vecBand = lfPoolSkill;
    }
    int popIndex = this._LevelFunction_pop(type, sendRole, key);
    if (vecBand != null && popIndex != -1) {
      this.LevelFunction_sort(vecBand);
    }
    return popIndex;
  }

  private int _LevelFunction_pop(byte type, ORole sendRole, short[] key) {
    int isSuccessPop = -1;
    Vector vecBand = null;
    if (type == 1) {
      vecBand = lfPoolEquip;
    } else if (type == 2) {
      vecBand = lfPoolWeapon;
    } else if (type == 0) {
      vecBand = lfPoolSkill;
    }
    if (vecBand != null && sendRole != null) {
      for (int index = 0; index < vecBand.size(); ++index) {
        ResPoolLevelFunction.LFObject lfObj = (ResPoolLevelFunction.LFObject) vecBand.elementAt(index);
        if (lfObj != null) {
          if (type == 0 && key != null) {
            String resKey = lfObj.getKeyEncode(key);
            if (resKey.equals(lfObj.LF_KEY)) {
              boolean isSuccess = lfObj.LF_pop(sendRole.intUserId, sendRole.bytType);
              if (isSuccess) {
                isSuccessPop = index;
              }
            }
          } else {
            boolean isSuccess = lfObj.LF_pop(sendRole.intUserId, sendRole.bytType);
            if (isSuccess) {
              isSuccessPop = index;
            }
          }
          if (lfObj.LF_BandParam <= 0) {
            vecBand.removeElementAt(index);
            isSuccessPop = -1;
          }
        }
      }
      this._printLevelFunction_Info(type);
    }
    return isSuccessPop;
  }

  public synchronized void LevelFunction_update(byte type) {
    Vector vecBand = null;
    if (type == 1 || type == 0) {
      vecBand = lfPoolEquip;
    } else if (type == 2) {
      vecBand = lfPoolWeapon;
    }
    if (vecBand != null) {
      for (int index = 0; index < vecBand.size(); ++index) {
        ResPoolLevelFunction.LFObject lfObj = (ResPoolLevelFunction.LFObject) vecBand.elementAt(index);
        if (!lfObj.LF_KEY.equals("")) {
          short pngId = lfObj.LF_RES_ID[0];
          short anuId = lfObj.LF_RES_ID[1];
          for (int bandIndex = 0; bandIndex < lfObj.LF_BandRole.size(); ++bandIndex) {
            Vector bandRoleInfo = (Vector) lfObj.LF_BandRole.elementAt(bandIndex);
            Integer bandRoleId = (Integer) bandRoleInfo.elementAt(0);
            Byte bandRoleType = (Byte) bandRoleInfo.elementAt(1);
            ORPlayer actRole = (ORPlayer) this._getRoleById(bandRoleId.intValue(), bandRoleType.byteValue());
            if (actRole != null) {
              short[] resId = (short[]) null;
              if (type == 1) {
                if (index >= Macro.LEVEL_FUNCTION_POOL_SIZE[type]) {
                  resId = this._getDefault_LF_Equip(actRole.bytOccupation);
                  pngId = resId[0];
                  anuId = resId[1];
                }
                actRole.addRoleRes(2, pngId, anuId);
                actRole.setRoleAnimation(true);
              } else if (type == 2) {
                if (index >= Macro.LEVEL_FUNCTION_POOL_SIZE[type]) {
                  resId = this._getDefault_LF_Weapon(actRole.bytWeaponPart);
                  pngId = resId[0];
                  anuId = resId[1];
                }
                actRole.addRoleRes(4, pngId, anuId);
                actRole.setRoleAnimation(true);
              }
            }
          }
        }
      }
    }
    this._printLevelFunction_Info(type);
  }

  private int _getBindParam_Skill(ORole sendRole, ORole recRoleId, byte skillType) {
    int bindParam = 0;
    byte actRoleType = sendRole.bytType;
    int actRoleID = sendRole.intUserId;
    byte recRoleType = -1;
    int recRoleID = -1;
    if (recRoleId != null) {
      recRoleType = recRoleId.bytType;
      recRoleID = recRoleId.intUserId;
    }
    if (skillType == 0) {
      if (actRoleType == 2 && actRoleID == ORPMe.ME.intUserId) {
        bindParam = '썑';
      } else if (actRoleType == 2 && actRoleID != ORPMe.ME.intUserId || actRoleType == 3) {
        if (recRoleType >= 0 && recRoleType == 2 && recRoleID == ORPMe.ME.intUserId) {
          bindParam = 5001;
        } else {
          bindParam = 1;
        }
      }
    } else if (skillType == 1) {
      if (recRoleType == 2 && recRoleID == ORPMe.ME.intUserId) {
        bindParam = 20001;
      } else if (actRoleType == 2 && actRoleID == ORPMe.ME.intUserId) {
        bindParam = 1001;
      } else {
        bindParam = 1;
      }
    }
    return bindParam;
  }

  private int _getBindParam_Equip(ORole role, boolean isDefaultEquip) {
    int param = 0;
    if (role.bytType == 2) {
      param = ((ORPlayer) role).shtEquipRealLevel * 10; ++param;
      if (role.intUserId == ORPMe.ME.intUserId) {
        param += 50001;
      } else if (isDefaultEquip) {
        param += 2001;
      }
    } else {
      String info = "Lỗi! Sai loại nhân vật khi lấy hệ số khóa trang bị!";
      DebugFrame.getInstance().logIn(info);
    }
    return param;
  }

  private int _getBindParam_Weapon(ORole role, boolean isDefaultWeapon) {
    int param = 0;
    if (role.bytType == 2) {
      param = ((ORPlayer) role).shtWeaponRealLevel * 10; ++param;
      if (role.intUserId == ORPMe.ME.intUserId) {
        param += 50001;
      } else if (isDefaultWeapon) {
        param += 2001;
      }
    } else {
      String info = "Lỗi! Sai loại nhân vật khi lấy hệ số khóa trang bị!";
      DebugFrame.getInstance().logIn(info);
    }
    return param;
  }

  public void bindEquip(ORPlayer actRole, short png, short anu) {
    short[] DefaultesId = this._getDefault_LF_Equip(actRole.bytOccupation);
    actRole.addRoleRes(2, DefaultesId[0], DefaultesId[1], true);
    int pngBindParam = this._getBindParam_Equip(actRole, false);
    short[] res = new short[] {
      png,
      anu
    };
    this.LevelFunction_append((byte) 1, actRole, res, pngBindParam);
  }

  public void bindWeapon(ORPlayer actRole, short png, short anu) {
    short[] DefaultesId = this._getDefault_LF_Weapon(actRole.bytWeaponPart);
    actRole.addRoleRes(4, DefaultesId[0], DefaultesId[1], true);
    int pngBindParam = this._getBindParam_Weapon(actRole, false);
    short[] res = new short[] {
      png,
      anu
    };
    this.LevelFunction_append((byte) 2, actRole, res, pngBindParam);
  }

  public QSprite bindSkill(ORole actRole, ORole interActRole, SkillObject skillObj) {
    QSprite bindSuccess = null;
    if (actRole.bytState != -1) {
      if (skillObj == null || skillObj.bytSkillPicId <= 0 || skillObj.bytSkillAnuId <= 0) {
        return bindSuccess;
      }
      byte skillType = skillObj.byteActive;
      int skillBindParam = this._getBindParam_Skill(actRole, interActRole, skillType);
      short[] res = new short[] {
        skillObj.bytSkillPicId,
        skillObj.bytSkillAnuId
      };
      boolean isAppendPngSuccess = this.LevelFunction_append((byte) 0, actRole, res, skillBindParam);
      if (isAppendPngSuccess) {
        bindSuccess = actRole.setSkill(skillObj);
      } else if (actRole.bytType == 2 && skillType == 0) {
        actRole.pushTask((byte) 2, actRole.bytDirection);
      }
    }
    return bindSuccess;
  }

  private ORole _getRoleById(int bandRoleId, byte bandRoleType) {
    ORole actRole = null;
    if (bandRoleType == 2 && Param.getInstance().htRolePlayer != null) {
      actRole = (ORPlayer) Param.getInstance().htRolePlayer.get(new Integer(bandRoleId));
    } else if (bandRoleType == 3 && Param.getInstance().htRoleMonster != null) {
      actRole = (ORMonster) Param.getInstance().htRoleMonster.get(new Integer(bandRoleId));
    } else if (bandRoleType == 4 && Param.getInstance().htRolePet != null) {
      actRole = (PetObject) Param.getInstance().htRolePet.get(new Integer(bandRoleId));
    }
    return (ORole) actRole;
  }

  public short[] _getDefault_LF_Equip(byte roleOcc) {
    if (roleOcc < 0 || roleOcc > 20) {
      String Info = "Lỗi! Sai nghề nghiệp khi lấy trang bị mặc định!";
      DebugFrame.getInstance().logIn(Info);
      roleOcc = 1;
    }
    roleOcc = roleOcc > 4 ? (byte)((roleOcc - 1) / 4) : roleOcc; --roleOcc;
    return Macro.GAME_UI_LEVEL_DEFAULT_EQUIP[roleOcc];
  }

  public short[] _getDefault_LF_Weapon(short weaponType) {
    if (weaponType >= 601 && weaponType <= 605) {
      byte type = (byte)(weaponType - 601);
      return Macro.GAME_UI_LEVEL_DEFAULT_WEAPON_RES[type];
    } else {
      return new short[] { - 1,
        -1
      };
    }
  }

  public void cleanAllLevelFunctionData() {
    lfPoolSkill.removeAllElements();
    lfPoolEquip.removeAllElements();
    lfPoolWeapon.removeAllElements();
  }

  private void _printLevelFunction_Info(byte type) {
    if (Macro.BLN_LEVEL_FUNCTION_DEBUG_INFO) {
      Vector vecBand = null;
      String info = "";
      if (type == 1) {
        vecBand = lfPoolEquip;
        info = "*************Equp*******************";
      } else if (type == 2) {
        vecBand = lfPoolWeapon;
        info = "*************Weapon*******************";
      } else if (type == 0) {
        vecBand = lfPoolSkill;
        info = "*************Skill*******************";
      }
      DebugFrame.getInstance().logIn(info);
      for (int index = 0; index < vecBand.size(); ++index) {
        ResPoolLevelFunction.LFObject lfObj = (ResPoolLevelFunction.LFObject) vecBand.elementAt(index);
        if (!lfObj.LF_KEY.equals("")) {
          info = "Index: " + index + "Key:" + lfObj.LF_KEY + "/Param:" + lfObj.LF_BandParam;
          DebugFrame.getInstance().logIn(info);
          for (int bandIndex = 0; bandIndex < lfObj.LF_BandRole.size(); ++bandIndex) {
            Vector bandRoleInfo = (Vector) lfObj.LF_BandRole.elementAt(bandIndex);
            Integer bandRoleId = (Integer) bandRoleInfo.elementAt(0);
            Byte bandRoleType = (Byte) bandRoleInfo.elementAt(1);
            Integer bandRolePriority = (Integer) bandRoleInfo.elementAt(2);
            ORole atc = this._getRoleById(bandRoleId.intValue(), bandRoleType.byteValue());
            if (atc != null) {
              if (type == 1) {
                info = "RoleName:" + ((ORPlayer) atc).strNickName;
              } else if (type == 2) {
                info = "RoleName:" + ((ORPlayer) atc).strNickName;
              } else if (type == 0) {
                if (bandRoleType.byteValue() == 2) {
                  info = "RoleName:" + atc.strNickName;
                } else if (bandRoleType.byteValue() == 3) {
                  info = "RoleName:" + atc.strDrawName;
                }
              }
            }
            info = info + "Role Id:" + bandRoleId + "Type:" + bandRoleType + "Priority:" + bandRolePriority;
            //DebugFrame.getInstance().logIn(info);
          }
        }
      }
    }
  }

  private String _getLevelFunctionRoleName(Vector LF_BandRole, int excepId) {
    String roleAll = "";
    for (int bandIndex = 0; bandIndex < LF_BandRole.size(); ++bandIndex) {
      Vector bandRoleInfo = (Vector) LF_BandRole.elementAt(bandIndex);
      Integer bandRoleId = (Integer) bandRoleInfo.elementAt(0);
      Byte bandRoleType = (Byte) bandRoleInfo.elementAt(1);
      Integer bandRolePriority = (Integer) bandRoleInfo.elementAt(2);
      ORPlayer atc = null;
      if (bandRoleType.byteValue() == 2 && Param.getInstance().htRolePlayer != null) {
        atc = (ORPlayer) Param.getInstance().htRolePlayer.get(new Integer(bandRoleId.intValue()));
      }
      if (atc != null && excepId != bandRoleId.intValue()) {
        roleAll = roleAll + "/" + atc.strNickName;
      }
    }
    return roleAll;
  }

  class LFObject {

    String LF_KEY;
    short[] LF_RES_ID;
    int LF_BandParam;
    Vector LF_BandRole;
    public static final byte LF_ROLE_ID = 0;
    public static final byte LF_ROLE_TYPE = 1;
    public static final byte LF_ROLE_PARAM = 2;
    public static final byte LF_ROLE_STATUS = 3;
    public static final byte LF_ROLE_COUNT = 4;

    public LFObject(short[] LF_RES) {
      this.LF_RES_ID = LF_RES;
      this.LF_BandParam = 0;
      this.LF_BandRole = new Vector(1);
      this.LF_KEY = this.getKeyEncode(LF_RES);
    }

    public void LF_append(int roleId, byte roleType, int priority) {
      if (this.LF_BandRole != null && this.LF_KEY != null && !this.LF_KEY.equals("")) {
        if (this.LF_BandRole.isEmpty()) {
          Vector bandRoleInfoTmpx = new Vector(4);
          bandRoleInfoTmpx.addElement(new Integer(roleId));
          bandRoleInfoTmpx.addElement(new Byte(roleType));
          bandRoleInfoTmpx.addElement(new Integer(priority));
          bandRoleInfoTmpx.addElement(new Byte((byte) 0));
          this.LF_BandRole.addElement(bandRoleInfoTmpx);
          this.LF_BandParam += priority;
        } else {
          for (int index = 0; index < this.LF_BandRole.size(); ++index) {
            Vector bandRoleInfo = (Vector) this.LF_BandRole.elementAt(index);
            Integer bandRoleId = (Integer) bandRoleInfo.elementAt(0);
            Byte bandRoleType = (Byte) bandRoleInfo.elementAt(1);
            Integer bandRolePriority = (Integer) bandRoleInfo.elementAt(2);
            if (bandRoleId.byteValue() == roleId && bandRoleType.byteValue() == roleType) {
              this.LF_BandParam -= bandRolePriority.byteValue();
              this.LF_BandParam += priority;
              break;
            }
            if (index == this.LF_BandRole.size() - 1) {
              Vector bandRoleInfoTmp = new Vector(4);
              bandRoleInfoTmp.addElement(new Integer(roleId));
              bandRoleInfoTmp.addElement(new Byte(roleType));
              bandRoleInfoTmp.addElement(new Integer(priority));
              bandRoleInfoTmp.addElement(new Byte((byte) 0));
              this.LF_BandRole.addElement(bandRoleInfoTmp);
              this.LF_BandParam += priority;
              break;
            }
          }
        }
      }
    }

    public boolean LF_pop(int roleId, byte roleType) {
      boolean isSuccess = false;
      if (this.LF_BandRole != null && this.LF_KEY != null && !this.LF_KEY.equals("")) {
        for (int index = 0; index < this.LF_BandRole.size(); ++index) {
          Vector bandRoleInfo = (Vector) this.LF_BandRole.elementAt(index);
          Integer bandRoleId = (Integer) bandRoleInfo.elementAt(0);
          Byte bandRoleType = (Byte) bandRoleInfo.elementAt(1);
          Integer bandRolePriority = (Integer) bandRoleInfo.elementAt(2);
          if (bandRoleId.byteValue() == roleId && bandRoleType.byteValue() == roleType) {
            this.LF_BandRole.removeElementAt(index);
            this.LF_BandParam -= bandRolePriority.byteValue();
            isSuccess = true;
            break;
          }
        }
      } else {
        String info = "Lỗi! Kho tài nguyên chưa khởi tạo!";
        DebugFrame.getInstance().logIn(info);
      }
      return isSuccess;
    }

    public String getKeyEncode(short[] res) {
      if (res[0] <= 0) {
        res[0] = 0;
      }
      if (res[1] <= 0) {
        res[1] = 0;
      }
      return new String(res[0] + "/" + res[1]);
    }
  }
}