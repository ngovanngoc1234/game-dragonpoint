package model;
import java.util.Vector;
import means.ImageManager;
public class ODecorative extends ORole {
	public byte bytTileZ;
	public void newDecorative(byte _TileX, byte _TileY, byte _TileZ) {
		super.bytTileX = _TileX;
		super.bytTileY = _TileY;
		this.bytTileZ = _TileZ;
		super.shtJudgeX = this.getJudgeX();
		super.shtJudgeY = this.getJudgeY();
		super.blnIsDraw = true;
		super.vTask = new Vector(1, 1);
		super.blnTaskOK = true;
	}
	public void setDecorativePic(int _id, short _picid, short _anuid, int animationid) {
		super.intUserId = _id;
		super.shtPicId = _picid;
		super.shtAnuId = _anuid;
		super.sprAnimation = animationid;
		super.sprInstance = ImageManager.loadSpriteById(3, ImageManager.EncodespriteId(String.valueOf(_id), String.valueOf(_picid)), String.valueOf(_anuid), String.valueOf(_picid), "decorate");
		this.pushTask((byte)-1, super.bytDirection);
		this.roleTaskAction(0);
	}
	public short getJudgeX() {
		return (short)(super.bytTileX * 16 + 8);
	}
	public short getJudgeY() {
		return (short)((super.bytTileY + 1 - this.bytTileZ) * 16);
	}
	public int getRoleAnimation(int action, int direction) {
		return super.sprAnimation;
	}
}