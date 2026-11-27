package uiManagement;

import java.io.InputStream;
import application.Main;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import systemManagement.System;
import userManagement.Clerk;
import userManagement.Manager;
import userManagement.User;

/**
 * Handles user login and account registration for Managers and Clerks.
 */
public class WelcomeScreen {
    private final Main app;
    private final System agriSystem;
    private final HBox rootLayout;

    private VBox rightPanel;
    private String selectedRole = Manager.ROLE_MANAGER;

    private final Font fredokaFont;
    private final Font poppinsBoldFont;
    private final Font poppinsLightFont;

    private static final String BG_CREAM = "-fx-background-color: #F4F2EC;";
    private static final String ROLE_ACTIVE = "-fx-background-color: #2B6A42; -fx-text-fill: white; -fx-background-radius: 10; -fx-padding: 10 20; -fx-cursor: hand;";
    private static final String ROLE_INACTIVE = "-fx-background-color: #FAF9F5; -fx-text-fill: #2B6A42; -fx-background-radius: 10; -fx-padding: 10 20; -fx-cursor: hand; -fx-border-color: #D5CEC0; -fx-border-radius: 10;";
    private static final String INPUT_STYLE = "-fx-background-color: transparent; -fx-border-color: #8A9690; -fx-border-width: 0 0 1.5 0; -fx-padding: 8 2; -fx-font-size: 14px;";
    private static final String PRIMARY_BTN = "-fx-background-color: #2B6A42; -fx-text-fill: white; -fx-background-radius: 25; -fx-padding: 12 24; -fx-cursor: hand; -fx-font-size: 15px;";

    public WelcomeScreen(Main app, System agriSystem) {
        this.app = app;
        this.agriSystem = agriSystem;

        this.fredokaFont = loadFont("/fonts/fredoka.ttf", 34, FontWeight.BOLD);
        this.poppinsBoldFont = loadFont("/fonts/poppinsLight.ttf", 14, FontWeight.BOLD);
        this.poppinsLightFont = loadFont("/fonts/poppinsLight.ttf", 13, FontWeight.NORMAL);

        this.rootLayout = new HBox(40);
        this.rootLayout.setAlignment(Pos.CENTER);
        this.rootLayout.setPadding(new Insets(36));
        this.rootLayout.setPrefSize(1120, 660);
        this.rootLayout.setStyle(BG_CREAM);

        this.rootLayout.getChildren().addAll(buildLeftPanel(), buildRightPanel());
    }

    private Font loadFont(String path, double size, FontWeight fallback) {
        InputStream stream = getClass().getResourceAsStream(path);
        if (stream != null) {
            Font loaded = Font.loadFont(stream, size);
            if (loaded != null) return loaded;
        }
        return Font.font("System", fallback, size);
    }

    /** Builds the left sage card displaying the Purely Pulpy logo. */
    private StackPane buildLeftPanel() {
        StackPane card = new StackPane();
        card.setPrefSize(430, 500);
        card.setPadding(new Insets(30));
        card.setStyle("-fx-background-color: #C7D5C6; -fx-background-radius: 25;");

        InputStream logoStream = getClass().getResourceAsStream("/logo/logoAndText.png");
        if (logoStream != null) {
            ImageView logo = new ImageView(new Image(logoStream));
            logo.setFitWidth(350);
            logo.setPreserveRatio(true);
            card.getChildren().add(logo);
        } else {
            Label fallback = new Label("PURELY PULPY");
            fallback.setFont(fredokaFont);
            fallback.setStyle("-fx-text-fill: #2B6A42;");
            card.getChildren().add(fallback);
        }
        return card;
    }

    private VBox buildRightPanel() {
        rightPanel = new VBox(16);
        rightPanel.setAlignment(Pos.CENTER);
        rightPanel.setPrefWidth(400);
        rightPanel.setPadding(new Insets(20));

        showLoginView();
        return rightPanel;
    }

    /** Creates the Manager and Clerk toggle buttons. */
    private HBox buildRoleSelector() {
        HBox box = new HBox(12);
        box.setAlignment(Pos.CENTER);

        Button managerBtn = new Button("Manager");
        managerBtn.setFont(poppinsBoldFont);
        managerBtn.setPrefWidth(170);

        Button clerkBtn = new Button("Clerk");
        clerkBtn.setFont(poppinsBoldFont);
        clerkBtn.setPrefWidth(170);

        managerBtn.setStyle(Manager.ROLE_MANAGER.equals(selectedRole) ? ROLE_ACTIVE : ROLE_INACTIVE);
        clerkBtn.setStyle(Clerk.ROLE_CLERK.equals(selectedRole) ? ROLE_ACTIVE : ROLE_INACTIVE);

        managerBtn.setOnAction(e -> {
            selectedRole = Manager.ROLE_MANAGER;
            managerBtn.setStyle(ROLE_ACTIVE);
            clerkBtn.setStyle(ROLE_INACTIVE);
        });

        clerkBtn.setOnAction(e -> {
            selectedRole = Clerk.ROLE_CLERK;
            clerkBtn.setStyle(ROLE_ACTIVE);
            managerBtn.setStyle(ROLE_INACTIVE);
        });

        box.getChildren().addAll(managerBtn, clerkBtn);
        return box;
    }

    /** Displays the sign-in form. */
    private void showLoginView() {
        rightPanel.getChildren().clear();

        Label subtitle = new Label("Welcome back to");
        subtitle.setFont(poppinsLightFont);
        subtitle.setStyle("-fx-text-fill: #5C6963; -fx-font-size: 18px;");

        Label title = new Label("Purely Pulpy");
        title.setFont(fredokaFont);
        title.setStyle("-fx-text-fill: #2B6A42;");

        HBox roleBox = buildRoleSelector();

        TextField usernameField = new TextField();
        usernameField.setPromptText("Username");
        usernameField.setFont(poppinsLightFont);
        usernameField.setStyle(INPUT_STYLE);

        // Password Row with Show / Hide button
        HBox passRow = new HBox(8);
        passRow.setAlignment(Pos.CENTER_LEFT);
        passRow.setStyle("-fx-border-color: #8A9690; -fx-border-width: 0 0 1.5 0;");

        PasswordField hiddenPass = new PasswordField();
        hiddenPass.setPromptText("Password");
        hiddenPass.setFont(poppinsLightFont);
        hiddenPass.setStyle("-fx-background-color: transparent; -fx-padding: 8 2; -fx-font-size: 14px;");
        HBox.setHgrow(hiddenPass, Priority.ALWAYS);

        TextField visiblePass = new TextField();
        visiblePass.setPromptText("Password");
        visiblePass.setFont(poppinsLightFont);
        visiblePass.setStyle("-fx-background-color: transparent; -fx-padding: 8 2; -fx-font-size: 14px;");
        visiblePass.setVisible(false);
        visiblePass.setManaged(false);
        HBox.setHgrow(visiblePass, Priority.ALWAYS);
        visiblePass.textProperty().bindBidirectional(hiddenPass.textProperty());

        Button toggleBtn = new Button("Show");
        toggleBtn.setFont(poppinsLightFont);
        toggleBtn.setStyle("-fx-background-color: transparent; -fx-text-fill: #2B6A42; -fx-cursor: hand;");
        toggleBtn.setOnAction(e -> {
            if (visiblePass.isVisible()) {
                visiblePass.setVisible(false);
                visiblePass.setManaged(false);
                hiddenPass.setVisible(true);
                hiddenPass.setManaged(true);
                toggleBtn.setText("Show");
            } else {
                hiddenPass.setVisible(false);
                hiddenPass.setManaged(false);
                visiblePass.setVisible(true);
                visiblePass.setManaged(true);
                toggleBtn.setText("Hide");
            }
        });
        passRow.getChildren().addAll(hiddenPass, visiblePass, toggleBtn);


        Label errorLabel = new Label("");
        errorLabel.setFont(poppinsLightFont);
        errorLabel.setStyle("-fx-text-fill: #C93B3B; -fx-font-size: 12px;");

        Button signInBtn = new Button("Sign In");
        signInBtn.setFont(poppinsBoldFont);
        signInBtn.setMaxWidth(Double.MAX_VALUE);
        signInBtn.setStyle(PRIMARY_BTN);

        signInBtn.setOnAction(e -> {
            try {
                User user = agriSystem.login(usernameField.getText().trim(), hiddenPass.getText());
                if (!user.getRole().equalsIgnoreCase(selectedRole)) {
                    agriSystem.logout();
                    errorLabel.setText("This account is registered as a " + user.getRole() + ".");
                    return;
                }
                app.showDashboard(user);
            } catch (Exception ex) {
                errorLabel.setText(ex.getMessage());
            }
        });

        Button createAccountBtn = new Button("New here? Create an account");
        createAccountBtn.setFont(poppinsLightFont);
        createAccountBtn.setStyle("-fx-background-color: transparent; -fx-text-fill: #2B6A42; -fx-cursor: hand;");
        createAccountBtn.setOnAction(e -> showRegisterView());

        rightPanel.getChildren().addAll(subtitle, title, roleBox, usernameField, passRow, errorLabel, signInBtn, createAccountBtn);
    }

    /** Displays the account registration form. */
    private void showRegisterView() {
        rightPanel.getChildren().clear();

        Label title = new Label("Create Account");
        title.setFont(fredokaFont);
        title.setStyle("-fx-text-fill: #2B6A42; -fx-font-size: 30px;");

        HBox roleBox = buildRoleSelector();

        TextField fullNameField = new TextField();
        fullNameField.setPromptText("Full Name");
        fullNameField.setFont(poppinsLightFont);
        fullNameField.setStyle(INPUT_STYLE);

        TextField usernameField = new TextField();
        usernameField.setPromptText("Username");
        usernameField.setFont(poppinsLightFont);
        usernameField.setStyle(INPUT_STYLE);

        PasswordField passwordField = new PasswordField();
        passwordField.setPromptText("Password");
        passwordField.setFont(poppinsLightFont);
        passwordField.setStyle(INPUT_STYLE);

        Label errorLabel = new Label("");
        errorLabel.setFont(poppinsLightFont);
        errorLabel.setStyle("-fx-text-fill: #C93B3B; -fx-font-size: 12px;");

        Button registerBtn = new Button("Create Account");
        registerBtn.setFont(poppinsBoldFont);
        registerBtn.setMaxWidth(Double.MAX_VALUE);
        registerBtn.setStyle(PRIMARY_BTN);

        registerBtn.setOnAction(e -> {
            try {
                agriSystem.registerAccount(
                    usernameField.getText().trim(),
                    passwordField.getText(),
                    fullNameField.getText().trim(),
                    selectedRole
                );
                showLoginView();
            } catch (Exception ex) {
                errorLabel.setText(ex.getMessage());
            }
        });

        Button backBtn = new Button("← Back to Sign In");
        backBtn.setFont(poppinsLightFont);
        backBtn.setStyle("-fx-background-color: transparent; -fx-text-fill: #2B6A42; -fx-cursor: hand;");
        backBtn.setOnAction(e -> showLoginView());

        rightPanel.getChildren().addAll(title, roleBox, fullNameField, usernameField, passwordField, errorLabel, registerBtn, backBtn);
    }

    public Parent getView() {
        return rootLayout;
    }
}
