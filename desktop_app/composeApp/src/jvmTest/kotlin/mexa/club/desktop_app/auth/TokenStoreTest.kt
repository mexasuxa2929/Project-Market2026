package mexa.club.desktop_app.auth

import org.junit.AfterClass
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.BeforeClass
import org.junit.Test
import java.io.File
import java.nio.file.Files
import java.nio.file.attribute.PosixFilePermissions
import java.util.prefs.Preferences

/**
 * S-49 / M-13: sessiya tokenlarini shifrlangan faylga saqlash va tozalash.
 * Logout'dan keyin token qayta tiklanmasligi shu yerda kafolatlanadi.
 */
class TokenStoreTest {

    companion object {
        private lateinit var tempDir: File

        @JvmStatic
        @BeforeClass
        fun setUpClass() {
            tempDir = Files.createTempDirectory("mexa-token-test").toFile()
            System.setProperty("mexa.token.dir", tempDir.absolutePath)

            // Eski plaintext migratsiyasi testni chalkashtirmasin.
            val prefs = Preferences.userNodeForPackage(TokenStore::class.java)
            prefs.remove("auth_access_token")
            prefs.remove("auth_refresh_token")
            prefs.remove("auth_expires_at_ms")
            prefs.flush()
        }

        @JvmStatic
        @AfterClass
        fun tearDownClass() {
            System.clearProperty("mexa.token.dir")
            tempDir.deleteRecursively()
        }
    }

    @Before
    fun clearBeforeEach() {
        TokenStore.clear()
    }

    @Test
    fun `save then load returns the same tokens`() {
        TokenStore.save("access-1", "refresh-1", 900)

        assertEquals("access-1", TokenStore.loadAccess())
        assertEquals("refresh-1", TokenStore.loadRefresh())
        assertTrue(TokenStore.expiresAtMs() > System.currentTimeMillis())
    }

    @Test
    fun `fresh token is valid`() {
        TokenStore.save("access-2", "refresh-2", 900)

        assertTrue(TokenStore.isAccessValid())
    }

    @Test
    fun `expired token is not valid`() {
        TokenStore.save("access-3", "refresh-3", 0)

        assertFalse(TokenStore.isAccessValid())
    }

    @Test
    fun `clear removes the saved session`() {
        TokenStore.save("access-4", "refresh-4", 900)

        TokenStore.clear()

        assertNull(TokenStore.loadAccess())
        assertNull(TokenStore.loadRefresh())
        assertEquals(0L, TokenStore.expiresAtMs())
        assertFalse(TokenStore.isAccessValid())
    }

    @Test
    fun `token file is only readable by the owner`() {
        TokenStore.save("access-5", "refresh-5", 900)
        val dataFile = File(tempDir, ".sd")

        assertTrue(dataFile.exists())
        assertEquals(
            PosixFilePermissions.fromString("rw-------"),
            Files.getPosixFilePermissions(dataFile.toPath())
        )
    }
}
