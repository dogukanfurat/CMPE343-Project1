-- Schema for the CMPE 343 e-commerce application.
-- Running this file drops and recreates every table.

SET FOREIGN_KEY_CHECKS = 0;
DROP TABLE IF EXISTS login_attempts, undo_log, ratings, order_items, orders, coupons, cart_items, products, users;
SET FOREIGN_KEY_CHECKS = 1;

CREATE TABLE users (
    user_id       INT AUTO_INCREMENT PRIMARY KEY,
    -- Not Turkish collation: "ADMIN" and "admin" must be the same user name.
    username      VARCHAR(50) COLLATE utf8mb4_0900_ai_ci NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    name          VARCHAR(100) NOT NULL,
    surname       VARCHAR(100) NOT NULL,
    role          ENUM('CUSTOMER', 'SELLER', 'ADMIN') NOT NULL DEFAULT 'CUSTOMER',
    seller_status ENUM('NONE', 'PENDING', 'APPROVED', 'REJECTED') NOT NULL DEFAULT 'NONE',
    created_at    TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
) DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_turkish_ci;

CREATE TABLE products (
    product_id     INT AUTO_INCREMENT PRIMARY KEY,
    name           VARCHAR(150) NOT NULL,
    category       ENUM('HOME_FURNITURE', 'STATIONERY_OFFICE', 'ELECTRONICS') NOT NULL,
    price          DECIMAL(10,2) NOT NULL CHECK (price >= 0),
    item_condition ENUM('NEW', 'SECOND_HAND') NOT NULL DEFAULT 'NEW',
    vat_rate       DECIMAL(4,2)  NOT NULL CHECK (vat_rate >= 0),
    stock          INT NOT NULL CHECK (stock >= 0),
    avg_rating     DECIMAL(3,2)  NOT NULL DEFAULT 0,
    rating_count   INT NOT NULL DEFAULT 0,
    seller_id      INT NOT NULL,
    FOREIGN KEY (seller_id) REFERENCES users(user_id)
) DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_turkish_ci;

CREATE TABLE cart_items (
    user_id    INT NOT NULL,
    product_id INT NOT NULL,
    quantity   INT NOT NULL CHECK (quantity > 0),
    PRIMARY KEY (user_id, product_id),
    FOREIGN KEY (user_id)    REFERENCES users(user_id)       ON DELETE CASCADE,
    FOREIGN KEY (product_id) REFERENCES products(product_id) ON DELETE CASCADE
) DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_turkish_ci;

CREATE TABLE coupons (
    coupon_id            INT AUTO_INCREMENT PRIMARY KEY,
    user_id              INT NOT NULL,
    type                 ENUM('PERCENT', 'FIXED') NOT NULL,
    value                DECIMAL(10,2) NOT NULL CHECK (value > 0),
    used                 BOOLEAN NOT NULL DEFAULT FALSE,
    earned_from_order_id INT NULL UNIQUE,
    FOREIGN KEY (user_id) REFERENCES users(user_id) ON DELETE CASCADE
) DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_turkish_ci;

CREATE TABLE orders (
    order_id     INT AUTO_INCREMENT PRIMARY KEY,
    user_id      INT NOT NULL,
    subtotal     DECIMAL(10,2) NOT NULL,
    vat_total    DECIMAL(10,2) NOT NULL,
    shipping_fee DECIMAL(10,2) NOT NULL DEFAULT 0,
    discount     DECIMAL(10,2) NOT NULL DEFAULT 0,
    total        DECIMAL(10,2) NOT NULL,
    coupon_id    INT NULL,
    created_at   TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id)   REFERENCES users(user_id),
    FOREIGN KEY (coupon_id) REFERENCES coupons(coupon_id)
) DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_turkish_ci;

ALTER TABLE coupons
    ADD FOREIGN KEY (earned_from_order_id) REFERENCES orders(order_id);

CREATE TABLE order_items (
    order_id   INT NOT NULL,
    product_id INT NOT NULL,
    product_name VARCHAR(150) NOT NULL, -- name at the time of the purchase
    quantity   INT NOT NULL CHECK (quantity > 0),
    unit_price DECIMAL(10,2) NOT NULL,
    vat_rate   DECIMAL(4,2)  NOT NULL,
    PRIMARY KEY (order_id, product_id),
    FOREIGN KEY (order_id)   REFERENCES orders(order_id)     ON DELETE CASCADE,
    FOREIGN KEY (product_id) REFERENCES products(product_id)
) DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_turkish_ci;

CREATE TABLE ratings (
    user_id    INT NOT NULL,
    product_id INT NOT NULL,
    score      TINYINT NOT NULL CHECK (score BETWEEN 1 AND 5),
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (user_id, product_id),
    FOREIGN KEY (user_id)    REFERENCES users(user_id)       ON DELETE CASCADE,
    FOREIGN KEY (product_id) REFERENCES products(product_id) ON DELETE CASCADE
) DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_turkish_ci;

CREATE TABLE undo_log (
    log_id      INT AUTO_INCREMENT PRIMARY KEY,
    user_id     INT NOT NULL,
    action_type VARCHAR(50)  NOT NULL,
    target_id   INT NULL,
    old_value   VARCHAR(255) NULL,
    new_value   VARCHAR(255) NULL,
    undone      BOOLEAN NOT NULL DEFAULT FALSE,
    created_at  TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(user_id) ON DELETE CASCADE
) DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_turkish_ci;

-- Failed logins per user name, so the lock cannot be avoided by restarting.
CREATE TABLE login_attempts (
    username     VARCHAR(50) COLLATE utf8mb4_0900_ai_ci PRIMARY KEY,
    failures     INT NOT NULL DEFAULT 0,
    locked_until TIMESTAMP NULL DEFAULT NULL
) DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_turkish_ci;
