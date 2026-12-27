
package com.example.authservice.user.admin.dto;

import com.example.authservice.user.entity.UserStatus;
import java.time.Instant;

public record DriverResponse(
        Long id,
        String firstName,
        String lastName,
        String email,
        UserStatus status,
        Instant createdAt,
        Instant updatedAt
) {
}
