package ua.lpnu.taxipark.ui;

import ua.lpnu.taxipark.Generated;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.Separator;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.TableRow;
import javafx.scene.input.MouseButton;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.scene.text.TextAlignment;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import ua.lpnu.taxipark.model.Vehicle;
import ua.lpnu.taxipark.model.VehicleStatus;
import ua.lpnu.taxipark.service.FleetService;
import ua.lpnu.taxipark.service.VehicleAnalysisService;

import java.util.List;

/**
 * Головне вікно застосунку «Таксопарк».
 * Ліва бічна панель — навігація, центр — таблиця, низ — статистика.
 */
@Generated
public class MainWindow {

    private static final Logger LOG = LogManager.getLogger(MainWindow.class);

    private final FleetService fleetService;
    private final VehicleAnalysisService analysisService;

    private final ObservableList<Vehicle> tableData = FXCollections.observableArrayList();
    private TableView<Vehicle> table;

    private ComboBox<String> typeFilter;
    private ComboBox<String> statusFilter;
    private TextField searchField;

    private Label totalCountLabel;
    private Label totalValueLabel;
    private Label avgFuelLabel;
    private Label fleetNameLabel;

    private boolean sortAsc = true;

    public MainWindow(FleetService fleetService, VehicleAnalysisService analysisService) {
        this.fleetService = fleetService;
        this.analysisService = analysisService;
    }

    public Scene buildScene() {
        BorderPane root = new BorderPane();

        root.setLeft(buildSideBar());
        root.setTop(buildFilterBar());
        root.setCenter(buildTable());
        root.setBottom(buildStatusBar());

        Scene scene = new Scene(root, 1100, 700);
        try {
            scene.getStylesheets().add(
                    getClass().getResource("/styles.css").toExternalForm());
        } catch (Exception e) {
            LOG.warn("Не вдалося завантажити styles.css: {}", e.getMessage());
        }

        refreshTable();
        return scene;
    }

    // в”Ђв”Ђ Sidebar (vertical nav panel on the left) в”Ђв”Ђв”Ђв”Ђв”Ђв”Ђв”Ђв”Ђв”Ђв”Ђв”Ђв”Ђв”Ђв”Ђв”Ђв”Ђв”Ђв”Ђв”Ђв”Ђв”Ђв”Ђв”Ђв”Ђв”Ђв”Ђв”Ђв”Ђв”Ђв”Ђ

    private VBox buildSideBar() {
        VBox sidebar = new VBox(4);
        sidebar.getStyleClass().add("sidebar");
        sidebar.setPadding(new Insets(16, 8, 16, 8));
        sidebar.setPrefWidth(120);

        Label logo = new Label("🚕");
        logo.setStyle("-fx-font-size: 34px; -fx-text-fill: #FFFFFF;");
        logo.setMaxWidth(Double.MAX_VALUE);
        logo.setAlignment(Pos.CENTER);

        fleetNameLabel = new Label(fleetService.getFleetSettings().getName());
        fleetNameLabel.getStyleClass().add("sidebar-fleet-name");
        fleetNameLabel.setWrapText(true);
        fleetNameLabel.setTextAlignment(TextAlignment.CENTER);
        fleetNameLabel.setMaxWidth(Double.MAX_VALUE);
        fleetNameLabel.setAlignment(Pos.CENTER);

        Separator sep1 = sidebarSep();

        Button addBtn    = navButton("+", "Додати");
        Button editBtn   = navButton("\u270F", "Редагувати");
        Button deleteBtn = navButton("\u2716", "Видалити");
        deleteBtn.getStyleClass().add("nav-btn-danger");
        Button statusBtn = navButton("\u27F3", "Статус");
        Button sortBtn   = navButton("\u2195", "Сортувати");
        Button searchBtn = navButton("\uD83D\uDD0D", "Пошук");

        Separator sep2 = sidebarSep();

        Button analyticsBtn = navButton("\uD83D\uDCCA", "Аналітика");
        Button settingsBtn  = navButton("\u2699", "Налаш.");

        addBtn.setOnAction(e -> onAdd());
        editBtn.setOnAction(e -> onEdit());
        deleteBtn.setOnAction(e -> onDelete());
        statusBtn.setOnAction(e -> onChangeStatus());
        sortBtn.setOnAction(e -> onSort());
        searchBtn.setOnAction(e -> onSearch());
        analyticsBtn.setOnAction(e -> onAnalytics());
        settingsBtn.setOnAction(e -> onSettings());

        VBox spacer = new VBox();
        VBox.setVgrow(spacer, Priority.ALWAYS);

        sidebar.getChildren().addAll(
                logo, fleetNameLabel, sep1,
                addBtn, editBtn, deleteBtn, statusBtn, sortBtn, searchBtn,
                sep2, analyticsBtn, settingsBtn,
                spacer
        );
        return sidebar;
    }

    private Button navButton(String icon, String label) {
        Label iconLbl = new Label(icon);
        iconLbl.setStyle("-fx-font-size: 18px; -fx-text-fill: #FFFFFF;");
        iconLbl.setMaxWidth(Double.MAX_VALUE);
        iconLbl.setAlignment(Pos.CENTER);

        Label textLbl = new Label(label);
        textLbl.setStyle("-fx-font-size: 11px; -fx-text-fill: #FFCCE0;");
        textLbl.setMaxWidth(Double.MAX_VALUE);
        textLbl.setAlignment(Pos.CENTER);

        VBox content = new VBox(2, iconLbl, textLbl);
        content.setAlignment(Pos.CENTER);

        Button btn = new Button();
        btn.setGraphic(content);
        btn.getStyleClass().add("nav-btn");
        btn.setMaxWidth(Double.MAX_VALUE);
        return btn;
    }

    private Separator sidebarSep() {
        Separator sep = new Separator();
        sep.getStyleClass().add("sidebar-sep");
        sep.setPadding(new Insets(6, 0, 6, 0));
        return sep;
    }

    // в”Ђв”Ђ Filter bar (top) в”Ђв”Ђв”Ђв”Ђв”Ђв”Ђв”Ђв”Ђв”Ђв”Ђв”Ђв”Ђв”Ђв”Ђв”Ђв”Ђв”Ђв”Ђв”Ђв”Ђв”Ђв”Ђв”Ђв”Ђв”Ђв”Ђв”Ђв”Ђв”Ђв”Ђв”Ђв”Ђв”Ђв”Ђв”Ђв”Ђв”Ђв”Ђв”Ђв”Ђв”Ђв”Ђв”Ђв”Ђв”Ђв”Ђв”Ђв”Ђв”Ђв”Ђв”Ђв”Ђв”Ђв”Ђ

    private HBox buildFilterBar() {
        HBox bar = new HBox(10);
        bar.getStyleClass().add("filter-bar");
        bar.setAlignment(Pos.CENTER_LEFT);
        bar.setPadding(new Insets(8, 16, 8, 16));

        typeFilter = new ComboBox<>();
        typeFilter.getItems().addAll("Всі", "Седан", "Позашляховик", "Мінівен", "Електромобіль");
        typeFilter.setValue("Всі");
        typeFilter.setPromptText("Тип");
        typeFilter.setOnAction(e -> refreshTable());

        statusFilter = new ComboBox<>();
        statusFilter.getItems().add("Всі");
        for (VehicleStatus s : VehicleStatus.values()) {
            statusFilter.getItems().add(s.getDisplayName());
        }
        statusFilter.setValue("Всі");
        statusFilter.setPromptText("Статус");
        statusFilter.setOnAction(e -> refreshTable());

        searchField = new TextField();
        searchField.setPromptText("\uD83D\uDD0D  Пошук за маркою, моделлю, номером...");
        searchField.setPrefWidth(280);
        searchField.setOnKeyReleased(e -> refreshTable());
        HBox.setHgrow(searchField, Priority.ALWAYS);

        Button clearBtn = new Button("\u2716 Скинути");
        clearBtn.getStyleClass().add("btn-clear");
        clearBtn.setOnAction(e -> {
            typeFilter.setValue("Всі");
            statusFilter.setValue("Всі");
            searchField.clear();
            refreshTable();
        });

        bar.getChildren().addAll(typeFilter, statusFilter, searchField, clearBtn);
        return bar;
    }

    // в”Ђв”Ђ Center (table) в”Ђв”Ђв”Ђв”Ђв”Ђв”Ђв”Ђв”Ђв”Ђв”Ђв”Ђв”Ђв”Ђв”Ђв”Ђв”Ђв”Ђв”Ђв”Ђв”Ђв”Ђв”Ђв”Ђв”Ђв”Ђв”Ђв”Ђв”Ђв”Ђв”Ђв”Ђв”Ђв”Ђв”Ђв”Ђв”Ђв”Ђв”Ђв”Ђв”Ђв”Ђв”Ђв”Ђв”Ђв”Ђв”Ђв”Ђв”Ђв”Ђв”Ђв”Ђв”Ђв”Ђв”Ђв”Ђв”Ђ

    private TableView<Vehicle> buildTable() {
        table = new TableView<>(tableData);
        table.getStyleClass().add("data-table");
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_ALL_COLUMNS);
        table.setPlaceholder(new Label("Автомобілів не знайдено"));
        BorderPane.setMargin(table, new Insets(10, 10, 0, 10));
        table.setRowFactory(tv -> {
            TableRow<Vehicle> row = new TableRow<>();
            row.addEventFilter(MouseEvent.MOUSE_PRESSED, e -> {
                if (e.getButton() == MouseButton.PRIMARY && !row.isEmpty() && row.isSelected()) {
                    table.getSelectionModel().clearSelection();
                    e.consume();
                }
            });
            return row;
        });

        table.getColumns().addAll(
                col("Тип",          v -> v.getVehicleType()),
                col("Марка",        v -> v.getBrand()),
                col("Модель",       v -> v.getModel()),
                col("Рік",          v -> String.valueOf(v.getYear())),
                col("Номер",        v -> v.getLicensePlate()),
                col("Ціна (грн)",   v -> String.format("%.0f", v.getPriceUah())),
                col("Витрата",      v -> v.getFuelConsumptionL100km() == 0
                        ? "—" : String.format("%.1f л/100", v.getFuelConsumptionL100km())),
                col("Макс. шв.",    v -> v.getMaxSpeedKmh() + " км/год"),
                col("Пробіг",       v -> String.format("%,d км", v.getMileageKm())),
                buildStatusCol(),
                col("Деталі",       v -> v.getSpecificDetails())
        );
        return table;
    }

    private TableColumn<Vehicle, String> col(String header,
                                             java.util.function.Function<Vehicle, String> extractor) {
        TableColumn<Vehicle, String> col = new TableColumn<>(header);
        col.setCellValueFactory(data -> new SimpleStringProperty(extractor.apply(data.getValue())));
        return col;
    }

    private TableColumn<Vehicle, String> buildStatusCol() {
        TableColumn<Vehicle, String> col = new TableColumn<>("Статус");
        col.setCellValueFactory(data ->
                new SimpleStringProperty(data.getValue().getStatus().getDisplayName()));
        col.setCellFactory(tc -> new TableCell<>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                    setStyle("");
                } else {
                    setText(item);
                    String color = switch (item) {
                        case "Вільний"    -> "#27AE60";
                        case "На виклику" -> "#E67E22";
                        default           -> "#E74C3C";
                    };
                    setStyle("-fx-text-fill: " + color + "; -fx-font-weight: bold;");
                }
            }
        });
        return col;
    }

    // в”Ђв”Ђ Status bar (bottom stats) в”Ђв”Ђв”Ђв”Ђв”Ђв”Ђв”Ђв”Ђв”Ђв”Ђв”Ђв”Ђв”Ђв”Ђв”Ђв”Ђв”Ђв”Ђв”Ђв”Ђв”Ђв”Ђв”Ђв”Ђв”Ђв”Ђв”Ђв”Ђв”Ђв”Ђв”Ђв”Ђв”Ђв”Ђв”Ђв”Ђв”Ђв”Ђв”Ђв”Ђв”Ђв”Ђв”Ђв”Ђв”Ђ

    private HBox buildStatusBar() {
        HBox bar = new HBox(0);
        bar.getStyleClass().add("bottom-bar");

        totalCountLabel = new Label("0");
        totalCountLabel.getStyleClass().add("stat-value");
        totalValueLabel = new Label("0 грн");
        totalValueLabel.getStyleClass().add("stat-value");
        avgFuelLabel    = new Label("0 л/100 км");
        avgFuelLabel.getStyleClass().add("stat-value");

        bar.getChildren().addAll(
                statChip("Авто у парку",        totalCountLabel),
                statChip("Загальна вартість",   totalValueLabel),
                statChip("Середня витрата",     avgFuelLabel)
        );
        return bar;
    }

    private HBox statChip(String title, Label value) {
        Label lbl = new Label(title);
        lbl.getStyleClass().add("stat-label");
        HBox chip = new HBox(6, lbl, value);
        chip.getStyleClass().add("stat-chip");
        chip.setAlignment(Pos.CENTER_LEFT);
        HBox.setHgrow(chip, Priority.ALWAYS);
        return chip;
    }

    // в”Ђв”Ђ Data operations в”Ђв”Ђв”Ђв”Ђв”Ђв”Ђв”Ђв”Ђв”Ђв”Ђв”Ђв”Ђв”Ђв”Ђв”Ђв”Ђв”Ђв”Ђв”Ђв”Ђв”Ђв”Ђв”Ђв”Ђв”Ђв”Ђв”Ђв”Ђв”Ђв”Ђв”Ђв”Ђв”Ђв”Ђв”Ђв”Ђв”Ђв”Ђв”Ђв”Ђв”Ђв”Ђв”Ђв”Ђв”Ђв”Ђв”Ђв”Ђв”Ђв”Ђв”Ђв”Ђв”Ђв”Ђв”Ђ

    private void refreshTable() {
        String type = "Всі".equals(typeFilter.getValue()) ? null : typeFilter.getValue();
        VehicleStatus status = parseStatus(statusFilter.getValue());
        String search = searchField.getText();

        List<Vehicle> vehicles = analysisService.filter(type, status, search);
        tableData.setAll(vehicles);

        totalCountLabel.setText(String.valueOf(fleetService.listAll().size()));
        totalValueLabel.setText(String.format("%,.0f грн", analysisService.totalFleetValue()));
        avgFuelLabel.setText(String.format("%.1f л/100 км", analysisService.averageFuelConsumption()));
    }

    private VehicleStatus parseStatus(String displayName) {
        if ("Всі".equals(displayName)) {
            return null;
        }
        for (VehicleStatus s : VehicleStatus.values()) {
            if (s.getDisplayName().equals(displayName)) {
                return s;
            }
        }
        return null;
    }

    // в”Ђв”Ђ Handlers в”Ђв”Ђв”Ђв”Ђв”Ђв”Ђв”Ђв”Ђв”Ђв”Ђв”Ђв”Ђв”Ђв”Ђв”Ђв”Ђв”Ђв”Ђв”Ђв”Ђв”Ђв”Ђв”Ђв”Ђв”Ђв”Ђв”Ђв”Ђв”Ђв”Ђв”Ђв”Ђв”Ђв”Ђв”Ђв”Ђв”Ђв”Ђв”Ђв”Ђв”Ђв”Ђв”Ђв”Ђв”Ђв”Ђв”Ђв”Ђв”Ђв”Ђв”Ђв”Ђв”Ђв”Ђв”Ђв”Ђв”Ђв”Ђв”Ђв”Ђв”Ђ

    private void onAdd() {
        VehicleDialog dialog = new VehicleDialog(null);
        dialog.showAndWait().ifPresent(v -> {
            try {
                fleetService.addVehicle(v);
                refreshTable();
            } catch (IllegalStateException ex) {
                showAlert(Alert.AlertType.WARNING, "Ліміт", ex.getMessage());
            }
        });
    }

    private void onEdit() {
        Vehicle selected = table.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert(Alert.AlertType.INFORMATION, "Редагування", "Оберіть автомобіль.");
            return;
        }
        new VehicleDialog(selected).showAndWait().ifPresent(v -> {
            fleetService.updateVehicle(v);
            refreshTable();
        });
    }

    private void onDelete() {
        Vehicle selected = table.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert(Alert.AlertType.INFORMATION, "Видалення", "Оберіть автомобіль.");
            return;
        }
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION,
                "Видалити " + selected.getBrand() + " " + selected.getModel() + "?",
                ButtonType.YES, ButtonType.NO);
        confirm.setTitle("Підтвердження");
        confirm.showAndWait()
                .filter(b -> b == ButtonType.YES)
                .ifPresent(b -> {
                    fleetService.removeVehicle(selected.getId());
                    refreshTable();
                });
    }

    private void onChangeStatus() {
        Vehicle selected = table.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert(Alert.AlertType.INFORMATION, "Статус", "Оберіть автомобіль.");
            return;
        }
        new StatusChangeDialog(selected.getStatus()).showAndWait().ifPresent(newStatus -> {
            fleetService.changeStatus(selected.getId(), newStatus);
            refreshTable();
        });
    }

    private void onSort() {
        List<Vehicle> sorted = sortAsc
                ? analysisService.sortByFuelConsumptionAsc()
                : analysisService.sortByFuelConsumptionDesc();
        sortAsc = !sortAsc;
        tableData.setAll(sorted);
    }

    private void onSearch() {
        new SearchDialog().showAndWait().ifPresent(range -> {
            List<Vehicle> results = analysisService.findBySpeedRange(range[0], range[1]);
            tableData.setAll(results);
        });
    }

    private void onAnalytics() {
        new AnalyticsDialog(analysisService, fleetService).show();
    }

    private void onSettings() {
        new FleetSettingsDialog(fleetService.getFleetSettings()).showAndWait().ifPresent(fleet -> {
            fleetService.updateFleetSettings(fleet);
            fleetNameLabel.setText(fleet.getName());
            LOG.info("Налаштування збережено.");
            refreshTable();
        });
    }

    private void showAlert(Alert.AlertType type, String title, String message) {
        Alert alert = new Alert(type, message, ButtonType.OK);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.showAndWait();
    }
}
