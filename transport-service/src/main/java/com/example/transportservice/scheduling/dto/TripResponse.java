
package com.example.transportservice.scheduling.dto;

import com.example.transportservice.scheduling.domain.Trip;
import com.example.transportservice.scheduling.domain.TripStatus;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.UUID;

public record TripResponse(
        UUID id,
        UUID scheduleId,
        UUID lineId,
        LocalDate tripDate,
        LocalTime departureTime,
        TripStatus status,
        List<TripStopResponse> stops
) {
    public static TripResponse from(Trip trip) {
        return new TripResponse(
                trip.getId(),
                trip.getSchedule().getId(),
                trip.getSchedule().getLine().getId(),
                trip.getTripDate(),
                trip.getDepartureTime(),
                trip.getStatus(),
                trip.getStops().stream()
                        .map(TripStopResponse::from)
                        .toList()
        );
    }
}
