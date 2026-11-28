#!/usr/bin/env bash
# Checks that the README has been filled in before submission.
cd "$(dirname "$0")/.." || exit 1
if grep -qE "TODO|REMINDER" README.md; then
  echo "README.md has not been filled in yet! TODO / REMINDER lines are still present." >&2
  exit 1
fi
echo "README.md is complete."
