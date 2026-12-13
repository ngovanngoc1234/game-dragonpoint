package longtinh.view;

import hero.item.message.ResponseOthersWearList;
import hero.player.HeroPlayer;
import hero.player.service.PlayerServiceImpl;
import yoyo.core.process.AbsClientProcess;
import yoyo.core.queue.ResponseMessageQueue;

/**
 * Kiem tra nguoi choi o bat ky ban do nao (0x7f01): gui hinh dang nhan vat (0x7f02, cung du lieu voi
 * PlayerRefreshNotify) va do dang mac (0x1d12 ResponseOthersWearList). Ban goc 0x1d11 chi xem duoc
 * nguoi cung ban do. Client gui: int userId (0 neu chi biet ten), UTF ten.
 */
public class ViewOthersAny extends AbsClientProcess {

  public void read() throws Exception {
    PlayerServiceImpl ps = PlayerServiceImpl.getInstance();
    HeroPlayer me = ps.getPlayerBySessionID(this.contextData.sessionID);
    if (me == null) return;
    int uid = this.yis.readInt();
    String name = this.yis.readUTF();
    HeroPlayer t = null;
    if (uid != 0) t = ps.getPlayerByUserID(uid);
    if (t == null && name != null && name.length() > 0) t = ps.getPlayerByName(name);
    ResponseMessageQueue q = ResponseMessageQueue.getInstance();
    if (t == null || !t.isEnable()) {
      return;   // khong truc tuyen: client giu man thong tin chu (tin 1047)
    }
    q.put(me.getMsgQueueIndex(), new LookNotify(t));
    q.put(me.getMsgQueueIndex(), new ResponseOthersWearList(t.getBodyWear()));
  }
}
