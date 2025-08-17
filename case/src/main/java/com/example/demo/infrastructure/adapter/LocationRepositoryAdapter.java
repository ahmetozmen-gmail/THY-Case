package com.example.demo.infrastructure.adapter;

import com.example.demo.domain.model.Location;
import com.example.demo.domain.port.LocationPort;
import com.example.demo.infrastructure.entity.LocationEntity;
import com.example.demo.infrastructure.mapper.LocationMapper;
import com.example.demo.infrastructure.repository.LocationJpaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class LocationRepositoryAdapter implements LocationPort {

    private final LocationJpaRepository locationJpaRepository;
    private final LocationMapper locationMapper;

    @Override
    public Location save(Location location) {
        LocationEntity entity = locationMapper.toEntity(location);
        LocationEntity savedEntity = locationJpaRepository.save(entity);
        return locationMapper.toDomain(savedEntity);
    }

    @Override
    public List<Location> findAll() {
        return locationJpaRepository.findAll().stream()
                .map(locationMapper::toDomain)
                .toList();
    }

    @Override
    public Optional<Location> findByLocationCode(String locationCode) {
        return locationJpaRepository.findByLocationCode(locationCode)
                .map(locationMapper::toDomain);
    }

    @Override
    public boolean existsByLocationCode(String locationCode) {
        return locationJpaRepository.existsByLocationCode(locationCode);
    }

    @Override
    public void deleteById(String locationCode) {
        locationJpaRepository.deleteById(locationCode);
    }
}
