# Khung trang trí quanh map NPC — Kế hoạch thực hiện

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Map NPC trở về kích thước gốc ở phía server. Client vẽ thêm một vành ảnh trang trí đều bốn phía, map gốc nằm giữa, camera trượt được ra vành.

**Architecture:**
- Server: `MapExpander` ghi bảng loại map (số NPC và số quái). Các map NPC được đặt `=off`.
- Ảnh: Python sinh `mapfull/<id>.png` có vành và ghi độ rộng vành vào `ids.txt` (`id:Bx,By`).
- Client: lớp `model/MapBorder` (hàm thuần, kiểm thử được) giữ độ rộng vành và tính giới hạn camera. `Map.java` dùng lớp này khi vẽ ảnh, chặn camera và đổi điểm chạm sang ô.

**Tech Stack:**
- Java 8 (J2ME client, biên dịch với `midp_stubs_src`).
- Java server ext (`longtinh-ext.jar`).
- Python 3 (numpy, opencv) dùng lại `map_expand/quilt2.py`.

**Spec:** `docs/superpowers/specs/2026-12-07-npc-map-border-design.md`

## Global Constraints
- `D:\game-dragonpoint\source\` chỉ đọc được với Claude. Mọi sửa code đều làm trong bản sao:
  - Client: `C:\Users\Admin\Documents\map_expand\sandbox\client\client_src`. Biên dịch theo cách ghi trong Task 3.
  - Server: `C:\Users\Admin\Documents\map_expand\sandbox\src_ext`.
  - Khi xong, người dùng tự chép vào `source\`.
- Không đổi toạ độ nào trên server, trong XML nhiệm vụ hay trong cơ sở dữ liệu. Ngoại lệ duy nhất: nhân vật đang đứng ngoài map gốc được đưa về `bornX/bornY`.
- Map có quái giữ nguyên cách mở rộng hiện tại (không có `:` trong `ids.txt` thì `B = 0`, hành vi cũ).
- Phần giữa ảnh vành phải khớp từng pixel với phần gốc `W*16 x H*16` của ảnh mapfull hiện tại.
- Độ rộng vành tính theo ô 16px:
  - `Bx = max(ceil(W/6), ceil((80 - W) / 2))`
  - `By = max(ceil(H/6), ceil((45 - H) / 2))`
  - 80 x 45 ô tương ứng màn hình 1280x720.
- Cụm vật thể chỉ ghép từ hình của chính map đó. Không chạm vùng cách mép map gốc dưới 1 ô. Seed riêng mỗi map (`seed = id`).
- Map NPC là map có số NPC ≥ 1 và số quái = 0 trong dữ liệu gốc (trước khi `MapExpander` thêm quái).

## Review Focus
1. Chạm (touch) vào vùng vành: toạ độ ô âm. Người dùng mong không có gì xảy ra, nhân vật không đi ra mép. Kiểm thử ở Task 3 (`tileFromScreen` trả -1).
2. Màn hình to hơn cả map cộng vành: camera phải đứng giữa, không rung. Kiểm thử ở Task 3 (`clamp` khi `hi < lo`).
3. Lần đầu vào map khi nhân vật đứng sát mép: `setCameraTileXY` cho thấy vành, không lộ vùng đen. Kiểm thử ở Task 3, khoảng giới hạn dùng chung `MapBorder.clamp`.
4. Vật nổi (building float) ở mép phải và mép dưới: điều kiện bỏ qua vật theo `mapArt.getWidth()` sai khi ảnh có vành. Task 3 đổi sang so với kích thước map.
5. Nhân vật lưu vị trí ở vùng mở rộng cũ của map NPC: khi vào sẽ nằm ngoài map. Task 4 có câu SQL và bước kiểm tra lại.

---

### Task 1: Bảng loại map và danh sách map NPC

**Files:**
- Modify: `sandbox/src_ext/longtinh/ext/MapExpander.java`. Trong `expandModel(MapModelData md)`, trước khi gọi `injectModelMonsters`, ghi một dòng cho map đó.
- Create: `map_expand/npcborder/npc_list.py`
- Test: `map_expand/npcborder/test_npc_list.py`

**Interfaces:**
- Produces:
  - File `server/conf/mapexpand-types.tsv`, mỗi dòng: `id\tname\tW\tH\tnpc\tmonster`. Đếm `notPlayerObjectList` theo ký tự đầu của `modelID` (`n` là NPC, `m` là quái). Ghi lại toàn bộ file ở mỗi lần khởi động.
  - `npc_list.load(path) -> list[dict]` và `npc_list.npc_maps(rows) -> list[int]`.
  - File `map_expand/npcborder/npc_maps.txt` (mỗi dòng `id<TAB>tên<TAB>WxH`), dùng để người dùng duyệt.

- [ ] **Step 1: Viết test** `test_npc_maps_rule`:

```python
rows=[{'id':125,'npc':6,'monster':0},{'id':3,'npc':2,'monster':14},{'id':7,'npc':0,'monster':0}]
assert npc_maps(rows)==[125]
```

- [ ] **Step 2:** Chạy `python -m pytest npcborder/test_npc_list.py -q`. Kết quả đúng: FAIL vì chưa có `npc_list`.
- [ ] **Step 3:** Viết `npc_list.py`: `load` đọc file tsv, `npc_maps` lọc `npc>=1 and monster==0` rồi sắp xếp. Thêm phần ghi tsv vào `MapExpander`, build ra `sandbox/longtinh-ext.v4.jar`. Lệnh build giống bản v3, kết quả phải chứa `MapExpander.class` mới.
- [ ] **Step 4:** Chạy lại test cho tới khi PASS.
- [ ] **Step 5: Đổi jar trên server.**
  - Dừng server: `QuanLyServer -Action Stop`.
  - Chép v4 thành `server/lib/longtinh-ext.jar`, giữ bản cũ trong `server/lib_backup/<thời điểm>/`.
  - Khởi động server: `-Action Start`.
  - Kiểm tra `mapexpand-types.tsv` có 283 dòng và map 125 có `monster=0`.
- [ ] **Step 6:** Chạy `python npcborder/npc_list.py` để ra `npc_maps.txt`, rồi gửi danh sách cho người dùng duyệt. **Dừng ở đây cho tới khi người dùng đồng ý danh sách.**
- [ ] **Step 7:** Commit `npc_maps.txt` và mã Python vào `map_expand` (nếu có git), hoặc ghi lại trong báo cáo.

### Task 2: Sinh ảnh vành

**Files:**
- Create: `map_expand/npcborder/border.py`
- Test: `map_expand/npcborder/test_border.py`

**Interfaces:**
- Consumes:
  - `npc_maps.txt` (Task 1).
  - `quilt2.analyze(src)` và `quilt2.sprites(src, F, maxdim)`.
  - Ảnh gốc: phần `[0:H*16, 0:W*16]` của `D:/game-dragonpoint/client_mapmorong/<id>.png`.
- Produces:
  - `border_size(W:int, H:int) -> (Bx:int, By:int)`
  - `make_border(orig: ndarray[H*16, W*16, 3], seed:int) -> (img: ndarray, Bx:int, By:int)`
  - Đầu ra `npcborder/out/<id>.png`, `npcborder/out/borders.txt` (dòng `id:Bx,By`) và ảnh duyệt `npcborder/out/sheet_*.png`.

- [ ] **Step 1: Viết các test**
  - `test_border_size`:
    ```python
    assert border_size(40,40)==(20,7)
    assert border_size(60,60)==(10,10)
    ```
  - `test_center_pixel_exact`: ảnh ngẫu nhiên 160x160 (10x10 ô), seed 1. Kiểm tra `img[By*16:By*16+160, Bx*16:Bx*16+160]` bằng đúng `orig`, và `img.shape == ((10+2*By)*16, (10+2*Bx)*16, 3)`.
  - `test_deterministic`: cùng seed thì `make_border` cho hai ảnh bằng nhau.
  - `test_clusters_keep_off_original`: so với nền khi không có cụm, không có pixel nào khác trong dải 16px quanh vùng gốc.
- [ ] **Step 2:** Chạy `python -m pytest npcborder/test_border.py -q`. Kết quả đúng: FAIL.
- [ ] **Step 3: Viết `border.py`.**
  - Nền vành: đóng khung bằng màu và vân của dải 32px sát mép ảnh gốc. Map trên mây có hơn 60% điểm là màu trời (135,206,235) ±25 thì tô trời và thêm mây mờ lấy từ chính ảnh.
  - Cụm vật thể: lấy các thành phần tiền cảnh của ảnh gốc có cạnh lớn nhất từ 24 đến 160px bằng `sprites(..., maxdim=160)`. Ghép 2–5 sprite quanh một tâm.
  - Số cụm: khoảng 1 cụm trên 900 ô của vành.
  - Rải bằng `numpy.random.default_rng(seed)`, các cụm cách nhau ít nhất 2 ô.
  - Cuối cùng dán lại ảnh gốc vào giữa.
- [ ] **Step 4:** Chạy test cho tới khi PASS.
- [ ] **Step 5:** Chạy cho mọi map trong `npc_maps.txt`. Ghép ảnh duyệt 3x3 thu nhỏ và gửi người dùng xem (map 125 phải có trong đó).
- [ ] **Step 6:** Lưu `out/` cùng mã nguồn.

### Task 3: Client vẽ vành và nới camera

**Files:**
- Create: `sandbox/client/client_src/model/MapBorder.java`
- Modify `sandbox/client/client_src/model/Map.java`:
  - `hasFullMapArt` (đọc `id:Bx,By`)
  - `getFullMapArt` (kích thước có vành)
  - `draw` (vị trí vẽ)
  - `drawMapFloat` (điều kiện bỏ vật nổi)
  - `moveMap`, `moveMapRight`, `moveMapDown`, `setCameraTileXY` (dùng `MapBorder.clamp`)
  - dòng ~172 (`shtMapMaxWidth/Height`)
- Modify: `sandbox/client/client_src/base/DCanvas.java:477` (đổi điểm chạm sang ô, dùng `MapBorder.tileFromScreen`).
- Test: `sandbox/client/test/MapBorderTest.java`, chạy bằng `java` thuần, có `main` và `assert`, chạy với `-ea`.

**Interfaces:**
- Consumes: định dạng `ids.txt` dòng `id` hoặc `id:Bx,By` (Task 2).
- Produces:
  - `MapBorder.parse(String idsText, int mapId) -> int[] {Bx, By}`. Trả `{0,0}` khi không có vành, `null` khi không có ảnh.
  - `MapBorder.clamp(int cam, int mapPx, int viewPx, int borderPx) -> int`:
    - `lo = -borderPx`, `hi = mapPx + borderPx - viewPx`
    - nếu `hi < lo` thì trả `(lo + hi) / 2`, ngược lại kẹp `cam` vào `[lo, hi]`.
  - `MapBorder.tileFromScreen(int screen, int cam, int tiles) -> int`: trả -1 khi `screen + cam < 0` hoặc khi ô `>= tiles`.
  - Hai trường tĩnh `MapBorder.bx` và `MapBorder.by` (pixel) của map hiện tại, đặt khi nạp ảnh.

- [ ] **Step 1: Viết `MapBorderTest`**:

```java
assert MapBorder.clamp(-500, 640, 1080, 320) == -320;
assert MapBorder.clamp(5000, 640, 1080, 320) == -120;
assert MapBorder.clamp(0, 640, 1400, 320) == -380;   // hi<lo -> giua
assert MapBorder.clamp(100, 960, 680, 0) == 100;      // map khong vanh: nhu cu
assert MapBorder.tileFromScreen(10, -320, 40) == -1;
assert MapBorder.tileFromScreen(330, -320, 40) == 0;
assert java.util.Arrays.equals(MapBorder.parse("10\n125:10,10\n", 125), new int[]{10,10});
assert java.util.Arrays.equals(MapBorder.parse("10\n125:10,10\n", 10), new int[]{0,0});
assert MapBorder.parse("10\n", 7) == null;
```

- [ ] **Step 2:** Biên dịch và chạy test.

  ```
  javac -cp stubs -d cls @c.args test/MapBorderTest.java
  java -ea -cp "cls;stubs" MapBorderTest
  ```

  Kết quả đúng: lỗi biên dịch vì chưa có `MapBorder`.
- [ ] **Step 3: Viết `MapBorder` và sửa `Map.java`, `DCanvas.java`.**
  - Ảnh được vẽ tại `(-CAMERAX - bx, -CAMERAY - by)`.
  - Mọi chỗ đang chặn camera trong `[0, map - màn hình]` đổi sang `MapBorder.clamp`.
  - `drawMapFloat` bỏ qua vật khi `tileX < cột && tileY < hàng` và có ảnh, không so với `mapArt.getWidth()` nữa.
  - Map không có vành (`B = 0`) phải ra kết quả y hệt trước.
- [ ] **Step 4:** Chạy test cho tới khi in `OK`. Biên dịch toàn bộ client không lỗi.
- [ ] **Step 5:** Mở rộng `prev/LoginPreview` thành `prev/MapPreview`, vẽ map 125 với camera ở bốn góc và ở giữa. Xuất PNG, kiểm tra bằng mắt: không có vùng đen, map gốc nằm giữa vành.

### Task 4: Áp dụng phía server và dữ liệu nhân vật

**Files:**
- Modify: `server/conf/mapexpand.properties`. Thêm `<id>=off` cho mỗi map trong `npc_maps.txt`, nhóm dưới chú thích `# map NPC: khung trang tri phia client`.
- Create: `map_expand/npcborder/fix_positions.sql`

**Interfaces:**
- Consumes: `npc_maps.txt` (cột `id`, `WxH`), `bornX/bornY` của từng map.

- [ ] **Step 1:** Sinh `fix_positions.sql`. Với mỗi map NPC: `UPDATE <bảng vị trí nhân vật> SET x=bornX, y=bornY WHERE map_id=<id> AND (x>=W OR y>=H);`. Tên bảng và cột lấy từ câu update vị trí trong `hc/maptest.sh`.
- [ ] **Step 2:** Lấy `bornX/bornY` từ `mapexpand-types.tsv`: thêm hai cột này vào Task 1 nếu còn thiếu, ghi vào sau cột `monster`.
- [ ] **Step 3: Áp dụng.**
  - Dừng server.
  - Sao lưu bằng `tools\SaoLuuDuLieu.ps1`.
  - Chạy SQL và sửa properties.
  - Khởi động server.
- [ ] **Step 4:** Chạy `hc/MapCheck` cho map 125 và hai map NPC khác. Kết quả đúng: `col row` bằng `W H` gốc. Chạy thêm cho map 3 (có quái): kích thước mở rộng giữ như trước.

### Task 5: Đóng gói client và kiểm tra trong game

**Files:**
- Create:
  - `D:/game-dragonpoint/client/LongTinh_MapNPC.jar` + `.jad`
  - `D:/game-dragonpoint/client_mapmorong/ids.txt` (thêm `:Bx,By`)
- Lấy nguồn từ:
  - jar `LongTinh_DangNhap.jar` (đã có form đăng nhập mới)
  - ảnh `npcborder/out/*.png` thay cho `mapfull/<id>.png` của các map NPC

- [ ] **Step 1: Đóng gói.**
  - Gồm toàn bộ lớp client mới biên dịch.
  - `mapfull/<id>.png` của map NPC lấy ảnh vành.
  - `mapfull/ids.txt` có dạng `id:Bx,By` cho map NPC.
  - Cập nhật `MIDlet-Jar-Size` trong file `.jad`.
- [ ] **Step 2:** Kiểm tra jar.

  ```
  python -c "import zipfile;z=zipfile.ZipFile('...LongTinh_MapNPC.jar');print(z.read('mapfull/ids.txt')[:200])"
  ```

  Kết quả phải chứa `125:10,10`. Ảnh `mapfull/125.png` có cỡ `(60+20)*16 = 1280`.
- [ ] **Step 3:** Nhờ người dùng mở jar mới trong emulator ở map 125 và kiểm tra:
  - Map gốc nằm giữa.
  - Đi tới bốn mép đều thấy vành, không có vùng đen.
  - NPC và cổng đúng chỗ.
  - Chạm vào vành thì nhân vật không đi ra.
  - Một map có quái vẫn như cũ.
- [ ] **Step 4:** Gửi người dùng danh sách file cần chép vào `source\`:
  - `client_src/model/MapBorder.java`
  - `client_src/model/Map.java`
  - `client_src/base/DCanvas.java`
  - `client_src/face/LandUI.java`
  - `client_src/face/LoginSkin.java`
  - `server_ext_src/longtinh/ext/MapExpander.java`
