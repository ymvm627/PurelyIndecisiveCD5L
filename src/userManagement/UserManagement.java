package userManagement;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class UserManagement implements Serializable {
    private static final long serialVersionUID = 1L;

    // Key: lowercase username | Value: User object
    private final Map<String, User> users;

    public UserManagement() {
        this.users = new LinkedHashMap<>();
        setDefaultUsers();
    }

    // Registers a new user account
    public void registerUser(User user) {
        if (user == null) {
            throw new IllegalArgumentException("User cannot be null.");
        }
        String key = user.getUsername().toLowerCase();
        if (users.containsKey(key)) {
            throw new IllegalArgumentException("Username '" + user.getUsername() + "' is already taken.");
        }
        users.put(key, user);
    }

    // Authenticates credentials and returns the logged-in User
    public User authenticate(String username, String password) {
        if (username == null || username.trim().isEmpty() || password == null || password.isEmpty()) {
            throw new IllegalArgumentException("Username and password are required.");
        }
        User user = users.get(username.trim().toLowerCase());
        if (user == null || !user.checkPassword(password)) {
            throw new IllegalArgumentException("Invalid username or password.");
        }
        return user;
    }

    public User getUserByUsername(String username) {
        if (username == null) return null;
        return users.get(username.trim().toLowerCase());
    }

    // Helpful for Manager Dashboard to list and inspect each Clerk's dashboard/sales
    public List<Clerk> getAllClerks() {
        List<Clerk> clerks = new ArrayList<>();
        for (User user : users.values()) {
            if (user instanceof Clerk) {
                clerks.add((Clerk) user);
            }
        }
        return clerks;
    }

    public List<User> getAllUsers() {
        return new ArrayList<>(users.values());
    }

    // Sets initial Manager and Clerk accounts for immediate testing/demo
    private void setDefaultUsers() {
        registerUser(new Manager("bubbly", "admin123", "Bubbly"));
        registerUser(new Clerk("belinda", "clerk123", "Belinda Mariano"));
        registerUser(new Clerk("donato", "clerk123", "Donato Pangilinan"));
    }
}
