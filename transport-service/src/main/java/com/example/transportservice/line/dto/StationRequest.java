
package com.example.transportservice.line.dto;

import com.example.transportservice.line.domain.EntityStatus;

import java.math.BigDecimal;

public record StationRequest(
        @jakarta.validation.constraints.NotBlank @jakarta.validation.constraints.Size(max=20) String code,
        @jakarta.validation.constraints.NotBlank @jakarta.validation.constraints.Size(max=150) String name,
        @jakarta.validation.constraints.Size(max=255) String address,
        BigDecimal latitude,
        BigDecimal longitude,
        EntityStatus status
) {
}
