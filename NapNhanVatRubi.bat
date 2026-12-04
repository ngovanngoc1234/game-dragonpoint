@echo off
chcp 65001 >nul
title Long Tinh - Nap lai 3 nhan vat Rubi
powershell -NoProfile -ExecutionPolicy Bypass -File "%~dp0tools\NapNhanVatRubi.ps1"
pause
