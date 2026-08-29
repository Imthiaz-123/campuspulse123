package campuspulse.view;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.chart.CategoryAxis;
import javafx.scene.chart.LineChart;
import javafx.scene.chart.NumberAxis;
import javafx.scene.chart.XYChart;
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
import campuspulse.model.AnomalySeverity;
import campuspulse.model.Hostel;
import campuspulse.model.ReadingStatus;
import campuspulse.model.UtilityReading;
import campuspulse.model.UtilityType;
import campuspulse.model.UserRole;
import campuspulse.model.WaterAnomaly;
import campuspulse.controller.AlertController;
import campuspulse.controller.UtilityController;
import campuspulse.util.UiHelper;

/**
 * Water monitoring screen — water usage chart, water readings table, and
 * anomaly detection results.
 */
public class WaterMonitoringView {

    private final UtilityController utilityController;
    private final AlertController alertController;
    private final UserRole role;

    private final ComboBox<Hostel> chartHostelFilter = new ComboBox<>();
    private final ComboBox<String> timeRange = new ComboBox<>();
    private LineChart<String, Number> chart;
    private final TableView<UtilityReading> waterTable = new TableView<>();
    private final ObservableList<UtilityReading> waterData = FXCollections.observableArrayList();
    private final TableView<WaterAnomaly> anomalyTable = new TableView<>();
    private final ObservableList<WaterAnomaly> anomalyData = FXCollections.observableArrayList();
    private Label detectionMessage;

    public WaterMonitoringView(UtilityController utilityController, AlertController alertController, UserRole role) {
        this.utilityController = utilityController;
        this.alertController = alertController;
        this.role = role;
    }

    public VBox getContent() {
        VBox root = new VBox(16);
        root.setPadding(new Insets(24));
        root.setStyle("-fx-background-color: #f8fafc;");

        Label title = new Label("Water Usage Monitoring");
        title.setFont(Font.font("Segoe UI", FontWeight.BOLD, 22));
        title.setStyle("-fx-text-fill: #1e3a5f;");

        Label subtitle = new Label("Monitor water consumption, detect leaks and view anomalies");
        subtitle.setFont(Font.font("Segoe UI", 13));
        subtitle.setStyle("-fx-text-fill: #6b7280;");

        root.getChildren().addAll(title, subtitle);
        root.getChildren().add(buildChartSection());
        root.getChildren().add(buildWaterTableSection());
        root.getChildren().add(buildAnomalySection());

        refreshWaterTable();
        refreshAnomalyTable();
        updateChart();
        return root;
    }

    private VBox buildChartSection() {
        VBox section = new VBox(12);
        section.setPadding(new Insets(16));
        section.setStyle("-fx-background-color: white; -fx-background-radius: 10; "
                + "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.06), 8, 0, 0, 2);");

        Label chartTitle = new Label("Water Consumption Trend");
        chartTitle.setFont(Font.font("Segoe UI", FontWeight.BOLD, 15));
        chartTitle.setStyle("-fx-text-fill: #1e3a5f;");

        chartHostelFilter.getItems().add(null);
        chartHostelFilter.getItems().addAll(utilityController.getHostels());
        chartHostelFilter.setPromptText("All Hostels");
        chartHostelFilter.setPrefWidth(160);
        chartHostelFilter.setOnAction(e -> updateChart());

        timeRange.getItems().addAll("Daily", "Weekly", "Monthly");
        timeRange.setValue("Daily");
        timeRange.setPrefWidth(120);
        timeRange.setOnAction(e -> updateChart());

        HBox controls = new HBox(12,
                UiHelper.fieldWithLabel("Hostel", chartHostelFilter),
                UiHelper.fieldWithLabel("Time Range", timeRange));
        controls.setAlignment(Pos.CENTER_LEFT);

        CategoryAxis xAxis = new CategoryAxis();
        xAxis.setLabel("Date");
        NumberAxis yAxis = new NumberAxis();
        yAxis.setLabel("Consumption (L)");
        chart = new LineChart<>(xAxis, yAxis);
        chart.setPrefHeight(300);
        chart.setCreateSymbols(true);
        chart.setAnimated(false);

        section.getChildren().addAll(chartTitle, controls, chart);
        return section;
    }

    private VBox buildWaterTableSection() {
        VBox section = new VBox(8);
        section.setPadding(new Insets(16));
        section.setStyle("-fx-background-color: white; -fx-background-radius: 10; "
                + "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.06), 8, 0, 0, 2);");

        Label tableTitle = new Label("Water Readings");
        tableTitle.setFont(Font.font("Segoe UI", FontWeight.BOLD, 15));
        tableTitle.setStyle("-fx-text-fill: #1e3a5f;");

        waterTable.setItems(waterData);
        waterTable.getSelectionModel().setSelectionMode(SelectionMode.SINGLE);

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

        waterTable.getColumns().addAll(hostelCol, dateCol, prevCol, currCol, consCol, unitCol, statusCol);
        section.getChildren().add(tableTitle);
        section.getChildren().add(waterTable);
        return section;
    }

    private VBox buildAnomalySection() {
        VBox section = new VBox(8);
        section.setPadding(new Insets(16));
        section.setStyle("-fx-background-color: white; -fx-background-radius: 10; "
                + "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.06), 8, 0, 0, 2);");

        Label anomalyTitle = new Label("Water Anomaly Detection");
        anomalyTitle.setFont(Font.font("Segoe UI", FontWeight.BOLD, 15));
        anomalyTitle.setStyle("-fx-text-fill: #1e3a5f;");

        HBox actionBar = new HBox(10);
        actionBar.setAlignment(Pos.CENTER_LEFT);

        if (role != UserRole.STUDENT) {
            Button detectBtn = new Button("Run Anomaly Detection");
            detectBtn.setStyle("-fx-background-color: #2563eb; -fx-text-fill: white; "
                    + "-fx-background-radius: 8; -fx-font-weight: bold; -fx-padding: 10 20;");
            detectBtn.setOnAction(e -> {
                List<WaterAnomaly> detected = alertController.runDetection();
                refreshAnomalyTable();
                detectionMessage.setText("Detected " + detected.size() + " new anomalies.");
                detectionMessage.setStyle("-fx-text-fill: #16a34a;");
            });
            actionBar.getChildren().add(detectBtn);
        }

        detectionMessage = new Label();
        detectionMessage.setFont(Font.font("Segoe UI", 12));
        actionBar.getChildren().add(detectionMessage);

        anomalyTable.setItems(anomalyData);

        TableColumn<WaterAnomaly, String> hostelCol = new TableColumn<>("Hostel");
        hostelCol.setCellValueFactory(new PropertyValueFactory<>("hostelName"));
        hostelCol.setPrefWidth(150);

        TableColumn<WaterAnomaly, LocalDate> dateCol = new TableColumn<>("Date");
        dateCol.setCellValueFactory(new PropertyValueFactory<>("date"));
        dateCol.setPrefWidth(120);

        TableColumn<WaterAnomaly, Double> actualCol = new TableColumn<>("Actual Usage");
        actualCol.setCellValueFactory(new PropertyValueFactory<>("actualUsage"));
        actualCol.setPrefWidth(110);

        TableColumn<WaterAnomaly, Double> expectedCol = new TableColumn<>("Expected Usage");
        expectedCol.setCellValueFactory(new PropertyValueFactory<>("expectedUsage"));
        expectedCol.setPrefWidth(120);

        TableColumn<WaterAnomaly, Double> diffCol = new TableColumn<>("Difference");
        diffCol.setCellValueFactory(new PropertyValueFactory<>("difference"));
        diffCol.setPrefWidth(100);

        TableColumn<WaterAnomaly, AnomalySeverity> sevCol = new TableColumn<>("Severity");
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

        TableColumn<WaterAnomaly, String> statusCol = new TableColumn<>("Status");
        statusCol.setCellValueFactory(new PropertyValueFactory<>("status"));
        statusCol.setPrefWidth(120);

        anomalyTable.getColumns().addAll(hostelCol, dateCol, actualCol, expectedCol, diffCol, sevCol, statusCol);

        section.getChildren().addAll(anomalyTitle, actionBar, anomalyTable);
        return section;
    }

    private void refreshWaterTable() {
        waterData.setAll(utilityController.getReadingsByType(UtilityType.WATER));
    }

    private void refreshAnomalyTable() {
        anomalyData.setAll(alertController.getAnomalies());
    }

    private void updateChart() {
        chart.getData().clear();
        Hostel selected = chartHostelFilter.getValue();
        List<UtilityReading> waterReadings = utilityController.getReadingsByType(UtilityType.WATER);

        if (selected != null) {
            waterReadings = waterReadings.stream()
                    .filter(r -> r.getHostelId() == selected.getId())
                    .collect(Collectors.toList());
        }

        Map<String, List<UtilityReading>> byHostel = waterReadings.stream()
                .collect(Collectors.groupingBy(UtilityReading::getHostelName));

        for (Map.Entry<String, List<UtilityReading>> entry : byHostel.entrySet()) {
            XYChart.Series<String, Number> series = new XYChart.Series<>();
            series.setName(entry.getKey());
            for (UtilityReading r : entry.getValue()) {
                series.getData().add(new XYChart.Data<>(r.getDate().toString(), r.getConsumption()));
            }
            chart.getData().add(series);
        }
    }
}
