package uiManagement;

import java.io.InputStream;
import application.Main;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.Scene;
import javafx.stage.Modality;
import javafx.stage.Stage;
import systemManagement.System;
import userManagement.User;

/**
 * Base dashboard layout providing the sage navigation sidebar, live wallet display,
 * and dynamic screen switching for Managers and Clerks.
 */
public abstract class Dashboard {
    protected final Main app;
    protected final System agriSystem;
    protected final User currentUser;
    protected final BorderPane rootLayout;
    protected final StackPane contentArea;
    protected Label sidebarWalletLabel;
    private Button activeNavButton;
    protected Button invBtn;
    protected Button notifBtn;


    // Shared UI Theme Constants
    public static final String BG_CREAM = "-fx-background-color: #F4F2EC;";
    public static final String SIDEBAR_SAGE = "-fx-background-color: #C7D5C6; -fx-border-color: #B4C4B3; -fx-border-width: 0 1 0 0;";
    public static final String CARD_WHITE = "-fx-background-color: #FAF9F5; -fx-background-radius: 14; -fx-border-color: #D5CEC0; -fx-border-radius: 14;";
    public static final String CARD_SAGE_TINT = "-fx-background-color: #E3EAE2; -fx-background-radius: 12;";
    public static final String PRIMARY_BTN = "-fx-background-color: #264E36; -fx-text-fill: white; -fx-background-radius: 10; -fx-padding: 9 16; -fx-cursor: hand; -fx-font-weight: bold;";
    public static final String OUTLINE_BTN = "-fx-background-color: #FAF9F5; -fx-text-fill: #162623; -fx-border-color: #D5CEC0; -fx-border-radius: 10; -fx-background-radius: 10; -fx-padding: 8 14; -fx-cursor: hand;";
    public static final String DANGER_BTN = "-fx-background-color: #C93B3B; -fx-text-fill: white; -fx-background-radius: 10; -fx-padding: 9 16; -fx-cursor: hand; -fx-font-weight: bold;";
    public static final String INPUT_STYLE = "-fx-background-color: #FAF9F5; -fx-border-color: #C8C1B4; -fx-border-radius: 8; -fx-background-radius: 8; -fx-padding: 8 12;";

    private static final String NAV_ACTIVE = "-fx-background-color: #264E36; -fx-text-fill: white; -fx-background-radius: 10; -fx-padding: 10 14; -fx-cursor: hand; -fx-font-weight: bold;";
    private static final String NAV_INACTIVE = "-fx-background-color: transparent; -fx-text-fill: #162623; -fx-background-radius: 10; -fx-padding: 10 14; -fx-cursor: hand;";

    protected final Font titleFont;
    protected final Font boldFont;
    protected final Font regularFont;

    public Dashboard(Main app, System agriSystem, User currentUser) {
        this.app = app;
        this.agriSystem = agriSystem;
        this.currentUser = currentUser;

        this.titleFont = loadFont("/fonts/fredoka.ttf", 24, FontWeight.BOLD);
        this.boldFont = loadFont("/fonts/poppinsLight.ttf", 13.5, FontWeight.BOLD);
        this.regularFont = loadFont("/fonts/poppinsLight.ttf", 12.5, FontWeight.NORMAL);

        this.rootLayout = new BorderPane();
        this.rootLayout.setPrefSize(1120, 660);
        this.rootLayout.setStyle(BG_CREAM);

        this.contentArea = new StackPane();
        this.contentArea.setPadding(new Insets(22, 26, 22, 26));

        this.rootLayout.setLeft(buildSidebar());
        this.rootLayout.setCenter(contentArea);

        showDashboardHome();
    }

    protected Font loadFont(String path, double size, FontWeight weight) {
        InputStream stream = getClass().getResourceAsStream(path);
        if (stream != null) {
            Font loaded = Font.loadFont(stream, size);
            if (loaded != null) return loaded;
        }
        return Font.font("System", weight, size);
    }

    /** Builds the sage navigation sidebar with brand logo, screen links, wallet box, and logout. */
    private VBox buildSidebar() {
        VBox sidebar = new VBox(10);
        sidebar.setPrefWidth(225);
        sidebar.setPadding(new Insets(20, 16, 20, 16));
        sidebar.setStyle(SIDEBAR_SAGE);

        InputStream logoStream = getClass().getResourceAsStream("/logo/logoAndText.png");
        if (logoStream != null) {
            ImageView logo = new ImageView(new Image(logoStream));
            logo.setFitWidth(155);
            logo.setPreserveRatio(true);
            sidebar.getChildren().add(logo);
        }

        Button dashBtn = makeNavButton("Dashboard", true);
        this.invBtn = makeNavButton("Inventory", false);
        Button txBtn = makeNavButton("Cash Flow & Sales", false);

        dashBtn.setOnAction(e -> { setActiveNav(dashBtn); refreshWallet(); showDashboardHome(); });
        invBtn.setOnAction(e -> { setActiveNav(invBtn); refreshWallet(); switchCenter(new InventoryScreen(agriSystem, currentUser, this).getView()); });
        txBtn.setOnAction(e -> { setActiveNav(txBtn); refreshWallet(); switchCenter(new TransactionFlowScreen(agriSystem, currentUser, this).getView()); });

        sidebar.getChildren().addAll(dashBtn, invBtn, txBtn);

        if (currentUser.canViewAllClerkSales()) {
            Button clerksBtn = makeNavButton("Clerks", false);
            clerksBtn.setOnAction(e -> { setActiveNav(clerksBtn); showClerkInspector(); });

            int alertCount = agriSystem.getManagerNotifications().size();
            this.notifBtn = makeNavButton("Notifications (" + alertCount + ")", false);
            notifBtn.setOnAction(e -> {
                setActiveNav(notifBtn);
                showNotificationsView(notifBtn);
            });

            sidebar.getChildren().addAll(clerksBtn, notifBtn);
        }


        Region spacer = new Region();
        VBox.setVgrow(spacer, Priority.ALWAYS);
        // Dark Forest-Green Store Wallet Card
        VBox walletCard = new VBox(3);
        walletCard.setPadding(new Insets(12, 14, 12, 14));
        walletCard.setStyle(
            "-fx-background-color: #264E36; " +
            "-fx-background-radius: 12;"
        );

        Label walletTitle = new Label("Store Wallet");
        walletTitle.setFont(regularFont);
        walletTitle.setStyle("-fx-text-fill: #C7D5C6; -fx-font-size: 11.5px;");

        sidebarWalletLabel = new Label(String.format("PHP %.2f", agriSystem.getWallet().getCurrentBalance()));
        sidebarWalletLabel.setFont(titleFont);
        sidebarWalletLabel.setStyle("-fx-text-fill: #FAF9F5; -fx-font-size: 20px;");

        walletCard.getChildren().addAll(walletTitle, sidebarWalletLabel);


        // User Profile Card
        HBox profileCard = new HBox(10);
        profileCard.setAlignment(Pos.CENTER_LEFT);
        profileCard.setPadding(new Insets(10, 12, 10, 12));
        profileCard.setStyle("-fx-background-color: #B5C7B4; -fx-background-radius: 12;");

        // Circular Initial Avatar (e.g., "B" for Belinda)
        String initial = currentUser.getFullName().substring(0, 1).toUpperCase();
        Label avatarLbl = new Label(initial);
        avatarLbl.setFont(boldFont);
        avatarLbl.setAlignment(Pos.CENTER);
        avatarLbl.setPrefSize(34, 34);
        avatarLbl.setMinSize(34, 34);
        avatarLbl.setStyle("-fx-background-color: #264E36; -fx-text-fill: #FAF9F5; -fx-background-radius: 17; -fx-font-size: 14px;");

        VBox userTextBox = new VBox(2);
        Label nameLbl = new Label(currentUser.getFullName());
        nameLbl.setFont(boldFont);
        nameLbl.setStyle("-fx-text-fill: #162623; -fx-font-size: 12.5px;");
        nameLbl.setWrapText(true);

        Label roleUserLbl = new Label("@" + currentUser.getUsername() + " • " + currentUser.getRole());
        roleUserLbl.setFont(regularFont);
        roleUserLbl.setStyle("-fx-text-fill: #374941; -fx-font-size: 11px;");

        userTextBox.getChildren().addAll(nameLbl, roleUserLbl);
        profileCard.getChildren().addAll(avatarLbl, userTextBox);

        // Logout Button
        Button logoutBtn = new Button("Logout");
        logoutBtn.setFont(boldFont);
        logoutBtn.setMaxWidth(Double.MAX_VALUE);
        String logoutNormal = "-fx-background-color: #C93B3B; -fx-text-fill: white; -fx-background-radius: 10; -fx-padding: 10 14; -fx-cursor: hand; -fx-font-weight: bold;";
        String logoutHover = "-fx-background-color: #A82E2E; -fx-text-fill: white; -fx-background-radius: 10; -fx-padding: 10 14; -fx-cursor: hand; -fx-font-weight: bold;";
        logoutBtn.setStyle(logoutNormal);
        logoutBtn.setOnMouseEntered(e -> logoutBtn.setStyle(logoutHover));
        logoutBtn.setOnMouseExited(e -> logoutBtn.setStyle(logoutNormal));
        logoutBtn.setOnAction(e -> app.showWelcomeScreen());

        sidebar.getChildren().addAll(spacer, walletCard, profileCard, logoutBtn);
        return sidebar;
    }

    private Button makeNavButton(String text, boolean isActive) {
        Button btn = new Button(text);
        btn.setFont(boldFont);
        btn.setMaxWidth(Double.MAX_VALUE);
        btn.setAlignment(Pos.CENTER_LEFT);
        if (isActive) {
            activeNavButton = btn;
            btn.setStyle(NAV_ACTIVE);
        } else {
            btn.setStyle(NAV_INACTIVE);
        }
        return btn;
    }

    protected void setActiveNav(Button selected) {
        if (activeNavButton != null) {
            activeNavButton.setStyle(NAV_INACTIVE);
        }
        activeNavButton = selected;
        if (activeNavButton != null) {
            activeNavButton.setStyle(NAV_ACTIVE);
        }
    }


    /** Updates the sidebar wallet balance and notification badge count. */
    public void refreshWallet() {
        if (sidebarWalletLabel != null) {
            sidebarWalletLabel.setText(String.format("PHP %.2f", agriSystem.getWallet().getCurrentBalance()));
        }
        if (notifBtn != null) {
            notifBtn.setText("Notifications (" + agriSystem.getManagerNotifications().size() + ")");
        }
    }

    
    public void openInventoryScreen() {
        if (invBtn != null) {
            setActiveNav(invBtn);
        }
        refreshWallet();
        switchCenter(new InventoryScreen(agriSystem, currentUser, this).getView());
    }


    /** Displays a custom styled Purely Pulpy modal dialog instead of a standard JavaFX Alert. */
    public static void showModal(String title, String message, boolean isError) {
        Stage popup = new Stage();
        popup.initModality(Modality.APPLICATION_MODAL);
        popup.setTitle(title);

        VBox layout = new VBox(14);
        layout.setPadding(new Insets(24));
        layout.setAlignment(Pos.CENTER);
        layout.setPrefWidth(380);
        layout.setStyle("-fx-background-color: #F4F2EC;");

        Label titleLbl = new Label(title);
        if (isError) {
            titleLbl.setStyle("-fx-font-size: 19px; -fx-font-weight: bold; -fx-text-fill: #9E2A2B;");
        } else {
            titleLbl.setStyle("-fx-font-size: 19px; -fx-font-weight: bold; -fx-text-fill: #264E36;");
        }

        Label msgLbl = new Label(message);
        msgLbl.setWrapText(true);
        msgLbl.setMaxWidth(330);
        msgLbl.setMinHeight(Region.USE_PREF_SIZE);
        msgLbl.setAlignment(Pos.CENTER);
        msgLbl.setStyle("-fx-font-size: 13px; -fx-text-fill: #162623;");

        Button okBtn = new Button("OK");
        okBtn.setPrefWidth(130);
        if (isError) {
            okBtn.setStyle(DANGER_BTN);
        } else {
            okBtn.setStyle(PRIMARY_BTN);
        }
        okBtn.setOnAction(e -> popup.close());

        layout.getChildren().addAll(titleLbl, msgLbl, okBtn);
        popup.setScene(new Scene(layout));
        popup.sizeToScene();
        popup.showAndWait();
    }

    
    protected void switchCenter(Parent view) {
        contentArea.getChildren().setAll(view);
    }

    protected void showClerkInspector() {}
    protected void showNotificationsView(Button notifBtn) {}
    protected abstract void showDashboardHome();

    public Parent getView() {
        return rootLayout;
    }
}
