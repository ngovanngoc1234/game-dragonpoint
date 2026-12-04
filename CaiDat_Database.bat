@echo off
chcp 65001 >nul
title Long Tinh - Cai dat database
powershell -NoProfile -ExecutionPolicy Bypass -File "%~dp0tools\CaiDat.ps1"
