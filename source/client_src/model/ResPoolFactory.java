package model;

import base.Macro;
import java.util.Enumeration;
import java.util.Hashtable;
import java.util.Vector;
import means.DebugFrame;
import means.ImageManager;
import means.QSpriteRes;

public class ResPoolFactory {

  private static ResPoolFactory resPoolFactoryInstance = null;
  public static int[] POOL_SIZE;
  public static byte POOL_POSITION_NONE;
  public static byte POOL_POSITION_ANY;
  Vector[] vec_res_pool_key;
  Hashtable[] ht_res_pool_data;

  static {
    POOL_SIZE = new int[] {
      16,
      30,
      10,
      100,
      60,
      Macro.LEVEL_FUNCTION_POOL_SIZE[1] + 1 + 1 + 2,
      Macro.LEVEL_FUNCTION_POOL_SIZE[2] + 1 + 5 + 5,
      Macro.LEVEL_FUNCTION_POOL_SIZE[0] * 2
    };
    POOL_POSITION_NONE = -2;
    POOL_POSITION_ANY = -1;
  }

  private ResPoolFactory() {
    this._init();
  }

  public static synchronized ResPoolFactory getInstance() {
    if (resPoolFactoryInstance == null) {
      resPoolFactoryInstance = new ResPoolFactory();
    }
    return resPoolFactoryInstance;
  }

  private void _init() {
    this.vec_res_pool_key = new Vector[8];
    this.ht_res_pool_data = new Hashtable[8];
    for (int index = 0; index < 8; ++index) {
      this.vec_res_pool_key[index] = new Vector(1);
      this.ht_res_pool_data[index] = new Hashtable(1);
    }
  }

  public boolean isResExist(int poolType, String key) {
    for (int index = 0; index < this.vec_res_pool_key[poolType].size(); ++index) {
      ResPoolFactory.Element_key elemKey = (ResPoolFactory.Element_key) this.vec_res_pool_key[poolType].elementAt(index);
      if (elemKey.res_key.equals(key) && this.ht_res_pool_data[poolType].containsKey(key)) {
        return true;
      }
    }
    return false;
  }

  public synchronized QSpriteRes getRes(int poolType, String key) {
    return this.isResExist(poolType, key) ? (QSpriteRes) this.ht_res_pool_data[poolType].get(key) : null;
  }

  private boolean _isPoolAvailableForRes(int poolType, String key, int priority, byte type) {
    boolean success = false;
    int minElemKey;
    for (minElemKey = 0; minElemKey < this.vec_res_pool_key[poolType].size(); ++minElemKey) {
      this._assertKey_Res(poolType, key);
      ResPoolFactory.Element_key elemKey = (ResPoolFactory.Element_key) this.vec_res_pool_key[poolType].elementAt(minElemKey);
      if (elemKey.res_key.equals(key)) {
        success = true;
      }
    }
    if (!success) {
      if (this.vec_res_pool_key[poolType].size() < POOL_SIZE[poolType]) {
        success = true;
      } else {
        minElemKey = this._getMinPriority(poolType);
        if (priority < minElemKey) {
          DebugFrame.getInstance().logIn("Tip! 检测，池对于资源检测发现，priority太小无法插入!");
        } else {
          success = true;
        }
      }
    }
    return success;
  }

  public synchronized boolean pool_insert(int poolType, String key, int priority, byte type) {
    boolean success = false;
    int appendPos;
    for (appendPos = 0; appendPos < this.vec_res_pool_key[poolType].size(); ++appendPos) {
      this._assertKey_Res(poolType, key);
      ResPoolFactory.Element_key elemKey = (ResPoolFactory.Element_key) this.vec_res_pool_key[poolType].elementAt(appendPos);
      if (elemKey.res_key.equals(key)) {
        elemKey.res_priority += priority;
        this._sortResPool(poolType, appendPos);
        success = true;
      }
    }
    if (!success) {
      if (this.vec_res_pool_key[poolType].size() < POOL_SIZE[poolType]) {
        appendPos = this._pool_append(poolType, key, priority, type);
        if (appendPos >= 0) {
          this._sortResPool(poolType, appendPos);
          success = true;
        }
      } else {
        appendPos = this._getMinPriority(poolType);
        if (priority < appendPos) {
          DebugFrame.getInstance().logIn("Warning! Priority 太小无法插入!");
        } else {
          boolean popSucc = this._pop(poolType);
          if (popSucc) {
            appendPos = this._pool_append(poolType, key, priority, type);
            if (appendPos >= 0) {
              this._sortResPool(poolType, appendPos);
              success = true;
            }
          } else {
            DebugFrame.getInstance().logIn("Error! 资源池弹出资源失败!");
          }
        }
      }
    }
    this._PrintResPoolDebugInfo(poolType);
    return success;
  }

  private boolean _pool_update(int poolType, String key, int priority, byte type) {
    boolean success = false;
    for (int index = 0; index < this.vec_res_pool_key[poolType].size(); ++index) {
      this._assertKey_Res(poolType, key);
      ResPoolFactory.Element_key elemKey = (ResPoolFactory.Element_key) this.vec_res_pool_key[poolType].elementAt(index);
      if (elemKey.res_key.equals(key)) {
        elemKey.res_priority -= priority;
        this._sortResPool(poolType, index);
        success = true;
      }
    }
    this._PrintResPoolDebugInfo(poolType);
    return success;
  }

  private int _getMinPriority(int poolType) {
    return ((ResPoolFactory.Element_key) this.vec_res_pool_key[poolType].elementAt(0)).res_priority;
  }

  private int _getResKeyPosition(int poolType, String key) {
    for (int index = 0; index < this.vec_res_pool_key[poolType].size(); ++index) {
      ResPoolFactory.Element_key elemKey = (ResPoolFactory.Element_key) this.vec_res_pool_key[poolType].elementAt(index);
      if (elemKey.res_key.equals(key)) {
        return index;
      }
    }
    return - 1;
  }

  private boolean _getResDataPosition(int poolType, String key) {
    return this.ht_res_pool_data[poolType].containsKey(key);
  }

  private boolean _assertKey_Res(int poolType, String key) {
    boolean assertRes = true;
    boolean keyExist = this._getResKeyPosition(poolType, key) >= 0;
    boolean resExist = this._getResDataPosition(poolType, key);
    if (keyExist != resExist) {
      String info = "Xác nhận lỗi!";
      if (keyExist && !resExist) {
        info = info + "Key tồn tại, res không tồn tại";
      } else if (!keyExist && resExist) {
        info = info + "Key không tồn tại, res tồn tại";
      }
      DebugFrame.getInstance().logIn(info);
      assertRes = false;
    }
    return assertRes;
  }

  private void _sortResPool(int poolType, int poolIndex) {
    ResPoolFactory.Element_key elemKey = (ResPoolFactory.Element_key) this.vec_res_pool_key[poolType].elementAt(poolIndex);
    this.vec_res_pool_key[poolType].removeElementAt(poolIndex);
    if (this.vec_res_pool_key[poolType].isEmpty()) {
      this.vec_res_pool_key[poolType].addElement(elemKey);
    } else {
      for (int index = 0; index < this.vec_res_pool_key[poolType].size(); ++index) {
        ResPoolFactory.Element_key elemKeyTmp = (ResPoolFactory.Element_key) this.vec_res_pool_key[poolType].elementAt(index);
        if (!elemKeyTmp.res_key.equals(elemKey.res_key)) {
          if (elemKey.res_priority > elemKeyTmp.res_priority) {
            this.vec_res_pool_key[poolType].insertElementAt(elemKey, index);
            break;
          }
          if (index == this.vec_res_pool_key[poolType].size() - 1) {
            this.vec_res_pool_key[poolType].addElement(elemKey);
            break;
          }
        }
      }
    }
  }

  private int _pool_append(int poolType, String key, int priority, byte type) {
    int appendPos = -1;
    this._assertKey_Res(poolType, key);
    if (!this._getResDataPosition(poolType, key)) {
      QSpriteRes data = null;
      if (type == 2) {
        data = ImageManager.CreatSpriteData(poolType, key);
      } else if (type == 1) {
        data = ImageManager.CreatSpritePng(poolType, key);
      }
      if (data != null) {
        this.ht_res_pool_data[poolType].put(key, data);
        ResPoolFactory.Element_key elemKey = new ResPoolFactory.Element_key(key, priority, type);
        this.vec_res_pool_key[poolType].addElement(elemKey);
        appendPos = this.vec_res_pool_key[poolType].size() - 1;
        this._assertKey_Res(poolType, key);
      }
    } else {
      String info = "Lỗi! Tài nguyên _pool_append đã tồn tại!";
      DebugFrame.getInstance().logIn(info);
    }
    return appendPos;
  }

  private boolean _pop(int poolType) {
    boolean success = false;
    if (!this.vec_res_pool_key[poolType].isEmpty()) {
      ResPoolFactory.Element_key elem_key = (ResPoolFactory.Element_key) this.vec_res_pool_key[poolType].firstElement();
      String info;
      if (elem_key != null) {
        this._assertKey_Res(poolType, elem_key.res_key);
        if (this.ht_res_pool_data[poolType].containsKey(elem_key.res_key)) {
          this.ht_res_pool_data[poolType].remove(elem_key.res_key);
          this.vec_res_pool_key[poolType].removeElementAt(0);
          this._assertKey_Res(poolType, elem_key.res_key);
          success = true;
        } else {
          info = "Warning! Hashtable not exist!";
          DebugFrame.getInstance().logIn(info);
        }
      } else {
        info = "Cảnh báo! Không thể lấy khóa vị trí đầu tiên!";
        DebugFrame.getInstance().logIn(info);
      }
    }
    return success;
  }

  public void ClearAllPool() {
    for (int poolType = 0; poolType < 8; ++poolType) {
      this.ClearPool(poolType);
    }
  }

  public void ClearPool(int poolType) {
    this.ClearPool(poolType, (Hashtable) null);
  }

  public synchronized void ClearPool(int poolType, Hashtable excepSpr) {
    if (excepSpr != null && !excepSpr.isEmpty()) {
      for (int index = 0; index < this.vec_res_pool_key[poolType].size(); ++index) {
        ResPoolFactory.Element_key elemKeyTmp = (ResPoolFactory.Element_key) this.vec_res_pool_key[poolType].elementAt(index);
        if (!excepSpr.containsKey(elemKeyTmp.res_key)) {
          this.vec_res_pool_key[poolType].removeElementAt(index);
        }
      }
      Enumeration sprEnum = this.ht_res_pool_data[poolType].keys();
      while (sprEnum.hasMoreElements()) {
        String sprKey = (String) sprEnum.nextElement();
        if (!excepSpr.containsKey(sprKey)) {
          this.ht_res_pool_data[poolType].remove(sprKey);
        }
      }
    } else {
      this.vec_res_pool_key[poolType].removeAllElements();
      this.ht_res_pool_data[poolType].clear();
    }
  }

  private void _PrintResPoolDebugInfo(int poolType) {
    if (Macro.BLN_RES_POOL_ADVANCED_Debug) {
      String info = "********************************************";
      DebugFrame.getInstance().logIn(info);
      info = "PoolType:" + poolType + "/ Size:" + this.vec_res_pool_key[poolType].size();
      DebugFrame.getInstance().logIn(info);
      for (int index = 0; index < this.vec_res_pool_key[poolType].size(); ++index) {
        ResPoolFactory.Element_key elemKeyTmp = (ResPoolFactory.Element_key) this.vec_res_pool_key[poolType].elementAt(index);
        info = "Index:" + index + "/Key:" + elemKeyTmp.res_key + " /Priority:" + elemKeyTmp.res_priority;
        DebugFrame.getInstance().logIn(info);
        if (this.ht_res_pool_data[poolType].containsKey(elemKeyTmp.res_key)) {
          QSpriteRes spriteRes = (QSpriteRes) this.ht_res_pool_data[poolType].get(elemKeyTmp.res_key);
          info = "Res ->Id:" + spriteRes.spriteId + " /Type:" + spriteRes.res_type;
        } else {
          info = "Res ->" + elemKeyTmp.res_key + "Lỗi! Không tồn tại!";
        }
        DebugFrame.getInstance().logIn(info);
        info = "********************";
        DebugFrame.getInstance().logIn(info);
      }
    }
  }

  class Element_key {

    int res_priority;
    String res_key;
    byte res_type;

    public Element_key(String res_key, int res_priority, byte res_type) {
      this.res_priority = res_priority;
      this.res_key = res_key;
      this.res_type = res_type;
    }
  }
}