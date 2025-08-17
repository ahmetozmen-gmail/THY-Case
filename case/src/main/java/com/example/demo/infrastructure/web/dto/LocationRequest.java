package com.example.demo.infrastructure.web.dto;

import lombok.Getter;

@Getter
public class LocationRequest {

    private final String locationCode;
    private final String name;
    private final String country;
    private final String city;

    public LocationRequest(String locationCode, String name, String country, String city) {
        this.locationCode = locationCode;
        this.name = name;
        this.country = country;
        this.city = city;
    }

}
