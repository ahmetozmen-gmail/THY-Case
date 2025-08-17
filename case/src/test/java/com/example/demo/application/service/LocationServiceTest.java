package com.example.demo.application.service;

import com.example.demo.domain.model.Location;
import com.example.demo.domain.port.LocationPort;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("LocationService Tests")
class LocationServiceTest {

    @Mock
    private LocationPort locationPort;

    private LocationService locationService;

    @BeforeEach
    void setUp() {
        locationService = new LocationService(locationPort);
    }

    @Nested
    @DisplayName("Create Location Tests")
    class CreateLocationTests {

        @Test
        @DisplayName("Should create valid location successfully")
        void shouldCreateValidLocationSuccessfully() {
            Location inputLocation = Location.create("IST", "Istanbul", "Turkey", "Istanbul");
            Location savedLocation = Location.create("IST", "Istanbul", "Turkey", "Istanbul");
            when(locationPort.save(any(Location.class))).thenReturn(savedLocation);

            Location result = locationService.createLocation(inputLocation);

            assertNotNull(result);
            assertEquals("IST", result.getLocationCode());
            assertEquals("Istanbul", result.getName());
            verify(locationPort).save(inputLocation);
        }


    }

    @Nested
    @DisplayName("Get All Locations Tests")
    class GetAllLocationsTests {

        @Test
        @DisplayName("Should return all locations")
        void shouldReturnAllLocations() {
            List<Location> expectedLocations = Arrays.asList(
                    Location.create("IST", "Istanbul", "Turkey", "Istanbul"),
                    Location.create("ANK", "Ankara", "Turkey", "Ankara"),
                    Location.create("IZM", "Izmir", "Turkey", "Izmir")
            );
            when(locationPort.findAll()).thenReturn(expectedLocations);

            List<Location> result = locationService.getAllLocations();

            assertNotNull(result);
            assertEquals(3, result.size());
            assertEquals("IST", result.get(0).getLocationCode());
            assertEquals("ANK", result.get(1).getLocationCode());
            assertEquals("IZM", result.get(2).getLocationCode());
            verify(locationPort).findAll();
        }

    }

    @Nested
    @DisplayName("Update Location Tests")
    class UpdateLocationTests {

        @Test
        @DisplayName("Should update existing location successfully")
        void shouldUpdateExistingLocationSuccessfully() {
            String locationCode = "IST";
            Location existingLocation = Location.create("IST", "Istanbul", "Turkey", "Istanbul");
            Location updatedLocationData = Location.create("IST", "Istanbul Ataturk", "Turkey", "Istanbul");
            Location savedLocation = Location.create("IST", "Istanbul Ataturk", "Turkey", "Istanbul");

            when(locationPort.findByLocationCode(locationCode)).thenReturn(Optional.of(existingLocation));
            when(locationPort.save(any(Location.class))).thenReturn(savedLocation);

            Location result = locationService.updateLocation(locationCode, updatedLocationData);

            assertNotNull(result);
            assertEquals("IST", result.getLocationCode());
            assertEquals("Istanbul Ataturk", result.getName());
            verify(locationPort).findByLocationCode(locationCode);
            verify(locationPort).save(any(Location.class));
        }

        @Test
        @DisplayName("Should throw exception when location not found for update")
        void shouldThrowExceptionWhenLocationNotFoundForUpdate() {
            String locationCode = "NOTFOUND";
            Location updatedLocationData = Location.create("NOTFOUND", "Updated Name", "Turkey", "Istanbul");
            when(locationPort.findByLocationCode(locationCode)).thenReturn(Optional.empty());

            RuntimeException exception = assertThrows(
                    RuntimeException.class,
                    () -> locationService.updateLocation(locationCode, updatedLocationData)
            );
            assertEquals("Location not found with code: NOTFOUND", exception.getMessage());
            verify(locationPort).findByLocationCode(locationCode);
            verify(locationPort, never()).save(any());
        }
    }

    @Nested
    @DisplayName("Delete Location Tests")
    class DeleteLocationTests {

        @Test
        @DisplayName("Should delete existing location successfully")
        void shouldDeleteExistingLocationSuccessfully() {
            String locationCode = "IST";
            when(locationPort.existsByLocationCode(locationCode)).thenReturn(true);

            boolean result = locationService.deleteLocation(locationCode);

            assertTrue(result);
            verify(locationPort).existsByLocationCode(locationCode);
            verify(locationPort).deleteById(locationCode);
        }

        @Test
        @DisplayName("Should throw exception when location not found for deletion")
        void shouldThrowExceptionWhenLocationNotFoundForDeletion() {
            String locationCode = "NOTFOUND";
            when(locationPort.existsByLocationCode(locationCode)).thenReturn(false);

            RuntimeException exception = assertThrows(
                    RuntimeException.class,
                    () -> locationService.deleteLocation(locationCode)
            );
            assertEquals("Location not found with code: NOTFOUND", exception.getMessage());
            verify(locationPort).existsByLocationCode(locationCode);
            verify(locationPort, never()).deleteById(any());
        }
    }
}
