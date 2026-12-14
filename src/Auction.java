import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Represents one reverse auction created by a buyer.
 * Contains all the bidding rules, closing logic and savings calculations.
 */
public class Auction {

    // The two possible states of an auction
    public enum Status {
        OPEN, CLOSED
    }

    private final String auctionId;
    private final String productName;
    private final String description;
    private final int quantity;
    private final BigDecimal maximumBudget;
    private final ArrayList<Bid> bids;

    private Status status;
    private Bid winningBid; // stays null until closed (and null if nobody bid)
    private int nextBidNumber; // used to generate B001, B002, ...

    public Auction(String auctionId, String productName, String description,
            int quantity, BigDecimal maximumBudget) {
        if (auctionId == null || auctionId.trim().isEmpty()) {
            throw new IllegalArgumentException("Auction ID cannot be empty.");
        }
        if (productName == null || productName.trim().isEmpty()) {
            throw new IllegalArgumentException("Product name cannot be empty.");
        }
        if (quantity <= 0) {
            throw new IllegalArgumentException("Quantity must be greater than zero.");
        }
        if (maximumBudget == null || maximumBudget.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Maximum budget must be greater than zero.");
        }

        this.auctionId = auctionId.trim();
        this.productName = productName.trim();
        this.description = (description == null || description.trim().isEmpty())
                ? "No description"
                : description.trim();
        this.quantity = quantity;
        this.maximumBudget = maximumBudget;
        this.bids = new ArrayList<>();
        this.status = Status.OPEN;
        this.winningBid = null;
        this.nextBidNumber = 1;
    }

    // ---------------- Bidding logic ----------------

    /**
     * Tries to place a bid. Throws an exception with a clear message if any rule
     * fails.
     * Returns the accepted Bid.
     */
    public Bid addBid(Seller seller, BigDecimal amount) {
        if (status == Status.CLOSED) {
            throw new IllegalStateException("This auction is closed. No more bids are accepted.");
        }
        if (seller == null) {
            throw new IllegalArgumentException("Seller cannot be null.");
        }
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Bid amount must be greater than zero.");
        }
        if (amount.compareTo(maximumBudget) > 0) {
            throw new IllegalArgumentException(
                    "Bid cannot exceed the maximum budget of " + formatMoney(maximumBudget) + ".");
        }

        Bid currentLowest = getLowestBid();
        if (currentLowest != null && amount.compareTo(currentLowest.getAmount()) >= 0) {
            throw new IllegalArgumentException(
                    "Your bid must be lower than the current lowest bid of "
                            + formatMoney(currentLowest.getAmount()) + ".");
        }

        // All rules passed, so the bid is created and stored
        String bidId = String.format("B%03d", nextBidNumber);
        nextBidNumber++;
        Bid newBid = new Bid(bidId, seller, amount);
        bids.add(newBid);
        return newBid;
    }

    /**
     * Finds the bid with the smallest amount. Returns null if there are no bids.
     */
    public Bid getLowestBid() {
        Bid lowest = null;
        for (Bid bid : bids) {
            if (lowest == null || bid.getAmount().compareTo(lowest.getAmount()) < 0) {
                lowest = bid;
            }
        }
        return lowest;
    }

    // ---------------- Closing and results ----------------

    /** Closes the auction and decides the winner (the lowest bid, if any). */
    public void closeAuction() {
        if (status == Status.CLOSED) {
            throw new IllegalStateException("This auction is already closed.");
        }
        status = Status.CLOSED;
        winningBid = getLowestBid();
    }

    /** Savings = maximum budget - winning bid. Zero if there was no winner. */
    public BigDecimal calculateSavings() {
        requireClosed();
        if (winningBid == null) {
            return BigDecimal.ZERO;
        }
        return maximumBudget.subtract(winningBid.getAmount());
    }

    /**
     * Savings percentage = (savings / maximum budget) x 100, rounded to 2 decimals.
     */
    public BigDecimal calculateSavingsPercentage() {
        BigDecimal savings = calculateSavings(); // also checks that the auction is closed
        return savings.multiply(BigDecimal.valueOf(100))
                .divide(maximumBudget, 2, RoundingMode.HALF_UP);
    }

    private void requireClosed() {
        if (status != Status.CLOSED) {
            throw new IllegalStateException(
                    "The auction is still open. Close it first to see the result.");
        }
    }

    // ---------------- Getters ----------------

    public String getAuctionId() {
        return auctionId;
    }

    public String getProductName() {
        return productName;
    }

    public String getDescription() {
        return description;
    }

    public int getQuantity() {
        return quantity;
    }

    public BigDecimal getMaximumBudget() {
        return maximumBudget;
    }

    public Status getStatus() {
        return status;
    }

    public boolean isOpen() {
        return status == Status.OPEN;
    }

    public Bid getWinningBid() {
        return winningBid;
    }

    // Read-only view: outsiders can look at the bids but cannot add or remove any
    public List<Bid> getBids() {
        return Collections.unmodifiableList(bids);
    }

    // ---------------- Display methods ----------------

    public void displayAuctionDetails() {
        System.out.println("========== AUCTION DETAILS ==========");
        System.out.println("Auction ID     : " + auctionId);
        System.out.println("Product        : " + productName);
        System.out.println("Description    : " + description);
        System.out.println("Quantity       : " + quantity);
        System.out.println("Maximum Budget : " + formatMoney(maximumBudget));
        System.out.println("Total Bids     : " + bids.size());
        System.out.println("Status         : " + status);
    }

    public void displayCurrentLowestBid() {
        System.out.println("========== CURRENT LEADING BID ==========");
        Bid lowest = getLowestBid();
        if (lowest == null) {
            System.out.println("No bids have been placed for this auction yet.");
            return;
        }
        System.out.println("Auction    : " + productName);
        System.out.println("Seller     : " + lowest.getSeller().getSellerName());
        System.out.println("Bid Amount : " + formatMoney(lowest.getAmount()));
    }

    public void displayBidHistory() {
        System.out.println("========== BID HISTORY ==========");
        if (bids.isEmpty()) {
            System.out.println("No bids have been placed for this auction yet.");
            return;
        }
        System.out.printf("%-8s %-20s %-14s %s%n", "Bid ID", "Seller", "Amount", "Time");
        System.out.println("-------------------------------------------------------------");
        for (Bid bid : bids) {
            bid.displayBidInfo();
        }
    }

    public void displayAuctionResult() {
        requireClosed();
        System.out.println("========================================");
        System.out.println("             AUCTION RESULT");
        System.out.println("========================================");
        System.out.println("Auction ID: " + auctionId);
        System.out.println("Product: " + productName);
        System.out.println();
        System.out.println("Maximum Budget: " + formatMoney(maximumBudget));
        System.out.println("Total Valid Bids: " + bids.size());
        System.out.println();

        if (winningBid == null) {
            System.out.println("No bids were placed, so no winner was selected.");
        } else {
            System.out.println("WINNING SELLER");
            System.out.println("Seller ID: " + winningBid.getSeller().getSellerId());
            System.out.println("Seller Name: " + winningBid.getSeller().getSellerName());
            System.out.println();
            System.out.println("Winning Bid: " + formatMoney(winningBid.getAmount()));
            System.out.println();
            System.out.println("Buyer Savings: " + formatMoney(calculateSavings()));
            System.out.println("Savings Percentage: " + calculateSavingsPercentage() + "%");
        }

        System.out.println();
        System.out.println("Status: " + status);
        System.out.println("========================================");
    }

    // Formats money like ₹88,000.00
    private static String formatMoney(BigDecimal amount) {
        return String.format("₹%,.2f", amount);
    }
}