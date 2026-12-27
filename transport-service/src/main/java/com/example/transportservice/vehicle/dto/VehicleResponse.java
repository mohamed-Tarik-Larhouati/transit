
package com.example.transportservice.vehicle.dto;

import com.example.transportservice.vehicle.domain.Vehicle;
import com.example.transportservice.vehicle.domain.VehicleStatus;
import com.example.transportservice.vehicle.domain.VehicleType;

import java.time.LocalDateTime;
import java.util.UUID;

public record VehicleResponse(
        UUID id,
        String registrationNumber,
        String brand,
        String model,
        Integer capacity,
        VehicleType type,
        VehicleStatus status,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {

    public static VehicleResponse from(Vehicle vehicle) {
        return new VehicleResponse(
                vehicle.getId(),
                vehicle.getRegistrationNumber(),
                vehicle.getBrand(),
                vehicle.getModel(),
                vehicle.getCapacity(),
                vehicle.getType(),
                vehicle.getStatus(),
                vehicle.getCreatedAt(),
                vehicle.getUpdatedAt()
        );
    }
}

