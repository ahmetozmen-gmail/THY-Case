package com.example.demo.application.service;

import com.example.demo.domain.model.Location;
import com.example.demo.domain.port.LocationPort;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@Transactional
@RequiredArgsConstructor
public class LocationService {

    private final LocationPort locationPort;

    public Location createLocation(Location location) {
        return locationPort.save(location);
    }

    public List<Location> getAllLocations() {
        return locationPort.findAll();
    }

    public Location updateLocation(String locationCode, Location updatedLocation) {
        Optional<Location> existingLocation = locationPort.findByLocationCode(locationCode);

        if (existingLocation.isPresent()) {
            Location location = existingLocation.get();
            location.updateDetails(
                    updatedLocation.getName(),
                    updatedLocation.getCountry(),
                    updatedLocation.getCity()
            );
            return locationPort.save(location);
        } else {
            throw new RuntimeException("Location not found with code: " + locationCode);
        }
    }

    public boolean deleteLocation(String locationCode) {
        if (locationPort.existsByLocationCode(locationCode)) {
            locationPort.deleteById(locationCode);
            return true;
        } else {
            throw new RuntimeException("Location not found with code: " + locationCode);
        }
    }

    public boolean locationExists(String locationCode) {
        return locationPort.existsByLocationCode(locationCode);
    }
}
