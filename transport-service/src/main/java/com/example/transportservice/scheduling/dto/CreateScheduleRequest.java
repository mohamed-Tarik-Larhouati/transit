
package com.example.transportservice.scheduling.dto;

import jakarta.validation.constraints.*;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Set;
import java.util.UUID;

public record CreateScheduleRequest(

        @NotNull
        UUID lineId,

        @NotBlank
        @Size(max = 100)
        String name,

        @NotNull
        LocalDate validFrom,

        @NotNull
        LocalDate validUntil,

        @NotNull
        LocalTime firstDepartureTime,

        @NotNull
        LocalTime lastDepartureTime,

        @NotNull
        @Positive
        @Max(1440)
        Integer frequencyMinutes,

        @NotEmpty
        Set<DayOfWeek> operatingDays

) {}
