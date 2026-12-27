
package com.example.transportservice.vehicle.assignment.domain;

import com.example.transportservice.scheduling.domain.Trip;
import com.example.transportservice.vehicle.domain.Vehicle;

import jakarta.persistence.*;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.time.LocalDateTime;
import java.util.Objects;
import java.util.UUID;

@Entity
@Table(
        name = "vehicle_assignments",
        indexes = {
                @Index(name = "idx_assignment_vehicle", columnList = "vehicle_id"),
                @Index(name = "idx_assignment_trip", columnList = "trip_id"),
                @Index(name = "idx_assignment_status", columnList = "status"),
                @Index(name = "idx_assignment_driver", columnList = "driver_id")
        }
)
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class VehicleAssignment {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "vehicle_id", nullable = false)
    private Vehicle vehicle;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "trip_id", nullable = false)
    private Trip trip;

    // References the User ID from Auth Service.
    // No cross-database foreign key.
    @Column(name = "driver_id")
    private Long driverId;

    @Column(name = "scheduled_start_at", nullable = false)
    private LocalDateTime scheduledStartAt;

    @Column(name = "scheduled_end_at", nullable = false)
    private LocalDateTime scheduledEndAt;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private VehicleAssignmentStatus status;

    @Column(name = "assigned_at", nullable = false, updatable = false)
    private Instant assignedAt;

    @Column(name = "released_at")
    private Instant releasedAt;

    private VehicleAssignment(
            Vehicle vehicle,
            Trip trip,
            Long driverId,
            LocalDateTime scheduledStartAt,
            LocalDateTime scheduledEndAt
    ) {
        this.vehicle = Objects.requireNonNull(vehicle);
        this.trip = Objects.requireNonNull(trip);
        this.driverId = driverId;
        this.scheduledStartAt =
                Objects.requireNonNull(scheduledStartAt);
        this.scheduledEndAt =
                Objects.requireNonNull(scheduledEndAt);

        if (driverId != null && driverId <= 0) {
            throw new IllegalArgumentException(
                    "Driver ID must be a positive number"
            );
        }

        if (!scheduledEndAt.isAfter(scheduledStartAt)) {
            throw new IllegalArgumentException(
                    "Assignment end must be after assignment start"
            );
        }

        this.status = VehicleAssignmentStatus.ACTIVE;
    }

    public static VehicleAssignment create(
            Vehicle vehicle,
            Trip trip,
            Long driverId,
            LocalDateTime scheduledStartAt,
            LocalDateTime scheduledEndAt
    ) {
        return new VehicleAssignment(
                vehicle,
                trip,
                driverId,
                scheduledStartAt,
                scheduledEndAt
        );
    }

    public void release() {
        if (this.status == VehicleAssignmentStatus.RELEASED) {
            throw new IllegalArgumentException(
                    "Assignment has already been released"
            );
        }

        this.status = VehicleAssignmentStatus.RELEASED;
        this.releasedAt = Instant.now();
    }

    @PrePersist
    protected void onCreate() {
        this.assignedAt = Instant.now();
    }
}
