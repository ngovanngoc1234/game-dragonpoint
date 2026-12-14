package longtinh.login;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.Socket;
import java.net.URLDecoder;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.security.MessageDigest;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TreeMap;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;

final class GameAdminService implements HttpHandler {
    private static final long SESSION_TTL_MS = 30L * 60L * 1000L;
    private static final int MAX_FORM_BYTES = 16384;
    private static final int MAX_ENHANCE_LEVEL = 12;
    private static final int MAX_BAG_SIZE = 40;
    private static final String DEFAULT_ADMIN_TOKEN = "adminrubi";
    private static final Pattern DATA_BLOCK = Pattern.compile("<data\\s*>(.*?)</data>", Pattern.DOTALL);
    private static final Pattern ITEM_ID = Pattern.compile("<id>\\s*(\\d+)\\s*</id>");
    private static final Pattern ITEM_NAME = Pattern.compile("<name>\\s*(.*?)\\s*</name>", Pattern.DOTALL);
    private static final Pattern ITEM_NEED_LEVEL = Pattern.compile("<needLevel>\\s*(\\d+)\\s*</needLevel>");
    private static final Pattern ITEM_TYPE = Pattern.compile("<type>\\s*(.*?)\\s*</type>", Pattern.DOTALL);
    private static final Pattern ITEM_BODY_PART = Pattern.compile("<bodyPart>\\s*(.*?)\\s*</bodyPart>", Pattern.DOTALL);
    private static final Pattern ITEM_DURABILITY = Pattern.compile("<durability>\\s*(\\d+)\\s*</durability>");
    /** Gia tri 1 lo trong generic_enhance_desc cua may chu: -1 chua duc, 0 trong, 1 vo, 2 hoan chinh, 3 phat sang. */
    private static final int HOLE_GLOW = 3;
    private static final int HOLE_COMPLETE = 2;

    private final LoginGateway gw;
    private final Map<String, AdminSession> sessions = new ConcurrentHashMap<String, AdminSession>();
    private volatile boolean adminSchemaReady;
    private volatile Map<Integer, String> goodsCatalog;
    private volatile Map<Integer, GearEntry> gearCatalog;

    GameAdminService(LoginGateway gw) {
        this.gw = gw;
    }

    private String adminSecret() {
        String secret = gw.c("topup_admin_token", "").trim();
        return secret.isEmpty() ? DEFAULT_ADMIN_TOKEN : secret;
    }

    /** Token du manh de mo trang quan tri ra Internet: >= 12 ky tu va khong phai mat khau mac dinh. */
    static boolean strongSecret(String secret) {
        return secret != null && secret.trim().length() >= 12 && !DEFAULT_ADMIN_TOKEN.equals(secret.trim());
    }

    /** Ten mien cong khai (qua HTTPS reverse proxy cung may, vd Caddy) - de trong = chi localhost. */
    private String publicHost() {
        return gw.c("admin_host", "").trim().toLowerCase();
    }

    /** Yeu cau den qua ten mien cong khai (reverse proxy) chu khong phai go truc tiep 127.0.0.1. */
    private boolean viaPublicHost(HttpExchange ex) {
        String ph = publicHost();
        String host = ex.getRequestHeaders().getFirst("Host");
        return !ph.isEmpty() && host != null && host.equalsIgnoreCase(ph);
    }

    /** IP that cua nguoi dung: qua proxy cung may thi lay X-Forwarded-For (proxy tin cay vi cong chi nghe 127.0.0.1). */
    private String clientIp(HttpExchange ex) {
        if (viaPublicHost(ex)) {
            String xff = ex.getRequestHeaders().getFirst("X-Forwarded-For");
            if (xff != null && !xff.trim().isEmpty()) {
                String[] parts = xff.split(",");
                return truncate(parts[parts.length - 1].trim(), 45);
            }
        }
        InetAddress a = ex.getRemoteAddress().getAddress();
        return a == null ? "?" : a.getHostAddress();
    }

    /** Chong do mat khau: 5 lan sai / IP -> khoa 15 phut; 30 lan sai toan he thong / 15 phut -> khoa chung. */
    private static final int LOGIN_MAX_FAILS = 5;
    private static final int LOGIN_MAX_GLOBAL_FAILS = 30;
    private static final long LOGIN_LOCK_MS = 15L * 60L * 1000L;
    private final Map<String, long[]> loginFails = new ConcurrentHashMap<String, long[]>();
    private final long[] globalFails = new long[2];
    private static final ThreadLocal<String> ACTOR = new ThreadLocal<String>();

    private boolean loginLocked(String ip) {
        long now = System.currentTimeMillis();
        synchronized (globalFails) {
            if (now - globalFails[1] > LOGIN_LOCK_MS) { globalFails[0] = 0; globalFails[1] = now; }
            if (globalFails[0] >= LOGIN_MAX_GLOBAL_FAILS) return true;
        }
        long[] f = loginFails.get(ip);
        if (f == null) return false;
        if (now - f[1] > LOGIN_LOCK_MS) { loginFails.remove(ip); return false; }
        return f[0] >= LOGIN_MAX_FAILS;
    }

    private void loginFailed(String ip) {
        long now = System.currentTimeMillis();
        synchronized (globalFails) { globalFails[0]++; }
        if (loginFails.size() > 10000) loginFails.clear();
        long[] f = loginFails.get(ip);
        if (f == null || now - f[1] > LOGIN_LOCK_MS) loginFails.put(ip, new long[] { 1, now });
        else f[0]++;
    }

    public void handle(HttpExchange ex) {
        try {
            if (!isLocalRequest(ex)) {
                send(ex, 403, loginPage("Chỉ cho phép truy cập trên máy chủ."));
                return;
            }
            ACTOR.set("admin@" + clientIp(ex));
            if (viaPublicHost(ex) && !strongSecret(adminSecret())) {
                send(ex, 503, loginPage("Trang quản trị đang mở qua tên miền công khai nhưng token còn yếu. "
                        + "Đặt topup_admin_token dài ít nhất 12 ký tự (không dùng mật khẩu mặc định) trong gateway.properties rồi khởi động lại."));
                return;
            }
            String path = ex.getRequestURI().getPath();
            if ("/admin/login".equals(path)) {
                handleLogin(ex);
                return;
            }
            if ("/admin/logout".equals(path)) {
                handleLogout(ex);
                return;
            }

            AdminSession session = getSession(ex);
            if (session == null) {
                send(ex, 200, loginPage(""));
                return;
            }
            if (path.startsWith("/admin/icon/")) {
                serveIcon(ex, path.substring("/admin/icon/".length()));
                return;
            }
            if ("POST".equalsIgnoreCase(ex.getRequestMethod())) {
                if (!sameOrigin(ex)) {
                    send(ex, 403, layout(session, "dashboard", "Yêu cầu không hợp lệ."));
                    return;
                }
                Map<String, String> form = readForm(ex);
                if (!constantTimeEquals(form.get("_csrf"), session.csrf)) {
                    send(ex, 403, layout(session, "dashboard", "Phiên biểu mẫu hết hạn. Hãy tải lại trang."));
                    return;
                }
                session.flash = "";
                String page = handleAction(path, form, session);
                if (session.flash == null || session.flash.isEmpty()) session.flash = "Thao tác đã hoàn tất.";
                redirect(ex, "/admin?page=" + page);
                return;
            }
            if (!"GET".equalsIgnoreCase(ex.getRequestMethod())) {
                ex.getResponseHeaders().set("Allow", "GET, POST");
                send(ex, 405, layout(session, "dashboard", "Phương thức không được hỗ trợ."));
                return;
            }
            Map<String, String> query = readForm(ex);
            String page = query.getOrDefault("page", "dashboard");
            String message = session.flash;
            session.flash = "";
            send(ex, 200, layout(session, page, renderPage(page, query, message, session)));
        } catch (AdminException e) {
            try {
                send(ex, e.status, errorPage(e.getMessage()));
            } catch (Exception sendError) {
                System.out.println("[Admin] khong gui duoc loi: " + sendError.getMessage());
            }
        } catch (Exception e) {
            System.out.println("[Admin] loi xu ly yeu cau: " + e);
            e.printStackTrace();
            try {
                send(ex, 500, errorPage("Không thể hoàn tất yêu cầu. Hãy kiểm tra nhật ký server."));
            } catch (Exception sendError) {
                System.out.println("[Admin] khong gui duoc loi: " + sendError.getMessage());
            }
        } finally {
            ACTOR.remove();
            ex.close();
        }
    }

    private void handleLogin(HttpExchange ex) throws Exception {
        if (!"POST".equalsIgnoreCase(ex.getRequestMethod())) {
            if (!"GET".equalsIgnoreCase(ex.getRequestMethod())) {
                ex.getResponseHeaders().set("Allow", "GET, POST");
                send(ex, 405, loginPage("Phương thức không được hỗ trợ."));
                return;
            }
            String secret = adminSecret();
            String message = secret.isEmpty()
                    ? "Trang quản trị đang khóa. Hãy đặt topup_admin_token trong gateway.properties."
                    : "";
            send(ex, 200, loginPage(message));
            return;
        }
        if (!sameOrigin(ex)) {
            send(ex, 403, loginPage("Yêu cầu đăng nhập không hợp lệ."));
            return;
        }
        String secret = adminSecret();
        if (secret.isEmpty()) {
            send(ex, 503, loginPage("Trang quản trị đang khóa. Hãy đặt topup_admin_token trong gateway.properties."));
            return;
        }
        String ip = clientIp(ex);
        if (loginLocked(ip)) {
            send(ex, 429, loginPage("Sai mật khẩu quá nhiều lần. Hãy thử lại sau 15 phút."));
            return;
        }
        Map<String, String> form = readForm(ex);
        if (!constantTimeEquals(form.get("password"), secret)) {
            loginFailed(ip);
            System.out.println("[Admin] tu choi dang nhap tu " + ip);
            try { logAction("login_fail", 0, "ip=" + ip); } catch (Exception ignore) {}
            send(ex, 403, loginPage("Mật khẩu quản trị không đúng."));
            return;
        }
        loginFails.remove(ip);
        try { logAction("login_ok", 0, "ip=" + ip); } catch (Exception ignore) {}
        expireSessions();
        String id = UUID.randomUUID().toString().replace("-", "") + UUID.randomUUID().toString().replace("-", "");
        AdminSession session = new AdminSession(UUID.randomUUID().toString(), System.currentTimeMillis());
        sessions.put(id, session);
        ex.getResponseHeaders().set("Set-Cookie",
                "LT_ADMIN_SESSION=" + id + "; Path=/admin; HttpOnly; SameSite=Strict; Max-Age=1800"
                        + (viaPublicHost(ex) ? "; Secure" : ""));
        redirect(ex, "/admin");
    }

    private void handleLogout(HttpExchange ex) throws Exception {
        if (!"POST".equalsIgnoreCase(ex.getRequestMethod()) || !sameOrigin(ex)) {
            ex.getResponseHeaders().set("Allow", "POST");
            send(ex, 405, loginPage("Yêu cầu đăng xuất không hợp lệ."));
            return;
        }
        AdminSession session = getSession(ex);
        Map<String, String> form = readForm(ex);
        if (session != null && constantTimeEquals(form.get("_csrf"), session.csrf)) {
            String id = cookie(ex, "LT_ADMIN_SESSION");
            if (id != null) sessions.remove(id);
        }
        ex.getResponseHeaders().set("Set-Cookie",
                "LT_ADMIN_SESSION=; Path=/admin; HttpOnly; SameSite=Strict; Max-Age=0");
        redirect(ex, "/admin/login");
    }

    private String handleAction(String path, Map<String, String> form, AdminSession session) throws Exception {
        if (path.startsWith("/admin/action/cart-")) return handleCart(path, form, session);
        if ("/admin/action/ban".equals(path)) {
            updateBan(form);
            return "players";
        }
        if ("/admin/action/package-save".equals(path)) {
            savePackage(form);
            return "gifts";
        }
        if ("/admin/action/package-delete".equals(path)) {
            deletePackage(form);
            return "gifts";
        }
        if ("/admin/action/gift-send".equals(path)) {
            sendGift(form);
            return "gifts";
        }
        if ("/admin/action/gift-one".equals(path)) {
            session.flash = giftOne(form);
            return "gifts";
        }
        if ("/admin/action/gift-all".equals(path)) {
            session.flash = giftAll(form);
            return "gifts";
        }
        if ("/admin/action/item-send".equals(path)) {
            return "items&user_id=" + sendCatalogItem(form);
        }
        if ("/admin/action/item-upgrade".equals(path)) {
            return "items&user_id=" + sendNextGearTier(form);
        }
        if ("/admin/action/item-max-send".equals(path)) {
            return "items&user_id=" + sendMaxGearTier(form);
        }
        if ("/admin/action/equipment-max".equals(path)) {
            return "items&user_id=" + maximizePlayerEquipment(form);
        }
        if ("/admin/action/bag-max".equals(path)) {
            return "items&user_id=" + maximizePlayerBags(form);
        }
        if ("/admin/action/enhanced-create".equals(path)) {
            return "items&user_id=" + createEnhancedFromForm(form);
        }
        if ("/admin/action/glow-set".equals(path)) {
            return "items&user_id=" + createGlowSet(form);
        }
        if ("/admin/action/guild-war-start".equals(path)) {
            int minutes = 0;
            try { minutes = Integer.parseInt(String.valueOf(form.get("minutes")).trim()); } catch (Exception ignore) {}
            String r = callBot("startGuildWarNow", Integer.valueOf(minutes));
            logAction("guild_war_start", 0, r);
            return "events";
        }
        if ("/admin/action/bot-config".equals(path)) {
            saveBotConfig(form);
            return "events";
        }
        throw new AdminException(404, "Không tìm thấy thao tác quản trị.");
    }

    private String renderPage(String page, Map<String, String> query, String message, AdminSession session) throws Exception {
        if ("players".equals(page)) return renderPlayers(query, message, session);
        if ("gifts".equals(page)) return renderGifts(query, message, session);
        if ("items".equals(page)) return renderPlayerItems(query, message, session);
        if ("catalog".equals(page)) return renderCatalog(query, message, session);
        if ("payments".equals(page)) return renderPayments(message);
        if ("activity".equals(page)) return renderActivity(message);
        if ("rankings".equals(page)) return renderRankings(message);
        if ("events".equals(page)) return renderBotEvents(message, session);
        if ("maintenance".equals(page)) return renderMaintenance(message);
        return renderDashboard(message);
    }

    private String renderDashboard(String message) throws Exception {
        StringBuilder html = new StringBuilder();
        html.append(messageBox(message));
        long accounts = scalar(gw.acc(), "SELECT COUNT(*) FROM " + db("account_db", "xj_account") + ".account");
        long players = scalar(gw.game(), "SELECT COUNT(*) FROM player");
        long bots = scalar(gw.game(), "SELECT COUNT(*) FROM bot_player");
        boolean gameServer = socketOpen(gw.c("game_socket_port", "6751"));
        html.append("<section class=\"cards\">")
                .append(card("Máy chủ game", gameServer ? "Đang hoạt động" : "Chưa kết nối", "server", gameServer ? "jade" : "red"))
                .append(card("Tài khoản", String.valueOf(accounts), "user", "blue"))
                .append(card("Nhân vật", String.valueOf(players), "players", ""))
                .append(card("Bot đã tạo", String.valueOf(bots), "events", "jade"))
                .append("</section><h2>Hoạt động gần đây</h2>")
                .append(activityTable(10));
        return html.toString();
    }

    private String renderPlayers(Map<String, String> query, String message, AdminSession session) throws Exception {
        StringBuilder html = new StringBuilder();
        html.append(messageBox(message));
        String userId = query.get("user_id");
        String accountId = query.get("account_id");
        if (userId != null && userId.length() > 0) {
            PlayerRow player = findPlayer(parseId(userId, "Mã nhân vật không hợp lệ."));
            if (player == null) {
                html.append("<p>Không tìm thấy nhân vật.</p>");
            } else {
                html.append(playerDetails(player, session));
            }
            return html.toString();
        }
        if (accountId != null && accountId.length() > 0) {
            PlayerRow player = findAccount(parseId(accountId, "Mã tài khoản không hợp lệ."));
            if (player == null) html.append("<p>Không tìm thấy tài khoản.</p>");
            else html.append(playerDetails(player, session));
            return html.toString();
        }
        String term = query.getOrDefault("q", "").trim();
        html.append("<h2>Tài khoản và nhân vật</h2><form method=\"get\" action=\"/admin\">")
                .append("<input type=\"hidden\" name=\"page\" value=\"players\">")
                .append("<label>Tìm theo tên tài khoản, nhân vật, mã tài khoản hoặc mã nhân vật</label>")
                .append("<input name=\"q\" value=\"").append(escape(term)).append("\" maxlength=\"40\">")
                .append("<button>Tìm kiếm</button></form>")
                .append(playerTable(searchPlayers(term)));
        return html.toString();
    }

    private String playerDetails(PlayerRow p, AdminSession session) {
        StringBuilder html = new StringBuilder();
        html.append("<a class=\"back\" href=\"/admin?page=players\">").append(AdminTheme.icon("back")).append("Danh sách tài khoản</a>")
                .append("<h2>Chi tiết nhân vật</h2><dl class=\"details\">")
                .append(detail("Tài khoản", p.username + " (#" + p.accountId + ")"))
                .append(detail("Nhân vật", p.userId > 0 ? p.nickname + " (#" + p.userId + ")" : "Chưa tạo nhân vật"))
                .append(detail("Cấp / kinh nghiệm", p.userId > 0 ? p.level + " / " + p.exp : "—"))
                .append(detail("Bạc", p.userId > 0 ? String.valueOf(p.money) : "—"))
                .append(detail("Điểm", String.valueOf(p.points)))
                .append(detail("Bản đồ", p.userId > 0 ? String.valueOf(p.mapId) : "—"))
                .append(detail("Đăng nhập gần nhất", p.lastLogin == null ? "—" : p.lastLogin.toString()))
                .append(detail("Trạng thái tài khoản", p.banned ? "Đang khóa" : "Đang mở"))
                .append("</dl><h3>Khóa / mở khóa tài khoản</h3>")
                .append("<p class=\"warning\">Thao tác chỉ chặn đăng nhập tiếp theo; không tự ngắt kết nối nhân vật đang online.</p>")
                .append("<form method=\"post\" action=\"/admin/action/ban\">")
                .append(csrfInput(session)).append(hidden("account_id", String.valueOf(p.accountId)))
                .append(hidden("user_id", String.valueOf(Math.max(0, p.userId))))
                .append(hidden("ban", p.banned ? "0" : "1"))
                .append("<button class=\"").append(p.banned ? "secondary" : "danger").append("\">")
                .append(p.banned ? "Mở khóa tài khoản" : "Khóa tài khoản").append("</button></form>");
        return html.toString();
    }

    private String renderGifts(Map<String, String> query, String message, AdminSession session) throws Exception {
        ensureAdminSchema();
        StringBuilder html = new StringBuilder();
        html.append(messageBox(message))
                .append("<h2>Gói quà gửi qua thư trong game</h2>")
                .append("<p>Nhập vật phẩm theo định dạng <code>mã_vật_phẩm:số_lượng</code>, ví dụ <code>340001:2;340002:1</code>. ")
                .append("Mỗi vật phẩm được gửi thành một thư riêng. Mã vật phẩm được đối chiếu với dữ liệu server.</p>")
                .append("<p><a class=\"button\" href=\"/admin?page=catalog\">").append(AdminTheme.icon("catalog"))
                .append("Mở kho vật phẩm để chọn đồ</a></p>")
                .append("<form method=\"get\" action=\"/admin\"><input type=\"hidden\" name=\"page\" value=\"gifts\">")
                .append("<label>Tìm vật phẩm theo tên hoặc mã</label><input name=\"item_q\" value=\"")
                .append(escape(query.getOrDefault("item_q", ""))).append("\" maxlength=\"60\"><button>Tìm vật phẩm</button></form>");
        String itemQuery = query.getOrDefault("item_q", "").trim();
        if (!itemQuery.isEmpty()) html.append(goodsSearch(itemQuery));
        html.append(giftForms(query, session));

        html.append("<h3>Tạo / cập nhật gói quà</h3><form method=\"post\" action=\"/admin/action/package-save\">")
                .append(csrfInput(session)).append("<label>Mã gói (để trống để tạo mới)</label><input name=\"package_id\" type=\"number\" min=\"1\">")
                .append("<label>Tên gói</label><input name=\"name\" maxlength=\"60\" required>")
                .append("<label>Tiêu đề thư</label><input name=\"title\" maxlength=\"20\" required>")
                .append("<label>Nội dung thư</label><input name=\"content\" maxlength=\"200\" required>")
                .append("<label>Danh sách vật phẩm</label><input name=\"items_spec\" maxlength=\"1000\" placeholder=\"340001:2;340002:1\" value=\"")
                .append(escape(query.getOrDefault("spec", ""))).append("\" required>")
                .append("<button>Lưu gói quà</button></form><h3>Gói hiện có</h3>")
                .append(packageTable(loadPackages(), session))
                .append("<h3>Gửi gói quà cho nhân vật</h3>")
                .append("<form method=\"post\" action=\"/admin/action/gift-send\">").append(csrfInput(session))
                .append("<label>Mã nhân vật</label><input name=\"user_id\" type=\"number\" min=\"1\" required>")
                .append("<label>Gói quà</label><select name=\"package_id\" required>");
        for (GiftPackage gift : loadPackages()) {
            html.append("<option value=\"").append(gift.id).append("\">")
                    .append(escape(gift.name)).append(" (#").append(gift.id).append(")</option>");
        }
        html.append("</select><button>Gửi thư</button></form>");
        return html.toString();
    }

    private String renderPlayerItems(Map<String, String> query, String message, AdminSession session) throws Exception {
        StringBuilder html = new StringBuilder();
        String userIdValue = query.getOrDefault("user_id", "").trim();
        String itemQuery = query.getOrDefault("item_q", "").trim();
        html.append(messageBox(message))
                .append("<h2>Vật phẩm và nâng cấp</h2>")
                .append("<p>Chọn nhân vật bằng user_id, sau đó tìm vật phẩm theo tên hoặc mã. Vật phẩm được gửi qua thư trong game. ")
                .append("Nâng cấp từ danh mục sẽ gửi phiên bản kế tiếp; dữ liệu nhân vật chỉ được sửa khi nhân vật đã đăng xuất.</p>")
                .append("<form method=\"get\" action=\"/admin\"><input type=\"hidden\" name=\"page\" value=\"items\">")
                .append("<label>Mã nhân vật (user_id)</label><input name=\"user_id\" type=\"number\" min=\"1\" value=\"")
                .append(escape(userIdValue)).append("\" required>")
                .append("<label>Tìm vật phẩm theo tên hoặc mã</label><input name=\"item_q\" maxlength=\"60\" value=\"")
                .append(escape(itemQuery)).append("\"><button>Tìm</button> <a class=\"button secondary\" href=\"/admin?page=catalog\">Xem kho vật phẩm</a></form>");

        PlayerRow player = null;
        if (!userIdValue.isEmpty()) {
            player = findPlayer(parseId(userIdValue, "Mã nhân vật không hợp lệ."));
            if (player == null) {
                html.append("<p>Không tìm thấy nhân vật.</p>");
            } else {
                html.append("<dl class=\"details\">")
                        .append(detail("Nhân vật", player.nickname + " (#" + player.userId + ")"))
                        .append(detail("Tài khoản", player.username + " (#" + player.accountId + ")"))
                        .append(detail("Trạng thái", playerOnline(player) ? "Đang online — thao tác sửa bị khóa" : "Đã đăng xuất"))
                        .append(detail("Kích thước túi", player.bagSize == null ? "—" : player.bagSize))
                        .append("</dl>")
                        .append("<form method=\"post\" action=\"/admin/action/equipment-max\">")
                        .append(csrfInput(session)).append(hidden("user_id", String.valueOf(player.userId)))
                        .append("<button class=\"secondary\">Tối đa cường hóa trang bị đang có (+")
                        .append(MAX_ENHANCE_LEVEL).append(", phát sáng ").append(MAX_ENHANCE_LEVEL).append(")</button></form>")
                        .append(enhancedGearForms(player, session))
                        .append("<form method=\"post\" action=\"/admin/action/bag-max\">")
                        .append(csrfInput(session)).append(hidden("user_id", String.valueOf(player.userId)))
                        .append("<button class=\"secondary\">Tối đa sức chứa túi đồ (")
                        .append(MAX_BAG_SIZE).append(" ô mỗi ngăn)</button></form>");
            }
        } else {
            html.append("<p class=\"warning\">Nhập user_id để bật các thao tác cho nhân vật.</p>");
        }

        if (itemQuery.isEmpty()) {
            html.append("<p>Nhập tên hoặc mã vật phẩm để tải danh sách lựa chọn.</p>");
        } else if (player != null) {
            html.append(itemCatalogTable(itemQuery, player.userId, session));
        }
        return html.toString();
    }

    private String itemCatalogTable(String term, int userId, AdminSession session) throws Exception {
        Map<Integer, String> catalog = loadGoodsCatalog();
        Map<Integer, GearEntry> gear = loadGearCatalog();
        String folded = term.toLowerCase(Locale.ROOT);
        StringBuilder html = new StringBuilder("<h3>Danh sách vật phẩm</h3><table><thead><tr>")
                .append("<th>Mã</th><th>Tên</th><th>Cấp yêu cầu</th><th>Thao tác</th></tr></thead><tbody>");
        int shown = 0;
        for (Map.Entry<Integer, String> item : catalog.entrySet()) {
            if (!String.valueOf(item.getKey()).contains(term)
                    && !item.getValue().toLowerCase(Locale.ROOT).contains(folded)) continue;
            GearEntry equipment = gear.get(item.getKey());
            html.append("<tr><td>").append(item.getKey()).append("</td><td>").append(escape(item.getValue()))
                    .append("</td><td>").append(equipment == null ? "—" : equipment.needLevel).append("</td><td>")
                    .append("<form method=\"post\" action=\"/admin/action/item-send\">")
                    .append(csrfInput(session)).append(hidden("user_id", String.valueOf(userId)))
                    .append(hidden("item_id", String.valueOf(item.getKey())))
                    .append("<label>Số lượng</label><input name=\"count\" type=\"number\" min=\"1\" max=\"999\" value=\"1\" required>")
                    .append("<button>Gửi vật phẩm</button></form>");
            if (equipment != null) {
                GearEntry next = nextGearTier(equipment);
                if (next != null) {
                    html.append("<form method=\"post\" action=\"/admin/action/item-upgrade\">")
                            .append(csrfInput(session)).append(hidden("user_id", String.valueOf(userId)))
                            .append(hidden("item_id", String.valueOf(equipment.id)))
                            .append("<button>Nâng một bậc → ").append(escape(next.name))
                            .append(" (").append(next.id).append(")</button></form>");
                } else {
                    html.append("<small>Đã ở bậc cao nhất trong dòng trang bị.</small>");
                }
                GearEntry max = maxGearTier(equipment);
                if (max.id != equipment.id) {
                    html.append("<form method=\"post\" action=\"/admin/action/item-max-send\">")
                            .append(csrfInput(session)).append(hidden("user_id", String.valueOf(userId)))
                            .append(hidden("item_id", String.valueOf(equipment.id)))
                            .append("<button class=\"secondary\">Gửi bậc cao nhất → ")
                            .append(escape(max.name)).append(" (").append(max.id).append(")</button></form>");
                }
            }
            html.append("</td></tr>");
            if (++shown >= 30) break;
        }
        if (shown == 0) html.append("<tr><td colspan=\"4\">Không tìm thấy vật phẩm.</td></tr>");
        return html.append("</tbody></table>").toString();
    }

    // ------------------------------------------------------------------ kho vat pham

    private static final int CATALOG_PAGE_SIZE = 48;
    private static final int CART_MAX_KINDS = 10;

    private String renderCatalog(Map<String, String> query, String message, AdminSession session) throws Exception {
        List<ItemCatalog.Item> all;
        try {
            all = ItemCatalog.all();
        } catch (Exception e) {
            throw new AdminException(503, "Không đọc được dữ liệu vật phẩm: " + e.getMessage());
        }
        String q = query.getOrDefault("q", "").trim();
        String cat = query.getOrDefault("cat", "");
        String rar = query.getOrDefault("rar", "");
        int lvMin = ItemCatalog.toInt(query.get("lv_min"), 0);
        int lvMax = ItemCatalog.toInt(query.get("lv_max"), 0);
        String folded = q.toLowerCase(Locale.ROOT);

        Map<String, Integer> counts = new LinkedHashMap<String, Integer>();
        List<ItemCatalog.Item> found = new ArrayList<ItemCatalog.Item>();
        for (ItemCatalog.Item it : all) {
            if (!folded.isEmpty() && !it.search.contains(folded)) continue;
            if (!rar.isEmpty() && !rar.equals(it.rarity)) continue;
            if (lvMin > 0 && it.level < lvMin) continue;
            if (lvMax > 0 && it.level > lvMax) continue;
            counts.put(it.category, counts.getOrDefault(it.category, 0) + 1);
            if (!cat.isEmpty() && !cat.equals(it.category)) continue;
            found.add(it);
        }
        int pages = Math.max(1, (found.size() + CATALOG_PAGE_SIZE - 1) / CATALOG_PAGE_SIZE);
        int pageNo = Math.min(pages, Math.max(1, ItemCatalog.toInt(query.get("p"), 1)));

        Map<String, String> base = new LinkedHashMap<String, String>();
        if (!q.isEmpty()) base.put("q", q);
        if (!cat.isEmpty()) base.put("cat", cat);
        if (!rar.isEmpty()) base.put("rar", rar);
        if (lvMin > 0) base.put("lv_min", String.valueOf(lvMin));
        if (lvMax > 0) base.put("lv_max", String.valueOf(lvMax));
        Map<String, String> here = new LinkedHashMap<String, String>(base);
        if (pageNo > 1) here.put("p", String.valueOf(pageNo));
        String back = queryString(here);

        StringBuilder html = new StringBuilder();
        html.append(messageBox(message))
                .append("<p class=\"muted\">Tra cứu mã (ID) của mọi vật phẩm trong server. Bấm <b>+ Giỏ</b> để gom đồ, rồi gửi thẳng ")
                .append("cho nhân vật hoặc lưu thành gói quà. Tổng cộng ").append(all.size()).append(" vật phẩm.</p>");

        // bo loc
        html.append("<form method=\"get\" action=\"/admin\" class=\"filters\"><input type=\"hidden\" name=\"page\" value=\"catalog\">")
                .append("<div class=\"f-q\"><label>Tìm theo tên, mã hoặc mô tả</label><input name=\"q\" maxlength=\"60\" value=\"")
                .append(escape(q)).append("\" placeholder=\"vd: Bình HP, 340001, Kiếm\" autofocus></div>")
                .append("<div><label>Độ hiếm</label><select name=\"rar\"><option value=\"\">Tất cả</option>");
        for (String[] r : ItemCatalog.RARITIES) {
            if ("t5".equals(r[0]) || "t6".equals(r[0]) || "t7".equals(r[0])) continue;
            html.append("<option value=\"").append(r[0]).append("\"").append(r[0].equals(rar) ? " selected" : "")
                    .append(">").append(r[2]).append("</option>");
        }
        html.append("</select></div><div class=\"f-lv\"><label>Cấp yêu cầu</label><div class=\"lv\"><input name=\"lv_min\" type=\"number\" min=\"0\" max=\"200\" placeholder=\"từ\" value=\"")
                .append(lvMin > 0 ? String.valueOf(lvMin) : "").append("\"><span>–</span><input name=\"lv_max\" type=\"number\" min=\"0\" max=\"200\" placeholder=\"đến\" value=\"")
                .append(lvMax > 0 ? String.valueOf(lvMax) : "").append("\"></div></div>");
        if (!cat.isEmpty()) html.append(hidden("cat", cat));
        html.append("<div class=\"f-btn\"><button>").append(AdminTheme.icon("search")).append("Lọc</button>")
                .append(" <a class=\"button secondary\" href=\"/admin?page=catalog\">Xóa lọc</a></div></form>");

        // tab nhom
        Map<String, String> noCat = new LinkedHashMap<String, String>(base);
        noCat.remove("cat");
        int total = 0;
        for (int v : counts.values()) total += v;
        html.append("<div class=\"chips\"><a class=\"chip").append(cat.isEmpty() ? " on" : "").append("\" href=\"/admin?page=catalog")
                .append(escape(queryString(noCat))).append("\">Tất cả <b>").append(total).append("</b></a>");
        for (String[] c : ItemCatalog.CATEGORIES) {
            int n = counts.getOrDefault(c[0], 0);
            Map<String, String> withCat = new LinkedHashMap<String, String>(noCat);
            withCat.put("cat", c[0]);
            html.append("<a class=\"chip").append(c[0].equals(cat) ? " on" : "").append(n == 0 ? " zero" : "")
                    .append("\" href=\"/admin?page=catalog").append(escape(queryString(withCat))).append("\">")
                    .append(c[1]).append(" <b>").append(n).append("</b></a>");
        }
        html.append("</div>");

        html.append("<div class=\"catalog\"><div class=\"grid-items\">");
        if (found.isEmpty()) html.append("<p class=\"warning\">Không có vật phẩm nào khớp bộ lọc.</p>");
        int from = (pageNo - 1) * CATALOG_PAGE_SIZE;
        for (int i = from; i < Math.min(found.size(), from + CATALOG_PAGE_SIZE); i++) {
            html.append(itemTile(found.get(i), session, back));
        }
        html.append("</div>").append(cartPanel(session, back)).append("</div>");

        if (pages > 1) {
            html.append("<nav class=\"pager\">");
            int start = Math.max(1, pageNo - 3), end = Math.min(pages, start + 6);
            start = Math.max(1, end - 6);
            if (pageNo > 1) html.append(pageLink(base, pageNo - 1, "‹ Trước", false));
            if (start > 1) html.append(pageLink(base, 1, "1", false)).append(start > 2 ? "<span>…</span>" : "");
            for (int n = start; n <= end; n++) html.append(pageLink(base, n, String.valueOf(n), n == pageNo));
            if (end < pages) html.append(end < pages - 1 ? "<span>…</span>" : "").append(pageLink(base, pages, String.valueOf(pages), false));
            if (pageNo < pages) html.append(pageLink(base, pageNo + 1, "Sau ›", false));
            html.append("<span class=\"muted\">").append(found.size()).append(" kết quả</span></nav>");
        }
        return html.toString();
    }

    private String itemTile(ItemCatalog.Item it, AdminSession session, String back) throws Exception {
        String color = ItemCatalog.rarityColor(it.rarity);
        StringBuilder h = new StringBuilder();
        h.append("<article class=\"item\" style=\"--rc:").append(color).append("\">")
                .append("<div class=\"item-head\"><div class=\"slot\">");
        if (it.icon >= 0) h.append("<img src=\"/admin/icon/").append(it.icon).append(".png\" alt=\"\" loading=\"lazy\">");
        h.append("</div><div class=\"item-title\"><div class=\"item-name\">").append(escape(it.name)).append("</div>")
                .append("<div class=\"item-id\">ID <code>").append(it.id).append("</code></div></div></div>")
                .append("<div class=\"item-meta\"><span class=\"badge\">").append(escape(it.kind)).append("</span>");
        String rn = ItemCatalog.rarityName(it.rarity);
        if (!rn.isEmpty()) h.append("<span class=\"badge rar\">").append(rn).append("</span>");
        if (it.level > 0) h.append("<span class=\"badge\">Cấp ").append(it.level).append("</span>");
        if (it.stack > 1) h.append("<span class=\"badge\">Chồng ").append(it.stack).append("</span>");
        h.append("</div>");
        if (!it.stats.isEmpty()) h.append("<div class=\"item-stats\">").append(escape(it.stats)).append("</div>");
        if (!it.contents.isEmpty()) h.append("<div class=\"item-desc\">Bên trong: ").append(escape(describeSpec(it.contents))).append("</div>");
        else if (!it.description.isEmpty()) h.append("<div class=\"item-desc\">").append(escape(it.description)).append("</div>");
        h.append("<form method=\"post\" action=\"/admin/action/cart-add\" class=\"item-add\">").append(csrfInput(session))
                .append(hidden("item_id", String.valueOf(it.id))).append(hidden("back", back))
                .append("<input name=\"count\" type=\"number\" min=\"1\" max=\"999\" value=\"1\" aria-label=\"Số lượng\">")
                .append("<button>+ Giỏ</button></form></article>");
        return h.toString();
    }

    private String cartPanel(AdminSession session, String back) throws Exception {
        Map<Integer, Integer> cart;
        synchronized (session.cart) { cart = new LinkedHashMap<Integer, Integer>(session.cart); }
        Map<Integer, ItemCatalog.Item> byId = new HashMap<Integer, ItemCatalog.Item>();
        for (ItemCatalog.Item it : ItemCatalog.all()) if (cart.containsKey(it.id)) byId.put(it.id, it);
        StringBuilder h = new StringBuilder("<aside class=\"cart\"><h3>").append(AdminTheme.icon("gifts"))
                .append("Giỏ quà <span class=\"muted\">").append(cart.size()).append("/").append(CART_MAX_KINDS).append("</span></h3>");
        if (cart.isEmpty()) {
            return h.append("<p class=\"muted\">Chưa chọn vật phẩm. Bấm <b>+ Giỏ</b> ở vật phẩm muốn tặng.</p></aside>").toString();
        }
        h.append("<ul>");
        StringBuilder spec = new StringBuilder();
        for (Map.Entry<Integer, Integer> e : cart.entrySet()) {
            ItemCatalog.Item it = byId.get(e.getKey());
            if (spec.length() > 0) spec.append(';');
            spec.append(e.getKey()).append(':').append(e.getValue());
            h.append("<li><span class=\"slot sm\" style=\"--rc:").append(ItemCatalog.rarityColor(it == null ? "" : it.rarity)).append("\">");
            if (it != null && it.icon >= 0) h.append("<img src=\"/admin/icon/").append(it.icon).append(".png\" alt=\"\">");
            h.append("</span><span class=\"cart-name\">").append(escape(it == null ? "#" + e.getKey() : it.name))
                    .append("<small>ID ").append(e.getKey()).append(" × ").append(e.getValue()).append("</small></span>")
                    .append("<form method=\"post\" action=\"/admin/action/cart-remove\">").append(csrfInput(session))
                    .append(hidden("item_id", String.valueOf(e.getKey()))).append(hidden("back", back))
                    .append("<button class=\"secondary x\" title=\"Bỏ khỏi giỏ\">×</button></form></li>");
        }
        h.append("</ul><p class=\"spec\">Mã gói: <code>").append(escape(spec.toString())).append("</code></p>")
                .append("<form method=\"post\" action=\"/admin/action/cart-send\">").append(csrfInput(session)).append(hidden("back", back))
                .append("<label>Gửi thẳng cho nhân vật (user_id)</label><input name=\"user_id\" type=\"number\" min=\"1\" required>")
                .append("<button>").append(AdminTheme.icon("gifts")).append("Gửi qua thư</button>")
                .append("<small class=\"muted\">Nhân vật phải đang offline.</small></form>")
                .append("<form method=\"post\" action=\"/admin/action/cart-package\">").append(csrfInput(session))
                .append("<label>Hoặc lưu thành gói quà</label><input name=\"name\" maxlength=\"60\" placeholder=\"Tên gói\" required>")
                .append("<input name=\"title\" maxlength=\"20\" placeholder=\"Tiêu đề thư\" required>")
                .append("<input name=\"content\" maxlength=\"200\" placeholder=\"Nội dung thư\" required>")
                .append("<button class=\"secondary\">Lưu gói quà</button></form>")
                .append("<form method=\"post\" action=\"/admin/action/cart-clear\">").append(csrfInput(session)).append(hidden("back", back))
                .append("<button class=\"secondary\">Xóa giỏ</button></form></aside>");
        return h.toString();
    }

    private String handleCart(String path, Map<String, String> form, AdminSession session) throws Exception {
        String back = "catalog" + safeBack(form.get("back"));
        if ("/admin/action/cart-add".equals(path)) {
            int id = parseId(form.get("item_id"), "Mã vật phẩm không hợp lệ.");
            int count = parseId(form.get("count"), "Số lượng không hợp lệ.");
            if (!loadGoodsCatalog().containsKey(id)) throw new AdminException(400, "Không tìm thấy mã vật phẩm " + id + ".");
            synchronized (session.cart) {
                if (!session.cart.containsKey(id) && session.cart.size() >= CART_MAX_KINDS) {
                    throw new AdminException(400, "Giỏ quà tối đa " + CART_MAX_KINDS + " loại vật phẩm (giới hạn của gói quà).");
                }
                session.cart.put(id, Math.min(999, session.cart.getOrDefault(id, 0) + count));
            }
            return back;
        }
        if ("/admin/action/cart-remove".equals(path)) {
            session.cart.remove(parseId(form.get("item_id"), "Mã vật phẩm không hợp lệ."));
            return back;
        }
        if ("/admin/action/cart-clear".equals(path)) {
            session.cart.clear();
            return back;
        }
        List<GiftItem> items = new ArrayList<GiftItem>();
        StringBuilder spec = new StringBuilder();
        synchronized (session.cart) {
            for (Map.Entry<Integer, Integer> e : session.cart.entrySet()) {
                items.add(new GiftItem(e.getKey(), e.getValue()));
                if (spec.length() > 0) spec.append(';');
                spec.append(e.getKey()).append(':').append(e.getValue());
            }
        }
        if (items.isEmpty()) throw new AdminException(400, "Giỏ quà đang trống.");
        if ("/admin/action/cart-send".equals(path)) {
            PlayerRow player = requirePlayer(form);
            parseItems(spec.toString(), true);   // kiem tra lai ma vat pham
            ensureMailRecipient(player);
            sendMailRows(player.userId, player.nickname, directItemGift(), items);
            logAction("cart_send", player.userId, "items=" + spec);
            session.cart.clear();
            return back;
        }
        if ("/admin/action/cart-package".equals(path)) {
            Map<String, String> pkg = new HashMap<String, String>(form);
            pkg.put("items_spec", spec.toString());
            pkg.remove("package_id");
            savePackage(pkg);
            session.cart.clear();
            return "gifts";
        }
        throw new AdminException(404, "Không tìm thấy thao tác giỏ quà.");
    }

    /** Chi giu tham so loc hop le cua trang kho (tranh chen tham so la vao chuyen huong). */
    private String safeBack(String back) {
        if (back == null || back.length() > 400 || !back.matches("(&[a-z_]+=[A-Za-z0-9%+._*\\-]*)*")) return "";
        return back;
    }

    private String queryString(Map<String, String> params) throws Exception {
        StringBuilder s = new StringBuilder();
        for (Map.Entry<String, String> e : params.entrySet()) {
            s.append('&').append(e.getKey()).append('=').append(URLEncoder.encode(e.getValue(), "UTF-8"));
        }
        return s.toString();
    }

    private String pageLink(Map<String, String> base, int n, String label, boolean on) throws Exception {
        Map<String, String> p = new LinkedHashMap<String, String>(base);
        if (n > 1) p.put("p", String.valueOf(n));
        return "<a class=\"chip" + (on ? " on" : "") + "\" href=\"/admin?page=catalog" + escape(queryString(p)) + "\">" + label + "</a>";
    }

    private String describeSpec(String spec) throws Exception {
        Map<Integer, String> names = loadGoodsCatalog();
        StringBuilder s = new StringBuilder();
        for (String part : spec.split(";")) {
            String[] kv = part.split(":");
            if (kv.length != 2) continue;
            if (s.length() > 0) s.append(", ");
            String n = names.get(ItemCatalog.toInt(kv[0], 0));
            s.append(n == null ? "#" + kv[0] : n).append(" ×").append(kv[1]);
        }
        return s.toString();
    }

    /** Icon vat pham lay tu bo tai nguyen client tren server (downloads/highend/prop/<so>.png). */
    private void serveIcon(HttpExchange ex, String name) throws Exception {
        Matcher m = Pattern.compile("(\\d{1,5})\\.png").matcher(name);
        Path file = null;
        if (m.matches()) {
            for (String root : new String[]{"downloads/highend/prop", "server/downloads/highend/prop"}) {
                Path f = Paths.get(root, m.group(1) + ".png");
                if (Files.isRegularFile(f)) { file = f; break; }
            }
        }
        if (file == null) {
            ex.getResponseHeaders().set("Cache-Control", "max-age=3600");
            ex.sendResponseHeaders(404, -1);
            return;
        }
        byte[] bytes = Files.readAllBytes(file);
        ex.getResponseHeaders().set("Content-Type", "image/png");
        ex.getResponseHeaders().set("Cache-Control", "private, max-age=86400");
        ex.getResponseHeaders().set("X-Content-Type-Options", "nosniff");
        ex.sendResponseHeaders(200, bytes.length);
        try (OutputStream output = ex.getResponseBody()) {
            output.write(bytes);
        }
    }

    private String renderPayments(String message) throws Exception {
        ensureTopupTable();
        StringBuilder html = new StringBuilder();
        html.append(messageBox(message))
                .append("<h2>Nạp điểm và lịch sử giao dịch</h2>")
                .append("<p><a class=\"button\" href=\"/admin/topup\">Mở trang nạp điểm</a> ")
                .append("Trang nạp yêu cầu nhập lại token quản trị; chỉ ghi nhận giao dịch đã xác minh thủ công.</p>")
                .append("<p>Tỷ lệ: ").append(escape(gw.c("topup_vnd_per_point", "10")))
                .append(" VND = 1 điểm; tối đa ").append(escape(gw.c("topup_max_vnd", "100000000")))
                .append(" VND mỗi giao dịch.</p><h3>100 giao dịch gần nhất</h3>")
                .append(topupTable());
        return html.toString();
    }

    private String renderActivity(String message) throws Exception {
        return messageBox(message) + "<h2>Lịch sử hoạt động trong game</h2>" + activityTable(100)
                + "<h2>Thao tác quản trị</h2>" + adminActionTable();
    }

    private String renderRankings(String message) throws Exception {
        StringBuilder html = new StringBuilder();
        html.append(messageBox(message)).append("<h2>Bảng xếp hạng nhân vật</h2>")
                .append("<table><thead><tr><th>Hạng</th><th>Nhân vật</th><th>Cấp</th><th>Kinh nghiệm</th><th>Bạc</th><th>Loại</th></tr></thead><tbody>");
        String sql = "SELECT p.user_id,p.nickname,p.lvl,p.exp,p.money,CASE WHEN b.user_id IS NULL THEN 0 ELSE 1 END "
                + "FROM player p LEFT JOIN bot_player b ON b.user_id=p.user_id ORDER BY p.lvl DESC,p.exp DESC LIMIT 50";
        try (Connection c = gw.game(); Statement s = c.createStatement(); ResultSet rs = s.executeQuery(sql)) {
            int rank = 1;
            while (rs.next()) {
                html.append("<tr><td>").append(rank++).append("</td><td><a href=\"/admin?page=players&user_id=")
                        .append(rs.getInt(1)).append("\">").append(escape(rs.getString(2))).append("</a></td><td>")
                        .append(rs.getInt(3)).append("</td><td>").append(rs.getLong(4)).append("</td><td>")
                        .append(rs.getLong(5)).append("</td><td>").append(rs.getInt(6) == 1 ? AdminTheme.badge("Bot", "blue") : AdminTheme.badge("Người chơi", "gold"))
                        .append("</td></tr>");
            }
        }
        html.append("</tbody></table>");
        return html.toString();
    }

    /** Goi BotServiceImpl (cung JVM, nam trong longtinh-ext.jar) qua reflection. */
    private static String callBot(String method, Object arg) {
        try {
            Class<?> c = Class.forName("longtinh.ext.BotServiceImpl");
            Object r = arg == null ? c.getMethod(method).invoke(null)
                    : c.getMethod(method, int.class).invoke(null, arg);
            return String.valueOf(r);
        } catch (ClassNotFoundException e) {
            return "Máy chủ game chưa chạy trong tiến trình này.";
        } catch (Throwable t) {
            return "Lỗi: " + t;
        }
    }

    private String renderBotEvents(String message, AdminSession session) throws Exception {
        Path config = botConfigPath();
        String xml = new String(Files.readAllBytes(config), StandardCharsets.UTF_8);
        StringBuilder html = new StringBuilder();
        html.append(messageBox(message))
                .append("<h2>Bang chiến tuần</h2>")
                .append("<pre class=\"code\" style=\"white-space:pre-wrap\">").append(escape(callBot("guildWarStatus", null))).append("</pre>")
                .append("<form method=\"post\" action=\"/admin/action/guild-war-start\" class=\"inline\">").append(csrfInput(session))
                .append("<label>Số phút <input type=\"number\" name=\"minutes\" min=\"5\" max=\"180\" value=\"30\"></label> ")
                .append("<button>Mở bang chiến ngay</button></form>")
                .append("<p class=\"muted\">Bang chiến tự mở mỗi Chủ nhật theo giờ sự kiện hằng tuần. Mở tay để thử ngay, không cần khởi động lại.</p>")
                .append("<h2>Bot và lịch sự kiện</h2>")
                .append("<p class=\"warning\">Thay đổi được lưu vào bot.xml và chỉ áp dụng sau khi khởi động lại server.</p>")
                .append("<form method=\"post\" action=\"/admin/action/bot-config\">").append(csrfInput(session))
                .append("<h3>Bot</h3><div class=\"form-grid\">")
                .append(checkField(xml, "enabled", "Bật bot"))
                .append(numberField(xml, "count", "Số bot (0–50)", 0, 50))
                .append(numberField(xml, "bot_exp_rate", "Hệ số EXP bot (1–6)", 1, 6))
                .append(numberField(xml, "dungeon_interval_min", "Chu kỳ đi phó bản (phút)", 1, 240))
                .append(numberField(xml, "bot_gear_upgrade_interval_min", "Chu kỳ nâng trang bị (phút)", 5, 1440))
                .append(checkField(xml, "bot_chat_enabled", "Bật chat bot"))
                .append(numberField(xml, "bot_chat_interval_min", "Chu kỳ chat bot (phút)", 5, 240))
                .append(numberField(xml, "bot_world_chat_interval_min", "Chu kỳ chat thế giới (phút)", 30, 1440))
                .append(numberField(xml, "bot_group_chat_chance_percent", "Tỷ lệ chat nhóm (%)", 0, 100))
                .append(checkField(xml, "bot_guild_enabled", "Bot lập / vào bang hội"))
                .append(numberField(xml, "bot_guild_member_max", "Số bot tối đa mỗi bang", 0, 45))
                .append(numberField(xml, "bot_guild_chat_chance_percent", "Tỷ lệ chat bang (%)", 0, 100))
                .append("</div><h3>Sự kiện</h3><div class=\"form-grid\">")
                .append(checkField(xml, "world_boss_enabled", "Bật boss thế giới"))
                .append(checkField(xml, "daily_boss_enabled", "Bật boss hằng ngày"))
                .append(checkField(xml, "daily_dungeon_event_enabled", "Bật sự kiện phó bản hằng ngày"))
                .append(checkField(xml, "weekly_boss_enabled", "Bật boss hằng tuần"))
                .append(checkField(xml, "weekly_guild_war_enabled", "Bật chiến trường bang hội hằng tuần"))
                .append(numberField(xml, "daily_event_hour", "Giờ sự kiện hằng ngày (0–23)", 0, 23))
                .append(numberField(xml, "daily_event_minute", "Phút sự kiện hằng ngày (0–59)", 0, 59))
                .append(numberField(xml, "weekly_event_hour", "Giờ sự kiện hằng tuần (0–23)", 0, 23))
                .append(numberField(xml, "weekly_event_minute", "Phút sự kiện hằng tuần (0–59)", 0, 59))
                .append(numberField(xml, "weekly_guild_war_duration_min", "Thời lượng bang chiến (phút)", 5, 180))
                .append(numberField(xml, "guild_war_reward_1", "Thưởng vàng bang hạng 1", 0, 10000000))
                .append(numberField(xml, "guild_war_reward_2", "Thưởng vàng bang hạng 2", 0, 10000000))
                .append(numberField(xml, "guild_war_reward_3", "Thưởng vàng bang hạng 3", 0, 10000000))
                .append(checkField(xml, "solo_boss_enabled", "Bật khiêu chiến Boss một mình"))
                .append(numberField(xml, "solo_boss_daily_limit", "Lượt khiêu chiến Boss / ngày", 0, 50))
                .append(numberField(xml, "solo_boss_minutes", "Thời gian khiêu chiến (phút)", 2, 60))
                .append(numberField(xml, "solo_boss_min_level", "Cấp tối thiểu khiêu chiến Boss", 1, 100))
                .append(numberField(xml, "solo_boss_gold_per_level", "Vàng thưởng × cấp boss", 0, 1000000))
                .append("</div><button>Lưu cấu hình</button></form><p class=\"muted\">Múi giờ hiện tại: ")
                .append(escape(tagValue(xml, "event_timezone"))).append("</p>");
        return html.toString();
    }

    private String renderMaintenance(String message) {
        return messageBox(message) + "<h2>Bảo trì và sao lưu</h2>"
                + "<ol class=\"steps\"><li>Dừng server an toàn: <code>QuanLyServer.bat</code> → 2, hoặc Ctrl+C trong cửa sổ "
                + "<code>ChayServer.bat</code>.</li>"
                + "<li>Chờ server báo đã dừng — hook tắt máy lưu nhân vật đang online và ghi hết lịch sử.</li>"
                + "<li>Chạy <code>SaoLuuDuLieu.bat</code>, nhập kết nối MySQL và chờ file dump hoàn tất "
                + "(lưu trong thư mục <code>backups</code>).</li>"
                + "<li>Cập nhật code: <code>QuanLyServer.bat</code> → 4 (biên dịch, thay JAR, tự khôi phục bản cũ nếu lỗi).</li></ol>"
                + "<p class=\"warning\">Trang quản trị không tự nạp lại dữ liệu "
                + "nhân vật đang online để tránh mất tiến trình đang chạy.</p>";
    }

    private static final String[][] NAV = {
            {"dashboard", "Tổng quan"}, {"players", "Tài khoản / nhân vật"}, {"payments", "Nạp điểm"},
            {"catalog", "Kho vật phẩm"}, {"gifts", "Gói quà"}, {"items", "Vật phẩm / nâng cấp"}, {"events", "Bot / sự kiện"},
            {"activity", "Lịch sử"}, {"rankings", "Xếp hạng"}, {"maintenance", "Bảo trì"}};

    private String layout(AdminSession session, String page, String content) {
        String title = "Tổng quan";
        StringBuilder nav = new StringBuilder();
        for (String[] item : NAV) {
            boolean on = item[0].equals(page);
            if (on) title = item[1];
            nav.append(nav(item[0], item[1], on));
        }
        boolean online = socketOpen(gw.c("game_socket_port", "6751"));
        StringBuilder html = new StringBuilder();
        html.append(AdminTheme.head("Quản trị Long Tinh — " + escape(title)))
                .append("<body><div class=\"shell\"><aside class=\"side\">")
                .append(AdminTheme.brand("Bảng quản trị máy chủ"))
                .append(nav)
                .append("<div class=\"foot\">Chỉ truy cập trên máy chủ<br>127.0.0.1:")
                .append(escape(gw.c("charge_port", "999"))).append("</div></aside>")
                .append("<div class=\"content\"><header class=\"top\"><h1>").append(escape(title)).append("</h1>")
                .append("<span class=\"pill ").append(online ? "ok" : "bad").append("\"><i></i>Máy chủ game ")
                .append(online ? "đang chạy" : "chưa kết nối").append("</span>")
                .append("<form method=\"post\" action=\"/admin/logout\">")
                .append("<input type=\"hidden\" name=\"_csrf\" value=\"").append(escape(session.csrf))
                .append("\"><button class=\"secondary\">").append(AdminTheme.icon("logout")).append("Đăng xuất</button></form>")
                .append("</header><main>")
                .append(AdminTheme.wrapTables(content)).append("</main></div></div></body></html>");
        return html.toString();
    }

    private String nav(String page, String label, boolean on) {
        return "<a class=\"nav" + (on ? " on" : "") + "\" href=\"/admin?page=" + page + "\">"
                + AdminTheme.icon(page) + label + "</a>";
    }

    private String loginPage(String message) {
        StringBuilder body = new StringBuilder();
        body.append("<h1>Đăng nhập quản trị</h1><p class=\"muted\">Chỉ truy cập từ máy chủ (localhost) hoặc tên miền quản trị HTTPS đã cấu hình (admin_host).</p>");
        if (message != null && !message.isEmpty()) {
            body.append("<p class=\"msg err\">").append(AdminTheme.icon("alert")).append("<span>")
                    .append(escape(message)).append("</span></p>");
        }
        body.append("<form method=\"post\" action=\"/admin/login\"><label for=\"pw\">Token quản trị (topup_admin_token)</label>")
                .append("<input id=\"pw\" name=\"password\" type=\"password\" autocomplete=\"current-password\" autofocus required>")
                .append("<button>").append(AdminTheme.icon("user")).append("Đăng nhập</button></form>");
        return AdminTheme.solo("Đăng nhập quản trị — Long Tinh", body.toString(), false);
    }

    private String errorPage(String message) {
        return AdminTheme.solo("Lỗi quản trị — Long Tinh", "<h1>Không thực hiện được</h1><p class=\"msg err\">"
                + AdminTheme.icon("alert") + "<span>" + escape(message) + "</span></p>"
                + "<a class=\"back\" href=\"/admin\">" + AdminTheme.icon("back") + "Quay lại bảng quản trị</a>", false);
    }

    private String messageBox(String message) {
        return message == null || message.isEmpty() ? "" : "<p class=\"message\">" + AdminTheme.icon("check")
                + "<span>" + escape(message) + "</span></p>";
    }

    private String playerTable(List<PlayerRow> players) {
        StringBuilder html = new StringBuilder("<table><thead><tr><th>Tài khoản</th><th>Nhân vật</th><th>Cấp</th><th>Điểm</th><th>Trạng thái</th></tr></thead><tbody>");
        for (PlayerRow p : players) {
            html.append("<tr><td><a href=\"/admin?page=players&account_id=").append(p.accountId).append("\">")
                    .append(escape(p.username)).append(" (#").append(p.accountId).append(")</a></td><td>");
            if (p.userId > 0) html.append("<a href=\"/admin?page=players&user_id=").append(p.userId).append("\">")
                    .append(escape(p.nickname)).append(" (#").append(p.userId).append(")</a>");
            else html.append("Chưa tạo nhân vật");
            html.append("</td><td>")
                    .append(p.level).append("</td><td>").append(p.points).append("</td><td>")
                    .append(p.banned ? AdminTheme.badge("Khóa", "bad") : AdminTheme.badge("Mở", "ok")).append("</td></tr>");
        }
        if (players.isEmpty()) html.append("<tr><td colspan=\"5\">Không tìm thấy kết quả.</td></tr>");
        return html.append("</tbody></table>").toString();
    }

    private String packageTable(List<GiftPackage> packages, AdminSession session) throws Exception {
        StringBuilder html = new StringBuilder("<table><thead><tr><th>Mã</th><th>Tên gói</th><th>Vật phẩm</th><th>Thao tác</th></tr></thead><tbody>");
        for (GiftPackage gift : packages) {
            html.append("<tr><td>").append(gift.id).append("</td><td>").append(escape(gift.name))
                    .append("<br><small>").append(escape(gift.title)).append("</small></td><td>")
                    .append(renderItems(gift.itemsSpec)).append("</td><td>")
                    .append("<form method=\"post\" action=\"/admin/action/package-delete\">").append(csrfInput(session))
                    .append(hidden("package_id", String.valueOf(gift.id))).append("<button class=\"danger\">Xóa</button></form></td></tr>");
        }
        if (packages.isEmpty()) html.append("<tr><td colspan=\"4\">Chưa có gói quà.</td></tr>");
        return html.append("</tbody></table>").toString();
    }

    private String renderItems(String spec) throws Exception {
        StringBuilder result = new StringBuilder();
        for (GiftItem item : parseItems(spec, false)) {
            if (result.length() > 0) result.append("<br>");
            result.append(escape(itemName(item.id))).append(" (").append(item.id).append(") × ").append(item.count);
        }
        return result.toString();
    }

    private String goodsSearch(String term) throws Exception {
        Map<Integer, String> catalog = loadGoodsCatalog();
        String folded = term.toLowerCase(Locale.ROOT);
        StringBuilder html = new StringBuilder("<table><thead><tr><th>Mã</th><th>Tên vật phẩm</th></tr></thead><tbody>");
        int shown = 0;
        for (Map.Entry<Integer, String> entry : catalog.entrySet()) {
            if (String.valueOf(entry.getKey()).contains(term) || entry.getValue().toLowerCase(Locale.ROOT).contains(folded)) {
                html.append("<tr><td>").append(entry.getKey()).append("</td><td>").append(escape(entry.getValue())).append("</td></tr>");
                if (++shown >= 30) break;
            }
        }
        if (shown == 0) html.append("<tr><td colspan=\"2\">Không tìm thấy vật phẩm.</td></tr>");
        return html.append("</tbody></table>").toString();
    }

    private String activityTable(int limit) throws Exception {
        StringBuilder html = new StringBuilder("<table><thead><tr><th>Thời gian</th><th>Nhân vật</th><th>Sự kiện</th><th>Cấp</th><th>Bản đồ</th><th>Chi tiết</th></tr></thead><tbody>");
        String sql = "SELECT log_time,nickname,is_bot,event,lvl,map_name,detail FROM game_activity_log ORDER BY id DESC LIMIT " + limit;
        try (Connection c = gw.game(); Statement s = c.createStatement(); ResultSet rs = s.executeQuery(sql)) {
            while (rs.next()) {
                html.append("<tr><td>").append(escape(String.valueOf(rs.getTimestamp(1)))).append("</td><td>")
                        .append(escape(rs.getString(2))).append(rs.getInt(3) == 1 ? " " + AdminTheme.badge("Bot", "blue") : "")
                        .append("</td><td>").append(escape(rs.getString(4))).append("</td><td>").append(rs.getInt(5))
                        .append("</td><td>").append(escape(rs.getString(6))).append("</td><td>")
                        .append(escape(rs.getString(7))).append("</td></tr>");
            }
        }
        return html.append("</tbody></table>").toString();
    }

    private String adminActionTable() throws Exception {
        ensureAdminSchema();
        StringBuilder html = new StringBuilder("<table><thead><tr><th>Thời gian</th><th>Thao tác</th><th>Mã nhân vật</th><th>Chi tiết</th></tr></thead><tbody>");
        try (Connection c = gw.game(); Statement s = c.createStatement();
             ResultSet rs = s.executeQuery("SELECT created_at,action,target_user_id,detail FROM game_admin_action_log ORDER BY id DESC LIMIT 100")) {
            while (rs.next()) {
                html.append("<tr><td>").append(escape(String.valueOf(rs.getTimestamp(1)))).append("</td><td>")
                        .append(escape(rs.getString(2))).append("</td><td>").append(rs.getInt(3))
                        .append("</td><td>").append(escape(rs.getString(4))).append("</td></tr>");
            }
        }
        return html.append("</tbody></table>").toString();
    }

    private String topupTable() throws Exception {
        StringBuilder html = new StringBuilder("<table><thead><tr><th>Thời gian</th><th>Tài khoản</th><th>VND</th><th>Điểm</th><th>Số dư sau nạp</th><th>Mã giao dịch</th></tr></thead><tbody>");
        String sql = "SELECT created_at,username,amount_vnd,points,balance_after,transaction_id FROM manual_topup_log ORDER BY created_at DESC LIMIT 100";
        try (Connection c = gw.acc(); Statement s = c.createStatement(); ResultSet rs = s.executeQuery(sql)) {
            while (rs.next()) {
                html.append("<tr><td>").append(escape(String.valueOf(rs.getTimestamp(1)))).append("</td><td>")
                        .append(escape(rs.getString(2))).append("</td><td>").append(rs.getLong(3))
                        .append("</td><td>").append(rs.getInt(4)).append("</td><td>").append(rs.getInt(5))
                        .append("</td><td><code>").append(escape(rs.getString(6))).append("</code></td></tr>");
            }
        } catch (Exception e) {
            if (e instanceof java.sql.SQLException && ((java.sql.SQLException) e).getErrorCode() == 1146) {
                html.append("<tr><td colspan=\"6\">Chưa có giao dịch nạp.</td></tr>");
            } else {
                throw e;
            }
        }
        return html.append("</tbody></table>").toString();
    }

    private List<PlayerRow> searchPlayers(String term) throws Exception {
        List<PlayerRow> rows = new ArrayList<PlayerRow>();
        String accountDb = db("account_db", "xj_account");
        String gameDb = db("game_db", "xj_gameserver_9");
        String sql = "SELECT a.account_id,a.username,a.game_point_amount,a.ban,p.user_id,p.nickname,p.lvl,p.exp,p.money,p.where_id,p.last_login_time,p.last_logout_time,p.bag_size "
                + "FROM " + accountDb + ".account a LEFT JOIN " + gameDb + ".player p ON p.account_id=a.account_id ";
        boolean filtered = term != null && !term.trim().isEmpty();
        if (filtered) sql += "WHERE a.username LIKE ? OR p.nickname LIKE ? OR CAST(a.account_id AS CHAR)=? OR CAST(p.user_id AS CHAR)=? ";
        sql += "ORDER BY a.account_id DESC LIMIT 50";
        try (Connection c = gw.acc(); PreparedStatement ps = c.prepareStatement(sql)) {
            if (filtered) {
                String like = "%" + term.trim() + "%";
                ps.setString(1, like);
                ps.setString(2, like);
                ps.setString(3, term.trim());
                ps.setString(4, term.trim());
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) rows.add(playerRow(rs));
            }
        }
        return rows;
    }

    private PlayerRow findPlayer(int userId) throws Exception {
        String sql = "SELECT a.account_id,a.username,a.game_point_amount,a.ban,p.user_id,p.nickname,p.lvl,p.exp,p.money,p.where_id,p.last_login_time,p.last_logout_time,p.bag_size "
                + "FROM " + db("account_db", "xj_account") + ".account a JOIN "
                + db("game_db", "xj_gameserver_9") + ".player p ON p.account_id=a.account_id WHERE p.user_id=?";
        try (Connection c = gw.acc(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? playerRow(rs) : null;
            }
        }
    }

    private PlayerRow findAccount(int accountId) throws Exception {
        String sql = "SELECT a.account_id,a.username,a.game_point_amount,a.ban,p.user_id,p.nickname,p.lvl,p.exp,p.money,p.where_id,p.last_login_time,p.last_logout_time,p.bag_size "
                + "FROM " + db("account_db", "xj_account") + ".account a LEFT JOIN "
                + db("game_db", "xj_gameserver_9") + ".player p ON p.account_id=a.account_id WHERE a.account_id=? "
                + "ORDER BY p.user_id LIMIT 1";
        try (Connection c = gw.acc(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, accountId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? playerRow(rs) : null;
            }
        }
    }

    private PlayerRow playerRow(ResultSet rs) throws Exception {
        PlayerRow p = new PlayerRow();
        p.accountId = rs.getInt(1);
        p.username = rs.getString(2);
        p.points = rs.getInt(3);
        p.banned = rs.getInt(4) != 0;
        p.userId = rs.getInt(5);
        p.nickname = rs.getString(6);
        p.level = rs.getInt(7);
        p.exp = rs.getLong(8);
        p.money = rs.getLong(9);
        p.mapId = rs.getInt(10);
        p.lastLogin = rs.getTimestamp(11);
        p.lastLogout = rs.getTimestamp(12);
        p.bagSize = rs.getString(13);
        return p;
    }

    private void updateBan(Map<String, String> form) throws Exception {
        int accountId = parseId(form.get("account_id"), "Mã tài khoản không hợp lệ.");
        int userId = 0;
        if (form.get("user_id") != null && !form.get("user_id").trim().isEmpty()) {
            try {
                userId = Integer.parseInt(form.get("user_id"));
                if (userId < 0) throw new NumberFormatException();
            } catch (NumberFormatException e) {
                throw new AdminException(400, "Mã nhân vật không hợp lệ.");
            }
        }
        String banValue = form.get("ban");
        if (!"0".equals(banValue) && !"1".equals(banValue)) {
            throw new AdminException(400, "Trạng thái khóa tài khoản không hợp lệ.");
        }
        boolean ban = "1".equals(banValue);
        ensureAdminSchema();
        try (Connection c = gw.acc(); PreparedStatement ps = c.prepareStatement("UPDATE account SET ban=? WHERE account_id=?")) {
            ps.setInt(1, ban ? 1 : 0);
            ps.setInt(2, accountId);
            if (ps.executeUpdate() != 1) throw new AdminException(404, "Không tìm thấy tài khoản.");
        }
        logAction(ban ? "account_ban" : "account_unban", userId, "account_id=" + accountId);
    }

    private void ensureAdminSchema() throws Exception {
        if (adminSchemaReady) return;
        synchronized (this) {
            if (adminSchemaReady) return;
            try (Connection c = gw.game(); Statement s = c.createStatement()) {
                s.executeUpdate("CREATE TABLE IF NOT EXISTS admin_gift_package ("
                        + "package_id INT NOT NULL AUTO_INCREMENT, name VARCHAR(60) NOT NULL, title VARCHAR(20) NOT NULL, "
                        + "content VARCHAR(200) NOT NULL, items_spec VARCHAR(1000) NOT NULL, created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP, "
                        + "updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP, "
                        + "PRIMARY KEY(package_id), UNIQUE KEY uq_admin_gift_package_name(name)"
                        + ") ENGINE=InnoDB DEFAULT CHARSET=utf8");
                s.executeUpdate("CREATE TABLE IF NOT EXISTS game_admin_action_log ("
                        + "id BIGINT NOT NULL AUTO_INCREMENT, actor VARCHAR(32) NOT NULL, action VARCHAR(32) NOT NULL, "
                        + "target_user_id INT NOT NULL DEFAULT 0, detail VARCHAR(255) NOT NULL DEFAULT '', "
                        + "created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP, PRIMARY KEY(id), "
                        + "KEY ix_admin_action_time(created_at), KEY ix_admin_action_target(target_user_id)"
                        + ") ENGINE=InnoDB DEFAULT CHARSET=utf8");
                seedDefaultPackages(c);
            }
            adminSchemaReady = true;
        }
    }

    /** Goi qua mau (ma vat pham that trong res/data/goods), chi them khi bang goi qua con trong. */
    private static final String[][] DEFAULT_PACKAGES = {
        { "Tân thủ", "Qua Tan Thu", "Chao mung ban den voi Long Tinh!", "340084:1;310003:50;310014:50;340025:2;340028:5" },
        { "Hồi phục", "Qua Hoi Phuc", "Binh HP/MP cho hanh trinh cua ban.", "310006:99;310017:99;340034:1;340035:1" },
        { "Cường hóa", "Qua Cuong Hoa", "Da duc lo va bao thach cuong hoa.", "340001:10;340009:5;340015:5;340018:5;340012:3" },
        { "Túi mở rộng", "Qua Mo Rong Tui", "Mo them o tui do.", "340065:5" },
        { "Thú cưỡi", "Qua Thu Cuoi", "Thu cuoi tang ban.", "340048:1;340044:1" },
        { "VIP", "Qua VIP", "Cam on ban da ung ho Long Tinh!", "340091:1;340092:1;340027:2;340042:5;340065:2" },
        { "Sự kiện", "Qua Su Kien", "Qua su kien tu Admin.", "340153:1;340160:2;340155:1" },
        { "Kinh nghiệm x2", "Qua Nhan Doi EXP", "Nhan doi kinh nghiem.", "340026:3;340027:1" },
        { "Đền bù bảo trì", "Qua Den Bu", "Xin loi vi bao tri, mong ban thong cam.", "340028:5;340025:2;310006:20;310017:20" },
    };

    private void seedDefaultPackages(Connection c) throws Exception {
        try (Statement q = c.createStatement(); ResultSet rs = q.executeQuery("SELECT COUNT(*) FROM admin_gift_package")) {
            rs.next();
            if (rs.getInt(1) > 0) return;
        }
        try (PreparedStatement ps = c.prepareStatement(
                "INSERT IGNORE INTO admin_gift_package (name,title,content,items_spec) VALUES (?,?,?,?)")) {
            for (String[] p : DEFAULT_PACKAGES) {
                for (int i = 0; i < 4; i++) ps.setString(i + 1, p[i]);
                ps.executeUpdate();
            }
        }
    }

    private void ensureTopupTable() throws Exception {
        try (Connection c = gw.acc(); Statement s = c.createStatement()) {
            s.executeUpdate("CREATE TABLE IF NOT EXISTS manual_topup_log ("
                    + "transaction_id CHAR(36) NOT NULL, account_id INT NOT NULL, username VARCHAR(20) NOT NULL, "
                    + "amount_vnd BIGINT NOT NULL, points INT NOT NULL, balance_after INT NOT NULL, "
                    + "operator VARCHAR(64) NOT NULL, created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP, "
                    + "PRIMARY KEY (transaction_id), KEY ix_manual_topup_account_time (account_id, created_at)"
                    + ") ENGINE=InnoDB DEFAULT CHARSET=utf8");
        }
    }

    private void logAction(String action, int userId, String detail) throws Exception {
        ensureAdminSchema();
        try (Connection c = gw.game(); PreparedStatement ps = c.prepareStatement(
                "INSERT INTO game_admin_action_log (actor,action,target_user_id,detail) VALUES (?,?,?,?)")) {
            String actor = ACTOR.get();
            ps.setString(1, truncate(actor == null ? "localhost-admin" : actor, 32));
            ps.setString(2, action);
            ps.setInt(3, userId);
            ps.setString(4, truncate(detail, 255));
            ps.executeUpdate();
        }
    }

    private List<GiftPackage> loadPackages() throws Exception {
        ensureAdminSchema();
        List<GiftPackage> packages = new ArrayList<GiftPackage>();
        try (Connection c = gw.game(); Statement s = c.createStatement();
             ResultSet rs = s.executeQuery("SELECT package_id,name,title,content,items_spec FROM admin_gift_package ORDER BY package_id DESC")) {
            while (rs.next()) {
                GiftPackage gift = new GiftPackage();
                gift.id = rs.getInt(1);
                gift.name = rs.getString(2);
                gift.title = rs.getString(3);
                gift.content = rs.getString(4);
                gift.itemsSpec = rs.getString(5);
                packages.add(gift);
            }
        }
        return packages;
    }

    private GiftPackage findPackage(int id) throws Exception {
        ensureAdminSchema();
        try (Connection c = gw.game(); PreparedStatement ps = c.prepareStatement(
                "SELECT package_id,name,title,content,items_spec FROM admin_gift_package WHERE package_id=?")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) return null;
                GiftPackage gift = new GiftPackage();
                gift.id = rs.getInt(1);
                gift.name = rs.getString(2);
                gift.title = rs.getString(3);
                gift.content = rs.getString(4);
                gift.itemsSpec = rs.getString(5);
                return gift;
            }
        }
    }

    private void savePackage(Map<String, String> form) throws Exception {
        String name = required(form.get("name"), 60, "Tên gói quà không hợp lệ.");
        String title = required(form.get("title"), 20, "Tiêu đề thư không hợp lệ.");
        String content = required(form.get("content"), 200, "Nội dung thư không hợp lệ.");
        String spec = required(form.get("items_spec"), 1000, "Danh sách vật phẩm không hợp lệ.");
        List<GiftItem> items = parseItems(spec, true);
        spec = formatItems(items);
        ensureAdminSchema();
        String idValue = form.get("package_id");
        int id = idValue == null || idValue.trim().isEmpty() ? 0 : parseId(idValue, "Mã gói không hợp lệ.");
        try (Connection c = gw.game()) {
            if (id == 0) {
                try (PreparedStatement ps = c.prepareStatement(
                        "INSERT INTO admin_gift_package (name,title,content,items_spec) VALUES (?,?,?,?)")) {
                    ps.setString(1, name);
                    ps.setString(2, title);
                    ps.setString(3, content);
                    ps.setString(4, spec);
                    ps.executeUpdate();
                }
            } else {
                try (PreparedStatement ps = c.prepareStatement(
                        "UPDATE admin_gift_package SET name=?,title=?,content=?,items_spec=? WHERE package_id=?")) {
                    ps.setString(1, name);
                    ps.setString(2, title);
                    ps.setString(3, content);
                    ps.setString(4, spec);
                    ps.setInt(5, id);
                    if (ps.executeUpdate() != 1) throw new AdminException(404, "Không tìm thấy gói quà.");
                }
            }
        }
        logAction("gift_package_save", 0, "name=" + name + ";items=" + spec);
    }

    private void deletePackage(Map<String, String> form) throws Exception {
        int id = parseId(form.get("package_id"), "Mã gói không hợp lệ.");
        ensureAdminSchema();
        try (Connection c = gw.game(); PreparedStatement ps = c.prepareStatement(
                "DELETE FROM admin_gift_package WHERE package_id=?")) {
            ps.setInt(1, id);
            if (ps.executeUpdate() != 1) throw new AdminException(404, "Không tìm thấy gói quà.");
        }
        logAction("gift_package_delete", 0, "package_id=" + id);
    }

    // ------------------------------------------------------------------ tang qua 1 nhan vat / toan server

    private String packageOptions() throws Exception {
        StringBuilder h = new StringBuilder("<option value=\"\">— Không dùng gói, nhập vật phẩm bên dưới —</option>");
        for (GiftPackage gift : loadPackages()) {
            h.append("<option value=\"").append(gift.id).append("\">").append(escape(gift.name))
                    .append(" — ").append(escape(truncate(describeSpec(gift.itemsSpec), 140))).append("</option>");
        }
        return h.toString();
    }

    private String giftFields() throws Exception {
        return "<label>Gói quà có sẵn (tùy chọn)</label><select name=\"package_id\">" + packageOptions() + "</select>"
                + "<label>Vật phẩm <small>mã:số_lượng; tối đa 10 loại, vd 340001:2;340002:1</small></label>"
                + "<input name=\"items_spec\" maxlength=\"1000\" placeholder=\"340001:2;340002:1\">"
                + "<label>Vàng (0 - " + MAX_GIFT_GOLD + ")</label><input name=\"gold\" type=\"number\" min=\"0\" max=\"" + MAX_GIFT_GOLD + "\" value=\"0\">"
                + "<label>Điểm (0 - " + MAX_GIFT_POINTS + ")</label><input name=\"points\" type=\"number\" min=\"0\" max=\"" + MAX_GIFT_POINTS + "\" value=\"0\">"
                + "<label>Tiêu đề thư <small>(để trống = Qua tang Admin)</small></label><input name=\"title\" maxlength=\"20\">"
                + "<label>Nội dung thư</label><input name=\"content\" maxlength=\"200\">";
    }

    private String giftForms(Map<String, String> query, AdminSession session) throws Exception {
        StringBuilder h = new StringBuilder();
        h.append("<h2>Tặng quà</h2><p>Quà đi qua <b>thư trong game</b> (người đang online nhận ngay, không cần thoát). ")
                .append("Mỗi vật phẩm, vàng, điểm là một thư; hộp thư tối đa ").append(GameMail.MAX_MAIL)
                .append(" thư, nhân vật không đủ chỗ sẽ bị bỏ qua (không gửi dở dang).</p>");
        if (!inGame()) {
            h.append(messageBox("Lưu ý: trang quản trị không chạy chung tiến trình với máy chủ game, chỉ gửi được khi game server đã tắt."));
        }
        h.append("<h3>Tặng cho 1 nhân vật</h3><form method=\"post\" action=\"/admin/action/gift-one\">").append(csrfInput(session))
                .append("<label>Mã nhân vật, tên nhân vật hoặc tên tài khoản</label><input name=\"target\" maxlength=\"40\" required>")
                .append(giftFields()).append("<button>Gửi quà</button></form>");

        int minLevel = 0;
        try { minLevel = Math.max(0, Integer.parseInt(query.getOrDefault("min_level", "0").trim())); } catch (Exception ignore) {}
        boolean onlineOnly = "1".equals(query.get("online"));
        h.append("<h3>Tặng toàn server</h3>")
                .append("<form method=\"get\" action=\"/admin\" class=\"inline\"><input type=\"hidden\" name=\"page\" value=\"gifts\">")
                .append("<label>Cấp tối thiểu <input name=\"min_level\" type=\"number\" min=\"0\" max=\"200\" value=\"").append(minLevel).append("\"></label> ")
                .append("<label><input type=\"checkbox\" name=\"online\" value=\"1\"").append(onlineOnly ? " checked" : "")
                .append("> Chỉ người đang online</label> <button class=\"secondary\">Đếm người nhận</button></form>");
        if (query.containsKey("min_level")) {
            h.append("<p>Sẽ gửi cho <b>").append(allRecipients(minLevel, onlineOnly).size())
                    .append("</b> nhân vật (không tính bot).</p>");
        }
        h.append("<form method=\"post\" action=\"/admin/action/gift-all\">").append(csrfInput(session))
                .append("<label>Cấp tối thiểu</label><input name=\"min_level\" type=\"number\" min=\"0\" max=\"200\" value=\"").append(minLevel).append("\">")
                .append("<label><input type=\"checkbox\" name=\"online\" value=\"1\"").append(onlineOnly ? " checked" : "")
                .append("> Chỉ người đang online</label>")
                .append(giftFields())
                .append("<label><input type=\"checkbox\" name=\"announce\" value=\"1\" checked> Thông báo trên kênh hệ thống cho người đang online</label>")
                .append("<label>Gõ <code>TANG TOAN SERVER</code> để xác nhận</label><input name=\"confirm\" maxlength=\"30\" required autocomplete=\"off\">")
                .append("<button>Gửi cho toàn server</button></form>");
        return h.toString();
    }

    /** Doc qua tu form: goi + vat pham tu nhap (gop), vang, diem, tieu de, noi dung. */
    private static final class GiftSpec {
        List<GiftItem> items = new ArrayList<GiftItem>();
        int gold, points;
        String title, content, summary;
    }

    private GiftSpec readGiftSpec(Map<String, String> form) throws Exception {
        GiftSpec g = new GiftSpec();
        StringBuilder spec = new StringBuilder();
        String pkgId = form.getOrDefault("package_id", "").trim();
        GiftPackage pkg = null;
        if (!pkgId.isEmpty()) {
            pkg = findPackage(parseId(pkgId, "Mã gói không hợp lệ."));
            if (pkg == null) throw new AdminException(404, "Không tìm thấy gói quà.");
            spec.append(pkg.itemsSpec);
        }
        String extra = form.getOrDefault("items_spec", "").trim();
        if (!extra.isEmpty()) {
            if (spec.length() > 0) spec.append(';');
            spec.append(extra);
        }
        if (spec.length() > 0) g.items = parseItems(spec.toString(), true);
        g.gold = parseRange(form.getOrDefault("gold", "0").trim().isEmpty() ? "0" : form.get("gold"), 0, MAX_GIFT_GOLD, "Vàng không hợp lệ.");
        g.points = parseRange(form.getOrDefault("points", "0").trim().isEmpty() ? "0" : form.get("points"), 0, MAX_GIFT_POINTS, "Điểm không hợp lệ.");
        if (g.items.isEmpty() && g.gold == 0 && g.points == 0) throw new AdminException(400, "Chưa chọn quà (gói, vật phẩm, vàng hoặc điểm).");
        String title = form.getOrDefault("title", "").trim();
        String content = form.getOrDefault("content", "").trim();
        g.title = truncate(title.isEmpty() ? (pkg != null ? pkg.title : "Qua tang Admin") : title, 20);
        g.content = truncate(content.isEmpty() ? (pkg != null ? pkg.content : "Qua tang tu Admin, chuc ban choi vui!") : content, 200);
        g.summary = "items=" + formatItems(g.items) + ";gold=" + g.gold + ";points=" + g.points;
        return g;
    }

    /** Tim nhan vat theo ma nhan vat (so), ten nhan vat, hoac ten tai khoan (tai khoan chi co 1 nhan vat). */
    private PlayerRow resolveTarget(String raw) throws Exception {
        String t = raw == null ? "" : raw.trim();
        if (t.isEmpty()) throw new AdminException(400, "Hãy nhập mã nhân vật, tên nhân vật hoặc tên tài khoản.");
        if (t.matches("\\d{1,9}")) {
            PlayerRow p = findPlayer(Integer.parseInt(t));
            if (p != null) return p;
        }
        String base = "SELECT a.account_id,a.username,a.game_point_amount,a.ban,p.user_id,p.nickname,p.lvl,p.exp,p.money,p.where_id,p.last_login_time,p.last_logout_time,p.bag_size "
                + "FROM " + db("account_db", "xj_account") + ".account a JOIN "
                + db("game_db", "xj_gameserver_9") + ".player p ON p.account_id=a.account_id WHERE ";
        for (String where : new String[] { "p.nickname=?", "a.username=?" }) {
            List<PlayerRow> rows = new ArrayList<PlayerRow>();
            try (Connection c = gw.acc(); PreparedStatement ps = c.prepareStatement(base + where + " ORDER BY p.user_id LIMIT 5")) {
                ps.setString(1, t);
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) rows.add(playerRow(rs));
                }
            }
            if (rows.size() == 1) return rows.get(0);
            if (rows.size() > 1) {
                StringBuilder ids = new StringBuilder();
                for (PlayerRow r : rows) ids.append(ids.length() > 0 ? ", " : "").append(r.nickname).append(" #").append(r.userId);
                throw new AdminException(400, "Tài khoản có nhiều nhân vật, hãy nhập mã nhân vật: " + ids + ".");
            }
        }
        throw new AdminException(404, "Không tìm thấy nhân vật \"" + t + "\".");
    }

    private String giftOne(Map<String, String> form) throws Exception {
        PlayerRow p = resolveTarget(form.get("target"));
        GiftSpec g = readGiftSpec(form);
        String err = deliver(p.userId, p.nickname, g.title, g.content, g.items, g.gold, g.points);
        if (err != null) throw new AdminException(409, "Không gửi được cho " + p.nickname + ": " + err + ".");
        logAction("gift_one", p.userId, g.summary);
        return "Đã gửi quà cho " + p.nickname + " (#" + p.userId + ").";
    }

    /** Nhan vat that (khong phai bot), cap >= minLevel, tuy chon chi nguoi dang online. {user_id, nickname} */
    private List<String[]> allRecipients(int minLevel, boolean onlineOnly) throws Exception {
        List<String[]> out = new ArrayList<String[]>();
        String sql = "SELECT user_id,nickname FROM player WHERE lvl>=? "
                + "AND user_id NOT IN (SELECT user_id FROM bot_player) "
                + (onlineOnly ? "AND last_login_time IS NOT NULL AND (last_logout_time IS NULL OR last_login_time>last_logout_time) " : "")
                + "ORDER BY user_id";
        try (Connection c = gw.game(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, minLevel);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) out.add(new String[] { String.valueOf(rs.getInt(1)), rs.getString(2) });
            }
        }
        return out;
    }

    private String giftAll(Map<String, String> form) throws Exception {
        if (!"TANG TOAN SERVER".equals(form.getOrDefault("confirm", "").trim().toUpperCase(Locale.ROOT))) {
            throw new AdminException(400, "Chưa gõ đúng TANG TOAN SERVER để xác nhận.");
        }
        int minLevel = parseRange(form.getOrDefault("min_level", "0").trim().isEmpty() ? "0" : form.get("min_level"), 0, 200, "Cấp tối thiểu không hợp lệ.");
        boolean onlineOnly = "1".equals(form.get("online"));
        GiftSpec g = readGiftSpec(form);
        List<String[]> list = allRecipients(minLevel, onlineOnly);
        int ok = 0;
        StringBuilder skipped = new StringBuilder();
        int skippedCount = 0;
        for (String[] r : list) {
            int uid = Integer.parseInt(r[0]);
            String err;
            try {
                err = deliver(uid, r[1], g.title, g.content, g.items, g.gold, g.points);
            } catch (Exception e) {
                err = e.getMessage();
            }
            if (err == null) ok++;
            else {
                skippedCount++;
                if (skipped.length() < 400) skipped.append(r[1]).append(" #").append(uid).append(" (").append(err).append("); ");
            }
        }
        if (ok > 0 && "1".equals(form.get("announce")) && inGame()) {
            GameMail.broadcast("Admin vừa gửi quà cho toàn server, hãy vào hộp thư để nhận!");
        }
        logAction("gift_all", 0, "ok=" + ok + ";skip=" + skippedCount + ";min_lv=" + minLevel + ";online=" + onlineOnly + ";" + g.summary);
        if (skippedCount > 0) logAction("gift_all_skip", 0, skipped.toString());
        return "Đã gửi quà cho " + ok + "/" + list.size() + " nhân vật."
                + (skippedCount > 0 ? " Bỏ qua " + skippedCount + ": " + skipped : "");
    }

    private void sendGift(Map<String, String> form) throws Exception {
        int userId = parseId(form.get("user_id"), "Mã nhân vật không hợp lệ.");
        int packageId = parseId(form.get("package_id"), "Mã gói không hợp lệ.");
        GiftPackage gift = findPackage(packageId);
        if (gift == null) throw new AdminException(404, "Không tìm thấy gói quà.");
        PlayerRow player = findPlayer(userId);
        if (player == null) throw new AdminException(404, "Không tìm thấy nhân vật.");
        if (player.nickname == null || player.nickname.length() > 12) {
            throw new AdminException(400, "Tên nhân vật dài hơn giới hạn 12 ký tự của hộp thư trong DB.");
        }
        List<GiftItem> items = parseItems(gift.itemsSpec, true);
        sendMailRows(userId, player.nickname, gift, items);
        logAction("gift_send", userId, "package_id=" + gift.id + ";items=" + gift.itemsSpec);
    }

    private int sendCatalogItem(Map<String, String> form) throws Exception {
        PlayerRow player = requirePlayer(form);
        int itemId = parseId(form.get("item_id"), "Mã vật phẩm không hợp lệ.");
        int count = parseId(form.get("count"), "Số lượng vật phẩm không hợp lệ.");
        if (count > 999) throw new AdminException(400, "Mỗi vật phẩm tối đa 999 đơn vị.");
        String name = loadGoodsCatalog().get(itemId);
        if (name == null) throw new AdminException(400, "Không tìm thấy mã vật phẩm trong dữ liệu server.");
        ensureMailRecipient(player);
        GiftPackage gift = directItemGift();
        sendMailRows(player.userId, player.nickname, gift, Collections.singletonList(new GiftItem(itemId, count)));
        logAction("item_send", player.userId, "item_id=" + itemId + ";name=" + name + ";count=" + count);
        return player.userId;
    }

    private int sendNextGearTier(Map<String, String> form) throws Exception {
        PlayerRow player = requireOfflinePlayer(form);
        int itemId = parseId(form.get("item_id"), "Mã trang bị không hợp lệ.");
        GearEntry base = loadGearCatalog().get(itemId);
        if (base == null) throw new AdminException(400, "Vật phẩm đã chọn không phải trang bị có thể nâng cấp.");
        GearEntry next = nextGearTier(base);
        if (next == null) throw new AdminException(409, "Trang bị này đã ở bậc cao nhất trong dòng của nó.");
        ensureMailRecipient(player);
        sendMailRows(player.userId, player.nickname, directItemGift(),
                Collections.singletonList(new GiftItem(next.id, 1)));
        logAction("item_upgrade_send", player.userId, "item_id=" + base.id + "->" + next.id);
        return player.userId;
    }

    private int sendMaxGearTier(Map<String, String> form) throws Exception {
        PlayerRow player = requireOfflinePlayer(form);
        int itemId = parseId(form.get("item_id"), "Mã trang bị không hợp lệ.");
        GearEntry base = loadGearCatalog().get(itemId);
        if (base == null) throw new AdminException(400, "Vật phẩm đã chọn không phải trang bị.");
        GearEntry max = maxGearTier(base);
        if (max.id == base.id) throw new AdminException(409, "Trang bị này đã ở bậc cao nhất trong dòng của nó.");
        ensureMailRecipient(player);
        sendMailRows(player.userId, player.nickname, directItemGift(),
                Collections.singletonList(new GiftItem(max.id, 1)));
        logAction("item_max_send", player.userId, "item_id=" + base.id + "->" + max.id);
        return player.userId;
    }

    // ------------------------------------------------------------------ do cuong hoa / phat sang

    private String enhancedGearForms(PlayerRow player, AdminSession session) {
        String uid = String.valueOf(player.userId);
        StringBuilder h = new StringBuilder();
        h.append("<h3>Tạo trang bị cường hóa / phát sáng</h3>")
                .append("<p class=\"muted\">Đồ được đặt thẳng vào túi trang bị của nhân vật (cần ô trống; nhân vật phải offline). ")
                .append("Mỗi lỗ khảm là 1 viên đá: <b>phát sáng</b> là viên đá sáng, phần còn lại là đá hoàn chỉnh.</p>")
                .append("<form method=\"post\" action=\"/admin/action/glow-set\">").append(csrfInput(session)).append(hidden("user_id", uid))
                .append("<b>Bộ nhanh 6 món:</b> vũ khí + áo đang mặc, mỗi món 3 bản <b>+12</b> với <b>phát sáng 9, 10, 11</b>. ")
                .append("<button>Tạo 6 món</button></form>")
                .append("<form method=\"post\" action=\"/admin/action/enhanced-create\">").append(csrfInput(session)).append(hidden("user_id", uid))
                .append("<div class=\"form-grid\">")
                .append("<div><label>Mã trang bị (xem Kho vật phẩm)</label><input name=\"item_id\" type=\"number\" min=\"1\" required></div>")
                .append("<div><label>Cường hóa (+0 đến +12)</label><input name=\"level\" type=\"number\" min=\"0\" max=\"12\" value=\"12\" required></div>")
                .append("<div><label>Số đá phát sáng (≤ cường hóa)</label><input name=\"glow\" type=\"number\" min=\"0\" max=\"12\" value=\"12\" required></div>")
                .append("<div><label>Số lượng (1–10)</label><input name=\"count\" type=\"number\" min=\"1\" max=\"10\" value=\"1\" required></div>")
                .append("</div><button>Tạo trang bị</button></form>");
        return h.toString();
    }

    private int createEnhancedFromForm(Map<String, String> form) throws Exception {
        int userId = parseId(form.get("user_id"), "Mã nhân vật không hợp lệ.");
        int itemId = parseId(form.get("item_id"), "Mã trang bị không hợp lệ.");
        int level = parseRange(form.get("level"), 0, MAX_ENHANCE_LEVEL, "Cường hóa phải từ 0 đến 12.");
        int glow = parseRange(form.get("glow"), 0, MAX_ENHANCE_LEVEL, "Số đá phát sáng phải từ 0 đến 12.");
        if (glow > level) throw new AdminException(400, "Số đá phát sáng không được lớn hơn cấp cường hóa.");
        int count = parseRange(form.get("count"), 1, 10, "Số lượng phải từ 1 đến 10.");
        GearEntry gear = loadGearCatalog().get(itemId);
        if (gear == null) throw new AdminException(400, "Mã " + itemId + " không phải vũ khí / phòng cụ.");
        List<int[]> items = new ArrayList<int[]>();
        for (int i = 0; i < count; i++) items.add(new int[]{itemId, level, glow});
        insertEnhancedItems(userId, items);
        logAction("enhanced_create", userId, "item_id=" + itemId + ";level=" + level + ";glow=" + glow + ";count=" + count);
        return userId;
    }

    /** Vu khi + ao dang mac: moi mon 3 ban +12, phat sang 9 / 10 / 11 (tong 6 mon). */
    private int createGlowSet(Map<String, String> form) throws Exception {
        int userId = parseId(form.get("user_id"), "Mã nhân vật không hợp lệ.");
        Map<Integer, GearEntry> gear = loadGearCatalog();
        int weapon = 0, armor = 0;
        try (Connection c = gw.game(); PreparedStatement ps = c.prepareStatement(
                "SELECT ei.equipment_id FROM player_carry_equipment ce JOIN equipment_instance ei "
                        + "ON ei.instance_id=ce.instance_id WHERE ce.user_id=? AND ce.container_type=2")) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    GearEntry g = gear.get(rs.getInt(1));
                    if (g == null) continue;
                    if (weapon == 0 && g.source.startsWith("weapon/")) weapon = g.id;
                    else if (armor == 0 && g.source.startsWith("armor/clothes")) armor = g.id;
                }
            }
        }
        if (weapon == 0 || armor == 0) {
            throw new AdminException(409, "Nhân vật chưa mặc " + (weapon == 0 ? "vũ khí" : "áo")
                    + ". Hãy mặc vào hoặc dùng mục \"Tạo trang bị\" với mã cụ thể.");
        }
        List<int[]> items = new ArrayList<int[]>();
        for (int base : new int[]{weapon, armor}) {
            for (int glow = 9; glow <= 11; glow++) items.add(new int[]{base, MAX_ENHANCE_LEVEL, glow});
        }
        insertEnhancedItems(userId, items);
        logAction("glow_set", userId, "weapon=" + weapon + ";armor=" + armor + ";level=12;glow=9-11");
        return userId;
    }

    private int parseRange(String value, int min, int max, String message) throws AdminException {
        try {
            int v = Integer.parseInt(value == null ? "" : value.trim());
            if (v < min || v > max) throw new AdminException(400, message);
            return v;
        } catch (NumberFormatException e) {
            throw new AdminException(400, message);
        }
    }

    /** items: {ma trang bi, so lo kham (+level), so vien phat sang}. Dat vao cac o trong cua tui trang bi. */
    private void insertEnhancedItems(int userId, List<int[]> items) throws Exception {
        Map<Integer, GearEntry> gear = loadGearCatalog();
        try (Connection c = gw.game()) {
            boolean autoCommit = c.getAutoCommit();
            c.setAutoCommit(false);
            try {
                PlayerRow player = lockOfflinePlayer(c, userId);
                int bagSize = 16;
                try {
                    if (player.bagSize != null) bagSize = Integer.parseInt(player.bagSize.split("&")[0].trim());
                } catch (NumberFormatException ignore) {
                    bagSize = 16;
                }
                java.util.Set<Integer> used = new java.util.HashSet<Integer>();
                try (PreparedStatement ps = c.prepareStatement(
                        "SELECT package_index FROM player_carry_equipment WHERE user_id=? AND container_type=1")) {
                    ps.setInt(1, userId);
                    try (ResultSet rs = ps.executeQuery()) {
                        while (rs.next()) used.add(rs.getInt(1));
                    }
                }
                List<Integer> free = new ArrayList<Integer>();
                for (int i = 0; i < bagSize && free.size() < items.size(); i++) if (!used.contains(i)) free.add(i);
                if (free.size() < items.size()) {
                    throw new AdminException(409, "Túi trang bị chỉ còn " + free.size() + " ô trống, cần " + items.size()
                            + ". Hãy dọn túi hoặc bấm \"Tối đa sức chứa túi đồ\".");
                }
                try (PreparedStatement insItem = c.prepareStatement("INSERT INTO equipment_instance"
                        + "(instance_id,equipment_id,creator_user_id,owner_user_id,current_durability,"
                        + "generic_enhance_desc,bloody_enhance_desc,be_sealed,bind,owner_type) VALUES (?,?,?,?,?,?,'',0,1,1)");
                     PreparedStatement insCarry = c.prepareStatement("INSERT INTO player_carry_equipment"
                             + "(instance_id,user_id,container_type,package_index) VALUES (?,?,1,?)")) {
                    for (int i = 0; i < items.size(); i++) {
                        int[] it = items.get(i);
                        GearEntry g = gear.get(it[0]);
                        int instanceId = newEquipmentInstanceId(c);
                        insItem.setInt(1, instanceId);
                        insItem.setInt(2, it[0]);
                        insItem.setInt(3, userId);
                        insItem.setInt(4, userId);
                        insItem.setInt(5, g == null ? 100 : g.durability);
                        insItem.setString(6, enhanceDescription(it[1], it[2]));
                        insItem.executeUpdate();
                        insCarry.setInt(1, instanceId);
                        insCarry.setInt(2, userId);
                        insCarry.setInt(3, free.get(i));
                        insCarry.executeUpdate();
                    }
                }
                c.commit();
            } catch (Exception e) {
                try {
                    c.rollback();
                } catch (Exception rollbackError) {
                    e.addSuppressed(rollbackError);
                }
                throw e;
            } finally {
                c.setAutoCommit(autoCommit);
            }
        }
    }

    /**
     * ID trang bi moi. Khi chay chung JVM voi game server: xin ID tu bo dem cua chinh may chu (IDManager),
     * tranh trung voi ID may chu se cap sau nay. Chay rieng: lay ID giam dan tu 2.100.000.000 (may chu cap tang dan).
     */
    private int newEquipmentInstanceId(Connection c) throws Exception {
        for (int attempt = 0; attempt < 20; attempt++) {
            int id = 0;
            try {
                id = hero.share.service.IDManager.buildEquipmentInsID();
            } catch (Throwable notInGameServer) {
                id = 0;
            }
            if (id <= 0) {
                try (Statement st = c.createStatement();
                     ResultSet rs = st.executeQuery("SELECT MIN(instance_id) FROM equipment_instance WHERE instance_id>2000000000")) {
                    int min = rs.next() ? rs.getInt(1) : 0;
                    id = min > 2000000000 ? min - 1 : 2100000000;
                }
            }
            try (PreparedStatement ps = c.prepareStatement("SELECT 1 FROM equipment_instance WHERE instance_id=?")) {
                ps.setInt(1, id);
                try (ResultSet rs = ps.executeQuery()) {
                    if (!rs.next()) return id;
                }
            }
        }
        throw new AdminException(500, "Không cấp được mã trang bị mới.");
    }

    private int maximizePlayerEquipment(Map<String, String> form) throws Exception {
        int userId = parseId(form.get("user_id"), "Mã nhân vật không hợp lệ.");
        String maxDesc = maxEnhanceDescription();
        int changed;
        try (Connection c = gw.game()) {
            boolean autoCommit = c.getAutoCommit();
            c.setAutoCommit(false);
            try {
                lockOfflinePlayer(c, userId);
                try (PreparedStatement ps = c.prepareStatement(
                        "UPDATE equipment_instance ei JOIN player_carry_equipment ce "
                                + "ON ce.instance_id=ei.instance_id SET ei.generic_enhance_desc=? "
                                + "WHERE ce.user_id=? AND COALESCE(ei.generic_enhance_desc,'')<>?")) {
                    ps.setString(1, maxDesc);
                    ps.setInt(2, userId);
                    ps.setString(3, maxDesc);
                    changed = ps.executeUpdate();
                }
                if (changed == 0) {
                    throw new AdminException(409, "Nhân vật không có trang bị cần nâng hoặc trang bị đã ở cấp tối đa.");
                }
                c.commit();
            } catch (Exception e) {
                try {
                    c.rollback();
                } catch (Exception rollbackError) {
                    e.addSuppressed(rollbackError);
                }
                throw e;
            } finally {
                c.setAutoCommit(autoCommit);
            }
        }
        logAction("equipment_max", userId, "changed=" + changed + ";enhance_level=" + MAX_ENHANCE_LEVEL);
        return userId;
    }

    private int maximizePlayerBags(Map<String, String> form) throws Exception {
        int userId = parseId(form.get("user_id"), "Mã nhân vật không hợp lệ.");
        String maxBagSize = MAX_BAG_SIZE + "&" + MAX_BAG_SIZE + "&" + MAX_BAG_SIZE + "&" + MAX_BAG_SIZE;
        try (Connection c = gw.game()) {
            boolean autoCommit = c.getAutoCommit();
            c.setAutoCommit(false);
            try {
                PlayerRow player = lockOfflinePlayer(c, userId);
                if (maxBagSize.equals(player.bagSize)) {
                    throw new AdminException(409, "Túi đồ của nhân vật đã đạt sức chứa tối đa.");
                }
                try (PreparedStatement ps = c.prepareStatement(
                        "UPDATE player SET bag_size=? WHERE user_id=?")) {
                    ps.setString(1, maxBagSize);
                    ps.setInt(2, userId);
                    if (ps.executeUpdate() != 1) throw new AdminException(404, "Không tìm thấy nhân vật.");
                }
                c.commit();
            } catch (Exception e) {
                try {
                    c.rollback();
                } catch (Exception rollbackError) {
                    e.addSuppressed(rollbackError);
                }
                throw e;
            } finally {
                c.setAutoCommit(autoCommit);
            }
        }
        logAction("bag_max", userId, "bag_size=" + maxBagSize);
        return userId;
    }

    /** Gui qua thu: nhan vat online van nhan duoc (thu di qua MailService cua game server). */
    private PlayerRow requirePlayer(Map<String, String> form) throws Exception {
        PlayerRow player = findPlayer(parseId(form.get("user_id"), "Mã nhân vật không hợp lệ."));
        if (player == null) throw new AdminException(404, "Không tìm thấy nhân vật.");
        return player;
    }

    private PlayerRow requireOfflinePlayer(Map<String, String> form) throws Exception {
        int userId = parseId(form.get("user_id"), "Mã nhân vật không hợp lệ.");
        PlayerRow player = findPlayer(userId);
        if (player == null) throw new AdminException(404, "Không tìm thấy nhân vật.");
        if (playerOnline(player)) {
            throw new AdminException(409, "Nhân vật đang online. Hãy đăng xuất rồi thử lại để tránh dữ liệu bị ghi đè.");
        }
        return player;
    }

    private PlayerRow lockOfflinePlayer(Connection c, int userId) throws Exception {
        try (PreparedStatement ps = c.prepareStatement(
                "SELECT last_login_time,last_logout_time,bag_size FROM player WHERE user_id=? FOR UPDATE")) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) throw new AdminException(404, "Không tìm thấy nhân vật.");
                PlayerRow player = new PlayerRow();
                player.userId = userId;
                player.lastLogin = rs.getTimestamp(1);
                player.lastLogout = rs.getTimestamp(2);
                player.bagSize = rs.getString(3);
                if (playerOnline(player)) {
                    throw new AdminException(409, "Nhân vật đang online. Hãy đăng xuất rồi thử lại để tránh dữ liệu bị ghi đè.");
                }
                return player;
            }
        }
    }

    private boolean playerOnline(PlayerRow player) {
        return player.lastLogin != null
                && (player.lastLogout == null || player.lastLogin.after(player.lastLogout));
    }

    private void ensureMailRecipient(PlayerRow player) throws AdminException {
        if (player.nickname == null || player.nickname.length() > 12) {
            throw new AdminException(400, "Tên nhân vật dài hơn giới hạn 12 ký tự của hộp thư trong DB.");
        }
    }

    private GiftPackage directItemGift() {
        GiftPackage gift = new GiftPackage();
        gift.title = "Qua tang Admin";
        gift.content = "Vat pham gui tu trang quan tri.";
        return gift;
    }

    /**
     * Chuoi cuong hoa cua may chu: 12 lo, moi lo la TRANG THAI vien da (khong phai so cap).
     * Truoc day ghi "12#12#..." -> may chu hieu la +12 nhung 0 vien phat sang (mat hieu ung da phat sang).
     */
    private String maxEnhanceDescription() {
        return enhanceDescription(MAX_ENHANCE_LEVEL, MAX_ENHANCE_LEVEL);
    }

    /** level = so lo da kham da (+level), glow = so vien phat sang trong do. Lo con lai: chua duc (-1). */
    static String enhanceDescription(int level, int glow) {
        level = Math.max(0, Math.min(MAX_ENHANCE_LEVEL, level));
        glow = Math.max(0, Math.min(level, glow));
        StringBuilder desc = new StringBuilder();
        for (int i = 0; i < MAX_ENHANCE_LEVEL; i++) {
            if (i > 0) desc.append('#');
            desc.append(i < glow ? HOLE_GLOW : (i < level ? HOLE_COMPLETE : -1));
        }
        return desc.toString();
    }

    private void sendMailRows(int userId, String nickname, GiftPackage gift, List<GiftItem> items) throws Exception {
        String err = deliver(userId, nickname, gift.title, gift.content, items, 0, 0);
        if (err != null) throw new AdminException(409, err);
    }

    private static final int MAX_GIFT_GOLD = 100000000;
    private static final int MAX_GIFT_POINTS = 1000000;

    /** Gateway dang chay ben trong game server (nhung qua BotServiceImpl) va game server da nap xong. */
    private boolean inGame() {
        try {
            Class.forName("hero.npc.function.system.postbox.MailService");
            return GameMail.ready();
        } catch (Throwable t) {
            return false;
        }
    }

    private int mailCount(int userId) throws Exception {
        try (Connection c = gw.game(); PreparedStatement ps = c.prepareStatement("SELECT COUNT(*) FROM mail WHERE receiver_uid=?")) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1);
            }
        }
    }

    /**
     * Gui 1 bo qua (vat pham + vang + diem) cho 1 nhan vat qua thu trong game. Tra ve null = da gui, nguoc lai ly do.
     * Kiem tra cho trong hop thu truoc (30 thu) de khong gui nua chung.
     */
    private String deliver(int userId, String nickname, String title, String content,
                           List<GiftItem> items, int gold, int points) throws Exception {
        if (nickname == null || nickname.isEmpty() || nickname.length() > 12) return "tên nhân vật dài hơn 12 ký tự";
        Map<Integer, GearEntry> gear = loadGearCatalog();
        int need = (gold > 0 ? 1 : 0) + (points > 0 ? 1 : 0);
        for (GiftItem it : items) need += gear.containsKey(it.id) ? it.count : 1;
        if (need == 0) return "không có gì để gửi";
        int free = GameMail.MAX_MAIL - mailCount(userId);
        if (need > free) return "hộp thư còn " + Math.max(0, free) + " chỗ, cần " + need;
        if (inGame()) {
            String err = null;
            for (GiftItem it : items) {
                err = GameMail.sendGoods(userId, nickname, it.id, it.count, title, content);
                if (err != null) break;
            }
            if (err == null && gold > 0) err = GameMail.sendValue(userId, nickname, (byte) 0, gold, title, content);
            if (err == null && points > 0) err = GameMail.sendValue(userId, nickname, (byte) 1, points, title, content);
            GameMail.notifyOnline(userId);
            return err;
        }
        if (socketOpen(gw.c("game_socket_port", "6751"))) {
            return "máy chủ game đang chạy ở tiến trình khác; ghi thẳng DB sẽ trùng mã thư. Hãy bật embedded_login hoặc tắt game server rồi gửi";
        }
        for (GiftItem it : items) {
            if (gear.containsKey(it.id)) return "khi game server tắt chỉ gửi được vật phẩm thường, không gửi trang bị " + it.id;
        }
        GiftPackage gift = new GiftPackage();
        gift.title = title;
        gift.content = content;
        sendMailRowsSql(userId, nickname, gift, items, gold, points);
        return null;
    }

    /** Chi dung khi game server TAT (MailService doc MAX(mail_id) luc khoi dong nen khong trung ma). */
    private void sendMailRowsSql(int userId, String nickname, GiftPackage gift, List<GiftItem> items, int gold, int points) throws Exception {
        List<int[]> rows = new ArrayList<int[]>();   // {type, money, point, goods, number}
        for (GiftItem it : items) rows.add(new int[] { 2, 0, 0, it.id, it.count });
        if (gold > 0) rows.add(new int[] { 0, gold, 0, 0, 0 });
        if (points > 0) rows.add(new int[] { 1, 0, points, 0, 0 });
        try (Connection c = gw.game(); Statement lock = c.createStatement()) {
            boolean locked = false;
            try {
                lock.execute("LOCK TABLES mail WRITE");
                locked = true;
                int lastId;
                try (Statement query = c.createStatement(); ResultSet rs = query.executeQuery("SELECT COALESCE(MAX(mail_id),0) FROM mail")) {
                    rs.next();
                    lastId = rs.getInt(1);
                }
                if ((long) lastId + rows.size() > Integer.MAX_VALUE) {
                    throw new AdminException(409, "Không còn mã thư khả dụng.");
                }
                StringBuilder sql = new StringBuilder("INSERT INTO mail "
                        + "(mail_id,receiver_uid,receiver,sender,type,money,freight_point,goods_id,number,content,title,read_finish,social) VALUES ");
                for (int i = 0; i < rows.size(); i++) {
                    if (i > 0) sql.append(",");
                    sql.append("(?,?,?,?,?,?,?,?,?,?,?,?,?)");
                }
                try (PreparedStatement ps = c.prepareStatement(sql.toString())) {
                    int index = 1;
                    for (int i = 0; i < rows.size(); i++) {
                        int[] r = rows.get(i);
                        ps.setInt(index++, lastId + i + 1);
                        ps.setInt(index++, userId);
                        ps.setString(index++, nickname);
                        ps.setString(index++, "Admin");
                        ps.setInt(index++, r[0]);   // 0 vang, 1 diem, 2 vat pham (truoc day ghi 0 -> mat vat pham)
                        ps.setInt(index++, r[1]);
                        ps.setInt(index++, r[2]);
                        ps.setInt(index++, r[3]);
                        ps.setInt(index++, r[4]);
                        ps.setString(index++, gift.content);
                        ps.setString(index++, gift.title);
                        ps.setInt(index++, 0);
                        ps.setInt(index++, 3);
                    }
                    ps.executeUpdate();
                }
            } finally {
                if (locked) lock.execute("UNLOCK TABLES");
            }
        }
    }

    private List<GiftItem> parseItems(String spec, boolean requireKnown) throws Exception {
        if (spec == null || spec.trim().isEmpty()) throw new AdminException(400, "Danh sách vật phẩm đang trống.");
        String[] parts = spec.trim().split("[;,]");
        if (parts.length > 10) throw new AdminException(400, "Mỗi gói tối đa 10 loại vật phẩm.");
        Map<Integer, String> catalog = requireKnown ? loadGoodsCatalog() : Collections.<Integer, String>emptyMap();
        List<GiftItem> items = new ArrayList<GiftItem>();
        Map<Integer, Boolean> seen = new HashMap<Integer, Boolean>();
        for (String part : parts) {
            String[] pair = part.trim().split("[:=]");
            if (pair.length != 2) throw new AdminException(400, "Dùng định dạng mã_vật_phẩm:số_lượng.");
            int id = parseId(pair[0], "Mã vật phẩm không hợp lệ.");
            int count = parseId(pair[1], "Số lượng vật phẩm không hợp lệ.");
            if (count > 999) throw new AdminException(400, "Mỗi vật phẩm tối đa 999 đơn vị.");
            if (seen.put(id, Boolean.TRUE) != null) throw new AdminException(400, "Không nhập trùng mã vật phẩm.");
            if (requireKnown && !catalog.containsKey(id)) {
                throw new AdminException(400, "Không tìm thấy mã vật phẩm " + id + " trong dữ liệu server.");
            }
            items.add(new GiftItem(id, count));
        }
        return items;
    }

    private String formatItems(List<GiftItem> items) {
        StringBuilder value = new StringBuilder();
        for (GiftItem item : items) {
            if (value.length() > 0) value.append(';');
            value.append(item.id).append(':').append(item.count);
        }
        return value.toString();
    }

    private Map<Integer, String> loadGoodsCatalog() throws Exception {
        Map<Integer, String> cached = goodsCatalog;
        if (cached != null) return cached;
        synchronized (this) {
            if (goodsCatalog != null) return goodsCatalog;
            Path root = Paths.get("res", "data", "goods");
            if (!Files.isDirectory(root)) root = Paths.get("server", "res", "data", "goods");
            if (!Files.isDirectory(root)) throw new AdminException(503, "Không tìm thấy thư mục dữ liệu vật phẩm của server.");
            Map<Integer, String> found = new TreeMap<Integer, String>();
            try (Stream<Path> paths = Files.walk(root)) {
                for (Path file : (Iterable<Path>) paths.filter(Files::isRegularFile)
                        .filter(p -> p.toString().toLowerCase(Locale.ROOT).endsWith(".xml"))::iterator) {
                    // mall/ (ma hang shop 1..90) va armor/suite (ma bo 1..39) khong phai ma vat pham -> bo qua,
                    // tranh gui nham "vat pham" khong ton tai. giftBag trung ma voi special.
                    String rel = file.toString().replace('\\', '/');
                    if (rel.contains("/mall/") || rel.contains("/suite/") || rel.contains("/giftBag/")) continue;
                    String xml = new String(Files.readAllBytes(file), StandardCharsets.UTF_8);
                    Matcher data = DATA_BLOCK.matcher(xml);
                    while (data.find()) {
                        String block = data.group(1);
                        Matcher idMatch = ITEM_ID.matcher(block);
                        Matcher nameMatch = ITEM_NAME.matcher(block);
                        if (idMatch.find() && nameMatch.find()) {
                            found.put(Integer.parseInt(idMatch.group(1)), decodeXml(nameMatch.group(1).trim()));
                        }
                    }
                }
            }
            if (found.isEmpty()) throw new AdminException(503, "Không đọc được danh mục vật phẩm.");
            goodsCatalog = Collections.unmodifiableMap(found);
            return goodsCatalog;
        }
    }

    private Map<Integer, GearEntry> loadGearCatalog() throws Exception {
        Map<Integer, GearEntry> cached = gearCatalog;
        if (cached != null) return cached;
        synchronized (this) {
            if (gearCatalog != null) return gearCatalog;
            Path root = Paths.get("res", "data", "goods");
            if (!Files.isDirectory(root)) root = Paths.get("server", "res", "data", "goods");
            if (!Files.isDirectory(root)) throw new AdminException(503, "Không tìm thấy thư mục dữ liệu trang bị của server.");
            Path absoluteRoot = root.toAbsolutePath().normalize();
            Map<Integer, GearEntry> found = new TreeMap<Integer, GearEntry>();
            try (Stream<Path> paths = Files.walk(root)) {
                for (Path file : (Iterable<Path>) paths.filter(Files::isRegularFile)
                        .filter(p -> p.toString().toLowerCase(Locale.ROOT).endsWith(".xml"))::iterator) {
                    Path absoluteFile = file.toAbsolutePath().normalize();
                    String source = absoluteRoot.relativize(absoluteFile).toString().replace('\\', '/');
                    if (!source.startsWith("weapon/") && !source.startsWith("armor/")) continue;
                    String xml = new String(Files.readAllBytes(file), StandardCharsets.UTF_8);
                    Matcher data = DATA_BLOCK.matcher(xml);
                    while (data.find()) {
                        String block = data.group(1);
                        Matcher idMatch = ITEM_ID.matcher(block);
                        Matcher nameMatch = ITEM_NAME.matcher(block);
                        Matcher levelMatch = ITEM_NEED_LEVEL.matcher(block);
                        if (!idMatch.find() || !nameMatch.find() || !levelMatch.find()) continue;
                        int id = Integer.parseInt(idMatch.group(1));
                        int level = Integer.parseInt(levelMatch.group(1));
                        String type = matchValue(ITEM_TYPE, block);
                        String bodyPart = matchValue(ITEM_BODY_PART, block);
                        GearEntry entry = new GearEntry(id, decodeXml(nameMatch.group(1).trim()), level,
                                source, decodeXml(type), decodeXml(bodyPart));
                        String dur = matchValue(ITEM_DURABILITY, block);
                        if (!dur.isEmpty()) entry.durability = Integer.parseInt(dur);
                        found.put(id, entry);
                    }
                }
            }
            gearCatalog = Collections.unmodifiableMap(found);
            return gearCatalog;
        }
    }

    private String matchValue(Pattern pattern, String value) {
        Matcher matcher = pattern.matcher(value);
        return matcher.find() ? matcher.group(1).trim() : "";
    }

    private GearEntry nextGearTier(GearEntry item) throws Exception {
        GearEntry next = loadGearCatalog().get(item.id + 1);
        if (next == null || !sameGearSeries(item, next) || next.needLevel <= item.needLevel) return null;
        return next;
    }

    private GearEntry maxGearTier(GearEntry item) throws Exception {
        GearEntry max = item;
        GearEntry next;
        while ((next = nextGearTier(max)) != null) max = next;
        return max;
    }

    private boolean sameGearSeries(GearEntry first, GearEntry second) {
        return first.source.equals(second.source)
                && first.type.equals(second.type)
                && first.bodyPart.equals(second.bodyPart);
    }

    private String itemName(int id) throws Exception {
        String name = loadGoodsCatalog().get(id);
        return name == null ? "Vật phẩm không còn trong dữ liệu" : name;
    }

    private String decodeXml(String value) {
        return value.replace("&amp;", "&").replace("&lt;", "<").replace("&gt;", ">")
                .replace("&quot;", "\"").replace("&apos;", "'");
    }

    private void saveBotConfig(Map<String, String> form) throws Exception {
        ensureAdminSchema();
        Map<String, String> values = new HashMap<String, String>();
        String[] booleans = {"enabled", "bot_chat_enabled", "world_boss_enabled", "daily_boss_enabled",
                "daily_dungeon_event_enabled", "weekly_boss_enabled", "weekly_guild_war_enabled", "bot_guild_enabled", "solo_boss_enabled"};
        for (String tag : booleans) values.put(tag, form.containsKey(tag) ? "true" : "false");
        addRange(values, form, "count", 0, 50);
        addRange(values, form, "bot_exp_rate", 1, 6);
        addRange(values, form, "dungeon_interval_min", 1, 240);
        addRange(values, form, "bot_gear_upgrade_interval_min", 5, 1440);
        addRange(values, form, "bot_chat_interval_min", 5, 240);
        addRange(values, form, "bot_world_chat_interval_min", 30, 1440);
        addRange(values, form, "bot_group_chat_chance_percent", 0, 100);
        addRange(values, form, "daily_event_hour", 0, 23);
        addRange(values, form, "daily_event_minute", 0, 59);
        addRange(values, form, "weekly_event_hour", 0, 23);
        addRange(values, form, "weekly_event_minute", 0, 59);
        addRange(values, form, "weekly_guild_war_duration_min", 5, 180);
        addRange(values, form, "bot_guild_member_max", 0, 45);
        addRange(values, form, "bot_guild_chat_chance_percent", 0, 100);
        addRange(values, form, "guild_war_reward_1", 0, 10000000);
        addRange(values, form, "guild_war_reward_2", 0, 10000000);
        addRange(values, form, "guild_war_reward_3", 0, 10000000);
        addRange(values, form, "solo_boss_daily_limit", 0, 50);
        addRange(values, form, "solo_boss_minutes", 2, 60);
        addRange(values, form, "solo_boss_min_level", 1, 100);
        addRange(values, form, "solo_boss_gold_per_level", 0, 1000000);

        Path config = botConfigPath();
        String xml = new String(Files.readAllBytes(config), StandardCharsets.UTF_8);
        for (Map.Entry<String, String> entry : values.entrySet()) {
            xml = replaceTag(xml, entry.getKey(), entry.getValue());
        }
        validateXml(xml);
        Path backupDir = config.toAbsolutePath().getParent().getParent().getParent()
                .resolve("backups").resolve("admin-config");
        Files.createDirectories(backupDir);
        String stamp = new java.text.SimpleDateFormat("yyyyMMdd_HHmmss_SSS").format(new Date());
        Files.copy(config, backupDir.resolve("bot_" + stamp + ".xml"), StandardCopyOption.REPLACE_EXISTING);
        Path temp = config.resolveSibling(config.getFileName().toString() + ".tmp");
        Files.write(temp, xml.getBytes(StandardCharsets.UTF_8));
        try {
            Files.move(temp, config, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
        } catch (AtomicMoveNotSupportedException e) {
            Files.move(temp, config, StandardCopyOption.REPLACE_EXISTING);
        }
        logAction("bot_config_update", 0, "fields=" + values.keySet().toString());
    }

    private void addRange(Map<String, String> values, Map<String, String> form, String key, int min, int max) throws AdminException {
        String raw = form.get(key);
        if (raw == null) throw new AdminException(400, "Thiếu giá trị " + key + ".");
        int value;
        try {
            value = Integer.parseInt(raw);
        } catch (NumberFormatException e) {
            throw new AdminException(400, "Giá trị " + key + " không hợp lệ.");
        }
        if (value < min || value > max) throw new AdminException(400, key + " phải trong khoảng " + min + "–" + max + ".");
        values.put(key, String.valueOf(value));
    }

    private String replaceTag(String xml, String tag, String value) throws AdminException {
        Pattern pattern = Pattern.compile("(<" + Pattern.quote(tag) + ">\\s*)[^<]*(\\s*</" + Pattern.quote(tag) + ">)");
        Matcher matcher = pattern.matcher(xml);
        if (!matcher.find()) throw new AdminException(400, "Không tìm thấy cấu hình " + tag + " trong bot.xml.");
        String replacement = matcher.group(1) + value + matcher.group(2);
        return matcher.replaceFirst(Matcher.quoteReplacement(replacement));
    }

    private void validateXml(String xml) throws Exception {
        javax.xml.parsers.DocumentBuilderFactory factory = javax.xml.parsers.DocumentBuilderFactory.newInstance();
        factory.setFeature("http://apache.org/xml/features/disallow-doctype-decl", true);
        factory.setFeature("http://xml.org/sax/features/external-general-entities", false);
        factory.setFeature("http://xml.org/sax/features/external-parameter-entities", false);
        factory.newDocumentBuilder().parse(new java.io.ByteArrayInputStream(xml.getBytes(StandardCharsets.UTF_8)));
    }

    private Path botConfigPath() throws AdminException {
        Path config = Paths.get("service", "bot.xml");
        if (!Files.isRegularFile(config)) config = Paths.get("server", "service", "bot.xml");
        if (!Files.isRegularFile(config)) throw new AdminException(503, "Không tìm thấy service/bot.xml.");
        return config;
    }

    private String tagValue(String xml, String tag) {
        Pattern pattern = Pattern.compile("<" + Pattern.quote(tag) + ">\\s*(.*?)\\s*</" + Pattern.quote(tag) + ">", Pattern.DOTALL);
        Matcher matcher = pattern.matcher(xml);
        return matcher.find() ? matcher.group(1).trim() : "";
    }

    private String checkField(String xml, String tag, String label) {
        String checked = "true".equalsIgnoreCase(tagValue(xml, tag)) ? " checked" : "";
        return "<label class=\"check\"><input type=\"checkbox\" name=\"" + escape(tag) + "\" value=\"true\"" + checked + ">"
                + escape(label) + "</label>";
    }

    private String numberField(String xml, String tag, String label, int min, int max) {
        return "<div><label>" + escape(label) + "</label><input type=\"number\" name=\"" + escape(tag) + "\" min=\""
                + min + "\" max=\"" + max + "\" value=\"" + escape(tagValue(xml, tag)) + "\" required></div>";
    }

    private long scalar(Connection c, String sql) throws Exception {
        try (Statement s = c.createStatement(); ResultSet rs = s.executeQuery(sql)) {
            if (rs.next()) return rs.getLong(1);
            return 0;
        } finally {
            c.close();
        }
    }

    private boolean socketOpen(String portValue) {
        try (Socket socket = new Socket()) {
            socket.connect(new InetSocketAddress("127.0.0.1", Integer.parseInt(portValue)), 500);
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    private String card(String title, String value) {
        return card(title, value, "dashboard", "");
    }

    private String card(String title, String value, String icon, String tone) {
        return "<div class=\"card " + tone + "\"><div class=\"ic\">" + AdminTheme.icon(icon) + "</div>"
                + escape(title) + "<strong>" + escape(value) + "</strong></div>";
    }

    private String detail(String name, String value) {
        return "<div><dt>" + escape(name) + "</dt><dd>" + escape(value) + "</dd></div>";
    }

    private String csrfInput(AdminSession session) {
        return "<input type=\"hidden\" name=\"_csrf\" value=\"" + escape(session.csrf) + "\">";
    }

    private String hidden(String name, String value) {
        return "<input type=\"hidden\" name=\"" + escape(name) + "\" value=\"" + escape(value) + "\">";
    }

    private String db(String key, String fallback) throws AdminException {
        String name = gw.c(key, fallback);
        if (!name.matches("[A-Za-z0-9_]+")) throw new AdminException(500, "Tên database trong cấu hình không hợp lệ.");
        return "`" + name + "`";
    }

    private int parseId(String raw, String error) throws AdminException {
        try {
            int value = Integer.parseInt(raw);
            if (value > 0) return value;
        } catch (Exception ignored) {
        }
        throw new AdminException(400, error);
    }

    private String required(String value, int maxLength, String error) throws AdminException {
        if (value == null || value.trim().isEmpty() || value.trim().length() > maxLength) {
            throw new AdminException(400, error);
        }
        return value.trim();
    }

    private String truncate(String value, int max) {
        if (value == null) return "";
        return value.length() <= max ? value : value.substring(0, max);
    }

    private Map<String, String> readForm(HttpExchange ex) throws Exception {
        Map<String, String> values = new HashMap<String, String>();
        String query = ex.getRequestURI().getRawQuery();
        if ("POST".equalsIgnoreCase(ex.getRequestMethod()) && query != null) {
            throw new AdminException(400, "Không đặt dữ liệu biểu mẫu trong URL.");
        }
        if (query != null) decodeForm(query, values);
        if ("POST".equalsIgnoreCase(ex.getRequestMethod())) {
            String type = ex.getRequestHeaders().getFirst("Content-Type");
            if (type == null || !type.toLowerCase(Locale.ROOT).startsWith("application/x-www-form-urlencoded")) {
                throw new AdminException(415, "Định dạng biểu mẫu không được hỗ trợ.");
            }
            String length = ex.getRequestHeaders().getFirst("Content-Length");
            if (length != null) {
                try {
                    if (Long.parseLong(length) > MAX_FORM_BYTES) throw new AdminException(413, "Biểu mẫu quá lớn.");
                } catch (NumberFormatException e) {
                    throw new AdminException(400, "Độ dài biểu mẫu không hợp lệ.");
                }
            }
            ByteArrayOutputStream body = new ByteArrayOutputStream();
            InputStream input = ex.getRequestBody();
            byte[] buffer = new byte[1024];
            int total = 0;
            int count;
            while ((count = input.read(buffer)) != -1) {
                total += count;
                if (total > MAX_FORM_BYTES) throw new AdminException(413, "Biểu mẫu quá lớn.");
                body.write(buffer, 0, count);
            }
            decodeForm(new String(body.toByteArray(), StandardCharsets.UTF_8), values);
        }
        return values;
    }

    private void decodeForm(String encoded, Map<String, String> values) throws Exception {
        for (String pair : encoded.split("&")) {
            int equals = pair.indexOf('=');
            if (equals > 0) {
                String key = URLDecoder.decode(pair.substring(0, equals), "UTF-8");
                String value = URLDecoder.decode(pair.substring(equals + 1), "UTF-8");
                values.put(key, value);
            }
        }
    }

    private AdminSession getSession(HttpExchange ex) {
        String id = cookie(ex, "LT_ADMIN_SESSION");
        if (id == null) return null;
        AdminSession session = sessions.get(id);
        if (session == null) return null;
        long now = System.currentTimeMillis();
        if (now - session.lastAccess > SESSION_TTL_MS) {
            sessions.remove(id);
            return null;
        }
        session.lastAccess = now;
        return session;
    }

    private String cookie(HttpExchange ex, String name) {
        String header = ex.getRequestHeaders().getFirst("Cookie");
        if (header == null) return null;
        for (String part : header.split(";")) {
            String[] keyValue = part.trim().split("=", 2);
            if (keyValue.length == 2 && name.equals(keyValue[0])) return keyValue[1];
        }
        return null;
    }

    private void expireSessions() {
        long now = System.currentTimeMillis();
        for (Map.Entry<String, AdminSession> entry : sessions.entrySet()) {
            if (now - entry.getValue().lastAccess > SESSION_TTL_MS) sessions.remove(entry.getKey());
        }
    }

    private boolean isLocalRequest(HttpExchange ex) {
        InetAddress address = ex.getRemoteAddress().getAddress();
        if (address == null || !address.isLoopbackAddress()) return false;
        String host = ex.getRequestHeaders().getFirst("Host");
        if (host == null) return false;
        int port = ex.getLocalAddress().getPort();
        return host.equalsIgnoreCase("127.0.0.1:" + port) || host.equalsIgnoreCase("localhost:" + port)
                || viaPublicHost(ex);
    }

    private boolean sameOrigin(HttpExchange ex) {
        String origin = ex.getRequestHeaders().getFirst("Origin");
        if (origin == null) return true;
        int port = ex.getLocalAddress().getPort();
        String ph = publicHost();
        return origin.equalsIgnoreCase("http://127.0.0.1:" + port)
                || origin.equalsIgnoreCase("http://localhost:" + port)
                || (!ph.isEmpty() && viaPublicHost(ex) && origin.equalsIgnoreCase("https://" + ph));
    }

    private boolean constantTimeEquals(String supplied, String expected) throws Exception {
        if (supplied == null || expected == null) return false;
        return MessageDigest.isEqual(supplied.getBytes("UTF-8"), expected.getBytes("UTF-8"));
    }

    private void send(HttpExchange ex, int status, String body) throws Exception {
        byte[] bytes = body.getBytes(StandardCharsets.UTF_8);
        ex.getResponseHeaders().set("Content-Type", "text/html; charset=utf-8");
        ex.getResponseHeaders().set("Cache-Control", "no-store");
        ex.getResponseHeaders().set("X-Content-Type-Options", "nosniff");
        ex.getResponseHeaders().set("Content-Security-Policy",
                "default-src 'none'; img-src 'self'; style-src 'unsafe-inline'; form-action 'self'; base-uri 'none'; frame-ancestors 'none'");
        ex.sendResponseHeaders(status, bytes.length);
        try (OutputStream output = ex.getResponseBody()) {
            output.write(bytes);
        }
    }

    private void redirect(HttpExchange ex, String location) throws Exception {
        ex.getResponseHeaders().set("Location", location);
        ex.getResponseHeaders().set("Cache-Control", "no-store");
        ex.sendResponseHeaders(303, -1);
    }

    private String escape(String value) {
        if (value == null) return "";
        return value.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;")
                .replace("\"", "&quot;").replace("'", "&#39;");
    }

    private static final class AdminSession {
        final String csrf;
        volatile long lastAccess;
        volatile String flash;
        /** Gio qua dang chon trong kho vat pham: ma -> so luong (toi da 10 loai, giong gioi han goi qua). */
        final Map<Integer, Integer> cart = Collections.synchronizedMap(new LinkedHashMap<Integer, Integer>());
        AdminSession(String csrf, long lastAccess) {
            this.csrf = csrf;
            this.lastAccess = lastAccess;
        }
    }

    private static final class AdminException extends Exception {
        final int status;
        AdminException(int status, String message) {
            super(message);
            this.status = status;
        }
    }

    private static final class PlayerRow {
        int accountId;
        String username;
        int points;
        boolean banned;
        int userId;
        String nickname;
        int level;
        long exp;
        long money;
        int mapId;
        Timestamp lastLogin;
        Timestamp lastLogout;
        String bagSize;
    }

    private static final class GiftPackage {
        int id;
        String name;
        String title;
        String content;
        String itemsSpec;
    }

    private static final class GiftItem {
        final int id;
        final int count;
        GiftItem(int id, int count) {
            this.id = id;
            this.count = count;
        }
    }

    private static final class GearEntry {
        final int id;
        final String name;
        final int needLevel;
        final String source;
        final String type;
        final String bodyPart;
        int durability = 100;
        GearEntry(int id, String name, int needLevel, String source, String type, String bodyPart) {
            this.id = id;
            this.name = name;
            this.needLevel = needLevel;
            this.source = source;
            this.type = type;
            this.bodyPart = bodyPart;
        }
    }
}
