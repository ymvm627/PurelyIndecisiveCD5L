package userManagement;

import java.io.Serializable;

public abstract class User implements Serializable {
    private static final long serialVersionUID = 1L;

    // ATTRIBUTES
    private final String username;
    private String password;
    private final String fullName;

    // CONSTRUCTOR
    public User(String username, String password, String fullName) {
        validateStringInput(username, "Username");
        validateStringInput(password, "Password");
        validateStringInput(fullName, "Full Name");

        this.username = username.trim();
        this.password = password;
        this.fullName = fullName.trim();
    }

    protected void validateStringInput(String input, String fieldName) {
        if (input == null || input.trim().isEmpty()) {
            throw new IllegalArgumentException(fieldName + " cannot be empty or left blank.");
        }
    }

    // Authentication check
    public boolean checkPassword(String inputPassword) {
        return inputPassword != null && this.password.equals(inputPassword);
    }

    public void changePassword(String oldPassword, String newPassword) {
        if (!checkPassword(oldPassword)) {
            throw new IllegalArgumentException("Current password is incorrect.");
        }
        validateStringInput(newPassword, "New Password");
        this.password = newPassword;
    }

    // Polymorphic Role & Permission Methods
    public abstract String getRole();
    public abstract boolean canManageProducts();
    public abstract boolean canRestockInventory();
    public abstract boolean canViewAllClerkSales();

    // GETTERS
    public String getUsername() {
        return username;
    }

    public String getFullName() {
        return fullName;
    }

    @Override
    public String toString() {
        return String.format("%s (%s) - [%s]", fullName, username, getRole());
    }
}
