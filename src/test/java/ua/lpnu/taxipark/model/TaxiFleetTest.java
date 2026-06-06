package ua.lpnu.taxipark.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

class TaxiFleetTest {

    @Test
    void defaultConstructor() {
        TaxiFleet fleet = new TaxiFleet();
        assertEquals("Мій Таксопарк", fleet.getName());
        assertEquals(50, fleet.getMaxFleetSize());
    }

    @Test
    void paramConstructor() {
        TaxiFleet fleet = new TaxiFleet("Зоря", 30);
        assertEquals("Зоря", fleet.getName());
        assertEquals(30, fleet.getMaxFleetSize());
    }

    @Test
    void setters() {
        TaxiFleet fleet = new TaxiFleet();
        fleet.setName("Тест");
        fleet.setMaxFleetSize(25);
        assertEquals("Тест", fleet.getName());
        assertEquals(25, fleet.getMaxFleetSize());
    }

    @Test
    void equalSameValues() {
        TaxiFleet f1 = new TaxiFleet("Зоря", 30);
        TaxiFleet f2 = new TaxiFleet("Зоря", 30);
        assertEquals(f1, f2);
        assertEquals(f1.hashCode(), f2.hashCode());
    }

    @Test
    void notEqualDifferentName() {
        TaxiFleet f1 = new TaxiFleet("Зоря", 30);
        TaxiFleet f2 = new TaxiFleet("Інший", 30);
        assertNotEquals(f1, f2);
    }

    @Test
    void notEqualDifferentSize() {
        TaxiFleet f1 = new TaxiFleet("Зоря", 30);
        TaxiFleet f2 = new TaxiFleet("Зоря", 40);
        assertNotEquals(f1, f2);
    }

    @Test
    void notEqualNull() {
        TaxiFleet fleet = new TaxiFleet("Зоря", 30);
        assertNotEquals(null, fleet);
    }

    @Test
    void sameReference() {
        TaxiFleet fleet = new TaxiFleet("Зоря", 30);
        assertEquals(fleet, fleet);
    }

    @Test
    void toStringContainsName() {
        TaxiFleet fleet = new TaxiFleet("Зоря", 30);
        String str = fleet.toString();
        assertNotNull(str);
        assert str.contains("Зоря");
    }
}
