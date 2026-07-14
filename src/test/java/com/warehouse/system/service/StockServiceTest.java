package com.warehouse.system.service;

import com.warehouse.system.dto.stock.StockMovementRequest;
import com.warehouse.system.dto.stock.StockResponse;
import com.warehouse.system.entity.*;
import com.warehouse.system.exception.InsufficientStockException;
import com.warehouse.system.exception.NotFoundException;
import com.warehouse.system.repository.*;
import com.warehouse.system.service.impl.StockServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class StockServiceTest {

    @Mock private StockRepository stockRepository;
    @Mock private StockMovementRepository stockMovementRepository;
    @Mock private ProductRepository productRepository;
    @Mock private WarehouseRepository warehouseRepository;
    @Mock private UserRepository userRepository;

    @InjectMocks private StockServiceImpl stockService;

    @Test
    void registerMovement_Success() {
        StockMovementRequest request = new StockMovementRequest(1L, 1L, MovementType.IN, 5, "Comment");
        Product product = Product.builder().id(1L).build();
        Warehouse warehouse = Warehouse.builder().id(1L).build();
        User user = User.builder().email("admin@shop.com").build();
        Stock stock = Stock.builder().product(product).warehouse(warehouse).quantity(10).build();

        when(productRepository.findById(1L)).thenReturn(Optional.of(product));
        when(warehouseRepository.findById(1L)).thenReturn(Optional.of(warehouse));
        when(userRepository.findByEmail("admin@shop.com")).thenReturn(Optional.of(user));
        when(stockRepository.findByProductIdAndWarehouseId(1L, 1L)).thenReturn(Optional.of(stock));
        when(stockMovementRepository.save(any(StockMovement.class))).thenAnswer(i -> i.getArguments()[0]);

        var response = stockService.registerMovement(request, "admin@shop.com");

        assertEquals(15, stock.getQuantity());
        assertEquals(MovementType.IN, response.type());
        verify(stockRepository).save(stock);
    }

    @Test
    void applyMovement_InsufficientStock_ThrowsException() {
        Stock stock = Stock.builder().quantity(5).build();
        
        assertThrows(InsufficientStockException.class, () -> {
            // Need to make applyMovement accessible or test via registerMovement
            // For now, testing through registerMovement
            StockMovementRequest request = new StockMovementRequest(1L, 1L, MovementType.OUT, 10, "Comment");
            Product product = Product.builder().id(1L).build();
            Warehouse warehouse = Warehouse.builder().id(1L).build();
            User user = User.builder().email("user@shop.com").build();
            
            when(productRepository.findById(1L)).thenReturn(Optional.of(product));
            when(warehouseRepository.findById(1L)).thenReturn(Optional.of(warehouse));
            when(userRepository.findByEmail("user@shop.com")).thenReturn(Optional.of(user));
            when(stockRepository.findByProductIdAndWarehouseId(1L, 1L)).thenReturn(Optional.of(stock));
            
            stockService.registerMovement(request, "user@shop.com");
        });
    }
}
