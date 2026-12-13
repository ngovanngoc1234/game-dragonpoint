package longtinh.ext;

import hero.player.HeroPlayer;
import hero.player.service.PlayerServiceImpl;

import yoyo.core.process.AbsClientProcess;
import yoyo.core.queue.ResponseMessageQueue;

/**
 * Tin 0x7e01 tu client. byte op:
 *  1 danh sach/tim bang (UTF tu khoa, rong = tat ca)
 *  2 xin vao bang (int id)
 *  3 lap bang (UTF ten)
 *  4 thong tin bang chien
 *  10 danh sach boss khieu chien, 11 vao khieu chien (UTF ma boss), 12 roi khu khieu chien
 *  20-33 su kien Hoa Long / Tan Xuan ghep chu / Diem danh + qua online (LongTinhEvents.handle)
 *  40 luc chien + thuoc tinh theo id doi tuong tren ban do (int; 0 = chinh minh), 41 theo ten (UTF),
 *  42 theo user id (int) -> tra kind 6 (41/42 tra id = -1)
 */
public class GuildExtOperation extends AbsClientProcess {

    public void read() throws Exception {
        HeroPlayer p = PlayerServiceImpl.getInstance().getPlayerBySessionID(contextData.sessionID);
        if (p == null || !p.isEnable()) return;
        byte op = yis.readByte();
        switch (op) {
            case 1: {
                String key = "";
                try { key = yis.readUTF(); } catch (Exception ignore) {}
                byte mode = (byte) (key == null || key.trim().length() == 0 ? 0 : 1);
                ResponseMessageQueue.getInstance().put(p.getMsgQueueIndex(),
                        GuildExtResponse.list(mode, GuildExt.search(key)));
                break;
            }
            case 2:
                GuildExt.join(p, yis.readInt());
                break;
            case 3:
                GuildExt.create(p, yis.readUTF());
                break;
            case 4:
                ResponseMessageQueue.getInstance().put(p.getMsgQueueIndex(), GuildExtResponse.info("Bang Chiến Tuần",
                        GuildWar.infoText(BotServiceImpl.getInstance().cfg(), p)));
                break;
            case 10: {   // danh sach boss khieu chien mot minh
                BotConfig cfg = BotServiceImpl.getInstance().cfg();
                if (SoloBoss.inArena(p)) {
                    ResponseMessageQueue.getInstance().put(p.getMsgQueueIndex(), GuildExtResponse.info("Khiêu chiến Boss",
                            "Bạn đang trong khu khiêu chiến. Chọn \"Rời khu khiêu chiến\" để về."));
                    break;
                }
                ResponseMessageQueue.getInstance().put(p.getMsgQueueIndex(),
                        GuildExtResponse.bossList(SoloBoss.listFor(p), SoloBoss.left(p, cfg), cfg.soloBossDailyLimit));
                break;
            }
            case 11:
                SoloBoss.enter(p, yis.readUTF(), BotServiceImpl.getInstance().cfg());
                break;
            case 12:
                SoloBoss.leave(p);
                break;
            case 40:
            case 41:
            case 42: {
                int reqId = -1;
                HeroPlayer o;
                if (op == 40) {
                    reqId = yis.readInt();
                    o = PlayerPower.find(p, reqId);
                } else if (op == 41) {
                    o = PlayerPower.findByName(yis.readUTF());
                } else {
                    o = PlayerPower.findByUserId(yis.readInt());
                }
                if (o == null) {
                    ResponseMessageQueue.getInstance().put(p.getMsgQueueIndex(), GuildExtResponse.power(reqId, "", -1, ""));
                } else {
                    ResponseMessageQueue.getInstance().put(p.getMsgQueueIndex(),
                            GuildExtResponse.power(reqId, o.getName(), PlayerPower.power(o), PlayerPower.statsText(o)));
                }
                break;
            }
            default:
                LongTinhEvents.handle(p, op, BotServiceImpl.getInstance().cfg());
                break;
        }
    }
}
