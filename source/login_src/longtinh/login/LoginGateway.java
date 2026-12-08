package longtinh.login;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import com.sun.net.httpserver.HttpServer;

import hero.login.rmi.IYOYOLoginRMI;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.rmi.Naming;
import java.security.MessageDigest;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;
import java.util.Properties;
import java.util.Random;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executors;

/**
 * May chu dang nhap cho client Long Tinh (thay the cho webapp xj_login bi thieu).
 *
 * Giao thuc (lay tu client): HTTP, header "datastart" = hex(goi tin) + "dataend".
 * Goi gui:  short len | byte gameId | int sessionId | byte n | n x (short len | short msgId | body)
 * Goi tra:  short len | byte gameId | int sessionId | byte n | n x (short len | short msgId | body)
 *
 * Ket noi toi game server qua RMI (rmi://127.0.0.1:10002/hero1) de lay danh sach nhan vat,
 * tao/xoa nhan vat va tao session vao game; tai khoan luu trong DB xj_account.
 */
public class LoginGateway implements HttpHandler {

    static final class LoginSession {
        int accountId; String username; short serverId = 9; long touched = System.currentTimeMillis();
    }

    final Properties cfg = new Properties();
    final ConcurrentHashMap<Integer, LoginSession> sessions = new ConcurrentHashMap<Integer, LoginSession>();
    final Random rnd = new Random();
    volatile IYOYOLoginRMI rmi;

    public static void main(String[] args) throws Exception {
        LoginGateway g = new LoginGateway();
        String file = args.length > 0 ? args[0] : "gateway.properties";
        try {
            loadInto(g.cfg, new File(file));
        } catch (Exception e) {
            System.out.println("Khong doc duoc " + file + ", dung cau hinh mac dinh");
        }
        // Mat khau DB va token quan tri nam trong file rieng KHONG dua len git (gateway.local.properties
        // canh gateway.properties); gia tri trong file nay ghi de len gateway.properties.
        File local = localConfigFile(file);
        if (local.isFile()) {
            loadInto(g.cfg, local);
        } else {
            System.out.println("[LoginGateway] chua co " + local.getPath()
                    + " (chay CaiDat_Database.bat de tao, hoac sao chep tu gateway.local.properties.example)");
        }
        String tokenProblem = adminTokenProblem(g.cfg.getProperty(ADMIN_TOKEN_KEY));
        if (tokenProblem != null) {
            throw new IllegalStateException("May chu dang nhap KHONG khoi dong: " + tokenProblem
                    + " Dat " + ADMIN_TOKEN_KEY + " (it nhat " + MIN_ADMIN_TOKEN_LENGTH + " ky tu ngau nhien) trong "
                    + local.getPath() + " hoac chay: QuanLyServer.bat -> Cap nhat (tu tao token moi).");
        }
        Class.forName("com.mysql.jdbc.Driver");
        int port = Integer.parseInt(g.cfg.getProperty("http_port", "7000"));
        HttpServer server = HttpServer.create(new InetSocketAddress(port), 128);
        server.createContext("/", g);
        server.setExecutor(Executors.newFixedThreadPool(16));
        server.start();
        ChargeService.start(g, Integer.parseInt(g.cfg.getProperty("charge_port", "999")));
        System.out.println("[LoginGateway] dang chay tai http://0.0.0.0:" + port + "/xj_login/xj_login");
    }

    String c(String k, String d) { return cfg.getProperty(k, d); }

    static final String ADMIN_TOKEN_KEY = "topup_admin_token";
    static final int MIN_ADMIN_TOKEN_LENGTH = 32;

    /** Token quan tri sau khi da kiem tra luc khoi dong (main tu choi chay neu token rong hoac ngan). */
    String adminToken() { return c(ADMIN_TOKEN_KEY, "").trim(); }

    /** null neu token dung duoc; nguoc lai la ly do (tieng Viet khong dau). */
    static String adminTokenProblem(String token) {
        String t = token == null ? "" : token.trim();
        if (t.isEmpty()) return "chua dat " + ADMIN_TOKEN_KEY + ".";
        if (t.length() < MIN_ADMIN_TOKEN_LENGTH) {
            return ADMIN_TOKEN_KEY + " chi co " + t.length() + " ky tu, can it nhat " + MIN_ADMIN_TOKEN_LENGTH + ".";
        }
        return null;
    }

    /** gateway.properties -> gateway.local.properties (cung thu muc). */
    static File localConfigFile(String file) {
        File f = new File(file);
        String name = f.getName();
        int dot = name.lastIndexOf('.');
        String localName = (dot > 0 ? name.substring(0, dot) : name) + ".local" + (dot > 0 ? name.substring(dot) : "");
        File parent = f.getParentFile();
        return parent == null ? new File(localName) : new File(parent, localName);
    }

    private static void loadInto(Properties target, File f) throws java.io.IOException {
        InputStream in = new FileInputStream(f);
        try {
            target.load(new InputStreamReader(in, "UTF-8"));
        } finally {
            in.close();
        }
    }

    // ------------------------------------------------------------------ HTTP

    public void handle(HttpExchange ex) {
        byte[] resp;
        try {
            String hex = ex.getRequestHeaders().getFirst("datastart");
            if (hex == null || hex.length() == 0) {
                byte[] body = readAll(ex.getRequestBody());
                hex = new String(body, "ISO-8859-1");
                int k = hex.indexOf("datastart=");
                if (k >= 0) hex = hex.substring(k + 10);
            }
            if (hex == null || hex.trim().length() == 0) {
                byte[] msg = "Long Tinh login gateway OK".getBytes("UTF-8");
                ex.sendResponseHeaders(200, msg.length);
                ex.getResponseBody().write(msg);
                ex.close();
                return;
            }
            String host = ex.getRequestHeaders().getFirst("Host");
            resp = process(decodeHex(hex.trim()), host);
        } catch (Throwable t) {
            t.printStackTrace();
            resp = frame(0, new ArrayList<byte[]>());
        }
        try {
            ex.getResponseHeaders().set("Content-Type", "application/octet-stream");
            ex.sendResponseHeaders(200, resp.length);
            OutputStream os = ex.getResponseBody();
            os.write(resp);
            os.close();
        } catch (Exception e) {
            // client da dong ket noi
        } finally {
            ex.close();
        }
    }

    static byte[] readAll(InputStream in) throws Exception {
        ByteArrayOutputStream bo = new ByteArrayOutputStream();
        byte[] buf = new byte[4096]; int n;
        while ((n = in.read(buf)) > 0) bo.write(buf, 0, n);
        return bo.toByteArray();
    }

    static byte[] decodeHex(String s) {
        if (s.endsWith("dataend")) s = s.substring(0, s.length() - 7);
        byte[] out = new byte[s.length() / 2];
        for (int i = 0; i < out.length; i++) out[i] = (byte) Integer.parseInt(s.substring(i * 2, i * 2 + 2), 16);
        return out;
    }

    // ------------------------------------------------------------------ dong goi

    byte[] process(byte[] req, String host) throws Exception {
        DataInputStream in = new DataInputStream(new ByteArrayInputStream(req));
        in.readShort();                    // tong do dai
        byte gameId = in.readByte();
        int sid = in.readInt();
        int n = in.readUnsignedByte();
        List<byte[]> out = new ArrayList<byte[]>();
        int[] sidHolder = { sid };
        for (int i = 0; i < n; i++) {
            int len = in.readUnsignedShort();
            byte[] pkt = new byte[len];
            in.readFully(pkt);
            DataInputStream p = new DataInputStream(new ByteArrayInputStream(pkt));
            short id = p.readShort();
            try {
                handlePacket(id, p, sidHolder, out, host);
            } catch (Throwable t) {
                System.out.println("[LoginGateway] loi xu ly goi " + id + ": " + t);
                t.printStackTrace();
                out.add(msg(736, "Lỗi máy chủ đăng nhập: " + t.getMessage()));
            }
        }
        return frame(sidHolder[0], out, gameId);
    }

    static byte[] frame(int sid, List<byte[]> packets) { return frame(sid, packets, (byte) 1); }

    static byte[] frame(int sid, List<byte[]> packets, byte gameId) {
        try {
            ByteArrayOutputStream body = new ByteArrayOutputStream();
            DataOutputStream d = new DataOutputStream(body);
            d.writeByte(gameId);
            d.writeInt(sid);
            d.writeByte(packets.size());
            for (byte[] p : packets) { d.writeShort(p.length); d.write(p); }
            d.flush();
            byte[] b = body.toByteArray();
            ByteArrayOutputStream all = new ByteArrayOutputStream();
            DataOutputStream a = new DataOutputStream(all);
            a.writeShort(b.length);
            a.write(b);
            a.flush();
            return all.toByteArray();
        } catch (Exception e) { throw new RuntimeException(e); }
    }

    static final class Pkt {
        final ByteArrayOutputStream bo = new ByteArrayOutputStream();
        final DataOutputStream d = new DataOutputStream(bo);
        Pkt(int id) { try { d.writeShort(id); } catch (Exception e) { throw new RuntimeException(e); } }
        Pkt b(int v) { try { d.writeByte(v); } catch (Exception e) { throw new RuntimeException(e); } return this; }
        Pkt s(int v) { try { d.writeShort(v); } catch (Exception e) { throw new RuntimeException(e); } return this; }
        Pkt i(int v) { try { d.writeInt(v); } catch (Exception e) { throw new RuntimeException(e); } return this; }
        Pkt u(String v) { try { d.writeUTF(v == null ? "" : v); } catch (Exception e) { throw new RuntimeException(e); } return this; }
        Pkt raw(byte[] v) { try { if (v != null) d.write(v); } catch (Exception e) { throw new RuntimeException(e); } return this; }
        byte[] get() { return bo.toByteArray(); }
    }

    static byte[] msg(int id, String text) { return new Pkt(id).u(text).get(); }

    // ------------------------------------------------------------------ xu ly

    void handlePacket(short id, DataInputStream p, int[] sid, List<byte[]> out, String host) throws Exception {
        switch (id) {
            case 610: {                                            // dang nhap
                String user = p.readUTF(), pass = p.readUTF();
                loginOrRegister(user, pass, false, sid, out);
                break;
            }
            case 613: case 616: {                                  // dang nhap ban test / ban moi
                if (id == 613) p.readUTF();
                String user = p.readUTF(), pass = p.readUTF();
                loginOrRegister(user, pass, false, sid, out);
                break;
            }
            case 618: {                                            // dang ky
                p.readUTF();
                String user = p.readUTF(), pass = p.readUTF();
                loginOrRegister(user, pass, true, sid, out);
                break;
            }
            case 667: {                                            // dang ky nhanh
                String user = "lt" + (100000 + rnd.nextInt(899999));
                String pass = String.valueOf(100000 + rnd.nextInt(899999));
                if (createAccount(user, pass) > 0)
                    out.add(new Pkt(783).u(user).u(pass).u("Tài khoản: " + user + "\nMật khẩu: " + pass).get());
                else out.add(msg(736, "Không tạo được tài khoản"));
                break;
            }
            case 614: {                                            // doi mat khau
                String user = p.readUTF(), oldp = p.readUTF(), newp = p.readUTF();
                Integer acc = checkAccount(user, oldp);
                if (acc == null) out.add(msg(736, "Sai tài khoản hoặc mật khẩu cũ"));
                else {
                    update("UPDATE account SET password=? WHERE account_id=?", newp, acc);
                    out.add(msg(736, "Đổi mật khẩu thành công"));
                }
                break;
            }
            case 615: {                                            // chon may chu -> danh sach nhan vat
                LoginSession ls = need(sid[0], out); if (ls == null) return;
                ls.serverId = p.readShort();
                if (ls.serverId <= 0) ls.serverId = (short) Integer.parseInt(c("server_id", "9"));
                out.add(roleList(ls));
                break;
            }
            case 660: {                                            // ngoai hinh mac dinh khi tao nhan vat
                out.add(new Pkt(738).raw(rmi().listDefaultRole()).get());
                break;
            }
            case 619: {                                            // tao nhan vat
                LoginSession ls = need(sid[0], out); if (ls == null) return;
                byte place = p.readByte();
                String name = p.readUTF().trim();
                byte clan = p.readByte(), voc = p.readByte(), sex = p.readByte(), type = p.readByte();
                createRole(ls, place, name, clan, voc, sex, type, out);
                break;
            }
            case 611: {                                            // xoa nhan vat
                LoginSession ls = need(sid[0], out); if (ls == null) return;
                int uid = p.readInt();
                if (!ownsRole(ls, uid)) { out.add(msg(736, "Nhân vật không thuộc tài khoản này")); return; }
                rmi().deleteRole(uid);
                updateAcc("DELETE FROM role WHERE user_id=? AND account_id=?", uid, ls.accountId);
                out.add(new Pkt(752).i(uid).get());
                break;
            }
            case 620: {                                            // vao game
                LoginSession ls = need(sid[0], out); if (ls == null) return;
                int uid = p.readInt();
                if (!ownsRole(ls, uid)) { out.add(msg(736, "Nhân vật không thuộc tài khoản này")); return; }
                rmi().resetPlayersStatus(ls.accountId);
                int gameSid = rmi().createSessionID(uid, ls.accountId);
                // SessionServiceImpl.createSession chi tra -1 khi het cho; ID sinh theo thoi gian nen co the am -> van hop le
                if (gameSid == -1 || gameSid == 0) { out.add(msg(736, "Máy chủ game đầy hoặc chưa sẵn sàng")); return; }
                String h = publicHost(host);
                out.add(new Pkt(751).i(gameSid)
                        .u("http://" + h + ":" + c("game_http_port", "6752"))
                        .u(c("game_http_context", "/"))
                        .u(h + ":" + c("game_socket_port", "6751")).get());
                sessions.remove(sid[0]);
                System.out.println("[LoginGateway] " + ls.username + " vao game, user_id=" + uid + " session=" + gameSid);
                break;
            }
            case 630: {                                            // meo khi tai game
                String[] tips = c("tips", "Mời bạn đến với Long Tinh!|Đánh quái theo nhóm để nhận thêm kinh nghiệm.|Trang bị phát sáng khi khảm đủ bảo thạch.|Đi phó bản để nhận đồ tốt.").split("\\|");
                Pkt k = new Pkt(784).b(10).s(tips.length);
                for (String t : tips) k.u(t);
                out.add(k.get());
                break;
            }
            default:
                // nhip tim (5120, 2049) va cac goi khong can tra loi
                break;
        }
    }

    void loginOrRegister(String user, String pass, boolean register, int[] sid, List<byte[]> out) throws Exception {
        user = user.trim();
        if (user.length() < 3 || pass.length() < 3) { out.add(msg(736, "Tài khoản/mật khẩu tối thiểu 3 ký tự")); return; }
        Integer acc;
        if (register) {
            if (accountIdOf(user) != null) { out.add(msg(736, "Tài khoản đã tồn tại")); return; }
            int a = createAccount(user, pass);
            acc = a > 0 ? Integer.valueOf(a) : null;
        } else {
            acc = checkAccount(user, pass);
            if (acc == null && Boolean.parseBoolean(c("auto_register", "true")) && accountIdOf(user) == null) {
                int a = createAccount(user, pass);
                acc = a > 0 ? Integer.valueOf(a) : null;
            }
        }
        if (acc == null) { out.add(msg(736, "Sai tài khoản hoặc mật khẩu")); return; }
        Integer ban = queryAccInt("SELECT ban FROM account WHERE account_id=?", acc);
        if (ban != null && ban != 0) { out.add(msg(736, "Tài khoản đã bị khóa")); return; }
        int newSid = 100000 + rnd.nextInt(900000000);
        LoginSession ls = new LoginSession();
        ls.accountId = acc; ls.username = user;
        sessions.put(newSid, ls);
        sid[0] = newSid;
        Pkt k = new Pkt(735).i(acc).u("");
        String[] names = c("server_names", "Long Tinh").split("\\|");
        String[] ids = c("server_ids", c("server_id", "9")).split("\\|");
        k.b(ids.length);
        for (int i = 0; i < ids.length; i++) {
            k.b(i + 1).s(Short.parseShort(ids[i].trim())).u(i < names.length ? names[i] : ("Máy chủ " + (i + 1))).b(1).b(1);
        }
        out.add(k.get());
        updateAcc("INSERT INTO account_login_log(account_id,login_time) VALUES (?,NOW())", acc, null);
        System.out.println("[LoginGateway] dang nhap: " + user + " (account " + acc + ")");
    }

    byte[] roleList(LoginSession ls) throws Exception {
        List<int[]> roles = new ArrayList<int[]>();
        Connection cn = acc();
        try {
            PreparedStatement ps = cn.prepareStatement(
                    "SELECT user_id, sequence FROM role WHERE account_id=? AND server_id=? ORDER BY sequence LIMIT 3");
            ps.setInt(1, ls.accountId); ps.setShort(2, ls.serverId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) roles.add(new int[]{ rs.getInt(1), rs.getInt(2) });
            rs.close(); ps.close();
        } finally { cn.close(); }
        int[] ids = new int[roles.size()];
        for (int i = 0; i < ids.length; i++) ids[i] = roles.get(i)[0];
        byte[] view = ids.length > 0 ? rmi().listRole(ids) : new byte[0];
        Pkt k = new Pkt(750).s(ls.serverId).b(ids.length);
        for (int[] r : roles) k.b(Math.max(0, Math.min(2, r[1])));
        k.raw(view);
        return k.get();
    }

    void createRole(LoginSession ls, byte place, String name, byte clan, byte voc, byte sex, byte type, List<byte[]> out) throws Exception {
        if (name.length() == 0 || name.length() > 12) { out.add(msg(736, "Tên nhân vật dài 1-12 ký tự")); return; }
        Integer exists = queryAccInt("SELECT COUNT(*) FROM role WHERE nickname=?", name);
        Integer exists2 = queryGameInt("SELECT COUNT(*) FROM player WHERE nickname=?", name);
        if ((exists != null && exists > 0) || (exists2 != null && exists2 > 0)) {
            out.add(msg(736, "Tên nhân vật đã có người dùng")); return;
        }
        Integer cnt = queryAccInt("SELECT COUNT(*) FROM role WHERE account_id=? AND server_id=" + ls.serverId, ls.accountId);
        if (cnt != null && cnt >= 3) { out.add(msg(736, "Mỗi tài khoản tối đa 3 nhân vật")); return; }
        int uid;
        synchronized (this) {
            Integer a = queryAccInt("SELECT IFNULL(MAX(user_id),0) FROM role", null);
            Integer b = queryGameInt("SELECT IFNULL(MAX(user_id),0) FROM player", null);
            uid = Math.max(1000, Math.max(a == null ? 0 : a, b == null ? 0 : b)) + 1;
            byte[] desc = rmi().createRole(ls.accountId, ls.serverId, uid,
                    new String[]{ name, String.valueOf(clan), String.valueOf(voc), String.valueOf(sex), String.valueOf(type) });
            if (desc == null) { out.add(msg(736, "Tạo nhân vật thất bại")); return; }
            Connection cn = acc();
            try {
                PreparedStatement ps = cn.prepareStatement(
                        "INSERT INTO role(account_id,user_id,nickname,sequence,server_id,create_time) VALUES (?,?,?,?,?,NOW())");
                ps.setInt(1, ls.accountId); ps.setInt(2, uid); ps.setString(3, name); ps.setInt(4, place); ps.setShort(5, ls.serverId);
                ps.executeUpdate(); ps.close();
            } finally { cn.close(); }
            out.add(new Pkt(753).b(place).raw(desc).get());
        }
    }

    // ------------------------------------------------------------------ DB / RMI

    IYOYOLoginRMI rmi() throws Exception {
        IYOYOLoginRMI r = rmi;
        if (r == null) {
            r = (IYOYOLoginRMI) Naming.lookup(c("rmi_url", "rmi://127.0.0.1:10002/hero1"));
            rmi = r;
        }
        return r;
    }

    LoginSession need(int sid, List<byte[]> out) {
        LoginSession ls = sessions.get(sid);
        if (ls == null) out.add(msg(736, "Phiên đăng nhập hết hạn, hãy đăng nhập lại"));
        else ls.touched = System.currentTimeMillis();
        return ls;
    }

    String publicHost(String hostHeader) {
        String h = c("public_host", "").trim();
        if (h.length() > 0) return h;
        if (hostHeader != null && hostHeader.length() > 0) {
            int k = hostHeader.lastIndexOf(':');
            return k > 0 ? hostHeader.substring(0, k) : hostHeader;
        }
        return "127.0.0.1";
    }

    Connection acc() throws Exception {
        return DriverManager.getConnection("jdbc:mysql://" + c("db_host", "127.0.0.1:3306") + "/" + c("account_db", "xj_account")
                + "?useUnicode=true&characterEncoding=utf-8", c("db_user", "root"), c("db_password", ""));
    }

    Connection game() throws Exception {
        return DriverManager.getConnection("jdbc:mysql://" + c("db_host", "127.0.0.1:3306") + "/" + c("game_db", "xj_gameserver_9")
                + "?useUnicode=true&characterEncoding=utf-8", c("db_user", "root"), c("db_password", ""));
    }

    Integer accountIdOf(String user) throws Exception {
        Connection cn = acc();
        try {
            PreparedStatement ps = cn.prepareStatement("SELECT account_id FROM account WHERE username=? LIMIT 1");
            ps.setString(1, user);
            ResultSet rs = ps.executeQuery();
            return rs.next() ? Integer.valueOf(rs.getInt(1)) : null;
        } finally { cn.close(); }
    }

    Integer checkAccount(String user, String pass) throws Exception {
        Connection cn = acc();
        try {
            PreparedStatement ps = cn.prepareStatement("SELECT account_id, password FROM account WHERE username=? LIMIT 1");
            ps.setString(1, user);
            ResultSet rs = ps.executeQuery();
            if (!rs.next()) return null;
            String stored = rs.getString(2);
            if (stored == null) return null;
            if (stored.equals(pass) || stored.equalsIgnoreCase(md5(pass))) return rs.getInt(1);
            return null;
        } finally { cn.close(); }
    }

    synchronized int createAccount(String user, String pass) throws Exception {
        Connection cn = acc();
        try {
            ResultSet rs = cn.createStatement().executeQuery("SELECT IFNULL(MAX(account_id),0)+1 FROM account");
            rs.next();
            int id = Math.max(rs.getInt(1), 1);
            if (id >= 900000 && id < 900100) id = 900100;   // tranh vung id cua bot
            PreparedStatement ps = cn.prepareStatement("INSERT INTO account(account_id,username,password,type,publisher,curr_publisher,"
                    + "client_jar_type,client_version,msisdn,agent,create_time,update_time,ban) VALUES (?,?,?,1,0,0,'normal','3.0.0','j2me','j2me',NOW(),NOW(),0)");
            ps.setInt(1, id); ps.setString(2, user); ps.setString(3, pass);
            ps.executeUpdate(); ps.close();
            System.out.println("[LoginGateway] tao tai khoan moi: " + user + " (account " + id + ")");
            return id;
        } finally { cn.close(); }
    }

    boolean ownsRole(LoginSession ls, int uid) throws Exception {
        Integer n = queryAccInt("SELECT COUNT(*) FROM role WHERE user_id=" + uid + " AND account_id=?", ls.accountId);
        return n != null && n > 0;
    }

    Integer queryAccInt(String sql, Object param) throws Exception { return queryInt(acc(), sql, param); }
    Integer queryGameInt(String sql, Object param) throws Exception { return queryInt(game(), sql, param); }

    static Integer queryInt(Connection cn, String sql, Object param) throws Exception {
        try {
            PreparedStatement ps = cn.prepareStatement(sql);
            if (param instanceof Integer) ps.setInt(1, (Integer) param);
            else if (param != null) ps.setString(1, param.toString());
            ResultSet rs = ps.executeQuery();
            return rs.next() ? Integer.valueOf(rs.getInt(1)) : null;
        } finally { cn.close(); }
    }

    void update(String sql, String s, int i) throws Exception {
        Connection cn = acc();
        try {
            PreparedStatement ps = cn.prepareStatement(sql);
            ps.setString(1, s); ps.setInt(2, i);
            ps.executeUpdate();
        } finally { cn.close(); }
    }

    void updateAcc(String sql, int a, Integer b) {
        try {
            Connection cn = acc();
            try {
                PreparedStatement ps = cn.prepareStatement(sql);
                ps.setInt(1, a);
                if (b != null) ps.setInt(2, b);
                ps.executeUpdate();
            } finally { cn.close(); }
        } catch (Exception e) {
            System.out.println("[LoginGateway] " + e.getMessage());
        }
    }

    static String md5(String s) {
        try {
            byte[] d = MessageDigest.getInstance("MD5").digest(s.getBytes("UTF-8"));
            StringBuilder sb = new StringBuilder();
            for (byte x : d) sb.append(String.format("%02x", x));
            return sb.toString();
        } catch (Exception e) { return ""; }
    }
}
