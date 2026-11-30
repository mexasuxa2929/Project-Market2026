package mexa.club.orderservice.controller;

import mexa.club.orderservice.security.JwtRequestFilter;
import mexa.club.orderservice.security.JwtUtil;
import mexa.club.orderservice.service.OrderService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.UUID;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(AdminOrderController.class)
@AutoConfigureMockMvc(addFilters = false)
class AdminOrderControllerActiveCountWebMvcTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private OrderService orderService;

    @MockBean
    private JwtRequestFilter jwtRequestFilter;

    @MockBean
    private JwtUtil jwtUtil;

    @Test
    void activeCount_returnsCountForWarehouse() throws Exception {
        UUID warehouseId = UUID.randomUUID();
        when(orderService.activeOrdersCount(warehouseId)).thenReturn(12L);

        mockMvc.perform(get("/api/admin/orders/active-count")
                        .param("warehouseId", warehouseId.toString()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.count").value(12));
    }

    @Test
    void activeCount_withoutWarehouseId_returnsBadRequest() throws Exception {
        mockMvc.perform(get("/api/admin/orders/active-count"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void activeCount_withInvalidUuid_returnsBadRequest() throws Exception {
        mockMvc.perform(get("/api/admin/orders/active-count")
                        .param("warehouseId", "not-a-uuid"))
                .andExpect(status().isBadRequest());
    }
}
