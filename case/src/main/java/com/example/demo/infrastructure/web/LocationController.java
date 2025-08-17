package com.example.demo.infrastructure.web;

import com.example.demo.application.service.LocationService;
import com.example.demo.domain.model.Location;
import com.example.demo.infrastructure.web.dto.LocationRequest;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/locations")
@Tag(name = "Location Controller", description = "API for managing locations (airports, city centers, etc.)")
@RequiredArgsConstructor
public class LocationController {

    private final LocationService locationService;

    @Operation(
            summary = "Get all locations",
            description = "Retrieves a list of all locations in the system"
    )
    @ApiResponse(responseCode = "200", description = "Successfully retrieved locations")
    @GetMapping
    public ResponseEntity<List<Location>> getAllLocations() {
        try {
            List<Location> locations = locationService.getAllLocations();
            return ResponseEntity.ok(locations);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @Operation(
            summary = "Create new location",
            description = "Creates a new location with location code, name, country, and city"
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Location created successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid input data"),
            @ApiResponse(responseCode = "409", description = "Location code already exists")
    })
    @PostMapping
    public ResponseEntity<?> createLocation(@Valid @RequestBody LocationRequest request) {
        try {
            if (locationService.locationExists(request.getLocationCode())) {
                return ResponseEntity.status(HttpStatus.CONFLICT).body("Location with code " + request.getLocationCode() + " already exists");
            }
            Location location = Location.create(request.getLocationCode(), request.getName(), request.getCountry(), request.getCity());
            Location savedLocation = locationService.createLocation(location);
            return ResponseEntity.status(HttpStatus.CREATED).body(savedLocation);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error creating location: " + e.getMessage());
        }
    }

    @Operation(
            summary = "Update location",
            description = "Updates an existing location by location code"
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Location updated successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid input data"),
            @ApiResponse(responseCode = "404", description = "Location not found")
    })
    @PutMapping("/{locationCode}")
    public ResponseEntity<?> updateLocation(
            @Parameter(description = "Location code to update", required = true)
            @PathVariable String locationCode,
            @Valid @RequestBody LocationRequest request) {
        try {
            Location location = Location.create(locationCode, request.getName(), request.getCountry(), request.getCity());
            Location updatedLocation = locationService.updateLocation(locationCode, location);
            return ResponseEntity.ok(updatedLocation);
        } catch (RuntimeException e) {
            if (e.getMessage().contains("not found")) {
                return ResponseEntity.notFound().build();
            }
            return ResponseEntity.badRequest().body(e.getMessage());
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error updating location: " + e.getMessage());
        }
    }

    @Operation(
            summary = "Delete location",
            description = "Deletes a location by location code"
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Location deleted successfully"),
            @ApiResponse(responseCode = "404", description = "Location not found"),
    })
    @DeleteMapping("/{locationCode}")
    public ResponseEntity<?> deleteLocation(
            @Parameter(description = "Location code to delete", required = true)
            @PathVariable String locationCode) {
        try {
            boolean deleted = locationService.deleteLocation(locationCode);
            if (deleted) {
                return ResponseEntity.ok().body("Location deleted successfully");
            } else {
                return ResponseEntity.notFound().build();
            }
        } catch (RuntimeException e) {
            if (e.getMessage().contains("not found")) {
                return ResponseEntity.notFound().build();
            }
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body("Cannot delete location: " + e.getMessage());
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error deleting location: " + e.getMessage());
        }
    }
}
