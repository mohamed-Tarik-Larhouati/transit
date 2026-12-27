package com.example.transportservice.itinerary.service;

import com.example.transportservice.common.exception.ResourceNotFoundException;
import com.example.transportservice.itinerary.dto.ItineraryResponse;
import com.example.transportservice.line.domain.LineStation;
import com.example.transportservice.line.repository.StationRepository;
import com.example.transportservice.scheduling.domain.Trip;
import com.example.transportservice.scheduling.domain.TripStop;
import com.example.transportservice.scheduling.repository.TripRepository;

import lombok.RequiredArgsConstructor;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ItineraryService {

    private final TripRepository tripRepository;
    private final StationRepository stationRepository;
    private final com.example.transportservice.vehicle.assignment.repository.VehicleAssignmentRepository assignments;

    public List<ItineraryResponse> searchItineraries(
            UUID originStationId,
            UUID destinationStationId,
            LocalDate travelDate
    ) {
        if (originStationId.equals(destinationStationId)) {
            throw new IllegalArgumentException(
                    "Origin and destination stations must be different"
            );
        }

        var origin = stationRepository.findById(originStationId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Origin station not found"));

        var destination = stationRepository.findById(destinationStationId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Destination station not found"));

        if (travelDate.isBefore(LocalDate.now(java.time.ZoneId.of("Africa/Casablanca")))) return List.of();
        if (origin.getStatus() != com.example.transportservice.line.domain.EntityStatus.ACTIVE ||
            destination.getStatus() != com.example.transportservice.line.domain.EntityStatus.ACTIVE) return List.of();
        List<Trip> trips = tripRepository.findByTripDateAndStatus(travelDate, com.example.transportservice.scheduling.domain.TripStatus.SCHEDULED);

        return trips.stream()
                .filter(trip -> assignments.existsByTrip_IdAndStatus(trip.getId(), com.example.transportservice.vehicle.assignment.domain.VehicleAssignmentStatus.ACTIVE))
                .filter(trip -> trip.getSchedule().getStatus() == com.example.transportservice.scheduling.domain.ScheduleStatus.ACTIVE)
                .filter(trip -> trip.getSchedule().getLine().getStatus() == com.example.transportservice.line.domain.EntityStatus.ACTIVE)
                .map(trip -> buildItinerary(
                        trip,
                        origin.getId(),
                        destination.getId(),
                        origin.getName(),
                        destination.getName()
                ))
                .filter(java.util.Objects::nonNull)
                .sorted(Comparator.comparing(ItineraryResponse::departureTime))
                .toList();
    }

    private ItineraryResponse buildItinerary(
            Trip trip,
            UUID originStationId,
            UUID destinationStationId,
            String originStationName,
            String destinationStationName
    ) {
        List<TripStop> stops = trip.getStops().stream()
                .sorted(Comparator.comparing(TripStop::getStopOrder))
                .toList();

        TripStop originStop = stops.stream()
                .filter(stop -> stop.getStation().getId().equals(originStationId))
                .findFirst()
                .orElse(null);

        TripStop destinationStop = stops.stream()
                .filter(stop -> stop.getStation().getId().equals(destinationStationId))
                .findFirst()
                .orElse(null);

        if (originStop == null || destinationStop == null) {
            return null;
        }

        if (originStop.getStopOrder() >= destinationStop.getStopOrder()) {
            return null;
        }

        if (originStop.getDepartureTime() == null
                || destinationStop.getArrivalTime() == null) {
            return null;
        }

        if (java.time.LocalDateTime.of(trip.getTripDate(), originStop.getDepartureTime()).isBefore(java.time.LocalDateTime.now(java.time.ZoneId.of("Africa/Casablanca")))) return null;
        return new ItineraryResponse(
                trip.getId(),
                trip.getSchedule().getLine().getId(),
                trip.getSchedule().getLine().getName(),
                trip.getTripDate(),
                originStationId,
                originStationName,
                originStop.getDepartureTime(),
                destinationStationId,
                destinationStationName,
                destinationStop.getArrivalTime(),
                trip.getStatus()
        );
    }
}