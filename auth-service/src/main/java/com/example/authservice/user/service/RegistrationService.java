package com.example.authservice.user.service;

import com.example.authservice.user.dto.RegisterRequest;
import com.example.authservice.user.dto.RegisterResponse;
import com.example.authservice.user.entity.Role;
import com.example.authservice.user.entity.User;
import com.example.authservice.user.entity.UserStatus;
import com.example.authservice.user.repository.RoleRepository;
import com.example.authservice.user.repository.UserRepository;

import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.Locale;

@Service
public class RegistrationService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;

    public RegistrationService(
            UserRepository userRepository,
            RoleRepository roleRepository,
            PasswordEncoder passwordEncoder
    ) {
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public RegisterResponse register(RegisterRequest request) {

        // 1. Normalize email
        String email = request.email()
                .trim()
                .toLowerCase(Locale.ROOT);

        // 2. Check whether email already exists
        if (userRepository.existsByEmail(email)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Email is already registered"
            );
        }

        // 3. Retrieve the default role
        Role passengerRole = roleRepository.findByCode("PASSENGER")
                .filter(Role::isEnabled)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.INTERNAL_SERVER_ERROR,
                        "Default PASSENGER role is not configured"
                ));

        if (request.password().getBytes(java.nio.charset.StandardCharsets.UTF_8).length > 72)
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Password exceeds 72 UTF-8 bytes");
        // 4. Hash password
        String passwordHash = passwordEncoder.encode(request.password());

        // 5. Create user
        User user = new User(
                request.firstName(),
                request.lastName(),
                email,
                passwordHash,
                UserStatus.ACTIVE
        );

        // 6. Assign default role
        user.assignRole(passengerRole);

        // 7. Persist user and associated UserRole
        userRepository.save(user);

        // 8. Return safe response
        return new RegisterResponse(
                "User registered successfully",
                email
        );
    }
}