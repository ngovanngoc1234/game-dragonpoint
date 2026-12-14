package model;

import base.DCanvas;
import base.Macro;
import base.Param;
import common.DrawBase;
import face.DialogUI;
import face.GameUI;
import java.util.Enumeration;
import java.util.Hashtable;
import java.util.Vector;
import javax.microedition.lcdui.Graphics;
import javax.microedition.lcdui.Image;
import means.AStar;
import means.DebugFrame;
import means.FightValue;
import means.ImageManager;
import means.QSprite;
import network.NetSend;

public class ORole {

  int intId;
  int intPosX;
  int intPosY;
  public int intEquipEffectID;
  public int intWeaponAttackEffectID;
  public int intWeaponRoundEffectID;
  public int intNormalAttackedEffectID;
  public int intSkillAttackedEffectID;
  public int intPrepareSkillEffectID;
  public int intAssistantSkillEffectID;
  public int intSkillUpLayerEffectID;
  public int intSkillDownLayerEffectID;
  public int intUserId;
  public int uesID;
  public short shtPicId;
  public short shtAnuId;
  public String strResPath;
  public int intPoolType;
  public short shtPicIdDefault;
  public short shtAnuIdDefault;
  public boolean blnNeedUpdate = false;
  public boolean blnUseDefault = false;
  public String strNickName = "";
  public String strDanhHieu = "";
  public String strDebugInfo = "";
  public byte bytMoveType = 3;
  public byte bytType;
  public byte bytTileX;
  public byte bytTileY;
  public byte bytTileZ;
  public Hashtable hPackagePet = new Hashtable(2);
  public short shtJudgeX;
  public short shtJudgeY;
  public short shtImgWidth;
  public short shtImgHeight;
  public byte bytPortraitX;
  public byte bytPortraitY;
  public byte bytDirection;
  public byte bytTaskDirection;
  public byte bytTask;
  public byte bytTaskSyncAnimation;
  public byte bytState = 0;
  public byte bytStateLast;
  public byte bytAnimState;
  public boolean blnSetAnimStateLoop;
  public byte bytAnimStateLoop;
  public int bytAnimStateLoopOnPartId;
  public int bytAnimStateLoopOnSprId;
  public boolean blnTaskOK;
  protected byte bytFrame;
  public boolean blnSelectedRide = false;
  public boolean blnNeedConcealRidePet = false;
  protected boolean blnIsRealMove;
  public Vector vTask;
  public byte bytFrameIndex;
  public byte bytFrameMax;
  public byte bytSpeed;
  protected byte bytBlockPixel;
  public short bytNowSkill;
  public boolean blnNowSkillType;
  public Hashtable vecNextSkill = new Hashtable(1);
  public Hashtable htNextSkill = new Hashtable();
  public SkillObject curSkillObj;
  public byte bytDrawPortraitId;
  public short shtDrawNameX;
  public short shtDrawNameY;
  public byte bytRoleMoveFrame;
  public byte bytPicSize;
  public byte bytShadowPicSize;
  public boolean blnIsAttack;
  public boolean blnUseMp;
  public int[][] intsBuff;
  public String[][] strsBuff;
  public int[][] intsDeBuff;
  public String[][] strsDeBuff;
  public int intHP;
  public int intHPMax;
  public int intMP;
  public int intMPMax;
  public short shtLevel;
  public String spouse;
  public String strConsortia = "";
  public String societyName;
  public String MasterName;
  public String appreticeName;
  public byte bytIsMale;
  public byte bytCountry;
  public boolean blnCountry;
  public byte bytOccupation;
  public int[] intsDamageData;
  public byte[] intsDamageType;
  public int[] intsCureData;
  public int[] intsMpDate;
  public byte bytCureDataIndex = -1;
  public byte bytMpDataIndex = -1;
  public boolean blnIsDraw;
  public boolean blnIsUpdate;
  public byte[] bytSpecialtiesState;
  protected String strDrawName;

  public String getDrawName() {
    return this.strDrawName;
  }
  public byte bytDrawNameType = -1;
  public byte bytConceal;
  public int sprAnimation = -1;
  public int sprDeadAnimation = -1;
  public QSprite sprInstance;
  public QSprite sprDeadInstance;
  public QSprite shadeSprInstance = null;
  public int intShadeAnimation;
  public String[] strChat;
  public byte bytChatTime;
  public int intMTime;
  public QSprite sprLevelUp;
  public static byte bytLevelUpNum = 0;
  public QSprite sprEnterJump;
  public static byte bytEnterJumpNum = 0;
  public int fightValueOffsetX = 0;
  public int fightValueOffsetY = -40;
  public Vector fightValue;
  public Vector addValue;
  public Vector addValueMp;

  public void newPlayer(byte _TileX, byte _TileY) {
    this.bytTileX = _TileX;
    this.bytTileY = _TileY;
    this.shtJudgeX = this.getJudgeX();
    this.shtJudgeY = this.getJudgeY();
    this.blnIsDraw = true;
    this.fightValue = new Vector();
    this.addValue = new Vector();
    this.addValueMp = new Vector();
  }

  public void setRoleDraw(boolean draw) {
    this.blnIsDraw = draw;
  }

  public void setRoleUpdate(boolean update) {
    this.blnIsUpdate = update;
  }

  public boolean getRoleDraw() {
    return this.blnIsDraw;
  }

  public boolean getRoleUpdate() {
    return this.blnIsUpdate;
  }

  public boolean checkFrameDone() {
    return this.bytFrameIndex > this.bytFrameMax;
  }

  public void updateSkillFrame(SkillObject skillObj) {
    if (skillObj != null) {++skillObj.shtAnimationFrameIndex;
    }
  }

  public boolean setSkillFrame(SkillObject skillObj, int loop) {
    if (skillObj != null) {
      skillObj.shtAnimationFrameIndex = 0;
      skillObj.shtAnimationFrameMax = this.getSpriteFrameMax(this.getRoleSpriteEncode(skillObj.bytSkillPicId), loop);
    } else {
      DebugFrame.getInstance().logIn("Error! 要设置帧数的技能不存在！");
    }
    return false;
  }

  public boolean checkFrameDone(SkillObject skillObj) {
    if (skillObj != null) {
      if (skillObj.shtAnimationFrameMax == -1) {
        return false;
      }
      if (skillObj.shtAnimationFrameIndex >= skillObj.shtAnimationFrameMax) {
        return true;
      }
    }
    return false;
  }

  public void pushTask(byte _task, byte _direction) {
    this.pushTask(_task, _direction, (byte) 0, false);
  }

  public void pushTask(byte _task, byte _direction, byte forceSync) {
    this.pushTask(_task, _direction, forceSync, true);
  }

  public void pushTask(byte _task, byte _direction, byte forceSync, boolean enterCamera) {
    try {
      boolean isCanPushTask = true;
      if (this.bytState == -1) {
        isCanPushTask = false;
        if (enterCamera) {
          isCanPushTask = true;
        } else if (_task == 5 || _task == 7) {
          isCanPushTask = true;
        }
      }
      if (isCanPushTask) {
        this.vTask.addElement(new byte[] {
          _task,
          _direction,
          forceSync
        });

      }
    } catch(Exception ex) {
      ex.printStackTrace();
    }
  }

  public void delTask(byte _task) {
    synchronized(this.vTask) {
      if (!this.vTask.isEmpty()) {
        int _taskNum = 0;
        while (_taskNum < this.vTask.size()) {
          if (((byte[]) this.vTask.elementAt(_taskNum))[0] == _task) {
            this.vTask.removeElementAt(_taskNum);
          } else {++_taskNum;
          }
        }
      }
    }
  }

  public void pushTaskFirst(byte _task, byte _direction) {
    this.pushTaskFirst(_task, _direction, (byte) 0);
  }

  public void pushTaskFirst(byte _task, byte _direction, byte forceSync) {
    this.vTask.insertElementAt(new byte[] {
      _task,
      _direction,
      forceSync
    },
    0);
  }

  public boolean popTask() {
    this.bytTask = 0;
    this.bytTaskDirection = this.bytDirection;
    this.bytTaskSyncAnimation = 0;
    if (!this.vTask.isEmpty()) {
      this.blnTaskOK = false;
      byte[] _task = (byte[]) this.vTask.firstElement();
      this.bytTask = _task[0];
      this.bytTaskDirection = _task[1];
      this.bytTaskSyncAnimation = _task[2];
      this.vTask.removeElementAt(0);
      return true;
    } else {
      return false;
    }
  }

  public boolean checkTask(byte _task) {
    for (int i = 0; i < this.vTask.size(); ++i) {
      if (_task == ((byte[]) this.vTask.elementAt(i))[0]) {
        return true;
      }
    }
    return false;
  }

  public boolean checkSyncAnimation() {
    return this.bytTaskSyncAnimation == 1;
  }

  public void cleanTask() {
    try {
      if (!this.vTask.isEmpty()) {
        this.vTask.removeAllElements();
      }
    } catch(Exception ex) {
      System.out.print(ex.toString());
    }
  }

  protected void changeTile(int _x, int _y) {
    this.bytTileX = (byte)(this.bytTileX + _x);
    this.bytTileY = (byte)(this.bytTileY + _y);
  }

  public void checkAction(int _time) {
    this.roleTaskAction(_time);
    this.melogic(_time);
  }

  public void roleTaskAction(int _time) {
    if (this.blnTaskOK && this.popTask()) {
      switch (this.bytTask) {
      case - 1 : this.setNoneAction();
        break;
      case 0:
        this.setStand(this.bytTaskDirection);
        break;
      case 1:
        this.setMove(this.bytTaskDirection);
        break;
      case 2:
        this.setFight(this.bytTaskDirection);
        break;
      case 3:
        this.setCartoon(this.bytTaskDirection);
        break;
      case 4:
        this.setMagic(this.bytTaskDirection);
        break;
      case 5:
        DebugFrame.getInstance().logIn("Pop Task dead");
        this.setDead(this.bytTaskDirection);
        break;
      case 6:
        this.setPull(this.bytTaskDirection);
        break;
      case 7:
        this.setAdjust();
      }
      this.bytTaskSyncAnimation = 0;
    }
    switch (this.bytState) {
    case - 1 : this.doNoneAction();
      break;
    case 0:
      this.doStand();
      break;
    case 1:
      this.doMove();
      break;
    case 2:
      this.doFight();
      break;
    case 3:
      this.doCartoon();
      break;
    case 4:
      this.doMagic();
      break;
    case 5:
      this.doDead();
      break;
    case 6:
      this.doPull();
    }
    this.logic(_time);
  }

  private void logic(int _time) {
    int[] var10000;
    int _id;
    int _playerId;
    int i;
    if (this.intsBuff != null) {
      _id = -1;
      _playerId = -1;
      for (i = 0; i < this.intsBuff.length; ++i) {
        if (this.intsBuff[i][1] > 0) {
          var10000 = this.intsBuff[i];
          var10000[1] -= _time;
          if (this.intsBuff[i][1] == 0) {
            this.intsBuff[i][1] = -1;
          }
        } else if (this.intsBuff[i][1] < 0) {
          _id = this.intsBuff[i][0];
          _playerId = this.intsBuff[i][4];
          break;
        }
      }
      if (_id != -1) {
        this.delBuff(_id, _playerId);
      }
    }
    if (this.intsDeBuff != null) {
      _id = -1;
      _playerId = -1;
      for (i = 0; i < this.intsDeBuff.length; ++i) {
        if (this.intsDeBuff[i][1] > 0) {
          var10000 = this.intsDeBuff[i];
          var10000[1] -= _time;
          if (this.intsDeBuff[i][1] == 0) {
            this.intsDeBuff[i][1] = -1;
          }
        } else if (this.intsDeBuff[i][1] < 0) {
          _id = this.intsDeBuff[i][0];
          _playerId = this.intsDeBuff[i][4];
          break;
        }
      }
      if (_id != -1) {
        this.delDeBuff(_id, _playerId);
      }
    }
    this.withMeLogic(_time);
    String info;
    if (Macro.bytGameType == 1 && this.bytState == -1 && Map.getInstance().judgeRoleIsDraw(this)) {
      if (Macro.BLN_CAMERA_STRICT_RESOURCE_DEBUG_INFO) {
        info = "Enter Camera: id/name/nick/pic/anu" + this.intUserId + this.strDrawName + this.strNickName + this.shtPicId + "/" + this.shtAnuId;
        DebugFrame.getInstance().logIn(info);
      }
      if (this.bytState != 5) {
        this.pushTask((byte) 0, this.bytDirection, (byte) 1);
      }
    }
    if (Macro.bytGameType == 1 && this.bytState != -1 && !Map.getInstance().judgeRoleIsDraw(this)) {
      if (Macro.BLN_CAMERA_STRICT_RESOURCE_DEBUG_INFO) {
        info = "Leave Camera: id/name/nick/pic/anu" + this.intUserId + this.strDrawName + this.strNickName + this.shtPicId + "/" + this.shtAnuId;
        DebugFrame.getInstance().logIn(info);
      }
      this.cleanTask();
      this.pushTask((byte) - 1, this.bytDirection);
      if (this.bytState == 5) {
        this.pushTask((byte) 5, this.bytDirection);
      }
    }
  }

  public void draw(Graphics g) {
    int _drawx = this.shtJudgeX - Param.getInstance().CAMERAX;
    int _drawy = this.shtJudgeY - Param.getInstance().CAMERAY;
    this.draw(g, _drawx, _drawy);
  }

  public void draw(Graphics g, int _drawx, int _drawy) {
    if (this.bytState != -1 && this.blnIsDraw) {
      if (this.shadeSprInstance != null) {
        this.shadeSprInstance.drawAnimationFrame(g, this.intShadeAnimation, 0, _drawx, _drawy);
      }
      if (this.bytState == 5) {
        if (this.bytFrameIndex <= 5) {
          if (this.sprInstance != null && this.sprAnimation != -1) {
            this.sprInstance.drawAnimation(g, _drawx, _drawy);
          }
        } else if (this.sprDeadInstance != null && this.sprDeadAnimation != -1) {
          this.sprDeadInstance.drawAnimation(g, _drawx, _drawy);
        }
      } else if (this.sprInstance != null && this.sprAnimation != -1) {
        this.sprInstance.drawAnimation(g, _drawx, _drawy);
      }
      this.drawSkill(g, _drawx, _drawy);
    }
  }

  public void drawSkill(Graphics g, int xoff, int yoff) {
    if (this.vecNextSkill != null && !this.vecNextSkill.isEmpty()) {
      Enumeration enumSkill = this.vecNextSkill.elements();
      while (enumSkill.hasMoreElements()) {
        SkillObject skill = (SkillObject) enumSkill.nextElement();
        String encode = this.getRoleSpriteEncode(skill.bytSkillPicId);
        QSprite sprSkill = (QSprite) this.htNextSkill.get(encode);
        if (sprSkill != null) {
          drawFx(g, sprSkill, xoff, yoff);
        }
      }
    }
  }

  /** He so phong hieu ung ky nang (ban HD/dien thoai): quai to, hieu ung goc nho va nhanh nen kho thay. */
  public static double FX_SCALE = 2.0;
  /** Hieu ung ky nang chay cham FX_SLOW lan (2 = moi khung hinh giu 2 nhip) de nhin ro hon. 1 = toc do goc. */
  public static int FX_SLOW = 2;

  /** Ve sprite hieu ung ky nang phong FX_SCALE quanh diem neo (x, y). Ban J2ME (khong ho tro phong) ve nhu cu. */
  public static void drawFx(Graphics g, QSprite spr, int x, int y) {
    final int B = 640, LIFT = 36;   // phong quanh than (tren chan ~LIFT) de hieu ung khong bi day len khoi dau
    int cy = y - LIFT;
    if (FX_SCALE > 1.01 && base.HdWorld.boxBegin(g, x - B, cy - B, 2 * B, 2 * B, FX_SCALE)) {
      int c = (int) Math.round(B / FX_SCALE);
      try {
        spr.drawAnimation(g, c, c + LIFT);
      } finally {
        base.HdWorld.boxEnd(g);
      }
    } else {
      spr.drawAnimation(g, x, y);
    }
  }

  public String getRoleSpriteEncode(int sprId) {
    return this.getRoleSpriteEncode(String.valueOf(sprId));
  }

  public String getRoleSpriteEncode(String sprId) {
    return ImageManager.EncodespriteId(String.valueOf(this.intUserId), sprId);
  }

  public void updateRoleSkill() {
    if (this.vecNextSkill != null && !this.vecNextSkill.isEmpty()) {
      Enumeration enumSkill = this.vecNextSkill.elements();
      while (enumSkill.hasMoreElements()) {
        SkillObject skill = (SkillObject) enumSkill.nextElement();
        if (skill != null) {
          this.updateSkillFrame(skill);
          if (this.isAttackedSkill(skill) && this.bytType != 2) {
            String encode = this.getRoleSpriteEncode(skill.bytSkillPicId);
            skill.byteDelay -= DCanvas.getInstance().costTime;
            if (skill.byteDelay < 0L) {
              skill.byteDelay = 0L;
            }
            String encodeId = this.getRoleSpriteEncode(skill.bytSkillPicId);
            QSprite sprSkill = (QSprite) this.htNextSkill.get(encodeId);
            if (sprSkill != null) {
              if (++skill.fxSub >= FX_SLOW) {
                skill.fxSub = 0;
                sprSkill.update();
              }
              if (this.checkSpriteDone(encodeId)) {
                DebugFrame.getInstance().logIn("怪物被打技能完成:" + encode);
                this.setSpriteDone(encodeId);
                this.removeSkill(this.getRoleSpriteEncode(skill.bytSkillPicId));
              }
            }
          }
        }
      }
    }
  }

  public void cleanMagic() {
    this.removeSkillType((byte) 0);
  }

  public void cleanAllMagic() {
    this.removeSkillType((byte) 2);
  }

  public void removeSkillType(byte skillType) {
    if (this.vecNextSkill != null) {
      Enumeration enumSkill = this.vecNextSkill.elements();
      while (true) {
        SkillObject skill;
        String encode;
        do {
          if (!enumSkill.hasMoreElements()) {
            return;
          }
          skill = (SkillObject) enumSkill.nextElement();
          encode = this.getRoleSpriteEncode(skill.bytSkillPicId);
        } while ( skillType != 2 && skill . byteActive != skillType );
        this.removeSkill(encode);
      }
    }
  }

  public int getAttackedSkillAnimation() {
    return 0;
  }

  public void setSpriteDone(String encodeId) {
    QSprite Sprite = (QSprite) this.htNextSkill.get(encodeId);
    if (Sprite != null) {
      Sprite.notifyEndOfAnimation();
    }
  }

  public void removeSkill(String encodeId) {
    if (this.vecNextSkill != null && this.vecNextSkill.containsKey(encodeId)) {
      SkillObject skillobj = (SkillObject) this.vecNextSkill.get(encodeId);
      this.vecNextSkill.remove(encodeId);
      if (Macro.BLN_LEVEL_FUNCTION_SKILL) {
        ResPoolLevelFunction.getInstance().LevelFunction_pop((byte) 0, this, new short[] {
          skillobj.bytSkillPicId,
          skillobj.bytSkillAnuId
        });
      }
    }
    if (this.htNextSkill != null && this.htNextSkill.containsKey(encodeId)) {
      this.htNextSkill.remove(encodeId);
    }
  }

  public boolean isAttackedSkill(SkillObject skill) {
    return skill != null && skill.byteActive == 1;
  }

  public boolean isBuffSkill(SkillObject skill) {
    return skill != null && skill.byteSkillType == 1;
  }

  public void setBuffDone(int bufferId) {
    Enumeration enumSkill = this.vecNextSkill.elements();
    while (enumSkill.hasMoreElements()) {
      SkillObject skill = (SkillObject) enumSkill.nextElement();
      if (skill.intId == bufferId) {
        skill.byteLoop = 0;
      }
    }
  }

  public boolean isBuffDone(SkillObject skill) {
    return this.isBuffSkill(skill) && skill.byteLoop == 0;
  }

  protected void setNoneAction() {
    this.switchActionState((byte) - 1);
    this.blnTaskOK = true;
  }

  protected void doNoneAction() {}

  protected void setStand(byte _direction) {
    this.switchActionState((byte) 0);
    this.bytDirection = _direction;
    this.blnTaskOK = true;
    this.bytFrame = 0;
    this.blnIsRealMove = false;
    this.setRoleAnimation();
  }

  protected void doStand() {++this.bytFrame;
  }

  protected void setMove(byte _direction) {
    this.bytDirection = _direction;
    this.bytBlockPixel = 16;
    if (this.bytSpeed != 0) {
      this.bytRoleMoveFrame = this.bytSpeed;
      this.bytSpeed = 0;
    }
    this.blnIsRealMove = false;
    this.switchActionState((byte) 1);
    this.bytFrame = 0;
    if (this.bytDirection == 1) {
      if (Map.getInstance().checkIsPass(this.bytTileX, this.bytTileY - 1)) {
        this.changeTile(0, -1);
        this.blnIsRealMove = true;
      }
    } else if (this.bytDirection == 2) {
      if (Map.getInstance().checkIsPass(this.bytTileX, this.bytTileY + 1)) {
        this.changeTile(0, 1);
        this.blnIsRealMove = true;
      }
    } else if (this.bytDirection == 3) {
      if (Map.getInstance().checkIsPass(this.bytTileX - 1, this.bytTileY)) {
        this.changeTile( - 1, 0);
        this.blnIsRealMove = true;
      }
    } else if (this.bytDirection == 4 && Map.getInstance().checkIsPass(this.bytTileX + 1, this.bytTileY)) {
      this.changeTile(1, 0);
      this.blnIsRealMove = true;
    }
    if (!Map.getInstance().judgeIsDraw(this.shtJudgeX, this.shtImgWidth, this.shtJudgeY, this.shtImgHeight)) {
      this.blnTaskOK = true;
      if (this.bytDirection == 1) {
        this.shtJudgeY = (short)(this.shtJudgeY - this.bytBlockPixel);
      } else if (this.bytDirection == 2) {
        this.shtJudgeY = (short)(this.shtJudgeY + this.bytBlockPixel);
      } else if (this.bytDirection == 4) {
        this.shtJudgeX = (short)(this.shtJudgeX + this.bytBlockPixel);
      } else if (this.bytDirection == 3) {
        this.shtJudgeX = (short)(this.shtJudgeX - this.bytBlockPixel);
      }
      this.checkEvent();
      this.endMove();
      this.blnIsRealMove = false;
      this.setStand(this.bytDirection);
    }
    this.setRoleAnimation();
  }

  protected void endMove() {
    this.setStand(this.bytDirection);
  }

  protected void doMove() {++this.bytFrame;
    if (this.bytFrame == this.bytRoleMoveFrame) {
      this.blnTaskOK = true;
      this.checkEvent();
    } else if (this.bytFrame > this.bytRoleMoveFrame) {
      this.endMove();
      return;
    }
    this.setMoveFrame();
    if (this.blnIsRealMove) {
      byte _speed = (byte)(this.bytBlockPixel / (this.bytRoleMoveFrame - this.bytFrame + 1));
      this.bytBlockPixel -= _speed;
      if (this.bytDirection == 1) {
        this.shtJudgeY = (short)(this.shtJudgeY - _speed);
      } else if (this.bytDirection == 2) {
        this.shtJudgeY = (short)(this.shtJudgeY + _speed);
      } else if (this.bytDirection == 4) {
        this.shtJudgeX = (short)(this.shtJudgeX + _speed);
      } else if (this.bytDirection == 3) {
        this.shtJudgeX = (short)(this.shtJudgeX - _speed);
      }
    }
  }

  protected void setAdjust() {
    byte saveXTile = this.bytTaskDirection;
    byte saveYTile = this.bytTaskSyncAnimation;
    if (this.shtJudgeX / 16 != saveXTile || this.shtJudgeY / 16 != saveYTile) {
      DebugFrame.getInstance().logIn("Warning!! 位置矫正 ！");
      this.setTileXY(saveXTile, saveYTile);
    }
    this.blnTaskOK = true;
  }

  public void setTileXY(byte _x, byte _y) {
    int var10000 = _y - this.bytTileY;
    this.bytTileX = _x;
    this.bytTileY = _y;
    this.shtJudgeX = this.getJudgeX();
    this.shtJudgeY = this.getJudgeY();
  }

  public QSprite setSkill(SkillObject skillobj) {
    if (skillobj.bytSkillPicId != -1 && skillobj.bytSkillPicId != 0 && skillobj.bytSkillAnuId != -1 && skillobj.bytSkillAnuId != 0) {
      if (skillobj.byteLoop != 0 && skillobj.byteDelay >= -1L) {
        String encode = this.getRoleSpriteEncode(skillobj.bytSkillPicId);
        int skillType = skillobj.byteSkillType;
        if (!this.vecNextSkill.containsKey(encode)) {
          QSprite createdSkillSpriteRes;
          byte xoff;
          int yoff;
          if (this.bytType == 2) {
            createdSkillSpriteRes = ((ORPlayer) this).addRoleRes(this.transLayer(skillobj.byteLayer), skillobj.bytSkillPicId, skillobj.bytSkillAnuId);
            if (createdSkillSpriteRes != null) {
              xoff = 0;
              yoff = this.getSkillYOffByType(skillobj.bytDisplayPosYOffType);
              createdSkillSpriteRes.setSpriteOff(xoff, yoff);
              DebugFrame.getInstance().logIn("技能Y偏移" + yoff);
              this.vecNextSkill.put(encode, skillobj);
              ((ORPlayer) this).setRoleAnimation(true);
              return createdSkillSpriteRes;
            }
            DebugFrame.getInstance().logIn("Warning!! 未找到技能资源 role id/png/anu" + this.intUserId + "/" + skillobj.bytSkillPicId + "/" + skillobj.bytSkillAnuId);
          } else {
            createdSkillSpriteRes = ImageManager.loadSpriteById(7, encode, String.valueOf(skillobj.bytSkillAnuId), String.valueOf(skillobj.bytSkillPicId), "skill");
            if (createdSkillSpriteRes != null) {
              xoff = 0;
              yoff = this.getSkillYOffByType(skillobj.bytDisplayPosYOffType);
              createdSkillSpriteRes.setSpriteOff(xoff, yoff);
              DebugFrame.getInstance().logIn("技能Y偏移" + yoff);
              createdSkillSpriteRes.setLoopOffset(1);
              createdSkillSpriteRes.setAnimation(this.getAttackedSkillAnimation());
              this.vecNextSkill.put(encode, skillobj);
              this.htNextSkill.put(encode, createdSkillSpriteRes);
              return createdSkillSpriteRes;
            }
            DebugFrame.getInstance().logIn("Warning!! 未找到技能资源 role id/png/anu" + this.intUserId + "/" + skillobj.bytSkillPicId + "/" + skillobj.bytSkillAnuId);
          }
        } else {
          DebugFrame.getInstance().logIn("Tip!! 该角色技能队列中已存在该技能RoleId:" + this.intUserId + "技能ID" + skillobj.bytSkillPicId);
        }
        return null;
      } else {
        DebugFrame.getInstance().logIn("Warning!! 技能设置无效 _skillId = " + skillobj.bytSkillPicId + " loop = " + skillobj.byteLoop + "delay = " + skillobj.byteDelay);
        return null;
      }
    } else {
      DebugFrame.getInstance().logIn("Tip!! 忽略该技能，服务器下发的技能id为-1或0");
      return null;
    }
  }

  public void removeSkill(SkillObject skillobj) {
    if (skillobj.bytSkillPicId != -1 && skillobj.byteLoop != 0 && skillobj.byteDelay >= -1L) {
      String encode = this.getRoleSpriteEncode(skillobj.bytSkillPicId);
      if (this.vecNextSkill.containsKey(encode)) {
        this.vecNextSkill.remove(encode);
      }
    } else {
      DebugFrame.getInstance().logIn("Warning!! 技能设置无效 _skillId = " + skillobj.bytSkillPicId + " loop = " + skillobj.byteLoop + "delay = " + skillobj.byteDelay);
    }
  }

  public int getLayerSkillCount(int layer) {
    Enumeration enumSkill = this.vecNextSkill.elements();
    int layerCount = 0;
    while (enumSkill.hasMoreElements()) {
      SkillObject skillobj = (SkillObject) enumSkill.nextElement();
      if (skillobj.byteLayer == layer) {++layerCount;
      }
    }
    return layerCount;
  }

  protected byte getSpriteFrameMax(String encodeId, int loop) {
    QSprite sprSkill = (QSprite) this.htNextSkill.get(encodeId);
    return this.getSpriteFrameMax(sprSkill, loop);
  }

  protected byte getSpriteFrameMax(QSprite sprSkill, int loop) {
    byte frameMax = 0;
    if (sprSkill != null) {
      if (sprSkill.getAnimation() != -1) {
        if (loop == -1) {
          frameMax = -1;
        } else {
          frameMax = (byte)(sprSkill.getFrameCount() * loop);
        }
      } else {
        frameMax = 0;
      }
    } else {
      DebugFrame.getInstance().logIn("Error! 要获取帧数的技能不存在于Role技能哈希表中!");
    }
    return frameMax;
  }

  public void delRole() {
    this.vecNextSkill.clear();
    this.htNextSkill.clear();
    this.bytNowSkill = 0;
    this.sprInstance = null;
    this.sprDeadInstance = null;
    this.shadeSprInstance = null;
    this.cleanMagic();
  }

  public void update() {
    if (this.bytState != -1) {
      if (this.bytState == 5) {
        if (this.bytFrameIndex <= 5) {
          if (this.sprInstance != null && this.sprAnimation != -1) {
            this.sprInstance.update();
          }
        } else if (this.sprDeadInstance != null && this.sprDeadAnimation != -1) {
          this.sprDeadInstance.update();
        }
      } else if (this.sprInstance != null && this.sprAnimation != -1) {
        this.sprInstance.update();
      }
      this.intShadeAnimation = (byte) this.getShadeType(this.bytShadowPicSize);
      this.updateRoleSkill();
      int k;
      if (this.fightValue != null) {
        k = 0;
        while (k < this.fightValue.size()) {
          if (((FightValue) this.fightValue.elementAt(k)).update()) {++k;
          } else {
            this.fightValue.removeElementAt(k);
            this.intsDamageData = null;
            this.intsDamageType = null;
          }
        }
      }
      if (this.addValue != null) {
        k = 0;
        while (k < this.addValue.size()) {
          if (((FightValue) this.addValue.elementAt(k)).update()) {++k;
          } else {
            this.addValue.removeElementAt(k);
            this.intsCureData = null;
          }
        }
      }
      if (this.addValueMp != null) {
        k = 0;
        while (k < this.addValueMp.size()) {
          if (((FightValue) this.addValueMp.elementAt(k)).update()) {++k;
          } else {
            this.addValueMp.removeElementAt(k);
            this.intsMpDate = null;
          }
        }
      }
    }
  }

  public void setRoleAnimation() {
    this.setRoleAnimation(this.checkSyncAnimation());
  }

  public void setRoleAnimation(boolean forSet) {
    this.sprAnimation = this.getRoleAnimation(this.bytState, transDirection(this.bytDirection));
    this.sprDeadAnimation = this.getRoleDeadAnimation(this.bytState, transDirection(this.bytDirection));
    if (this.bytState != -1) {
      if (this.bytState == 5) {
        if (this.sprDeadInstance != null && this.sprDeadAnimation != -1) {
          this.sprDeadInstance.setLoopOffset(1);
          this.sprDeadInstance.setAnimation(this.sprAnimation);
        }
      } else if (this.sprInstance != null && this.sprAnimation != -1) {
        if (this.bytState != 2 && this.bytState != 4) {
          this.sprInstance.setLoopOffset( - 1);
        } else {
          this.sprInstance.setLoopOffset(1);
        }
        if (this.sprAnimation != this.sprInstance.getAnimation() || forSet) {
          this.sprInstance.setAnimation(this.sprAnimation);
        }
      }
    }
    this.intShadeAnimation = (byte) this.getShadeType(this.bytShadowPicSize);
  }

  public int getRoleAnimation(int action, int direction) {
    return 0;
  }

  public int getRoleDeadAnimation(int action, int direction) {
    return 0;
  }

  public void drawName(Graphics g, byte _type) {}

  protected void doCartoon() {}

  protected void melogic(int _time) {}

  protected void setCartoon(byte _type) {}

  protected void setFight(byte _direction) {
    if (!Map.getInstance().judgeIsDraw(this.shtJudgeX, this.shtImgWidth, this.shtJudgeY, this.shtImgHeight)) {
      this.setStand(this.bytDirection);
    } else {
      this.switchActionState((byte) 2);
      this.bytDirection = _direction;
      this.setRoleAnimation();
    }
  }

  protected void setMagic(byte _direction) {
    if (!Map.getInstance().judgeIsDraw(this.shtJudgeX, this.shtImgWidth, this.shtJudgeY, this.shtImgHeight)) {
      this.setStand(this.bytDirection);
    } else {
      this.switchActionState((byte) 4);
      this.bytDirection = _direction;
      this.bytFrameIndex = 0;
      this.setRoleAnimation();
      this.setSkillFrame(this.curSkillObj, 1);
    }
  }

  protected void setPull(byte _direction) {}

  protected void setDead(byte _direction) {}

  protected void doFight() {
    if (this.sprInstance != null && this.sprInstance.isPlayDone()) {
      this.blnTaskOK = true;
      this.setStand(this.bytDirection);
    }
  }

  protected void doMagic() {
    int _time = (int) System.currentTimeMillis(); ++this.bytFrameIndex;
    boolean allSkillDone = true;
    Enumeration enumSkill = this.vecNextSkill.elements();
    while (enumSkill.hasMoreElements()) {
      SkillObject skill = (SkillObject) enumSkill.nextElement();
      this.getRoleSpriteEncode(skill.bytSkillPicId);
      if (skill.byteActive == 0) {
        if (skill.shtUseTime > 0) {
          if (skill.shtMagicTime > 0) {
            skill.shtMagicTime = (short)(skill.shtMagicTime - (_time - this.intMTime));
            allSkillDone = false;
          } else {
            this.removeSkill(this.getRoleSpriteEncode(skill.bytSkillPicId));
            this.cleanMagic();
            this.blnTaskOK = true;
            this.pushTask((byte) 0, this.bytDirection);
          }
        } else if (this.checkFrameDone(skill)) {
          this.removeSkill(this.getRoleSpriteEncode(skill.bytSkillPicId));
          this.cleanMagic();
          this.blnTaskOK = true;
          this.pushTask((byte) 0, this.bytDirection);
        }
      }
    }
    this.intMTime = _time;
  }

  protected void doPull() {}

  protected void doDead() {}

  protected void setMoveFrame() {}

  protected void addTempTask() {}

  protected void checkEvent() {}

  protected void delSkillEndRole(boolean _type) {}

  protected void withMeLogic(int _time) {}

  public void setSpeed(byte _speedType) {}

  public void switchActionState(byte action) {
    this.bytStateLast = this.bytState;
    this.bytState = action;
    if (this.bytType == 2 && this.bytStateLast == 4 && this.bytState != 4) {
      if (this.curSkillObj != null) {
        this.removeSkill(this.getRoleSpriteEncode(this.curSkillObj.bytSkillPicId));
      }
      this.cleanMagic();
    }
    if (this.bytState != -1) {
      if (ORPMe.ME != null && this.intUserId == ORPMe.ME.intUserId && this.bytState != 1) {
        ORPMe.ME.blnKeepDirMove = false;
        ORPMe.ME.intKeepMoveKeyCode = -1;
        Macro.blnDistanceFar = false;
        Macro.blnDistanceFarAStar = false;
        ORPMe.ME.bytSelectPos = null;
      }
      if (this.bytType == 2 && ((ORPlayer) this).checkIsRidePet() && (this.bytState == 2 || this.bytState == 4 || this.bytState == 5)) {
        this.blnNeedConcealRidePet = true;
        this.blnSelectedRide = false;
        if (this.intUserId == ORPMe.ME.intUserId) {
          NetSend.getInstance().sendPetHandle((byte) 3, 0);
        }
      } else {
        this.blnNeedConcealRidePet = false;
      }
    }
  }

  public byte chatLogic() {++this.bytChatTime;
    if (this.bytChatTime > 50) {
      this.bytChatTime = 0;
    }
    return this.bytChatTime;
  }

  public void addBuff(int _id, int _CD, short _icon, String _name, String _info, int _playerid, int _num) {
    if (this.intsBuff == null) {
      this.intsBuff = new int[1][6];
      this.strsBuff = new String[1][2];
    } else {
      for (int i = 0; i < this.intsBuff.length; ++i) {
        if (this.intsBuff[i][0] == _id && this.intsBuff[i][4] == _playerid) {
          this.intsBuff[i][1] = _CD;
          this.intsBuff[i][2] = _icon;
          this.intsBuff[i][3] = _CD == 0 ? 1 : _CD;
          this.strsBuff[i][0] = _name;
          this.strsBuff[i][1] = _info;
          GameUI.getInstance().addStateIcon(_icon);
          return;
        }
      }
      if (this.intsBuff.length >= 8) {
        return;
      }
      int[][] _tempIntsBuff = this.intsBuff;
      String[][] _temStrsBuff = this.strsBuff;
      this.intsBuff = new int[_tempIntsBuff.length + 1][6];
      this.strsBuff = new String[_temStrsBuff.length + 1][2];
      System.arraycopy(_tempIntsBuff, 0, this.intsBuff, 0, _tempIntsBuff.length);
      System.arraycopy(_temStrsBuff, 0, this.strsBuff, 0, _temStrsBuff.length);
    }
    this.intsBuff[this.intsBuff.length - 1][0] = _id;
    this.intsBuff[this.intsBuff.length - 1][1] = _CD;
    this.intsBuff[this.intsBuff.length - 1][2] = _icon;
    this.intsBuff[this.intsBuff.length - 1][3] = _CD == 0 ? 1 : _CD;
    this.intsBuff[this.intsBuff.length - 1][4] = _playerid;
    this.intsBuff[this.intsBuff.length - 1][5] = _num;
    this.strsBuff[this.strsBuff.length - 1][0] = _name;
    this.strsBuff[this.strsBuff.length - 1][1] = _info;
    GameUI.getInstance().addStateIcon(_icon);
  }

  public void updateBuff(int _buffid, int _oldplayerId, int _newplayerId, int _cdtime, int _num, short _icon, String _name) {
    if (this.intsBuff != null) {
      for (int i = 0; i < this.intsBuff.length; ++i) {
        if (this.intsBuff[i][0] == _buffid && this.intsBuff[i][4] == _oldplayerId) {
          this.intsBuff[i][1] = _cdtime;
          this.intsBuff[i][3] = _cdtime == 0 ? 1 : _cdtime;
          this.intsBuff[i][4] = _newplayerId;
          this.intsBuff[i][5] = _num;
          return;
        }
      }
    }
    if (Param.getInstance().intsBuffColor == null) {
      Param.getInstance().intsBuffColor = DrawBase.getRGB(8, 8, -1721473948);
    }
    this.addBuff(_buffid, _cdtime, _icon, _name, _name, _newplayerId, _num);
  }

  public void delBuff(int _id, int _playerid) {
    if (this.intsBuff != null) {
      int i = -1;
      for (int l = 0; l < this.intsBuff.length; ++l) {
        if (this.intsBuff[l][0] == _id && this.intsBuff[l][4] == _playerid) {
          i = l;
          break;
        }
      }
      if (i != -1) {
        if (DialogUI.getInstance() != null) {
          DialogUI.getInstance().checkDialogBuffInfo(this.intUserId, this.strsBuff[i][0], i);
        }
        if (this.intsBuff.length == 1) {
          this.intsBuff = null;
          this.strsBuff = null;
        } else {
          short _icon = (short) this.intsBuff[i][2];
          int[][] _tempIntsBuff = this.intsBuff;
          String[][] _temStrsBuff = this.strsBuff;
          this.intsBuff = new int[_tempIntsBuff.length - 1][5];
          this.strsBuff = new String[_temStrsBuff.length - 1][2];
          if (i != 0) {
            System.arraycopy(_tempIntsBuff, 0, this.intsBuff, 0, i);
            System.arraycopy(_temStrsBuff, 0, this.strsBuff, 0, i);
          }
          if (i != _tempIntsBuff.length - 1) {
            System.arraycopy(_tempIntsBuff, i + 1, this.intsBuff, i, _tempIntsBuff.length - i - 1);
            System.arraycopy(_temStrsBuff, i + 1, this.strsBuff, i, _temStrsBuff.length - i - 1);
          }
        }
      }
    }
  }

  public void addDeBuff(int _id, int _CD, short _icon, String _name, String _info, int _playerid, int _num) {
    if (this.intsDeBuff == null) {
      this.intsDeBuff = new int[1][6];
      this.strsDeBuff = new String[1][2];
    } else {
      for (int i = 0; i < this.intsDeBuff.length; ++i) {
        if (this.intsDeBuff[i][0] == _id && this.intsDeBuff[i][4] == _playerid) {
          this.intsDeBuff[i][1] = _CD;
          this.intsDeBuff[i][2] = _icon;
          this.intsDeBuff[i][3] = _CD == 0 ? 1 : _CD;
          this.strsDeBuff[i][0] = _name;
          this.strsDeBuff[i][1] = _info;
          GameUI.getInstance().addStateIcon(_icon);
          return;
        }
      }
      if (this.intsDeBuff.length >= 8) {
        return;
      }
      int[][] _tempIntsBuff = this.intsDeBuff;
      String[][] _temStrsBuff = this.strsDeBuff;
      this.intsDeBuff = new int[_tempIntsBuff.length + 1][6];
      this.strsDeBuff = new String[_temStrsBuff.length + 1][2];
      System.arraycopy(_tempIntsBuff, 0, this.intsDeBuff, 0, _tempIntsBuff.length);
      System.arraycopy(_temStrsBuff, 0, this.strsDeBuff, 0, _temStrsBuff.length);
    }
    this.intsDeBuff[this.intsDeBuff.length - 1][0] = _id;
    this.intsDeBuff[this.intsDeBuff.length - 1][1] = _CD;
    this.intsDeBuff[this.intsDeBuff.length - 1][2] = _icon;
    this.intsDeBuff[this.intsDeBuff.length - 1][3] = _CD == 0 ? 1 : _CD;
    this.intsDeBuff[this.intsDeBuff.length - 1][4] = _playerid;
    this.intsDeBuff[this.intsDeBuff.length - 1][5] = _num;
    this.strsDeBuff[this.strsDeBuff.length - 1][0] = _name;
    this.strsDeBuff[this.strsDeBuff.length - 1][1] = _info;
    GameUI.getInstance().addStateIcon(_icon);
  }

  public void updateDebuff(int _buffid, int _oldplayerId, int _newplayerId, int _cdtime, int _num, short _icon, String _name) {
    if (this.intsDeBuff != null) {
      for (int i = 0; i < this.intsDeBuff.length; ++i) {
        if (this.intsDeBuff[i][0] == _buffid && this.intsDeBuff[i][4] == _oldplayerId) {
          this.intsDeBuff[i][1] = _cdtime;
          this.intsDeBuff[i][3] = _cdtime == 0 ? 1 : _cdtime;
          this.intsDeBuff[i][4] = _newplayerId;
          this.intsDeBuff[i][5] = _num;
          return;
        }
      }
    }
    if (Param.getInstance().intsBuffColor == null) {
      Param.getInstance().intsBuffColor = DrawBase.getRGB(8, 8, -1721473948);
    }
    this.addDeBuff(_buffid, _cdtime, _icon, _name, _name, _newplayerId, _num);
  }

  public void delDeBuff(int _id, int _playerid) {
    if (this.intsDeBuff != null) {
      int i = -1;
      for (int l = 0; l < this.intsDeBuff.length; ++l) {
        if (this.intsDeBuff[l][0] == _id && this.intsDeBuff[l][4] == _playerid) {
          i = l;
          break;
        }
      }
      if (i != -1) {
        if (DialogUI.getInstance() != null) {
          DialogUI.getInstance().checkDialogBuffInfo(this.intUserId, this.strsDeBuff[i][0], i + 10);
        }
        if (this.intsDeBuff.length == 1) {
          this.intsDeBuff = null;
          this.strsDeBuff = null;
        } else {
          int[][] _tempIntsBuff = this.intsDeBuff;
          String[][] _temStrsBuff = this.strsDeBuff;
          this.intsDeBuff = new int[_tempIntsBuff.length - 1][5];
          this.strsDeBuff = new String[_temStrsBuff.length - 1][2];
          if (i != 0) {
            System.arraycopy(_tempIntsBuff, 0, this.intsDeBuff, 0, i);
            System.arraycopy(_temStrsBuff, 0, this.strsDeBuff, 0, i);
          }
          if (i != _tempIntsBuff.length - 1) {
            System.arraycopy(_tempIntsBuff, i + 1, this.intsDeBuff, i, _tempIntsBuff.length - i - 1);
            System.arraycopy(_temStrsBuff, i + 1, this.strsDeBuff, i, _temStrsBuff.length - i - 1);
          }
        }
      }
    }
  }

  public void drawEffect(Graphics g, short _tx, short _ty) {
    int _x;
    int i;
    short _icon;
    Image iconImage;
    if (this.intsBuff != null && this.intsBuff.length > 0 && this.strsBuff != null && this.strsBuff.length > 0) {
      _x = _tx;
      g.setColor(10309913);
      for (i = 0; i < this.strsBuff.length; ++i) {
        if ((this.intsBuff[i][1] > 5000 || this.intsBuff[i][1] / 300 % 3 < 2) && this.intsBuff[i][3] != 0) {
          _icon = (short) this.intsBuff[i][2];
          iconImage = GameUI.getInstance().getStateIcon(_icon);
          if (iconImage != null) {
            DrawBase.drawImage(iconImage, _x, _ty, 24);
          }
          g.drawRect(_x - 1 - 9, _ty - 1, 9, 9);
        }
        _x -= 9;
      }
    }
    if (this.intsDeBuff != null && this.intsDeBuff.length > 0 && this.strsDeBuff != null && this.strsDeBuff.length > 0) {
      _ty = (short)(_ty + 9);
      _x = _tx;
      g.setColor(10309913);
      for (i = 0; i < this.strsDeBuff.length; ++i) {
        if ((this.intsDeBuff[i][1] > 5000 || this.intsDeBuff[i][1] / 300 % 3 < 2) && this.intsDeBuff[i][3] != 0) {
          _icon = (short) this.intsDeBuff[i][2];
          iconImage = GameUI.getInstance().getStateIcon(_icon);
          if (iconImage != null) {
            DrawBase.drawImage(iconImage, _x, _ty, 24);
          }
          g.drawRect(_x - 1 - 9, _ty - 1, 9, 9);
        }
        _x -= 9;
      }
    }
  }

  public void addDamageData(int _data, byte _type) {
    if (this.intsDamageData == null) {
      this.intsDamageData = new int[5];
      this.intsDamageType = new byte[5];
    }
    try {
      for (int i = 0; i < this.intsDamageData.length; ++i) {
        if (this.intsDamageType[i] == 0) {
          this.intsDamageData[i] = _data;
          this.intsDamageType[i] = _type;
          this.fightValue.addElement(new FightValue(this.bytType, this.bytDirection, _type, _data, this.fightValueOffsetX, this.fightValueOffsetY));
          break;
        }
      }
      boolean var5 = false;
    } catch(Exception var4) {
      var4.printStackTrace();
    }
  }

  public void drawDamageData(Graphics g) {
    try {
      int _drawx = this.shtJudgeX + this.shtDrawNameX - Param.getInstance().CAMERAX;
      int _drawy = this.shtJudgeY + this.shtDrawNameY - Param.getInstance().CAMERAY;
      this.drawFightValue(g, _drawx, _drawy);
    } catch(Exception var4) {
      var4.printStackTrace();
    }
  }

  public void drawFightValue(Graphics g, int x, int y) {
    for (int k = 0; k < this.fightValue.size(); ++k) {
      FightValue value = (FightValue) this.fightValue.elementAt(k);
      value.paint(g, x - value.startX, y, 0);
    }
  }

  public void drawAddValue(Graphics g, int x, int y) {
    for (int k = 0; k < this.addValue.size(); ++k) {
      FightValue value = (FightValue) this.addValue.elementAt(k);
      value.paint(g, x - value.startX, y, 0);
    }
  }

  public void drawAddValueMp(Graphics g, int x, int y) {
    for (int k = 0; k < this.addValueMp.size(); ++k) {
      FightValue value = (FightValue) this.addValueMp.elementAt(k);
      value.paint(g, x - value.startX, y, 0);
    }
  }

  public void addCureData(int _data) {
    if (this.intsCureData == null) {
      this.intsCureData = new int[5];
    }
    int i = 0;
    if (i < this.intsCureData.length) {
      this.intsCureData[i] = _data;
      this.addValue.addElement(new FightValue((byte) 11, (byte) 13, (byte) 0, _data, this.fightValueOffsetX, this.fightValueOffsetY));
    }
  }

  public void addMpData(int _data) {
    if (this.intsMpDate == null) {
      this.intsMpDate = new int[5];
    }
    int i = 0;
    if (i < this.intsMpDate.length) {
      this.intsMpDate[i] = _data;
      this.addValueMp.addElement(new FightValue((byte) 21, (byte) 13, (byte) 0, _data, this.fightValueOffsetX, this.fightValueOffsetY));
    }
  }

  public void drawCureData(Graphics g) {
    int _drawx = this.shtJudgeX + this.shtDrawNameX - Param.getInstance().CAMERAX + 10;
    int _drawy = this.shtJudgeY + this.shtDrawNameY - Param.getInstance().CAMERAY - 10;
    this.drawFightValue(g, _drawx, _drawy);
  }

  public void drawaddValue(Graphics g) {
    int _drawx = this.shtJudgeX + this.shtDrawNameX - Param.getInstance().CAMERAX + 14;
    int _drawy = this.shtJudgeY + this.shtDrawNameY - Param.getInstance().CAMERAY - 10;
    this.drawAddValueMp(g, _drawx, _drawy);
  }

  public void addSpecialtiesState(byte _type) {
    if (this.bytSpecialtiesState == null) {
      this.bytSpecialtiesState = new byte[] {
        _type
      };
    } else {
      for (int i = 0; i < this.bytSpecialtiesState.length; ++i) {
        if (_type == this.bytSpecialtiesState[i]) {
          return;
        }
      }
      byte[] tempSpecialtiesState = this.bytSpecialtiesState;
      this.bytSpecialtiesState = new byte[tempSpecialtiesState.length + 1];
      System.arraycopy(tempSpecialtiesState, 0, this.bytSpecialtiesState, 0, tempSpecialtiesState.length);
      this.bytSpecialtiesState[this.bytSpecialtiesState.length - 1] = _type;
    }
  }

  public void delSpecialtiesState(byte _type) {
    if (this.bytSpecialtiesState != null) {
      int i = -1;
      for (int l = 0; l < this.bytSpecialtiesState.length; ++l) {
        if (this.bytSpecialtiesState[l] == _type) {
          i = l;
          break;
        }
      }
      if (i != -1) {
        if (this.bytSpecialtiesState.length == 1) {
          this.bytSpecialtiesState = null;
        } else {
          byte[] tempSpecialtiesState = this.bytSpecialtiesState;
          this.bytSpecialtiesState = new byte[tempSpecialtiesState.length - 1];
          if (i != 0) {
            System.arraycopy(tempSpecialtiesState, 0, this.bytSpecialtiesState, 0, i);
          }
          if (i != tempSpecialtiesState.length - 1) {
            System.arraycopy(tempSpecialtiesState, i + 1, this.bytSpecialtiesState, i, tempSpecialtiesState.length - i - 1);
          }
        }
      }
    }
  }

  public int getShadeType(int _num) {
    byte type;
    if (_num <= 0) {
      type = -1;
    } else if (_num <= 2) {
      type = 0;
    } else if (_num <= 4) {
      type = 1;
    } else if (_num <= 6) {
      type = 2;
    } else {
      type = 3;
    }
    return type;
  }

  protected boolean checkSpriteDone(String encodeId) {
    QSprite sprSkill = (QSprite) this.htNextSkill.get(encodeId);
    return sprSkill != null && sprSkill.isPlayDone();
  }

  protected boolean checkRoleActionSpriteDone() {
    return this.sprInstance != null && this.sprInstance.isPlayDone();
  }

  public static int transDirection(int serverDirection) {
    return serverDirection - 1;
  }

  public static short transWeaponType(short servertype) {
    return servertype;
  }

  public static byte transDirectionClientToServer(int clientDirection) {
    return (byte)(clientDirection + 1);
  }

  public static int transGender(int serverGender) {
    return serverGender;
  }

  public int transLayer(int layer) {
    if (layer == 1) {
      return 10;
    } else {
      return layer == 2 ? 11 : -1;
    }
  }

  /**
   * Ten phai theo ma phai server (EVocation): 1-4 phai goc, 5-20 phai chuyen chuc (Luc Si Kim Cang = 5 ...).
   * Bang ROLE_OCCU_NAME co them "Hien Gia" o vi tri 5 (chi dung o man tao nhan vat) nen phai chuyen chuc lech 1.
   */
  public static String getVocName(int voc) {
    if (voc >= 5 && voc < IRoleDefine.ROLE_OCCU_NAME.length) return IRoleDefine.ROLE_OCCU_NAME[voc];
    return getOccName((byte) voc);
  }

  public static String getOccName(byte _occIndex) {
    if (_occIndex >= 0 && _occIndex <= IRoleDefine.ROLE_OCCU_NAME.length) {
      return IRoleDefine.ROLE_OCCU_NAME[_occIndex - 1];
    } else {
      DebugFrame.getInstance().logIn("Error! 获得职业名称错误!!");
      return "";
    }
  }

  public static byte getOccEquipBase(byte _occIndex) {
    switch (_occIndex) {
    case 1:
      return 3;
    case 2:
    default:
      DebugFrame.getInstance().logIn("Error!! 职业编号[" + _occIndex + "]错误");
      return 0;
    case 3:
    case 4:
      return 2;
    case 5:
    case 6:
    case 7:
    case 8:
      return 1;
    }
  }

  public static byte getOccEquipExtend(byte _occIndex) {
    switch (_occIndex - 1) {
    case 0:
    case 3:
    case 9:
    case 11:
    case 17:
      return 2;
    case 1:
    case 6:
    case 7:
    case 8:
    case 14:
    case 15:
    case 16:
      return 1;
    case 2:
    case 4:
    case 5:
    case 10:
    case 12:
    case 13:
      return 3;
    default:
      DebugFrame.getInstance().logIn("Error!! 职业编号[" + _occIndex + "]错误");
      return 0;
    }
  }

  /**
   * May chu gui ma phai EVocation (1-4 phai goc, 5-20 phai chuyen chuc); bang kiem tra trang bi ben duoi
   * dung danh so cu (5 = Hien Gia, chuyen chuc tu 6) nen ma 5..20 phai +1, khong thi do phai goc bao do.
   */
  public static byte equipCareer(byte career) {
    return career >= 5 && career <= 20 ? (byte) (career + 1) : career;
  }

  public static boolean canEquipEquipment(byte career, byte equipment) {
    career = equipCareer(career);
    boolean can = false;
    int canEquipmentType = 0;
    if (equipment == 1) {
      return true;
    } else {
      if (equipment > 3) {
        can = true;
      } else {
        switch (career) {
        case 1:
        case 6:
        case 7:
        case 8:
        case 9:
          canEquipmentType = 3;
          break;
        case 2:
        case 10:
        case 11:
        case 12:
        case 13:
          canEquipmentType = 2;
          break;
        case 3:
        case 4:
        case 5:
        case 14:
        case 15:
        case 16:
        case 17:
        case 18:
        case 19:
        case 20:
        case 21:
        case 22:
        case 23:
        case 24:
          canEquipmentType = 1;
        }
        if (canEquipmentType >= equipment) {
          can = true;
        }
      }
      return can;
    }
  }

  public static boolean canEquipWeapon(byte career, byte weapon) {
    career = equipCareer(career);
    boolean can = false;
    switch (weapon) {
    case 10:
      if (career == 2 || career == 10 || career == 11 || career == 12 || career == 13) {
        can = true;
      }
      break;
    case 11:
      if (career == 1 || career == 6 || career == 7 || career == 4 || career == 18 || career == 19 || career == 8 || career == 9 || career == 20 || career == 21) {
        can = true;
      }
      break;
    case 12:
      if (career == 3 || career == 14 || career == 19 || career == 4 || career == 18 || career == 15 || career == 16 || career == 17 || career == 20 || career == 21) {
        can = true;
      }
      break;
    case 13:
      if (career == 2 || career == 10 || career == 11 || career == 12 || career == 13) {
        can = true;
      }
      break;
    case 14:
      if (career == 1 || career == 6 || career == 7 || career == 3 || career == 14 || career == 15 || career == 8 || career == 9 || career == 16 || career == 17) {
        can = true;
      }
      break;
    case 15:
      if (career == 5 || career == 22 || career == 23 || career == 24 || career == 25) {
        can = true;
      }
      break;
    case 16:
      can = false;
    }
    return can;
  }

  public static String WeaponToCareer(byte equipType) {
    String Career = null;
    switch (equipType) {
    case 1:
      Career = "Lực Sĩ,Sái Hầu,Pháp Sư,Phù Thủy,Hiền Giả";
      break;
    case 2:
      Career = "Lực Sĩ,Sái Hầu";
      break;
    case 3:
      Career = "Lực Sĩ";
    case 4:
    case 5:
    case 6:
    case 7:
    case 8:
    case 9:
    default:
      break;
    case 10:
      Career = "Sái Hầu";
      break;
    case 11:
      Career = "Lực Sĩ,Phù Thủy";
      break;
    case 12:
      Career = "Pháp Sư,Phù Thủy";
      break;
    case 13:
      Career = "Sái Hầu";
      break;
    case 14:
      Career = "Lực Sĩ,Pháp Sư";
      break;
    case 15:
      Career = "Hiền Giả";
    case 16:
      Career = "Hiền Giả";
    }
    return Career;
  }
  public void checkRole(byte _TileX, byte _TileY, byte _speed) {
    if (Math.abs(this.bytTileX - _TileX) + Math.abs(this.bytTileY - _TileY) > 2) {
      this.bytSpeed = _speed;
      AStar as = new AStar(this.bytTileX, this.bytTileY, _TileX, _TileY, (byte) 4, (byte) 1);
      byte[] _path = as.getPath();
      if (_path != null && _path.length > 1) {
        for (int i = 0; i < _path.length - 1; ++i) {
          this.pushTask((byte) 1, _path[i]);
        }
      } else {
        this.setTileXY(_TileX, _TileY);
      }
    }
  }

  public short getJudgeX() {
    return (short)(this.bytTileX * 16 + 8);
  }

  public short getJudgeY() {
    return (short)((this.bytTileY + 1 - this.bytTileZ) * 16 - 8);
  }

  public static byte transPicSize(byte picSize) {
    if (picSize <= 0) {
      DebugFrame.getInstance().logIn("Error! 角色大小不能为0或负数!");
      picSize = 1;
    }
    if (picSize % 2 == 0) {--picSize;
    }
    return picSize;
  }

  public int getSkillYOffByType(byte yOffType) {
    short roleHalfHeight = (short)(this.shtImgHeight / 2);
    short roleYOff = 0;
    if (yOffType > 0 && yOffType < 4) {
      roleYOff = (short)(roleYOff - roleHalfHeight * (yOffType - 1));
    } else {
      DebugFrame.getInstance().logIn("Error!! 技能偏移类型值错误");
    }
    return roleYOff;
  }

  public void addLvUPImg() {
    if (this.sprLevelUp == null) {++bytLevelUpNum;
      this.sprLevelUp = ImageManager.loadSpriteById(3, this.getRoleSpriteEncode("levelup"), "levelup", "levelup", "ingame");
      this.sprLevelUp.setLoopOffset(1);
      this.sprLevelUp.setAnimation(0);
    }
  }

  public void delLvUPImg() {
    this.sprLevelUp = null; --bytLevelUpNum;
    if (bytLevelUpNum <= 0) {
      bytLevelUpNum = 0;
    }
  }

  public void addJumpImg() {
    if (this.sprEnterJump == null) {++bytEnterJumpNum;
      this.sprEnterJump = ImageManager.loadSpriteById(3, "transporteffect01", "transporteffect01", "transporteffect01", "ingame");
      this.sprEnterJump.setLoopOffset(1);
      this.sprEnterJump.setAnimation(0);
    }
  }

  public void delJumpImg() {--bytEnterJumpNum;
    this.sprEnterJump = null;
    if (bytEnterJumpNum <= 0) {
      bytEnterJumpNum = 0;
    }
  }

  public void recvUpdateResMsg() {
    if (this.blnUseDefault && this.blnNeedUpdate && this.sprInstance != null) {
      String strPngPath = "/" + this.strResPath + "/" + this.shtPicId + ".png";
      String strAnuPath = "/" + this.strResPath + "/" + this.shtAnuId + ".anu";
      boolean isSuccess = this.sprInstance.setQSpriteData(strAnuPath, strPngPath, this.strResPath, this.intPoolType);
      if (isSuccess) {
        this.blnUseDefault = false;
        this.blnNeedUpdate = false;
        this.setRoleAnimation(true);
      }
    }
  }
}