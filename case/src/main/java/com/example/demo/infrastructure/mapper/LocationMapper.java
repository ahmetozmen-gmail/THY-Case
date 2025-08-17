package com.example.demo.infrastructure.mapper;

import com.example.demo.domain.model.Location;
import com.example.demo.infrastructure.entity.LocationEntity;
import org.springframework.stereotype.Component;

@Component
public class LocationMapper {

    public LocationEntity toEntity(Location domain) {
        if (domain == null) return null;

        LocationEntity entity = new LocationEntity();
        entity.setLocationCode(domain.getLocationCode());
        entity.setName(domain.getName());
        entity.setCountry(domain.getCountry());
        entity.setCity(domain.getCity());
        return entity;
    }

    public Location toDomain(LocationEntity entity) {
        if (entity == null) return null;

        return Location.create(
                entity.getLocationCode(),
                entity.getName(),
                entity.getCountry(),
                entity.getCity()
        );
    }
}
