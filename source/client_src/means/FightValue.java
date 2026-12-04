package means;
import base.Param;
import common.Common;
import face.GameUI;
import javax.microedition.lcdui.Graphics;
public final class FightValue {
	public static final byte TYP_yellow = 1;
	public static final byte TYP_red = 2;
	public static final byte TYP_green = 3;
	public static final byte TYP_blue = 4;
	public static final byte TYP_TXT = 5;
	public static final byte DIR_LEFT = 1;
	public static final byte DIR_RIGHT = 2;
	public static final byte DIR_UP = 13;
	public static final byte AddHp = 11;
	public static final byte AaaMp = 21;
	public byte HurtType;
	public int startX;
	private byte type;
	private byte Pictype;
	private int value;
	private int fightValueOffsetX;
	private int fightValueOffsetY;
	private int offsetX;
	private int offsetY;
	private int startY;
	private int velocityH;
	private int velocityV;
	private byte DIR;
	private String info;
	private int fightValueMinVelocityH;
	public static int fightValueMaxVelocityH = 8;
	public static int fightValueVelocityV = 15;
	private int texValueVelocityV = 12;
	private int fightValueAcceleration = -5;
	private int textfightValueAcceleration = -2;
	public FightValue(byte type, byte dir, byte hurtType, int value, int fightValueOffsetX, int fightValueOffsetY) {
		this.type = type;
		this.value = value;
		this.fightValueOffsetX = fightValueOffsetX;
		this.fightValueOffsetY = fightValueOffsetY;
		this.HurtType = hurtType;
		this.DIR = dir;
		if(this.HurtType == 3) {
			this.DIR = 13;
		}
		dir = this.DIR == 13 ? 13 : this.transdirection(dir);
		if(dir != 13) {
			if(hurtType == 2) {
				this.velocityH = dir == 1 ? -fightValueMaxVelocityH : fightValueMaxVelocityH;
			} else {
				this.velocityH = dir == 1 ? -Common.getRandom(this.fightValueMinVelocityH, fightValueMaxVelocityH + 1) : Common.getRandom(this.fightValueMinVelocityH, fightValueMaxVelocityH + 1);
			}
		}
		this.velocityV = fightValueVelocityV;
		this.startY = this.offsetY;
		if(this.HurtType != 3) {
			if(this.type == 2) {
				this.Pictype = 2;
			} else if(this.type == 3) {
				this.Pictype = 1;
			} else if(this.type == 11) {
				this.Pictype = 3;
			} else if(this.type == 21) {
				this.Pictype = 4;
			}
		}
	}
	public FightValue(byte type, byte dir, String info, int fightValueOffsetX, int fightValueOffsetY) {
		this.type = type;
		this.DIR = dir;
		this.fightValueOffsetX = fightValueOffsetX;
		this.fightValueOffsetY = fightValueOffsetY;
		this.velocityV = this.texValueVelocityV;
		this.info = info;
	}
	private byte transdirection(byte dir) {
		byte curdir = 1;
		if(dir == 3) {
			curdir = 2;
		}
		return curdir;
	}
	public boolean update() {
		this.offsetX += this.velocityH;
		this.offsetY -= this.velocityV;
		this.velocityV += this.type == 5 && this.DIR == 13 ? this.textfightValueAcceleration : this.fightValueAcceleration;
		if(this.type == 5 && this.DIR == 13 && this.velocityV <= 0) {
			return false;
		} else {
			return this.offsetY <= this.startY;
		}
	}
	public void paint(Graphics g, int x, int y, int _mod) {
		if(this.type == 5) {
			StringManager.drawShadowWord(g, this.info, x + this.fightValueOffsetX + this.offsetX, y + this.fightValueOffsetY + this.offsetY, 16719432, 6029586, _mod);
		} else {
			switch(this.Pictype) {
			case 1:
				GameUI.getInstance().drawNum(g, this.value, x + this.fightValueOffsetX + this.offsetX, y + this.offsetY, (byte)1, Param.getInstance().sprYellowNum);
				break;
			case 2:
				GameUI.getInstance().drawNum(g, this.value, x + this.fightValueOffsetX + this.offsetX, y + this.offsetY, (byte)2, Param.getInstance().sprRedNum);
				break;
			case 3:
				GameUI.getInstance().drawNum(g, this.value, x + this.fightValueOffsetX + this.offsetX, y + this.offsetY, (byte)3, Param.getInstance().sprGreenNum);
				break;
			case 4:
				GameUI.getInstance().drawNum(g, this.value, x + this.fightValueOffsetX + this.offsetX, y + this.offsetY, (byte)4, Param.getInstance().sprBlueBNum);
			}
			if(this.HurtType == 2) {
				GameUI.getInstance().drawMiss(g, 1, x + this.fightValueOffsetX + this.offsetX, y + this.offsetY, Param.getInstance().sprMiss);
			} else if(this.HurtType == 3) {
				GameUI.getInstance().drawMiss(g, 0, x + this.fightValueOffsetX + this.offsetX, y + this.offsetY, Param.getInstance().sprMiss);
			}
		}
	}
}