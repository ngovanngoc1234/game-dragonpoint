package storage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.util.Enumeration;
import java.util.Hashtable;
import javax.microedition.rms.RecordComparator;
import javax.microedition.rms.RecordEnumeration;
import javax.microedition.rms.RecordFilter;
import javax.microedition.rms.RecordStore;
import javax.microedition.rms.RecordStoreException;
public class StoreInfo {
	static final String RS_NAME = "sys_store_info";
	static Hashtable cache;
	private static ByteArrayOutputStream baos;
	private static DataOutputStream out;
	String name;
	int count;
	long size;
	int nextId = 1;
	short multiplexer = 1;
	long lastModified;
	Integer recordId;
	boolean dirty;
	boolean damaged;
	static {
		load();
	}
	static synchronized void flush() throws RecordStoreException, Exception {
		Exception e = null;
		Enumeration i = cache.elements();
		while(i.hasMoreElements()) {
			StoreInfo info = (StoreInfo)i.nextElement();
			if(info.dirty) {
				try {
					info.save();
				} catch (Exception var4) {
					e = new Exception(15250 + var4.getMessage());
				}
			}
		}
		if(e != null) {
			throw e;
		}
	}
	static synchronized void load() {
		RecordStore rs = null;
		RecordEnumeration re = null;
		byte[] buffer = new byte[256];
		try {
			rs = RecordStore.openRecordStore("sys_store_info", true);
			cache = new Hashtable(rs.getNumRecords());
			re = rs.enumerateRecords((RecordFilter)null, (RecordComparator)null, false);
			while(re.hasNextElement()) {
				int recordId = re.nextRecordId();
				int recordSize = rs.getRecordSize(recordId);
				if(buffer.length < recordSize) {
					buffer = new byte[recordSize + 64];
				}
				rs.getRecord(recordId, buffer, 0);
				StoreInfo info = new StoreInfo();
				info.deserialize(new DataInputStream(new ByteArrayInputStream(buffer)));
				info.recordId = new Integer(recordId);
				cache.put(info.name, info);
			}
		} catch (RecordStoreException var21) {
			System.out.println("Error!! smartShutdown:" + var21.getMessage());
		} catch (Exception var22) {
			System.out.println("Error!! smartShutdown:" + var22.getMessage());
		} finally {
			if(re != null) {
				try {
					re.destroy();
				} catch (Exception var20) {
				}
			}
			if(rs != null) {
				try {
					rs.closeRecordStore();
				} catch (Exception var19) {
				}
			}
		}
	}
	public static StoreInfo get(String name) {
		return (StoreInfo)cache.get(name);
	}
	public static synchronized void set(StoreInfo info) throws RecordStoreException, Exception {
		StoreInfo current = (StoreInfo)cache.get(info.name);
		if(current != null) {
			info.recordId = current.recordId;
		}
		info.save();
		if(current != null) {
			cache.put(info.name, info);
		}
		flush();
	}
	public StoreInfo() {
	}
	public StoreInfo(String name) {
		this.name = name;
		cache.put(name, this);
	}
	public StoreInfo(String name, short multiplexer) {
		this.name = name;
		this.multiplexer = multiplexer;
		cache.put(name, this);
	}
	public StoreInfo(String name, int multiplexer) {
		this.name = name;
		this.multiplexer = (short)multiplexer;
		cache.put(name, this);
	}
	public String getSerializableClassName() {
		return "bm.storage.StoreInfo";
	}
	public void serialize(DataOutputStream out) throws Exception {
		out.writeByte(2);
		out.writeUTF(this.name);
		out.writeInt(this.count);
		out.writeLong(this.size);
		out.writeInt(this.nextId);
		out.writeShort(this.multiplexer);
		out.writeLong(this.lastModified);
		out.writeBoolean(this.damaged);
	}
	public void deserialize(DataInputStream in) throws Exception {
		byte version = in.readByte();
		this.name = in.readUTF();
		this.count = in.readInt();
		this.size = in.readLong();
		this.nextId = in.readInt();
		this.multiplexer = in.readShort();
		this.lastModified = in.readLong();
		if(version > 1) {
			this.damaged = in.readBoolean();
		} else {
			this.damaged = false;
		}
	}
	public void addRecord(int length) throws Exception, RecordStoreException {
		++this.count;
		this.size += (long)length;
		++this.nextId;
		this.lastModified = System.currentTimeMillis();
		this.dirty = true;
		if(!Store.burstMode) {
			this.save();
		}
	}
	public void save() throws Exception, RecordStoreException {
		RecordStore rs = null;
		try {
			rs = RecordStore.openRecordStore("sys_store_info", true);
			if(out != null) {
				baos.reset();
			} else {
				baos = new ByteArrayOutputStream();
				out = new DataOutputStream(baos);
			}
			this.serialize(out);
			byte[] data = baos.toByteArray();
			if(this.recordId != null) {
				rs.setRecord(this.recordId.byteValue(), data, 0, data.length);
			} else {
				this.recordId = new Integer(rs.addRecord(data, 0, data.length));
				cache.put(this.name, this);
			}
			this.dirty = false;
		} catch (RecordStoreException var11) {
		} finally {
			if(rs != null) {
				try {
					rs.closeRecordStore();
				} catch (Exception var10) {
				}
			}
		}
	}
	public void delete() {
		if(this.recordId != null) {
			RecordStore rs = null;
			try {
				rs = RecordStore.openRecordStore("sys_store_info", true);
				rs.deleteRecord(this.recordId.byteValue());
			} catch (RecordStoreException var11) {
			} finally {
				if(rs != null) {
					try {
						rs.closeRecordStore();
					} catch (Exception var10) {
					}
				}
			}
		}
		cache.remove(this.name);
	}
	public void deleteRecord(int length) throws Exception {
		--this.count;
		this.lastModified = System.currentTimeMillis();
		this.size -= (long)length;
		this.dirty = true;
		if(!Store.burstMode) {
			this.save();
		}
	}
	public void updateRecord(int difference) throws Exception, RecordStoreException {
		this.size += (long)difference;
		this.lastModified = System.currentTimeMillis();
		this.dirty = true;
		if(!Store.burstMode) {
			this.save();
		}
	}
	public boolean equals(Object o) {
		if(this == o) {
			return true;
		} else if(o != null && this.getClass() == o.getClass()) {
			StoreInfo storeInfo = (StoreInfo)o;
			if(this.count != storeInfo.count) {
				return false;
			} else if(this.lastModified != storeInfo.lastModified) {
				return false;
			} else if(this.multiplexer != storeInfo.multiplexer) {
				return false;
			} else if(this.nextId != storeInfo.nextId) {
				return false;
			} else if(this.size != storeInfo.size) {
				return false;
			} else {
				return this.name.equals(storeInfo.name);
			}
		} else {
			return false;
		}
	}
	public int hashCode() {
		int result = this.name.hashCode();
		result = 31 * result + this.count;
		result = 31 * result + (int)(this.size ^ this.size >>> 32);
		result = 31 * result + this.nextId;
		result = 31 * result + this.multiplexer;
		result = 31 * result + (int)(this.lastModified ^ this.lastModified >>> 32);
		return result;
	}
}