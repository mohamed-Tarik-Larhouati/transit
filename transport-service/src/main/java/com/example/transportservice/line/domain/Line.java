
package com.example.transportservice.line.domain;

import jakarta.persistence.*;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.UUID;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "lines")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Line {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(columnDefinition = "uuid", updatable = false, nullable = false)
    private UUID id;

    @Column(nullable = false, unique = true, length = 20)
    private String code;

    @Column(nullable = false, length = 150)
    private String name;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private EntityStatus status = EntityStatus.ACTIVE;

    @OneToMany(
            mappedBy = "line",
            cascade = CascadeType.ALL,
            orphanRemoval = true
    )
    @OrderBy("sequenceOrder ASC")
    private List<LineStation> lineStations = new ArrayList<>();

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    @Builder
    public Line(
            String code,
            String name,
            String description,
            EntityStatus status
    ) {
        this.code = Objects.requireNonNull(code, "code must not be null")
                .trim().toUpperCase();

        this.name = Objects.requireNonNull(name, "name must not be null")
                .trim();

        this.description = description;
        this.status = status != null ? status : EntityStatus.ACTIVE;
    }

    public List<LineStation> getLineStations() {
        return Collections.unmodifiableList(lineStations);
    }

    public void addStation(Station station, int sequenceOrder) {
        Objects.requireNonNull(station, "station must not be null");

        if (sequenceOrder <= 0) {
            throw new IllegalArgumentException(
                    "Sequence order must be positive"
            );
        }

        boolean alreadyExists = lineStations.stream()
                .anyMatch(ls -> ls.getStation().equals(station));

        if (alreadyExists) {
            throw new IllegalArgumentException(
                    "Station already belongs to this line"
            );
        }

        boolean orderAlreadyUsed = lineStations.stream()
                .anyMatch(ls -> ls.getSequenceOrder() == sequenceOrder);

        if (orderAlreadyUsed) {
            throw new IllegalArgumentException(
                    "Sequence order already exists"
            );
        }

        lineStations.add(
                LineStation.create(this, station, sequenceOrder)
        );
    }

    public void removeStation(UUID stationId) {
        Objects.requireNonNull(stationId);

        lineStations.removeIf(
                ls -> ls.getStation().getId().equals(stationId)
        );
    }

    public void updateDetails(String name, String description) {
        if (name != null) {
            this.name = name.trim();
        }

        this.description = description;
    }

    public void changeStatus(EntityStatus status) {
        this.status = Objects.requireNonNull(status);
    }

    @PrePersist
    protected void onCreate() {
        Instant now = Instant.now();
        this.createdAt = now;
        this.updatedAt = now;
    }

    @PreUpdate
    protected void onUpdate() {
        this.updatedAt = Instant.now();
    }

    public void changeCode(String code) {
        this.code = Objects.requireNonNull(code, "code must not be null")
                .trim()
                .toUpperCase();
    }

}
