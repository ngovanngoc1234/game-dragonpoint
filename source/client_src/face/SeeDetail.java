package face;

import base.DCanvas;
import base.Macro;
import base.Param;
import common.DrawBase;
import common.ScrollText;
import javax.microedition.lcdui.Graphics;
import means.StringManager;
import model.PackageObject;

public class SeeDetail {

  private static final String[][] STRING_PROPPART = new String[][] {
    {
      "Đỉnh Mũ",
      "Vành Mũ",
      "Chất Liệu"
    },
    {
      "Lót Áo",
      "Tay Áo",
      "Chất Liệu"
    },
    {
      "Hộ Chưởng",
      "Hộ Chỉ",
      "Chất Liệu"
    },
    {
      "Mặt Giày",
      "Gót Giày",
      "Chất Liệu"
    },
    new String[0],
    {
      "Vòng Cổ",
      "Mặt Dây",
      "Chất Liệu"
    },
    {
      "Vòng Nhẫn",
      "Bảo Thạch",
      "Chất Liệu"
    },
    {
      "Vòng Tay",
      "Hoa Văn",
      "Chất Liệu"
    }
  };
  private static final String[][] STRING_ARMPART = new String[][] {
    {
      "Thân Mâu",
      "Cán Mâu",
      "Lưỡi Mâu",
      "Tua Mâu"
    },
    {
      "Thân Chùy",
      "Cán Chùy",
      "Đầu Chùy",
      "Sắt Nặng"
    },
    {
      "Thân Trượng",
      "Tay Cầm",
      "Bảo Thạch",
      "Hoa Văn"
    },
    {
      "Thân Cung",
      "Dây Cung",
      "Mũi Tên",
      "Lông Tên"
    },
    {
      "Thân Kiếm",
      "Chuôi Kiếm",
      "Lưỡi Kiếm",
      "Kiếm Khí"
    },
    {
      "Giấy",
      "Trục Gỗ",
      "Vết Mực",
      "Chú Văn"
    },
    {
      "Thân Chùy",
      "Cán Chùy",
      "Đầu Chùy",
      "Sắt Nặng"
    }
  };
  private static final String STRING_KILL = "Giết";
  private static final String STRING_MASSACRE = "Tàn sát";
  private PackageObject PO;
  private byte bytMove;
  private byte bytRoll;
  private byte bytMax;
  private String[] strOption;
  private int intTimer;
  private short shtWordMove;
  private String[] strContent;
  private static SeeDetail sd = null;

  public static SeeDetail getInstance() {
    return sd;
  }

  public SeeDetail(PackageObject _po) {
    DCanvas.getInstance().blnSpoolr = false;
    sd = this;
    this.PO = _po;
    if (this.PO.byteEquipType <= 9) {
      this.strOption = STRING_PROPPART[this.PO.byteEquipType];
    } else if (this.PO.bytQuality >= 4) {
      this.strOption = new String[6];
      this.strOption[0] = STRING_MASSACRE;
      this.strOption[1] = STRING_KILL;
      for (byte i = 0; i < 4; ++i) {
        this.strOption[2 + i] = STRING_ARMPART[this.PO.byteEquipType % 10][i];
      }
    } else {
      this.strOption = new String[4];
      this.strOption = STRING_ARMPART[this.PO.byteEquipType % 10];
    }
    this.bytMax = (byte)((Macro.shtRectHeight - 20) / Macro.FONTHEIGHT);
    Param.getInstance().IntRgbColor = DrawBase.getRGB(StringManager.getNewLineW(), (short) Macro.FONTHEIGHT, 1144385017);
    this.bytMove = this.bytRoll = 0;
    this.setConter((byte) 0);
  }

  public void clear() {
    sd = null;
    this.PO = null;
    this.strContent = null;
    this.strOption = null;
  }

  public void drawWordMove_Y(Graphics g, String[] _str, short _y, short _h) {
    if (_str != null) {
      if (this.intTimer <= 0 && _str.length * Macro.FONTHEIGHT > _h) {
        this.shtWordMove = (short)(this.shtWordMove - 2);
        if (this.shtWordMove < -(_str.length * Macro.FONTHEIGHT)) {
          this.shtWordMove = _h;
        }
      }
      g.setClip(0, _y, Macro.SCREEN_WIDTH, _h + 2);
      GameUI.getInstance().drawWordMove(g, _str, 12, _y + this.shtWordMove, (byte) 20);
      DCanvas.getInstance().clearScreen();
    }
  }

  private void logicUp() {
    int length = this.PO.bytsAggrandizement.length;
    if (this.bytMove <= 0) {
      this.bytMove = 0; --this.bytRoll;
      if (this.bytRoll < 0) {
        this.bytRoll = (byte)(this.bytMax < length ? length - this.bytMax: 0);
        if (length <= 0) {
          this.bytMove = 0;
        } else {
          this.bytMove = (byte)(this.bytMax < length ? this.bytMax - 1 : length - 1);
        }
      }
    } else {--this.bytMove;
    }
    this.setConter((byte)(this.bytMove + this.bytRoll));
    DCanvas.getInstance().bytSpoolrFlash = 1;
  }

  private void logicDown() {
    int length = this.PO.bytsAggrandizement.length;
    if (this.bytMove < (this.bytMax < length ? this.bytMax - 1 : length - 1)) {++this.bytMove;
    } else {
      this.bytMove = (byte)(this.bytMax - 1); ++this.bytRoll;
      if (this.bytRoll >= length - this.bytMax + 1) {
        this.bytRoll = 0;
        this.bytMove = 0;
      }
    }
    this.setConter((byte)(this.bytMove + this.bytRoll));
    DCanvas.getInstance().bytSpoolrFlash = 2;
  }

  public void logic(int _time) {
    if (this.intTimer > 0) {
      this.intTimer -= _time;
    }
    if (!DCanvas.getInstance().IsKeyRelease(65536) && !DCanvas.getInstance().IsKeyRelease(262144)) {
      if (!DCanvas.getInstance().isKeyDown(65536) && !DCanvas.getInstance().IsKeyRelease(262144)) {
        if (DCanvas.getInstance().IsKeyRelease(131072)) {
          DCanvas.getInstance().buttonRightFlash = 0;
          this.clear();
        } else if (DCanvas.getInstance().isKeyDown(131072)) {
          DCanvas.getInstance().buttonRightFlash = 1;
        } else if (DCanvas.getInstance().isKeyDown(4096)) {
          this.logicUp();
        } else if (DCanvas.getInstance().isKeyDown(8192)) {
          this.logicDown();
        }
      } else {
        DCanvas.getInstance().buttonLeftFlash = 1;
      }
    } else {
      DCanvas.getInstance().buttonLeftFlash = 0;
    }
    if (DCanvas.getInstance().blnIsTouch && DCanvas.getInstance().blnPointerPressed && !DCanvas.getInstance().PointerDwonSoftKey_Left()) {
      if (DCanvas.getInstance().PointerDwonSoftKey_Right()) {
        this.clear();
      } else {
        this.pointKey();
      }
    }
  }

  private void setConter(byte _move) {
    String _info = this.PO.byteEquipType >= 10 ? this.getWeaponDetail(_move) : this.getArmorDetail(_move);
    this.strContent = StringManager.wenZi(_info, StringManager.getNewLineW());
    this.intTimer = 3000;
    this.shtWordMove = 0;
  }

  private String getWeaponDetail(byte _move) {
    StringBuffer _sb = new StringBuffer();
    byte _lv;
    if (this.PO.bytsAggrandizement.length == 0) {
      _lv = 0;
    } else {
      _sb.append(MenuUI.STRING_SAY_LV);
      _lv = this.PO.bytsAggrandizement[_move];
      _sb.append(_lv);
    }
    int length = this.PO.bytsAggrandizement.length;
    if (_lv != 0) {
      _sb.append("\n");
      boolean _bln = false;
      if (length >= 6) {
        _bln = true;
      }
      if (this.PO.bytsAttribute != null) {
        byte _minattk;
        byte _maxattk;
        int _temp;
        switch (_move) {
        case 0:
          if (_bln) {
            _sb.append(this.PO.strPveNumber);
          } else {
            _sb.append(this.getPropAttribute(_lv));
          }
          break;
        case 1:
          if (_bln) {
            _sb.append(this.PO.strPvpNumber);
          } else {
            _sb.append(this.getPropFastness(_lv));
          }
          break;
        case 2:
          if (_bln) {
            _sb.append(this.getPropAttribute(_lv));
          } else {
            _minattk = GameUI.getInstance().getAttributeIndex((byte) 25, this.PO.bytsAttribute);
            _maxattk = GameUI.getInstance().getAttributeIndex((byte) 26, this.PO.bytsAttribute);
            if (_minattk != -1) {
              _temp = (_lv * ((this.PO.shtsAttributeInfo[_minattk] + this.PO.shtsAttributeInfo[_maxattk]) / 2) * 10 + 50) / 100;
              if (_temp > 0) {
                GameUI.getInstance().getClass();
                _sb.append("+");
                _sb.append(_temp);
                _sb.append(" Lực Công Vật Lý");
                _sb.append("\n");
              }
            }
            _sb.append(this.getPropHarm(_lv));
          }
          break;
        case 3:
          if (_bln) {
            _sb.append(this.getPropFastness(_lv));
          } else {
            _sb.append(this.getPropOdds(_lv));
          }
          break;
        case 4:
          _minattk = GameUI.getInstance().getAttributeIndex((byte) 25, this.PO.bytsAttribute);
          _maxattk = GameUI.getInstance().getAttributeIndex((byte) 26, this.PO.bytsAttribute);
          if (_minattk != -1) {
            _temp = (_lv * ((this.PO.shtsAttributeInfo[_minattk] + this.PO.shtsAttributeInfo[_maxattk]) / 2) * 10 + 50) / 100;
            if (_temp > 0) {
              GameUI.getInstance().getClass();
              _sb.append("+");
              _sb.append(_temp);
              _sb.append(" Lực Công Vật Lý");
              _sb.append("\n");
            }
          }
          _sb.append(this.getPropHarm(_lv));
          break;
        case 5:
          _sb.append(this.getPropOdds(_lv));
        }
      }
    } else if (length > 4) {
      _sb.append("\n");
      if (_move == 0) {
        _sb.append(this.PO.strPveNumber);
      } else if (_move == 1) {
        _sb.append(this.PO.strPvpNumber);
      }
    }
    return _sb.toString();
  }

  private String getArmorDetail(byte _move) {
    StringBuffer _sb = new StringBuffer();
    byte _lv;
    if (this.PO.bytsAggrandizement.length == 0) {
      _lv = 0;
    } else {
      _sb.append(MenuUI.STRING_SAY_LV);
      _lv = this.PO.bytsAggrandizement[_move];
      _sb.append(_lv);
    }
    if (_lv != 0) {
      _sb.append("\n");
      if (this.PO.bytsAttribute != null) {
        switch (_move) {
        case 0:
          _sb.append(this.getPropAttribute(_lv));
          break;
        case 1:
          _sb.append(this.getPropOdds(_lv));
          break;
        case 2:
          _sb.append(this.getPropFastness(_lv));
        }
      }
    }
    return _sb.toString();
  }

  private String getPropAttribute(byte _lv) {
    StringBuffer _sb = new StringBuffer();
    byte _hp = GameUI.getInstance().getAttributeIndex((byte) 13, this.PO.bytsAttribute);
    if (_hp != -1) {
      int _temp = (_lv * this.PO.shtsAttributeInfo[_hp] * 10 + 50) / 100;
      if (_temp > 0) {
        GameUI.getInstance().getClass();
        _sb.append("+");
        _sb.append(_temp);
        _sb.append(" HP");
        _sb.append(_temp);
        _sb.append("\n");
      }
    }
    byte _mp = GameUI.getInstance().getAttributeIndex((byte) 14, this.PO.bytsAttribute);
    if (_mp != -1) {
      int _temp = (_lv * this.PO.shtsAttributeInfo[_mp] * 10 + 50) / 100;
      if (_temp > 0) {
        GameUI.getInstance().getClass();
        _sb.append("+");
        _sb.append(_temp);
        _sb.append(" Mp");
        _sb.append("\n");
      }
    }
    byte _ll = GameUI.getInstance().getAttributeIndex((byte) 9, this.PO.bytsAttribute);
    if (_ll != -1) {
      int _temp = (_lv * this.PO.shtsAttributeInfo[_ll] * 10 + 50) / 100;
      if (_temp > 0) {
        GameUI.getInstance().getClass();
        _sb.append("+");
        _sb.append(_temp);
        _sb.append(" Sức mạnh");
        _sb.append("\n");
      }
    }
    byte _nl = GameUI.getInstance().getAttributeIndex((byte) 7, this.PO.bytsAttribute);
    if (_nl != -1) {
      int _temp = (_lv * this.PO.shtsAttributeInfo[_nl] * 10 + 50) / 100;
      if (_temp > 0) {
        GameUI.getInstance().getClass();
        _sb.append("+");
        _sb.append(_temp);
        _sb.append(" Thể lực");
        _sb.append("\n");
      }
    }
    byte _mj = GameUI.getInstance().getAttributeIndex((byte) 11, this.PO.bytsAttribute);
    if (_mj != -1) {
      int _temp = (_lv * this.PO.shtsAttributeInfo[_mj] * 10 + 50) / 100;
      if (_temp > 0) {
        GameUI.getInstance().getClass();
        _sb.append("+");
        _sb.append(_temp);
        _sb.append(" Nhanh nhẹn");
        _sb.append("\n");
      }
    }
    byte _zl = GameUI.getInstance().getAttributeIndex((byte) 8, this.PO.bytsAttribute);
    if (_zl != -1) {
      int _temp = (_lv * this.PO.shtsAttributeInfo[_zl] * 10 + 50) / 100;
      if (_temp > 0) {
        GameUI.getInstance().getClass();
        _sb.append("+");
        _sb.append(_temp);
        _sb.append(" Trí lực");
        _sb.append("\n");
      }
    }
    byte _js = GameUI.getInstance().getAttributeIndex((byte) 10, this.PO.bytsAttribute);
    if (_js != -1) {
      int _temp = (_lv * this.PO.shtsAttributeInfo[_js] * 10 + 50) / 100;
      if (_temp > 0) {
        GameUI.getInstance().getClass();
        _sb.append("+");
        _sb.append(_temp);
        _sb.append(" Tinh thần");
        _sb.append("\n");
      }
    }
    byte _xy = GameUI.getInstance().getAttributeIndex((byte) 12, this.PO.bytsAttribute);
    if (_xy != -1) {
      int _temp = (_lv * this.PO.shtsAttributeInfo[_xy] * 10 + 50) / 100;
      if (_temp > 0) {
        GameUI.getInstance().getClass();
        _sb.append("+");
        _sb.append(_temp);
        _sb.append(" Nhanh nhẹn");
      }
    }
    return _sb.toString();
  }

  private String getPropHarm(byte _lv) {
    StringBuffer _sb = new StringBuffer();
    byte _minsanctity = GameUI.getInstance().getAttributeIndex((byte) 27, this.PO.bytsAttribute);
    byte _maxsanctity = GameUI.getInstance().getAttributeIndex((byte) 32, this.PO.bytsAttribute);
    if (_minsanctity != -1) {
      int _temp = (_lv * ((this.PO.shtsAttributeInfo[_minsanctity] + this.PO.shtsAttributeInfo[_maxsanctity]) / 2) * 10 + 50) / 100;
      if (_temp > 0) {
        GameUI.getInstance().getClass();
        _sb.append("+");
        _sb.append(_temp);
        _sb.append(" Kháng Thần Thánh");
        _sb.append("\n");
      }
    }
    byte _minumbra = GameUI.getInstance().getAttributeIndex((byte) 28, this.PO.bytsAttribute);
    byte _maxumbra = GameUI.getInstance().getAttributeIndex((byte) 33, this.PO.bytsAttribute);
    if (_minumbra != -1) {
      int _temp = (_lv * ((this.PO.shtsAttributeInfo[_minumbra] + this.PO.shtsAttributeInfo[_maxumbra]) / 2) * 10 + 50) / 100;
      if (_temp > 0) {
        GameUI.getInstance().getClass();
        _sb.append("+");
        _sb.append(_temp);
        _sb.append(" Kháng Ám Ảnh");
        _sb.append("\n");
      }
    }
    byte _minfire = GameUI.getInstance().getAttributeIndex((byte) 29, this.PO.bytsAttribute);
    byte _maxfire = GameUI.getInstance().getAttributeIndex((byte) 34, this.PO.bytsAttribute);
    if (_minfire != -1) {
      int _temp = (_lv * ((this.PO.shtsAttributeInfo[_minfire] + this.PO.shtsAttributeInfo[_maxfire]) / 2) * 10 + 50) / 100;
      if (_temp > 0) {
        GameUI.getInstance().getClass();
        _sb.append("+");
        _sb.append(_temp);
        _sb.append(" Kháng Hỏa");
        _sb.append("\n");
      }
    }
    byte _minwater = GameUI.getInstance().getAttributeIndex((byte) 30, this.PO.bytsAttribute);
    byte _maxwater = GameUI.getInstance().getAttributeIndex((byte) 35, this.PO.bytsAttribute);
    if (_minwater != -1) {
      int _temp = (_lv * ((this.PO.shtsAttributeInfo[_minwater] + this.PO.shtsAttributeInfo[_maxwater]) / 2) * 10 + 50) / 100;
      if (_temp > 0) {
        GameUI.getInstance().getClass();
        _sb.append("+");
        _sb.append(_temp);
        _sb.append(" Kháng Thủy");
        _sb.append("\n");
      }
    }
    byte _minsoil = GameUI.getInstance().getAttributeIndex((byte) 31, this.PO.bytsAttribute);
    byte _maxsoil = GameUI.getInstance().getAttributeIndex((byte) 36, this.PO.bytsAttribute);
    if (_minsoil != -1) {
      int _temp = (_lv * ((this.PO.shtsAttributeInfo[_minsoil] + this.PO.shtsAttributeInfo[_maxsoil]) / 2) * 10 + 50) / 100;
      if (_temp > 0) {
        GameUI.getInstance().getClass();
        _sb.append("+");
        _sb.append(_temp);
        _sb.append(" Kháng Thổ");
      }
    }
    return _sb.toString();
  }

  private String getPropOdds(byte _lv) {
    StringBuffer _sb = new StringBuffer();
    byte _phydeathlvl = GameUI.getInstance().getAttributeIndex((byte) 15, this.PO.bytsAttribute);
    if (_phydeathlvl != -1) {
      int _temp = (_lv * this.PO.shtsAttributeInfo[_phydeathlvl] * 10 + 50) / 100;
      if (_temp > 0) {
        GameUI.getInstance().getClass();
        _sb.append("+");
        _sb.append(_temp);
        _sb.append(" Cấp bạo kích vật lý");
        _sb.append("\n");
      }
    }
    byte _magdeathlvl = GameUI.getInstance().getAttributeIndex((byte) 16, this.PO.bytsAttribute);
    if (_magdeathlvl != -1) {
      int _temp = (_lv * this.PO.shtsAttributeInfo[_magdeathlvl] * 10 + 50) / 100;
      if (_temp > 0) {
        GameUI.getInstance().getClass();
        _sb.append("+");
        _sb.append(_temp);
        _sb.append(" Cấp bạo kích ma pháp");
        _sb.append("\n");
      }
    }
    byte _hitlvl = GameUI.getInstance().getAttributeIndex((byte) 17, this.PO.bytsAttribute);
    if (_hitlvl != -1) {
      int _temp = (_lv * this.PO.shtsAttributeInfo[_hitlvl] * 10 + 50) / 100;
      if (_temp > 0) {
        GameUI.getInstance().getClass();
        _sb.append("+");
        _sb.append(_temp);
        _sb.append(" Cấp hp");
        _sb.append("\n");
      }
    }
    return _sb.toString();
  }

  private String getPropFastness(byte _lv) {
    StringBuffer _sb = new StringBuffer();
    byte _defense = GameUI.getInstance().getAttributeIndex((byte) 19, this.PO.bytsAttribute);
    if (_defense != -1) {
      int _temp = (_lv * this.PO.shtsAttributeInfo[_defense] * 10 + 50) / 100;
      if (_temp > 0) {
        GameUI.getInstance().getClass();
        _sb.append("+");
        _sb.append(_temp);
        _sb.append(" Phòng ngự vật lý");
        _sb.append("\n");
      }
    }
    byte _ducklvl = GameUI.getInstance().getAttributeIndex((byte) 18, this.PO.bytsAttribute);
    if (_ducklvl != -1) {
      int _temp = (_lv * this.PO.shtsAttributeInfo[_ducklvl] * 10 + 50) / 100;
      if (_temp > 0) {
        GameUI.getInstance().getClass();
        _sb.append("+");
        _sb.append(_temp);
        _sb.append(" Cấp né tránh");
        _sb.append("\n");
      }
    }
    byte _sanctityfsts = GameUI.getInstance().getAttributeIndex((byte) 20, this.PO.bytsAttribute);
    if (_sanctityfsts != -1) {
      int _temp = (_lv * this.PO.shtsAttributeInfo[_sanctityfsts] * 10 + 50) / 100;
      if (_temp > 0) {
        GameUI.getInstance().getClass();
        _sb.append("+");
        _sb.append(_temp);
        _sb.append(" Kháng Thần Thánh");
        _sb.append("\n");
      }
    }
    byte _umbrafsts = GameUI.getInstance().getAttributeIndex((byte) 21, this.PO.bytsAttribute);
    if (_umbrafsts != -1) {
      int _temp = (_lv * this.PO.shtsAttributeInfo[_umbrafsts] * 10 + 50) / 100;
      if (_temp > 0) {
        GameUI.getInstance().getClass();
        _sb.append("+");
        _sb.append(_temp);
        _sb.append(" Kháng Ám Ảnh");
        _sb.append("\n");
      }
    }
    byte _firefsts = GameUI.getInstance().getAttributeIndex((byte) 22, this.PO.bytsAttribute);
    if (_firefsts != -1) {
      int _temp = (_lv * this.PO.shtsAttributeInfo[_firefsts] * 10 + 50) / 100;
      if (_temp > 0) {
        GameUI.getInstance().getClass();
        _sb.append("+");
        _sb.append(_temp);
        _sb.append(" Kháng Hỏa");
        _sb.append("\n");
      }
    }
    byte _waterfsts = GameUI.getInstance().getAttributeIndex((byte) 23, this.PO.bytsAttribute);
    if (_waterfsts != -1) {
      int _temp = (_lv * this.PO.shtsAttributeInfo[_waterfsts] * 10 + 50) / 100;
      if (_temp > 0) {
        GameUI.getInstance().getClass();
        _sb.append("+");
        _sb.append(_temp);
        _sb.append(" Kháng Thủy");
        _sb.append("\n");
      }
    }
    byte _soilfsts = GameUI.getInstance().getAttributeIndex((byte) 24, this.PO.bytsAttribute);
    if (_soilfsts != -1) {
      int _temp = (_lv * this.PO.shtsAttributeInfo[_soilfsts] * 10 + 50) / 100;
      if (_temp > 0) {
        GameUI.getInstance().getClass();
        _sb.append("+");
        _sb.append(_temp);
        _sb.append(" Kháng Thổ");
        _sb.append("\n");
      }
    }
    return _sb.toString();
  }

  public void pointKey() {
    int length;
    if (this.PO.bytsAggrandizement.length != 0) {
      length = this.PO.bytsAggrandizement.length;
    } else {
      length = 0;
    }
    byte _h = (byte)(length > this.bytMax ? this.bytMax: length);
    if (DCanvas.getInstance().IsPointerDown(12, Macro.FONTHEIGHT + 16, StringManager.getNewLineW(), _h * Macro.FONTHEIGHT - 1)) {
      this.bytMove = (byte)((DCanvas.getInstance().CurPressedY - Macro.FONTHEIGHT - 16) / Macro.FONTHEIGHT);
      this.setConter((byte)(this.bytMove + this.bytRoll));
    }
    if (DCanvas.getInstance().blnSpoolr) {
      byte arrowhead_width = ScrollText.arrowhead_width;
      byte arrowhead_height = ScrollText.arrowhead_height;
      short Topx = DCanvas.getInstance().shtSpoolrX;
      short Topy = DCanvas.getInstance().shtSpoolrSY;
      int breadHeight = DCanvas.getInstance().shtSpoolrEY - DCanvas.getInstance().shtSpoolrSY;
      int areaW = arrowhead_width * 3;
      if (DCanvas.getInstance().IsPointerDragged(Topx - arrowhead_width, Topy - arrowhead_height, areaW, (breadHeight >> 1) + arrowhead_height)) {
        this.logicDown();
      } else if (DCanvas.getInstance().IsPointerDragged(Topx - arrowhead_width, Topy + (breadHeight >> 1) - arrowhead_height, areaW, (breadHeight >> 1) + arrowhead_height)) {
        this.logicUp();
      } else if (DCanvas.getInstance().IsPointerDown(Topx - arrowhead_width, Topy - arrowhead_height, areaW, (breadHeight >> 1) + arrowhead_height)) {
        this.logicDown();
      } else if (DCanvas.getInstance().IsPointerDown(Topx - arrowhead_width, Topy + (breadHeight >> 1) - arrowhead_height, areaW, (breadHeight >> 1) + arrowhead_height)) {
        this.logicUp();
      }
    }
  }
}