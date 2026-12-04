@echo off
chcp 65001 >nul
title Long Tinh - Tao anh HD va build client
rem Tao anh HD x3 (thuat toan xBR) cho ban do, nha, nhan vat, quai, NPC, hieu ung vao thu muc client_hd,
rem roi build lai client\LongTinh.jar co kem anh HD.
rem Anh ve tay: dat vao client_hd\<thu_muc>\<id>.png, KICH THUOC DUNG GAP 3 anh goc, cung bo cuc khung hinh.
rem File ve tay (moi hon anh goc) se khong bi ghi de khi chay lai.
cd /d "%~dp0"
set DIRS=naked hair equip weapon pet equipeffect weaponattack weaponeffect skill role npc decorate orge task tile building haoquang prop prop_v5 states
if not exist tools\bin mkdir tools\bin
javac -nowarn -d tools\bin source\tools\HdUpscale.java || goto loi
powershell -NoProfile -Command "Add-Type -AssemblyName System.IO.Compression.FileSystem; $z=[IO.Compression.ZipFile]::OpenRead('client\cu\LongTinh_20261201.jar'); $d='tools\bin\jarres'; Remove-Item -Recurse -Force $d -ErrorAction SilentlyContinue; foreach($e in $z.Entries){ $p=$e.FullName.Split('/'); if($p.Length -eq 2 -and $p[1].EndsWith('.png') -and ('%DIRS%'.Split(' ') -contains $p[0])){ New-Item -ItemType Directory -Force (Join-Path $d $p[0]) | Out-Null; [IO.Compression.ZipFileExtensions]::ExtractToFile($e,(Join-Path $d $e.FullName),$true) } }; $z.Dispose()"
java -Xmx2g -cp tools\bin HdUpscale tools\bin\jarres client_hd %DIRS% || goto loi
java -Xmx2g -cp tools\bin HdUpscale server\downloads\highend client_hd %DIRS% || goto loi
powershell -NoProfile -ExecutionPolicy Bypass -File tools\BuildClient.ps1 -Base client\cu\LongTinh_20261201.jar || goto loi
echo.
echo Xong. Mo client\LongTinh.jar bang emulator voi cua so lon.
pause
exit /b 0
:loi
echo Co loi, xem thong bao phia tren.
pause
exit /b 1

