@echo off
chcp 65001 >nul
title Sao luu du lieu Long Tinh
powershell -NoProfile -ExecutionPolicy Bypass -File "%~dp0tools\SaoLuuDuLieu.ps1"
if errorlevel 1 (
  echo.
  echo Sao luu that bai. Hay doc thong bao o tren.
  pause
  exit /b 1
)
echo.
pause
