
package com.example.transportservice.line.controller;

import com.example.transportservice.line.domain.EntityStatus;
import com.example.transportservice.line.dto.LineRequest;
import com.example.transportservice.line.dto.LineResponse;
import com.example.transportservice.line.dto.LineStationRequest;
import com.example.transportservice.line.dto.LineStationResponse;
import com.example.transportservice.line.dto.UpdateLineStatusRequest;
import com.example.transportservice.line.service.LineService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/lines")
public class LineController {

    private final LineService lineService;

    public LineController(LineService lineService) {
        this.lineService = lineService;
    }

    // =========================
    // RETRIEVE LINES
    // =========================

    @GetMapping
    public List<LineResponse> getAllLines(
            @RequestParam(defaultValue = "false") boolean includeInactive
    ) {
        return lineService.getAllLines(includeInactive);
    }

    @GetMapping("/{id}")
    public LineResponse getLineById(
            @PathVariable UUID id,
            @RequestParam(defaultValue = "false") boolean includeInactive
    ) {
        return lineService.getLineById(id, includeInactive);
    }

    // =========================
    // CREATE LINE
    // =========================

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public LineResponse createLine(
            @Valid @RequestBody LineRequest request
    ) {
        return lineService.createLine(request);
    }

    // =========================
    // UPDATE LINE
    // =========================

    @PutMapping("/{id}")
    public LineResponse updateLine(
            @PathVariable UUID id,
            @Valid @RequestBody LineRequest request
    ) {
        return lineService.updateLine(id, request);
    }

    // =========================
    // CHANGE LINE STATUS
    // =========================

    @PatchMapping("/{id}/status")
    public LineResponse changeLineStatus(
            @PathVariable UUID id,
            @Valid @RequestBody UpdateLineStatusRequest request
    ) {
        return lineService.changeLineStatus(id, request.status());
    }

    // =========================
    // RETRIEVE LINE STATIONS
    // =========================

    @GetMapping("/{id}/stations")
    public List<LineStationResponse> getLineStations(
            @PathVariable UUID id,
            @RequestParam(defaultValue = "false") boolean includeInactive
    ) {
        return lineService.getLineStations(id, includeInactive);
    }

    // =========================
    // ADD STATION
    // =========================

    @PostMapping("/{id}/stations")
    @ResponseStatus(HttpStatus.CREATED)
    public LineStationResponse addStation(
            @PathVariable UUID id,
            @Valid @RequestBody LineStationRequest request
    ) {
        return lineService.addStation(id, request);
    }

    // =========================
    // REPLACE / REORDER STATIONS
    // =========================

    @PutMapping("/{id}/stations")
    public List<LineStationResponse> replaceLineStations(
            @PathVariable UUID id,
            @Valid @RequestBody List<@Valid LineStationRequest> requests
    ) {
        return lineService.replaceLineStations(id, requests);
    }

    // =========================
    // REMOVE STATION
    // =========================

    @DeleteMapping("/{id}/stations/{stationId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void removeStation(
            @PathVariable UUID id,
            @PathVariable UUID stationId
    ) {
        lineService.removeStation(id, stationId);
    }
}
