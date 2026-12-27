
package com.example.transportservice.scheduling.dto;

import com.example.transportservice.scheduling.domain.TripStatus;
import jakarta.validation.constraints.NotNull;

public record UpdateTripStatusRequest(

        @NotNull(message = "Trip status is required")
        TripStatus status

) {
}
