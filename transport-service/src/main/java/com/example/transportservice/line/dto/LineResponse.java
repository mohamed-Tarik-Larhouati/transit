package com.example.transportservice.line.dto;

import com.example.transportservice.line.domain.EntityStatus;

import java.time.Instant;
import java.util.UUID;

public record LineResponse(
        UUID id,
        String code,
        String name,
        String description,
        EntityStatus status,
        Instant createdAt,
        Instant updatedAt
) {
}