package salesManagement;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import transactionManagement.Transaction;

public class SaleTransaction extends Transaction {
    private static final long serialVersionUID = 1L;

    // ATTRIBUTES (Immutable Receipt Snapshot)
    private final String customerName;
    private final List<SaleItem> items;
    private final double amountPaid;
    private final double change;

    // CONSTRUCTOR
    public SaleTransaction(String transactionId, String clerkUsername, String customerName,
                           List<SaleItem> items, double amountPaid) {
        super(transactionId, clerkUsername, calculateTotal(items));
        validateStringInput(customerName, "Customer Name");

        if (amountPaid < getAmount()) {
            throw new IllegalArgumentException(
                String.format("Insufficient payment. Total: ₱%.2f, Paid: ₱%.2f", getAmount(), amountPaid)
            );
        }

        this.customerName = customerName.trim();
        this.items = new ArrayList<>(items);
        this.amountPaid = amountPaid;
        this.change = amountPaid - getAmount();
    }

    private static double calculateTotal(List<SaleItem> items) {
        if (items == null || items.isEmpty()) {
            throw new IllegalArgumentException("Cannot process a sale with an empty item list.");
        }
        double total = 0.0;
        for (SaleItem item : items) {
            if (item == null) {
                throw new IllegalArgumentException("Sale item entry cannot be null.");
            }
            total += item.getSubtotal();
        }
        return total;
    }

    // Helper for voiding: maps Product ID -> Quantity to restore stock cleanly
    public Map<Integer, Integer> getItemQuantityMap() {
        Map<Integer, Integer> quantityMap = new LinkedHashMap<>();
        for (SaleItem item : items) {
            int id = item.getProductId();
            int currentQty = quantityMap.getOrDefault(id, 0);
            quantityMap.put(id, currentQty + item.getQuantity());
        }
        return quantityMap;
    }

    // GETTERS
    public String getCustomerName() {
        return customerName;
    }

    public List<SaleItem> getItems() {
        return new ArrayList<>(items);
    }

    public double getAmountPaid() {
        return amountPaid;
    }

    public double getChange() {
        return change;
    }

    // UI FORMATTING HELPERS
    public String getFormattedAmountPaid() {
        return String.format("₱%.2f", this.amountPaid);
    }

    public String getFormattedChange() {
        return String.format("₱%.2f", this.change);
    }

    // POLYMORPHIC METHODS
    @Override
    public double getCashAmount() {
        return getAmount();
    }

    @Override
    public String getTransactionType() {
        return "Sale";
    }

    @Override
    public String getTransactionDetails() {
        StringBuilder details = new StringBuilder();
        details.append("Customer: ").append(customerName).append(" | ");
        for (int i = 0; i < items.size(); i++) {
            SaleItem item = items.get(i);
            details.append(item.getQuantity()).append("x ").append(item.getProductName());
            if (i < items.size() - 1) {
                details.append(", ");
            }
        }
        return details.toString();
    }
}
