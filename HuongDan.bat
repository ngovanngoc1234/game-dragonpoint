@echo off
chcp 65001 >nul
title Huong dan quan ly game Long Tinh
rem Giai thich tung chuc nang quan ly, cai dat lan dau, loi hay gap. Cung co trong QuanLyGame.bat -> 4
powershell.exe -NoProfile -ExecutionPolicy Bypass -File "%~dp0tools\QuanLyGame.ps1" -Nhom HuongDan
