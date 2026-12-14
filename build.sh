#!/bin/sh
set -eu
cd "$(dirname "$0")"
jdk_bin=${JAVA_HOME:+$JAVA_HOME/bin/}
driver=lib/sqlite-jdbc-3.51.1.0.jar
mkdir -p build/classes
"${jdk_bin}javac" --release 17 -encoding UTF-8 -cp "$driver" -d build/classes src/studentrecords/*.java
"${jdk_bin}jar" --create --file StudentRecords.jar --manifest manifest.mf -C build/classes studentrecords
if [ "${1:-}" = test ]; then
    mkdir -p build/tests
    "${jdk_bin}javac" --release 17 -encoding UTF-8 -cp "StudentRecords.jar:$driver" \
        -d build/tests tests/studentrecords/*.java
    "${jdk_bin}java" --enable-native-access=ALL-UNNAMED -cp "build/tests:StudentRecords.jar:$driver" \
        studentrecords.AssessmentTest
fi
