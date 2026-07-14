ALTER TABLE reservations
    ADD COLUMN stock_id BIGINT NULL;

ALTER TABLE reservations
    ADD CONSTRAINT fk_reservations_stock
        FOREIGN KEY (stock_id) REFERENCES stock (id);

CREATE INDEX idx_reservations_stock ON reservations (stock_id);
