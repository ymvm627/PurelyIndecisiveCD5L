package uiManagement;

import application.Main;
import javafx.beans.property.SimpleStringProperty;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import systemManagement.System;
import transactionManagement.Transaction;
import transactionManagement.Wallet;
import userManagement.Clerk;
import userManagement.User;

/**
 * Manager dashboard displaying KPI cards, recent transactions, and clerk oversight.
 */
public class ManagerDashboard extends Dashboard {

    public ManagerDashboard(Main app, System agriSystem, User currentUser) {
        super(app, agriSystem, currentUser);
    }

    /** Renders the Manager Dashboard Overview with 4 KPI cards and the shared Transaction Table. */
    @Override
    protected void showDashboardHome() {
        VBox layout = new VBox(18);

        Label header = new Label("Dashboard Overview");
        header.setFont(titleFont);

        Wallet wallet = agriSystem.getWallet();
        int lowStockCount = agriSystem.getInventoryManagement().getLowStockItems().size();

        HBox kpiRow = new HBox(15);
        kpiRow.getChildren().addAll(
            makeCard("Total Sales", String.format("PHP %.2f", wallet.getTotalSalesRevenue()), "Cumulative produce sales"),
            makeCard("Cash Balance", String.format("PHP %.2f", wallet.getCurrentBalance()), "Available operational funds"),
            makeCard("Donation Wallet", String.format("PHP %.2f", wallet.getTotalCashDonations()), "Rescued produce fund"),
            makeCard("Low Stock Alerts", lowStockCount + " Items", "Needs restocking")
        );        
        
        HBox topHeaderRow = new HBox(12);
        topHeaderRow.setAlignment(javafx.geometry.Pos.CENTER_LEFT);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Button resetBtn = new Button("Reset Data");
        resetBtn.setFont(boldFont);
        resetBtn.setStyle(DANGER_BTN);
        resetBtn.setOnAction(e -> showResetConfirmModal());


        topHeaderRow.getChildren().addAll(header, spacer, resetBtn);

        VBox tableCard = new VBox(12);
        tableCard.setPadding(new Insets(18));
        tableCard.setStyle(CARD_WHITE);
        VBox.setVgrow(tableCard, Priority.ALWAYS);

        Label tableTitle = new Label("Recent Transactions");
        tableTitle.setFont(boldFont);

        TableView<Transaction> txTable = TransactionFlowScreen.createTransactionTable();
        txTable.getItems().setAll(agriSystem.getTransactionManagement().getTransactionList());

        tableCard.getChildren().addAll(tableTitle, txTable);
        layout.getChildren().addAll(topHeaderRow, kpiRow, tableCard);
        switchCenter(layout);
    }

    /** Allows Managers to filter transactions by Clerk using the shared Transaction Table. */
    @Override
    protected void showClerkInspector() {
        VBox layout = new VBox(15);

        Label header = new Label("Clerks & Sales Inspector");
        header.setFont(titleFont);

        ComboBox<Clerk> clerkDropdown = new ComboBox<>();
        clerkDropdown.getItems().addAll(agriSystem.getUserManagement().getAllClerks());
        clerkDropdown.setPromptText("Select a Clerk...");
        clerkDropdown.setStyle(INPUT_STYLE);

        TableView<Transaction> clerkTxTable = TransactionFlowScreen.createTransactionTable();

        clerkDropdown.setOnAction(e -> {
            if (clerkDropdown.getValue() != null) {
                clerkTxTable.getItems().setAll(
                    agriSystem.getTransactionManagement().getTransactionsByClerk(clerkDropdown.getValue().getUsername())
                );
            }
        });

        Button inspectBtn = new Button("Open Selected Clerk's Dashboard");
        inspectBtn.setFont(boldFont);
        inspectBtn.setStyle(PRIMARY_BTN);
        inspectBtn.setOnAction(e -> {
            if (clerkDropdown.getValue() != null) {
                ClerkDashboard preview = new ClerkDashboard(app, agriSystem, clerkDropdown.getValue());
                switchCenter(preview.contentArea);
            }
        });

        layout.getChildren().addAll(header, new HBox(12, clerkDropdown, inspectBtn), clerkTxTable);
        switchCenter(layout);
    }
    
    /** Creates an individual KPI summary card. */
    private VBox makeCard(String title, String value, String subtext) {
        VBox card = new VBox(5);
        card.setPadding(new Insets(16));
        card.setStyle(CARD_WHITE);
        HBox.setHgrow(card, Priority.ALWAYS);

        Label titleLbl = new Label(title);
        titleLbl.setFont(boldFont);

        Label valLbl = new Label(value);
        valLbl.setFont(titleFont);
        valLbl.setStyle("-fx-font-size: 22px;");

        Label subLbl = new Label(subtext);
        subLbl.setFont(regularFont);
        subLbl.setStyle("-fx-text-fill: #5C6963; -fx-font-size: 11px;");

        card.getChildren().addAll(titleLbl, valLbl, subLbl);
        return card;
    }
    
    /** Opens a modal requiring the reset passcode ("rEsEtDaTa") before resetting all data. */
    private void showResetConfirmModal() {
        Stage popup = new Stage();
        popup.initModality(Modality.APPLICATION_MODAL);
        popup.setTitle("Confirm Reset All Data");

        VBox layout = new VBox(14);
        layout.setPadding(new Insets(24));
        layout.setAlignment(Pos.CENTER);
        layout.setPrefWidth(410);
        layout.setStyle("-fx-background-color: #F4F2EC;");

        Label title = new Label("Reset All Data?");
        title.setFont(titleFont);
        title.setStyle("-fx-font-size: 20px; -fx-text-fill: #9E2A2B;");

        Label msg = new Label(
            "This will clear all transactions, wallet balances, and notifications, and reset products to default. " +
            "Registered user accounts will remain.\n\nEnter the reset password to confirm:"
        );
        msg.setFont(regularFont);
        msg.setWrapText(true);
        msg.setMaxWidth(350);
        msg.setMinHeight(Region.USE_PREF_SIZE);

        PasswordField passField = new PasswordField();
        passField.setPromptText("Enter reset password");
        passField.setStyle(INPUT_STYLE);

        Label errorLbl = new Label("");
        errorLbl.setStyle("-fx-text-fill: #9E2A2B; -fx-font-size: 12px; -fx-font-weight: bold;");

        Button cancelBtn = new Button("Cancel");
        cancelBtn.setFont(boldFont);
        cancelBtn.setStyle(OUTLINE_BTN);
        cancelBtn.setOnAction(e -> popup.close());

        Button confirmBtn = new Button("Confirm Reset");
        confirmBtn.setFont(boldFont);
        confirmBtn.setStyle(DANGER_BTN);
        confirmBtn.setOnAction(e -> {
            String enteredPass = passField.getText();
            if (enteredPass == null || enteredPass.isEmpty()) {
                errorLbl.setText("Please enter the reset password.");
                return;
            }
            if (!enteredPass.equals("rEsEtDaTa")) {
                errorLbl.setText("Incorrect reset password. Reset cancelled.");
                return;
            }

            try {
                agriSystem.resetTransactionsAndData();
                popup.close();
                refreshWallet();
                showDashboardHome();
                Dashboard.showModal("System Reset", "All transactions, wallet balances, and products have been reset. User accounts remain intact.", false);
            } catch (Exception ex) {
                errorLbl.setText(ex.getMessage());
            }
        });

        HBox btnRow = new HBox(12, cancelBtn, confirmBtn);
        btnRow.setAlignment(Pos.CENTER);

        layout.getChildren().addAll(title, msg, passField, errorLbl, btnRow);
        popup.setScene(new Scene(layout));
        popup.sizeToScene();
        popup.showAndWait();
    }
    
    
    /** Displays stock alerts sent by Clerks with shortcuts to Inventory and clearing alerts. */
    @Override
    protected void showNotificationsView(Button notifBtn) {
        VBox layout = new VBox(16);

        HBox headerRow = new HBox(12);
        headerRow.setAlignment(Pos.CENTER_LEFT);

        Label header = new Label("Stock Alert Notifications");
        header.setFont(titleFont);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Button goInvBtn = new Button("Go to Inventory");
        goInvBtn.setFont(boldFont);
        goInvBtn.setStyle(PRIMARY_BTN);
        goInvBtn.setOnAction(e -> openInventoryScreen());

        Button clearBtn = new Button("Clear All Notifications");
        clearBtn.setFont(boldFont);
        clearBtn.setStyle(DANGER_BTN);

        headerRow.getChildren().addAll(header, spacer, goInvBtn, clearBtn);

        ListView<String> notifList = new ListView<>();
        VBox.setVgrow(notifList, Priority.ALWAYS);
        notifList.setPlaceholder(new Label("No stock alerts from clerks."));
        notifList.getItems().setAll(agriSystem.getManagerNotifications());

        clearBtn.setOnAction(e -> {
            agriSystem.clearManagerNotifications();
            notifList.getItems().clear();
            notifBtn.setText("Notifications (0)");
        });

        layout.getChildren().addAll(headerRow, notifList);
        switchCenter(layout);
    }


}

