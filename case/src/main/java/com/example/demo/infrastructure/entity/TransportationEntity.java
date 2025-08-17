package com.example.demo.infrastructure.entity;

import io.hypersistence.utils.hibernate.type.array.IntArrayType;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.Type;

@Getter
@Setter
@Entity
@Table(name = "transportations")
@Schema(description = "Transportation entity representing connections between locations with operating schedules")
public class TransportationEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "origin_location_code", nullable = false)
    @NotBlank(message = "Origin location code is required")
    @Size(max = 10, message = "Origin location code must not exceed 10 characters")
    private String originLocationCode;

    @Column(name = "destination_location_code", nullable = false)
    @NotBlank(message = "Destination location code is required")
    @Size(max = 10, message = "Destination location code must not exceed 10 characters")
    private String destinationLocationCode;

    @Column(name = "transportation_type", nullable = false)
    @NotBlank(message = "Transportation type is required")
    @Pattern(regexp = "FLIGHT|BUS|SUBWAY|UBER", message = "Transportation type must be FLIGHT, BUS, SUBWAY, or UBER")
    private String transportationType;

    @Type(IntArrayType.class)
    @Column(name = "operating_days", columnDefinition = "integer[]", nullable = false)
    @NotEmpty(message = "Operating days cannot be empty")
    private Integer[] operatingDays;

    public TransportationEntity() {
    }

    public TransportationEntity(String originLocationCode, String destinationLocationCode,
                                String transportationType, Integer[] operatingDays) {
        this.originLocationCode = originLocationCode;
        this.destinationLocationCode = destinationLocationCode;
        this.transportationType = transportationType;
        this.operatingDays = operatingDays;
    }

}
