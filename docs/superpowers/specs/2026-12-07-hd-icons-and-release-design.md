# Icon trong danh sách + kiểm tra và đóng gói client HD — thiết kế ngắn

Ngày: 2026-12-07. Người dùng đã duyệt ("tôi đồng ý"). Làm lần lượt: phần 1 rồi phần 2.

## Phần 1 — Icon vật phẩm trong danh sách to và rõ hơn

**Vì sao:** túi đồ và thanh phím tắt đã có icon HD to khoảng 80% ô. Các màn khác (cửa hàng, giao dịch, khảm sách kỹ năng, dòng thông tin) vẫn vẽ icon cỡ gốc 16 điểm, nhìn nhỏ.

**Hiện trạng:** khoảng 20 chỗ vẽ icon trong `face/MenuUI.java` (và `GameUI.drawOptionImage`), chia làm hai loại:
- Icon trong ô có khung: ô khảm sách kỹ năng (ô cao 30), lưới giao dịch (bước 24), ô thú cưng.
- Icon đứng trước chữ trong dòng (`drawOptionImage`, danh sách nguyên liệu, cửa hàng). Chữ luôn bắt đầu cách icon 18–20 điểm.

**Cách làm (đã duyệt):**
- Icon trong ô có khung: vẽ qua `HdWorld.drawIcon`, lấp khoảng 80% ô.
- Icon trong dòng: icon cao bằng dòng chữ (`Macro.FONTHEIGHT`, khoảng 20 điểm ở client HD). Chữ giữ nguyên vị trí. Không giãn dòng.
- Bản J2ME vẽ như cũ. Chỉ client HD có ảnh HD vừa khít. Icon không có bản HD thì vẽ kiểu cũ.

**Không làm:** không đổi chiều cao dòng hay bố cục màn hình.

**Phương án đã cân nhắc:**
- Giãn mọi dòng để icon lên 24–32 điểm: bị loại, vì phải sửa bố cục hàng chục màn, rủi ro vỡ giao diện.
- Phóng to icon ở tầng client HD cho mọi lệnh vẽ ảnh 16x16: bị loại, vì icon sẽ đè lên chữ.

## Phần 2 — Kiểm tra hết bản HD và đóng gói

**Kiểm tra trong game thật (server local):**
- Đi map 125, 3, 58.
- Cửa hàng: mua và bán.
- Nhận và trả nhiệm vụ.
- Đổi cỡ cửa sổ, toàn màn hình (F11).

Lỗi nào gặp thì sửa luôn. Mỗi bước có ảnh chụp và số đo khung hình.

**Đóng gói:** thư mục `hdclient/dist/LongTinhHD/` gồm:
- `LongTinhHD.jar`: runtime và client đã biên dịch.
- `fonts/` và kho ảnh `assets-hd/`.
- `LongTinhHD.bat`: mở là chơi, không cần build. Cần Java 17 trở lên trên máy.

**Thu nhỏ kho ảnh:**
- Hiện kho nặng khoảng 4GB, chủ yếu là ảnh nền map.
- Ảnh lớn không có vùng trong suốt sẽ lưu dạng JPEG chất lượng 92. Client nhận cả `.png` và `.jpg`.
- Gửi ảnh so sánh cho người dùng duyệt chất lượng trước khi dùng làm mặc định.
