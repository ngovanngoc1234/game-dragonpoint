package model;
import java.util.Vector;
import means.ImageManager;
public class AnimalObject extends ORole {
	public boolean blnIsActivation;
	public void newAnimal(byte _TileX, byte _TileY) {
		super.bytTileX = _TileX;
		super.bytTileY = _TileY;
		super.shtJudgeX = this.getJudgeX();
		super.shtJudgeY = this.getJudgeY();
		super.bytDirection = 2;
		super.blnIsDraw = true;
		super.vTask = new Vector(1, 1);
		super.blnTaskOK = true;
	}
	public void setAnimalPic(int _userId, short _anuid, short _picId) {
		super.intUserId = _userId;
		super.shtAnuId = _anuid;
		super.shtPicId = _picId;
		super.bytSpeed = 3;
		super.sprInstance = ImageManager.loadSpriteById(3, ImageManager.EncodespriteId(String.valueOf(super.intUserId), String.valueOf(super.shtPicId)), String.valueOf(super.shtAnuId), String.valueOf(super.shtPicId), "npc", false, false);
		this.pushTask((byte)-1, super.bytDirection);
		this.roleTaskAction(0);
	}
	public void setRoleAnimation() {
		super.sprAnimation = this.getRoleAnimation(super.bytState, ORole.transDirection(super.bytDirection));
		if(super.sprInstance != null && super.sprAnimation != -1 && super.bytState != 5) {
			super.sprInstance.setAnimation(super.sprAnimation);
		}
	}
	public int getRoleAnimation(int action, int direction) {
		return action * 4 + direction;
	}
}