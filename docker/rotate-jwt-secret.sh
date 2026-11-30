#!/usr/bin/env bash
# JWT_SECRET ni yangilaydi (barcha servislar uchun umumiy).
# Diqqat: yangilangandan keyin barcha mavjud access/refresh tokenlar bekor bo'ladi.
set -euo pipefail

ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
ENV_FILE="${ENV_FILE:-$ROOT/.env}"

if [[ ! -f "$ENV_FILE" ]]; then
  echo ".env topilmadi: $ENV_FILE" >&2
  exit 1
fi

NEW_SECRET="$(openssl rand -base64 48 | tr -d '\n')"
TMP="$(mktemp)"
cp "$ENV_FILE" "${ENV_FILE}.bak.$(date +%Y%m%d-%H%M%S)"

python3 - "$ENV_FILE" "$NEW_SECRET" <<'PY'
import re, sys
path, secret = sys.argv[1], sys.argv[2]
with open(path) as f:
    lines = f.readlines()
found = False
for i, line in enumerate(lines):
    if line.startswith('JWT_SECRET='):
        lines[i] = f'JWT_SECRET={secret}\n'
        found = True
if not found:
    lines.append(f'JWT_SECRET={secret}\n')
with open(path, 'w') as f:
    f.writelines(lines)
PY
rm -f "$TMP"

echo "✓ JWT_SECRET yangilandi (eski .env zaxirasi yonida saqlandi)."
echo "  Endi barcha servislarni qayta ishga tushiring:"
echo "    docker compose up -d --force-recreate auth-service gateway-service order-service product-service"
echo "  Natija: barcha foydalanuvchilar qayta login qilishi kerak."
