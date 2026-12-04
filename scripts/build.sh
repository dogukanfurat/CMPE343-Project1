#!/usr/bin/env bash
# Compiles all Java sources into out/ (UTF-8, JDBC driver on the classpath).
cd "$(dirname "$0")/.." || exit 1
# Note: "mapfile" is not used because the default bash on macOS (3.2) does not have it.
SOURCES=$(find src -name '*.java')
if [ -z "$SOURCES" ]; then
  echo "No Java sources found in src/ yet." >&2
  exit 1
fi
rm -rf out && mkdir -p out
# $SOURCES is intentionally unquoted so that each file path becomes its own argument.
javac -encoding UTF-8 -cp "lib/*" -d out $SOURCES || exit 1
# The startup animation is read from the classpath, next to its class.
cp src/com/shop/ui/startup-animation.txt out/com/shop/ui/ || exit 1
echo "Build successful."
