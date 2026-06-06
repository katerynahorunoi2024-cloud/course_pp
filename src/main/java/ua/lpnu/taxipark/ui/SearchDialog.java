package ua.lpnu.taxipark.ui;

import ua.lpnu.taxipark.Generated;
import javafx.geometry.Insets;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.Spinner;
import javafx.scene.control.SpinnerValueFactory;
import javafx.scene.layout.GridPane;

/**
 * Діалог пошуку автомобілів за діапазоном максимальної швидкості.
 * Повертає масив int[2] {minSpeed, maxSpeed}.
 */
@Generated
public class SearchDialog extends Dialog<int[]> {

    public SearchDialog() {
        setTitle("Пошук за швидкістю");
        setHeaderText("Введіть діапазон максимальної швидкості (км/год)");

        ButtonType searchBtn = new ButtonType("Знайти", ButtonBar.ButtonData.OK_DONE);
        getDialogPane().getButtonTypes().addAll(searchBtn, ButtonType.CANCEL);

        Spinner<Integer> minSpinner = new Spinner<>(0, 500, 100, 10);
        minSpinner.setEditable(true);
        Spinner<Integer> maxSpinner = new Spinner<>(0, 500, 250, 10);
        maxSpinner.setEditable(true);

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(16));
        grid.add(new Label("Мінімальна швидкість:"), 0, 0);
        grid.add(minSpinner, 1, 0);
        grid.add(new Label("Максимальна швидкість:"), 0, 1);
        grid.add(maxSpinner, 1, 1);

        getDialogPane().setContent(grid);

        setResultConverter(btn -> {
            if (btn == null || btn.getButtonData() != ButtonBar.ButtonData.OK_DONE) {
                return null;
            }
            return new int[]{minSpinner.getValue(), maxSpinner.getValue()};
        });
    }
}
