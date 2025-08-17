package com.example.demo.infrastructure.repository;

import com.example.demo.infrastructure.entity.TransportationEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TransportationJpaRepository extends JpaRepository<TransportationEntity, Long> {

    List<TransportationEntity> findByOriginLocationCode(String originLocationCode);

    List<TransportationEntity> findByOriginLocationCodeAndDestinationLocationCode(
            String originLocationCode, String destinationLocationCode);

    @Query(value = "SELECT * FROM transportations t WHERE " +
            "t.origin_location_code = :origin AND " +
            "t.destination_location_code = :destination AND " +
            ":day = ANY(t.operating_days)", nativeQuery = true)
    List<TransportationEntity> findDirectRoutesForDay(@Param("origin") String origin,
                                                      @Param("destination") String destination,
                                                      @Param("day") Integer day);

    @Query(value = "SELECT * FROM transportations t WHERE " +
            "t.origin_location_code = :origin AND " +
            ":day = ANY(t.operating_days)", nativeQuery = true)
    List<TransportationEntity> findFromOriginForDay(@Param("origin") String origin,
                                                    @Param("day") Integer day);

    boolean existsByOriginLocationCodeAndDestinationLocationCodeAndTransportationType(
            String originLocationCode, String destinationLocationCode, String transportationType);
}
