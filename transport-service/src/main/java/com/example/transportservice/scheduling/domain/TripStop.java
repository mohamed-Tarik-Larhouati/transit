
package com.example.transportservice.scheduling.domain;

import com.example.transportservice.line.domain.Station;

import jakarta.persistence.*;

import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.Objects;
import java.util.UUID;

@Entity
@Table(
        name = "trip_stops",
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "uk_trip_stop_order",
                        columnNames = {"trip_id", "stop_order"}
                )
        }
)
@Getter
@NoArgsConstructor(access = lombok.AccessLevel.PROTECTED)
public class TripStop {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "trip_id", nullable = false)
    private Trip trip;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "station_id", nullable = false)
    private Station station;

    @Column(name = "stop_order", nullable = false)
    private Integer stopOrder;

    @Column(name = "arrival_time")
    private LocalTime arrivalTime;

    @Column(name = "departure_time")
    private LocalTime departureTime;

    @Column(length = 255)
    private String notes;

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(nullable = false)
    private LocalDateTime updatedAt;

    public TripStop(
            Station station,
            Integer stopOrder,
            LocalTime arrivalTime,
            LocalTime departureTime,
            String notes
    ) {
        this.station = Objects.requireNonNull(
                station, "Station is required"
        );

        if (stopOrder == null || stopOrder <= 0) {
            throw new IllegalArgumentException(
                    "Stop order must be greater than zero"
            );
        }

        if (arrivalTime != null && departureTime != null
                && departureTime.isBefore(arrivalTime)) {
            throw new IllegalArgumentException(
                    "Departure cannot be before arrival"
            );
        }

        this.stopOrder = stopOrder;
        this.arrivalTime = arrivalTime;
        this.departureTime = departureTime;
        this.notes = notes;
    }

    void assignToTrip(Trip trip) {
        if (this.trip != null && this.trip != trip) {
            throw new IllegalStateException(
                    "This stop already belongs to another trip"
            );
        }

        this.trip = Objects.requireNonNull(trip);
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
