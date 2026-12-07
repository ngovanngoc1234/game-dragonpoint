#!/bin/sh
cd /d/game-dragonpoint/hdclient
exec "/c/Program Files/Java/jdk-26.0.1/bin/java" -Dlt.ctl=D:/game-dragonpoint/hdclient/shots/ctl.txt -Xmx2g -Dlt.fps=true ${LTX} -Dsun.java2d.uiScale=1 -Dlt.w=${W:-1280} -Dlt.h=${H:-720} -cp "build/runtime;build/client;../client/LongTinh_DangNhap.jar" lt.hd.Host ../client/LongTinh_DangNhap.jar assets-hd runtime/fonts
