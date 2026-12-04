package face;
import javax.microedition.lcdui.Graphics;
public interface UIbase {
	void init();
	void isThis(boolean var1);
	void paint(Graphics var1);
	void logic(int var1);
	void clean();
}