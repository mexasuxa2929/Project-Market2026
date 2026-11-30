package mexa.club.desktop_app.localization

import mexa.club.desktop_app.settings.AppPreferences
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.OffsetDateTime
import java.time.ZoneId
import java.time.ZonedDateTime

/**
 * Sanalarni tanlangan tilga mos formatlaydi (UZ/RU/EN).
 * Ilgari hamma joyda `Locale.ENGLISH` ishlatilardi — UZ/RU foydalanuvchi
 * inglizcha oy nomlarini ko'rardi.
 */
internal fun currentAppLanguage(): AppLanguage =
    AppLanguage.entries.firstOrNull { it.name == AppPreferences.languageCode } ?: AppLanguage.UZ

private val UZ_MONTHS_SHORT = listOf(
    "yanv", "fev", "mar", "apr", "may", "iyn", "iyl", "avg", "sen", "okt", "noy", "dek",
)
private val UZ_MONTHS_FULL = listOf(
    "yanvar", "fevral", "mart", "aprel", "may", "iyun",
    "iyul", "avgust", "sentabr", "oktabr", "noyabr", "dekabr",
)
private val RU_MONTHS_SHORT = listOf(
    "янв", "фев", "мар", "апр", "мая", "июн", "июл", "авг", "сен", "окт", "ноя", "дек",
)
private val RU_MONTHS_FULL = listOf(
    "января", "февраля", "марта", "апреля", "мая", "июня",
    "июля", "августа", "сентября", "октября", "ноября", "декабря",
)
private val EN_MONTHS_SHORT = listOf(
    "Jan", "Feb", "Mar", "Apr", "May", "Jun", "Jul", "Aug", "Sep", "Oct", "Nov", "Dec",
)
private val EN_MONTHS_FULL = listOf(
    "January", "February", "March", "April", "May", "June",
    "July", "August", "September", "October", "November", "December",
)

private val UZ_WEEKDAYS = listOf(
    "dushanba", "seshanba", "chorshanba", "payshanba", "juma", "shanba", "yakshanba",
)
private val RU_WEEKDAYS = listOf(
    "понедельник", "вторник", "среда", "четверг", "пятница", "суббота", "воскресенье",
)
private val EN_WEEKDAYS = listOf(
    "Monday", "Tuesday", "Wednesday", "Thursday", "Friday", "Saturday", "Sunday",
)

private fun monthName(lang: AppLanguage, month: Int, full: Boolean): String = when (lang) {
    AppLanguage.UZ -> if (full) UZ_MONTHS_FULL[month - 1] else UZ_MONTHS_SHORT[month - 1]
    AppLanguage.RU -> if (full) RU_MONTHS_FULL[month - 1] else RU_MONTHS_SHORT[month - 1]
    AppLanguage.EN -> if (full) EN_MONTHS_FULL[month - 1] else EN_MONTHS_SHORT[month - 1]
}

private fun weekdayName(lang: AppLanguage, dayOfWeek: Int): String = when (lang) {
    AppLanguage.UZ -> UZ_WEEKDAYS[dayOfWeek - 1]
    AppLanguage.RU -> RU_WEEKDAYS[dayOfWeek - 1]
    AppLanguage.EN -> EN_WEEKDAYS[dayOfWeek - 1]
}

private fun parseZoned(iso: String): ZonedDateTime? = runCatching {
    val s = iso.trim()
    if (s.isEmpty()) return null
    when {
        s.length == 10 && s[4] == '-' ->
            LocalDate.parse(s).atStartOfDay(ZoneId.systemDefault())
        s.contains("T") && !s.contains("+") && !s.endsWith("Z") ->
            LocalDateTime.parse(s).atZone(ZoneId.systemDefault())
        else -> OffsetDateTime.parse(s).atZoneSameInstant(ZoneId.systemDefault())
    }
}.getOrNull()

/** "24 noy, 14:30" yoki `timeFirst` bo'lsa "14:30 / 24 noy"; `includeYear` bilan yil qo'shiladi. */
fun formatLocalizedDateTime(
    iso: String,
    lang: AppLanguage = currentAppLanguage(),
    includeYear: Boolean = false,
    timeFirst: Boolean = false,
): String {
    val dt = parseZoned(iso) ?: return iso
    val datePart = buildString {
        append(dt.dayOfMonth).append(' ')
        append(monthName(lang, dt.monthValue, full = includeYear))
        if (includeYear) append(' ').append(dt.year)
    }
    val timePart = "%02d:%02d".format(dt.hour, dt.minute)
    return if (timeFirst) "$timePart / $datePart" else "$datePart, $timePart"
}

/** "24 noy" / "24 noyabr 2026". */
fun formatLocalizedDate(
    iso: String,
    lang: AppLanguage = currentAppLanguage(),
    includeYear: Boolean = false,
): String {
    val dt = parseZoned(iso) ?: return iso.take(10)
    return buildString {
        append(dt.dayOfMonth).append(' ')
        append(monthName(lang, dt.monthValue, full = includeYear))
        if (includeYear) append(' ').append(dt.year)
    }
}

/** "24 noyabr 2026, seshanba" — boshqaruv paneli sarlavhasi uchun. */
fun formatLocalizedDateLong(date: LocalDate, lang: AppLanguage = currentAppLanguage()): String =
    buildString {
        append(date.dayOfMonth).append(' ')
        append(monthName(lang, date.monthValue, full = true))
        append(' ').append(date.year)
        append(", ").append(weekdayName(lang, date.dayOfWeek.value))
    }
