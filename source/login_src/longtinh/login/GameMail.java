package longtinh.login;

import hero.item.Goods;
import hero.item.SingleGoods;
import hero.item.EqGoods;
import hero.item.EquipmentInstance;
import hero.item.service.GoodsServiceImpl;
import hero.npc.function.system.postbox.Mail;
import hero.npc.function.system.postbox.MailService;
import hero.player.HeroPlayer;
import hero.player.service.PlayerServiceImpl;
import hero.share.message.MailStatusChanges;
import hero.share.message.Warning;

import java.util.Date;

import yoyo.core.queue.ResponseMessageQueue;

/**
 * Gui thu he thong qua MailService cua chinh game server (cung tien trinh).
 * Dung ma thu do server cap (khong trung id), nguoi dang online thay thu ngay, khong can dang nhap lai.
 * Chi goi khi gateway chay nhung trong game server (GameAdminService.inGame()).
 */
final class GameMail {

    private GameMail() {}

    static final String SENDER = "Admin";
    static final byte SOCIAL = 3;

    /** So thu toi da moi hop thu (MailService.MAX_MAIL_SIZE). */
    static final int MAX_MAIL = 30;

    /** Game server da nap xong (MailService + GoodsService) trong tien trinh nay. */
    static boolean ready() {
        try {
            return MailService.getInstance() != null && GoodsServiceImpl.getInstance() != null
                    && PlayerServiceImpl.getInstance() != null;
        } catch (Throwable t) {
            return false;
        }
    }

    /** Ket qua: null = thanh cong, nguoc lai la ly do. */
    static String sendGoods(int userId, String nickname, int goodsId, int count, String title, String content) {
        Goods g = GoodsServiceImpl.getInstance().getGoodsByID(goodsId);
        if (g == null) return "không có vật phẩm " + goodsId;
        MailService ms = MailService.getInstance();
        if (g instanceof SingleGoods) {
            Mail m = new Mail(ms.getUseableMailID(), userId, nickname, SENDER, Mail.TYPE_OF_SINGLE_GOODS,
                    goodsId, (short) count, null, content, title, new Date(), SOCIAL);
            return ms.addMail(m, false) ? null : "hộp thư đầy (tối đa 30 thư)";
        }
        if (g instanceof EqGoods) {
            // Trang bi: moi mon 1 thu (thu trang bi chi chua 1 mon).
            for (int i = 0; i < count; i++) {
                EquipmentInstance ei = GoodsServiceImpl.buildEquipmentInstance(userId, goodsId);
                if (ei == null) return "không tạo được trang bị " + goodsId;
                Mail m = new Mail(ms.getUseableMailID(), userId, nickname, SENDER, Mail.TYPE_OF_EQUIPMENT,
                        ei.getInstanceID(), (short) 1, ei, content, title, new Date(), SOCIAL);
                if (!ms.addMail(m, false)) return "hộp thư đầy (tối đa 30 thư)";
            }
            return null;
        }
        return "loại vật phẩm " + goodsId + " không gửi qua thư được";
    }

    /** type = Mail.TYPE_OF_MONTY (vang) hoac Mail.TYPE_OF_GAME_POINT (diem). */
    static String sendValue(int userId, String nickname, byte type, int value, String title, String content) {
        MailService ms = MailService.getInstance();
        Mail m = new Mail(ms.getUseableMailID(), userId, nickname, SENDER, type, value, content, title, new Date(), SOCIAL);
        return ms.addMail(m, false) ? null : "hộp thư đầy (tối đa 30 thư)";
    }

    /** Thong bao chay chu he thong cho tat ca nguoi dang online. */
    static void broadcast(String text) {
        try {
            hero.chat.service.ChatServiceImpl.getInstance().sendWorldBottomSys(text);
        } catch (Throwable t) {
            System.out.println("[Admin] khong gui duoc thong bao: " + t);
        }
    }

    /** Bao cho nguoi dang online biet co thu moi (giong khi nguoi choi gui thu cho nhau). */
    static void notifyOnline(int userId) {
        try {
            HeroPlayer p = PlayerServiceImpl.getInstance().getPlayerByUserID(userId);
            if (p == null || !p.isEnable()) return;
            ResponseMessageQueue q = ResponseMessageQueue.getInstance();
            q.put(p.getMsgQueueIndex(), new Warning("Bạn có thư mới từ Admin, vào hộp thư để nhận quà."));
            q.put(p.getMsgQueueIndex(), new MailStatusChanges(MailStatusChanges.TYPE_OF_POST_BOX, true));
        } catch (Throwable ignore) {
        }
    }
}
