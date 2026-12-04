@echo off
chcp 65001 >nul
title Long Tinh - Kiem tra server
rem Client gia lap: dang nhap -> tao nhan vat -> vao game -> di chuyen. Chay khi ChayServer.bat dang mo.
cd /d "%~dp0tools"
java -cp kiemtra.jar HeadlessClient kiemtra 123456 KiemTra
echo.
java -cp kiemtra.jar HeadlessClient rubi rubi123
pause
