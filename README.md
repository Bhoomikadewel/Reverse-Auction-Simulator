# Reverse Auction Simulator

A console-based **Reverse Auction Simulator** written in Core Java, with a relational SQL database design (MySQL) that models the same data.

## Overview

In a normal auction, buyers offer higher and higher prices. In a **reverse auction**, a buyer posts a requirement with a maximum budget and sellers compete by offering **lower** prices. When the auction closes, the lowest valid bid wins.

Example: a buyer wants 50 office chairs with a budget of ₹100,000. Seller A bids ₹92,000, Seller B bids ₹88,000. Seller B leads. If the auction closes now, the buyer saves ₹12,000 (12%).

## Features

- Create multiple auctions with an auto-generated ID (A001, A002, ...)
- Register sellers with an auto-generated ID (S001, S002, ...)
- Place bids with full validation
- View the current lowest bid, bid history (with timestamps) and auction details
- Close an auction and view the result: winner, savings and savings percentage
- Input validation and exception handling, so wrong input never crashes the program

## Technologies Used

- Java (Core Java)
- Object-Oriented Programming
- Java Collections (`ArrayList`)
- Exception handling
- MySQL (SQL design and queries)

## How a Reverse Auction Works

1. The buyer creates an auction with a product, quantity and maximum budget.
2. Sellers register and place bids.
3. A bid is accepted only if the auction is open, the amount is positive, it does not exceed the budget, and it is **strictly lower** than the current lowest bid.
4. When the auction is closed, the lowest bid wins.
5. Savings = Maximum Budget − Winning Bid. Savings % = Savings ÷ Maximum Budget × 100.

## Project Structure

```
Reverse-Auction-Simulator/
├── src/
│   ├── Main.java            # Menu and user input
│   ├── AuctionService.java  # Stores auctions and sellers, generates IDs, lookups
│   ├── Auction.java         # Bidding rules, closing, savings
│   ├── Seller.java          # Seller data and validation
│   └── Bid.java             # One bid: seller, amount, time
├── database/
│   ├── database.sql         # Creates the tables and constraints
│   ├── sample_data.sql      # Sample sellers, auctions and bids
│   └── queries.sql          # Demonstration SQL queries
├── README.md
└── .gitignore
```

## How to Run the Java Application

Requires JDK 11 or newer.

```
javac -encoding UTF-8 -d out src/*.java
java -cp out Main
```

## Example

```
Create auction: Office Chairs, quantity 50, budget 100000
Register sellers: ABC Furniture, XYZ Supplies
Bid: ABC Furniture 95000   -> accepted
Bid: XYZ Supplies  97000   -> rejected (must beat 95000)
Bid: XYZ Supplies  91000   -> accepted, XYZ leads
Close auction -> Winner: XYZ Supplies, savings 9000.00 (9.00%)
```

## Database / SQL

The project includes a **relational database design** for storing:

- **Sellers**
- **Auctions**
- **Bids**

A seller can place many bids, an auction can receive many bids, and each bid belongs to one seller and one auction (linked with foreign keys).

**SQL concepts demonstrated:**

- Table creation with data types and constraints (`PRIMARY KEY`, `FOREIGN KEY`, `NOT NULL`, `UNIQUE`, `CHECK`)
- CRUD operations (`INSERT`, `SELECT`, `UPDATE`, `DELETE`)
- Filtering and sorting (`WHERE`, `ORDER BY`)
- `JOIN`s across auctions, bids and sellers
- `GROUP BY` and `HAVING`
- Aggregate functions (`COUNT`, `SUM`, `AVG`, `MIN`, `MAX`)
- Subqueries (winning seller, bids below the auction average)
- Buyer savings calculation in SQL

> **Note:** The Java application currently stores its data in memory using Java Collections. It is **not connected** to the database. The SQL component demonstrates the relational design that could be used for persistent storage. JDBC integration is a possible future improvement.

### How to run the SQL files

Requires MySQL 8.0.16 or newer (earlier versions ignore `CHECK` constraints).

From the MySQL command line (`mysql -u root -p`):

```
source database/database.sql
source database/sample_data.sql
source database/queries.sql
```

Use the full path to each file if MySQL cannot find it. In MySQL Workbench, use File → Open SQL Script and run each file. Run the files in this order.

`queries.sql` ends with UPDATE and DELETE examples. Run those sections one statement at a time. To reset the data, run `database.sql` and `sample_data.sql` again.

## Concepts Demonstrated

- Encapsulation: private fields, immutable `Seller` and `Bid` objects
- Abstraction: bidding and savings logic kept inside `Auction`
- Separation of concerns: UI (`Main`), coordination (`AuctionService`), model classes
- Collections: `ArrayList`, unmodifiable list views
- `BigDecimal` for exact money calculations
- Input validation and exception handling
- Relational design, normalization and SQL querying

## Future Improvements

These are **not** implemented yet:

- JDBC integration so Java stores data in MySQL
- User authentication
- GUI or web interface
- Seller ratings
- Auction deadlines
- Notifications