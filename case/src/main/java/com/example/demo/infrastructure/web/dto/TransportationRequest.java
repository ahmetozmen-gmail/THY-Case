package com.example.demo.infrastructure.web.dto;

import lombok.Getter;

@Getter
public class TransportationRequest {

    private final String originLocationCode;
    private final String destinationLocationCode;
    private final String transportationType;
    private final Integer[] operatingDays;

    public TransportationRequest(String originLocationCode, String destinationLocationCode, String transportationType, Integer[] operatingDays) {
        this.originLocationCode = originLocationCode;
        this.destinationLocationCode = destinationLocationCode;
        this.transportationType = transportationType;
        this.operatingDays = operatingDays;
    }

}
