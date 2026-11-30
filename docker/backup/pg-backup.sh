#!/usr/bin/env bash
# Barcha ma'lumotlar bazalarini pg_dump (custom format) bilan zaxiralaydi.
# Ishlatish:  ./docker/backup/pg-backup.sh
# Cron:       0 2 * * * cd /opt/project && ./docker/backup/pg-backup.sh >> /var/log/mexa-backup.log 2>&1
set -euo pipefail

ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")/../.." && pwd)"
CONTAINER="${POSTGRES_CONTAINER:-warehouse-postgres}"
DB_USER="${POSTGRES_USER:-mexa}"
BACKUP_DIR="${BACKUP_DIR:-$ROOT/backups}"
RETENTION_DAYS="${BACKUP_RETENTION_DAYS:-7}"
DBS=(products_db payments_db discounts_db analytics_db shop_db orders_db
     notifications_db delivery_db auth_db geo_db warehouse_db)

STAMP="$(date +%Y%m%d-%H%M%S)"
OUT="$BACKUP_DIR/$STAMP"
mkdir -p "$OUT"

echo "[backup] starting $STAMP -> $OUT"
for db in "${DBS[@]}"; do
  if docker exec "$CONTAINER" psql -U "$DB_USER" -d postgres -tAc \
      "SELECT 1 FROM pg_database WHERE datname='$db'" | grep -q 1; then
    docker exec "$CONTAINER" pg_dump -U "$DB_USER" -d "$db" -Fc > "$OUT/$db.dump"
    echo "  ✓ $db"
  else
    echo "  - $db (yo'q, o'tkazib yuborildi)"
  fi
done

# Butunlikni tekshirish uchun sha256
( cd "$OUT" && sha256sum ./*.dump > SHA256SUMS )
echo "[backup] done: $(du -sh "$OUT" | cut -f1)"

# Ixtiyoriy: MinIO'ga yuklash (host'da `mc` o'rnatilgan bo'lsa)
if command -v mc >/dev/null 2>&1 && [[ -n "${MINIO_BACKUP_ALIAS:-}" ]]; then
  mc mirror --overwrite "$OUT" "${MINIO_BACKUP_ALIAS}/db-backups/$STAMP"
  echo "[backup] MinIO ga yuklandi: ${MINIO_BACKUP_ALIAS}/db-backups/$STAMP"
fi

# Eski zaxiralarni tozalash
find "$BACKUP_DIR" -mindepth 1 -maxdepth 1 -type d -mtime "+$RETENTION_DAYS" \
  -exec rm -rf {} + 2>/dev/null || true
echo "[backup] retention: ${RETENTION_DAYS} kundan eski zaxiralar tozalandi"
