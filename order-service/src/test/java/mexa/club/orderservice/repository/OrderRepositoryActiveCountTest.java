package mexa.club.orderservice.repository;

import mexa.club.orderservice.entity.Order;
import mexa.club.orderservice.entity.OrderItem;
import mexa.club.orderservice.entity.OrderStatus;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * M-... / warehouse badge: faol buyurtmalar soni haqiqiy PostgreSQL'da
 * tekshiriladi — CANCELLED, DELIVERED, REFUNDED hisobga olinmaydi va
 * bitta order bir nechta item bilan faqat bir marta sanaladi.
 */
@DataJpaTest(properties = {
        "spring.jpa.hibernate.ddl-auto=create-drop",
        "spring.flyway.enabled=false"
})
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@Testcontainers
class OrderRepositoryActiveCountTest {

    private static final List<OrderStatus> EXCLUDED =
            List.of(OrderStatus.CANCELLED, OrderStatus.DELIVERED, OrderStatus.REFUNDED);

    @Container
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:16-alpine");

    @DynamicPropertySource
    static void datasource(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", postgres::getJdbcUrl);
        registry.add("spring.datasource.username", postgres::getUsername);
        registry.add("spring.datasource.password", postgres::getPassword);
    }

    @Autowired
    private OrderRepository orderRepository;

    @Test
    void countActiveByWarehouse_excludesFinishedStatuses() {
        UUID warehouseId = UUID.randomUUID();

        orderRepository.save(order(OrderStatus.PENDING, warehouseId));
        orderRepository.save(order(OrderStatus.CONFIRMED, warehouseId));
        orderRepository.save(order(OrderStatus.SHIPPED, warehouseId));
        orderRepository.save(order(OrderStatus.DELIVERED, warehouseId));
        orderRepository.save(order(OrderStatus.CANCELLED, warehouseId));
        orderRepository.save(order(OrderStatus.REFUNDED, warehouseId));

        assertEquals(3, orderRepository.countActiveByWarehouse(warehouseId, EXCLUDED));
    }

    @Test
    void countActiveByWarehouse_countsOrderWithSeveralItemsOnce() {
        UUID warehouseId = UUID.randomUUID();
        Order order = order(OrderStatus.PENDING, warehouseId);
        addItem(order, warehouseId);
        addItem(order, warehouseId);
        orderRepository.save(order);

        assertEquals(1, orderRepository.countActiveByWarehouse(warehouseId, EXCLUDED));
    }

    @Test
    void countActiveByWarehouse_ignoresOtherWarehouses() {
        UUID warehouseId = UUID.randomUUID();
        UUID otherWarehouseId = UUID.randomUUID();

        orderRepository.save(order(OrderStatus.PENDING, warehouseId));
        orderRepository.save(order(OrderStatus.PENDING, otherWarehouseId));

        assertEquals(1, orderRepository.countActiveByWarehouse(warehouseId, EXCLUDED));
    }

    private static Order order(OrderStatus status, UUID warehouseId) {
        Order order = new Order();
        order.setOrderNumber("TEST-" + UUID.randomUUID().toString().substring(0, 8));
        order.setUserId(UUID.randomUUID());
        order.setStatus(status);
        order.setSubtotal(BigDecimal.TEN);
        order.setTotalAmount(BigDecimal.TEN);
        addItem(order, warehouseId);
        return order;
    }

    private static void addItem(Order order, UUID warehouseId) {
        OrderItem item = new OrderItem();
        item.setOrder(order);
        item.setProductId(UUID.randomUUID());
        item.setWarehouseId(warehouseId);
        item.setProductName("Test product");
        item.setQuantity(1);
        item.setUnitPrice(BigDecimal.TEN);
        item.setSubtotal(BigDecimal.TEN);
        order.getItems().add(item);
    }
}
