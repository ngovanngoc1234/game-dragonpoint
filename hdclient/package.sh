#!/bin/sh
# Dong goi client HD thanh thu muc chay duoc: dist/LongTinhHD/
#   LongTinhHD.jar (lop nen + ma game da bien dich + tai nguyen jar game), fonts/, assets-hd/, LongTinhHD.bat
# Chay build.sh truoc. Bien moi truong:
#   GAMEJAR  jar game goc (mac dinh ../client/LongTinh_DangNhap.jar)
#   JPEG     chat luong JPEG cho anh lon khong trong suot (mac dinh 92; 0 = giu PNG het)
#   NOASSETS=1  bo qua chep kho anh (chi cap nhat jar)
set -e
cd "$(dirname "$0")"
JP="${JAVA_HOME:-/c/Program Files/Java/jdk-26.0.1}/bin"
GAMEJAR="${GAMEJAR:-../client/LongTinh_DangNhap.jar}"
JPEG="${JPEG:-92}"
OUT=dist/LongTinhHD
[ -d build/client ] && [ -d build/runtime ] || { echo "Chua co build/: chay build.sh truoc"; exit 1; }
[ -f "$GAMEJAR" ] || { echo "Khong thay jar game: $GAMEJAR"; exit 1; }
mkdir -p "$OUT"
TMP=build/pack
rm -rf "$TMP"; mkdir -p "$TMP/c"
# 1) tai nguyen + lop goc cua jar game, roi de lop nen va ma game moi len tren
GJ_ABS="$(cd "$(dirname "$GAMEJAR")" && (pwd -W 2>/dev/null || pwd))/$(basename "$GAMEJAR")"
( cd "$TMP/c" && "$JP/jar" xf "$GJ_ABS" )
rm -rf "$TMP/c/META-INF"
cp -r build/runtime/. "$TMP/c/"
cp -r build/client/. "$TMP/c/"
# 2) manifest: thuoc tinh MIDlet cua game + Main-Class
python -c "import sys,zipfile; sys.stdout.write(zipfile.ZipFile(sys.argv[1]).read('META-INF/MANIFEST.MF').decode('utf-8'))" "$GAMEJAR" | tr -d '\r' | grep -v -E '^(Main-Class|Manifest-Version|Created-By):' | sed '/^$/d' > "$TMP/manifest.txt"
echo "Main-Class: lt.hd.Host" >> "$TMP/manifest.txt"
rm -f "$OUT/LongTinhHD.jar"
"$JP/jar" cfm "$OUT/LongTinhHD.jar" "$TMP/manifest.txt" -C "$TMP/c" .
# 3) phong chu
mkdir -p "$OUT/fonts"
cp runtime/fonts/*.ttf runtime/fonts/OFL.txt "$OUT/fonts/"
# 4) kho anh HD
if [ "$NOASSETS" != "1" ]; then
  rm -rf "$OUT/assets-hd"
  python tools/hd_pack_assets.py assets-hd "$OUT/assets-hd" --jpeg "$JPEG"
fi
# 5) tep chay
cat > "$OUT/LongTinhHD.bat" <<'BAT'
@echo off
rem Long Tinh HD (may tinh). Can Java 17 tro len. F11 / Alt+Enter: toan man hinh. F12: chup anh.
cd /d "%~dp0"
set "JBIN="
if defined JAVA_HOME if exist "%JAVA_HOME%\bin\javaw.exe" set "JBIN=%JAVA_HOME%\bin\"
"%JBIN%java" -version >nul 2>nul
if errorlevel 1 (
  echo Khong tim thay Java. Hay cai Java 17 tro len ^(vd https://adoptium.net^) roi chay lai.
  pause
  exit /b 1
)
set "JAVAW=%JBIN%javaw"
start "" "%JAVAW%" -Xmx2g -Dsun.java2d.uiScale=1 -jar LongTinhHD.jar LongTinhHD.jar assets-hd fonts
BAT
rm -rf "$TMP"
du -sh "$OUT"/* | sed 's/^/  /'
echo "xong: $OUT"
