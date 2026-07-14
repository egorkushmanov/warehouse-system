package com.warehouse.system.service;

import com.warehouse.system.dto.common.PageResponse;
import com.warehouse.system.dto.reservation.ReservationRequest;
import com.warehouse.system.dto.reservation.ReservationResponse;
import org.springframework.data.domain.Pageable;

public interface ReservationService {
    ReservationResponse reserveProduct(Long userId, ReservationRequest request);
    ReservationResponse getReservation(Long reservationId, Long requestingUserId, boolean isAdmin);
    PageResponse<ReservationResponse> getAllReservations(Pageable pageable);
    PageResponse<ReservationResponse> getMyReservations(Long userId, Pageable pageable);
    ReservationResponse cancelReservation(Long reservationId, Long requestingUserId, boolean isAdmin);
    ReservationResponse completeReservation(Long reservationId);
    void processExpiredReservations();
}
