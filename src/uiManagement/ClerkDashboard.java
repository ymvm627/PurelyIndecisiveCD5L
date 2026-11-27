package uiManagement;

import java.util.ArrayList;
import java.util.List;
import application.Main;
import donationManagement.DonationTransaction;
import inventoryManagement.InventoryItem;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import productManagement.Product;
import salesManagement.SaleItem;
import salesManagement.SaleTransaction;
import systemManagement.System;
import transactionManagement.Transaction;
import userManagement.User;

/**
 * Clerk POS workspace featuring a 2-column product card catalog and right-side Cart/Donations/History tabs.
 */
public class ClerkDashboard extends Dashboard {
	private List<SaleItem> cartItems;
	private FlowPane productGrid;
    private VBox cartItemsBox;
    private ScrollPane catalogScroll;
    private Label changeLbl;
    private ListView<Transaction> historyListView;
    private Label totalLabel;
    private String activeCategory = "All";
    private String searchQuery = "";

    public ClerkDashboard(Main app, System agriSystem, User currentUser) {
        super(app, agriSystem, currentUser);
    }
    
    /** Builds the main split view with Product Catalog on the left and Cart/Donations/History on the right. */
    @Override
    protected void showDashboardHome() {
    	if (cartItems == null) cartItems = new ArrayList<>();
        if (activeCategory == null) activeCategory = "All";
        if (searchQuery == null) searchQuery = "";
    	
        HBox mainSplit = new HBox(20);

        VBox catalogSide = buildCatalogSection();
        HBox.setHgrow(catalogSide, Priority.ALWAYS);

        TabPane rightDrawer = new TabPane();
        rightDrawer.setMinWidth(350);
        rightDrawer.setPrefWidth(360);
        rightDrawer.setMaxWidth(450);
        rightDrawer.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);
        rightDrawer.getTabs().addAll(
            new Tab("Current Order", buildCartTab()),
            new Tab("Donations", buildDonationTab()),
            new Tab("My History", buildHistoryTab())
        );

        mainSplit.getChildren().addAll(catalogSide, rightDrawer);
        switchCenter(mainSplit);
    }
    
    /** Builds the searchable product catalog with category filter pills and a 2-column card grid. */
    private VBox buildCatalogSection() {
        VBox box = new VBox(14);

        HBox topRow = new HBox(12);
        topRow.setAlignment(Pos.CENTER_LEFT);
        Label title = new Label("Product Catalog");
        title.setFont(titleFont);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        TextField searchField = new TextField();
        searchField.setPromptText("Search by product name or ID...");
        searchField.setPrefWidth(230);
        searchField.setStyle(INPUT_STYLE);
        searchField.textProperty().addListener((o, a, newVal) -> {
            searchQuery = newVal.trim().toLowerCase();
            refreshProductGrid();
        });

        topRow.getChildren().addAll(title, spacer, searchField);

        // Category Filter Pills
        HBox categoryRow = new HBox(8);
        String[] categories = {"All", Product.SPREADS, Product.JUICES, Product.SNACKS, Product.SYRUPS};
        List<Button> pillButtons = new ArrayList<>();

        for (String cat : categories) {
            Button pill = new Button(cat);
            pill.setFont(regularFont);
            pill.setStyle(getPillStyle(cat.equals("All")));
            pill.setOnAction(e -> {
                activeCategory = cat;
                for (Button b : pillButtons) {
                    b.setStyle(getPillStyle(false));
                }
                pill.setStyle(getPillStyle(true));
                refreshProductGrid();
            });
            pillButtons.add(pill);
            categoryRow.getChildren().add(pill);
        }

        productGrid = new FlowPane();
        productGrid.setHgap(18);
        productGrid.setVgap(18);
        productGrid.setPadding(new Insets(4, 4, 16, 4));
        refreshProductGrid();

        catalogScroll = new ScrollPane(productGrid);
        catalogScroll.setFitToWidth(true);
        catalogScroll.setStyle("-fx-background: transparent; -fx-background-color: transparent;");
        VBox.setVgrow(catalogScroll, Priority.ALWAYS);

        // Recalculate card widths whenever the window is resized or maximized
        catalogScroll.viewportBoundsProperty().addListener((obs, oldBounds, newBounds) -> {
            updateCardWidths(newBounds.getWidth());
        });

        box.getChildren().addAll(topRow, categoryRow, catalogScroll);
        return box;
    }
    
    /** Sets 2 columns on normal window size and 3 columns when maximized. */
    private void updateCardWidths(double availableWidth) {
        if (availableWidth <= 0) return;

        int columns = 2;
        if (availableWidth >= 680) {
            columns = 3;
        }

        double totalGap = 18.0 * (columns - 1) + 12.0;
        double cardWidth = (availableWidth - totalGap) / columns;

        for (javafx.scene.Node node : productGrid.getChildren()) {
            if (node instanceof VBox) {
                ((VBox) node).setPrefWidth(cardWidth);
            }
        }
    }


    private String getPillStyle(boolean active) {
        if (active) {
            return "-fx-background-color: #264E36; -fx-text-fill: white; -fx-background-radius: 16; -fx-padding: 5 14; -fx-cursor: hand; -fx-font-weight: bold;";
        }
        return "-fx-background-color: #E3EAE2; -fx-text-fill: #162623; -fx-background-radius: 16; -fx-padding: 5 14; -fx-cursor: hand;";
    }

    private void refreshProductGrid() {
        productGrid.getChildren().clear();

        for (InventoryItem item : agriSystem.getInventoryManagement().getInventoryList()) {
            Product p = item.getProduct();
            boolean matchCat = activeCategory.equals("All") || p.getCategory().equals(activeCategory);
            boolean matchText = p.getName().toLowerCase().contains(searchQuery);

            if (matchCat && matchText) {
                productGrid.getChildren().add(makeProductCard(item));
            }
        }
        
        if (catalogScroll != null && catalogScroll.getViewportBounds() != null) {
            updateCardWidths(catalogScroll.getViewportBounds().getWidth());
        }
    }

    private VBox makeProductCard(InventoryItem item) {
        Product p = item.getProduct();
        VBox card = new VBox(10);
        card.setPadding(new Insets(14));
        card.setPrefWidth(250);
        card.setMinWidth(0);
        // Soft Sage Outer Card
        card.setStyle(
            "-fx-background-color: #D9E3D8; " +
            "-fx-background-radius: 14; " +
            "-fx-border-color: #B8C9B7; " +
            "-fx-border-radius: 14;"
        );

        // Pure White Inner Image Box (blends seamlessly with white PNG backgrounds)
        StackPane imgBox = new StackPane(InventoryScreen.loadProductImage(p, 115));
        imgBox.setPrefHeight(135);
        imgBox.setStyle(
            "-fx-background-color: #FFFFFF; " +
            "-fx-background-radius: 10;"
        );


        // Product Name
        Label nameLbl = new Label(p.getName());
        nameLbl.setFont(boldFont);
        nameLbl.setStyle("-fx-text-fill: #162623; -fx-font-size: 15px;");
        nameLbl.setWrapText(true);

        // Description
        Label descLbl = new Label(p.getDescription());
        descLbl.setFont(regularFont);
        descLbl.setStyle("-fx-text-fill: #5C6963; -fx-font-size: 12px;");
        descLbl.setPrefHeight(38);
        descLbl.setWrapText(true);

        // Size + ID Pills + Stock Left Row
        HBox metaRow = new HBox(6);
        metaRow.setAlignment(Pos.CENTER_LEFT);

        Label idLbl = new Label("#" + p.getId());
        idLbl.setStyle("-fx-background-color: #264E36; -fx-text-fill: #FAF9F5; -fx-padding: 3 8; -fx-background-radius: 6; -fx-font-size: 11px; -fx-font-weight: bold;");

        Label sizeLbl = new Label(p.getSize());
        sizeLbl.setStyle("-fx-background-color: #FAF9F5; -fx-text-fill: #162623; -fx-padding: 3 10; -fx-background-radius: 6; -fx-font-size: 11.5px; -fx-font-weight: bold;");

        Region sp = new Region();
        HBox.setHgrow(sp, Priority.ALWAYS);

        Label stockLbl = new Label(item.getStockQuantity() + " left");
        stockLbl.setStyle("-fx-text-fill: #264E36; -fx-font-weight: bold; -fx-font-size: 12px;");
        metaRow.getChildren().addAll(idLbl, sizeLbl, sp, stockLbl);

        // Price Label
        Label priceLbl = new Label(String.format("PHP %.2f", p.getPrice()));
        priceLbl.setFont(titleFont);
        priceLbl.setStyle("-fx-text-fill: #162623; -fx-font-size: 18px;");

        // Add to Cart Button
        Button addBtn = new Button("+ Add to Cart");
        addBtn.setFont(boldFont);
        addBtn.setMaxWidth(Double.MAX_VALUE);
        addBtn.setStyle(PRIMARY_BTN);
        addBtn.setDisable(item.isOutOfStock());
        addBtn.setOnAction(e -> addItemToCart(item));

        card.getChildren().addAll(imgBox, nameLbl, descLbl, metaRow, priceLbl, addBtn);
        return card;
    }

    /** Adds one unit of the selected product to the shopping cart. */
    private void addItemToCart(InventoryItem item) {
        SaleItem existing = null;
        for (SaleItem s : cartItems) {
            if (s.getProductId() == item.getProductId()) {
                existing = s;
                break;
            }
        }

        int nextQty = 1;
        if (existing != null) {
            nextQty = existing.getQuantity() + 1;
        }

        if (nextQty > item.getStockQuantity()) {
        	Dashboard.showModal("Insufficient Stock", "Not enough stock left for " + item.getProductName(), true);
            return;
        }

        if (existing == null) {
            cartItems.add(new SaleItem(item.getProduct(), 1));
        } else {
            existing.addQuantity(1);
        }

        refreshCart();
    }

    private void refreshCart() {
        cartItemsBox.getChildren().clear();
        double total = 0.0;

        if (cartItems.isEmpty()) {
            Label emptyLbl = new Label("Your cart is empty.");
            emptyLbl.setStyle("-fx-text-fill: #5C6963; -fx-padding: 10;");
            cartItemsBox.getChildren().add(emptyLbl);
        } else {
            for (SaleItem item : new ArrayList<>(cartItems)) {
                total += item.getSubtotal();

                VBox rowCard = new VBox(6);
                rowCard.setPadding(new Insets(8, 10, 8, 10));
                rowCard.setStyle("-fx-background-color: #F4F2EC; -fx-background-radius: 10;");

                // Top line: Item Name + Subtotal
                HBox topLine = new HBox();
                Label name = new Label(item.getProductName());
                name.setStyle("-fx-text-fill: #162623; -fx-font-weight: bold; -fx-font-size: 12px;");
                Region sp1 = new Region();
                HBox.setHgrow(sp1, Priority.ALWAYS);
                Label sub = new Label(String.format("PHP %.2f", item.getSubtotal()));
                sub.setStyle("-fx-text-fill: #264E36; -fx-font-weight: bold; -fx-font-size: 12px;");
                topLine.getChildren().addAll(name, sp1, sub);

                // Bottom line: - [Qty] + and Remove button
                HBox controls = new HBox(8);
                controls.setAlignment(Pos.CENTER_LEFT);

                Button minusBtn = new Button("-");
                minusBtn.setStyle("-fx-background-color: #FAF9F5; -fx-border-color: #C8C1B4; -fx-border-radius: 6; -fx-cursor: hand; -fx-padding: 2 8;");
                minusBtn.setOnAction(e -> {
                    if (item.getQuantity() > 1) {
                        item.setQuantity(item.getQuantity() - 1);
                    } else {
                        cartItems.remove(item);
                    }
                    refreshCart();
                });

                // Editable Quantity TextField
                TextField qtyField = new TextField(String.valueOf(item.getQuantity()));
                qtyField.setPrefWidth(48);
                qtyField.setAlignment(Pos.CENTER);
                qtyField.setStyle("-fx-background-color: #FAF9F5; -fx-border-color: #C8C1B4; -fx-border-radius: 6; -fx-background-radius: 6; -fx-padding: 2 4; -fx-font-weight: bold; -fx-text-fill: #162623;");

                Runnable applyTypedQty = () -> {
                    try {
                        int newQty = Integer.parseInt(qtyField.getText().trim());
                        int maxStock = agriSystem.getInventoryManagement().checkStock(item.getProductId());

                        if (newQty <= 0) {
                            cartItems.remove(item);
                            refreshCart();
                        } else if (newQty > maxStock) {
                            Dashboard.showModal("Stock Limit", "Only " + maxStock + " units of " + item.getProductName() + " available.", true);
                            qtyField.setText(String.valueOf(item.getQuantity()));
                        } else {
                            item.setQuantity(newQty);
                            refreshCart();
                        }
                    } catch (NumberFormatException ex) {
                        qtyField.setText(String.valueOf(item.getQuantity()));
                    }
                };

                // Apply when pressing Enter OR when clicking outside the text field
                qtyField.setOnAction(e -> applyTypedQty.run());
                qtyField.focusedProperty().addListener((obs, wasFocused, isNowFocused) -> {
                    if (!isNowFocused) {
                        applyTypedQty.run();
                    }
                });


                Button plusBtn = new Button("+");
                plusBtn.setStyle("-fx-background-color: #FAF9F5; -fx-border-color: #C8C1B4; -fx-border-radius: 6; -fx-cursor: hand; -fx-padding: 2 8;");
                plusBtn.setOnAction(e -> {
                    int maxStock = agriSystem.getInventoryManagement().checkStock(item.getProductId());
                    if (item.getQuantity() + 1 <= maxStock) {
                        item.addQuantity(1);
                        refreshCart();
                    } else {
                    	Dashboard.showModal("Stock Limit", "Maximum available stock reached.", true);
                    }
                });

                Region sp2 = new Region();
                HBox.setHgrow(sp2, Priority.ALWAYS);

                Button removeBtn = new Button("Remove");
                removeBtn.setStyle("-fx-background-color: transparent; -fx-text-fill: #C93B3B; -fx-cursor: hand; -fx-font-size: 11px;");
                removeBtn.setOnAction(e -> {
                    cartItems.remove(item);
                    refreshCart();
                });

                controls.getChildren().addAll(minusBtn, qtyField, plusBtn, sp2, removeBtn);
                rowCard.getChildren().addAll(topLine, controls);
                cartItemsBox.getChildren().add(rowCard);
            }
        }

        totalLabel.setText(String.format("Total: PHP %.2f", total));
    }

    private VBox buildCartTab() {
        VBox box = new VBox(12);
        box.setPadding(new Insets(18));
        box.setStyle(CARD_WHITE);

        Label title = new Label("Customer Cart");
        title.setFont(titleFont);
        title.setStyle("-fx-text-fill: #162623; -fx-font-size: 18px;");

        cartItemsBox = new VBox(8);
        ScrollPane cartScroll = new ScrollPane(cartItemsBox);
        cartScroll.setFitToWidth(true);
        cartScroll.setStyle("-fx-background: transparent; -fx-background-color: transparent;");
        VBox.setVgrow(cartScroll, Priority.ALWAYS);

        totalLabel = new Label("Total: PHP 0.00");
        totalLabel.setFont(titleFont);
        totalLabel.setStyle("-fx-text-fill: #162623; -fx-font-size: 20px;");

        TextField customerInput = new TextField();
        customerInput.setPromptText("Enter customer name");
        customerInput.setStyle(INPUT_STYLE);

        TextField cashInput = new TextField();
        cashInput.setPromptText("Cash Paid (PHP)");
        cashInput.setStyle(INPUT_STYLE);

        changeLbl = new Label("Change Due: PHP 0.00");
        changeLbl.setStyle("-fx-text-fill: #162623; -fx-font-weight: bold;");

        cashInput.textProperty().addListener((o, a, val) -> {
            if (val == null || val.trim().isEmpty()) {
                changeLbl.setText("Change Due: PHP 0.00");
                return;
            }
            try {
                double paid = Double.parseDouble(val.trim().replace(",", ""));
                double total = 0.0;
                for (SaleItem s : cartItems) {
                    total += s.getSubtotal();
                }
                changeLbl.setText(String.format("Change Due: PHP %.2f", Math.max(0.0, paid - total)));
            } catch (NumberFormatException ex) {
                changeLbl.setText("Change Due: PHP 0.00");
            }
        });


        Button clearBtn = new Button("Clear");
        clearBtn.setFont(boldFont);
        clearBtn.setStyle(OUTLINE_BTN);

        Button completeBtn = new Button("Complete Sale");
        completeBtn.setFont(boldFont);
        completeBtn.setMaxWidth(Double.MAX_VALUE);
        completeBtn.setStyle(PRIMARY_BTN);
        HBox.setHgrow(completeBtn, Priority.ALWAYS);

        Label statusBanner = new Label("");
        statusBanner.setWrapText(true);
        statusBanner.setStyle("-fx-text-fill: #264E36; -fx-font-weight: bold; -fx-font-size: 12px;");

        clearBtn.setOnAction(e -> {
            cartItems.clear();
            customerInput.clear();
            cashInput.clear();
            changeLbl.setText("Change Due: PHP 0.00");
            statusBanner.setText("");
            refreshCart();
        });

        completeBtn.setOnAction(e -> {
            String rawCash = cashInput.getText().trim().replace(",", "");
            if (rawCash.isEmpty()) {
                Dashboard.showModal("Invalid Input", "Please enter the cash amount paid.", true);
                return;
            }

            double paid;
            try {
                paid = Double.parseDouble(rawCash);
            } catch (NumberFormatException ex) {
                Dashboard.showModal("Invalid Input", "Cash Paid must be a valid number (e.g., 500 or 500.00).", true);
                return;
            }

            if (Double.isNaN(paid) || Double.isInfinite(paid) || paid > 100000000.0) {
                Dashboard.showModal("Invalid Input", "Please enter a realistic cash amount.", true);
                return;
            }

            try {
                SaleTransaction sale = agriSystem.processSale(customerInput.getText(), cartItems, paid);

                statusBanner.setText(sale.getTransactionId() + " completed! Change Due: PHP " + String.format("%.2f", sale.getChange()));

                cartItems.clear();
                customerInput.clear();
                cashInput.clear();
                changeLbl.setText("Change Due: PHP 0.00");
                refreshCart();
                refreshProductGrid();
                refreshHistory();
                refreshWallet();
            } catch (Exception ex) {
                Dashboard.showModal("Sale Error", ex.getMessage(), true);
            }
        });


        refreshCart();
        HBox btnRow = new HBox(10, clearBtn, completeBtn);
        box.getChildren().addAll(title, cartScroll, totalLabel, customerInput, cashInput, changeLbl, statusBanner, btnRow);
        return box;
    }

    
    /** Builds the Cash and Item Donation recording tab. */
    private VBox buildDonationTab() {
        VBox box = new VBox(12);
        box.setPadding(new Insets(18));
        box.setStyle(CARD_WHITE);

        Label title = new Label("Record Donation");
        title.setFont(titleFont);
        title.setStyle("-fx-text-fill: #162623; -fx-font-size: 18px;");

        ComboBox<String> typeBox = new ComboBox<>();
        typeBox.getItems().addAll(DonationTransaction.CASH, DonationTransaction.ITEM);
        typeBox.setValue(DonationTransaction.CASH);
        typeBox.setMaxWidth(Double.MAX_VALUE);
        typeBox.setStyle(INPUT_STYLE);

        TextField donorInput = new TextField();
        donorInput.setPromptText("Donor Name");
        donorInput.setStyle(INPUT_STYLE);

        TextField valInput = new TextField();
        valInput.setPromptText("Cash Amount (PHP)");
        valInput.setStyle(INPUT_STYLE);

        typeBox.setOnAction(e -> {
            if (DonationTransaction.CASH.equals(typeBox.getValue())) {
                valInput.setPromptText("Cash Amount (PHP)");
            } else {
                valInput.setPromptText("Donated Item Name");
            }
            valInput.clear();
        });

        Label donationStatusLabel = new Label("");
        donationStatusLabel.setWrapText(true);
        donationStatusLabel.setStyle("-fx-text-fill: #264E36; -fx-font-weight: bold; -fx-font-size: 12px;");

        Button saveBtn = new Button("Save Donation");
        saveBtn.setFont(boldFont);
        saveBtn.setMaxWidth(Double.MAX_VALUE);
        saveBtn.setStyle(PRIMARY_BTN);
        saveBtn.setOnAction(e -> {
            try {
                if (DonationTransaction.CASH.equals(typeBox.getValue())) {
                    agriSystem.recordCashDonation(donorInput.getText(), Double.parseDouble(valInput.getText().trim()));
                } else {
                    agriSystem.recordItemDonation(donorInput.getText(), valInput.getText());
                }
                donationStatusLabel.setText("✓ Donation recorded successfully!");
                donorInput.clear();
                valInput.clear();
                refreshHistory();
                refreshWallet();
            } catch (NumberFormatException ex) {
                Dashboard.showModal("Invalid Input", "Please enter a valid cash amount.", true);
            } catch (Exception ex) {
                Dashboard.showModal("Donation Error", ex.getMessage(), true);
            }
        });

        box.getChildren().addAll(title, typeBox, donorInput, valInput, donationStatusLabel, saveBtn);
        return box;
    }

    /** Builds the shift transaction history tab with readable transaction info, View Details, and Void. */
    private VBox buildHistoryTab() {
        VBox box = new VBox(12);
        box.setPadding(new Insets(18));
        box.setStyle(CARD_WHITE);

        Label title = new Label("My History");
        title.setFont(titleFont);
        title.setStyle("-fx-text-fill: #162623; -fx-font-size: 18px;");

        historyListView = new ListView<>();
        VBox.setVgrow(historyListView, Priority.ALWAYS);

        historyListView.setCellFactory(list -> new ListCell<>() {
            @Override
            protected void updateItem(Transaction txn, boolean empty) {
                super.updateItem(txn, empty);
                if (empty || txn == null) {
                    setText(null);
                    setStyle("");
                } else {
                    setText(String.format("%s | %s [%s]\nPHP %.2f — %s",
                        txn.getTransactionId(),
                        txn.getTransactionType(),
                        txn.getStatusLabel(),
                        txn.getAmount(),
                        txn.getTransactionDetails()
                    ));
                    setWrapText(true);
                    if (txn.isVoided()) {
                        setStyle("-fx-text-fill: #9E2A2B; -fx-padding: 6;");
                    } else {
                        setStyle("-fx-text-fill: #162623; -fx-padding: 6;");
                    }
                }
            }
        });

        refreshHistory();

        Button detailsBtn = new Button("View Selected Details");
        detailsBtn.setFont(boldFont);
        detailsBtn.setMaxWidth(Double.MAX_VALUE);
        detailsBtn.setStyle(OUTLINE_BTN);
        detailsBtn.setOnAction(e -> {
            Transaction selected = historyListView.getSelectionModel().getSelectedItem();
            if (selected != null) {
                TransactionFlowScreen.showTransactionDetailsModal(selected);
            }
        });

        Button voidBtn = new Button("Void Selected Transaction");
        voidBtn.setFont(boldFont);
        voidBtn.setMaxWidth(Double.MAX_VALUE);
        voidBtn.setStyle(DANGER_BTN);
        voidBtn.setOnAction(e -> {
            Transaction selected = historyListView.getSelectionModel().getSelectedItem();
            if (selected == null) return;
            try {
                agriSystem.voidTransaction(selected.getTransactionId());
                refreshHistory();
                refreshProductGrid();
                refreshWallet();
            } catch (Exception ex) {
                Dashboard.showModal("Void Error", ex.getMessage(), true);
            }
        });

        box.getChildren().addAll(title, historyListView, detailsBtn, voidBtn);
        return box;
    }

    private void refreshHistory() {
        if (historyListView != null) {
            historyListView.getItems().setAll(agriSystem.getTransactionManagement().getTransactionsByClerk(currentUser.getUsername()));
        }
    }
}




