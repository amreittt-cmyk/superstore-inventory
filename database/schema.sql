CREATE DATABASE IF NOT EXISTS superstore_inventory;
USE superstore_inventory;

CREATE TABLE IF NOT EXISTS users (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    username VARCHAR(50) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    role VARCHAR(20) NOT NULL
);

CREATE TABLE IF NOT EXISTS suppliers (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(120) NOT NULL,
    contact VARCHAR(80) NOT NULL,
    address VARCHAR(255) NOT NULL
);

CREATE TABLE IF NOT EXISTS products (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(120) NOT NULL,
    sku VARCHAR(40) UNIQUE,
    brand VARCHAR(80),
    category VARCHAR(80) NOT NULL,
    unit VARCHAR(20),
    aisle VARCHAR(40),
    price DECIMAL(12,2) NOT NULL,
    cost_price DECIMAL(12,2),
    quantity INT NOT NULL,
    low_stock_threshold INT NOT NULL DEFAULT 10,
    reorder_quantity INT NOT NULL DEFAULT 20,
    barcode VARCHAR(64) UNIQUE,
    active BOOLEAN NOT NULL DEFAULT TRUE,
    supplier_id BIGINT NOT NULL,
    CONSTRAINT fk_products_supplier FOREIGN KEY (supplier_id) REFERENCES suppliers(id)
);

CREATE INDEX idx_products_name ON products(name);
CREATE INDEX idx_products_category ON products(category);
CREATE INDEX idx_products_quantity ON products(quantity);
CREATE INDEX idx_products_sku ON products(sku);

CREATE TABLE IF NOT EXISTS sales (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    sale_date DATETIME NOT NULL,
    total_amount DECIMAL(12,2) NOT NULL
);

CREATE INDEX idx_sales_date ON sales(sale_date);

CREATE TABLE IF NOT EXISTS sales_items (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    sale_id BIGINT NOT NULL,
    product_id BIGINT NOT NULL,
    quantity INT NOT NULL,
    price DECIMAL(12,2) NOT NULL,
    CONSTRAINT fk_sales_items_sale FOREIGN KEY (sale_id) REFERENCES sales(id),
    CONSTRAINT fk_sales_items_product FOREIGN KEY (product_id) REFERENCES products(id)
);

CREATE TABLE IF NOT EXISTS purchases (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    purchase_date DATETIME NOT NULL,
    total_amount DECIMAL(12,2) NOT NULL
);

CREATE INDEX idx_purchases_date ON purchases(purchase_date);

CREATE TABLE IF NOT EXISTS purchase_items (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    purchase_id BIGINT NOT NULL,
    product_id BIGINT NOT NULL,
    quantity INT NOT NULL,
    cost DECIMAL(12,2) NOT NULL,
    CONSTRAINT fk_purchase_items_purchase FOREIGN KEY (purchase_id) REFERENCES purchases(id),
    CONSTRAINT fk_purchase_items_product FOREIGN KEY (product_id) REFERENCES products(id)
);

CREATE TABLE IF NOT EXISTS stock_history (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    product_id BIGINT NOT NULL,
    change_type VARCHAR(30) NOT NULL,
    quantity_changed INT NOT NULL,
    quantity_after_change INT NOT NULL,
    reference_note VARCHAR(255),
    created_at DATETIME NOT NULL,
    CONSTRAINT fk_stock_history_product FOREIGN KEY (product_id) REFERENCES products(id)
);

CREATE INDEX idx_stock_history_product_id ON stock_history(product_id);
CREATE INDEX idx_stock_history_created_at ON stock_history(created_at);
