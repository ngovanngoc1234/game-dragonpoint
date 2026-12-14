package common;

import base.DCanvas;
import javax.microedition.lcdui.Graphics;

public class Spoolr {

  public boolean blnSpoolr;
  public short shtSpoolrX;
  public short shtSpoolrSY;
  public short shtSpoolrEY;
  public short shtSpoolrTH;
  public short shtSpoolrBH;
  public short shtSpoolrBY;
  public byte bytSpoolrFlash;
  public byte arrowhead_width = 15;
  public byte arrowhead_height = 10;

  public void setOptionSpoolr(Graphics g, int _x, int _startY, int _endY, int _maxh, int _length, int _move, boolean _type) {
    if (_maxh >= _length) {
      this.blnSpoolr = false;
    } else {
      this.blnSpoolr = true;
      this.shtSpoolrX = (short) _x;
      this.shtSpoolrSY = (short) _startY;
      this.shtSpoolrEY = (short) _endY;
      this.shtSpoolrTH = (short)(_endY - _startY - 20);
      short _blockH = (short)(this.shtSpoolrTH * _maxh / _length);
      short _tempH = (short)(this.shtSpoolrTH - _blockH);
      short _Y = (short)((_length - 1) * _tempH / _length);
      this.shtSpoolrBH = (short)(this.shtSpoolrTH - _Y - 1);
      this.shtSpoolrBY = (short)(_move * _tempH / _length);
      this.drawScrollFrame((short) _x, (short) _startY, (short) _endY, this.shtSpoolrBH, this.shtSpoolrBY);
    }
  }

  private void drawScrollFrame(short _startDrawX, short _startDrawY, short _endDrawY, short _blockH, short _blockY) {
    if (common.UiSkin.enabled()) return;   // APK cam ung: keo de cuon, khong ve thanh cuon mui ten
    byte arrowhead_width = ScrollText.arrowhead_width;
    byte arrowhead_height = ScrollText.arrowhead_height;
    int height = _endDrawY - _startDrawY;
    int StartY = _startDrawY - 2;
    ScrollText.arrowhead.drawAnimationFrame(DCanvas.gameG, 0, 0, _startDrawX, StartY + (arrowhead_height >> 1) + arrowhead_height);
    ScrollText.arrowhead.drawAnimationFrame(DCanvas.gameG, 0, 1, _startDrawX, StartY + height - arrowhead_height);
    DrawBase.drawBox(_startDrawX - (arrowhead_width - 4 >> 1) - 1, StartY + (arrowhead_height >> 1) + arrowhead_height, arrowhead_width - 2, height - (arrowhead_height >> 1) - (arrowhead_height << 1), new int[] {
      144472,
      1066859,
      1670071
    },
    true);
    DrawBase.drawBox(_startDrawX - (arrowhead_width - 4 >> 1), StartY + 6 + _blockY + arrowhead_height, arrowhead_width - 4, _blockH - (arrowhead_height << 1) + arrowhead_width, new int[] {
      1066859,
      1670071,
      3577037
    },
    true);
  }
}