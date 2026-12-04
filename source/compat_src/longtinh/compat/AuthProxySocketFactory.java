package longtinh.compat;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.InetAddress;
import java.net.ServerSocket;
import java.net.Socket;
import java.net.SocketException;
import java.security.KeyFactory;
import java.security.MessageDigest;
import java.security.PublicKey;
import java.security.spec.X509EncodedKeySpec;
import java.util.Arrays;
import java.util.Properties;

import javax.crypto.Cipher;

/**
 * SocketFactory cho Connector/J 5.1.0 cu.
 *
 * Driver cu chi biet dang nhap kieu mysql_native_password va bang ma utf8 (so 33), nen khong vao duoc
 * MySQL 8.x / 9.x (caching_sha2_password, utf8mb4 so 255). Lop nay tu dang nhap len MySQL that bang
 * co che moi (native hoac caching_sha2, ke ca trao doi khoa RSA khi khong co SSL), roi dua cho driver cu
 * mot phien da xac thuc nhu thoi MySQL 5.x. Sau buoc dang nhap chi chuyen tiep du lieu.
 */
public class AuthProxySocketFactory implements com.mysql.jdbc.SocketFactory {

    static final int LONG_PASSWORD = 1, PROTOCOL_41 = 0x200, SECURE_CONNECTION = 0x8000, CONNECT_WITH_DB = 8,
            SSL = 0x800, COMPRESS = 0x20, PLUGIN_AUTH = 0x80000, CONNECT_ATTRS = 0x100000,
            PLUGIN_AUTH_LENENC = 0x200000, SESSION_TRACK = 0x800000, DEPRECATE_EOF = 0x1000000, MULTI_RESULTS = 0x20000;

    static final boolean DEBUG = Boolean.getBoolean("longtinh.compat.debug");
    private Socket socket;

    static String hex(byte[] b, int n) { StringBuilder sb = new StringBuilder(); for (int i = 0; i < n; i++) sb.append(String.format("%02x ", b[i] & 0xff)); return sb.toString(); }

    public Socket connect(String host, int port, Properties props) throws SocketException, IOException {
        String user = props.getProperty("user", props.getProperty("USER", "root"));
        String pass = props.getProperty("password", props.getProperty("PASSWORD", ""));
        final Socket upstream = new Socket(host, port);
        upstream.setTcpNoDelay(true);
        final ServerSocket ss = new ServerSocket(0, 1, InetAddress.getByName("127.0.0.1"));
        final String fu = user, fp = pass;
        Thread t = new Thread(new Runnable() {
            public void run() {
                Socket client = null;
                try {
                    ss.setSoTimeout(30000);
                    long t0 = System.currentTimeMillis();
                    client = ss.accept();
                    if (DEBUG) System.out.println("[MySQL-compat] accept sau " + (System.currentTimeMillis() - t0) + " ms");
                    ss.close();
                    client.setTcpNoDelay(true);
                    long t1 = System.currentTimeMillis();
                    boolean ok = handshake(client, upstream, fu, fp);
                    if (DEBUG) System.out.println("[MySQL-compat] dang nhap " + ok + " mat " + (System.currentTimeMillis() - t1) + " ms");
                    if (ok) pump(client, upstream);
                    else { client.close(); upstream.close(); }
                } catch (Throwable e) {
                    System.out.println("[MySQL-compat] loi ket noi: " + e);
                    try { if (client != null) client.close(); upstream.close(); ss.close(); } catch (IOException ignore) {}
                }
            }
        }, "mysql-compat-auth");
        t.setDaemon(true);
        t.start();
        long t2 = System.currentTimeMillis();
        socket = new Socket("127.0.0.1", ss.getLocalPort());
        if (DEBUG) System.out.println("[MySQL-compat] connect() " + host + ":" + port + " user=" + user + " mat " + (System.currentTimeMillis() - t2) + " ms");
        socket.setTcpNoDelay(true);
        return socket;
    }

    public Socket beforeHandshake() { return socket; }
    public Socket afterHandshake() { return socket; }

    // ------------------------------------------------------------------ dang nhap

    static boolean handshake(Socket client, Socket upstream, String user, String pass) throws Exception {
        InputStream ui = upstream.getInputStream(); OutputStream uo = upstream.getOutputStream();
        InputStream ci = client.getInputStream(); OutputStream co = client.getOutputStream();

        byte[] g = readPacket(ui).data;
        if ((g[0] & 0xff) == 0xff) { writePacket(co, 0, g); return false; }
        int p = 1;
        int vEnd = indexOf(g, p, (byte) 0);
        String version = new String(g, p, vEnd - p, "ISO-8859-1"); p = vEnd + 1;
        int connId = le32(g, p); p += 4;
        byte[] salt1 = Arrays.copyOfRange(g, p, p + 8); p += 9;
        int caps = le16(g, p); p += 2;
        p += 1 + 2;                                   // charset, status
        caps |= le16(g, p) << 16; p += 2;
        int authLen = g[p] & 0xff; p += 1 + 10;
        int len2 = Math.max(13, authLen - 8);
        byte[] salt2 = Arrays.copyOfRange(g, p, Math.min(g.length, p + len2)); p += len2;
        String plugin = "mysql_native_password";
        if ((caps & PLUGIN_AUTH) != 0 && p < g.length) {
            int e = indexOf(g, p, (byte) 0); if (e < 0) e = g.length;
            plugin = new String(g, p, e - p, "ISO-8859-1");
        }
        byte[] nonce = concat(salt1, stripZero(salt2));

        // 1) gia lam may chu MySQL 5.x cho driver cu
        int fakeCaps = (caps & ~(PLUGIN_AUTH | DEPRECATE_EOF | SSL | COMPRESS | CONNECT_ATTRS | PLUGIN_AUTH_LENENC | SESSION_TRACK))
                | SECURE_CONNECTION | PROTOCOL_41 | LONG_PASSWORD;
        ByteArrayOutputStream fg = new ByteArrayOutputStream();
        fg.write(10);
        fg.write(version.getBytes("ISO-8859-1")); fg.write(0);
        fg.write(le(connId, 4));
        byte[] fakeSalt = "LongTinhSaltLongTinh".getBytes("ISO-8859-1");
        fg.write(fakeSalt, 0, 8); fg.write(0);
        fg.write(le(fakeCaps & 0xffff, 2));
        fg.write(33);                                  // utf8_general_ci
        fg.write(le(2, 2));
        fg.write(le(fakeCaps >>> 16, 2));
        fg.write(0); fg.write(new byte[10]);
        fg.write(fakeSalt, 8, 12); fg.write(0);
        writePacket(co, 0, fg.toByteArray());

        // 2) doc goi dang nhap cua driver cu
        Packet resp = readPacket(ci);
        byte[] r = resp.data;
        int cCaps = le32(r, 0);
        int q = 32;
        int uEnd = indexOf(r, q, (byte) 0); q = uEnd + 1;
        if ((cCaps & SECURE_CONNECTION) != 0) { q += 1 + (r[q] & 0xff); }
        else { int e = indexOf(r, q, (byte) 0); q = e + 1; }
        String db = null;
        if ((cCaps & CONNECT_WITH_DB) != 0 && q < r.length) {
            int e = indexOf(r, q, (byte) 0); if (e < 0) e = r.length;
            db = new String(r, q, e - q, "UTF-8");
        }

        // 3) dang nhap that len MySQL
        int upCaps = (cCaps & ~(SSL | COMPRESS | DEPRECATE_EOF | CONNECT_ATTRS | PLUGIN_AUTH_LENENC | SESSION_TRACK))
                | PROTOCOL_41 | SECURE_CONNECTION | LONG_PASSWORD | MULTI_RESULTS;
        if ((caps & PLUGIN_AUTH) != 0) upCaps |= PLUGIN_AUTH;
        if (db != null && db.length() > 0) upCaps |= CONNECT_WITH_DB; else upCaps &= ~CONNECT_WITH_DB;
        upCaps &= caps | PLUGIN_AUTH | PROTOCOL_41 | SECURE_CONNECTION | LONG_PASSWORD;
        ByteArrayOutputStream hr = new ByteArrayOutputStream();
        hr.write(le(upCaps, 4));
        hr.write(le(16 * 1024 * 1024, 4));
        hr.write(33);
        hr.write(new byte[23]);
        hr.write(user.getBytes("UTF-8")); hr.write(0);
        byte[] auth = scramble(plugin, pass, nonce);
        hr.write(auth.length); hr.write(auth);
        if ((upCaps & CONNECT_WITH_DB) != 0) { hr.write(db.getBytes("UTF-8")); hr.write(0); }
        if ((upCaps & PLUGIN_AUTH) != 0) { hr.write(plugin.getBytes("ISO-8859-1")); hr.write(0); }
        int seq = 1;
        writePacket(uo, seq++, hr.toByteArray());

        while (true) {
            Packet pk = readPacket(ui);
            seq = pk.seq + 1;
            byte[] d = pk.data;
            int h = d[0] & 0xff;
            if (h == 0x00) {                            // OK
                writePacket(co, resp.seq + 1, okPacket());
                return true;
            }
            if (h == 0xff) {                            // loi
                System.out.println("[MySQL-compat] MySQL tu choi dang nhap: " + errText(d));
                writePacket(co, resp.seq + 1, d);
                return false;
            }
            if (h == 0xfe) {                            // doi co che dang nhap
                int e = indexOf(d, 1, (byte) 0);
                plugin = new String(d, 1, e - 1, "ISO-8859-1");
                nonce = stripZero(Arrays.copyOfRange(d, e + 1, d.length));
                writePacket(uo, seq++, scramble(plugin, pass, nonce));
                continue;
            }
            if (h == 0x01) {                            // du lieu them cua caching_sha2
                if (d.length > 1 && d[1] == 3) continue;          // fast auth thanh cong, cho OK
                if (d.length > 1 && d[1] == 4) {                  // can mat khau day du -> xin khoa RSA
                    writePacket(uo, seq++, new byte[]{ 2 });
                    continue;
                }
                String pem = new String(d, 1, d.length - 1, "ISO-8859-1");
                if (pem.contains("BEGIN PUBLIC KEY")) {
                    writePacket(uo, seq++, rsaEncrypt(pem, pass, nonce));
                    continue;
                }
            }
            throw new IOException("goi dang nhap khong hieu: 0x" + Integer.toHexString(h));
        }
    }

    static byte[] scramble(String plugin, String pass, byte[] nonce) throws Exception {
        if (pass == null || pass.length() == 0) return new byte[0];
        byte[] pw = pass.getBytes("UTF-8");
        if ("caching_sha2_password".equals(plugin)) {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] s1 = md.digest(pw);
            byte[] s2 = md.digest(s1);
            md.reset(); md.update(s2); md.update(nonce);
            byte[] s3 = md.digest();
            for (int i = 0; i < s1.length; i++) s1[i] ^= s3[i];
            return s1;
        }
        if ("mysql_clear_password".equals(plugin)) return concat(pw, new byte[]{ 0 });
        MessageDigest md = MessageDigest.getInstance("SHA-1");      // mysql_native_password
        byte[] s1 = md.digest(pw);
        byte[] s2 = md.digest(s1);
        md.reset(); md.update(nonce); md.update(s2);
        byte[] s3 = md.digest();
        for (int i = 0; i < s1.length; i++) s1[i] ^= s3[i];
        return s1;
    }

    static byte[] rsaEncrypt(String pem, String pass, byte[] nonce) throws Exception {
        String b64 = pem.replaceAll("-----[A-Z ]+-----", "").replaceAll("\\s", "");
        PublicKey key = KeyFactory.getInstance("RSA").generatePublic(new X509EncodedKeySpec(java.util.Base64.getDecoder().decode(b64)));
        byte[] pw = concat(pass.getBytes("UTF-8"), new byte[]{ 0 });
        for (int i = 0; i < pw.length; i++) pw[i] ^= nonce[i % nonce.length];
        Cipher c = Cipher.getInstance("RSA/ECB/OAEPWithSHA-1AndMGF1Padding");
        c.init(Cipher.ENCRYPT_MODE, key);
        return c.doFinal(pw);
    }

    static byte[] okPacket() { return new byte[]{ 0, 0, 0, 2, 0, 0, 0 }; }

    static String errText(byte[] d) {
        try { int off = d.length > 3 && d[3] == '#' ? 9 : 3; return new String(d, off, d.length - off, "UTF-8"); }
        catch (Exception e) { return "?"; }
    }

    // ------------------------------------------------------------------ chuyen tiep

    static void pump(final Socket a, final Socket b) {
        Thread t = new Thread(new Runnable() { public void run() { copy(b, a); } }, "mysql-compat-down");
        t.setDaemon(true); t.start();
        copy(a, b);
    }

    static void copy(Socket from, Socket to) {
        byte[] buf = new byte[16384];
        try {
            InputStream in = from.getInputStream(); OutputStream out = to.getOutputStream();
            int n;
            while ((n = in.read(buf)) > 0) {
                if (DEBUG) System.out.println("[MySQL-compat] " + Thread.currentThread().getName() + " " + n + " byte: " + hex(buf, Math.min(n, 24)));
                out.write(buf, 0, n); out.flush();
            }
        } catch (IOException ignore) {
        } finally {
            try { from.close(); } catch (IOException ignore) {}
            try { to.close(); } catch (IOException ignore) {}
        }
    }

    // ------------------------------------------------------------------ goi tin

    static final class Packet { int seq; byte[] data; }

    static Packet readPacket(InputStream in) throws IOException {
        byte[] h = readFully(in, 4);
        int len = (h[0] & 0xff) | (h[1] & 0xff) << 8 | (h[2] & 0xff) << 16;
        Packet p = new Packet(); p.seq = h[3] & 0xff; p.data = readFully(in, len);
        return p;
    }

    static void writePacket(OutputStream out, int seq, byte[] data) throws IOException {
        byte[] h = { (byte) data.length, (byte) (data.length >> 8), (byte) (data.length >> 16), (byte) seq };
        out.write(h); out.write(data); out.flush();
    }

    static byte[] readFully(InputStream in, int n) throws IOException {
        byte[] b = new byte[n]; int o = 0;
        while (o < n) { int r = in.read(b, o, n - o); if (r < 0) throw new IOException("MySQL dong ket noi"); o += r; }
        return b;
    }

    static int indexOf(byte[] a, int from, byte v) { for (int i = from; i < a.length; i++) if (a[i] == v) return i; return -1; }
    static int le16(byte[] a, int p) { return (a[p] & 0xff) | (a[p + 1] & 0xff) << 8; }
    static int le32(byte[] a, int p) { return le16(a, p) | le16(a, p + 2) << 16; }
    static byte[] le(int v, int n) { byte[] b = new byte[n]; for (int i = 0; i < n; i++) b[i] = (byte) (v >>> (8 * i)); return b; }
    static byte[] concat(byte[] a, byte[] b) { byte[] c = Arrays.copyOf(a, a.length + b.length); System.arraycopy(b, 0, c, a.length, b.length); return c; }
    static byte[] stripZero(byte[] a) { int n = a.length; while (n > 0 && a[n - 1] == 0) n--; return Arrays.copyOf(a, n); }
}
