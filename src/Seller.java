/**
 * Represents a seller who can place bids in auctions.
 * Seller data is validated when the object is created and cannot be changed
 * afterwards.
 */
public class Seller {

    private final String sellerId;
    private final String sellerName;
    private final String email;

    public Seller(String sellerId, String sellerName, String email) {
        if (sellerId == null || sellerId.trim().isEmpty()) {
            throw new IllegalArgumentException("Seller ID cannot be empty.");
        }
        if (sellerName == null || sellerName.trim().isEmpty()) {
            throw new IllegalArgumentException("Seller name cannot be empty.");
        }
        if (!isValidEmail(email)) {
            throw new IllegalArgumentException("Please enter a valid email address.");
        }

        this.sellerId = sellerId.trim();
        this.sellerName = sellerName.trim();
        this.email = email.trim();
    }

    // Simple email check: something@something.something, no spaces
    public static boolean isValidEmail(String email) {
        if (email == null) {
            return false;
        }
        String trimmed = email.trim();
        return trimmed.matches("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$");
    }

    public String getSellerId() {
        return sellerId;
    }

    public String getSellerName() {
        return sellerName;
    }

    public String getEmail() {
        return email;
    }

    public void displaySellerInfo() {
        System.out.println("Seller ID   : " + sellerId);
        System.out.println("Seller Name : " + sellerName);
        System.out.println("Email       : " + email);
    }

    @Override
    public String toString() {
        return sellerId + " - " + sellerName + " (" + email + ")";
    }
}