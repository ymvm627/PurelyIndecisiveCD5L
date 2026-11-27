package userManagement;

public class Manager extends User {
    private static final long serialVersionUID = 1L;
    public static final String ROLE_MANAGER = "Manager";

    public Manager(String username, String password, String fullName) {
        super(username, password, fullName);
    }

    @Override
    public String getRole() {
        return ROLE_MANAGER;
    }

    @Override
    public boolean canManageProducts() {
        return true;
    }

    @Override
    public boolean canRestockInventory() {
        return true;
    }

    @Override
    public boolean canViewAllClerkSales() {
        return true;
    }
}
