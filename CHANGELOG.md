# Changelog

Barcha muhim o'zgarishlar shu faylda. Format: [Keep a Changelog](https://keepachangelog.com/),
versiyalash: [SemVer](https://semver.org/).

## [2.5.0] — 2026-11-30

### Qo'shildi
- **Observability**: barcha servislarda Prometheus metrikalari (`/actuator/prometheus`),
  `traceId`/`spanId` (Micrometer Tracing + Brave), `application` tegi.
- **Grafana + Prometheus** overlay (`docker-compose.observability.yml`) va
  "Mexa Market — Overview" dashboard (6 panel).
- **HTTPS**: Caddy reverse proxy (`docker-compose.prod.yml`), avtomatik TLS,
  xavfsizlik headerlari, gateway faqat ichki tarmoqda.
- **Backup**: `pg-backup.sh` / `pg-restore.sh` (11 baza, SHA256, retention, MinIO opsiyasi).
- **JWT rotatsiya**: `docker/rotate-jwt-secret.sh`.
- Ombor tafsilotida **faol buyurtmalar badge'i** (`/api/admin/orders/active-count`),
  eski backend uchun fallback.
- Desktop: `AuthSessionTest`, `WarehouseOrderMetricsTest`, `TokenStoreTest`.
- Backend: order/auth/gateway testlari (Testcontainers + PostgreSQL).
- Desktop `.deb` paketlash (versiya `1.1.0`), CI'da `packageDeb`.

### O'zgartirildi
- CORS: 11 servisdagi wildcard olib tashlandi → `CORS_ALLOWED_ORIGINS`.
- `GlobalExceptionHandler`: yetishmayotgan/noto'g'ri param endi **400** (avval 500).
- Mobile: versiya `1.2.0` (versionCode 3).
- CI: 4 xil compose konfiguratsiyasi validatsiyasi, test hisobotlari, DEB paket.

### P2 (texnik qarz)
- **Crash reporting**: `CrashLogger` — ushlanmagan xatolar `~/.mexa/crash/` ga (oxirgi 10 ta).
- **Update check**: GitHub Releases'dan yangi versiya tekshiriladi, banner + yuklab olish havolasi.
- **Testlar**: 23 → 46 (API JSON helperlar, sanalar, crash, update, versiya sinxroni).
- **Fayl validatsiyasi**: brend/kategoriya/mahsulot rasmlarida tur va hajm bo'yicha
  foydalanuvchiga xabar (avval jimgina rad etilardi).
- `docs/ARCHITECTURE.md` — katta fayllarni ajratish va JSON→DTO rejasi.

### Tuzatildi
- Desktop: stale response race — tez filtr/qidiruvda eski so'rov javobi yangi
  ro'yxatni bosib ketardi (Orders/Delivery/Audit/Notifications/Warehouses/Users).
- Desktop: o'nlik vergul (`1,5`) parse qilinadi — vazn/o'lcham/narx/sanash
  miqdori endi 0 bo'lib qolmaydi.
- Desktop P0: mahsulot "Qayta urinish" tugmasi, JCEF init startup bloki,
  soxta error/profile UI olib tashlandi.
- Desktop P1: sanalar UZ/RU/EN bo'yicha formatlanadi (`formatLocalizedDateTime`);
  debug `println`lar tozalandi; Reports dashboard va xarita xatolari endi ko'rsatiladi;
  interaktiv ikonkalarga `contentDescription` qo'shildi.
- i18n regressiya testi (`LocalizationDebtTest`) — hardcoded matnlar o'sishi nazoratda.
- Mobile **release build**: `proguard-rules.pro` dagi `-optimizations` sintaksis xatosi
  (R8 `minifyReleaseWithR8` da yiqilardi) tuzatildi; `assembleRelease` endi ishlaydi.
- Mobile: release uchun configuration cache o'chirildi (signing script bilan mos emas).
- `.env` build kontekstidan chiqarildi.

### Xavfsizlik
- `.dockerignore` ga `.env` qo'shildi — maxfiy kalitlar build kontekstiga tushmaydi.
- Compose'da majburiy secretlar (`JWT_SECRET`, `REDIS_PASSWORD`, `APP_INTERNAL_SECRET`,
  `APP_SWAGGER_PASSWORD`, `GRAFANA_ADMIN_PASSWORD`).

## [2.4.0] — 2026-10-15

- Audit 1–6 bosqichlari (M-*, O-*, S-*, mobile M-55..M-59).
- Desktop: token refresh, SSE, pagination, global search, EN lokalizatsiya,
  analytics/promotions/groups/search-ops ekranlari.
- Delivery pricing, security audit tuzatishlari.
