package ua.lpnu.taxipark.ui;

import ua.lpnu.taxipark.Generated;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.chart.BarChart;
import javafx.scene.chart.CategoryAxis;
import javafx.scene.chart.NumberAxis;
import javafx.scene.chart.PieChart;
import javafx.scene.chart.XYChart;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Modality;
import javafx.stage.Stage;
import ua.lpnu.taxipark.model.Vehicle;
import ua.lpnu.taxipark.model.VehicleStatus;
import ua.lpnu.taxipark.service.FleetService;
import ua.lpnu.taxipark.service.VehicleAnalysisService;

import java.util.List;
import java.util.Map;

/**
 * Дашборд таксопарку: KPI-сітка, діаграми, рейтингові таблиці.
 */
@Generated
public class AnalyticsDialog {

    private static final String BG_DARK  = "#1A1F2E";
    private static final String BG_CARD  = "#252B3B";
    private static final String ACCENT   = "#2ECC71";
    private static final String ACCENT2  = "#3D85C8";
    private static final String TEXT_PRI = "#E8EDF5";
    private static final String TEXT_SEC = "#7B8BAA";

    private final VehicleAnalysisService analysisService;
    private final FleetService fleetService;

    public AnalyticsDialog(VehicleAnalysisService analysisService, FleetService fleetService) {
        this.analysisService = analysisService;
        this.fleetService = fleetService;
    }

    public void show() {
        Stage stage = new Stage();
        stage.setTitle("Дашборд таксопарку");
        stage.initModality(Modality.NONE);

        BorderPane root = new BorderPane();
        root.setStyle("-fx-background-color: " + BG_DARK + ";");

        // ── Header ──
        root.setTop(buildHeader());

        // ── Scrollable content ──
        VBox content = new VBox(20);
        content.setPadding(new Insets(20));
        content.setStyle("-fx-background-color: " + BG_DARK + ";");

        content.getChildren().addAll(
                buildKpiGrid(),
                buildChartsRow(),
                buildRankingSection()
        );

        ScrollPane scroll = new ScrollPane(content);
        scroll.setFitToWidth(true);
        scroll.setStyle("-fx-background-color: " + BG_DARK + "; -fx-background: " + BG_DARK + ";");
        root.setCenter(scroll);

        Scene scene = new Scene(root, 920, 680);
        try {
            scene.getStylesheets().add(
                    getClass().getResource("/styles.css").toExternalForm());
        } catch (Exception ignored) {
        }

        stage.setScene(scene);
        stage.show();
    }

    // ── Header bar ───────────────────────────────────────────────────────────

    private HBox buildHeader() {
        Label title = new Label("ДАШБОРД ТАКСОПАРКУ");
        title.setFont(Font.font("Segoe UI", FontWeight.BOLD, 16));
        title.setStyle("-fx-text-fill: " + TEXT_PRI + ";");

        List<Vehicle> all = fleetService.listAll();
        Label subtitle = new Label("Автомобілів у парку: " + all.size());
        subtitle.setStyle("-fx-text-fill: " + TEXT_SEC + "; -fx-font-size: 12px;");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Label badge = new Label("LIVE");
        badge.setStyle(
                "-fx-background-color: " + ACCENT + ";" +
                "-fx-text-fill: #0D1A12;" +
                "-fx-font-weight: bold;" +
                "-fx-font-size: 10px;" +
                "-fx-padding: 3 8;" +
                "-fx-background-radius: 4;"
        );

        HBox header = new HBox(12, title, subtitle, spacer, badge);
        header.setAlignment(Pos.CENTER_LEFT);
        header.setPadding(new Insets(16, 20, 16, 20));
        header.setStyle(
                "-fx-background-color: #141824;" +
                "-fx-border-color: #2A3148;" +
                "-fx-border-width: 0 0 1 0;"
        );
        return header;
    }

    // ── KPI grid (2 rows × 3 cols) ────────────────────────────────────────────

    private GridPane buildKpiGrid() {
        List<Vehicle> all = fleetService.listAll();
        Map<VehicleStatus, Long> byStatus = analysisService.countByStatus();

        String[][] kpis = {
            {"ВСЬОГО АВТО",    String.valueOf(all.size()),                                      ACCENT},
            {"ВІЛЬНИХ",        String.valueOf(byStatus.getOrDefault(VehicleStatus.AVAILABLE, 0L)), ACCENT2},
            {"НА ВИКЛИКУ",     String.valueOf(byStatus.getOrDefault(VehicleStatus.ON_TRIP, 0L)), "#F39C12"},
            {"НА ТО",          String.valueOf(byStatus.getOrDefault(VehicleStatus.MAINTENANCE, 0L)), "#E74C3C"},
            {"ВАРТІСТЬ ПАРКУ", String.format("%,.0f грн", analysisService.totalFleetValue()),   ACCENT},
            {"СЕР. ВИТРАТА",   String.format("%.1f л/100 км", analysisService.averageFuelConsumption()), ACCENT2},
        };

        GridPane grid = new GridPane();
        grid.setHgap(14);
        grid.setVgap(14);

        for (int i = 0; i < kpis.length; i++) {
            grid.add(kpiTile(kpis[i][0], kpis[i][1], kpis[i][2]), i % 3, i / 3);
        }
        return grid;
    }

    private VBox kpiTile(String label, String value, String accentColor) {
        Label valueLbl = new Label(value);
        valueLbl.setFont(Font.font("Segoe UI", FontWeight.BOLD, 22));
        valueLbl.setStyle("-fx-text-fill: " + accentColor + ";");

        Label titleLbl = new Label(label);
        titleLbl.setStyle("-fx-text-fill: " + TEXT_SEC + "; -fx-font-size: 11px; -fx-font-weight: bold;");

        Region accent = new Region();
        accent.setPrefSize(32, 3);
        accent.setStyle("-fx-background-color: " + accentColor + "; -fx-background-radius: 2;");

        VBox tile = new VBox(6, accent, valueLbl, titleLbl);
        tile.setPrefWidth(280);
        tile.setPadding(new Insets(16));
        tile.setStyle(
                "-fx-background-color: " + BG_CARD + ";" +
                "-fx-background-radius: 8;" +
                "-fx-border-color: #2A3148;" +
                "-fx-border-radius: 8;" +
                "-fx-border-width: 1;"
        );
        return tile;
    }

    // ── Charts row (bar left, pie right) ─────────────────────────────────────

    private HBox buildChartsRow() {
        HBox row = new HBox(20);
        row.getChildren().addAll(buildStatusBarChart(), buildTypePieChart());
        HBox.setHgrow(row.getChildren().get(0), Priority.ALWAYS);
        HBox.setHgrow(row.getChildren().get(1), Priority.ALWAYS);
        return row;
    }

    private VBox buildStatusBarChart() {
        CategoryAxis xAxis = new CategoryAxis();
        NumberAxis yAxis = new NumberAxis();
        xAxis.setLabel("Статус");
        xAxis.setTickLabelFill(Color.web(TEXT_SEC));
        yAxis.setLabel("К-сть");
        yAxis.setTickLabelFill(Color.web(TEXT_SEC));

        BarChart<String, Number> chart = new BarChart<>(xAxis, yAxis);
        chart.setTitle(null);
        chart.setLegendVisible(false);
        chart.setAnimated(false);
        chart.setStyle("-fx-background-color: transparent;");

        XYChart.Series<String, Number> series = new XYChart.Series<>();
        Map<VehicleStatus, Long> byStatus = analysisService.countByStatus();
        for (VehicleStatus s : VehicleStatus.values()) {
            series.getData().add(new XYChart.Data<>(s.getDisplayName(),
                    byStatus.getOrDefault(s, 0L)));
        }
        chart.getData().add(series);
        chart.setPrefSize(420, 240);

        Label heading = sectionLabel("Кількість за статусом");
        VBox box = new VBox(8, heading, chart);
        box.setPadding(new Insets(16));
        box.setStyle(
                "-fx-background-color: " + BG_CARD + ";" +
                "-fx-background-radius: 8;" +
                "-fx-border-color: #2A3148;" +
                "-fx-border-radius: 8;" +
                "-fx-border-width: 1;"
        );
        VBox.setVgrow(chart, Priority.ALWAYS);
        return box;
    }

    private VBox buildTypePieChart() {
        Map<String, Long> byType = analysisService.countByType();
        PieChart chart = new PieChart();
        chart.setTitle(null);
        chart.setLegendVisible(true);
        chart.setAnimated(false);
        chart.setStyle("-fx-background-color: transparent;");
        byType.forEach((type, count) ->
                chart.getData().add(new PieChart.Data(type + " (" + count + ")", count)));
        chart.setPrefSize(380, 240);

        Label heading = sectionLabel("Розподіл за типом");
        VBox box = new VBox(8, heading, chart);
        box.setPadding(new Insets(16));
        box.setStyle(
                "-fx-background-color: " + BG_CARD + ";" +
                "-fx-background-radius: 8;" +
                "-fx-border-color: #2A3148;" +
                "-fx-border-radius: 8;" +
                "-fx-border-width: 1;"
        );
        VBox.setVgrow(chart, Priority.ALWAYS);
        return box;
    }

    // ── Ranking tables ────────────────────────────────────────────────────────

    private HBox buildRankingSection() {
        HBox row = new HBox(20);
        row.getChildren().addAll(buildRankTable("Топ за вартістю", true),
                                 buildRankTable("Топ за пробігом", false));
        HBox.setHgrow(row.getChildren().get(0), Priority.ALWAYS);
        HBox.setHgrow(row.getChildren().get(1), Priority.ALWAYS);
        return row;
    }

    @SuppressWarnings("unchecked")
    private VBox buildRankTable(String title, boolean byPrice) {
        TableView<String[]> table = new TableView<>();
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        table.setStyle("-fx-background-color: transparent; -fx-table-cell-border-color: #2A3148;");
        table.setPrefHeight(160);

        TableColumn<String[], String> rankCol = new TableColumn<>("#");
        rankCol.setCellValueFactory(c -> new javafx.beans.property.SimpleStringProperty(c.getValue()[0]));
        rankCol.setPrefWidth(30);

        TableColumn<String[], String> nameCol = new TableColumn<>("Автомобіль");
        nameCol.setCellValueFactory(c -> new javafx.beans.property.SimpleStringProperty(c.getValue()[1]));

        TableColumn<String[], String> valCol = new TableColumn<>(byPrice ? "Вартість" : "Пробіг");
        valCol.setCellValueFactory(c -> new javafx.beans.property.SimpleStringProperty(c.getValue()[2]));

        table.getColumns().addAll(rankCol, nameCol, valCol);

        List<Vehicle> top = byPrice ? analysisService.topByPrice(5) : analysisService.topByMileage(5);
        for (int i = 0; i < top.size(); i++) {
            Vehicle v = top.get(i);
            String val = byPrice
                    ? String.format("%,.0f грн", v.getPriceUah())
                    : String.format("%,d км", v.getMileageKm());
            table.getItems().add(new String[]{String.valueOf(i + 1),
                    v.getBrand() + " " + v.getModel(), val});
        }

        Label heading = sectionLabel(title);
        VBox box = new VBox(8, heading, table);
        box.setPadding(new Insets(16));
        box.setStyle(
                "-fx-background-color: " + BG_CARD + ";" +
                "-fx-background-radius: 8;" +
                "-fx-border-color: #2A3148;" +
                "-fx-border-radius: 8;" +
                "-fx-border-width: 1;"
        );
        VBox.setVgrow(table, Priority.ALWAYS);
        return box;
    }

    // ── Helpers ───────────────────────────────────────────────────────────────

    private Label sectionLabel(String text) {
        Label lbl = new Label(text.toUpperCase());
        lbl.setFont(Font.font("Segoe UI", FontWeight.BOLD, 11));
        lbl.setStyle("-fx-text-fill: " + TEXT_SEC + "; -fx-letter-spacing: 1;");
        return lbl;
    }
}
