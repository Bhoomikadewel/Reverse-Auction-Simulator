import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Represents one accepted bid: which seller offered what amount, and when.
 * A Bid is immutable. Once placed, it cannot be changed.
 */
public class Bid {

    private static final DateTimeFormatter TIME_FORMAT = DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm:ss");

    private final String bidId;
    private final Seller seller;
    private final BigDecimal amount;
    private final LocalDateTime timestamp;

    public Bid(String bidId, Seller seller, BigDecimal amount) {
        if (bidId == null || bidId.trim().isEmpty()) {
            throw new IllegalArgumentException("Bid ID cannot be empty.");
        }
        if (seller == null) {
            throw new IllegalArgumentException("A bid must belong to a seller.");
        }
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Bid amount must be greater than zero.");
        }

        this.bidId = bidId.trim();
        this.seller = seller;
        this.amount = amount;
        this.timestamp = LocalDateTime.now();
    }

    public String getBidId() {
        return bidId;
    }

    public Seller getSeller() {
        return seller;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    public String getFormattedTimestamp() {
        return timestamp.format(TIME_FORMAT);
    }

    // One row of the bid history table
    public void displayBidInfo() {
        System.out.printf("%-8s %-20s %-14s %s%n",
                bidId,
                seller.getSellerName(),
                "₹" + amount.toPlainString(),
                getFormattedTimestamp());
    }

    @Override
    public String toString() {
        return bidId + " | " + seller.getSellerName() + " | ₹" + amount.toPlainString()
                + " | " + getFormattedTimestamp();
    }
}