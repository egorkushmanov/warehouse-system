package com.warehouse.system.service;

import com.warehouse.system.dto.common.PageResponse;
import com.warehouse.system.dto.stock.StockMovementRequest;
import com.warehouse.system.dto.stock.StockMovementResponse;
import com.warehouse.system.dto.stock.StockResponse;
import org.springframework.data.domain.Pageable;

public interface StockService {
    PageResponse<StockResponse> getStock(Long productId, Long warehouseId, Pageable pageable);
    StockMovementResponse registerMovement(StockMovementRequest request, String actingUserEmail);
    PageResponse<StockMovementResponse> getMovementHistory(Long stockId, Pageable pageable);
}
