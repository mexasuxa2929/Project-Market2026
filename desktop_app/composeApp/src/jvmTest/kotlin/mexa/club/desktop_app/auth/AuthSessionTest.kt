package mexa.club.desktop_app.auth

import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.io.File
import java.nio.file.Files
import java.util.Base64

/**
 * Login/logout sessiya holati: JWT payload'dan rol/username, `clear()` esa
 * ham xotirani, ham saqlangan tokenni tozalashi kerak.
 */
class AuthSessionTest {

    private lateinit var tempDir: File

    @Before
    fun setUp() {
        tempDir = Files.createTempDirectory("mexa-session-test").toFile()
        System.setProperty("mexa.token.dir", tempDir.absolutePath)
        // Legacy prefs migratsiyasi testni chalkashtirmasin.
        TokenStore.clear()
        AuthSession.clear()
    }

    @After
    fun tearDown() {
        AuthSession.clear()
        System.clearProperty("mexa.token.dir")
        tempDir.deleteRecursively()
    }

    @Test
    fun `setFromLogin parses roles and identity`() {
        val token = jwt(
            """{"roles":["ROLE_SUPER_ADMIN"],"username":"superadmin","userId":"11111111-1111-4111-8111-111111111111"}"""
        )

        AuthSession.setFromLogin(token, "refresh", "22222222-2222-4222-8222-222222222222", 900, rememberMe = false)

        assertTrue(AuthSession.isLoggedIn)
        assertTrue(AuthSession.isSuperAdmin)
        assertTrue(AuthSession.hasAdminAccess)
        assertEquals("superadmin", AuthSession.username)
        assertEquals("11111111-1111-4111-8111-111111111111", AuthSession.userId)
        assertEquals(listOf("ROLE_SUPER_ADMIN"), AuthSession.roles)
    }

    @Test
    fun `regular user has no admin access`() {
        val token = jwt("""{"roles":["ROLE_USER"],"username":"customer"}""")

        AuthSession.setFromLogin(token, "refresh", null, 900, rememberMe = false)

        assertTrue(AuthSession.isLoggedIn)
        assertFalse(AuthSession.isSuperAdmin)
        assertFalse(AuthSession.hasAdminAccess)
    }

    @Test
    fun `rememberMe persists the token`() {
        val token = jwt("""{"roles":["ROLE_ADMIN"],"username":"admin"}""")

        AuthSession.setFromLogin(token, "refresh-token", null, 900, rememberMe = true)

        assertEquals(token, TokenStore.loadAccess())
        assertEquals("refresh-token", TokenStore.loadRefresh())
    }

    @Test
    fun `clear resets memory and stored session`() {
        val token = jwt("""{"roles":["ROLE_ADMIN"],"username":"admin"}""")
        AuthSession.setFromLogin(token, "refresh-token", null, 900, rememberMe = true)

        AuthSession.clear()

        assertFalse(AuthSession.isLoggedIn)
        assertNull(AuthSession.username)
        assertTrue(AuthSession.roles.isEmpty())
        assertNull(TokenStore.loadAccess())
    }

    private fun jwt(payloadJson: String): String {
        val encoder = Base64.getUrlEncoder().withoutPadding()
        val header = encoder.encodeToString("""{"alg":"HS256","typ":"JWT"}""".toByteArray())
        val payload = encoder.encodeToString(payloadJson.toByteArray())
        return "$header.$payload.signature"
    }
}
