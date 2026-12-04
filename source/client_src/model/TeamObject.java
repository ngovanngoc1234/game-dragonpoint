package model;
public class TeamObject {
	public int intId;
	public byte bytOcc;
	public short shtLevel;
	public boolean blnIsMale;
	public String strName = "";
	public byte bytTeamId;
	public byte bytType = -1;
	public byte bytTroopRank = -1;
	public boolean blnIsOnLine;
	public byte bytRelation = -1;
	public byte bytHead;
	public int intNowBlood = -1;
	public int intMaxBlood = -1;
	public int intNowMagic = -1;
	public int intMaxMagic = -1;
	public boolean blnIsDeath;
	public int priority;
	public byte ranking;
	public int rankValue;
	public String occupation;
	public void setOcc(byte _occ) {
		this.bytOcc = _occ;
	}
}