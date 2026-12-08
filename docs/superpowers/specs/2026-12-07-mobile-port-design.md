# Thiết kế: đưa Long Tinh lên Android và iOS, đồ hoạ không phụ thuộc độ phân giải

## Mục đích
Người dùng muốn:
- Nâng cấp client để hình ảnh không còn gắn với kích thước pixel cố định. Màn hình nào cũng nét và đúng tỉ lệ.
- Chạy game trên Android và iOS.
- Claude lên kế hoạch và theo dự án lâu dài.

## Giả định
- **Đã xác nhận 2026-12-08:** phát cho nhóm bạn chơi, Android cài APK, iOS qua TestFlight, không lên Google Play/App Store.
- Bản di động dành cho một nhóm người chơi. Android cài bằng file APK. iOS cài qua TestFlight (giới hạn 10.000 người thử, mỗi bản dùng được 90 ngày) hoặc cài tay qua tài khoản nhà phát triển.
- Không lên Google Play hay App Store. Lý do: cửa hàng đòi quyền sở hữu hình ảnh và nội dung game, và kéo theo đăng nhập, thanh toán, quy trình duyệt. Nếu sau này muốn phát hành công khai thì đó là một dự án riêng.
- Server (Java + MySQL) và giao thức mạng giữ nguyên. Client J2ME cũ vẫn chơi song song được trong suốt quá trình chuyển.

## Hiện trạng (đã đo)
- Client J2ME khoảng 70.700 dòng Java, 125 lớp.
- Phần API J2ME mà client dùng rất nhỏ:
  - `lcdui`: Graphics, Image, Font, Canvas, cùng một Form/TextField để gõ chữ.
  - `rms`: RecordStore, để lưu tài khoản và cài đặt.
  - `io`: SocketConnection, HttpConnection.
  - `MIDlet`.
- Dự án đã có sẵn:
  - Bản giả lập các API này để biên dịch (`source/tools/midp_stubs_src`).
  - Bản chạy thật các API này trên AWT để xem trước giao diện (`source/lib/midp-awt-preview.jar`). Điều này chứng minh có thể thay nền chạy mà không sửa logic game.
- Đồ hoạ:
  - Thế giới chia ô 16px. Giao diện tính bằng toạ độ pixel.
  - Có bộ ảnh HD x3 (`client_hd`, 25 MB) và lớp vẽ HD (`HdWorld`, `ScreenScaler`).
  - Có ảnh nền map lớn (`mapfull`).

## Các hướng đã cân nhắc
- **A. Giữ code game, thay nền chạy bằng libGDX (Java).** Chọn hướng này.
  - Viết lại phần API J2ME (Graphics/Image/Font/Canvas/RecordStore/Socket/MIDlet) trên libGDX. 70.700 dòng logic game, mạng và giao diện chạy gần như nguyên vẹn.
  - libGDX ra Android trực tiếp. Ra iOS qua RoboVM/MobiVM, công cụ chính thức của libGDX.
  - Chi phí thấp nhất, rủi ro thấp nhất, có bản chạy sớm nhất.
- **B. Viết lại client bằng Godot hoặc Unity.**
  - Đẹp và gọn nhất về lâu dài.
  - Phải làm lại toàn bộ giao thức mạng (riêng `NetParse*` đã rất lớn), toàn bộ giao diện và mọi tính năng. Mất nhiều tháng, dễ sót tính năng.
  - Không chọn bây giờ. Có thể làm từng màn sau khi A chạy ổn.
- **C. Giữ J2ME, chạy bằng J2ME Loader trên Android.**
  - Không tốn công.
  - Không có iOS, và vẫn bị giới hạn bởi pixel. Không đạt mục tiêu.

## Thiết kế (hướng A)

### 1. Lớp nền `lt-platform` (libGDX)
Hiện thực các lớp J2ME mà client dùng, cùng tên gói, để code cũ biên dịch nguyên.
- `Graphics` vẽ bằng SpriteBatch/ShapeRenderer, giữ đúng ngữ nghĩa clip, translate, anchor, drawRegion và các phép xoay lật.
- `Image` là texture. Ảnh ARGB tạo bằng code (ví dụ `PngImage`) đưa lên GPU một lần.
- `Font` dùng chữ vector (FreeType, phông có đủ dấu tiếng Việt), vẽ ở độ phân giải thật.
- `RecordStore` lưu bằng Preferences/file.
- `Socket` dùng java.net.
- Ô gõ chữ (Form/TextField) dùng bàn phím ảo của hệ điều hành.

### 2. Không phụ thuộc pixel
- Code game tiếp tục tính theo **đơn vị logic**, như hiện tại. Lớp nền nhân với hệ số màn hình (`scale = chiều cao thật / chiều cao logic`) và vẽ ở độ phân giải thật. Hình không bị phóng pixel mà vẽ bằng ảnh đúng mật độ.
- Ảnh có nhiều mật độ: x1 (gốc), x2, x3 (`client_hd`). Lớp nền tự chọn bản gần với hệ số màn hình nhất. Ảnh nào chưa có HD thì phóng bằng bộ lọc làm mượt, không phóng răng cưa.
- Chữ là vector nên luôn nét.
- Kích thước logic:
  - Chiều cao logic cố định khoảng 480 đơn vị.
  - Chiều rộng logic tính theo tỉ lệ màn hình, ví dụ 19.5:9 thì khoảng 1040.
  - Giao diện dàn theo mép, không đặt cố định ở giữa.
- Phần ảnh map lớn (`mapfull`) và khung trang trí map NPC dùng lại được nguyên vẹn.

### 3. Điều khiển cảm ứng
- Thêm cần điều khiển ảo và nút kỹ năng vẽ lớp trên.
- Chạm được chuyển thành sự kiện phím và chạm cũ, nên logic game không phải sửa.

### 4. Dự án và build
- Thư mục mới `mobile/` là một dự án Gradle libGDX, gồm các phần `core`, `android`, `ios`.
- `core` dùng trực tiếp `source/client_src`.
- Ảnh lấy từ jar client hiện tại và `client_hd`.
- Build Android: Gradle ra APK, làm được trên máy Windows hiện có.
- **Build iOS bắt buộc cần máy Mac** (Xcode) và tài khoản Apple Developer (99 USD/năm). Đây là điều kiện người dùng phải chuẩn bị.

### 5. Theo dõi dự án lâu dài
Gồm các việc:
- Một nhánh git cho mỗi giai đoạn.
- Một file `ROADMAP.md` ghi tiến độ.
- Kiểm thử tự động cho lớp nền: vẽ màn hình mẫu rồi so ảnh với `UiPreview`.
- Bot `WalkBot`/`MapCheck` hiện có dùng để kiểm tra server sau mỗi thay đổi.

## Các giai đoạn
1. **Nền chạy trên máy tính:** lớp nền libGDX chạy được bản desktop, vào đến màn đăng nhập, dùng phông vector. Kiểm chứng bằng cách so ảnh với `UiPreview`.
2. **Vào game:** kết nối server, tạo nhân vật, đi lại, đánh quái trên bản desktop. Kiểm chứng bằng chính các bước mà bot đang làm.
3. **Android:** ra APK, có điều khiển cảm ứng, bàn phím ảo, chọn ảnh theo mật độ màn hình. Thử trên một điện thoại thật.
4. **Giao diện theo tỉ lệ màn hình:** các màn đăng nhập, cửa hàng, nhận nhiệm vụ, HUD dàn theo mép và theo hệ số màn hình. Đây chính là phần "tỉ lệ còn nhỏ" người dùng đã nêu.
5. **iOS:** build trên Mac, phát qua TestFlight.
6. **Ảnh HD còn thiếu:** bổ sung bộ x2/x3 cho những nhóm ảnh chưa có.

## Không làm
- Không sửa server hay giao thức. Không làm phần phát hành lên cửa hàng.
- Không viết lại logic game.

## Phản mục tiêu
- Bản di động lệch tính năng so với bản J2ME, ví dụ thiếu màn hình hoặc sai gói tin.
- Hình mờ hoặc răng cưa trên màn hình nét.
- Chữ tiếng Việt lỗi dấu.

## Việc đang dở liên quan
- Kế hoạch khung trang trí map NPC (`docs/superpowers/plans/2026-12-07-npc-map-border.md`) vẫn có ích. Phần ảnh và phần server dùng chung cho cả bản di động.
- Phần sửa client trong kế hoạch đó (`MapBorder`, camera) cũng dùng được, vì code client được giữ nguyên trong hướng A.

## Để builder quyết
Phiên bản libGDX và MobiVM, phông chữ cụ thể, cách đóng gói ảnh (texture atlas), hình dạng cần điều khiển ảo.
