@echo off
chcp 65001 >nul
title Cap nhat APK Long Tinh
rem Build APK moi tu code hien tai, chep vao mobile\apk\, cai len may ao/dien thoai va mo game.
rem Them tham so: -Clean (build sach), -Pack (dong goi lai anh HD), -Pull (keo code moi tu GitHub), -Server IP:7000
powershell.exe -NoProfile -ExecutionPolicy Bypass -File "%~dp0tools\QuanLyAPK.ps1" -Action Update %*
pause
