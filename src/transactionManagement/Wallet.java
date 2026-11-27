package transactionManagement;

import java.io.Serializable;
import salesManagement.SaleTransaction;
import donationManagement.DonationTransaction;

public class Wallet implements Serializable {
    private static final long serialVersionUID = 1L;

    // ATTRIBUTES
    private double currentBalance;
    private double totalSalesRevenue;
    private double totalCashDonations;

    // CONSTRUCTORS
    public Wallet() {
        this(0.0);
    }

    public Wallet(double startingBalance) {
        if (startingBalance < 0.0) {
            throw new IllegalArgumentException("Starting wallet balance cannot be negative.");
        }
        this.currentBalance = startingBalance;
        this.totalSalesRevenue = 0.0;
        this.totalCashDonations = 0.0;
    }

    // Add cash inflow from a newly recorded Sale or Cash Donation
    public void processTransaction(Transaction transaction) {
        if (transaction == null) {
            throw new IllegalArgumentException("Cannot process a null transaction in wallet.");
        }
        if (transaction.isVoided()) {
            throw new IllegalStateException("Cannot add a voided transaction to the wallet.");
        }

        double cashIn = transaction.getCashAmount();
        if (cashIn <= 0.0) {
            return; // Item-only donation has no cash impact
        }

        this.currentBalance += cashIn;

        if (transaction instanceof SaleTransaction) {
            this.totalSalesRevenue += cashIn;
        } else if (transaction instanceof DonationTransaction) {
            this.totalCashDonations += cashIn;
        }
    }

    // Deduct cash when a Clerk voids a previously recorded transaction
    public void reverseVoidedTransaction(Transaction transaction) {
        if (transaction == null) {
            throw new IllegalArgumentException("Cannot reverse a null transaction in wallet.");
        }
        if (!transaction.isVoided()) {
            throw new IllegalStateException("Transaction must be marked as voided before reversing wallet funds.");
        }

        double cashOut = transaction.getCashAmount();
        if (cashOut <= 0.0) {
            return; // Item-only donation has no cash impact
        }
        if (this.currentBalance < cashOut) {
            throw new IllegalStateException(
                String.format("Insufficient wallet balance to void transaction. Available: ₱%.2f, Required: ₱%.2f",
                        this.currentBalance, cashOut)
            );
        }

        this.currentBalance -= cashOut;

        if (transaction instanceof SaleTransaction) {
            this.totalSalesRevenue = Math.max(0.0, this.totalSalesRevenue - cashOut);
        } else if (transaction instanceof DonationTransaction) {
            this.totalCashDonations = Math.max(0.0, this.totalCashDonations - cashOut);
        }
    }
    
    public void reset() {
        this.currentBalance = 0.0;
        this.totalSalesRevenue = 0.0;
        this.totalCashDonations = 0.0;
    }

    // GETTERS
    public double getCurrentBalance() {
        return currentBalance;
    }

    public double getTotalSalesRevenue() {
        return totalSalesRevenue;
    }

    public double getTotalCashDonations() {
        return totalCashDonations;
    }

    // UI FORMATTING HELPERS
    public String getFormattedBalance() {
        return String.format("₱%.2f", this.currentBalance);
    }

    public String getFormattedSalesRevenue() {
        return String.format("₱%.2f", this.totalSalesRevenue);
    }

    public String getFormattedCashDonations() {
        return String.format("₱%.2f", this.totalCashDonations);
    }

    @Override
    public String toString() {
        return String.format("Wallet Balance: %s (Sales: %s | Cash Donations: %s)",
                getFormattedBalance(), getFormattedSalesRevenue(), getFormattedCashDonations());
    }
}
