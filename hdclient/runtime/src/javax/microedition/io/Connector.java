package javax.microedition.io;

import java.io.*;
import java.net.*;

/** socket://host:port va http(s):// tren java.net */
public class Connector {
  public static final int READ = 1, WRITE = 2, READ_WRITE = 3;

  public static Connection open(String n) throws IOException { return open(n, READ_WRITE, false); }
  public static Connection open(String n, int m) throws IOException { return open(n, m, false); }

  public static Connection open(String n, int m, boolean t) throws IOException {
    if (n.startsWith("socket://")) {
      String hp = n.substring(9);
      int c = hp.lastIndexOf(':');
      Socket s = new Socket();
      s.connect(new InetSocketAddress(hp.substring(0, c), Integer.parseInt(hp.substring(c + 1).replaceAll("[^0-9].*$", ""))), 15000);
      s.setTcpNoDelay(true);
      return new Sock(s);
    }
    if (n.startsWith("http://") || n.startsWith("https://")) return new Http(n);
    throw new ConnectionNotFoundException(n);
  }

  public static DataInputStream openDataInputStream(String n) throws IOException { return new DataInputStream(openInputStream(n)); }
  public static InputStream openInputStream(String n) throws IOException { return ((InputConnection) open(n, READ)).openInputStream(); }
  public static DataOutputStream openDataOutputStream(String n) throws IOException { return new DataOutputStream(openOutputStream(n)); }
  public static OutputStream openOutputStream(String n) throws IOException { return ((OutputConnection) open(n, WRITE)).openOutputStream(); }

  static final class Sock implements SocketConnection {
    final Socket s;
    Sock(Socket s) { this.s = s; }
    public void setSocketOption(byte o, int v) throws IOException {
      if (o == DELAY) s.setTcpNoDelay(v == 0); else if (o == KEEPALIVE) s.setKeepAlive(v != 0);
      else if (o == RCVBUF) s.setReceiveBufferSize(v); else if (o == SNDBUF) s.setSendBufferSize(v);
      else if (o == LINGER) s.setSoLinger(v > 0, v);
    }
    public int getSocketOption(byte o) throws IOException {
      return o == DELAY ? (s.getTcpNoDelay() ? 0 : 1) : o == KEEPALIVE ? (s.getKeepAlive() ? 1 : 0) : o == RCVBUF ? s.getReceiveBufferSize() : o == SNDBUF ? s.getSendBufferSize() : 0;
    }
    public String getLocalAddress() { return s.getLocalAddress().getHostAddress(); }
    public int getLocalPort() { return s.getLocalPort(); }
    public String getAddress() { return s.getInetAddress().getHostAddress(); }
    public int getPort() { return s.getPort(); }
    public InputStream openInputStream() throws IOException { return s.getInputStream(); }
    public DataInputStream openDataInputStream() throws IOException { return new DataInputStream(s.getInputStream()); }
    public OutputStream openOutputStream() throws IOException { return s.getOutputStream(); }
    public DataOutputStream openDataOutputStream() throws IOException { return new DataOutputStream(s.getOutputStream()); }
    public void close() throws IOException { s.close(); }
  }

  static final class Http implements HttpConnection {
    final URL url; final HttpURLConnection c;
    ByteArrayOutputStream body;
    Http(String n) throws IOException {
      url = new URL(n);
      c = (HttpURLConnection) url.openConnection();
      c.setConnectTimeout(15000); c.setReadTimeout(30000);
    }
    private void flush() throws IOException {
      if (body != null) { c.setDoOutput(true); try (OutputStream o = c.getOutputStream()) { o.write(body.toByteArray()); } body = null; }
    }
    public String getURL() { return url.toString(); }
    public String getProtocol() { return url.getProtocol(); }
    public String getHost() { return url.getHost(); }
    public String getFile() { return url.getPath(); }
    public String getRef() { return url.getRef(); }
    public String getQuery() { return url.getQuery(); }
    public int getPort() { return url.getPort() < 0 ? url.getDefaultPort() : url.getPort(); }
    public String getRequestMethod() { return c.getRequestMethod(); }
    public void setRequestMethod(String m) throws IOException { c.setRequestMethod(m); }
    public String getRequestProperty(String k) { return c.getRequestProperty(k); }
    public void setRequestProperty(String k, String v) { c.setRequestProperty(k, v); }
    public int getResponseCode() throws IOException { flush(); return c.getResponseCode(); }
    public String getResponseMessage() throws IOException { flush(); return c.getResponseMessage(); }
    public long getExpiration() throws IOException { flush(); return c.getExpiration(); }
    public long getDate() throws IOException { flush(); return c.getDate(); }
    public long getLastModified() throws IOException { flush(); return c.getLastModified(); }
    public String getHeaderField(String n) throws IOException { flush(); return c.getHeaderField(n); }
    public String getHeaderField(int n) throws IOException { flush(); return c.getHeaderField(n); }
    public String getHeaderFieldKey(int n) throws IOException { flush(); return c.getHeaderFieldKey(n); }
    public String getType() { try { flush(); } catch (IOException e) { } return c.getContentType(); }
    public String getEncoding() { try { flush(); } catch (IOException e) { } return c.getContentEncoding(); }
    public long getLength() { try { flush(); } catch (IOException e) { } return c.getContentLengthLong(); }
    public InputStream openInputStream() throws IOException {
      flush();
      int code = c.getResponseCode();
      InputStream in = code >= 400 ? c.getErrorStream() : c.getInputStream();
      return in == null ? new ByteArrayInputStream(new byte[0]) : in;
    }
    public DataInputStream openDataInputStream() throws IOException { return new DataInputStream(openInputStream()); }
    public OutputStream openOutputStream() { if (body == null) body = new ByteArrayOutputStream(); return body; }
    public DataOutputStream openDataOutputStream() { return new DataOutputStream(openOutputStream()); }
    public void close() { }
  }
}
