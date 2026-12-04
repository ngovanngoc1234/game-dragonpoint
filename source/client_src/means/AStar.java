package means;
import java.util.Vector;
import model.Map;
public class AStar {
	private byte bytEndX;
	private byte bytEndY;
	private Vector vOpen;
	private Vector vClose;
	private byte bytMaxStep;
	private byte bytPassType;
	public AStar(byte _startX, byte _startY, byte _EndX, byte _EndY, byte _stepMax, byte _type) {
		this.bytPassType = _type;
		if(this.checkPass((byte)1, _EndX, _EndY)) {
			if(_startX != _EndX || _startY != _EndY) {
				this.bytMaxStep = _stepMax;
				this.bytEndX = _EndX;
				this.bytEndY = _EndY;
				this.vOpen = new Vector(1, 1);
				this.vClose = new Vector(1, 1);
				AStar.cNode cn = new AStar.cNode((AStar.cNode)null);
				cn.setNode(_startX, _startY, (byte)2, (AStar.cNode)null);
				this.vOpen.addElement(cn);
			}
		}
	}
	private void addOpen(AStar.cNode _cn) {
		byte _dx = 0;
		byte _dy = 0;
		byte _D = 0;
		label80:
		for(byte i = 0; i < 4; ++i) {
			boolean _isPass = true;
			AStar.cNode cnnext = new AStar.cNode((AStar.cNode)null);
			if(i == 0) {
				_dx = (byte)(_cn.X + 1);
				_dy = (byte)_cn.Y;
				_D = 4;
			} else if(i == 1) {
				_dx = (byte)(_cn.X - 1);
				_dy = (byte)_cn.Y;
				_D = 3;
			} else if(i == 2) {
				_dx = (byte)_cn.X;
				_dy = (byte)(_cn.Y + 1);
				_D = 2;
			} else if(i == 3) {
				_dx = (byte)_cn.X;
				_dy = (byte)(_cn.Y - 1);
				_D = 1;
			}
			if(this.bytEndX != _dx || this.bytEndY != _dy) {
				_isPass = this.checkPass(this.bytPassType, _dx, _dy);
				if(!_isPass) {
					continue;
				}
			}
			if(this.bytPassType == 0 && (_dx != this.bytEndX || _dy != this.bytEndY)) {
				short _tempEvent = Map.getInstance().shtsMapEvent[_dy][_dx];
				if(_tempEvent > 0 && _tempEvent >= 101 && _tempEvent < 201) {
					_tempEvent = (short)(_tempEvent - 101);
					AStar.cNode _c = new AStar.cNode((AStar.cNode)null);
					_c.setNode(_dx, _dy, _D, _cn);
					this.vClose.addElement(_c);
					_dx = Map.getInstance().bytInJumpPlace[_tempEvent][2];
					_dy = Map.getInstance().bytInJumpPlace[_tempEvent][3];
				}
			}
			AStar.cNode cnHave;
			int l;
			for(l = 0; l < this.vClose.size(); ++l) {
				cnHave = (AStar.cNode)this.vClose.elementAt(l);
				if(_dx == cnHave.X && _dy == cnHave.Y) {
					continue label80;
				}
			}
			cnnext.setNode(_dx, _dy, _D, _cn);
			for(l = 0; l < this.vOpen.size(); ++l) {
				cnHave = (AStar.cNode)this.vOpen.elementAt(l);
				if(_dx == cnHave.X && _dy == cnHave.Y) {
					if(cnHave.getG() > cnnext.getG()) {
						cnHave.fatherNode = _cn;
						cnHave.D = cnnext.D;
					}
					continue label80;
				}
			}
			cnnext.G = cnnext.getG();
			this.vOpen.addElement(cnnext);
		}
	}
	private boolean checkPass(byte _type, byte _x, byte _y) {
		switch(_type) {
		case 0:
			return Map.getInstance().checkMeIsPass(_x, _y);
		case 1:
			return Map.getInstance().checkIsPass(_x, _y);
		default:
			return false;
		}
	}
	private void taxis() {
		int _minF = 0;
		int _id = -1;
		for(int i = this.vOpen.size() - 1; i >= 0; --i) {
			int _tempF = ((AStar.cNode)this.vOpen.elementAt(i)).getF();
			if(_tempF < _minF || _minF == 0) {
				_minF = _tempF;
				_id = i;
			}
		}
		if(_id != -1) {
			AStar.cNode _tempcNode = (AStar.cNode)this.vOpen.elementAt(_id);
			this.vOpen.removeElementAt(_id);
			this.vOpen.insertElementAt(_tempcNode, 0);
		}
	}
	public byte[] getPath() {
		if(this.vOpen == null) {
			return null;
		} else {
			boolean _isFind = false;
			AStar.cNode _minNode = null;
			int num = 0;
			while(this.vOpen.size() != 0) {
				_minNode = (AStar.cNode)this.vOpen.firstElement();
				if(_minNode.X == this.bytEndX && _minNode.Y == this.bytEndY) {
					_isFind = true;
					break;
				}
				this.vOpen.removeElement(_minNode);
				this.vClose.addElement(_minNode);
				this.addOpen(_minNode);
				this.taxis();
				if(this.bytMaxStep > 0) {
					++num;
					if(num > this.bytMaxStep) {
						break;
					}
				}
			}
			byte[] _direction = (byte[])null;
			if(_isFind) {
				_direction = new byte[_minNode.getG()];
				_direction[_direction.length - 1] = _minNode.D;
				for(int i = _direction.length - 2; i >= 0; --i) {
					_minNode = _minNode.fatherNode;
					_direction[i] = _minNode.D;
				}
			}
			this.vOpen = null;
			this.vClose = null;
			return _direction;
		}
	}
	private class cNode {
		int G;
		int H;
		int X;
		int Y;
		byte D;
		AStar.cNode fatherNode;
		private cNode() {
		}
		private void setNode(byte _x, byte _y, byte _d, AStar.cNode _fNode) {
			this.X = _x;
			this.Y = _y;
			this.D = _d;
			this.H = Math.abs(this.X - AStar.this.bytEndX) + Math.abs(this.Y - AStar.this.bytEndY);
			this.fatherNode = _fNode;
		}
		private int getG() {
			if(this.fatherNode == null) {
				this.G = 1;
				return this.G;
			} else {
				this.G = this.fatherNode.G + 1;
				return this.G;
			}
		}
		private int getF() {
			return this.getG() + this.H;
		}
		// $FF: synthetic method
		cNode(AStar.cNode var2) {
			this();
		}
	}
}