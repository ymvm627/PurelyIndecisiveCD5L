package systemManagement;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.PrintWriter;
import java.io.Serializable;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import donationManagement.DonationTransaction;
import inventoryManagement.InventoryManagement;
import productManagement.Product;
import productManagement.ProductCatalog;
import salesManagement.SaleItem;
import salesManagement.SaleTransaction;
import transactionManagement.Transaction;
import transactionManagement.TransactionManagement;
import transactionManagement.Wallet;
import userManagement.Clerk;
import userManagement.Manager;
import userManagement.User;
import userManagement.UserManagement;

public class System implements Serializable {
    private static final long serialVersionUID = 1L;
    private static final String SAVE_FILE = "purely_pulpy_data.dat";
    
    // SUBSYSTEMS
    private final ProductCatalog productCatalog;
    private final InventoryManagement inventoryManagement;
    private final TransactionManagement transactionManagement;
    private final Wallet wallet;
    private final UserManagement userManagement;
    private List<String> managerNotifications = new java.util.ArrayList<>();
    
    // ACTIVE SESSION
    private transient User currentUser;
    
    // CONSTRUCTOR
    public System() {
    	this.productCatalog = new ProductCatalog();
    	this.inventoryManagement = new InventoryManagement(this.productCatalog);
    	this.transactionManagement = new TransactionManagement();
    	this.wallet = new Wallet();
    	this.userManagement = new UserManagement();
    }

    
    // ==================== PERSISTENCE (SAVE AND LOAD) ====================
    public static System loadOrCreate() {
    	File file = new File(SAVE_FILE);
    	if (file.exists()) {
    		try {
    			FileInputStream fis = new FileInputStream(file);
    			ObjectInputStream ois = new ObjectInputStream(fis);
    			System loadedSystem = (System) ois.readObject();
    			ois.close();
    			loadedSystem.exportReadableFile();
    			return loadedSystem;
    		} catch (IOException | ClassNotFoundException e) {
    			e.printStackTrace();
    		}
    	}
    	System newSystem = new System();
    	newSystem.saveData();
    	return newSystem;
    }
    
    public void saveData() {
    	try {
    		FileOutputStream fos = new FileOutputStream(SAVE_FILE);
    		ObjectOutputStream oos = new ObjectOutputStream(fos);
    		oos.writeObject(this);
    		oos.close();
    		
    		exportReadableFile();
    	} catch (IOException e) {
    		e.printStackTrace();
    	}
    }
    
    public void exportReadableFile() {
        try (PrintWriter writer = new PrintWriter("purely_pulpy_readable.txt")) {
            writer.println("============================================================");
            writer.println("             PURELY PULPY — SYSTEM DATA RECORD              ");
            writer.println("============================================================\n");

            writer.println("[ STORE WALLET ]");
            writer.printf("  Current Balance      : PHP %.2f%n", wallet.getCurrentBalance());
            writer.printf("  Total Sales Revenue  : PHP %.2f%n", wallet.getTotalSalesRevenue());
            writer.printf("  Total Cash Donations : PHP %.2f%n%n", wallet.getTotalCashDonations());

            writer.println("[ PRODUCTS & INVENTORY ]");
            for (inventoryManagement.InventoryItem item : inventoryManagement.getInventoryList()) {
                Product p = item.getProduct();
                writer.printf("  #%-4d | %-26s | %-8s | %-8s | PHP %7.2f | Stock: %3d (%s)%n",
                    p.getId(), p.getName(), p.getSize(), p.getCategory(),
                    p.getPrice(), item.getStockQuantity(), item.getStockStatus());
            }
            writer.println();

            writer.println("[ TRANSACTION FLOW ]");
            for (Transaction t : transactionManagement.getTransactionList()) {
                writer.printf("  %-8s | %-16s | %-15s | @%-10s | PHP %8.2f | %-9s | %s%n",
                    t.getTransactionId(), t.getFormattedTimestamp(), t.getTransactionType(),
                    t.getClerkUsername(), t.getAmount(), t.getStatusLabel(), t.getTransactionDetails());
            }
            writer.println();

            writer.println("[ MANAGER NOTIFICATIONS ]");
            if (managerNotifications != null) {
                for (String alert : managerNotifications) {
                    writer.println("  • " + alert);
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
    
    
    // ==================== AUTHENTICATION ====================
    public User login(String username, String password) {
    	User authenticated = userManagement.authenticate(username, password);
    	this.currentUser = authenticated;
    	return authenticated;
    }
    
    public void logout() {
    	this.currentUser = null;
    }
    
    public void registerAccount(String username, String password, String fullName, String role) {
    	if (Manager.ROLE_MANAGER.equalsIgnoreCase(role)) {
    		userManagement.registerUser(new Manager(username, password, fullName));
    	} else if (Clerk.ROLE_CLERK.equalsIgnoreCase(role)) {
    		userManagement.registerUser(new Clerk(username, password, fullName));
    	} else {
    		throw new IllegalArgumentException("Invalid role selected. Must be Manager or Clerk.");
    	}
    	saveData();
    }
    
    public User getCurrentUser() {
    	return currentUser;
    }
    
    public void requireLoggedInUser() {
    	if (currentUser == null) {
    		throw new IllegalStateException("No user is currently logged in.");
    	}
    }
    
    
    // ==================== PRODUCT AND INVENTORY MANAGEMENT ====================
    public void addNewProduct(String name, String description, double price, String category, String size, int initialStock) {
    	requireLoggedInUser();
    	if (!currentUser.canManageProducts()) {
    		throw new SecurityException("ACCESS DENIED: Only Managers can add new products.");
    	}
    	if (initialStock < 0) {
    		throw new IllegalArgumentException("Initial stock cannot be negative.");
    	}
    	
    	productCatalog.createAndAddProduct(name, description, price, category, size);
    
    	// Retrieve the newly created product and register its initial stock in inventory
    	Product created = null;
    	for (Product p : productCatalog.getAllProducts().values()) {
    		if (p.getName().equalsIgnoreCase(name.trim())) {
    			created = p;
    			break;
    		}
    	}
    	if (created != null) {
    		inventoryManagement.registerProductToInventory(created, initialStock);
    	}
    	saveData();
    }
    
    public void removeProduct(int productId) {
        requireLoggedInUser();
        if (!currentUser.canManageProducts()) {
            throw new SecurityException("ACCESS DENIED: Only Managers can remove products.");
        }
        inventoryManagement.removeProduct(productId);

        Product removed = productCatalog.getProductByID(productId);
        if (removed != null) {
            if (managerNotifications != null) {
                String targetName = removed.getName().toLowerCase();
                managerNotifications.removeIf(msg -> msg.toLowerCase().contains(targetName));
            }
            productCatalog.removeProduct(productId);
        }

        saveData();
    }

    
    public void restockProduct(int productId, int quantity) {
        requireLoggedInUser();
        if (!currentUser.canRestockInventory()) {
            throw new SecurityException("ACCESS DENIED: Only Managers can restock products.");
        }
        inventoryManagement.restockProduct(productId, quantity);

        // Automatically remove alerts only if stock is now above the low-stock threshold (> 10)
        inventoryManagement.InventoryItem item = inventoryManagement.getInventoryItem(productId);
        if (item != null && !item.isLowStock() && !item.isOutOfStock() && managerNotifications != null) {
            String targetName = item.getProductName().toLowerCase();
            managerNotifications.removeIf(msg -> msg.toLowerCase().contains(targetName));
        }

        saveData();
    }
    
    
    // ==================== SALES, DONATIONS, AND WALLET ====================
    public SaleTransaction processSale(String customerName, List<SaleItem> cartItems, double amountPaid) {
    	requireLoggedInUser();
        if (cartItems == null || cartItems.isEmpty()) {
            throw new IllegalArgumentException("Cart cannot be empty.");
        }

        // Build quantity map for stock validation & deduction
        Map<Integer, Integer> quantityMap = new LinkedHashMap<>();
        for (SaleItem item : cartItems) {
            int id = item.getProductId();
            quantityMap.put(id, quantityMap.getOrDefault(id, 0) + item.getQuantity());
        }

        // Validate customer name, payment, and build transaction first
        String txnId = transactionManagement.generateTransactionId();
        SaleTransaction sale = new SaleTransaction(txnId, currentUser.getUsername(), customerName, cartItems, amountPaid);

        // Deduct stock atomically, record transaction, and add cash to wallet
        inventoryManagement.deductAll(quantityMap);
        transactionManagement.recordTransaction(sale);
        wallet.processTransaction(sale);

        saveData();
        return sale;
    }

    public DonationTransaction recordCashDonation(String donorName, double cashAmount) {
    	requireLoggedInUser();
    	String txnId = transactionManagement.generateTransactionId();
    	DonationTransaction donation = new DonationTransaction(txnId, currentUser.getUsername(), donorName, cashAmount);
    	
    	transactionManagement.recordTransaction(donation);
    	wallet.processTransaction(donation);
    	
    	saveData();
    	return donation;    	
    }
    
    public DonationTransaction recordItemDonation(String donorName, String itemName) {
    	requireLoggedInUser();
    	String txnId = transactionManagement.generateTransactionId();
    	DonationTransaction donation = new DonationTransaction(txnId, currentUser.getUsername(), donorName, itemName);
    	
    	transactionManagement.recordTransaction(donation);
    	wallet.processTransaction(donation);
    	
    	saveData();
    	return donation;    	
    }
    
    public void voidTransaction(String transactionId) {
    	requireLoggedInUser();
    	Transaction target = transactionManagement.getTransactionById(transactionId);
    	if (target == null) {
    		throw new IllegalArgumentException("Transaction ID not found: " + transactionId);
    	}
    	
    	// Clerks can only void their own transaction; Managers can void any 
    	if (!currentUser.canViewAllClerkSales() && !target.getClerkUsername().equalsIgnoreCase(currentUser.getUsername())) {
    		throw new SecurityException("Clerks can only void transactions they recorded themselves.");
    	}
    	
    	// Mark voided, reverse wallet cash, restore stock if it was a sale
    	Transaction voidedTxn = transactionManagement.voidTransaction(transactionId);
    	wallet.reverseVoidedTransaction(voidedTxn);
    	
    	if (voidedTxn instanceof SaleTransaction) {
    		SaleTransaction sale = (SaleTransaction) voidedTxn;
    		inventoryManagement.returnStock(sale.getItemQuantityMap());
    	}
    	saveData();
    }

    public void sendManagerAlert(String message) {
        if (managerNotifications == null) {
            managerNotifications = new java.util.ArrayList<>();
        }
        managerNotifications.add(0, message); // Adds newest alert at the top
        saveData();
    }

    public List<String> getManagerNotifications() {
        if (managerNotifications == null) {
            managerNotifications = new java.util.ArrayList<>();
        }
        return managerNotifications;
    }

    public void clearManagerNotifications() {
        if (managerNotifications != null) {
            managerNotifications.clear();
            saveData();
        }
    }
    
    public void resetTransactionsAndData() {
        requireLoggedInUser();
        if (!currentUser.canManageProducts()) {
            throw new SecurityException("ACCESS DENIED: Only Managers can reset system data.");
        }

        transactionManagement.getTransactionList().clear();
        if (managerNotifications != null) {
            managerNotifications.clear();
        }
        wallet.reset();
        productCatalog.reset();
        inventoryManagement.reset(productCatalog);
        transactionManagement.reset();

        saveData();
    }

    
    // ==================== SUBSYSTEM GETTERS ====================
    public ProductCatalog getProductCatalog() {
    	return productCatalog;
    }
    
    public InventoryManagement getInventoryManagement() {
    	return inventoryManagement;
    }
    
    public TransactionManagement getTransactionManagement() {
    	return transactionManagement;
    }
    
    public Wallet getWallet() {
    	return wallet;
    }
    
    public UserManagement getUserManagement() {
    	return userManagement;
    }
}