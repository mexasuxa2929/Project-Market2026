# Operatsion qo'llanma (production)

## 1. Observability — Prometheus + Grafana

Barcha servislar `micrometer-registry-prometheus` va
`micrometer-tracing-bridge-brave` bilan jihozlangan:

- Metrikalar: `http://<service>:<port>/actuator/prometheus`
- `traceId` / `spanId` loglarda avtomatik ko'rinadi (W3C propagation gateway → servislar)
- Umumiy `application` tegi barcha metrikalarga qo'shiladi

Ishga tushirish:

```bash
docker compose -f docker-compose.yml -f docker-compose.observability.yml up -d
```

| Xizmat | Manzil |
|---|---|
| Prometheus | http://127.0.0.1:9090 |
| Grafana | http://127.0.0.1:3000 (`GRAFANA_ADMIN_USER` / `GRAFANA_ADMIN_PASSWORD`) |

Dashboard avtomatik provisioning qilinadi: **Mexa Market — Overview**
(up, req/s, p95 latency, JVM heap, 5xx, HikariCP).

Sampling darajasi: `TRACING_SAMPLING_PROBABILITY` (default `1.0`; prod'da `0.1` tavsiya).

## 2. HTTPS (Caddy)

```bash
# .env: DOMAIN=market.example.com
docker compose -f docker-compose.yml -f docker-compose.prod.yml up -d
```

- Caddy 80/443 ni egallaydi, TLS sertifikatni avtomatik oladi
- `gateway-service` tashqi porti yopiladi (faqat Caddy orqali)
- Xavfsizlik headerlari: HSTS, X-Frame-Options, nosniff, Referrer-Policy

Lokal sinov (domen bo'lmasa `DOMAIN=localhost`, Caddy ichki CA beradi).

## 3. Backup / Restore

```bash
# Zaxira (barcha DB'lar, custom format + SHA256)
./docker/backup/pg-backup.sh

# Cron (har kuni 02:00)
0 2 * * * cd /opt/project && ./docker/backup/pg-backup.sh >> /var/log/mexa-backup.log 2>&1
```

- `BACKUP_DIR` (default `./backups`), `BACKUP_RETENTION_DAYS` (default 7)
- MinIO'ga yuklash: host'da `mc alias set` qilib `MINIO_BACKUP_ALIAS` bering.

Tiklash (diqqat: baza to'liq almashtiriladi):

```bash
./docker/backup/pg-restore.sh backups/20261130-020000/auth_db.dump auth_db --yes
```

**Restore mashqi:** har chorakda alohida muhitda sinab ko'rish tavsiya etiladi.

## 4. JWT secret rotatsiyasi

```bash
./docker/rotate-jwt-secret.sh
docker compose up -d --force-recreate auth-service gateway-service \
  order-service product-service delivery-service payment-service
```

Natija: barcha tokenlar bekor bo'ladi — foydalanuvchilar qayta login qiladi.
Eski `.env` avtomatik `.bak.<timestamp>` nusxasi bilan saqlanadi.

## 5. Majburiy secretlar

Compose quyidagilarsiz ishga tushmaydi (`:?` bilan tekshiriladi):

| O'zgaruvchi | Izoh |
|---|---|
| `JWT_SECRET` | barcha servislar uchun umumiy, ≥32 bayt |
| `REDIS_PASSWORD` | gateway rate-limit va auth sessiyalari |
| `APP_INTERNAL_SECRET` | servislararo internal API |
| `APP_SWAGGER_PASSWORD` | swagger basic auth |
| `GRAFANA_ADMIN_PASSWORD` | faqat observability overlay bilan |

Qo'shimcha tavsiya: `.env` faylini secrets manager (Vault/1Password/SOPS) bilan boshqaring,
git'ga hech qachon qo'shmang.

## 6. CORS

- Gateway: `GATEWAY_CORS_ALLOWED_ORIGIN_1` / `_2` yoki `GATEWAY_CORS_ALLOWED_ORIGINS`
  (wildcard taqiqlangan — sozlanmasa start bo'lmaydi).
- Servislar: `CORS_ALLOWED_ORIGINS` (vergul bilan), default
  `http://localhost:3000,http://localhost:5173`.

## 7. Swagger

Default holatda o'chirilgan (`APP_SWAGGER_ENABLED=false`).
Faqat ichki muhitda yoqing; prod'da reverse proxy orqasida ham ochmang.

## 8. Health / readiness

```bash
curl -s http://localhost:8080/actuator/health
for p in 8081 8083 8084 8085 8087 8088 8089 8090 8091 8092 8094 8095 8096; do
  printf "%s " "$p"; curl -s -o /dev/null -w "%{http_code}\n" "http://localhost:$p/actuator/health"
done
```

## 9. Desktop crash loglari

Ilova ushlanmagan xatoni `~/.mexa/crash/crash-<sana>-<thread>.log` ga yozadi
(oxirgi 10 tasi saqlanadi). Foydalanuvchidan shu faylni so'rab olish mumkin:

```bash
ls -lt ~/.mexa/crash | head
```

## 10. Desktop yangilanishini tekshirish

Ilova ishga tushganda GitHub Releases'dagi oxirgi versiyani bir marta tekshiradi
(`UpdateChecker`). Yangi versiya bo'lsa yuqorida banner chiqadi va
"Yuklab olish" sahifasini ochadi. Tarmoq bo'lmasa — jim o'tkazib yuboriladi.
