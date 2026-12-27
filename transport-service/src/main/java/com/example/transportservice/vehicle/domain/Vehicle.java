
package com.example.transportservice.vehicle.domain;

import jakarta.persistence.*;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.Locale;
import java.util.Objects;
import java.util.UUID;

@Entity
@Table(
        name = "vehicles",
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "uk_vehicle_registration_number",
                        columnNames = "registration_number"
                )
        },
        indexes = {
                @Index(name = "idx_vehicle_status", columnList = "status"),
                @Index(name = "idx_vehicle_type", columnList = "type")
        }
)
@Getter
@NoArgsConstructor(access = lombok.AccessLevel.PROTECTED)
public class Vehicle {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(
            name = "registration_number",
            nullable = false,
            length = 30
    )
    private String registrationNumber;

    @Column(nullable = false, length = 100)
    private String brand;

    @Column(nullable = false, length = 100)
    private String model;

    @Column(nullable = false)
    private Integer capacity;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private VehicleType type;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private VehicleStatus status;

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(nullable = false)
    private LocalDateTime updatedAt;

    @Builder
    public Vehicle(
            String registrationNumber,
            String brand,
            String model,
            Integer capacity,
            VehicleType type,
            VehicleStatus status
    ) {
        this.registrationNumber = normalizeRegistrationNumber(
                registrationNumber
        );
        this.brand = requireText(brand, "Brand");
        this.model = requireText(model, "Model");
        this.capacity = validateCapacity(capacity);
        this.type = Objects.requireNonNull(type, "Vehicle type is required");
        this.status = Objects.requireNonNull(status, "Vehicle status is required");
    }

    private static String normalizeRegistrationNumber(String value) {
        return requireText(value, "Registration number")
                .toUpperCase(Locale.ROOT);
    }

    private static String requireText(String value, String fieldName) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(
                    fieldName + " cannot be empty"
            );
        }

        return value.trim();
    }

    private static Integer validateCapacity(Integer capacity) {
        if (capacity == null || capacity <= 0 || capacity > 200) {
            throw new IllegalArgumentException(
                    "Vehicle capacity must be 1–200"
            );
        }

        return capacity;
    }

    public void updateDetails(
            String brand,
            String model,
            Integer capacity,
            VehicleType type
    ) {
        this.brand = requireText(brand, "Brand");
        this.model = requireText(model, "Model");
        this.capacity = validateCapacity(capacity);
        this.type = Objects.requireNonNull(type, "Vehicle type is required");
    }

    public void changeStatus(VehicleStatus status) {
        this.status = Objects.requireNonNull(
                status,
                "Vehicle status is required"
        );
    }

    @PrePersist
    protected void onCreate() {
        LocalDateTime now = LocalDateTime.now();

        this.createdAt = now;
        this.updatedAt = now;
    }

    @PreUpdate
    protected void onUpdate() {
        this.updatedAt = LocalDateTime.now();
    }
}
