# Desktop app (Compose Multiplatform)

## Ishga tushirish

```bash
cd desktop_app
./gradlew :composeApp:run
```

- JDK 17 talab qilinadi (`org.gradle.java.home` `gradle.properties` da).
- Server manzili: `~/.config` prefs yoki default `http://127.0.0.1:8080`
  (`AppPreferences`). `http://` faqat loopback uchun ruxsat.

## Testlar

```bash
./gradlew :composeApp:jvmTest
```

Qamrov:
| Test | Nima tekshiradi |
|---|---|
| `TokenStoreTest` | Shifrlangan sessiya saqlash/o'chirish, fayl ruxsatlari `rw-------` |
| `AuthSessionTest` | JWT rol/username parsing, `clear()` xotira + diskni tozalashi |
| `WarehouseOrderMetricsTest` | Badge uchun faol buyurtmalar (CANCELLED/DELIVERED/REFUNDED chiqariladi) |
| `AuditActionLabelsTest` | Audit amal nomlari |

## Sessiya va logout

- Tokenlar **AES-256-GCM** bilan shifrlanadi: `~/.mexa/.sd`, kalit `~/.mexa/.sk` (`0600`).
- `Logout` → `AuthSession.clear()` → `.sd` o'chiriladi; qayta ishga tushirishda login ekrani.
- Testlarda `-Dmexa.token.dir=<tmp>` bilan izolyatsiya qilinadi.

## Ombor badge'i

`DetailTab.ORDERS` badge'i backend'dagi
`GET /api/admin/orders/active-count?warehouseId=...` dan oladi.
Endpoint bo'lmasa — `activeOrdersFallback()` joriy sahifadagi faol buyurtmalarni sanaydi
(faol = `CANCELLED`, `DELIVERED`, `REFUNDED` emas).

## Xarita (JCEF)

- `JcefMapView` Chromium Embedded Framework orqali Google Maps'ni ko'rsatadi.
- Kalit: `GOOGLE_MAPS_API_KEY` env yoki loyiha ildizidagi `.env`.
- Xatolar JS tomonda ushlanadi va foydalanuvchiga `map-error` banneri chiqadi
  (kalit/internet yo'qligi).

## Paketlash

```bash
./gradlew :composeApp:packageDeb      # Linux
./gradlew :composeApp:packageMsi      # Windows
./gradlew :composeApp:packageDmg      # macOS
```

- Versiya: `composeApp/build.gradle.kts` → `packageVersion` (hozir `1.1.0`).
- Natija: `composeApp/build/compose/binaries/main/deb/*.deb`.
- `.deb` uchun `fakeroot` kerak: `sudo apt-get install -y fakeroot`.
- Paketlashsiz tekshirish: `./gradlew :composeApp:createDistributable`
  (`composeApp/build/compose/binaries/main/app/`).

## Accessibility (AT-SPI)

- `libatk-wrapper-java` o'rnatilgan bo'lsa, `jvmArgs` avtomatik qo'shiladi va
  wrapper runtime classpath'ga kiradi.
- Cheklov: Ubuntu'da `java-atk-wrapper` JDK 17+ bilan to'liq ishlamaydi
  (`/etc/java-17-openjdk/accessibility.properties` da o'chirilgan). Shuning uchun
  Java oynasi AT-SPI daraxtida ko'rinmasligi mumkin — bu JDK/ATK muammosi, ilova xatosi emas.
