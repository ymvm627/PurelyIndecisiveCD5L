package inventoryManagement;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import java.util.LinkedHashMap;
import java.util.Map;
import productManagement.Product;
import productManagement.ProductCatalog;

public class InventoryManagement implements Serializable {
	private static final long serialVersionUID = 1L;
	public static final int DEFAULT_INITIAL_STOCK = 15;
	
	// Key: Product ID (Integer) | Value: InventoryItem
	private final Map<Integer, InventoryItem> inventoryMap;
	
	public InventoryManagement(ProductCatalog catalog) {
		if (catalog == null) {
			throw new IllegalArgumentException("Product Catalog cannot be null.");
		}
		this.inventoryMap = new LinkedHashMap<>();
		initializeInventory(catalog);
	}
	
	// Register a new product into the inventory ledger
	public void registerProductToInventory(Product product, int initialStock) {
		if (product == null) {
			throw new IllegalArgumentException("Cannot register a null product to inventory.");
		}
		if (inventoryMap.containsKey(product.getId())) {
			throw new IllegalArgumentException("Product ID " + product.getId() + " is already tracked in inventory.");
		}
		InventoryItem newItem = new InventoryItem(product, initialStock);
		inventoryMap.put(product.getId(), newItem);
	}
	
	// Replenish stock (MANAGER ONLY)
	public void restockProduct(int productId, int quantity) {
		InventoryItem item = getRequiredItem(productId);
		item.addStock(quantity);
	}
	
	// Check current stock level for a product
	public int checkStock(int productId) {
		InventoryItem item = inventoryMap.get(productId);
		if (item != null) {
			return item.getStockQuantity();
		} else {
			return 0;
		}
	}
	
	// Retrieve a single InventoryItem
	public InventoryItem getInventoryItem(int productId) {
		return inventoryMap.get(productId);
	}
	
	// Deduct stock for a single item
	public void deductStock(int productId, int quantity) {
		InventoryItem item = getRequiredItem(productId);
		item.removeStock(quantity);
	}
	
	// Batch deduction for customer checkout
	public void deductAll(Map<Integer, Integer> cart) {
		if (cart == null || cart.isEmpty()) {
			throw new IllegalArgumentException("Cart cannot be empty during stock deduction.");
		}
		
		// Validate availability for all items first
		for (Map.Entry<Integer, Integer> entry : cart.entrySet()) {
			int productId = entry.getKey();
			int requestedQty = entry.getValue();
			
			InventoryItem item = getRequiredItem(productId);
			if (requestedQty <= 0) {
				throw new IllegalArgumentException("Requested quantity for " + item.getProductName() + " must be positive.");
			}
			if (item.getStockQuantity() < requestedQty) {
				throw new IllegalArgumentException("Insufficient stock for " + item.getProductName() +
													"! Available: " + item.getStockQuantity() + ", Requested: " + requestedQty);
			}
		}
		
		// Deduct stock if all items pass the validity test
		for (Map.Entry<Integer, Integer> entry : cart.entrySet()) {
			inventoryMap.get(entry.getKey()).removeStock(entry.getValue());
		}
	}
	
	// Restore stock when a CLERK voids a transaction
	public void returnStock(Map<Integer, Integer> items) {
		if (items == null || items.isEmpty()) {
			return;
		}
		for (Map.Entry<Integer, Integer> entry : items.entrySet()) {
			restockProduct(entry.getKey(), entry.getValue());
		}
	}
	
	// Remove a product from inventory (when MANAGER deletes a product)
	public void removeProduct(int productId) {
		if (!inventoryMap.containsKey(productId)) {
			throw new IllegalArgumentException("Product ID " + productId + " does not exist in the inventory.");
		}
		inventoryMap.remove(productId);
	}
	
	// Get the Inventory List
	public List<InventoryItem> getInventoryList() {
		return new ArrayList<>(inventoryMap.values());
	}
	
	// Filter helpers for Manager Dashboard alerts
	public List<InventoryItem> getLowStockItems() {
		List<InventoryItem> lowStock = new ArrayList<>();
		for (InventoryItem item : inventoryMap.values()) {
			if (item.isLowStock()) {
				lowStock.add(item);
			}
		}
		return lowStock;
	}
	
	public List<InventoryItem> getOutOfStockItems() {
		List<InventoryItem> outOfStock = new ArrayList<>();
		for (InventoryItem item : inventoryMap.values()) {
			if (item.isOutOfStock()) {
				outOfStock.add(item);
			}
		}
		return outOfStock;
 	}
	
	private InventoryItem getRequiredItem(int productId) {
		InventoryItem item = inventoryMap.get(productId);
		if (item == null) {
			throw new IllegalArgumentException("Product ID " + productId + " is not tracked in inventory.");
		}
		return item;
	}
	
	private void initializeInventory(ProductCatalog catalog) {
		for (Product product : catalog.getAllProducts().values()) {
			registerProductToInventory(product, DEFAULT_INITIAL_STOCK);
		}
	}
	
    public void reset(ProductCatalog catalog) {
        inventoryMap.clear();
        initializeInventory(catalog); 
    }


}
