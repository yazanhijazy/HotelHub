#!/usr/bin/env sh
set -eu
cd "$(dirname "$0")"
mkdir -p out
find src/main/java -name '*.java' > sources.txt
javac --release 17 -d out @sources.txt
java -cp out hotelhub.Main "$@"
