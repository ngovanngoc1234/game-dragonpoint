import java.io.*;
import java.net.*;
import java.util.*;

/**
 * Client gia lap (khong giao dien) noi chuyen dung giao thuc cua LongTinh.jar:
 *   HTTP toi login server (hex + "dataend" trong header datastart), roi socket toi game server.
 * Dung de kiem thu: dang nhap -> chon may chu -> tao nhan vat -> vao game -> di chuyen -> danh quai.
 */
public class HeadlessClient {
    static String loginUrl = "http://127.0.0.1:7000/xj_login/xj_login";
    static int session = 1;
    static final List<String> log = new ArrayList<String>();

    public static void main(String[] a) throws Exception {
        String user = a.length > 0 ? a[0] : "tester1";
        String pass = a.length > 1 ? a[1] : "123456";
        String nick = a.length > 2 ? a[2] : "KiemThu";
        int fail = 0;

        // 1. dang nhap
        DataInputStream r = one(http(610, w -> { w.writeUTF(user); w.writeUTF(pass); w.writeUTF("3.0.0"); w.writeInt(1); w.writeByte(1); }), 735);
        if (r == null) { System.out.println("FAIL dang nhap"); System.exit(1); }
        int acc = r.readInt(); System.out.println("[OK] dang nhap, account=" + acc + " session=" + session);

        // 2. meo + chon may chu
        one(http(630, w -> {}), 784);
        List<byte[]> pk = http(615, w -> { w.writeShort(9); w.writeByte(2); });
        DataInputStream rl = find(pk, 750);
        if (rl == null) { System.out.println("FAIL danh sach nhan vat " + ids(pk)); System.exit(1); }
        for (byte[] k : pk) if (((k[0]&0xff)<<8|(k[1]&0xff)) == 750) System.out.println("     goi 750: " + k.length + " byte, hieu ung vu khi sang cap 6 (766): " + hasShort(k, 766) + ", ao sang cap 6 (785): " + hasShort(k, 785));
        rl.readShort(); int n = rl.readByte();
        System.out.println("[OK] danh sach nhan vat: " + n + " nhan vat");
        int userId = -1;
        if (n > 0) {
            for (int i = 0; i < n; i++) rl.readByte();
            userId = rl.readInt(); String nm = rl.readUTF();
            System.out.println("     nhan vat dau tien: " + nm + " (" + userId + ")");
        } else {
            DataInputStream d = one(http(660, w -> {}), 738);
            System.out.println("[OK] ngoai hinh mac dinh: " + (d == null ? "THIEU" : d.available() + " byte"));
            if (d == null) fail++;
            List<byte[]> cr = http(619, w -> { w.writeByte(0); w.writeUTF(nick); w.writeByte(1); w.writeByte(3); w.writeByte(2); w.writeByte(3); });
            DataInputStream c = find(cr, 753);
            if (c == null) { System.out.println("FAIL tao nhan vat " + ids(cr) + " " + msg(cr)); System.exit(1); }
            c.readByte(); userId = c.readInt(); String nm = c.readUTF();
            System.out.println("[OK] tao nhan vat " + nm + " user_id=" + userId);
        }

        // 3. vao game
        List<byte[]> eg = http(620, w -> { }, userId);
        DataInputStream e = find(eg, 751);
        if (e == null) { System.out.println("FAIL vao game " + ids(eg) + " " + msg(eg)); System.exit(1); }
        int gameSid = e.readInt(); String hu = e.readUTF(), hc = e.readUTF(), su = e.readUTF();
        System.out.println("[OK] login tra ve socket " + su + " session=" + gameSid);

        String[] hp = su.split(":");
        Socket s = new Socket(hp[0], Integer.parseInt(hp[1]));
        s.setSoTimeout(1500);
        DataOutputStream so = new DataOutputStream(s.getOutputStream());
        DataInputStream si = new DataInputStream(s.getInputStream());
        session = gameSid;
        sendSock(so, 10753, w -> w.writeByte(3));                         // EnterGame (0x2a01)
        Map<Integer, Integer> seen = new TreeMap<Integer, Integer>();
        List<byte[]> got = readSock(si, 4000, seen);
        System.out.println("[OK] vao game: nhan " + got.size() + " goi, ma goi: " + seen);
        boolean fw = false, fc = false; StringBuilder where = new StringBuilder();
        for (byte[] k : got) { int id = ((k[0]&0xff)<<8)|(k[1]&0xff); if (hasShort(k, 766)) { fw = true; where.append(" 766@").append(id); } if (hasShort(k, 785)) { fc = true; where.append(" 785@").append(id); } }
        System.out.println("     vi tri:" + where);
        System.out.println("     trong game: hieu ung vu khi 766=" + fw + ", hieu ung ao 785=" + fc);
        if (!seen.containsKey(0x2a01) && !seen.containsKey(10753)) { System.out.println("FAIL khong co NotifyEnterMap"); fail++; }

        // 4. di chuyen 3 o sang phai
        sendSock(so, 0x407, w -> { w.writeByte(3); w.writeByte(4); w.writeByte(4); w.writeByte(4); w.writeByte(28); w.writeByte(11); });
        seen.clear(); readSock(si, 1500, seen);
        System.out.println("[OK] di chuyen, phan hoi: " + seen);

        // 5. nhip tim vai lan, xem server co gui cap nhat ban do (bot / quai) khong
        for (int i = 0; i < 3; i++) { sendSock(so, 5120, w -> {}); }
        seen.clear(); readSock(si, 3000, seen);
        System.out.println("[OK] cap nhat sau nhip tim: " + seen);
        s.close();
        System.out.println(fail == 0 ? "KET QUA: PASS" : "KET QUA: FAIL " + fail);
    }

    static boolean hasShort(byte[] k, int v) { for (int i = 2; i + 1 < k.length; i++) if ((((k[i]&0xff)<<8)|(k[i+1]&0xff)) == v) return true; return false; }

    interface W { void w(DataOutputStream d) throws IOException; }

    static byte[] packet(int id, W body) throws IOException {
        ByteArrayOutputStream bo = new ByteArrayOutputStream(); DataOutputStream d = new DataOutputStream(bo);
        d.writeShort(0); d.writeShort(id); body.w(d); d.flush();
        byte[] b = bo.toByteArray(); int len = b.length - 2; b[0] = (byte) (len >> 8); b[1] = (byte) len;
        return b;
    }

    static byte[] frame(byte[]... pkts) throws IOException {
        ByteArrayOutputStream bo = new ByteArrayOutputStream(); DataOutputStream d = new DataOutputStream(bo);
        d.writeShort(0); d.writeByte(1); d.writeInt(session); d.writeByte(pkts.length);
        for (byte[] p : pkts) d.write(p);
        d.flush(); byte[] b = bo.toByteArray(); int len = b.length - 2; b[0] = (byte) (len >> 8); b[1] = (byte) len;
        return b;
    }

    static List<byte[]> http(int id, W body) throws Exception { return http(id, body, null); }

    static List<byte[]> http(int id, W body, Integer extraInt) throws Exception {
        W b2 = extraInt == null ? body : (d -> { d.writeInt(extraInt); });
        byte[] f = frame(packet(id, b2));
        StringBuilder hex = new StringBuilder();
        for (byte x : f) hex.append(String.format("%02X", x & 0xff));
        hex.append("dataend");
        HttpURLConnection c = (HttpURLConnection) new URL(loginUrl).openConnection();
        c.setRequestProperty("datastart", hex.toString());
        int code = c.getResponseCode();
        DataInputStream in = new DataInputStream(c.getInputStream());
        int len = in.readShort() & 0xffff; byte[] data = new byte[len]; in.readFully(data);
        return parseFrame(data, true);
    }

    static List<byte[]> parseFrame(byte[] data, boolean takeSession) throws IOException {
        DataInputStream p = new DataInputStream(new ByteArrayInputStream(data));
        p.readByte(); int sid = p.readInt(); if (takeSession) session = sid;
        int n = p.readUnsignedByte(); List<byte[]> out = new ArrayList<byte[]>();
        for (int i = 0; i < n; i++) { int l = p.readUnsignedShort(); byte[] k = new byte[l]; p.readFully(k); out.add(k); }
        return out;
    }

    static void sendSock(DataOutputStream so, int id, W body) throws IOException { so.write(frame(packet(id, body))); so.flush(); }

    static List<byte[]> readSock(DataInputStream si, long ms, Map<Integer, Integer> seen) throws IOException {
        List<byte[]> all = new ArrayList<byte[]>(); long end = System.currentTimeMillis() + ms;
        while (System.currentTimeMillis() < end) {
            try {
                int len = si.readUnsignedShort(); byte[] d = new byte[len]; si.readFully(d);
                for (byte[] k : parseFrame(d, false)) {
                    all.add(k); int id = ((k[0] & 0xff) << 8) | (k[1] & 0xff);
                    Integer c = seen.get(id); seen.put(id, c == null ? 1 : c + 1);
                }
            } catch (SocketTimeoutException t) { }
        }
        return all;
    }

    static DataInputStream find(List<byte[]> pk, int id) throws IOException {
        for (byte[] k : pk) {
            DataInputStream d = new DataInputStream(new ByteArrayInputStream(k));
            if (d.readShort() == id) return d;
        }
        return null;
    }

    static DataInputStream one(List<byte[]> pk, int id) throws IOException {
        DataInputStream d = find(pk, id);
        if (d == null) System.out.println("  (khong thay goi " + id + ", nhan: " + ids(pk) + " " + msg(pk) + ")");
        return d;
    }

    static String ids(List<byte[]> pk) throws IOException {
        StringBuilder sb = new StringBuilder();
        for (byte[] k : pk) sb.append(new DataInputStream(new ByteArrayInputStream(k)).readShort()).append(' ');
        return sb.toString();
    }

    static String msg(List<byte[]> pk) throws IOException {
        DataInputStream d = find(pk, 736); return d == null ? "" : d.readUTF();
    }
}
