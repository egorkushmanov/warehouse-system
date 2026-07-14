package com.warehouse.system.controller;

import com.warehouse.system.dto.common.PageResponse;
import com.warehouse.system.dto.reservation.ReservationRequest;
import com.warehouse.system.dto.reservation.ReservationResponse;
import com.warehouse.system.security.UserPrincipal;
import com.warehouse.system.service.ReservationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@Tag(name = "Reservations", description = "Product reservation management")
@RestController
@RequestMapping("/api/reservations")
@RequiredArgsConstructor
public class ReservationController {

    private final ReservationService reservationService;

    @Operation(summary = "Reserve product", description = "Creates a product reservation and decreases stock (USER only)")
    @PreAuthorize("hasRole('USER')")
    @PostMapping
    public ResponseEntity<ReservationResponse> reserve(
            @Valid @RequestBody ReservationRequest request,
            @AuthenticationPrincipal UserPrincipal principal) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(reservationService.reserveProduct(principal.getId(), request));
    }

    @Operation(summary = "Get reservations", description = "Returns reservations: ADMIN sees all, USER sees only own")
    @PreAuthorize("hasAnyRole('ADMIN', 'USER')")
    @GetMapping
    public ResponseEntity<PageResponse<ReservationResponse>> getReservations(
            @PageableDefault(size = 20, sort = "createdAt") Pageable pageable,
            @AuthenticationPrincipal UserPrincipal principal) {
        if (principal.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"))) {
            return ResponseEntity.ok(reservationService.getAllReservations(pageable));
        } else {
            return ResponseEntity.ok(reservationService.getMyReservations(principal.getId(), pageable));
        }
    }

    @Operation(summary = "Get reservation by ID", description = "Returns a single reservation (ADMIN or owner)")
    @PreAuthorize("hasAnyRole('ADMIN', 'USER')")
    @GetMapping("/{id}")
    public ResponseEntity<ReservationResponse> getById(
            @PathVariable Long id,
            @AuthenticationPrincipal UserPrincipal principal) {
        boolean isAdmin = "ADMIN".equals(principal.getRole());
        return ResponseEntity.ok(reservationService.getReservation(id, principal.getId(), isAdmin));
    }

    @Operation(summary = "Cancel reservation", description = "Cancels a reservation and restores stock (ADMIN or owner)")
    @PreAuthorize("hasAnyRole('ADMIN', 'USER')")
    @PatchMapping("/{id}/cancel")
    public ResponseEntity<ReservationResponse> cancel(
            @PathVariable Long id,
            @AuthenticationPrincipal UserPrincipal principal) {
        boolean isAdmin = "ADMIN".equals(principal.getRole());
        return ResponseEntity.ok(reservationService.cancelReservation(id, principal.getId(), isAdmin));
    }

    @Operation(summary = "Complete reservation", description = "Marks a reservation as completed without restoring stock (ADMIN/MANAGER)")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    @PatchMapping("/{id}/complete")
    public ResponseEntity<ReservationResponse> complete(@PathVariable Long id) {
        return ResponseEntity.ok(reservationService.completeReservation(id));
    }
}
