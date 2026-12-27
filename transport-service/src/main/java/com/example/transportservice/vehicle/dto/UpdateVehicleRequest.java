
package com.example.transportservice.vehicle.dto;

import com.example.transportservice.vehicle.domain.VehicleType;
import jakarta.validation.constraints.*;

public record UpdateVehicleRequest(

        @NotBlank(message = "Brand is required")
        @Size(max = 100)
        String brand,

        @NotBlank(message = "Model is required")
        @Size(max = 100)
        String model,

        @NotNull(message = "Capacity is required")
        @Positive(message = "Capacity must be greater than zero")
        @Max(200)
        Integer capacity,

        @NotNull(message = "Vehicle type is required")
        VehicleType type

) {}

