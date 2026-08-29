package campuspulse.view;

import java.util.List;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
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
import campuspulse.model.RankingEntry;
import campuspulse.model.UserRole;
import campuspulse.controller.RankingController;

/**
 * Hostel ranking leaderboard screen.
 */
public class RankingView {

    private final RankingController controller;
    private final TableView<RankingEntry> table = new TableView<>();
    private final ObservableList<RankingEntry> data = FXCollections.observableArrayList();

    public RankingView(RankingController controller) {
        this.controller = controller;
    }

    public VBox getContent() {
        VBox root = new VBox(16);
        root.setPadding(new Insets(24));
        root.setStyle("-fx-background-color: #f8fafc;");

        Label title = new Label("Hostel Ranking — Energy Efficiency Leaderboard");
        title.setFont(Font.font("Segoe UI", FontWeight.BOLD, 22));
        title.setStyle("-fx-text-fill: #1e3a5f;");

        Label subtitle = new Label("Hostels ranked by energy efficiency score");
        subtitle.setFont(Font.font("Segoe UI", 13));
        subtitle.setStyle("-fx-text-fill: #6b7280;");

        root.getChildren().addAll(title, subtitle);
        root.getChildren().add(buildPodium());
        root.getChildren().add(buildTable());
        refreshTable();
        return root;
    }

    private HBox buildPodium() {
        HBox podium = new HBox(16);
        podium.setAlignment(Pos.CENTER);
        podium.setPadding(new Insets(20));

        List<RankingEntry> rankings = controller.getRankings();
        String[] medals = {"1st", "2nd", "3rd"};
        String[] colors = {"#f59e0b", "#9ca3af", "#b45309"};

        for (int i = 0; i < Math.min(3, rankings.size()); i++) {
            RankingEntry e = rankings.get(i);
            VBox card = new VBox(8);
            card.setAlignment(Pos.CENTER);
            card.setPrefWidth(180);
            card.setPrefHeight(140);
            card.setPadding(new Insets(16));
            card.setStyle("-fx-background-color: white; -fx-background-radius: 14; "
                    + "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.10), 10, 0, 0, 3);");

            Label medal = new Label(medals[i]);
            medal.setFont(Font.font("Segoe UI", FontWeight.BOLD, 28));
            medal.setStyle("-fx-text-fill: " + colors[i] + ";");

            Label name = new Label(e.getHostelName());
            name.setFont(Font.font("Segoe UI", FontWeight.BOLD, 14));
            name.setStyle("-fx-text-fill: #1e3a5f;");

            Label score = new Label(String.format("%.1f%%", e.getEfficiencyPercent()));
            score.setFont(Font.font("Segoe UI", 16));
            score.setStyle("-fx-text-fill: #6b7280;");

            card.getChildren().addAll(medal, name, score);
            podium.getChildren().add(card);
        }
        return podium;
    }

    private VBox buildTable() {
        VBox box = new VBox();
        table.setItems(data);
        table.getSelectionModel().setSelectionMode(SelectionMode.SINGLE);

        TableColumn<RankingEntry, Integer> rankCol = new TableColumn<>("Rank");
        rankCol.setCellValueFactory(new PropertyValueFactory<>("rank"));
        rankCol.setPrefWidth(80);
        rankCol.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(Integer item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                    setStyle("");
                } else {
                    setText("#" + item);
                    setStyle(switch (item) {
                        case 1 -> "-fx-text-fill: #f59e0b; -fx-font-weight: bold; -fx-font-size: 16;";
                        case 2 -> "-fx-text-fill: #9ca3af; -fx-font-weight: bold; -fx-font-size: 15;";
                        case 3 -> "-fx-text-fill: #b45309; -fx-font-weight: bold; -fx-font-size: 14;";
                        default -> "-fx-text-fill: #374151;";
                    });
                }
            }
        });

        TableColumn<RankingEntry, String> hostelCol = new TableColumn<>("Hostel");
        hostelCol.setCellValueFactory(new PropertyValueFactory<>("hostelName"));
        hostelCol.setPrefWidth(180);

        TableColumn<RankingEntry, Double> elecCol = new TableColumn<>("Electricity Usage");
        elecCol.setCellValueFactory(new PropertyValueFactory<>("electricityUsage"));
        elecCol.setPrefWidth(150);

        TableColumn<RankingEntry, Double> waterCol = new TableColumn<>("Water Usage");
        waterCol.setCellValueFactory(new PropertyValueFactory<>("waterUsage"));
        waterCol.setPrefWidth(130);

        TableColumn<RankingEntry, Double> scoreCol = new TableColumn<>("Efficiency Score");
        scoreCol.setCellValueFactory(new PropertyValueFactory<>("efficiencyScore"));
        scoreCol.setPrefWidth(140);

        TableColumn<RankingEntry, Double> pctCol = new TableColumn<>("Efficiency %");
        pctCol.setCellValueFactory(new PropertyValueFactory<>("efficiencyPercent"));
        pctCol.setPrefWidth(120);
        pctCol.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(Double item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                    setStyle("");
                } else {
                    setText(String.format("%.1f%%", item));
                    if (item >= 70) {
                        setStyle("-fx-text-fill: #16a34a; -fx-font-weight: bold;");
                    } else if (item >= 40) {
                        setStyle("-fx-text-fill: #f59e0b; -fx-font-weight: bold;");
                    } else {
                        setStyle("-fx-text-fill: #dc2626; -fx-font-weight: bold;");
                    }
                }
            }
        });

        table.getColumns().addAll(rankCol, hostelCol, elecCol, waterCol, scoreCol, pctCol);
        box.getChildren().add(table);
        return box;
    }

    private void refreshTable() {
        data.setAll(controller.getRankings());
    }
}
