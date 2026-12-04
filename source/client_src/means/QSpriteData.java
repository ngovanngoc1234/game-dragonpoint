package means;

import java.io.ByteArrayInputStream;
import java.io.DataInputStream;
import java.io.IOException;
import javax.microedition.lcdui.Image;

public class QSpriteData extends QSpriteRes {

    private static final int BUILD_ALL_ANIMATION = -1;
    private static final int BUILD_ALL_PALETTE = -1;
    private static final byte COLLISIONRECT_FLAG = 15;
    public short[] m_animationTable;
    public short[] m_frameTable;
    public short[] m_framePoolTable;
    public short[] m_framePoolTableIndex;
    public short[] m_imageClipPool;
    public short[] m_imageIndexTable;
    public int[] m_ellipseClipPool;
    public int[] m_lineClipPool;
    public int[] m_rectangleClipPool;
    public int[] m_roundedRectangleClipPool;
    public short[] m_collisionClipPool;
    public static final int NOALPHA = 0;
    public static final int ALPHA = 1;
    public static final int IMAGE_PACK = 0;
    public static final int MODULE_PACK = 1;
    public static final int HAS_ANIM = 1;
    public byte[][][] m_rawImageData;
    public byte[][][] m_imageAlphaData;
    public short[][][] m_imageSize;
    public byte[][][] m_palAlphaInfo;
    public int[][][] m_palData;
    private int[] rect = new int[4];
    private int m_hasAnim;
    public Image[][] m_moduleImages;

    public QSpriteData() {
        super.res_type = 2;
    }

    public static QSpriteData load(int poolType, String spriteDatId) throws Exception {
        QSpriteData spritedata = new QSpriteData();
        try {
            spritedata.spriteId = spriteDatId;
            spritedata.spritePoolType = poolType;
            spritedata.m_hasAnim = 1;
            byte[] data = ImageManager.getResDataByteArray(spriteDatId);
            if (data != null) {
                ByteArrayInputStream bais = new ByteArrayInputStream(data);
                DataInputStream dis = new DataInputStream(bais);
                if (spritedata.m_hasAnim == 1) {
                    spritedata.LoadAnimation(dis, spritedata);
                }
                dis = null;
                return spritedata;
            } else {
                return null;
            }
        } catch (Exception var7) {
            return null;
        }
    }

    private void LoadAnimation(DataInputStream dis, QSpriteData spritedata) {
        try {
            dis.readShort();
            String zzz = dis.readUTF();
            int animCount = dis.readByte();
            spritedata.m_animationTable = new short[animCount << 1];
            for (int i = 0; i < animCount; ++i) {
                spritedata.m_animationTable[2 * i] = dis.readShort();
                spritedata.m_animationTable[2 * i + 1] = dis.readShort();
            }
            DebugFrame.getInstance().logIn("=========name：" + zzz);
            DebugFrame.getInstance().logIn("=========animCount：" + animCount);
            DebugFrame.getInstance().logIn("=========m_animationTable：" + m_animationTable);
            int frameCount = dis.readShort();
            spritedata.m_frameTable = new short[frameCount * 4];
            for (int i = 0; i < frameCount; ++i) {
                spritedata.m_frameTable[4 * i] = dis.readShort();
                spritedata.m_frameTable[4 * i + 1] = dis.readByte();
                spritedata.m_frameTable[4 * i + 2] = dis.readShort();
                spritedata.m_frameTable[4 * i + 3] = dis.readShort();
            }
            int length = dis.readShort();
            spritedata.m_framePoolTable = new short[length];
            int frameCountInPool = dis.readShort();
            short index = 0;
            spritedata.m_framePoolTableIndex = new short[frameCountInPool << 1];
            for (int i = 0; i < frameCountInPool; ++i) {
                spritedata.m_framePoolTableIndex[2 * i] = index;
                short clipCount = dis.readShort();
                for (int j = 0; j < clipCount; ++j) {
                    spritedata.m_framePoolTable[index++] = dis.readShort();
                    spritedata.m_framePoolTable[index++] = dis.readShort();
                    spritedata.m_framePoolTable[index++] = dis.readShort();
                    spritedata.m_framePoolTable[index++] = dis.readByte();
                }
                spritedata.m_framePoolTableIndex[2 * i + 1] = (short) (index - 1);
            }
            int imagesClipCount = dis.readShort();
            int imageCount = dis.readByte();
            spritedata.m_imageClipPool = new short[imagesClipCount << 2];
            index = 0;
            spritedata.m_imageIndexTable = new short[imageCount];
            short clipCount = 0;
            short lineClipCount;
            int i;
            for (i = 0; i < imageCount; ++i) {
                spritedata.m_imageIndexTable[i] = clipCount;
                lineClipCount = dis.readShort();
                for (i = 0; i < lineClipCount; ++i) {
                    spritedata.m_imageClipPool[index++] = dis.readShort();
                    spritedata.m_imageClipPool[index++] = dis.readShort();
                    spritedata.m_imageClipPool[index++] = dis.readShort();
                    spritedata.m_imageClipPool[index++] = dis.readShort();
                }
                clipCount += lineClipCount;
            }
            int ellipseClipCount = dis.readShort();
            spritedata.m_ellipseClipPool = new int[ellipseClipCount * 5];
            for (i = 0; i < ellipseClipCount; ++i) {
                spritedata.m_ellipseClipPool[5 * i] = dis.readShort();
                spritedata.m_ellipseClipPool[5 * i + 1] = dis.readShort();
                spritedata.m_ellipseClipPool[5 * i + 2] = dis.readShort();
                spritedata.m_ellipseClipPool[5 * i + 3] = dis.readShort();
                spritedata.m_ellipseClipPool[5 * i + 4] = dis.readInt();
            }
            lineClipCount = dis.readShort();
            spritedata.m_lineClipPool = new int[lineClipCount * 3];
            for (i = 0; i < lineClipCount; ++i) {
                spritedata.m_lineClipPool[3 * i] = dis.readShort();
                spritedata.m_lineClipPool[3 * i + 1] = dis.readShort();
                spritedata.m_lineClipPool[3 * i + 2] = dis.readInt();
            }
            int rectangleClipCount = dis.readShort();
            spritedata.m_rectangleClipPool = new int[rectangleClipCount * 3];
            for (i = 0; i < rectangleClipCount; ++i) {
                spritedata.m_rectangleClipPool[3 * i] = dis.readShort();
                spritedata.m_rectangleClipPool[3 * i + 1] = dis.readShort();
                spritedata.m_rectangleClipPool[3 * i + 2] = dis.readInt();
            }
            int roundedRectangleClipCount = dis.readShort();
            spritedata.m_roundedRectangleClipPool = new int[roundedRectangleClipCount * 5];
            for (i = 0; i < roundedRectangleClipCount; ++i) {
                spritedata.m_roundedRectangleClipPool[5 * i] = dis.readShort();
                spritedata.m_roundedRectangleClipPool[5 * i + 1] = dis.readShort();
                spritedata.m_roundedRectangleClipPool[5 * i + 2] = dis.readShort();
                spritedata.m_roundedRectangleClipPool[5 * i + 3] = dis.readShort();
                spritedata.m_roundedRectangleClipPool[5 * i + 4] = dis.readInt();
            }
            int collisionClipPoolCount = dis.readShort();
            spritedata.m_collisionClipPool = new short[collisionClipPoolCount << 1];
            for (i = 0; i < collisionClipPoolCount; ++i) {
                spritedata.m_collisionClipPool[2 * i] = dis.readShort();
                spritedata.m_collisionClipPool[2 * i + 1] = dis.readShort();
            }
        } catch (IOException var17) {
        }
    }

    public int[] getCollisionRect(int iIndex, int m_framePoolPointer) {
        int count = -1;
        int startIndex = this.m_framePoolTableIndex[m_framePoolPointer << 1];
        short endIndex = this.m_framePoolTableIndex[(m_framePoolPointer << 1) + 1];
        while (startIndex < endIndex) {
            int clipIndex = this.m_framePoolTable[startIndex++];
            int x = this.m_framePoolTable[startIndex++];
            int y = this.m_framePoolTable[startIndex++];
            if ((byte) this.m_framePoolTable[startIndex++] == 15) {
                ++count;
                if (count == iIndex) {
                    clipIndex = clipIndex << 1;
                    this.rect[2] = this.m_collisionClipPool[clipIndex];
                    this.rect[3] = this.m_collisionClipPool[clipIndex + 1];
                    byte spriteFlip = 0;
                    if (spriteFlip == 1) {
                        x = -x - this.rect[2];
                    } else if (spriteFlip == 2) {
                        y = -y - this.rect[3];
                    }
                    this.rect[0] = x;
                    this.rect[1] = y;
                    return this.rect;
                }
            }
        }
        return null;
    }

    public int getNumberOfCollisionRect(int m_framePoolPointer) {
        int count = 0;
        int startIndex = this.m_framePoolTableIndex[m_framePoolPointer << 1];
        short endIndex = this.m_framePoolTableIndex[(m_framePoolPointer << 1) + 1];
        while (startIndex < endIndex) {
            startIndex += 3;
            if ((byte) this.m_framePoolTable[startIndex++] == 15) {
                ++count;
            }
        }
        return count;
    }

    public boolean hasAnimation() {
        return this.m_hasAnim == 1;
    }
}