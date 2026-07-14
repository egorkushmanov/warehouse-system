package com.warehouse.system.service;

import com.warehouse.system.dto.reservation.ReservationRequest;
import com.warehouse.system.dto.reservation.ReservationResponse;
import com.warehouse.system.entity.*;
import com.warehouse.system.exception.BadRequestException;
import com.warehouse.system.exception.InsufficientStockException;
import com.warehouse.system.repository.*;
import com.warehouse.system.service.impl.ReservationServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.access.AccessDeniedException;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ReservationServiceExtendedTest {

    @Mock private ReservationRepository reservationRepository;
    @Mock private StockRepository stockRepository;
    @Mock private ProductRepository productRepository;
    @Mock private UserRepository userRepository;
    @Mock private DiscountService discountService;

    @InjectMocks private ReservationServiceImpl reservationService;

    @Test
    void getReservation_AsOwner_Success() {
        Reservation reservation = Reservation.builder()
                .id(1L).user(User.builder().id(1L).build())
                .product(Product.builder().id(1L).build())
                .stock(Stock.builder().warehouse(Warehouse.builder().id(1L).build()).build())
                .status(ReservationStatus.PENDING)
                .quantity(2)
                .unitPrice(new BigDecimal("10.00"))
                .expiresAt(LocalDateTime.now().plusHours(1))
                .build();
        when(reservationRepository.findById(1L)).thenReturn(Optional.of(reservation));

        ReservationResponse response = reservationService.getReservation(1L, 1L, false);

        assertThat(response.id()).isEqualTo(1L);
    }

    @Test
    void getReservation_AsOtherUser_ThrowsAccessDenied() {
        Reservation reservation = Reservation.builder()
                .id(1L).user(User.builder().id(1L).build()).build();
        when(reservationRepository.findById(1L)).thenReturn(Optional.of(reservation));

        assertThatThrownBy(() -> reservationService.getReservation(1L, 2L, false))
                .isInstanceOf(AccessDeniedException.class);
    }

    @Test
    void getReservation_AsAdmin_AlwaysAllowed() {
        Reservation reservation = Reservation.builder()
                .id(1L).user(User.builder().id(1L).build())
                .product(Product.builder().id(1L).build())
                .stock(Stock.builder().warehouse(Warehouse.builder().id(1L).build()).build())
                .status(ReservationStatus.PENDING)
                .quantity(1)
                .expiresAt(LocalDateTime.now().plusHours(1))
                .build();
        when(reservationRepository.findById(1L)).thenReturn(Optional.of(reservation));

        ReservationResponse response = reservationService.getReservation(1L, 99L, true);

        assertThat(response).isNotNull();
    }

    @Test
    void cancelReservation_AlreadyCompleted_ThrowsBadRequest() {
        Reservation reservation = Reservation.builder()
                .id(1L).user(User.builder().id(1L).build())
                .status(ReservationStatus.COMPLETED).build();
        when(reservationRepository.findById(1L)).thenReturn(Optional.of(reservation));

        assertThatThrownBy(() -> reservationService.cancelReservation(1L, 1L, true))
                .isInstanceOf(BadRequestException.class);
    }

    @Test
    void completeReservation_Expired_ThrowsBadRequest() {
        Reservation reservation = Reservation.builder()
                .id(1L).status(ReservationStatus.PENDING)
                .expiresAt(LocalDateTime.now().minusHours(1))
                .build();
        when(reservationRepository.findById(1L)).thenReturn(Optional.of(reservation));

        assertThatThrownBy(() -> reservationService.completeReservation(1L))
                .isInstanceOf(BadRequestException.class);
    }

    @Test
    void completeReservation_AlreadyCompleted_ThrowsBadRequest() {
        Reservation reservation = Reservation.builder()
                .id(1L).status(ReservationStatus.COMPLETED).build();
        when(reservationRepository.findById(1L)).thenReturn(Optional.of(reservation));

        assertThatThrownBy(() -> reservationService.completeReservation(1L))
                .isInstanceOf(BadRequestException.class);
    }

    @Test
    void processExpiredReservations_RestoresStockAndMarksExpired() {
        Warehouse warehouse = Warehouse.builder().id(1L).build();
        Stock stock = Stock.builder().id(1L).product(Product.builder().id(1L).build()).warehouse(warehouse).quantity(5).build();
        Reservation expired = Reservation.builder()
                .id(1L).stock(stock).quantity(3).status(ReservationStatus.PENDING)
                .expiresAt(LocalDateTime.now().minusHours(1))
                .user(User.builder().id(1L).build())
                .product(Product.builder().id(1L).build())
                .build();
        when(reservationRepository.countByStatusAndExpiresAtBeforeAndStockIsNull(eq(ReservationStatus.PENDING), any(LocalDateTime.class))).thenReturn(0L);
        when(reservationRepository.findByStatusAndExpiresAtBeforeAndStockIsNotNull(eq(ReservationStatus.PENDING), any(LocalDateTime.class)))
                .thenReturn(List.of(expired));

        reservationService.processExpiredReservations();

        assertThat(stock.getQuantity()).isEqualTo(8);
        assertThat(expired.getStatus()).isEqualTo(ReservationStatus.EXPIRED);
        verify(reservationRepository).save(expired);
        verify(stockRepository).save(stock);
    }

    @Test
    void processExpiredReservations_WithUnlinkedReservations_LogsWarning() {
        when(reservationRepository.countByStatusAndExpiresAtBeforeAndStockIsNull(eq(ReservationStatus.PENDING), any(LocalDateTime.class))).thenReturn(1L);
        when(reservationRepository.findByStatusAndExpiresAtBeforeAndStockIsNotNull(eq(ReservationStatus.PENDING), any(LocalDateTime.class)))
                .thenReturn(List.of());

        reservationService.processExpiredReservations();

        verify(reservationRepository, never()).save(any());
    }

    @Test
    void reserveProduct_InsufficientStock_ThrowsException() {
        ReservationRequest request = new ReservationRequest(1L, 2L, 15);
        Product product = Product.builder().id(1L).name("Test").build();
        User user = User.builder().id(1L).build();
        Stock stock = Stock.builder().product(product).warehouse(Warehouse.builder().id(2L).build()).quantity(10).build();

        when(productRepository.findById(1L)).thenReturn(Optional.of(product));
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(stockRepository.findByProductIdAndWarehouseId(1L, 2L)).thenReturn(Optional.of(stock));

        assertThatThrownBy(() -> reservationService.reserveProduct(1L, request))
                .isInstanceOf(InsufficientStockException.class);
    }

    @Test
    void reserveProduct_ProductNotFound_ThrowsException() {
        ReservationRequest request = new ReservationRequest(99L, 1L, 1);
        when(productRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> reservationService.reserveProduct(1L, request))
                .isInstanceOf(com.warehouse.system.exception.NotFoundException.class);
    }
}
