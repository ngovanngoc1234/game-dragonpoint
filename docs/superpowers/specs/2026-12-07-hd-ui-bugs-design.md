# Sửa 4 lỗi giao diện thấy khi thử client HD — thiết kế ngắn

Ngày: 2026-12-07. Người dùng đã duyệt ("tôi đồng ý làm đi").

**Vì sao:** khi thử bản HD (cửa hàng Thần Y, nhiệm vụ "Sơ Nhập Giang Hồ") thấy 4 lỗi làm màn hình xấu và khó đọc.

## Các lỗi và cách sửa
1. **Lưới cửa hàng nhỏ** (ô 22 điểm kiểu cũ, co giữa khung rộng): bật kiểu lưới mới `PackageBox.setModern` cho lưới hàng NPC và túi của người chơi trong cửa hàng (state -39/-43 ở `MenuUI`). Ô to cỡ ô túi đồ, vừa khung, căn giữa.
2. **Chữ bị cắt giữa từ** và 3. **mô tả nhiệm vụ lặp một đoạn**: cùng nguyên nhân ở `means/AnalysisWordContent` (bộ chia dòng chữ có màu `#Sn…#E`). Viết lại phần chia dòng: ngắt ở khoảng trắng (từ dài hơn cả dòng mới cắt), không lặp chữ. Giữ đầu ra cũ (`ChatContent` với `mX`, `mY`, `fontColor`; `bytLineNum`, `shtLenght`, `wenZi()`), giữ cách riêng của `analysisChatContent1`: đoạn chữ màu bắt đầu dòng mới. Ký tự "#" lạ: xác định do dữ liệu hay do bộ chia dòng; nếu do bộ chia dòng thì sửa.
4. **Thanh tab tràn mép phải sau khi bán**: tìm nguyên nhân rồi sửa tận gốc, không ép độ rộng.

## Ràng buộc
- Sửa trong sandbox `C:\Users\Admin\Documents\map_expand\sandbox\client\client_src`; người dùng chép về `source\client_src`. Bản J2ME dùng chung code.
- Không đổi bố cục màn khác, không đổi chữ nhiệm vụ. Không push.

## Phương án đã cân nhắc
- Lưới cửa hàng: phóng to cả lưới cũ theo hệ số → loại, vì lưới cũ đặt cứng 22/24 ở nhiều chỗ (chạm, thanh cuộn); kiểu mới đã có sẵn và đã chạy ở túi đồ.
- Chia dòng: vá từng nhánh của hàm cũ → loại, hàm cũ có trạng thái độ rộng sai sau mỗi lần xuống dòng; viết lại một thuật toán gọn dễ thử hơn.

## Kiểm tra
- Bài thử tự động cho bộ chia dòng: chữ dài, chữ màu, `\n`, từ dài hơn dòng, không mất/không lặp ký tự.
- Vào game thử lại: cửa hàng Thần Y (mua, bán, chạm ô), nhiệm vụ "Sơ Nhập Giang Hồ", hộp xác nhận mua.
