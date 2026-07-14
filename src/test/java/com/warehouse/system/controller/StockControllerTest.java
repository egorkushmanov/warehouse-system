package com.warehouse.system.controller;

import com.warehouse.system.dto.common.PageResponse;
import com.warehouse.system.dto.stock.StockMovementRequest;
import com.warehouse.system.dto.stock.StockMovementResponse;
import com.warehouse.system.entity.MovementType;
import com.warehouse.system.service.StockService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;

import com.warehouse.system.dto.stock.StockResponse;
import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class StockControllerTest {

    @Mock private StockService stockService;
    @InjectMocks private StockController stockController;

    @Test
    void getStock() {
        when(stockService.getStock(null, null, Pageable.unpaged()))
                .thenReturn(PageResponse.<StockResponse>builder()
                        .content(List.of()).page(0).size(20).totalElements(0).totalPages(0).last(true).build());
        var response = stockController.getStock(null, null, Pageable.unpaged());
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
    }

    @Test
    void registerMovement() {
        StockMovementRequest request = new StockMovementRequest(1L, 1L, MovementType.IN, 5, "test");
        StockMovementResponse resp = StockMovementResponse.builder()
                .id(1L).type(MovementType.IN).createdAt(LocalDateTime.now()).build();
        Authentication auth = mock(Authentication.class);
        when(auth.getName()).thenReturn("admin@shop.com");
        when(stockService.registerMovement(request, "admin@shop.com")).thenReturn(resp);

        var response = stockController.registerMovement(request, auth);
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        assertThat(response.getBody().type()).isEqualTo(MovementType.IN);
    }

    @Test
    void getMovementHistory() {
        StockMovementResponse resp = StockMovementResponse.builder()
                .id(1L).type(MovementType.IN).createdAt(LocalDateTime.now()).build();
        when(stockService.getMovementHistory(eq(1L), any(Pageable.class)))
                .thenReturn(PageResponse.<StockMovementResponse>builder()
                        .content(List.of(resp)).page(0).size(1).totalElements(1).totalPages(1).last(true).build());
        var response = stockController.getMovementHistory(1L, Pageable.unpaged());
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
    }
}
