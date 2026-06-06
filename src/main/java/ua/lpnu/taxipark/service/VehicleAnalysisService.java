package ua.lpnu.taxipark.service;

import ua.lpnu.taxipark.dao.VehicleRepository;
import ua.lpnu.taxipark.model.Vehicle;
import ua.lpnu.taxipark.model.VehicleStatus;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Сервіс аналізу та пошуку автомобілів.
 * Реалізує сортування, фільтрацію та аналітичні запити.
 */
public class VehicleAnalysisService {

    private final VehicleRepository vehicleRepository;

    public VehicleAnalysisService(VehicleRepository vehicleRepository) {
        this.vehicleRepository = vehicleRepository;
    }

    /**
     * Відсортувати всі автомобілі за витратою пального (від меншого до більшого).
     * Електромобілі (витрата = 0) будуть першими.
     */
    public List<Vehicle> sortByFuelConsumptionAsc() {
        return vehicleRepository.findAll().stream()
                .sorted(Comparator.comparingDouble(Vehicle::getFuelConsumptionL100km))
                .collect(Collectors.toList());
    }

    /**
     * Відсортувати всі автомобілі за витратою пального (від більшого до меншого).
     */
    public List<Vehicle> sortByFuelConsumptionDesc() {
        return vehicleRepository.findAll().stream()
                .sorted(Comparator.comparingDouble(Vehicle::getFuelConsumptionL100km).reversed())
                .collect(Collectors.toList());
    }

    /**
     * Знайти автомобілі, у яких максимальна швидкість входить у заданий діапазон.
     *
     * @param minSpeedKmh мінімальна швидкість (включно)
     * @param maxSpeedKmh максимальна швидкість (включно)
     */
    public List<Vehicle> findBySpeedRange(int minSpeedKmh, int maxSpeedKmh) {
        return vehicleRepository.findAll().stream()
                .filter(v -> v.getMaxSpeedKmh() >= minSpeedKmh
                        && v.getMaxSpeedKmh() <= maxSpeedKmh)
                .collect(Collectors.toList());
    }

    /**
     * Знайти автомобілі за ціновим діапазоном.
     */
    public List<Vehicle> findByPriceRange(double minPriceUah, double maxPriceUah) {
        return vehicleRepository.findAll().stream()
                .filter(v -> v.getPriceUah() >= minPriceUah
                        && v.getPriceUah() <= maxPriceUah)
                .collect(Collectors.toList());
    }

    /**
     * Фільтрувати за типом, статусом та підрядком у марці/моделі.
     *
     * @param type   тип (або null для всіх)
     * @param status статус (або null для всіх)
     * @param search підрядок пошуку (або порожній)
     */
    public List<Vehicle> filter(String type, VehicleStatus status, String search) {
        return vehicleRepository.findAll().stream()
                .filter(v -> type == null || v.getVehicleType().equals(type))
                .filter(v -> status == null || v.getStatus() == status)
                .filter(v -> search == null || search.isBlank()
                        || (v.getBrand() + " " + v.getModel() + " " + v.getLicensePlate())
                        .toLowerCase().contains(search.toLowerCase()))
                .collect(Collectors.toList());
    }

    /**
     * Середня витрата пального (виключаючи електромобілі).
     */
    public double averageFuelConsumption() {
        return vehicleRepository.findAll().stream()
                .filter(v -> v.getFuelConsumptionL100km() > 0)
                .mapToDouble(Vehicle::getFuelConsumptionL100km)
                .average()
                .orElse(0.0);
    }

    /**
     * Загальна вартість автопарку.
     */
    public double totalFleetValue() {
        return vehicleRepository.findAll().stream()
                .mapToDouble(Vehicle::getPriceUah)
                .sum();
    }

    /**
     * Кількість автомобілів за статусом.
     */
    public Map<VehicleStatus, Long> countByStatus() {
        return vehicleRepository.findAll().stream()
                .collect(Collectors.groupingBy(Vehicle::getStatus, Collectors.counting()));
    }

    /**
     * Кількість автомобілів за типом.
     */
    public Map<String, Long> countByType() {
        return vehicleRepository.findAll().stream()
                .collect(Collectors.groupingBy(Vehicle::getVehicleType, Collectors.counting()));
    }

    /**
     * Топ-N найдорожчих автомобілів.
     */
    public List<Vehicle> topByPrice(int n) {
        return vehicleRepository.findAll().stream()
                .sorted(Comparator.comparingDouble(Vehicle::getPriceUah).reversed())
                .limit(n)
                .collect(Collectors.toList());
    }

    /**
     * Топ-N автомобілів з найбільшим пробігом.
     */
    public List<Vehicle> topByMileage(int n) {
        return vehicleRepository.findAll().stream()
                .sorted(Comparator.comparingInt(Vehicle::getMileageKm).reversed())
                .limit(n)
                .collect(Collectors.toList());
    }
}
