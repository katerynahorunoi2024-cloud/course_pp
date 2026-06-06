package ua.lpnu.taxipark.service;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import ua.lpnu.taxipark.dao.FleetSettingsRepository;
import ua.lpnu.taxipark.dao.VehicleRepository;
import ua.lpnu.taxipark.model.TaxiFleet;
import ua.lpnu.taxipark.model.Vehicle;
import ua.lpnu.taxipark.model.VehicleStatus;

import java.util.List;
import java.util.Optional;

/**
 * Сервіс керування таксопарком.
 * Відповідає за CRUD-операції з автомобілями та налаштування парку.
 */
public class FleetService {

    private static final Logger LOG = LogManager.getLogger(FleetService.class);

    private final VehicleRepository vehicleRepository;
    private final FleetSettingsRepository settingsRepository;

    public FleetService(VehicleRepository vehicleRepository,
                        FleetSettingsRepository settingsRepository) {
        this.vehicleRepository = vehicleRepository;
        this.settingsRepository = settingsRepository;
    }

    /**
     * Додати новий автомобіль до парку.
     *
     * @throws IllegalStateException якщо парк переповнений
     */
    public void addVehicle(Vehicle vehicle) {
        TaxiFleet settings = settingsRepository.load();
        int currentCount = vehicleRepository.findAll().size();
        if (currentCount >= settings.getMaxFleetSize()) {
            LOG.warn("Парк переповнений ({}/{})", currentCount, settings.getMaxFleetSize());
            throw new IllegalStateException(
                    "Парк переповнений: досягнуто ліміту " + settings.getMaxFleetSize() + " автомобілів");
        }
        vehicleRepository.save(vehicle);
        LOG.info("Автомобіль '{}' доданий до парку", vehicle.getLicensePlate());
    }

    /**
     * Оновити дані автомобіля.
     */
    public void updateVehicle(Vehicle vehicle) {
        vehicleRepository.save(vehicle);
        LOG.info("Оновлено автомобіль id={}", vehicle.getId());
    }

    /**
     * Видалити автомобіль за ідентифікатором.
     */
    public void removeVehicle(Long id) {
        vehicleRepository.deleteById(id);
        LOG.info("Видалено автомобіль id={}", id);
    }

    /**
     * Отримати всі автомобілі парку.
     */
    public List<Vehicle> listAll() {
        return vehicleRepository.findAll();
    }

    /**
     * Знайти автомобіль за ідентифікатором.
     */
    public Optional<Vehicle> findById(Long id) {
        return vehicleRepository.findById(id);
    }

    /**
     * Змінити статус автомобіля.
     */
    public void changeStatus(Long id, VehicleStatus newStatus) {
        vehicleRepository.findById(id).ifPresent(v -> {
            VehicleStatus old = v.getStatus();
            v.setStatus(newStatus);
            vehicleRepository.save(v);
            LOG.info("Статус авто id={} змінено: {} → {}", id, old, newStatus);
        });
    }

    /**
     * Підрахувати загальну вартість автопарку.
     */
    public double calculateTotalFleetValue() {
        return vehicleRepository.findAll().stream()
                .mapToDouble(Vehicle::getPriceUah)
                .sum();
    }

    /**
     * Отримати налаштування таксопарку.
     */
    public TaxiFleet getFleetSettings() {
        return settingsRepository.load();
    }

    /**
     * Оновити налаштування таксопарку.
     */
    public void updateFleetSettings(TaxiFleet fleet) {
        settingsRepository.save(fleet);
        LOG.info("Налаштування парку оновлено: {}", fleet.getName());
    }
}
