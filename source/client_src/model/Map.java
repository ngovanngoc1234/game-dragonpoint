package model;

import base.DCanvas;
import base.Macro;
import base.Param;
import common.Common;
import common.DrawBase;
import common.DrawCarmck;
import java.util.Enumeration;
import java.util.Hashtable;
import java.util.Random;
import java.util.Vector;
import javax.microedition.lcdui.Graphics;
import javax.microedition.lcdui.Image;
import means.DebugFrame;
import means.ImageManager;
import means.QSprite;
import means.StringManager;

public class Map {

  private static Map map;
  public byte bytIsCity = 0;
  public short shtAreaMapId;
  public short shtSmallMapId;
  public Image imgSmallMap;
  public QSprite imgAreaMap;
  public boolean blnAreaMapExist;
  public short imgAreaMapPngId;
  public short imgAreaMapAnuId;
  public QSprite imgWorldMap;
  public boolean blnWorldMapExist;
  public short imgWorldMapPngId;
  public short imgWorldMapAnuId;
  public short[][] shtsAreaMapPlaceXY;
  public short[][] shtsAreaMapPlaceBornXY;
  public short[] shtsAreaMapflag;
  public String[] strsAreaMapPlaceName;
  public String strAreaMapName;
  public short[][] shtsWorldMapPlaceXY;
  public short[] shtsWorldMapflag;
  public String[] strsWorldMapPlaceName;
  public String strWorldMapName;
  public Image[] imgWorldMapArrow;
  public short shtMapId;
  public byte bytMapClanType;
  public byte bytCurAreaMapClanType;
  public int intMapTransferNpcId;
  public String strName;
  public byte bytPk;
  public byte bytBornX;
  public byte bytBornY;
  public Image imgMaterial;
  public short[] shtBuildingId;
  public Image[] imgBuilding;
  public Image defaultBuilding;
  public short defaultBuildingHeight = 0;
  public short defaultBuildingWidth = 0;
  public short shtDefaultBuildingId = 176;
  private boolean blnDrawFloat;
  public short[][] shtsBuildingWH;
  private QSprite sprOutJump;
  public Image imgCarry;
  public Image imgMap;
  public Graphics gimgMap;
  private Image imgFullMapArt;
  private short shtFullMapArtId = -1;
  private int intFullMapArtBackgroundColor;
  private static String mapFullArtIds;
  private static boolean mapFullArtIdsLoaded;
  public short shtMapImgWidth;
  public short shtMapImgHeight;
  public byte bytTileX;
  public byte bytTileY;
  public short shtJudgeX;
  public short shtJudgeY;
  public short shtAnuId;
  public byte[] bytsMap_Ground_Transform;
  private byte[][] bytsMap_Float_Transform;
  public byte[] bytsMap_Ground_Kmack;
  private short[][] bytsMap_Float;
  private short[][] shtsMap_FloatIndex;
  public short[][] shtsMapEvent;
  public byte[][] bytsNpcXY;
  public byte[][] bytsBoxXY;
  public byte[][] bytsTaskXY;
  public boolean blnHaveOutJump;
  public boolean blnHaveInJump;
  public byte[][] bytInJumpPlace;
  public short[][] shtOutJumpPlace;
  public byte[] bytOutJumpDirection;
  public String[] strOutJumpName;
  public static final byte DIRECTION_DOWN = 1;
  public static final byte DIRECTION_UP = 0;
  public static final byte DIRECTION_RIGHT = 3;
  public static final byte DIRECTION_LEFT = 2;
  public byte bytColumn;
  public byte bytRow;
  public short shtSmallMapMaxWidth;
  public short shtSmallMapMaxHeight;
  public short shtWorldMapMaxWidth;
  public short shtWorldMapMaxHeight;
  public byte bytTileHeight;
  public byte bytTileWidth;
  private short[] shtsTileSetX;
  private short[] shtsTileSetY;
  private byte[][] bytsCartoon_Index;
  private boolean blnHaveCartoon;
  public boolean blnDrawCartoon;
  private final byte MAX_CARTOONTIME = 2;
  private byte bytCartoonTime;
  private byte bytColumnS;
  private byte bytColumnE;
  private byte bytRowS;
  private byte bytRowE;
  public byte bytDrawRowS;
  public byte bytDrawRowE;
  public byte bytDrawColumnS;
  public byte bytDrawColumnE;
  public byte bytMaxDrawRow;
  public byte bytNpcConvoyNum;
  private int[] intSkillAreaColor;
  private short shtShowAreaTime;
  private boolean blnShowArea;
  private byte bytShowAreaRoleType;
  private int intShowAreaRoleId;
  private byte bytSkillAreaTileX;
  private byte bytSkillAreaTileY;
  private byte bytSkillAreaTileW;
  private byte bytSkillAreaTileH;
  private byte bytSkillAreaEndX;
  private byte bytSkillAreaEndY;
  int oldy;
  public Hashtable htShowJumpPoint = new Hashtable(1);

  public Map() {
    map = this;
  }

  public void delMap() {
    map = null;
    if (DrawCarmck.m_tileKit1 != null) {
      DrawCarmck.m_tileKit1 = null;
    }
  }

  public static Map getInstance() {
    return map;
  }

  public void initMap() {
    this.clean();
    this.strName = "dqwdwqd";
  }

  public void setMapInfo(byte _Column, byte _Row) {
    this.bytColumn = _Column;
    this.bytRow = _Row;
    this.reSetMap(false);
    this.setMapEvent(new short[this.bytRow][this.bytColumn]);
    Param.getInstance().htRolePlayer = new Hashtable(1);
    this.bytNpcConvoyNum = 0;
    this.blnHaveCartoon = false;
    this.blnHaveOutJump = false;
    this.blnHaveInJump = false;
    this.bytMaxDrawRow = 2;
  }

  public void reSetMap(boolean _type) {
    // nap anh nen (neu co) truoc de biet vanh MapBorder.bx/by cua map nay
    this.getFullMapArt();
    // canh map phong rieng (ban HD): bao kich thuoc map, khung camera = man that / he so phong
    base.HdWorld.setMapSize((this.bytColumn & 255) * 16 + 2 * MapBorder.bx, (this.bytRow & 255) * 16 + 2 * MapBorder.by);
    this.shtMapImgWidth = (short) base.HdWorld.view(base.HdWorld.screen(0));
    this.shtMapImgHeight = (short) base.HdWorld.view(base.HdWorld.screen(2));
    Param.getInstance().shtMapMaxWidth = (short)(this.bytColumn * 16);
    Param.getInstance().shtMapMaxHeight = (short)(this.bytRow * 16);
    // tinh bang int (canh thu nho: khung nhin co the > 127 o, tran byte)
    int _tw = this.shtMapImgWidth / 16 + this.getTile(this.shtMapImgWidth);
    int _th = this.shtMapImgHeight / 16 + this.getTile(this.shtMapImgHeight);
    // map co vanh: khung nhin van la ca man hinh (vanh lap phan thua), khong thu nho ve kich thuoc map
    if (_th > (this.bytRow & 255)) {
      _th = this.bytRow & 255;
      if (MapBorder.by == 0) this.shtMapImgHeight = (short)((this.bytRow & 255) * 16);
    }
    if (_tw > (this.bytColumn & 255)) {
      _tw = this.bytColumn & 255;
      if (MapBorder.bx == 0) this.shtMapImgWidth = (short)((this.bytColumn & 255) * 16);
    }
    this.bytTileWidth = (byte) Math.min(127, _tw);
    this.bytTileHeight = (byte) Math.min(127, _th);
    DrawCarmck.createBg();
    if (_type && ORPMe.ME != null) {
      this.setCameraTileXY(ORPMe.ME.bytTileX, ORPMe.ME.bytTileY);
    }
  }

  public void setMapGround(byte[] _mapGroundData) {
    this.bytsMap_Ground_Kmack = _mapGroundData;
    DrawCarmck.createBg();
  }

  public void setMapGroundTransform(byte[] _mapGroundDataTransform) {
    this.bytsMap_Ground_Transform = _mapGroundDataTransform;
  }

  public void setMapFloatTransform(byte[] _mapFloatDataTransform) {
    this.bytsMap_Float_Transform = new byte[this.bytRow][this.bytColumn];
    for (int i = 0; i < _mapFloatDataTransform.length; ++i) {
      this.bytsMap_Float_Transform[i / this.bytColumn][i % this.bytColumn] = _mapFloatDataTransform[i];
    }
  }

  public void setMapFloat(short[] _mapFloatData, byte _imgNum, short[] _buildingId) {
    if (_mapFloatData.length != 0) {
      short[][] _mapFloat = new short[_mapFloatData.length / 3][3];
      for (int i = 0; i < _mapFloat.length; ++i) {
        _mapFloat[i][0] = _mapFloatData[i * 3];
        _mapFloat[i][1] = _mapFloatData[i * 3 + 1];
        _mapFloat[i][2] = _mapFloatData[i * 3 + 2];
      }
      // Bang chi muc ben duoi can cac vat cung hang nam lien nhau. Server noi ban do noi them vat vao CUOI danh sach
      // -> doc vuot mang moi khung hinh (mat toan bo HUD). Tu xep theo hang (giu thu tu trong cung hang), bo hang ngoai ban do.
      int _n = 0;
      for (int i = 0; i < _mapFloat.length; ++i) {
        short[] cur = _mapFloat[i];
        if (cur[1] < 0 || cur[1] >= this.bytRow || cur[0] < 0 || cur[0] >= this.bytColumn) continue;
        int j = _n - 1;
        while (j >= 0 && _mapFloat[j][1] > cur[1]) {
          _mapFloat[j + 1] = _mapFloat[j];
          --j;
        }
        _mapFloat[j + 1] = cur;
        ++_n;
      }
      if (_n == 0) return;
      if (_n < _mapFloat.length) {
        short[][] _kept = new short[_n][];
        System.arraycopy(_mapFloat, 0, _kept, 0, _n);
        _mapFloat = _kept;
      }
      this.shtsMap_FloatIndex = new short[this.bytRow][2];
      this.bytsMap_Float = new short[_mapFloat.length][2];
      short _row = _mapFloat[0][1];
      for (int i = 0; i < _mapFloat.length; ++i) {++this.shtsMap_FloatIndex[_mapFloat[i][1]][0];
        if (_row != _mapFloat[i][1]) {
          this.shtsMap_FloatIndex[_mapFloat[i][1]][1] = (short) i;
        }
        _row = _mapFloat[i][1];
        this.bytsMap_Float[i][0] = _mapFloat[i][0];
        for (byte k = 0; k < _buildingId.length; ++k) {
          if (_mapFloat[i][2] == _buildingId[k]) {
            this.bytsMap_Float[i][1] = k;
          }
        }
      }
      this.blnDrawFloat = true;
    }
  }

  public void setOutJumpPoint(short[][] _jumpData, String[] _name, byte[] _direction, byte[] _conceal) {
    this.blnHaveOutJump = true;
    this.shtOutJumpPlace = _jumpData;
    this.strOutJumpName = _name;
    this.bytOutJumpDirection = _direction;
    for (byte i = 0; i < _name.length; ++i) {
      this.shtsMapEvent[_jumpData[i][1]][_jumpData[i][0]] = (short)(i + 201);
      if (_conceal[i] == 0) {
        short[] var10000 = this.shtsMapEvent[_jumpData[i][1]];
        var10000[_jumpData[i][0]] = (short)(var10000[_jumpData[i][0]] + 10000);
        var10000 = this.shtOutJumpPlace[i];
        var10000[2] = (short)(var10000[2] + 10000);
      }
    }
    this.sprOutJump = ImageManager.loadSpriteById(3, "OutJumptransport2", "transport2", "transport2", "ingame");
    this.sprOutJump.setAnimation(0);
    this.initOutJump();
  }

  public void setOutJumpPointAppear(short _id) {
    if (this.shtOutJumpPlace != null) {
      for (int i = 0; i < this.shtOutJumpPlace.length; ++i) {
        if (this.shtOutJumpPlace[i][2] == _id + 10000) {
          short[] var10000 = this.shtsMapEvent[this.shtOutJumpPlace[i][1]];
          short var10001 = this.shtOutJumpPlace[i][0];
          var10000[var10001] = (short)(var10000[var10001] - 10000);
          var10000 = this.shtOutJumpPlace[i];
          var10000[2] = (short)(var10000[2] - 10000);
        }
      }
    }
    this.initOutJump();
  }

  public void setInJumpPoint(byte[][] _jumpData) {
    this.blnHaveInJump = true;
    this.bytInJumpPlace = _jumpData;
    for (byte i = 0; i < this.bytInJumpPlace.length; ++i) {
      this.shtsMapEvent[_jumpData[i][1]][_jumpData[i][0]] = (byte)(i + 101);
    }
    this.imgCarry = ImageManager.CreateImage("carry", "ingame");
  }

  private void setMapEvent(short[][] _mapEvent) {
    this.shtsMapEvent = _mapEvent;
  }

  public void setMapEvent(short _x, short _y, short _id) {
    this.shtsMapEvent[_y][_x] = _id;
  }

  public void setMapCartoon(byte[][] _cartoon) {
    this.blnHaveCartoon = true;
    this.blnDrawCartoon = true;
    short _num = 0;
    byte[][] _tempCartoon = new byte[this.bytRow][this.bytColumn];
    for (byte i = 0; i < this.bytRow; ++i) {
      for (byte l = 0; l < this.bytColumn; ++l) {
        _tempCartoon[i][l] = -1;
        for (byte n = 0; n < _cartoon.length; ++n) {
          if (this.bytsMap_Ground_Kmack[this.bytColumn * l + i] == _cartoon[n][0]) {
            _tempCartoon[i][l] = _cartoon[n][0]; ++_num;
            break;
          }
        }
      }
    }
    this.bytsCartoon_Index = new byte[_num][5];
    Random rd = new Random();
    short _index = 0;
    boolean _flag = false;
    byte _time = 0;
    for (byte i = 0; i < this.bytRow; ++i) {
      for (byte l = 0; l < this.bytColumn; ++l) {
        if (_tempCartoon[i][l] == -1) {
          _flag = false;
        } else {
          this.bytsCartoon_Index[_index][2] = _tempCartoon[i][l];
          for (short n = 0; n < _cartoon.length; ++n) {
            if (_tempCartoon[i][l] == _cartoon[n][0]) {
              if (!_flag) {
                _time = (byte) Math.abs(rd.nextInt() % _cartoon[n][1]);
              }
              this.bytsCartoon_Index[_index][0] = l;
              this.bytsCartoon_Index[_index][1] = i;
              this.bytsCartoon_Index[_index][3] = _cartoon[n][1];
              this.bytsCartoon_Index[_index][4] = _time;
              if (this.bytsCartoon_Index[_index][4] > this.bytsCartoon_Index[_index][3]) {
                this.bytsCartoon_Index[_index][4] = 0;
              }
              break;
            }
          }++_index;
          _flag = true;
        }
      }
    }
    this.bytCartoonTime = 0;
  }

  public void creatMaterialImg(Image _imgMaterial) {
    if (_imgMaterial != null) {
      this.imgMaterial = _imgMaterial;
    }
    int _tempTileW = this.imgMaterial.getWidth();
    int _tempTileH = this.imgMaterial.getHeight();
    int _tempTileNum = _tempTileW * _tempTileH / 16 / 16;
    this.shtsTileSetX = new short[_tempTileNum];
    this.shtsTileSetY = new short[_tempTileNum];
    int _tempCount = 0;
    for (short i = 0; i < _tempTileH; i = (short)(i + 16)) {
      for (short l = 0; l < _tempTileW; l = (short)(l + 16)) {
        this.shtsTileSetX[_tempCount] = l;
        this.shtsTileSetY[_tempCount] = i; ++_tempCount;
      }
    }
  }

  public void draw(Graphics g) {
    DCanvas.getInstance();
    Image mapArt = this.getFullMapArt();
    if (mapArt != null) {
      base.HdWorld.fillRect(DCanvas.gameG, 0, 0, Macro.SCREEN_WIDTH, Macro.SCREEN_HEIGHT, this.intFullMapArtBackgroundColor);
      // anh co vanh: goc anh lech (-bx, -by) so voi o (0,0) cua map goc
      DrawBase.drawImage(mapArt, -Param.getInstance().CAMERAX - MapBorder.bx, -Param.getInstance().CAMERAY - MapBorder.by, 20);
    } else {
      DrawCarmck.mapFastDraw(DCanvas.gameG, Param.getInstance().CAMERAX, Param.getInstance().CAMERAY);
    }
    if (this.shtShowAreaTime > 0) {
      this.drawArea(g);
    }
  }

  private Image getFullMapArt() {
    if (this.shtFullMapArtId != this.shtMapId) {
      this.shtFullMapArtId = this.shtMapId;
      this.imgFullMapArt = null;
      MapBorder.bx = 0;
      MapBorder.by = 0;
      int[] border = fullMapArtBorder(this.shtMapId);
      if (border != null) {
        String path = "/mapfull/" + this.shtMapId + ".png";
        byte[] data = ImageManager.readFile(path);
        if (data == null) {
          DebugFrame.getInstance().logIn("[MapArt] Thieu anh nen " + path);
          return null;
        }
        try {
          Image image = Image.createImage(data, 0, data.length);
          int mapWidth = ((this.bytColumn & 255) + 2 * border[0]) * 16;
          int mapHeight = ((this.bytRow & 255) + 2 * border[1]) * 16;
          if (image.getWidth() != mapWidth || image.getHeight() != mapHeight) {
            DebugFrame.getInstance().logIn("[MapArt] Sai kich thuoc map " + this.shtMapId + ": "
                    + image.getWidth() + "x" + image.getHeight() + ", map "
                    + mapWidth + "x" + mapHeight + " px");
          } else {
            this.intFullMapArtBackgroundColor = sampleMapArtBackground(image);
            this.imgFullMapArt = image;
            MapBorder.bx = border[0] * 16;
            MapBorder.by = border[1] * 16;
          }
        } catch (Exception e) {
          DebugFrame.getInstance().logIn("[MapArt] Khong doc duoc anh map " + this.shtMapId + ": " + e);
        }
      }
    }
    return this.imgFullMapArt;
  }

  private static int sampleMapArtBackground(Image image) {
    int[] corners = new int[4];
    int right = image.getWidth() - 1;
    int bottom = image.getHeight() - 1;
    image.getRGB(corners, 0, 1, 0, 0, 1, 1);
    image.getRGB(corners, 1, 1, right, 0, 1, 1);
    image.getRGB(corners, 2, 1, 0, bottom, 1, 1);
    image.getRGB(corners, 3, 1, right, bottom, 1, 1);
    int bestColor = corners[0];
    int bestCount = 0;
    for (int i = 0; i < corners.length; i++) {
      int count = 0;
      for (int j = 0; j < corners.length; j++) {
        if ((corners[i] & 0xFFFFFF) == (corners[j] & 0xFFFFFF)) count++;
      }
      if (count > bestCount) {
        bestColor = corners[i];
        bestCount = count;
      }
    }
    return bestColor & 0xFFFFFF;
  }

  /** {Bx, By} (o) neu map co anh nen ({0,0} = khong vanh), null neu khong co anh. ids.txt: dong "id" hoac "id:Bx,By". */
  private static int[] fullMapArtBorder(short mapId) {
    if (!mapFullArtIdsLoaded) {
      mapFullArtIdsLoaded = true;
      byte[] data = ImageManager.readFile("/mapfull/ids.txt");
      mapFullArtIds = data != null ? new String(data) : "";
    }
    return MapBorder.parse(mapFullArtIds, mapId);
  }

  public void drawMapFloat(Graphics g, int tileY) {
    if (this.blnDrawFloat && this.bytsMap_Float != null) {
      Image mapArt = this.getFullMapArt();
      for (int i = 0; i < this.shtsMap_FloatIndex[tileY][0]; ++i) {
        short tileX = this.bytsMap_Float[this.shtsMap_FloatIndex[tileY][1] + i][0];
        // vat noi nam trong map goc da co san trong anh nen (anh co vanh van phu kin map goc)
        if (mapArt != null && tileX < (this.bytColumn & 255) && tileY < (this.bytRow & 255)) continue;
        short _id = this.bytsMap_Float[this.shtsMap_FloatIndex[tileY][1] + i][1];
        short _buildingId = getInstance().shtBuildingId[_id];
        byte bytTrans;
        if (this.bytsMap_Float_Transform != null) {
          bytTrans = this.bytsMap_Float_Transform[tileY][tileX];
        } else {
          bytTrans = 0;
        }
        int x = tileX * 16;
        int w = this.shtsBuildingWH[_id][0];
        int y = (tileY + 1) * 16;
        int h = this.shtsBuildingWH[_id][1];
        int extendSize = w == 0 ? 200 : w;
        Image building = null;
        if (this.judgeImageIsDraw(x, w, y, h, extendSize, 0)) {
          String buildingPath = "/building/" + _buildingId + ".png";
          building = ImageManager.getPng(3, buildingPath);
          if (building != null && building != this.imgBuilding[_id]) {
            this.imgBuilding[_id] = building;
            this.shtsBuildingWH[_id][0] = (short) this.imgBuilding[_id].getWidth();
            this.shtsBuildingWH[_id][1] = (short) this.imgBuilding[_id].getHeight();
            w = this.shtsBuildingWH[_id][0];
            h = this.shtsBuildingWH[_id][1];
          }
          if (this.imgBuilding[_id] != null && this.judgeImageIsDraw(x, w, y, h, 0, 0)) {
            DrawBase.drawRegion(this.imgBuilding[_id], tileX * 16 - Param.getInstance().CAMERAX, (tileY + 1) * 16 - Param.getInstance().CAMERAY, 0, 0, w, h, bytTrans, 36);
          }
        }
      }
    }
  }

  public void initOutJump() {
    Hashtable htOutJump = new Hashtable(1);
    short jumpX;
    for (byte i = 0; i < this.shtOutJumpPlace.length; ++i) {
      if (this.shtOutJumpPlace[i][2] < 10000) {
        short jumpId = this.shtOutJumpPlace[i][2];
        jumpX = this.shtOutJumpPlace[i][0];
        short jumpY = this.shtOutJumpPlace[i][1];
        Vector tmpOutJump;
        if (!htOutJump.containsKey(new Short(jumpId))) {
          tmpOutJump = new Vector(1);
          tmpOutJump.addElement(new short[] {
            jumpX,
            jumpY,
            i
          });
          htOutJump.put(new Short(jumpId), tmpOutJump);
        } else {
          tmpOutJump = (Vector) htOutJump.get(new Short(jumpId));
          for (int index = 0; index < tmpOutJump.size(); ++index) {
            short[] jump = (short[]) tmpOutJump.elementAt(index);
            if (jumpX + jumpY <= jump[0] + jump[1]) {
              tmpOutJump.insertElementAt(new short[] {
                jumpX,
                jumpY,
                i
              },
              index);
              break;
            }
            if (index == tmpOutJump.size() - 1) {
              tmpOutJump.addElement(new short[] {
                jumpX,
                jumpY,
                i
              });
              break;
            }
          }
        }
      }
    }
    Enumeration enumJumpPoint = htOutJump.keys();
    while (enumJumpPoint.hasMoreElements()) {
      Short jumpId = (Short) enumJumpPoint.nextElement();
      jumpX = jumpId.shortValue();
      Vector tmpOutJump = (Vector) htOutJump.get(jumpId);
      if (tmpOutJump.size() > 0) {
        int index = tmpOutJump.size() / 2;
        short[] jump = (short[]) tmpOutJump.elementAt(index);
        this.htShowJumpPoint.put(jumpId, jump);
      }
    }
    htOutJump.clear();
  }

  public void drawOutJump(Graphics g, int y) {
    if (getInstance().htShowJumpPoint != null) {
      Enumeration jumpEnum = getInstance().htShowJumpPoint.keys();
      while (jumpEnum.hasMoreElements()) {
        Short id = (Short) jumpEnum.nextElement();
        short[] jumpPos;
        jumpPos = (short[]) getInstance().htShowJumpPoint.get(id);
        int posX = jumpPos[0] * 16 - Param.getInstance().CAMERAX + 8;
        int posY = jumpPos[1] * 16 - Param.getInstance().CAMERAY + 8;
        if (Integer.parseInt(id.toString()) < 10000 && jumpPos[1] >= this.bytDrawRowS && jumpPos[1] <= this.bytDrawRowE && jumpPos[0] >= this.bytDrawColumnS && jumpPos[0] <= this.bytDrawColumnE && y == jumpPos[1]) {
          this.sprOutJump.drawAnimation(g, posX, posY);
          //
          String s = this.strOutJumpName[jumpPos[2]];
          int lengthss = Macro.font.stringWidth(this.strOutJumpName[jumpPos[2]]);
          int n4 = (lengthss == 0) ? (posY + 4) : lengthss;
          StringManager.drawMarginateString2(g, 16711680, 16776960, s, posX - (Macro.font.stringWidth(s) / 2), posY - 25, 20);
          // String s2 = "test";
          //  StringManager.drawMarginateString2(g, 16711680, 16776960, s2, posX - (Macro.font.stringWidth(s2) >> 1), n4 + Macro.FONTHEIGHT, 20);
        }
      }
    }
  }

  private void drawCartoon() {
    for (short i = 0; i < this.bytsCartoon_Index.length; ++i) {
      if (this.bytsCartoon_Index[i][1] >= this.bytDrawRowS && this.bytsCartoon_Index[i][1] <= this.bytDrawRowE && this.bytsCartoon_Index[i][0] >= this.bytDrawColumnS) {
        byte var10000 = this.bytsCartoon_Index[i][0];
      }
    }
  }

  private void moveMapLeft(int _x) {
    Param var10000 = Param.getInstance();
    var10000.CAMERAX = (short)(var10000.CAMERAX + _x);
    byte _tempBlockColumnS = (byte)(Param.getInstance().CAMERAX / 16);
    byte _tempBlockColumnE = (byte)((Param.getInstance().CAMERAX - _x) / 16 + this.getTile(Param.getInstance().CAMERAX - _x));
    byte _tempBlockRowS = (byte)(Param.getInstance().CAMERAY / 16);
    byte _tempBlockRowE = (byte)((Param.getInstance().CAMERAY + this.shtMapImgHeight) / 16 + this.getTile(Param.getInstance().CAMERAY + this.shtMapImgHeight));
    int _temp = this.bytColumnS - _tempBlockColumnS;
    this.bytColumnS = (byte)(this.bytColumnS - _temp);
    this.bytColumnE = (byte)(this.bytColumnE - _temp);
    this.bytDrawColumnS = (byte)(this.bytColumnS - 1);
    this.bytDrawColumnS = this.bytDrawColumnS < 0 ? 0 : this.bytDrawColumnS;
    this.bytDrawColumnE = (byte)(this.bytColumnE + 1);
    this.bytDrawColumnE = this.bytDrawColumnE > this.bytColumn ? this.bytColumn: this.bytDrawColumnE;
    this.syncBorderDrawRange();
  }

  private void moveMapUp(int _y) {
    Param var10000 = Param.getInstance();
    var10000.CAMERAY = (short)(var10000.CAMERAY + _y);
    byte _tempBlockRowS = (byte)(Param.getInstance().CAMERAY / 16);
    byte _tempBlockRowE = (byte)((Param.getInstance().CAMERAY - _y) / 16 + this.getTile(Param.getInstance().CAMERAY - _y));
    byte _tempBlockColumnS = (byte)(Param.getInstance().CAMERAX / 16);
    byte _tempBlockColumnE = (byte)((Param.getInstance().CAMERAX + this.shtMapImgWidth) / 16 + this.getTile(Param.getInstance().CAMERAX + this.shtMapImgWidth));
    int _temp = this.bytRowS - _tempBlockRowS;
    this.bytRowS = (byte)(this.bytRowS - _temp);
    this.bytRowE = (byte)(this.bytRowE - _temp);
    this.bytDrawRowS = (byte)(this.bytRowS - 1);
    this.bytDrawRowS = this.bytDrawRowS < 0 ? 0 : this.bytDrawRowS;
    this.bytDrawRowE = (byte)(this.bytRowE + 1);
    this.bytDrawRowE = this.bytDrawRowE > this.bytRow ? this.bytRow: this.bytDrawRowE;
    this.syncBorderDrawRange();
  }

  private void moveMapRight(int _x) {
    int var10000 = _x % 2;
    int _to = Param.getInstance().CAMERAX + _x;
    // map co vanh: chi can dich con trong [ -bx, map + bx - khung ]; map khong vanh giu dieu kien cu
    if (MapBorder.bx > 0 ? _to == MapBorder.clamp(_to, (getInstance().bytColumn & 255) * 16, this.shtMapImgWidth, MapBorder.bx)
        : _to < getInstance().bytColumn * 16 - DrawCarmck.PF_LV_WIDTH) {
      Param var7 = Param.getInstance();
      var7.CAMERAX = (short)(var7.CAMERAX + _x);
    }
    byte _tempBlockColumnS = (byte)((Param.getInstance().CAMERAX + this.shtMapImgWidth - _x - 1) / 16);
    byte _tempBlockColumnE = (byte)((Param.getInstance().CAMERAX + this.shtMapImgWidth) / 16 + this.getTile(Param.getInstance().CAMERAX + this.shtMapImgWidth));
    byte _tempBlockRowS = (byte)(Param.getInstance().CAMERAY / 16);
    byte _tempBlockRowE = (byte)((Param.getInstance().CAMERAY + this.shtMapImgHeight) / 16 + this.getTile(Param.getInstance().CAMERAY + this.shtMapImgHeight));
    int _temp = _tempBlockColumnE - this.bytColumnE;
    this.bytColumnS = (byte)(this.bytColumnS + _temp);
    this.bytColumnE = (byte)(this.bytColumnE + _temp);
    this.bytDrawColumnS = (byte)(this.bytColumnS - 1);
    this.bytDrawColumnS = this.bytDrawColumnS < 0 ? 0 : this.bytDrawColumnS;
    this.bytDrawColumnE = (byte)(this.bytColumnE + 1);
    this.bytDrawColumnE = this.bytDrawColumnE > this.bytColumn ? this.bytColumn: this.bytDrawColumnE;
    this.syncBorderDrawRange();
  }

  private void moveMapDown(int _y) {
    int _to = Param.getInstance().CAMERAY + _y;
    if (MapBorder.by > 0 ? _to == MapBorder.clamp(_to, (getInstance().bytRow & 255) * 16, this.shtMapImgHeight, MapBorder.by)
        : _to < getInstance().bytRow * 16 - DrawCarmck.PF_LV_HEIGHT) {
      Param var10000 = Param.getInstance();
      var10000.CAMERAY = (short)(var10000.CAMERAY + _y);
    }
    byte _tempBlockRowS = (byte)((Param.getInstance().CAMERAY + this.shtMapImgHeight - _y) / 16);
    byte _tempBlockRowE = (byte)((Param.getInstance().CAMERAY + this.shtMapImgHeight) / 16 + this.getTile(Param.getInstance().CAMERAY + this.shtMapImgHeight));
    byte _tempBlockColumnS = (byte)(Param.getInstance().CAMERAX / 16);
    byte _tempBlockColumnE = (byte)((Param.getInstance().CAMERAX + this.shtMapImgWidth) / 16 + this.getTile(Param.getInstance().CAMERAX + this.shtMapImgWidth));
    int _temp = _tempBlockRowE - this.bytRowE;
    this.bytRowS = (byte)(this.bytRowS + _temp);
    this.bytRowE = (byte)(this.bytRowE + _temp);
    this.bytDrawRowS = (byte)(this.bytRowS - 1);
    this.bytDrawRowS = this.bytDrawRowS < 0 ? 0 : this.bytDrawRowS;
    this.bytDrawRowE = (byte)(this.bytRowE + 1);
    this.bytDrawRowE = this.bytDrawRowE > this.bytRow ? this.bytRow: this.bytDrawRowE;
    this.syncBorderDrawRange();
  }

  private byte getTile(int _sht) {
    byte _re = (byte)(_sht % 16 == 0 ? 0 : 1);
    return _re;
  }

  public void setCameraTileXY(int _x, int _y) {
    DrawCarmck.m_updateBg = true;
    int _temp_x = _x * 16 + 8;
    _temp_x -= this.shtMapImgWidth / 2;
    if (_temp_x < 0) {
      _temp_x = 0;
    } else if (_temp_x + this.shtMapImgWidth > Param.getInstance().shtMapMaxWidth) {
      _temp_x = Param.getInstance().shtMapMaxWidth - this.shtMapImgWidth;
    }
    int _temp_y = _y * 16 + 8;
    _temp_y -= this.shtMapImgHeight / 2;
    if (_temp_y < 0) {
      _temp_y = 0;
    } else if (_temp_y + this.shtMapImgHeight > Param.getInstance().shtMapMaxHeight) {
      _temp_y = Param.getInstance().shtMapMaxHeight - this.shtMapImgHeight;
    }
    if (_temp_x > (getInstance().bytColumn - 1) * 16 - this.shtMapImgWidth) {   // khung canh (co the da phong rieng)
      _temp_x = (getInstance().bytColumn - 1) * 16 - this.shtMapImgWidth;
    }
    if (_temp_x < 0) {
      _temp_x = 0;
    }
    if (MapBorder.bx > 0) {
      _temp_x = MapBorder.clamp(_x * 16 + 8 - this.shtMapImgWidth / 2, (this.bytColumn & 255) * 16, this.shtMapImgWidth, MapBorder.bx);
    }
    Param.getInstance().CAMERAX = (short) _temp_x;
    if (_temp_y > (getInstance().bytRow - 1) * 16 - this.shtMapImgHeight) {
      _temp_y = (getInstance().bytRow - 1) * 16 - this.shtMapImgHeight;
    }
    if (_temp_y < 0) {
      _temp_y = 0;
    }
    if (MapBorder.by > 0) {
      _temp_y = MapBorder.clamp(_y * 16 + 8 - this.shtMapImgHeight / 2, (this.bytRow & 255) * 16, this.shtMapImgHeight, MapBorder.by);
    }
    Param.getInstance().CAMERAY = (short) _temp_y;
    byte _tempBlockColumnS = (byte)(_temp_x / 16);
    byte _tempBlockColumnE = (byte)(_tempBlockColumnS + this.bytTileWidth);
    byte _tempBlockRowS = (byte)(_temp_y / 16);
    byte _tempBlockRowE = (byte)(_tempBlockRowS + this.bytTileHeight);
    this.bytColumnS = _tempBlockColumnS;
    this.bytColumnE = _tempBlockColumnE;
    this.bytRowS = _tempBlockRowS;
    this.bytRowE = _tempBlockRowE;
    this.bytDrawRowS = (byte)(this.bytRowS - 1);
    this.bytDrawRowS = this.bytDrawRowS < 0 ? 0 : this.bytDrawRowS;
    this.bytDrawRowE = (byte)(this.bytRowE + 1);
    this.bytDrawRowE = this.bytDrawRowE > this.bytRow ? this.bytRow: this.bytDrawRowE;
    this.bytDrawColumnS = (byte)(this.bytColumnS - 1);
    this.bytDrawColumnS = this.bytDrawColumnS < 0 ? 0 : this.bytDrawColumnS;
    this.bytDrawColumnE = (byte)(this.bytColumnE + 1);
    this.bytDrawColumnE = this.bytDrawColumnE > this.bytColumn ? this.bytColumn: this.bytDrawColumnE;
    this.syncBorderDrawRange();
  }

  /**
   * Map co vanh: camera co the am hoac vuot map -> phep tinh byte cu (cong don) co the ra chi so am / tran byte.
   * Tinh lai toan bo vung o can ve tu camera, bang int, kep vao [0, cot] / [0, hang]. Map khong vanh: khong lam gi.
   */
  private void syncBorderDrawRange() {
    if (MapBorder.bx == 0 && MapBorder.by == 0) return;
    int cols = this.bytColumn & 255;
    int rows = this.bytRow & 255;
    int camX = Param.getInstance().CAMERAX;
    int camY = Param.getInstance().CAMERAY;
    int cs = clampInt(floorDiv16(camX), 0, cols);
    int ce = clampInt(floorDiv16(camX + this.shtMapImgWidth) + this.getTile(camX + this.shtMapImgWidth), 0, cols);
    int rs = clampInt(floorDiv16(camY), 0, rows);
    int re = clampInt(floorDiv16(camY + this.shtMapImgHeight) + this.getTile(camY + this.shtMapImgHeight), 0, rows);
    this.bytColumnS = (byte) cs;
    this.bytColumnE = (byte) ce;
    this.bytRowS = (byte) rs;
    this.bytRowE = (byte) re;
    this.bytDrawColumnS = (byte) clampInt(cs - 1, 0, cols);
    this.bytDrawColumnE = (byte) clampInt(ce + 1, 0, cols);
    this.bytDrawRowS = (byte) clampInt(rs - 1, 0, rows);
    this.bytDrawRowE = (byte) clampInt(re + 1, 0, rows);
  }

  private static int floorDiv16(int v) {
    return v >= 0 ? v / 16 : -((-v + 15) / 16);
  }

  private static int clampInt(int v, int lo, int hi) {
    return v < lo ? lo : (v > hi ? hi : v);
  }

  public void moveMap(int _x, int _y) {
    // kep camera vao [-vanh, map + vanh - khung]; vanh = 0 cho dung khoang cu [0, map - khung]
    _x = MapBorder.clamp(Param.getInstance().CAMERAX + _x, Param.getInstance().shtMapMaxWidth, this.shtMapImgWidth, MapBorder.bx) - Param.getInstance().CAMERAX;
    _y = MapBorder.clamp(Param.getInstance().CAMERAY + _y, Param.getInstance().shtMapMaxHeight, this.shtMapImgHeight, MapBorder.by) - Param.getInstance().CAMERAY;
    if (_x < 0) {
      this.moveMapLeft(_x);
    } else if (_x > 0) {
      this.moveMapRight(_x);
    } else if (_y < 0) {
      this.moveMapUp(_y);
    } else if (_y > 0) {
      this.moveMapDown(_y);
    }
  }

  public void setCameraTileXY_SmallMap(int _x, int _y, int mapSizeWidth, int mapSizeHeight) {
    int _temp_x = _x - this.shtMapImgWidth / 2;
    if (_temp_x < 0) {
      _temp_x = 0;
    } else if (_temp_x + this.shtMapImgWidth > mapSizeWidth) {
      _temp_x = mapSizeWidth - this.shtMapImgWidth;
    }
    int _temp_y = _y - this.shtMapImgHeight / 2;
    if (_temp_y < 0) {
      _temp_y = 0;
    } else if (_temp_y + this.shtMapImgHeight > mapSizeHeight) {
      _temp_y = mapSizeHeight - this.shtMapImgHeight;
    }
    if (_temp_x > mapSizeWidth - base.HdWorld.screen(0)) {
      _temp_x = mapSizeWidth - base.HdWorld.screen(0);
    }
    if (_temp_x < 0) {
      _temp_x = 0;
    }
    Param.getInstance().SMALL_MAP_CAMERAX = (short) _temp_x;
    if (_temp_y > mapSizeHeight - base.HdWorld.screen(2)) {
      _temp_y = mapSizeHeight - base.HdWorld.screen(2);
    }
    if (_temp_y < 0) {
      _temp_y = 0;
    }
    Param.getInstance().SMALL_MAP_CAMERAY = (short) _temp_y;
    // Anh ban do (the gioi / khu vuc) nho hon man hinh (x1.5 rong hon) -> dat vao giua thay vi dinh trai/tren
    this.smallMapW = mapSizeWidth;
    this.smallMapH = mapSizeHeight;
    if (mapSizeWidth > 0 && mapSizeWidth < base.HdWorld.screen(0)) {
      Param.getInstance().SMALL_MAP_CAMERAX = (short) -((base.HdWorld.screen(0) - mapSizeWidth) / 2);
    }
    if (mapSizeHeight > 0 && mapSizeHeight < base.HdWorld.screen(2)) {
      Param.getInstance().SMALL_MAP_CAMERAY = (short) -((base.HdWorld.screen(2) - mapSizeHeight) / 2);
    }
  }

  /** Kich thuoc anh ban do nho dang xem (0 = chua biet). */
  public int smallMapW, smallMapH;

  public void moveMap_SmallMap(int _x, int _y) {
    // anh nho hon man hinh: dang can giua, khong cuon theo truc do
    if (this.smallMapW > 0 && this.smallMapW < base.HdWorld.screen(0)) _x = 0;
    if (this.smallMapH > 0 && this.smallMapH < base.HdWorld.screen(2)) _y = 0;
    if (Param.getInstance().SMALL_MAP_CAMERAX + _x < 0) {
      _x = -Param.getInstance().SMALL_MAP_CAMERAX;
    } else if (Param.getInstance().SMALL_MAP_CAMERAX + this.shtMapImgWidth + _x > this.shtSmallMapMaxWidth) {
      _x = this.shtSmallMapMaxWidth - (Param.getInstance().CAMERAX + this.shtMapImgWidth);
    }
    if (Param.getInstance().SMALL_MAP_CAMERAY + _y < 0) {
      _y = -Param.getInstance().SMALL_MAP_CAMERAY;
    } else if (Param.getInstance().SMALL_MAP_CAMERAY + this.shtMapImgHeight + _y > this.shtSmallMapMaxHeight) {
      _y = this.shtSmallMapMaxHeight - (Param.getInstance().SMALL_MAP_CAMERAY + this.shtMapImgHeight);
    }
    if (_x < 0) {
      this.moveMapLeft_SmallMap(_x);
    } else if (_x > 0) {
      this.moveMapRight_SmallMap(_x);
    }
    if (_y < 0) {
      this.moveMapUp_SmallMap(_y);
    } else if (_y > 0) {
      this.moveMapDown_SmallMap(_y);
    }
  }

  private void moveMapLeft_SmallMap(int _x) {
    Param var10000 = Param.getInstance();
    var10000.SMALL_MAP_CAMERAX = (short)(var10000.SMALL_MAP_CAMERAX + _x);
  }

  private void moveMapUp_SmallMap(int _y) {
    Param var10000 = Param.getInstance();
    var10000.CAMERAY = (short)(var10000.CAMERAY + _y);
  }

  private void moveMapRight_SmallMap(int _x) {
    Param var10000 = Param.getInstance();
    var10000.CAMERAX = (short)(var10000.CAMERAX + _x);
  }

  private void moveMapDown_SmallMap(int _y) {
    Param var10000 = Param.getInstance();
    var10000.CAMERAY = (short)(var10000.CAMERAY + _y);
  }

  public void setAreaMap(short _id, String _name) {
    this.strAreaMapName = _name;
    if (this.shtAreaMapId != _id) {
      this.shtAreaMapId = _id;
      this.imgAreaMap = null;
      this.shtsAreaMapPlaceXY = null;
      this.shtsAreaMapflag = null;
      this.strsAreaMapPlaceName = null;
    }
  }

  public void clean() {
    this.blnDrawFloat = false;
    this.blnShowArea = false;
    this.imgFullMapArt = null;
    this.shtFullMapArtId = -1;
    MapBorder.bx = 0;
    MapBorder.by = 0;
    this.imgSmallMap = null;
    this.imgSmallMap = null;
    this.sprOutJump = null;
    this.gimgMap = null;
    this.bytsMap_Ground_Transform = null;
    this.bytsMap_Float_Transform = null;
    this.bytsMap_Ground_Kmack = null;
    this.bytsCartoon_Index = null;
    this.bytsMap_Float = null;
    this.bytInJumpPlace = null;
    this.shtOutJumpPlace = null;
    this.bytOutJumpDirection = null;
    this.strOutJumpName = null;
    this.imgBuilding = null;
    this.shtsBuildingWH = null;
    this.shtsMap_FloatIndex = null;
    this.imgCarry = null;
    this.bytsNpcXY = null;
    this.bytsBoxXY = null;
    this.bytsTaskXY = null;
    this.shtShowAreaTime = 0;
    this.bytShowAreaRoleType = 0;
    this.intShowAreaRoleId = 0;
    this.intSkillAreaColor = null;
    this.htShowJumpPoint.clear();
  }

  public void logic(int _time) {
    if (this.blnHaveCartoon) {++this.bytCartoonTime;
      if (this.bytCartoonTime >= 2) {
        this.bytCartoonTime = 0;
        for (int i = 0; i < this.bytsCartoon_Index.length; ++i) {++this.bytsCartoon_Index[i][4];
          if (this.bytsCartoon_Index[i][4] >= this.bytsCartoon_Index[i][3]) {
            this.bytsCartoon_Index[i][4] = 0;
          }
        }
        this.blnDrawCartoon = true;
      }
    }
    if (this.sprOutJump != null && getInstance().htShowJumpPoint != null) {
      Enumeration jumpEnum = getInstance().htShowJumpPoint.keys();
      while (jumpEnum.hasMoreElements()) {
        Short id = (Short) jumpEnum.nextElement();
        short[] jumpPos = (short[]) getInstance().htShowJumpPoint.get(id);
        if (id.shortValue() < 10000 && jumpPos[1] >= this.bytDrawRowS && jumpPos[1] <= this.bytDrawRowE && jumpPos[0] >= this.bytDrawColumnS && jumpPos[0] <= this.bytDrawColumnE && this.sprOutJump != null) {
          this.sprOutJump.update();
          break;
        }
      }
    }
    if (this.shtShowAreaTime > 0 && !this.blnShowArea) {
      this.shtShowAreaTime = (short)(this.shtShowAreaTime - _time);
      if (this.bytShowAreaRoleType != 0 && !this.checkRoleSkillArea()) {
        this.shtShowAreaTime = -1;
      }
      if (this.shtShowAreaTime <= 0) {
        this.bytShowAreaRoleType = 0;
        this.intShowAreaRoleId = 0;
        this.intSkillAreaColor = null;
      }
    }
  }

  public boolean judgeIsDraw(int _jx, int _w, int _jy, int _h) {
    return this.judgeIsDraw(_jx, _w, _jy, _h, 0);
  }

  public boolean judgeRoleIsDraw(ORole role) {
    return this.judgeIsDraw(role.shtJudgeX, role.shtImgWidth, role.shtJudgeY, role.shtImgHeight, this.shtMapImgWidth / 10);
  }

  public boolean judgeIsDraw(int _jx, int _w, int _jy, int _h, int _extra) {
    return _jx > Param.getInstance().CAMERAX - _w / 2 - _extra && _jx <= Param.getInstance().CAMERAX + this.shtMapImgWidth + _w / 2 + _extra && _jy >= Param.getInstance().CAMERAY - _h / 2 - _extra && _jy < Param.getInstance().CAMERAY + this.shtMapImgHeight + _h / 2 + _extra;
  }

  public boolean judgeImageIsDraw(int _jx, int _w, int _jy, int _h, int _extra, int trans) {
    return _jx >= Param.getInstance().CAMERAX - _w - _extra && _jx <= Param.getInstance().CAMERAX + this.shtMapImgWidth + _w + _extra && _jy >= Param.getInstance().CAMERAY - _h - _extra && _jy <= Param.getInstance().CAMERAY + this.shtMapImgHeight + _h + _extra;
  }

  public boolean checkMeIsPass(int _x, int _y) {
    if (_x >= 0 && _x < this.bytColumn && _y >= 0 && _y < this.bytRow) {
      if (this.shtsMapEvent[_y][_x] < 0) {
        return false;
      } else {
        if (this.bytsNpcXY != null) {
          for (int i = 0; i < this.bytsNpcXY.length; ++i) {
            if (this.bytsNpcXY[i][0] == _y && this.bytsNpcXY[i][1] == _x) {
              return false;
            }
          }
        }
        return this.bytsTaskXY == null || this.bytsTaskXY[_y][_x] != 2;
      }
    } else {
      return false;
    }
  }

  public boolean checkBox(int _x, int _y) {
    if (this.bytsBoxXY == null) {
      return false;
    } else if (_x >= 0 && _x < this.bytColumn && _y >= 0 && _y < this.bytRow) {
      return this.bytsBoxXY[_y][_x] > 0;
    } else {
      return false;
    }
  }

  public boolean checkTask(int _x, int _y) {
    if (this.bytsTaskXY == null) {
      return false;
    } else if (_x >= 0 && _x < this.bytColumn && _y >= 0 && _y < this.bytRow) {
      return this.bytsTaskXY[_y][_x] == 1;
    } else {
      return false;
    }
  }

  public boolean checkIsPass(int _x, int _y) {
    if (_x >= 0 && _x < this.bytColumn && _y >= 0 && _y < this.bytRow) {
      return this.shtsMapEvent[_y][_x] >= 0;
    } else {
      return false;
    }
  }

  public boolean checkRoleIsPass(int _x, int _y) {
    return _x >= 0 && _x < this.bytColumn && _y >= 0 && _y < this.bytRow;
  }

  public byte checkEvent(int _x, int _y) {
    if (_x >= 0 && _x < this.bytColumn && _y >= 0 && _y < this.bytRow) {
      if (this.bytsNpcXY != null) {
        for (int i = 0; i < this.bytsNpcXY.length; ++i) {
          if (this.bytsNpcXY[i][0] == _y && this.bytsNpcXY[i][1] == _x) {
            return 1;
          }
        }
      }
      if (this.bytsBoxXY != null && this.bytsBoxXY[_y][_x] > 0) {
        return 4;
      } else {
        return (byte)(this.bytsTaskXY != null && this.bytsTaskXY[_y][_x] > 0 ? 5 : 0);
      }
    } else {
      return - 1;
    }
  }

  public void creatSkillArea(byte _x, byte _y, byte _w, byte _h, short _time, int _color) {
    if (_time != 0) {
      this.blnShowArea = false;
      this.intSkillAreaColor = DrawBase.getRGB(16, 16, _color);
      this.shtShowAreaTime = _time;
      if (this.shtShowAreaTime == -1) {
        this.shtShowAreaTime = 1;
        this.blnShowArea = true;
      }
    }
    if (_x < 0) {
      _w += _x;
      _x = 0;
    }
    if (_y < 0) {
      _h += _y;
      _y = 0;
    }
    this.bytSkillAreaTileX = _x;
    this.bytSkillAreaTileY = _y;
    this.bytSkillAreaEndX = (byte)(this.bytSkillAreaTileX + _w);
    this.bytSkillAreaEndY = (byte)(this.bytSkillAreaTileY + _h);
    if (this.bytSkillAreaEndX > this.bytColumn) {
      this.bytSkillAreaEndX = this.bytColumn;
    }
    if (this.bytSkillAreaEndY > this.bytRow) {
      this.bytSkillAreaEndY = this.bytRow;
    }
  }

  public void creatRoleSkillArea(byte _roleType, int _id, byte _w, byte _h, short _time) {
    this.bytShowAreaRoleType = _roleType;
    this.intShowAreaRoleId = _id;
    this.bytSkillAreaTileW = _w;
    this.bytSkillAreaTileH = _h;
    ORole or = null;
    if (this.bytShowAreaRoleType == 2 && Param.getInstance().htRolePlayer != null) {
      or = (ORole) Param.getInstance().htRolePlayer.get(new Integer(_id));
    } else if (this.bytShowAreaRoleType == 3 && Param.getInstance().htRoleMonster != null) {
      or = (ORole) Param.getInstance().htRoleMonster.get(new Integer(_id));
    }
    if (or == null) {
      this.bytShowAreaRoleType = 0;
      this.intShowAreaRoleId = 0;
    } else {
      this.shtShowAreaTime = _time;
      this.intSkillAreaColor = DrawBase.getRGB(16, 16, 1144385017);
      this.checkRoleSkillArea();
    }
  }

  public boolean checkRoleSkillArea() {
    ORole or = null;
    if (this.bytShowAreaRoleType == 2 && Param.getInstance().htRolePlayer != null) {
      or = (ORole) Param.getInstance().htRolePlayer.get(new Integer(this.intShowAreaRoleId));
    } else if (this.bytShowAreaRoleType == 3 && Param.getInstance().htRoleMonster != null) {
      or = (ORole) Param.getInstance().htRoleMonster.get(new Integer(this.intShowAreaRoleId));
    }
    if (or == null) {
      return false;
    } else {
      byte _x = (byte)(or.bytTileX - this.bytSkillAreaTileW / 2);
      byte _y = (byte)(or.bytTileY - this.bytSkillAreaTileH / 2);
      this.creatSkillArea(_x, _y, this.bytSkillAreaTileW, this.bytSkillAreaTileH, (short) 0, 1144385017);
      return true;
    }
  }

  private void drawArea(Graphics g) {
    for (byte i = this.bytSkillAreaTileX; i < this.bytSkillAreaEndX; ++i) {
      for (byte l = this.bytSkillAreaTileY; l < this.bytSkillAreaEndY; ++l) {
        if (this.bytSkillAreaTileY >= this.bytDrawRowS && this.bytSkillAreaTileY <= this.bytDrawRowE && this.bytSkillAreaTileX >= this.bytDrawColumnS && this.bytSkillAreaTileX <= this.bytDrawColumnE) {
          g.drawRGB(this.intSkillAreaColor, 0, 16, i * 16 - Param.getInstance().CAMERAX, l * 16 - Param.getInstance().CAMERAY, 16, 16, true);
        }
      }
    }
  }

  public boolean checkAttack(byte _country) {
    if (ORPMe.ME == null) {
      return false;
    } else if (ORPMe.ME.bytCountry == _country) {
      return false;
    } else if (this.bytPk != 1 && this.bytPk != 2) {
      return this.bytPk != 3 && this.bytPk != 4 ? false: false;
    } else {
      return true;
    }
  }

  public byte getDirection(byte _x, byte _y) {
    for (byte i = (byte)(_x - 2); i < _x + 3; ++i) {
      for (byte l = (byte)(_y - 2); l < _y + 3; ++l) {
        if (i >= 0 && i < this.bytColumn && l >= 0 && l < this.bytRow) {
          byte _d = this.getOutJump(i, l);
          if (_d != 0) {
            return _d;
          }
        }
      }
    }
    return 0;
  }

  private byte getOutJump(byte _x, byte _y) {
    short _tempEvent = this.shtsMapEvent[_y][_x];
    if (_tempEvent > 0 && _tempEvent >= 201 && _tempEvent < 10000) {
      for (int i = 0; i < this.shtOutJumpPlace.length; ++i) {
        if (_x == this.shtOutJumpPlace[i][0] && _y == this.shtOutJumpPlace[i][1]) {
          return this.bytOutJumpDirection[i];
        }
      }
    }
    return 0;
  }

  public static int transSmallMapId(int mapId) {
    return mapId;
  }

  public static int[] getNextSelectPoint(int key, short[][] shtMapArrayPlaceTileXY, int curPointX, int curPointY) {
    int nextPointX = curPointX;
    int nextPointY = curPointY;
    if (shtMapArrayPlaceTileXY != null && shtMapArrayPlaceTileXY.length > 0) {
      short minDistance = -1;
      short distance;
      for (int indexX = 0; indexX < shtMapArrayPlaceTileXY.length; ++indexX) {
        for (int indexY = 0; indexY < shtMapArrayPlaceTileXY[indexX].length; ++indexY) {
          boolean isUse = false;
          if (shtMapArrayPlaceTileXY[indexX][indexY] != -1) {
            if (key == 3) {
              if (indexX < curPointX) {
                isUse = true;
              }
            } else if (key == 4) {
              if (indexX > curPointX) {
                isUse = true;
              }
            } else if (key == 1) {
              if (indexY < curPointY) {
                isUse = true;
              }
            } else if (key == 2 && indexY > curPointY) {
              isUse = true;
            }
            if (isUse) {
              distance = (short)((int)(Common.pow(curPointX - indexX, 2) + Common.pow(curPointY - indexY, 2)));
              if (minDistance > distance || minDistance == -1) {
                minDistance = distance;
                nextPointX = indexX;
                nextPointY = indexY;
              }
            }
          }
        }
      }
    }
    return new int[] {
      nextPointX,
      nextPointY
    };
  }

  public static int[] getCurPosInArray(short[][] shtMapArrayPlaceTileXY, short val) {
    int nextPointX = -1;
    int nextPointY = -1;
    for (int indexX = 0; indexX < shtMapArrayPlaceTileXY.length; ++indexX) {
      for (int indexY = 0; indexY < shtMapArrayPlaceTileXY[indexX].length; ++indexY) {
        if (shtMapArrayPlaceTileXY[indexX][indexY] == val) {
          nextPointX = indexX;
          nextPointY = indexY;
        }
      }
    }
    return new int[] {
      nextPointX,
      nextPointY
    };
  }

  public static int[] getSmallMapNextSelectPoint(int key, short[][] shtsMapPlaceXY, int curMapPlaceIndex) {
    int curPointX = shtsMapPlaceXY[curMapPlaceIndex][0];
    int curPointY = shtsMapPlaceXY[curMapPlaceIndex][1];
    int nextPlaceIndex = curMapPlaceIndex;
    int nextPlacePosX = curPointX;
    int nextPlacePosY = curPointY;
    if (shtsMapPlaceXY != null && shtsMapPlaceXY.length > 1) {
      long minDistance = -1L;
      long distance = 0L;
      for (int index = 0; index < shtsMapPlaceXY.length; ++index) {
        int nextPointX = shtsMapPlaceXY[index][0];
        int nextPointY = shtsMapPlaceXY[index][1];
        boolean isUse = false;
        if (key == 3) {
          if (nextPointX < curPointX) {
            isUse = true;
          }
        } else if (key == 4) {
          if (nextPointX > curPointX) {
            isUse = true;
          }
        } else if (key == 1) {
          if (nextPointY < curPointY) {
            isUse = true;
          }
        } else if (key == 2 && nextPointY > curPointY) {
          isUse = true;
        }
        if (isUse) {
          distance = Common.pow(curPointX - nextPointX, 2) + Common.pow(curPointY - nextPointY, 2);
          if (minDistance > distance || minDistance == -1L) {
            minDistance = distance;
            nextPlaceIndex = index;
            nextPlacePosX = nextPointX;
            nextPlacePosY = nextPointY;
          }
        }
      }
    }
    return new int[] {
      nextPlaceIndex,
      nextPlacePosX,
      nextPlacePosY
    };
  }

  public int getSmallMapCurPlace(short[][] shtsMapPlaceXY, short[] curMapPlaceXY, byte areaSize) {
    int curMapPlaceIndex = -1;
    int[] viewRect = new int[] {
      curMapPlaceXY[0] - areaSize / 2,
      curMapPlaceXY[1] - areaSize / 2,
      areaSize,
      areaSize
    };
    if (shtsMapPlaceXY != null && shtsMapPlaceXY.length > 1) {
      for (int index = 0; index < shtsMapPlaceXY.length; ++index) {
        int nextPointX = shtsMapPlaceXY[index][0];
        int nextPointY = shtsMapPlaceXY[index][1];
        if (Common.judgeIsInterrupt(viewRect, nextPointX, 1, nextPointY, 1, 0)) {
          curMapPlaceIndex = index;
          break;
        }
      }
    }
    return curMapPlaceIndex;
  }

  public void moveSmallMap(int key, short[][] shtsMapPlaceXY, short[] curMapPlaceXY, int mapSizeWidth, int mapSizeHeight, int step) {
    int moveX = 0;
    int moveY = 0;
    boolean isNeedMove = false;
    if (key == 3) {
      moveX -= step;
    } else if (key == 4) {
      moveX += step;
    } else if (key == 1) {
      moveY -= step;
    } else if (key == 2) {
      moveY += step;
    }
    if (curMapPlaceXY[0] + moveX >= 0 && curMapPlaceXY[0] + moveX <= mapSizeWidth) {
      curMapPlaceXY[0] = (short)(curMapPlaceXY[0] + moveX);
      isNeedMove = true;
    }
    if (curMapPlaceXY[1] + moveY >= 0 && curMapPlaceXY[1] + moveY <= mapSizeHeight) {
      curMapPlaceXY[1] = (short)(curMapPlaceXY[1] + moveY);
      isNeedMove = true;
    }
    if (isNeedMove) {
      getInstance().setCameraTileXY_SmallMap(curMapPlaceXY[0], curMapPlaceXY[1], mapSizeWidth, mapSizeHeight);
    }
  }
}