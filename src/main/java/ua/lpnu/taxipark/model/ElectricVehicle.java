package ua.lpnu.taxipark.model;

import java.util.Objects;

/**
 * Електромобіль — транспортний засіб на електричній тязі.
 * Витрата пального = 0; замість неї — ємність АКБ та запас ходу.
 */
public class ElectricVehicle extends Vehicle {

    private double batteryCapacityKwh;
    private int rangeKm;

    public ElectricVehicle() {
        super();
        setFuelConsumptionL100km(0.0);
    }

    public ElectricVehicle(String brand, String model, int year, String licensePlate,
                           double priceUah, int maxSpeedKmh, int mileageKm,
                           double batteryCapacityKwh, int rangeKm) {
        super(brand, model, year, licensePlate, priceUah, 0.0, maxSpeedKmh, mileageKm);
        this.batteryCapacityKwh = batteryCapacityKwh;
        this.rangeKm = rangeKm;
    }

    @Override
    public String getVehicleType() {
        return "Електромобіль";
    }

    @Override
    public String getSpecificDetails() {
        return "АКБ: " + batteryCapacityKwh + " кВт·год, запас ходу: " + rangeKm + " км";
    }

    public double getBatteryCapacityKwh() {
        return batteryCapacityKwh;
    }

    public void setBatteryCapacityKwh(double batteryCapacityKwh) {
        this.batteryCapacityKwh = batteryCapacityKwh;
    }

    public int getRangeKm() {
        return rangeKm;
    }

    public void setRangeKm(int rangeKm) {
        this.rangeKm = rangeKm;
    }

    @Override
    public boolean equals(Object o) {
        if (!super.equals(o)) {
            return false;
        }
        ElectricVehicle that = (ElectricVehicle) o;
        return Double.compare(batteryCapacityKwh, that.batteryCapacityKwh) == 0
                && rangeKm == that.rangeKm;
    }

    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode(), batteryCapacityKwh, rangeKm);
    }
}
