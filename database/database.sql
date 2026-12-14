-- =====================================================
-- Reverse Auction Simulator: Database Schema
-- Database: MySQL 8.0.16 or newer
-- =====================================================

-- Start fresh: remove the database if it already exists, then create it
DROP DATABASE IF EXISTS reverse_auction;
CREATE DATABASE reverse_auction;
USE reverse_auction;

-- -----------------------------------------------------
-- Table 1: sellers
-- Stores each seller once. Mirrors Seller.java
-- -----------------------------------------------------
CREATE TABLE sellers (
    seller_id    VARCHAR(10)  PRIMARY KEY,
    seller_name  VARCHAR(100) NOT NULL,
    email        VARCHAR(100) NOT NULL UNIQUE
);

-- -----------------------------------------------------
-- Table 2: auctions
-- Stores each buyer requirement. Mirrors Auction.java
-- -----------------------------------------------------
CREATE TABLE auctions (
    auction_id      VARCHAR(10)   PRIMARY KEY,
    product_name    VARCHAR(100)  NOT NULL,
    description     VARCHAR(255)  DEFAULT 'No description',
    quantity        INT           NOT NULL,
    maximum_budget  DECIMAL(14,2) NOT NULL,
    status          VARCHAR(10)   NOT NULL DEFAULT 'OPEN',

    CONSTRAINT chk_quantity_positive CHECK (quantity > 0),
    CONSTRAINT chk_budget_positive   CHECK (maximum_budget > 0),
    CONSTRAINT chk_status_valid      CHECK (status IN ('OPEN', 'CLOSED'))
);

-- -----------------------------------------------------
-- Table 3: bids
-- Each row is one bid by one seller on one auction.
-- Mirrors Bid.java
-- -----------------------------------------------------
CREATE TABLE bids (
    bid_id       INT           PRIMARY KEY AUTO_INCREMENT,
    auction_id   VARCHAR(10)   NOT NULL,
    seller_id    VARCHAR(10)   NOT NULL,
    bid_amount   DECIMAL(14,2) NOT NULL,
    bid_time     DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT chk_bid_positive CHECK (bid_amount > 0),
    CONSTRAINT fk_bids_auction  FOREIGN KEY (auction_id) REFERENCES auctions(auction_id),
    CONSTRAINT fk_bids_seller   FOREIGN KEY (seller_id)  REFERENCES sellers(seller_id)
);