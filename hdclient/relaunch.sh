#!/bin/sh
cd /d/game-dragonpoint/hdclient
JP="/c/Program Files/Java/jdk-26.0.1/bin"
PID=$("$JP/jps" -l | grep lt.hd.Host | cut -d' ' -f1); [ -n "$PID" ] && taskkill //F //PID $PID >/dev/null
find runtime/src -name "*.java" > build/rt.args
"$JP/javac" --release 17 -nowarn -encoding UTF-8 -d build/runtime @build/rt.args 2>&1 | grep -v "^Note"
(sh run_test.sh > shots/run.log 2>&1 &)
