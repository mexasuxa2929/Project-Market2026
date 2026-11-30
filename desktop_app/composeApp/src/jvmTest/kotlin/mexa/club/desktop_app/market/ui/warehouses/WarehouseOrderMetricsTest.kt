package mexa.club.desktop_app.market.ui.warehouses

import org.junit.Assert.assertEquals
import org.junit.Test

/**
 * Ombor "Buyurtmalar" badge'i: faol buyurtmalar soni.
 * Tugatilgan statuslar (CANCELLED/DELIVERED/REFUNDED) sanalmaydi.
 */
class WarehouseOrderMetricsTest {

    @Test
    fun `finished statuses are not counted`() {
        val orders = listOf(
            order("PENDING"),
            order("CONFIRMED"),
            order("SHIPPED"),
            order("DELIVERED"),
            order("CANCELLED"),
            order("REFUNDED"),
        )

        assertEquals(3, activeOrdersFallback(orders))
    }

    @Test
    fun `status comparison is case insensitive`() {
        val orders = listOf(order("pending"), order("delivered"), order("Cancelled"))

        assertEquals(1, activeOrdersFallback(orders))
    }

    @Test
    fun `empty order list gives zero`() {
        assertEquals(0, activeOrdersFallback(emptyList()))
    }

    @Test
    fun `unknown status is treated as active`() {
        assertEquals(2, activeOrdersFallback(listOf(order("PROCESSING"), order("CUSTOM"))))
    }

    private fun order(status: String) = WarehouseOrder(
        id = "id-$status",
        orderNumber = "#$status",
        status = status,
        totalAmount = 10.0,
        currency = "UZS",
        createdAt = "2026-11-30 10:00",
        itemCount = 1,
    )
}
