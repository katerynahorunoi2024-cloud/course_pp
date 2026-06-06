package ua.lpnu.taxipark.model;

import java.util.Objects;

/**
 * Абстрактний базовий клас автомобіля таксопарку.
 * Реалізує спільні атрибути для всіх типів автомобілів.
 */
public abstract class Vehicle {

    private Long id;
    private String brand;
    private String model;
    private int year;
    private String licensePlate;
    private double priceUah;
    private double fuelConsumptionL100km;
    private int maxSpeedKmh;
    private int mileageKm;
    private VehicleStatus status;

    protected Vehicle() {
        this.status = VehicleStatus.AVAILABLE;
    }

    protected Vehicle(String brand, String model, int year, String licensePlate,
                      double priceUah, double fuelConsumptionL100km,
                      int maxSpeedKmh, int mileageKm) {
        this.brand = brand;
        this.model = model;
        this.year = year;
        this.licensePlate = licensePlate;
        this.priceUah = priceUah;
        this.fuelConsumptionL100km = fuelConsumptionL100km;
        this.maxSpeedKmh = maxSpeedKmh;
        this.mileageKm = mileageKm;
        this.status = VehicleStatus.AVAILABLE;
    }

    /**
     * Повертає тип автомобіля у вигляді рядка (для відображення та БД).
     */
    public abstract String getVehicleType();

    /**
     * Повертає специфічні характеристики підкласу у вигляді рядка.
     */
    public abstract String getSpecificDetails();

    // ── getters & setters ─────────────────────────────────────────────────────

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getBrand() {
        return brand;
    }

    public void setBrand(String brand) {
        this.brand = brand;
    }

    public String getModel() {
        return model;
    }

    public void setModel(String model) {
        this.model = model;
    }

    public int getYear() {
        return year;
    }

    public void setYear(int year) {
        this.year = year;
    }

    public String getLicensePlate() {
        return licensePlate;
    }

    public void setLicensePlate(String licensePlate) {
        this.licensePlate = licensePlate;
    }

    public double getPriceUah() {
        return priceUah;
    }

    public void setPriceUah(double priceUah) {
        this.priceUah = priceUah;
    }

    public double getFuelConsumptionL100km() {
        return fuelConsumptionL100km;
    }

    public void setFuelConsumptionL100km(double fuelConsumptionL100km) {
        this.fuelConsumptionL100km = fuelConsumptionL100km;
    }

    public int getMaxSpeedKmh() {
        return maxSpeedKmh;
    }

    public void setMaxSpeedKmh(int maxSpeedKmh) {
        this.maxSpeedKmh = maxSpeedKmh;
    }

    public int getMileageKm() {
        return mileageKm;
    }

    public void setMileageKm(int mileageKm) {
        this.mileageKm = mileageKm;
    }

    public VehicleStatus getStatus() {
        return status;
    }

    public void setStatus(VehicleStatus status) {
        this.status = status;
    }

    // ── equals / hashCode / toString ─────────────────────────────────────────

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Vehicle vehicle)) {
            return false;
        }
        return Objects.equals(id, vehicle.id)
                && Objects.equals(licensePlate, vehicle.licensePlate);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, licensePlate);
    }

    @Override
    public String toString() {
        return getVehicleType() + " " + brand + " " + model
                + " (" + year + "), " + licensePlate
                + ", " + String.format("%.0f", priceUah) + " грн"
                + ", " + status.getDisplayName();
    }
}
