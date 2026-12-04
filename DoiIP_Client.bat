@echo off
chcp 65001 >nul
title Long Tinh - Doi IP may chu trong client
powershell -NoProfile -ExecutionPolicy Bypass -File "%~dp0tools\DoiIP.ps1"
