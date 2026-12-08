package face;

import base.DCanvas;
import base.GameControl;
import base.Macro;
import base.Param;
import common.Common;
import common.IResConfig;
import javax.microedition.lcdui.ChoiceGroup;
import javax.microedition.lcdui.Command;
import javax.microedition.lcdui.CommandListener;
import javax.microedition.lcdui.Displayable;
import javax.microedition.lcdui.Form;
import javax.microedition.lcdui.Image;
import javax.microedition.lcdui.TextField;
import javax.microedition.lcdui.Ticker;
import means.DebugFrame;
import means.Rms;
import model.MenuObject;
import model.ORPMe;
import model.ORPlayer;
import model.PackageObject;
import network.NetSend;

public class FormDes extends Form implements CommandListener {

  public static FormDes fd;
  private final String STRING_TITLE_INPUT_NAME = "Nhập Tên Nhân Vật:";
  private final String STRING_TITLE_INPUT_CARD = "Nhập Thông Tin Thẻ Nạp:";
  private final String STRING_TITLE_MAIL = "Viết Thư";
  private final String STRING_TITLE_SEND_CHAT = "Bắt Đầu Trò Chuyện - ";
  private String[] STRING_TITLE_CHANNAL_NAME = new String[] {
    "Riêng Tư",
    "Thế Giới",
    "Khu Vực",
    "Tổ Đội",
    "Bang Hội",
    "Tộc"
  };
  private final String STRING_COMMAND_GOODS = "Đính Kèm Vật Phẩm";
  public static final String STRING_INPUT_NAME = "Tên Nhân Vật:";
  private final String STRING_INPUT_MAIL = "Người Nhận:";
  public static final String STRING_INPUT_SUBJECT = "Tiêu Đề:";
  private final String STRING_INPUT_TEXT = "Nội Dung:";
  private final String STRING_GOOD_TEXT = "Phụ Kiện:";
  private final String STRING_OPTION_CHANNEL = "Chọn Kênh Trò Chuyện:";
  private final String STRING_COMMAND_OK = "Xác Nhận";
  private final String STRING_COMMAND_SEND = "Gửi";
  private final String STRING_COMMAND_SEND_GOOD = "Đính Kèm Sò";
  private final String STRING_COMMAND_BACK = "Quay Lại";
  private final String STRING_COMMAND_FACE = "Chèn Biểu Tượng";
  private final String STRING_COMMAND_FRIEND = "Danh Sách Bạn Bè";
  public static final String STRING_INFO_INPUTFRONT = "Vui lòng nhập ";
  private final String STRING_INFO_INPUTHIT = " đến ";
  private final String STRING_INFO_INPUTBACK = " kí tự.";
  private final String[] STRING_TALK_CHANNEL = new String[] {
    "Riêng Tư: Chỉ bạn và người đó mới có thể đọc.",
    "Tộc: Chỉ những người có cùng tộc mới có thể đọc.",
    "Thế Giới: Mọi người dù ở bất cứ đâu đều có thể đọc.",
    "Khu Vực: Chỉ những người ở cùng bản đồ mới có thể đọc."
  };
  private final String STRING_TALK_CHANNEL_CONSORTIA = "Bang Hội: Chỉ những người trong bang mới có thể đọc.";
  private final String STRING_TALK_CHANNEL_TROOP = "Tổ Đội: Chỉ những người có ở trong tổ đội mới có thể đọc.";
  private final String STRING_CUE_NAME_SMALL = "Tên nhân vật phải dài hơn 2 kí tự!";
  private final String STRING_CUE_NAME_ONESELF = "Tên nhân vật không thể là bản thân!";
  private final String STRING_CUE_NAME_NULL = "Tên nhân vật không thể để trống!";
  private final String STRING_CUE_CONTENT = "Nội dung không thể để trống!";
  private final String STRING_CUE_TEXT = "Tiêu đề không thể để trống!";
  private final String STRING_CUE_LOWER_LIMIT = "Nhập ít nhất ";
  private final String STRING_MALL_CARD = "Số Seri:";
  private final String STRING_MALL_PWD = "Mã Thẻ:";
  private final String STRING_FOR_USER_NAME = "Tên Nhân Vật Người Nhận:";
  private final String STRING_MALL_FOR_NAME = "Nạp Tiền Cho Người Khác";
  private final String petNameStr = "Nhập tên trân thú muốn sửa thành, tối đa 32 kí tự!";
  private final String STR_ERR_ACCOUNT_SORT = "Tài khoản và mật khẩu phải có độ dài từ 6-32 kí tự!";
  public byte bytFormState;
  private Command okCommand;
  private Command faceCommand;
  private Command changeChannal;
  private Command backCommand;
  private Command addCommand;
  private Command chat1Command;
  private Command chat2Command;
  private Command chat3Command;
  private Command chat4Command;
  private Command chat5Command;
  private TextField nameField;
  private TextField titleField;
  private Ticker TickerHint;
  public TextField inputField;
  private TextField goodsField;
  private TextField mallCardField;
  private TextField mallPwdField;
  private ChoiceGroup CGSelect;
  public String chatstr;
  private String strChatName;
  public String strTitle;
  private byte bytChatType = 1;
  public int intCurPlace;
  public final byte bytChatInputMax = 100;
  public final String petNameStr2 = "Nhập tên pet (Đối đa 6 ký tự)！";
  public final byte bytPetInputMax = 6;
  public byte bytClarionPlace;
  public byte bytTypeMail;
  private String mailname;
  private String mailtitle;
  private String mailcontent;
  private String mailGoodscontent;
  private TextField[] recvInputField;
  private String[] recvInputTxt;
  private byte ForamState;
  private final byte bytAccountInputMax = 11;
  private final byte bytAccountInputMin = 6;
  private TextField InputAccount;
  private TextField InputPassword;
  private TextField MakeSurePassword;
  private TextField InputTelNumber;
  private TextField MakeSureTelNumber;
  private TextField NewPassword;
  private TextField MakeSureNewPassword;
  public static String FRIEND_BUTTON = "D.S bạn bè";

  public FormDes() {
    super((String) null);
  }

  public static FormDes getInstance() {
    if (fd == null) {
      fd = new FormDes();
    }
    return fd;
  }

  public void showFormDes() {
    GameControl.getInstance().setScreen(this);
  }

  public void setMail(String _name, String _title) {
    this.strChatName = _name;
    this.strTitle = _title;
    this.showForm((byte) - 37);
  }

  public void setSingleChat(String _name) {
    this.strChatName = _name;
    this.showForm((byte) 41);
  }

  public void SelcetChannel(String _title) {
    this.strTitle = _title;
    this.showForm((byte) 45);
  }

  public void setAddFriendName(String _name) {
    this.strChatName = _name;
    if (MenuUI.getInstance().blnNpcMailSendGood) {
      this.showForm((byte) - 102);
    } else {
      this.showForm((byte) - 100);
    }
  }

  public void setMailRecvAnswer(String _info, String _title) {
    this.strChatName = _info;
    this.strTitle = _title;
    this.showForm((byte) - 42);
  }

  public void setMacroChat(String _title, String _content) {
    this.strTitle = _title;
    this.strChatName = _content;
    this.showForm((byte) - 48);
  }

  public void setGmAppraise(String _GMname) {
    this.showForm((byte) - 71);
    this.strChatName = _GMname;
  }

  public void setLandState(String _title, byte _type) {
    LandUI.getInstance().LoadAccoundPassword();
    this.strTitle = _title;
    this.ForamState = _type;
    this.showForm((byte) 22);
  }

  public void showForm(byte _state) {
    this.bytFormState = _state;
    this.clearForm();
    GameControl.getInstance().setScreen(this);
    switch (_state) {
    case - 102 : if (Param.getInstance().hPackage != null) {
        PackageObject _po = (PackageObject) Param.getInstance().hPackage.get(new Integer(Param.getInstance().personalPackage.getCellBoxIndex()));
        this.mailGoodscontent = _po.strName + (Param.getInstance().intNpcNum == 0 ? 1 : Param.getInstance().intNpcNum) + " cái";
      } else if (Param.getInstance().intNpcNum != 0) {
        this.mailGoodscontent = Param.getInstance().intNpcNum + " sò";
      }
      if (this.nameField == null) {
        this.nameField = new TextField(STRING_INPUT_MAIL, this.mailname, 30, 0);
      }
      if (this.titleField == null) {
        this.titleField = new TextField(STRING_INPUT_SUBJECT, this.mailtitle, 30, 0);
      }
      if (this.inputField == null) {
        this.inputField = new TextField(STRING_INPUT_TEXT, this.mailcontent, 75, 0);
      }
      this.goodsField = new TextField(STRING_GOOD_TEXT, this.mailGoodscontent, 75, 262144);
      this.okCommand = new Command(STRING_COMMAND_OK, 4, 0);
      this.backCommand = new Command(STRING_COMMAND_BACK, 2, 1);
      this.addCommand = new Command(STRING_COMMAND_SEND_GOOD, 4, 0);
      this.setTitle(Param.getInstance().strNpcInputTitle);
      if (Param.getInstance().strNpcInputTitle.indexOf("Người chơi") != -1 || Param.getInstance().strNpcInputTitle.indexOf("Tên nick") != -1) {
        this.faceCommand = new Command(FRIEND_BUTTON, 4, 1);
      }
      this.append(this.nameField);
      this.append(this.titleField);
      this.append(this.inputField);
      this.append(this.goodsField);
      this.addCommand(this.okCommand);
      this.addCommand(this.addCommand);
      this.addCommand(this.backCommand);
      break;
    case - 101 : this.nameField = new TextField("Tên cửa hàng：", MenuUI.getInstance().strShopName, 30, 0);
      this.okCommand = new Command(STRING_COMMAND_OK, 4, 0);
      this.backCommand = new Command(STRING_COMMAND_BACK, 2, 1);
      this.setTitle("Mời nhập tên tiệm");
      this.append(this.nameField);
      this.append("Tên cửa hàng sẽ hiễn thị trên đầu bạn");
      this.addCommand(this.backCommand);
      this.addCommand(this.okCommand);
      break;
    case - 100 : if (Param.getInstance().strNpcInputTitle.indexOf("Tên bang") != -1) {
        this.nameField = new TextField("Vui lòng nhập tên bang", this.strChatName, Param.getInstance().bytNpcInputMax, 0);
        this.okCommand = new Command(STRING_COMMAND_OK, 4, 0);
        this.backCommand = new Command(STRING_COMMAND_BACK, 2, 1);
        this.setTitle("Tạo bang mới");
        this.append(this.nameField);
        this.append("Tên bang dài nhất " + Param.getInstance().bytNpcInputMax + " ký tự, cần 30 vạn kim tệ cùng đạo cụ, xác nhận thành lập bang hội?");
        this.addCommand(this.backCommand);
        this.addCommand(this.okCommand);
      } else {
        this.nameField = new TextField("", this.strChatName, Param.getInstance().bytNpcInputMax, 0);
        this.okCommand = new Command(STRING_COMMAND_OK, 4, 0);
        this.backCommand = new Command(STRING_COMMAND_BACK, 2, 1);
        this.setTitle(Param.getInstance().strNpcInputTitle);
        this.append(this.nameField);
        this.append("Vui lòng nhập " + Param.getInstance().bytNpcInputMin + STRING_INFO_INPUTHIT + Param.getInstance().bytNpcInputMax + STRING_INFO_INPUTBACK);
        this.addCommand(this.backCommand);
        this.addCommand(this.okCommand);
        if (Param.getInstance().strNpcInputTitle.indexOf("Người chơi") != -1 || Param.getInstance().strNpcInputTitle.indexOf("Tên nick") != -1) {
          this.faceCommand = new Command(FRIEND_BUTTON, 4, 1);
          this.addCommand(this.faceCommand);
        }
      }
      break;
    case - 71 : this.inputField = new TextField("", "", 75, 0);
      this.okCommand = new Command(STRING_COMMAND_SEND, 4, 0);
      this.backCommand = new Command(STRING_COMMAND_BACK, 2, 1);
      this.setTitle("GM giúp đỡ");
      this.append(this.inputField);
      this.addCommand(this.okCommand);
      this.addCommand(this.backCommand);
      break;
    case - 70 : this.CGSelect = new ChoiceGroup("Vấn đề", 4, Macro.STRING_GM_TITLE, (Image[]) null);
      this.inputField = new TextField("", "", 75, 0);
      this.okCommand = new Command(STRING_COMMAND_SEND, 4, 0);
      this.backCommand = new Command(STRING_COMMAND_BACK, 2, 1);
      this.setTitle("GM trợ giúp");
      this.append(this.CGSelect);
      this.append(this.inputField);
      this.addCommand(this.okCommand);
      this.addCommand(this.backCommand);
      break;
    case - 66 : this.inputField = new TextField("Nhập tên pet (Đối đa 30 ký tự)！！", "", 30, 0);
      this.okCommand = new Command(STRING_COMMAND_OK, 4, 0);
      this.backCommand = new Command(STRING_COMMAND_BACK, 2, 10);
      this.append(this.inputField);
      this.addCommand(this.okCommand);
      this.addCommand(this.backCommand);
      break;
    case - 48 : this.setTitle("Câu thông dụng：" + this.strTitle);
      this.nameField = new TextField("Tên(2-4 ký tự)：", this.strTitle, 30, 0);
      this.inputField = new TextField("Nội dung(Tối đa 24 ký tự)：", this.strChatName, 24, 0);
      this.append(this.nameField);
      this.append(this.inputField);
      this.okCommand = new Command(STRING_COMMAND_OK, 4, 0);
      this.backCommand = new Command(STRING_COMMAND_BACK, 4, 2);
      this.faceCommand = new Command(STRING_COMMAND_FACE, 4, 1);
      this.addCommand(this.okCommand);
      this.addCommand(this.backCommand);
      this.addCommand(this.faceCommand);
      break;
    case - 42 : this.nameField = new TextField(STRING_INPUT_MAIL, this.strChatName, 30, 0);
      this.titleField = new TextField(STRING_INPUT_SUBJECT, this.strTitle, 30, 0);
      this.inputField = new TextField(STRING_INPUT_TEXT, "", 75, 0);
      if (this.nameField.getString() == null) {
        this.mailname = "";
      } else {
        this.mailname = this.nameField.getString().trim();
      }
      if (this.titleField.getString() == null) {
        this.mailtitle = "";
      } else {
        this.mailtitle = this.titleField.getString().trim();
      }
      if (this.inputField.getString() == null) {
        this.mailcontent = "";
      } else {
        this.mailcontent = this.inputField.getString().trim();
      }
      this.okCommand = new Command(STRING_COMMAND_SEND, 4, 0);
      this.addCommand = new Command(STRING_COMMAND_SEND_GOOD, 4, 0);
      this.backCommand = new Command(STRING_COMMAND_BACK, 2, 1);
      this.setTitle(STRING_TITLE_MAIL);
      this.append(this.nameField);
      this.append(this.titleField);
      this.append(this.inputField);
      this.addCommand(this.okCommand);
      this.addCommand(this.addCommand);
      this.addCommand(this.backCommand);
      this.faceCommand = new Command(FRIEND_BUTTON, 4, 1);
      break;
    case - 37 : this.nameField = new TextField(STRING_INPUT_MAIL, this.strChatName, 30, 0);
      this.titleField = new TextField(STRING_INPUT_SUBJECT, this.strTitle, 30, 0);
      this.inputField = new TextField(STRING_INPUT_TEXT, "", 75, 0);
      if (this.nameField.getString() == null) {
        this.mailname = "";
      } else {
        this.mailname = this.nameField.getString().trim();
      }
      if (this.titleField.getString() == null) {
        this.mailtitle = "";
      } else {
        this.mailtitle = this.titleField.getString().trim();
      }
      if (this.inputField.getString() == null) {
        this.mailcontent = "";
      } else {
        this.mailcontent = this.inputField.getString().trim();
      }
      this.okCommand = new Command(STRING_COMMAND_SEND, 4, 0);
      this.backCommand = new Command(STRING_COMMAND_BACK, 2, 1);
      this.setTitle(STRING_TITLE_MAIL);
      this.append(this.nameField);
      this.append(this.titleField);
      this.append(this.inputField);
      this.addCommand(this.okCommand);
      this.addCommand(this.backCommand);
      break;
    case - 23 : this.setTitle(STRING_MALL_FOR_NAME);
      this.nameField = new TextField(STRING_FOR_USER_NAME, Param.getInstance().MALL_FOR_NAME, 30, 0);
      this.okCommand = new Command(STRING_COMMAND_OK, 4, 0);
      this.backCommand = new Command(STRING_COMMAND_BACK, 2, 1);
      this.append(this.nameField);
      this.addCommand(this.backCommand);
      this.addCommand(this.okCommand);
      break;
    case - 19 : this.setTitle(STRING_TITLE_INPUT_NAME);
      this.mallCardField = new TextField(STRING_MALL_CARD, Param.getInstance().MALL_CARD_NUMBER, 24, 0);
      this.mallPwdField = new TextField(STRING_MALL_PWD, Param.getInstance().MALL_PASSWORD_NUMBER, 24, 0);
      this.okCommand = new Command(STRING_COMMAND_OK, 4, 0);
      this.backCommand = new Command(STRING_COMMAND_BACK, 2, 1);
      this.append(this.mallCardField);
      this.append(this.mallPwdField);
      this.addCommand(this.backCommand);
      this.addCommand(this.okCommand);
      break;
    case 19:
      this.nameField = new TextField(STRING_INPUT_NAME, LandUI.getInstance().strName, 30, 0);
      this.okCommand = new Command(STRING_COMMAND_OK, 4, 0);
      this.backCommand = new Command(STRING_COMMAND_BACK, 2, 1);
      this.setTitle(STRING_TITLE_INPUT_NAME);
      this.append(this.nameField);
      this.append("Nhập biệt hiệu của bạn, chỉ bao gồm chữ và số");
      this.addCommand(this.backCommand);
      this.addCommand(this.okCommand);
      break;
    case 20:
      this.nameField = new TextField(STRING_INPUT_NAME, "", 30, 0);
      this.okCommand = new Command(STRING_COMMAND_OK, 4, 0);
      this.backCommand = new Command(STRING_COMMAND_BACK, 2, 1);
      this.setTitle(STRING_TITLE_INPUT_NAME);
      this.append(this.nameField);
      this.append("Nhập biệt hiệu của bạn, chỉ bao gồm chữ và số");
      this.addCommand(this.backCommand);
      this.addCommand(this.okCommand);
      break;
    case 60:
    case 61:
      this.nameField = new TextField(_state == 60 ? "Tên bang hội" : "Tên bang / bang chủ", "", 12, 0);
      this.okCommand = new Command(STRING_COMMAND_OK, 4, 0);
      this.backCommand = new Command(STRING_COMMAND_BACK, 2, 1);
      this.setTitle(_state == 60 ? "Lập bang hội" : "Tìm bang hội");
      this.append(this.nameField);
      this.append(_state == 60
          ? "2–12 ký tự (chữ, số, khoảng trắng). Cần Thẻ Thành Lập Bang, cấp 20 và 30 vạn vàng."
          : "Nhập một phần tên bang hoặc tên bang chủ, không cần dấu.");
      this.addCommand(this.backCommand);
      this.addCommand(this.okCommand);
      break;
    case 62:
      this.nameField = new TextField("Tên người chơi", "", 30, 0);
      this.okCommand = new Command(STRING_COMMAND_OK, 4, 0);
      this.backCommand = new Command(STRING_COMMAND_BACK, 2, 1);
      this.setTitle("Tìm kiếm người chơi");
      this.append(this.nameField);
      this.append("Nhập tên nhân vật cần tìm.");
      this.addCommand(this.backCommand);
      this.addCommand(this.okCommand);
      break;
    case 21:
      this.setTitle(Param.getInstance().strNpcInputTitle);
      if (Param.getInstance().bytArrayNpcInputMax != null && Param.getInstance().bytArrayNpcInputMax.length > 0) {
        this.recvInputField = new TextField[Param.getInstance().bytArrayNpcInputMax.length];
        for (int i = 0; i < Param.getInstance().bytArrayNpcInputMax.length; ++i) {
          this.recvInputField[i] = new TextField(Param.getInstance().strArrayNpcInputName[i], "", Param.getInstance().bytArrayNpcInputMax[i], 0);
          this.append(this.recvInputField[i]);
        }
      }
      this.okCommand = new Command(STRING_COMMAND_OK, 4, 0);
      this.backCommand = new Command(STRING_COMMAND_BACK, 2, 1);
      this.append("Vui lòng nhập....");
      this.addCommand(this.backCommand);
      this.addCommand(this.okCommand);
      break;
    case 22:
      this.setTitle(this.strTitle);
      switch (this.ForamState) {
      case 0:
        String _repalce_password;
        String _replace_account;
        if (Param.getInstance().Forma_ccount != null && Param.getInstance().Forma_password != null) {
          _replace_account = Param.getInstance().Forma_ccount;
          _repalce_password = Param.getInstance().Forma_password;
        } else {
          _replace_account = LandUI.getInstance().strLandAccounts;
          _repalce_password = LandUI.getInstance().strLandPassword;
        }
        this.InputAccount = new TextField("Nhập tài khoản: ", _replace_account, 11, 0);
        this.InputPassword = new TextField("Nhập mật khẩu: ", _repalce_password, 11, 0);
        this.append(this.InputAccount);
        this.append(this.InputPassword);
        break;
      case 1:
        this.InputAccount = new TextField("Nhập tài khoản: ", "", 11, 0);
        this.InputPassword = new TextField("Nhập mật khẩu: ", "", 11, 0);
        this.MakeSurePassword = new TextField("Xác nhận mật khẩu: ", "", 11, 0);
        this.append(this.InputAccount);
        this.append(this.InputPassword);
        this.append(this.MakeSurePassword);
        this.append("Bạn nên sử dụng số điện thoại di động của mình để đăng ký mật khẩu tài khoản và ràng buộc điện thoại di động kịp thời để đảm bảo an toàn cho tài khoản");
        break;
      case 2:
        this.InputAccount = new TextField("Nhập tài khoản: ", LandUI.getInstance().strLandAccounts, 11, 0);
        this.InputPassword = new TextField("Nhập mật khẩu: ", "", 11, 0);
        this.InputTelNumber = new TextField("Nhập SĐT：", "", 11, 3);
        this.MakeSureTelNumber = new TextField("Xác nhận SĐT：", "", 11, 3);
        this.append(this.InputAccount);
        this.append(this.InputPassword);
        this.append(this.InputTelNumber);
        this.append(this.MakeSureTelNumber);
        break;
      case 3:
        this.InputAccount = new TextField("Nhập tài khoản: ", "", 11, 0);
        this.append(this.InputAccount);
        this.append("Điện thoại di động phải được ràng buộc trước khi lấy lại mật khẩu. Chúng tôi sẽ gửi mật khẩu tài khoản đến điện thoại di động bị ràng buộc của bạn dưới dạng SMS. Chúc các bạn chơi game vui vẻ!");
        break;
      case 4:
        this.InputAccount = new TextField("Nhập tài khoản: ", LandUI.getInstance().strLandAccounts, 11, 0);
        this.InputPassword = new TextField("Nhập mật khẩu cũ：", "", 11, 0);
        this.NewPassword = new TextField("Nhập mật khẩu mới：", "", 11, 0);
        this.MakeSureNewPassword = new TextField("Nhập lại mật khẩu mới：", "", 11, 0);
        this.append(this.InputAccount);
        this.append(this.InputPassword);
        this.append(this.NewPassword);
        this.append(this.MakeSureNewPassword);
      }
      this.okCommand = new Command(STRING_COMMAND_OK, 4, 0);
      this.backCommand = new Command(STRING_COMMAND_BACK, 2, 1);
      this.addCommand(this.backCommand);
      this.addCommand(this.okCommand);
      break;
    case 40:
      this.nameField = new TextField(STRING_INPUT_NAME, this.strChatName, 6, 0);
      this.inputField = new TextField(STRING_INPUT_TEXT, this.chatstr, 100, 0);
      this.okCommand = new Command(STRING_COMMAND_OK, 4, 0);
      this.backCommand = new Command(STRING_COMMAND_BACK, 2, 10);
      byte _tempNum = 0;
      if (!ORPMe.ME.strConsortia.equals("")) {++_tempNum;
      }
      if (ORPMe.ME.bytTeamRank != 0) {++_tempNum;
      }
      String[] _temps = new String[this.STRING_TALK_CHANNEL.length + _tempNum];
      byte _tempNum1;
      for (_tempNum1 = 0; _tempNum1 < this.STRING_TALK_CHANNEL.length; ++_tempNum1) {
        _temps[_tempNum1] = this.STRING_TALK_CHANNEL[_tempNum1];
      }
      _tempNum1 = 0;
      if (!ORPMe.ME.strConsortia.equals("")) {
        _temps[this.STRING_TALK_CHANNEL.length + _tempNum1] = STRING_TALK_CHANNEL_CONSORTIA; ++_tempNum1;
      }
      if (ORPMe.ME.bytTeamRank != 0) {
        _temps[this.STRING_TALK_CHANNEL.length + _tempNum1] = STRING_TALK_CHANNEL_TROOP; ++_tempNum1;
      }
      this.CGSelect = new ChoiceGroup(STRING_OPTION_CHANNEL, 1, _temps, (Image[]) null);
      byte var10000 = Param.getInstance().bytChatNoteType;
      Param.getInstance().getClass();
      if (var10000 == 5) {
        if (ORPMe.ME.bytTeamRank == 0) {
          this.CGSelect.setSelectedIndex(1, true);
        } else if (ORPMe.ME.strConsortia.length() <= 0) {
          this.CGSelect.setSelectedIndex(4, true);
        } else {
          this.CGSelect.setSelectedIndex(5, true);
        }
      } else {
        var10000 = Param.getInstance().bytChatNoteType;
        Param.getInstance().getClass();
        if (var10000 == 4 && ORPMe.ME.strConsortia.length() > 0) {
          this.CGSelect.setSelectedIndex(4, true);
        } else {
          switch (Param.getInstance().bytOldChatChannel) {
          case 0:
            this.CGSelect.setSelectedIndex(0, true);
            break;
          case 1:
            this.CGSelect.setSelectedIndex(2, true);
            break;
          case 2:
            this.CGSelect.setSelectedIndex(3, true);
            break;
          case 3:
            if (ORPMe.ME.bytTeamRank == 0) {
              this.CGSelect.setSelectedIndex(1, true);
            } else if (ORPMe.ME.strConsortia.length() <= 0) {
              this.CGSelect.setSelectedIndex(4, true);
            } else {
              this.CGSelect.setSelectedIndex(5, true);
            }
            break;
          case 4:
            if (ORPMe.ME.strConsortia.length() <= 0) {
              this.CGSelect.setSelectedIndex(1, true);
            } else {
              this.CGSelect.setSelectedIndex(4, true);
            }
          case 5:
          case 6:
          case 7:
          case 8:
          case 9:
          default:
            break;
          case 10:
            this.CGSelect.setSelectedIndex(1, true);
          }
        }
      }
      if (Param.getInstance().bytOldChatChannel == 10) {
        this.setTitle(STRING_TITLE_SEND_CHAT + " - " + this.STRING_TITLE_CHANNAL_NAME[5]);
      } else {
        this.setTitle(STRING_TITLE_SEND_CHAT + " - " + this.STRING_TITLE_CHANNAL_NAME[Param.getInstance().bytOldChatChannel]);
      }
      this.append(this.inputField);
      this.append(this.nameField);
      this.append(this.CGSelect);
      this.addCommand = new Command(STRING_COMMAND_GOODS, 4, 2);
      this.addCommand(this.addCommand);
      this.addCommand(this.backCommand);
      this.addCommand(this.okCommand);
      this.faceCommand = new Command(STRING_COMMAND_FACE, 4, 1);
      this.addCommand(this.faceCommand);
      if (Rms.strsMacroChat != null) {
        for (byte i = 0; i < Rms.strsMacroChat.length / 2; ++i) {
          switch (i) {
          case 0:
            this.chat1Command = new Command("[" + Rms.strsMacroChat[i * 2] + "]", 4, 3);
            this.addCommand(this.chat1Command);
            break;
          case 1:
            this.chat2Command = new Command("[" + Rms.strsMacroChat[i * 2] + "]", 4, 4);
            this.addCommand(this.chat2Command);
            break;
          case 2:
            this.chat3Command = new Command("[" + Rms.strsMacroChat[i * 2] + "]", 4, 5);
            this.addCommand(this.chat3Command);
            break;
          case 3:
            this.chat4Command = new Command("[" + Rms.strsMacroChat[i * 2] + "]", 4, 6);
            this.addCommand(this.chat4Command);
            break;
          case 4:
            this.chat5Command = new Command("[" + Rms.strsMacroChat[i * 2] + "]", 4, 7);
            this.addCommand(this.chat5Command);
          }
        }
      }
      break;
    case 41:
      this.inputField = new TextField(STRING_INPUT_TEXT, this.chatstr, 60, 0);
      this.okCommand = new Command(STRING_COMMAND_OK, 4, 0);
      this.backCommand = new Command(STRING_COMMAND_BACK, 4, 10);
      this.addCommand = new Command(STRING_COMMAND_GOODS, 4, 2);
      this.faceCommand = new Command(STRING_COMMAND_FACE, 4, 1);
      this.setTitle(STRING_TITLE_SEND_CHAT + " - " + this.strChatName);
      this.append(this.inputField);
      this.addCommand(this.okCommand);
      this.addCommand(this.backCommand);
      this.addCommand(this.faceCommand);
      this.addCommand(this.addCommand);
      break;
    case 44:
      this.setTitle("Chat thế giới");
      this.inputField = new TextField("", this.chatstr, 60, 0);
      this.append(this.inputField);
      this.append("Kênh：Thế giới\nChat thế giới cách nhau 5s");
      this.okCommand = new Command(STRING_COMMAND_SEND, 4, 0);
      this.backCommand = new Command(STRING_COMMAND_BACK, 2, 2);
      this.addCommand(this.okCommand);
      this.addCommand(this.backCommand);
      this.faceCommand = new Command(STRING_COMMAND_FACE, 4, 1);
      this.addCommand(this.faceCommand);
    case 45:
    }
    this.setCommandListener(this);
  }

  private void clearForm() {
    try {
      byte itemNum = (byte)(this.size() - 1);
      for (byte i = itemNum; i >= 0; --i) {
        this.delete(i);
      }
    } catch(Exception var4) {
      var4.printStackTrace();
    }
    // nut chua tao (null) -> bo qua; truoc day 1 nut null lam bo qua het cac nut sau (form chat con sot nut cu)
    Command[] cmds = { this.okCommand, this.backCommand, this.faceCommand, this.changeChannal, this.addCommand,
      this.chat1Command, this.chat2Command, this.chat3Command, this.chat4Command, this.chat5Command };
    for (int i = 0; i < cmds.length; i++) {
      if (cmds[i] == null) continue;
      try {
        this.removeCommand(cmds[i]);
      } catch (Exception e) {
        // bo qua
      }
    }
  }

  public void commandAction(Command c, Displayable d) {
    this.setTicker((Ticker) null);
    try {
      String _namestr;
      String _inputstr;
      String _account;
      String _password;
      String _tempString;
      byte Passwordlength;
      byte _size;
      String name;
      byte MakeSureNumber;
      String _titlestr;
      int _id;
      boolean succeed;
      int _npcId;
      boolean _move;
      short move;
      byte PhoneNumber;
      switch (this.bytFormState) {
      case - 102 : if (c == this.backCommand) {
          if (MenuUI.getInstance().blnNpcMailSendGood) {
            MenuUI.getInstance().setBackOff();
            Param.getInstance().vMenuMemory = null;
            this.backScreen();
            name = Param.getInstance().oSelectNpc.getNpcName();
            MenuUI.getInstance().setNpcTalk(name, Param.getInstance().oSelectNpc.strTALK);
            DCanvas.getInstance().setNetLoad(true);
            if (Macro.BLN_ACCERATE_NPC_TASK) {
              NetSend.getInstance().sendNpcOptionFake(Param.getInstance().oSelectNpc.intUserId);
            } else {
              NetSend.getInstance().sendNpcOption(Param.getInstance().oSelectNpc.intUserId);
            }
            MenuUI.getInstance().setState((byte) 1, "Quản lý thư");
            MenuUI.getInstance().blnNpcMailSendGood = false;
          } else {
            MenuUI.getInstance().setBackSystem();
          }
        } else if (c == this.okCommand) {
          if (this.nameField.getString() == null) {
            this.addTicker(STRING_CUE_NAME_NULL);
          } else if (this.nameField.getString().trim().indexOf(" ") == -1 && this.nameField.getString().trim().indexOf("　") == -1) {
            _size = (byte) this.nameField.getString().trim().length();
            if (_size <= Param.getInstance().bytNpcInputMin - 1) {
              this.nameField.setString("");
              this.addTicker(STRING_CUE_LOWER_LIMIT + Param.getInstance().bytNpcInputMin + STRING_INFO_INPUTBACK);
            } else if (this.nameField.getString().equals(ORPMe.ME.strNickName)) {
              this.nameField.setString("");
              this.addTicker(STRING_CUE_NAME_ONESELF);
            } else if (_size <= Param.getInstance().bytNpcInputMax) {
              _namestr = this.nameField.getString().trim();
              _titlestr = "";
              if (this.titleField.getString() != null) {
                _titlestr = this.titleField.getString().trim();
              }
              _inputstr = "";
              if (this.inputField.getString() != null) {
                _inputstr = this.inputField.getString().trim();
              }
              if (Param.getInstance().oSelectNpc != null) {
                _size = (byte) Param.getInstance().vMenuMemory.size();
                MenuObject _mo = (MenuObject) Param.getInstance().vMenuMemory.elementAt(_size - 1);
                _move = false;
                if (_mo.bytType != 10 && _mo.bytType != 11) {
                  move = Param.getInstance().bytHandleMove;
                } else {
                  move = MenuUI.getInstance().getOneMove();
                }
                byte _step;
                if (_mo != null && _mo.vNextMenu != null && _mo.vNextMenu[move] != null && Param.getInstance().bytPopRectStep + 1 < _mo.vNextMenu[move].length) {
                  Param.getInstance().strInputName = _namestr;
                  _tempString = _mo.vNextMenu[move][Param.getInstance().bytPopRectStep].strInfo;
                  _step = _mo.vNextMenu[move][Param.getInstance().bytPopRectStep].bytType;
                  MenuUI.getInstance().setTwoRect(_tempString, 0, move, _step, 0); ++Param.getInstance().bytPopRectStep;
                } else {
                  _id = _size == 1 ? _mo.intsOptionId[move] : _mo.intOptionId;
                  _step = _mo.bytStep;
                  _npcId = Param.getInstance().oSelectNpc.intUserId;
                  if (Param.getInstance().hPackage != null) {
                    PackageObject _po = (PackageObject) Param.getInstance().hPackage.get(new Integer(Param.getInstance().personalPackage.getCellBoxIndex()));
                    if (this.titleField.getString() == null) {
                      _titlestr = _po.strName;
                    }
                    NetSend.getInstance().sendNpcEail(_npcId, _step, _id, (byte) 0, Param.getInstance().personalPackage.getCellBoxIndex(), _po.intId, Param.getInstance().intNpcNum == 0 ? 1 : Param.getInstance().intNpcNum, _namestr, _titlestr, _inputstr);
                  } else if (_mo.bytType == 10) {
                    NetSend.getInstance().sendNpcConsortia(_npcId, _step, _id, _namestr);
                  } else if (Param.getInstance().intNpcNum != 0) {
                    if (this.titleField.getString() == null) {
                      _titlestr = GameUI.STRING_CUE_MONEY;
                    }
                    NetSend.getInstance().sendNpcEailM(_npcId, _step, _id, (byte) 3, Param.getInstance().intNpcNum, _namestr, _titlestr, _inputstr);
                  } else {
                    NetSend.getInstance().sendNpcPaiM(_npcId, _step, _id, (byte) MenuUI.getInstance().getOneMove(), _namestr);
                  }
                  DCanvas.getInstance().setNetLoad(true);
                }
              }
              MenuUI.getInstance().blnNpcMailSendGood = false;
              MenuUI.getInstance().setBackSystem();
              this.backScreen();
            }
          } else {
            this.addTicker("Nội dung không được chứa khoảng trắng");
          }
        } else if (c == this.addCommand) {
          Param.getInstance().bytAddGoodIndex = 1;
          MenuUI.getInstance().tabStyleInstance.resetTabStyle((byte) 0);
          _npcId = Param.getInstance().oSelectNpc.intUserId;
          NetSend.getInstance().sendNpcOneOption(_npcId, (byte) 1, 800001);
          MenuUI.getInstance().blnNpcMailSendGood = true;
          this.backTempScreen();
        }
        break;
      case - 101 : if (c == this.backCommand) {
          this.backScreen();
        } else if (c == this.okCommand) {
          _size = (byte) this.nameField.getString().trim().length();
          if (_size <= 0) {
            this.nameField.setString("");
            this.addTicker("Tên cửa hàng không được để trống");
          } else {
            MenuUI.getInstance().strShopName = this.nameField.getString().trim();
            this.backScreen();
          }
        }
        break;
      case - 100 : if (c == this.backCommand) {
          this.backScreen();
        } else if (c == this.okCommand) {
          if (this.nameField.getString().indexOf(" ") == -1 && this.nameField.getString().indexOf("　") == -1) {
            _size = (byte) this.nameField.getString().trim().length();
            if (_size <= Param.getInstance().bytNpcInputMin - 1) {
              this.nameField.setString("");
              this.addTicker(STRING_CUE_LOWER_LIMIT + Param.getInstance().bytNpcInputMin + STRING_INFO_INPUTBACK);
            } else if (this.nameField.getString().equals(ORPMe.ME.strNickName)) {
              this.nameField.setString("");
              this.addTicker(STRING_CUE_NAME_ONESELF);
            } else if (_size <= Param.getInstance().bytNpcInputMax) {
              _namestr = this.nameField.getString().trim();
              if (Param.getInstance().oSelectNpc != null) {
                PhoneNumber = (byte) Param.getInstance().vMenuMemory.size();
                MenuObject _mo = (MenuObject) Param.getInstance().vMenuMemory.elementAt(PhoneNumber - 1);
                succeed = false;
                if (_mo.bytType != 10 && _mo.bytType != 11) {
                  move = Param.getInstance().bytHandleMove;
                } else {
                  move = MenuUI.getInstance().getOneMove();
                }
                byte _step;
                if (_mo != null && _mo.vNextMenu != null && _mo.vNextMenu[move] != null && Param.getInstance().bytPopRectStep + 1 < _mo.vNextMenu[move].length) {
                  Param.getInstance().strInputName = _namestr;
                  _password = _mo.vNextMenu[move][Param.getInstance().bytPopRectStep].strInfo;
                  _step = _mo.vNextMenu[move][Param.getInstance().bytPopRectStep].bytType;
                  MenuUI.getInstance().setTwoRect(_password, 0, move, _step, 0); ++Param.getInstance().bytPopRectStep;
                } else {
                  _id = PhoneNumber == 1 ? _mo.intsOptionId[move] : _mo.intOptionId;
                  _step = _mo.bytStep;
                  _id = Param.getInstance().oSelectNpc.intUserId;
                  if (Param.getInstance().hPackage != null) {
                    PackageObject _po = (PackageObject) Param.getInstance().hPackage.get(new Integer(MenuUI.getInstance().getPropRectMove()));
                    NetSend.getInstance().sendNpcEail(_id, _step, _id, (byte) 0, MenuUI.getInstance().getPropRectMove(), _po.intId, Param.getInstance().intNpcNum == 0 ? 1 : Param.getInstance().intNpcNum, _namestr, "", "");
                  } else if (_mo.bytType == 10) {
                    NetSend.getInstance().sendNpcConsortia(_id, _step, _id, _namestr);
                  } else if (Param.getInstance().intNpcNum != 0) {
                    NetSend.getInstance().sendNpcEailM(_id, _step, _id, (byte) MenuUI.getInstance().getOneMove(), Param.getInstance().intNpcNum, _namestr, "", "");
                  } else {
                    NetSend.getInstance().sendNpcPaiM(_id, _step, _id, (byte) MenuUI.getInstance().getOneMove(), _namestr);
                  }
                  DCanvas.getInstance().setNetLoad(true);
                }
              }
              this.backScreen();
            }
          } else {
            this.addTicker("Nội dung không được chứa khoảng trắng");
          }
        }
        break;
      case - 71 : if (c == this.backCommand) {
          this.backScreen();
        } else if (c == this.okCommand) {
          if (this.inputField.getString().trim().length() < 1) {
            this.addTicker(STRING_CUE_CONTENT);
          } else {
            NetSend.getInstance().sendGM_CHAT(this.strChatName, this.inputField.getString().trim());
            this.backScreen();
          }
        }
        break;
      case - 70 : if (c == this.backCommand) {
          this.backScreen();
        } else if (c == this.okCommand) {
          if (this.inputField.getString().trim().length() < 1) {
            this.addTicker(STRING_CUE_CONTENT);
          } else {
            NetSend.getInstance().sendGM((byte)(this.CGSelect.getSelectedIndex() + 1), this.inputField.getString());
            this.backScreen();
          }
        }
        break;
      case - 66 : if (c == this.backCommand) {
          this.backScreen();
        } else {
          NetSend.getInstance().sendPetRename(ORPlayer.itSelectPetId, this.inputField.getString().trim());
          this.backScreen();
        }
        break;
      case - 48 : this.intCurPlace = this.inputField.getCaretPosition();
        if (c == this.backCommand) {
          this.backScreen();
        } else if (c == this.faceCommand) {
          this.chatstr = this.inputField.getString();
          GameControl.getInstance().setScreen(DCanvas.getInstance());
          GameControl.getInstance().CreateState((byte) 11);
          CueUI.getInstance().setFullFace();
        } else if (c == this.okCommand) {
          name = this.nameField.getString().trim();
          _namestr = this.inputField.getString().trim();
          if (name.length() < 1) {
            MenuUI.getInstance().setMacroChat("Câu nói thường dùng(Chưa sử dụng)", "");
            this.backScreen();
          } else {
            if (name.length() < 2) {
              this.addTicker("Tên từ 2 - 4 ký tự");
              return;
            }
            if (_namestr.length() < 1) {
              this.addTicker(STRING_CUE_CONTENT);
              return;
            }
            MenuUI.getInstance().setMacroChat(name, _namestr);
            this.backScreen();
          }
        }
        break;
      case - 42 : if (c == this.backCommand) {
          Param.getInstance().vMenuMemory = null;
          this.backScreen();
          name = Param.getInstance().oSelectNpc.getNpcName();
          MenuUI.getInstance().setNpcTalk(name, Param.getInstance().oSelectNpc.strTALK);
          if (Macro.BLN_ACCERATE_NPC_TASK) {
            NetSend.getInstance().sendNpcOptionFake(Param.getInstance().oSelectNpc.intUserId);
          } else {
            NetSend.getInstance().sendNpcOption(Param.getInstance().oSelectNpc.intUserId);
          }
          MenuUI.getInstance().setState((byte) 1, "Quản lý thư");
          MenuUI.getInstance().blnNpcMailSendGood = false;
        } else if (c == this.okCommand) {
          if (this.nameField.getString() == null) {
            this.addTicker(STRING_CUE_NAME_NULL);
          } else if (this.nameField.getString() != null && this.nameField.getString().trim().length() <= 1) {
            this.nameField.setString("");
            this.addTicker(STRING_CUE_NAME_SMALL);
          } else if (this.titleField.getString() != null && this.titleField.getString().trim().length() < 1) {
            this.addTicker(STRING_CUE_TEXT);
          } else if (this.inputField.getString() != null && this.inputField.getString().trim().length() < 1) {
            this.addTicker(STRING_CUE_CONTENT);
          } else {
            _size = (byte) Param.getInstance().vMenuMemory.size();
            MenuObject _mo = (MenuObject) Param.getInstance().vMenuMemory.elementAt(_size - 1);
            succeed = false;
            if (_mo.bytType != 10 && _mo.bytType != 11) {
              move = Param.getInstance().bytHandleMove;
            } else {
              move = MenuUI.getInstance().getOneMove();
            }
            _id = _size == 1 ? _mo.intsOptionId[move] : _mo.intOptionId;
            _npcId = Param.getInstance().oSelectNpc.intUserId;
            NetSend.getInstance().sendNpcEailText(_npcId, (byte) 20, _id, (byte) 5, this.nameField.getString(), this.titleField.getString(), this.inputField.getString());
            Param.getInstance().bytAddGoodIndex = 0;
            MenuUI.getInstance().setBackSystem();
            this.backScreen();
            MenuUI.getInstance().blnNpcMailSendGood = false;
          }
        } else if (c == this.addCommand) {
          Param.getInstance().bytAddGoodIndex = 0;
          MenuUI var10000 = MenuUI.getInstance();
          MenuUI.getInstance().getClass();
          var10000.bytMailSubtabIndex = 0;
          MenuUI.getInstance().tabStyleInstance.resetTabStyle(MenuUI.getInstance().bytMailSubtabIndex);
          _npcId = Param.getInstance().oSelectNpc.intUserId;
          NetSend.getInstance().sendNpcOneOption(_npcId, (byte) 1, 800001);
          MenuUI.getInstance().blnNpcMailSendGood = true;
          this.backTempScreen();
        }
        break;
      case - 37 : if (c == this.backCommand) {
          this.backScreen();
        } else if (c == this.okCommand) {
          if (this.nameField.getString().trim().length() <= 1) {
            this.nameField.setString("");
            this.addTicker(STRING_CUE_NAME_SMALL);
          } else if (this.titleField.getString().trim().length() < 1) {
            this.addTicker(STRING_CUE_TEXT);
          } else if (this.inputField.getString().trim().length() < 1) {
            this.addTicker(STRING_CUE_CONTENT);
          } else {
            NetSend.getInstance().sendMailNew(this.nameField.getString(), this.titleField.getString(), this.inputField.getString());
            Param.getInstance().bytAddGoodIndex = 0;
            MenuUI.getInstance().setBackSystem();
            this.backScreen();
          }
        }
        break;
      case - 23 : if (c == this.backCommand) {
          this.backScreen();
        } else if (c == this.okCommand) {
          _size = (byte) this.nameField.getString().trim().length();
          if (_size <= 0) {
            this.nameField.setString("");
            this.addTicker("Biệt danh không thể để trống");
          } else {
            Param.getInstance().MALL_FOR_NAME = this.nameField.getString().trim();
            if (DCanvas.getInstance().UMenu == null) {
              GameControl.getInstance().delUIbase(4);
              GameControl.getInstance().CreateState((byte) 3);
            }
            MenuUI.getInstance().setState((byte) - 24, "Nạp tiền cho người khác");
            this.backScreen();
          }
        }
        break;
      case - 19 : if (c == this.backCommand) {
          this.backScreen();
        } else if (c == this.okCommand) {
          _size = (byte) this.mallCardField.getString().trim().length();
          Passwordlength = (byte) this.mallPwdField.getString().trim().length();
          if (_size > 0 && Passwordlength > 0) {
            Param.getInstance().MALL_CARD_NUMBER = this.mallCardField.getString().trim();
            Param.getInstance().MALL_PASSWORD_NUMBER = this.mallPwdField.getString().trim();
            if (DCanvas.getInstance().UMenu == null) {
              GameControl.getInstance().CreateState((byte) 3);
            }
            MenuUI.getInstance().setState((byte) - 20, "X.Nhận thẻ nạp");
            this.backScreen();
          } else {
            this.mallCardField.setString("");
            this.mallPwdField.setString("");
            this.addTicker("Seri, mã không thể trống");
          }
        }
        break;
      case 19:
        if (c == this.backCommand) {
          if (base.HdWorld.zoomHook != null) {
            DCanvas.getInstance().setCanvasState(true);
          }
          this.backScreen();
        } else if (c == this.okCommand) {
          if (this.nameField.getString().indexOf(" ") == -1 && this.nameField.getString().indexOf("　") == -1) {
            _size = (byte) this.nameField.getString().trim().length();
            if (_size <= 1) {
              this.nameField.setString("");
              this.addTicker(STRING_CUE_NAME_SMALL);
            } else if (Macro.bytGameType == 1 && this.nameField.getString().equals(ORPMe.ME.strNickName)) {
              this.nameField.setString("");
              this.addTicker(STRING_CUE_NAME_ONESELF);
            } else if (_size <= 6) {
              _namestr = this.nameField.getString().trim();
              LandUI.getInstance().strName = _namestr;
              LandUI.getInstance().bytReelMove = 1;
              // Ban HD: nut OK nam tren hop thoai Swing nen khong co phim nha thua roi vao canvas;
              // tra lai trang thai canvas ngay de lan bam "Tao" dau tien khong bi nuot.
              if (base.HdWorld.zoomHook != null) {
                DCanvas.getInstance().setCanvasState(true);
              }
              this.backScreen();
              LandUI.getInstance().updataInfo();
            } else {
              this.addTicker("Tên tối đa 6 ký tự");
            }
          } else {
            this.addTicker("Biệt danh không chứ khoảng trắng");
          }
        }
        break;
      case 60:
      case 61:
        if (c == this.backCommand) {
          this.backScreen();
        } else if (c == this.okCommand) {
          String _gname = this.nameField.getString().trim();
          if (this.bytFormState == 60 && (_gname.length() < 2 || _gname.length() > 12)) {
            this.addTicker("Tên bang dài 2–12 ký tự");
          } else {
            byte _fs = this.bytFormState;
            this.backScreen();
            if (_fs == 60) {
              GuildHub.create(_gname);
            } else {
              GuildHub.requestList(_gname);
            }
          }
        }
        break;
      case 62:
        if (c == this.backCommand) {
          this.backScreen();
        } else if (c == this.okCommand) {
          String playerName = this.nameField.getString().trim();
          if (playerName.length() == 0) {
            this.addTicker("Vui lòng nhập tên người chơi");
          } else {
            this.backScreen();
            NetSend.getInstance().sendOroleName(playerName);
          }
        }
        break;
      case 20:
        if (c == this.backCommand) {
          this.backScreen();
        } else if (c == this.okCommand) {
          if (this.nameField.getString().indexOf(" ") == -1 && this.nameField.getString().indexOf("　") == -1) {
            _size = (byte) this.nameField.getString().trim().length();
            if (_size <= 1) {
              this.nameField.setString("");
              this.addTicker(STRING_CUE_NAME_SMALL);
            } else if (Macro.bytGameType == 1 && this.nameField.getString().equals(ORPMe.ME.strNickName)) {
              this.nameField.setString("");
              this.addTicker(STRING_CUE_NAME_ONESELF);
            } else if (_size <= 6) {
              _namestr = this.nameField.getString().trim();
              if (DCanvas.getInstance().UMenu != null) {
                switch (MenuUI.getInstance().getState()) {
                case - 50 : NetSend.getInstance().sendDddPartner((byte) 1, _namestr);
                  break;
                case - 33 : NetSend.getInstance().sendHailFellow((byte) 2, (byte) 3, _namestr);
                  break;
                case - 32 : NetSend.getInstance().sendHailFellow((byte) 2, (byte) 2, _namestr);
                  break;
                case - 31 : NetSend.getInstance().sendHailFellow((byte) 2, (byte) 1, _namestr);
                  break;
                case 34:
                  NetSend.getInstance().sendConsortiaAdd(_namestr);
                  break;
                case 35:
                  NetSend.getInstance().sendTeam_add(_namestr);
                }
              }
              this.backScreen();
            }
          } else {
            this.addTicker("Biệt danh không chứ khoảng trắng");
          }
        }
        break;
      case 21:
        if (c == this.backCommand) {
          _npcId = Param.getInstance().vMenuMemory.size();
          Param.getInstance().vMenuMemory.removeElementAt(_npcId - 1);
          this.backScreen();
        } else if (c == this.okCommand) {
          boolean isAllOK = true;
          if (Param.getInstance().bytArrayNpcInputMax != null && Param.getInstance().bytArrayNpcInputMax.length > 0) {
            int txtFieldNum = Param.getInstance().bytArrayNpcInputMax.length;
            if (txtFieldNum > 0) {
              Param.getInstance().strArrayNpcInputName = new String[txtFieldNum];
              for (int i = 0; i < txtFieldNum; ++i) {
                MakeSureNumber = (byte) this.recvInputField[i].getString().trim().length();
                if (MakeSureNumber <= 0 || MakeSureNumber > Param.getInstance().bytArrayNpcInputMax[i]) {
                  isAllOK = false;
                  this.addTicker(STRING_CUE_CONTENT);
                  break;
                }
                Param.getInstance().strArrayNpcInputName[i] = this.recvInputField[i].getString().trim();
              }
            }
            if (isAllOK) {
              move = (short) Param.getInstance().intSelectId;
              _id = Param.getInstance().vMenuMemory.size();
              MenuObject _mo = (MenuObject) Param.getInstance().vMenuMemory.elementAt(_id - 1);
              NetSend.getInstance().sendNpcRecvActive(move, _mo.bytStep, _mo.intOptionId, Param.getInstance().strArrayNpcInputName);
              Param.getInstance().vMenuMemory.removeElementAt(_id - 1);
              this.backScreen();
            }
          }
        }
        break;
      case 22:
        if (c == this.backCommand) {
          this.backScreen();
          if (Param.getInstance().EnterGame) {
            if (Rms.strRmsName != null) {
              DCanvas.getInstance().setNetLoad(true);
              NetSend.getInstance().sendLand(Rms.strRmsName, Rms.strRmsPassword, (byte) 2);
              NetSend.getInstance().sendRequestRes(IResConfig.RES_CONFIG.length);
            }
            Param.getInstance().EnterGame = false;
          }
          if (this.ForamState == 0) {
            LandUI.getInstance().shtLandRoll = 3;
          }
        } else if (c == this.okCommand) {
          String _phoneNumnber;
          switch (this.ForamState) {
          case 0:
            if (this.InputAccount.getString().trim().indexOf(" ") == -1 && this.InputAccount.getString().trim().indexOf("　") == -1 && this.InputPassword.getString().trim().indexOf(" ") == -1 && this.InputPassword.getString().trim().indexOf("　") == -1) {
              _size = (byte) this.InputAccount.getString().trim().length();
              Passwordlength = (byte) this.InputPassword.getString().trim().length();
              _titlestr = this.InputAccount.getString().trim();
              _inputstr = this.InputPassword.getString().trim();
              succeed = true;
              if (_size >= 3 && this.bytAccountInputMax >= _size && Passwordlength >= this.bytAccountInputMin && this.bytAccountInputMax >= Passwordlength) {
                if (Common.isUnicodeExist(_titlestr)) {
                  succeed = false;
                  this.addTicker("Tài khoản chỉ chứa chữ và số");
                  return;
                } else {
                  if (Common.isUnicodeExist(_inputstr)) {
                    succeed = false;
                    this.addTicker("Mật khẩu chỉ chứa chữ và số");
                  } else if (succeed) {
                    Param.getInstance().Forma_ccount = _titlestr;
                    Param.getInstance().Forma_password = _inputstr;
                    LandUI.getInstance().strLandAccounts = _titlestr;
                    LandUI.getInstance().strLandPassword = _inputstr;
                    this.backScreen();
                    LandUI.getInstance().shtLandRoll = 3;
                    return;
                  }
                  return;
                }
              } else {
                succeed = false;
                this.addTicker("Tài khoản 3-11, mật khẩu 6-11 ký tự");
                return;
              }
            } else {
              this.addTicker("Tài khoản, mật khẩu không thể để trống");
              return;
            }
          case 1:
            if (this.InputAccount.getString().trim().indexOf(" ") == -1 && this.InputAccount.getString().trim().indexOf("　") == -1 && this.InputPassword.getString().trim().indexOf(" ") == -1 && this.InputPassword.getString().trim().indexOf("　") == -1) {
              _size = (byte) this.InputAccount.getString().trim().length();
              Passwordlength = (byte) this.InputPassword.getString().trim().length();
              PhoneNumber = (byte) this.MakeSurePassword.getString().trim().length();
              _inputstr = this.InputAccount.getString().trim();
              _account = this.InputPassword.getString().trim();
              _password = this.MakeSurePassword.getString().trim();
              _move = true;
              if (_size >= 6 && 11 >= _size && Passwordlength >= 6 && 11 >= Passwordlength) {
                if (Common.isUnicodeExist(_inputstr)) {
                  _move = false;
                  this.addTicker("Tài khoản chỉ chứa chữ và số");
                  return;
                } else if (!Common.isUnicodeExist(_account) && !Common.isUnicodeExist(_password)) {
                  if (Passwordlength == PhoneNumber && _account.equals(_password)) {
                    if (_move) {
                      LandUI.getInstance().strLandAccounts = _inputstr;
                      LandUI.getInstance().strLandPassword = _account;
                      this.backScreen();
                      DCanvas.getInstance().setNetLoad(true);
                      NetSend.getInstance().sendClientStep((byte) 2);
                      NetSend.getInstance().sendRegister(LandUI.getInstance().strLandAccounts, LandUI.getInstance().strLandPassword, "null");
                      return;
                    }
                  } else {
                    _move = false;
                    this.addTicker("Mật khẩu không giống nhau!");
                  }
                  return;
                } else {
                  _move = false;
                  this.addTicker("Mật khẩu chỉ chứa chữ và số");
                  return;
                }
              } else {
                _move = false;
                this.addTicker("Tài khoản, mật khẩu chỉ từ 6-11 ký tự");
                return;
              }
            } else {
              this.addTicker("Tài khoản, mật khẩu không thể để trống");
              return;
            }
          case 2:
            if (this.InputAccount.getString().trim().indexOf(" ") == -1 && this.InputAccount.getString().trim().indexOf("　") == -1 && this.InputPassword.getString().trim().indexOf(" ") == -1 && this.InputPassword.getString().trim().indexOf("　") == -1) {
              _size = (byte) this.InputAccount.getString().trim().length();
              Passwordlength = (byte) this.InputPassword.getString().trim().length();
              PhoneNumber = (byte) this.InputTelNumber.getString().trim().length();
              MakeSureNumber = (byte) this.MakeSureTelNumber.getString().trim().length();
              _account = this.InputAccount.getString().trim();
              _password = this.InputPassword.getString().trim();
              _phoneNumnber = this.InputTelNumber.getString().trim();
              _tempString = this.MakeSureTelNumber.getString().trim();
              succeed = true;
              if (_size >= 6 && 11 >= _size && Passwordlength >= 6 && 11 >= Passwordlength) {
                if (Common.isUnicodeExist(_account)) {
                  succeed = false;
                  this.addTicker("Tài khoản chỉ chứa chữ và số");
                  return;
                } else if (Common.isUnicodeExist(_password)) {
                  succeed = false;
                  this.addTicker("Mật khẩu chỉ chứa chữ và số");
                  return;
                } else if (!_password.equals(LandUI.getInstance().strLandPassword)) {
                  succeed = false;
                  this.addTicker("Sai mật khẩu");
                  return;
                } else if (PhoneNumber == 11 && MakeSureNumber == 11) {
                  if (!Common.isUnicodeExist(_phoneNumnber) && !Common.isUnicodeExist(_tempString)) {
                    if (PhoneNumber == MakeSureNumber && _phoneNumnber.equals(_tempString)) {
                      if (succeed) {
                        this.backScreen();
                        DCanvas.getInstance().setNetLoad(true);
                        NetSend.getInstance().sendBindingPhone(_account, _password, _tempString);
                        if (Param.getInstance().EnterGame) {
                          if (Rms.strRmsName != null) {
                            DCanvas.getInstance().setNetLoad(true);
                            NetSend.getInstance().sendLand(Rms.strRmsName, Rms.strRmsPassword, (byte) 2);
                            NetSend.getInstance().sendRequestRes(IResConfig.RES_CONFIG.length);
                          }
                          Param.getInstance().EnterGame = false;
                        }
                        return;
                      }
                    } else {
                      succeed = false;
                      this.addTicker("SĐT không giống nhau");
                    }
                    return;
                  } else {
                    succeed = false;
                    this.addTicker("Sai SĐT");
                    return;
                  }
                } else {
                  succeed = false;
                  this.addTicker("Sai SĐT");
                  return;
                }
              } else {
                succeed = false;
                this.addTicker("Tài khoản, mật khẩu chỉ từ 6-11 ký tự");
                return;
              }
            } else {
              this.addTicker("Tài khoản, mật khẩu không thể để trống");
              return;
            }
          case 3:
            if (this.InputAccount.getString().trim().indexOf(" ") == -1 && this.InputAccount.getString().trim().indexOf("　") == -1) {
              _size = (byte) this.InputAccount.getString().trim().length();
              _namestr = this.InputAccount.getString().trim();
              succeed = true;
              if (_size >= 6 && _size <= 11) {
                if (Common.isUnicodeExist(_namestr)) {
                  succeed = false;
                  this.addTicker("Tài khoản chỉ chứa chữ và số");
                } else if (succeed) {
                  this.backScreen();
                  DCanvas.getInstance().setNetLoad(true);
                  NetSend.getInstance().sendRetrievePassword(_namestr);
                  return;
                }
                return;
              } else {
                succeed = false;
                this.addTicker("Tài khoản từ 6-11 ký tự");
                return;
              }
            } else {
              this.addTicker("Tài khoản, mật khẩu không thể để trống");
              return;
            }
          case 4:
            if (this.InputAccount.getString().trim().indexOf(" ") == -1 && this.InputAccount.getString().trim().indexOf("　") == -1 && this.InputPassword.getString().trim().indexOf(" ") == -1 && this.InputPassword.getString().trim().indexOf("　") == -1 && this.NewPassword.getString().trim().indexOf(" ") == -1 && this.NewPassword.getString().trim().indexOf("　") == -1 && this.MakeSureNewPassword.getString().trim().indexOf(" ") == -1 && this.MakeSureNewPassword.getString().trim().indexOf("　") == -1) {
              _size = (byte) this.InputAccount.getString().trim().length();
              Passwordlength = (byte) this.InputPassword.getString().trim().length();
              PhoneNumber = (byte) this.NewPassword.getString().trim().length();
              MakeSureNumber = (byte) this.MakeSureNewPassword.getString().trim().length();
              _account = this.InputAccount.getString().trim();
              _password = this.InputPassword.getString().trim();
              _phoneNumnber = this.NewPassword.getString().trim();
              _tempString = this.MakeSureNewPassword.getString().trim();
              succeed = true;
              if (_size >= 6 && 11 >= _size && Passwordlength >= 6 && 11 >= Passwordlength && PhoneNumber >= 6 && 11 >= PhoneNumber && MakeSureNumber >= 6 && 11 >= MakeSureNumber) {
                if (Common.isUnicodeExist(_account)) {
                  succeed = false;
                  this.addTicker("Tài khoản chỉ chứa chữ và số");
                } else if (Common.isUnicodeExist(_password)) {
                  succeed = false;
                  this.addTicker("Mật khẩu chỉ chứa chữ và số");
                } else if (!_password.equals(LandUI.getInstance().strLandPassword)) {
                  succeed = false;
                  this.addTicker("Sai mật khẩu");
                } else if (!Common.isUnicodeExist(_phoneNumnber) && !Common.isUnicodeExist(_tempString)) {
                  if (PhoneNumber == MakeSureNumber && _phoneNumnber.equals(_tempString)) {
                    if (succeed) {
                      this.backScreen();
                      DCanvas.getInstance().setNetLoad(true);
                      NetSend.getInstance().sendResetPassWord(_account, _password, _tempString);
                    }
                  } else {
                    succeed = false;
                    this.addTicker("Mật khẩu không giống nhau!");
                  }
                } else {
                  succeed = false;
                  this.addTicker("Mật khẩu chỉ chứa chữ và số");
                }
              } else {
                succeed = false;
                this.addTicker("Tài khoản, mật khẩu chỉ từ 6-11 ký tự");
              }
            } else {
              this.addTicker("Tài khoản, mật khẩu không thể để trống");
            }
          }
        }
        break;
      case 40:
        this.bytChatType = (byte) this.CGSelect.getSelectedIndex();
        this.intCurPlace = this.inputField.getCaretPosition();
        if (c == this.addCommand) {
          this.chatstr = this.inputField.getString();
          Param.getInstance().bytPropBagType = 2;
          GameControl.getInstance().setScreen(DCanvas.getInstance());
          GameControl.getInstance().CreateState((byte) 3);
          GameUI.getInstance().setNextMenu((byte) 10, MenuUI.STRING_OPTION_ARM);
          DCanvas.getInstance().setNetLoad(true);
          NetSend.getInstance().sendFrameEquip((byte) 1, (byte) 0, 0);
          DCanvas.getInstance().setNetLoad(true);
          NetSend.getInstance().sendFrameEquip((byte) 1, (byte) 0, 0);
        } else if (c == this.backCommand) {
          this.backScreen();
        } else if (c == this.faceCommand) {
          this.chatstr = this.inputField.getString();
          GameControl.getInstance().setScreen(DCanvas.getInstance());
          GameControl.getInstance().CreateState((byte) 11);
          CueUI.getInstance().setFullFace();
        } else if (c == this.okCommand) {
          name = this.nameField.getString();
          if (name != null && name.length() < 1 && this.bytChatType == 0) {
            this.addTicker(STRING_CUE_NAME_SMALL);
            if (this.size() != 3) {
              this.delete(3);
            }
            return;
          }
          if (name != null && this.bytChatType == 0 && name.equals(ORPMe.ME.strNickName)) {
            this.addTicker(STRING_CUE_NAME_ONESELF);
            return;
          }
          _namestr = this.inputField.getString();
          if (_namestr == null) {
            this.addTicker(STRING_CUE_CONTENT);
            if (this.size() == 3) {
              return;
            }
            this.delete(3);
            return;
          }
          byte _temptype = 0;
          _inputstr = this.CGSelect.getString(this.bytChatType);
          if (_inputstr.equals(this.STRING_TALK_CHANNEL[0])) {
            _temptype = 0;
          } else if (_inputstr.equals(this.STRING_TALK_CHANNEL[2])) {
            _temptype = 1;
          } else if (_inputstr.equals(this.STRING_TALK_CHANNEL[3])) {
            _temptype = 2;
          } else if (_inputstr.equals(STRING_TALK_CHANNEL_CONSORTIA)) {
            _temptype = 4;
          } else if (_inputstr.equals(STRING_TALK_CHANNEL_TROOP)) {
            _temptype = 3;
          } else if (_inputstr.equals(this.STRING_TALK_CHANNEL[1])) {
            _temptype = 10;
          }
          _account = this.siftChatContent(_namestr);
          if (_account.length() <= 0) {
            this.addTicker("Nội dung không hợp lệ");
            this.inputField.setString("");
          } else {
            Param.getInstance().bytOldChatChannel = _temptype;
            NetSend.getInstance().sendChat(_account, _temptype, name);
            this.backScreen();
          }
        } else {
          this.chatstr = this.inputField.getString();
          name = this.chatstr.substring(0, this.intCurPlace);
          _namestr = this.chatstr.substring(this.intCurPlace);
          if (this.chat1Command != null && c == this.chat1Command) {
            _titlestr = name + Rms.strsMacroChat[1] + _namestr;
            if (_titlestr.length() > 24) {
              _titlestr = _titlestr.substring(0, 24);
            }
            this.inputField.setString(_titlestr);
          } else if (this.chat2Command != null && c == this.chat2Command) {
            _titlestr = name + Rms.strsMacroChat[3] + _namestr;
            if (_titlestr.length() > 24) {
              _titlestr = _titlestr.substring(0, 24);
            }
            this.inputField.setString(_titlestr);
          } else if (this.chat3Command != null && c == this.chat3Command) {
            _titlestr = name + Rms.strsMacroChat[5] + _namestr;
            if (_titlestr.length() > 24) {
              _titlestr = _titlestr.substring(0, 24);
            }
            this.inputField.setString(_titlestr);
          } else if (this.chat4Command != null && c == this.chat4Command) {
            _titlestr = name + Rms.strsMacroChat[7] + _namestr;
            if (_titlestr.length() > 24) {
              _titlestr = _titlestr.substring(0, 24);
            }
            this.inputField.setString(_titlestr);
          } else if (this.chat5Command != null && c == this.chat5Command) {
            _titlestr = name + Rms.strsMacroChat[9] + _namestr;
            if (_titlestr.length() > 24) {
              _titlestr = _titlestr.substring(0, 24);
            }
            this.inputField.setString(_titlestr);
          }
        }
        break;
      case 41:
        this.intCurPlace = this.inputField.getCaretPosition();
        if (c == this.addCommand) {
          this.chatstr = this.inputField.getString();
          Param.getInstance().bytPropBagType = 2;
          GameControl.getInstance().setScreen(DCanvas.getInstance());
          GameControl.getInstance().CreateState((byte) 3);
          MenuUI.getInstance().setState((byte) 10, MenuUI.STRING_OPTION_ARM);
        }
        if (c == this.backCommand) {
          this.backScreen();
        } else if (c == this.faceCommand) {
          this.chatstr = this.inputField.getString();
          GameControl.getInstance().setScreen(DCanvas.getInstance());
          GameControl.getInstance().CreateState((byte) 11);
          CueUI.getInstance().setFullFace();
        } else if (c == this.okCommand) {
          name = this.inputField.getString().trim();
          if (name.length() < 1) {
            this.addTicker(STRING_CUE_CONTENT);
          } else {
            _namestr = this.siftChatContent(name);
            if (_namestr.length() <= 0) {
              this.addTicker("Nội dung không hợp lệ");
              this.inputField.setString("");
            } else {
              NetSend.getInstance().sendChat(_namestr, (byte) 0, this.strChatName);
              this.backScreen();
            }
          }
        }
        break;
      case 44:
        this.intCurPlace = this.inputField.getCaretPosition();
        if (c == this.backCommand) {
          this.backScreen();
        } else if (c == this.faceCommand) {
          this.chatstr = this.inputField.getString();
          GameControl.getInstance().setScreen(DCanvas.getInstance());
          GameControl.getInstance().CreateState((byte) 11);
          CueUI.getInstance().setFullFace();
        } else if (c == this.okCommand) {
          _size = (byte) this.inputField.getString().trim().length();
          if (_size < 1) {
            this.addTicker(STRING_CUE_CONTENT);
          } else {
            NetSend.getInstance().sendClarion(this.inputField.getString().trim());
            this.backScreen();
          }
        }
        break;
      case 45:
        this.bytChatType = (byte) this.CGSelect.getSelectedIndex();
        this.intCurPlace = this.inputField.getCaretPosition();
        if (c == this.backCommand) {
          this.showForm((byte) 40);
        } else if (c == this.okCommand) {
          byte _temptype = 0;
          _namestr = this.CGSelect.getString(this.bytChatType);
          if (_namestr.equals(this.STRING_TALK_CHANNEL[0])) {
            _temptype = 0;
          } else if (_namestr.equals(this.STRING_TALK_CHANNEL[2])) {
            _temptype = 1;
          } else if (_namestr.equals(this.STRING_TALK_CHANNEL[3])) {
            _temptype = 2;
          } else if (_namestr.equals(STRING_TALK_CHANNEL_CONSORTIA)) {
            _temptype = 4;
          } else if (_namestr.equals(STRING_TALK_CHANNEL_TROOP)) {
            _temptype = 3;
          } else if (_namestr.equals(this.STRING_TALK_CHANNEL[1])) {
            _temptype = 10;
          }
          Param.getInstance().bytOldChatChannel = _temptype;
          this.showForm((byte) 40);
        }
      }
    } catch(Exception var14) {
      var14.printStackTrace();
      this.backScreen();
    }
  }

  private void addTicker(String _str) {
    this.TickerHint = new Ticker("Lỗi：" + _str);
    this.setTicker(this.TickerHint);
  }

  private void backTempScreen() {
    GameControl.getInstance().setScreen(DCanvas.getInstance());
  }

  private void backScreen() {
    GameControl.getInstance().setScreen(DCanvas.getInstance());
    this.clean();
  }

  public void clean() {
    this.okCommand = null;
    this.faceCommand = null;
    this.backCommand = null;
    this.nameField = null;
    this.inputField = null;
    this.CGSelect = null;
    fd = null;
    this.changeChannal = null;
  }

  private String siftChatContent(String _content) {
    short i;
    int _n;
    String _temp0;
    String _temp1;
    for (i = 0; i < _content.length(); i++) {
      _n = _content.indexOf("\n");
      if (_n == -1) {
        break;
      }
      _temp0 = _content.substring(0, _n);
      _temp1 = _content.substring(_n + 2);
      _content = _temp0 + _temp1;
      i = 0;
    }
    for (i = 0; i < _content.length(); i++) {
      _n = _content.indexOf("#S");
      if (_n == -1) {
        break;
      }
      _temp0 = _content.substring(0, _n);
      _temp1 = _content.substring(_n + 2);
      _content = _temp0 + _temp1;
      i = 0;
    }
    for (i = 0; i < _content.length(); i++) {
      _n = _content.indexOf("#F26");
      if (_n == -1) {
        break;
      }
      _temp0 = _content.substring(0, _n + 3);
      _content.substring(_n + 3, _n + 4);
      _temp1 = "5";
      _content = _temp0 + _temp1;
      i = 0;
    }
    return _content;
  }

  public void setChatContent(String _str) {
    this.inputField.setString(_str);
    this.showFormDes();
  }

  public void setChatAddProp_Equip(byte _type, byte _index) {
    try {
      StringBuffer _sb = new StringBuffer();
      _sb.append("[");
      if (_type == 0) {
        _sb.append("w");
      } else {
        _sb.append("z");
      }
      _sb.append(_index);
      _sb.append("]");
      if (this.chatstr != null) {
        String _temp0 = this.chatstr.substring(0, this.intCurPlace);
        String _temp1 = this.chatstr.substring(this.intCurPlace);
        this.intCurPlace = (_temp0 + _sb.toString()).length();
        this.chatstr = _temp0 + _sb.toString() + _temp1;
        this.inputField.setString(this.chatstr);
        DCanvas.getInstance().buttonRightFlash = 1;
        DCanvas.getInstance().buttonRightFlash = 0;
        MenuUI.getInstance().keyRightSoftEvent();
      } else {
        this.inputField.setString(_sb.toString());
        DCanvas.getInstance().buttonRightFlash = 1;
        DCanvas.getInstance().buttonRightFlash = 0;
        MenuUI.getInstance().keyRightSoftEvent();
      }
    } catch(Exception var6) {
      DCanvas.getInstance().addInformation("Hộp nhập liệu đã đầy!");
    }
  }

  public void setChatAddProp(byte _type, byte _index) {
    try {
      StringBuffer _sb = new StringBuffer();
      _sb.append("[");
      switch (_type) {
      case 36:
        _sb.append("y");
        break;
      case 37:
        _sb.append("c");
        break;
      case 38:
        _sb.append("r");
        break;
      case 39:
        _sb.append("t");
      }
      _sb.append(_index);
      _sb.append("]");
      if (this.chatstr != null) {
        String _temp0 = this.chatstr.substring(0, this.intCurPlace);
        String _temp1 = this.chatstr.substring(this.intCurPlace);
        this.intCurPlace = (_temp0 + _sb.toString()).length();
        this.chatstr = _temp0 + _sb.toString() + _temp1;
        this.inputField.setString(this.chatstr);
        DCanvas.getInstance().addInformation("Thêm thành công!");
        DCanvas.getInstance().buttonRightFlash = 1;
        DCanvas.getInstance().buttonRightFlash = 0;
        MenuUI.getInstance().keyRightSoftEvent();
      } else {
        this.inputField.setString(_sb.toString());
        DCanvas.getInstance().addInformation("Thêm thành công!");
        DCanvas.getInstance().buttonRightFlash = 1;
        DCanvas.getInstance().buttonRightFlash = 0;
        MenuUI.getInstance().keyRightSoftEvent();
      }
    } catch(Exception var6) {
      DCanvas.getInstance().addInformation("Hộp nhập liệu đã đầy!");
    }
  }
}