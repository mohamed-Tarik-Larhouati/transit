
package com.example.transportservice.scheduling.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.time.LocalTime;
import java.util.UUID;

public record TripStopRequest(

        @NotNull
        UUID stationId,

        @NotNull
        @Positive
        Integer stopOrder,

        LocalTime arrivalTime,

        LocalTime departureTime,

        @Size(max = 255)
        String notes

) {}
