package means;
import java.util.Hashtable;
import javax.microedition.rms.RecordComparator;
import javax.microedition.rms.RecordEnumeration;
import javax.microedition.rms.RecordFilter;
import javax.microedition.rms.RecordStore;
import javax.microedition.rms.RecordStoreException;
import javax.microedition.rms.RecordStoreFullException;
import javax.microedition.rms.RecordStoreNotFoundException;
import model.PackageObject;
public class RmsBase {
	static RecordStore rs = null;
	public static boolean openRecord(String _rmsName) {
		boolean success = false;
		try {
			rs = RecordStore.openRecordStore(_rmsName, true);
			success = true;
		} catch (RecordStoreFullException var3) {
			var3.printStackTrace();
		} catch (RecordStoreNotFoundException var4) {
			var4.printStackTrace();
		} catch (RecordStoreException var5) {
			var5.printStackTrace();
		}
		return success;
	}
	public static boolean colseRecord(String _rmsName) {
		boolean success = false;
		try {
			rs = RecordStore.openRecordStore(_rmsName, true);
			success = true;
		} catch (RecordStoreFullException var3) {
			var3.printStackTrace();
		} catch (RecordStoreNotFoundException var4) {
			var4.printStackTrace();
		} catch (RecordStoreException var5) {
			var5.printStackTrace();
		}
		return success;
	}
	public static boolean addRecord(String _rmsName, byte[] _dataByte) {
		boolean success = false;
		try {
			rs = RecordStore.openRecordStore(_rmsName, true);
			int recordID = rs.addRecord(_dataByte, 0, _dataByte.length);
			rs.closeRecordStore();
			success = true;
		} catch (RecordStoreFullException var4) {
			var4.getMessage();
		} catch (RecordStoreException var5) {
			var5.getMessage();
		} catch (Exception var6) {
			var6.printStackTrace();
		}
		return success;
	}
	public static boolean setRecord(String _rmsName, int _recordId, byte[] _dataByte) {
		boolean success = false;
		RecordEnumeration re = null;
		try {
			rs = RecordStore.openRecordStore(_rmsName, false);
			re = rs.enumerateRecords((RecordFilter)null, (RecordComparator)null, false);
			rs.setRecord(_recordId, _dataByte, 0, _dataByte.length);
			success = true;
			rs.closeRecordStore();
		} catch (RecordStoreFullException var6) {
			var6.getMessage();
		} catch (RecordStoreException var7) {
			var7.getMessage();
		} catch (SecurityException var8) {
			var8.getMessage();
		} catch (Exception var9) {
			var9.printStackTrace();
		}
		return success;
	}
	public static int getNumOfRecords(String _rmsName) {
		try {
			rs = RecordStore.openRecordStore(_rmsName, true);
			return rs.getNumRecords();
		} catch (Exception var2) {
			return 0;
		}
	}
	public static Object[] getRecords(String _rmsName) {
		Object[] result = (Object[])null;
		try {
			rs = RecordStore.openRecordStore(_rmsName, false);
			RecordEnumeration re = rs.enumerateRecords((RecordFilter)null, (RecordComparator)null, false);
			result = new Object[rs.getNumRecords()];
			for(int i = 0; i < result.length; ++i) {
				int j = re.previousRecordId();
				result[i] = rs.getRecord(j);
			}
			rs.closeRecordStore();
		} catch (Exception var5) {
		}
		return result;
	}
	public static Hashtable getRecordsHT(String _rmsName) {
		Hashtable result = null;
		Object var2 = null;
		try {
			rs = RecordStore.openRecordStore(_rmsName, true);
			RecordEnumeration re = rs.enumerateRecords((RecordFilter)null, (RecordComparator)null, false);
			int total = rs.getNumRecords();
			result = new Hashtable(total);
			for(int i = 0; i < total; ++i) {
				byte[] data = re.nextRecord();
				PackageObject app = new PackageObject(data);
				result.put(new Integer(i), app);
			}
			rs.closeRecordStore();
		} catch (Exception var8) {
			var8.printStackTrace();
		}
		return result;
	}
	public static Object getRecord(String _rmsName, int _recordID) {
		byte[] result = null;
		try {
			rs = RecordStore.openRecordStore(_rmsName, false);
			RecordEnumeration re = rs.enumerateRecords((RecordFilter)null, (RecordComparator)null, false);
			result = rs.getRecord(_recordID);
			rs.closeRecordStore();
		} catch (Exception var4) {
			var4.printStackTrace();
		}
		return result;
	}
	public static int getIndex(String _rmsName, int _goodsID) {
		RecordEnumeration re = null;
		Object po = null;
		try {
			rs = RecordStore.openRecordStore(_rmsName, false);
			re = rs.enumerateRecords((RecordFilter)null, (RecordComparator)null, false);
			for(int i = 0; i < getNumOfRecords(_rmsName); ++i) {
				int index = re.nextRecordId();
				if(((PackageObject)po).intId == _goodsID) {
					return index;
				}
			}
		} catch (Exception var6) {
		}
		return 1;
	}
	public static boolean deletRecord(String _rmsName) {
		boolean seccuss = false;
		try {
			RecordStore.deleteRecordStore(_rmsName);
			seccuss = true;
		} catch (RecordStoreFullException var3) {
			var3.printStackTrace();
		} catch (RecordStoreNotFoundException var4) {
		} catch (RecordStoreException var5) {
			var5.printStackTrace();
		}
		return seccuss;
	}
}