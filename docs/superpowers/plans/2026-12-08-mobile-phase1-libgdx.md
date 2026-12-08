# Muc 2 - Giai doan 1+2: lop nen libGDX (desktop truoc, roi Android)

**Spec:** docs/superpowers/specs/2026-12-07-mobile-port-design.md (huong A, da xac nhan: APK + TestFlight, khong len store).
**Backup truoc khi lam:** `_backup/2026-12-08_truoc_muc2.zip` (source, hdclient tru anh HD lon, tools, docs, server).

## Hien trang do duoc (2026-12-08)
- Code game `source/client_src` (112 file) KHONG dung AWT/Swing/nio.file: chi dung API J2ME + vai ham HD them (boxScale, worldZoom, hdIcon, part, themeColor...).
- Lop nen HD `hdclient/runtime/src` ~2.000 dong, 11 file dung AWT (Java2D, BufferedImage, ImageIO). Day la phan phai viet lai tren libGDX.
- May da co: JDK 26, Android Studio (JBR), Android SDK platform 36.1/37, build-tools 36-37, Gradle 9.4-9.8 trong cache. CHUA co thu vien libGDX (phai tai qua Gradle).

## Cau truc
- `mobile/` du an Gradle: `core` (lop nen libGDX + code game lay thang tu `source/client_src`), `desktop` (LWJGL3, de thu nhanh tren Windows), `android`.
- Anh: `client_hd` + `hdclient/assets-hd` (index.tsv, x2/x3/x4, ui/<theme>) dong goi vao assets.
- Giu nguyen ten goi `javax.microedition.*` va cac ham HD them de code game bien dich nguyen.

## Cac buoc
1. Dung khung Gradle `mobile/` (core/desktop/android), build rong chay duoc cua so trang tren desktop.
2. `Graphics` tren libGDX: fillRect/drawLine/roundRect/arc/triangle (ShapeRenderer), drawImage/drawRegion + 8 phep xoay lat (SpriteBatch), clip (scissor), translate, he so man hinh. Ham HD: boxScale/boxEnd, worldZoom, hdIcon, part/frame9 (NinePatch), themeColor.
3. `Image` = Texture/Pixmap; anh tao bang code (createImage w,h / getRGB / drawRGB) qua FrameBuffer hoac Pixmap. Chon ban HD theo sha1 nhu `Hd.java`.
4. `Font` = FreeType, phong co dau tieng Viet (lay phong trong `hdclient/runtime/fonts`).
5. `Canvas`/`MIDlet`/vong lap 10 khung/giay, phim (ban phim desktop) va cham -> pointerPressed/Released/Dragged.
6. `RecordStore` -> Gdx.files.local; `Connector` socket/http giu java.net.
7. Desktop: vao man dang nhap -> vao game -> mo tui, NPC. So anh voi ban HD hien tai.
8. Android: APK debug, ban phim ao khi go chu, nut cham ao (can dieu khien + ky nang), thu tren dien thoai that.

## Kiem chung moi buoc
- Build desktop, chup man hinh, so voi anh ban HD (`hdclient/shots`). Toi da 2 vong build moi loi, log ngay khi loi.
- Khong sua logic game; neu buoc phai sua thi ghi ro trong ROADMAP.md.

## Chua lam o dot nay
iOS (can Mac + tai khoan Apple 99 USD/nam - nguoi dung chua tra loi), dan giao dien theo ti le dien thoai (giai doan 4).
