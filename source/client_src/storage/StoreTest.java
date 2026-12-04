package storage;
import javax.microedition.rms.InvalidRecordIDException;
import javax.microedition.rms.RecordStore;
public class StoreTest {
	public static void testStoreBurst2() {
		try {
			Store store = Store.get("test2burst", 2);
			Store.setBurstMode(true);
			store.open(true);
			store.addRecord(createTestData(200, (byte)1));
			store.addRecord(createTestData(100, (byte)2));
			store.addRecord(createTestData(100, (byte)3));
			store.addRecord(createTestData(100, (byte)4));
			store.addRecord(createTestData(100, (byte)5));
			store.addRecord(createTestData(100, (byte)6));
			store.addRecord(createTestData(100, (byte)7));
			store.addRecord(createTestData(100, (byte)8));
			store.addRecord(createTestData(100, (byte)9));
			store.addRecord(createTestData(100, (byte)10));
			Store.setBurstMode(false);
			store.close();
		} catch (Exception var1) {
			var1.printStackTrace();
		}
	}
	public static void testStore2() {
		try {
			Store store = Store.get("test2", 2);
			store.open(true);
			store.addRecord(createTestData(200, (byte)1));
			store.addRecord(createTestData(100, (byte)2));
			store.addRecord(createTestData(100, (byte)3));
			store.addRecord(createTestData(100, (byte)4));
			store.addRecord(createTestData(100, (byte)5));
			store.addRecord(createTestData(100, (byte)6));
			store.addRecord(createTestData(100, (byte)7));
			store.addRecord(createTestData(100, (byte)8));
			store.addRecord(createTestData(100, (byte)9));
			store.addRecord(createTestData(100, (byte)10));
			store.setRecord(2, createTestData(150, (byte)2));
			store.setRecord(4, createTestData(91, (byte)4));
			store.deleteRecord(3);
			store.deleteRecord(9);
			store.close();
		} catch (Exception var1) {
			var1.printStackTrace();
		}
	}
	public static void testStoreBurst1() {
		try {
			Store store = Store.get("test1burst", 1);
			Store.setBurstMode(true);
			store.open(true);
			store.addRecord(createTestData(200, (byte)1));
			store.addRecord(createTestData(100, (byte)2));
			store.addRecord(createTestData(100, (byte)3));
			store.addRecord(createTestData(100, (byte)4));
			store.addRecord(createTestData(100, (byte)5));
			store.addRecord(createTestData(100, (byte)6));
			store.addRecord(createTestData(100, (byte)7));
			store.addRecord(createTestData(100, (byte)8));
			store.addRecord(createTestData(100, (byte)9));
			store.addRecord(createTestData(100, (byte)10));
			Store.setBurstMode(false);
			store.close();
		} catch (Exception var1) {
			var1.printStackTrace();
		}
	}
	public static void testInitialGetRecordSize() {
		Store store = Store.get("testInitialGetRS", 1);
		try {
			byte[] data = createTestData(10, (byte)1);
			RecordStore rs = RecordStore.openRecordStore("testInitialGetRS", true);
			rs.addRecord(data, 0, data.length);
			rs.closeRecordStore();
			store.open(true);
			try {
				store.getRecordSize(1);
			} catch (Exception var4) {
			}
		} catch (Exception var5) {
			var5.printStackTrace();
		}
	}
	public static void testInitialGetSet() {
		Store store = Store.get("testInitialGetSet", 1);
		try {
			store.open(true);
			try {
				store.getRecord(1);
			} catch (InvalidRecordIDException var3) {
			}
			try {
				store.setRecord(1, createTestData(10, (byte)1));
			} catch (InvalidRecordIDException var2) {
			}
		} catch (Exception var4) {
			var4.printStackTrace();
		}
	}
	public static void testInitialSet() {
		Store store = Store.get("testInitialSet", 1);
		try {
			store.open(true);
			try {
				store.setRecord(1, createTestData(10, (byte)1));
			} catch (InvalidRecordIDException var2) {
			}
			store.addRecord(createTestData(200, (byte)1));
		} catch (Exception var3) {
			var3.printStackTrace();
		}
	}
	public static void testStore1() {
		try {
			Store store = Store.get("test1", 1);
			store.open(true);
			store.addRecord(createTestData(200, (byte)1));
			store.addRecord(createTestData(100, (byte)2));
			store.addRecord(createTestData(100, (byte)3));
			store.addRecord(createTestData(100, (byte)4));
			store.addRecord(createTestData(100, (byte)5));
			store.addRecord(createTestData(100, (byte)6));
			store.addRecord(createTestData(100, (byte)7));
			store.addRecord(createTestData(100, (byte)8));
			store.addRecord(createTestData(100, (byte)9));
			store.addRecord(createTestData(100, (byte)10));
			store.setRecord(2, createTestData(150, (byte)2));
			store.setRecord(4, createTestData(91, (byte)4));
			store.deleteRecord(3);
			store.deleteRecord(9);
			store.close();
		} catch (Exception var1) {
			var1.printStackTrace();
		}
	}
	private static byte[] createTestData(int length, byte fill) {
		byte[] set = new byte[length];
		for(int i = 0; i < length; ++i) {
			set[i] = fill;
		}
		return set;
	}
}