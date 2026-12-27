package com.example.authservice.user.admin.dto;
import jakarta.validation.constraints.NotNull;
import com.example.authservice.user.entity.UserStatus;
public record UpdateDriverStatusRequest(@NotNull UserStatus status) {}
