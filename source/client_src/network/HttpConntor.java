package network;

import base.DCanvas;
import base.GameControl;
import base.Macro;
import face.DialogUI;
import face.LandUI;
import java.io.DataInputStream;
import javax.microedition.io.Connector;
import javax.microedition.io.HttpConnection;
import means.DebugFrame;

public class HttpConntor implements NetConnector,
Runnable {

  public boolean blnIsRun;
  private static HttpConntor HC;
  private String host;
  private String URLName;
  private HttpConnection Http_C;
  private DataInputStream dis;
  private byte bytSendNum;
  private boolean BLNAGENT = false;
  long RE_TIME = System.currentTimeMillis();
  long RQ_TIME;

  private HttpConntor() {}

  public static HttpConntor getInstance() {
    if (HC == null) {
      HC = new HttpConntor();
      if (HC.BLNAGENT && Macro.FirstConntor == 0) {
        Macro.FirstConntor = 1;
      }
    }
    return HC;
  }

  public void setParameter(String _url) {
    if (_url != null) {
      String _URLName = null;
      if (_url.startsWith("http://")) {
        this.host = _url.substring("http://".length(), _url.length());
      } else {
        this.host = _url;
      }
      int pos = this.host.indexOf("/");
      if (pos != -1) {
        _URLName = this.host.substring(pos, this.host.length());
        this.host = this.host.substring(0, pos);
      } else {
        _URLName = "/";
      }
      if (this.BLNAGENT) {
        this.URLName = "http://10.0.0.172:80" + _URLName;
      } else {
        this.URLName = "http://" + this.host + _URLName;
        this.host = null;
      }
      DebugFrame.getInstance().logIn(this.URLName);
    }
  }

  private void sendFirst(byte[] _sendData) throws Exception {
    if (this.BLNAGENT) {
      this.Http_C = (HttpConnection) Connector.open(this.URLName, 1, true);
      this.Http_C.setRequestProperty("X-Online-Host", this.host);
    } else {
      this.Http_C = (HttpConnection) Connector.open(this.URLName, 1, true);
    }
    this.Http_C.setRequestProperty("datastart", new String(_sendData));
    this.Http_C.getResponseCode();
    this.close();
  }

  private void createHttpConnect(byte[] _sendData) {
    try {
      if (Macro.FirstConntor == 1) {
        Macro.FirstConntor = 2;
        this.sendFirst(_sendData);
      }
      this.RE_TIME = System.currentTimeMillis();
      this.RQ_TIME = 0L;
      if (Macro.BLN_HTTP_TIME) {
        Macro.netUseInfoVector.addElement("DOS" + Macro.netSendFollowDOS);
        this.RE_TIME = System.currentTimeMillis();
        Macro.netUseInfoVector.addElement("HTTP 请求：" + this.RE_TIME);
      }
      if (this.BLNAGENT) {
        this.Http_C = (HttpConnection) Connector.open(this.URLName, 1, true);
        this.Http_C.setRequestProperty("X-Online-Host", this.host);
      } else {
        this.Http_C = (HttpConnection) Connector.open(this.URLName, 1, true);
      }
      this.Http_C.setRequestProperty("datastart", new String(_sendData));
    } catch(Exception var3) {
      var3.printStackTrace();
    }
  }

  public void send(byte[] _sendData) throws Exception {
    try {
      int responseCode = this.Http_C.getResponseCode();
      if (responseCode != 200) {
        throw new Exception("responseCode " + responseCode);
      }
      this.dis = this.Http_C.openDataInputStream();
      if (Macro.BLN_HTTP_TIME) {
        this.RQ_TIME = System.currentTimeMillis();
        Macro.netUseInfoVector.addElement("HTTP 返回：" + this.RQ_TIME);
        Macro.TIME_HTTP_CUT = this.RQ_TIME - this.RE_TIME;
        Macro.netUseInfoVector.addElement("HTTP 消耗时间差：" + Macro.TIME_HTTP_CUT);
      }
      byte[] bytes = this.receive();
      NetManager.getInstance().endStartTime = System.currentTimeMillis();
      if (Macro.BLN_NET_DATA_COUNT) {
        Macro.sendDataCount += (long) NetManager.getInstance().bytSendData.length;
        Macro.recvDataCount += (long) bytes.length;
      }
      NetManager.getInstance().delSendData();
      this.bytSendNum = 0;
      if (bytes != null) {
        NetParse.getInstance().addNetPacket(bytes);
      } else if (NetManager.getInstance().blnOnceErr) {
        NetManager.getInstance().setErr(getInstance());
      } else {++NetManager.getInstance().bytErrNum;
        if (Macro.bytGameType != 1) {
          NetManager.getInstance().blnIsSend = false;
          NetManager.getInstance().blnSendHeart = false;
          DCanvas.getInstance().setNetLoad(false);
          if (!LandUI.getInstance().blnIsIn) {
            GameControl.getInstance().CreateState((byte) 7);
            DialogUI.getInstance().setDialog((byte) 7, "Đã mất kết nối máy chủ (2001)", (byte) 2);
          } else {
            GameControl.getInstance().CreateState((byte) 7);
            DialogUI.getInstance().setDialog((byte) 7, "Đã mất kết nối máy chủ (2002)", (byte) 2);
          }
        } else if (NetManager.getInstance().bytErrNum > 10) {
          NetManager.getInstance().setErr(getInstance());
        }
      }
    } catch(Exception var7) {
      throw new Exception("eee: " + var7.getMessage());
    } finally {
      this.close();
    }
  }

  public void close() {
    try {
      if (this.dis != null) {
        this.dis.close();
        this.dis = null;
      }
      if (this.Http_C != null) {
        this.Http_C.close();
        this.Http_C = null;
      }
    } catch(Exception var2) {
      var2.printStackTrace();
    }
  }

  public void reload() {}

  public void start() {
    this.bytSendNum = 0;
    (new Thread(this)).start();
  }

  public void run() {
    while (this.blnIsRun) {
      try {
        NetManager var10000 = NetManager.getInstance();
        short var10001 = var10000.shtHeartTime;
        NetManager.getInstance();
        var10000.shtHeartTime = (short)(var10001 + 70);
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
          if (this.bytSendNum == 0) {
            NetManager.getInstance().saveSendData();
          }
          this.createHttpConnect(NetManager.getInstance().bytSendData);
          NetManager.getInstance().sendStartTime = System.currentTimeMillis();
          NetManager.getInstance().endStartTime = 0L;
          NetManager.getInstance().blnTryReConn = true;
          this.send(NetManager.getInstance().bytSendData);
          NetManager.getInstance().endStartTime = System.currentTimeMillis();
        }
        NetManager.getInstance();
        Thread.sleep(70L);
      } catch(Exception var2) {
        if (NetManager.getInstance().blnOnceErr) {
          if (NetManager.getInstance().blnTimeOut) {
            NetManager.getInstance().autoReConnect();
          } else {
            NetManager.getInstance().MC.reload();
            NetManager.getInstance().blnIsSend = false;
            NetManager.getInstance().setErr(getInstance());
          }
        } else {++this.bytSendNum;
          if (this.bytSendNum < 10) {
            NetManager.getInstance().blnSendErr = true;
          } else {
            NetManager.getInstance().blnIsSend = false;
            NetManager.getInstance().setErr(getInstance());
          }
        }
        var2.printStackTrace();
      }
    }
  }

  public byte[] receive() throws Exception {
    byte[] data = (byte[]) null;
    if (this.blnIsRun) {
      try {
        int length = this.dis.readShort() & '\uffff';
        data = new byte[length];
        this.dis.readFully(data);
      } catch(Exception var3) {
        var3.printStackTrace();
      }
    }
    return data;
  }

  public boolean isRunning() {
    return this.blnIsRun;
  }

  public void setRunning(boolean bRunning) {
    this.blnIsRun = bRunning;
  }
}