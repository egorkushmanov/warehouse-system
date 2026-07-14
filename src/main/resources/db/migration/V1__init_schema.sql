-- Роли пользователей
CREATE TABLE roles (
    id   BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(50) NOT NULL UNIQUE
);

-- Пользователи системы (сотрудники склада/менеджеры/админы)
CREATE TABLE users (
    id         BIGINT AUTO_INCREMENT PRIMARY KEY,
    email      VARCHAR(150) NOT NULL UNIQUE,
    password   VARCHAR(255) NOT NULL,
    full_name  VARCHAR(150) NOT NULL,
    role_id    BIGINT NOT NULL,
    enabled    BOOLEAN NOT NULL DEFAULT TRUE,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_users_role FOREIGN KEY (role_id) REFERENCES roles (id)
);

-- Категории товаров
CREATE TABLE categories (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY,
    name        VARCHAR(120) NOT NULL UNIQUE,
    description VARCHAR(500)
);

-- Товары
CREATE TABLE products (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY,
    sku         VARCHAR(64) NOT NULL UNIQUE,
    name        VARCHAR(200) NOT NULL,
    description VARCHAR(1000),
    price       DECIMAL(12, 2) NOT NULL,
    category_id BIGINT NOT NULL,
    created_at  DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_products_category FOREIGN KEY (category_id) REFERENCES categories (id)
);

-- Склады
CREATE TABLE warehouses (
    id      BIGINT AUTO_INCREMENT PRIMARY KEY,
    name    VARCHAR(150) NOT NULL UNIQUE,
    address VARCHAR(300) NOT NULL
);

-- Остатки товара на конкретном складе
CREATE TABLE stock (
    id           BIGINT AUTO_INCREMENT PRIMARY KEY,
    product_id   BIGINT NOT NULL,
    warehouse_id BIGINT NOT NULL,
    quantity     INT    NOT NULL DEFAULT 0,
    CONSTRAINT fk_stock_product FOREIGN KEY (product_id) REFERENCES products (id),
    CONSTRAINT fk_stock_warehouse FOREIGN KEY (warehouse_id) REFERENCES warehouses (id),
    CONSTRAINT uq_stock_product_warehouse UNIQUE (product_id, warehouse_id),
    CONSTRAINT chk_stock_quantity_non_negative CHECK (quantity >= 0)
);

-- История движения товара (приход/расход) — журнал операций по складу
CREATE TABLE stock_movements (
    id         BIGINT AUTO_INCREMENT PRIMARY KEY,
    stock_id   BIGINT NOT NULL,
    type       VARCHAR(20) NOT NULL, -- IN / OUT
    quantity   INT         NOT NULL,
    comment    VARCHAR(500),
    created_by BIGINT NOT NULL,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_movement_stock FOREIGN KEY (stock_id) REFERENCES stock (id),
    CONSTRAINT fk_movement_user FOREIGN KEY (created_by) REFERENCES users (id)
);

CREATE INDEX idx_products_category ON products (category_id);
CREATE INDEX idx_stock_product ON stock (product_id);
CREATE INDEX idx_stock_warehouse ON stock (warehouse_id);
CREATE INDEX idx_movement_stock ON stock_movements (stock_id);
