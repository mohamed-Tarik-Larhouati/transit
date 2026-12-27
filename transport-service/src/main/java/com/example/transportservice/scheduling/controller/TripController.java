
package com.example.transportservice.scheduling.controller;

import com.example.transportservice.scheduling.dto.CreateTripRequest;
import com.example.transportservice.scheduling.dto.TripResponse;
import com.example.transportservice.scheduling.dto.TripStopRequest;
import com.example.transportservice.scheduling.dto.UpdateTripStatusRequest;
import com.example.transportservice.scheduling.service.TripService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/trips")
@RequiredArgsConstructor
public class TripController {

    private final TripService tripService;

    // CREATE TRIP
    @PostMapping
    public ResponseEntity<TripResponse> createTrip(
            @Valid @RequestBody CreateTripRequest request
    ) {
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(tripService.createTrip(request));
    }

    public record GenerateRequest(@jakarta.validation.constraints.NotNull UUID scheduleId,@jakarta.validation.constraints.NotNull LocalDate date,@jakarta.validation.constraints.Min(1) @jakarta.validation.constraints.Max(240) int minutesPerSegment) {}
    @PostMapping("/generate") @ResponseStatus(HttpStatus.CREATED)
    public List<TripResponse> generate(@Valid @RequestBody GenerateRequest req){return tripService.generate(req.scheduleId(),req.date(),req.minutesPerSegment());}
    // GET ALL TRIPS
    @GetMapping
    public ResponseEntity<List<TripResponse>> getAllTrips() {
        return ResponseEntity.ok(
                tripService.getAllTrips()
        );
    }

    // GET TRIP BY ID
    @GetMapping("/{id}")
    public ResponseEntity<TripResponse> getTripById(
            @PathVariable UUID id
    ) {
        return ResponseEntity.ok(
                tripService.getTripById(id)
        );
    }

    // GET TRIPS BY DATE
    @GetMapping("/date/{date}")
    public ResponseEntity<List<TripResponse>> getTripsByDate(
            @PathVariable LocalDate date
    ) {
        return ResponseEntity.ok(
                tripService.getTripsByDate(date)
        );
    }

    // GET TRIPS BY LINE AND DATE
    @GetMapping("/line/{lineId}/date/{date}")
    public ResponseEntity<List<TripResponse>> getTripsByLineAndDate(
            @PathVariable UUID lineId,
            @PathVariable LocalDate date
    ) {
        return ResponseEntity.ok(
                tripService.getTripsByLineAndDate(lineId, date)
        );
    }

    // ADD STOP TO TRIP
    @PostMapping("/{tripId}/stops")
    public ResponseEntity<TripResponse> addStopToTrip(
            @PathVariable UUID tripId,
            @Valid @RequestBody TripStopRequest request
    ) {
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(tripService.addStopToTrip(tripId, request));
    }

    // CHANGE TRIP STATUS
    @PatchMapping("/{tripId}/status")
    public ResponseEntity<TripResponse> changeTripStatus(
            @PathVariable UUID tripId,
            @Valid @RequestBody UpdateTripStatusRequest request
    ) {
        return ResponseEntity.ok(
                tripService.changeTripStatus(
                        tripId,
                        request.status()
                )
        );
    }
}
