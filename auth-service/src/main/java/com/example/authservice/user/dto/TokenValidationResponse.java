package com.example.authservice.user.dto;

import java.util.List;

public record TokenValidationResponse(
        boolean valid,
        String userId,
        String email,
        List<String> roles
) {}