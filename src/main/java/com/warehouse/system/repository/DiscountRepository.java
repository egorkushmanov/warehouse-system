package com.warehouse.system.repository;

import com.warehouse.system.entity.Discount;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

@Repository
public interface DiscountRepository extends JpaRepository<Discount, Long> {
    @Query("SELECT d FROM Discount d WHERE d.product.id = :productId AND :now BETWEEN d.startDate AND d.endDate")
    Optional<Discount> findActiveDiscount(@Param("productId") Long productId, @Param("now") LocalDateTime now);

    @Query("SELECT CASE WHEN COUNT(d) > 0 THEN true ELSE false END FROM Discount d " +
            "WHERE d.product.id = :productId AND (:excludeId IS NULL OR d.id <> :excludeId) " +
            "AND d.startDate < :endDate AND d.endDate > :startDate")
    boolean existsOverlappingDiscount(@Param("productId") Long productId,
                                      @Param("startDate") LocalDateTime startDate,
                                      @Param("endDate") LocalDateTime endDate,
                                      @Param("excludeId") Long excludeId);

    @Query("SELECT d FROM Discount d WHERE d.product.id IN :productIds " +
            "AND :now BETWEEN d.startDate AND d.endDate")
    List<Discount> findActiveDiscounts(@Param("productIds") Collection<Long> productIds,
                                       @Param("now") LocalDateTime now);
}
