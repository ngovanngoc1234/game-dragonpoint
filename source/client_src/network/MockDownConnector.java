package network;
import base.Param;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import javax.microedition.io.Connector;
import javax.microedition.io.HttpConnection;
import means.DebugFrame;
public class MockDownConnector implements Runnable {
  private String url;
  private String mobileType;
  private int jarSize;
  private String jarName;
  private String feeua = "NokiaE52/2.0617.1.0.3 series60/2.8 profile/midp-2.0 configuration/cldc-1.1";
  private boolean isRunning = false;
  String downURL = null;
  String downHost = "gmp.i139.cn";
  String pageHost = "gamepie.g188.net";
  public MockDownConnector(String _name, String _url, String _type, int _jarSize) {
    if (_url != null) {
      this.jarName = _name;
      this.url = _url;
      this.mobileType = _type;
      this.jarSize = _jarSize;
      if (!this.isRunning) {
        Thread th = new Thread(this);
        th.start();
      }
    }
  }
  public void run() {
    this.isRunning = true;
    try {
      this.httpProc("http://xdown.monternet.com/", (String) null, false, (String) null);
      DebugFrame.getInstance().logIn("下载JAR_NAME" + this.jarName);
      DebugFrame.getInstance().logIn("下载JAR_URL" + this.url);
      String downHomePage = this.httpProc(this.url, (String) null, true, (String) null);
      String startStrDown = "href=\"http://" + this.pageHost + "/";
      String endStrDown = "\"";
      if (downHomePage != null && downHomePage.indexOf(startStrDown) != -1 && downHomePage.indexOf(endStrDown) != -1) {
        this.downURL = "http://" + this.pageHost + "/" + this.subStringBetween(downHomePage, startStrDown, endStrDown);
      } else {
        this.downURL = this.url;
      }
      String downPage = this.httpProc(this.downURL, (String) null, true, (String) null);
      String startStr = "<a href=\"http://" + this.downHost + "/";
      String endStr = "\">";
      if (downPage != null && downPage.indexOf(startStr) != -1 && downPage.indexOf(endStr) != -1) {
        this.downURL = "http://" + this.downHost + "/" + this.subStringBetween(downPage, startStr, endStr);
        this.downURL = this.replaceAll(this.downURL, "&amp;", "&");
        DebugFrame.getInstance().logIn("下载地址二:" + this.downURL);
      }
      DebugFrame.getInstance().logIn("解析地址二完毕");
      if (this.downURL != null && this.downURL.indexOf("&uaStr=") != -1 && this.downURL.indexOf("&key") != -1) {
        String mbTypeString = this.subStringBetween(this.downURL, "&uaStr=", "&key");
        this.downURL = this.replaceAll(this.downURL, mbTypeString, this.mobileType);
        String jadURL = this.httpProc(this.downURL, (String) null, true, (String) null);
        DebugFrame.getInstance().logIn("处理后下载地址:" + jadURL);
        String jadData = this.httpProc(jadURL, (String) null, true, (String) null);
        if (jadData.indexOf("MIDlet") != -1) {
          String midletJarUrl = this.subStringBetween(jadData, "MIDlet-Jar-URL: ", "\r");
          this.subStringBetween(jadData, "MIDlet-Jar-Size: ", "\r");
          String midletNotify = this.subStringBetween(jadData, "MIDlet-Install-Notify: ", "\r");
          DebugFrame.getInstance().logIn("JAR SIZE 大小：" + jadData);
          DebugFrame.getInstance().logIn("下载JAR");
          String jar = this.httpProc(midletJarUrl, (String) null, false, (String) null);
          byte[] checkjar = jar.getBytes();
          if (checkjar.length >= 256) {
            DebugFrame.getInstance().logIn("下载大小：" + jadData);
          }
          DebugFrame.getInstance().logIn("下载完成：");
          this.httpProc(midletNotify, (String) null, false, "900 Success");
          DebugFrame.getInstance().logIn("Notify连接成功");
          NetSend.getInstance().sendDownJarState(Param.chinaMobileUserID, this.jarName);
        } else {
          DebugFrame.getInstance().logIn("无匹配MIDlet");
        }
      }
    } catch(Exception var15) {
      var15.printStackTrace();
      this.isRunning = false;
    }
    this.isRunning = false;
  }
  private String httpProc(String url, String refererurl, boolean needReturn, String postdata) {
    String response = "";
    byte[] bytes = new byte[512];
    ByteArrayOutputStream baos = new ByteArrayOutputStream();
    InputStream is = null;
    HttpConnection hc = null;
    String var15;
    try {
      String host = null;
      int rescode;
      if (url != null) {
        String _URLName = null;
        if (url.startsWith("http://")) {
          host = url.substring("http://".length(), url.length());
        } else {
          host = url;
        }
        rescode = host.indexOf("/");
        if (rescode != -1) {
          _URLName = host.substring(rescode, host.length());
          host = host.substring(0, rescode);
        } else {
          _URLName = "/";
        }
        url = "http://10.0.0.172:80" + _URLName;
      }
      hc = (HttpConnection) Connector.open(url, 3, true);
      hc.setRequestProperty("X-Online-Host", host);
      hc.setRequestProperty("user-agent", this.feeua);
      if (refererurl != null) {
        hc.setRequestProperty("referer", refererurl);
      }
      if (postdata == null) {
        hc.setRequestMethod("GET");
      } else {
        hc.setRequestMethod("POST");
        hc.setRequestProperty("content-type", "text/plain");
        hc.setRequestProperty("content-length", String.valueOf(postdata.length()));
        OutputStream os = hc.openOutputStream();
        os.write(postdata.getBytes());
        os.close();
      }
      is = hc.openInputStream();
      DebugFrame.getInstance().logIn("JAR_SIZE:" + this.jarSize);
      int size;
      while ((size = is.read(bytes)) != -1) {
        if (!needReturn && baos.size() > this.jarSize) {
          DebugFrame.getInstance().logIn("结束下载");
          break;
        }
        baos.write(bytes, 0, size);
        DebugFrame.getInstance().logIn("baos size:" + baos.size());
      }
      rescode = hc.getResponseCode();
      if (rescode != 302) {
        byte[] content = baos.toByteArray();
        response = new String(content);
        return response;
      }
      response = hc.getHeaderField("Location");
      DebugFrame.getInstance().logIn("RD:" + response);
      DebugFrame.getInstance().logIn("302 跳转");
      var15 = response;
    } catch(Exception var24) {
      var24.printStackTrace();
      this.isRunning = false;
      return response;
    } finally {
      try {
        if (baos != null) {
          baos.close();
        }
        if (is != null) {
          is.close();
        }
        if (hc != null) {
          hc.close();
        }
      } catch(Exception var23) {
        this.isRunning = false;
        var23.printStackTrace();
      }
    }
    return var15;
  }
  private String subStringBetween(String str, String open, String close) {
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
  private String[] split(String str, String sep) {
    if (str != null && sep != null) {
      int start = str.indexOf(sep);
      int seps;
      for (seps = 1; start != -1; start = str.indexOf(sep, start + sep.length())) {++seps;
      }
      String[] r = new String[seps];
      start = str.indexOf(sep);
      r[0] = str.substring(0, start);
      seps = 1;
      for (int i = 1; i < r.length - 1; ++i) {
        int end = str.indexOf(sep, start + sep.length());
        if (end != -1) {
          r[seps] = str.substring(start + sep.length(), end);
        }++seps;
        start = end;
      }
      r[r.length - 1] = str.substring(start);
      return r;
    } else {
      return null;
    }
  }
  private String replaceAll(String str, String original, String newStr) {
    StringBuffer sb = new StringBuffer();
    int location;
    while ((location = str.indexOf(original)) > 0) {
      sb.append(str.substring(0, location));
      str = str.substring(location + original.length(), str.length());
      sb.append(newStr);
    }
    sb.append(str);
    return sb.toString();
  }
}