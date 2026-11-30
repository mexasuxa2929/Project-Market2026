#!/usr/bin/env bash
# Bitta bazani dump fayldan tiklaydi.
# Ishlatish: ./docker/backup/pg-restore.sh backups/20261130-020000/auth_db.dump auth_db --yes
set -euo pipefail

DUMP="${1:-}"
DB="${2:-}"
CONFIRM="${3:-}"
CONTAINER="${POSTGRES_CONTAINER:-warehouse-postgres}"
DB_USER="${POSTGRES_USER:-mexa}"

if [[ -z "$DUMP" || -z "$DB" ]]; then
  echo "Ishlatish: $0 <dump-fayl> <db-nomi> --yes" >&2
  exit 1
fi
if [[ ! -f "$DUMP" ]]; then
  echo "Dump topilmadi: $DUMP" >&2
  exit 1
fi
if [[ "$CONFIRM" != "--yes" ]]; then
  echo "OGOHLANTIRISH: '$DB' bazasi to'liq almashtiriladi." >&2
  echo "Tasdiqlash uchun oxiriga --yes qo'shing." >&2
  exit 1
fi

echo "[restore] $DUMP -> $DB"
docker exec -i "$CONTAINER" pg_restore -U "$DB_USER" -d "$DB" --clean --if-exists --no-owner < "$DUMP"
echo "[restore] tugadi"
