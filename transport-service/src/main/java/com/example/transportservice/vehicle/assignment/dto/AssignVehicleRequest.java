
package com.example.transportservice.vehicle.assignment.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.util.UUID;

public record AssignVehicleRequest(

        @NotNull(message = "Vehicle ID is required")
        UUID vehicleId,

        @Positive(message = "Driver ID must be positive")
        Long driverId

) {}
