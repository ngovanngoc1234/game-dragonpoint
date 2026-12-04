package model;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.DataInputStream;
import java.io.DataOutputStream;
public class PackageObject {
	public int intPOindex;
	public int intId;
	public short shtIcon;
	public int intPrice;
	public int intPaiMaiPrice = -1;
	public short shtLevel;
	public short shtPngId;
	public short shtAnuId;
	public short shortIcon;
	public short shtStage;
	public short shtType;
	public short shtLocal;
	public short bytSeal;
	public String strPropName = "";
	public String strName = "";
	public String strInfo = "";
	public byte bytType = 0;
	public String strDate = "";
	public byte bytSign = 0;
	public String strTitle = "";
	public String strContent = "";
	public String strExplain = "";
	public short shtPOnum = 1;
	public byte bytPOnumMax = 1;
	public int intColor = 0;
	public byte bytQuality = 0;
	public byte bytOperation = 1;
	public byte bytIsBind;
	public boolean blnUse;
	public byte bytKey = -1;
	public byte petShow = -1;
	public int petKey = -1;
	public byte petDead = -1;
	public int value = 0;
	public short shtStamina;
	public short shtStaminaMax;
	public byte bytAggrandizementLv;
	public byte[] bytsAggrandizement;
	public String strPveNumber = "";
	public String strPvpNumber = "";
	public byte byteEquipType;
	public byte byteEquipFixed = -1;
	public byte byteEquipPart;
	public String strSuitName = "";
	public String strSuitInfo = "";
	public byte[] bytsAttribute;
	public short[] shtsAttributeInfo;
	public byte bytBagPlace = -1;
	public short shtAddition;
	public byte[] holeDate;
	public byte holeNum;
	public String DescribeProperty;
	public PackageObject() {
	}
	public PackageObject(byte[] rec) {
		ByteArrayInputStream bais = new ByteArrayInputStream(rec);
		DataInputStream dis = new DataInputStream(bais);
		try {
			this.intPOindex = dis.readInt();
			this.intId = dis.readInt();
			this.shtIcon = dis.readShort();
			this.intPrice = dis.readInt();
			this.intPaiMaiPrice = dis.readShort();
			this.shtLevel = dis.readShort();
			this.shtPngId = dis.readShort();
			this.shtAnuId = dis.readShort();
			this.shortIcon = dis.readShort();
			this.shtStage = dis.readShort();
			this.shtType = dis.readShort();
			this.shtLocal = dis.readShort();
			this.bytSeal = dis.readShort();
			this.strPropName = dis.readUTF();
			this.strName = dis.readUTF();
			this.strInfo = dis.readUTF();
			this.bytType = dis.readByte();
			this.strDate = dis.readUTF();
			this.bytSign = dis.readByte();
			this.strTitle = dis.readUTF();
			this.strContent = dis.readUTF();
			this.strExplain = dis.readUTF();
			this.shtPOnum = dis.readShort();
			this.bytPOnumMax = dis.readByte();
			this.intColor = dis.readInt();
			this.bytQuality = dis.readByte();
			this.bytOperation = dis.readByte();
			this.bytIsBind = dis.readByte();
			this.blnUse = dis.readBoolean();
			this.bytKey = dis.readByte();
			this.petShow = dis.readByte();
			this.petKey = dis.readInt();
			this.petDead = dis.readByte();
			this.value = dis.readInt();
			this.shtStamina = dis.readShort();
			this.shtStaminaMax = dis.readShort();
			this.bytAggrandizementLv = dis.readByte();
			this.strPveNumber = dis.readUTF();
			this.strPvpNumber = dis.readUTF();
			this.byteEquipType = dis.readByte();
			this.byteEquipFixed = dis.readByte();
			this.byteEquipPart = dis.readByte();
			this.strSuitName = dis.readUTF();
			this.strSuitInfo = dis.readUTF();
			int lenth = dis.readInt();
			int lenthInfo;
			for(lenthInfo = 0; lenthInfo < lenth; ++lenthInfo) {
				this.bytsAttribute[lenthInfo] = dis.readByte();
			}
			lenthInfo = dis.readInt();
			for(int i = 0; i < lenthInfo; ++i) {
				this.shtsAttributeInfo[i] = dis.readShort();
			}
			this.bytBagPlace = dis.readByte();
			this.shtAddition = dis.readShort();
		} catch (Exception var7) {
			var7.printStackTrace();
		}
	}
	public byte[] toBytes() {
		byte[] data = (byte[])null;
		try {
			ByteArrayOutputStream baos = new ByteArrayOutputStream();
			DataOutputStream dos = new DataOutputStream(baos);
			dos.writeInt(this.intPOindex);
			dos.writeInt(this.intId);
			dos.writeShort(this.shtIcon);
			dos.writeInt(this.intPrice);
			dos.writeShort(this.intPaiMaiPrice);
			dos.writeShort(this.shtLevel);
			dos.writeShort(this.shtPngId);
			dos.writeShort(this.shtAnuId);
			dos.writeShort(this.shortIcon);
			dos.writeShort(this.shtStage);
			dos.writeShort(this.shtType);
			dos.writeShort(this.shtLocal);
			dos.writeShort(this.bytSeal);
			dos.writeUTF(this.strPropName);
			dos.writeUTF(this.strName);
			dos.writeUTF(this.strInfo);
			dos.writeByte(this.bytType);
			dos.writeUTF(this.strDate);
			dos.writeByte(this.bytSign);
			dos.writeUTF(this.strTitle);
			dos.writeUTF(this.strContent);
			dos.writeUTF(this.strExplain);
			dos.writeShort(this.shtPOnum);
			dos.writeByte(this.bytPOnumMax);
			dos.writeInt(this.intColor);
			dos.writeByte(this.bytQuality);
			dos.writeByte(this.bytOperation);
			dos.writeByte(this.bytIsBind);
			dos.writeBoolean(this.blnUse);
			dos.writeByte(this.bytKey);
			dos.writeByte(this.petShow);
			dos.writeInt(this.petKey);
			dos.writeByte(this.petDead);
			dos.writeInt(this.value);
			dos.writeShort(this.shtStamina);
			dos.writeShort(this.shtStaminaMax);
			dos.writeByte(this.bytAggrandizementLv);
			dos.writeUTF(this.strPveNumber);
			dos.writeUTF(this.strPvpNumber);
			dos.writeByte(this.byteEquipType);
			dos.writeByte(this.byteEquipFixed);
			dos.writeByte(this.byteEquipPart);
			dos.writeUTF(this.strSuitName);
			dos.writeUTF(this.strSuitInfo);
			int lenth = 0;
			if(this.bytsAttribute != null) {
				lenth = this.bytsAttribute.length;
			}
			dos.writeInt(lenth);
			int lenthInfo;
			for(lenthInfo = 0; lenthInfo < lenth; ++lenthInfo) {
				dos.writeByte(this.bytsAttribute[lenthInfo]);
			}
			lenthInfo = 0;
			if(this.shtsAttributeInfo != null) {
				lenthInfo = this.shtsAttributeInfo.length;
			}
			dos.writeInt(lenthInfo);
			for(int i = 0; i < lenthInfo; ++i) {
				dos.writeShort(this.shtsAttributeInfo[i]);
			}
			dos.writeByte(this.bytBagPlace);
			dos.writeShort(this.shtAddition);
			data = baos.toByteArray();
			baos.close();
			dos.close();
		} catch (Exception var7) {
			var7.printStackTrace();
		}
		return data;
	}
}