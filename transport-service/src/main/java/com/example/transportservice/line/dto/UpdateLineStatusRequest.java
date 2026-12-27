
package com.example.transportservice.line.dto;

import com.example.transportservice.line.domain.EntityStatus;
import jakarta.validation.constraints.NotNull;

public record UpdateLineStatusRequest(
        @NotNull EntityStatus status
) {}
