package storage;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.util.Vector;
import javax.microedition.rms.RecordStoreException;
class Record {
	private static final String CLASS_NAME = "Record";
	int recordId;
	int multiplexer;
	int size;
	byte[][] items;
	boolean dirty;
	public Record(int recordId, int multiplexer) {
		this.recordId = recordId;
		this.multiplexer = multiplexer;
		this.items = new byte[multiplexer][];
	}
	public String getSerializableClassName() {
		return "bm.storage.Record";
	}
	public int getRecordId() {
		return this.recordId;
	}
	public void setRecordId(int recordId) {
		this.recordId = recordId;
	}
	public void serialize(DataOutputStream out) throws Exception {
		try {
			out.writeByte(1);
			out.writeInt(this.multiplexer);
			out.writeInt(this.size);
			for(int i = 0; i < this.multiplexer; ++i) {
				this.writeNullableBlob(out, this.items[i]);
			}
		} catch (Exception var3) {
			throw var3;
		}
	}
	private void writeNullableBlob(DataOutputStream out, byte[] data) throws Exception {
		try {
			out.writeInt(data.length);
			for(int j = 0; j < data.length; ++j) {
				out.writeByte(data[j]);
			}
		} catch (Exception var4) {
			throw var4;
		}
	}
	private byte[] readNullableBlob(DataInputStream in) throws Exception {
		byte[] data = (byte[])null;
		try {
			int dataLength = in.readInt();
			if(dataLength > 0) {
				data = new byte[dataLength];
				for(int j = 0; j < data.length; ++j) {
					data[j] = in.readByte();
				}
			}
			return data;
		} catch (Exception var5) {
			throw var5;
		}
	}
	public void deserialize(DataInputStream in) throws RecordStoreException, Exception {
		try {
			in.readByte();
			this.multiplexer = in.readInt();
			if(this.multiplexer >= 1 && this.multiplexer <= 100) {
				this.size = in.readInt();
				if(this.size >= 0 && this.size <= this.multiplexer) {
					if(this.items == null || this.items.length != this.multiplexer) {
						this.items = new byte[this.multiplexer][];
					}
					for(int i = 0; i < this.multiplexer; ++i) {
						this.items[i] = this.readNullableBlob(in);
					}
				} else {
					throw new RecordStoreException("15153Bad multiplexed record (size too large)");
				}
			} else {
				throw new RecordStoreException("15153Bad multiplexed record (invalid multiplexer)");
			}
		} catch (RecordStoreException var3) {
			throw var3;
		} catch (Exception var4) {
			throw var4;
		}
	}
	public void set(int index, byte[] data, int offset, int length) throws Exception {
		if(index >= 0 && index < this.multiplexer) {
			if(this.items[index] == null) {
				++this.size;
			}
			this.items[index] = new byte[length];
			System.arraycopy(data, offset, this.items[index], 0, length);
			this.dirty = true;
		} else {
			throw new Exception("15150");
		}
	}
	public boolean isDirty() {
		return this.dirty;
	}
	public void setDirty(boolean dirty) {
		this.dirty = dirty;
	}
	public void delete(int index) throws Exception {
		if(index >= 0 && index < this.multiplexer) {
			if(this.items[index] != null) {
				--this.size;
			}
			this.items[index] = null;
			this.dirty = true;
		} else {
			throw new Exception("15151");
		}
	}
	public byte[] get(int index) throws Exception {
		if(index >= 0 && index < this.multiplexer) {
			return this.items[index];
		} else {
			throw new Exception("15152");
		}
	}
	public int getSize(int index) throws Exception {
		if(index >= 0 && index < this.multiplexer) {
			return this.items[index] != null ? this.items[index].length : 0;
		} else {
			throw new Exception("15152");
		}
	}
	public Vector getValidIds(int baseId) {
		Vector list = new Vector(this.multiplexer);
		for(int i = 0; i < this.multiplexer; ++i) {
			if(this.items[i] != null) {
				list.addElement(new Integer(baseId + i));
			}
		}
		return list;
	}
	public String toString() {
		StringBuffer buffer = new StringBuffer();
		buffer.append("Record{").append("recordId=").append(this.recordId).append(", multiplexer=").append(this.multiplexer).append(", size=").append(this.size).append(", items={");
		for(int i = 0; i < this.multiplexer; ++i) {
			if(i > 0) {
				buffer.append(", ");
			}
			buffer.append(this.items[i] != null ? this.items[i].length : 0);
		}
		buffer.append("}, dirty=").append(this.dirty).append('}');
		return buffer.toString();
	}
	public boolean isNull(int offset) {
		if(offset > -1 && offset < this.multiplexer) {
			return this.items[offset] == null;
		} else {
			throw new IllegalArgumentException("Record.isNull( " + offset + ")");
		}
	}
}