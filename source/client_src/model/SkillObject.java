package model;
public class SkillObject {
	public int intId;
	public String strName;
	public int intCDTimeMax;
	public int intCDTime;
	public short shtUseTime;
	public byte bytAtkDistance;
	public byte bytSelect;
	public byte bytUserType;
	public byte bytSkillType;
	public short shtHP;
	public short shtMp;
	public byte bytMpType;
	public String strInfo;
	public byte bytKey = -1;
	public short shtIcon;
	public boolean blnPassivity;
	public short shtCDType;
	public short[] shtWeapon;
	public short bytSkillPicId;
	public short bytSkillAnuId;
	public String strPropName;
	public byte bytLv;
	public byte bytRank;
	public byte bytType;
	public short bytNeedPoints;
	public int intNeedMoney;
	public byte bytCorrOcc;
	public String strNextInfo;
	public byte bytNextNeedPoints;
	public byte bytLiftskillType;
	public String strLiftskillName;
	public String strLeveName;
	public int intMastery;
	public short shortLifeSkillNum;
	public int intskillID;
	public short shortIconID;
	public String strGoodsName;
	public byte byteGoodsNum;
	public byte byteLifeSkillNum;
	public byte byteLayer = 1;
	public byte bytDisplayPosXOffType;
	public byte bytDisplayPosYOffType;
	public byte byteMusicId;
	public byte byteLoop = 1;
	public long byteDelay = 0L;
	public short shtAnimationFrameIndex = 0;
	public short shtAnimationFrameMax = 0;
	/** dem khung de phat hieu ung cham lai (ORole.FX_SLOW) */
	public int fxSub = 0;
	public byte byteActive = 0;
	public short shtMagicTime;
	public short shtMagicTimeMax;
	public short shtSendSkillTime;
	public byte byteSkillType = 0;
	public byte bytRoleAction;
	public boolean blnSkillMultiAnimation = false;
	public static void resetMagicContinuous(SkillObject skillObj) {
		if(skillObj != null) {
			if(skillObj.shtUseTime > 0) {
				skillObj.byteLoop = -1;
			} else {
				skillObj.byteLoop = 1;
			}
		}
	}
	public SkillObject() {
	}
	public SkillObject(short pic, short anu, byte active) {
		this.bytSkillPicId = pic;
		this.bytSkillAnuId = anu;
		this.byteActive = active;
	}
}