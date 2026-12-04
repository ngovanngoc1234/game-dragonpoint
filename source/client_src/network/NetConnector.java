package network;
public interface NetConnector {
	void start();
	void setParameter(String var1);
	void send(byte[] var1) throws Exception;
	byte[] receive() throws Exception;
	void close();
	void reload();
	boolean isRunning();
	void setRunning(boolean var1);
}