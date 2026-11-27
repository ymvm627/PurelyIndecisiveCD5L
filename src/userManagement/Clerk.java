package userManagement;

public class Clerk extends User {
    private static final long serialVersionUID = 1L;
    public static final String ROLE_CLERK = "Clerk";

    public Clerk(String username, String password, String fullName) {
        super(username, password, fullName);
    }

    @Override
    public String getRole() {
        return ROLE_CLERK;
    }

    @Override
    public boolean canManageProducts() {
        return false;
    }

    @Override
    public boolean canRestockInventory() {
        return false;
    }

    @Override
    public boolean canViewAllClerkSales() {
        return false;
    }
}
