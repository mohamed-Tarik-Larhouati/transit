package com.example.authservice.user.dto;

public record RegisterResponse(
        String message,
        String email
) {}