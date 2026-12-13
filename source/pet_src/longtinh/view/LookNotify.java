package longtinh.view;

import hero.map.message.PlayerRefreshNotify;
import hero.player.HeroPlayer;

/** Hinh dang nhan vat de xem (0x7f02): cung noi dung PlayerRefreshNotify nhung client khong dat len ban do. */
public class LookNotify extends PlayerRefreshNotify {
  public LookNotify(HeroPlayer p) {
    super(p);
  }
}
