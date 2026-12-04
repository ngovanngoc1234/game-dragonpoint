package model;
import java.util.Hashtable;
public class TaskObject {
	public int intId;
	public String strName;
	public String strInfo;
	public short shtLevel;
	public byte bytIsProp;
	public int[] intConditionId;
	public String[] strCondition;
	public byte[] bytConditionType;
	public byte[] bytIsCarry;
	public byte bytType;
	public boolean bnlOverType;
	public int intEXP;
	public int intMoney;
	public Hashtable vSelectObject;
	public Hashtable vNSelectObject;
	public Hashtable vOtherObject;
}