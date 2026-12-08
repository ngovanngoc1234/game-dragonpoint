@echo off
chcp 65001 >nul
title Quan ly phien ban va build Long Tinh
rem So phien ban APK, build APK, may ao, keo code moi, build client PC. Cung co trong QuanLyGame.bat -> 2
powershell.exe -NoProfile -ExecutionPolicy Bypass -File "%~dp0tools\QuanLyGame.ps1" -Nhom PhienBan
