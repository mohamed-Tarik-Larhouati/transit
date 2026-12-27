
package com.example.transportservice.line.domain;

import jakarta.persistence.*;
import java.time.Instant;
import java.util.Objects;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Table(
        name = "line_stations",
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "uk_line_stations_line_seq",
                        columnNames = {"line_id", "sequence_order"}
                )
        },
        check = {
                @CheckConstraint(
                        name = "chk_line_stations_seq_positive",
                        constraint = "sequence_order > 0"
                )
        }
)
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class LineStation {

    @EmbeddedId
    private LineStationId id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @MapsId("lineId")
    @JoinColumn(name = "line_id", nullable = false)
    private Line line;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @MapsId("stationId")
    @JoinColumn(name = "station_id", nullable = false)
    private Station station;

    @Column(name = "sequence_order", nullable = false)
    private Integer sequenceOrder;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    private LineStation(Line line, Station station, Integer sequenceOrder) {
        this.line = Objects.requireNonNull(line);
        this.station = Objects.requireNonNull(station);
        this.sequenceOrder = Objects.requireNonNull(sequenceOrder);

        if (sequenceOrder <= 0) {
            throw new IllegalArgumentException(
                    "Sequence order must be positive"
            );
        }

        this.id = new LineStationId();
    }

    public static LineStation create(
            Line line,
            Station station,
            Integer sequenceOrder
    ) {
        return new LineStation(line, station, sequenceOrder);
    }

    public void changeSequenceOrder(Integer sequenceOrder) {
        Objects.requireNonNull(sequenceOrder);

        if (sequenceOrder <= 0) {
            throw new IllegalArgumentException(
                    "Sequence order must be positive"
            );
        }

        this.sequenceOrder = sequenceOrder;
    }

    @PrePersist
    protected void onCreate() {
        this.createdAt = Instant.now();
    }
}
