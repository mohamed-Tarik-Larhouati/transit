package com.example.authservice.user.service;

import com.example.authservice.user.dto.LoginRequest;
import com.example.authservice.user.dto.LoginResponse;
import com.example.authservice.user.entity.Role;
import com.example.authservice.user.entity.User;
import com.example.authservice.user.entity.UserRole;
import com.example.authservice.user.entity.UserStatus;
import com.example.authservice.user.repository.UserRepository;

import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class LoginService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtEncoder jwtEncoder;
    private final StringRedisTemplate redisTemplate;
    private final long expiration;

    public LoginService(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder,
            JwtEncoder jwtEncoder,
            StringRedisTemplate redisTemplate,
            @Value("${security.jwt.access-token-expiration}") long expiration
    ) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtEncoder = jwtEncoder;
        this.redisTemplate = redisTemplate;
        this.expiration = expiration;
    }

    @Transactional
    public LoginResponse login(LoginRequest request) {

        // 1. Normalize email
        String email = request.email()
                .trim()
                .toLowerCase(Locale.ROOT);

        String attemptKey = "auth:attempt:" + email;
        // Set the bounded counter before incrementing; the first request creates the window.
        redisTemplate.opsForValue().setIfAbsent(attemptKey, "0", Duration.ofMinutes(5));
        Long attempts = redisTemplate.opsForValue().increment(attemptKey);
        if (attempts != null && attempts > 10)
            throw new ResponseStatusException(HttpStatus.TOO_MANY_REQUESTS, "Try again later");

        // 2. Retrieve user
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.UNAUTHORIZED,
                        "Invalid email or password"
                ));

        if (request.password().getBytes(java.nio.charset.StandardCharsets.UTF_8).length > 72)
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED,"Invalid email or password");
        if (Boolean.TRUE.equals(redisTemplate.hasKey("auth:blocked:" + user.getId())))
            throw new ResponseStatusException(HttpStatus.FORBIDDEN,"Account access is temporarily disabled");
        // 3. Verify password
        if (!passwordEncoder.matches(
                request.password(),
                user.getPasswordHash()
        )) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Invalid email or password"
            );
        }

        // 4. Check account status
        if (user.getStatus() != UserStatus.ACTIVE) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Account is not active"
            );
        }

        // 5. Retrieve enabled roles
        List<String> roles = user.getUserRoles()
                .stream()
                .map(UserRole::getRole)
                .filter(Role::isEnabled)
                .map(Role::getCode)
                .distinct()
                .toList();

        redisTemplate.delete(attemptKey);
        // 6. Generate token identifier
        String jti = UUID.randomUUID().toString();

        Instant now = Instant.now();
        Instant expiresAt = now.plusSeconds(expiration);

        // 7. Create JWT claims
        JwtClaimsSet claims = JwtClaimsSet.builder()
                .issuer("transitflow-auth")
                .audience(List.of("transitflow-api"))
                .subject(user.getId().toString())
                .issuedAt(now)
                .expiresAt(expiresAt)
                .id(jti)
                .claim("email", user.getEmail())
                .claim("roles", roles)
                .build();

        // 8. Sign JWT
        JwsHeader header = JwsHeader
                .with(MacAlgorithm.HS256)
                .build();

        String accessToken = jwtEncoder
                .encode(JwtEncoderParameters.from(header, claims))
                .getTokenValue();

        // 9. Register token identifier in Redis
        redisTemplate.opsForValue().set(
                "auth:access:" + jti,
                user.getId().toString(),
                Duration.ofSeconds(expiration)
        );

        redisTemplate.opsForSet().add("auth:tokens:" + user.getId(), jti);
        redisTemplate.expire("auth:tokens:" + user.getId(), Duration.ofSeconds(expiration));
        // 10. Return token
        return new LoginResponse(
                accessToken,
                "Bearer",
                expiration
        );
    }
}