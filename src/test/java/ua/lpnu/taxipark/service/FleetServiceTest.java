package ua.lpnu.taxipark.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import ua.lpnu.taxipark.dao.FleetSettingsRepository;
import ua.lpnu.taxipark.dao.VehicleRepository;
import ua.lpnu.taxipark.model.Sedan;
import ua.lpnu.taxipark.model.TaxiFleet;
import ua.lpnu.taxipark.model.Vehicle;
import ua.lpnu.taxipark.model.VehicleStatus;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class FleetServiceTest {

    @Mock
    private VehicleRepository vehicleRepository;

    @Mock
    private FleetSettingsRepository settingsRepository;

    @InjectMocks
    private FleetService fleetService;

    private Sedan sedan;
    private TaxiFleet settings;

    @BeforeEach
    void setUp() {
        sedan = new Sedan("Toyota", "Camry", 2022, "AA1234BB",
                850_000, 8.5, 200, 45_000, 450, "Комфорт");
        sedan.setId(1L);
        settings = new TaxiFleet("Тест", 50);
    }

    // ── addVehicle ────────────────────────────────────────────────────────────

    @Test
    void addVehicle_savesWhenCapacityNotReached() {
        when(settingsRepository.load()).thenReturn(settings);
        when(vehicleRepository.findAll()).thenReturn(List.of());
        doNothing().when(vehicleRepository).save(any());

        fleetService.addVehicle(sedan);

        verify(vehicleRepository, times(1)).save(sedan);
    }

    @Test
    void addVehicle_throwsWhenFull() {
        TaxiFleet smallFleet = new TaxiFleet("Малий", 1);
        when(settingsRepository.load()).thenReturn(smallFleet);
        when(vehicleRepository.findAll()).thenReturn(List.of(sedan));

        assertThrows(IllegalStateException.class, () -> fleetService.addVehicle(sedan));
        verify(vehicleRepository, never()).save(any());
    }

    // ── updateVehicle ─────────────────────────────────────────────────────────

    @Test
    void updateVehicle_delegatesToRepository() {
        doNothing().when(vehicleRepository).save(sedan);
        fleetService.updateVehicle(sedan);
        verify(vehicleRepository, times(1)).save(sedan);
    }

    // ── removeVehicle ─────────────────────────────────────────────────────────

    @Test
    void removeVehicle_delegatesToRepository() {
        doNothing().when(vehicleRepository).deleteById(1L);
        fleetService.removeVehicle(1L);
        verify(vehicleRepository, times(1)).deleteById(1L);
    }

    // ── listAll ───────────────────────────────────────────────────────────────

    @Test
    void listAll_returnsAll() {
        when(vehicleRepository.findAll()).thenReturn(List.of(sedan));
        List<Vehicle> result = fleetService.listAll();
        assertEquals(1, result.size());
        assertEquals(sedan, result.get(0));
    }

    // ── findById ──────────────────────────────────────────────────────────────

    @Test
    void findById_found() {
        when(vehicleRepository.findById(1L)).thenReturn(Optional.of(sedan));
        Optional<Vehicle> result = fleetService.findById(1L);
        assertTrue(result.isPresent());
        assertEquals(sedan, result.get());
    }

    @Test
    void findById_notFound() {
        when(vehicleRepository.findById(999L)).thenReturn(Optional.empty());
        assertTrue(fleetService.findById(999L).isEmpty());
    }

    // ── changeStatus ──────────────────────────────────────────────────────────

    @Test
    void changeStatus_updatesStatus() {
        when(vehicleRepository.findById(1L)).thenReturn(Optional.of(sedan));
        doNothing().when(vehicleRepository).save(any());

        fleetService.changeStatus(1L, VehicleStatus.ON_TRIP);

        assertEquals(VehicleStatus.ON_TRIP, sedan.getStatus());
        verify(vehicleRepository, times(1)).save(sedan);
    }

    @Test
    void changeStatus_doesNothingIfNotFound() {
        when(vehicleRepository.findById(999L)).thenReturn(Optional.empty());
        fleetService.changeStatus(999L, VehicleStatus.ON_TRIP);
        verify(vehicleRepository, never()).save(any());
    }

    // ── calculateTotalFleetValue ──────────────────────────────────────────────

    @Test
    void calculateTotalFleetValue_sumsPrices() {
        Sedan sedan2 = new Sedan("BMW", "520d", 2021, "BB2222CC",
                1_200_000, 6.2, 240, 30_000, 530, "Бізнес");
        sedan2.setId(2L);
        when(vehicleRepository.findAll()).thenReturn(List.of(sedan, sedan2));

        double total = fleetService.calculateTotalFleetValue();
        assertEquals(2_050_000.0, total, 0.01);
    }

    @Test
    void calculateTotalFleetValue_emptyFleet() {
        when(vehicleRepository.findAll()).thenReturn(List.of());
        assertEquals(0.0, fleetService.calculateTotalFleetValue(), 0.01);
    }

    // ── getFleetSettings / updateFleetSettings ────────────────────────────────

    @Test
    void getFleetSettings_returnsFromRepository() {
        when(settingsRepository.load()).thenReturn(settings);
        TaxiFleet loaded = fleetService.getFleetSettings();
        assertEquals("Тест", loaded.getName());
    }

    @Test
    void updateFleetSettings_delegatesToRepository() {
        doNothing().when(settingsRepository).save(settings);
        fleetService.updateFleetSettings(settings);
        verify(settingsRepository, times(1)).save(settings);
    }
}
