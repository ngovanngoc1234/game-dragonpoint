@echo off
chcp 65001 >nul
title Don rac thu muc Long Tinh
cd /d "%~dp0"
rem Gom file cu/thua vao thu muc _rac (KHONG xoa). Kiem tra xong thi tu xoa thu muc _rac.
rem Chay lai nhieu lan van an toan: file da chuyen roi se duoc bo qua.
echo Dang gom file cu vao thu muc _rac ...
echo.
set N=0
if not exist _rac mkdir _rac
echo Danh sach file da chuyen vao _rac - %date% %time%>> _rac\DANH_SACH.txt
call :rac "client\LongTinh_PhimTat.jar" "ban build truoc - phim tat, da thay bang LongTinh.jar"
call :rac "client\LongTinh_PhimTat.jad" "di kem LongTinh_PhimTat.jar"
call :rac "client\LongTinh_moi.jar" "ban build tam luc emulator dang mo jar chinh"
call :rac "client\LongTinh_moi.jad" "di kem LongTinh_moi.jar"
call :rac "client\LongTinh_test.jad" "file .jad mo coi, khong co jar"
call :rac "client\LongTinh_truoc_hd2.jar" "ban truoc khi them anh HD x2"
call :rac "client\LongTinh_truoc_sua_tim.jar" "ban truoc khi sua tim duong"
call :rac "client\LongTinh_truoc_sua_tim.jad" "di kem LongTinh_truoc_sua_tim.jar"
call :rac "client\LongTinh_LoginFix.jar" "ban thu nghiem cu, da gop vao LongTinh.jar"
call :rac "client\cu\LongTinh_LoginFix.jad" "di kem LongTinh_LoginFix.jar"
call :rac "LongTinh_HieuUng.zip" "ban nen cu de tai ve - hieu ung ky nang, da cu"
call :rac "LongTinh_MenuMoi.zip" "ban nen de tai ve, trung voi client\LongTinh.jar"
call :rac "source\client_src\base\SkillFx_v1.java.bak" "ma hieu ung ky nang ban 1, khong con dung"
call :racdir "source\.vscode-bin" "class bien dich tam cua VS Code, cu, tu tao lai duoc"
call :racdir "source\tools\__pycache__" "file tam cua Python"
echo.
echo Sap xep lai anh xem truoc va jar goc:
call :dichuyen "hieu_ung_ky_nang_xem_truoc.gif" "anh_xem_truoc"
call :dichuyen "hud_truoc_sau.png" "anh_xem_truoc"
call :dichuyen "menu_moi_xem_truoc.png" "anh_xem_truoc"
call :dichuyen "trang_quan_tri_xem_truoc.png" "anh_xem_truoc"
call :dichuyen "server\xjGameServer.jar.goc" "server\lib_backup\ban_goc"
call :dichuyen "server\longtinh-ext.jar.truoc_noi_map" "server\lib_backup\ban_goc"
echo.
echo Xong. Da chuyen %N% muc vao _rac. Danh sach + ly do: _rac\DANH_SACH.txt
echo Thu chay game/server binh thuong; neu on thi xoa han thu muc _rac de giai phong dung luong.
pause
exit /b 0

:rac
if not exist "%~1" goto :eof
for %%D in ("_rac\%~1") do if not exist "%%~dpD" mkdir "%%~dpD"
move /y "%~1" "_rac\%~1" >nul && (echo   %~1  -  %~2& echo %~1  -  %~2>> _rac\DANH_SACH.txt& set /a N+=1)
goto :eof

:racdir
if not exist "%~1\" goto :eof
for %%D in ("_rac\%~1") do if not exist "%%~dpD" mkdir "%%~dpD"
move /y "%~1" "_rac\%~1" >nul && (echo   %~1\  -  %~2& echo %~1\  -  %~2>> _rac\DANH_SACH.txt& set /a N+=1)
goto :eof

:dichuyen
if not exist "%~1" goto :eof
if not exist "%~2" mkdir "%~2"
move /y "%~1" "%~2\" >nul && echo   %~1  -^>  %~2\
goto :eof
