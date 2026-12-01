package mexa.club.desktop_app.market.api

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.math.BigDecimal

class NumbersTest {

    @Test
    fun `comma decimal is parsed as double`() {
        assertEquals(1.5, "1,5".toDoubleLenient())
        assertEquals(2.75, " 2,75 ".toDoubleLenient())
    }

    @Test
    fun `dot and integer are parsed`() {
        assertEquals(2.5, "2.5".toDoubleLenient())
        assertEquals(10.0, "10".toDoubleLenient())
    }

    @Test
    fun `blank and garbage return null`() {
        assertNull("".toDoubleLenient())
        assertNull("   ".toDoubleLenient())
        assertNull(null.toDoubleLenient())
        assertNull("abc".toDoubleLenient())
        assertNull("1.2.3".toDoubleLenient())
    }

    @Test
    fun `int lenient only accepts whole numbers`() {
        assertEquals(12, "12".toIntLenient())
        assertEquals(12, " 12 ".toIntLenient())
        assertNull("12.5".toIntLenient())
        assertNull("abc".toIntLenient())
    }

    @Test
    fun `big decimal lenient`() {
        assertEquals(BigDecimal("1.5"), "1,5".toBigDecimalLenient())
        assertEquals(BigDecimal("1000"), "1000".toBigDecimalLenient())
        assertNull("x".toBigDecimalLenient())
    }
}
