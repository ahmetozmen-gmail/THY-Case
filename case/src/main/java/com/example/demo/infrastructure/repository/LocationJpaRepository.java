package com.example.demo.infrastructure.repository;

import com.example.demo.infrastructure.entity.LocationEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface LocationJpaRepository extends JpaRepository<LocationEntity, String> {

    Optional<LocationEntity> findByLocationCode(String locationCode);

    boolean existsByLocationCode(String locationCode);
}
