package longtinh.ext;

import hero.guild.clientHandler.GuildOperation;
import hero.player.HeroPlayer;
import hero.player.service.PlayerServiceImpl;

import yoyo.core.process.AbsClientProcess;

/**
 * Boc tin bang hoi goc 0xa01: thao tac 7 (nang cap bang) xu ly lai vi ban goc dat tien = -gia
 * thay vi tru tien; cac thao tac khac chuyen nguyen cho GuildOperation goc.
 */
public class GuildOperationExt extends AbsClientProcess {

    public void read() throws Exception {
        byte[] body = contextData.context;
        if (body != null && body.length > 0 && body[0] == 7) {
            HeroPlayer p = PlayerServiceImpl.getInstance().getPlayerBySessionID(contextData.sessionID);
            if (p != null && p.isEnable()) GuildExt.guildUp(p);
            return;
        }
        GuildOperation orig = new GuildOperation();
        orig.init(contextData);
        orig.read();
    }
}
