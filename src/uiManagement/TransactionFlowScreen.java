package uiManagement;

import donationManagement.DonationTransaction;
import javafx.beans.property.SimpleStringProperty;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Modality;
import javafx.stage.Stage;
import salesManagement.SaleItem;
import salesManagement.SaleTransaction;
import systemManagement.System;
import transactionManagement.Transaction;
import transactionManagement.Wallet;
import userManagement.User;

/**
 * Displays wallet balances and the complete transaction flow with filtering,
 * detailed receipt modals, and transaction voiding.
 */
public class TransactionFlowScreen {
    private final VBox rootLayout;
    private final Label balanceValLbl;
    private final Label salesValLbl;
    private final Label donationsValLbl;
    private TableView<Transaction> txnTable;

    public TransactionFlowScreen(System agriSystem, User currentUser, Dashboard dash) {
        this.rootLayout = new VBox(18);
        Wallet wallet = agriSystem.getWallet();

        balanceValLbl = new Label(String.format("PHP %.2f", wallet.getCurrentBalance()));
        salesValLbl = new Label(String.format("PHP %.2f", wallet.getTotalSalesRevenue()));
        donationsValLbl = new Label(String.format("PHP %.2f", wallet.getTotalCashDonations()));

        HBox walletRow = buildWalletCards(dash);
        HBox actionHeader = buildActionHeader(agriSystem, dash);
        buildTransactionTable(agriSystem);

        rootLayout.getChildren().addAll(walletRow, actionHeader, txnTable);
    }
    
    /** Builds the top row of 3 wallet balance summary cards. */
    private HBox buildWalletCards(Dashboard dash) {
        HBox walletRow = new HBox(16);
        walletRow.getChildren().addAll(
            makeWalletCard("Current Wallet Balance", balanceValLbl, "#162623", dash),
            makeWalletCard("Cash from Product Sales", salesValLbl, "#162623", dash),
            makeWalletCard("Cash from Donations", donationsValLbl, "#D97724", dash)
        );
        return walletRow;
    }

    /** Creates an individual styled wallet card. */
    private VBox makeWalletCard(String title, Label amountLbl, String color, Dashboard dash) {
        VBox card = new VBox(6);
        card.setPadding(new Insets(16, 20, 16, 20));
        card.setStyle(Dashboard.CARD_WHITE);
        HBox.setHgrow(card, Priority.ALWAYS);

        Label titleLbl = new Label(title);
        titleLbl.setFont(dash.regularFont);
        titleLbl.setStyle("-fx-text-fill: #5C6963;");

        amountLbl.setFont(dash.titleFont);
        amountLbl.setStyle("-fx-text-fill: " + color + ";");

        card.getChildren().addAll(titleLbl, amountLbl);
        return card;
    }
    
    /** Builds the section title, filter dropdown, and Void button. */
    private HBox buildActionHeader(System agriSystem, Dashboard dash) {
        HBox actionHeader = new HBox(12);
        actionHeader.setAlignment(Pos.CENTER_LEFT);

        Label sectionTitle = new Label("Complete Transaction Flow");
        sectionTitle.setFont(dash.titleFont);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        ComboBox<String> filterBox = new ComboBox<>();
        filterBox.getItems().addAll("All Transactions", "Sales", "Cash Donations", "Item Donations", "Voided");
        filterBox.setValue("All Transactions");
        filterBox.setStyle(Dashboard.INPUT_STYLE);
        filterBox.setOnAction(e -> filterTransactions(agriSystem, filterBox.getValue()));

        Button voidBtn = new Button("Void Selected Transaction");
        voidBtn.setFont(dash.boldFont);
        voidBtn.setStyle(Dashboard.DANGER_BTN);
        voidBtn.setOnAction(e -> handleVoidTransaction(agriSystem, dash));

        actionHeader.getChildren().addAll(sectionTitle, spacer, filterBox, voidBtn);
        return actionHeader;
    }
    
    /** Builds the reusable 7-column transaction ledger table with View Details and Status badges. */
    public static TableView<Transaction> createTransactionTable() {
        TableView<Transaction> table = new TableView<>();
        VBox.setVgrow(table, Priority.ALWAYS);

        TableColumn<Transaction, String> idCol = new TableColumn<>("Txn ID");
        idCol.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getTransactionId()));
        idCol.setStyle("-fx-alignment: CENTER;");

        TableColumn<Transaction, String> dateCol = new TableColumn<>("Date & Time");
        dateCol.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getFormattedTimestamp()));
        dateCol.setStyle("-fx-alignment: CENTER;");

        TableColumn<Transaction, String> typeCol = new TableColumn<>("Type");
        typeCol.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getTransactionType()));
        typeCol.setStyle("-fx-alignment: CENTER;");

        TableColumn<Transaction, String> clerkCol = new TableColumn<>("Recorded By");
        clerkCol.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getClerkUsername()));
        clerkCol.setStyle("-fx-alignment: CENTER;");

        TableColumn<Transaction, String> detailsCol = new TableColumn<>("Details");
        detailsCol.setCellFactory(col -> new TableCell<>() {
            private final Button viewBtn = new Button("View Details");

            {
                viewBtn.setStyle("-fx-background-color: #E3EAE2; -fx-text-fill: #264E36; -fx-background-radius: 8; -fx-padding: 4 12; -fx-cursor: hand; -fx-font-weight: bold; -fx-font-size: 11px;");
                viewBtn.setOnAction(e -> {
                    Transaction txn = getTableView().getItems().get(getIndex());
                    showTransactionDetailsModal(txn);
                });
            }

            @Override
            protected void updateItem(String v, boolean empty) {
                super.updateItem(v, empty);
                setAlignment(Pos.CENTER);
                if (empty) {
                    setGraphic(null);
                } else {
                    setGraphic(viewBtn);
                }
            }
        });

        TableColumn<Transaction, String> amountCol = new TableColumn<>("Amount");
        amountCol.setCellValueFactory(d -> new SimpleStringProperty(String.format("PHP %.2f", d.getValue().getAmount())));
        amountCol.setStyle("-fx-alignment: CENTER;");

        TableColumn<Transaction, String> statusCol = new TableColumn<>("Status");
        statusCol.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getStatusLabel()));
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
                if (status.equals("VOIDED")) {
                    badge.setStyle("-fx-background-color: #F4C7C3; -fx-text-fill: #9E2A2B; -fx-background-radius: 12; -fx-font-weight: bold; -fx-font-size: 11px;");
                } else {
                    badge.setStyle("-fx-background-color: #D5E6D8; -fx-text-fill: #264E36; -fx-background-radius: 12; -fx-font-weight: bold; -fx-font-size: 11px;");
                }
                setGraphic(badge);
            }
        });

        table.getColumns().add(idCol);
        table.getColumns().add(dateCol);
        table.getColumns().add(typeCol);
        table.getColumns().add(clerkCol);
        table.getColumns().add(detailsCol);
        table.getColumns().add(amountCol);
        table.getColumns().add(statusCol);
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        return table;
    }
    
    private void buildTransactionTable(System agriSystem) {
        txnTable = createTransactionTable();
        txnTable.getItems().setAll(agriSystem.getTransactionManagement().getTransactionList());
    }
    
    public static void showTransactionDetailsModal(Transaction txn) {
        Stage popup = new Stage();
        popup.initModality(Modality.APPLICATION_MODAL);
        popup.setTitle("Transaction Details — " + txn.getTransactionId());

        VBox layout = new VBox(14);
        layout.setPadding(new Insets(22));
        layout.setStyle("-fx-background-color: #F4F2EC;");

        Label header = new Label(txn.getTransactionId() + " (" + txn.getStatusLabel() + ")");
        header.setStyle("-fx-font-size: 19px; -fx-font-weight: bold; -fx-text-fill: #162623;");

        VBox card = new VBox(8);
        card.setPadding(new Insets(16));
        card.setStyle("-fx-background-color: #FAF9F5;");

        card.getChildren().addAll(
            new Label("Date & Time: " + txn.getFormattedTimestamp()),
            new Label("Recorded By: @" + txn.getClerkUsername()),
            new Label("Type: " + txn.getTransactionType()),
            new Separator()
        );

        if (txn instanceof SaleTransaction) {
            SaleTransaction sale = (SaleTransaction) txn;
            card.getChildren().add(new Label("Customer Name: " + sale.getCustomerName()));

            Label itemsTitle = new Label("Items Purchased:");
            itemsTitle.setStyle("-fx-font-weight: bold;");
            card.getChildren().add(itemsTitle);

            for (SaleItem item : sale.getItems()) {
                Label itemLine = new Label(String.format("  • %dx %s (@ PHP %.2f) = PHP %.2f",
                    item.getQuantity(), item.getProductName(), item.getUnitPrice(), item.getSubtotal()));
                itemLine.setWrapText(true);
                itemLine.setMinHeight(Region.USE_PREF_SIZE);
                card.getChildren().add(itemLine);
            }

            card.getChildren().addAll(
                new Separator(),
                new Label(String.format("Total Amount: PHP %.2f", sale.getAmount())),
                new Label(String.format("Amount Paid: PHP %.2f", sale.getAmountPaid())),
                new Label(String.format("Change Given: PHP %.2f", sale.getChange()))
            );
        } else if (txn instanceof DonationTransaction) {
            DonationTransaction don = (DonationTransaction) txn;
            card.getChildren().add(new Label("Donor Name: " + don.getDonorName()));
            if (DonationTransaction.CASH.equals(don.getDonationType())) {
                card.getChildren().add(new Label(String.format("Cash Donated: PHP %.2f", don.getAmount())));
            } else {
                card.getChildren().add(new Label("Donated Item: " + don.getItemName()));
            }
        }

        // Apply dark text AFTER all labels have been added to card
        for (javafx.scene.Node node : card.getChildren()) {
            if (node instanceof Label) {
                Label lbl = (Label) node;
                if (lbl.getStyle() == null || lbl.getStyle().isEmpty()) {
                    lbl.setStyle("-fx-text-fill: #162623; -fx-font-size: 13px;");
                } else {
                    lbl.setStyle(lbl.getStyle() + " -fx-text-fill: #162623; -fx-font-size: 13px;");
                }
            }
        }

        ScrollPane scrollPane = new ScrollPane(card);
        scrollPane.setFitToWidth(true);
        scrollPane.setStyle("-fx-background: #FAF9F5; -fx-background-color: #FAF9F5; -fx-border-color: #D5CEC0; -fx-border-radius: 14; -fx-background-radius: 14;");
        VBox.setVgrow(scrollPane, Priority.ALWAYS);

        Button closeBtn = new Button("Close");
        closeBtn.setStyle(Dashboard.PRIMARY_BTN);
        closeBtn.setMaxWidth(Double.MAX_VALUE);
        closeBtn.setOnAction(e -> popup.close());

        layout.getChildren().addAll(header, scrollPane, closeBtn);
        popup.setScene(new Scene(layout, 460, 480));
        popup.showAndWait();
    }

    /** Filters the ledger table based on the selected dropdown option. */
    private void filterTransactions(System agriSystem, String selectedFilter) {
        txnTable.getItems().clear();
        for (Transaction t : agriSystem.getTransactionManagement().getTransactionList()) {
            if (selectedFilter.equals("All Transactions")) {
                txnTable.getItems().add(t);
            } else if (selectedFilter.equals("Sales") && t instanceof SaleTransaction) {
                txnTable.getItems().add(t);
            } else if (selectedFilter.equals("Cash Donations") && t.getTransactionType().equals("Donation (Cash)")) {
                txnTable.getItems().add(t);
            } else if (selectedFilter.equals("Item Donations") && t.getTransactionType().equals("Donation (Item)")) {
                txnTable.getItems().add(t);
            } else if (selectedFilter.equals("Voided") && t.isVoided()) {
                txnTable.getItems().add(t);
            }
        }
    }

    /** Voids the selected transaction and refreshes the table status and wallet cards. */
    private void handleVoidTransaction(System agriSystem, Dashboard dash) {
        Transaction selected = txnTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            Dashboard.showModal("No Selection", "Please select a transaction to void.", true);
            return;
        }
        try {
            agriSystem.voidTransaction(selected.getTransactionId());
            txnTable.refresh();

            Wallet wallet = agriSystem.getWallet();
            balanceValLbl.setText(String.format("PHP %.2f", wallet.getCurrentBalance()));
            salesValLbl.setText(String.format("PHP %.2f", wallet.getTotalSalesRevenue()));
            donationsValLbl.setText(String.format("PHP %.2f", wallet.getTotalCashDonations()));
            dash.refreshWallet();
        } catch (Exception ex) {
            Dashboard.showModal("Void Error", ex.getMessage(), true);
        }
    }

    public Parent getView() {
        return rootLayout;
    }
}




