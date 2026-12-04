@echo off
chcp 65001 >nul
title Long Tinh Server (game 6751, dang nhap 7000, diem 999)
cd /d "%~dp0server"
where java >nul 2>nul
if errorlevel 1 (
  echo Chua cai Java. Hay cai Java 8 tro len ^(vd Eclipse Temurin 17/21^) roi chay lai.
  pause
  exit /b 1
)
netstat -ano -p tcp | findstr /R /C:":6751 .*LISTENING" >nul
if not errorlevel 1 (
  echo Server dang chay roi ^(co the da mo bang QuanLyServer.bat^). Khong chay them ban thu hai.
  echo Muon xem hoac dung server: chay QuanLyServer.bat.
  pause
  exit /b 1
)
java -version
echo.
echo Dung server an toan: nhan Ctrl+C trong cua so nay ^(server se luu nhan vat truoc khi tat^).
echo.
rem Java 9+ doc bien JDK_JAVA_OPTIONS; Java 8 bo qua bien nay nen van chay binh thuong.
set JDK_JAVA_OPTIONS=--add-opens=java.base/java.lang=ALL-UNNAMED -Djava.rmi.server.ignoreStubClasses=true
java -Xms256m -Xmx1536m -Dfile.encoding=UTF-8 -Djdbc.drivers=longtinh.compat.CompatDriver -cp "lib\longtinh-ext.jar;xjGameServer.jar;lib\*" hero.entrance.R_HeroStart
echo.
echo Server da dung.
pause
