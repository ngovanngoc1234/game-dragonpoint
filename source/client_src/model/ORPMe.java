package model;

import base.DCanvas;
import base.GameControl;
import base.Helper;
import base.Macro;
import base.Param;
import common.Common;
import common.DrawBase;
import common.IDefines;
import face.GameUI;
import face.HandleUI;
import face.MenuUI;
import face.SystemMenuUI;
import java.util.Enumeration;
import java.util.Vector;
import javax.microedition.lcdui.Graphics;
import javax.microedition.lcdui.Image;
import means.AStar;
import means.DebugFrame;
import means.QSprite;
import means.Rms;
import means.StringManager;
import network.NetParse;
import network.NetSend;

public class ORPMe extends ORPlayer {

  public static ORPMe ME;
  public short skillPoints;
  public int intGoodsCDTime;
  public int intSkillCDTime;
  public short shtMagicTimeMax;
  public short shtMagicTime;
  public int intNextSkillNum = -1;
  private int intSkillNum;
  public short shtSelectNum;
  private short shtFirstSelectNum;
  public byte bytSelectType;
  private byte bytFirstSelectPlayer;
  private byte bytFirstSelectMonster;
  private byte bytFirstSelectBox;
  private boolean blnfindSign;
  public byte[] bytSelectPos;
  public byte bytSelectPosArea;
  public int intSelectSkillNum = -1;
  public short shtEvent;
  public byte bytAtkDistance;
  public short shtImmobilityTimeMax;
  public String strAttrick;
  public short shtImmobilityTime;
  public short shtSendAttackTime;
  public boolean blnAttackFlag;
  private boolean blnAttackTimeFlag;
  private byte[] bytsAttackStep;
  private Vector vMoveTask;
  private short shtSendMoveDTime;
  private byte bytMoveTileX;
  private byte bytMoveTileY;
  public boolean blnCanFight;
  public boolean blnCanMove;
  public boolean blnCanSkill;
  public boolean blnCanSlow;
  private int intSkillTime;
  public int EXP;
  public int NextEXP;
  public int ShowEXP;
  public int ShowNextEXP;
  public static int Gold;
  public short Strength;
  public short Agility;
  public short Stamina;
  public short Intellect;
  public short Energy;
  public short Luck;
  public int AttackMax;
  public int AttackMin;
  public int MagicAttrack;
  public int ShadowDamage;
  public int HolinessDamage;
  public int FireDamage;
  public int WaterDamage;
  public int EarthDamage;
  public String ArmLuckOdds = "0.00%";
  public String MagicLuckOdds = "0.00%";
  public String ArmTargetOdds = "0.00%";
  public String MagicTargetOdds = "0.00%";
  public int Recovery;
  public int ShadowRecovery;
  public int HolinessRecovery;
  public int FireRecovery;
  public int WaterRecovery;
  public int EarthRecovery;
  public String JookOdds = "0.00%";
  public int SKILLENEMY;
  public int SKILLNUM;
  public int PKWIN;
  public int PKNUM;
  public byte bytOfficialRank;
  public short shtCNowNum = 1;
  public short shtCAllNum = 200;
  public String ConsortiaName;
  public byte ConsortiaLevel;
  public int[] UpgradeConsortia;
  public short[] UpgradeMember;
  public byte bytTeamRank;
  public byte bytMeTeamID;
  public byte bytApprentice = -1;
  public int intPetId;
  private short shtPetPUBoxTime;
  public byte bytWeaponMusic;
  public boolean blnAstarMove;
  public byte bytAstarMoveEndX;
  public byte bytAstarMoveEndY;
  public boolean pointFrame;
  public boolean blnKeepDirMove;
  public int intKeepMoveKeyCode;
  public long timeKeepDirMoveMax = 1000L;
  private final String STRING_VIEW = MenuUI.STRING_OPTION_SEE;
  private final String STRING_PM = MenuUI.STRING_OPTION_SINGLE;
  private final String STRING_BUSINESS = GameUI.STRING_OPTION_DEAL;
  private final String STRING_DUEL = GameUI.STRING_OPTION_DUEL;
  private final String STRING_OPTION_BLACKLIST = MenuUI.STRING_OPTION_BLACKLIST;
  private final String STRING_ADD_FRIEND = MenuUI.STRING_OPTION_FRIEND;
  private final String STRING_INVITE_TEAM = GameUI.STRING_OPTION_TROOP_INVITE;
  private final String STRING_DISTANCE_FAR = "Khoảng cách quá xa";
  private final String STRING_NO_ATTACK = "Không thể tấn công";
  private final String STRING_NO_MAGIC = "Không thể thi triển";
  private final String STRING_MAGIC = "Đang thi triển";
  private final String STRING_SKILL_CD = "Chưa hồi kỹ năng";
  private final String STRING_NO_POWER = "Sức mạnh chưa đủ";
  private final String STRING_NO_MP = "MP không đủ";
  private final String STRING_NO_GAS = "Nội công chưa đủ";
  private final String STRING_NO_WEAPON = "Vũ khí không phù hợp";
  private final String STRING_NO_HP = "HP không đủ";
  private final String STRING_CD = " giây hồi";
  private final String STRING_IMPEDE_TARGET = "Vượt tầm nhìn";
  private final String STRING_SELECT_TARGET = "Mục tiêu không đúng";
  private final String STRING_IS_RIDING = "Quá xa";
  private final String STRING_NO_WEAPON_ATTACK = "Nhất định phải sử dụng Vũ khí mới có thể đánh thường";
  public byte bytOccupationBefore = -1;
  public byte bytOccupationLater = -1;
  public static final byte bytOccupationIndex = 7;

  public ORPMe() {
    ME = this;
    this.delSelsectRole();
    super.blnCountry = true;
    this.intSkillNum = -1;
    this.shtMagicTime = 0;
    this.bytWeaponMusic = -1;
    this.vMoveTask = new Vector(5, 1);
    this.blnCanMove = true;
    this.blnCanSkill = true;
    this.blnCanFight = true;
    super.blnPlayerResOK = true;
    this.bytOccupationBefore = -1;
    this.bytOccupationLater = -1;
  }

  public void setRoleX(int x) {
    super.intPosX = x;
  }

  public void setRoleY(int y) {
    super.intPosY = y;
  }

  public void drawSprite(Graphics g) {}

  public void doLeftKey() {
    if ((GameUI.getInstance().bytsButtonType[1] == 7 || GameUI.getInstance().bytsButtonType[1] == 17 || GameUI.getInstance().bytsButtonType[1] == 14 || GameUI.getInstance().bytsButtonType[1] == 5 || GameUI.getInstance().bytsButtonType[1] == 1) && (ME.blnAstarMove || ME.blnKeepDirMove)) {
      ME.delTask((byte) 1);
      ME.pushTask((byte) 0, ME.bytDirection);
      ME.blnKeepDirMove = false;
      ME.intKeepMoveKeyCode = -1;
    }
    switch (GameUI.getInstance().bytsButtonType[1]) {
    case 0:
    default:
      break;
    case 1:
      GameUI.getInstance().setDialog((byte) 17);
      break;
    case 4:
      if (Param.getInstance().bytSelectType == 2) {
        String[] _strgameoption = (String[]) null;
        String[] _temp = new String[] {
          MenuUI.STRING_OPTION_SEE,
          STRING_PM,
          MenuUI.STRING_OPTION_FRIEND,
          GameUI.STRING_OPTION_DEAL,
          GameUI.STRING_OPTION_DUEL,
          MenuUI.STRING_OPTION_BLACKLIST
        };
        if (this.bytTeamRank != 1) {
          _strgameoption = new String[_temp.length + 1];
          System.arraycopy(_temp, 0, _strgameoption, 0, _temp.length);
          _strgameoption[_temp.length] = GameUI.STRING_OPTION_TROOP_INVITE;
        } else {
          _strgameoption = _temp;
        }
        short _lv = ((ORPlayer) Param.getInstance().oSelectRole).shtLevel;
        String[] _temp0;
        if (_lv - ME.shtLevel >= 20 && _lv >= 30) {
          _temp0 = _strgameoption;
          _strgameoption = new String[_strgameoption.length + 1];
          System.arraycopy(_temp0, 0, _strgameoption, 0, _temp0.length);
          _strgameoption[_temp0.length] = "Bái Sư";
        } else if (ME.shtLevel >= 30 && ME.shtLevel - _lv >= 20) {
          _temp0 = _strgameoption;
          _strgameoption = new String[_strgameoption.length + 1];
          System.arraycopy(_temp0, 0, _strgameoption, 0, _temp0.length);
          _strgameoption[_temp0.length] = "Nhận Đệ Tử";
        }
        if (ME.bytOfficialRank >= 2) {
          _temp0 = _strgameoption;
          _strgameoption = new String[_strgameoption.length + 1];
          System.arraycopy(_temp0, 0, _strgameoption, 0, _temp0.length);
          int var10001 = _temp0.length;
          MenuUI.getInstance().getClass();
          _strgameoption[var10001] = MenuUI.STRING_OPTION_INVITE;
        }
        if (((ORPlayer) Param.getInstance().oSelectRole).blnStall) {
          _temp0 = _strgameoption;
          _strgameoption = new String[_strgameoption.length + 1];
          System.arraycopy(_temp0, 0, _strgameoption, 1, _temp0.length);
          _strgameoption[0] = "Mở cửa hàng";
        }
        GameUI.getInstance().setTwoMenu((byte) - 1, _strgameoption, (byte) 5);
      } else if (Param.getInstance().bytSelectType == 5) {
        if (this.checkArea(Param.getInstance().bSelectTask, (byte) 4)) {
          GameControl.getInstance().CreateState((byte) 3);
          MenuUI.getInstance().setNpcTalk(Param.getInstance().bSelectTask.strNickName, Param.getInstance().bSelectTask.strInfo);
          MenuUI.getInstance().setNpcOption(new String[] {
            Param.getInstance().bSelectTask.strOption
          },
          "", (byte) 0);
          Param.getInstance().blnIsOk = true;
        } else {
          Macro.blnDistanceFar = true;
          ME.bytSelectPos = new byte[] {
            Param.getInstance().bSelectTask.bytTileX,
            Param.getInstance().bSelectTask.bytTileY
          };
          ME.bytSelectPosArea = 4;
        }
      }
      break;
    case 5:
      if (super.blnTaskOK) {
        if (this.blnCanFight) {
          this.blnAttackFlag = true;
          if (this.doAttack()) {
            this.sendMoveTask();
            NetSend.getInstance().sendAttack(Param.getInstance().oSelectRole.bytType, Param.getInstance().oSelectRole.intUserId);
            Macro.oldSelectType = Param.getInstance().oSelectRole.bytType;
            Macro.oldSelectId = Param.getInstance().oSelectRole.intUserId;
            this.shtSendAttackTime = 500;
            this.shtImmobilityTime = this.shtImmobilityTimeMax;
            GameUI.getInstance().setButton(0, 100, 2);
          } else {
            Macro.blnAtc = false;
          }
        } else {
          GameUI.getInstance().addFrightInformation(STRING_NO_ATTACK);
        }
      }
      break;
    case 7:
    case 17:
      if (Param.getInstance().bytSelectType == 1) {
        if (Param.getInstance().oSelectNpc != null && this.checkArea(Param.getInstance().oSelectNpc, (byte) 4)) {
          ME.delTask((byte) 1);
          ME.pushTask((byte) 0, ME.bytDirection);
          GameControl.getInstance().CreateState((byte) 3);
          String _name = Param.getInstance().oSelectNpc.getNpcName();
          MenuUI.getInstance().setNpcTalk(_name, Param.getInstance().oSelectNpc.strTALK);
          if (Param.getInstance().oSelectNpc.blnNpc) {
            GameUI.getInstance().intSendMenuId = 0;
            DCanvas.getInstance().setNetLoad(true);
            if (Macro.BLN_ACCERATE_NPC_TASK) {
              NetSend.getInstance().sendNpcOptionFake(Param.getInstance().oSelectNpc.intUserId);
            } else {
              NetSend.getInstance().sendNpcOption(Param.getInstance().oSelectNpc.intUserId);
            }
          }
        } else {
          Macro.blnDistanceFar = true;
          ME.bytSelectPos = new byte[] {
            Param.getInstance().oSelectNpc.bytTileX,
            Param.getInstance().oSelectNpc.bytTileY
          };
          ME.bytSelectPosArea = 4;
        }
      }
      break;
    case 14:
      if (Param.getInstance().bytSelectType == 4) {
        if (this.checkArea(Param.getInstance().bSelectBox, (byte) 4)) {
          if (Param.getInstance().bSelectBox.bytBoxType == 1) {
            Param.getInstance().bSelectBox.blnPickUp = true;
            NetSend.getInstance().sendUnlockMonsterBox(Param.getInstance().bSelectBox.intUserId);
          } else {
            Param.getInstance().bSelectBox.blnPickUp = true;
            NetSend.getInstance().sendUnlockWorldBox(Param.getInstance().bSelectBox.intUserId);
          }
          this.delSelsectRole();
        } else {
          Macro.blnDistanceFar = true;
          ME.bytSelectPos = new byte[] {
            Param.getInstance().bSelectBox.bytTileX,
            Param.getInstance().bSelectBox.bytTileY
          };
          ME.bytSelectPosArea = 4;
        }
      } else if (Param.getInstance().bytSelectType == 5) {
        if (this.checkArea(Param.getInstance().bSelectTask, (byte) 4)) {
          NetSend.getInstance().sendUnlockEvent2(Param.getInstance().bSelectTask.intUserId);
        } else {
          Macro.blnDistanceFar = true;
          ME.bytSelectPos = new byte[] {
            Param.getInstance().bSelectTask.bytTileX,
            Param.getInstance().bSelectTask.bytTileY
          };
          ME.bytSelectPosArea = 4;
        }
      }
    }
    if (Macro.blnDistanceFar) {
      Macro.blnDistanceFar = false;
      if (ME.bytSelectPos != null) {
        Macro.blnDistanceFarAStar = true;
        GameUI.getInstance().setAStar(ME.bytSelectPos[0], ME.bytSelectPos[1]);
        ME.bytSelectPos = null;
      }
    }
  }

  public void doRightKey() {
    switch (GameUI.getInstance().bytsButtonType[2]) {
    case 2:
      if (GameUI.getInstance().bytDrawType == 0) {
        if (Param.getInstance().intSelectId >= 0) {
          this.delSelsectRole();
        }
      } else {
        GameUI.getInstance().bytDrawType = 0;
        GameUI.getInstance().setButton();
      }
      break;
    case 3:
      if (GameUI.getInstance().bytDrawType == 0 && !ME.blnStall) {
        Param.getInstance().vOptionPlace = new Vector(1, 1);
        GameUI.getInstance().hotKeyMenuSwitch = 1;
        GameControl.getInstance().CreateState((byte) 4);
        SystemMenuUI.getInstance().setState((byte) 0);
      }
    }
  }

  public void doUseKey(boolean _type, byte num) {
    if (num >= 0) {
      if (_type) {
        if (Param.getInstance().intShortcutKeys[num][3] >= 0) {
          this.useSkill(Param.getInstance().intShortcutKeys[num][3]);
        }
      } else if (Param.getInstance().intShortcutKeys[num][0] >= 0) {
        this.useGoods(num);
      }
    }
  }

  private void checkPlayer() {
    int _y1 = super.bytTileY;
    int _x1 = super.bytTileX;
    if (this.findPlayer(_x1, _y1, false, false, (byte) 0, (byte) 0)) {
      this.blnfindSign = true;
    } else if (this.findBox(_x1, _y1, false, false, (byte) 0, (byte) 0)) {
      this.blnfindSign = true;
    } else if (this.findTask(_x1, _y1, false, false, (byte) 0, (byte) 0)) {
      this.blnfindSign = true;
    } else if (this.findNpc(_y1, _x1, false, false, (byte) 0)) {
      this.blnfindSign = true;
    } else if (this.findMonster(_x1, _y1, false, false, (byte) 0, (byte) 0)) {
      this.blnfindSign = true;
    } else {
      this.blnfindSign = false;
    }
  }

  public void checkSelectFail() {
    if (Param.getInstance().intSelectId >= 0) {
      if (Param.getInstance().oSelectRole != null) {
        if (!GameUI.getInstance().checkPosInView(Param.getInstance().oSelectRole.bytTileX, Param.getInstance().oSelectRole.bytTileY, false)) {
          this.delSelsectRole();
        }
      } else if (Param.getInstance().oSelectNpc != null) {
        if (!GameUI.getInstance().checkPosInView(Param.getInstance().oSelectNpc.bytTileX, Param.getInstance().oSelectNpc.bytTileY, false)) {
          this.delSelsectRole();
        }
      } else if (Param.getInstance().bSelectBox != null && !GameUI.getInstance().checkPosInView(Param.getInstance().bSelectBox.bytTileX, Param.getInstance().bSelectBox.bytTileY, false)) {
        this.delSelsectRole();
      }
    }
  }

  protected void checkEvent() {
    short _tempEvent = Map.getInstance().shtsMapEvent[super.bytTileY][super.bytTileX];
    if (_tempEvent > 0) {
      this.shtEvent = _tempEvent;
      if (this.shtEvent > 0) {
        if (this.shtEvent >= 101 && this.shtEvent < 201) {
          this.shtSendMoveDTime = 0;
          this.shtEvent = (short)(this.shtEvent - 101);
          this.pushTaskFirst((byte) 3, (byte) 1);
        } else if (this.shtEvent >= 201 && this.shtEvent < 10000) {
          this.shtEvent = (short)(this.shtEvent - 201);
          GameUI.getInstance().setDialog((byte) 1);
          if (this.blnAstarMove) {
            ME.delTask((byte) 1);
          }
        }
      }
    }
  }

  protected void setStand(byte _direction) {
    super.setStand(_direction);
    if (!this.checkTask((byte) 1)) {
      this.blnAstarMove = false;
    }
    this.setRoleAnimation();
  }

  /** Nhip goc moi buoc di (theo toc do), khong tinh dieu chinh di ngang. */
  private int baseMoveFrame = 0;
  public static boolean hSpeedOn = true;

  protected void setMove(byte _direction) {
    this.shtSelectNum = 0;
    this.bytSelectType = 0;
    this.bytFirstSelectPlayer = 0;
    this.bytFirstSelectMonster = 0;
    this.bytFirstSelectBox = 0;
    this.shtFirstSelectNum = 0;
    super.bytDirection = _direction;
    super.blnIsRealMove = false;
    this.switchActionState((byte) 1);
    super.bytFrame = 0;
    super.bytBlockPixel = 16;
    if (super.bytSpeed != 0) {
      super.bytRoleMoveFrame = super.bytSpeed;
      this.baseMoveFrame = super.bytSpeed;
    }
    if (this.baseMoveFrame <= 0) {
      this.baseMoveFrame = super.bytRoleMoveFrame;
    }
    // Man hinh rong: di ngang mat nhieu thoi gian hon di doc de qua het man hinh -> buoc ngang it nhip hon (2/3).
    // Di ngang nhanh hon di doc; tat bang LT-HSpeed: off trong .jad.
    super.bytRoleMoveFrame = (byte) ((_direction == 3 || _direction == 4) && hSpeedOn && this.baseMoveFrame > 1
        ? Math.max(1, (this.baseMoveFrame * 2 + 1) / 3) : this.baseMoveFrame);
    this.blnfindSign = false;
    if (super.bytDirection == 1) {
      if (Map.getInstance().checkMeIsPass(super.bytTileX, super.bytTileY - 1)) {
        this.changeTile(0, -1);
        super.blnIsRealMove = true;
      }
    } else if (super.bytDirection == 2) {
      if (Map.getInstance().checkMeIsPass(super.bytTileX, super.bytTileY + 1)) {
        this.changeTile(0, 1);
        super.blnIsRealMove = true;
      }
    } else if (super.bytDirection == 3) {
      if (Map.getInstance().checkMeIsPass(super.bytTileX - 1, super.bytTileY)) {
        this.changeTile( - 1, 0);
        super.blnIsRealMove = true;
      }
    } else if (super.bytDirection == 4 && Map.getInstance().checkMeIsPass(super.bytTileX + 1, super.bytTileY)) {
      this.changeTile(1, 0);
      super.blnIsRealMove = true;
    }
    this.setRoleAnimation();
  }

  protected void doMove() {++super.bytFrame;
    if (super.bytFrame == super.bytRoleMoveFrame) {
      if (super.blnIsRealMove) {
        this.bytMoveTileX = super.bytTileX;
        this.bytMoveTileY = super.bytTileY;
        this.vMoveTask.addElement(new Integer(super.bytDirection));
        if (Macro.blnDistanceFarAStar && this.checkArea(this.bytAstarMoveEndX, this.bytAstarMoveEndY, ME.bytSelectPosArea, (byte) 1)) {
          Macro.blnDistanceFarAStar = false;
          ME.blnKeepDirMove = false;
          this.blnAstarMove = false;
          ME.delTask((byte) 1);
          ME.pushTask((byte) 0, ME.bytDirection);
          if (ME.intSelectSkillNum >= 0) {
            ME.useSkill(ME.intSelectSkillNum);
            ME.intSelectSkillNum = -1;
          } else {
            ME.doLeftKey();
          }
        }
      } else if (this.blnAstarMove && !this.checkArea(this.bytAstarMoveEndX, this.bytAstarMoveEndY, (byte) 4, (byte) 1)) {
        ME.delTask((byte) 1);
        AStar as = new AStar(ME.bytTileX, ME.bytTileY, this.bytAstarMoveEndX, this.bytAstarMoveEndY, (byte) 0, (byte) 0);
        byte[] _path = as.getPath();
        if (_path != null) {
          for (int i = 0; i < _path.length; ++i) {
            ME.pushTask((byte) 1, _path[i]);
          }
        } else {
          this.blnAstarMove = false;
        }
      }
      super.blnTaskOK = true;
      if (!Rms.blnAutoSelect) {
        this.checkPlayer();
      }
      this.checkEvent();
    } else if (super.bytFrame > super.bytRoleMoveFrame) {
      if (this.checkIsNeedPull()) {
        this.setPull(super.bytDirection);
      } else {
        this.setStand(super.bytDirection);
      }
      return;
    }
    if (super.blnIsRealMove) {
      int _speed = super.bytBlockPixel / (super.bytRoleMoveFrame - super.bytFrame + 1);
      super.bytBlockPixel = (byte)(super.bytBlockPixel - _speed);
      if (super.bytDirection == 1) {
        super.shtJudgeY = (short)(super.shtJudgeY - _speed);
        if (super.shtJudgeY - super.shtImgHeight / 2 < Param.getInstance().CAMERAY + Map.getInstance().shtMapImgHeight / 2) {
          Map.getInstance().moveMap(0, -_speed);
        }
      } else if (super.bytDirection == 2) {
        super.shtJudgeY = (short)(super.shtJudgeY + _speed);
        if (super.shtJudgeY - super.shtImgHeight / 2 > Param.getInstance().CAMERAY + Map.getInstance().shtMapImgHeight / 2) {
          Map.getInstance().moveMap(0, _speed);
        }
      } else if (super.bytDirection == 4) {
        super.shtJudgeX = (short)(super.shtJudgeX + _speed);
        if (super.shtJudgeX + super.shtImgWidth / 2 > Param.getInstance().CAMERAX + Map.getInstance().shtMapImgWidth / 2) {
          Map.getInstance().moveMap(_speed, 0);
        }
      } else if (super.bytDirection == 3) {
        super.shtJudgeX = (short)(super.shtJudgeX - _speed);
        if (super.shtJudgeX + super.shtImgWidth / 2 < Param.getInstance().CAMERAX + Map.getInstance().shtMapImgWidth / 2) {
          Map.getInstance().moveMap( - _speed, 0);
        }
      }
    }
  }

  protected void setDead(byte _direction) {
    super.setDead(_direction);
    this.delSelsectRole();
    this.blnAttackTimeFlag = false;
    this.blnAttackTimeFlag = false;
    GameUI.getInstance().blnFight = false;
    GameUI.getInstance().delRoleStateIcon((short) 5);
    this.blnCanMove = true;
    this.blnCanSkill = true;
    this.blnCanFight = true;
    Param.lngDeadCountDownStartTime = System.currentTimeMillis();
    GameUI.getInstance().setDialog((byte) 6);
    this.setRoleAnimation();
  }

  protected void setMagic(byte _direction) {
    this.switchActionState((byte) 4);
    super.bytDirection = _direction;
    super.blnTaskOK = true;
    super.bytFrame = 0;
    super.blnIsRealMove = false;
    super.bytFrameIndex = 0;
    super.curSkillObj = null;
    SkillObject so = null;
    if (this.intNextSkillNum >= 0) {
      so = (SkillObject) Param.getInstance().vSkillList.elementAt(this.intNextSkillNum);
      if (so != null) {
        this.intSkillTime = (int) System.currentTimeMillis();
        this.intSkillNum = this.intNextSkillNum;
        this.intNextSkillNum = -1;
        super.shtSendSkillTime = 500;
        this.shtMagicTime = so.shtUseTime;
        this.shtMagicTimeMax = this.shtMagicTime;
        super.intMTime = (int) System.currentTimeMillis();
        this.intSkillCDTime = 1500;
        QSprite setSkillResult = null;
        if (Macro.BLN_LEVEL_FUNCTION_SKILL) {
          ResPoolLevelFunction.getInstance().bindSkill(this, Param.getInstance().oSelectRole, so);
        } else {
          this.setSkill(so);
        }
        if (this.shtMagicTime <= 0) {
          DebugFrame.getInstance().logIn("玩家自身发送技能skill id / png id" + so.intId + "/" + so.bytSkillPicId);
          NetSend.getInstance().sendUseSkill(so.intId, super.bytSkillTargetType, super.intSkillTargetID, super.bytDirection);
          GameUI.getInstance().SkillCD(so.intId);
          this.intSkillCDTime = 1500;
          super.curSkillObj = so;
          this.setRoleAnimation(true);
          if (super.bytAnimState == 9) {
            super.blnUseSpellAction = true;
          }
          if (super.blnUseSpellAction) {
            super.bytFrameMax = this.getSpriteFrameMax(2, this.getRoleSpriteEncode(super.shtEquipId), 1);
          }
          this.setSkillFrame(super.curSkillObj, 1);
        } else {
          super.curSkillObj = so;
          this.setRoleAnimation(true);
          super.blnKeepMagic = true;
          if (super.bytAnimState == 9) {
            super.blnUseSpellAction = true;
          }
          super.bytFrameMax = this.getSpriteFrameMax(2, this.getRoleSpriteEncode(super.shtEquipId), 1);
        }
      } else {
        this.intNextSkillNum = -1;
        super.curSkillObj = null;
        super.blnKeepMagic = false;
        super.blnUseSpellAction = false;
      }
    }
  }

  protected void doMagic() {
    int _time = (int) System.currentTimeMillis();
    if (this.shtImmobilityTime - (_time - super.intMTime) > 0) {
      this.shtImmobilityTime = (short)(this.shtImmobilityTime - (_time - super.intMTime));
    }++super.bytFrameIndex;
    if (this.intSkillNum < 0) {
      this.cleanMagic();
      super.blnTaskOK = true;
      this.pushTask((byte) 0, super.bytDirection);
    } else {
      SkillObject skillObj = (SkillObject) Param.getInstance().vSkillList.elementAt(this.intSkillNum);
      if (skillObj != null) {
        if (this.shtMagicTime > 0) {
          this.shtMagicTime = (short)(this.shtMagicTime - (_time - super.intMTime));
          if (this.shtMagicTime <= 0) {
            super.bytFrame = 0;
            this.removeSkill(this.getRoleSpriteEncode(skillObj.bytSkillPicId));
            this.cleanMagic();
            super.blnTaskOK = true;
            this.pushTask((byte) 0, super.bytDirection);
          } else if (super.shtSendSkillTime > 0 && this.shtMagicTime <= super.shtSendSkillTime) {
            int _id = skillObj.intId;
            short _skilltime = skillObj.shtUseTime;
            int _nowSkillTime = (int) System.currentTimeMillis();
            if (_nowSkillTime - this.intSkillTime >= _skilltime - 100 - super.shtSendSkillTime) {
              NetSend.getInstance().sendUseSkill(_id, super.bytSkillTargetType, super.intSkillTargetID, super.bytDirection);
            }
            super.shtSendSkillTime = 0;
            GameUI.getInstance().SkillCD(_id);
          }
          if (this.checkFrameDone()) {
            this.setRolePartUpdate(0, false);
            this.setRolePartUpdate(1, false);
            this.setRolePartUpdate(3, false);
            this.setRolePartUpdate(4, false);
            this.setRolePartUpdate(2, false);
          }
        } else {
          if (super.blnUseSpellAction && this.checkFrameDone()) {
            this.setRolePartUpdate(0, false);
            this.setRolePartUpdate(1, false);
            this.setRolePartUpdate(3, false);
            this.setRolePartUpdate(4, false);
            this.setRolePartUpdate(2, false);
            super.blnUseSpellAction = false;
          }
          if (!super.blnUseSpellAction && this.checkFrameDone(skillObj)) {
            this.removeSkill(this.getRoleSpriteEncode(skillObj.bytSkillPicId));
            this.cleanMagic();
            super.blnTaskOK = true;
            this.pushTask((byte) 0, super.bytDirection);
          }
        }
      }
      super.intMTime = _time;
    }
  }

  protected void doCartoon() {++super.bytFrame;

    if (super.bytCartoon == 3 && super.sprLevelUp.isPlayDone()) {
      super.bytCartoon = 0;
      super.blnTaskOK = true;
      this.setStand(super.bytDirection);
      this.delLvUPImg();
    }
    if (super.bytCartoon == 1 && super.sprEnterJump.isPlayDone()) {
      super.bytCartoon = 0;
      this.delJumpImg();
      ME.sendMoveTask();
      NetParse.getInstance().setInitLoadingPre();
      NetSend.getInstance().sendChangeMap(Map.getInstance().shtOutJumpPlace[ME.shtEvent][2], Map.getInstance().shtOutJumpPlace[ME.shtEvent][0], Map.getInstance().shtOutJumpPlace[ME.shtEvent][1]);
      NetParse.getInstance().setInitLoading();
      super.blnTaskOK = true;
      this.setStand(super.bytDirection);
    }
  }

  protected void doStand() {
    if (!GameUI.getInstance().blnFight) {++super.bytFrame;
    }
  }

  protected void setFight(byte _direction) {
    super.setFight(_direction);
  }

  protected void melogic(int _time) {
    try {
      byte i;
      if (Param.getInstance().vSkillList != null) {
        i = 0;
        while (true) {
          if (i >= Param.getInstance().vSkillList.size()) {
            if (this.intSkillCDTime > 0) {
              this.intSkillCDTime -= _time;
            }
            break;
          }
          SkillObject so = (SkillObject) Param.getInstance().vSkillList.elementAt(i);
          if (so.intCDTime > 0) {
            so.intCDTime -= _time;
          }++i;
        }
      }
      if (this.intGoodsCDTime > 0) {
        this.intGoodsCDTime -= _time;
      }
      for (i = 0; i < 26; ++i) {
        if (Param.getInstance().intShortcutKeys[i][1] > 0) {
          int[] var10000 = Param.getInstance().intShortcutKeys[i];
          var10000[1] -= _time;
        }
      }
      if (this.shtImmobilityTime > 0) {
        if (super.bytState != 4 && this.blnCanFight) {
          this.shtImmobilityTime = (short)(this.shtImmobilityTime - _time);
          if (this.blnAttackFlag) {
            if (this.shtSendAttackTime > 0 && this.shtImmobilityTime <= this.shtSendAttackTime && Param.getInstance().oSelectRole != null && (Param.getInstance().oSelectRole.bytType == 2 || Param.getInstance().oSelectRole.bytType == 3)) {
              this.shtSendAttackTime = 0;
              if (this.judgeAttack() == 0) {
                if (GameUI.getInstance().bytsButtonType[1] == 5) {
                  GameUI.getInstance().setButton(0, 100, 2);
                }
                NetSend.getInstance().sendAttack(Param.getInstance().oSelectRole.bytType, Param.getInstance().oSelectRole.intUserId);
              } else if (Param.getInstance().oSelectRole.blnIsAttack) {
                this.blnAttackTimeFlag = true;
              }
            }
            if (this.shtImmobilityTime <= 0 && !this.blnAttackTimeFlag && !this.doAttack()) {
              this.blnAttackTimeFlag = true;
            }
          }
        }
      } else if (this.blnAttackTimeFlag) {
        if (this.blnCanFight) {
          if (this.judgeAttack() == 0) {
            this.blnAttackTimeFlag = false;
            this.doAttack();
            this.shtSendAttackTime = 500;
            this.shtImmobilityTime = this.shtImmobilityTimeMax;
            if (GameUI.getInstance().bytsButtonType[1] == 5) {
              GameUI.getInstance().setButton(0, 100, 2);
            }
            NetSend.getInstance().sendAttack(Param.getInstance().oSelectRole.bytType, Param.getInstance().oSelectRole.intUserId);
          }
        } else {
          GameUI.getInstance().addFrightInformation(STRING_NO_ATTACK);
        }
      }
      this.shtSendMoveDTime = (short)(this.shtSendMoveDTime + _time);
      if (this.shtSendMoveDTime > 1000) {
        this.sendMoveTask();
      }
      if (this.bytTeamRank == 0 && super.playerFollowPet != null) {
        this.shtPetPUBoxTime = (short)(this.shtPetPUBoxTime + _time);
        if (this.shtPetPUBoxTime > 1000) {
          this.shtPetPUBoxTime = 0;
          this.petCheckBox();
        }
      }
    } catch(Exception var4) {
      var4.printStackTrace();
    }
  }

  private void petCheckBox() {
    if (Param.getInstance().htBox != null && super.playerFollowPet != null) {
      for (byte l = (byte)(super.bytTileY - 4); l < super.bytTileY + 5; ++l) {
        if (l >= 0 && l < Map.getInstance().bytRow && Param.getInstance().htBox != null && !Param.getInstance().htBox.isEmpty()) {
          Enumeration e = Param.getInstance().htBox.elements();
          while (e.hasMoreElements()) {
            Box _b = (Box) e.nextElement();
            if (_b.bytTileX > super.bytTileX - 4 && _b.bytTileX < super.bytTileX + 5 && _b.blnIsDraw && _b.blnShine && !_b.blnPickUp) {
              AStar as = new AStar(super.bytTileX, super.bytTileY, _b.bytTileX, _b.bytTileY, (byte) 4, (byte) 1);
              byte[] _path = as.getPath();
              if (_path != null && _path.length > 1) {
                for (int i = 0; i < _path.length - 1; ++i) {
                  super.playerFollowPet.pushTask((byte) 1, _path[i]);
                }
              } else {
                super.playerFollowPet.setTileXY(_b.bytTileX, _b.bytTileY);
                super.playerFollowPet.pushTask((byte) 0, super.playerFollowPet.bytDirection);
              }
              _b.blnPickUp = true;
              if (_b.bytBoxType == 1) {
                NetSend.getInstance().sendUnlockMonsterBox(_b.intUserId);
              } else if (_b.bytBoxType == 2) {
                NetSend.getInstance().sendUnlockWorldBox(_b.intUserId);
              }
              return;
            }
          }
        }
      }
    }
  }

  public void sendMoveTask() {
    if (!this.vMoveTask.isEmpty()) {
      byte[] _temp_move = new byte[this.vMoveTask.size()];
      for (int i = 0; i < this.vMoveTask.size(); ++i) {
        _temp_move[i] = ((Integer) this.vMoveTask.elementAt(i)).byteValue();
      }
      this.vMoveTask.removeAllElements();
      NetSend.getInstance().sendMoveDirection(_temp_move, this.bytMoveTileX, this.bytMoveTileY);
    }
    this.shtSendMoveDTime = 0;
  }

  private boolean useGoods(int _key) {
    if (Param.getInstance().intShortcutKeys[_key][1] > 0) {
      GameUI.getInstance().addFrightInformation(Param.getInstance().intShortcutKeys[_key][1] / 1000 + 1 + STRING_CD);
      return false;
    } else if (this.intGoodsCDTime > 0) {
      GameUI.getInstance().addFrightInformation(this.intGoodsCDTime / 1000 + 1 + STRING_CD);
      return false;
    } else {
      if (Param.getInstance().bytSelectType != 2 && Param.getInstance().bytSelectType != 3 && Param.getInstance().bytSelectType != 1) {
        NetSend.getInstance().sendUseGoodsKey(Param.getInstance().intShortcutKeys[_key][0], (byte) 0, 0);
      } else {
        NetSend.getInstance().sendUseGoodsKey(Param.getInstance().intShortcutKeys[_key][0], Param.getInstance().bytSelectType, Param.getInstance().intSelectId);
      }
      GameUI.getInstance().GoodsCD(Param.getInstance().intShortcutKeys[_key][0]);
      return true;
    }
  }

  public boolean useSkill(int _num) {
    SkillObject so = (SkillObject) Param.getInstance().vSkillList.elementAt(_num);
    if (so == null) {
      return false;
    } else if (!this.blnCanSkill && so.bytSkillType == 1) {
      GameUI.getInstance().addFrightInformation(STRING_NO_MAGIC);
      return false;
    } else if (this.intSkillNum == -1 && this.shtMagicTime <= 0 && this.intNextSkillNum < 0) {
      if (so.intCDTime > 0) {
        GameUI.getInstance().addFrightInformation(STRING_SKILL_CD);
        return false;
      } else if (this.intSkillCDTime > 0) {
        GameUI.getInstance().addFrightInformation(STRING_SKILL_CD);
        return false;
      } else if (so.bytMpType == 0 && super.intMP < so.shtMp) {
        GameUI.getInstance().addFrightInformation(STRING_NO_MP);
        return false;
      } else if (so.bytMpType == 1 && super.intMP < so.shtMp) {
        GameUI.getInstance().addFrightInformation(STRING_NO_POWER);
        return false;
      } else if (so.bytMpType == 2 && 100 - super.intMP < so.shtMp) {
        GameUI.getInstance().addFrightInformation(STRING_NO_GAS);
        return false;
      } else {
        boolean weanpon = false;
        for (int i = 0; i < so.shtWeapon.length; ++i) {
          if (so.shtWeapon.length == 1 && so.shtWeapon[i] == 0 || so.shtWeapon[i] == super.bytWeaponPart) {
            weanpon = true;
            break;
          }
        }
        if (!weanpon) {
          GameUI.getInstance().addFrightInformation(STRING_NO_WEAPON);
          return false;
        } else if (super.intHP < so.shtHP) {
          GameUI.getInstance().addFrightInformation(STRING_NO_HP);
          return false;
        } else {
          label169: {
            this.cleanMagic();
            if (so.bytSelect == 1) {
              if (so.bytUserType == 1) {
                if (!this.hasAttackTarget()) {
                  this.autoTargetMonster();   // giong nut Danh: chua chon muc tieu thi tu chon quai gan nhat
                }
                if (!this.hasAttackTarget()) {
                  GameUI.getInstance().addFrightInformation(STRING_SELECT_TARGET);
                  break label169;
                }
                if (!this.judgeUseSkill(so.bytAtkDistance)) {
                  Macro.blnDistanceFar = true;
                  ME.bytSelectPos = new byte[] {
                    Param.getInstance().oSelectRole.bytTileX,
                    Param.getInstance().oSelectRole.bytTileY
                  };
                  ME.bytSelectPosArea = so.bytAtkDistance;
                  ME.intSelectSkillNum = _num;
                  break label169;
                }
                if (!this.checkAttack(Param.getInstance().oSelectRole.bytTileX, Param.getInstance().oSelectRole.bytTileY, Param.getInstance().oSelectRole.bytPicSize)) {
                  GameUI.getInstance().addFrightInformation(STRING_IMPEDE_TARGET);
                  break label169;
                }
              } else if (so.bytUserType == 2) {
                if (Param.getInstance().intSelectId > 0 && Param.getInstance().bytSelectType == 2 && !Param.getInstance().oSelectRole.blnIsAttack && Param.getInstance().oSelectRole.bytCountry == super.bytCountry) {
                  if (!this.judgeUseSkill(so.bytAtkDistance)) {
                    GameUI.getInstance().addFrightInformation(STRING_DISTANCE_FAR);
                    Macro.blnDistanceFar = true;
                    ME.bytSelectPos = new byte[] {
                      Param.getInstance().oSelectRole.bytTileX,
                      Param.getInstance().oSelectRole.bytTileY
                    };
                    ME.bytSelectPosArea = so.bytAtkDistance;
                    ME.intSelectSkillNum = _num;
                    break label169;
                  }
                  if (!this.checkAttack(Param.getInstance().oSelectRole.bytTileX, Param.getInstance().oSelectRole.bytTileY, Param.getInstance().oSelectRole.bytPicSize)) {
                    GameUI.getInstance().addFrightInformation(STRING_IMPEDE_TARGET);
                    break label169;
                  }
                } else {
                  super.intSkillTargetID = super.intUserId;
                  super.bytSkillTargetType = 2;
                }
              } else if (so.bytUserType == 3) {
                if (Param.getInstance().intSelectId <= 0 || Param.getInstance().bytSelectType != 2 || Param.getInstance().oSelectRole.bytCountry != super.bytCountry || Param.getInstance().oSelectRole.bytState != 5) {
                  GameUI.getInstance().addFrightInformation(STRING_SELECT_TARGET);
                  break label169;
                }
                if (!this.judgeUseSkill(so.bytAtkDistance)) {
                  Macro.blnDistanceFar = true;
                  ME.bytSelectPos = new byte[] {
                    Param.getInstance().oSelectRole.bytTileX,
                    Param.getInstance().oSelectRole.bytTileY
                  };
                  ME.bytSelectPosArea = so.bytAtkDistance;
                  ME.intSelectSkillNum = _num;
                  break label169;
                }
                if (!this.checkAttack(Param.getInstance().oSelectRole.bytTileX, Param.getInstance().oSelectRole.bytTileY, Param.getInstance().oSelectRole.bytPicSize)) {
                  GameUI.getInstance().addFrightInformation(STRING_IMPEDE_TARGET);
                  break label169;
                }
              }
            } else {
              this.sendMoveTask();
              super.intSkillTargetID = super.intUserId;
              super.bytSkillTargetType = 2;
            }
            byte _d = super.bytDirection;
            if (super.intSkillTargetID == 0 && Param.getInstance().oSelectRole != null) {
              super.intSkillTargetID = Param.getInstance().oSelectRole.intUserId;
              super.bytSkillTargetType = Param.getInstance().oSelectRole.bytType;
              if (so.bytSelect == 1) {
                _d = GameUI.getInstance().getDirection(super.bytTileX, super.bytTileY, super.bytPicSize, Param.getInstance().oSelectRole.bytTileX, Param.getInstance().oSelectRole.bytTileY, Param.getInstance().oSelectRole.bytPicSize);
              }
            }
            this.intNextSkillNum = _num;
            this.pushTask((byte) 4, _d);
            return true;
          }
          this.cleanMagic();
          if (Macro.blnDistanceFar) {
            Macro.blnDistanceFar = false;
            if (ME.bytSelectPos != null) {
              Macro.blnDistanceFarAStar = true;
              GameUI.getInstance().setAStar(ME.bytSelectPos[0], ME.bytSelectPos[1]);
              ME.bytSelectPos = null;
            }
          }
          return false;
        }
      }
    } else {
      GameUI.getInstance().addFrightInformation(STRING_MAGIC);
      return false;
    }
  }

  public void cleanMagic() {
    this.intSkillNum = -1;
    this.intNextSkillNum = -1;
    super.intSkillTargetID = 0;
    super.bytSkillTargetType = 0;
    this.shtMagicTime = 0;
    super.shtSendSkillTime = 0;
    super.curSkillObj = null;
    super.bytFrameIndex = 0;
    super.bytFrameMax = 0;
    this.resetRolePartUpdate(true);
    super.blnUseSpellAction = false;
    super.blnKeepMagic = false;
    super.curSkillObj = null;
    super.cleanMagic();
  }

  private boolean judgeUseSkill(byte _size) {
    if (Param.getInstance().oSelectRole != null) {
      return this.checkArea(Param.getInstance().oSelectRole.bytTileX, Param.getInstance().oSelectRole.bytTileY, _size, Param.getInstance().oSelectRole.bytPicSize);
    } else {
      return true;
    }
  }

  public void setSelectRole(ORole _o) {
    if (!super.blnStall && _o != null) {
      if (Rms.blnShowRole || _o.bytType != 2) {
        this.blnAttackTimeFlag = false;
        this.blnAttackFlag = false;
        GameUI.getInstance().bytMeSelLevel = GameUI.getInstance().getBytes(_o.shtLevel);
        Param.getInstance().intSelectId = _o.intUserId;
        Param.getInstance().oSelectRole = _o;
        Param.getInstance().oSelectNpc = null;
        Param.getInstance().bSelectBox = null;
        Param.getInstance().bSelectTask = null;
        Param.getInstance().bytSelectType = _o.bytType;
        GameUI.getInstance().setButton();
      }
    }
  }

  /**
   * Doi muc tieu (nut tren dien thoai): moi lan cham chon doi tuong ke tiep quanh nhan vat, gan truoc xa sau.
   * Thu tu: quai, roi NPC, roi nguoi choi; trong moi nhom theo khoang cach. Het vong thi quay lai dau.
   */
  public void cycleTarget() {
    if (super.blnStall) return;
    final int RANGE = 24;   // o (tile), xap xi mot man hinh
    int mx = super.bytTileX & 0xFF, my = super.bytTileY & 0xFF;
    java.util.Vector cand = new java.util.Vector();
    java.util.Vector keys = new java.util.Vector();
    Param p = Param.getInstance();
    if (p.htRoleMonster != null) {
      for (Enumeration e = p.htRoleMonster.elements(); e.hasMoreElements();) {
        ORMonster o = (ORMonster) e.nextElement();
        if (o.bytConceal == 2 || o.bytState == 5) continue;
        addTarget(cand, keys, o, 0, (o.bytTileX & 0xFF) - mx, (o.bytTileY & 0xFF) - my, RANGE);
      }
    }
    if (p.htRoleNPC != null) {
      for (Enumeration e = p.htRoleNPC.elements(); e.hasMoreElements();) {
        ONpc o = (ONpc) e.nextElement();
        addTarget(cand, keys, o, 1, (o.bytTileX & 0xFF) - mx, (o.bytTileY & 0xFF) - my, RANGE);
      }
    }
    if (Rms.blnShowRole && p.htRolePlayer != null) {
      for (Enumeration e = p.htRolePlayer.elements(); e.hasMoreElements();) {
        ORPlayer o = (ORPlayer) e.nextElement();
        if (o.intUserId == super.intUserId || o.bytConceal == 2) continue;
        addTarget(cand, keys, o, 2, (o.bytTileX & 0xFF) - mx, (o.bytTileY & 0xFF) - my, RANGE);
      }
    }
    if (cand.isEmpty()) return;
    int cur = -1;
    for (int i = 0; i < cand.size(); i++) {
      Object o = cand.elementAt(i);
      int id = o instanceof ONpc ? ((ONpc) o).intUserId : ((ORole) o).intUserId;
      if (id == p.intSelectId && (o instanceof ONpc ? p.oSelectNpc == o : p.oSelectRole == o)) { cur = i; break; }
    }
    Object next = cand.elementAt((cur + 1) % cand.size());
    if (next instanceof ONpc) this.setSelectRole((ONpc) next);
    else this.setSelectRole((ORole) next);
    this.pointFrame = true;
  }

  public boolean hasAttackTarget() {
    Param p = Param.getInstance();
    return p.intSelectId > 0 && (p.bytSelectType == 2 || p.bytSelectType == 3) && p.oSelectRole != null
        && p.oSelectRole.blnIsAttack && p.oSelectRole.bytState != 5;
  }

  /** Chon quai gan nhat dang thay tren man hinh (cho ky nang danh khi chua chon muc tieu). */
  /** AUTO: quai khong toi duoc (bi chan / ket) thi bo qua khi tu chon. */
  public static int autoSkipId = -1;

  /** AUTO: dung yen ban/danh trung muc tieu dang chon khong (khong bi vat can chan tam nhin). */
  public boolean autoCanHit() {
    ORole t = Param.getInstance().oSelectRole;
    return t != null && this.checkAttack(t.bytTileX, t.bytTileY, t.bytPicSize);
  }

  public void autoTargetMonster() {
    if (super.blnStall) return;
    Param p = Param.getInstance();
    if (p.htRoleMonster == null) return;
    int mx = super.bytTileX & 0xFF, my = super.bytTileY & 0xFF;
    java.util.Vector cand = new java.util.Vector();
    java.util.Vector keys = new java.util.Vector();
    for (Enumeration e = p.htRoleMonster.elements(); e.hasMoreElements();) {
      ORMonster o = (ORMonster) e.nextElement();
      if (o.bytConceal == 2 || o.bytState == 5 || !o.blnIsAttack || o.intUserId == autoSkipId) continue;
      addTarget(cand, keys, o, 0, (o.bytTileX & 0xFF) - mx, (o.bytTileY & 0xFF) - my, 24);
    }
    if (cand.isEmpty()) return;
    Object pick = cand.elementAt(0);
    if (face.GameUI.autoFight) {
      // AUTO: uu tien con gan nhat khong bi cay / vat can che (danh duoc ngay)
      for (int i = 0; i < cand.size(); i++) {
        ORole o = (ORole) cand.elementAt(i);
        if (this.checkAttack(o.bytTileX, o.bytTileY, o.bytPicSize)) { pick = o; break; }
      }
    }
    this.setSelectRole((ORole) pick);
    this.pointFrame = true;
  }

  /** Them vao danh sach da sap: nhom truoc, khoang cach sau. */
  private static void addTarget(java.util.Vector cand, java.util.Vector keys, Object o, int group, int dx, int dy, int range) {
    if (dx < -range || dx > range || dy < -range || dy > range) return;
    // chi lay doi tuong dang thay tren man hinh (tranh chon quai ngoai tam nhin)
    ORole r = (ORole) o;
    int sx = r.shtJudgeX - Param.getInstance().CAMERAX, sy = r.shtJudgeY - Param.getInstance().CAMERAY;
    Map m = Map.getInstance();
    if (sx < 0 || sx > m.shtMapImgWidth || sy < 0 || sy > m.shtMapImgHeight + 16) return;
    int key = group * 100000 + dx * dx + dy * dy;
    int i = 0;
    while (i < keys.size() && ((Integer) keys.elementAt(i)).intValue() <= key) i++;
    keys.insertElementAt(new Integer(key), i);
    cand.insertElementAt(o, i);
  }

  public void setSelectBox(Box _o) {
    if (!super.blnStall && _o != null) {
      Param.getInstance().intSelectId = _o.intUserId;
      Param.getInstance().bSelectBox = _o;
      Param.getInstance().oSelectRole = null;
      Param.getInstance().oSelectNpc = null;
      Param.getInstance().bSelectTask = null;
      Param.getInstance().bytSelectType = 4;
      GameUI.getInstance().setButton();
    }
  }

  public void setSelectTask(Task _t) {
    if (!super.blnStall && _t != null) {
      Param.getInstance().intSelectId = _t.intUserId;
      Param.getInstance().bSelectTask = _t;
      Param.getInstance().bSelectBox = null;
      Param.getInstance().oSelectRole = null;
      Param.getInstance().oSelectNpc = null;
      Param.getInstance().bytSelectType = 5;
      GameUI.getInstance().setButton();
    }
  }

  public void setSelectRole(ONpc _o) {
    if (!super.blnStall && _o != null) {
      Param.getInstance().intSelectId = _o.intUserId;
      Param.getInstance().oSelectNpc = _o;
      Param.getInstance().bSelectBox = null;
      Param.getInstance().oSelectRole = null;
      Param.getInstance().bSelectTask = null;
      Param.getInstance().bytSelectType = 1;
      GameUI.getInstance().setButton();
    }
  }

  public void delSelsectRole() {
    if (DCanvas.getInstance().UHandle != null) {
      if (Param.getInstance().bytSelectType == 2 && HandleUI.getInstance().bytState == -1) {
        GameControl.getInstance().delUIbase(5);
        GameControl.getInstance().delUIbase(8);
      } else if (Param.getInstance().bytSelectType == 4 && HandleUI.getInstance().bytState == -2) {
        GameControl.getInstance().delUIbase(5);
        GameControl.getInstance().delUIbase(8);
      }
    }
    Param.getInstance().intSelectId = -1;
    Param.getInstance().bytSelectType = 0;
    Param.getInstance().bSelectBox = null;
    Param.getInstance().oSelectNpc = null;
    Param.getInstance().oSelectRole = null;
    Param.getInstance().bSelectTask = null;
    GameUI.getInstance().bytMeSelLevel = null;
    this.blnAttackFlag = false;
    this.blnAttackTimeFlag = false;
    this.shtSelectNum = 0;
    this.shtFirstSelectNum = 0;
    this.bytSelectType = 0;
    this.bytFirstSelectPlayer = 0;
    this.bytFirstSelectMonster = 0;
    this.bytFirstSelectBox = 0;
    GameUI.getInstance();
    GameUI.lastSelectTargetIndex = -1;
    GameUI.getInstance().setButton();
  }

  public boolean find_Role(byte _x, byte _y, boolean _checktype, boolean positionCheck, byte _countryType) {
    this.bytSelectPos = null;
    this.bytSelectPosArea = 0;
    if (this.findPlayer(_x, _y, _checktype, positionCheck, this.bytFirstSelectPlayer, _countryType)) {++this.bytFirstSelectPlayer;
      return true;
    } else if (this.findNpc(_y, _x, _checktype, positionCheck, _countryType)) {
      return true;
    } else if (this.findMonster(_x, _y, _checktype, positionCheck, this.bytFirstSelectMonster, _countryType)) {++this.bytFirstSelectMonster;
      return true;
    } else if (this.findBox(_x, _y, _checktype, positionCheck, this.bytFirstSelectBox, _countryType)) {++this.bytFirstSelectBox;
      return true;
    } else if (this.findTask(_x, _y, _checktype, positionCheck, this.bytFirstSelectBox, _countryType)) {++this.bytFirstSelectBox;
      return true;
    } else {
      return false;
    }
  }

  private boolean findPlayer(int _x, int _y, boolean _type, boolean positionCheck, byte _s, byte _countryType) {
    if (!Rms.blnShowRole) {
      return false;
    } else if (Param.getInstance().htRolePlayer != null && !Param.getInstance().htRolePlayer.isEmpty() && Param.getInstance().htRolePlayer != null) {
      Enumeration e = Param.getInstance().htRolePlayer.elements();
      int id;
      do {
        ORPlayer _o;
        do {
          do {
            do {
              do {
                if (!e.hasMoreElements()) {
                  return false;
                }
                _o = (ORPlayer) e.nextElement();
                id = _o.intUserId;
              } while ( id == super . intUserId );
            } while ( _o . bytConceal == 2 );
          } while (! this . checkCordination ( _x , _y , _o . bytTileX , _o . bytTileY , _o . bytPicSize , _o . shtImgWidth , _o . shtImgHeight , _type , positionCheck ));
        } while ( _countryType != 0 && ( _countryType != 1 || ! _o . blnCountry ) && (_countryType != 2 || _o.blnCountry));
        if (Param.getInstance().bytSelectType != 2 || id != Param.getInstance().intSelectId) {
          this.setSelectRole((ORole) _o);
          this.pointFrame = true;
          return true;
        }
      } while (! _type || Param . getInstance ().bytSelectType != 2 || id != Param.getInstance().intSelectId);
      this.pointFrame = true;
      ME.doLeftKey();
      return true;
    } else {
      return false;
    }
  }

  private boolean findNpc(int _y, int _x, boolean _type, boolean positionCheck, byte _countryType) {
    if (Param.getInstance().htRoleNPC != null && !Param.getInstance().htRoleNPC.isEmpty()) {
      Enumeration e = Param.getInstance().htRoleNPC.elements();
      while (e.hasMoreElements()) {
        ONpc _o = (ONpc) e.nextElement();
        int _id = _o.intUserId;
        if (this.checkCordination(_x, _y, _o.bytTileX, _o.bytTileY, _o.bytPicSize, _o.shtImgWidth, _o.shtImgHeight, _type, positionCheck) && (_countryType == 0 || _countryType == 2 && !_o.blnCountry || _countryType == 3)) {
          if (Param.getInstance().bytSelectType == 1 && _id == Param.getInstance().intSelectId) {
            if (_type && Param.getInstance().bytSelectType == 1 && _id == Param.getInstance().intSelectId) {
              this.pointFrame = true;
              if (this.checkArea(_o, (byte) 4)) {
                ME.doLeftKey();
                return true;
              } else {
                this.bytSelectPos = new byte[] {
                  Param.getInstance().oSelectNpc.bytTileX,
                  Param.getInstance().oSelectNpc.bytTileY
                };
                ME.bytSelectPosArea = 4;
                return true;
              }
            } else {
              return false;
            }
          } else {
            this.setSelectRole(_o);
            this.pointFrame = true;
            return true;
          }
        }
      }
    }
    return false;
  }

  private boolean findBox(int _x, int _y, boolean _type, boolean positionCheck, byte _s, byte _countryType) {
    if (Param.getInstance().htBox != null && !Param.getInstance().htBox.isEmpty()) {
      Enumeration e = Param.getInstance().htBox.elements();
      Box _o;
      int _id;
      do {
        do {
          do {
            do {
              if (!e.hasMoreElements()) {
                return false;
              }
              _o = (Box) e.nextElement();
              _id = _o.intUserId;
            } while (! this . checkCordination ( _x , _y , _o . bytTileX , _o . bytTileY , _o . bytPicSize , _o . shtImgWidth , _o . shtImgHeight , _type , positionCheck ));
          } while (! _o . blnShine );
        } while ( _countryType == 2 );
        if (Param.getInstance().bytSelectType != 4 || _id != Param.getInstance().intSelectId) {
          this.setSelectBox(_o);
          this.pointFrame = true;
          return true;
        }
      } while (! _type || Param . getInstance ().bytSelectType != 4 || _id != Param.getInstance().intSelectId);
      this.pointFrame = true;
      if (this.checkArea(_o, (byte) 4)) {
        ME.doLeftKey();
        return true;
      } else {
        this.bytSelectPos = new byte[] {
          Param.getInstance().bSelectBox.bytTileX,
          Param.getInstance().bSelectBox.bytTileY
        };
        ME.bytSelectPosArea = 4;
        return true;
      }
    } else {
      return false;
    }
  }

  private boolean findTask(int _x, int _y, boolean _type, boolean positionCheck, byte _s, byte _countryType) {
    if (Param.getInstance().htTask != null && !Param.getInstance().htTask.isEmpty()) {
      Enumeration e = Param.getInstance().htTask.elements();
      Task _t;
      int _id;
      do {
        do {
          do {
            do {
              if (!e.hasMoreElements()) {
                return false;
              }
              _t = (Task) e.nextElement();
              _id = _t.intUserId;
            } while (! this . checkCordination ( _x , _y , _t . bytTileX , _t . bytTileY , _t . bytPicSize , _t . shtImgWidth , _t . shtImgHeight , _type , positionCheck ));
          } while (! _t . blnShine );
        } while ( _countryType == 2 );
        if (Param.getInstance().bytSelectType != 5 || _id != Param.getInstance().intSelectId) {
          this.setSelectTask(_t);
          this.pointFrame = true;
          return true;
        }
      } while (! _type || Param . getInstance ().bytSelectType != 5 || _id != Param.getInstance().intSelectId);
      this.pointFrame = true;
      if (this.checkArea(_t, (byte) 4)) {
        ME.doLeftKey();
        return true;
      } else {
        this.bytSelectPos = new byte[] {
          Param.getInstance().bSelectTask.bytTileX,
          Param.getInstance().bSelectTask.bytTileY
        };
        ME.bytSelectPosArea = 4;
        return true;
      }
    } else {
      return false;
    }
  }

  private boolean findMonster(int _x, int _y, boolean _type, boolean positionCheck, byte _s, byte _countryType) {
    if (Param.getInstance().htRoleMonster != null && !Param.getInstance().htRoleMonster.isEmpty()) {
      Enumeration e = Param.getInstance().htRoleMonster.elements();
      while (true) {
        ORMonster _o;
        int _id;
        do {
          do {
            do {
              do {
                if (!e.hasMoreElements()) {
                  return false;
                }
                _o = (ORMonster) e.nextElement();
                _id = _o.intUserId;
              } while ( _o . bytConceal == 2 );
            } while ( _o . bytState == 5 );
          } while (! this . checkCordination ( _x , _y + 4 , _o . bytTileX , ( byte )(_o.bytTileY + 4), _o.bytPicSize, _o.shtImgWidth, _o.shtImgHeight, _type, positionCheck));
        } while ( _countryType != 0 && ( _countryType != 2 || _o . blnCountry ) && (_countryType != 1 || !_o.blnCountry));
        if (Param.getInstance().bytSelectType != 3 || _id != Param.getInstance().intSelectId) {
          this.setSelectRole((ORole) _o);
          this.pointFrame = true;
          return true;
        }
        if (_type && Param.getInstance().bytSelectType == 3 && _id == Param.getInstance().intSelectId) {
          this.pointFrame = true;
          ME.doLeftKey();
          if (!this.doAttack()) {
            this.bytSelectPos = new byte[] {
              Param.getInstance().oSelectRole.bytTileX,
              Param.getInstance().oSelectRole.bytTileY
            };
            ME.bytSelectPosArea = this.bytAtkDistance;
            return true;
          }
        }
      }
    } else {
      return false;
    }
  }

  private boolean checkCordination(int _x, int _y, byte bytTileX, byte bytTileY, byte picSize, short shtImgWidth, short shtImgHeight, boolean _type, boolean positionCheck) {
    if (_type) {
      if (_x * 16 >= bytTileX * 16 - shtImgWidth / 2 && _x * 16 <= bytTileX * 16 + shtImgWidth / 2 && _y <= bytTileY && _y * 16 >= bytTileY * 16 - shtImgHeight) {
        return true;
      }
    } else if (positionCheck) {
      if (_x == bytTileX && _y == bytTileY) {
        return true;
      }
    } else if (_x >= bytTileX - ORole.transPicSize(picSize) / 2 - 1 && _x <= bytTileX + ORole.transPicSize(picSize) / 2 + 1 && _y >= bytTileY - ORole.transPicSize(picSize) / 2 - 1 && _y <= bytTileY + ORole.transPicSize(picSize) / 2 + 1) {
      return true;
    }
    return false;
  }

  private boolean checkAttack(byte _tox, byte _toy, byte _size) {
    boolean type = true;
    byte k = 0;
    byte s_x;
    byte s_y;
    byte _num;
    byte i;
    byte _tempx;
    byte _tempy;
    while (true) {
      if (k >= _size) {
        return false;
      }
      type = true;
      s_x = super.bytTileX;
      s_y = super.bytTileY;
      byte e_x = (byte)(_tox + k);
      byte m_x = (byte)((e_x - s_x) / 2);
      byte m_x_t = (byte)((e_x - s_x) % 2);
      byte m_y = (byte)((_toy - s_y) / 2);
      byte m_y_t = (byte)((_toy - s_y) % 2);
      byte max_step = (byte) Math.abs(Math.abs(m_x) >= Math.abs(m_y) ? m_x: m_y);
      m_x += s_x;
      m_y += s_y;
      _num = max_step;
      this.bytsAttackStep = new byte[max_step];
      for (i = 0; i < max_step; ++i) {
        _tempx = 0;
        _tempy = 0;
        if (s_x > m_x) {
          _tempx = -1;
        } else if (s_x < m_x) {
          _tempx = 1;
        }
        if (s_y > m_y) {
          _tempy = -1;
        } else if (s_y < m_y) {
          _tempy = 1;
        }
        if (!this.checkD(s_x, s_y, _tempx, _tempy)) {
          type = false;
          break;
        }
        s_x += _tempx;
        s_y += _tempy;
        this.addstep((byte)(max_step - i - 1), _tempx, _tempy);
      }
      if (type) {
        if (m_x_t == 0 && m_y_t == 0) {
          break;
        }
        if (this.checkD(s_x, s_y, m_x_t, m_y_t)) {
          s_x += m_x_t;
          s_y += m_y_t;
          break;
        }
      }++k;
    }
    for (i = 0; i < _num; ++i) {
      _tempx = 0;
      _tempy = 0;
      if (this.bytsAttackStep[i] == 0) {
        _tempy = -1;
      } else if (this.bytsAttackStep[i] == 1) {
        _tempx = 1;
        _tempy = -1;
      } else if (this.bytsAttackStep[i] == 2) {
        _tempx = 1;
      } else if (this.bytsAttackStep[i] == 3) {
        _tempx = 1;
        _tempy = 1;
      } else if (this.bytsAttackStep[i] == 4) {
        _tempy = 1;
      } else if (this.bytsAttackStep[i] == 5) {
        _tempx = -1;
        _tempy = 1;
      } else if (this.bytsAttackStep[i] == 6) {
        _tempx = -1;
      } else if (this.bytsAttackStep[i] == 7) {
        _tempx = -1;
        _tempy = -1;
      }
      if (!this.checkD(s_x, s_y, _tempx, _tempy)) {
        type = false;
      }
      if (type) {
        s_x += _tempx;
        s_y += _tempy;
      }
    }
    return true;
  }

  private void addstep(byte _num, byte _tempx, byte _tempy) {
    if (_tempx == 0) {
      if (_tempy == 1) {
        this.bytsAttackStep[_num] = 4;
      } else if (_tempy == -1) {
        this.bytsAttackStep[_num] = 0;
      }
    } else if (_tempx == 1) {
      if (_tempy == 1) {
        this.bytsAttackStep[_num] = 3;
      } else if (_tempy == -1) {
        this.bytsAttackStep[_num] = 1;
      } else if (_tempy == 0) {
        this.bytsAttackStep[_num] = 2;
      }
    } else if (_tempx == -1) {
      if (_tempy == 1) {
        this.bytsAttackStep[_num] = 5;
      } else if (_tempy == -1) {
        this.bytsAttackStep[_num] = 7;
      } else if (_tempy == 0) {
        this.bytsAttackStep[_num] = 6;
      }
    }
  }

  private boolean checkD(byte _x, byte _y, byte _tempx, byte _tempy) {
    boolean _xok = true;
    boolean _yok = true;
    if (_tempx != 0) {
      if (!Map.getInstance().checkIsPass(_x + _tempx, _y)) {
        _xok = false;
      }
    } else {
      _xok = false;
    }
    if (_tempy != 0) {
      if (!Map.getInstance().checkIsPass(_x, _y + _tempy)) {
        _yok = false;
      }
    } else {
      _yok = false;
    }
    if (!_xok && !_yok) {
      return false;
    } else {
      return _tempx == 0 || _tempy == 0 || Map.getInstance().checkIsPass(_x + _tempx, _y + _tempy);
    }
  }

  public boolean checkArea(ORole role, byte area) {
    return this.checkArea(role.bytTileX, role.bytTileY, area, ORole.transPicSize(role.bytPicSize));
  }

  public boolean checkArea(byte _tox, byte _toy, byte _area, byte _size) {
    if (_area == 0) {
      return true;
    } else {
      byte s_x = super.bytTileX;
      byte s_y = super.bytTileY;
      return Common.pow(s_x - _tox, 2) + Common.pow(s_y - _toy, 2) <= Common.pow(_area + _size / 2, 2);
    }
  }

  private byte judgeAttack() {
    byte _re = 0;
    if (Param.getInstance().intSelectId > 0 && (Param.getInstance().bytSelectType == 2 || Param.getInstance().bytSelectType == 3)) {
      if (!Param.getInstance().oSelectRole.blnIsAttack) {
        return 5;
      } else if (!this.checkArea(Param.getInstance().oSelectRole.bytTileX, Param.getInstance().oSelectRole.bytTileY, this.bytAtkDistance, Param.getInstance().oSelectRole.bytPicSize)) {
        return 1;
      } else if (!this.checkAttack(Param.getInstance().oSelectRole.bytTileX, Param.getInstance().oSelectRole.bytTileY, Param.getInstance().oSelectRole.bytPicSize)) {
        return 2;
      } else {
        this.bytsAttackStep = null;
        return _re;
      }
    } else {
      return 5;
    }
  }

  public boolean doAttack() {
    if (Param.getInstance().oSelectRole != null && this.shtImmobilityTime <= 0 && Param.getInstance().oSelectRole.bytState != 5) {
      byte _type = this.judgeAttack();
      if (_type == 0) {
        // PetObject.blnFight = true;
        this.shtSendAttackTime = 500;
        byte d = GameUI.getInstance().getDirection(super.bytTileX, super.bytTileY, super.bytPicSize, Param.getInstance().oSelectRole.bytTileX, Param.getInstance().oSelectRole.bytTileY, Param.getInstance().oSelectRole.bytPicSize);
        this.pushTask((byte) 2, d);
        this.shtImmobilityTime = this.shtImmobilityTimeMax;

        // Tran Thu chien dau (an thit truong thanh, shtType 2) danh cung chu; server tu tinh sat thuong va thoi gian hoi
        if (PET_ATTACK && this.isPetDoAttack() && super.playerFollowPet.shtType == 2) {
          super.playerFollowPet.pushTask((byte) 2, d);
          NetSend.getInstance().sendPetAttack(super.playerFollowPet.intUserId, Param.getInstance().oSelectRole.bytType, Param.getInstance().oSelectRole.intUserId);
        }
        return true;
      }
      if (_type == 1) {
        Macro.blnDistanceFar = true;
        ME.bytSelectPos = new byte[] {
          Param.getInstance().oSelectRole.bytTileX,
          Param.getInstance().oSelectRole.bytTileY
        };
        ME.bytSelectPosArea = this.bytAtkDistance;
        return false;
      }
      if (_type == 2) {
        GameUI.getInstance().addFrightInformation(STRING_IMPEDE_TARGET);
        return false;
      }
      if (_type == 3) {
        GameUI.getInstance().addFrightInformation(STRING_IS_RIDING);
        return false;
      }
      if (_type == 4) {
        GameUI.getInstance().addFrightInformation(STRING_NO_WEAPON_ATTACK);
        return false;
      }
      if (_type == 5) {
        GameUI.getInstance().addFrightInformation(STRING_SELECT_TARGET);
        return false;
      }
    }
    return false;
  }

  public SkillObject PetUseSkill() {
    if (super.playerFollowPet != null && Param.getInstance().htPetSkillList != null) {
      Vector petSkill = (Vector) Param.getInstance().htPetSkillList.get(new Integer(super.playerFollowPet.intUserId));
      if (petSkill != null && petSkill.size() > 0) {
        int randomSkill = Common.getRandom(0, petSkill.size());
        return (SkillObject) petSkill.elementAt(randomSkill);
      }
    }
    return null;
  }

  /** Tran Thu danh cung chu: dang tat (Rubi tu phat trien them) */
  static final boolean PET_ATTACK = false;

  public boolean isPetDoAttack() {
    return super.playerFollowPet != null;
  }

  public void resetMe() {
    this.shtSendMoveDTime = 0;
    this.vMoveTask.removeAllElements();
    this.cleanTask();
    if (super.bytState != 0 || super.bytState != 5) {
      this.setStand(super.bytDirection);
    }
    super.vecNextSkill.clear();
    super.intsDamageData = null;
    super.intsDamageType = null;
    super.intsCureData = null;
    super.bytCureDataIndex = -1;
    super.bytMpDataIndex = -1;
    super.bytIntensify = -1;
    this.bytWeaponMusic = -1;
    super.itsf = null;
    this.delSelsectRole();
    super.playerFollowPet = null;
  }

  public void drawEffect(Graphics g, short _tx, short _ty) {
    int _x;
    int _m;
    int i;
    short _icon;
    Image iconImage;
    if (super.intsBuff != null) {
      _x = _tx;
      g.setColor(10309913);
      for (i = 0; i < super.strsBuff.length; ++i) {
        if ((super.intsBuff[i][1] > 5000 || super.intsBuff[i][1] / 300 % 3 < 2) && super.intsBuff[i][3] != 0) {
          _icon = (short) super.intsBuff[i][2];
          iconImage = GameUI.getInstance().getStateIcon(_icon);
          if (iconImage != null) {
            DrawBase.drawImage(iconImage, _x, _ty, 20);
          }
          if (super.intsBuff[i][1] != 0) {
            _m = super.intsBuff[i][1] * 8 / super.intsBuff[i][3];
            g.drawRGB(Param.getInstance().intsBuffColor, 0, 8, _x, _ty, 8, 8 - _m, true);
          }
          g.drawRect(_x - 1, _ty - 1, 9, 9);
        }
        _x += 9;
      }
    }
    if (super.intsDeBuff != null) {
      _ty = (short)(_ty + 9);
      _x = _tx;
      g.setColor(10309913);
      for (i = 0; i < super.strsDeBuff.length; ++i) {
        if ((super.intsDeBuff[i][1] > 5000 || super.intsDeBuff[i][1] / 300 % 3 < 2) && super.intsDeBuff[i][3] != 0) {
          _icon = (short) super.intsDeBuff[i][2];
          iconImage = GameUI.getInstance().getStateIcon(_icon);
          DrawBase.drawImage(iconImage, _x, _ty, 20);
          if (super.intsDeBuff[i][1] != 0) {
            _m = super.intsDeBuff[i][1] * 8 / super.intsDeBuff[i][3];
            g.drawRGB(Param.getInstance().intsBuffColor, 0, 8, _x, _ty, 8, 8 - _m, true);
          }
          g.drawRect(_x - 1, _ty - 1, 9, 9);
        }
        _x += 9;
      }
    }
  }

  public void drawDamageData(Graphics g) {
    int _drawx = super.shtJudgeX + super.shtDrawNameX - Param.getInstance().CAMERAX;
    int _drawy = super.shtJudgeY + super.shtDrawNameY - Param.getInstance().CAMERAY;
    this.drawFightValue(g, _drawx, _drawy);
  }

  public void drawCureData(Graphics g) {
    int _drawx = super.shtJudgeX + super.shtDrawNameX - Param.getInstance().CAMERAX + 14;
    int _drawy = super.shtJudgeY + super.shtDrawNameY - Param.getInstance().CAMERAY - 10;
    this.drawAddValue(g, _drawx, _drawy);
  }

  public void drawaddValue(Graphics g) {
    int _drawx = super.shtJudgeX + super.shtDrawNameX - Param.getInstance().CAMERAX + 14;
    int _drawy = super.shtJudgeY + super.shtDrawNameY - Param.getInstance().CAMERAY - 10;
    this.drawAddValueMp(g, _drawx, _drawy);
  }

  public void setStandPlayer() {
    this.setStand(super.bytDirection);
    if (this.playerFollowPet != null) {
      super.playerFollowPet.forceSetStand();
    }

  }

  public void setTile(byte _x, byte _y) {
    super.bytTileX = _x;
    super.bytTileY = _y;
    super.shtJudgeX = this.getJudgeX();
    super.shtJudgeY = this.getJudgeY();
    byte _d = Map.getInstance().getDirection(super.bytTileX, super.bytTileY);
    if (_d != 0) {
      super.bytDirection = _d;
    }
    if (super.bytState == 0) {
      this.setStand(super.bytDirection);
    }

    if (super.playerFollowPet != null) {
      /*
             *   super.delPet();
             super.playerFollowPet = new PetObject();
             //
             short _petPicID = 0;
             short _petAnuId = 0;
             int _petID = 0;
             short _petType = 0;
             if (super.playerFollowPet != null) {
             _petID = super.playerFollowPet.intUserId;
             _petPicID = super.playerFollowPet.shtPicId;
             _petAnuId = super.playerFollowPet.shtAnuId;
             _petType = super.playerFollowPet.shtType;
             }
             //
             super.playerFollowPet.setPetPic(_petID, _petPicID, _petAnuId, super.intUserId, _petType);
             super.playerFollowPet.newPet(super.bytTileX, super.bytTileY);
             */
      super.playerFollowPet.newPet(super.bytTileX, super.bytTileY);
      GameUI.getInstance().addObject(super.playerFollowPet);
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
    if (!super.blnStall) {
      if (super.strConsortia != null && !super.strConsortia.equals("")) {
        StringManager.drawMarginateString2(g, 0, IDefines.FACTION_NAME_COLOUR[0], "<" + super.strConsortia + "> " + super.societyName, super.shtJudgeX + super.shtDrawNameX - Param.getInstance().CAMERAX, super.shtJudgeY + super.shtDrawNameY - Param.getInstance().CAMERAY - _roleHpNameHeight - Macro.FONTHEIGHT, 33);
      }
      if (_type == 4) {
        GameUI.getInstance().drawHP(g, super.shtJudgeX + super.shtDrawNameX - Param.getInstance().CAMERAX, super.shtJudgeY + super.shtDrawNameY - Param.getInstance().CAMERAY - _roleHpNameHeight, super.intHP, super.intHPMax, 516456, 429586);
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
        StringManager.drawMarginateString2(g, 0, 15326509, super.strDrawName + super.strDebugInfo, super.shtJudgeX + super.shtDrawNameX - Param.getInstance().CAMERAX, super.shtJudgeY + super.shtDrawNameY - Param.getInstance().CAMERAY - _roleHpNameHeight, 33);
        // StringManager.drawShadowWord(g, super.strDrawName + super.strDebugInfo, super.shtJudgeX + super.shtDrawNameX - Param.getInstance().CAMERAX, super.shtJudgeY + super.shtDrawNameY - Param.getInstance().CAMERAY - _roleHpNameHeight, 15326509, 7290894, 33);
      }
    } else if (_type % 2 == 0) {
      super.drawStallInfo(g, super.strStallInfo, 15326509);
    } else {
      super.drawStallInfo(g, super.strNickName, 16777215);
    }
  }

  public void setStall(String _str) {
    this.delSelsectRole();
    super.setStall(_str);
    GameUI.getInstance().setButton();
  }

  public void setOccupation(byte OccupationId) {
    if (OccupationId > 7) {
      this.bytOccupationLater = OccupationId;
    } else {
      this.bytOccupationBefore = OccupationId;
    }
  }
}