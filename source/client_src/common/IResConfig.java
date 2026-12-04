package common;
public interface IResConfig {
	short ROLE_CONFIG_CHOOSE_FRAME = 0;
	short ROLE_CONFIG_ROLE_VIEW_ATTRI_TXT = 1;
	short ROLE_CONFIG_TAB_RES = 2;
	short ROLE_CONFIG_NETLOAD = 3;
	short ROLE_CONFIG_ROLE_PORTRAIT = 4;
	short ROLE_CONFIG_MONEY = 5;
	byte ROLE_CONFIG_ANU = 0;
	byte ROLE_CONFIG_PNG = 1;
	byte ROLE_CONFIG_PATH = 2;
	byte ROLE_CONFIG_COUNT = 3;
	String[][] RES_CONFIG = new String[][]{{"frame", "frame", "ui"}, {"bagfont", "bagfont", "ui"}, {"tab", "tab", "ui"}, {"tortoise", "tortoise", "ingame"}, {"309", "309", "ui"}, {"money", "money", "ui"}};
}