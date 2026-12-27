
package com.example.transportservice.line.controller;

import com.example.transportservice.line.dto.StationRequest;
import com.example.transportservice.line.dto.StationResponse;
import com.example.transportservice.line.service.StationService;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/stations")
public class StationController {

    private final StationService stationService;

    public StationController(StationService stationService) {
        this.stationService = stationService;
    }

    @GetMapping
    public List<StationResponse> getAllStations() {
        return stationService.getAllStations();
    }

    @GetMapping("/{id}")
    public StationResponse getStationById(@PathVariable UUID id) {
        return stationService.getStationById(id);
    }

    @PostMapping
    public ResponseEntity<StationResponse> createStation(
            @jakarta.validation.Valid @RequestBody StationRequest request
    ) {
        StationResponse response = stationService.createStation(request);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

    @PutMapping("/{id}")
    public StationResponse updateStation(
            @PathVariable UUID id,
            @jakarta.validation.Valid @RequestBody StationRequest request
    ) {
        return stationService.updateStation(id, request);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deactivateStation(
            @PathVariable UUID id
    ) {
        stationService.deactivateStation(id);
        return ResponseEntity.noContent().build();
    }
}
