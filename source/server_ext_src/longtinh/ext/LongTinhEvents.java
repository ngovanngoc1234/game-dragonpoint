package longtinh.ext;

import hero.player.HeroPlayer;

import yoyo.core.queue.ResponseMessageQueue;

/**
 * Luong chung cho 3 su kien moi: Hoa Long Thuc Tinh (FireDragon), Tan Xuan ghep chu (TetLetters),
 * Diem danh 7 ngay + qua online (DailyGift). Client mo qua Menu > Hoat Dong (tin 0x7e01 op 20-33).
 */
public final class LongTinhEvents {

    private LongTinhEvents() {}

    private static volatile boolean started;

    static synchronized void start(final BotConfig cfg) {
        if (started) return;
        started = true;
        try { DailyGift.ensureTables(); } catch (Throwable t) { System.out.println("[Event] " + t); }
        try { TetLetters.syncWorldDrop(cfg); } catch (Throwable t) { System.out.println("[TanXuan] " + t); }
        System.out.println("[Event] Hoa Long " + (cfg.fireDragonEnabled ? "bat, gio " + cfg.fireDragonTimes + ", map " + cfg.fireDragonMapId : "tat")
                + "; Tan Xuan " + (cfg.tetEnabled ? cfg.tetStart + " .. " + cfg.tetEnd : "tat")
                + "; Diem danh/online " + (cfg.dailyGiftEnabled ? "bat" : "tat"));
        Thread t = new Thread(new Runnable() {
            public void run() {
                long nextMinute = System.currentTimeMillis() + 60000;
                while (!Thread.currentThread().isInterrupted()) {
                    try {
                        Thread.sleep(2000);
                        FireDragon.tick(cfg);
                        if (System.currentTimeMillis() >= nextMinute) {
                            nextMinute += 60000;
                            TetLetters.syncWorldDrop(cfg);
                            DailyGift.minuteTick(cfg);
                        }
                    } catch (InterruptedException e) {
                        return;
                    } catch (Throwable e) {
                        System.out.println("[Event] loi luong su kien: " + e);
                        e.printStackTrace();
                    }
                }
            }
        }, "LongTinh-Events");
        t.setDaemon(true);
        t.start();
    }

    /** Goi tu trang quan tri (qua reflection) hoac de thu: goi Hoa Long ngay. */
    public static String spawnFireDragonNow() {
        return FireDragon.spawnNow(BotServiceImpl.getInstance().cfg());
    }

    /** Xu ly op 20-33 cua tin 0x7e01. Tra ve false neu khong phai op su kien. */
    static boolean handle(HeroPlayer p, byte op, BotConfig cfg) {
        switch (op) {
            case 20:
                send(p, GuildExtResponse.info("Hỏa Long Thức Tỉnh", FireDragon.infoText(cfg, p)));
                return true;
            case 21:
                send(p, TetLetters.menu(p, cfg));
                return true;
            case 22:
                send(p, GuildExtResponse.info("Tân Xuân ghép chữ", TetLetters.infoText(p, cfg)));
                return true;
            case 23: case 24: case 25:
                TetLetters.combine(p, cfg, op - 22);
                send(p, TetLetters.menu(p, cfg));
                return true;
            case 30:
                send(p, DailyGift.menu(p, cfg));
                return true;
            case 31:
                DailyGift.checkIn(p, cfg);
                send(p, DailyGift.menu(p, cfg));
                return true;
            case 32:
                DailyGift.claimOnline(p, cfg);
                send(p, DailyGift.menu(p, cfg));
                return true;
            case 33:
                send(p, GuildExtResponse.info("Điểm danh & quà online", DailyGift.infoText(p, cfg)));
                return true;
            default:
                return false;
        }
    }

    private static void send(HeroPlayer p, GuildExtResponse r) {
        ResponseMessageQueue.getInstance().put(p.getMsgQueueIndex(), r);
    }
}
