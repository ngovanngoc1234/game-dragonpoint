package model;

import base.Macro;
import base.Param;
import face.GameUI;
import java.util.Vector;
import javax.microedition.lcdui.Graphics;
import means.AStar;
import means.DebugFrame;
import means.ImageManager;
import means.StringManager;

public class PetObject extends ORole {

  public short shtType;
  public boolean blnIsActivation;
  public static boolean blnFight = false;
  public byte bytCartoon;
  private int intRoleId = 0;
  int petCD = 0;
  int skillnum = -1;
  int skillCD = 0;
  int a = 0;

  public void newPet(byte _TileX, byte _TileY) {
    super.bytTileX = _TileX;
    super.bytTileY = _TileY;
    super.shtJudgeX = this.getJudgeX();
    super.shtJudgeY = this.getJudgeY();
    super.bytType = 4;
    super.bytDirection = 2;
    super.vTask = new Vector(1, 1);
    super.blnTaskOK = true;
    //test
    super.shtDrawNameX = 0;
    super.shtDrawNameY = (short)( - super.shtImgHeight);
  }

  public void setPetPic(int _userId, short _picid, short _anuId, int _roleId, short _type, String nickname) {
    super.strNickName = nickname;
    super.intUserId = _userId;
    super.shtPicId = _picid;
    super.shtAnuId = _anuId;
    this.intRoleId = _roleId;
    super.bytPicSize = 2;
    super.bytShadowPicSize = 2;
    super.sprInstance = ImageManager.loadSpriteById(4, ImageManager.EncodespriteId(_roleId + "/" + super.intUserId, String.valueOf(_picid)), String.valueOf(_picid), String.valueOf(super.shtAnuId), "pet", false, false);
    super.intShadeAnimation = (byte) this.getShadeType(super.bytShadowPicSize);
    super.shadeSprInstance = Param.getInstance().sprShadow;
    super.sprAnimation = 0;
    this.shtType = _type;
    this.pushTask((byte) - 1, super.bytDirection);

    this.roleTaskAction(0);
  }

  public void setCartoon(byte _type) {
    this.bytCartoon = _type;
    super.bytDirection = 2;
    super.bytFrame = 0;
    super.bytFrameIndex = 0;
    super.blnIsRealMove = false;
    this.switchActionState((byte) 3);
    this.setRoleAnimation();
  }

  public void doCartoon() {++super.bytFrame;
  }

  public void setFight(byte _direction) {
    this.switchActionState((byte) 2);
    super.bytDirection = 2;
  }

  public void forceSetStand() {
    this.setStand(super.bytDirection);
  }

  public void doFight() {++super.bytFrameIndex;
    super.bytFrameIndex = 0;
    this.setStand(super.bytDirection);
  }

  public void update() {
    this.updateRoleSkill();
    if (super.sprInstance != null && super.sprAnimation != -1 && super.bytState != 5) {
      super.sprInstance.update();
    }
  }

  public int getRoleAnimation(int action, int direction) {
    if (this.shtType != 2 && action == 2) {
      DebugFrame.getInstance().logIn("Error!  非战斗宠物不能战斗!");
      return - 1;
    } else {
      return this.shtType == 0 ? 0 : action * 4 + direction;
    }
  }

  public void draw(Graphics g) {
    int _drawx = super.shtJudgeX - Param.getInstance().CAMERAX;
    int _drawy = super.shtJudgeY - Param.getInstance().CAMERAY;
    this.draw(g, _drawx, _drawy);
  }

  public void draw(Graphics g, int _drawx, int _drawy) {
    if (super.shadeSprInstance != null && super.intShadeAnimation != -1) {
      super.shadeSprInstance.drawAnimationFrame(g, super.intShadeAnimation, 0, _drawx, _drawy);
    }
    if (super.sprInstance != null && this.shtType != 0) {
      super.sprInstance.drawAnimation(g, _drawx, _drawy);
    }
    this.drawName(g);
  }

  public void drawName(Graphics g) {
    int _roleHpNameHeight = 40;
    int _fcolor = 3122847;
    int _bcolor = 7290894;
    int www = Macro.font.stringWidth(super.strNickName) / 2;
    StringManager.drawMarginateString2(g, 0, _fcolor, super.strNickName, super.shtJudgeX + super.shtDrawNameX - Param.getInstance().CAMERAX + www, super.shtJudgeY + super.shtDrawNameY - Param.getInstance().CAMERAY - _roleHpNameHeight, 24);
  }

  public void checkRole(byte _TileX, byte _TileY, byte _speed) {
    if (Math.abs(super.bytTileX - _TileX) + Math.abs(super.bytTileY - _TileY) > 3) {
      super.bytSpeed = _speed;
      AStar as = new AStar(super.bytTileX, super.bytTileY, _TileX, _TileY, (byte) 4, (byte) 1);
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

  public void setTileXY(byte _x, byte _y) {
    super.bytTileX = _x;
    super.bytTileY = _y;
    super.shtJudgeX = this.getJudgeX();
    super.shtJudgeY = this.getJudgeY();
  }
}