# Khung hoi thoai NPC gon + vien anh Kenney (thiet ke ngan, da duyet 2026-12-08)

## Muc dich
Khung noi chuyen NPC (vd Chu Tiem Vu Khi) dang to bang tui do (780x500) du chi co 1 cau thoai va vai lua chon. Nguoi dung muon khung nho lai va dep hon bang bo anh khung co san.

## Muc tieu / khong lam
- Lam: chi khung hoi thoai NPC (MenuUI.drawNpcOneDialog). Rong ~600 logic, cao theo noi dung (toi da bang khung cu, thua thi cuon). Vien anh Kenney Fantasy UI Borders (CC0, PNG/Double/Border/panel-border-002) nhuom vang #E2B45C, ve kieu 9 manh. Bang ten NPC do vien vang de len mep tren. Nut Xac Nhan / Tro Ve giua, sat day khung.
- Khong lam (luot nay): tui do, cua hang, bang... (lam sau neu nguoi dung ung). Khong doi server.
- Phan tac dung: khung moi lam hong bam chon lua chon / nut, hoac cat chu.

## Cach lam (cach 1 nguoi dung chon: tai bo anh; cach 2 ve tay bi loai vi trong "phang")
- Kich thuoc: khi mo hoi thoai NPC thi dat khung giua rieng (nhu setPanelLogin), cac menu khac giu 780x500. Bo cuc ben trong tu tinh theo Macro.SCREEN_* nen tu co.
- Anh: Python nhuom vang panel-border-002 -> `hdclient/assets-hd/ui/frame_gold.png` (giu do phan giai goc 96px de net tren man HD).
- Runtime HD: `Hd.uiImage(name)` doc anh tu assets-hd/ui (co cache); `Graphics.frame9(name, x, y, w, h, corner)` ve 9 manh bang anh do phan giai that. Khong co anh -> tra false, client ve khung cu.
- Kiem tra: build, vao game, noi chuyen NPC, chup anh. Toi da 2 vong build.

## De lai cho nguoi lam
Kich thuoc goc chinh xac, khoang cach dong, vi tri anh NPC theo do do thuc te.
