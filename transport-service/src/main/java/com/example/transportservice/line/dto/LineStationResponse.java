package com.example.transportservice.line.dto;

import java.util.UUID;

public record LineStationResponse(
        UUID stationId,
        String stationCode,
        String stationName,
        int sequenceOrder
) {
}