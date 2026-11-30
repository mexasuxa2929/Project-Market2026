# Desktop arxitekturasi va texnik qarz

## Tuzilma

```
desktop_app/composeApp/src/jvmMain/kotlin/mexa/club/desktop_app/
├── auth/            # login, tokenlar, sessiya, Google OAuth
├── market/api/      # ApiClient, SSE hub, JSON yordamchilar
├── market/session/  # gateway sessiyasi, gate
├── market/ui/       # ekranlar, dialoglar, komponentlar, tema
├── localization/    # AppStrings, AppDate, til boshqaruvi
├── settings/        # AppPreferences
├── update/          # UpdateChecker
├── CrashLogger.kt
└── main.kt
```

## Ma'lum texnik qarz (P2)

### 1. Katta fayllar

| Fayl | Hajm | Muammo |
|---|---|---|
| `market/ui/warehouses/WarehouseDetailScreen.kt` | ~150 KB, 43 funksiya | bitta faylda 6 tab + dialoglar |
| `market/ui/products/EditProductDialog.kt` | ~136 KB | 4 tab + rasm/narx mantiqi |
| `market/ui/products/AddProductDialog.kt` | ~90 KB | 4 tab |
| `localization/AppStrings.kt` | ~89 KB | 282 kalit × 3 til |

**Reja:** har tabni alohida faylga ajratish:
```
warehouses/
├── WarehouseDetailScreen.kt      # faqat layout + tab switch
├── tabs/StockTab.kt
├── tabs/LowStockTab.kt
├── tabs/HistoryTab.kt
├── tabs/OrdersTab.kt
├── tabs/LotsTab.kt
├── tabs/ProfitTab.kt
└── WarehouseDetailModels.kt      # DetailData, WarehouseOrder, helperlar
```
Xuddi shu usul `EditProductDialog`/`AddProductDialog` uchun (`tabs/` papkasi).
Har ajratishdan keyin `compileKotlinJvm` + qo'lda smoke test.

### 2. Qo'lda JSON parsing

Hozir javoblar `JsonObject` + `stringField()` bilan o'qiladi (DTO yo'q).
Afzalligi: tez; kamchiligi: typo/xato compile vaqtida bilinmaydi.

**Reja (bosqichma-bosqich):**
1. Yangi endpointlar uchun `@Serializable` DTO yozish (`kotlinx.serialization` allaqachon bor).
2. Eng ko'p ishlatiladigan 5 endpointni ko'chirish:
   orders, products, warehouses, deliveries, users.
3. `ApiClient` ga `suspend inline fun <reified T> getAs(...)` qo'shish.
4. Eski parserlarni bosqichma-bosqich olib tashlash.

**Qoida:** yangi kodda `JsonObject` o'rniga DTO ishlatilsin.

### 3. Testlar

46 test (auth, api helperlar, sanalar, crash, update, i18n, badge).
Qamrov hali past: ekranlar va `market/session` testlanmagan.
Yangi sof funksiyalar uchun test majburiy (CI `jvmTest` ishlatadi).

## Crash va yangilanish

- **Crash log:** `~/.mexa/crash/crash-<sana>-<thread>.log` (oxirgi 10 tasi).
- **Update check:** ishga tushishda GitHub Releases API bir marta tekshiriladi;
  yangi versiya bo'lsa yuqorida banner + "Yuklab olish" havolasi.
  Avtomatik o'rnatish yo'q (kelajakda jpackage updater bilan).
