package ua.lpnu.taxipark.ui;

import ua.lpnu.taxipark.Generated;
import javafx.geometry.Insets;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.ComboBox;
import ua.lpnu.taxipark.model.VehicleStatus;

import javafx.scene.layout.GridPane;

/**
 * Діалог зміни статусу автомобіля.
 */
@Generated
public class StatusChangeDialog extends Dialog<VehicleStatus> {

    public StatusChangeDialog(VehicleStatus current) {
        setTitle("Змінити статус");
        setHeaderText("Оберіть новий статус автомобіля");

        ButtonType okBtn = new ButtonType("Зберегти", ButtonBar.ButtonData.OK_DONE);
        getDialogPane().getButtonTypes().addAll(okBtn, ButtonType.CANCEL);

        ComboBox<VehicleStatus> statusBox = new ComboBox<>();
        statusBox.getItems().addAll(VehicleStatus.values());
        statusBox.setValue(current);

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(16));
        grid.add(new Label("Статус:"), 0, 0);
        grid.add(statusBox, 1, 0);

        getDialogPane().setContent(grid);

        setResultConverter(btn -> {
            if (btn == null || btn.getButtonData() != ButtonBar.ButtonData.OK_DONE) {
                return null;
            }
            return statusBox.getValue();
        });
    }
}
