package com.warehouse.system.service;

import com.warehouse.system.dto.stock.StockMovementRequest;
import com.warehouse.system.dto.stock.StockResponse;
import com.warehouse.system.entity.*;
import com.warehouse.system.exception.NotFoundException;
import com.warehouse.system.repository.*;
import com.warehouse.system.service.impl.StockServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class StockServiceExtendedTest {

    @Mock private StockRepository stockRepository;
    @Mock private StockMovementRepository stockMovementRepository;
    @Mock private ProductRepository productRepository;
    @Mock private WarehouseRepository warehouseRepository;
    @Mock private UserRepository userRepository;

    @InjectMocks private StockServiceImpl stockService;

    @Test
    void getStock_AllNull_ReturnsAll() {
        PageRequest pageable = PageRequest.of(0, 20);
        when(stockRepository.findAll(pageable)).thenReturn(Page.empty());
        stockService.getStock(null, null, pageable);
    }

    @Test
    void getStock_WithProductId() {
        PageRequest pageable = PageRequest.of(0, 20);
        when(stockRepository.findByProductId(1L, pageable)).thenReturn(Page.empty());
        stockService.getStock(1L, null, pageable);
    }

    @Test
    void getStock_WithWarehouseId() {
        PageRequest pageable = PageRequest.of(0, 20);
        when(stockRepository.findByWarehouseId(1L, pageable)).thenReturn(Page.empty());
        stockService.getStock(null, 1L, pageable);
    }

    @Test
    void getStock_WithBoth() {
        PageRequest pageable = PageRequest.of(0, 20);
        when(stockRepository.findByProductIdAndWarehouseId(1L, 1L, pageable)).thenReturn(Page.empty());
        stockService.getStock(1L, 1L, pageable);
    }

    @Test
    void registerMovement_ProductNotFound_ThrowsNotFound() {
        StockMovementRequest request = new StockMovementRequest(99L, 1L, MovementType.IN, 5, "test");
        when(productRepository.findById(99L)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> stockService.registerMovement(request, "admin@shop.com"))
                .isInstanceOf(NotFoundException.class);
    }

    @Test
    void registerMovement_WarehouseNotFound_ThrowsNotFound() {
        StockMovementRequest request = new StockMovementRequest(1L, 99L, MovementType.IN, 5, "test");
        when(productRepository.findById(1L)).thenReturn(Optional.of(Product.builder().id(1L).build()));
        when(warehouseRepository.findById(99L)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> stockService.registerMovement(request, "admin@shop.com"))
                .isInstanceOf(NotFoundException.class);
    }

    @Test
    void registerMovement_CreatesNewStockWhenNotFound() {
        StockMovementRequest request = new StockMovementRequest(1L, 1L, MovementType.IN, 5, "new stock");
        Product product = Product.builder().id(1L).name("Test").build();
        Warehouse warehouse = Warehouse.builder().id(1L).name("Main").build();
        User user = User.builder().email("admin@shop.com").build();
        Stock newStock = Stock.builder().product(product).warehouse(warehouse).quantity(0).build();

        when(productRepository.findById(1L)).thenReturn(Optional.of(product));
        when(warehouseRepository.findById(1L)).thenReturn(Optional.of(warehouse));
        when(userRepository.findByEmail("admin@shop.com")).thenReturn(Optional.of(user));
        when(stockRepository.findByProductIdAndWarehouseId(1L, 1L)).thenReturn(Optional.empty());
        when(stockRepository.save(any(Stock.class))).thenAnswer(inv -> inv.getArgument(0));
        when(stockMovementRepository.save(any(StockMovement.class))).thenAnswer(inv -> inv.getArgument(0));

        var response = stockService.registerMovement(request, "admin@shop.com");

        assertThat(response.quantity()).isEqualTo(5);
        verify(stockRepository, times(2)).save(any(Stock.class));
    }

    @Test
    void registerMovement_UserNotFound_ThrowsNotFound() {
        StockMovementRequest request = new StockMovementRequest(1L, 1L, MovementType.IN, 5, "test");
        when(productRepository.findById(1L)).thenReturn(Optional.of(Product.builder().id(1L).build()));
        when(warehouseRepository.findById(1L)).thenReturn(Optional.of(Warehouse.builder().id(1L).build()));
        when(userRepository.findByEmail("unknown@shop.com")).thenReturn(Optional.empty());
        assertThatThrownBy(() -> stockService.registerMovement(request, "unknown@shop.com"))
                .isInstanceOf(NotFoundException.class);
    }

    @Test
    void getMovementHistory_ReturnsPagedMovements() {
        PageRequest pageable = PageRequest.of(0, 20);
        Stock stock = Stock.builder().id(1L).build();
        StockMovement movement = StockMovement.builder()
                .id(1L).stock(stock).type(MovementType.IN).quantity(5)
                .createdBy(User.builder().email("user@shop.com").build())
                .build();
        when(stockMovementRepository.findByStockIdOrderByCreatedAtDesc(1L, pageable))
                .thenReturn(new PageImpl<>(List.of(movement)));
        var result = stockService.getMovementHistory(1L, pageable);
        assertThat(result.content()).hasSize(1);
    }
}
