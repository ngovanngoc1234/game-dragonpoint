@echo off
chcp 65001 >nul
title Trung tam quan ly game Long Tinh
rem Menu chinh: Quan ly server / Quan ly phien ban / Quan ly he thong / Huong dan (goi lai cac cong cu cu trong tools\)
powershell.exe -NoProfile -ExecutionPolicy Bypass -File "%~dp0tools\QuanLyGame.ps1" -Nhom Main
