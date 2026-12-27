
package com.example.transportservice.scheduling.repository;

import com.example.transportservice.scheduling.domain.Trip;
import com.example.transportservice.scheduling.domain.TripStatus;

import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.UUID;

public interface TripRepository extends JpaRepository<Trip, UUID> {

    boolean existsBySchedule_Id(UUID scheduleId);
    @org.springframework.data.jpa.repository.Lock(jakarta.persistence.LockModeType.PESSIMISTIC_WRITE)
    @org.springframework.data.jpa.repository.Query("select t from Trip t where t.id = :id")
    java.util.Optional<Trip> lockById(@org.springframework.data.repository.query.Param("id") UUID id);
    List<Trip> findByTripDate(LocalDate tripDate);

    List<Trip> findByTripDateAndStatus(
            LocalDate tripDate,
            TripStatus status
    );

    List<Trip> findByScheduleIdAndTripDate(
            UUID scheduleId,
            LocalDate tripDate
    );

    List<Trip> findByScheduleLineIdAndTripDate(
            UUID lineId,
            LocalDate tripDate
    );
    boolean existsBySchedule_IdAndTripDateAndDepartureTime(
            UUID scheduleId,
            LocalDate tripDate,
            LocalTime departureTime
    );
    List<Trip> findBySchedule_Line_IdAndTripDate(
            UUID lineId,
            LocalDate tripDate
    );
}
