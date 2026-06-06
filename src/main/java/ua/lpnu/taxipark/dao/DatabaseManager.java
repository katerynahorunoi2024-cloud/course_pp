package ua.lpnu.taxipark.dao;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import ua.lpnu.taxipark.util.SmtpEmailNotifier;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * Singleton для управління з'єднанням з SQLite та ініціалізацією схеми БД.
 */
public final class DatabaseManager {

    private static final Logger LOG = LogManager.getLogger(DatabaseManager.class);
    private static final String DB_URL = "jdbc:sqlite:taxi_park.db";

    private static DatabaseManager instance;
    private Connection connection;

    private DatabaseManager() {
        try {
            connection = DriverManager.getConnection(DB_URL);
            connection.setAutoCommit(true);
            initSchema();
            LOG.info("База даних ініціалізована: {}", DB_URL);
        } catch (SQLException e) {
            LOG.fatal("Неможливо відкрити базу даних: {}", e.getMessage(), e);
            SmtpEmailNotifier.sendCriticalAlert(
                    "КРИТИЧНА ПОМИЛКА БД",
                    "Не вдалося підключитися до SQLite: " + e.getMessage()
            );
            throw new RuntimeException("Помилка ініціалізації БД", e);
        }
    }

    public static synchronized DatabaseManager getInstance() {
        if (instance == null) {
            instance = new DatabaseManager();
        }
        return instance;
    }

    public Connection getConnection() {
        return connection;
    }

    private void initSchema() throws SQLException {
        try (Statement stmt = connection.createStatement()) {
            stmt.executeUpdate("""
                    CREATE TABLE IF NOT EXISTS vehicle (
                        id                    INTEGER PRIMARY KEY AUTOINCREMENT,
                        discriminator         TEXT    NOT NULL,
                        brand                 TEXT    NOT NULL,
                        model                 TEXT    NOT NULL,
                        year                  INTEGER NOT NULL,
                        license_plate         TEXT    NOT NULL UNIQUE,
                        price_uah             REAL    NOT NULL,
                        fuel_consumption      REAL    NOT NULL DEFAULT 0.0,
                        max_speed_kmh         INTEGER NOT NULL,
                        mileage_km            INTEGER NOT NULL DEFAULT 0,
                        status                TEXT    NOT NULL DEFAULT 'AVAILABLE',
                        trunk_volume_liters   INTEGER,
                        vehicle_class         TEXT,
                        clearance_mm          INTEGER,
                        has_four_wheel_drive  INTEGER,
                        num_seats             INTEGER,
                        has_sliding_door      INTEGER,
                        battery_capacity_kwh  REAL,
                        range_km              INTEGER
                    )
                    """);

            stmt.executeUpdate("""
                    CREATE TABLE IF NOT EXISTS fleet_settings (
                        id              INTEGER PRIMARY KEY,
                        fleet_name      TEXT    NOT NULL DEFAULT 'Мій Таксопарк',
                        max_fleet_size  INTEGER NOT NULL DEFAULT 50
                    )
                    """);

            stmt.executeUpdate("""
                    INSERT OR IGNORE INTO fleet_settings(id, fleet_name, max_fleet_size)
                    VALUES (1, 'Мій Таксопарк', 50)
                    """);
        }
    }

    /** Закриває з'єднання з БД. */
    public void close() {
        try {
            if (connection != null && !connection.isClosed()) {
                connection.close();
                LOG.info("З'єднання з БД закрито.");
            }
        } catch (SQLException e) {
            LOG.error("Помилка при закритті БД: {}", e.getMessage(), e);
        }
    }
}
