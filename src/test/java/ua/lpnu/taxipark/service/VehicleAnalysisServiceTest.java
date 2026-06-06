package ua.lpnu.taxipark.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import ua.lpnu.taxipark.dao.VehicleRepository;
import ua.lpnu.taxipark.model.ElectricVehicle;
import ua.lpnu.taxipark.model.Minivan;
import ua.lpnu.taxipark.model.SUV;
import ua.lpnu.taxipark.model.Sedan;
import ua.lpnu.taxipark.model.Vehicle;
import ua.lpnu.taxipark.model.VehicleStatus;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class VehicleAnalysisServiceTest {

    @Mock
    private VehicleRepository vehicleRepository;

    @InjectMocks
    private VehicleAnalysisService analysisService;

    private Sedan sedan;
    private SUV suv;
    private Minivan minivan;
    private ElectricVehicle electric;

    @BeforeEach
    void setUp() {
        sedan = new Sedan("Toyota", "Camry", 2022, "AA1111BB",
                850_000, 8.5, 200, 45_000, 450, "Комфорт");
        sedan.setId(1L);

        suv = new SUV("Toyota", "Land Cruiser", 2021, "BB2222CC",
                1_500_000, 12.0, 220, 30_000, 210, true);
        suv.setId(2L);
        suv.setStatus(VehicleStatus.ON_TRIP);

        minivan = new Minivan("Ford", "Tourneo", 2020, "CC3333DD",
                900_000, 9.5, 190, 60_000, 7, true);
        minivan.setId(3L);
        minivan.setStatus(VehicleStatus.MAINTENANCE);

        electric = new ElectricVehicle("Tesla", "Model 3", 2023, "DD4444EE",
                1_200_000, 250, 15_000, 75.0, 500);
        electric.setId(4L);
    }

    // ── sortByFuelConsumption ─────────────────────────────────────────────────

    @Test
    void sortByFuelConsumptionAsc() {
        when(vehicleRepository.findAll()).thenReturn(List.of(suv, sedan, minivan, electric));
        List<Vehicle> sorted = analysisService.sortByFuelConsumptionAsc();
        assertEquals(0.0, sorted.get(0).getFuelConsumptionL100km()); // electric first
        assertTrue(sorted.get(1).getFuelConsumptionL100km()
                <= sorted.get(2).getFuelConsumptionL100km());
    }

    @Test
    void sortByFuelConsumptionDesc() {
        when(vehicleRepository.findAll()).thenReturn(List.of(sedan, suv, minivan, electric));
        List<Vehicle> sorted = analysisService.sortByFuelConsumptionDesc();
        assertTrue(sorted.get(0).getFuelConsumptionL100km()
                >= sorted.get(1).getFuelConsumptionL100km());
    }

    // ── findBySpeedRange ──────────────────────────────────────────────────────

    @Test
    void findBySpeedRange_includesBothBounds() {
        when(vehicleRepository.findAll()).thenReturn(List.of(sedan, suv, minivan, electric));
        List<Vehicle> result = analysisService.findBySpeedRange(190, 220);
        assertEquals(3, result.size()); // sedan 200, suv 220, minivan 190
    }

    @Test
    void findBySpeedRange_emptyWhenNoMatch() {
        when(vehicleRepository.findAll()).thenReturn(List.of(sedan, suv, minivan, electric));
        List<Vehicle> result = analysisService.findBySpeedRange(300, 400);
        assertTrue(result.isEmpty());
    }

    @Test
    void findBySpeedRange_exactMatch() {
        when(vehicleRepository.findAll()).thenReturn(List.of(sedan, suv));
        List<Vehicle> result = analysisService.findBySpeedRange(200, 200);
        assertEquals(1, result.size());
        assertEquals("AA1111BB", result.get(0).getLicensePlate());
    }

    // ── findByPriceRange ──────────────────────────────────────────────────────

    @Test
    void findByPriceRange() {
        when(vehicleRepository.findAll()).thenReturn(List.of(sedan, suv, minivan, electric));
        List<Vehicle> result = analysisService.findByPriceRange(800_000, 1_000_000);
        assertEquals(2, result.size()); // sedan 850k, minivan 900k
    }

    // ── filter ────────────────────────────────────────────────────────────────

    @Test
    void filter_byType() {
        when(vehicleRepository.findAll()).thenReturn(List.of(sedan, suv, minivan, electric));
        List<Vehicle> result = analysisService.filter("Седан", null, null);
        assertEquals(1, result.size());
        assertEquals("AA1111BB", result.get(0).getLicensePlate());
    }

    @Test
    void filter_byStatus() {
        when(vehicleRepository.findAll()).thenReturn(List.of(sedan, suv, minivan, electric));
        List<Vehicle> result = analysisService.filter(null, VehicleStatus.ON_TRIP, null);
        assertEquals(1, result.size());
        assertEquals("BB2222CC", result.get(0).getLicensePlate());
    }

    @Test
    void filter_bySearch() {
        when(vehicleRepository.findAll()).thenReturn(List.of(sedan, suv, minivan, electric));
        List<Vehicle> result = analysisService.filter(null, null, "Tesla");
        assertEquals(1, result.size());
        assertEquals("DD4444EE", result.get(0).getLicensePlate());
    }

    @Test
    void filter_nullParametersReturnsAll() {
        when(vehicleRepository.findAll()).thenReturn(List.of(sedan, suv, minivan, electric));
        List<Vehicle> result = analysisService.filter(null, null, null);
        assertEquals(4, result.size());
    }

    @Test
    void filter_blankSearchReturnsAll() {
        when(vehicleRepository.findAll()).thenReturn(List.of(sedan, suv));
        List<Vehicle> result = analysisService.filter(null, null, "  ");
        assertEquals(2, result.size());
    }

    // ── averageFuelConsumption ────────────────────────────────────────────────

    @Test
    void averageFuelConsumption_excludesElectric() {
        when(vehicleRepository.findAll()).thenReturn(List.of(sedan, suv, minivan, electric));
        // (8.5 + 12.0 + 9.5) / 3 = 10.0
        assertEquals(10.0, analysisService.averageFuelConsumption(), 0.001);
    }

    @Test
    void averageFuelConsumption_allElectric() {
        when(vehicleRepository.findAll()).thenReturn(List.of(electric));
        assertEquals(0.0, analysisService.averageFuelConsumption(), 0.001);
    }

    @Test
    void averageFuelConsumption_emptyFleet() {
        when(vehicleRepository.findAll()).thenReturn(List.of());
        assertEquals(0.0, analysisService.averageFuelConsumption(), 0.001);
    }

    // ── totalFleetValue ───────────────────────────────────────────────────────

    @Test
    void totalFleetValue() {
        when(vehicleRepository.findAll()).thenReturn(List.of(sedan, suv));
        assertEquals(2_350_000.0, analysisService.totalFleetValue(), 0.01);
    }

    // ── countByStatus ─────────────────────────────────────────────────────────

    @Test
    void countByStatus() {
        when(vehicleRepository.findAll()).thenReturn(List.of(sedan, suv, minivan, electric));
        Map<VehicleStatus, Long> counts = analysisService.countByStatus();
        assertEquals(2L, counts.get(VehicleStatus.AVAILABLE));
        assertEquals(1L, counts.get(VehicleStatus.ON_TRIP));
        assertEquals(1L, counts.get(VehicleStatus.MAINTENANCE));
    }

    // ── countByType ───────────────────────────────────────────────────────────

    @Test
    void countByType() {
        when(vehicleRepository.findAll()).thenReturn(List.of(sedan, suv, minivan, electric));
        Map<String, Long> types = analysisService.countByType();
        assertEquals(1L, types.get("Седан"));
        assertEquals(1L, types.get("Позашляховик"));
        assertEquals(1L, types.get("Мінівен"));
        assertEquals(1L, types.get("Електромобіль"));
    }

    // ── topByPrice ────────────────────────────────────────────────────────────

    @Test
    void topByPrice() {
        when(vehicleRepository.findAll()).thenReturn(List.of(sedan, suv, minivan, electric));
        List<Vehicle> top = analysisService.topByPrice(2);
        assertEquals(2, top.size());
        assertEquals(1_500_000.0, top.get(0).getPriceUah(), 0.01); // SUV
        assertEquals(1_200_000.0, top.get(1).getPriceUah(), 0.01); // Electric
    }

    // ── topByMileage ──────────────────────────────────────────────────────────

    @Test
    void topByMileage() {
        when(vehicleRepository.findAll()).thenReturn(List.of(sedan, suv, minivan, electric));
        List<Vehicle> top = analysisService.topByMileage(2);
        assertEquals(2, top.size());
        assertEquals(60_000, top.get(0).getMileageKm()); // Minivan
        assertEquals(45_000, top.get(1).getMileageKm()); // Sedan
    }
}
