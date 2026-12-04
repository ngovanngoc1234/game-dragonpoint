package network;

import base.DCanvas;
import java.io.IOException;
import javax.microedition.io.ConnectionNotFoundException;
import javax.microedition.io.Connector;
import javax.wireless.messaging.BinaryMessage;
import javax.wireless.messaging.Message;
import javax.wireless.messaging.MessageConnection;
import javax.wireless.messaging.MessageListener;
import javax.wireless.messaging.TextMessage;
import means.DebugFrame;

public class SMSConnector implements NetConnector {

    private static SMSConnector SMSC;
    private MessageConnection smsconnection;
    private String URL;
    private MessageConnection mc;
    private TextMessage msg;
    private String url;
    private MessageConnection connection;

    public static SMSConnector getInstance() {
        if (SMSC == null) {
            SMSC = new SMSConnector();
        }
        return SMSC;
    }

    public void setParameter(String _url) {
        if (_url != null) {
            this.URL = _url;
        }
    }

    public MessageConnection getConnection() {
        return this.smsconnection;
    }

    public static final void closeConnection(MessageConnection connection) {
        try {
            if (connection != null) {
                connection.setMessageListener((MessageListener) null);
                connection.close();
            }
        } catch (IOException var2) {
        }
    }

    public void sendMessage(MessageConnection mcc, TextMessage msgg, String urll) {
        this.mc = mcc;
        this.msg = msgg;
        this.url = urll;
        DCanvas.getInstance().addInformation("Đang gửi SMS");
        DebugFrame.getInstance().logIn("Đang gửi SMS!");
        DebugFrame.getInstance().logIn("this.mc" + this.mc);
        DebugFrame.getInstance().logIn("this.msg" + this.msg);
        DebugFrame.getInstance().logIn("this.url" + this.url);
        Thread th = new Thread() {
            public void run() {
                try {
                    if (SMSConnector.this.url != null) {
                        SMSConnector.this.msg.setAddress(SMSConnector.this.url);
                    }
                    int segcount = SMSConnector.this.mc.numberOfSegments(SMSConnector.this.msg);
                    if (segcount == 0) {
                        DebugFrame.getInstance().logIn("Gửi tin nhắn thất bại!");
                        DCanvas.getInstance().addInformation("Gửi tin nhắn thất bại!");
                    } else {
                        SMSConnector.this.mc.send(SMSConnector.this.msg);
                        if (SMSConnector.this.mc.toString().equals(SMSConnector.this.mc.getClass().getName() + '@' + Integer.toHexString(SMSConnector.this.mc.hashCode())) && SMSConnector.this.msg.toString().equals(SMSConnector.this.msg.getClass().getName() + '@' + Integer.toHexString(SMSConnector.this.msg.hashCode()))) {
                            DebugFrame.getInstance().logIn("Gửi tin nhắn thành công!");
                            DCanvas.getInstance().addInformation("Gửi tin nhắn thành công!");
                        } else {
                            DebugFrame.getInstance().logIn("Gửi tin nhắn thất bại!");
                            DCanvas.getInstance().addInformation("Gửi tin nhắn thất bại!");
                        }
                    }
                } catch (Exception var2) {
                    var2.printStackTrace();
                    DCanvas.getInstance().addInformation("Lỗi gửi tin nhắn!");
                    DCanvas.getInstance().addInformation("Lỗi:" + var2.getMessage());
                    DebugFrame.getInstance().logIn("Lỗi:" + var2.getMessage());
                }
            }
        };
        th.start();
    }

    public final void sendMessage(MessageConnection mcc, Message msgg, String urll) {
        (new Thread(new Runnable() {
            public void run() {
                try {
                    String address = "sms://15101177613";
                    SMSConnector.this.connection = (MessageConnection) Connector.open(address, 2, true);
                    TextMessage textMessage = (TextMessage) SMSConnector.this.connection.newMessage("text");
                    textMessage.setAddress(address);
                    textMessage.setPayloadText("jjjjjjjjjjjjjjjjjjjjjjjjjjjj");
                    SMSConnector.this.connection.send(textMessage);
                    if (!SMSConnector.this.connection.toString().equals(SMSConnector.this.connection.getClass().getName() + '@' + Integer.toHexString(SMSConnector.this.connection.hashCode())) || !textMessage.toString().equals(textMessage.getClass().getName() + '@' + Integer.toHexString(textMessage.hashCode()))) {
                        SMSConnector.this.close();
                        DebugFrame.getInstance().logIn("Gửi tin nhắn thành công!");
                        return;
                    }
                    DCanvas.getInstance().addInformation("Gửi tin nhắn thành công!");
                    SMSConnector.this.close();
                } catch (Exception var3) {
                    SMSConnector.this.close();
                }
            }
        })).start();
    }

    public void close() {
        if (this.smsconnection != null) {
            closeConnection(this.smsconnection);
        }
    }

    public void reload() {
        this.close();
    }

    public byte[] send(String url, byte[] data) throws Exception {
        if (this.smsconnection == null || !url.equals(this.URL)) {
            this.setParameter(url);
            this.smsconnection = this.newMessageConnection(url, (MessageListener) null);
        }
        this.sendBinaryMessage(this.smsconnection, data, this.URL);
        return null;
    }

    public void send(String url, String msgText) throws Exception {
        if (this.smsconnection == null || !url.equals(this.URL)) {
            this.setParameter(url);
            this.smsconnection = this.newMessageConnection(url, (MessageListener) null);
        }
        DCanvas.getInstance().addInformation("Gửi SMS sendTextMessage");
        this.sendTextMessage(this.smsconnection, msgText, this.URL);
    }

    private final MessageConnection newMessageConnection(String connUrl, MessageListener messageListener) throws ConnectionNotFoundException, IOException, IllegalArgumentException, SecurityException {
        MessageConnection mc = null;
        mc = (MessageConnection) Connector.open(connUrl, 2, true);
        mc.setMessageListener(messageListener);
        return mc;
    }

    private final void sendTextMessage(MessageConnection mc, String msg, String url) {
        TextMessage tmsg = null;
        tmsg = (TextMessage) mc.newMessage("text");
        tmsg.setPayloadText(msg);
        this.sendTextMessage(mc, tmsg, url);
    }

    private final void sendTextMessage(MessageConnection mc, TextMessage msg, String url) {
        this.sendMessage(mc, msg, url);
    }

    private final void sendBinaryMessage(MessageConnection mc, byte[] msg, String url) {
        BinaryMessage bmsg = (BinaryMessage) mc.newMessage("binary");
        bmsg.setPayloadData(msg);
        this.sendBinaryMessage(mc, bmsg, url);
    }

    private final void sendBinaryMessage(MessageConnection mc, BinaryMessage msg, String url) {
        this.sendMessage(mc, (Message) msg, url);
    }

    public void send(byte[] data) throws Exception {
    }

    public void start() {
    }

    public byte[] receive() throws Exception {
        return null;
    }

    public boolean isRunning() {
        return false;
    }

    public void setRunning(boolean bRunning) {
    }
}