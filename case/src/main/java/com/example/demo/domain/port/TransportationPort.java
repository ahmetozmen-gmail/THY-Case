package com.example.demo.domain.port;

import com.example.demo.domain.model.Transportation;

import java.util.List;
import java.util.Optional;

public interface TransportationPort {

    Transportation save(Transportation transportation);

    List<Transportation> findAll();

    Optional<Transportation> findById(Long id);

    List<Transportation> findByOriginLocationCode(String originLocationCode);

    List<Transportation> findByOriginLocationCodeAndDestinationLocationCode(
            String originLocationCode, String destinationLocationCode);

    List<Transportation> findDirectRoutesForDay(String origin, String destination, Integer day);

    List<Transportation> findFromOriginForDay(String origin, Integer day);

    boolean existsByOriginLocationCodeAndDestinationLocationCodeAndTransportationType(
            String originLocationCode, String destinationLocationCode, String transportationType);

    boolean existsById(Long id);

    void deleteById(Long id);
}