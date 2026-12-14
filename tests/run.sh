#!/usr/bin/env bash
set -eu
cd "$(dirname "$0")"/..
DEPS=${DEPS:-tests/deps}
export CLASSPATH="out/classes:out/libs/*:out/annotation.jar:$DEPS/*"
mkdir -p out/test
javac --release 8 -encoding UTF-8 -d out/test tests/*.java
java --add-opens=java.base/java.io=ALL-UNNAMED --add-opens=java.base/java.lang=ALL-UNNAMED -Xmx1650m -Djava.awt.headless=true -Drobolectric.usePreinstrumentedJars=false -Drobolectric.dependency.dir="$DEPS" -cp "out/test:$CLASSPATH" org.junit.runner.JUnitCore app.petal.wall.PetalTest
