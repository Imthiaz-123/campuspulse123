package campuspulse.view;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.SelectionMode;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import campuspulse.model.UserAccount;
import campuspulse.model.UserRole;
import campuspulse.controller.UserController;
import campuspulse.util.UiHelper;

/**
 * Admin-only user management screen.
 */
public class AdminView {

    private final UserController controller = new UserController();
    private final TableView<UserAccount> table = new TableView<>();
    private final ObservableList<UserAccount> data = FXCollections.observableArrayList();

    private TextField usernameField;
    private ComboBox<UserRole> roleCombo;
    private Label messageLabel;

    public VBox getContent() {
        VBox root = new VBox(16);
        root.setPadding(new Insets(24));
        root.setStyle("-fx-background-color: #f8fafc;");

        Label title = new Label("User Management");
        title.setFont(Font.font("Segoe UI", FontWeight.BOLD, 22));
        title.setStyle("-fx-text-fill: #1e3a5f;");

        Label subtitle = new Label("Manage user accounts, roles and access status");
        subtitle.setFont(Font.font("Segoe UI", 13));
        subtitle.setStyle("-fx-text-fill: #6b7280;");

        root.getChildren().addAll(title, subtitle);
        root.getChildren().add(buildForm());
        root.getChildren().add(buildTable());
        refreshTable();
        return root;
    }

    private VBox buildForm() {
        VBox form = new VBox(12);
        form.setPadding(new Insets(16));
        form.setStyle("-fx-background-color: white; -fx-background-radius: 10; "
                + "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.06), 8, 0, 0, 2);");

        Label formTitle = new Label("Add New User");
        formTitle.setFont(Font.font("Segoe UI", FontWeight.BOLD, 15));
        formTitle.setStyle("-fx-text-fill: #1e3a5f;");

        usernameField = UiHelper.textField("Username");
        usernameField.setPrefWidth(200);

        roleCombo = new ComboBox<>();
        roleCombo.getItems().addAll(UserRole.values());
        roleCombo.setValue(UserRole.STUDENT);
        roleCombo.setPrefWidth(160);

        Button addBtn = new Button("Add User");
        addBtn.setStyle("-fx-background-color: #2563eb; -fx-text-fill: white; "
                + "-fx-background-radius: 8; -fx-font-weight: bold; -fx-padding: 10 20;");
        addBtn.setOnAction(e -> handleAdd());

        Button toggleBtn = new Button("Enable/Disable");
        toggleBtn.setStyle("-fx-background-color: #f59e0b; -fx-text-fill: white; "
                + "-fx-background-radius: 8; -fx-font-weight: bold; -fx-padding: 10 20;");
        toggleBtn.setOnAction(e -> handleToggle());

        Button deleteBtn = new Button("Delete User");
        deleteBtn.setStyle("-fx-background-color: #dc2626; -fx-text-fill: white; "
                + "-fx-background-radius: 8; -fx-font-weight: bold; -fx-padding: 10 20;");
        deleteBtn.setOnAction(e -> handleDelete());

        messageLabel = new Label();
        messageLabel.setFont(Font.font("Segoe UI", 12));
        messageLabel.setWrapText(true);

        HBox fields = new HBox(12,
                UiHelper.fieldWithLabel("Username", usernameField),
                UiHelper.fieldWithLabel("Role", roleCombo));
        fields.setAlignment(Pos.BOTTOM_LEFT);

        HBox buttons = new HBox(10, addBtn, toggleBtn, deleteBtn);
        buttons.setAlignment(Pos.CENTER_LEFT);

        form.getChildren().addAll(formTitle, fields, buttons, messageLabel);
        return form;
    }

    private VBox buildTable() {
        VBox box = new VBox();
        table.setItems(data);
        table.getSelectionModel().setSelectionMode(SelectionMode.SINGLE);

        TableColumn<UserAccount, String> userCol = new TableColumn<>("Username");
        userCol.setCellValueFactory(new PropertyValueFactory<>("username"));
        userCol.setPrefWidth(200);

        TableColumn<UserAccount, UserRole> roleCol = new TableColumn<>("Role");
        roleCol.setCellValueFactory(new PropertyValueFactory<>("role"));
        roleCol.setPrefWidth(150);

        TableColumn<UserAccount, Boolean> statusCol = new TableColumn<>("Status");
        statusCol.setCellValueFactory(new PropertyValueFactory<>("enabled"));
        statusCol.setPrefWidth(120);
        statusCol.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(Boolean item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                    setStyle("");
                } else {
                    setText(item ? "Enabled" : "Disabled");
                    setStyle(item ? "-fx-text-fill: #16a34a; -fx-font-weight: bold;"
                            : "-fx-text-fill: #dc2626; -fx-font-weight: bold;");
                }
            }
        });

        table.getColumns().addAll(userCol, roleCol, statusCol);
        box.getChildren().add(table);
        return box;
    }

    private void refreshTable() {
        data.setAll(controller.getAccounts());
    }

    private void handleAdd() {
        String username = usernameField.getText();
        UserRole role = roleCombo.getValue();
        String error = controller.addAccount(username, role);
        if (error != null) {
            messageLabel.setText(error);
            messageLabel.setStyle("-fx-text-fill: #dc2626;");
            return;
        }
        messageLabel.setText("User added successfully.");
        messageLabel.setStyle("-fx-text-fill: #16a34a;");
        usernameField.clear();
        refreshTable();
    }

    private void handleToggle() {
        UserAccount selected = table.getSelectionModel().getSelectedItem();
        if (selected == null) {
            messageLabel.setText("Please select a user.");
            messageLabel.setStyle("-fx-text-fill: #dc2626;");
            return;
        }
        controller.updateAccount(selected.getUsername(), selected.getRole(), !selected.isEnabled());
        messageLabel.setText(selected.getUsername() + " is now " + (selected.isEnabled() ? "disabled" : "enabled"));
        messageLabel.setStyle("-fx-text-fill: #16a34a;");
        refreshTable();
    }

    private void handleDelete() {
        UserAccount selected = table.getSelectionModel().getSelectedItem();
        if (selected == null) {
            messageLabel.setText("Please select a user.");
            messageLabel.setStyle("-fx-text-fill: #dc2626;");
            return;
        }
        controller.deleteAccount(selected.getUsername());
        messageLabel.setText("User deleted.");
        messageLabel.setStyle("-fx-text-fill: #16a34a;");
        refreshTable();
    }
}
