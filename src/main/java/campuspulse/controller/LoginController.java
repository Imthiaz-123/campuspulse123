package campuspulse.controller;

import javafx.stage.Stage;
import campuspulse.model.User;
import campuspulse.model.UserRole;
import campuspulse.service.AuthenticationService;
import campuspulse.view.DashboardView;

/**
 * Coordinates the login flow between the login screen and the authentication
 * service. On success it opens the role-appropriate dashboard; on failure it
 * returns an error message that the view can display.
 *
 * The role selected in the dropdown is only a convenience hint — the user's
 * real role is always determined by the account's credentials. If the selected
 * role does not match the account's real role, login is rejected.
 */
public class LoginController {

    private final AuthenticationService authService = new AuthenticationService();

    /**
     * Attempts to sign the user in.
     *
     * @param stage        the current JavaFX stage (reused for the dashboard)
     * @param username     username typed in the form
     * @param password      password typed in the form
     * @param selectedRole  role selected in the form dropdown
     * @return null on success (dashboard is opened), or an error message string
     */
    public String login(Stage stage, String username, String password, UserRole selectedRole) {
        if (username == null || username.isBlank()) {
            return "Please enter a username.";
        }
        if (password == null || password.isBlank()) {
            return "Please enter a password.";
        }
        if (selectedRole == null) {
            return "Please select a role.";
        }

        User user = authService.login(username, password);
        if (user == null) {
            return "Invalid username or password.";
        }

        // The account's real role must match the role the user selected.
        if (user.getRole() != selectedRole) {
            return "Selected role does not match this account.";
        }

        // Login succeeded — open the dashboard for the user's real role.
        DashboardView dashboard = new DashboardView(user);
        dashboard.show(stage);
        return null;
    }
}
