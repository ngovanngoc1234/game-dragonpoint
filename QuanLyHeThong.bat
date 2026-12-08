@echo off
chcp 65001 >nul
title Quan ly he thong Long Tinh
rem Database, token, sao luu, doi IP, don rac, kiem tra moi truong. Cung co trong QuanLyGame.bat -> 3
powershell.exe -NoProfile -ExecutionPolicy Bypass -File "%~dp0tools\QuanLyGame.ps1" -Nhom HeThong
