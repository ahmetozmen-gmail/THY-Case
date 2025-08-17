package com.example.demo.domain.model;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Location Domain Model Tests")
class LocationTest {

    @Nested
    @DisplayName("Location Creation Tests")
    class LocationCreationTests {

        @Test
        @DisplayName("Should create valid location successfully")
        void shouldCreateValidLocationSuccessfully() {
            String locationCode = "IST";
            String name = "Istanbul";
            String country = "Turkey";
            String city = "Istanbul";

            Location location = Location.create(locationCode, name, country, city);

            assertNotNull(location);
            assertEquals("IST", location.getLocationCode());
            assertEquals("Istanbul", location.getName());
            assertEquals("Turkey", location.getCountry());
            assertEquals("Istanbul", location.getCity());
        }

        @Test
        @DisplayName("Should create location with 3-character IATA code")
        void shouldCreateLocationWithIATACode() {
            String locationCode = "ANK";
            String name = "Ankara";
            String country = "Turkey";
            String city = "Ankara";

            Location location = Location.create(locationCode, name, country, city);

            assertEquals("ANK", location.getLocationCode());
        }

        @Test
        @DisplayName("Should throw exception for null location code")
        void shouldThrowExceptionForNullLocationCode() {
            String locationCode = null;
            String name = "Istanbul";
            String country = "Turkey";
            String city = "Istanbul";

            IllegalArgumentException exception = assertThrows(
                    IllegalArgumentException.class,
                    () -> Location.create(locationCode, name, country, city)
            );
            assertEquals("Location code cannot be empty", exception.getMessage());
        }

        @Test
        @DisplayName("Should throw exception for empty location code")
        void shouldThrowExceptionForEmptyLocationCode() {
            String locationCode = "";
            String name = "Istanbul";
            String country = "Turkey";
            String city = "Istanbul";

            IllegalArgumentException exception = assertThrows(
                    IllegalArgumentException.class,
                    () -> Location.create(locationCode, name, country, city)
            );
            assertEquals("Location code cannot be empty", exception.getMessage());
        }

        @Test
        @DisplayName("Should throw exception for location code exceeding 10 characters")
        void shouldThrowExceptionForLongLocationCode() {
            String locationCode = "VERYLONGCODE";
            String name = "Istanbul";
            String country = "Turkey";
            String city = "Istanbul";

            IllegalArgumentException exception = assertThrows(
                    IllegalArgumentException.class,
                    () -> Location.create(locationCode, name, country, city)
            );
            assertEquals("Location code cannot exceed 10 characters", exception.getMessage());
        }

        @Test
        @DisplayName("Should throw exception for null name")
        void shouldThrowExceptionForNullName() {
            String locationCode = "IST";
            String name = null;
            String country = "Turkey";
            String city = "Istanbul";

            IllegalArgumentException exception = assertThrows(
                    IllegalArgumentException.class,
                    () -> Location.create(locationCode, name, country, city)
            );
            assertEquals("Location name cannot be empty", exception.getMessage());
        }

        @Test
        @DisplayName("Should throw exception for null country")
        void shouldThrowExceptionForNullCountry() {
            String locationCode = "IST";
            String name = "Istanbul";
            String country = null;
            String city = "Istanbul";

            IllegalArgumentException exception = assertThrows(
                    IllegalArgumentException.class,
                    () -> Location.create(locationCode, name, country, city)
            );
            assertEquals("Country cannot be empty", exception.getMessage());
        }

        @Test
        @DisplayName("Should throw exception for null city")
        void shouldThrowExceptionForNullCity() {
            String locationCode = "IST";
            String name = "Istanbul";
            String country = "Turkey";
            String city = null;

            IllegalArgumentException exception = assertThrows(
                    IllegalArgumentException.class,
                    () -> Location.create(locationCode, name, country, city)
            );
            assertEquals("City cannot be empty", exception.getMessage());
        }
    }

    @Nested
    @DisplayName("Location Update Tests")
    class LocationUpdateTests {

        @Test
        @DisplayName("Should update location details successfully")
        void shouldUpdateLocationDetailsSuccessfully() {
            Location location = Location.create("IST", "Istanbul", "Turkey", "Istanbul");
            String newName = "Istanbul Ataturk Airport";
            String newCountry = "Turkey";
            String newCity = "Istanbul";

            location.updateDetails(newName, newCountry, newCity);

            assertEquals("IST", location.getLocationCode());
            assertEquals("Istanbul Ataturk Airport", location.getName());
            assertEquals("Turkey", location.getCountry());
            assertEquals("Istanbul", location.getCity());
        }

        @Test
        @DisplayName("Should throw exception when updating with null name")
        void shouldThrowExceptionWhenUpdatingWithNullName() {
            Location location = Location.create("IST", "Istanbul", "Turkey", "Istanbul");

            IllegalArgumentException exception = assertThrows(
                    IllegalArgumentException.class,
                    () -> location.updateDetails(null, "Turkey", "Istanbul")
            );
            assertEquals("Location name cannot be empty", exception.getMessage());
        }
    }

    @Nested
    @DisplayName("Location Equality Tests")
    class LocationEqualityTests {

        @Test
        @DisplayName("Should be equal when location codes are same")
        void shouldBeEqualWhenLocationCodesAreSame() {
            Location location1 = Location.create("IST", "Istanbul", "Turkey", "Istanbul");
            Location location2 = Location.create("IST", "Different Name", "Different Country", "Different City");

            assertEquals(location1, location2);
            assertEquals(location1.hashCode(), location2.hashCode());
        }

        @Test
        @DisplayName("Should not be equal when location codes are different")
        void shouldNotBeEqualWhenLocationCodesAreDifferent() {
            Location location1 = Location.create("IST", "Istanbul", "Turkey", "Istanbul");
            Location location2 = Location.create("ANK", "Istanbul", "Turkey", "Istanbul");

            assertNotEquals(location1, location2);
        }

        @Test
        @DisplayName("Should not be equal to different class")
        void shouldNotBeEqualToDifferentClass() {
            Location location = Location.create("IST", "Istanbul", "Turkey", "Istanbul");
            String notLocation = "IST";

            assertNotEquals(location, notLocation);
        }
    }

}
