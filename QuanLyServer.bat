@echo off
chcp 65001 >nul
title Quan ly server Long Tinh
powershell.exe -NoProfile -ExecutionPolicy Bypass -File "%~dp0tools\QuanLyServer.ps1" -Action Menu
