package productManagement;

import java.io.Serializable;
import java.util.LinkedHashMap;
import java.util.Map;

public class ProductCatalog implements Serializable {
	 private static final long serialVersionUID = 1L;
	
	// Key: ID | Value: Product
	private LinkedHashMap<Integer, Product> products;
	
	// Next free ID for each category. Each counter only goes up so an ID is never reused, even after a product is removed.
	private int nextSpreadsId = 101;
	private int nextJuicesId = 201;
	private int nextSnacksId = 301;
	private int nextSyrupsId = 401;
	private int nextOtherId = 901;	// safety fallback
	
	// CONSTRUCTOR
	public ProductCatalog() {
		this.products = new LinkedHashMap<>();
		loadPurelyPulpyMenu();
	}
	
	// ID generator per category
	private int generateIdByCategory(String category) {
		switch (category) {
		case Product.SPREADS: 	return nextSpreadsId++;
		case Product.JUICES: 	return nextJuicesId++;
		case Product.SNACKS: 	return nextSnacksId++;
		case Product.SYRUPS: 	return nextSyrupsId++;
		default:				return nextOtherId++;	
		}
	}
	
	// Product creator and adder to the product list
	public void createAndAddProduct(String name, String description, double price, String category, String size) {
		if (name == null) {
			throw new IllegalArgumentException("Product name cannot be null.");
		}
		
		// Scan to avoid duplicate names
		for (Product existingProduct : products.values()) {
			if (existingProduct.getName().equalsIgnoreCase(name.trim())) {
				throw new IllegalArgumentException("A product named '" + name.trim() + "' already exists.");
			}
		}
		
		int id = generateIdByCategory(category);
		Product newProduct = new Product(id, name, description, price, category, size);
		this.products.put(id, newProduct);
	}
	
	// Product getter by ID
	public Product getProductByID(int id) {
		return products.get(id);
	}
	
	// Product remover
	public void removeProduct(int id) {
		if (!products.containsKey(id)) {
			throw new IllegalArgumentException("Cannot remove product. ID " + id + " does not exist.");
		}
		products.remove(id);
	}
	
	// Returns a copy, so other classes can't edit the real catalog by accident
	public Map<Integer, Product> getAllProducts() {
		return new LinkedHashMap<>(products);
	}
	
	// JAMS, MARMALADES, AND SPREADS
		private void loadSpreads() {
			createAndAddProduct("Mango Coconut Jam",
					"A thick tropical spread combining real mango pieces with rich coconut cream.",
					95.0,
					Product.SPREADS, 
					"220g");
			createAndAddProduct("Banana Cinnamon Spread",
					"Mashed banana fruit cooked down and spiced with ground cinnamon.",
					95.0,
					Product.SPREADS, 
					"220g");
			createAndAddProduct("Calamansi Ginger Marmalade",
					"A zesty citrus spread made from local calamansi fruit and sharp ginger root.",
					95.0,
					Product.SPREADS, 
					"220g");
			createAndAddProduct("Orange Jam",
					"A classic breakfast spread packed with chopped orange pulp and orange peel.",
					95.0,
					Product.SPREADS, 
					"220g");
			createAndAddProduct("Apple Jam",
					"Apple chunks slow-cooked in pure apple juice.",
					95.0,
					Product.SPREADS, 
					"220g");
			createAndAddProduct("Guava Jam",
					"A traditional tropical spread made from soft pink guava pulp.",
					95.0,
					Product.SPREADS, 
					"220g");
			createAndAddProduct("Mango Caramel Spread",
					"A sweet dessert spread blending ripe mango flesh with buttery caramel syrup.",
					95.0,
					Product.SPREADS, 
					"220g");
			createAndAddProduct("Papaya Pineapple Jam",
					"A tropical fruit blend of chopped ripe papaya and pineapple chunks with a hint of lemongrass.",
					95.0,
					Product.SPREADS, 
					"220g");
			
		}
		
	
		// JUICES
		private void loadJuices() {
			createAndAddProduct("Mango Orange Juice",
					"A simple, refreshing beverage blending pure mango puree and sweet orange juice.",
					80.0,
					Product.JUICES, 
					"350mL");
			createAndAddProduct("Banana Strawberry Juice",
					"A filling breakfast drink made with thick banana mash and crushed strawberry fruit.",
					85.0,
					Product.JUICES, 
					"350mL");
			createAndAddProduct("Apple Strawberry Juice",
					"An everyday fruit juice blend combining clear apple juice and ripe strawberry pieces.",
					85.0,
					Product.JUICES, 
					"350mL");
			createAndAddProduct("Watermelon Melon Juice",
					"A hydrating drink containing real watermelon liquid and sweet melon pulp.",
					70.0,
					Product.JUICES, 
					"350mL");
			createAndAddProduct("Pineapple Orange Juice",
					"A tangy citrus drink featuring crushed pineapple juice and a fresh orange squeeze.",
					80.0,
					Product.JUICES, 
					"350mL");
			createAndAddProduct("Calamansi Pineapple Juice",
					"A balanced fruit blend of local calamansi juice and crushed pineapple bits.",
					75.0,
					Product.JUICES, 
					"350mL");
			createAndAddProduct("Mango Banana Juice",
					"A heavy, velvety juice made with pure mango pulp and thick banana cream.",
					80.0,
					Product.JUICES, 
					"350mL");
			createAndAddProduct("Guava Apple Juice",
					"A smooth fruit beverage blending pink guava juice with clear apple juice.",
					80.0,
					Product.JUICES, 
					"350mL");			
		}

		// SNACKS (Snack Pouches and Snack Bars)
		private void loadSnacks() {
			// Snack Pouches
			createAndAddProduct("Mango Chili Crisps",
					"Crunchy green mango chips seasoned with garlic bits and hot chili spice.",
					65.0,
					Product.SNACKS, 
					"125g");
			createAndAddProduct("Banana Barbecue Crisps",
					"Thinly cut banana slices tossed in a savory barbecue seasoning powder.",
					65.0,
					Product.SNACKS, 
					"125g");
			createAndAddProduct("Apple Sea Salt Crisps",
					"Dehydrated apple pieces lightly dusted with sea salt.",
					65.0,
					Product.SNACKS, 
					"125g");
			createAndAddProduct("Pineapple Sweet Chili Crisps",
					"Dried pineapple bits coated in a sweet chili seasoning flake.",
					65.0,
					Product.SNACKS, 
					"125g");
			createAndAddProduct("Mango Caramel Strips",
					"Chewy mango fruit rolls finished with a sweet caramel drizzle.",
					65.0,
					Product.SNACKS, 
					"125g");
			createAndAddProduct("Banana Cocoa Drops",
					"Soft, bite-sized banana snacks rolled in dark cocoa powder.",
					65.0,
					Product.SNACKS, 
					"125g");
			createAndAddProduct("Strawberry C&C Leather",
					"Chewy strawberry sheets rolled with crushed chocolate cookie crumbs.",
					65.0,
					Product.SNACKS, 
					"125g");
			createAndAddProduct("Apple Cinnamon Bites",
					"Sweet dried apple chunks coated in ground cinnamon spice.",
					65.0,
					Product.SNACKS, 
					"125g");
			
			// Snack Bars
			createAndAddProduct("Mango Coconut Protein Bar",
					"A chewy protein bar packed with dehydrated mango pieces and shredded coconut flakes.",
					45.0,
					Product.SNACKS, 
					"55g");
			createAndAddProduct("Banana C&C Protein Bar",
					"A breakfast protein bar mixing mashed banana fruit and crushed chocolate biscuits.",
					45.0,
					Product.SNACKS, 
					"55g");
			createAndAddProduct("Strawberry Dark Choco Protein Bar",
					"An energy bar containing dried strawberry bits and dark chocolate chunks.",
					45.0,
					Product.SNACKS, 
					"55g");
			createAndAddProduct("Pineapple Caramel Protein Bar",
					"A fruit-based protein bar featuring chewy pineapple pieces and a sweet caramel drizzle.",
					45.0,
					Product.SNACKS, 
					"55g");
			createAndAddProduct("Apple Salted Caramel Oat Bar",
					"Toasted whole oats mixed with apple bits and finished with a salted caramel glaze.",
					45.0,
					Product.SNACKS, 
					"55g");
			createAndAddProduct("Calamansi Citrus Oat Bar",
					"A high-fiber rolled oat bar flavored with sour local calamansi juice.",
					45.0,
					Product.SNACKS, 
					"55g");
			createAndAddProduct("Orange Dark Choco Oat Bar",
					"Hearty oat grains packed with orange fruit bits and a bittersweet dark chocolate drizzle.",
					45.0,
					Product.SNACKS, 
					"55g");
			createAndAddProduct("Banana Toffee Oat Bar",
					"A chewy whole oat bar loaded with banana fruit pieces and crunchy toffee bits.",
					45.0,
					Product.SNACKS, 
					"55g");
		}
		
		// SYRUPS
		private void loadSyrups() {
			createAndAddProduct("Mango Syrup",
					"A thick pour-over dessert syrup made from real mango puree.",
					85.0,
					Product.SYRUPS, 
					"250mL");
			createAndAddProduct("Banana Syrup",
					"A rich topping syrup crafted from slow-cooked ripe banana.",
					85.0,
					Product.SYRUPS, 
					"250mL");
			createAndAddProduct("Calamansi Syrup",
					"A sharp citrus syrup concentrate made from calamansi juice.",
					85.0,
					Product.SYRUPS, 
					"250mL");
			createAndAddProduct("Strawberry Syrup",
					"A vibrant topping syrup containing strawberry juice and natural red berry extract.",
					85.0,
					Product.SYRUPS, 
					"250mL");
			createAndAddProduct("Pineapple Syrup",
					"A tropical dessert syrup made from pineapple juice concentrate.",
					85.0,
					Product.SYRUPS, 
					"250mL");
			createAndAddProduct("Orange Syrup",
					"An aromatic citrus glaze blending sweet orange juice and orange extract.",
					85.0,
					Product.SYRUPS, 
					"250mL");
			createAndAddProduct("Apple Syrup",
					"A warm pour-over syrup combining apple juice and ground cinnamon.",
					85.0,
					Product.SYRUPS, 
					"250mL");
			createAndAddProduct("Watermelon Syrup",
					"A light, sweet fruit syrup made from watermelon juice extract.",
					85.0,
					Product.SYRUPS, 
					"250mL");
		}
		
		private void loadPurelyPulpyMenu() {
			try {
				loadSpreads();
				loadJuices();
				loadSnacks();
				loadSyrups();
			} catch (Exception e) {
				System.err.println("Error in loading the Purely Pulpy Menu: " + e.getMessage());
			}
		}
		
	    public void reset() {
	        products.clear();
	        loadPurelyPulpyMenu(); // Replace with the exact helper method called in your ProductCatalog constructor
	    }

}
