package com.example.demo.application.service;

import com.example.demo.domain.model.Transportation;
import com.example.demo.domain.port.LocationPort;
import com.example.demo.domain.port.TransportationPort;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("TransportationService Tests")
class TransportationServiceTest {

    @Mock
    private TransportationPort transportationPort;

    @Mock
    private LocationPort locationPort;

    private TransportationService transportationService;

    @BeforeEach
    void setUp() {
        transportationService = new TransportationService(transportationPort, locationPort);
    }

    @Nested
    @DisplayName("Save Transportation Tests")
    class SaveTransportationTests {

        @Test
        @DisplayName("Should save valid transportation successfully")
        void shouldSaveValidTransportationSuccessfully() {

            Transportation inputTransportation = Transportation.create(null, "IST", "ANK", "FLIGHT", new Integer[]{1, 2, 3});
            Transportation savedTransportation = Transportation.create(1L, "IST", "ANK", "FLIGHT", new Integer[]{1, 2, 3});

            when(locationPort.existsByLocationCode("IST")).thenReturn(true);
            when(locationPort.existsByLocationCode("ANK")).thenReturn(true);
            when(transportationPort.existsByOriginLocationCodeAndDestinationLocationCodeAndTransportationType("IST", "ANK", "FLIGHT")).thenReturn(false);
            when(transportationPort.save(any(Transportation.class))).thenReturn(savedTransportation);


            Transportation result = transportationService.saveTransportation(inputTransportation);


            assertNotNull(result);
            assertEquals("IST", result.getOriginLocationCode());
            assertEquals("ANK", result.getDestinationLocationCode());
            assertEquals("FLIGHT", result.getTransportationType());
            verify(transportationPort).save(inputTransportation);
        }

        @Test
        @DisplayName("Should throw exception for null transportation")
        void shouldThrowExceptionForNullTransportation() {

            Transportation nullTransportation = null;


            IllegalArgumentException exception = assertThrows(
                    IllegalArgumentException.class,
                    () -> transportationService.saveTransportation(nullTransportation)
            );
            assertEquals("Transportation cannot be null", exception.getMessage());
            verify(transportationPort, never()).save(any());
        }

        @Test
        @DisplayName("Should throw exception when origin location does not exist")
        void shouldThrowExceptionWhenOriginLocationDoesNotExist() {

            Transportation transportation = Transportation.create(null, "NOTFOUND", "ANK", "FLIGHT", new Integer[]{1, 2, 3});
            when(locationPort.existsByLocationCode("NOTFOUND")).thenReturn(false);


            IllegalArgumentException exception = assertThrows(
                    IllegalArgumentException.class,
                    () -> transportationService.saveTransportation(transportation)
            );
            assertEquals("Origin location does not exist: NOTFOUND", exception.getMessage());
            verify(transportationPort, never()).save(any());
        }

        @Test
        @DisplayName("Should throw exception when destination location does not exist")
        void shouldThrowExceptionWhenDestinationLocationDoesNotExist() {

            Transportation transportation = Transportation.create(null, "IST", "NOTFOUND", "FLIGHT", new Integer[]{1, 2, 3});
            when(locationPort.existsByLocationCode("IST")).thenReturn(true);
            when(locationPort.existsByLocationCode("NOTFOUND")).thenReturn(false);


            IllegalArgumentException exception = assertThrows(
                    IllegalArgumentException.class,
                    () -> transportationService.saveTransportation(transportation)
            );
            assertEquals("Destination location does not exist: NOTFOUND", exception.getMessage());
            verify(transportationPort, never()).save(any());
        }

        @Test
        @DisplayName("Should throw exception when transportation already exists")
        void shouldThrowExceptionWhenTransportationAlreadyExists() {

            Transportation transportation = Transportation.create(null, "IST", "ANK", "FLIGHT", new Integer[]{1, 2, 3});
            when(locationPort.existsByLocationCode("IST")).thenReturn(true);
            when(locationPort.existsByLocationCode("ANK")).thenReturn(true);
            when(transportationPort.existsByOriginLocationCodeAndDestinationLocationCodeAndTransportationType("IST", "ANK", "FLIGHT")).thenReturn(true);


            IllegalArgumentException exception = assertThrows(
                    IllegalArgumentException.class,
                    () -> transportationService.saveTransportation(transportation)
            );
            assertEquals("Transportation with the same origin, destination, and type already exists", exception.getMessage());
            verify(transportationPort, never()).save(any());
        }
    }

    @Nested
    @DisplayName("Get Transportation By ID Tests")
    class GetTransportationByIdTests {

        @Test
        @DisplayName("Should return transportation when found")
        void shouldReturnTransportationWhenFound() {

            Long id = 1L;
            Transportation expectedTransportation = Transportation.create(1L, "IST", "ANK", "FLIGHT", new Integer[]{1, 2, 3});
            when(transportationPort.findById(id)).thenReturn(Optional.of(expectedTransportation));


            Transportation result = transportationService.getTransportationById(id);


            assertNotNull(result);
            assertEquals(1L, result.getId());
            assertEquals("IST", result.getOriginLocationCode());
            verify(transportationPort).findById(id);
        }

        @Test
        @DisplayName("Should throw exception when transportation not found")
        void shouldThrowExceptionWhenTransportationNotFound() {

            Long id = 999L;
            when(transportationPort.findById(id)).thenReturn(Optional.empty());


            RuntimeException exception = assertThrows(
                    RuntimeException.class,
                    () -> transportationService.getTransportationById(id)
            );
            assertEquals("Transportation not found with id: 999", exception.getMessage());
            verify(transportationPort).findById(id);
        }
    }

    @Nested
    @DisplayName("Find Multi-Step Routes Tests")
    class FindMultiStepRoutesTests {

        @Test
        @DisplayName("Should find direct route")
        void shouldFindDirectRoute() {

            String origin = "IST";
            String destination = "ANK";
            LocalDate date = LocalDate.of(2024, 1, 1); // Monday = day 1
            Transportation directRoute = Transportation.create(1L, "IST", "ANK", "FLIGHT", new Integer[]{1, 2, 3});

            when(transportationPort.findDirectRoutesForDay(origin, destination, 1))
                    .thenReturn(Arrays.asList(directRoute));
            when(transportationPort.findFromOriginForDay(origin, 1))
                    .thenReturn(Arrays.asList(directRoute));


            List<List<Transportation>> result = transportationService.findMultiStepRoutes(origin, destination, date);


            assertNotNull(result);
            assertEquals(1, result.size());
            assertEquals(1, result.get(0).size());
            assertEquals("IST", result.get(0).get(0).getOriginLocationCode());
            assertEquals("ANK", result.get(0).get(0).getDestinationLocationCode());
        }

        @Test
        @DisplayName("Should find two-step route")
        void shouldFindTwoStepRoute() {

            String origin = "IST";
            String destination = "IZM";
            LocalDate date = LocalDate.of(2024, 1, 1); // Monday = day 1

            Transportation firstLeg = Transportation.create(1L, "IST", "ANK", "FLIGHT", new Integer[]{1, 2, 3});
            Transportation secondLeg = Transportation.create(2L, "ANK", "IZM", "BUS", new Integer[]{1, 2, 3});

            when(transportationPort.findDirectRoutesForDay(origin, destination, 1))
                    .thenReturn(Arrays.asList()); // No direct route
            when(transportationPort.findFromOriginForDay(origin, 1))
                    .thenReturn(Arrays.asList(firstLeg));
            when(transportationPort.findDirectRoutesForDay("ANK", destination, 1))
                    .thenReturn(Arrays.asList(secondLeg));


            List<List<Transportation>> result = transportationService.findMultiStepRoutes(origin, destination, date);


            assertNotNull(result);
            assertEquals(1, result.size());
            assertEquals(2, result.get(0).size());
            assertEquals("IST", result.get(0).get(0).getOriginLocationCode());
            assertEquals("ANK", result.get(0).get(0).getDestinationLocationCode());
            assertEquals("ANK", result.get(0).get(1).getOriginLocationCode());
            assertEquals("IZM", result.get(0).get(1).getDestinationLocationCode());
        }

        @Test
        @DisplayName("Should find routes without date filter")
        void shouldFindRoutesWithoutDateFilter() {

            String origin = "IST";
            String destination = "ANK";
            LocalDate date = null; // No date filter
            Transportation directRoute = Transportation.create(1L, "IST", "ANK", "FLIGHT", new Integer[]{1, 2, 3});

            when(transportationPort.findByOriginLocationCodeAndDestinationLocationCode(origin, destination))
                    .thenReturn(Arrays.asList(directRoute));
            when(transportationPort.findByOriginLocationCode(origin))
                    .thenReturn(Arrays.asList(directRoute));


            List<List<Transportation>> result = transportationService.findMultiStepRoutes(origin, destination, date);


            assertNotNull(result);
            assertEquals(1, result.size());
            verify(transportationPort).findByOriginLocationCodeAndDestinationLocationCode(origin, destination);
            verify(transportationPort, never()).findDirectRoutesForDay(anyString(), anyString(), anyInt());
        }
    }

    @Nested
    @DisplayName("Route Validation Tests")
    class RouteValidationTests {

        @Test
        @DisplayName("Should reject route with no flights")
        void shouldRejectRouteWithNoFlights() {

            String origin = "IST";
            String destination = "ANK";
            LocalDate date = LocalDate.of(2024, 1, 1);
            Transportation busRoute = Transportation.create(1L, "IST", "ANK", "BUS", new Integer[]{1, 2, 3});

            when(transportationPort.findDirectRoutesForDay(origin, destination, 1))
                    .thenReturn(Arrays.asList(busRoute));
            when(transportationPort.findFromOriginForDay(origin, 1))
                    .thenReturn(Arrays.asList(busRoute));


            List<List<Transportation>> result = transportationService.findMultiStepRoutes(origin, destination, date);


            assertTrue(result.isEmpty());
        }

        @Test
        @DisplayName("Should reject route with multiple flights")
        void shouldRejectRouteWithMultipleFlights() {

            String origin = "IST";
            String destination = "IZM";
            LocalDate date = LocalDate.of(2024, 1, 1);

            Transportation firstFlight = Transportation.create(1L, "IST", "ANK", "FLIGHT", new Integer[]{1, 2, 3});
            Transportation secondFlight = Transportation.create(2L, "ANK", "IZM", "FLIGHT", new Integer[]{1, 2, 3});

            when(transportationPort.findDirectRoutesForDay(origin, destination, 1))
                    .thenReturn(Arrays.asList());
            when(transportationPort.findFromOriginForDay(origin, 1))
                    .thenReturn(Arrays.asList(firstFlight));
            when(transportationPort.findDirectRoutesForDay("ANK", destination, 1))
                    .thenReturn(Arrays.asList(secondFlight));

            List<List<Transportation>> result = transportationService.findMultiStepRoutes(origin, destination, date);

            assertTrue(result.isEmpty());
        }

        @Test
        @DisplayName("Should accept valid route with one flight")
        void shouldAcceptValidRouteWithOneFlight() {

            String origin = "IST";
            String destination = "IZM";
            LocalDate date = LocalDate.of(2024, 1, 1);

            Transportation busToAirport = Transportation.create(1L, "IST", "ANK", "BUS", new Integer[]{1, 2, 3});
            Transportation flight = Transportation.create(2L, "ANK", "IZM", "FLIGHT", new Integer[]{1, 2, 3});

            when(transportationPort.findDirectRoutesForDay(origin, destination, 1))
                    .thenReturn(Arrays.asList());
            when(transportationPort.findFromOriginForDay(origin, 1))
                    .thenReturn(Arrays.asList(busToAirport));
            when(transportationPort.findDirectRoutesForDay("ANK", destination, 1))
                    .thenReturn(Arrays.asList(flight));


            List<List<Transportation>> result = transportationService.findMultiStepRoutes(origin, destination, date);


            assertFalse(result.isEmpty());
            assertEquals(1, result.size());
            assertEquals(2, result.get(0).size());
        }

        @Test
        @DisplayName("Should reject route with 2 non-flight transportation before flights")
        void shouldRejectRouteWithTwoNonFlightTransportationBeforeFlights() {

            String origin = "IST";
            String destination = "ANK";
            LocalDate date = LocalDate.of(2024, 1, 1);

            Transportation busToAirport = Transportation.create(1L, "IST", "BUR", "BUS", new Integer[]{1, 2, 3});
            Transportation busToAirport2 = Transportation.create(2L, "BUR", "IZM", "BUS", new Integer[]{1, 2, 3});
            Transportation flight = Transportation.create(3L, "IZM", "ANK", "FLIGHT", new Integer[]{1, 2, 3});

            when(transportationPort.findDirectRoutesForDay(origin, destination, 1))
                    .thenReturn(Arrays.asList());
            when(transportationPort.findFromOriginForDay(origin, 1))
                    .thenReturn(Arrays.asList(busToAirport));
            when(transportationPort.findDirectRoutesForDay("BUR", destination, 1))
                    .thenReturn(Arrays.asList());
            when(transportationPort.findFromOriginForDay("BUR", 1))
                    .thenReturn(Arrays.asList(busToAirport2));
            when(transportationPort.findDirectRoutesForDay("IZM", destination, 1))
                    .thenReturn(Arrays.asList(flight));


            List<List<Transportation>> result = transportationService.findMultiStepRoutes(origin, destination, date);


            assertTrue(result.isEmpty());
        }

    }

    @Nested
    @DisplayName("Update Transportation Tests")
    class UpdateTransportationTests {

        @Test
        @DisplayName("Should update transportation successfully")
        void shouldUpdateTransportationSuccessfully() {

            Long id = 1L;
            Transportation existingTransportation = Transportation.create(id, "IST", "ANK", "FLIGHT", new Integer[]{1, 2, 3});
            Transportation updatedTransportation = Transportation.create(id, "IST", "IZM", "BUS", new Integer[]{4, 5, 6});
            Transportation savedTransportation = Transportation.create(id, "IST", "IZM", "BUS", new Integer[]{4, 5, 6});

            when(transportationPort.findById(id)).thenReturn(Optional.of(existingTransportation));
            when(locationPort.existsByLocationCode("IST")).thenReturn(true);
            when(locationPort.existsByLocationCode("IZM")).thenReturn(true);
            when(transportationPort.save(any(Transportation.class))).thenReturn(savedTransportation);


            Transportation result = transportationService.updateTransportation(updatedTransportation);


            assertNotNull(result);
            assertEquals("IZM", result.getDestinationLocationCode());
            assertEquals("BUS", result.getTransportationType());
            verify(transportationPort).findById(id);
            verify(transportationPort).save(any(Transportation.class));
        }

        @Test
        @DisplayName("Should throw exception when transportation not found for update")
        void shouldThrowExceptionWhenTransportationNotFoundForUpdate() {

            Long id = 999L;
            Transportation updatedTransportation = Transportation.create(id, "IST", "ANK", "FLIGHT", new Integer[]{1, 2, 3});
            when(transportationPort.findById(id)).thenReturn(Optional.empty());


            RuntimeException exception = assertThrows(
                    RuntimeException.class,
                    () -> transportationService.updateTransportation(updatedTransportation)
            );
            assertEquals("Transportation not found with id: 999", exception.getMessage());
            verify(transportationPort, never()).save(any());
        }
    }

    @Nested
    @DisplayName("Delete Transportation Tests")
    class DeleteTransportationTests {

        @Test
        @DisplayName("Should delete transportation successfully")
        void shouldDeleteTransportationSuccessfully() {

            Long id = 1L;
            when(transportationPort.existsById(id)).thenReturn(true);


            boolean result = transportationService.deleteTransportation(id);


            assertTrue(result);
            verify(transportationPort).existsById(id);
            verify(transportationPort).deleteById(id);
        }

        @Test
        @DisplayName("Should throw exception when transportation not found for deletion")
        void shouldThrowExceptionWhenTransportationNotFoundForDeletion() {

            Long id = 999L;
            when(transportationPort.existsById(id)).thenReturn(false);


            RuntimeException exception = assertThrows(
                    RuntimeException.class,
                    () -> transportationService.deleteTransportation(id)
            );
            assertEquals("Transportation not found with id: 999", exception.getMessage());
            verify(transportationPort, never()).deleteById(any());
        }
    }
}
