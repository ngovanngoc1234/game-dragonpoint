package storage;
import java.util.Vector;
import javax.microedition.rms.InvalidRecordIDException;
import javax.microedition.rms.RecordEnumeration;
import javax.microedition.rms.RecordStoreException;
public class StoreEnumeration {
	private Store store;
	private RecordEnumeration enumeration;
	private Vector buffer;
	public StoreEnumeration(Store store, RecordEnumeration enumeration) {
		this.store = store;
		this.enumeration = enumeration;
	}
	public boolean hasNext() throws Exception, RecordStoreException {
		this.feed();
		return this.buffer != null && this.buffer.size() > 0;
	}
	public int numRecords() {
		return this.store.getNumRecords();
	}
	public int nextId() throws Exception, RecordStoreException {
		this.feed();
		if(this.buffer != null && this.buffer.size() > 0) {
			Integer id = (Integer)this.buffer.firstElement();
			this.buffer.removeElementAt(0);
			return id.byteValue();
		} else {
			throw new Exception("15200");
		}
	}
	private void feed() throws Exception, RecordStoreException {
		try {
			while((this.buffer == null || this.buffer.size() == 0) && this.enumeration.hasNextElement()) {
				int id = this.enumeration.nextRecordId();
				this.buffer = this.store.mapValidRecordIds(id);
			}
		} catch (InvalidRecordIDException var2) {
			throw new InvalidRecordIDException(15201 + var2.getMessage());
		}
	}
	public byte[] next() throws Exception, RecordStoreException {
		return this.store.getRecord(this.nextId());
	}
	public void destroy() throws Exception, RecordStoreException {
		this.enumeration.destroy();
		this.store.close();
	}
}