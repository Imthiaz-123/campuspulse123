package campuspulse.service;

import java.util.HashMap;
import java.util.Map;
import campuspulse.model.User;
import campuspulse.model.UserRole;

/**
 * Handles authentication for CampusPulse.
 *
 * For now this uses temporary in-memory demo credentials so the UI can be tested.
 * Each demo account is bound to a fixed role — the role cannot be chosen at login.
 * Later this will be replaced by a real database-backed authentication service.
 */
public class AuthenticationService {

    /** A demo account: its password and the real role it belongs to. */
    private record Account(String password, UserRole role) {}

    private final Map<String, Account> demoAccounts = new HashMap<>();

    public AuthenticationService() {
        // Temporary demo accounts — replace with a real data source later.
        demoAccounts.put("admin", new Account("admin123", UserRole.ADMIN));
        demoAccounts.put("staff", new Account("staff123", UserRole.STAFF));
        demoAccounts.put("student", new Account("student123", UserRole.STUDENT));
    }

    /**
     * Authenticates a user by username and password only.
     * The returned user always carries the account's real role — never a
     * caller-chosen role.
     *
     * @param username the username typed in the login form
     * @param password the password typed in the login form
     * @return the signed-in User with its real role, or null if the credentials
     *         are wrong
     */
    public User login(String username, String password) {
        if (username == null || password == null) {
            return null;
        }
        Account account = demoAccounts.get(username.trim().toLowerCase());
        if (account != null && account.password().equals(password)) {
            return new User(username.trim(), account.role());
        }
        return null;
    }
}
