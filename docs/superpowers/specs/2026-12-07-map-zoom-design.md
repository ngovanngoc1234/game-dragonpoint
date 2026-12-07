# Bỏ mở rộng map, zoom tự động theo từng map (client HD)

## Vì sao
Phần mở rộng map do server tự vẽ (MapExpander, nối thêm bên phải và phía dưới) trông vỡ: đảo bị cắt khối, mép lởm chởm,
vá mãi không hết. Người dùng muốn bỏ hẳn việc mở rộng, giữ map gốc. Trên màn HD thì client tự zoom cho map đẹp, và ảnh map,
nhân vật, vật phẩm phải nét.

## Mục tiêu
- Server không mở rộng map nào: mọi map đúng kích thước gốc, tọa độ NPC, quái, cổng giữ nguyên.
- Client HD chọn mức zoom thế giới riêng cho từng map (cách A, người dùng chọn):
  - Map lớn: thu nhỏ, thấy rộng như hiện nay (khoảng 1000 điểm logic ngang ở màn 1280x720).
  - Map nhỏ: chỉ thu nhỏ tới mức map vẫn phủ kín vùng chơi. **Không bao giờ lộ mép map.**
- Giao diện (thanh máu, nút, chat, menu) giữ cỡ hiện tại, không đổi theo zoom.

## Không làm
- Không mở rộng map kiểu mới (4 phía, dời tọa độ).
- Chưa cho người chơi tự chỉnh zoom (cách C). Có thể thêm sau, vẫn chặn không lộ mép.

## Các cách đã cân nhắc
- **A. Zoom tự động theo từng map** — được chọn. Map nhỏ được phóng to vừa màn, không lộ mép.
- B. Zoom cố định cho mọi map — map nhỏ lộ mép, phải vẽ viền trời hoặc nước. Loại.
- C. Người chơi tự chỉnh — để sau.

## Cách làm (đã chốt)
1. **Tắt mở rộng trên server:** thêm `-Dlongtinh.mapexpand=off` vào lệnh chạy server trong `tools/QuanLyServer.ps1` và
   `ChayServer.bat`. MapExpander đã đọc sẵn cờ này, không cần sửa code server. Khởi động lại server.
2. **Zoom theo map ở client HD** (sửa trong sandbox client_src, người dùng tự chép về):
   - Khi vào map, client biết kích thước map tính bằng điểm (số ô x 16).
   - Kích thước khung nhìn thế giới:
     `viewW = min(viewW_mặc_định, mapPxW)`, `viewH = viewW * tỉ_lệ_màn`; nếu `viewH > mapPxH` thì
     `viewH = mapPxH`, `viewW = viewH / tỉ_lệ_màn`.
   - Hệ số vẽ thế giới = độ rộng màn thật / viewW. Đây cũng là hệ số HdWorld dùng để chọn ảnh HD.
   - Camera giữ nguyên logic cũ (bám nhân vật, chặn trong map), chỉ đổi kích thước khung nhìn.
   - Dựa trên cơ chế sẵn có: `DCanvas.panFull` đã tạm đổi `Macro.SCREEN_WIDTH/HEIGHT` khi vẽ thế giới, có `PAN_LOCK`.
     Zoom theo map đổi kích thước dùng trong pha đó, phần UI vẫn vẽ ở kích thước cũ.
3. **Độ nét:** zoom map nhỏ làm hình to hơn nên thiếu ảnh HD sẽ lộ bệt. Phần này **là việc thứ hai, làm sau**:
   - Tạo thêm ảnh HD cho ô map, nhân vật (thân, tóc, trang bị), NPC, quái bằng pipeline `hdclient/tools/hd_assets.py` sẵn có.
   - Hiện có: vật phẩm ~780, ảnh nguyên map 283, ô 27, thân/tóc/trang bị/NPC/quái rất ít.

## Kiểm tra
- Vào map 417 (40x40) ở 1280x720: map phủ kín, không thấy trời ngoài mép khi đi tới 4 góc.
- Vào một map lớn: tầm nhìn như hiện nay.
- Đổi cỡ cửa sổ, F11: zoom tính lại, vẫn không lộ mép. Chạm hoặc nhấn để đi tới đúng ô đã chạm.
- Log server ghi đã tắt mở rộng; map 417 lại 40x40.

## Để người làm tự quyết
- Đổi zoom ngay khi chuyển map hay chuyển từ từ.
- Làm tròn hệ số (để ảnh HD có sẵn cho hệ số đó, như x1.5, x2).
