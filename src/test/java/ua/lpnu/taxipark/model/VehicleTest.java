package ua.lpnu.taxipark.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class VehicleTest {

    // ── VehicleStatus ─────────────────────────────────────────────────────────

    @Test
    void statusDisplayNames() {
        assertEquals("Вільний", VehicleStatus.AVAILABLE.getDisplayName());
        assertEquals("На виклику", VehicleStatus.ON_TRIP.getDisplayName());
        assertEquals("На ТО", VehicleStatus.MAINTENANCE.getDisplayName());
    }

    @Test
    void statusToString() {
        assertEquals("Вільний", VehicleStatus.AVAILABLE.toString());
    }

    // ── Sedan ─────────────────────────────────────────────────────────────────

    @Test
    void sedanGetVehicleType() {
        Sedan s = buildSedan();
        assertEquals("Седан", s.getVehicleType());
    }

    @Test
    void sedanGetSpecificDetails() {
        Sedan s = buildSedan();
        String details = s.getSpecificDetails();
        assertTrue(details.contains("Комфорт"));
        assertTrue(details.contains("450 л"));
    }

    @Test
    void sedanGetters() {
        Sedan s = buildSedan();
        assertEquals("Toyota", s.getBrand());
        assertEquals("Camry", s.getModel());
        assertEquals(2022, s.getYear());
        assertEquals("AA1234BB", s.getLicensePlate());
        assertEquals(850_000.0, s.getPriceUah());
        assertEquals(8.5, s.getFuelConsumptionL100km());
        assertEquals(200, s.getMaxSpeedKmh());
        assertEquals(45_000, s.getMileageKm());
        assertEquals(VehicleStatus.AVAILABLE, s.getStatus());
        assertEquals(450, s.getTrunkVolumeLiters());
        assertEquals("Комфорт", s.getVehicleClass());
    }

    @Test
    void sedanSetters() {
        Sedan s = new Sedan();
        s.setBrand("BMW");
        s.setModel("520d");
        s.setYear(2021);
        s.setLicensePlate("BB5678CC");
        s.setPriceUah(1_200_000);
        s.setFuelConsumptionL100km(6.2);
        s.setMaxSpeedKmh(240);
        s.setMileageKm(30_000);
        s.setStatus(VehicleStatus.ON_TRIP);
        s.setTrunkVolumeLiters(530);
        s.setVehicleClass("Бізнес");

        assertEquals("BMW", s.getBrand());
        assertEquals("Бізнес", s.getVehicleClass());
        assertEquals(530, s.getTrunkVolumeLiters());
        assertEquals(VehicleStatus.ON_TRIP, s.getStatus());
    }

    @Test
    void sedanEquality() {
        Sedan s1 = buildSedan();
        s1.setId(1L);
        Sedan s2 = buildSedan();
        s2.setId(1L);
        assertEquals(s1, s2);
        assertEquals(s1.hashCode(), s2.hashCode());

        Sedan s3 = buildSedan();
        s3.setId(1L);
        s3.setTrunkVolumeLiters(500);
        assertNotEquals(s1, s3);

        Sedan s4 = buildSedan();
        s4.setId(1L);
        s4.setVehicleClass("Бізнес");
        assertNotEquals(s1, s4);

        Sedan s5 = buildSedan();
        s5.setId(2L);
        assertNotEquals(s1, s5);
    }

    @Test
    void sedanToString() {
        Sedan s = buildSedan();
        s.setId(1L);
        String str = s.toString();
        assertNotNull(str);
        assertTrue(str.contains("Toyota"));
        assertTrue(str.contains("Camry"));
    }

    // ── SUV ───────────────────────────────────────────────────────────────────

    @Test
    void suvGetVehicleType() {
        assertEquals("Позашляховик", buildSUV().getVehicleType());
    }

    @Test
    void suvGetSpecificDetails() {
        String details = buildSUV().getSpecificDetails();
        assertTrue(details.contains("210 мм"));
        assertTrue(details.contains("так"));
    }

    @Test
    void suvGetters() {
        SUV suv = buildSUV();
        assertEquals("Toyota", suv.getBrand());
        assertEquals(210, suv.getClearanceMm());
        assertTrue(suv.isHasFourWheelDrive());
    }

    @Test
    void suvSetters() {
        SUV suv = new SUV();
        suv.setClearanceMm(190);
        suv.setHasFourWheelDrive(false);
        assertEquals(190, suv.getClearanceMm());
        assertFalse(suv.isHasFourWheelDrive());
    }

    @Test
    void suvEquality() {
        SUV s1 = buildSUV();
        s1.setId(10L);
        SUV s2 = buildSUV();
        s2.setId(10L);
        assertEquals(s1, s2);
        assertEquals(s1.hashCode(), s2.hashCode());

        SUV s3 = buildSUV();
        s3.setId(10L);
        s3.setClearanceMm(150);
        assertNotEquals(s1, s3);

        SUV s4 = buildSUV();
        s4.setId(10L);
        s4.setHasFourWheelDrive(false);
        assertNotEquals(s1, s4);

        SUV s5 = buildSUV();
        s5.setId(11L);
        assertNotEquals(s1, s5);

        SUV s6 = new SUV();
        s6.setId(1L);
        s6.setBrand("Brand");
        s6.setModel("Model");
        s6.setYear(2020);
        s6.setLicensePlate("AA1111AA");
        s6.setPriceUah(500000);
        s6.setFuelConsumptionL100km(9.0);
        s6.setMaxSpeedKmh(180);
        s6.setMileageKm(10000);
        s6.setStatus(VehicleStatus.AVAILABLE);
        s6.setClearanceMm(200);
        s6.setHasFourWheelDrive(true);

        assertEquals(1L, s6.getId());
        assertEquals("Brand", s6.getBrand());
        assertEquals("Model", s6.getModel());
        assertEquals(2020, s6.getYear());
        assertEquals("AA1111AA", s6.getLicensePlate());
        assertEquals(500000.0, s6.getPriceUah());
        assertEquals(9.0, s6.getFuelConsumptionL100km());
        assertEquals(180, s6.getMaxSpeedKmh());
        assertEquals(10000, s6.getMileageKm());
        assertEquals(VehicleStatus.AVAILABLE, s6.getStatus());
        assertEquals(200, s6.getClearanceMm());
        assertTrue(s6.isHasFourWheelDrive());
        assertEquals("Позашляховик", s6.getVehicleType());
        assertTrue(s6.getSpecificDetails().contains("200 мм"));
    }

    // ── Minivan ───────────────────────────────────────────────────────────────

    @Test
    void minivanGetVehicleType() {
        assertEquals("Мінівен", buildMinivan().getVehicleType());
    }

    @Test
    void minivanGetSpecificDetails() {
        String details = buildMinivan().getSpecificDetails();
        assertTrue(details.contains("7"));
        assertTrue(details.contains("так"));
    }

    @Test
    void minivanGetters() {
        Minivan m = buildMinivan();
        assertEquals(7, m.getNumSeats());
        assertTrue(m.isHasSlidingDoor());
    }

    @Test
    void minivanSetters() {
        Minivan m = new Minivan();
        m.setNumSeats(9);
        m.setHasSlidingDoor(false);
        assertEquals(9, m.getNumSeats());
        assertFalse(m.isHasSlidingDoor());
    }

    @Test
    void minivanEquality() {
        Minivan m1 = buildMinivan();
        m1.setId(5L);
        Minivan m2 = buildMinivan();
        m2.setId(5L);
        assertEquals(m1, m2);
        assertEquals(m1.hashCode(), m2.hashCode());

        Minivan m3 = buildMinivan();
        m3.setId(5L);
        m3.setNumSeats(5);
        assertNotEquals(m1, m3);

        Minivan m4 = buildMinivan();
        m4.setId(5L);
        m4.setHasSlidingDoor(false);
        assertNotEquals(m1, m4);

        Minivan m5 = buildMinivan();
        m5.setId(6L);
        assertNotEquals(m1, m5);
    }

    // ── ElectricVehicle ───────────────────────────────────────────────────────

    @Test
    void electricGetVehicleType() {
        assertEquals("Електромобіль", buildElectric().getVehicleType());
    }

    @Test
    void electricFuelIsZero() {
        assertEquals(0.0, buildElectric().getFuelConsumptionL100km());
    }

    @Test
    void electricGetSpecificDetails() {
        String details = buildElectric().getSpecificDetails();
        assertTrue(details.contains("75.0 кВт·год"));
        assertTrue(details.contains("500 км"));
    }

    @Test
    void electricGetters() {
        ElectricVehicle ev = buildElectric();
        assertEquals(75.0, ev.getBatteryCapacityKwh());
        assertEquals(500, ev.getRangeKm());
    }

    @Test
    void electricSetters() {
        ElectricVehicle ev = new ElectricVehicle();
        ev.setBatteryCapacityKwh(100.0);
        ev.setRangeKm(600);
        assertEquals(100.0, ev.getBatteryCapacityKwh());
        assertEquals(600, ev.getRangeKm());
    }

    @Test
    void electricEquality() {
        ElectricVehicle e1 = buildElectric();
        e1.setId(7L);
        ElectricVehicle e2 = buildElectric();
        e2.setId(7L);
        assertEquals(e1, e2);
        assertEquals(e1.hashCode(), e2.hashCode());

        ElectricVehicle e3 = buildElectric();
        e3.setId(7L);
        e3.setRangeKm(300);
        assertNotEquals(e1, e3);

        ElectricVehicle e4 = buildElectric();
        e4.setId(7L);
        e4.setBatteryCapacityKwh(50.0);
        assertNotEquals(e1, e4);

        ElectricVehicle e5 = buildElectric();
        e5.setId(8L);
        assertNotEquals(e1, e5);
    }

    @Test
    void vehicleNotEqualNull() {
        assertNotEquals(null, buildSedan());
    }

    @Test
    void vehicleNotEqualDifferentClass() {
        assertNotEquals(buildSedan(), "someString");
    }

    @Test
    void vehicleSameReference() {
        Sedan s = buildSedan();
        assertEquals(s, s);
    }

    // ── Builders ──────────────────────────────────────────────────────────────

    static Sedan buildSedan() {
        return new Sedan("Toyota", "Camry", 2022, "AA1234BB",
                850_000, 8.5, 200, 45_000, 450, "Комфорт");
    }

    static SUV buildSUV() {
        return new SUV("Toyota", "Land Cruiser", 2021, "BB5678CC",
                1_500_000, 12.0, 220, 30_000, 210, true);
    }

    static Minivan buildMinivan() {
        return new Minivan("Ford", "Tourneo", 2020, "CC9012DD",
                900_000, 9.5, 190, 60_000, 7, true);
    }

    static ElectricVehicle buildElectric() {
        return new ElectricVehicle("Tesla", "Model 3", 2023, "DD3456EE",
                1_200_000, 250, 15_000, 75.0, 500);
    }
}
