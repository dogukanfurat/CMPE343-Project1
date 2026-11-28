#!/usr/bin/env bash
# Teslimden önce README'nin doldurulup doldurulmadığını kontrol eder.
cd "$(dirname "$0")/.." || exit 1
if grep -qE "TODO|HATIRLATMA" README.md; then
  echo "README.md henüz doldurulmamış! TODO / HATIRLATMA satırları duruyor." >&2
  exit 1
fi
echo "README.md tamam."
