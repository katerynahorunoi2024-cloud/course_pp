package ua.lpnu.taxipark.dao;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import ua.lpnu.taxipark.model.ElectricVehicle;
import ua.lpnu.taxipark.model.Minivan;
import ua.lpnu.taxipark.model.SUV;
import ua.lpnu.taxipark.model.Sedan;
import ua.lpnu.taxipark.model.Vehicle;
import ua.lpnu.taxipark.model.VehicleStatus;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.Statement;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class JdbcVehicleRepositoryTest {

    private JdbcVehicleRepository repository;

    @BeforeEach
    void setUp() throws Exception {
        Connection connection = DriverManager.getConnection("jdbc:sqlite::memory:");
        try (Statement stmt = connection.createStatement()) {
            stmt.executeUpdate("""
                    CREATE TABLE vehicle (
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
        }
        repository = new JdbcVehicleRepository(connection);
    }

    // ── CRUD ──────────────────────────────────────────────────────────────────

    @Test
    void insertAndFindSedan() {
        Sedan sedan = new Sedan("Toyota", "Camry", 2022, "AA1234BB",
                850_000, 8.5, 200, 45_000, 450, "Комфорт");
        repository.save(sedan);

        assertNotNull(sedan.getId());
        Optional<Vehicle> found = repository.findById(sedan.getId());
        assertTrue(found.isPresent());

        Sedan loaded = (Sedan) found.get();
        assertEquals("Toyota", loaded.getBrand());
        assertEquals("Camry", loaded.getModel());
        assertEquals(450, loaded.getTrunkVolumeLiters());
        assertEquals("Комфорт", loaded.getVehicleClass());
    }

    @Test
    void insertAndFindSUV() {
        SUV suv = new SUV("Toyota", "Land Cruiser", 2021, "BB5678CC",
                1_500_000, 12.0, 220, 30_000, 210, true);
        repository.save(suv);

        SUV loaded = (SUV) repository.findById(suv.getId()).orElseThrow();
        assertEquals(210, loaded.getClearanceMm());
        assertTrue(loaded.isHasFourWheelDrive());
    }

    @Test
    void insertAndFindMinivan() {
        Minivan minivan = new Minivan("Ford", "Tourneo", 2020, "CC9012DD",
                900_000, 9.5, 190, 60_000, 7, true);
        repository.save(minivan);

        Minivan loaded = (Minivan) repository.findById(minivan.getId()).orElseThrow();
        assertEquals(7, loaded.getNumSeats());
        assertTrue(loaded.isHasSlidingDoor());
    }

    @Test
    void insertAndFindElectricVehicle() {
        ElectricVehicle ev = new ElectricVehicle("Tesla", "Model 3", 2023, "DD3456EE",
                1_200_000, 250, 15_000, 75.0, 500);
        repository.save(ev);

        ElectricVehicle loaded = (ElectricVehicle) repository.findById(ev.getId()).orElseThrow();
        assertEquals(75.0, loaded.getBatteryCapacityKwh());
        assertEquals(500, loaded.getRangeKm());
        assertEquals(0.0, loaded.getFuelConsumptionL100km());
    }

    @Test
    void updateVehicle() {
        Sedan sedan = new Sedan("Toyota", "Camry", 2022, "AA1234BB",
                850_000, 8.5, 200, 45_000, 450, "Комфорт");
        repository.save(sedan);
        sedan.setMileageKm(60_000);
        sedan.setStatus(VehicleStatus.ON_TRIP);
        repository.save(sedan);

        Sedan updated = (Sedan) repository.findById(sedan.getId()).orElseThrow();
        assertEquals(60_000, updated.getMileageKm());
        assertEquals(VehicleStatus.ON_TRIP, updated.getStatus());
    }

    @Test
    void deleteById() {
        Sedan sedan = new Sedan("Toyota", "Camry", 2022, "AA1234BB",
                850_000, 8.5, 200, 45_000, 450, "Комфорт");
        repository.save(sedan);
        Long id = sedan.getId();

        repository.deleteById(id);
        assertFalse(repository.findById(id).isPresent());
    }

    @Test
    void findAll() {
        repository.save(new Sedan("Toyota", "Camry", 2022, "AA1111BB",
                850_000, 8.5, 200, 45_000, 450, "Комфорт"));
        repository.save(new SUV("Toyota", "RAV4", 2021, "BB2222CC",
                900_000, 9.0, 200, 20_000, 190, false));

        List<Vehicle> all = repository.findAll();
        assertEquals(2, all.size());
    }

    @Test
    void findByStatus() {
        Sedan sedan = new Sedan("Toyota", "Camry", 2022, "AA1111BB",
                850_000, 8.5, 200, 45_000, 450, "Комфорт");
        sedan.setStatus(VehicleStatus.ON_TRIP);
        repository.save(sedan);

        SUV suv = new SUV("Toyota", "RAV4", 2021, "BB2222CC",
                900_000, 9.0, 200, 20_000, 190, false);
        repository.save(suv);

        List<Vehicle> onTrip = repository.findByStatus(VehicleStatus.ON_TRIP);
        assertEquals(1, onTrip.size());
        assertEquals("AA1111BB", onTrip.get(0).getLicensePlate());
    }

    @Test
    void findByType() {
        repository.save(new Sedan("Toyota", "Camry", 2022, "AA1111BB",
                850_000, 8.5, 200, 45_000, 450, "Комфорт"));
        repository.save(new Sedan("BMW", "520d", 2021, "BB2222CC",
                1_200_000, 6.2, 240, 30_000, 530, "Бізнес"));
        repository.save(new SUV("Toyota", "RAV4", 2021, "CC3333DD",
                900_000, 9.0, 200, 20_000, 190, false));

        List<Vehicle> sedans = repository.findByType("Седан");
        assertEquals(2, sedans.size());
    }

    @Test
    void findByIdNotFound() {
        assertFalse(repository.findById(999L).isPresent());
    }

    @Test
    void polymorphicFindAll() {
        repository.save(new Sedan("A", "B", 2020, "P1111AA",
                500_000, 7.0, 180, 10_000, 400, "Економ"));
        repository.save(new ElectricVehicle("Tesla", "Y", 2023, "P2222BB",
                1_500_000, 250, 5_000, 82.0, 550));
        repository.save(new Minivan("Ford", "Galaxy", 2019, "P3333CC",
                700_000, 10.0, 180, 80_000, 7, true));
        repository.save(new SUV("Volvo", "XC90", 2022, "P4444DD",
                2_000_000, 11.0, 220, 25_000, 215, true));

        List<Vehicle> all = repository.findAll();
        assertEquals(4, all.size());
        assertTrue(all.get(0) instanceof Sedan);
        assertTrue(all.get(1) instanceof ElectricVehicle);
        assertTrue(all.get(2) instanceof Minivan);
        assertTrue(all.get(3) instanceof SUV);
    }
}
