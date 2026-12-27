
package com.example.transportservice.scheduling.dto;

import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.UUID;

public record CreateTripRequest(

        @NotNull
        UUID scheduleId,

        @NotNull
        LocalDate tripDate,

        @NotNull
        LocalTime departureTime

) {}
