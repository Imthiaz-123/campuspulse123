package campuspulse;

import javafx.application.Application;
import javafx.stage.Stage;
import campuspulse.view.LoginView;

/**
 * Main entry point for the CampusPulse desktop application.
 * Launches the JavaFX runtime and shows the login screen.
 */
public class Main extends Application {

    @Override
    public void start(Stage stage) {
        LoginView loginView = new LoginView();
        loginView.show(stage);
    }

    public static void main(String[] args) {
        launch();
    }
}
