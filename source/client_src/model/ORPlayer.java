package model;

import base.DCanvas;
import base.Helper;
import base.Macro;
import base.Param;
import common.Common;
import common.IDefines;
import common.LayoutStyle;
import face.DialogUI;
import face.GameUI;
import face.MenuUI;
import java.io.DataInputStream;
import java.io.IOException;
import java.util.Enumeration;
import java.util.Hashtable;
import java.util.Vector;
import javax.microedition.lcdui.Graphics;
import javax.microedition.lcdui.Image;
import means.DebugFrame;
import means.FightValue;
import means.ImageManager;
import means.QSprite;
import means.StringManager;
import network.NetParse;
import network.NetSend;

public class ORPlayer extends ORole implements IRoleDefine {

  public short shtPortraitId;
  public byte bytConcealDrawRole;
  public byte bytConcealIndex;
  public byte bytConcealAdd;
  public short shtConcealtime;
  public short shtHeadId;
  public short shtHeadAnuId;
  public short shtHairId;
  public short shtHairAnuId;
  public short shtTailId;
  public short shtTailAnuId;
  public short shtHeadwearID;
  public short shtHeadwearAnuID;
  public short shtLegId;
  public short shtLegAnuId;
  public short shtEquipId;
  public short shtEquipAnuId;
  public short shtEquipPngIdReal;
  public short shtEquipAnuIdReal;
  public short shtEquipRealLevel;
  public short shtEquipEffectRoundId;
  public short shtEquipEffectAnuRoundId;
  public short shtEquipEffectId;
  public short shtEquipEffectAnuId;
  public short shtWeaponId;
  public short shtWeaponAnuId;
  public short shtWeaponPngIdReal;
  public short shtWeaponAnuIdReal;
  public short shtWeaponRealLevel;
  public short bytWeaponPart;
  public short shtPetId;
  public short shtPetAnuId;
  public short shtWeaponAttackEffectID;
  public short shtWeaponAttackEffectAnuID;
  public short shtWeaponRoundEffectID;
  public short shtWeaponRoundEffectAnuID;
  public short shtWeaponLevel;
  public short shtShade;
  public short shtShadeAnu;
  public short shtRoleDeadId;
  public short shtRoleDeadAnuId;
  public Hashtable htPlayerData;
  public byte bytIntensify;
  public Intensify itsf;
  public static int itSelectPetId = 0;
  public int roleActionId;
  boolean isSyncAnimationStep = true;
  boolean isReCacheAnimation = false;
  public Hashtable s_htRoleParts = new Hashtable();
  public PetObject playerFollowPet;
  public boolean blnPlayerResOK;
  private short shtCheckResTime;
  public boolean blnRelive;
  public boolean blnStall;
  public String strStallInfo;
  public boolean blnTeam;
  public boolean blnKeepMagic;
  public boolean blnUseSpellAction;
  public byte bytSkillTargetType;
  public short shtSendSkillTime;
  public int intSkillTargetID;
  public byte bytCartoon;
  public boolean[] blnIsRolePartUpdate;
  public static Image playerPortraitImage;
  public static Graphics playerPortraitImageGraphics;
  public QSprite sprStallInstance;
  public byte PARTNER_relation;
  public String PARTNER_name;
  public int PARTNER_level;
  public String PARTNER_race;
  public String PARTNER_occupation;
  public String PARTNER_union;
  public int PARTNER_loves_value;
  public int PARTNER_loves_days;
  public int PARTNER_loves_ranking;
  public String PARTNER_loves_Lv;
  //
  public short shtHaoQuangPNG;
  public short shtHaoQuangANU;

  public ORPlayer() {
    super.bytType = 2;
    super.bytDirection = 2;
    super.shtImgWidth = 29;
    super.shtImgHeight = 48;
    super.shtDrawNameX = 0;
    super.shtDrawNameY = (short)( - super.shtImgHeight);
    super.bytPicSize = ORole.transPicSize((byte) 1);
    super.bytShadowPicSize = super.bytPicSize;
    super.blnIsAttack = false;
    this.shtHeadId = -1;
    this.shtHeadAnuId = -1;
    this.shtHairId = -1;
    this.shtHairAnuId = -1;
    this.shtTailId = -1;
    this.shtTailAnuId = -1;
    this.shtHeadwearID = -1;
    this.shtHeadwearAnuID = -1;
    this.shtLegId = -1;
    this.shtHaoQuangANU = -1;
    this.shtHaoQuangPNG = -1;
    this.shtLegAnuId = -1;
    this.shtEquipId = -1;
    this.shtEquipAnuId = -1;
    this.shtWeaponId = -1;
    this.shtWeaponAnuId = -1;
    this.shtPetId = -1;
    this.shtPetAnuId = -1;
    this.bytWeaponPart = -1;
    this.shtWeaponAttackEffectID = -1;
    this.shtWeaponAttackEffectAnuID = -1;
    this.shtWeaponRoundEffectID = -1;
    this.shtWeaponRoundEffectAnuID = -1;
    this.shtShade = -1;
    this.shtShadeAnu = -1;
    this.shtRoleDeadId = -1;
    this.shtRoleDeadAnuId = -1;
    this.shtWeaponLevel = 0;
    super.bytRoleMoveFrame = 3;
    super.vTask = new Vector(1, 1);
    super.blnTaskOK = true;
    this.blnPlayerResOK = true;
    super.blnIsUpdate = true;
    super.blnIsDraw = true;
    this.resetRolePartUpdate(true);
    super.intShadeAnimation = (byte) this.getShadeType(super.bytShadowPicSize);
    super.shadeSprInstance = Param.getInstance().sprShadow;
  }

  public void setRolePortrait(short _PortraitId) {
    this.shtPortraitId = _PortraitId;
    super.bytDrawPortraitId = (byte) _PortraitId;
  }

  public void setRolePartUpdate(int part, boolean update) {
    this.blnIsRolePartUpdate[part] = update;
  }

  public boolean getRolePartUpdate(int part) {
    return part >= 0 && part <= 15 ? this.blnIsRolePartUpdate[part] : false;
  }

  public void resetRolePartUpdate(boolean update) {
    if (this.blnIsRolePartUpdate == null) {
      this.blnIsRolePartUpdate = new boolean[16];
    }
    for (int i = 0; i <= 15; ++i) {
      this.blnIsRolePartUpdate[i] = update;
    }
  }

  public void checkRes() {
    if (this.blnPlayerResOK) {
      if (!Map.getInstance().judgeIsDraw(super.shtJudgeX, super.shtImgWidth, super.shtJudgeY, super.shtImgHeight, 16)) {
        this.blnPlayerResOK = false;
        this.releaseRoleRes();
      }
    } else if (Map.getInstance().judgeIsDraw(super.shtJudgeX, super.shtImgWidth, super.shtJudgeY, super.shtImgHeight, 16)) {
      if (this.bytIntensify >= 2) {
        this.loadIntensify();
      }
      this.blnPlayerResOK = true;
    }
  }

  public void addRoleAllRes(DataInputStream dis) {
    try {
      this.addRoleRes(0, dis.readShort(), dis.readShort());
      this.addRoleRes(1, dis.readShort(), dis.readShort());
      this.addRoleRes( - 1, dis.readShort(), dis.readShort());
      dis.readByte();
      this.addRoleRes(2, dis.readShort(), dis.readShort());
      dis.readByte();
      this.addRoleRes(7, dis.readShort(), dis.readShort());
      this.addRoleRes(3, dis.readShort(), dis.readShort());
      short _weaponType = dis.readShort();
      this.bytWeaponPart = ORole.transWeaponType(_weaponType);
      this.addRoleRes(4, dis.readShort(), dis.readShort());
      this.addRoleRes(5, dis.readShort(), dis.readShort());
      this.addRoleRes(6, dis.readShort(), dis.readShort());
      this.addRoleRes(8, dis.readShort(), dis.readShort());
      this.addRoleRes(9, dis.readShort(), dis.readShort());
      this.addRoleRes(10, (short) - 1, (short) - 1);
      this.addRoleRes(11, (short) - 1, (short) - 1);
      this.addRoleRes(12, dis.readShort(), dis.readShort());
      this.addRoleRes(13, dis.readShort(), dis.readShort());
      this.addRoleRes(13, (short) - 1, (short) - 1);
    } catch(IOException var3) {
      DebugFrame.getInstance().logIn("人物组成数据解析错误!!");
    }
  }

  public QSprite addRoleRes(int resType, short pngId, short anuId) {

    return this.addRoleRes(resType, pngId, anuId, true);
  }

  public QSprite addRoleRes(int resType, short pngId, short anuId, boolean isNeedLoadOnTime) {
    if (resType >= 0 && resType <= 15) {
      switch (resType) {
      case 15:
        this.shtHaoQuangANU = anuId;
        this.shtHaoQuangPNG = pngId;
      case - 1 : this.shtHeadwearID = pngId;
        this.shtHeadwearAnuID = anuId;
        break;
      case 0:
        this.shtHeadId = pngId;
        this.shtHeadAnuId = anuId;
        break;
      case 1:
        this.shtHairId = pngId;
        this.shtHairAnuId = anuId;
        break;
      case 2:
        this.shtEquipId = pngId;
        this.shtEquipAnuId = anuId;
        break;
      case 3:
        this.shtLegId = pngId;
        this.shtLegAnuId = anuId;
        break;
      case 4:
        this.shtWeaponId = pngId;
        this.shtWeaponAnuId = anuId;
        break;
      case 5:
        this.shtPetId = pngId;
        this.shtPetAnuId = anuId;
        break;
      case 6:
        this.shtEquipEffectId = pngId;
        this.shtEquipEffectAnuId = anuId;
        break;
      case 7:
        this.shtEquipEffectRoundId = pngId;
        this.shtEquipEffectAnuRoundId = anuId;
        break;
      case 8:
        this.shtWeaponAttackEffectID = pngId;
        this.shtWeaponAttackEffectAnuID = anuId;
        break;
      case 9:
        this.shtWeaponRoundEffectID = pngId;
        this.shtWeaponRoundEffectAnuID = anuId;
      case 10:
      case 11:
      default:
        break;
      case 12:
        this.shtRoleDeadId = pngId;
        this.shtRoleDeadAnuId = anuId;
        break;
      case 13:
        this.shtTailId = pngId;
        this.shtTailAnuId = anuId;
        break;
      case 14:
        this.shtShade = pngId;
        this.shtShadeAnu = anuId;
      }
      if (this.htPlayerData == null) {
        this.htPlayerData = new Hashtable(1);
      }
      this.htPlayerData.put(new Integer(resType), new short[] {
        pngId,
        anuId
      });
      return this.addRoleResData(resType, pngId, anuId, isNeedLoadOnTime);
    } else {
      return null;
    }
  }

  public int getRoleResPoolType(int resType) {
    int poolType = 4;
    if (resType != 10 && resType != 11) {
      if (resType == 2) {
        poolType = 5;
      } else if (resType == 4) {
        poolType = 6;
      }
    } else {
      poolType = 7;
    }
    return poolType;
  }

  public QSprite addRoleResData(int resType, short pngId, short anuId, boolean isNeedLoadOnTime) {
    if (resType == 15) {
      DebugFrame.getInstance().logIn("=====Hao Quang====");
    }
    if (this.s_htRoleParts == null) {
      this.s_htRoleParts = new Hashtable();
    }
    if (pngId != -1 && anuId == -1 || pngId == -1 && anuId != -1 || pngId != 0 && anuId == 0 || pngId == 0 && anuId != 0) {
      DebugFrame.getInstance().logIn("Warning!! 人物png, anu 资源可能错误 Part Id = " + resType + "png = " + pngId + "/anu = " + anuId);
    }
    if (pngId != -1 && anuId != -1 && pngId != 0) {}
    int poolType = this.getRoleResPoolType(resType);
    String encode = this.getRoleSpriteEncode(pngId);
    Hashtable htSprite = (Hashtable) this.s_htRoleParts.get(new Integer(resType));
    if (pngId != -1 && anuId != -1 && pngId != 0 && anuId != 0) {
      QSprite sprite = ImageManager.loadSpriteById(poolType, encode, String.valueOf(anuId), String.valueOf(pngId), Macro.STRING_SPRITE_ROLE_RES[resType], isNeedLoadOnTime, isNeedLoadOnTime);
      if (sprite == null) {
        DebugFrame.getInstance().logIn("Warning!! 添加资源：未找到资源 role id/png/anu" + super.intUserId + "/" + pngId + "/" + anuId);
        return null;
      } else if (sprite.getData() != null && sprite.getPng() != null) {
        if (htSprite == null) {
          htSprite = new Hashtable(1);
          htSprite.put(encode, sprite);
          this.s_htRoleParts.put(new Integer(resType), htSprite);
        } else if (resType != 10 && resType != 11) {
          htSprite.clear();
          htSprite.put(encode, sprite);
        } else if (!htSprite.containsKey(encode)) {
          htSprite.put(encode, sprite);
        }
        return sprite;
      } else {
        return null;
      }
    } else {
      if (resType != 10 && resType != 11) {
        if (htSprite != null) {
          htSprite.clear();
          DebugFrame.getInstance().logIn("Tip!! 删除资源" + resType + "png = " + pngId + "/anu = " + anuId);
        }
      } else {
        DebugFrame.getInstance().logIn("Warning!! 添加的技能资源不存在" + resType + "png = " + pngId + "/anu = " + anuId);
      }
      return null;
    }
  }

  public boolean removeRoleResData(int resType, short pngId, short anuId) {
    if (this.s_htRoleParts == null) {
      return false;
    } else {
      if (pngId != -1 && anuId == -1 || pngId == -1 && anuId != -1 || pngId != 0 && anuId == 0 || pngId == 0 && anuId != 0) {
        DebugFrame.getInstance().logIn("Warning!! 需删除的人物png, anu 错误! Part Id = " + resType + "png = " + pngId + "/anu = " + anuId);
      }
      if (pngId != -1 && anuId != -1 && pngId != 0 && anuId != 0) {
        this.getRoleResPoolType(resType);
        String encode = this.getRoleSpriteEncode(pngId);
        Hashtable htSprite = (Hashtable) this.s_htRoleParts.get(new Integer(resType));
        if (htSprite == null) {
          DebugFrame.getInstance().logIn("Warning!! 未找到资源 role id/png/anu" + super.intUserId + "/" + pngId + "/" + anuId);
          return false;
        } else {
          if (resType != 10 && resType != 11) {
            htSprite.clear();
          } else if (htSprite.containsKey(encode)) {
            htSprite.remove(encode);
          }
          return true;
        }
      } else {
        return false;
      }
    }
  }

  public void releaseRoleRes() {}

  private void loadIntensify() {
    if (this.itsf == null) {
      this.itsf = new Intensify();
    }
    this.itsf.setIntensifyId(this.bytIntensify);
  }

  private void releaseIntensify() {
    if (this.itsf != null) {
      this.itsf.delImg(this.bytIntensify);
      this.itsf = null;
    }
  }

  protected void endMove() {
    if (this.checkIsHoldWeapon() && !this.checkIsShowRidePet()) {
      this.setPull(super.bytDirection);
    } else {
      this.setStand(super.bytDirection);
    }
  }

  protected void doMagic() {
    int _time = (int) System.currentTimeMillis(); ++super.bytFrameIndex;
    if (super.curSkillObj != null) {
      String encode = this.getRoleSpriteEncode(super.curSkillObj.bytSkillPicId);
      if (super.curSkillObj.byteActive == 0) {
        if (super.curSkillObj.shtUseTime > 0) {
          if (super.curSkillObj.shtMagicTime > 0) {
            SkillObject var10000 = super.curSkillObj;
            var10000.shtMagicTime = (short)(var10000.shtMagicTime - (_time - super.intMTime));
          }
          if (super.curSkillObj.shtMagicTime <= 0) {
            this.removeSkill(this.getRoleSpriteEncode(super.curSkillObj.bytSkillPicId));
            this.cleanMagic();
            super.blnTaskOK = true;
            this.pushTask((byte) 2, super.bytDirection);
          }
          if (this.checkFrameDone()) {
            this.setRolePartUpdate(0, false);
            this.setRolePartUpdate(1, false);
            this.setRolePartUpdate(3, false);
            this.setRolePartUpdate(4, false);
            this.setRolePartUpdate(2, false);
          }
        } else {
          if (this.blnUseSpellAction && this.checkFrameDone()) {
            this.setRolePartUpdate(0, false);
            this.setRolePartUpdate(1, false);
            this.setRolePartUpdate(3, false);
            this.setRolePartUpdate(4, false);
            this.setRolePartUpdate(2, false);
            this.blnUseSpellAction = false;
          }
          if (!this.blnUseSpellAction && this.checkFrameDone(super.curSkillObj)) {
            this.removeSkill(this.getRoleSpriteEncode(super.curSkillObj.bytSkillPicId));
            this.cleanMagic();
            super.blnTaskOK = true;
            this.pushTask((byte) 0, super.bytDirection);
          }
        }
      }
    } else {
      this.cleanMagic();
      super.blnTaskOK = true;
      this.pushTask((byte) 0, super.bytDirection);
    }
    super.intMTime = _time;
  }

  public void cleanMagic() {
    super.bytFrameIndex = 0;
    super.bytFrameMax = 0;
    this.resetRolePartUpdate(true);
    this.blnUseSpellAction = false;
    super.curSkillObj = null;
    super.cleanMagic();
  }

  protected void setStand(byte _direction) {
    this.switchActionState((byte) 0);
    super.bytDirection = _direction;
    super.blnTaskOK = true;
    super.bytFrame = 0;
    super.blnIsRealMove = false;
    super.bytFrameIndex = 0;
    this.setRoleAnimation();
  }

  protected void setPull(byte _direction) {
    this.switchActionState((byte) 6);
    super.bytDirection = _direction;
    super.bytFrame = 0;
    super.bytFrameIndex = 0;
    this.setRoleAnimation();
    super.blnTaskOK = true;
    super.bytFrameMax = this.getSpriteFrameMax(4, this.getRoleSpriteEncode(this.shtWeaponId), 1);
  }

  protected void doPull() {++super.bytFrameIndex;
    if (this.checkFrameDone()) {
      super.blnTaskOK = true;
      this.setStand(super.bytDirection);
    }
  }

  protected void setDead(byte _direction) {
    ImageManager.getInstance().addDeadImg();
    this.delStall();
    this.switchActionState((byte) 5);
    super.bytDirection = _direction;
    super.bytFrameIndex = 0;
    this.blnRelive = false;
    super.intsDeBuff = null;
    super.strsDeBuff = null;
    super.intsBuff = null;
    super.strsBuff = null;
    this.cleanAllMagic();
    if (DialogUI.getInstance() != null) {
      DialogUI.getInstance().delDialogBuff(super.intUserId);
    }
    super.bytSpecialtiesState = null;
    this.cleanTask();
    this.setRoleAnimation();
  }

  protected void doDead() {
    if (this.blnRelive) {
      super.blnTaskOK = true;
      super.intSkillDownLayerEffectID = -1;
      super.bytDirection = 2;
      this.setStand(super.bytDirection);
      ImageManager.getInstance().delDeadImg();
      this.blnRelive = false;
      Param.lngDeadCountDownStartTime = -1L;
    }
  }

  protected void setFight(byte _direction) {
    if (Macro.bytGameType == 1 && !Map.getInstance().judgeIsDraw(super.shtJudgeX, super.shtImgWidth, super.shtJudgeY, super.shtImgHeight)) {
      this.setStand(super.bytDirection);
    } else {
      this.switchActionState((byte) 2);
      super.bytDirection = _direction;
      super.bytFrame = 0;
      super.bytFrameIndex = 0;
      this.setRoleAnimation();
      super.bytFrameMax = this.getSpriteFrameMax(2, this.getRoleSpriteEncode(this.shtEquipId), 1);
    }
  }

  protected void doFight() {++super.bytFrameIndex;
    if (this.checkFrameDone()) {
      super.blnTaskOK = true;
      super.bytFrameIndex = 0;
      this.setStand(super.bytDirection);
    }
  }

  protected void setMagic(byte _direction) {
    if (!Map.getInstance().judgeIsDraw(super.shtJudgeX, super.shtImgWidth, super.shtJudgeY, super.shtImgHeight)) {
      this.setStand(super.bytDirection);
    } else {
      this.switchActionState((byte) 4);
      super.bytDirection = _direction;
      super.bytFrameIndex = 0;
      if (super.curSkillObj.shtUseTime <= 0) {
        DebugFrame.getInstance().logIn("其他玩家使用瞬时技能player id/png id/anu id" + super.intUserId + "/" + super.curSkillObj.bytSkillPicId + "/" + super.curSkillObj.bytSkillAnuId);
        this.setRoleAnimation(true);
        if (super.bytAnimState == 9) {
          this.blnUseSpellAction = true;
        }
        if (this.blnUseSpellAction) {
          super.bytFrameMax = this.getSpriteFrameMax(2, this.getRoleSpriteEncode(this.shtEquipId), 1);
        }
        this.setSkillFrame(super.curSkillObj, 1);
      } else {
        DebugFrame.getInstance().logIn("其他玩家使用持续性蓄力技能player id/png id/anu id" + super.intUserId + "/" + super.curSkillObj.bytSkillPicId + "/" + super.curSkillObj.bytSkillAnuId);
        this.setRoleAnimation(true);
        this.blnKeepMagic = true;
        if (super.bytAnimState == 9) {
          this.blnUseSpellAction = true;
        }
        super.bytFrameMax = this.getSpriteFrameMax(2, this.getRoleSpriteEncode(this.shtEquipId), 1);
      }
    }
  }

  protected void setCartoon(byte _type) {
    if (Map.getInstance().judgeIsDraw(super.shtJudgeX, super.shtImgWidth, super.shtJudgeY, super.shtImgHeight)) {
      switch (_type) {
      case 1:
        this.addJumpImg();
      case 2:
      default:
        break;
      case 3:
        this.addLvUPImg();
      }
      this.switchActionState((byte) 3);
      this.bytCartoon = _type;
      super.bytFrame = 0;
      this.cleanAllMagic();
      this.setRoleAnimation();
    } else {
      this.setStand(super.bytDirection);
    }
  }

  protected void doCartoon() {++super.bytFrame;
    if (this.bytCartoon == 3 && super.sprLevelUp.isPlayDone()) {
      this.bytCartoon = 0;
      this.delLvUPImg();
      this.setStand(super.bytDirection);
    }
    if (this.bytCartoon == 1 && super.sprEnterJump.isPlayDone()) {
      this.bytCartoon = 0;
      ORPMe.ME.sendMoveTask();
      NetParse.getInstance().setInitLoadingPre();
      NetSend.getInstance().sendChangeMap(Map.getInstance().shtOutJumpPlace[ORPMe.ME.shtEvent][2], Map.getInstance().shtOutJumpPlace[ORPMe.ME.shtEvent][0], Map.getInstance().shtOutJumpPlace[ORPMe.ME.shtEvent][1]);
      NetParse.getInstance().setInitLoading();
      this.delJumpImg();
      this.setStand(super.bytDirection);
    }
  }

  protected void melogic(int _time) {}

  protected void withMeLogic(int _time) {
    if (this.playerFollowPet != null && this.playerFollowPet.bytState == 0) {
      this.playerFollowPet.checkRole(super.bytTileX, super.bytTileY, super.bytRoleMoveFrame);
    }
  }

  protected void checkEvent() {
    short intEvent = Map.getInstance().shtsMapEvent[super.bytTileY][super.bytTileX];
    if (intEvent > 0 && intEvent >= 101 && intEvent < 201) {
      intEvent = (short)(intEvent - 101);
      this.setTileXY(Map.getInstance().bytInJumpPlace[intEvent][2], Map.getInstance().bytInJumpPlace[intEvent][3]);
      this.setStand(super.bytDirection);
    }
  }

  public void setStandPlayerNotMe() {
    if (this.playerFollowPet != null) {
      this.playerFollowPet.forceSetStand();
    }

  }

  public void draw(Graphics g) {
    int _drawx = super.shtJudgeX - Param.getInstance().CAMERAX;
    int _drawy = super.shtJudgeY - Param.getInstance().CAMERAY;
    this.draw(g, _drawx, _drawy);
  }

  public void drawRolePortrait(Graphics g) {
    int _drawPortraitx = 40;
    int _drawPortraity = 40;
    playerPortraitImageGraphics.setClip(0, 0, 20, 20);
    this.draw(playerPortraitImageGraphics, _drawPortraitx, _drawPortraity);
    g.drawImage(playerPortraitImage, 0, 0, 0);
  }

  public void draw(Graphics g, int xoff, int yoff) {
    if (super.shadeSprInstance != null && super.intShadeAnimation != -1) {
      super.shadeSprInstance.drawAnimationFrame(g, super.intShadeAnimation, 0, xoff, yoff);
    }
    QSprite sprite = null;
    Hashtable htSprite = null;
    byte[] layers = IRoleDefine.ROLE_LAYER_TABLE[this.roleActionId];
    // Vu khi dang o phia truoc than (sau ao giap) nhung bi chan nua boi lop chan/giap ve sau nen nhin nhu "xuyen qua nguoi":
    // chuyen vu khi ra ve sau cung (chi khi no von da o truoc ao giap).
    int wPos = -1, ePos = -1;
    for (int i = 0; i < layers.length; ++i) {
      if (layers[i] == 4 && wPos < 0) wPos = i;
      if (layers[i] == 2 && ePos < 0) ePos = i;
    }
    boolean weaponLast = wPos > ePos && ePos >= 0;
    for (int partIndex = 0; partIndex < layers.length; ++partIndex) {
      int partsId = layers[partIndex];
      if (weaponLast && (partsId == 4 || partsId == 9)) {
        continue;
      }
      if (partsId >= 0 && partsId <= 15) {
        htSprite = (Hashtable) this.s_htRoleParts.get(new Integer(partsId));
        if (htSprite != null) {
          Enumeration enumSprite = htSprite.elements();
          while (enumSprite.hasMoreElements()) {
            sprite = (QSprite) enumSprite.nextElement();
            if (sprite != null && sprite.getAnimation() != -1) {
              if (partsId == ROLE_EFFECT_SKILL_UP_LAYER || partsId == ROLE_EFFECT_SKILL_DOWN_LAYER) {
                ORole.drawFx(g, sprite, xoff, yoff);   // hieu ung ky nang nguoi choi: phong cho ro
              } else if (partsId == 9) {
                this.drawWeaponFx(g, sprite, xoff, yoff);   // Rubi: vong sang vu khi dat giua than
              } else {
                sprite.drawAnimation(g, xoff, yoff);
              }
            }
          }
        }
      }
    }
    if (weaponLast) {
      htSprite = (Hashtable) this.s_htRoleParts.get(new Integer(4));
      if (htSprite != null) {
        Enumeration enumSprite = htSprite.elements();
        while (enumSprite.hasMoreElements()) {
          sprite = (QSprite) enumSprite.nextElement();
          if (sprite != null && sprite.getAnimation() != -1) {
            sprite.drawAnimation(g, xoff, yoff);
          }
        }
      }
      htSprite = (Hashtable) this.s_htRoleParts.get(new Integer(9));
      if (htSprite != null) {
        Enumeration enumSprite = htSprite.elements();
        while (enumSprite.hasMoreElements()) {
          sprite = (QSprite) enumSprite.nextElement();
          if (sprite != null && sprite.getAnimation() != -1) {
            this.drawWeaponFx(g, sprite, xoff, yoff);
          }
        }
      }
    }
    switch (super.bytState) {
    case 3:
      if (this.bytCartoon == 1) {
        super.sprEnterJump.drawAnimation(g, xoff, yoff);
      } else if (this.bytCartoon != 2 && this.bytCartoon == 3) {
        super.sprLevelUp.drawAnimation(g, xoff, yoff);
      }
    default:
    }
  }

  /** Hieu ung phat sang vu khi (lop 9): dich cho tam hieu ung trung tam than (lop giap 2), khong lech theo tay cam. */
  private void drawWeaponFx(Graphics g, QSprite fx, int xoff, int yoff) {
    int[] fc = fx.frameCenter();
    int[] bc = null;
    Hashtable body = (Hashtable) this.s_htRoleParts.get(new Integer(2));
    if (body != null) {
      for (Enumeration e = body.elements(); e.hasMoreElements() && bc == null;) {
        QSprite b = (QSprite) e.nextElement();
        if (b != null && b.getAnimation() != -1) bc = b.frameCenter();
      }
    }
    if (fc == null || bc == null) {
      fx.drawAnimation(g, xoff, yoff);
      return;
    }
    fx.drawAnimation(g, xoff + bc[0] - fc[0], yoff + bc[1] - fc[1]);
  }

  public void update() {
    this.updateAllRoleSprite();
    this.updateRoleSkill();
    switch (super.bytState) {
    case 3:
      if (this.bytCartoon == 1) {
        super.sprEnterJump.update();
      } else if (this.bytCartoon != 2 && this.bytCartoon == 3) {
        super.sprLevelUp.update();
      }
    }
    int k;
    if (super.fightValue != null) {
      k = 0;
      while (k < super.fightValue.size()) {
        if (((FightValue) super.fightValue.elementAt(k)).update()) {++k;
        } else {
          super.fightValue.removeElementAt(k);
          super.intsDamageData = null;
          super.intsDamageType = null;
        }
      }
    }
    if (super.addValue != null) {
      k = 0;
      while (k < super.addValue.size()) {
        if (((FightValue) super.addValue.elementAt(k)).update()) {++k;
        } else {
          super.addValue.removeElementAt(k);
          super.intsCureData = null;
        }
      }
    }
    if (super.addValueMp != null) {
      k = 0;
      while (k < super.addValueMp.size()) {
        if (((FightValue) super.addValueMp.elementAt(k)).update()) {++k;
        } else {
          super.addValueMp.removeElementAt(k);
          super.intsMpDate = null;
        }
      }
    }
  }

  public void updateRoleSkill() {
    Enumeration enumSkill = super.vecNextSkill.elements();
    while (enumSkill.hasMoreElements()) {
      SkillObject skill = (SkillObject) enumSkill.nextElement();
      if (skill != null) {
        this.updateSkillFrame(skill);
        if (this.isAttackedSkill(skill) && super.bytType == 2) {
          this.getRoleSpriteEncode(skill.bytSkillPicId);
          skill.byteDelay -= DCanvas.getInstance().costTime;
          if (skill.byteDelay < 0L) {
            skill.byteDelay = 0L;
          }
          if (this.checkFrameDone(skill)) {
            this.removeSkill(this.getRoleSpriteEncode(skill.bytSkillPicId));
          }
        }
      }
    }
  }

  private void setRoleSpriteState() {
    switch (super.bytState) {
    case 0:
      if (this.checkIsShowRidePet()) {
        super.bytAnimState = 5;
      } else {
        super.bytAnimState = 0;
      }
      break;
    case 1:
      if (this.checkIsShowRidePet()) {
        super.bytAnimState = 6;
      } else {
        super.bytAnimState = 1;
      }
      break;
    case 2:
      if (this.bytWeaponPart == 601) {
        super.bytAnimState = 7;
      } else if (this.bytWeaponPart == 604) {
        super.bytAnimState = 8;
      } else if (this.bytWeaponPart != 605 && this.bytWeaponPart != 603 && this.bytWeaponPart != 602 && this.bytWeaponPart != 606) {
        super.bytAnimState = this.getRandomKanAction();
      } else {
        super.bytAnimState = this.getRandomKanAction();
      }
      break;
    case 3:
      if (this.checkIsShowRidePet()) {
        super.bytAnimState = 5;
      } else {
        super.bytAnimState = 0;
      }
      break;
    case 4:
      if (super.curSkillObj != null && super.curSkillObj.bytRoleAction >= 0 && super.curSkillObj.bytRoleAction < 12) {
        super.bytAnimState = super.curSkillObj.bytRoleAction;
        DebugFrame.getInstance().logIn("施放技能，设置动作bytAnimState = " + super.bytAnimState);
      } else {
        if (super.curSkillObj == null) {
          DebugFrame.getInstance().logIn("Error!! 当前技能为空! ");
        } else {
          DebugFrame.getInstance().logIn("Tip !! 该技能未指定对应动作! " + ImageManager.EncodespriteId(String.valueOf(super.intUserId), String.valueOf(super.curSkillObj.bytSkillPicId)));
        }
        super.bytAnimState = 0;
      }
      break;
    case 5:
      super.bytAnimState = 11;
      break;
    case 6:
      super.bytAnimState = 2;
    }
  }

  public void setRoleAnimation() {
    this.setRoleAnimation(this.checkSyncAnimation());
  }

  public void setRoleAnimation(boolean forceSet) {
    this.setRoleSpriteState();
    this.setAllRoleSpriteAnimation(forceSet);
  }

  private void setAllRoleSpriteAnimation(boolean forceSet) {
    this.roleActionId = this.getCurrentLayer(super.bytAnimState, ORole.transDirection(super.bytDirection), ORole.transGender(super.bytIsMale));
    DebugFrame.getInstance().logIn("=============bytDirection = " + super.bytDirection);
    for (int partIndex = 0; partIndex < IRoleDefine.ROLE_LAYER_TABLE[this.roleActionId].length; ++partIndex) {

      int partId = IRoleDefine.ROLE_LAYER_TABLE[this.roleActionId][partIndex];

      if (partId >= 0 && partId <= 15) {

        Hashtable htSprite = (Hashtable) this.s_htRoleParts.get(new Integer(partId));
        String encode;
        byte loop;
        if (htSprite != null) {
          for (Enumeration enumSprite = htSprite.keys(); enumSprite.hasMoreElements(); this.setRoleSpriteAnimation(partId, encode, loop, forceSet)) {
            encode = (String) enumSprite.nextElement();
            loop = -1;
            if (partId == 10 || partId == 11) {
              loop = 1;
            }
          }
        }
      }
    }
  }

  public void setRoleSpriteAnimation(int partId, String encode, int loop) {
    this.setRoleSpriteAnimation(partId, encode, loop, false);
  }

  public void setRoleSpriteAnimation(int partId, String encode, int loop, boolean forceSetAnimation) {
    Hashtable htSprite = (Hashtable) this.s_htRoleParts.get(new Integer(partId));
    if (partId == 15) {
      DebugFrame.getInstance().logIn("========Case 15");
      DebugFrame.getInstance().logIn("========htSprite: " + htSprite);
    }
    if (htSprite == null) {
      DebugFrame.getInstance().logIn("Error!! 人物组成没找到对应sprite 人物Part Id = " + partId);
    } else {
      QSprite sprite = (QSprite) htSprite.get(encode);
      if (sprite == null) {
        DebugFrame.getInstance().logIn("Error!! 设置人物组成动画Animation 没找到对应sprite");
      } else {
        int sprAnimation = -1;
        switch (partId) {

        case - 1 : sprAnimation = this.getHead_Anim_Id(super.bytAnimState, ORole.transDirection(super.bytDirection));
          break;
        case 0:
          sprAnimation = this.getHead_Anim_Id(super.bytAnimState, ORole.transDirection(super.bytDirection));
          break;
        case 1:
          sprAnimation = this.getHead_Anim_Id(super.bytAnimState, ORole.transDirection(super.bytDirection));
          break;
        case 2:
          sprAnimation = this.getEquip_anim_id(super.bytAnimState, ORole.transDirection(super.bytDirection), ORole.transGender(super.bytIsMale));
          break;
        case 3:
          sprAnimation = this.getLeg_anim_id(super.bytAnimState, ORole.transDirection(super.bytDirection), ORole.transGender(super.bytIsMale));
          break;
        case 4:
          sprAnimation = this.getWeapon_Anim_Id(super.bytAnimState, ORole.transDirection(super.bytDirection), this.bytWeaponPart);
          break;
        case 5:
          sprAnimation = this.getPet_Anim_Id(super.bytAnimState, ORole.transDirection(super.bytDirection));
          break;
        case 6:
          sprAnimation = this.getEqupEffect_Anim_Id(super.bytAnimState, ORole.transDirection(super.bytDirection));
          break;
        case 7:
          sprAnimation = this.getEqupEffectRound_Anim_Id(super.bytAnimState, ORole.transDirection(super.bytDirection));
          break;
        case 8:
          sprAnimation = this.getWeapon_Effect_Attack_Anim_Id(super.bytAnimState, ORole.transDirection(super.bytDirection), this.bytWeaponPart);
          break;
        case 9:
          sprAnimation = this.getWeapon_Effect_Round_Anim_Id(super.bytAnimState, ORole.transDirection(super.bytDirection), this.bytWeaponPart);
          break;
        case 10:
        case 11:
          SkillObject skill = (SkillObject) super.vecNextSkill.get(encode);
          if (skill != null) {
            sprAnimation = this.getSkill_Anim_Id(super.bytAnimState, ORole.transDirection(super.bytDirection), skill.blnSkillMultiAnimation);
            loop = skill.byteLoop;
          }
          break;
        case 12:
          sprAnimation = this.getDeadSoulAnim_Id();
          break;
        case 13:
          sprAnimation = this.getLeg_anim_id(super.bytAnimState, ORole.transDirection(super.bytDirection), ORole.transDirection(super.bytIsMale));
          break;
        case 15:
          sprAnimation = this.getHead_Anim_Id(super.bytAnimState, ORole.transDirection(super.bytDirection));
        case 14:
          sprAnimation = this.getShade_Anim_Id(this.shtPetId != -1);

        }

        if (sprAnimation != -1 && sprAnimation != sprite.getAnimation() || forceSetAnimation && sprAnimation != -1) {
          sprite.setLoopOffset(loop);
          sprite.setAnimation(sprAnimation);
        }
      }
    }
  }

  public void setRoleSpriteAnimation2(int partId, String encode, int loop, boolean forceSetAnimation) {
    Hashtable htSprite = (Hashtable) this.s_htRoleParts.get(new Integer(partId));
    if (htSprite == null) {
      DebugFrame.getInstance().logIn("Error!! 人物组成没找到对应sprite 人物Part Id = " + partId);
    } else {
      QSprite sprite = (QSprite) htSprite.get(encode);
      if (sprite == null) {
        DebugFrame.getInstance().logIn("Error!! 设置人物组成动画Animation 没找到对应sprite");
      } else {
        int sprAnimation = -1;
        switch (partId) {

        case - 1 : sprAnimation = this.getHead_Anim_Id(super.bytAnimState, ORole.transDirection(super.bytDirection));
          break;
        case 0:
          sprAnimation = this.getHead_Anim_Id(super.bytAnimState, ORole.transDirection(super.bytDirection));
          break;
        case 1:
          sprAnimation = this.getHead_Anim_Id(super.bytAnimState, ORole.transDirection(super.bytDirection));
          break;
        case 2:
          sprAnimation = this.getEquip_anim_id(super.bytAnimState, ORole.transDirection(super.bytDirection), ORole.transGender(super.bytIsMale));
          break;
        case 3:
          sprAnimation = this.getLeg_anim_id(super.bytAnimState, ORole.transDirection(super.bytDirection), ORole.transGender(super.bytIsMale));
          break;
        case 4:
          sprAnimation = this.getWeapon_Anim_Id(super.bytAnimState, ORole.transDirection(super.bytDirection), this.bytWeaponPart);
          break;
        case 5:
          sprAnimation = this.getPet_Anim_Id(super.bytAnimState, ORole.transDirection(super.bytDirection));
          break;
        case 6:
          sprAnimation = this.getEqupEffect_Anim_Id(super.bytAnimState, ORole.transDirection(super.bytDirection));
          break;
        case 7:
          sprAnimation = this.getEqupEffectRound_Anim_Id(super.bytAnimState, ORole.transDirection(super.bytDirection));
          break;
        case 8:
          sprAnimation = this.getWeapon_Effect_Attack_Anim_Id(super.bytAnimState, ORole.transDirection(super.bytDirection), this.bytWeaponPart);
          break;
        case 9:
          sprAnimation = this.getWeapon_Effect_Round_Anim_Id(super.bytAnimState, ORole.transDirection(super.bytDirection), this.bytWeaponPart);
          break;
        case 10:
        case 11:
          SkillObject skill = (SkillObject) super.vecNextSkill.get(encode);
          if (skill != null) {
            sprAnimation = this.getSkill_Anim_Id(super.bytAnimState, ORole.transDirection(super.bytDirection), skill.blnSkillMultiAnimation);
            loop = skill.byteLoop;
          }
          break;
        case 12:
          sprAnimation = this.getDeadSoulAnim_Id();
          break;
        case 13:
          sprAnimation = this.getLeg_anim_id(super.bytAnimState, ORole.transDirection(super.bytDirection), ORole.transDirection(super.bytIsMale));
          break;
        case 14:
          sprAnimation = this.getShade_Anim_Id(this.shtPetId != -1);
        case 15:
          sprAnimation = 1;
        }

        if (sprAnimation != -1 && sprAnimation != sprite.getAnimation() || forceSetAnimation && sprAnimation != -1) {
          sprite.setLoopOffset(loop);
          sprite.setAnimation(sprAnimation);
        }
      }
    }
  }

  public static byte getResPartByResPath(String resDir) {
    byte rolePart = -1;
    if (resDir != null && !resDir.equals("")) {
      for (byte index = 0; index < Macro.STRING_SPRITE_ROLE_RES.length; ++index) {
        if (resDir.equals(Macro.STRING_SPRITE_ROLE_RES[index])) {
          rolePart = index;
        }
      }
    }
    return rolePart;
  }

  public void recvSyncRole(String resPath, int[] resType) {
    String resDir = ImageManager.parseResDirName(resPath);
    byte rolePart = getResPartByResPath(resDir);
    if (this.htPlayerData != null && this.htPlayerData.containsKey(new Integer(rolePart))) {
      short[] roleResId = (short[]) this.htPlayerData.get(new Integer(rolePart));
      if (roleResId != null && roleResId.length == 2 && (resType[1] == 1 && roleResId[0] == resType[2] || resType[1] == 2 && roleResId[1] == resType[2])) {
        String pngPath = "/" + Macro.STRING_SPRITE_ROLE_RES[rolePart] + "/" + roleResId[0] + ".png";
        String anuPath = "/" + Macro.STRING_SPRITE_ROLE_RES[rolePart] + "/" + roleResId[1] + ".anu";
        int poolType = this.getRoleResPoolType(rolePart);
        if (ImageManager.getData(poolType, anuPath) != null && ImageManager.getPng(poolType, pngPath) != null) {
          this.addRoleResData(rolePart, roleResId[0], roleResId[1], true);
          this.setRoleAnimation(true);
          String info = "Lấy dữ liệu từ máy chủ, và các ký tự liên quan đồng bộ hóa chuỗi khung hoạt hình!";
          DebugFrame.getInstance().logIn(info);
        }
      }
    }
  }

  private int fxSub;

  private void updateAllRoleSprite() {
    if (super.blnIsUpdate) {
      boolean fxTick = ++this.fxSub >= ORole.FX_SLOW;
      if (fxTick) {
        this.fxSub = 0;
      }
      QSprite sprite = null;
      Hashtable htSprite = null;
      for (int partIndex = 0; partIndex < IRoleDefine.ROLE_LAYER_TABLE[this.roleActionId].length; ++partIndex) {
        int partsId = IRoleDefine.ROLE_LAYER_TABLE[this.roleActionId][partIndex];
        if (this.getRolePartUpdate(partsId) && partsId >= 0 && partsId <= 15) {
          if (!fxTick && (partsId == ROLE_EFFECT_SKILL_UP_LAYER || partsId == ROLE_EFFECT_SKILL_DOWN_LAYER)) {
            continue; // hieu ung ky nang: chi sang khung moi FX_SLOW nhip
          }
          htSprite = (Hashtable) this.s_htRoleParts.get(new Integer(partsId));
          if (htSprite != null) {
            Enumeration enumSprite = htSprite.elements();
            while (enumSprite.hasMoreElements()) {
              sprite = (QSprite) enumSprite.nextElement();
              if (sprite != null && sprite != null) {
                sprite.update();
              }
            }
          }
        }
      }
    }
  }

  public void drawName(Graphics g, byte _type) {
    if (super.bytDrawNameType != _type) {
      this.setDrawName(_type);
    }
    int _roleHpNameHeight = 8;
    if (this.checkIsShowRidePet()) {
      _roleHpNameHeight = 33;
    }
    if (!this.blnStall) {
      int _fcolor;
      int _bcolor;
      if (_type == 4) {
        if (!super.blnIsAttack) {
          _fcolor = 16755968;
          _bcolor = 13184772;
        } else {
          _fcolor = 180465;
          _bcolor = 682377;
        }
        GameUI.getInstance().drawHP(g, super.shtJudgeX + super.shtDrawNameX - Param.getInstance().CAMERAX, super.shtJudgeY + super.shtDrawNameY - Param.getInstance().CAMERAY - _roleHpNameHeight, super.intHP, super.intHPMax, _fcolor, _bcolor);
        if (super.strConsortia != null && !super.strConsortia.equals("")) {

          StringManager.drawMarginateString2(g, 0, IDefines.FACTION_NAME_COLOUR[0], "<" + super.strConsortia + "> " + super.societyName, super.shtJudgeX + super.shtDrawNameX - Param.getInstance().CAMERAX, super.shtJudgeY + super.shtDrawNameY - Param.getInstance().CAMERAY - _roleHpNameHeight - Macro.FONTHEIGHT, 33);
        }
      } else {
        if (super.strConsortia != null && !super.strConsortia.equals("")) {
          StringManager.drawMarginateString2(g, 0, IDefines.FACTION_NAME_COLOUR[0], "<" + super.strConsortia + "> " + super.societyName, super.shtJudgeX + super.shtDrawNameX - Param.getInstance().CAMERAX, super.shtJudgeY + super.shtDrawNameY - Param.getInstance().CAMERAY - _roleHpNameHeight - Macro.FONTHEIGHT, 33);
        }
        if (!super.blnIsAttack) {
          if (super.blnCountry) {
            if (this.blnTeam) {
              _fcolor = 2397918;
              _bcolor = 3158064;
            } else {
              _fcolor = 16777215;
              _bcolor = 3158064;
            }
          } else {
            _fcolor = 2809068;
            _bcolor = 156560;
          }
          if (super.strDanhHieu != "") {
            try {
              String[] lstSTR = Helper.split(new StringBuffer(super.strDanhHieu), "-");
              String dh_name = lstSTR[0];
              int color1 = Integer.parseInt(lstSTR[1]);
              int color2 = Integer.parseInt(lstSTR[2]);
              int kkkk = 15;
              if (super.strConsortia != null && !super.strConsortia.equals("")) {
                kkkk = 30;
              }
              StringManager.drawMarginateString2(g, color1, color2, dh_name, super.shtJudgeX + super.shtDrawNameX - Param.getInstance().CAMERAX, super.shtJudgeY + super.shtDrawNameY - Param.getInstance().CAMERAY - _roleHpNameHeight - kkkk, 33);
            } catch(Exception ssa) {}
          }
          StringManager.drawMarginateString2(g, 0, _fcolor, super.strDrawName + super.strDebugInfo, super.shtJudgeX + super.shtDrawNameX - Param.getInstance().CAMERAX, super.shtJudgeY + super.shtDrawNameY - Param.getInstance().CAMERAY - _roleHpNameHeight, 33);
        } else {
          if (super.strDanhHieu != "") {
            try {
              String[] lstSTR = Helper.split(new StringBuffer(super.strDanhHieu), "-");
              String dh_name = lstSTR[0];
              int color1 = Integer.parseInt(lstSTR[1]);
              int color2 = Integer.parseInt(lstSTR[2]);
              int kkkk = 15;
              if (super.strConsortia != null && !super.strConsortia.equals("")) {
                kkkk = 30;
              }
              StringManager.drawMarginateString2(g, color1, color2, dh_name, super.shtJudgeX + super.shtDrawNameX - Param.getInstance().CAMERAX, super.shtJudgeY + super.shtDrawNameY - Param.getInstance().CAMERAY - _roleHpNameHeight - kkkk, 33);
            } catch(Exception ssa) {}
          }
          StringManager.drawMarginateString2(g, 0, 13762595, super.strDrawName + super.strDebugInfo, super.shtJudgeX + super.shtDrawNameX - Param.getInstance().CAMERAX + 1, super.shtJudgeY + super.shtDrawNameY - Param.getInstance().CAMERAY - _roleHpNameHeight, 33);
        }
      }
    } else if (_type % 2 == 0) {
      this.drawStallInfo(g, this.strStallInfo, 15326509);
    } else {
      this.drawStallInfo(g, MenuUI.getInstance().strShopName, 16777215);
    }
  }

  protected void drawStallInfo(Graphics g, String _str, int _c) {
    int _roleHpNameHeight = 8;
    if (this.checkIsShowRidePet()) {
      _roleHpNameHeight = 33;
    }
    int _drawx = super.shtJudgeX - Param.getInstance().CAMERAX + super.shtDrawNameX - Macro.font.stringWidth(_str) / 2;
    int _drawy = super.shtJudgeY - Param.getInstance().CAMERAY - 16 - super.shtImgHeight - _roleHpNameHeight;
    LayoutStyle.getInstance().drawChat(g, _drawx, _drawy, (String) _str, (byte) 3);
    if (super.strConsortia != null && !super.strConsortia.equals("")) {
      StringManager.drawShadowWord(g, "<" + super.strConsortia + "> " + super.societyName, _drawx, _drawy - Macro.FONTHEIGHT - 1, IDefines.FACTION_NAME_COLOUR[0], IDefines.FACTION_NAME_COLOUR[1], 20);
    }
  }

  public void delRole() {
    super.delRole();
    if (super.bytState == 5) {
      ImageManager.getInstance().delDeadImg();
    } else if (super.bytState == 3) {
      if (this.bytCartoon == 3) {
        this.delLvUPImg();
      } else if (this.bytCartoon == 1) {
        this.delJumpImg();
      }
    }
    this.delPet();
    if (Macro.BLN_LEVEL_FUNCTION_EQUIP) {
      ResPoolLevelFunction.getInstance().LevelFunction_pop((byte) 1, this, (short[]) null);
      ResPoolLevelFunction.getInstance().LevelFunction_update((byte) 1);
    }
    if (Macro.BLN_LEVEL_FUNCTION_WEAPON) {
      ResPoolLevelFunction.getInstance().LevelFunction_pop((byte) 2, this, (short[]) null);
      ResPoolLevelFunction.getInstance().LevelFunction_update((byte) 2);
    }
    this.cleanMagic();
  }

  protected void setDrawName(byte _type) {
    super.bytDrawNameType = _type;
    switch (_type) {
    case 0:
      super.strDrawName = super.strNickName;
      break;
    case 1:
      super.strDrawName = "LV " + super.shtLevel;
      break;
    case 2:
      super.strDrawName = super.strConsortia;
      break;
    case 3:
      super.strDrawName = ORole.getOccName(super.bytOccupation);
      break;
    case 4:
      super.strDrawName = null;
    }
  }

  public void setPet(int _id, short _picid, short _anuId, short _type, String _strname) {
    if (this.playerFollowPet != null) {
      this.delPet();
    }
    if (_type != 1) {

      this.playerFollowPet = new PetObject();
      this.playerFollowPet.setPetPic(_id, _picid, _anuId, super.intUserId, _type, _strname);
      this.playerFollowPet.newPet(super.bytTileX, super.bytTileY);
      GameUI.getInstance().addObject(this.playerFollowPet);
    }
  }

  public void delPet() {
    if (this.playerFollowPet != null) {
      GameUI.getInstance().delVObject(this.playerFollowPet);
      this.playerFollowPet = null;
    }
  }

  public void setStall(String _str) {
    this.strStallInfo = _str;
    this.blnStall = true;
    if (Param.getInstance().sprStallInstance == null) {
      Param.getInstance().sprStallInstance = ImageManager.loadSpriteById(3, "sellshop", "sellshop", "sellshop", "ingame");
      Param.getInstance();
      Param.shtSprStallInstanceNum = 0;
    }
    this.sprStallInstance = Param.getInstance().sprStallInstance;
    this.sprStallInstance.setAnimation(0);
    Param.getInstance(); ++Param.shtSprStallInstanceNum;
  }

  public void delStall() {
    this.blnStall = false;
    this.strStallInfo = null;
    this.sprStallInstance = null;
    Param.getInstance(); --Param.shtSprStallInstanceNum;
    Param.getInstance();
    if (Param.shtSprStallInstanceNum <= 0) {
      Param.getInstance().sprStallInstance = null;
    }
  }

  public void setSpeed(byte _speedType) {
    super.bytSpeed = IRoleDefine.ROLE_SPEED[_speedType - 1];
    DebugFrame.getInstance().logIn("Role id/speed" + super.intUserId + "/" + super.bytSpeed);
  }

  public int getEquip_anim_id(int action, int direction, int gender) {
    int animId = action * 5 + direction;
    if (direction == 1 && gender == 2 || direction > 1) {++animId;
    }
    return animId;
  }

  public int getLeg_anim_id(int action, int direction, int gender) {
    int animId = action * 5 + direction;
    if (direction > 1) {++animId;
    }
    return animId;
  }

  public int getHead_Anim_Id(int action, int direction) {
    return action * 4 + direction;
  }

  public int getPet_Anim_Id(int action, int direction) {
    if (action != 6 && action != 5) {
      DebugFrame.getInstance().logIn("Warning!! getPet_Anim_Id Error! action is not driving pet or pet action error");
      return - 1;
    } else {
      return (action - 5) * 4 + direction;
    }
  }

  public int getEqupEffect_Anim_Id(int action, int direction) {
    int actionID = 0;
    return actionID;
  }

  public int getEqupEffectRound_Anim_Id(int action, int direction) {
    int actionID = 0;
    if (action == 6 || action == 5) {
      actionID = 1;
    }
    return actionID;
  }

  public int getSkill_Anim_Id(int action, int direction, boolean withDir) {
    int actionID = 0;
    if (withDir) {
      actionID = direction;
    }
    return actionID;
  }

  public int getShade_Anim_Id(boolean ridePet) {
    return ridePet ? 0 : 0;
  }

  public int getWeapon_Anim_Id(int action, int direction, int weapon) {
    boolean iserror = false;
    switch (weapon) {
    case 601:
      if (action > 7) {
        iserror = true;
      }
      break;
    case 602:
      if (action > 9) {
        iserror = true;
      }
      break;
    case 603:
      if (action > 9) {
        iserror = true;
      }
      break;
    case 604:
      if (action > 8) {
        iserror = true;
      }
      break;
    case 605:
      if (action > 9) {
        iserror = true;
      }
    }
    if (iserror) {
      DebugFrame.getInstance().logIn("getWeapon_Anim_Id error! action is not exist refer to this weapon...");
      DebugFrame.getInstance().logIn("Action = " + action + "weapon = " + weapon);
      return - 1;
    } else {
      return action * 4 + direction;
    }
  }

  public int getWeapon_Effect_Attack_Anim_Id(int action, int direction, int weapon) {
    boolean iserror = false;
    int animId = -1;
    if (weapon == 601 && action != 7) {
      iserror = true;
    } else if (weapon == 604 && action != 8) {
      iserror = true;
    }
    if (iserror) {
      DebugFrame.getInstance().logIn("getWeapon_Effect_Attack_Anim_Id Error! Action is not match weapon and effect");
      DebugFrame.getInstance().logIn("Action = " + action + "weapon = " + weapon);
      return animId;
    } else {
      if (action != 3 && action != 4) {
        animId = direction;
      } else {
        animId = (action - 3) * 4 + direction;
      }
      return animId;
    }
  }

  public int getWeapon_Effect_Round_Anim_Id(int action, int direction, int weapon) {
    int actionID = -1;
    int[] weaponTypeIndex = new int[] {
      601,
      605,
      602,
      604,
      603,
      606
    };
    int tmpWeaponTypeIndex;
    for (tmpWeaponTypeIndex = 0; tmpWeaponTypeIndex < weaponTypeIndex.length && weapon != weaponTypeIndex[tmpWeaponTypeIndex]; ++tmpWeaponTypeIndex) {}
    if (tmpWeaponTypeIndex < weaponTypeIndex.length) {
      int framePerWeapon = 16;
      actionID = tmpWeaponTypeIndex * framePerWeapon;
      if (action == 0) {
        actionID += direction;
      } else if (action == 1) {
        actionID += action * 4 + direction;
      } else if (action == 5) {
        actionID += 8 + direction;
      } else if (action == 6) {
        actionID += 12 + direction;
      }
    }
    return actionID;
  }

  public int getDeadSoulAnim_Id() {
    return 0;
  }

  private int getCurrentLayer(int action, int direction, int gender) {
    return this.getEquip_anim_id(action, direction, gender);
  }

  protected boolean checkIsRidePet() {
    return super.blnSelectedRide;
  }

  protected boolean checkIsShowRidePet() {
    return this.checkIsRidePet() && !super.blnNeedConcealRidePet;
  }

  protected byte getRandomKanAction() {
    byte action = (byte) Common.getRandom(3, 5);
    DebugFrame.getInstance().logIn("Random Kan Action(3, 4):" + action);
    if (action < 3 || action > 4) {
      action = 3;
    }
    return action;
  }

  protected boolean checkIsHoldWeapon() {
    return this.shtWeaponId != -1 && this.shtWeaponAnuId != -1 && this.shtWeaponId != 0 && this.shtWeaponAnuId != 0;
  }

  protected boolean checkIsNeedPull() {
    return this.checkIsHoldWeapon() && super.bytState == 1 && !this.checkIsShowRidePet();
  }

  protected byte getSpriteFrameMax(int partId, String encodeId, int loop) {
    byte frameMax = 0;
    Hashtable sprite = (Hashtable) this.s_htRoleParts.get(new Integer(partId));
    QSprite sprSkill = null;
    if (sprite != null) {
      if (sprite.containsKey(encodeId)) {
        sprSkill = (QSprite) sprite.get(encodeId);
      }
      if (sprSkill != null && sprSkill.spriteId.equals(encodeId)) {
        if (sprSkill.isPlayDone()) {
          frameMax = 0;
        } else if (sprSkill.getAnimation() != -1) {
          if (loop == -1) {
            frameMax = -1;
          } else {
            frameMax = (byte)(sprSkill.getFrameCount() * loop);
          }
        } else {
          frameMax = 0;
        }
      }
    }
    return frameMax;
  }

  protected boolean checkSpriteDone(int partId, String encodeId) {
    Hashtable sprite = (Hashtable) this.s_htRoleParts.get(new Integer(partId));
    QSprite sprSkill = null;
    if (sprite != null) {
      if (sprite.containsKey(encodeId)) {
        sprSkill = (QSprite) sprite.get(encodeId);
      }
      return sprSkill != null && sprSkill.spriteId.equals(encodeId) && sprSkill.isPlayDone();
    } else {
      return true;
    }
  }

  public boolean setSkillFrame(SkillObject skillObj, int loop) {
    if (skillObj != null) {
      skillObj.shtAnimationFrameIndex = 0;
      skillObj.shtAnimationFrameMax = this.getSpriteFrameMax(this.transLayer(skillObj.byteLayer), this.getRoleSpriteEncode(skillObj.bytSkillPicId), 1);
      if (skillObj.shtAnimationFrameMax > 0) {
        skillObj.shtAnimationFrameMax = (short) (skillObj.shtAnimationFrameMax * ORole.FX_SLOW); // hieu ung chay cham thi giu lau tuong ung
      }
    } else {
      DebugFrame.getInstance().logIn("Error! 要设置帧数的技能不存在！");
    }
    return false;
  }

  public void removeSkill(String encodeId) {
    if (super.vecNextSkill != null) {
      SkillObject skill = (SkillObject) super.vecNextSkill.get(encodeId);
      int partId = -1;
      if (skill != null) {
        partId = this.transLayer(skill.byteLayer);
      }
      this.removeSkillSprite(partId, encodeId);
    }
  }

  public void removeSkillSprite(int partId, String encodeId) {
    if (super.vecNextSkill.containsKey(encodeId)) {
      SkillObject skillobj = (SkillObject) super.vecNextSkill.get(encodeId);
      super.vecNextSkill.remove(encodeId);
      if (Macro.BLN_LEVEL_FUNCTION_SKILL) {
        ResPoolLevelFunction.getInstance().LevelFunction_pop((byte) 0, this, new short[] {
          skillobj.bytSkillPicId,
          skillobj.bytSkillAnuId
        });
      }
    }
    if (this.s_htRoleParts.containsKey(new Integer(partId))) {
      Hashtable htSprite = (Hashtable) this.s_htRoleParts.get(new Integer(partId));
      if (htSprite.containsKey(encodeId)) {
        QSprite sprite = (QSprite) htSprite.get(encodeId);
        sprite = null;
        htSprite.remove(encodeId);
      }
      if (htSprite.isEmpty()) {
        this.s_htRoleParts.remove(new Integer(partId));
      }
    }
  }

  protected void setSpriteLoop(byte loopTimes, int partId, int sprId) {
    super.blnSetAnimStateLoop = true;
    super.bytAnimStateLoop = loopTimes;
    super.bytAnimStateLoopOnPartId = partId;
    super.bytAnimStateLoopOnSprId = sprId;
  }

  protected short checkSkillUseNormalAttack(int oriNormalAttackEffect, int skillEffect) {
    return super.bytState == 4 && super.bytAnimState == 3 ? (short) skillEffect: (short) oriNormalAttackEffect;
  }

  public void setTileXY(byte _x, byte _y) {
    int var10000 = _y - super.bytTileY;
    super.bytTileX = _x;
    super.bytTileY = _y;
    super.shtJudgeX = this.getJudgeX();
    super.shtJudgeY = this.getJudgeY();
  }

  public short getPortraitID(byte Faction, byte sex) {
    short _Portrait = -1;
    if (Faction == 1 && sex == 1) {
      _Portrait = 0;
    } else if (Faction == 1 && sex == 2) {
      _Portrait = 1;
    } else if (Faction == 2 && sex == 1) {
      _Portrait = 2;
    } else if (Faction == 2 && sex == 2) {
      _Portrait = 3;
    }
    return _Portrait;
  }

  public ORPlayer colnePlayerBaseData() {
    ORPlayer _orm = new ORPlayer();
    _orm.newPlayer(super.bytTileX, super.bytTileY);
    _orm.intUserId = -9999;
    _orm.strNickName = super.strNickName;
    _orm.shtLevel = super.shtLevel;
    _orm.bytIsMale = super.bytIsMale;
    _orm.bytCountry = super.bytCountry;
    _orm.blnCountry = true;
    _orm.strConsortia = super.strConsortia;
    _orm.bytOccupation = super.bytOccupation;
    _orm.blnSelectedRide = super.blnSelectedRide;
    this.addAllRolePartData(_orm);
    _orm.shtEquipRealLevel = this.shtEquipRealLevel;
    _orm.shtWeaponLevel = this.shtWeaponLevel;
    _orm.bytWeaponPart = this.bytWeaponPart;
    _orm.bytIntensify = this.bytIntensify;
    _orm.itsf = this.itsf;
    itSelectPetId = itSelectPetId;
    _orm.bytDirection = 2;
    _orm.pushTask((byte) 0, _orm.bytDirection);
    _orm.roleTaskAction(0);
    return _orm;
  }

  public void addAllRolePartData(ORPlayer _orm) {
    _orm.addRoleRes(15, this.shtHaoQuangPNG, this.shtHaoQuangANU);
    _orm.addRoleRes(0, this.shtHeadId, this.shtHeadAnuId);
    _orm.addRoleRes(1, this.shtHairId, this.shtHairAnuId);
    _orm.addRoleRes( - 1, this.shtHeadwearID, this.shtHeadwearAnuID);
    _orm.addRoleRes(2, this.shtEquipId, this.shtEquipAnuId);
    _orm.addRoleRes(3, this.shtLegId, this.shtLegAnuId);
    _orm.addRoleRes(4, this.shtWeaponId, this.shtWeaponAnuId);
    if (this.playerFollowPet != null) {
      //  _orm.addRoleRes(5, this.playerFollowPet.shtPicId, this.playerFollowPet.shtAnuId);
    } else {}
    _orm.addRoleRes(5, this.shtPetId, this.shtPetAnuId);
    _orm.addRoleRes(6, this.shtEquipEffectId, this.shtEquipEffectAnuId);
    _orm.addRoleRes(7, this.shtEquipEffectRoundId, this.shtEquipEffectAnuRoundId);
    _orm.addRoleRes(8, this.shtWeaponAttackEffectID, this.shtWeaponAttackEffectAnuID);
    _orm.addRoleRes(9, this.shtWeaponRoundEffectID, this.shtWeaponRoundEffectAnuID);
    _orm.addRoleRes(10, (short) - 1, (short) - 1);
    _orm.addRoleRes(11, (short) - 1, (short) - 1);
    _orm.addRoleRes(12, this.shtRoleDeadId, this.shtRoleDeadAnuId);
    _orm.addRoleRes(13, this.shtTailId, this.shtTailAnuId);
    _orm.addRoleRes(14, this.shtShade, this.shtShadeAnu);

  }
}