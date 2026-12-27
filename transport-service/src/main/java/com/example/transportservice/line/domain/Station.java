
package com.example.transportservice.line.domain;

import jakarta.persistence.*;

import java.math.BigDecimal;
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
@Table(name = "stations")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Station {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(
            columnDefinition = "uuid",
            updatable = false,
            nullable = false
    )
    private UUID id;

    @Column(nullable = false, unique = true, length = 20)
    private String code;

    @Column(nullable = false, length = 150)
    private String name;

    @Column(length = 255)
    private String address;

    @Column(precision = 9, scale = 6)
    private BigDecimal latitude;

    @Column(precision = 9, scale = 6)
    private BigDecimal longitude;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private EntityStatus status = EntityStatus.ACTIVE;

    @OneToMany(mappedBy = "station")
    private List<LineStation> lineStations = new ArrayList<>();

    @Column(
            name = "created_at",
            nullable = false,
            updatable = false
    )
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    @Builder
    public Station(
            String code,
            String name,
            String address,
            BigDecimal latitude,
            BigDecimal longitude,
            EntityStatus status
    ) {
        this.code = Objects.requireNonNull(
                code, "code must not be null"
        ).trim().toUpperCase();

        this.name = Objects.requireNonNull(
                name, "name must not be null"
        ).trim();

        this.address = address;
        this.latitude = latitude;
        this.longitude = longitude;

        this.status = status != null
                ? status
                : EntityStatus.ACTIVE;
    }

    public List<LineStation> getLineStations() {
        return Collections.unmodifiableList(lineStations);
    }

    public void updateDetails(
            String name,
            String address,
            BigDecimal latitude,
            BigDecimal longitude
    ) {
        if (name != null) {
            this.name = name.trim();
        }

        this.address = address;
        this.latitude = latitude;
        this.longitude = longitude;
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
        this.code = Objects.requireNonNull(
                code, "code must not be null"
        ).trim().toUpperCase();
    }

}
