package javax.microedition.lcdui;public class Font{
public static final int STYLE_PLAIN=0,STYLE_BOLD=1,STYLE_ITALIC=2,STYLE_UNDERLINED=4,SIZE_SMALL=8,SIZE_MEDIUM=0,SIZE_LARGE=16,FACE_SYSTEM=0,FACE_MONOSPACE=32,FACE_PROPORTIONAL=64,FONT_STATIC_TEXT=0,FONT_INPUT_TEXT=1;
public static Font getDefaultFont(){return null;}public static Font getFont(int f,int s,int z){return null;}public static Font getFont(int s){return null;}
public int getStyle(){return 0;}public int getSize(){return 0;}public int getFace(){return 0;}public boolean isPlain(){return true;}public boolean isBold(){return true;}public boolean isItalic(){return true;}public boolean isUnderlined(){return true;}
public int getHeight(){return 0;}public int getBaselinePosition(){return 0;}public int charWidth(char c){return 0;}public int charsWidth(char[] c,int o,int l){return 0;}
public int stringWidth(String s){return 0;}public int substringWidth(String s,int o,int l){return 0;}}