package com.warehouse.system.controller;

import com.warehouse.system.dto.common.PageResponse;
import com.warehouse.system.dto.reservation.ReservationRequest;
import com.warehouse.system.dto.reservation.ReservationResponse;
import com.warehouse.system.entity.ReservationStatus;
import com.warehouse.system.entity.Role;
import com.warehouse.system.entity.User;
import com.warehouse.system.security.UserPrincipal;
import com.warehouse.system.service.ReservationService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ReservationControllerTest {

    @Mock private ReservationService reservationService;
    @InjectMocks private ReservationController reservationController;

    private UserPrincipal createPrincipal(Long id, String roleName) {
        Role role = Role.builder().name(roleName).build();
        User user = User.builder().id(id).email("user@shop.com").password("pass").role(role).enabled(true).build();
        return new UserPrincipal(user);
    }

    @Test
    void reserve() {
        ReservationRequest request = new ReservationRequest(1L, 1L, 2);
        ReservationResponse resp = ReservationResponse.builder().id(1L).status(ReservationStatus.PENDING).build();
        when(reservationService.reserveProduct(1L, request)).thenReturn(resp);
        var response = reservationController.reserve(request, createPrincipal(1L, "USER"));
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CREATED);
    }

    @Test
    void getReservations_AsAdmin() {
        when(reservationService.getAllReservations(any(Pageable.class)))
                .thenReturn(PageResponse.<ReservationResponse>builder()
                        .content(List.of()).page(0).size(20).totalElements(0).totalPages(0).last(true).build());
        var response = reservationController.getReservations(Pageable.unpaged(), createPrincipal(1L, "ADMIN"));
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
    }

    @Test
    void getReservations_AsUser() {
        when(reservationService.getMyReservations(eq(1L), any(Pageable.class)))
                .thenReturn(PageResponse.<ReservationResponse>builder()
                        .content(List.of()).page(0).size(20).totalElements(0).totalPages(0).last(true).build());
        var response = reservationController.getReservations(Pageable.unpaged(), createPrincipal(1L, "USER"));
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
    }

    @Test
    void getById() {
        ReservationResponse resp = ReservationResponse.builder().id(1L).status(ReservationStatus.PENDING).build();
        when(reservationService.getReservation(1L, 1L, false)).thenReturn(resp);
        var response = reservationController.getById(1L, createPrincipal(1L, "USER"));
        assertThat(response.getBody().id()).isEqualTo(1L);
    }

    @Test
    void cancel() {
        ReservationResponse resp = ReservationResponse.builder().id(1L).status(ReservationStatus.CANCELLED).build();
        when(reservationService.cancelReservation(1L, 1L, false)).thenReturn(resp);
        var response = reservationController.cancel(1L, createPrincipal(1L, "USER"));
        assertThat(response.getBody().status()).isEqualTo(ReservationStatus.CANCELLED);
    }

    @Test
    void complete() {
        ReservationResponse resp = ReservationResponse.builder().id(1L).status(ReservationStatus.COMPLETED).build();
        when(reservationService.completeReservation(1L)).thenReturn(resp);
        var response = reservationController.complete(1L);
        assertThat(response.getBody().status()).isEqualTo(ReservationStatus.COMPLETED);
    }
}
