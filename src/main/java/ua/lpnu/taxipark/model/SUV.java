package ua.lpnu.taxipark.model;

import java.util.Objects;

/**
 * Позашляховик (SUV) — автомобіль з підвищеним кліренсом.
 * Специфічні поля: кліренс та наявність повного приводу.
 */
public class SUV extends Vehicle {

    private int clearanceMm;
    private boolean hasFourWheelDrive;

    public SUV() {
        super();
    }

    public SUV(String brand, String model, int year, String licensePlate,
               double priceUah, double fuelConsumptionL100km,
               int maxSpeedKmh, int mileageKm,
               int clearanceMm, boolean hasFourWheelDrive) {
        super(brand, model, year, licensePlate, priceUah,
                fuelConsumptionL100km, maxSpeedKmh, mileageKm);
        this.clearanceMm = clearanceMm;
        this.hasFourWheelDrive = hasFourWheelDrive;
    }

    @Override
    public String getVehicleType() {
        return "Позашляховик";
    }

    @Override
    public String getSpecificDetails() {
        return "Кліренс: " + clearanceMm + " мм, 4WD: " + (hasFourWheelDrive ? "так" : "ні");
    }

    public int getClearanceMm() {
        return clearanceMm;
    }

    public void setClearanceMm(int clearanceMm) {
        this.clearanceMm = clearanceMm;
    }

    public boolean isHasFourWheelDrive() {
        return hasFourWheelDrive;
    }

    public void setHasFourWheelDrive(boolean hasFourWheelDrive) {
        this.hasFourWheelDrive = hasFourWheelDrive;
    }

    @Override
    public boolean equals(Object o) {
        if (!super.equals(o)) {
            return false;
        }
        SUV suv = (SUV) o;
        return clearanceMm == suv.clearanceMm
                && hasFourWheelDrive == suv.hasFourWheelDrive;
    }

    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode(), clearanceMm, hasFourWheelDrive);
    }
}
