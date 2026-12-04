package longtinh.compat;

import java.lang.reflect.InvocationHandler;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.Driver;
import java.sql.DriverManager;
import java.sql.DriverPropertyInfo;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.SQLFeatureNotSupportedException;
import java.sql.Statement;
import java.util.Properties;
import java.util.logging.Logger;

/**
 * Driver JDBC bao ngoai Connector/J 5.1.0 de game server chay duoc voi MySQL 5.7, 8.x, 9.x:
 *  - them cac tham so: utf-8, tat strict mode, tat ep cat chuoi (jdbcCompliantTruncation)
 *  - dang nhap qua AuthProxySocketFactory (ho tro caching_sha2_password)
 *  - boc cac ten cot trung tu khoa moi cua MySQL 8 (vd rank) bang dau `
 * Duoc nap truoc driver goc nho -Djdbc.drivers=longtinh.compat.CompatDriver.
 */
public class CompatDriver implements Driver {

    static final String[] RESERVED = { "rank", "groups", "function", "system", "rows", "row", "window", "over", "lead", "lag", "empty", "of" };

    static {
        try {
            DriverManager.registerDriver(new CompatDriver());
            // driver goc phai dung SAU driver nay, neu khong no se thu ket noi thang (va that bai) truoc
            try { Class.forName("com.mysql.jdbc.Driver"); } catch (Throwable ignore) {}
            for (java.util.Enumeration<Driver> e = DriverManager.getDrivers(); e.hasMoreElements();) {
                Driver d = e.nextElement();
                if (d.getClass().getName().equals("com.mysql.jdbc.Driver")) { DriverManager.deregisterDriver(d); DriverManager.registerDriver(d); }
            }
        } catch (SQLException e) { throw new RuntimeException(e); }
    }

    private final Driver real;

    public CompatDriver() {
        try { real = (Driver) Class.forName("com.mysql.jdbc.NonRegisteringDriver").newInstance(); }
        catch (Exception e) { throw new RuntimeException("Khong tim thay mysql-connector-java", e); }
    }

    public boolean acceptsURL(String url) { return url != null && url.startsWith("jdbc:mysql:"); }

    // ---- giu lai ket noi da dong de dung lai (dich vu GM mo ket noi moi cho moi cau lenh)
    static final int POOL_MAX = 16;
    static final long POOL_IDLE_MS = 5 * 60 * 1000L;
    static final java.util.Map<String, java.util.ArrayDeque<Object[]>> POOL = new java.util.HashMap<String, java.util.ArrayDeque<Object[]>>();

    public Connection connect(String url, Properties info) throws SQLException {
        if (!acceptsURL(url)) return null;
        String u = rewriteUrl(url);
        String key = u + "|" + (info == null ? "" : info.getProperty("user", "") + "|" + info.getProperty("password", ""));
        Connection c = borrow(key);
        if (c == null) c = real.connect(u, info);
        if (c == null) return null;
        return wrapConnection(c, key);
    }

    static Connection borrow(String key) {
        while (true) {
            Object[] e;
            synchronized (POOL) {
                java.util.ArrayDeque<Object[]> q = POOL.get(key);
                e = q == null ? null : q.pollFirst();
            }
            if (e == null) return null;
            Connection c = (Connection) e[0];
            try {
                if (System.currentTimeMillis() - (Long) e[1] < POOL_IDLE_MS && !c.isClosed()) {
                    Statement st = c.createStatement();
                    st.execute("SELECT 1");
                    st.close();
                    return c;
                }
            } catch (Throwable ignore) {}
            try { c.close(); } catch (Throwable ignore) {}
        }
    }

    static boolean giveBack(String key, Connection c) {
        if (key == null || Boolean.getBoolean("longtinh.compat.nopool")) return false;
        try {
            if (c.isClosed()) return false;
            if (!c.getAutoCommit()) { c.rollback(); c.setAutoCommit(true); }
            if (c.isReadOnly()) c.setReadOnly(false);
        } catch (Throwable t) { return false; }
        synchronized (POOL) {
            java.util.ArrayDeque<Object[]> q = POOL.get(key);
            if (q == null) { q = new java.util.ArrayDeque<Object[]>(); POOL.put(key, q); }
            if (q.size() >= POOL_MAX) return false;
            q.addFirst(new Object[]{ c, System.currentTimeMillis() });
        }
        return true;
    }

    static String rewriteUrl(String url) {
        if (Boolean.getBoolean("longtinh.compat.off")) return url;
        // autoReconnect lam driver cu thu ket noi thang lan dau (bo qua socketFactory) -> MySQL 8 tu choi, cho 4 giay.
        // Pool proxool da tu lo viec mo lai ket noi nen bo hai tham so nay.
        url = url.replaceAll("(?i)([?&])(autoReconnect|failOverReadOnly)=[^&]*", "$1").replaceAll("&&+", "&").replace("?&", "?");
        if (url.endsWith("?") || url.endsWith("&")) url = url.substring(0, url.length() - 1);
        StringBuilder sb = new StringBuilder(url);
        sb.append(url.indexOf('?') < 0 ? '?' : '&');
        String low = url.toLowerCase();
        String[][] add = {
            { "useunicode=", "useUnicode=true" },
            { "characterencoding=", "characterEncoding=utf-8" },
            { "jdbccomplianttruncation=", "jdbcCompliantTruncation=false" },
            { "sessionvariables=", "sessionVariables=sql_mode='NO_ENGINE_SUBSTITUTION'" },
            { "socketfactory=", "socketFactory=longtinh.compat.AuthProxySocketFactory" },
        };
        boolean first = true;
        for (String[] a : add) {
            if (low.contains(a[0])) continue;
            if (!first) sb.append('&');
            sb.append(a[1]); first = false;
        }
        String s = sb.toString();
        if (s.endsWith("?") || s.endsWith("&")) s = s.substring(0, s.length() - 1);
        return s;
    }

    /** Boc tu khoa: rank -> `rank`, bo qua chuoi '...' "..." va ten da co dau `. */
    static String rewriteSql(String sql) {
        if (sql == null) return null;
        String lower = sql.toLowerCase();
        boolean hit = false;
        for (String w : RESERVED) if (lower.contains(w)) { hit = true; break; }
        if (!hit) return sql;
        StringBuilder out = new StringBuilder(sql.length() + 8);
        int i = 0, n = sql.length();
        while (i < n) {
            char ch = sql.charAt(i);
            if (ch == '\'' || ch == '"' || ch == '`') {
                int j = i + 1;
                while (j < n) {
                    char d = sql.charAt(j);
                    if (d == '\\' && ch != '`') { j += 2; continue; }
                    if (d == ch) { j++; break; }
                    j++;
                }
                out.append(sql, i, Math.min(j, n)); i = j; continue;
            }
            if (Character.isLetter(ch) || ch == '_') {
                int j = i;
                while (j < n && (Character.isLetterOrDigit(sql.charAt(j)) || sql.charAt(j) == '_')) j++;
                String word = sql.substring(i, j);
                char prev = i > 0 ? sql.charAt(i - 1) : ' ';
                int k = j; while (k < n && sql.charAt(k) == ' ') k++;
                boolean isFunc = k < n && sql.charAt(k) == '(';
                if (prev != '.' && !isFunc && isReserved(word) && looksLikeColumn(lower, i, j)) out.append('`').append(word).append('`');
                else out.append(word);
                i = j; continue;
            }
            out.append(ch); i++;
        }
        return out.toString();
    }

    static boolean isReserved(String w) {
        for (String r : RESERVED) if (r.equalsIgnoreCase(w)) return true;
        return false;
    }

    /** Chi boc khi tu dung o vi tri ten cot: truoc/sau la , ( ) = < > hoac tu khoa SELECT/SET/WHERE/BY/AND/OR. */
    static boolean looksLikeColumn(String lower, int i, int j) {
        String w = lower.substring(i, j);
        if (w.equals("of") || w.equals("row") || w.equals("rows") || w.equals("over")) {
            // de tranh nham cu phap SQL (FOR UPDATE OF, ROWS, OVER...), chi boc khi ngay sau la = hoac ,
            int k = j; while (k < lower.length() && lower.charAt(k) == ' ') k++;
            return k < lower.length() && (lower.charAt(k) == '=' || lower.charAt(k) == ',');
        }
        return true;
    }

    // ------------------------------------------------------------------ boc Connection / Statement

    static Connection wrapConnection(final Connection c) { return wrapConnection(c, null); }

    static Connection wrapConnection(final Connection c, final String key) {
        return (Connection) Proxy.newProxyInstance(CompatDriver.class.getClassLoader(), new Class<?>[]{ Connection.class },
            new InvocationHandler() {
                boolean closed;
                public Object invoke(Object proxy, Method m, Object[] args) throws Throwable {
                    String name = m.getName();
                    if (name.equals("close") && (args == null || args.length == 0)) {
                        if (closed) return null;
                        closed = true;
                        if (!giveBack(key, c)) c.close();
                        return null;
                    }
                    if (name.equals("isClosed") && (args == null || args.length == 0)) return closed || c.isClosed();
                    if (closed && !name.equals("toString") && !name.equals("hashCode") && !name.equals("equals"))
                        throw new SQLException("Connection da dong");
                    if (args != null && args.length > 0 && args[0] instanceof String
                            && (name.equals("prepareStatement") || name.equals("prepareCall") || name.equals("nativeSQL"))) {
                        args[0] = rewriteSql((String) args[0]);
                    }
                    if (name.equals("unwrap") && args != null && ((Class<?>) args[0]).isInstance(c)) return c;
                    Object r;
                    try { r = m.invoke(c, args); } catch (InvocationTargetException e) { throw e.getCause(); }
                    if (r instanceof Statement && !(r instanceof PreparedStatement) && !(r instanceof CallableStatement)) {
                        return wrapStatement((Statement) r, (Connection) proxy);
                    }
                    return r;
                }
            });
    }

    static Statement wrapStatement(final Statement s, final Connection owner) {
        return (Statement) Proxy.newProxyInstance(CompatDriver.class.getClassLoader(), new Class<?>[]{ Statement.class },
            new InvocationHandler() {
                public Object invoke(Object proxy, Method m, Object[] args) throws Throwable {
                    String name = m.getName();
                    if (args != null && args.length > 0 && args[0] instanceof String
                            && (name.startsWith("execute") || name.equals("addBatch"))) {
                        args[0] = rewriteSql((String) args[0]);
                    }
                    if (name.equals("getConnection")) return owner;
                    try { return m.invoke(s, args); } catch (InvocationTargetException e) { throw e.getCause(); }
                }
            });
    }

    public DriverPropertyInfo[] getPropertyInfo(String url, Properties info) throws SQLException { return real.getPropertyInfo(url, info); }
    public int getMajorVersion() { return real.getMajorVersion(); }
    public int getMinorVersion() { return real.getMinorVersion(); }
    public boolean jdbcCompliant() { return false; }
    public Logger getParentLogger() throws SQLFeatureNotSupportedException { throw new SQLFeatureNotSupportedException(); }
}
