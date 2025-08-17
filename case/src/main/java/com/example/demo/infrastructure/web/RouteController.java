package com.example.demo.infrastructure.web;

import com.example.demo.application.service.TransportationService;
import com.example.demo.domain.model.Transportation;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/routes")
@Tag(name = "Route Controller", description = "API for finding transportation routes between locations")
@RequiredArgsConstructor
public class RouteController {

    private final TransportationService transportationService;

    @Operation(
            summary = "Find routes between two locations",
            description = "Finds all possible routes (direct and multi-step) between origin and destination locations. " +
                    "Optionally filters by date based on operating days of transportations.",
            tags = {"Route Controller"}
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Routes found successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid parameters (e.g., same origin and destination)"),
    })
    @GetMapping("/find")
    public ResponseEntity<?> findRoutes(
            @Parameter(required = true)
            @RequestParam String origin,

            @Parameter(required = true)
            @RequestParam String destination,

            @Parameter(required = false)
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {

        try {
            if (origin == null || origin.trim().isEmpty()) {
                return ResponseEntity.badRequest().body("Origin location is required");
            }

            if (destination == null || destination.trim().isEmpty()) {
                return ResponseEntity.badRequest().body("Destination location is required");
            }

            if (origin.equals(destination)) {
                return ResponseEntity.badRequest().body("Origin and destination must be different");
            }

            List<List<Transportation>> routes = transportationService.findMultiStepRoutes(
                    origin.trim().toUpperCase(),
                    destination.trim().toUpperCase(),
                    date
            );

            Map<String, Object> response = new HashMap<>();
            response.put("origin", origin.trim().toUpperCase());
            response.put("destination", destination.trim().toUpperCase());
            response.put("date", date);
            response.put("routesFound", routes.size());
            response.put("routes", routes);

            return ResponseEntity.ok(response);

        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error finding routes: " + e.getMessage());
        }
    }
}
