#!/usr/bin/env bash
# Builds the project and starts the application.
cd "$(dirname "$0")/.." || exit 1
./scripts/build.sh || exit 1
java -Dfile.encoding=UTF-8 -Dstdout.encoding=UTF-8 -cp "out:lib/*" com.shop.Main
