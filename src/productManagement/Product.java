package productManagement;

import java.io.Serializable;

public final class Product implements Serializable {
	private static final long serialVersionUID = 1L;
	
	// ATTRIBUTES OF A PRODUCT (Strictly Immutable)
	private final int id;
	private final String name;
	private final String description;
	private final double price;
	private final String category;
	private final String size;
	
	// PRODUCT CATEGORIES
	public static final String SPREADS = "Spreads";
	public static final String JUICES = "Juices";
	public static final String SNACKS = "Snacks";
	public static final String SYRUPS = "Syrups";
	
	// CONSTRUCTOR
	public Product(int id, String name, String description, double price, String category, String size) {
		if (id <= 0) {
			throw new IllegalArgumentException("Product ID must be a positive non-zero integer.");
		}
		validateStringInput(name, "Product Name");
		validateStringInput(description, "Product Description");
		if (price < 0.0) {
			throw new IllegalArgumentException("Product price cannot be negative.");
		}
		validateCategory(category);
		validateStringInput(size, "Product Size/Unit");
		
		this.id = id;
		this.name = name.trim();
		this.description = description.trim();
		this.price = price;
		this.category = category;
		this.size = size.trim();
	}
	
	private void validateStringInput(String input, String fieldName) {
		if (input == null || input.trim().isEmpty()) {
			throw new IllegalArgumentException(fieldName + " cannot be empty or left blank.");
		}
	}
			
	private void validateCategory(String category) {
		validateStringInput(category, "Product Category");
		if (!category.equals(SPREADS) && !category.equals(JUICES) &&
			!category.equals(SNACKS) && !category.equals(SYRUPS)) {
			throw new IllegalArgumentException("Invalid product category provided: " + category);
		}
	}

	// GETTERS
	public int getId() {
		return id;
	}
	
	public String getName() {
		return name;
	}
	
	public String getDescription() {
		return description;
	}
	
	public double getPrice() {
		return price;
	}
	
	public String getCategory() {
		return category;
	}
	
	public String getSize() {
		return size;
	}
	
	// For UI Purposes
	public String getFormattedPrice() {
		return String.format("₱%.2f", this.price);
	}
	
	@Override
	public String toString() {
		return String.format("[%d] %s (%s) - %s", id, name, size, getFormattedPrice());
	}

}
