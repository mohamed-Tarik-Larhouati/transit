
package com.example.transportservice.scheduling.repository;

import com.example.transportservice.scheduling.domain.TripStop;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface TripStopRepository extends JpaRepository<TripStop, UUID> {

    List<TripStop> findByTripIdOrderByStopOrderAsc(UUID tripId);

    List<TripStop> findByStationId(UUID stationId);

    boolean existsByTripIdAndStationId(UUID tripId, UUID stationId);
}
