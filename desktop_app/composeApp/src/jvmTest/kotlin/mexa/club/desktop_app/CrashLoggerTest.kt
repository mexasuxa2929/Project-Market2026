package mexa.club.desktop_app

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.nio.file.Files

class CrashLoggerTest {

    @Test
    fun `crash log contains thread error and stack trace`() {
        val dir = Files.createTempDirectory("mexa-crash-test").toFile()
        try {
            val file = CrashLogger.write(
                Thread.currentThread(),
                IllegalStateException("test-boom"),
                dir,
                now = 1_700_000_000_000L,
            )

            assertTrue("log fayl yaratilmadi", file.exists())
            val text = file.readText()
            assertTrue(text.contains("thread=${Thread.currentThread().name}"))
            assertTrue(text.contains("IllegalStateException"))
            assertTrue(text.contains("test-boom"))
            assertTrue(text.contains("CrashLoggerTest"))
        } finally {
            dir.deleteRecursively()
        }
    }

    @Test
    fun `only ten newest crash logs are kept`() {
        val dir = Files.createTempDirectory("mexa-crash-prune").toFile()
        try {
            repeat(13) { i ->
                CrashLogger.write(
                    Thread.currentThread(),
                    RuntimeException("e$i"),
                    dir,
                    now = 1_700_000_000_000L + i * 1_000L,
                )
            }
            val logs = dir.listFiles { f -> f.isFile && f.name.startsWith("crash-") } ?: emptyArray()
            assertEquals(10, logs.size)
        } finally {
            dir.deleteRecursively()
        }
    }
}
