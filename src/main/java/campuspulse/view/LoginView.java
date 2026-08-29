package campuspulse.view;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Hyperlink;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Stage;
import campuspulse.controller.LoginController;
import campuspulse.model.UserRole;
import campuspulse.util.UiHelper;

/**
 * The CampusPulse login screen.
 *
 * Shows the app name, username / password fields, a role selector and a login
 * button. Delegates the actual sign-in logic to {@link LoginController}.
 */
public class LoginView {

    private final LoginController controller = new LoginController();

    private TextField usernameField;
    private PasswordField passwordField;
    private ComboBox<UserRole> roleCombo;
    private Label messageLabel;

    public void show(Stage stage) {
        BorderPane root = new BorderPane();
        root.setStyle("-fx-background-color: #f3f4f6;");

        // ---- Top: app name banner ----
        VBox banner = new VBox(4);
        banner.setPadding(new Insets(36, 0, 12, 0));
        banner.setAlignment(Pos.CENTER);

        Label appName = new Label("CampusPulse");
        appName.setFont(Font.font("Segoe UI", FontWeight.BOLD, 34));
        appName.setStyle("-fx-text-fill: #1e3a5f;");

        Label tagline = new Label("College Management Dashboard");
        tagline.setFont(Font.font("Segoe UI", 15));
        tagline.setStyle("-fx-text-fill: #6b7280;");

        banner.getChildren().addAll(appName, tagline);
        root.setTop(banner);

        // ---- Center: login form card ----
        VBox form = new VBox(18);
        form.setAlignment(Pos.CENTER);
        form.setMaxWidth(340);
        form.setPadding(new Insets(32));
        form.setStyle("-fx-background-color: white; -fx-background-radius: 14; "
                + "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.10), 12, 0, 0, 4);");

        Label formTitle = UiHelper.heading("Sign In");
        Label formHint = UiHelper.hint("Use your CampusPulse credentials");

        usernameField = UiHelper.textField("Username");
        passwordField = UiHelper.passwordField("Password");

        roleCombo = new ComboBox<>();
        roleCombo.getItems().addAll(UserRole.values());
        roleCombo.setValue(UserRole.STUDENT);
        roleCombo.setPrefWidth(280);
        roleCombo.setStyle("-fx-background-radius: 8; -fx-border-radius: 8; "
                + "-fx-border-color: #d1d5db; -fx-border-width: 1; -fx-padding: 8;");

        VBox roleField = UiHelper.fieldWithLabel("Role", roleCombo);

        Button loginButton = UiHelper.primaryButton("Login");
        loginButton.setOnAction(e -> handleLogin(stage));

        messageLabel = new Label();
        messageLabel.setFont(Font.font("Segoe UI", 12));
        messageLabel.setStyle("-fx-text-fill: #dc2626;");
        messageLabel.setWrapText(true);
        messageLabel.setVisible(false);

        Hyperlink forgotLink = new Hyperlink("Forgot password?");
        forgotLink.setStyle("-fx-text-fill: #2563eb; -fx-font-size: 12;");
        forgotLink.setOnAction(e -> messageLabel.setText("Password reset is not available yet."));
        HBox forgotBox = UiHelper.centered(forgotLink);

        form.getChildren().addAll(
                formTitle, formHint,
                UiHelper.fieldWithLabel("Username", usernameField),
                UiHelper.fieldWithLabel("Password", passwordField),
                roleField,
                loginButton,
                messageLabel,
                forgotBox
        );

        VBox centerWrap = new VBox(form);
        centerWrap.setAlignment(Pos.CENTER);
        centerWrap.setPadding(UiHelper.screenPadding());
        root.setCenter(centerWrap);

        // ---- Bottom: footer ----
        Label footer = new Label("© 2026 CampusPulse");
        footer.setFont(Font.font("Segoe UI", 11));
        footer.setStyle("-fx-text-fill: #9ca3af;");
        HBox footerBox = new HBox(footer);
        footerBox.setAlignment(Pos.CENTER);
        footerBox.setPadding(new Insets(0, 0, 18, 0));
        root.setBottom(footerBox);

        Scene scene = new Scene(root, 900, 620);
        scene.getStylesheets().add(getClass().getResource("/campuspulse/app.css").toExternalForm());
        stage.setTitle("CampusPulse — Login");
        stage.setScene(scene);
        stage.show();
    }

    private void handleLogin(Stage stage) {
        String username = usernameField.getText();
        String password = passwordField.getText();
        UserRole role = roleCombo.getValue();

        String error = controller.login(stage, username, password, role);
        if (error == null) {
            // Login succeeded — the controller has already opened the dashboard.
            return;
        }
        messageLabel.setText(error);
        messageLabel.setVisible(true);
    }
}
