# Test P0 giao dien moi (DragonPoint_Test_Plan_UI_Gameplay.xlsx)

## Muc dich
Kiem tra giao dien moi khong con loi ro rang, du on de ban be vao choi. Dua game len mang cho ban be la viec rieng, lam sau.

## Pham vi (cach A, nguoi dung da chon)
Chi chay cac case P0 tu dong duoc tren ban HD (hdclient, lt.hd.Host), dieu khien bang shots/ctl.txt (key/tap/wait/shot).

**Chay:** DP-UI-002, 010, 014, 019, 020, 021; DP-CHAR-005, 008; DP-SKILL-002, 003, 004, 005, 006, 007, 010; DP-HUD-001, 006, 007; DP-GAME-001, 002, 003, 004, 006, 007, 009; DP-SYS-005, 006.

**Danh BLOCKED (ghi ly do + cach tu test):**
- Can thao tac tay: DP-UI-001, DP-UI-004, DP-HUD-009 (doi kich thuoc cua so).
- Can mat mang, restart server hoac tai khoan moi, dung du lieu that: DP-GAME-012, DP-GAME-013, DP-SYS-004.
- Can quyen quan tri, bao mat: DP-ADM-001, DP-ADM-002.
- Can tai lon, nhieu gio: DP-PERF-001, DP-PERF-004.
- Can KEmulator: DP-PERF-005.

## Cach chay
- Gom 5-8 case vao moi lan mo game: mot kich ban ctl, chup nhieu anh, khoang 3-4 lan mo.
- Moi anh luu vao `hdclient/shots/test/<TestID>.png`.
- Doi chieu anh voi cot "Ket qua mong doi".

## Ghi ket qua
- Cap nhat ban sao: `D:\game-dragonpoint\docs\test\DragonPoint_Test_Plan_UI_Gameplay.xlsx`. Khong ghi de file trong Downloads.
- Cot Trang thai, Ket qua thuc te, Defect ID, Anh.
- Loi ghi vao sheet Bug_Checklist.

## Sua loi
- Chi sua loi P0 tim duoc.
- Moi loi toi da 2 vong build: log ngay lan dau, khong doan.
- Qua 2 vong thi ghi FAIL kem ghi chu va bao nguoi dung.
- Sua o sandbox client_src. Nguoi dung tu copy sang source bang lenh Admin.

## Khong lam
- Case P1, P2.
- Emulator.
- Thay doi server hoac database.
- Push code.
