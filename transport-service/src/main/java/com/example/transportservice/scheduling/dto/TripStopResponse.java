
package com.example.transportservice.scheduling.dto;

import com.example.transportservice.scheduling.domain.TripStop;

import java.time.LocalTime;
import java.util.UUID;

public record TripStopResponse(
        UUID id,
        UUID stationId,
        String stationName,
        Integer stopOrder,
        LocalTime arrivalTime,
        LocalTime departureTime,
        String notes
) {
    public static TripStopResponse from(TripStop stop) {
        return new TripStopResponse(
                stop.getId(),
                stop.getStation().getId(),
                stop.getStation().getName(),
                stop.getStopOrder(),
                stop.getArrivalTime(),
                stop.getDepartureTime(),
                stop.getNotes()
        );
    }
}
