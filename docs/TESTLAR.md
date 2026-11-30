# Testlarni ishga tushirish

## Backend (Maven)

```bash
./mvnw -B -ntp test                 # barcha modullar
./mvnw -B -ntp -pl order-service -am test
```

- `order-service` repository testlari **Testcontainers** orqali haqiqiy
  PostgreSQL (`postgres:16-alpine`) ishlatadi — Docker ishlab turishi shart.
- Docker 29+ (API >= 1.40) uchun `order-service/pom.xml` da
  `docker.api.version=1.43` o'rnatilgan. Eski Docker'da:
  ```bash
  ./mvnw -pl order-service -am test -Ddocker.api.version=1.41
  ```
- Test natijalari: `*/target/surefire-reports/`.

## Desktop (Gradle)

```bash
cd desktop_app
./gradlew :composeApp:jvmTest
```

- `TokenStoreTest` vaqtinchalik katalog ishlatadi
  (`-Dmexa.token.dir=...`), real `~/.mexa` ga tegmaydi.
- Hisobot: `composeApp/build/test-results/jvmTest/`.

## CI

`.github/workflows/ci.yml`:

| Job | Nima qiladi |
|---|---|
| `backend` | `./mvnw test` (Testcontainers bilan) + failure'da hisobot |
| `desktop` | `compileKotlinJvm` + `jvmTest` |
| `mobile` | `compileDebugKotlin` |
| `compose-config` | `docker compose config -q` (ikkala fayl) |

## Qamrov (2026-11-30)

| Modul | Testlar |
|---|---|
| auth-service | 14 |
| product-service | 11 |
| gateway-service | 8 |
| order-service | 12 |
| delivery-service | 17 |
| payment-service | 6 |
| warehouse (root) | 9 |
| desktop_app | 13 |
