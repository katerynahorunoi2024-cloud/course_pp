package ua.lpnu.taxipark.model;

import java.util.Objects;

/**
 * Легковий автомобіль класу «Седан».
 * Має специфічні поля: об'єм багажника та клас автомобіля.
 */
public class Sedan extends Vehicle {

    private int trunkVolumeLiters;
    private String vehicleClass;

    public Sedan() {
        super();
    }

    public Sedan(String brand, String model, int year, String licensePlate,
                 double priceUah, double fuelConsumptionL100km,
                 int maxSpeedKmh, int mileageKm,
                 int trunkVolumeLiters, String vehicleClass) {
        super(brand, model, year, licensePlate, priceUah,
                fuelConsumptionL100km, maxSpeedKmh, mileageKm);
        this.trunkVolumeLiters = trunkVolumeLiters;
        this.vehicleClass = vehicleClass;
    }

    @Override
    public String getVehicleType() {
        return "Седан";
    }

    @Override
    public String getSpecificDetails() {
        return "Клас: " + vehicleClass + ", багажник: " + trunkVolumeLiters + " л";
    }

    public int getTrunkVolumeLiters() {
        return trunkVolumeLiters;
    }

    public void setTrunkVolumeLiters(int trunkVolumeLiters) {
        this.trunkVolumeLiters = trunkVolumeLiters;
    }

    public String getVehicleClass() {
        return vehicleClass;
    }

    public void setVehicleClass(String vehicleClass) {
        this.vehicleClass = vehicleClass;
    }

    @Override
    public boolean equals(Object o) {
        if (!super.equals(o)) {
            return false;
        }
        Sedan sedan = (Sedan) o;
        return trunkVolumeLiters == sedan.trunkVolumeLiters
                && Objects.equals(vehicleClass, sedan.vehicleClass);
    }

    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode(), trunkVolumeLiters, vehicleClass);
    }
}
