
package com.example.transportservice.vehicle.assignment.repository;

import com.example.transportservice.vehicle.assignment.domain.VehicleAssignment;
import com.example.transportservice.vehicle.assignment.domain.VehicleAssignmentStatus;

import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public interface VehicleAssignmentRepository
        extends JpaRepository<VehicleAssignment, UUID> {

    @Override @org.springframework.data.jpa.repository.EntityGraph(attributePaths={"vehicle","trip"})
    List<VehicleAssignment> findAll();
    @Override @org.springframework.data.jpa.repository.EntityGraph(attributePaths={"vehicle","trip"})
    java.util.Optional<VehicleAssignment> findById(UUID id);
    boolean existsByTrip_IdAndStatus(
            UUID tripId,
            VehicleAssignmentStatus status
    );

    boolean existsByVehicle_IdAndStatusAndScheduledStartAtLessThanAndScheduledEndAtGreaterThan(
            UUID vehicleId,
            VehicleAssignmentStatus status,
            LocalDateTime newEnd,
            LocalDateTime newStart
    );

    boolean existsByDriverIdAndStatusAndScheduledStartAtLessThanAndScheduledEndAtGreaterThan(
            Long driverId,
            VehicleAssignmentStatus status,
            LocalDateTime newEnd,
            LocalDateTime newStart
    );

    @org.springframework.data.jpa.repository.EntityGraph(attributePaths={"vehicle","trip"})
    List<VehicleAssignment> findByVehicle_IdAndStatus(
            UUID vehicleId,
            VehicleAssignmentStatus status
    );

    @org.springframework.data.jpa.repository.EntityGraph(attributePaths={"vehicle","trip"})
    List<VehicleAssignment> findByTrip_Id(UUID tripId);

    @org.springframework.data.jpa.repository.EntityGraph(attributePaths={"vehicle","trip"})
    List<VehicleAssignment> findByDriverId(Long driverId);

    @org.springframework.data.jpa.repository.EntityGraph(attributePaths={"vehicle","trip"})
    List<VehicleAssignment> findByDriverIdAndStatus(
            Long driverId,
            VehicleAssignmentStatus status
    );

    @org.springframework.data.jpa.repository.EntityGraph(attributePaths={"vehicle","trip"})
    List<VehicleAssignment> findByStatus(
            VehicleAssignmentStatus status
    );
}
