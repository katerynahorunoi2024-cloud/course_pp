package ua.lpnu.taxipark.dao;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import ua.lpnu.taxipark.model.TaxiFleet;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/**
 * JDBC-реалізація репозиторію налаштувань таксопарку.
 */
public class JdbcFleetSettingsRepository implements FleetSettingsRepository {

    private static final Logger LOG = LogManager.getLogger(JdbcFleetSettingsRepository.class);

    private final Connection connection;

    public JdbcFleetSettingsRepository(Connection connection) {
        this.connection = connection;
    }

    @Override
    public TaxiFleet load() {
        String sql = "SELECT fleet_name, max_fleet_size FROM fleet_settings WHERE id=1";
        try (PreparedStatement ps = connection.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                return new TaxiFleet(rs.getString("fleet_name"), rs.getInt("max_fleet_size"));
            }
        } catch (SQLException e) {
            LOG.error("Помилка завантаження налаштувань: {}", e.getMessage(), e);
            throw new RuntimeException(e);
        }
        TaxiFleet defaults = new TaxiFleet();
        save(defaults);
        return defaults;
    }

    @Override
    public void save(TaxiFleet fleet) {
        String sql = """
                INSERT INTO fleet_settings(id, fleet_name, max_fleet_size)
                VALUES (1, ?, ?)
                ON CONFLICT(id) DO UPDATE SET
                    fleet_name=excluded.fleet_name,
                    max_fleet_size=excluded.max_fleet_size
                """;
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, fleet.getName());
            ps.setInt(2, fleet.getMaxFleetSize());
            ps.executeUpdate();
            LOG.info("Налаштування таксопарку збережено: {}", fleet.getName());
        } catch (SQLException e) {
            LOG.error("Помилка збереження налаштувань: {}", e.getMessage(), e);
            throw new RuntimeException(e);
        }
    }
}
