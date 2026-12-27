package com.example.authservice.user.dto;

public record LoginResponse(
        String accessToken,
        String tokenType,
        long expiresIn
) {}