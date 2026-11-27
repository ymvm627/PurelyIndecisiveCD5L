package transactionManagement;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import java.util.LinkedHashMap;
import java.util.Map;
import salesManagement.SaleTransaction;
import donationManagement.DonationTransaction;

public class TransactionManagement implements Serializable {
	private static final long serialVersionUID = 1L;
	
	// ATTRIBUTES
	private final Map<String, Transaction> transactions;
	private int nextTransactionNumber;
	
	// CONSTRUCTOR
	public TransactionManagement() {
		this.transactions = new LinkedHashMap<>();
		this.nextTransactionNumber = 1001;
	}
	
	// ID Generator
	public String generateTransactionId() {
		return "TXN-" + (nextTransactionNumber++);
	}
	
	// Record a new COMPLETED transaction
	public void recordTransaction(Transaction transaction) {
		if (transaction == null) {
			throw new IllegalArgumentException("Cannot record a null transaction.");
		}
		if (transactions.containsKey(transaction.getTransactionId())) {
			throw new IllegalArgumentException("Duplicate Transaction ID: " + transaction.getTransactionId());
		}
		transactions.put(transaction.getTransactionId(), transaction);
	}
	
	// Void an existing transaction and return it 
	public Transaction voidTransaction(String transactionId) {
		if (transactionId == null || transactionId.trim().isEmpty()) {
			throw new IllegalArgumentException("Transaction ID cannot be empty.");
		}
		Transaction target = transactions.get(transactionId.trim());
		if (target == null) {
			throw new IllegalArgumentException("Transaction ID not found: " + transactionId);
		}
		target.voidTransaction();
		return target;
	}
	
	// Reset transactions and ID counter
	public void reset() {
		transactions.clear();
		nextTransactionNumber = 1001;
	}
	
	public Transaction getTransactionById(String transactionId) {
		if (transactionId == null) return null;
		return transactions.get(transactionId.trim());
	}
	
	public double getTotalCashBalance() {
		double balance = 0.0;
		for (Transaction t : transactions.values()) {
			if (!t.isVoided()) {
				balance += t.getCashAmount();
			}
		}
		return balance;
	}
	
	public String getFormattedCashBalance() {
		return String.format("₱%.2f", getTotalCashBalance());
	}

	public Map<String, Transaction> getTransactions() {
		return new LinkedHashMap<>(transactions);
	}

	public List<Transaction> getTransactionList() {
		return new ArrayList<>(transactions.values());
	}
	
	// Filter history by Clerk
	public List<Transaction> getTransactionsByClerk(String clerkUsername) {
		List<Transaction> clerkHistory = new ArrayList<>();
		if (clerkUsername == null || clerkUsername.trim().isEmpty()) {
			return clerkHistory;
		}
		String targetClerk = clerkUsername.trim();
		for (Transaction t : transactions.values()) {
			if (t.getClerkUsername().equalsIgnoreCase(targetClerk)) {
				clerkHistory.add(t);
			}
		}
		return clerkHistory;
	}

	public List<SaleTransaction> getAllSales() {
		List<SaleTransaction> sales = new ArrayList<>();
		for (Transaction t : transactions.values()) {
			if (t instanceof SaleTransaction) {
				sales.add((SaleTransaction) t);
			}
		}
		return sales;
	}

	public List<DonationTransaction> getAllDonations() {
		List<DonationTransaction> donations = new ArrayList<>();
		for (Transaction t : transactions.values()) {
			if (t instanceof DonationTransaction) {
				donations.add((DonationTransaction) t);
			}
		}
		return donations;
	}
}
