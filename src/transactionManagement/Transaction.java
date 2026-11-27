package transactionManagement;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public abstract class Transaction implements Serializable {
	private static final long serialVersionUID = 1L;
	private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

	// ATTRIBUTES
	private final String transactionId;
	private final LocalDateTime timestamp;
	private final String clerkUsername;
	private final double amount;
	private boolean isVoided;
	
	// CONSTRUCTOR
	public Transaction(String transactionId, String clerkUsername, double amount) {
		validateStringInput(transactionId, "Transaction ID");
		validateStringInput(clerkUsername, "Cleark Username");
		if (amount < 0.0) {
			throw new IllegalArgumentException("Transaction amount must be greater than zero.");
		}
	
		this.transactionId = transactionId.trim();
		this.clerkUsername = clerkUsername.trim();
		this.amount = amount;
		this.timestamp = LocalDateTime.now();
		this.isVoided = false;
	}
	
	 protected void validateStringInput(String input, String fieldName) {
	        if (input == null || input.trim().isEmpty()) {
	            throw new IllegalArgumentException(fieldName + " cannot be empty or left blank.");
	        }
	    }
	
	// Polymorphic methods for subclasses (SaleTransaction, DonationTransaction, etc.)
    public abstract String getTransactionType();
    public abstract String getTransactionDetails();
    public abstract double getCashAmount();
    
    // State transition: prevents double-voiding or un-voiding
    public void voidTransaction() {
        if (this.isVoided) {
            throw new IllegalStateException("Transaction " + transactionId + " is already voided.");
        }
        this.isVoided = true;
    }

    // GETTERS
    public String getTransactionId() {
        return transactionId;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    public String getClerkUsername() {
        return clerkUsername;
    }

    public double getAmount() {
        return amount;
    }

    public boolean isVoided() {
        return isVoided;
    }

    // UI Formatting Helpers
    public String getFormattedAmount() {
        return String.format("₱%.2f", this.amount);
    }

    public String getFormattedTimestamp() {
        return this.timestamp.format(FORMATTER);
    }

    public String getStatusLabel() {
        if (this.isVoided()) {
            return "VOIDED";
        }
        return "COMPLETED";
    }

}
