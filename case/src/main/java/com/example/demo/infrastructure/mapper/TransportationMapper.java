package com.example.demo.infrastructure.mapper;

import com.example.demo.domain.model.Transportation;
import com.example.demo.infrastructure.entity.TransportationEntity;
import org.springframework.stereotype.Component;

@Component
public class TransportationMapper {

    public TransportationEntity toEntity(Transportation domain) {
        if (domain == null) return null;

        TransportationEntity entity = new TransportationEntity();
        entity.setId(domain.getId());
        entity.setOriginLocationCode(domain.getOriginLocationCode());
        entity.setDestinationLocationCode(domain.getDestinationLocationCode());
        entity.setTransportationType(domain.getTransportationType());
        entity.setOperatingDays(domain.getOperatingDays());
        return entity;
    }

    public Transportation toDomain(TransportationEntity entity) {
        if (entity == null) return null;

        return Transportation.create(
                entity.getId(),
                entity.getOriginLocationCode(),
                entity.getDestinationLocationCode(),
                entity.getTransportationType(),
                entity.getOperatingDays()
        );
    }
}
