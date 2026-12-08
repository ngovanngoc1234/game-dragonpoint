#!/bin/sh
# Dung client HD dang chay, bien dich lai lop nen (runtime) roi chay lai run_test.sh.
cd "$(dirname "$0")"
JP="${JAVA_HOME:-/c/Program Files/Java/jdk-26.0.1}/bin"
PID=$("$JP/jps" -l | grep lt.hd.Host | cut -d' ' -f1)
if [ -n "$PID" ]; then
  if command -v taskkill >/dev/null 2>&1; then taskkill //F //PID $PID >/dev/null; else kill $PID; fi
fi
mkdir -p build/runtime shots
find runtime/src -name "*.java" > build/rt.args
"$JP/javac" --release 17 -nowarn -encoding UTF-8 -d build/runtime @build/rt.args 2>&1 | grep -v "^Note"
(sh run_test.sh > shots/run.log 2>&1 &)
