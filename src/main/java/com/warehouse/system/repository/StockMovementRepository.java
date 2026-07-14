package com.warehouse.system.repository;

import com.warehouse.system.entity.StockMovement;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface StockMovementRepository extends JpaRepository<StockMovement, Long> {
    Page<StockMovement> findByStockIdOrderByCreatedAtDesc(Long stockId, Pageable pageable);
}
