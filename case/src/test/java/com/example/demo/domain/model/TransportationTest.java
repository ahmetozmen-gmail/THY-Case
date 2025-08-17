package com.example.demo.domain.model;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Transportation Domain Model Tests")
class TransportationTest {

    @Nested
    @DisplayName("Transportation Creation Tests")
    class TransportationCreationTests {

        @Test
        @DisplayName("Should create valid transportation successfully")
        void shouldCreateValidTransportationSuccessfully() {

            Long id = 1L;
            String origin = "IST";
            String destination = "ANK";
            String type = "FLIGHT";
            Integer[] operatingDays = {1, 2, 3, 4, 5};


            Transportation transportation = Transportation.create(id, origin, destination, type, operatingDays);


            assertNotNull(transportation);
            assertEquals(1L, transportation.getId());
            assertEquals("IST", transportation.getOriginLocationCode());
            assertEquals("ANK", transportation.getDestinationLocationCode());
            assertEquals("FLIGHT", transportation.getTransportationType());
            assertArrayEquals(operatingDays, transportation.getOperatingDays());
        }

        @Test
        @DisplayName("Should create transportation with all valid types")
        void shouldCreateTransportationWithAllValidTypes() {

            String[] validTypes = {"FLIGHT", "BUS", "SUBWAY", "UBER"};
            Integer[] operatingDays = {1, 2, 3};


            for (String type : validTypes) {
                assertDoesNotThrow(() ->
                        Transportation.create(1L, "IST", "ANK", type, operatingDays)
                );
            }
        }

        @Test
        @DisplayName("Should trim whitespace from inputs")
        void shouldTrimWhitespaceFromInputs() {

            String origin = "  IST  ";
            String destination = "  ANK  ";
            String type = "FLIGHT";
            Integer[] operatingDays = {1, 2, 3};


            Transportation transportation = Transportation.create(1L, origin, destination, type, operatingDays);


            assertEquals("IST", transportation.getOriginLocationCode());
            assertEquals("ANK", transportation.getDestinationLocationCode());
        }

        @Test
        @DisplayName("Should throw exception for same origin and destination")
        void shouldThrowExceptionForSameOriginAndDestination() {

            String origin = "IST";
            String destination = "IST";
            String type = "FLIGHT";
            Integer[] operatingDays = {1, 2, 3};


            IllegalArgumentException exception = assertThrows(
                    IllegalArgumentException.class,
                    () -> Transportation.create(1L, origin, destination, type, operatingDays)
            );
            assertEquals("Origin and destination cannot be the same", exception.getMessage());
        }

        @Test
        @DisplayName("Should throw exception for null origin")
        void shouldThrowExceptionForNullOrigin() {

            String origin = null;
            String destination = "ANK";
            String type = "FLIGHT";
            Integer[] operatingDays = {1, 2, 3};


            IllegalArgumentException exception = assertThrows(
                    IllegalArgumentException.class,
                    () -> Transportation.create(1L, origin, destination, type, operatingDays)
            );
            assertEquals("Origin location code cannot be empty", exception.getMessage());
        }

        @Test
        @DisplayName("Should throw exception for empty destination")
        void shouldThrowExceptionForEmptyDestination() {

            String origin = "IST";
            String destination = "";
            String type = "FLIGHT";
            Integer[] operatingDays = {1, 2, 3};


            IllegalArgumentException exception = assertThrows(
                    IllegalArgumentException.class,
                    () -> Transportation.create(1L, origin, destination, type, operatingDays)
            );
            assertEquals("Destination location code cannot be empty", exception.getMessage());
        }

        @Test
        @DisplayName("Should throw exception for invalid transportation type")
        void shouldThrowExceptionForInvalidTransportationType() {

            String origin = "IST";
            String destination = "ANK";
            String type = "INVALID_TYPE";
            Integer[] operatingDays = {1, 2, 3};


            IllegalArgumentException exception = assertThrows(
                    IllegalArgumentException.class,
                    () -> Transportation.create(1L, origin, destination, type, operatingDays)
            );
            assertEquals("Invalid transportation type. Must be FLIGHT, BUS, SUBWAY, or UBER", exception.getMessage());
        }

        @Test
        @DisplayName("Should throw exception for null operating days")
        void shouldThrowExceptionForNullOperatingDays() {

            String origin = "IST";
            String destination = "ANK";
            String type = "FLIGHT";
            Integer[] operatingDays = null;


            IllegalArgumentException exception = assertThrows(
                    IllegalArgumentException.class,
                    () -> Transportation.create(1L, origin, destination, type, operatingDays)
            );
            assertEquals("Operating days cannot be empty", exception.getMessage());
        }

        @Test
        @DisplayName("Should throw exception for empty operating days array")
        void shouldThrowExceptionForEmptyOperatingDaysArray() {

            String origin = "IST";
            String destination = "ANK";
            String type = "FLIGHT";
            Integer[] operatingDays = {};


            IllegalArgumentException exception = assertThrows(
                    IllegalArgumentException.class,
                    () -> Transportation.create(1L, origin, destination, type, operatingDays)
            );
            assertEquals("Operating days cannot be empty", exception.getMessage());
        }

        @Test
        @DisplayName("Should throw exception for null day in operating days")
        void shouldThrowExceptionForNullDayInOperatingDays() {

            String origin = "IST";
            String destination = "ANK";
            String type = "FLIGHT";
            Integer[] operatingDays = {1, null, 3};


            IllegalArgumentException exception = assertThrows(
                    IllegalArgumentException.class,
                    () -> Transportation.create(1L, origin, destination, type, operatingDays)
            );
            assertEquals("Operating day cannot be null", exception.getMessage());
        }

        @Test
        @DisplayName("Should throw exception for invalid day number")
        void shouldThrowExceptionForInvalidDayNumber() {

            String origin = "IST";
            String destination = "ANK";
            String type = "FLIGHT";
            Integer[] operatingDays = {1, 2, 8};


            IllegalArgumentException exception = assertThrows(
                    IllegalArgumentException.class,
                    () -> Transportation.create(1L, origin, destination, type, operatingDays)
            );
            assertEquals("Day must be between 1 (Monday) and 7 (Sunday)", exception.getMessage());
        }

        @Test
        @DisplayName("Should accept all valid days 1-7")
        void shouldAcceptAllValidDays() {

            String origin = "IST";
            String destination = "ANK";
            String type = "FLIGHT";
            Integer[] operatingDays = {1, 2, 3, 4, 5, 6, 7};


            assertDoesNotThrow(() ->
                    Transportation.create(1L, origin, destination, type, operatingDays)
            );
        }
    }

    @Nested
    @DisplayName("Transportation Update Tests")
    class TransportationUpdateTests {

        @Test
        @DisplayName("Should update transportation details successfully")
        void shouldUpdateTransportationDetailsSuccessfully() {

            Transportation transportation = Transportation.create(1L, "IST", "ANK", "FLIGHT", new Integer[]{1, 2, 3});
            String newOrigin = "ANK";
            String newDestination = "IZM";
            String newType = "BUS";
            Integer[] newOperatingDays = {4, 5, 6};


            transportation.updateDetails(newOrigin, newDestination, newType, newOperatingDays);


            assertEquals(1L, transportation.getId());
            assertEquals("ANK", transportation.getOriginLocationCode());
            assertEquals("IZM", transportation.getDestinationLocationCode());
            assertEquals("BUS", transportation.getTransportationType());
            assertArrayEquals(newOperatingDays, transportation.getOperatingDays());
        }

        @Test
        @DisplayName("Should throw exception when updating with same origin and destination")
        void shouldThrowExceptionWhenUpdatingWithSameOriginAndDestination() {

            Transportation transportation = Transportation.create(1L, "IST", "ANK", "FLIGHT", new Integer[]{1, 2, 3});


            IllegalArgumentException exception = assertThrows(
                    IllegalArgumentException.class,
                    () -> transportation.updateDetails("IST", "IST", "FLIGHT", new Integer[]{1, 2, 3})
            );
            assertEquals("Origin and destination cannot be the same", exception.getMessage());
        }

        @Test
        @DisplayName("Should throw exception when updating with invalid type")
        void shouldThrowExceptionWhenUpdatingWithInvalidType() {

            Transportation transportation = Transportation.create(1L, "IST", "ANK", "FLIGHT", new Integer[]{1, 2, 3});


            IllegalArgumentException exception = assertThrows(
                    IllegalArgumentException.class,
                    () -> transportation.updateDetails("IST", "IZM", "INVALID", new Integer[]{1, 2, 3})
            );
            assertEquals("Invalid transportation type. Must be FLIGHT, BUS, SUBWAY, or UBER", exception.getMessage());
        }
    }
}
