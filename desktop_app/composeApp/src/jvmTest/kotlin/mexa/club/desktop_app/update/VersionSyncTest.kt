package mexa.club.desktop_app.update

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Test
import java.io.File

/**
 * `packageVersion` (build.gradle.kts) va `UpdateChecker.CURRENT_VERSION`
 * doim bir xil bo'lishi kerak — aks holda update banner noto'g'ri ishlaydi.
 */
class VersionSyncTest {

    @Test
    fun `package version matches update checker version`() {
        val gradle = File("build.gradle.kts")
        assertTrueFile(gradle)
        val match = Regex("""packageVersion\s*=\s*"([^"]+)"""")
            .find(gradle.readText())
        assertNotNull("packageVersion topilmadi", match)
        assertEquals(UpdateChecker.CURRENT_VERSION, match!!.groupValues[1])
    }

    private fun assertTrueFile(file: File) {
        org.junit.Assert.assertTrue("Fayl topilmadi: ${file.absolutePath}", file.isFile)
    }
}
