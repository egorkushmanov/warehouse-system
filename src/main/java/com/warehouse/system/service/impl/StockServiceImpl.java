package com.warehouse.system.service.impl;

import com.warehouse.system.dto.common.PageResponse;
import com.warehouse.system.dto.stock.StockMovementRequest;
import com.warehouse.system.dto.stock.StockMovementResponse;
import com.warehouse.system.dto.stock.StockResponse;
import com.warehouse.system.entity.*;
import com.warehouse.system.exception.InsufficientStockException;
import com.warehouse.system.exception.NotFoundException;
import com.warehouse.system.repository.*;
import com.warehouse.system.service.StockService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
public class StockServiceImpl implements StockService {

    private final StockRepository stockRepository;
    private final StockMovementRepository stockMovementRepository;
    private final ProductRepository productRepository;
    private final WarehouseRepository warehouseRepository;
    private final UserRepository userRepository;

    @Override
    @Transactional(readOnly = true)
    public PageResponse<StockResponse> getStock(Long productId, Long warehouseId, Pageable pageable) {
        Page<Stock> page;
        if (productId != null && warehouseId != null) {
            page = stockRepository.findByProductIdAndWarehouseId(productId, warehouseId, pageable);
        } else if (productId != null) {
            page = stockRepository.findByProductId(productId, pageable);
        } else if (warehouseId != null) {
            page = stockRepository.findByWarehouseId(warehouseId, pageable);
        } else {
            page = stockRepository.findAll(pageable);
        }
        return PageResponse.of(page.map(this::toStockResponse));
    }

    @Override
    @Transactional
    public StockMovementResponse registerMovement(StockMovementRequest request, String userEmail) {
        Product product = productRepository.findById(request.productId())
                .orElseThrow(() -> new NotFoundException("Product not found with id: " + request.productId()));
        Warehouse warehouse = warehouseRepository.findById(request.warehouseId())
                .orElseThrow(() -> new NotFoundException("Warehouse not found with id: " + request.warehouseId()));
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new NotFoundException("User not found: " + userEmail));

        Stock stock = stockRepository.findByProductIdAndWarehouseId(product.getId(), warehouse.getId())
                .orElseGet(() -> stockRepository.save(Stock.builder()
                        .product(product)
                        .warehouse(warehouse)
                        .quantity(0)
                        .build()));

        applyMovement(stock, request.type(), request.quantity());

        StockMovement movement = StockMovement.builder()
                .stock(stock)
                .type(request.type())
                .quantity(request.quantity())
                .comment(request.comment())
                .createdBy(user)
                .build();
        
        return toMovementResponse(stockMovementRepository.save(movement));
    }

    private void applyMovement(Stock stock, MovementType type, int quantity) {
        if (type == MovementType.IN) {
            stock.setQuantity(stock.getQuantity() + quantity);
        } else {
            if (stock.getQuantity() < quantity) {
                throw new InsufficientStockException("Not enough stock");
            }
            stock.setQuantity(stock.getQuantity() - quantity);
        }
        stockRepository.save(stock);
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<StockMovementResponse> getMovementHistory(Long stockId, Pageable pageable) {
        return PageResponse.of(stockMovementRepository.findByStockIdOrderByCreatedAtDesc(stockId, pageable).map(this::toMovementResponse));
    }

    private StockResponse toStockResponse(Stock stock) {
        return StockResponse.builder()
                .id(stock.getId())
                .productId(stock.getProduct().getId())
                .productName(stock.getProduct().getName())
                .warehouseId(stock.getWarehouse().getId())
                .warehouseName(stock.getWarehouse().getName())
                .quantity(stock.getQuantity())
                .build();
    }

    private StockMovementResponse toMovementResponse(StockMovement movement) {
        return StockMovementResponse.builder()
                .id(movement.getId())
                .stockId(movement.getStock().getId())
                .type(movement.getType())
                .quantity(movement.getQuantity())
                .comment(movement.getComment())
                .createdByEmail(movement.getCreatedBy().getEmail())
                .createdAt(movement.getCreatedAt())
                .build();
    }
}
