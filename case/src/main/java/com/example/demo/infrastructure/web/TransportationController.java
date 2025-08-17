package com.example.demo.infrastructure.web;

import com.example.demo.application.service.TransportationService;
import com.example.demo.domain.model.Transportation;
import com.example.demo.infrastructure.web.dto.TransportationRequest;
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
@RequestMapping("/api/transportations")
@Tag(name = "Transportation Controller", description = "API for managing transportation connections between locations")
@RequiredArgsConstructor
public class TransportationController {

    private final TransportationService transportationService;

    @Operation(
            summary = "Get all transportations",
            description = "Retrieves a list of all transportation connections in the system"
    )
    @ApiResponse(responseCode = "200", description = "Successfully retrieved transportations")
    @GetMapping
    public ResponseEntity<List<Transportation>> getAllTransportations() {
        try {
            List<Transportation> transportations = transportationService.getAllTransportations();
            return ResponseEntity.ok(transportations);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @Operation(
            summary = "Create new transportation",
            description = "Creates a new transportation connection between two locations"
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Transportation created successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid input data"),
            @ApiResponse(responseCode = "409", description = "Transportation already exists")
    })
    @PostMapping
    public ResponseEntity<?> createTransportation(@Valid @RequestBody TransportationRequest request) {
        try {
            Transportation transportation = Transportation.create(null, request.getOriginLocationCode(), request.getDestinationLocationCode(), request.getTransportationType(), request.getOperatingDays());
            Transportation savedTransportation = transportationService.saveTransportation(transportation);
            return ResponseEntity.status(HttpStatus.CREATED).body(savedTransportation);
        } catch (IllegalArgumentException e) {
            if (e.getMessage().contains("already exists")) {
                return ResponseEntity.status(HttpStatus.CONFLICT).body(e.getMessage());
            }
            return ResponseEntity.badRequest().body(e.getMessage());
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error creating transportation: " + e.getMessage());
        }
    }

    @Operation(
            summary = "Get transportation by ID",
            description = "Retrieves a specific transportation connection by its ID"
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Successfully retrieved transportation"),
            @ApiResponse(responseCode = "404", description = "Transportation not found")
    })
    @GetMapping("/{id}")
    public ResponseEntity<?> getTransportation(
            @Parameter(description = "Transportation ID", required = true)
            @PathVariable Long id) {
        try {
            Transportation transportation = transportationService.getTransportationById(id);
            return ResponseEntity.ok(transportation);
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @Operation(
            summary = "Update transportation",
            description = "Updates an existing transportation connection by ID"
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Transportation updated successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid input data"),
            @ApiResponse(responseCode = "404", description = "Transportation not found")
    })
    @PutMapping("/{id}")
    public ResponseEntity<?> updateTransportation(
            @Parameter(description = "Transportation ID to update", required = true)
            @PathVariable Long id,
            @Valid @RequestBody TransportationRequest request) {
        try {
            Transportation transportation = Transportation.create(id, request.getOriginLocationCode(), request.getDestinationLocationCode(), request.getTransportationType(), request.getOperatingDays());
            Transportation updatedTransportation = transportationService.updateTransportation(transportation);
            return ResponseEntity.ok(updatedTransportation);
        } catch (RuntimeException e) {
            if (e.getMessage().contains("not found")) {
                return ResponseEntity.notFound().build();
            }
            return ResponseEntity.badRequest().body(e.getMessage());
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error updating transportation: " + e.getMessage());
        }
    }

    @Operation(
            summary = "Delete transportation",
            description = "Deletes a transportation connection by ID"
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Transportation deleted successfully"),
            @ApiResponse(responseCode = "404", description = "Transportation not found"),
    })
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteTransportation(
            @Parameter(description = "Transportation ID to delete", required = true)
            @PathVariable Long id) {
        try {
            boolean deleted = transportationService.deleteTransportation(id);
            if (deleted) {
                return ResponseEntity.ok().body("Transportation deleted successfully");
            } else {
                return ResponseEntity.notFound().build();
            }
        } catch (RuntimeException e) {
            if (e.getMessage().contains("not found")) {
                return ResponseEntity.notFound().build();
            }
            return ResponseEntity.badRequest().body(e.getMessage());
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error deleting transportation: " + e.getMessage());
        }
    }
}
