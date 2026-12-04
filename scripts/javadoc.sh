#!/usr/bin/env bash
# Generates the HTML documentation of all classes into docs/javadoc/.
cd "$(dirname "$0")/.." || exit 1
SEP=":"
if [ "$OS" = "Windows_NT" ]; then
  SEP=";"
fi
rm -rf docs/javadoc
# Private methods are included; "missing" is off because fields are not required.
javadoc -quiet -private -author -version -notimestamp -encoding UTF-8 -charset UTF-8 -docencoding UTF-8 \
  -Xdoclint:all,-missing -windowtitle "CMPE 343 E-Commerce" -cp "lib/*${SEP}" -d docs/javadoc \
  $(find src -name '*.java' | sort) && echo "Javadoc is in docs/javadoc/index.html"
