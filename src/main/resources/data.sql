-- Seed Customers (IDs will be auto-generated as 1, 2, 3, 4, 5)
INSERT INTO customers (name, email, phone_number, created_at) VALUES
('Alice Johnson', 'alice.johnson@example.com', '123-456-7890', '2026-01-15 10:00:00'),
('Bob Smith', 'bob.smith@example.com', '234-567-8901', '2026-02-01 11:30:00'),
('Charlie Brown', 'charlie.brown@example.com', '345-678-9012', '2026-03-10 09:15:00'),
('Diana Prince', 'diana.prince@example.com', '456-789-0123', '2026-04-05 14:20:00'),
('Evan Wright', 'evan.wright@example.com', '567-890-1234', '2026-05-01 16:45:00');

-- Seed Transactions across multiple months
-- Month 1: May 2026
-- Alice: $120.00 (90 pts) + $75.00 (25 pts) = 115 points
INSERT INTO transactions (customer_id, amount, transaction_date, description) VALUES
(1, 120.00, '2026-05-05 10:30:00', 'Electronics purchase (e.g., $120 = 90 pts)'),
(1, 75.00, '2026-05-18 14:15:00', 'Grocery shopping ($75 = 25 pts)');

-- Bob: $150.00 (150 pts)
INSERT INTO transactions (customer_id, amount, transaction_date, description) VALUES
(2, 150.00, '2026-05-12 11:00:00', 'Department store purchase');

-- Charlie: $50.00 (0 pts)
INSERT INTO transactions (customer_id, amount, transaction_date, description) VALUES
(3, 50.00, '2026-05-22 16:45:00', 'Bookstore purchase');

-- Month 2: June 2026
-- Alice: $200.00 (250 pts)
INSERT INTO transactions (customer_id, amount, transaction_date, description) VALUES
(1, 200.00, '2026-06-10 12:00:00', 'Home appliances purchase');

-- Bob: $80.00 (30 pts)
INSERT INTO transactions (customer_id, amount, transaction_date, description) VALUES
(2, 80.00, '2026-06-15 15:30:00', 'Clothing purchase');

-- Charlie: $99.00 (49 pts)
INSERT INTO transactions (customer_id, amount, transaction_date, description) VALUES
(3, 99.00, '2026-06-25 18:00:00', 'Dining and entertainment');

-- Month 3: July 2026
-- Alice: $45.00 (0 pts) + $100.00 (50 pts) = 50 points
INSERT INTO transactions (customer_id, amount, transaction_date, description) VALUES
(1, 45.00, '2026-07-04 09:20:00', 'Coffee shop'),
(1, 100.00, '2026-07-20 17:10:00', 'Online subscription renewal');

-- Bob: $120.00 (90 pts)
INSERT INTO transactions (customer_id, amount, transaction_date, description) VALUES
(2, 120.00, '2026-07-14 13:40:00', 'Tools and hardware');

-- Charlie: $220.00 (290 pts)
INSERT INTO transactions (customer_id, amount, transaction_date, description) VALUES
(3, 220.00, '2026-07-28 19:30:00', 'Smart device purchase');

-- Month 4: August 2026 (Recent activity)
-- Alice: $110.00 (70 pts)
INSERT INTO transactions (customer_id, amount, transaction_date, description) VALUES
(1, 110.00, '2026-08-05 11:25:00', 'Sporting goods');

-- Diana: Transactions with amounts <= 50 (0 points earned)
INSERT INTO transactions (customer_id, amount, transaction_date, description) VALUES
(4, 30.00, '2026-08-02 08:30:00', 'Bakery order'),
(4, 49.00, '2026-08-12 12:00:00', 'Office supplies');

-- Note: Customer 5 (Evan Wright) intentionally has 0 transactions to test empty state handling.
