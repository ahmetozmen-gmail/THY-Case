package com.example.demo.infrastructure.entity;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "locations")
@Getter
@Setter
@Schema(description = "Location entity representing airports, city centers, and other transportation hubs")
public class LocationEntity {

    @Id
    @Column(name = "location_code", unique = true)
    @NotBlank(message = "Location code is required")
    @Size(max = 10, message = "Location code must not exceed 10 characters")
    private String locationCode;

    @Column(name = "name", nullable = false)
    @NotBlank(message = "Name is required")
    @Size(max = 255, message = "Name must not exceed 255 characters")
    private String name;

    @Column(name = "country", nullable = false)
    @NotBlank(message = "Country is required")
    @Size(max = 100, message = "Country must not exceed 100 characters")
    private String country;

    @Column(name = "city", nullable = false)
    @NotBlank(message = "City is required")
    @Size(max = 100, message = "City must not exceed 100 characters")
    private String city;

    public LocationEntity() {
    }

    public LocationEntity(String locationCode, String name, String country, String city) {
        this.locationCode = locationCode;
        this.name = name;
        this.country = country;
        this.city = city;
    }
}
