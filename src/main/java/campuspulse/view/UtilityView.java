package campuspulse.view;

import java.time.LocalDate;
import java.util.List;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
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
import campuspulse.model.Hostel;
import campuspulse.model.ReadingStatus;
import campuspulse.model.UtilityReading;
import campuspulse.model.UtilityType;
import campuspulse.model.UserRole;
import campuspulse.controller.UtilityController;
import campuspulse.util.UiHelper;
import campuspulse.util.ValidationUtil;

/**
 * Utility monitoring screen — electricity readings table with CRUD for
 * admin/staff and read-only access for students.
 */
public class UtilityView {

    private final UtilityController controller;
    private final UserRole role;
    private final TableView<UtilityReading> table = new TableView<>();
    private final ObservableList<UtilityReading> tableData = FXCollections.observableArrayList();

    private ComboBox<Hostel> hostelCombo;
    private DatePicker datePicker;
    private TextField prevField;
    private TextField currField;
    private Label messageLabel;

    private final ComboBox<Hostel> filterHostel = new ComboBox<>();
    private final ComboBox<ReadingStatus> filterStatus = new ComboBox<>();

    public UtilityView(UtilityController controller, UserRole role) {
        this.controller = controller;
        this.role = role;
    }

    public VBox getContent() {
        VBox root = new VBox(16);
        root.setPadding(new Insets(24));
        root.setStyle("-fx-background-color: #f8fafc;");

        Label title = new Label("Electricity Usage Monitoring");
        title.setFont(Font.font("Segoe UI", FontWeight.BOLD, 22));
        title.setStyle("-fx-text-fill: #1e3a5f;");

        Label subtitle = new Label("Track and manage electricity consumption across all hostels");
        subtitle.setFont(Font.font("Segoe UI", 13));
        subtitle.setStyle("-fx-text-fill: #6b7280;");

        root.getChildren().addAll(title, subtitle);

        if (role != UserRole.STUDENT) {
            root.getChildren().add(buildForm());
        }

        root.getChildren().add(buildFilters());
        root.getChildren().add(buildTable());

        refreshTable();
        return root;
    }

    private VBox buildForm() {
        VBox form = new VBox(12);
        form.setPadding(new Insets(16));
        form.setStyle("-fx-background-color: white; -fx-background-radius: 10; "
                + "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.06), 8, 0, 0, 2);");

        Label formTitle = new Label("Add New Electricity Reading");
        formTitle.setFont(Font.font("Segoe UI", FontWeight.BOLD, 15));
        formTitle.setStyle("-fx-text-fill: #1e3a5f;");

        hostelCombo = new ComboBox<>();
        hostelCombo.getItems().addAll(controller.getHostels());
        hostelCombo.setPrefWidth(200);
        hostelCombo.setPromptText("Select Hostel");

        datePicker = new DatePicker(LocalDate.now());
        datePicker.setPrefWidth(200);

        prevField = UiHelper.textField("Previous reading (kWh)");
        prevField.setPrefWidth(200);
        currField = UiHelper.textField("Current reading (kWh)");
        currField.setPrefWidth(200);

        Button addBtn = new Button("Add Reading");
        addBtn.setStyle("-fx-background-color: #2563eb; -fx-text-fill: white; "
                + "-fx-background-radius: 8; -fx-font-weight: bold; -fx-padding: 10 20;");
        addBtn.setOnAction(e -> handleAdd());

        Button deleteBtn = new Button("Delete Selected");
        deleteBtn.setStyle("-fx-background-color: #dc2626; -fx-text-fill: white; "
                + "-fx-background-radius: 8; -fx-font-weight: bold; -fx-padding: 10 20;");
        deleteBtn.setOnAction(e -> handleDelete());

        messageLabel = new Label();
        messageLabel.setFont(Font.font("Segoe UI", 12));
        messageLabel.setStyle("-fx-text-fill: #dc2626;");
        messageLabel.setWrapText(true);

        HBox fields = new HBox(12,
                UiHelper.fieldWithLabel("Hostel", hostelCombo),
                UiHelper.fieldWithLabel("Date", datePicker),
                UiHelper.fieldWithLabel("Previous Reading", prevField),
                UiHelper.fieldWithLabel("Current Reading", currField));
        fields.setAlignment(Pos.BOTTOM_LEFT);

        HBox buttons = new HBox(10, addBtn, deleteBtn);
        buttons.setAlignment(Pos.CENTER_LEFT);

        form.getChildren().addAll(formTitle, fields, buttons, messageLabel);
        return form;
    }

    private HBox buildFilters() {
        HBox filterBar = new HBox(12);
        filterBar.setAlignment(Pos.CENTER_LEFT);
        filterBar.setPadding(new Insets(12, 16, 12, 16));
        filterBar.setStyle("-fx-background-color: white; -fx-background-radius: 10; "
                + "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.06), 8, 0, 0, 2);");

        filterHostel.getItems().add(null);
        // We'll use a placeholder for "All"
        filterHostel.getItems().addAll(controller.getHostels());
        filterHostel.setPromptText("All Hostels");
        filterHostel.setPrefWidth(160);

        filterStatus.getItems().add(null);
        filterStatus.getItems().addAll(ReadingStatus.values());
        filterStatus.setPromptText("All Statuses");
        filterStatus.setPrefWidth(160);

        Button applyBtn = new Button("Apply Filters");
        applyBtn.setStyle("-fx-background-color: #1e3a5f; -fx-text-fill: white; "
                + "-fx-background-radius: 8; -fx-padding: 8 16;");
        applyBtn.setOnAction(e -> refreshTable());

        Button clearBtn = new Button("Clear");
        clearBtn.setStyle("-fx-background-color: #e5e7eb; -fx-text-fill: #374151; "
                + "-fx-background-radius: 8; -fx-padding: 8 16;");
        clearBtn.setOnAction(e -> {
            filterHostel.setValue(null);
            filterStatus.setValue(null);
            refreshTable();
        });

        filterBar.getChildren().addAll(
                UiHelper.fieldWithLabel("Filter by Hostel", filterHostel),
                UiHelper.fieldWithLabel("Filter by Status", filterStatus),
                applyBtn, clearBtn);
        return filterBar;
    }

    private VBox buildTable() {
        VBox box = new VBox(8);
        table.setItems(tableData);
        table.getSelectionModel().setSelectionMode(SelectionMode.SINGLE);
        table.setStyle("-fx-background-radius: 10;");

        TableColumn<UtilityReading, String> hostelCol = new TableColumn<>("Hostel");
        hostelCol.setCellValueFactory(new PropertyValueFactory<>("hostelName"));
        hostelCol.setPrefWidth(150);

        TableColumn<UtilityReading, LocalDate> dateCol = new TableColumn<>("Date");
        dateCol.setCellValueFactory(new PropertyValueFactory<>("date"));
        dateCol.setPrefWidth(120);

        TableColumn<UtilityReading, Double> prevCol = new TableColumn<>("Previous");
        prevCol.setCellValueFactory(new PropertyValueFactory<>("previousReading"));
        prevCol.setPrefWidth(100);

        TableColumn<UtilityReading, Double> currCol = new TableColumn<>("Current");
        currCol.setCellValueFactory(new PropertyValueFactory<>("currentReading"));
        currCol.setPrefWidth(100);

        TableColumn<UtilityReading, Double> consCol = new TableColumn<>("Consumption");
        consCol.setCellValueFactory(new PropertyValueFactory<>("consumption"));
        consCol.setPrefWidth(110);

        TableColumn<UtilityReading, String> unitCol = new TableColumn<>("Unit");
        unitCol.setCellValueFactory(new PropertyValueFactory<>("unit"));
        unitCol.setPrefWidth(70);

        TableColumn<UtilityReading, ReadingStatus> statusCol = new TableColumn<>("Status");
        statusCol.setCellValueFactory(new PropertyValueFactory<>("status"));
        statusCol.setPrefWidth(110);
        statusCol.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(ReadingStatus item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                    setStyle("");
                } else {
                    setText(item.toString());
                    setStyle(switch (item) {
                        case CRITICAL -> "-fx-text-fill: #dc2626; -fx-font-weight: bold;";
                        case WARNING -> "-fx-text-fill: #f59e0b; -fx-font-weight: bold;";
                        case NORMAL -> "-fx-text-fill: #16a34a; -fx-font-weight: bold;";
                    });
                }
            }
        });

        table.getColumns().addAll(hostelCol, dateCol, prevCol, currCol, consCol, unitCol, statusCol);
        box.getChildren().add(table);
        return box;
    }

    private void refreshTable() {
        Hostel selected = filterHostel.getValue();
        ReadingStatus status = filterStatus.getValue();
        Integer hostelId = selected == null ? null : selected.getId();
        List<UtilityReading> filtered = controller.filterReadings(hostelId, null, null,
                UtilityType.ELECTRICITY, status);
        tableData.setAll(filtered);
    }

    private void handleAdd() {
        Hostel hostel = hostelCombo.getValue();
        LocalDate date = datePicker.getValue();
        String prev = prevField.getText();
        String curr = currField.getText();

        String error = ValidationUtil.validateReading(prev, curr, date);
        if (error != null) {
            messageLabel.setText(error);
            messageLabel.setStyle("-fx-text-fill: #dc2626;");
            return;
        }
        if (hostel == null) {
            messageLabel.setText("Please select a hostel.");
            messageLabel.setStyle("-fx-text-fill: #dc2626;");
            return;
        }
        double p = Double.parseDouble(prev.trim());
        double c = Double.parseDouble(curr.trim());
        error = controller.addReading(hostel.getId(), UtilityType.ELECTRICITY, date, p, c);
        if (error != null) {
            messageLabel.setText(error);
            messageLabel.setStyle("-fx-text-fill: #dc2626;");
            return;
        }
        messageLabel.setText("Reading added successfully.");
        messageLabel.setStyle("-fx-text-fill: #16a34a;");
        prevField.clear();
        currField.clear();
        refreshTable();
    }

    private void handleDelete() {
        UtilityReading selected = table.getSelectionModel().getSelectedItem();
        if (selected == null) {
            messageLabel.setText("Please select a reading to delete.");
            messageLabel.setStyle("-fx-text-fill: #dc2626;");
            return;
        }
        controller.deleteReading(selected.getId());
        messageLabel.setText("Reading deleted.");
        messageLabel.setStyle("-fx-text-fill: #16a34a;");
        refreshTable();
    }
}
