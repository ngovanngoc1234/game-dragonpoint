package means;
import base.DCanvas;
import base.Macro;
import base.Param;
import common.DrawBase;
import face.GameUI;
import face.MenuUI;
import java.util.Vector;
import javax.microedition.lcdui.Graphics;
public class ChatContentFactory {
	private static ChatContentFactory ccf = null;
	Vector _vector = null;
	int intWidht = 0;
	int intChatX = 0;
	public byte bytChatLineNum;
	public static ChatContentFactory getInstance() {
		return ccf;
	}
	public ChatContentFactory() {
		ccf = this;
	}
	public void put(String _content, int _fontColor, byte _channel, String _name, int _num) {
		this.analysisChatContent(_name, _content, _fontColor, _channel);
		switch(_channel) {
		case 0:
		case 11:
			Param.getInstance().vChatSingleNote = this.setNoteVector(Param.getInstance().vChatSingleNote, this._vector, Macro.bytMaxChatNote);
			Param.getInstance().vChatNote = this.setNoteVector(Param.getInstance().vChatNote, this._vector, (byte)20);
			break;
		case 1:
			Param.getInstance().vChatWordNote = this.setNoteVector(Param.getInstance().vChatWordNote, this._vector, (byte)20);
			Param.getInstance().vChatNote = this.setNoteVector(Param.getInstance().vChatNote, this._vector, (byte)20);
			break;
		case 2:
			Param.getInstance().vChatMapNote = this.setNoteVector(Param.getInstance().vChatMapNote, this._vector, (byte)20);
			Param.getInstance().vChatNote = this.setNoteVector(Param.getInstance().vChatNote, this._vector, (byte)20);
			break;
		case 3:
			Param.getInstance().vChatTeamNote = this.setNoteVector(Param.getInstance().vChatTeamNote, this._vector, Macro.bytMaxChatNote);
			Param.getInstance().vChatNote = this.setNoteVector(Param.getInstance().vChatNote, this._vector, (byte)20);
			break;
		case 4:
			Param.getInstance().vChatConsortianNote = this.setNoteVector(Param.getInstance().vChatConsortianNote, this._vector, Macro.bytMaxChatNote);
			Param.getInstance().vChatNote = this.setNoteVector(Param.getInstance().vChatNote, this._vector, (byte)20);
		case 5:
		case 6:
		case 7:
		case 8:
		case 9:
		default:
			break;
		case 10:
			Param.getInstance().vChatRaceNote = this.setNoteVector(Param.getInstance().vChatRaceNote, this._vector, (byte)20);
			Param.getInstance().vChatNote = this.setNoteVector(Param.getInstance().vChatNote, this._vector, (byte)20);
		}
		if(DCanvas.getInstance().UMenu != null && MenuUI.getInstance().getState() == 42) {
			MenuUI.getInstance().blnSetChatNote = false;
			MenuUI.getInstance().setChatNote();
		}
		this._vector = null;
	}
	public Vector setNoteVector(Vector _vector, Vector _v, byte _max) {
		if(_vector == null) {
			_vector = new Vector();
		}
		_vector.insertElementAt(_v, 0);
		if(_vector.size() > _max) {
			for(int _vecIndex = _max; _vecIndex < _vector.size(); ++_vecIndex) {
				_vector.removeElementAt(_vecIndex);
			}
		}
		return _vector;
	}
	public Vector setNoteVectorScreen(Vector _vector, Vector _v, byte _max) {
		if(_vector == null) {
			_vector = new Vector();
		}
		_vector.addElement(_v);
		if(_vector.size() > _max) {
			for(int _vecIndex = _max; _vecIndex < _vector.size(); ++_vecIndex) {
				_vector.removeElementAt(_vecIndex);
			}
		}
		return _vector;
	}
	public boolean getString(String _stra, String _strb) {
		if(_stra.equals("1")) {
			if(_strb.equals("0") || _strb.equals("1") || _strb.equals("2") || _strb.equals("3") || _strb.equals("4") || _strb.equals("5") || _strb.equals("6") || _strb.equals("7") || _strb.equals("8") || _strb.equals("9")) {
				return true;
			}
		} else if(_stra.equals("2") && (_strb.equals("0") || _strb.equals("1") || _strb.equals("2") || _strb.equals("3") || _strb.equals("4") || _strb.equals("5") || _strb.equals("6"))) {
			return true;
		}
		return false;
	}
	public void analysisChatContent(String _name, String _info, int _color, byte _channel) {
		this.intChatX = this.intWidht = 0;
		String _strsPropContent = "";
		int _contentIndex = -1;
		this._vector = new Vector(1, 1);
		for(int i = 0; i < _info.length(); ++i) {
			int _indexs = _info.indexOf("#S");
			if(_indexs == -1) {
				this.separationFace(_name, _info, _color, _channel);
				_info = "";
			} else {
				String _aa;
				if(_indexs != 0) {
					_aa = _info.substring(0, _indexs);
					this.separationFace(_name, _aa, _color, _channel);
				}
				++_contentIndex;
				_aa = _info.substring(_indexs + 2, _indexs + 3);
				boolean var10 = true;
				int _bb;
				try {
					_bb = Integer.parseInt(_aa);
				} catch (Exception var18) {
					_bb = 1;
				}
				if(_bb < 0 || _bb > Macro.INT_PROP_COLOR.length) {
					_bb = 1;
				}
				int _tempcolor = Macro.INT_PROP_COLOR[_bb];
				String _temp1 = _info.substring(_indexs + 3);
				int _indexe0 = _temp1.indexOf("[");
				String _id = _temp1.substring(1, _indexe0);
				_temp1 = _temp1.substring(_indexe0);
				String _temp2 = "";
				int _indexe = _temp1.indexOf("]");
				if(_indexe != -1) {
					_temp2 = _temp1.substring(0, _indexe + 1);
				}
				StringBuffer _sb = new StringBuffer();
				_sb.append(_strsPropContent);
				_sb.append("#S");
				_sb.append(_bb);
				_sb.append("F");
				_sb.append(_id);
				_sb.append(_temp1.substring(0, _indexe + 1));
				_strsPropContent = _sb.toString();
				this.intWidht += Macro.font.stringWidth(_temp2);
				this.addWordSection(_name, this.intWidht, Macro.SCREEN_WIDTH, _tempcolor, _temp2, _channel);
				_info = _temp1.substring(_indexe + 1);
				i = -1;
			}
		}
		if(_contentIndex != -1) {
			((ChatContent)this._vector.elementAt(0)).strsContent = _contentIndex + 1 + _strsPropContent;
		}
	}
	private void separationFace(String _name, String _str, int _color, byte _channel) {
		for(int i = 0; i < _str.length(); ++i) {
			int _index = _str.indexOf("#C");
			if(_index != -1) {
				String _a;
				if(_index != 0) {
					_a = _str.substring(0, _index);
					this.intWidht += Macro.font.stringWidth(_a);
					this.addWordSection(_name, this.intWidht, Macro.SCREEN_WIDTH, _color, _a, _channel);
				}
				_str = _str.substring(_index);
				_a = _str.substring(2, 3);
				String _b = _str.substring(3, 4);
				if(getInstance().getString(_a, _b)) {
					ChatContent _cc = new ChatContent();
					_cc.imageID = (byte)(Integer.parseInt(_str.substring(2, 4)) - 10);
					_cc.type = 2;
					_cc.name = _name;
					if(Macro.SCREEN_WIDTH - this.intWidht >= 14) {
						_cc.mX = this.intChatX;
						this.intChatX += 14;
						_cc.mY = 0;
						this.intWidht += 14;
					} else {
						this.intChatX = 0;
						_cc.mX = this.intChatX;
						_cc.mY = 1;
						this.intWidht = 14;
					}
					_cc.channel = _channel;
					this._vector.addElement(_cc);
					_str = _str.substring(4);
				} else {
					this.intWidht += Macro.font.stringWidth(_str);
					this.addWordSection(_name, this.intWidht, Macro.SCREEN_WIDTH, _color, _str, _channel);
					_str = "";
				}
				i = -1;
			} else {
				this.intWidht += Macro.font.stringWidth(_str);
				this.addWordSection(_name, this.intWidht, Macro.SCREEN_WIDTH, _color, _str, _channel);
				_str = "";
			}
		}
	}
	public void addWordSection(String _name, int _w, int _mw, int _color, String _s, byte _channel) {
		ChatContent _cc = null;
		int _lenght = _w - Macro.font.stringWidth(_s);
		if(_w > _mw) {
			int _tempw = _mw - _lenght;
			int _index = 0;
			boolean _index1 = false;
			if(_tempw != 0) {
				for(int j1 = 1; j1 <= _s.length(); ++j1) {
					_index1 = false;
					int _temp = Macro.font.stringWidth(_s.substring(0, j1));
					if(_temp > _tempw) {
						String s3 = _s.substring(0, j1 - 1);
						_cc = new ChatContent();
						_cc.type = 1;
						_cc.name = _name;
						_cc.character = s3;
						_cc.fontColor = _color;
						_cc.mY = _index == 0 ? 0 : 1;
						if(_cc.mY == 1) {
							_cc.mX = 0;
							this.intChatX = this.intWidht = Macro.font.stringWidth(s3);
						} else {
							_cc.mX = this.intChatX;
							this.intChatX += Macro.font.stringWidth(s3);
						}
						_cc.channel = _channel;
						this._vector.addElement(_cc);
						_s = _s.substring(j1 - 1);
						_tempw = _mw;
						j1 = 0;
						++_index;
						_index1 = true;
					}
				}
				if(!_index1) {
					_cc = new ChatContent();
					_cc.type = 1;
					_cc.name = _name;
					_cc.character = _s;
					_cc.fontColor = _color;
					_cc.mY = _index == 0 ? 0 : 1;
					if(_cc.mY == 1) {
						_cc.mX = 0;
						this.intChatX = this.intWidht = Macro.font.stringWidth(_s);
					} else {
						_cc.mX = 0;
						this.intChatX += Macro.font.stringWidth(_s);
					}
					_cc.channel = _channel;
					this._vector.addElement(_cc);
				}
			} else {
				_cc = new ChatContent();
				_cc.type = 1;
				_cc.name = _name;
				_cc.character = _s;
				_cc.fontColor = _color;
				_cc.mY = 1;
				if(_cc.mY == 1) {
					_cc.mX = 0;
					this.intChatX = this.intWidht = Macro.font.stringWidth(_s);
				} else {
					_cc.mX = this.intChatX;
					this.intChatX += Macro.font.stringWidth(_s);
				}
				_cc.channel = _channel;
				this._vector.addElement(_cc);
			}
		} else {
			_cc = new ChatContent();
			_cc.type = 1;
			_cc.name = _name;
			_cc.character = _s;
			_cc.fontColor = _color;
			_cc.mY = 0;
			if(_cc.mY == 1) {
				_cc.mX = 0;
				this.intChatX = this.intWidht = Macro.font.stringWidth(_s);
			} else {
				_cc.mX = this.intChatX;
				this.intChatX += Macro.font.stringWidth(_s);
			}
			_cc.channel = _channel;
			this._vector.addElement(_cc);
		}
	}
	public void draw(Graphics g) {
		int _x = 0;
		int _y = 0;
		g.setColor(16777215);
		g.fillRect(0, 20, Macro.SCREEN_WIDTH, 100);
		for(int i = 0; i < this._vector.size(); ++i) {
			ChatContent _cc = (ChatContent)this._vector.elementAt(i);
			if(_cc.type == 1) {
				if(_cc.mY == 1) {
					_y += Macro.FONTHEIGHT;
					_x = 0;
				}
				g.setColor(_cc.fontColor);
				g.drawString(_cc.character, _x, 20 + _y, 20);
				_x += Macro.font.stringWidth(_cc.character);
			} else {
				if(_cc.mY == 1) {
					_y += Macro.FONTHEIGHT;
					_x = 0;
				}
				Param.getInstance().sprface.drawAnimationFrame(g, _cc.imageID, 0, _x + 7, 20 + _y + 7);
				_x += 14;
			}
		}
	}
	public void drawChat(Graphics g) {
		if(Param.getInstance().vChatNote != null) {
			g.setClip(0, Macro.SCREEN_GAME_HEIGHT - GameUI.getInstance().bytMsgNumber * Macro.FONTHEIGHT - 36, Macro.SCREEN_WIDTH, GameUI.getInstance().bytMsgNumber * Macro.FONTHEIGHT);
			if(!GameUI.getInstance().blnChannelType) {
				for(byte i = 0; i < this.bytChatLineNum; ++i) {
					DrawBase.drawRGB(g, (byte)3, 0, Macro.SCREEN_GAME_HEIGHT - (i + 1) * Macro.FONTHEIGHT - 36, Macro.SCREEN_WIDTH, Macro.FONTHEIGHT);
				}
			}
			this.bytChatLineNum = 0;
			int _y = Macro.SCREEN_GAME_HEIGHT - Macro.FONTHEIGHT - 36;
			for(int i = 0; i < Param.getInstance().vChatNote.size() && i >= 0; ++i) {
				Vector _vector = (Vector)Param.getInstance().vChatNote.elementAt(i);
				byte _index = -1;
				for(short j = (short)(_vector.size() - 1); j >= 0; --j) {
					ChatContent _cc = (ChatContent)_vector.elementAt(j);
					if(GameUI.getInstance().bytMsgShowType == 0 || GameUI.getInstance().bytMsgShowType == 1 && _cc.channel != 1) {
						_index = 0;
						if(_cc.type == 2) {
							int var10004 = _cc.mX + 7;
							Param.getInstance().sprface.drawAnimationFrame(g, _cc.imageID, 0, var10004, _y + (Macro.FONTHEIGHT - 14) / 2 + 7);
						} else {
							g.setColor(_cc.fontColor);
							g.drawString(_cc.character, _cc.mX, _y, 20);
						}
						if(_cc.mY == 1) {
							_y -= Macro.FONTHEIGHT;
							++this.bytChatLineNum;
							if(this.bytChatLineNum > GameUI.getInstance().bytMsgNumber) {
								break;
							}
						}
					}
				}
				if(_index == 0) {
					_y -= Macro.FONTHEIGHT;
					++this.bytChatLineNum;
					if(this.bytChatLineNum > GameUI.getInstance().bytMsgNumber) {
						break;
					}
				}
			}
			DCanvas.getInstance().clearScreen();
		}
	}
}