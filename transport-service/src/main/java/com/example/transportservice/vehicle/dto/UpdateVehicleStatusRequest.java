
package com.example.transportservice.vehicle.dto;

import com.example.transportservice.vehicle.domain.VehicleStatus;
import jakarta.validation.constraints.NotNull;

public record UpdateVehicleStatusRequest(

        @NotNull(message = "Vehicle status is required")
        VehicleStatus status

) {}
