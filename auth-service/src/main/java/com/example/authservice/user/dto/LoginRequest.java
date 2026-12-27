package com.example.authservice.user.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record LoginRequest(

        @NotBlank(message = "Email is required")
        @Email(message = "Invalid email format")
        @jakarta.validation.constraints.Size(max = 255) String email,

        @NotBlank(message = "Password is required")
        @jakarta.validation.constraints.Size(max = 128) String password

) {}