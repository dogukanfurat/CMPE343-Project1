#!/usr/bin/env bash
# Builds the project and starts the application.
cd "$(dirname "$0")/.." || exit 1
./scripts/build.sh || exit 1
# Java separates classpath entries with ";" on Windows (Git Bash) and with ":" elsewhere.
SEP=":"
if [ "$OS" = "Windows_NT" ]; then
  SEP=";"
fi
java -Dfile.encoding=UTF-8 -Dstdout.encoding=UTF-8 -cp "out${SEP}lib/*" com.shop.Main
