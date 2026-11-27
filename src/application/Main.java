package application;

import javafx.application.Application;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import systemManagement.System;
import uiManagement.ClerkDashboard;
import uiManagement.Dashboard;
import uiManagement.ManagerDashboard;
import uiManagement.WelcomeScreen;
import userManagement.Manager;
import userManagement.User;

public class Main extends Application {
    private Stage primaryStage;
    private System agriSystem;

    @Override
    public void start(Stage primaryStage) {
        this.primaryStage = primaryStage;
        this.agriSystem = System.loadOrCreate();

        primaryStage.setTitle("Purely Pulpy — Agriculture Data Management System");

        showWelcomeScreen();
        primaryStage.show();
    }

    // ==================== SCREEN SWITCHING METHODS ====================

    public void showWelcomeScreen() {
        agriSystem.logout();
        WelcomeScreen screen = new WelcomeScreen(this, agriSystem);
        switchScene(screen.getView(), 950, 510, false);
    }

    public void showDashboard(User user) {
        Dashboard dashboard;
        if (user instanceof Manager) {
            dashboard = new ManagerDashboard(this, agriSystem, user);
        } else {
            dashboard = new ClerkDashboard(this, agriSystem, user);
        }
        switchScene(dashboard.getView(), 1200, 760, true);
    }

    private void switchScene(Parent newRoot, double width, double height, boolean resizable) {
        if (primaryStage.getScene() == null) {
            Scene scene = new Scene(newRoot, width, height);
            primaryStage.setScene(scene);
        } else {
            primaryStage.getScene().setRoot(newRoot);
            primaryStage.setWidth(width);
            primaryStage.setHeight(height);
        }
        primaryStage.setResizable(resizable);
        primaryStage.centerOnScreen();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
