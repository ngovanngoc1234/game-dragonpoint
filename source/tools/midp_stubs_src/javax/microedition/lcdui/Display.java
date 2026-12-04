package javax.microedition.lcdui;public class Display{
public static Display getDisplay(javax.microedition.midlet.MIDlet m){return null;}
public Displayable getCurrent(){return null;}public void setCurrent(Displayable d){}public void setCurrent(Alert a,Displayable d){}public void setCurrentItem(Item i){}
public boolean isColor(){return true;}public int numColors(){return 0;}public int numAlphaLevels(){return 0;}public void callSerially(Runnable r){}public boolean vibrate(int d){return true;}public boolean flashBacklight(int d){return true;}}