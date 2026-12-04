package means;
import javax.microedition.lcdui.Image;
public class QSpritePng extends QSpriteRes {
	private Image m_png = null;
	public QSpritePng() {
		super.res_type = 1;
	}
	public static QSpritePng load(int poolType, String strPath) throws Exception {
		QSpritePng _spritePng = new QSpritePng();
		_spritePng.spriteId = strPath;
		_spritePng.spritePoolType = poolType;
		byte[] data = ImageManager.getResDataByteArray(strPath);
		try {
			if(data != null) {
				_spritePng.m_png = Image.createImage(data, 0, data.length);
				base.HdWorld.register(_spritePng.m_png, strPath);
			}
		} catch (Exception var5) {
		}
		return _spritePng.m_png == null ? null : _spritePng;
	}
	public Image getImage() {
		return this.m_png;
	}
}