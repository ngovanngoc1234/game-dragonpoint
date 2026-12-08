package javax.microedition.lcdui;public class Graphics{
public static final int HCENTER=1,VCENTER=2,LEFT=4,RIGHT=8,TOP=16,BOTTOM=32,BASELINE=64,SOLID=0,DOTTED=1;
public void translate(int x,int y){}public int getTranslateX(){return 0;}public int getTranslateY(){return 0;}
public int getColor(){return 0;}public int getRedComponent(){return 0;}public int getGreenComponent(){return 0;}public int getBlueComponent(){return 0;}public int getGrayScale(){return 0;}
public void setColor(int r,int g,int b){}public void setColor(int rgb){}public void setGrayScale(int v){}
public Font getFont(){return null;}public void setStrokeStyle(int s){}public int getStrokeStyle(){return 0;}public void setFont(Font f){}
public int getClipX(){return 0;}public int getClipY(){return 0;}public int getClipWidth(){return 0;}public int getClipHeight(){return 0;}
public void clipRect(int x,int y,int w,int h){}public void setClip(int x,int y,int w,int h){}
public void drawLine(int a,int b,int c,int d){}public void fillRect(int x,int y,int w,int h){}public void drawRect(int x,int y,int w,int h){}
public void drawRoundRect(int x,int y,int w,int h,int a,int b){}public void fillRoundRect(int x,int y,int w,int h,int a,int b){}
public void fillArc(int x,int y,int w,int h,int a,int b){}public void drawArc(int x,int y,int w,int h,int a,int b){}
public void fillTriangle(int a,int b,int c,int d,int e,int f){}
public void drawString(String s,int x,int y,int a){}public void drawSubstring(String s,int o,int l,int x,int y,int a){}
public void drawChar(char c,int x,int y,int a){}public void drawChars(char[] d,int o,int l,int x,int y,int a){}
public void drawImage(Image i,int x,int y,int a){}
public void drawRegion(Image i,int xs,int ys,int w,int h,int t,int xd,int yd,int a){}
public void copyArea(int xs,int ys,int w,int h,int xd,int yd,int a){}
public void drawRGB(int[] d,int o,int s,int x,int y,int w,int h,boolean al){}
// Chi co tren client HD / di dong (bo theme); may J2ME that khong co -> UiSkin bat loi va ve kieu khac.
public boolean part(String n,int x,int y,int w,int h){return false;}
public int themeColor(String k,int d){return d;}
}
