package campuspulse.model;

/**
 * A user account manageable by admins.
 */
public class UserAccount {

    private final String username;
    private final UserRole role;
    private boolean enabled;

    public UserAccount(String username, UserRole role, boolean enabled) {
        this.username = username;
        this.role = role;
        this.enabled = enabled;
    }

    public String getUsername() {
        return username;
    }

    public UserRole getRole() {
        return role;
    }

    public boolean isEnabled() {
        return enabled;
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }
}
