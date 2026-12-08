#!/bin/sh
# Chay client HD de kiem thu, dieu khien qua shots/ctl.txt (xem runtime/src/lt/hd/Ctl.java).
# Bien moi truong: JAVA_HOME, GAMEJAR (jar game), ASSETS (kho anh HD), W/H (kich thuoc cua so), LTX (them tham so java).
cd "$(dirname "$0")"
JP="${JAVA_HOME:-/c/Program Files/Java/jdk-26.0.1}/bin"
GAMEJAR="${GAMEJAR:-../client/LongTinh_DangNhap.jar}"
ASSETS="${ASSETS:-assets-hd}"
case "$(uname -s)" in MINGW*|MSYS*|CYGWIN*) SEP=';' ;; *) SEP=':' ;; esac
mkdir -p shots
CTL="$(pwd -W 2>/dev/null || pwd)/shots/ctl.txt"
exec "$JP/java" -Dlt.ctl="$CTL" -Xmx2g -Dlt.fps=true ${LTX} -Dsun.java2d.uiScale=1 -Dlt.w=${W:-1280} -Dlt.h=${H:-720} -cp "build/runtime${SEP}build/client${SEP}${GAMEJAR}" lt.hd.Host "$GAMEJAR" "$ASSETS" runtime/fonts
