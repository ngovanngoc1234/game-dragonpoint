package means;

import javax.microedition.lcdui.Graphics;
import javax.microedition.lcdui.Image;
import model.ResPoolFactory;

public class QSprite {

  public static final byte ORIENTATION_NONE = 0;
  public static final byte ORIENTATION_FLIP_V = 1;
  public static final byte ORIENTATION_FLIP_H = 2;
  public static final byte ORIENTATION_FLIP_BOTH_H_V = 3;
  public String spriteId = "";
  public String spriteAnuId = "";
  public String spritePngId = "";
  public String spritePathId = "";
  public int spritePoolType = -1;
  private int m_currAnim = -1;
  private int m_currFrame;
  private int m_frameCount;
  private int m_loopOffset = -1;
  private int m_delayCount;
  private int m_framePoolPointer;
  private static final byte ELLIPSE_FLAG_NONE = 1;
  private static final byte ELLIPSE_FLAG_FILLED = 3;
  private static final byte LINE_FLAG = 5;
  private static final byte RECTANGLE_FLAG_NONE = 7;
  private static final byte RECTANGLE_FLAG_FILLED = 9;
  private static final byte ROUNDEDRECTANGLE_FLAG_NONE = 11;
  private static final byte ROUNDEDRECTANGLE_FLAG_FILLED = 13;
  public static int QS_VERSION_COMMON = 1;
  public static int QS_VERSION_SPLIT_PNG = 2;
  public static final byte ROLE_PARTS_ANIMATION_LOOP_NONE = 0;
  public static final byte ROLE_PARTS_ANIMATION_LOOP_ONCE = 1;
  public static final byte ROLE_PARTS_ANIMATION_LOOP_FOREVER = -1;
  public static final long ROLE_PARTS_ANIMATION_DELAY_ZERO = 0L;
  public static int QS_FLAG;
  private QSpriteData m_data;
  private Image m_img;
  private int m_sprite_XOff;
  private int m_sprite_YOff;
  private byte m_spriteFlip;
  private boolean m_isPlaying = false;
  private boolean m_isStarted = false;
  private boolean m_isEnd = false;

  static {
    QS_FLAG = QS_VERSION_SPLIT_PNG;
  }

  public QSprite(String spriteId, String anuId, String pngId, String path, int poolType) {
    this.spriteId = spriteId;
    this.spriteAnuId = anuId;
    this.spritePngId = pngId;
    this.spritePathId = path;
    this.spritePoolType = poolType;
    this.m_data = this.getData();
    this.m_img = this.getPng();
  }

  public void freeImageData() {
    if (this.m_data != null) {
      this.m_data.m_rawImageData = null;
      this.m_data.m_imageAlphaData = null;
      this.m_data.m_imageSize = null;
      this.m_data.m_palAlphaInfo = null;
      this.m_data.m_palData = null;
    }
  }

  public void freeData() {
    System.gc();
  }

  public QSpriteData getData() {
    return getData(this.spritePoolType, this.spriteAnuId);
  }

  public static QSpriteData getData(int poolType, String resPath) {
    QSpriteData data = (QSpriteData) ResPoolFactory.getInstance().getRes(poolType, resPath);
    if (data == null && ImageManager.getInstance().isResNeedReLoad(resPath)) {
      ImageManager.loadSpriteDataById(poolType, resPath);
      data = (QSpriteData) ResPoolFactory.getInstance().getRes(poolType, resPath);
    }
    return data;
  }

  public Image getPng() {
    return getPng(this.spritePoolType, this.spritePngId);
  }

  public static Image getPng(int poolType, String resPath) {
    Image img = null;
    QSpritePng spritePng = (QSpritePng) ResPoolFactory.getInstance().getRes(poolType, resPath);
    if (spritePng == null && ImageManager.getInstance().isResNeedReLoad(resPath)) {
      ImageManager.loadSpritePngById(poolType, resPath);
      spritePng = (QSpritePng) ResPoolFactory.getInstance().getRes(poolType, resPath);
    }
    if (spritePng != null) {
      img = spritePng.getImage();
    }
    return img;
  }

  public boolean setQSpriteData(String anuId, String pngId, String path, int poolType) {
    boolean isSuccess = false;
    QSpriteData data = getData(poolType, anuId);
    Image img = getPng(poolType, pngId);
    if (data != null && img != null) {
      this.spriteAnuId = anuId;
      this.spritePngId = pngId;
      this.spritePathId = path;
      this.spritePoolType = poolType;
      isSuccess = true;
    }
    return isSuccess;
  }

  public void setAnimation(int iId) {
    this.m_currAnim = iId;
    this.m_currFrame = 0;
    this.m_delayCount = 0;
    this.notifyStartOfAnimation();
  }

  public Image getImage(int imageIndex, int palIndex) {
    return this.m_data != null ? this.m_data.m_moduleImages[imageIndex][palIndex] : null;
  }

  public int getAnimation() {
    return this.m_currAnim;
  }

  public int getFrameCount() {
    int m_frameCount = 0;
    if (this.m_currAnim >= 0 && this.m_data != null) {
      int pos = this.m_currAnim << 1;
      if (pos + 1 < this.m_data.m_animationTable.length) {
        m_frameCount = this.m_data.m_animationTable[pos + 1] - this.m_data.m_animationTable[pos] + 1;
      }
    }
    return m_frameCount;
  }

  public int getCurrentFrame() {
    return this.m_currFrame;
  }

  public void setFrame(int iFrame) {
    if (this.m_data != null) {
      this.m_currFrame = iFrame;
      this.m_delayCount = 0;
      int frameIndex = this.m_data.m_animationTable[this.m_currAnim << 1] + iFrame;
      this.m_framePoolPointer = this.m_data.m_frameTable[frameIndex << 2];
    }
  }

  public void setLoopOffset(int iOffset) {
    this.m_loopOffset = iOffset;
  }

  public int getLoopOffset() {
    return this.m_loopOffset;
  }

  public int getAnimationCount() {
    return this.m_data != null ? this.m_data.m_animationTable.length >>> 1 : 0;
  }

  public int getNumberOfCollisionRect() {
    return this.m_data != null ? this.m_data.getNumberOfCollisionRect(this.m_framePoolPointer) : -1;
  }

  public void update() {
    this.m_data = this.getData();
    this.m_img = this.getPng();
    if (this.m_data != null && this.m_img != null && this.m_data.m_animationTable != null) {
      if (this.m_isStarted) {
        try {
          int idx = this.m_currAnim << 1;
          if (idx < 0 || idx >= this.m_data.m_animationTable.length) {
            return;
          }
          int frameIndex = this.m_data.m_animationTable[idx] + this.m_currFrame;
          if (this.m_delayCount < this.m_data.m_frameTable[(frameIndex << 2) + 1]) {++this.m_delayCount;
            return;
          }
          int pos = this.m_currAnim << 1;
          if (pos + 1 < this.m_data.m_animationTable.length) {
            this.m_frameCount = this.m_data.m_animationTable[pos + 1] - this.m_data.m_animationTable[pos] + 1;
          }
          if (this.m_currFrame >= this.m_frameCount - 1) {
            if (this.m_loopOffset == 0) {
              this.notifyEndOfAnimation();
              return;
            }
            if (this.m_loopOffset == -1) {
              this.m_currFrame = -1;
            } else if (this.m_loopOffset >= 1) {--this.m_loopOffset;
              this.m_currFrame = -1;
            }
          }
          this.setFrame(this.m_currFrame + 1);
          frameIndex = this.m_data.m_animationTable[this.m_currAnim << 1] + this.m_currFrame;
          short var10000 = this.m_data.m_frameTable[(frameIndex << 2) + 2];
          var10000 = this.m_data.m_frameTable[(frameIndex << 2) + 3]; ++this.m_delayCount;
        } catch(Exception var6) {
          var6.printStackTrace();
        }
      }
    }
  }

  /** Tam khung hinh dang chieu {cx, cy} (cung he toa do voi xoff/yoff = 0), null neu khong co anh. */
  public int[] frameCenter() {
    try {
      if (this.m_data == null || this.m_data.m_animationTable == null) return null;
      int idx = this.m_currAnim << 1;
      if (idx < 0 || idx >= this.m_data.m_animationTable.length - 1) return null;
      int fp = this.m_data.m_frameTable[(this.m_data.m_animationTable[idx] + this.m_currFrame) << 2];
      int s = this.m_data.m_framePoolTableIndex[fp << 1], e = this.m_data.m_framePoolTableIndex[(fp << 1) + 1];
      int x0 = Integer.MAX_VALUE, y0 = Integer.MAX_VALUE, x1 = Integer.MIN_VALUE, y1 = Integer.MIN_VALUE;
      for (; s < e; s += 4) {
        int clip = this.m_data.m_framePoolTable[s], x = this.m_data.m_framePoolTable[s + 1], y = this.m_data.m_framePoolTable[s + 2];
        if ((this.m_data.m_framePoolTable[s + 3] & 1) != 0) continue;
        int w = this.m_data.m_imageClipPool[clip * 4 + 2], h = this.m_data.m_imageClipPool[clip * 4 + 3];
        x0 = Math.min(x0, x); y0 = Math.min(y0, y); x1 = Math.max(x1, x + w); y1 = Math.max(y1, y + h);
      }
      if (x0 > x1) return null;
      return new int[] { (x0 + x1) >> 1, (y0 + y1) >> 1 };
    } catch (Exception ex) {
      return null;
    }
  }

  public void drawAnimation(Graphics iG, int xoff, int yoff) {
    this.drawAnimationFrame(iG, this.m_currAnim, this.m_currFrame, xoff, yoff);
  }

  public void drawAnimationFrame(Graphics iG, int animationIndex, int frameIndex, int xoff, int yoff) {
    if (this.m_data != null && this.m_data.m_animationTable != null) {
      int idx = animationIndex << 1;
      if (idx >= this.m_data.m_animationTable.length - 1 || idx < 0) {
        return;
      }
      int animationFrameIndex = this.m_data.m_animationTable[idx] + frameIndex;
      int m_framePoolPointer = this.m_data.m_frameTable[animationFrameIndex << 2];
      int startModuleIndex = this.m_data.m_framePoolTableIndex[m_framePoolPointer << 1];
      for (short endModuleIndex = this.m_data.m_framePoolTableIndex[(m_framePoolPointer << 1) + 1]; startModuleIndex < endModuleIndex; startModuleIndex += 4) {
        this.drawModule(iG, startModuleIndex, xoff, yoff);
      }
    }
  }

  public void drawModule(Graphics iG, int moduleIndex, int xoff, int yoff) {
    if (this.m_data != null) {
      int clipX = iG.getClipX();
      int clipY = iG.getClipY();
      int clipW = iG.getClipWidth();
      int clipH = iG.getClipHeight();
      int clipIndex = this.m_data.m_framePoolTable[moduleIndex++];
      int x = this.m_data.m_framePoolTable[moduleIndex++];
      int y = this.m_data.m_framePoolTable[moduleIndex++];
      byte flag = (byte) this.m_data.m_framePoolTable[moduleIndex++];
      this.drawClip(iG, x + xoff, y + yoff, clipIndex, flag);
      iG.setClip(clipX, clipY, clipW, clipH);
    }
  }

  public void drawImage(Graphics iG, int iImageIndex, int iX, int iY, int iAnchor) {
    if (this.m_data != null) {
      iG.drawImage(this.m_data.m_moduleImages[iImageIndex][0], iX, iY, iAnchor);
    }
  }

  public void drawFrame(Graphics iG, int xoff, int yoff) {
    if (this.m_data != null) {
      int startIndex = this.m_data.m_framePoolTableIndex[this.m_framePoolPointer << 1];
      int endIndex = this.m_data.m_framePoolTableIndex[(this.m_framePoolPointer << 1) + 1];
      int clipX = iG.getClipX();
      int clipY = iG.getClipY();
      int clipW = iG.getClipWidth();
      int clipH = iG.getClipHeight();
      while (startIndex < endIndex) {
        int clipIndex = this.m_data.m_framePoolTable[startIndex++];
        int x = this.m_data.m_framePoolTable[startIndex++];
        int y = this.m_data.m_framePoolTable[startIndex++];
        byte flag = (byte) this.m_data.m_framePoolTable[startIndex++];
        this.drawClip(iG, x + xoff, y + yoff, clipIndex, flag);
        iG.setClip(clipX, clipY, clipW, clipH);
      }
    }
  }

  protected void drawClip(Graphics iG, int iX, int iY, int iClipIndex, byte iFlag) {
    if (this.m_data != null) {
      if ((iFlag & 1) == 0) {
        byte flip = (byte)(iFlag & 7);
        flip = (byte)(flip >> 1);
        if (flip == 2) {
          flip = 1;
        } else if (flip == 1) {
          flip = 2;
        }
        this.drawImageClip(iG, iX, iY, iClipIndex, flip);
      } else {
        int index;
        if (iFlag != 1 && iFlag != 3) {
          if (iFlag == 5) {
            index = iClipIndex * 3;
            this.drawLineClip(iG, iX, iY, this.m_data.m_lineClipPool[index], this.m_data.m_lineClipPool[index + 1], this.m_data.m_lineClipPool[index + 2]);
          } else if (iFlag != 7 && iFlag != 9) {
            if (iFlag == 11 || iFlag == 13) {
              index = iClipIndex * 5;
              this.drawRoundedRectangleClip(iG, iX, iY, this.m_data.m_roundedRectangleClipPool[index], this.m_data.m_roundedRectangleClipPool[index + 1], this.m_data.m_roundedRectangleClipPool[index + 2], this.m_data.m_roundedRectangleClipPool[index + 3], this.m_data.m_roundedRectangleClipPool[index + 4], iFlag == 13);
            }
          } else {
            index = iClipIndex * 3;
            this.drawRectangleClip(iG, iX, iY, this.m_data.m_rectangleClipPool[index], this.m_data.m_rectangleClipPool[index + 1], this.m_data.m_rectangleClipPool[index + 2], iFlag == 9);
          }
        } else {
          index = iClipIndex * 5;
          this.drawEllipseClip(iG, iX, iY, this.m_data.m_ellipseClipPool[index], this.m_data.m_ellipseClipPool[index + 1], this.m_data.m_ellipseClipPool[index + 2], this.m_data.m_ellipseClipPool[index + 3], this.m_data.m_ellipseClipPool[index + 4], iFlag == 3);
        }
      }
    }
  }

  protected void drawImageClip(Graphics iG, int iX, int iY, int iClipIndex, byte iFlip) {
    if (this.m_data != null && this.m_img != null) {
      int index = iClipIndex * 4;
      int clipX = this.m_data.m_imageClipPool[index++];
      int clipY = this.m_data.m_imageClipPool[index++];
      int clipW = this.m_data.m_imageClipPool[index++];
      int clipH = this.m_data.m_imageClipPool[index++];
      byte spriteFlip = this.getSpriteFlip();
      if (iFlip == spriteFlip) {
        iFlip = 0;
      } else if (iFlip != 0 && spriteFlip != 0) {
        iFlip ^= spriteFlip;
      } else {
        iFlip += spriteFlip;
      }
      int xPos = iX + this.getSpriteDrawX();
      int yPos = iY + this.getSpriteDrawY();
      if (base.HdWorld.active) {
        // ve module bang anh HD o do phan giai that
        if (clipX + clipW <= this.m_img.getWidth() && clipY + clipH <= this.m_img.getHeight()) {
          base.HdWorld.drawRegion(iG, this.m_img, clipX, clipY, clipW, clipH, iFlip, xPos, yPos, 0);
        }
        return;
      }
      iG.clipRect(xPos, yPos, clipW, clipH);
      if (iFlip == 0) {
        iG.drawImage(this.m_img, xPos - clipX, yPos - clipY, 0);
      } else if (clipX + clipW <= this.m_img.getWidth() && clipY + clipH <= this.m_img.getHeight()) {
        iG.drawRegion(this.m_img, clipX, clipY, clipW, clipH, iFlip, xPos, yPos, 0);
      }
      if (base.HdWorld.capturing() && clipX + clipW <= this.m_img.getWidth() && clipY + clipH <= this.m_img.getHeight()) {
        // nhan vat / hieu ung trong menu: ghi lai de thay bang anh HD
        base.HdWorld.recordRegion(iG, this.m_img, clipX, clipY, clipW, clipH, iFlip, xPos, yPos);
      }
    }
  }

  protected void drawEllipseClip(Graphics iG, int iX, int iY, int iWidth, int iHeight, int iStartAngle, int iEndAngle, int iColor, boolean iIsFilled) {
    byte spriteFlip = this.getSpriteFlip();
    if (spriteFlip == 1) {
      iX = -iX - iWidth;
    } else if (spriteFlip == 2) {
      iY = -iY - iHeight;
    }
    int xPos = iX + this.getSpriteDrawX();
    int yPos = iY + this.getSpriteDrawY();
    iG.setColor(iColor);
    if (iIsFilled) {
      iG.fillArc(xPos, yPos, iWidth, iHeight, iStartAngle, iEndAngle);
    } else {
      iG.drawArc(xPos, yPos, iWidth, iHeight, iStartAngle, iEndAngle);
    }
  }

  protected void drawLineClip(Graphics iG, int iX1, int iY1, int iX2, int iY2, int iColor) {
    byte spriteFlip = this.getSpriteFlip();
    if (spriteFlip == 1) {
      iX1 = -iX1;
      iX2 = -iX2;
    } else if (spriteFlip == 2) {
      iY1 = -iY1;
      iY2 = -iY2;
    }
    int xPos1 = iX1 + this.getSpriteDrawX();
    int xPos2 = iX2 + this.getSpriteDrawX();
    int yPos1 = iY1 + this.getSpriteDrawY();
    int yPos2 = iY2 + this.getSpriteDrawY();
    iG.setColor(iColor);
    iG.drawLine(xPos1, yPos1, xPos2, yPos2);
  }

  protected void drawRectangleClip(Graphics iG, int iX, int iY, int iWidth, int iHeight, int iColor, boolean iIsFilled) {
    iG.setColor(iColor);
    byte spriteFlip = this.getSpriteFlip();
    if (spriteFlip == 1) {
      iX = -iX - iWidth;
    } else if (spriteFlip == 2) {
      iY = -iY - iHeight;
    }
    int xPos = iX + this.getSpriteDrawX();
    int yPos = iY + this.getSpriteDrawY();
    if (iIsFilled) {
      iG.fillRect(xPos, yPos, iWidth, iHeight);
    } else {
      iG.drawRect(xPos, yPos, iWidth, iHeight);
    }
  }

  protected void drawRoundedRectangleClip(Graphics iG, int iX, int iY, int iWidth, int iHeight, int iArcWidth, int iArcHeight, int iColor, boolean iIsFilled) {
    byte spriteFlip = this.getSpriteFlip();
    if (spriteFlip == 1) {
      iX = -iX - iWidth;
    } else if (spriteFlip == 2) {
      iY = -iY - iHeight;
    }
    int xPos = iX + this.getSpriteDrawX();
    int yPos = iY + this.getSpriteDrawY();
    iG.setColor(iColor);
    if (iIsFilled) {
      iG.fillRoundRect(xPos, yPos, iWidth, iHeight, iArcWidth, iArcHeight);
    } else {
      iG.drawRoundRect(xPos, yPos, iWidth, iHeight, iArcWidth, iArcHeight);
    }
  }

  public int[] getCollisionRect(int iIndex) {
    return this.m_data != null ? this.m_data.getCollisionRect(iIndex, this.m_framePoolPointer) : null;
  }

  public void setSpriteId(String spriteId) {
    this.spriteId = spriteId;
  }

  public void setSpriteXOff(int iX) {
    this.m_sprite_XOff = iX;
  }

  public void setSpriteYOff(int iY) {
    this.m_sprite_YOff = iY;
  }

  public void setSpriteOff(int xoff, int yoff) {
    this.setSpriteXOff(xoff);
    this.setSpriteYOff(yoff);
  }

  public void notifyStartOfAnimation() {
    this.m_isStarted = true;
    this.m_isPlaying = true;
    this.m_isEnd = false;
    if (this.m_loopOffset >= 1) {--this.m_loopOffset;
    } else if (this.m_loopOffset < -1) {
      DebugFrame.getInstance().logIn("Error! QSprite loop 数量小于1 或不等于-1");
    }
  }

  public void notifyEndOfAnimation() {
    this.m_isEnd = true;
    this.m_isPlaying = false;
    this.m_isStarted = false;
  }

  public boolean isPlaying() {
    return this.m_isStarted && this.m_isPlaying && !this.m_isEnd;
  }

  public boolean isPlayDone() {
    return ! this.m_isStarted && !this.m_isPlaying && this.m_isEnd;
  }

  private void setSpriteFlip(byte iFlip) {
    this.m_spriteFlip = iFlip;
  }

  public byte getSpriteFlip() {
    return this.m_spriteFlip;
  }

  public int getSpriteDrawX() {
    return this.m_sprite_XOff;
  }

  public int getSpriteDrawY() {
    return this.m_sprite_YOff;
  }

  public void updateSpritePositionBy(int iXInc, int iYInc) {
    this.m_sprite_XOff += iXInc;
    this.m_sprite_YOff += iYInc;
  }
}