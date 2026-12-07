# Client HD trên máy tính — Kế hoạch thực hiện

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Ứng dụng Windows `LongTinh HD` chạy nguyên code `source/client_src` trên libGDX, vẽ mọi thứ ở độ phân giải thật bằng ảnh HD và phông chữ vector.

**Architecture:**
- Kho ảnh HD được sinh bằng Python và Real-ESRGAN, tra theo hash nội dung ảnh gốc.
- Lớp nền `javax.microedition.*` viết trên libGDX. Luồng game ghi các lệnh vẽ thành danh sách, luồng đồ hoạ phát lại danh sách đó ở `scale = cao cửa sổ / cao logic`.
- Gradle gồm các phần `platform` (lớp nền), `core` (nguồn client) và `desktop` (LWJGL3).

**Tech Stack:**
- Java 17 bytecode, JDK 26.
- libGDX 1.13.x: gdx, gdx-backend-lwjgl3, gdx-freetype.
- JUnit 5.
- Python 3.12 venv (`map_expand/venv`) với torch CUDA, Real-ESRGAN `RealESRGAN_x4plus_anime_6B`.

**Spec:** `docs/superpowers/specs/2026-12-07-hd-desktop-client-design.md`

## Global Constraints
- Dự án nằm ở `D:\game-dragonpoint\hdclient\`. Không ghi vào `source\`. Nếu buộc phải sửa code client thì làm bản sao trong `hdclient/core/patch/` và lập danh sách cho người dùng.
- Không sửa server hay giao thức. Kích thước logic tối thiểu 1000x560, giữ tỉ lệ cửa sổ, chỉ tăng độ nét.
- Chạy với `LT-HD: off` và `LT-Scale: 1` (tắt HdWorld/ScreenScaler cũ).
- Ảnh HD có hai hệ số, x2 và x3. Ảnh HD thu về x1 phải đạt PSNR ≥ 28 dB so với ảnh gốc. Không đạt thì dùng Scale3x/xBR thay.
- Đạt ≥ 30 khung hình/giây ở 1920x1080.
- Phông: Be Vietnam Pro (OFL).

## Review Focus
1. Ảnh có kênh trong suốt (sprite, icon): mép bản HD không có viền đen hay viền nền. Task 1 test `test_alpha_edges_clean`.
2. `drawRegion` cắt một khung trong sprite sheet kèm phép lật/xoay: bản HD phải ra đúng khung đó. Task 2 test `drawRegionHdRectTransforms`.
3. Ảnh được tạo trong game (`createImage(w,h)`, `createRGBImage`, `PngImage`) không có trong kho HD: phải vẽ x1 phóng mượt, không lỗi. Task 2 test `unknownImageFallsBackToX1`.
4. Chữ tiếng Việt có dấu chồng (ví dụ "Ở", "ỗ"): đo bề rộng ổn định và không bị cắt dấu. Task 2 test `vietnameseWidthStable`.
5. Kéo cửa sổ đổi cỡ trong lúc chơi: kích thước logic giữ nguyên quy tắc, không méo hình. Task 4 kiểm tra bằng tay (chụp màn hình ở 1280x720 và 1920x1080).

---

### Task 1: Kho ảnh HD

**Files:**
- Create:
  - `hdclient/tools/hd_assets.py`
  - `hdclient/tools/test_hd_assets.py`
  - `hdclient/assets-hd/` (đầu ra: `x2/<hash>.png`, `x3/<hash>.png`, `index.tsv`, `report.tsv`, `sheets/`)

**Interfaces:**
- Produces:
  - `index.tsv`, mỗi dòng: `sha1\tđường_dẫn_trong_jar\tw\th\tnguồn` (nguồn ∈ `client_hd`, `esrgan`, `algo`).
  - File `assets-hd/x{2,3}/<sha1>.png`.
  - Các hàm `upscale(img_rgba: ndarray, factor:int) -> ndarray` và `psnr_back(orig, hd, factor) -> float`.

- [ ] **Step 1: Tải mô hình.**
  - Tải `RealESRGAN_x4plus_anime_6B.pth` từ release v0.2.2.4 của `xinntao/Real-ESRGAN` về `map_expand/models/`.
  - Cài `basicsr`/`realesrgan` vào venv. Nếu xung đột phiên bản thì tự viết lại kiến trúc RRDBNet 6 khối, khoảng 60 dòng.
- [ ] **Step 2: Viết các test.**
  - `test_upscale_size`: ảnh 10x7 qua `upscale(.., 3)` ra cỡ 30x21.
  - `test_psnr_back_high`: ảnh khối màu phẳng có `psnr_back ≥ 35`.
  - `test_alpha_edges_clean`: hình tròn đỏ trên nền trong suốt. Mọi điểm alpha < 16 trong bản HD bằng 0, và điểm có alpha > 0 không tối hơn 50% màu đỏ gốc.
- [ ] **Step 3:** Chạy `venv/Scripts/python -m pytest hdclient/tools -q`. Kết quả đúng: FAIL.
- [ ] **Step 4: Viết `hd_assets.py`.**
  - Đọc mọi `*.png` trong `client/LongTinh_DangNhap.jar`, trừ `hd/`, `hd2/` và `hd15/`.
  - Ảnh có sẵn trong `client_hd`/`client_hd2` thì dùng lại, ghi nguồn `client_hd`.
  - Ảnh còn lại: RGB qua ESRGAN x4 (cắt mảnh 256 điểm, chồng lấn 16), rồi Lanczos về x3/x2. Kênh alpha phóng bicubic, sau đó xoá điểm alpha < 16, và tô lại màu ở mép từ điểm đặc gần nhất.
  - Ảnh có PSNR < 28 thì thay bằng Scale3x/Scale2x, ghi nguồn `algo`.
- [ ] **Step 5:** Chạy test cho tới khi PASS. Chạy toàn bộ kho.

  ```
  venv/Scripts/python hdclient/tools/hd_assets.py --jar client/LongTinh_DangNhap.jar --out hdclient/assets-hd
  ```

  Kết quả đúng: `report.tsv` liệt kê đủ mọi ảnh, có số lượng theo nguồn, và không có lỗi.
- [ ] **Step 6:** Ghép ảnh so sánh gốc/HD cho các nhóm `mapfull`, `ui`, `prop`, `npc`, gửi người dùng xem. Commit phần `tools/`. Không commit `assets-hd` vì quá nặng, thêm vào `.gitignore`.

### Task 2: Lớp nền vẽ (Image, Graphics, Font)

**Files:**
- Create:
  - `hdclient/settings.gradle`, `hdclient/build.gradle`, `hdclient/gradlew*`
  - `hdclient/platform/src/main/java/javax/microedition/lcdui/{Graphics,Image,Font}.java`
  - `hdclient/platform/src/main/java/lt/hd/{HdIndex,DrawList,Renderer,Metrics}.java`
- Test: `hdclient/platform/src/test/java/lt/hd/*Test.java`

**Interfaces:**
- Consumes: `assets-hd/index.tsv` và các file `x2`/`x3` từ Task 1.
- Produces:
  - `HdIndex.load(Path dir)`
  - `HdIndex.lookup(byte[] png) -> HdEntry{int factor2Path, factor3Path}`
  - `Image` giữ `int[] argb1x` cùng `HdEntry hd` (có thể null).
  - `Graphics` ghi lệnh vào `DrawList`. `DrawList` gồm các lệnh `Img`, `Region`, `Rect`, `Line`, `Text`, `Clip`, `Translate`, `Tri`, `Arc`, `RGB`.
  - `Renderer.play(DrawList, float scale, SpriteBatch, ShapeRenderer)`
  - `Metrics.chooseLogical(int winW, int winH) -> int[]{lw, lh}`
  - `Metrics.pickFactor(float scale) -> 1|2|3`

- [ ] **Step 1: Viết các test JUnit.**
  - `Metrics.chooseLogical(1920,1080)` ra `{1000,562}` (khung tối thiểu 1000x560 nở theo tỉ lệ 16:9, `lh = round(1000*1080/1920) = 562`).
  - `chooseLogical(1280,720)` ra `{1000,562}`. `chooseLogical(800,600)` ra `{1000,750}`.
  - `pickFactor(1.92f)` ra 2, `pickFactor(2.6f)` ra 3, `pickFactor(1.2f)` ra 1.
  - `drawRegionHdRectTransforms`: `drawRegion(img, sx=8, sy=0, w=8, h=15, TRANS_MIRROR, x, y, anchor 20)` với bản HD x3 ghi lệnh `Region` có vùng nguồn `(24,0,24,45)`, cờ lật ngang, đích `(x,y,8,15)` theo đơn vị logic.
  - `unknownImageFallsBackToX1`: `Image.createRGBImage` có `hd == null`, và lệnh ghi ra trỏ vào bản x1.
  - `vietnameseWidthStable`: `Font.stringWidth("Ở ỗ Đăng nhập")` gọi hai lần ra cùng số. Kết quả > 0 và ≤ 1,4 lần bề rộng do AWT đo ở cùng cỡ chữ.
  - Ngữ nghĩa Graphics: `translate`, `setClip`/`clipRect` lồng nhau, `getTranslateX`. Đối chiếu với `midp-awt-preview.jar` trên 6 trường hợp.
- [ ] **Step 2:** Chạy `gradlew :platform:test`. Kết quả đúng: FAIL.
- [ ] **Step 3: Viết các lớp trên.**
  - Bề mặt API (chữ ký các hàm) lấy y hệt `source/tools/midp_stubs_src`, để `client_src` biên dịch nguyên.
  - `Font` dùng FreeType với `Be Vietnam Pro`. Cỡ logic SMALL/MEDIUM/LARGE lần lượt 12/14/17 đơn vị.
- [ ] **Step 4:** Chạy test cho tới khi PASS. Commit.

### Task 3: Phần còn lại của MIDP và vòng chạy

**Files:**
- Create:
  - `hdclient/platform/src/main/java/javax/microedition/lcdui/{Canvas,Display,Displayable,Form,TextField,ChoiceGroup,Command,CommandListener,Ticker,...}.java`
  - `rms/*`, `io/*`, `midlet/*` (danh sách lấy từ stub)
  - `hdclient/platform/src/main/java/lt/hd/{Host,Keys,TextInputOverlay}.java`
- Test: `RecordStoreTest`, `KeysTest`, `CanvasLoopTest`

**Interfaces:**
- Consumes: `Graphics`/`DrawList` từ Task 2.
- Produces:
  - `Host.start(Class<? extends MIDlet>, Map<String,String> appProps)`: chạy MIDlet trên luồng riêng.
  - `Canvas.repaint()`/`serviceRepaints()` ghi một `DrawList` mới và đổi chỗ có khoá.
  - `Keys.fromGdx(int gdxKey) -> int midpCode`, theo đúng mã mà MicroEmulator gửi: phím mũi tên, `-6`/`-7` là phím mềm, `-5` là OK, phím số `48..57`.

- [ ] **Step 1: Viết các test.**
  - `RecordStoreTest`: mở, `addRecord`, `getRecord`, đóng, mở lại thì dữ liệu còn. Thư mục tạm.
  - `KeysTest`: Left→-3, Right→-4, Up→-1, Down→-2, Enter→-5, F1→-6, F2→-7.
  - `CanvasLoopTest`: canvas giả vẽ `fillRect` 3 lần qua `repaint`+`serviceRepaints`. `Host.lastList()` có đúng 1 lệnh `Rect` của lần cuối.
- [ ] **Step 2:** Chạy `gradlew :platform:test`. Kết quả đúng: FAIL. Viết code. Chạy lại cho tới khi PASS. Commit.

### Task 4: Ứng dụng desktop, chơi thật

**Files:**
- Create:
  - `hdclient/core/build.gradle`: srcDir `../../source/client_src`, cộng `core/patch` nếu có.
  - `hdclient/desktop/src/main/java/lt/hd/DesktopLauncher.java`
  - `hdclient/LongTinhHD.bat`

**Interfaces:**
- Consumes: `Host.start` (Task 3), `HdIndex` (Task 2), tài nguyên x1 từ jar client (classpath).
- Produces: ứng dụng chạy được. Thuộc tính app lấy từ manifest jar, có ghi đè `LT-HD=off` và `LT-Scale=1`.

- [ ] **Step 1:** `gradlew :desktop:run` mở cửa sổ 1280x720 và hiện màn đăng nhập mới. Chụp màn hình vào `hdclient/shots/`.
- [ ] **Step 2: Chơi thật.**
  - Đăng nhập `tester1` vào server local, vào game.
  - Đi tới map 125, 3, 58. Mở túi, cửa hàng, nhận nhiệm vụ.
  - Chụp màn hình ở 1920x1080 và 1280x720.
- [ ] **Step 3:** Ghi FPS vào nhật ký ở 1920x1080. Kết quả đúng: ≥ 30.
- [ ] **Step 4:** Gửi ảnh cho người dùng, cùng hướng dẫn chạy `LongTinhHD.bat`. Commit.
