package salesManagement;

import java.io.Serializable;
import productManagement.Product;

public class SaleItem implements Serializable {
    private static final long serialVersionUID = 1L;

    // ATTRIBUTES
    private final Product product;
    private int quantity;
    private final double unitPrice;

    // CONSTRUCTOR
    public SaleItem(Product product, int quantity) {
        if (product == null) {
            throw new IllegalArgumentException("Sale item must link to a valid product.");
        }
        if (quantity <= 0) {
            throw new IllegalArgumentException("Purchase quantity must be at least 1.");
        }

        this.product = product;
        this.quantity = quantity;
        this.unitPrice = product.getPrice();
    }

    // Quantity adjustment for active shopping cart
    public void setQuantity(int quantity) {
        if (quantity <= 0) {
            throw new IllegalArgumentException("Purchase quantity must be at least 1.");
        }
        this.quantity = quantity;
    }

    public void addQuantity(int amount) {
        if (amount <= 0) {
            throw new IllegalArgumentException("Quantity to add must be at least 1.");
        }
        this.quantity += amount;
    }

    // GETTERS
    public Product getProduct() {
        return product;
    }

    public int getProductId() {
        return product.getId();
    }

    public String getProductName() {
        return product.getName();
    }

    public int getQuantity() {
        return quantity;
    }

    public double getUnitPrice() {
        return unitPrice;
    }

    public double getSubtotal() {
        return this.unitPrice * this.quantity;
    }

    // UI FORMATTING HELPERS
    public String getFormattedUnitPrice() {
        return String.format("₱%.2f", this.unitPrice);
    }

    public String getFormattedSubtotal() {
        return String.format("₱%.2f", getSubtotal());
    }

    @Override
    public String toString() {
        return String.format("%dx %s (%s each) = %s",
                quantity, getProductName(), getFormattedUnitPrice(), getFormattedSubtotal());
    }
}
