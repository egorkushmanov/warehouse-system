package com.warehouse.system.service.impl;

import com.warehouse.system.dto.common.PageResponse;
import com.warehouse.system.dto.reservation.ReservationRequest;
import com.warehouse.system.dto.reservation.ReservationResponse;
import com.warehouse.system.entity.Product;
import com.warehouse.system.entity.Reservation;
import com.warehouse.system.entity.ReservationStatus;
import com.warehouse.system.entity.Stock;
import com.warehouse.system.entity.User;
import com.warehouse.system.exception.InsufficientStockException;
import com.warehouse.system.exception.BadRequestException;
import com.warehouse.system.exception.NotFoundException;
import com.warehouse.system.repository.*;
import com.warehouse.system.service.ReservationService;
import com.warehouse.system.service.DiscountService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.math.BigDecimal;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class ReservationServiceImpl implements ReservationService {

    private final ReservationRepository reservationRepository;
    private final StockRepository stockRepository;
    private final ProductRepository productRepository;
    private final UserRepository userRepository;
    private final DiscountService discountService;

    @Override
    @Transactional
    public ReservationResponse reserveProduct(Long userId, ReservationRequest request) {
        log.info("Request to reserve {} units of product {} from warehouse {} by user {}",
                request.quantity(), request.productId(), request.warehouseId(), userId);

        Product product = productRepository.findById(request.productId())
                .orElseThrow(() -> new NotFoundException("Product not found: " + request.productId()));

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new NotFoundException("User not found: " + userId));

        Stock stock = stockRepository.findByProductIdAndWarehouseId(request.productId(), request.warehouseId())
                .orElseThrow(() -> new NotFoundException(
                        "Stock not found for product " + request.productId() + " in warehouse " + request.warehouseId()));

        if (stock.getQuantity() < request.quantity()) {
            log.error("Insufficient stock: available={}, requested={}", stock.getQuantity(), request.quantity());
            throw new InsufficientStockException("Not enough stock for product: " + product.getName());
        }

        stock.setQuantity(stock.getQuantity() - request.quantity());
        stockRepository.save(stock);
        BigDecimal unitPrice = discountService.calculateDiscountedPrice(product.getId());

        Reservation reservation = Reservation.builder()
                .user(user)
                .product(product)
                .stock(stock)
                .quantity(request.quantity())
                .status(ReservationStatus.PENDING)
                .unitPrice(unitPrice)
                .expiresAt(LocalDateTime.now().plusHours(24))
                .build();

        Reservation saved = reservationRepository.save(reservation);
        log.info("Successfully reserved. Reservation ID: {}", saved.getId());

        return mapToResponse(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<ReservationResponse> getAllReservations(Pageable pageable) {
        return PageResponse.of(reservationRepository.findAll(pageable).map(this::mapToResponse));
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<ReservationResponse> getMyReservations(Long userId, Pageable pageable) {
        return PageResponse.of(reservationRepository.findByUserId(userId, pageable).map(this::mapToResponse));
    }

    @Override
    @Transactional(readOnly = true)
    public ReservationResponse getReservation(Long reservationId, Long requestingUserId, boolean isAdmin) {
        Reservation reservation = findReservation(reservationId);
        if (!isAdmin && !reservation.getUser().getId().equals(requestingUserId)) {
            throw new AccessDeniedException("You can view only your own reservation");
        }
        return mapToResponse(reservation);
    }

    @Override
    @Transactional
    public ReservationResponse cancelReservation(Long reservationId, Long requestingUserId, boolean isAdmin) {
        Reservation reservation = findReservation(reservationId);
        if (!isAdmin && !reservation.getUser().getId().equals(requestingUserId)) {
            throw new AccessDeniedException("You can cancel only your own reservation");
        }
        ensurePending(reservation);

        restoreStock(reservation);
        reservation.setStatus(ReservationStatus.CANCELLED);
        return mapToResponse(reservationRepository.save(reservation));
    }

    @Override
    @Transactional
    public ReservationResponse completeReservation(Long reservationId) {
        Reservation reservation = findReservation(reservationId);
        ensurePending(reservation);
        if (!reservation.getExpiresAt().isAfter(LocalDateTime.now())) {
            throw new BadRequestException("Reservation has expired and cannot be completed");
        }

        reservation.setStatus(ReservationStatus.COMPLETED);
        return mapToResponse(reservationRepository.save(reservation));
    }

    @Override
    @Transactional
    public void processExpiredReservations() {
        log.info("Starting processing expired reservations");
        LocalDateTime now = LocalDateTime.now();
        long unlinkedReservations = reservationRepository.countByStatusAndExpiresAtBeforeAndStockIsNull(ReservationStatus.PENDING, now);
        if (unlinkedReservations > 0) {
            log.error("{} expired reservations have no stock reference and require manual migration", unlinkedReservations);
        }
        List<Reservation> expiredReservations = reservationRepository
                .findByStatusAndExpiresAtBeforeAndStockIsNotNull(ReservationStatus.PENDING, now);
        
        for (Reservation reservation : expiredReservations) {
            log.info("Processing expired reservation: {}", reservation.getId());
            
            restoreStock(reservation);
            reservation.setStatus(ReservationStatus.EXPIRED);
            reservationRepository.save(reservation);
        }
        log.info("Finished processing {} expired reservations", expiredReservations.size());
    }

    private ReservationResponse mapToResponse(Reservation reservation) {
        return ReservationResponse.builder()
                .id(reservation.getId())
                .userId(reservation.getUser().getId())
                .productId(reservation.getProduct().getId())
                .warehouseId(reservation.getStock() != null ? reservation.getStock().getWarehouse().getId() : null)
                .quantity(reservation.getQuantity())
                .status(reservation.getStatus())
                .expiresAt(reservation.getExpiresAt())
                .unitPrice(reservation.getUnitPrice())
                .totalPrice(calculateTotalPrice(reservation))
                .build();
    }

    private Reservation findReservation(Long reservationId) {
        return reservationRepository.findById(reservationId)
                .orElseThrow(() -> new NotFoundException("Reservation not found: " + reservationId));
    }

    private void ensurePending(Reservation reservation) {
        if (reservation.getStatus() != ReservationStatus.PENDING) {
            throw new BadRequestException("Reservation must be PENDING. Current status: " + reservation.getStatus());
        }
    }

    private void restoreStock(Reservation reservation) {
        Stock stock = reservation.getStock();
        if (stock == null) {
            throw new BadRequestException("Reservation has no stock reference and requires manual migration");
        }
        stock.setQuantity(stock.getQuantity() + reservation.getQuantity());
        stockRepository.save(stock);
    }

    private BigDecimal calculateTotalPrice(Reservation reservation) {
        if (reservation.getUnitPrice() == null) {
            return null;
        }
        return reservation.getUnitPrice().multiply(BigDecimal.valueOf(reservation.getQuantity()));
    }
}
