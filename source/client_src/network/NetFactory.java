package network;
public class NetFactory {
	public static final byte HTTP_CONNTION = 1;
	public static final byte SOCKET_CONNTION = 2;
	public static final byte SMS_CONNTION = 3;
	public static NetConnector getConntion(byte _type, String _URL) {
		NetConnector con = null;
		switch(_type) {
		case 1:
			con = HttpConntor.getInstance();
			((NetConnector)con).setParameter(_URL);
			break;
		case 2:
			con = SocketConnector.getInstance();
			((NetConnector)con).setParameter(_URL);
			break;
		case 3:
			con = SMSConnector.getInstance();
			((NetConnector)con).setParameter(_URL);
		}
		return (NetConnector)con;
	}
}