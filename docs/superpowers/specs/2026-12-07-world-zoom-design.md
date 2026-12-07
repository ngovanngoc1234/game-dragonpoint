# Phóng riêng cảnh map (giao diện giữ nguyên cỡ) — client HD

## Vì sao
Server không mở rộng map nữa. Map hẹp hơn màn (vd Đỉnh Bích 50 ô, Nguyệt Quán 40 ô; màn nhìn ~62x35 ô) để lộ vùng đen
ngoài mép. Phóng cả màn thì chữ/nút to (người dùng chê). Cần: cảnh map kín màn, giao diện giữ cỡ.

## Mục tiêu / không làm
- Map hẹp hơn màn: cảnh phóng hệ số k = max(rộng màn / rộng map, cao màn / cao map), giới hạn 1..2. Map đủ rộng: k = 1, như cũ.
- Giao diện (HUD, chat, menu, nút) giữ cỡ hiện tại.
- Chấp nhận: tên và thanh máu trên đầu nhân vật to theo cảnh. Map rất nhỏ (k chạm 2) còn viền đen.
- Không làm: không mở rộng map, không đổi zoom của map lớn.

## Cách (A, người dùng chọn)
- Runtime HD (`hdclient/runtime`): `Hd` giữ kích thước map và tính `worldZoom`; `Graphics.worldZoom(on)` nhân thêm k khi vẽ cảnh.
- Client (sandbox client_src), gọi runtime qua reflection để bản J2ME vẫn build được:
  - Khi vào map báo kích thước map (`Map.setMapInfo`, trước `reSetMap`).
  - `reSetMap`: khung nhìn camera = kích thước màn / k.
  - Pha vẽ cảnh (`GameUI.drawMain`, `paintWorldBackdrop`): giữ `DCanvas.PAN_LOCK`, tạm đặt `Macro.SCREEN_WIDTH/HEIGHT/GAME_HEIGHT`
    = kích thước / k, bật zoom Graphics; xong trả lại.
  - Chạm để đi (`DCanvas` ~511): chia tọa độ chạm cho k trước khi đổi ra ô.
- Các B (vẽ ảnh rồi kéo to: mờ) và C (sửa ~70 chỗ: tốn, dễ sót) bị loại.

## Kiểm tra
- Đỉnh Bích (50 ô), Nguyệt Quán (40 ô): kín màn, HUD đúng cỡ, chạm đi đúng ô, đi tới mép không lộ đen.
- Map lớn: như cũ. Mở menu, cửa hàng, đổi cỡ cửa sổ/F11: không vỡ bố cục.
