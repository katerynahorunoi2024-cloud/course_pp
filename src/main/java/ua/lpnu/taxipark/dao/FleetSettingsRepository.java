package ua.lpnu.taxipark.dao;

import ua.lpnu.taxipark.model.TaxiFleet;

/**
 * Інтерфейс репозиторію для налаштувань таксопарку.
 */
public interface FleetSettingsRepository {

    /**
     * Завантажити налаштування (створює запис із дефолтними значеннями, якщо відсутній).
     */
    TaxiFleet load();

    /**
     * Зберегти налаштування (upsert).
     */
    void save(TaxiFleet fleet);
}
