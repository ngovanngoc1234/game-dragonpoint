# Icon trong danh sách + kiểm tra và đóng gói client HD — kế hoạch

> **For agentic workers:** REQUIRED SUB-SKILL: superpowers:executing-plans (người dùng chọn làm ngay trong phiên). Steps dùng `- [ ]`.

**Goal:** icon vật phẩm trong danh sách/ô nhỏ to hơn ở client HD; kiểm tra toàn bộ luồng HD; đóng gói thư mục chạy được.

**Architecture:** thêm biến thể `hdIcon(img,x,y,s,fill)` ở lớp nền Java2D; client gọi qua `HdWorld.drawIconFill` (dấu `/*HD-ICONF*/` được `build.sh` thay). Bản J2ME vẽ như cũ.

**Tech Stack:** Java 17+ (Java2D), sh build, Python (công cụ ảnh).

**Spec:** `docs/superpowers/specs/2026-12-07-hd-icons-and-release-design.md`

## Global Constraints
- Không đổi chiều cao dòng, bố cục; chữ giữ nguyên vị trí.
- Icon không có bản HD → vẽ kiểu cũ.
- Sửa mã client trong sandbox `C:\Users\Admin\Documents\map_expand\sandbox\client\client_src` (thư mục `source\` không ghi được).
- Không push.

## Review Focus
- Icon to hơn đè lên chữ ở dòng (chữ bắt đầu ở `_x+20`): ô inline tối đa 20 điểm, căn trái tại `_x`.
- Neo phải (`_modi==24`, vd dấu hoàn thành nhiệm vụ): ô đặt tại `_x - s`.
- Icon rộng > 20 (ảnh không phải icon vật phẩm): vẽ kiểu cũ.
- Bản J2ME (không có `hdIcon`): `HdWorld.drawIconFill` vẽ ảnh gốc căn giữa ô — giống trước.
- Ảnh HD đang nạp dở: `hdIcon` trả false → vẽ kiểu cũ, không giật.

---

### Task 1: Icon to hơn trong danh sách và ô nhỏ

**Files:**
- Modify: `hdclient/runtime/src/javax/microedition/lcdui/Graphics.java` (thêm `boolean hdIcon(Image i,int x,int y,int s,double fill)`; bản 4 tham số gọi nó với `ICON_FILL`)
- Modify: `hdclient/build.sh` (sed `/*HD-ICONF*/` → `if (g.hdIcon(icon, x, y, s, fillPct / 100.0)) return;`)
- Modify (sandbox): `base/HdWorld.java` thêm `static void drawIconFill(Graphics g, Image icon, int x, int y, int s, int fillPct)`
- Modify (sandbox): `face/GameUI.drawOptionImage` — icon ≤20 rộng, neo 20/24 → `drawIconFill(g,img, x0, _y, min(FONTHEIGHT,20), 100)`
- Modify (sandbox): `face/MenuUI.java` — sách kỹ năng 10378 (ô h-6, 80%), lưới giao dịch 3737/3769/3795 (ô 22, 90%), ô thú cưng 9961 (ô 20, 90%), danh sách nguyên liệu 1265 (inline 100%)

- [ ] Build: `CLIENT_SRC=<sandbox> sh hdclient/build.sh` → "xong", không có dòng `error`, không có CẢNH BÁO.
- [ ] Vào game (macro đăng nhập), mở cửa hàng/NPC có danh sách vật phẩm, túi tab Thuốc; chụp ảnh → icon dòng cao ≈ dòng chữ, không đè chữ.
- [ ] Commit `hdclient/` (sandbox file người dùng tự chép).

### Task 2: Kiểm tra toàn bộ luồng HD
- [ ] Đi map 125, 3, 58; mua/bán ở cửa hàng; nhận/trả nhiệm vụ; đổi cỡ cửa sổ (`size`), F11. Mỗi bước `shot` + `info`.
- [ ] Lỗi gặp → sửa (systematic-debugging), lặp lại bước đó. Expected: 0 exception trong log, paint max < 100ms sau khi nạp xong.

### Task 3: Đóng gói + thu nhỏ kho ảnh
- [ ] `hdclient/package.sh`: tạo `hdclient/dist/LongTinhHD/` gồm `LongTinhHD.jar` (runtime + client + tài nguyên jar game), `fonts/`, `assets-hd/`, `LongTinhHD.bat` (Java 17+, báo lỗi nếu thiếu Java).
- [ ] `hd_assets.py --jpeg`: ảnh ≥ 256x256 không có điểm trong suốt → `.jpg` q92 (bỏ `.png`), `Hd` đọc `.png` rồi `.jpg`.
- [ ] Ảnh so sánh PNG vs JPEG (cắt 100%) gửi người dùng duyệt; chưa duyệt thì gói dùng PNG.
- [ ] Chạy thử từ thư mục dist (không dùng build/) → vào được game.
