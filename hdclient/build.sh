#!/bin/sh
# Bien dich client HD: lop nen (runtime/src) + ma game (CLIENT_SRC) -> build/
# CLIENT_SRC mac dinh: source/client_src cua du an (hoac dat bien moi truong de dung ban khac).
set -e
cd "$(dirname "$0")"
JP="${JAVA_HOME:-/c/Program Files/Java/jdk-26.0.1}/bin"
CLIENT_SRC="${CLIENT_SRC:-../source/client_src}"
rm -rf build/runtime build/client build/src
mkdir -p build/runtime build/client build/src
find runtime/src -name "*.java" > build/rt.args
"$JP/javac" --release 17 -nowarn -encoding UTF-8 -d build/runtime @build/rt.args 2>&1 | grep -v "^Note" || true
cp -r "$CLIENT_SRC"/. build/src/
# Tuong thich Java hien dai: String.class nam trong module java.base nen khong thay tai nguyen cua jar game.
sed -i 's|(new String()).getClass().getResourceAsStream(strFileName)|ImageManager.class.getResourceAsStream(strFileName.startsWith("/") ? strFileName : "/" + strFileName)|' build/src/means/ImageManager.java
# Icon trong o: client HD ve anh HD vua khit o (Graphics.hdIcon), khong co ban HD thi ve kieu cu.
sed -i 's|/\*HD-ICON\*/|if (g.hdIcon(icon, x, y, s)) return;|' build/src/base/HdWorld.java
grep -q "g.hdIcon(icon" build/src/base/HdWorld.java || echo "CANH BAO: khong tim thay dau /*HD-ICON*/ trong HdWorld.java (icon se ve kieu cu)"
# Icon trong dong/o nho voi ti le lap day rieng (HdWorld.drawIconFill).
sed -i 's|/\*HD-ICONF\*/|if (g.hdIcon(icon, x, y, s, fillPct / 100.0)) return;|' build/src/base/HdWorld.java
grep -q "fillPct / 100.0)) return" build/src/base/HdWorld.java || echo "CANH BAO: khong tim thay dau /*HD-ICONF*/ trong HdWorld.java (icon dong se ve kieu cu)"
# Tai nguyen da sua (source/client_res) dat vao build/client: dung truoc jar game tren classpath nen duoc uu tien.
[ -d "$CLIENT_SRC/../client_res" ] && cp -r "$CLIENT_SRC/../client_res"/. build/client/
find "$(cd build/src && pwd -W 2>/dev/null || pwd)" -name "*.java" > build/cl.args
"$JP/javac" --release 17 -nowarn -Xlint:none -encoding UTF-8 -cp build/runtime -d build/client @build/cl.args 2>&1 | grep -E "error|^[^ ].*\.java:[0-9]+: error" || true
echo "xong: build/runtime + build/client"
