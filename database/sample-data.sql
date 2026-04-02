USE superstore_inventory;

INSERT INTO suppliers (name, contact, address)
VALUES
('Fresh Farm Distributors', '555-1001', '12 Orchard Road'),
('Urban Goods Supply', '555-1002', '45 Downtown Street');

INSERT INTO products (name, sku, brand, category, unit, aisle, price, cost_price, quantity, low_stock_threshold, reorder_quantity, barcode, active, supplier_id)
VALUES
('Apples', 'PRO-APL-001', 'Fresh Farm', 'Produce', 'kg', 'A1', 2.50, 1.60, 40, 10, 30, '1111111111111', true, 1),
('Milk 1L', 'DAI-MLK-001', 'DairyPure', 'Dairy', 'bottle', 'C3', 3.25, 2.10, 28, 8, 24, '2222222222222', true, 1),
('Rice 5kg', 'GRO-RIC-001', 'Urban Choice', 'Grocery', 'bag', 'G7', 12.99, 9.10, 20, 6, 18, '3333333333333', true, 2);
