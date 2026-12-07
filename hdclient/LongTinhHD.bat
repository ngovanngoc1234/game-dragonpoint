@echo off
rem Client Long Tinh HD (desktop): ve bang Java2D o do phan giai that, anh HD trong assets-hd, chu vector.
rem F11 hoac Alt+Enter: toan man hinh. F12: chup anh vao Pictures\LongTinhHD.
cd /d "%~dp0"
set "JAVAW=javaw"
if exist "C:\Program Files\Java\jdk-26.0.1\bin\javaw.exe" set "JAVAW=C:\Program Files\Java\jdk-26.0.1\bin\javaw.exe"
set "GAMEJAR=..\client\LongTinh_DangNhap.jar"
if not "%~1"=="" set "GAMEJAR=%~1"
start "" "%JAVAW%" -Xmx2g -Dsun.java2d.uiScale=1 -cp "build\runtime;build\client;%GAMEJAR%" lt.hd.Host "%GAMEJAR%" assets-hd runtime\fonts
