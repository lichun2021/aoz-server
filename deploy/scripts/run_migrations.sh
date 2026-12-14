#!/usr/bin/env bash
set -euo pipefail

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
SQL_DIR="${SQL_DIR:-$(cd "$SCRIPT_DIR/../sql" && pwd)}"

DB_HOST="${DB_HOST:-127.0.0.1}"
DB_PORT="${DB_PORT:-3306}"
DB_USER="${DB_USER:-root}"
DB_PASS="${DB_PASS:-root}"
DB_NAME="${DB_NAME:-doomsday_game1}"

if [ ! -d "$SQL_DIR" ]; then
    echo "[ERROR] SQL directory not found: $SQL_DIR" >&2
    exit 1
fi

export MYSQL_PWD="$DB_PASS"

echo "[Migration] Target DB: ${DB_USER}@${DB_HOST}:${DB_PORT}/${DB_NAME}"
echo "[Migration] SQL Dir:   $SQL_DIR"

shopt -s nullglob
mapfile -t SQL_FILES < <(printf '%s\n' "$SQL_DIR"/V*.sql | LC_ALL=C sort)

if [ ${#SQL_FILES[@]} -eq 0 ]; then
    echo "[ERROR] No migration files matching V*.sql in $SQL_DIR" >&2
    exit 1
fi

for sql_file in "${SQL_FILES[@]}"; do
    base_name="$(basename "$sql_file")"
    echo "[Migration] Applying: $base_name"
    mysql -h "$DB_HOST" -P "$DB_PORT" -u "$DB_USER" --default-character-set=utf8mb4 "$DB_NAME" < "$sql_file"
done

echo "[Migration] All ${#SQL_FILES[@]} migration file(s) applied successfully."
echo "[Migration] Current schema_migrations:"
mysql -h "$DB_HOST" -P "$DB_PORT" -u "$DB_USER" "$DB_NAME" -e "SELECT version, description, applied_at FROM schema_migrations ORDER BY version;"
