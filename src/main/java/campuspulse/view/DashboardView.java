package campuspulse.view;

import java.util.Map;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.chart.BarChart;
import javafx.scene.chart.CategoryAxis;
import javafx.scene.chart.LineChart;
import javafx.scene.chart.NumberAxis;
import javafx.scene.chart.XYChart;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Stage;
import campuspulse.model.Hostel;
import campuspulse.model.User;
import campuspulse.model.UserRole;
import campuspulse.controller.AlertController;
import campuspulse.controller.DashboardController;
import campuspulse.controller.RankingController;
import campuspulse.controller.ReportController;
import campuspulse.controller.UtilityController;
import campuspulse.service.DataService;
import campuspulse.service.RankingService;
import campuspulse.util.UiHelper;

/**
 * Main dashboard shell with a left sidebar, top header, and a central content
 * area that swaps between feature screens.
 */
public class DashboardView {

    private final User user;
    private final DataService dataService = new DataService();
    private final DashboardController dashboardController;
    private final UtilityController utilityController;
    private final AlertController alertController;
    private final RankingController rankingController;
    private final ReportController reportController;

    private BorderPane root;
    private VBox contentArea;
    private Button activeNavButton;

    public DashboardView(User user) {
        this.user = user;
        this.dashboardController = new DashboardController(dataService);
        this.utilityController = new UtilityController(dataService);
        this.alertController = new AlertController(dataService);
        this.rankingController = new RankingController(dataService);
        this.reportController = new ReportController(dataService, new RankingService(dataService));
    }

    public void show(Stage stage) {
        root = new BorderPane();
        root.setStyle("-fx-background-color: #f8fafc;");

        root.setLeft(buildSidebar(stage));
        root.setTop(buildHeader());
        contentArea = new VBox();
        contentArea.setStyle("-fx-background-color: #f8fafc;");
        root.setCenter(contentArea);

        showDashboard();

        Scene scene = new Scene(root, 1100, 700);
        scene.getStylesheets().add(getClass().getResource("/campuspulse/app.css").toExternalForm());
        stage.setTitle("CampusPulse — " + user.getRole() + " Dashboard");
        stage.setScene(scene);
        stage.show();
    }

    private VBox buildSidebar(Stage stage) {
        VBox sidebar = new VBox(4);
        sidebar.setPrefWidth(230);
        sidebar.setPadding(new Insets(16, 10, 16, 10));
        sidebar.setStyle("-fx-background-color: #1e3a5f;");

        Label logo = new Label("CampusPulse");
        logo.setFont(Font.font("Segoe UI", FontWeight.BOLD, 18));
        logo.setStyle("-fx-text-fill: white;");
        logo.setPadding(new Insets(0, 0, 20, 8));

        sidebar.getChildren().add(logo);

        addNavButton(sidebar, "Dashboard", e -> showDashboard());
        addNavButton(sidebar, "Utility Monitoring", e -> showUtilityMonitoring());
        addNavButton(sidebar, "Water Monitoring", e -> showWaterMonitoring());
        addNavButton(sidebar, "Alerts", e -> showAlerts());
        addNavButton(sidebar, "Hostel Ranking", e -> showRanking());
        addNavButton(sidebar, "Reports", e -> showReports());

        if (user.getRole() == UserRole.ADMIN) {
            Label adminSection = new Label("ADMINISTRATION");
            adminSection.setFont(Font.font("Segoe UI", FontWeight.BOLD, 11));
            adminSection.setStyle("-fx-text-fill: #94a3b8;");
            adminSection.setPadding(new Insets(20, 0, 6, 8));
            sidebar.getChildren().add(adminSection);
            addNavButton(sidebar, "User Management", e -> showUserManagement());
            addNavButton(sidebar, "Hostel Management", e -> showHostelManagement());
        }

        VBox spacer = new VBox();
        VBox.setVgrow(spacer, Priority.ALWAYS);
        sidebar.getChildren().add(spacer);

        Button logoutBtn = new Button("Logout");
        logoutBtn.setMaxWidth(Double.MAX_VALUE);
        logoutBtn.setStyle("-fx-background-color: transparent; -fx-text-fill: #fca5a5; "
                + "-fx-font-weight: bold; -fx-alignment: CENTER_LEFT; -fx-padding: 10 12; "
                + "-fx-background-radius: 8;");
        logoutBtn.setOnMouseEntered(e -> logoutBtn.setStyle("-fx-background-color: #dc2626; -fx-text-fill: white; "
                + "-fx-font-weight: bold; -fx-alignment: CENTER_LEFT; -fx-padding: 10 12; "
                + "-fx-background-radius: 8;"));
        logoutBtn.setOnMouseExited(e -> logoutBtn.setStyle("-fx-background-color: transparent; -fx-text-fill: #fca5a5; "
                + "-fx-font-weight: bold; -fx-alignment: CENTER_LEFT; -fx-padding: 10 12; "
                + "-fx-background-radius: 8;"));
        logoutBtn.setOnAction(e -> {
            LoginView loginView = new LoginView();
            loginView.show(stage);
        });
        sidebar.getChildren().add(logoutBtn);

        return sidebar;
    }

    private void addNavButton(VBox sidebar, String text, javafx.event.EventHandler<javafx.event.ActionEvent> handler) {
        Button btn = new Button(text);
        btn.setMaxWidth(Double.MAX_VALUE);
        btn.setStyle("-fx-background-color: transparent; -fx-text-fill: #cbd5e1; "
                + "-fx-font-weight: normal; -fx-alignment: CENTER_LEFT; -fx-padding: 10 12; "
                + "-fx-background-radius: 8;");
        btn.setOnAction(e -> {
            handler.handle(e);
            highlightNav(btn);
        });
        btn.setOnMouseEntered(e -> {
            if (activeNavButton != btn) {
                btn.setStyle("-fx-background-color: #2d4a73; -fx-text-fill: white; "
                        + "-fx-alignment: CENTER_LEFT; -fx-padding: 10 12; -fx-background-radius: 8;");
            }
        });
        btn.setOnMouseExited(e -> {
            if (activeNavButton != btn) {
                btn.setStyle("-fx-background-color: transparent; -fx-text-fill: #cbd5e1; "
                        + "-fx-alignment: CENTER_LEFT; -fx-padding: 10 12; -fx-background-radius: 8;");
            }
        });
        sidebar.getChildren().add(btn);
    }

    private void highlightNav(Button btn) {
        if (activeNavButton != null) {
            activeNavButton.setStyle("-fx-background-color: transparent; -fx-text-fill: #cbd5e1; "
                    + "-fx-alignment: CENTER_LEFT; -fx-padding: 10 12; -fx-background-radius: 8;");
        }
        activeNavButton = btn;
        btn.setStyle("-fx-background-color: #2563eb; -fx-text-fill: white; "
                + "-fx-font-weight: bold; -fx-alignment: CENTER_LEFT; -fx-padding: 10 12; "
                + "-fx-background-radius: 8;");
    }

    private HBox buildHeader() {
        HBox header = new HBox();
        header.setPadding(new Insets(14, 28, 14, 28));
        header.setAlignment(Pos.CENTER_LEFT);
        header.setStyle("-fx-background-color: white; -fx-border-color: #e5e7eb; -fx-border-width: 0 0 1 0;");

        Label pageTitle = new Label("Dashboard");
        pageTitle.setFont(Font.font("Segoe UI", FontWeight.BOLD, 18));
        pageTitle.setStyle("-fx-text-fill: #1e3a5f;");

        HBox spacer = new HBox();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Label userLabel = new Label(user.getRole() + " • " + user.getUsername());
        userLabel.setFont(Font.font("Segoe UI", 13));
        userLabel.setStyle("-fx-text-fill: #6b7280;");

        header.getChildren().addAll(pageTitle, spacer, userLabel);
        return header;
    }

    private void setContent(javafx.scene.Node node) {
        contentArea.getChildren().setAll(node);
        VBox.setVgrow(node, Priority.ALWAYS);
    }

    private void showDashboard() {
        setContent(buildDashboardContent());
    }

    private VBox buildDashboardContent() {
        VBox root = new VBox(20);
        root.setPadding(new Insets(24));
        root.setStyle("-fx-background-color: #f8fafc;");

        Label welcome = new Label("Welcome, " + user.getUsername() + "!");
        welcome.setFont(Font.font("Segoe UI", FontWeight.BOLD, 24));
        welcome.setStyle("-fx-text-fill: #1e3a5f;");

        Label roleLine = new Label(roleDescription(user.getRole()));
        roleLine.setFont(Font.font("Segoe UI", 14));
        roleLine.setStyle("-fx-text-fill: #6b7280;");
        roleLine.setWrapText(true);
        roleLine.setMaxWidth(700);

        root.getChildren().addAll(welcome, roleLine);

        Map<String, String> stats = dashboardController.getStats();
        HBox cardsRow = new HBox(16);
        cardsRow.setAlignment(Pos.CENTER_LEFT);

        cardsRow.getChildren().add(buildStatCard("Total Electricity", stats.get("electricity"), "#f59e0b"));
        cardsRow.getChildren().add(buildStatCard("Total Water", stats.get("water"), "#0ea5e9"));
        cardsRow.getChildren().add(buildStatCard("Active Alerts", stats.get("alerts"), "#dc2626"));
        cardsRow.getChildren().add(buildStatCard("Water Anomalies", stats.get("anomalies"), "#ea580c"));

        HBox cardsRow2 = new HBox(16);
        cardsRow2.setAlignment(Pos.CENTER_LEFT);
        cardsRow2.setPadding(new Insets(0, 0, 0, 0));

        cardsRow2.getChildren().add(buildStatCard("Total Hostels", stats.get("hostels"), "#1e3a5f"));
        cardsRow2.getChildren().add(buildStatCard("Avg Efficiency", stats.get("efficiency"), "#16a34a"));
        cardsRow2.getChildren().add(buildStatCard("Best Hostel", stats.get("bestHostel"), "#7c3aed"));

        root.getChildren().addAll(cardsRow, cardsRow2);
        root.getChildren().add(buildDashboardChart());

        // Admin-only utility cost overview chart
        if (user.getRole() == UserRole.ADMIN) {
            root.getChildren().add(buildAdminCostChart());
        }

        return root;
    }

    private VBox buildStatCard(String label, String value, String color) {
        VBox card = new VBox(6);
        card.setPrefWidth(200);
        card.setPrefHeight(100);
        card.setPadding(new Insets(16));
        card.setStyle("-fx-background-color: white; -fx-background-radius: 12; "
                + "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.06), 8, 0, 0, 2);");

        Label titleLabel = new Label(label);
        titleLabel.setFont(Font.font("Segoe UI", 12));
        titleLabel.setStyle("-fx-text-fill: #6b7280;");

        Label valueLabel = new Label(value);
        valueLabel.setFont(Font.font("Segoe UI", FontWeight.BOLD, 20));
        valueLabel.setStyle("-fx-text-fill: " + color + ";");

        card.getChildren().addAll(titleLabel, valueLabel);
        return card;
    }

    private VBox buildDashboardChart() {
        VBox section = new VBox(12);
        section.setPadding(new Insets(16));
        section.setStyle("-fx-background-color: white; -fx-background-radius: 10; "
                + "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.06), 8, 0, 0, 2);");

        Label chartTitle = new Label("Utility Consumption Overview");
        chartTitle.setFont(Font.font("Segoe UI", FontWeight.BOLD, 15));
        chartTitle.setStyle("-fx-text-fill: #1e3a5f;");

        CategoryAxis xAxis = new CategoryAxis();
        xAxis.setLabel("Date");
        NumberAxis yAxis = new NumberAxis();
        yAxis.setLabel("Consumption");
        LineChart<String, Number> chart = new LineChart<>(xAxis, yAxis);
        chart.setPrefHeight(280);
        chart.setAnimated(false);
        chart.setCreateSymbols(true);

        XYChart.Series<String, Number> elecSeries = new XYChart.Series<>();
        elecSeries.setName("Electricity (kWh)");
        XYChart.Series<String, Number> waterSeries = new XYChart.Series<>();
        waterSeries.setName("Water (L)");

        for (campuspulse.model.UtilityReading r : utilityController.getReadingsByType(
                campuspulse.model.UtilityType.ELECTRICITY)) {
            elecSeries.getData().add(new XYChart.Data<>(r.getDate().toString(), r.getConsumption()));
        }
        for (campuspulse.model.UtilityReading r : utilityController.getReadingsByType(
                campuspulse.model.UtilityType.WATER)) {
            waterSeries.getData().add(new XYChart.Data<>(r.getDate().toString(), r.getConsumption()));
        }

        chart.getData().addAll(elecSeries, waterSeries);

        section.getChildren().addAll(chartTitle, chart);
        return section;
    }

    /**
     * Admin-only utility cost overview: bar chart showing estimated electricity
     * cost, water cost and total cost in rupees.
     */
    private VBox buildAdminCostChart() {
        VBox section = new VBox(12);
        section.setPadding(new Insets(16));
        section.setStyle("-fx-background-color: white; -fx-background-radius: 10; "
                + "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.06), 8, 0, 0, 2);");

        Label chartTitle = new Label("Utility Cost Overview (Admin)");
        chartTitle.setFont(Font.font("Segoe UI", FontWeight.BOLD, 15));
        chartTitle.setStyle("-fx-text-fill: #1e3a5f;");

        Map<String, String> costs = dashboardController.getCostStats();

        HBox costCards = new HBox(16);
        costCards.setAlignment(Pos.CENTER_LEFT);
        costCards.getChildren().add(buildStatCard("Electricity Cost", costs.get("elecCost"), "#f59e0b"));
        costCards.getChildren().add(buildStatCard("Water Cost", costs.get("waterCost"), "#0ea5e9"));
        costCards.getChildren().add(buildStatCard("Total Cost", costs.get("totalCost"), "#dc2626"));

        CategoryAxis xAxis = new CategoryAxis();
        xAxis.setLabel("Cost Type");
        NumberAxis yAxis = new NumberAxis();
        yAxis.setLabel("Cost (\u20b9)");
        BarChart<String, Number> chart = new BarChart<>(xAxis, yAxis);
        chart.setPrefHeight(250);
        chart.setAnimated(false);
        chart.setCategoryGap(40);

        double elecConsumption = utilityController.getReadingsByType(
                campuspulse.model.UtilityType.ELECTRICITY).stream()
                .mapToDouble(campuspulse.model.UtilityReading::getConsumption).sum();
        double waterConsumption = utilityController.getReadingsByType(
                campuspulse.model.UtilityType.WATER).stream()
                .mapToDouble(campuspulse.model.UtilityReading::getConsumption).sum();
        double elecCost = elecConsumption * 8.0;
        double waterCost = waterConsumption * 0.05;
        double totalCost = elecCost + waterCost;

        XYChart.Series<String, Number> costSeries = new XYChart.Series<>();
        costSeries.setName("Estimated Cost");
        costSeries.getData().add(new XYChart.Data<>("Electricity", elecCost));
        costSeries.getData().add(new XYChart.Data<>("Water", waterCost));
        costSeries.getData().add(new XYChart.Data<>("Total", totalCost));
        chart.getData().add(costSeries);

        section.getChildren().addAll(chartTitle, costCards, chart);
        return section;
    }

    private void showUtilityMonitoring() {
        UtilityView view = new UtilityView(utilityController, user.getRole());
        setContent(view.getContent());
    }

    private void showWaterMonitoring() {
        WaterMonitoringView view = new WaterMonitoringView(utilityController, alertController, user.getRole());
        setContent(view.getContent());
    }

    private void showAlerts() {
        AlertsView view = new AlertsView(alertController, user.getRole());
        setContent(view.getContent());
    }

    private void showRanking() {
        RankingView view = new RankingView(rankingController);
        setContent(view.getContent());
    }

    private void showReports() {
        ReportsView view = new ReportsView(reportController, utilityController, user.getRole());
        setContent(view.getContent());
    }

    private void showUserManagement() {
        AdminView view = new AdminView();
        setContent(view.getContent());
    }

    /**
     * Admin-only hostel management with inline editing of name, capacity,
     * current students and vacated students. Available beds are calculated
     * automatically.
     */
    private void showHostelManagement() {
        VBox section = new VBox(16);
        section.setPadding(new Insets(24));
        section.setStyle("-fx-background-color: #f8fafc;");

        Label title = new Label("Hostel Management");
        title.setFont(Font.font("Segoe UI", FontWeight.BOLD, 22));
        title.setStyle("-fx-text-fill: #1e3a5f;");

        Label subtitle = new Label("Edit hostel details — available beds are calculated automatically");
        subtitle.setFont(Font.font("Segoe UI", 13));
        subtitle.setStyle("-fx-text-fill: #6b7280;");

        VBox cardsContainer = new VBox(12);
        cardsContainer.setPadding(new Insets(16));
        cardsContainer.setStyle("-fx-background-color: white; -fx-background-radius: 10; "
                + "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.06), 8, 0, 0, 2);");

        for (Hostel h : dataService.getHostels()) {
            cardsContainer.getChildren().add(buildHostelCard(h));
        }

        section.getChildren().addAll(title, subtitle, cardsContainer);
        setContent(section);
    }

    private VBox buildHostelCard(Hostel hostel) {
        VBox card = new VBox(10);
        card.setPadding(new Insets(16));
        card.setStyle("-fx-background-color: #f8fafc; -fx-background-radius: 8; "
                + "-fx-border-color: #e5e7eb; -fx-border-radius: 8;");

        Label nameLabel = new Label(hostel.getName());
        nameLabel.setFont(Font.font("Segoe UI", FontWeight.BOLD, 16));
        nameLabel.setStyle("-fx-text-fill: #1e3a5f;");

        Label floorsLabel = new Label("Floors: " + hostel.getFloors());
        floorsLabel.setFont(Font.font("Segoe UI", 13));
        floorsLabel.setStyle("-fx-text-fill: #6b7280;");

        Label infoLabel = new Label(formatHostelInfo(hostel));
        infoLabel.setFont(Font.font("Segoe UI", 13));
        infoLabel.setStyle("-fx-text-fill: #374151;");

        Label availableLabel = new Label("Available Beds: " + hostel.getAvailableBeds());
        availableLabel.setFont(Font.font("Segoe UI", FontWeight.BOLD, 14));
        availableLabel.setStyle("-fx-text-fill: #16a34a;");

        Button editBtn = new Button("Edit");
        editBtn.setStyle("-fx-background-color: #2563eb; -fx-text-fill: white; "
                + "-fx-background-radius: 8; -fx-font-weight: bold; -fx-padding: 8 20;");
        editBtn.setOnAction(e -> showEditDialog(hostel, infoLabel, availableLabel, nameLabel));

        HBox header = new HBox(16, nameLabel, floorsLabel);
        header.setAlignment(Pos.CENTER_LEFT);
        HBox.setHgrow(nameLabel, Priority.ALWAYS);

        HBox footer = new HBox(16, infoLabel, availableLabel, editBtn);
        footer.setAlignment(Pos.CENTER_LEFT);
        HBox.setHgrow(infoLabel, Priority.ALWAYS);
        HBox.setHgrow(availableLabel, Priority.ALWAYS);

        card.getChildren().addAll(header, footer);
        return card;
    }

    private String formatHostelInfo(Hostel h) {
        return String.format("Capacity: %d  |  Current Students: %d  |  Vacated: %d",
                h.getCapacity(), h.getCurrentStudents(), h.getVacatedStudents());
    }

    private void showEditDialog(Hostel hostel, Label infoLabel, Label availableLabel, Label nameLabel) {
        javafx.scene.control.Dialog<Map<String, String>> dialog = new javafx.scene.control.Dialog<>();
        dialog.setTitle("Edit Hostel");
        dialog.setHeaderText("Edit " + hostel.getName());

        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        GridPane grid = new GridPane();
        grid.setHgap(12);
        grid.setVgap(12);
        grid.setPadding(new Insets(20));

        TextField nameField = new TextField(hostel.getName());
        nameField.setPrefWidth(280);
        TextField capacityField = new TextField(String.valueOf(hostel.getCapacity()));
        capacityField.setPrefWidth(280);
        TextField currentField = new TextField(String.valueOf(hostel.getCurrentStudents()));
        currentField.setPrefWidth(280);
        TextField vacatedField = new TextField(String.valueOf(hostel.getVacatedStudents()));
        vacatedField.setPrefWidth(280);

        grid.add(new Label("Hostel Name:"), 0, 0);
        grid.add(nameField, 1, 0);
        grid.add(new Label("Total Capacity:"), 0, 1);
        grid.add(capacityField, 1, 1);
        grid.add(new Label("Current Students:"), 0, 2);
        grid.add(currentField, 1, 2);
        grid.add(new Label("Vacated Students:"), 0, 3);
        grid.add(vacatedField, 1, 3);

        Label availablePreview = new Label("Available Beds: " + hostel.getAvailableBeds());
        availablePreview.setStyle("-fx-text-fill: #16a34a; -fx-font-weight: bold;");
        Runnable updatePreview = () -> {
            try {
                int cap = Integer.parseInt(capacityField.getText().trim());
                int cur = Integer.parseInt(currentField.getText().trim());
                availablePreview.setText("Available Beds: " + (cap - cur));
                availablePreview.setStyle("-fx-text-fill: #16a34a; -fx-font-weight: bold;");
            } catch (NumberFormatException ex) {
                availablePreview.setText("Available Beds: —");
                availablePreview.setStyle("-fx-text-fill: #dc2626; -fx-font-weight: bold;");
            }
        };
        capacityField.textProperty().addListener((obs, o, n) -> updatePreview.run());
        currentField.textProperty().addListener((obs, o, n) -> updatePreview.run());
        grid.add(availablePreview, 1, 4);

        dialog.getDialogPane().setContent(grid);

        dialog.setResultConverter(btn -> {
            if (btn == ButtonType.OK) {
                Map<String, String> result = new java.util.HashMap<>();
                result.put("name", nameField.getText());
                result.put("capacity", capacityField.getText());
                result.put("current", currentField.getText());
                result.put("vacated", vacatedField.getText());
                return result;
            }
            return null;
        });

        java.util.Optional<Map<String, String>> result = dialog.showAndWait();
        result.ifPresent(values -> {
            String name = values.get("name");
            String error = validateAndSaveHostel(hostel, name,
                    values.get("capacity"), values.get("current"), values.get("vacated"));
            if (error != null) {
                showError(error);
                showEditDialog(hostel, infoLabel, availableLabel, nameLabel);
            } else {
                nameLabel.setText(hostel.getName());
                infoLabel.setText(formatHostelInfo(hostel));
                availableLabel.setText("Available Beds: " + hostel.getAvailableBeds());
            }
        });
    }

    private String validateAndSaveHostel(Hostel hostel, String name,
                                          String capacityText, String currentText, String vacatedText) {
        if (name == null || name.isBlank()) {
            return "Hostel name is required.";
        }
        int capacity, currentStudents, vacatedStudents;
        try {
            capacity = Integer.parseInt(capacityText.trim());
        } catch (NumberFormatException e) {
            return "Capacity must be a valid number.";
        }
        try {
            currentStudents = Integer.parseInt(currentText.trim());
        } catch (NumberFormatException e) {
            return "Current students must be a valid number.";
        }
        try {
            vacatedStudents = Integer.parseInt(vacatedText.trim());
        } catch (NumberFormatException e) {
            return "Vacated students must be a valid number.";
        }
        return dataService.updateHostel(hostel.getId(), name, capacity, currentStudents, vacatedStudents);
    }

    private void showError(String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR, message, ButtonType.OK);
        alert.setTitle("Validation Error");
        alert.setHeaderText(null);
        alert.showAndWait();
    }

    private String roleDescription(UserRole role) {
        return switch (role) {
            case ADMIN -> "You have full administrative access. Manage users, hostels, utility readings, alerts and reports.";
            case STAFF -> "You have operational access. Enter utility readings, monitor consumption, manage alerts and generate reports.";
            case STUDENT -> "You have read-only access. View utility usage, monitoring charts, alerts, anomalies and hostel rankings.";
        };
    }
}
