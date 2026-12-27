package com.example.transportservice.line.dto;

import com.example.transportservice.line.domain.EntityStatus;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record StationResponse(
        UUID id,
        String code,
        String name,
        String address,
        BigDecimal latitude,
        BigDecimal longitude,
        EntityStatus status,
        Instant createdAt,
        Instant updatedAt
) {
}