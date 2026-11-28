#!/usr/bin/env bash
# Compiles all Java sources into out/ (UTF-8, JDBC driver on the classpath).
cd "$(dirname "$0")/.." || exit 1
mapfile -t SOURCES < <(find src -name '*.java')
if [ ${#SOURCES[@]} -eq 0 ]; then
  echo "No Java sources found in src/ yet." >&2
  exit 1
fi
rm -rf out && mkdir -p out
javac -encoding UTF-8 -cp "lib/*" -d out "${SOURCES[@]}" && echo "Build successful."
