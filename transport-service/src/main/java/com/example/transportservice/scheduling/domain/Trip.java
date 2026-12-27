
package com.example.transportservice.scheduling.domain;

import jakarta.persistence.*;

import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

@Entity
@Table(
        name = "trips",
        uniqueConstraints = @UniqueConstraint(name="uk_trip_departure",columnNames={"schedule_id","trip_date","departure_time"}),
        indexes = {
                @Index(name = "idx_trip_date", columnList = "trip_date"),
                @Index(name = "idx_trip_status", columnList = "status"),
                @Index(name = "idx_trip_schedule", columnList = "schedule_id")
        }
)
@Getter
@NoArgsConstructor(access = lombok.AccessLevel.PROTECTED)
public class Trip {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "schedule_id", nullable = false)
    private Schedule schedule;

    @Column(name = "trip_date", nullable = false)
    private LocalDate tripDate;

    @Column(name = "departure_time", nullable = false)
    private LocalTime departureTime;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private TripStatus status;

    @OneToMany(
            mappedBy = "trip",
            cascade = CascadeType.ALL,
            orphanRemoval = true
    )
    @OrderBy("stopOrder ASC")
    private List<TripStop> stops = new ArrayList<>();

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(nullable = false)
    private LocalDateTime updatedAt;

    @Builder
    public Trip(
            Schedule schedule,
            LocalDate tripDate,
            LocalTime departureTime,
            TripStatus status
    ) {
        this.schedule = Objects.requireNonNull(
                schedule, "Schedule is required"
        );
        this.tripDate = Objects.requireNonNull(
                tripDate, "Trip date is required"
        );
        this.departureTime = Objects.requireNonNull(
                departureTime, "Departure time is required"
        );
        this.status = Objects.requireNonNull(
                status, "Trip status is required"
        );

        if (tripDate.isBefore(schedule.getValidFrom())
                || tripDate.isAfter(schedule.getValidUntil())) {
            throw new IllegalArgumentException(
                    "Trip date is outside the schedule validity period"
            );
        }

        if (!schedule.getOperatingDays().contains(tripDate.getDayOfWeek())) {
            throw new IllegalArgumentException(
                    "Schedule does not operate on this day"
            );
        }

        if (departureTime.isBefore(schedule.getFirstDepartureTime())
                || departureTime.isAfter(schedule.getLastDepartureTime())) {
            throw new IllegalArgumentException(
                    "Departure time is outside the schedule timetable"
            );
        }
    }

    public List<TripStop> getStops() {
        return Collections.unmodifiableList(stops);
    }

    public void addStop(TripStop stop) {
        Objects.requireNonNull(stop, "Trip stop is required");

        if (stops.stream().anyMatch(
                existing -> existing.getStopOrder().equals(stop.getStopOrder())
        )) {
            throw new IllegalArgumentException(
                    "A stop with this order already exists"
            );
        }

        stops.add(stop);
        stop.assignToTrip(this);
    }

    public void changeStatus(TripStatus status) {
        Objects.requireNonNull(status);
        if(this.status==status) return;
        boolean allowed=switch(this.status) {
            case SCHEDULED -> status==TripStatus.IN_PROGRESS || status==TripStatus.CANCELLED || status==TripStatus.DELAYED;
            case DELAYED -> status==TripStatus.IN_PROGRESS || status==TripStatus.CANCELLED;
            case IN_PROGRESS -> status==TripStatus.COMPLETED || status==TripStatus.CANCELLED;
            default -> false;
        };
        if(!allowed) throw new IllegalArgumentException("Invalid trip status transition");
        this.status=status;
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
