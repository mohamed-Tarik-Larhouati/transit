package com.example.transportservice.itinerary.dto;

import com.example.transportservice.scheduling.domain.TripStatus;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.UUID;

public record ItineraryResponse(
        UUID tripId,
        UUID lineId,
        String lineName,
        LocalDate travelDate,
        UUID originStationId,
        String originStationName,
        LocalTime departureTime,
        UUID destinationStationId,
        String destinationStationName,
        LocalTime arrivalTime,
        TripStatus status
) {}