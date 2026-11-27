package inventoryManagement;

import java.io.Serializable;
import productManagement.Product;

public class InventoryItem implements Serializable {
	private static final long serialVersionUID = 1L;
	public static final int DEFAULT_LOW_STOCK_THRESHOLD = 10;
	
	private final Product product;
	private int stockQuantity;
	
	public InventoryItem(Product product, int initialStock) {
		if (product == null) {
			throw new IllegalArgumentException("Inventory item must link to a valid product.");
		}
		
		if (initialStock < 0) {
			throw new IllegalArgumentException("Initial stock quantity cannot be negative.");
		}
		
		this.product = product;
		this.stockQuantity = initialStock;
	}
	
	// Restock existing product (MANAGER ONLY)
	public void addStock(int amount) {
		if (amount <= 0) {
			throw new IllegalArgumentException("Restock amount must be a positive number.");
		}
		this.stockQuantity += amount;
	}
	
	// Deduct stock upon customer purchase (CLERK ONLY)
	public void removeStock(int amount) {
		if (amount <= 0) {
			throw new IllegalArgumentException("Deduction amount must be a positive number.");
		}
		if (this.stockQuantity < amount) {
			throw new IllegalArgumentException("Insufficient stock for " + getProductName()
												+ "! Available: " + this.stockQuantity + ", Requested: " + amount);
		}
		this.stockQuantity -= amount;
	}
	
	// Status helpers for alerts
	public boolean isOutOfStock() {
		return this.stockQuantity == 0;
	}
	
	public boolean isLowStock() {
		return this.stockQuantity > 0 && this.stockQuantity <= DEFAULT_LOW_STOCK_THRESHOLD;
	}
	
	public String getStockStatus() {
		if (isOutOfStock()) return "Out of Stock";
		if (isLowStock()) return "Low Stock";
		return "In Stock";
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
	
	public int getStockQuantity() {
		return stockQuantity;
	}
	
	@Override
	public String toString() {
		return String.format("%s | Stock %d (%s)",
				product.toString(), getStockQuantity(), getStockStatus());
	}
	
	
}
