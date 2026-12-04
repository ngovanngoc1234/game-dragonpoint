package longtinh.ext;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.Statement;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

import yoyo.service.tools.database.DBServiceImpl;

/**
 * Ghi lich su hoat dong cua game vao bang game_activity_log (DB xj_gameserver_9).
 * Ghi bat dong bo theo lo de khong lam cham vong lap game.
 */
public final class ActivityLog {

    public static final String TABLE_SQL =
        "CREATE TABLE IF NOT EXISTS game_activity_log ("
      + " id BIGINT NOT NULL AUTO_INCREMENT,"
      + " log_time DATETIME NOT NULL,"
      + " user_id INT NOT NULL DEFAULT 0,"
      + " nickname VARCHAR(24) NOT NULL DEFAULT '',"
      + " is_bot TINYINT NOT NULL DEFAULT 0,"
      + " event VARCHAR(32) NOT NULL,"
      + " lvl SMALLINT NOT NULL DEFAULT 0,"
      + " map_id SMALLINT NOT NULL DEFAULT 0,"
      + " map_name VARCHAR(64) NOT NULL DEFAULT '',"
      + " detail VARCHAR(255) NOT NULL DEFAULT '',"
      + " PRIMARY KEY (id), KEY idx_user (user_id), KEY idx_time (log_time), KEY idx_event (event)"
      + ") ENGINE=InnoDB DEFAULT CHARSET=utf8";

    private static final String INSERT_SQL =
        "INSERT INTO game_activity_log(log_time,user_id,nickname,is_bot,event,lvl,map_id,map_name,detail)"
      + " VALUES (?,?,?,?,?,?,?,?,?)";

    private static final class Row {
        long time; int userId; String nick; boolean bot; String event; int lvl; int mapId; String mapName; String detail;
    }

    private static final LinkedBlockingQueue<Row> QUEUE = new LinkedBlockingQueue<Row>(100000);
    private static final AtomicInteger PENDING_ROWS = new AtomicInteger();
    private static volatile boolean started;
    private static volatile boolean accepting;
    private static volatile boolean stopWarningPrinted;
    private static volatile Thread writerThread;
    private static volatile long lastQueueWarningAt;

    private ActivityLog() {}

    public static synchronized void start() {
        if (started) return;
        try {
            execute(TABLE_SQL);
        } catch (Exception e) {
            throw new IllegalStateException("[ActivityLog] khong tao duoc bang lich su game", e);
        }
        accepting = true;
        started = true;
        writerThread = new Thread(new Runnable() {
            public void run() { writerLoop(); }
        }, "LongTinh-ActivityLog");
        writerThread.setDaemon(true);
        writerThread.start();
    }

    public static synchronized void log(int userId, String nick, boolean bot, String event, int lvl, int mapId, String mapName, String detail) {
        if (!started || !accepting) {
            if (!stopWarningPrinted) {
                stopWarningPrinted = true;
                System.out.println("[ActivityLog] khong nhan su kien moi vi bo ghi chua san sang hoac dang dung");
            }
            return;
        }
        Row r = new Row();
        r.time = System.currentTimeMillis();
        r.userId = userId; r.nick = cut(nick, 24); r.bot = bot; r.event = cut(event, 32);
        r.lvl = lvl; r.mapId = mapId; r.mapName = cut(mapName, 64); r.detail = cut(detail, 255);
        PENDING_ROWS.incrementAndGet();
        if (!QUEUE.offer(r)) {
            PENDING_ROWS.decrementAndGet();
            long now = System.currentTimeMillis();
            if (now - lastQueueWarningAt >= 60000) {
                lastQueueWarningAt = now;
                System.out.println("[ActivityLog] hang doi day, bo qua su kien " + r.event
                        + " user_id=" + r.userId);
            }
        }
    }

    private static String cut(String s, int n) {
        if (s == null) return "";
        return s.length() > n ? s.substring(0, n) : s;
    }

    public static void execute(String sql) throws Exception {
        Connection c = null; Statement st = null;
        try {
            c = DBServiceImpl.getInstance().getConnection();
            st = c.createStatement();
            st.execute(sql);
        } finally {
            try { if (st != null) st.close(); } catch (Exception ignore) {}
            try { if (c != null) c.close(); } catch (Exception ignore) {}
        }
    }

    public static void stopAndFlush(long timeoutMs) {
        synchronized (ActivityLog.class) {
            accepting = false;
        }
        long deadline = System.currentTimeMillis() + Math.max(0, timeoutMs);
        while (PENDING_ROWS.get() > 0 && System.currentTimeMillis() < deadline) {
            try {
                Thread.sleep(50);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                break;
            }
        }
        Thread t = writerThread;
        if (t != null) {
            try {
                t.join(Math.max(0, deadline - System.currentTimeMillis()));
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
        if (PENDING_ROWS.get() > 0) {
            System.out.println("[ActivityLog] can thoat khi con " + PENDING_ROWS.get()
                    + " su kien chua ghi duoc; xem loi SQL o log server");
        }
    }

    private static void writerLoop() {
        List<Row> batch = new ArrayList<Row>();
        while (accepting || PENDING_ROWS.get() > 0) {
            try {
                if (batch.isEmpty()) {
                    Row first = QUEUE.poll(500, TimeUnit.MILLISECONDS);
                    if (first == null) continue;
                    batch.add(first);
                    QUEUE.drainTo(batch, 499);
                }
                flush(batch);
                PENDING_ROWS.addAndGet(-batch.size());
                batch.clear();
            } catch (InterruptedException ie) {
                if (!accepting && PENDING_ROWS.get() == 0) return;
            } catch (Exception t) {
                System.out.println("[ActivityLog] ghi that bai: " + t);
                try { Thread.sleep(5000); } catch (InterruptedException ie) { return; }
            }
        }
    }

    private static void flush(List<Row> rows) throws Exception {
        Connection c = null; PreparedStatement ps = null;
        boolean originalAutoCommit = true;
        boolean autoCommitRead = false;
        try {
            c = DBServiceImpl.getInstance().getConnection();
            originalAutoCommit = c.getAutoCommit();
            autoCommitRead = true;
            c.setAutoCommit(false);
            ps = c.prepareStatement(INSERT_SQL);
            for (Row r : rows) {
                ps.setTimestamp(1, new Timestamp(r.time));
                ps.setInt(2, r.userId);
                ps.setString(3, r.nick);
                ps.setInt(4, r.bot ? 1 : 0);
                ps.setString(5, r.event);
                ps.setInt(6, r.lvl);
                ps.setInt(7, r.mapId);
                ps.setString(8, r.mapName);
                ps.setString(9, r.detail);
                ps.addBatch();
            }
            ps.executeBatch();
            c.commit();
        } catch (Exception e) {
            if (c != null) {
                try { c.rollback(); } catch (Exception rollbackError) { e.addSuppressed(rollbackError); }
            }
            throw e;
        } finally {
            try { if (ps != null) ps.close(); } catch (Exception ignore) {}
            try { if (c != null && autoCommitRead) c.setAutoCommit(originalAutoCommit); } catch (Exception ignore) {}
            try { if (c != null) c.close(); } catch (Exception ignore) {}
        }
    }
}
