package storage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.util.Enumeration;
import java.util.Hashtable;
import java.util.Vector;
import javax.microedition.rms.InvalidRecordIDException;
import javax.microedition.rms.RecordComparator;
import javax.microedition.rms.RecordFilter;
import javax.microedition.rms.RecordStore;
import javax.microedition.rms.RecordStoreException;
import javax.microedition.rms.RecordStoreFullException;
import javax.microedition.rms.RecordStoreNotFoundException;
import javax.microedition.rms.RecordStoreNotOpenException;
public class Store {
	public static final String CLASS_NAME = "Store";
	static Boolean useCompression;
	static boolean burstMode;
	private static Hashtable map = new Hashtable(10);
	RecordStore rs;
	Record currentRecord;
	private StoreInfo info;
	private int openCount;
	private Store.Listener listener;
	private Store.RecordLocator locator;
	public static boolean useCompression() {
		if(useCompression == null) {
			long rsSizeLimit = getRecordStoreSizeAvailable();
			useCompression = new Boolean(rsSizeLimit > 0L && rsSizeLimit < 1000000L);
		}
		return useCompression.booleanValue();
	}
	public static long getRecordStoreSizeAvailable() {
		return 0L;
	}
	public Store(StoreInfo info) {
		this.info = info;
		this.locator = new Store.RecordLocator(info.multiplexer);
	}
	public static boolean exists(String name) {
		return StoreInfo.get(name) != null;
	}
	public static Store get(String name, int multiplexer) {
		Hashtable map = Store.map;
		if(map.containsKey(name)) {
			return (Store)map.get(name);
		} else {
			StoreInfo info = StoreInfo.get(name);
			if(info == null) {
				info = new StoreInfo(name, multiplexer);
			}
			Store store = new Store(info);
			map.put(name, store);
			return store;
		}
	}
	public static boolean recordStoreExists(String name) {
		String[] names = RecordStore.listRecordStores();
		if(names != null) {
			int count = names.length;
			for(int i = 0; i < count; ++i) {
				if(names[i].equals(name)) {
					return true;
				}
			}
		}
		return false;
	}
	public static synchronized void safeDeleteRecordStore(String name) throws RecordStoreException, Exception {
		safeCloseRecordStore(name);
		try {
			RecordStore.deleteRecordStore(name);
		} catch (RecordStoreNotFoundException var2) {
		} catch (RecordStoreException var3) {
			throw new RecordStoreException("15106/" + var3.getMessage());
		}
		map.remove(name);
		StoreInfo info = StoreInfo.get(name);
		if(info != null && info.recordId != null) {
			info.delete();
		}
	}
	public static synchronized void safeCloseRecordStore(String name) throws RecordStoreException, Exception {
		try {
			if(map.containsKey(name)) {
				Store store = (Store)map.get(name);
				store.flush();
				store.openCount = 0;
				store.rs = null;
			}
			RecordStore rs = RecordStore.openRecordStore(name, false);
			while(true) {
				try {
					rs.closeRecordStore();
				} catch (RecordStoreNotOpenException var3) {
					break;
				} catch (RecordStoreException var4) {
					throw new RecordStoreException("15107/" + var4.getMessage());
				}
			}
		} catch (RecordStoreNotFoundException var5) {
		} catch (RecordStoreException var6) {
			throw new RecordStoreException("15107/" + var6.getMessage());
		}
	}
	public static synchronized void smartShutdown() {
		Hashtable map = Store.map;
		int count = map.size();
		if(count > 0) {
			int index = 1;
			Enumeration i = map.elements();
			while(i.hasMoreElements()) {
				++index;
				Store store = (Store)i.nextElement();
				try {
					store.shutdown();
				} catch (Exception var6) {
					System.out.println("Error!! smartShutdown");
				}
			}
			map.clear();
		}
	}
	public static synchronized void shutdownAll() {
		String[] names = RecordStore.listRecordStores();
		if(names != null) {
			int count = names.length;
			for(int i = 0; i < count; ++i) {
				try {
					safeCloseRecordStore(names[i]);
				} catch (RecordStoreException var4) {
					System.out.println("Error!! smartShutdown:" + var4.getMessage());
				} catch (Exception var5) {
					System.out.println("Error!! smartShutdown:" + var5.getMessage());
				}
			}
		}
	}
	public Store.Listener getListener() {
		return this.listener;
	}
	public synchronized void setListener(Store.Listener listener) {
		this.listener = listener;
	}
	public boolean isDamaged() {
		return this.info.damaged;
	}
	public synchronized void setDamaged(boolean damaged) throws RecordStoreException, Exception {
		this.info.damaged = damaged;
		StoreInfo.flush();
	}
	public synchronized int addRecord(byte[] data) throws RecordStoreException, Exception {
		return this.addRecord(data, 0, data.length);
	}
	public synchronized int addRecord(byte[] data, int offset, int length) throws RecordStoreException, Exception {
		StoreInfo info = this.info;
		int assignedRecordId = info.nextId;
		Store.RecordLocator locator = this.locator;
		int var9;
		try {
			this.open();
			locator.translate(assignedRecordId);
			this.makeCurrent(locator.recordId, true);
			this.currentRecord.set(locator.offset, data, offset, length);
			if(!burstMode) {
				this.flush();
			}
			info.addRecord(length);
			var9 = assignedRecordId;
		} catch (RecordStoreException var13) {
			throw new RecordStoreException("15101/" + var13.getMessage());
		} catch (Exception var14) {
			throw new Exception("15101/" + var14.getMessage());
		} finally {
			this.close();
		}
		return var9;
	}
	private void makeCurrent(int recordId, boolean adding) throws RecordStoreException, Exception {
		if(this.currentRecord == null || this.currentRecord.getRecordId() != recordId) {
			if(this.currentRecord != null && this.currentRecord.getRecordId() > 0) {
				this.flush();
			}
			try {
				this.loadRecord(recordId, adding);
			} catch (RecordStoreException var4) {
				if(!adding) {
					throw var4;
				}
				this.currentRecord = new Record(recordId, this.info.multiplexer);
			}
		}
		if(this.currentRecord == null) {
			this.currentRecord = new Record(recordId, this.info.multiplexer);
		}
	}
	private void loadRecord(int recordId, boolean adding) throws RecordStoreException, Exception {
		try {
			byte[] data = this.rs.getRecord(recordId);
			ByteArrayInputStream bais = new ByteArrayInputStream(data);
			DataInputStream in = new DataInputStream(useCompression() ? bais : bais);
			if(this.currentRecord == null) {
				this.currentRecord = new Record(recordId, this.info.multiplexer);
			} else {
				this.currentRecord.setRecordId(recordId);
			}
			this.currentRecord.deserialize(in);
		} catch (InvalidRecordIDException var6) {
			this.currentRecord = null;
			if(!adding) {
				throw new InvalidRecordIDException("15111/" + var6.getMessage());
			}
		} catch (RecordStoreException var7) {
			this.currentRecord = null;
			throw new RecordStoreException("15111/" + var7.getMessage());
		}
	}
	public synchronized void flush() throws RecordStoreException, Exception {
		if(this.currentRecord != null && this.currentRecord.isDirty()) {
			ByteArrayOutputStream baos = new ByteArrayOutputStream();
			DataOutputStream out = new DataOutputStream(baos);
			try {
				this.open();
				this.currentRecord.serialize(out);
				out.flush();
				byte[] data = baos.toByteArray();
				if(this.currentRecord.getRecordId() > 0 && this.currentRecord.getRecordId() < this.rs.getNextRecordID()) {
					this.rs.setRecord(this.currentRecord.getRecordId(), data, 0, data.length);
				} else {
					this.currentRecord.setRecordId(this.rs.addRecord(data, 0, data.length));
				}
				this.currentRecord.setDirty(false);
			} catch (RecordStoreFullException var8) {
				throw new RecordStoreFullException("15102/" + var8.getMessage());
			} catch (Exception var9) {
				throw new Exception("15102/" + var9.getMessage());
			} finally {
				this.close();
			}
		}
	}
	public synchronized void close() throws RecordStoreException {
		RecordStore rs = this.rs;
		int openCount = this.openCount;
		if(openCount > 0) {
			--openCount;
			if(openCount < 0) {
				openCount = 0;
			}
			if(openCount == 0) {
				try {
					if(rs != null) {
						this.flush();
						rs.closeRecordStore();
					}
				} catch (RecordStoreNotOpenException var8) {
				} catch (Exception var9) {
					throw new RecordStoreException("15107/" + var9.getMessage());
				} finally {
					this.rs = null;
					if(this.listener != null) {
						this.listener.rsClose();
					}
				}
			}
			this.openCount = openCount;
		}
	}
	public synchronized void open() throws RecordStoreException, Exception {
		this.open(true);
	}
	public synchronized void open(boolean createIfNecessary) throws Exception, RecordStoreFullException {
		if(this.rs == null) {
			this.openCount = 0;
		}
		if(this.openCount == 0) {
			try {
				this.rs = RecordStore.openRecordStore(this.info.name, createIfNecessary);
			} catch (RecordStoreFullException var3) {
				throw new RecordStoreFullException(15100 + var3.getMessage());
			} catch (RecordStoreException var4) {
				throw new RecordStoreException(15100 + var4.getMessage());
			}
		}
		++this.openCount;
	}
	public String getName() {
		return this.info.name;
	}
	public synchronized void shutdown() throws RecordStoreException, Exception {
		this.flush();
		RecordStore rs = this.rs;
		if(rs != null) {
			while(true) {
				try {
					rs.closeRecordStore();
				} catch (RecordStoreNotOpenException var3) {
					this.openCount = 0;
					this.rs = null;
					if(this.listener != null) {
						this.listener.rsClose();
					}
					break;
				} catch (RecordStoreException var4) {
					System.out.println("Error!!shutdown");
				}
			}
		}
	}
	public synchronized void drop() throws Exception, RecordStoreException {
		String name = this.info.name;
		short multiplexer = this.info.multiplexer;
		this.shutdown();
		safeDeleteRecordStore(this.info.name);
		if(this.info != null) {
			this.info.delete();
			this.info = new StoreInfo(name, multiplexer);
		}
	}
	public long getLastModified() {
		return this.info.lastModified;
	}
	public int getNextRecordId() {
		return this.info.nextId;
	}
	public synchronized void deleteRecord(int recordId) throws Exception, InvalidRecordIDException, RecordStoreException {
		try {
			this.open();
			Store.RecordLocator locator = this.locator;
			locator.translate(recordId);
			this.makeCurrent(locator.recordId, false);
			if(this.currentRecord.isNull(locator.offset)) {
				throw new InvalidRecordIDException(15103 + Integer.toString(recordId));
			}
			int length = this.currentRecord.getSize(locator.offset);
			this.currentRecord.delete(locator.offset);
			this.flush();
			if(this.currentRecord.size == 0 && this.currentRecord.getRecordId() < this.rs.getNextRecordID() - 1) {
				this.rs.deleteRecord(this.currentRecord.getRecordId());
				this.currentRecord = null;
			}
			this.info.deleteRecord(length);
		} catch (InvalidRecordIDException var9) {
			throw new InvalidRecordIDException(15103 + var9.getMessage());
		} catch (RecordStoreException var10) {
			throw new RecordStoreException(15103 + var10.getMessage());
		} catch (Exception var11) {
			throw new Exception(15103 + var11.getMessage());
		} finally {
			this.close();
		}
	}
	public synchronized byte[] getRecord(int recordId) throws Exception, RecordStoreException {
		byte[] var4;
		try {
			this.open();
			Store.RecordLocator locator = this.locator;
			locator.translate(recordId);
			this.makeCurrent(locator.recordId, false);
			var4 = this.currentRecord.get(locator.offset);
		} catch (InvalidRecordIDException var8) {
			throw var8;
		} catch (Exception var9) {
			throw new Exception(15103 + var9.getMessage());
		} finally {
			this.close();
		}
		return var4;
	}
	public synchronized int getRecord(int recordId, byte[] buffer, int offset) throws Exception, RecordStoreException {
		byte[] data = this.getRecord(recordId);
		System.arraycopy(data, 0, buffer, offset, data.length);
		return data.length;
	}
	public synchronized int getRecordSize(int recordId) throws Exception, RecordStoreException {
		int var4;
		try {
			this.open();
			Store.RecordLocator locator = this.locator;
			locator.translate(recordId);
			this.makeCurrent(locator.recordId, false);
			if(this.currentRecord.isNull(locator.offset)) {
				throw new Exception(15110 + Integer.toString(recordId));
			}
			var4 = this.currentRecord.getSize(locator.offset);
		} catch (Exception var7) {
			throw new Exception(15110 + Integer.toString(recordId));
		} finally {
			this.close();
		}
		return var4;
	}
	public int getNumRecords() {
		return this.info.count;
	}
	public StoreEnumeration enumerateRecords() throws Exception, RecordStoreException {
		try {
			this.open();
			return new StoreEnumeration(this, this.rs.enumerateRecords((RecordFilter)null, (RecordComparator)null, false));
		} catch (RecordStoreException var2) {
			throw var2;
		} catch (Exception var3) {
			throw new Exception(15105 + var3.getMessage());
		}
	}
	public int getMultiplexer() {
		return this.info.multiplexer;
	}
	synchronized Vector mapValidRecordIds(int recordId) throws Exception, RecordStoreException {
		Vector var4;
		try {
			this.open();
			this.makeCurrent(recordId, false);
			int id;
			if(this.info.multiplexer > 1) {
				id = (recordId - 1) * this.info.multiplexer + 1;
			} else {
				id = recordId;
			}
			var4 = this.currentRecord.getValidIds(id);
		} catch (RecordStoreException var8) {
			throw new RecordStoreException(15104 + var8.getMessage());
		} catch (Exception var9) {
			throw new Exception(15104 + var9.getMessage());
		} finally {
			this.close();
		}
		return var4;
	}
	public static boolean isBurstMode() {
		return burstMode;
	}
	public static synchronized void setBurstMode(boolean burstMode) throws RecordStoreException, Exception {
		if(Store.burstMode != burstMode) {
			Store.burstMode = burstMode;
			if(!burstMode) {
				StoreInfo.flush();
			}
		}
	}
	public long getSize() {
		return this.info.size;
	}
	public synchronized void packCopy() throws Exception, RecordStoreException {
		this.shutdown();
		this.open();
		RecordStore pack = null;
		try {
			byte[] empty = new byte[1];
			pack = RecordStore.openRecordStore(this.info.name + "_bak", true);
			int count = this.rs.getNextRecordID();
			int i;
			byte[] data;
			for(i = 1; i < count; ++i) {
				try {
					data = this.rs.getRecord(i);
					pack.addRecord(data, 0, data.length);
				} catch (InvalidRecordIDException var19) {
					pack.addRecord(empty, 0, 1);
					pack.deleteRecord(i);
				}
			}
			this.drop();
			this.open();
			for(i = 1; i < count; ++i) {
				try {
					data = pack.getRecord(i);
					this.rs.addRecord(data, 0, data.length);
				} catch (InvalidRecordIDException var18) {
					this.rs.addRecord(empty, 0, 1);
					this.rs.deleteRecord(i);
				}
			}
		} catch (RecordStoreException var20) {
			throw new RecordStoreException(15109 + var20.getMessage());
		} finally {
			if(pack != null) {
				try {
					pack.closeRecordStore();
				} catch (Exception var17) {
				}
				try {
					RecordStore.deleteRecordStore(this.info.name + "_bak");
				} catch (Exception var16) {
				}
			}
		}
	}
	public void setRecord(int recordId, byte[] data) throws Exception, RecordStoreException {
		this.setRecord(recordId, data, 0, data.length);
	}
	public synchronized void setRecord(int recordId, byte[] data, int offset, int length) throws Exception, RecordStoreException {
		try {
			this.open();
			Store.RecordLocator locator = this.locator;
			locator.translate(recordId);
			this.makeCurrent(locator.recordId, false);
			if(this.currentRecord.isNull(locator.offset)) {
				throw new RecordStoreException(15112 + Integer.toString(recordId));
			}
			int currentSize = this.currentRecord.getSize(locator.offset);
			this.currentRecord.set(locator.offset, data, offset, length);
			if(!burstMode) {
				this.flush();
			}
			this.info.updateRecord(length - currentSize);
		} catch (RecordStoreException var11) {
			throw new RecordStoreException("15103/" + var11.getMessage());
		} catch (Exception var12) {
			throw new Exception("15103/" + var12.getMessage());
		} finally {
			this.close();
		}
	}
	public static void stopStoreSystem() {
		try {
			StoreInfo.flush();
		} catch (RecordStoreException var1) {
		} catch (Exception var2) {
		}
	}
	public static void startStoreSystem() {
		StoreInfo.load();
	}
	public interface Listener {
		void rsOpen();
		void rsClose();
	}
	private class RecordLocator {
		int multiplexer;
		int recordId;
		int offset;
		public RecordLocator(int multiplexer) {
			this.multiplexer = multiplexer;
		}
		public void translate(int id) {
			int multiplexer = this.multiplexer;
			if(multiplexer > 1) {
				int zeroBasedId = id - 1;
				this.recordId = zeroBasedId / multiplexer + 1;
				this.offset = zeroBasedId % multiplexer;
			} else {
				this.recordId = id;
				this.offset = 0;
			}
		}
		public String toString() {
			return "RecordLocator{multiplexer=" + this.multiplexer + ", recordId=" + this.recordId + ", offset=" + this.offset + '}';
		}
	}
}