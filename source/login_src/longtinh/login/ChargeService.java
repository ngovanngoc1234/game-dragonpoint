package longtinh.login;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import com.sun.net.httpserver.HttpServer;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.net.URLDecoder;
import java.net.InetAddress;
import java.security.MessageDigest;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.Executors;

/**
 * Dich vu diem (Point) thay cho trung tam thanh toan ben ngoai ma game server goi toi (http://localhost:999/charge/...).
 * So du luu o xj_account.account.game_point_amount. Tra loi theo dinh dang game server mong doi:
 *   thanh cong "0#...", that bai "1#thong bao".
 */
public class ChargeService implements HttpHandler {
    private final LoginGateway gw;
    private final GameAdminService admin;
    private volatile boolean topupSchemaReady;

    ChargeService(LoginGateway gw) {
        this.gw = gw;
        this.admin = new GameAdminService(gw);
    }

    static void start(LoginGateway gw, int port) {
        try {
            HttpServer s = HttpServer.create(new InetSocketAddress("127.0.0.1", port), 64);
            s.createContext("/", new ChargeService(gw));
            s.setExecutor(Executors.newFixedThreadPool(4));
            s.start();
            System.out.println("[Charge] dich vu diem chay tai http://127.0.0.1:" + port + "/charge/");
        } catch (Exception e) {
            System.out.println("[Charge] khong mo duoc cong " + port + ": " + e.getMessage());
        }
    }

    public void handle(HttpExchange ex) {
        String out;
        int status = 200;
        try {
            String path = ex.getRequestURI().getPath();
            if ("/admin/shutdown".equals(path)) {
                try {
                    handleShutdown(ex);
                } finally {
                    ex.close();
                }
                return;
            }
            if (path.startsWith("/admin") && !"/admin/topup".equals(path) && !"/admin/topup/".equals(path)) {
                admin.handle(ex);
                return;
            }
            if ("/admin/topup".equals(path) || "/admin/topup/".equals(path)) {
                try {
                    handleAdminTopup(ex);
                } finally {
                    ex.close();
                }
                return;
            }
            Map<String, String> p = params(ex);
            int acc = num(p.get("userid"));
            if (path.endsWith("/getpointgame")) {
                out = "0#" + balance(acc);
            } else if (path.endsWith("/reductpoint")) {
                int pt = num(p.get("point"));
                synchronized (ChargeService.class) {
                    int bal = balance(acc);
                    if (pt <= 0 || bal < pt) out = "1#Không đủ điểm (còn " + bal + ")";
                    else {
                        change(acc, -pt);
                        out = "0#Đã trừ " + pt + " điểm#" + p.get("gameid") + acc + System.currentTimeMillis();
                    }
                }
            } else if (path.endsWith("/addpoint")) {
                status = 403;
                out = "1#API cộng điểm cũ đã khóa. Hãy dùng trang quản trị nạp thủ công trên localhost.";
            } else if (path.endsWith("querydeductlist.php") || path.endsWith("queryaddlist.php")) {
                out = "Chưa có giao dịch";
            } else if (path.endsWith("/createpassportid")) {
                out = "0";
            } else {
                out = "1#Chưa tích hợp nhà cung cấp thanh toán. Hãy dùng trang nạp thủ công trên máy chủ.";
            }
        } catch (Exception e) {
            out = "1#Lỗi dịch vụ điểm: " + e.getMessage();
            status = 500;
        }
        try {
            send(ex, status, "text/plain; charset=utf-8", out);
        } catch (Exception e) {
            System.out.println("[Charge] khong gui duoc phan hoi: " + e.getMessage());
        } finally { ex.close(); }
    }

    /**
     * Tat server an toan (QuanLyServer.ps1 goi khi bam "Dung server"): chi nhan POST tu localhost kem
     * header X-Admin-Token = topup_admin_token. System.exit chay shutdown hook -> luu nhan vat + ghi lich su,
     * khac voi kill tien trinh (mat du lieu chua luu).
     */
    private void handleShutdown(HttpExchange ex) throws Exception {
        InetAddress remote = ex.getRemoteAddress().getAddress();
        if (remote == null || !remote.isLoopbackAddress() || !allowedHost(ex)) {
            send(ex, 403, "text/plain; charset=utf-8", "1#Chi cho phep tu localhost");
            return;
        }
        if (!"POST".equalsIgnoreCase(ex.getRequestMethod()) || ex.getRequestHeaders().getFirst("Origin") != null) {
            send(ex, 405, "text/plain; charset=utf-8", "1#Chi nhan POST");
            return;
        }
        String adminToken = gw.c("topup_admin_token", "adminrubi").trim();
        if (adminToken.isEmpty()) adminToken = "adminrubi";
        if (!tokenMatches(ex.getRequestHeaders().getFirst("X-Admin-Token"), adminToken)) {
            send(ex, 403, "text/plain; charset=utf-8", "1#Token quan tri khong dung");
            return;
        }
        System.out.println("[Shutdown] nhan lenh tat server tu " + remote.getHostAddress());
        try {
            // Tao va chay luong tat TRUOC khi tra loi: neu loi thi bao that bai ngay, khong de script cho vo ich.
            Thread t = new Thread(EXIT_TASK, "LongTinh-AdminShutdown");
            t.setDaemon(false);
            t.start();
        } catch (Throwable e) {
            System.out.println("[Shutdown] khong tat duoc: " + e);
            send(ex, 500, "text/plain; charset=utf-8", "1#Khong tat duoc server: " + e);
            return;
        }
        send(ex, 200, "text/plain; charset=utf-8", "0#SHUTDOWN_OK");
    }

    /**
     * Nap san luc khoi dong (khong nap luc tat): neu file jar bi thay trong khi server dang chay,
     * class nap tre se loi NoClassDefFoundError va lenh tat se khong chay.
     */
    private static final Runnable EXIT_TASK = new Runnable() {
        public void run() {
            try { Thread.sleep(500); } catch (InterruptedException ignored) { }
            System.exit(0);
        }
    };

    private void handleAdminTopup(HttpExchange ex) throws Exception {
        InetAddress remote = ex.getRemoteAddress().getAddress();
        if (remote == null || !remote.isLoopbackAddress() || !allowedHost(ex)) {
            send(ex, 403, "text/html; charset=utf-8", page("Chỉ cho phép truy cập trang này từ localhost.", null));
            return;
        }

        String adminToken = gw.c("topup_admin_token", "adminrubi").trim();
        if (adminToken.isEmpty()) {
            adminToken = "adminrubi";
        }

        String method = ex.getRequestMethod();
        if ("GET".equalsIgnoreCase(method)) {
            send(ex, 200, "text/html; charset=utf-8", page("", UUID.randomUUID().toString()));
            return;
        }
        if (!"POST".equalsIgnoreCase(method)) {
            ex.getResponseHeaders().set("Allow", "GET, POST");
            send(ex, 405, "text/html; charset=utf-8", page("Phương thức không được hỗ trợ.", null));
            return;
        }
        if (ex.getRequestURI().getRawQuery() != null || !allowedOrigin(ex)) {
            send(ex, 403, "text/html; charset=utf-8", page("Yêu cầu không hợp lệ.", null));
            return;
        }

        Map<String, String> p;
        try {
            p = adminFormParams(ex);
        } catch (TopupException e) {
            send(ex, e.status, "text/html; charset=utf-8", page(e.getMessage(), UUID.randomUUID().toString()));
            return;
        }
        if (!tokenMatches(p.get("token"), adminToken)) {
            send(ex, 403, "text/html; charset=utf-8", page("Token quản trị không đúng.", UUID.randomUUID().toString()));
            return;
        }

        try {
            long amountVnd = parsePositiveLong(p.get("amount_vnd"), "Số tiền phải là số nguyên dương.");
            long vndPerPoint = configLong("topup_vnd_per_point", 10L);
            long maxVnd = configLong("topup_max_vnd", 100000000L);
            int pointAmount = pointsForAmount(amountVnd, vndPerPoint, maxVnd);
            String username = p.get("username") == null ? "" : p.get("username").trim();
            if (username.length() == 0 || username.length() > 20) {
                throw new TopupException(400, "Tên tài khoản không hợp lệ.");
            }
            String requestId = p.get("request_id");
            try {
                if (!UUID.fromString(requestId).toString().equalsIgnoreCase(requestId)) {
                    throw new IllegalArgumentException();
                }
            } catch (Exception e) {
                throw new TopupException(400, "Mã giao dịch của biểu mẫu không hợp lệ. Hãy tải lại trang.");
            }

            TopupResult result = credit(username, amountVnd, pointAmount, requestId);
            String message;
            if (result.alreadyProcessed) {
                message = "Giao dịch này đã được xử lý trước đó; không cộng điểm lần nữa. Mã giao dịch: "
                        + result.transactionId + ". Số dư sau giao dịch: " + result.balanceAfter + " điểm.";
            } else {
                System.out.println("[Charge] nap thu cong thanh cong: transaction=" + result.transactionId
                        + " accountId=" + result.accountId + " vnd=" + result.amountVnd
                        + " points=" + result.points);
                message = "Đã nạp thành công " + result.amountVnd + " VND, cộng " + result.points
                        + " điểm cho tài khoản " + result.username + ". Số dư mới: "
                        + result.balanceAfter + " điểm. Mã giao dịch: " + result.transactionId + ".";
            }
            send(ex, 200, "text/html; charset=utf-8", page(message, UUID.randomUUID().toString()));
        } catch (TopupException e) {
            send(ex, e.status, "text/html; charset=utf-8", page(e.getMessage(), UUID.randomUUID().toString()));
        } catch (Exception e) {
            System.out.println("[Charge] loi nap thu cong: " + e);
            e.printStackTrace();
            send(ex, 500, "text/html; charset=utf-8",
                    page("Không thể hoàn tất giao dịch. Hãy kiểm tra nhật ký server trước khi thử lại.", UUID.randomUUID().toString()));
        }
    }

    private Map<String, String> adminFormParams(HttpExchange ex) throws Exception {
        String contentType = ex.getRequestHeaders().getFirst("Content-Type");
        if (contentType == null || !contentType.toLowerCase().startsWith("application/x-www-form-urlencoded")) {
            throw new TopupException(415, "Định dạng biểu mẫu không được hỗ trợ.");
        }
        String length = ex.getRequestHeaders().getFirst("Content-Length");
        if (length != null) {
            try {
                if (Long.parseLong(length) > 8192L) throw new TopupException(413, "Biểu mẫu quá lớn.");
            } catch (NumberFormatException e) {
                throw new TopupException(400, "Độ dài biểu mẫu không hợp lệ.");
            }
        }
        ByteArrayOutputStream body = new ByteArrayOutputStream();
        InputStream input = ex.getRequestBody();
        byte[] buffer = new byte[1024];
        int total = 0;
        int read;
        while ((read = input.read(buffer)) != -1) {
            total += read;
            if (total > 8192) throw new TopupException(413, "Biểu mẫu quá lớn.");
            body.write(buffer, 0, read);
        }
        Map<String, String> params = new HashMap<String, String>();
        String encoded = new String(body.toByteArray(), "UTF-8");
        for (String pair : encoded.split("&")) {
            int equals = pair.indexOf('=');
            if (equals > 0) {
                params.put(URLDecoder.decode(pair.substring(0, equals), "UTF-8"),
                        URLDecoder.decode(pair.substring(equals + 1), "UTF-8"));
            }
        }
        return params;
    }

    private boolean allowedHost(HttpExchange ex) {
        String host = ex.getRequestHeaders().getFirst("Host");
        if (host == null) return false;
        int port = ex.getLocalAddress().getPort();
        return host.equalsIgnoreCase("127.0.0.1:" + port) || host.equalsIgnoreCase("localhost:" + port);
    }

    private boolean allowedOrigin(HttpExchange ex) {
        String origin = ex.getRequestHeaders().getFirst("Origin");
        if (origin == null) return true;
        int port = ex.getLocalAddress().getPort();
        return origin.equalsIgnoreCase("http://127.0.0.1:" + port)
                || origin.equalsIgnoreCase("http://localhost:" + port);
    }

    private boolean tokenMatches(String supplied, String expected) throws Exception {
        if (supplied == null) return false;
        return MessageDigest.isEqual(supplied.getBytes("UTF-8"), expected.getBytes("UTF-8"));
    }

    private long parsePositiveLong(String value, String error) throws TopupException {
        try {
            long parsed = Long.parseLong(value);
            if (parsed > 0) return parsed;
        } catch (Exception ignored) {
        }
        throw new TopupException(400, error);
    }

    static int pointsForAmount(long amountVnd, long vndPerPoint, long maxVnd) throws TopupException {
        if (vndPerPoint <= 0 || maxVnd <= 0) {
            throw new TopupException(503, "Cấu hình tỷ lệ nạp không hợp lệ.");
        }
        if (amountVnd <= 0 || amountVnd > maxVnd) {
            throw new TopupException(400, "Số tiền nằm ngoài giới hạn cho phép.");
        }
        if (amountVnd % vndPerPoint != 0) {
            throw new TopupException(400, "Số tiền phải chia hết cho " + vndPerPoint + " VND.");
        }
        long points = amountVnd / vndPerPoint;
        if (points <= 0 || points > Integer.MAX_VALUE) {
            throw new TopupException(400, "Số điểm quy đổi nằm ngoài giới hạn cho phép.");
        }
        return (int) points;
    }

    private long configLong(String key, long fallback) throws TopupException {
        try {
            return Long.parseLong(gw.c(key, String.valueOf(fallback)).trim());
        } catch (Exception e) {
            throw new TopupException(503, "Cấu hình " + key + " không hợp lệ.");
        }
    }

    private TopupResult credit(String username, long amountVnd, int points, String transactionId) throws Exception {
        ensureTopupTable();
        try (Connection c = gw.acc()) {
            c.setAutoCommit(false);
            try {
                PreparedStatement duplicate = c.prepareStatement(
                        "SELECT account_id, username, amount_vnd, points, balance_after FROM manual_topup_log WHERE transaction_id=? FOR UPDATE");
                duplicate.setString(1, transactionId);
                ResultSet previous = duplicate.executeQuery();
                if (previous.next()) {
                    TopupResult result = new TopupResult(transactionId, previous.getInt(1), previous.getString(2),
                            previous.getLong(3), previous.getInt(4), previous.getInt(5), true);
                    c.rollback();
                    previous.close();
                    duplicate.close();
                    return result;
                }
                previous.close();
                duplicate.close();

                PreparedStatement find = c.prepareStatement(
                        "SELECT account_id, game_point_amount FROM account WHERE username=? FOR UPDATE");
                find.setString(1, username);
                ResultSet account = find.executeQuery();
                if (!account.next()) {
                    account.close();
                    find.close();
                    throw new TopupException(404, "Không tìm thấy tài khoản.");
                }
                int accountId = account.getInt(1);
                long newBalance = (long) account.getInt(2) + points;
                account.close();
                find.close();
                if (newBalance > Integer.MAX_VALUE) {
                    throw new TopupException(409, "Số dư tài khoản vượt giới hạn điểm.");
                }

                PreparedStatement update = c.prepareStatement(
                        "UPDATE account SET game_point_amount=? WHERE account_id=?");
                update.setInt(1, (int) newBalance);
                update.setInt(2, accountId);
                if (update.executeUpdate() != 1) {
                    update.close();
                    throw new TopupException(409, "Không cập nhật được số dư tài khoản.");
                }
                update.close();

                PreparedStatement insert = c.prepareStatement(
                        "INSERT INTO manual_topup_log (transaction_id, account_id, username, amount_vnd, points, balance_after, operator) VALUES (?, ?, ?, ?, ?, ?, ?)");
                insert.setString(1, transactionId);
                insert.setInt(2, accountId);
                insert.setString(3, username);
                insert.setLong(4, amountVnd);
                insert.setInt(5, points);
                insert.setInt(6, (int) newBalance);
                insert.setString(7, "localhost-admin");
                insert.executeUpdate();
                insert.close();
                c.commit();
                return new TopupResult(transactionId, accountId, username, amountVnd, points, (int) newBalance, false);
            } catch (Exception e) {
                c.rollback();
                throw e;
            }
        }
    }

    private synchronized void ensureTopupTable() throws Exception {
        if (topupSchemaReady) return;
        try (Connection c = gw.acc(); Statement statement = c.createStatement()) {
            statement.executeUpdate("CREATE TABLE IF NOT EXISTS manual_topup_log ("
                    + "transaction_id CHAR(36) NOT NULL, account_id INT NOT NULL, username VARCHAR(20) NOT NULL, "
                    + "amount_vnd BIGINT NOT NULL, points INT NOT NULL, balance_after INT NOT NULL, "
                    + "operator VARCHAR(64) NOT NULL, created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP, "
                    + "PRIMARY KEY (transaction_id), KEY ix_manual_topup_account_time (account_id, created_at)"
                    + ") ENGINE=InnoDB DEFAULT CHARSET=utf8");
        }
        topupSchemaReady = true;
    }

    private String page(String message, String requestId) {
        StringBuilder html = new StringBuilder();
        html.append("<h1>Nạp điểm thủ công</h1><p class=\"muted\">Chỉ dùng sau khi đã xác nhận khoản thanh toán. Tỷ lệ: ")
                .append(escapeHtml(gw.c("topup_vnd_per_point", "10")))
                .append(" VND = 1 điểm; tối đa ")
                .append(escapeHtml(gw.c("topup_max_vnd", "100000000")))
                .append(" VND mỗi giao dịch.</p>");
        if (message != null && message.length() > 0) {
            html.append("<p class=\"msg\">").append(escapeHtml(message)).append("</p>");
        }
        if (requestId != null) {
            html.append("<form method=\"post\" action=\"/admin/topup\" autocomplete=\"off\">")
                    .append("<input type=\"hidden\" name=\"request_id\" value=\"").append(escapeHtml(requestId)).append("\">")
                    .append("<label for=\"token\">Token quản trị</label><input id=\"token\" name=\"token\" type=\"password\" required>")
                    .append("<label for=\"username\">Tên tài khoản</label><input id=\"username\" name=\"username\" maxlength=\"20\" required>")
                    .append("<label for=\"amount_vnd\">Số tiền đã nhận (VND)</label><input id=\"amount_vnd\" name=\"amount_vnd\" type=\"number\" min=\"10\" step=\"10\" max=\"")
                    .append(escapeHtml(gw.c("topup_max_vnd", "100000000"))).append("\" required>")
                    .append("<button type=\"submit\">").append(AdminTheme.icon("payments")).append("Ghi nhận và cộng điểm</button></form>");
        }
        html.append("<a class=\"back\" href=\"/admin?page=payments\">").append(AdminTheme.icon("back"))
                .append("Về bảng quản trị</a>");
        return AdminTheme.solo("Nạp điểm thủ công — Long Tinh", html.toString(), true);
    }

    private String escapeHtml(String value) {
        if (value == null) return "";
        return value.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;")
                .replace("\"", "&quot;").replace("'", "&#39;");
    }

    private void send(HttpExchange ex, int status, String contentType, String body) throws Exception {
        byte[] bytes = body.getBytes("UTF-8");
        ex.getResponseHeaders().set("Content-Type", contentType);
        ex.getResponseHeaders().set("Cache-Control", "no-store");
        ex.getResponseHeaders().set("X-Content-Type-Options", "nosniff");
        ex.getResponseHeaders().set("Content-Security-Policy",
                "default-src 'none'; style-src 'unsafe-inline'; form-action 'self'; base-uri 'none'; frame-ancestors 'none'");
        ex.sendResponseHeaders(status, bytes.length);
        OutputStream output = ex.getResponseBody();
        output.write(bytes);
        output.close();
    }

    private static final class TopupResult {
        final String transactionId;
        final int accountId;
        final String username;
        final long amountVnd;
        final int points;
        final int balanceAfter;
        final boolean alreadyProcessed;

        TopupResult(String transactionId, int accountId, String username,
                long amountVnd, int points, int balanceAfter, boolean alreadyProcessed) {
            this.transactionId = transactionId;
            this.accountId = accountId;
            this.username = username;
            this.amountVnd = amountVnd;
            this.points = points;
            this.balanceAfter = balanceAfter;
            this.alreadyProcessed = alreadyProcessed;
        }
    }

    private static final class TopupException extends Exception {
        final int status;
        TopupException(int status, String message) {
            super(message);
            this.status = status;
        }
    }

    static Map<String, String> params(HttpExchange ex) throws Exception {
        String q = ex.getRequestURI().getRawQuery();
        String body = new String(LoginGateway.readAll(ex.getRequestBody()), "UTF-8");
        Map<String, String> m = new HashMap<String, String>();
        for (String src : new String[]{ q, body }) {
            if (src == null) continue;
            for (String kv : src.split("&")) {
                int k = kv.indexOf('=');
                if (k > 0) m.put(kv.substring(0, k), URLDecoder.decode(kv.substring(k + 1), "UTF-8"));
            }
        }
        return m;
    }

    static int num(String s) { try { return Integer.parseInt(s.trim()); } catch (Exception e) { return 0; } }

    int balance(int acc) throws Exception {
        Connection c = gw.acc();
        try {
            PreparedStatement ps = c.prepareStatement("SELECT game_point_amount FROM account WHERE account_id=?");
            ps.setInt(1, acc);
            ResultSet rs = ps.executeQuery();
            return rs.next() ? rs.getInt(1) : 0;
        } finally { c.close(); }
    }

    void change(int acc, int delta) throws Exception {
        Connection c = gw.acc();
        try {
            PreparedStatement ps = c.prepareStatement("UPDATE account SET game_point_amount=game_point_amount+? WHERE account_id=?");
            ps.setInt(1, delta); ps.setInt(2, acc);
            ps.executeUpdate();
        } finally { c.close(); }
    }
}
