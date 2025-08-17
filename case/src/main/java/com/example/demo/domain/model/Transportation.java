package com.example.demo.domain.model;

import java.util.Arrays;

public class Transportation {
    private Long id;
    private String originLocationCode;
    private String destinationLocationCode;
    private String transportationType;
    private Integer[] operatingDays;

    private Transportation(Long id, String originLocationCode, String destinationLocationCode,
                           String transportationType, Integer[] operatingDays) {

        validateOriginAndDestination(originLocationCode, destinationLocationCode);
        setId(id);
        validateAndSetOriginLocationCode(originLocationCode);
        validateAndSetDestinationLocationCode(destinationLocationCode);
        validateAndSetTransportationType(transportationType);
        validateAndSetOperatingDays(operatingDays);
    }

    public static Transportation create(Long id, String originLocationCode, String destinationLocationCode,
                                        String transportationType, Integer[] operatingDays) {
        return new Transportation(id, originLocationCode, destinationLocationCode, transportationType, operatingDays);
    }

    public Long getId() {
        return id;
    }

    public String getOriginLocationCode() {
        return originLocationCode;
    }

    public String getDestinationLocationCode() {
        return destinationLocationCode;
    }

    public String getTransportationType() {
        return transportationType;
    }

    public Integer[] getOperatingDays() {
        return operatingDays;
    }

    public void updateDetails(String originLocationCode, String destinationLocationCode, String transportationType, Integer[] operatingDays) {
        validateOriginAndDestination(originLocationCode, destinationLocationCode);
        validateAndSetOriginLocationCode(originLocationCode);
        validateAndSetDestinationLocationCode(destinationLocationCode);
        validateAndSetTransportationType(transportationType);
        validateAndSetOperatingDays(operatingDays);
    }

    private void setId(Long id) {
        this.id = id;
    }

    private void validateOriginAndDestination(String originLocationCode, String destinationLocationCode) {
        if (originLocationCode != null && destinationLocationCode != null &&
                originLocationCode.trim().equals(destinationLocationCode.trim())) {
            throw new IllegalArgumentException("Origin and destination cannot be the same");
        }
    }

    private void validateAndSetOriginLocationCode(String originLocationCode) {
        if (originLocationCode == null || originLocationCode.trim().isEmpty()) {
            throw new IllegalArgumentException("Origin location code cannot be empty");
        }
        this.originLocationCode = originLocationCode.trim();
    }

    private void validateAndSetDestinationLocationCode(String destinationLocationCode) {
        if (destinationLocationCode == null || destinationLocationCode.trim().isEmpty()) {
            throw new IllegalArgumentException("Destination location code cannot be empty");
        }
        this.destinationLocationCode = destinationLocationCode.trim();
    }

    private void validateAndSetTransportationType(String transportationType) {
        if (transportationType == null || transportationType.trim().isEmpty()) {
            throw new IllegalArgumentException("Transportation type cannot be empty");
        }

        if (!Arrays.asList("FLIGHT", "BUS", "SUBWAY", "UBER").contains(transportationType)) {
            throw new IllegalArgumentException("Invalid transportation type. Must be FLIGHT, BUS, SUBWAY, or UBER");
        }

        this.transportationType = transportationType;
    }

    private void validateAndSetOperatingDays(Integer[] operatingDays) {
        if (operatingDays == null || operatingDays.length == 0) {
            throw new IllegalArgumentException("Operating days cannot be empty");
        }

        for (Integer day : operatingDays) {
            if (day == null) {
                throw new IllegalArgumentException("Operating day cannot be null");
            }
            validateDay(day);
        }

        this.operatingDays = operatingDays;
    }

    private void validateDay(int day) {
        if (day < 1 || day > 7) {
            throw new IllegalArgumentException("Day must be between 1 (Monday) and 7 (Sunday)");
        }
    }
}