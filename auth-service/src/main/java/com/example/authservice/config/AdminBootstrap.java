package com.example.authservice.config;
import com.example.authservice.user.entity.*;
import com.example.authservice.user.repository.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.*;
import org.springframework.security.crypto.password.PasswordEncoder;
import java.nio.charset.StandardCharsets;
import java.util.Locale;
@Configuration
public class AdminBootstrap {
    @Bean ApplicationRunner initialAdmin(UserRepository users, RoleRepository roles, PasswordEncoder passwords,
        @Value("${bootstrap.admin-email}") String email, @Value("${bootstrap.admin-password}") String password) {
        return args -> {
            if (email.isBlank() && password.isBlank()) return;
            String normalized = email.trim().toLowerCase(Locale.ROOT);
            if (normalized.isBlank() || password.length() < 12 || password.getBytes(StandardCharsets.UTF_8).length > 72)
                throw new IllegalStateException("Provide valid ADMIN_EMAIL and ADMIN_PASSWORD (12–72 UTF-8 bytes)");
            if (users.existsByEmail(normalized)) return;
            var admin = new User("System", "Administrator", normalized, passwords.encode(password), UserStatus.ACTIVE);
            admin.assignRole(roles.findByCode("ADMIN").orElseThrow());
            users.save(admin);
        };
    }
}
