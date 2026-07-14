package com.warehouse.system.repository;

import com.warehouse.system.entity.Reservation;
import com.warehouse.system.entity.ReservationStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface ReservationRepository extends JpaRepository<Reservation, Long> {
    Page<Reservation> findByUserId(Long userId, Pageable pageable);
    List<Reservation> findByStatusAndExpiresAtBeforeAndStockIsNotNull(ReservationStatus status, LocalDateTime time);
    long countByStatusAndExpiresAtBeforeAndStockIsNull(ReservationStatus status, LocalDateTime time);
}
