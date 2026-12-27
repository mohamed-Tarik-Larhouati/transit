
package com.example.transportservice.vehicle.assignment.dto;

import com.example.transportservice.scheduling.domain.TripStatus;
import com.example.transportservice.vehicle.assignment.domain.VehicleAssignment;
import com.example.transportservice.vehicle.assignment.domain.VehicleAssignmentStatus;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

public record VehicleAssignmentResponse(
        UUID id,
        UUID vehicleId,
        String vehicleRegistrationNumber,
        UUID tripId,
        LocalDate tripDate,
        TripStatus tripStatus,
        Long driverId,
        LocalDateTime scheduledStartAt,
        LocalDateTime scheduledEndAt,
        VehicleAssignmentStatus status,
        Instant assignedAt,
        Instant releasedAt
) {

    public static VehicleAssignmentResponse from(
            VehicleAssignment assignment
    ) {
        return new VehicleAssignmentResponse(
                assignment.getId(),
                assignment.getVehicle().getId(),
                assignment.getVehicle().getRegistrationNumber(),
                assignment.getTrip().getId(),
                assignment.getTrip().getTripDate(),
                assignment.getTrip().getStatus(),
                assignment.getDriverId(),
                assignment.getScheduledStartAt(),
                assignment.getScheduledEndAt(),
                assignment.getStatus(),
                assignment.getAssignedAt(),
                assignment.getReleasedAt()
        );
    }
}
