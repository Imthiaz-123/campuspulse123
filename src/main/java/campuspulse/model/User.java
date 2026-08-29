package campuspulse.model;

/**
 * A simple user model used by the login system.
 * Holds the credentials and role of the person currently signed in.
 */
public class User {

    private final String username;
    private final UserRole role;

    public User(String username, UserRole role) {
        this.username = username;
        this.role = role;
    }

    public String getUsername() {
        return username;
    }

    public UserRole getRole() {
        return role;
    }

    @Override
    public String toString() {
        return "User{username='" + username + "', role=" + role + "}";
    }
}
