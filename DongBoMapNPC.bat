@echo off
chcp 65001 >nul
cd /d "%~dp0"
rem Chep code da ra soat (vanh map NPC + form dang nhap moi) vao source\ , file cu sao luu vao source_backup\
call powershell -ExecutionPolicy Bypass -File "C:\Users\Admin\Documents\map_expand\npcborder\DongBoMapNPC.ps1" -Root "%~dp0."
pause
