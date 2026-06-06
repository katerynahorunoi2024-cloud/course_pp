package ua.lpnu.taxipark;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.stage.Stage;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import ua.lpnu.taxipark.dao.DatabaseManager;
import ua.lpnu.taxipark.dao.JdbcFleetSettingsRepository;
import ua.lpnu.taxipark.dao.JdbcVehicleRepository;
import ua.lpnu.taxipark.service.FleetService;
import ua.lpnu.taxipark.service.VehicleAnalysisService;
import ua.lpnu.taxipark.ui.MainWindow;
import ua.lpnu.taxipark.util.SmtpEmailNotifier;

/**
 * Точка входу JavaFX-застосунку «Таксопарк».
 */
@Generated
public class App extends Application {

    private static final Logger LOG = LogManager.getLogger(App.class);

    @Override
    public void start(Stage primaryStage) {
        try {
            DatabaseManager dbManager = DatabaseManager.getInstance();
            // Для тестування відправки листів: встановіть змінну оточення FORCE_STARTUP_ERROR=1
            String forceErr = System.getenv("FORCE_STARTUP_ERROR");
            if (forceErr != null && (forceErr.equals("1") || forceErr.equalsIgnoreCase("true"))) {
                LOG.warn("FORCE_STARTUP_ERROR enabled — sending test alert without aborting startup.");
                SmtpEmailNotifier.sendCriticalAlert(
                        "ТЕСТОВА ПОВІДОМЛЕННЯ Таксопарку при запуску",
                        "Було виявлено тестову помилку, але застосунок продовжує роботу."
                );
            }
            JdbcVehicleRepository vehicleRepo =
                    new JdbcVehicleRepository(dbManager.getConnection());
            JdbcFleetSettingsRepository settingsRepo =
                    new JdbcFleetSettingsRepository(dbManager.getConnection());

            FleetService fleetService = new FleetService(vehicleRepo, settingsRepo);
            VehicleAnalysisService analysisService = new VehicleAnalysisService(vehicleRepo);

            MainWindow mainWindow = new MainWindow(fleetService, analysisService);
            Scene scene = mainWindow.buildScene();

            String fleetName = fleetService.getFleetSettings().getName();
            primaryStage.setTitle("🚕 " + fleetName + " — Таксопарк");
            primaryStage.setScene(scene);
            primaryStage.setMinWidth(900);
            primaryStage.setMinHeight(600);
            primaryStage.setWidth(1100);
            primaryStage.setHeight(700);

            primaryStage.setOnCloseRequest(e -> {
                dbManager.close();
                LOG.info("Застосунок завершено.");
            });

            primaryStage.show();
            LOG.info("Застосунок запущено.");
        } catch (Exception e) {
            LOG.fatal("Критична помилка при запуску застосунку", e);
            try {
                SmtpEmailNotifier.sendCriticalAlert(
                        "КРИТИЧНА ПОМИЛКА Таксопарку при запуску",
                        "Помилка при старті застосунку: " + e.getMessage()
                );
            } catch (Exception notifyEx) {
                LOG.error("Не вдалося надіслати email-повідомлення про помилку", notifyEx);
            }
            showStartupError(primaryStage, e);
        }
    }

    private void showStartupError(Stage primaryStage, Exception exception) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.initOwner(primaryStage);
        alert.setTitle("Помилка запуску");
        alert.setHeaderText("Виявлено помилку при старті застосунку");
        alert.setContentText("Текст помилки: " + exception.getMessage());
        alert.showAndWait();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
