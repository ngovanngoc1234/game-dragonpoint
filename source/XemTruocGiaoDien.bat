@echo off
chcp 65001 >nul
rem Xem truoc giao dien client tren may tinh (khong can emulator / server).
rem Bien dich client_src voi thu vien gia lap lib\midp-awt-preview.jar roi xuat anh PNG vao thu muc xem_truoc.
cd /d "%~dp0"
if not exist xem_truoc mkdir xem_truoc
if exist xem_truoc\cls rmdir /s /q xem_truoc\cls
mkdir xem_truoc\cls
dir /s /b client_src\*.java > xem_truoc\files.txt
echo tools\UiPreview.java>> xem_truoc\files.txt
javac -nowarn -encoding UTF-8 -cp lib\midp-awt-preview.jar -d xem_truoc\cls @xem_truoc\files.txt
if errorlevel 1 (
  echo Loi bien dich - xem thong bao phia tren.
  pause
  exit /b 1
)
java -cp "xem_truoc\cls;lib\midp-awt-preview.jar" UiPreview all xem_truoc ..\client\LongTinh.jar
start "" xem_truoc
pause
