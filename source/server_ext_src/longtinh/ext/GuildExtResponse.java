package longtinh.ext;

import hero.guild.Guild;

import java.io.IOException;
import java.util.List;

import yoyo.core.packet.AbsResponseMessage;

/**
 * Tin 0x7e02 gui client. byte kind:
 *  1 = danh sach bang: byte mode, byte n, [int id, UTF ten, byte cap, short tv, short max, UTF bang chu, byte online, short thang]
 *  2 = da vao bang: UTF ten, byte chuc vu, byte cap
 *  3 = thong tin: UTF tieu de, UTF noi dung
 *  5 = menu su kien: UTF tieu de, UTF dong tom tat, byte n, [byte op, UTF nhan] (client chon dong -> gui lai op)
 *  6 = luc chien: int id da hoi (0 = minh, -1 = theo ten), UTF ten, int luc chien (-1 = khong online), UTF thuoc tinh
 */
public class GuildExtResponse extends AbsResponseMessage {

    private final byte kind;
    private byte mode;
    private List<Guild> guilds;
    private String a, b;
    private byte rank, level;
    private List<SoloBoss.Boss> bosses;
    private int left, max;
    private byte[] menuOps;
    private String[] menuLabels;

    /** kind 5: menu do may chu dung; client hien danh sach, chon dong nao thi gui tin 0x7e01 voi op tuong ung. */
    public static GuildExtResponse menu(String title, String summary, byte[] ops, String[] labels) {
        GuildExtResponse r = new GuildExtResponse((byte) 5);
        r.a = title; r.b = summary == null ? "" : summary;
        r.menuOps = ops; r.menuLabels = labels;
        return r;
    }

    /** kind 4: danh sach boss khieu chien: byte con lai, byte toi da, byte n, [UTF id, UTF ten, short cap] */
    public static GuildExtResponse bossList(List<SoloBoss.Boss> list, int left, int max) {
        GuildExtResponse r = new GuildExtResponse((byte) 4);
        r.bosses = list; r.left = left; r.max = max;
        return r;
    }

    private int power, reqId;

    public static GuildExtResponse power(int reqId, String name, int power, String stats) {
        GuildExtResponse r = new GuildExtResponse((byte) 6);
        r.reqId = reqId; r.a = name; r.power = power; r.b = stats;
        return r;
    }

    private GuildExtResponse(byte kind) { this.kind = kind; }

    public static GuildExtResponse list(byte mode, List<Guild> guilds) {
        GuildExtResponse r = new GuildExtResponse((byte) 1);
        r.mode = mode; r.guilds = guilds;
        return r;
    }

    public static GuildExtResponse joined(String name, byte rank, int level) {
        GuildExtResponse r = new GuildExtResponse((byte) 2);
        r.a = name; r.rank = rank; r.level = (byte) level;
        return r;
    }

    public static GuildExtResponse info(String title, String text) {
        GuildExtResponse r = new GuildExtResponse((byte) 3);
        r.a = title; r.b = text;
        return r;
    }

    protected void write() throws IOException {
        yos.writeByte(kind);
        if (kind == 1) {
            yos.writeByte(mode);
            int n = Math.min(guilds.size(), 30);
            yos.writeByte(n);
            for (int i = 0; i < n; i++) {
                Guild g = guilds.get(i);
                yos.writeInt(g.getID());
                yos.writeUTF(g.getName() == null ? "" : g.getName());
                yos.writeByte(g.getGuildLevel());
                yos.writeShort(g.getMemberNumber());
                yos.writeShort(GuildExt.maxMembers(g));
                yos.writeUTF(g.getPresident() == null ? "" : g.getPresident().name);
                yos.writeByte(Math.min(127, GuildExt.onlineCount(g)));
                yos.writeShort(GuildWar.totalWins(g.getID()));
            }
        } else if (kind == 4) {
            yos.writeByte(Math.min(127, left));
            yos.writeByte(Math.min(127, max));
            int n = Math.min(bosses.size(), 20);
            yos.writeByte(n);
            for (int i = 0; i < n; i++) {
                SoloBoss.Boss b = bosses.get(i);
                yos.writeUTF(b.id);
                yos.writeUTF(b.name);
                yos.writeShort(b.level);
            }
        } else if (kind == 5) {
            yos.writeUTF(a);
            yos.writeUTF(b);
            int n = Math.min(menuOps.length, 20);
            yos.writeByte(n);
            for (int i = 0; i < n; i++) {
                yos.writeByte(menuOps[i]);
                yos.writeUTF(menuLabels[i]);
            }
        } else if (kind == 2) {
            yos.writeUTF(a);
            yos.writeByte(rank);
            yos.writeByte(level);
        } else if (kind == 6) {
            yos.writeInt(reqId);
            yos.writeUTF(a == null ? "" : a);
            yos.writeInt(power);
            yos.writeUTF(b == null ? "" : b);
        } else {
            yos.writeUTF(a);
            yos.writeUTF(b);
        }
    }

    public int getPriority() { return 0; }
}
