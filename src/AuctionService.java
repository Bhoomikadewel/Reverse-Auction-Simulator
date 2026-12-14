import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Manages all auctions and sellers: creates them, generates IDs and finds them
 * by ID.
 * It contains no Scanner or menu code. That belongs in Main.
 */
public class AuctionService {

    private final ArrayList<Auction> auctions = new ArrayList<>();
    private final ArrayList<Seller> sellers = new ArrayList<>();
    private int nextAuctionNumber = 1;
    private int nextSellerNumber = 1;

    public Auction createAuction(String productName, String description,
            int quantity, BigDecimal maximumBudget) {
        String id = String.format("A%03d", nextAuctionNumber);
        Auction auction = new Auction(id, productName, description, quantity, maximumBudget);
        nextAuctionNumber++; // only used up if creation succeeded
        auctions.add(auction);
        return auction;
    }

    public Seller registerSeller(String name, String email) {
        String id = String.format("S%03d", nextSellerNumber);
        Seller seller = new Seller(id, name, email);
        nextSellerNumber++;
        sellers.add(seller);
        return seller;
    }

    public Auction findAuctionById(String auctionId) {
        if (auctionId != null) {
            for (Auction auction : auctions) {
                if (auction.getAuctionId().equalsIgnoreCase(auctionId.trim())) {
                    return auction;
                }
            }
        }
        throw new IllegalArgumentException("No auction found with ID: " + auctionId);
    }

    public Seller findSellerById(String sellerId) {
        if (sellerId != null) {
            for (Seller seller : sellers) {
                if (seller.getSellerId().equalsIgnoreCase(sellerId.trim())) {
                    return seller;
                }
            }
        }
        throw new IllegalArgumentException("No seller found with ID: " + sellerId);
    }

    /**
     * Looks up the auction and the seller, then lets the Auction apply the bidding
     * rules.
     */
    public Bid placeBid(String auctionId, String sellerId, BigDecimal amount) {
        Auction auction = findAuctionById(auctionId);
        Seller seller = findSellerById(sellerId);
        return auction.addBid(seller, amount);
    }

    public Auction closeAuction(String auctionId) {
        Auction auction = findAuctionById(auctionId);
        auction.closeAuction();
        return auction;
    }

    public List<Auction> getAuctions() {
        return Collections.unmodifiableList(auctions);
    }

    public List<Seller> getSellers() {
        return Collections.unmodifiableList(sellers);
    }
}
