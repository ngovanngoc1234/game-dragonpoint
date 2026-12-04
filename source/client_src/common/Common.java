package common;
import base.Param;
import java.util.Random;
import means.DebugFrame;
public class Common {
	private static Common s_common_instance;
	private Common() {
	}
	public static Common getInstance() {
		if(s_common_instance == null) {
			s_common_instance = new Common();
		}
		return s_common_instance;
	}
	public static int readIntFromByte(byte[] array, int from) {
		int int24 = (array[from++] & 255) << 24;
		int int16 = (array[from++] & 255) << 16;
		int int8 = (array[from++] & 255) << 8;
		int int0 = array[from++] & 255;
		return int24 + int16 + int8 + int0;
	}
	public static byte[] getByteArrayFromInt(int val) {
		byte[] bytArray = new byte[]{(byte)(val << 24 & 255), (byte)(val << 16 & 255), (byte)(val << 8 & 255), (byte)(val << 0 & 255)};
		return bytArray;
	}
	public short readShortFromByte(byte[] array, int from) {
		int int8 = (array[from++] & 255) << 8;
		int int0 = array[from++] & 255;
		return (short)(int8 + int0);
	}
	public void delByteArrayNumBytes(byte[] array, int from, int num) {
		int length = array.length;
		byte[] newarray = new byte[length - num];
		System.arraycopy(array, 0, newarray, 0, from);
		System.arraycopy(array, from + num + 1, newarray, from + 1, length - num - from - 1);
	}
	public static long pow(int val, int mi) {
		long tmpRes = 1L;
		for(int i = 0; i < mi; ++i) {
			tmpRes *= (long)val;
		}
		return tmpRes;
	}
	public int strSub(String str) {
		String resStr = str.substring(1, str.length());
		return Integer.parseInt(resStr);
	}
	public static int getRandom(int from, int to) {
		Random random = new Random(System.currentTimeMillis());
		int k = random.nextInt();
		int j = Math.abs(k % (to - from)) + from;
		return j;
	}
	public static int Max(int[] array) {
		if(array != null && array.length != 0) {
			int maxVal = array[0];
			for(int i = 0; i < array.length; ++i) {
				maxVal = Math.max(array[i], maxVal);
			}
			return maxVal;
		} else {
			DebugFrame.getInstance().logIn("Error! 取大数组错误！");
			return -1;
		}
	}
	public static boolean judgeIsInterrupt(int _jx, int _w, int _jy, int _h) {
		int[] rect = new int[]{Param.getInstance().CAMERAX, Param.getInstance().CAMERAY, Param.getInstance().shtMapMaxWidth, Param.getInstance().shtMapMaxHeight};
		return judgeIsInterrupt(rect, _jx, _w, _jy, _h, 0);
	}
	public static boolean judgeIsInterrupt(int[] rect, int _jx, int _w, int _jy, int _h, int _extra) {
		int rectX = rect[0];
		int rectY = rect[1];
		int rectW = rect[2];
		int rectH = rect[3];
		return _jx >= rectX - _w / 2 - _extra && _jx <= rectX + rectW + _w / 2 + _extra && _jy >= rectY - _h / 2 - _extra && _jy <= rectY + rectH + _h / 2 + _extra;
	}
	public static String strFormat(int data, int bitNumber) {
		String str;
		for(str = String.valueOf(data); str.length() < bitNumber; str = "0" + str) {
		}
		return str;
	}
	public static boolean isUnicodeExist(String txt) {
		if(txt != null) {
			char[] charArray = txt.toCharArray();
			for(int i = 0; i < charArray.length; ++i) {
				int charVal = charArray[i];
				if((charVal < '0' || charVal > '9') && (charVal < 'A' || charVal > 'Z') && (charVal < 'a' || charVal > 'z')) {
					return true;
				}
			}
		}
		return false;
	}
}