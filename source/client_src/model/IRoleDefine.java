package model;

public interface IRoleDefine {

  int ROLE_PARTS_NULL = -1;
  int ROLE_PARTS_NULL_2 = 0;
  byte ROLE_PARTS_SYNC_NONE = 0;
  byte ROLE_PARTS_SYNC_FORCE = 1;
  int ROLE_PARTS_RES_PNG = 0;
  int ROLE_PARTS_RES_ANU = 1;
  int ROLE_PARTS_RES_COUNT = 2;
  int ROLE_COLNE_ID = -9999;
  int ROLE_PARTS_DEFAULT_INDEX = 0;
  int ROLE_PARTS_DEFAULT_NUM = 1;
  int ROLE_PARTS_UP_LAYER_SKILL_NUM_MAX = 5;
  int ROLE_PARTS_DOWN_LAYER_SKILL_NUM_MAX = 5;
  byte ROLE_PARTS_UP_LAYER = 1;
  byte ROLE_PARTS_DOWN_LAYER = 2;
  byte ROLE_PARTS_LAYER_COUNT = 3;
  int ROLE_SKILL_TARGET_TYPE_NULL = -1;
  int ROLE_SKILL_TARGET_TYPE_SELF = 0;
  int ROLE_SKILL_TARGET_TYPE_ENEMY = 1;
  int ROLE_SKILL_TARGET_TYPE_FRIEND = 2;
  int ROLE_SKILL_TARGET_TYPE_FRIEND_DEAD = 3;
  int ROLE_SKILL_TARGET_NOT_NEED = 0;
  int ROLE_SKILL_TARGET_NEED = 1;
  int ROLE_SKILL_CONTINUS_INSTANT = 0;
  int ROLE_SKILL_DIRECTION_SINGLE = 0;
  int ROLE_SKILL_DIRECTION_MULTI = 1;
  int ROLE_SKILL_FRAME_MAX_NONE = 0;
  int ROLE_SKILL_FRAME_MAX_FOREVER = -1;
  byte ROLE_SKILL_END_TYPE = 0;
  byte ROLE_SKILL_END_ID = 1;
  byte ROLE_SKILL_END_PIC = 2;
  byte ROLE_SKILL_END_ANU = 3;
  byte ROLE_SKILL_END_LAYER = 4;
  byte ROLE_SKILL_END_DISPLAY_OFF = 5;
  byte ROLE_SKILL_END_COUNT = 6;
  int ROLE_SKILL_NULL = -1;
  int ROLE_SELECT_NULL = -1;
  byte ROLE_SKILL_DEFAULT_MUSIC = 1;
  byte ROLE_SKILL_DEFAULT_LAYER = 0;
  byte ROLE_SKILL_DEFAULT_LOOP = 1;
  byte ROLE_SKILL_DEFAULT_DELAY = 0;
  byte ROLE_SKILL_TYPE_NONE = -1;
  byte ROLE_SKILL_TYPE_ACTIVE_ATTACK = 0;
  byte ROLE_SKILL_TYPE_PASSIVE_ATTACK = 1;
  byte ROLE_SKILL_TYPE_ALL = 2;
  byte ROLE_SKILL_TYPE_ATTACK_EFFECT = 0;
  byte ROLE_SKILL_TYPE_ATTACKED_EFFECT = 1;
  byte ROLE_SKILL_TYPE_BUF = 1;
  byte ROLE_SKILL_TYPE_DEBUF = 2;
  int ROLE_SKILL_IMMOBILITY_TIME = 1000;
  int ROLE_SKILL_LAYER_UP = 1;
  int ROLE_SKILL_LAYER_DOWN = 2;
  int ROLE_SKILL_DISPLAY_POS_NONE = 0;
  int ROLE_SKILL_DISPLAY_POS_BOTTOM = 1;
  int ROLE_SKILL_DISPLAY_POS_CENTER = 2;
  int ROLE_SKILL_DISPLAY_POS_TOP = 3;
  int ROLE_SKILL_DISPLAY_POS_COUNT = 4;
  int ROLE_FLAG_ATTACK_PK = 1;
  int ROLE_FLAG_ATTACK_NON_PK = 2;
  int ROLE_FLAG_NON_ATTACK_PK = 3;
  int ROLE_FLAG_NON_ATTACK_NON_PK = 4;
  int ROLE_FLAG_ATTACK_PK_COUNT = 5;
  int ROLE_FLAG_NON_ATTACK = 0;
  int ROLE_FLAG_ATTACK = 1;
  int ROLE_FLAG_NON_SEE = 0;
  int ROLE_FLAG_SEE = 1;
  int ROLE_INSTALL_NOW = 1;
  int ROLE_CHANGE_PARTS_ON = 0;
  int ROLE_CHANGE_PARTS_OFF = 1;
  int ROLE_CHANGE_MSG_PARTS_HEADWEAR = 0;
  int ROLE_CHANGE_MSG_PARTS_EQUIP = 1;
  int ROLE_CHANGE_MSG_PARTS_WEAPON = 6;
  short ROLE_PORTRAIT_BASE_PNG_ID = 1301;
  int ROLE_PORTRAIT_NUM = 10;
  byte ROLE_STATE_CARTON_NONE = 0;
  byte ROLE_STATE_CARTON_ENTER_JUMP_IN = 1;
  byte ROLE_STATE_CARTON_LEAVE_JUMP_IN = 2;
  byte ROLE_STATE_CARTON_LEVEL_UP = 3;
  String ROLE_LEVEL_UP_RES = "levelup";
  int ROLE_LEVEL_UP_ANIMATION_ID = 0;
  String ROLE_ENTER_JUMP_RES = "transporteffect01";
  int ROLE_ENTER_JUMP_ANIMATION_ID = 0;
  int MONSTER_PARAM_PNG_ID = 0;
  int MONSTER_PARAM_ANU_ID = 1;
  int MONSTER_PARAM_NUM = 2;
  int MONSTER_PARAM_SIZE = 3;
  int MONSTER_PARAM_HEIGHT = 4;
  int MONSTER_PARAM_SHADOW_SIZE = 5;
  int MONSTER_PARAM_COUNT = 6;
  int MONSTER_PORTRAIT_ANIM_ID = 0;
  int MONSTER_PORTRAIT_OTHER_ANIM_WIDTH = 25;
  int MONSTER_PORTRAIT_OTHER_ANIM_HEIGHT = 25;
  int MONSTER_PORTRAIT_LEFT_X_OFF = 19;
  int MONSTER_PORTRAIT_LEFT_Y_OFF = 15;
  int MONSTER_PORTRAIT_RIGHT_X_OFF = 3;
  int MONSTER_PORTRAIT_RIGHT_Y_OFF = 3;
  int MONSTER_PORTRAIT_HP_MP_X_OFF = 3;
  int MONSTER_PORTRAIT_HP_Y_OFF = 7;
  int MONSTER_PORTRAIT_MP_Y_OFF = 14;
  int MONSTER_PORTRAIT_LV_Y_OFF = 17;
  int ROLE_PORTAIT_RIGHT_X_OFF = 20;
  String MONSTER_DEAD_RES = "deadman";
  int MONSTER_DEAD_ANIMATION_ID = 0;
  int MONSTER_DEAD_FLASH_FRAME_MAX = 5;
  int MONSTER_CHAT_SELF_TIME = 50;
  byte[] MONSTER_SPEED = new byte[] {
    8,
    6,
    4,
    3,
    2
  };
  byte NPC_DEFAULT_ANIMATION_PORTRAIT_ID = 0;
  byte NPC_DEFAULT_ANIMATION_ID = 1;
  byte ROLE_STATE_CONCEL_NONE = 0;
  byte ROLE_STATE_CONCEL_EXCEPT_ME = 1;
  byte ROLE_STATE_CONCEL = 2;
  int TASK_PARAM_ID = 0;
  int TASK_PARAM_PNG_ID = 1;
  int TASK_PARAM_ANU_ID = 2;
  int TASK_PARAM_PIC_SIZE = 3;
  int TASK_PARAM_HEIGHT = 4;
  int TASK_PARAM_SHADOW_SIZE = 5;
  int TASK_PARAM_COUNT = 6;
  int TASK_BOX_STATE_NONE = -1;
  int TASK_BOX_STATE_PORTRAIT = 0;
  int TASK_BOX_STATE_NORMAL = 1;
  int TASK_BOX_SHINE_ANIMATION = 0;
  int TEAM_STATE_OCCU_NONE = 0;
  int TEAM_STATE_OCCU_TEAMER = 1;
  int TEAM_STATE_OCCU_SUB_LEADER = 2;
  int TEAM_STATE_OCCU_LEADER = 3;
  String MONSTER_BOX_PNG_ID = "bag";
  String MONSTER_BOX_ANU_ID = "bag";
  int BOX_STATE_NONE = -1;
  int BOX_STATE_PORTRAIT = 0;
  int BOX_STATE_NORMAL = 1;
  int BOX_STATE_SHINE = 2;
  int BOX_STATE_DISAPPEAR = 3;
  int ROLE_COUNRTY_HUMANG = 1;
  int ROLE_COUNRTY_GHOST = 2;
  int ROLE_COUNTRY_COUNT = 2;
  int ROLE_COUNTRY_ALL = 2;
  int ROLE_OCCU_PHYSICS = 1;
  int ROLE_OCCU_RANGER = 2;
  int ROLE_OCCU_MAGIC = 3;
  int ROLE_OCCU_PRIEST = 4;
  int ROLE_OCCU_HIENGIA = 5;
  int ROLE_OCCU_COUNT = 5;
  int ROLE_GENDER_MALE = 1;
  int ROLE_GENDER_FEMALE = 2;
  int ROLE_GENDER_COUNT = 2;
  int ROLE_GENDER_ALL = 2;
  int ROLE_WEAPON_TYPE_MAX = 6;
  int ROLE_WEAPON_DAGGER = 601;
  int ROLE_WEAPON_HAMMER = 602;
  int ROLE_WEAPON_STICK = 603;
  int ROLE_WEAPON_BOW = 604;
  int ROLE_WEAPON_SWORD = 605;
  int ROLE_WEAPON_QUAT = 606;
  int ROLE_WEAPON_COUNT = 607;
  int ROLE_WEAPON_ALL = 607;
  byte dIRECTION_UP = 0;
  byte dIRECTION_DOWN = 1;
  byte dIRECTION_LEFT = 2;
  byte dIRECTION_RIGHT = 3;
  byte dIRECTION_COUNT = 4;
  int ROLE_ANIM_IMAGE_WIDTH = 29;
  int ROLE_ANIM_IMAGE_HEIGHT = 48;
  byte ROLE_ANIM_IMAGE_PIC_SIZE = 1;
  int ROLE_PORTRAIT_IMAGE_X = 20;
  int ROLE_PORTRAIT_IMAGE_Y = 20;
  int ROLE_PORTRAIT_IMAGE_SIZE_WIDTH = 20;
  int ROLE_PORTRAIT_IMAGE_SIZE_HEIGHT = 20;
  int ROLE_PORTRAIT_IMAGE_ROLE_WIDTH = 40;
  int ROLE_PORTRAIT_IMAGE_ROLE_HEIGHT = 40;
  int ROLE_CHECK_RES_DISTANT_TIME = 500;
  byte[] ROLE_SPEED = new byte[] {
    8,
    6,
    3,
    2,
    1
  };
  int EQUIP_ANIM_STEP = 5;
  byte ROLE_HEAD = 0;
  byte ROLE_HAIR = 1;
  byte ROLE_HEADWEAR = -1;
  byte ROLE_EQUIP = 2;
  byte ROLE_LEG = 3;
  byte ROLE_WEAPON = 4;
  byte ROLE_PET = 5;
  byte ROLE_EFFECT_EQUIP = 6;
  byte ROLE_EFFECT_EQUIP_ROUND = 7;
  byte ROLE_EFFECT_WEAPON_ATTACK = 8;
  byte ROLE_EFFECT_WEAPON_ROUND = 9;
  byte ROLE_EFFECT_SKILL_UP_LAYER = 10;
  byte ROLE_EFFECT_SKILL_DOWN_LAYER = 11;
  byte ROLE_SOUL_DEAD = 12;
  byte ROLE_DEMON_TAIL = 13;
  byte ROLE_SHADE = 14;
  byte ROLE_PARTS_COUNT = 15;
  byte ROLE_ACTION_STAND = 0;
  byte ROLE_ACTION_WALK = 1;
  byte ROLE_ACTION_ATTACK_BJ = 2;
  byte ROLE_ACTION_ATTACK_KAN = 3;
  byte ROLE_ACTION_ATTACK_KAN_2 = 4;
  byte ROLE_ACTION_STAND_CHONG = 5;
  byte ROLE_ACTION_WALK_CHONG = 6;
  byte ROLE_ACTION_ATTACK_BISHOUCI = 7;
  byte ROLE_ACTION_ATTACK_GONGJIAN = 8;
  byte ROLE_ACTION_ATTACK_SIFA = 9;
  byte ROLE_ACTION_ATTACK_HOUJIAO = 10;
  byte ROLE_ACTION_DEAD = 11;
  byte ROLE_ACTION_COUNT = 12;
  byte[][] ROLE_LAYER_TABLE = new byte[][] {
    {
      14,
      11,
      15,
      4,
      2,
      0,
      1,
      -1,
      9,
      13,
      7,
      6,
      10,
      -1,
      5,
      3
    },
    {
      14,
      11,
      13,
      15,
      2,
      0,
      1,
      -1,
      4,
      9,
      7,
      6,
      10,
      -1,
      5,
      3
    },
    {
      14,
      11,
      13,
      15,
      2,
      0,
      1,
      -1,
      4,
      9,
      7,
      6,
      10,
      -1,
      5,
      3
    },
    {
      14,
      11,
      4,
      13,
      15,
      2,
      9,
      0,
      1,
      -1,
      7,
      6,
      10,
      -1,
      5,
      3
    },
    {
      14,
      11,
      4,
      13,
      15,
      2,
      9,
      0,
      1,
      -1,
      7,
      6,
      10,
      -1,
      5,
      3
    },
    {
      14,
      11,
      15,
      2,
      0,
      1,
      -1,
      13,
      4,
      9,
      7,
      7,
      6,
      10,
      -1,
      5,
      3
    },
    {
      14,
      11,
      4,
      9,
      13,
      15,
      2,
      0,
      1,
      -1,
      7,
      6,
      10,
      -1,
      5,
      3
    },
    {
      14,
      11,
      4,
      9,
      13,
      15,
      2,
      0,
      1,
      -1,
      7,
      6,
      10,
      -1,
      5,
      3
    },
    {
      14,
      11,
      4,
      0,
      1,
      -1,
      13,
      15,
      2,
      9,
      7,
      6,
      10,
      -1,
      5,
      3
    },
    {
      14,
      11,
      4,
      0,
      1,
      -1,
      13,
      15,
      2,
      9,
      7,
      6,
      10,
      -1,
      5,
      3
    },
    {
      14,
      11,
      15,
      2,
      0,
      1,
      -1,
      13,
      4,
      6,
      10,
      -1,
      5,
      3
    },
    {
      14,
      11,
      4,
      13,
      15,
      2,
      0,
      1,
      -1,
      6,
      10,
      -1,
      5,
      3
    },
    {
      14,
      11,
      4,
      13,
      15,
      2,
      0,
      1,
      -1,
      6,
      10,
      -1,
      5,
      3
    },
    {
      14,
      11,
      4,
      13,
      15,
      2,
      0,
      1,
      -1,
      6,
      10,
      -1,
      5,
      3
    },
    {
      14,
      11,
      4,
      13,
      15,
      2,
      0,
      1,
      -1,
      6,
      10,
      -1,
      5,
      3
    },
    {
      14,
      11,
      8,
      4,
      15,
      2,
      0,
      1,
      -1,
      13,
      6,
      10,
      -1,
      5,
      3
    },
    {
      14,
      11,
      13,
      15,
      2,
      0,
      1,
      -1,
      4,
      8,
      6,
      10,
      -1,
      5,
      3
    },
    {
      14,
      11,
      13,
      15,
      2,
      0,
      1,
      -1,
      4,
      8,
      6,
      10,
      -1,
      5,
      3
    },
    {
      14,
      11,
      0,
      1,
      -1,
      15,
      13,
      2,
      4,
      8,
      6,
      10,
      -1,
      5,
      3
    },
    {
      14,
      11,
      0,
      1,
      -1,
      15,
      13,
      2,
      4,
      8,
      6,
      10,
      -1,
      5,
      3
    },
    {
      14,
      11,
      8,
      4,
      15,
      2,
      0,
      1,
      -1,
      13,
      6,
      10,
      -1,
      5,
      3
    },
    {
      14,
      11,
      13,
      15,
      2,
      0,
      1,
      -1,
      4,
      8,
      6,
      10,
      -1,
      5,
      3
    },
    {
      14,
      11,
      13,
      15,
      2,
      0,
      1,
      -1,
      4,
      8,
      6,
      10,
      -1,
      5,
      3
    },
    {
      14,
      11,
      0,
      1,
      -1,
      15,
      13,
      2,
      4,
      8,
      6,
      10,
      -1,
      5,
      3
    },
    {
      14,
      11,
      0,
      1,
      -1,
      15,
      13,
      2,
      4,
      8,
      6,
      10,
      -1,
      5,
      3
    },
    {
      14,
      11,
      5,
      15,
      2,
      0,
      1,
      -1,
      13,
      4,
      9,
      7,
      10,
      -1,
      5,
      3
    },
    {
      14,
      11,
      4,
      9,
      15,
      2,
      0,
      1,
      -1,
      7,
      5,
      10,
      -1,
      5,
      3
    },
    {
      14,
      11,
      4,
      9,
      15,
      2,
      0,
      1,
      -1,
      7,
      5,
      10,
      -1,
      5,
      3
    },
    {
      14,
      11,
      4,
      9,
      5,
      13,
      15,
      2,
      0,
      1,
      -1,
      7,
      10,
      -1,
      5,
      3
    },
    {
      14,
      11,
      4,
      9,
      5,
      13,
      15,
      2,
      0,
      1,
      -1,
      7,
      10,
      -1,
      5,
      3
    },
    {
      14,
      11,
      5,
      15,
      2,
      0,
      1,
      -1,
      13,
      4,
      9,
      7,
      10,
      -1,
      5,
      3
    },
    {
      14,
      11,
      4,
      9,
      15,
      2,
      0,
      1,
      -1,
      7,
      5,
      10,
      -1,
      5,
      3
    },
    {
      14,
      11,
      4,
      9,
      15,
      2,
      0,
      1,
      -1,
      7,
      5,
      10,
      -1,
      5,
      3
    },
    {
      14,
      11,
      4,
      9,
      5,
      13,
      15,
      2,
      0,
      1,
      -1,
      7,
      10,
      -1,
      5,
      3
    },
    {
      14,
      11,
      4,
      9,
      5,
      13,
      15,
      2,
      0,
      1,
      -1,
      7,
      10,
      -1,
      5,
      3
    },
    {
      14,
      11,
      8,
      4,
      15,
      2,
      0,
      1,
      -1,
      13,
      10,
      -1,
      5,
      3
    },
    {
      14,
      11,
      15,
      13,
      2,
      0,
      1,
      -1,
      4,
      8,
      10,
      -1,
      5,
      3
    },
    {
      14,
      11,
      15,
      13,
      2,
      0,
      1,
      -1,
      4,
      8,
      10,
      -1,
      5,
      3
    },
    {
      14,
      11,
      8,
      4,
      0,
      1,
      -1,
      15,
      13,
      2,
      10,
      -1,
      5,
      3
    },
    {
      14,
      11,
      8,
      4,
      0,
      1,
      -1,
      15,
      13,
      2,
      10,
      -1,
      5,
      3
    },
    {
      14,
      11,
      8,
      4,
      15,
      13,
      2,
      0,
      1,
      -1,
      10,
      -1,
      5,
      3
    },
    {
      14,
      11,
      15,
      13,
      2,
      0,
      1,
      -1,
      4,
      8,
      10,
      -1,
      5,
      3
    },
    {
      14,
      11,
      15,
      13,
      2,
      0,
      1,
      -1,
      4,
      8,
      10,
      -1,
      5,
      3
    },
    {
      14,
      11,
      0,
      1,
      -1,
      15,
      13,
      2,
      4,
      8,
      10,
      -1,
      5,
      3
    },
    {
      14,
      11,
      0,
      1,
      -1,
      15,
      13,
      2,
      4,
      8,
      10,
      -1,
      5,
      3
    },
    {
      14,
      11,
      4,
      15,
      13,
      2,
      0,
      1,
      -1,
      10,
      -1,
      5,
      3
    },
    {
      14,
      11,
      13,
      15,
      2,
      0,
      1,
      -1,
      4,
      10,
      -1,
      5,
      3
    },
    {
      14,
      11,
      13,
      15,
      2,
      0,
      1,
      -1,
      4,
      10,
      -1,
      5,
      3
    },
    {
      14,
      11,
      4,
      0,
      1,
      -1,
      15,
      13,
      2,
      10,
      -1,
      5,
      3
    },
    {
      14,
      11,
      4,
      0,
      1,
      -1,
      15,
      13,
      2,
      10,
      -1,
      5,
      3
    },
    {
      14,
      11,
      15,
      2,
      0,
      1,
      -1,
      13,
      10,
      -1,
      5,
      3
    },
    {
      14,
      11,
      13,
      15,
      0,
      1,
      -1,
      2,
      10,
      -1,
      5,
      3
    },
    {
      14,
      11,
      13,
      15,
      0,
      1,
      -1,
      2,
      10,
      -1,
      5,
      3
    },
    {
      14,
      11,
      0,
      1,
      -1,
      15,
      13,
      2,
      10,
      -1,
      5,
      3
    },
    {
      14,
      11,
      0,
      1,
      -1,
      15,
      13,
      2,
      10,
      -1,
      5,
      3
    },
    {
      12
    },
    {
      12
    },
    {
      12
    },
    {
      12
    },
    {
      12
    }
  };
  byte MONSTER_dIRECTION_LEFT = 0;
  byte MONSTER_dIRECTION_RIGHT = 1;
  byte MONSTER_dIRECTION_COUNT = 2;
  byte MONSTER_ACTION_STAND = 0;
  byte MONSTER_ACTION_WALK = 1;
  byte MONSTER_ACTION_ATTACK = 2;
  byte MONSTER_ACTION_COUNT = 3;
  int dIRECTION_ALL = 4;
  byte MONSTER_STATE_SEE_NONE = 0;
  byte MONSTER_STATE_SEE = 1;
  byte MONSTER_STATE_CARTON_LEAVE_FIGHTING = 1;
  byte MONSTER_STATE_CARTON_CATCH_SOUL = 2;
  byte MONSTER_STATE_CARTON_METAMORPHOSIS = 3;
  byte MONSTER_STATE_CARTON_INVISIBILITY = 4;
  byte MONSTER_STATE_CARTON_DISPLAY = 5;
  byte PET_TYPE_AGGCHILD = 0;
  byte PET_TYPE_RIDING = 1;
  byte PET_TYPE_FIGHT = 2;
  byte PET_ACTION_STAND = 0;
  byte PET_ACTION_WALK = 1;
  byte PET_ACTION_ATTACK = 2;
  byte PET_ACTION_COUNT = 3;
  byte[] ROLE_DEFUALT_PARTS = new byte[] {
    0,
    1,
    3,
    13,
    12
  };
  byte[] ROLE_FOUNDATION_PARTS = new byte[] { - 1,
    2,
    7,
    4,
    5,
    6,
    8,
    9
  };
  String[] ROLE_OCCU_NAME = new String[] {
    "Lực Sĩ",
    "Sái Hầu",
    "Pháp Sư",
    "Phù Thủy",
    "Hiền Giả",
    "Lực Sĩ Kim Cang",
    "Lực Sĩ Kình Thiên",
    "Lực Sĩ La Sát",
    "Lực Sĩ Tu La",
    "Sái Hầu Lệ Kiếm",
    "Sái Hầu Thần Tiễn",
    "Sái Hầu Huyết Nhẫn",
    "Sái Hầu Quỷ Nghệ",
    "Pháp Sư Dục Hỏa",
    "Pháp Sư Thiên Cơ",
    "Pháp Sư Viêm Ma",
    "Pháp Sư Huyền Minh",
    "Phù Thủy Diệu Thủ",
    "Phù Thủy Linh Tuyền",
    "Phù Thủy Huyết Tế",
    "Phù Thủy Âm Dương",
    "Hiền Giả Viêm Đế",
    "Hiền Giả Thần Cơ",
    "Hiền Giả Hoa Lê",
    "Hiền Giả Thạch Cơ"
  };
  int ROLE_OCCU_BASE_NUM = 5;
  int ROLE_OCCU_EXTEND_NUM = 10;
}