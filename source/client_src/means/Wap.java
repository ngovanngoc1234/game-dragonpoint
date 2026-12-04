package means;
import javax.microedition.io.ConnectionNotFoundException;
import javax.microedition.midlet.MIDlet;
public class Wap {
	public static void wapView(MIDlet mid, String strURL) {
		try {
			mid.platformRequest(strURL);
		} catch (ConnectionNotFoundException var3) {
			var3.printStackTrace();
		}
	}
}