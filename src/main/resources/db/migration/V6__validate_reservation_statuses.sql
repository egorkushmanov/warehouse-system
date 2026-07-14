ALTER TABLE reservations
    ADD CONSTRAINT chk_reservations_status
        CHECK (status IN ('PENDING', 'COMPLETED', 'CANCELLED', 'EXPIRED'));
