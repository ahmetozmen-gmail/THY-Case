package com.example.demo.infrastructure.adapter;

import com.example.demo.domain.model.Transportation;
import com.example.demo.domain.port.TransportationPort;
import com.example.demo.infrastructure.mapper.TransportationMapper;
import com.example.demo.infrastructure.repository.TransportationJpaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class TransportationRepositoryAdapter implements TransportationPort {
    private final TransportationJpaRepository transportationJpaRepository;
    private final TransportationMapper transportationMapper;

    @Override
    public Transportation save(Transportation transportation) {
        var entity = transportationMapper.toEntity(transportation);
        var savedEntity = transportationJpaRepository.save(entity);
        return transportationMapper.toDomain(savedEntity);
    }

    @Override
    public List<Transportation> findAll() {
        return transportationJpaRepository.findAll().stream()
                .map(transportationMapper::toDomain)
                .toList();
    }

    @Override
    public Optional<Transportation> findById(Long id) {
        return transportationJpaRepository.findById(id)
                .map(transportationMapper::toDomain);
    }

    @Override
    public List<Transportation> findByOriginLocationCode(String originLocationCode) {
        return transportationJpaRepository.findByOriginLocationCode(originLocationCode).stream()
                .map(transportationMapper::toDomain)
                .toList();
    }

    @Override
    public List<Transportation> findByOriginLocationCodeAndDestinationLocationCode(
            String originLocationCode, String destinationLocationCode) {
        return transportationJpaRepository
                .findByOriginLocationCodeAndDestinationLocationCode(originLocationCode, destinationLocationCode)
                .stream()
                .map(transportationMapper::toDomain)
                .toList();
    }

    @Override
    public List<Transportation> findDirectRoutesForDay(String origin, String destination, Integer day) {
        return transportationJpaRepository.findDirectRoutesForDay(origin, destination, day).stream()
                .map(transportationMapper::toDomain)
                .toList();
    }

    @Override
    public List<Transportation> findFromOriginForDay(String origin, Integer day) {
        return transportationJpaRepository.findFromOriginForDay(origin, day).stream()
                .map(transportationMapper::toDomain)
                .toList();
    }

    @Override
    public boolean existsByOriginLocationCodeAndDestinationLocationCodeAndTransportationType(
            String originLocationCode, String destinationLocationCode, String transportationType) {
        return transportationJpaRepository
                .existsByOriginLocationCodeAndDestinationLocationCodeAndTransportationType(
                        originLocationCode, destinationLocationCode, transportationType);
    }

    @Override
    public boolean existsById(Long id) {
        return transportationJpaRepository.existsById(id);
    }

    @Override
    public void deleteById(Long id) {
        transportationJpaRepository.deleteById(id);
    }
}
