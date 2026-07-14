package com.warehouse.system.service;

import com.warehouse.system.dto.reservation.ReservationRequest;
import com.warehouse.system.dto.reservation.ReservationResponse;
import com.warehouse.system.entity.*;
import com.warehouse.system.exception.InsufficientStockException;
import com.warehouse.system.repository.*;
import com.warehouse.system.service.impl.ReservationServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;
import java.time.LocalDateTime;
import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;
import org.springframework.security.access.AccessDeniedException;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ReservationServiceImplTest {

    @Mock private ReservationRepository reservationRepository;
    @Mock private StockRepository stockRepository;
    @Mock private ProductRepository productRepository;
    @Mock private UserRepository userRepository;
    @Mock private DiscountService discountService;

    @InjectMocks private ReservationServiceImpl reservationService;

    @Test
    void reserveProduct_Success() {
        Long userId = 1L;
        ReservationRequest request = new ReservationRequest(1L, 2L, 5);
        Product product = Product.builder().id(1L).name("Test Product").build();
        User user = User.builder().id(userId).build();
        Warehouse warehouse = Warehouse.builder().id(2L).build();
        Stock stock = Stock.builder().product(product).warehouse(warehouse).quantity(10).build();

        when(productRepository.findById(1L)).thenReturn(Optional.of(product));
        when(userRepository.findById(userId)).thenReturn(Optional.of(user));
        when(stockRepository.findByProductIdAndWarehouseId(1L, 2L)).thenReturn(Optional.of(stock));
        when(discountService.calculateDiscountedPrice(1L)).thenReturn(new BigDecimal("10.00"));
        when(reservationRepository.save(any(Reservation.class))).thenAnswer(i -> i.getArguments()[0]);

        ReservationResponse response = reservationService.reserveProduct(userId, request);

        assertEquals(5, stock.getQuantity());
        assertEquals(ReservationStatus.PENDING, response.status());
        verify(stockRepository).save(stock);
        verify(reservationRepository).save(any(Reservation.class));
    }

    @Test
    void reserveProduct_InsufficientStock_ThrowsException() {
        Long userId = 1L;
        ReservationRequest request = new ReservationRequest(1L, 2L, 15);
        Product product = Product.builder().id(1L).name("Test Product").build();
        User user = User.builder().id(userId).build();
        Warehouse warehouse = Warehouse.builder().id(2L).build();
        Stock stock = Stock.builder().product(product).warehouse(warehouse).quantity(10).build();

        when(productRepository.findById(1L)).thenReturn(Optional.of(product));
        when(userRepository.findById(userId)).thenReturn(Optional.of(user));
        when(stockRepository.findByProductIdAndWarehouseId(1L, 2L)).thenReturn(Optional.of(stock));

        assertThrows(InsufficientStockException.class, () -> reservationService.reserveProduct(userId, request));
        verify(reservationRepository, never()).save(any(Reservation.class));
    }

    @Test
    void cancelReservation_OwnerRestoresStockAndChangesStatus() {
        Long reservationId = 10L;
        Long userId = 1L;
        Product product = Product.builder().id(1L).build();
        Warehouse warehouse = Warehouse.builder().id(2L).build();
        Stock stock = Stock.builder().product(product).warehouse(warehouse).quantity(5).build();
        Reservation reservation = Reservation.builder()
                .id(reservationId)
                .user(User.builder().id(userId).build())
                .product(product)
                .stock(stock)
                .quantity(3)
                .status(ReservationStatus.PENDING)
                .expiresAt(LocalDateTime.now().plusHours(1))
                .build();
        when(reservationRepository.findById(reservationId)).thenReturn(Optional.of(reservation));
        when(reservationRepository.save(reservation)).thenReturn(reservation);

        ReservationResponse response = reservationService.cancelReservation(reservationId, userId, false);

        assertEquals(8, stock.getQuantity());
        assertEquals(ReservationStatus.CANCELLED, response.status());
        verify(stockRepository).save(stock);
        verify(reservationRepository).save(reservation);
    }

    @Test
    void cancelReservation_OtherUserIsDenied() {
        Reservation reservation = Reservation.builder()
                .id(10L)
                .user(User.builder().id(1L).build())
                .status(ReservationStatus.PENDING)
                .build();
        when(reservationRepository.findById(10L)).thenReturn(Optional.of(reservation));

        assertThrows(AccessDeniedException.class, () -> reservationService.cancelReservation(10L, 2L, false));
        verify(stockRepository, never()).save(any(Stock.class));
    }

    @Test
    void completeReservation_PendingReservationKeepsStockReserved() {
        Product product = Product.builder().id(1L).build();
        Warehouse warehouse = Warehouse.builder().id(2L).build();
        Stock stock = Stock.builder().product(product).warehouse(warehouse).quantity(5).build();
        Reservation reservation = Reservation.builder()
                .id(10L)
                .user(User.builder().id(1L).build())
                .product(product)
                .stock(stock)
                .quantity(3)
                .status(ReservationStatus.PENDING)
                .expiresAt(LocalDateTime.now().plusHours(1))
                .build();
        when(reservationRepository.findById(10L)).thenReturn(Optional.of(reservation));
        when(reservationRepository.save(reservation)).thenReturn(reservation);

        ReservationResponse response = reservationService.completeReservation(10L);

        assertEquals(5, stock.getQuantity());
        assertEquals(ReservationStatus.COMPLETED, response.status());
        verify(stockRepository, never()).save(any(Stock.class));
    }
}
