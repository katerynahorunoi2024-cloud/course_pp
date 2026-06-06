package ua.lpnu.taxipark.model;

/**
 * Статус автомобіля в таксопарку.
 */
public enum VehicleStatus {
    AVAILABLE("Вільний"),
    ON_TRIP("На виклику"),
    MAINTENANCE("На ТО");

    private final String displayName;

    VehicleStatus(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }

    @Override
    public String toString() {
        return displayName;
    }
}
