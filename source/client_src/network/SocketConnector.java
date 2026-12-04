package network;

import base.DCanvas;
import base.GameControl;
import base.Macro;
import face.DialogUI;
import face.LandUI;
import java.io.DataInputStream;
import java.io.IOException;
import java.io.OutputStream;
import javax.microedition.io.Connector;
import javax.microedition.io.SocketConnection;

public class SocketConnector implements NetConnector {

    public boolean blnIsRun;
    private static SocketConnector SC;
    private String url;
    private volatile OutputStream os;
    private volatile DataInputStream dis;
    private byte bytSendNum;
    private static byte bytSendTimes = 0;
    private SocketConnector.Sender sender;
    private SocketConnector.Reciever reciever;

    public static SocketConnector getInstance() {
        if (SC == null) {
            SC = new SocketConnector();
        }
        return SC;
    }

    public void setParameter(String _url) {
        if (_url != null) {
            if (_url.startsWith("socket://")) {
                this.url = _url.substring("socket://".length(), _url.length());
            } else {
                this.url = _url;
            }
            this.url = "socket://" + this.url;
        }
    }

    public void send(byte[] _sendData) throws Exception {
        this.os.write(_sendData);
        this.os.flush();
    }

    public void close() {
        try {
            if (this.os != null && this.dis != null) {
                this.os.close();
                this.dis.close();
                this.os = null;
                this.dis = null;
            }
        } catch (IOException var2) {
            var2.printStackTrace();
        }
    }

    public void reload() {
        this.close();
    }

    public void start() {
        try {
            NetManager.getInstance().sendStartTime = System.currentTimeMillis();
            NetManager.getInstance().endStartTime = 0L;
            NetManager.getInstance().blnTryReConn = true;
            SocketConnection Socket_C = (SocketConnection) Connector.open(this.url);
            NetManager.getInstance().endStartTime = System.currentTimeMillis();
            this.os = Socket_C.openOutputStream();
            this.dis = Socket_C.openDataInputStream();
        } catch (Exception var2) {
        }
        this.sender = new SocketConnector.Sender();
        this.reciever = new SocketConnector.Reciever();
        this.bytSendNum = 0;
        this.sender.start();
        this.reciever.start();
    }

    public byte[] receive() {
        int length = 0;
        byte[] data = (byte[]) null;
        if (this.dis == null) {
            return null;
        } else {
            try {
                length = this.dis.readShort() & '\uffff';
            } catch (IOException var5) {
                var5.printStackTrace();
            }
            try {
                data = new byte[length];
                this.dis.readFully(data);
            } catch (IOException var4) {
                var4.printStackTrace();
            }
            return data;
        }
    }

    public boolean isRunning() {
        return this.blnIsRun;
    }

    public void setRunning(boolean bRunning) {
        this.blnIsRun = bRunning;
    }

    class Reciever extends Thread {

        public void run() {
            while (true) {
                try {
                    if (SocketConnector.this.blnIsRun) {
                        try {
                            if (SocketConnector.this.dis.available() > 0) {
                                byte[] bytes = SocketConnector.this.receive();
                                if (Macro.BLN_NET_DATA_COUNT) {
                                    Macro.recvDataCount += (long) bytes.length;
                                }
                                if (bytes != null) {
                                    NetParse.getInstance().addNetPacket(bytes);
                                } else if (NetManager.getInstance().blnOnceErr) {
                                    NetManager.getInstance().setErr(SocketConnector.getInstance());
                                } else {
                                    ++NetManager.getInstance().bytErrNum;
                                    if (Macro.bytGameType != 1) {
                                        NetManager.getInstance().blnIsSend = false;
                                        NetManager.getInstance().blnSendHeart = false;
                                        DCanvas.getInstance().setNetLoad(false);
                                        if (!LandUI.getInstance().blnIsIn) {
                                            GameControl.getInstance().CreateState((byte) 7);
                                            DialogUI.getInstance().setDialog((byte) 7, "Ngắt kết nối với máy chủ(1001)", (byte) 2);
                                        } else {
                                            GameControl.getInstance().CreateState((byte) 7);
                                            DialogUI.getInstance().setDialog((byte) 7, "gắt kết nối với máy chủ(1002)", (byte) 2);
                                        }
                                    } else if (NetManager.getInstance().bytErrNum > 10) {
                                        NetManager.getInstance().setErr(SocketConnector.getInstance());
                                    }
                                }
                            }
                            NetManager.getInstance();
                            Thread.sleep(70L);
                        } catch (Exception var2) {
                            NetManager.getInstance().MC.reload();
                            NetManager.getInstance().blnIsSend = false;
                            if (NetManager.getInstance().blnOnceErr) {
                                if (NetManager.getInstance().blnTimeOut) {
                                    NetManager.getInstance().autoReConnect();
                                } else {
                                    NetManager.getInstance().setErr(SocketConnector.getInstance());
                                }
                            } else {
                                SocketConnector var10000 = SocketConnector.this;
                                var10000.bytSendNum = (byte) (var10000.bytSendNum + 1);
                                if (SocketConnector.this.bytSendNum < 2) {
                                    NetManager.getInstance().blnSendErr = true;
                                } else {
                                    NetManager.getInstance().setErr(SocketConnector.getInstance());
                                }
                            }
                            var2.printStackTrace();
                        }
                        continue;
                    }
                } catch (Exception var3) {
                    var3.printStackTrace();
                    SocketConnector.this.blnIsRun = false;
                }
                return;
            }
        }
    }

    class Sender extends Thread {

        public synchronized void run() {
            while (true) {
                try {
                    if (SocketConnector.this.blnIsRun) {
                        try {
                            NetManager var4 = NetManager.getInstance();
                            short var10001 = var4.shtHeartTime;
                            NetManager.getInstance();
                            var4.shtHeartTime = (short) (var10001 + 70);
                            if (!NetManager.getInstance().blnIsSend && !NetManager.getInstance().blnSendErr) {
                                if (NetManager.getInstance().shtHeartTime >= NetManager.getInstance().shtHeartTimeMax && NetManager.getInstance().blnSendHeart) {
                                    if (!NetManager.getInstance().blnPause) {
                                        NetSend.getInstance().sendHeart();
                                    } else {
                                        NetManager.getInstance().sendHeart();
                                    }
                                    NetManager.getInstance().shtHeartTime = 0;
                                }
                            } else {
                                NetManager.getInstance().blnIsSend = false;
                                NetManager.getInstance().blnSendErr = false;
                                if (SocketConnector.this.bytSendNum == 0) {
                                    NetManager.getInstance().saveSendData();
                                }
                                SocketConnector.this.send(NetManager.getInstance().bytSendData);
                                if (Macro.BLN_NET_DATA_COUNT) {
                                    Macro.sendDataCount += (long) NetManager.getInstance().bytSendData.length;
                                }
                                NetManager.getInstance().delSendData();
                                SocketConnector.this.bytSendNum = 0;
                            }
                            NetManager.getInstance();
                            Thread.sleep(70L);
                        } catch (Exception var2) {
                            NetManager.getInstance().MC.reload();
                            NetManager.getInstance().blnIsSend = false;
                            if (NetManager.getInstance().blnOnceErr) {
                                if (NetManager.getInstance().blnTimeOut) {
                                    NetManager.getInstance().autoReConnect();
                                } else {
                                    NetManager.getInstance().setErr(SocketConnector.getInstance());
                                }
                            } else {
                                SocketConnector var10000 = SocketConnector.this;
                                var10000.bytSendNum = (byte) (var10000.bytSendNum + 1);
                                if (SocketConnector.this.bytSendNum < 2) {
                                    NetManager.getInstance().blnSendErr = true;
                                } else {
                                    NetManager.getInstance().setErr(SocketConnector.getInstance());
                                }
                            }
                            var2.printStackTrace();
                        }
                        continue;
                    }
                } catch (Exception var3) {
                    var3.printStackTrace();
                    SocketConnector.this.blnIsRun = false;
                }
                return;
            }
        }
    }
}