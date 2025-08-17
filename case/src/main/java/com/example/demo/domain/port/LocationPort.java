package com.example.demo.domain.port;

import com.example.demo.domain.model.Location;

import java.util.List;
import java.util.Optional;

public interface LocationPort {

    Location save(Location location);

    List<Location> findAll();

    Optional<Location> findByLocationCode(String locationCode);

    boolean existsByLocationCode(String locationCode);

    void deleteById(String locationCode);
}