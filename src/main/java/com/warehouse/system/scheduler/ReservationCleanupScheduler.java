package com.warehouse.system.scheduler;

import com.warehouse.system.service.ReservationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class ReservationCleanupScheduler {

    private final ReservationService reservationService;

    @Scheduled(cron = "0 0 * * * *")
    public void cleanup() {
        log.info("ReservationCleanupScheduler started");
        reservationService.processExpiredReservations();
        log.info("ReservationCleanupScheduler finished");
    }
}
