# Release qo'llanmasi

## Versiyalash

| Komponent | Joy | Hozirgi |
|---|---|---|
| Desktop app | `desktop_app/composeApp/build.gradle.kts` → `packageVersion` | `1.1.0` |
| Mobile app | `mobile_app/app/build.gradle.kts` → `versionName` / `versionCode` | `1.2.0` / `3` |
| Backend | git tag + image teglari | `v2.5.0` |
| CHANGELOG | `CHANGELOG.md` | — |

## Release oldidan checklist

```bash
./mvnw -B -ntp test                                  # backend
cd desktop_app && ./gradlew :composeApp:jvmTest      # desktop
cd mobile_app  && ./gradlew :app:testDebugUnitTest :app:assembleDebug
docker compose -f docker-compose.yml config -q
docker compose -f docker-compose.yml -f docker-compose.prod.yml config -q   # DOMAIN bilan
```

## Release qadamlar

1. **CHANGELOG.md** ga versiyani yozing (Unreleased → `[2.5.0] — sana`).
2. Versiyalarni yangilang (yuqoridagi jadval).
3. Commit + tag:
   ```bash
   git add -A
   git commit -m "release: v2.5.0"
   git tag -a v2.5.0 -m "Release v2.5.0"
   git push origin master --tags
   ```
4. Tag push → `.github/workflows/release.yml` avtomatik:
   - 14 ta backend image'ni `ghcr.io/<owner>/mexa-<service>:v2.5.0` ga build & push
   - Desktop `.deb` ni yig'ib GitHub Release'ga ilova qiladi
5. Serverda deploy:
   ```bash
   git fetch --tags && git checkout v2.5.0
   docker compose -f docker-compose.yml -f docker-compose.prod.yml pull
   docker compose -f docker-compose.yml -f docker-compose.prod.yml up -d
   ```

## Mobile release APK

`assembleRelease` **keystore talab qiladi** (M-56: debug kalit bilan release taqiqlangan).

```bash
# bir marta: kalit yaratish (fayl git'ga tushmaydi)
keytool -genkeypair -v -keystore mobile_app/release-key.jks \
  -alias mexa -keyalg RSA -keysize 2048 -validity 10000 \
  -storepass '<parol>' -keypass '<parol>' \
  -dname "CN=Mexa,OU=Mobile,O=Mexa,L=Tashkent,C=UZ"

cp mobile_app/keystore.properties.example mobile_app/keystore.properties
# keystore.properties ichida parollarni to'ldiring

cd mobile_app
./gradlew :app:testDebugUnitTest :app:assembleDebug
# release: API_BASE_URL https:// bo'lishi shart (M-56)
./gradlew :app:assembleRelease -PAPI_BASE_URL=https://api.mexa.club/
# natija: app/build/outputs/apk/release/app-release.apk
```

Har releaseda `versionCode` ni oshiring (`mobile_app/app/build.gradle.kts`).

## Lokal release (registry'siz)

```bash
./scripts/release.sh 2.5.0
```

Skript:
- barcha image'larni build qiladi (`BUILD_NETWORK=host` bilan host tarmog'i orqali),
- `mexa/<service>:2.5.0` va `:latest` teglarini qo'yadi,
- imkon bo'lsa `.deb` yig'adi,
- keyingi qadamlar (tag/push) uchun buyruqlarni chop etadi.

## Rollback

```bash
git checkout v2.4.0
docker compose -f docker-compose.yml -f docker-compose.prod.yml up -d
```

Ma'lumotlar bazasi o'zgargan bo'lsa: `./docker/backup/pg-restore.sh <dump> <db> --yes`
(avval joriy holatdan yangi backup oling).

## Prod muhit talablari

- `.env`: `DOMAIN`, `JWT_SECRET`, `REDIS_PASSWORD`, `APP_INTERNAL_SECRET`,
  `APP_SWAGGER_PASSWORD`, `GRAFANA_ADMIN_PASSWORD`.
- Portlar: tashqariga faqat `80/443` (Caddy). Gateway/postgres/redis/MinIO — ichki.
- HTTPS: Caddy avtomatik sertifikat oladi (DNS domenni ko'rsatishi kerak).
- Observability: `-f docker-compose.observability.yml` bilan qo'shimcha ishga tushiriladi.
