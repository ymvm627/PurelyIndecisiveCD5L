package donationManagement;

import transactionManagement.Transaction;

public class DonationTransaction extends Transaction {
    private static final long serialVersionUID = 1L;

    // CONSTANTS
    public static final String CASH = "Cash";
    public static final String ITEM = "Item";

    // ATTRIBUTES (Immutable)
    private final String donorName;
    private final String donationType;
    private final String itemName;

    // CONVENIENCE CONSTRUCTOR 1: Cash Donation
    public DonationTransaction(String transactionId, String clerkUsername, String donorName, double cashAmount) {
        this(transactionId, clerkUsername, donorName, CASH, cashAmount, "N/A");
    }

    // CONVENIENCE CONSTRUCTOR 2: Item Donation
    public DonationTransaction(String transactionId, String clerkUsername, String donorName, String itemName) {
        this(transactionId, clerkUsername, donorName, ITEM, 0.0, itemName);
    }

    // FULL CONSTRUCTOR: Supports both Cash and Item Donations
    public DonationTransaction(String transactionId, String clerkUsername, String donorName,
                               String donationType, double cashAmount, String itemName) {
        super(transactionId, clerkUsername, CASH.equalsIgnoreCase(donationType != null ? donationType.trim() : "") ? cashAmount : 0.0);

        validateStringInput(donorName, "Donor Name");
        validateStringInput(donationType, "Donation Type");

        String cleanedType = donationType.trim();
        if (CASH.equalsIgnoreCase(cleanedType)) {
            if (cashAmount <= 0.0) {
                throw new IllegalArgumentException("Cash donation amount must be greater than ₱0.00.");
            }
            this.donationType = CASH;
            this.itemName = "N/A";
        } else if (ITEM.equalsIgnoreCase(cleanedType)) {
            validateStringInput(itemName, "Donated Item Name");
            this.donationType = ITEM;
            this.itemName = itemName.trim();
        } else {
            throw new IllegalArgumentException("Invalid donation type. Must be 'Cash' or 'Item'.");
        }

        this.donorName = donorName.trim();
    }

    // GETTERS
    public String getDonorName() {
        return donorName;
    }

    public String getDonationType() {
        return donationType;
    }

    public String getItemName() {
        return itemName;
    }

    // POLYMORPHIC METHODS
    @Override
    public double getCashAmount() {
        return CASH.equals(donationType) ? getAmount() : 0.0;
    }

    @Override
    public String getTransactionType() {
        return "Donation (" + donationType + ")";
    }

    @Override
    public String getTransactionDetails() {
        if (CASH.equals(donationType)) {
            return "Donor: " + donorName + " | Cash: " + getFormattedAmount();
        }
        return "Donor: " + donorName + " | Item: " + itemName;
    }
}
