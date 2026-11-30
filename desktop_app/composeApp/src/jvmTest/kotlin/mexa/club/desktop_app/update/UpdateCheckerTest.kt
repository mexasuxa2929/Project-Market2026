package mexa.club.desktop_app.update

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class UpdateCheckerTest {

    @Test
    fun `higher patch is newer`() {
        assertTrue(UpdateChecker.isNewer("1.1.1", "1.1.0"))
    }

    @Test
    fun `same version is not newer`() {
        assertFalse(UpdateChecker.isNewer("1.1.0", "1.1.0"))
        assertFalse(UpdateChecker.isNewer("v1.1.0", "1.1.0"))
    }

    @Test
    fun `minor and major comparisons`() {
        assertTrue(UpdateChecker.isNewer("1.2.0", "1.1.9"))
        assertTrue(UpdateChecker.isNewer("2.0.0", "1.99.99"))
        assertFalse(UpdateChecker.isNewer("1.9.9", "1.10.0"))
    }

    @Test
    fun `pre-release suffix is ignored`() {
        assertTrue(UpdateChecker.isNewer("1.2.0-beta", "1.1.0"))
        assertFalse(UpdateChecker.isNewer("1.1.0-rc1", "1.1.0"))
    }
}
