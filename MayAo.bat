@echo off
chcp 65001 >nul
title May ao Android - Long Tinh
rem Menu: cap nhat APK, bat/tat may ao, cai lai, mo game
powershell.exe -NoProfile -ExecutionPolicy Bypass -File "%~dp0tools\QuanLyAPK.ps1" -Action Menu
