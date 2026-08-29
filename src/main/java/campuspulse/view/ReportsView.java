package campuspulse.view;

import java.io.IOException;
import java.time.LocalDate;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import campuspulse.model.Hostel;
import campuspulse.model.Report;
import campuspulse.model.ReportType;
import campuspulse.model.UserRole;
import campuspulse.controller.ReportController;
import campuspulse.controller.UtilityController;
import campuspulse.util.UiHelper;

/**
 * Reports screen — generate, preview, and export CSV reports.
 */
public class ReportsView {

    private final ReportController controller;
    private final UtilityController utilityController;
    private final UserRole role;

    private ComboBox<ReportType> reportTypeCombo;
    private ComboBox<String> hostelCombo;
    private DatePicker fromDate;
    private DatePicker toDate;
    private TextArea previewArea;
    private Label messageLabel;

    public ReportsView(ReportController controller, UtilityController utilityController, UserRole role) {
        this.controller = controller;
        this.utilityController = utilityController;
        this.role = role;
    }

    public VBox getContent() {
        VBox root = new VBox(16);
        root.setPadding(new Insets(24));
        root.setStyle("-fx-background-color: #f8fafc;");

        Label title = new Label("Report Generation");
        title.setFont(Font.font("Segoe UI", FontWeight.BOLD, 22));
        title.setStyle("-fx-text-fill: #1e3a5f;");

        Label subtitle = new Label("Generate and export utility, anomaly, alert and efficiency reports");
        subtitle.setFont(Font.font("Segoe UI", 13));
        subtitle.setStyle("-fx-text-fill: #6b7280;");

        root.getChildren().addAll(title, subtitle);
        root.getChildren().add(buildForm());
        root.getChildren().add(buildPreview());
        return root;
    }

    private VBox buildForm() {
        VBox form = new VBox(14);
        form.setPadding(new Insets(16));
        form.setStyle("-fx-background-color: white; -fx-background-radius: 10; "
                + "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.06), 8, 0, 0, 2);");

        Label formTitle = new Label("Report Options");
        formTitle.setFont(Font.font("Segoe UI", FontWeight.BOLD, 15));
        formTitle.setStyle("-fx-text-fill: #1e3a5f;");

        reportTypeCombo = new ComboBox<>();
        reportTypeCombo.getItems().addAll(ReportType.values());
        reportTypeCombo.setValue(ReportType.UTILITY_USAGE);
        reportTypeCombo.setPrefWidth(240);

        hostelCombo = new ComboBox<>();
        hostelCombo.getItems().add("All");
        for (Hostel h : utilityController.getHostels()) {
            hostelCombo.getItems().add(h.getName());
        }
        hostelCombo.setValue("All");
        hostelCombo.setPrefWidth(200);

        fromDate = new DatePicker();
        fromDate.setPrefWidth(160);
        toDate = new DatePicker();
        toDate.setPrefWidth(160);

        Button previewBtn = new Button("Preview");
        previewBtn.setStyle("-fx-background-color: #1e3a5f; -fx-text-fill: white; "
                + "-fx-background-radius: 8; -fx-font-weight: bold; -fx-padding: 10 20;");
        previewBtn.setOnAction(e -> handlePreview());

        Button generateBtn = new Button("Generate & Save");
        generateBtn.setStyle("-fx-background-color: #2563eb; -fx-text-fill: white; "
                + "-fx-background-radius: 8; -fx-font-weight: bold; -fx-padding: 10 20;");
        generateBtn.setOnAction(e -> handleGenerate());

        messageLabel = new Label();
        messageLabel.setFont(Font.font("Segoe UI", 12));
        messageLabel.setWrapText(true);

        HBox fields = new HBox(12,
                UiHelper.fieldWithLabel("Report Type", reportTypeCombo),
                UiHelper.fieldWithLabel("Hostel", hostelCombo),
                UiHelper.fieldWithLabel("From Date", fromDate),
                UiHelper.fieldWithLabel("To Date", toDate));
        fields.setAlignment(Pos.BOTTOM_LEFT);

        HBox buttons = new HBox(10, previewBtn, generateBtn);
        buttons.setAlignment(Pos.CENTER_LEFT);

        form.getChildren().addAll(formTitle, fields, buttons, messageLabel);
        return form;
    }

    private VBox buildPreview() {
        VBox box = new VBox(8);
        box.setPadding(new Insets(16));
        box.setStyle("-fx-background-color: white; -fx-background-radius: 10; "
                + "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.06), 8, 0, 0, 2);");

        Label previewTitle = new Label("Report Preview");
        previewTitle.setFont(Font.font("Segoe UI", FontWeight.BOLD, 15));
        previewTitle.setStyle("-fx-text-fill: #1e3a5f;");

        previewArea = new TextArea();
        previewArea.setPrefHeight(280);
        previewArea.setEditable(false);
        previewArea.setStyle("-fx-font-family: 'Consolas', monospace; -fx-font-size: 12; "
                + "-fx-background-radius: 8; -fx-border-color: #e5e7eb; -fx-border-radius: 8;");
        previewArea.setPromptText("Click 'Preview' to see the report content here.");

        box.getChildren().addAll(previewTitle, previewArea);
        return box;
    }

    private void handlePreview() {
        ReportType type = reportTypeCombo.getValue();
        if (type == null) {
            messageLabel.setText("Please select a report type.");
            messageLabel.setStyle("-fx-text-fill: #dc2626;");
            return;
        }
        LocalDate from = fromDate.getValue();
        LocalDate to = toDate.getValue();
        String hostel = hostelCombo.getValue();
        Report report = controller.generateReport(type, from, to, hostel);
        previewArea.setText(report.getContent());
        messageLabel.setText("Report preview generated.");
        messageLabel.setStyle("-fx-text-fill: #16a34a;");
    }

    private void handleGenerate() {
        ReportType type = reportTypeCombo.getValue();
        if (type == null) {
            messageLabel.setText("Please select a report type.");
            messageLabel.setStyle("-fx-text-fill: #dc2626;");
            return;
        }
        LocalDate from = fromDate.getValue();
        LocalDate to = toDate.getValue();
        String hostel = hostelCombo.getValue();
        Report report = controller.generateReport(type, from, to, hostel);
        previewArea.setText(report.getContent());
        try {
            String path = controller.saveReport(report);
            messageLabel.setText("Report saved to: " + path);
            messageLabel.setStyle("-fx-text-fill: #16a34a;");
        } catch (IOException e) {
            messageLabel.setText("Failed to save report: " + e.getMessage());
            messageLabel.setStyle("-fx-text-fill: #dc2626;");
        }
    }
}
