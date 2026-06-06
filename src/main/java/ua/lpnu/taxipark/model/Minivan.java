package ua.lpnu.taxipark.model;

import java.util.Objects;

/**
 * Мінівен — автомобіль з підвищеною місткістю.
 * Специфічні поля: кількість місць та наявність розсувних дверей.
 */
public class Minivan extends Vehicle {

    private int numSeats;
    private boolean hasSlidingDoor;

    public Minivan() {
        super();
    }

    public Minivan(String brand, String model, int year, String licensePlate,
                   double priceUah, double fuelConsumptionL100km,
                   int maxSpeedKmh, int mileageKm,
                   int numSeats, boolean hasSlidingDoor) {
        super(brand, model, year, licensePlate, priceUah,
                fuelConsumptionL100km, maxSpeedKmh, mileageKm);
        this.numSeats = numSeats;
        this.hasSlidingDoor = hasSlidingDoor;
    }

    @Override
    public String getVehicleType() {
        return "Мінівен";
    }

    @Override
    public String getSpecificDetails() {
        return "Місць: " + numSeats + ", розсувні двері: " + (hasSlidingDoor ? "так" : "ні");
    }

    public int getNumSeats() {
        return numSeats;
    }

    public void setNumSeats(int numSeats) {
        this.numSeats = numSeats;
    }

    public boolean isHasSlidingDoor() {
        return hasSlidingDoor;
    }

    public void setHasSlidingDoor(boolean hasSlidingDoor) {
        this.hasSlidingDoor = hasSlidingDoor;
    }

    @Override
    public boolean equals(Object o) {
        if (!super.equals(o)) {
            return false;
        }
        Minivan minivan = (Minivan) o;
        return numSeats == minivan.numSeats
                && hasSlidingDoor == minivan.hasSlidingDoor;
    }

    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode(), numSeats, hasSlidingDoor);
    }
}
