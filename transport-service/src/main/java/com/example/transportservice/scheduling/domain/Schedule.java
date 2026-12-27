
package com.example.transportservice.scheduling.domain;

import com.example.transportservice.line.domain.Line;

import jakarta.persistence.*;

import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.Set;
import java.util.Objects;
import java.util.UUID;

@Entity
@Table(name = "schedules")
@Getter
@NoArgsConstructor(access = lombok.AccessLevel.PROTECTED)
public class Schedule {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "line_id", nullable = false)
    private Line line;

    @Column(nullable = false, length = 100)
    private String name;

    @Column(nullable = false)
    private LocalDate validFrom;

    @Column(nullable = false)
    private LocalDate validUntil;

    @Column(nullable = false)
    private LocalTime firstDepartureTime;

    @Column(nullable = false)
    private LocalTime lastDepartureTime;

    @Column(nullable = false)
    private Integer frequencyMinutes;

    @ElementCollection(fetch = FetchType.LAZY)
    @CollectionTable(
            name = "schedule_operating_days",
            joinColumns = @JoinColumn(name = "schedule_id"),
            uniqueConstraints = @UniqueConstraint(
                    columnNames = {"schedule_id", "day_of_week"}
            )
    )
    @Enumerated(EnumType.STRING)
    @Column(name = "day_of_week", nullable = false, length = 15)
    private Set<DayOfWeek> operatingDays;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private ScheduleStatus status;

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(nullable = false)
    private LocalDateTime updatedAt;

    @Builder
    public Schedule(
            Line line,
            String name,
            LocalDate validFrom,
            LocalDate validUntil,
            LocalTime firstDepartureTime,
            LocalTime lastDepartureTime,
            Integer frequencyMinutes,
            Set<DayOfWeek> operatingDays,
            ScheduleStatus status
    ) {
        this.line = Objects.requireNonNull(line, "Line is required");
        this.name = requireText(name);
        validateDates(validFrom, validUntil);
        validateTimes(firstDepartureTime, lastDepartureTime);

        if (frequencyMinutes == null || frequencyMinutes <= 0 || frequencyMinutes > 1440) {
            throw new IllegalArgumentException(
                    "Frequency must be between 1 and 1440 minutes"
            );
        }

        if (operatingDays == null || operatingDays.isEmpty()) {
            throw new IllegalArgumentException(
                    "At least one operating day is required"
            );
        }

        this.validFrom = validFrom;
        this.validUntil = validUntil;
        this.firstDepartureTime = firstDepartureTime;
        this.lastDepartureTime = lastDepartureTime;
        this.frequencyMinutes = frequencyMinutes;
        this.operatingDays = Set.copyOf(operatingDays);
        this.status = Objects.requireNonNull(status, "Status is required");
    }

    private static String requireText(String value) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(
                    "Schedule name cannot be empty"
            );
        }

        return value.trim();
    }

    private static void validateDates(
            LocalDate validFrom,
            LocalDate validUntil
    ) {
        Objects.requireNonNull(validFrom, "Start date is required");
        Objects.requireNonNull(validUntil, "End date is required");

        if (validUntil.isBefore(validFrom)) {
            throw new IllegalArgumentException(
                    "End date cannot be before start date"
            );
        }
    }

    private static void validateTimes(
            LocalTime firstDeparture,
            LocalTime lastDeparture
    ) {
        Objects.requireNonNull(firstDeparture, "First departure is required");
        Objects.requireNonNull(lastDeparture, "Last departure is required");

        if (lastDeparture.isBefore(firstDeparture)) {
            throw new IllegalArgumentException(
                    "Last departure cannot be before first departure"
            );
        }
    }

    public void updateDetails(Line line, String name, LocalDate from, LocalDate until, LocalTime first, LocalTime last, Integer frequency, Set<DayOfWeek> days) {
        Schedule validated = new Schedule(line,name,from,until,first,last,frequency,days,status);
        this.line=validated.line; this.name=validated.name; this.validFrom=validated.validFrom;
        this.validUntil=validated.validUntil; this.firstDepartureTime=validated.firstDepartureTime;
        this.lastDepartureTime=validated.lastDepartureTime; this.frequencyMinutes=validated.frequencyMinutes;
        this.operatingDays=new java.util.HashSet<>(validated.operatingDays);
    }

    public Set<DayOfWeek> getOperatingDays() {
        return Set.copyOf(operatingDays);
    }

    public void changeStatus(ScheduleStatus status) {
        this.status = Objects.requireNonNull(status);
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

