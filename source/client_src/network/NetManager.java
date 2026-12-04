package network;

import base.DCanvas;
import base.GameControl;
import base.Macro;
import base.Param;
import face.DialogUI;
import face.LandUI;
import java.io.ByteArrayOutputStream;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.util.Vector;
import javax.microedition.io.Connector;
import javax.microedition.io.HttpConnection;
import javax.wireless.messaging.MessageConnection;
import javax.wireless.messaging.TextMessage;
import means.DebugFrame;

public class NetManager {

    public boolean blnIsSend;
    public static NetManager NM;
    public NetConnector MC;
    public static Vector threadPool = new Vector(1, 1);
    public static ByteArrayOutputStream baos;
    public static DataOutputStream output;
    public static final short THREADTIME = 70;
    public long sendStartTime = 0L;
    public long endStartTime = 0L;
    public boolean blnTimeOut = false;
    public boolean blnTryReConn = false;
    public boolean blnExitGame;
    public boolean blnSendHeart;
    public short shtHeartTimeMax = 6000;
    public short shtHeartTime;
    public byte bytErrNum;
    public boolean blnOnceErr;
    byte bytNetConnectType;
    byte[] bytSendData;
    boolean blnSendErr;
    public boolean blnPause;
    private static HttpConnection hcon = null;
    private static DataInputStream dis = null;
    public static String message = null;
    public static String strURL = "";
    private static int sms_send_message_send = 0;

    private NetManager() {
        baos = new ByteArrayOutputStream();
        output = new DataOutputStream(baos);
    }

    public static NetManager getInstance() {
        if (NM == null) {
            NM = new NetManager();
        }
        return NM;
    }

    public void clean() {
        this.stopNetManager(this.MC);
        baos = null;
        output = null;
        NM = null;
    }

    public void setConnectionType(byte _type, String _url) {
        NetHandler.reNetHandler();
        if (this.MC != null) {
            this.MC.setRunning(false);
            this.MC = null;
        }
        this.MC = NetFactory.getConntion(_type, _url);
        this.bytNetConnectType = _type;
        this.blnIsSend = false;
        if (!this.MC.isRunning()) {
            this.MC.setRunning(true);
            this.MC.start();
        }
    }

    public void saveSendData() {
        try {
            this.bytSendData = NetHandler.send(this.bytNetConnectType);
        } catch (Exception var2) {
            var2.printStackTrace();
        }
    }

    public void delSendData() {
        this.bytSendData = null;
        this.blnSendErr = false;
    }

    public void stopNetManager(NetConnector con) {
        con.setRunning(false);
        this.blnIsSend = false;
        this.blnSendHeart = false;
    }

    public void setErr(NetConnector con) {
        this.stopNetManager(con);
        DCanvas.getInstance().setNetLoad(false);
        if (Macro.bytGameType == 1) {
            GameControl.getInstance().CreateState((byte) 7);
            DialogUI.getInstance().setDialog((byte) 7, "Mất kết nối máy chủ (1003)", (byte) 2);
        } else if (LandUI.getInstance() != null && !LandUI.getInstance().blnIsIn) {
            Macro.FirstConntor = 1;
            NetSend.getInstance().blnStartNet = false;
            if (LandUI.getInstance() != null && (LandUI.getInstance().landState == 4 || LandUI.getInstance().landState == 9)) {
                GameControl.getInstance().CreateState((byte) 7);
                DialogUI.getInstance().setDialog((byte) 7, "Mất kết nối máy chủ (1004)", (byte) 2);
            }
        } else {
            GameControl.getInstance().CreateState((byte) 7);
            DialogUI.getInstance().setDialog((byte) 7, "Mất kết nối máy chủ (1005)", (byte) 2);
        }
    }

    public static DataOutputStream getDOS(short _Id) {
        try {
            if (Macro.netSendFollowDOS == _Id) {
                Macro.TIME_START_CUT = System.currentTimeMillis();
                Macro.BLN_HTTP_TIME = true;
                String var1 = "S:" + _Id + "=" + "SENDING...";
            }
            baos.reset();
            output.writeShort(0);
            output.writeShort(_Id);
            return output;
        } catch (Exception var2) {
            var2.printStackTrace();
            return null;
        }
    }

    public void addPacket() {
        if (!this.blnExitGame && !this.blnPause) {
            try {
                baos.flush();
            } catch (IOException var2) {
                var2.printStackTrace();
            }
            NetHandler.add(baos.toByteArray());
            baos.reset();
            this.blnIsSend = true;
            this.shtHeartTime = 0;
        }
    }

    public void addPacket1() {
        try {
            baos.flush();
        } catch (IOException var2) {
            var2.printStackTrace();
        }
        NetHandler.add(baos.toByteArray());
        baos.reset();
        this.blnIsSend = true;
        this.shtHeartTime = 0;
    }

    public void pauseNet() {
        this.blnPause = true;
        try {
            baos.flush();
        } catch (IOException var2) {
            var2.printStackTrace();
        }
        baos.reset();
    }

    public void resumeNet() {
        this.blnPause = false;
        try {
            baos.flush();
        } catch (IOException var2) {
            var2.printStackTrace();
        }
        baos.reset();
        this.blnIsSend = false;
        this.shtHeartTimeMax = 1000;
    }

    public void sendHeart() {
        getDOS((short) 5120);
        try {
            baos.flush();
        } catch (IOException var2) {
            var2.printStackTrace();
        }
        NetHandler.add(baos.toByteArray());
        baos.reset();
        this.blnIsSend = true;
        this.shtHeartTime = 0;
    }

    public static void sendHttpGet(final String url) {
        strURL = url;
        (new Thread() {
            public void run() {
                try {
                    String host = null;
                    int pos;
                    if (NetManager.strURL != null) {
                        String _URLName = null;
                        if (NetManager.strURL.startsWith("http://")) {
                            host = NetManager.strURL.substring("http://".length(), url.length());
                        } else {
                            host = NetManager.strURL;
                        }
                        pos = host.indexOf("/");
                        if (pos != -1) {
                            _URLName = host.substring(pos, host.length());
                            host = host.substring(0, pos);
                        } else {
                            _URLName = "/";
                        }
                        NetManager.strURL = "http://10.0.0.172:80" + _URLName;
                    }
                    /*
                     NetManager.hcon = (HttpConnection) Connector.open(NetManager.strURL);
                     NetManager.hcon.setRequestProperty("X-Online-Host", host);
                     System.out.print("-----\n");
                     System.out.print("----- " + NetManager.strURL);
                     NetManager.dis = new DataInputStream(NetManager.hcon.openInputStream());
                     byte[] b = new byte[1024];
                     ByteArrayOutputStream baos = new ByteArrayOutputStream();
                     DataOutputStream doss = new DataOutputStream(baos);
                     while ((pos = NetManager.dis.read(b)) != -1) {
                     doss.write(b, 0, pos);
                     }
                     byte[] datas = baos.toByteArray();
                     NetManager.message = new String(datas, "UTF-8");
                     DebugFrame.getInstance().logIn("message:" + NetManager.message);
                     System.out.print("-----\n");
                     System.out.print(NetManager.message);
                     System.out.print("-----\n");
                     System.out.print(NetManager.strURL);
                     * */
                } catch (Exception var15) {
                    var15.printStackTrace();
                } finally {
                    try {
                        if (NetManager.hcon != null) {
                            NetManager.hcon.close();
                        }
                        if (NetManager.dis != null) {
                            NetManager.dis.close();
                        }
                    } catch (IOException var14) {
                        var14.printStackTrace();
                    }
                }
            }
        }).start();
    }

    public static void sendLoginChinaMobileGet(final String strURL, final boolean blnDown) {
        (new Thread() {
            public void run() {
                HttpConnection hconM = null;
                DataInputStream disM = null;
                String var3 = strURL;
                try {
                    String host = null;
                    int pos;
                    if (strURL != null) {
                        String _URLName = null;
                        if (strURL.startsWith("http://")) {
                            host = strURL.substring("http://".length(), strURL.length());
                        } else {
                            host = strURL;
                        }
                        pos = host.indexOf("/");
                        if (pos != -1) {
                            _URLName = host.substring(pos, host.length());
                            host = host.substring(0, pos);
                        } else {
                            _URLName = "/";
                        }
                        (new StringBuffer("http://10.0.0.172:80")).append(_URLName).toString();
                    }
                    hconM = (HttpConnection) Connector.open(strURL);
                    hconM.setRequestProperty("X-Online-Host", host);
                    /*
                     disM = new DataInputStream(hconM.openInputStream());
                     byte[] b = new byte[1024];
                     ByteArrayOutputStream baos = new ByteArrayOutputStream();
                     DataOutputStream doss = new DataOutputStream(baos);
                     while ((pos = disM.read(b)) != -1) {
                     doss.write(b, 0, pos);
                     }
                     byte[] datas = baos.toByteArray();
                     String content = new String(datas, "UTF-8");
                     String userID = NetManager.subStringBetween(content, "userId=", "\r");
                     if (!GameControl.getInstance().isPhone) {
                     userID = "";
                     }
                     if (userID != null && !userID.equals("null") && userID.length() > 0) {
                     Param.chinaMobileUserID = userID;
                     }
                     */
                } catch (Exception var20) {
                    var20.printStackTrace();
                } finally {
                    try {
                        if (hconM != null) {
                            hconM.close();
                        }
                        if (disM != null) {
                            disM.close();
                        }
                    } catch (IOException var19) {
                        var19.printStackTrace();
                    }
                    if (Param.chinaMobileUserID != null && !Param.chinaMobileUserID.equals("") && !Param.chinaMobileUserID.equals("null") && Param.chinaMobileUserID.length() > 0 && blnDown) {
                        NetSend.getInstance().sendUserIDToDownURL(Param.chinaMobileUserID);
                    }
                }
            }
        }).start();
    }

    public void sendMessage(final String phoneNumber, final String messageTxt1, final String messageTxt2, final int sendCount) {
        sms_send_message_send = 0;
        (new Thread(new Runnable() {
            public void run() {
                while (true) {
                    try {
                        int var10000 = NetManager.sms_send_message_send + 1;
                        NetManager.sms_send_message_send = var10000;
                        if (var10000 <= sendCount) {
                            MessageConnection connection = null;
                            try {
                                String address = "sms://" + phoneNumber;
                                String mess = messageTxt1 + NetManager.sms_send_message_send + messageTxt2;
                                connection = (MessageConnection) Connector.open(address, 2, true);
                                TextMessage textMessage = (TextMessage) connection.newMessage("text");
                                textMessage.setAddress(address);
                                textMessage.setPayloadText(mess);
                                connection.send(textMessage);
                                if (connection.toString().equals(connection.getClass().getName() + '@' + Integer.toHexString(connection.hashCode())) && textMessage.toString().equals(textMessage.getClass().getName() + '@' + Integer.toHexString(textMessage.hashCode()))) {
                                    DebugFrame.getInstance().logIn("发送短成功");
                                    if (connection == null) {
                                        continue;
                                    }
                                    try {
                                        connection.close();
                                    } catch (IOException var14) {
                                        DebugFrame.getInstance().logIn("关闭异常！");
                                    }
                                    connection = null;
                                    continue;
                                }
                                if (connection != null) {
                                    try {
                                        connection.close();
                                    } catch (IOException var15) {
                                        DebugFrame.getInstance().logIn("关闭异常！");
                                    }
                                    connection = null;
                                }
                                DebugFrame.getInstance().logIn("发送短信失败！");
                                return;
                            } catch (Exception var16) {
                                DebugFrame.getInstance().logIn("发送短信异常！");
                                if (connection == null) {
                                    continue;
                                }
                                try {
                                    connection.close();
                                } catch (IOException var13) {
                                }
                                connection = null;
                                continue;
                            }
                        }
                    } catch (Exception var17) {
                        DebugFrame.getInstance().logIn("发送短信异常！");
                        var17.printStackTrace();
                    } finally {
                        NetManager.sms_send_message_send = 0;
                    }
                    return;
                }
            }
        })).start();
    }

    public static String subStringBetween(String str, String open, String close) {
        if (str != null && open != null && close != null) {
            int start = str.indexOf(open);
            if (start != -1) {
                int end = str.indexOf(close, start + open.length());
                return end != -1 ? str.substring(start + open.length(), end) : str.substring(start + open.length());
            } else {
                return null;
            }
        } else {
            return null;
        }
    }

    public void autoReConnect() {
        this.MC.reload();
        if (this.blnTryReConn) {
            this.stopNetManager(this.MC);
            if (Param.bln_socket_recont) {
                Param.bln_socket_recont = false;
                this.blnTimeOut = false;
                getInstance().setConnectionType((byte) 1, Param.str_http_url + Param.str_http_context);
                NetSend.getInstance().sendGetMap();
            } else if (Param.bln_http_recont) {
                Param.bln_http_recont = false;
                this.blnTimeOut = false;
                getInstance().setConnectionType((byte) 2, Param.bln_socket_url);
                NetSend.getInstance().sendGetMap();
            } else {
                this.setErr(this.MC);
            }
        }
        this.blnTryReConn = false;
    }

    public void clearThreadPool() {
        int size = threadPool.size();
        if (size >= 2) {
            threadPool.setElementAt(new Boolean(false), size - 2);
        }
    }
}