package campuspulse.controller;

import java.util.ArrayList;
import java.util.List;
import campuspulse.model.UserAccount;
import campuspulse.model.UserRole;

/**
 * Manages user accounts for the admin user-management module.
 * Uses in-memory seeded data.
 */
public class UserController {

    private final List<UserAccount> accounts = new ArrayList<>();

    public UserController() {
        accounts.add(new UserAccount("admin", UserRole.ADMIN, true));
        accounts.add(new UserAccount("staff", UserRole.STAFF, true));
        accounts.add(new UserAccount("student", UserRole.STUDENT, true));
        accounts.add(new UserAccount("staff2", UserRole.STAFF, true));
        accounts.add(new UserAccount("student2", UserRole.STUDENT, false));
    }

    public List<UserAccount> getAccounts() {
        return accounts;
    }

    public String addAccount(String username, UserRole role) {
        if (username == null || username.isBlank()) {
            return "Username is required.";
        }
        if (role == null) {
            return "Role is required.";
        }
        if (accounts.stream().anyMatch(a -> a.getUsername().equalsIgnoreCase(username.trim()))) {
            return "Username already exists.";
        }
        accounts.add(new UserAccount(username.trim(), role, true));
        return null;
    }

    public String updateAccount(String username, UserRole role, boolean enabled) {
        UserAccount account = accounts.stream()
                .filter(a -> a.getUsername().equalsIgnoreCase(username))
                .findFirst().orElse(null);
        if (account == null) {
            return "Account not found.";
        }
        account.setEnabled(enabled);
        return null;
    }

    public void deleteAccount(String username) {
        accounts.removeIf(a -> a.getUsername().equalsIgnoreCase(username));
    }
}
