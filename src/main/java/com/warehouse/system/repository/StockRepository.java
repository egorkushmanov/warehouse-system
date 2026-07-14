package com.warehouse.system.repository;

import com.warehouse.system.entity.Stock;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface StockRepository extends JpaRepository<Stock, Long> {
    Optional<Stock> findByProductIdAndWarehouseId(Long productId, Long warehouseId);
    Page<Stock> findByProductIdAndWarehouseId(Long productId, Long warehouseId, Pageable pageable);
    Page<Stock> findByWarehouseId(Long warehouseId, Pageable pageable);
    Page<Stock> findByProductId(Long productId, Pageable pageable);
    List<Stock> findByProductId(Long productId);
}
