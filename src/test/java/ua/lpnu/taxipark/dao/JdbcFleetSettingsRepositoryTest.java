package ua.lpnu.taxipark.dao;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import ua.lpnu.taxipark.model.TaxiFleet;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.Statement;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

class JdbcFleetSettingsRepositoryTest {

    private JdbcFleetSettingsRepository repository;

    @BeforeEach
    void setUp() throws Exception {
        Connection connection = DriverManager.getConnection("jdbc:sqlite::memory:");
        try (Statement stmt = connection.createStatement()) {
            stmt.executeUpdate("""
                    CREATE TABLE fleet_settings (
                        id              INTEGER PRIMARY KEY,
                        fleet_name      TEXT    NOT NULL DEFAULT 'Мій Таксопарк',
                        max_fleet_size  INTEGER NOT NULL DEFAULT 50
                    )
                    """);
            stmt.executeUpdate(
                    "INSERT INTO fleet_settings(id, fleet_name, max_fleet_size) VALUES (1, 'Мій Таксопарк', 50)");
        }
        repository = new JdbcFleetSettingsRepository(connection);
    }

    @Test
    void loadReturnsDefaults() {
        TaxiFleet fleet = repository.load();
        assertNotNull(fleet);
        assertEquals("Мій Таксопарк", fleet.getName());
        assertEquals(50, fleet.getMaxFleetSize());
    }

    @Test
    void saveAndReload() {
        repository.save(new TaxiFleet("Зоря", 30));
        TaxiFleet loaded = repository.load();
        assertEquals("Зоря", loaded.getName());
        assertEquals(30, loaded.getMaxFleetSize());
    }

    @Test
    void upsertUpdatesExisting() {
        repository.save(new TaxiFleet("Перший", 10));
        repository.save(new TaxiFleet("Другий", 20));
        TaxiFleet loaded = repository.load();
        assertEquals("Другий", loaded.getName());
        assertEquals(20, loaded.getMaxFleetSize());
    }
}
