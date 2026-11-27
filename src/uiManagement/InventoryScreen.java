package uiManagement;

import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;
import inventoryManagement.InventoryItem;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.stage.Modality;
import javafx.stage.Stage;
import productManagement.Product;
import systemManagement.System;
import userManagement.User;

/**
 * Displays produce inventory with thumbnails, centered columns, status badges,
 * and View Info / Restock actions.
 */
public class InventoryScreen {
    private static final Map<String, Image> IMAGE_CACHE = new HashMap<>();

    private final VBox rootLayout;
    private final Dashboard dash;
    private TableView<InventoryItem> inventoryTable;
    private Label totalProductVal;
    private Label lowStockVal;
    private Label outOfStockVal;

    public InventoryScreen(System agriSystem, User currentUser, Dashboard dash) {
        this.dash = dash;
        this.rootLayout = new VBox(16);

        HBox headerRow = buildHeader(agriSystem, currentUser);
        HBox statsRow = buildStatsRow();
        HBox filterRow = buildFiltersAndTable(agriSystem, currentUser);

        rootLayout.getChildren().addAll(headerRow, statsRow, filterRow, inventoryTable);
        refreshScreen(agriSystem);
    }
    
    /** Builds the top title and Manager "Restock All" and "+ Add Product" buttons. */
    private HBox buildHeader(System agriSystem, User currentUser) {
        HBox headerRow = new HBox(12);
        headerRow.setAlignment(Pos.CENTER_LEFT);

        Label title = new Label("Inventory Management");
        title.setFont(dash.titleFont);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        headerRow.getChildren().addAll(title, spacer);

        if (currentUser.canManageProducts()) {
            Button restockAllBtn = new Button("Restock All");
            restockAllBtn.setFont(dash.boldFont);
            restockAllBtn.setStyle(Dashboard.OUTLINE_BTN);
            restockAllBtn.setOnAction(e -> showRestockAllModal(agriSystem));

            Button addProductBtn = new Button("+ Add Product");
            addProductBtn.setFont(dash.boldFont);
            addProductBtn.setStyle(Dashboard.PRIMARY_BTN);
            addProductBtn.setOnAction(e -> showAddProductDialog(agriSystem));

            headerRow.getChildren().addAll(restockAllBtn, addProductBtn);
        }
        return headerRow;
    }

    /** Builds the 3 horizontal KPI summary cards. */
    private HBox buildStatsRow() {
        totalProductVal = new Label();
        lowStockVal = new Label();
        outOfStockVal = new Label();

        HBox statsRow = new HBox(15);
        statsRow.getChildren().addAll(
            makeStatCard(totalProductVal, "Total Products", "Active catalog items"),
            makeStatCard(lowStockVal, "Low Stock Alerts", "10 units or fewer"),
            makeStatCard(outOfStockVal, "Out of Stock", "Needs immediate restock")
        );
        return statsRow;
    }
    
    /** Builds the search/filter bar and configures the centered Inventory TableView. */
    private HBox buildFiltersAndTable(System agriSystem, User currentUser) {
        TextField searchField = new TextField();
        searchField.setPromptText("Search by product name or ID...");
        searchField.setStyle(Dashboard.INPUT_STYLE);
        HBox.setHgrow(searchField, Priority.ALWAYS);

        ComboBox<String> categoryBox = new ComboBox<>();
        categoryBox.getItems().addAll("Category", Product.SPREADS, Product.JUICES, Product.SNACKS, Product.SYRUPS);
        categoryBox.setValue("Category");
        categoryBox.setPrefWidth(150);
        categoryBox.setStyle(Dashboard.INPUT_STYLE);

        ComboBox<String> statusBox = new ComboBox<>();
        statusBox.getItems().addAll("Stock Status", "In Stock", "Low Stock", "Out of Stock");
        statusBox.setValue("Stock Status");
        statusBox.setPrefWidth(150);
        statusBox.setStyle(Dashboard.INPUT_STYLE);

        HBox filterRow = new HBox(12, searchField, categoryBox, statusBox);

        inventoryTable = new TableView<>();
        VBox.setVgrow(inventoryTable, Priority.ALWAYS);

        // 0. Product ID Column
        TableColumn<InventoryItem, String> idCol = new TableColumn<>("ID");
        idCol.setPrefWidth(70);
        idCol.setCellValueFactory(d -> new SimpleStringProperty("#" + d.getValue().getProductId()));
        idCol.setStyle("-fx-alignment: CENTER;");

        
        // 1. Product Name + Thumbnail Column 
        TableColumn<InventoryItem, InventoryItem> nameCol = new TableColumn<>("Product Name");
        nameCol.setPrefWidth(240);
        nameCol.setCellValueFactory(d -> new SimpleObjectProperty<>(d.getValue()));
        nameCol.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(InventoryItem item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setGraphic(null);
                    return;
                }
                HBox box = new HBox(12);
                box.setAlignment(Pos.CENTER_LEFT);
                box.setPadding(new Insets(0, 0, 0, 16));
                ImageView thumb = loadProductImage(item.getProduct(), 34);
                Label nameLbl = new Label(item.getProductName());
                nameLbl.setFont(dash.boldFont);
                box.getChildren().addAll(thumb, nameLbl);
                setGraphic(box);
            }
        });

        // 2. Size Columnn
        TableColumn<InventoryItem, String> sizeCol = new TableColumn<>("Size");
        sizeCol.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getProduct().getSize()));
        sizeCol.setStyle("-fx-alignment: CENTER;");

        // 3. Category Column 
        TableColumn<InventoryItem, String> catCol = new TableColumn<>("Category");
        catCol.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getProduct().getCategory()));
        catCol.setStyle("-fx-alignment: CENTER;");

        // 4. Current Stock Column s
        TableColumn<InventoryItem, String> stockCol = new TableColumn<>("Current Stock");
        stockCol.setCellValueFactory(d -> new SimpleStringProperty(String.valueOf(d.getValue().getStockQuantity())));
        stockCol.setStyle("-fx-alignment: CENTER;");

        // 5. Status Badge Column 
        TableColumn<InventoryItem, String> statusCol = new TableColumn<>("Status");
        statusCol.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getStockStatus()));
        statusCol.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(String status, boolean empty) {
                super.updateItem(status, empty);
                setAlignment(Pos.CENTER);
                if (empty || status == null) {
                    setGraphic(null);
                    return;
                }
                Label badge = new Label(status);
                badge.setPadding(new Insets(3, 10, 3, 10));
                String bg = "#D5E6D8";
                String fg = "#264E36";
                if (status.equals("Low Stock")) {
                    bg = "#F5E2C2";
                    fg = "#8A5314";
                } else if (status.equals("Out of Stock")) {
                    bg = "#F4C7C3";
                    fg = "#9E2A2B";
                }
                badge.setStyle("-fx-background-color: " + bg + "; -fx-text-fill: " + fg + "; -fx-background-radius: 12; -fx-font-weight: bold; -fx-font-size: 11px;");
                setGraphic(badge);
            }
        });

        // 6. Actions Column ("View Info" + "+ Restock" + "Remove" for Manager OR "Inform Manager" for Clerk)
        TableColumn<InventoryItem, String> actionCol = new TableColumn<>("Actions");
        actionCol.setPrefWidth(240);
        actionCol.setCellFactory(col -> new TableCell<>() {
            private final Button infoBtn = new Button("View Info");
            private final Button restockBtn = new Button("+ Restock");
            private final Button removeBtn = new Button("Remove");
            private final Button informBtn = new Button("Inform Manager");
            private final HBox btnBox = new HBox(6);

            {
                infoBtn.setStyle("-fx-background-color: #FAF9F5; -fx-text-fill: #162623; -fx-border-color: #C8C1B4; -fx-border-radius: 8; -fx-background-radius: 8; -fx-padding: 4 9; -fx-cursor: hand; -fx-font-size: 11px;");
                infoBtn.setOnAction(e -> {
                    InventoryItem item = getTableView().getItems().get(getIndex());
                    showProductInfoModal(item);
                });

                restockBtn.setStyle("-fx-background-color: #E3EAE2; -fx-text-fill: #264E36; -fx-background-radius: 8; -fx-padding: 4 9; -fx-cursor: hand; -fx-font-weight: bold; -fx-font-size: 11px;");
                restockBtn.setOnAction(e -> {
                    InventoryItem item = getTableView().getItems().get(getIndex());
                    promptRestock(agriSystem, item);
                });

                removeBtn.setStyle("-fx-background-color: #F4C7C3; -fx-text-fill: #9E2A2B; -fx-background-radius: 8; -fx-padding: 4 9; -fx-cursor: hand; -fx-font-weight: bold; -fx-font-size: 11px;");
                removeBtn.setOnAction(e -> {
                    InventoryItem item = getTableView().getItems().get(getIndex());
                    showRemoveConfirmModal(agriSystem, item);
                });

                informBtn.setStyle("-fx-background-color: #F5E2C2; -fx-text-fill: #8A5314; -fx-background-radius: 8; -fx-padding: 4 9; -fx-cursor: hand; -fx-font-weight: bold; -fx-font-size: 11px;");
                informBtn.setOnAction(e -> {
                    InventoryItem item = getTableView().getItems().get(getIndex());
                    showInformManagerModal(agriSystem, currentUser, item);
                });

                btnBox.setAlignment(Pos.CENTER);
            }

            @Override
            protected void updateItem(String v, boolean empty) {
                super.updateItem(v, empty);
                setAlignment(Pos.CENTER);
                if (empty) {
                    setGraphic(null);
                    return;
                }

                InventoryItem item = getTableView().getItems().get(getIndex());
                btnBox.getChildren().clear();
                btnBox.getChildren().add(infoBtn);

                if (currentUser.canRestockInventory()) {
                    btnBox.getChildren().add(restockBtn);
                    btnBox.getChildren().add(removeBtn);
                } else if (item.isLowStock() || item.isOutOfStock()) {
                    btnBox.getChildren().add(informBtn);
                }

                setGraphic(btnBox);
            }
        });

        inventoryTable.getColumns().add(idCol);
        inventoryTable.getColumns().add(nameCol);
        inventoryTable.getColumns().add(sizeCol);
        inventoryTable.getColumns().add(catCol);
        inventoryTable.getColumns().add(stockCol);
        inventoryTable.getColumns().add(statusCol);
        inventoryTable.getColumns().add(actionCol);
        inventoryTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        Runnable applyFilters = () -> {
            String q = searchField.getText().trim().toLowerCase().replace("#", "");
            String c = categoryBox.getValue();
            String s = statusBox.getValue();

            inventoryTable.getItems().clear();
            for (InventoryItem item : agriSystem.getInventoryManagement().getInventoryList()) {
                boolean matchName = item.getProductName().toLowerCase().contains(q);
                boolean matchId = String.valueOf(item.getProductId()).contains(q);
                boolean matchCat = c.equals("Category") || item.getProduct().getCategory().equals(c);
                boolean matchStat = s.equals("Stock Status") || item.getStockStatus().equals(s);

                if ((matchName || matchId) && matchCat && matchStat) {
                    inventoryTable.getItems().add(item);
                }
            }
        };

        searchField.textProperty().addListener((o, a, b) -> applyFilters.run());
        categoryBox.setOnAction(e -> applyFilters.run());
        statusBox.setOnAction(e -> applyFilters.run());

        return filterRow;
    }
    
    /** Loads and caches a downscaled product image from its category subfolder. */
    public static ImageView loadProductImage(Product product, double size) {
        String folder = "/products/";
        String fileName = product.getName().trim();

        if (product.getCategory().equals(Product.SPREADS)) {
            folder = "/products/jams/";
            fileName = fileName.replace(" Jam", "");
            fileName = fileName.replace(" Spread", "");
            fileName = fileName.replace(" Marmalade", "");
        } else if (product.getCategory().equals(Product.JUICES)) {
            folder = "/products/juices/";
            fileName = fileName.replace(" Juice", "").toLowerCase();
        } else if (product.getCategory().equals(Product.SNACKS)) {
            if (product.getSize().equalsIgnoreCase("55g")) {
                folder = "/products/snacks/bar/";
            } else {
                folder = "/products/snacks/pouch/";
            }
            fileName = fileName.toLowerCase();
        } else if (product.getCategory().equals(Product.SYRUPS)) {
            folder = "/products/syrups/";
            fileName = fileName.toLowerCase();
        }

        String fullPath = folder + fileName + ".png";
        Image img = IMAGE_CACHE.get(fullPath);

        if (img == null) {
            InputStream stream = InventoryScreen.class.getResourceAsStream(fullPath);
            if (stream == null && product.getCategory().equals(Product.SYRUPS)) {
                String shortName = fileName.replace(" syrup", "");
                stream = InventoryScreen.class.getResourceAsStream(folder + shortName + ".png");
            }
            if (stream == null) {
                stream = InventoryScreen.class.getResourceAsStream("/logo/truckIcon.png");
            }
            if (stream != null) {
            	img = new Image(stream, 200, 200, true, true);
                IMAGE_CACHE.put(fullPath, img);
            }
        }

        ImageView view = new ImageView();
        if (img != null) {
            view.setImage(img);
        }
        view.setFitWidth(size);
        view.setFitHeight(size);
        view.setPreserveRatio(true);
        return view;
    }

    private void showProductInfoModal(InventoryItem item) {
        Product p = item.getProduct();
        Stage popup = new Stage();
        popup.initModality(Modality.APPLICATION_MODAL);
        popup.setTitle("Product Information");

        VBox layout = new VBox(14);
        layout.setPadding(new Insets(24));
        layout.setAlignment(Pos.CENTER);
        layout.setPrefWidth(420);
        layout.setStyle("-fx-background-color: #F4F2EC;");

        StackPane imgBox = new StackPane(loadProductImage(p, 100));
        imgBox.setPadding(new Insets(12));
        imgBox.setStyle("-fx-background-color: #FFFFFF; -fx-background-radius: 14; -fx-border-color: #D5CEC0; -fx-border-radius: 14;");

        Label nameLbl = new Label(p.getName());
        nameLbl.setFont(dash.titleFont);
        nameLbl.setStyle("-fx-font-size: 20px; -fx-text-fill: #162623;");
        nameLbl.setWrapText(true);
        nameLbl.setMinHeight(Region.USE_PREF_SIZE);

        VBox infoCard = new VBox(8);
        infoCard.setPadding(new Insets(16));
        infoCard.setStyle(Dashboard.CARD_WHITE);

        Label descLbl = new Label(p.getDescription());
        descLbl.setFont(dash.regularFont);
        descLbl.setWrapText(true);
        descLbl.setMaxWidth(340);
        descLbl.setMinHeight(Region.USE_PREF_SIZE);

        infoCard.getChildren().addAll(
            new Label("Product ID: #" + p.getId()),
            new Label("Category: " + p.getCategory()),
            new Label("Size: " + p.getSize()),
            new Label(String.format("Unit Price: PHP %.2f", p.getPrice())),
            new Label("Current Stock: " + item.getStockQuantity() + " (" + item.getStockStatus() + ")"),
            new Separator(),
            descLbl
        );

        Button closeBtn = new Button("Close");
        closeBtn.setFont(dash.boldFont);
        closeBtn.setStyle(Dashboard.PRIMARY_BTN);
        closeBtn.setPrefWidth(140);
        closeBtn.setOnAction(e -> popup.close());

        layout.getChildren().addAll(imgBox, nameLbl, infoCard, closeBtn);
        popup.setScene(new Scene(layout));
        popup.sizeToScene();
        popup.showAndWait();
    }

    
    private void refreshScreen(System agriSystem) {
        inventoryTable.getItems().setAll(agriSystem.getInventoryManagement().getInventoryList());
        inventoryTable.refresh();
        totalProductVal.setText(String.valueOf(agriSystem.getInventoryManagement().getInventoryList().size()));
        lowStockVal.setText(String.valueOf(agriSystem.getInventoryManagement().getLowStockItems().size()));
        outOfStockVal.setText(String.valueOf(agriSystem.getInventoryManagement().getOutOfStockItems().size()));
    }

    private HBox makeStatCard(Label numLbl, String title, String subtitle) {
        HBox card = new HBox(12);
        card.setAlignment(Pos.CENTER_LEFT);
        card.setPadding(new Insets(14, 18, 14, 18));
        card.setStyle(Dashboard.CARD_WHITE);
        HBox.setHgrow(card, Priority.ALWAYS);

        numLbl.setFont(dash.titleFont);
        Label titleLbl = new Label(title);
        titleLbl.setFont(dash.boldFont);
        Label subLbl = new Label(subtitle);
        subLbl.setFont(dash.regularFont);
        subLbl.setStyle("-fx-font-size: 11px; -fx-text-fill: #5C6963;");

        card.getChildren().addAll(numLbl, new VBox(2, titleLbl, subLbl));
        return card;
    }

    /** Opens a dialog allowing Managers to add stock to an existing product. */
    private void promptRestock(System agriSystem, InventoryItem item) {
        TextInputDialog dialog = new TextInputDialog("10");
        dialog.setTitle("Restock Product");
        dialog.setHeaderText("Restock: " + item.getProductName());
        dialog.setContentText("Quantity to add:");

        dialog.showAndWait().ifPresent(val -> {
            try {
                int qtyToAdd = Integer.parseInt(val.trim());
                if (qtyToAdd <= 0 || qtyToAdd > 10000) {
                    Dashboard.showModal("Invalid Quantity", "Please enter a valid quantity between 1 and 10,000.", true);
                    return;
                }
                agriSystem.restockProduct(item.getProductId(), qtyToAdd);
                dash.refreshWallet();
                refreshScreen(agriSystem);
            } catch (NumberFormatException ex) {
                Dashboard.showModal("Invalid Quantity", "Please enter a valid whole number between 1 and 10,000.", true);
            } catch (Exception ex) {
                Dashboard.showModal("Restock Error", ex.getMessage(), true);
            }
        });

    }

    /** Opens a custom styled modal allowing Managers to add a new product. */
    private void showAddProductDialog(System agriSystem) {
        Stage popup = new Stage();
        popup.initModality(Modality.APPLICATION_MODAL);
        popup.setTitle("Add New Product");

        VBox layout = new VBox(12);
        layout.setPadding(new Insets(24));
        layout.setPrefWidth(420);
        layout.setStyle("-fx-background-color: #F4F2EC;");

        Label title = new Label("Add New Product");
        title.setFont(dash.titleFont);
        title.setStyle("-fx-font-size: 20px; -fx-text-fill: #162623;");

        VBox formCard = new VBox(10);
        formCard.setPadding(new Insets(16));
        formCard.setStyle(Dashboard.CARD_WHITE);

        TextField nameIn = new TextField();
        nameIn.setPromptText("e.g., Calamansi Honey Spread");
        nameIn.setStyle(Dashboard.INPUT_STYLE);

        TextField descIn = new TextField();
        descIn.setPromptText("Short product description");
        descIn.setStyle(Dashboard.INPUT_STYLE);

        ComboBox<String> catIn = new ComboBox<>();
        catIn.getItems().addAll(Product.SPREADS, Product.JUICES, Product.SNACKS, Product.SYRUPS);
        catIn.setValue(Product.SPREADS);
        catIn.setMaxWidth(Double.MAX_VALUE);
        catIn.setStyle(Dashboard.INPUT_STYLE);

        TextField sizeIn = new TextField();
        sizeIn.setPromptText("e.g., 220g or 350mL");
        sizeIn.setStyle(Dashboard.INPUT_STYLE);

        TextField priceIn = new TextField();
        priceIn.setPromptText("e.g., 120.00");
        priceIn.setStyle(Dashboard.INPUT_STYLE);

        TextField stockIn = new TextField();
        stockIn.setPromptText("e.g., 25");
        stockIn.setStyle(Dashboard.INPUT_STYLE);

        formCard.getChildren().addAll(
            makeFieldLabel("Product Name"), nameIn,
            makeFieldLabel("Description"), descIn,
            makeFieldLabel("Category"), catIn,
            makeFieldLabel("Size"), sizeIn,
            makeFieldLabel("Unit Price (PHP)"), priceIn,
            makeFieldLabel("Initial Stock"), stockIn
        );

        Button cancelBtn = new Button("Cancel");
        cancelBtn.setFont(dash.boldFont);
        cancelBtn.setStyle(Dashboard.OUTLINE_BTN);
        cancelBtn.setOnAction(e -> popup.close());

        Button saveBtn = new Button("Save Product");
        saveBtn.setFont(dash.boldFont);
        saveBtn.setStyle(Dashboard.PRIMARY_BTN);
        HBox.setHgrow(saveBtn, Priority.ALWAYS);
        saveBtn.setMaxWidth(Double.MAX_VALUE);

        saveBtn.setOnAction(e -> {
            double price;
            int stock;

            try {
                price = Double.parseDouble(priceIn.getText().trim().replace(",", ""));
                if (price <= 0 || price > 100000.0) {
                    Dashboard.showModal("Invalid Price", "Please enter a valid price between PHP 1 and PHP 100,000.", true);
                    return;
                }
            } catch (NumberFormatException ex) {
                Dashboard.showModal("Invalid Price", "Please enter a valid numeric price (e.g., 120.00).", true);
                return;
            }

            try {
                stock = Integer.parseInt(stockIn.getText().trim());
                if (stock < 0 || stock > 10000) {
                    Dashboard.showModal("Invalid Stock", "Please enter a valid initial stock between 0 and 10,000.", true);
                    return;
                }
            } catch (NumberFormatException ex) {
                Dashboard.showModal("Invalid Stock", "Please enter a valid whole number between 0 and 10,000.", true);
                return;
            }

            try {
                agriSystem.addNewProduct(
                    nameIn.getText(),
                    descIn.getText(),
                    price,
                    catIn.getValue(),
                    sizeIn.getText(),
                    stock
                );
                refreshScreen(agriSystem);
                popup.close();
            } catch (Exception ex) {
                Dashboard.showModal("Product Error", ex.getMessage(), true);
            }
        });

        HBox btnRow = new HBox(10, cancelBtn, saveBtn);
        layout.getChildren().addAll(title, formCard, btnRow);

        popup.setScene(new Scene(layout));
        popup.sizeToScene();
        popup.showAndWait();
    }

    /** Creates a small bold field label for forms. */
    private Label makeFieldLabel(String text) {
        Label lbl = new Label(text);
        lbl.setFont(dash.boldFont);
        lbl.setStyle("-fx-text-fill: #162623; -fx-font-size: 12px;");
        return lbl;
    }

    
    /** Opens a modal allowing Managers to add a fixed quantity to every product in inventory. */
    private void showRestockAllModal(System agriSystem) {
        Stage popup = new Stage();
        popup.initModality(Modality.APPLICATION_MODAL);
        popup.setTitle("Restock All Products");

        VBox layout = new VBox(14);
        layout.setPadding(new Insets(24));
        layout.setAlignment(Pos.CENTER);
        layout.setPrefWidth(380);
        layout.setStyle("-fx-background-color: #F4F2EC;");

        Label title = new Label("Restock All Products");
        title.setFont(dash.titleFont);
        title.setStyle("-fx-font-size: 20px; -fx-text-fill: #162623;");

        Label msg = new Label("Enter the quantity to add to every product in inventory:");
        msg.setFont(dash.regularFont);
        msg.setWrapText(true);
        msg.setMaxWidth(330);

        TextField qtyInput = new TextField("10");
        qtyInput.setStyle(Dashboard.INPUT_STYLE);

        Button cancelBtn = new Button("Cancel");
        cancelBtn.setFont(dash.boldFont);
        cancelBtn.setStyle(Dashboard.OUTLINE_BTN);
        cancelBtn.setOnAction(e -> popup.close());

        Button confirmBtn = new Button("Restock All");
        confirmBtn.setFont(dash.boldFont);
        confirmBtn.setStyle(Dashboard.PRIMARY_BTN);
        confirmBtn.setOnAction(e -> {
            try {
                int qtyToAdd = Integer.parseInt(qtyInput.getText().trim());
                if (qtyToAdd <= 0 || qtyToAdd > 10000) {
                    Dashboard.showModal("Invalid Quantity", "Please enter a valid quantity between 1 and 10,000.", true);
                    return;
                }
                for (InventoryItem item : agriSystem.getInventoryManagement().getInventoryList()) {
                    agriSystem.restockProduct(item.getProductId(), qtyToAdd);
                }
                dash.refreshWallet();
                refreshScreen(agriSystem);
                popup.close();
            } catch (NumberFormatException ex) {
                Dashboard.showModal("Invalid Quantity", "Please enter a valid whole number between 1 and 10,000.", true);
            } catch (Exception ex) {
                Dashboard.showModal("Restock Error", ex.getMessage(), true);
            }
        });

        HBox btnRow = new HBox(12, cancelBtn, confirmBtn);
        btnRow.setAlignment(Pos.CENTER);

        layout.getChildren().addAll(title, msg, qtyInput, btnRow);
        popup.setScene(new Scene(layout));
        popup.sizeToScene();
        popup.showAndWait();
    }

    /** Opens a confirmation modal before permanently removing a product. */
    private void showRemoveConfirmModal(System agriSystem, InventoryItem item) {
        Stage popup = new Stage();
        popup.initModality(Modality.APPLICATION_MODAL);
        popup.setTitle("Confirm Remove Product");

        VBox layout = new VBox(14);
        layout.setPadding(new Insets(24));
        layout.setAlignment(Pos.CENTER);
        layout.setPrefWidth(380);
        layout.setStyle("-fx-background-color: #F4F2EC;");

        Label title = new Label("Remove Product?");
        title.setFont(dash.titleFont);
        title.setStyle("-fx-font-size: 20px; -fx-text-fill: #9E2A2B;");

        Label msg = new Label("Are you sure you want to permanently remove \"" + item.getProductName() + "\" from the inventory?");
        msg.setFont(dash.regularFont);
        msg.setWrapText(true);
        msg.setMaxWidth(330);
        msg.setMinHeight(Region.USE_PREF_SIZE);

        Button cancelBtn = new Button("Cancel");
        cancelBtn.setFont(dash.boldFont);
        cancelBtn.setStyle(Dashboard.OUTLINE_BTN);
        cancelBtn.setOnAction(e -> popup.close());

        Button deleteBtn = new Button("Remove");
        deleteBtn.setFont(dash.boldFont);
        deleteBtn.setStyle(Dashboard.DANGER_BTN);
        deleteBtn.setOnAction(e -> {
            try {
                agriSystem.removeProduct(item.getProductId());
                dash.refreshWallet();
                refreshScreen(agriSystem);
                popup.close();
            } catch (Exception ex) {
                Dashboard.showModal("Remove Error", ex.getMessage(), true);
            }
        });

        HBox btnRow = new HBox(12, cancelBtn, deleteBtn);
        btnRow.setAlignment(Pos.CENTER);

        layout.getChildren().addAll(title, msg, btnRow);
        popup.setScene(new Scene(layout));
        popup.sizeToScene();
        popup.showAndWait();
    }

    
    /** Opens a confirmation modal before sending a low/out-of-stock alert to the Manager. */
    private void showInformManagerModal(System agriSystem, User currentUser, InventoryItem item) {
        Stage popup = new Stage();
        popup.initModality(Modality.APPLICATION_MODAL);
        popup.setTitle("Confirm Stock Alert");

        VBox layout = new VBox(14);
        layout.setPadding(new Insets(24));
        layout.setAlignment(Pos.CENTER);
        layout.setPrefWidth(390);
        layout.setStyle("-fx-background-color: #F4F2EC;");

        Label title = new Label("Inform Manager?");
        title.setFont(dash.titleFont);
        title.setStyle("-fx-font-size: 20px; -fx-text-fill: #162623;");

        Label msg = new Label(
            "Send an alert to the Manager that \"" + item.getProductName() +
            "\" is currently " + item.getStockStatus() +
            " (" + item.getStockQuantity() + " left)?"
        );
        msg.setFont(dash.regularFont);
        msg.setWrapText(true);
        msg.setMaxWidth(330);
        msg.setMinHeight(Region.USE_PREF_SIZE);

        Button cancelBtn = new Button("Cancel");
        cancelBtn.setFont(dash.boldFont);
        cancelBtn.setStyle(Dashboard.OUTLINE_BTN);
        cancelBtn.setOnAction(e -> popup.close());

        Button confirmBtn = new Button("Send Alert");
        confirmBtn.setFont(dash.boldFont);
        confirmBtn.setStyle(Dashboard.PRIMARY_BTN);
        confirmBtn.setOnAction(e -> {
            String time = java.time.LocalDateTime.now().format(java.time.format.DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"));
            String alertText = "[" + time + "] @" + currentUser.getUsername() + " reported: " +
                    item.getProductName() + " is " + item.getStockStatus() +
                    " (" + item.getStockQuantity() + " left).";
            agriSystem.sendManagerAlert(alertText);
            popup.close();
        });

        HBox btnRow = new HBox(12, cancelBtn, confirmBtn);
        btnRow.setAlignment(Pos.CENTER);

        layout.getChildren().addAll(title, msg, btnRow);
        popup.setScene(new Scene(layout));
        popup.sizeToScene();
        popup.showAndWait();
    }


    public Parent getView() {
        return rootLayout;
    }
}




