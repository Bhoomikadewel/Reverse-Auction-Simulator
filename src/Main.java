import java.math.BigDecimal;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Scanner;

/**
 * Console user interface. It reads input, calls AuctionService and prints
 * messages.
 * It contains no bidding rules or savings math.
 */
public class Main {

    private static final Scanner scanner = new Scanner(System.in);
    private static final AuctionService service = new AuctionService();

    public static void main(String[] args) {
        boolean running = true;
        try {
            while (running) {
                printMenu();
                int choice = readInt("Enter your choice: ");
                System.out.println();
                try {
                    switch (choice) {
                        case 1:
                            createAuction();
                            break;
                        case 2:
                            registerSeller();
                            break;
                        case 3:
                            viewSellers();
                            break;
                        case 4:
                            placeBid();
                            break;
                        case 5:
                            viewCurrentLowestBid();
                            break;
                        case 6:
                            viewBidHistory();
                            break;
                        case 7:
                            viewAuctionDetails();
                            break;
                        case 8:
                            closeAuction();
                            break;
                        case 9:
                            viewAuctionResult();
                            break;
                        case 10:
                            running = false;
                            System.out.println("Thank you for using Reverse Auction Simulator. Goodbye!");
                            break;
                        default:
                            System.out.println("Invalid choice. Please enter a number from 1 to 10.");
                    }
                } catch (IllegalArgumentException | IllegalStateException e) {
                    // Every rule violation from the model classes ends up here
                    System.out.println("Error: " + e.getMessage());
                }
            }
        } catch (NoSuchElementException e) {
            // Input stream ended (for example Ctrl+D / Ctrl+Z), so exit politely
            System.out.println("\nInput closed. Exiting.");
        }
    }

    // ---------------- Menu ----------------

    private static void printMenu() {
        System.out.println();
        System.out.println("========================================");
        System.out.println("       REVERSE AUCTION SIMULATOR");
        System.out.println("========================================");
        System.out.println("1. Create Auction");
        System.out.println("2. Register Seller");
        System.out.println("3. View Sellers");
        System.out.println("4. Place Bid");
        System.out.println("5. View Current Lowest Bid");
        System.out.println("6. View Bid History");
        System.out.println("7. View Auction Details");
        System.out.println("8. Close Auction");
        System.out.println("9. View Auction Result");
        System.out.println("10. Exit");
        System.out.println();
    }

    // ---------------- Menu actions ----------------

    private static void createAuction() {
        String productName = readRequiredText("Product Name");
        String description = readText("Description (optional): ");
        int quantity = readPositiveInt("Quantity: ");
        BigDecimal budget = readMoney("Maximum Budget: ");

        Auction auction = service.createAuction(productName, description, quantity, budget);

        System.out.println();
        System.out.println("Auction created successfully.");
        System.out.println("Auction ID : " + auction.getAuctionId());
        System.out.println("Product    : " + auction.getProductName());
        System.out.println("Quantity   : " + auction.getQuantity());
        System.out.println("Maximum Budget: ₹" + auction.getMaximumBudget().toPlainString());
        System.out.println("Status     : " + auction.getStatus());
    }

    private static void registerSeller() {
        String name = readRequiredText("Seller Name");
        String email = readEmail();

        Seller seller = service.registerSeller(name, email);

        System.out.println();
        System.out.println("Seller registered successfully.");
        seller.displaySellerInfo();
    }

    private static void viewSellers() {
        List<Seller> sellers = service.getSellers();
        if (sellers.isEmpty()) {
            System.out.println("No sellers registered yet.");
            return;
        }
        System.out.println("========== REGISTERED SELLERS ==========");
        for (Seller seller : sellers) {
            System.out.println(seller);
        }
    }

    private static void placeBid() {
        Auction auction = chooseAuction();
        if (auction == null) {
            return;
        }
        if (!auction.isOpen()) {
            System.out.println("This auction is closed. No more bids are accepted.");
            return;
        }

        Seller seller = service.findSellerById(readText("Seller ID: ")); // throws if invalid
        BigDecimal amount = readMoney("Bid Amount: ");

        Bid bid = service.placeBid(auction.getAuctionId(), seller.getSellerId(), amount);

        System.out.println();
        System.out.println("Bid accepted!");
        System.out.println("Bid ID              : " + bid.getBidId());
        System.out.println("Current Lowest Bid  : ₹" + bid.getAmount().toPlainString());
        System.out.println("Leading Seller      : " + bid.getSeller().getSellerName());
    }

    private static void viewCurrentLowestBid() {
        Auction auction = chooseAuction();
        if (auction != null) {
            auction.displayCurrentLowestBid();
        }
    }

    private static void viewBidHistory() {
        Auction auction = chooseAuction();
        if (auction != null) {
            auction.displayBidHistory();
        }
    }

    private static void viewAuctionDetails() {
        Auction auction = chooseAuction();
        if (auction != null) {
            auction.displayAuctionDetails();
        }
    }

    private static void closeAuction() {
        Auction auction = chooseAuction();
        if (auction == null) {
            return;
        }
        service.closeAuction(auction.getAuctionId());
        System.out.println();
        System.out.println("Auction " + auction.getAuctionId() + " has been closed.");
        auction.displayAuctionResult();
    }

    private static void viewAuctionResult() {
        Auction auction = chooseAuction();
        if (auction != null) {
            auction.displayAuctionResult(); // throws if the auction is still open
        }
    }

    // ---------------- Helper: choosing an auction ----------------

    /**
     * Shows a short list of auctions, asks for an ID and returns the matching
     * auction.
     */
    private static Auction chooseAuction() {
        List<Auction> auctions = service.getAuctions();
        if (auctions.isEmpty()) {
            System.out.println("No auctions exist yet. Create one first (option 1).");
            return null;
        }
        System.out.println("Available auctions:");
        for (Auction a : auctions) {
            System.out.println("  " + a.getAuctionId() + " - " + a.getProductName()
                    + " [" + a.getStatus() + "]");
        }
        String id = readText("Auction ID: ");
        return service.findAuctionById(id); // throws if not found
    }

    // ---------------- Helpers: reading input safely ----------------

    private static String readText(String prompt) {
        System.out.print(prompt);
        return scanner.nextLine().trim();
    }

    /** Keeps asking until the user types a valid whole number. */
    private static int readInt(String prompt) {
        while (true) {
            String line = readText(prompt);
            try {
                return Integer.parseInt(line);
            } catch (NumberFormatException e) {
                System.out.println("Invalid input. Please enter a whole number.");
            }
        }
    }

    /**
     * Keeps asking until the user types a valid amount. Accepts "100000" or
     * "1,00,000.50".
     */
    /** Keeps asking until the text is not empty. */
    private static String readRequiredText(String fieldName) {
        while (true) {
            String text = readText(fieldName + ": ");
            if (!text.isEmpty()) {
                return text;
            }
            System.out.println(fieldName + " cannot be empty. Please try again.");
        }
    }

    /** Keeps asking until the email looks valid. */
    private static String readEmail() {
        while (true) {
            String email = readText("Email: ");
            if (Seller.isValidEmail(email)) {
                return email;
            }
            System.out.println("Invalid email. Example: abc@example.com");
        }
    }

    /** Keeps asking until the user enters a whole number greater than zero. */
    private static int readPositiveInt(String prompt) {
        while (true) {
            int value = readInt(prompt);
            if (value > 0) {
                return value;
            }
            System.out.println("Value must be greater than zero.");
        }
    }

    /**
     * Keeps asking until the user enters a positive amount with at most 2 decimals.
     */
    private static BigDecimal readMoney(String prompt) {
        while (true) {
            String line = readText(prompt).replace(",", "");
            // 1 to 12 digits, optionally followed by a dot and 1 or 2 digits
            if (!line.matches("\\d{1,12}(\\.\\d{1,2})?")) {
                System.out.println("Invalid amount. Enter a positive number such as 88000 or 88000.50");
                continue;
            }
            BigDecimal amount = new BigDecimal(line).setScale(2);
            if (amount.compareTo(BigDecimal.ZERO) > 0) {
                return amount;
            }
            System.out.println("Amount must be greater than zero.");
        }
    }
}