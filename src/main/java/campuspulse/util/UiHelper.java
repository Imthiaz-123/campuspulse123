package campuspulse.util;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

/**
 * Small helper methods shared across CampusPulse views so the UI code stays
 * short, consistent and beginner-friendly.
 */
public final class UiHelper {

    private UiHelper() {
        // Utility class — not meant to be instantiated.
    }

    /** Creates a heading label using the app's accent colour. */
    public static Label heading(String text) {
        Label label = new Label(text);
        label.setFont(Font.font("Segoe UI", FontWeight.BOLD, 22));
        label.setStyle("-fx-text-fill: #1e3a5f;");
        return label;
    }

    /** Creates a subheading / hint label in a muted grey. */
    public static Label hint(String text) {
        Label label = new Label(text);
        label.setFont(Font.font("Segoe UI", 13));
        label.setStyle("-fx-text-fill: #6b7280;");
        return label;
    }

    /** Creates a styled, rounded text field. */
    public static TextField textField(String prompt) {
        TextField field = new TextField();
        field.setPromptText(prompt);
        field.setPrefWidth(280);
        field.setStyle("-fx-background-radius: 8; -fx-border-radius: 8; "
                + "-fx-border-color: #d1d5db; -fx-border-width: 1; -fx-padding: 10;");
        return field;
    }

    /** Creates a styled, rounded password field. */
    public static PasswordField passwordField(String prompt) {
        PasswordField field = new PasswordField();
        field.setPromptText(prompt);
        field.setPrefWidth(280);
        field.setStyle("-fx-background-radius: 8; -fx-border-radius: 8; "
                + "-fx-border-color: #d1d5db; -fx-border-width: 1; -fx-padding: 10;");
        return field;
    }

    /** Creates the primary action button used on forms. */
    public static Button primaryButton(String text) {
        Button button = new Button(text);
        button.setPrefWidth(280);
        button.setStyle("-fx-background-color: #2563eb; -fx-text-fill: white; "
                + "-fx-background-radius: 8; -fx-font-weight: bold; -fx-padding: 12 0;");
        return button;
    }

    /** Creates a form field with a label stacked above an input control. */
    public static VBox fieldWithLabel(String labelText, javafx.scene.Node input) {
        Label label = new Label(labelText);
        label.setFont(Font.font("Segoe UI", FontWeight.BOLD, 13));
        label.setStyle("-fx-text-fill: #374151;");
        VBox box = new VBox(6, label, input);
        return box;
    }

    /** Creates a centred horizontal spacer with the given width. */
    public static HBox centered(javafx.scene.Node node) {
        HBox box = new HBox(node);
        box.setAlignment(Pos.CENTER);
        return box;
    }

    /** Standard outer padding used by screens. */
    public static Insets screenPadding() {
        return new Insets(40);
    }
}
