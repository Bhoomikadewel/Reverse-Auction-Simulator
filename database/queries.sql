USE reverse_auction;

-- =====================================================
-- SECTION 1: BASIC SELECT
-- =====================================================

-- 1.1 Show all sellers
SELECT * FROM sellers;

-- 1.2 Show all auctions
SELECT * FROM auctions;

-- 1.3 Show all bids
SELECT * FROM bids;

-- =====================================================
-- SECTION 2: WHERE (filtering rows)
-- =====================================================

-- 2.1 All OPEN auctions
SELECT auction_id, product_name, maximum_budget
FROM auctions
WHERE status = 'OPEN';

-- 2.2 Bids below Rs. 90,000
SELECT bid_id, auction_id, seller_id, bid_amount
FROM bids
WHERE bid_amount < 90000;

-- 2.3 All bids on auction A001
SELECT bid_id, seller_id, bid_amount, bid_time
FROM bids
WHERE auction_id = 'A001';

-- =====================================================
-- SECTION 3: ORDER BY (sorting)
-- =====================================================

-- 3.1 Bids on A001 from lowest to highest
SELECT bid_id, seller_id, bid_amount
FROM bids
WHERE auction_id = 'A001'
ORDER BY bid_amount ASC;

-- 3.2 Bids on A001 from highest to lowest
SELECT bid_id, seller_id, bid_amount
FROM bids
WHERE auction_id = 'A001'
ORDER BY bid_amount DESC;

-- =====================================================
-- SECTION 4: FINDING THE LOWEST BID
-- =====================================================

-- 4.1 Using MIN(): returns only the amount
SELECT MIN(bid_amount) AS lowest_bid
FROM bids
WHERE auction_id = 'A001';

-- 4.2 Using ORDER BY + LIMIT 1: returns the whole row
SELECT bid_id, seller_id, bid_amount, bid_time
FROM bids
WHERE auction_id = 'A001'
ORDER BY bid_amount ASC
LIMIT 1;

-- =====================================================
-- SECTION 5: JOIN (combining tables)
-- =====================================================

-- 5.1 Full bid history with names: auctions + bids + sellers
SELECT a.product_name  AS auction_name,
       s.seller_name,
       b.bid_amount,
       b.bid_time
FROM bids b
INNER JOIN auctions a ON b.auction_id = a.auction_id
INNER JOIN sellers  s ON b.seller_id  = s.seller_id
ORDER BY a.auction_id, b.bid_time;

USE reverse_auction;

-- =====================================================
-- SECTION 1: BASIC SELECT
-- =====================================================

-- 1.1 Show all sellers
SELECT * FROM sellers;

-- 1.2 Show all auctions
SELECT * FROM auctions;

-- 1.3 Show all bids
SELECT * FROM bids;

-- =====================================================
-- SECTION 2: WHERE (filtering rows)
-- =====================================================

-- 2.1 All OPEN auctions
SELECT auction_id, product_name, maximum_budget
FROM auctions
WHERE status = 'OPEN';

-- 2.2 Bids below Rs. 90,000
SELECT bid_id, auction_id, seller_id, bid_amount
FROM bids
WHERE bid_amount < 90000;

-- 2.3 All bids on auction A001
SELECT bid_id, seller_id, bid_amount, bid_time
FROM bids
WHERE auction_id = 'A001';

-- =====================================================
-- SECTION 3: ORDER BY (sorting)
-- =====================================================

-- 3.1 Bids on A001 from lowest to highest
SELECT bid_id, seller_id, bid_amount
FROM bids
WHERE auction_id = 'A001'
ORDER BY bid_amount ASC;

-- 3.2 Bids on A001 from highest to lowest
SELECT bid_id, seller_id, bid_amount
FROM bids
WHERE auction_id = 'A001'
ORDER BY bid_amount DESC;

-- =====================================================
-- SECTION 4: FINDING THE LOWEST BID
-- =====================================================

-- 4.1 Using MIN(): returns only the amount
SELECT MIN(bid_amount) AS lowest_bid
FROM bids
WHERE auction_id = 'A001';

-- 4.2 Using ORDER BY + LIMIT 1: returns the whole row
SELECT bid_id, seller_id, bid_amount, bid_time
FROM bids
WHERE auction_id = 'A001'
ORDER BY bid_amount ASC
LIMIT 1;

-- =====================================================
-- SECTION 5: JOIN (combining tables)
-- =====================================================

-- 5.1 Full bid history with names: auctions + bids + sellers
SELECT a.product_name  AS auction_name,
       s.seller_name,
       b.bid_amount,
       b.bid_time
FROM bids b
INNER JOIN auctions a ON b.auction_id = a.auction_id
INNER JOIN sellers  s ON b.seller_id  = s.seller_id
ORDER BY a.auction_id, b.bid_time;
-- =====================================================
-- SECTION 11: UPDATE
-- =====================================================

-- 11.1 Close auction A001 (OPEN -> CLOSED)
UPDATE auctions
SET status = 'CLOSED'
WHERE auction_id = 'A001';

-- Check the change
SELECT auction_id, status FROM auctions;

-- =====================================================
-- SECTION 12: DELETE
-- =====================================================

-- 12.1 Add a test bid on A003, find its ID, delete only that bid
INSERT INTO bids (auction_id, seller_id, bid_amount)
VALUES ('A003', 'S001', 51000.00);

SELECT bid_id, auction_id, seller_id, bid_amount
FROM bids
WHERE auction_id = 'A003'
ORDER BY bid_amount;

-- Replace 13 with the bid_id you saw for the 51000 bid
DELETE FROM bids
WHERE bid_id = 13;

-- Confirm it is gone (A003 should have 2 bids again)
SELECT COUNT(*) AS a003_bids FROM bids WHERE auction_id = 'A003';