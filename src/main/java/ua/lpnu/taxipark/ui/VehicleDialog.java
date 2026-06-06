package ua.lpnu.taxipark.ui;

import ua.lpnu.taxipark.Generated;
import javafx.geometry.Insets;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.Spinner;
import javafx.scene.control.SpinnerValueFactory;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;
import ua.lpnu.taxipark.model.ElectricVehicle;
import ua.lpnu.taxipark.model.Minivan;
import ua.lpnu.taxipark.model.SUV;
import ua.lpnu.taxipark.model.Sedan;
import ua.lpnu.taxipark.model.Vehicle;
import ua.lpnu.taxipark.model.VehicleStatus;

/**
 * Діалог додавання та редагування автомобіля.
 * Динамічно змінює специфічні поля залежно від обраного типу.
 */
@Generated
public class VehicleDialog extends Dialog<Vehicle> {

    private final Vehicle existing;

    private ComboBox<String> typeBox;
    private TextField brandField;
    private TextField modelField;
    private Spinner<Integer> yearSpinner;
    private TextField plateField;
    private TextField priceField;
    private TextField fuelField;
    private TextField speedField;
    private TextField mileageField;
    private ComboBox<VehicleStatus> statusBox;

    // Sedan
    private TextField trunkField;
    private ComboBox<String> classBox;

    // SUV
    private TextField clearanceField;
    private CheckBox fourWheelBox;

    // Minivan
    private Spinner<Integer> seatsSpinner;
    private CheckBox slidingDoorBox;

    // Electric
    private TextField batteryField;
    private TextField rangeField;

    private GridPane specificGrid;

    public VehicleDialog(Vehicle existing) {
        this.existing = existing;
        setTitle(existing == null ? "Додати автомобіль" : "Редагувати автомобіль");
        buildContent();
        setResultConverter(this::convert);
    }

    private void buildContent() {
        ButtonType saveBtn = new ButtonType("Зберегти", ButtonBar.ButtonData.OK_DONE);
        getDialogPane().getButtonTypes().addAll(saveBtn, ButtonType.CANCEL);

        // ── Common fields ──
        typeBox = new ComboBox<>();
        typeBox.getItems().addAll("Седан", "Позашляховик", "Мінівен", "Електромобіль");
        typeBox.setValue("Седан");

        brandField = new TextField();
        brandField.setPromptText("Toyota");
        modelField = new TextField();
        modelField.setPromptText("Camry");
        yearSpinner = new Spinner<>(1990, 2025, 2020);
        yearSpinner.setEditable(true);
        plateField = new TextField();
        plateField.setPromptText("AA1234BB");
        priceField = new TextField();
        priceField.setPromptText("850000");
        fuelField = new TextField();
        fuelField.setPromptText("8.5");
        speedField = new TextField();
        speedField.setPromptText("200");
        mileageField = new TextField();
        mileageField.setPromptText("50000");
        statusBox = new ComboBox<>();
        statusBox.getItems().addAll(VehicleStatus.values());
        statusBox.setValue(VehicleStatus.AVAILABLE);

        GridPane common = new GridPane();
        common.setHgap(10);
        common.setVgap(8);
        common.setPadding(new Insets(12));

        int row = 0;
        addRow(common, row++, "Тип:", typeBox);
        addRow(common, row++, "Марка:", brandField);
        addRow(common, row++, "Модель:", modelField);
        addRow(common, row++, "Рік:", yearSpinner);
        addRow(common, row++, "Номер:", plateField);
        addRow(common, row++, "Ціна (грн):", priceField);
        addRow(common, row++, "Витрата пального (л/100):", fuelField);
        addRow(common, row++, "Макс. швидкість (км/год):", speedField);
        addRow(common, row++, "Пробіг (км):", mileageField);
        addRow(common, row++, "Статус:", statusBox);

        // ── Specific fields ──
        specificGrid = new GridPane();
        specificGrid.setHgap(10);
        specificGrid.setVgap(8);
        specificGrid.setPadding(new Insets(0, 12, 12, 12));

        typeBox.setOnAction(e -> updateSpecificFields(typeBox.getValue()));
        updateSpecificFields("Седан");

        VBox content = new VBox(0, common, specificGrid);
        getDialogPane().setContent(content);

        // Pre-fill if editing
        if (existing != null) {
            prefill();
        }
    }

    private void addRow(GridPane grid, int row, String label, javafx.scene.Node control) {
        Label lbl = new Label(label);
        lbl.getStyleClass().add("form-label");
        grid.add(lbl, 0, row);
        grid.add(control, 1, row);
    }

    private void updateSpecificFields(String type) {
        specificGrid.getChildren().clear();
        boolean isElectric = "Електромобіль".equals(type);
        fuelField.setDisable(isElectric);
        if (isElectric) {
            fuelField.setText("0");
        }

        switch (type) {
            case "Седан" -> {
                trunkField = new TextField();
                trunkField.setPromptText("420");
                classBox = new ComboBox<>();
                classBox.getItems().addAll("Економ", "Комфорт", "Бізнес");
                classBox.setValue("Комфорт");
                addRow(specificGrid, 0, "Об'єм багажника (л):", trunkField);
                addRow(specificGrid, 1, "Клас автомобіля:", classBox);
            }
            case "Позашляховик" -> {
                clearanceField = new TextField();
                clearanceField.setPromptText("200");
                fourWheelBox = new CheckBox("Повний привід (4WD)");
                addRow(specificGrid, 0, "Кліренс (мм):", clearanceField);
                specificGrid.add(fourWheelBox, 1, 1);
            }
            case "Мінівен" -> {
                seatsSpinner = new Spinner<>(6, 9, 7);
                seatsSpinner.setEditable(true);
                slidingDoorBox = new CheckBox("Розсувні двері");
                addRow(specificGrid, 0, "Кількість місць:", seatsSpinner);
                specificGrid.add(slidingDoorBox, 1, 1);
            }
            case "Електромобіль" -> {
                batteryField = new TextField();
                batteryField.setPromptText("75.0");
                rangeField = new TextField();
                rangeField.setPromptText("450");
                addRow(specificGrid, 0, "Ємність АКБ (кВт·год):", batteryField);
                addRow(specificGrid, 1, "Запас ходу (км):", rangeField);
            }
            default -> { /* no extra fields */ }
        }
    }

    private void prefill() {
        typeBox.setValue(existing.getVehicleType());
        typeBox.setDisable(true);
        updateSpecificFields(existing.getVehicleType());

        brandField.setText(existing.getBrand());
        modelField.setText(existing.getModel());
        yearSpinner.getValueFactory().setValue(existing.getYear());
        plateField.setText(existing.getLicensePlate());
        priceField.setText(String.valueOf(existing.getPriceUah()));
        fuelField.setText(String.valueOf(existing.getFuelConsumptionL100km()));
        speedField.setText(String.valueOf(existing.getMaxSpeedKmh()));
        mileageField.setText(String.valueOf(existing.getMileageKm()));
        statusBox.setValue(existing.getStatus());

        switch (existing.getVehicleType()) {
            case "Седан" -> {
                Sedan s = (Sedan) existing;
                trunkField.setText(String.valueOf(s.getTrunkVolumeLiters()));
                classBox.setValue(s.getVehicleClass());
            }
            case "Позашляховик" -> {
                SUV suv = (SUV) existing;
                clearanceField.setText(String.valueOf(suv.getClearanceMm()));
                fourWheelBox.setSelected(suv.isHasFourWheelDrive());
            }
            case "Мінівен" -> {
                Minivan m = (Minivan) existing;
                seatsSpinner.getValueFactory().setValue(m.getNumSeats());
                slidingDoorBox.setSelected(m.isHasSlidingDoor());
            }
            case "Електромобіль" -> {
                ElectricVehicle ev = (ElectricVehicle) existing;
                batteryField.setText(String.valueOf(ev.getBatteryCapacityKwh()));
                rangeField.setText(String.valueOf(ev.getRangeKm()));
            }
            default -> { /* no specific fields */ }
        }
    }

    private Vehicle convert(ButtonType btn) {
        if (btn == null || btn.getButtonData() != ButtonBar.ButtonData.OK_DONE) {
            return null;
        }
        try {
            String type = typeBox.getValue();
            String brand = brandField.getText().trim();
            String model = modelField.getText().trim();
            int year = yearSpinner.getValue();
            String plate = plateField.getText().trim().toUpperCase();
            double price = Double.parseDouble(priceField.getText().trim());
            double fuel = Double.parseDouble(fuelField.getText().trim());
            int speed = Integer.parseInt(speedField.getText().trim());
            int mileage = Integer.parseInt(mileageField.getText().trim());
            VehicleStatus status = statusBox.getValue();

            Vehicle v = switch (type) {
                case "Седан" -> new Sedan(brand, model, year, plate, price, fuel, speed, mileage,
                        Integer.parseInt(trunkField.getText().trim()),
                        classBox.getValue());
                case "Позашляховик" -> new SUV(brand, model, year, plate, price, fuel, speed, mileage,
                        Integer.parseInt(clearanceField.getText().trim()),
                        fourWheelBox.isSelected());
                case "Мінівен" -> new Minivan(brand, model, year, plate, price, fuel, speed, mileage,
                        seatsSpinner.getValue(),
                        slidingDoorBox.isSelected());
                case "Електромобіль" -> new ElectricVehicle(brand, model, year, plate, price, speed, mileage,
                        Double.parseDouble(batteryField.getText().trim()),
                        Integer.parseInt(rangeField.getText().trim()));
                default -> throw new IllegalStateException("Невідомий тип: " + type);
            };
            v.setStatus(status);
            if (existing != null) {
                v.setId(existing.getId());
            }
            return v;
        } catch (NumberFormatException ex) {
            javafx.scene.control.Alert alert = new javafx.scene.control.Alert(
                    javafx.scene.control.Alert.AlertType.ERROR,
                    "Некоректні числові значення. Перевірте поля.",
                    javafx.scene.control.ButtonType.OK);
            alert.setTitle("Помилка");
            alert.setHeaderText(null);
            alert.showAndWait();
            return null;
        }
    }
}
