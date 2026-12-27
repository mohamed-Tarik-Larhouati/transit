
package com.example.transportservice.line.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.util.UUID;

public record LineStationRequest(
        @NotNull UUID stationId,
        @NotNull @Positive Integer sequenceOrder
) {}
