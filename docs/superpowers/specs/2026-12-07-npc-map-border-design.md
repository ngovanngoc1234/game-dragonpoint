# Thiết kế: khung trang trí quanh map NPC (map gốc nằm giữa)

## Mục đích
Ở các map NPC (thôn, thành, ví dụ map 125 Triều Nhật Vân Hải), phần mở rộng hiện dồn sang phải và xuống dưới. Phần này chỉ có nền trời, nhìn trống trơn, và nhân vật không đi vào được.
Người dùng muốn:
- Map gốc nằm giữa khung cảnh.
- Quanh map gốc, đều bốn phía, có các cụm vật thể độc lập để đỡ trống.

Người dùng đã chọn hướng B: chỉ làm khung trang trí phía client, không dời toạ độ.

## Mục tiêu
- Map NPC trở về đúng kích thước và toạ độ gốc phía server. NPC, cổng, nhiệm vụ, vị trí đã lưu giữ nguyên.
- Client vẽ một vành ảnh quanh map gốc, đều bốn phía. Vành gồm nền liền màu với rìa map, cộng các cụm vật thể độc lập (đảo nổi, đá, cây, mái đình…) lấy từ chính hình vẽ của map đó.
- Camera trượt được ra vành ở cả bốn phía, nên map gốc luôn ở giữa khung cảnh. Trên màn hình to hơn map, map gốc nằm chính giữa.
- Nhân vật chỉ đi trong map gốc, không đi vào vành.

## Không làm
- Không đổi toạ độ nào trên server, trong file XML nhiệm vụ hay trong cơ sở dữ liệu.
- Không đụng tới các map có quái. Chúng giữ cách mở rộng hiện tại.
- Không làm cho vành đi lại được.

## Phản mục tiêu
- NPC, cổng hoặc nhiệm vụ của map NPC lệch chỗ.
- Vành lộ đường nối, hoặc khác tông màu với rìa map gốc.
- Cụm vật thể đè lên phần map gốc, hoặc trông như đi tới được rồi không đi được, ví dụ một cây cầu nối vào.
- Camera giật hoặc lộ vùng đen ngoài ảnh.

## Hiện trạng (đã đọc code)
- Server: `MapExpander` mở rộng sang phải và xuống dưới 1/3. Muốn tắt cho từng map thì ghi `<id>=off` trong `server/conf/mapexpand.properties`.
- Client: `model/Map.java`
  - `getFullMapArt()` nạp `/mapfull/<id>.png` và bắt buộc ảnh đúng bằng `cột*16 x hàng*16`.
  - `draw()` vẽ ảnh tại `(-CAMERAX, -CAMERAY)`.
- Camera bị chặn trong khoảng `[0, kích thước map - màn hình]` ở các chỗ sau:
  - `Map.moveMap`, `moveMapRight`, `moveMapDown`, `setCameraTileXY`.
  - `Param.shtMapMaxWidth/Height`.
  - `base/Smooth.java`.

## Các hướng đã cân nhắc
- **A. Dời toạ độ thật trên server.** Phải dời NPC, cổng (kể cả cổng ở map khác trỏ vào), file nhiệm vụ, cơ sở dữ liệu và toạ độ viết cứng trong server đã biên dịch. Rủi ro hỏng trò chơi cao. Không chọn.
- **B. Khung trang trí phía client.** Server giữ map gốc. Client vẽ vành và nới giới hạn camera. **Người dùng đã chọn.**

## Thiết kế
1. **Danh sách map NPC.** Map NPC là map có NPC cố định và không có quái thường trong dữ liệu gốc. Builder lập danh sách từ dữ liệu, rồi người dùng duyệt danh sách trước khi áp dụng.
2. **Server.** Thêm `<id>=off` cho các map trong danh sách. Phải kiểm tra trước: nhân vật nào đang lưu vị trí nằm ngoài map gốc ở các map này thì chuyển về điểm sinh (`bornX/bornY`).
3. **Ảnh vành.** Mỗi map có một file `mapfull/<id>.png` cỡ `(W+2B)*16 x (H+2B)*16`, với map gốc nằm giữa, giữ nguyên từng pixel.
   - Nền: sinh từ màu và vân của rìa map gốc. Map trên mây thì ra trời và mây.
   - Cụm vật thể: ghép từ hình trang trí và vật thể của chính map đó. Các cụm đặt rời nhau, không chạm mép map gốc. Mỗi map có seed riêng để chạy lại ra đúng ảnh cũ.
   - Ảnh gốc của các map NPC lấy từ bản dump `*_goc.png`, hoặc từ phần gốc của ảnh hiện có.
4. **Độ rộng vành `B` (ô) mỗi phía.** Chọn bằng `max(ceil(W/6), số ô để map + vành phủ kín màn hình 1280x720)`.
   - Bề ngang và bề dọc tính riêng: `Bx` theo `W` và chiều 1280, `By` theo `H` và chiều 720.
   - Ghi vào `mapfull/ids.txt` dạng `id:Bx,By`. Id không có `:` thì `B = 0`, giữ hành vi cũ.
5. **Client.**
   - `getFullMapArt` nhận ảnh đúng cỡ `(W+2Bx)*16 x (H+2By)*16`.
   - Ảnh được vẽ tại `(-CAMERAX - Bx*16, -CAMERAY - By*16)`.
   - Camera được chặn trong khoảng `[-Bx*16, W*16 - màn hình + Bx*16]` theo chiều ngang, chiều dọc tương tự. Sửa đồng bộ ở mọi chỗ chặn kể trên.
   - Lưới ô, va chạm và toạ độ nhân vật không đổi.
6. **Kiểm chứng.**
   - (a) Phần giữa ảnh vành khớp từng pixel với map gốc.
   - (b) Bot `MapCheck` xác nhận server gửi kích thước gốc cho các map NPC.
   - (c) Vào game ở map 125 và vài map NPC khác: map gốc nằm giữa, camera trượt ra vành cả bốn phía không lộ vùng đen, NPC và cổng đúng chỗ, không đi vào được vành.
   - (d) Kiểm tra một map có quái không bị ảnh hưởng.

## Quyết định của tôi (người dùng xem lại)
- Định nghĩa "map NPC" như trên. Danh sách cụ thể sẽ gửi người dùng duyệt.
- Công thức độ rộng vành, và mốc màn hình 1280x720.
- Cụm vật thể ghép từ hình của chính map đó, không dùng SD inpaint.
- Cách ghi độ rộng vành trong `ids.txt`.

## Để builder quyết
Cách sinh nền, số cụm và kích thước cụm, cách đọc dữ liệu quái và NPC từ file `.map`, chi tiết sửa camera trong `Smooth.java`.
