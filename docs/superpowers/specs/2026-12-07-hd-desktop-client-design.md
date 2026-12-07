# Thiết kế: client HD trên máy tính (libGDX) và kho ảnh HD

## Mục đích
Người dùng muốn game nét hơn ở cả năm phần: nền map, nhân vật, chữ, khung giao diện và icon.
- Người dùng chọn cách 2: làm client mới bằng libGDX, giữ nguyên code game, chạy trước trên Windows.
- Việc lên di động để tính sau. Câu hỏi về quyền phát hành công khai cũng để sau.
- Client mới là giai đoạn 1–2 của `2026-12-07-mobile-port-design.md`, nên công làm ra dùng lại được khi lên Android/iOS.

## Mục tiêu
- Có một ứng dụng Windows `LongTinh HD` chạy toàn bộ code client hiện có (`source/client_src`). Ứng dụng kết nối server đang chạy, đăng nhập, vào game, đi lại, đánh quái, mở túi, cửa hàng và nhiệm vụ như bản J2ME.
- Cửa sổ kéo to nhỏ tuỳ ý, có chế độ toàn màn hình. Mọi thứ vẽ ở độ phân giải thật của cửa sổ:
  - Ảnh lấy bản HD theo hệ số màn hình.
  - Chữ dùng phông vector, có đủ dấu tiếng Việt.
  - Đường kẻ và khung tô vẽ ở độ phân giải thật.
- Ở 1920x1080, không thấy hạt pixel phóng to hay nét mờ ở cả năm phần người dùng nêu.
- Có kho ảnh HD x2 và x3 cho mọi ảnh trong jar client còn thiếu bản HD.

## Không làm
- Không sửa server hay giao thức.
- Không viết lại logic game. Code client chỉ sửa ở chỗ thật sự bắt buộc, và mỗi chỗ sửa vẫn biên dịch được cho bản J2ME.
- Không làm Android/iOS, không làm phần phát hành lên cửa hàng.
- Không thay đổi kích thước khung nhìn logic (người chơi nhìn thấy bao nhiêu map). Chỉ thay độ nét.

## Phản mục tiêu
- Thiếu màn hình, thiếu chức năng, hoặc gói tin khác so với bản J2ME.
- Ảnh HD đổi màu, đổi hình dạng, sinh ra chi tiết lạ không có trong ảnh gốc, hoặc có viền trong suốt lem màu.
- Nền map HD lệch toạ độ với ô đi lại.
- Chữ tiếng Việt lỗi dấu hoặc tràn khung.
- Ứng dụng giật, dưới 30 khung hình mỗi giây ở 1920x1080 trên máy hiện tại (GTX 1080).

## Ràng buộc
- `D:\game-dragonpoint\source\` chỉ đọc được với Claude.
  - Dự án mới đặt ở `D:\game-dragonpoint\hdclient\`. Đây là thư mục mới, cần kiểm tra Claude ghi được. Nếu không ghi được thì đặt ở `C:\Users\Admin\Documents\longtinh_hd\`.
  - Code client đọc thẳng từ `source/client_src`. Chỗ nào bắt buộc sửa thì làm bản sao kèm danh sách để người dùng chép.
- Máy đã có sẵn:
  - JDK 26
  - Android SDK và bộ nhớ đệm Gradle
  - Python 3.12 venv có PyTorch CUDA (`map_expand/venv`), card GTX 1080 8 GB
- **Cần người dùng đồng ý tải:**
  - Thư viện libGDX và các phụ thuộc Gradle (khoảng 100–200 MB, từ Maven Central).
  - Mô hình Real-ESRGAN `RealESRGAN_x4plus_anime_6B` (khoảng 18 MB, từ trang phát hành GitHub chính thức).
  - Phông chữ mã nguồn mở có tiếng Việt: Be Vietnam Pro hoặc Noto Sans (vài MB, từ Google Fonts).

## Các hướng đã cân nhắc
1. **Sửa lớp vẽ trong client J2ME, chạy trên emulator.** Không chọn. Gần 50 file gọi lệnh vẽ trực tiếp, phải đổi gốc cách vẽ bên trong emulator, dễ lỗi thứ tự lớp.
2. **Client libGDX trên máy tính, giữ code game.** **Người dùng chọn.**
3. **Chỉ nâng nền map và nhân vật trong client cũ.** Không chọn. Không làm nét được chữ, khung và icon.

## Thiết kế

### A. Kho ảnh HD (`hdclient/assets-hd/`)
1. Lấy toàn bộ ảnh PNG trong jar client hiện tại, gồm `mapfull`, `ui`, `prop`, `loading`, `tile`, `building`, `npc`, `decorate`… Lập bảng `hash nội dung → đường dẫn`.
2. Ảnh đã có bản HD x3 trong `client_hd` thì dùng lại. Bản x2 lấy từ `client_hd2`.
   - Builder so mẫu ảnh nhân vật cũ với bản Real-ESRGAN.
   - Nếu bản mới rõ ràng đẹp hơn thì tạo lại, và ghi lại quyết định.
3. Ảnh còn thiếu thì chạy Real-ESRGAN x4 (bản anime) trên GPU, rồi thu về x3 và x2 bằng Lanczos.
   - Kênh trong suốt phóng riêng, sau đó làm sạch: điểm gần trong suốt thì xoá hẳn, mép không lem màu nền.
   - Ảnh nền map lớn được cắt mảnh có chồng lấn để vừa 8 GB bộ nhớ card đồ hoạ.
4. Kiểm tra từng ảnh:
   - Kích thước đúng `gốc × hệ số`.
   - Thu bản HD về x1 rồi so với ảnh gốc, sai khác trung bình phải dưới ngưỡng. Builder chọn ngưỡng, khoảng PSNR ≥ 28 dB.
   - Ảnh nào không đạt thì dùng phóng bằng thuật toán (xBR/Scale3x) thay thế và ghi lại.
   - Ghép ảnh so sánh theo nhóm để duyệt bằng mắt.

### B. Lớp nền MIDP trên libGDX (`hdclient/platform/`)
Hiện thực các lớp `javax.microedition.*` mà client dùng, cùng tên gói. Danh sách đã đo:
- `lcdui`: Graphics, Image, Font, Canvas, Display, Displayable, Form, TextField, ChoiceGroup, Command, CommandListener, Ticker
- `rms`: RecordStore và các lớp đi kèm
- `io`: Connector, SocketConnection, HttpConnection
- `midlet`: MIDlet

Có thể tham khảo bản AWT sẵn có `source/lib/midp-awt-preview.jar`.

- **Luồng chạy.**
  - Game giữ vòng lặp riêng của nó: 10 khung/giây, `DCanvas`.
  - Mỗi lần game vẽ, các lệnh vẽ được ghi thành danh sách lệnh.
  - Luồng đồ hoạ của libGDX phát lại danh sách gần nhất mỗi khung hình.
  - Ảnh vẽ ngoài màn hình (Image có thể sửa) được phát lại vào FrameBuffer.
- **Toạ độ.**
  - Game vẽ theo đơn vị logic. Kích thước logic chọn theo cùng quy tắc với bản J2ME đang dùng trong game: tối thiểu 1000x560, giữ tỉ lệ cửa sổ.
  - Lớp nền nhân mọi toạ độ với `scale = cao cửa sổ / cao logic`. Hệ số có thể lẻ.
- **Ảnh HD theo nội dung.**
  - `Image.createImage(byte[])` tính hash dữ liệu rồi tra bảng ở phần A, nạp bản HD gần với `scale` nhất.
  - `drawImage`/`drawRegion` vẽ bản HD vào đúng khung logic. Vùng cắt `drawRegion` được nhân theo hệ số của bản HD.
  - `getRGB` vẫn trả dữ liệu x1, nên logic game không đổi.
  - Nhờ cách này game không cần biết có ảnh HD.
- **Chữ.**
  - `Font` dùng FreeType ở cỡ `cỡ logic × scale`.
  - `stringWidth` và `getHeight` trả theo đơn vị logic, làm tròn nhất quán để bố cục giữ như cũ.
- **Phần vẽ HD cũ của bản J2ME** (`HdWorld`, `ScreenScaler`, Scale2x) bị tắt bằng thuộc tính `LT-HD: off` và `LT-Scale: 1`, vì lớp nền đã lo phần này.
- **Nhập liệu.**
  - Chuột chuyển thành sự kiện chạm.
  - Bàn phím chuyển thành mã phím giống MicroEmulator hiện tại.
  - Ô gõ chữ (Form/TextField) dùng một hộp nhập vẽ lớp trên.
- **Lưu dữ liệu.** `RecordStore` lưu file trong `%APPDATA%/LongTinhHD/`.

### C. Ứng dụng và build
- Dự án Gradle gồm `platform`, `core` (biên dịch `source/client_src`) và `desktop` (LWJGL3).
- Kết quả là thư mục chạy được, có file `LongTinhHD.bat` và một file jar.
- Thông số kết nối lấy từ manifest jar hiện tại (`EMU_LANDURL`).

## Kiểm chứng
1. **Kho ảnh:** kiểm tra tự động như ở mục A.4, kèm ảnh ghép duyệt bằng mắt.
2. **Lớp nền:**
   - Vẽ các màn mẫu bằng cả `UiPreview` (AWT, hệ số 1) và lớp nền mới ở hệ số 1, so ảnh. Các màn gồm HUD, túi đồ, cửa sổ phím tắt, chú thích, NPC và màn đăng nhập mới.
   - Lệch được chấp nhận là do phông chữ và khử răng cưa.
3. **Chơi thật:**
   - Ứng dụng đăng nhập server local bằng tài khoản thử `tester1`, vào game, đi qua ba map (125, 3, 58), mở túi, cửa hàng, nhận nhiệm vụ.
   - Chụp màn hình ở 1920x1080 và ở cửa sổ 1280x720 để người dùng duyệt.
4. **Tốc độ:** đo số khung hình mỗi giây ở 1920x1080, phải ≥ 30.

## Quyết định của tôi (người dùng xem lại)
- Đặt dự án ở thư mục mới `hdclient\`.
- Mô hình phóng ảnh: Real-ESRGAN anime. Phông chữ: Be Vietnam Pro hoặc Noto Sans.
- Kích thước khung nhìn logic giữ như bản J2ME. Chỉ tăng độ nét, không zoom.
- Tra ảnh HD bằng hash nội dung, để không phải sửa code game.

## Để builder quyết
Phiên bản libGDX, cách tổ chức texture atlas và bộ nhớ đệm, ngưỡng kiểm tra ảnh, cách ánh xạ phím, chi tiết phát lại danh sách lệnh và FrameBuffer.
