USE reverse_auction;

-- -----------------------------------------------------
-- Sellers (5)
-- -----------------------------------------------------
INSERT INTO sellers (seller_id, seller_name, email) VALUES
('S001', 'ABC Furniture',       'abc@example.com'),
('S002', 'TechSource Solutions','sales@techsource.com'),
('S003', 'OfficePro Supplies',  'info@officepro.com'),
('S004', 'Smart Traders',       'contact@smarttraders.com'),
('S005', 'Prime Distributors',  'hello@primedist.com');

-- -----------------------------------------------------
-- Auctions (3)
-- A001 and A002 are closed, A003 is still open
-- -----------------------------------------------------
INSERT INTO auctions (auction_id, product_name, description, quantity, maximum_budget, status) VALUES
('A001', 'Office Chairs', 'Ergonomic office chairs',   50, 100000.00, 'OPEN'),
('A002', 'Laptops',       'Business laptops, 16GB RAM', 20, 800000.00, 'OPEN'),
('A003', 'Printers',      'Laser printers',             10,  60000.00, 'OPEN');

-- -----------------------------------------------------
-- Bids: each auction's bids get progressively LOWER
-- (this is the reverse auction idea)
-- -----------------------------------------------------

-- A001 Office Chairs (budget 100000): winner will be S003 at 82000
INSERT INTO bids (auction_id, seller_id, bid_amount, bid_time) VALUES
('A001', 'S001', 95000.00, '2026-12-10 10:00:00'),
('A001', 'S004', 92000.00, '2026-12-10 10:30:00'),
('A001', 'S001', 89000.00, '2026-12-10 11:15:00'),
('A001', 'S003', 86000.00, '2026-12-10 12:00:00'),
('A001', 'S002', 84000.00, '2026-12-10 13:20:00'),
('A001', 'S003', 82000.00, '2026-12-10 14:05:00');

-- A002 Laptops (budget 800000): winner will be S002 at 710000
INSERT INTO bids (auction_id, seller_id, bid_amount, bid_time) VALUES
('A002', 'S005', 780000.00, '2026-12-11 09:00:00'),
('A002', 'S002', 750000.00, '2026-12-11 09:45:00'),
('A002', 'S004', 730000.00, '2026-12-11 10:30:00'),
('A002', 'S002', 710000.00, '2026-12-11 11:10:00');

-- A003 Printers (budget 60000): only two bids so far
INSERT INTO bids (auction_id, seller_id, bid_amount, bid_time) VALUES
('A003', 'S004', 55000.00, '2026-12-12 15:00:00'),
('A003', 'S005', 52000.00, '2026-12-12 15:40:00');