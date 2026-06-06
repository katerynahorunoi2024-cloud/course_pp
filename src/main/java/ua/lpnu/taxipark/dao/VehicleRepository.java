package ua.lpnu.taxipark.dao;

import ua.lpnu.taxipark.model.Vehicle;
import ua.lpnu.taxipark.model.VehicleStatus;

import java.util.List;
import java.util.Optional;

/**
 * Інтерфейс репозиторію для операцій з автомобілями.
 */
public interface VehicleRepository {

    /**
     * Зберегти новий або оновити існуючий автомобіль.
     * Якщо {@code vehicle.getId() == null} — вставка, інакше — оновлення.
     */
    void save(Vehicle vehicle);

    /**
     * Видалити автомобіль за ідентифікатором.
     */
    void deleteById(Long id);

    /**
     * Знайти автомобіль за ідентифікатором.
     */
    Optional<Vehicle> findById(Long id);

    /**
     * Отримати всі автомобілі.
     */
    List<Vehicle> findAll();

    /**
     * Знайти автомобілі за статусом.
     */
    List<Vehicle> findByStatus(VehicleStatus status);

    /**
     * Знайти автомобілі за типом (назвою підкласу).
     */
    List<Vehicle> findByType(String vehicleType);
}
