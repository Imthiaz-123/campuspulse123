package campuspulse.view;

import java.time.LocalDateTime;
import java.util.List;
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
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import campuspulse.model.Alert;
import campuspulse.model.AlertStatus;
import campuspulse.model.AlertType;
import campuspulse.model.AnomalySeverity;
import campuspulse.model.UserRole;
import campuspulse.controller.AlertController;

/**
 * Alerts screen — view and manage alerts. Admin/Staff can acknowledge,
 * resolve, and delete alerts. Students can only view.
 */
public class AlertsView {

    private final AlertController controller;
    private final UserRole role;
    private final TableView<Alert> table = new TableView<>();
    private final ObservableList<Alert> data = FXCollections.observableArrayList();
    private Label messageLabel;

    public AlertsView(AlertController controller, UserRole role) {
        this.controller = controller;
        this.role = role;
    }

    public VBox getContent() {
        VBox root = new VBox(16);
        root.setPadding(new Insets(24));
        root.setStyle("-fx-background-color: #f8fafc;");

        Label title = new Label("Alerts Management");
        title.setFont(Font.font("Segoe UI", FontWeight.BOLD, 22));
        title.setStyle("-fx-text-fill: #1e3a5f;");

        Label subtitle = new Label("Monitor and manage system alerts");
        subtitle.setFont(Font.font("Segoe UI", 13));
        subtitle.setStyle("-fx-text-fill: #6b7280;");

        root.getChildren().addAll(title, subtitle);

        if (role != UserRole.STUDENT) {
            root.getChildren().add(buildActionBar());
        }

        root.getChildren().add(buildTable());
        refreshTable();
        return root;
    }

    private HBox buildActionBar() {
        HBox bar = new HBox(10);
        bar.setAlignment(Pos.CENTER_LEFT);
        bar.setPadding(new Insets(12, 16, 12, 16));
        bar.setStyle("-fx-background-color: white; -fx-background-radius: 10; "
                + "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.06), 8, 0, 0, 2);");

        Button ackBtn = new Button("Acknowledge");
        ackBtn.setStyle("-fx-background-color: #f59e0b; -fx-text-fill: white; "
                + "-fx-background-radius: 8; -fx-font-weight: bold; -fx-padding: 10 20;");
        ackBtn.setOnAction(e -> updateSelected(AlertStatus.ACKNOWLEDGED));

        Button resolveBtn = new Button("Resolve");
        resolveBtn.setStyle("-fx-background-color: #16a34a; -fx-text-fill: white; "
                + "-fx-background-radius: 8; -fx-font-weight: bold; -fx-padding: 10 20;");
        resolveBtn.setOnAction(e -> updateSelected(AlertStatus.RESOLVED));

        Button deleteBtn = new Button("Delete");
        deleteBtn.setStyle("-fx-background-color: #dc2626; -fx-text-fill: white; "
                + "-fx-background-radius: 8; -fx-font-weight: bold; -fx-padding: 10 20;");
        deleteBtn.setOnAction(e -> deleteSelected());

        messageLabel = new Label();
        messageLabel.setFont(Font.font("Segoe UI", 12));

        bar.getChildren().addAll(ackBtn, resolveBtn, deleteBtn, messageLabel);
        return bar;
    }

    private VBox buildTable() {
        VBox box = new VBox();
        table.setItems(data);
        table.getSelectionModel().setSelectionMode(SelectionMode.SINGLE);

        TableColumn<Alert, Integer> idCol = new TableColumn<>("ID");
        idCol.setCellValueFactory(new PropertyValueFactory<>("id"));
        idCol.setPrefWidth(60);

        TableColumn<Alert, String> hostelCol = new TableColumn<>("Hostel");
        hostelCol.setCellValueFactory(new PropertyValueFactory<>("hostelName"));
        hostelCol.setPrefWidth(140);

        TableColumn<Alert, AlertType> typeCol = new TableColumn<>("Type");
        typeCol.setCellValueFactory(new PropertyValueFactory<>("type"));
        typeCol.setPrefWidth(180);

        TableColumn<Alert, String> descCol = new TableColumn<>("Description");
        descCol.setCellValueFactory(new PropertyValueFactory<>("description"));
        descCol.setPrefWidth(300);

        TableColumn<Alert, AnomalySeverity> sevCol = new TableColumn<>("Severity");
        sevCol.setCellValueFactory(new PropertyValueFactory<>("severity"));
        sevCol.setPrefWidth(100);
        sevCol.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(AnomalySeverity item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                    setStyle("");
                } else {
                    setText(item.toString());
                    setStyle(switch (item) {
                        case CRITICAL -> "-fx-text-fill: #dc2626; -fx-font-weight: bold;";
                        case HIGH -> "-fx-text-fill: #ea580c; -fx-font-weight: bold;";
                        case MEDIUM -> "-fx-text-fill: #f59e0b; -fx-font-weight: bold;";
                        case LOW -> "-fx-text-fill: #6b7280; -fx-font-weight: bold;";
                    });
                }
            }
        });

        TableColumn<Alert, LocalDateTime> dateCol = new TableColumn<>("Date/Time");
        dateCol.setCellValueFactory(new PropertyValueFactory<>("dateTime"));
        dateCol.setPrefWidth(150);

        TableColumn<Alert, AlertStatus> statusCol = new TableColumn<>("Status");
        statusCol.setCellValueFactory(new PropertyValueFactory<>("status"));
        statusCol.setPrefWidth(120);
        statusCol.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(AlertStatus item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                    setStyle("");
                } else {
                    setText(item.toString());
                    setStyle(switch (item) {
                        case ACTIVE -> "-fx-text-fill: #dc2626; -fx-font-weight: bold;";
                        case ACKNOWLEDGED -> "-fx-text-fill: #f59e0b; -fx-font-weight: bold;";
                        case RESOLVED -> "-fx-text-fill: #16a34a; -fx-font-weight: bold;";
                    });
                }
            }
        });

        table.getColumns().addAll(idCol, hostelCol, typeCol, descCol, sevCol, dateCol, statusCol);
        box.getChildren().add(table);
        return box;
    }

    private void refreshTable() {
        data.setAll(controller.getAlerts());
    }

    private void updateSelected(AlertStatus status) {
        Alert selected = table.getSelectionModel().getSelectedItem();
        if (selected == null) {
            messageLabel.setText("Please select an alert.");
            messageLabel.setStyle("-fx-text-fill: #dc2626;");
            return;
        }
        controller.updateAlertStatus(selected.getId(), status);
        messageLabel.setText("Alert marked as " + status + ".");
        messageLabel.setStyle("-fx-text-fill: #16a34a;");
        refreshTable();
    }

    private void deleteSelected() {
        Alert selected = table.getSelectionModel().getSelectedItem();
        if (selected == null) {
            messageLabel.setText("Please select an alert.");
            messageLabel.setStyle("-fx-text-fill: #dc2626;");
            return;
        }
        controller.deleteAlert(selected.getId());
        messageLabel.setText("Alert deleted.");
        messageLabel.setStyle("-fx-text-fill: #16a34a;");
        refreshTable();
    }
}
