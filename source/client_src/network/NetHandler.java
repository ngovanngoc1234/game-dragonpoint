package network;
import java.io.ByteArrayOutputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.util.Vector;
public class NetHandler {
	public static final byte HTTP = 1;
	public static final byte SOCKET = 2;
	private static final String TAIL = "dataend";
	private static final String ENCODE = "UTF-8";
	private static final byte[] ascii = new byte[]{48, 49, 50, 51, 52, 53, 54, 55, 56, 57, 65, 66, 67, 68, 69, 70};
	public static int MAX_PAK_NUM = 3;
	public static int sessionId = 1;
	public static int gameId;
	private static byte[] heartbeat;
	private static Vector mesgQueue;
	private static ByteArrayOutputStream baos;
	private static DataOutputStream dos;
	static {
		mesgQueue = new Vector(MAX_PAK_NUM, 1);
		baos = new ByteArrayOutputStream();
		dos = new DataOutputStream(baos);
	}
	public static void reNetHandler() {
		mesgQueue = new Vector(MAX_PAK_NUM, 1);
		baos = new ByteArrayOutputStream();
		dos = new DataOutputStream(baos);
	}
	public static void add(byte[] _message) {
		synchronized(mesgQueue) {
			int length = _message.length - 2;
			short2Bytes((short)length, _message, 0);
			mesgQueue.addElement(_message);
		}
	}
	public static byte[] send(byte _netType) throws Exception {
		if(_netType == 2) {
			return pack();
		} else if(_netType != 1) {
			throw new NullPointerException("wrong nettype value!");
		} else {
			byte[] src = pack();
			byte[] dest = new byte[src.length * 2];
			for(int i = 0; i < src.length; ++i) {
				encode(dest, src, i);
			}
			String sendData = new String(dest);
			sendData = sendData + "dataend";
			return sendData.getBytes("ISO-8859-1");
		}
	}
	private static byte[] pack() throws IOException {
		try {
			byte[] bytes = (byte[])null;
			byte[] var5;
			synchronized(mesgQueue) {
				if(mesgQueue.size() == 0) {
					if(heartbeat == null) {
						dos.writeShort(10);
						dos.writeByte(gameId);
						dos.writeInt(sessionId);
						dos.writeByte(1);
						dos.writeShort(2);
						dos.writeShort(2049);
						baos.flush();
						heartbeat = baos.toByteArray();
					}
					var5 = heartbeat;
					return var5;
				}
				dos.writeShort(0);
				dos.writeByte(gameId);
				dos.writeInt(sessionId);
				int num = Math.min(MAX_PAK_NUM, mesgQueue.size());
				dos.writeByte(num);
				int length = 0;
				while(true) {
					if(length >= num) {
						baos.flush();
						bytes = baos.toByteArray();
						length = bytes.length - 2;
						short2Bytes((short)length, bytes, 0);
						break;
					}
					bytes = (byte[])mesgQueue.firstElement();
					dos.write(bytes);
					mesgQueue.removeElementAt(0);
					++length;
				}
			}
			var5 = bytes;
			return var5;
		} finally {
			baos.reset();
		}
	}
	private static void short2Bytes(short _input, byte[] _output, int _offset) {
		if(_output == null) {
			throw new NullPointerException("output array is null");
		} else if(_offset + 2 > _output.length) {
			throw new IndexOutOfBoundsException("offset or size of output array is not correct");
		} else {
			_output[_offset] = (byte)((_input & '\uff00') >> 8);
			_output[_offset + 1] = (byte)(_input & 255);
		}
	}
	private static void encode(byte[] _dest, byte[] _src, int i) {
		int j = _src[i];
		if(j < 0) {
			j += 256;
		}
		int k = j / 16;
		int l = j % 16;
		_dest[i * 2] = ascii[k];
		_dest[i * 2 + 1] = ascii[l];
	}
}