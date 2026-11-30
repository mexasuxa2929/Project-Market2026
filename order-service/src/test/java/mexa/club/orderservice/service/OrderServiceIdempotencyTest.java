package mexa.club.orderservice.service;

import mexa.club.orderservice.entity.Order;
import mexa.club.orderservice.entity.OrderStatus;
import mexa.club.orderservice.exception.OrderServiceException;
import mexa.club.orderservice.repository.OrderRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * M-16 idempotency va ombor badge'i uchun faol buyurtmalar hisobi.
 */
@ExtendWith(MockitoExtension.class)
class OrderServiceIdempotencyTest {

    @Mock
    private OrderRepository orderRepository;

    @Mock
    private OrderNumberService orderNumberService;

    @InjectMocks
    private OrderService orderService;

    @Test
    void create_withDuplicateIdempotencyKey_returnsConflict() {
        UUID userId = UUID.randomUUID();
        when(orderRepository.findByUserIdAndIdempotencyKey(userId, "same-key"))
                .thenReturn(Optional.of(new Order()));

        OrderServiceException ex = assertThrows(OrderServiceException.class,
                () -> orderService.create(userId, null, "same-key"));

        assertEquals(HttpStatus.CONFLICT, ex.getStatus());
        assertEquals("DUPLICATE_ORDER", ex.getCode());
    }

    @Test
    void create_withTooLongIdempotencyKey_returnsBadRequest() {
        UUID userId = UUID.randomUUID();
        String key = "x".repeat(65);

        OrderServiceException ex = assertThrows(OrderServiceException.class,
                () -> orderService.create(userId, null, key));

        assertEquals(HttpStatus.BAD_REQUEST, ex.getStatus());
        assertEquals("IDEMPOTENCY_KEY_TOO_LONG", ex.getCode());
    }

    @Test
    void create_withoutUserId_returnsUnauthorized() {
        OrderServiceException ex = assertThrows(OrderServiceException.class,
                () -> orderService.create(null, null, "key"));

        assertEquals(HttpStatus.UNAUTHORIZED, ex.getStatus());
    }

    @Test
    void activeOrdersCount_excludesFinishedStatuses() {
        UUID warehouseId = UUID.randomUUID();
        when(orderRepository.countActiveByWarehouse(eq(warehouseId), anyList())).thenReturn(7L);

        assertEquals(7L, orderService.activeOrdersCount(warehouseId));

        @SuppressWarnings("unchecked")
        ArgumentCaptor<List<OrderStatus>> captor = ArgumentCaptor.forClass(List.class);
        verify(orderRepository).countActiveByWarehouse(eq(warehouseId), captor.capture());
        assertEquals(List.of(OrderStatus.CANCELLED, OrderStatus.DELIVERED, OrderStatus.REFUNDED),
                captor.getValue());
    }
}
