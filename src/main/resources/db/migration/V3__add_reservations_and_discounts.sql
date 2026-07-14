-- Добавление таблиц для скидок и резервирования
CREATE TABLE discounts (
    id               BIGINT AUTO_INCREMENT PRIMARY KEY,
    product_id       BIGINT NOT NULL,
    discount_percent INT    NOT NULL,
    start_date       DATETIME NOT NULL,
    end_date         DATETIME NOT NULL,
    CONSTRAINT fk_discounts_product FOREIGN KEY (product_id) REFERENCES products (id),
    CONSTRAINT chk_discount_percent CHECK (discount_percent > 0 AND discount_percent <= 100)
);

CREATE TABLE reservations (
    id         BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id    BIGINT NOT NULL,
    product_id BIGINT NOT NULL,
    quantity   INT    NOT NULL,
    status     VARCHAR(20) NOT NULL, -- PENDING, COMPLETED, CANCELLED
    expires_at DATETIME NOT NULL,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_reservations_user FOREIGN KEY (user_id) REFERENCES users (id),
    CONSTRAINT fk_reservations_product FOREIGN KEY (product_id) REFERENCES products (id),
    CONSTRAINT chk_reservation_quantity CHECK (quantity > 0)
);

CREATE INDEX idx_discounts_product ON discounts (product_id);
CREATE INDEX idx_reservations_user ON reservations (user_id);
CREATE INDEX idx_reservations_product ON reservations (product_id);
