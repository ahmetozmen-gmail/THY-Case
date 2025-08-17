package com.example.demo.domain.model;

public class Location {
    private String locationCode;
    private String name;
    private String country;
    private String city;

    private Location(String locationCode, String name, String country, String city) {
        validateAndSetLocationCode(locationCode);
        validateAndSetName(name);
        validateAndSetCountry(country);
        validateAndSetCity(city);
    }

    public static Location create(String locationCode, String name, String country, String city) {
        return new Location(locationCode, name, country, city);
    }

    public String getLocationCode() {
        return locationCode;
    }

    public String getName() {
        return name;
    }

    public String getCountry() {
        return country;
    }

    public String getCity() {
        return city;
    }

    public void updateDetails(String name, String country, String city) {
        validateAndSetName(name);
        validateAndSetCountry(country);
        validateAndSetCity(city);
    }

    private void validateAndSetLocationCode(String locationCode) {
        if (locationCode == null || locationCode.trim().isEmpty()) {
            throw new IllegalArgumentException("Location code cannot be empty");
        }

        String trimmedCode = locationCode.trim();
        if (trimmedCode.length() > 10) {
            throw new IllegalArgumentException("Location code cannot exceed 10 characters");
        }

        if (trimmedCode.length() == 3 && !trimmedCode.matches("^[A-Z]{3}$")) {
            System.out.println("Warning: 3-character code '" + trimmedCode + "' should follow IATA format (3 uppercase letters)");
        }

        this.locationCode = trimmedCode;
    }

    private void validateAndSetName(String name) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Location name cannot be empty");
        }
        this.name = name.trim();
    }

    private void validateAndSetCountry(String country) {
        if (country == null || country.trim().isEmpty()) {
            throw new IllegalArgumentException("Country cannot be empty");
        }
        this.country = country.trim();
    }

    private void validateAndSetCity(String city) {
        if (city == null || city.trim().isEmpty()) {
            throw new IllegalArgumentException("City cannot be empty");
        }
        this.city = city.trim();
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        Location location = (Location) obj;
        return locationCode != null && locationCode.equals(location.locationCode);
    }

    @Override
    public int hashCode() {
        return locationCode != null ? locationCode.hashCode() : 0;
    }
}