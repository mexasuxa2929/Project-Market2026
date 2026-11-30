package mexa.club.desktop_app.localization

import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/**
 * I18n qarzini nazorat qiladi: kodda qattiq yozilgan `Text("...")` matnlari
 * ko'payib ketmasligi kerak. Yangi matn qo'shishda `AppStrings` (yoki `AppStrings.t`)
 * ishlatilsin.
 *
 * Baseline'ni faqat matnlarni lokalizatsiya qilib kamaytirganda yangilang.
 */
class LocalizationDebtTest {

    private val baseline = 390

    @Test
    fun `hardcoded Text literals do not grow`() {
        val root = sourceRoot()
        val regex = Regex("""Text\(\s*"((?:[^"\\$]|\\.){3,})"""")
        var total = 0
        root.walkTopDown()
            .filter { it.isFile && it.extension == "kt" && !it.path.endsWith("localization/AppStrings.kt") }
            .forEach { file -> total += regex.findAll(file.readText()).count() }

        assertTrue(
            "Qattiq yozilgan Text() matnlari: $total (baseline $baseline). " +
                "Yangi matnlarni AppStrings.t(lang, \"...\") orqali qo'shing.",
            total <= baseline,
        )
    }

    @Test
    fun `all three languages have the same number of string branches`() {
        val appStrings = sourceRoot().resolve("mexa/club/desktop_app/localization/AppStrings.kt")
        assertTrue("AppStrings.kt topilmadi: ${appStrings.absolutePath}", appStrings.isFile)
        val text = appStrings.readText()
        val uz = Regex("""AppLanguage\.UZ\s*->""").findAll(text).count()
        val ru = Regex("""AppLanguage\.RU\s*->""").findAll(text).count()
        val en = Regex("""AppLanguage\.EN\s*->""").findAll(text).count()

        assertTrue("UZ($uz) va RU($ru) branch soni teng emas", uz == ru)
        assertTrue("UZ($uz) va EN($en) branch soni teng emas", uz == en)
    }

    private fun sourceRoot(): File {
        var dir: File? = File(System.getProperty("user.dir")).absoluteFile
        repeat(5) {
            val candidate = File(dir, "src/jvmMain/kotlin")
            if (candidate.isDirectory) return candidate
            dir = dir?.parentFile
        }
        error("src/jvmMain/kotlin topilmadi. cwd=${File(".").absolutePath}")
    }
}
