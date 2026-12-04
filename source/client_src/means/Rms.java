package means;
import base.GameControl;
import base.Macro;
import base.Param;
import face.GameUI;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.util.Vector;
import javax.microedition.rms.RecordStore;
import javax.microedition.rms.RecordStoreException;
import javax.microedition.rms.RecordStoreNotOpenException;
import model.ORPMe;
import storage.Store;
public class Rms {
	private static final String SETSELETC = "SETTING";
	private static final byte SETSELECTC_SETTING = 1;
	private static final byte[] SETSELETC_ARRAY = new byte[]{1};
	public static final String ROLEPLACE = "XJB1";
	public static final String PHONEINFO = "XJB2";
	public static final String MALLINFO = "XJMALL";
	private static final String MACROCHAT = "XJB7";
	private static final String UseState = "XJB8";
	public static final String UserNum = "XJB9";
	private static boolean blnPlace = false;
	private static boolean blnInfo = false;
	private static boolean blnuse = false;
	public static String strRmsName = null;
	public static short ServiceID = -1;
	public static String strRmsUserNum = null;
	public static String strRmsPassword = null;
	public static boolean blnIsSaveLandInfo;
	public static boolean blnIsSava;
	public static byte bytPlace = 0;
	private static boolean blnSETSELECT = false;
	public static boolean blnSelectHttp = false;
	public static boolean blnSelectCMWAP = false;
	public static byte bytEffect = 0;
	public static byte bytPortrait = 0;
	public static boolean blnBusiness = true;
	public static boolean blnTeam = true;
	public static byte bytChatRow = 0;
	public static boolean blnChatWChannel = true;
	public static boolean blnWeather = true;
	public static byte bytShowName = 0;
	public static boolean blnAutoWalk = false;
	public static boolean blnAutoSelect = true;
	public static byte bytShowMap = 0;
	public static byte bytLevalFunctionFlag = 1;
	public static boolean blnShowKeyInfo = false;
	public static boolean blnShowRole = true;
	public static String[] strsMacroChat;
	public static boolean blnIsRead;
	public static void saveUseCode(boolean SaveCode) {
		blnuse = true;
		blnIsSava = SaveCode;
		try {
			RecordStore rs = RecordStore.openRecordStore("XJB8", true);
			ByteArrayOutputStream baos = new ByteArrayOutputStream();
			DataOutputStream dos = new DataOutputStream(baos);
			dos.writeBoolean(blnIsSava);
			rs.addRecord(baos.toByteArray(), 0, baos.toByteArray().length);
			if(rs.getNumRecords() == 0) {
				rs.addRecord(baos.toByteArray(), 0, baos.toByteArray().length);
			} else {
				rs.setRecord(1, baos.toByteArray(), 0, baos.toByteArray().length);
			}
			rs.closeRecordStore();
			rs = null;
		} catch (Exception var4) {
			var4.printStackTrace();
		}
	}
	public static void loadUseCode() {
		if(!blnuse) {
			blnuse = true;
			try {
				RecordStore rs = RecordStore.openRecordStore("XJB8", true);
				if(rs.getNumRecords() != 0) {
					byte[] buffer = rs.getRecord(1);
					ByteArrayInputStream bais = new ByteArrayInputStream(buffer);
					DataInputStream dis = new DataInputStream(bais);
					blnIsSava = dis.readBoolean();
				}
				rs.closeRecordStore();
				rs = null;
			} catch (Exception var4) {
				var4.printStackTrace();
			}
		}
	}
	public static void saveServiseID(short serviceID) {
		blnuse = true;
		ServiceID = serviceID;
		try {
			RecordStore rs = RecordStore.openRecordStore("serviseID", true);
			ByteArrayOutputStream baos = new ByteArrayOutputStream();
			DataOutputStream dos = new DataOutputStream(baos);
			dos.writeShort(ServiceID);
			rs.addRecord(baos.toByteArray(), 0, baos.toByteArray().length);
			if(rs.getNumRecords() == 0) {
				rs.addRecord(baos.toByteArray(), 0, baos.toByteArray().length);
			} else {
				rs.setRecord(1, baos.toByteArray(), 0, baos.toByteArray().length);
			}
			rs.closeRecordStore();
			rs = null;
		} catch (Exception var4) {
			var4.printStackTrace();
		}
	}
	public static void loadServiseID() {
		try {
			RecordStore rs = RecordStore.openRecordStore("serviseID", true);
			if(rs.getNumRecords() != 0) {
				byte[] buffer = rs.getRecord(1);
				ByteArrayInputStream bais = new ByteArrayInputStream(buffer);
				DataInputStream dis = new DataInputStream(bais);
				ServiceID = dis.readShort();
			}
			rs.closeRecordStore();
			rs = null;
		} catch (Exception var4) {
			DebugFrame.getInstance().logInException("Không tìm thấy serviceID trong RMS");
		}
	}
	public static void saveUseNum(String userNum) {
		try {
			RecordStore rs = RecordStore.openRecordStore("XJB9", true);
			ByteArrayOutputStream baos = new ByteArrayOutputStream();
			DataOutputStream dos = new DataOutputStream(baos);
			dos.writeUTF(userNum);
			rs.addRecord(baos.toByteArray(), 0, baos.toByteArray().length);
			if(rs.getNumRecords() == 0) {
				rs.addRecord(baos.toByteArray(), 0, baos.toByteArray().length);
			} else {
				rs.setRecord(1, baos.toByteArray(), 0, baos.toByteArray().length);
			}
			rs.closeRecordStore();
			rs = null;
		} catch (Exception var4) {
			var4.printStackTrace();
		}
	}
	public static void saveID(String _name, String _password, boolean isSave) {
		blnInfo = true;
		strRmsName = _name;
		strRmsPassword = _password;
		blnIsSaveLandInfo = isSave;
		try {
			RecordStore rs = RecordStore.openRecordStore("XJB2", true);
			ByteArrayOutputStream baos = new ByteArrayOutputStream();
			DataOutputStream dos = new DataOutputStream(baos);
			dos.writeBoolean(blnIsSaveLandInfo);
			dos.writeUTF(strRmsName);
			dos.writeUTF(strRmsPassword);
			if(rs.getNumRecords() == 0) {
				rs.addRecord(baos.toByteArray(), 0, baos.toByteArray().length);
			} else {
				rs.setRecord(1, baos.toByteArray(), 0, baos.toByteArray().length);
			}
			rs.closeRecordStore();
			rs = null;
		} catch (Exception var6) {
			var6.printStackTrace();
		}
	}
	public static void loadID() {
		if(!blnInfo) {
			blnInfo = true;
			try {
				RecordStore rs = RecordStore.openRecordStore("XJB2", true);
				if(rs.getNumRecords() != 0) {
					byte[] buffer = rs.getRecord(1);
					ByteArrayInputStream bais = new ByteArrayInputStream(buffer);
					DataInputStream dis = new DataInputStream(bais);
					blnIsSaveLandInfo = dis.readBoolean();
					strRmsName = dis.readUTF();
					strRmsPassword = dis.readUTF();
				}
				rs.closeRecordStore();
				rs = null;
			} catch (Exception var4) {
				var4.printStackTrace();
			}
		}
	}
	public static void saveMall(int version, String notice, String[] mallList, byte[] boxNum, Vector mallExtendList) {
		try {
			RecordStore rs = RecordStore.openRecordStore("XJMALL", true);
			ByteArrayOutputStream baos = new ByteArrayOutputStream();
			DataOutputStream dos = new DataOutputStream(baos);
			dos.writeShort(version);
			dos.writeUTF(notice);
			int lenth = mallList.length;
			dos.writeByte(lenth);
			int size;
			for(size = 0; size < lenth; ++size) {
				dos.writeUTF(mallList[size]);
			}
			size = boxNum.length;
			dos.writeByte(size);
			int row;
			for(row = 0; row < size; ++row) {
				dos.writeByte(boxNum[row]);
			}
			row = mallExtendList.size();
			dos.writeByte(row);
			for(int i = 0; i < row; ++i) {
				String[] array = (String[])mallExtendList.elementAt(i);
				dos.writeUTF(array[0].toString());
				dos.writeUTF(array[1].toString());
			}
			if(rs.getNumRecords() == 0) {
				rs.addRecord(baos.toByteArray(), 0, baos.toByteArray().length);
			} else {
				rs.setRecord(1, baos.toByteArray(), 0, baos.toByteArray().length);
			}
			rs.closeRecordStore();
			rs = null;
		} catch (Exception var13) {
			var13.printStackTrace();
		}
	}
	public static void getMall() {
		try {
			RecordStore rs = RecordStore.openRecordStore("XJMALL", true);
			if(rs.getNumRecords() != 0) {
				byte[] buffer = rs.getRecord(1);
				ByteArrayInputStream bais = new ByteArrayInputStream(buffer);
				DataInputStream dis = new DataInputStream(bais);
				Param.MALL_VERSION = dis.readShort();
				Param.strNotice = dis.readUTF();
				byte lenth = dis.readByte();
				Param.MALL_TAB_LIST = new String[lenth];
				for(int i = 0; i < lenth; ++i) {
					Param.MALL_TAB_LIST[i] = dis.readUTF();
				}
				byte size = dis.readByte();
				Param.MALL_BOX_NUM = new byte[size];
				int i = 0;
				label30:
				while(true) {
					if(i >= size) {
						byte row = dis.readByte();
						Param.MALL_EXTEND_LIST = new Vector(1, 1);
						while(true) {
							if(i >= row) {
								break label30;
							}
							String[] array = new String[]{dis.readUTF(), dis.readUTF()};
							Param.MALL_EXTEND_LIST.addElement(array);
							++i;
						}
					}
					Param.MALL_BOX_NUM[i] = dis.readByte();
					++i;
				}
			}
			rs.closeRecordStore();
			rs = null;
		} catch (Exception var9) {
			var9.printStackTrace();
		}
	}
	public static void getUserNum() {
		try {
			RecordStore rs = RecordStore.openRecordStore("XJB9", true);
			if(rs.getNumRecords() != 0) {
				byte[] buffer = rs.getRecord(1);
				ByteArrayInputStream bais = new ByteArrayInputStream(buffer);
				DataInputStream dis = new DataInputStream(bais);
				strRmsUserNum = dis.readUTF();
			}
			rs.closeRecordStore();
			rs = null;
		} catch (Exception var4) {
			var4.printStackTrace();
		}
	}
	public static void savePlace(byte _bytPlace) {
		blnPlace = true;
		if(_bytPlace != -1) {
			bytPlace = _bytPlace;
		} else {
			_bytPlace = bytPlace;
		}
		try {
			RecordStore rs = RecordStore.openRecordStore("XJB1", true);
			ByteArrayOutputStream baos = new ByteArrayOutputStream();
			DataOutputStream dos = new DataOutputStream(baos);
			dos.writeByte(_bytPlace);
			rs.addRecord(baos.toByteArray(), 0, baos.toByteArray().length);
			if(rs.getNumRecords() == 0) {
				rs.addRecord(baos.toByteArray(), 0, baos.toByteArray().length);
			} else {
				rs.setRecord(1, baos.toByteArray(), 0, baos.toByteArray().length);
			}
			rs.closeRecordStore();
			rs = null;
		} catch (Exception var4) {
			var4.printStackTrace();
		}
	}
	public static void loadPlace() {
		if(!blnPlace) {
			blnPlace = true;
			try {
				RecordStore rs = RecordStore.openRecordStore("XJB1", true);
				if(rs.getNumRecords() != 0) {
					byte[] buffer = rs.getRecord(1);
					ByteArrayInputStream bais = new ByteArrayInputStream(buffer);
					DataInputStream dis = new DataInputStream(bais);
					bytPlace = dis.readByte();
				}
				rs.closeRecordStore();
				rs = null;
			} catch (Exception var4) {
				var4.printStackTrace();
			}
		}
	}
	public static void saveSet(byte _chatwChannel, byte _weather, byte _saveShowRole, byte _showEffect, byte _showName, byte _autoWalk, byte _autoSelect) {
		blnSETSELECT = true;
		if(_chatwChannel != -1) {
			blnChatWChannel = _chatwChannel == 0;
		} else {
			_chatwChannel = (byte)(blnChatWChannel ? 0 : 1);
		}
		if(_weather != -1) {
			blnWeather = _weather == 0;
		} else {
			_weather = (byte)(blnWeather ? 0 : 1);
		}
		if(_saveShowRole != -1) {
			blnShowRole = _saveShowRole == 1;
		} else {
			_saveShowRole = (byte)(blnShowRole ? 1 : 0);
		}
		if(Macro.bytGameType == 1) {
			if(blnShowRole) {
				GameUI.getInstance().delRoleStateIcon((short)3);
			} else {
				if(Param.getInstance().oSelectRole != null) {
					ORPMe.ME.delSelsectRole();
				}
				GameUI.getInstance().pushRoleStateIcon((short)3);
			}
		}
		if(_showEffect != -1) {
			bytLevalFunctionFlag = _showEffect;
		} else {
			_showEffect = bytLevalFunctionFlag;
		}
		GameControl.getInstance().checkLevelFunction();
		if(_showName != -1) {
			bytShowName = _showName;
		} else {
			_showName = bytShowName;
		}
		if(_autoWalk != -1) {
			blnAutoWalk = _autoWalk == 0;
		} else {
			_autoWalk = (byte)(blnAutoWalk ? 0 : 1);
		}
		if(_autoSelect != -1) {
			blnAutoSelect = _autoSelect == 0;
		} else {
			_autoSelect = (byte)(blnAutoSelect ? 0 : 1);
		}
		try {
			Store store = Store.get("SETTING", 1);
			store.open(true);
			ByteArrayOutputStream baos = new ByteArrayOutputStream();
			DataOutputStream dos = new DataOutputStream(baos);
			dos.writeByte(_chatwChannel);
			dos.writeByte(_weather);
			dos.writeByte(_saveShowRole);
			dos.writeByte(_showEffect);
			dos.writeByte(_showName);
			dos.writeByte(_autoWalk);
			dos.writeByte(_autoSelect);
			if(store.getNumRecords() < 1) {
				store.addRecord(baos.toByteArray());
			} else {
				store.setRecord(1, baos.toByteArray());
			}
			blnSETSELECT = true;
		} catch (Exception var10) {
			var10.printStackTrace();
		}
	}
	public static void loadSet() {
		blnIsRead = false;
		if(!blnSETSELECT) {
			blnSETSELECT = true;
			try {
				Store store = Store.get("SETTING", 1);
				store.open(true);
				if(store.getNumRecords() != 0) {
					blnIsRead = true;
					byte[] buffer = store.getRecord(1);
					ByteArrayInputStream bais = new ByteArrayInputStream(buffer);
					DataInputStream dis = new DataInputStream(bais);
					blnChatWChannel = dis.readByte() == 0;
					blnWeather = dis.readByte() == 0;
					blnShowRole = dis.readByte() == 1;
					bytLevalFunctionFlag = dis.readByte();
					bytShowName = dis.readByte();
					blnAutoWalk = dis.readByte() == 0;
					blnAutoSelect = dis.readByte() == 0;
				}
			} catch (Exception var4) {
				var4.printStackTrace();
			}
		}
	}
	public static void saveMacroChat() {
		try {
			RecordStore rs = RecordStore.openRecordStore("XJB7", true);
			ByteArrayOutputStream baos = new ByteArrayOutputStream();
			DataOutputStream dos = new DataOutputStream(baos);
			int _size = strsMacroChat != null ? strsMacroChat.length : 0;
			dos.writeByte(_size);
			for(byte i = 0; i < _size; ++i) {
				dos.writeUTF(strsMacroChat[i]);
			}
			if(rs.getNumRecords() == 0) {
				rs.addRecord(baos.toByteArray(), 0, baos.toByteArray().length);
			} else {
				rs.setRecord(1, baos.toByteArray(), 0, baos.toByteArray().length);
			}
			rs.closeRecordStore();
			rs = null;
		} catch (Exception var5) {
			var5.printStackTrace();
		}
	}
	public static String[] loadMacroChat() {
		String[] _key = (String[])null;
		try {
			RecordStore rs = RecordStore.openRecordStore("XJB7", true);
			if(rs.getNumRecords() != 0) {
				byte[] buffer = rs.getRecord(1);
				ByteArrayInputStream bais = new ByteArrayInputStream(buffer);
				DataInputStream dis = new DataInputStream(bais);
				byte _l = dis.readByte();
				_key = new String[_l];
				for(byte i = 0; i < _l; ++i) {
					_key[i] = dis.readUTF();
				}
			}
			rs.closeRecordStore();
			rs = null;
		} catch (Exception var7) {
			var7.printStackTrace();
		}
		return _key;
	}
	public static void delRMS(String name) {
		try {
			RecordStore rs = RecordStore.openRecordStore(name, true);
			rs.closeRecordStore();
			RecordStore.deleteRecordStore(name);
		} catch (RecordStoreNotOpenException var2) {
			var2.printStackTrace();
		} catch (RecordStoreException var3) {
			var3.printStackTrace();
		}
	}
}