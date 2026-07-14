package com.warehouse.system.scheduler;

import com.warehouse.system.service.ReservationService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class ReservationCleanupSchedulerTest {

    @Mock private ReservationService reservationService;

    @InjectMocks private ReservationCleanupScheduler scheduler;

    @Test
    void cleanup_CallsProcessExpiredReservations() {
        scheduler.cleanup();
        verify(reservationService).processExpiredReservations();
    }
}
