package com.warehouse.system.controller;

import com.warehouse.system.dto.common.PageResponse;
import com.warehouse.system.dto.stock.StockMovementRequest;
import com.warehouse.system.dto.stock.StockMovementResponse;
import com.warehouse.system.dto.stock.StockResponse;
import com.warehouse.system.service.StockService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@Tag(name = "Stock", description = "Warehouse stock levels and movements (incoming/outgoing)")
@RestController
@RequestMapping("/api/stock")
@RequiredArgsConstructor
public class StockController {

    private final StockService stockService;

    @Operation(summary = "Get stock levels", description = "Returns paginated stock levels, optionally filtered by product and/or warehouse (public)")
    @GetMapping
    public ResponseEntity<PageResponse<StockResponse>> getStock(
            @RequestParam(required = false) Long productId,
            @RequestParam(required = false) Long warehouseId,
            @PageableDefault(size = 20) Pageable pageable) {
        return ResponseEntity.ok(stockService.getStock(productId, warehouseId, pageable));
    }

    @Operation(summary = "Register stock movement", description = "Registers an IN or OUT movement and updates stock quantity (ADMIN/MANAGER)")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    @PostMapping("/movements")
    public ResponseEntity<StockMovementResponse> registerMovement(
            @Valid @RequestBody StockMovementRequest request,
            Authentication authentication) {
        StockMovementResponse response = stockService.registerMovement(request, authentication.getName());
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @Operation(summary = "Get movement history", description = "Returns paginated movement history for a specific stock item (ADMIN/MANAGER)")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    @GetMapping("/{stockId}/movements")
    public ResponseEntity<PageResponse<StockMovementResponse>> getMovementHistory(
            @PathVariable Long stockId,
            @PageableDefault(size = 20) Pageable pageable) {
        return ResponseEntity.ok(stockService.getMovementHistory(stockId, pageable));
    }
}
