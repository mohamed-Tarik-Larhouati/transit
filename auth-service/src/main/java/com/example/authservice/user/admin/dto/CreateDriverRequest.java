package com.example.authservice.user.admin.dto;
import jakarta.validation.constraints.*;
public record CreateDriverRequest(@NotBlank @Size(max=100) String firstName,
 @NotBlank @Size(max=100) String lastName, @NotBlank @Email @Size(max=255) String email,
 @NotBlank @Size(min=12,max=64) String password) {}
