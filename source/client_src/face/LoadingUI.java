package face;

import base.DCanvas;
import base.GameControl;
import base.Macro;
import base.Param;
import common.Common;
import common.DrawBase;
import game.CMidlet;
import javax.microedition.lcdui.Graphics;
import means.ImageManager;
import means.QSprite;
import means.StringManager;
import network.NetManager;
import common.IDefines;

public class LoadingUI implements UIbase {

    private static LoadingUI lu;
    private int intnum = 0;
    private int intSpeed = 0;
    private int intSpeedStep = 1;
    private byte bytFreamIndex;
    private int intLoadTime;
    private QSprite loadInstance;
    private QSprite eggInstance;
    private int eggAnimation;
    private String[] strTip;
    private int showWidth;
    private int shtWordMoveY;
    private int intTimer;
    int intAfterSpeed;

    public LoadingUI() {
        lu = this;
        this.init();
    }

    public void init() {
        CMidlet.DisInstance.setCurrent(DCanvas.getInstance());
        DCanvas.getInstance().setFullScreen(true);
        DCanvas.getInstance().setNetLoad(false);
        this.intnum = 0;
        this.intSpeed = 0;
        this.bytFreamIndex = 0;
        this.intLoadTime = 200;
        this.loadInstance = ImageManager.loadSpriteById(2, ImageManager.EncodespriteId("loading1", "loading1"), "loading1", "loading1", "ui");
        this.loadInstance.setAnimation(0);
        this.eggInstance = ImageManager.loadSpriteById(2, ImageManager.EncodespriteId("loading", "loading"), "loading", "loading", "ui");
        this.eggAnimation = 0;
        this.eggInstance.setAnimation(this.eggAnimation);
        if (Param.getInstance().Tip_Content != null) {
            String _tip = Param.getInstance().Tip_Content[Common.getRandom(0, Param.getInstance().Tip_Num)];
            this.showWidth = (short) (common.UiSkin.enabled() ? Math.min(Macro.SCREEN_WIDTH - 80, 700) : Macro.SCREEN_WIDTH - 40);
            this.strTip = StringManager.wenZi(_tip, this.showWidth);
            this.setWordMove();
        }
        if (DCanvas.getInstance().UDialog != null) {
            GameControl.getInstance().delUIbase(7);
        }
    }

    public void isThis(boolean _type) {
    }

    public static LoadingUI getInstance() {
        return lu;
    }

    private long openAt = System.currentTimeMillis();

    public void paint(Graphics g) {
        if (common.UiSkin.enabled()) {
            this.paintModern(g);
            return;
        }
        DrawBase.fillRect(0, 0, Macro.SCREEN_WIDTH, Macro.SCREEN_HEIGHT, 13866046);
        DrawBase.drawRect(0, 0, Macro.SCREEN_WIDTH, Macro.SCREEN_HEIGHT, 8612165);
        this.drawLoading(g);
        this.drawLoadegg(g);
    }

    /** Man cho vao game kieu moi: nen toi phu kin man, logo, thanh tien do bo tron, loi khuyen; mo dan tu den. */
    private void paintModern(Graphics g) {
        int fw = DCanvas.fullW > 0 ? DCanvas.fullW : Macro.SCREEN_WIDTH;
        int fh = DCanvas.fullH > 0 ? DCanvas.fullH : Macro.SCREEN_HEIGHT;
        int ox = -DCanvas.trX, oy = -DCanvas.trY;
        g.setClip(ox, oy, fw, fh);
        // nen gradient toi (xanh dem -> tim) phu ca vien man
        int steps = 24;
        for (int i = 0; i < steps; ++i) {
            int r = 0x10 + (0x2A - 0x10) * i / steps, gg = 0x14 + (0x12 - 0x14) * i / steps, b = 0x26 + (0x30 - 0x26) * i / steps;
            DrawBase.fillRect(ox, oy + fh * i / steps, fw, fh / steps + 2, (r << 16) | (gg << 8) | b);
        }
        int W = fw, H = fh;   // bo cuc theo ca khung man that, khong nhay khi kich thuoc logic doi
        int lw = Math.min(W * 2 / 5, 400), lh = lw * 571 / 1200;
        int ly = Math.max(4, H / 3 - lh / 2 - 10);
        if (!common.UiSkin.part("logo", ox + ((W - lw) >> 1), oy + ly, lw, lh)) {
            this.drawLoading(g);
        }
        // thanh tien do
        int bw = Math.min(W * 3 / 5, 560), bh = 14, bx = ox + ((W - bw) >> 1), by = oy + ly + lh + 30;
        int pct = Math.max(0, Math.min(100, this.intSpeed));
        common.UiSkin.glass(bx, by, bw, bh, 0x000000, 150);
        DrawBase.drawRoundRect(bx - 1, by - 1, bw + 1, bh + 1, bh, bh, 0x8A6A3A);
        int fwid = (bw - 4) * pct / 100;
        if (fwid > 0) {
            DrawBase.fillRoundRect(bx + 2, by + 2, fwid, bh - 4, bh - 4, bh - 4, 0xE0A93A);
            DrawBase.fillRect(bx + 4, by + 3, Math.max(0, fwid - 4), 2, 0xFFE08A);
        }
        long t = System.currentTimeMillis();
        String dots = ((t / 400) % 4 == 0) ? "" : ((t / 400) % 4 == 1) ? "." : ((t / 400) % 4 == 2) ? ".." : "...";
        common.UiSkin.centerText("Đang vào thế giới" + dots + "  " + pct + "%", ox, by + bh + 8, W, Macro.FONTHEIGHT, common.UiSkin.TEXT_GOLD);
        this.drawTipModern(ox, W, by + bh + 14 + Macro.FONTHEIGHT);
        // mo dan tu den trong 300ms dau (noi tiep man chon nhan vat, khong giat)
        long a = t - this.openAt;
        if (a < 300) {
            common.UiSkin.glass(ox, oy, fw, fh, 0x000000, (int) (255 - 255 * a / 300));
        }
        g.setClip(0, 0, Macro.SCREEN_WIDTH, Macro.SCREEN_HEIGHT);
    }

    private void drawTipModern(int x, int W, int y) {
        if (this.strTip == null) return;
        int n = Math.min(2, this.strTip.length);
        for (int i = 0; i < n; ++i) {
            common.UiSkin.centerText(this.strTip[i], x, y + i * Macro.FONTHEIGHT, W, Macro.FONTHEIGHT, common.UiSkin.TEXT_MUTED);
        }
    }

    private void drawLoading(Graphics g) {
        if (this.loadInstance != null) {
            this.loadInstance.drawAnimation(g, Macro.SCREEN_WIDTH / 2, Macro.SCREEN_HEIGHT / 2);
        }
    }

    private void updateLoading() {
        if (this.loadInstance != null) {
            this.loadInstance.update();
        }
        if (this.loadInstance != null) {
            ;
        }
    }

    private void drawLoadegg(Graphics g) {
        short sht_egg_rect_x = 20;
        short sht_egg_rect_y = (short) (Macro.SCREEN_HEIGHT / 3 * 2);
        short sht_egg_rect_w = (short) (Macro.SCREEN_WIDTH - 40);
        short sht_egg_rect_h = 20;
        short sht_egg_move_w = (short) ((sht_egg_rect_w - 10) * this.intSpeed / 100);
        if (sht_egg_move_w < 0) {
            sht_egg_move_w = 0;
        }
        DrawBase.drawRoundRect(sht_egg_rect_x, sht_egg_rect_y, sht_egg_rect_w, sht_egg_rect_h, 4, 4, 16777215);
        DrawBase.fillRoundRect(sht_egg_rect_x + 1, sht_egg_rect_y + 1, sht_egg_rect_w - 2, sht_egg_rect_h - 2, 4, 4, 8612165);
        DrawBase.drawRoundRect(sht_egg_rect_x + 1, sht_egg_rect_y + 1, sht_egg_rect_w - 2, sht_egg_rect_h - 2, 4, 4, 13866046);
        DrawBase.fillRect(sht_egg_rect_x + 2, sht_egg_rect_y + 2, sht_egg_move_w - 3, sht_egg_rect_h - 3, 1819385);
        DrawBase.drawLine(sht_egg_rect_x + 2, sht_egg_rect_y + 3, sht_egg_rect_x + sht_egg_move_w - 2, sht_egg_rect_y + 3, 5830653);
        DrawBase.drawLine(sht_egg_rect_x + 2, sht_egg_rect_y + sht_egg_rect_h - 2, sht_egg_rect_x + sht_egg_move_w - 2, sht_egg_rect_y + sht_egg_rect_h - 2, 556194);
        if (this.eggInstance != null) {
            this.eggInstance.drawAnimation(g, sht_egg_rect_x + sht_egg_move_w + 5, sht_egg_rect_y + 20);
        }
        this.drawTip();
    }

    private void updateLoadegg() {
        if (this.eggInstance != null) {
            this.eggInstance.update();
        }
    }

    public void logic(int _time) {
        this.updateLoading();
        this.updateLoadegg();
        if (this.intLoadTime > 0) {
            this.intLoadTime -= _time;
        } else {
            this.intLoadTime = 200;
            ++this.bytFreamIndex;
            if (this.bytFreamIndex > 3) {
                this.bytFreamIndex = 0;
            }
        }
        int intBeforSpeed = this.intSpeed;
        if (this.intSpeed < this.intnum) {
            int _speed = this.intSpeedStep;
            this.intSpeed += _speed;
            if (this.intSpeed > 100) {
                this.intSpeed = 100;
            }
        } else if (this.intSpeed >= 100) {
            GameControl.getInstance().delUIbase(6);
        }
        this.timeOutRetryConn();
        if (this.intTimer > 0) {
            this.intTimer -= _time;
        }
    }

    public void clean() {
        lu = null;
    }

    public void setSpeed(int _speed) {
        if (this.intnum < _speed) {
            this.intSpeed = this.intnum;
            this.intnum = _speed;
        }
    }

    public void timeOutRetryConn() {
        if (Macro.bytGameType != 1 && NetManager.getInstance().endStartTime == 0L) {
            long step = System.currentTimeMillis() - NetManager.getInstance().sendStartTime;
            if (NetManager.getInstance().blnTryReConn && step > 60000L) {
                NetManager.getInstance().blnTimeOut = true;
                NetManager.getInstance().autoReConnect();
            }
        }
    }

    public void setWordMove() {
        this.shtWordMoveY = 0;
        this.intTimer = Param.getInstance().Tip_time * 1000;
    }

    public void drawTip() {
        if (this.strTip != null) {
            int strTip_y = Macro.SCREEN_HEIGHT / 3 * 2 + 20 + Macro.SCREEN_HEIGHT / 20;
            int strTip_x = Macro.SCREEN_WIDTH >> 1;
            int showH = Macro.FONTHEIGHT << 1;
            DrawBase.setClip(0, 0, Macro.SCREEN_WIDTH, Macro.SCREEN_HEIGHT);
            DrawBase.setClip(0, strTip_y, Macro.SCREEN_WIDTH, Macro.FONTHEIGHT << 1);
            if (this.intTimer <= 0 && this.strTip.length * Macro.FONTHEIGHT > showH) {
                this.shtWordMoveY -= 2;
                if (this.shtWordMoveY < -(this.strTip.length * Macro.FONTHEIGHT)) {
                    this.shtWordMoveY = showH;
                }
            }
            for (int i = 0; i < this.strTip.length; ++i) {
                DrawBase.drawString(this.strTip[i], strTip_x, strTip_y + i * Macro.FONTHEIGHT + this.shtWordMoveY, 0, 17);
            }
            DrawBase.setClip(0, 0, Macro.SCREEN_WIDTH, Macro.SCREEN_HEIGHT);
        }
    }
}