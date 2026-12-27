package com.example.transportservice.line.domain;


import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import java.io.Serializable;
import java.util.UUID;
import lombok.AllArgsConstructor;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Embeddable
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode
public class LineStationId implements Serializable {

    @Column(name = "line_id", columnDefinition = "uuid", nullable = false)
    private UUID lineId;

    @Column(name = "station_id", columnDefinition = "uuid", nullable = false)
    private UUID stationId;
}