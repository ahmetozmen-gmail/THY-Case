package com.example.demo.application.service;

import com.example.demo.domain.model.Transportation;
import com.example.demo.domain.port.LocationPort;
import com.example.demo.domain.port.TransportationPort;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.*;

@Service
@Transactional
@RequiredArgsConstructor
public class TransportationService {

    private final TransportationPort transportationPort;
    private final LocationPort locationPort;

    public Transportation saveTransportation(Transportation transportation) {
        validateTransportation(transportation);
        return transportationPort.save(transportation);
    }

    public List<Transportation> getAllTransportations() {
        return transportationPort.findAll();
    }

    public Transportation getTransportationById(Long id) {
        return transportationPort.findById(id)
                .orElseThrow(() -> new RuntimeException("Transportation not found with id: " + id));
    }

    public Transportation updateTransportation(Transportation updatedTransportation) {
        Optional<Transportation> existingTransportation = transportationPort.findById(updatedTransportation.getId());

        if (existingTransportation.isPresent()) {
            Transportation transportation = existingTransportation.get();
            transportation.updateDetails(updatedTransportation.getOriginLocationCode(), updatedTransportation.getDestinationLocationCode(), updatedTransportation.getTransportationType(), updatedTransportation.getOperatingDays());

            validateTransportation(transportation);
            return transportationPort.save(transportation);
        } else {
            throw new RuntimeException("Transportation not found with id: " + updatedTransportation.getId());
        }
    }

    public boolean deleteTransportation(Long id) {
        if (transportationPort.existsById(id)) {
            transportationPort.deleteById(id);
            return true;
        } else {
            throw new RuntimeException("Transportation not found with id: " + id);
        }
    }

    public List<List<Transportation>> findMultiStepRoutes(String origin, String destination,
                                                          LocalDate date) {

        List<List<Transportation>> allRoutes = new ArrayList<>();
        Integer day = date != null ? convertDateToDayNumber(date) : null;

        // 1-step routes
        List<Transportation> directRoutes = day != null
                ? transportationPort.findDirectRoutesForDay(origin, destination, day)
                : transportationPort.findByOriginLocationCodeAndDestinationLocationCode(origin, destination);

        for (Transportation direct : directRoutes) {
            allRoutes.add(Arrays.asList(direct));
        }


        List<Transportation> firstLegs = day != null
                ? transportationPort.findFromOriginForDay(origin, day)
                : transportationPort.findByOriginLocationCode(origin);

        for (Transportation firstLeg : firstLegs) {
            if (!firstLeg.getDestinationLocationCode().equals(destination)) {
                // 2-step routes
                List<Transportation> twoStepRoutes = day != null
                        ? transportationPort.findDirectRoutesForDay(
                        firstLeg.getDestinationLocationCode(), destination, day)
                        : transportationPort.findByOriginLocationCodeAndDestinationLocationCode(
                        firstLeg.getDestinationLocationCode(), destination);

                for (Transportation secondLeg : twoStepRoutes) {
                    allRoutes.add(Arrays.asList(firstLeg, secondLeg));
                }

                // 3-step routes
                List<Transportation> secondLegs = day != null
                        ? transportationPort.findFromOriginForDay(
                        firstLeg.getDestinationLocationCode(), day)
                        : transportationPort.findByOriginLocationCode(
                        firstLeg.getDestinationLocationCode());

                for (Transportation secondLeg : secondLegs) {
                    if (!secondLeg.getDestinationLocationCode().equals(destination) &&
                            !secondLeg.getDestinationLocationCode().equals(origin)) {

                        List<Transportation> threeStepRoutes = day != null
                                ? transportationPort.findDirectRoutesForDay(
                                secondLeg.getDestinationLocationCode(), destination, day)
                                : transportationPort.findByOriginLocationCodeAndDestinationLocationCode(
                                secondLeg.getDestinationLocationCode(), destination);

                        for (Transportation thirdLeg : threeStepRoutes) {
                            allRoutes.add(Arrays.asList(firstLeg, secondLeg, thirdLeg));
                        }
                    }
                }
            }
        }

        return allRoutes.stream()
                .filter(this::validateRoute)
                .sorted(Comparator.comparing(List::size))
                .toList();
    }

    private boolean validateRoute(List<Transportation> route) {
        // Rule 1: More than 3 transportations from origin to destination
        if (route.size() > 3) {
            return false;
        }

        int flightCount = 0;
        int flightIndex = -1;

        // Count flights and find flight position
        for (int i = 0; i < route.size(); i++) {
            if (route.get(i).getTransportationType().equals("FLIGHT")) {
                flightCount++;
                flightIndex = i;
            }
        }

        // Rule 2: No flight among them
        if (flightCount == 0) {
            return false;
        }

        // Rule 3: More than one flight among them
        if (flightCount > 1) {
            return false;
        }

        // Rule 4: More than one before flight transfers
        int beforeFlightCount = flightIndex;
        if (beforeFlightCount > 1) {
            return false;
        }

        // Rule 5: More than one after flight transfers
        int afterFlightCount = route.size() - flightIndex - 1;
        if (afterFlightCount > 1) {
            return false;
        }

        return true;
    }

    private int convertDateToDayNumber(LocalDate date) {
        DayOfWeek dayOfWeek = date.getDayOfWeek();
        return dayOfWeek == DayOfWeek.SUNDAY ? 7 : dayOfWeek.getValue();
    }

    private void validateTransportation(Transportation transportation) {
        // Infrastructure layer validation
        if (transportation == null) {
            throw new IllegalArgumentException("Transportation cannot be null");
        }

        if (!locationPort.existsByLocationCode(transportation.getOriginLocationCode())) {
            throw new IllegalArgumentException("Origin location does not exist: " +
                    transportation.getOriginLocationCode());
        }

        if (!locationPort.existsByLocationCode(transportation.getDestinationLocationCode())) {
            throw new IllegalArgumentException("Destination location does not exist: " +
                    transportation.getDestinationLocationCode());
        }

        if (transportation.getId() == null && transportationPort.existsByOriginLocationCodeAndDestinationLocationCodeAndTransportationType(
                transportation.getOriginLocationCode(),
                transportation.getDestinationLocationCode(),
                transportation.getTransportationType())) {
            throw new IllegalArgumentException(
                    "Transportation with the same origin, destination, and type already exists");
        }
    }
}
