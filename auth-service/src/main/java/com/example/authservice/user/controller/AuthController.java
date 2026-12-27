
package com.example.authservice.user.controller;

import com.example.authservice.user.dto.RegisterRequest;
import com.example.authservice.user.dto.RegisterResponse;
import com.example.authservice.user.dto.LoginRequest;
import com.example.authservice.user.dto.LoginResponse;
import com.example.authservice.user.dto.TokenValidationResponse;

import com.example.authservice.user.service.RegistrationService;
import com.example.authservice.user.service.LoginService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;

import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final RegistrationService registrationService;
    private final LoginService loginService;
    private final org.springframework.data.redis.core.StringRedisTemplate redis;

    public AuthController(
            RegistrationService registrationService,
            LoginService loginService, org.springframework.data.redis.core.StringRedisTemplate redis
    ) {
        this.registrationService = registrationService;
        this.loginService = loginService;
        this.redis = redis;
    }

    // Register a new user
    @PostMapping("/register")
    public ResponseEntity<RegisterResponse> register(
            @Valid @RequestBody RegisterRequest request
    ) {
        RegisterResponse response =
                registrationService.register(request);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

    // Authenticate user and generate JWT
    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(
            @Valid @RequestBody LoginRequest request
    ) {
        LoginResponse response = loginService.login(request);

        return ResponseEntity.ok(response);
    }

    @PostMapping("/logout")
    public ResponseEntity<Void> logout(@AuthenticationPrincipal Jwt jwt) {
        redis.delete("auth:access:" + jwt.getId());
        redis.opsForSet().remove("auth:tokens:" + jwt.getSubject(),jwt.getId());
        return ResponseEntity.noContent().build();
    }

    // Validate the authenticated JWT
    @GetMapping("/validate")
    public ResponseEntity<TokenValidationResponse> validate(
            @AuthenticationPrincipal Jwt jwt
    ) {
        TokenValidationResponse response =
                new TokenValidationResponse(
                        true,
                        jwt.getSubject(),
                        jwt.getClaimAsString("email"),
                        jwt.getClaimAsStringList("roles")
                );

        return ResponseEntity.ok(response);
    }
}
