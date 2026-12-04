/*
 * To change this template, choose Tools | Templates
 * and open the template in the editor.
 */
package pet;

import base.DCanvas;
import base.Macro;
import base.Param;
import common.DrawBase;
import common.IDefines;
import common.LayoutStyle;
import face.MenuUI;
import java.util.Hashtable;
import javax.microedition.lcdui.Graphics;
import means.ImageManager;
import model.ORPMe;
import model.PackageObject;

/**
 *
 * @author ThinkPad T450
 */
public class PetUI extends MenuUI {

    public void DrawPetBag(Graphics g) {
        short _h = (short) (Macro.SCREEN_HEIGHT - Macro.shtRectHeight - Macro.FONTHEIGHT * 2 - 2 - 12);
        short _y = (short) (Macro.SCREEN_HEIGHT - 3 - _h - 14);
        g.setColor(144472);
        g.fillRect(0, 0, Macro.SCREEN_WIDTH, Macro.SCREEN_HEIGHT);

    }
}
