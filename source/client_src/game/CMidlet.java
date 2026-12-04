package game;

import base.DCanvas;
import base.GameControl;
import base.Macro;
import javax.microedition.lcdui.Display;
import javax.microedition.midlet.MIDlet;
import javax.microedition.midlet.MIDletStateChangeException;

public class CMidlet extends MIDlet {

    private static CMidlet Mid;
    public static Display DisInstance;

    public CMidlet() {
        Mid = this;
    }

    public static CMidlet getInstance() {
        return Mid;
    }

    protected void startApp() throws MIDletStateChangeException {
        try {
            base.ScreenScaler.configure(getAppProperty("LT-Scale"), getAppProperty("LT-ScaleFilter"));
            base.HdWorld.configure(getAppProperty("LT-HD"));
            base.Prof.configure(getAppProperty("LT-Prof"));
            Macro.configureFont(getAppProperty("LT-Font"));
            base.Smooth.configure(getAppProperty("LT-Smooth"));
            String hs = getAppProperty("LT-HSpeed");
            if (hs != null && hs.trim().toLowerCase().equals("off")) model.ORPMe.hSpeedOn = false;
        } catch (Throwable t) {
            // giu mac dinh: auto + sharp
        }
        if (DisInstance == null) {
            this.initApp();
        }
        GameControl.getInstance().checkPlatform();
        String strEmuUrl = getInstance().getAppProperty("EMU_LANDURL");
        //String strEmuUrl = getInstance().getAppProperty("EMU_LANDURL");
        if (strEmuUrl != null && strEmuUrl.length() > 0) {
            Macro.URL_LAND = strEmuUrl;
        }
        if (!GameControl.blnIsRun) {
            DCanvas.getInstance().showNotify();
        }
    }

    private void initApp() {
        DisInstance = Display.getDisplay(this);
        GameControl.getInstance().startGame();
    }

    protected void pauseApp() {
        DCanvas.getInstance().hideNotify();
    }

    protected void showNotify() {
        GameControl.blnIsRun = true;
    }

    protected void hideNotify() {
        GameControl.blnIsRun = false;
    }

    protected void destroyApp(boolean arg0) throws MIDletStateChangeException {
        this.exitGame();
    }

    public void exitGame() {
        this.notifyDestroyed();
    }
}