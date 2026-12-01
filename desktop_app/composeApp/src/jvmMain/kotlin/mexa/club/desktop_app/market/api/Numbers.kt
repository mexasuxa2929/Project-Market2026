package mexa.club.desktop_app.market.api

import java.math.BigDecimal

/**
 * Foydalanuvchi kiritgan sonlarni "lenient" parse qilish — UZ/RU klaviaturalarida
 * o'nlik vergul (`1,5`) odatiy. `toDoubleOrNull()` vergulda null qaytarib,
 * qiymat jimgina 0 bo'lib ketardi.
 */
fun String?.toDoubleLenient(): Double? = this
    ?.trim()
    ?.replace(',', '.')
    ?.takeIf { it.isNotEmpty() }
    ?.toDoubleOrNull()

fun String?.toIntLenient(): Int? = this
    ?.trim()
    ?.takeIf { it.isNotEmpty() }
    ?.toIntOrNull()

fun String?.toBigDecimalLenient(): BigDecimal? = this
    ?.trim()
    ?.replace(',', '.')
    ?.takeIf { it.isNotEmpty() }
    ?.let { runCatching { BigDecimal(it) }.getOrNull() }
