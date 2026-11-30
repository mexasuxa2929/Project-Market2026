package mexa.club.orderservice.repository;

import mexa.club.orderservice.entity.Order;
import mexa.club.orderservice.entity.OrderItem;
import mexa.club.orderservice.entity.OrderStatus;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

import java.math.BigDecimal;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * M-16: Idempotency-Key bo'yicha mavjud orderni topish (user + key juftligi).
 */
@DataJpaTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:orderiddb;DB_CLOSE_DELAY=-1;MODE=PostgreSQL",
        "spring.datasource.driver-class-name=org.h2.Driver",
        "spring.jpa.hibernate.ddl-auto=create-drop",
        "spring.jpa.database-platform=org.hibernate.dialect.H2Dialect",
        "spring.flyway.enabled=false"
})
class OrderRepositoryIdempotencyTest {

    @Autowired
    private OrderRepository orderRepository;

    @Test
    void findByUserIdAndIdempotencyKey_returnsStoredOrder() {
        UUID userId = UUID.randomUUID();
        orderRepository.save(order(userId, "key-123"));

        Optional<Order> found = orderRepository.findByUserIdAndIdempotencyKey(userId, "key-123");

        assertTrue(found.isPresent());
        assertEquals("key-123", found.get().getIdempotencyKey());
    }

    @Test
    void findByUserIdAndIdempotencyKey_isScopedToUser() {
        UUID owner = UUID.randomUUID();
        orderRepository.save(order(owner, "shared-key"));

        assertTrue(orderRepository
                .findByUserIdAndIdempotencyKey(UUID.randomUUID(), "shared-key")
                .isEmpty());
    }

    private static Order order(UUID userId, String idempotencyKey) {
        Order order = new Order();
        order.setOrderNumber("TEST-" + UUID.randomUUID().toString().substring(0, 8));
        order.setUserId(userId);
        order.setIdempotencyKey(idempotencyKey);
        order.setStatus(OrderStatus.PENDING);
        order.setSubtotal(BigDecimal.TEN);
        order.setTotalAmount(BigDecimal.TEN);

        OrderItem item = new OrderItem();
        item.setOrder(order);
        item.setProductId(UUID.randomUUID());
        item.setWarehouseId(UUID.randomUUID());
        item.setProductName("Test product");
        item.setQuantity(1);
        item.setUnitPrice(BigDecimal.TEN);
        item.setSubtotal(BigDecimal.TEN);
        order.getItems().add(item);
        return order;
    }
}
