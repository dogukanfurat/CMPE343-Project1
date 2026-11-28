#!/usr/bin/env bash
# Recreates all tables and loads the seed data into cmpe343_proj1.
# The database and the myuser account must already exist (see docs/PLAN.md).
cd "$(dirname "$0")/.." || exit 1
mysql -umyuser -p1234 cmpe343_proj1 --default-character-set=utf8mb4 < sql/schema.sql || exit 1
if [ -f sql/seed.sql ]; then
  mysql -umyuser -p1234 cmpe343_proj1 --default-character-set=utf8mb4 < sql/seed.sql || exit 1
fi
echo "Database is ready."
