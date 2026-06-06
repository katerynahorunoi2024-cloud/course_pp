package ua.lpnu.taxipark.model;

import java.util.Objects;

/**
 * Налаштування таксопарку (назва та максимальна місткість парку).
 */
public class TaxiFleet {

    private String name;
    private int maxFleetSize;

    public TaxiFleet() {
        this.name = "Мій Таксопарк";
        this.maxFleetSize = 50;
    }

    public TaxiFleet(String name, int maxFleetSize) {
        this.name = name;
        this.maxFleetSize = maxFleetSize;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public int getMaxFleetSize() {
        return maxFleetSize;
    }

    public void setMaxFleetSize(int maxFleetSize) {
        this.maxFleetSize = maxFleetSize;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof TaxiFleet taxiFleet)) {
            return false;
        }
        return maxFleetSize == taxiFleet.maxFleetSize
                && Objects.equals(name, taxiFleet.name);
    }

    @Override
    public int hashCode() {
        return Objects.hash(name, maxFleetSize);
    }

    @Override
    public String toString() {
        return "TaxiFleet{name='" + name + "', maxFleetSize=" + maxFleetSize + "}";
    }
}
