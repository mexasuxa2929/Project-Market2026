package mexa.club.desktop_app.localization

import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.LocalDate

class AppDateTest {

    private val iso = "2026-11-24T14:30:00"

    @Test
    fun `uzbek short month and time`() {
        assertEquals("24 noy, 14:30", formatLocalizedDateTime(iso, AppLanguage.UZ))
    }

    @Test
    fun `russian short month and time`() {
        assertEquals("24 ноя, 14:30", formatLocalizedDateTime(iso, AppLanguage.RU))
    }

    @Test
    fun `english short month and time`() {
        assertEquals("24 Nov, 14:30", formatLocalizedDateTime(iso, AppLanguage.EN))
    }

    @Test
    fun `include year uses full month name`() {
        assertEquals("24 noyabr 2026, 14:30", formatLocalizedDateTime(iso, AppLanguage.UZ, includeYear = true))
        assertEquals("24 ноября 2026, 14:30", formatLocalizedDateTime(iso, AppLanguage.RU, includeYear = true))
    }

    @Test
    fun `timeFirst puts time before date`() {
        assertEquals("14:30 / 24 noy", formatLocalizedDateTime(iso, AppLanguage.UZ, timeFirst = true))
    }

    @Test
    fun `date only input is supported`() {
        assertEquals("24 noy", formatLocalizedDate("2026-11-24", AppLanguage.UZ))
        assertEquals("24 Nov", formatLocalizedDate("2026-11-24", AppLanguage.EN))
    }

    @Test
    fun `long date includes weekday`() {
        val date = LocalDate.of(2026, 11, 24)
        assertEquals("24 noyabr 2026, seshanba", formatLocalizedDateLong(date, AppLanguage.UZ))
        assertEquals("24 November 2026, Tuesday", formatLocalizedDateLong(date, AppLanguage.EN))
        assertEquals("24 ноября 2026, вторник", formatLocalizedDateLong(date, AppLanguage.RU))
    }

    @Test
    fun `invalid input falls back to original`() {
        assertEquals("not-a-date", formatLocalizedDateTime("not-a-date", AppLanguage.UZ))
        assertEquals("nope", formatLocalizedDate("nope", AppLanguage.UZ))
    }
}
