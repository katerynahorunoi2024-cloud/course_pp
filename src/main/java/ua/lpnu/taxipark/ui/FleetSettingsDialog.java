package ua.lpnu.taxipark.ui;

import ua.lpnu.taxipark.Generated;
import javafx.geometry.Insets;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.Spinner;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import ua.lpnu.taxipark.model.TaxiFleet;

/**
 * Діалог налаштувань таксопарку (назва та максимальний розмір парку).
 */
@Generated
public class FleetSettingsDialog extends Dialog<TaxiFleet> {

    public FleetSettingsDialog(TaxiFleet current) {
        setTitle("Налаштування таксопарку");
        setHeaderText("Параметри парку");

        ButtonType saveBtn = new ButtonType("Зберегти", ButtonBar.ButtonData.OK_DONE);
        getDialogPane().getButtonTypes().addAll(saveBtn, ButtonType.CANCEL);

        TextField nameField = new TextField(current.getName());
        Spinner<Integer> maxSpinner = new Spinner<>(1, 500, current.getMaxFleetSize(), 5);
        maxSpinner.setEditable(true);

        GridPane grid = new GridPane();
        grid.setHgap(12);
        grid.setVgap(10);
        grid.setPadding(new Insets(16));
        grid.add(new Label("Назва таксопарку:"), 0, 0);
        grid.add(nameField, 1, 0);
        grid.add(new Label("Максимальна кількість авто:"), 0, 1);
        grid.add(maxSpinner, 1, 1);

        getDialogPane().setContent(grid);

        setResultConverter(btn -> {
            if (btn == null || btn.getButtonData() != ButtonBar.ButtonData.OK_DONE) {
                return null;
            }
            return new TaxiFleet(nameField.getText().trim(), maxSpinner.getValue());
        });
    }
}
