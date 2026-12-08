BO GIAO DIEN (THEME) CHO CLIENT HD

Moi thu muc con o day la mot bo: default/, hoac bo ban tu them (vd wuxia/).
Chon bo khi chay: them -Dlt.theme=wuxia vao lenh java trong LongTinhHD.bat (mac dinh: default).

Mot bo gom anh PNG + file theme.properties. Moi phan giao dien:
  <phan>.img=ten.png     anh
  <phan>.src=32          le cat 9 manh tren anh (diem anh): 4 goc giu nguyen, canh va giua keo gian
  <phan>.corner=28       kich thuoc goc khi ve (don vi logic, man 1000x562)
  <phan>.corner_pct=20   (tuy chon) goc to theo canh ngan
  <phan>.fill=true       ve ca phan giua (nut, ruy bang); false = chi ve vien
  <phan>.pad=14          (tuy chon) noi rong moi ben (ruy bang co duoi)
  filter=nearest         (tuy chon, ca bo) phong dai kieu diem anh, cho anh pixel art
Cac phan: frame, panel, section, slot, banner, button, button_pressed, select (dong dang chon).
Phan nao khong khai bao thi game ve kieu cu. Mau: color.bg_top, color.bg_bottom, color.button_text.
Doi anh/theme xong chi can mo lai game, khong can build.

Anh trong default/ lay tu Kenney (CC0): Fantasy UI Borders, UI Pack Adventure.

Bo pixel/: Kenney UI Pack - Pixel Adventure (CC0, 2024).
Bo modern/: son mai den + vien vang, ve bang tools/gen_theme_modern.py (anh net, mat do 3x). Bo mac dinh cua ban APK/iOS.
