package ua.lpnu.taxipark.dao;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import ua.lpnu.taxipark.model.ElectricVehicle;
import ua.lpnu.taxipark.model.Minivan;
import ua.lpnu.taxipark.model.SUV;
import ua.lpnu.taxipark.model.Sedan;
import ua.lpnu.taxipark.model.Vehicle;
import ua.lpnu.taxipark.model.VehicleStatus;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * JDBC-реалізація репозиторію автомобілів.
 * Використовує стратегію єдиної таблиці (single-table inheritance)
 * з колонкою-дискримінатором {@code discriminator}.
 */
public class JdbcVehicleRepository implements VehicleRepository {

    private static final Logger LOG = LogManager.getLogger(JdbcVehicleRepository.class);

    private final Connection connection;

    public JdbcVehicleRepository(Connection connection) {
        this.connection = connection;
    }

    @Override
    public void save(Vehicle vehicle) {
        if (vehicle.getId() == null) {
            insert(vehicle);
        } else {
            update(vehicle);
        }
    }

    private void insert(Vehicle vehicle) {
        String sql = """
                INSERT INTO vehicle (
                    discriminator, brand, model, year, license_plate,
                    price_uah, fuel_consumption, max_speed_kmh, mileage_km, status,
                    trunk_volume_liters, vehicle_class,
                    clearance_mm, has_four_wheel_drive,
                    num_seats, has_sliding_door,
                    battery_capacity_kwh, range_km
                ) VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?)
                """;
        try (PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            fillCommonParams(ps, vehicle);
            fillSpecificParams(ps, vehicle);
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    vehicle.setId(keys.getLong(1));
                }
            }
            LOG.info("Додано автомобіль: {} {}", vehicle.getBrand(), vehicle.getModel());
        } catch (SQLException e) {
            LOG.error("Помилка вставки автомобіля: {}", e.getMessage(), e);
            throw new RuntimeException(e);
        }
    }

    private void update(Vehicle vehicle) {
        String sql = """
                UPDATE vehicle SET
                    discriminator=?, brand=?, model=?, year=?, license_plate=?,
                    price_uah=?, fuel_consumption=?, max_speed_kmh=?, mileage_km=?, status=?,
                    trunk_volume_liters=?, vehicle_class=?,
                    clearance_mm=?, has_four_wheel_drive=?,
                    num_seats=?, has_sliding_door=?,
                    battery_capacity_kwh=?, range_km=?
                WHERE id=?
                """;
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            fillCommonParams(ps, vehicle);
            fillSpecificParams(ps, vehicle);
            ps.setLong(19, vehicle.getId());
            ps.executeUpdate();
            LOG.info("Оновлено автомобіль id={}", vehicle.getId());
        } catch (SQLException e) {
            LOG.error("Помилка оновлення автомобіля id={}: {}", vehicle.getId(), e.getMessage(), e);
            throw new RuntimeException(e);
        }
    }

    private void fillCommonParams(PreparedStatement ps, Vehicle v) throws SQLException {
        ps.setString(1, v.getVehicleType());
        ps.setString(2, v.getBrand());
        ps.setString(3, v.getModel());
        ps.setInt(4, v.getYear());
        ps.setString(5, v.getLicensePlate());
        ps.setDouble(6, v.getPriceUah());
        ps.setDouble(7, v.getFuelConsumptionL100km());
        ps.setInt(8, v.getMaxSpeedKmh());
        ps.setInt(9, v.getMileageKm());
        ps.setString(10, v.getStatus().name());
    }

    private void fillSpecificParams(PreparedStatement ps, Vehicle v) throws SQLException {
        if (v instanceof Sedan sedan) {
            ps.setInt(11, sedan.getTrunkVolumeLiters());
            ps.setString(12, sedan.getVehicleClass());
            ps.setNull(13, java.sql.Types.INTEGER);
            ps.setNull(14, java.sql.Types.INTEGER);
            ps.setNull(15, java.sql.Types.INTEGER);
            ps.setNull(16, java.sql.Types.INTEGER);
            ps.setNull(17, java.sql.Types.REAL);
            ps.setNull(18, java.sql.Types.INTEGER);
        } else if (v instanceof SUV suv) {
            ps.setNull(11, java.sql.Types.INTEGER);
            ps.setNull(12, java.sql.Types.VARCHAR);
            ps.setInt(13, suv.getClearanceMm());
            ps.setInt(14, suv.isHasFourWheelDrive() ? 1 : 0);
            ps.setNull(15, java.sql.Types.INTEGER);
            ps.setNull(16, java.sql.Types.INTEGER);
            ps.setNull(17, java.sql.Types.REAL);
            ps.setNull(18, java.sql.Types.INTEGER);
        } else if (v instanceof Minivan minivan) {
            ps.setNull(11, java.sql.Types.INTEGER);
            ps.setNull(12, java.sql.Types.VARCHAR);
            ps.setNull(13, java.sql.Types.INTEGER);
            ps.setNull(14, java.sql.Types.INTEGER);
            ps.setInt(15, minivan.getNumSeats());
            ps.setInt(16, minivan.isHasSlidingDoor() ? 1 : 0);
            ps.setNull(17, java.sql.Types.REAL);
            ps.setNull(18, java.sql.Types.INTEGER);
        } else if (v instanceof ElectricVehicle ev) {
            ps.setNull(11, java.sql.Types.INTEGER);
            ps.setNull(12, java.sql.Types.VARCHAR);
            ps.setNull(13, java.sql.Types.INTEGER);
            ps.setNull(14, java.sql.Types.INTEGER);
            ps.setNull(15, java.sql.Types.INTEGER);
            ps.setNull(16, java.sql.Types.INTEGER);
            ps.setDouble(17, ev.getBatteryCapacityKwh());
            ps.setInt(18, ev.getRangeKm());
        }
    }

    @Override
    public void deleteById(Long id) {
        String sql = "DELETE FROM vehicle WHERE id=?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setLong(1, id);
            ps.executeUpdate();
            LOG.info("Видалено автомобіль id={}", id);
        } catch (SQLException e) {
            LOG.error("Помилка видалення автомобіля id={}: {}", id, e.getMessage(), e);
            throw new RuntimeException(e);
        }
    }

    @Override
    public Optional<Vehicle> findById(Long id) {
        String sql = "SELECT * FROM vehicle WHERE id=?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapRow(rs));
                }
            }
        } catch (SQLException e) {
            LOG.error("Помилка пошуку автомобіля id={}: {}", id, e.getMessage(), e);
            throw new RuntimeException(e);
        }
        return Optional.empty();
    }

    @Override
    public List<Vehicle> findAll() {
        String sql = "SELECT * FROM vehicle ORDER BY id";
        List<Vehicle> result = new ArrayList<>();
        try (Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                result.add(mapRow(rs));
            }
        } catch (SQLException e) {
            LOG.error("Помилка завантаження автомобілів: {}", e.getMessage(), e);
            throw new RuntimeException(e);
        }
        return result;
    }

    @Override
    public List<Vehicle> findByStatus(VehicleStatus status) {
        String sql = "SELECT * FROM vehicle WHERE status=? ORDER BY id";
        List<Vehicle> result = new ArrayList<>();
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, status.name());
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    result.add(mapRow(rs));
                }
            }
        } catch (SQLException e) {
            LOG.error("Помилка пошуку за статусом: {}", e.getMessage(), e);
            throw new RuntimeException(e);
        }
        return result;
    }

    @Override
    public List<Vehicle> findByType(String vehicleType) {
        String sql = "SELECT * FROM vehicle WHERE discriminator=? ORDER BY id";
        List<Vehicle> result = new ArrayList<>();
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, vehicleType);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    result.add(mapRow(rs));
                }
            }
        } catch (SQLException e) {
            LOG.error("Помилка пошуку за типом: {}", e.getMessage(), e);
            throw new RuntimeException(e);
        }
        return result;
    }

    private Vehicle mapRow(ResultSet rs) throws SQLException {
        String discriminator = rs.getString("discriminator");
        Vehicle v = switch (discriminator) {
            case "Седан" -> {
                Sedan s = new Sedan();
                s.setTrunkVolumeLiters(rs.getInt("trunk_volume_liters"));
                s.setVehicleClass(rs.getString("vehicle_class"));
                yield s;
            }
            case "Позашляховик" -> {
                SUV suv = new SUV();
                suv.setClearanceMm(rs.getInt("clearance_mm"));
                suv.setHasFourWheelDrive(rs.getInt("has_four_wheel_drive") == 1);
                yield suv;
            }
            case "Мінівен" -> {
                Minivan m = new Minivan();
                m.setNumSeats(rs.getInt("num_seats"));
                m.setHasSlidingDoor(rs.getInt("has_sliding_door") == 1);
                yield m;
            }
            case "Електромобіль" -> {
                ElectricVehicle ev = new ElectricVehicle();
                ev.setBatteryCapacityKwh(rs.getDouble("battery_capacity_kwh"));
                ev.setRangeKm(rs.getInt("range_km"));
                yield ev;
            }
            default -> throw new IllegalStateException("Невідомий тип: " + discriminator);
        };
        v.setId(rs.getLong("id"));
        v.setBrand(rs.getString("brand"));
        v.setModel(rs.getString("model"));
        v.setYear(rs.getInt("year"));
        v.setLicensePlate(rs.getString("license_plate"));
        v.setPriceUah(rs.getDouble("price_uah"));
        v.setFuelConsumptionL100km(rs.getDouble("fuel_consumption"));
        v.setMaxSpeedKmh(rs.getInt("max_speed_kmh"));
        v.setMileageKm(rs.getInt("mileage_km"));
        v.setStatus(VehicleStatus.valueOf(rs.getString("status")));
        return v;
    }
}
