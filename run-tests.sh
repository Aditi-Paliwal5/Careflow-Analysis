#!/usr/bin/env sh
set -eu
cd "$(dirname "$0")"
rm -f target/sources.txt target/tests.txt
mkdir -p target/classes target/test-classes
find src/main/java -name "*.java" > target/sources.txt
javac -encoding UTF-8 -cp "lib/h2-2.3.232.jar" -d target/classes @target/sources.txt
cp -R src/main/resources/* target/classes/
find src/test/java -name "*.java" > target/tests.txt
javac -encoding UTF-8 -cp "target/classes:lib/h2-2.3.232.jar" -d target/test-classes @target/tests.txt
java -cp "target/classes:target/test-classes:lib/h2-2.3.232.jar" com.careflow.TestSuite
